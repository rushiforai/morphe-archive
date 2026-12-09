// patches/src/main/kotlin/app/zaxor/patches/whatsapp/settings/WhatsAppSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base WhatsApp X0R Aurora Hub + Deep Link

package app.zaxor.patches.whatsapp.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.CATEGORY_SETTINGS
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.COMPATIBILITY_WHATSAPP
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.EXTENSION_FILE
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.MAIN_ACTIVITY_NAME
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.whatsapp.shared.applyWhatsAppDefault
import app.zaxor.patches.whatsapp.shared.ensureWhatsAppLifecycleHooked
import app.zaxor.patches.whatsapp.shared.waEl
import org.w3c.dom.Element

private val waDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the WhatsApp X0R Aurora control hub (53 global languages switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "en") }

@Suppress("unused")
val whatsappSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the Aurora X0R v3.5 'WhatsApp X0R' control hub (53 languages + RTL + Support Center + Contact Notes + Quick Replies + Quick Profiles + JSON Backup) accessible via Floating X0R Pill on HomeActivity, dynamic launcher shortcut, and zaxor-whatsapp://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    waDefaultLanguageOption()

    execute {
        ensureWhatsAppLifecycleHooked()
        applyWhatsAppDefault("whatsapp_language", waDefaultLanguageOption.value ?: "auto")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("WhatsApp: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var mainEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == MAIN_ACTIVITY_NAME) mainEl = el
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.waEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "WhatsApp X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            if (mainEl != null) {
                val hasFilter = (0 until mainEl.childNodes.length).any { idx ->
                    val n = mainEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-whatsapp"
                    }
                }
                if (!hasFilter) {
                    mainEl.appendChild(
                        manifest.waEl(
                            "intent-filter",
                            children = listOf(
                                manifest.waEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.waEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.waEl(
                                    "data",
                                    "android:scheme" to "zaxor-whatsapp",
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
