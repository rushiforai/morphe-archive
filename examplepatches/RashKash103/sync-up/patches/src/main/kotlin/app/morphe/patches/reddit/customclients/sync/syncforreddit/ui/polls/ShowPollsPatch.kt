package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.polls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.rich.richContent
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/polls/Polls;"

private const val NOTICE_METHOD = "notice(Lorg/json/JSONObject;)V"

private const val BODY_METHOD =
    "body(Landroid/content/ContentValues;Ljava/lang/String;)Ljava/lang/String;"

private const val BUILT_BODY = "selftext_processed"

@Suppress("unused")
val showPollsPatch = bytecodePatch(
    name = "Show polls",
    description = "Draws a poll's options, what each has been given, and when voting closes " +
            "under the post, with a link out to vote. Sync otherwise shows a poll as an empty " +
            "post.",
    default = true,
) {
    category("6. Text")

    dependsOn(sharedExtensionPatch, richContent)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        postParserFingerprint.method.apply {
            // Each path that stores a built body does it the same way, as a pair: the name of
            // the column, then the put that takes it. There are three, one per kind of post the
            // parser knows, so the poll is added in front of each rather than at the one place
            // that happens to be a poll's.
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
                    // The values being built and the body about to go into them, read off the
                    // instruction itself rather than assumed: this method runs to nearly five
                    // thousand instructions and reuses its registers freely, so the only place
                    // either can be known is where it is used.
                    add(Triple(index, put.registerC, put.registerE))
                }
            }

            if (sites.isEmpty()) {
                throw PatchException("Found nowhere that a post's body is stored")
            }

            // Backwards, so that inserting in front of one site leaves the next one's index
            // where it was.
            sites.sortedByDescending { it.first }.forEach { (index, values, body) ->
                if (values > 15 || body > 15) {
                    throw PatchException(
                        "A post's body is built in v$body of v$values, which a call cannot reach"
                    )
                }

                addInstructions(
                    index,
                    """
                        invoke-static { v$values, v$body }, $EXTENSION_CLASS_DESCRIPTOR->$BODY_METHOD
                        move-result-object v$body
                    """
                )
            }

            // Read the post where the parser first reads it itself, which is the id it keys the
            // row on. Anchoring there rather than at the start of the method settles two things
            // at once: every path that reaches it is a post actually being parsed, the method
            // having already turned back for the kinds it does not handle, and the register
            // holding the post is the one that instruction is about to read it out of. The
            // parameter it arrived in cannot be used — a call written against p2 is refused by
            // the assembler, which builds a method of its own around the instruction.
            val read = indexOfFirstInstructionOrThrow {
                val reference = getReference<MethodReference>()
                reference?.definingClass == "Lorg/json/JSONObject;" && reference.name == "getString"
            }

            val post = getInstruction<FiveRegisterInstruction>(read).registerC
            if (post > 15) {
                throw PatchException("The post is read out of v$post, which a call cannot reach")
            }

            addInstructions(
                read,
                "invoke-static { v$post }, $EXTENSION_CLASS_DESCRIPTOR->$NOTICE_METHOD"
            )
        }
    }
}
