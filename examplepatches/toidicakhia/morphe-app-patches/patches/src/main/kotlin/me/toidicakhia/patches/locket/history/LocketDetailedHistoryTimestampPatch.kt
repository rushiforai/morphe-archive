package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.*
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

internal const val DETAILED_HISTORY_FORMATTER =
    "Lme/toidicakhia/extension/locket/displaytime/PostCaptureTimeBridge;->formatDetailed(Ljava/time/Instant;)Ljava/lang/String;"

@Suppress("unused")
val locketDetailedHistoryTimestampPatch = patch(
    name = "Detailed History timestamp",
    description = "Shows the local date and time beneath each History post.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    extendWith("extensions/extension.mpe")

    execute {
        val method = mutableClassDefBy("Lel7;").methods.single { it.toString() == HISTORY_CONTENT }
        // Run the native Compose formatter, then supply the text consumed by its move-result.
        method.addInstruction(historyFormatterIndex(method) + 1, "invoke-static {v4}, $DETAILED_HISTORY_FORMATTER")
    }
}
