package app.archivetune.patches.faststart

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.archivetune.patches.shared.archiveTuneExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/archivetune/microg/extension/ShuffleFastStart;"

@Suppress("unused")
val shuffleFastStartPatch = patch(
    name = "Boost perceived shuffle speed",
    description = "Shuffling a long YouTube playlist waits until the whole playlist has loaded. This starts a random " +
        "song you have already loaded straight away, and the rest is loaded and shuffled behind it. Open the " +
        "playlist first. You can't skip that first song until the rest has loaded.\n" +
        "For liked songs, shuffle from Liked in your library instead. That list is already on your phone, so every " +
        "song is shuffled straight away.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    dependsOn(archiveTuneExtensionPatch)

    execute {
        // 1. Remember the songs of each playlist page the app loads. At the start of the constructor p1 is still the
        //    PlaylistItem, p2 the song list, and p3 and p4 the continuations, so no spare register is needed.
        PlaylistPageConstructorFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p4 }, " +
                "$EXTENSION_CLASS->rememberPage(Ljava/lang/Object;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V",
        )

        // 2. Before the shuffle queue returns its (always empty) preloadItem, let the extension fill it in. The app
        //    already plays a queue's preloadItem at once, loads the rest, and leaves that song out of the rest.
        ShuffleQueuePreloadItemFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->chooseFirstSong(Ljava/lang/Object;)V",
        )
    }
}
