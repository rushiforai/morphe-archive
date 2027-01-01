package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference


private object ChatReactionEntitlementFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "this", type = "Z"),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "valueOf"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
    ),
)

internal object ZaloSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingV2View;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "setting_v2_view", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "itemPrivacy", type = "I"),
    ),
)

/** The two reads of `cal.o`, the default reaction: a double tap on a message (`p6c.z1`) and the photo viewer's fallback (`n8g.F`). */
private object DefaultReactionReadFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lcal;", name = "o", type = "Lm9l;"),
    ),
)

/** The two photo viewers, where they read their three one-tap reactions (`nsb.c()`) while they build the buttons. */
private object ViewerReactionsFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(methodCall(definingClass = "Lnsb;", name = "c", returnType = "Ljava/util/List;")),
)

/** `d2g.x0()`: sets the pictures of those three reactions, looked up among Zalo's own emoticons only. */
private object ViewerReactionIconsFingerprint : Fingerprint(
    definingClass = "Ld2g;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(methodCall(definingClass = "Ltn8;", name = "j")),
)

@Suppress("unused")
val customReactionsPatch = patch(
    name = "Custom reactions",
    description = "React with any emoji or short text, no subscription needed. Double-tap a message to send your default reaction.",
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

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch, doubleTapReactPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CUSTOM_REACTIONS)
        check(ChatReactionEntitlementFingerprint.matchAll(1..1).size == 1)
        check(ZaloSettingsFingerprint.matchAll(1..1).size == 1)
        val method = ChatReactionEntitlementFingerprint.method
        val first = method.getInstruction<OneRegisterInstruction>(0)
        val branch = method.getInstruction<OneRegisterInstruction>(1)
        check(first.opcode == Opcode.IGET_BOOLEAN && branch.opcode == Opcode.IF_EQZ)
        check(first.registerA == branch.registerA)
        method.addInstructionsWithLabels(1, """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v1
            invoke-static {v1}, $CHAT_OPTIONS->isReactionEnabled(Landroid/content/Context;)Z
            move-result v1
            if-eqz v1, :nezumi_original_reaction
            return v${first.registerA}
        """.trimIndent(), ExternalLabel("nezumi_original_reaction", branch))

        registerHooks(PatchId.CUSTOM_REACTIONS, method)
        hookDefaultReaction()
        hookTextReactions()
        registerChatInfoRowFeature(PatchId.CUSTOM_REACTIONS, REACTION_CHAT_ROW)
        attachNezumiSettings("attachReaction")
    }
}

/** The chat's default reaction: what is sent, and the first one-tap reaction of the photo viewers. */
private fun hookDefaultReaction() {
    val any = "Ljava/lang/Object;"
    DefaultReactionReadFingerprint.matchAll(2..2).forEach { match ->
        val method = match.method
        val index = match.instructionMatches.single().index
        val register = method.getInstruction<OneRegisterInstruction>(index).registerA
        // What is reacted to, still in its parameter register here: p6c.z1(row), static n8g.F(messageId, ...).
        val target = when (method.parameterTypes.first().toString()) {
            "Lzj4;" -> "p1"
            "Lcom/zing/zalo/data/entity/chat/message/MessageId;" -> "p0"
            else -> error("${method.name}: unexpected reader of the default reaction")
        }
        check(method.implementation!!.registerCount <= 16) { "${method.name}: registers too high" }
        method.addInstructions(index + 1, """
            invoke-static {v$register, $target}, $DEFAULT_REACTION->reaction($any$any)$any
            move-result-object v$register
            check-cast v$register, Lm9l;
        """.trimIndent())
        registerTouched(PatchId.CUSTOM_REACTIONS, method)
    }

    ViewerReactionsFingerprint.matchAll(2..2).forEach { match ->
        val method = match.method
        val index = match.instructionMatches.single().index + 1
        val result = method.getInstruction(index)
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT && method.implementation!!.registerCount <= 16) {
            "${method.definingClass}: the reactions are not used as expected"
        }
        val list = (result as OneRegisterInstruction).registerA
        method.addInstructions(index + 1, """
            invoke-static {p0, v$list}, $DEFAULT_REACTION->viewerReactions(${any}Ljava/util/List;)Ljava/util/List;
            move-result-object v$list
        """.trimIndent())
        registerTouched(PatchId.CUSTOM_REACTIONS, method)
    }

    // tn8.j(size, code) answers null for a system emoji; the code register is still live behind the result.
    check(ViewerReactionIconsFingerprint.matchAll(1..1).size == 1) { "d2g.x0 did not match once" }
    val icons = ViewerReactionIconsFingerprint.method
    val lookup = ViewerReactionIconsFingerprint.instructionMatches.single().index
    val code = icons.getInstruction<FiveRegisterInstruction>(lookup).registerE
    val picture = icons.getInstruction(lookup + 1)
    check(picture.opcode == Opcode.MOVE_RESULT_OBJECT) { "d2g.x0: the picture is not used" }
    val drawable = (picture as OneRegisterInstruction).registerA
    check(drawable != code) { "d2g.x0: the picture overwrites the code" }
    icons.addInstructions(lookup + 2, """
        invoke-static {v$drawable, v$code}, $DEFAULT_REACTION->viewerIcon(Landroid/graphics/drawable/Drawable;Ljava/lang/String;)Landroid/graphics/drawable/Drawable;
        move-result-object v$drawable
    """.trimIndent())
    registerTouched(PatchId.CUSTOM_REACTIONS, icons)
}

