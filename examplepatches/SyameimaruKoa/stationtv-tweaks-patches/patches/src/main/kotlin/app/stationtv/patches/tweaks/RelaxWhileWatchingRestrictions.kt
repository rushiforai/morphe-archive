package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.CheckPlayingMusicWhileWatchingTVFingerprint
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.IsEnablePlayingMusicWhileWatchingTVFingerprint

val relaxWhileWatchingRestrictionsPatch = patch(
    name = "Relax while-watching restrictions",
    description = "Keeps TV volume control active when other audio is playing.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        IsEnablePlayingMusicWhileWatchingTVFingerprint.method.returnEarly(false)
        CheckPlayingMusicWhileWatchingTVFingerprint.method.returnEarly(false)
    }
}
