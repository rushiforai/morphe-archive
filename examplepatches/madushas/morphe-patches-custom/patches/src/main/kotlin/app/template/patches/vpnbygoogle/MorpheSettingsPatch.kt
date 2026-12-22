package app.template.patches.vpnbygoogle

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import app.template.patches.shared.installPhaseAiRuntimeProvider
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val WILDLIFE_SETTINGS_ACTIVITY =
    "app.template.extension.phaseai.wildlife.WildlifeSettingsActivity"
private const val WILDLIFE_SETTINGS_LAUNCHER =
    "com.google.android.apps.privacy.wildlife.morphe.SettingsLauncher"
private const val WILDLIFE_MAIN_SETTINGS =
    "com.google.android.apps.privacy.wildlife.settings.settingsui.compose.MainSettingsComposeActivity"

/**
 * Registers the Phase AI Morphe settings screen for VPN by Google (which ships no launcher
 * activity), adds a launcher alias for the app's own settings screen so the Morphe FAB/shortcut
 * is reachable, installs the shared startup provider, and relaxes the Pixel 2022 experience
 * install-time uses-feature gate so the patched APK installs on non-Pixel devices too.
 */
@Suppress("unused")
val wildlifeMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a Morphe settings menu with recovery, backup/restore, telemetry controls " +
        "and the Telegram updates link, reachable from a bottom-right Morphe 'M' FAB on VPN's " +
        "settings screen and a launcher shortcut. Also adds a 'VPN by Google' launcher alias for " +
        "the app's own settings screen because the stock app has no launcher icon.",
    default = true,
) {
    category("Settings")
    compatibleWith(WILDLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::applyWildlifeSettingsManifest)
    }
}

internal fun applyWildlifeSettingsManifest(document: Document) {
    installPhaseAiRuntimeProvider(document)
    // Stock declares the Pixel 2022 experience as required, which blocks installation on
    // non-Pixel hardware. The app has no runtime hasSystemFeature(PIXEL_2022_EXPERIENCE)
    // check, so marking it not required is enough to let the patched VPN install elsewhere.
    val features = document.getElementsByTagName("uses-feature")
    for (i in 0 until features.length) {
        val feature = features.item(i) as? Element ?: continue
        if (feature.getAttribute("android:name") == "com.google.android.feature.PIXEL_2022_EXPERIENCE") {
            feature.setAttribute("android:required", "false")
        }
    }
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("VPN by Google manifest has no <application> element")
    val activities = document.getElementsByTagName("activity")
    val targetExists = (0 until activities.length)
        .map { activities.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == WILDLIFE_MAIN_SETTINGS }
    if (!targetExists) throw PatchException("VPN by Google manifest is missing $WILDLIFE_MAIN_SETTINGS")

    val activityExists = (0 until activities.length)
        .map { activities.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == WILDLIFE_SETTINGS_ACTIVITY }
    if (!activityExists) {
        val activity = document.createElement("activity")
        activity.setAttribute("android:name", WILDLIFE_SETTINGS_ACTIVITY)
        activity.setAttribute("android:label", "Morphe Settings")
        activity.setAttribute("android:exported", "false")
        application.appendChild(activity)
    }

    val aliases = document.getElementsByTagName("activity-alias")
    val aliasExists = (0 until aliases.length)
        .map { aliases.item(it) as? Element }
        .filterNotNull()
        .any { it.getAttribute("android:name") == WILDLIFE_SETTINGS_LAUNCHER }
    if (aliasExists) return
    val alias = document.createElement("activity-alias")
    alias.setAttribute("android:name", WILDLIFE_SETTINGS_LAUNCHER)
    alias.setAttribute("android:targetActivity", WILDLIFE_MAIN_SETTINGS)
    alias.setAttribute("android:exported", "true")
    alias.setAttribute("android:label", "VPN by Google")
    val filter = document.createElement("intent-filter")
    val action = document.createElement("action")
    action.setAttribute("android:name", "android.intent.action.MAIN")
    filter.appendChild(action)
    val category = document.createElement("category")
    category.setAttribute("android:name", "android.intent.category.LAUNCHER")
    filter.appendChild(category)
    alias.appendChild(filter)
    application.appendChild(alias)
}
