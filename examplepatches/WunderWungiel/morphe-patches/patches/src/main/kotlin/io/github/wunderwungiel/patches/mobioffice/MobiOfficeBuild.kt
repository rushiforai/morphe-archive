package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import java.io.File

internal object MobiOfficeBuild {
    const val packageName = "com.mobisystems.office"
    const val version = "17.0.61953"
    const val versionCode = 61953
    const val minSdk = 29

    val dexSha256 = mapOf(
        "classes.dex" to "ae56847856975271adf2126575da021044e26fa9ba2dde4145c68360da60f7cd",
        "classes2.dex" to "cd45f5224b5df75eb2f0eb83dd77ea583a5aa6535cd8e89cbad5e401c001a155",
        "classes3.dex" to "a11311d1b4f7e79b0f587c477baceda12ff2c1ec7006720b41c4d0ead47311ec",
        "classes4.dex" to "45b3f53f4a2aef5cd038e3a341a6a9653876ed6e1d3abd71142a11971ed5ab32",
        "classes5.dex" to "05d7364c89b39da11b9aef5c1d28249bedbcfdaaf48d279f8d75053f212be1a5",
        "classes6.dex" to "47ecf5bbbc987e385caeb73ee671418663ec5811e0591f7478fede237286f6ae",
        "classes7.dex" to "44b01a63d3944bed22c56e8e022e3763d104eea2fd2d9a2bccadabc91019e90d",
        "classes8.dex" to "292eb0d51093d60d3f86ef94525b108fc79b9d13ee2eb0a7aa73cd49a3311c87",
    )

    val compatibility = Compatibility(
        packageName = packageName,
        name = "MobiOffice",
        targets = listOf(AppTarget(
            version = version,
            // The DEX files are identical in the ARM64 and universal downloads, and the patch edits only DEX code.
            versionCodes = mapOf(
                SupportedAbi.ARM64_V8A to versionCode,
                SupportedAbi.ARMEABI_V7A to versionCode,
                SupportedAbi.X86_64 to versionCode,
                SupportedAbi.X86 to versionCode,
            ),
            // The universal bundle needs API 32; the ARM64 one needs API 29.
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

    fun validateDex(path: String, dex: File) {
        val expected = dexSha256[path] ?: throw PatchException("MobiOffice has no analyzed hash for $path.")
        if (!dex.isFile || NativePatcher.sha256(dex.readBytes()) != expected) {
            throw PatchException("MobiOffice requires the original analyzed $path.")
        }
    }
}
