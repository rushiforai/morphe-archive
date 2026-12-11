package app.rimixyz.patches.thecatapult2

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THECATAPULT2
import app.rimixyz.patches.shared.verifyTarget
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Jewel packs (paid premium currency) credited without a purchase.
 *
 * The real purchase callback (`DonatePanelJewelControl.PurchaseCallback`)
 * credits `GameCurrencyManager.AddCurrency` with type `2` (jewels) and the
 * amount `[item+0x1C]` (`DonateJewelData.PurchaseCount`), then fires the
 * `CurrencyEarned` (0xE) event with that amount.
 *
 * Both `DonatePanelJewelControl.TryPurchaseItem` overloads (regular and
 * discount) are rewritten end to end: they resolve the `DonateJewelData` by
 * index, perform exactly that grant and return `true`. The flow no longer
 * depends on Play Billing or on the original purchase-type/weekend guards.
 * No receipt is fabricated: the BillingClient is never touched and the
 * credit goes through the legitimate helper.
 *
 * The "Watch AD +300" bonus is left untouched. Words validated with capstone
 * against the exact 8.3.7 libil2cpp.so.
 */
@Suppress("unused")
val freeGemsInTheCatapult2Patch = patch(
    name = "Free gems",
    description = "Makes paid gem packs free: tapping a pack credits the gems locally without opening Play billing. Rewarded ad bonus untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THECATAPULT2)

    execute {
        verifyTarget(COMPATIBILITY_THECATAPULT2)

        val soFile = resourceFile("lib/arm64-v8a/libil2cpp.so")
        val bytes = soFile.readBytes()
        creditGemsDirectly(bytes)
        soFile.writeBytes(bytes)
    }
}

private data class GemBlock(val va: Long, val expected: IntArray, val patched: IntArray)

