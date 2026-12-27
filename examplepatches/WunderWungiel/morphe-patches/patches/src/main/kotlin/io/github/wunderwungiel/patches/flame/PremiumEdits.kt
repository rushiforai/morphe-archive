package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.patch.PatchException
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import java.security.MessageDigest

internal object PremiumEdits {
    internal data class Edit(val offset: Int, val before: ByteArray, val after: ByteArray)

    // Hermes v99: LoadConstTrue = 0x95, Ret = 0x76, Unreachable = 0x00.
    // The first selector body is intentionally shared by 13 function headers.
    val edits = listOf(
        Edit(0x4db342, hex("45000000f9b0"), hex("950095009500")),
        Edit(0x4e73ad, hex("45010100f9b0"), hex("950195019501")),
        // Inverse strict selector and lifetime-offer gating used by non-premium upsell.
        Edit(0x4f2c23, hex("45010100f9b0"), hex("950195019501")),
        Edit(0x4dcf18, hex("45020300f9b0"), hex("950295029502")),
        // Lifetime-offer selectors reading the store directly.
        Edit(0x3e4e7a, hex("45050400f9b0"), hex("950595059505")),
        Edit(0x3e4f5e, hex("45070602f9b0"), hex("950795079507")),
        Edit(0x3e4f6d, hex("45080602f9b0"), hex("950895089508")),
        // Only force the status value; retain React hooks and async refresh completion.
        Edit(0x3d61ef, hex("9309"), hex("9509")),
        Edit(0x3d61f4, hex("10090a"), hex("100909")),
        Edit(0x3e4dd5, hex(
            "89030145040300288b440404013097001c010400b12c0145030302e083450303030257450403040a729402160204029303b1090245030405935e1302031301027601",
        ), hex("95007600") + ByteArray(62)),
    )

    fun apply(original: ByteArray): ByteArray {
        if (NativePatcher.sha256(original) != FlameBuild.originalSha256) {
            throw PatchException("Flame JavaScript differs from the analyzed original.")
        }
        val footer = original.size - 20
        val digest = MessageDigest.getInstance("SHA-1")
        if (!digest.digest(original.copyOfRange(0, footer)).contentEquals(original.copyOfRange(footer, original.size))) {
            throw PatchException("Invalid Hermes bytecode checksum.")
        }
        val result = original.copyOf()
        edits.forEach { edit ->
            if (edit.before.size != edit.after.size ||
                !original.copyOfRange(edit.offset, edit.offset + edit.before.size).contentEquals(edit.before)) {
                throw PatchException("Flame premium instruction signature mismatch at ${edit.offset}.")
            }
            edit.after.copyInto(result, edit.offset)
        }
        digest.digest(result.copyOfRange(0, footer)).copyInto(result, footer)
        if (NativePatcher.sha256(result) != FlameBuild.patchedSha256) {
            throw PatchException("Unexpected patched Flame bytecode hash.")
        }
        return result
    }
}
