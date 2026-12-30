package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction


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

/** The two reads of `cal.o`, the default reaction: a tap on the react button (`p6c.z1`) and the photo viewer's fallback (`n8g.F`). */
private object DefaultReactionReadFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lcal;", name = "o", type = "Lm9l;"),
    ),
)

/** `ff4.a(Canvas)`: draws the reaction control of a chat row, the react button included. */
private object ReactButtonDrawFingerprint : Fingerprint(
    definingClass = "Lff4;",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
)

/** `nsb.c()`: the three one-tap reactions of the photo viewer; both viewers read it. */
private object ViewerReactionsFingerprint : Fingerprint(
    definingClass = "Lnsb;",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    filters = listOf(methodCall(definingClass = "Lm9l;", name = "a")),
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
    description = "Enables the chat reaction picker without the matching subscription package, and lets you choose the default reaction.",
    default = true,
) {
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
        attachNezumiSettings("attachReaction")
    }
}

/** The default reaction: what is sent, the picture on the button, and the first one-tap reaction of the photo viewer. */
private fun hookDefaultReaction() {
    val any = "Ljava/lang/Object;"
    DefaultReactionReadFingerprint.matchAll(2..2).forEach { match ->
        val method = match.method
        val index = match.instructionMatches.single().index
        val register = method.getInstruction<OneRegisterInstruction>(index).registerA
        method.addInstructions(index + 1, """
            invoke-static/range {v$register .. v$register}, $DEFAULT_REACTION->reaction($any)$any
            move-result-object v$register
            check-cast v$register, Lm9l;
        """.trimIndent())
        registerTouched(PatchId.CHAT_REACTION_PICKER, method)
    }

    // The button draws ff4.j (my reaction) when there is one, else the outlined heart: one null check, two uses.
    check(ReactButtonDrawFingerprint.matchAll(1..1).size == 1) { "ff4.a did not match once" }
    val draw = ReactButtonDrawFingerprint.method
    val reads = draw.instructionList().withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_OBJECT &&
            fieldOf(instruction)?.let { it.definingClass == "Lff4;" && it.name == "j" } == true
    }
    check(reads.size == 3) { "ff4.a: expected three reads of j, found ${reads.size}" }
    reads.reversed().forEach { (index, instruction) ->
        val read = instruction as TwoRegisterInstruction
        check(read.registerA != read.registerB) { "ff4.a: j overwrites the control" }
        draw.addInstructions(index + 1, """
            invoke-static {v${read.registerB}, v${read.registerA}}, $DEFAULT_REACTION->icon($any$any)$any
            move-result-object v${read.registerA}
            check-cast v${read.registerA}, Lj8l;
        """.trimIndent())
    }
    registerTouched(PatchId.CHAT_REACTION_PICKER, draw)

    check(ViewerReactionsFingerprint.matchAll(1..1).size == 1) { "nsb.c did not match once" }
    val viewer = ViewerReactionsFingerprint.method
    val returns = viewer.instructionList().withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    // The return is a branch target, so it is replaced by the call and re-added behind it.
    val (end, result) = returns.single()
    val list = (result as OneRegisterInstruction).registerA
    viewer.replaceInstruction(end, "invoke-static {v$list}, $DEFAULT_REACTION->viewerReactions(Ljava/util/List;)Ljava/util/List;")
    viewer.addInstructions(end + 1, """
        move-result-object v$list
        return-object v$list
    """.trimIndent())
    registerTouched(PatchId.CHAT_REACTION_PICKER, viewer)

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
