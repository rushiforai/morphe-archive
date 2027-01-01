// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.io.RandomAccessFile

/**
 * Only the ARM64 Flutter UI builders in the two profiled releases. The shared library
 * is extracted from the input APK. No executable, Flutter plugin or overlay is shipped.
 * Addresses are file offsets, words are A64 instructions in normal disassembler order.
 * Keep the pool, Dart object layout, allocation call sites and size of .text unchanged.
 */
internal object BotslabUi {
    private data class Edit(val offset: Int, val original: Int, val replacement: Int)

    private fun RandomAccessFile.profile(): Map<String, String> {
        seek(0)
        if (length() < 0x1e8 || readInt() != 0x7f454c46 || readUnsignedShort() != 0x0201)
            throw PatchException("Botslab requires a 64-bit little-endian libapp.so")
        seek(18)
        if (readUnsignedShort() != 0xb700) throw PatchException("Botslab UI requires ARM64")
        // Both inputs place the 16-byte GNU build ID in the first PT_NOTE at 0x1c8.
        seek(0x1d8)
        val id = ByteArray(16).also { readFully(it) }.joinToString("") {
            (it.toInt() and 255).toString(16).padStart(2, '0')
        }
        return when {
            id == "369f5a6f2833224e4822a5e27f29fe64" && length() == 80610208L -> v232
            id == "369f5a6f808d7a844822a5e20fa3997c" && length() == 82052000L -> v300
            else -> throw PatchException("Unknown Botslab Flutter build $id. Use ARM64 2.32.0 or 3.0.0.")
        }
    }

    fun apply(file: File, feature: String) {
        if (!file.isFile || file.length() == 0L) {
            throw PatchException("Missing libapp.so. Merge the Botslab base APK and arm64-v8a split before patching.")
        }
        RandomAccessFile(file, "rw").use { so ->
            val table = so.profile()
            val entries = table.getValue(feature).trim().lines().map { line ->
                val (at, old, new) = line.trim().split(' ')
                Edit(at.toInt(16), old.toLong(16).toInt(), new.toLong(16).toInt())
            }
            // Preflight the entire feature before writing anything. The row filter is shared.
            // Its two opt-in branch slots may already be active when reapplying a patch.
            val active = if (feature == "ROW_LOOP") listOf("ORDERS", "OFFERS").associate {
                val (at, _, new) = table.getValue(it).trim().split(' ')
                at.toInt(16) to new.toLong(16).toInt()
            } else emptyMap()
            val pending = entries.filter { edit ->
                so.seek(edit.offset.toLong())
                val actual = Integer.reverseBytes(so.readInt())
                when {
                    actual == edit.replacement || actual == active[edit.offset] -> false
                    actual == edit.original -> true
                    else -> throw PatchException("Unexpected Botslab $feature instruction at 0x${edit.offset.toString(16)}")
                }
            }
            for (edit in pending) {
                so.seek(edit.offset.toLong())
                so.writeInt(Integer.reverseBytes(edit.replacement))
            }
        }
    }

