/*
 * Copyright (c) 2026 Track it community patch contributors.
 * SPDX-License-Identifier: GPL-3.0-only
 * Unofficial personal interoperability patch; not affiliated with Track it or Morphe.
 * Target: co.trkit.trackit 1.4.5 (versionCode 212, XAPK, armeabi-v7a).
 */
package com.community.trackit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import java.security.MessageDigest

private val TRACKIT_COMPATIBILITY = Compatibility(
    name = "Track it",
    packageName = "co.trkit.trackit",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x68548D,
    targets = listOf(
        AppTarget(version = "1.4.5"),
        AppTarget(version = "1.4.6")
    )
)

private val TRACKIT_146_COMPATIBILITY = Compatibility(
    name = "Track it",
    packageName = "co.trkit.trackit",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x68548D,
    targets = listOf(AppTarget(version = "1.4.6"))
)

// PairIP wraps android.app.Application and invokes this check before
// super.attachBaseContext(). The check binds to Play's licensing service and
// calls System.exit(0) on failure, which always happens after re-signing.
private val pairipCheckLicense = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

// Talsec/freeRASP is started by the freerasp Flutter plugin when Dart sends
// the "start" method-channel call. The R8-obfuscated handler (O1/b) parses the
// config and then invokes this method before reporting success. Returning
// immediately keeps the Dart start call successful without starting the native
// integrity/root/hook/debugger checks or emitting threat events.
private val talsecStart = Fingerprint(
    definingClass = "Lh3/L5;",
    name = "b",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "LQ1/c;")
)

@Suppress("unused")
val trackitBypassPairipPatch = patch(
    name = "Bypass PairIP license check",
    description = "Skip PairIP's local installer and Play licensing check so a re-signed Track it XAPK can launch.",
    default = true
) {
    compatibleWith(TRACKIT_COMPATIBILITY)

    execute {
        pairipCheckLicense.method.addInstructions(0, "return-void")
    }
}

@Suppress("unused")
val trackitDisableTalsecPatch = patch(
    name = "Disable Talsec freeRASP checks",
    description = "Prevent Talsec/freeRASP from starting integrity, root, hook and debugger checks while still acknowledging the Dart start call.",
    default = true
) {
    compatibleWith(TRACKIT_COMPATIBILITY)

    execute {
        talsecStart.method.addInstructions(0, "return-void")
    }
}

// Track it 1.4.6 arm64 Dart snapshot (lib/arm64-v8a/libapp.so).
private const val TRACKIT_146_LIBAPP_PATH = "lib/arm64-v8a/libapp.so"
private const val TRACKIT_146_LIBAPP_SHA256 =
    "84f2ac46ec1eec256d2f24abafb052fd1243e99ef3cfe425138d6b640132ffb5"
