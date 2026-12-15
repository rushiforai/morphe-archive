package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private const val APPEND_COMMIT_HELPER = "ramblerEnhancementsAppendCommit"
private const val VERSION_NOTE =
    "Verified on Gboard 18.5.4 (current GboardWu target); newer versions are best-effort and unverified."

private fun MutableMethod.requireRegisterRange(label: String, range: IntRange = 3..16) =
    requireImpl(label).also { impl ->
        if (impl.registerCount !in range) {
            throw PatchException("$label register count out of range: ${impl.registerCount}")
        }
    }

@Suppress("unused")
val ramblerWaveformAnimationPatch = bytecodePatch(
    name = "Rambler Waveform Animation",
    description = "Replaces Gboard Rambler's light bar with Hex by Anomaly's animations. " +
        "Listening (while you speak): Hex Dot Scope (braided dot oscilloscope), Hex Android Wave (7-row scrolling sine wave), or Gboard Default. " +
        "Processing (after you stop speaking while transcribing): Flow, Pulse, or Sweep. " +
        "Includes independent Listening/Processing colors and minimal Hex tuning (Strip trace vs iOS halo, dot spacing, glow, voice response). " +
        "Works alongside upstream GboardWu (requires Advanced Voice Typing in GboardWu). " +
        "Also draws the bar on Android 10-12, where Gboard itself has no Rambler light bar. $VERSION_NOTE",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, ramblerWaveformResourcePatch)

    execute {
        val state = RamblerPatchStateStore.state(this)
        state.selectedFeatures.add(RamblerFeature.WAVEFORM)

        val targets = RamblerDynamicResolver.resolveWaveformTargets(this)
        state.waveformTargets = targets

        targets.attachMethod.requireRegisterRange("Rambler attach method")
        targets.speechLevelMethod.requireRegisterRange("Rambler speech-level method")
        val drawImpl = targets.drawMethod.requireRegisterRange("Rambler draw method")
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
        targets.legacyDoneMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V",
        )
    }
}

@Suppress("unused")
val ramblerCustomInstructionsPatch = ramblerFeaturePatch(
    name = "Rambler Custom Instructions",
    description = "Enables persistent custom style/formatting instructions for Gboard Rambler (credited to nl-morphe-patches) with Per-app custom instructions (named app rules, searchable app picker, and disabled apps) in Gboard Settings -> Voice typing -> Rambler voice typing and Rambler Enhancements. $VERSION_NOTE",
    feature = RamblerFeature.CUSTOM_INSTRUCTIONS,
    ramblerCustomInstructionsResourcePatch,
)

@Suppress("unused")
val ramblerPersonalDictionaryPatch = ramblerFeaturePatch(
    name = "Rambler Personal Dictionary",
    description = "Enables Gboard Rambler's UserFeatureCache MUSE_STATS personal voice dictionary (credited to nl-morphe-patches) with a live Use dictionary words toggle plus add, import/export (.txt), remove, and clear controls. $VERSION_NOTE",
    feature = RamblerFeature.PERSONAL_DICTIONARY,
    ramblerPersonalDictionaryResourcePatch,
)

@Suppress("unused")
val ramblerContactNamesPatch = ramblerFeaturePatch(
    name = "Rambler Contact Names",
    description = "Seeds up to 100 phone contact names into Rambler's MUSE_STATS voice dictionary (credited to nl-morphe-patches) when Contacts permission is granted, plus manual sync and reset controls. $VERSION_NOTE",
    feature = RamblerFeature.CONTACT_NAMES,
    ramblerPersonalDictionaryPatch,
    ramblerContactNamesResourcePatch,
)

