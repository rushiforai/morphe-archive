package dev.hyzor.patches.sleep.tracking

import app.morphe.patcher.Fingerprint

private const val ANALYTICS_MANAGER = "Lcom/urbandroid/sleep/share/analytics/FirebaseAnalyticsManager;"
private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

/**
 * `FirebaseAnalyticsManager.canEnableAnalyticsGlobally(Context)Z`
 *
 * The app's single analytics gate: `LogEventTemplate.send()` checks it before every event,
 * and `GlobalInitializator.initializeOnMainProcessOnly()` passes it to
 * `FirebaseAnalytics.setAnalyticsCollectionEnabled`. Forcing it to false stops the app's own
 * event pipeline and leaves the SDK at the manifest default (`false`).
 */
internal object AnalyticsEnabledGloballyFingerprint : Fingerprint(
    definingClass = ANALYTICS_MANAGER,
    name = "canEnableAnalyticsGlobally",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * `FirebaseAnalytics.setAnalyticsCollectionEnabled(Z)V`
 *
 * The SDK's own collection switch. The app calls it with `false` at startup when
 * [AnalyticsEnabledGloballyFingerprint] is patched, but the EU-consent snackbar in
 * `AlarmClock` (`lambda$showEuConsent$9`) calls it with `true` when the user agrees. Making
 * the method a no-op keeps the collection state at the manifest value (`false`) whatever the
 * UI asks for, including for the SDK's automatic `first_open`/`session_start` reporting.
 */
internal object FirebaseAnalyticsCollectionFingerprint : Fingerprint(
    definingClass = FIREBASE_ANALYTICS,
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)
