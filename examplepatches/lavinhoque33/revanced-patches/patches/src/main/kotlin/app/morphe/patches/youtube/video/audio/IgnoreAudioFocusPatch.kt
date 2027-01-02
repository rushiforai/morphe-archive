/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7298
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.video.audio

import app.morphe.patches.shared.misc.audio.focus.ignoreAudioFocusPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.IGNORE_AUDIO_FOCUS
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch

@Suppress("unused")
val ignoreAudioFocusPatch = ignoreAudioFocusPatch(
    block = {
        dependsOn(sharedExtensionPatch, settingsPatch)
        compatibleWith(COMPATIBILITY_YOUTUBE)
    },
    executeBlock = {
        addPreference(arrayOf("PREFERENCE_SCREEN: VIDEO", "SETTINGS: IGNORE_AUDIO_FOCUS"), IGNORE_AUDIO_FOCUS)
    },
)
