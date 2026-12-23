package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import io.github.wunderwungiel.patches.shared.native.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.*

class RefreshEditsTest {
    private val payloadAt = 0x129e3c4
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
    private val payload get() = edits.single { it.offset == 68 }
    private val NativeEdit.bytes get() = (replacement as NativeReplacement.Bytes).bytes

    private fun hook(pc: Int): NativeEdit =
        edits.single { it.name.endsWith("(0x${pc.toString(16)})") }

    private fun ByteArray.word(at: Int) = ByteBuffer.wrap(this, at, 4).order(ByteOrder.LITTLE_ENDIAN).int

    private fun Int.destination(pc: Int, link: Boolean = false): Int {
        assertEquals(if (link) 37 else 5, this ushr 26, pc.toString(16))
        return pc + ((this shl 6) shr 4)
    }

    private fun entry(pc: Int, offset: Int = 0, link: Boolean = false): Int {
        val target = hook(pc).bytes.word(offset).destination(pc + offset, link) - payloadAt
        assertTrue(target in payload.bytes.indices)
        return target
    }

    private fun expectCode(offset: Int, expected: String) {
        val bytes = hex(expected)
        assertContentEquals(bytes, payload.bytes.copyOfRange(offset, offset + bytes.size), offset.toString(16))
    }

    @Test
    fun `allocation branches target the mapped call site and expected allocators`() {
        val code = payload.bytes
        assertTrue(code.size in 4..(0x12a0000 - payloadAt))
        assertEquals(0, code.size % 4)
        assertContentEquals(ByteArray(code.size), payload.before)
        val dispatcher = entry(0xe41c14, 4, link = true)
        val continuation = entry(0xe41c14, 8)
        // Both roots initialized before the shared BL. The stage lives in untracked -0x28.
        expectCode(0x2c, "a0831ff8b6831ef8a9831df8")
        assertEquals(0xe41c18, code.word(0x38).destination(payloadAt + 0x38))
        expectCode(0x154, "c182009101f000b8a10f40f9013001b8") // true and builder context
        expectCode(0x170, "a0831ef8") // context, then closure
        assertEquals(payloadAt + 0x34, code.word(0x174).destination(payloadAt + 0x174))
        val targets = mutableListOf<Int>()
        for (i in code.indices step 4) {
            val word = code.word(i)
            assertNotEquals(37, word ushr 26, "BL in padding")
            assertNotEquals(0xd63f0000.toInt(), word and 0xfffffc1f.toInt(), "BLR in padding")
            if (i in dispatcher until continuation && word ushr 26 == 5) {
                targets += word.destination(payloadAt + i)
            }
        }
        assertEquals(listOf(0xbcbd18, 0xb63c04, 0x129c280, 0x129c660, 0xb8abc4), targets)
    }

    @Test
    fun `empty and populated hooks contain the expected child and physics stores`() {
        val code = payload.bytes
        assertEquals(entry(0xe41ba4) + 4, entry(0xe41b14))
        assertEquals(0xf96f1b60.toInt(), code.word(entry(0xe41ba4)))
        assertEquals(0xf81e83a0.toInt(), code.word(entry(0xe41c14))) // retain builder at -0x18
        assertEquals(0xf85e03a0.toInt(), code.word(entry(0xe41c40))) // constructed ListView at -0x20
        expectCode(0x1c, "61e7409121ac40f901b001b8") // list physics
        expectCode(0x120, "61e7409121ac40f901f001b8033002b8") // scroll physics and child
        expectCode(0xac, "a1835ff8a3835ef801b000b8") // indicator child
        expectCode(0xc8, "03f001b8") // indicator callback
        expectCode(0xfc, "a0031ef861df4091216842f9") // Expanded argument and root
        assertEquals(0xe41c48, code.word(0x108).destination(payloadAt + 0x108))
        assertEquals(0xe41c20, code.word(0x90).destination(payloadAt + 0x90))
    }

