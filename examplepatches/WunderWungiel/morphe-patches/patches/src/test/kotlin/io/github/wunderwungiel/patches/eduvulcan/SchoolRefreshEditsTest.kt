package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.addresses
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.branch
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.branches
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.code
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.entry
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.find
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.hook
import io.github.wunderwungiel.patches.eduvulcan.RefreshCode.word
import io.github.wunderwungiel.patches.shared.native.*
import kotlin.test.*

class SchoolRefreshEditsTest {
    private val originals = mapOf(
        0xb9e548 to "53f0f597",
        0xb9e54c to "a0031ff8",
        0xbc6bc0 to "a1835ff8",
        0xbc6bc8 to "ef031daa",
        0xc0fc48 to "22f002b80dd4f297a1035ff8",
        0xc106a8 to "22f002b875d1f297a1835ff8",
        0xc113ec to "22f002b824cef297a1835ff8",
        0xc29248 to "820080d2",
        0xc293a8 to "bbc4f397",
        0xc37c24 to "9c8af397",
        0xc37c28 to "a0831ef8",
        0xc37c3c to "62f74091",
        0xcf4d78 to "a1035ff8",
        0xcf4e10 to "a1035ff808000094",
        0xd673b8 to "a0035ff8",
        0xd6f070 to "a3035ff8",
        0xd6f1c0 to "35adee97",
        0xd76348 to "e20300aa",
        0xd76d64 to "61f74091",
        0xd76ed4 to "f08dee97",
        0xd8e200 to "11000094",
        0xd8e204 to "e10300aa",
        0xd8e210 to "e00316aa",
        0xd8fee4 to "7f000094",
        0xd8fee8 to "e10300aa",
        0xd90018 to "e20300aa",
        0xd900b4 to "ef031daa",
        0xd9072c to "d52e1494",
        0xd907b0 to "a3835df8",
        0xd9080c to "19b3f097",
        0xd90810 to "e00316aa",
        0xdc85c0 to "e10300aa",
        0xdc85d8 to "ef031daa",
        0xdc85f8 to "a1835ff8",
        0xdc8600 to "ef031daa",
        0xdcf65c to "a1835ff8",
        0xdcf6b4 to "ef031daa",
        0xdd0638 to "a1835ff8",
        0xdd0690 to "ef031daa",
        0xdd193c to "a1835ff8",
        0xdd1994 to "ef031daa",
        0xdd6ea8 to "e10300aa",
        0xdd6f08 to "ef031daa",
        0xdd7248 to "61f76bf9",
        0xdd7280 to "ef031daa",
        0xdd7d64 to "e10300aa",
        0xdd7d80 to "ef031daa",
        0xdd7dc4 to "a0835ff8",
        0xe19acc to "61df4091",
        0xe1d8c0 to "75f3eb97",
        0xe1d8c4 to "a0831ef8",
        0xe3443c to "e00301aa",
        0xe34484 to "19d0f397",
        0xe34488 to "210080d2",
        0xe44864 to "410080d2",
        0xe44b58 to "e00301aa",
        0xe44b94 to "a0835ff8",
        0xe50710 to "ef031daa",
        0xe5078c to "ef031daa",
        0xe50838 to "e10300aa",
        0xe50854 to "a0835ff8",
        0xe521a0 to "e10300aa",
        0xe521bc to "a0835ff8",
        0xe521e4 to "ef031daa",
        0xe52258 to "ef031daa",
        0xf5f5d0 to "e00316aa",
        0xf5f618 to "61000054",
        0xf5f624 to "e00316aa",
    )

