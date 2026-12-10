package app.template.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.zeldrisho.patches.zalo.ads.disableZaloAdsPatch
import app.zeldrisho.patches.zalo.ads.disableZaloSponsoredPatch
import app.zeldrisho.patches.zalo.notif.filterZaloPromoNotificationsPatch

@Suppress("unused")
val comprehensiveAdBlockPatch = bytecodePatch(
    name = "Chặn quảng cáo toàn diện",
    description = "Gộp 6 bản vá chặn quảng cáo: quảng cáo chung, nội dung tài trợ, Nhật ký, Tin nhắn, Zalo Video và thông báo khuyến mãi.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(
        nativeSignaturePatch,
        disableZaloAdsPatch,
        disableZaloSponsoredPatch,
        hideFeedAdsPatch,
        hideMessageAdsPatch,
        hideZaloVideoAdsPatch,
        filterZaloPromoNotificationsPatch,
    )
    extendWith("extensions/extension.mpe")

    execute {
        // Sub-patches run via dependsOn and keep their per-hook bug-log attribution and Zen Settings toggles.
    }
}
