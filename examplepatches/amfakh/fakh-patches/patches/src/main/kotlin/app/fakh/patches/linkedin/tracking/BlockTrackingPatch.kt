/*
 * Based on Michii Patches by heyymichii, GPLv3:
 * https://github.com/heyymichii/michii-patches
 *
 * Modifications copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.linkedin.tracking

import app.fakh.patches.linkedin.shared.Constants.BLOCK_TRACKING
import app.fakh.patches.linkedin.shared.Constants.COMPATIBILITY_LINKEDIN
import app.fakh.patches.linkedin.shared.Constants.EXTENSION_PACKAGE
import app.fakh.patches.linkedin.shared.settingsPatch
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

/** MetricQueue.queueMetric(IMetricAdapter, Tracker, CustomTrackingEventBuilder, CopyOnWriteArraySet). */
private object QueueMetricFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/litrackinglib/network/MetricQueue;",
    name = "queueMetric",
    returnType = "V",
    parameters = listOf("L", "L", "L", "Ljava/util/concurrent/CopyOnWriteArraySet;"),
)

/**
 * LiTrackerExtensionKt.sendEvent(LiTracker, TrackingEventBuilder, PageInstance, ...): the proto events (page
 * navigations, generic clicks and impressions) are built here and routed to the tracking API without MetricQueue.
 */
private object ProtoSendEventFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/tracking/grpc/extensions/LiTrackerExtensionKt;",
    name = "sendEvent",
    returnType = "V",
)

/** AttributionTrackerImpl.convert(WebView, WebResourceRequest): records an ad conversion seen in the in-app browser. */
private object AdConversionFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/ads/attribution/AttributionTrackerImpl;",
    name = "convert",
    returnType = "V",
)

/**
 * AttributionTrackerSenderImpl.sendEvent(CustomTrackingEventBuilder): queues an ad measurement event for
 * linkedin-measure.com. It answers whether the event was taken.
 */
private object AdMeasurementFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/ads/attribution/impl/tracker/AttributionTrackerSenderImpl;",
    name = "sendEvent",
    returnType = "Z",
)

/** MetricsSensor.startPeriodicUploadToNetwork(): uploads the app's counters to /sensorCollect. */
private object MetricsUploadFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/tracking/sensor/MetricsSensor;",
    name = "startPeriodicUploadToNetwork",
    returnType = "V",
)

/** AttributionTrackerImpl.save(UnifiedSponsoredMetadata, CustomTrackingEventBuilder): records a sponsored engagement. */
private object AdEngagementFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/ads/attribution/AttributionTrackerImpl;",
    name = "save",
    returnType = "V",
)

/**
 * Bitmovin's HttpClient.post(url, body, Callback, Boolean): every request of the Bitmovin video analytics SDK that
 * LinkedIn Live videos use. The app leaves randomizeUserId off, so the events carry ANDROID_ID as the user ID.
 */
private object BitmovinPostFingerprint : Fingerprint(
    definingClass = "Lcom/bitmovin/analytics/utils/HttpClient;",
    name = "post",
    returnType = "V",
)

/** FlagshipAdvertisingIdProvider.fetchAdvertisingIdInfo(): reads the advertising ID from Play services into prefs. */
private object FetchAdvertisingIdFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/infra/app/FlagshipAdvertisingIdProvider;",
    name = "fetchAdvertisingIdInfo",
    returnType = "V",
)

/** Tracker.getAdvertiserId(): the advertising ID put in the header of every tracking event. */
private object TrackerAdvertiserIdFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/litrackinglib/metric/Tracker;",
    name = "getAdvertiserId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** Tracker.isAdTrackingLimited(): sent next to the advertising ID. */
private object TrackerAdTrackingLimitedFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/litrackinglib/metric/Tracker;",
    name = "isAdTrackingLimited",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val blockTrackingPatch = patch(
    name = "Disable analytics",
    description = "Stops most LinkedIn analytics events, video analytics, ad conversion and measurement tracking, performance counters and the advertising ID from being sent.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LINKEDIN)
    category("Chat & privacy")
    dependsOn(settingsPatch)

    execute {
        register(BLOCK_TRACKING)

        // Every hooked method has a free local at entry, so v0 is scratch. These return nothing, so they end early.
        listOf(
            QueueMetricFingerprint,
            ProtoSendEventFingerprint,
            AdConversionFingerprint,
            AdEngagementFingerprint,
            BitmovinPostFingerprint,
            FetchAdvertisingIdFingerprint,
            MetricsUploadFingerprint,
        ).forEach {
            it.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_PACKAGE/TrackingPatch;->blockTracking()Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", it.method.getInstruction(0))
            )
        }

        TrackerAdvertiserIdFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_PACKAGE/TrackingPatch;->advertiserId()Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :original
                    return-object v0
                """,
                ExternalLabel("original", getInstruction(0))
            )
        }
        // Both answer true while blocked: ad tracking is limited, and the measurement event counts as taken.
        listOf(TrackerAdTrackingLimitedFingerprint.method, AdMeasurementFingerprint.method).forEach { method ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_PACKAGE/TrackingPatch;->blockTracking()Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """,
                ExternalLabel("original", method.getInstruction(0))
            )
        }
    }
}
