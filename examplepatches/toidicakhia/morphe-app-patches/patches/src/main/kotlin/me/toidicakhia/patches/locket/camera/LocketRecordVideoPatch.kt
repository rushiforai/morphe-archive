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
private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"
private const val VIDEO_ENCODER = "Lme/toidicakhia/extension/locket/camera/LocketVideoEncoder;"

/**
 * Hermes bytecode of the feature-status getter. Locket's feature-gate provider
 * uses it for every gate, including `video` and `longer_video`.
 */
private val FEATURE_STATUS_PATTERN = (
    "2901002e0201016c000149000200900900730239005c022e010100920b0173013664bc0600015c007300" +
        "73005c00"
    ).hexToByteArray()

/**
 * Hermes bytecode of the schema transform that copies `maximum_duration` into
 * the `maximumDuration` field used by the camera timer. Patching this function
 * forces the 60-second limit without touching Remote Config.
 */
private val VIDEO_DURATION_TRANSFORM_PATTERN = (
    "6c01010300370201019e6940000274f836020102383f000238370101039f694000017deb5c00"
    ).hexToByteArray()

/**
 * An unused MaterialCommunityIcons glyph name. It is only stored as a value in
 * the icon map and has no bytecode references, so it can be rewritten as the
 * native constant name without changing any displayed text.
 */
private const val UNUSED_VIDEO_STRING = "clipboard-check-outline"

/**
 * Replaces the feature-status getter with a wrapper that returns `enabled` for
 * `video` and `longer_video` while the Extra switch publishes the native flag.
 * It also raises the recording limit to 60 seconds and forces the camera video
 * output to include audio.
 *
 * <p>The stock getter maps a gate to `disabled`, `enabled`, or `subscriber`
 * (which becomes `enabled` only for Gold). The wrapper checks the two video
 * keys first, then falls back to the stock body so every other gate keeps its
 * Remote Config behavior.
 */
internal val locketRecordVideoCodePatch = resourcePatch(
    description = "Adds the video feature-gate, 60-second duration and audio hooks to Locket's " +
        "Hermes bundle."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.replaceHermesString(
            oldValue = UNUSED_VIDEO_STRING,
            newValue = "android_video_recording",
            label = "the unused video icon string"
        )
        val videoFlagId = bytecode.hermesStringId("android_video_recording")
        val videoId = bytecode.hermesStringId("video")
        val longerVideoId = bytecode.hermesStringId("longer_video")
        val enabledId = bytecode.hermesStringId("enabled")
        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val configModuleId = bytecode.hermesStringId("RNFBConfigModule")
        val maximumDurationId = bytecode.hermesStringId("maximumDuration")
        val sizeId = bytecode.hermesStringId("size")
        val fileTypeId = bytecode.hermesStringId("fileType")
        val fileTypeSourceId = bytecode.hermesStringId("file_type")
        val enableAudioId = bytecode.hermesStringId("enableAudio")

        val match = Label()
        val stock = Label()
        val prefix = HermesBytecodeBuilder().apply {
            loadParam(0, 1)
            loadConstString(1, videoId)
            strictEq(2, 0, 1)
            jmpTrue(match, 2)
            loadConstString(1, longerVideoId)
            strictEq(2, 0, 1)
            jmpFalse(stock, 2)

            mark(match)
            getGlobalObject(2)
            getById(2, 2, 0, nativeModuleProxyId)
            getById(2, 2, 1, configModuleId)
            getById(2, 2, 2, videoFlagId)
            jmpFalse(stock, 2)
            loadConstString(0, enabledId)
            ret(0)

            mark(stock)
        }.build()

        var patched = bytecode.replaceHermesFunctionBodyWithAppendedCopy(
            pattern = FEATURE_STATUS_PATTERN,
            replacement = prefix + FEATURE_STATUS_PATTERN,
            highestReadCacheIndex = 2,
            label = "the feature-status getter"
        )

        // The stock transform copies Remote Config's maximum_duration. Replace
        // it with 60000 so both the default and gold configs stop at 60s.
        val durationBody = HermesBytecodeBuilder().apply {
            loadParam(1, 1)
            newObject(0)
            loadConstInt(2, 60_000)
            putNewOwnById(0, 2, maximumDurationId)
            getById(2, 1, 1, sizeId)
            putNewOwnById(0, 2, sizeId)
            getById(1, 1, 2, fileTypeSourceId)
            putNewOwnById(0, 1, fileTypeId)
            ret(0)
        }.build()
        patched = patched.replaceHermesFunctionBodyWithAppendedCopy(
            pattern = VIDEO_DURATION_TRANSFORM_PATTERN,
            replacement = durationBody,
            highestReadCacheIndex = 2,
            label = "the video-recording duration transform"
        )

        // The stock useVideoOutput() hook forwards enableAudio from the caller,
        // which Locket leaves false. Set the option to true before it builds
        // the native video output. Same-size replacement keeps all branches
        // and offsets intact.
        val audioFlagPattern = HermesBytecodeBuilder().apply {
            loadFromEnvironment(4, 3, 3)
            putNewOwnById(0, 4, enableAudioId)
        }.build()
        val audioFlagReplacement = HermesBytecodeBuilder().apply {
            loadConstTrue(4)
            loadConstTrue(4)
            putNewOwnById(0, 4, enableAudioId)
        }.build()
        patched.replaceHermesFunctionBody(
            pattern = audioFlagPattern,
            replacement = audioFlagReplacement,
            label = "the video output audio flag"
        )

        bundle.writeBytes(patched)
    }
}

/**
 * Adds a "Record video" switch to Locket Extra. While it is on, Locket shows
 * the video camera mode, records up to 60 seconds with audio and applies the
 * bitrate chosen in Locket Extra (600-1,200 kbps, default 1,000 kbps). The
 * switch is published as a native constant, so toggling it applies after an
 * app restart. The bitrate is read for each recording, so its slider applies
 * immediately.
 */
@Suppress("unused")
val locketRecordVideoPatch = bytecodePatch(
    name = "Record video",
    description = "Shows Locket's video camera mode and records up to 60-second clips with audio " +
        "without Locket Gold. A Locket Extra switch can turn it off and a slider sets the " +
        "video bitrate.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketRecordVideoCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize settings before the React Native bridge reads constants,
        // and mark the video hooks as available to the Extra menu.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markRecordVideoPatchApplied()V")
        }

        // Publish the switch value before the bridge copies the constants map.
        LocketRemoteConfigGetConstantsFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {v0}, $RUNTIME->addRecordVideoConfigConstant(Ljava/util/Map;)V"
            )
        }

        // Ask for the microphone permission that Locket never requests because
        // its stock video recorder is silent.
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                instructions.count() - 1,
                "invoke-static {p0}, $MICROPHONE->requestIfNeeded(Landroid/app/Activity;)V"
            )
        }

        // Apply Locket Extra's video bitrate to the crop encoder. The hook
        // only changes the encoder settings while the switch is on.
        LocketVideoEncoderFactoryInitFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {p1}, $VIDEO_ENCODER->configureEncoderBuilder(Ljava/lang/Object;)V"
            )
        }
    }
}
