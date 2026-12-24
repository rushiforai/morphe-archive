package app.x70ny0.patches.pressreader

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch

// Turns off Firebase data collection through Firebase's own manifest flags, which is safe and
// needs no code changes: the SDK still loads, so nothing in the app crashes, but Analytics,
// Crashlytics and In-App Messaging collect and send nothing. None of these flags are present in
// the manifest, so they are all added. Analytics is deactivated rather than merely disabled, so
// the app cannot turn it back on at runtime.
//
// In-App Messaging is a separate Firebase component that otherwise fetches promo campaigns from
// firebaseinappmessaging.googleapis.com on every cold start. Its own manifest flag
// firebase_inapp_messaging_auto_data_collection_enabled=false makes it skip that fetch and its
// impression logging without affecting the rest of the SDK.
//
// Firebase Cloud Messaging is left untouched on purpose. The app subscribes to push topics through
// FCM, so disabling messaging would stop the notifications the owner wants to keep.
private val firebaseCollectionOff = manifestPatch(
    remove = emptySet(),
    addMetaData = mapOf(
        "firebase_analytics_collection_deactivated" to true,
        "firebase_crashlytics_collection_enabled" to false,
        "google_analytics_adid_collection_enabled" to false,
        "google_analytics_ssaid_collection_enabled" to false,
        "firebase_inapp_messaging_auto_data_collection_enabled" to false,
    ),
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Turns off Firebase Analytics, Crashlytics and In-App Messaging data " +
        "collection, so no analytics, crash reports or promo campaign fetches are sent. Push " +
        "notifications are left working.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_PRESSREADER)

    dependsOn(firebaseCollectionOff)

    execute {}
}
