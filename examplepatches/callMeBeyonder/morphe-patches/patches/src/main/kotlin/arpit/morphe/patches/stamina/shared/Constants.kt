package arpit.morphe.patches.stamina.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_STAMINA = Compatibility(
        name = "Stamina Triathlon Training",
        packageName = "com.shuowang.stamina",
        // Play ships the app as an APKS bundle (base APK plus ABI and density
        // splits, pulled from the device). The base APK carries no native
        // libraries and declares `requiredSplitTypes="base__abi,base__density"`,
        // so it is not installable on its own; the whole bundle is the patch input.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // App icon blue.
        appIconColor = 0x0288D1,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by dumpsys package on the
                // Play-installed build.
                version = "1.24.2",
                versionCode = 41,
            )
        )
    )
}
