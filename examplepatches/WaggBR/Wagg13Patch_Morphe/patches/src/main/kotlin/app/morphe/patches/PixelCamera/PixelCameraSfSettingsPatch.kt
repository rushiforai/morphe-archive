// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraSfSettingsPatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml

private const val SETTINGS_ACTIVITY = "app.morphe.extension.pixelcamera.SfSettingsActivity"

/** Dichiara nel manifest la schermata "SF patches", con un'icona propria nel cassetto delle app. */
private val sfSettingsManifestPatch = resourcePatch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            if (application.elements("activity").any { it.attribute("android:name") == SETTINGS_ACTIVITY }) return@use
            application.appendChild("activity") {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:label", "SF patches")
                setAttribute("android:exported", "true")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                setAttribute("android:taskAffinity", "app.euthopiar.sfpatches")
                setAttribute("android:excludeFromRecents", "false")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                }
            }
        }
    }
}

@Suppress("unused")
val pixelCameraSfSettingsPatch = patch(
    description = "Aggiunge la schermata \"SF patches\" (icona nel cassetto delle app) per accendere, spegnere e " +
        "regolare le patch Euthopiar senza ripatchare: AI, forza, acceleratore, zoom AI, bianco, ritaglio della tele, " +
        "animazione. Si può comandare anche da shell con am start e degli extra (vedi la descrizione nel codice).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    dependsOn(sfSettingsManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Nessuna modifica al codice dell'app: la schermata vive nell'estensione.
    }
}
