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
        0xc67e14 to "eba8f597",
        0xc67e18 to "a0031ff8",
        0xc8babc to "a1835ff8",
        0xc8bac4 to "ef031daa",
        0xcca570 to "22f002b84edcef97a1035ff8",
        0xccafd0 to "22f002b8b6d9ef97a1835ff8",
        0xccbd14 to "22f002b865d6ef97a1835ff8",
        0xce39fc to "820080d2",
        0xce3b5c to "99b9f397",
        0xcf1948 to "1e82f397",
        0xcf194c to "a0831ef8",
        0xcf1960 to "62f74091",
        0xb2adf0 to "a1035ff8",
        0xb2ae88 to "a1035ff808000094",
        0xd68f88 to "a0035ff8",
        0xd70c2c to "a3035ff8",
        0xd70d7c to "1185f197",
        0xd77efc to "e20300aa",
        0xd78918 to "61f74091",
        0xd78a88 to "ce65f197",
        0xd8fa40 to "11000094",
        0xd8fa44 to "e10300aa",
        0xd8fa50 to "e00316aa",
        0xd91734 to "7f000094",
        0xd91738 to "e10300aa",
        0xd91868 to "e20300aa",
        0xd91904 to "ef031daa",
        0xd91f7c to "272a1494",
        0xd92000 to "a3835df8",
        0xd9205c to "6840f197",
        0xd92060 to "e00316aa",
        0xdc9de0 to "e10300aa",
        0xdc9df8 to "ef031daa",
        0xdc9e18 to "a1835ff8",
        0xdc9e20 to "ef031daa",
        0xdd0e80 to "a1835ff8",
        0xdd0ed8 to "ef031daa",
        0xdd1e4c to "a1835ff8",
        0xdd1ea4 to "ef031daa",
        0xdd3150 to "a1835ff8",
        0xdd31a8 to "ef031daa",
        0xdd86bc to "e10300aa",
        0xdd871c to "ef031daa",
        0xdd8a5c to "61f76bf9",
        0xdd8a94 to "ef031daa",
        0xdd9578 to "e10300aa",
        0xdd9594 to "ef031daa",
        0xdd95d8 to "a0835ff8",
        0xe1b910 to "61df4091",
        0xe1f704 to "afcaee97",
        0xe1f708 to "a0831ef8",
        0xe36274 to "e00301aa",
        0xe362bc to "d11df797",
        0xe362c0 to "210080d2",
        0xe466fc to "410080d2",
        0xe469f0 to "e00301aa",
        0xe46a2c to "a0835ff8",
        0xe525a8 to "ef031daa",
        0xe52624 to "ef031daa",
        0xe526d0 to "e10300aa",
        0xe526ec to "a0835ff8",
        0xe54038 to "e10300aa",
        0xe54054 to "a0835ff8",
        0xe5407c to "ef031daa",
        0xe540f0 to "ef031daa",
        0xf529d4 to "e00316aa",
        0xf52a1c to "61000054",
        0xf52a28 to "e00316aa",
    )

    @Test
    fun `school hooks displace only the expected instructions and enter the payload`() {
        assertEquals(originals.size, SchoolRefreshEdits.edits.size)
        // A call keeps the mapped return address of the one it replaces.
        val calls = setOf(0xd8fa40, 0xd91f7c, 0xd9205c)
        for ((pc, original) in originals) {
            val edit = hook(pc)
            assertEquals(32, edit.offset)
            assertEquals(64, edit.pattern.bytes.size)
            assertContentEquals(hex(original), edit.before, edit.name)
            when (pc) {
                0xf52a1c -> assertEquals(0x540001e1, edit.bytes.word(0)) // b.ne to the epilogue at 0xf52a58
                else -> for (offset in edit.bytes.indices step 4) {
                    val word = edit.bytes.word(offset)
                    val target = branch(word, pc + offset)
                    assertEquals(if (offset == 4 || pc in calls) 37 else 5, word ushr 26, edit.name)
                    if (offset == 4 && pc != 0xb2ae88) {
                        assertEquals(0x8c16ac, target) // original Scaffold call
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
            0xcca578, 0xccafd8, 0xccbd1c, 0xdd0e80, 0xdd1e4c, 0xdd3150,
            0xdc9de0, 0xdc9e18, 0xc8babc, 0xdd86bc, 0xdd8a5c, 0xdd9578, 0xcf194c,
            0xd77efc, 0xe1f708, 0xe43ab0, 0xe466fc, 0xe46a2c,
            0xe362c0, 0xd78918, 0xd70c2c, 0xce39fc,
            0xd8fa44, 0xd8fa50, 0xd92048, 0xd91738, 0xd91868,
            0xc67e18, 0xe526d0, 0xe54038, 0xb2ae88,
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
        val dispatch = entry(0xb2ae88, 1)
        val stale = dispatch - 4
        assertEquals(0xb2ae9c, branch(word(stale), stale))
        assertEquals(0xb2ae8c, branch(word(stale - 4), stale - 4))
        val guards = (entry(0xb2ae88) until stale step 4).mapNotNull { pc ->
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
                0xf529ec, 0xf52988, 0xdc8cd8, 0xd744e0, 0xd73860, 0xd71f04, 0xe1e624,
                0xc56870, 0xd79f04, 0xb2aeac, 0xd70f14, 0xd8f978,
                0xaf2c2c, 0xaf4080,
            ),
            reloads,
        )
    }

    @Test
    fun `wrappers resume at the original continuations and reach their allocators`() {
        val targets = branches().toSet()
        val continuations = listOf(
            0xcca57c, 0xccafdc, 0xccbd20, 0xdd0e84, 0xdd1e50, 0xdd3154, 0xdc9de4, 0xdc9e1c, 0xd68f8c,
            0xc8bac0, 0xdd86c0, 0xdd8a60, 0xdd957c, 0xdd95dc, 0xcf1950, 0xcf1968,
            0xd77f00, 0xe46700, 0xe1f70c, 0xe1b914,
            0xe362c4, 0xd78a8c, 0xd7891c, 0xd70c30, 0xd70d80, 0xce3b60, 0xce3a00,
            0xd8fa48, 0xd8fa54, 0xd92004, 0xd92064, 0xd9173c, 0xd9186c,
            0xc67e1c, 0xe526d4, 0xe5403c,
        )
        // Scroll view, Context, closure, indicator, Screen, Scaffold, Expanded and array barrier.
        // Then the Calendar's warmup span and its await, both sync kinds, options and async return.
        // The lesson plan reuses the Calendar's range sync and awaits it itself.
        // The other school screens ask for their own dataset: domain lookup and six queries.
        val helpers = listOf(
            0xc34884, 0x129c818, 0x129cbf8, 0xc588f0, 0x9d21c0, 0x8c16ac, 0xbfda00, 0x129dc0c,
            0xd8fa84, 0xd8fa4c, 0x8791c8, 0x9e21fc, 0x87b21c, 0x128861c,
            0xd91f48, 0x128887c,
            0x9e6f98, 0x9e3840, 0xd7a108, 0xd710b0, 0xd76438, 0xd73d98, 0xe1eb20,
        )
        for (target in continuations + helpers) assertTrue(target in targets, "missing ${target.toString(16)}")
    }

    @Test
    fun `calendar reload passes warmup the config instead of its cubit state`() {
        // warmup reads the day count at config+0xf. The state holds only the config at +7,
        // so passing the state reads the next heap object and syncs an endless range.
        val call = addresses.single { branch(word(it), it) == 0xd8f978 }
        assertContentEquals(hex("22b141b842801c8b423041b842801c8b427040b842801c8b"), code(call - 24, 24))
    }

    @Test
    fun `homework and exams capture the pull target from the body that is still tracked`() {
        // sliver list, data, safe area, agenda, callback and its Context. Exams goes on to the BuildContext.
        val agenda = "a9035ff8297145b829811c8b29f140b829811c8b293141b829811c8b29b140b829811c8b297141b829811c8b29f141b829811c8b"
        assertEquals(listOf(entry(0xce3b5c), entry(0xd78a88)).sorted(), find(agenda).sorted())
        assertContentEquals(hex("a9831ff8"), code(entry(0xd78a88) + 52, 4))
        assertContentEquals(hex("293141b829811c8ba9831ef8"), code(entry(0xce3b5c) + 52, 12))
        // Column, children, data, week switcher, options, callback, Context, cubit.
        val portrait = "a9835ff8e00309aa293142b829811c8b29b140b829811c8b29f140b829811c8b29f140b829811c8b" +
            "29b140b829811c8b29b140b829811c8b29f141b829811c8b293141b829811c8ba9831ef8"
        assertEquals(listOf(entry(0xd70d7c)), find(portrait))
    }

    @Test
    fun `calendar takes the BuildContext from the finished Column`() {
        // The app reuses the slot of the build Context for its GestureDetector, so no slot can supply it.
        // Children, data, Flexible, GestureDetector, onHorizontalDragEnd, Context, BuildContext.
        val capture = "a0831ff809b040b829811c8b29f140b829811c8b29b141b829811c8b29b140b829811c8b" +
            "29b14bb829811c8b29f141b829811c8b293141b829811c8ba9031ff8"
        assertEquals(listOf(entry(0xd91904)), find(capture))
    }

    @Test
    fun `lesson plan lists wrap both empty results and the populated list`() {
        for ((empties, list) in listOf(listOf(0xe525a8, 0xe52624) to 0xe526ec, listOf(0xe5407c, 0xe540f0) to 0xe54054)) {
            val empty = entry(empties[0])
            assertEquals(empty, entry(empties[1]))
            assertContentEquals(hex("490080d2"), code(empty, 4)) // scroll view first
            // The list with always-scrollable physics, wrapped without another scroll view.
            assertContentEquals(hex("a0835ff869e74091298141b909b001b8c90080d2"), code(entry(list), 20))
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
        val start = entry(0xc67e14)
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
        assertTrue(load in entry(0xb2ae88) until entry(0xb2ae88, 1))
        assertEquals(0x36, word(load + 12) ushr 24)
        val mask = (((word(load) ushr 5) and 0xffff).toLong() shl 16) or (((word(load + 4) ushr 5) and 0xffff).toLong() shl 48)
        // Homework, Grades summary, current and subject list, Exams and Attendance week, counted from TimetableCubit.
        assertEquals(setOf(4504, 4506, 4507, 4508, 4513, 4545), (0..63).filter { mask ushr it and 1 == 1L }.map { it + 4484 }.toSet())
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
        assertEquals(entry(0xd70d7c) + 76, find("b65b3da9").single())
        assertEquals(entry(0xd91904) + 64, find("b65b3ea9").single())
        // Homework's empty list overwrites -8 before its first allocation.
        assertContentEquals(hex("a1831ff8"), code(entry(0xe36274), 4))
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
        assertContentEquals(hex("d0c20091"), patched.copyOfRange(0xf529b8, 0xf529bc))
        for (range in listOf(0xb2adf4 until 0xb2ae88, 0xb2ae90 until 0xb2aea4)) {
            assertContentEquals(original.sliceArray(range), patched.sliceArray(range))
        }
        for (pc in listOf(0xb2ae84, 0xb2ae98)) assertEquals(0x128887c, branch(patched.word(pc), pc))
    }
}
