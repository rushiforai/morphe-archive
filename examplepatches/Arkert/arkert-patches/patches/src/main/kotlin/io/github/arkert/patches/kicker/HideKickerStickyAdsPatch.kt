package io.github.arkert.patches.kicker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

// KIAddonActivityAds.v1() attaches a previously requested sticky ad
// to its ViewGroup. Suppress only that display action, not navigation.
private object StickyBannerAttachmentFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/base/addons/KIAddonActivityAds;",
    name = "v1",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

@Suppress("unused")
val hideKickerStickyAdsPatch = patch(
    name = "Hide Kicker Sticky Ads",
    description = "Stops sticky bottom advertisements from being added to the screen.",
    default = true
) {
    compatibleWith(kickerCompatibility)

    execute {
        StickyBannerAttachmentFingerprint.method.addInstruction(0, "return-void")
    }
}
