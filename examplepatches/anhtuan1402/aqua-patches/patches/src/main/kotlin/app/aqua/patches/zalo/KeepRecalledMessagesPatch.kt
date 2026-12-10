package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MESSAGE_ID_CLASS = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"
private const val CHAT_ROW_CLASS = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"

private object IncomingUndoFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "UNDO"),
        string("SpecialMessageProcessor"),
    ),
)

private object IncomingDeleteControlFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "DFE"),
        string("CLIENT_CONTROL_NOTIF_DELETE_MSG"),
    ),
)

@Suppress("unused")
val keepRecalledMessagesPatch = patch(
    name = "Keep recalled messages",
    description = "Keep and restore received messages (including live and offline/deferred recalls) with a clear recalled badge beside the sent time when enabled in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(IncomingUndoFingerprint.matchAll(1..1).size == 1)
        check(IncomingDeleteControlFingerprint.matchAll(1..1).size == 1)
        val undo = IncomingUndoFingerprint.method
        val control = IncomingDeleteControlFingerprint.method
        check(undo.definingClass == control.definingClass)

        val message = undo.parameters.single().type
        check(control.parameters.size == 3 && control.parameters[0].type == message)
        val deletePayloadType = control.parameters[1].type
        val controlEvent = control.parameters[2].type
        check(undo.implementation!!.registerCount - undo.parameters.size - 1 >= 2)
        check(control.implementation!!.registerCount - control.parameters.size - 1 >= 2)

        val undoFieldReads = undo.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
        val senderField = undoFieldReads.first {
            it.definingClass == message && it.type == "Ljava/lang/String;"
        }
        val undoHolderField = undoFieldReads.first {
            it.definingClass == message && it.type != "Ljava/lang/String;" && it.type != MESSAGE_ID_CLASS
        }
        val undoTargetIdField = undoFieldReads.first {
            it.definingClass == undoHolderField.type && it.type == "Ljava/lang/Object;"
        }
        val controlTargetIdField = control.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == controlEvent && it.type == MESSAGE_ID_CLASS }

        listOf(undo, control).forEachIndexed { eventType, method ->
            val originalStart = method.implementation!!.instructions.first()
            val targetId = if (eventType == 0) {
                """
                    iget-object v0, p1, $undoHolderField
                    if-eqz v0, :aqua_skip_marker
                    iget-object v0, v0, $undoTargetIdField
                """.trimIndent()
            } else {
                """
                    iget-object v0, p3, $controlTargetIdField
                """.trimIndent()
            }
            method.addInstructions(
                0,
                """
                    iget-object v0, p1, $senderField
                    const/4 v1, $eventType
                    invoke-static {v0, v1}, $RECALLED_MESSAGES->shouldKeepIncomingRecall(Ljava/lang/String;I)Z
                    move-result v0
                    if-eqz v0, :aqua_original_recall
                    $targetId
                    invoke-static {v0}, $RECALLED_MESSAGES->markIncomingRecall(Ljava/lang/Object;)V
                    :aqua_skip_marker
                    return-void
                """.trimIndent(),
                ExternalLabel("aqua_original_recall", originalStart),
            )
        }

        // Also intercept batch / offline deferred DELETE_FOR_EVERYONE recalls before they queue DB deletions.
        val deleteBatch = mutableClassDefBy(undo.definingClass).methods.single {
            it.name == "b" && it.parameterTypes == listOf(message, "Z") && it.returnType == "V"
        }
        check(deleteBatch.implementation!!.registerCount - deleteBatch.parameters.size - 1 >= 4)
        val batchInsns = deleteBatch.implementation!!.instructions.toList()
        val deletePayloadField = batchInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == message && it.type == deletePayloadType }
        val dfeTypeField = batchInsns
            .filter { it.opcode == Opcode.IGET }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == deletePayloadType && it.type == "I" }
        val deleteItemsField = batchInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .first { it.definingClass == deletePayloadType && it.type == "Ljava/util/ArrayList;" }
        val batchOriginalStart = batchInsns.first()
        deleteBatch.addInstructions(
            0,
            """
                move-object/from16 v3, p1
                iget-object v0, v3, $deletePayloadField
                if-eqz v0, :aqua_original_delete_batch
                iget v1, v0, $dfeTypeField
                const/4 v2, 0x1
                if-ne v1, v2, :aqua_original_delete_batch
                iget-object v2, v0, $deleteItemsField
                iget-object v0, v3, $senderField
                invoke-static {v0, v2}, $RECALLED_MESSAGES->handleIncomingDeleteBatch(Ljava/lang/String;Ljava/util/List;)Z
                move-result v0
                if-eqz v0, :aqua_original_delete_batch
                return-void
            """.trimIndent(),
            ExternalLabel("aqua_original_delete_batch", batchOriginalStart),
        )

        val row = mutableClassDefBy(CHAT_ROW_CLASS)
        val timeText = row.methods.single {
            it.name == "getCurrentTimeText" && it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/lang/String;"
        }
        var wrapped = 0
        var timeTextField: FieldReference? = null
        row.methods.filter { it.implementation != null && it != timeText }.forEach { caller ->
            val list = caller.implementation!!.instructions.toList()
            list.indices.reversed().forEach { index ->
                val invoke = list[index] as? FiveRegisterInstruction ?: return@forEach
                val ref = (invoke as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (ref.definingClass != CHAT_ROW_CLASS ||
                    ref.name != "getCurrentTimeText" || ref.parameterTypes.isNotEmpty()
                ) return@forEach
                val result = list[index + 1]
                check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
                val resultRegister = (result as OneRegisterInstruction).registerA
                check(invoke.registerCount == 1 && invoke.registerC != resultRegister)
                if (index + 2 < list.size && list[index + 2].opcode == Opcode.IPUT_OBJECT) {
                    val field = (list[index + 2] as ReferenceInstruction).reference as FieldReference
                    if (field.definingClass == CHAT_ROW_CLASS && field.type == "Ljava/lang/String;") {
                        timeTextField = field
                    }
                }
                caller.addInstructions(
                    index + 2,
                    """
                        invoke-static {v${invoke.registerC}, v$resultRegister}, $RECALLED_MESSAGES->formatRecallTime(Landroid/view/View;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$resultRegister
                    """.trimIndent(),
                )
                wrapped++
            }
        }
        check(wrapped == 2) { "Expected two getCurrentTimeText call sites, found $wrapped" }
        val resolvedTimeField = checkNotNull(timeTextField) { "Failed to resolve ChatRow time text field" }

        // Hook Canvas.drawText calls that render the timestamp field so recalled messages get a clear pill badge.
        var drawSites = 0
        row.methods.filter {
            it.implementation != null && it.parameterTypes.firstOrNull() == "Landroid/graphics/Canvas;"
        }.forEach { drawMethod ->
            val insns = drawMethod.implementation!!.instructions.toList()
            insns.indices.reversed().forEach { idx ->
                val invoke = insns[idx] as? FiveRegisterInstruction ?: return@forEach
                if (invoke.opcode != Opcode.INVOKE_VIRTUAL || invoke.registerCount != 5) return@forEach
                val ref = (invoke as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (ref.definingClass != "Landroid/graphics/Canvas;" ||
                    ref.name != "drawText" ||
                    ref.parameterTypes != listOf("Ljava/lang/String;", "F", "F", "Landroid/graphics/Paint;")
                ) return@forEach

                val textReg = invoke.registerD
                val loadsTimeField = (maxOf(0, idx - 8) until idx).any { prev ->
                    val candidate = insns[prev]
                    candidate.opcode == Opcode.IGET_OBJECT &&
                        (candidate as OneRegisterInstruction).registerA == textReg &&
                        (candidate as ReferenceInstruction).reference == resolvedTimeField
                }
                if (!loadsTimeField) return@forEach

                drawMethod.replaceInstruction(
                    idx,
                    "invoke-static {v${invoke.registerC}, v${invoke.registerD}, v${invoke.registerE}, v${invoke.registerF}, v${invoke.registerG}}, " +
                        "$RECALLED_MESSAGES->drawTimeText(Landroid/graphics/Canvas;Ljava/lang/String;FFLandroid/graphics/Paint;)V",
                )
                drawSites++
            }
        }
        check(drawSites == 2) { "Expected two ChatRow timestamp drawText sites, found $drawSites" }

        val timeVisible = row.methods.single { method ->
            val impl = method.implementation ?: return@single false
            val instructions = impl.instructions.toList()
            method.name == "E" &&
                method.parameterTypes.size == 1 &&
                method.returnType == "Z" &&
                impl.registerCount == 2 &&
                instructions.size >= 2 &&
                instructions[0].opcode == Opcode.IGET_BOOLEAN &&
                (instructions[0] as OneRegisterInstruction).registerA == 1 &&
                instructions[1].opcode == Opcode.IF_NEZ &&
                (instructions[1] as OneRegisterInstruction).registerA == 1
        }
        val rowStyle = timeVisible.parameterTypes.single().toString()
        val list = timeVisible.implementation!!.instructions.toList()
        timeVisible.addInstructions(
            2,
            """
                invoke-static {p0}, $RECALLED_MESSAGES->hasRecallLabel(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :aqua_original_time_visibility
                return v1
            """.trimIndent(),
            ExternalLabel("aqua_original_time_visibility", list[2]),
        )

        val bind = row.methods.single {
            it.name == "p2" && it.parameterTypes == listOf(message, rowStyle) && it.returnType == "V"
        }
        bind.addInstructions(0, "invoke-static {p0}, $RECALLED_MESSAGES->trackRecallRow(Landroid/view/View;)V")

        attachAquaSettings("attachRecalledMessages")
    }
}
