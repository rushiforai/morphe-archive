package app.template.patches.kimi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import org.w3c.dom.Element
import app.template.patches.shared.installPhaseAiRuntimeProvider

/**
 * Adds the long-press launcher shortcut opening Kimi's Morphe settings. Kimi's settings
 * screen is Compose inside a single activity, so the shortcut is the entry; no home-screen
 * icon is added.
 */
@Suppress("unused")
val kimiMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a long-press launcher shortcut opening Morphe Settings: telemetry controls " +
        "and patch information. No home-screen icon is added. Static compatibility changes remain " +
        "built in; Kimi server-side membership and quota checks still apply.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        kimiApplicationOnCreate.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/kimi/KimiHooks;->publishLauncherShortcut(Landroid/content/Context;)V
            """.trimIndent(),
        )
        document("AndroidManifest.xml").use(::applyKimiSettingsManifest)
    }
}

internal val kimiApplicationOnCreate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/KimiApplication;",
    name = "onCreate",
    returnType = "V",
)

internal fun applyKimiSettingsManifest(document: org.w3c.dom.Document) {
    installPhaseAiRuntimeProvider(document)
    val application = document.getElementsByTagName("application").item(0)
    val className = "app.template.extension.phaseai.kimi.KimiSettingsActivity"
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
