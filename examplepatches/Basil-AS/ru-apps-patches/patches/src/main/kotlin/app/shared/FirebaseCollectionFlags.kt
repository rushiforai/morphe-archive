package app.shared

import org.w3c.dom.Element

/**
 * Disable only analytics-specific collection. FirebaseMessaging.AutoInit falls back to
 * FirebaseApp.isDataCollectionDefaultEnabled() when the app has no explicit FCM setting.
 * Changing firebase_data_collection_default_enabled therefore also changes push token
 * initialization/refresh. Preserve both that global setting and all FCM consent settings.
 * https://github.com/firebase/firebase-android-sdk/blob/main/firebase-messaging/src/main/java/com/google/firebase/messaging/FirebaseMessaging.java
 */
internal fun Element.disableFirebaseAnalyticsCollection() {
    listOf(
        "firebase_analytics_collection_enabled",
        "firebase_crashlytics_collection_enabled",
        "firebase_performance_collection_enabled",
        "firebase_performance_logcat_enabled",
        "google_analytics_adid_collection_enabled",
        "google_analytics_deferred_deep_link_enabled",
    ).forEach { name -> setApplicationMetaData(name, "false") }
}
