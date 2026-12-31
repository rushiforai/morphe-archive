package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Collapse chat header buttons (issue 107): hides the trailing buttons of the chat header, drawer included, behind a
// "more" button so the conversation name gets more room. Same two ChatView hooks as Conversation notes (end of
// onResume A5, end of A7 which clears the trailing items); the extension keeps the collapse in place with a
// layout listener on the header bar, since Zalo and the Notes / Mark as read patches (re)show buttons at will.
private const val COLLAPSE_CHAT_VIEW = "Lcom/zing/zalo/ui/chat/ChatView;"
private const val COLLAPSE_ZDS_ACTION_BAR = "Lcom/zing/zalo/zdesign/component/header/ZdsActionBar;"
private const val COLLAPSE_HEADER_BUTTON = "Lcom/zing/zalo/ui/chat/actionbar/ChatViewActionBarButton;"

/** `ChatView.A5()`: onResume, same fingerprint as Conversation notes / Lock chats (repeated so patches stay independent). */
private object CollapseChatResumeFingerprint : Fingerprint(
    definingClass = COLLAPSE_CHAT_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("extra_input_contact_profile"),
        string("csc_attachment_camera"),
        string("LIMIT_MEMBER_IN_GROUP_CALL"),
    ),
)

/** `ChatView.A7()`: clears the ZdsActionBar trailing items, then nulls the ChatViewActionBarButton fields. */
private object CollapseTrailingResetFingerprint : Fingerprint(
    definingClass = COLLAPSE_CHAT_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = COLLAPSE_ZDS_ACTION_BAR, returnType = "V", parameters = emptyList()),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = COLLAPSE_CHAT_VIEW, type = COLLAPSE_HEADER_BUTTON),
    ),
)

/** Calls [hook] with `this` right after the method's `super` call. */
private fun collapseHookAfterSuper(method: MutableMethod, hook: String) {
    val instructions = method.implementation!!.instructions.toList()
    val superIndex = instructions.indexOfFirst {
        val called = (it as? ReferenceInstruction)?.reference as? MethodReference
        (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) && called != null &&
            called.returnType == method.returnType &&
            called.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }
    check(superIndex >= 0) { "${method.name}: super call not found" }
    method.addInstructions(superIndex + 1, "invoke-static/range {p0 .. p0}, $hook")
}

private fun collapseIsBranchTarget(method: MutableMethod, index: Int): Boolean =
    method.implementation!!.instructions.any { instruction ->
        when (instruction) {
            is BuilderOffsetInstruction -> instruction.target.location.index == index
            is BuilderSwitchPayload -> instruction.switchElements.any { it.target.location.index == index }
            else -> false
        }
    }

@Suppress("unused")
val collapseChatHeaderButtonsPatch = patch(
    name = "Collapse chat header buttons",
    description = "Hides chat toolbar buttons behind a ⋮ button to show more of the conversation name.",
    default = false,
) {
    category("Appearance")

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
        registerApplied(PatchId.COLLAPSE_CHAT_HEADER_BUTTONS)

        check(CollapseChatResumeFingerprint.matchAll(1..1).size == 1)
        val resume = CollapseChatResumeFingerprint.method
        collapseHookAfterSuper(resume, "$CHAT_HEADER_COLLAPSE->onChatResume(Ljava/lang/Object;)V")

        check(CollapseTrailingResetFingerprint.matchAll(1..1).size == 1)
        val reset = CollapseTrailingResetFingerprint.method
        val resetCode = reset.implementation!!.instructions.toList()
        val resetReturns = resetCode.indices.filter { resetCode[it].opcode == Opcode.RETURN_VOID }
        check(resetReturns.size == 1) { "ChatView.A7: expected one return-void, found ${resetReturns.size}" }
        val resetReturn = resetReturns.single()
        check(!collapseIsBranchTarget(reset, resetReturn)) { "ChatView.A7: return-void is a branch target" }
        val thisRegister = reset.implementation!!.registerCount - 1
        check(resetCode.none { it is OneRegisterInstruction && it.opcode.setsRegister() && it.registerA == thisRegister }) {
            "ChatView.A7: p0 is overwritten"
        }
        reset.addInstructions(resetReturn, "invoke-static/range {p0 .. p0}, $CHAT_HEADER_COLLAPSE->onButtonsReset(Ljava/lang/Object;)V")

        registerHooks(PatchId.COLLAPSE_CHAT_HEADER_BUTTONS, resume, reset)
        attachNezumiSettings("attachCollapseChatHeaderButtons")
    }
}
