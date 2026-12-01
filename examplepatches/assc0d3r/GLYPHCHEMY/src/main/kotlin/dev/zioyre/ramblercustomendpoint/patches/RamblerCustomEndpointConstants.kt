package dev.zioyre.ramblercustomendpoint.patches

internal const val EXTENSION_DESCRIPTOR_PREFIX = "Ldev/zioyre/ramblercustomendpoint/"

internal const val RUNTIME_TYPE = "Ldev/zioyre/ramblercustomendpoint/CustomEndpointRuntime;"
internal const val CONFIG_TYPE = "Ldev/zioyre/ramblercustomendpoint/CustomEndpointConfig;"
internal const val PREF_LAUNCHER_TYPE =
    "Ldev/zioyre/ramblercustomendpoint/CustomEndpointPreferenceLauncher;"

internal const val OPEN_SETTINGS_ACTION = "dev.zioyre.ramblercustomendpoint.OPEN_SETTINGS"
internal const val SETTINGS_ACTIVITY_CLASS =
    "dev.zioyre.ramblercustomendpoint.CustomEndpointSettingsActivity"

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

// 18.5.4 kept the Rambler screen under its own name; 18.8.1 hosts it in the Rambler voice typing
// screen that the Rambler patches here already edit.
internal const val RAMBLER_VOICE_SETTINGS_XML = "res/xml/setting_rambler_voice_typing.xml"
internal const val JETSON_VOICE_SETTINGS_XML = "res/xml/setting_jetson_voice.xml"
internal val CANDIDATE_SETTINGS_XMLS = listOf(
    RAMBLER_VOICE_SETTINGS_XML,
    JETSON_VOICE_SETTINGS_XML,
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
