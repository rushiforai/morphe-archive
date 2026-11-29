package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.interactive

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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/interactive/InteractivePosts;"

private const val BODY_METHOD = "body(Ljava/lang/String;)Ljava/lang/String;"

private const val BUILT_BODY = "selftext_processed"

@Suppress("unused")
val tidyInteractivePostsPatch = bytecodePatch(
    name = "Tidy interactive posts",
    description = "Replaces the notice Reddit leaves on a post Sync cannot draw — a game or " +
            "another interactive post — with one line saying what it is and a link to open it.",
    default = true,
) {
    category("6. Text")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        buildPostBodyFingerprint.method.apply {
            // Each path that stores a built body does it the same way, as a pair: the name of
            // the column, then the put that takes it. There are three, one per kind of post the
            // parser knows.
            val sites = buildList {
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING) return@forEachIndexed
                    if (instruction.getReference<StringReference>()?.string != BUILT_BODY) {
                        return@forEachIndexed
                    }

                    val put = getInstruction(index + 1)
                    val reference = put.getReference<MethodReference>() ?: return@forEachIndexed
                    if (reference.definingClass != "Landroid/content/ContentValues;" ||
                        reference.name != "put" ||
                        reference.parameterTypes.size != 2
                    ) {
                        return@forEachIndexed
                    }

                    put as FiveRegisterInstruction
                    // Read off the instruction itself rather than assumed: this method runs to
                    // nearly five thousand instructions and reuses its registers freely.
                    add(index to put.registerE)
                }
            }

            if (sites.isEmpty()) {
                throw PatchException("Found nowhere that a post's body is stored")
            }

            // Backwards, so that inserting in front of one site leaves the next one's index
            // where it was.
            sites.sortedByDescending { it.first }.forEach { (index, body) ->
                if (body > 15) {
                    throw PatchException(
                        "A post's body is built in v$body, which a call cannot reach"
                    )
                }

                addInstructions(
                    index,
                    """
                        invoke-static { v$body }, $EXTENSION_CLASS_DESCRIPTOR->$BODY_METHOD
                        move-result-object v$body
                    """
                )
            }
        }
    }
}
