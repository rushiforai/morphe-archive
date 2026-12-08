// patches/src/main/kotlin/app/zaxor/patches/tinder/settings/TinderSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Tinder X0R Control Hub + Legal Settings row + Deep Link

package app.zaxor.patches.tinder.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SETTINGS
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.tinder.shared.TinderConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.tinder.shared.applyTinderDefault
import app.zaxor.patches.tinder.shared.containsIntLiteral
import app.zaxor.patches.tinder.shared.ensureTinderLifecycleHooked
import app.zaxor.patches.tinder.shared.findTinderClasses
import app.zaxor.patches.tinder.shared.resolveTinderPublicResourceId
import app.zaxor.patches.tinder.shared.tinderEl
import org.w3c.dom.Element

private val tinderDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Tinder X0R in-app control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val tinderSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the bilingual (Vietnamese/English) 'Tinder X0R' Obsidian-Flame control hub accessible via Settings > Legal > Tinder X0R, floating X0R pill, launcher shortcut, and zaxor-tinder://settings deep link with live ON/OFF switches, search, Quick Profiles, Swipe Stats, Diagnostics, Cache Cleaner, and JSON Backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    tinderDefaultLanguageOption()

    execute {
        ensureTinderLifecycleHooked()
        applyTinderDefault("tinder_language", tinderDefaultLanguageOption.value ?: "auto")

        // 1. Register non-exported TinderSettingsActivity & zaxor-tinder://settings deep link on LaunchActivity.
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Tinder: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var launchActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.tinder.launch.internal.LaunchActivity") launchActivityEl = el
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.tinderEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Tinder X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            // Attach zaxor-tinder://settings deep-link intent-filter onto LaunchActivity (gated by AppLock in TinderRuntime).
            if (launchActivityEl != null) {
                val hasFilter = (0 until launchActivityEl.childNodes.length).any { idx ->
                    val n = launchActivityEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-tinder"
                    }
                }
                if (!hasFilter) {
                    launchActivityEl.appendChild(
                        manifest.tinderEl(
                            "intent-filter",
                            children = listOf(
                                manifest.tinderEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.tinderEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.tinderEl(
                                    "data",
                                    "android:scheme" to "zaxor-tinder",
                                    "android:host" to "settings",
                                ),
                            ),
                        ),
                    )
                }
            }
        }

        // 2. Inject native 'Tinder X0R' row into LegalSettingsFragment (dynamically located via R.layout.legal_settings_fragment).
        val legalLayoutId = resolveTinderPublicResourceId("layout", "legal_settings_fragment")
            ?: throw PatchException("Tinder: Could not resolve R.layout.legal_settings_fragment in public.xml.")

        val legalFragmentType = findTinderClasses { cls ->
            cls.superclass == "Landroidx/fragment/app/Fragment;" &&
                cls.methods.any { m -> m.name == "<init>" && m.containsIntLiteral(legalLayoutId) }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate LegalSettingsFragment via R.layout.legal_settings_fragment.")

        val legalCls = mutableClassDefBy(legalFragmentType)
        val onViewCreated = legalCls.methods.firstOrNull {
            it.name == "onViewCreated" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                it.returnType == "V" &&
                it.implementation != null
        } ?: throw PatchException("Tinder: $legalFragmentType missing onViewCreated(View, Bundle)V.")

        // Insert at index 0 where p1 is guaranteed android.view.View (immune to D8 register reuse before return-void);
        // injectLegalSettingsRow posts to the view queue so injection happens cleanly right after onViewCreated returns.
        onViewCreated.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WINDOW_CONTROLLER_CLASS->injectLegalSettingsRow(Landroid/view/View;)V",
        )
    }
}
