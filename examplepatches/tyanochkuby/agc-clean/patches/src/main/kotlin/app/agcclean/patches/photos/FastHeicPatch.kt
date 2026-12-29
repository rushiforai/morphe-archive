package app.agcclean.patches.photos

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val ANDROID_DECODER = "Landroid/graphics/BitmapFactory;"
private const val FAST_DECODER = "$EXTENSION_PACKAGE/FastHeicDecoder;"
private const val OPTIONS = "Landroid/graphics/BitmapFactory\$Options;"

/** Matches a method of the image loader that decodes a whole picture with [decode] of Android's decoder. */
private open class DecodeFingerprint(decode: String, parameters: List<String>) : Fingerprint(
    returnType = "Landroid/graphics/Bitmap;",
    parameters = parameters,
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.getReference<MethodReference>()?.run { definingClass == ANDROID_DECODER && name == decode } == true
        } == true
    },
)

private object DecodeBytesFingerprint : DecodeFingerprint("decodeByteArray", listOf("[B", "I", "I", OPTIONS, "L"))

private object DecodeStreamFingerprint : DecodeFingerprint("decodeStream", listOf("Ljava/io/InputStream;", OPTIONS, "L"))

private object DecodeFileFingerprint : DecodeFingerprint("decodeFileDescriptor", listOf(OPTIONS))

@Suppress("unused")
val fastHeicPatch = patch(
    name = "Fast HEIC opening",
    description = "Decodes HEIC photos with the phone's video decoder instead of the much slower software one.",
    default = true,
) {
    compatibleWith(GOOGLE_PHOTOS)

    extendWith(EXTENSION)

    execute {
        listOf(DecodeBytesFingerprint, DecodeStreamFingerprint, DecodeFileFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                instructions.toList().forEachIndexed { index, instruction ->
                    val call = instruction.getReference<MethodReference>()
                    if (call?.definingClass != ANDROID_DECODER) return@forEachIndexed

                    val registers = instruction as FiveRegisterInstruction
                    replaceInstruction(
                        index,
                        BuilderInstruction35c(
                            instruction.opcode,
                            registers.registerCount,
                            registers.registerC,
                            registers.registerD,
                            registers.registerE,
                            registers.registerF,
                            registers.registerG,
                            ImmutableMethodReference(FAST_DECODER, call.name, call.parameterTypes, call.returnType),
                        ),
                    )
                }
            }
        }
    }
}
