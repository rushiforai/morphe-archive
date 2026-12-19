package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.patch.PatchException
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import java.security.MessageDigest
import java.util.zip.Adler32

/** The two startup callers share this static licensing entry point; neither is VM-wrapped. */
internal object SigningCompatibility {
    const val dexPath = "classes2.dex"
    const val originalSha256 = "abb22221a34ace4598db5615beea61c7d461149b7c013672fdcbe6e72d8d1533"
    const val patchedSha256 = "367dc80889828f894b3ac3a05e4dab0245b12171af77a5a0c793753d8d756fbc"
    const val offset = 0x3de8

    fun apply(original: ByteArray): ByteArray {
        if (NativePatcher.sha256(original) != originalSha256) {
            throw PatchException("Flame startup DEX differs from the analyzed original.")
        }
        if (!original.copyOfRange(offset, offset + 4).contentEquals(hex("1a00e300"))) {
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