    @Test
    fun `school hooks displace only the expected instructions and enter the payload`() {
        assertEquals(originals.size, SchoolRefreshEdits.edits.size)
        // A call keeps the mapped return address of the one it replaces.
        val calls = setOf(0xd8e200, 0xd9072c, 0xd9080c)
        for ((pc, original) in originals) {
            val edit = hook(pc)
            assertEquals(32, edit.offset)
            assertEquals(64, edit.pattern.bytes.size)
            assertContentEquals(hex(original), edit.before, edit.name)
            when (pc) {
                0xf5f618 -> assertEquals(0x540001e1, edit.bytes.word(0)) // b.ne to the epilogue at 0xf5f654
                else -> for (offset in edit.bytes.indices step 4) {
                    val word = edit.bytes.word(offset)
                    val target = branch(word, pc + offset)
                    assertEquals(if (offset == 4 || pc in calls) 37 else 5, word ushr 26, edit.name)
                    if (offset == 4 && pc != 0xcf4e10) {
                        assertEquals(0x8c4c80, target) // original Scaffold call
                    } else {
                        assertTrue(target in addresses, edit.name)
                    }
                }
            }
        }
    }

    @Test
    fun `allocator return addresses follow the loaded image at every mapped call site`() {
        val expected = setOf(
            0xc0fc50, 0xc106b0, 0xc113f4, 0xdcf65c, 0xdd0638, 0xdd193c,
            0xdc85c0, 0xdc85f8, 0xbc6bc0, 0xdd6ea8, 0xdd7248, 0xdd7d64, 0xc37c28,
            0xd76348, 0xe1d8c4, 0xe41c1c, 0xe44864, 0xe44b94,
            0xe34488, 0xd76d64, 0xd6f070, 0xc29248,
            0xd8e204, 0xd8e210, 0xd907f8, 0xd8fee8, 0xd90018,
            0xb9e54c, 0xe50838, 0xe521a0, 0xcf4e10,
        )
        for (base in listOf(0x100000000L, 0x7f830ea000L)) {
            val targets = mutableSetOf<Int>()
            for (pc in addresses) {
                val word = word(pc)
                // Never synthesize LR with MOVZ/MOVK.
                assertNotEquals(0xd280001e.toInt(), word and 0xdf80001f.toInt())
                if (word and 0x9f00001f.toInt() != 0x9000001e.toInt()) continue
                val add = word(pc + 4)
                assertEquals(0x910003de.toInt(), add and 0xffc003ff.toInt())
                val pageDelta = (((word shl 8) shr 11) and -4) or ((word ushr 29) and 3)
                val page = (base + pc) and -4096L
                val lr = page + pageDelta * 4096L + ((add ushr 10) and 0xfff)
                assertTrue(lr - base in 0..Int.MAX_VALUE.toLong())
                targets += (lr - base).toInt()
            }
            assertEquals(expected, targets)
        }
    }

    @Test
    fun `shared return pops Dart x15 and leaves hardware SP untouched`() {
        val ret = addresses.single { word(it) == 0xd65f03c0.toInt() }
        assertContentEquals(hex("ef031daafd79c1a8c0035fd6"), code(ret - 8, 12))
    }

    @Test
    fun `manual sync validates the captured account and controllers before reloading`() {
        val dispatch = entry(0xcf4e10, 1)
        val stale = dispatch - 4
        assertEquals(0xcf4e24, branch(word(stale), stale))
        assertEquals(0xcf4e14, branch(word(stale - 4), stale - 4))
        val guards = (entry(0xcf4e10) until stale step 4).mapNotNull { pc ->
            val word = word(pc)
            when (word ushr 24) {
                0x54 -> if (pc + (((word shl 8) shr 11) and -4) == stale) word and 15 else null
                0x37 -> if (pc + (((word shl 13) shr 16) and -4) == stale) (word ushr 19) and 31 else null
                else -> null
            }
        }
        // Account and controller, then the Grades controller, its period and the tab's period.
        assertEquals(listOf(1, 0, 0, 2, 0, 0, 2, 0, 0, 1), guards)
        val reloads = branches(dispatch).filter { it !in addresses }.take(14)
        assertEquals(
            listOf(
                0xf5f5e8, 0xf5f584, 0xdc74b8, 0xd7291c, 0xd71ca0, 0xd70348, 0xe1c7e0,
                0xb88b44, 0xd78350, 0xcf4e34, 0xd6f358, 0xd8e138,
                0xb9f548, 0xba0450,
            ),
            reloads,
        )
    }

