/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.shared.Constants.IMDB
import dev.hyzor.patches.imdb.shared.Constants.KOTLIN_UNIT_INSTANCE
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.util.returnEarlyNull
import dev.hyzor.patches.util.returnEarlyVoid

/**
 * Stops IMDb's third-party trackers:
 *
 * - **comScore** — `Comscore.notifyStart` builds the `PublisherConfiguration` and calls
 *   `Analytics.start(context)`; made a no-op.
 * - **Branch** — `BranchInjectable.initSessionWhenSafe` is the suspend session-init entry;
 *   returning `Unit` finishes it before any Branch session starts.
 * - **AWS Pinpoint** — `PinpointCoordinator.isActive()` is the app's own
 *   `!isPinpointDisabled()` switch, so forcing it false skips `AWSMobileClient` and
 *   `PinpointManager` and turns every public method into a no-op. `getPinpointManager()`
 *   returns null for the two paths that don't check `isActive()`, and `firstLaunch()` plus
 *   `reportSubscriptionMetrics()` (Amazon Pmet, independent of Pinpoint) are no-oped too.
 * - **Amazon clickstream** — `ClickStreamBufferImpl.add` and `ClickstreamTimer.start` are
 *   no-oped, so nothing is buffered and the periodic sender never runs.
 * - **Play install referrer** — `InstallReferrerRetriever.retrieve` never reads or sends
 *   the referrer.
 *
 * Braze push notifications still come through FCM/Braze; the separate *Disable Braze*
 * patch turns those off.
 */
@Suppress("unused")
val blockTrackingPatch = patch(
    name = "Block tracking",
    description = "Stops the third-party trackers: comScore audience measurement, Branch attribution, the AWS " +
        "Pinpoint analytics and endpoint SDK, the Amazon clickstream and the Play install-referrer lookup. " +
        "Push notifications still come through Braze. Browsing, search and your watchlist aren't touched.",
    default = true,
) {
    compatibleWith(IMDB)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // comScore: nothing is registered or started.
        ComscoreNotifyStartFingerprint.method.returnEarlyVoid()

        // Branch: the suspend session-init returns Unit at once, so no Branch session starts.
        BranchInitSessionFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $KOTLIN_UNIT_INSTANCE
                return-object v0
            """.trimIndent(),
        )

        // AWS Pinpoint: stop the SDK from ever initializing. isActive() -> false is the app's own
        // "Pinpoint disabled" switch, so the constructor coroutine skips awsMobileClient.get() and
        // updatePinpointUserId (no AWSMobileClient, no PinpointManager, no TargetingClient endpoint
        // loop), and every public Pinpoint method becomes a no-op.
        PinpointIsActiveFingerprint.method.returnEarly(false)
        PinpointManagerFingerprint.method.returnEarlyNull()

        // Belt-and-braces: the first-launch analytics event and the subscription-metrics report
        // (the latter via Amazon Pmet, independent of the Pinpoint SDK) are not sent either.
        PinpointFirstLaunchFingerprint.method.returnEarlyVoid()
        PinpointReportMetricsFingerprint.method.returnEarlyVoid()

        // Amazon clickstream: nothing is added to the buffer (it would grow for as long as the app
        // runs, as nothing sends it), and the periodic send never starts.
        ClickStreamAddFingerprint.method.returnEarlyVoid()
        ClickstreamTimerStartFingerprint.method.returnEarlyVoid()

        // Install referrer: the Play referrer is never read or sent to the clickstream.
        InstallReferrerFingerprint.method.returnEarlyVoid()
    }
}
