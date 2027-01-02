package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
internal const val VERIFIED_GBOARD_VERSION = "18.8.3.1022711984-release-arm64-v8a"
internal const val LEGACY_GBOARD_VERSION = "18.5.4.993608717-release-arm64-v8a"
internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(
            version = VERIFIED_GBOARD_VERSION,
            isExperimental = false,
            description = "Recommended. Works on its own or together with GboardWu 5.0+.",
        ),
        AppTarget(
            version = LEGACY_GBOARD_VERSION,
            isExperimental = false,
            description = "Older version, only together with GboardWu 4.7.x.",
        ),
    ),
)
internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
internal const val OPEN_SETTINGS_ACTION = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"
internal const val SETTINGS_ACTIVITY_CLASS =
    "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
internal const val DYNAMIC_CONFIG_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerDynamicConfig;"
internal const val FLAG_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;"
internal const val CONTACTS_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerContactsRuntime;"
internal const val WAVEFORM_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;"
internal const val PREF_LAUNCHER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPreferenceLauncher;"
internal const val CUSTOM_INSTR_RULES_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerCustomInstructionRules;"
internal const val TEXT_PIPELINE_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerTextPipeline;"
internal const val DICTATION_STATS_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerDictationStats;"
internal const val DICTATION_SOUNDS_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerDictationSounds;"
internal const val TOOLBAR_ACCESS_POINT_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerToolbarAccessPoint;"
internal const val MIC_ICON_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerMicIcon;"
internal const val SPACEBAR_TRIGGER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerSpacebarTrigger;"
internal const val LEARNED_FIXES_TRACKER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerLearnedFixesTracker;"
internal const val PATCHES_HOST_BRIDGE_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPatchesHostBridge;"
internal const val WIDGET_THEME_HELPER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerWidgetThemeHelper;"
internal const val CLOSE_BUTTON_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerCloseButton;"
internal const val PAUSE_BUTTON_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPauseButton;"
internal const val POST_DICTATION_BYOK_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPostDictationByok;"
internal const val GITHUB_ISSUES_URL =
    "https://github.com/abotmaker/gboard-rambler-enhancements/issues"
internal const val X_PROFILE_URL = "https://x.com/akhileshutup"

internal enum class RamblerFeature {
    WAVEFORM,
    CUSTOM_INSTRUCTIONS,
    PERSONAL_DICTIONARY,
    CONTACT_NAMES,
    CURSOR_EDITING,
    APP_CONTEXT,
    PRODUCTIVITY_TOOLS,
    WRITING_TOOLS,
    LOCAL_TINYASR,
}

internal class RamblerPatchRunState {
    val selectedFeatures = linkedSetOf<RamblerFeature>()
    var flagTargets: FlagTargets? = null
    var agenticTargets: AgenticExtensionTargets? = null
    var appendSpacingTargets: AppendSpacingTargets? = null
    var waveformTargets: WaveformTargets? = null
    var museStatsTargets: MuseStatsTargets? = null
    var prefsTargets: PrefsTargets? = null
    var prefLaunchTargets: PreferenceLaunchTargets? = null
    var sessionBundleTargets: SessionBundleTargets? = null
    var minimizeKeyboardButtonHooked: Boolean = false
    var minimizeMotionHooked: Boolean = false
    var rotationGraceHooked: Boolean = false
    var livePreviewHooked: Boolean = false
    var collapsedWidgetThemeTargets: CollapsedWidgetThemeTargets? = null
    var activateHookTargets: ActivateHookTargets? = null
    var commitPipelineTargets: CommitPipelineTargets? = null
    var voiceLifecycleTargets: VoiceLifecycleTargets? = null
    var learnedFixesTargets: LearnedFixesTargets? = null
    var accessPointTargets: AccessPointTargets? = null
    var spacebarTriggerTargets: SpacebarTriggerTargets? = null
    var pauseResumeHooked: Boolean = false
    var accessoryModeTargets: AccessoryModeTargets? = null
    var imeLifecycleTargets: ImeLifecycleTargets? = null
    var voiceSettingsVisibilityTargets: VoiceSettingsVisibilityTargets? = null
    var appStartupTargets: AppStartupTargets? = null
    var writingToolsTargets: WritingToolsTargets? = null
    var agenticCtorHooked: Boolean = false
    var localMicButtonHooked: Boolean = false
    var micIconTargets: MicIconTargets? = null
    var voiceKeyboardHooked: Boolean = false
    var voiceKeyboardLaunchHooked: Boolean = false
    var basePack: RamblerBasePack = RamblerBasePack.NONE
}

internal object RamblerPatchStateStore {
    private val byContext = WeakHashMap<BytecodePatchContext, RamblerPatchRunState>()

    @Synchronized
    fun state(context: BytecodePatchContext): RamblerPatchRunState =
        byContext.getOrPut(context) { RamblerPatchRunState() }

    @Synchronized
    fun take(context: BytecodePatchContext): RamblerPatchRunState? =
        byContext.remove(context)
}

internal val ramblerSharedExtensionPatch = bytecodePatch(
    description = "Attach Rambler Enhancements runtime extension and wire dynamically fingerprinted bindings.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    extendWith("extensions/rambler-enhancements.rve")

    execute { }

    finalize {
        val state = RamblerPatchStateStore.take(this) ?: return@finalize
        if (state.selectedFeatures.isEmpty()) return@finalize

        // Without GboardWu, turning Rambler on needs the flag and preference hooks no matter which
        // patches were picked. With it, the extension only uses them when these patches also set
        // the app name and ID, see RamblerBaseFeatures.
        val basePack = ramblerBasePack(this)
        state.basePack = basePack
        val standalone = basePack == RamblerBasePack.STANDALONE ||
            basePack == RamblerBasePack.GBOARDWU &&
            RamblerStandaloneState.of(packageMetadata).appNameAndIdSelected

        val needsFlags = standalone || state.selectedFeatures.any {
            it == RamblerFeature.CUSTOM_INSTRUCTIONS ||
                it == RamblerFeature.PERSONAL_DICTIONARY ||
                it == RamblerFeature.CURSOR_EDITING ||
                it == RamblerFeature.APP_CONTEXT ||
                it == RamblerFeature.PRODUCTIVITY_TOOLS ||
                it == RamblerFeature.WRITING_TOOLS
        }

        if (needsFlags) {
            val flags = state.flagTargets ?: RamblerDynamicResolver.resolveFlagTargets(this).also {
                state.flagTargets = it
            }
            installConflictFreeFlagHook(flags)
        }
        if (standalone && RamblerFeature.WRITING_TOOLS in state.selectedFeatures) {
            installRewriteHandlerHook(this)
        }

        val needsAgenticCtorHook =
            RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures ||
                RamblerFeature.CONTACT_NAMES in state.selectedFeatures ||
                RamblerFeature.CURSOR_EDITING in state.selectedFeatures ||
                RamblerFeature.APP_CONTEXT in state.selectedFeatures ||
                RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures
        if (needsAgenticCtorHook && !state.agenticCtorHooked) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            installAgenticCtorStartupHook(agentic)
            state.agenticCtorHooked = true
        }

        if (RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            if (state.museStatsTargets == null) {
                state.museStatsTargets = RamblerDynamicResolver.resolveMuseStatsTargets(
                    this,
                    agentic.contextConstructor,
                )
            }
        }

        val needsPrefs = standalone ||
            RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures ||
            RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures ||
            RamblerFeature.CURSOR_EDITING in state.selectedFeatures ||
            RamblerFeature.APP_CONTEXT in state.selectedFeatures ||
            RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
            RamblerFeature.WRITING_TOOLS in state.selectedFeatures
        if (needsPrefs) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            if (state.prefsTargets == null) {
                state.prefsTargets = RamblerDynamicResolver.resolvePrefsTargets(
                    this,
                    agentic.extensionClass,
                )
            }
        }

        if (RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val sessionBundle = RamblerDynamicResolver.resolveSessionBundleTargets(agentic.extensionClass)
            state.sessionBundleTargets = sessionBundle
            installPerAppCustomInstructionHook(sessionBundle)
        }

        val needsActivateHook =
            RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures ||
                RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures
        if (needsActivateHook) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val activateTargets = RamblerDynamicResolver.resolveActivateHookTargets(agentic.extensionClass)
            state.activateHookTargets = activateTargets
            installExtensionActivateHook(activateTargets)
        }

        if (RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val spacing = state.appendSpacingTargets
                ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, agentic.extensionClass)
                    .also { state.appendSpacingTargets = it }
            val pipelineTargets = RamblerDynamicResolver.resolveCommitPipelineTargets(this, spacing)
            state.commitPipelineTargets = pipelineTargets
            installCommitPipelineHook(pipelineTargets)
            val lifecycleTargets = RamblerDynamicResolver.resolveVoiceLifecycleTargets(
                this,
                agentic.extensionClass,
            )
            state.voiceLifecycleTargets = lifecycleTargets
            installVoiceLifecycleStatsHooks(lifecycleTargets)
            val learnedTargets = RamblerDynamicResolver.resolveLearnedFixesTargets(
                this,
                agentic.extensionClass,
            )
            state.learnedFixesTargets = learnedTargets
            installLearnedFixesHooks(learnedTargets)
            state.rotationGraceHooked = installRamblerRotationHooks(this, agentic.extensionClass)
            state.livePreviewHooked = runCatching {
                installRamblerLivePreviewHooks(this, agentic.extensionClass, lifecycleTargets)
            }.onFailure { err ->
                System.err.println("[RamblerLivePreview] Hook failed: $err")
                err.printStackTrace(System.err)
            }.getOrElse { false }
            val minimizeTargets = RamblerDynamicResolver.resolveRamblerMinimizeButtonTargets(this)
            if (minimizeTargets != null) {
                installRamblerMinimizeButtonHooks(minimizeTargets)
                state.minimizeKeyboardButtonHooked = true
                val collapsedThemeTargets =
                    RamblerDynamicResolver.resolveCollapsedWidgetThemeTargets(this)
                if (collapsedThemeTargets != null) {
                    state.collapsedWidgetThemeTargets = collapsedThemeTargets
                    installCollapsedWidgetThemeHook(collapsedThemeTargets)
                }
                state.minimizeMotionHooked = runCatching {
                    installMinimizeMotionHooks(this)
                }.onFailure { err ->
                    System.err.println("[RamblerMinimizeMotion] Hook failed: $err")
                }.getOrElse { false }
            }
        }

        // Offline dictation also needs to know when the keyboard closes, to stop listening.
        if (RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
            RamblerFeature.LOCAL_TINYASR in state.selectedFeatures
        ) {
            RamblerDynamicResolver.resolveImeLifecycleTargets(this)?.let { ime ->
                state.imeLifecycleTargets = ime
                installImeLifecycleHooks(ime)
            }
        }

        if (RamblerFeature.WRITING_TOOLS in state.selectedFeatures) {
            state.writingToolsTargets = installWritingToolsHooks(this)
        }

        val prefLaunch = RamblerDynamicResolver.resolvePreferenceLaunchTargets(this)
        state.prefLaunchTargets = prefLaunch
        installExplicitPreferenceLaunchHook(prefLaunch)

        val voiceVisibility = RamblerDynamicResolver.resolveVoiceSettingsVisibilityTargets(this)
        if (voiceVisibility != null) {
            state.voiceSettingsVisibilityTargets = voiceVisibility
            installVoiceSettingsVisibilityHooks(voiceVisibility)
        }

        val appStartup = RamblerDynamicResolver.resolveAppStartupTargets(this)
        if (appStartup != null) {
            state.appStartupTargets = appStartup
            installAppStartupHook(appStartup)
        }

        val apTargets = RamblerDynamicResolver.resolveAccessPointTargets(this)
        if (apTargets != null) {
            state.accessPointTargets = apTargets
            installToolbarAccessPointHooks(apTargets)
        }

        val agenticForSpacebar = state.agenticTargets
            ?: runCatching { RamblerDynamicResolver.resolveAgenticExtension(this) }.getOrNull()
                ?.also { state.agenticTargets = it }
        if (agenticForSpacebar != null) {
            val spacebarTargets = RamblerDynamicResolver.resolveSpacebarTriggerTargets(
                this,
                agenticForSpacebar.extensionClass,
            )
            if (spacebarTargets != null) {
                state.spacebarTriggerTargets = spacebarTargets
                val closeButton = if (state.minimizeKeyboardButtonHooked &&
                    spacebarTargets.softKeyboardDispatchTouchMethod?.implementation != null
                ) RamblerDynamicResolver.resolveRamblerCloseButtonTargets(this) else null
                closeButton?.let(::installRamblerCloseButtonHooks)
                state.pauseResumeHooked =
                    state.rotationGraceHooked && closeButton?.rightAnchorIdGetter != null
                installSpacebarTriggerHooks(agenticForSpacebar, spacebarTargets, closeButton != null)
                if (RamblerFeature.LOCAL_TINYASR in state.selectedFeatures) {
                    state.localMicButtonHooked =
                        installLocalMicButtonHook(agenticForSpacebar.extensionClass, spacebarTargets)
                    if (state.localMicButtonHooked) {
                        state.micIconTargets = RamblerDynamicResolver.resolveMicIconTargets(this)
                            ?.also { micTargets ->
                                installMicIconHook(micTargets)
                                installKeyboardViewHolderMicSwipeHook(this)
                            }
                        if (state.micIconTargets == null) {
                            System.err.println("[RamblerMicIcon] Hook skipped: mic button not found")
                        }
                    }
                }
            }
        }

        if (RamblerFeature.LOCAL_TINYASR in state.selectedFeatures) {
            val voiceKeyboard = RamblerDynamicResolver.resolveVoiceKeyboardTargets(this)
            voiceKeyboard?.let(::installVoiceKeyboardHook)
            state.voiceKeyboardHooked = voiceKeyboard != null
            val launches = RamblerDynamicResolver.resolveVoiceKeyboardLaunches(this)
            launches.forEach(::installVoiceKeyboardLaunchHook)
            state.voiceKeyboardLaunchHooked = launches.isNotEmpty()
            if (voiceKeyboard == null || launches.isEmpty()) {
                System.err.println(
                    "[RamblerVoiceKeyboard] Hook skipped: start=${voiceKeyboard != null} " +
                        "launches=${launches.size}",
                )
            }
        }

        if (state.pauseResumeHooked || state.minimizeKeyboardButtonHooked) {
            state.accessoryModeTargets = RamblerDynamicResolver.resolveAccessoryModeTargets(this)
        }

        rewriteDynamicConfigClinit(state)
    }
}

