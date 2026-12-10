/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 458 (2026-12-09). KazeXor's idea of taking a photo's location out before it's
 * posted was the starting point; no code was taken from it.
 */
package app.morphe.patches.threads.misc.photometadata

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.localRegisterCount
import app.morphe.patches.threads.misc.extension.parameterRegister
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireParameterIntact
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Strip photo location and camera data"
internal const val PHOTO_METADATA = "$EXTENSION_PACKAGE/misc/PhotoMetadata;"
internal const val UPLOAD_PATH = "$PHOTO_METADATA->uploadPath(Ljava/lang/String;)Ljava/lang/String;"
internal const val PHOTO_LOCATION = "$PHOTO_METADATA->photoLocation(Ljava/lang/Double;)Ljava/lang/Double;"
internal const val SKIPS_CAMERA_DATA = "$PHOTO_METADATA->skipsCameraData()Z"

/** What the uploader throws when it's handed no file. Only the method that uploads a file says it. */
internal const val NO_FILE_PATH = "media file path null"

/**
 * What the other photo uploader logs when it can't attach the photo's provenance. Only its upload
 * method says it.
 */
internal const val PROVENANCE_FAILURE = "image_upload_provenance_serialization_failed"

/** What the reader of a photo's camera details logs when the photo can't be read. Only it says it. */
internal const val CAMERA_DATA_FAILURE = "Failed to read exif for shared photo"

/** The tag the photo reader asks for first of the location's four. */
internal const val GPS_LATITUDE = "GPSLatitude"

/** Where Threads keeps what it read from a photo's Exif when it adds the photo to a post. */
internal const val EXIF_IMAGE_DATA = "Lcom/instagram/creation/photo/util/shared/ExifImageData;"

private const val STRING = "Ljava/lang/String;"
private const val DOUBLE = "Ljava/lang/Double;"
private const val HASH_MAP = "Ljava/util/HashMap;"

/**
 * Keeps a photo's location and camera details from reaching Meta when it's posted.
 *
 * A photo reaches Meta two ways. The file itself goes up through one of two uploader methods: the
 * one that throws [NO_FILE_PATH] when it's handed no file, which every pending post's upload steps
 * use, and an older image uploader, the one that logs [PROVENANCE_FAILURE], which another photo
 * step and resharing to Instagram use. Each takes the file's path as a string and makes its file
 * from it, and each asks the extension for the path to upload first thing: a JPEG comes back as a
 * copy without its Exif, XMP and the rest, keeping its orientation, and anything else as it was.
 * The file's size, type and name are all worked out after that, from the copy.
 *
 * The other way is the post's own request. When a photo is added to a post, Threads reads a map of
 * camera details out of it (make, model, lens, dates, software, the maker's notes, XMP) and sends
 * the map with the post. One static method reads that map, the one that logs
 * [CAMERA_DATA_FAILURE], and it asks the extension first thing and returns an empty map on a yes,
 * without opening the photo. The same moment Threads also reads the photo's orientation and GPS
 * position into an [EXIF_IMAGE_DATA], in the one method found by its [GPS_LATITUDE] read and that
 * parameter, and each coordinate passes through the extension before it's stored. The orientation
 * is left alone, so the photo shows the right way up.
 *
 * Every anchor is a string or a kept class, and the patch refuses rather than guessing when one of
 * them isn't there exactly once or doesn't have the shape it reads.
 */
