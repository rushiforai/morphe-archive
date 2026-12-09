// patches/src/main/kotlin/app/zaxor/patches/brave/settings/BraveSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Brave X0R Aurora v4.0 Hub + Deep Link

package app.zaxor.patches.brave.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.brave.shared.BraveConstants.CATEGORY_SETTINGS
import app.zaxor.patches.brave.shared.BraveConstants.COMPATIBILITY_BRAVE_ALL
import app.zaxor.patches.brave.shared.BraveConstants.EXTENSION_FILE
import app.zaxor.patches.brave.shared.BraveConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.brave.shared.applyBraveDefault
import app.zaxor.patches.brave.shared.braveEl
import app.zaxor.patches.brave.shared.ensureBraveLifecycleHooked
import org.w3c.dom.Element

private val braveDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Brave X0R Aurora v4.0 control hub (96 global languages + 9 RTL switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "en") }

@Suppress("unused")
val braveSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the Aurora X0R v4.0 'Brave X0R' control hub (96 global languages + 9 RTL + Support Center + Quick Profiles + JSON Backup) accessible via Floating X0R Pill, dynamic launcher shortcut, and zaxor-brave://settings deep link.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    braveDefaultLanguageOption()

    execute {
        ensureBraveLifecycleHooked()
        applyBraveDefault("brave_language", braveDefaultLanguageOption.value ?: "auto")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Brave: AndroidManifest.xml missing <application> element.")

            // Remove AppZygote preload from child services so re-signed standalone APKs never hang on child spawn
            val services = application.getElementsByTagName("service")
            for (i in 0 until services.length) {
                val svc = services.item(i) as? Element ?: continue
                if (svc.hasAttribute("android:useAppZygote")) {
                    svc.removeAttribute("android:useAppZygote")
                }
            }
            application.removeAttribute("android:zygotePreloadName")
            application.removeAttribute("android:zygotePreloadNativeLib")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var launchActivity: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name.endsWith("ChromeTabbedActivity") || name.endsWith("BraveActivity") || name.endsWith(".Main")) {
                    if (launchActivity == null || name.endsWith("ChromeTabbedActivity")) {
                        launchActivity = el
                    }
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.braveEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Brave X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            if (launchActivity != null) {
                val hasFilter = (0 until launchActivity.childNodes.length).any { idx ->
                    val n = launchActivity.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-brave"
                    }
                }
                if (!hasFilter) {
                    launchActivity.appendChild(
                        manifest.braveEl(
                            "intent-filter",
                            children = listOf(
                                manifest.braveEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.braveEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.braveEl(
                                    "data",
                                    "android:scheme" to "zaxor-brave",
                                    "android:host" to "settings",
                                ),
                            ),
                        ),
                    )
                }
            }
        }
    }
}
