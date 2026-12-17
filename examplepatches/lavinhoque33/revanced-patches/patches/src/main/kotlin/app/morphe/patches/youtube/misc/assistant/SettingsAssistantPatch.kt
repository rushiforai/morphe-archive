/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.misc.assistant

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.misc.assistant.addSettingsAssistantPreference
import app.morphe.patches.shared.misc.assistant.installSettingsAssistantHook
import app.morphe.patches.shared.misc.assistant.installSettingsAssistantResources
import app.morphe.patches.shared.misc.assistant.settingsAssistantExtension
import app.morphe.patches.shared.misc.assistant.supportsSettingsAssistant
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PATCH_STATUS_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.patch.PatchList.SETTINGS_ASSISTANT
import app.morphe.patches.youtube.utils.settings.ResourceUtils
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.findElementByAttributeValueOrThrow

@Suppress("unused")
val settingsAssistantPatch = bytecodePatch(
    name = SETTINGS_ASSISTANT.title,
    description = SETTINGS_ASSISTANT.summary,
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)
    dependsOn(settingsPatch, settingsAssistantExtension)

    execute {
        if (!supportsSettingsAssistant(COMPATIBILITY_YOUTUBE)) return@execute

        installSettingsAssistantHook(PATCH_STATUS_CLASS_DESCRIPTOR)
        val resources = ResourceUtils.getContext()
        resources.installSettingsAssistantResources("youtube")

        ResourceUtils.addPreference(arrayOf("PREFERENCE_SCREEN: GENERAL"))
        resources.document(ResourceUtils.RVX_PREFERENCE_PATH).use { document ->
            document.childNodes.findElementByAttributeValueOrThrow(
                "android:key", "revanced_preference_screen_general",
            ).addSettingsAssistantPreference()
        }
        ResourceUtils.addPreference(SETTINGS_ASSISTANT)
    }
}
