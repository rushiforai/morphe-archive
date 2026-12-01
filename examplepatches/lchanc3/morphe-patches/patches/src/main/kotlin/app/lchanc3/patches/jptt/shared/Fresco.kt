package app.lchanc3.patches.jptt.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * What this build of JPTT calls the parts of Fresco the patches use. From 3.9.8
 * on most of Fresco is obfuscated, so each name is read off JPTT's own code that
 * uses it (JPTT's classes keep their names), or found by its shape. See
 * Bridges.kt for how the extension gets to call them.
 */

/** Keeps its name: JPTT's own code refers to it from a class R8 leaves alone. */
internal const val IMAGE_REQUEST_BUILDER_CLASS = "Lcom/facebook/imagepipeline/request/ImageRequestBuilder;"

private const val FRESCO_REGION_DECODER_CLASS = "Lcom/joshua/jptt/ui/FrescoRegionDecoder;"

/**
 * `FrescoRegionDecoder.init(Context, Uri)`, the full size viewer's way of getting
 * a picture's bytes: it fetches the encoded image through Fresco's pipeline,
 * waits for it, and closes the data source. Every call the preload makes is in
 * it, so it is where their names are read from.
 */
internal object FrescoRegionDecoderInitFingerprint : Fingerprint(
    definingClass = FRESCO_REGION_DECODER_CLASS,
    name = "init",
    returnType = "Landroid/graphics/Point;",
    parameters = listOf("Landroid/content/Context;", "Landroid/net/Uri;"),
)

/**
 * `onNewResult()` of the subscriber [FrescoRegionDecoderInitFingerprint] waits
 * on, which checks `DataSource.isFinished()` first. The method keeps its name,
 * because JPTT's class implements it; its parameter, the data source, does not.
 */
internal object FrescoRegionDecoderNewResultFingerprint : Fingerprint(
    name = "onNewResult",
    returnType = "V",
    parameters = listOf("L"),
    custom = { _, classDef -> classDef.type.startsWith(FRESCO_REGION_DECODER_CLASS.removeSuffix(";") + "\$") },
)

/** The calls it takes to fetch an encoded image through Fresco and watch it arrive. */
internal class EncodedImageFetch(
    /** `Fresco.getImagePipeline()`. */
    val getImagePipeline: Call,
    /** `ImageRequestBuilder.newBuilderWithSource(Uri)`. */
    val newBuilderWithSource: Call,
    /** `ImageRequestBuilder.build()`. */
    val build: Call,
    /** `ImagePipeline.fetchEncodedImage(ImageRequest, Object)`, which returns the data source. */
    val fetchEncodedImage: Call,
    /** `DataSource.isFinished()`. */
    val isFinished: Call,
    /** `DataSource.hasFailed()`. */
    val hasFailed: Call,
    /** `DataSource.close()`. */
    val close: Call,
) {
    val dataSourceType get() = fetchEncodedImage.returnType
}

internal fun BytecodePatchContext.encodedImageFetch(): EncodedImageFetch {
    val init = calls(FrescoRegionDecoderInitFingerprint.method)

    val build = init.single("ImageRequestBuilder.build() in FrescoRegionDecoder.init()") {
        it.definingClass == IMAGE_REQUEST_BUILDER_CLASS && it.parameterTypes.isEmpty() &&
            it.returnType != IMAGE_REQUEST_BUILDER_CLASS
    }
    val newBuilderWithSource = init.single("ImageRequestBuilder.newBuilderWithSource() in FrescoRegionDecoder.init()") {
        it.definingClass == IMAGE_REQUEST_BUILDER_CLASS && it.returnType == IMAGE_REQUEST_BUILDER_CLASS &&
            it.parameterTypes == listOf("Landroid/net/Uri;")
    }
    val fetchEncodedImage = init.single("ImagePipeline.fetchEncodedImage() in FrescoRegionDecoder.init()") {
        it.parameterTypes == listOf(build.returnType, "Ljava/lang/Object;")
    }
    val dataSource = fetchEncodedImage.returnType
    val getImagePipeline = init.single("Fresco.getImagePipeline() in FrescoRegionDecoder.init()") {
        it.parameterTypes.isEmpty() && it.returnType == fetchEncodedImage.definingClass
    }
    val close = init.filter { it.definingClass == dataSource && it.name == "close" }.distinct()
        .single("DataSource.close() in FrescoRegionDecoder.init()") { it.returnType == "Z" }
    val hasFailed = init.single("DataSource.hasFailed() in FrescoRegionDecoder.init()") {
        it.definingClass == dataSource && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.name != "close"
    }
    val isFinished = calls(FrescoRegionDecoderNewResultFingerprint.method)
        .firstOrNull { it.definingClass == dataSource && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        ?: throw PatchException("The full size viewer's subscriber no longer asks whether its data source is finished.")

    return EncodedImageFetch(getImagePipeline, newBuilderWithSource, build, fetchEncodedImage, isFinished, hasFailed, close)
}

/** `ImageRequestBuilder.setRequestPriority(Priority)` and the `Priority.LOW` to pass it. */
internal class LowPriority(val setRequestPriority: MethodReference, val low: FieldReference)

/**
 * Nothing in JPTT sets a priority, so this is found by shape: the builder method
 * that takes an enum whose constants are LOW, MEDIUM and HIGH. Enum constants
 * keep their names as strings, whatever their fields are called.
 */
internal fun BytecodePatchContext.lowPriority(): LowPriority {
    val builder = classDefBy(IMAGE_REQUEST_BUILDER_CLASS)

    fun lowConstant(type: String): FieldReference? {
        val enum = classDefByOrNull(type)?.takeIf { it.superclass == "Ljava/lang/Enum;" } ?: return null
        val instructions = enum.methods.firstOrNull { it.name == "<clinit>" }
            ?.implementation?.instructions?.toList() ?: return null
        val strings = instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
        }
        if (!strings.containsAll(listOf("LOW", "MEDIUM", "HIGH"))) return null
        val lowIndex = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "LOW"
        }
        return instructions.drop(lowIndex).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
    }

    val candidates = builder.methods.mapNotNull { method ->
        val parameter = method.parameterTypes.singleOrNull()?.toString() ?: return@mapNotNull null
        if (method.returnType != IMAGE_REQUEST_BUILDER_CLASS) return@mapNotNull null
        lowConstant(parameter)?.let { low -> LowPriority(method, low) }
    }
    return candidates.singleOrNull() ?: throw PatchException(
        "Expected one ImageRequestBuilder method taking Fresco's Priority, found ${candidates.size}.",
    )
}
