package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch

// Turns off Firebase data collection through Firebase's own manifest flags, which is safe and
// needs no code changes: the SDK still loads, so nothing in the app crashes, but Analytics,
// Crashlytics and Performance collect and send nothing. The existing analytics flag is set true in
// the manifest, so it is removed and re-added as false. The others are not present, so they are
// added.
//
// Firebase Cloud Messaging is left untouched on purpose. The app's push notifications, delivered
// through OneSignal, ride on FCM, so disabling messaging would stop the notifications the owner
// wants to keep.
private val firebaseCollectionOff = manifestPatch(
    remove = setOf(
        "firebase_analytics_collection_enabled",
    ),
    addMetaData = mapOf(
        "firebase_analytics_collection_enabled" to false,
        "firebase_crashlytics_collection_enabled" to false,
        "firebase_performance_collection_enabled" to false,
        "google_analytics_adid_collection_enabled" to false,
        "google_analytics_ssaid_collection_enabled" to false,
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Turns off Firebase Analytics, Crashlytics and Performance data collection, so " +
        "no analytics, crash reports or performance traces are collected or sent. Push " +
        "notifications are left working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    dependsOn(firebaseCollectionOff)

    execute {}
}
