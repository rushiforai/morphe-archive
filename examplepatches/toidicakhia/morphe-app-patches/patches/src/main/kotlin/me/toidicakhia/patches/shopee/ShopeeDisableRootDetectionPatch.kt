package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY

@Suppress("unused")
val shopeeDisableRootDetectionPatch = bytecodePatch(
    name = "Disable root detection",
    description = "Disables the RootBeer-style root check and the legacy system-path check used for root flags and JS bridges.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY)

    execute {
        ShopeeRootCheckFingerprint.matchSingle().method.returnEarly(false)
        ShopeeLegacyRootCheckFingerprint.matchSingle().method.returnEarly(false)
    }
}
