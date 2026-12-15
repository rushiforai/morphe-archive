package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.selftext

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SHEET =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/bottom/material_dialogs/base/AbstractSelectionDialogBottomSheet;"

/**
 * The post menu's *Copy...* sheet. It offers *Copy selftext* to a text post and *Copy link* to
 * anything else, so the text written under a picture or a link could not be copied at all.
 */
internal val copyMenuFingerprint = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Copy title", "Copy selftext", "Copy link", "Copy username"),
)

@Suppress("unused")
val copyPostTextPatch = bytecodePatch(
    name = "Copy the text of any post",
    description = "Adds Copy selftext to the Copy menu of a picture or link post that has text, " +
            "as Sync offers on a text post.",
    default = true,
) {
    category("6. Text")

    // Brings the Sync Up credits with it, as every patch does.
    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        copyMenuFingerprint.method.apply {
            fun calls(at: Int, named: String) =
                getInstruction(at).getReference<MethodReference>()?.name == named

            // The entry Sync builds for the text, by the words it carries.
            val words = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    it.getReference<StringReference>()?.string == "Copy selftext"
            }
            val kept = (words until instructions.size).first {
                getInstruction(it).opcode == Opcode.IPUT_OBJECT
            }
            val entry = getInstruction(kept).getReference<FieldReference>()
                ?: throw PatchException("The Copy menu no longer keeps its text entry")

            // Sync adds either the text or the link, and the branch adding the text jumps over
            // the one adding the link. The link's own entry is what follows that jump.
            val jump = instructions.indexOfFirst { it.opcode == Opcode.GOTO || it.opcode == Opcode.GOTO_16 }
            if (jump < 0) {
                throw PatchException("The Copy menu no longer chooses between the text and the link")
            }
            val linkAdded = (jump until instructions.size).first { calls(it, "t4") }
            val post = instructions.withIndex().first { (_, instruction) ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.getReference<FieldReference>()?.type == "Lxa/d;"
            }.value.getReference<FieldReference>()!!

            // Straight after the link is added, the text is offered too wherever there is any.
            // Inserted where the jump from the text post lands, so a text post steps over it and
            // is offered its text once, as before.
            val after = getInstruction(linkAdded + 1)
            addInstructionsWithLabels(
                linkAdded + 1,
                """
                iget-object v0, p0, $post
                invoke-virtual { v0 }, Lxa/d;->N0()Ljava/lang/String;
                move-result-object v0
                invoke-static { v0 }, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v0
                if-nez v0, :no_text
                iget-object v0, p0, $entry
                invoke-virtual { p0, v0 }, $SHEET->t4(${entry.type})${entry.type}
                """,
                ExternalLabel("no_text", after),
            )
        }
    }
}
