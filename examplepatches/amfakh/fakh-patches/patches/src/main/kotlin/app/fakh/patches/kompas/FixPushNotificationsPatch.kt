/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.kompas

import app.fakh.patches.kompas.shared.Constants.COMPATIBILITY_KOMPAS
import app.fakh.patches.shared.gms.spoofFirebaseCertificate
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.patch.bytecodePatch

/**
 * KOMPAS.com's Firebase API key only accepts requests that name the app's original certificate, so the patched app gets
 * 403 from Firebase Installations and never receives an FCM token. GmsCore support replaces the certificate header
 * too, but it has to be left out on a phone without microG RE, where push runs on the phone's own Play services.
 */
@Suppress("unused")
val fixPushNotificationsPatch = bytecodePatch(
    name = "Fix push notifications",
    description = "Makes breaking news notifications arrive in the patched app. Without microG RE, turn GmsCore " +
        "support off.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KOMPAS)
    category("Fix")
    availability(offOnMount)

    execute {
        spoofFirebaseCertificate(KOMPAS_SIGNATURE.uppercase())
    }
}
