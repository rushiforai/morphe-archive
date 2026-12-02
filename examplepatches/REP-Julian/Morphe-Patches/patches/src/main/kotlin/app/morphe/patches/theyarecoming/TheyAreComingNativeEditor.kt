package app.morphe.patches.theyarecoming

/**
 * They Are Coming 1.30.1 (Unity 2022.3.x ARM64 IL2CPP) native edits.
 *
 * File offsets in lib/arm64-v8a/libil2cpp.so use section il2cpp delta (VA - 0x4000).
 */
internal object TheyAreComingNativeEditor {
    const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
    private const val VA_TO_FILE_DELTA = 0x4000

    private val ARM64_NOP = byteArrayOf(0x1F, 0x20, 0x03, 0xD5.toByte())

    // CampaignShop.Choose(GameObject, Item, int cost, bool useGold):
    // Balance branch (useGold == false):
    //   VA 0x010BF150: b.ge #0x10bf228 -> b #0x10bf228 (bypass balance >= cost check)
    //   VA 0x010BF234: sub w8, w8, w22 -> nop (skip subtracting CampaignModel.balance)
    private const val SHOP_BALANCE_CHECK_OFF = 0x010BF150 - VA_TO_FILE_DELTA
    private val SHOP_BALANCE_CHECK_ORIG = byteArrayOf(0xCA.toByte(), 0x06, 0x00, 0x54)
    private val SHOP_BALANCE_CHECK_BYPASS = byteArrayOf(0x36, 0x00, 0x00, 0x14)

    private const val SHOP_BALANCE_SUB_OFF = 0x010BF234 - VA_TO_FILE_DELTA
    private val SHOP_BALANCE_SUB_ORIG = byteArrayOf(0x08, 0x01, 0x16, 0x4B)

    // Gold branch (useGold == true) [Experimental]:
    //   VA 0x010BF0C8: b.ge #0x10bf1fc -> b #0x10bf1fc (bypass gold >= cost check)
    //   VA 0x010BF208: sub w8, w8, w22 -> nop (skip subtracting PlayerModel.gold)
    private const val SHOP_GOLD_CHECK_OFF = 0x010BF0C8 - VA_TO_FILE_DELTA
    private val SHOP_GOLD_CHECK_ORIG = byteArrayOf(0xAA.toByte(), 0x09, 0x00, 0x54)
    private val SHOP_GOLD_CHECK_BYPASS = byteArrayOf(0x4D, 0x00, 0x00, 0x14)

    private const val SHOP_GOLD_SUB_OFF = 0x010BF208 - VA_TO_FILE_DELTA
    private val SHOP_GOLD_SUB_ORIG = byteArrayOf(0x08, 0x01, 0x16, 0x4B)

    // CampaignShop.Start() locks [Experimental]:
    //   VA 0x010C0540: cbz w8, #0x10c0d78 -> nop (bypass allowGoldItem check)
    //   VA 0x010C05E8: tbz w0, #0, #0x10c0690 -> b #0x10c0690 (bypass requireItem check)
    //   VA 0x010C0C90: b.ge #0x10c0d20 -> b #0x10c0d20 (bypass unbuyableAfterDay check)
    //   VA 0x010C113C: b.le #0x10c11fc -> b #0x10c11fc (bypass buyableAfterDay UI lock)
    //   VA 0x010C1308: b.le #0x10c1390 -> b #0x10c1390 (bypass buyableAfterDay button lock)
    private const val UNLOCK_GOLD_ITEM_OFF = 0x010C0540 - VA_TO_FILE_DELTA
    private val UNLOCK_GOLD_ITEM_ORIG = byteArrayOf(0xC8.toByte(), 0x41, 0x00, 0x34)

    private const val UNLOCK_REQ_ITEM_OFF = 0x010C05E8 - VA_TO_FILE_DELTA
    private val UNLOCK_REQ_ITEM_ORIG = byteArrayOf(0x40, 0x05, 0x00, 0x36)
    private val UNLOCK_REQ_ITEM_BYPASS = byteArrayOf(0x2A, 0x00, 0x00, 0x14)

    private const val UNLOCK_UNBUYABLE_DAY_OFF = 0x010C0C90 - VA_TO_FILE_DELTA
    private val UNLOCK_UNBUYABLE_DAY_ORIG = byteArrayOf(0x8A.toByte(), 0x04, 0x00, 0x54)
    private val UNLOCK_UNBUYABLE_DAY_BYPASS = byteArrayOf(0x24, 0x00, 0x00, 0x14)