internal fun installImeLifecycleHooks(targets: ImeLifecycleTargets) {
    // Use invoke-static/range because GoogleInputMethodService.onStartInputView exceeds 16 regs.
    targets.onStartInputViewMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $POST_DICTATION_BYOK_TYPE->onImeStartInputView(Landroid/inputmethodservice/InputMethodService;Landroid/view/inputmethod/EditorInfo;)V",
    )
    val onFinish = targets.onFinishInputViewMethod
    if (onFinish?.implementation != null) {
        onFinish.addInstructions(
            0,
            "invoke-static {}, $POST_DICTATION_BYOK_TYPE->onImeFinishInputView()V",
        )
    }
}

internal fun installExtensionActivateHook(targets: ActivateHookTargets) {
    // Use invoke-static/range so methods with >16 registers (e.g. fhv.I / kov.L) verify cleanly.
    targets.activateMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $TEXT_PIPELINE_TYPE->onExtensionActivate(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V",
    )
}

internal fun installCommitPipelineHook(targets: CommitPipelineTargets) {
    val pcnReg = targets.pcnRegister
    val textReg = targets.textRegister
    targets.targetMethod.addInstructions(
        targets.insertIndex,
        // A range call reaches any register, and this one is usually above v15.
        targets.appendedRegister?.let {
            "invoke-static/range {v$it .. v$it}, $TEXT_PIPELINE_TYPE->noteCommitKind(I)V\n"
        }.orEmpty() +
        """
        invoke-static {v$pcnReg, v$textReg}, $TEXT_PIPELINE_TYPE->processCommitText(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v$textReg
        """.trimIndent(),
    )
}

internal fun installVoiceLifecycleStatsHooks(targets: VoiceLifecycleTargets) {
    targets.onVoiceStartMethod.addInstructions(
        0,
        "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStart()V",
    )
    targets.onListeningStopMethod.addInstructions(
        0,
        "invoke-static {}, $DICTATION_STATS_TYPE->onListeningStop()V",
    )

    // Optional session-end hook (onVoiceStop): runs only on active sessions and flags auto-retry.
    val onVoiceStop = targets.onVoiceStopMethod
    val onVoiceStopInsns = onVoiceStop?.implementation?.instructions
    if (onVoiceStop != null && onVoiceStopInsns != null) {
        val voiceStopEdits = mutableListOf<Pair<Int, String>>()
        val activeIdx = targets.onVoiceStopActiveStringIndex
        if (activeIdx != null && activeIdx + 1 <= onVoiceStopInsns.size) {
            voiceStopEdits += (activeIdx + 1) to "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStop()V"
        }
        val autoRetryIdx = targets.onVoiceStopAutoRetryStringIndex
        if (autoRetryIdx != null && autoRetryIdx + 1 <= onVoiceStopInsns.size) {
            voiceStopEdits += (autoRetryIdx + 1) to "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorPendingRetry()V"
        }
        for ((insertIdx, smali) in voiceStopEdits.sortedByDescending { it.first }) {
            onVoiceStop.addInstructions(insertIdx, smali)
        }
    }

    // Optional error hook (onVoiceError): distinguishes real failures / empty results from
    // inactive early returns and silent auto-retries, even when R8 merges return-void blocks.
    val onVoiceError = targets.onVoiceErrorMethod
    val onVoiceErrorInsns = onVoiceError?.implementation?.instructions
    if (onVoiceError != null && onVoiceErrorInsns != null) {
        val returnIndices = onVoiceErrorInsns.indices.filter {
            onVoiceErrorInsns[it].opcode == Opcode.RETURN_VOID
        }
        if (returnIndices.isNotEmpty()) {
            data class ErrorEdit(val index: Int, val replaceReturn: Boolean, val smali: String)
            val edits = mutableListOf<ErrorEdit>()
            // The only parameter is Gboard's reason for the error (an enum), used in problem reports.
            val hasReason = !AccessFlags.STATIC.isSet(onVoiceError.accessFlags) &&
                onVoiceError.parameterTypes.singleOrNull()?.startsWith("L") == true
            edits += ErrorEdit(
                0,
                false,
                if (hasReason) {
                    "invoke-static/range {p1 .. p1}, $DICTATION_STATS_TYPE->onVoiceErrorBegin(Ljava/lang/Object;)V"
                } else {
                    "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorBegin()V"
                },
            )
            val inactiveIdx = targets.onVoiceErrorInactiveStringIndex
            if (inactiveIdx != null && inactiveIdx + 1 <= onVoiceErrorInsns.size) {
                edits += ErrorEdit(
                    inactiveIdx + 1,
                    false,
                    "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorInactive()V",
                )
            }
            val pendingRetryIdx = targets.onVoiceErrorPendingRetryStringIndex
            if (pendingRetryIdx != null && pendingRetryIdx + 1 <= onVoiceErrorInsns.size) {
                edits += ErrorEdit(
                    pendingRetryIdx + 1,
                    false,
                    "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorPendingRetry()V",
                )
            }
            for (retIdx in returnIndices) {
                edits += ErrorEdit(
                    retIdx,
                    true,
                    "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorFinished()V",
                )
            }
            // When a string-insert (index = strIdx + 1) ties with a return-void at that exact
            // index, replace the return-void first so the subsequent addInstructions(index, ...)
            // lands strictly BEFORE onVoiceErrorFinished() and the return-void.
            for (edit in edits.sortedWith(
                compareByDescending<ErrorEdit> { it.index }.thenByDescending { it.replaceReturn },
            )) {
                if (edit.replaceReturn) {
                    onVoiceError.replaceInstruction(edit.index, edit.smali)
                    onVoiceError.addInstructions(edit.index + 1, "return-void")
                } else {
                    onVoiceError.addInstructions(edit.index, edit.smali)
                }
            }
        }
    }

    // Optional abort hook (abortVoiceSession): fires only inside the active-session branch
    // ("Aborting Jetson session.") so idle cleanup calls never emit a Cancel cue.
    val abortMethod = targets.abortVoiceSessionMethod
    val abortIdx = targets.abortVoiceSessionActiveStringIndex
    val abortInsns = abortMethod?.implementation?.instructions
    if (abortMethod != null && abortIdx != null && abortInsns != null && abortIdx + 1 <= abortInsns.size) {
        abortMethod.addInstructions(
            abortIdx + 1,
            "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceAbort()V",
        )
    }

    // Optional stock chime suppression (VoiceSoundManager.playSound(int)): returns early when
    // custom Dictation Sounds are enabled so Gboard's built-in mic start/end beep doesn't overlap.
    val soundPlayMethod = targets.voiceSoundManagerPlayMethod
    val soundPlayImpl = soundPlayMethod?.implementation
    if (soundPlayMethod != null && soundPlayImpl != null && soundPlayImpl.registerCount >= 3) {
        soundPlayMethod.addInstructions(
            0,
            """
            invoke-static {}, $DICTATION_SOUNDS_TYPE->shouldSuppressStockVoiceSound()Z
            move-result v0
            if-eqz v0, :rambler_allow_stock_sound
            return-void
            :rambler_allow_stock_sound
            nop
            """.trimIndent(),
        )
    }
}

internal fun installLearnedFixesHooks(targets: LearnedFixesTargets) {
    val ctxChanged = targets.onAppInputContextChangedMethod
    val ctxImpl = ctxChanged?.implementation
    if (ctxChanged != null && ctxImpl != null) {
        val invoke = if (ctxImpl.registerCount <= 16) {
            "invoke-static {p1}, $LEARNED_FIXES_TRACKER_TYPE->onAppInputContextChanged(Ljava/lang/Object;)V"
        } else {
            "invoke-static/range {p1 .. p1}, $LEARNED_FIXES_TRACKER_TYPE->onAppInputContextChanged(Ljava/lang/Object;)V"
        }
        ctxChanged.addInstructions(0, invoke)
    }
    val onDeactivate = targets.onDeactivateMethod
    if (onDeactivate?.implementation != null) {
        onDeactivate.addInstructions(
            0,
            "invoke-static {}, $LEARNED_FIXES_TRACKER_TYPE->onExtensionDeactivate()V",
        )
    }
}

internal fun installToolbarAccessPointHooks(targets: AccessPointTargets) {
    val orderMethod = targets.orderFactoryMethod
    val orderImpl = orderMethod.implementation
        ?: throw PatchException("AccessPoint order factory has no implementation")
    val localRegs = orderImpl.registerCount - 5
    check(localRegs >= 2) {
        "AccessPoint order factory needs >= 2 local registers, found $localRegs"
    }
    orderMethod.addInstructions(
        0,
        """
        move-object/from16 v0, p0
        move-object/from16 v1, p3
        invoke-static {v0, v1}, $TOOLBAR_ACCESS_POINT_TYPE->includeOrderCatalog(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v0
        move-object/from16 p3, v0
        check-cast p3, ${targets.immutableSetType}
        """.trimIndent(),
    )

    val ctor = targets.controllerConstructor
    val ctorInsns = ctor.implementation?.instructions
        ?: throw PatchException("AccessPoint controller constructor has no implementation")
    val returnIndices = ctorInsns.indices.filter { ctorInsns[it].opcode == Opcode.RETURN_VOID }
    check(returnIndices.isNotEmpty()) {
        "AccessPoint controller constructor has no return-void"
    }
    for (retIdx in returnIndices.asReversed()) {
        ctor.replaceInstruction(
            retIdx,
            "invoke-static/range {p0 .. p1}, $TOOLBAR_ACCESS_POINT_TYPE->afterControllerCreated(Ljava/lang/Object;Landroid/content/Context;)V",
        )
        ctor.addInstructions(retIdx + 1, "return-void")
    }

    targets.placement?.let { placement ->
        placement.showMethod.addInstructions(
            placement.showHookIndex,
            "invoke-static {p0, v${placement.showCountRegister}}, " +
                "$TOOLBAR_ACCESS_POINT_TYPE->onToolbarShown(Ljava/lang/Object;I)V",
        )
    }
}

internal fun installPerAppCustomInstructionHook(targets: SessionBundleTargets) {
    // Replace each `return-object vX` IN PLACE so any branch targeting that return's label
    // (for example `if-eqz v4, :return_bundle` when App context is off and Default prompt is empty)
    // lands on `applyPerAppCustomInstruction(vX)` before returning, then append `return-object vX`
    // immediately after it. Iterating in reverse keeps earlier indices and index 0 stable.
    for ((retIndex, bundleReg) in targets.returnIndicesAndRegisters.asReversed()) {
        targets.bundleMethod.replaceInstruction(
            retIndex,
            "invoke-static {v$bundleReg}, $CUSTOM_INSTR_RULES_TYPE->applyPerAppCustomInstruction(Landroid/os/Bundle;)V",
        )
        targets.bundleMethod.addInstructions(
            retIndex + 1,
            "return-object v$bundleReg",
        )
    }
    targets.bundleMethod.addInstructions(
        0,
        "invoke-static {p0}, $CUSTOM_INSTR_RULES_TYPE->captureSessionContext(Ljava/lang/Object;)V",
    )
}

