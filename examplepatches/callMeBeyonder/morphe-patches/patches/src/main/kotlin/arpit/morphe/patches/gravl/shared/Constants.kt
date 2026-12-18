package arpit.morphe.patches.gravl.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GRAVL = Compatibility(
        name = "Gravl",
        packageName = "com.liteup.getgains",
        // Play ships the app as a split APK set (base APK plus ABI, density and
        // locale splits). The base APK declares `requiredSplitTypes="base__abi,base__density"`,
        // so it is not installable on its own; the whole bundle is the patch input.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Brand color of the launcher icon artwork.
        appIconColor = 0x111827,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the base manifest.
                version = "1.55.6",
                versionCode = 155600,
            )
        )
    )
}
