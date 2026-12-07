// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SoftwareEqualizerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10-band EQ, Reverb, Loudness, Balance, Mono & Safe Ceiling DSP
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.AUDIO_STUDIO_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val softwareEqualizerPatch = patch(
    name = "Software EQ & Audio Studio",
    description = "Injects a zero-clip software Media3 AudioProcessor providing 10-band EQ (14 presets), preamp, bass shelf, Schroeder reverb, -14 LUFS loudness normalizer, stereo balance, mono downmix, stereo width, and safe ear-protection volume ceiling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SOFTWARE_EQUALIZER)
        ensureExoPlayerPlayHooked()

        val processorChainCtor = exactMethod(
            "Landroidx/media3/exoplayer/audio/DefaultAudioSink\$DefaultAudioProcessorChain;",
            name = "<init>",
            parameters = listOf("[Landroidx/media3/common/audio/AudioProcessor;"),
        )
        processorChainCtor.addInstructions(
            0,
            """
                invoke-static { p1 }, $AUDIO_STUDIO_CLASS->withProcessor([Landroidx/media3/common/audio/AudioProcessor;)[Landroidx/media3/common/audio/AudioProcessor;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
