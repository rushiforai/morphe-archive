package app.voidhack.patches.applemusic.audio

import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicQualityExtension

@Suppress("unused")
val audioQualitySheetPatch = appleMusicBytecodePatch(
    name = "Audio quality signal path",
    description = "Shows the live audio signal path (current output, source format, resampling, playback device, connected hardware, and Bluetooth codec) when you tap a Now Playing quality badge.",
) {
    category("Audio & Playback")
    dependsOn(appleMusicQualityExtension)

    dependsOn(audioQualityBasePatch)
    compatibleWith(appleMusicCompatibility)
}
