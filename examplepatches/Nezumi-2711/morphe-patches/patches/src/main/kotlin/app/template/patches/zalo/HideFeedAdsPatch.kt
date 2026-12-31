package app.template.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideFeedAdsPatch = patch(
    name = "Hide feed ads",
    description = "Removes sponsored and advertising items from Zalo's user feed.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, feedFilterHookPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_FEED_ADS)
        registerHooks(PatchId.HIDE_FEED_ADS, feedFilterMethod)
        attachNezumiSettings("attachFeedAds")
    }
}