private fun installExplicitPreferenceLaunchHook(targets: PreferenceLaunchTargets) {
    val impl = targets.performClickMethod.implementation
        ?: throw PatchException("Preference.performClick has no implementation")
    if (impl.registerCount !in 2..16) {
        throw PatchException(
            "Preference.performClick register count out of range: ${impl.registerCount}",
        )
    }
    val firstInsn = impl.instructions.firstOrNull()
        ?: throw PatchException("Preference.performClick has no instructions")
    targets.performClickMethod.addInstructionsWithLabels(
        0,
        """
        invoke-static {p0}, $PREF_LAUNCHER_TYPE->maybeLaunch(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :rambler_stock_pref_click
        return-void
        """.trimIndent(),
        ExternalLabel("rambler_stock_pref_click", firstInsn),
    )
}

internal fun installVoiceSettingsVisibilityHooks(targets: VoiceSettingsVisibilityTargets) {
    val owner = targets.voiceSettingsClass

    // 1. Wrap VoiceSettingsFragment.aE(Z, qvt, CustomSelector, CustomSelector)V with a branchless
    //    4-register wrapper so p0 (boolean ramblerSelected) is never clobbered by R8's in-place
    //    xor-int/lit8 on p0, and works cleanly regardless of patch order with GboardWu.
    val selectorMethod = targets.selectorUpdateMethod
    val selectorImpl = selectorMethod?.implementation
    val selectorHelperName = "morpheRamblerEnhStockSelectorUpdate"
    if (selectorMethod != null && selectorImpl != null &&
        owner.methods.none { it.name == selectorHelperName }
    ) {
        val originalName = selectorMethod.name
        val originalAccess = selectorMethod.accessFlags
        val originalAnnotations = selectorMethod.annotations
        val originalHiddenApi = selectorMethod.hiddenApiRestrictions
        val paramTypes = selectorMethod.parameterTypes.map { it.toString() }
        val immutableParams = paramTypes.map { ImmutableMethodParameter(it, emptySet(), null) }
        val paramDesc = paramTypes.joinToString("")

        owner.methods.remove(selectorMethod)

        val renamedStock = ImmutableMethod(
            owner.type,
            selectorHelperName,
            immutableParams,
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            selectorImpl,
        ).toMutable()
        owner.methods.add(renamedStock)

        val wrapper = ImmutableMethod(
            owner.type,
            originalName,
            immutableParams,
            "V",
            originalAccess,
            originalAnnotations,
            originalHiddenApi,
            MutableMethodImplementation(4),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p3}, ${owner.type}->$selectorHelperName($paramDesc)V
            invoke-static {p0, p2}, $PREF_LAUNCHER_TYPE->syncVoiceSettingsVisibilityFromSelector(ZLjava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        owner.methods.add(wrapper)
    }

    // 2. Wrap VoiceSettingsFragment.setupUnifiedLayout()V with a branchless 1-register wrapper
    //    so p0 (this) stays intact even when R8 reuses p0 inside the stock method body.
    val setupMethod = targets.setupUnifiedLayoutMethod
    val setupImpl = setupMethod?.implementation
    val setupHelperName = "morpheRamblerEnhStockSetupUnifiedLayout"
    if (setupMethod != null && setupImpl != null &&
        owner.methods.none { it.name == setupHelperName }
    ) {
        val originalName = setupMethod.name
        val originalAccess = setupMethod.accessFlags
        val originalAnnotations = setupMethod.annotations
        val originalHiddenApi = setupMethod.hiddenApiRestrictions

        owner.methods.remove(setupMethod)

        val renamedStock = ImmutableMethod(
            owner.type,
            setupHelperName,
            emptyList(),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            setupImpl,
        ).toMutable()
        owner.methods.add(renamedStock)

        val wrapper = ImmutableMethod(
            owner.type,
            originalName,
            emptyList(),
            "V",
            originalAccess,
            originalAnnotations,
            originalHiddenApi,
            MutableMethodImplementation(1),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
            invoke-direct {p0}, ${owner.type}->$setupHelperName()V
            invoke-static {p0}, $PREF_LAUNCHER_TYPE->syncVoiceSettingsVisibilityFromFragment(Ljava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        owner.methods.add(wrapper)
    }
}

internal fun installAppStartupHook(targets: AppStartupTargets) {
    val owner = targets.ownerClass
    val onCreate = targets.onCreateMethod
    val onCreateImpl = onCreate.implementation ?: return
    val helperName = "morpheRamblerEnhStockAppOnCreate"
    if (owner.methods.any { it.name == helperName }) return

    val originalAccess = onCreate.accessFlags
    val originalAnnotations = onCreate.annotations
    val originalHiddenApi = onCreate.hiddenApiRestrictions

    owner.methods.remove(onCreate)

    val renamedStock = ImmutableMethod(
        owner.type,
        helperName,
        emptyList(),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        onCreateImpl,
    ).toMutable()
    owner.methods.add(renamedStock)

    val wrapper = ImmutableMethod(
        owner.type,
        "onCreate",
        emptyList(),
        "V",
        originalAccess,
        originalAnnotations,
        originalHiddenApi,
        MutableMethodImplementation(1),
    ).toMutable()
    wrapper.addInstructions(
        0,
        """
        invoke-direct {p0}, ${owner.type}->$helperName()V
        invoke-static {p0}, $PATCHES_HOST_BRIDGE_TYPE->install(Landroid/app/Application;)V
        return-void
        """.trimIndent(),
    )
    owner.methods.add(wrapper)
}

private fun installConflictFreeFlagHook(targets: FlagTargets) {
    val vReg = targets.resolvedValueRegister
    targets.recomputeMethod.addInstructions(
        targets.insertIndex,
        """
        invoke-static {p0, v$vReg}, $FLAG_RUNTIME_TYPE->applyResolvedFlag(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v$vReg
        """.trimIndent(),
    )
}

internal fun installRamblerMinimizeButtonHooks(targets: RamblerMinimizeButtonTargets) {
    // Group per method and insert from highest instruction index downward so methods reading
    // both flags (e.g. WidgetViewShowingController in 18.5.4) never shift earlier offsets.
    for ((method, methodSites) in targets.sites.groupBy { it.method }) {
        for (site in methodSites.sortedByDescending { it.insertIndex }) {
            val reg = "v${site.boolRegister}"
            val helper = if (site.isCursorPositionFlag) {
                "overrideRamblerToolbarAtCursor"
            } else {
                "overrideRamblerAlToolbar"
            }
            method.addInstructions(
                site.insertIndex,
                """
                invoke-static/range {$reg .. $reg}, $FLAG_RUNTIME_TYPE->$helper(Z)Z
                move-result $reg
                """.trimIndent(),
            )
        }
    }
}

internal fun installCollapsedWidgetThemeHook(targets: CollapsedWidgetThemeTargets) {
    val insns = targets.widgetOnLayoutMethod.implementation?.instructions ?: return
    val alreadyHooked = insns.any { insn ->
        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.definingClass == WIDGET_THEME_HELPER_TYPE &&
            ref.name == "ensureCollapsedWidgetTheme"
    }
    if (alreadyHooked) return
    targets.widgetOnLayoutMethod.addInstructions(
        targets.insertIndex,
        "invoke-static/range {p0 .. p0}, $WIDGET_THEME_HELPER_TYPE->ensureCollapsedWidgetTheme(Landroid/view/View;)V",
    )
}

private fun installRamblerCloseButtonHooks(targets: RamblerCloseButtonTargets) {
    val owner = targets.controller
    val update = "morpheRamblerUpdateCloseButton"
    val clear = "morpheRamblerClearCloseButton"
    fun addHelper(name: String, registers: Int, code: String) {
        val method = ImmutableMethod(
            owner.type, name, emptyList(), "V", AccessFlags.PRIVATE.value,
            emptySet(), emptySet(), MutableMethodImplementation(registers),
        ).toMutable()
        method.addInstructions(0, code.trimIndent())
        owner.methods.add(method)
    }

    if (targets.rightAnchorIdGetter != null) {
        addHelper(update, 7, """
            iget-object v0, p0, ${targets.rootField}
            iget-object v1, p0, ${targets.waveformField}
            invoke-virtual {p0}, ${targets.anchorIdGetter}
            move-result v2
            iget-object v3, p0, ${targets.stateField}
            iget-object v4, p0, ${targets.cancelField}
            invoke-static {v0, v1, v2, v3, v4}, $CLOSE_BUTTON_TYPE->update(Landroid/view/ViewGroup;Landroid/view/View;ILjava/lang/Enum;Ljava/lang/Runnable;)V
            invoke-virtual {p0}, ${targets.rightAnchorIdGetter}
            move-result v5
            invoke-static {v0, v1, v2, v5, v3}, $PAUSE_BUTTON_TYPE->update(Landroid/view/ViewGroup;Landroid/view/View;IILjava/lang/Enum;)V
            return-void
        """)
    } else {
        addHelper(update, 6, """
            iget-object v0, p0, ${targets.rootField}
            iget-object v1, p0, ${targets.waveformField}
            invoke-virtual {p0}, ${targets.anchorIdGetter}
            move-result v2
            iget-object v3, p0, ${targets.stateField}
            iget-object v4, p0, ${targets.cancelField}
            invoke-static {v0, v1, v2, v3, v4}, $CLOSE_BUTTON_TYPE->update(Landroid/view/ViewGroup;Landroid/view/View;ILjava/lang/Enum;Ljava/lang/Runnable;)V
            return-void
        """)
    }
    addHelper(clear, 2, """
        iget-object v0, p0, ${targets.rootField}
        invoke-static {v0}, $CLOSE_BUTTON_TYPE->clear(Landroid/view/ViewGroup;)V
        invoke-static {v0}, $PAUSE_BUTTON_TYPE->clear(Landroid/view/ViewGroup;)V
        return-void
    """)

    for (method in targets.stateMethods) {
        val instructions = method.implementation!!.instructions
        for (index in instructions.indices.reversed()) {
            val insn = instructions[index]
            if (insn.opcode == Opcode.IPUT_OBJECT && insn is TwoRegisterInstruction &&
                (insn as ReferenceInstruction).reference == targets.stateField
            ) {
                val receiver = "v${insn.registerB}"
                method.addInstructions(index + 1,
                    "invoke-direct/range {$receiver .. $receiver}, ${owner.type}->$update()V")
            }
        }
    }
    val bind = targets.bindMethod
    val bindInstructions = bind.implementation!!.instructions
    for (index in bindInstructions.indices.reversed()) {
        if (bindInstructions[index].opcode == Opcode.RETURN_VOID) {
            // Return labels must land on the update, including the null-view path.
            bind.replaceInstruction(index,
                "invoke-direct/range {p0 .. p0}, ${owner.type}->$update()V")
            bind.addInstructions(index + 1, "return-void")
        }
    }
    val clearCall = "invoke-direct/range {p0 .. p0}, ${owner.type}->$clear()V"
    bind.addInstructions(0, clearCall)
    targets.unbindMethod.addInstructions(0, clearCall)
}

internal fun installAgenticCtorStartupHook(targets: AgenticExtensionTargets) {
    val insns = targets.contextConstructor.implementation?.instructions
        ?: throw PatchException("AgenticDictationExtension.<init> has no instructions")
    // Insert right after super.<init>()V rather than before return-void because R8 on Gboard
    // 18.8.0+ reuses p1 (Context) for a local object before returning from the constructor.
    val superInitIdx = insns.indices.firstOrNull { idx ->
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) {
            return@firstOrNull false
        }
        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.name == "<init>" && ref.definingClass == targets.extensionClass.superclass
    } ?: 0
    val pIdx = targets.contextParamIndex
    targets.contextConstructor.addInstructions(
        superInitIdx + 1,
        "invoke-static {p$pIdx}, $CONTACTS_RUNTIME_TYPE->onRamblerStart(Landroid/content/Context;)V",
    )
}

/**
 * Lets a dictation run on the phone where Gboard would start Rambler, as the mic button does.
 * Without it the mic button keeps using Rambler, and the settings say so.
 */
internal fun installLocalMicButtonHook(
    agenticClass: MutableClass,
    targets: SpacebarTriggerTargets,
): Boolean {
    val trigger = agenticClass.methods.singleOrNull {
        it.name == targets.agenticTriggerMethod && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    val impl = trigger?.implementation
    val firstInsn = impl?.instructions?.firstOrNull()
    if (impl == null || firstInsn == null || impl.registerCount < 2) {
        System.err.println("[RamblerLocalMicButton] Hook skipped: no usable start method")
        return false
    }
    val invoke = if (impl.registerCount <= 16) {
        "invoke-static {p0}, $SPACEBAR_TRIGGER_TYPE->maybeStartLocalDictation(Ljava/lang/Object;)Z"
    } else {
        "invoke-static/range {p0 .. p0}, $SPACEBAR_TRIGGER_TYPE->maybeStartLocalDictation(Ljava/lang/Object;)Z"
    }
    trigger.addInstructionsWithLabels(
        0,
        """
        $invoke
        move-result v0
        if-eqz v0, :rambler_cloud_dictation
        const/4 v0, 0x1
        return v0
        """.trimIndent(),
        ExternalLabel("rambler_cloud_dictation", firstInsn),
    )
    return true
}

/** Asks the extension before Gboard listens, so it can keep Google's voice keyboard from opening. */
internal fun installVoiceKeyboardHook(targets: VoiceKeyboardTargets) {
    val ctx = "v${targets.contextRegister}"
    val type = "v${targets.typeRegister}"
    val next = targets.startMethod.implementation!!.instructions.elementAt(targets.insertIndex)
    targets.startMethod.addInstructionsWithLabels(
        targets.insertIndex,
        """
        iget-object $ctx, v${targets.handlerRegister}, ${targets.contextField}
        invoke-static {$ctx, v${targets.paramsRegister}}, ${targets.typeMethod}
        move-result-object $type
        invoke-static {$ctx, $type}, $SPACEBAR_TRIGGER_TYPE->maybeReplaceVoiceKeyboard(Landroid/content/Context;Ljava/lang/Object;)Z
        move-result $ctx
        if-eqz $ctx, :rambler_gboard_listens
        const/4 $ctx, 0x1
        return $ctx
        """.trimIndent(),
        ExternalLabel("rambler_gboard_listens", next),
    )
    // Goes in second: it sits before the first one and would move it.
    targets.startMethod.addInstructions(
        targets.callIndex,
        "invoke-static {v${targets.dataRegister}}, " +
            "$SPACEBAR_TRIGGER_TYPE->onVoiceStartRequested(Ljava/lang/Object;)V",
    )
}

/** Skips opening Google's voice keyboard, as if it had opened, when the phone dictates instead. */
internal fun installVoiceKeyboardLaunchHook(launch: VoiceKeyboardLaunch) {
    val instructions = launch.method.implementation!!.instructions
    val open = instructions.elementAt(launch.callIndex)
    val opened = instructions.elementAt(launch.callIndex + 2)
    val register = "v${launch.contextRegister}"
    launch.method.addInstructionsWithLabels(
        launch.callIndex,
        """
        invoke-static {$register}, $SPACEBAR_TRIGGER_TYPE->voiceKeyboardContext(Landroid/content/Context;)Landroid/content/Context;
        move-result-object $register
        if-nez $register, :rambler_open_voice_keyboard
        const/4 $register, 0x1
        goto :rambler_voice_keyboard_opened
        """.trimIndent(),
        ExternalLabel("rambler_open_voice_keyboard", open),
        ExternalLabel("rambler_voice_keyboard_opened", opened),
    )
}

/** Tells the extension each time the mic is put on the toolbar, so its icon can show the engine. */
internal fun installMicIconHook(targets: MicIconTargets) {
    targets.shownMethod.addInstructions(
        targets.insertIndex,
        "invoke-static {v${targets.viewRegister}, v${targets.providerRegister}}, " +
            "$MIC_ICON_TYPE->onMicShown(Landroid/view/View;Ljava/lang/Object;)V",
    )
}

/**
 * Wraps {@code KeyboardViewHolder.dispatchTouchEvent} above both Gboard's toolbar and GboardWu's
 * {@code Swipe Down to Dismiss Keyboard} hook so vertical swipes starting on the Rambler mic key
 * switch dictation mode without minimizing the keyboard or triggering recording, while swipes
 * anywhere else on the toolbar pass through untouched.
 */
internal fun installKeyboardViewHolderMicSwipeHook(context: BytecodePatchContext) {
    val holderDef = context.classDefByOrNull(
        "Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;",
    ) ?: return
    val holderClass = context.mutableClassDefBy(holderDef.type)
    val helperName = "morpheRamblerStockHeaderTouch"
    if (holderClass.methods.any { it.name == helperName }) return

    val dispatchTouch = holderClass.methods.singleOrNull { m ->
        m.name == "dispatchTouchEvent" &&
            m.returnType == "Z" &&
            m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;")
    } ?: return
    val dispatchImpl = dispatchTouch.implementation ?: return

    val touchParams = listOf(
        ImmutableMethodParameter("Landroid/view/MotionEvent;", emptySet(), null),
    )
    val touchAccess = dispatchTouch.accessFlags
    val touchAnnotations = dispatchTouch.annotations
    val touchHiddenApi = dispatchTouch.hiddenApiRestrictions

    holderClass.methods.remove(dispatchTouch)

    val renamedDispatch = ImmutableMethod(
        holderClass.type,
        helperName,
        touchParams,
        "Z",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        dispatchImpl,
    ).toMutable()
    holderClass.methods.add(renamedDispatch)

    val wrapper = ImmutableMethod(
        holderClass.type,
        "dispatchTouchEvent",
        touchParams,
        "Z",
        touchAccess,
        touchAnnotations,
        touchHiddenApi,
        MutableMethodImplementation(3),
    ).toMutable()
    wrapper.addInstructionsWithLabels(
        0,
        """
        invoke-static {p0, p1}, $MIC_ICON_TYPE->dispatchTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)Z
        move-result v0
        if-eqz v0, :stock_header_touch
        return v0
        :stock_header_touch
        invoke-direct {p0, p1}, ${holderClass.type}->$helperName(Landroid/view/MotionEvent;)Z
        move-result v0
        return v0
        """.trimIndent(),
    )
    holderClass.methods.add(wrapper)
}

internal fun installSpacebarTriggerHooks(
    agenticTargets: AgenticExtensionTargets,
    targets: SpacebarTriggerTargets,
    closeButtonHooked: Boolean = false,
) {
    // 1. Capture live AgenticDictationExtension instance right before constructor return-void
    //    (using p0 only so R8 register reuse of p1 on 18.8.0+ is never touched).
    val ctor = agenticTargets.contextConstructor
    val ctorImpl = ctor.implementation
        ?: throw PatchException("AgenticDictationExtension.<init> has no implementation")
    val ctorReturnIndices = ctorImpl.instructions.indices.filter {
        ctorImpl.instructions[it].opcode == Opcode.RETURN_VOID
    }
    check(ctorReturnIndices.isNotEmpty()) {
        "AgenticDictationExtension.<init> has no return-void"
    }
    val ctorParamWords = ctor.parameterTypes.sumOf {
        if (it.toString() == "J" || it.toString() == "D") 2 else 1
    }
    val ctorThisReg = ctorImpl.registerCount - 1 - ctorParamWords
    val captureInsn = if (ctorThisReg <= 15) {
        "invoke-static {p0}, $SPACEBAR_TRIGGER_TYPE->onAgenticExtensionCreated(Ljava/lang/Object;)V"
    } else {
        "invoke-static/range {p0 .. p0}, $SPACEBAR_TRIGGER_TYPE->onAgenticExtensionCreated(Ljava/lang/Object;)V"
    }
    for (retIdx in ctorReturnIndices.asReversed()) {
        ctor.replaceInstruction(retIdx, captureInsn)
        ctor.addInstructions(retIdx + 1, "return-void")
    }

    // 2. Intercept Spacebar long-press (-10022, "space") at entry of LanguagePickerExtension.consumeEvent.
    val consumeMethod = targets.consumeEventMethod
    val consumeImpl = consumeMethod.implementation
        ?: throw PatchException("LanguagePickerExtension.consumeEvent has no implementation")
    val firstConsumeInsn = consumeImpl.instructions.firstOrNull()
        ?: throw PatchException("LanguagePickerExtension.consumeEvent has no instructions")
    val consumeLocalRegs = consumeImpl.registerCount - 2
    check(consumeLocalRegs >= 1) {
        "LanguagePickerExtension.consumeEvent needs >= 1 local register, found $consumeLocalRegs"
    }
    val invokeConsume = if (consumeImpl.registerCount <= 16) {
        "invoke-static {p0, p1}, $SPACEBAR_TRIGGER_TYPE->maybeHandleSpaceLongPress(Ljava/lang/Object;Ljava/lang/Object;)Z"
    } else {
        "invoke-static/range {p0 .. p1}, $SPACEBAR_TRIGGER_TYPE->maybeHandleSpaceLongPress(Ljava/lang/Object;Ljava/lang/Object;)Z"
    }
    consumeMethod.addInstructionsWithLabels(
        0,
        """
        $invokeConsume
        move-result v0
        if-eqz v0, :rambler_stock_lang_picker_event
        const/4 v0, 0x1
        return v0
        """.trimIndent(),
        ExternalLabel("rambler_stock_lang_picker_event", firstConsumeInsn),
    )

    // 3. Wrap LanguagePickerExtension.getInitialKeyboardState (3 regs / 0 locals -> rename stock
    //    method to private helper and replace with a 5-register wrapper so p0/p1/p2 stay intact).
    val langPickerClass = targets.langPickerClass
    val stockMethod = targets.initialStateMethod
    val stockImpl = stockMethod.implementation
        ?: throw PatchException("LanguagePickerExtension.getInitialKeyboardState has no implementation")
    val originalName = stockMethod.name
    val originalAccess = stockMethod.accessFlags
    val paramTypes = stockMethod.parameterTypes.map { it.toString() }
    val immutableParams = paramTypes.map { ImmutableMethodParameter(it, emptySet(), null) }
    val helperName = "morpheRamblerStockInitialState"

    if (langPickerClass.methods.none { it.name == helperName }) {
        langPickerClass.methods.remove(stockMethod)

        val renamedStock = ImmutableMethod(
            langPickerClass.type,
            helperName,
            immutableParams,
            "J",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            stockImpl,
        ).toMutable()
        langPickerClass.methods.add(renamedStock)

        val wrapper = ImmutableMethod(
            langPickerClass.type,
            originalName,
            immutableParams,
            "J",
            originalAccess,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(5),
        ).toMutable()
        val paramDesc = paramTypes.joinToString("")
        // Use addInstructionsWithLabels (even with no external labels) so Morphe rebinds
        // the internal `:rambler_stock_initial_state` label to `wrapper`'s implementation.
        // Plain `addInstructions` leaves internal labels bound to the temporary inline-smali
        // method, which breaks branch offsets if another patch ever prepends instructions.
        wrapper.addInstructionsWithLabels(
            0,
            """
            invoke-static {p0}, $SPACEBAR_TRIGGER_TYPE->shouldClearNoImePickerState(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :rambler_stock_initial_state
            const-wide/16 v0, 0x0
            return-wide v0
            :rambler_stock_initial_state
            invoke-direct {p0, p1, p2}, ${langPickerClass.type}->$helperName($paramDesc)J
            move-result-wide v0
            return-wide v0
            """.trimIndent(),
        )
        langPickerClass.methods.add(wrapper)
    }

    // 4. Observe keyboard touch release via a wrapper on SoftKeyboardView.dispatchTouchEvent(MotionEvent)Z
    //    for Hold-to-Talk & Smart Hybrid modes.
    //    Wrapping (rename existing method verbatim -> branchless wrapper) instead of prepending with
    //    `addInstructions(0, ...)` guarantees zero instruction shifts in any existing wrapper installed
    //    by another patch pack (notably GboardWu v4.5.0+'s GboardClipboardSelectAllPatch, whose wrapper
    //    contains an internal `:stock` branch compiled via `addInstructions` that would otherwise
    //    become a zero-offset branch VerifyError at [0x7] when shifted by 3 code units).
    val softKeyboardClass = targets.softKeyboardViewClass
    val dispatchTouch = targets.softKeyboardDispatchTouchMethod
    val dispatchImpl = dispatchTouch?.implementation
    val dispatchTouchHelperName = "morpheRamblerStockDispatchTouch"
    if (softKeyboardClass != null && dispatchTouch != null && dispatchImpl != null &&
        softKeyboardClass.methods.none { it.name == dispatchTouchHelperName }
    ) {
        val touchParams = listOf(
            ImmutableMethodParameter("Landroid/view/MotionEvent;", emptySet(), null),
        )
        val touchAccess = dispatchTouch.accessFlags
        val touchAnnotations = dispatchTouch.annotations
        val touchHiddenApi = dispatchTouch.hiddenApiRestrictions

        softKeyboardClass.methods.remove(dispatchTouch)

        val renamedDispatch = ImmutableMethod(
            softKeyboardClass.type,
            dispatchTouchHelperName,
            touchParams,
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            dispatchImpl,
        ).toMutable()
        softKeyboardClass.methods.add(renamedDispatch)

        val touchWrapper = ImmutableMethod(
            softKeyboardClass.type,
            "dispatchTouchEvent",
            touchParams,
            "Z",
            touchAccess,
            touchAnnotations,
            touchHiddenApi,
            MutableMethodImplementation(3),
        ).toMutable()
        touchWrapper.addInstructions(
            0,
            """
            invoke-direct {p0, p1}, ${softKeyboardClass.type}->$dispatchTouchHelperName(Landroid/view/MotionEvent;)Z
            move-result v0
            return v0
            """.trimIndent(),
        )
        touchWrapper.addInstructionsWithLabels(
            0,
            """
            invoke-static {p0, p1}, $SPACEBAR_TRIGGER_TYPE->onKeyboardTouchEvent(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :stock_spacebar
            return v0
            """.trimIndent(),
            ExternalLabel("stock_spacebar", touchWrapper.implementation!!.instructions.first()),
        )
        if (closeButtonHooked) {
            // Gboard's keyboard can bypass ViewGroup touch dispatch for its own gesture handling.
            touchWrapper.addInstructionsWithLabels(
                0,
                """
                invoke-static {p0, p1}, $CLOSE_BUTTON_TYPE->dispatchTouchEvent(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :stock
                return v0
                """.trimIndent(),
                ExternalLabel("stock", touchWrapper.implementation!!.instructions.first()),
            )
        }
        softKeyboardClass.methods.add(touchWrapper)
    }
}

private fun BytecodePatchContext.rewriteDynamicConfigClinit(state: RamblerPatchRunState) {
    val configClass = mutableClassDefBy(DYNAMIC_CONFIG_TYPE)
    rewriteDynamicConfigClinitOnClass(
        configClass,
        state,
        legacyGboard = packageMetadata.versionName == LEGACY_GBOARD_VERSION,
    )
}

internal fun rewriteDynamicConfigClinitOnClass(
    configClass: MutableClass,
    state: RamblerPatchRunState,
    legacyGboard: Boolean = false,
) {
    // D8 folds static constant initializers into DEX static_values and may emit a 0-register
    // <clinit> (or omit <clinit> entirely). Replacing it with a fresh MutableMethodImplementation
    // guarantees registerCount >= 1 so ART never rejects v0 with VerifyError (0 >= 0).
    configClass.methods.removeAll { it.name == "<clinit>" }
    val clinit = ImmutableMethod(
        configClass.type,
        "<clinit>",
        emptyList(),
        "V",
        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(2),
    ).toMutable()

    val sb = StringBuilder()

    fun putBool(fieldName: String, value: Boolean) {
        sb.appendLine("const/4 v0, ${if (value) "0x1" else "0x0"}")
        sb.appendLine("sput-boolean v0, $DYNAMIC_CONFIG_TYPE->$fieldName:Z")
    }

    fun putStr(fieldName: String, value: String) {
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
        sb.appendLine("const-string v0, \"$escaped\"")
        sb.appendLine("sput-object v0, $DYNAMIC_CONFIG_TYPE->$fieldName:Ljava/lang/String;")
    }

    // Only used when a binding was not found in this APK: 18.8.3 names, or 18.5.4 names on 18.5.4.
    fun default(current: String, legacy: String) = if (legacyGboard) legacy else current

    // Selected feature gates
    putBool("FEATURE_WAVEFORM", RamblerFeature.WAVEFORM in state.selectedFeatures)
    putBool("FEATURE_CUSTOM_INSTRUCTIONS", RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures)
    putBool("FEATURE_PERSONAL_DICTIONARY", RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures)
    putBool("FEATURE_CONTACT_NAMES", RamblerFeature.CONTACT_NAMES in state.selectedFeatures)
    putBool("FEATURE_CURSOR_EDITING", RamblerFeature.CURSOR_EDITING in state.selectedFeatures)
    putBool("FEATURE_APP_CONTEXT", RamblerFeature.APP_CONTEXT in state.selectedFeatures)
    putBool("FEATURE_PRODUCTIVITY_TOOLS", RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures)
    putBool("FEATURE_MINIMIZE_KEYBOARD_BUTTON", state.minimizeKeyboardButtonHooked)
    putBool("FEATURE_MINIMIZE_MOTION", state.minimizeMotionHooked)
    putBool("FEATURE_ROTATION_GRACE", state.rotationGraceHooked)
    putBool("FEATURE_LIVE_PREVIEW", state.livePreviewHooked)
    putBool("FEATURE_WRITING_TOOLS", RamblerFeature.WRITING_TOOLS in state.selectedFeatures)
    putBool("FEATURE_LOCAL_TINYASR", RamblerFeature.LOCAL_TINYASR in state.selectedFeatures)
    putBool("LOCAL_MIC_BUTTON_HOOKED", state.localMicButtonHooked)
    putBool("VOICE_KEYBOARD_HOOKED", state.voiceKeyboardHooked)
    putBool("VOICE_KEYBOARD_LAUNCH_HOOKED", state.voiceKeyboardLaunchHooked)
    putBool("MIC_ICON_HOOKED", state.micIconTargets != null)
    putStr("MIC_KEY_FLAGS_FIELD", state.micIconTargets?.flagsField.orEmpty())

    // Named in the in-app problem report so "it does not show up" can be diagnosed.
    val unresolved = listOf(
        "flags" to state.flagTargets,
        "dictation" to state.agenticTargets,
        "waveform" to state.waveformTargets,
        "dictionary" to state.museStatsTargets,
        "preferences" to state.prefsTargets,
        "activate" to state.activateHookTargets,
        "commit" to state.commitPipelineTargets,
        "voice-lifecycle" to state.voiceLifecycleTargets,
        "toolbar" to state.accessPointTargets,
        "toolbar-placement" to state.accessPointTargets?.placement,
        "spacebar" to state.spacebarTriggerTargets,
        "minimize" to state.accessoryModeTargets,
        "keyboard-lifecycle" to state.imeLifecycleTargets,
        "ai-write" to state.writingToolsTargets,
        "ai-rewrite-answer" to state.writingToolsTargets?.byokBindings?.responseClass?.ifEmpty { null },
    ).filter { it.second == null }.joinToString(" ") { it.first }
    putStr("DEFAULTED_BINDINGS", unresolved)
    putStr("BASE_PACK", state.basePack.wireName)

    // Flag bindings
    val flags = state.flagTargets
    putStr("FLAG_NAME_FIELD", flags?.flagNameField ?: "a")
    putStr("FLAG_RECOMPUTE_METHOD", flags?.recomputeMethod?.name ?: "x")
    putStr("FLAG_NOTIFY_METHOD", flags?.notifyMethod ?: default("u", "t"))
    putStr("FLAG_VALUE_METHOD", flags?.valueMethod.orEmpty())
    putStr("FLAG_MANAGER_CLASS", flags?.flagManagerClass?.ifEmpty { null } ?: default("omk", "okf"))
    putStr("FLAG_EDITOR_FACTORY_METHOD", flags?.flagEditorFactoryMethod?.ifEmpty { null } ?: "g")
    putStr("FLAG_LAYER_ENUM_CLASS", flags?.flagLayerEnumClass?.ifEmpty { null } ?: default("onp", "olk"))
    putStr("FLAG_EDITOR_SET_BOOL_METHOD", flags?.flagEditorSetBoolMethod?.ifEmpty { null } ?: "e")

    // Waveform bindings
    val wf = state.waveformTargets
    putStr("DRAWABLE_SHADER_FIELD", wf?.drawableShaderField ?: "e")
    putStr("DRAWABLE_CORNER_RADIUS_FIELD", wf?.drawableCornerRadiusField ?: "h")
    putStr("SHADER_PROCESSING_FIELD", wf?.shaderProcessingField ?: "l")
    putStr("SHADER_COLLAPSING_FIELD", wf?.shaderCollapsingField ?: "i")
    putStr("SHADER_EXIT_FADE_FIELD", wf?.shaderExitFadeField ?: "j")
    putStr("SHADER_GLOBAL_ALPHA_FIELD", wf?.shaderGlobalAlphaField ?: "o")

    // MUSE_STATS / Protobuf bindings
    val ms = state.museStatsTargets
    putStr("MODULE_LOAD_METHOD", ms?.moduleLoadMethod ?: "b")
    putStr("UFC_INTERFACE_CLASS", ms?.ufcInterfaceClass ?: default("sjz", "see"))
    putStr("UFC_FEATURE_ENUM_CLASS", ms?.ufcFeatureEnumClass ?: default("sji", "sdo"))
    putStr("UFC_ENUM_FROM_ID_METHOD", ms?.ufcEnumFromIdMethod ?: "a")
    putStr("UFC_READ_METHOD", ms?.ufcReadMethod ?: default("d", "c"))
    putStr("UFC_UPDATE_METHOD", ms?.ufcUpdateMethod ?: "n")
    putStr("FUNCTION_INTERFACE_CLASS", ms?.functionInterfaceClass ?: default("wqz", "wgh"))
    putStr("MUSE_STATS_CLASS", ms?.museStatsClass ?: default("sic", "scf"))
    putStr("MUSE_STATS_DEFAULT_FIELD", ms?.museStatsDefaultField ?: "a")
    putStr("MUSE_STATS_WORDS_FIELD", ms?.museStatsWordsField ?: default("d", "b"))
    putStr("MUSE_STATS_EXTRA_DELETE_FIELDS", ms?.museStatsExtraDeleteFields ?: default("b,e,j", ""))
    putStr("MUSE_WORD_CLASS", ms?.museWordClass ?: default("sib", "sce"))
    putStr("MUSE_WORD_DEFAULT_FIELD", ms?.museWordDefaultField ?: "a")
    putStr("MUSE_WORD_TEXT_FIELD", ms?.museWordTextField ?: default("c", "b"))
    putStr("PROTO_BASE_CLASS", ms?.protoBaseClass ?: default("aaxe", "aaln"))
    putStr("PROTO_BUILDER_CLASS", ms?.protoBuilderClass ?: default("aawz", "aali"))
    putStr("PROTO_LIST_CLASS", ms?.protoListClass ?: default("aaxu", "aamd"))
    putStr("PROTO_PARSE_METHOD", ms?.protoParseMethod ?: default("u", "t"))
    putStr("PROTO_TO_BUILDER_METHOD", ms?.protoToBuilderMethod ?: default("q", "o"))
    putStr("PROTO_MUTABLE_COPY_METHOD", ms?.protoMutableCopyMethod ?: "E")
    putStr("BUILDER_COPY_ON_WRITE_METHOD", ms?.builderCopyOnWriteMethod ?: default("O", "t"))
    putStr("BUILDER_BUILD_METHOD", ms?.builderBuildMethod ?: default("J", "o"))
    putStr("BUILDER_INSTANCE_FIELD", ms?.builderInstanceField ?: "b")
    putStr("LIST_IS_MODIFIABLE_METHOD", ms?.listIsModifiableMethod ?: "c")

    // Preferences bindings
    val prefs = state.prefsTargets
    putStr("PREFS_CLASS", prefs?.prefsClass ?: default("qzm", "qvt"))
    putStr("PREFS_GET_INSTANCE_METHOD", prefs?.getInstanceMethod ?: "I")
    putStr("PREFS_READ_STRING_METHOD", prefs?.readStringMethod ?: "d")
    putStr("PREFS_WRITE_STRING_METHOD", prefs?.writeStringMethod ?: "i")

    // AndroidX Preference launch & visibility bindings
    val prefLaunch = state.prefLaunchTargets
    putStr("PREF_CONTEXT_FIELD", prefLaunch?.contextField ?: "j")
    putStr("PREF_INTENT_FIELD", prefLaunch?.intentField ?: "s")
    putStr("PREF_KEY_FIELD", prefLaunch?.keyField ?: "r")
    putStr("PREF_SET_VISIBLE_METHOD", prefLaunch?.setVisibleMethod ?: "W")

    // AgenticDictationExtension fields for per-app custom instructions
    val bundle = state.sessionBundleTargets
    putStr(
        "AGENTIC_CONTEXT_FIELD",
        bundle?.contextField ?: state.activateHookTargets?.contextField ?: "b",
    )
    putStr("AGENTIC_EDITOR_INFO_FIELD", bundle?.editorInfoField ?: "h")

    // InputConnection wrapper interface methods
    val pipeline = state.commitPipelineTargets
    putStr("PCN_GET_EDITOR_INFO_METHOD", pipeline?.pcnGetEditorInfoMethod ?: default("l", "k"))
    putStr("PCN_PERFORM_ACTION_METHOD", pipeline?.pcnPerformActionMethod ?: "y")
    putStr("PCN_BEGIN_BATCH_EDIT_METHOD", pipeline?.pcnBeginBatchEditMethod ?: "n")
    putStr("PCN_END_BATCH_EDIT_METHOD", pipeline?.pcnEndBatchEditMethod ?: "u")
    putStr("PCN_DELETE_SURROUNDING_METHOD", pipeline?.pcnDeleteSurroundingMethod ?: "t")
    putStr("PCN_COMMIT_TEXT_METHOD", pipeline?.pcnCommitTextMethod ?: "r")
    val spacing = state.appendSpacingTargets
    putStr("PCN_SURROUNDING_TEXT_METHOD", spacing?.surroundingMethodName ?: default("m", "l"))
    putStr("PDX_BEFORE_CURSOR_METHOD", spacing?.beforeCursorMethodName ?: default("o", "n"))
    putStr("PDX_AFTER_CURSOR_METHOD", spacing?.afterCursorMethodName ?: default("n", "m"))

    // Gboard Toolbar Access Point bindings
    val ap = state.accessPointTargets
    putStr("AP_CONTROLLER_CLASS", ap?.controllerClass ?: default("myf", "mwv"))
    putStr("AP_CONTROLLER_ORDER_HELPER_FIELD", ap?.controllerOrderHelperField ?: "g")
    putStr("AP_CONTROLLER_REGISTER_METHOD", ap?.controllerRegisterMethod ?: "g")
    putStr("AP_ORDER_HELPER_CLASS", ap?.orderHelperClass ?: default("mxq", "mwg"))
    putStr("AP_ORDER_HELPER_CATALOG_FIELD", ap?.orderHelperCatalogField ?: default("b", "c"))
    putStr("AP_IMMUTABLE_SET_CLASS", ap?.immutableSetClass ?: default("xaf", "wpa"))
    putStr("AP_IMMUTABLE_SET_COPY_METHOD", ap?.immutableSetCopyMethod ?: "n")
    putStr("AP_DESCRIPTOR_CLASS", ap?.descriptorClass ?: default("mvd", "mtr"))
    putStr("AP_DESCRIPTOR_BUILDER_FACTORY_METHOD", ap?.descriptorBuilderFactoryMethod ?: "c")
    putStr("AP_BUILDER_BASE_CLASS", ap?.builderBaseClass ?: default("muy", "mtm"))
    putStr("AP_BUILDER_CONCRETE_CLASS", ap?.builderConcreteClass ?: default("muy", "mtm"))
    putStr("AP_BUILDER_TOKEN_METHOD", ap?.builderTokenMethod ?: "l")
    putStr("AP_BUILDER_RUNNABLE_METHOD", ap?.builderRunnableMethod ?: "q")
    putStr("AP_BUILDER_BUILD_METHOD", ap?.builderBuildMethod ?: "a")
    putStr("AP_BUILDER_ICON_FIELD", ap?.builderIconField ?: "c")
    putStr("AP_BUILDER_LABEL_FIELD", ap?.builderLabelField ?: "d")
    val placement = ap?.placement
    putStr("AP_CONTROLLER_PLACE_METHOD", placement?.placeMethod ?: "")
    putStr("AP_CONTROLLER_REFRESH_METHOD", placement?.refreshMethod ?: "")
    putStr("AP_CONTROLLER_BUTTONS_METHOD", placement?.buttonsMethod ?: "")
    putStr("AP_CONTROLLER_REMOVE_METHOD", placement?.removeMethod ?: "")
    putStr("AP_ORDER_CLASS", placement?.orderClass ?: "")
    putStr("AP_ORDER_HELPER_ORDER_FIELD", placement?.orderField ?: "")
    putStr("AP_ORDER_CUSTOMIZED_METHOD", placement?.orderCustomizedMethod ?: "")
    putStr("AP_ORDER_HELPER_RELOAD_METHOD", placement?.orderReloadMethod ?: "")
    putStr("AP_ORDER_HELPER_STORE_COUNT_METHOD", placement?.orderStoreCountMethod ?: "")

    // Spacebar long-press -> Rambler trigger bindings
    val sp = state.spacebarTriggerTargets
    putStr("SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD", sp?.eventGetKeyDataMethod ?: "g")
    putStr("SPACEBAR_LP_EVENT_ACTION_FIELD", sp?.eventActionField ?: "a")
    putStr("SPACEBAR_LP_KEYDATA_CODE_FIELD", sp?.keyDataCodeField ?: "c")
    putStr("SPACEBAR_LP_KEYDATA_DATA_FIELD", sp?.keyDataDataField ?: "e")
    putStr("SPACEBAR_LP_EXT_GET_CONTEXT_METHOD", sp?.extGetContextMethod ?: default("af", "ac"))
    putStr("SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD", sp?.agenticIsActiveMethod ?: default("ai", "ag"))
    putStr("SPACEBAR_LP_AGENTIC_TRIGGER_METHOD", sp?.agenticTriggerMethod ?: "C")
    putStr("SPACEBAR_LP_AGENTIC_ABORT_METHOD", sp?.agenticAbortMethod ?: "")
    putStr("SPACEBAR_LP_AGENTIC_CLASS", sp?.agenticClassName ?: default("fiu", "fhv"))
    putStr("SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD", sp?.agenticUiManagerField ?: "c")
    putStr("SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD", sp?.uiManagerGetStateMethod ?: "h")

    putBool("FEATURE_PAUSE_RESUME", state.pauseResumeHooked)

    val accMode = state.accessoryModeTargets
    putStr("ACCESSORY_MODE_CLASS", accMode?.modeClassName ?: "")
    putStr("ACCESSORY_MODE_MINIMIZE_METHOD", accMode?.minimizeMethodName ?: "")
    putStr("ACCESSORY_MODE_EXPAND_METHOD", accMode?.expandMethodName ?: "")

    val ime = state.imeLifecycleTargets
    putStr("IME_INPUT_CONNECTION_PROVIDER_CLASS", ime?.inputConnectionProviderClass ?: "")
    putStr("IME_SET_INPUT_CONNECTION_PROVIDER_METHOD", ime?.setInputConnectionProviderMethod ?: "")

    // StyledLayoutInflater CSS color lookup methods
    val wt = state.collapsedWidgetThemeTargets
    putStr("STYLED_INFLATER_BG_COLOR_METHOD", wt?.styledInflaterBgColorMethod ?: "a")
    putStr("STYLED_INFLATER_FG_COLOR_METHOD", wt?.styledInflaterFgColorMethod ?: "d")

    // Writing Tools V2 ("AI Write") submit method & main-panel bindings
    val writingTools = state.writingToolsTargets
    val wtMain = writingTools?.mainPanelBindings ?: WritingToolsMainPanelBindings()
    putStr("WRITING_TOOLS_SUBMIT_PROMPT_METHOD", writingTools?.submitPromptMethodName ?: "m")
    putStr("WRITING_TOOLS_IMMUTABLE_LIST_COPY_METHOD", wtMain.immutableListCopyMethod)
    putStr("WRITING_TOOLS_CHIP_ICON_METHOD", wtMain.chipIconMethod)
    putStr("WRITING_TOOLS_ADAPTER_CALLBACK_FIELD", wtMain.adapterCallbackField)
    putStr("WRITING_TOOLS_MAIN_DELIVER_METHOD", wtMain.mainDeliverMethod)
    putStr("WRITING_TOOLS_MAIN_ERROR_METHOD", wtMain.mainErrorMethod)
    putStr("WRITING_TOOLS_MAIN_STATE_METHOD", wtMain.mainStateMethod)
    putStr("WRITING_TOOLS_MAIN_MODE_FIELD", wtMain.mainModeField)
    putStr("WRITING_TOOLS_MAIN_TRIGGER_FIELD", wtMain.mainTriggerField)
    putStr("WRITING_TOOLS_MAIN_REQUEST_CTRL_FIELD", wtMain.mainRequestCtrlField)
    putStr("WRITING_TOOLS_MAIN_REQUEST_CANCEL_METHOD", wtMain.mainRequestCancelMethod)
    putStr("WRITING_TOOLS_MAIN_HANDLER_METHOD", wtMain.mainHandlerMethod)
    putStr("WRITING_TOOLS_MAIN_ADAPTER_FIELD", wtMain.mainAdapterField)
    putStr("WRITING_TOOLS_MAIN_DELEGATE_FIELD", wtMain.mainDelegateField)
    putStr("WRITING_TOOLS_MAIN_DELEGATE_BEFORE_METHOD", wtMain.mainDelegateBeforeMethod)
    putStr("WRITING_TOOLS_MAIN_DELEGATE_AFTER_METHOD", wtMain.mainDelegateAfterMethod)
    putStr("WRITING_TOOLS_PROMPT_CLONE_METHOD", wtMain.promptCloneMethod)
    putStr("WRITING_TOOLS_PROMPT_SETTER_METHOD", wtMain.promptSetterMethod)
    putStr("WRITING_TOOLS_PROMPT_BUILD_METHOD", wtMain.promptBuildMethod)
    putStr("WRITING_TOOLS_PROMPT_FETCH_METHOD", wtMain.promptFetchMethod)

    // Writing Tools V2 BYOK async response bridge bindings
    val wtByok = writingTools?.byokBindings ?: WritingToolsByokBindings()
    putStr("WRITING_TOOLS_BYOK_EXECUTOR_FIELD", wtByok.executorField)
    putStr("WRITING_TOOLS_BYOK_EXECUTOR_SCHEDULE_METHOD", wtByok.executorScheduleMethod)
    putStr("WRITING_TOOLS_BYOK_MSG_TEXT_METHOD", wtByok.messageTextMethod)
    putStr("WRITING_TOOLS_BYOK_RESPONSE_CLASS", wtByok.responseClass)
    putStr("WRITING_TOOLS_BYOK_RESPONSE_EMPTY_BUILDER_METHOD", wtByok.responseEmptyBuilderMethod)
    putStr("WRITING_TOOLS_BYOK_BUILDER_TEXT_METHOD", wtByok.builderTextMethod)
    putStr("WRITING_TOOLS_BYOK_BUILDER_ERROR_METHOD", wtByok.builderErrorMethod)
    putStr("WRITING_TOOLS_BYOK_BUILDER_BUILD_METHOD", wtByok.builderBuildMethod)
    putStr("WRITING_TOOLS_BYOK_LIST_CLASS", wtByok.listClass)
    putStr("WRITING_TOOLS_BYOK_LIST_OF_METHOD", wtByok.listOfMethod)

    sb.appendLine("return-void")
    clinit.addInstructions(0, sb.toString().trimIndent())
    configClass.methods.add(clinit)
}

internal fun MutableClass.addHelperMethodIfMissing(
    name: String,
    parameterTypes: List<String>,
    returnType: String,
    accessFlags: Int,
    registerCount: Int,
    body: String,
) {
    if (methods.any { it.name == name && it.parameterTypes.map { p -> p.toString() } == parameterTypes && it.returnType == returnType }) {
        return
    }
    val trimmedBody = body.trimIndent()
    val params = parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) }
    val method = ImmutableMethod(
        type,
        name,
        params,
        returnType,
        accessFlags,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(registerCount),
    ).toMutable()
    method.addInstructions(0, trimmedBody)
    method.retainHelperExceptionMetadata(trimmedBody)
    methods.add(method)
}

/**
 * Older patchers drop the `.catch` lines of added code, so they are added here. Patcher 2.10 and
 * newer adds them itself, and then this only checks that they are the expected ones.
 */
private fun MutableMethod.retainHelperExceptionMetadata(body: String) {
    val lines = body.lineSequence().map { it.substringBefore('#').trim() }.toList()
    val catchLines = lines.filter { it.startsWith(".catch") }
    if (catchLines.isEmpty()) return
    val pattern = Regex(
        """^\.catch(?:(all)|\s+(L[^;]+;))\s+\{(:[^\s}]+)\s+\.\.\s+(:[^\s}]+)\}\s+(:[^\s]+)$""",
    )
    val catches = catchLines.map { line ->
        checkNotNull(pattern.matchEntire(line)) { "Unsupported helper catch directive: $line" }
    }
    val labels = mutableMapOf<String, Int>()
    var instructionCount = 0
    lines.forEach { line ->
        when {
            line.isEmpty() -> Unit
            line.startsWith(':') -> {
                check(labels.put(line, instructionCount) == null) { "Duplicate helper label: $line" }
            }
            line.startsWith('.') -> check(
                !line.startsWith(".packed-switch") && !line.startsWith(".sparse-switch") &&
                    !line.startsWith(".array-data"),
            ) { "Catch-bearing helper payloads require full-method assembly" }
            else -> instructionCount++
        }
    }
    val code = checkNotNull(implementation)
    check(instructionCount == code.instructions.size) {
        "Helper catch label/instruction layout drift: $definingClass->$name"
    }
    val supplied = code.tryBlocks.toList()
    check(supplied.isEmpty() || supplied.size == catches.size) {
        "Unexpected helper exception metadata: $definingClass->$name"
    }
    catches.forEach { match ->
        fun index(group: Int): Int = checkNotNull(labels[match.groupValues[group]]) {
            "Undefined helper catch label: ${match.groupValues[group]}"
        }
        val start = index(3)
        val end = index(4)
        val handler = index(5)
        check(start < end && end <= instructionCount && handler < instructionCount) {
            "Invalid helper exception range: $definingClass->$name"
        }
        val exceptionType = match.groupValues[2].takeIf(String::isNotEmpty)
        val startLabel = code.newLabelForIndex(start)
        val endLabel = code.newLabelForIndex(end)
        val handlerLabel = code.newLabelForIndex(handler)
        if (supplied.isEmpty()) {
            code.addCatch(exceptionType, startLabel, endLabel, handlerLabel)
        } else {
            check(
                supplied.any { block ->
                    val catch = block.exceptionHandlers.single()
                    block.startCodeAddress == startLabel.codeAddress &&
                        block.startCodeAddress + block.codeUnitCount == endLabel.codeAddress &&
                        catch.exceptionType == exceptionType &&
                        catch.handlerCodeAddress == handlerLabel.codeAddress
                },
            ) { "Unexpected helper exception metadata: $definingClass->$name" }
        }
    }
}

internal const val CUSTOM_INSTRUCTION_PREF_KEY = "pref_key_rambler_custom_instruction"
internal const val USE_DICTIONARY_WORDS_PREF_KEY = "pref_rambler_use_dictionary_words"
internal const val APPEND_ONLY_PREF_KEY = "pref_rambler_append_only"
internal const val CURSOR_EDITING_PREF_KEY = "pref_rambler_cursor_editing_enabled"
internal const val RESELECT_AFTER_EDIT_PREF_KEY = "pref_rambler_reselect_after_edit"
internal const val APP_CONTEXT_PREF_KEY = "pref_rambler_app_context_enabled"
internal const val AUTO_PARALLEL_RETRY_PREF_KEY = "pref_rambler_auto_parallel_retry"
internal const val JETSON_VOICE_SETTINGS_XML = "res/xml/setting_jetson_voice.xml"
internal const val RAMBLER_VOICE_TYPING_SETTINGS_XML = "res/xml/setting_rambler_voice_typing.xml"

internal object RamblerResourceStateStore {
    private val byContext = WeakHashMap<ResourcePatchContext, LinkedHashSet<RamblerFeature>>()

    @Synchronized
    fun markSelected(context: ResourcePatchContext, feature: RamblerFeature) {
        byContext.getOrPut(context) { linkedSetOf() }.add(feature)
    }

    @Synchronized
    fun takeSelected(context: ResourcePatchContext): Set<RamblerFeature> =
        byContext.remove(context) ?: emptySet()
}

/** "Share usage statistics" and "Improve for everyone". */
internal val SHARING_KEYS = listOf("enable_user_metrics", "user_enable_federated_training")

internal val ramblerSharedSettingsResourcePatch = resourcePatch(
    description = "Register standalone Rambler Enhancements settings Activity and inject exhaustive Rambler voice typing & Voice typing settings controls.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute { }

    finalize {
        val selected = RamblerResourceStateStore.takeSelected(this)
        if (selected.isEmpty()) return@finalize

        // 1. Register Activity in AndroidManifest.xml with exported=false + internal action
        //    so Android resolves it inside this exact Gboard/GboardWu package even after Package Rename.
        document("AndroidManifest.xml").use { manifestDoc ->
            registerSettingsActivity(manifestDoc)
            if (RamblerFeature.CUSTOM_INSTRUCTIONS in selected ||
                RamblerFeature.PRODUCTIVITY_TOOLS in selected
            ) {
                ensureLauncherQueries(manifestDoc)
            }
            if (RamblerFeature.WRITING_TOOLS in selected ||
                RamblerFeature.PRODUCTIVITY_TOOLS in selected
            ) {
                allowOwnAiServer(manifestDoc)
            }
        }

        turnOffSharingByDefault(this)

        // 2. Write crisp Material vector icons for injected preference rows
        writeRamblerPreferenceDrawables(this)

        // 3. Add settings strings from settings-text (English + every bundled translation)
        addBundledStrings(this) { it != HOME_ENTRY_TITLE }

        var injectedCount = 0

        // 3. Inject exhaustive native controls into Gboard's Rambler voice typing screens
        //    (Gboard 18.8+ switches JetsonVoiceSettingsFragment from setting_jetson_voice.xml to
        //    setting_rambler_voice_typing.xml when enable_rambler_voice_correction_list_setting is true).
        val ramblerVoiceXmls = listOf(
            JETSON_VOICE_SETTINGS_XML,
            RAMBLER_VOICE_TYPING_SETTINGS_XML,
        )
        for (xmlPath in ramblerVoiceXmls) {
            if (!get(xmlPath).isFile) continue
            document(xmlPath).use { doc ->
                injectExhaustiveJetsonVoicePreferences(doc, selected)
            }
            injectedCount++
        }

        // 4. Keep unified Rambler Enhancements entry in Voice typing screens
        val voiceXmls = listOf(
            "res/xml/setting_voice_unified.xml",
            "res/xml/setting_voice.xml",
        )
        for (xmlPath in voiceXmls) {
            if (!get(xmlPath).isFile) continue
            document(xmlPath).use { doc ->
                injectSettingsEntryPreference(doc)
            }
            injectedCount++
        }
        if (injectedCount == 0) {
            throw PatchException(
                "Could not locate any Gboard Voice typing settings XML (${ramblerVoiceXmls.joinToString()}, ${voiceXmls.joinToString()})",
            )
        }
    }
}

/**
 * New installs don't send Google usage statistics or help train its models until someone turns
 * that on in Gboard's Privacy settings. Gboard only uses these defaults while nobody has chosen,
 * so choices stay. Resource names differ between versions, so the settings are found by their key.
 */
private fun turnOffSharingByDefault(context: ResourcePatchContext) {
    val (strings, arrays, bools) = listOf("strings", "arrays", "bools").map { "res/values/$it.xml" }
    val names = if (listOf(strings, arrays, bools).all { context.get(it).isFile }) {
        val keys = context.document(strings).use { stringNames(it, SHARING_KEYS) }
        context.document(arrays).use { doc -> keys.mapValues { defaultOfSetting(doc, it.value) } }
    } else {
        emptyMap()
    }
    for (key in SHARING_KEYS) {
        val changed = names[key]?.let { name ->
            context.document(bools).use { turnOffBool(it, name) }
        } ?: false
        if (!changed) logger.warning("\"$key\" keeps Gboard's default: it was not found in this version.")
    }
}

/** The resource name of each of these string [values], as far as they exist. */
internal fun stringNames(strings: Document, values: List<String>): Map<String, String> =
    strings.documentElement.childElements("string")
        .filter { it.textContent in values }
        .associate { it.textContent to it.getAttribute("name") }

/**
 * The bool that Gboard's tables of defaults (key, value, key, value, ...) have for a setting.
 * Null if other settings use the same bool, because changing it would change those too.
 */
internal fun defaultOfSetting(arrays: Document, keyName: String): String? {
    val pairs = arrays.documentElement.childElements()
        .map { array -> array.childElements("item").map { it.textContent.trim() } }
        .flatMap { it.zipWithNext() }
        .filter { (key, value) -> key.startsWith("@string/") && value.startsWith("@bool/") }
    val bool = pairs.firstOrNull { it.first == "@string/$keyName" }?.second ?: return null
    return bool.removePrefix("@bool/").takeIf {
        pairs.all { (key, value) -> value != bool || key == "@string/$keyName" }
    }
}

internal fun turnOffBool(bools: Document, name: String): Boolean {
    val bool = bools.documentElement.childElements().firstOrNull { it.getAttribute("name") == name }
        ?: return false
    bool.textContent = "false"
    return true
}

/** The XML file that a `<meta-data>` entry in the manifest points to. */
internal fun metaDataXmlPath(manifest: Document, name: String): String? {
    val entries = manifest.getElementsByTagName("meta-data")
    return (0 until entries.length).map { entries.item(it) as Element }
        .firstOrNull { it.androidAttr("name") == name }
        ?.androidAttr("resource")
        ?.takeIf { it.startsWith("@xml/") }
        ?.let { "res/xml/${it.removePrefix("@xml/")}.xml" }
}

private fun ramblerFeatureSelectionResourcePatch(
    feature: RamblerFeature,
    description: String,
) = resourcePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedSettingsResourcePatch)

    execute {
        RamblerResourceStateStore.markSelected(this, feature)
    }
}

