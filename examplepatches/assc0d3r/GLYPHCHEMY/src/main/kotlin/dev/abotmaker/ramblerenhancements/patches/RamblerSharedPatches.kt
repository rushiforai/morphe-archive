package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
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
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import dev.jason.gboardpatches.patches.gboard.shared.*
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
internal const val VERIFIED_GBOARD_18_8_3_VERSION = "18.8.3.1022711984-release-arm64-v8a"
internal const val VERIFIED_GBOARD_VERSION = "18.5.4.993608717-release-arm64-v8a"
internal const val EXPERIMENTAL_GBOARD_VERSION = "18.8.0.1022711984-arm64-v8a"
internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(
            version = VERIFIED_GBOARD_18_8_3_VERSION,
            isExperimental = false,
            description = "Verified target (works alongside Gboard Patches / GboardWu 5.0+).",
        ),
        AppTarget(
            version = VERIFIED_GBOARD_VERSION,
            isExperimental = false,
            description = "Verified target (works alongside Gboard Patches / GboardWu 4.7.x).",
        ),
        AppTarget(
            version = "18.8.1.1022711984-arm64-v8a",
            isExperimental = true,
            description = "Glyphchemy 18.8.1 fork target.",
        ),
        AppTarget(
            version = "18.8.3.1022711984-arm64-v8a",
            isExperimental = false,
            description = "Glyphchemy 18.8.3 fork target.",
        ),
    ),
)

/**
 * Compatibility for the Rambler patches that have been proven to apply on the 18.8.1 fork target.
 *
 * [COMPATIBILITY_GBOARD] keeps 18.8.1 experimental, and the published inventory only lists stable
 * targets when a compatibility has any, so patches using it advertise 18.5.4 alone. These patches
 * resolve their targets dynamically and apply on 18.8.1, so 18.8.1 is stable here; 18.8.0 stays
 * experimental and 18.5.4 remains the verified upstream target.
 */
internal val FORK_COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = GBOARD_PACKAGE,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(
            version = VERIFIED_GBOARD_VERSION,
            isExperimental = false,
            description = "Verified target (works alongside Gboard Patches / GboardWu).",
        ),
        AppTarget(
            version = EXPERIMENTAL_GBOARD_VERSION,
            isExperimental = true,
            description = "Experimental standalone target (without Gboard Patches).",
        ),
        AppTarget(
            version = "18.8.1.1022711984-arm64-v8a",
            isExperimental = false,
            description = "Glyphchemy 18.8.1 fork target.",
        ),
        AppTarget(
            version = "18.8.3.1022711984-arm64-v8a",
            isExperimental = false,
            description = "Glyphchemy 18.8.3 fork target.",
        ),
        AppTarget(
            version = "18.8.3.1022711984-release-arm64-v8a",
            isExperimental = false,
            description = "Glyphchemy 18.8.3 release target.",
        ),
    ),
)

internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val OPEN_SETTINGS_ACTION = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"
internal const val SETTINGS_ACTIVITY_CLASS =
    "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
internal const val DYNAMIC_CONFIG_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerDynamicConfig;"
internal const val FLAG_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;"
internal const val CONTACTS_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerContactsRuntime;"
internal const val ROW_SWIPE_UNDO_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerRowSwipeRuntime;"
internal const val HINGLISH_LAYOUT_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerHinglishLayoutRuntime;"
internal const val WAVEFORM_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;"
internal const val LEGACY_WAVEFORM_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerLegacyWaveformRuntime;"
internal const val PREF_LAUNCHER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPreferenceLauncher;"
internal const val CUSTOM_INSTR_RULES_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerCustomInstructionRules;"
internal const val SCRIPT_OUTPUT_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerScriptOutput;"
internal const val TEXT_PIPELINE_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerTextPipeline;"
internal const val DICTATION_STATS_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerDictationStats;"
internal const val DICTATION_SOUNDS_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerDictationSounds;"
internal const val VOICE_SOUND_MANAGER_TYPE =
    "Lcom/google/android/inputmethod/latin/dictation/VoiceSoundManager;"
internal const val TOOLBAR_ACCESS_POINT_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerToolbarAccessPoint;"
internal const val SPACEBAR_TRIGGER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerSpacebarTrigger;"
internal const val AT_MENTION_STRIP_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerAtMentionStripRuntime;"
internal const val LEARNED_FIXES_TRACKER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerLearnedFixesTracker;"
internal const val PATCHES_HOST_BRIDGE_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPatchesHostBridge;"
internal const val WIDGET_THEME_HELPER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerWidgetThemeHelper;"
internal const val CLOSE_BUTTON_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerCloseButton;"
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
    RAMBLER_EXTRAS,
    HIDDEN_FLAGS,
    AT_MENTION_SUGGESTIONS,
    AMOLED_DARK_KEYBOARD,
    CLIPBOARD_REORDER,
    FULL_TRANSCRIPT_CHIP,
    VERBATIM_MODE,
    ROW_SWIPE_UNDO,
    UNLIMITED_UNDO,
    ACCESSIBILITY_MENU_FIX,
    SCRIPT_POLICY,
    PHONETIC_ENGINE,
    HINGLISH_LAYOUT,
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
    var scriptOutputHooked: Boolean = false
    var scriptPolicyRuleHooked: Boolean = false
    var phoneticEngineHookInstalled: Boolean = false
    var hinglishLayoutHooksInstalled: Boolean = false
    var minimizeKeyboardButtonHooked: Boolean = false
    var rotationGraceHooked: Boolean = false
    var collapsedWidgetThemeTargets: CollapsedWidgetThemeTargets? = null
    var activateHookTargets: ActivateHookTargets? = null
    var commitPipelineTargets: CommitPipelineTargets? = null
    var voiceLifecycleTargets: VoiceLifecycleTargets? = null
    var accessPointTargets: AccessPointTargets? = null
    var spacebarTriggerTargets: SpacebarTriggerTargets? = null
    var nativeAtMentionTargets: NativeAtMentionTargets? = null
    var writingToolsTargets: WritingToolsTargets? = null
    var learnedFixesTargets: LearnedFixesTargets? = null
    var voiceSettingsVisibilityTargets: VoiceSettingsVisibilityTargets? = null
    var appStartupTargets: AppStartupTargets? = null
    var agenticCtorHooked: Boolean = false
    var livePreviewHooked: Boolean = false
    var undoExtensionTargets: UndoExtensionTargets? = null
    var rowSwipeTouchHookInstalled: Boolean = false
}

