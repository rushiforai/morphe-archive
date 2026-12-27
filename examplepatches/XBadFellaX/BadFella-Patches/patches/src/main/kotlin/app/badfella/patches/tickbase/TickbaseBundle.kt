package app.badfella.patches.tickbase

import app.badfella.patches.util.Hermes98Bundle
import app.badfella.patches.util.Hermes98Edit
import app.badfella.patches.util.Hermes98Role
import app.badfella.patches.util.Hermes98Variant
import app.badfella.patches.util.hexBytes

private const val HBC_VERSION = 99

// LoadConstString r0, 0xb8d4 ('premium'); Ret r0
private val RETURN_PREMIUM_TIER = hexBytes("9000d4b87600")
// LoadConstString r0, 0xb893 ('founder'); Ret r0
private val RETURN_FOUNDER_MARK = hexBytes("900093b87600")
// LoadConstTrue r0; Ret r0
private val RETURN_TRUE = hexBytes("95007600")
// GetParentEnvironment r3, 0; LoadFromEnvironment r3, r3, 4 (Pe); LoadConstString r4, 'premium'; GetByVal r2, r3[r4]; Ret r2
private val RETURN_PE_PREMIUM = hexBytes("3403003b0303049004d4b85d0203047602")

/**
 * Reviewed Tickbase 1.6.3 (build 69) HBC99 entitlement functions.
 * Every variant pins whole-function size and SHA-256 so unreviewed updates fail closed.
 */
private val roles = listOf(
    Hermes98Role("planTier", "planTier", listOf(
        Hermes98Variant(75, "c3ede04c19f55c5112801ca9b1bb7b951076bd407fd2cf46a1c81cc29a57dc3f", listOf(
            Hermes98Edit(0, hexBytes("8904029300d6"), RETURN_PREMIUM_TIER),
        )),
    )),
    Hermes98Role("entitledTier", "entitledTier", listOf(
        Hermes98Variant(162, "a50b95900afb41eced848385545a4f2295f63173eafe87c39063974e9d141bdb", listOf(
            Hermes98Edit(0, hexBytes("8906039300d6"), RETURN_PREMIUM_TIER),
        )),
    )),
    Hermes98Role("limitsFor", "limitsFor", listOf(
        Hermes98Variant(281, "336c2af71490fab658aaf2a7da3b8867f24dc07f9fb88e6584114beb752f938a", listOf(
            Hermes98Edit(0, hexBytes("8908029302d61508023d03480403000700"), RETURN_PE_PREMIUM),
        )),
    )),
    Hermes98Role("entitledLimits", "entitledLimits", listOf(
        Hermes98Variant(382, "50bb98e7c46abe543118dd97dd46919a5dbb95935a7dac6abe77bab3d7d548dc", listOf(
            Hermes98Edit(0, hexBytes("8908039302d61508023d03480403000700"), RETURN_PE_PREMIUM),
        )),
    )),
    Hermes98Role("tierLimits", "tierLimits", listOf(
        Hermes98Variant(193, "0266f214a051eaf6e797c0197d3f416e72e6e7d45cbeb6c479d86d02405b6e8a", listOf(
            Hermes98Edit(0, hexBytes("34020089030190043ab7d7ad0000000304"), RETURN_PE_PREMIUM),
        )),
    )),
    Hermes98Role("hasStorePremium", "hasStorePremium", listOf(
        Hermes98Variant(88, "6e7a6e2f527370df08c696c6bc5e52f42613de8250d2cf51aa6da5f9367a0db2", listOf(
            Hermes98Edit(0, hexBytes("89030145"), RETURN_TRUE),
        )),
    )),
    Hermes98Role("storePremium", "storePremium", listOf(
        Hermes98Variant(97, "6414ecd6cdfce83413eb945904161cec607587168d656b9241b1e7ba752db0c0", listOf(
            Hermes98Edit(0, hexBytes("89030193"), RETURN_TRUE),
        )),
    )),
    Hermes98Role("accountMark", "accountMark", listOf(
        Hermes98Variant(104, "ad52291ccbb761f0ffb077902f89727b89b794e72c871d058dbd9f9b06e80d38", listOf(
            Hermes98Edit(0, hexBytes("8904029301d6"), RETURN_FOUNDER_MARK),
        )),
    )),
    Hermes98Role("canUseAppIcon", "canUseAppIcon", listOf(
        Hermes98Variant(239, "eb0231acd54d8acacb4418ae8df2fb312b55dad46063b3041243294ae50db037", listOf(
            Hermes98Edit(0, hexBytes("41030100"), RETURN_TRUE),
        )),
    )),
    Hermes98Role("iconAllowed", "iconAllowed", listOf(
        Hermes98Variant(178, "f55574e4eaef1ff6cf276159efc6b9e1dfc97f0ff960a876b5cfcf3b8e13783d", listOf(
            Hermes98Edit(0, hexBytes("3403003b"), RETURN_TRUE),
        )),
    )),
    Hermes98Role("effectiveAppIcon", "effectiveAppIcon", listOf(
        Hermes98Variant(266, "0c3a59cffb935a4b589498430ae3d3e0d49c034a7eb41122dc080e7009ee6fe0", listOf(
            Hermes98Edit(0xc3, hexBytes("9306b10901"), hexBytes("9506af0900")),
        )),
    )),
    Hermes98Role("AccountBadges", "AccountBadges", listOf(
        Hermes98Variant(289, "55450b09a3ea02832a54d5bcd0d6f502b3ec6a3d2833d7e02d6ab3a9fe2cb63b", listOf(
            Hermes98Edit(0x33, hexBytes("9303b10902"), hexBytes("9503af0e00")),
            Hermes98Edit(0x6f, hexBytes("9306b10901"), hexBytes("9506af0e00")),
        )),
    )),
    Hermes98Role("computeAchievements", "computeAchievements", listOf(
        Hermes98Variant(3572, "62d547078f9c7f1e8343c9104d8a3fa745eeb4315442a3d0dca40b4a7fd7e6e8", listOf(
            Hermes98Edit(0x289, hexBytes("9307b10905"), hexBytes("9507af0900")),
            Hermes98Edit(0x2bc, hexBytes("4518071f93b8"), hexBytes("9518af040000")),
            Hermes98Edit(0x2e1, hexBytes("9307b10905"), hexBytes("9507af0900")),
        )),
    )),
    Hermes98Role("planLine", "planLine", listOf(
        Hermes98Variant(410, "51afdff4680a58ea15e3fab3d410e8e40ca191d25f7ebe1372e23b012a680bd2", listOf(
            Hermes98Edit(0x8c, hexBytes("4505"), hexBytes("af1e")),
            Hermes98Edit(0xaf, hexBytes("b10e03"), hexBytes("af0300")),
        )),
    )),
    Hermes98Role("AccountSection", "AccountSection", listOf(
        Hermes98Variant(5332, "47969939622507fb273836f54ea706aadccbc65ad99f79e9fe76da1b0eed747f", listOf(
            Hermes98Edit(0xe6c, hexBytes("d60f1f1b"), hexBytes("af3f0000")),
        )),
    )),
    Hermes98Role("PremiumRow", "PremiumRow", listOf(
        Hermes98Variant(552, "117750491620fd525e876488754acff37f71ce78cd2842fda362039334adcfe7", listOf(
            Hermes98Edit(0xc0, hexBytes("450b070a79b6"), hexBytes("b0ad00000000")),
        )),
    )),
    Hermes98Role("PremiumSection", "PremiumSection", listOf(
        Hermes98Variant(5055, "a60c655a60bf425d90e74a5e41ec2417357588a12346b28b3d0a4dfdfe1ce6e9", listOf(
            Hermes98Edit(0x962, hexBytes("d62e2524"), hexBytes("af2e0000")),
            Hermes98Edit(0xab2, hexBytes("b30f07451c1d0f68c0"), hexBytes("9418b0b00400000000")),
        )),
    )),
)