internal val ramblerWaveformResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.WAVEFORM,
    "Expose Hex waveform settings directly inside Gboard's Rambler voice typing screen.",
)
internal val ramblerCustomInstructionsResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.CUSTOM_INSTRUCTIONS,
    "Expose Custom instructions directly inside Gboard's Rambler voice typing screen.",
)
internal val ramblerPersonalDictionaryResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.PERSONAL_DICTIONARY,
    "Expose Use dictionary words toggle and Voice dictionary manager inside Gboard's Rambler voice typing screen.",
)
internal val ramblerContactNamesResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.CONTACT_NAMES,
    "Expose Contact names sync inside Gboard's Rambler voice typing screen.",
)
internal val ramblerCursorEditingResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.CURSOR_EDITING,
    "Expose Append-only dictation and Cursor-aware editing toggles inside Gboard's Rambler voice typing screen.",
)
internal val ramblerAppContextResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.APP_CONTEXT,
    "Expose App context toggle inside Gboard's Rambler voice typing screen.",
)
internal val ramblerProductivityToolsResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.PRODUCTIVITY_TOOLS,
    "Expose Hands-free voice actions, Snippets, Find/Replace, History, Auto retry, and Backup inside Gboard's Rambler voice typing screen.",
)
internal val ramblerWritingToolsResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.WRITING_TOOLS,
    "Expose AI Write (Writing Tools V2) prompt fix and saved custom instructions manager.",
)

