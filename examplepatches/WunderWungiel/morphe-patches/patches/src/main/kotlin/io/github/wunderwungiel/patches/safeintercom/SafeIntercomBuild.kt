package io.github.wunderwungiel.patches.safeintercom

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi

internal object SafeIntercomBuild {
    const val packageName = "pl.safe.intercom"
    const val version = "2.0.0.6528"
    const val versionCode = 6528
    const val dexSha256 = "2ff2bda76f1dc9ac839d6eb465eb77c3133df1d3bf935cc0e49a61316cb18200"

    val compatibility = Compatibility(
        packageName = packageName,
        name = "SAFE Intercom",
        targets = listOf(AppTarget(
            version = version,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to versionCode),
            minSdk = 29,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) = validate(metadata.packageName, metadata.versionName, metadata.versionCode)

    fun validate(packageName: String, versionName: String, versionCode: String) {
        if (packageName != SafeIntercomBuild.packageName || versionName != version ||
            versionCode != SafeIntercomBuild.versionCode.toString()) {
            throw PatchException("Only the analyzed SAFE Intercom $version (${SafeIntercomBuild.versionCode}) build is accepted.")
        }
    }
}