/** Reactions that are a text: the row that sends one, and room for it wherever Zalo draws a reaction as one emoji. */
private fun hookTextReactions() {
    val list = "Ljava/util/List;"
    val hooked = mutableListOf<MutableMethod>()
    fun method(type: String, name: String, vararg parameters: String) =
        mutableClassDefBy(type).methods.single { it.name == name && it.parameterTypes.map(Any::toString) == parameters.toList() }
            .also(hooked::add)

    // The full picker: v6(true) is the last call of the method that builds its views.
    val sheet = method("Lcom/zing/zalo/ui/widget/reaction/bottomsheet/ExpandReactionPickerBottomSheet;", "r6",
        "Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;")
    sheet.addInstructions(sheet.onlyCall("v6") + 1,
        "invoke-static {p0}, $TEXT_REACTION_SENDER->attach(Ljava/lang/Object;)V")

    // wo1.h(code, ...): what picking an emoji in that sheet runs. nog.y0(message, reaction, 9, wholeAlbum, null) sends it.
    val picked = method("Lwo1;", "h", "Ljava/lang/String;", "I", "I")
    val send = picked.onlyCall("y0")
    val sent = picked.getInstruction<FiveRegisterInstruction>(send)
    picked.addInstructions(send + 1, "invoke-static {v${sent.registerC}, v${sent.registerD}, v${sent.registerF}}, " +
        "$TEXT_REACTION_SENDER->sent(Ljava/lang/Object;Ljava/lang/Object;Z)V")

    // j8l(text, size): one drawn reaction; its paint is in v0.
    val drawn = method("Lj8l;", "<init>", "Ljava/lang/String;", "I")
    val textSize = drawn.onlyCall("setTextSize")
    check(drawn.getInstruction<FiveRegisterInstruction>(textSize).registerC == 0) { "j8l: the paint is not in v0" }
    drawn.addInstructions(textSize + 1, "invoke-static {v0}, $TEXT_REACTIONS->tint(Landroid/text/TextPaint;)V")

    // ff4.j(count, texts): fills the chip.
    val fill = method("Lff4;", "j", "I", "Ljava/util/ArrayList;")
    val create = fill.callsTo("<init>").single { (it.value as ReferenceInstruction).reference.toString().startsWith("Lj8l;") }
    val made = create.value as FiveRegisterInstruction
    fill.addInstructions(create.index, """
        invoke-static {v${made.registerD}, v${made.registerE}}, $TEXT_REACTIONS->chipText(Ljava/lang/String;I)Ljava/lang/String;
        move-result-object v${made.registerD}
    """.trimIndent())

    // ff4.f(): measures the chip. The room of the texts is added to the width of its number (ff4.o); v0 is ff4.g.
    val measure = method("Lff4;", "f")
    val number = measure.onlyCall("V") + 1
    check(measure.getInstruction<OneRegisterInstruction>(number).registerA == 1) { "ff4.f: the width is not in v1" }
    measure.addInstructions(number + 1, """
        invoke-static {v0, v1}, $TEXT_REACTIONS->chipEnd(${list}I)I
        move-result v1
    """.trimIndent())

    // ff4.a(canvas): v0 is the chip, v3 its reactions, v4 the index and v15 the left edge of the one being drawn.
    val draw = method("Lff4;", "a", "Landroid/graphics/Canvas;")
    val instructions = draw.implementation!!.instructions.toList()
    val numberText = draw.onlyCall("drawText")
    val numberLeft = instructions[numberText - 2]
    check(numberLeft.opcode == Opcode.INT_TO_FLOAT && (numberLeft as TwoRegisterInstruction).registerA == 8 &&
        numberLeft.registerB == 11) { "ff4.a: the number is not placed as expected" }
    val emojiLeft = instructions.indices.single { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.INT_TO_FLOAT && (instruction as TwoRegisterInstruction).registerA == 15 &&
            instruction.registerB == 15
    }
    val firstGet = draw.callsTo("get").first().value as FiveRegisterInstruction
    check(firstGet.registerC == 3 && firstGet.registerD == 4 && emojiLeft < numberText) { "ff4.a: unexpected registers" }
    // Last first, so the indexes stay right. v8 is overwritten by the instruction after.
    draw.addInstructions(numberText - 2, """
        iget-object v8, v0, Lff4;->g:Ljava/util/ArrayList;
        invoke-static {v8, v11}, $TEXT_REACTIONS->chipEnd(${list}I)I
        move-result v11
    """.trimIndent())
    draw.addInstructions(emojiLeft, """
        invoke-static {v3, v4, v15}, $TEXT_REACTIONS->chipLeft(${list}II)I
        move-result v15
    """.trimIndent())

    // p9l.b(position): a tab of the reaction details. v5 is the emoji view, p1 its reaction, v6 the 25dp width.
    val tab = method("Lp9l;", "b", "I")
    val data = tab.onlyCall("setData")
    val shown = tab.getInstruction<FiveRegisterInstruction>(data)
    val width = tab.callsTo("j").last().index + 1
    check(shown.registerC == 5 && shown.registerD == 9 && tab.implementation!!.registerCount == 10 && width > data &&
        tab.getInstruction<OneRegisterInstruction>(width).registerA == 6) { "p9l.b: unexpected registers" }
    tab.addInstructions(width + 1, """
        invoke-static {v5, v6}, $TEXT_REACTIONS->tabWidth(Landroid/view/View;I)I
        move-result v6
    """.trimIndent())
    tab.addInstructions(data + 1, """
        invoke-static {v5, p1}, $TEXT_REACTIONS->tab(Landroid/view/View;Ljava/lang/String;)Landroid/view/View;
        move-result-object v5
    """.trimIndent())

    // e9l.f(...): the notification; t97.a(from, to, text) tells whether the reaction is an emoji.
    val notification = mutableClassDefBy("Le9l;").methods.single { method ->
        method.name == "f" && method.returnType == "Ljava/lang/String;"
    }.also(hooked::add)
    val isEmoji = notification.callsTo("a").single { (it.value as ReferenceInstruction).reference.toString().startsWith("Lt97;") }
    val text = (isEmoji.value as FiveRegisterInstruction).registerF
    val answer = notification.getInstruction<OneRegisterInstruction>(isEmoji.index + 1).registerA
    notification.addInstructions(isEmoji.index + 2, """
        invoke-static {v$answer, v$text}, $TEXT_REACTIONS->inNotification(ZLjava/lang/String;)Z
        move-result v$answer
    """.trimIndent())

    hooked.forEach { registerTouched(PatchId.CUSTOM_REACTIONS, it) }
}

private fun MutableMethod.callsTo(name: String) = implementation!!.instructions.withIndex().filter { (_, instruction) ->
    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == name
}

private fun MutableMethod.onlyCall(name: String) =
    callsTo(name).also { check(it.size == 1) { "$definingClass->${this.name}: $name is not called once" } }.single().index
