package org.ungoogled.patches.maps.ui.cleannav

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.ungoogled.patches.maps.ui.activityContextHookPatch
import org.ungoogled.patches.maps.ui.customization.customizationScreenPatch
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.maps.ui.navzoom.navigationCameraHookPatch
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.ungoogled.patches.shared.addInstructionsAtLabel

private const val CLEAN_NAV = "Lorg/ungoogled/ui/CleanNav;"

private object PhoenixGoogleMapOnStartFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("PhoenixGoogleMap.onStart()")),
)

private object RouteAwareRoadLabelsDumpFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/io/PrintWriter;"),
    filters = listOf(
        string("RouteAwareRoadLabelsController:", StringComparisonType.CONTAINS),
        string("crossStreetRoadLabelDensity:", StringComparisonType.CONTAINS),
        string("numberOfRoadsBoosted:", StringComparisonType.CONTAINS),
        string("numberOfRoadsDeboosted:", StringComparisonType.CONTAINS),
    ),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.stringLit() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun invokeOpcode(method: Method): String =
    if (AccessFlags.PRIVATE.isSet(method.accessFlags)) "invoke-direct" else "invoke-virtual"

private fun parameterRegisterCount(method: Method): Int {
    var count = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    for (p in method.parameterTypes) {
        val t = p.toString()
        count += if (t == "J" || t == "D") 2 else 1
    }
    return count
}

private fun MutableMethod.requireLocalRegister(minLocals: Int = 1) {
    val impl = implementation ?: throw PatchException("$definingClass.$name has no implementation")
    val required = parameterRegisterCount(this) + minLocals
    if (impl.registerCount < required) {
        throw PatchException(
            "$definingClass.$name() needs >= $required registers ($minLocals local), found ${impl.registerCount}",
        )
    }
}

private data class PoiProtoRefs(
    val ciglDefault: FieldReference,
    val createBuilder: MethodReference,
    val payloadDefault: FieldReference,
    val copyOnWrite: MethodReference,
    val builderInstance: FieldReference,
    val ciglValue: FieldReference,
    val ciglCase: FieldReference,
    val build: MethodReference,
)

@Suppress("unused")
val cleanNavigationMapPatch = bytecodePatch(
    name = "Clean navigation map",
    description = "Adds a Customization > UI toggle (off by default) that places a one-tap button (configurable " +
        "to any corner, bottom right by default) to hide place icons/names and surrounding street names during " +
        "active turn-by-turn navigation while keeping the current street pill, upcoming turn road name, route, " +
        "traffic, and Maps' default saved places. Automatically restores full labels when navigation ends.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, navigationCameraHookPatch, customizationScreenPatch)

    execute {
        markPatched("cleanNavPatched")
        patchPoiController()
        patchRoadController()
    }
}

