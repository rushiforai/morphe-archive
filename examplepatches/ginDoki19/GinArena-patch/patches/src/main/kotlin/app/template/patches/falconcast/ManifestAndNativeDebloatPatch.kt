package app.template.patches.falconcast

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.patching.removeByAndroidName

internal val hideFalconCastPromoOption = booleanOption(
    key = "hidePromoMarquee",
    default = true,
    title = "Hide promo announcement bar",
    description = "Clears the configured announcement and hides the Player and event-feed message cards.",
)

internal val removeFalconCastPushOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables FalconCast push delivery and removes its notification prompt and app push entry point.",
)

internal val bypassFalconCastUpdateOption = booleanOption(
    key = "bypassUpdateGate",
    default = true,
    title = "Bypass update & force-update screen",
    description = "Skips the server-version update screen on startup; app content and network requests are retained.",
)

internal val bypassFalconCastEnvironmentOption = booleanOption(
    key = "bypassEnvironmentChecks",
    default = false,
    title = "Bypass root & sniffer checks",
    description = "Skips the optional RootBeer request gate. The native decoder bridge also replaces its signer/tamper gate for patched-build compatibility.",
)

internal val stripFalconCastBloatOption = booleanOption(
    key = "stripNativeAndTelemetryBloat",
    default = false,
    title = "Strip native & telemetry bloat",
    description = "Removes FalconCast's now-unused native decoder library and selected analytics/ad declarations; Firebase Remote Config remains.",
)

/** Companion resource patch for the single visible FalconCast clean-experience patch. */
internal val falconCastManifestAndDebloatPatch = resourcePatch {
    execute {
        val removePush = removeFalconCastPushOption.value == true
        val stripBloat = stripFalconCastBloatOption.value == true
        val bypassEnvironment = bypassFalconCastEnvironmentOption.value == true

        document("AndroidManifest.xml").use { manifest ->
            val removePermissions = buildSet {
                if (removePush) {
                    add("android.permission.POST_NOTIFICATIONS")
                    add("com.google.android.c2dm.permission.RECEIVE")
                }
                if (stripBloat) {
                    add("com.google.android.gms.permission.AD_ID")
                    add("android.permission.ACCESS_ADSERVICES_AD_ID")
                    add("android.permission.ACCESS_ADSERVICES_ATTRIBUTION")
                    add("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE")
                }
            }
            manifest.removeByAndroidName("uses-permission", removePermissions)

            val removeServices = buildSet {
                if (removePush) add("com.falconnew.live.firebase.PushService")
                if (stripBloat) {
                    add("com.google.android.gms.measurement.AppMeasurementService")
                    add("com.google.android.gms.measurement.AppMeasurementJobService")
                    add("com.google.firebase.sessions.SessionLifecycleService")
                }
            }
            val removeReceivers = buildSet {
                if (removePush) add("com.google.firebase.iid.FirebaseInstanceIdReceiver")
                if (stripBloat) add("com.google.android.gms.measurement.AppMeasurementReceiver")
            }
            val removeProviders = if (stripBloat) setOf("com.admaven.ads.AdMavenInitProvider") else emptySet()

            manifest.removeByAndroidName("service", removeServices)
            manifest.removeByAndroidName("receiver", removeReceivers)
            manifest.removeByAndroidName("provider", removeProviders)
        }

        if (stripBloat) {
            val removableNativeLibs = buildList {
                add("/libnative-lib.so") // Dash decoder + self-check have Java replacements in the bytecode patch.
                if (bypassEnvironment) add("/libtoolChecker.so")
            }
            for (entry in listApkEntries("lib/")) {
                if (removableNativeLibs.any(entry::endsWith)) delete(entry)
            }
        }
    }
}
