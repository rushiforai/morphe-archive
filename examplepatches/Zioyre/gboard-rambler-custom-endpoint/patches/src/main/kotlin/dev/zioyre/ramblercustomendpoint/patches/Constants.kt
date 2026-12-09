package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
internal const val VERIFIED_GBOARD_VERSION = "18.8.3.1022711984-release-arm64-v8a"
internal const val PREVIOUS_GBOARD_VERSION = "18.5.4.993608717-release-arm64-v8a"

internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(
            version = VERIFIED_GBOARD_VERSION,
            isExperimental = false,
            description = "Verified target (stacks with Gboard Patches v5.0.0 + Rambler Enhancements v2.0.0).",
        ),
        AppTarget(
            version = PREVIOUS_GBOARD_VERSION,
            isExperimental = false,
            description = "Previous target (stacks with GboardWu v4.5.0 + Rambler Enhancements v1.3.8).",
        ),
    ),
)

internal const val EXTENSION_PATH = "extensions/rambler-custom-endpoint.rve"
internal const val EXTENSION_PACKAGE = "dev.zioyre.ramblercustomendpoint"
internal const val EXTENSION_DESCRIPTOR_PREFIX = "Ldev/zioyre/ramblercustomendpoint/"

internal const val RUNTIME_TYPE = "Ldev/zioyre/ramblercustomendpoint/CustomEndpointRuntime;"
internal const val CONFIG_TYPE = "Ldev/zioyre/ramblercustomendpoint/CustomEndpointConfig;"
internal const val PREF_LAUNCHER_TYPE =
    "Ldev/zioyre/ramblercustomendpoint/CustomEndpointPreferenceLauncher;"

internal const val OPEN_SETTINGS_ACTION = "dev.zioyre.ramblercustomendpoint.OPEN_SETTINGS"
internal const val SETTINGS_ACTIVITY_CLASS =
    "dev.zioyre.ramblercustomendpoint.CustomEndpointSettingsActivity"

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val JETSON_VOICE_SETTINGS_XML = "res/xml/setting_jetson_voice.xml"
internal val VOICE_SETTINGS_XMLS = listOf(
    "res/xml/setting_voice_unified.xml",
    "res/xml/setting_voice.xml",
)

internal const val PREF_KEY_CATEGORY = "pref_rce_category"
internal const val PREF_KEY_ENTRY = "pref_rce_entry"
internal const val PREF_KEY_VOICE_CATEGORY = "pref_rce_voice_category"
internal const val PREF_KEY_VOICE_ENTRY = "pref_rce_voice_entry"

internal const val STRING_CATEGORY_TITLE = "rce_category_title"
internal const val STRING_ENTRY_TITLE = "rce_entry_title"
internal const val STRING_ENTRY_SUMMARY = "rce_entry_summary"

/** Methods that GboardWu v4.5.0 (Gboard 18.5.4) fingerprints/wraps and that this pack must never modify. */
internal val GBOARDWU_PROTECTED_METHODS = setOf(
    "Loki;->g", // GboardWu flag family composer
    "Lfhv;->hU", // GboardWu Rambler official selector wrapper (AgenticDictationExtension)
    "Lkrm;->g", // GboardWu Rambler auto-stop: onStartSuccess
    "Lkrm;->e", // GboardWu Rambler auto-stop: speech level
    "Lktd;->d", // GboardWu Rambler auto-stop: timer length setter
)