    private const val UNLOCK_BUYABLE_UI_OFF = 0x010C113C - VA_TO_FILE_DELTA
    private val UNLOCK_BUYABLE_UI_ORIG = byteArrayOf(0x0D, 0x06, 0x00, 0x54)
    private val UNLOCK_BUYABLE_UI_BYPASS = byteArrayOf(0x30, 0x00, 0x00, 0x14)

    private const val UNLOCK_BUYABLE_BTN_OFF = 0x010C1308 - VA_TO_FILE_DELTA
    private val UNLOCK_BUYABLE_BTN_ORIG = byteArrayOf(0x4D, 0x04, 0x00, 0x54)
    private val UNLOCK_BUYABLE_BTN_BYPASS = byteArrayOf(0x22, 0x00, 0x00, 0x14)

    // CampaignShop.Finish() day increment [Experimental]:
    //   VA 0x010BFE80: add w8, w8, #1 (0x11000508)
    //   Code cave for days > 4095: AspectRatioController.SetWindowLong32 (VA 0x010AC980, Windows-only)
    private const val DAY_ADD_VA = 0x010BFE80
    private const val DAY_ADD_OFF = DAY_ADD_VA - VA_TO_FILE_DELTA
    private val DAY_ADD_ORIG = byteArrayOf(0x08, 0x05, 0x00, 0x11)

    private const val DAY_CAVE_VA = 0x010AC980
    private const val DAY_CAVE_OFF = DAY_CAVE_VA - VA_TO_FILE_DELTA
    private val DAY_CAVE_ORIG_PREFIX = byteArrayOf(0xFF.toByte(), 0x83.toByte(), 0x01, 0xD1.toByte())

