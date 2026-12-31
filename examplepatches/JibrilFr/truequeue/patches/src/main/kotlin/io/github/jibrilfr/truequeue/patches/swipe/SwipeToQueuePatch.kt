package io.github.jibrilfr.truequeue.patches.swipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import io.github.jibrilfr.truequeue.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import io.github.jibrilfr.truequeue.patches.shared.EXTENSION
import io.github.jibrilfr.truequeue.patches.shared.RunCommandFingerprint
import io.github.jibrilfr.truequeue.patches.shared.commandType
import io.github.jibrilfr.truequeue.patches.shared.parseCommand
import io.github.jibrilfr.truequeue.patches.shared.settingsPatch
import io.github.jibrilfr.truequeue.patches.shared.showSetting

private const val GESTURE = "$EXTENSION/swipe/SwipeGesture;"
private const val SWIPED_SONG = "$EXTENSION/swipe/SwipedSong;"
private const val COMMAND_ROUTER = "$EXTENSION/swipe/CommandRouter;"

@Suppress("unused")
val swipeToQueuePatch = patch(
    name = "Swipe to queue",
    description = "Adds a song to the queue when you swipe it to the right, wherever songs are listed: playlists, " +
        "albums, search, artist pages and more.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(settingsPatch)

    execute {
        showSetting("hasSwipeToQueue")
        addCommandRouter()
        readCommands()

        TouchScreenFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $GESTURE->onTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z
                move-result t0
                if-eqz t0, :not_a_swipe
                return t0
                :not_a_swipe
                nop
            """,
        )
    }
}

/** Lets the extension run a command. */
private fun addCommandRouter() {
    val run = RunCommandFingerprint.originalMethod

    RunCommandFingerprint.classDef.addPatchInterface(
        COMMAND_ROUTER,
        "truequeue_run",
        """
            ${parseCommand()}
            new-instance v1, Ljava/util/HashMap;
            invoke-direct { v1 }, Ljava/util/HashMap;-><init>()V
            invoke-virtual { p0, v0, v1 }, $run
            return-void
        """,
    )
}

/** Lets the extension know what a tap would do, without doing it. */
private fun readCommands() {
    RunCommandFingerprint.method.addInstructions(
        0,
        """
            invoke-static { }, $SWIPED_SONG->isReading()Z
            move-result t0
            if-eqz t0, :run
            if-eqz p1, :run
            invoke-virtual { p1 }, ${commandType()}->toByteArray()[B
            move-result-object t0
            invoke-static { p0, t0 }, $SWIPED_SONG->isReading(${COMMAND_ROUTER}[B)Z
            move-result t0
            if-eqz t0, :run
            return-void
            :run
            nop
        """,
    )
}
