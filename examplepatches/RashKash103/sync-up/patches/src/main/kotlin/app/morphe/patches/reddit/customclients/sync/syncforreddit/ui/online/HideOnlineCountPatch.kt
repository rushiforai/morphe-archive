package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.online

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val DESCRIPTION =
    "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/other/LargeToolbarDescription;"

/**
 * Reddit stopped sending `accounts_active` in a subreddit's `about`, so Sync's figure for how
 * many are online reads 0 on every subreddit. `J(subscribers, online)` writes both figures into
 * the header and the About page; the online half, from its separator to the number, is skipped
 * where the number is 0, which is now always.
 */
@Suppress("unused")
val hideOnlineCountPatch = bytecodePatch(
    name = "Hide the online count",
    description = "Takes the number of people online off a subreddit's header and About page, " +
            "since Reddit no longer sends it and Sync shows 0.",
    default = true,
) {
    category("4. Feed")

    compatibleWith(*SyncForRedditCompatible)

    execute {
        val method = mutableClassDefBy(DESCRIPTION).methods.firstOrNull {
            it.name == "J" && it.parameterTypes.map { type -> type.toString() } == listOf("I", "I")
        } ?: throw PatchException("Sync no longer writes a subreddit's counts")
        val list = method.instructions.toList()
        fun string(at: Int) = list[at].takeIf { it.opcode == Opcode.CONST_STRING }
            ?.getReference<StringReference>()?.string
        val online = list.indices.firstOrNull { string(it) == "online" }
            ?: throw PatchException("Sync no longer shows who is online")
        val separator = (online downTo 0).firstOrNull { string(it) == "  " }
            ?: throw PatchException("Sync no longer separates the two counts")
        val done = list.indices.lastOrNull {
            list[it].opcode == Opcode.INVOKE_VIRTUAL &&
                list[it].getReference<MethodReference>()?.let { r -> r.name == "F" &&
                    r.parameterTypes.isEmpty() } == true
        } ?: throw PatchException("Sync no longer sets the counts it writes")
        method.addInstructionsWithLabels(separator, "if-lez p2, :skip",
            ExternalLabel("skip", method.getInstruction(done)))
    }
}
