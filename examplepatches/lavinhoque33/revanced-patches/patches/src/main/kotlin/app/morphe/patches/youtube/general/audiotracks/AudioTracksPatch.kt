package app.morphe.patches.youtube.general.audiotracks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.audiotracks.VideoFormatsMaxFrameRateFlagFingerprint
import app.morphe.patches.shared.audiotracks.audioTracksPatch
import app.morphe.patches.shared.audiotracks.getVideoFormatsMaxFrameRateGetterFingerprint
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.mainactivity.mainActivityFingerprint
import app.morphe.patches.youtube.utils.patch.PatchList.FORCE_ORIGINAL_AUDIO
import app.morphe.patches.youtube.utils.playservice.is_20_07_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_51_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_26_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_45_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/ForceOriginalAudioPatch;"
private const val DISABLE_MAX_FRAME_RATE_METHOD = "$EXTENSION_CLASS->disableVideoFormatsMaxFrameRate(Z)Z"

/**
 * Disables the feature flag that sets the decoder operating rate for the frame rate of the video
 * (30 fps without it), up to 1x playback speed. The frame rate can be overridden when the app returns
 * from the background, and that limits the available video qualities to 480p.
 * Faster playback of 60 fps videos needs the frame rate, otherwise the decoder drops most frames.
 *
 * The flag is overridden where the getter of the frame rate reads it, which the player calls
 * again each time it sets the decoder operating rate, also when the playback speed changes.
 * Removed in 21.45+, where the frame rate is always used.
 */
private fun BytecodePatchContext.disableVideoFormatsMaxFrameRateUpToNormalSpeed() {
    if (!is_20_51_or_greater) {
        // The getter reads the flag itself.
        VideoFormatsMaxFrameRateFlagFingerprint.let {
            it.method.insertLiteralOverride(it.instructionMatches.first().index, DISABLE_MAX_FRAME_RATE_METHOD)
        }
        return
    }

    // The flag is read when the method creates the format filter config, which stores it.
    val formatFilterConfigClass = VideoFormatsMaxFrameRateFlagFingerprint.method.returnType

    getVideoFormatsMaxFrameRateGetterFingerprint(formatFilterConfigClass).let {
        it.method.apply {
            val index = it.instructionMatches.first().index
            val register = getInstruction<TwoRegisterInstruction>(index).registerA

            addInstructions(
                index + 1,
                """
                    invoke-static { v$register }, $DISABLE_MAX_FRAME_RATE_METHOD
                    move-result v$register
                """
            )
        }
    }
}

@Suppress("unused")
val audioTracksPatch = audioTracksPatch(
    block = {
        compatibleWith(COMPATIBILITY_YOUTUBE)

        dependsOn(
            settingsPatch,
            versionCheckPatch,
            // The playback speed.
            videoInformationPatch,
        )
    },
    executeBlock = {
        // region add settings

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: GENERAL",
                "SETTINGS: FORCE_ORIGINAL_AUDIO"
            ),
            FORCE_ORIGINAL_AUDIO
        )

        // endregion

        if (!is_21_45_or_greater) {
            disableVideoFormatsMaxFrameRateUpToNormalSpeed()
        }
    },
    fixUseLocalizedAudioTrackFlag = { is_20_07_or_greater && !is_21_26_or_greater },
    forcedServerAdaptiveStreaming = { is_21_26_or_greater },
    shortsQualityMenuController = true,
    mainActivityOnCreateFingerprint = mainActivityFingerprint.second,
    subclassExtensionClassDescriptor = EXTENSION_CLASS,
)
