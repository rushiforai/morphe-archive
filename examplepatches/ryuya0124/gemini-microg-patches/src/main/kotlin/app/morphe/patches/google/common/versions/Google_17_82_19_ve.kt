package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.HookId

val google178219Ve = google178215Ve.copy(
    versionName = "17.82.19.ve.arm64",
    versionCode = "301847980",
    inputSha256 = mapOf("google-base.apk" to "7f8dfe817bcc1d81469bcdbce858b704cdae5d90301c8a7fd226b56f2cebf005"),
    hooks = google178215Ve.hooks + mapOf(
        HookId.GEMINI_VOICE_LANGUAGES to voiceLanguagesTarget("Laoiz;"),
        HookId.GEMINI_DRIVE_SELECTION to driveTarget("Lekdl;"),
        HookId.GEMINI_ASSISTANT_ACTIVATION to assistantOverlayTarget("Lajbt;", "Lajbu;"),
    ),
    validation = listOf(
        "2026-12-12: Google-signed arm64-v8a standalone APK (API 30); DexKit and DEX comparison to 17.82.15.ve.arm64",
        "Default patches applied; Android 12 and 17 emulator upgrades reach Gemini sign-in with Gemini 1.0.1029085851",
        "Android 12 and 17 grouped settings probe reproduced missing switches before the fix and verified both afterward"
    )
)
