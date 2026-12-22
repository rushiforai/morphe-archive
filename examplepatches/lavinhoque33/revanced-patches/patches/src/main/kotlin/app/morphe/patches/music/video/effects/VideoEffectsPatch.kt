/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.video.effects

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.patch.PatchList.VIDEO_EFFECTS
import app.morphe.patches.music.utils.playermenu.MissingMenuPart
import app.morphe.patches.music.utils.playermenu.addMenuItem
import app.morphe.patches.music.utils.playermenu.findPlayerMenuHooks
import app.morphe.patches.music.utils.playservice.is_9_15_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addCustomPreference
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoIdHook
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.shared.misc.videoeffects.VIDEO_EFFECTS_EXTENSION_CLASS
import app.morphe.patches.shared.misc.videoeffects.addVideoEffectsHooks
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/VideoEffectMenuPatch;"

private const val VIDEO_EFFECT_LIST_PREFERENCE =
    "app.morphe.extension.shared.settings.preference.VideoEffectListPreference"

private const val VIDEO_EFFECT_EDITOR_PREFERENCE =
    "app.morphe.extension.shared.settings.preference.VideoEffectCustomEffectsPreference"

private val videoEffectsResourcePatch = resourcePatch {
    dependsOn(settingsPatch)

    execute {
        copyResources(
            "shared/videoeffects",
            ResourceGroup(
                "drawable",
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
        fixProtoLibraryPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        // The OpenGL video renderer and the Quality item of the player menu are in YouTube Music 9.15 and newer.
        if (!is_9_15_or_greater) {
            printWarn("Video effects: this patch needs YouTube Music 9.15 or newer. Skipping it.")
            return@execute
        }

        // The app is left unchanged if any part of its player menu or video renderer is not found.
        val menuHooks = try {
            findPlayerMenuHooks()
        } catch (missing: MissingMenuPart) {
            printWarn("Video effects: the player menu has no ${missing.message}. Skipping it.")
            return@execute
        }

        val missingPart = addVideoEffectsHooks { methodDescriptor -> videoIdHook(methodDescriptor) }
        if (missingPart != null) {
            printWarn("Video effects: the video renderer has no $missingPart. Skipping it.")
            return@execute
        }

        // The item goes after the Quality item, which the app adds only while a video plays.
        menuHooks.addMenuItem(EXTENSION_CLASS, "VideoEffect")

        setExtensionIsPatchIncluded(VIDEO_EFFECTS_EXTENSION_CLASS)

        addCustomPreference(
            CategoryType.VIDEO,
            "morphe_video_effect",
            VIDEO_EFFECT_LIST_PREFERENCE,
            setSummary = false,
        )
        addCustomPreference(
            CategoryType.VIDEO,
            "morphe_video_effects_custom_editor",
            VIDEO_EFFECT_EDITOR_PREFERENCE,
        )
        addSwitchPreference(CategoryType.VIDEO, "morphe_music_video_effect_menu", "true")

        updatePatchStatus(VIDEO_EFFECTS)
    }
}
