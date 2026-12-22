/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5200
 * https://github.com/MorpheApp/morphe-patches/pull/6056
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.interaction.playlistsearch

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.litho.addLithoFilter
import app.morphe.patches.shared.litho.lithoFilterPatch
import app.morphe.patches.shared.litho.relayout.LithoViewOnMeasureFingerprint
import app.morphe.patches.youtube.general.downloads.FeedBottomSheetFlyoutFingerprint
import app.morphe.patches.youtube.general.downloads.ModernFeedBottomSheetFlyoutFingerprint
import app.morphe.patches.youtube.utils.auth.authHookPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.navigation.addBrowseIdHook
import app.morphe.patches.youtube.utils.navigation.addSearchResultsHook
import app.morphe.patches.youtube.utils.navigation.browseIdHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.PLAYLIST_SEARCH
import app.morphe.patches.youtube.utils.playservice.is_21_04_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.copyResources
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/PlaylistSearchPatch;"
private const val SAVE_TO_PLAYLIST_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/SaveToPlaylistSearchPatch;"
private const val SAVE_TO_PLAYLIST_FILTER_CLASS =
    "Lapp/morphe/extension/youtube/patches/components/SaveToPlaylistFilter;"

private val playlistSearchResourcePatch = resourcePatch(
    description = "playlistSearchResourcePatch"
) {
    execute {
        copyResources(
            "youtube/playlistsearch",
            ResourceGroup("drawable", "morphe_playlist_search_button.xml")
        )
    }
}

@Suppress("unused")
val playlistSearchPatch = bytecodePatch(
    name = PLAYLIST_SEARCH.title,
    description = PLAYLIST_SEARCH.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        // Playlists are listed as the signed-in user.
        authHookPatch,
        // Finds the playlist that is open.
        browseIdHookPatch,
        // Finds the playlists of the Save to playlist menu.
        lithoFilterPatch,
        // Used by the bottom sheet fingerprints.
        sharedResourceIdPatch,
        versionCheckPatch,
        playlistSearchResourcePatch,
    )

    execute {
        hookPlaylistPage()
        hookSaveToPlaylistMenu()

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: FEED",
                "SETTINGS: PLAYLIST_SEARCH"
            ),
            PLAYLIST_SEARCH
        )
    }
}

context(context: BytecodePatchContext)
private fun hookPlaylistPage() {
    // A playlist page browses by the playlist id, which is what the search is scoped to.
    addBrowseIdHook("$EXTENSION_CLASS->setBrowseId(Ljava/lang/String;)V")

    // Leaving a playlist for the search feed shows no browse page, so nothing would
    // otherwise replace the browse id of the playlist.
    addSearchResultsHook("$EXTENSION_CLASS->clearBrowseId()V")

    // A playlist page shows its search in an action bar of its own, not in the toolbar of the app.
    ActionBarCreateMenuFingerprint.let {
        it.method.addInstructionsAtControlFlowLabel(
            it.instructionMatches.last().index,
            "invoke-static { p0, p2, p4 }, $EXTENSION_CLASS->" +
                    "onActionBarMenuCreated(Landroid/view/Menu;Ljava/lang/Object;I)V"
        )
    }
}

context(context: BytecodePatchContext)
private fun hookSaveToPlaylistMenu() {
    // The Save to playlist menu is a bottom sheet, and the search field is added above its list.
    val bottomSheetFingerprint =
        if (is_21_04_or_greater) ModernFeedBottomSheetFlyoutFingerprint
        else FeedBottomSheetFlyoutFingerprint

    bottomSheetFingerprint.method.apply {
        findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
            val register = getInstruction<OneRegisterInstruction>(index).registerA

            addInstruction(
                index,
                "invoke-static { v$register }, $SAVE_TO_PLAYLIST_EXTENSION_CLASS->" +
                        "onBottomSheetCreated(Landroid/app/Dialog;)V"
            )
        }
    }

    // The names of the playlists are found in the Litho elements of their rows.
    addLithoFilter(SAVE_TO_PLAYLIST_FILTER_CLASS)

    // The rows of the list measure themselves with the size of their elements, so the rows
    // that the search filters out are measured with no height here.
    LithoViewOnMeasureFingerprint.method.addInstructionsWithLabels(
        0,
        $$"""
            invoke-static { p0 }, $$SAVE_TO_PLAYLIST_EXTENSION_CLASS->isRowHidden(Landroid/view/View;)Z
            move-result v0
            if-eqz v0, :measure_row
            invoke-static { p1 }, Landroid/view/View$MeasureSpec;->getSize(I)I
            move-result v0
            const/4 v1, 0x0
            invoke-virtual { p0, v0, v1 }, Landroid/view/View;->setMeasuredDimension(II)V
            return-void
            :measure_row
            nop
        """
    )
}
