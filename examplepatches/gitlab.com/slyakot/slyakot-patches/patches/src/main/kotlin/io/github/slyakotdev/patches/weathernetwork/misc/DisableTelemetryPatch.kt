package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.methodIn
import io.github.slyakotdev.patches.weathernetwork.shared.prepend
import io.github.slyakotdev.patches.weathernetwork.shared.resolvePromiseEmptyMap
import io.github.slyakotdev.patches.weathernetwork.shared.resolvePromiseEmptyString
import io.github.slyakotdev.patches.weathernetwork.shared.resolvePromiseFalse
import io.github.slyakotdev.patches.weathernetwork.shared.resolvePromiseNull
import io.github.slyakotdev.patches.weathernetwork.shared.returnBoolean
import io.github.slyakotdev.patches.weathernetwork.shared.returnEmptyString
import io.github.slyakotdev.patches.weathernetwork.shared.returnNull
import io.github.slyakotdev.patches.weathernetwork.shared.returnVoid

private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
)

private val OPT_OUT_METADATA = linkedMapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "in_app_messaging_auto_collection_enabled" to "false",
    "firebase_inapp_messaging_auto_data_collection_enabled" to "false",
    "rnfirebase_crashlytics_auto_collection_enabled" to "false",
    "rnfirebase_crashlytics_javascript_exception_handler_chaining_enabled" to "false",
    "rnfirebase_crashlytics_is_error_generation_on_js_crash_enabled" to "false",
    "app_data_collection_default_enabled" to "false",
    "delivery_metrics_exported_to_big_query_enabled" to "false",
    "com.facebook.sdk.AutoInitEnabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
)

private val DISABLED_PROVIDERS = setOf(
    "com.google.android.gms.ads.MobileAdsInitProvider",
    "io.invertase.firebase.crashlytics.ReactNativeFirebaseCrashlyticsInitProvider",
)

private val DISABLED_SERVICES = setOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.ads.AdService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.microsoft.clarity.jobs.UploadSessionJob",
    "com.google.android.gms.tagmanager.TagManagerService",
)

private val DISABLED_RECEIVERS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.pelmorex.android.features.widget.tracking.WidgetTrackingReceiver",
    "com.pelmorex.abl.locationproviders.PLSBootReceiver",
)

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry & tracking",
    description = "Disables telemetry, crash reporting, analytics, attribution and ad SDKs in The Weather " +
        "Network 7.18.1.11215 and 8.0.0.12544: Firebase Analytics, Performance, Crashlytics and In-App " +
        "Messaging, Microsoft Clarity, comScore, Kochava, location breadcrumbs, Embrace, Marfeel Compass, " +
        "Amazon APS, Prebid, Nimbus, Google Mobile Ads / AdServices and the app's own GA4/telemetry reporters; " +
        "removes the advertising ID/AdsServices permissions, tracking components and meta-data. Remote Config, " +
        "FCM notifications, weather, maps and news/video playback are kept.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(pairIpStripPatch)

    execute {
        patchTelemetryManifest()
        if (isWeatherNetwork8()) {
            patchTelemetry8()
        } else {
            patchTelemetry7()
        }
    }
}

