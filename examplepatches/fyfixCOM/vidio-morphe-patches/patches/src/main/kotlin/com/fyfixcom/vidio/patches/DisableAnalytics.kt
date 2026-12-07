package com.fyfixcom.vidio.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.fyfixcom.vidio.patches.shared.COMPATIBILITY_VIDIO

/**
 * Cuts every telemetry path out of the app without touching content or ad logic:
 *
 * 1. Whisper ad telemetry (`jbl` implements `Tracker`) — `sendEvent` and
 *    `sendScreenView` return immediately, so scene/analytics events never reach
 *    the publisher. The scene gateways (`Api.getContentScene`,
 *    `Api.isShowAllowed`) are deliberately left alone: they decide ad content.
 * 2. Firebase Analytics — `logEvent(String, Bundle)` and `setCurrentScreen`
 *    are dropped at the API surface.
 * 3. GMS measurement uploads — `AppMeasurementJobService.onStartJob` reports
 *    "nothing to do" and `AppMeasurementService.onStartCommand` returns
 *    START_NOT_STICKY, so queued analytics batches are never flushed.
 *
 * Both measurement services are manifest-declared and their method names are
 * kept by R8, so this stays stable across builds.
 */
@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics & tracking",
    description = "Blocks Whisper ad telemetry, Firebase Analytics events and GMS measurement uploads so no usage data leaves the device. Original APK: https://www.vidio.com/",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDIO)

    execute {
        WhisperSendEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        WhisperSendScreenViewFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        FirebaseLogEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        FirebaseCurrentScreenFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        // locals 0 → reuse p0 (this) for the boolean return: false = no job work.
        AnalyticsJobServiceFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0

                return p0
            """,
        )

        // locals 0 → return START_NOT_STICKY (2) instead of scheduling uploads.
        AnalyticsServiceFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x2

                return p0
            """,
        )
    }
}
