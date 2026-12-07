package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.hermesStringId
import me.toidicakhia.patches.locket.rehashHermes
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.writeUInt16

/**
 * The Gold theme object in the untouched 1.247.3 object-value buffer. Its
 * first entries are identity, a null gradient, label, accent and accentLabel;
 * both the identity and accent point at [STOCK_GOLD].
 */
private const val GOLD_VALUES_OFFSET = 0x3AD1CD
private val GOLD_VALUES_PREFIX = byteArrayOf(
    0x51, 0x3A, 0x0D, 0x01, 0x53, 0x46, 0x0D, 0x3A,
    0x0D, 0x09, 0x04, 0x51, 0x23, 0x0D, 0x01
)
private const val STOCK_GOLD = "#FFD871"

private val GOLD_COLORS = mapOf(
    "Locket yellow" to "#FFD871",
    "Hot pink" to "#FF2D65",
    "Cyan" to "#19F1FF",
    "Lime" to "#88FF6A",
    "Lavender" to "#EAAAFF",
    "Amber" to "#FFB800",
    "White" to "#FFFFFF",
    "Black" to "#000000"
)

/**
 * The Gold theme builds its identity, accent and badge colours from one shared
 * string. The other theme palettes already ship the same 7-character colours,
 * so the object buffer can point at one of them without changing the string
 * table (which shares bytes with the Octicons asset hash).
 */
@Suppress("unused")
val locketGoldColorPatch = resourcePatch(
    name = "Gold colour",
    description = "Changes the Gold theme accent to another colour from Locket's own palette.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)

    val color by stringOption(
        key = "goldColor",
        default = STOCK_GOLD,
        values = GOLD_COLORS,
        title = "Gold colour",
        description = "Accent colour used by the Gold theme, badge and profile.",
        required = true
    )

    finalize {
        val replacement = color?.trim()
            ?: throw PatchException("Choose a Gold colour.")
        if (!GOLD_COLORS.containsValue(replacement)) {
            throw PatchException("Unsupported Gold colour $replacement.")
        }
        if (replacement.equals(STOCK_GOLD, ignoreCase = true)) {
            return@finalize
        }

        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val original = bytecode.copyOfRange(
            GOLD_VALUES_OFFSET,
            GOLD_VALUES_OFFSET + GOLD_VALUES_PREFIX.size
        )
        if (!original.contentEquals(GOLD_VALUES_PREFIX)) {
            throw PatchException("Unexpected Gold theme object in $HERMES_BUNDLE_PATH.")
        }

        val colorId = bytecode.hermesStringId(replacement)
        if (colorId > 0xFFFF) {
            throw PatchException("The Hermes colour string ID $colorId is too large.")
        }
        bytecode.writeUInt16(GOLD_VALUES_OFFSET + 1, colorId)
        bytecode.writeUInt16(GOLD_VALUES_OFFSET + 7, colorId)
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}
