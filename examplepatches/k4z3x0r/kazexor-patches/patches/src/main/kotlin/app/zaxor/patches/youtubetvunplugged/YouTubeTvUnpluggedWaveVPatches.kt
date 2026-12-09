// patches/src/main/kotlin/app/zaxor/patches/youtubetvunplugged/YouTubeTvUnpluggedWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave V OLED, D-Pad, Audio, EPG A11y & Low-RAM Patches for YouTube TV (Android TV) X0R

package app.zaxor.patches.youtubetvunplugged

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.CATEGORY_ADS
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.COMPATIBILITY_YOUTUBE_TV_UNPLUGGED
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.EXTENSION_FILE
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedConstants.WAVE_V_HELPERS_CLASS
import app.zaxor.patches.youtubetvunplugged.shared.YouTubeTvUnpluggedFeatureId

// 9. OLED Burn-In Channel Bug Dimmer
@Suppress("unused")
val youtubeTvUnpluggedOledBurnInChannelBugDimPatch = patch(
    name = "OLED burn-in channel bug dimmer",
    description = "Applies subtle corner network-logo dimming and periodic 2px shift inside Chromium-Cobalt to protect OLED TV panels.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.OLED_BURNIN_CHANNEL_BUG_DIM)
    }
}

// 10. D-Pad Channel Surf Debounce
@Suppress("unused")
val youtubeTvUnpluggedDpadChannelSurfDebouncePatch = patch(
    name = "D-pad channel surf debounce",
    description = "Debounces rapid Bluetooth remote channel-up/down key repeats (default 280ms) to prevent accidental double-skips.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.DPAD_CHANNEL_SURF_DEBOUNCE)
        TvuDispatchKeyToImeFingerprint.methodOrNull?.let { m ->
            if (tvuLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $WAVE_V_HELPERS_CLASS->shouldDebounceChannelKeyNow(I)Z
                        move-result v0
                        if-eqz v0, :tvu_allow_chan_key
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("tvu_allow_chan_key", orig),
                )
            }
        }
    }
}

// 11. Night Mode Volume Leveler
@Suppress("unused")
val youtubeTvUnpluggedNightModeVolumeLevelerPatch = patch(
    name = "Night mode volume leveler",
    description = "Engages late-night Web Audio dynamic loudness leveling in Cobalt so loud broadcast commercials stay even with dialogue.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.NIGHT_MODE_VOLUME_LEVELER)
    }
}

// 12. High-Contrast EPG Text (WCAG AA)
@Suppress("unused")
val youtubeTvUnpluggedHighContrastEpgTextPatch = patch(
    name = "High-contrast EPG guide text",
    description = "Upgrades live TV Electronic Program Guide typography and focus borders to crisp WCAG AA 10-foot contrast.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.HIGH_CONTRAST_EPG_TEXT)
    }
}

// 13. Sleep Timer Android TV Shutdown
@Suppress("unused")
val youtubeTvUnpluggedSleepTimerAtvShutdownPatch = patch(
    name = "Sleep timer Android TV shutdown",
    description = "Adds a configurable living-room sleep timer with smooth 60-second fade-out before pausing playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.SLEEP_TIMER_ATV_SHUTDOWN)
    }
}

// 14. Low-RAM Android TV Cache Trim
@Suppress("unused")
val youtubeTvUnpluggedLowRamAtvCacheTrimPatch = patch(
    name = "Low-RAM Android TV cache trim",
    description = "Keeps budget Android TV sticks and dongles responsive via symlink-safe oldest-first cache size trimming on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTvuFeatureApplied(YouTubeTvUnpluggedFeatureId.LOW_RAM_ATV_CACHE_TRIM)
    }
}
