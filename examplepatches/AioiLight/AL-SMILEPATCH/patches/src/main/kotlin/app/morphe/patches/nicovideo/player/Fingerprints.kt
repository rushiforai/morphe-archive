package app.morphe.patches.nicovideo.player

import app.morphe.patcher.Fingerprint

/**
 * The shared synthetic lambda class that also hosts the comment canvas's
 * OnDrawFinish callback. That callback (the branch reading
 * NicoVideoPlayerView.x and Lf4a;->d) schedules the next comment update
 * with Handler.postDelayed(runnable, 8 - drawElapsedMs).
 * Verified in jp.nicovideo.android 9.20.0 (485), classes5.dex.
 */
object DrawFinishPacerFingerprint : Fingerprint(
    definingClass = "Lg55;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/**
 * VideoPlayerFragment.onResume: the hook point where the swipe-to-fullscreen
 * extension is installed. Verified in 9.20.0 (485), classes5.dex.
 */
object PlayerFragmentOnResumeFingerprint : Fingerprint(
    definingClass = "Ljp/nicovideo/android/ui/player/VideoPlayerFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

/**
 * The CommentListButton composable (jp.nicovideo.android.ui.player.comment
 * .compose.CommentListButton, CommentListButton.kt:34): the comment button
 * shown in the player controls (bottom-right in fullscreen), icon24_comment.
 * Verified in 9.20.0 (485), classes5.dex (Lkw0;.b, identified by the source
 * location string it passes to the composer).
 */
object CommentListButtonFingerprint : Fingerprint(
    definingClass = "Lkw0;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/ui/Modifier;",
        "Ll01;",
        "Lqx2;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
)
