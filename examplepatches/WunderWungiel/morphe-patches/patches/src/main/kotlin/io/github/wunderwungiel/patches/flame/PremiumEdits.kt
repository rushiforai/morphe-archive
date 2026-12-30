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
        Edit(0x4db29e, hex("45000000fcb0"), hex("950095009500")),
        Edit(0x4e7309, hex("45010100fcb0"), hex("950195019501")),
        // Inverse strict selector and lifetime-offer gating used by non-premium upsell.
        Edit(0x4f2b7f, hex("45010100fcb0"), hex("950195019501")),
        Edit(0x4dce74, hex("45020300fcb0"), hex("950295029502")),
        // Lifetime-offer selectors reading the store directly.
        Edit(0x3e4dce, hex("45050400fcb0"), hex("950595059505")),
        Edit(0x3e4eb2, hex("45070602fcb0"), hex("950795079507")),
        Edit(0x3e4ec1, hex("45080602fcb0"), hex("950895089508")),
        // Only force the status value; retain React hooks and async refresh completion.
        Edit(0x3d615f, hex("9309"), hex("9509")),
        Edit(0x3d6164, hex("10090a"), hex("100909")),
        Edit(0x3e4d29, hex(
            "890301450403002a8b440404013097001c010400b12c0145030302ea8345030303ff5645040304f2719402160204029303b10902450304057e5e1302031301027601",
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
