package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.gold.locketUnlockGoldPatch
import me.toidicakhia.patches.locket.network.locketSpoofFirebaseCertPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.readUInt16
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.uniqueOffset
import me.toidicakhia.patches.util.writeUInt16
import me.toidicakhia.patches.util.writeUInt32

/** The picker's original 100 MiB pre-processing limit. */
private const val PICKER_MAX_FILE_BYTES = 104_857_600

/** Larger limit so a gallery video can be transcoded before upload. */
private const val CAMERA_ROLL_MAX_FILE_BYTES = 536_870_912

/** The picker's stock "too large" alert, which still names the old limit. */
private const val PICKER_TOO_LARGE_MESSAGE =
    "Please pick a photo that's 100 MB or less."

/**
 * Replacement alert naming the raised limit. Kept the same byte length as
 * [PICKER_TOO_LARGE_MESSAGE], so the Hermes string storage can be edited in
 * place without moving any offsets.
 */
private const val CAMERA_ROLL_TOO_LARGE_MESSAGE =
    "Please pick a file that is 512 MB or less."

/** Function index of Home's `onRecordingFinished` factory. */
private const val ON_RECORDING_FINISHED_FACTORY_INDEX = 52_312

/** Picker media-types setup: `MediaTypeOptions.Images` -> `mediaTypes`. */
private val PICKER_MEDIA_TYPES_SITE =
    "37030303e6ba37030304ddb93b010301".hexToByteArray()

/** `LoadConstInt r6, 104_857_600; JGreater` inside the picker generator. */
private val PICKER_SIZE_LIMIT_SITE =
    "6f0600004006a84809".hexToByteArray()

/**
 * `MediaTypes.cameraRollImage` -> payload `type` construction inside
 * `openCameraRoll`.
 */
private val CAMERA_ROLL_PAYLOAD_SITE =
    "2e0b0806370b0b0aebba370b0b0b929e3f060bd2".hexToByteArray()

/** Home's `useCameraRoll({ onSuccess })` closure, 112 bytes. */
private val HOME_ON_SUCCESS_SITE = (
    "2901002e03012776007302175b53020300022e02013b510202002e030135030273047f653f0204d2" +
        "53020300022e0301156c020153020300022e02010e36030201367702b80e030237020302f38451" +
        "0202032e0201412901012e01011d37010103a8b937010104b0ba53010200015c00"
    ).hexToByteArray()

/** Home's `onRecordingFinished` factory closure, 37 bytes. */
private val ON_RECORDING_FINISHED_FACTORY_SITE = (
    "32002901022e010102360301015c760266010059cc53010302012a0000016400005bcc5c00"
    ).hexToByteArray()

/**
 * Lets Locket's camera-roll button pick videos as well as photos and sends
 * them through the app's existing recorded-video pipeline.
 *
 * <p>The stock picker requests `MediaTypeOptions.Images` and wraps every
 * selected asset as `MediaTypes.cameraRollImage`. Three edits are needed:
 *
 * - the picker asks for `MediaTypeOptions.All`;
 * - the payload keeps its stock `cameraRollImage` type, the selected asset's
 *   `type` is copied onto it as `fileType`, and the pre-transcode size limit
 *   is raised;
 * - Home's `onSuccess` closure is relocated with a video branch. A video's
 *   `file://` URI is stripped and passed to the app's own
 *   `onRecordingFinished`, which crops it with Media3, shows the video
 *   preview, generates the thumbnail and uploads it. Photo handling is copied
 *   unchanged, so photos keep the existing cropper.
 *
 * <p>The patch class is named so it is registered after
 * [locketGoldBadgePatch]: that patch verifies the bundle's original SHA-1 and
 * must run before this patch rewrites and rehashes it.
 */
