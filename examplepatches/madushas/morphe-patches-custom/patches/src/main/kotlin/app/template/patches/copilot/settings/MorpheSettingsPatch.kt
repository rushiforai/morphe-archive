package app.template.patches.copilot.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.installPhaseAiRuntimeProvider
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Registers the shared native-themed Morphe settings screen for Microsoft Copilot (Office hub)
 * and the startup provider that publishes the launcher long-press shortcut, the Morphe "M" FAB
 * on the app's settings screens, recovery/backup controls and the Telegram updates link.
 */
@Suppress("unused")
val copilotMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a Morphe settings menu with recovery, backup/restore and the Telegram " +
        "updates link, opened from the launcher icon long-press shortcut and a bottom-right " +
        "Morphe 'M' FAB on the app's settings screen.",
    default = true,
) {
    category("Settings")
    compatibleWith(COPILOT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::applyCopilotSettingsManifest)
    }
}

internal fun applyCopilotSettingsManifest(document: Document) {
    installPhaseAiRuntimeProvider(document)
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: return
    val className = "app.template.extension.phaseai.copilot.CopilotSettingsActivity"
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
