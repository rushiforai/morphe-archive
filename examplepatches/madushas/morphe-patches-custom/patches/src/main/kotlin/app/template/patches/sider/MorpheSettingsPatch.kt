package app.template.patches.sider

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.installPhaseAiRuntimeProvider

/**
 * Adds the long-press launcher shortcut opening Sider's Morphe settings. Sider's
 * UI is Compose inside MainActivity, so the shortcut is the entry; no home-screen
 * icon is added. The settings activity declares no theme attribute, so it
 * inherits Sider's own theme.
 */
@Suppress("unused")
val siderMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a long-press launcher shortcut opening Morphe Settings: telemetry " +
        "controls plus patch information, styled with Sider's own theme. No home-screen icon " +
        "is added. Static compatibility changes remain built in; Sider server-side " +
        "subscriptions and quotas still apply.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        siderMainActivityOnCreate.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/sider/SiderHooks;->publishLauncherShortcut(Landroid/content/Context;)V
            """.trimIndent(),
        )
        siderSelectTab.method.addInstructions(
            0,
            "invoke-static {p1}, Lapp/template/extension/phaseai/sider/SiderHooks;->onTab(Ljava/lang/Object;)V",
        )
        document("AndroidManifest.xml").use(::applySiderSettingsManifest)
    }
}

internal val SIDER_SETTINGS_ACTIVITY = "app.template.extension.phaseai.sider.SiderSettingsActivity"

internal fun applySiderSettingsManifest(document: Document) {
    installPhaseAiRuntimeProvider(document)
    val application = document.getElementsByTagName("application").item(0)
    val exists = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) }
        .any { it is Element && it.getAttribute("android:name") == SIDER_SETTINGS_ACTIVITY }
    if (exists) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", SIDER_SETTINGS_ACTIVITY)
    activity.setAttribute("android:label", "Morphe Settings")
    activity.setAttribute("android:exported", "false")
    // No android:theme on purpose: the activity inherits Sider's application theme.
    application.appendChild(activity)
}
