package app.dieroboter.patches.meltdown

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_GEOMETRY_DASH_MELTDOWN

/**
 * Candidate 3: disable the ad consent flow.
 *
 * LiteRobTopActivity.setupGAM enables AppLovin's terms-and-privacy flow
 * (the first-launch privacy dialog) with setEnabled(true). The boolean
 * constant feeding that call is located from the call itself (scan for the
 * setEnabled invoke, read its argument register, walk back to the const/4
 * loading 1 into it) rather than by fixed instruction index, so a compiler
 * reordering in a future build fails loudly instead of silently flipping
 * whichever instruction sits at the old index.
 * A const/4 loading 0 into the argument register replaces the call in
 * place (the call is re-inserted right after it, so branch labels
 * targeting the call land on the const), rather than flipping the stock
 * constant, so
 * earlier uses of a compiler-shared constant are unaffected. The register
 * itself is overwritten, which is safe here: in 2.2.148 it is reloaded
 * with the privacy-policy URL before any later read.
 * That disables the flow while leaving the rest
 * of setupGAM — including AppLovinSdk.initialize, which rewarded video
 * depends on — untouched. The Google UMP classes in the stack are driven by
 * the mediation adapters and go quiet with the MAX flow disabled.
 */
@Suppress("unused")
val disableAdConsentPatch = bytecodePatch(
    name = "Disable ad consent flow",
    description = "Flips the AppLovin terms-and-privacy flow in LiteRobTopActivity" +
        ".setupGAM from enabled to disabled, so the first-launch ad consent dialog " +
        "never appears.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GEOMETRY_DASH_MELTDOWN)

    execute {
        val method = SetupGamFingerprint.method
        val instructions = method.implementation!!.instructions
        val setEnabledIndex = instructions.indices.firstOrNull { i ->
            (instructions[i] as? ReferenceInstruction)?.reference?.toString() ==
                "Lcom/applovin/sdk/AppLovinTermsAndPrivacyPolicyFlowSettings;->setEnabled(Z)V"
        } ?: throw PatchException("setEnabled(Z) call not found in setupGAM")
        val callInsn = instructions[setEnabledIndex] as? FiveRegisterInstruction
            ?: throw PatchException("setEnabled(Z) call is not a five-register invoke in setupGAM")
        if (callInsn.opcode != Opcode.INVOKE_VIRTUAL &&
            callInsn.opcode != Opcode.INVOKE_INTERFACE
        ) {
            throw PatchException(
                "Expected virtual/interface setEnabled(Z) call in setupGAM, " +
                    "found ${callInsn.opcode}"
            )
        }
        if (callInsn.registerCount != 2) {
            throw PatchException(
                "Expected 2 registers on setEnabled(Z) call in setupGAM, " +
                    "found ${callInsn.registerCount}"
            )
        }
        val argRegister = callInsn.registerD
        if (argRegister == callInsn.registerC) {
            throw PatchException(
                "setEnabled(Z) argument register aliases its receiver in setupGAM"
            )
        }
        // Stop at the first instruction that actually writes the argument
        // register; an intervening non-const write must not be skipped over.
        val constIndex = (setEnabledIndex - 1 downTo 0).firstOrNull { i ->
            val insn = instructions[i]
            val regA = (insn as? OneRegisterInstruction)?.registerA
            (insn.opcode.setsRegister() && regA == argRegister) ||
                (insn.opcode.setsWideRegister() && regA != null && regA + 1 == argRegister)
        } ?: throw PatchException("No instruction writing argument register for setEnabled(Z) in setupGAM")
        if (instructions[constIndex].opcode != Opcode.CONST_4) {
            throw PatchException(
                "Expected const/4 feeding setEnabled(Z), found ${instructions[constIndex].opcode}"
            )
        }
        val literal = (instructions[constIndex] as NarrowLiteralInstruction).narrowLiteral
        if (literal != 1) {
            throw PatchException("Expected setEnabled(true) literal 1 in setupGAM, found $literal")
        }
        // Replace in place, then re-insert the call after the const, so a
        // branch label targeting the call lands on the const instead of
        // skipping it. The invoke text is reconstructed from the asserted
        // shape above: virtual/interface, receiver plus one argument.
        val invokeName = if (callInsn.opcode == Opcode.INVOKE_INTERFACE) {
            "invoke-interface"
        } else {
            "invoke-virtual"
        }
        method.replaceInstruction(setEnabledIndex, "const/4 v$argRegister, 0x0")
        method.addInstructions(
            setEnabledIndex + 1,
            "$invokeName {v${callInsn.registerC}, v$argRegister}, " +
                "Lcom/applovin/sdk/AppLovinTermsAndPrivacyPolicyFlowSettings;" +
                "->setEnabled(Z)V"
        )
    }
}
