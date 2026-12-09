package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

internal fun BytecodePatchContext.applyGmsCoreMaps() {
    // 1. Places Map photo grid scroll jump (compute parameter registers dynamically)
    PlacesMapScrollJumpFingerprint.methodOrNull?.let { method ->
        val mutableClass = mutableClassDefBy(method.definingClass)
        val mutableMethod = mutableClass.findMutableMethodOf(method)
        val impl = method.implementation
        if (impl != null && impl.registerCount >= 3) {
            val posReg = impl.registerCount - 2
            val offReg = impl.registerCount - 1
            if (posReg < 16 && offReg < 16) {
                mutableMethod.addInstruction(
                    0,
                    "invoke-static {v$posReg}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->adjustScrollPosition(I)I",
                )
                mutableMethod.addInstruction(1, "move-result v$posReg")
                mutableMethod.addInstruction(
                    2,
                    "invoke-static {v$posReg, v$offReg}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->adjustScrollOffset(II)I",
                )
                mutableMethod.addInstruction(3, "move-result v$offReg")
            } else {
                mutableMethod.addInstruction(
                    0,
                    "invoke-static/range {v$posReg .. v$posReg}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->adjustScrollPosition(I)I",
                )
                mutableMethod.addInstruction(1, "move-result v$posReg")
                mutableMethod.addInstruction(
                    2,
                    "invoke-static/range {v$posReg .. v$offReg}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->adjustScrollOffset(II)I",
                )
                mutableMethod.addInstruction(3, "move-result v$offReg")
            }
        }
    }

    // 2. Map Explore bottom sheet header photo count (match external boolean flag + if-nez structurally)
    MapExploreDateRangeFingerprint.methodOrNull?.let { method ->
        val mutableClass = mutableClassDefBy(method.definingClass)
        val mutableMethod = mutableClass.findMutableMethodOf(method)
        val impl = method.implementation
        if (impl != null) {
            val insns = impl.instructions.toList()
            val ifNezIndex = (0 until insns.size - 1).firstOrNull { idx ->
                val cur = insns[idx]
                val nxt = insns[idx + 1]
                cur.opcode == Opcode.IGET_BOOLEAN &&
                    nxt.opcode == Opcode.IF_NEZ &&
                    ((cur as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass != method.definingClass
            }?.plus(1) ?: -1
            if (ifNezIndex != -1) {
                mutableMethod.replaceInstruction(ifNezIndex, "nop")
            }
        }
    }

    // 3. Hook photos.killswitch_info_panel_map to prevent crash when MicroG lacks location or map styles
    KillswitchInfoPanelMapFingerprint.methodOrNull?.let { clinitMethod ->
        var foundDist = -1
        var targetField: FieldReference? = null
        clinitMethod.implementation?.instructions?.forEach { instr ->
            val ref = (instr as? ReferenceInstruction)?.reference
            if (ref is StringReference && ref.string == "photos.killswitch_info_panel_map") {
                foundDist = 0
            } else if (foundDist in 0..15 && ref is FieldReference && instr.opcode.name.startsWith("sput", ignoreCase = true)) {
                targetField = ref
                foundDist = -1
            } else if (foundDist >= 0) {
                foundDist++
            }
        }

        if (targetField != null) {
            val killswitchClassDef = classDefBy(clinitMethod.definingClass)
            val supplierClassTypes = mutableSetOf<String>()
            killswitchClassDef.methods.filter { it.name == "<init>" }.forEach { initMethod ->
                initMethod.implementation?.instructions?.forEach { instr ->
                    val ref = (instr as? ReferenceInstruction)?.reference
                    if (ref is TypeReference) {
                        val type = ref.type
                        if (!type.startsWith("Landroid/") && !type.startsWith("Ljava/") && !type.contains("Context")) {
                            supplierClassTypes.add(type)
                        }
                    }
                }
            }

            fun patchMethodIfMatches(cDef: ClassDef, method: Method): Boolean {
                val impl = method.implementation ?: return false
                val instructions = impl.instructions.toList()
                var sgetDistance = -1
                var patched = false
                instructions.forEachIndexed { index, instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference
                    if (ref is FieldReference && ref.definingClass == targetField.definingClass && ref.name == targetField.name && instruction.opcode.name.startsWith("sget", ignoreCase = true)) {
                        sgetDistance = 0
                    } else if (sgetDistance in 0..5 && ref is MethodReference && ref.returnType == "Z" && instruction.opcode.name.startsWith("invoke", ignoreCase = true)) {
                        sgetDistance = -1
                        val nextIndex = index + 1
                        if (nextIndex < instructions.size) {
                            val nextIns = instructions[nextIndex]
                            if (nextIns is OneRegisterInstruction && nextIns.opcode.name.startsWith("move-result", ignoreCase = true)) {
                                val reg = nextIns.registerA
                                val mutableMethod = mutableClassDefBy(cDef).findMutableMethodOf(method)
                                mutableMethod.addInstruction(
                                    nextIndex + 1,
                                    "invoke-static {v$reg}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->isInfoPanelMapKillswitched(Z)Z",
                                )
                                mutableMethod.addInstruction(
                                    nextIndex + 2,
                                    "move-result v$reg",
                                )
                                patched = true
                            }
                        }
                    } else if (sgetDistance >= 0) {
                        sgetDistance++
                    }
                }
                return patched
            }

            for (supplierType in supplierClassTypes) {
                classDefByOrNull(supplierType)?.let { sClass ->
                    var didPatch = false
                    sClass.methods.forEach { m ->
                        if (patchMethodIfMatches(sClass, m)) didPatch = true
                    }
                    if (didPatch) return@let
                }
            }
        }
    }

    // 4. CurrentLocationMixin hooks & patch-time PhotosMapHelper symbol bindings
    val currentLocationMethodOnViewCreated = CurrentLocationMixinOnViewCreatedFingerprint.method
    val currentLocationClassDef = classDefBy(currentLocationMethodOnViewCreated.definingClass)
    val currentLocationClass = mutableClassDefBy(currentLocationClassDef)

    val currentLocationMethodA = currentLocationClass.methods.first {
        it.name != "<init>" && it.name != "<clinit>" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    currentLocationMethodA.apply {
        addInstruction(
            0,
            "invoke-static {p0}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->handleCurrentLocation(Ljava/lang/Object;)V",
        )
        addInstruction(
            1,
            "return-void",
        )
    }

    currentLocationMethodOnViewCreated.addInstruction(
        0,
        "invoke-static {p0}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->initMapLocation(Ljava/lang/Object;)V",
    )

    val currentLocationMethodB = currentLocationClass.methods.first {
        it.name != "<init>" && it.parameterTypes.toList() == listOf("Z") && it.returnType == "V"
    }
    currentLocationMethodB.addInstruction(
        0,
        "invoke-static {p0, p1}, Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;->onCurrentLocationMixinTintUpdated(Ljava/lang/Object;Z)V",
    )

    // Bind CurrentLocationMixin, GoogleMap wrapper, and CameraUpdateFactory symbols at patch time
    val mapHelperClass = mutableClassDefBy("Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;")
    fun bindMap(getterName: String, value: String?) {
        if (!value.isNullOrEmpty()) {
            mapHelperClass.methods.firstOrNull { it.name == getterName }?.returnEarly(value)
        }
    }

    val mixinContextField = currentLocationClassDef.fields.firstOrNull {
        it.type == "Landroid/content/Context;"
    }?.name
    val mixinFabField = currentLocationClassDef.fields.firstOrNull {
        it.type.contains("FloatingActionButton") || it.type.contains("ImageView")
    }?.name
    val mixinFocusedField = currentLocationMethodB.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        if (ins.opcode == Opcode.IGET_BOOLEAN && ins is ReferenceInstruction) {
            val fr = ins.reference as? FieldReference
            if (fr?.definingClass == currentLocationClassDef.type) fr.name else null
        } else null
    }
    val mixinMyLocField = currentLocationMethodOnViewCreated.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        if (ins.opcode == Opcode.IPUT_BOOLEAN && ins is ReferenceInstruction) {
            val fr = ins.reference as? FieldReference
            if (fr?.definingClass == currentLocationClassDef.type) fr.name else null
        } else null
    }
    val mixinPendingField = currentLocationClassDef.fields.firstOrNull {
        it.type == "Z" && it.name != mixinFocusedField && it.name != mixinMyLocField
    }?.name

    val saveStateMethod = currentLocationClassDef.methods.firstOrNull { m ->
        m.parameterTypes.toList() == listOf("Landroid/os/Bundle;") &&
            m.implementation?.instructions?.any { ins ->
                (ins as? ReferenceInstruction)?.reference.let { it is StringReference && it.string == "state_current_location_focused" }
            } == true
    }
    val mixinMapFieldRef = saveStateMethod?.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        if (ins.opcode == Opcode.IGET_OBJECT && ins is ReferenceInstruction) {
            val fr = ins.reference as? FieldReference
            if (fr?.definingClass == currentLocationClassDef.type && !fr.type.startsWith("Landroid/")) fr else null
        } else null
    }

    val mapSetMyLocationMethod = mixinMapFieldRef?.type?.let { mapType ->
        classDefByOrNull(mapType)?.methods?.firstOrNull { m ->
            m.name != "<init>" && m.parameterTypes.toList() == listOf("Z") && m.returnType == "V"
        }?.name
    }

    var camFactoryClassName: String? = null
    var camFactoryZoomMethod: String? = null
    classDefForEach { cd ->
        if (camFactoryClassName != null) return@classDefForEach
        if (cd.type.startsWith("Lapp/morphe/")) return@classDefForEach
        for (m in cd.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Lcom/google/android/gms/maps/model/LatLng;" &&
                m.parameterTypes[1].toString() == "F" &&
                m.returnType.startsWith("L")
            ) {
                camFactoryClassName = cd.type.removePrefix("L").removeSuffix(";").replace('/', '.')
                camFactoryZoomMethod = m.name
                break
            }
        }
    }

    bindMap("getBoundMixinContextField", mixinContextField)
    bindMap("getBoundMixinFabField", mixinFabField)
    bindMap("getBoundMixinFocusedField", mixinFocusedField)
    bindMap("getBoundMixinPendingField", mixinPendingField)
    bindMap("getBoundMixinMapField", mixinMapFieldRef?.name)
    bindMap("getBoundMixinTintMethod", currentLocationMethodB.name)
    val mapCameraIdleMethod = MapCameraIdleFingerprint.methodOrNull?.name
    bindMap("getBoundMapSetMyLocationMethod", mapSetMyLocationMethod)
    bindMap("getBoundMapExploreCameraIdleMethod", mapCameraIdleMethod)
    bindMap("getBoundCameraUpdateFactoryClass", camFactoryClassName)
    bindMap("getBoundCameraUpdateZoomMethod", camFactoryZoomMethod)

    Logger.getLogger("GmsCoreMaps").info(
        "Bound PhotosMapHelper symbols (mixin=${currentLocationClassDef.type}, ctx=$mixinContextField, fab=$mixinFabField, focused=$mixinFocusedField, pending=$mixinPendingField, map=${mixinMapFieldRef?.name}, tint=${currentLocationMethodB.name}, setMyLoc=$mapSetMyLocationMethod, camFactory=$camFactoryClassName#$camFactoryZoomMethod)",
    )
}
