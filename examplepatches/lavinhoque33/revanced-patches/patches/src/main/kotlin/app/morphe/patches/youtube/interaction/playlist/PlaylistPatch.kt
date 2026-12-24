/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4324
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.interaction.playlist

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.general.navigation.overrideNavigationFeatureFlag
import app.morphe.patches.youtube.interaction.feedactions.FeedComponentHostTouchFingerprint
import app.morphe.patches.youtube.interaction.feedactions.FeedComponentHostLayoutFingerprint
import app.morphe.patches.youtube.utils.commandrouter.parseProtoInstructions
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.navigation.addBrowseIdHook
import app.morphe.patches.youtube.utils.navigation.addSearchResultsHook
import app.morphe.patches.youtube.utils.navigation.browseIdHookPatch
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_21_05_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.patch.PatchList.PLAYLIST_IMPROVEMENTS
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/PlaylistPatch;"
private const val PLAYLIST_EDIT_CALLBACK_INTERFACE =
    "Lapp/morphe/extension/youtube/patches/PlaylistPatch\$PlaylistEditCallback;"
private const val COMPONENT_HOST_TOUCH_PARAMETERS =
    "(Lcom/facebook/litho/ComponentHost;Landroid/view/MotionEvent;)Z"

@Suppress("unused")
val playlistPatch = bytecodePatch(
    name = "Playlist improvements",
    description = "Adds options to widen playlist drag handles, reorder videos by long press, " +
            "hide removal confirmations, and restore the old button that opens the playlist below the player.",
) {
    dependsOn(
        sharedExtensionPatch,
        fixProtoLibraryPatch,
        settingsPatch,
        // Finds if a playlist is shown.
        browseIdHookPatch,
        // Finds if the player covers the playlist.
        playerTypeHookPatch,
        versionCheckPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addPreference(
            arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: PLAYLIST_IMPROVEMENTS"),
            PLAYLIST_IMPROVEMENTS,
        )

        addBrowseIdHook("$EXTENSION_CLASS->setBrowseId(Ljava/lang/String;)V")
        addSearchResultsHook("$EXTENSION_CLASS->clearBrowseId()V")

        val panel = PlaylistPanelScrollFingerprint.matchOrNull()
        val findView = LinearLayoutManagerFindViewFingerprint.matchOrNull()?.method
        if (panel != null && findView != null && (panel.method.implementation?.registerCount ?: 0) in 5..16) {
            addPreference(arrayOf("SETTINGS: KEEP_PLAYLIST_PANEL_POSITION"))
            val (adapterField, getPositionCall, _, listField, layoutManagerField) = panel.instructionMatches
            val layoutManagerType = panel.instructionMatches.last().methodReference.definingClass

            panel.method.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, ${listField.fieldReference}
                    if-eqz v0, :scroll
                    iget-object v0, v0, ${layoutManagerField.fieldReference}
                    instance-of v1, v0, $layoutManagerType
                    if-eqz v1, :scroll

                    iget-object v1, p0, ${adapterField.fieldReference}
                    invoke-virtual { v1, p1 }, ${getPositionCall.methodReference}
                    move-result v1
                    check-cast v0, $layoutManagerType
                    invoke-virtual { v0, v1 }, $findView
                    move-result-object v0

                    invoke-static { v0 }, $EXTENSION_CLASS->keepPlaylistPanelPosition(Landroid/view/View;)Z
                    move-result v0
                    if-eqz v0, :scroll
                    return-void
                    :scroll
                    nop
                """
            )
        } else {
            printWarn("Playlist improvements: playlist panel scroll hook unavailable on this version.")
        }

        // region Wide drag handles.

        // Drag handles of regular views. The original code reuses the view register.
        DragHandleTouchListenerFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->onDragHandleCreated(Landroid/view/View;)V"
        )

        // Litho sets the size of the drag handle of its rows, so instead
        // the row host forwards the touches of a wider area to the handle.
        // Before 21.05, ComponentHost does not override onInterceptTouchEvent().
        if (is_21_05_or_greater) {
            FeedComponentHostLayoutFingerprint.method.apply {
                findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
                    addInstructionsAtControlFlowLabel(
                        index,
                        "invoke-static { p0 }, $EXTENSION_CLASS->onComponentHostLayout(Lcom/facebook/litho/ComponentHost;)V"
                    )
                }
            }

            ComponentHostInterceptTouchFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->onComponentHostInterceptTouch(Lcom/facebook/litho/ComponentHost;Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                    :original
                    nop
                """
            )

            addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: PLAYLIST_LONG_PRESS_DRAG"))
            FeedComponentHostTouchFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->onComponentHostTouch$COMPONENT_HOST_TOUCH_PARAMETERS
                    move-result v0
                    if-eqz v0, :original
                    return v0
                    :original
                    nop
                """
            )
        } else {
            printWarn(
                "Playlist improvements: Litho drag handles and long-press reordering require YouTube 21.05 or later."
            )
        }

        // endregion

        // region Long press to reorder.

        if (is_21_05_or_greater) {
            addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: PLAYLIST_LONG_PRESS_DRAG"))

            FeedComponentHostTouchFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, $EXTENSION_CLASS->onComponentHostTouch(Lcom/facebook/litho/ComponentHost;Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                    :original
                    nop
                """
            )
        }

        // endregion

        // region Hide removal snackbar.

        val playlistEditCallback = QueueSaveEditErrorFingerprint.classDef
        val (playlistIdField, actionsField) = PlaylistEditCallbackConstructorFingerprint
            .instructionMatches.map { it.fieldReference }
        val responseMethod = queueSaveEditSuccessFingerprint(playlistEditCallback.type).method
        val responseType = responseMethod.parameterTypes.single().toString()

        playlistEditCallback.interfaces.add(PLAYLIST_EDIT_CALLBACK_INTERFACE)
        playlistEditCallback.addBridge(
            "patch_parsePlaylistEditResponse",
            listOf("[B"),
            "Lcom/google/protobuf/MessageLite;",
            4,
            """
                ${parseProtoInstructions(responseType, bytes = "p1", result = "v0", registry = "v1")}
                return-object v0
            """
        )

        // The toasts are removed before the app runs the actions of the response.
        responseMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $playlistIdField
                iget-object v1, p0, $actionsField
                invoke-static { p0, v0, v1, p1 }, $EXTENSION_CLASS->onPlaylistEditResponse(${PLAYLIST_EDIT_CALLBACK_INTERFACE}Ljava/lang/String;Ljava/util/List;Lcom/google/protobuf/MessageLite;)Lcom/google/protobuf/MessageLite;
                move-result-object p1
                check-cast p1, $responseType
            """
        )

        // endregion

        // region Restore old playlist button.

        // Newer targets read the flag inline in each class that uses it, such as the button, the panel of
        // the playlist and the snackbar, so every read of it is overridden. Older targets never read it.
        val hookedReads = PlaylistRoundButtonFeatureFlagFingerprint.matchAllOrNull().orEmpty().sumOf { match ->
            match.method.overrideNavigationFeatureFlag(
                PLAYLIST_ROUND_BUTTON_FEATURE_FLAG,
                "$EXTENSION_CLASS->usePlaylistRoundButton(Z)Z"
            )
        }

        if (hookedReads > 0) {
            addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: PLAYLIST_RESTORE_OLD_BUTTON"))
        } else {
            printWarn(
                "Playlist improvements: this version has no round playlist button, " +
                    "\"Restore old playlist button\" is not available."
            )
        }

        // endregion
    }
}
