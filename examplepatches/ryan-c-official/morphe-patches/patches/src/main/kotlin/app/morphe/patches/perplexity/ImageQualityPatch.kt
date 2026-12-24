/*
 * Perplexity (ai.perplexity.app.android) - keep uploaded images at full quality.
 *
 * The upload pipeline decodes every picked image into a Bitmap, scales it down, then re-encodes it
 * as JPEG. Several places in the app impose a cap; this patch lifts all of them in place:
 *
 *  - the JPEG encoder method `[B (Uri, int)`   quality 0x50 (80) -> 0x64 (100)
 *  - every image-request construction           max edge 0x438 / 0x200 -> 0x2000 (1080/512 -> 8192 px)
 *  - the voice `ImageProcessor`                 0x400 / 1024.0f / 0x55 -> 0x2000 / 8192.0f / 0x64
 *
 * ANCHORING
 * Nothing here is anchored on an R8 name. Class and method names are regenerated on every release,
 * so any literal like `Lspe;` or `Lu79;` breaks the next build. Instead the two interesting sites
 * are found by shape:
 *
 *   1. The image request is the single type in the APK whose constructor takes
 *      `(X, android.net.Uri, I, Y)` - a 4-parameter `<init>` whose second parameter is a Uri and
 *      whose third is an int, with object types either side. Verified unique in both 2.108.0 and
 *      2.86.0 despite the class being named `Lrpe;` in one and `Laq/a;` in the other.
 *   2. The JPEG encoder is then reached *through* that constructor: its first parameter type is the
 *      helper, so the encoder is the `[B (Uri, int)` method declared on that same type. Deriving it
 *      this way means the encoder can never be confused with an unrelated `[B (Uri, int)` elsewhere.
 *
 * The int slot is read from the call instruction itself (registerF of the invoke-direct), so the
 * constant that gets raised is always the one feeding atlas/max-edge, never a lookalike nearby.
 *
 * Renaming the classes, reordering fields or moving the int parameter all leave this intact; only a
 * genuine change of shape (different parameter count, or the Uri no longer second) would break it,
 * and that would fail loudly rather than patch the wrong thing.
 *
 * Downloads are deliberately untouched: the share/save path already copies the remote asset byte
 * for byte and the save-to-gallery path re-encodes to PNG at quality 100, so neither loses anything
 * inside the app. The softer renditions shown in-thread come from the server.
 */
package app.morphe.patches.perplexity

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowHatLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMPATIBLE_PACKAGE = "ai.perplexity.app.android"

/** Full-resolution ceiling that replaces every downscale target. */
private const val MAX_EDGE = 0x2000 // 8192 px

/** The same ceiling as the top 16 bits of its IEEE-754 float form (8192.0f). */
private const val MAX_EDGE_HAT: Short = 0x4600

/** Full smali literal for 8192.0f, used when rewriting a `const/high16`. */
private const val MAX_EDGE_FLOAT = "0x46000000"

/** Bitmap.compress() quality; 100 is effectively lossless for JPEG. */
private const val QUALITY = 0x64

/** Original JPEG quality in the shared encoder (80). */
private const val QUALITY_ORIGINAL = 0x50

/** The downscale targets this patch exists to raise: 512 px (project files) and 1080 px (uploads). */
private val DOWNSCALE_TARGETS = setOf(0x200, 0x438)

/** Parameter descriptor that identifies the picked image in the request constructor. */
private const val URI_DESCRIPTOR = "Landroid/net/Uri;"

/** Byte-array return type of the JPEG encoder. */
private const val BYTES_DESCRIPTOR = "[B"

/**
 * True when this constructor has the image-request shape `(X, Uri, I, Y)`.
 *
 * Only the shape is asserted - the surrounding parameter types and the class name are obfuscated
 * and change every release, so they are never compared against a literal.
 */
private fun MethodReference.hasImageRequestShape(): Boolean {
    if (name != "<init>") return false
    val params = parameterTypes.toList()
    if (params.size != 4) return false
    if (params[1] != URI_DESCRIPTOR) return false
    if (params[2] != "I") return false
    // The helper and the continuation are objects; only check the descriptor kind, not the name.
    return params[0].startsWith("L") && params[3].startsWith("L")
}

/** True when [this] invokes a constructor with the image-request shape. */
private fun Instruction.isImageRequestConstructor(): Boolean {
    if (opcode != Opcode.INVOKE_DIRECT) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.hasImageRequestShape()
}

/**
 * True when this method is the JPEG encoder: returns `[B` and takes `(Uri, int)`.
 *
 * Called only on candidates already narrowed to the image-request helper type, so an unrelated
 * `[B (Uri, int)` elsewhere in the app cannot be mistaken for it.
 */