internal data class NativeAtMentionTargets(
    val imeActiveBundleMethod: String,
    val textCandidatesUpdatedMethod: String,
    val bundleWrapperField: String,
    val wrapperControllerField: String,
    val wrapperActiveMethod: String,
    val controllerAppendMethod: String,
    val candidateClass: String,
    val candidateBuilderClass: String,
)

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

        val needsFlags = state.selectedFeatures.any {
            it == RamblerFeature.CUSTOM_INSTRUCTIONS ||
                it == RamblerFeature.PERSONAL_DICTIONARY ||
                it == RamblerFeature.CURSOR_EDITING ||
                it == RamblerFeature.APP_CONTEXT ||
                it == RamblerFeature.PRODUCTIVITY_TOOLS ||
                it == RamblerFeature.WRITING_TOOLS ||
                it == RamblerFeature.RAMBLER_EXTRAS ||
                it == RamblerFeature.HIDDEN_FLAGS ||
                it == RamblerFeature.AT_MENTION_SUGGESTIONS ||
                it == RamblerFeature.VERBATIM_MODE ||
                it == RamblerFeature.UNLIMITED_UNDO
        }

        if (needsFlags) {
            val flags = state.flagTargets ?: RamblerDynamicResolver.resolveFlagTargets(this).also {
                state.flagTargets = it
            }
            installConflictFreeFlagHook(flags)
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

        val needsPrefs = RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures ||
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
        if (RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures ||
            RamblerFeature.SCRIPT_POLICY in state.selectedFeatures
        ) {
            val scriptOutput = RamblerDynamicResolver.resolveScriptOutputTarget(this)
            if (scriptOutput != null) {
                installScriptOutputHook(scriptOutput)
                state.scriptOutputHooked = true
                if (scriptOutput.ruleInsertIndex != null) state.scriptPolicyRuleHooked = true
                RamblerDynamicResolver.resolveScriptSpeechLocaleTarget(this)
                    ?.let(::installScriptSpeechLocaleHook)
            }
        }

        val needsActivateHook =
            RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures ||
                RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
                RamblerFeature.PHONETIC_ENGINE in state.selectedFeatures
        if (needsActivateHook) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val activateTargets = RamblerDynamicResolver.resolveActivateHookTargets(agentic.extensionClass)
            state.activateHookTargets = activateTargets
            installExtensionActivateHook(activateTargets)
        }

        val needsCommitPipeline =
            RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
                RamblerFeature.PHONETIC_ENGINE in state.selectedFeatures
        if (needsCommitPipeline) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val spacing = state.appendSpacingTargets
                ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, agentic.extensionClass)
                    .also { state.appendSpacingTargets = it }
            val pipelineTargets = RamblerDynamicResolver.resolveCommitPipelineTargets(this, spacing)
            state.commitPipelineTargets = pipelineTargets
            installCommitPipelineHook(pipelineTargets)
            if (RamblerFeature.PHONETIC_ENGINE in state.selectedFeatures) {
                state.phoneticEngineHookInstalled = true
            }
            if (RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures) {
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
                }
            }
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
                installSpacebarTriggerHooks(agenticForSpacebar, spacebarTargets, closeButton != null)
            }
        }

        if (agenticForSpacebar != null) {
            val lifecycleTargets = state.voiceLifecycleTargets
                ?: runCatching {
                    RamblerDynamicResolver.resolveVoiceLifecycleTargets(this, agenticForSpacebar.extensionClass)
                }.getOrNull()?.also { state.voiceLifecycleTargets = it }
            if (lifecycleTargets != null) {
                state.livePreviewHooked = runCatching {
                    installRamblerLivePreviewHooks(
                        this,
                        agenticForSpacebar.extensionClass,
                        lifecycleTargets,
                    )
                }.onFailure { err ->
                    System.err.println("[RamblerLivePreview] Hook failed: $err")
                }.getOrElse { false }
            }
        }

        if (RamblerFeature.AT_MENTION_SUGGESTIONS in state.selectedFeatures) {
            state.nativeAtMentionTargets = installAtMentionLifecycleHooks(this)
        }

        if (RamblerFeature.WRITING_TOOLS in state.selectedFeatures) {
            state.writingToolsTargets = installWritingToolsHooks(this)
        }

        if (RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures) {
            if (!installRowSwipeUndoTouchHook(this, state)) {
                throw PatchException(
                    "FAIL-CLOSED: SoftKeyboardView not found; cannot install Row Swipe Undo & Redo touch hook.",
                )
            }
            val undoTargets = state.undoExtensionTargets
                ?: resolveRowSwipeUndoExtensionTargets(this)?.also {
                    state.undoExtensionTargets = it
                }
            if (undoTargets == null) {
                throw PatchException(
                    "FAIL-CLOSED: Could not resolve Gboard UndoExtension for Row Swipe Undo & Redo.",
                )
            }
            installRowSwipeUndoExtensionHook(undoTargets)
        }

        rewriteDynamicConfigClinit(state)
    }
}

