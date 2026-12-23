package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.shared.native.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.*

class SchoolRefreshEditsTest {
    private val payloadAt = 0x129e3c4
    private val payload get() = (RefreshEdits.edits.single { it.offset == 68 }.replacement as NativeReplacement.Bytes).bytes
    private val edits get() = SchoolRefreshEdits.edits
    private val NativeEdit.bytes get() = (replacement as NativeReplacement.Bytes).bytes

    private fun ByteArray.word(at: Int) = ByteBuffer.wrap(this, at, 4).order(ByteOrder.LITTLE_ENDIAN).int

    private val originals = mapOf(
        0xbc6bc0 to "a1835ff8",
        0xbc6bc8 to "ef031daa",
        0xc0fc48 to "22f002b80dd4f297a1035ff8",
        0xc106a8 to "22f002b875d1f297a1835ff8",
        0xc113ec to "22f002b824cef297a1835ff8",
        0xc37c24 to "9c8af397",
        0xc37c28 to "a0831ef8",
        0xc37c3c to "62f74091",
        0xcf4d78 to "a1035ff8",
        0xcf4e10 to "a1035ff808000094",
        0xd673b8 to "a0035ff8",
        0xdc85c0 to "e10300aa",
        0xdc85d8 to "ef031daa",
        0xdc85f8 to "a1835ff8",
        0xdc8600 to "ef031daa",
        0xdcf658 to "5eedf697",
        0xdcf65c to "a1835ff8",
        0xdcf6b4 to "ef031daa",
        0xdd0634 to "67e9f697",
        0xdd0638 to "a1835ff8",
        0xdd0690 to "ef031daa",
        0xdd1938 to "a6e4f697",
        0xdd193c to "a1835ff8",
        0xdd1994 to "ef031daa",
        0xdd6ea8 to "e10300aa",
        0xdd6f08 to "ef031daa",
        0xdd7248 to "61f76bf9",
        0xdd7280 to "ef031daa",
        0xdd7d60 to "f4fcf497",
        0xdd7d64 to "e10300aa",
        0xdd7d80 to "ef031daa",
        0xdd7dc4 to "a0835ff8",
        0xf5f5d0 to "e00316aa",
        0xf5f618 to "61000054",
        0xf5f624 to "e00316aa",
    )

    private fun hook(pc: Int) = edits.single { it.name.endsWith("(0x${pc.toString(16)})") }

    @Test
    fun `school hooks displace only the expected instructions and branch to the payload`() {
        assertEquals(originals.size, edits.size)
        for ((pc, original) in originals) {
            val edit = hook(pc)
            assertEquals(32, edit.offset)
            assertEquals(64, edit.pattern.bytes.size)
            assertContentEquals(hex(original), edit.before, edit.name)
            assertContentEquals(edit.before, edit.pattern.bytes.copyOfRange(32, 32 + edit.bytes.size))
            if (pc == 0xf5f618) {
                val branch = edit.bytes.word(0)
                assertEquals(0x54000001, branch and 0xff00001f.toInt()) // b.ne
                assertEquals(0xf5f654, pc + ((branch shl 8) shr 11))
                continue
            }
            for (offset in edit.bytes.indices step 4) {
                val word = edit.bytes.word(offset)
                val target = pc + offset + ((word shl 6) shr 4)
                assertEquals(if (offset == 4) 37 else 5, word ushr 26, edit.name)
                if (offset == 4 && pc != 0xcf4e10) {
                    assertEquals(0x8c4c80, target) // original Scaffold call
                } else {
                    assertTrue(target - payloadAt in payload.indices, edit.name)
                }
            }
        }
    }