internal const val DRAWABLE_ICON_HUB = "@drawable/ic_rambler_enh_hub"
internal const val DRAWABLE_ICON_GITHUB = "@drawable/ic_rambler_enh_github"
internal const val DRAWABLE_ICON_X = "@drawable/ic_rambler_enh_x"

internal fun ramblerPreferenceDrawableXmls(): Map<String, String> = linkedMapOf(
    "res/drawable/ic_rambler_enh_hub.xml" to """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="24dp"
            android:height="24dp"
            android:viewportWidth="24"
            android:viewportHeight="24"
            android:tint="?android:attr/colorControlNormal">
            <path
                android:fillColor="#FFFFFFFF"
                android:pathData="M4,10c-0.55,0 -1,0.45 -1,1v2c0,0.55 0.45,1 1,1s1,-0.45 1,-1v-2c0,-0.55 -0.45,-1 -1,-1zM8,6c-0.55,0 -1,0.45 -1,1v10c0,0.55 0.45,1 1,1s1,-0.45 1,-1V7c0,-0.55 -0.45,-1 -1,-1zM12,3c-0.55,0 -1,0.45 -1,1v16c0,0.55 0.45,1 1,1s1,-0.45 1,-1V4c0,-0.55 -0.45,-1 -1,-1zM16,7c-0.55,0 -1,0.45 -1,1v8c0,0.55 0.45,1 1,1s1,-0.45 1,-1V8c0,-0.55 -0.45,-1 -1,-1zM20,9.5c-0.55,0 -1,0.45 -1,1v3c0,0.55 0.45,1 1,1s1,-0.45 1,-1v-3c0,-0.55 -0.45,-1 -1,-1z" />
        </vector>
    """.trimIndent() + "\n",
    "res/drawable/ic_rambler_enh_github.xml" to """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="24dp"
            android:height="24dp"
            android:viewportWidth="24"
            android:viewportHeight="24"
            android:tint="?android:attr/colorControlNormal">
            <path
                android:fillColor="#FFFFFFFF"
                android:pathData="M12,2C6.477,2 2,6.484 2,12.017c0,4.425 2.865,8.18 6.839,9.504c0.5,0.092 0.682,-0.217 0.682,-0.483c0,-0.237 -0.008,-0.868 -0.013,-1.703c-2.782,0.605 -3.369,-1.343 -3.369,-1.343c-0.454,-1.158 -1.11,-1.466 -1.11,-1.466c-0.908,-0.62 0.069,-0.608 0.069,-0.608c1.003,0.07 1.531,1.032 1.531,1.032c0.892,1.53 2.341,1.088 2.91,0.832c0.092,-0.647 0.35,-1.088 0.636,-1.338c-2.22,-0.253 -4.555,-1.113 -4.555,-4.951c0,-1.093 0.39,-1.988 1.029,-2.688c-0.103,-0.253 -0.446,-1.272 0.098,-2.65c0,0 0.84,-0.27 2.75,1.026A9.564,9.564 0 0,1 12,6.844c0.85,0.004 1.705,0.115 2.504,0.337c1.909,-1.296 2.747,-1.027 2.747,-1.027c0.546,1.379 0.202,2.398 0.1,2.651c0.64,0.7 1.028,1.595 1.028,2.688c0,3.848 -2.339,4.695 -4.566,4.943c0.359,0.309 0.678,0.92 0.678,1.855c0,1.338 -0.012,2.419 -0.012,2.747c0,0.268 0.18,0.58 0.688,0.482A10.019,10.019 0 0,0 22,12.017C22,6.484 17.522,2 12,2z" />
        </vector>
    """.trimIndent() + "\n",
    "res/drawable/ic_rambler_enh_x.xml" to """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="24dp"
            android:height="24dp"
            android:viewportWidth="24"
            android:viewportHeight="24"
            android:tint="?android:attr/colorControlNormal">
            <path
                android:fillColor="#FFFFFFFF"
                android:pathData="M18.244,2.25h3.308l-7.227,8.26L22.827,21.75h-6.657l-5.214,-6.817L4.99,21.75H1.68l7.73,-8.835L1.254,2.25H8.08l4.713,6.231L18.244,2.25zM17.083,19.77h1.833L7.084,4.126H5.117L17.083,19.77z" />
        </vector>
    """.trimIndent() + "\n",
)

