package app.dieroboter.patches.meltdown

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.BuilderTryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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
        val setEnabledMatches = instructions.indices.filter { i ->
            (instructions[i] as? ReferenceInstruction)?.reference?.toString() ==
                "Lcom/applovin/sdk/AppLovinTermsAndPrivacyPolicyFlowSettings;->setEnabled(Z)V"
        }
        if (setEnabledMatches.size != 1) {
            throw PatchException(
                "Expected exactly one setEnabled(Z) call in setupGAM, " +
                    "found ${setEnabledMatches.size}"
            )
        }
        val setEnabledIndex = setEnabledMatches.single()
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
        // Branch and switch targets, as (source index, target index)
        // pairs. Switch edges are keyed by the switch instruction, not
        // its payload: the payload usually sits at the end of the
        // method, so keying by it would miss a switch inside a checked
        // span. The linear scans below are only sound if no control
        // flow jumps into or out of the spans they check.
        val branchTargets = mutableListOf<Pair<Int, Int>>()
        instructions.forEachIndexed { i, insn ->
            if (insn is BuilderOffsetInstruction) {
                when (val targetInsn = insn.target.location.instruction) {
                    is BuilderSwitchPayload -> targetInsn.switchElements.forEach {
                        branchTargets += i to it.target.location.index
                    }
                    else -> if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                        branchTargets += i to insn.target.location.index
                    }
                }
            }
        }
        // The inserted const/4 overwrites the argument register, so the
        // first later mention of it must be a clean overwrite, not a read
        // of the clobbered value. In 2.2.148 it is reloaded with the
        // privacy-policy URL const-string before any later read.
        var killIndex: Int? = null
        for (i in setEnabledIndex + 1 until instructions.size) {
            val insn = instructions[i]
            val wide = insn.opcode.setsWideRegister() ||
                insn.opcode.name.contains("WIDE") ||
                insn.opcode.name.contains("LONG") ||
                insn.opcode.name.contains("DOUBLE")
            fun withWideHigh(list: List<Int>) =
                if (wide) list + list.map { it + 1 } else list
            val regs = when (insn) {
                is ThreeRegisterInstruction -> withWideHigh(
                    listOf(insn.registerA, insn.registerB, insn.registerC)
                )
                is TwoRegisterInstruction -> withWideHigh(
                    listOf(insn.registerA, insn.registerB)
                )
                is OneRegisterInstruction -> withWideHigh(listOf(insn.registerA))
                is FiveRegisterInstruction -> listOf(
                    insn.registerC, insn.registerD, insn.registerE,
                    insn.registerF, insn.registerG
                ).take(insn.registerCount)
                is RegisterRangeInstruction ->
                    (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                else -> emptyList()
            }
            if (argRegister !in regs) continue
            val sources = when (insn) {
                is ThreeRegisterInstruction -> withWideHigh(
                    listOf(insn.registerB, insn.registerC)
                )
                is TwoRegisterInstruction -> withWideHigh(
                    if (insn.opcode.name.endsWith("_2ADDR")) {
                        listOf(insn.registerA, insn.registerB)
                    } else {
                        listOf(insn.registerB)
                    }
                )
                else -> emptyList()
            }
            val regA = (insn as? OneRegisterInstruction)?.registerA
            val writesFirst = ((insn.opcode.setsRegister() && regA == argRegister) ||
                (insn.opcode.setsWideRegister() &&
                    (regA == argRegister || regA == argRegister - 1))) &&
                argRegister !in sources
            if (!writesFirst) {
                throw PatchException(
                    "setEnabled(Z) argument register is read after the call " +
                        "in setupGAM; overwriting it would clobber a live value"
                )
            }
            killIndex = i
            break
        }
        // A branch into the span, out of it in either direction, or an
        // exception handler escaping it could reach a later read (or a
        // loop iteration before the call) with the clobbered value
        // still live. With no killing write the span runs to the end
        // of the method, and the check still applies.
        val effectiveEnd = killIndex ?: instructions.lastIndex
        val branchEscapes = branchTargets.any { (from, target) ->
            target in setEnabledIndex + 1..effectiveEnd ||
                (from in setEnabledIndex..effectiveEnd &&
                    target !in setEnabledIndex + 1..effectiveEnd)
        }
        val handlerEscapes = method.implementation!!.tryBlocks.any { tryBlock ->
            val block = tryBlock as? BuilderTryBlock
                ?: throw PatchException(
                    "Unexpected try block type in setupGAM; the CFG " +
                        "guard cannot be trusted"
                )
            val overlapsSpan = block.start.location.index <= effectiveEnd &&
                block.end.location.index > setEnabledIndex
            overlapsSpan && block.exceptionHandlers.any { handler ->
                handler.handler.location.index !in setEnabledIndex + 1..effectiveEnd
            }
        }
        if (branchEscapes || handlerEscapes) {
            throw PatchException(
                "Control flow jumps into or out of the argument register " +
                    "overwrite span after setEnabled(Z) in setupGAM; the " +
                    "linear liveness scan cannot be trusted"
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
        // A branch target or exception handler between the literal
        // load and the call is a merge point: control could reach the
        // call without executing the load the anchor check verified.
        // In 2.2.148 the const and call are adjacent (indices 9 and
        // 10) with no such target.
        val handlerMerges = method.implementation!!.tryBlocks.any { tryBlock ->
            val block = tryBlock as? BuilderTryBlock
                ?: throw PatchException(
                    "Unexpected try block type in setupGAM; the CFG " +
                        "guard cannot be trusted"
                )
            block.exceptionHandlers.any { handler ->
                handler.handler.location.index in constIndex + 1..setEnabledIndex
            }
        }
        if (handlerMerges || branchTargets.any { (_, target) ->
                target in constIndex + 1..setEnabledIndex
            }
        ) {
            throw PatchException(
                "Control flow merges between the setEnabled(Z) literal " +
                    "load and the call in setupGAM"
            )
        }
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