private fun patchTelemetryManifest() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.elements("uses-permission")
            .filter { it.attribute("android:name") in TRACKING_PERMISSIONS }
            .toList()
            .forEach { it.remove() }

        manifest.elements("provider")
            .filter { it.attribute("android:name") in DISABLED_PROVIDERS }
            .toList()
            .forEach { it.setAttribute("android:enabled", "false") }

        manifest.elements("service")
            .filter { it.attribute("android:name") in DISABLED_SERVICES }
            .toList()
            .forEach { it.setAttribute("android:enabled", "false") }

        manifest.elements("receiver")
            .filter { it.attribute("android:name") in DISABLED_RECEIVERS }
            .toList()
            .forEach { it.setAttribute("android:enabled", "false") }

        // Firebase Crashlytics is fully disabled in both versions: remove its Firebase
        // component registrars from ComponentDiscoveryService so the SDK, its session
        // subscriber and any native crash handler are never started.
        manifest.elements("service")
            .filter {
                it.attribute("android:name") ==
                    "com.google.firebase.components.ComponentDiscoveryService"
            }
            .flatMap { it.elements("meta-data").toList() }
            .filter {
                it.attribute("android:name")?.startsWith(
                    "com.google.firebase.components:com.google.firebase.crashlytics.",
                ) == true
            }
            .forEach { it.remove() }

        val application = manifest.elements("application").first()
        val metadata = application.elements("meta-data").toList()
        OPT_OUT_METADATA.forEach { (name, value) ->
            val existing = metadata.filter { it.attribute("android:name") == name }
            if (existing.isEmpty()) {
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            } else {
                existing.forEach { it.setAttribute("android:value", value) }
            }
        }
        // Ads SDK app id is not needed once initialisation is disabled.
        application.elements("meta-data")
            .filter {
                it.attribute("android:name") == "com.google.android.gms.ads.APPLICATION_ID" ||
                    it.attribute("android:name") == "com.google.android.gms.ads.INTEGRATION_MANAGER"
            }
            .toList()
            .forEach { it.remove() }
        // Remove the Privacy Sandbox/AdServices configuration property.
        application.elements("property")
            .filter { it.attribute("android:name") == "android.adservices.AD_SERVICES_CONFIG" }
            .toList()
            .forEach { it.remove() }
    }
}

