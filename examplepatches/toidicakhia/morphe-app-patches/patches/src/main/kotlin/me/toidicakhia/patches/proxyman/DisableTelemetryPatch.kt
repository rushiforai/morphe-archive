package me.toidicakhia.patches.proxyman

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private val TELEMETRY_PROVIDERS = setOf(
    "com.google.firebase.provider.FirebaseInitProvider",
    "io.sentry.android.core.SentryInitProvider",
    "io.sentry.android.core.SentryPerformanceProvider",
)

private fun removeTelemetryProviders(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element ?: return
    val providers = application.getElementsByTagName("provider")
    for (index in providers.length - 1 downTo 0) {
        val provider = providers.item(index) as? Element ?: continue
        if (provider.getAttribute("android:name") in TELEMETRY_PROVIDERS) {
            provider.parentNode?.removeChild(provider)
        }
    }
}
private const val FIREBASE_APP = "Lcom/google/firebase/FirebaseApp;"
private const val SENTRY_INIT = "Lio/sentry/internal/debugmeta/c;"
private const val FIREBASE_INIT_CALL =
    "invoke-static {p0}, $PROXYMAN_RUNTIME->maybeInitializeFirebase(Landroid/content/Context;)Ljava/lang/Object;"
private const val FIREBASE_INIT_TOGGLE_CALL =
    "invoke-static {v0}, $PROXYMAN_RUNTIME->maybeInitializeFirebase(Landroid/content/Context;)Ljava/lang/Object;"
private const val SENTRY_INIT_CALL =
    "invoke-static {v0, p0, v8}, $PROXYMAN_RUNTIME->maybeInitSentry(Ljava/lang/Object;Landroid/app/Application;Ljava/lang/Object;)V"
private const val SENTRY_TOGGLE_INIT_CALL =
    "invoke-static {v0, v1, v2}, $PROXYMAN_RUNTIME->maybeInitSentry(Ljava/lang/Object;Landroid/app/Application;Ljava/lang/Object;)V"

/**
 * Defaults Firebase Analytics, Crashlytics and Sentry to off while keeping the
 * runtime "Disable analytics / telemetry" switch able to restore stock init.
 */
@Suppress("unused")
val proxymanDisableTelemetryPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics, Crashlytics and Sentry telemetry.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)
    extendWith("extensions/extension.mpe")

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("io.sentry.auto-init", "false")
            removeTelemetryProviders(document)
        }

        // ProxymanApp.onCreate(): skip FirebaseApp initialization while the
        // switch is on (the call returns null and the following if-eqz skips
        // FirebaseAnalytics), and route Sentry init through the same gate.
        val appOnCreate = ProxymanAppOnCreateFingerprint.match().method
        val firebaseIndex = appOnCreate.requireMethodCall(FIREBASE_APP, "initializeApp")
        appOnCreate.replaceInstruction(firebaseIndex, FIREBASE_INIT_CALL)
        val sentryIndex = appOnCreate.requireMethodCall(SENTRY_INIT, "J")
        appOnCreate.replaceInstruction(sentryIndex, SENTRY_INIT_CALL)

        // The App Settings analytics and crash-report switches call the same
        // SDK entry points when the user toggles them.
        val analyticsToggle = ProxymanAnalyticsToggleFingerprint.match().method
        val toggleFirebaseIndex = analyticsToggle.requireMethodCall(FIREBASE_APP, "initializeApp")
        analyticsToggle.replaceInstruction(toggleFirebaseIndex, FIREBASE_INIT_TOGGLE_CALL)
        val toggleSentryIndex = analyticsToggle.requireMethodCall(SENTRY_INIT, "J")
        analyticsToggle.replaceInstruction(toggleSentryIndex, SENTRY_TOGGLE_INIT_CALL)

        // Fresh installs default both app switches to off; v3 is the false
        // register and v4 the key register in ha.c.<init> at that point.
        val preferences = ProxymanSettingsPrefsFingerprint.match().method
        for (key in listOf("analytics_enabled", "crash_report_enabled")) {
            val stringIndex = preferences.indexOfStringConstant(key)
            if (stringIndex < 0) {
                throw PatchException("Proxyman settings default for $key not found")
            }
            val getBooleanIndex = preferences.findMethodCallAfter(
                stringIndex,
                "Landroid/content/SharedPreferences;",
                "getBoolean",
            )
            if (getBooleanIndex < 0) {
                throw PatchException("Proxyman settings read for $key not found")
            }
            preferences.replaceInstruction(
                getBooleanIndex,
                "invoke-interface {v2, v4, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z",
            )
        }
    }
}
