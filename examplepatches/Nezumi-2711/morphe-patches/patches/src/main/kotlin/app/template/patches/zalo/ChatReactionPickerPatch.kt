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
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction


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
val chatReactionPickerPatch = patch(
    name = "Chat reaction picker",
    description = "Enables the chat reaction picker without the matching subscription package. Each chat has its own default reaction, chosen in the chat's options and sent by double-tapping a text message instead of the react button.",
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
        registerApplied(PatchId.CHAT_REACTION_PICKER)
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

        registerHooks(PatchId.CHAT_REACTION_PICKER, method)
        hookDefaultReaction()
        registerChatInfoRowFeature(PatchId.CHAT_REACTION_PICKER, REACTION_CHAT_ROW)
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
        registerTouched(PatchId.CHAT_REACTION_PICKER, method)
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
        registerTouched(PatchId.CHAT_REACTION_PICKER, method)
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
    registerTouched(PatchId.CHAT_REACTION_PICKER, icons)
}
