// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraIspPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.rawResourcePatch

private const val ISP_RES = "/pixelcamera/isp/"

/** Copia nell'APK il programma per il chip d'immagine (compilato in CI con l'NDK) e i tipi dei tag vendor. */
private val ispFilesPatch = rawResourcePatch {
    execute {
        fun copy(resource: String, target: String, required: Boolean) {
            val bytes = object {}.javaClass.getResourceAsStream(ISP_RES + resource)?.use { it.readBytes() }
            if (bytes == null) {
                if (required) throw IllegalStateException("Risorsa $resource mancante nel pacchetto delle patch.")
                return
            }
            val file = get(target)
            file.parentFile?.mkdirs()
            file.writeBytes(bytes)
        }
        copy("vendor_tags.txt", "assets/euthopiar/isp/vendor_tags.txt", true)
        copy("offline_isp", "assets/euthopiar/isp/offline_isp", false)
    }
}

@Suppress("unused")
val pixelCameraIspPatch = patch(
    description = "Sviluppa il RAW fuso da HDR+ sul chip d'immagine Snapdragon (Spectra ISP, servizio offline " +
        "Qualcomm) con la taratura OnePlus, invece che con lo sviluppo di HDR+. Si accende da SF patches " +
        "(\"Sviluppo sul chip d'immagine\"); serve il root. Per ora solo foto 1x a piena risoluzione.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    dependsOn(ispFilesPatch, pixelCameraAiEnhancePatch, pixelCameraWhiteBalancePatch, pixelCameraLogicalCameraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Il lavoro è tutto nell'estensione: SfIsp viene chiamato dai punti già agganciati (scatto, risultati, AI).
    }
}
