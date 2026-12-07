/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 *
 * Adaptation for VPNify 2.3.0: the arm64 signature-check site is only patched when it
 * is present. In the 2.3.0 build the compiler emits a different instruction after
 * `cmp w8, #1`, so instead of failing the whole patch we skip it — the Java side
 * (stock SHA-1 digest prefix) is what gates the subscription state.
 */
package app.fyfix.patches.vpnify.fix.signature

import app.fyfix.internal.misc.hex.hexPatch
import app.fyfix.internal.misc.signature.stockSigningCertificate
import app.fyfix.patches.vpnify.shared.Constants.COMPATIBILITY_VPNIFY
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val ARM64 = "lib/arm64-v8a/libnative-lib.so"
private const val ARM32 = "lib/armeabi-v7a/libnative-lib.so"
private const val X86_64 = "lib/x86_64/libnative-lib.so"
private const val X86 = "lib/x86/libnative-lib.so"

private const val DIGEST_PREFIX_LENGTH = 10

private const val CMP_W8_1 = 0x7100051f
private const val CSET_NE = 0x1a9f07e0
private const val MOVZ_ZERO = 0x52800000
private const val REGISTER_MASK = 0x1f.inv()

private val disableNativeSignatureCheckPatch = hexPatch(ignoreMissingTargetFiles = true, block = {
    "70 1e 18 bf 01 20" asPatternTo "00 20 00 bf 00 bf" inFile ARM32
    "80 bd 98 dd ff ff 01 0f 95 c0" asPatternTo "31 c0 90 90 90 90 90 90 90 90" inFile X86_64
    "80 bd 5c de ff ff 01 0f 95 c0" asPatternTo "31 c0 90 90 90 90 90 90 90 90" inFile X86
})

private val disableArm64SignatureCheckPatch = patch {
    execute {
        val library = resourceFile(ARM64, true)
        if (!library.exists()) return@execute

        val bytes = library.readBytes()
        val words = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val sites = (0..bytes.size - 8 step 4).filter { offset ->
            words.getInt(offset) == CMP_W8_1 && words.getInt(offset + 4) and REGISTER_MASK == CSET_NE
        }

        // Not present in every build — nothing to disable then.
        val site = sites.singleOrNull() ?: return@execute

        val register = words.getInt(site + 4) and REGISTER_MASK.inv()
        words.putInt(site + 4, MOVZ_ZERO or register)
        library.writeBytes(bytes)
    }
}

val spoofSignaturePatch = patch {
    compatibleWith(COMPATIBILITY_VPNIFY)
    dependsOn(disableNativeSignatureCheckPatch, disableArm64SignatureCheckPatch)

    execute {
        val stockDigestPrefix = MessageDigest.getInstance("SHA-1")
            .digest(packageMetadata.stockSigningCertificate().encoded)
            .joinToString("") { "%02x".format(it) }
            .take(DIGEST_PREFIX_LENGTH)

        CertificateDigestFingerprint.method.returnEarly(stockDigestPrefix)
    }
}
