/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6323
 * https://github.com/MorpheApp/morphe-patches/pull/6652
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.music.layout.applemusicplayer

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.music.layout.animatedartwork.PlayerThumbnailFingerprint
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION = "Lapp/morphe/extension/music/patches/AppleMusicPlayerPatch;"

@Suppress("unused")
val appleMusicPlayerPatch = bytecodePatch(
    "Apple Music player",
    "Adds an option to show song artwork edge to edge at the top of the player, like Apple Music."
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        val match = PlayerThumbnailFingerprint.matchOrNull()
        if (match == null) {
            printWarn("Apple Music player: no player thumbnail hook on this version. Skipping the setting.")
            return@execute
        }

        val index = match.instructionMatches.last().index
        val register = match.method.getInstruction<TwoRegisterInstruction>(index).registerA
        match.method.addInstruction(
            index + 1,
            "invoke-static/range { v$register .. v$register }, " +
                "$EXTENSION->setPlayerThumbnail(Landroid/widget/ImageView;)V"
        )
        addSwitchPreference(CategoryType.PLAYER, "morphe_music_apple_music_player", "false")
    }
}
