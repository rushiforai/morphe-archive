// patches/src/main/kotlin/app/zaxor/patches/facebook/settings/FacebookSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Aurora X0R v2 Settings Hub patch for Facebook X0R

package app.zaxor.patches.facebook.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SETTINGS
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.EXTENSION_FILE
import app.zaxor.patches.facebook.shared.FacebookConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.facebook.shared.ensureFacebookLifecycleHooked
import app.zaxor.patches.facebook.shared.facebookEl
import org.w3c.dom.Document
import org.w3c.dom.Element

private fun attachInternalDeepLink(doc: Document, target: Element) {
    val dataNodes = target.getElementsByTagName("data")
    for (i in 0 until dataNodes.length) {
        val d = dataNodes.item(i) as? Element ?: continue
        if (d.getAttribute("android:scheme") == "zaxor-facebook") return
    }
    // Intentionally omits CATEGORY_BROWSABLE so arbitrary web pages cannot launch the internal Settings Hub.
    target.appendChild(
        doc.facebookEl(
            "intent-filter",
            children = listOf(
                doc.facebookEl("action", "android:name" to "android.intent.action.VIEW"),
                doc.facebookEl("category", "android:name" to "android.intent.category.DEFAULT"),
                doc.facebookEl(
                    "data",
                    "android:scheme" to "zaxor-facebook",
                    "android:host" to "settings",
                ),
            ),
        ),
    )
}

@Suppress("unused")
val facebookSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the Aurora X0R v2 Facebook X0R Settings Hub with bilingual VI/EN UI, 14 themes, Bento Ring Gauge, Quick Profiles + Undo, PIN/Dimmer/Keyword controls, EXTRA_IS_SENSITIVE JSON Backup, internal Deep Link (zaxor-facebook://settings), Launcher Shortcut, CrashGuard & SecureDirectoryStream Cache Cleaner. Base dependency for all Facebook X0R patches.",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith(EXTENSION_FILE)

    execute {
        ensureFacebookLifecycleHooked()

        document("AndroidManifest.xml").use { doc ->
            val appEl = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Facebook Settings: Missing <application> element in AndroidManifest.xml.")

            // Extract arm64 native libs cleanly on both native ARM64 & x86_64 libhoudini hosts.
            appEl.setAttribute("android:extractNativeLibs", "true")

            val activities = doc.getElementsByTagName("activity")
            var hasSettingsActivity = false
            var mainTabActivity: Element? = null
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                val actName = act.getAttribute("android:name")
                if (actName == SETTINGS_ACTIVITY_NAME) hasSettingsActivity = true
                if (actName == "com.facebook.katana.activity.FbMainTabActivity" ||
                    actName.endsWith(".FbMainTabActivity")
                ) {
                    mainTabActivity = act
                }
            }

            if (!hasSettingsActivity) {
                appEl.appendChild(
                    doc.facebookEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:theme" to "@android:style/Theme.DeviceDefault.NoActionBar",
                        "android:configChanges" to "orientation|screenSize|smallestScreenSize|keyboardHidden|uiMode",
                    ),
                )
            }

            // Attach internal deep link to the single enabled LoginActivity alias (which forwards to FbMainTabActivity),
            // falling back to FbMainTabActivity only if the alias is absent, so Android never shows a 2-way ResolverActivity chooser.
            var attachedToAlias = false
            val aliases = doc.getElementsByTagName("activity-alias")
            for (i in 0 until aliases.length) {
                val alias = aliases.item(i) as? Element ?: continue
                if (alias.getAttribute("android:name") == "com.facebook.katana.LoginActivity") {
                    attachInternalDeepLink(doc, alias)
                    attachedToAlias = true
                    break
                }
            }
            if (!attachedToAlias && mainTabActivity != null) {
                attachInternalDeepLink(doc, mainTabActivity)
            }
        }
    }
}
