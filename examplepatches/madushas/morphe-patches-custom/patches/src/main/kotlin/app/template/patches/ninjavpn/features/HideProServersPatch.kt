package app.template.patches.ninjavpn.features

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.ninjavpn.NinjaApplicationCreate
import app.template.patches.ninjavpn.NinjaHomeListBuild
import app.template.patches.ninjavpn.callsMethod
import app.template.patches.ninjavpn.injectBeforeCall
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.patchLog

private const val NINJA_NATIVE_UI = "Lapp/template/extension/ninjavpn/NinjaNativeUi;"

/**
 * Hides servers whose edge manifest entry carries `premium=true` (`Country.G`).
 *
 * `h.e()` renders the `Country` objects from `h.f`; this patch injects
 * `NinjaNativeUi.applyProFilter(h)` next to the adapter notify. The switch
 * `ninjavpn_hide_pro_servers` is default-on; when it is off (or Morphe is paused)
 * the list is left untouched. It is a display filter only: it does not grant
 * access to Pro datacenters and does not touch the premium entitlement.
 *
 * Depends on "Server favourites & hidden" for the shared extension startup and
 * list hook ordering.
 */
@Suppress("unused")
val ninjaHideProServersPatch = patch(
    name = "Hide Pro servers",
    description = "Removes servers the edge marks paid/Pro from the native home list. "
        + "Controlled by the default-on \"Hide Pro servers\" Morphe switch (turn it off to "
        + "show them again). Display filter only: Pro servers stay server-gated.",
    default = true,
) {
    category("Features")
    compatibleWith(NINJAVPN_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(ninjaFavouriteCountryPatch)

    execute {
        NinjaApplicationCreate
            .requireUniqueMethod("NinjaVPN.onCreate")
            .addInstructions(
                0,
                "invoke-static {}, $NINJA_NATIVE_UI->initPro()V",
            )

        NinjaHomeListBuild
            .requireUniqueMethod("h.e home list builder")
            .injectBeforeCall(
                "h.e Pro filter",
                callsMethod("Ldy0;", "c", "V"),
                "invoke-static {p0}, $NINJA_NATIVE_UI->applyProFilter(Ljava/lang/Object;)V",
            )

        patchLog("Ninja VPN Pro-server display filter installed")
    }
}
