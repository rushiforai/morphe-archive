package io.github.atharvsshete.patches.signal.conversation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL

private const val MENU_PROVIDER = "Lorg/thoughtcrime/securesms/conversation/ConversationOptionsMenu\$Provider;"
private const val EXPORTER = "Lorg/thoughtcrime/securesms/conversation/plaintext/PlaintextExportRepository;"
private const val MMS_RECORD = "Lorg/thoughtcrime/securesms/database/model/MmsMessageRecord;"
private const val MESSAGE_ID = "Lorg/thoughtcrime/securesms/database/model/MessageId;"
private const val REACTION_TABLE = "Lorg/thoughtcrime/securesms/database/ReactionTable;"
private const val RECIPIENT_ID = "Lorg/signal/core/models/recipients/RecipientId;"
private const val DATABASE = "Lorg/thoughtcrime/securesms/database/SignalDatabase;"
private const val WRITER = "Ljava/io/BufferedWriter;"

@Suppress("unused")
val exportConversationPatch = patch(
    name = "Export a chat with media",
    description = "Enables Signal's per-chat ZIP export and adds reactions and edited-message labels to the transcript.",
    default = false
) {
    compatibleWith(COMPATIBILITY_SIGNAL)

    execute {
        val menu = mutableClassDefByOrNull(MENU_PROVIDER)?.methods?.singleOrNull {
            it.name == "onCreateMenu" && it.parameterTypes == listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;")
        } ?: throw PatchException("Could not find Signal's conversation menu.")
        val instructions = menu.implementation?.instructions
            ?: throw PatchException("Signal's conversation menu has no implementation.")
        val exportItemIndex = instructions.indices.singleOrNull { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            val next = (instructions.getOrNull(index + 1) as? ReferenceInstruction)?.reference as? MethodReference
            field?.name == "menu_export" && next?.definingClass == MENU_PROVIDER && next.name == "hideMenuItem"
        } ?: throw PatchException("Could not find the export menu visibility gate.")
        menu.replaceInstruction(exportItemIndex + 1, BuilderInstruction10x(Opcode.NOP))

        val exporter = mutableClassDefByOrNull(EXPORTER)
            ?: throw PatchException("Could not find Signal's chat exporter.")
        val exportMethod = exporter.methods.singleOrNull { it.name == "export" && it.returnType == "Z" }
            ?: throw PatchException("Could not find Signal's conversation export method.")
        val exportInstructions = exportMethod.implementation?.instructions
            ?: throw PatchException("Signal's conversation export method has no implementation.")
        val writeMessageIndex = exportInstructions.indices.singleOrNull { index ->
            val instruction = exportInstructions[index]
            val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE && target?.definingClass == EXPORTER &&
                target.name.startsWith("writeMessage\$") &&
                target.parameterTypes.take(3) == listOf(WRITER, "Landroid/content/Context;", MMS_RECORD)
        } ?: throw PatchException("Could not find Signal's transcript writer.")

        val appendContext = exporter.addSmaliMethod(
            name = "lumenAppendMessageContext",
            parameters = listOf(WRITER, "Landroid/content/Context;", MMS_RECORD),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 8,
            instructions = """
                invoke-virtual {p2}, $MESSAGE_RECORD->isUpdate()Z
                move-result v0
                if-nez v0, :done
                invoke-virtual {p2}, $MESSAGE_RECORD->isRemoteDelete()Z
                move-result v0
                if-nez v0, :done
                invoke-virtual {p2}, $MESSAGE_RECORD->isViewOnce()Z
                move-result v0
                if-nez v0, :done

                invoke-virtual {p2}, $MESSAGE_RECORD->isEditMessage()Z
                move-result v0
                if-eqz v0, :reactions
                const-string v0, "  (Edited)"
                invoke-virtual {p0, v0}, $WRITER->write(Ljava/lang/String;)V
                invoke-virtual {p0}, $WRITER->newLine()V

                :reactions
                invoke-static {}, $DATABASE->reactions()$REACTION_TABLE
                move-result-object v0
                invoke-virtual {p2}, $MESSAGE_RECORD->getId()J
                move-result-wide v1
                new-instance v3, $MESSAGE_ID
                invoke-direct {v3, v1, v2}, $MESSAGE_ID-><init>(J)V
                invoke-virtual {v0, v3}, $REACTION_TABLE->getReactions($MESSAGE_ID)Ljava/util/List;
                move-result-object v0
                invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v0

                :next
                invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
                move-result v1
                if-eqz v1, :done
                invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $REACTION_RECORD
                invoke-virtual {v1}, $REACTION_RECORD->getAuthor()$RECIPIENT_ID
                move-result-object v2
                invoke-static {v2}, $RECIPIENT->resolved($RECIPIENT_ID)$RECIPIENT
                move-result-object v2
                invoke-virtual {v2, p1}, $RECIPIENT->getDisplayName(Landroid/content/Context;)Ljava/lang/String;
                move-result-object v2

                const-string v3, "  Reaction from "
                invoke-virtual {p0, v3}, $WRITER->write(Ljava/lang/String;)V
                invoke-virtual {p0, v2}, $WRITER->write(Ljava/lang/String;)V
                const-string v3, " "
                invoke-virtual {p0, v3}, $WRITER->write(Ljava/lang/String;)V
                invoke-virtual {v1}, $REACTION_RECORD->getEmoji()Ljava/lang/String;
                move-result-object v3
                invoke-virtual {p0, v3}, $WRITER->write(Ljava/lang/String;)V
                invoke-virtual {p0}, $WRITER->newLine()V
                goto :next

                :done
                return-void
            """
        )

        val receiver = (exportInstructions[writeMessageIndex] as RegisterRangeInstruction).startRegister
        exportMethod.addInstruction(
            writeMessageIndex + 1,
            "invoke-static/range {v${receiver + 1} .. v${receiver + 3}}, $appendContext"
        )
    }
}
