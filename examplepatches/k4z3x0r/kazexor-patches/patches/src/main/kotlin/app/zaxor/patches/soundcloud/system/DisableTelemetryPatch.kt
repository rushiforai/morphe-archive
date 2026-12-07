// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/DisableTelemetryPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Smart telemetry blocker preserving PlaybackSessionEvent
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.TELEMETRY_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Smart telemetry blocker",
    description = "Drops UI, screen, ad, error, and performance analytics while keeping PlaybackSessionEvent intact so Play History and Top Fans leaderboard continue to work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_TELEMETRY)

        val provider = "${SC_ROOT}analytics/eventlogger/EventLoggerAnalyticsProvider;"

        exactMethodOrNull(
            provider,
            name = "b",
            returnType = "V",
            parameters = listOf("${SC_ROOT}foundation/events/TrackingEvent;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $TELEMETRY_CLASS->shouldTrackEvent(Ljava/lang/Object;)Z
                        move-result v0
                        if-nez v0, :zaxor_sc_allow_event
                        return-void
                        :zaxor_sc_allow_event
                        nop
                    """.trimIndent(),
                )
            }
        }

        listOf(
            "e" to listOf("${SC_ROOT}foundation/events/PlaybackPerformanceEvent;"),
            "g" to listOf("${SC_ROOT}foundation/events/PlaybackErrorEvent;"),
        ).forEach { (methodName, params) ->
            exactMethodOrNull(
                provider,
                name = methodName,
                returnType = "V",
                parameters = params,
            )?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $TELEMETRY_CLASS->shouldTrackTelemetry()Z
                            move-result v0
                            if-nez v0, :zaxor_sc_allow_telem
                            return-void
                            :zaxor_sc_allow_telem
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
