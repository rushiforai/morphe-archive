package app.morphe.patches.lastextract

import java.security.MessageDigest

/**
 * Last Extract 0.0.45 ARM64 IL2CPP native edits (v18 verified).
 */
internal object LastExtractNativeEditor {
    const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
    private const val ORIGINAL_SHA =
        "3fafb818b6de317810d1b6cfbb0c47787eaa5d3eff43e90b130214ac84b23237"
    private const val EXPECTED_SIZE = 209_900_232

    private val RET_FALSE = byteArrayOf(
        0x00, 0x00, 0x80.toByte(), 0x52, // MOV W0, #0
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private val RET_TRUE = byteArrayOf(
        0x20, 0x00, 0x80.toByte(), 0x52, // MOV W0, #1
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private val RET_VOID = byteArrayOf(
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private val ADD_W1_W0_W20_LSL3 = byteArrayOf(0x01, 0x0C, 0x14, 0x0B) // ADD W1, W0, W20, LSL #3 (8x EXP)

    private val MOV_W0_1 = byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52) // MOV W0, #1
    private val MOV_W0_16M = byteArrayOf(0x00, 0x20, 0xA0.toByte(), 0x52) // MOV W0, #0x1000000
    private val MOV_W19_120 = byteArrayOf(0x13, 0x0F, 0x80.toByte(), 0x52) // MOV W19, #120

    private val SHOP_AND_UPGRADE_PATCHES: List<Pair<Int, ByteArray>> = listOf(
        // Shop / Chests / Gold (call-site GetMoneyNum -> 16M)
        0x5BD2584 to MOV_W0_16M, // UIStoreStoneBox.OnClickMainOne
        0x5BD2600 to MOV_W0_16M, // UIStoreStoneBox.OnClickMainOne #2
        0x5BD27D0 to MOV_W0_16M, // UIStoreStoneBox.OnClickMainTen
        0x5BD2800 to MOV_W0_16M, // UIStoreStoneBox.OnClickMainTen #2
        0x5BCC994 to MOV_W0_16M, // UIStoreEquipBox.OnBuyOneClick
        0x5BCCB80 to MOV_W0_16M, // UIStoreEquipBox.OnBuyTenClick
        0x5BCF828 to MOV_W0_16M, // UIStoreGoldItem.OnClickBuy
        0x5B22480 to MOV_W0_16M, // ShopManager.BuyGoldItem
        0x5B21C6C to MOV_W0_16M, // ShopManager.BuyMaterialItem
        // Chip Slot Unlock, Recast, Equip/Part Packs, Skins, Blueprints
        0x5C0D070 to MOV_W0_16M, // UIStoneDetailSlot.OnUnlock
        0x5C1135C to MOV_W0_16M, // UIStoneWash.OnStoneWashBtnClick
        0x5C0896C to MOV_W0_16M, // UIPartPackItem.OnBuyBtnClick
        0x5BC3714 to MOV_W0_16M, // UISkinSelect.OnUnlockBtnClick
        0x5CCA9F0 to MOV_W0_16M, // DataExtensions.CheckLevelUpByTier
        0x5CCAA28 to MOV_W0_16M, // DataExtensions.CheckLevelUpByTier #2
        // CheckMoney call sites -> 1 (Equip, Weapon Blueprint, Character & Weapon Skins)
        0x5BF3958 to MOV_W0_1,   // UIEquipPartLevelUp.OnBtnLvUpClick
        0x5CEBF1C to MOV_W0_1,   // EquipManager.PartLvUp
        0x5C32844 to MOV_W0_1,   // UIWeaponInfo.OnClickLevelUp #1
        0x5C32864 to MOV_W0_1,   // UIWeaponInfo.OnClickLevelUp #2
        0x5C365E8 to MOV_W0_1,   // UIWeaponSkinInfo.OnUnlockBtnClick
        0x5BC2CD4 to MOV_W0_1,   // UISkinSelect.UnlockHalloweenSkin
        0x5BC3D74 to MOV_W0_1,   // UISkinSelect.OnStarBtnClick
        // Zero currency deduction (meta-game MoneyManager only; BattleMoney untouched)
        0x5CF8664 to RET_VOID,   // MoneyManager.CostMoney(List<MoneyData>, ...)
        0x5CF87B4 to RET_VOID,   // MoneyManager.CostMoney(MoneyType, int, ...)
        0x5CF87C0 to RET_VOID,   // MoneyManager.CostMoney(int, int, ...)
        // Direct cost/upgrade checks
        0x5CCAA9C to RET_TRUE,   // DataExtensions.CheckLevelUpByCost
        0x5CE941C to RET_TRUE,   // EquipManager.CheckPartLvUpCostEnough
        0x5CFF220 to RET_FALSE,  // PowerManager.GetBuyNeedGem -> 0
    )

    private val CRASH_FIX_PATCHES: List<Pair<Int, ByteArray>> = listOf(
        0x5CE2368 to RET_VOID,   // ActivityManager.OnBattleGiveUp -> RET
    )

    private val FPS_120_PATCHES_0045: List<Pair<Int, ByteArray>> = listOf(
        0xAF24278 to MOV_W19_120, // Application.set_targetFrameRate -> 120
    )

    private val NO_ADS_EXP_PATCHES_0045: List<Pair<Int, ByteArray>> = listOf(
        0xB7D65A4 to RET_TRUE,          // IsNoAdsPremium #1 -> true
        0xB42FADC to RET_TRUE,          // IsNoAdsPremium #2 -> true
        0x5CF7F70 to ADD_W1_W0_W20_LSL3, // MoneyManager.AddMoney PlayerExp -> 8x gain
    )

    private val SHOP_AND_UPGRADE_PATCHES_0047: List<Pair<Int, ByteArray>> = listOf(
        // Zero currency deduction (meta-game MoneyManager only; BattleMoney untouched)
        0x5D0CA94 to RET_VOID,   // MoneyManager.CostMoney(List<MoneyData>, ...)
        0x5D0CBE4 to RET_VOID,   // MoneyManager.CostMoney(MoneyType, int, ...)
        0x5D0CBF0 to RET_VOID,   // MoneyManager.CostMoney(int, int, ...)
        // Direct cost/upgrade checks
        0x5CDCCC8 to RET_TRUE,   // DataExtensions.CheckLevelUpByCost
        0x5CFBFE0 to RET_TRUE,   // EquipManager.CheckPartLvUpCostEnough
        0x5D13518 to RET_FALSE,  // PowerManager.GetBuyNeedGem -> 0
    )

    private val CRASH_FIX_PATCHES_0047: List<Pair<Int, ByteArray>> = listOf(
        0x5CF4F2C to RET_VOID,   // ActivityManager.OnBattleGiveUp -> RET
    )

    private val FPS_120_PATCHES_0047: List<Pair<Int, ByteArray>> = listOf(
        0xAF38560 to MOV_W19_120, // Application.set_targetFrameRate -> 120
    )

    private val NO_ADS_EXP_PATCHES_0047: List<Pair<Int, ByteArray>> = listOf(
        0xB7EA8AC to RET_TRUE,   // VoodooPremium.IsNoAdsPremium -> true
        0xB443DC0 to RET_TRUE,   // PremiumHelper.IsNoAdsPremium -> true
    )

    private fun is0047(original: ByteArray): Boolean {
        val expFps = byteArrayOf(0xF3.toByte(), 0x03, 0x00, 0x2A) // MOV W19, W0
        if (original.size >= 0xAF38564) {
            val insn47 = original.copyOfRange(0xAF38560, 0xAF38564)
            if (insn47.contentEquals(expFps) || insn47.contentEquals(MOV_W19_120)) {
                return true
            }
        }
        return false
    }

    private fun validate(original: ByteArray) {
        if (is0047(original)) return
        require(original.size >= 0xB7D65AC) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val fpsInsn = original.copyOfRange(0xAF24278, 0xAF2427C)
        val expFps = byteArrayOf(0xF3.toByte(), 0x03, 0x00, 0x2A) // MOV W19, W0
        require(fpsInsn.contentEquals(expFps) || fpsInsn.contentEquals(MOV_W19_120)) {
            "Unsupported libil2cpp.so layout at 0xAF24278 (0.0.45) or 0xAF38560 (0.0.47)"
        }
    }

    private fun apply(original: ByteArray, edits: List<Pair<Int, ByteArray>>): ByteArray {
        val out = original.copyOf()
        for ((offset, replacement) in edits) {
            replacement.copyInto(out, offset)
        }
        return out
    }

    fun zeroCostShopAndUpgrades(original: ByteArray): ByteArray {
        validate(original)
        return apply(
            original,
            if (is0047(original)) SHOP_AND_UPGRADE_PATCHES_0047 else SHOP_AND_UPGRADE_PATCHES,
        )
    }

    fun fixReturnToBaseCrash(original: ByteArray): ByteArray {
        validate(original)
        return apply(
            original,
            if (is0047(original)) CRASH_FIX_PATCHES_0047 else CRASH_FIX_PATCHES,
        )
    }

    fun unlock120Fps(original: ByteArray): ByteArray {
        validate(original)
        return apply(
            original,
            if (is0047(original)) FPS_120_PATCHES_0047 else FPS_120_PATCHES_0045,
        )
    }

    fun noAdsAndExpBoost(original: ByteArray): ByteArray {
        validate(original)
        return apply(
            original,
            if (is0047(original)) NO_ADS_EXP_PATCHES_0047 else NO_ADS_EXP_PATCHES_0045,
        )
    }
}