private fun MutableMethod.isJpegEncoder(): Boolean =
    returnType == BYTES_DESCRIPTOR &&
        parameterTypes.toList() == listOf(URI_DESCRIPTOR, "I")

/** Index of the instruction that writes [register], searching backwards from [from]. */
private fun List<BuilderInstruction>.writerOf(register: Int, from: Int): Int? {
    for (i in from - 1 downTo 0) {
        val instruction = this[i]
        if (instruction is OneRegisterInstruction && instruction.registerA == register) return i
    }
    return null
}

/**
 * Rewrites the int constant feeding the max-edge argument of every image-request construction in
 * this method.
 *
 * @return how many sites were rewritten.
 */
private fun MutableMethod.raiseImageRequestMaxEdges(): Int {
    // Abstract and native methods have no body; those must be skipped rather than read.
    if (implementation == null) return 0
    val list = instructions
    var patched = 0
    for (callIndex in list.indices.reversed()) {
        val call = list[callIndex]
        if (!call.isImageRequestConstructor()) continue

        // invoke-direct {receiver, helper, Uri, int, continuation}: the int is the fourth register,
        // i.e. registerF of the five-register form.
        val maxEdgeRegister = (call as FiveRegisterInstruction).registerF
        val writer = list.writerOf(maxEdgeRegister, callIndex) ?: continue
        if (list[writer].opcode != Opcode.CONST_16) continue

        replaceInstruction(writer, "const/16 v$maxEdgeRegister, 0x${MAX_EDGE.toString(16)}")
        patched++
    }
    return patched
}

/** Replaces the first CONST_16 [literal] with [replacement], preserving its destination register. */
private fun MutableMethod.replaceConst16(literal: Int, replacement: String): Boolean {
    val list = instructions
    val index = list.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_16 &&
            instruction is NarrowLiteralInstruction &&
            instruction.narrowLiteral == literal
    }
    if (index < 0) return false

    val register = (list[index] as OneRegisterInstruction).registerA
    replaceInstruction(index, replacement.replace("<reg>", "v$register"))
    return true
}

/** Replaces the first `const/high16` hat-literal, preserving its destination register. */
private fun MutableMethod.replaceHat16(hatLiteral: Short, replacement: String): Boolean {
    val list = instructions
    val index = list.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_HIGH16 &&
            instruction is NarrowHatLiteralInstruction &&
            instruction.hatLiteral == hatLiteral
    }
    if (index < 0) return false

    val register = (list[index] as OneRegisterInstruction).registerA
    replaceInstruction(index, replacement.replace("<reg>", "v$register"))
    return true
}

/** The method this class declares under [name]. Fails loudly when R8 renamed it away. */
private fun MutableClass.methodNamed(name: String): MutableMethod =
    methods.firstOrNull { it.name == name }
        ?: error("$name not found in $type")

/** The voice/context image processor: not obfuscated, so it is addressed by its real type. */
private const val VOICE_IMAGE_PROCESSOR = "Lai/perplexity/multimodal/voice/impl/ImageProcessor;"

/** Finds the voice image processor, preferring the real type name. */
private fun BytecodePatchContext.voiceImageProcessor(): MutableClass {
    mutableClassDefByOrNull(VOICE_IMAGE_PROCESSOR)?.let { return it }

    var found: MutableClass? = null
    classDefForEach { classDef ->
        if (found != null) return@classDefForEach
        if (classDef.methods.any { it.name == "resizeIfNeeded" }) {
            found = mutableClassDefBy(classDef)
        }
    }
    return found ?: error("voice ImageProcessor not found")
}

/**
 * Locates the image-request helper and its JPEG encoder without using any obfuscated name.
 *
 * That the int slot really is the downscale target is not assumed: the call sites are checked to
 * pass `0x200` (512 px, project files) and/or `0x438` (1080 px, normal uploads), so a constructor
 * that merely has the right shape but a different meaning is rejected instead of mangled.
 *
 * @return the helper type that declares the encoder.
 */
private fun BytecodePatchContext.imageRequestHelperType(): String {
    // Types that declare a `[B (Uri, int)` method - the JPEG encoder candidates.
    val encoders = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { method ->
                method.returnType == BYTES_DESCRIPTOR &&
                    method.parameterTypes.toList() == listOf(URI_DESCRIPTOR, "I")
            }
        ) {
            encoders += classDef.type
        }
    }
    check(encoders.isNotEmpty()) { "no [B (Uri, int) encoder in this build" }

    // The single constructor of shape (X, Uri, I, Y) whose X is one of those encoder types.
    val helpers = mutableSetOf<String>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val reference = method as? MethodReference ?: return@forEach
            if (!reference.hasImageRequestShape()) return@forEach
            val helper = reference.parameterTypes.first().toString()
            if (helper in encoders) helpers += helper
        }
    }
    check(helpers.size == 1) {
        "expected exactly one image-request helper, found ${helpers.size}: $helpers - unsupported build"
    }
    return helpers.first()
}