private fun writeRamblerPreferenceDrawables(context: ResourcePatchContext) {
    for ((path, xml) in ramblerPreferenceDrawableXmls()) {
        val target = context[path, false]
        target.parentFile?.mkdirs()
        target.writeText(xml, Charsets.UTF_8)
    }
}

internal fun addBundledStrings(context: ResourcePatchContext, wanted: (String) -> Boolean) {
    for ((folder, pairs) in loadBundledPatchStrings()) {
        val path = "res/$folder/strings.xml"
        if (folder != "values" && !context[path].isFile) continue
        context.document(path).use { doc ->
            pairs.filter { wanted(it.first) }.forEach { (name, value) -> ensureString(doc, name, value) }
        }
    }
}

internal fun loadBundledPatchStrings(): Map<String, List<Pair<String, String>>> {
    val stream = RamblerResourceStateStore::class.java.classLoader
        ?.getResourceAsStream("rambler-patch-strings.json")
    if (stream != null) {
        val type = object : com.google.gson.reflect.TypeToken<Map<String, Map<String, String>>>() {}.type
        val parsed: Map<String, Map<String, String>>? = stream.bufferedReader(Charsets.UTF_8).use { reader ->
            com.google.gson.Gson().fromJson(reader, type)
        }
        if (!parsed.isNullOrEmpty()) {
            return parsed.mapValues { (_, entries) -> entries.map { (k, v) -> k to v } }
        }
    }
    return mapOf(
        "values" to listOf(
            "rambler_section_hub" to "Rambler Enhancements",
            "rambler_enhancements_entry_title" to "Rambler Enhancements (abotmaker patches)",
            "rambler_enhancements_entry_summary" to
                "Waveforms, instructions, dictation behavior, voice actions, dictionary, stats, history, and backup",
            "rambler_enh_pref_hub_title" to "Open Rambler Enhancements",
            "rambler_enh_pref_github_title" to "Issues & feedback on GitHub",
            "rambler_enh_pref_github_summary" to
                "Report bugs, request features, or browse releases",
            "rambler_enh_pref_x_title" to "Want to pay?",
            "rambler_enh_pref_x_summary" to
                "Pay me by following on X (@akhileshutup)",
        ),
        "values-zh-rTW" to zhHantSettingsStrings(),
        "values-b+zh+Hant" to zhHantSettingsStrings(),
    )
}

