package app.tikkamasalla.stremio.progress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.tikkamasalla.stremio.inactive
import app.tikkamasalla.stremio.introskip.Constants
import app.tikkamasalla.stremio.introskip.hookReturnVoidWithThis
import app.tikkamasalla.stremio.tryHook
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION = "Lapp/tikkamasalla/stremio/progress/ExternalProgress;"
private const val INTRO_SETTINGS = "Lapp/tikkamasalla/stremio/introskip/IntroSkipSettings;"

private object BingePlaybackFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/tv/views/player/PlayerFragment;",
    name = "startStreamPlayback",
    parameters = listOf("Lcom/stremio/core/types/resource/Stream;", "J"),
)

private object EndNavigationFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/tv/views/player/PlayerFragment\$playerEventListener\$1;",
    name = "invoke",
    returnType = "V",
    parameters = listOf(),
)

/** Stub in the extension: true on builds without the PlayerFragment hooks (Compose), see ExternalProgress.composeBinge. */
private object BingeComposeStub : Fingerprint(
    definingClass = EXTENSION,
    name = "composeBinge",
    parameters = emptyList(),
)

private object BingePrefsFingerprint : Fingerprint(
    definingClass = "Lcom/stremio/tv/views/settings/PreferencesFragment;",
    name = "onCreatePreferences",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
)

/** Plays the next episode in the same external player when one finishes. Default ON. */
val bingeExternalPatch = bytecodePatch(
    name = "Binge with external players",
    description = "Auto-plays the next episode in the same external player when an episode finishes in Vimu, MX Player, VLC or mpv.",
    default = true,
) {
    dependsOn(externalPlayerProgressPatch)
    compatibleWith(Constants.STREMIO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // PlayerFragment hooks exist on 1.6.12 only. Compose builds (1.10.x, 1.12.x, phone 2.x) play through a
        // Compose screen: there the stock "play next" runs after a completed result and the relaunch is decided
        // in ExternalProgress.decorate (composeBinge), so the fragment hooks are dropped.
        if (BingePlaybackFingerprint.originalMethodOrNull != null) {
            tryHook("PlayerFragment.startStreamPlayback of 1.6.12") {
                BingePlaybackFingerprint.method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0, p1}, $EXTENSION->maybeBinge(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :binge_pass
                        return-void
                        :binge_pass
                        nop
                    """.trimIndent(),
                )
            } ?: inactive("Auto-play next episode in external player")
            tryHook("end of playback of 1.6.12") {
                // The internal player's end-of-playback callback: only a real end opens the next episode.
                EndNavigationFingerprint.method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {p0}, $EXTENSION->allowAutoNext(Ljava/lang/Object;)Z
                        move-result v0
                        if-nez v0, :binge_allow
                        return-void
                        :binge_allow
                        nop
                    """.trimIndent(),
                )
            } ?: inactive("Next episode only after a real end of the video")
        } else {
            tryHook("composeBinge stub") {
                BingeComposeStub.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            } ?: inactive("Auto-play next episode in external player")
        }
        tryHook("rows in the 1.6.12 settings screens") {
            hookReturnVoidWithThis(BingePrefsFingerprint.method, "$INTRO_SETTINGS->add(Landroidx/preference/PreferenceFragmentCompat;)V")
        }
    }
}
