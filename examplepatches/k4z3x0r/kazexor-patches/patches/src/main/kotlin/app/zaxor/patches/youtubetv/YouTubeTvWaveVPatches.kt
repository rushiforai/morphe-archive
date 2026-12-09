// patches/src/main/kotlin/app/zaxor/patches/youtubetv/YouTubeTvWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave V OLED, Audio, D-Pad & Low-RAM Patches for YouTube for Android TV X0R

package app.zaxor.patches.youtubetv

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.COMPATIBILITY_YOUTUBE_TV
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.EXTENSION_FILE
import app.zaxor.patches.youtubetv.shared.YouTubeTvConstants.WAVE_V_HELPERS_CLASS
import app.zaxor.patches.youtubetv.shared.YouTubeTvFeatureId

// 13. OLED Burn-In Pixel Shift
@Suppress("unused")
val youtubeTvOledBurnInPixelShiftPatch = patch(
    name = "OLED burn-in pixel shift",
    description = "Applies a subtle periodic 2px orbital shift across Cobalt TV HUD chrome to protect OLED TV panels from static burn-in.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.OLED_BURNIN_PIXEL_SHIFT)
    }
}

// 14. Night Audio Dynamic Compressor
@Suppress("unused")
val youtubeTvNightAudioDynamicCompressPatch = patch(
    name = "Night audio dynamic compressor",
    description = "Engages a late-night dynamic loudness compressor in Cobalt Web Audio so sudden action spikes stay comfortable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.NIGHT_AUDIO_DYNAMIC_COMPRESS)
    }
}

// 15. D-Pad Fast Seek Multiplier
@Suppress("unused")
val youtubeTvDpadFastSeekMultiplierPatch = patch(
    name = "D-pad fast seek multiplier",
    description = "Accelerates consecutive D-pad Left/Right seek presses (10s -> 20s -> 30s -> 60s) for effortless scrubbing on TV remotes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.DPAD_FAST_SEEK_MULTIPLIER)
        TvDispatchKeyToImeFingerprint.methodOrNull?.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WAVE_V_HELPERS_CLASS->onRemoteKey(I)V",
        )
    }
}

// 16. High-Contrast TV Captions (WCAG AA)
@Suppress("unused")
val youtubeTvHighContrastCaptionsPatch = patch(
    name = "High-contrast TV captions",
    description = "Injects 10-foot living-room WCAG AA high-contrast subtitle styles into Cobalt for effortless readability from the couch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.HIGH_CONTRAST_TV_CAPTIONS)
    }
}

// 17. Sleep Timer TV Fade-Out
@Suppress("unused")
val youtubeTvSleepTimerFadeoutPatch = patch(
    name = "Sleep timer TV fade-out",
    description = "Adds a configurable bedtime TV sleep timer with a smooth 60-second audio fade-out before pausing playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.SLEEP_TIMER_TV_FADEOUT)
    }
}

// 18. Startup Memory Trim Guard
@Suppress("unused")
val youtubeTvStartupMemoryTrimGuardPatch = patch(
    name = "Startup memory trim guard",
    description = "Protects low-RAM Android TV sticks (1–2GB) by trimming stale disk caches safely on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeTvFeatureApplied(YouTubeTvFeatureId.STARTUP_MEMORY_TRIM_GUARD)
    }
}
