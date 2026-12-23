package app.tdortman.patches.twitter.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER

/**
 * Modifier builder in the video viewer that attaches the horizontal swipe-to-profile gesture
 * on PointerEventPass.Initial. Because it has no right-edge exclusion zone, it fights with
 * right-edge back gestures (especially spy gesture monitors like One Hand Operation+) and
 * shifts the video left before snapping back.
 */
internal object VideoProfileSwipeModifierFingerprint : Fingerprint(
    definingClass = "Lcom/x/video/tab/",
    returnType = "Landroidx/compose/ui/Modifier;",
    parameters = listOf(
        "Landroidx/compose/ui/Modifier;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Z",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/Composer;",
    ),
    filters = listOf(
        fieldAccess(name = "Rtl"),
    ),
)

@Suppress("unused")
val disableVideoProfileSwipePatch = patch(
    name = "Disable swipe to profile in video viewer",
    description = "Disables the horizontal swipe-to-profile gesture in the video viewer " +
        "so right-edge back gestures do not wiggle the video.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    execute {
        // Force the enabled parameter (p3) to false so the modifier returns unchanged.
        VideoProfileSwipeModifierFingerprint.method.addInstruction(0, "const/16 p3, 0x0")
    }
}
