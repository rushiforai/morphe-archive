package app.zaxor.patches.maps.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VOICE_ROUTER = "Lapp/zaxor/extension/maps/VoiceSynthesisRouter;"

/**
 * The navigation speech queue's run(): takes the next instruction, looks it up in the tts-cache
 * and otherwise asks a synthesizer to write it to an audio file.
 */
internal object SpeechQueueFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Interrupted while waiting for an element in the queue."),
)

private fun Instruction.methodRefOrNull() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.invokeRegs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> throw PatchException("$opcode is not an invoke")
}

/**
 * Shared single-hook router for Google Maps' navigation speech synthesizer call.
 * Allows both "Use the system voice for navigation" and "ElevenLabs voice for navigation"
 * to coexist cleanly in the same APK without hook collision.
 */
internal val voiceSynthesisRouterPatch = bytecodePatch(
    description = "Routes Google Maps' navigation speech synthesizer through Zaxor's unified VoiceSynthesisRouter.",
) {
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val queue = SpeechQueueFingerprint.method
        val synthCalls = queue.instructions.withIndex().filter { (_, insn) ->
            val ref = insn.methodRefOrNull() ?: return@filter false
            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                ref.returnType == "Z" &&
                ref.parameterTypes.size == 3 &&
                ref.parameterTypes[2].toString() == "Ljava/lang/String;"
        }
        val (synthIndex, synthCall) = synthCalls.singleOrNull()
            ?: throw PatchException("Expected one synthesizer call in the speech queue, found ${synthCalls.size}")
        val regs = synthCall.invokeRegs()
        if (regs.size != 4) {
            throw PatchException("Expected 4 registers on speech queue synthesizer call, found ${regs.size}")
        }
        val synthRef = synthCall.methodRefOrNull()
            ?: throw PatchException("Speech queue synthesizer call missing MethodReference")

        // Bind exact stock method name into VoiceSynthesisRouter.stockMethodName() so fallback is unambiguous.
        val nameMethod = mutableClassDefBy(VOICE_ROUTER).methods.single {
            it.name == "stockMethodName" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }
        val nameFirst = nameMethod.implementation!!.instructions.first()
        nameMethod.replaceInstruction(0, "const-string v${(nameFirst as OneRegisterInstruction).registerA}, \"${synthRef.name}\"")

        val moveRes = queue.getInstruction(synthIndex + 1)
        val resReg = if (moveRes.opcode == Opcode.MOVE_RESULT) (moveRes as OneRegisterInstruction).registerA else -1
        val instrReg = regs[1]
        val pathReg = regs[3]
        if (resReg >= 0 && instrReg <= 15 && pathReg <= 15 && resReg !in regs) {
            // Zero-reflection direct fallthrough when result register does not alias any input register.
            queue.addInstructionsWithLabels(
                synthIndex,
                """
                    invoke-static {v$instrReg, v$pathReg}, $VOICE_ROUTER->tryCustom(Ljava/lang/Object;Ljava/lang/String;)Z
                    move-result v$resReg
                    if-nez v$resReg, :after_stock
                """,
                ExternalLabel("after_stock", queue.getInstruction(synthIndex + 2)),
            )
        } else {
            // Safe in-place replacement when result register aliases an input register (e.g. v10 on 26.47).
            val target = "$VOICE_ROUTER->synthesize(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z"
            queue.replaceInstruction(
                synthIndex,
                if (synthCall is RegisterRangeInstruction) {
                    "invoke-static/range {v${regs.first()} .. v${regs.last()}}, $target"
                } else {
                    "invoke-static {${regs.joinToString { "v$it" }}}, $target"
                },
            )
        }
    }
}