    @Test
    fun `allocator return addresses follow the loaded image at every mapped call site`() {
        val expected = setOf(
            0xc0fc50, 0xc106b0, 0xc113f4, 0xdcf65c, 0xdd0638, 0xdd193c,
            0xdc85c0, 0xdc85f8, 0xbc6bc0, 0xdd6ea8, 0xdd7248, 0xdd7d64, 0xc37c28,
        )
        for (base in listOf(0x100000000L, 0x7f830ea000L)) {
            val targets = mutableSetOf<Int>()
            for (offset in payload.indices step 4) {
                val word = payload.word(offset)
                // Never synthesize LR with MOVZ/MOVK.
                assertNotEquals(0xd280001e.toInt(), word and 0xdf80001f.toInt())
                if (word and 0x9f00001f.toInt() != 0x9000001e.toInt()) continue
                val add = payload.word(offset + 4)
                assertEquals(0x910003de.toInt(), add and 0xffc003ff.toInt())
                val pageDelta = (((word shl 8) shr 11) and -4) or ((word ushr 29) and 3)
                val page = (base + payloadAt + offset) and -4096L
                val lr = page + pageDelta * 4096L + ((add ushr 10) and 0xfff)
                assertTrue(lr - base in 0..Int.MAX_VALUE.toLong())
                targets += (lr - base).toInt()
            }
            assertEquals(expected, targets)
        }
    }

    @Test
    fun `shared return pops Dart x15 and leaves hardware SP untouched`() {
        val returns = (payload.indices step 4).filter { payload.word(it) == 0xd65f03c0.toInt() }
        val end = returns.single() + 4
        assertContentEquals(hex("ef031daafd79c1a8c0035fd6"), payload.copyOfRange(end - 12, end))
    }

    @Test
    fun `manual sync validates the captured account state and controller before reloading`() {
        val pc = 0xcf4e10
        val start = pc + ((hook(pc).bytes.word(0) shl 6) shr 4) - payloadAt
        val dispatch = pc + 4 + ((hook(pc).bytes.word(4) shl 6) shr 4) - payloadAt
        val targets = (start until dispatch step 4).mapNotNull { offset ->
            val word = payload.word(offset)
            if (word ushr 26 == 5) payloadAt + offset + ((word shl 6) shr 4) else null
        }
        assertEquals(listOf(0xcf4e14, 0xcf4e24), targets)
        val stale = dispatch - 4
        val guards = (start until stale step 4).mapNotNull { offset ->
            val word = payload.word(offset)
            when (word ushr 24) {
                0x54 -> if (offset + (((word shl 8) shr 11) and -4) == stale) word and 15 else null
                0x37 -> if (offset + (((word shl 13) shr 16) and -4) == stale) (word ushr 19) and 31 else null
                else -> null
            }
        }
        // Account and state differ, controller is sentinel/null, or closed bit is set.
        assertEquals(listOf(1, 1, 0, 0, 2), guards)
        val reloads = (dispatch until dispatch + 52 step 4).mapNotNull { offset ->
            val word = payload.word(offset)
            if (word ushr 26 == 5) payloadAt + offset + ((word shl 6) shr 4) else null
        }
        assertEquals(listOf(0xf5f5e8, 0xf5f584, 0xdc74b8, 0xcf4e34), reloads)
    }

    @Test
    fun `integration - school windows resolve uniquely and preserve normal synchronization`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        for (pc in originals.keys) {
            val edit = hook(pc)
            assertEquals(pc - edit.offset, edit.pattern.find(original, edit.name), edit.name)
            assertContentEquals(edit.before, original.copyOfRange(pc, pc + edit.bytes.size))
        }
        val patched = RefreshEdits.apply(original)
        // The stock Week event handler still passes synchronize:false. The account
        // method still creates the single-domain list, forces sync and awaits twice.
        assertContentEquals(hex("d0c20091"), patched.copyOfRange(0xf5f5b4, 0xf5f5b8))
        for (range in listOf(0xcf4d7c until 0xcf4e10, 0xcf4e18 until 0xcf4e2c)) {
            assertContentEquals(original.sliceArray(range), patched.sliceArray(range))
        }
        for (pc in listOf(0xcf4e0c, 0xcf4e20)) {
            assertEquals(0x12882e4, pc + ((patched.word(pc) shl 6) shr 4))
        }
    }
}
