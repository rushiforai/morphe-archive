package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.sort

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/sort/SubredditSorts;"

private const val SORT_METHOD =
    "sortFor(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val subredditCommentSortPatch = bytecodePatch(
    name = "Sort comments the way the subreddit asks",
    description = "Reads a thread's comments in the sort its subreddit asks for, where your " +
            "own sort is set to Suggested. Sync asks for no sort at all then, which lets only " +
            "the post's own suggestion count and never the subreddit's.",
    default = true,
) {
    category("4. Feed")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        commentsAddressFingerprint.method.apply {
            // Where the reader's own sort is compared against "suggested". Everything needed is
            // in hand at that point: the sort about to be judged, and the subreddit that was
            // written into the address a few instructions earlier.
            val compares = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                        it.getReference<StringReference>()?.string == "suggested"
            }
            if (compares < 0) {
                throw PatchException("The address never defers to a suggestion")
            }

            val sort = getInstruction<FiveRegisterInstruction>(compares + 1).registerD

            // The subreddit is the one written in after "r/", which is the only place it is
            // put into the address.
            val named = instructions.withIndex().take(compares)
                .filter { (index, instruction) ->
                    instruction.opcode == Opcode.CONST_STRING &&
                            instruction.getReference<StringReference>()?.string == "r/" &&
                            index + 2 < compares
                }
                .map { (index, _) -> getInstruction<FiveRegisterInstruction>(index + 2).registerD }
                .firstOrNull()
                ?: throw PatchException("The address never names a subreddit")

            if (sort > 15 || named > 15) {
                throw PatchException("The address is built in registers a call cannot reach")
            }

            addInstructions(
                compares,
                """
                    invoke-static { v$sort, v$named }, $EXTENSION_CLASS_DESCRIPTOR->$SORT_METHOD
                    move-result-object v$sort
                """
            )
        }
    }
}
