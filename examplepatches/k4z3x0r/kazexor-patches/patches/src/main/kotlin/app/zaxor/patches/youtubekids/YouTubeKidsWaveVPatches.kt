// patches/src/main/kotlin/app/zaxor/patches/youtubekids/YouTubeKidsWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave V Child Safety, Wellness & A11y Patches for YouTube Kids X0R

package app.zaxor.patches.youtubekids

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CATEGORY_EXPERIENCE
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.COMPATIBILITY_YOUTUBE_KIDS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.EXTENSION_FILE
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.WAVE_V_HELPERS_CLASS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsFeatureId

// 13. Bedtime Gentle Dimmer
@Suppress("unused")
val youtubeKidsBedtimeGentleDimmerPatch = patch(
    name = "Bedtime gentle dimmer",
    description = "Progressively applies a warm amber eye-protection dimmer during configured bedtime hours (default 20:00–06:00).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.BEDTIME_GENTLE_DIMMER)
    }
}

// 14. Session Break Reminder
@Suppress("unused")
val youtubeKidsSessionBreakReminderPatch = patch(
    name = "Session break reminder",
    description = "Tracks continuous child viewing sessions and triggers a gentle eye-rest break reminder after the configured interval.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.SESSION_BREAK_REMINDER)
    }
}

// 15. Safe Volume Ceiling
@Suppress("unused")
val youtubeKidsSafeVolumeCeilingPatch = patch(
    name = "Safe volume ceiling",
    description = "Protects children's hearing by capping media playback volume at a configurable safe ceiling (default 65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.SAFE_VOLUME_CEILING)
    }
}

// 16. High-Contrast Captions (WCAG AA)
@Suppress("unused")
val youtubeKidsHighContrastCaptionsPatch = patch(
    name = "High-contrast captions",
    description = "Applies WCAG AA high-contrast subtitle styling and enlarged legibility scaling for early readers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.HIGH_CONTRAST_CAPTIONS)
    }
}

// 17. Accidental Back Lock
@Suppress("unused")
val youtubeKidsAccidentalBackLockPatch = patch(
    name = "Accidental back lock",
    description = "Requires pressing Back twice within 2 seconds on MainActivity so kids do not exit playback accidentally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.ACCIDENTAL_BACK_LOCK)
        classDefByOrNull("Lcom/google/android/apps/youtube/kids/main/MainActivity;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && ykLocalRegs(it) >= 1
            }?.let { m ->
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $WAVE_V_HELPERS_CLASS->shouldInterceptActivityBack(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :yk_allow_back
                        return-void
                    """.trimIndent(),
                    ExternalLabel("yk_allow_back", orig),
                )
            }
        }
    }
}

// 18. Local Watch Time Summary
@Suppress("unused")
val youtubeKidsLocalWatchTimeSummaryPatch = patch(
    name = "Local watch time summary",
    description = "Records daily on-device viewing minutes for parents with 100% offline JSON summary export (zero cloud sync).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.LOCAL_WATCH_TIME_SUMMARY)
    }
}
