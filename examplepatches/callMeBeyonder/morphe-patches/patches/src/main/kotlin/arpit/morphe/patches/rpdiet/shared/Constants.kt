package arpit.morphe.patches.rpdiet.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * RP Diet (Diet Coach) — React Native app. The subscription logic is JavaScript
     * compiled to Hermes bytecode in the base APK (`assets/index.android.bundle`);
     * `classes.dex` only holds the React Native shell, native modules and the
     * Google Play Billing wrapper (`com.rp.rpdiet.RPPaymentsModule`). There is no
     * Expo/CodePush OTA bundle updater, so the patched bundle is final.
     *
     * Google Play ships the app as an APKS split container: `base.apk` plus
     * `config.arm64_v8a.apk` (native libraries), `config.mdpi.apk` (density
     * resources) and `food_asset_pack.apk` (420 MB `assets/food.sqlite` food
     * database). The base manifest declares
     * `requiredSplitTypes="base__abi,base__density"` and the base alone has no
     * native libraries, density resources or food database, so the complete split
     * container is required.
     */
    val COMPATIBILITY_RPDIET = Compatibility(
        name = "RP Diet",
        packageName = "com.rp.rpdiet",
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Brand red of the RP launcher icon (same as the sibling RP Hypertrophy app).
        appIconColor = 0xEC0915,
        targets = listOf(
            AppTarget(
                // Version and versionCode of the Google Play split bundle.
                version = "1.58.10",
                versionCode = 3443,
                minSdk = 28,
            )
        )
    )
}
