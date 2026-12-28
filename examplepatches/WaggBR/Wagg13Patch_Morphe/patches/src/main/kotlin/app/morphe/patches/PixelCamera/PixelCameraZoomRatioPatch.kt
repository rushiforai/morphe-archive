// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraZoomRatioPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BUILDER = "Landroid/hardware/camera2/CaptureRequest\$Builder;"
private const val HELPER =
    "Lapp/morphe/extension/pixelcamera/SfZoom;->set(Landroid/hardware/camera2/CaptureRequest\$Builder;" +
        "Landroid/hardware/camera2/CaptureRequest\$Key;Ljava/lang/Object;)V"

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isBuilderSet(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == BUILDER && ref.name == "set" && ref.parameterTypes.size == 2
}

@Suppress("unused")
val pixelCameraZoomRatioPatch = patch(
    description = "Prepara lo \"zoom come OnePlus\": tutte le impostazioni delle richieste di scatto passano da " +
        "un controllo che, se l'opzione è accesa in SF patches, trasforma il ritaglio dello zoom in zoom ratio " +
        "(come fa l'app OnePlus), così il driver sceglie l'obiettivo e ritaglia la tele correttamente. " +
        "Spenta di default: senza l'opzione attiva non cambia niente.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    dependsOn(pixelCameraLogicalCameraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.isBuilderSet() } == true }) {
                targets += classDef.type
            }
        }
        var count = 0
        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.withIndex().filter { it.value.isBuilderSet() }.forEach { (i, ins) ->
                    val smali = if (ins is RegisterRangeInstruction) {
                        val first = ins.startRegister
                        "invoke-static/range { v$first .. v${first + 2} }, $HELPER"
                    } else {
                        val f = ins as FiveRegisterInstruction
                        "invoke-static { v${f.registerC}, v${f.registerD}, v${f.registerE} }, $HELPER"
                    }
                    method.replaceInstruction(i, smali)
                    count++
                }
            }
        }
        check(count > 0) { "Nessuna impostazione delle richieste di scatto trovata." }
    }
}
