package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.patch.PatchException
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import java.security.MessageDigest
import java.util.zip.Adler32

/** The two startup callers share this static licensing entry point; neither is VM-wrapped. */
internal object SigningCompatibility {
    const val dexPath = "classes2.dex"
    const val originalSha256 = "b9128660bc06cd1dc081705174dd6a5ae64dfdca4476991807e4c715c75d544a"
    const val patchedSha256 = "d64b68a6102fa0039ee0222cff4a0bbda41133a1154bd150688a0cd142aba317"
    const val offset = 0x3db8

    fun apply(original: ByteArray): ByteArray {
        if (NativePatcher.sha256(original) != originalSha256) {
            throw PatchException("Flame startup DEX differs from the analyzed original.")
        }
        if (!original.copyOfRange(offset, offset + 4).contentEquals(hex("1a00df00"))) {
            throw PatchException("Flame licensing entry point differs from the analyzed original.")
        }
        val result = original.copyOf()
        // checkLicense(Context): return-void; nop. Preserve code-item size and all other code.
        hex("0e000000").copyInto(result, offset)
        MessageDigest.getInstance("SHA-1").digest(result.copyOfRange(32, result.size)).copyInto(result, 12)
        val checksum = Adler32().apply { update(result, 12, result.size - 12) }.value
        repeat(4) { result[8 + it] = (checksum ushr (it * 8)).toByte() }
        if (NativePatcher.sha256(result) != patchedSha256) {
            throw PatchException("Unexpected patched Flame startup DEX hash.")
        }
        return result
    }
}
