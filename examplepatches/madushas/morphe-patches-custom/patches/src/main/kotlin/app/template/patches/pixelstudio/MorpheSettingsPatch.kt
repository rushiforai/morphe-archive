package app.template.patches.pixelstudio

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY
import org.w3c.dom.Element
import app.template.patches.shared.installPhaseAiRuntimeProvider

/**
 * Adds the long-press launcher shortcut opening Pixel Studio's Morphe settings. The app's
 * settings screen is Compose inside a single activity, so the shortcut is the entry; no
 * home-screen icon is added.
 */
@Suppress("unused")
val pixelStudioMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a long-press launcher shortcut opening Morphe Settings and patch " +
        "information. No home-screen icon is added. Static compatibility changes remain built " +
        "in; Google and Pixel Studio server-side checks still apply.",
    default = true,
) {
    compatibleWith(PIXEL_STUDIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // PhaseAiInitProvider (installed below) publishes the shared launcher shortcut and
        // installs the shared Morphe FAB controller for Pixel Studio, so the old
        // Merlin_Application.onCreate shortcut hook was redundant and ran in secondary processes.
        document("AndroidManifest.xml").use(::applyPixelStudioSettingsManifest)
    }
}

internal fun applyPixelStudioSettingsManifest(document: org.w3c.dom.Document) {
    installPhaseAiRuntimeProvider(document)
    val application = document.getElementsByTagName("application").item(0)
    val className = "app.template.extension.phaseai.pixelstudio.PixelStudioSettingsActivity"
    val exists = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) }
        .any { it is Element && it.getAttribute("android:name") == className }
    if (exists) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", className)
    activity.setAttribute("android:label", "Morphe Settings")
    activity.setAttribute("android:exported", "false")
    application.appendChild(activity)
}
