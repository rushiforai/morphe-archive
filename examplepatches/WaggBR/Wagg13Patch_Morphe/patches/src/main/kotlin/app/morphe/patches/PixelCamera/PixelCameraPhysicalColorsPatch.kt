// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraPhysicalColorsPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MISSING = "CameraMetadata missing value for key-"
private const val HELPER = "Lapp/morphe/extension/pixelcamera/SfColor;->characteristic(" +
    "Ljava/lang/Object;Landroid/hardware/camera2/CameraCharacteristics\$Key;Ljava/lang/Object;)Ljava/lang/Object;"

private const val ZOOM_HELPER = "Lapp/morphe/extension/pixelcamera/SfColor;->characteristicZoom(" +
    "Landroid/hardware/camera2/CameraCharacteristics\$Key;Ljava/lang/Object;)Ljava/lang/Object;"

private const val NOT_FOUND = "Physical camera with matching ID not found: "
private const val PREFERRED = "Lapp/morphe/extension/pixelcamera/SfColor;->preferredPhysical(" +
    "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

private fun Method.hasNotFound(): Boolean = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NOT_FOUND
} == true

/** Altri lettori (chiave) -> valore della stessa classe, senza il messaggio di valore mancante (es. quello del range di zoom). */
private fun Method.isOtherKeyGetter(): Boolean =
    returnType == "Ljava/lang/Object;" && parameterTypes.size == 1 && !isCharacteristicGetter() &&
        parameterTypes[0].toString() == "Landroid/hardware/camera2/CameraCharacteristics\$Key;" &&
        implementation != null && (accessFlags and 0x0008) == 0

private fun Method.isCharacteristicGetter(): Boolean =
    returnType == "Ljava/lang/Object;" && parameterTypes.size == 1 &&
        parameterTypes[0].toString() == "Landroid/hardware/camera2/CameraCharacteristics\$Key;" &&
        implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == MISSING
        } == true

@Suppress("unused")
val pixelCameraPhysicalColorsPatch = patch(
    description = "HDR+ usa i dati di colore veri dell'obiettivo che scatta (principale, grandangolo o tele) invece " +
        "di quelli generici della camera logica 0: matrice colore, ordine dei filtri, livelli. Toglie la dominante " +
        "giallo-verde e il rosso/blu invertito della tele. Si spegne da SF patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    dependsOn(pixelCameraLogicalCameraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1) Scelta delle caratteristiche per HDR+: camera fisica dello scatto come preferita.
        var selector: String? = null
        classDefForEach { c -> if (selector == null && c.methods.any { it.hasNotFound() }) selector = c.type }
        val selectorType = selector ?: throw IllegalStateException("Scelta della camera fisica non trovata.")
        mutableClassDefBy(selectorType).methods.filter { it.hasNotFound() }.forEach { method ->
            check(method.parameterTypes.size == 4) { "Scelta della camera fisica: parametri inattesi." }
            val idType = method.parameterTypes[3].toString()
            val impl = method.implementation!!
            val first = impl.registerCount - 4
            method.addInstructions(
                0,
                """
                invoke-static/range { v$first .. v${first + 3} }, $PREFERRED
                move-result-object v${first + 3}
                check-cast v${first + 3}, $idType
                """,
            )
        }

        // 2) Lettore delle caratteristiche: dati di colore della camera logica sostituiti da quelli fisici.
        val owners = mutableListOf<String>()
        classDefForEach { c -> if (c.methods.any { it.isCharacteristicGetter() }) owners += c.type }
        check(owners.isNotEmpty()) { "Lettore delle caratteristiche fotocamera non trovato." }
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.isCharacteristicGetter() }.forEach { method ->
                val impl = method.implementation!!
                val p0 = impl.registerCount - 2
                check(p0 + 1 <= 15) { "Registri inattesi nel lettore delle caratteristiche." }
                impl.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .map { it.index to (it.value as OneRegisterInstruction).registerA }
                    .reversed()
                    .forEach { (i, r) ->
                        check(r <= 15) { "Registro inatteso." }
                        method.addInstructions(
                            i,
                            """
                            invoke-static { v$p0, v${p0 + 1}, v$r }, $HELPER
                            move-result-object v$r
                            """,
                        )
                    }
            }
        }

        // 3) Gli altri lettori delle stesse classi: solo il range di zoom (avvio a 1x vero, vedi SfColor.zoomRange).
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.isOtherKeyGetter() }.forEach { method ->
                val impl = method.implementation!!
                val key = impl.registerCount - 1
                if (key > 15) return@forEach
                // Il registro della chiave deve restare la chiave fino al ritorno (altrimenti il verificatore rifiuta).
                if (impl.instructions.any { (it as? OneRegisterInstruction)?.registerA == key }) return@forEach
                impl.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .map { it.index to (it.value as OneRegisterInstruction).registerA }
                    .reversed()
                    .forEach { (i, r) ->
                        if (r > 15 || r == key) return@forEach
                        method.addInstructions(
                            i,
                            """
                            invoke-static { v$key, v$r }, $ZOOM_HELPER
                            move-result-object v$r
                            """,
                        )
                    }
            }
        }
    }
}
