// patches/src/main/kotlin/app/zaxor/patches/discord/settings/DiscordSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Discord X0R Aurora Hub + Deep Link + Dynamic HBC98 Runtime

package app.zaxor.patches.discord.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_SETTINGS
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.discord.shared.DiscordHbcEngine
import app.zaxor.patches.discord.shared.applyDiscordDefault
import app.zaxor.patches.discord.shared.currentDiscordState
import app.zaxor.patches.discord.shared.discordEl
import app.zaxor.patches.discord.shared.ensureDiscordLifecycleHooked
import org.w3c.dom.Element

private val discordDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Discord X0R in-app Aurora X0R v2 control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

private val discordHbcRuntimeResourcePatch = rawResourcePatch {
    finalize {
        val state = currentDiscordState()
        val bundleFile = get("assets/index.android.bundle")
        if (!bundleFile.isFile) {
            throw PatchException("Discord: assets/index.android.bundle missing from APK.")
        }
        val rawBootstrap = object {}.javaClass.getResourceAsStream("/zaxor/discord/bootstrap.js")
            ?.bufferedReader(Charsets.US_ASCII)
            ?.use { it.readText() }
            ?.replace("\r\n", "\n")
            ?.replace('\r', '\n')
            ?: throw PatchException("Discord: /zaxor/discord/bootstrap.js resource missing from patch bundle.")

        val featureJson = buildString {
            append('{')
            var first = true
            for ((k, v) in state.jsFeatureFlags) {
                if (!first) append(',')
                first = false
                append('"').append(k).append("\":").append(if (v) "true" else "false")
            }
            append('}')
        }
        val strippedBootstrap = rawBootstrap.replace(
            Regex("""/\*__ZAXOR_TEST_HOOKS_START__\*/[\s\S]*?/\*__ZAXOR_TEST_HOOKS_END__\*/"""),
            "",
        )
        val preparedJs = strippedBootstrap.replace("/*__ZAXOR_FEATURES__*/{}", featureJson)

        val injected = DiscordHbcEngine.injectPrelude(bundleFile, preparedJs)
        val metaFile = get("assets/zaxor/discord_build.json", false)
        metaFile.parentFile?.mkdirs()
        val safeVer = (packageMetadata.versionName ?: "unknown").replace("\\", "\\\\").replace("\"", "\\\"")
        val safeVc = (packageMetadata.versionCode ?: "unknown").replace("\\", "\\\\").replace("\"", "\\\"")
        metaFile.writeText(
            buildString {
                append("{\"app\":\"Discord X0R\",")
                append("\"targetVersion\":\"").append(safeVer).append("\",")
                append("\"targetVersionCode\":\"").append(safeVc).append("\",")
                append("\"hbcVersion\":").append(injected.hbcVersion).append(',')
                append("\"hbcFunctionCount\":").append(injected.functionCount).append(',')
                append("\"prefixSize\":").append(injected.prefixSize).append(',')
                append("\"appliedCount\":").append(state.appliedFeatures.size).append('}')
            },
            Charsets.UTF_8,
        )
    }
}

@Suppress("unused")
val discordSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the bilingual (Vietnamese/English) 'Discord X0R' Aurora X0R v2 control hub (accessible via floating X0R pill, launcher shortcut, and zaxor-discord://settings) and injects the zero-hardcoded-Metro-ID Hermes HBC98 runtime with native FileModule live bridge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SETTINGS)
    dependsOn(discordHbcRuntimeResourcePatch)
    extendWith(EXTENSION_FILE)
    discordDefaultLanguageOption()

    execute {
        ensureDiscordLifecycleHooked()
        applyDiscordDefault("discord_language", discordDefaultLanguageOption.value ?: "auto")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Discord: AndroidManifest.xml missing <application> element.")

            // Ensure SoLoader extracts arm64 native libs cleanly on both real ARM64 and x86_64 libhoudini devices.
            application.setAttribute("android:extractNativeLibs", "true")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var mainActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.discord.main.MainActivity" || name == ".main.MainActivity") {
                    mainActivityEl = el
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.discordEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Discord X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            // Internal deep link zaxor-discord://settings (non-BROWSABLE, AppLock-gated in DiscordRuntime).
            if (mainActivityEl != null) {
                val hasFilter = (0 until mainActivityEl.childNodes.length).any { idx ->
                    val n = mainActivityEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-discord"
                    }
                }
                if (!hasFilter) {
                    mainActivityEl.appendChild(
                        manifest.discordEl(
                            "intent-filter",
                            children = listOf(
                                manifest.discordEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.discordEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.discordEl(
                                    "data",
                                    "android:scheme" to "zaxor-discord",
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
