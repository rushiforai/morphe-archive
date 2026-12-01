package app.morphe.patches.undeadslayer

/**
 * Undead Slayer 2.0.0 (Unity 6000.6.11f1 ARM64 IL2CPP) native edits.
 *
 * File offsets in lib/arm64-v8a/libil2cpp.so use section il2cpp delta (VA - 0x4000).
 */
internal object UndeadSlayerNativeEditor {
    const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
    private const val VA_TO_FILE_DELTA = 0x4000

    private val ARM64_NOP = byteArrayOf(0x1F, 0x20, 0x03, 0xD5.toByte())
    private val ARM64_RET = byteArrayOf(0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())

    // Crypto.IllegalUser(): VA 0xB39F8C -> file offset 0xB35F8C (replaced by RET + code caves)
    private const val CAVE_ENTRY_OFF = 0xB39F8C - VA_TO_FILE_DELTA
    private val CAVE_ENTRY_ORIG = byteArrayOf(
        0xFE.toByte(), 0x0F, 0x1E, 0xF8.toByte(), // STR X30, [SP, #-0x20]!
    )

    // UI_cashshop.Start(): VA 0xADFD74 -> zero cost_jade[0..5] via cave at 0xB39F9C
    private const val CASHSHOP_START_OFF = 0xADFD74 - VA_TO_FILE_DELTA
    private val CASHSHOP_START_ORIG = byteArrayOf(0xA0.toByte(), 0x02, 0x40, 0xF9.toByte()) // LDR X0, [X21]
    private val CASHSHOP_START_HOOK = byteArrayOf(0x8A.toByte(), 0x68, 0x01, 0x14)          // B 0xB39F9C

    private const val CASHSHOP_CAVE_OFF = 0xB39F9C - VA_TO_FILE_DELTA
    private val CASHSHOP_CAVE = byteArrayOf(
        0x68, 0xD2.toByte(), 0x40, 0xF9.toByte(), // LDR X8, [X19, #0x1A0] (cost_jade)
        0x88.toByte(), 0x00, 0x00, 0xB4.toByte(), // CBZ X8, skip_zero
        0x1F, 0x11, 0x00, 0xF9.toByte(),          // STR XZR, [X8, #0x20] (cost_jade[0..1] = 0)
        0x1F, 0x15, 0x00, 0xF9.toByte(),          // STR XZR, [X8, #0x28] (cost_jade[2..3] = 0)
        0x1F, 0x19, 0x00, 0xF9.toByte(),          // STR XZR, [X8, #0x30] (cost_jade[4..5] = 0)
        0xA0.toByte(), 0x02, 0x40, 0xF9.toByte(), // LDR X0, [X21]
        0x71, 0x97.toByte(), 0xFE.toByte(), 0x17, // B 0xADFD78
    )

