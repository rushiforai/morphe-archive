/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/fblite/privacy/FbLiteWave3UtilityPatches.kt
// Kotlin / Morphe Patcher / 7 Clean-Room Facebook Lite Group A Utility, Privacy & Hardening patches

package app.zaxor.patches.fblite.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.fblite.settings.fbLiteSettingsHubPatch
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_MEDIA_UX
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_PRIVACY
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_SECURITY
import app.zaxor.patches.fblite.shared.FbLiteConstants.CATEGORY_SETUP
import app.zaxor.patches.fblite.shared.FbLiteConstants.COMPATIBILITY_FBLITE
import app.zaxor.patches.fblite.shared.FbLiteConstants.EXTENSION_FILE
import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import app.zaxor.patches.fblite.shared.markFbLiteFeatureApplied
import org.w3c.dom.Element

private fun disableManifestComponents(doc: org.w3c.dom.Document, targets: Set<String>) {
    val allNodes = doc.getElementsByTagName("*")
    for (i in 0 until allNodes.length) {
        val el = allNodes.item(i) as? Element ?: continue
        if (el.tagName in setOf("activity", "service", "receiver", "provider") && el.getAttribute("android:name") in targets) {
            el.setAttribute("android:enabled", "false")
            el.setAttribute("android:exported", "false")
        }
    }
}

private val fbLiteUpdateConsentManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            disableManifestComponents(
                doc,
                setOf(
                    "com.facebook.appupdate.DownloadCompleteReceiver",
                    "com.google.android.play.core.common.PlayCoreDialogWrapperActivity",
                    "com.google.android.play.agesignals.AgeSharingConsentWrapperActivity",
                ),
            )
        }
    }
}

private val fbLiteBadgePromoManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            disableManifestComponents(
                doc,
                setOf(
                    "com.facebook.lite.notification.BadgePresenceReceiver",
                    "com.facebook.lite.registration.EmptyAppNotifServiceReceiver",
                    "com.facebook.lite.notification.BalanceSimulationNotificationBroadcastReceiver",
                    "com.facebook.lite.campaign.CampaignReceiver",
                ),
            )
        }
    }
}

private val fbLiteScreencastManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            disableManifestComponents(
                doc,
                setOf(
                    "com.facebook.lite.bugreporter.screencast.ScreencastActivity",
                    "com.facebook.lite.bugreporter.screencast.ScreencastService",
                ),
            )
        }
    }
}

private val STRICT_SENSITIVE_PERMISSIONS = setOf(
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CONTACTS",
    "android.permission.READ_CALENDAR",
    "android.permission.WRITE_CALENDAR",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.READ_PHONE_STATE",
    "android.permission.READ_PHONE_NUMBERS",
    "android.permission.READ_BASIC_PHONE_STATE",
    "android.permission.ANSWER_PHONE_CALLS",
)

private val fbLiteStrictPermissionsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in STRICT_SENSITIVE_PERMISSIONS) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val fbLiteCallConfirmationShieldPatch = bytecodePatch(
    name = "Facebook Lite Call Confirmation Shield",
    description = "Prompts for explicit confirmation before connecting outgoing RTC voice or video calls to prevent accidental taps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SECURITY)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.CALL_CONFIRM_SHIELD) }
}

@Suppress("unused")
val fbLiteNavigationBarDeclutterPatch = bytecodePatch(
    name = "Facebook Lite Navigation Bar Declutter",
    description = "Hides unwanted Reels, Marketplace, or Video tabs from the navigation bar based on your live Aurora Hub configuration.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_APPEARANCE)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.NAVBAR_DECLUTTER) }
}

@Suppress("unused")
val fbLiteUpdateAndConsentSilencerPatch = bytecodePatch(
    name = "Facebook Lite Update And Consent Silencer",
    description = "Disables PlayCore update prompts, age-consent wrappers, and background app-update download receivers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch, fbLiteUpdateConsentManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.UPDATE_CONSENT_SILENCER) }
}

@Suppress("unused")
val fbLiteBadgeAndPromoNotifKillerPatch = bytecodePatch(
    name = "Facebook Lite Badge And Promo Notif Killer",
    description = "Disables launcher badge presence, empty-app reminders, balance simulation notifications, and campaign promo receivers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_ADS_FEED)
    dependsOn(fbLiteSettingsHubPatch, fbLiteBadgePromoManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.BADGE_PROMO_KILLER) }
}

@Suppress("unused")
val fbLiteAutoCacheEcoCleanerPatch = bytecodePatch(
    name = "Facebook Lite Auto Cache Eco Cleaner",
    description = "Automatically trims temporary cache files on background when exceeding your MB threshold and adds 1-tap cache cleanup in the Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_MEDIA_UX)
    dependsOn(fbLiteSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.AUTO_CACHE_CLEANER) }
}

@Suppress("unused")
val fbLiteScreencastReporterGuardPatch = bytecodePatch(
    name = "Facebook Lite Screencast Reporter Guard",
    description = "Disables Facebook Lite's built-in ScreencastActivity and ScreencastService screen-recording bug-reporter components.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_PRIVACY)
    dependsOn(fbLiteSettingsHubPatch, fbLiteScreencastManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.SCREENCAST_GUARD) }
}

@Suppress("unused")
val fbLiteStrictPermissionStripperPatch = bytecodePatch(
    name = "Facebook Lite Strict Permission Stripper",
    description = "Strips Contacts, Calendar, Fine/Coarse Location, Phone State, and Call-Answer permissions from AndroidManifest.xml for minimal-footprint browsing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FBLITE)
    category(CATEGORY_SETUP)
    dependsOn(fbLiteSettingsHubPatch, fbLiteStrictPermissionsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FbLiteFeatureId.STRICT_PERMISSION_STRIPPER) }
}
