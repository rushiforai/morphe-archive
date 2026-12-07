package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketWidgetAlarmConstructorFingerprint
import me.toidicakhia.patches.locket.LocketWidgetAlarmStartFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val STOCK_INTERVAL_MS = 0x75300

/**
 * Locket's alarm scheduler stores the stock eight-minute interval as a literal
 * in the constructor and twice in [a] (the next trigger and the repeat
 * interval). Replacing those literals changes the widget polling rate.
 */
@Suppress("unused")
val locketWidgetRefreshPatch = bytecodePatch(
    name = "Widget refresh interval",
    description = "Changes how often the home-screen widget polls for new Lockets.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)

    val minutes by stringOption(
        key = "widgetRefreshMinutes",
        default = "8",
        title = "Refresh interval (minutes)",
        description = "How often the widget asks Locket for new Lockets, from 1 to 60 minutes.",
        required = true
    )

    execute {
        val value = minutes?.trim()?.toIntOrNull()
            ?: throw PatchException("Enter a whole number of minutes.")
        if (value !in 1..60) {
            throw PatchException("The refresh interval must be between 1 and 60 minutes.")
        }
        val intervalMs = value * 60_000
        if (intervalMs == STOCK_INTERVAL_MS) {
            return@execute
        }

        LocketWidgetAlarmConstructorFingerprint.matchSingle().method.apply {
            val index = instructions.indexOfFirst {
                it is BuilderInstruction31i &&
                    it.opcode == Opcode.CONST && it.narrowLiteral == STOCK_INTERVAL_MS
            }
            if (index < 0) {
                throw PatchException("Could not find the widget alarm interval field.")
            }
            replaceInstruction(index, "const v0, 0x${intervalMs.toString(16)}")
        }

        LocketWidgetAlarmStartFingerprint.matchSingle().method.apply {
            val body = instructions
            val nextIndex = body.indexOfFirst {
                it is BuilderInstruction31i &&
                    it.opcode == Opcode.CONST && it.narrowLiteral == STOCK_INTERVAL_MS
            }
            if (nextIndex < 0) {
                throw PatchException("Could not find the next widget alarm trigger.")
            }
            replaceInstruction(nextIndex, "const v2, 0x${intervalMs.toString(16)}")

            val repeatIndex = body.indexOfFirst {
                it is BuilderInstruction31i &&
                    it.opcode == Opcode.CONST_WIDE_32 &&
                    it.wideLiteral == STOCK_INTERVAL_MS.toLong()
            }
            if (repeatIndex < 0) {
                throw PatchException("Could not find the widget alarm repeat interval.")
            }
            replaceInstruction(repeatIndex, BuilderInstruction31i(Opcode.CONST_WIDE_32, 9, intervalMs))
        }
    }
}
