/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6642
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.interaction.starttime

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.playermenu.MissingMenuPart
import app.morphe.patches.music.utils.playermenu.addMenuItem
import app.morphe.patches.music.utils.playermenu.findPlayerMenuHooks
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoIdHook
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.patches.music.video.information.videoTimeHook
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.util.Utils.printWarn

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/SaveStartTimePatch;"

@Suppress("unused")
val saveStartTimePatch = bytecodePatch(
    name = "Save start time",
    description = "Adds an option to set a custom start time for each song, " +
        "which is used whenever the song plays again.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        videoInformationPatch,
        fixProtoLibraryPatch,
    )

    execute {
        // The app is left unchanged, and gets no setting, if any part of its player menu is not found.
        val menuHooks = try {
            findPlayerMenuHooks()
        } catch (missing: MissingMenuPart) {
            printWarn(
                "Save start time: the player menu of ${packageMetadata.versionName} has no " +
                    "${missing.message}. Skipping it."
            )
            return@execute
        }

        menuHooks.addMenuItem(EXTENSION_CLASS, "StartTime")
        videoIdHook("$EXTENSION_CLASS->onVideoIdChanged(Ljava/lang/String;)V")
        videoTimeHook(EXTENSION_CLASS, "onVideoTimeChanged")

        addSwitchPreference(CategoryType.PLAYER, "morphe_music_save_start_time", "true")
    }
}
