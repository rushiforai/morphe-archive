package semicoloncolonel.mobilestream.patches.zedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // The Pairip recovery in zedge-restore.mpe was dumped from this exact build.
    // Every Zedge update renames the VM's string-holder classes and fields, so
    // the recovery only works on this version code.
    const val RESTORE_VERSION_NAME = "9.46.1"
    const val RESTORE_VERSION_CODE = "94600100"

    val COMPATIBILITY = Compatibility(
        name = "Zedge Wallpapers & Ringtones",
        packageName = "net.zedge.android",
        description = "The Zedge wallpapers and ringtones app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1BC0A4,
        targets = listOf(
            AppTarget(RESTORE_VERSION_NAME, versionCode = RESTORE_VERSION_CODE.toInt(), minSdk = 29),
        ),
    )
}
