package arpit.morphe.patches.trainheroic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * TrainHeroic — React Native (Expo SDK 57) app with a Hermes HBC v98 JS bundle
     * (`assets/index.android.bundle`). The premium logic lives in the bundle; the DEX
     * holds the RN/Expo shell, the react-native-iap Nitro bridge and the Revopush
     * CodePush OTA client.
     *
     * Google Play ships the app as a single-base member `.apks` (no split members, no
     * native libraries or resources outside the base APK), so a plain APK is complete
     * too; `APKS` is the recommendation surfaced by the manager for the `.apks` artifact.
     */
    val COMPATIBILITY_TRAINHEROIC = Compatibility(
        name = "TrainHeroic",
        packageName = "com.TrainHeroic.TrainHeroic",
        apkFileType = ApkFileType.APKS,
        // Bright yellow-green background of the launcher icon (mipmap/ic_launcher).
        appIconColor = 0xF1FD53,
        signatures = setOf(
            // Developer signing certificate SHA-256 (`apksigner verify --print-certs`).
            // The Play build is signed with this key (not Play App Signing, no v3/source stamp).
            "eb94e78e50a7b216271eea552c25254103a05bceaa776fef320f5f9824b38d92",
        ),
        targets = listOf(
            AppTarget(
                version = "9.9.0",
                versionCode = 2062077703,
                minSdk = 26,
            )
        )
    )
}
