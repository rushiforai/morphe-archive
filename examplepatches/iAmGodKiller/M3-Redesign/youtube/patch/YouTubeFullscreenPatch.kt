package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private object YtFullscreenPlayerStableInsetsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Landroid/graphics/Rect;",
            location = MatchAfterImmediately()
        ),
        methodCall(name = "isInMultiWindowMode"),
        methodCall(smali = "Landroid/graphics/Rect;-><init>(IIII)V")
    )
)

private object YtFullscreenSystemWindowInsetsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Landroid/view/View;",
            location = MatchAfterImmediately()
        )
    )
)

/**
 * YouTube feature flag that colors/tints the status bar like the top bar while scrolling.
 */
private object YtStatusBarScrollColorFeatureFlagFingerprint : Fingerprint(
    filters = listOf(
        literal(45830993L)
    )
)

@Suppress("unused")
val removeTopBlackBarPatch = patch(
    name = "Remove top black bar",
    description = "Removes the black status-bar gap above YouTube videos in portrait full screen (especially on tablets) when hiding the status bar, allowing true edge-to-edge playback.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    finalize {
        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onMainActivityCreated(Landroid/app/Activity;)V"
            )
        }

        YtFullscreenPlayerStableInsetsFingerprint.clearMatch()
        YtFullscreenPlayerStableInsetsFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val rectIndex = match.instructionMatches[1].index
                val rectRegister = getInstruction<TwoRegisterInstruction>(rectIndex).registerA

                var insertIndex = rectIndex + 1
                val instructions = implementation?.instructions?.toList()
                if (instructions != null && insertIndex + 1 < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    val afterNextOp = instructions[insertIndex + 1].opcode
                    if ((nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE)
                        && afterNextOp == Opcode.MOVE_RESULT_OBJECT
                    ) {
                        insertIndex += 2
                    }
                }

                addInstructions(
                    insertIndex,
                    """
                        invoke-static/range { v$rectRegister .. v$rectRegister }, $EXTENSION_CLASS->stripPlayerTopInset(Landroid/graphics/Rect;)Landroid/graphics/Rect;
                        move-result-object v$rectRegister
                    """
                )
            }
        }

        YtFullscreenSystemWindowInsetsFingerprint.clearMatch()
        YtFullscreenSystemWindowInsetsFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val insetsRegister = match.instructionMatches.first()
                    .getInstruction<FiveRegisterInstruction>().registerC
                val viewIndex = match.instructionMatches.last().index
                val viewRegister = getInstruction<TwoRegisterInstruction>(viewIndex).registerA

                var insertIndex = viewIndex + 1
                val instructions = implementation?.instructions?.toList()
                if (instructions != null && insertIndex < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    if (nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE) {
                        insertIndex += 1
                    }
                }

                addInstruction(
                    insertIndex,
                    "invoke-static { v$insetsRegister, v$viewRegister }, " +
                        "$EXTENSION_CLASS->stripSystemWindowInsetTop(Landroid/graphics/Rect;Landroid/view/View;)V"
                )
            }
        }

        YtFullscreenStatusBarBackgroundShowFingerprint.clearMatch()
        YtFullscreenStatusBarBackgroundShowFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val lastIndex = match.instructionMatches.last().index
                val viewRegister = getInstruction<FiveRegisterInstruction>(lastIndex).registerC

                var insertIndex = lastIndex + 1
                val instructions = implementation?.instructions?.toList()
                if (instructions != null && insertIndex < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    if (nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE) {
                        insertIndex += 1
                    }
                }

                addInstruction(
                    insertIndex,
                    "invoke-static { v$viewRegister }, " +
                        "$EXTENSION_CLASS->collapseStatusBarBackground(Landroid/view/View;)V"
                )
            }
        }
    }
}

@Suppress("unused")
val transparentStatusBarYouTubePatch = patch(
    name = "Transparent status bar (YouTube)",
    description = "Makes the status bar completely transparent with true edge-to-edge scrolling across all YouTube tabs (Home, Shorts, Subscriptions, You/Library, and sub-pages) while keeping the status bar clock and icons visible.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    finalize {
        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onTransparentStatusBarEnabled(Landroid/app/Activity;)V"
            )
        }

        // Re-apply transparent edge-to-edge status bar whenever switching tabs (Home, Shorts, Subscriptions, You).
        hookPivotBarTabSelectedIfNeeded()

        // Disable YouTube's scrolling status-bar color tint feature flag (45830993).
        YtStatusBarScrollColorFeatureFlagFingerprint.clearMatch()
        runCatching { YtStatusBarScrollColorFeatureFlagFingerprint.matchAll() }
            .getOrNull()
            ?.forEach { match ->
                match.method.insertLiteralOverride(
                    match.instructionMatches.first().index,
                    "$EXTENSION_CLASS->disableStatusBarScrollColor(Z)Z"
                )
            }

        // Keep YouTube's dedicated status-bar overlay view completely transparent whenever shown/recolored.
        YtFullscreenStatusBarBackgroundShowFingerprint.clearMatch()
        YtFullscreenStatusBarBackgroundShowFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val lastIndex = match.instructionMatches.last().index
                val viewRegister = getInstruction<FiveRegisterInstruction>(lastIndex).registerC

                var insertIndex = lastIndex + 1
                val instructions = implementation?.instructions?.toList()
                while (instructions != null && insertIndex < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    if (nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE) {
                        insertIndex += 1
                    } else {
                        break
                    }
                }

                addInstruction(
                    insertIndex,
                    "invoke-static/range { v$viewRegister .. v$viewRegister }, " +
                        "$EXTENSION_CLASS->makeStatusBarBackgroundTransparent(Landroid/view/View;)V"
                )
            }
        }
    }
}
