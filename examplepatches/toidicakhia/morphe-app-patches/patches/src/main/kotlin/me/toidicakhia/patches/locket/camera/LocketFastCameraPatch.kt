package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/**
 * Native RNFB config constant read by the camera wrapper. A truthy value
 * selects the full-photo path; false keeps the fast snapshot path.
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
 * Both operands come from `android_camera_config`, which Locket fetches again
 * after install, so the fetched flags cannot be treated as fixed defaults.
 * The patched function returns the Extra switch value instead: true for a
 * full photo, false for the fast snapshot.
 */
private val API_LEVEL_RANGE_PATTERN = (
    "6c0201760476038200036e0101aa0c000181000103be08000403008e068100010336030001b536010002" +
        "b011000304900700110001049217007704ba0e03047003000000000000f0ff150002039215007703ba0c" +
        "0103300339010303e76a130002015c00"
    ).hexToByteArray()

/**
 * The capture handler's mode decision right after the API-range call:
 *
 *   isApiLevelInRange(...) || captureMethod === 'takePhoto'
 *
 * `captureMethod` is another Remote Config value, so leaving this comparison
 * in place lets a fetched config override the Extra switch. The patch drops
 * the comparison and keeps only the switch result, plus the stock
 * front-camera-with-flash case.
 */
private val CAPTURE_DECISION_PATTERN = (
    "90150b2e0d0246370f0d0990dc730df8410f0b0f0d90060b080b0e080c0b"
    ).hexToByteArray()

/**
 * Replaces `isApiLevelInRange()` with a native full-capture flag lookup and
 * drops the Remote Config `captureMethod` check from the capture handler. A
 * missing flag falls back to the fast path, matching the patch's default.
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

        // Return the switch value instead of the Remote Config API range. A
        // missing native constant returns false, which keeps the fast path.
        val fullCapture = Label()
        val switch = HermesBytecodeBuilder().apply {
            getGlobalObject(5)
            getById(5, 5, 0, nativeModuleProxyId)
            getById(5, 5, 1, configModuleId)
            getById(5, 5, 2, fullCameraId)
            jmpTrue(fullCapture, 5)
            loadConstFalse(0)
            ret(0)
            mark(fullCapture)
            loadConstTrue(0)
            ret(0)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = API_LEVEL_RANGE_PATTERN,
            replacement = switch,
            label = "isApiLevelInRange()"
        )

        // Keep only the switch result (r11) and the front-camera flash case
        // (r14). Jump past the removed Remote Config comparison to the stock
        // flash-mode setup that follows this block.
        val afterDecision = Label().apply { position = CAPTURE_DECISION_PATTERN.size }
        val fullDecision = Label()
        val decision = HermesBytecodeBuilder().apply {
            mov(12, 11)
            jmpTrue(fullDecision, 11)
            mov(12, 14)
            mark(fullDecision)
            jmpLong(afterDecision)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = CAPTURE_DECISION_PATTERN,
            replacement = decision,
            label = "the camera capture decision"
        )

        bundle.writeBytes(bytecode)
    }
}

/**
 * Adds a "Fast camera shutter" switch to Locket Extra. The switch defaults to
 * fast preview-frame capture; turning it off selects the full-photo path. The
 * choice is read from the RNFB config constants when the bridge starts, so a
 * change applies after an app restart. Locket's fetched camera config cannot
 * override the switch.
 */
@Suppress("unused")
val locketFastCameraPatch = bytecodePatch(
    name = "Faster camera shutter",
    description = "Adds a Locket Extra switch between fast preview-frame capture and a full " +
        "photo. The switch overrides Remote Config camera flags; fast capture may miss " +
        "focus/exposure and loses HDR or low-light quality.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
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
