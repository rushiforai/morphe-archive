package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.PAYLOAD
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.addresses
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.branch
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.branches
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.code
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.entry
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.find
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.hook
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.payload
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.word
import io.github.wunderwungiel.patches.shared.native.*
import kotlin.test.*

class RefreshEditsTest {
    private val hooks = mapOf(
        0x8792b8 to "02000014",
        0xc11cb8 to "027040f840003fd6a3035ff8",
        0xc5575c to "a4835ef8",
        0xc55888 to "a0835ef8",
        0xc55994 to "e10300aa",
        0xc559a0 to "1732f697a2835af8",
        0xc559e8 to "e30300aa",
        0xe482e0 to "403f40f9",
        0xe48368 to "2f8bea97e10300aa",
        0xe439a8 to "ef031daa",
        0xe43a38 to "601b6ff9",
        0xe43aa8 to "a0831ef80ebef397a0031ef8",
        0xe43ad4 to "61df4091",
    )
    private val edits get() = RefreshEdits.edits

    private fun expectCode(pc: Int, expected: String) =
        assertContentEquals(hex(expected), code(pc, expected.length / 2), pc.toString(16))

    @Test
    fun `payload only tail-calls and keeps the original list allocation`() {
        // The payload must end inside the zero padding of the executable segment.
        assertTrue(payload.size % 4 == 0 && payload.size in 4..(0x12a0000 - PAYLOAD))
        assertContentEquals(ByteArray(payload.size), RefreshCode.payloadEdit.before)
        for (pc in addresses) {
            assertNotEquals(37, word(pc) ushr 26, "BL in padding")
            assertNotEquals(0xd63f0000.toInt(), word(pc) and 0xfffffc1f.toInt(), "BLR in padding")
        }
        assertEquals(0xb332e4, entry(0xe43aa8, 1))
        // Track the builder at -0x18, mark the stage at -0x28 as not ours, then make the original call.
        val builder = entry(0xe43aa8)
        expectCode(builder, "a0831ef8b6831df8")
        assertEquals(0xe43aac, branch(word(builder + 8), builder + 8))
    }

    @Test
    fun `payload and hooks match the linked code`() {
        assertEquals("a025c8ec75e7b61249a69b256595d6ac588fff7a0311abf6dfe6531a15566fbf", NativePatcher.sha256(RefreshCode.payload))
        val hooks = RefreshCode.hooks.toSortedMap().values.map { it.bytes }.reduce(ByteArray::plus)
        assertEquals("763bc25e0720a29f045ff994b9a791acfabe3578f4e0eff3a0df263bdcfd066d", NativePatcher.sha256(hooks))
    }

    @Test
    fun `messages hooks wrap the empty view or the scrollable list`() {
        val empty = entry(0xe439a8)
        val populated = entry(0xe43ad4)
        assertEquals(empty - 4, entry(0xe43a38))
        expectCode(empty - 4, "601b6ff9") // displaced fallback load
        expectCode(empty, "490080d2") // scroll view first
        expectCode(populated, "a0035ef869e74091298141b909b001b8c90080d2") // physics, then wrap
        // Child at -8, pull target at -0x18, both before the first allocation.
        expectCode(populated + 20, "a9831df8a0831ff8a98341f8a9831ef8")
        assertTrue(listOf(0xe43ab4, 0xe43adc).all { it in branches() })
    }

    @Test
    fun `dispatch branches target the throttler, cubit lookup, reload and both sync paths`() {
        assertEquals(
            listOf(0x8eb024, 0x8f2cec, 0x129c818, 0xc555d0, 0xb2ada8),
            branches(entry(0xe48368), entry(0xe48368, 1)),
        )
        assertEquals(listOf(0x9e21fc, 0x8791c8), branches(entry(0xc559a0), entry(0xc559a0, 1)))
        val options = entry(0x8792b8)
        // Forced for the Messages sync and for a pull's range sync, which returns to 0xb2ae88.
        expectCode(options + 40, "c9820091a97001b8") // true; stur w9, [x5, #0x17]
        assertEquals(0x8792c0, branch(word(options + 48), options + 48))
    }