// Bottom navigation bar closure builds two items ("Track it" and "Save More").
// Its growable item list uses a tagged Smi length; 4 (two items) -> 2 (one item).
private const val TRACKIT_146_BOTTOM_NAV_LIST_LENGTH_OFFSET = 0xca2b10
// Drawer closure fetches the server-driven Extras items from controller.f27 via
// BL stub_9f7270; replace that call with the constant empty Dart List.
private const val TRACKIT_146_DRAWER_EXTRAS_FETCH_OFFSET = 0xe2a67c
// Additional Settings rows builder (stub_7e77c8) appends three row builders:
// Enable Vibration, Shake to report and Force AliExpress. Stop after the
// second row (before creating the third closure) so Force AliExpress is absent.
private const val TRACKIT_146_ADDITIONAL_ROWS_OFFSET = 0xd77978
// Notification settings rows builder: after "worldwideNotif" row is appended,
// stop before the promo notification rows (hotDealNotif/couponNotif/promoCalendar).
private const val TRACKIT_146_NOTIFICATION_ROWS_OFFSET = 0xd78378
// Hot deal auto-open scheduler (sub_b91380): fetches a hot deal and presents it
// on launch. Replaced with an immediate null return.
private const val TRACKIT_146_HOT_DEAL_AUTO_OPEN_OFFSET = 0x1121380
// Automatic review/rating prompt scheduler (sub_bcc54c).
private const val TRACKIT_146_RATING_PROMPT_OFFSET = 0x115c54c
// Firebase Messaging topic sync (sub_b7ce4c): subscribes/unsubscribes promo topics.
private const val TRACKIT_146_TOPIC_SYNC_OFFSET = 0x110ce4c
// Promotion info loader (sub_be6780): serverpod getPromotionInfo call.
private const val TRACKIT_146_PROMOTION_INFO_FETCH_OFFSET = 0x1176780
// Welcome carousel (stub_7e0f40) pages are built as:
//   [Wec, package tracking slide, coupons promo slide, best promotions slide, or]
// Store the final item in slot 2 and reduce the list length from 5 to 3 items,
// leaving only the package tracking slide between the surrounding items.
private const val TRACKIT_146_CAROUSEL_LAST_ITEM_STORE_OFFSET = 0xd714e4
private const val TRACKIT_146_CAROUSEL_LIST_LENGTH_OFFSET = 0xd71504
// Home screen builder (0xca2850) bottom-bar column children:
// [offline-connection banner, bottom navigation bar]. Shrinking the growable
// child list from 2 items to 1 drops the navigation bar entirely.
private const val TRACKIT_146_BOTTOM_BAR_CHILDREN_LENGTH_OFFSET = 0xca2b94
// Home horizontal PageView pages: [Track it page, Save More page]. Shrinking
// the growable page list from 2 items to 1 removes the Save More swipe page.
private const val TRACKIT_146_HOME_PAGES_LENGTH_OFFSET = 0xca2c74
// Drawer unread-items predicate used by the hamburger menu badge. Returning
// false keeps the menu icon but hides its red unread dot.
private const val TRACKIT_146_DRAWER_BADGE_PREDICATE_OFFSET = 0xe44cb4
// Fallback `true` defaults in the local settings initializer (sub_be7bf4) for
// promotional notification flags and auto-open-hot-deal. Tracking notification
// defaults (algeria/worldwide) intentionally stay true.
private val TRACKIT_146_PROMO_DEFAULT_OFFSETS = intArrayOf(
    0x1177e0c, // newDealsNotif
    0x1177e70, // earnNotif
    0x1177ed4, // withdrawsNotif
    0x1177f38, // hotDealNotif
    0x1177f9c, // couponNotif
    0x1178000, // promotionCalendarNotif
    0x11783b8  // autoOpenHotDeal
)
// Disclaimer "I understand and accept | Ns" countdown button (stub_8a23ac).
// Store 0 seconds instead of the computed 20s countdown so the accept button is
// enabled immediately.
private const val TRACKIT_146_DISCLAIMER_COUNTDOWN_OFFSET = 0xe32558
// Promo route registration in stub_882e08: growable list of the two
// `/promotionInfo` and `/promotionEvents` routes. Length 2 items -> 0.
private const val TRACKIT_146_PROMO_ROUTES_LENGTH_OFFSET = 0xe1301c
// Notification openPage fallback handler (sub_b92c54) that shows the
// "Please use the last update..." message. Optional patch target.
private const val TRACKIT_146_OUTDATED_ACTION_HANDLER_OFFSET = 0x1122c54

private fun replaceTrackitBytes(
    bytes: ByteArray,
    label: String,
    offset: Int,
    expected: ByteArray,
    replacement: ByteArray
) {
    val actual = bytes.copyOfRange(offset, offset + expected.size)
    if (!actual.contentEquals(expected)) {
        throw PatchException(
            "Unexpected $label at 0x${offset.toString(16)}: " +
                actual.joinToString(" ") { "%02x".format(it) }
        )
    }
    replacement.copyInto(bytes, offset)
}

