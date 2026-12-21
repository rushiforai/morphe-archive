package app.template.patches.drtv.player

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_DRTV
import com.android.tools.smali.dexlib2.Opcode

/**
 * At the end of an episode the end board counts down and then starts the next episode
 * (chainplay). The app stops doing that once nobody has touched the player for a while: two
 * PlayerViewModel checks compare now - lastInteraction against the server's chainPlayTimeout.
 *
 * 1. chainplayTimedOut() answers false. Its only caller, shouldShowChainplayCountdown, otherwise
 *    hides the countdown, and without the countdown the next episode never starts.
 * 2. shouldAutoPlayNextEpisode() loses only its inactivity comparison (the if-gtz after the one
 *    cmp-long becomes a nop). The next-item and countdown > 0 checks stay, so episodes without a
 *    next item, or a server countdown of 0, still stop.
 *
 * Everything else in shouldShowChainplayCountdown stays: the kids-profile Autoplay setting
 * (isAutoplayEnabled), the episode type, entitlement and offline chainplay checks.
 *
 * See COMPATIBILITY_DRTV for the verified version.
 */
@Suppress("unused")
val keepAutoplayingPatch = bytecodePatch(
    name = "Keep autoplaying episodes",
    description = "Keeps playing the next episode when you have not touched the player for a while.",
) {
    compatibleWith(COMPATIBILITY_DRTV)

    execute {
        // 1. The countdown is never hidden for inactivity.
        ChainplayTimedOutFingerprint.method.returnEarly(false)

        // 2. The end-of-playback check no longer jumps to "false" for inactivity.
        val method = ShouldAutoPlayNextEpisodeFingerprint.method
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
        val compares = insns.indices.filter { insns[it].opcode == Opcode.CMP_LONG }
        val compare = compares.singleOrNull() ?: throw PatchException(
            "${method.definingClass}->${method.name}: expected one cmp-long, found ${compares.size}",
        )
        if (insns.getOrNull(compare + 1)?.opcode != Opcode.IF_GTZ) {
            throw PatchException(
                "${method.definingClass}->${method.name}: expected if-gtz after cmp-long, got ${insns.getOrNull(compare + 1)?.opcode}",
            )
        }
        method.replaceInstruction(compare + 1, "nop")
    }
}
