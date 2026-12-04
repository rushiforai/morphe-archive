package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.uniqueOffset
import me.toidicakhia.patches.util.writeUInt32

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"

/** Native RNFB config constant read by the patched camera-config getter. */
private const val BACK_CAMERA_KEY = "android_back_camera"

/**
 * MaterialCommunityIcons glyph that is only stored in the icon table. It has no
 * other bytecode references, so it can carry [BACK_CAMERA_KEY] without changing
 * any displayed text. The replacement must keep the same 19-byte length.
 */
private const val UNUSED_ICON = "file-upload-outline"

/**
 * Start of Locket Home's camera-facing state:
 *
 *   GetByIdShort r34, r8, 25, "useState"
 *   LoadConstString r14, "front"
 *   Call2 r37, r34, r3, r14
 *
 * `getAndroidCameraConfig()` returns the camera config object used right before
 * this block. The patch replaces the string load with an indexed lookup on that
 * object, so it can carry the Extra switch value.
 */
private val INITIAL_FACING_PATTERN = (
    "36220819f8730e79a5532522030e"
    ).hexToByteArray()

/** `GetByVal r14, r86, r85`, where r85 is the constant zero. */
private val INITIAL_FACING_LOOKUP = byteArrayOf(0x49, 0x0E, 0x56, 0x55)

private const val CAMERA_CONFIG_FUNCTION_SIZE = 165
private const val CAMERA_CONFIG_SUCCESS_JUMP_OFFSET = 0x46
private const val CAMERA_CONFIG_FALLBACK_RETURN_OFFSET = 0xA1
private const val CAMERA_CONFIG_FIRST_UNUSED_CACHE = 12
private const val CAMERA_CONFIG_APPENDED_ENTRY_OFFSET = CAMERA_CONFIG_FUNCTION_SIZE
private const val CAMERA_CONFIG_APPENDED_FALLBACK_OFFSET =
    CAMERA_CONFIG_APPENDED_ENTRY_OFFSET + 5

/**
 * Adds the Extra switch value to Locket's Hermes bundle:
 *
 * - `getAndroidCameraConfig()` fills index 0 of its returned object with
 *   `"back"` or `"front"` from the native config constant.
 * - Home initializes its facing state from that index instead of `"front"`.
 *
 * Both paths of `getAndroidCameraConfig()` (parsed config and parse fallback)
 * are redirected to a small appended block, so every caller gets a complete
 * object.
 */
