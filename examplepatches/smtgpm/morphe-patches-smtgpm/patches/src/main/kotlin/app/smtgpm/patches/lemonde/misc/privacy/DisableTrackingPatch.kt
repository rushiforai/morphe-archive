/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.lemonde.misc.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.lemonde.shared.Constants.COMPATIBILITY_LEMONDE
import app.smtgpm.patches.lemonde.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.lemonde.shared.Configuration
import app.smtgpm.patches.lemonde.shared.forceInactive
import app.smtgpm.patches.shared.AD_ID_PERMISSIONS
import app.smtgpm.patches.shared.FIREBASE_PRIVACY_FLAGS
import app.smtgpm.patches.shared.enableWebBlocking
import app.smtgpm.patches.shared.manifestPrivacyPatch
import app.smtgpm.patches.shared.webBlockerPatch

/** Firebase Analytics (Google Analytics for Firebase) components. */
private val TRACKER_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

/**
 * The app starts its analytics services from its configuration, one section per service with an
 * "active" flag. These sections are turned off whatever the server sends:
 *
 * - Amplitude (product analytics and session replay)
 * - AppsFlyer (install and marketing attribution)
 * - Piano Analytics / AT Internet (audience measurement)
 * - Firebase Analytics
 * - Forecast (Le Monde's own event tracking, which also runs "consentless")
 * - "generic" analytics (Google Ad Manager audience events)
 *
 * The article pages get the same treatment: their requests to these services and to other
 * measurement services get an empty answer. Firebase's manifest flags turn off Analytics,
 * Crashlytics and Sessions for good, and the advertising ID permissions are removed.
 *
 * Batch (breaking news notifications), Purchasely (subscriptions), the capping service (account
 * sharing limits of subscriptions) and Twipe (the newspaper edition) are left alone.
 */
@Suppress("unused")
val disableTrackingPatch = bytecodePatch(
    name = "Disable analytics and tracking",
    description = "Turns off Amplitude, AppsFlyer, Piano, Firebase Analytics and Le Monde's own " +
        "tracking, in the app and in the articles, and hides the advertising ID.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LEMONDE)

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
        listOf(
            Configuration.AMPLITUDE,
            Configuration.APPSFLYER,
            Configuration.PIANO,
            Configuration.FIREBASE,
            Configuration.FORECAST,
            Configuration.GENERIC_ANALYTICS,
        ).forEach { forceInactive(it) }

        enableWebBlocking("blockTracking")
    }
}
