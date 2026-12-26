package app.template.patches.qfxcinemas.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableAppsFlyerAdIdCollectionPatch = patch(
    name = "Disable QFX AppsFlyer ad ID collection",
    description = "Skips AppsFlyer advertising ID enrichment so attribution does not read the device advertising identifier.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        AppsFlyerAdRevenueDataFingerprint.method.returnEarly(false)
    }
}
