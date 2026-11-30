package app.nelsonator.patches.twitter.layout.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Immersive (full-screen) video scale-mode resolver (com.x.video.tab).
 *
 * Both known shapes share the same core:
 * ```
 * int available = height - coerceAtLeast(insetTop, 0) - coerceAtLeast(insetBottom, 0);
 * float screen = width / available;
 * mode = Math.max(screen / aspect, aspect / screen) > 1.3f ? Fit : Zoom;
 * ```
 * - 12.43.0: `static VideoScaleMode L(Float, int, int, int, int)` returns the mode.
 * - 12.46.1: `static ImmersiveVideoCover L(int, int, int, boolean x4, int, Float)` returns
 *   `ImmersiveVideoCover(bottomInsetPx, mode, topInsetPx)`, with zero insets unless the mode is Zoom.
 *
 * Returning `Zoom` crops the video to fill the screen. Parameters are deliberately not
 * fingerprinted so both shapes match.
 */
object ImmersiveVideoScaleModeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    filters = listOf(
        methodCall(
            definingClass = "Lkotlin/ranges/RangesKt;",
            name = "coerceAtLeast",
            parameters = listOf("I", "I"),
            returnType = "I"
        ),
        methodCall(
            definingClass = "Ljava/lang/Math;",
            name = "max",
            parameters = listOf("F", "F"),
            returnType = "F"
        ),
        literal(1.3f),
        fieldAccess(name = "Zoom")
    )
)
