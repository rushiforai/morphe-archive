package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val MESSAGE_ID = "Lcom/zing/zalo/data/entity/chat/message/MessageId;"
private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
private const val CAPTION_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowHasCaption;"

// Obfuscated 26.12.01 names: rd4 chat presenter, h04 message, de4 manual translator, bp0 paid auto-translator,
// gmg/fmg stored translation, gl4 the box drawn under a translated message. The filters here and
// rewriteCheckedBridge() below fail the patch when one of them changes.

/** rd4.P1(): auto-translates the visible messages, after opening and scrolling a chat. */
private object MessagesShownFingerprint : Fingerprint(
    definingClass = "Lrd4;",
    name = "P1",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lrd4;", name = "f9"),
        methodCall(definingClass = CHAT_VIEW, name = "r8"),
    ),
)

/** qa4.run(), first case: a message arrived in the open chat. */
private object NewMessageFingerprint : Fingerprint(
    definingClass = "Lqa4;",
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lu0e;", name = "b"),
        methodCall(definingClass = "Lrd4;", name = "f9", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

/** de4.e(message, language, source, fromTap): every manual translation. */
private object TranslateFingerprint : Fingerprint(
    definingClass = "Lde4;",
    name = "e",
    returnType = "V",
    parameters = listOf("Lh04;", "Ljava/lang/String;", "Ljava/lang/String;", "Z"),
    filters = listOf(methodCall(definingClass = "Lde4;", name = "f")),
)

/** rd4.a5(message): "Hide translation". */
private object HideTranslationFingerprint : Fingerprint(
    definingClass = "Lrd4;",
    name = "a5",
    returnType = "V",
    parameters = listOf("Lh04;"),
    filters = listOf(string("translate_hide")),
)

/** rd4.aa(message): whether the message menu has "Translate". */
private object TranslateMenuFingerprint : Fingerprint(
    definingClass = "Lrd4;",
    name = "aa",
    returnType = "Z",
    parameters = listOf("Lh04;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lc1e;", name = "a"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

/** uty.w(message, json): reads a saved message, its translation only while Zalo's feature flag is on. */
private object LoadTranslationFingerprint : Fingerprint(
    definingClass = "Luty;",
    name = "w",
    returnType = "V",
    parameters = listOf("Lh04;", "Lorg/json/JSONObject;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lc1e;", name = "a"),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

/** ChatRowHasCaption.I2(): picks the bubble's text, first case with a translation. */
private object BubbleTextFingerprint : Fingerprint(
    definingClass = CAPTION_ROW,
    name = "I2",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CAPTION_ROW, name = "B2"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Lh04;", name = "N0"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = CAPTION_ROW, name = "n7"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = CHAT_ROW, name = "i", location = MatchAfterImmediately()),
    ),
)

/** ChatRowHasCaption.y2(message, text, width, short): lays out the bubble's text, as a translation or not. */
private object BubbleLayoutFingerprint : Fingerprint(
    definingClass = CAPTION_ROW,
    name = "y2",
    returnType = "Lhl4;",
    parameters = listOf("Lh04;", "Ljava/lang/String;", "I", "Z"),
    filters = listOf(fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = CAPTION_ROW, name = "u7")),
)

/**
 * ChatRowHasCaption.z2(message): with a paid translation (h04.I4) the box under the text is only a footer and a
 * toggle, unless h04.Y3 is set; other translations always show the original in it.
 */
private object TranslationBoxFingerprint : Fingerprint(
    definingClass = CAPTION_ROW,
    name = "z2",
    returnType = "Lyj4;",
    parameters = listOf("Lh04;"),
    filters = listOf(
        methodCall(definingClass = "Lh04;", name = "I4"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "Lh04;", name = "Y3", location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.MOVE, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(definingClass = "Lh04;", name = "I4"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

/** ChatRowHasCaption.Q1(x, y, action, event): the box's toggle, tapped only on its icon. */
private object ToggleTapFingerprint : Fingerprint(
    definingClass = CAPTION_ROW,
    name = "Q1",
    returnType = "Z",
    parameters = listOf("F", "F", "I", "Landroid/view/MotionEvent;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lgl4;", name = "j0"),
        methodCall(definingClass = "Landroid/graphics/Rect;", name = "contains"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

/** gl4.e(...) and gl4.i(width, y, footerHeight): size the toggle, two gl4.U wide icons with gl4.V between them. */
private object BoxSizeFingerprint : Fingerprint(
    definingClass = "Lgl4;",
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "Z", "Z", "Z", "Z", "I", "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, definingClass = "Lgl4;", name = "V"),
        fieldAccess(opcode = Opcode.IGET, definingClass = "Lgl4;", name = "U", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET, definingClass = "Lgl4;", name = "T", location = MatchAfterImmediately()),
    ),
)

private object ToggleSizeFingerprint : Fingerprint(
    definingClass = "Lgl4;",
    name = "i",
    returnType = "V",
    parameters = listOf("I", "I", "I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, definingClass = "Lgl4;", name = "U"),
        fieldAccess(opcode = Opcode.IGET, definingClass = "Lgl4;", name = "V", location = MatchAfterImmediately()),
        opcode(Opcode.ADD_INT, MatchAfterImmediately()),
    ),
)

/** gl4.b(...): draws the box; after the toggle's icon, an arrow that points by gl4.h. */
private object DrawToggleFingerprint : Fingerprint(
    definingClass = "Lgl4;",
    name = "b",
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lzk4;", name = "Q1"),
        methodCall(definingClass = "Landroid/graphics/drawable/Drawable;", name = "draw"),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "Lgl4;", name = "h", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lgl4;", name = "I"),
    ),
)

/** gl4.f(width): lays out the footer without "Change language". */
private object TranslationFooterFingerprint : Fingerprint(
    definingClass = "Lgl4;",
    name = "f",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/Context;", name = "getString"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val translateWithGooglePatch = patch(
    name = "Translate messages with Google",
    description = "Adds a setting to translate messages with Google's free service instead of Zalo's, into any of 22 languages, " +
        "a switch in each chat's options to translate its new messages automatically, and the chat's own language in its " +
        "more menu. Translated messages are sent to Google. The service is unofficial and may block frequent use for a while. Off by default.",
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

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch, composerMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.TRANSLATE_MESSAGES_WITH_GOOGLE)

        fun bridge(name: String, locals: Int, body: String) = rewriteCheckedBridge(name, locals, body, TRANSLATE_BRIDGE)

        bridge("chatId", 1, """
            check-cast p0, Lrd4;
            iget-object v0, p0, Lrd4;->U1:Ldy3;
            if-nez v0, :open
            const/4 v0, 0x0
            return-object v0
            :open
            iget-object v0, v0, Ldy3;->i:Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;
            iget-object v0, v0, Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;->b:Ljava/lang/String;
            return-object v0
        """)
        bridge("groups", 1, """
            check-cast p0, Lrm1;
            iget-object v0, p0, Lrm1;->a:Lvjh;
            check-cast v0, $CHAT_VIEW
            invoke-virtual {v0}, $CHAT_VIEW->r8()Ljava/util/ArrayList;
            move-result-object v0
            return-object v0
        """)
        bridge("messages", 1, """
            check-cast p0, Lv9h;
            iget-object v0, p0, Lv9h;->c:Ljava/util/ArrayList;
            return-object v0
        """)
        listOf("threadId" to "c", "clientId" to "a").forEach { (name, field) ->
            bridge(name, 1, """
                check-cast p0, Lh04;
                iget-object v0, p0, Lh04;->b:$MESSAGE_ID
                iget-object v0, v0, $MESSAGE_ID->$field:Ljava/lang/String;
                return-object v0
            """)
        }
        bridge("isOwn", 1, """
            check-cast p0, Lh04;
            invoke-virtual {p0}, Lh04;->R3()Z
            move-result v0
            return v0
        """)
        bridge("isTranslatable", 1, """
            check-cast p0, Lh04;
            invoke-static {p0}, Lzq00;->p(Lh04;)Z
            move-result v0
            return v0
        """)
        bridge("text", 1, """
            check-cast p0, Lh04;
            invoke-static {p0}, Lde4;->f(Lh04;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """)
        bridge("hasTranslation", 1, """
            check-cast p0, Lh04;
            iget-object v0, p0, Lh04;->n3:Lgmg;
            if-eqz v0, :none
            const/4 v0, 0x1
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """)
        bridge("shownExtra", 2, """
            check-cast p0, Lh04;
            iget-object v0, p0, Lh04;->n3:Lgmg;
            if-eqz v0, :none
            iget-boolean v1, v0, Lgmg;->c:Z
            if-eqz v1, :none
            iget-object v1, v0, Lgmg;->d:Ljava/util/HashMap;
            iget-object v0, v0, Lgmg;->b:Ljava/lang/String;
            invoke-virtual {v1, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Lfmg;
            if-eqz v0, :none
            iget-object v0, v0, Lfmg;->b:Ljava/lang/String;
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        // As de4.c does after a successful translation: fill h04.n3, then u17.b0 saves the message.
        bridge("store", 4, """
            check-cast p0, Lh04;
            new-instance v0, Ljava/util/HashMap;
            invoke-direct {v0}, Ljava/util/HashMap;-><init>()V
            new-instance v1, Lfmg;
            invoke-direct {v1, p3, p4}, Lfmg;-><init>(Ljava/lang/String;Ljava/lang/String;)V
            invoke-virtual {v0, p2, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const/4 v2, 0x1
            new-instance v3, Lgmg;
            invoke-direct {v3, p1, p2, v2, v0}, Lgmg;-><init>(Ljava/lang/String;Ljava/lang/String;ZLjava/util/HashMap;)V
            iput-object v3, p0, Lh04;->n3:Lgmg;
            const/4 v2, 0x0
            iput-boolean v2, p0, Lh04;->Y3:Z
            invoke-static {}, Ls17;->b()Lu17;
            move-result-object v0
            invoke-virtual {v0, p0}, Lu17;->b0(Lh04;)V
            return-void
        """)
        bridge("refresh", 0, """
            check-cast p0, Lh04;
            invoke-static {p0}, Lde4;->g(Lh04;)V
            return-void
        """)
        bridge("setPending", 0, """
            check-cast p0, Lde4;
            check-cast p1, Lh04;
            invoke-static {p0, p1, p2}, Lde4;->b(Lde4;Lh04;Z)La1e;
            return-void
        """)
        bridge("showsOriginal", 1, """
            check-cast p0, Lh04;
            iget-boolean v0, p0, Lh04;->Y3:Z
            return v0
        """)
        bridge("rowMessage", 1, """
            check-cast p0, $CHAT_ROW
            iget-object v0, p0, $CHAT_ROW->i:Lh04;
            return-object v0
        """)
        bridge("footerPaint", 1, """
            sget-object v0, Lgl4;->n0:Lg4m;
            invoke-virtual {v0}, Lg4m;->getValue()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Landroid/text/TextPaint;
            return-object v0
        """)
        bridge("detect", 3, """
            invoke-static {}, Lu0e;->f()Lu0e;
            move-result-object v0
            new-instance v1, Lzc0;
            const/4 v2, 0x0
            invoke-direct {v1, v2, v2}, Lzc0;-><init>(IB)V
            invoke-virtual {v0, p0, v1}, Lu0e;->d(Ljava/lang/CharSequence;Lzc0;)Ln0e;
            move-result-object v0
            iget-object v0, v0, Ln0e;->c:Ljava/util/List;
            return-object v0
        """)
        bridge("detectedLanguage", 1, """
            check-cast p0, Ljzi;
            iget-object v0, p0, Ljzi;->a:Ljava/lang/Object;
            check-cast v0, Ljava/lang/String;
            return-object v0
        """)
        bridge("detectedConfidence", 1, """
            check-cast p0, Ljzi;
            iget-object v0, p0, Ljzi;->b:Ljava/lang/Object;
            check-cast v0, Ljava/lang/Number;
            invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F
            move-result v0
            return v0
        """)
        // As rd4.x3, for any conversation.
        bridge("isEndToEndEncrypted", 2, """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v0
            check-cast v0, Lpr6;
            const-class v1, Le79;
            invoke-static {v1}, Lugl;->a(Ljava/lang/Class;)Lkz4;
            move-result-object v1
            invoke-interface {v0, v1}, Lpr6;->a(Lkz4;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Li79;
            invoke-virtual {v0, p0}, Li79;->a(Ljava/lang/String;)Lc79;
            move-result-object v0
            if-eqz v0, :plain
            invoke-virtual {v0}, Lc79;->b()Z
            move-result v0
            return v0
            :plain
            const/4 v0, 0x0
            return v0
        """)

        // Automatic: before Zalo's own, which only runs with the paid plan.
        val shown = MessagesShownFingerprint.method
        check(MessagesShownFingerprint.instructionMatches[0].index == 0)
        shown.addInstructionsWithLabels(0, """
            invoke-static {p0}, $MESSAGE_TRANSLATOR->onMessagesShown(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :nezumi_original
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original", shown.getInstruction(0)))

        val newMessage = NewMessageFingerprint.method
        val detectCall = NewMessageFingerprint.instructionMatches[0].instruction as FiveRegisterInstruction
        val planCheck = NewMessageFingerprint.instructionMatches[1]
        val presenter = (planCheck.instruction as FiveRegisterInstruction).registerC
        // u0e.b(chat, message, callback) on the detector, which is not read again.
        val detector = detectCall.registerC
        val message = detectCall.registerE
        check(detector != presenter && detector != message)
        newMessage.addInstructionsWithLabels(planCheck.index, """
            invoke-static {v$presenter, v$message}, $MESSAGE_TRANSLATOR->onNewMessage(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v$detector
            if-eqz v$detector, :nezumi_original
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original", newMessage.getInstruction(planCheck.index)))

        // Manual.
        val translate = TranslateFingerprint.method
        check(TranslateFingerprint.instructionMatches[0].index == 0 && translate.implementation!!.registerCount == 16)
        translate.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2}, $MESSAGE_TRANSLATOR->onTranslate(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :nezumi_original
            return-void
        """.trimIndent(), ExternalLabel("nezumi_original", translate.getInstruction(0)))

        val hide = HideTranslationFingerprint.method
        check(hide.implementation!!.registerCount <= 16)
        hide.addInstructions(0, "invoke-static {p1}, $MESSAGE_TRANSLATOR->onHide(Ljava/lang/Object;)V")

        val flagReaders = listOf(TranslateMenuFingerprint, LoadTranslationFingerprint).map { reader ->
            val flag = reader.instructionMatches[2]
            val register = (flag.instruction as OneRegisterInstruction).registerA
            check(register < 16)
            reader.method.also {
                it.addInstructions(flag.index + 1, """
                    invoke-static {v$register}, $MESSAGE_TRANSLATOR->isAvailable(Z)Z
                    move-result v$register
                """.trimIndent())
            }
        }

        // One language per bubble: Zalo's paid layout, whose toggle swaps the bubble's text instead of opening the box.
        val bubbleText = BubbleTextFingerprint.method
        val textMatches = BubbleTextFingerprint.instructionMatches
        val original = (textMatches[1].instruction as OneRegisterInstruction).registerA
        val translated = (textMatches[3].instruction as OneRegisterInstruction).registerA
        val textField = textMatches[4]
        check((textField.instruction as TwoRegisterInstruction).registerA == translated)
        // Written with the caption right after.
        val chosen = 2
        check(chosen != original && chosen != translated)
        bubbleText.replaceInstruction(textField.index, "iput-object v$chosen, p0, $CAPTION_ROW->n7:Ljava/lang/String;")
        bubbleText.addInstructions(textField.index, """
            iget-object v$chosen, p0, $CHAT_ROW->i:Lh04;
            invoke-static {v$chosen, v$original, v$translated}, $MESSAGE_TRANSLATOR->bubbleText(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$chosen
        """.trimIndent())

        val bubbleLayout = BubbleLayoutFingerprint.method
        val isTranslated = BubbleLayoutFingerprint.instructionMatches[0]
        val translatedFlag = (isTranslated.instruction as TwoRegisterInstruction).registerA
        bubbleLayout.addInstructions(isTranslated.index + 1, """
            invoke-static {p1, v$translatedFlag}, $MESSAGE_TRANSLATOR->laysOutTranslation(Ljava/lang/Object;Z)Z
            move-result v$translatedFlag
        """.trimIndent())

        val box = TranslationBoxFingerprint.method
        val boxMatches = TranslationBoxFingerprint.instructionMatches
        val rowMessage = (boxMatches[0].instruction as FiveRegisterInstruction).registerC
        val paid = (boxMatches[1].instruction as OneRegisterInstruction).registerA
        val showsToggle = (boxMatches[8].instruction as OneRegisterInstruction).registerA
        check(listOf(rowMessage, paid, showsToggle).all { it < 16 })
        box.addInstructionsWithLabels(boxMatches[8].index + 1, """
            if-nez v$showsToggle, :nezumi_original
            invoke-static {v$rowMessage}, $MESSAGE_TRANSLATOR->isGoogleMessage(Ljava/lang/Object;)Z
            move-result v$showsToggle
        """.trimIndent(), ExternalLabel("nezumi_original", box.getInstruction(boxMatches[8].index + 1)))
        // The "with original" register is still false here. After the call, not before: a branch lands on the call.
        box.addInstructionsWithLabels(boxMatches[1].index + 1, """
            if-nez v$paid, :nezumi_original
            invoke-static {v$rowMessage}, $MESSAGE_TRANSLATOR->isGoogleMessage(Ljava/lang/Object;)Z
            move-result v$paid
            if-nez v$paid, :nezumi_compact
        """.trimIndent(),
            ExternalLabel("nezumi_original", box.getInstruction(boxMatches[2].index)),
            ExternalLabel("nezumi_compact", box.getInstruction(boxMatches[6].index)))

        val tap = ToggleTapFingerprint.method
        val onIcon = ToggleTapFingerprint.instructionMatches[2]
        val tapped = (onIcon.instruction as OneRegisterInstruction).registerA
        check(tap.implementation!!.registerCount <= 16)
        tap.addInstructionsWithLabels(onIcon.index + 1, """
            if-nez v$tapped, :nezumi_original
            invoke-static {p0}, $MESSAGE_TRANSLATOR->isGoogle(Ljava/lang/Object;)Z
            move-result v$tapped
            if-eqz v$tapped, :nezumi_original
            invoke-virtual {p0, p1, p2}, $CAPTION_ROW->E2(FF)Z
            move-result v$tapped
        """.trimIndent(), ExternalLabel("nezumi_original", tap.getInstruction(onIcon.index + 1)))

        // Google's name instead of the arrow, as nothing folds out: the gap makes room for it.
        listOf(BoxSizeFingerprint to (0 to 1), ToggleSizeFingerprint to (1 to 0)).forEach { (size, order) ->
            val (gap, icon) = order.toList().map { (size.instructionMatches[it].instruction as TwoRegisterInstruction).registerA }
            val self = (size.instructionMatches[0].instruction as TwoRegisterInstruction).registerB
            // Written by the next instruction.
            val row = (size.instructionMatches[2].instruction as OneRegisterInstruction).registerA
            check(listOf(gap, icon, self, row).all { it < 16 } && row != gap && row != icon && row != self)
            size.method.addInstructions(size.instructionMatches[2].index, """
                iget-object v$row, v$self, Lgl4;->a:$CAPTION_ROW
                invoke-static {v$row, v$gap, v$icon}, $MESSAGE_TRANSLATOR->toggleGap(Ljava/lang/Object;II)I
                move-result v$gap
            """.trimIndent())
        }
        val drawToggle = DrawToggleFingerprint.method
        val (_, drawIcon, arrowDown, afterToggle) = DrawToggleFingerprint.instructionMatches
        val canvas = (drawIcon.instruction as FiveRegisterInstruction).registerD
        val arrowFlag = (arrowDown.instruction as TwoRegisterInstruction).registerA
        val self = (arrowDown.instruction as TwoRegisterInstruction).registerB
        // Written before it is read by both arrows.
        val icon = 5
        check(setOf(canvas, arrowFlag, self, icon).size == 4 && self < 16 && arrowFlag < 16)
        drawToggle.addInstructionsWithLabels(arrowDown.index + 1, """
            iget-object v$arrowFlag, v$self, Lgl4;->a:$CAPTION_ROW
            sget-object v$icon, Lzk4;->Q1:Landroid/graphics/drawable/Drawable;
            invoke-static {v$arrowFlag, v$canvas, v$icon}, $MESSAGE_TRANSLATOR->drawName(Ljava/lang/Object;Landroid/graphics/Canvas;Landroid/graphics/drawable/Drawable;)Z
            move-result v$icon
            if-nez v$icon, :nezumi_no_arrow
            iget-boolean v$arrowFlag, v$self, Lgl4;->h:Z
        """.trimIndent(), ExternalLabel("nezumi_no_arrow", drawToggle.getInstruction(afterToggle.index)))

        val footer = TranslationFooterFingerprint.method
        val branding = TranslationFooterFingerprint.instructionMatches[1]
        val brandingText = (branding.instruction as OneRegisterInstruction).registerA
        // Holds the string's resource id until here, then a new builder.
        val scratch = (TranslationFooterFingerprint.instructionMatches[0].instruction as FiveRegisterInstruction).registerD
        check(scratch != brandingText)
        footer.addInstructions(branding.index + 1, """
            iget-object v$scratch, p0, Lgl4;->a:$CAPTION_ROW
            invoke-static {v$scratch, v$brandingText}, $MESSAGE_TRANSLATOR->footer(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/CharSequence;
            move-result-object v$brandingText
        """.trimIndent())

        registerHooks(PatchId.TRANSLATE_MESSAGES_WITH_GOOGLE, translate, hide)
        // Hot paths (scrolling, loading and drawing messages): crash attribution only, no hit breadcrumb.
        (listOf(shown, newMessage, bubbleText, bubbleLayout, box, tap, drawToggle, footer) + flagReaders).forEach { registerTouched(PatchId.TRANSLATE_MESSAGES_WITH_GOOGLE, it) }
        hookComposerMenu(PatchId.TRANSLATE_MESSAGES_WITH_GOOGLE, TRANSLATE_MENU_ITEM)
        registerChatInfoRowFeature(PatchId.TRANSLATE_MESSAGES_WITH_GOOGLE, TRANSLATE_CHAT_ROW)
        attachNezumiSettings("attachTranslateWithGoogle")
    }
}
