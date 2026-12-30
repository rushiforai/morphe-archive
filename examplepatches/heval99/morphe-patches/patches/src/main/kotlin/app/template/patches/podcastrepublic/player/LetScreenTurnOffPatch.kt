package app.template.patches.podcastrepublic.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.castbox.player.KEEP_SCREEN_ON_KEY
import app.template.patches.castbox.player.LET_SCREEN_TURN_OFF
import app.template.patches.castbox.player.turnOffKeepScreenOn
import app.template.patches.shared.Constants.COMPATIBILITY_PODCASTREPUBLIC

// The two audio players, for podcasts and for the online player; both class names are kept.
internal object PodcastPlayerKeepScreenFingerprint : Fingerprint(
    definingClass = "Lfm/castbox/ui/podcast/player/AudioSubPlayerActivity;",
    name = "initKeepScreen",
    returnType = "V",
    parameters = listOf(),
    strings = listOf(KEEP_SCREEN_ON_KEY),
)

internal object OnlinePlayerKeepScreenFingerprint : Fingerprint(
    definingClass = "Lfm/castbox/ui/account/caster/player/AudioOnlinePlayerActivity;",
    name = "initKeepScreen",
    returnType = "V",
    parameters = listOf(),
    strings = listOf(KEEP_SCREEN_ON_KEY),
)

// 2026-12-24, 9.17.0: video (VideoplayerActivity) has its own flag and is left alone.
@Suppress("unused")
val letScreenTurnOffPatch = bytecodePatch(
    name = LET_SCREEN_TURN_OFF,
    description = "Stops the audio player from keeping the screen on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PODCASTREPUBLIC)

    execute {
        PodcastPlayerKeepScreenFingerprint.method.turnOffKeepScreenOn()
        OnlinePlayerKeepScreenFingerprint.method.turnOffKeepScreenOn()
    }
}
