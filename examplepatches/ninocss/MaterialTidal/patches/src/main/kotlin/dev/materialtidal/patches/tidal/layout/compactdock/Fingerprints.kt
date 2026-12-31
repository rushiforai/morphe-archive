package dev.materialtidal.patches.tidal.layout.compactdock

import app.morphe.patcher.Fingerprint

internal object ScrollingLogicPerformScrollFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/foundation/gestures/ScrollingLogic;",
    name = "performScroll-3eAAhYA",
    parameters = listOf("Landroidx/compose/foundation/gestures/ScrollScope;", "J", "I"),
    returnType = "J",
)

internal object RecyclerViewDispatchOnScrolledFingerprint : Fingerprint(
    definingClass = "Landroidx/recyclerview/widget/RecyclerView;",
    name = "dispatchOnScrolled",
    parameters = listOf("I", "I"),
    returnType = "V",
)

internal object NestedScrollViewOnScrollChangedFingerprint : Fingerprint(
    definingClass = "Landroidx/core/widget/NestedScrollView;",
    name = "onScrollChanged",
    parameters = listOf("I", "I", "I", "I"),
    returnType = "V",
)