    @Test
    fun `callback and completion recognize pulls by the type argument in their Context`() {
        // ldur w10, [x9, #0xf]; decompress; class id in x12; cmp x12, #48 (TypeArguments)
        val checks = find("2af140b84a811c8b4cf15ff88c7d4cd39fc100f1")
        assertEquals(listOf(entry(0xe482e0) + 4, entry(0xe48368, 1) + 16, entry(0xc11cb8) + 36), checks)
    }

    @Test
    fun `resume and row hooks include await, read, abandon and publish branches`() {
        val calls = branches(entry(0xc55994))
        assertTrue(0xc55990 in calls) // await worker
        assertTrue(0xc559c0 in calls) // read local rows
        assertTrue(0xc55728 in branches(entry(0xc559e8))) // finish without emit
        assertTrue(0xc559ec in branches(entry(0xc559e8))) // original state copy
    }

    @Test
    fun `completion trampoline branches to catchError and the original continuation`() {
        val returned = entry(0xc11cb8, 2)
        assertEquals(0xd63f0040.toInt(), hook(0xc11cb8).bytes.word(4))
        assertEquals(listOf(0xc11cbc), branches(entry(0xc11cb8), returned))
        // The marked path attaches _ignore and continues with the original context.
        expectCode(returned, "a9835ff8290100b4bf831ff8e10300aa42000010")
        expectCode(returned + 24, "6287409142e046f9640741f9")
        expectCode(returned + 40, "a3035ff8")
        assertEquals(listOf(0xc11cbc, 0x108a084, 0xc11cc4), branches(returned, returned + 48))
    }

    @Test
    fun `messages and school reloads check the controller sentinel, null and closed bit`() {
        // ldr x12, [x26, #0x90]; cmp w11, w12 after loading the controller from x1 or x10.
        // The range sync checks its late component at x1+0x2b the same way.
        val checks = find("4c4b40f97f010c6b").filter { code(it - 4, 4).toHexString() != "2bb042b8" }
        assertEquals(listOf("2bf040b8", "4bf140b8", "4bf140b8"), checks.map { code(it - 4, 4).toHexString() })
        for (check in checks) {
            expectCode(check + 12, "7f01166b")
            expectCode(check + 20, "6b811c8b6c3141b8")
            assertEquals(0x3710000c, word(check + 28) and 0xfff8001f.toInt()) // tbnz w12, #2
        }
    }

    @Test
    fun `modified instructions and ambiguous anchors fail closed`() {
        assertTrue(edits.isNotEmpty())
        for (edit in edits) {
            val anchor = edit.pattern.bytes
            assertFailsWith<PatchException> { edit.pattern.find(anchor + anchor, edit.name) }
            val changed = anchor.copyOf(maxOf(anchor.size, edit.offset + edit.before.size))
            changed[edit.offset] = changed[edit.offset].inc()
            val build = EduVulcanBuild.refreshBuilds(emptyList()).first().copy(
                originalSha256 = NativePatcher.sha256(changed),
                edits = listOf(edit),
            )
            val failure = assertFailsWith<PatchException> { NativePatcher.apply(changed, listOf(build)) }
            assertFalse(failure.message.orEmpty().contains("Unexpected patched native hash"))
        }
    }

    @Test
    fun `integration - all anchors resolve uniquely on the analyzed archive`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        assertEquals(EduVulcanBuild.nativeSha256, NativePatcher.sha256(original))
        assertContentEquals(hex("a17041b821801c8b81002036"), original.copyOfRange(0x879c48, 0x879c54))
        assertContentEquals(hex("fd79bfa9fd030faaef2100d1"), original.copyOfRange(0x87a5fc, 0x87a608))
        assertContentEquals(hex("004c9dd2c0035fd6"), original.copyOfRange(0xef4c84, 0xef4c8c))
        // Unchanged constructor loads the controller, builder and unboxed count.
        assertContentEquals(hex("b0835ff8f00100f9e10300aaa2835ef8a3035ff8"), original.copyOfRange(0xe43ab4, 0xe43ac8))
        assertEquals(hooks.size + 1 + SchoolRefreshEdits.edits.size, edits.size)
        for ((pc, edit) in hooks.keys.associateWith(::hook) + (PAYLOAD to RefreshCode.payloadEdit)) {
            assertEquals(pc, edit.pattern.find(original, edit.name) + edit.offset)
            assertContentEquals(edit.before, original.copyOfRange(pc, pc + edit.bytes.size))
        }
    }
}
