// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraRawBuffersPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HELPER = "Lapp/morphe/extension/pixelcamera/ImageReaderUsage;"
private const val BUILDER = "Landroid/media/ImageReader\$Builder;"

/** Chiamate ImageReader.Builder.setImageFormat(int) e setUsage(long) da reindirizzare. */
private fun Instruction.builderCall(): MethodReference? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return null
    if (ref.definingClass != BUILDER) return null
    val params = ref.parameterTypes.map(CharSequence::toString)
    return ref.takeIf { (it.name == "setImageFormat" && params == listOf("I")) || (it.name == "setUsage" && params == listOf("J")) }
}

private fun Method.builderCalls() = implementation?.instructions?.withIndex()
    ?.filter { it.value.builderCall() != null }?.map { it.index }.orEmpty()

@Suppress("unused")
val pixelCameraRawBuffersPatch = patch(
    description = "La Pixel Camera chiede i fotogrammi RAW del sensore anche come texture GPU, combinazione che il " +
        "telefono rifiuta (\"Failed to allocate ... format 37\"): HDR+ non riceve fotogrammi e la foto non viene salvata. " +
        "Questa patch toglie l'uso GPU solo dai buffer RAW.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            // Mai riscrivere le chiamate dentro le estensioni (comprese le classi sintetiche generate da R8).
            if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (classDef.methods.any { it.builderCalls().isNotEmpty() }) owners += classDef.type
        }
        check(owners.isNotEmpty()) { "Creazione degli ImageReader non trovata in questa versione." }

        owners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.builderCalls().forEach { index ->
                    val call = method.implementation!!.instructions.elementAt(index)
                    val ref = call.builderCall()!!
                    val arg = if (ref.name == "setUsage") "J" else "I"
                    val sig = "$HELPER->${ref.name}($BUILDER$arg)$BUILDER"
                    // Stessi registri: (builder, int) o (builder, long = 2 registri).
                    val smali = when (call) {
                        is RegisterRangeInstruction ->
                            "invoke-static/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }, $sig"
                        is FiveRegisterInstruction -> {
                            val regs = listOf(call.registerC, call.registerD, call.registerE).take(call.registerCount)
                            "invoke-static { ${regs.joinToString { "v$it" }} }, $sig"
                        }
                        else -> throw IllegalStateException("Chiamata ImageReader.Builder in un formato inatteso.")
                    }
                    method.replaceInstruction(index, smali)
                }
            }
        }
    }
}
