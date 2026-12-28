// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraSnapdragonSessionPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SESSION_CONFIG = "Landroid/hardware/camera2/params/SessionConfiguration;"
private const val HELPER = "Lapp/morphe/extension/pixelcamera/SfSession;->operationMode(I)I"
private const val OUTPUTS = "Lapp/morphe/extension/pixelcamera/SfTele;->outputs(Ljava/util/List;)Ljava/util/List;"

private fun Instruction.isSessionConfigInit(): Boolean {
    if (opcode != Opcode.INVOKE_DIRECT) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == SESSION_CONFIG && ref.name == "<init>" &&
        ref.parameterTypes.size == 4 && ref.parameterTypes[0].toString() == "I"
}

@Suppress("unused")
val pixelCameraSnapdragonSessionPatch = patch(
    description = "Permette di aprire la fotocamera nella modalità del driver Snapdragon usata dall'app OnePlus " +
        "(0x8001, modalità foto), dall'interruttore \"Sessione come OnePlus\" in SF patches. Spento di default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        val targets = mutableListOf<String>()
        classDefForEach { c ->
            if (c.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (c.methods.any { m -> m.implementation?.instructions?.any { it.isSessionConfigInit() } == true }) {
                targets += c.type
            }
        }
        var count = 0
        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val found = method.implementation?.instructions?.withIndex()
                    ?.filter { it.value.isSessionConfigInit() }
                    ?.map { it.index to (it.value as FiveRegisterInstruction).let { f -> f.registerD to f.registerE } }
                    ?.reversed() ?: return@forEach
                found.forEach { (i, regs) ->
                    val (reg, outs) = regs
                    // Modalità del driver e, per la tele a piena risoluzione, l'uscita RAW della camera fisica 4.
                    method.addInstructions(
                        i,
                        """
                        invoke-static/range { v$reg .. v$reg }, $HELPER
                        move-result v$reg
                        invoke-static/range { v$outs .. v$outs }, $OUTPUTS
                        move-result-object v$outs
                        """,
                    )
                    count++
                }
            }
        }
        check(count > 0) { "Creazione della sessione fotocamera non trovata." }
    }
}
