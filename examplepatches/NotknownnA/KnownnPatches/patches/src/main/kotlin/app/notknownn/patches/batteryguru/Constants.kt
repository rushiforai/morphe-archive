package app.notknownn.patches.batteryguru

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // Add a new verified build here; every entry must be validated against a pristine decompile.
    // 2.5.1.5 ships two builds under the same versionName: Play (750) and the community build (752),
    // each with its own R8 mapping. Every fingerprint is structural so both resolve on one target.
    // Both are the same package with different versionCodes (Play 750 / community 752): switching
    // channels requires uninstalling first when moving from the higher-coded build to the lower.
    private val SUPPORTED_VERSIONS = listOf("2.5.1.5")

    val COMPATIBILITY_BATTERY_GURU = Compatibility(
        name = "Battery Guru",
        packageName = "com.paget96.batteryguru",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x00C853,
        targets = SUPPORTED_VERSIONS.map { version ->
            AppTarget(
                version = version,
                minSdk = 32
            )
        }
    )
}