// Full body of both TryPurchaseItem overloads (0x23E8F10 and 0x23E903C) rewritten:
// FindItem -> AddCurrency(type 2, [item+0x1C]) -> CurrencyEarned(0xE) event -> return true.
private val SITE1_OLD = intArrayOf(0xa9bd5ffe.toInt(), 0xa90157f6.toInt(), 0xa9024ff4.toInt(), 0xf0012657.toInt(), 0xb0010b76.toInt(), 0x395b02e8.toInt(), 0xf940f2d6.toInt(), 0x2a0203f4.toInt(), 0x2a0103f3.toInt(), 0xaa0003f5.toInt(), 0x37000128.toInt(), 0xb0010b60.toInt(), 0xf940f000.toInt(), 0x97e2d49e.toInt(), 0xd0010b60.toInt(), 0xf9429800.toInt(), 0x97e2d49b.toInt(), 0x52800028.toInt(), 0x391b02e8.toInt(), 0xaa1503e0.toInt(), 0x2a1303e1.toInt(), 0x97ffff7d.toInt(), 0xf94002c8.toInt(), 0xaa0003f5.toInt(), 0xb940e109.toInt(), 0x35000069.toInt(), 0xaa0803e0.toInt(), 0x97e2d4dc.toInt(), 0xaa1503e0.toInt(), 0xaa1f03e1.toInt(), 0xaa1f03e2.toInt(), 0x94730dec.toInt(), 0x36000060.toInt(), 0x2a1f03e0.toInt(), 0x14000024.toInt(), 0xb40004f5.toInt(), 0xb94036b3.toInt(), 0x2a1f03e0.toInt(), 0x34000413.toInt(), 0x5284e208.toInt(), 0x6b08027f.toInt(), 0x540003a0.toInt(), 0x37000054.toInt(), 0xb94032b3.toInt(), 0xd0010b74.toInt(), 0xf9429a94.toInt(), 0xf9400280.toInt(), 0xb940e008.toInt(), 0x35000048.toInt(), 0x97e2d4c6.toInt(), 0xf0012635.toInt(), 0x396322a8.toInt(), 0x350000c8.toInt(), 0xd0010b60.toInt(), 0xf9429800.toInt(), 0x97e2d474.toInt(), 0x52800028.toInt(), 0x392322a8.toInt(), 0xf9400280.toInt(), 0xb940e008.toInt(), 0x35000068.toInt(), 0x97e2d4ba.toInt(), 0xf9400280.toInt(), 0xf9405c08.toInt(), 0xf9400100.toInt(), 0xb4000120.toInt(), 0x2a1303e1.toInt(), 0xaa1f03e2.toInt(), 0x97e7b80c.toInt(), 0x52800020.toInt(), 0xa9424ff4.toInt(), 0xa94157f6.toInt(), 0xa8c35ffe.toInt(), 0xd65f03c0.toInt(), 0x97e2d4f6.toInt())
private val SITE1_NEW = intArrayOf(0xa9be57fe.toInt(), 0xa9014ff4.toInt(), 0x97ffff90.toInt(), 0xaa0003f5.toInt(), 0xb4000295.toInt(), 0xd0010b68.toInt(), 0xf9467908.toInt(), 0xf9400108.toInt(), 0xf9405d08.toInt(), 0xf9400100.toInt(), 0xb40001c0.toInt(), 0xb9401eb4.toInt(), 0x52800041.toInt(), 0x2a1403e2.toInt(), 0xaa1f03e3.toInt(), 0x9401ab00.toInt(), 0x340000d4.toInt(), 0x528001c0.toInt(), 0x2a1403e1.toInt(), 0x52800022.toInt(), 0xaa1f03e3.toInt(), 0x97ff6117.toInt(), 0x52800020.toInt(), 0x14000002.toInt(), 0x2a1f03e0.toInt(), 0xa9414ff4.toInt(), 0xa8c257fe.toInt(), 0xd65f03c0.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt())
private val SITE2_OLD = intArrayOf(0xa9bd5ffe.toInt(), 0xa90157f6.toInt(), 0xa9024ff4.toInt(), 0xd0012657.toInt(), 0x90010b76.toInt(), 0x395b06e8.toInt(), 0xf940f2d6.toInt(), 0x2a0203f4.toInt(), 0x2a0103f3.toInt(), 0xaa0003f5.toInt(), 0x37000128.toInt(), 0x90010b60.toInt(), 0xf940f000.toInt(), 0x97e2d453.toInt(), 0xb0010b60.toInt(), 0xf9429800.toInt(), 0x97e2d450.toInt(), 0x52800028.toInt(), 0x391b06e8.toInt(), 0xaa1503e0.toInt(), 0x2a1303e1.toInt(), 0x97ffff69.toInt(), 0xf94002c8.toInt(), 0xaa0003f5.toInt(), 0xb940e109.toInt(), 0x35000069.toInt(), 0xaa0803e0.toInt(), 0x97e2d491.toInt(), 0xaa1503e0.toInt(), 0xaa1f03e1.toInt(), 0xaa1f03e2.toInt(), 0x94730da1.toInt(), 0x36000060.toInt(), 0x2a1f03e0.toInt(), 0x14000027.toInt(), 0xb4000555.toInt(), 0xb94036b3.toInt(), 0x2a1f03e0.toInt(), 0x34000473.toInt(), 0x5284e208.toInt(), 0x6b08027f.toInt(), 0x54000400.toInt(), 0x36000094.toInt(), 0xb9403aa8.toInt(), 0x7100011f.toInt(), 0x5400004c.toInt(), 0xb94032b3.toInt(), 0xb0010b74.toInt(), 0xf9429a94.toInt(), 0xf9400280.toInt(), 0xb940e008.toInt(), 0x35000048.toInt(), 0x97e2d478.toInt(), 0xd0012635.toInt(), 0x396322a8.toInt(), 0x350000c8.toInt(), 0xb0010b60.toInt(), 0xf9429800.toInt(), 0x97e2d426.toInt(), 0x52800028.toInt(), 0x392322a8.toInt(), 0xf9400280.toInt(), 0xb940e008.toInt(), 0x35000068.toInt(), 0x97e2d46c.toInt(), 0xf9400280.toInt(), 0xf9405c08.toInt(), 0xf9400100.toInt(), 0xb4000120.toInt(), 0x2a1303e1.toInt(), 0xaa1f03e2.toInt(), 0x97e7b7be.toInt(), 0x52800020.toInt(), 0xa9424ff4.toInt(), 0xa94157f6.toInt(), 0xa8c35ffe.toInt(), 0xd65f03c0.toInt(), 0x97e2d4a8.toInt())
private val SITE2_NEW = intArrayOf(0xa9be57fe.toInt(), 0xa9014ff4.toInt(), 0x97ffff7c.toInt(), 0xaa0003f5.toInt(), 0xb4000295.toInt(), 0xb0010b68.toInt(), 0xf9467908.toInt(), 0xf9400108.toInt(), 0xf9405d08.toInt(), 0xf9400100.toInt(), 0xb40001c0.toInt(), 0xb9401eb4.toInt(), 0x52800041.toInt(), 0x2a1403e2.toInt(), 0xaa1f03e3.toInt(), 0x9401aab5.toInt(), 0x340000d4.toInt(), 0x528001c0.toInt(), 0x2a1403e1.toInt(), 0x52800022.toInt(), 0xaa1f03e3.toInt(), 0x97ff60cc.toInt(), 0x52800020.toInt(), 0x14000002.toInt(), 0x2a1f03e0.toInt(), 0xa9414ff4.toInt(), 0xa8c257fe.toInt(), 0xd65f03c0.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt(), 0xd503201f.toInt())

private val GEM_BLOCKS = listOf(
    GemBlock(0x23E8F10L, SITE1_OLD, SITE1_NEW),
    GemBlock(0x23E903CL, SITE2_OLD, SITE2_NEW),
)

private fun creditGemsDirectly(bytes: ByteArray) {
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

    for (block in GEM_BLOCKS) {
        val segment = segments.firstOrNull { block.va in it.vaddr until it.vaddr + it.fileSize }
            ?: error("TheCatapult2: VA 0x${block.va.toString(16)} outside the loadable segments")
        val offset = (segment.offset + (block.va - segment.vaddr)).toInt()
        check((0 until block.expected.size).all { buf.getInt(offset + it * 4) == block.expected[it] }) {
            "TheCatapult2: jewel block at 0x${block.va.toString(16)} diverged from build 8.3.7"
        }
        block.patched.forEachIndexed { i, word -> buf.putInt(offset + i * 4, word) }
    }
}
