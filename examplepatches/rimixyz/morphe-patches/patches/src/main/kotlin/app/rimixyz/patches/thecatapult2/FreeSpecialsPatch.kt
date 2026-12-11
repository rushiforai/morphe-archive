package app.rimixyz.patches.thecatapult2

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THECATAPULT2
import app.rimixyz.patches.shared.verifyTarget
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Special items (the tower/weapon bonuses from the Special tab) granted
 * without payment.
 *
 * The popup buy button runs the MoveNext of
 * `TimedOfferWindowPage_BonusIapSpecial.<Awake>b__25_0`, which calls
 * `PurchaseProductAsync(productId)` and awaits the Play Billing result. With
 * no billing backend the await never completes and the popup hangs.
 *
 * Instead of the billing call, the patch walks the `BonusIAPItem` list of the
 * bonus manager (type 3748) reached through the IAP singleton chain
 * (`0x4556000+0x530` -> `[+0xB8]` -> `[0]` -> `[+0x28]`), skips items already
 * unblocked (`IsItemUnblocked`) and grants each remaining one through the
 * legitimate `ReceiveReward`. It then jumps to the existing completion path of
 * the MoveNext so no await is left pending.
 *
 * The gem spend inside `BuyBonusIAPItem` is also neutralized (balance check
 * always true, debit commit nop'ed) so the gem purchase route stays free.
 *
 * Words validated with capstone/keystone against the exact 8.3.7 libil2cpp.so.
 */
@Suppress("unused")
val freeSpecialsInTheCatapult2Patch = patch(
    name = "Free specials",
    description = "Makes the paid special items free: tapping a special grants it locally without opening the Play billing flow or spending gems.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THECATAPULT2)

    execute {
        verifyTarget(COMPATIBILITY_THECATAPULT2)

        val soFile = resourceFile("lib/arm64-v8a/libil2cpp.so")
        val bytes = soFile.readBytes()
        grantSpecialsFree(bytes)
        soFile.writeBytes(bytes)
    }
}

private data class SpecialSite(val va: Long, val expected: IntArray, val patched: IntArray)

// BuyBonusIAPItem (type 3748): gem balance check -> always true; spend commit -> nop
private val SPEND_CHECK_OLD = intArrayOf(0x940c2b3a.toInt())
private val SPEND_CHECK_NEW = intArrayOf(0x52800020.toInt())
private val SPEND_COMMIT_OLD = intArrayOf(0x940c2b7c.toInt())
private val SPEND_COMMIT_NEW = intArrayOf(0xd503201f.toInt())

private val MOVENEXT_OLD = intArrayOf(0x97faa9b9.toInt(), 0xb4000820.toInt(), 0xaa1f03e1.toInt(), 0x9465f729.toInt(), 0xf90007e0.toInt(), 0x910023e0.toInt(), 0xaa1f03e1.toInt(), 0x9460f91c.toInt(), 0x37000220.toInt(), 0xb900027f.toInt(), 0xf94007e8.toInt(), 0x91002260.toInt(), 0xf9001a68.toInt(), 0x900131a8.toInt(), 0xf9450d08.toInt(), 0xf9400103.toInt(), 0x910023e1.toInt(), 0xaa1303e2.toInt(), 0x9421e427.toInt(), 0x14000022.toInt(), 0xf9401a68.toInt(), 0x12800018.toInt(), 0xf90007e8.toInt(), 0xf9001a7f.toInt(), 0xb9000278.toInt(), 0x910023e0.toInt(), 0xaa1f03e1.toInt(), 0x9460f93b.toInt())
private val MOVENEXT_NEW = intArrayOf(0xf9400280.toInt(), 0xf9405c08.toInt(), 0xf9400108.toInt(), 0xb4000308.toInt(), 0xf9401516.toInt(), 0xb40002d6.toInt(), 0xf9402ad4.toInt(), 0xb4000294.toInt(), 0xb9401a99.toInt(), 0x52800015.toInt(), 0x6b1902bf.toInt(), 0x5400020a.toInt(), 0x8b35ce88.toInt(), 0xf9401100.toInt(), 0x94086872.toInt(), 0x2a0003f8.toInt(), 0xaa1603e0.toInt(), 0x2a1803e1.toInt(), 0x94087025.toInt(), 0x370000c0.toInt(), 0xaa1603e0.toInt(), 0x2a1503e1.toInt(), 0x52800022.toInt(), 0x2a1f03e3.toInt(), 0x94086cab.toInt(), 0x110006b5.toInt(), 0x17fffff0.toInt(), 0x52800018.toInt())

private val SPECIAL_SITES = listOf(
    SpecialSite(0x1F2CFCCL, MOVENEXT_OLD, MOVENEXT_NEW),
    SpecialSite(0x2148E38L, SPEND_CHECK_OLD, SPEND_CHECK_NEW),
    SpecialSite(0x2148E78L, SPEND_COMMIT_OLD, SPEND_COMMIT_NEW),
)

private fun grantSpecialsFree(bytes: ByteArray) {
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

    for (site in SPECIAL_SITES) {
        val segment = segments.firstOrNull { site.va in it.vaddr until it.vaddr + it.fileSize }
            ?: error("TheCatapult2: VA 0x${site.va.toString(16)} outside the loadable segments")
        val offset = (segment.offset + (site.va - segment.vaddr)).toInt()
        check((0 until site.expected.size).all { buf.getInt(offset + it * 4) == site.expected[it] }) {
            "TheCatapult2: specials block at 0x${site.va.toString(16)} diverged from build 8.3.7"
        }
        site.patched.forEachIndexed { i, word -> buf.putInt(offset + i * 4, word) }
    }
}
