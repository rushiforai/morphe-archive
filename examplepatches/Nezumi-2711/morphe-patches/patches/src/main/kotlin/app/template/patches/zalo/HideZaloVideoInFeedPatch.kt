package app.template.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideZaloVideoInFeedPatch = patch(
    name = "Hide Zalo Video in feed",
    description = "Hides the Zalo Video tray shown between posts in the Newsfeed.",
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
        registerApplied(PatchId.HIDE_ZALO_VIDEO_IN_FEED)
        registerHooks(PatchId.HIDE_ZALO_VIDEO_IN_FEED, feedFilterMethod)
        attachNezumiSettings("attachFeedZaloVideo")
    }
}