private fun patchTelemetry7() {
    // Firebase Crashlytics: its registrar is removed from the manifest, so return an inert
    // instance for the app's logger tree and make every public reporting method a no-op.
    methodIn(
        "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
        "getInstance",
        emptyList(),
        "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    ).prepend(
        """
            new-instance v0, Lcom/google/firebase/crashlytics/FirebaseCrashlytics;
            const/4 v1, 0x0
            invoke-direct {v0, v1}, Lcom/google/firebase/crashlytics/FirebaseCrashlytics;-><init>(Lcom/google/firebase/crashlytics/internal/common/CrashlyticsCore;)V
            return-object v0
        """.trimIndent(),
    )
    val crashlytics = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
    methodIn(crashlytics, "log", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(crashlytics, "recordException", listOf("Ljava/lang/Throwable;"), "V").returnVoid()
    methodIn(
        crashlytics,
        "setCustomKey",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "V",
    ).returnVoid()

    // App initializer: Mobile Ads, Firebase/InAppMessaging, Kochava.
    val appInitializer = "Lmn/f;"
    methodIn(appInitializer, "b", listOf("Landroid/content/Context;"), "V").returnVoid()
    methodIn(appInitializer, "c", listOf("Landroid/content/Context;"), "V").returnVoid()
    methodIn(appInitializer, "d", listOf("Landroid/content/Context;"), "V").returnVoid()

    // Firebase Performance traces.
    val performance = "Lmz/g;"
    methodIn(performance, "a", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(performance, "b", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(performance, "c", listOf("Ljava/lang/String;"), "V").returnVoid()

    // GA4 tracking manager and its Firebase tracker.
    val ga4 = "Ll00/d;"
    methodIn(ga4, "i", listOf("Ljava/lang/String;", "Ljava/util/Map;", "Lzl/c;"), "V").returnVoid()
    methodIn(ga4, "k", listOf("Ljava/lang/String;", "Ljava/util/Map;"), "V").returnVoid()
    methodIn(ga4, "l", listOf("Ljava/util/Map;", "Lzl/c;"), "V").returnVoid()
    methodIn("Ll00/a;", "a", listOf("Ljava/lang/String;", "Ljava/util/Map;"), "V").returnVoid()

    // Microsoft Clarity: initializer and screen-name tagging.
    methodIn("Lso/c;", "e", listOf("Landroid/content/Context;", "Ljava/lang/String;"), "Z")
        .returnBoolean(false)
    val clarity = "Lso/d;"
    methodIn(clarity, "b", listOf("Lnl/j;", "Ljava/lang/String;"), "V").returnVoid()
    methodIn(clarity, "d", listOf("Ljava/util/Map;"), "V").returnVoid()

    // comScore SDK manager.
    val comScore = "Lin/d;"
    methodIn(comScore, "g", emptyList(), "V").returnVoid()
    methodIn(comScore, "h", emptyList(), "V").returnVoid()
    methodIn(comScore, "i", emptyList(), "V").returnVoid()
    methodIn(comScore, "j", emptyList(), "V").returnVoid()

    // The app's own telemetry logger.
    val telemetry = "Lsy/d;"
    methodIn(telemetry, "b", emptyList(), "V").returnVoid()
    methodIn(telemetry, "j", emptyList(), "V").returnVoid()
    methodIn(
        telemetry,
        "c",
        listOf(
            "Lcom/pelmorex/telemetry/schema/Category;",
            "Lcom/pelmorex/telemetry/schema/Event;",
            "Lcom/pelmorex/telemetry/schema/Cause;",
            "Lcom/pelmorex/telemetry/schema/Level;",
            "Ljava/lang/String;",
            "Lyn/f;",
            "Ljava/lang/String;",
            "Lsy/b;",
            "Ljava/util/Map;",
            "Lcom/pelmorex/telemetry/schema/Product;",
            "Ljava/lang/Integer;",
            "Lgz/b;",
        ),
        "V",
    ).returnVoid()
    methodIn(
        telemetry,
        "e",
        listOf(
            "Lcom/pelmorex/telemetry/schema/Category;",
            "Lcom/pelmorex/telemetry/schema/Event;",
            "Lyn/f;",
            "Ljava/lang/String;",
            "Lsy/b;",
            "Lcom/pelmorex/telemetry/schema/Product;",
        ),
        "V",
    ).returnVoid()
    methodIn(
        telemetry,
        "f",
        listOf(
            "Lcom/pelmorex/telemetry/schema/Category;",
            "Lcom/pelmorex/telemetry/schema/Event;",
            "Lyn/f;",
            "Ljava/lang/String;",
            "Lsy/b;",
            "Lcom/pelmorex/telemetry/schema/Product;",
        ),
        "V",
    ).returnVoid()
    methodIn(
        telemetry,
        "h",
        listOf(
            "Lcom/pelmorex/telemetry/schema/Category;",
            "Lcom/pelmorex/telemetry/schema/Event;",
            "Ljava/lang/String;",
            "Landroid/webkit/WebResourceRequest;",
            "Landroid/webkit/WebResourceResponse;",
            "Landroid/webkit/WebResourceError;",
            "Landroid/net/http/SslError;",
            "Lcom/pelmorex/telemetry/schema/Product;",
        ),
        "V",
    ).returnVoid()

    // Embrace crash/telemetry SDK: never start the SDK or forward log/span events.
    methodIn(
        "Lio/embrace/android/embracesdk/Embrace;",
        "start",
        listOf("Landroid/content/Context;"),
        "V",
    ).returnVoid()
    methodIn(
        "Lio/embrace/android/embracesdk/Embrace;",
        "start",
        listOf("Landroid/content/Context;", "Lio/embrace/android/embracesdk/a;"),
        "V",
    ).returnVoid()
    val embrace = "Lbz/i;"
    methodIn(embrace, "o", emptyList(), "V").returnVoid()
    methodIn(
        embrace,
        "r",
        listOf(
            "Ljava/lang/String;",
            "Lio/embrace/android/embracesdk/Severity;",
            "Ljava/util/Map;",
        ),
        "V",
    ).returnVoid()
    methodIn(embrace, "w", listOf("Ljava/lang/String;", "Lbz/l;"), "Lbz/l;").returnNull()

    // Marfeel Compass video/page tracking (native SDK and its VideoPlaybackActivity wrapper).
    methodIn(
        "Lcom/marfeel/compass/tracker/CompassTracking\$Companion;",
        "initialize",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "I"),
        "V",
    ).returnVoid()
    val marfeel = "Lov/a;"
    methodIn(
        marfeel,
        "a",
        listOf("Lcom/pelmorex/android/features/video/model/VideoUiModel;"),
        "V",
    ).returnVoid()
    methodIn(marfeel, "b", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(marfeel, "c", emptyList(), "V").returnVoid()
    methodIn(marfeel, "e", listOf("Ljava/lang/String;", "D"), "V").returnVoid()
    methodIn(marfeel, "f", listOf("Ljava/lang/String;", "D"), "V").returnVoid()
    methodIn(marfeel, "g", listOf("Ljava/lang/String;", "D"), "V").returnVoid()

    // Location breadcrumbs: do not start or update saved-location uploads, and cancel any
    // already scheduled breadcrumb sync.
    val breadcrumbs = "Lwz/c;"
    methodIn(breadcrumbs, "i", emptyList(), "V").returnVoid()
    methodIn(breadcrumbs, "l", emptyList(), "V").returnVoid()
    methodIn(breadcrumbs, "h", emptyList(), "V").prepend(
        """
            iget-object v0, p0, Lwz/c;->e:Lav/a;
            invoke-interface {v0}, Lav/a;->b()Lcom/pelmorex/android/features/settings/model/UserSettingModel;
            move-result-object v0
            invoke-virtual {v0}, Lcom/pelmorex/android/features/settings/model/UserSettingModel;->getUupId()Ljava/lang/String;
            move-result-object v0
            iget-object v1, p0, Lwz/c;->f:Lwz/d;
            iget-object v2, p0, Lwz/c;->j:Lmn/m;
            invoke-virtual {v2}, Lmn/m;->getVersionName()Ljava/lang/String;
            move-result-object v2
            invoke-virtual {v1, v0, v2}, Lwz/d;->a(Ljava/lang/String;Ljava/lang/String;)Lcom/pelmorex/data/sdk/location/breadcrumbs/PelmorexLocationProvider;
            move-result-object v0
            iget-object v1, p0, Lwz/c;->a:Landroid/app/Application;
            invoke-virtual {v0, v1}, Lcom/pelmorex/data/sdk/location/breadcrumbs/PelmorexLocationProvider;->stop(Landroid/content/Context;)V
            return-void
        """.trimIndent(),
    )

    // Firebase In-App Messaging: disable automatic campaign fetch and display.
    methodIn(
        "Lcom/google/firebase/inappmessaging/internal/DataCollectionHelper;",
        "isAutomaticDataCollectionEnabled",
        emptyList(),
        "Z",
    ).returnBoolean(false)
    methodIn(
        "Lcom/google/firebase/inappmessaging/internal/InAppMessageStreamManager;",
        "createFirebaseInAppMessageStream",
        emptyList(),
        "Lx70/h;",
    ).prepend(
        """
            invoke-static {}, Lx70/h;->i()Lx70/h;
            move-result-object t0
            return-object t0
        """.trimIndent(),
    )
    methodIn(
        "Lcom/google/firebase/inappmessaging/FirebaseInAppMessaging;",
        "setMessageDisplayComponent",
        listOf("Lcom/google/firebase/inappmessaging/FirebaseInAppMessagingDisplay;"),
        "V",
    ).returnVoid()

    // Header bidding ad SDKs (Prebid, Amazon APS, Nimbus).
    methodIn("Lxp/l;", "a", emptyList(), "V").returnVoid()
    methodIn("Lxp/b;", "a", emptyList(), "V").returnVoid()
    val nimbus = "Lxp/g;"
    methodIn(nimbus, "i", emptyList(), "V").returnVoid()
    methodIn(nimbus, "j", emptyList(), "V").returnVoid()
    methodIn("Lwp/b;", "l", emptyList(), "V").returnVoid()
}

private fun patchTelemetry8() {
    // Skip Google Mobile Ads initialization.
    methodIn(
        "Lcom/pelmorex/gap/MainApplication\$b;",
        "invokeSuspend",
        listOf("Ljava/lang/Object;"),
        "Ljava/lang/Object;",
    ).prepend(
        """
            sget-object p1, LMi/E;->a:LMi/E;
            return-object p1
        """.trimIndent(),
    )

    // Install-referrer attribution exposed by react-native-device-info.
    val deviceInfo = "Lcom/learnium/RNDeviceInfo/RNDeviceModule;"
    methodIn(
        deviceInfo,
        "getInstallReferrer",
        listOf("Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseEmptyString()
    methodIn(deviceInfo, "getInstallReferrerSync", emptyList(), "Ljava/lang/String;")
        .returnEmptyString()
    // The RNDeviceInfo constructor also starts an install-referrer connection in the
    // background; stop that lambda before it queries Play services.
    methodIn(
        "Lcom/learnium/RNDeviceInfo/g;",
        "a",
        listOf("Lcom/learnium/RNDeviceInfo/g;", "Landroid/content/Context;"),
        "V",
    ).returnVoid()

    // Header bidding / ad config initialization and video preroll ads.
    methodIn(
        "Lcom/pelmorex/gap/ads/RNAdConfigModule;",
        "initialize",
        listOf("Lcom/facebook/react/bridge/ReadableMap;"),
        "V",
    ).returnVoid()
    methodIn(
        "Lcom/pelmorex/gap/ads/RNAdParamsModule;",
        "collectParameters",
        listOf("Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseEmptyMap()
    methodIn(
        "Lcom/pelmorex/gap/ads/RNAdParamsModule;",
        "collectParametersForBrand",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseEmptyMap()
    // The Google Mobile Ads SDK is never initialized (its provider is disabled above) and throws
    // on a background thread if an ad is requested anyway, which crashes the app. The splash
    // screen preloads a banner before it knows whether the user is ad-free, so stop every request.
    listOf("preloadBannerAd", "preloadInterstitialAd").forEach { name ->
        methodIn(
            "Lcom/pelmorex/gap/ads/RNAdManagerModule;",
            name,
            listOf("Lcom/facebook/react/bridge/ReadableMap;"),
            "V",
        ).returnVoid()
    }
    // Coroutine bodies that call load() for banner and native (splash, sponsored) ads.
    listOf(
        "Lcom/pelmorex/gap/ads/Q\$b;",
        "Lcom/pelmorex/gap/ads/RNSponsoredAdViewManager\$b\$d;",
    ).forEach { loader ->
        methodIn(loader, "invokeSuspend", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;").prepend(
            """
                sget-object p1, LMi/E;->a:LMi/E;
                return-object p1
            """.trimIndent(),
        )
    }
    methodIn(
        "Lcom/pelmorex/gap/ads/RNPrerollAdModule;",
        "getPrerollUrl",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseEmptyString()

    // Kochava attribution.
    val kochava = "Lcom/pelmorex/gap/KochavaModule;"
    methodIn(
        kochava,
        "initialize",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        kochava,
        "getDeviceId",
        listOf("Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        kochava,
        "processDeeplink",
        listOf("Ljava/lang/String;", "D", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(kochava, "setSleep", listOf("Z"), "V").returnVoid()

    // Location breadcrumbs telemetry.
    val breadcrumbs = "Lcom/pelmorex/gap/BreadcrumbsModule;"
    methodIn(
        breadcrumbs,
        "initialize",
        listOf("Lcom/facebook/react/bridge/ReadableMap;"),
        "V",
    ).returnVoid()
    methodIn(breadcrumbs, "setEnabled", listOf("Z"), "V").returnVoid()
    methodIn(
        breadcrumbs,
        "syncLocations",
        listOf("Lcom/facebook/react/bridge/ReadableArray;"),
        "V",
    ).returnVoid()
    methodIn(breadcrumbs, "restore", listOf("Landroid/content/Context;"), "V").returnVoid()
    methodIn(
        "Lcom/pelmorex/gap/BreadcrumbsModule\$b;",
        "b",
        listOf("Landroid/content/Context;"),
        "V",
    ).returnVoid()

    // comScore React Native bridge.
    val comscore = "Lcom/comscore/ComscoreModule;"
    methodIn(comscore, "logMessage", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(
        comscore,
        "storeCache",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        comscore,
        "storeProperties",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(comscore, "getScreenSize", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(comscore, "getSystemInfo", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(comscore, "loadDeviceIds", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()

    // Microsoft Clarity React Native bridge.
    val clarity = "Lcom/microsoft/clarity/reactnative/ClarityModule;"
    methodIn(
        clarity,
        "initialize",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "consent",
        listOf("Z", "Z", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(clarity, "getCurrentSessionId", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(clarity, "getCurrentSessionUrl", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(clarity, "isPaused", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseFalse()
    methodIn(clarity, "pause", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(clarity, "resume", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(
        clarity,
        "sendCustomEvent",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "setCurrentScreenName",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "setCustomSessionId",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "setCustomTag",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "setCustomTags",
        listOf(
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableArray;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "setCustomUserId",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        clarity,
        "startNewSession",
        listOf("Lcom/facebook/react/bridge/Callback;"),
        "V",
    ).returnVoid()

    // Marfeel Compass React Native tracking bridge.
    val marfeel = "Lcom/marfeel/reactnative/MarfeelSdkModule;"
    methodIn(marfeel, "initialize", listOf("Ljava/lang/String;", "Ljava/lang/Integer;"), "V")
        .returnVoid()
    methodIn(
        marfeel,
        "initializeMultimediaItem",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
        ),
        "V",
    ).returnVoid()
    methodIn(
        marfeel,
        "registerMultimediaEvent",
        listOf("Ljava/lang/String;", "Ljava/lang/String;", "I"),
        "V",
    ).returnVoid()
    methodIn(marfeel, "addUserSegment", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(marfeel, "removeUserSegment", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(marfeel, "clearUserSegments", emptyList(), "V").returnVoid()
    methodIn(
        marfeel,
        "setUserSegments",
        listOf("Lcom/facebook/react/bridge/ReadableArray;"),
        "V",
    ).returnVoid()
    methodIn(marfeel, "setUserType", listOf("I"), "V").returnVoid()
    methodIn(marfeel, "setConsent", listOf("Z"), "V").returnVoid()
    methodIn(marfeel, "setLandingPage", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(marfeel, "setPageMetric", listOf("Ljava/lang/String;", "I"), "V").returnVoid()
    methodIn(
        marfeel,
        "setPageVar",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "V",
    ).returnVoid()
    methodIn(
        marfeel,
        "setSessionVar",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "V",
    ).returnVoid()
    methodIn(marfeel, "setSiteUserId", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(
        marfeel,
        "setUserVar",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "V",
    ).returnVoid()
    methodIn(marfeel, "stopTracking", emptyList(), "V").returnVoid()
    methodIn(
        marfeel,
        "trackConversion",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableMap;",
            "Ljava/lang/String;",
        ),
        "V",
    ).returnVoid()
    methodIn(
        marfeel,
        "trackNewPage",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "V",
    ).returnVoid()
    methodIn(
        marfeel,
        "trackScreen",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "V",
    ).returnVoid()
    methodIn(marfeel, "updateScrollPercentage", listOf("I"), "V").returnVoid()
    methodIn(marfeel, "getRFV", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseEmptyString()
    methodIn(marfeel, "getUserId", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseEmptyString()

    // React Native Firebase Analytics.
    val analytics = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;"
    methodIn(analytics, "getAppInstanceId", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(analytics, "getSessionId", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(
        analytics,
        "logEvent",
        listOf(
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/ReadableMap;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()
    methodIn(analytics, "resetAnalyticsData", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(
        analytics,
        "setAnalyticsCollectionEnabled",
        listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        analytics,
        "setConsent",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        analytics,
        "setDefaultEventParameters",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        analytics,
        "setSessionTimeoutDuration",
        listOf("D", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        analytics,
        "setUserId",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        analytics,
        "setUserProperties",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        analytics,
        "setUserProperty",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()

    // React Native Firebase Crashlytics: never start its init provider and report all
    // collection flags to JS as disabled.
    val rnfbCrashlyticsInit =
        "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;"
    methodIn(rnfbCrashlyticsInit, "onCreate", emptyList(), "Z").returnBoolean(true)
    methodIn(rnfbCrashlyticsInit, "a", emptyList(), "Z").returnBoolean(false)
    methodIn(rnfbCrashlyticsInit, "b", emptyList(), "Z").returnBoolean(false)
    methodIn(rnfbCrashlyticsInit, "c", emptyList(), "Z").returnBoolean(false)

    // React Native Firebase Crashlytics.
    val crashlytics = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;"
    methodIn(crashlytics, "checkForUnsentReports", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(crashlytics, "crash", emptyList(), "V").returnVoid()
    methodIn(
        crashlytics,
        "crashWithStackPromise",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(crashlytics, "deleteUnsentReports", emptyList(), "V").returnVoid()
    methodIn(crashlytics, "didCrashOnPreviousExecution", listOf("Lcom/facebook/react/bridge/Promise;"), "V")
        .resolvePromiseNull()
    methodIn(crashlytics, "log", listOf("Ljava/lang/String;"), "V").returnVoid()
    methodIn(
        crashlytics,
        "logPromise",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(crashlytics, "recordError", listOf("Lcom/facebook/react/bridge/ReadableMap;"), "V")
        .returnVoid()
    methodIn(
        crashlytics,
        "recordErrorPromise",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(crashlytics, "sendUnsentReports", emptyList(), "V").returnVoid()
    methodIn(
        crashlytics,
        "setAttribute",
        listOf(
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()
    methodIn(
        crashlytics,
        "setAttributes",
        listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        crashlytics,
        "setCrashlyticsCollectionEnabled",
        listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        crashlytics,
        "setUserId",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()

    // React Native Firebase In-App Messaging.
    val fiam = "Lio/invertase/firebase/fiam/ReactNativeFirebaseFiamModule;"
    methodIn(
        fiam,
        "setAutomaticDataCollectionEnabled",
        listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        fiam,
        "setMessagesDisplaySuppressed",
        listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        fiam,
        "triggerEvent",
        listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()

    // React Native Firebase Performance.
    val perf = "Lio/invertase/firebase/perf/ReactNativeFirebasePerfModule;"
    methodIn(perf, "invalidate", emptyList(), "V").returnVoid()
    methodIn(
        perf,
        "setPerformanceCollectionEnabled",
        listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        perf,
        "startHttpMetric",
        listOf(
            "I",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lcom/facebook/react/bridge/Promise;",
        ),
        "V",
    ).resolvePromiseNull()
    methodIn(
        perf,
        "startScreenTrace",
        listOf("I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        perf,
        "startTrace",
        listOf("I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        perf,
        "stopHttpMetric",
        listOf("I", "Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        perf,
        "stopScreenTrace",
        listOf("I", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()
    methodIn(
        perf,
        "stopTrace",
        listOf("I", "Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"),
        "V",
    ).resolvePromiseNull()

    // Firebase In-App Messaging (obfuscated in 8.0): disable automatic campaign fetch
    // and the display component.
    methodIn(
        "Lcom/google/firebase/inappmessaging/internal/n;",
        "b",
        emptyList(),
        "Z",
    ).returnBoolean(false)
    methodIn(
        "Lcom/google/firebase/inappmessaging/l;",
        "i",
        listOf("Lcom/google/firebase/inappmessaging/FirebaseInAppMessagingDisplay;"),
        "V",
    ).returnVoid()

    // The app's own native logger (NativeLogger) posts diagnostic logs to a backend.
    val nativeLogger = "Luf/v;"
    methodIn(
        nativeLogger,
        "b",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
        "V",
    ).returnVoid()
    methodIn(
        nativeLogger,
        "c",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
        "V",
    ).returnVoid()
    methodIn(
        nativeLogger,
        "e",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
        "V",
    ).returnVoid()
    methodIn(
        nativeLogger,
        "g",
        listOf(
            "Landroid/content/Context;",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Ljava/util/Map;",
        ),
        "V",
    ).returnVoid()
    methodIn(
        nativeLogger,
        "h",
        listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
        "V",
    ).returnVoid()

    // Firebase Performance OkHttp instrumentation.
    val perfClient = "Lcom/google/firebase/perf/network/FirebasePerfOkHttpClient;"
    methodIn(perfClient, "execute", listOf("Lokhttp3/Call;"), "Lokhttp3/Response;").prepend(
        """
            invoke-interface {p0}, Lokhttp3/Call;->execute()Lokhttp3/Response;
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
    methodIn(perfClient, "enqueue", listOf("Lokhttp3/Call;", "Lokhttp3/Callback;"), "V").prepend(
        """
            invoke-interface {p0, p1}, Lokhttp3/Call;->enqueue(Lokhttp3/Callback;)V
            return-void
        """.trimIndent(),
    )
}