internal fun installAtMentionLifecycleHooks(context: BytecodePatchContext): NativeAtMentionTargets {
    val inputViewType = "Lcom/google/android/libraries/inputmethod/inputview/InputView;"
    var imeClassType: String? = null
    var inputViewFieldName: String? = null
    val classByType = hashMapOf<String, ClassDef>()
    var inputBundleClass: ClassDef? = null

    context.classDefForEach { cls ->
        classByType[cls.type] = cls
        val field = cls.instanceFields.firstOrNull { it.type == inputViewType }
        if (field != null) {
            val hasStart = cls.methods.any {
                it.name == "onStartInputView" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
                    it.returnType == "V"
            }
            val hasSel = cls.methods.any {
                it.name == "onUpdateSelection" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("I", "I", "I", "I", "I", "I") &&
                    it.returnType == "V"
            }
            val hasHidden = cls.methods.any {
                it.name == "onWindowHidden" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            if (hasStart && hasSel && hasHidden) {
                if (imeClassType != null) {
                    throw PatchException(
                        "FAIL-CLOSED: Multiple InputMethodService classes own InputView field: $imeClassType and ${cls.type}",
                    )
                }
                imeClassType = cls.type
                inputViewFieldName = field.name
            }
        }
        val hasInputBundleTag = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? StringReference)?.string == "InputBundle.activate"
            } == true
        }
        if (hasInputBundleTag) {
            if (inputBundleClass != null && inputBundleClass!!.type != cls.type) {
                throw PatchException(
                    "FAIL-CLOSED: Multiple InputBundle classes found: ${inputBundleClass!!.type} and ${cls.type}",
                )
            }
            inputBundleClass = cls
        }
    }
    // 18.8.x moved the "InputBundle.activate" tag off the class that actually carries the
    // candidate update. When the tagged class has no usable update method, fall back to the
    // class whose shape proves it (wrapper field + shows-candidates call + appending controller).
    if (inputBundleClass == null || inputBundleClass!!.methods.none { method ->
            isInputBundleCandidate(method, inputBundleClass!!.type, classByType)
        }
    ) {
        val shaped = classByType.values.filter { cls ->
            cls.methods.any { method -> isInputBundleCandidate(method, cls.type, classByType) }
        }
        if (shaped.size > 1) {
            throw PatchException(
                "FAIL-CLOSED: Multiple InputBundle-shaped classes found: " +
                    shaped.joinToString { it.type },
            )
        }
        shaped.firstOrNull()?.let { inputBundleClass = it }
    }
    val resolvedClass = imeClassType
        ?: throw PatchException("FAIL-CLOSED: Could not find InputMethodService class with $inputViewType field")
    val resolvedField = inputViewFieldName!!
    val imeClass = context.mutableClassDefBy(resolvedClass)
    installAtMentionLifecycleHooksOnClass(
        imeClass = imeClass,
        inputViewFieldRef = "$resolvedClass->$resolvedField:$inputViewType",
    )

    val bundleDef = inputBundleClass
        ?: throw PatchException("FAIL-CLOSED: Could not locate Gboard InputBundle class for native @mention strip")
    val bundleType = bundleDef.type

    // 1. Resolve InputBundle.textCandidatesUpdated(Z)V (K) + wrapper/controller/candidate types
    // Uniquely identified on InputBundle as the (Z)V method that calls wrapper.p()Z and controller.l(Z)V.
    val textCandidatesMethod = bundleDef.methods.firstOrNull { m ->
        isInputBundleCandidate(m, bundleType, classByType)
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not find InputBundle.textCandidatesUpdated(Z)V on $bundleType",
    )

    val tcInsns = textCandidatesMethod.implementation!!.instructions.toList()
    val bundleWrapperFieldRef = tcInsns.mapNotNull { insn ->
        if (insn.opcode == Opcode.IGET_OBJECT) {
            val f = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? FieldReference
            if (f != null && f.definingClass == bundleType) f else null
        } else {
            null
        }
    }.firstOrNull() ?: throw PatchException(
        "FAIL-CLOSED: Could not resolve KeyboardWrapper field in $bundleType->${textCandidatesMethod.name}",
    )
    val wrapperType = bundleWrapperFieldRef.type
    val wrapperControllerFieldRef = tcInsns.mapNotNull { insn ->
        if (insn.opcode == Opcode.IGET_OBJECT) {
            val f = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? FieldReference
            if (f != null && f.definingClass == wrapperType) f else null
        } else {
            null
        }
    }.firstOrNull() ?: throw PatchException(
        "FAIL-CLOSED: Could not resolve candidate controller field on $wrapperType",
    )
    val wrapperActiveMethodRef = tcInsns.mapNotNull { insn ->
        if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
            val m = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            if (m != null && m.definingClass == wrapperType && m.parameterTypes.isEmpty() && m.returnType == "Z") {
                m
            } else {
                null
            }
        } else {
            null
        }
    }.firstOrNull()

    val controllerType = wrapperControllerFieldRef.type
    val controllerDef = classByType[controllerType]
        ?: throw PatchException("FAIL-CLOSED: Missing candidate controller class $controllerType")
    val appendMethod = controllerDef.methods.singleOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes[0].toString() == "Ljava/util/List;" &&
            m.parameterTypes[1].toString().startsWith("L") &&
            m.parameterTypes[2].toString() == "Z"
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not find appendTextCandidates(List, Candidate, Z)V on $controllerType",
    )
    val candidateType = appendMethod.parameterTypes[1].toString()
    val candidateDef = classByType[candidateType]
        ?: throw PatchException("FAIL-CLOSED: Missing Candidate class $candidateType")
    val builderType = candidateDef.methods.singleOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString().startsWith("L")
    }?.parameterTypes?.single()?.toString()
        ?: throw PatchException("FAIL-CLOSED: Could not find Candidate(Builder) constructor on $candidateType")

    // 2. Resolve IKeyboardDelegate.requestCandidates(IZ)V (pbo.aa)
    fun hasBundleField(cls: ClassDef): Boolean {
        var cur: ClassDef? = cls
        var hops = 0
        while (cur != null && hops < 5) {
            if (cur.instanceFields.any { it.type == bundleType }) return true
            cur = classByType[cur.superclass]
            hops++
        }
        return false
    }
    val delegateMatches = mutableListOf<Pair<ClassDef, com.android.tools.smali.dexlib2.iface.Method>>()
    for (cls in classByType.values) {
        if (!hasBundleField(cls)) continue
        for (m in cls.methods) {
            if (m.parameterTypes.map { it.toString() } == listOf("I", "Z") && m.returnType == "V") {
                val callsImeReq = m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_INTERFACE && run {
                        val mr = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                        mr != null &&
                            mr.parameterTypes.map { it.toString() } == listOf("I", "Z") &&
                            mr.returnType == "V"
                    }
                } == true
                if (callsImeReq) {
                    delegateMatches.add(cls to m)
                }
            }
        }
    }
    val (delegateClassDef, requestCandidatesMethod) = delegateMatches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: Expected 1 IKeyboardDelegate.requestCandidates(IZ)V referencing $bundleType, found ${delegateMatches.size}",
        )

    // 3. Resolve GoogleInputMethodService.getActiveInputBundle()Lpbh; and handleEvent(Lohe;)Z
    val activeBundleMethod = imeClass.methods.singleOrNull { m ->
        m.parameterTypes.isEmpty() && m.returnType == bundleType
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not find getActiveInputBundle()$bundleType on ${imeClass.type}",
    )

    val handleEventMethod = imeClass.methods.singleOrNull { m ->
        m.returnType == "Z" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString().startsWith("L") &&
            (m.implementation?.instructions?.size ?: 0) > 100 &&
            run {
                val eventCls = classByType[m.parameterTypes[0].toString()]
                eventCls?.instanceFields?.any { it.name == "b" && it.type.startsWith("[L") } == true
            }
    } ?: throw PatchException(
        "FAIL-CLOSED: Could not find handleEvent(Event)Z on ${imeClass.type}",
    )

    // 4. Install the 3 native suggestion-strip hooks (all idempotent)
    val mutableBundle = context.mutableClassDefBy(bundleType)
    val mutableTcMethod = mutableBundle.methods.single {
        it.name == textCandidatesMethod.name &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
            it.returnType == "V"
    }
    installNativeTextCandidatesUpdatedHook(mutableTcMethod)

    val mutableDelegate = context.mutableClassDefBy(delegateClassDef.type)
    val mutableReqMethod = mutableDelegate.methods.single {
        it.name == requestCandidatesMethod.name &&
            it.parameterTypes.map { p -> p.toString() } == listOf("I", "Z") &&
            it.returnType == "V"
    }
    installNativeRequestCandidatesHook(mutableReqMethod)

    installNativeHandleEventHook(handleEventMethod)

    return NativeAtMentionTargets(
        imeActiveBundleMethod = activeBundleMethod.name,
        textCandidatesUpdatedMethod = textCandidatesMethod.name,
        bundleWrapperField = bundleWrapperFieldRef.name,
        wrapperControllerField = wrapperControllerFieldRef.name,
        wrapperActiveMethod = wrapperActiveMethodRef?.name ?: "p",
        controllerAppendMethod = appendMethod.name,
        candidateClass = candidateType.removePrefix("L").removeSuffix(";").replace('/', '.'),
        candidateBuilderClass = builderType.removePrefix("L").removeSuffix(";").replace('/', '.'),
    )
}