/** Applied by "Unlock all achievements", after the Premium edits, so the hash is of the Premium-patched function. */
private val achievementRoles = listOf(
    Hermes98Role("computeAchievements", "computeAchievements", listOf(
        Hermes98Variant(3572, "71e899f4948c7f597f0f5b198773e859c7e985af9b2a53ecb14ecb06c8efb738", listOf(
            // Every badge is earned. `Not r5, r5` -> `Not r5, r10` (r10 holds null here).
            *listOf(0x363, 0xa66, 0xaba).map { Hermes98Edit(it, hexBytes("130505"), hexBytes("13050a")) }.toTypedArray(),
            // `GreaterEq rX, a, b` -> `LoadConstTrue rX` twice, same length.
            *listOf(
                0x3e4 to "1d051601", 0x45c to "1d051600", 0x4db to "1d051600", 0x55e to "1d051600",
                0x5d2 to "1d051601", 0x65e to "1d051600", 0x6ea to "1d051600", 0x77a to "1d051601",
                0x812 to "1d061300", 0x88a to "1d051300", 0x8e8 to "1d051301", 0x958 to "1d051500",
                0x9b1 to "1d051400", 0xa0a to "1d051400", 0xb08 to "1d051202", 0xb60 to "1d050f01",
                0xbd4 to "1d050e01", 0xc4b to "1d050e02", 0xcc3 to "1d050e01", 0xd37 to "1d050d01",
                0xdac to "1d040c02",
            ).map { (offset, before) ->
                Hermes98Edit(offset, hexBytes(before), hexBytes("95${before.substring(2, 4)}".repeat(2)))
            }.toTypedArray(),
        )),
    )),
    Hermes98Role("computeXp", "computeXp", listOf(
        Hermes98Variant(1171, "fadfbd38691eb6b8be024c493b188fd00128005f398a87e3298c0a3e77f9aef8", listOf(
            // Start the total at 1,000,000,000 and add the five real sources (r6..r2) on top, so XP still
            // grows and the level is always the highest, 99. A finite number keeps the app's subtractions valid.
            Hermes98Edit(
                0x3e7,
                hexBytes("100c06100005100b041009031007021e000c001e00000b1e0000091e090007"),
                hexBytes("8c0000ca9a3b1e0000061e0000051e0000041e0000031e0900021007029507"),
            ),
        )),
    )),
)

internal fun patchTickbaseAchievements(premium: ByteArray): ByteArray {
    val bundle = Hermes98Bundle.parse(premium, expectedVersion = HBC_VERSION)
    val patched = bundle.patchRoles(achievementRoles)
    bundle.seal(patched)
    return patched
}

internal fun patchTickbaseBundle(stock: ByteArray): ByteArray {
    val bundle = Hermes98Bundle.parse(stock, expectedVersion = HBC_VERSION)
    check(bundle.findExactEntry("premium") == 0xb8d4) {
        "Tickbase Hermes 'premium' string index changed; this app needs review"
    }
    check(bundle.findExactEntry("founder") == 0xb893) {
        "Tickbase Hermes 'founder' string index changed; this app needs review"
    }
    val patched = bundle.patchRoles(roles)
    bundle.seal(patched)
    return patched
}
