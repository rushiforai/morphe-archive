package arpit.morphe.patches.hybridcalisthenics.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Hybrid Calisthenics — React Native + Expo app. The premium logic is JavaScript
     * compiled to Hermes bytecode in the base APK (`assets/index.android.bundle`); the
     * DEX only holds the React Native shell and native SDKs.
     *
     * Google Play ships the app as an APKS split container (base APK plus
     * `config.arm64_v8a`, `config.en` and `config.xxhdpi`). The base manifest declares
     * `requiredSplitTypes="base__abi,base__density"` and carries no native libraries or
     * xxhdpi resources, so the complete split container is required.
     */
    val COMPATIBILITY_HYBRIDCALISTHENICS = Compatibility(
        name = "Hybrid Calisthenics",
        packageName = "com.hybridcalisthenics.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Navy of the splash / activity background (`splashscreen_background`,
        // `activityBackground`).
        appIconColor = 0x192951,
        targets = listOf(
            AppTarget(
                // Version and versionCode of the Google Play split bundle.
                version = "3.49.0",
                versionCode = 250420322,
                minSdk = 32,
            )
        )
    )
}
