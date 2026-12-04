package app.morphe.patches.shadhin.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.matchSingle
import app.morphe.patches.shadhin.shared.Constants.COMPATIBILITY_SHADHIN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

val accessContentPatch =
    patch(
        name = "Access content",
        description = "Enables access to content.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_SHADHIN)

        execute {
            FetchStreamingUrlFingerprint.matchSingle().originalMethod.apply {
                val parameterIndex =
                    parameters.indexOfFirst { parameter ->
                        parameter.annotations
                            .flatMap { it.elements }
                            .any { it.value.toString() == "\"ContentType\"" }
                    }

                Fingerprint(filters = listOf(methodCall(this))).matchAllMethodIndicesForEach {
                    val instruction = getInstruction<FiveRegisterInstruction>(it)

                    addInstruction(
                        it,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            when (parameterIndex) {
                                0 -> instruction.registerD
                                1 -> instruction.registerE
                                2 -> instruction.registerF
                                else -> throw NotImplementedError()
                            },
                            ImmutableStringReference("S"),
                        ),
                    )
                }
            }
        }
    }
