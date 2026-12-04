package me.toidicakhia.patches.locket.network

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private val trustUserCertificatesPatch = resourcePatch(
    description = "Trust user-added CA certificates"
) {
    execute {
        trustUserCertificates()
    }
}

/**
 * Locket 1.247.3 does not configure its own certificate pins; the practical
 * obstacle to TLS inspection is that user-installed CAs are not trusted.
 *
 * This patch adds that trust and additionally makes the bundled OkHttp pinner
 * and hostname verifier no-ops, so a debugging proxy with any certificate can
 * be used.
 */
@Suppress("unused")
val locketBypassSslPinningPatch = bytecodePatch(
    name = "Bypass SSL pinning",
    description = "Trusts user certificates and disables pinning and hostname checks for TLS inspection.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    dependsOn(trustUserCertificatesPatch)
    dependsOn(locketExtraMenuPatch)

    execute {
        LocketCertificatePinnerCheckFingerprint.match().method.returnEarly()
        LocketOkHostnameVerifierFingerprint.match().method.returnEarly(true)
    }
}