// 1. POI label restriction controller (PhoenixGoogleMap / Lbkmt)
private fun BytecodePatchContext.patchPoiController() {
    val onStartMethod = PhoenixGoogleMapOnStartFingerprint.method
    val mapControllerType = onStartMethod.definingClass
    val mapControllerClass = mutableClassDefBy(mapControllerType)

    fun findPoiMutator(setMethodName: String): Pair<Method, MethodReference> {
        val matches = mutableListOf<Pair<Method, MethodReference>>()
        for (m in mapControllerClass.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
            if (m.returnType != "V" || m.parameterTypes.size != 1) continue
            val param = m.parameterTypes[0].toString()
            if (!param.startsWith("L")) continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            var hasMonitor = false
            var hasSetCall = false
            var refreshCall: MethodReference? = null
            for (insn in insns) {
                if (insn.opcode == Opcode.MONITOR_ENTER) hasMonitor = true
                val mr = insn.methodRef() ?: continue
                if (insn.opcode == Opcode.INVOKE_INTERFACE &&
                    mr.definingClass == "Ljava/util/Set;" &&
                    mr.name == setMethodName &&
                    mr.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                    mr.returnType == "Z"
                ) {
                    hasSetCall = true
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    mr.definingClass != mapControllerType &&
                    mr.parameterTypes.isEmpty() &&
                    mr.returnType == "V"
                ) {
                    refreshCall = mr
                }
            }
            if (hasMonitor && hasSetCall && refreshCall != null) {
                matches += m to refreshCall
            }
        }
        return matches.singleOrNull()
            ?: throw PatchException("expected one POI Set.$setMethodName mutator on $mapControllerType, found ${matches.size}")
    }

    val (addPoiMethod, addRefresh) = findPoiMutator("add")
    val (removePoiMethod, removeRefresh) = findPoiMutator("remove")
    val restrictionWrapperType = addPoiMethod.parameterTypes[0].toString()
    if (removePoiMethod.parameterTypes[0].toString() != restrictionWrapperType || addRefresh != removeRefresh) {
        throw PatchException("POI add/remove mutators disagree on restriction type or refresh target")
    }

    // Locate wrapper converter Lbjyj;->a(Lcigl;)Lbjyj; and case-4 restriction proto builder references.
    val wrapperClass = classDefByOrNull(restrictionWrapperType)
        ?: throw PatchException("restriction wrapper class $restrictionWrapperType not found")
    val wrapRestrictionMethod = wrapperClass.methods.singleOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == restrictionWrapperType &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString().startsWith("L")
    } ?: throw PatchException("static wrapper converter on $restrictionWrapperType not found")
    val restrictionProtoType = wrapRestrictionMethod.parameterTypes[0].toString()

    val protoBuilders = mutableListOf<PoiProtoRefs>()
    classDefForEach { cd ->
        if (cd.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
        for (m in cd.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (wrapIdx in insns.indices) {
                val wrapRef = insns[wrapIdx].methodRef() ?: continue
                if (wrapRef.definingClass != restrictionWrapperType ||
                    wrapRef.name != wrapRestrictionMethod.name ||
                    wrapRef.parameterTypes.map { it.toString() } != listOf(restrictionProtoType) ||
                    wrapRef.returnType != restrictionWrapperType
                ) continue

                // Must store literal 4 into restrictionProtoType's int oneof case field before calling wrap.
                val minCaseIdx = maxOf(1, wrapIdx - 20)
                val casePutIdx = (wrapIdx - 1 downTo minCaseIdx).firstOrNull { i ->
                    insns[i].opcode == Opcode.IPUT &&
                        insns[i].fieldRef()?.let { it.definingClass == restrictionProtoType && it.type == "I" } == true &&
                        (insns[i - 1] as? NarrowLiteralInstruction)?.narrowLiteral == 4 &&
                        (insns[i - 1] as? OneRegisterInstruction)?.registerA == (insns[i] as TwoRegisterInstruction).registerA
                } ?: continue

                val startIdx = (casePutIdx - 1 downTo 0).firstOrNull { i ->
                    insns[i].opcode == Opcode.SGET_OBJECT &&
                        insns[i].fieldRef()?.let { it.definingClass == restrictionProtoType && it.type == restrictionProtoType } == true
                } ?: continue

                val ciglCase = insns[casePutIdx].fieldRef()!!
                val ciglDefault = insns[startIdx].fieldRef()!!
                val createBuilder = (startIdx until wrapIdx).firstNotNullOfOrNull { i ->
                    insns[i].methodRef()?.takeIf { it.name == "createBuilder" && it.parameterTypes.isEmpty() }
                } ?: continue
                val copyOnWrite = (startIdx until wrapIdx).firstNotNullOfOrNull { i ->
                    insns[i].methodRef()?.takeIf { it.name == "copyOnWrite" && it.parameterTypes.isEmpty() }
                } ?: continue
                val builderInstance = (startIdx until wrapIdx).firstNotNullOfOrNull { i ->
                    if (insns[i].opcode == Opcode.IGET_OBJECT) {
                        insns[i].fieldRef()?.takeIf { it.name == "instance" }
                    } else null
                } ?: continue
                val ciglValueIdx = (wrapIdx - 1 downTo startIdx).firstOrNull { i ->
                    insns[i].opcode == Opcode.IPUT_OBJECT &&
                        insns[i].fieldRef()?.definingClass == restrictionProtoType
                } ?: continue
                val ciglValue = insns[ciglValueIdx].fieldRef()!!
                val payloadReg = (insns[ciglValueIdx] as TwoRegisterInstruction).registerA
                val payloadSget = (ciglValueIdx - 1 downTo startIdx).firstOrNull { i ->
                    insns[i].opcode == Opcode.SGET_OBJECT &&
                        (insns[i] as OneRegisterInstruction).registerA == payloadReg
                } ?: continue
                val payloadDefault = insns[payloadSget].fieldRef()
                    ?.takeIf { it.definingClass != restrictionProtoType && it.type == it.definingClass }
                    ?: continue
                val build = (wrapIdx - 1 downTo startIdx).firstNotNullOfOrNull { i ->
                    insns[i].methodRef()?.takeIf { it.name == "build" && it.parameterTypes.isEmpty() }
                } ?: continue

                protoBuilders += PoiProtoRefs(
                    ciglDefault = ciglDefault,
                    createBuilder = createBuilder,
                    payloadDefault = payloadDefault,
                    copyOnWrite = copyOnWrite,
                    builderInstance = builderInstance,
                    ciglValue = ciglValue,
                    ciglCase = ciglCase,
                    build = build,
                )
            }
        }
    }
    val distinctBuilders = protoBuilders.distinct()
    val poiRefs = distinctBuilders.singleOrNull()
        ?: throw PatchException("expected one case-4 POI restriction builder, found ${distinctBuilders.size}")

    mapControllerClass.methods.add(
        ImmutableMethod(
            mapControllerType,
            "uaBuildPoiRestriction",
            emptyList(),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    sget-object v0, ${poiRefs.ciglDefault.definingClass}->${poiRefs.ciglDefault.name}:${poiRefs.ciglDefault.type}
                    invoke-virtual { v0 }, ${poiRefs.createBuilder.definingClass}->${poiRefs.createBuilder.name}()${poiRefs.createBuilder.returnType}
                    move-result-object v0
                    sget-object v1, ${poiRefs.payloadDefault.definingClass}->${poiRefs.payloadDefault.name}:${poiRefs.payloadDefault.type}
                    invoke-virtual { v0 }, ${poiRefs.copyOnWrite.definingClass}->${poiRefs.copyOnWrite.name}()V
                    iget-object v2, v0, ${poiRefs.builderInstance.definingClass}->${poiRefs.builderInstance.name}:${poiRefs.builderInstance.type}
                    check-cast v2, $restrictionProtoType
                    iput-object v1, v2, ${poiRefs.ciglValue.definingClass}->${poiRefs.ciglValue.name}:${poiRefs.ciglValue.type}
                    const/4 v3, 0x4
                    iput v3, v2, ${poiRefs.ciglCase.definingClass}->${poiRefs.ciglCase.name}:${poiRefs.ciglCase.type}
                    invoke-virtual { v0 }, ${poiRefs.build.definingClass}->${poiRefs.build.name}()${poiRefs.build.returnType}
                    move-result-object v0
                    check-cast v0, $restrictionProtoType
                    invoke-static { v0 }, $restrictionWrapperType->${wrapRestrictionMethod.name}($restrictionProtoType)$restrictionWrapperType
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )

    val addPoiInvoke = invokeOpcode(addPoiMethod)
    val removePoiInvoke = invokeOpcode(removePoiMethod)
    mapControllerClass.methods.add(
        ImmutableMethod(
            mapControllerType,
            "uaSetCleanPoi",
            listOf(
                ImmutableMethodParameter("Z", null, null),
                ImmutableMethodParameter("Ljava/lang/Object;", null, null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    check-cast p2, $restrictionWrapperType
                    if-eqz p1, :remove
                    $addPoiInvoke { p0, p2 }, $mapControllerType->${addPoiMethod.name}($restrictionWrapperType)V
                    return-void
                    :remove
                    $removePoiInvoke { p0, p2 }, $mapControllerType->${removePoiMethod.name}($restrictionWrapperType)V
                    return-void
                """,
            )
        },
    )

    // Register mapController at end of <init> and at entry of onStart.
    val mapCtors = mapControllerClass.methods.filter { it.name == "<init>" }
    if (mapCtors.isEmpty()) throw PatchException("$mapControllerType has no constructor")
    for (ctor in mapCtors) {
        val insns = ctor.implementation?.instructions ?: continue
        val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        if (retIndices.isEmpty()) throw PatchException("$mapControllerType.<init> has no return-void")
        for (retIdx in retIndices.asReversed()) {
            ctor.addInstructionsAtLabel(
                retIdx,
                "invoke-static/range { p0 .. p0 }, $CLEAN_NAV->registerMapController(Ljava/lang/Object;)V",
            )
        }
    }
    val onStartInsns = onStartMethod.implementation!!.instructions
    if (onStartInsns.first().location.labels.isNotEmpty()) {
        throw PatchException("$mapControllerType.${onStartMethod.name} starts at a branch target")
    }
    onStartMethod.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $CLEAN_NAV->registerMapController(Ljava/lang/Object;)V",
    )
}

// 2. Road label declutter controller (RouteAwareRoadLabelsController / Laccc)
private fun BytecodePatchContext.patchRoadController() {
    val dumpMethod = RouteAwareRoadLabelsDumpFingerprint.method
    val roadControllerType = dumpMethod.definingClass
    val roadControllerClass = mutableClassDefBy(roadControllerType)
    val dumpMarkerIdx = RouteAwareRoadLabelsDumpFingerprint.instructionMatches.first().index
    val dumpInsns = dumpMethod.implementation!!.instructions.toList()

    val boolCalls = (0 until dumpMarkerIdx).mapNotNull { i ->
        dumpInsns[i].methodRef()?.takeIf {
            it.definingClass == roadControllerType && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
    }
    if (boolCalls.size < 2) {
        throw PatchException("expected >= 2 boolean calls before dump label in $roadControllerType, found ${boolCalls.size}")
    }
    val enabledRef = boolCalls[0]
    val onRouteRemovalRef = boolCalls[1]

    val densityRef = (0 until dumpMarkerIdx).firstNotNullOfOrNull { i ->
        dumpInsns[i].methodRef()?.takeIf {
            it.definingClass == roadControllerType && it.parameterTypes.isEmpty() &&
                it.returnType.startsWith("L") && it.returnType != "Ljava/util/List;"
        }
    } ?: throw PatchException("density getter call not found in $roadControllerType dump")
    val densityEnumType = densityRef.returnType

    val deboostListRef = (0 until dumpMarkerIdx).firstNotNullOfOrNull { i ->
        dumpInsns[i].methodRef()?.takeIf {
            it.definingClass == roadControllerType && it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;"
        }
    } ?: throw PatchException("deboost list getter call not found in $roadControllerType dump")

    fun roadMethodByRef(ref: MethodReference): MutableMethod = roadControllerClass.methods.singleOrNull {
        it.name == ref.name &&
            it.parameterTypes.map { p -> p.toString() } == ref.parameterTypes.map { p -> p.toString() } &&
            it.returnType == ref.returnType
    } ?: throw PatchException("method $ref not found on $roadControllerType")

    val enabledMethod = roadMethodByRef(enabledRef)
    val onRouteRemovalMethod = roadMethodByRef(onRouteRemovalRef)
    val densityMethod = roadMethodByRef(densityRef)
    val deboostListMethod = roadMethodByRef(deboostListRef)

    // Extract provider field + getter inside enabledMethod (C()Z) so uaOrigEnabled() avoids recursion.
    val enabledInsns = enabledMethod.implementation!!.instructions.toList()
    val enabledProviderField = enabledInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.IGET_OBJECT) insn.fieldRef()?.takeIf { it.definingClass == roadControllerType } else null
    } ?: throw PatchException("enabled provider field not found in $roadControllerType.${enabledMethod.name}")
    val enabledProviderGet = enabledInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.INVOKE_INTERFACE) {
            insn.methodRef()?.takeIf {
                it.definingClass == enabledProviderField.type && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
            }
        } else null
    } ?: throw PatchException("enabled provider getter not found on ${enabledProviderField.type}")

    // Resolve NO_CROSS_STREETS enum constant in densityEnumType.<clinit>
    val densityEnumClass = classDefByOrNull(densityEnumType)
        ?: throw PatchException("density enum class $densityEnumType not found")
    val densityClinit = densityEnumClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("$densityEnumType has no <clinit>")
    val densityClinitInsns = densityClinit.implementation!!.instructions.toList()
    val noCrossNameIdx = densityClinitInsns.indexOfFirst { it.stringLit() == "NO_CROSS_STREETS" }
    if (noCrossNameIdx < 0) throw PatchException("NO_CROSS_STREETS not found in $densityEnumType")
    val noCrossStreetsField = (noCrossNameIdx until minOf(densityClinitInsns.size, noCrossNameIdx + 6)).firstNotNullOfOrNull { i ->
        if (densityClinitInsns[i].opcode == Opcode.SPUT_OBJECT) {
            densityClinitInsns[i].fieldRef()?.takeIf { it.definingClass == densityEnumType && it.type == densityEnumType }
        } else null
    } ?: throw PatchException("NO_CROSS_STREETS field not stored in $densityEnumType")

    // From deboostListMethod (t()Ljava/util/List;), find cachedDeboostListField and makeDeboost(Lclao;I)Lbjxc;
    val deboostInsns = deboostListMethod.implementation!!.instructions.toList()
    val cachedDeboostListField = deboostInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.IGET_OBJECT) {
            insn.fieldRef()?.takeIf { it.definingClass == roadControllerType && it.type == "Ljava/util/List;" }
        } else null
    } ?: throw PatchException("cached deboost list field not found in ${deboostListMethod.name}")
    val makeDeboostRef = deboostInsns.firstNotNullOfOrNull { insn ->
        insn.methodRef()?.takeIf {
            it.definingClass == roadControllerType &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString().startsWith("L") &&
                it.parameterTypes[1].toString() == "I" &&
                it.returnType.startsWith("L")
        }
    } ?: throw PatchException("makeDeboost method not found in ${deboostListMethod.name}")
    val makeDeboostMethod = roadMethodByRef(makeDeboostRef)
    val priorityEnumType = makeDeboostRef.parameterTypes[0].toString()
    val annotationType = makeDeboostRef.returnType

    // Resolve the 5 road-priority enum constants from priorityEnumType.<clinit>
    val priorityEnumClass = classDefByOrNull(priorityEnumType)
        ?: throw PatchException("priority enum class $priorityEnumType not found")
    val priorityClinit = priorityEnumClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("$priorityEnumType has no <clinit>")
    val priorityClinitInsns = priorityClinit.implementation!!.instructions.toList()
    fun priorityConstant(constName: String): FieldReference {
        val idx = priorityClinitInsns.indexOfFirst { it.stringLit() == constName }
        if (idx < 0) throw PatchException("$constName not found in $priorityEnumType")
        return (idx until minOf(priorityClinitInsns.size, idx + 6)).firstNotNullOfOrNull { i ->
            if (priorityClinitInsns[i].opcode == Opcode.SPUT_OBJECT) {
                priorityClinitInsns[i].fieldRef()?.takeIf { it.definingClass == priorityEnumType && it.type == priorityEnumType }
            } else null
        } ?: throw PatchException("$constName static field not found in $priorityEnumType")
    }
    val priorityFields = listOf(
        priorityConstant("ROUTE_AWARE_ROAD_PRIORITY_NON_TRAFFIC"),
        priorityConstant("ROUTE_AWARE_ROAD_PRIORITY_TERMINAL"),
        priorityConstant("ROUTE_AWARE_ROAD_PRIORITY_LOCAL"),
        priorityConstant("ROUTE_AWARE_ROAD_PRIORITY_MINOR_ARTERIAL"),
        priorityConstant("ROUTE_AWARE_ROAD_PRIORITY_MAJOR_ARTERIAL"),
    )

    val executorField = roadControllerClass.fields.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/util/concurrent/Executor;"
    } ?: throw PatchException("expected one Executor field on $roadControllerType")

    fun Method.callsRoad(ref: MethodReference) =
        implementation?.instructions?.any { insn ->
            insn.methodRef()?.let {
                it.definingClass == roadControllerType && it.name == ref.name &&
                    it.parameterTypes.map { p -> p.toString() } == ref.parameterTypes.map { p -> p.toString() } &&
                    it.returnType == ref.returnType
            } == true
        } == true

    val updateMethod = roadControllerClass.methods.singleOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
            m.parameterTypes.size == 1 && m.parameterTypes[0].toString().startsWith("L") &&
            m.parameterTypes[0].toString() != "Landroid/os/Bundle;" &&
            m.callsRoad(deboostListRef) && m.callsRoad(densityRef) && m.callsRoad(onRouteRemovalRef)
    } ?: throw PatchException("updateMethod(Lajkq;)V not found on $roadControllerType")
    val lajkqType = updateMethod.parameterTypes[0].toString()

    val updateInsns = updateMethod.implementation!!.instructions.toList()
    val deboostCallInUpdate = updateInsns.indexOfFirst { insn ->
        insn.methodRef()?.let {
            it.definingClass == roadControllerType && it.name == deboostListRef.name && it.returnType == deboostListRef.returnType
        } == true
    }
    val activateMethod = (deboostCallInUpdate until minOf(updateInsns.size, deboostCallInUpdate + 15)).firstNotNullOfOrNull { i ->
        if (updateInsns[i].opcode == Opcode.INVOKE_INTERFACE) {
            updateInsns[i].methodRef()?.takeIf {
                it.definingClass == annotationType && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
        } else null
    } ?: throw PatchException("annotation activate()V call not found in $roadControllerType.${updateMethod.name}")

    val cachedRoadsField = roadControllerClass.fields.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == lajkqType
    } ?: throw PatchException("expected one field of type $lajkqType on $roadControllerType")

    val resetMethod = roadControllerClass.methods.singleOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.parameterTypes.isEmpty() &&
            m.callsRoad(deboostListRef) && m.callsRoad(onRouteRemovalRef) &&
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.INVOKE_INTERFACE && insn.methodRef()?.let {
                    it.definingClass == annotationType && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                        it.name != activateMethod.name
                } == true
            } == true
    } ?: throw PatchException("resetMethod()V not found on $roadControllerType")

    val resetInsns = resetMethod.implementation!!.instructions.toList()
    val deactivateMethod = resetInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.INVOKE_INTERFACE) {
            insn.methodRef()?.takeIf {
                it.definingClass == annotationType && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                    it.name != activateMethod.name
            }
        } else null
    } ?: throw PatchException("annotation deactivate()V call not found in $roadControllerType.${resetMethod.name}")
    val activeFlagField = resetInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.IPUT_BOOLEAN) {
            insn.fieldRef()?.takeIf { it.definingClass == roadControllerType && it.type == "Z" }
        } else null
    } ?: throw PatchException("active boolean field not found in $roadControllerType.${resetMethod.name}")

    val initSubMethod = roadControllerClass.methods.singleOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
            m.callsRoad(enabledRef)
    } ?: throw PatchException("initSubMethod(Bundle)V not found on $roadControllerType")

    val stopMethod = roadControllerClass.methods.singleOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.parameterTypes.isEmpty() &&
            m.callsRoad(enabledRef) &&
            m.implementation?.instructions?.any { insn ->
                insn.methodRef()?.let {
                    it.definingClass == roadControllerType && it.name == resetMethod.name && it.parameterTypes.isEmpty()
                } == true
            } == true
    } ?: throw PatchException("stopMethod()V not found on $roadControllerType")

    val destroyMethod = roadControllerClass.methods.singleOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.parameterTypes.isEmpty() &&
            m.callsRoad(enabledRef) &&
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.IPUT_OBJECT && insn.fieldRef()?.let {
                    it.definingClass == roadControllerType && it.name == cachedRoadsField.name
                } == true
            } == true
    } ?: throw PatchException("destroyMethod()V not found on $roadControllerType")

    val calloutUpdateMethod = roadControllerClass.methods.singleOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes[0].toString().startsWith("L") &&
            m.parameterTypes[1].toString() == "I" &&
            m.parameterTypes[2].toString() == "I"
    } ?: throw PatchException("calloutUpdateMethod(L...;II)V not found on $roadControllerType")

    // Synthetic helpers on roadControllerClass (Laccc)
    roadControllerClass.methods.add(
        ImmutableMethod(
            roadControllerType,
            "uaOrigEnabled",
            emptyList(),
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, $roadControllerType->${enabledProviderField.name}:${enabledProviderField.type}
                    invoke-interface { v0 }, ${enabledProviderField.type}->${enabledProviderGet.name}()Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Ljava/lang/Boolean;
                    invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v0
                    return v0
                """,
            )
        },
    )

    roadControllerClass.methods.add(
        ImmutableMethod(
            roadControllerType,
            "uaExecutor",
            emptyList(),
            "Ljava/util/concurrent/Executor;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, $roadControllerType->${executorField.name}:Ljava/util/concurrent/Executor;
                    return-object v0
                """,
            )
        },
    )

    val makeDeboostInvoke = invokeOpcode(makeDeboostMethod)
    roadControllerClass.methods.add(
        ImmutableMethod(
            roadControllerType,
            "uaCreateCleanDeboosts",
            emptyList(),
            "Ljava/util/List;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            val addDeboostCalls = priorityFields.joinToString("\n") { pf ->
                """
                    sget-object v2, $priorityEnumType->${pf.name}:$priorityEnumType
                    $makeDeboostInvoke { p0, v2, v1 }, $roadControllerType->${makeDeboostRef.name}(${priorityEnumType}I)$annotationType
                    move-result-object v2
                    invoke-interface { v2 }, $annotationType->${activateMethod.name}()V
                    invoke-interface { v0, v2 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
                """.trimIndent()
            }
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $roadControllerType->${cachedDeboostListField.name}:Ljava/util/List;
                    if-eqz v0, :build
                    invoke-interface { v0 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                    move-result-object v0
                    :loop
                    invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                    move-result v1
                    if-eqz v1, :clear
                    invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v1
                    if-eqz v1, :loop
                    check-cast v1, $annotationType
                    invoke-interface { v1 }, $annotationType->${deactivateMethod.name}()V
                    goto :loop
                    :clear
                    const/4 v0, 0x0
                    iput-object v0, p0, $roadControllerType->${cachedDeboostListField.name}:Ljava/util/List;
                    :build
                    new-instance v0, Ljava/util/ArrayList;
                    const/4 v1, 0x5
                    invoke-direct { v0, v1 }, Ljava/util/ArrayList;-><init>(I)V
                    # 0x4f (79) matches Maps' road-label deboost suppression tier passed to makeDeboost().
                    const/16 v1, 0x4f
                    $addDeboostCalls
                    return-object v0
                """,
            )
        },
    )

    roadControllerClass.methods.add(
        ImmutableMethod(
            roadControllerType,
            "uaDeactivateAnnotations",
            listOf(ImmutableMethodParameter("Ljava/util/List;", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p1, :done
                    invoke-interface { p1 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                    move-result-object v0
                    :loop
                    invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                    move-result v1
                    if-eqz v1, :done
                    invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                    move-result-object v1
                    if-eqz v1, :loop
                    check-cast v1, $annotationType
                    invoke-interface { v1 }, $annotationType->${deactivateMethod.name}()V
                    goto :loop
                    :done
                    return-void
                """,
            )
        },
    )

    val initSubInvoke = invokeOpcode(initSubMethod)
    val updateInvoke = invokeOpcode(updateMethod)
    val resetInvoke = invokeOpcode(resetMethod)
    roadControllerClass.methods.add(
        ImmutableMethod(
            roadControllerType,
            "uaReplayRoadBoost",
            listOf(ImmutableMethodParameter("Z", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p1, :disable
                    const/4 v0, 0x0
                    $initSubInvoke { p0, v0 }, $roadControllerType->${initSubMethod.name}(Landroid/os/Bundle;)V
                    const/4 v0, 0x1
                    iput-boolean v0, p0, $roadControllerType->${activeFlagField.name}:Z
                    iget-object v0, p0, $roadControllerType->${cachedRoadsField.name}:$lajkqType
                    if-eqz v0, :done
                    $updateInvoke { p0, v0 }, $roadControllerType->${updateMethod.name}($lajkqType)V
                    :done
                    return-void
                    :disable
                    $resetInvoke { p0 }, $roadControllerType->${resetMethod.name}()V
                    return-void
                """,
            )
        },
    )

    roadControllerClass.methods.add(
        ImmutableMethod(
            roadControllerType,
            "uaRegisterRoad",
            emptyList(),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    sget-object v0, $densityEnumType->${noCrossStreetsField.name}:$densityEnumType
                    invoke-static { p0, v0 }, $CLEAN_NAV->registerRoadController(Ljava/lang/Object;Ljava/lang/Object;)V
                    return-void
                """,
            )
        },
    )

    // Hook Laccc constructors
    val roadCtors = roadControllerClass.methods.filter { it.name == "<init>" }
    if (roadCtors.isEmpty()) throw PatchException("$roadControllerType has no constructor")
    for (ctor in roadCtors) {
        val insns = ctor.implementation?.instructions ?: continue
        val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        if (retIndices.isEmpty()) throw PatchException("$roadControllerType.<init> has no return-void")
        for (retIdx in retIndices.asReversed()) {
            ctor.addInstructionsAtLabel(
                retIdx,
                "invoke-direct/range { p0 .. p0 }, $roadControllerType->uaRegisterRoad()V",
            )
        }
    }

    // Hook C()Z -> shouldEnableRoadController(orig) across all returns
    run {
        val insns = enabledMethod.implementation!!.instructions
        val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN }
        if (retIndices.isEmpty()) throw PatchException("${enabledMethod.name}() has no return")
        for (retIdx in retIndices.asReversed()) {
            val r = (insns[retIdx] as OneRegisterInstruction).registerA
            if (r > 255) throw PatchException("${enabledMethod.name}() return register v$r out of range")
            enabledMethod.addInstructionsAtLabel(
                retIdx,
                """
                    invoke-static/range { v$r .. v$r }, $CLEAN_NAV->shouldEnableRoadController(Z)Z
                    move-result v$r
                """,
            )
        }
    }

    // Hook q()Lcfyb; -> cleanDensity(orig) across all returns
    run {
        val insns = densityMethod.implementation!!.instructions
        val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        if (retIndices.isEmpty()) throw PatchException("${densityMethod.name}() has no return-object")
        for (retIdx in retIndices.asReversed()) {
            val r = (insns[retIdx] as OneRegisterInstruction).registerA
            if (r > 255) throw PatchException("${densityMethod.name}() return register v$r out of range")
            densityMethod.addInstructionsAtLabel(
                retIdx,
                """
                    invoke-static/range { v$r .. v$r }, $CLEAN_NAV->cleanDensity(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$r
                    check-cast v$r, $densityEnumType
                """,
            )
        }
    }

    // Hook A()Z -> cleanOnRouteRemoval(orig) across all returns
    run {
        val insns = onRouteRemovalMethod.implementation!!.instructions
        val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN }
        if (retIndices.isEmpty()) throw PatchException("${onRouteRemovalMethod.name}() has no return")
        for (retIdx in retIndices.asReversed()) {
            val r = (insns[retIdx] as OneRegisterInstruction).registerA
            if (r > 255) throw PatchException("${onRouteRemovalMethod.name}() return register v$r out of range")
            onRouteRemovalMethod.addInstructionsAtLabel(
                retIdx,
                """
                    invoke-static/range { v$r .. v$r }, $CLEAN_NAV->cleanOnRouteRemoval(Z)Z
                    move-result v$r
                """,
            )
        }
    }

    // Hook t()Ljava/util/List; -> return emptyList when CleanNav.shouldFilter()
    run {
        deboostListMethod.requireLocalRegister(1)
        val first = deboostListMethod.implementation!!.instructions.first()
        if (first.location.labels.isNotEmpty()) throw PatchException("${deboostListMethod.name}() starts at a branch target")
        deboostListMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $CLEAN_NAV->shouldFilter()Z
                move-result v0
                if-eqz v0, :orig
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("orig", first),
        )
    }

    // Hook l(Lajkq;)V and o(Lycq;II)V: guard entry with allowRoadDeclutter(origC)
    for (declutterTarget in listOf(updateMethod, calloutUpdateMethod)) {
        declutterTarget.requireLocalRegister(1)
        val first = declutterTarget.implementation!!.instructions.first()
        if (first.location.labels.isNotEmpty()) throw PatchException("${declutterTarget.name}() starts at a branch target")
        declutterTarget.addInstructionsWithLabels(
            0,
            """
                invoke-direct/range { p0 .. p0 }, $roadControllerType->uaOrigEnabled()Z
                move-result v0
                invoke-static { v0 }, $CLEAN_NAV->allowRoadDeclutter(Z)Z
                move-result v0
                if-nez v0, :run
                return-void
            """,
            ExternalLabel("run", first),
        )
    }

    // Hook g()V and d()V teardown notifications
    for (teardown in listOf(stopMethod, destroyMethod)) {
        if (teardown.implementation!!.instructions.first().location.labels.isNotEmpty()) {
            throw PatchException("$roadControllerType.${teardown.name} starts at a branch target")
        }
        teardown.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CLEAN_NAV->onRoadControllerTeardown(Ljava/lang/Object;)V",
        )
    }
}
