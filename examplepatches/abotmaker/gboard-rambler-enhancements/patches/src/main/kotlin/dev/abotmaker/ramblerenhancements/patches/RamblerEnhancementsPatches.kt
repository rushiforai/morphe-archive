package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private const val APPEND_COMMIT_HELPER = "ramblerEnhancementsAppendCommit"
private const val CHAR_SEQUENCE_TYPE = "Ljava/lang/CharSequence;"

@Suppress("unused")
val ramblerWaveformAnimationPatch = bytecodePatch(
    name = "Rambler Waveform Animation",
    description = "Replaces Rambler's light bar with animations you can pick and color.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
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
        val firstDrawInstruction = drawImpl.instructions.firstOrNull()
            ?: throw PatchException("Rambler draw method has no instructions")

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
            """.trimIndent(),
            ExternalLabel("rambler_waveform_stock_draw", firstDrawInstruction),
        )
    }
}

@Suppress("unused")
val ramblerCustomInstructionsPatch = bytecodePatch(
    name = "Rambler Custom Instructions",
    description = "Tell Rambler how to write: for all apps, one app or one keyboard language.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerCustomInstructionsResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.CUSTOM_INSTRUCTIONS)
    }
}

@Suppress("unused")
val ramblerPersonalDictionaryPatch = bytecodePatch(
    name = "Rambler Personal Dictionary",
    description = "Teach Rambler names and words it gets wrong. You can import and export them as a text file.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerPersonalDictionaryResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.PERSONAL_DICTIONARY)
    }
}

@Suppress("unused")
val ramblerContactNamesPatch = bytecodePatch(
    name = "Rambler Contact Names",
    description = "Helps Rambler spell your contacts' names, if you allow access to contacts. Needs Rambler Personal Dictionary.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerPersonalDictionaryPatch,
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerContactNamesResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.CONTACT_NAMES)
    }
}

@Suppress("unused")
val ramblerCursorEditingPatch = bytecodePatch(
    name = "Rambler Cursor-Aware Editing",
    description = "Change only the text you selected by voice, or only add new words. Undo can bring back everything you said.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerCursorEditingResourcePatch,
    )

    execute {
        val state = RamblerPatchStateStore.state(this)
        state.selectedFeatures.add(RamblerFeature.CURSOR_EDITING)

        val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
            .also { state.agenticTargets = it }
        val spacing = state.appendSpacingTargets
            ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, agentic.extensionClass)
                .also { state.appendSpacingTargets = it }

        val helperBody = """
            :start
            invoke-static {}, $FLAG_RUNTIME_TYPE->isAppendOnlyEnabled()Z
            move-result v0
            if-eqz v0, :commit
            const/4 v0, 0x1
            const/4 v1, 0x0
            invoke-interface {p0, v0, v0, v1}, ${spacing.pcnType}->${spacing.surroundingMethodName}(III)${spacing.pdxType}
            move-result-object v2
            if-eqz v2, :commit
            invoke-virtual {v2}, ${spacing.pdxType}->${spacing.beforeCursorMethodName}()$CHAR_SEQUENCE_TYPE
            move-result-object v3
            invoke-virtual {v2}, ${spacing.pdxType}->${spacing.afterCursorMethodName}()$CHAR_SEQUENCE_TYPE
            move-result-object v4
            invoke-static {v3, v4, p1}, $FLAG_RUNTIME_TYPE->adjustAppendSpacing($CHAR_SEQUENCE_TYPE$CHAR_SEQUENCE_TYPE$CHAR_SEQUENCE_TYPE)$CHAR_SEQUENCE_TYPE
            move-result-object v5
            if-eqz v5, :commit
            move-object p1, v5
            :end
            .catch Ljava/lang/Throwable; {:start .. :end} :failed
            goto :commit
            :failed
            move-exception v0
            :commit
            const/4 v0, 0x0
            invoke-interface {p0, v0, v0, p1}, ${spacing.pcnType}->${spacing.commitMethodName}(II$CHAR_SEQUENCE_TYPE)Z
            move-result v0
            return v0
        """.trimIndent()

        spacing.extensionClass.addHelperMethodIfMissing(
            name = APPEND_COMMIT_HELPER,
            parameterTypes = listOf(spacing.pcnType, CHAR_SEQUENCE_TYPE),
            returnType = "Z",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 8,
            body = helperBody,
        )

        spacing.targetMethod.replaceInstruction(
            spacing.callIndex,
            "invoke-static {v${spacing.pcnRegister}, v${spacing.textRegister}}, " +
                "${spacing.extensionClass.type}->$APPEND_COMMIT_HELPER(${spacing.pcnType}$CHAR_SEQUENCE_TYPE)Z",
        )
    }
}

@Suppress("unused")
val ramblerAppContextPatch = bytecodePatch(
    name = "Rambler App Context",
    description = "Tells Rambler which app and type of text box you're in, so the tone fits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerAppContextResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.APP_CONTEXT)
    }
}

@Suppress("unused")
val ramblerProductivityToolsPatch = bytecodePatch(
    name = "Rambler Productivity Tools",
    description = "More ways to dictate: hold or swipe the space bar, pause, live preview, minimize button, translation, shortcuts, sounds, history, backup and more.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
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
    description = "Save your own AI prompts and use them with one tap. Choose which built-in styles to show, or use your own AI service.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(
        ramblerSharedExtensionPatch,
        ramblerSharedSettingsResourcePatch,
        ramblerWritingToolsResourcePatch,
    )

    execute {
        RamblerPatchStateStore.state(this).selectedFeatures.add(RamblerFeature.WRITING_TOOLS)
    }
}
