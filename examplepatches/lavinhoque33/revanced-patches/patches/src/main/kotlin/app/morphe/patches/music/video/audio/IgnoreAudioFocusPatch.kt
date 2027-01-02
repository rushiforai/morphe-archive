/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7298
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.video.audio

import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.mediasession.prepareMusicHandoff
import app.morphe.patches.music.utils.mediasession.musicMediaSessionPatch
import app.morphe.patches.music.utils.patch.PatchList.IGNORE_AUDIO_FOCUS
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.misc.audio.focus.ignoreAudioFocusPatch

@Suppress("unused")
val ignoreAudioFocusPatch = ignoreAudioFocusPatch(
    block = {
        dependsOn(sharedExtensionPatch, settingsPatch, musicMediaSessionPatch)
        compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    },
    prepareHandoff = { prepareMusicHandoff() },
    executeBlock = {
        addSwitchPreference(CategoryType.PLAYER, "morphe_ignore_audio_focus", "false")
        updatePatchStatus(IGNORE_AUDIO_FOCUS)
    },
)
