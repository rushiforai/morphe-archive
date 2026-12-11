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
 * Modified by lavinhoque33, 2026-12-10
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

private const val EXTENSION_RAIL_BUTTONS_CLASS_DESCRIPTOR = "$SHORTS_PATH/ShortsRailButtons;"
private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"

private const val UNSUPPORTED_WARNING = "Shorts %s is not supported on this YouTube version: "

/**
 * The buttons that the extension can add above the Like button of Shorts on this YouTube version.
 */
internal class ShortsRailButtonsSupport(
    val clearScreen: Boolean = false,
    val description: Boolean = false,
    val download: Boolean = false,
    val quality: Boolean = false,
)

/**
 * The glyphs of the buttons. The stock fullscreen glyph is not used for Clear screen, as the overlay buttons patch
 * can replace it. The glyphs of the other buttons are the ones that the icon styles do not have.
 */
internal val shortsRailButtonsResourcePatch = resourcePatch {
    dependsOn(versionCheckPatch)

    execute {
        if (!is_21_39_or_greater) return@execute

        copyResources(
            "youtube/shorts/railbuttons",
            ResourceGroup(
                "drawable",
                "revanced_shorts_clear_screen_button_icon.xml",
                "revanced_shorts_description_button_icon.xml",
                "revanced_shorts_download_button_icon.xml",
                "revanced_shorts_quality_button_icon.xml",
            )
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
 * The buttons that this version can have, each with the reason when it cannot. The conditions are checked first,
 * so nothing is changed when no button can work.
 */
private fun supportedRailButtons(): ShortsRailButtonsSupport {
    fun warn(button: String, reason: String) = printWarn(UNSUPPORTED_WARNING.format(button) + reason)

    if (!is_21_39_or_greater) {
        val reason = "the Shorts overlay and its clear mode need YouTube 21.39 or newer."
        warn("Download button", reason)
        warn("Description button", reason)
        warn("Quality button", reason)
        warn("Clear screen button", reason)
        return ShortsRailButtonsSupport()
    }

    val clearScreen = commandRouterHookInstalled
    if (!clearScreen) warn("Clear screen button", "native command router hook not found.")

    val description = commandRouterHookInstalled
    if (!description) warn("Description button", "native command router hook not found.")

    val download = shortsDownloadTargetBound
    if (!download) warn("Download button", "the active Shorts reel could not be bound.")

    // The quality menu needs only the video information, which the Shorts components patch depends on.
    return ShortsRailButtonsSupport(clearScreen, description, download, quality = true)
}

/**
 * Adds the buttons above the action buttons of every Shorts page: Quality, Description, Download and Clear screen.
 * The settings decide which of them are shown.
 *
 * The Clear screen and Description buttons run native commands with the command router of the app, so the app
 * hides the Shorts controls itself, restores them itself, and shows its own panel. The extension is told when the
 * clear mode changes, to hide the buttons while the controls are hidden.
 *
 * Nothing is changed and no button is supported if the version, or one of the two hooks is not available. A button
 * whose own requirement is missing is not supported, and the others still work.
 */
context(_: BytecodePatchContext)
internal fun hookShortsRailButtons(): ShortsRailButtonsSupport {
    val support = supportedRailButtons()
    if (!support.clearScreen && !support.description && !support.download && !support.quality) return support

    val overlayBuilder = ShortsOverlayBuilderFingerprint.matchOrNull()?.method
    val returnIndexes = overlayBuilder?.instructions?.withIndex()
        ?.filter { it.value.opcode == Opcode.RETURN_VOID }?.map { it.index }
    if (overlayBuilder == null || returnIndexes?.size != 1) {
        printWarn(UNSUPPORTED_WARNING.format("buttons") + "the Shorts overlay was not found.")
        return ShortsRailButtonsSupport()
    }

    // The parameter of the writer is the clear mode state, which the buttons must follow.
    val clearModeKeyWriter = ShortsClearModeKeyWriterFingerprint.matchOrNull()?.method
    if (clearModeKeyWriter == null) {
        printWarn(UNSUPPORTED_WARNING.format("buttons") + "the clear mode state was not found.")
        return ShortsRailButtonsSupport()
    }

    // The page is complete when its constructor returns.
    overlayBuilder.addInstruction(
        returnIndexes.single(),
        "invoke-static { p0 }, $EXTENSION_RAIL_BUTTONS_CLASS_DESCRIPTOR->install($FRAME_LAYOUT)V"
    )
    clearModeKeyWriter.addInstruction(
        0,
        "invoke-static { p1 }, $EXTENSION_RAIL_BUTTONS_CLASS_DESCRIPTOR->onClearModeChanged(Z)V"
    )

    return support
}
