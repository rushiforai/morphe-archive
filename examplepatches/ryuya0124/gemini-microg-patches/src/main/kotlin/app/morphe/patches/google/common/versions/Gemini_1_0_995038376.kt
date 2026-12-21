package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.AppVersionProfile
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.TargetSpec

val gemini10995038376 = AppVersionProfile(
    appName = "Gemini launcher",
    packageName = "com.google.android.apps.bard",
    versionName = "1.0.995038376",
    versionCode = "345",
    minSdk = 29,
    inputSha256 = mapOf("gemini-base.apk" to "af62293b20afe73748ff23eb7de7836f3322b62881291ac88434629cdf58afbe"),
    validation = listOf("2026-11-03: four exact-package references; user confirmed Secure Folder chat send/response after component restoration fix",
        "2026-11-12: API36 emulator shell UID2000: original Google coexistence, Lens permission-gate before/after and clone launcher routing verified; no account/chat test"
    ),
    hooks = mapOf(
        HookId.GEMINI_TARGET_REDIRECT to TargetSpec(
            className = "Lcom/google/android/apps/bard/shellapp/BardEntryPointActivity;",
            methodName = "onCreate", methodDescriptor = "(Landroid/os/Bundle;)V",
            anchorStrings = listOf("com.google.android.googlequicksearchbox"),
            expectedMatches = 4,
            description = "Replace four exact-package string references with the cloned Google package."
        ),
        HookId.GEMINI_ERROR_LOGO_FALLBACK to TargetSpec(
            expectedMatches = 1,
            values = mapOf("style" to "BardErrorLogo", "attribute" to "android:src", "fallback" to "@android:drawable/ic_dialog_info"),
            description = "Use a framework drawable on the native error screen, whose original logo is supplied only by density splits. Keep the original error checks and actions."
        ),
        HookId.SPLIT_RESTRICTION_REMOVAL to TargetSpec(description = "Remove requiredSplitTypes, splitTypes and vending.splits metadata."),
        HookId.APP_LABEL_UPDATE to TargetSpec(description = "Gemini (Morphe)")
    )
)
