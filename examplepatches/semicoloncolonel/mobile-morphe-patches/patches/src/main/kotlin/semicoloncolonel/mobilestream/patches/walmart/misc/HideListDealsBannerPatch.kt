package semicoloncolonel.mobilestream.patches.walmart.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn

// ─────────────────────────────────────────────────────────────────────────────
// List deals banner.
//
// Adapted from Mlkem's Walmart Canada "Promotion Cleanup" (GPL-3.0):
// https://github.com/Mlkem/Morphe/blob/f12eeb8/patches/src/main/kotlin/app/canada/patches/CanadaPatches.kt
// Changed for Walmart US: the Canada pack hooks ListDealsBottomBanner's
// setters, but Walmart US never creates that view. Walmart US shows the banner
// in two places on a deals list: as the last row of a list with items, and
// inside the empty-list message. Both bind it through the view binding class
// ListsDealsBottomBannerBinding, so the hook sits at the start of its bind.
// The flag that gates the banner (smartlists.autodeals.enabled) also gates the
// deals list itself, so the flag is left alone. The deals on the list's own
// items are not touched.
// ─────────────────────────────────────────────────────────────────────────────

// ListsDealsBottomBannerBinding.bind(View): view binding classes keep their names.
internal object DealsBannerBindFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/lists/databinding/ListsDealsBottomBannerBinding;",
    name = "bind",
    parameters = listOf("Landroid/view/View;"),
)

// Part of hidePromptsAndPopupsPatch: runs only when its "dealsBanner" option is on.
internal val hideListDealsBannerPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        if (!isOptionOn(hidePromptsAndPopupsPatch, "dealsBanner")) return@execute
        DealsBannerBindFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, " +
                "Lsemicoloncolonel/mobilestream/extension/walmart/ListDealsBanner;->hide(Landroid/view/View;)V",
        )
    }
}
