// patches/src/main/kotlin/app/zaxor/patches/soundcloud/settings/SoundCloudSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zaxor SoundCloud bilingual Settings menu & launcher hub

package app.zaxor.patches.soundcloud.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SETTINGS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_FILE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.soundcloud.shared.addStringResourceIfMissing
import app.zaxor.patches.soundcloud.shared.applySoundCloudDefault
import app.zaxor.patches.soundcloud.shared.el
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.fieldRefOrNull
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.w3c.dom.Element

private val settingsLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the SoundCloud X0R in-app settings hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

/**
 * Base settings menu patch for SoundCloud. Injects the "Zaxor SoundCloud" row right at the top of
 * SoundCloud's Compose Settings screen and registers a deep-link Activity (`zaxor-soundcloud://settings`).
 */
@Suppress("unused")
val soundCloudSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds a bilingual (Vietnamese/English) 'SoundCloud X0R' settings hub inside SoundCloud Settings with live toggles, Master Pause, Audio Studio DSP, Liquid Glass Tuner, Local Stats, Comfort Dimmer, and JSON Backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    settingsLanguageOption()

    execute {
        ensureSoundCloudLifecycleHooked()
        applySoundCloudDefault("sc_language", settingsLanguageOption.value ?: "auto")

        // 1. Add base string label resource.
        addStringResourceIfMissing("zaxor_soundcloud_settings_row", "SoundCloud X0R")

        // 2. Register translucent host Activity with zaxor-soundcloud://settings deep-link.
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("SoundCloud: AndroidManifest.xml missing <application> element.")
            val activities = application.getElementsByTagName("activity")
            val alreadyPresent = (0 until activities.length).any {
                (activities.item(it) as? Element)?.getAttribute("android:name") == SETTINGS_ACTIVITY_NAME
            }
            if (!alreadyPresent) {
                application.appendChild(
                    manifest.el(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "true",
                        "android:label" to "SoundCloud X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                        children = listOf(
                            manifest.el(
                                "intent-filter",
                                children = listOf(
                                    manifest.el("action", "android:name" to "android.intent.action.VIEW"),
                                    manifest.el("category", "android:name" to "android.intent.category.DEFAULT"),
                                    manifest.el("category", "android:name" to "android.intent.category.BROWSABLE"),
                                    manifest.el("data", "android:scheme" to "zaxor-soundcloud", "android:host" to "settings"),
                                ),
                            ),
                        ),
                    ),
                )
            }
        }

        // 3. Inject "Zaxor SoundCloud" row at the top of SettingsScreenKt (Jetpack Compose).
        val settingsScreen = exactMethodOrNull(
            "${SC_ROOT}settings/main/SettingsScreenKt;",
            returnType = "V",
            parameters = listOf(
                "${SC_ROOT}settings/main/SettingsState;",
                "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function1;",
                "Landroidx/compose/runtime/Composer;",
                "I",
            ),
        ) ?: throw PatchException("SoundCloud SettingsScreenKt Compose entry method not found")
        val anchorIdx = settingsScreen.indexOfFirstOrThrow(what = "settings_transfer_your_library_title") { insn ->
            insn.opcode == Opcode.SGET && insn.fieldRefOrNull()?.name == "settings_transfer_your_library_title"
        }
        val stringResIdx = settingsScreen.indexOfFirstOrThrow(anchorIdx, "stringResource") { insn ->
            insn.opcode == Opcode.INVOKE_STATIC && insn.methodRefOrNull()?.name == "stringResource"
        }
        val composerReg = (settingsScreen.getInstruction(stringResIdx) as FiveRegisterInstruction).registerD
        settingsScreen.addInstruction(
            stringResIdx + 2,
            "invoke-static/range { v$composerReg .. v$composerReg }, $RUNTIME_CLASS->addSettingsEntry(Landroidx/compose/runtime/Composer;)V",
        )
    }
}
