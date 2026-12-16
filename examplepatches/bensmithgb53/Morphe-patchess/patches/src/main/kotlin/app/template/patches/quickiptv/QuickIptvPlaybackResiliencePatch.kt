package app.template.patches.quickiptv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QUICK_IPTV

private const val RESILIENCE_CLASS = "Lapp/template/extension/QuickIptvPlaybackResilience;"

@Suppress("unused")
val quickIptvPlaybackResiliencePatch = patch(
    name = "Improve Live Stream Stability & Auto-Reconnect",
    description = "Prevents live streams from permanently stopping when download speed drops to 0 B/s by tuning HTTP read timeouts, monitoring buffering stalls, and automatically reconnecting with exponential backoff on 0 B/s stalls, unexpected stream endings, and recoverable network errors.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICK_IPTV)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Tune DefaultHttpDataSource.Factory (Lpo0;) before Lsr1.<init> and attach controller at end of Lc33.<init>.
        val sr1InitIndex = PlayerControllerInitFingerprint.instructionMatches.last().index
        PlayerControllerInitFingerprint.method.addInstructions(
            sr1InitIndex,
            """
                invoke-static {v0}, $RESILIENCE_CLASS->tuneHttpDataSourceFactory(Ljava/lang/Object;)V
            """
        )

        val initMethod = PlayerControllerInitFingerprint.method
        val initReturnIndex = initMethod.implementation!!.instructions.lastIndex
        initMethod.addInstructions(
            initReturnIndex,
            """
                move-object/from16 v0, p0
                invoke-static {v0}, $RESILIENCE_CLASS->onPlayerControllerCreated(Ljava/lang/Object;)V
            """
        )

        // 2. Track channel switches / reconnects in Lc33;.b(Ljava/lang/String;J)V.
        PlayerControllerPlayUrlFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $RESILIENCE_CLASS->onPlayUrl(Ljava/lang/Object;Ljava/lang/String;)V
            """
        )

        // 3. Monitor STATE_BUFFERING (0 B/s stall watchdog) & unexpected STATE_ENDED in Lb33;.k(I)V.
        PlayerListenerOnPlaybackStateChangedFingerprint.method.addInstructions(
            1,
            """
                invoke-static {v10, p1}, $RESILIENCE_CLASS->onPlaybackStateChanged(Ljava/lang/Object;I)V
            """
        )

        // 4. Reset reconnect backoff after stable playback in Lb33;.G(Z)V.
        PlayerListenerOnIsPlayingChangedFingerprint.method.addInstructions(
            1,
            """
                invoke-static {v13, p1}, $RESILIENCE_CLASS->onIsPlayingChanged(Ljava/lang/Object;Z)V
            """
        )

        // 5. Intercept terminal/blocked error decisions (Lfe3; / Lce3;) in Lb33;.v(Lz31;)V and auto-reconnect.
        val fe3CheckIndex = PlayerListenerOnPlayerErrorFingerprint.instructionMatches.last().index
        PlayerListenerOnPlayerErrorFingerprint.method.addInstructionsWithLabels(
            fe3CheckIndex,
            """
                invoke-static {v13, v1, p1}, $RESILIENCE_CLASS->shouldInterceptError(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v2
                if-eqz v2, :continue
                return-void
                :continue
                nop
            """
        )
    }
}
