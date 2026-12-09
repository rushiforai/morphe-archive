package app.sjshb57.patches.qqmusic.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities

private object PlayerProgressEntranceFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/activity/player/song/PlayerSongFragment;",
    name = "setProgressBarFixedEntrance",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

@Suppress("unused")
val hidePlayerProgressEntrancePatch = patch(
    name = "Hide Player Progress Bar Ads",
    description = "Hides the promotional ad entry on the player progress bar.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Player")

    execute {
        PlayerProgressEntranceFingerprint.method.returnEarly()
    }
}
