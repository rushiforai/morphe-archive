package app.morphe.patches.spotify.layout.images

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.spotify.shared.Constants.COMPATIBILITY_SPOTIFY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lapp/morphe/extension/spotify/patches/BlockImagesPatch;"

/**
 * Code from the extension calls the original methods, so it is not hooked.
 */
private const val EXTENSION_PACKAGE_PREFIX = "Lapp/morphe/extension/"

private const val BITMAP_FACTORY = "Landroid/graphics/BitmapFactory;"
private const val IMAGE_DECODER = "Landroid/graphics/ImageDecoder;"
private const val DRAWABLE_CLASS = "Landroid/graphics/drawable/Drawable;"

private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val OPTIONS = "Landroid/graphics/BitmapFactory\$Options;"
private const val RECT = "Landroid/graphics/Rect;"
private const val INPUT_STREAM = "Ljava/io/InputStream;"
private const val FILE_DESCRIPTOR = "Ljava/io/FileDescriptor;"
private const val STRING = "Ljava/lang/String;"
private const val SOURCE = "Landroid/graphics/ImageDecoder\$Source;"
private const val HEADER_LISTENER = "Landroid/graphics/ImageDecoder\$OnHeaderDecodedListener;"

private const val MEDIA_CODEC = "Landroid/media/MediaCodec;"
private const val MEDIA_CODEC_LIST = "Landroid/media/MediaCodecList;"
private const val MEDIA_CODEC_INFO_ARRAY = "[Landroid/media/MediaCodecInfo;"
private const val MEDIA_FORMAT = "Landroid/media/MediaFormat;"

/**
 * An Android method that decodes an image or creates a video decoder, and the static extension
 * method that replaces it. A virtual method is replaced by an extension method that takes the
 * object as its first parameter.
 */
private class HookTarget(
    val definingClass: String,
    val name: String,
    val descriptor: String,
    val extensionName: String,
    val virtual: Boolean = false,
) {
    val key = "$definingClass->$name$descriptor"

    val extensionDescriptor = if (virtual) "($definingClass${descriptor.substring(1)}" else descriptor
}

/**
 * Every image that Spotify downloads (covers, artists, podcasts, profiles, ads, banners)
 * is turned into pixels by one of these calls, whatever image loader library the app uses.
 * The app's own icons and resources are loaded by Android itself, so they are not affected.
 */
private val HOOK_TARGETS = listOf(
    // BitmapFactory.
    HookTarget(BITMAP_FACTORY, "decodeStream", "($INPUT_STREAM)$BITMAP", "decodeStream"),
    HookTarget(BITMAP_FACTORY, "decodeStream", "($INPUT_STREAM$RECT$OPTIONS)$BITMAP", "decodeStream"),
    HookTarget(BITMAP_FACTORY, "decodeByteArray", "([BII)$BITMAP", "decodeByteArray"),
    HookTarget(BITMAP_FACTORY, "decodeByteArray", "([BII$OPTIONS)$BITMAP", "decodeByteArray"),
    HookTarget(BITMAP_FACTORY, "decodeFile", "($STRING)$BITMAP", "decodeFile"),
    HookTarget(BITMAP_FACTORY, "decodeFile", "($STRING$OPTIONS)$BITMAP", "decodeFile"),
    HookTarget(BITMAP_FACTORY, "decodeFileDescriptor", "($FILE_DESCRIPTOR)$BITMAP", "decodeFileDescriptor"),
    HookTarget(BITMAP_FACTORY, "decodeFileDescriptor", "($FILE_DESCRIPTOR$RECT$OPTIONS)$BITMAP", "decodeFileDescriptor"),

    // ImageDecoder (Android 9 and later).
    HookTarget(IMAGE_DECODER, "decodeBitmap", "($SOURCE)$BITMAP", "decodeBitmap"),
    HookTarget(IMAGE_DECODER, "decodeBitmap", "($SOURCE$HEADER_LISTENER)$BITMAP", "decodeBitmap"),
    HookTarget(IMAGE_DECODER, "decodeDrawable", "($SOURCE)$DRAWABLE", "decodeDrawable"),
    HookTarget(IMAGE_DECODER, "decodeDrawable", "($SOURCE$HEADER_LISTENER)$DRAWABLE", "decodeDrawable"),

    // Drawable.
    HookTarget(DRAWABLE_CLASS, "createFromStream", "($INPUT_STREAM$STRING)$DRAWABLE", "createFromStream"),
    HookTarget(DRAWABLE_CLASS, "createFromPath", "($STRING)$DRAWABLE", "createFromPath"),

    // Video (Canvas, video clips and video podcasts). The video decoders are hidden from the app and
    // can't be created, so the player has no way to play video and keeps playing the audio.
    HookTarget(MEDIA_CODEC_LIST, "getCodecInfos", "()$MEDIA_CODEC_INFO_ARRAY", "getCodecInfos", virtual = true),
    HookTarget(MEDIA_CODEC_LIST, "findDecoderForFormat", "($MEDIA_FORMAT)$STRING", "findDecoderForFormat", virtual = true),
    HookTarget(MEDIA_CODEC, "createDecoderByType", "($STRING)$MEDIA_CODEC", "createDecoderByType"),
    HookTarget(MEDIA_CODEC, "createByCodecName", "($STRING)$MEDIA_CODEC", "createByCodecName"),
).associateBy { it.key }

