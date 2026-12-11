package app.notknownn.patches.batteryguru

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // Add a new verified build here; every entry must be validated against a pristine decompile.
    private val SUPPORTED_VERSIONS = listOf("2.5.1.3")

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
