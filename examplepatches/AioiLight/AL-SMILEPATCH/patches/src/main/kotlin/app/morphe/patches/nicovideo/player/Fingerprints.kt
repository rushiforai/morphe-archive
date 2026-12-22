package app.morphe.patches.nicovideo.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * The shared synthetic lambda class that also hosts the comment canvas's
 * OnDrawFinish callback. That callback (the branch reading
 * NicoVideoPlayerView.x) schedules the next comment update with
 * Handler.postDelayed(runnable, 8 - drawElapsedMs).
 *
 * Anchor design: instead of the lambda's obfuscated class/method name,
 * the fingerprint uses the ordered pattern inside the callback branch:
 * - an sget of an I field of NicoVideoPlayerView (a non-obfuscated app
 *   class; the field name itself is deliberately not declared, only
 *   the class and the I type),
 * - a const loading the literal 8 (the pacer budget in ms),
 * - a call to Handler.postDelayed (android.os is never obfuscated),
 * in a method returning Object with a single Object parameter.
 *
 * Verified unique across all dexes in 9.20.0 (485) and 9.21.0 (486);
 * the anchor positions inside the matched method are identical in
 * both versions (sget at @322, const-wide/16 8 at @335).
 */
object DrawFinishPacerFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Ljp/nicovideo/android/ui/widget/video/NicoVideoPlayerView;",
            type = "I",
            opcode = Opcode.SGET,
        ),
        literal(8),
        methodCall(
            definingClass = "Landroid/os/Handler;",
            name = "postDelayed",
        ),
    ),
)

/**
 * VideoPlayerFragment.onStart: the hook point where the swipe-to-fullscreen
 * extension is installed. VideoPlayerFragment is not obfuscated, so the
 * exact class/method name is stable by definition.
 *
 * This used to hook onResume, but 9.22.0 removed the onResume/onPause
 * overrides from VideoPlayerFragment entirely, so the hook moved to
 * onStart, which exists in every supported version. The extension only
 * needs the fragment's activity/window (both available by onStart) and
 * installs its window observer idempotently, so the slightly earlier
 * timing does not change behavior.
 * Verified in 9.20.0 (485), 9.21.0 (486) and 9.22.0 (487), classes5.dex.
 */
object PlayerFragmentOnStartFingerprint : Fingerprint(
    definingClass = "Ljp/nicovideo/android/ui/player/VideoPlayerFragment;",
    name = "onStart",
    returnType = "V",
    parameters = listOf(),
)

/**
 * DORMANT: this fingerprint belongs to the removed "Hide comment button
 * in player" patch and is not used by any active patch. It is still
 * written in the old name-based style and is kept only for reference.
 *
 * The CommentListButton composable (jp.nicovideo.android.ui.player.comment
 * .compose.CommentListButton, CommentListButton.kt:34): the comment button
 * shown in the player controls (bottom-right in fullscreen), icon24_comment.
 * Verified in 9.20.0 (485), classes5.dex.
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
