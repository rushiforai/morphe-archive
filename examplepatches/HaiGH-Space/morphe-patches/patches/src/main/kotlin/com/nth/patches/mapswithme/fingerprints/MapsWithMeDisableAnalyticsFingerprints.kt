package com.nth.patches.mapswithme.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprints matching analytics and tracking endpoints in MAPS.ME.
 */

// Matches org.alohalytics.Statistics.logEvent(String)
object AlohalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lorg/alohalytics/Statistics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

// Matches com.mapswithme.feature.app.analytics.AppAnalytics.sendEvent(...)
object AppAnalyticsSendEventFingerprint : Fingerprint(
    definingClass = "Lcom/mapswithme/feature/app/analytics/AppAnalytics;",
    name = "sendEvent",
    returnType = "V"
)

// Matches com.mapswithme.feature.app.analytics.FirebaseAnalyticsEngine.sendEvent(...)
object FirebaseAnalyticsEngineSendEventFingerprint : Fingerprint(
    definingClass = "Lcom/mapswithme/feature/app/analytics/FirebaseAnalyticsEngine;",
    name = "sendEvent",
    returnType = "V"
)
