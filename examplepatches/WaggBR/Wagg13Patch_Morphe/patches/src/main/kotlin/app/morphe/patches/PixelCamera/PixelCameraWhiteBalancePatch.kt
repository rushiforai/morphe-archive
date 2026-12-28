// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraWhiteBalancePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AWB_INFO = "Lcom/google/googlex/gcam/AwbInfo;"
private const val JNI = "Lcom/google/googlex/gcam/GcamModuleJNI;"
private const val WB = "Lapp/morphe/extension/pixelcamera/WhiteBalance;"

/** Metodo dell'app che crea l'AwbInfo dai risultati del driver (legge COLOR_CORRECTION_GAINS). */
private fun Method.buildsDriverAwb() = returnType == AWB_INFO && implementation?.instructions?.any {
    val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
    ref?.definingClass == "Landroid/hardware/camera2/CaptureResult;" && ref.name == "COLOR_CORRECTION_GAINS"
} == true

private fun Method.startShotCalls() = implementation?.instructions?.withIndex()?.filter {
    val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
    ref?.definingClass == JNI && ref.name == "Gcam_StartShotCapture"
}?.map { it.index }.orEmpty()

@Suppress("unused")
val pixelCameraWhiteBalancePatch = patch(
    description = "Usa per le foto HDR+ il bilanciamento del bianco calcolato dal telefono (lo stesso della fotocamera " +
        "OnePlus) invece di quello del tuning generico, che rende le foto troppo calde/gialle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    val neutral by intOption(
        key = "neutral",
        default = 60,
        values = mapOf("Spenta (bianco del driver)" to 0, "Leggera" to 30, "Media" to 60, "Forte" to 100),
        title = "Correzione verso il neutro",
        description = "Quanto togliere la dominante calda (giallo-arancio) del bianco del driver, da 0 a 100. " +
            "Con valori più alti le foto diventano più fredde, come quelle della fotocamera OnePlus.",
    )

    execute {
        // 0. Forza della correzione verso il neutro, scritta nel metodo defaultStrength() dell'estensione.
        val strength = (neutral ?: 60).coerceIn(0, 100)
        mutableClassDefBy(WB).methods.single { it.name == "defaultStrength" }
            .replaceInstruction(0, "const/16 v0, $strength")

        var awbOwner: String? = null
        val shotOwners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (awbOwner == null && classDef.methods.any { it.buildsDriverAwb() }) awbOwner = classDef.type
            if (classDef.methods.any { it.startShotCalls().isNotEmpty() }) shotOwners += classDef.type
        }
        val awbType = awbOwner ?: throw IllegalStateException("Conversione del bilanciamento del bianco non trovata.")
        check(shotOwners.isNotEmpty()) { "Avvio dello scatto HDR+ non trovato." }

        // 1. Ogni AwbInfo creato dai risultati del driver viene ricordato (copia) prima del return.
        mutableClassDefBy(awbType).methods.filter { it.buildsDriverAwb() }.forEach { method ->
            method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
                .reversed()
                .forEach { (i, r) -> method.addInstruction(i, "invoke-static/range { v$r .. v$r }, $WB->remember(Ljava/lang/Object;)V") }
        }

        // 2. Subito prima di Gcam_StartShotCapture(long, Gcam, int, long, ShotParams, ...) si forza il bilanciamento.
        //    Registri: long(2) + Gcam(1) + int(1) + long(2) => ShotParams è il 7° registro della chiamata.
        shotOwners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.startShotCalls().reversed().forEach { i ->
                    val call = method.implementation!!.instructions.elementAt(i)
                    check(call is RegisterRangeInstruction) { "Chiamata Gcam_StartShotCapture in un formato inatteso." }
                    val sp = call.startRegister + 6
                    method.addInstruction(i, "invoke-static/range { v$sp .. v$sp }, $WB->apply(Ljava/lang/Object;)V")
                }
            }
        }
    }
}
