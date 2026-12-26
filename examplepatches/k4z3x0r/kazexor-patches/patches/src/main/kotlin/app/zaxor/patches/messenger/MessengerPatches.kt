// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

internal val messenger = Compatibility(
    name = "Messenger",
    packageName = "com.facebook.orca",
    appIconColor = 0x0084FF,
    targets = listOf(AppTarget(version = "591.1.0.72.94", minSdk = 28)),
)

internal fun edit(root: Element, operation: (Element) -> Unit) {
    try {
        operation(root)
    } catch (error: IllegalArgumentException) {
        throw PatchException("Messenger 348119500: ${error.message}")
    }
}

val messengerContactsPatch = resourcePatch(
    name = "Messenger Read-only Address Book",
    description = "Remove permission to write device contacts. Contact reads remain optional. Contact sync may be limited.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            edit(doc.documentElement) { MessengerManifest.remove(it, "android.permission.WRITE_CONTACTS", "android.permission.READ_CONTACTS") }
        }
    }
}

val messengerLocationPatch = resourcePatch(
    name = "Messenger Approximate Location Only",
    description = "Remove precise location permission and retain approximate access. Live location sharing may stop working.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            edit(doc.documentElement) { MessengerManifest.remove(it, "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION") }
        }
    }
}

val messengerAdIdPatch = resourcePatch(
    name = "Messenger Advertising ID Opt-out",
    description = "Remove the Google Play services advertising ID permission for Android 13 and later. Ads may still appear.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            edit(doc.documentElement) { MessengerManifest.remove(it, "com.google.android.gms.permission.AD_ID", null) }
        }
    }
}

val messengerSeparateInstallPatch = resourcePatch(
    name = "Messenger Separate Install",
    description = "Experimental separate package for a merged APK. Cross-app sign-in, sharing and notifications may be unavailable.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Packaging")
    execute {
        document("AndroidManifest.xml").use { doc -> edit(doc.documentElement, MessengerManifest::isolate) }
    }
}

private fun manifestPatch(
    name: String,
    description: String,
    category: String,
    operation: (Element) -> Unit,
) = resourcePatch(name = name, description = description, default = false) {
    compatibleWith(messenger)
    category(category)
    execute {
        document("AndroidManifest.xml").use { doc -> edit(doc.documentElement, operation) }
    }
}

val messengerQuicksnapPatch = manifestPatch(
    "Messenger Remove QuickSnap Entry Points",
    "Disable the QuickSnap widget reinstall receiver and any QuickSnap widget component still enabled. The in-app camera is unchanged.",
    "Messenger · Cleanup",
) { MessengerManifest.disableByName(it, ".quicksnap.appwidget.") }

val messengerAudienceNetworkPatch = manifestPatch(
    "Messenger Disable Audience Network",
    "Disable the Audience Network ad activity so it can no longer open. Other ad code is not touched.",
    "Messenger · Privacy",
) { MessengerManifest.disableByName(it, "com.facebook.ads.AudienceNetworkActivity") }

val messengerInstallReferrerPatch = manifestPatch(
    "Messenger Stop Install Referrer",
    "Remove the Play install referrer permission and disable the referrer receiver, which ends install attribution. Check for startup errors after patching.",
    "Messenger · Privacy",
) {
    MessengerManifest.removeAll(it, "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE")
    MessengerManifest.disableByAction(it, "com.android.vending.INSTALL_REFERRER")
}

val messengerNearbyScanPatch = manifestPatch(
    "Messenger Stop Nearby Scans",
    "Remove the local network and legacy Bluetooth permissions. Bluetooth connect for headsets stays. LAN discovery may stop.",
    "Messenger · Privacy",
) {
    MessengerManifest.removeAll(
        it,
        "android.permission.ACCESS_LOCAL_NETWORK",
        "android.permission.BLUETOOTH",
    )
}

val messengerSpoofVersionPatch = resourcePatch(
    name = "Messenger Spoof Version",
    description = "Change the version name and code shown to the system and to the server. A higher code blocks later stock updates.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Packaging")
    val versionName by stringOption(
        key = "versionName",
        default = "591.1.0.72.94",
        title = "Version name",
        description = "Letters, digits, dot, dash and underscore, up to 40 characters.",
        required = true,
    ) { it?.matches(Regex("[0-9A-Za-z._-]{1,40}")) == true }
    val versionCode by stringOption(
        key = "versionCode",
        default = "348119500",
        title = "Version code",
        description = "Integer from 1 to 2147483647.",
        required = true,
    ) { it?.matches(Regex("[1-9][0-9]{0,9}")) == true && it.toLong() <= Int.MAX_VALUE }
    execute {
        document("AndroidManifest.xml").use { doc ->
            edit(doc.documentElement) { MessengerManifest.spoofVersion(it, versionName, versionCode) }
        }
    }
}

val messengerTelemetryServicesPatch = manifestPatch(
    "Messenger Block Telemetry Services",
    "Disable the analytics upload alarm and job service, the memory-dump uploader, the notification log service and the crash-loop bug report service. Other analytics paths inside the app are not touched, and queued logs stay on the device.",
    "Messenger · Privacy",
) {
    listOf(
        "com.facebook.analytics2.fabric.onefabric.OneFabricUploadAlarmReceiver",
        "com.facebook.analytics2.fabric.onefabric.FFAlarmUploadJobService",
        "com.facebook.common.errorreporting.memory.service.jobschedulercompat.fbsvc.DumperUploadService",
        "com.facebook.messaging.notify.logging.MessagesSystemTrayLogService",
        "com.facebook.messenger.app.MessengerInstacrashLoopBugReportService",
    ).forEach { name -> MessengerManifest.disableByName(it, name) }
}

val messengerSharedPermissionsPatch = manifestPatch(
    "Messenger Remove Conflicting Permission Declarations",
    "Stop declaring the two permissions shared with other Meta apps, so a re-signed build can install beside them. Sharing data with those apps stops working.",
    "Messenger · Packaging",
    MessengerManifest::dropSharedDeclarations,
)

val messengerDeviceIdSharingPatch = manifestPatch(
    "Messenger Stop Device ID Sharing",
    "Disable the provider and receiver that exchange a family device ID with other Meta apps. Signing in from those apps may need a password again.",
    "Messenger · Privacy",
) { MessengerManifest.disableByName(it, "com.facebook.fdidlite.") }
