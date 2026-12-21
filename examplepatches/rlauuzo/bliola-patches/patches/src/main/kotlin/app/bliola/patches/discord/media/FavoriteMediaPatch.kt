// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.media

import app.bliola.patches.discord.misc.phoenix.EXTENSION_PACKAGE
import app.bliola.patches.discord.misc.phoenix.guestRuntimeMethod
import app.bliola.patches.discord.misc.phoenix.phoenixBridgePatch
import app.bliola.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.hex.hexPatch

private const val PHOENIX = "lib/arm64-v8a/libapp.so"

/**
 * The media viewer shows its star when this check returns a GIF favorite for the media shown, whose kind is in w25:
 * 0 for an image, 1 for a video and 2 for a GIF video. The check leaves out videos and images that are not animated.
 * Without those two branches, a video goes the way of a GIF video.
 *
 * ```
 * 3f 07 00 71  cmp  w25, #1
 * c0 03 00 54  b.eq (no favorite)
 * ...
 * 88 a2 4b 39  ldrb w8, [x20, #0x2e8] (animated)
 * c8 02 00 36  tbz  w8, #0, (no favorite)
 * ```
 *
 * The favorite then needs the format of a video for every kind but an image, where Discord gives it to kind 2 alone.
 *
 * ```
 * 3f 0b 00 71  cmp  w25, #2       ->  cmp  w25, #0
 * ...
 * ea 17 9f 1a  cset w10, eq       ->  cset w10, ne
 * ```
 */
private val offerEveryMediaPatch = hexPatch(block = {
    "3f 07 00 71 c0 03 00 54 08 0a 80 52 0a 09 80 52 09 34 80 52" asPatternTo
            "3f 07 00 71 1f 20 03 d5 08 0a 80 52 0a 09 80 52 09 34 80 52" inFile PHOENIX
    "88 a2 4b 39 c8 02 00 36 08 13 80 52 0a 12 80 52" asPatternTo
            "88 a2 4b 39 1f 20 03 d5 08 13 80 52 0a 12 80 52" inFile PHOENIX
    "3f 0b 00 71 ff 0b 00 f9 ea 27 0f 29 ea 17 9f 1a" asPatternTo
            "3f 03 00 71 ff 0b 00 f9 ea 27 0f 29 ea 07 9f 1a" inFile PHOENIX
})

@Suppress("unused")
val favoriteMediaPatch = patch(
    name = "Favorite any media",
    description = "Shows Discord's GIF favorites star for every image and video in the media viewer, not only for GIFs. " +
            "A favorite video shows as a still in the GIF picker.",
    // Opt-in, as it has no switch in the menu.
    default = false
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    dependsOn(phoenixBridgePatch, offerEveryMediaPatch)

    execute {
        guestRuntimeMethod("registerFeatures").method.addInstructions(
            0,
            "invoke-static { }, ${EXTENSION_PACKAGE}media/Media;->showStillsOfVideos()V"
        )
    }
}
