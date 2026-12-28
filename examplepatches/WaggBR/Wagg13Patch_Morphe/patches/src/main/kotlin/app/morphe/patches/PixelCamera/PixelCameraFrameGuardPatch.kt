// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraFrameGuardPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CURATOR = "Lcom/google/android/libraries/vision/smartcapture/BurstCurator;"
private const val GUARD = "Lapp/morphe/extension/pixelcamera/SfFrameGuard;"
private const val ARGS = "JLjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IILjava/nio/ByteBuffer;IIII[BI"

private fun Instruction.curatorCall(): String? {
    if (opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != CURATOR) return null
    return when (ref.name) {
        "nativeProcessYUV" -> "processYUV(Ljava/lang/Object;$ARGS)[B"
        "nativeProcessYUVWithPolicy" -> "processYUVWithPolicy(Ljava/lang/Object;$ARGS[B)[B"
        else -> null
    }
}

@Suppress("unused")
val pixelCameraFrameGuardPatch = patch(
    description = "Evita il crash a 5x (libsmartcapture_native, thread frame-qual): i fotogrammi con il piano " +
        "colore vuoto non vengono più passati al modulo Google che valuta i fotogrammi.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        val targets = mutableListOf<String>()
        classDefForEach { c ->
            if (c.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (c.methods.any { m -> m.implementation?.instructions?.any { it.curatorCall() != null } == true }) {
                targets += c.type
            }
        }
        var count = 0
        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val calls = method.implementation?.instructions?.withIndex()
                    ?.mapNotNull { (i, ins) -> ins.curatorCall()?.let { Triple(i, ins as RegisterRangeInstruction, it) } }
                    ?: return@forEach
                calls.forEach { (i, ins, target) ->
                    val first = ins.startRegister
                    val last = first + ins.registerCount - 1
                    method.replaceInstruction(i, "invoke-static/range { v$first .. v$last }, $GUARD->$target")
                    count++
                }
            }
        }
        check(count > 0) { "Chiamate al valutatore dei fotogrammi non trovate." }
    }
}
