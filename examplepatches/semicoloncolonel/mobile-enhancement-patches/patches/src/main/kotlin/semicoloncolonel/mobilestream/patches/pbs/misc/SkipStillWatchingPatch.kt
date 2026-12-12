package semicoloncolonel.mobilestream.patches.pbs.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import semicoloncolonel.mobilestream.patches.pbs.shared.Constants

// PBS 5.27.0 asks "Still watching?" before it starts the next video once two
// hours have passed since the last touch. ExoPlayerActivity's static
// initializer stores the two hours (7200000 ms) in a static long, and the
// up-next handler (player/e$d) shows the llStillWatching overlay instead of
// the next video when the time since the last touch is greater than it.
//
// The constant is replaced with Long.MAX_VALUE, so the elapsed time never
// passes it and the next video starts as usual. ExoPlayerActivity keeps its
// name in PBS builds; the constant is found by its value.

private const val STILL_WATCHING_MS = 7_200_000L

internal object ExoPlayerActivityInitFingerprint : Fingerprint(
    definingClass = "Lcom/pbs/video/player/ExoPlayerActivity;",
    name = "<clinit>",
    custom = { method, _ ->
        method.implementation?.instructions?.any { it.wideLiteral() == STILL_WATCHING_MS } == true
    },
)

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.wideLiteral(): Long? = when (this) {
    is WideLiteralInstruction -> wideLiteral
    is NarrowLiteralInstruction -> narrowLiteral.toLong()
    else -> null
}

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Still watching (experimental)",
    description = "Starts the next video without asking whether you are still watching. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        ExoPlayerActivityInitFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val index = instructions.indexOfFirst { it.wideLiteral() == STILL_WATCHING_MS }
            if (index < 0) throw PatchException("Still watching timeout not found")
            val register = (instructions[index] as OneRegisterInstruction).registerA
            replaceInstruction(index, "const-wide v$register, 0x7fffffffffffffffL")
        }
    }
}
