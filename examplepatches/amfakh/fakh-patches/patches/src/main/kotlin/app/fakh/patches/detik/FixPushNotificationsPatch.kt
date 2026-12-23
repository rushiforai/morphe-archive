/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.detik

import app.fakh.patches.detik.shared.Constants.COMPATIBILITY_DETIK
import app.fakh.patches.shared.gms.spoofFirebaseCertificate
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.patch.bytecodePatch

/** SHA-1 of detikcom's Play App Signing certificate, the one its Firebase API key is bound to. */
private const val DETIK_SIGNATURE = "566F3EE85249CA6FA376E30E39189D0A277BC74A"

/**
 * detikcom's Firebase API key only accepts requests that name the app's original certificate, so the patched app gets
 * 403 from Firebase Installations, never receives an FCM token and never registers with detik's push server. Push
 * runs on the device's own Play services (the app has no Google sign-in, so it needs no GmsCore); only the
 * certificate header Firebase sends is replaced.
 */
@Suppress("unused")
val fixPushNotificationsPatch = bytecodePatch(
    name = "Fix push notifications",
    description = "Makes breaking news notifications arrive in the patched app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DETIK)
    category("Fix")
    availability(offOnMount)

    execute {
        spoofFirebaseCertificate(DETIK_SIGNATURE)
    }
}
