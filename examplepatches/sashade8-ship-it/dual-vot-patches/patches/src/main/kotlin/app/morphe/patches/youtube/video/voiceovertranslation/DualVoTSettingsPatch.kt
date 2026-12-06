/*
 * Copyright 2026 Dual VoT Patches contributors.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package app.morphe.patches.youtube.video.voiceovertranslation

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode

private const val SETTINGS_CLASS = "Lapp/morphe/extension/youtube/settings/Settings;"
private const val YANDEX_SETTINGS_CLASS = "Lapp/morphe/extension/youtube/settings/YandexVoTSettings;"

internal val dualVoTSettingsPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        val initializer = mutableClassDefBy(SETTINGS_CLASS).methods.singleOrNull { it.name == "<clinit>" }
            ?: throw PatchException("Expected one YouTube Settings initializer")
        val returnIndex = initializer.implementation?.instructions?.withIndex()
            ?.singleOrNull { it.value.opcode == Opcode.RETURN_VOID }?.index
            ?: throw PatchException("Expected one successful exit from the YouTube Settings initializer")

        // Settings import/export uses the shared registry. Register both engines
        // before any caller can use Settings, even before a player is created.
        initializer.addInstructionsAtControlFlowLabel(
            returnIndex,
            "invoke-static {}, $YANDEX_SETTINGS_CLASS->initialize()V",
        )
    }
}
