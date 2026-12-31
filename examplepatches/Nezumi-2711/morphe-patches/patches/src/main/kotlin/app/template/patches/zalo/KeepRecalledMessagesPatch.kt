package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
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


// 26.12.01: the "msgActionUndo" log string is gone; the undo handler is now
// SpecialMessageProcessor.e(h04), identified by the UNDO enum read plus its logger tag.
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
    description = "Keeps received messages and locally available photos after the sender recalls them, and shows them faded.",
    default = true,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.KEEP_RECALLED_MESSAGES)
        check(IncomingUndoFingerprint.matchAll(1..1).size == 1)
        check(IncomingDeleteControlFingerprint.matchAll(1..1).size == 1)
        val undo = IncomingUndoFingerprint.method
        val control = IncomingDeleteControlFingerprint.method
        check(undo.definingClass == control.definingClass)

        // Obfuscated app types, taken from the matched handlers so they follow R8 renames:
        // message (26.12.01: h04), control payload (z04), control event (kh7).
        val message = undo.parameters.single().type
        val controlPayload = control.parameters[1].type
        val controlEvent = control.parameters[2].type
        check(control.parameters.map { it.type } == listOf(message, controlPayload, controlEvent))
        // SpecialMessageProcessor.e(message) reads message.H1 (holder: Z flag in b, MessageId in c).
        val undoHolder = mutableClassDefBy(message).fields.single { it.name == "H1" }.type
        check(undo.implementation!!.registerCount == 14)
        check(control.implementation!!.registerCount == 15)
        val row = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRow;")
        // ChatRow.p2(message, rowStyle): row bind; rowStyle (26.12.01: sy3) carries the grouped-row flag f.
        val bind = row.methods.single {
            it.name == "p2" && it.parameterTypes.size == 2 && it.parameterTypes[0] == message && it.returnType == "V"
        }
        val rowStyle = bind.parameterTypes[1].toString()

        listOf(undo, control).forEachIndexed { eventType, method ->
            val originalStart = method.implementation!!.instructions.first()
            val targetId = if (eventType == 0) """
                iget-object v0, p1, $message->H1:$undoHolder
                if-eqz v0, :nezumi_skip_marker
                iget-object v0, v0, $undoHolder->c:Ljava/lang/Object;
            """.trimIndent() else """
                iget-object v0, p3, $controlEvent->b:Lcom/zing/zalo/data/entity/chat/message/MessageId;
            """.trimIndent()
            method.addInstructionsWithLabels(0, """
                iget-object v0, p1, $message->c:Ljava/lang/String;
                const/4 v1, $eventType
                invoke-static {v0, v1}, $RECALLED_MESSAGES->shouldKeepIncomingRecall(Ljava/lang/String;I)Z
                move-result v0
                if-eqz v0, :nezumi_original_recall
                $targetId
                invoke-static {v0}, $RECALLED_MESSAGES->markIncomingRecall(Ljava/lang/Object;)V
                :nezumi_skip_marker
                return-void
            """.trimIndent(), ExternalLabel("nezumi_original_recall", originalStart))
        }

        // Diagnostics only: SpecialMessageProcessor.b(h04, Z) with Z=true (socket batch commands)
        // queues delete-control targets in the app's pending map without calling d(), so those
        // deletes skip the hook above. Log each batch so bug logs show when that path is taken.
        // b has 20 registers, so p1/p2 are v18/v19: needs the /range form.
        val deleteBatch = mutableClassDefBy(undo.definingClass).methods.single {
            it.name == "b" && it.parameterTypes == listOf(message, "Z") && it.returnType == "V"
        }
        deleteBatch.addInstructions(0, """
            invoke-static/range {p1 .. p2}, $RECALLED_MESSAGES->traceDeleteBatch(Ljava/lang/Object;Z)V
        """.trimIndent())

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
            if-eqz v1, :nezumi_original_time_visibility
            return v1
        """.trimIndent(), ExternalLabel("nezumi_original_time_visibility", list[2]))

        bind.addInstructions(0, "invoke-static {p0, p1}, " +
            "$RECALLED_MESSAGES->trackRecallRow(Landroid/view/View;Ljava/lang/Object;)V")

        val fadeHooks = hookContentFade(row.methods.toList(), message)

        // ChatRow.c0(Canvas, Z): draws the footer time string (field A2, which carries the recall
        // label) with one drawText per branch: in-bubble (paint T6) and pill (paint V6). Route both
        // through the extension so only the label is drawn in the accent color.
        val drawText = "Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V"
        fun drawTextIndices(method: MutableMethod) = method.implementation!!.instructions
            .withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == drawText
                    }
            }.map { it.index }
        val footerDraw = row.methods.single { method ->
            AccessFlags.FINAL.isSet(method.accessFlags) &&
                method.parameterTypes == listOf("Landroid/graphics/Canvas;", "Z") && method.returnType == "V" &&
                method.implementation != null && drawTextIndices(method).size == 2 &&
                method.implementation!!.instructions.any { instruction ->
                    instruction.opcode == Opcode.IGET_OBJECT &&
                        ((instruction as ReferenceInstruction).reference as FieldReference).let {
                            it.definingClass == "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;" && it.name == "A2" &&
                                it.type == "Ljava/lang/String;"
                        }
                }
        }
        var footerDraws = 0
        drawTextIndices(footerDraw).sortedDescending().forEach { index ->
            val invoke = footerDraw.implementation!!.instructions.elementAt(index) as FiveRegisterInstruction
            check(invoke.registerCount == 5)
            footerDraw.replaceInstruction(index, "invoke-static {v${invoke.registerC}, v${invoke.registerD}, " +
                "v${invoke.registerE}, v${invoke.registerF}, v${invoke.registerG}}, " +
                "$RECALLED_MESSAGES->drawFooterTime(Landroid/graphics/Canvas;Ljava/lang/String;FFLandroid/graphics/Paint;)V")
            footerDraws++
        }
        check(footerDraws == 2) { "Expected two footer drawText calls, found $footerDraws" }

        // Two row types are not ChatRow subclasses and set their own time TextView, so the hooks
        // above miss them: ChatLeftRichMessageMC (chat.list.action) and ChatRowWebContentPlus
        // (chat.webcontent / v2). For each, show the time for marked messages even when the
        // grouped-row flag (sy3.f) hides it, and pass the text through the label helper.
        val setText = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
        fun setTextIndices(method: MutableMethod) = method.implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == setText
                    }
            }.map { it.index }
        fun labelTimeText(method: MutableMethod, index: Int, helper: String, owner: String) {
            val invoke = method.implementation!!.instructions.elementAt(index) as FiveRegisterInstruction
            check(invoke.registerCount == 2)
            val view = invoke.registerC
            val text = invoke.registerD
            // Replace in place so branch labels on the setText (rich row: both time sources jump
            // there) land on the helper call instead of skipping it.
            method.replaceInstruction(index, "invoke-static {$owner, v$text}, " +
                "$RECALLED_MESSAGES->$helper(Ljava/lang/Object;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;")
            method.addInstructions(index + 1, """
                move-result-object v$text
                invoke-virtual {v$view, v$text}, $setText
            """.trimIndent())
        }

        // ChatLeftRichMessageMC.i(h04, Z): Z is the caller's sy3.f; one setText for the time view.
        val richTime = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatLeftRichMessageMC;").methods.single {
            it.parameterTypes == listOf(message, "Z") && it.returnType == "V" &&
                it.implementation != null && setTextIndices(it).size == 1
        }
        labelTimeText(richTime, setTextIndices(richTime).single(), "labelRecallTime", "p1")
        richTime.addInstructionsWithLabels(0, """
            if-nez p2, :nezumi_rich_time_shown
            invoke-static {p1}, $RECALLED_MESSAGES->isIncomingRecall(Ljava/lang/Object;)Z
            move-result p2
        """.trimIndent(), ExternalLabel("nezumi_rich_time_shown", richTime.implementation!!.instructions.first()))
        richTime.addInstructions(0, FADE_CONTENT_ROW)

        // ChatRowWebContentPlus.setChatContent(h04): `iget-boolean vX, style, sy3.f` gates the time
        // view; the first setText after it fills that view with the a47 time string.
        val webTime = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRowWebContentPlus;").methods.single {
            it.parameterTypes == listOf(message) && it.returnType == "V" && it.implementation != null &&
                it.implementation!!.instructions.count { instruction ->
                    instruction.opcode == Opcode.IGET_BOOLEAN &&
                        ((instruction as ReferenceInstruction).reference as FieldReference).let { field ->
                            field.definingClass == rowStyle && field.name == "f"
                        }
                } == 1
        }
        val webList = webTime.implementation!!.instructions.toList()
        val styleIndex = webList.indexOfFirst { instruction ->
            instruction.opcode == Opcode.IGET_BOOLEAN &&
                ((instruction as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == rowStyle && it.name == "f"
                }
        }
        val webSetText = setTextIndices(webTime).first { it > styleIndex }
        labelTimeText(webTime, webSetText, "labelRecallRowTime", "p0")
        val styleRegister = (webList[styleIndex] as OneRegisterInstruction).registerA
        check(styleRegister < 16)
        webTime.addInstructionsWithLabels(styleIndex + 1, """
            if-nez v$styleRegister, :nezumi_web_time_shown
            invoke-static {p0}, $RECALLED_MESSAGES->hasRecallLabel(Ljava/lang/Object;)Z
            move-result v$styleRegister
        """.trimIndent(), ExternalLabel("nezumi_web_time_shown", webList[styleIndex + 1]))

        registerHooks(PatchId.KEEP_RECALLED_MESSAGES, undo, control, deleteBatch, *timeTextCallers.toTypedArray(),
            timeVisible, bind, footerDraw, richTime, webTime, *fadeHooks.toTypedArray())

        attachNezumiSettings("attachRecalledMessages")
    }
}

private const val FADE_CONTENT_ROW =
    "invoke-static {p0, p1}, $RECALLED_MESSAGES->fadeContentRow(Landroid/view/View;Ljava/lang/Object;)V"

/**
 * Fades the content of recalled rows. ChatRow.U(Canvas) draws everything inside the bubble (header, media,
 * text, in-bubble footer) and nothing else, so the layer goes around its call in onDraw. Rows with child
 * views (video, GIF) draw them, and sometimes U, in dispatchDraw. The sender name that some rows draw inside
 * U is lifted out of the layer. Returns the edited methods.
 */
private fun hookContentFade(row: List<MutableMethod>, message: String): List<MutableMethod> {
    val chatRow = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
    val begin = "$RECALLED_MESSAGES->beginFade(Landroid/view/View;Landroid/graphics/Canvas;)V"
    val end = "$RECALLED_MESSAGES->endFade(Landroid/graphics/Canvas;)V"
    fun MutableMethod.calls(vararg names: String) = instructionList().withIndex().filter { (_, instruction) ->
        methodOf(instruction)?.let { it.definingClass == chatRow && it.name in names } == true
    }
    // Replaced in place: branches to the return must reach endFade too.
    fun MutableMethod.endBeforeReturn() {
        val index = instructionList().withIndex().single { it.value.opcode == Opcode.RETURN_VOID }.index
        replaceInstruction(index, "invoke-static/range {p1 .. p1}, $end")
        addInstructions(index + 1, "return-void")
    }

    val draw = row.one("onDraw", listOf(CANVAS), "V")
    val content = draw.calls("U").single()
    val call = content.value as FiveRegisterInstruction
    draw.addInstructions(content.index + 1, "invoke-static {v${call.registerD}}, $end")
    draw.addInstructions(content.index, "invoke-static {v${call.registerC}, v${call.registerD}}, $begin")

    val drawChildren = row.one("dispatchDraw", listOf(CANVAS), "V")
    drawChildren.endBeforeReturn()
    drawChildren.addInstructions(0, "invoke-static {p0, p1}, $begin")

    // ChatRowZaloVideo draws its title, badges and play button after super.dispatchDraw.
    val drawVideo = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRowZaloVideo;").methods.toList()
        .one("dispatchDraw", listOf(CANVAS), "V")
    drawVideo.endBeforeReturn()
    drawVideo.addInstructions(drawVideo.calls("dispatchDraw").single().index + 1,
        "invoke-static/range {p0 .. p1}, $begin")

    // ChatRow.X: e0 draws the sender name, d0 the icon next to it.
    val header = row.one("X", listOf(CANVAS), "V")
    val names = header.calls("e0", "d0")
    check(names.size == 2) { "ChatRow.X: expected two sender name calls, found ${names.size}" }
    names.reversed().forEach { (index, _) ->
        header.addInstructions(index + 1, "invoke-static {p1}, $RECALLED_MESSAGES->resumeFade(Landroid/graphics/Canvas;)V")
        header.addInstructions(index, "invoke-static {p1}, $RECALLED_MESSAGES->pauseFade(Landroid/graphics/Canvas;)V")
    }

    // ChatRowWebContentPlus calls super, so this covers both web content rows.
    val webContent = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRowWebContent;").methods.toList()
        .one("setChatContent", listOf(message), "V")
    webContent.addInstructions(0, FADE_CONTENT_ROW)

    return listOf(draw, drawChildren, drawVideo, header, webContent)
}