internal fun installNativeTextCandidatesUpdatedHook(method: MutableMethod) {
    val insns = method.implementation?.instructions
        ?: throw PatchException("textCandidatesUpdated has no implementation")
    val alreadyHooked = insns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->onTextCandidatesUpdated") == true
    }
    if (alreadyHooked) return
    method.addInstructions(
        0,
        """
        invoke-static {p0, p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onTextCandidatesUpdated(Ljava/lang/Object;Z)Z
        move-result p1
        """.trimIndent(),
    )
}

internal fun installNativeRequestCandidatesHook(method: MutableMethod) {
    val insns = method.implementation?.instructions
        ?: throw PatchException("requestCandidates has no implementation")
    val alreadyHooked = insns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->trySupplyNativeCandidatesFromDelegate") == true
    }
    if (alreadyHooked) return
    method.addInstructionsWithLabels(
        0,
        """
        invoke-static {p0, p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->trySupplyNativeCandidatesFromDelegate(Ljava/lang/Object;I)Z
        move-result v0
        if-eqz v0, :rambler_stock_request_candidates
        return-void
        """.trimIndent(),
        ExternalLabel("rambler_stock_request_candidates", method.getInstruction(0)),
    )
}

internal fun installNativeHandleEventHook(method: MutableMethod) {
    val insns = method.implementation?.instructions
        ?: throw PatchException("handleEvent has no implementation")
    val alreadyHooked = insns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->tryHandleNativeCandidateEvent") == true
    }
    if (alreadyHooked) return
    method.addInstructionsWithLabels(
        0,
        """
        invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->tryHandleNativeCandidateEvent(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :rambler_stock_handle_event
        const/4 v0, 0x1
        return v0
        """.trimIndent(),
        ExternalLabel("rambler_stock_handle_event", method.getInstruction(0)),
    )
}

internal fun installAtMentionLifecycleHooksOnClass(
    imeClass: MutableClass,
    inputViewFieldRef: String,
) {
    val helperName = "ramblerAtMentionSelection"
    val helperRef = "${imeClass.type}->$helperName(II)V"

    // 1. Hook onStartInputView right after any leading invoke-static hooks (e.g. Manual Incognito)
    val onStart = imeClass.methods.single {
        it.name == "onStartInputView" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
            it.returnType == "V"
    }
    val startInsns = onStart.implementation?.instructions
        ?: throw PatchException("onStartInputView has no implementation")
    val alreadyHasStart = startInsns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->onInputViewStarted") == true
    }
    if (!alreadyHasStart) {
        var insertAt = 0
        while (insertAt < startInsns.size &&
            (startInsns[insertAt].opcode == Opcode.INVOKE_STATIC ||
                startInsns[insertAt].opcode == Opcode.INVOKE_STATIC_RANGE)
        ) {
            insertAt++
        }
        onStart.addInstructions(
            insertAt,
            "invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewStarted(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V",
        )
    }

    // 2. Add private helper and hook onUpdateSelection after any leading invoke-direct helper (e.g. Calculator)
    imeClass.addHelperMethodIfMissing(
        name = helperName,
        parameterTypes = listOf("I", "I"),
        returnType = "V",
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        registerCount = 4,
        body = """
            iget-object v0, p0, $inputViewFieldRef
            invoke-static {p0, v0, p1, p2}, $AT_MENTION_STRIP_RUNTIME_TYPE->onSelectionUpdated(Ljava/lang/Object;Landroid/view/View;II)V
            return-void
        """.trimIndent(),
    )
    val onUpdate = imeClass.methods.single {
        it.name == "onUpdateSelection" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("I", "I", "I", "I", "I", "I") &&
            it.returnType == "V"
    }
    val updateInsns = onUpdate.implementation?.instructions
        ?: throw PatchException("onUpdateSelection has no implementation")
    val alreadyHasUpdate = updateInsns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString() == helperRef
    }
    if (!alreadyHasUpdate) {
        var insertAt = 0
        while (insertAt < updateInsns.size &&
            (updateInsns[insertAt].opcode == Opcode.INVOKE_DIRECT ||
                updateInsns[insertAt].opcode == Opcode.INVOKE_DIRECT_RANGE)
        ) {
            insertAt++
        }
        val useRange = (onUpdate.implementation?.registerCount ?: 8) > 16
        if (useRange) {
            throw PatchException("FAIL-CLOSED: Unexpected registerCount > 16 in ${imeClass.type}->onUpdateSelection")
        }
        onUpdate.addInstructions(
            insertAt,
            "invoke-direct {p0, p3, p4}, $helperRef",
        )
    }

    // 3. Hook onWindowHidden at entry
    val onHidden = imeClass.methods.single {
        it.name == "onWindowHidden" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    val hiddenInsns = onHidden.implementation?.instructions
        ?: throw PatchException("onWindowHidden has no implementation")
    val alreadyHasHidden = hiddenInsns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->onInputWindowHidden") == true
    }
    if (!alreadyHasHidden) {
        onHidden.addInstructions(
            0,
            "invoke-static {}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputWindowHidden()V",
        )
    }
}

internal fun installScriptOutputHook(target: ScriptOutputTarget) {
    val ruleInsertIndex = target.ruleInsertIndex
    val ruleRegister = target.ruleRegister
    val languagesRegister = target.languagesRegister
    if (ruleInsertIndex != null && ruleRegister != null && languagesRegister != null) {
        // Choose the language-requirements rule from the enabled languages and the user's
        // Script Policy mode before Gboard substitutes {HINGLISH_OVERRIDE_RULE}.
        target.method.addInstructions(
            ruleInsertIndex + 1,
            """
            invoke-static {v$ruleRegister, v$languagesRegister}, $SCRIPT_OUTPUT_TYPE->selectOverrideRule(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$ruleRegister
            """.trimIndent(),
        )
    }
    val register = "v${target.templateRegister}"
    target.method.addInstructions(
        target.insertIndex,
        """
        invoke-static/range {$register .. $register}, $SCRIPT_OUTPUT_TYPE->applyPreference(Ljava/lang/String;)Ljava/lang/String;
        move-result-object $register
        """.trimIndent(),
    )
}

