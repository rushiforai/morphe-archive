/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CHAT_INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val VIEW = "Landroid/view/View;"

// Chat input "has text / send shown" state (p() in 26.11.01): `input.setMaxLines(4); input.setHint("");
// input.setVerticalScrollBarEnabled(true); send.setEnabled(true); input.requestFocus()`. The empty
// state o() sets 1 line and never requests focus.
private object InputExpandedStateFingerprint : Fingerprint(
    definingClass = CHAT_INPUT_BAR,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        literal(4),
        methodCall(definingClass = TEXT_VIEW, name = "setMaxLines", location = MatchAfterImmediately()),
        methodCall(definingClass = TEXT_VIEW, name = "setHint"),
        methodCall(definingClass = VIEW, name = "setVerticalScrollBarEnabled"),
        methodCall(definingClass = VIEW, name = "requestFocus"),
    ),
)

// Chat input state switch (kept name in 26.11.01): mode 2 sets 4 lines inline; 0, 1 and 3 call o()/p().
private object SetupEditTextStateFingerprint : Fingerprint(
    definingClass = CHAT_INPUT_BAR,
    name = "setupEditTextState",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("I"),
    filters = listOf(
        literal(4),
        methodCall(definingClass = TEXT_VIEW, name = "setMaxLines", location = MatchAfterImmediately()),
    ),
)

/**
 * Replaces the matched `const/4 vX, 0x4` + `invoke-virtual {vInput, vX}, TextView->setMaxLines(I)V`
 * call with `invoke-static {vInput}, MessageInputLines->applyMaxLines(TextView)V`. The const stays
 * (its register is overwritten or unused afterwards); the call is reached by fall-through only.
 */
private fun replaceMaxLines(fingerprint: Fingerprint): MutableMethod {
    val method = fingerprint.method
    val literalIndex = fingerprint.instructionMatches[0].index
    val callIndex = fingerprint.instructionMatches[1].index
    val call = method.getInstruction<FiveRegisterInstruction>(callIndex)
    check(call.registerCount == 2 && call.registerD == method.getInstruction<OneRegisterInstruction>(literalIndex).registerA) {
        "Message input lines: unexpected setMaxLines call in ${method.definingClass}->${method.name}"
    }
    val targeted = method.implementation!!.instructions.any { instruction ->
        when (instruction) {
            is BuilderOffsetInstruction -> instruction.target.location.index == callIndex
            is BuilderSwitchPayload -> instruction.switchElements.any { it.target.location.index == callIndex }
            else -> false
        }
    }
    check(!targeted) { "Message input lines: ${method.definingClass}->${method.name} instruction $callIndex is a branch target" }
    method.replaceInstruction(callIndex,
        "invoke-static {v${call.registerC}}, $MESSAGE_INPUT_LINES->applyMaxLines($TEXT_VIEW)V")
    return method
}

@Suppress("unused")
val messageInputLinesPatch = patch(
    name = "Message input lines",
    description = "Adds a setting to change how many lines the chat message input shows before scrolling.",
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
        registerApplied(PatchId.MESSAGE_INPUT_LINES)
        check(InputExpandedStateFingerprint.matchAll(1..1).size == 1)
        check(SetupEditTextStateFingerprint.matchAll(1..1).size == 1)
        val expanded = replaceMaxLines(InputExpandedStateFingerprint)
        val setup = replaceMaxLines(SetupEditTextStateFingerprint)
        registerHooks(PatchId.MESSAGE_INPUT_LINES, expanded, setup)
        attachZaxorSettings("attachMessageInputLines")
    }
}