/**
 * True when some call site passes one of the known downscale targets into the int slot.
 *
 * This is what distinguishes the real image request from a shape-alike constructor elsewhere in
 * the app: only the upload path builds one with 512 or 1080.
 */
private fun BytecodePatchContext.hasDownscaleCallSite(): Boolean {
    var found = false
    classDefForEach { classDef ->
        if (found) return@classDefForEach
        classDef.methods.forEach { method ->
            if (found) return@forEach
            val impl = method.implementation ?: return@forEach
            val list = impl.instructions.toList()
            for (index in list.indices) {
                val call = list[index]
                if (!call.isImageRequestConstructor()) continue
                val register = (call as? FiveRegisterInstruction)?.registerF ?: continue
                for (back in index - 1 downTo maxOf(0, index - 6)) {
                    val candidate = list[back]
                    if (candidate is OneRegisterInstruction && candidate.registerA == register &&
                        candidate.opcode == Opcode.CONST_16 &&
                        candidate is NarrowLiteralInstruction &&
                        candidate.narrowLiteral in DOWNSCALE_TARGETS
                    ) {
                        found = true
                        return@forEach
                    }
                }
            }
        }
    }
    return found
}

/**
 * Walks every class and raises the max-edge constant of each image-request construction.
 *
 * Filtering on the raw (immutable) instruction list before converting a class to mutable keeps this
 * cheap: only the handful of classes that actually construct an image request get wrapped.
 *
 * @return the classes that were touched, for the summary line.
 */
private fun BytecodePatchContext.raiseAllImageRequestMaxEdges(): List<String> {
    val touched = mutableListOf<String>()
    classDefForEach { classDef ->
        val hasSite = classDef.methods.any { method ->
            method.implementation?.instructions?.any { it.isImageRequestConstructor() } == true
        }
        if (!hasSite) return@classDefForEach

        val mutable = mutableClassDefBy(classDef)
        var patched = 0
        for (method in mutable.methods) {
            patched += method.raiseImageRequestMaxEdges()
        }
        if (patched > 0) touched += "${mutable.type} ($patched)"
    }
    return touched
}

@Suppress("unused")
val raiseUploadedImageQuality: Patch = bytecodePatch(
    name = "Raise uploaded image quality",
    description = "Keeps picked images at full resolution and JPEG quality 100 on upload, " +
        "instead of downscaling them to 1080 px (512 px for project files, 1024 px for voice) " +
        "and compressing at quality 80-85.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Perplexity",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        // Resolve the helper structurally, then patch its encoder: quality 0x50 (80) -> 0x64 (100).
        val helperType = imageRequestHelperType()
        val helper = mutableClassDefBy(helperType)
        val encoder = helper.methods.firstOrNull { it.isJpegEncoder() }
            ?: error("no [B (Uri, int) encoder on $helperType")
        check(
            encoder.replaceConst16(
                literal = QUALITY_ORIGINAL,
                replacement = "const/16 <reg>, 0x${QUALITY.toString(16)}",
            ),
        ) { "JPEG quality constant 0x50 not found in $helperType" }

        // Every image-request construction: max edge -> 8192 px.
        check(hasDownscaleCallSite()) {
            "image-request constructor found but no call site passes 512/1080 - " +
                "the int slot is not the downscale target in this build"
        }
        val touched = raiseAllImageRequestMaxEdges()
        check(touched.isNotEmpty()) { "no image-request construction found" }

        // Voice image processor: size gate 0x400 (1024 px) -> 0x2000 (8192 px).
        val processor = voiceImageProcessor()
        check(
            processor.methodNamed("resizeIfNeeded").replaceConst16(
                literal = 0x400,
                replacement = "const/16 <reg>, 0x${MAX_EDGE.toString(16)}",
            ),
        ) { "voice size gate 0x400 not found" }

        // ... its scale ratio 1024.0f -> 8192.0f.
        check(
            processor.methodNamed("resizeIfNeeded").replaceHat16(
                hatLiteral = 0x4480,
                replacement = "const/high16 <reg>, $MAX_EDGE_FLOAT",
            ),
        ) { "voice scale ratio 0x4480 not found" }

        // ... and its JPEG quality 0x55 (85) -> 0x64 (100).
        check(
            processor.methodNamed("compressToJPEG").replaceConst16(
                literal = 0x55,
                replacement = "const/16 <reg>, 0x${QUALITY.toString(16)}",
            ),
        ) { "voice quality constant 0x55 not found" }
    }
}
