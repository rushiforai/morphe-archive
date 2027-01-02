// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.io.RandomAccessFile

/** Resolve every address against the original ELF before any selected builder changes. */
internal object BotslabUi {
    private data class Edit(val offset: Int, val original: Int, val replacement: Int)

    fun discover(file: File): Map<String, String> {
        if (!file.isFile || file.length() == 0L)
            throw PatchException("Merge the Botslab base APK and ARM64 split before patching.")
        if (!Botslab300.matches(file))
            throw PatchException("Use the original Botslab 3.0.0 ARM64 build. This Flutter snapshot is unsupported.")
        val plan = BotslabResolver.discover(file, arrayOf(windows300), listOf(v300)).toMutableMap()
        Botslab300.extend(plan)
        return plan
    }

    fun apply(file: File, recipe: String, feature: String) {
        val entries = recipe.trim().lines().map { line ->
            val (at, old, new) = line.trim().split(' ')
            Edit(at.toInt(16), old.toLong(16).toInt(), new.toLong(16).toInt())
        }
        RandomAccessFile(file, "rw").use { so ->
            for (edit in entries) {
                so.seek(edit.offset.toLong())
                if (Integer.reverseBytes(so.readInt()) != edit.original)
                    throw PatchException("Conflicting Botslab $feature edit at 0x${edit.offset.toString(16)}")
            }
            for (edit in entries) {
                so.seek(edit.offset.toLong())
                so.writeInt(Integer.reverseBytes(edit.replacement))
            }
        }
    }

    // key, reference coordinate, leading bytes, number of instructions, two lookup
    // words and a 64-bit fingerprint over the entire normalized instruction window.
    // Coordinates below measure relative distances, never absolute write addresses.
    private val windows232 = """
        SINGLE_TAB 3a165a0 64 208 a90041e0 f9400364 25100518465bd1b2
        STORE 3a12aa4 64 762 8b1c8021 f84003a0 1e906a009f104531
        SUPPORT 3a13da0 64 215 f84003a0 8b030839 c0b6252a56b1f426
        ACTIVITY 3a11fd8 64 285 f84003a1 94000000 abf897b399aa9899
        SECURE_TAB 3a123e4 64 266 b8400061 8b1c8021 e92d25910c35aa3e
        INTELLIGENCE 3a127a8 64 218 aa0003e1 f84003a0 e5763c3e9c211be3
        SHIELD 3a03b60 64 66 aa0003e2 aa1603e1 e8bbb40231f5103f
        INBOX 3a03c00 64 50 91000465 f80003a5 de9908344a90c13d
        BANNERS 3a425f8 64 102 a9bf79fd aa0f03fd d2d88bcf03c2d7cd
        REMINDERS 1e9e988 64 75 f9400360 94000000 a1fdf9fae8b42a65
        REMINDERS 1e9ecac 64 49 f80003a1 f9400350 dcee0d27a0457c8a
        REMINDERS 21dce20 64 122 91400370 f9400210 7e5d65fbf1897994
        REMINDERS 33502b8 64 135 b8000020 aa0103e2 f2a9f8ffcdaccc2d
        HOME_ADS 25659b0 64 72 8b1c8021 f80003a1 ee5e2289a75f3564
        HOME_ADS 2567adc 64 86 b8400004 8b1c8084 53a48eae5039e30f
        HOME_ADS 3a063ac 64 49 b8000001 910082c1 3553f305477d809b
        HOMEBASE 2c961e8 64 48 f9400364 94000000 ad24e05f6fe8bde8
        CAMERA 36fa750 64 102 54000c09 d2800041 23aaecd4f4ac874
        CAMERA 36fa984 64 49 f84003a0 b8400001 e404d1aba377c539
        DOORBELL 2a66700 64 135 f84003a2 b8400040 4b0fce20ebcb41dd
        LIVE_BANNERS 3433ae0 64 49 b8000020 385ff030 98e9500bb10e941e
        LIVE_BANNERS 3433cfc 64 49 f84003a0 b8400001 5434e89cffee1cd7
        LIVE_BANNERS 3444bec 64 49 94000000 acc109e1 e63f40e09e2212a3
        LIVE_BANNERS 34605a8 64 49 f84003a1 b8000001 ded6993af9d93608
        LIVE_BANNERS 3474884 64 49 94000000 aa0003e1 2c7df4105a2fc685
        LIVE_BANNERS 3474b88 64 87 f84003b0 9140037e b68b1c43fdada5a7
        FLOATING 3521584 64 49 a8c179fd d65f03c0 fc2afdda10fcf966
        FLOATING 3896360 64 49 94000000 aa0003e1 6cb03903ca234338
        FLOATING 39152c8 64 49 b8000001 91400361 6fb8ad7f116d73be
        FLOATING 3969188 64 49 f9400000 b8000020 33059accb1177b0f
        RECORDER 2ab88b4 384 130 94000000 91400371 86b3ee26345a2ae
        RECORDER 2bc3c44 384 130 91400363 f9400063 8954b4ccf0cc3837
        RECORDER 2be55d0 384 130 f84003a0 f80003a1 7a6151e819a6358c
        PROFILE_BANNERS 3a461b8 64 49 91400370 f9400210 4c2013ed1d990b4b
        PROFILE_BANNERS 3a47504 64 64 9140037e f94003de 747f7de3bb3cc042
        ROW_LOOP 3a4307c 64 469 d65f03c0 94000000 c7f45c2732c5e4d0
        CLASSIC 2d20a94 32 70 aa0303e0 aa0203e3 85b2557a033b773a
        MODERN 2d469e4 32 66 385ff030 385ff011 eee9ccf48000b8da
        TAPS 2d22838 0 112 a9bf79fd aa0f03fd 10f0423a1db93780
        CHANNEL 2ceb6fc 0 25 a9bf79fd aa0f03fd 7db1a3fed54270e7
        ICONS 3a44590 216 103 a8c179fd d65f03c0 e67b3f5853fcaeff
    """.trimIndent()

