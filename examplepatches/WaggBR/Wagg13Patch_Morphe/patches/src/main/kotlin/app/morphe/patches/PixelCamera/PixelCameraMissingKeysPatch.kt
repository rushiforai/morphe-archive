// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraMissingKeysPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val OPTIONAL_TYPES = setOf("Lj\$/util/Optional;", "Ljava/util/Optional;")

// Chiavi camera2: quelle "sperimentali" dei Pixel restano null sugli altri telefoni.
private val CAMERA_KEY_TYPES = setOf(
    "Landroid/hardware/camera2/CaptureRequest\$Key;",
    "Landroid/hardware/camera2/CaptureResult\$Key;",
    "Landroid/hardware/camera2/CameraCharacteristics\$Key;",
)

private fun Instruction.optionalOf(): MethodReference? {
    if (opcode != Opcode.INVOKE_STATIC) return null
    val ref = (this as ReferenceInstruction).reference as? MethodReference ?: return null
    return ref.takeIf { it.definingClass in OPTIONAL_TYPES && it.name == "of" && it.parameterTypes.size == 1 }
}

private fun Instruction.cameraKeyRegister(): Int? {
    if (opcode != Opcode.SGET_OBJECT) return null
    val field = (this as ReferenceInstruction).reference as? FieldReference ?: return null
    return (this as OneRegisterInstruction).registerA.takeIf { field.type in CAMERA_KEY_TYPES }
}

/** Indici delle chiamate Optional.of(chiave camera2 letta subito prima da un campo statico). */
private fun Method.optionalOfCameraKey(): List<Int> {
    val ins = implementation?.instructions?.toList() ?: return emptyList()
    return ins.indices.filter { i ->
        if (i == 0) return@filter false
        ins[i].optionalOf() ?: return@filter false
        val keyReg = ins[i - 1].cameraKeyRegister() ?: return@filter false
        (ins[i] as FiveRegisterInstruction).let { it.registerCount == 1 && it.registerC == keyReg }
    }
}

@Suppress("unused")
val pixelCameraMissingKeysPatch = patch(
    description = "Le impostazioni fotocamera riservate ai Pixel (\"experimental keys\", es. bilanciamento del bianco manuale) " +
        "sugli altri telefoni non esistono e restano vuote: invece di chiudersi con \"Failed to start OneCamera\" " +
        "l'app le considera semplicemente non disponibili.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.optionalOfCameraKey().isNotEmpty() }) owners += classDef.type
        }
        check(owners.isNotEmpty()) { "Nessuna chiave fotocamera da rendere opzionale in questa versione." }

        owners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.optionalOfCameraKey().forEach { index ->
                    val call = method.implementation!!.instructions.elementAt(index)
                    val ref = (call as ReferenceInstruction).reference as MethodReference
                    val reg = (call as FiveRegisterInstruction).registerC
                    // Stessa firma, stesso numero di registri: sostituzione 1:1, i salti restano validi.
                    method.replaceInstruction(
                        index,
                        "invoke-static { v$reg }, ${ref.definingClass}->ofNullable(Ljava/lang/Object;)${ref.returnType}",
                    )
                }
            }
        }
    }
}
