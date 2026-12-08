package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused")
val subtitleEnhancementsPatch = patch(
    name = "Subtitle persistence & styling",
    description = "Remembers your subtitle on/off state and preferred language across episodes, " +
            "and lets you customize subtitle text size (75%–200%) and background opacity."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        BaseVideoPlayerViewSetSelectedSubtitlesFingerprint.method.addInstruction(
            0,
            "invoke-static {p1}, $VTMGO_EXTENSION_PLAYER->onSubtitleSelected(Ljava/lang/Object;)V"
        )

        BaseVideoPlayerViewOnVideoLoadedFingerprint.method.addInstruction(
            0,
            "invoke-static {p0, p1}, $VTMGO_EXTENSION_PLAYER->onVideoLoadedRestoreSubtitles(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        SubtitlesTextViewUpdateCaptionScaleFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $VTMGO_EXTENSION_PLAYER->applySubtitleStyling(Landroid/widget/TextView;)V"
        )

        SubtitlesTextViewUpdateCaptionStyleFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $VTMGO_EXTENSION_PLAYER->applySubtitleStyling(Landroid/widget/TextView;)V"
        )
    }
}
