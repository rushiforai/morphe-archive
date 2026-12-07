package com.custom.gboard

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.Compatibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
private const val PALETTE_CLASS_TYPE =
    "Ldev/jason/gboardpatches/extension/toprowswipe/GboardTopRowFloatingPanelRuntime\$Palette;"
private const val PALETTE_FACTORY_METHOD = "from"

private val CONST_OPCODES = setOf(
    Opcode.CONST,
    Opcode.CONST_4,
    Opcode.CONST_16,
    Opcode.CONST_HIGH16,
)

/**
 * Custom ARGB color overrides (0xAARRGGBB).
 * Edit only the right-hand value for any element you want to recolor.
 * Values kept identical to their default are skipped automatically.
 */
private object PanelColors {
    // --- Dark Mode ---
    const val DARK_SCRIM               = 0x66000000 // Dimmed overlay behind the floating panel
    const val DARK_CARD_BACKGROUND     = 0xFF1F2227 // Main floating card background
    const val DARK_CARD_STROKE         = 0xFF393E46 // Main floating card 1dp border
    const val DARK_TILE_BACKGROUND     = 0xFF2B3038 // Text snippet buttons & inactive group tabs
    const val DARK_TILE_STROKE         = 0xFF3D434D // Border of snippet buttons & inactive tabs
    const val DARK_JS_TILE_BACKGROUND  = 0xFF24303F // QuickJS script buttons background
    const val DARK_JS_TILE_STROKE      = 0xFF42628A // QuickJS buttons & active group tab border
    const val DARK_JS_BADGE_BACKGROUND = 0xFF395880 // JS badge & active group tab background
    const val DARK_JS_BADGE_TEXT       = 0xFFD2E4FF // JS badge & active group tab label text
    const val DARK_HEADER_TEXT         = 0xFFE4E7EC // Panel header title text
    const val DARK_PRIMARY_TEXT        = 0xFFF5F7FA // Primary action label text
    const val DARK_SECONDARY_TEXT      = 0xFFAEB5BF // Secondary text & inactive group tab labels
    const val DARK_ACCENT              = 0xFF8AB4F8 // Accent tint
    const val DARK_RIPPLE              = 0x33FFFFFF // Touch ripple feedback

    // --- Light Mode ---
    const val LIGHT_SCRIM                   = 0x8D000000 // Dimmed overlay behind the floating panel
    const val LIGHT_CARD_BACKGROUND         = 0xFFD1D3D9 // Main floating card background
    const val LIGHT_CARD_STROKE             = 0xFFD1D3D9 // Main floating card 1dp border
    const val LIGHT_TILE_BACKGROUND         = 0xFFFFFFFF // Text snippet buttons & inactive group tabs
    const val LIGHT_TILE_STROKE             = 0x00000000 // Border of snippet buttons & inactive tabs
    const val LIGHT_JS_TILE_BACKGROUND      = 0xFFABB0BA // QuickJS script buttons background
    const val LIGHT_JS_TILE_STROKE          = 0x00000000 // QuickJS buttons & active group tab border
    const val LIGHT_JS_BADGE_BACKGROUND     = 0x00000000 // JS badge & active group tab background
    const val LIGHT_JS_BADGE_TEXT           = 0x00000000 // JS badge & active group tab label text
    const val LIGHT_HEADER_AND_PRIMARY_TEXT = 0xFF000000 // Shared by headerText & primaryText in light mode
    const val LIGHT_SECONDARY_TEXT          = 0xFF51555B // Secondary text & inactive group tab labels
    const val LIGHT_ACCENT                  = 0xFF000000 // Accent tint
    const val LIGHT_RIPPLE                  = 0x22000000 // Touch ripple feedback
}

