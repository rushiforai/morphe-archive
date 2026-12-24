package patches.wplace

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_WPLACE = Compatibility(
    name = "Wplace",
    packageName = "live.wplace.twa",
    // Recommendation only; the APKPure XAPK (base + en/fr/mdpi splits), the Play Store split bundle
    // and a plain APK are all accepted.
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x1C61E7, // Wplace icon blue
    // emptySet() = accept any signing key, so Manager lists an installed Wplace as patchable.
    signatures = emptySet(),
    targets = listOf(
        // 1.0.33 (versionCode 33, minSdk 28, targetSdk 36): verified against the Play-signed APKPure
        // XAPK (base live.wplace.twa.apk + config.en / config.fr / config.mdpi; sha256
        // cc408f56d7fba7d4c8b695c6c15ac1d11e0c77a73f2f769753f18c400349fa52, signing cert
        // c7862728f7f654e6d06b67ad288207cd68e8f667dad59b0676b1c605c61ab532).
        AppTarget(
            version = "1.0.33",
            versionCode = 33,
            minSdk = 28,
        ),
    ),
)
