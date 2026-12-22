package arpit.morphe.patches.targapp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TARGAPP = Compatibility(
        name = "Targapp",
        packageName = "org.jbarrel.targapp",
        // APKPure distributes Targapp as an APKS split container
        // (base + config.arm64_v8a + en/it + xxhdpi); the base APK alone is not installable.
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0D1B2A,
        // versionName of the APKS bundle (versionCodes 80-82, 113, 114). 4.10.3 switched R8
        // to whole-dex class renaming and inlined the hybridcommon mappers; the patch falls
        // back to a string-anchored fingerprint for that build and locates the entitlements
        // map register dynamically (v2 on 4.10.3, v7 on 4.11.0).
        targets = listOf(
            AppTarget(version = "4.10.0"),
            AppTarget(version = "4.10.1"),
            AppTarget(version = "4.10.2"),
            AppTarget(version = "4.10.3"),
            AppTarget(version = "4.11.0")
        )
    )
}