    private fun branches(start: Int, end: Int): List<Int> = (start until end step 4).mapNotNull { i ->
        val word = payload.bytes.word(i)
        if (word ushr 26 == 5) word.destination(payloadAt + i) else null
    }

    @Test
    fun `dispatch branches target the throttler, cubit lookup, reload and both sync paths`() {
        val dispatch = entry(0xe464d0, link = true)
        val returned = entry(0xe464d0, 4)
        assertEquals(
            listOf(0x8ee67c, 0x8f6b80, 0x129c280, 0xb878a8, 0xcf4d30),
            branches(dispatch, returned),
        )
        val sync = entry(0xb87c78, link = true)
        assertEquals(listOf(0x9bd470, 0x87c86c), branches(sync, entry(0xb87c78, 4)))
        val options = entry(0x87c95c)
        expectCode(options + 24, "a97001b8") // stur w9, [x5, #0x17]
        assertEquals(0x87c964, payload.bytes.word(options + 28).destination(payloadAt + options + 28))
    }

    @Test
    fun `resume and row hooks include await, read, abandon and publish branches`() {
        val resume = entry(0xb87c6c)
        val read = entry(0xb87cc0)
        val calls = branches(resume, payload.bytes.size)
        assertTrue(0xb87c68 in calls) // await worker
        assertTrue(0xb87c98 in calls) // read local rows
        assertTrue(0xb87a00 in branches(read, payload.bytes.size)) // finish without emit
        assertTrue(0xb87cc4 in branches(read, payload.bytes.size)) // original state copy
    }

    @Test
    fun `completion trampoline branches to catchError and the original continuation`() {
        val start = entry(0xb3fdb8)
        val returned = entry(0xb3fdb8, 8)
        assertEquals(0xd63f0040.toInt(), hook(0xb3fdb8).bytes.word(4))
        assertEquals(listOf(payloadAt + returned - 4, 0xb3fdbc), branches(start, returned))
        assertEquals(listOf(0xb3fdbc, 0x108e48c, 0xb3fdc4), branches(returned, returned + 48))
    }

    @Test
    fun `stale guards and completion error handler bytes are pinned`() {
        // Null result, stale state, null sentinel, closed controller bit and stale state compare all lead to abandon.
        expectCode(0x4d8, "1f00166ba0020054aa835df84b3141b8ac035ef87f010c6b010200544bf140b84c4b40f97f010c6b800100547f01166b400100546b811c8b6c3141b8ec001037ca8200913f010a6be0f9ff543f01166b60000054eaa4e31743a4e317")
        // The marked path attaches _ignore and continues with the original context.
        val returned = entry(0xb3fdb8, 8)
        expectCode(returned, "a9835ff8290100b4bf831ff8e10300aa420000100485e217")
        expectCode(returned + 24, "6287409142cc46f9640741f9b4bef717")
        expectCode(returned + 40, "a3035ff80085e217")
    }

    @Test
    fun `payload validation rejects empty unaligned and overflowing code`() {
        val limit = 0x12a0000 - payloadAt
        assertEquals(0x1c3c, limit)
        assertFailsWith<IllegalArgumentException> { RefreshEdits.checkedPayload(ByteArray(0)) }
        assertFailsWith<IllegalArgumentException> { RefreshEdits.checkedPayload(ByteArray(3)) }
        assertFailsWith<IllegalArgumentException> { RefreshEdits.checkedPayload(ByteArray(limit + 4)) }
        val max = ByteArray(limit)
        assertContentEquals(max, RefreshEdits.checkedPayload(max))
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
        for ((pc, edit) in hooks.keys.associateWith(::hook) + (payloadAt to payload)) {
            assertEquals(pc, edit.pattern.find(original, edit.name) + edit.offset)
            assertContentEquals(edit.before, original.copyOfRange(pc, pc + edit.bytes.size))
        }
    }
}
