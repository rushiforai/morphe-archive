// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordWaveOInnovationsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 14 Original Discord-Specific Innovations (Wave O)
// 100% Local, Non-Root, Zero-ToS-Risk, Zero Paid-Nitro Bypasses.

package app.zaxor.patches.discord.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_SYSTEM
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.MAIN_ACTIVITY_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.NATIVE_WAVE_O_CLASS
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// 1. Dyslexia & Bionic reading mode
@Suppress("unused")
val discordDyslexiaReadingModePatch = patch(
    name = "Dyslexia & Bionic reading mode",
    description = "Applies Bionic Reading prefix emphasis to chat text outside code/URLs/mentions, boosts contrast, and calms distracting motion and flair.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DYSLEXIA_READING_MODE, jsDefaultOn = false) }
}

// 2. Focus & deep-work workspaces
@Suppress("unused")
val discordFocusWorkspaceModePatch = patch(
    name = "Focus & deep-work workspaces",
    description = "Locally filters non-allowlisted servers from the guild rail and silences out-of-workspace banners during focus sessions without leaving servers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FOCUS_WORKSPACE_MODE, jsDefaultOn = false) }
}

// 3. Offline channel catch-up digest
@Suppress("unused")
val discordLocalChannelDigestPatch = patch(
    name = "Offline channel catch-up digest",
    description = "Builds a 100% on-device extractive catch-up digest over already-loaded MessageStore messages (top reactions, links, code blocks, questions, mentions).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LOCAL_CHANNEL_DIGEST, jsDefaultOn = true) }
}

// 4. Metered-network data saver guard
@Suppress("unused")
val discordMeteredDataSaverPatch = patch(
    name = "Metered-network data saver guard",
    description = "Reads Android ConnectivityManager.isActiveNetworkMetered() natively to conserve bandwidth on cellular networks and restore full quality on Wi-Fi.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.METERED_DATA_SAVER, jsDefaultOn = true) }
}

// 5. Thermal & low-battery governor
@Suppress("unused")
val discordThermalBatteryGovernorPatch = patch(
    name = "Thermal & low-battery governor",
    description = "Observes native PowerManager thermal status and BatteryManager level to step down 120Hz and calm heavy animations during low battery or heat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.THERMAL_BATTERY_GOVERNOR, jsDefaultOn = true) }
}

// 6. Voice mono downmix & spike limiter
@Suppress("unused")
val discordVoiceAccessibilityAudioPatch = patch(
    name = "Voice mono downmix & spike limiter",
    description = "Accessibility voice suite providing mono downmix hints, sudden volume spike ceiling protection, and live active Bluetooth audio telemetry.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_ACCESSIBILITY_AUDIO, jsDefaultOn = false) }
}

// 7. Mobile Ctrl+K fuzzy omni-switcher
@Suppress("unused")
val discordMobileQuickSwitcherPatch = patch(
    name = "Mobile Ctrl+K fuzzy omni-switcher",
    description = "Instant on-device fuzzy search across cached servers, channels, threads, DMs, favorites, recent chats, bookmarks, and X0R settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MOBILE_QUICK_SWITCHER, jsDefaultOn = true) }
}

// 8. Composer Markdown & timestamp preview
@Suppress("unused")
val discordComposerMarkdownPreviewPatch = patch(
    name = "Composer Markdown & timestamp preview",
    description = "Locally previews headings, masked links, spoilers, fenced code blocks, and resolved <t:...> timestamps before sending.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COMPOSER_MARKDOWN_PREVIEW, jsDefaultOn = true) }
}

// 9. Volume-key push-to-mute in calls (Native MainActivity.dispatchKeyEvent hook)
@Suppress("unused")
val discordHardwareKeyVoiceMutePatch = patch(
    name = "Volume-key push-to-mute in calls",
    description = "Active only during active voice calls: double-pressing Volume Down toggles microphone mute immediately with haptic feedback.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.HARDWARE_KEY_VOICE_MUTE, jsDefaultOn = false)
        var cursor: String? = MAIN_ACTIVITY_DESC
        var hops = 0
        while (cursor != null && !cursor.startsWith("Landroid/") && hops++ < 8) {
            val cls = classDefByOrNull(cursor) ?: break
            val dispatchKey = mutableClassDefBy(cls.type).methods.firstOrNull {
                it.name == "dispatchKeyEvent" &&
                    it.returnType == "Z" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/KeyEvent;") &&
                    it.implementation != null
            }
            if (dispatchKey != null && dispatchKey.discordLocalRegisterCount() >= 1) {
                val orig = dispatchKey.getInstruction(0)
                dispatchKey.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $NATIVE_WAVE_O_CLASS->onActivityKeyEvent(Landroid/app/Activity;Landroid/view/KeyEvent;)Z
                        move-result v0
                        if-eqz v0, :zaxor_hw_mute_orig
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_hw_mute_orig", orig),
                )
                break
            }
            cursor = cls.superclass
        }
    }
}

