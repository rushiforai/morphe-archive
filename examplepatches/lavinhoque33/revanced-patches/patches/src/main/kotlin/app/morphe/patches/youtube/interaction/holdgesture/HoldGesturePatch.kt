/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 * Modified by lavinhoque33, 2026-12-11 (drag-up launcher, Morphe PR #5134).
 *
 * Ported from Morphe's "Hold gesture":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5099
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.interaction.holdgesture

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.bottomsheet.bottomSheetHookPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.engagement.engagementPanelHookPatch
import app.morphe.patches.youtube.utils.extension.Constants.EXTENSION_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.lockmodestate.lockModeStateHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.HOLD_GESTURE
import app.morphe.patches.youtube.utils.playercontrols.playerControlsPatch
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.resourceid.insetOverlayViewLayout
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.youtubeControlsOverlayFingerprint
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.fingerprint.matchOrNull
import app.morphe.util.fingerprint.methodOrNull
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "$EXTENSION_PATH/holdgesture/HoldGestureController;"

/**
 * Takes over the tap and hold (2x) of the player. A long press that the app is about to answer with
 * the faster speed goes to the extension first, which decides if the gesture takes it over.
 */
@Suppress("unused")
val holdGesturePatch = bytecodePatch(
    HOLD_GESTURE.title,
    HOLD_GESTURE.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        sharedResourceIdPatch,
        settingsPatch,
        videoInformationPatch,
        playerTypeHookPatch,
        playerControlsPatch,
        bottomSheetHookPatch,
        engagementPanelHookPatch,
        lockModeStateHookPatch,
    )

    execute {
        // Both places are found before either is changed, so the gesture is never half installed.
        val tapAndHold = tapAndHoldRunnableFingerprint.methodOrNull()
        val overlay = youtubeControlsOverlayFingerprint.matchOrNull()?.method
        if (tapAndHold == null || overlay == null) {
            printWarn("Hold gesture is unavailable: the tap and hold of the player was not found.")
            return@execute
        }

        val flagCheckIndex = indexOfAlreadyFasterCheck(tapAndHold)
        val flagRegister = tapAndHold.getInstruction<OneRegisterInstruction>(flagCheckIndex).registerA

        // The app checks if it is already playing faster, and if not, it is about to play faster.
        // That flag is false from here, and false is what it holds again if the gesture does not take over.
        tapAndHold.addInstructionsWithLabels(
            flagCheckIndex + 1,
            """
                invoke-static { }, $EXTENSION_CLASS->onTapAndHold()Z
                move-result v$flagRegister
                if-eqz v$flagRegister, :original
                return-void
                :original
                nop
            """
        )

        overlay.apply {
            val literalIndex = indexOfFirstLiteralInstructionOrThrow(insetOverlayViewLayout)
            val checkCastIndex = indexOfFirstInstructionOrThrow(literalIndex, Opcode.CHECK_CAST)
            val register = getInstruction<OneRegisterInstruction>(checkCastIndex).registerA

            addInstruction(
                checkCastIndex + 1,
                "invoke-static { v$register }, $EXTENSION_CLASS->initialize(Landroid/view/ViewGroup;)V"
            )
        }

        addPreference(arrayOf("PREFERENCE_SCREEN: PLAYER", "SETTINGS: HOLD_GESTURE"), HOLD_GESTURE)
    }
}
