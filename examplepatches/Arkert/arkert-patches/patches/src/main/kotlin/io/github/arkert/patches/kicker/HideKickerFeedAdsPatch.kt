package io.github.arkert.patches.kicker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

// Prevents binding the app's own banner adapter to a RecyclerView row.
// The item itself may still reserve some blank space.
private object LegacyFeedBannerFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/ads/delegate/KAdBanner;",
    name = "c",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Lcom/tickaroo/lib/ui/model/core/IUiScreenItem;",
        "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;",
        "Ljava/util/List;"
    )
)

// This lightweight Compose delegate forwards the banner item to its
// rendering method. Returning before that call avoids drawing the ad.
private object ComposeFeedBannerFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/ads/composable/KCUiBannerCompose;",
    name = "a",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Lcom/tickaroo/lib/ui/model/core/IUiScreenItem;",
        "I",
        "Landroidx/compose/ui/Modifier;",
        "Landroidx/compose/foundation/gestures/ScrollableState;",
        "Landroidx/compose/runtime/Composer;",
        "I"
    )
)

@Suppress("unused")
val hideKickerFeedAdsPatch = patch(
    name = "Hide Kicker In-Feed Ads",
    description = "Suppresses native advertisement rendering in article and feed lists.",
    default = true
) {
    compatibleWith(kickerCompatibility)

    execute {
        LegacyFeedBannerFingerprint.method.addInstruction(0, "return-void")
        ComposeFeedBannerFingerprint.method.addInstruction(0, "return-void")
    }
}
