package app.morphe.patches.docubay.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.matchSingle
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY_TV
import app.morphe.patches.docubay.shared.morphe.com.epic.docubay.model.contentPlay.ContentPlayResponse
import app.morphe.patches.shared.extension.app.morphe.patcher.util.proxy.mutableTypes.returnBoxedIntegerEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/docubay/morphe/okhttp3/ResponseBody;"

val accessContentPatch =
    patch(
        name = "Access content",
        description = "Enables access to content.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY)

        execute {
            ContentPlayResponse.GetErrorcodeFingerprint
                .matchSingle()
                .method
                .returnBoxedIntegerEarly(0)

            CommonUserRequestUserIdFieldAccessFingerprint.matchAllMethodIndicesForEach {
                val instruction = getInstruction<TwoRegisterInstruction>(it)

                addInstruction(
                    it,
                    BuilderInstruction11n(Opcode.CONST_4, instruction.registerA, 0),
                )
            }

            PlayURLFingerprint.matchSingle().originalMethod.apply {
                val parameterIndex =
                    parameters.indexOfFirst { parameter ->
                        parameter.annotations
                            .flatMap { it.elements }
                            .any { it.value.toString() == "\"version\"" }
                    }

                Fingerprint(filters = listOf(methodCall(this))).matchAllMethodIndicesForEach {
                    val instruction = getInstruction<RegisterRangeInstruction>(it)

                    addInstruction(
                        it,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            instruction.startRegister + parameterIndex + 1,
                            ImmutableStringReference(""),
                        ),
                    )
                }
            }
        }
    }

@Suppress("unused")
val accessContentPatchTv =
    patch(
        name = "Access content",
        description = "Enables access to content.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY_TV)

        extendWith("extensions/docubay.mpe")

        execute {
            PlayURLFingerprintTv.matchSingle().originalMethod.apply {
                val parameterIndex =
                    parameters.indexOfFirst { parameter ->
                        parameter.annotations
                            .flatMap { it.elements }
                            .any { it.value.toString() == "\"version\"" }
                    }

                Fingerprint(filters = listOf(methodCall(this))).matchAllMethodIndicesForEach {
                    val instruction = getInstruction<RegisterRangeInstruction>(it)

                    addInstruction(
                        it,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            instruction.startRegister + parameterIndex + 1,
                            ImmutableStringReference(""),
                        ),
                    )
                }
            }

            ResponseBodyCharStreamMethodCallFingerprint.matchAllMethodIndicesForEach {
                val instruction = getInstruction<FiveRegisterInstruction>(it)
                val reference = instruction.getReference<MethodReference>()!!

                replaceInstruction(
                    it,
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        instruction.registerCount,
                        instruction.registerC,
                        instruction.registerD,
                        instruction.registerE,
                        instruction.registerF,
                        instruction.registerG,
                        ImmutableMethodReference(
                            EXTENSION_CLASS,
                            reference.name,
                            listOf(reference.definingClass) + reference.parameterTypes,
                            reference.returnType,
                        ),
                    ),
                )
            }
        }
    }
