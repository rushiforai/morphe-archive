package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val APPEND_COMMIT_HELPER = "ramblerEnhancementsAppendCommit"
private const val CHAR_SEQUENCE_TYPE = "Ljava/lang/CharSequence;"

private const val VERSION_NOTE =
    "Verified on Gboard 18.5.4 (current GboardWu target); newer versions are best-effort and unverified."

@Suppress("unused")
val ramblerWaveformAnimationPatch = bytecodePatch(
    name = "Rambler Waveform Animation",
    description = "Replaces Rambler's light bar with animations you can pick and color. $VERSION_NOTE",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerWaveformResourcePatch,
    )

    execute {
        val state = RamblerPatchStateStore.state(this)
        state.selectedFeatures.add(RamblerFeature.WAVEFORM)

        val targets = RamblerDynamicResolver.resolveWaveformTargets(this)
        state.waveformTargets = targets

        val attachImpl = targets.attachMethod.implementation
            ?: throw PatchException("Rambler attach method has no implementation")
        if (attachImpl.registerCount !in 3..16) {
            throw PatchException("Rambler attach register count out of range: ${attachImpl.registerCount}")
        }
        val speechImpl = targets.speechLevelMethod.implementation
            ?: throw PatchException("Rambler speech-level method has no implementation")
        if (speechImpl.registerCount !in 3..16) {
            throw PatchException("Rambler speech-level register count out of range: ${speechImpl.registerCount}")
        }
        val drawImpl = targets.drawMethod.implementation
            ?: throw PatchException("Rambler draw method has no implementation")
        if (drawImpl.registerCount !in 2..16) {
            throw PatchException("Rambler draw register count out of range: ${drawImpl.registerCount}")
        }
        // Gboard Default (Gradient) Listening Bar may rewrite the stock Canvas passes in this same
        // draw(Canvas). That is the fallback path, not a conflict: when maybeDraw returns false we
        // fall through into those passes (gradient) or into Gboard's own paint (no gradient), and
        // when it draws we return before either. Keeping the skip label inside the injected block
        // makes the two patches order-independent.

        targets.attachMethod.addInstructions(
            0,
            "invoke-static {p1, p2}, $WAVEFORM_RUNTIME_TYPE->onAttach(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V",
        )

        targets.speechLevelMethod.addInstructions(
            0,
            "invoke-static {p0, p1, p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V",
        )

        targets.drawMethod.addInstructionsWithLabels(
            0,
            """
            invoke-static {p0, p1}, $WAVEFORM_RUNTIME_TYPE->maybeDraw(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)Z
            move-result v0
            if-eqz v0, :rambler_waveform_stock_draw
            return-void
            :rambler_waveform_stock_draw
            nop
            """.trimIndent(),
        )

        // Android 10-12: Gboard has no light bar below API 33, so host the Hex bar from the
        // controller lifecycle. Every runtime entry point returns at once on API 33+.
        // /range invokes keep this valid for any register count (no scratch register needed).
        targets.legacyStartMethod.addInstructions(
            0,
            "invoke-static {}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onSessionStart()V",
        )
        targets.legacyLevelMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onListeningLevel(Ljava/lang/Object;I)V",
        )
        targets.legacyProcessingMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onProcessing(Ljava/lang/Object;)V",
        )
        listOf(targets.legacyDoneMethod, targets.legacyCloseMethod).forEach { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V",
            )
        }
    }
}

@Suppress("unused")
val ramblerContactNamesPatch = bytecodePatch(
    name = "Rambler Contact Names",
    description = "Helps Rambler spell your contacts' names, if you allow access to contacts. Needs Rambler Personal Dictionary. $VERSION_NOTE",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerPersonalDictionaryResourcePatch,
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerContactNamesResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.CONTACT_NAMES)
    }
}

@Suppress("unused")
val ramblerProductivityToolsPatch = bytecodePatch(
    name = "Rambler Productivity Tools",
    description = "More ways to dictate: hold or swipe the space bar, a toolbar button, pause, translation, shortcuts, sounds, history, find and replace, backup and more. $VERSION_NOTE",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerProductivityToolsResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.PRODUCTIVITY_TOOLS)
    }
}

@Suppress("unused")
val ramblerWritingToolsPatch = bytecodePatch(
    name = "Rambler AI Write & Saved Prompts",
    description = "Save your own AI prompts and use them with one tap. Choose which built-in styles to show, or use your own AI service. $VERSION_NOTE",
    default = true,
) {
    compatibleWith(FORK_COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerWritingToolsResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.WRITING_TOOLS)
    }
}

