package app.morphe.patches.youtube.player.buttons

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.youtube.utils.castbutton.CAST_ENTRY_POINT_FLAG
import app.morphe.patches.youtube.utils.castbutton.castFlagAccessor
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PATCH_STATUS_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.extension.Constants.PLAYER_PATH
import app.morphe.patches.youtube.utils.fix.bottomui.cfBottomUIPatch
import app.morphe.patches.youtube.utils.inflateControlsGroupLayoutStubFingerprint
import app.morphe.patches.youtube.utils.layoutConstructorFingerprint
import app.morphe.patches.youtube.utils.patch.PatchList.HIDE_PLAYER_BUTTONS
import app.morphe.patches.youtube.utils.playercontrols.onTopControlsInflated
import app.morphe.patches.youtube.utils.playercontrols.playerControlsPatch
import app.morphe.patches.youtube.utils.playservice.is_18_31_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_26_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_28_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.autoNavToggle
import app.morphe.patches.youtube.utils.resourceid.fullScreenButton
import app.morphe.patches.youtube.utils.resourceid.playerCollapseButton
import app.morphe.patches.youtube.utils.resourceid.playerControlPreviousButtonTouchArea
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.resourceid.titleAnchor
import app.morphe.patches.youtube.utils.resourceid.youTubeControlsButtonGroupLayoutStub
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.fingerprint.methodOrThrow
import app.morphe.util.forEachInlinedFeatureFlagSite
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstLiteralInstruction
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.insertLiteralOverride
import app.morphe.util.updatePatchStatus
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HAS_NEXT = 5
private const val HAS_PREVIOUS = 6
private const val PLAYER_CAST_BUTTON_CLASS_DESCRIPTOR =
    "$PLAYER_PATH/PlayerCastButtonPatch;"

context(_: BytecodePatchContext)
private fun scopeCastVisibilityToPlayerView() {
    val playerView = PlayerCastRouteViewFingerprint.matchOrNull()
    val visibility = MediaRouteButtonFingerprint.matchOrNull()
    if (playerView == null || visibility == null) {
        printWarn("Could not resolve the player Cast route view; keeping its stock visibility.")
        return
    }

    val inflateResult = playerView.instructionMatches[1].index + 1
    val result = playerView.method.getInstruction<OneRegisterInstruction>(inflateResult)
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) {
        printWarn("Could not resolve the inflated player Cast route view; keeping its stock visibility.")
        return
    }

    val view = result.registerA
    val mark = "$PLAYER_CAST_BUTTON_CLASS_DESCRIPTOR->markPlayerCastButton(Landroid/view/View;)V"
    playerView.method.addInstruction(inflateResult + 1, "invoke-static/range {v$view .. v$view}, $mark")

    val hide = "$PLAYER_CAST_BUTTON_CLASS_DESCRIPTOR->hideCastButton(Landroid/view/View;I)I"
    visibility.method.addInstructions(0, """
        invoke-static/range {p0 .. p1}, $hide
        move-result p1
    """)
}

context(patchContext: BytecodePatchContext)
private fun overridePlayerCastEntryPoint() {
    val override = "$PLAYER_CAST_BUTTON_CLASS_DESCRIPTOR->getCastButtonOverride(Z)Z"

    // The action-bar flag is stock-only here. A method reading both flags belongs to the shared router.
    if (is_21_30_or_greater) {
        patchContext.forEachInlinedFeatureFlagSite(CAST_BUTTON_PLAYER_FEATURE_FLAG) { literalIndex ->
            if (indexOfFirstLiteralInstruction(CAST_ENTRY_POINT_FLAG) < 0) {
                insertLiteralOverride(literalIndex, override)
            }
        }
        return
    }

    val playerFlag = castFlagAccessor(CAST_BUTTON_PLAYER_FEATURE_FLAG).matchOrNull()?.originalMethod
    val toolbarFlag = castFlagAccessor(CAST_ENTRY_POINT_FLAG).matchOrNull()?.originalMethod
    if (playerFlag == null || toolbarFlag == null) {
        printWarn("Could not identify the player-only Cast entry-point consumers.")
        return
    }

    Fingerprint(filters = listOf(methodCall(playerFlag))).matchAllOrNull().orEmpty().forEach { match ->
        val method = match.method
        if (method.indexOfFirstInstruction { getReference<MethodReference>() == toolbarFlag } < 0) {
            method.insertLiteralOverride(match.instructionMatches.first().index, override)
        }
    }
}

