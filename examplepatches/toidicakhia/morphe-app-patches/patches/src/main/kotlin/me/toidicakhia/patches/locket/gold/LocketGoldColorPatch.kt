package me.toidicakhia.patches.locket.gold

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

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
 * Changes the Gold theme accent to another colour from Locket's own palette.
 * The native theme holder initializes its Gold accent (packed ARGB in a
 * static long) during class initialization; the chosen colour overwrites it
 * right after the stock assignment.
 */
@Suppress("unused")
val locketGoldColorPatch = bytecodePatch(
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

    execute {
        val replacement = color?.trim()
            ?: throw PatchException("Choose a Gold colour.")
        if (!GOLD_COLORS.containsValue(replacement)) {
            throw PatchException("Unsupported Gold colour $replacement.")
        }
        if (replacement.equals(STOCK_GOLD, ignoreCase = true)) {
            return@execute
        }
        val rgb = replacement.removePrefix("#").toInt(16)
        val argb = (0xFF000000L or rgb.toLong())

        val method = LocketThemeInitFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val index = body.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SPUT_WIDE &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "Lyu8;->b:J"
        }
        if (index < 0) {
            throw PatchException("Could not locate the Gold accent initialization.")
        }
        method.addInstruction(
            index + 1,
            """
                const-wide v0, 0x${argb.toString(16)}
                sput-wide v0, Lyu8;->b:J
            """.trimIndent()
        )
    }
}
