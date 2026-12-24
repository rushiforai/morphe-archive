package app.bare.patches.toolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * `LayoutManagerChrome.ToolbarSwipeHandler.isSwipeEnabled(MotionEvent, int direction)`.
 *
 * Bare's own patch makes the sideways case read the `Bare.Toolbar.AddressBarSwipeTabs` pref,
 * which makes the method unique. The vertical case then calls
 * `canSwipeToShowTabSwitcher(int direction, boolean toolbarShownOnTop)`, which the filter
 * matches.
 */
internal object ToolbarSwipeEnabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;", "I"),
    // The pref is read at the end of the bytecode, after the vertical case, so it is matched
    // without an order.
    strings = listOf("Bare.Toolbar.AddressBarSwipeTabs"),
    filters = listOf(
        methodCall(
            definingClass = "this",
            parameters = listOf("I", "Z"),
            returnType = "Z",
        ),
    ),
)
