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
// Spoof Firebase signing certificate.

package me.toidicakhia.patches.locket.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CERT_SPOOF = "Lme/toidicakhia/extension/locket/network/LocketCertSpoof;"
private const val ORIGINAL_CERT_SHA1 = "187A27D3D7364A044307F56E66230F973DCCD5B7"
private val SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

@Suppress("unused")
val locketSpoofFirebaseCertPatch = bytecodePatch(
    name = "Spoof Firebase signing certificate",
    description = "Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    val originalCert by stringOption(
        key = "originalCertSha1",
        default = ORIGINAL_CERT_SHA1,
        title = "Original Firebase SHA-1",
        description = "SHA-1 of Locket's original signing certificate, sent as X-Android-Cert.",
        required = true
    )

    execute {
    // 🐉 spoof-firebase-cert-782887
        val sha1 = originalCert?.trim()?.uppercase()
            ?: throw PatchException("Enter the original Firebase SHA-1.")
        if (!SHA1_HEX.matches(sha1)) {
            throw PatchException("The certificate SHA-1 must be exactly 40 hex characters.")
        }

        LocketCertDigestFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    const-string v0, "$sha1"
                    invoke-static {v0}, $CERT_SPOOF->sha1FromHex(Ljava/lang/String;)[B
                    move-result-object v0
                    return-object v0
                """.trimIndent()
            )
        }
    }
}
