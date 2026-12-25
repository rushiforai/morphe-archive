package app.template.patches.ak47

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.patching.removeByAndroidName

internal val hidePromoMarqueeOption = booleanOption(
    key = "hidePromoMarquee",
    default = true,
    title = "Hide promo announcement bar",
    description = "Hides the scrolling promo announcement card on the Events and Player screens.",
)

internal val removePushNotificationsOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables the app push service and notification delivery, skips Android 13+ notification " +
        "permission prompts, and removes notification permissions and receivers.",
)

internal val bypassUpdateGateOption = booleanOption(
    key = "bypassUpdateGate",
    default = true,
    title = "Bypass update & force-update screen",
    description = "Skips forced and optional update lockouts on Splash startup and Player exit.",
)

internal val bypassEnvironmentChecksOption = booleanOption(
    key = "bypassEnvironmentChecks",
    default = false,
    title = "Bypass root & sniffer checks",
    description = "Bypasses root and sniffer-app lockouts. Only turn this on if the app refuses to run on your device.",
)

internal val stripNativeAndTelemetryBloatOption = booleanOption(
    key = "stripNativeAndTelemetryBloat",
    default = false,
    title = "Strip native & telemetry bloat",
    description = "Removes selected native libraries and telemetry components. Firebase providers remain for compatibility.",
)

/**
 * Internal resource patch paired with [removeAdsAndRestrictionsPatch]:
 * 1. Removes selected ad, telemetry and push declarations while retaining Firebase registrars,
 *    app version metadata, and FirebaseInitProvider.
 * 2. Deletes `libnative-lib.so` across all ABIs (unused by app code — only ExoPlayer's own
 *    `native-lib` string exists in the dex) and `libtoolChecker.so` only when the root bypass is
 *    enabled, since `RootBeerNative.<clinit>` loads it. Media3's `libffmpegJNI.so` /
 *    `libdav1dJNI.so` and `libdatastore_shared_counter.so` are kept.
 *
 * Note: unlike the CricZ/LivXow ports there is no XML layout pass here — `message_card` /
 * `playerTxt` are code-declared ids (no layout XML references them under AndResGuard's flat
 * `res/` paths), so the promo card is collapsed from bytecode in [cleanExperiencePatch] instead.
 */
internal val manifestAndNativeDebloatPatch = resourcePatch {
    execute {
        val removePush = removePushNotificationsOption.value == true
        val bypassEnv = bypassEnvironmentChecksOption.value == true
        val bypassUpdate = bypassUpdateGateOption.value == true
        val stripBloat = stripNativeAndTelemetryBloatOption.value == true

        // 1. Clean AndroidManifest.xml while strictly preserving RemoteConfig + Installations + SDK/version metadata.
        document("AndroidManifest.xml").use { manifest ->
            val removablePermissions = buildSet {
                add("com.google.android.gms.permission.AD_ID")
                add("android.permission.ACCESS_ADSERVICES_ATTRIBUTION")
                add("android.permission.ACCESS_ADSERVICES_AD_ID")
                add("com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE")
                if (removePush) {
                    add("android.permission.POST_NOTIFICATIONS")
                    add("com.google.android.c2dm.permission.RECEIVE")
                }
                if (bypassUpdate) {
                    add("android.permission.REQUEST_INSTALL_PACKAGES")
                }
            }

            // `SupportActivity` deliberately stays declared: the sponsor gate is zeroed in
            // bytecode, and removing the activity could crash any other menu or deeplink entry
            // that still starts it.
            val removableComponents = buildSet {
                if (removePush) {
                    add("app.aksports.live.firebase.PushService")
                    add("com.google.firebase.iid.FirebaseInstanceIdReceiver")
                    add("com.google.firebase.messaging.FirebaseMessagingService")
                }
                // Firebase sessions and DataTransport components remain declared: their retained
                // registrars and runtime code can still resolve or schedule them.
                if (stripBloat) {
                    add("com.google.android.gms.measurement.AppMeasurementReceiver")
                    add("com.google.android.gms.measurement.AppMeasurementService")
                    add("com.google.android.gms.measurement.AppMeasurementJobService")
                }
            }

            manifest.removeByAndroidName("uses-permission", removablePermissions)
            manifest.removeByAndroidName("activity", emptySet())
            manifest.removeByAndroidName("service", removableComponents)
            manifest.removeByAndroidName("receiver", removableComponents)
            manifest.removeByAndroidName("meta-data", emptySet())
            if (stripBloat) {
                manifest.removeByAndroidName("uses-library", setOf("android.ext.adservices"))
            }
        }

        // 2. Delete unneeded native `.so` binaries across all ABIs (`arm64-v8a`, `armeabi-v7a`,
        // `x86`, `x86_64`), keeping only Media3's `libffmpegJNI.so` and `libdav1dJNI.so`.
        if (stripBloat) {
            val removableNativeLibs = buildList {
                add("/libnative-lib.so")
                if (bypassEnv) add("/libtoolChecker.so")
            }
            for (entry in listApkEntries("lib/")) {
                if (removableNativeLibs.any(entry::endsWith)) {
                    delete(entry)
                }
            }
        }
    }
}
