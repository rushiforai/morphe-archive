package app.ezorith.patches.bing.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal const val EXTENSION_CLASS = "Lapp/ezorith/extension/bing/MorpheSettings;"

/** Builds the rows of Bing's main settings page (obfuscated as `ias.b()`). */
internal object SettingsPageItemsFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(),
    filters = listOf(
        string("Sections.Advanced.text"),
        string("SettingItem.About.text"),
        string("navigate_internal_About"),
    ),
)

/** Click listener of settings rows that are buttons, such as "Clear data" (obfuscated as `l8s`). */
internal object SettingsButtonClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        string("ClearData"),
    ),
)

/** Click listener of settings rows that are switches (obfuscated as `k8s`). */
internal object SettingsSwitchClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        string("sync_settings_sync_switch"),
        string("PAGE_ACTION_SYNC_SETTINGS"),
    ),
)

/** Extension method where applied patches register their keys. */
internal object RegisterPatchesFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "registerPatches",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
)
