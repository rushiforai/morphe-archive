package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.googlephotos.misc.*
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.*
import java.util.logging.Logger

private const val MAP_HELPER = "Lapp/morphe/extension/shared/patches/map/PhotosMapHelper;"

internal fun BytecodePatchContext.applyGmsCoreMaps() {
    // 1. Places Map photo grid scroll jump
    PlacesMapScrollJumpFingerprint.methodOrNull?.let { method ->
        val impl = method.implementation
        if (impl != null && impl.registerCount >= 3) {
            val posReg = impl.registerCount - 2
            val offReg = impl.registerCount - 1
            val mm = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
            val adjPos = if (posReg < 16) "invoke-static {v$posReg}" else "invoke-static/range {v$posReg .. v$posReg}"
            val adjOff = if (posReg < 16 && offReg < 16) "invoke-static {v$posReg, v$offReg}" else "invoke-static/range {v$posReg .. v$offReg}"
            mm.addInstruction(0, "$adjPos, $MAP_HELPER->adjustScrollPosition(I)I")
            mm.addInstruction(1, "move-result v$posReg")
            mm.addInstruction(2, "$adjOff, $MAP_HELPER->adjustScrollOffset(II)I")
            mm.addInstruction(3, "move-result v$offReg")
        }
    }

    // 2. Map Explore bottom sheet header photo count
    MapExploreDateRangeFingerprint.methodOrNull?.let { method ->
        val insns = method.implementation?.instructions?.toList() ?: return@let
        val ifNezIdx = (0 until insns.size - 1).firstOrNull { i ->
            insns[i].opcode == Opcode.IGET_BOOLEAN && insns[i + 1].opcode == Opcode.IF_NEZ &&
                insns[i].getReference<FieldReference>()?.definingClass != method.definingClass
        }?.plus(1)
        if (ifNezIdx != null) mutableClassDefBy(method.definingClass).findMutableMethodOf(method).replaceInstruction(ifNezIdx, "nop")
    }

    // 3. Hook photos.killswitch_info_panel_map for MicroG safety
    KillswitchInfoPanelMapFingerprint.methodOrNull?.let { clinitMethod ->
        var foundDist = -1
        var targetField: FieldReference? = null
        clinitMethod.implementation?.instructions?.forEach { ins ->
            when {
                ins.getReference<StringReference>()?.string == "photos.killswitch_info_panel_map" -> foundDist = 0
                foundDist in 0..15 && ins.opcode.name.startsWith("sput", ignoreCase = true) && ins.getReference<FieldReference>() != null -> {
                    targetField = ins.getReference<FieldReference>()
                    foundDist = -1
                }
                foundDist >= 0 -> foundDist++
            }
        }
        val tf = targetField ?: return@let
        val supplierTypes = classDefBy(clinitMethod.definingClass).methods.filter { it.name == "<init>" }.flatMap { init ->
            init.implementation?.instructions?.mapNotNull { ins ->
                ins.getReference<TypeReference>()?.type?.takeIf { !it.startsWith("Landroid/") && !it.startsWith("Ljava/") && "Context" !in it }
            }.orEmpty()
        }.toSet()

        fun patchMethodIfMatches(cDef: ClassDef, method: Method): Boolean {
            val insns = method.implementation?.instructions?.toList() ?: return false
            var sgetDist = -1
            // Collect first, insert afterwards from the last match backwards: inserting while scanning
            // would shift every later index of this (already captured) instruction list.
            val hooks = mutableListOf<Pair<Int, Int>>() // insert index to result register
            insns.forEachIndexed { idx, ins ->
                val fr = ins.getReference<FieldReference>()
                val mr = ins.getReference<MethodReference>()
                when {
                    fr != null && fr.definingClass == tf.definingClass && fr.name == tf.name && ins.opcode.name.startsWith("sget", ignoreCase = true) -> sgetDist = 0
                    sgetDist in 0..5 && mr != null && mr.returnType == "Z" && ins.opcode.name.startsWith("invoke", ignoreCase = true) -> {
                        sgetDist = -1
                        val next = insns.getOrNull(idx + 1)
                        if (next is OneRegisterInstruction && next.opcode.name.startsWith("move-result", ignoreCase = true)) {
                            hooks += (idx + 2) to next.registerA
                        }
                    }
                    sgetDist >= 0 -> sgetDist++
                }
            }
            if (hooks.isEmpty()) return false
            val mm = mutableClassDefBy(cDef).findMutableMethodOf(method)
            hooks.asReversed().forEach { (at, reg) ->
                // invoke-static only encodes v0..v15; higher registers need the range form.
                val call = if (reg <= 15) "invoke-static {v$reg}" else "invoke-static/range {v$reg .. v$reg}"
                mm.addInstruction(at, "$call, $MAP_HELPER->isInfoPanelMapKillswitched(Z)Z")
                mm.addInstruction(at + 1, "move-result v$reg")
            }
            return true
        }
        supplierTypes.forEach { sType ->
            val sClass = classDefByOrNull(sType) ?: return@forEach
            if (sClass.methods.count { patchMethodIfMatches(sClass, it) } > 0) return@let
        }
    }

    // 4. CurrentLocationMixin hooks & PhotosMapHelper symbol bindings
    val currentLocationMethodOnViewCreated = CurrentLocationMixinOnViewCreatedFingerprint.method
    val currentLocationClassDef = classDefBy(currentLocationMethodOnViewCreated.definingClass)
    val currentLocationClass = mutableClassDefBy(currentLocationClassDef)

    currentLocationClass.methods.first {
        it.name != "<init>" && it.name != "<clinit>" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }.apply {
        addInstruction(0, "invoke-static {p0}, $MAP_HELPER->handleCurrentLocation(Ljava/lang/Object;)V")
        addInstruction(1, "return-void")
    }
    currentLocationMethodOnViewCreated.addInstruction(0, "invoke-static {p0}, $MAP_HELPER->initMapLocation(Ljava/lang/Object;)V")

    val currentLocationMethodB = currentLocationClass.methods.first {
        it.name != "<init>" && it.parameterTypes.toList() == listOf("Z") && it.returnType == "V"
    }
    currentLocationMethodB.addInstruction(0, "invoke-static {p0, p1}, $MAP_HELPER->onCurrentLocationMixinTintUpdated(Ljava/lang/Object;Z)V")

    val mixinContextField = currentLocationClassDef.fields.firstOrNull { it.type == "Landroid/content/Context;" }?.name
    val mixinFabField = currentLocationClassDef.fields.firstOrNull { "FloatingActionButton" in it.type || "ImageView" in it.type }?.name
    val mixinFocusedField = currentLocationMethodB.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        if (ins.opcode == Opcode.IGET_BOOLEAN) ins.getReference<FieldReference>()?.takeIf { it.definingClass == currentLocationClassDef.type }?.name else null
    }
    val mixinMyLocField = currentLocationMethodOnViewCreated.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        if (ins.opcode == Opcode.IPUT_BOOLEAN) ins.getReference<FieldReference>()?.takeIf { it.definingClass == currentLocationClassDef.type }?.name else null
    }
    val mixinPendingField = currentLocationClassDef.fields.firstOrNull {
        it.type == "Z" && it.name != mixinFocusedField && it.name != mixinMyLocField
    }?.name

    val saveStateMethod = currentLocationClassDef.methods.firstOrNull {
        it.parameterTypes.toList() == listOf("Landroid/os/Bundle;") && it.referencesString("state_current_location_focused")
    }
    val mixinMapFieldRef = saveStateMethod?.implementation?.instructions?.firstNotNullOfOrNull { ins ->
        if (ins.opcode == Opcode.IGET_OBJECT) {
            ins.getReference<FieldReference>()?.takeIf { it.definingClass == currentLocationClassDef.type && !it.type.startsWith("Landroid/") }
        } else null
    }
    val mapSetMyLocationMethod = mixinMapFieldRef?.type?.let { mapType ->
        classDefByOrNull(mapType)?.methods?.firstOrNull {
            it.name != "<init>" && it.parameterTypes.toList() == listOf("Z") && it.returnType == "V"
        }?.name
    }

    var camFactoryClassName: String? = null
    var camFactoryZoomMethod: String? = null
    classDefForEach { cd ->
        if (camFactoryClassName != null || cd.type.startsWith("Lapp/morphe/")) return@classDefForEach
        cd.methods.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == "Lcom/google/android/gms/maps/model/LatLng;" &&
                it.parameterTypes[1].toString() == "F" && it.returnType.startsWith("L")
        }?.let { m ->
            camFactoryClassName = descriptorToClassName(cd.type)
            camFactoryZoomMethod = m.name
        }
    }

    mutableClassDefBy(MAP_HELPER).bindGetters(
        "getBoundMixinContextField" to mixinContextField,
        "getBoundMixinFabField" to mixinFabField,
        "getBoundMixinFocusedField" to mixinFocusedField,
        "getBoundMixinPendingField" to mixinPendingField,
        "getBoundMixinMapField" to mixinMapFieldRef?.name,
        "getBoundMixinTintMethod" to currentLocationMethodB.name,
        "getBoundMapSetMyLocationMethod" to mapSetMyLocationMethod,
        "getBoundMapExploreCameraIdleMethod" to MapCameraIdleFingerprint.methodOrNull?.name,
        "getBoundCameraUpdateFactoryClass" to camFactoryClassName,
        "getBoundCameraUpdateZoomMethod" to camFactoryZoomMethod,
    )

    Logger.getLogger("GmsCoreMaps").info(
        "Bound PhotosMapHelper symbols (mixin=${currentLocationClassDef.type}, ctx=$mixinContextField, fab=$mixinFabField, focused=$mixinFocusedField, pending=$mixinPendingField, map=${mixinMapFieldRef?.name}, tint=${currentLocationMethodB.name}, setMyLoc=$mapSetMyLocationMethod, camFactory=$camFactoryClassName#$camFactoryZoomMethod)",
    )
}
