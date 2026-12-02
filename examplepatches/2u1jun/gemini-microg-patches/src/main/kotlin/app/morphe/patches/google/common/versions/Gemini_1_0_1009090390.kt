package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.AppVersionProfile
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.TargetSpec

/** Verified against extracted Gemini 1.0.1009090390 (353) APK on device. */
val gemini101009090390 = AppVersionProfile(
    appName = "Gemini launcher",
    packageName = "com.google.android.apps.bard",
    versionName = "1.0.1009090390",
    versionCode = "353",
    inputSha256 = mapOf(
        "gemini-base.apk" to "62f3e9bed2b3d96ac1f32955c76161e49cbd317adf5f75534fe4095b3502ab85"
    ),
    validation = listOf(
        "2026-11-22: extracted installed original APK (1.0.1009090390 / 353); verified 5 exact Google package references and BardErrorLogo style",
        "2026-11-30: live-verified v0.4.0 on Android User 0 launching com.google.android.googlequicksearchbox.morphe cleanly"
    ),
    hooks = mapOf(
        HookId.GEMINI_TARGET_REDIRECT to TargetSpec(
            anchorStrings = listOf("com.google.android.googlequicksearchbox"),
            expectedMatches = 5,
            description = "Replace five exact-package string references (including GeminiInstallReferrerService allowlist) with the cloned Google package."
        ),
        HookId.GEMINI_ERROR_LOGO_FALLBACK to TargetSpec(
            expectedMatches = 1,
            values = mapOf("style" to "BardErrorLogo", "attribute" to "android:src", "fallback" to "@android:drawable/ic_dialog_info"),
            description = "Use a framework drawable on the native error screen if installed without density splits."
        ),
        HookId.SPLIT_RESTRICTION_REMOVAL to TargetSpec(description = "Remove requiredSplitTypes, splitTypes and vending.splits metadata."),
        HookId.APP_LABEL_UPDATE to TargetSpec(description = "Gemini (Morphe)")
    )
)