internal val locketDefaultBackCameraCodePatch = resourcePatch(
    description = "Reads the Locket Extra back-camera switch when the camera opens."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.replaceHermesString(
            oldValue = UNUSED_ICON,
            newValue = BACK_CAMERA_KEY,
            label = "the unused icon name"
        )

        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val backCameraId = bytecode.hermesStringId(BACK_CAMERA_KEY)
        val frontId = bytecode.hermesStringId("front")
        val backId = bytecode.hermesStringId("back")
        val cameraConfigId = bytecode.hermesStringId("android_camera_config")
        if (backCameraId > 0xFFFF || cameraConfigId > 0xFFFF) {
            throw PatchException(
                "A Hermes back-camera string ID does not fit in GetById."
            )
        }

        val facingOffset = bytecode.uniqueOffset(
            INITIAL_FACING_PATTERN,
            "Home's camera-facing initializer"
        )
        INITIAL_FACING_LOOKUP.copyInto(bytecode, facingOffset + 5)

        // The only LoadConstString of "android_camera_config" is in
        // getAndroidCameraConfig(), so it identifies the 165-byte function.
        val marker = byteArrayOf(
            0x73,
            0x00,
            (cameraConfigId and 0xFF).toByte(),
            ((cameraConfigId ushr 8) and 0xFF).toByte()
        )
        val markerOffset = bytecode.uniqueOffset(
            marker,
            "getAndroidCameraConfig()"
        )
        val headerOffset = bytecode.findHermesFunctionContainingOffset(markerOffset)
        val word0 = bytecode.readUInt32(headerOffset)
        val word1 = bytecode.readUInt32(headerOffset + 4)
        val word2 = bytecode.readUInt32(headerOffset + 8)
        val word3 = bytecode.readUInt32(headerOffset + 12)
        val functionOffset = word0 and 0x01FFFFFF
        val functionSize = word1 and 0x7FFF
        if (functionSize != CAMERA_CONFIG_FUNCTION_SIZE) {
            throw PatchException(
                "Unexpected getAndroidCameraConfig() size $functionSize."
            )
        }
        val successJump = functionOffset + CAMERA_CONFIG_SUCCESS_JUMP_OFFSET
        if (!bytecode.copyOfRange(successJump, successJump + 3)
                .contentEquals(byteArrayOf(0x90.toByte(), 0x5D, 0x03))
        ) {
            throw PatchException("Unexpected getAndroidCameraConfig() success branch.")
        }
        val fallbackReturn =
            functionOffset + CAMERA_CONFIG_FALLBACK_RETURN_OFFSET
        if (!bytecode.copyOfRange(fallbackReturn, fallbackReturn + 4)
                .contentEquals(byteArrayOf(0x5C, 0x01, 0x5C, 0x00))
        ) {
            throw PatchException("Unexpected getAndroidCameraConfig() fallback return.")
        }

        val layoutEntry = Label()
        val backFacing = Label()
        val strFacingReady = Label()
        val appended = HermesBytecodeBuilder().apply {
            // Entry from the parsed-config return path.
            mov(2, 0)
            jmp(layoutEntry)
            // Entry from the parse-fallback path.
            mov(2, 1)
            mark(layoutEntry)

            // Read NativeModules.RNFBConfigModule.android_back_camera. If any
            // part of the native path is unavailable, the bundle starts on the
            // rear lens and the native camera factory applies the actual Extra
            // switch state. A published false value selects the front lens.
            getGlobalObject(3)
            getById(3, 3, CAMERA_CONFIG_FIRST_UNUSED_CACHE, nativeModuleProxyId)
            loadConstUndefined(6)
            strictEq(5, 3, 6)
            jmpTrue(backFacing, 5)
            getById(3, 3, CAMERA_CONFIG_FIRST_UNUSED_CACHE + 1, configModuleId)
            strictEq(5, 3, 6)
            jmpTrue(backFacing, 5)
            getById(3, 3, CAMERA_CONFIG_FIRST_UNUSED_CACHE + 2, backCameraId)
            strictEq(5, 3, 6)
            jmpTrue(backFacing, 5)
            jmpTrue(backFacing, 3)
            loadConstString(4, frontId)
            jmp(strFacingReady)
            mark(backFacing)
            loadConstString(4, backId)
            mark(strFacingReady)

            loadConstZero(5)
            putOwnByIndex(2, 4, 0)
            ret(2)
        }.build()

        val footerOffset = bytecode.size - HERMES_SHA1_SIZE
        val patched = bytecode.copyOf(bytecode.size + functionSize + appended.size)
        bytecode.copyInto(patched, 0, 0, footerOffset)
        bytecode.copyInto(patched, patched.size - HERMES_SHA1_SIZE, footerOffset)
        bytecode.copyInto(
            patched,
            footerOffset,
            functionOffset,
            functionOffset + functionSize
        )
        appended.copyInto(patched, footerOffset + functionSize)

        val successDelta = CAMERA_CONFIG_APPENDED_ENTRY_OFFSET -
            CAMERA_CONFIG_SUCCESS_JUMP_OFFSET
        val fallbackDelta = CAMERA_CONFIG_APPENDED_FALLBACK_OFFSET -
            CAMERA_CONFIG_FALLBACK_RETURN_OFFSET
        if (successDelta !in 0..0xFF || fallbackDelta !in 0..0xFF) {
            throw PatchException("The back-camera branch does not fit in an 8-bit jump.")
        }
        patched[footerOffset + CAMERA_CONFIG_SUCCESS_JUMP_OFFSET] = 0x90.toByte()
        patched[footerOffset + CAMERA_CONFIG_SUCCESS_JUMP_OFFSET + 1] =
            successDelta.toByte()
        patched[footerOffset + CAMERA_CONFIG_FALLBACK_RETURN_OFFSET] = 0x8E.toByte()
        patched[footerOffset + CAMERA_CONFIG_FALLBACK_RETURN_OFFSET + 1] =
            fallbackDelta.toByte()

        val paramCount = (word0 ushr 25) and 0x7F
        val functionName = (word1 ushr 15) and 0x1FFFF
        val environmentSize = (word1 ushr 30) and 0x03
        val infoOffset = word2 and 0x01FFFFFF
        val frameSize = (word2 ushr 25) and 0x7F
        val highestCache = maxOf(
            (word3 ushr 8) and 0xFF,
            CAMERA_CONFIG_FIRST_UNUSED_CACHE + 2
        )
        val newSize = functionSize + appended.size
        patched.writeUInt32(
            headerOffset,
            (footerOffset and 0x01FFFFFF) or (paramCount shl 25)
        )
        patched.writeUInt32(
            headerOffset + 4,
            (newSize and 0x7FFF) or (functionName shl 15) or
                (environmentSize shl 30)
        )
        patched.writeUInt32(
            headerOffset + 8,
            infoOffset or (frameSize shl 25)
        )
        patched.writeUInt32(
            headerOffset + 12,
            (word3 and 0xFFFF00FF.toInt()) or (highestCache shl 8)
        )

        if (newSize > 0x7FFF) {
            throw PatchException("getAndroidCameraConfig() is too large after patching.")
        }

        patched.writeUInt32(32, patched.size)
        patched.rehashHermes()
        bundle.writeBytes(patched)
    }
}

/**
 * Adds a "Default to back camera" switch to Locket Extra. The switch defaults to
 * the rear lens and is published as an RNFB config module constant, so a change
 * applies after an app restart. Pausing Locket Extra restores the stock front
 * camera.
 */
@Suppress("unused")
val locketDefaultBackCameraPatch = bytecodePatch(
    name = "Default to back camera",
    description = "Starts the camera with the rear lens when Locket opens. A Locket Extra " +
        "switch can start with the front camera instead.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketDefaultBackCameraCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize settings before the React Native bridge reads constants,
        // and mark the camera switch as available to the Extra menu.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(
                3,
                "invoke-static {}, $SETTINGS->markBackCameraPatchApplied()V"
            )
        }

        // Publish the back/front choice as an RNFB config module constant.
        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addBackCameraConfigConstant(Ljava/util/Map;)V"
            )
        }

        // Vision Camera asks its native factory for the initial camera. Force
        // the first FRONT request to BACK while the switch is active, so the
        // setting still applies if Locket keeps a stale React state. Later
        // flips are left untouched.
        LocketDefaultCameraFingerprint.matchSingle().method.apply {
            addInstruction(
                0,
                "invoke-static {p1}, $SETTINGS->applyDefaultCameraPosition(Ljava/lang/Object;)Ljava/lang/Object;"
            )
            addInstruction(1, "move-result-object p1")
            addInstruction(
                2,
                "check-cast p1, Lcom/margelo/nitro/camera/TargetCameraPosition;"
            )
            // The last instruction returns the selected camera in v2. Mark the
            // default as applied only when a camera was actually selected, so a
            // permission denial does not consume the override.
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v2}, $SETTINGS->noteCameraSelected(Ljava/lang/Object;)V"
            )
        }
    }
}