    @Test
    fun `wrappers resume at the original continuations and reach their allocators`() {
        val targets = branches().toSet()
        val continuations = listOf(
            0xc0fc54, 0xc106b4, 0xc113f8, 0xdcf660, 0xdd063c, 0xdd1940, 0xdc85c4, 0xdc85fc, 0xd673bc,
            0xbc6bc4, 0xdd6eac, 0xdd724c, 0xdd7d68, 0xdd7dc8, 0xc37c2c, 0xc37c44,
            0xd7634c, 0xe44868, 0xe1d8c8, 0xe19ad0,
            0xe3448c, 0xd76ed8, 0xd76d68, 0xd6f074, 0xd6f1c4, 0xc293ac, 0xc2924c,
            0xd8e208, 0xd8e214, 0xd907b4, 0xd90814, 0xd8feec, 0xd9001c,
            0xb9e550, 0xe5083c, 0xe521a4,
        )
        // Scroll view, Context, closure, indicator, Screen, Scaffold, Expanded and array barrier.
        // Then the Calendar's warmup span and its await, both sync kinds, options and async return.
        // The lesson plan reuses the Calendar's range sync and awaits it itself.
        // The other school screens ask for their own dataset: domain lookup and six queries.
        val helpers = listOf(
            0xb63c04, 0x129c280, 0x129c660, 0xb8abc4, 0x91a694, 0x8c4c80, 0xb284e8, 0x129d674,
            0xd8e244, 0xd8e20c, 0x87c86c, 0x9bd470, 0x87e8bc, 0x1288084,
            0xd906f8, 0x12882e4,
            0x9701cc, 0x9beb24, 0xd78554, 0xd6f4f4, 0xd7487c, 0xd721d4, 0xe1ccdc,
        )
        for (target in continuations + helpers) assertTrue(target in targets, "missing ${target.toString(16)}")
    }

    @Test
    fun `calendar reload passes warmup the config instead of its cubit state`() {
        // warmup reads the day count at config+0xf. The state holds only the config at +7,
        // so passing the state reads the next heap object and syncs an endless range.
        val call = addresses.single { branch(word(it), it) == 0xd8e138 }
        assertContentEquals(hex("22b141b842801c8b423041b842801c8b427040b842801c8b"), code(call - 24, 24))
    }

    @Test
    fun `homework and exams capture the pull target from the body that is still tracked`() {
        // sliver list, data, safe area, agenda, callback and its Context. Exams goes on to the BuildContext.
        val agenda = "a9035ff8297145b829811c8b29f140b829811c8b293141b829811c8b29b140b829811c8b297141b829811c8b29f141b829811c8b"
        assertEquals(listOf(entry(0xc293a8), entry(0xd76ed4)).sorted(), find(agenda).sorted())
        assertContentEquals(hex("a9831ff8"), code(entry(0xd76ed4) + 52, 4))
        assertContentEquals(hex("293141b829811c8ba9831ef8"), code(entry(0xc293a8) + 52, 12))
        // Column, children, data, week switcher, options, callback, Context, cubit.
        val portrait = "a9835ff8e00309aa293142b829811c8b29b140b829811c8b29f140b829811c8b29f140b829811c8b" +
            "29b140b829811c8b29b140b829811c8b29f141b829811c8b293141b829811c8ba9831ef8"
        assertEquals(listOf(entry(0xd6f1c0)), find(portrait))
    }

    @Test
    fun `calendar takes the BuildContext from the finished Column`() {
        // The app reuses the slot of the build Context for its GestureDetector, so no slot can supply it.
        // Children, data, Flexible, GestureDetector, onHorizontalDragEnd, Context, BuildContext.
        val capture = "a0831ff809b040b829811c8b29f140b829811c8b29b141b829811c8b29b140b829811c8b" +
            "29b14bb829811c8b29f141b829811c8b293141b829811c8ba9031ff8"
        assertEquals(listOf(entry(0xd900b4)), find(capture))
    }

