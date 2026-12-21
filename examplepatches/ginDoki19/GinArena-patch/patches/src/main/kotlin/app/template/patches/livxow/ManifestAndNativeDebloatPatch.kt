package app.template.patches.livxow

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.template.patches.shared.patching.removeByAndroidName
import app.template.patches.shared.patching.setAndroidAttr
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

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
 * Internal resource patch paired with [removeAdsTelemetryAndRestrictionsPatch]:
 * 1. Removes selected ad, telemetry and push declarations while retaining Firebase registrars,
 *    Sessions and DataTransport services, app version metadata, and FirebaseInitProvider.
 * 2. Collapses `@id/playerTxt` watermarks (`GetApp_cricztv.com`) in the player layout XMLs, and
 *    the `message_card` promo marquee on Player + Events when `hidePromoMarquee` is enabled.
 *    LivXow is AndResGuard-obfuscated: the layouts live at flat, renamed entries
 *    (`res/zQ.xml` = `activity_player`, `res/ad.xml` = `layout_floating_player`,
 *    `res/i8.xml` = Events home), pinned here for the 2.5 (7) build this patch is version-locked to.
 * 3. Deletes `libnative-lib.so` across all ABIs (and `libtoolChecker.so` only when the root bypass
 *    is enabled, since `RootBeerNative.<clinit>` loads it), leaving Media3's `libffmpegJNI.so`
 *    and `libdav1dJNI.so` untouched.
 */
internal val manifestAndNativeDebloatPatch = resourcePatch {
    execute {
        val hideMarquee = hidePromoMarqueeOption.value == true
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

            // `SupportActivity` deliberately stays declared: the sponsor gate is bypassed in
            // bytecode, and removing the activity could crash any other menu or deeplink entry
            // that still starts it.
            val removableComponents = buildSet {
                if (removePush) {
                    add("com.livxow.tv.firebase.PushService")
                    add("com.google.firebase.iid.FirebaseInstanceIdReceiver")
                    add("com.google.firebase.messaging.FirebaseMessagingService")
                }
                // Firebase sessions and DataTransport components remain declared: their retained
                // registrars and runtime code can still resolve or schedule them.
                if (stripBloat) {
                    add("com.google.android.gms.measurement.AppMeasurementReceiver")
                    add("com.google.android.gms.measurement.AppMeasurementService")
                    add("com.google.android.gms.measurement.AppMeasurementJobService")
                    add("androidx.profileinstaller.ProfileInstallReceiver")
                }
            }

            // Keep Firebase registrars: static analysis found live component requests.
            // Removing their providers can cause startup or deferred DI failures.
            val removableMetaData = emptySet<String>()

            manifest.removeByAndroidName("uses-permission", removablePermissions)
            manifest.removeByAndroidName("activity", removableComponents)
            manifest.removeByAndroidName("service", removableComponents)
            manifest.removeByAndroidName("receiver", removableComponents)
            manifest.removeByAndroidName("meta-data", removableMetaData)
            if (stripBloat) {
                manifest.removeByAndroidName("uses-library", setOf("android.ext.adservices"))
            }
        }

        // 2. Neutralize player watermark TextViews in XML so even transient visibility toggles
        // render nothing. Entry paths are the obfuscated flat names of this build (see above).
        // The decoder may print the id either symbolically (`@id/playerTxt`) or as the raw
        // hex id this obfuscated build stores, so match both spellings.
        val playerTxtRefs = resRefs(
            Res.id(this, ResourceType.ID, "playerTxt"),
            "id",
            "playerTxt",
        )
        listOf(
            "res/zQ.xml",
            "res/ad.xml",
        ).forEach { layoutPath ->
            document(layoutPath).use { doc ->
                doc.findElementsByAndroidRefs(playerTxtRefs).forEach { el ->
                    el.setAndroidAttr("text", "")
                    el.setAndroidAttr("alpha", "0.0")
                    el.setAndroidAttr("visibility", "gone")
                }
            }
        }

        // 2b. Collapse the scrolling promo announcement card (`message_card` holding the
        // `message_txt` marquee) on the Player screen (`res/zQ.xml` = activity_player) and the
        // Events home (`res/i8.xml`), so even transient visibility toggles render nothing.
        if (hideMarquee) {
            val messageCardRefs = resRefs(
                Res.id(this, ResourceType.ID, "message_card"),
                "id",
                "message_card",
            )
            listOf(
                "res/zQ.xml",
                "res/i8.xml",
            ).forEach { layoutPath ->
                document(layoutPath).use { doc ->
                    doc.findElementsByAndroidRefs(messageCardRefs).forEach { el ->
                        el.setAndroidAttr("visibility", "gone")
                    }
                }
            }
        }

        // 3. Delete unneeded native `.so` binaries across all ABIs (`arm64-v8a`, `armeabi-v7a`,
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

private fun Element.androidId(): String =
    getAttributeNS(ANDROID_NS, "id").ifEmpty { getAttribute("android:id") }

private fun Document.findElementsByAndroidRefs(refs: Set<String>): List<Element> {
    val result = ArrayList<Element>()
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val el = all.item(i) as? Element ?: continue
        if (matchesRef(el.androidId(), refs)) {
            result.add(el)
        }
    }
    return result
}