@Suppress("unused")
val stripPhotoMetadataPatch = bytecodePatch(
    name = PATCH,
    description = "Photos you post don't carry the location and camera details saved in them. Threads " +
        "uploads a copy of each JPEG without them, the picture itself unchanged. Starts off. Turn it on " +
        "in HushThreads settings > Privacy.",
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("stripPhotoMetadata")
        // Everything is found and checked before anything changes, so a refusal leaves the app as it was.
        val uploader = fileUploader()
        val imageUploader = imageUploader()
        val uploads = listOf(
            uploader to uploader.parameterRegister(uploader.pathParameter()),
            imageUploader to imageUploader.parameterRegister(imageUploader.fileParameter()),
        )
        val cameraData = cameraDataReader()
        val reader = exifReader()
        val coordinates = reader.coordinateWrites()

        for ((method, path) in uploads) {
            mutableClassDefBy(method.definingClass).findMutableMethodOf(method).addInstructions(
                0,
                """
                    invoke-static/range { $path .. $path }, $UPLOAD_PATH
                    move-result-object $path
                """,
            )
        }
        mutableClassDefBy(cameraData.definingClass).findMutableMethodOf(cameraData).run {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $SKIPS_CAMERA_DATA
                    move-result v0
                    if-eqz v0, :threads
                    new-instance v0, $HASH_MAP
                    invoke-direct { v0 }, $HASH_MAP-><init>()V
                    return-object v0
                """,
                ExternalLabel("threads", getInstruction(0)),
            )
        }
        val readerMethod = mutableClassDefBy(reader.definingClass).findMutableMethodOf(reader)
        // From the bottom up, so each index still names Threads' own instruction.
        for (site in coordinates.sortedByDescending { it.index }) {
            readerMethod.addInstructions(
                site.index,
                """
                    invoke-static/range { v${site.register} .. v${site.register} }, $PHOTO_LOCATION
                    move-result-object v${site.register}
                """,
            )
        }
        enableStatus("stripPhotoMetadata")
    }
}

/** An instruction of a hooked method and the register its hook hands the extension. */
internal data class HookSite(val index: Int, val register: Int)

internal fun Method.holdsString(value: String): Boolean = implementation?.instructions?.any {
    it.getReference<StringReference>()?.string == value
} == true

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** The uploader of a file: the one method that throws [NO_FILE_PATH]. */
internal fun BytecodePatchContext.fileUploader(): Method {
    val found = classDefByStrings(NO_FILE_PATH, StringComparisonType.EQUALS)
        .flatMap { it.methods }
        .filter { it.holdsString(NO_FILE_PATH) }
        .distinctBy { it.signature() }
    return found.singleOrNull()
        ?: throw PatchException("$PATCH: expected one file uploader throwing \"$NO_FILE_PATH\", found ${found.size}")
}

/**
 * The index of the uploader's path: its first string parameter, which it tests for null before
 * anything writes over it, the test whose null side goes to [NO_FILE_PATH].
 */
internal fun Method.pathParameter(): Int {
    val index = parameterTypes.map { it.toString() }.indexOf(STRING)
    if (index < 0) throw PatchException("$PATCH: the file uploader ${signature()} takes no string")
    val register = parameterRegisterNumber(index)
    if (register > 255) {
        throw PatchException("$PATCH: the file uploader keeps its path in v$register, past what move-result-object can write")
    }
    val body = body()
    val tests = body.indices.filter { i ->
        (body[i].opcode == Opcode.IF_EQZ || body[i].opcode == Opcode.IF_NEZ) && (body[i] as OneRegisterInstruction).registerA == register
    }
    if (tests.isEmpty()) throw PatchException("$PATCH: the file uploader ${signature()} never tests its path (v$register) for null")
    requireParameterIntact(PATCH, index, tests)
    val flow = ControlFlow.of(this)
    val noFile = body.indices.filter { body[it].getReference<StringReference>()?.string == NO_FILE_PATH }.toSet()
    if (tests.none { reachesWithin(flow, it, noFile, 3) }) {
        throw PatchException("$PATCH: the file uploader's null test of its path doesn't lead to \"$NO_FILE_PATH\"")
    }
    if (flow.jumpsOnto(0)) throw PatchException("$PATCH: the file uploader ${signature()} jumps back to its first instruction")
    return index
}

/** The older image uploader: the one method that logs [PROVENANCE_FAILURE]. */
internal fun BytecodePatchContext.imageUploader(): Method {
    val found = classDefByStrings(PROVENANCE_FAILURE, StringComparisonType.EQUALS)
        .flatMap { it.methods }
        .filter { it.holdsString(PROVENANCE_FAILURE) }
        .distinctBy { it.signature() }
    return found.singleOrNull()
        ?: throw PatchException("$PATCH: expected one image uploader logging \"$PROVENANCE_FAILURE\", found ${found.size}")
}

/**
 * The index of the image uploader's path: the one string parameter it makes a file of. It hands a
 * static string-to-file call either the parameter's own register or a copy of it, made by a move on
 * the straight run of code just before the call (the 32-bit builds copy it into a low register
 * first), and nothing writes over the parameter before that read.
 */
internal fun Method.fileParameter(): Int {
    val body = body()
    val flow = ControlFlow.of(this)
    val strings = parameterTypes.indices.filter { parameterTypes[it].toString() == STRING }
        .associateBy { parameterRegisterNumber(it) }
    // Each string parameter made into a file, with where it's read for that.
    val reads = mutableMapOf<Int, MutableList<Int>>()
    for (i in body.indices) {
        val argument = body[i].fileArgument() ?: continue
        val (index, readAt) = strings[argument]?.let { it to i } ?: copiedParameter(body, flow, i, argument, strings) ?: continue
        reads.getOrPut(index) { mutableListOf() } += readAt
    }
    val index = reads.keys.singleOrNull()
        ?: throw PatchException("$PATCH: the image uploader ${signature()} makes a file of ${reads.size} string parameter(s), not 1")
    if (parameterRegisterNumber(index) > 255) {
        throw PatchException("$PATCH: the image uploader keeps its path in v${parameterRegisterNumber(index)}, past what move-result-object can write")
    }
    requireParameterIntact(PATCH, index, reads.getValue(index))
    if (flow.jumpsOnto(0)) throw PatchException("$PATCH: the image uploader ${signature()} jumps back to its first instruction")
    return index
}

/** The register of the one string a static string-to-file call takes, or null for any other instruction. */
private fun Instruction.fileArgument(): Int? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val call = getReference<MethodReference>() ?: return null
    if (call.parameterTypes.map { it.toString() } != listOf(STRING) || call.returnType != "Ljava/io/File;") return null
    return when (this) {
        is FiveRegisterInstruction -> registerC.takeIf { registerCount == 1 }
        is RegisterRangeInstruction -> startRegister.takeIf { registerCount == 1 }
        else -> null
    }
}

private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * The string parameter [register] holds at the call at [call], and where it was read: found when
 * the last write to [register] before the call, on a run of code nothing jumps into, is a move from
 * that parameter's register. Null otherwise.
 */
private fun copiedParameter(
    body: List<Instruction>,
    flow: ControlFlow,
    call: Int,
    register: Int,
    strings: Map<Int, Int>,
): Pair<Int, Int>? {
    for (i in call - 1 downTo 0) {
        if (flow.jumpsOnto(i + 1)) return null
        val instruction = body[i]
        val written = (instruction as? OneRegisterInstruction)?.registerA?.takeIf { instruction.opcode.setsRegister() } ?: continue
        val wide = instruction.opcode.setsWideRegister()
        if (written != register && !(wide && written + 1 == register)) continue
        if (instruction.opcode !in OBJECT_MOVES) return null
        val index = strings[(instruction as TwoRegisterInstruction).registerB] ?: return null
        return index to i
    }
    return null
}

/** Whether a path of at most [steps] instructions leads from [from] to one of [to]. */
private fun reachesWithin(flow: ControlFlow, from: Int, to: Set<Int>, steps: Int): Boolean {
    var current = setOf(from)
    repeat(steps) {
        current = current.flatMap { flow.normal[it] }.toSet()
        if (current.any { it in to }) return true
    }
    return false
}

/**
 * Whether anything but a plain fall through from the instruction before jumps onto [index], so a
 * hook put in front of it would be skipped on that way in.
 */
internal fun ControlFlow.jumpsOnto(index: Int): Boolean = normal.indices.any { from ->
    index in normal[from] && (from != index - 1 || normal[from].size > 1 || instructions[from].opcode in GOTOS)
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/**
 * The reader of a photo's camera details: the one static method that logs [CAMERA_DATA_FAILURE],
 * taking the photo's path first and answering a [HASH_MAP].
 */
internal fun BytecodePatchContext.cameraDataReader(): Method {
    val found = classDefByStrings(CAMERA_DATA_FAILURE, StringComparisonType.EQUALS)
        .flatMap { it.methods }
        .filter { it.holdsString(CAMERA_DATA_FAILURE) }
        .distinctBy { it.signature() }
    val reader = found.singleOrNull()
        ?: throw PatchException("$PATCH: expected one camera details reader logging \"$CAMERA_DATA_FAILURE\", found ${found.size}")
    if (!AccessFlags.STATIC.isSet(reader.accessFlags) || reader.returnType != HASH_MAP ||
        reader.parameterTypes.firstOrNull()?.toString() != STRING
    ) {
        throw PatchException("$PATCH: the camera details reader ${reader.signature()} has another shape")
    }
    if (reader.localRegisterCount() < 1) throw PatchException("$PATCH: the camera details reader has no local register to borrow")
    if (ControlFlow.of(reader).jumpsOnto(0)) throw PatchException("$PATCH: the camera details reader jumps back to its first instruction")
    return reader
}

/**
 * The reader of a photo's orientation and location: the one static void method that asks for
 * [GPS_LATITUDE] and takes an [EXIF_IMAGE_DATA] and the photo's path.
 */
internal fun BytecodePatchContext.exifReader(): Method {
    val found = classDefByStrings(GPS_LATITUDE, StringComparisonType.EQUALS)
        .flatMap { it.methods }
        .filter { method ->
            val parameters = method.parameterTypes.map { it.toString() }
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                EXIF_IMAGE_DATA in parameters && STRING in parameters && method.holdsString(GPS_LATITUDE)
        }
        .distinctBy { it.signature() }
    return found.singleOrNull()
        ?: throw PatchException("$PATCH: expected one photo Exif reader asking for $GPS_LATITUDE, found ${found.size}")
}

/** The reader's two stores of a GPS coordinate into the [EXIF_IMAGE_DATA], each with the register it stores. */
internal fun Method.coordinateWrites(): List<HookSite> {
    val body = body()
    val sites = body.indices.filter { i ->
        body[i].opcode == Opcode.IPUT_OBJECT && body[i].getReference<FieldReference>()?.let {
            it.definingClass == EXIF_IMAGE_DATA && it.type == DOUBLE
        } == true
    }.map { HookSite(it, (body[it] as TwoRegisterInstruction).registerA) }
    if (sites.size != 2) {
        throw PatchException("$PATCH: the photo Exif reader ${signature()} stores ${sites.size} coordinate(s), not 2")
    }
    val flow = ControlFlow.of(this)
    if (sites.any { flow.jumpsOnto(it.index) }) throw PatchException("$PATCH: the photo Exif reader jumps onto a coordinate's store")
    return sites
}
