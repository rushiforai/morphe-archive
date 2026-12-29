package community.prism.vaporgram

import app.morphe.patcher.patch.*

internal const val PACKAGE = "maa.vaporwave_editor_glitch_vhs_trippy"
internal const val ADS = "Lcom/google/android/gms/ads/"
private const val VERSION = "9.0.7-major"
private const val CODE = 200

internal val vaporgram = Compatibility(
    name = "Vaporgram Photo & Video Editor",
    packageName = PACKAGE,
    appIconColor = 0x8544AB,
    apkFileType = ApkFileType.APKS,
    targets = listOf(AppTarget(
        version = VERSION,
        minSdk = 32,
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to CODE)
    ))
)

internal fun requireSupportedVersion() {
    check(packageMetadata.packageName == PACKAGE &&
        packageMetadata.versionName == VERSION && packageMetadata.versionCode == CODE.toString()) {
        "Expected Vaporgram $VERSION ($CODE)"
    }
}