// 10. Per-channel chat density & scale
@Suppress("unused")
val discordPerChannelDensityPatch = patch(
    name = "Per-channel chat density & scale",
    description = "Configures local compact (85%) or cozy (120%) typography and spacing overrides per server or channel.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PER_CHANNEL_DENSITY, jsDefaultOn = false) }
}

// 11. Adaptive OLED burn-in micro-shift
@Suppress("unused")
val discordOledBurnInGuardPatch = patch(
    name = "Adaptive OLED burn-in micro-shift",
    description = "Applies subtle periodic 1px window micro-shifting during long sessions to reduce static OLED chrome burn-in.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.OLED_BURNIN_GUARD, jsDefaultOn = false) }
}

// 12. Smart clipboard paste inspector
@Suppress("unused")
val discordClipboardSmartPastePatch = patch(
    name = "Smart clipboard paste inspector",
    description = "Inspects pasted clipboard text to strip tracking parameters, warn on secrets/PII, and detect raw multi-line code blocks before send.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLIPBOARD_SMART_PASTE, jsDefaultOn = true) }
}

// 13. Encrypted local X0R metadata vault
@Suppress("unused")
val discordLocalEncryptedVaultPatch = patch(
    name = "Encrypted local X0R metadata vault",
    description = "Encrypts local X0R metadata stores and portable backups at rest using PBKDF2-100k and AES-256-GCM via the native bridge.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LOCAL_ENCRYPTED_VAULT, jsDefaultOn = false) }
}

// 14. One-handed bottom-edge gestures
@Suppress("unused")
val discordOneHandedErgonomicsPatch = patch(
    name = "One-handed bottom-edge gestures",
    description = "Maps configurable bottom-edge actions for Search, Pinned Messages, Jump-to-First, or Expand Bar without thumb stretching.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ONE_HANDED_ERGONOMICS, jsDefaultOn = false) }
}

// ==================== Wave P Fresh fifix 0.1.17 Upstream Sync & Original Innovations (+7) ====================

@Suppress("unused")
val discordScrollableExpandedBarPatch = patch(
    name = "Scrollable expanded message bar",
    description = "Clamps expanded chat composer height to visible viewport with scrollEnabled and nestedScrollEnabled and resets cleanly on channel switch (fifix 0.1.17 #12 upstream sync).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SCROLLABLE_EXPANDED_BAR, jsDefaultOn = true) }
}

@Suppress("unused")
val discordTypingAvatarsCldrCapPatch = patch(
    name = "Typing bar avatars cap & unlimited mode",
    description = "Upgrades typing avatars with 0=unlimited (Infinity) and 1-6 avatar cap plus singular/plural grammar formatting (fifix 0.1.17 upstream sync).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TYPING_AVATARS_CLDR_CAP, jsDefaultOn = false) }
}

@Suppress("unused")
val discordPersistentDraftsSafeIoPatch = patch(
    name = "Crash-safe persistent drafts & timeout guard",
    description = "Guards fileExists() before readFile() on persistent drafts and suppresses unhandled AbortError rejections on losing fetch race timeouts (fifix 0.1.17 hardening).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PERSISTENT_DRAFTS_SAFE_IO, jsDefaultOn = true) }
}

@Suppress("unused")
val discordChannelMuteTimerPresetsPatch = patch(
    name = "Temporary quick-mute channel presets",
    description = "Adds local 15m / 1h / 8h / until-tomorrow silence presets for noisy channels without altering server notification state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CHANNEL_MUTE_TIMER_PRESETS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordVoiceBitrateHealthHudPatch = patch(
    name = "Voice RTT ping & packet-loss HUD badge",
    description = "Displays a compact non-interactive latency and packet-loss telemetry badge during active voice calls.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_BITRATE_HEALTH_HUD, jsDefaultOn = false) }
}

@Suppress("unused")
val discordMarkdownTableCopyExportPatch = patch(
    name = "One-tap Markdown & CSV table exporter",
    description = "Detects pipe-delimited Markdown tables in chat messages and formats clean CSV/TSV exports for clipboard copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MARKDOWN_TABLE_COPY_EXPORT, jsDefaultOn = true) }
}

@Suppress("unused")
val discordClipboardTokenLeakShieldPatch = patch(
    name = "Clipboard & composer Discord token leak shield",
    description = "Detects accidental paste or send of Discord auth tokens and webhook URLs in chat composer and warns before transmission.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLIPBOARD_TOKEN_LEAK_SHIELD, jsDefaultOn = true) }
}
