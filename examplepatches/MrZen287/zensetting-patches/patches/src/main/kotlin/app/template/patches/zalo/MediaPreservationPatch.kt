package app.template.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.zeldrisho.patches.zalo.media.keepZaloMediaAccessiblePatch
import app.zeldrisho.patches.zalo.media.removeZaloMediaBackupAgeLimitPatch

@Suppress("unused")
val mediaPreservationPatch = bytecodePatch(
    name = "Lưu & bảo toàn media",
    description = "Gộp 3 bản vá media: lưu ảnh/video từ các màn hình hỗ trợ, giữ quyền mở media hết hạn trên máy và bỏ giới hạn tuổi media khi sao lưu.",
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
        saveMediaPatch,
        keepZaloMediaAccessiblePatch,
        removeZaloMediaBackupAgeLimitPatch,
    )
    extendWith("extensions/extension.mpe")

    execute {
        // Sub-patches run via dependsOn and keep SAVE_MEDIA attribution.
    }
}
