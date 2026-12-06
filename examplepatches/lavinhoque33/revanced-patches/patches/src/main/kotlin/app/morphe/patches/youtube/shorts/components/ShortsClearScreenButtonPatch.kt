/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project.
 *
 * Original author(s):
 * - lavinhoque33 (https://github.com/lavinhoque33)
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05
 */

package app.morphe.patches.youtube.shorts.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.youtube.utils.commandrouter.commandRouterHookInstalled
import app.morphe.patches.youtube.utils.extension.Constants.SHORTS_PATH
import app.morphe.patches.youtube.utils.playservice.is_21_39_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLEAR_SCREEN_BUTTON_CLASS_DESCRIPTOR = "$SHORTS_PATH/ShortsClearScreenButton;"
private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"

private const val UNSUPPORTED_WARNING = "Shorts Clear screen button is not supported on this YouTube version: "

/**
 * The glyph of the button. The stock fullscreen glyph is not used, as the overlay buttons patch can replace it.
 */
internal val shortsClearScreenButtonResourcePatch = resourcePatch {
    dependsOn(versionCheckPatch)

    execute {
        if (!is_21_39_or_greater) return@execute

        copyResources(
            "youtube/shorts/clearscreen",
            ResourceGroup("drawable", "revanced_shorts_clear_screen_button_icon.xml")
        )
    }
}

/**
 * The view that the app builds in code for the overlay of every Shorts page. It is the only user of the id of the
 * native exit button of the clear mode, and the footer that holds the action buttons is one of its children.
 */
private object ShortsOverlayBuilderFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(resourceLiteral(ResourceType.ID, "reel_clear_mode_exit_button")),
    custom = { _, classDef -> classDef.superclass == FRAME_LAYOUT },
)

/**
 * The only writer of the Litho global key that hides the Shorts action buttons in the clear mode.
 * The first parameter tells if the clear mode is active.
 */
private object ShortsClearModeKeyWriterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "L"),
    strings = listOf("shorts_clear_mode_global_key"),
)

/**
 * Adds the Clear screen button above the action buttons of every Shorts page when the setting is on.
 *
 * The button runs the native command of the Clear screen row of the Shorts menu, so the app hides the
 * Shorts controls itself, and restores them itself. The extension is told when the clear mode changes
 * to hide the button while the controls are hidden.
 *
 * Nothing is changed, a warning is printed and false is returned if the version, the command router,
 * or one of the two hooks is not available.
 */
context(_: BytecodePatchContext)
internal fun hookShortsClearScreenButton(): Boolean {
    val unsupportedReason = when {
        !is_21_39_or_greater -> "the clear mode of Shorts needs YouTube 21.39 or newer."
        !commandRouterHookInstalled -> "native command router hook not found."
        else -> null
    }
    if (unsupportedReason != null) {
        printWarn(UNSUPPORTED_WARNING + unsupportedReason)
        return false
    }

    val overlayBuilder = ShortsOverlayBuilderFingerprint.matchOrNull()?.method
    val returnIndexes = overlayBuilder?.instructions?.withIndex()
        ?.filter { it.value.opcode == Opcode.RETURN_VOID }?.map { it.index }
    val clearModeKeyWriter = ShortsClearModeKeyWriterFingerprint.matchOrNull()?.method
    if (overlayBuilder == null || returnIndexes?.size != 1 || clearModeKeyWriter == null) {
        printWarn(UNSUPPORTED_WARNING + "the Shorts overlay or the clear mode state was not found.")
        return false
    }

    // The page is complete when its constructor returns. The parameter of the writer is the clear mode state.
    overlayBuilder.addInstruction(
        returnIndexes.single(),
        "invoke-static { p0 }, $EXTENSION_CLEAR_SCREEN_BUTTON_CLASS_DESCRIPTOR->install($FRAME_LAYOUT)V"
    )
    clearModeKeyWriter.addInstruction(
        0,
        "invoke-static { p1 }, $EXTENSION_CLEAR_SCREEN_BUTTON_CLASS_DESCRIPTOR->onClearModeChanged(Z)V"
    )

    return true
}
