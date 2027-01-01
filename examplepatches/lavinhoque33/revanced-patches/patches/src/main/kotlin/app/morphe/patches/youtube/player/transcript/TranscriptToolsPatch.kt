/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 * https://github.com/MorpheApp/morphe-patches/pull/6567
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.player.transcript

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.youtube.general.downloads.videoFlyoutMenuHookPatch
import app.morphe.patches.youtube.interaction.searchcomments.PanelSubheaderFingerprint
import app.morphe.patches.youtube.misc.chapters.chaptersHookPatch
import app.morphe.patches.youtube.player.seekbar.SeekbarHandlerOnTouchFingerprint
import app.morphe.patches.youtube.utils.auth.authHookPatch
import app.morphe.patches.youtube.utils.auth.watchedAccountHookInstalled
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.dismiss.dismissPlayerHookPatch
import app.morphe.patches.youtube.utils.dismiss.hookDismissObserver
import app.morphe.patches.youtube.utils.engagement.engagementPanelHookPatch
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.TRANSCRIPT_TOOLS
import app.morphe.patches.youtube.utils.playercontrols.playerControlsPatch
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.resourceid.insetOverlayViewLayout
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.youtubeControlsOverlayFingerprint
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.video.videoid.hookVideoId
import app.morphe.patches.youtube.video.videoid.videoIdPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources
import app.morphe.util.fingerprint.methodOrThrow
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/transcript/TranscriptToolsPatch;"
internal const val FOREGROUND_PLAYLIST = "Lapp/morphe/extension/youtube/shared/ForegroundPlaylist;"
private const val SEARCH_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/transcript/TranscriptSearchPatch;"

private val transcriptToolsResourcePatch = resourcePatch(
    description = "transcriptToolsResourcePatch"
) {
    execute {
        copyResources(
            "youtube/transcript",
            ResourceGroup(
                "drawable",
                "morphe_transcript_search_button.xml",
                "morphe_transcript_search_button_active.xml",
                "morphe_transcript_search_button_bold.xml",
                "morphe_transcript_search_button_idle.xml",
                "morphe_transcript_search_close.xml",
                "morphe_transcript_search_expand.xml",
                "morphe_transcript_search_next.xml",
                "morphe_transcript_search_previous.xml"
            )
        )
    }
}

@Suppress("unused")
val transcriptToolsPatch = bytecodePatch(
    name = TRANSCRIPT_TOOLS.title,
    description = TRANSCRIPT_TOOLS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        sharedResourceIdPatch,
        transcriptToolsResourcePatch,
        // Finds if the transcript panel is open.
        engagementPanelHookPatch,
        // Adds the items to the video menus.
        videoFlyoutMenuHookPatch,
        // Browse the selected account's playlists, including private lists and Watch later.
        authHookPatch,
        dismissPlayerHookPatch,
        videoInformationPatch,
        videoIdPatch,
        chaptersHookPatch,
        // Find when the matches are shown on the player.
        playerTypeHookPatch,
        playerControlsPatch,
    )

    execute {
        hookPanelHeader()
        hookPlayer()
        hookSeekbar()

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
        if (watchedAccountHookInstalled && hookForegroundPlaylist()) {
            hookDismissObserver("$FOREGROUND_PLAYLIST->onPlayerDismissed(I)V")
            setExtensionIsPatchIncluded(FOREGROUND_PLAYLIST)
        } else {
            printWarn("Playlist transcript export is unavailable: missing watch session or account hook.")
        }

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: PLAYER",
                "SETTINGS: TRANSCRIPT_TOOLS"
            ),
            TRANSCRIPT_TOOLS
        )
    }
}

context(context: BytecodePatchContext)
private fun hookPanelHeader() {
    PanelSubheaderFingerprint.let {
        it.method.apply {
            val closeButtonIndex = indexOfFirstInstructionOrThrow(it.instructionMatches[1].index) {
                getReference<MethodReference>()?.name == "findViewById"
            } + 1
            val closeButtonRegister = getInstruction<OneRegisterInstruction>(closeButtonIndex).registerA

            addInstruction(
                closeButtonIndex + 1,
                "invoke-static { v$closeButtonRegister }, " +
                        "$EXTENSION_CLASS->onPanelHeaderBound(Landroid/view/View;)V"
            )
        }
    }
}

context(context: BytecodePatchContext)
private fun hookPlayer() {
    hookVideoId("$SEARCH_EXTENSION_CLASS->newVideoLoaded(Ljava/lang/String;)V")

    youtubeControlsOverlayFingerprint.methodOrThrow().apply {
        val overlayIndex = indexOfFirstInstructionOrThrow(
            indexOfFirstLiteralInstructionOrThrow(insetOverlayViewLayout), Opcode.CHECK_CAST
        )
        val overlayRegister = getInstruction<OneRegisterInstruction>(overlayIndex).registerA

        addInstruction(
            overlayIndex + 1,
            "invoke-static { v$overlayRegister }, " +
                    "$SEARCH_EXTENSION_CLASS->initializeOverlay(Landroid/view/ViewGroup;)V"
        )
    }
}

context(context: BytecodePatchContext)
private fun hookSeekbar() {
    SeekbarOnLayoutFingerprint.let {
        val barRectField = it.method.run {
            val setIndex = it.instructionMatches.first().index
            val barRectRegister = getInstruction<FiveRegisterInstruction>(setIndex).registerC
            val fieldIndex = indexOfFirstInstructionReversedOrThrow(setIndex) {
                opcode == Opcode.IGET_OBJECT && (this as TwoRegisterInstruction).registerA == barRectRegister
            }
            getInstruction<ReferenceInstruction>(fieldIndex).getReference<FieldReference>()!!
        }

        val onSeekbarLayoutMethod =
            "$SEARCH_EXTENSION_CLASS->onSeekbarLayout(Landroid/view/View;Landroid/graphics/Rect;)V"

        // The layout method can have no free registers.
        val helperMethod = ImmutableMethod(
            it.classDef.type,
            "patch_onSeekbarLayout",
            listOf(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    iget-object v0, p0, $barRectField
                    invoke-static { p0, v0 }, $onSeekbarLayoutMethod
                    return-void
                """
            )
        }
        it.classDef.methods.add(helperMethod)

        // The bounds are changed after this, but always in the same object.
        // Not hooked while drawing, so a seekbar without matches has no extra work for each frame.
        it.method.addInstruction(0, "invoke-virtual/range { p0 .. p0 }, $helperMethod")
    }

    SeekbarHandlerOnTouchFingerprint.method.addInstruction(
        0,
        "invoke-static/range { p0 .. p1 }, " +
                "$SEARCH_EXTENSION_CLASS->onSeekbarTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)V"
    )
}
