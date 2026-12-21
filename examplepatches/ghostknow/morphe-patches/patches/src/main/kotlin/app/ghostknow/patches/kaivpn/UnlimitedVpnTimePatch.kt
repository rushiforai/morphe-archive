package app.ghostknow.patches.kaivpn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_KAIVPN

/**
 * Remove the per-session VPN time limit.
 *
 * Kai VPN grants every connection a fixed amount of "earned" time (59 minutes
 * by default; its remote config can lower it). A check in the app's utility
 * class compares the elapsed connection time against the earned minutes on
 * every new socket, and when the time is up it stops the VPN service and shows
 * the "Your time is up" notification; the user then has to spin the lucky
 * wheel (+5 minutes) or watch a rewarded ad to continue.
 *
 * Returning early from that check removes the whole mechanism: the VPN stays
 * connected regardless of the earned time. The countdown display stops at
 * 00:00:00, which is cosmetic only — the connection itself is unaffected.
 */
@Suppress("unused")
val unlimitedTimePatch = patch(
    name = "Unlimited VPN time",
    description = "Removes the per-session time limit: the VPN no longer disconnects with \"Your time is up\" after the earned minutes run out, making the lucky-wheel and rewarded-ad time system unnecessary.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KAIVPN)
    execute {
        UnlimitedTimeFingerprint.method.addInstructions(
            0,
            """
            return-void
            """.trimIndent(),
        )
    }
}