    // UI_cashshop.OnGUI() confirm == 1: replace HSPPayment.Purchase(...) with Test_CashBuy()
    private const val CASHSHOP_PURCHASE_OFF = 0xAE4FB4 - VA_TO_FILE_DELTA
    private val CASHSHOP_PURCHASE_ORIG = byteArrayOf(
        0xE0.toByte(), 0x03, 0x14, 0xAA.toByte(), // MOV X0, X20
        0xE1.toByte(), 0x03, 0x15, 0xAA.toByte(), // MOV X1, X21
        0xE2.toByte(), 0x03, 0x1F, 0xAA.toByte(), // MOV X2, XZR
        0x11, 0x9C.toByte(), 0xFC.toByte(), 0x97.toByte(), // BL HSPPayment.Purchase
    )
    private val CASHSHOP_PURCHASE_FREE = byteArrayOf(
        0xE0.toByte(), 0x03, 0x13, 0xAA.toByte(), // MOV X0, X19 (this)
        0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), // MOV X1, XZR (method)
        0xE2.toByte(), 0x03, 0x1F, 0xAA.toByte(), // MOV X2, XZR
        0x08, 0xEC.toByte(), 0xFF.toByte(), 0x97.toByte(), // BL UI_cashshop.Test_CashBuy
    )

    // UI_forge.Impact(): VA 0xAE8724 -> store s1 = 208.0f directly into targetgaugeX
    private const val FORGE_IMPACT_OFF = 0xAE8724 - VA_TO_FILE_DELTA
    private val FORGE_IMPACT_ORIG = byteArrayOf(0x60, 0x56, 0x03, 0xBD.toByte()) // STR S0, [X19, #0x354]
    private val FORGE_IMPACT_MAX = byteArrayOf(0x61, 0x56, 0x03, 0xBD.toByte())  // STR S1, [X19, #0x354]

    // UI_forge.OnGUI() gem_inven[j] > 0 (bright icon): VA 0xAE93BC
    private const val FORGE_GEM_DRAW_OFF = 0xAE93BC - VA_TO_FILE_DELTA
    private val FORGE_GEM_DRAW_ORIG = byteArrayOf(0xCD.toByte(), 0x00, 0x00, 0x54) // B.LE 0xAE93D4

    // UI_forge.OnGUI() gem_inven[k] > 0 (allow select): VA 0xAEBE2C
    private const val FORGE_GEM_SELECT_OFF = 0xAEBE2C - VA_TO_FILE_DELTA
    private val FORGE_GEM_SELECT_ORIG = byteArrayOf(0x8B.toByte(), 0x06, 0x00, 0x54) // B.LT 0xAEBEFC

    // UI_forge.OnGUI() gem_inven[select_gem]--: VA 0xAEC1A8
    private const val FORGE_GEM_DEC_OFF = 0xAEC1A8 - VA_TO_FILE_DELTA
    private val FORGE_GEM_DEC_ORIG = byteArrayOf(0x29, 0x05, 0x00, 0x51) // SUB W9, W9, #1

    // Cha_Control.GainExp(float _amount): VA 0xA31F78 -> file offset 0xA2DF78
    private const val GAIN_EXP_OFF = 0xA31F78 - VA_TO_FILE_DELTA
    private val GAIN_EXP_ORIG = byteArrayOf(0x08, 0x40, 0x20, 0x1E) // FMOV S8, S0
    private val GAIN_EXP_HOOK = byteArrayOf(0x06, 0x20, 0x04, 0x14) // B 0xB39F90

    // 10x EXP cave at VA 0xB39F90..0xB39F9C (inside Crypto.IllegalUser)
    private const val EXP_CAVE_OFF = 0xB39F90 - VA_TO_FILE_DELTA
    private val EXP_CAVE = byteArrayOf(
        0x08, 0x90.toByte(), 0x24, 0x1E,          // FMOV S8, #10.0
        0x08, 0x08, 0x28, 0x1E,                   // FMUL S8, S0, S8
        0xF9.toByte(), 0xDF.toByte(), 0xFB.toByte(), 0x17, // B 0xA31F7C
    )

    // UI_map.GetGeneral(): VA 0xAFFC58 -> force g_grade = 5 (6 stars, Lv 120 cap) on both Gold & Jade search
    private const val GET_GENERAL_OFF = 0xAFFC58 - VA_TO_FILE_DELTA
    private val GET_GENERAL_ORIG = byteArrayOf(
        0x68, 0x62, 0x46, 0x79,                   // LDRH W8, [X19, #0x330]
        0xF4.toByte(), 0x03, 0x00, 0x2A,          // MOV W20, W0
    )
    private val GET_GENERAL_SIX_STAR = byteArrayOf(
        0xB4.toByte(), 0x00, 0x80.toByte(), 0x52, // MOV W20, #5
        0x1F, 0x00, 0x00, 0x14,                   // B 0xAFFCD8
    )

    // UI_map.SetMenuOpen(): VA 0xAFF224 -> B 0xAFF238 (always set menuopen = 5)
    private const val SET_MENU_OPEN_OFF = 0xAFF224 - VA_TO_FILE_DELTA
    private val SET_MENU_OPEN_ORIG = byteArrayOf(0x08, 0xE0.toByte(), 0x42, 0xB9.toByte()) // LDR W8, [X0, #0x2E0]
    private val SET_MENU_OPEN_ALL = byteArrayOf(0x05, 0x00, 0x00, 0x14)                    // B 0xAFF238

    // UI_map.OnGUI() SEARCH button: VA 0xB03AB8 -> NOP (bypass max_stage_index >= 4)
    private const val MAP_SEARCH_OFF = 0xB03AB8 - VA_TO_FILE_DELTA
    private val MAP_SEARCH_ORIG = byteArrayOf(0xAB.toByte(), 0x11, 0x00, 0x54) // B.LT 0xB03CEC

    fun freeShopJadePacks(original: ByteArray): ByteArray {
        require(original.size >= CASHSHOP_CAVE_OFF + CASHSHOP_CAVE.size) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val caveEntry = original.copyOfRange(CAVE_ENTRY_OFF, CAVE_ENTRY_OFF + 4)
        require(caveEntry.contentEquals(CAVE_ENTRY_ORIG) || caveEntry.contentEquals(ARM64_RET)) {
            "Unsupported libil2cpp.so layout at Crypto.IllegalUser"
        }
        val startBytes = original.copyOfRange(CASHSHOP_START_OFF, CASHSHOP_START_OFF + 4)
        require(startBytes.contentEquals(CASHSHOP_START_ORIG) || startBytes.contentEquals(CASHSHOP_START_HOOK)) {
            "Unsupported libil2cpp.so layout at UI_cashshop.Start"
        }
        val purchaseBytes = original.copyOfRange(CASHSHOP_PURCHASE_OFF, CASHSHOP_PURCHASE_OFF + 16)
        require(purchaseBytes.contentEquals(CASHSHOP_PURCHASE_ORIG) || purchaseBytes.contentEquals(CASHSHOP_PURCHASE_FREE)) {
            "Unsupported libil2cpp.so layout at UI_cashshop.OnGUI"
        }
        val out = original.copyOf()
        ARM64_RET.copyInto(out, CAVE_ENTRY_OFF)
        CASHSHOP_CAVE.copyInto(out, CASHSHOP_CAVE_OFF)
        CASHSHOP_START_HOOK.copyInto(out, CASHSHOP_START_OFF)
        CASHSHOP_PURCHASE_FREE.copyInto(out, CASHSHOP_PURCHASE_OFF)
        return out
    }

    fun maxForgeAndFreeGems(original: ByteArray): ByteArray {
        require(original.size >= FORGE_GEM_DEC_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val impact = original.copyOfRange(FORGE_IMPACT_OFF, FORGE_IMPACT_OFF + 4)
        require(impact.contentEquals(FORGE_IMPACT_ORIG) || impact.contentEquals(FORGE_IMPACT_MAX)) {
            "Unsupported libil2cpp.so layout at UI_forge.Impact"
        }
        val gemDraw = original.copyOfRange(FORGE_GEM_DRAW_OFF, FORGE_GEM_DRAW_OFF + 4)
        require(gemDraw.contentEquals(FORGE_GEM_DRAW_ORIG) || gemDraw.contentEquals(ARM64_NOP)) {
            "Unsupported libil2cpp.so layout at UI_forge.OnGUI (gem draw)"
        }
        val gemSelect = original.copyOfRange(FORGE_GEM_SELECT_OFF, FORGE_GEM_SELECT_OFF + 4)
        require(gemSelect.contentEquals(FORGE_GEM_SELECT_ORIG) || gemSelect.contentEquals(ARM64_NOP)) {
            "Unsupported libil2cpp.so layout at UI_forge.OnGUI (gem select)"
        }
        val gemDec = original.copyOfRange(FORGE_GEM_DEC_OFF, FORGE_GEM_DEC_OFF + 4)
        require(gemDec.contentEquals(FORGE_GEM_DEC_ORIG) || gemDec.contentEquals(ARM64_NOP)) {
            "Unsupported libil2cpp.so layout at UI_forge.OnGUI (gem dec)"
        }
        val out = original.copyOf()
        FORGE_IMPACT_MAX.copyInto(out, FORGE_IMPACT_OFF)
        ARM64_NOP.copyInto(out, FORGE_GEM_DRAW_OFF)
        ARM64_NOP.copyInto(out, FORGE_GEM_SELECT_OFF)
        ARM64_NOP.copyInto(out, FORGE_GEM_DEC_OFF)
        return out
    }

    fun expBoost10x(original: ByteArray): ByteArray {
        require(original.size >= EXP_CAVE_OFF + EXP_CAVE.size) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val gainExp = original.copyOfRange(GAIN_EXP_OFF, GAIN_EXP_OFF + 4)
        require(gainExp.contentEquals(GAIN_EXP_ORIG) || gainExp.contentEquals(GAIN_EXP_HOOK)) {
            "Unsupported libil2cpp.so layout at Cha_Control.GainExp"
        }
        val caveEntry = original.copyOfRange(CAVE_ENTRY_OFF, CAVE_ENTRY_OFF + 4)
        require(caveEntry.contentEquals(CAVE_ENTRY_ORIG) || caveEntry.contentEquals(ARM64_RET)) {
            "Unsupported libil2cpp.so layout at Crypto.IllegalUser"
        }
        val out = original.copyOf()
        ARM64_RET.copyInto(out, CAVE_ENTRY_OFF)
        EXP_CAVE.copyInto(out, EXP_CAVE_OFF)
        GAIN_EXP_HOOK.copyInto(out, GAIN_EXP_OFF)
        return out
    }

    fun always6StarHeroSearch(original: ByteArray): ByteArray {
        require(original.size >= GET_GENERAL_OFF + 8) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val bytes = original.copyOfRange(GET_GENERAL_OFF, GET_GENERAL_OFF + 8)
        require(bytes.contentEquals(GET_GENERAL_ORIG) || bytes.contentEquals(GET_GENERAL_SIX_STAR)) {
            "Unsupported libil2cpp.so layout at UI_map.GetGeneral"
        }
        val out = original.copyOf()
        GET_GENERAL_SIX_STAR.copyInto(out, GET_GENERAL_OFF)
        return out
    }

    fun unlockAllMenusAndSearch(original: ByteArray): ByteArray {
        require(original.size >= MAP_SEARCH_OFF + 4) {
            "Unexpected libil2cpp.so size: ${original.size}"
        }
        val menuBytes = original.copyOfRange(SET_MENU_OPEN_OFF, SET_MENU_OPEN_OFF + 4)
        require(menuBytes.contentEquals(SET_MENU_OPEN_ORIG) || menuBytes.contentEquals(SET_MENU_OPEN_ALL)) {
            "Unsupported libil2cpp.so layout at UI_map.SetMenuOpen"
        }
        val searchBytes = original.copyOfRange(MAP_SEARCH_OFF, MAP_SEARCH_OFF + 4)
        require(searchBytes.contentEquals(MAP_SEARCH_ORIG) || searchBytes.contentEquals(ARM64_NOP)) {
            "Unsupported libil2cpp.so layout at UI_map.OnGUI (SEARCH)"
        }
        val out = original.copyOf()
        SET_MENU_OPEN_ALL.copyInto(out, SET_MENU_OPEN_OFF)
        ARM64_NOP.copyInto(out, MAP_SEARCH_OFF)
        return out
    }
}
