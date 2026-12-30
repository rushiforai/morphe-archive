package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val nowPlayingSwipeGesturesPatch = bytecodePatch(
    name = "Now Playing swipe gestures",
    description = "Swipe sideways to change songs, swipe up for lyrics (left half) or the queue (right half), and hold an artwork edge to seek.",
    default = true,
) {
    dependsOn(recordApplied("Now Playing swipe gestures"))
    category("Now Playing")

    compatibleWith(appleMusicCompatibility)
    dependsOn(playerSessionHooks)

    execute {
        enableSettingsEntry("gestures")
    }
}
