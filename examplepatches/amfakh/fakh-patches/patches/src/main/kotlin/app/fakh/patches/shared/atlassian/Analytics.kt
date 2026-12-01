/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared.atlassian

import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** SentryAndroid.init(Context, ...): the app, its provider and the React Native module all start Sentry through it. */
private object SentryInitFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Fatal error during SentryAndroid.init(...)"),
)

/** Segment's handler, which writes every identify, track and screen payload to the upload queue. */
private object SegmentEnqueueFingerprint : Fingerprint(
    name = "handleMessage",
    returnType = "V",
    strings = listOf("Could not add payload %s to queue: %s."),
)

/** Segment's flush, which uploads the queue, including what an unpatched run left in it. */
private object SegmentUploadFingerprint : Fingerprint(
    definingClass = "Lcom/segment/analytics/b;",
    returnType = "V",
    strings = listOf("Uploading payloads in queue to Segment."),
)

/** Statsig's report of its own exceptions. */
private object StatsigErrorReportFingerprint : Fingerprint(
    definingClass = "Lcom/statsig/androidsdk/ErrorBoundary;",
    name = "logException\$android_sdk_release",
    returnType = "V",
)

/** Statsig's upload of exposures and events. */
private object StatsigPostLogsFingerprint : Fingerprint(
    definingClass = "Lcom/statsig/androidsdk/StatsigNetworkImpl;",
    name = "apiPostLogs",
    returnType = "Ljava/lang/Object;",
)

/** Statsig's upload of the logs an earlier run failed to send. */
private object StatsigRetryLogsFingerprint : Fingerprint(
    definingClass = "Lcom/statsig/androidsdk/StatsigNetworkImpl;",
    name = "apiRetryFailedLogs",
    returnType = "Ljava/lang/Object;",
)

/**
 * Stops the Sentry, Segment and Statsig reporting that Jira and Confluence both carry. Statsig still fetches the
 * feature flags the apps run on, and only its event uploads are dropped.
 */
val atlassianAnalyticsPatch = patch {
    dependsOn(firebaseManifestPatch())

    execute {
        listOf(SentryInitFingerprint, SegmentEnqueueFingerprint, SegmentUploadFingerprint, StatsigErrorReportFingerprint)
            .forEach { it.method.addInstructions(0, "return-void") }
        // Both are suspend functions without a result, so returning at once is a finished upload to the caller.
        listOf(StatsigPostLogsFingerprint, StatsigRetryLogsFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }
    }
}