private fun installScriptSpeechLocaleHook(target: ScriptSpeechLocaleTarget) {
    val helper = "morpheRamblerSelectSpeechLocale"
    val parameters = target.stockLookup.parameterTypes.map(CharSequence::toString) + "Z"
    val returnType = target.stockLookup.returnType
    target.owner.addHelperMethodIfMissing(
        helper,
        parameters,
        returnType,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        4,
        """
        if-eqz p2, :stock
        invoke-static {p0}, $SCRIPT_OUTPUT_TYPE->isNativeScriptPreferred(Landroid/content/Context;)Z
        move-result v0
        if-eqz v0, :stock
        invoke-static {p0}, ${target.keyboardLookup}
        move-result-object v0
        if-eqz v0, :stock
        invoke-virtual {v0}, ${target.toLocale}
        move-result-object v0
        invoke-static {v0}, $SCRIPT_OUTPUT_TYPE->nativeHindiSpeechLocale(Ljava/util/Locale;)Ljava/util/Locale;
        move-result-object v0
        if-eqz v0, :stock
        invoke-static {v0}, ${target.fromLocale}
        move-result-object v0
        invoke-virtual {p1, v0}, ${target.acceptsSpeechLocale}
        move-result p2
        if-eqz p2, :stock
        return-object v0

        :stock
        invoke-static {p0, p1}, ${target.stockLookup}
        move-result-object v0
        return-object v0
        """,
    )
    val registers = target.argumentRegisters.joinToString { "v$it" }
    val descriptor = parameters.joinToString("")
    target.sessionMethod.replaceInstruction(
        target.lookupIndex,
        "invoke-static {$registers}, ${target.owner.type}->$helper($descriptor)$returnType",
    )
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
            edits += ErrorEdit(
                0,
                false,
                "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorBegin()V",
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
    addHelper(clear, 2, """
        iget-object v0, p0, ${targets.rootField}
        invoke-static {v0}, $CLOSE_BUTTON_TYPE->clear(Landroid/view/ViewGroup;)V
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
            invoke-static {p1}, $SPACEBAR_TRIGGER_TYPE->onKeyboardTouchEvent(Landroid/view/MotionEvent;)V
            invoke-direct {p0, p1}, ${softKeyboardClass.type}->$dispatchTouchHelperName(Landroid/view/MotionEvent;)Z
            move-result v0
            return v0
            """.trimIndent(),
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
    rewriteDynamicConfigClinitOnClass(configClass, state)
}

internal fun rewriteDynamicConfigClinitOnClass(
    configClass: MutableClass,
    state: RamblerPatchRunState,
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

    fun putInt(fieldName: String, value: Int) {
        sb.appendLine("const v0, 0x${Integer.toHexString(value)}")
        sb.appendLine("sput v0, $DYNAMIC_CONFIG_TYPE->$fieldName:I")
    }

    // Selected feature gates
    putBool("FEATURE_WAVEFORM", RamblerFeature.WAVEFORM in state.selectedFeatures)
    putBool("FEATURE_CUSTOM_INSTRUCTIONS", RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures)
    putBool("FEATURE_SCRIPT_OUTPUT", state.scriptOutputHooked)
    putBool("FEATURE_PERSONAL_DICTIONARY", RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures)
    putBool("FEATURE_CONTACT_NAMES", RamblerFeature.CONTACT_NAMES in state.selectedFeatures)
    putBool("FEATURE_CURSOR_EDITING", RamblerFeature.CURSOR_EDITING in state.selectedFeatures)
    putBool("FEATURE_APP_CONTEXT", RamblerFeature.APP_CONTEXT in state.selectedFeatures)
    putBool("FEATURE_PRODUCTIVITY_TOOLS", RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures)
    putBool("FEATURE_WRITING_TOOLS", RamblerFeature.WRITING_TOOLS in state.selectedFeatures)
    putBool("FEATURE_RAMBLER_EXTRAS", RamblerFeature.RAMBLER_EXTRAS in state.selectedFeatures)
    putBool("FEATURE_HIDDEN_FLAGS", RamblerFeature.HIDDEN_FLAGS in state.selectedFeatures)
    putBool("FEATURE_AT_MENTION_SUGGESTIONS", RamblerFeature.AT_MENTION_SUGGESTIONS in state.selectedFeatures)
    putBool("FEATURE_AMOLED_DARK_KEYBOARD", RamblerFeature.AMOLED_DARK_KEYBOARD in state.selectedFeatures)
    putBool("FEATURE_CLIPBOARD_REORDER", RamblerFeature.CLIPBOARD_REORDER in state.selectedFeatures)
    putBool("FEATURE_FULL_TRANSCRIPT_CHIP", RamblerFeature.FULL_TRANSCRIPT_CHIP in state.selectedFeatures)
    putBool("FEATURE_VERBATIM_MODE", RamblerFeature.VERBATIM_MODE in state.selectedFeatures)
    putBool(
        "FEATURE_ROW_SWIPE_UNDO",
        RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures && state.rowSwipeTouchHookInstalled,
    )
    putBool("FEATURE_UNLIMITED_UNDO", RamblerFeature.UNLIMITED_UNDO in state.selectedFeatures)
    putBool("FEATURE_ACCESSIBILITY_MENU_FIX", RamblerFeature.ACCESSIBILITY_MENU_FIX in state.selectedFeatures)
    putBool(
        "FEATURE_SCRIPT_POLICY",
        RamblerFeature.SCRIPT_POLICY in state.selectedFeatures && state.scriptPolicyRuleHooked,
    )
    putBool(
        "FEATURE_PHONETIC_ENGINE",
        RamblerFeature.PHONETIC_ENGINE in state.selectedFeatures && state.phoneticEngineHookInstalled,
    )
    putBool(
        "FEATURE_HINGLISH_LAYOUT",
        RamblerFeature.HINGLISH_LAYOUT in state.selectedFeatures && state.hinglishLayoutHooksInstalled,
    )
    putInt("HINGLISH_ZWNJ_VIEW_ID", 0x7F0B0006)
    putBool("FEATURE_LIVE_PREVIEW", state.livePreviewHooked)
    putBool("FEATURE_MINIMIZE_KEYBOARD_BUTTON", state.minimizeKeyboardButtonHooked)
    putBool("FEATURE_ROTATION_GRACE", state.rotationGraceHooked)

    // Flag bindings (resolved or 18.5.4 defaults)
    val flags = state.flagTargets
    putStr("FLAG_NAME_FIELD", flags?.flagNameField ?: "a")
    putStr("FLAG_RECOMPUTE_METHOD", flags?.recomputeMethod?.name ?: "x")
    putStr("FLAG_NOTIFY_METHOD", flags?.notifyMethod ?: "t")
    putStr("FLAG_MANAGER_CLASS", flags?.flagManagerClass?.ifEmpty { null } ?: "okf")
    putStr("FLAG_EDITOR_FACTORY_METHOD", flags?.flagEditorFactoryMethod?.ifEmpty { null } ?: "g")
    putStr("FLAG_LAYER_ENUM_CLASS", flags?.flagLayerEnumClass?.ifEmpty { null } ?: "olk")
    putStr("FLAG_EDITOR_SET_BOOL_METHOD", flags?.flagEditorSetBoolMethod?.ifEmpty { null } ?: "e")

    // Waveform bindings (resolved or 18.5.4 defaults)
    val wf = state.waveformTargets
    putStr("DRAWABLE_SHADER_FIELD", wf?.drawableShaderField ?: "e")
    putStr("DRAWABLE_CORNER_RADIUS_FIELD", wf?.drawableCornerRadiusField ?: "h")
    putStr("SHADER_PROCESSING_FIELD", wf?.shaderProcessingField ?: "l")
    putStr("SHADER_COLLAPSING_FIELD", wf?.shaderCollapsingField ?: "i")
    putStr("SHADER_EXIT_FADE_FIELD", wf?.shaderExitFadeField ?: "j")
    putStr("SHADER_GLOBAL_ALPHA_FIELD", wf?.shaderGlobalAlphaField ?: "o")
    putStr("LEGACY_CONTROLLER_VIEW_FIELD", wf?.legacyViewField ?: "e")

    // MUSE_STATS / Protobuf bindings (resolved or 18.5.4 defaults)
    val ms = state.museStatsTargets
    putStr("MODULE_LOAD_METHOD", ms?.moduleLoadMethod ?: "b")
    putStr("UFC_INTERFACE_CLASS", ms?.ufcInterfaceClass ?: "see")
    putStr("UFC_FEATURE_ENUM_CLASS", ms?.ufcFeatureEnumClass ?: "sdo")
    putStr("UFC_ENUM_FROM_ID_METHOD", ms?.ufcEnumFromIdMethod ?: "a")
    putStr("UFC_READ_METHOD", ms?.ufcReadMethod ?: "c")
    putStr("UFC_UPDATE_METHOD", ms?.ufcUpdateMethod ?: "n")
    putStr("FUNCTION_INTERFACE_CLASS", ms?.functionInterfaceClass ?: "wgh")
    putStr("MUSE_STATS_CLASS", ms?.museStatsClass ?: "scf")
    putStr("MUSE_STATS_DEFAULT_FIELD", ms?.museStatsDefaultField ?: "a")
    putStr("MUSE_STATS_WORDS_FIELD", ms?.museStatsWordsField ?: "b")
    putStr("MUSE_STATS_EXTRA_DELETE_FIELDS", ms?.museStatsExtraDeleteFields ?: "")
    putStr("MUSE_WORD_CLASS", ms?.museWordClass ?: "sce")
    putStr("MUSE_WORD_DEFAULT_FIELD", ms?.museWordDefaultField ?: "a")
    putStr("MUSE_WORD_TEXT_FIELD", ms?.museWordTextField ?: "b")
    putStr("PROTO_BASE_CLASS", ms?.protoBaseClass ?: "aaln")
    putStr("PROTO_BUILDER_CLASS", ms?.protoBuilderClass ?: "aali")
    putStr("PROTO_LIST_CLASS", ms?.protoListClass ?: "aamd")
    putStr("PROTO_PARSE_METHOD", ms?.protoParseMethod ?: "t")
    putStr("PROTO_TO_BUILDER_METHOD", ms?.protoToBuilderMethod ?: "o")
    putStr("PROTO_MUTABLE_COPY_METHOD", ms?.protoMutableCopyMethod ?: "E")
    putStr("BUILDER_COPY_ON_WRITE_METHOD", ms?.builderCopyOnWriteMethod ?: "t")
    putStr("BUILDER_BUILD_METHOD", ms?.builderBuildMethod ?: "o")
    putStr("BUILDER_INSTANCE_FIELD", ms?.builderInstanceField ?: "b")
    putStr("LIST_IS_MODIFIABLE_METHOD", ms?.listIsModifiableMethod ?: "c")

    // Preferences bindings (resolved or 18.5.4 defaults)
    val prefs = state.prefsTargets
    putStr("PREFS_CLASS", prefs?.prefsClass ?: "qvt")
    putStr("PREFS_GET_INSTANCE_METHOD", prefs?.getInstanceMethod ?: "I")
    putStr("PREFS_READ_STRING_METHOD", prefs?.readStringMethod ?: "d")
    putStr("PREFS_WRITE_STRING_METHOD", prefs?.writeStringMethod ?: "i")

    // AndroidX Preference launch & visibility bindings (resolved or 18.5.4 defaults)
    val prefLaunch = state.prefLaunchTargets
    putStr("PREF_CONTEXT_FIELD", prefLaunch?.contextField ?: "j")
    putStr("PREF_INTENT_FIELD", prefLaunch?.intentField ?: "s")
    putStr("PREF_KEY_FIELD", prefLaunch?.keyField ?: "r")
    putStr("PREF_SET_VISIBLE_METHOD", prefLaunch?.setVisibleMethod ?: "W")

    // AgenticDictationExtension fields for per-app custom instructions (resolved or 18.5.4 defaults)
    val bundle = state.sessionBundleTargets
    putStr(
        "AGENTIC_CONTEXT_FIELD",
        bundle?.contextField ?: state.activateHookTargets?.contextField ?: "b",
    )
    putStr("AGENTIC_EDITOR_INFO_FIELD", bundle?.editorInfoField ?: "h")

    // InputConnection wrapper interface methods (resolved or 18.5.4 defaults)
    val pipeline = state.commitPipelineTargets
    putStr("PCN_GET_EDITOR_INFO_METHOD", pipeline?.pcnGetEditorInfoMethod ?: "k")
    putStr("PCN_PERFORM_ACTION_METHOD", pipeline?.pcnPerformActionMethod ?: "y")
    val spacing = state.appendSpacingTargets
    putStr("PCN_SURROUNDING_TEXT_METHOD", spacing?.surroundingMethodName ?: "l")
    putStr("PDX_BEFORE_CURSOR_METHOD", spacing?.beforeCursorMethodName ?: "n")
    putStr("PDX_AFTER_CURSOR_METHOD", spacing?.afterCursorMethodName ?: "m")

    // Gboard Toolbar Access Point bindings (resolved or 18.5.4 defaults)
    val ap = state.accessPointTargets
    putStr("AP_CONTROLLER_CLASS", ap?.controllerClass ?: "mwv")
    putStr("AP_CONTROLLER_ORDER_HELPER_FIELD", ap?.controllerOrderHelperField ?: "g")
    putStr("AP_CONTROLLER_REGISTER_METHOD", ap?.controllerRegisterMethod ?: "g")
    putStr("AP_ORDER_HELPER_CLASS", ap?.orderHelperClass ?: "mwg")
    putStr("AP_ORDER_HELPER_CATALOG_FIELD", ap?.orderHelperCatalogField ?: "c")
    putStr("AP_IMMUTABLE_SET_CLASS", ap?.immutableSetClass ?: "wpa")
    putStr("AP_IMMUTABLE_SET_COPY_METHOD", ap?.immutableSetCopyMethod ?: "n")
    putStr("AP_DESCRIPTOR_CLASS", ap?.descriptorClass ?: "mtr")
    putStr("AP_DESCRIPTOR_BUILDER_FACTORY_METHOD", ap?.descriptorBuilderFactoryMethod ?: "c")
    putStr("AP_BUILDER_BASE_CLASS", ap?.builderBaseClass ?: "mtm")
    putStr("AP_BUILDER_CONCRETE_CLASS", ap?.builderConcreteClass ?: "mtm")
    putStr("AP_BUILDER_TOKEN_METHOD", ap?.builderTokenMethod ?: "l")
    putStr("AP_BUILDER_RUNNABLE_METHOD", ap?.builderRunnableMethod ?: "q")
    putStr("AP_BUILDER_BUILD_METHOD", ap?.builderBuildMethod ?: "a")
    putStr("AP_BUILDER_ICON_FIELD", ap?.builderIconField ?: "c")
    putStr("AP_BUILDER_LABEL_FIELD", ap?.builderLabelField ?: "d")

    // Spacebar long-press -> Rambler trigger bindings (resolved or 18.5.4 defaults)
    val sp = state.spacebarTriggerTargets
    putStr("SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD", sp?.eventGetKeyDataMethod ?: "g")
    putStr("SPACEBAR_LP_EVENT_ACTION_FIELD", sp?.eventActionField ?: "a")
    putStr("SPACEBAR_LP_KEYDATA_CODE_FIELD", sp?.keyDataCodeField ?: "c")
    putStr("SPACEBAR_LP_KEYDATA_DATA_FIELD", sp?.keyDataDataField ?: "e")
    putStr("SPACEBAR_LP_EXT_GET_CONTEXT_METHOD", sp?.extGetContextMethod ?: "ac")
    putStr("SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD", sp?.agenticIsActiveMethod ?: "ag")
    putStr("SPACEBAR_LP_AGENTIC_TRIGGER_METHOD", sp?.agenticTriggerMethod ?: "C")
    putStr("SPACEBAR_LP_AGENTIC_CLASS", sp?.agenticClassName ?: "fhv")
    putStr("SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD", sp?.agenticUiManagerField ?: "c")
    putStr("SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD", sp?.uiManagerGetStateMethod ?: "h")

    // Native Gboard suggestion-strip @mention bindings (resolved or 18.5.4 defaults)
    val am = state.nativeAtMentionTargets
    putStr("AT_MENTION_IME_ACTIVE_BUNDLE_METHOD", am?.imeActiveBundleMethod ?: "ah")
    putStr("AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD", am?.textCandidatesUpdatedMethod ?: "K")
    putStr("AT_MENTION_BUNDLE_WRAPPER_FIELD", am?.bundleWrapperField ?: "k")
    putStr("AT_MENTION_WRAPPER_CONTROLLER_FIELD", am?.wrapperControllerField ?: "s")
    putStr("AT_MENTION_WRAPPER_ACTIVE_METHOD", am?.wrapperActiveMethod ?: "p")
    putStr("AT_MENTION_CONTROLLER_APPEND_METHOD", am?.controllerAppendMethod ?: "c")
    putStr("AT_MENTION_CANDIDATE_CLASS", am?.candidateClass ?: "owu")
    putStr("AT_MENTION_CANDIDATE_BUILDER_CLASS", am?.candidateBuilderClass ?: "owr")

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
    // StyledLayoutInflater CSS color lookup methods (resolved or 18.5.4 / 18.8.3 defaults)
    val wt = state.collapsedWidgetThemeTargets
    putStr("STYLED_INFLATER_BG_COLOR_METHOD", wt?.styledInflaterBgColorMethod ?: "a")
    putStr("STYLED_INFLATER_FG_COLOR_METHOD", wt?.styledInflaterFgColorMethod ?: "d")

    // Gboard UndoExtension bindings for Row Swipe Undo & Redo (resolved or 18.5.4 defaults)
    val undoExt = state.undoExtensionTargets
    putStr("UNDO_EXTENSION_CLASS", undoExt?.undoExtensionClassName ?: "ryr")
    putStr("UNDO_EXTENSION_STACK_FIELD", undoExt?.undoStackFieldName ?: "c")
    putStr("UNDO_EXTENSION_SUSPENDED_FIELD", undoExt?.undoSuspendedFieldName ?: "f")
    putStr("UNDO_EXTENSION_STEP_METHOD", undoExt?.undoStepMethodName ?: "u")
    putStr("UNDO_STACK_GET_RANGE_METHOD", undoExt?.undoStackGetRangeMethodName ?: "b")
    putStr("UNDO_RANGE_OLDER_FIELD", undoExt?.undoRangeOlderFieldName ?: "b")
    putStr("UNDO_RANGE_NEWER_FIELD", undoExt?.undoRangeNewerFieldName ?: "c")
    putStr("UNDO_RANGE_CURRENT_ID_FIELD", undoExt?.undoRangeCurrentIdFieldName ?: "d")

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
    val code = checkNotNull(getMutableImplementation())
    check(instructionCount == code.instructions.size) {
        "Helper catch label/instruction layout drift: $definingClass->$name"
    }
    check(code.tryBlocks.isEmpty()) { "Helper assembler already supplied exception metadata" }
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
        code.addCatch(
            ImmutableTypeReference(exceptionType!!),
            code.instructions[start].location.addNewLabel(),
            code.instructions[end].location.addNewLabel(),
            code.instructions[handler].location.addNewLabel(),
        )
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

internal val ramblerSharedSettingsResourcePatch = resourcePatch(
    description = "Register standalone Rambler Enhancements settings Activity and inject exhaustive Rambler voice typing & Voice typing settings controls.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute { }

    finalize {
        val selected = RamblerResourceStateStore.takeSelected(this)
        if (selected.isEmpty()) {
            // No Rambler feature patch selected: skip resource injection. The bytecode hooks and
            // the settings Activity (which is how waveform styles are configured) are gone, so
            // list the minimum selection that keeps the Hex waveform usable instead of shipping a
            // build where Rambler+ silently draws Gboard's plain light bar.
            println(
                "Rambler Enhancements: no Rambler feature selected - Hex waveform animations, " +
                    "settings and voice tools are inactive. Select at least 'Rambler Hex " +
                    "Waveform' in the patch list to expose them, then " +
                    "pick a Listening style in Rambler Enhancements.",
            )
            return@finalize
        }

        // 1. Register Activity in AndroidManifest.xml with exported=false + internal action
        //    so Android resolves it inside this exact Gboard/GboardWu package even after Package Rename.
        document("AndroidManifest.xml").use { manifestDoc ->
            registerSettingsActivity(manifestDoc)
            if (RamblerFeature.CUSTOM_INSTRUCTIONS in selected ||
                RamblerFeature.PRODUCTIVITY_TOOLS in selected
            ) {
                ensureLauncherQueries(manifestDoc)
            }
        }

        // 2. Write crisp Material vector icons for injected preference rows
        writeRamblerPreferenceDrawables(this)

        // 3. Add settings strings (English + Traditional Chinese if present)
        val stringsByFolder = mapOf(
            "values" to listOf(
                "rambler_enhancements_entry_title" to "Rambler Enhancements (abotmaker patches)",
                "rambler_enhancements_entry_summary" to
                    "Waveforms, instructions, dictation behavior, voice actions, dictionary, stats, history, and backup",
                "rambler_enh_pref_instructions_title" to "Instructions & app rules",
                "rambler_enh_pref_instructions_summary" to
                    "Default style prompt, per-app rules & behavior overrides, and disabled apps",
                "rambler_enh_pref_waveform_title" to "Waveform animation (Hex)",
                "rambler_enh_pref_waveform_summary" to
                    "Listening & processing animations, colors, and Hex tuning. " +
                    "Listening must not stay on \"Gboard Default\" (the stock light bar) or no Hex animation is drawn.",
                "rambler_enh_pref_behavior_title" to "Dictation & reliability",
                "rambler_enh_pref_behavior_summary" to
                    "Append-only, cursor editing, app context, trailing period, auto retry, and max duration",
                "rambler_enh_pref_productivity_title" to "Voice actions, snippets & replace",
                "rambler_enh_pref_productivity_summary" to
                    "Hands-free send/search suffixes, voice snippets, and find & replace rules",
                "rambler_enh_pref_dictionary_title" to "Voice dictionary & contacts",
                "rambler_enh_pref_dictionary_summary" to
                    "MUSE_STATS biasing words, import/export, and phone contact names sync",
                "rambler_enh_pref_history_title" to "Dictation stats & history",
                "rambler_enh_pref_history_summary" to
                    "On-device WPM, cloud latency & time-saved stats plus your last 50 dictations",
                "rambler_enh_pref_backup_title" to "Backup & restore (.json)",
                "rambler_enh_pref_backup_summary" to
                    "Export or import all Rambler settings, rules, snippets, and dictionary words",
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
        for ((folder, pairs) in stringsByFolder) {
            val path = "res/$folder/strings.xml"
            if (folder != "values" && !get(path).isFile) continue
            document(path).use { doc ->
                for ((name, value) in pairs) {
                    ensureString(doc, name, value)
                }
            }
        }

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
internal val gboardRowSwipeUndoResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.ROW_SWIPE_UNDO,
    "Expose Row Swipe Undo & Redo controls inside Rambler Enhancements.",
)
internal val gboardUnlimitedUndoResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.UNLIMITED_UNDO,
    "Expose Unlimited Undo History & Proactive Undo toggles inside Rambler Enhancements.",
)
internal val gboardFeaturesMenuAccessibilityResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.ACCESSIBILITY_MENU_FIX,
    "Expose TalkBack Features Menu Focus fix inside Rambler Enhancements.",
)
internal val ramblerScriptPolicyResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.SCRIPT_POLICY,
    "Expose Rambler Script Policy controls inside Rambler Enhancements.",
)
internal val ramblerPhoneticEngineResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.PHONETIC_ENGINE,
    "Expose Rambler Phonetic & Multilingual Engine controls inside Rambler Enhancements.",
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

private fun zhHantSettingsStrings(): List<Pair<String, String>> = listOf(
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

    // Allow in-app SHA-256-verified GitHub Release updates via PackageInstaller (user still taps Update)
    val installPerm = "android.permission.REQUEST_INSTALL_PACKAGES"
    val hasInstallPerm = manifest.childElements("uses-permission").any {
        it.androidAttr("name") == installPerm
    }
    if (!hasInstallPerm) {
        val permEl = manifestDoc.createElement("uses-permission").apply {
            setAndroidAttr("name", installPerm)
        }
        manifest.insertBefore(permEl, application)
    }

    val existing = application.childElements("activity").firstOrNull {
        it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS
    }
    val activity = existing ?: manifestDoc.createElement("activity").also(application::appendChild)
    activity.setAndroidAttr("name", SETTINGS_ACTIVITY_CLASS)
    activity.setAndroidAttr("exported", "false")
    activity.setAndroidAttr("launchMode", "singleTop")
    activity.setAndroidAttr("theme", "@android:style/Theme.DeviceDefault.Settings")
    activity.setAndroidAttr("label", "@string/rambler_enhancements_entry_title")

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

/**
 * True for the `InputBundle` member that publishes the candidate list: it takes a `Z`, returns
 * nothing, reads a wrapper object off the bundle, asks that wrapper whether candidates are shown
 * (`()Z`) and owns a controller whose append method takes `(List, <candidate>, Z)`.
 *
 * 18.8.x has more than one `(Z)V` method on the bundle, so an exact-one match on the bare
 * signature resolves nothing; this shape is what makes the owner unique.
 */
private fun isInputBundleCandidate(
    method: com.android.tools.smali.dexlib2.iface.Method,
    bundleType: String,
    classByType: Map<String, ClassDef>,
): Boolean {
    if (method.parameterTypes.map { it.toString() } != listOf("Z")) return false
    if (method.returnType != "V") return false
    val instructions = method.implementation?.instructions?.toList() ?: return false
    val wrapperType = instructions.mapNotNull { insn ->
        if (insn.opcode == Opcode.IGET_OBJECT) {
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? FieldReference
        } else {
            null
        }
    }.firstOrNull { it.definingClass == bundleType }?.type ?: return false
    val controllerType = instructions.mapNotNull { insn ->
        if (insn.opcode == Opcode.IGET_OBJECT) {
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? FieldReference
        } else {
            null
        }
    }.firstOrNull { it.definingClass == wrapperType }?.type ?: return false
    val showsCandidates = instructions.any { insn ->
        insn.opcode == Opcode.INVOKE_VIRTUAL && run {
            val reference = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            reference != null &&
                reference.definingClass == wrapperType &&
                reference.parameterTypes.isEmpty() &&
                reference.returnType == "Z"
        }
    }
    if (!showsCandidates) return false
    val controller = classByType[controllerType] ?: return false
    return controller.methods.any { controllerMethod ->
        controllerMethod.returnType == "V" &&
            controllerMethod.parameterTypes.size == 3 &&
            controllerMethod.parameterTypes[0].toString() == "Ljava/util/List;" &&
            controllerMethod.parameterTypes[1].toString().startsWith("L") &&
            controllerMethod.parameterTypes[2].toString() == "Z"
    }
}

