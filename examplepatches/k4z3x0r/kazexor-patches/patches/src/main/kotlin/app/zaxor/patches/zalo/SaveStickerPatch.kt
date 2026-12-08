package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val saveStickerPatch = patch(
    name = "Save sticker/GIF",
    description = "Adds a Save Sticker / GIF action to the message long-press menu to export chat stickers and GIFs directly to Pictures/ZaloStickers.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 26), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.SAVE_STICKER_GIF, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.SAVE_STICKER_GIF)
        enableMessageMenuContributor("isSaveStickerPatchApplied")
        attachZaxorSettings("attachSaveSticker")
    }
}