private fun zhHantSettingsStrings(): List<Pair<String, String>> = listOf(
    "rambler_section_hub" to "Rambler 增強功能",
    "rambler_enhancements_entry_title" to "Rambler 增強功能 (abotmaker patches)",
    "rambler_enhancements_entry_summary" to "聲波動畫、自訂指示、聽寫行為、語音動作、語音辭典、統計、紀錄與備份",
    "rambler_enh_pref_hub_title" to "開啟 Rambler 增強功能",
    "rambler_enh_pref_github_title" to "GitHub 問題回報與意見回饋",
    "rambler_enh_pref_github_summary" to "回報錯誤、提出功能建議或瀏覽更新版本",
    "rambler_enh_pref_x_title" to "想贊助嗎？",
    "rambler_enh_pref_x_summary" to "在 X 追蹤 @akhileshutup 就是最好的支持",
)

internal fun injectExhaustiveJetsonVoicePreferences(
    screenDoc: Document,
    selected: Set<RamblerFeature>,
) {
    if (selected.isEmpty()) return

    val root = screenDoc.documentElement
    val categoryTag = root.preferredCategoryTag()
    val categoryKey = "rambler_enh_cat_enhancements"
    if (screenDoc.hasPreferenceKey(categoryKey)) return

    // Place our single clean category above Gboard's trailing Help & feedback PreferenceCategory.
    val anchor = root.childElements()
        .lastOrNull { el ->
            el.tagName.endsWith("PreferenceCategory") &&
                el.androidAttr("key")?.startsWith("rambler_enh_cat_") != true
        }

    fun openHubPreference(): Element? {
        val key = "rambler_enh_hub_entry"
        if (screenDoc.hasPreferenceKey(key)) return null
        val pref = screenDoc.createElement("Preference").apply {
            setAndroidAttr("key", key)
            setAndroidAttr("persistent", "false")
            setAndroidAttr("icon", DRAWABLE_ICON_HUB)
            setAndroidAttr("title", "@string/rambler_enh_pref_hub_title")
            setAndroidAttr("summary", "@string/rambler_enhancements_entry_summary")
        }
        val intent = screenDoc.createElement("intent").apply {
            setAndroidAttr("action", OPEN_SETTINGS_ACTION)
        }
        pref.appendChild(intent)
        return pref
    }

    fun externalLinkPreference(
        key: String,
        iconRes: String,
        titleRes: String,
        summaryRes: String,
        url: String,
    ): Element? {
        if (screenDoc.hasPreferenceKey(key)) return null
        val pref = screenDoc.createElement("Preference").apply {
            setAndroidAttr("key", key)
            setAndroidAttr("persistent", "false")
            setAndroidAttr("icon", iconRes)
            setAndroidAttr("title", titleRes)
            setAndroidAttr("summary", summaryRes)
        }
        val intent = screenDoc.createElement("intent").apply {
            setAndroidAttr("action", "android.intent.action.VIEW")
            setAndroidAttr("data", url)
        }
        pref.appendChild(intent)
        return pref
    }

    val rows = listOfNotNull(
        openHubPreference(),
        externalLinkPreference(
            key = "rambler_enh_github_issues_entry",
            iconRes = DRAWABLE_ICON_GITHUB,
            titleRes = "@string/rambler_enh_pref_github_title",
            summaryRes = "@string/rambler_enh_pref_github_summary",
            url = GITHUB_ISSUES_URL,
        ),
        externalLinkPreference(
            key = "rambler_enh_x_follow_entry",
            iconRes = DRAWABLE_ICON_X,
            titleRes = "@string/rambler_enh_pref_x_title",
            summaryRes = "@string/rambler_enh_pref_x_summary",
            url = X_PROFILE_URL,
        ),
    )
    if (rows.isEmpty()) return

    val category = screenDoc.createElement(categoryTag).apply {
        setAndroidAttr("key", categoryKey)
        setAndroidAttr("title", "@string/rambler_enhancements_entry_title")
    }
    rows.forEach(category::appendChild)
    if (anchor != null) {
        root.insertBefore(category, anchor)
    } else {
        root.appendChild(category)
    }
}

