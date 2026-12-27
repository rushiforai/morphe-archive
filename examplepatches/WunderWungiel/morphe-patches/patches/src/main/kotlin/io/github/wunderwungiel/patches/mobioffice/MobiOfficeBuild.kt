package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException

internal object MobiOfficeBuild {
    const val packageName = "com.mobisystems.office"
    const val version = "17.0.61953"
    const val versionCode = 61953
    const val minSdk = 32

    val compatibility = Compatibility(
        packageName = packageName,
        name = "MobiOffice",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x28C6FF,
        signatures = setOf("803ba25a33c865c0bd69786b13ef2bf88915e0d09764b9948fb36adef6318b26"),
        targets = listOf(AppTarget(
            version = version,
            // The DEX files are identical in the ARM64 and universal downloads, and the patch edits only DEX code.
            versionCode = versionCode,
            // The APKMirror APKM that Manager looks for needs API 32; only the APKCube ARM64 download needs less, API 29.
            minSdk = minSdk,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) = validate(metadata.packageName, metadata.versionName, metadata.versionCode)

    fun validate(packageName: String, versionName: String, versionCode: String) {
        if (packageName != this.packageName || versionName != version || versionCode != this.versionCode.toString()) {
            throw PatchException("Only the analyzed MobiOffice $version ($versionCode) build is accepted.")
        }
    }
}
