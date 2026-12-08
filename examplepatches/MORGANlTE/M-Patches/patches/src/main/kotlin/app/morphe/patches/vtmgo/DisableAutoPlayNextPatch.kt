package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

@Suppress("unused")
val disableAutoPlayNextPatch = patch(
    name = "Disable auto-play next & end promos",
    description = "Lets you disable automatic countdown to the next episode and hide end-of-episode " +
            "promotional recommendations. Both can be toggled independently in M-Patches settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        // 1) Guard RecoAutoAdvanceController.startCountdownIfApplicable(IIZZ)V
        val autoAdvance = AutoAdvanceStartCountdownFingerprint.method
        val autoFirst = autoAdvance.implementation?.instructions?.firstOrNull()
            ?: throw PatchException("startCountdownIfApplicable has no implementation")
        autoAdvance.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $VTMGO_EXTENSION_UI->shouldBlockAutoPlayNext()Z
                move-result v0
                if-eqz v0, :proceed
                return-void
            """,
            ExternalLabel("proceed", autoFirst)
        )

        // 2) Guard LfvpVideoPlayerFragmentViewModel.onPlaybackEnded(LfvpVideo)V
        val onEnded = LfvpVideoPlayerViewModelOnPlaybackEndedFingerprint.method
        val endedFirst = onEnded.implementation?.instructions?.firstOrNull()
            ?: throw PatchException("onPlaybackEnded has no implementation")
        onEnded.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $VTMGO_EXTENSION_UI->shouldBlockEndRecommendations()Z
                move-result v0
                if-eqz v0, :proceed
                return-void
            """,
            ExternalLabel("proceed", endedFirst)
        )
    }
}
