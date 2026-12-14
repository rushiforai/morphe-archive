package arpit.morphe.patches.macrofactor.signature

import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.macrofactor.shared.gmsCertHashMethod
import arpit.morphe.patches.macrofactor.shared.injectCertHashSpoof
import arpit.morphe.patches.macrofactor.shared.inputCertSha1

/**
 * Internal helper patch (not user-visible).
 *
 * Spoofs the signing-certificate hash read by GMS/Firebase by making the method resolved by
 * [gmsCertHashMethod] return the SHA-1 of the ORIGINAL signing certificate.
 *
 * This is what keeps Firebase App Check / Installations / Auth working when the
 * patched build is mounted over the genuine Play-signed install.
 */
val signatureHashSpoofPatch = bytecodePatch(
    default = false
) {
    execute {
        gmsCertHashMethod().injectCertHashSpoof(inputCertSha1())
    }
}
