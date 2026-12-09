// patches/src/main/kotlin/app/zaxor/patches/capcut/settings/CapCutSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base CapCut X0R Control Hub + Launcher Shortcut + Deep Link

package app.zaxor.patches.capcut.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_SETTINGS
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.capcut.shared.applyCapCutDefault
import app.zaxor.patches.capcut.shared.capcutEl
import app.zaxor.patches.capcut.shared.ensureCapCutLifecycleHooked
import org.w3c.dom.Element

private val capcutDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the CapCut X0R Aurora v3.5 control hub (96 languages + 9 RTL switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val capcutSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the CapCut X0R Aurora v3.5 Cyan-Obsidian Control Hub (96 languages + 9 RTL, Support Center, Theme Studio, Draft Inspector, Script/Shot Vault, Safe Cache Cleaner, Audio Monitor, Quick Profiles & JSON Backup) accessible via floating X0R pill, dynamic launcher shortcut, and zaxor-capcut://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    capcutDefaultLanguageOption()

    execute {
        ensureCapCutLifecycleHooked()
        applyCapCutDefault("capcut_language", capcutDefaultLanguageOption.value ?: "auto")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("CapCut: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var mainActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.vega.main.MainActivity" || name.endsWith(".MainActivity")) {
                    if (mainActivityEl == null) mainActivityEl = el
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.capcutEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "CapCut X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            if (mainActivityEl != null) {
                val hasFilter = (0 until mainActivityEl.childNodes.length).any { idx ->
                    val n = mainActivityEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-capcut"
                    }
                }
                if (!hasFilter) {
                    mainActivityEl.appendChild(
                        manifest.capcutEl(
                            "intent-filter",
                            children = listOf(
                                manifest.capcutEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.capcutEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.capcutEl(
                                    "data",
                                    "android:scheme" to "zaxor-capcut",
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
