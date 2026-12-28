// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraAlmondPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Flag dell'app da forzare -> valore. */
private val FLAGS = mapOf(
    "camera.almond_enabled" to true,
    "camera.almond_use_tpu" to false,
    "camera.almond_use_tpu_server_flag" to false,
    "camera.almond_use_transformed_model" to true,
)

@Suppress("unused")
val pixelCameraAlmondPatch = patch(
    description = "Attiva Almond, l'allineamento AI dei fotogrammi di HDR+, con il modello per CPU/GPU invece di quello " +
        "per la TPU dei Pixel. Aiuta a unire più fotogrammi quando c'è movimento (più dettaglio, meno fantasmi). " +
        "È l'unica fase AI di Google per le foto che non richiede la TPU. Può allungare l'elaborazione.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        // 1. Nel <clinit> della classe dei flag: const-string "camera.xxx" ... sput-object vN, Classe;->campo
        val fields = mutableMapOf<String, Boolean>() // "Lclasse;->campo" -> valore
        classDefForEach { classDef ->
            val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val ins = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
            ins.forEachIndexed { i, insn ->
                if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                val name = ((insn as ReferenceInstruction).reference as StringReference).string
                val value = FLAGS[name] ?: return@forEachIndexed
                val sput = ins.drop(i + 1).take(6).firstOrNull { it.opcode == Opcode.SPUT_OBJECT } ?: return@forEachIndexed
                val f = (sput as ReferenceInstruction).reference as FieldReference
                fields["${f.definingClass}->${f.name}"] = value
            }
        }
        check(fields.size == FLAGS.size) { "Flag di Almond non trovati (${fields.size}/${FLAGS.size})." }

        // 2. Ogni lettura: sget-object vA, flag / invoke-virtual {vK, vA}, ...(flag)Z / move-result vR -> vR = valore
        val targets = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.readsFlag(fields) } == true }) {
                targets += classDef.type
            }
        }
        var patched = 0
        targets.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val ins = method.implementation?.instructions?.toList() ?: return@forEach
                val sites = mutableListOf<Pair<Int, String>>() // indice dopo move-result -> smali
                ins.forEachIndexed { i, insn ->
                    if (!insn.readsFlag(fields)) return@forEachIndexed
                    val value = fields[(insn as ReferenceInstruction).reference.let { it as FieldReference }
                        .let { "${it.definingClass}->${it.name}" }]!!
                    val call = ins.getOrNull(i + 1) ?: return@forEachIndexed
                    val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                    if (ref.returnType != "Z" || ref.parameterTypes.size != 1) return@forEachIndexed
                    val move = ins.getOrNull(i + 2) ?: return@forEachIndexed
                    if (move.opcode != Opcode.MOVE_RESULT) return@forEachIndexed
                    val r = (move as OneRegisterInstruction).registerA
                    val v = if (value) 1 else 0
                    sites += (i + 3) to (if (r <= 15) "const/4 v$r, 0x$v" else "const/16 v$r, 0x$v")
                }
                sites.sortedByDescending { it.first }.forEach { (idx, smali) ->
                    method.addInstruction(idx, smali)
                    patched++
                }
            }
        }
        check(patched > 0) { "Letture dei flag di Almond non trovate." }
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.readsFlag(fields: Map<String, Boolean>): Boolean {
    if (opcode != Opcode.SGET_OBJECT) return false
    val f = (this as ReferenceInstruction).reference as FieldReference
    return "${f.definingClass}->${f.name}" in fields
}
