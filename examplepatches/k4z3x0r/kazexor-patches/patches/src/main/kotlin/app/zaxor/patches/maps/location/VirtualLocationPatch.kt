package app.zaxor.patches.maps.location

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIRTUAL_LOC = "Lapp/zaxor/extension/maps/MapsVirtualLocation;"
private const val TRANSFORM_SIG = "$VIRTUAL_LOC->transform(Landroid/location/Location;)Landroid/location/Location;"
private const val TRANSFORM_LIST_SIG = "$VIRTUAL_LOC->transformList(Ljava/util/List;)Ljava/util/List;"
private const val LAST_KNOWN_SIG =
    "$VIRTUAL_LOC->getLastKnownLocation(Landroid/location/LocationManager;Ljava/lang/String;)Landroid/location/Location;"

/**
 * In-App Virtual GPS & Location Privacy Mask (100% Non-Root, zero Mock Location developer settings).
 * Intercepts Maps' Android LocationListener callbacks, LocationManager.getLastKnownLocation calls,
 * and GMS LocationResult getters to optionally apply a deterministic Privacy Jitter offset or
 * Teleport Pin inside Maps' process. Starts OFF by default in Customization.
 */
@Suppress("unused")
val virtualLocationPatch = bytecodePatch(
    name = "Virtual GPS & location privacy",
    description = "Adds optional in-app Privacy Jitter (±250 m to ±2 km) and Teleport Pin modes inside Maps " +
        "without root or Android Mock Location settings. Starts OFF in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val listenerClasses = mutableListOf<Pair<String, Method>>()
        val batchListenerClasses = mutableListOf<Pair<String, Method>>()
        val lastKnownSites = mutableListOf<Pair<String, Method>>()
        val gmsResultSites = mutableListOf<Pair<String, Method>>()

        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            val isListener = "Landroid/location/LocationListener;" in cls.interfaces
            for (m in cls.methods) {
                val ins = m.implementation?.instructions ?: continue
                if (isListener && m.name == "onLocationChanged" && m.returnType == "V" && ins.count() > 1) {
                    val params = m.parameterTypes.map(CharSequence::toString)
                    if (params == listOf("Landroid/location/Location;")) {
                        listenerClasses += cls.type to m
                    } else if (params == listOf("Ljava/util/List;")) {
                        batchListenerClasses += cls.type to m
                    }
                }
                if (ins.any { it.isGetLastKnownLocation() }) {
                    lastKnownSites += cls.type to m
                }
                if (ins.any { it.isGmsLocationResultGet() || it.isGmsLocationResultListGet() }) {
                    gmsResultSites += cls.type to m
                }
            }
        }

        if (listenerClasses.isEmpty()) {
            throw PatchException("Virtual GPS: no non-trivial Android LocationListener.onLocationChanged found")
        }

        // 1a. Intercept Android LocationListener.onLocationChanged(Location)
        for ((clsType, found) in listenerClasses) {
            val mut = mutableClassDefBy(clsType).methods.single {
                it.name == found.name && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/location/Location;")
            }
            mut.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $TRANSFORM_SIG
                    move-result-object p1
                """.trimIndent(),
            )
        }

        // 1b. Intercept API 31+ batched LocationListener.onLocationChanged(List<Location>)
        for ((clsType, found) in batchListenerClasses) {
            val mut = mutableClassDefBy(clsType).methods.single {
                it.name == found.name && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
            }
            mut.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $TRANSFORM_LIST_SIG
                    move-result-object p1
                """.trimIndent(),
            )
        }

        // 2. Shim LocationManager.getLastKnownLocation(String)
        for ((clsType, found) in lastKnownSites) {
            val mut = mutableClassDefBy(clsType).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val code = mut.implementation!!.instructions
            for (idx in code.indices.filter { code[it].isGetLastKnownLocation() }) {
                val ins = code[idx]
                val replacement = when (ins) {
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + 1} }, $LAST_KNOWN_SIG"
                    is FiveRegisterInstruction ->
                        "invoke-static { v${ins.registerC}, v${ins.registerD} }, $LAST_KNOWN_SIG"
                    else -> throw PatchException("Virtual GPS: unexpected getLastKnownLocation shape in $clsType->${mut.name}")
                }
                mut.replaceInstruction(idx, replacement)
            }
        }

        // 3. Intercept GMS Fused LocationResult -> Location & List<Location> getters
        for ((clsType, found) in gmsResultSites) {
            val mut = mutableClassDefBy(clsType).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val code = mut.implementation!!.instructions.toList()
            val targets = code.indices.filter { idx ->
                (code[idx].isGmsLocationResultGet() || code[idx].isGmsLocationResultListGet()) &&
                    code.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
            }
            for (idx in targets.asReversed()) {
                val reg = (code[idx + 1] as OneRegisterInstruction).registerA
                val sig = if (code[idx].isGmsLocationResultListGet()) TRANSFORM_LIST_SIG else TRANSFORM_SIG
                mut.addInstructions(
                    idx + 2,
                    """
                        invoke-static/range { v$reg .. v$reg }, $sig
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }

        markZaxorPatched("virtualLocationPatched")
    }
}

private fun Instruction.isGetLastKnownLocation(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val mr = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return mr.definingClass == "Landroid/location/LocationManager;" &&
        mr.name == "getLastKnownLocation" &&
        mr.returnType == "Landroid/location/Location;" &&
        mr.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
}

private fun Instruction.isGmsLocationResultGet(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val mr = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return mr.definingClass == "Lcom/google/android/gms/location/LocationResult;" &&
        mr.returnType == "Landroid/location/Location;" &&
        mr.parameterTypes.isEmpty()
}

private fun Instruction.isGmsLocationResultListGet(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val mr = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return mr.definingClass == "Lcom/google/android/gms/location/LocationResult;" &&
        mr.returnType == "Ljava/util/List;" &&
        mr.parameterTypes.isEmpty()
}
