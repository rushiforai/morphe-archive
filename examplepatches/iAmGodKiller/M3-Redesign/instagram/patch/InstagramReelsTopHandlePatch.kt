package app.morphe.patches.instagram.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly

private object ReelsTopHandleIncludedFingerprint : Fingerprint(
    definingClass = INSTAGRAM_LAYOUT_EXTENSION_CLASS,
    name = "isReelsTopHandlePatchIncluded",
    returnType = "Z",
    parameters = listOf(),
)

private object ReelsHandleOnTopDefaultFingerprint : Fingerprint(
    definingClass = INSTAGRAM_LAYOUT_EXTENSION_CLASS,
    name = "defaultReelsHandleOnTop",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val moveReelsHandleToTopPatch = patch(
    name = "Move Reels handle to top",
    description = "Moves the Reels creator @handle together with its same-row Follow / Subscribe button from the bottom of each Reel to the top of the screen while keeping avatar taps, handle taps, and Follow actions working natively.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM_ANY)
    extendWith("extensions/iglayout.mpe")

    val reelsHandleOnTop by stringOption(
        key = "reelsHandleOnTop",
        default = "true",
        values = FEATURE_TOGGLE_VALUES,
        title = "Enabled by default",
        description = "Whether moving the Reels @handle and Follow button to the top starts enabled by default. Can also be toggled live inside HushGram Settings > Tab bar.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    finalize {
        val initialReelsHandleTop = reelsHandleOnTop != "false"

        ReelsTopHandleIncludedFingerprint.clearMatch()
        ReelsTopHandleIncludedFingerprint.method.returnEarly(true)

        ReelsHandleOnTopDefaultFingerprint.clearMatch()
        ReelsHandleOnTopDefaultFingerprint.method.returnEarly(initialReelsHandleTop)

        hookInstagramLifecycleIfNeeded("Move Reels handle to top")
        hookHushgramTabBarCategoryIfNeeded()
    }
}
