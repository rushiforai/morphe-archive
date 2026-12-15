package app.brokenn.patches.tageditor.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x

internal fun returnTrueInstructions(): List<BuilderInstruction> = listOf(
    BuilderInstruction11n(Opcode.CONST_4, 0, 1),
    BuilderInstruction11x(Opcode.RETURN, 0),
)

internal fun Fingerprint.setBody(instructions: List<BuilderInstruction>) =
    method.addInstructions(0, instructions)

internal fun Fingerprint.returnTrue() = setBody(returnTrueInstructions())
