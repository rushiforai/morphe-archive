// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraMissingRequestKeysPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION = "Lapp/morphe/extension/pixelcamera/MissingKeys;"
private const val KEY = "Landroid/hardware/camera2/CaptureRequest\$Key;"
private const val BUILDER = "Landroid/hardware/camera2/CaptureRequest\$Builder;"

/** La coppia (chiave, valore) delle richieste fotocamera: classe final con soli campi Key e Object. */
private fun ClassDef.isKeyValuePair(): Boolean {
    val fields = instanceFields.map { it.type }.sorted()
    return fields == listOf(KEY, "Ljava/lang/Object;").sorted() &&
        methods.any { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(KEY, "Ljava/lang/Object;") }
}

private fun Instruction.isBuilderSet(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return ref.definingClass == BUILDER && ref.name == "set" && ref.parameterTypes.size == 2
}

private fun Method.builderSetCalls() = implementation?.instructions?.withIndex()
    ?.filter { it.value.isBuilderSet() }?.map { it.index }.orEmpty()

@Suppress("unused")
val pixelCameraMissingRequestKeysPatch = patch(
    description = "Le impostazioni fotocamera riservate ai Pixel che la Pixel Camera invia nelle richieste " +
        "(stabilizzazione, AWB manuale, modalità speciali...) sugli altri telefoni non esistono: invece di " +
        "chiudersi con \"Failed to start OneCamera\" (mirino nero) l'app le salta.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Classe della coppia (chiave, valore) e classi che scrivono nel CaptureRequest.Builder.
        var pair: String? = null
        val writers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/google/ar/") || classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (pair == null && classDef.isKeyValuePair()) pair = classDef.type
            if (classDef.methods.any { it.builderSetCalls().isNotEmpty() }) writers += classDef.type
        }
        val pairType = pair ?: throw IllegalStateException("Coppia chiave/valore della fotocamera non trovata.")

        // 2. Costruttore: una chiave null diventa il segnaposto (prima del controllo che la faceva crashare).
        mutableClassDefBy(pairType).methods
            .single { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(KEY, "Ljava/lang/Object;") }
            .addInstructions(
                0,
                """
                invoke-static { p1 }, $EXTENSION->orPlaceholder($KEY)$KEY
                move-result-object p1
                """,
            )

        // 3. Ogni Builder.set passa dall'estensione, che non scrive il segnaposto.
        val helper = "$EXTENSION->set($BUILDER${KEY}Ljava/lang/Object;)V"
        writers.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.builderSetCalls().forEach { index ->
                    val call = method.implementation!!.instructions.elementAt(index)
                    val smali = when (call) {
                        is RegisterRangeInstruction ->
                            "invoke-static/range { v${call.startRegister} .. v${call.startRegister + 2} }, $helper"
                        is FiveRegisterInstruction ->
                            "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, $helper"
                        else -> throw IllegalStateException("Builder.set in un formato inatteso.")
                    }
                    method.replaceInstruction(index, smali)
                }
            }
        }
    }
}