@Suppress("unused")
val trackitRemovePromotionsPatch = patch(
    name = "Remove AliExpress promotions and Save More",
    description = "Remove the AliExpress promotion share target, Save More tab and swipe page, bottom navigation bar, drawer Extras and unread dot, Force AliExpress and promo settings, promo slides/popups/sync/routes and the disclaimer countdown.",
    default = true
) {
    compatibleWith(TRACKIT_146_COMPATIBILITY)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val mainActivity = manifest.root.elements("activity")
                .firstOrNull { it.attribute("android:name") == "co.trkit.trackit.MainActivity" }
                ?: throw PatchException("MainActivity not found in AndroidManifest.xml")

            val promoShareFilters = mainActivity.children("intent-filter").filter { filter ->
                val isSend = filter.children("action")
                    .any { it.attribute("android:name") == "android.intent.action.SEND" }
                val isText = filter.children("data")
                    .any { it.attribute("android:mimeType") == "text/*" }
                isSend && isText
            }
            if (promoShareFilters.size != 1) {
                throw PatchException(
                    "Expected exactly one ACTION_SEND text/* intent-filter on MainActivity, " +
                        "found ${promoShareFilters.size}"
                )
            }
            promoShareFilters.single().remove()
        }

        val libapp = resourceFile(TRACKIT_146_LIBAPP_PATH)
        val bytes = libapp.readBytes()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
        if (digest != TRACKIT_146_LIBAPP_SHA256) {
            throw PatchException(
                "Unsupported libapp.so for Track it 1.4.6 (SHA-256 $digest); expected $TRACKIT_146_LIBAPP_SHA256"
            )
        }

        // 0xca2b10: mov x2, #4 (tagged Smi 2 = two navigation items) -> mov x2, #2 (one item)
        val navOffset = TRACKIT_146_BOTTOM_NAV_LIST_LENGTH_OFFSET
        if (bytes[navOffset] != 0x82.toByte()) {
            throw PatchException(
                "Unexpected navigation list instruction at 0x${navOffset.toString(16)}: " +
                    bytes.copyOfRange(navOffset, navOffset + 4).joinToString(" ") { "%02x".format(it) }
            )
        }
        bytes[navOffset] = 0x42

        // Replace `BL stub_9f7270` with `LDR X0, [X27, #0x1368]`, loading the
        // constant empty Dart List at global object-pool index 619.
        val drawerOffset = TRACKIT_146_DRAWER_EXTRAS_FETCH_OFFSET
        val expected = byteArrayOf(0xfd.toByte(), 0x72, 0x05, 0x94.toByte())
        val actual = bytes.copyOfRange(drawerOffset, drawerOffset + 4)
        if (!actual.contentEquals(expected)) {
            throw PatchException(
                "Unexpected drawer fetch instruction at 0x${drawerOffset.toString(16)}: " +
                    actual.joinToString(" ") { "%02x".format(it) }
            )
        }
        byteArrayOf(0x60, 0xb7.toByte(), 0x49, 0xf9.toByte()).copyInto(bytes, drawerOffset)

        // After the second row (Shake to report) has been appended, load the
        // growable list into X0 and branch to the function epilogue at
        // 0xd77a3c, skipping the third closure (Force AliExpress row).
        val forceRowOffset = TRACKIT_146_ADDITIONAL_ROWS_OFFSET
        val forceOld = bytes.copyOfRange(forceRowOffset, forceRowOffset + 8)
        val forceExpected = byteArrayOf(
            0x40, 0x3f, 0x40, 0xf9.toByte(),
            0x00, 0xac.toByte(), 0x56, 0xf9.toByte()
        )
        if (!forceOld.contentEquals(forceExpected)) {
            throw PatchException(
                "Unexpected Additional Settings rows sequence at 0x${forceRowOffset.toString(16)}: " +
                    forceOld.joinToString(" ") { "%02x".format(it) }
            )
        }
        byteArrayOf(
            0xa0.toByte(), 0x83.toByte(), 0x5f, 0xf8.toByte(), // ldur x0, [x29,#-8] (row list)
            0x30, 0x00, 0x00, 0x14                         // b .+0xc0 (0xd77a3c epilogue)
        ).copyInto(bytes, forceRowOffset)

        // Notification settings: after the tracking-only rows have been added
        // (Algeria + worldwide), load the list into X0 and branch to the function
        // epilogue at 0xd78694, skipping hot deals/new coupons/promotion calendar.
        val notifyOffset = TRACKIT_146_NOTIFICATION_ROWS_OFFSET
        val notifyOld = bytes.copyOfRange(notifyOffset, notifyOffset + 8)
        val notifyExpected = byteArrayOf(
            0xa1.toByte(), 0x83.toByte(), 0x5f, 0xf8.toByte(),
            0x34, 0x01, 0x00, 0x94.toByte()
        )
        if (!notifyOld.contentEquals(notifyExpected)) {
            throw PatchException(
                "Unexpected notification rows sequence at 0x${notifyOffset.toString(16)}: " +
                    notifyOld.joinToString(" ") { "%02x".format(it) }
            )
        }
        byteArrayOf(
            0xa0.toByte(), 0x03, 0x5f, 0xf8.toByte(), // ldur x0, [x29,#-16] (list)
            0xc6.toByte(), 0x00, 0x00, 0x14         // b .+0x318 (0xd78694 epilogue)
        ).copyInto(bytes, notifyOffset)

        // Async functions start with the standard frame prologue. Replacing it
        // with `mov x0, xzr; ret` returns null immediately; all these callers
        // either ignore the returned future or await it without using a value.
        val returnNull = byteArrayOf(
            0xe0.toByte(), 0x03, 0x1f, 0xaa.toByte(),
            0xc0.toByte(), 0x03, 0x5f, 0xd6.toByte()
        )
        val framePrologue = byteArrayOf(
            0xfd.toByte(), 0x79, 0xbf.toByte(), 0xa9.toByte(),
            0xfd.toByte(), 0x03, 0x0f, 0xaa.toByte()
        )
        replaceTrackitBytes(
            bytes, "hot deal auto-open prologue",
            TRACKIT_146_HOT_DEAL_AUTO_OPEN_OFFSET, framePrologue, returnNull
        )
        replaceTrackitBytes(
            bytes, "rating prompt prologue",
            TRACKIT_146_RATING_PROMPT_OFFSET, framePrologue, returnNull
        )
        replaceTrackitBytes(
            bytes, "notification topic sync prologue",
            TRACKIT_146_TOPIC_SYNC_OFFSET, framePrologue, returnNull
        )
        replaceTrackitBytes(
            bytes, "promotion info fetch prologue",
            TRACKIT_146_PROMOTION_INFO_FETCH_OFFSET, framePrologue, returnNull
        )

        // Carry the final list item (object pool Instance: or) into slot 2
        // instead of slot 4: stur w16, [x0, #31] -> stur w16, [x0, #23].
        replaceTrackitBytes(
            bytes, "welcome carousel final-item store",
            TRACKIT_146_CAROUSEL_LAST_ITEM_STORE_OFFSET,
            byteArrayOf(0x10, 0xf0.toByte(), 0x01, 0xb8.toByte()),
            byteArrayOf(0x10, 0x70, 0x01, 0xb8.toByte())
        )
        // Growable list length: mov x0, #0xa (5 items) -> mov x0, #0x6 (3 items).
        replaceTrackitBytes(
            bytes, "welcome carousel list length",
            TRACKIT_146_CAROUSEL_LIST_LENGTH_OFFSET,
            byteArrayOf(0x40, 0x01, 0x80.toByte(), 0xd2.toByte()),
            byteArrayOf(0xc0.toByte(), 0x00, 0x80.toByte(), 0xd2.toByte())
        )

        // Bottom bar column children: 2 items -> 1 item (keep only the
        // conditional offline banner; drop the redundant navigation bar).
        replaceTrackitBytes(
            bytes, "home bottom-bar children length",
            TRACKIT_146_BOTTOM_BAR_CHILDREN_LENGTH_OFFSET,
            byteArrayOf(0x82.toByte(), 0x00, 0x80.toByte(), 0xd2.toByte()), // mov x2, #0x4 (2 items)
            byteArrayOf(0x42, 0x00, 0x80.toByte(), 0xd2.toByte())          // mov x2, #0x2 (1 item)
        )
        // Home PageView pages: 2 items [Track it, Save More] -> 1 item [Track it].
        replaceTrackitBytes(
            bytes, "home PageView pages length",
            TRACKIT_146_HOME_PAGES_LENGTH_OFFSET,
            byteArrayOf(0x80.toByte(), 0x00, 0x80.toByte(), 0xd2.toByte()), // mov x0, #0x4 (2 items)
            byteArrayOf(0x40, 0x00, 0x80.toByte(), 0xd2.toByte())          // mov x0, #0x2 (1 item)
        )
        // Hamburger-menu unread badge predicate: return false (X22 + 0x30 is
        // Dart's canonical false value, matching the function's own return path).
        replaceTrackitBytes(
            bytes, "drawer badge predicate prologue",
            TRACKIT_146_DRAWER_BADGE_PREDICATE_OFFSET,
            framePrologue,
            byteArrayOf(
                0xc0.toByte(), 0xc2.toByte(), 0x00, 0x91.toByte(), // add x0, x22, #0x30 (false)
                0xc0.toByte(), 0x03, 0x5f, 0xd6.toByte()          // ret
            )
        )
        // Promo notification / hot-deal fallback defaults: true -> false.
        for (offset in TRACKIT_146_PROMO_DEFAULT_OFFSETS) {
            replaceTrackitBytes(
                bytes, "promo preference default at 0x${offset.toString(16)}",
                offset,
                byteArrayOf(0xc2.toByte(), 0x82.toByte(), 0x00, 0x91.toByte()), // add x2, x22, #0x20 (true)
                byteArrayOf(0xc2.toByte(), 0xc2.toByte(), 0x00, 0x91.toByte())  // add x2, x22, #0x30 (false)
            )
        }
        // Disclaimer countdown button: stur x2, [x0, #19] -> stur xzr, [x0, #19].
        replaceTrackitBytes(
            bytes, "disclaimer countdown seconds",
            TRACKIT_146_DISCLAIMER_COUNTDOWN_OFFSET,
            byteArrayOf(0x02, 0x30, 0x01, 0xf8.toByte()),
            byteArrayOf(0x1f, 0x30, 0x01, 0xf8.toByte())
        )
        // Remove the /promotionInfo and /promotionEvents route registrations:
        // mov x0, #0x4 (2 routes) -> mov x0, #0x0.
        replaceTrackitBytes(
            bytes, "promo route list length",
            TRACKIT_146_PROMO_ROUTES_LENGTH_OFFSET,
            byteArrayOf(0x80.toByte(), 0x00, 0x80.toByte(), 0xd2.toByte()),
            byteArrayOf(0x00, 0x00, 0x80.toByte(), 0xd2.toByte())
        )

        libapp.writeBytes(bytes)
    }
}

