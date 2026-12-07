package app.fyfix.patches.hidive.player

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.GetSeekIntervalLiveFingerprint
import app.fyfix.patches.hidive.shared.Fingerprints.GetSeekIntervalVodFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch

private const val SEEK_INTERVAL = "Lcom/diceplatform/doris/entity/SeekInterval;"

/**
 * The player builds its seek bar from the intervals these getters return, one
 * pair for video on demand and one for live streams. The app fills both from
 * its server side configuration, so the buttons can jump by any amount the
 * server picks. The getters are also what the cast settings are built from.
 *
 * Replacing their bodies pins the intervals to the chosen value. The
 * constructor stores the backward interval first and the forward interval
 * second, and a long in a temporary register uses the register after it, so
 * the two constants are kept in separate register pairs.
 */
@Suppress("unused")
val customSeekIntervalPatch = patch(
    name = "Custom seek interval",
    description = "Sets how far the skip forward and skip backward buttons jump in the player. " +
        "The app normally takes these intervals from its server configuration and falls back " +
        "to 30 seconds. This patch pins both buttons to the chosen interval, for video on " +
        "demand and for live streams, including while casting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    val seconds by intOption(
        key = "Seek interval",
        default = 30,
        values = mapOf(
            "5 seconds" to 5,
            "10 seconds" to 10,
            "15 seconds" to 15,
            "30 seconds" to 30,
            "60 seconds" to 60,
        ),
        title = "Seek interval",
        description = "How far the skip forward and skip backward buttons jump.",
    )

    execute {
        val interval = "0x${((seconds ?: 30) * 1000L).toString(16)}"

        listOf(GetSeekIntervalVodFingerprint, GetSeekIntervalLiveFingerprint).forEach { fingerprint ->
            val method = fingerprint.method
            val implementation = method.implementation!!

            // The instruction list of a method is a read only view, so the
            // original body is taken out one instruction at a time.
            for (index in implementation.instructions.size - 1 downTo 0) {
                implementation.removeInstruction(index)
            }

            method.addInstructions(
                0,
                """
                new-instance t0, $SEEK_INTERVAL
                const-wide t1, $interval
                const-wide t3, $interval
                invoke-direct { t0, t1, t2, t3, t4 }, $SEEK_INTERVAL-><init>(JJ)V
                return-object t0
                """.trimIndent(),
            )
        }
    }
}
