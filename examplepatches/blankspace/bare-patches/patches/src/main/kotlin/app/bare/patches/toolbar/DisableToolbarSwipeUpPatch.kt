package app.bare.patches.toolbar

import app.bare.patches.shared.Constants.COMPATIBILITY_BARE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** `org.chromium.chrome.browser.layouts.ScrollDirection.UP`. */
private const val SCROLL_DIRECTION_UP = 3

@Suppress("unused")
val disableToolbarSwipeUpPatch = patch(
    name = "Disable toolbar swipe up",
    description = "Stops a swipe up on the bottom toolbar from opening the tab switcher, " +
        "so the system home gesture no longer opens it by accident.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BARE)

    execute {
        // canSwipeToShowTabSwitcher(direction, toolbarShownOnTop) is
        // `direction == (toolbarShownOnTop ? DOWN : UP) && mSupportsSwipeToShowTabSwitcher`.
        // Returning false for UP turns off only the bottom toolbar's swipe up. The top toolbar's
        // swipe down and the gestures that hide the toolbar are left as they are.
        ToolbarSwipeEnabledFingerprint.instructionMatches.last().getMethodCalled().addInstructions(
            0,
            """
                const/4 t0, $SCROLL_DIRECTION_UP
                if-ne p1, t0, :keep
                const/4 t0, 0x0
                return t0
                :keep
                nop
            """,
        )
    }
}