// Optional: suppress the outdated-version snackbar shown by the notification
// "openPage" fallback when a payload cannot be resolved (sub_b92c54).
@Suppress("unused")
val trackitSuppressOutdatedPromptPatch = patch(
    name = "Suppress outdated-version notification prompt",
    description = "Disable the notification openPage fallback that shows 'Please use the last update of the app to use this feature.'",
    default = false
) {
    compatibleWith(TRACKIT_146_COMPATIBILITY)

    execute {
        val libapp = resourceFile(TRACKIT_146_LIBAPP_PATH)
        val bytes = libapp.readBytes()
        replaceTrackitBytes(
            bytes, "outdated-version action handler prologue",
            TRACKIT_146_OUTDATED_ACTION_HANDLER_OFFSET,
            byteArrayOf(
                0xfd.toByte(), 0x79, 0xbf.toByte(), 0xa9.toByte(),
                0xfd.toByte(), 0x03, 0x0f, 0xaa.toByte()
            ),
            byteArrayOf(
                0xe0.toByte(), 0x03, 0x1f, 0xaa.toByte(),
                0xc0.toByte(), 0x03, 0x5f, 0xd6.toByte()
            )
        )
        libapp.writeBytes(bytes)
    }
}

// Optional: opt out of Firebase Analytics, Crashlytics and Performance
// collection using the standard manifest metadata flags.
@Suppress("unused")
val trackitDisableFirebaseTelemetryPatch = patch(
    name = "Disable Firebase telemetry collection",
    description = "Opt out of Firebase Analytics, Crashlytics and Performance data collection via AndroidManifest metadata flags.",
    default = true
) {
    compatibleWith(TRACKIT_146_COMPATIBILITY)

    execute {
        val telemetryFlags = linkedMapOf(
            "firebase_analytics_collection_enabled" to "false",
            "google_analytics_automatic_screen_reporting_enabled" to "false",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_ssaid_collection_enabled" to "false",
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_performance_collection_enabled" to "false",
            "firebase_performance_collection_deactivated" to "true"
        )
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.elements("application").firstOrNull()
                ?: throw PatchException("application element not found in AndroidManifest.xml")
            for ((name, value) in telemetryFlags) {
                val existing = application.children("meta-data")
                    .firstOrNull { it.attribute("android:name") == name }
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    application.appendChild("meta-data") {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    }
                }
            }
        }
    }
}
