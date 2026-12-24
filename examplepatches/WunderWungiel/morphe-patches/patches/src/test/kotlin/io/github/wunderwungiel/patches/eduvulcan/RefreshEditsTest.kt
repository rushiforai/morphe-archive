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
        0x87c95c to "02000014",
        0xb3fdb8 to "027040f840003fd6a3035ff8",
        0xb87a34 to "a4835ef8",
        0xb87b60 to "a0835ef8",
        0xb87c6c to "e10300aa",
        0xb87c78 to "fed5f897a2835af8",
        0xb87cc0 to "e30300aa",
        0xe46448 to "403f40f9",
        0xe464d0 to "6ba0ea97e10300aa",
        0xe41b14 to "ef031daa",
        0xe41ba4 to "601b6ff9",
        0xe41c14 to "a0831ef84028f697a0031ef8",
        0xe41c40 to "61df4091",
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
        assertEquals(0xbcbd18, entry(0xe41c14, 1))
        // Track the builder at -0x18, mark the stage at -0x28 as not ours, then make the original call.
        val builder = entry(0xe41c14)
        expectCode(builder, "a0831ef8b6831df8")
        assertEquals(0xe41c18, branch(word(builder + 8), builder + 8))
    }

    @Test
    fun `payload and hooks match the linked code`() {
        assertEquals("240bb2e403ba8707e1971c89d0b857c473fe44e0cfa23bbc836bb8a744b3df96", NativePatcher.sha256(RefreshCode.payload))
        val hooks = RefreshCode.hooks.toSortedMap().values.map { it.bytes }.reduce(ByteArray::plus)
        assertEquals("981d01f048fd7470784d9941ce2309cc297c1044f4f4846313c877e2811166e7", NativePatcher.sha256(hooks))
    }

    @Test
    fun `messages hooks wrap the empty view or the scrollable list`() {
        val empty = entry(0xe41b14)
        val populated = entry(0xe41c40)
        assertEquals(empty - 4, entry(0xe41ba4))
        expectCode(empty - 4, "601b6ff9") // displaced fallback load
        expectCode(empty, "490080d2") // scroll view first
        expectCode(populated, "a0035ef869e74091295941b909b001b8c90080d2") // physics, then wrap
        // Child at -8, pull target at -0x18, both before the first allocation.
        expectCode(populated + 20, "a9831df8a0831ff8a98341f8a9831ef8")
        assertTrue(listOf(0xe41c20, 0xe41c48).all { it in branches() })
    }

    @Test
    fun `dispatch branches target the throttler, cubit lookup, reload and both sync paths`() {
        assertEquals(
            listOf(0x8ee67c, 0x8f6b80, 0x129c280, 0xb878a8, 0xcf4d30),
            branches(entry(0xe464d0), entry(0xe464d0, 1)),
        )
        assertEquals(listOf(0x9bd470, 0x87c86c), branches(entry(0xb87c78), entry(0xb87c78, 1)))
        val options = entry(0x87c95c)
        // Forced for the Messages sync and for a pull's range sync, which returns to 0xcf4e10.
        expectCode(options + 40, "c9820091a97001b8") // true; stur w9, [x5, #0x17]
        assertEquals(0x87c964, branch(word(options + 48), options + 48))
    }

    @Test
    fun `callback and completion recognize pulls by the type argument in their Context`() {
        // ldur w10, [x9, #0xf]; decompress; class id in x12; cmp x12, #48 (TypeArguments)
        val checks = find("2af140b84a811c8b4cf15ff88c7d4cd39fc100f1")
        assertEquals(listOf(entry(0xe46448) + 4, entry(0xe464d0, 1) + 16, entry(0xb3fdb8) + 36), checks)
    }

    @Test
    fun `resume and row hooks include await, read, abandon and publish branches`() {
        val calls = branches(entry(0xb87c6c))
        assertTrue(0xb87c68 in calls) // await worker
        assertTrue(0xb87c98 in calls) // read local rows
        assertTrue(0xb87a00 in branches(entry(0xb87cc0))) // finish without emit
        assertTrue(0xb87cc4 in branches(entry(0xb87cc0))) // original state copy
    }

    @Test
    fun `completion trampoline branches to catchError and the original continuation`() {
        val returned = entry(0xb3fdb8, 2)
        assertEquals(0xd63f0040.toInt(), hook(0xb3fdb8).bytes.word(4))
        assertEquals(listOf(0xb3fdbc), branches(entry(0xb3fdb8), returned))
        // The marked path attaches _ignore and continues with the original context.
        expectCode(returned, "a9835ff8290100b4bf831ff8e10300aa42000010")
        expectCode(returned + 24, "6287409142cc46f9640741f9")
        expectCode(returned + 40, "a3035ff8")
        assertEquals(listOf(0xb3fdbc, 0x108e48c, 0xb3fdc4), branches(returned, returned + 48))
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
        assertContentEquals(hex("a17041b821801c8b81002036"), original.copyOfRange(0x87d2ec, 0x87d2f8))
        assertContentEquals(hex("fd79bfa9fd030faaef2100d1"), original.copyOfRange(0x87dca0, 0x87dcac))
        assertContentEquals(hex("004c9dd2c0035fd6"), original.copyOfRange(0xfb12fc, 0xfb1304))
        // Unchanged constructor loads the controller, builder and unboxed count.
        assertContentEquals(hex("b0835ff8f00100f9e10300aaa2835ef8a3035ff8"), original.copyOfRange(0xe41c20, 0xe41c34))
        assertEquals(hooks.size + 1 + SchoolRefreshEdits.edits.size, edits.size)
        for ((pc, edit) in hooks.keys.associateWith(::hook) + (PAYLOAD to RefreshCode.payloadEdit)) {
            assertEquals(pc, edit.pattern.find(original, edit.name) + edit.offset)
            assertContentEquals(edit.before, original.copyOfRange(pc, pc + edit.bytes.size))
        }
    }
}