    private val windows300 = """
        SINGLE_TAB 47ace78 64 208 a90041e0 f9400364 25100518465bd1b2
        STORE 47a53e4 64 768 8b1c8021 f84003a0 a7ef49bf8e536116
        SUPPORT 47a6710 64 215 f84003a0 8b030839 c0b6252a56b1f426
        ACTIVITY 47a4918 64 285 f84003a1 94000000 9e7dc08f1ca76719
        SECURE_TAB 47a4d24 64 266 b8400061 8b1c8021 31064521afa4f83f
        INTELLIGENCE 47a50e8 64 218 aa0003e1 f84003a0 e6bae6f524470523
        SHIELD 479846c 64 66 aa0003e2 aa1603e1 e8bbb40231f5103f
        INBOX 479850c 64 50 91000465 f80003a5 de9908344a90c13d
        BANNERS 47de7f8 64 102 a9bf79fd aa0f03fd d2d88bcf03c2d7cd
        REMINDERS 2263308 64 203 f9400360 94000000 a84a52a05be2202d
        REMINDERS 2265088 64 122 91400370 f9400210 7e5d65fbf1897994
        REMINDERS 40d4fec 64 135 b8000020 aa0103e2 f2a9f8ffcdaccc2d
        HOME_ADS 33c02b0 64 72 8b1c8021 f80003a1 ee5e2289a75f3564
        HOME_ADS 33c23dc 64 86 b8400004 8b1c8084 53a48eae5039e30f
        HOME_ADS 479aeb0 64 49 b8000001 910082c1 996b754b12be89b
        HOMEBASE 3b0fa70 64 48 f9400364 94000000 ad24e05f6fe8bde8
        CAMERA 37ad8ac 64 48 f84000a0 d34c7c00 4922b9d3893b65d8
        CAMERA 448651c 64 102 54000c09 d2800041 23aaecd4f4ac874
        CAMERA 4486750 64 49 f84003a0 b8400001 e404d1aba377c539
        DOORBELL 38de9d0 64 135 f84003a2 b8400040 4b0fce20ebcb41dd
        LIVE_BANNERS 41bb69c 64 49 b8000020 385ff030 98d4cb4e6d54481e
        LIVE_BANNERS 41bb8b8 64 49 f84003a0 b8400001 5434e89cffee1cd7
        LIVE_BANNERS 41ccf00 64 49 94000000 acc109e1 70452ba86b68882
        LIVE_BANNERS 41e95f4 64 49 f84003a1 b8000001 a31f0fd447232dc8
        LIVE_BANNERS 41fd940 64 49 94000000 aa0003e1 2c696f5316757a85
        LIVE_BANNERS 41fdc44 64 96 f84003b0 9140037e bbe5831fd8341c95
        FLOATING 42ab944 64 49 a8c179fd d65f03c0 fc2afdda10fcf966
        FLOATING 462540c 64 49 94000000 aa0003e1 6cb03903ca234338
        FLOATING 46a4418 64 49 b8000001 91400361 6fb8ad7f116d73be
        FLOATING 46fb45c 64 49 f9400000 b8000020 33059accb1177b0f
        RECORDER 39306dc 384 130 94000000 91400371 86b3ee26345a2ae
        RECORDER 3a389e4 384 130 91400363 f9400063 8954b4ccf0cc3837
        RECORDER 3a59ae0 384 130 f84003a0 f80003a1 7a6151e819a6358c
        PROFILE_BANNERS 47e23b8 64 49 91400370 f9400210 4c2013ed1d990b4b
        PROFILE_BANNERS 47e3704 64 64 9140037e f94003de 747f7de3bb3cc042
        ROW_LOOP 47df27c 64 503 d65f03c0 94000000 9f04a58223e2e1c2
        CLASSIC 3bc84e0 32 70 aa0303e0 aa0203e3 85b2557a033b773a
        MODERN 3bee584 32 66 385ff030 385ff011 eee9ccf48000b8da
        TAPS 3bca2ec 0 112 a9bf79fd aa0f03fd 10f0423a1db93780
        CHANNEL 3b69ed8 0 25 a9bf79fd aa0f03fd 7db1a3fed54270e7
        ICONS 47e0790 216 103 a8c179fd d65f03c0 e67b3f5853fcaeff
    """.trimIndent()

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
    // In 3.0.0 all three lists share one empty-card return and the last two
    // share their identical final Padding stores. The saved space tests the
    // four exact ASCII keys. Check the tagged length and first/last eight
    // bytes (overlapping for about_app). No other 16-byte key hides a row.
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
            47df298 f87e7abe f100485f
            47df29c d63f03c0 d503201f
            47df2a0 372000a0 140000a4
            47df31c eb01005f f85e83a3
            47df320 540007ca eb01005f
            47df324 f85e83a3 540000ca
            47df338 eb80045f 14000004
            47df33c 54000060 b840b061
            47df340 9419362a 34fffb21
            47df344 f8007002 14000035
            47df36c f81e03a0 97ffffc5
            47df52c b8427041 1400000e
            47df530 8b1c8021 f100805f
            47df534 f85ff020 54000141
            47df538 d34c7c00 f840f024
            47df53c d2807c11 91491f70
            47df540 f2a00071 f9447210
            47df544 8b11001e f840f205
            47df548 f87e7abe eb05009f
            47df54c d63f03c0 d503201f
            47df550 372000a0 91428f70
            47df554 f9633760 f943be10
            47df558 aa1d03ef d503201f
            47df55c a8c179fd d65f03c0
            47df5cc eb01005f f85e83a3
            47df5d0 540007ca eb01005f
            47df5d4 f85e83a3 540000ca
            47df5e8 eb80045f 14000004
            47df5ec 54000060 b840b061
            47df5f0 9419357e 34ffe5a1
            47df5f4 f8007002 14000035
            47df61c f81e03a0 97ffff19
            47df7c4 b842b041 1400000e
            47df7c8 8b1c8021 91407b70
            47df7cc f85ff020 f946ce10
            47df7d0 d34c7c00 14000003
            47df7d4 d2807c11 91428f70
            47df7d8 f2a00071 f9418a10
            47df7dc 8b11001e f840f024
            47df7e0 f87e7abe f840f205
            47df7e4 d63f03c0 eb05009f
            47df7e8 372000a0 54ffeba1
            47df7ec f9633760 8b420421
            47df7f0 aa1d03ef 8b420610
            47df7f4 a8c179fd 14000082
            47df864 eb01005f f85e83a3
            47df868 540007ca eb01005f
            47df86c f85e83a3 540000ca
            47df880 eb80045f 14000004
            47df884 54000060 b840b061
            47df888 941934d8 34ffd0e1
            47df88c f8007002 14000035
            47df8b4 f81e03a0 97fffe73
            47df9f8 9142a361 17ffff5a
            47df9fc f9430c21 f8407024
            47dfa00 b800f001 f8407205
            47dfa04 f85f83a1 eb05009f
            47dfa08 b800b001 54ffdaa1
            47dfa0c aa1d03ef f85f03a4
            47dfa10 a8c179fd 910273de
            47dfa14 d65f03c0 d61f03c0
        """,
        "ORDERS" to """
            47df294 d503201f 540029a0
        """,
        "OFFERS" to """
            47df54c d503201f 54001500
        """,
        "TERMS" to """
            47df558 d503201f 140000a1
        """,
        "ABOUT" to """
            47df29c d503201f 540029c0
        """,
    )
}
