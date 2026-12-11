/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.weatherpro.misc.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.shared.AD_ID_PERMISSIONS
import app.smtgpm.patches.shared.FIREBASE_PRIVACY_FLAGS
import app.smtgpm.patches.shared.enableWebBlocking
import app.smtgpm.patches.shared.manifestPrivacyPatch
import app.smtgpm.patches.shared.webBlockerPatch
import app.smtgpm.patches.weatherpro.shared.APPLICATION_STARTER
import app.smtgpm.patches.weatherpro.shared.Constants.COMPATIBILITY_WEATHERPRO
import app.smtgpm.patches.weatherpro.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.weatherpro.shared.returnEarly

/** Components that run an SDK without the app's code asking for it. */
private val TRACKER_COMPONENTS = setOf(
    // Teragence collects network quality measurements with the device's location, in the
    // background; MetricsService is exported, so any app can start it.
    "com.teragence.client.service.MetricsService",
    "com.teragence.client.service.MetricsJobService",
    // Microsoft Clarity uploads its recorded sessions with this job.
    "com.microsoft.clarity.jobs.UploadSessionJob",
    // Firebase Analytics (Google Analytics for Firebase).
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

/**
 * Turns off the analytics and monitoring SDKs:
 *
 * - Microsoft Clarity (session recording: screens, taps and scrolls), which the app starts when its
 *   remote configuration says so: ApplicationStarter.setupClaritySDK returns at once.
 * - Firebase Analytics, Crashlytics, Performance Monitoring and Sessions: off with their manifest
 *   flags (the app's "share usage data" setting can no longer turn Analytics on).
 * - Teragence (network and location measurements): its services are removed.
 * - The advertising ID: its permissions are removed.
 *
 * Firebase Remote Config, Cloud Messaging (weather warnings) and Authentication are left alone.
 */
@Suppress("unused")
val disableTrackingPatch = bytecodePatch(
    name = "Disable analytics and tracking",
    description = "Turns off Microsoft Clarity, Firebase Analytics, Crashlytics, Teragence " +
        "and hides the advertising ID.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERPRO)

    dependsOn(
        manifestPrivacyPatch(
            PACKAGE_NAME,
            components = TRACKER_COMPONENTS,
            permissions = AD_ID_PERMISSIONS,
            metaData = FIREBASE_PRIVACY_FLAGS,
        ),
        webBlockerPatch,
    )

    execute {
        returnEarly(APPLICATION_STARTER, "setupClaritySDK")
        enableWebBlocking("blockTracking")
    }
}
