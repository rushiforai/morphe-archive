/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/privacy/FbLitePrivacyAndBrowserPatches.kt
// Kotlin / Morphe Patcher / 6 Clean-Room Facebook Lite Browser, Telemetry, Oxygen & Security patches

package app.zaxor.patches.fblite.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_PRIVACY
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_SECURITY
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.ensureFbLiteComponentFactoryHook
import app.zaxor.patches.fblite.shared.ensureFbLitePrimaryTelemetryHook
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied
import org.w3c.dom.Element

private val TELEMETRY_AND_OXYGEN_COMPONENTS = setOf(
    "com.facebook.analyticslite.memory.MemoryDumpUploadService",
    "com.facebook.lite.analytics.BackgroundAnalyticsUploadJobService",
    "com.facebook.lite.analytics.BackgroundAnalyticsUploadAlarmReceiver",
    "com.facebook.analytics2.logger.service.LollipopUploadSafeService",
    "com.facebook.analytics2.logger.legacy.uploader.LollipopUploadService",
    "com.facebook.analytics2.logger.legacy.uploader.Analytics2UploadService",
    "com.facebook.analytics2.logger.legacy.uploader.AlarmBasedUploadService",
    "com.facebook.analytics2.logger.legacy.uploader.HighPriUploadRetryReceiver",
    "com.facebook.lite.experiments.GraphQLExposeWorker",
    "com.facebook.lite.service.NotificationLoggingService",
    "com.facebook.lite.notification.PushNotificationLogBroadcastReceiver",
    "com.facebook.lite.notification.LocalNotificationLogBroadcastReceiver",
    "com.facebook.lite.messagingapps.FirstPartyMessagingAppsDetectionService",
    "com.facebook.voltron.download.scheduledinstaller.OxygenScheduledInstallerJobService",
    "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppCacheService",
    "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppCacheJobService",
    "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppReceiver",
    "com.facebook.lite.appManager.AppManagerReceiver",
    "com.facebook.lite.partneranalytics.LastUsedTimestampProvider",
)

private val TRACKING_PERMISSIONS_TO_STRIP = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.GET_TASKS",
    "android.permission.BATTERY_STATS",
    "android.permission.READ_CALL_LOG",
)

private val fbLiteTelemetryManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (el.tagName == "uses-permission" && name in TRACKING_PERMISSIONS_TO_STRIP) {
                    toRemove += el
                } else if (el.tagName in setOf("service", "receiver", "provider") && name in TELEMETRY_AND_OXYGEN_COMPONENTS) {
                    el.setAttribute("android:enabled", "false")
                    el.setAttribute("android:exported", "false")
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val fbLiteExternalBrowserPatch = bytecodePatch(
    name = "Facebook Lite External Browser Redirect",
    description = "Intercepts BrowserLiteProxyActivity and FBLiteBrowserLiteActivity to open external links directly in your default browser.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFbLiteFeatureApplied(FbLiteFeatureId.EXTERNAL_BROWSER)
        ensureFbLiteComponentFactoryHook()
    }
}

@Suppress("unused")
val fbLiteLinkTrackingStripperPatch = bytecodePatch(
    name = "Facebook Lite Link Tracking Stripper",
    description = "Unwraps l.facebook.com/l.php redirects and removes fbclid, utm_*, __cft__, and __tn__ parameters from launched URLs and clipboard links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFbLiteFeatureApplied(FbLiteFeatureId.LINK_TRACKING_STRIPPER)
        ensureFbLiteComponentFactoryHook()
    }
}

@Suppress("unused")
val fbLiteTelemetryAndOxygenShieldPatch = bytecodePatch(
    name = "Facebook Lite Telemetry And Oxygen Shield",
    description = "Disables Analytics2, MemoryDump, GraphQLExposeWorker, FirstPartyMessagingAppsDetectionService, Oxygen updater services, LastUsedTimestampProvider, and strips AD_ID/GET_TASKS/READ_CALL_LOG permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch, fbLiteTelemetryManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFbLiteFeatureApplied(FbLiteFeatureId.TELEMETRY_OXYGEN_SHIELD)
        ensureFbLitePrimaryTelemetryHook()
    }
}

@Suppress("unused")
val fbLiteZeroRatedGuardPatch = bytecodePatch(
    name = "Facebook Lite Zero-Rated And Silent Guard",
    description = "Blocks background OpenZeroRatedCheckoutActivity and SilentAppActivity popups from interrupting your session.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFbLiteFeatureApplied(FbLiteFeatureId.ZERO_RATED_GUARD)
    }
}

@Suppress("unused")
val fbLiteBiometricAppLockPatch = bytecodePatch(
    name = "Facebook Lite Biometric App Lock",
    description = "Adds a live-toggleable local PIN lock screen when returning to Facebook Lite from the background.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SECURITY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFbLiteFeatureApplied(FbLiteFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val fbLiteRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Facebook Lite Recents Privacy Veil",
    description = "Applies FLAG_SECURE to mask Facebook Lite previews in Android Recent Apps and prevent background screen capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SECURITY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFbLiteFeatureApplied(FbLiteFeatureId.RECENTS_PRIVACY_VEIL)
    }
}
