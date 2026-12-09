package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference


// 26.11.01: the "msgActionUndo" log string is gone; the undo handler is now
// SpecialMessageProcessor.e(vv3), identified by the UNDO enum read plus its logger tag.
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
    description = "Keep received messages and locally available photos after another user recalls them, when enabled in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.KEEP_RECALLED_MESSAGES)
        check(IncomingUndoFingerprint.matchAll(1..1).size == 1)
        check(IncomingDeleteControlFingerprint.matchAll(1..1).size == 1)
        val undo = IncomingUndoFingerprint.method
        val control = IncomingDeleteControlFingerprint.method
        check(undo.definingClass == control.definingClass)

        // 26.12.01 obfuscated app types: message (h04), control payload (z04), control event (kh7), bind style (sy3), undo target wrapper (k4c).
        val message = "Lh04;"
        val controlPayload = "Lz04;"
        val controlEvent = "Lkh7;"
        val rowStyle = "Lsy3;"
        val undoWrapper = "Lk4c;"
        check(undo.parameters.map { it.type } == listOf(message))
        check(control.parameters.map { it.type } == listOf(message, controlPayload, controlEvent))
        check(undo.implementation!!.registerCount >= 13)
        check(control.implementation!!.registerCount >= 15)

        listOf(undo, control).forEachIndexed { eventType, method ->
            val originalStart = method.implementation!!.instructions.first()
            val targetId = if (eventType == 0) """
                iget-object v0, p1, $message->H1:$undoWrapper
                if-eqz v0, :zaxor_skip_marker
                iget-object v0, v0, $undoWrapper->c:Ljava/lang/Object;
            """.trimIndent() else """
                iget-object v0, p3, $controlEvent->b:Lcom/zing/zalo/data/entity/chat/message/MessageId;
            """.trimIndent()
            method.addInstructionsWithLabels(0, """
                iget-object v0, p1, $message->c:Ljava/lang/String;
                const/4 v1, $eventType
                invoke-static {v0, v1}, $RECALLED_MESSAGES->shouldKeepIncomingRecall(Ljava/lang/String;I)Z
                move-result v0
                if-eqz v0, :zaxor_original_recall
                $targetId
                const/4 v1, $eventType
                move-object/from16 v2, p0
                move-object/from16 v3, p1
                invoke-static {v2, v0, v3, v1}, $RECALLED_MESSAGES->markIncomingRecall(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
                :zaxor_skip_marker
                return-void
            """.trimIndent(), ExternalLabel("zaxor_original_recall", originalStart))
        }

        // Intercept deferred batch delete-control commands (SpecialMessageProcessor.b(Lh04;, Z) with Z=true)
        // after Zalo has authenticated, ACKed, and parsed the server packet: record every target in
        // RecallHistory & RecalledMessages and return early so deferred deletions never wipe kept messages.
        // b has 20 registers (locals=17, p0=v17, p1=v18, p2=v19), so invoke-static/range {p0 .. p2} + v0 is safe.
        val deleteBatch = mutableClassDefBy(undo.definingClass).methods.single {
            it.name == "b" && it.parameterTypes == listOf(message, "Z") && it.returnType == "V"
        }
        check(deleteBatch.implementation!!.registerCount >= 4)
        val deleteBatchFirst = deleteBatch.implementation!!.instructions.first()
        deleteBatch.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p2}, $RECALLED_MESSAGES->interceptDeferredDeleteBatch(Ljava/lang/Object;Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :zaxor_original_delete_batch
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_original_delete_batch", deleteBatchFirst),
        )

        val row = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRow;")
        val timeText = row.methods.single {
            it.name == "getCurrentTimeText" && it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/lang/String;"
        }
        // 26.11.01: getCurrentTimeText reuses p0's register, so `this` is gone at its returns.
        // Wrap the private method's two call sites (dedup check and row bind) instead.
        var wrapped = 0
        val timeTextCallers = LinkedHashSet<MutableMethod>()
        row.methods.filter { it.implementation != null && it != timeText }.forEach { caller ->
            val list = caller.implementation!!.instructions.toList()
            list.indices.reversed().forEach { index ->
                val invoke = list[index] as? FiveRegisterInstruction ?: return@forEach
                val ref = (invoke as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEach
                if (ref.definingClass != "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;" ||
                    ref.name != "getCurrentTimeText" || ref.parameterTypes.isNotEmpty()) return@forEach
                val result = list[index + 1]
                check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
                val resultRegister = (result as OneRegisterInstruction).registerA
                check(invoke.registerCount == 1 && invoke.registerC != resultRegister)
                caller.addInstructions(index + 2, """
                    invoke-static {v${invoke.registerC}, v$resultRegister}, $RECALLED_MESSAGES->formatRecallTime(Landroid/view/View;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$resultRegister
                """.trimIndent())
                timeTextCallers += caller
                wrapped++
            }
        }
        check(wrapped == 2) { "Expected two getCurrentTimeText call sites, found $wrapped" }

        val timeVisible = row.methods.single {
            it.name == "E" && it.parameterTypes == listOf(rowStyle) && it.returnType == "Z"
        }
        // 26.11.01: E has no spare registers (v0=this, v1=style). Its first two instructions are
        // `iget-boolean v1, v1, style.f` / `if-nez v1, :true`; after those v1 is dead, so the
        // recall check slots in there (equivalent: the original already returns true when f is set).
        check(timeVisible.implementation!!.registerCount == 2)
        val list = timeVisible.implementation!!.instructions.toList()
        check(list[0].opcode == Opcode.IGET_BOOLEAN && (list[0] as OneRegisterInstruction).registerA == 1)
        check(list[1].opcode == Opcode.IF_NEZ && (list[1] as OneRegisterInstruction).registerA == 1)
        timeVisible.addInstructionsWithLabels(2, """
            invoke-static {p0}, $RECALLED_MESSAGES->hasRecallLabel(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :zaxor_original_time_visibility
            return v1
        """.trimIndent(), ExternalLabel("zaxor_original_time_visibility", list[2]))

        val bind = row.methods.single {
            it.name == "p2" && it.parameterTypes == listOf(message, rowStyle) && it.returnType == "V"
        }
        bind.addInstructions(0, "invoke-static {p0}, $RECALLED_MESSAGES->trackRecallRow(Landroid/view/View;)V")

        // Highlight the recalled label in ChatRow's footer draw method c0(Canvas, boolean):
        // branch 0 draws inside the bubble (T6), branch 1 draws on the dark media pill (V6).
        val drawFooter = row.methods.single {
            it.name == "c0" && it.parameterTypes == listOf("Landroid/graphics/Canvas;", "Z") && it.returnType == "V"
        }
        val footerInsns = drawFooter.implementation!!.instructions.toList()
        val drawTextIndices = footerInsns.indices.filter { idx ->
            val ref = (footerInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            ref.definingClass == "Landroid/graphics/Canvas;" &&
                ref.name == "drawText" &&
                ref.parameterTypes == listOf("Ljava/lang/String;", "F", "F", "Landroid/graphics/Paint;")
        }
        check(drawTextIndices.size == 2) { "Expected 2 Canvas.drawText sites in ChatRow.c0, found ${drawTextIndices.size}" }
        check(drawFooter.implementation!!.registerCount == 8) { "Unexpected register count in ChatRow.c0" }
        for ((branchIdx, drawIdx) in drawTextIndices.withIndex().reversed()) {
            val call = footerInsns[drawIdx] as FiveRegisterInstruction
            check(call.registerCount == 5)
            val onPillFlag = if (branchIdx == 0) 0 else 1
            // v4 is dead at both drawText sites in ChatRow.c0 (reloaded at R2 iget before use).
            drawFooter.replaceInstruction(
                drawIdx,
                "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, v${call.registerG}}, " +
                    "$RECALLED_MESSAGES->drawFooterText(Landroid/graphics/Canvas;Ljava/lang/String;FFLandroid/graphics/Paint;)V",
            )
            drawFooter.addInstructions(
                drawIdx,
                """
                    const/4 v4, 0x$onPillFlag
                    invoke-static {p0, v4}, $RECALLED_MESSAGES->prepareFooterDraw(Landroid/view/View;Z)V
                """.trimIndent(),
            )
        }

        // Also label non-ChatRow rows that populate their own time TextView (Nezumi-2711@84c0faae, GPL-3.0):
        // ChatLeftRichMessageMC & ChatRowWebContentPlus.
        val setText = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
        fun setTextIndices(method: MutableMethod) = method.implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == setText
                    }
            }.map { it.index }
        fun labelTimeText(method: MutableMethod, index: Int, helper: String, owner: String) {
            val impl = method.implementation!!
            check(impl.registerCount <= 16) { "Recall timestamp hook register overflow in ${method.name}" }
            val invoke = impl.instructions[index] as FiveRegisterInstruction
            check(invoke.registerCount == 2)
            val view = invoke.registerC
            val text = invoke.registerD
            check(view < 16 && text < 16)
            // Single-instruction in-place replacement: preserves incoming branch labels and clobbers zero registers.
            method.replaceInstruction(
                index,
                "invoke-static {$owner, v$view, v$text}, " +
                    "$RECALLED_MESSAGES->$helper(Ljava/lang/Object;Landroid/widget/TextView;Ljava/lang/CharSequence;)V",
            )
        }

        val richTime = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatLeftRichMessageMC;").methods.single {
            it.parameterTypes == listOf(message, "Z") && it.returnType == "V" &&
                it.implementation != null && setTextIndices(it).size == 1
        }
        check(richTime.implementation!!.registerCount <= 16)
        labelTimeText(richTime, setTextIndices(richTime).single(), "setLabeledRecallTime", "p1")
        richTime.addInstructionsWithLabels(
            0,
            """
                if-nez p2, :zaxor_rich_time_shown
                invoke-static/range {p1 .. p1}, $RECALLED_MESSAGES->isIncomingRecall(Ljava/lang/Object;)Z
                move-result p2
            """.trimIndent(),
            ExternalLabel("zaxor_rich_time_shown", richTime.implementation!!.instructions.first()),
        )

        val webTime = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRowWebContentPlus;").methods.single {
            it.parameterTypes == listOf(message) && it.returnType == "V" && it.implementation != null &&
                it.implementation!!.instructions.count { instruction ->
                    instruction.opcode == Opcode.IGET_BOOLEAN &&
                        ((instruction as ReferenceInstruction).reference as FieldReference).let { field ->
                            field.definingClass == rowStyle && field.name == "f"
                        }
                } == 1
        }
        check(webTime.implementation!!.registerCount <= 16)
        val webList = webTime.implementation!!.instructions.toList()
        val styleIndex = webList.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_BOOLEAN &&
                ((instruction as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == rowStyle && it.name == "f"
                }
        }
        val webSetText = setTextIndices(webTime).first { it > styleIndex }
        labelTimeText(webTime, webSetText, "setLabeledRecallRowTime", "p0")
        val styleRegister = (webList[styleIndex] as OneRegisterInstruction).registerA
        check(styleRegister < 16)
        webTime.addInstructionsWithLabels(
            styleIndex + 1,
            """
                if-nez v$styleRegister, :zaxor_web_time_shown
                invoke-static/range {p0 .. p0}, $RECALLED_MESSAGES->hasRecallLabel(Ljava/lang/Object;)Z
                move-result v$styleRegister
            """.trimIndent(),
            ExternalLabel("zaxor_web_time_shown", webTime.getInstruction(styleIndex + 1)),
        )

        registerHooks(PatchId.KEEP_RECALLED_MESSAGES, undo, control, deleteBatch,
            *timeTextCallers.toTypedArray(), timeVisible, bind, drawFooter, richTime, webTime)

        attachZaxorSettings("attachRecalledMessages")
    }
}
