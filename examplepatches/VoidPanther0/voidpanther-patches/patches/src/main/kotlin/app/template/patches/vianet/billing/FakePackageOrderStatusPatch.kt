package app.template.patches.vianet.billing

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val fakePackageOrderStatusPatch = patch(
    name = "Fake Vianet package order status for UI",
    description = "Makes IPTV and package-renew response status getters return \"0\" so the client UI shows the success branch. UI-only: it does not provision packages, IPTV, or billing state on the server.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        PackageIptvStatusFingerprint.method.returnEarly("0")
        PackageRenewStatusFingerprint.method.returnEarly("0")
    }
}
