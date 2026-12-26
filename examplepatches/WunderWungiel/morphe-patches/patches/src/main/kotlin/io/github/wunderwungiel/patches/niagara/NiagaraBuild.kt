package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi

internal object NiagaraBuild {
    const val packageName = "bitpit.launcher"
    const val version = "1.16.42"
    const val versionCode = 1649
    const val dexSha256 = "28e4dae1966329b8f856a3865256e8c185e97c9c1468bb97c529ccc5af4b1071"

    val compatibility = Compatibility(
        packageName = packageName,
        name = "Niagara Launcher",
        targets = listOf(AppTarget(
            version = version,
            // One universal APK. The patches never touch native libraries, so every ABI shares the same edits.
            versionCodes = mapOf(
                SupportedAbi.ARM64_V8A to versionCode,
                SupportedAbi.ARMEABI_V7A to versionCode,
                SupportedAbi.X86_64 to versionCode,
                SupportedAbi.X86 to versionCode,
            ),
            minSdk = 26,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) = validate(metadata.packageName, metadata.versionName, metadata.versionCode)

    fun validate(packageName: String, versionName: String, versionCode: String) {
        if (packageName != NiagaraBuild.packageName || versionName != version ||
            versionCode != NiagaraBuild.versionCode.toString()) {
            throw PatchException("Only the analyzed Niagara Launcher $version (${NiagaraBuild.versionCode}) build is accepted.")
        }
    }
}