/** Maps each original hardcoded ARGB color in GboardWu Palette.from() to its custom replacement. */
private val COLOR_OVERRIDES: Map<Int, Int> = mapOf(
    // Dark mode
    0x66000000.toInt() to PanelColors.DARK_SCRIM.toInt(),
    0xFF1F2227.toInt() to PanelColors.DARK_CARD_BACKGROUND.toInt(),
    0xFF393E46.toInt() to PanelColors.DARK_CARD_STROKE.toInt(),
    0xFF2B3038.toInt() to PanelColors.DARK_TILE_BACKGROUND.toInt(),
    0xFF3D434D.toInt() to PanelColors.DARK_TILE_STROKE.toInt(),
    0xFF24303F.toInt() to PanelColors.DARK_JS_TILE_BACKGROUND.toInt(),
    0xFF42628A.toInt() to PanelColors.DARK_JS_TILE_STROKE.toInt(),
    0xFF395880.toInt() to PanelColors.DARK_JS_BADGE_BACKGROUND.toInt(),
    0xFFD2E4FF.toInt() to PanelColors.DARK_JS_BADGE_TEXT.toInt(),
    0xFFE4E7EC.toInt() to PanelColors.DARK_HEADER_TEXT.toInt(),
    0xFFF5F7FA.toInt() to PanelColors.DARK_PRIMARY_TEXT.toInt(),
    0xFFAEB5BF.toInt() to PanelColors.DARK_SECONDARY_TEXT.toInt(),
    0xFF8AB4F8.toInt() to PanelColors.DARK_ACCENT.toInt(),
    0x33FFFFFF.toInt() to PanelColors.DARK_RIPPLE.toInt(),

    // Light mode
    0x33000000.toInt() to PanelColors.LIGHT_SCRIM.toInt(),
    0xFFF8F9FA.toInt() to PanelColors.LIGHT_CARD_BACKGROUND.toInt(),
    0xFFDADCE0.toInt() to PanelColors.LIGHT_CARD_STROKE.toInt(),
    0xFFFFFFFF.toInt() to PanelColors.LIGHT_TILE_BACKGROUND.toInt(),
    0xFFE0E3E7.toInt() to PanelColors.LIGHT_TILE_STROKE.toInt(),
    0xFFEEF4FD.toInt() to PanelColors.LIGHT_JS_TILE_BACKGROUND.toInt(),
    0xFFBBD3F8.toInt() to PanelColors.LIGHT_JS_TILE_STROKE.toInt(),
    0xFFD2E3FC.toInt() to PanelColors.LIGHT_JS_BADGE_BACKGROUND.toInt(),
    0xFF174EA6.toInt() to PanelColors.LIGHT_JS_BADGE_TEXT.toInt(),
    0xFF202124.toInt() to PanelColors.LIGHT_HEADER_AND_PRIMARY_TEXT.toInt(),
    0xFF5F6368.toInt() to PanelColors.LIGHT_SECONDARY_TEXT.toInt(),
    0xFF1A73E8.toInt() to PanelColors.LIGHT_ACCENT.toInt(),
    0x22000000.toInt() to PanelColors.LIGHT_RIPPLE.toInt(),
).filter { (original, custom) -> original != custom }

private fun Int.toSmaliHex(): String =
    if (this < 0) "-0x${(-this.toLong()).toString(16)}" else "0x${this.toString(16)}"

@Suppress("unused")
val snippetsPanelThemePatch = patch(
    name = "Snippets & Scripts Panel Custom Colors",
    description = "Replaces hardcoded ARGB colors in the GboardWu Snippets & Scripts floating panel.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Gboard",
            packageName = GBOARD_PACKAGE,
        ),
    )

    // Runs after all other patches and extensions have been merged into the DEX class pool.
    finalize {
        if (COLOR_OVERRIDES.isEmpty()) return@finalize

        val paletteClass = runCatching { mutableClassDefBy(PALETTE_CLASS_TYPE) }.getOrNull()
            ?: return@finalize

        val fromMethod = paletteClass.methods.firstOrNull { it.name == PALETTE_FACTORY_METHOD }
            ?: return@finalize

        val instructions = fromMethod.implementation?.instructions ?: return@finalize

        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode !in CONST_OPCODES) return@forEachIndexed
            if (instruction !is NarrowLiteralInstruction || instruction !is OneRegisterInstruction) {
                return@forEachIndexed
            }

            val newColor = COLOR_OVERRIDES[instruction.narrowLiteral] ?: return@forEachIndexed
            fromMethod.replaceInstruction(
                index,
                "const v${instruction.registerA}, ${newColor.toSmaliHex()}",
            )
        }
    }
}