@Suppress("unused")
val locketVideoUploadPatch = resourcePatch(
    name = "Upload videos from camera roll",
    description = "Lets Locket's gallery button pick videos and sends them through the " +
        "recorded-video crop, preview and upload pipeline.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketUnlockGoldPatch)
    dependsOn(locketSpoofFirebaseCertPatch)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val imagesId = bytecode.hermesStringId("Images")
        val allId = bytecode.hermesStringId("All")
        val mediaTypeOptionsId = bytecode.hermesStringId("MediaTypeOptions")
        val cameraRollImageId = bytecode.hermesStringId("cameraRollImage")
        val typeId = bytecode.hermesStringId("type")
        val fileTypeId = bytecode.hermesStringId("fileType")
        val videoId = bytecode.hermesStringId("video")
        val uriId = bytecode.hermesStringId("uri")
        val replaceId = bytecode.hermesStringId("replace")
        val fileSchemeId = bytecode.hermesStringId("file://")
        val emptyId = bytecode.hermesStringId("")

        // 1. Expand the picker from images to images + videos.
        val mediaTypesOffset = bytecode.uniqueOffset(
            PICKER_MEDIA_TYPES_SITE,
            "Locket's camera-roll media types"
        )
        if (bytecode.readUInt16(mediaTypesOffset + 4) != mediaTypeOptionsId ||
            bytecode.readUInt16(mediaTypesOffset + 10) != imagesId
        ) {
            throw PatchException("Unexpected camera-roll picker setup.")
        }
        bytecode.writeUInt16(mediaTypesOffset + 10, allId)

        // 2. Raise the pre-transcode limit. The picker checks it before the
        // asset reaches the video pipeline.
        val sizeLimitOffset = bytecode.uniqueOffset(
            PICKER_SIZE_LIMIT_SITE,
            "Locket's camera-roll file-size limit"
        )
        if (bytecode.readUInt32(sizeLimitOffset + 2) != PICKER_MAX_FILE_BYTES) {
            throw PatchException("Locket's camera-roll file-size limit changed.")
        }
        bytecode.writeUInt32(sizeLimitOffset + 2, CAMERA_ROLL_MAX_FILE_BYTES)

        // The picker's alert still names the old limit. Both messages are the
        // same byte length, so the Hermes string storage can be edited in
        // place without moving any offsets.
        val tooLargeMessage = PICKER_TOO_LARGE_MESSAGE.toByteArray()
        val replacementMessage = CAMERA_ROLL_TOO_LARGE_MESSAGE.toByteArray()
        if (tooLargeMessage.size != replacementMessage.size) {
            throw PatchException("The camera-roll too-large message must keep its length.")
        }
        val tooLargeMessageOffset = bytecode.uniqueOffset(
            tooLargeMessage,
            "Locket's camera-roll too-large message"
        )
        replacementMessage.copyInto(bytecode, tooLargeMessageOffset)

        // 3. Keep the stock cameraRollImage type and also copy the picked
        // asset's type onto the callback payload as fileType. The stock type is
        // what photo handling keys on, so dropping it breaks gallery photos.
        val payloadOffset = bytecode.uniqueOffset(
            CAMERA_ROLL_PAYLOAD_SITE,
            "Locket's camera-roll payload construction"
        )
        val windowEnd = payloadOffset + CAMERA_ROLL_PAYLOAD_SITE.size
        val typeRegister = bytecode[payloadOffset + 1].toInt() and 0xFF
        if (bytecode[payloadOffset] != 0x2E.toByte() ||
            bytecode[windowEnd - 4] != 0x3F.toByte() ||
            bytecode[windowEnd - 2] != typeRegister.toByte() ||
            (bytecode[windowEnd - 1].toInt() and 0xFF) != typeId
        ) {
            throw PatchException("Unexpected camera-roll payload registers.")
        }
        val payloadRegister = bytecode[windowEnd - 3].toInt() and 0xFF
        // The next instruction reads the picked asset into the same type
        // register: GetByIdShort r11, r10, ...
        if (bytecode[windowEnd] != 0x36.toByte() ||
            bytecode[windowEnd + 1] != typeRegister.toByte()
        ) {
            throw PatchException("Unexpected camera-roll asset lookup.")
        }
        val assetRegister = bytecode[windowEnd + 2].toInt() and 0xFF
        val payloadHeaderOffset = bytecode.findHermesFunctionContainingOffset(payloadOffset)
        val payloadWord3 = bytecode.readUInt32(payloadHeaderOffset + 12)
        val payloadCacheIndex = ((payloadWord3 ushr 8) and 0xFF) + 1
        if (payloadCacheIndex > 0xFF) {
            throw PatchException("Locket's camera-roll picker has no free inline-cache slot.")
        }
        val payloadReplacement = HermesBytecodeBuilder().apply {
            // payload.type = MediaTypes.cameraRollImage; stock photo handling
            // checks this value before showing the cropper and generating the
            // upload thumbnail.
            loadConstString(typeRegister, cameraRollImageId)
            putNewOwnById(payloadRegister, typeRegister, typeId)
            // payload.fileType = asset.type; only the video branch uses this.
            getById(typeRegister, assetRegister, payloadCacheIndex, typeId)
            putNewOwnById(payloadRegister, typeRegister, fileTypeId)
        }.build()
        if (payloadReplacement.size != CAMERA_ROLL_PAYLOAD_SITE.size) {
            throw PatchException(
                "The camera-roll payload replacement is " +
                    "${payloadReplacement.size} bytes, expected ${CAMERA_ROLL_PAYLOAD_SITE.size}."
            )
        }
        payloadReplacement.copyInto(bytecode, payloadOffset)
        bytecode.writeUInt32(
            payloadHeaderOffset + 12,
            (payloadWord3 and 0xFFFF00FF.toInt()) or (payloadCacheIndex shl 8)
        )

        // 4. Relocate Home's onSuccess closure with a video branch.
        val factoryOffset = bytecode.uniqueOffset(
            ON_RECORDING_FINISHED_FACTORY_SITE,
            "Locket's onRecordingFinished factory"
        )
        val factoryHeaderOffset = bytecode.findHermesFunctionHeaderOffset(
            factoryOffset,
            ON_RECORDING_FINISHED_FACTORY_SITE.size
        )
        val factoryIndex =
            (factoryHeaderOffset - HERMES_HEADER_SIZE) / HERMES_FUNCTION_HEADER_SIZE
        if (factoryIndex != ON_RECORDING_FINISHED_FACTORY_INDEX) {
            throw PatchException("Unexpected Locket onRecordingFinished factory index.")
        }

        val onSuccessOffset = bytecode.uniqueOffset(
            HOME_ON_SUCCESS_SITE,
            "Home's camera-roll success handler"
        )
        val onSuccessHeaderOffset = bytecode.findHermesFunctionHeaderOffset(
            onSuccessOffset,
            HOME_ON_SUCCESS_SITE.size
        )
        val onSuccessWord2 = bytecode.readUInt32(onSuccessHeaderOffset + 8)
        val onSuccessFrameSize = (onSuccessWord2 ushr 25) and 0x7F
        val onSuccessWord3 = bytecode.readUInt32(onSuccessHeaderOffset + 12)
        val onSuccessHighestReadCacheIndex = (onSuccessWord3 ushr 8) and 0xFF
        val newHighestReadCacheIndex = onSuccessHighestReadCacheIndex + 3
        if (newHighestReadCacheIndex > 0xFF) {
            throw PatchException("Home's camera-roll handler has no free inline-cache slot.")
        }

        val original = Label()
        val replacement = HermesBytecodeBuilder().apply {
            // The picker payload has fileType: "video" only for videos.
            loadParam(1, 1)
            getById(2, 1, onSuccessHighestReadCacheIndex + 1, fileTypeId)
            loadConstString(3, videoId)
            jStrictNotEqualLong(original, 2, 3)

            // Start the loading indicator and switch Home to processing. These
            // are the stock instructions from the original handler.
            loadConstUndefined(0)
            getEnvironment(1, 0)
            append(
                bytecode.copyOfRange(
                    onSuccessOffset + 0x39,
                    onSuccessOffset + 0x6E
                )
            )

            // onRecordingFinished expects a filesystem path, not a file URI.
            loadConstUndefined(0)
            loadParam(1, 1)
            getById(1, 1, onSuccessHighestReadCacheIndex + 2, uriId)
            getById(2, 1, onSuccessHighestReadCacheIndex + 3, replaceId)
            loadConstString(3, fileSchemeId)
            loadConstString(4, emptyId)
            call3(1, 2, 1, 3, 4)

            // Create the closure through the same factory the recorder uses,
            // so it captures Home's state, then hand it the picked video path.
            createEnvironment(3)
            createClosure(3, 3, factoryIndex)
            call1(2, 3, 0)
            call2(0, 2, 0, 1)
            loadConstUndefined(0)
            ret(0)

            mark(original)
            append(bytecode.copyOfRange(onSuccessOffset, onSuccessOffset + HOME_ON_SUCCESS_SITE.size))
        }.build()

        val patched = bytecode.replaceHermesFunctionBodyWithAppendedCopy(
            pattern = HOME_ON_SUCCESS_SITE,
            replacement = replacement,
            highestReadCacheIndex = newHighestReadCacheIndex,
            label = "Home's camera-roll success handler",
            // The relocated handler calls onRecordingFinished with two
            // arguments, so keep at least the 16-register frame used by the
            // tested reference implementation.
            frameSize = maxOf(onSuccessFrameSize, 16)
        )
        bundle.writeBytes(patched)
    }
}
