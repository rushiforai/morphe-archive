package io.github.slyakotdev.patches.cbcgem.misc

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_NULL
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.isConstructor
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.methodOf
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.strings
import io.github.slyakotdev.patches.cbcgem.shared.typeFrom

private const val TRACKING_CONFIGURATION =
    "Ltv/tou/android/interactors/environment/models/ApplicationTrackingConfiguration;"

private val DISABLED_COMPONENTS = mapOf(
    "provider" to setOf(
        "com.facebook.internal.FacebookInitProvider",
        "com.google.android.gms.ads.MobileAdsInitProvider",
    ),
    "service" to setOf(
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.android.gms.measurement.AppMeasurementJobService",
        "com.google.firebase.sessions.SessionLifecycleService",
    ),
    "receiver" to setOf(
        "com.google.android.gms.measurement.AppMeasurementReceiver",
    ),
)

private val OPT_OUT_METADATA = linkedMapOf(
    "com.facebook.sdk.AutoInitEnabled" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
)

private val ADVERTISING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/**
 * Only third-party trackers are cut. CBC's own services are left alone on purpose:
 * `profiling/v1/gem/PlaybackStatus` (watch history and resume position),
 * `profiling/v1/gem/Bookmarks` (favourites) and the UIE identity service (sign-in).
 * Remote Config, the privacy-consent SDK and Airship push notifications also keep working.
 */
@Suppress("unused")
val blockTrackersPatch = patch(
    name = "Block third-party trackers",
    description = "Stops CBC Gem from reporting to Facebook, Kochava, Comscore, Adobe Analytics, " +
        "Conductrics, Firebase Analytics and Crashlytics, keeps Google's ad library from starting, and " +
        "removes access to the advertising ID. Sign-in, watch history, resume position, favourites and " +
        "notifications use CBC's own services and Airship, which are not blocked.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        val unit = typeFrom("Unit.kt")

        // Kochava: without a registered driver the app's own wrapper returns "no deep link", and
        // links that open the app are then handled from the original intent.
        methodFrom("App.kt", "the Kochava start-up") {
            returnType == "V" && strings.any { it.startsWith("kocbc-gem-android") }
        }.prepend("return-void")

        // Comscore: hand the media-tracker list the app's own no-op tracker.
        val noTracker = typeFrom("MediaTrackerNoOpImpl.kt")
        methodFrom("AnalyticMediaTrackingModule.kt", "the Comscore tracker provider") {
            strings.toList() == listOf("appContext", "config", "loggerService")
        }.prepend(
            """
                new-instance t0, $noTracker
                invoke-direct { t0 }, $noTracker-><init>()V
                return-object t0
            """,
        )

        // Adobe Analytics (page views and video "heartbeats"): the app sends everything to these
        // three addresses. Nothing listens at this one, which the app treats like being offline.
        for (getter in listOf(
            "getTrackingDataCollectionBaseURL",
            "getTrackingMediaCollectionBaseUrl",
            "getAdobeDataInsertionBaseUrl",
        )) {
            methodOf(TRACKING_CONFIGURATION, "the Adobe address $getter") { name == getter }.prepend(
                """
                    const-string t0, "https://127.0.0.1:1/"
                    return-object t0
                """,
            )
        }

        // Google Mobile Ads: the splash screen starts the SDK itself, whatever the manifest says.
        methodFrom("InitializeMobileAdsInteractor.kt", "the Google Mobile Ads start-up") {
            returnType == "V" && !isConstructor
        }.prepend("return-void")

        // Facebook: also disabled in the manifest below; these two would use or re-enable it.
        methodOf("Ltv/tou/android/analytics/tagmanager/FacebookSendEvent;", "the Facebook event tag") {
            name == "execute"
        }.prepend("return-void")
        methodFrom("RefreshFacebookLoggingInteractor.kt", "the Facebook logging switch") {
            returnType == "V" && !isConstructor
        }.prepend("return-void")

        // Conductrics A/B tests: always "no experiment", which gives the default layout.
        val returnUnit = """
            sget-object t0, $unit->${classDefBy(unit).staticFields.single { it.type == unit }.name}:$unit
            return-object t0
        """
        for ((useCase, result) in mapOf(
            "GetExperimentVariant" to RETURN_NULL,
            "RefreshExperimentStatuses" to returnUnit,
            "RetryPendingConversions" to returnUnit,
            "TrackConversionEvent" to """
                sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object t0
            """,
        )) {
            val type = typeFrom("AbTesting${useCase}UseCase.kt")
            methodOf(type, "the A/B test step $useCase") {
                returnType == "Ljava/lang/Object;" && args.isNotEmpty()
            }.prepend(result)
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in ADVERTISING_PERMISSIONS }
                .toList()
                .forEach { it.remove() }

            DISABLED_COMPONENTS.forEach { (tag, names) ->
                val found = manifest.elements(tag).filter { it.attribute("android:name") in names }.toList()
                check(found.size == names.size) { "Expected ${names.size} tracker <$tag> entries, found ${found.size}" }
                found.forEach { it.setAttribute("android:enabled", "false") }
            }

            val application = manifest.elements("application").first()
            val existing = application.elements("meta-data").toList().associateBy { it.attribute("android:name") }
            OPT_OUT_METADATA.forEach { (name, value) ->
                existing[name]?.setAttribute("android:value", value)
                    ?: application.appendChild("meta-data") {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    }
            }
        }
    }
}
