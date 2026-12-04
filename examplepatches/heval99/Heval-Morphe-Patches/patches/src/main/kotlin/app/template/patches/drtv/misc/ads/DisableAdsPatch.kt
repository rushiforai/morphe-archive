package app.template.patches.drtv.misc.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_DRTV
import app.template.patches.shared.addInstructionsChecked

/**
 * DRTV's only ad surface is a Smart AdServer banner row (the "DRX11" page-entry template on the
 * front and sports pages). Its click handler only opens DR's own pages, so the row most likely
 * carries DR's own promos and sign-in nags served through the ad server (inferred from code, not
 * seen at runtime).
 *
 * 1. The row's holder behaves as if its banner layout could not be inflated, which is the case
 *    the app already handles: no ad request, the row hidden and the entry reported empty (on the
 *    sports path the banner view itself is still inflated, just never loaded).
 * 2. The Smart AdServer SDK is never configured, so its start-up remote-config fetch and
 *    measurement set-up no longer run. Only safe together with step 1, because an unconfigured SDK
 *    refuses to load an ad, and the banner row was the only code that loads one.
 *
 * See COMPATIBILITY_DRTV for the verified version.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes the promo banners on the front and sports pages.",
) {
    compatibleWith(COMPATIBILITY_DRTV)

    execute {
        // 1. registerViewItems(): the app's own catch path (binding = null, itemView GONE) taken
        // before the layout is inflated. Registers: p0 is the last one, v0 and v1 are free scratch.
        val register = BannerRowRegisterViewItemsFingerprint.method
        val registers = register.implementation?.registerCount
            ?: throw PatchException("${register.definingClass}->${register.name} has no implementation")
        if (registers < 3) {
            throw PatchException("${register.definingClass}->${register.name}: expected at least 3 registers, found $registers")
        }
        register.addInstructionsChecked(
            0,
            """
                const/4 v0, 0x0
                iput-object v0, p0, $DRX11_VIEW_HOLDER->binding:$DRX11_BINDING
                iget-object v0, p0, $DRX11_VIEW_HOLDER->itemView:Landroid/view/View;
                const/16 v1, 0x8
                invoke-virtual { v0, v1 }, Landroid/view/View;->setVisibility(I)V
                return-void
            """,
        )

        // 2. SASConfiguration.configure(Context, int): the 3-argument overload delegates to it.
        SmartAdServerConfigureFingerprint.method.returnEarly()
    }
}
