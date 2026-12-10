package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.messages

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
    "Lapp/morphe/extension/syncforreddit/ui/messages/Messages;"

private const val SUBJECT_METHOD =
    "subjectFor(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val sendWithoutSubjectPatch = bytecodePatch(
    name = "Send a message without a subject",
    description = "Sends a message to a person without asking for a subject, which Reddit " +
            "never shows: a new message arrives as a Reddit Chat message. A message to a " +
            "subreddit's moderators still asks, since that one is what they see in their queue.",
    default = true,
) {
    category("1. Essentials")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        sendMessageFingerprint.method.apply {
            // The editor reads the subject, and refuses where it is empty. The refusal is found
            // by the words it puts on the field, and the check by what stands in front of it.
            val refuses = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                        it.getReference<StringReference>()?.string == "Enter a subject"
            }
            if (refuses < 0) {
                throw PatchException("The editor never asks for a subject")
            }

            val asks = (refuses downTo 0).first { index ->
                getInstruction(index).getReference<MethodReference>()?.name == "isEmpty"
            }
            // isEmpty is handed the subject it is about to judge.
            val subject = getInstruction<FiveRegisterInstruction>(asks).registerC

            // Who it is going to is judged the same way a few instructions earlier, and is not
            // written to in between, which is what makes it safe to read here.
            val toWhom = (asks - 1 downTo 0).asSequence()
                .filter { getInstruction(it).getReference<MethodReference>()?.name == "isEmpty" }
                .map { getInstruction<FiveRegisterInstruction>(it).registerC }
                .firstOrNull { it != subject }
                ?: throw PatchException("The editor never checks who the message is for")

            if (subject > 15 || toWhom > 15) {
                throw PatchException("The message is built in registers a call cannot reach")
            }

            addInstructions(
                asks,
                """
                    invoke-static { v$subject, v$toWhom }, $EXTENSION_CLASS_DESCRIPTOR->$SUBJECT_METHOD
                    move-result-object v$subject
                """
            )
        }
    }
}
