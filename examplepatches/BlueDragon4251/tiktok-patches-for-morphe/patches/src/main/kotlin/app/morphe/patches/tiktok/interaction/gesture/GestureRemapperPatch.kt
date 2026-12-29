package app.morphe.patches.tiktok.interaction.gesture

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.interaction.cleardisplay.rememberClearDisplayPatch
import app.morphe.patches.tiktok.interaction.quickactions.disableLongPressQuickSharePatch
import app.morphe.patches.tiktok.interaction.speed.longPressSpeedLockPatch
import app.morphe.patches.tiktok.misc.extension.sharedExtensionPatch
import app.morphe.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint

private const val GESTURE_REMAPPER =
    "Lapp/morphe/extension/tiktok/interaction/gesture/GestureRemapper;"

@Suppress("unused")
val gestureRemapperPatch = bytecodePatch(
    name = "Gesture remapper",
    description = "Remaps TikTok feed single tap, double tap, left/right seek, and long-press gestures.",
    default = true,
) {
    dependsOn(
        sharedExtensionPatch,
        rememberClearDisplayPatch,
        longPressSpeedLockPatch,
        disableLongPressQuickSharePatch,
    )
    compatibleWith(*AppCompatibilities.tiktok4643())

    execute {
        val targets = resolveGestureTargets()
        val single = PortraitSingleTapFingerprint.method
        val double = PortraitDoubleTapFingerprint.method
        val longPress = PortraitLongPressFingerprint.method
        for ((callback, neededLocals) in listOf(single to 2, double to 1, longPress to 1)) {
            if (callback.definingClass != targets.owner ||
                (callback.implementation?.registerCount ?: 0) < neededLocals + 2
            ) throw PatchException("Gesture remapper: incompatible callback ${callback.definingClass}->${callback.name}")
        }
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/tiktok/settings/SettingsStatus;->enableGestureRemapper()V",
        )

        single.apply {
            val original = getInstruction(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $GESTURE_REMAPPER->singleTapAction()I
                    move-result v0
                    if-eqz v0, :blueit_single_default

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_single_consume

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_single_play_pause

                    invoke-static {}, $GESTURE_REMAPPER->showClearDisplay()Z
                    move-result v0
                    if-eqz v0, :blueit_single_default
                    const/4 v0, 0x1
                    return v0

                    :blueit_single_play_pause
                    move-object/from16 v1, p0
                    iget-object v1, v1, ${targets.playbackField}
                    const v0, ${targets.playbackAction}
                    invoke-interface {v1, v0}, ${targets.playbackCall}

                    :blueit_single_consume
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("blueit_single_default", original),
            )
        }

        double.apply {
            val original = getInstruction(0)
            // 48.4.2 gives this method a single local, making v1 the receiver. Keep it
            // intact for the default path. Large methods have room for a low event copy.
            val event = if (implementation!!.registerCount > 16) "v1" else "p1"
            val prepareEvent = if (event == "v1") "move-object/from16 v1, p1" else ""
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p1 .. p1}, $GESTURE_REMAPPER->doubleTapAction(Landroid/view/MotionEvent;)I
                    move-result v0
                    if-eqz v0, :blueit_double_default

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_double_consume

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_double_like

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_double_play_pause

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_double_clear_display

                    move-object/from16 v0, p0
                    iget-object v0, v0, ${targets.doubleTapField}
                    $prepareEvent
                    invoke-static {v0, $event}, $GESTURE_REMAPPER->handleConfiguredSeek(Ljava/lang/Object;Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :blueit_double_default
                    const/4 v0, 0x1
                    return v0

                    :blueit_double_clear_display
                    invoke-static {}, $GESTURE_REMAPPER->showClearDisplay()Z
                    move-result v0
                    if-eqz v0, :blueit_double_default
                    const/4 v0, 0x1
                    return v0

                    :blueit_double_play_pause
                    move-object/from16 v0, p0
                    iget-object v0, v0, ${targets.playbackField}
                    const $event, ${targets.playbackAction}
                    invoke-interface {v0, $event}, ${targets.playbackCall}
                    const/4 v0, 0x1
                    return v0

                    :blueit_double_like
                    move-object/from16 v0, p0
                    iget-object v0, v0, ${targets.doubleTapField}
                    $prepareEvent
                    invoke-interface {v0, $event}, ${targets.doubleTapCall}

                    :blueit_double_consume
                    const/4 v0, 0x1
                    return v0
                """,
                ExternalLabel("blueit_double_default", original),
            )
        }

        longPress.apply {
            val original = getInstruction(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $GESTURE_REMAPPER->longPressAction()I
                    move-result v0
                    if-eqz v0, :blueit_long_default

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_long_consume

                    add-int/lit8 v0, v0, -0x1
                    if-eqz v0, :blueit_long_default

                    invoke-static {}, $GESTURE_REMAPPER->showClearDisplay()Z

                    :blueit_long_consume
                    return-void
                """,
                ExternalLabel("blueit_long_default", original),
            )
        }
    }
}
