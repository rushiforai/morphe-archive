package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/**
 * Native RNFB config constant read by the camera wrapper. A truthy value
 * selects Locket's stock full-photo path; false keeps the fast snapshot path.
 */
private const val FULL_CAMERA_KEY = "android_full_capture"

/**
 * MaterialCommunityIcons glyph only present in the icon map. It has no other
 * bytecode references, so it can be repurposed as [FULL_CAMERA_KEY] without
 * changing any displayed text.
 */
private const val UNUSED_CAMERA_STRING = "briefcase-variant-outline"

/**
 * Hermes bytecode of `isApiLevelInRange(platformApiLevel, range)` in the
 * Locket 1.247.3 bundle. The function reads `range.min`/`range.max`, treating
 * missing bounds as -Infinity/Infinity, and returns whether the API level is
 * inside the range.
 *
 * The capture handler calls it only to decide whether the slow full
 * `takePhoto` path is required:
 *
 *   isApiLevelInRange(platformApiLevel, takePhotoApiLevels) ||
 *       captureMethod === 'takePhoto'
 *
 * Locket ships `take_photo_api_levels = { min: 34 }`, so on Android 14+ the
 * shipped `takeSnapshot` default is ignored and every capture uses
 * `takePhoto`. The patched function returns false while the Locket Extra
 * switch is on, and falls through to this original body when it is off.
 */
private val API_LEVEL_RANGE_PATTERN = (
    "6c0201760476038200036e0101aa0c000181000103be08000403008e068100010336030001b536010002" +
        "b011000304900700110001049217007704ba0e03047003000000000000f0ff150002039215007703ba0c" +
        "0103300339010303e76a130002015c00"
    ).hexToByteArray()

/**
 * Wraps `isApiLevelInRange()` with a check for the native full-capture flag.
 * A missing flag falls back to the fast path, matching the patch's default.
 */
internal val locketFastCameraCodePatch = resourcePatch(
    description = "Adds the camera capture-mode wrapper to Locket's Hermes bundle."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        // `android_full_capture` is not in Locket's string table. Repurpose an
        // unused icon name so the wrapper can look the native constant up.
        bytecode.replaceHermesString(
            oldValue = UNUSED_CAMERA_STRING,
            newValue = FULL_CAMERA_KEY,
            label = "the unused camera string"
        )
        val fullCameraId = bytecode.hermesStringId(FULL_CAMERA_KEY)
        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")

        val originalOffset = bytecode.indexOfSequence(API_LEVEL_RANGE_PATTERN)
        if (originalOffset == -1) {
            throw PatchException(
                "Could not locate isApiLevelInRange() in $HERMES_BUNDLE_PATH."
            )
        }
        if (bytecode.indexOfSequence(API_LEVEL_RANGE_PATTERN, originalOffset + 1) != -1) {
            throw PatchException(
                "isApiLevelInRange() is not unique in $HERMES_BUNDLE_PATH."
            )
        }

        val headerOffset = bytecode.findHermesFunctionHeaderOffset(
            originalOffset,
            API_LEVEL_RANGE_PATTERN.size
        )
        val frameSize = (bytecode.readUInt32(headerOffset + 8) ushr 25) and 0x7F
        if (frameSize < 6) {
            throw PatchException(
                "isApiLevelInRange() has no register for the camera switch."
            )
        }

        // If the switch is off, run the untouched stock body. If it is on (or
        // the native constant is unavailable), return false immediately.
        val originalStart = Label()
        val guard = HermesBytecodeBuilder().apply {
            getGlobalObject(5)
            getById(5, 5, 0, nativeModuleProxyId)
            getById(5, 5, 1, configModuleId)
            getById(5, 5, 2, fullCameraId)
            jmpTrue(originalStart, 5)
            loadConstFalse(0)
            ret(0)
            mark(originalStart)
        }.build()

        val newBody = ByteArray(guard.size + API_LEVEL_RANGE_PATTERN.size)
        guard.copyInto(newBody)
        API_LEVEL_RANGE_PATTERN.copyInto(newBody, guard.size)

        // Append the wrapper before the SHA-1 footer and point the function
        // header at it. Internal branches in the copied stock body stay valid
        // because Hermes branch offsets are relative to each instruction.
        val footerOffset = bytecode.size - HERMES_SHA1_SIZE
        val patched = bytecode.copyOf(bytecode.size + newBody.size)
        bytecode.copyInto(patched, 0, 0, footerOffset)
        bytecode.copyInto(patched, patched.size - HERMES_SHA1_SIZE, footerOffset)
        newBody.copyInto(patched, footerOffset)

        val headerWord0 = patched.readUInt32(headerOffset)
        val paramCount = (headerWord0 ushr 25) and 0x7F
        val functionName = (patched.readUInt32(headerOffset + 4) ushr 15) and 0x1FFFF
        patched.writeUInt32(
            headerOffset,
            (footerOffset and 0x01FFFFFF) or (paramCount shl 25)
        )
        patched.writeUInt32(
            headerOffset + 4,
            (newBody.size and 0x7FFF) or (functionName shl 15)
        )
        patched.writeUInt32(32, patched.size)

        patched.rehashHermes()
        bundle.writeBytes(patched)
    }
}

/**
 * Adds a "Fast camera shutter" switch to Locket Extra. The switch defaults to
 * fast preview-frame capture; turning it off restores the stock full-photo
 * path. The choice is read from the RNFB config constants when the bridge
 * starts, so a change applies after an app restart.
 */
@Suppress("unused")
val locketFastCameraPatch = bytecodePatch(
    name = "Faster camera shutter",
    description = "Adds a Locket Extra switch between fast preview-frame capture and a full " +
        "photo on Android 14+. Fast capture may miss focus/exposure and loses HDR or " +
        "low-light quality.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketFastCameraCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize settings before the React Native bridge reads constants,
        // and mark the camera hooks as available to the Extra menu.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markFastCameraPatchApplied()V")
        }

        // Publish the full/fast choice as an RNFB config module constant.
        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addCameraConfigConstant(Ljava/util/Map;)V"
            )
        }
    }
}