/**
 * Checked first, so the full key is only built for calls to these classes.
 */
private val HOOKED_CLASSES = setOf(BITMAP_FACTORY, IMAGE_DECODER, DRAWABLE_CLASS, MEDIA_CODEC, MEDIA_CODEC_LIST)

private val MethodReference.key: String
    get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * A call to one of [HOOK_TARGETS], and the smali call to the extension that replaces it,
 * with the same registers.
 */
private class Hook(val index: Int, val replacement: String)

private fun Instruction.toHookOrNull(index: Int): Hook? {
    val isStatic = opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE
    val isVirtual = opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE
    if (!isStatic && !isVirtual) return null

    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (reference.definingClass !in HOOKED_CLASSES) return null

    val target = HOOK_TARGETS[reference.key] ?: return null
    if (target.virtual != isVirtual) return null
    val extensionMethod = "$EXTENSION_CLASS->${target.extensionName}${target.extensionDescriptor}"

    return when (this) {
        is FiveRegisterInstruction -> {
            val registers = listOf(registerC, registerD, registerE, registerF, registerG)
                .take(registerCount)
                .joinToString { "v$it" }
            Hook(index, "invoke-static { $registers }, $extensionMethod")
        }

        is RegisterRangeInstruction -> {
            val last = startRegister + registerCount - 1
            Hook(index, "invoke-static/range { v$startRegister .. v$last }, $extensionMethod")
        }

        else -> null
    }
}

@Suppress("unused")
val blockImagesPatch = patch(
    name = "Block images",
    description = "Blocks every image in Spotify (album covers, artists, podcasts, profiles, ads, " +
        "notification and lock screen art) and all video (Canvas, video clips, video podcasts), " +
        "as if the app had no access to them. Audio is not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)

    extendWith("extensions/spotify.mpe")

    execute {
        val logger = Logger.getLogger("BlockImagesPatch")

        // Find the classes first, and change them after the iteration is done.
        val classesToPatch = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PACKAGE_PREFIX)) return@classDefForEach

            val hasHook = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.toHookOrNull(0) != null } == true
            }
            if (hasHook) classesToPatch += classDef.type
        }

        var hookCount = 0
        classesToPatch.forEach { classType ->
            mutableClassDefBy(classType).methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach

                // Each call is replaced by a call of the same size, so the indices don't move.
                val hooks = instructions.mapIndexedNotNull { index, instruction ->
                    instruction.toHookOrNull(index)
                }
                hooks.forEach { hook ->
                    method.replaceInstruction(hook.index, hook.replacement)
                    hookCount++
                }
            }
        }

        if (hookCount == 0) {
            throw PatchException("Block images: no image or video call was found in the app")
        }

        logger.info("Block images: replaced $hookCount image and video calls in ${classesToPatch.size} classes")
    }
}