    @Test
    fun `lesson plan lists wrap both empty results and the populated list`() {
        for ((empties, list) in listOf(listOf(0xe50710, 0xe5078c) to 0xe50854, listOf(0xe521e4, 0xe52258) to 0xe521bc)) {
            val empty = entry(empties[0])
            assertEquals(empty, entry(empties[1]))
            assertContentEquals(hex("490080d2"), code(empty, 4)) // scroll view first
            // The list with always-scrollable physics, wrapped without another scroll view.
            assertContentEquals(hex("a0835ff869e74091295941b909b001b8c90080d2"), code(entry(list), 20))
            // Stage and child in the builder's arguments. Both tracked locals are dead by now.
            assertContentEquals(hex("a91300f9a00b00f9b65b3fa9"), code(entry(list) + 20, 12))
        }
    }

    @Test
    fun `landscape lesson plan finds its State through the tab controller and keeps the title`() {
        // The title waits in the scroll view's unused restorationId while -0x18 holds the callback.
        // Slivers, data, header, Column, children, data, Container, TabBar, controller, listeners,
        // the State's own listener, State, element.
        val fields = listOf(0x57, 0xf, 0xf, 0xb, 0xb, 0xf, 0xf, 0xb, 0xf, 0xf, 0xf, 0x1f, 0xf)
        val start = entry(0xb9e548)
        assertContentEquals(hex("a0835ff8a9835ef809b004b8"), code(start, 12))
        val loads = fields.indices.map { word(start + 12 + it * 8) }
        assertEquals(fields, loads.map { (it ushr 12) and 0x1ff })
        assertTrue(loads.all { (it and 0xffe00c00.toInt()) == 0xb8400000.toInt() })
        assertContentEquals(hex("a9831ef8"), code(start + 12 + fields.size * 8, 4))
    }

    @Test
    fun `range sync runs only for the screens whose reload has a dataset query`() {
        // movz x10, #0x21d0, lsl #16; movk x10, #0x2000, lsl #48; lsr x10, x10, x17; tbz w10, #0
        val load = find("0a3aa4d20a00e4f24a25d19a").single()
        assertTrue(load in entry(0xcf4e10) until entry(0xcf4e10, 1))
        assertEquals(0x36, word(load + 12) ushr 24)
        val mask = (((word(load) ushr 5) and 0xffff).toLong() shl 16) or (((word(load + 4) ushr 5) and 0xffff).toLong() shl 48)
        // Homework, Grades summary, current and subject list, Exams and Attendance week, counted from TimetableCubit.
        assertEquals(setOf(4506, 4508, 4509, 4510, 4515, 4547), (0..63).filter { mask ushr it and 1 == 1L }.map { it + 4486 }.toSet())
    }

    @Test
    fun `a pull is dropped when its snapshot left new space`() {
        // tbz w9, #3 guards both stores that follow a provider lookup.
        val guards = addresses.filter { word(it) and 0xfff8001f.toInt() == 0x36180009 }
        val dropped = guards.map { it + (((word(it) shl 13) shr 16) and -4) }
        assertEquals(2, guards.size)
        assertContentEquals(hex("e00316aae10300aa"), code(dropped.distinct().single(), 8)) // no Future to await
    }

    @Test
    fun `wrappers clear the dead slots that a borrowed stack map tracks`() {
        // stp x22, x22, [x29, #-0x30] in Exams portrait and [x29, #-0x20] in Calendar.
        assertEquals(entry(0xd6f1c0) + 76, find("b65b3da9").single())
        assertEquals(entry(0xd900b4) + 64, find("b65b3ea9").single())
        // Homework's empty list overwrites -8 before its first allocation.
        assertContentEquals(hex("a1831ff8"), code(entry(0xe3443c), 4))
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
        for (pc in listOf(0xcf4e0c, 0xcf4e20)) assertEquals(0x12882e4, branch(patched.word(pc), pc))
    }
}