@Suppress("unused")
val playerButtonsPatch = bytecodePatch(
    HIDE_PLAYER_BUTTONS.title,
    HIDE_PLAYER_BUTTONS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        cfBottomUIPatch,
        centerPlaybackButtonResourcesPatch,
        playerControlsPatch,
        sharedResourceIdPatch,
        settingsPatch,
        versionCheckPatch,
    )

    execute {
        hookGlassHeatmap()
        onTopControlsInflated("$PLAYER_CLASS_DESCRIPTOR->styleTopButtonBackgrounds")

        // region patch for hide autoplay button

        layoutConstructorFingerprint.methodOrThrow().apply {
            val constIndex = indexOfFirstLiteralInstructionOrThrow(autoNavToggle)
            val constRegister = getInstruction<OneRegisterInstruction>(constIndex).registerA
            val jumpIndex =
                indexOfFirstInstructionOrThrow(constIndex + 2, Opcode.INVOKE_VIRTUAL) + 1

            addInstructionsWithLabels(
                constIndex, """
                    invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->hideAutoPlayButton()Z
                    move-result v$constRegister
                    if-nez v$constRegister, :hidden
                    """, ExternalLabel("hidden", getInstruction(jumpIndex))
            )
        }

        // endregion

        // region patch for hide captions button

        if (is_18_31_or_greater) {
            LithoSubtitleButtonConfigFingerprint.method.insertLiteralOverride(
                LITHO_SUBTITLE_BUTTON_FEATURE_FLAG,
                "$PLAYER_CLASS_DESCRIPTOR->hideCaptionsButton(Z)Z"
            )
        }

        YoutubeControlsOverlaySubtitleButtonFingerprint.method.apply {
            val insertIndex = implementation!!.instructions.lastIndex
            val insertRegister = getInstruction<OneRegisterInstruction>(insertIndex).registerA

            addInstruction(
                insertIndex,
                "invoke-static {v$insertRegister}, $PLAYER_CLASS_DESCRIPTOR->hideCaptionsButton(Landroid/view/View;)V"
            )
        }

        // endregion

        // region patch for hide cast button

        scopeCastVisibilityToPlayerView()
        if (is_20_28_or_greater) overridePlayerCastEntryPoint()

        updatePatchStatus(PATCH_STATUS_CLASS_DESCRIPTOR, "PlayerButtons")

        // endregion

        // region patch for hide collapse button

        TitleAnchorFingerprint.method.apply {
            val titleAnchorConstIndex = indexOfFirstLiteralInstructionOrThrow(titleAnchor)
            val titleAnchorIndex =
                indexOfFirstInstructionOrThrow(titleAnchorConstIndex, Opcode.MOVE_RESULT_OBJECT)
            val titleAnchorRegister =
                getInstruction<OneRegisterInstruction>(titleAnchorIndex).registerA

            addInstruction(
                titleAnchorIndex + 1,
                "invoke-static {v$titleAnchorRegister}, $PLAYER_CLASS_DESCRIPTOR->setTitleAnchorStartMargin(Landroid/view/View;)V"
            )

            val playerCollapseButtonConstIndex =
                indexOfFirstLiteralInstructionOrThrow(playerCollapseButton)
            val playerCollapseButtonIndex =
                indexOfFirstInstructionOrThrow(playerCollapseButtonConstIndex, Opcode.CHECK_CAST)
            val playerCollapseButtonRegister =
                getInstruction<OneRegisterInstruction>(playerCollapseButtonIndex).registerA

            addInstruction(
                playerCollapseButtonIndex + 1,
                "invoke-static {v$playerCollapseButtonRegister}, $PLAYER_CLASS_DESCRIPTOR->hideCollapseButton(Landroid/widget/ImageView;)V"
            )
        }

        // endregion

        // region patch for hide fullscreen button

        FullScreenButtonFingerprint.method.apply {
            val buttonCalls = implementation!!.instructions.withIndex()
                .filter { instruction ->
                    (instruction.value as? WideLiteralInstruction)?.wideLiteral == fullScreenButton
                }
            val constIndex = buttonCalls.elementAt(buttonCalls.size - 1).index
            val castIndex = indexOfFirstInstructionOrThrow(constIndex, Opcode.CHECK_CAST)
            val insertIndex = castIndex + 1
            val insertRegister = getInstruction<OneRegisterInstruction>(castIndex).registerA

            addInstructionsWithLabels(
                insertIndex, """
                    invoke-static {v$insertRegister}, $PLAYER_CLASS_DESCRIPTOR->hideFullscreenButton(Landroid/widget/ImageView;)Landroid/widget/ImageView;
                    move-result-object v$insertRegister
                    if-nez v$insertRegister, :show
                    return-void
                    """, ExternalLabel("show", getInstruction(insertIndex))
            )
        }

        // endregion

        // region patch for hide previous and next button

        if (is_19_26_or_greater) {
            layoutConstructorFingerprint.methodOrThrow().apply {
                val resourceIndex =
                    indexOfFirstLiteralInstructionOrThrow(playerControlPreviousButtonTouchArea)

                val insertIndex = indexOfFirstInstructionOrThrow(resourceIndex) {
                    opcode == Opcode.INVOKE_STATIC &&
                            getReference<MethodReference>()?.parameterTypes?.firstOrNull() == "Landroid/view/View;"
                }

                val viewRegister = getInstruction<FiveRegisterInstruction>(insertIndex).registerC

                addInstructions(
                    insertIndex,
                    """
                        invoke-static { v$viewRegister }, $PLAYER_CAST_BUTTON_CLASS_DESCRIPTOR->hideCastButton(Landroid/view/View;)V
                        invoke-static { v$viewRegister }, $PLAYER_CLASS_DESCRIPTOR->hidePreviousNextButtons(Landroid/view/View;)V
                    """
                )
            }
        } else {
            PlayerControlsVisibilityModelFingerprint.method.apply {
                val callIndex = indexOfFirstInstructionOrThrow(Opcode.INVOKE_DIRECT_RANGE)
                val callInstruction = getInstruction<RegisterRangeInstruction>(callIndex)

                val hasNextParameterRegister = callInstruction.startRegister + HAS_NEXT
                val hasPreviousParameterRegister = callInstruction.startRegister + HAS_PREVIOUS

                addInstructions(
                    callIndex, """
                        invoke-static { v$hasNextParameterRegister }, $PLAYER_CLASS_DESCRIPTOR->hidePreviousNextButton(Z)Z
                        move-result v$hasNextParameterRegister
                        invoke-static { v$hasPreviousParameterRegister }, $PLAYER_CLASS_DESCRIPTOR->hidePreviousNextButton(Z)Z
                        move-result v$hasPreviousParameterRegister
                        """
                )
            }
        }

        // endregion

        // region native center button sizing and backgrounds

        var centerResizeInstalled = false

        inflateControlsGroupLayoutStubFingerprint.method.apply {
            val controlsButtonGroupLayoutStubResIdConstIndex =
                indexOfFirstLiteralInstructionOrThrow(youTubeControlsButtonGroupLayoutStub)
            val inflateControlsGroupLayoutStubIndex =
                indexOfFirstInstruction(controlsButtonGroupLayoutStubResIdConstIndex) {
                    getReference<MethodReference>()?.name == "inflate"
                }

            val inflate = getInstruction(inflateControlsGroupLayoutStubIndex).getReference<MethodReference>()
            centerResizeInstalled =
                inflate?.definingClass == "Landroid/view/ViewStub;" &&
                inflate.returnType == "Landroid/view/View;" &&
                hasResourceId(ResourceType.LAYOUT, "youtube_controls_button_group_layout") &&
                hasResourceId(ResourceType.ID, "player_control_play_pause_replay_button") &&
                hasResourceId(ResourceType.ID, "player_control_play_pause_replay_button_touch_area")

            // Some versions retain the inflated View. An invoke cannot have two move-results.
            val nextInstruction = getInstruction(inflateControlsGroupLayoutStubIndex + 1)
            val retainsView = nextInstruction.opcode == Opcode.MOVE_RESULT_OBJECT
            val viewRegister = if (retainsView) {
                (nextInstruction as OneRegisterInstruction).registerA
            } else {
                findFreeRegister(inflateControlsGroupLayoutStubIndex)
            }

            val instructions = buildString {
                if (!retainsView) appendLine("move-result-object v$viewRegister")
                appendLine("invoke-static/range { v$viewRegister .. v$viewRegister }, " +
                    "$PLAYER_CLASS_DESCRIPTOR->styleControlButtonsBackground(Landroid/view/View;)V")
                if (centerResizeInstalled) {
                    appendLine("invoke-static/range { v$viewRegister .. v$viewRegister }, " +
                        "$PLAYER_PATH/CenterPlaybackButtonPatch;->resize(Landroid/view/View;)V")
                }
            }
            addInstructions(inflateControlsGroupLayoutStubIndex + if (retainsView) 2 else 1, instructions)
        }

        // endregion

        // region patch for hide YouTube music button

        MusicAppDeeplinkButtonFingerprint.match(MusicAppDeeplinkButtonParentFingerprint.classDef)
            .method.apply {
                addInstructionsWithLabels(
                    0, """
                    invoke-static {}, $PLAYER_CLASS_DESCRIPTOR->hideMusicButton()Z
                    move-result v0
                    if-nez v0, :hidden
                    """,
                    ExternalLabel("hidden", getInstruction(implementation!!.instructions.lastIndex))
                )
            }

        // endregion

        // region add settings

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: PLAYER",
                "PREFERENCE_SCREENS: PLAYER_BUTTONS",
                "SETTINGS: HIDE_PLAYER_BUTTONS"
            ),
            HIDE_PLAYER_BUTTONS
        )

        if (centerResizeInstalled) {
            addPreference(arrayOf("SETTINGS: CENTER_PLAYBACK_BUTTON_SIZE"))
            hookCenterPlaybackDrawables()
        } else {
            printWarn("Play/Pause/Replay button size: native control group not found; keeping stock sizing.")
        }

        // endregion

    }
}
