/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.music.misc.assistant

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.Constants.PATCH_STATUS_CLASS_DESCRIPTOR
import app.morphe.patches.music.utils.patch.PatchList.SETTINGS_ASSISTANT
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.misc.assistant.addSettingsAssistantPreference
import app.morphe.patches.shared.misc.assistant.installSettingsAssistantHook
import app.morphe.patches.shared.misc.assistant.installSettingsAssistantResources
import app.morphe.patches.shared.misc.assistant.settingsAssistantExtension
import app.morphe.patches.shared.misc.assistant.supportsSettingsAssistant

@Suppress("unused")
val settingsAssistantPatch = bytecodePatch(
    name = SETTINGS_ASSISTANT.title,
    description = SETTINGS_ASSISTANT.summary,
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    dependsOn(settingsPatch, settingsAssistantExtension)

    execute {
        if (!supportsSettingsAssistant(COMPATIBILITY_YOUTUBE_MUSIC)) return@execute

        installSettingsAssistantHook(PATCH_STATUS_CLASS_DESCRIPTOR)
        ResourceUtils.getContext().installSettingsAssistantResources("music")

        val category = CategoryType.GENERAL.value
        ResourceUtils.addPreferenceCategory(category)
        ResourceUtils.editPreferenceCategory(category) { addSettingsAssistantPreference() }
        ResourceUtils.updatePatchStatus(SETTINGS_ASSISTANT)
    }
}
