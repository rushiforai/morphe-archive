package arpit.morphe.patches.notifyforxiaomi.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NOTIFYFORXIAOMI = Compatibility(
        name = "Notify for Xiaomi",
        packageName = "com.mc.xiaomi1",
        // Google Play ships the app as a bundletool .apks: the base APK declares
        // `requiredSplitTypes="base__abi,base__density"` and carries no native
        // libraries, while the arm64-v8a and xxhdpi splits are mandatory. The whole
        // .apks container (not the extracted base alone) is the patch input.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Dominant teal of the launcher icon (#26A599, sampled from res/mipmap).
        appIconColor = 0x26A599,
        signatures = setOf(
            // Developer certificate SHA-256 (apksigner verify --print-certs).
            "f4403a4ac1a6f2c9e6af4ddcc416bda3e768bc66b6564f0888d52326aaffd5c4",
            // Google Play app-signing certificate SHA-256 (rotation lineage).
            "a050d8fd35b16ec1d893c3b90153a4dd87e574fd02d365f7528f1ff1d956c278",
        ),
        targets = listOf(
            AppTarget(
                version = "25.0.4",
                versionCode = 2504,
                minSdk = 32,
            ),
        ),
    )
}
