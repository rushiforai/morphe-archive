/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.patches.pinedrama.interaction.looping

import app.morphe.patcher.Fingerprint
import app.morphe.patches.pinedrama.interaction.resume.FeedPlayCompletedFingerprint
import app.morphe.patches.pinedrama.interaction.resume.FeedPlayProgressFingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions

private const val EXTENSION_DESCRIPTOR =
    "Lapp/morphe/extension/pinedrama/interaction/StopVideoLoopingPatch;"
private const val STOPPED_VIDEO_SCREEN =
    "Lapp/morphe/extension/pinedrama/interaction/StoppedVideoScreen;"

/**
 * The video engine's setLooping. TikTok keeps the name on TTVideoEngine. PineDrama renames it
 * (`LIZIZ` on 48.0.4), and the engine only hands the call to its implementation (`LX/0aCJ`),
 * whose own copy logs "setLooping:" under the TTVideoEngine tag and keeps the flag. The
 * implementation's async subclass reaches the same method through super, so every loop request
 * comes through here.
 */
internal object VideoEngineSetLoopingFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("setLooping:", "TTVideoEngine"),
)

@Suppress("unused")
val stopVideoLoopingPatch = bytecodePatch(
    name = "Stop video looping",
    description = "Stops a video at its end instead of playing it again. Starts off. Turn it " +
        "on in HushPine settings > Playback.",
) {
    category("Playback")
    dependsOn(settingsPatch, sharedExtensionPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        VideoEngineSetLoopingFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $EXTENSION_DESCRIPTOR->overrideLooping(Z)Z
                move-result p1
            """,
        )

        // PineDrama keeps the screen on while the feed is up, playing or not, which never
        // mattered while every video looped. A video stopped at its end lets the screen time out
        // again, and the hold comes back as soon as the player moves.
        FeedPlayCompletedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $STOPPED_VIDEO_SCREEN->onPlayCompleted(Ljava/lang/String;)V",
        )
        FeedPlayProgressFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p5 }, $STOPPED_VIDEO_SCREEN->onPlayProgress(Ljava/lang/String;JJ)V",
        )

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableStopVideoLooping()V",
        )
    }
}
