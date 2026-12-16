package app.untappd.patches.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.untappd.patches.shared.Constants
import app.untappd.patches.shared.DexKit

/**
 * Three third-party telemetry channels are wired into the app:
 *
 * - Sentry: `@sentry/react-native` initializes the native SDK from
 *   `RNSentryModule.initNativeSdk` and sends events through `captureEnvelope`.
 *   `initNativeSdk` resolves `true` without starting native Sentry, so the JS SDK
 *   chooses the native transport, and `captureEnvelope` / `captureReplay` resolve
 *   without sending anything. No crashes, ANRs, sessions or replay data leave the app.
 * - Firebase Analytics / Performance: the JS entry enables both at startup with
 *   `setAnalyticsCollectionEnabled(true)` and `dataCollectionEnabled = true`.
 *   Their manifest flags are forced off and the native setters become no-ops; the
 *   Analytics `logEvent` bridge is a no-op as well.
 * - Microsoft Clarity: disabled by default in remote config, but remote config can
 *   enable it. `ClarityModule.initialize` is rewritten to resolve without starting
 *   Clarity, so it stays off even if `clarity_enabled` is flipped server-side.
 */
@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Disables Sentry, Firebase Analytics/Performance and Microsoft Clarity reporting.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_UNTAPPD)

    execute {
        // Sentry RN bridge: pretend native initialization succeeded but skip starting
        // SentryAndroid; then drop captured envelopes and replays.
        DexKit.replaceBody(
            DexKit.method("io.sentry.react.RNSentryModule", "initNativeSdk", parameterCount = 2),
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )
        DexKit.replaceBody(
            DexKit.method("io.sentry.react.RNSentryModule", "captureEnvelope", parameterCount = 3),
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {p3, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )
        DexKit.replaceBody(
            DexKit.method("io.sentry.react.RNSentryModule", "captureReplay", parameterCount = 2),
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        // Firebase Analytics: keep collection off and swallow event calls.
        DexKit.replaceBody(
            DexKit.method(
                "io.invertase.firebase.analytics.ReactNativeFirebaseAnalyticsModule",
                "setAnalyticsCollectionEnabled",
                parameterCount = 2,
            ),
            """
                const/4 v0, 0x0
                invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )
        DexKit.replaceBody(
            DexKit.method(
                "io.invertase.firebase.analytics.ReactNativeFirebaseAnalyticsModule",
                "logEvent",
                parameterCount = 3,
            ),
            """
                const/4 v0, 0x0
                invoke-interface {p3, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        // Firebase Performance: block the JS startup enable call.
        DexKit.replaceBody(
            DexKit.method(
                "io.invertase.firebase.perf.ReactNativeFirebasePerfModule",
                "setPerformanceCollectionEnabled",
                parameterCount = 2,
            ),
            """
                const/4 v0, 0x0
                invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        // Microsoft Clarity: initialize resolves without calling Clarity.initialize.
        DexKit.replaceBody(
            DexKit.method(
                "com.microsoft.clarity.reactnative.ClarityModule",
                "initialize",
                parameterCount = 4,
            ),
            """
                const/4 v0, 0x0
                invoke-interface {p4, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """.trimIndent(),
        )

        // Manifest switches read by Firebase at process start, before JS runs.
        resourceXml("AndroidManifest.xml").use { xml ->
            val application = xml.elements("application").first()
            val switches = mapOf(
                "firebase_analytics_collection_enabled" to "false",
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
                "google_analytics_ssaid_collection_enabled" to "false",
                "google_analytics_automatic_screen_reporting_enabled" to "false",
                "google_analytics_default_allow_analytics_storage" to "false",
                "google_analytics_default_allow_ad_storage" to "false",
                "google_analytics_default_allow_ad_user_data" to "false",
                "google_analytics_default_allow_ad_personalization_signals" to "false",
                "firebase_performance_collection_enabled" to "false",
                "firebase_performance_collection_deactivated" to "true",
                "app_data_collection_default_enabled" to "false",
                "firebase_crashlytics_collection_enabled" to "false",
            )
            application.children("meta-data").forEach { meta ->
                val name = meta.attribute("android:name")
                val value = switches[name] ?: return@forEach
                meta.setAttribute("android:value", value)
            }
        }
    }
}
