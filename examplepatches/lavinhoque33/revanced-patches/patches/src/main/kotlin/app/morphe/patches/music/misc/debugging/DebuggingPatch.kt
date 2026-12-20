/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.music.misc.debugging

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.mainactivity.mainActivityResolvePatch
import app.morphe.patches.music.utils.patch.PatchList.ENABLE_DEBUG_LOGGING
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addCustomPreference
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.mainactivity.injectOnCreateMethodCall
import app.morphe.patches.shared.misc.debugging.FEATURE_FLAGS_EXTENSION_CLASS
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources

private const val FEATURE_FLAGS_MANAGER_KEY = "morphe_debug_feature_flags_manager"

private const val FEATURE_FLAGS_MANAGER_TAG =
    "app.morphe.extension.shared.settings.preference.FeatureFlagsManagerPreference"

/** Icons of the feature flags manager buttons. */
private val featureFlagsManagerResourcePatch = resourcePatch(
    description = "featureFlagsManagerResourcePatch"
) {
    execute {
        copyResources(
            "youtube/settings",
            ResourceGroup(
                "drawable",
                "morphe_settings_bisect.xml",
                "morphe_settings_copy_all.xml",
                "morphe_settings_deselect_all.xml",
                "morphe_settings_import_export.xml",
                "morphe_settings_select_all.xml"
            )
        )
    }
}

@Suppress("unused")
val debuggingPatch = bytecodePatch(
    ENABLE_DEBUG_LOGGING.title,
    ENABLE_DEBUG_LOGGING.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        featureFlagsManagerResourcePatch,
        mainActivityResolvePatch,
        settingsPatch,
    )

    execute {
        addSwitchPreference(
            CategoryType.MISC,
            "revanced_debug",
            "false"
        )
        addSwitchPreference(
            CategoryType.MISC,
            "revanced_debug_protobuffer",
            "false",
            "revanced_debug"
        )
        addSwitchPreference(
            CategoryType.MISC,
            "revanced_debug_spannable",
            "false",
            "revanced_debug"
        )

        // The manager needs the startup confirmation hook to recover from flags that stop the app from starting.
        val startupHookInstalled = runCatching {
            injectOnCreateMethodCall(FEATURE_FLAGS_EXTENSION_CLASS, "onMainActivityCreated")
        }.onFailure { exception ->
            printWarn("Feature flags: skipping manager without a startup confirmation hook: ${exception.message}")
        }.isSuccess

        if (startupHookInstalled && hookMusicFeatureFlags()) {
            addCustomPreference(
                category = CategoryType.MISC,
                key = FEATURE_FLAGS_MANAGER_KEY,
                tag = FEATURE_FLAGS_MANAGER_TAG,
                dependencyKey = "revanced_debug"
            )
        }

        addCustomPreference(
            category = CategoryType.MISC,
            key = "revanced_debug_export_logs_to_file",
            tag = "Preference",
            dependencyKey = "revanced_debug"
        )

        updatePatchStatus(ENABLE_DEBUG_LOGGING)

    }
}
