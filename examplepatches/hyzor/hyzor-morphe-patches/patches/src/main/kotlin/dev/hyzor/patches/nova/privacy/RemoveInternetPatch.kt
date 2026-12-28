/*
 * Copyright 2026 springfurst
 * https://github.com/springfurst/morphe-patches
 *
 * Ported from the Nova Launcher 8.9.7 privacy patches in springfurst/morphe-patches (GPLv3)
 * and re-resolved for 9.0.9.
 */

package dev.hyzor.patches.nova.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.nova.shared.Constants.NOVA_LAUNCHER
import org.w3c.dom.Element

/**
 * Permissions that exist only for ads, install attribution, or the Play licence check.
 *
 * `INTERNET` is the OS-level half of the privacy story: with it gone the launcher cannot reach
 * anything, including the Firebase collection endpoints that its own crash reporter talks to
 * through Google Play Services. Everything else here is a tracking or billing signal that the
 * launcher no longer needs once [disableTelemetryPatch] is in place.
 */
private val PERMISSIONS_TO_REMOVE = listOf(
    "android.permission.INTERNET",
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.android.vending.CHECK_LICENSE",
)

/**
 * Services, providers and receivers that only exist for Branch Search, Audience Network,
 * Firebase Cloud Messaging or Google Play Services measurement.
 *
 * They are disabled rather than deleted so the manifest stays structurally valid and any
 * component lookup that Nova does at runtime fails in the ordinary "not enabled" way.
 */
private val COMPONENTS_TO_DISABLE = listOf(
    // Branch Search: local-content indexing and its scheduled update workers.
    "io.branch.search.internal.multiprocess.BranchSearchService",
    "io.branch.search.internal.services.stub.android.AndroidBundleUpdateService",
    "io.branch.search.internal.rawsqlite.SQLUpdaterService",
    "io.branch.search.internal.services.stub.android.AndroidScheduledQueryService",
    "io.branch.search.internal.services.stub.android.AndroidCacheUpdateService",
    "io.branch.search.internal.services.stub.android.AndroidPingService",
    "io.branch.search.internal.rawsqlite.BundleUpdateService",
    "io.branch.search.internal.services.ScheduledQueryService",
    "io.branch.search.internal.services.CacheUpdateService",
    "io.branch.search.internal.services.PingService",
    "io.branch.search.internal.multiprocess.BncContentProvider",
    "io.branch.search.internal.multiprocess.UserAgentProvider",
    "io.branch.search.internal.control.BranchAdbProvider",
    // Meta Audience Network's initialising provider.
    "com.facebook.ads.AudienceNetworkContentProvider",
    // Nova's own FCM service and the Firebase/GMS machinery behind it.
    "com.teslacoilsw.launcher.analytics.NovaFcmService",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.messaging.FirebaseMessagingService",
    "com.google.firebase.iid.FirebaseInstanceIdReceiver",
)

/** Manifest element names that can carry an `android:name` we want to switch off. */
private val COMPONENT_TAGS = listOf("service", "provider", "receiver", "activity", "activity-alias")

/**
 * `INTERNET` is the one permission this patch cannot be useful without, so its absence is a
 * hard failure. The others are optional: a future Nova release may drop, say, the legacy LVL
 * permission on its own, and that should not fail the whole patch.
 */
private const val REQUIRED_PERMISSION = "android.permission.INTERNET"

/**
 * Firebase Messaging's own switch for fetching a push token at startup.
 *
 * `FirebaseInitProvider` stays enabled, so without this flag Firebase Messaging still starts
 * its token sync task, which takes the `fiid-sync` partial wakelock and waits for a token.
 * With `INTERNET` gone that wait never ends and the wakelock is held for good, which keeps the
 * device out of deep sleep (issue #203).
 */
private const val MESSAGING_AUTO_INIT = "firebase_messaging_auto_init_enabled"

/**
 * Removes the `INTERNET` permission and the ad-tracking permissions, disables the Branch,
 * Audience Network, FCM and GMS-measurement components, and stops Firebase Messaging from
 * requesting a push token at startup.
 *
 * On by default: it is an OS-enforced offline mode. The launcher itself keeps working (home
 * screen, drawer, gestures, widgets, local backup/restore, local search), but weather, Nova Now
 * promo cards, Sesame integrations and update checks cannot reach their servers. Users who need
 * those online features can deselect this patch. Nova AI also needs *Remove AI and promotions* off.
 */
@Suppress("unused")
val removeInternetPatch = patch(
    name = "Remove internet & tracking permissions",
    description = "Removes the INTERNET permission for an OS-enforced offline mode, together " +
        "with the ad-tracking and licence-check permissions, and disables the Branch Search, " +
        "Audience Network, FCM and Google Play Services measurement components.",
    default = true,
) {
    compatibleWith(NOVA_LAUNCHER)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement

            val removed = mutableListOf<String>()
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val elements = manifest.getElementsByTagName(tag)
                val matches = (0 until elements.length).mapNotNull { index ->
                    val element = elements.item(index) as? Element ?: return@mapNotNull null
                    val name = element.getAttribute("android:name")
                    element.takeIf { name in PERMISSIONS_TO_REMOVE }
                }
                matches.forEach {
                    removed += it.getAttribute("android:name")
                    it.parentNode.removeChild(it)
                }
            }

            if (REQUIRED_PERMISSION !in removed) {
                throw PatchException(
                    "Nova Launcher: $REQUIRED_PERMISSION not found in AndroidManifest.xml, so " +
                        "the internet-removal patch cannot work. Re-resolve this patch against " +
                        "the current Nova Launcher version.",
                )
            }

            var disabled = 0
            for (tag in COMPONENT_TAGS) {
                val elements = manifest.getElementsByTagName(tag)
                for (index in 0 until elements.length) {
                    val element = elements.item(index) as? Element ?: continue
                    if (element.getAttribute("android:name") in COMPONENTS_TO_DISABLE) {
                        element.setAttribute("android:enabled", "false")
                        disabled++
                    }
                }
            }

            if (disabled == 0) {
                throw PatchException(
                    "Nova Launcher: none of the expected Branch, Audience Network, FCM or GMS " +
                        "measurement components were declared in AndroidManifest.xml. " +
                        "Re-resolve this patch against the current Nova Launcher version.",
                )
            }

            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException(
                    "Nova Launcher: no <application> element in AndroidManifest.xml, so Firebase " +
                        "Messaging's startup token request cannot be turned off.",
                )
            val metaData = application.getElementsByTagName("meta-data")
            val autoInit = (0 until metaData.length)
                .mapNotNull { metaData.item(it) as? Element }
                .firstOrNull { it.getAttribute("android:name") == MESSAGING_AUTO_INIT }
                ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", MESSAGING_AUTO_INIT)
                    application.appendChild(it)
                }
            autoInit.setAttribute("android:value", "false")
        }
    }
}
