package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal val playbackModesPatch = patch {
    compatibleWith(deezerCompatibility)
    execute {
        val factory = mutableClassDefBy("LIIIlIlIIlIlIl;").methods.single {
            it.name == "IIlIllIlIIIllllI" && it.parameterTypes == listOf("I") &&
                it.returnType == "LIllIlIllIIIIIllI;"
        }
        val instructions = checkNotNull(factory.implementation).instructions
        val policy = instructions.indices.single {
            (instructions[it] as? ReferenceInstruction)?.reference.toString() ==
                "LllIIIIIIIlIIlII;->IllllIlIIlIllIll()Z"
        }
        check(instructions[policy + 1].opcode == Opcode.MOVE_RESULT)
        val branch = instructions[policy + 2] as BuilderInstruction21t
        check(branch.opcode == Opcode.IF_EQZ)
        check((instructions[policy + 4] as? ReferenceInstruction)?.reference.toString() == "LlIlIIllIlIlIII;")
        // In the music/on-demand case only, use the native standard controls
        // instead of the Free-account subclass that hides shuffle and repeat.
        // Keep the native listeners, mode cycle and nonmusic layouts.
        factory.replaceInstruction(policy + 2, BuilderInstruction10t(Opcode.GOTO, branch.target))

    }
}