private fun Document.hasPreferenceKey(key: String): Boolean =
    findPreferenceElementByKey(key) != null

private fun Document.findPreferenceElementByKey(key: String): Element? {
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val el = all.item(i) as? Element ?: continue
        if (el.androidAttr("key") == key) {
            return el
        }
    }
    return null
}

private fun Element.containsPreferenceKey(key: String): Boolean {
    if (androidAttr("key") == key) return true
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val el = all.item(i) as? Element ?: continue
        if (el.androidAttr("key") == key) {
            return true
        }
    }
    return false
}

private fun Element.preferredCategoryTag(): String =
    childElements()
        .firstOrNull { it.tagName.endsWith("PreferenceCategory") }
        ?.tagName
        ?: "androidx.preference.PreferenceCategory"

internal fun registerSettingsActivity(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: throw PatchException("AndroidManifest.xml is missing <application>")

    val existing = application.childElements("activity").firstOrNull {
        it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS
    }
    val activity = existing ?: manifestDoc.createElement("activity").also(application::appendChild)
    activity.setAndroidAttr("name", SETTINGS_ACTIVITY_CLASS)
    activity.setAndroidAttr("exported", "false")
    activity.setAndroidAttr("theme", "@android:style/Theme.DeviceDefault.Settings")
    activity.setAndroidAttr("label", "@string/rambler_enhancements_entry_title")
    // Keep the focused sandbox editor attached when its window is resized by rotation.
    activity.setAndroidAttr("configChanges", "orientation|screenSize")

    val filter = activity.childElements("intent-filter").firstOrNull { f ->
        f.childElements("action").any { it.androidAttr("name") == OPEN_SETTINGS_ACTION }
    } ?: manifestDoc.createElement("intent-filter").also(activity::appendChild)

    if (filter.childElements("action").none { it.androidAttr("name") == OPEN_SETTINGS_ACTION }) {
        filter.appendChild(
            manifestDoc.createElement("action").apply {
                setAndroidAttr("name", OPEN_SETTINGS_ACTION)
            },
        )
    }
    if (filter.childElements("category").none { it.androidAttr("name") == "android.intent.category.DEFAULT" }) {
        filter.appendChild(
            manifestDoc.createElement("category").apply {
                setAndroidAttr("name", "android.intent.category.DEFAULT")
            },
        )
    }
}

/**
 * Lets the AI service be a server on the phone or the home network, such as Ollama. Those speak
 * plain http, which Gboard forbids for the whole app, and Android 17 also asks for a permission.
 * RamblerWritingToolsByokClient itself refuses plain http to any other address.
 */
internal fun allowOwnAiServer(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: throw PatchException("AndroidManifest.xml is missing <application>")
    application.setAndroidAttr("usesCleartextTraffic", "true")
    if (manifest.childElements("uses-permission").none { it.androidAttr("name") == LOCAL_NETWORK_PERMISSION }) {
        manifest.insertBefore(
            manifestDoc.createElement("uses-permission").apply {
                setAndroidAttr("name", LOCAL_NETWORK_PERMISSION)
            },
            application,
        )
    }
}

internal fun ensureLauncherQueries(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val existingQueries = manifest.childElements("queries").firstOrNull()
    val queries = existingQueries ?: manifestDoc.createElement("queries").also {
        val appEl = manifest.childElements("application").firstOrNull()
        if (appEl != null) {
            manifest.insertBefore(it, appEl)
        } else {
            manifest.appendChild(it)
        }
    }
    val hasLauncherIntent = queries.childElements("intent").any { intentEl ->
        intentEl.childElements("action").any { it.androidAttr("name") == "android.intent.action.MAIN" } &&
            intentEl.childElements("category").any { it.androidAttr("name") == "android.intent.category.LAUNCHER" }
    }
    if (!hasLauncherIntent) {
        val intentEl = manifestDoc.createElement("intent").apply {
            appendChild(
                manifestDoc.createElement("action").apply {
                    setAndroidAttr("name", "android.intent.action.MAIN")
                },
            )
            appendChild(
                manifestDoc.createElement("category").apply {
                    setAndroidAttr("name", "android.intent.category.LAUNCHER")
                },
            )
        }
        queries.appendChild(intentEl)
    }
}

internal fun injectSettingsEntryPreference(screenDoc: Document) {
    val root = screenDoc.documentElement
    if (screenDoc.hasPreferenceKey("rambler_enhancements_entry")) {
        return
    }

    val existingCategories = root.childElements()
        .filter { it.tagName.endsWith("PreferenceCategory") }
    val categoryTag = existingCategories.firstOrNull()?.tagName ?: "PreferenceCategory"
    val voiceInputDependency = existingCategories
        .firstNotNullOfOrNull { it.androidAttr("dependency") }

    val category = screenDoc.createElement(categoryTag).apply {
        setAndroidAttr("key", "rambler_enh_voice_entry_category")
        if (!voiceInputDependency.isNullOrBlank()) {
            setAndroidAttr("dependency", voiceInputDependency)
        }
    }
    val pref = screenDoc.createElement("Preference").apply {
        setAndroidAttr("key", "rambler_enhancements_entry")
        setAndroidAttr("persistent", "false")
        setAndroidAttr("icon", DRAWABLE_ICON_HUB)
        setAndroidAttr("title", "@string/rambler_enhancements_entry_title")
        setAndroidAttr("summary", "@string/rambler_enhancements_entry_summary")
    }
    val intent = screenDoc.createElement("intent").apply {
        setAndroidAttr("action", OPEN_SETTINGS_ACTION)
    }
    pref.appendChild(intent)
    category.appendChild(pref)
    root.appendChild(category)
}

internal fun ensureString(stringsDoc: Document, name: String, value: String) {
    val root = stringsDoc.documentElement
    if (root.childElements("string").any { it.getAttribute("name") == name }) {
        return
    }
    root.appendChild(
        stringsDoc.createElement("string").apply {
            setAttribute("name", name)
            textContent = value
        },
    )
}

internal fun Element.childElements(tagName: String? = null): List<Element> {
    val result = mutableListOf<Element>()
    val children = childNodes
    for (i in 0 until children.length) {
        val child = children.item(i) as? Element ?: continue
        if (tagName == null || child.tagName == tagName) {
            result.add(child)
        }
    }
    return result
}

internal fun Element.androidAttr(localName: String): String? {
    val ns = getAttributeNS(ANDROID_NS, localName)
    if (ns.isNotBlank()) return ns
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

internal fun Element.setAndroidAttr(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}
