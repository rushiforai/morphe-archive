package app.fyfix.patches.vneditor.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.misc.SetupAdsBeanListFingerprint
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Hides the in-app ad banners (Projects list, Create screen, Export screen)
 * at their shared layout entry point.
 *
 * Activity-type promos bypass the isPro filtering, so the banner is hidden at
 * BaseAdsLayout.setupAdsBeanList instead — one hook covers every ad slot that
 * uses the shared layout.
 *
 * Ported from riky-dev/morphe-patches (GPL-3.0), reworked for this bundle.
 */
@Suppress("unused")
val hideProjectsAdsPatch = bytecodePatch(
    name = "Hide projects ads",
    description = "Hides AdsLayout banners (Projects list and other in-app ad slots).",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        SetupAdsBeanListFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                return-void
            """
        )
    }
}