@Suppress("unused")
val ramblerCursorEditingPatch = bytecodePatch(
    name = "Rambler Cursor-Aware Editing",
    description = "Enables cursor-aware editing, selected-text-only spoken edits, optional post-edit reselection (off by default, credited to nl-morphe-patches), and a live Append-only dictation toggle with clean cursor-boundary spacing. $VERSION_NOTE",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, ramblerCursorEditingResourcePatch)

    execute {
        val state = RamblerPatchStateStore.state(this)
        state.selectedFeatures.add(RamblerFeature.CURSOR_EDITING)

        val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
            .also { state.agenticTargets = it }
        val spacing = state.appendSpacingTargets
            ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, agentic.extensionClass)
                .also { state.appendSpacingTargets = it }

        spacing.extensionClass.addHelperMethodIfMissing(
            name = APPEND_COMMIT_HELPER,
            parameterTypes = listOf(spacing.pcnType, TYPE_CHAR_SEQUENCE),
            returnType = "Z",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            registerCount = 8,
            body = """
                :start
                invoke-static {}, $FLAG_RUNTIME_TYPE->isAppendOnlyEnabled()Z
                move-result v0
                if-eqz v0, :commit
                const/4 v0, 0x1
                const/4 v1, 0x0
                invoke-interface {p0, v0, v0, v1}, ${spacing.pcnType}->${spacing.surroundingMethodName}(III)${spacing.pdxType}
                move-result-object v2
                if-eqz v2, :commit
                invoke-virtual {v2}, ${spacing.pdxType}->${spacing.beforeCursorMethodName}()$TYPE_CHAR_SEQUENCE
                move-result-object v3
                invoke-virtual {v2}, ${spacing.pdxType}->${spacing.afterCursorMethodName}()$TYPE_CHAR_SEQUENCE
                move-result-object v4
                invoke-static {v3, v4, p1}, $FLAG_RUNTIME_TYPE->adjustAppendSpacing($TYPE_CHAR_SEQUENCE$TYPE_CHAR_SEQUENCE$TYPE_CHAR_SEQUENCE)$TYPE_CHAR_SEQUENCE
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
                invoke-interface {p0, v0, v0, p1}, ${spacing.pcnType}->${spacing.commitMethodName}(II$TYPE_CHAR_SEQUENCE)Z
                move-result v0
                return v0
            """.trimIndent(),
        )

        spacing.targetMethod.replaceInstruction(
            spacing.callIndex,
            "invoke-static {v${spacing.pcnRegister}, v${spacing.textRegister}}, " +
                "${spacing.extensionClass.type}->$APPEND_COMMIT_HELPER(${spacing.pcnType}$TYPE_CHAR_SEQUENCE)Z",
        )
    }
}

@Suppress("unused")
val ramblerAppContextPatch = ramblerFeaturePatch(
    name = "Rambler App Context",
    description = "Enables sharing the active app name, input type, and field hint with Gboard Rambler (credited to nl-morphe-patches) with a live toggle in Rambler Enhancements. $VERSION_NOTE",
    feature = RamblerFeature.APP_CONTEXT,
    ramblerAppContextResourcePatch,
)

@Suppress("unused")
val ramblerProductivityToolsPatch = ramblerFeaturePatch(
    name = "Rambler Productivity Tools",
    description = "Adds Smart Search Bars (auto-strip trailing period + opt-in per-app Auto-Search on commit for Search & browser address bars), Long-press Spacebar for Rambler (Smart Hybrid / Hold-to-Talk / Toggle modes), opt-in Dictation Haptics, Auto-Learn From Fixes (Beta), a draggable Rambler toolbar quick-access button, 1-Tap Fix & Learn from Dictation History, private On-Device Dictation Stats (words, sessions, avg WPM, cloud latency, time saved vs typing), opt-in hands-free Voice Send & Search suffixes, deterministic Voice Snippets, post-dictation Find & Replace (plain or regex, global or per-app), Strip Trailing Period, private Local Dictation History (last 50 entries), Auto Parallel Retry on flaky networks, configurable Longer Dictation Sessions, and one-tap JSON Settings Backup & Restore. $VERSION_NOTE",
    feature = RamblerFeature.PRODUCTIVITY_TOOLS,
    ramblerProductivityToolsResourcePatch,
)
