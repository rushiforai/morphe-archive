package io.github.wunderwungiel.patches.batteryguru

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch

/** Stops before any edit unless the app is the analyzed build, also when Desktop is told to ignore the version. */
internal val analyzedBuildCheck = patch {
    execute { BatteryGuruBuild.validate(packageMetadata) }
}

internal object BatteryGuruBuild {
    const val packageName = "com.paget96.batteryguru"
    const val version = "2.5.1.6"
    const val versionCode = 751

    val compatibility = Compatibility(
        packageName = packageName,
        name = "Battery Guru",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0F5A70,
        signatures = setOf("931ae12bb880a13d7d890c7c579f56be9762e0d7c820af18fa9d74ef29e8864b"),
        targets = listOf(AppTarget(
            version = version,
            // The DEX files are identical in the analyzed archives, and the patch edits only DEX code.
            versionCode = versionCode,
            minSdk = 32,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) = validate(metadata.packageName, metadata.versionName, metadata.versionCode)

    fun validate(packageName: String, versionName: String, versionCode: String) {
        if (packageName != BatteryGuruBuild.packageName || versionName != version ||
            versionCode != BatteryGuruBuild.versionCode.toString()) {
            throw PatchException("Only the analyzed Battery Guru $version (${BatteryGuruBuild.versionCode}) build is accepted.")
        }
    }
}
