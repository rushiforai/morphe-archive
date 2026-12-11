package app.rimixyz.patches.thecatapult2

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THECATAPULT2
import app.rimixyz.patches.shared.verifyTarget
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Grants paid VIP status without a purchase.
 *
 * The single gate is `Logic.IAP.Subscription.Subscriptions.get_IsSubscribed`.
 * Its 36 consumers cover 2x coins, the daily chest, the Premium wheel segment,
 * ad removal, and the 20% bonus. `IAPSubscription.IsSubscribed` and
 * `get_IsPurchased` have no direct BL callers and are only reached through
 * virtual dispatch inside the getter predicate, so forcing the getter to return
 * `true` is sufficient without fabricating a receipt.
 *
 * 8-byte native patch in arm64 `libil2cpp.so`: replaces the prologue with
 * `mov w0, #1 ; ret`. VAs and words validated against the exact 8.3.7 .so
 * (SHA-256 c83EE02BEE9C5BA3948E1C69D37DC71D303C727D627C22FFC46EC57AD6AC8DDA).
 */
@Suppress("unused")
val unlockVipInTheCatapult2Patch = patch(
    name = "Unlock VIP",
    description = "Grants paid VIP benefits for free, including double coins, the daily VIP chest, the Premium wheel segment, and ad-free play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THECATAPULT2)

    execute {
        verifyTarget(COMPATIBILITY_THECATAPULT2)

        val soFile = resourceFile("lib/arm64-v8a/libil2cpp.so")
        val bytes = soFile.readBytes()
        forceVipSubscribed(bytes)
        soFile.writeBytes(bytes)
    }
}

// VA of Subscriptions.get_IsSubscribed (IL2CPP method 23783).
private const val IS_SUBSCRIBED_VA = 0x2157380L
private const val ORIGINAL_WORD_0 = 0xA9BD5FFE.toInt() // stp x30, x23, [sp, #-0x30]!
private const val ORIGINAL_WORD_1 = 0xA90157F6.toInt() // stp x22, x21, [sp, #0x10]
private const val PATCHED_WORD_0 = 0x52800020.toInt() // mov w0, #1
private const val PATCHED_WORD_1 = 0xD65F03C0.toInt() // ret

private fun forceVipSubscribed(bytes: ByteArray) {
    val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    check(bytes.size >= 64 && buf.get(4).toInt() == 2 && buf.get(5).toInt() == 1) {
        "TheCatapult2: libil2cpp.so is not ELF64 LE"
    }

    val phOff = buf.getLong(32)
    val phEntSize = buf.getShort(54).toInt()
    val phNum = buf.getShort(56).toInt()

    data class Segment(val offset: Long, val vaddr: Long, val fileSize: Long)

    val segments = (0 until phNum).mapNotNull { i ->
        val p = (phOff + i * phEntSize).toInt()
        if (buf.getInt(p) == 1) {
            Segment(buf.getLong(p + 8), buf.getLong(p + 16), buf.getLong(p + 32))
        } else {
            null
        }
    }
    check(segments.isNotEmpty()) { "TheCatapult2: PT_LOAD not found in libil2cpp.so" }

    val segment = segments.firstOrNull { IS_SUBSCRIBED_VA in it.vaddr until it.vaddr + it.fileSize }
        ?: error("TheCatapult2: VA 0x${IS_SUBSCRIBED_VA.toString(16)} outside loadable segments")
    val offset = (segment.offset + (IS_SUBSCRIBED_VA - segment.vaddr)).toInt()

    check(buf.getInt(offset) == ORIGINAL_WORD_0 && buf.getInt(offset + 4) == ORIGINAL_WORD_1) {
        "TheCatapult2: get_IsSubscribed prologue diverged from build 8.3.7 " +
            "(0x${buf.getInt(offset).toUInt().toString(16)}, " +
            "0x${buf.getInt(offset + 4).toUInt().toString(16)})"
    }

    buf.putInt(offset, PATCHED_WORD_0)
    buf.putInt(offset + 4, PATCHED_WORD_1)
}
