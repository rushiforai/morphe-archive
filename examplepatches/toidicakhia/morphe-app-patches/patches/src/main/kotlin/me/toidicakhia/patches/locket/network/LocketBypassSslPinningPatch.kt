/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Bypass SSL pinning.

package me.toidicakhia.patches.locket.network

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketCertificatePinnerCheckFingerprint
import me.toidicakhia.patches.locket.LocketOkHostnameVerifierFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private val trustUserCertificatesPatch = resourcePatch(
    description = "Trust user-added CA certificates"
) {
    execute {
        trustUserCertificates()
    }
}

@Suppress("unused")
val locketBypassSslPinningPatch = bytecodePatch(
    name = "Bypass SSL pinning",
    description = "Trusts user certificates and disables pinning and hostname checks for TLS inspection.",
    default = false
) {
// 🐉 bypass-ssl-pinning-5da34a
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    dependsOn(trustUserCertificatesPatch)

    execute {
        LocketCertificatePinnerCheckFingerprint.matchSingle().method.returnEarly()
        LocketOkHostnameVerifierFingerprint.matchSingle().method.returnEarly(true)
    }
}
