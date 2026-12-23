package app.template.patches.ninjavpn.features

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.ninjavpn.NinjaApplicationCreate
import app.template.patches.ninjavpn.NinjaCountryRowBind
import app.template.patches.ninjavpn.NinjaHomeListBuild
import app.template.patches.ninjavpn.NinjaManifestParser
import app.template.patches.ninjavpn.callsMethod
import app.template.patches.ninjavpn.injectBeforeCall
import app.template.patches.ninjavpn.injectBeforeFieldAccess
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.ninjavpn.settings.ninjaMorpheSettingsPatch
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.patchLog

private const val NINJA_NATIVE_UI = "Lapp/template/extension/ninjavpn/NinjaNativeUi;"
private const val NINJA_FAVOURITES = "Lapp/template/extension/ninjavpn/NinjaFavourites;"

/**
 * Native server favourites and hiding.
 *
 * ## Recon (1.4.8)
 * - `Lml0;->b(ILjava/lang/String;)V` parses the edge `manifest` response into
 *   `ArrayList<Country>` and publishes it to `Lol0;->a`.
 * - `Lapp/ninjavpn/android/app/h;->e()V` rebuilds the rendered `h.c` list
 *   (`Panel$Type.CARD`, `Country`, `Panel$Type.GAPS`, `Panel$Type.FOOT`) and calls
 *   `h.u.c()` to notify the adapter.
 * - `Ldt0;->b(I)V` binds a country row; `D` is the `Country`, `H` the `h`, and the
 *   inherited `zy0.a` is the row root. `Country.f` is the ISO code, `Country.G`
 *   the premium/Pro flag.
 *
 * ## Hooks
 * - `NinjaVPN.onCreate` → `NinjaNativeUi.init(Context)` (settings + status).
 * - `ml0.b` → `NinjaFavourites.pin(List)` (manifest order).
 * - `dt0.b` just before `Ldt0;->t:Lcs0;` overwrites `p0` → `NinjaNativeUi.onCountryRowBound(Object)` (row controls).
 * - `h.e` before `u.c()` → `NinjaNativeUi.applyList(Object)` (hide + reorder).
 */
@Suppress("unused")
val ninjaFavouriteCountryPatch = patch(
    name = "Server favourites & hidden",
    description = "Adds star/hide controls to every native server row, pins favourite " +
        "servers in saved order and removes hidden servers. Managed from Morphe settings " +
        "(feature switch, favourites, hidden servers, restore). Only reorders/filters the " +
        "rendered list; premium flags are untouched.",
    default = true,
) {
    category("Features")
    compatibleWith(NINJAVPN_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(ninjaMorpheSettingsPatch)

    execute {
        NinjaApplicationCreate
            .requireUniqueMethod("NinjaVPN.onCreate")
            .addInstructions(
                0,
                "invoke-static {p0}, $NINJA_NATIVE_UI->init(Landroid/content/Context;)V",
            )

        NinjaManifestParser
            .requireUniqueMethod("ml0.b manifest parser")
            .injectBeforeCall(
                "ml0.b country list addAll",
                callsMethod("Ljava/util/ArrayList;", "addAll", "Z"),
                "invoke-static {v6}, $NINJA_FAVOURITES->pin(Ljava/util/List;)V",
            )

        NinjaCountryRowBind
            .requireUniqueMethod("dt0.b country row bind")
            .injectBeforeFieldAccess(
                "dt0.b row controls before p0 is reused for Ldt0;->t",
                "Ldt0;",
                "t",
                "invoke-static {p0}, $NINJA_NATIVE_UI->onCountryRowBound(Ljava/lang/Object;)V",
            )

        NinjaHomeListBuild
            .requireUniqueMethod("h.e home list builder")
            .injectBeforeCall(
                "h.e adapter notify",
                callsMethod("Ldy0;", "c", "V"),
                "invoke-static {p0}, $NINJA_NATIVE_UI->applyList(Ljava/lang/Object;)V",
            )

        patchLog("Ninja VPN native server favourites/hide controls installed")
    }
}