    // No Ads & Instant Rewards:
    //   DO.get_Player() ret (VA 0x010BFBA0) -> cave at AspectRatioController.SetWindowLongPtr64 (VA 0x010ACA14)
    //     sets PlayerModel.adFree (0x30) = true
    //   AdMob.CanShowInterstitialAd (VA 0x010A88CC) -> return false
    //   AdMob.ShowInterstitialAd    (VA 0x010A8C34) -> ret
    //   AdMob.CanShowRewardedAd     (VA 0x010A8F94) -> return true
    //   AdMob.ShowRewardedAd        (VA 0x010A923C) -> invoke userRewardEarnedCallback (x2) immediately
    //   AdHandler.IsReady           (VA 0x010A629C) -> return true
    //   AdHandler.Show              (VA 0x010A65E0) -> invoke onCompleted (0x60) immediately
    private const val GET_PLAYER_RET_VA = 0x010BFBA0
    private const val GET_PLAYER_RET_OFF = GET_PLAYER_RET_VA - VA_TO_FILE_DELTA
    private val GET_PLAYER_RET_ORIG = byteArrayOf(0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

    private const val ADFREE_CAVE_VA = 0x010ACA14
    private const val ADFREE_CAVE_OFF = ADFREE_CAVE_VA - VA_TO_FILE_DELTA
    private val ADFREE_CAVE_ORIG_PREFIX = byteArrayOf(0xFF.toByte(), 0x83.toByte(), 0x01, 0xD1.toByte())

    private const val ADMOB_CAN_INTER_OFF = 0x010A88CC - VA_TO_FILE_DELTA
    private val ADMOB_CAN_INTER_ORIG = byteArrayOf(0xE9.toByte(), 0x23, 0xBC.toByte(), 0x6D, 0xFE.toByte(), 0x0B, 0x00, 0xF9.toByte())
    private val RETURN_FALSE = byteArrayOf(0xE0.toByte(), 0x03, 0x1F, 0x2A, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

    private const val ADMOB_SHOW_INTER_OFF = 0x010A8C34 - VA_TO_FILE_DELTA
    private val ADMOB_SHOW_INTER_ORIG = byteArrayOf(0xFE.toByte(), 0x0F, 0x1E, 0xF8.toByte())
    private val ARM64_RET = byteArrayOf(0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

    private const val ADMOB_CAN_REWARD_OFF = 0x010A8F94 - VA_TO_FILE_DELTA
    private val ADMOB_CAN_REWARD_ORIG = byteArrayOf(0xFE.toByte(), 0x0F, 0x1D, 0xF8.toByte(), 0xF6.toByte(), 0x57, 0x01, 0xA9.toByte())
    private val RETURN_TRUE = byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

    private const val ADMOB_SHOW_REWARD_VA = 0x010A923C
    private const val ADMOB_SHOW_REWARD_OFF = ADMOB_SHOW_REWARD_VA - VA_TO_FILE_DELTA
    private val ADMOB_SHOW_REWARD_ORIG_PREFIX = byteArrayOf(0xFE.toByte(), 0x5F, 0xBD.toByte(), 0xA9.toByte())
    private const val ACTION_INVOKE_VA = 0x01B2C7D8

    private const val ADHANDLER_READY_OFF = 0x010A629C - VA_TO_FILE_DELTA
    private val ADHANDLER_READY_ORIG = byteArrayOf(0xFE.toByte(), 0x57, 0xBE.toByte(), 0xA9.toByte(), 0xF4.toByte(), 0x4F, 0x01, 0xA9.toByte())

    private const val ADHANDLER_SHOW_VA = 0x010A65E0
    private const val ADHANDLER_SHOW_OFF = ADHANDLER_SHOW_VA - VA_TO_FILE_DELTA
    private val ADHANDLER_SHOW_ORIG_PREFIX = byteArrayOf(0xFE.toByte(), 0x0F, 0x1D, 0xF8.toByte())
    private const val UNITY_EVENT_INVOKE_VA = 0x0222AE58

    private fun intToLeBytes(insn: Int): ByteArray = byteArrayOf(
        (insn and 0xFF).toByte(),
        ((insn ushr 8) and 0xFF).toByte(),
        ((insn ushr 16) and 0xFF).toByte(),
        ((insn ushr 24) and 0xFF).toByte(),
    )

    private fun encodeBranch(fromVa: Int, toVa: Int): ByteArray {
        val imm26 = ((toVa - fromVa) shr 2) and 0x03FFFFFF
        return intToLeBytes(0x14000000 or imm26)
    }

    fun freeCampaignShop(original: ByteArray): ByteArray {
        require(original.size >= SHOP_BALANCE_SUB_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val checkBytes = original.copyOfRange(SHOP_BALANCE_CHECK_OFF, SHOP_BALANCE_CHECK_OFF + 4)
        require(checkBytes.contentEquals(SHOP_BALANCE_CHECK_ORIG) || checkBytes.contentEquals(SHOP_BALANCE_CHECK_BYPASS)) {
            "Unsupported libil2cpp.so layout at CampaignShop.Choose balance check"
        }
        val subBytes = original.copyOfRange(SHOP_BALANCE_SUB_OFF, SHOP_BALANCE_SUB_OFF + 4)
        require(subBytes.contentEquals(SHOP_BALANCE_SUB_ORIG) || subBytes.contentEquals(ARM64_NOP)) {
            "Unsupported libil2cpp.so layout at CampaignShop.Choose balance subtract"
        }

        val out = original.copyOf()
        SHOP_BALANCE_CHECK_BYPASS.copyInto(out, SHOP_BALANCE_CHECK_OFF)
        ARM64_NOP.copyInto(out, SHOP_BALANCE_SUB_OFF)
        return out
    }

    fun freeGoldShopExperimental(original: ByteArray): ByteArray {
        require(original.size >= SHOP_GOLD_SUB_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val checkBytes = original.copyOfRange(SHOP_GOLD_CHECK_OFF, SHOP_GOLD_CHECK_OFF + 4)
        require(checkBytes.contentEquals(SHOP_GOLD_CHECK_ORIG) || checkBytes.contentEquals(SHOP_GOLD_CHECK_BYPASS)) {
            "Unsupported libil2cpp.so layout at CampaignShop.Choose gold check"
        }
        val subBytes = original.copyOfRange(SHOP_GOLD_SUB_OFF, SHOP_GOLD_SUB_OFF + 4)
        require(subBytes.contentEquals(SHOP_GOLD_SUB_ORIG) || subBytes.contentEquals(ARM64_NOP)) {
            "Unsupported libil2cpp.so layout at CampaignShop.Choose gold subtract"
        }

        val out = original.copyOf()
        SHOP_GOLD_CHECK_BYPASS.copyInto(out, SHOP_GOLD_CHECK_OFF)
        ARM64_NOP.copyInto(out, SHOP_GOLD_SUB_OFF)
        return out
    }

    fun forceUnlockCampaignShop(original: ByteArray): ByteArray {
        require(original.size >= UNLOCK_BUYABLE_BTN_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val checks = listOf(
            Triple(UNLOCK_GOLD_ITEM_OFF, UNLOCK_GOLD_ITEM_ORIG, ARM64_NOP),
            Triple(UNLOCK_REQ_ITEM_OFF, UNLOCK_REQ_ITEM_ORIG, UNLOCK_REQ_ITEM_BYPASS),
            Triple(UNLOCK_UNBUYABLE_DAY_OFF, UNLOCK_UNBUYABLE_DAY_ORIG, UNLOCK_UNBUYABLE_DAY_BYPASS),
            Triple(UNLOCK_BUYABLE_UI_OFF, UNLOCK_BUYABLE_UI_ORIG, UNLOCK_BUYABLE_UI_BYPASS),
            Triple(UNLOCK_BUYABLE_BTN_OFF, UNLOCK_BUYABLE_BTN_ORIG, UNLOCK_BUYABLE_BTN_BYPASS),
        )
        for ((off, orig, patched) in checks) {
            val cur = original.copyOfRange(off, off + 4)
            require(cur.contentEquals(orig) || cur.contentEquals(patched)) {
                "Unsupported libil2cpp.so layout at offset 0x${off.toString(16)}"
            }
        }

        val out = original.copyOf()
        for ((off, _, patched) in checks) {
            patched.copyInto(out, off)
        }
        return out
    }

    fun addCampaignDays(original: ByteArray, daysToAdd: Int): ByteArray {
        require(daysToAdd in 1..9999) { "daysToAdd must be between 1 and 9999, got $daysToAdd" }
        require(original.size >= DAY_ADD_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val cur = original.copyOfRange(DAY_ADD_OFF, DAY_ADD_OFF + 4)
        val caveBranch = encodeBranch(DAY_ADD_VA, DAY_CAVE_VA)
        require(cur.contentEquals(DAY_ADD_ORIG) || cur.contentEquals(caveBranch) || ((cur[3].toInt() and 0xFF) == 0x11)) {
            "Unsupported libil2cpp.so layout at CampaignShop.Finish day increment"
        }

        val out = original.copyOf()
        if (daysToAdd <= 4095) {
            // ADD W8, W8, #daysToAdd
            intToLeBytes(0x11000108 or (daysToAdd shl 10)).copyInto(out, DAY_ADD_OFF)
        } else {
            val caveCur = original.copyOfRange(DAY_CAVE_OFF, DAY_CAVE_OFF + 4)
            require(caveCur.contentEquals(DAY_CAVE_ORIG_PREFIX) || ((caveCur[3].toInt() and 0xFF) == 0x52)) {
                "Unsupported libil2cpp.so layout at AspectRatioController.SetWindowLong32 cave"
            }
            caveBranch.copyInto(out, DAY_ADD_OFF)
            // MOV W9, #daysToAdd; ADD W8, W8, W9; B (DAY_ADD_VA + 4)
            intToLeBytes(0x52800009 or (daysToAdd shl 5)).copyInto(out, DAY_CAVE_OFF)
            intToLeBytes(0x0B090108).copyInto(out, DAY_CAVE_OFF + 4)
            encodeBranch(DAY_CAVE_VA + 8, DAY_ADD_VA + 4).copyInto(out, DAY_CAVE_OFF + 8)
        }
        return out
    }

    fun noAdsAndInstantRewards(original: ByteArray): ByteArray {
        require(original.size >= GET_PLAYER_RET_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val adFreeBranch = encodeBranch(GET_PLAYER_RET_VA, ADFREE_CAVE_VA)
        val retCur = original.copyOfRange(GET_PLAYER_RET_OFF, GET_PLAYER_RET_OFF + 4)
        require(retCur.contentEquals(GET_PLAYER_RET_ORIG) || retCur.contentEquals(adFreeBranch)) {
            "Unsupported libil2cpp.so layout at DO.get_Player"
        }
        val caveCur = original.copyOfRange(ADFREE_CAVE_OFF, ADFREE_CAVE_OFF + 4)
        require(caveCur.contentEquals(ADFREE_CAVE_ORIG_PREFIX) || caveCur.contentEquals(byteArrayOf(0x60, 0x00, 0x00, 0xB4.toByte()))) {
            "Unsupported libil2cpp.so layout at AspectRatioController.SetWindowLongPtr64 cave"
        }

        val canInterCur = original.copyOfRange(ADMOB_CAN_INTER_OFF, ADMOB_CAN_INTER_OFF + 8)
        require(canInterCur.contentEquals(ADMOB_CAN_INTER_ORIG) || canInterCur.contentEquals(RETURN_FALSE)) {
            "Unsupported libil2cpp.so layout at AdMob.CanShowInterstitialAd"
        }
        val showInterCur = original.copyOfRange(ADMOB_SHOW_INTER_OFF, ADMOB_SHOW_INTER_OFF + 4)
        require(showInterCur.contentEquals(ADMOB_SHOW_INTER_ORIG) || showInterCur.contentEquals(ARM64_RET)) {
            "Unsupported libil2cpp.so layout at AdMob.ShowInterstitialAd"
        }
        val canRewardCur = original.copyOfRange(ADMOB_CAN_REWARD_OFF, ADMOB_CAN_REWARD_OFF + 8)
        require(canRewardCur.contentEquals(ADMOB_CAN_REWARD_ORIG) || canRewardCur.contentEquals(RETURN_TRUE)) {
            "Unsupported libil2cpp.so layout at AdMob.CanShowRewardedAd"
        }

        val admobShowRewardPatch = byteArrayOf(
            0x62, 0x00, 0x00, 0xB4.toByte(),             // CBZ X2, +12 (ret)
            0xE0.toByte(), 0x03, 0x02, 0xAA.toByte(),    // MOV X0, X2
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(),    // MOV X1, XZR
        ) + encodeBranch(ADMOB_SHOW_REWARD_VA + 12, ACTION_INVOKE_VA) + ARM64_RET
        val showRewardCur = original.copyOfRange(ADMOB_SHOW_REWARD_OFF, ADMOB_SHOW_REWARD_OFF + 4)
        require(showRewardCur.contentEquals(ADMOB_SHOW_REWARD_ORIG_PREFIX) || showRewardCur.contentEquals(admobShowRewardPatch.copyOfRange(0, 4))) {
            "Unsupported libil2cpp.so layout at AdMob.ShowRewardedAd"
        }

        val readyCur = original.copyOfRange(ADHANDLER_READY_OFF, ADHANDLER_READY_OFF + 8)
        require(readyCur.contentEquals(ADHANDLER_READY_ORIG) || readyCur.contentEquals(RETURN_TRUE)) {
            "Unsupported libil2cpp.so layout at AdHandler.IsReady"
        }

        val adHandlerShowPatch = byteArrayOf(
            0x00, 0x30, 0x40, 0xF9.toByte(),             // LDR X0, [X0, #0x60] (onCompleted)
            0x60, 0x00, 0x00, 0xB4.toByte(),             // CBZ X0, +12 (ret)
            0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(),    // MOV X1, XZR
        ) + encodeBranch(ADHANDLER_SHOW_VA + 12, UNITY_EVENT_INVOKE_VA) + ARM64_RET
        val adHandlerShowCur = original.copyOfRange(ADHANDLER_SHOW_OFF, ADHANDLER_SHOW_OFF + 4)
        require(adHandlerShowCur.contentEquals(ADHANDLER_SHOW_ORIG_PREFIX) || adHandlerShowCur.contentEquals(adHandlerShowPatch.copyOfRange(0, 4))) {
            "Unsupported libil2cpp.so layout at AdHandler.Show"
        }

        val out = original.copyOf()
        adFreeBranch.copyInto(out, GET_PLAYER_RET_OFF)
        byteArrayOf(
            0x60, 0x00, 0x00, 0xB4.toByte(),             // CBZ X0, +12 (ret)
            0x28, 0x00, 0x80.toByte(), 0x52,             // MOV W8, #1
            0x08, 0xC0.toByte(), 0x00, 0x39,             // STRB W8, [X0, #0x30] (adFree = true)
        ).copyInto(out, ADFREE_CAVE_OFF)
        ARM64_RET.copyInto(out, ADFREE_CAVE_OFF + 12)

        RETURN_FALSE.copyInto(out, ADMOB_CAN_INTER_OFF)
        ARM64_RET.copyInto(out, ADMOB_SHOW_INTER_OFF)
        RETURN_TRUE.copyInto(out, ADMOB_CAN_REWARD_OFF)
        admobShowRewardPatch.copyInto(out, ADMOB_SHOW_REWARD_OFF)
        RETURN_TRUE.copyInto(out, ADHANDLER_READY_OFF)
        adHandlerShowPatch.copyInto(out, ADHANDLER_SHOW_OFF)
        return out
    }
}
