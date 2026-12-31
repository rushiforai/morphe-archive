/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.patches.youtube.video.effects

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.misc.videoeffects.VIDEO_EFFECTS_EXTENSION_CLASS
import app.morphe.patches.shared.misc.videoeffects.addVideoEffectsHooks
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.dismiss.dismissPlayerHookPatch
import app.morphe.patches.youtube.utils.dismiss.hookDismissObserver
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.VIDEO_EFFECTS
import app.morphe.patches.youtube.utils.playservice.is_20_51_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.video.information.onCreateHook
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.video.videoid.hookVideoId
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources
import app.morphe.util.setExtensionIsPatchIncluded

private val videoEffectsResourcePatch = resourcePatch {
    dependsOn(settingsPatch)

    execute {
        copyResources(
            "shared/videoeffects",
            ResourceGroup(
                "drawable",
                "morphe_ic_video_effect.xml",
                "morphe_ic_video_effect_delete.xml",
            ),
        )
    }
}

@Suppress("unused")
val videoEffectsPatch = bytecodePatch(
    VIDEO_EFFECTS.title,
    VIDEO_EFFECTS.summary,
) {
    dependsOn(
        videoEffectsResourcePatch,
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        videoInformationPatch,
        // Reloads the video when the effect changes.
        dismissPlayerHookPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        // The OpenGL video renderer that the effects use was added to the app in 20.51.
        if (!is_20_51_or_greater) {
            printWarn("Video effects: this patch needs YouTube 20.51 or newer. Skipping it.")
            return@execute
        }

        // The app is left unchanged if any part of its video renderer is not found.
        val missingPart = addVideoEffectsHooks { methodDescriptor -> hookVideoId(methodDescriptor) }
        if (missingPart != null) {
            printWarn("Video effects: the video renderer has no $missingPart. Skipping it.")
            return@execute
        }

        onCreateHook(VIDEO_EFFECTS_EXTENSION_CLASS, "onPlayerOpened")
        hookDismissObserver("$VIDEO_EFFECTS_EXTENSION_CLASS->onPlayerDismissed(I)V")
        setExtensionIsPatchIncluded(VIDEO_EFFECTS_EXTENSION_CLASS)

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: VIDEO",
                "PREFERENCE_SCREEN: PLAYER",
                "PREFERENCE_SCREENS: FLYOUT_MENU",
                "SETTINGS: VIDEO_EFFECTS",
                "SETTINGS: VIDEO_EFFECTS_FLYOUT_BUTTON",
            ),
            VIDEO_EFFECTS,
        )
    }
}