    // SINGLE_TAB uses the original empty bar return when the tagged length is <= 2.
    // STORE skips all three store constructors, including the DynamicH5 tabMall variant.
    // SHIELD skips _AdTagView and its spacer while keeping the list length in x5 for
    // SystemMessageIcon. INBOX uses the native no-envelope path. Neither touches Add.
    // BANNERS keeps drawer slivers 0,1,6,7,8,9, moving all four tail stores down 16 bytes.
    // REMINDERS consumes the asynchronous preferences as usual, then selects false
    // for the four display flags in both consumers. No writes to membership data.
    // CAMERA and DOORBELL retain SliverToBoxAdapter with a zero-size child. A Box
    // cannot replace a Sliver. On 3.0 the "Get" pill takes the empty path, "My" stays.
    //
    // LIVE_BANNERS uses the same sliver rule for alarm lists. Only box builders
    // consisting of ad widgets and their wrappers return the pooled SizedBox directly.
    // FLOATING targets AdFloatingWindowWidget builders. RECORDER replaces just the
    // last Stack child in three layouts, keeping playback and the other controls.
    // PROFILE_BANNERS covers the image, hyperlink and guide in the classic profile.
    //
    // ROW_LOOP filters tagList, itemList and thirdList at the same point, immediately
    // before _DrawerListItem allocation. Reuse the three former isEmpty blocks as a
    // leaf predicate. No new Dart/GC calls. x0 is the model, field 27 its compressed
    // id. Check tagged length and compare all 8 or 16 bytes against the constant pool
    // strings used by _DrawerIcon (my_order / activity_service). Both branches start
    // disabled. A hit restores the input index and resumes at the loop increment
    // (+156). A miss restores the original spill and returns to allocation.
    // The loop index fits a Smi for Dart's fixed/growable arrays. Use the former Mint
    // fallback to test the output count and return shrink before padding an empty card.
    // Format per line is offset, required original word, replacement word.
    private val v232 = mapOf(
        "SINGLE_TAB" to """
            3a165a0 350000a1 7100083f
            3a165a4 f9633760 54000088
            3a165a8 aa1d03ef f9633760
            3a165ac a8c179fd 140000b1
        """,
        "STORE" to """
            3a12aa4 f85f83a0 140002de
        """,
        "SUPPORT" to """
            3a13da0 37201761 140000bb
        """,
        "ACTIVITY" to """
            3a11fd8 37202021 14000101
        """,
        "SECURE_TAB" to """
            3a123e4 36201dc0 140000ee
        """,
        "INTELLIGENCE" to """
            3a127a8 362017c2 140000be
        """,
        "SHIELD" to """
            3a03b60 372001a1 f85c03a4
            3a03b64 aa0203e1 d2800025
            3a03b68 978f9a70 f81a03a5
            3a03b6c f85e83a2 14000023
        """,
        "INBOX" to """
            3a03c00 372002c1 14000016
        """,
        "BANNERS" to """
            3a425f8 d2800282 d2800182
            3a4261c 94000066 1400001b
            3a42690 b8027010 b8017010
            3a4269c b802b010 b801b010
            3a426a8 b802f010 b801f010
            3a426b4 b8033010 b8023010
            3a426d0 d2800280 d2800180
        """,
        "REMINDERS" to """
            1e9e988 54000061 d503201f
            1e9e98c 910082c1 9100c2c1
            1e9e9bc 54000061 d503201f
            1e9e9c0 910082c1 9100c2c1
            1e9e9f0 54000041 d503201f
            1e9e9f4 910082c0 9100c2c0
            1e9ecac 54000041 d503201f
            1e9ecb0 910082c0 9100c2c0
            21dce20 54000041 d503201f
            21dce64 54000041 d503201f
            21dcea8 54000041 d503201f
            21dcf48 54000041 d503201f
            33502b8 37200d60 1400006b
        """,
        "HOME_ADS" to """
            25659b0 54000580 1400002c
            2567adc 37200140 1400003a
            3a063ac a9bf79fd f9633760
            3a063b0 aa0f03fd d65f03c0
        """,
        "HOMEBASE" to """
            2c961e8 37200040 14000002
        """,
        "CAMERA" to """
            36fa750 37200421 f9633760
            36fa754 f85f83a0 f81f03a0
            36fa758 f9459361 14000048
            36fa984 a9bf79fd f9633760
            36fa988 aa0f03fd d65f03c0
        """,
        "DOORBELL" to """
            2a66700 b84db081 f9633760
            2a66704 8b1c8021 f81a03a0
            2a66708 37200401 14000069
        """,
        "LIVE_BANNERS" to """
            3433ae0 a9bf79fd f9633760
            3433ae4 aa0f03fd d65f03c0
            3433cfc a9bf79fd f9633760
            3433d00 aa0f03fd d65f03c0
            3444bec a9bf79fd f9633760
            3444bf0 aa0f03fd d65f03c0
            34605a8 a9bf79fd f9633760
            34605ac aa0f03fd d65f03c0
            3474884 a9bf79fd f9633760
            3474888 aa0f03fd d65f03c0
            3474b88 37200381 f9633760
            3474b8c f85f83a0 f81f03a0
            3474b90 b8407005 14000039
        """,
        "FLOATING" to """
            3521584 a9bf79fd f9633760
            3521588 aa0f03fd d65f03c0
            3896360 a9bf79fd f9633760
            3896364 aa0f03fd d65f03c0
            39152c8 a9bf79fd f9633760
            39152cc aa0f03fd d65f03c0
            3969188 a9bf79fd f9633760
            396918c aa0f03fd d65f03c0
        """,
        "RECORDER" to """
            2ab88b4 9400002e f9633760
            2ab88b8 aa0003e3 f81f03a0
            2ab88bc f85f83a0 14000005
            2bc3c44 97fbd34a f9633760
            2bc3c48 aa0003e3 f81c83a0
            2bc3c4c f85d83a0 14000005
            2be55d0 97fb4ce7 f9633760
            2be55d4 aa0003e3 f81c83a0
            2be55d8 f85f03a0 14000005
        """,
        "PROFILE_BANNERS" to """
            3a461b8 a9bf79fd f9633760
            3a461bc aa0f03fd d65f03c0
            3a47504 a9bf79fd f9633760
            3a47508 aa0f03fd d65f03c0
            3a47540 a9bf79fd f9633760
            3a47544 aa0f03fd d65f03c0
        """,
        "ROW_LOOP" to """
            3a4307c b8423041 1400000e
            3a43080 8b1c8021 f81e03a0
            3a43084 f85ff020 b841b001
            3a43088 d34c7c00 8b1c8021
            3a4308c d29f8c71 f8407022
            3a43090 f2a00051 f100405f
            3a43094 8b11001e d503201f
            3a43098 f87e7abe f100805f
            3a4309c d63f03c0 d503201f
            3a430a0 372000a0 d65f03c0
            3a4311c eb01005f f85e83a3
            3a43120 540007ca eb01005f
            3a43124 f85e83a3 540000ca
            3a43138 eb80045f 14000004
            3a4313c 54000060 b840b061
            3a43140 944a4757 34fffb21
            3a43144 f8007002 14000035
            3a4316c f81e03a0 97ffffc5
            3a4332c b8427041 1400000e
            3a43330 8b1c8021 91407b70
            3a43334 f85ff020 f945aa10
            3a43338 d34c7c00 f840f023
            3a4333c d29f8c71 f840f204
            3a43340 f2a00051 eb04007f
            3a43344 8b11001e 54ffeae1
            3a43348 f87e7abe f85f03a4
            3a4334c d63f03c0 910273de
            3a43350 372000a0 d65f03c0
            3a433cc eb01005f f85e83a3
            3a433d0 540007ca eb01005f
            3a433d4 f85e83a3 540000ca
            3a433e8 eb80045f 14000004
            3a433ec 54000060 b840b061
            3a433f0 944a46ab 34fffb21
            3a433f4 f8007002 14000035
            3a4341c f81e03a0 97ffff19
            3a435c4 b842b041 1400000e
            3a435c8 8b1c8021 9148fb70
            3a435cc f85ff020 f942da10
            3a435d0 d34c7c00 f8417023
            3a435d4 d29f8c71 f8417204
            3a435d8 f2a00051 eb04007f
            3a435dc 8b11001e 54ffd621
            3a435e0 f87e7abe 17ffff56
            3a43664 eb01005f f85e83a3
            3a43668 540007ca eb01005f
            3a4366c f85e83a3 540000ca
            3a43680 eb80045f 14000004
            3a43684 54000060 b840b061
            3a43688 944a4605 34fffb21
            3a4368c f8007002 14000035
            3a436b4 f81e03a0 97fffe73
        """,
        "ORDERS" to """
            3a43094 d503201f 540014e0
        """,
        "OFFERS" to """
            3a4309c d503201f 54002960
        """,
    )
    private val v300 = mapOf(
        "SINGLE_TAB" to """
            47ace78 350000a1 7100083f
            47ace7c f9633760 54000088
            47ace80 aa1d03ef f9633760
            47ace84 a8c179fd 140000b1
        """,
        "STORE" to """
            47a53e4 f85f83a0 140002e4
        """,
        "SUPPORT" to """
            47a6710 37201761 140000bb
        """,
        "ACTIVITY" to """
            47a4918 37202021 14000101
        """,
        "SECURE_TAB" to """
            47a4d24 37201dc0 140000ee
        """,
        "INTELLIGENCE" to """
            47a50e8 372017c1 140000be
        """,
        "SHIELD" to """
            479846c 372001a1 f85c03a4
            4798470 aa0203e1 d2800025
            4798474 975b4839 f81a03a5
            4798478 f85e83a2 14000023
        """,
        "INBOX" to """
            479850c 372002c1 14000016
        """,
        "BANNERS" to """
            47de7f8 d2800282 d2800182
            47de81c 94000066 1400001b
            47de890 b8027010 b8017010
            47de89c b802b010 b801b010
            47de8a8 b802f010 b801f010
            47de8b4 b8033010 b8023010
            47de8d0 d2800280 d2800180
        """,
        "REMINDERS" to """
            2263308 54000061 d503201f
            226330c 910082c1 9100c2c1
            226333c 54000061 d503201f
            2263340 910082c1 9100c2c1
            2263370 54000041 d503201f
            2263374 910082c0 9100c2c0
            2263570 54000041 d503201f
            2263574 910082c0 9100c2c0
            2265088 54000041 d503201f
            22650cc 54000041 d503201f
            2265110 54000041 d503201f
            22651b0 54000041 d503201f
            40d4fec 37200d60 1400006b
        """,
        "HOME_ADS" to """
            33c02b0 54000580 1400002c
            33c23dc 37200140 1400003a
            479aeb0 a9bf79fd f9633760
            479aeb4 aa0f03fd d65f03c0
        """,
        "HOMEBASE" to """
            3b0fa70 37200040 14000002
        """,
        "CAMERA" to """
            37ad8ac 372001a2 3727ff02
            448651c 37200421 f9633760
            4486520 f85f83a0 f81f03a0
            4486524 f9459361 14000048
            4486750 a9bf79fd f9633760
            4486754 aa0f03fd d65f03c0
        """,
        "DOORBELL" to """
            38de9d0 b84db081 f9633760
            38de9d4 8b1c8021 f81a03a0
            38de9d8 37200401 14000069
        """,
        "LIVE_BANNERS" to """
            41bb69c a9bf79fd f9633760
            41bb6a0 aa0f03fd d65f03c0
            41bb8b8 a9bf79fd f9633760
            41bb8bc aa0f03fd d65f03c0
            41ccf00 a9bf79fd f9633760
            41ccf04 aa0f03fd d65f03c0
            41e95f4 a9bf79fd f9633760
            41e95f8 aa0f03fd d65f03c0
            41fd940 a9bf79fd f9633760
            41fd944 aa0f03fd d65f03c0
            41fdc44 37200381 f9633760
            41fdc48 f85f83a0 f81f03a0
            41fdc4c b8407005 14000042
        """,
        "FLOATING" to """
            42ab944 a9bf79fd f9633760
            42ab948 aa0f03fd d65f03c0
            462540c a9bf79fd f9633760
            4625410 aa0f03fd d65f03c0
            46a4418 a9bf79fd f9633760
            46a441c aa0f03fd d65f03c0
            46fb45c a9bf79fd f9633760
            46fb460 aa0f03fd d65f03c0
        """,
        "RECORDER" to """
            39306dc 9400002e f9633760
            39306e0 aa0003e3 f81f03a0
            39306e4 f85f83a0 14000005
            3a389e4 97fbdf6c f9633760
            3a389e8 aa0003e3 f81c83a0
            3a389ec f85d83a0 14000005
            3a59ae0 97fb5b2d f9633760
            3a59ae4 aa0003e3 f81c83a0
            3a59ae8 f85f03a0 14000005
        """,
        "PROFILE_BANNERS" to """
            47e23b8 a9bf79fd f9633760
            47e23bc aa0f03fd d65f03c0
            47e3704 a9bf79fd f9633760
            47e3708 aa0f03fd d65f03c0
            47e3740 a9bf79fd f9633760
            47e3744 aa0f03fd d65f03c0
        """,
        "ROW_LOOP" to """
            47df27c b8423041 1400000e
            47df280 8b1c8021 f81e03a0
            47df284 f85ff020 b841b001
            47df288 d34c7c00 8b1c8021
            47df28c d2807c11 f8407022
            47df290 f2a00071 f100405f
            47df294 8b11001e d503201f
            47df298 f87e7abe f100805f
            47df29c d63f03c0 d503201f
            47df2a0 372000a0 d65f03c0
            47df31c eb01005f f85e83a3
            47df320 540007ca eb01005f
            47df324 f85e83a3 540000ca
            47df338 eb80045f 14000004
            47df33c 54000060 b840b061
            47df340 9419362a 34fffb21
            47df344 f8007002 14000035
            47df36c f81e03a0 97ffffc5
            47df52c b8427041 1400000e
            47df530 8b1c8021 91407b70
            47df534 f85ff020 f946ce10
            47df538 d34c7c00 f840f023
            47df53c d2807c11 f840f204
            47df540 f2a00071 eb04007f
            47df544 8b11001e 54ffeae1
            47df548 f87e7abe f85f03a4
            47df54c d63f03c0 910273de
            47df550 372000a0 d65f03c0
            47df5cc eb01005f f85e83a3
            47df5d0 540007ca eb01005f
            47df5d4 f85e83a3 540000ca
            47df5e8 eb80045f 14000004
            47df5ec 54000060 b840b061
            47df5f0 9419357e 34fffb21
            47df5f4 f8007002 14000035
            47df61c f81e03a0 97ffff19
            47df7c4 b842b041 1400000e
            47df7c8 8b1c8021 91491f70
            47df7cc f85ff020 f9447210
            47df7d0 d34c7c00 f8417023
            47df7d4 d2807c11 f8417204
            47df7d8 f2a00071 eb04007f
            47df7dc 8b11001e 54ffd621
            47df7e0 f87e7abe 17ffff56
            47df864 eb01005f f85e83a3
            47df868 540007ca eb01005f
            47df86c f85e83a3 540000ca
            47df880 eb80045f 14000004
            47df884 54000060 b840b061
            47df888 941934d8 34fffb21
            47df88c f8007002 14000035
            47df8b4 f81e03a0 97fffe73
        """,
        "ORDERS" to """
            47df294 d503201f 540014e0
        """,
        "OFFERS" to """
            47df29c d503201f 54002960
        """,
    )
}
