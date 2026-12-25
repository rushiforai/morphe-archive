package arpit.morphe.patches.yoboshu.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Health Tick — Flutter (Dart AOT) app. All premium logic lives in
     * `lib/arm64-v8a/libapp.so`; the DEX only holds the Flutter shell and SDKs
     * (`in.yoboshu.yoboshu.MainActivity` and `RedirectActivity`).
     *
     * Google Play ships the app as an APKS split set (base APK plus
     * `config.arm64_v8a` and `config.xxhdpi`). The base manifest declares
     * `requiredSplitTypes="base__abi,base__density"` and carries no native
     * libraries, so the whole split container is required. Only `arm64-v8a` is
     * shipped.
     */
    val COMPATIBILITY_YOBOSHU = Compatibility(
        name = "Health Tick",
        packageName = "in.yoboshu.yoboshu",
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Green of the check mark in the launcher icon (`#8AC746`).
        appIconColor = 0x8AC746,
        signatures = setOf(
            // Google Play signing certificate SHA-256.
            "c06a491a767a2b3b91fb4bdc1e8bdbd3c46194745d599281189717008d4a39e5",
        ),
        targets = listOf(
            AppTarget(
                // Version and versionCode of the Google Play split bundle.
                version = "5.7.4",
                versionCode = 574,
                // The base manifest declares `minSdkVersion 26`.
                minSdk = 26,
            ),
        ),
    )
}
