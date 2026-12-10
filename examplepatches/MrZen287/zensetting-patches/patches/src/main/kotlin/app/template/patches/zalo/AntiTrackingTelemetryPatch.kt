package app.template.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.zeldrisho.patches.zalo.ads.removeZaloAdIdPatch
import app.zeldrisho.patches.zalo.telemetry.disableZaloTelemetryPatch

@Suppress("unused")
val antiTrackingTelemetryPatch = bytecodePatch(
    name = "Chống theo dõi & Telemetry",
    description = "Gộp 4 bản vá quyền riêng tư: chặn tracker chạy nền, chặn máy chủ tracking Zalo/CCT, tắt dữ liệu chẩn đoán và bỏ quyền mã quảng cáo.",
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
        blockBackgroundTrackersPatch,
        blockZaloTrackingEndpointsPatch,
        disableZaloTelemetryPatch,
        removeZaloAdIdPatch,
    )
    extendWith("extensions/extension.mpe")

    execute {
        // Sub-patches run via dependsOn and keep their Zen Settings toggles and attribution.
    }
}
