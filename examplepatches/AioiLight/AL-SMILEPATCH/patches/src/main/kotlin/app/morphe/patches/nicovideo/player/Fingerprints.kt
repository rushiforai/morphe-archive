package app.morphe.patches.nicovideo.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * The shared synthetic lambda class that also hosts the comment canvas's
 * OnDrawFinish callback. That callback (the branch reading
 * NicoVideoPlayerView's companion int field) schedules the next comment
 * update with Handler.post / Handler.postDelayed(runnable, 8 - drawElapsedMs).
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
 * Verified unique across all dexes in 9.20.0 (485), 9.21.0 (486), and
 * 9.22.1 (488).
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
 * The comment playback clock's advance method (z4a.a()I in 9.22.1).
 *
 * Reads playback speed, System.currentTimeMillis(), getCurrentPosition() and
 * isPlaying() from the player adapter interface, then runs a tiered drift
 * heuristic with 1000 / 2000 / 500 / 750 ms thresholds before returning the
 * comment timestamp as an integer ms.
 *
 * Anchor design: zero obfuscated names — combines System.currentTimeMillis,
 * the un-obfuscated adapter interface methods getCurrentPosition()I and
 * isPlaying()Z, and the distinctive float threshold literals 2000f / 500f /
 * 750f in a parameterless instance method returning I.
 */
object CommentClockAdvanceFingerprint : Fingerprint(
    isStatic = false,
    returnType = "I",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/lang/System;",
            name = "currentTimeMillis",
            parameters = listOf(),
            returnType = "J",
        ),
        methodCall(
            name = "getCurrentPosition",
            parameters = listOf(),
            returnType = "I",
            opcode = Opcode.INVOKE_INTERFACE,
        ),
        methodCall(
            name = "isPlaying",
            parameters = listOf(),
            returnType = "Z",
            opcode = Opcode.INVOKE_INTERFACE,
        ),
        literal(2000.0f),
        literal(500.0f),
        literal(750.0f),
    ),
)

/**
 * The comment layout helper that computes a comment's horizontal offset at a
 * given timestamp (ts1.b(Lss1;I)I in 9.22.1).
 *
 * For scrolling comments it evaluates:
 *     (int) (-(timeMs - (startMs - 1000L)) * ((double)(canvasW + commentW) / (durationMs + 1000L)))
 * truncating the result to int.
 *
 * Anchor design: instance method (L, I) -> I with the exact double-precision
 * scroll arithmetic sequence around literal 1000L.
 */
object CommentXCalcFingerprint : Fingerprint(
    isStatic = false,
    returnType = "I",
    parameters = listOf("L", "I"),
    filters = listOf(
        literal(1000L),
        opcode(Opcode.INT_TO_DOUBLE),
        opcode(Opcode.LONG_TO_DOUBLE),
        opcode(Opcode.DIV_DOUBLE_2ADDR),
        opcode(Opcode.NEG_LONG),
        opcode(Opcode.LONG_TO_DOUBLE),
        opcode(Opcode.MUL_DOUBLE_2ADDR),
        opcode(Opcode.DOUBLE_TO_INT),
    ),
)

/**
 * The per-frame position updater lambda (vi.invoke(Object, Object)Object in
 * 9.22.1) that calls CommentXCalcFingerprint, adds (canvasViewW + canvasW) / 2
 * for scrolling comments, and writes the integer X field on the comment item.
 */
object CommentPositionUpdateFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        methodCall({ CommentXCalcFingerprint.method }),
        opcode(Opcode.DIV_INT_LIT8),
        opcode(Opcode.IPUT),
    ),
)

/**
 * The per-comment canvas draw lambda (x.invoke(Object)Object in 9.22.1) that
 * reads each comment's X coordinate and calls CommentTextDrawFingerprint
 * (he0.c) for every line (both chunked long-comment and normal paths) plus
 * Canvas.drawRect for highlighted/own comments.
 */
object CommentDrawItemFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall({ CommentTextDrawFingerprint.method }),
        methodCall(
            definingClass = "Landroid/graphics/Canvas;",
            name = "drawRect",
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
