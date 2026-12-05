/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2691
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.shared.misc.settings

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.misc.settings.preference.ListPreference
import app.morphe.patches.shared.misc.settingsmenu.PreferenceSetTitleFingerprint
import app.morphe.patches.shared.settingmenu.PreferenceGroupFindPreferenceFingerprint

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/SettingsNamePatch;"

/** Key of the setting that stores a preset value or a name entered by the user. */
internal const val SETTINGS_NAME_PREFERENCE_KEY = "morphe_settings_name"

/** Key used by the YouTube settings screen for the RVX entry. */
internal const val YOUTUBE_SETTINGS_ENTRY_KEY = "revanced_settings_key"

/** Key used by the grouped YouTube Cairo layout for the section title above the entry. */
internal const val YOUTUBE_SETTINGS_SECTION_KEY = "revanced_settings_section"

/** Key used by the YouTube Music settings screen for the RVX entry. */
internal const val MUSIC_SETTINGS_ENTRY_KEY = "revanced_settings"

internal fun customSettingsNamePreference() = ListPreference(
    key = SETTINGS_NAME_PREFERENCE_KEY,
    tag = "app.morphe.extension.shared.settings.preference.SettingsNamePreference"
)

/**
 * Renames the entry keyed by [preferenceKey], and does nothing if the user
 * set no name of their own. All three registers must be free at the insertion point.
 *
 * @param getPreferenceScreen Instructions that leave the root PreferenceScreen in [screenRegister].
 * @param sectionKey When present in the host screen, rename this section instead of the entry.
 */
context(patchContext: BytecodePatchContext)
internal fun customSettingsNameInstructions(
    preferenceKey: String,
    getPreferenceScreen: String,
    screenRegister: Int,
    preferenceRegister: Int,
    nameRegister: Int,
    sectionKey: String? = null,
): String {
    fun findPreference(key: String) = """
        const-string v$preferenceRegister, "$key"
        invoke-virtual { v$screenRegister, v$preferenceRegister }, ${PreferenceGroupFindPreferenceFingerprint.method}
        move-result-object v$preferenceRegister
    """

    val findSection = sectionKey?.let {
        """
        ${findPreference(it)}
        if-nez v$preferenceRegister, :morphe_settings_set_title
        """
    }.orEmpty()

    return """
    invoke-static { }, $EXTENSION_CLASS->getCustomSettingsName()Ljava/lang/String;
    move-result-object v$nameRegister
    if-eqz v$nameRegister, :morphe_settings_name_exit

    $getPreferenceScreen
    if-eqz v$screenRegister, :morphe_settings_name_exit

    $findSection
    ${findPreference(preferenceKey)}
    if-eqz v$preferenceRegister, :morphe_settings_name_exit

    :morphe_settings_set_title
    invoke-virtual { v$preferenceRegister, v$nameRegister }, ${PreferenceSetTitleFingerprint.method}

    :morphe_settings_name_exit
    nop
"""
}
