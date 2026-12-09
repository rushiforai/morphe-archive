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
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

internal const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
internal const val VERIFIED_GBOARD_VERSION = "18.5.4.993608717-release-arm64-v8a"
internal const val EXPERIMENTAL_GBOARD_VERSION = "18.8.0.1022711984-beta-arm64-v8a"
internal val COMPATIBILITY_GBOARD = Compatibility(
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
internal const val WAVEFORM_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;"
internal const val LEGACY_WAVEFORM_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerLegacyWaveformRuntime;"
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
internal const val SPACEBAR_TRIGGER_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerSpacebarTrigger;"
internal const val AT_MENTION_STRIP_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerAtMentionStripRuntime;"
internal const val VOICE_ORB_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerVoiceOrbRuntime;"
internal const val VOICE_TOOLBAR_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerVoiceToolbarRuntime;"
internal const val ROW_SWIPE_UNDO_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerRowSwipeRuntime;"
internal const val BLUETOOTH_AUDIO_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerBluetoothAudioRuntime;"
internal const val PER_APP_AUTOCORRECT_RUNTIME_TYPE =
    "Ldev/abotmaker/ramblerenhancements/RamblerPerAppAutocorrectRuntime;"

internal enum class RamblerFeature {
    WAVEFORM,
    CUSTOM_INSTRUCTIONS,
    PERSONAL_DICTIONARY,
    CONTACT_NAMES,
    CURSOR_EDITING,
    APP_CONTEXT,
    PRODUCTIVITY_TOOLS,
    BANGLA_LITE_SCRIPT,
    BANGLA_PHONETIC,
    RAMBLER_EXTRAS,
    HIDDEN_FLAGS,
    AT_MENTION_SUGGESTIONS,
    AMOLED_DARK_KEYBOARD,
    CLIPBOARD_REORDER,
    VOICE_ORB,
    ROW_SWIPE_UNDO,
    UNLIMITED_UNDO,
    UNLIMITED_TRANSLATE,
    SPELL_CHECKER_CHIPS,
    ACCESSIBILITY_MENU_FIX,
}

internal class RamblerPatchRunState {
    val selectedFeatures = linkedSetOf<RamblerFeature>()
    var flagTargets: FlagTargets? = null
    var hiddenFlagOverrideTargets: HiddenFlagOverrideTargets? = null
    var hiddenFlagOverrideResolutionAttempted: Boolean = false
    var agenticTargets: AgenticExtensionTargets? = null
    var appendSpacingTargets: AppendSpacingTargets? = null
    var waveformTargets: WaveformTargets? = null
    var museStatsTargets: MuseStatsTargets? = null
    var prefsTargets: PrefsTargets? = null
    var prefLaunchTargets: PreferenceLaunchTargets? = null
    var sessionBundleTargets: SessionBundleTargets? = null
    var activateHookTargets: ActivateHookTargets? = null
    var commitPipelineTargets: CommitPipelineTargets? = null
    var voiceLifecycleTargets: VoiceLifecycleTargets? = null
    var accessPointTargets: AccessPointTargets? = null
    var spacebarTriggerTargets: SpacebarTriggerTargets? = null
    var nativeAtMentionTargets: NativeAtMentionTargets? = null
    var voiceOrbTargets: VoiceOrbTargets? = null
    var nativeVoiceToolbarRamblerFixTargets: NativeVoiceToolbarRamblerFixTargets? = null
    var voiceToolbarParityTargets: VoiceToolbarParityTargets? = null
    var undoExtensionTargets: UndoExtensionTargets? = null
    var bluetoothAudioTargets: BluetoothAudioTargets? = null
    var perAppAutocorrectTargets: PerAppAutocorrectTargets? = null
    var perAppAutocorrectHookInstalled: Boolean = false
    var rowSwipeTouchHookInstalled: Boolean = false
    var agenticCtorHooked: Boolean = false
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

        if (needsFlagHook(state.selectedFeatures)) {
            val flags = state.flagTargets ?: RamblerDynamicResolver.resolveFlagTargets(this).also {
                state.flagTargets = it
            }
            installConflictFreeFlagHook(flags)

            val toolbarRamblerFix = state.nativeVoiceToolbarRamblerFixTargets
                ?: RamblerDynamicResolver.resolveNativeVoiceToolbarRamblerFixTargets(this)?.also {
                    state.nativeVoiceToolbarRamblerFixTargets = it
                }
            if (toolbarRamblerFix != null) {
                installNativeVoiceToolbarRamblerFixHook(toolbarRamblerFix)
            }

            val toolbarParity = state.voiceToolbarParityTargets
                ?: RamblerDynamicResolver.resolveVoiceToolbarParityTargets(this)?.also {
                    state.voiceToolbarParityTargets = it
                }
            if (toolbarParity != null) {
                installVoiceToolbarLaunchParityHook(toolbarParity)
                installWidgetRamblerIdleRestoreHook(toolbarParity)
            }
        }

        if (needsHiddenFlagOverrideTargets(state.selectedFeatures)) {
            state.hiddenFlagOverrideResolutionAttempted = true
            if (state.hiddenFlagOverrideTargets == null) {
                state.hiddenFlagOverrideTargets =
                    RamblerDynamicResolver.resolveHiddenFlagOverrideTargets(this, state.flagTargets)
            }
        }

        val needsAgenticCtorHook =
            RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures ||
                RamblerFeature.CONTACT_NAMES in state.selectedFeatures ||
                RamblerFeature.CURSOR_EDITING in state.selectedFeatures ||
                RamblerFeature.APP_CONTEXT in state.selectedFeatures ||
                RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
                RamblerFeature.VOICE_ORB in state.selectedFeatures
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
            RamblerFeature.VOICE_ORB in state.selectedFeatures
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

        if (needsWaveformAudioFeedHooks(state.selectedFeatures)) {
            val waveform = state.waveformTargets
                ?: RamblerDynamicResolver.resolveWaveformTargets(this).also {
                    state.waveformTargets = it
                }
            installWaveformAudioFeedHooks(waveform)
        }

        if (needsSessionBundleHook(state.selectedFeatures)) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val sessionBundle = RamblerDynamicResolver.resolveSessionBundleTargets(agentic.extensionClass)
            state.sessionBundleTargets = sessionBundle
            installPerAppCustomInstructionHook(sessionBundle)
        }

        if (needsActivateHook(state.selectedFeatures)) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val activateTargets = RamblerDynamicResolver.resolveActivateHookTargets(agentic.extensionClass)
            state.activateHookTargets = activateTargets
            installExtensionActivateHook(activateTargets)
        }

        val needsCommitPipeline =
            RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
                RamblerFeature.BANGLA_PHONETIC in state.selectedFeatures
        if (needsCommitPipeline) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val spacing = state.appendSpacingTargets
                ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, agentic.extensionClass)
                    .also { state.appendSpacingTargets = it }
            val pipelineTargets = RamblerDynamicResolver.resolveCommitPipelineTargets(this, spacing)
            state.commitPipelineTargets = pipelineTargets
            installCommitPipelineHook(pipelineTargets)
        }

        if (RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val lifecycleTargets = RamblerDynamicResolver.resolveVoiceLifecycleTargets(this, agentic.extensionClass)
            state.voiceLifecycleTargets = lifecycleTargets
            installVoiceLifecycleStatsHooks(lifecycleTargets)
        } else if (needsVoiceStartKeyboardSyncHook(state.selectedFeatures)) {
            val agentic = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this)
                .also { state.agenticTargets = it }
            val lifecycleTargets = RamblerDynamicResolver.resolveVoiceLifecycleTargets(this, agentic.extensionClass)
            state.voiceLifecycleTargets = lifecycleTargets
            installVoiceStartKeyboardSyncHook(lifecycleTargets)
        }

        val prefLaunch = RamblerDynamicResolver.resolvePreferenceLaunchTargets(this)
        state.prefLaunchTargets = prefLaunch
        installExplicitPreferenceLaunchHook(prefLaunch)

        if (needsAccessPointHooks(state.selectedFeatures)) {
            val apTargets = RamblerDynamicResolver.resolveAccessPointTargets(this)
            if (apTargets != null) {
                state.accessPointTargets = apTargets
                installToolbarAccessPointHooks(apTargets)
            }

            val agenticForTrigger = state.agenticTargets
                ?: runCatching { RamblerDynamicResolver.resolveAgenticExtension(this) }.getOrNull()
                    ?.also { state.agenticTargets = it }
            if (agenticForTrigger != null) {
                val spacebarTargets = state.spacebarTriggerTargets
                    ?: RamblerDynamicResolver.resolveSpacebarTriggerTargets(
                        this,
                        agenticForTrigger.extensionClass,
                    )?.also { state.spacebarTriggerTargets = it }
                installAgenticExtensionCaptureHook(agenticForTrigger)
                if (needsProductivityAccessPointAndSpacebarHooks(state.selectedFeatures) &&
                    spacebarTargets != null
                ) {
                    installSpacebarTriggerHooks(agenticForTrigger, spacebarTargets)
                }
            }
        }

        if (RamblerFeature.VOICE_ORB in state.selectedFeatures) {
            val voiceOrb = state.voiceOrbTargets
                ?: RamblerDynamicResolver.resolveVoiceOrbTargets(this).also {
                    state.voiceOrbTargets = it
                }
            installVoiceOrbComputeInsetsHook(voiceOrb.computeInsetsMethod)
            voiceOrb.configurationChangedMethod?.let { configChangedMethod ->
                installVoiceOrbConfigurationChangedHook(configChangedMethod)
            }
            voiceOrb.accessPointsPanelMeasureMethod?.let { measureMethod ->
                installAccessPointsPanelCompactHook(measureMethod)
            }
            val uiModeSelect = voiceOrb.ramblerUiModeSelectMethod
            val vkAreaEnumType = voiceOrb.ramblerUiVkAreaEnumType
            val vkAreaEnumField = voiceOrb.ramblerUiVkAreaEnumField
            if (uiModeSelect != null && vkAreaEnumType != null && vkAreaEnumField != null) {
                installFloatingBottomBarSuppressionHook(
                    uiModeSelect,
                    vkAreaEnumType,
                    vkAreaEnumField,
                )
            }
        }

        if (RamblerFeature.AT_MENTION_SUGGESTIONS in state.selectedFeatures) {
            state.nativeAtMentionTargets = installAtMentionLifecycleHooks(this)
        } else if (needsInputViewLifecycleHooks(state.selectedFeatures)) {
            installVoiceOrbInputViewLifecycleHooks(this, state.voiceOrbTargets)
        }

        if (RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures ||
            RamblerFeature.VOICE_ORB in state.selectedFeatures ||
            RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures
        ) {
            val softKeyboardDef = classDefByOrNull(
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
            )
            if (softKeyboardDef != null) {
                val softKeyboardClass = mutableClassDefBy(softKeyboardDef.type)
                installRowSwipeTouchHook(softKeyboardClass)
                state.rowSwipeTouchHookInstalled = true
            } else if (RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures) {
                throw PatchException(
                    "FAIL-CLOSED: SoftKeyboardView not found; cannot install Row Swipe Undo & Redo touch hook.",
                )
            }

            if (RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures) {
                val undoTargets = state.undoExtensionTargets
                    ?: RamblerDynamicResolver.resolveUndoExtensionTargets(this)?.also {
                        state.undoExtensionTargets = it
                    }
                if (undoTargets != null) {
                    installRowSwipeUndoExtensionHook(undoTargets)
                }
            }
        }

        if (RamblerFeature.VOICE_ORB in state.selectedFeatures ||
            RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
            RamblerFeature.BANGLA_PHONETIC in state.selectedFeatures ||
            RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures ||
            RamblerFeature.BANGLA_LITE_SCRIPT in state.selectedFeatures ||
            RamblerFeature.RAMBLER_EXTRAS in state.selectedFeatures
        ) {
            val btTargets = state.bluetoothAudioTargets
                ?: RamblerDynamicResolver.resolveBluetoothAudioTargets(this).also {
                    state.bluetoothAudioTargets = it
                }
            if (btTargets.hasAnyHook()) {
                installBluetoothAudioHooks(btTargets)
            }
        }

        if (RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures ||
            RamblerFeature.BANGLA_PHONETIC in state.selectedFeatures ||
            RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures ||
            RamblerFeature.RAMBLER_EXTRAS in state.selectedFeatures
        ) {
            val acTargets = state.perAppAutocorrectTargets
                ?: RamblerDynamicResolver.resolvePerAppAutocorrectTargets(this)?.also {
                    state.perAppAutocorrectTargets = it
                }
            if (acTargets != null) {
                installPerAppAutocorrectHooks(acTargets)
                state.perAppAutocorrectHookInstalled = true
            }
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
    val textCandidatesMethod = bundleDef.methods.singleOrNull { m ->
        m.parameterTypes.map { it.toString() } == listOf("Z") &&
            m.returnType == "V" &&
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) && run {
                    val mr = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                    mr != null && mr.parameterTypes.isEmpty() && mr.returnType == "Z"
                }
            } == true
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
        if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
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
                    (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) && run {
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
        invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onTextCandidatesUpdated(Ljava/lang/Object;Z)Z
        move-result p1
        """.trimIndent(),
    )
}

internal fun installNativeRequestCandidatesHook(method: MutableMethod) {
    val impl = method.implementation
        ?: throw PatchException("requestCandidates has no implementation")
    val insns = impl.instructions
    val alreadyHooked = insns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->trySupplyNativeCandidatesFromDelegate") == true
    }
    if (alreadyHooked) return
    if (impl.registerCount !in 4..16) {
        throw PatchException(
            "FAIL-CLOSED: requestCandidates register count out of range (need 4..16): ${impl.registerCount}",
        )
    }
    val firstInsn = insns.firstOrNull()
        ?: throw PatchException("requestCandidates has no instructions")
    method.addInstructionsWithLabels(
        0,
        """
        invoke-static {p0, p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->trySupplyNativeCandidatesFromDelegate(Ljava/lang/Object;I)Z
        move-result v0
        if-eqz v0, :rambler_stock_request_candidates
        return-void
        """.trimIndent(),
        ExternalLabel("rambler_stock_request_candidates", firstInsn),
    )
}

internal fun installNativeHandleEventHook(method: MutableMethod) {
    val impl = method.implementation
        ?: throw PatchException("handleEvent has no implementation")
    val insns = impl.instructions
    val alreadyHooked = insns.any {
        (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->tryHandleNativeCandidateEvent") == true
    }
    if (alreadyHooked) return
    if (impl.registerCount < 3) {
        throw PatchException(
            "FAIL-CLOSED: handleEvent register count too small (need >= 3 for local v0 + p0/p1): ${impl.registerCount}",
        )
    }
    val firstInsn = insns.firstOrNull()
        ?: throw PatchException("handleEvent has no instructions")
    method.addInstructionsWithLabels(
        0,
        """
        invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->tryHandleNativeCandidateEvent(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :rambler_stock_handle_event
        const/4 v0, 0x1
        return v0
        """.trimIndent(),
        ExternalLabel("rambler_stock_handle_event", firstInsn),
    )
}

private fun Opcode.isMoveResult(): Boolean =
    this == Opcode.MOVE_RESULT ||
        this == Opcode.MOVE_RESULT_WIDE ||
        this == Opcode.MOVE_RESULT_OBJECT

internal fun findLeadingInvokeInsertIndex(
    instructions: List<Instruction>,
    skipStatic: Boolean,
    skipDirect: Boolean,
): Int {
    var insertAt = 0
    while (insertAt < instructions.size) {
        val op = instructions[insertAt].opcode
        val shouldSkip = (skipStatic && (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE)) ||
            (skipDirect && (op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE))
        if (!shouldSkip) break
        insertAt++
        // Never split an invoke instruction from its immediately following move-result*.
        if (insertAt < instructions.size && instructions[insertAt].opcode.isMoveResult()) {
            insertAt++
        }
    }
    return insertAt
}

internal fun installVoiceOrbInputViewLifecycleHooks(
    context: BytecodePatchContext,
    voiceOrbTargets: VoiceOrbTargets? = null,
) {
    val computeOwnerType = voiceOrbTargets?.computeInsetsMethod?.definingClass
    val candidateIme = computeOwnerType?.let { type ->
        val cls = context.mutableClassDefBy(type)
        val hasStart = cls.methods.any {
            it.name == "onStartInputView" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
                it.returnType == "V"
        }
        if (hasStart) cls else null
    }
    val imeClass = candidateIme ?: run {
        val inputViewType = "Lcom/google/android/libraries/inputmethod/inputview/InputView;"
        var resolvedType: String? = null
        context.classDefForEach { cls ->
            if (cls.instanceFields.none { it.type == inputViewType }) return@classDefForEach
            val hasStart = cls.methods.any {
                it.name == "onStartInputView" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
                    it.returnType == "V"
            }
            if (hasStart) {
                if (resolvedType != null) {
                    throw PatchException(
                        "FAIL-CLOSED: Multiple InputMethodService classes own InputView field: $resolvedType and ${cls.type}",
                    )
                }
                resolvedType = cls.type
            }
        }
        val foundType = resolvedType
            ?: throw PatchException("FAIL-CLOSED: Could not find InputMethodService class with onStartInputView")
        context.mutableClassDefBy(foundType)
    }
    installInputViewLifecycleHooksOnClass(imeClass)
}

internal fun installInputViewLifecycleHooksOnClass(imeClass: MutableClass) {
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
        val insertAt = findLeadingInvokeInsertIndex(startInsns, skipStatic = true, skipDirect = false)
        onStart.addInstructions(
            insertAt,
            "invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewStarted(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V",
        )
    }

    // 2. Hook onWindowHidden()V if present so Voice Orb / strip cleans up when IME window hides
    val onHidden = imeClass.methods.firstOrNull {
        it.name == "onWindowHidden" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    val hiddenInsns = onHidden?.implementation?.instructions
    if (hiddenInsns != null) {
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

    // 3. Hook onFinishInputView(Z)V if present so pending tokens flush / Voice Orb cleans up when view finishes
    val onFinishView = imeClass.methods.firstOrNull {
        it.name == "onFinishInputView" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
            it.returnType == "V"
    }
    val finishViewInsns = onFinishView?.implementation?.instructions
    if (finishViewInsns != null) {
        val alreadyHasFinish = finishViewInsns.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString()?.contains("RamblerAtMentionStripRuntime;->onInputViewFinished") == true
        }
        if (!alreadyHasFinish) {
            val insertAt = findLeadingInvokeInsertIndex(finishViewInsns, skipStatic = true, skipDirect = false)
            onFinishView.addInstructions(
                insertAt,
                "invoke-static/range {p0 .. p0}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewFinished(Ljava/lang/Object;)V",
            )
        }
    }

    // 4. Hook onUpdateSelection(IIIIII)V if present so Voice Orb Smart Dynamic Split Wings react
    //    immediately to cursor movement, text entry, and empty-field transitions even when
    //    AtMentionStrip is disabled.
    val onUpdate = imeClass.methods.firstOrNull {
        it.name == "onUpdateSelection" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("I", "I", "I", "I", "I", "I") &&
            it.returnType == "V"
    }
    val updateInsns = onUpdate?.implementation?.instructions
    if (updateInsns != null) {
        val orbSelHelperName = "ramblerBanglaVoiceOrbSelection"
        val orbSelHelperRef = "${imeClass.type}->$orbSelHelperName(II)V"
        imeClass.addHelperMethodIfMissing(
            name = orbSelHelperName,
            parameterTypes = listOf("I", "I"),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            registerCount = 3,
            body = """
                invoke-static {p0, p1, p2}, $VOICE_ORB_RUNTIME_TYPE->onSelectionUpdated(Ljava/lang/Object;II)V
                return-void
            """.trimIndent(),
        )
        val alreadyHasOrbSel = updateInsns.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString() == orbSelHelperRef
        }
        if (!alreadyHasOrbSel) {
            val useRange = (onUpdate.implementation?.registerCount ?: 8) > 16
            if (useRange) {
                throw PatchException(
                    "FAIL-CLOSED: Unexpected registerCount > 16 in ${imeClass.type}->onUpdateSelection",
                )
            }
            val insertAt = findLeadingInvokeInsertIndex(updateInsns, skipStatic = false, skipDirect = true)
            onUpdate.addInstructions(
                insertAt,
                "invoke-direct {p0, p3, p4}, $orbSelHelperRef",
            )
        }
    }

    // 5. Hook onViewClicked(Z)V if present so tapping the EXACT same cursor offset after split
    //    wings auto-hid wakes and blooms the Orb quick wings again (Android skips onUpdateSelection
    //    whenever oldSel == newSel).
    val onViewClicked = imeClass.methods.firstOrNull {
        it.name == "onViewClicked" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
            it.returnType == "V"
    }
    val clickInsns = onViewClicked?.implementation?.instructions
    if (clickInsns != null) {
        val orbClickHelperName = "ramblerBanglaVoiceOrbViewClicked"
        val orbClickHelperRef = "${imeClass.type}->$orbClickHelperName(Z)V"
        imeClass.addHelperMethodIfMissing(
            name = orbClickHelperName,
            parameterTypes = listOf("Z"),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            registerCount = 2,
            body = """
                invoke-static {p0, p1}, $VOICE_ORB_RUNTIME_TYPE->onEditorViewClicked(Ljava/lang/Object;Z)V
                return-void
            """.trimIndent(),
        )
        val alreadyHasOrbClick = clickInsns.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString() == orbClickHelperRef
        }
        if (!alreadyHasOrbClick) {
            val useRange = (onViewClicked.implementation?.registerCount ?: 4) > 16
            if (useRange) {
                throw PatchException(
                    "FAIL-CLOSED: Unexpected registerCount > 16 in ${imeClass.type}->onViewClicked",
                )
            }
            val insertAt = findLeadingInvokeInsertIndex(clickInsns, skipStatic = false, skipDirect = true)
            onViewClicked.addInstructions(
                insertAt,
                "invoke-direct {p0, p1}, $orbClickHelperRef",
            )
        }
    }

    // 6. Hook onShowInputRequested(IZ)Z as a companion tap-to-wake path for custom editors/WebViews
    //    that call showSoftInput on same-cursor taps without firing onViewClicked.
    val onShowInputRequested = imeClass.methods.firstOrNull {
        it.name == "onShowInputRequested" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("I", "Z") &&
            it.returnType == "Z"
    }
    val showInsns = onShowInputRequested?.implementation?.instructions
    if (showInsns != null) {
        val orbShowHelperName = "ramblerBanglaVoiceOrbShowRequested"
        val orbShowHelperRef = "${imeClass.type}->$orbShowHelperName(Z)V"
        imeClass.addHelperMethodIfMissing(
            name = orbShowHelperName,
            parameterTypes = listOf("Z"),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            registerCount = 2,
            body = """
                invoke-static {p0, p1}, $VOICE_ORB_RUNTIME_TYPE->onShowInputRequested(Ljava/lang/Object;Z)V
                return-void
            """.trimIndent(),
        )
        val alreadyHasOrbShow = showInsns.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString() == orbShowHelperRef
        }
        if (!alreadyHasOrbShow) {
            val useRange = (onShowInputRequested.implementation?.registerCount ?: 8) > 16
            if (useRange) {
                throw PatchException(
                    "FAIL-CLOSED: Unexpected registerCount > 16 in ${imeClass.type}->onShowInputRequested",
                )
            }
            val insertAt = findLeadingInvokeInsertIndex(showInsns, skipStatic = false, skipDirect = true)
            onShowInputRequested.addInstructions(
                insertAt,
                "invoke-direct {p0, p2}, $orbShowHelperRef",
            )
        }
    }
}

internal fun installAtMentionLifecycleHooksOnClass(
    imeClass: MutableClass,
    inputViewFieldRef: String,
) {
    val helperName = "ramblerBanglaAtMentionSelection"
    val helperRef = "${imeClass.type}->$helperName(II)V"

    // 1. Hook onStartInputView + onWindowHidden + onFinishInputView (idempotent, shared with Voice Orb)
    installInputViewLifecycleHooksOnClass(imeClass)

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
        val insertAt = findLeadingInvokeInsertIndex(updateInsns, skipStatic = false, skipDirect = true)
        val useRange = (onUpdate.implementation?.registerCount ?: 8) > 16
        if (useRange) {
            throw PatchException("FAIL-CLOSED: Unexpected registerCount > 16 in ${imeClass.type}->onUpdateSelection")
        }
        onUpdate.addInstructions(
            insertAt,
            "invoke-direct {p0, p3, p4}, $helperRef",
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
        """
        invoke-static {v$pcnReg, v$textReg}, $TEXT_PIPELINE_TYPE->processCommitText(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v$textReg
        """.trimIndent(),
    )
}

internal fun needsFlagHook(selected: Set<RamblerFeature>): Boolean =
    selected.any {
        it == RamblerFeature.CUSTOM_INSTRUCTIONS ||
            it == RamblerFeature.PERSONAL_DICTIONARY ||
            it == RamblerFeature.CONTACT_NAMES ||
            it == RamblerFeature.CURSOR_EDITING ||
            it == RamblerFeature.APP_CONTEXT ||
            it == RamblerFeature.PRODUCTIVITY_TOOLS ||
            it == RamblerFeature.BANGLA_LITE_SCRIPT ||
            it == RamblerFeature.BANGLA_PHONETIC ||
            it == RamblerFeature.RAMBLER_EXTRAS ||
            it == RamblerFeature.HIDDEN_FLAGS ||
            it == RamblerFeature.AT_MENTION_SUGGESTIONS ||
            it == RamblerFeature.VOICE_ORB ||
            it == RamblerFeature.ROW_SWIPE_UNDO ||
            it == RamblerFeature.UNLIMITED_UNDO ||
            it == RamblerFeature.UNLIMITED_TRANSLATE ||
            it == RamblerFeature.SPELL_CHECKER_CHIPS
    }

internal fun needsHiddenFlagOverrideTargets(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.HIDDEN_FLAGS in selected ||
        RamblerFeature.RAMBLER_EXTRAS in selected ||
        RamblerFeature.VOICE_ORB in selected ||
        RamblerFeature.PRODUCTIVITY_TOOLS in selected ||
        RamblerFeature.PERSONAL_DICTIONARY in selected ||
        RamblerFeature.CONTACT_NAMES in selected

internal fun needsSessionBundleHook(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.CUSTOM_INSTRUCTIONS in selected ||
        RamblerFeature.BANGLA_PHONETIC in selected

internal fun needsActivateHook(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.CUSTOM_INSTRUCTIONS in selected ||
        RamblerFeature.PRODUCTIVITY_TOOLS in selected ||
        RamblerFeature.BANGLA_PHONETIC in selected ||
        RamblerFeature.BANGLA_LITE_SCRIPT in selected

internal fun needsVoiceStartKeyboardSyncHook(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.BANGLA_PHONETIC in selected ||
        RamblerFeature.BANGLA_LITE_SCRIPT in selected

internal fun needsAccessPointHooks(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.PRODUCTIVITY_TOOLS in selected ||
        RamblerFeature.VOICE_ORB in selected

internal fun needsProductivityAccessPointAndSpacebarHooks(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.PRODUCTIVITY_TOOLS in selected

internal fun needsInputViewLifecycleHooks(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.AT_MENTION_SUGGESTIONS in selected ||
        RamblerFeature.VOICE_ORB in selected ||
        RamblerFeature.ROW_SWIPE_UNDO in selected

internal fun needsWaveformAudioFeedHooks(selected: Set<RamblerFeature>): Boolean =
    RamblerFeature.WAVEFORM in selected ||
        RamblerFeature.VOICE_ORB in selected

private fun MutableMethod.hasMethodCall(definingClass: String, methodName: String): Boolean {
    val impl = implementation
        ?: throw PatchException("Method ${this.definingClass}->$name has no implementation")
    return impl.instructions.any { insn ->
        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.definingClass == definingClass && ref.name == methodName
    }
}

internal fun installWaveformAudioFeedHooks(targets: WaveformTargets) {
    val speechImpl = targets.speechLevelMethod.implementation
        ?: throw PatchException("Rambler speech-level method has no implementation")
    if (speechImpl.registerCount < 3) {
        throw PatchException("Rambler speech-level register count too small: ${speechImpl.registerCount}")
    }
    if (!targets.speechLevelMethod.hasMethodCall(WAVEFORM_RUNTIME_TYPE, "onSpeechLevel")) {
        val invokeSpeech = if (speechImpl.registerCount <= 16) {
            "invoke-static {p0, p1, p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V"
        } else {
            "invoke-static/range {p0 .. p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V"
        }
        targets.speechLevelMethod.addInstructions(0, invokeSpeech)
    }
    if (!targets.legacyStartMethod.hasMethodCall(LEGACY_WAVEFORM_RUNTIME_TYPE, "onSessionStart")) {
        targets.legacyStartMethod.addInstructions(
            0,
            "invoke-static {}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onSessionStart()V",
        )
    }
    if (!targets.legacyLevelMethod.hasMethodCall(LEGACY_WAVEFORM_RUNTIME_TYPE, "onListeningLevel")) {
        targets.legacyLevelMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onListeningLevel(Ljava/lang/Object;I)V",
        )
    }
    if (!targets.legacyProcessingMethod.hasMethodCall(LEGACY_WAVEFORM_RUNTIME_TYPE, "onProcessing")) {
        targets.legacyProcessingMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onProcessing(Ljava/lang/Object;)V",
        )
    }
    if (!targets.legacyDoneMethod.hasMethodCall(LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop")) {
        targets.legacyDoneMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V",
        )
    }
    installLegacyWaveformCloseHook(targets)
}

internal fun installVoiceOrbComputeInsetsHook(computeInsetsMethod: MutableMethod) {
    val impl = computeInsetsMethod.implementation
        ?: throw PatchException("onComputeInsets has no implementation")
    if (impl.registerCount < 2) {
        throw PatchException(
            "onComputeInsets register count too small (need >= 2 for p0..p1): ${impl.registerCount}",
        )
    }
    if (computeInsetsMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "adjustComputeInsets")) {
        return
    }
    val returnIndices = impl.instructions.indices.filter {
        impl.instructions[it].opcode == Opcode.RETURN_VOID
    }
    if (returnIndices.isEmpty()) {
        throw PatchException(
            "onComputeInsets (${computeInsetsMethod.definingClass}->${computeInsetsMethod.name}) has no return-void",
        )
    }
    val hookInsn = "invoke-static/range {p0 .. p1}, $VOICE_ORB_RUNTIME_TYPE->" +
        "adjustComputeInsets(Ljava/lang/Object;Landroid/inputmethodservice/InputMethodService\$Insets;)V"
    // Replace each return-void in place and re-append return-void right after it so every
    // branch targeting return-void executes adjustComputeInsets(p0, p1) before returning.
    for (retIdx in returnIndices.asReversed()) {
        computeInsetsMethod.replaceInstruction(retIdx, hookInsn)
        computeInsetsMethod.addInstructions(retIdx + 1, "return-void")
    }
}

internal fun installVoiceOrbConfigurationChangedHook(configChangedMethod: MutableMethod) {
    val impl = configChangedMethod.implementation
        ?: throw PatchException("onConfigurationChanged has no implementation")
    if (impl.registerCount < 2) {
        throw PatchException(
            "onConfigurationChanged register count too small (need >= 2 for p0..p1): ${impl.registerCount}",
        )
    }
    if (configChangedMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "onConfigurationChanged")) {
        return
    }
    configChangedMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $VOICE_ORB_RUNTIME_TYPE->" +
            "onConfigurationChanged(Ljava/lang/Object;Landroid/content/res/Configuration;)V",
    )
}

internal fun installFloatingBottomBarSuppressionHook(
    modeSelectMethod: MutableMethod,
    vkAreaEnumType: String,
    vkAreaEnumField: String,
) {
    val impl = modeSelectMethod.implementation
        ?: throw PatchException("DefaultRamblerUiManager mode selector has no implementation")
    if (impl.registerCount < 1) {
        throw PatchException(
            "DefaultRamblerUiManager mode selector register count too small (need >= 1 for v0): ${impl.registerCount}",
        )
    }
    if ((modeSelectMethod.accessFlags and AccessFlags.STATIC.value) == 0 ||
        modeSelectMethod.parameterTypes.isNotEmpty()
    ) {
        throw PatchException(
            "DefaultRamblerUiManager mode selector must be static 0-arg for safe v0 scratch usage: " +
                "${modeSelectMethod.definingClass}->${modeSelectMethod.name}",
        )
    }
    if (modeSelectMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "isFloatingModeActive")) {
        return
    }
    val firstInsn = impl.instructions.firstOrNull()
        ?: throw PatchException("DefaultRamblerUiManager mode selector has no instructions")
    modeSelectMethod.addInstructionsWithLabels(
        0,
        """
        invoke-static {}, $VOICE_ORB_RUNTIME_TYPE->isFloatingModeActive()Z
        move-result v0
        if-eqz v0, :rambler_stock_ui_area
        sget-object v0, $vkAreaEnumType->$vkAreaEnumField:$vkAreaEnumType
        return-object v0
        """.trimIndent(),
        ExternalLabel("rambler_stock_ui_area", firstInsn),
    )
}

internal fun installAccessPointsPanelCompactHook(onMeasureMethod: MutableMethod) {
    val impl = onMeasureMethod.implementation
        ?: throw PatchException("AccessPointsPanel.onMeasure has no implementation")
    if (impl.registerCount < 3) {
        throw PatchException(
            "AccessPointsPanel.onMeasure register count too small (need >= 3 for p0..p2): ${impl.registerCount}",
        )
    }
    if (onMeasureMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "compactLegacyAccessPointsPanel")) {
        return
    }
    onMeasureMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $VOICE_ORB_RUNTIME_TYPE->compactLegacyAccessPointsPanel(Landroid/view/ViewGroup;)V",
    )
}

/**
 * Fixes Gboard's {@code VoiceKeyboardFacilitator} widget listener ({@code Lkrt.gi}) so tapping
 * Rambler+ inside the built-in horizontal or vertical Native Voice Toolbar ({@code VOICE -> RAMBLER}
 * transition) updates the facilitator's active mode to {@code RAMBLER} and continues dictation
 * instead of calling {@code VoiceInputManager.stopListeningVoice(USER_TERMINATED)} (which caused a
 * 1-frame flicker). All non-Rambler mode exits ({@code PK}, {@code STYLUS}, etc.) retain stock
 * behavior.
 */
internal fun installNativeVoiceToolbarRamblerFixHook(targets: NativeVoiceToolbarRamblerFixTargets) {
    val method = targets.listenerMethod
    val impl = method.implementation
        ?: throw PatchException("VoiceKeyboardFacilitator listener method has no implementation")
    val insns = impl.instructions
    if (targets.insertIndex < 0 || targets.insertIndex >= targets.skipTargetIndex ||
        targets.skipTargetIndex >= insns.size
    ) {
        throw PatchException(
            "Invalid Native Voice Toolbar Rambler fix indices: insert=${targets.insertIndex}, " +
                "skip=${targets.skipTargetIndex}, size=${insns.size}",
        )
    }
    val startedReg = targets.startedRegister
    val curReg = targets.currentModeRegister
    val facReg = targets.facilitatorRegister
    val voiceReg = targets.voiceEnumRegister
    if (startedReg !in 0..15 || curReg !in 0..15 || facReg !in 0..15 || voiceReg !in 0..15) {
        throw PatchException(
            "Native Voice Toolbar Rambler fix registers must be 4-bit (<16): " +
                "started=v$startedReg, cur=v$curReg, fac=v$facReg, voice=v$voiceReg",
        )
    }
    if (startedReg == curReg || startedReg == facReg || startedReg == voiceReg) {
        throw PatchException(
            "Native Voice Toolbar Rambler fix scratch register v$startedReg collides with live registers " +
                "(cur=v$curReg, fac=v$facReg, voice=v$voiceReg)",
        )
    }

    // Idempotent: skip if already patched with RAMBLER transition guard before skipTargetIndex.
    val alreadyPatched = insns.take(targets.skipTargetIndex).any { insn ->
        if (insn.opcode != Opcode.SGET_OBJECT) return@any false
        val fRef = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? FieldReference
        fRef?.definingClass == targets.modeEnumType &&
            fRef.name == targets.ramblerEnumField &&
            fRef.type == targets.modeEnumType
    }
    if (alreadyPatched) {
        return
    }

    val stopBodyFirstInsn = method.getInstruction(targets.insertIndex)
    val skipTargetInsn = method.getInstruction(targets.skipTargetIndex)
    method.addInstructionsWithLabels(
        targets.insertIndex,
        """
        sget-object v$startedReg, ${targets.modeEnumType}->${targets.ramblerEnumField}:${targets.modeEnumType}
        if-ne v$curReg, v$startedReg, :not_rambler_transition
        iput-object v$curReg, v$facReg, ${targets.facilitatorType}->${targets.facilitatorModeField}:${targets.modeEnumType}
        goto/16 :rambler_continue
        """.trimIndent(),
        ExternalLabel("not_rambler_transition", stopBodyFirstInsn),
        ExternalLabel("rambler_continue", skipTargetInsn),
    )
}

/**
 * Redirects {@code VoiceImeUtils.sendLaunchVoiceEventToInputBundle} ({@code -10042}) to Rambler+
 * ({@code -10217}) with Gboard's canonical access-point event source marker whenever the user has
 * Rambler+ selected, while leaving {@code -10042} untouched whenever Normal Voice is selected.
 */
internal fun installVoiceToolbarLaunchParityHook(targets: VoiceToolbarParityTargets) {
    val method = targets.launchVoiceMethod
    val impl = method.implementation
        ?: throw PatchException("VoiceImeUtils launch method has no implementation")
    val insns = impl.instructions
    if (targets.launchConstIndex < 0 ||
        targets.launchEventMoveResultIndex <= targets.launchConstIndex ||
        targets.launchEventMoveResultIndex >= insns.size
    ) {
        throw PatchException(
            "Invalid Voice Toolbar launch parity indices: const=${targets.launchConstIndex}, " +
                "eventMove=${targets.launchEventMoveResultIndex}, size=${insns.size}",
        )
    }
    val keyReg = targets.launchKeyCodeRegister
    val eventReg = targets.launchEventRegister
    if (keyReg !in 0..255 || eventReg !in 0..65535) {
        throw PatchException(
            "Voice Toolbar launch parity registers out of range: keyReg=v$keyReg, eventReg=v$eventReg",
        )
    }

    // Idempotent: skip if already hooked.
    val alreadyPatched = insns.any { insn ->
        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.definingClass == VOICE_TOOLBAR_RUNTIME_TYPE &&
            ref.name == "resolveLaunchVoiceKeyCode"
    }
    if (alreadyPatched) {
        return
    }

    // Insert higher index first so launchConstIndex does not shift.
    val prepareInvoke = if (eventReg < 16) {
        "invoke-static {v$eventReg}, $VOICE_TOOLBAR_RUNTIME_TYPE->prepareLaunchEventForRamblerIfNeeded(Ljava/lang/Object;)V"
    } else {
        "invoke-static/range {v$eventReg .. v$eventReg}, $VOICE_TOOLBAR_RUNTIME_TYPE->prepareLaunchEventForRamblerIfNeeded(Ljava/lang/Object;)V"
    }
    method.addInstructions(targets.launchEventMoveResultIndex + 1, prepareInvoke)

    val resolveInvoke = if (keyReg < 16) {
        "invoke-static {v$keyReg}, $VOICE_TOOLBAR_RUNTIME_TYPE->resolveLaunchVoiceKeyCode(I)I"
    } else {
        "invoke-static/range {v$keyReg .. v$keyReg}, $VOICE_TOOLBAR_RUNTIME_TYPE->resolveLaunchVoiceKeyCode(I)I"
    }
    method.addInstructions(
        targets.launchConstIndex + 1,
        """
        $resolveInvoke
        move-result v$keyReg
        """.trimIndent(),
    )
}

/**
 * Hooks the non-AL widget Rambler controller's {@code onIdle()} method ({@code Lflw.c()}) so
 * returning to {@code IDLING} cleanly pops {@code RAMBLER} back to the user's floating
 * horizontal/vertical {@code VOICE} toolbar instead of leaving the Rambler widget stuck on screen.
 */
internal fun installWidgetRamblerIdleRestoreHook(targets: VoiceToolbarParityTargets) {
    val method = targets.widgetRamblerIdleMethod ?: return
    val baseType = targets.widgetBaseControllerType
        ?: throw PatchException("Missing widgetBaseControllerType for widget Rambler idle hook")
    val stateField = targets.widgetBaseStateField
        ?: throw PatchException("Missing widgetBaseStateField for widget Rambler idle hook")
    val stateType = targets.widgetBaseStateType
        ?: throw PatchException("Missing widgetBaseStateType for widget Rambler idle hook")
    val impl = method.implementation
        ?: throw PatchException("Widget Rambler idle method has no implementation")
    val insns = impl.instructions

    // Idempotent: skip if already hooked.
    val alreadyPatched = insns.any { insn ->
        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.definingClass == VOICE_TOOLBAR_RUNTIME_TYPE &&
            ref.name == "capturePreIdleWidgetState"
    }
    if (alreadyPatched) {
        return
    }

    val thisReg = impl.registerCount - 1
    if (thisReg !in 1..15) {
        throw PatchException(
            "Widget Rambler idle method register layout unsupported (registerCount=${impl.registerCount}, thisReg=v$thisReg)",
        )
    }

    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
    if (returnIndices.isEmpty()) {
        throw PatchException("Widget Rambler idle method has no return-void instruction")
    }

    // Replace each return-void from highest index down so existing branch labels targeting
    // return-void stay attached to our restore call and fall through into return-void.
    for (retIdx in returnIndices.asReversed()) {
        method.addInstructions(retIdx + 1, "return-void")
        method.replaceInstruction(
            retIdx,
            "invoke-static {}, $VOICE_TOOLBAR_RUNTIME_TYPE->restoreVoiceToolbarAfterRamblerIdle()V",
        )
    }

    // Capture pre-idle state at entry before super.onIdle() resets the field to IDLING.
    method.addInstructions(
        0,
        """
        iget-object v0, v$thisReg, $baseType->$stateField:$stateType
        invoke-static {v0}, $VOICE_TOOLBAR_RUNTIME_TYPE->capturePreIdleWidgetState(Ljava/lang/Object;)V
        """.trimIndent(),
    )
}

internal fun installLegacyWaveformCloseHook(targets: WaveformTargets) {
    installLegacyWaveformCloseHook(targets.legacyCloseMethod)
}

internal fun installLegacyWaveformCloseHook(closeMethod: MutableMethod) {
    val impl = closeMethod.implementation
        ?: throw PatchException("Rambler legacy close method has no implementation")
    val alreadyHooked = impl.instructions.any { insn ->
        val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.definingClass == LEGACY_WAVEFORM_RUNTIME_TYPE && ref.name == "onStop"
    }
    if (!alreadyHooked) {
        closeMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V",
        )
    }
}

internal fun installVoiceLifecycleStatsHooks(targets: VoiceLifecycleTargets) {
    targets.onVoiceStartMethod.addInstructions(
        0,
        """
        invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStart()V
        invoke-static/range {p0 .. p0}, $TEXT_PIPELINE_TYPE->onVoiceStart(Ljava/lang/Object;)V
        """.trimIndent(),
    )
    targets.onListeningStopMethod.addInstructions(
        0,
        "invoke-static {}, $DICTATION_STATS_TYPE->onListeningStop()V",
    )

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

    val abortMethod = targets.abortVoiceSessionMethod
    val abortIdx = targets.abortVoiceSessionActiveStringIndex
    val abortInsns = abortMethod?.implementation?.instructions
    if (abortMethod != null && abortIdx != null && abortInsns != null && abortIdx + 1 <= abortInsns.size) {
        abortMethod.addInstructions(
            abortIdx + 1,
            "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceAbort()V",
        )
    }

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

internal fun installVoiceStartKeyboardSyncHook(targets: VoiceLifecycleTargets) {
    targets.onVoiceStartMethod.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $TEXT_PIPELINE_TYPE->onVoiceStart(Ljava/lang/Object;)V",
    )
}

internal fun installToolbarAccessPointHooks(targets: AccessPointTargets) {
    val orderMethod = targets.orderFactoryMethod
    val orderImpl = orderMethod.implementation
        ?: throw PatchException("AccessPoint order factory has no implementation")
    val alreadyHookedOrder = orderImpl.instructions.any { insn ->
        (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("RamblerToolbarAccessPoint;->includeOrderCatalog") == true
    }
    if (!alreadyHookedOrder) {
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
    }

    val owner = targets.controllerOwnerClass
    val ctor = targets.controllerConstructor
    val alreadyWrappedCtor = owner.methods.any { m ->
        m.name == "<init>" &&
            m.parameterTypes.lastOrNull()?.toString() == TOOLBAR_ACCESS_POINT_TYPE
    }
    if (!alreadyWrappedCtor) {
        val origImpl = ctor.implementation
            ?: throw PatchException("AccessPoint controller constructor has no implementation")
        val origInsns = origImpl.instructions
        check(origInsns.any { it.opcode == Opcode.RETURN_VOID }) {
            "AccessPoint controller constructor has no return-void"
        }
        val origParams = ctor.parameters.map {
            ImmutableMethodParameter(it.type, it.annotations, it.name)
        }
        val origParamTypes = origParams.map { it.type }
        check(origParamTypes.size == 2 && origParamTypes[0] == "Landroid/content/Context;") {
            "Unexpected AccessPoint controller constructor signature: $origParamTypes"
        }
        val p2IsWide = origParamTypes[1] == "J" || origParamTypes[1] == "D"
        val delegateParams = origParams + ImmutableMethodParameter(
            TOOLBAR_ACCESS_POINT_TYPE,
            emptySet(),
            null,
        )
        // Appending 1 trailing sentinel parameter + bumping registerCount by 1 preserves every
        // existing local and parameter register index in the original constructor body verbatim.
        val delegateImpl = ImmutableMethodImplementation(
            origImpl.registerCount + 1,
            origInsns,
            origImpl.tryBlocks,
            origImpl.debugItems,
        )
        val delegateCtor = ImmutableMethod(
            owner.type,
            "<init>",
            delegateParams,
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            delegateImpl,
        ).toMutable()

        val wrapperRegCount = if (p2IsWide) 5 else 4
        val delegateArgs = if (p2IsWide) "{p0, p1, p2, p3, v0}" else "{p0, p1, p2, v0}"
        val paramDesc = origParamTypes.joinToString("")
        val wrapperCtor = ImmutableMethod(
            owner.type,
            "<init>",
            origParams,
            "V",
            ctor.accessFlags,
            ctor.annotations,
            ctor.hiddenApiRestrictions,
            MutableMethodImplementation(wrapperRegCount),
        ).toMutable()
        // Capture p1 (Context) at wrapper entry: delegate to the private copy of the stock
        // constructor first so p0 is fully initialized, while wrapper p1 stays untouched even
        // when R8 reuses p1 for a non-Context local before return-void inside the stock body.
        wrapperCtor.addInstructions(
            0,
            """
            const/4 v0, 0x0
            invoke-direct $delegateArgs, ${owner.type}-><init>(${paramDesc}${TOOLBAR_ACCESS_POINT_TYPE})V
            invoke-static/range {p0 .. p1}, $TOOLBAR_ACCESS_POINT_TYPE->afterControllerCreated(Ljava/lang/Object;Landroid/content/Context;)V
            return-void
            """.trimIndent(),
        )

        owner.methods.remove(ctor)
        owner.methods.add(delegateCtor)
        owner.methods.add(wrapperCtor)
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

internal fun installAgenticCtorStartupHook(targets: AgenticExtensionTargets) {
    val ctor = targets.contextConstructor
    val impl = ctor.implementation
        ?: throw PatchException("AgenticDictationExtension.<init> has no instructions")
    val insns = impl.instructions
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
    } ?: throw PatchException(
        "AgenticDictationExtension.<init> is missing super.<init> call on ${targets.extensionClass.type}",
    )
    val pIdx = targets.contextParamIndex
    val ctorParamWords = ctor.parameterTypes.sumOf {
        if (it.toString() == "J" || it.toString() == "D") 2 else 1
    }
    val actualContextReg = impl.registerCount - 1 - ctorParamWords + pIdx
    val invokeInsn = if (actualContextReg <= 15 && pIdx <= 15) {
        "invoke-static {p$pIdx}, $CONTACTS_RUNTIME_TYPE->onRamblerStart(Landroid/content/Context;)V"
    } else {
        "invoke-static/range {p$pIdx .. p$pIdx}, $CONTACTS_RUNTIME_TYPE->onRamblerStart(Landroid/content/Context;)V"
    }
    ctor.addInstructions(superInitIdx + 1, invokeInsn)
}

internal fun installAgenticExtensionCaptureHook(agenticTargets: AgenticExtensionTargets) {
    // Capture live AgenticDictationExtension instance right before constructor return-void
    // (using p0 only so R8 register reuse of p1 on 18.8.0+ is never touched).
    val ctor = agenticTargets.contextConstructor
    val ctorImpl = ctor.implementation
        ?: throw PatchException("AgenticDictationExtension.<init> has no implementation")
    if (ctor.hasMethodCall(SPACEBAR_TRIGGER_TYPE, "onAgenticExtensionCreated")) {
        return
    }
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
}

internal fun installSpacebarTriggerHooks(
    agenticTargets: AgenticExtensionTargets,
    targets: SpacebarTriggerTargets,
) {
    // 1. Capture live AgenticDictationExtension instance right before constructor return-void
    //    (idempotent, shared with Voice Orb).
    installAgenticExtensionCaptureHook(agenticTargets)

    // 2. Intercept Spacebar long-press (-10022, "space") at entry of LanguagePickerExtension.consumeEvent.
    val consumeMethod = targets.consumeEventMethod
    val consumeImpl = consumeMethod.implementation
        ?: throw PatchException("LanguagePickerExtension.consumeEvent has no implementation")
    if (!consumeMethod.hasMethodCall(SPACEBAR_TRIGGER_TYPE, "maybeHandleSpaceLongPress")) {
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
    }

    // 3. Wrap LanguagePickerExtension.getInitialKeyboardState (3 regs / 0 locals -> rename stock
    //    method to private helper and replace with a 7-register wrapper so we always invoke the
    //    stock state and clear ONLY NO_IME_PICKER (0x10000000000L) via `& ~0x10000000000L`
    //    (`-0x10000000001L`), preserving every other stock keyboard state bit).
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
            MutableMethodImplementation(7),
        ).toMutable()
        val paramDesc = paramTypes.joinToString("")
        // Use addInstructionsWithLabels (even with no external labels) so Morphe rebinds
        // the internal `:rambler_keep_initial_state` label to `wrapper`'s implementation.
        // Plain `addInstructions` leaves internal labels bound to the temporary inline-smali
        // method, which breaks branch offsets if another patch ever prepends instructions.
        wrapper.addInstructionsWithLabels(
            0,
            """
            invoke-direct {p0, p1, p2}, ${langPickerClass.type}->$helperName($paramDesc)J
            move-result-wide v0
            invoke-static {p0}, $SPACEBAR_TRIGGER_TYPE->shouldClearNoImePickerState(Ljava/lang/Object;)Z
            move-result v2
            if-eqz v2, :rambler_keep_initial_state
            const-wide v2, -0x10000000001L
            and-long/2addr v0, v2
            :rambler_keep_initial_state
            return-wide v0
            """.trimIndent(),
        )
        langPickerClass.methods.add(wrapper)
    }

    // 4. Observe keyboard touch release via a branchless wrapper on SoftKeyboardView.dispatchTouchEvent(MotionEvent)Z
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
        softKeyboardClass.methods.add(touchWrapper)
    }
}

internal fun installBluetoothAudioHooks(targets: BluetoothAudioTargets) {
    // 1. Pin AudioRecord preferred input device before startRecording() in MicrophoneInputStream.<init>().
    val micCtor = targets.micStreamCtor
    if (micCtor != null &&
        targets.micStreamStartRecordingIndex >= 0 &&
        targets.micStreamAudioRecordRegister >= 0 &&
        !micCtor.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "configureAudioRecordBeforeStart")
    ) {
        val reg = targets.micStreamAudioRecordRegister
        // Replace startRecording() in-place and re-append it right after so any branch/try label
        // anchored at startRecording() executes configureAudioRecordBeforeStart first.
        micCtor.replaceInstruction(
            targets.micStreamStartRecordingIndex,
            "invoke-static/range {v$reg .. v$reg}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->configureAudioRecordBeforeStart(Landroid/media/AudioRecord;)V",
        )
        micCtor.addInstructions(
            targets.micStreamStartRecordingIndex + 1,
            "invoke-virtual/range {v$reg .. v$reg}, Landroid/media/AudioRecord;->startRecording()V",
        )
    }

    // 2. Wrap VoiceInputUtils.isBluetoothMicEnabled(Context)Z without shifting instructions.
    val utilsClass = targets.voiceInputUtilsClass
    val utilsMethod = targets.isBluetoothMicEnabledMethod
    val utilsImpl = utilsMethod?.implementation
    val stockBtHelperName = "morpheRamblerStockUseBtMic"
    if (utilsClass != null && utilsMethod != null && utilsImpl != null &&
        utilsClass.methods.none { it.name == stockBtHelperName }
    ) {
        val params = listOf(
            ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
        )
        val origName = utilsMethod.name
        val origAccess = utilsMethod.accessFlags
        val origAnnotations = utilsMethod.annotations
        val origHidden = utilsMethod.hiddenApiRestrictions

        utilsClass.methods.remove(utilsMethod)
        val renamed = ImmutableMethod(
            utilsClass.type,
            stockBtHelperName,
            params,
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            utilsImpl,
        ).toMutable()
        utilsClass.methods.add(renamed)

        val wrapper = ImmutableMethod(
            utilsClass.type,
            origName,
            params,
            "Z",
            origAccess,
            origAnnotations,
            origHidden,
            MutableMethodImplementation(2),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
            invoke-static {p0}, ${utilsClass.type}->$stockBtHelperName(Landroid/content/Context;)Z
            move-result v0
            invoke-static {p0, v0}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->overrideUseBluetoothMic(Landroid/content/Context;Z)Z
            move-result v0
            return v0
            """.trimIndent(),
        )
        utilsClass.methods.add(wrapper)
    }

    // 3. AudioFocusHandler.requestFocus(Runnable)Z: tighten 2000ms SCO wait & cancel pending keep-warm clear.
    val focusClass = targets.audioFocusHandlerClass
    val reqMethod = targets.requestFocusMethod
    val reqImpl = reqMethod?.implementation
    val stockReqHelperName = "morpheRamblerStockRequestFocus"
    if (focusClass != null && reqMethod != null && reqImpl != null &&
        focusClass.methods.none { it.name == stockReqHelperName }
    ) {
        if (targets.requestFocusTimeoutConstIndex >= 0 &&
            targets.requestFocusTimeoutRegister >= 0 &&
            !reqMethod.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "resolveScoTimeoutMs")
        ) {
            val reg = targets.requestFocusTimeoutRegister
            reqMethod.addInstructions(
                targets.requestFocusTimeoutConstIndex + 1,
                """
                invoke-static/range {v$reg .. v${reg + 1}}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->resolveScoTimeoutMs(J)J
                move-result-wide v$reg
                """.trimIndent(),
            )
        }

        val reqParams = listOf(
            ImmutableMethodParameter("Ljava/lang/Runnable;", emptySet(), null),
        )
        val origName = reqMethod.name
        val origAccess = reqMethod.accessFlags
        val origAnnotations = reqMethod.annotations
        val origHidden = reqMethod.hiddenApiRestrictions
        val updatedImpl = reqMethod.implementation!!

        focusClass.methods.remove(reqMethod)
        val renamedReq = ImmutableMethod(
            focusClass.type,
            stockReqHelperName,
            reqParams,
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            updatedImpl,
        ).toMutable()
        focusClass.methods.add(renamedReq)

        val reqWrapper = ImmutableMethod(
            focusClass.type,
            origName,
            reqParams,
            "Z",
            origAccess,
            origAnnotations,
            origHidden,
            MutableMethodImplementation(3),
        ).toMutable()
        reqWrapper.addInstructions(
            0,
            """
            invoke-static {}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->onAudioFocusRequested()V
            invoke-direct {p0, p1}, ${focusClass.type}->$stockReqHelperName(Ljava/lang/Runnable;)Z
            move-result v0
            return v0
            """.trimIndent(),
        )
        focusClass.methods.add(reqWrapper)
    }

    // 4. AudioFocusHandler.releaseFocus()V: defer clearCommunicationDevice() in earbuds_fast keep-warm mode.
    val relMethod = targets.releaseFocusMethod
    if (relMethod != null &&
        targets.releaseFocusClearCallIndex >= 0 &&
        targets.releaseFocusAudioManagerRegister >= 0 &&
        !relMethod.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "handleClearCommunicationDevice")
    ) {
        val amReg = targets.releaseFocusAudioManagerRegister
        relMethod.replaceInstruction(
            targets.releaseFocusClearCallIndex,
            "invoke-static/range {v$amReg .. v$amReg}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->handleClearCommunicationDevice(Landroid/media/AudioManager;)V",
        )
    }
}

internal fun installPerAppAutocorrectHooks(targets: PerAppAutocorrectTargets) {
    val latinImeClass = targets.latinImeClass
    val stockMethod = targets.shouldAutoCorrectMethod
    val stockHelperName = "morpheRamblerStockShouldAutoCorrect"
    if (latinImeClass.methods.any { it.name == stockHelperName }) {
        return
    }
    val origName = stockMethod.name
    val origParams = stockMethod.parameters.toList()
    val origParamTypes = stockMethod.parameterTypes.map { it.toString() }
    val origReturnType = stockMethod.returnType
    val origAccessFlags = stockMethod.accessFlags
    val origAnnotations = stockMethod.annotations.toSet()
    val origHiddenApiRestrictions = stockMethod.hiddenApiRestrictions.toSet()
    val origImpl = stockMethod.implementation ?: return

    val paramDescriptor = origParamTypes.joinToString("")
    val stockHelper = ImmutableMethod(
        latinImeClass.type,
        stockHelperName,
        origParams,
        origReturnType,
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        origImpl,
    ).toMutable()
    latinImeClass.methods.remove(stockMethod)
    latinImeClass.methods.add(stockHelper)

    val wrapper = ImmutableMethod(
        latinImeClass.type,
        origName,
        origParams,
        origReturnType,
        origAccessFlags,
        origAnnotations,
        origHiddenApiRestrictions,
        MutableMethodImplementation(4),
    ).toMutable()
    wrapper.addInstructionsWithLabels(
        0,
        """
        invoke-static {p1}, $PER_APP_AUTOCORRECT_RUNTIME_TYPE->shouldDisableAutocorrect(Landroid/view/inputmethod/EditorInfo;)Z
        move-result v0
        if-eqz v0, :rambler_stock_ac
        const/4 v0, 0x0
        return v0
        :rambler_stock_ac
        invoke-direct {p0, p1, p2}, ${latinImeClass.type}->$stockHelperName($paramDescriptor)$origReturnType
        move-result v0
        return v0
        """.trimIndent(),
    )
    latinImeClass.methods.add(wrapper)
}

internal fun installRowSwipeUndoHooks(targets: UndoExtensionTargets) {
    installRowSwipeUndoExtensionHook(targets)
    installRowSwipeTouchHook(targets.softKeyboardViewClass)
}

internal fun installRowSwipeUndoExtensionHook(targets: UndoExtensionTargets) {
    // 1. Capture Gboard's live UndoExtension instance at the end of its constructor.
    val ctor = targets.undoExtensionCtor
    val ctorImpl = ctor.implementation
        ?: throw PatchException("UndoExtension.<init> has no instructions")
    if (!ctor.hasMethodCall(ROW_SWIPE_UNDO_RUNTIME_TYPE, "onUndoExtensionCreated")) {
        val returnIndices = ctorImpl.instructions.indices.filter { idx ->
            ctorImpl.instructions[idx].opcode == Opcode.RETURN_VOID
        }
        if (returnIndices.isEmpty()) {
            throw PatchException(
                "UndoExtension.<init> has no return-void on ${targets.undoExtensionClass.type}",
            )
        }
        for (retIdx in returnIndices.asReversed()) {
            ctor.addInstructions(
                retIdx,
                "invoke-static/range {p0 .. p0}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onUndoExtensionCreated(Ljava/lang/Object;)V",
            )
        }
    }
}

internal fun installRowSwipeTouchHook(softKeyboardClass: MutableClass) {
    // 2. Wrap SoftKeyboardView.dispatchTouchEvent(MotionEvent)Z without shifting any existing
    //    wrapper instructions (preserves GboardWu's clipboard wrapper and RamblerSpacebarTrigger).
    val nextHelperName = "morpheRamblerRowSwipeNextDispatchTouch"
    if (softKeyboardClass.methods.any { it.name == nextHelperName }) {
        return
    }
    val dispatchTouch = softKeyboardClass.methods.singleOrNull { m ->
        m.name == "dispatchTouchEvent" &&
            m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;") &&
            m.returnType == "Z"
    } ?: throw PatchException(
        "FAIL-CLOSED: ${softKeyboardClass.type}->dispatchTouchEvent(Landroid/view/MotionEvent;)Z not found.",
    )
    val dispatchImpl = dispatchTouch.implementation
        ?: throw PatchException(
            "FAIL-CLOSED: ${softKeyboardClass.type}->dispatchTouchEvent(Landroid/view/MotionEvent;)Z has no implementation.",
        )

    val touchParams = listOf(
        ImmutableMethodParameter("Landroid/view/MotionEvent;", emptySet(), null),
    )
    val touchAccess = dispatchTouch.accessFlags
    val touchAnnotations = dispatchTouch.annotations
    val touchHiddenApi = dispatchTouch.hiddenApiRestrictions

    softKeyboardClass.methods.remove(dispatchTouch)

    val renamedNext = ImmutableMethod(
        softKeyboardClass.type,
        nextHelperName,
        touchParams,
        "Z",
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        dispatchImpl,
    ).toMutable()
    softKeyboardClass.methods.add(renamedNext)

    val wrapper = ImmutableMethod(
        softKeyboardClass.type,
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
        invoke-static {p0, p1}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onKeyboardTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)Z
        move-result v0
        if-eqz v0, :rambler_row_swipe_next
        const/4 v0, 0x1
        return v0
        :rambler_row_swipe_next
        invoke-direct {p0, p1}, ${softKeyboardClass.type}->$nextHelperName(Landroid/view/MotionEvent;)Z
        move-result v0
        return v0
        """.trimIndent(),
    )
    softKeyboardClass.methods.add(wrapper)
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

    // Selected feature gates
    putBool("FEATURE_WAVEFORM", RamblerFeature.WAVEFORM in state.selectedFeatures)
    putBool("FEATURE_CUSTOM_INSTRUCTIONS", RamblerFeature.CUSTOM_INSTRUCTIONS in state.selectedFeatures)
    putBool("FEATURE_PERSONAL_DICTIONARY", RamblerFeature.PERSONAL_DICTIONARY in state.selectedFeatures)
    putBool("FEATURE_CONTACT_NAMES", RamblerFeature.CONTACT_NAMES in state.selectedFeatures)
    putBool("FEATURE_CURSOR_EDITING", RamblerFeature.CURSOR_EDITING in state.selectedFeatures)
    putBool("FEATURE_APP_CONTEXT", RamblerFeature.APP_CONTEXT in state.selectedFeatures)
    putBool("FEATURE_PRODUCTIVITY_TOOLS", RamblerFeature.PRODUCTIVITY_TOOLS in state.selectedFeatures)
    putBool("FEATURE_BANGLA_LITE_SCRIPT", RamblerFeature.BANGLA_LITE_SCRIPT in state.selectedFeatures)
    putBool("FEATURE_BANGLA_PHONETIC", RamblerFeature.BANGLA_PHONETIC in state.selectedFeatures)
    putBool("FEATURE_RAMBLER_EXTRAS", RamblerFeature.RAMBLER_EXTRAS in state.selectedFeatures)
    putBool("FEATURE_HIDDEN_FLAGS", RamblerFeature.HIDDEN_FLAGS in state.selectedFeatures)
    putBool("FEATURE_AT_MENTION_SUGGESTIONS", RamblerFeature.AT_MENTION_SUGGESTIONS in state.selectedFeatures)
    putBool("FEATURE_AMOLED_DARK_KEYBOARD", RamblerFeature.AMOLED_DARK_KEYBOARD in state.selectedFeatures)
    putBool("FEATURE_CLIPBOARD_REORDER", RamblerFeature.CLIPBOARD_REORDER in state.selectedFeatures)
    putBool("FEATURE_VOICE_ORB", RamblerFeature.VOICE_ORB in state.selectedFeatures)
    putBool(
        "FEATURE_ROW_SWIPE_UNDO",
        RamblerFeature.ROW_SWIPE_UNDO in state.selectedFeatures && state.rowSwipeTouchHookInstalled,
    )
    putBool("FEATURE_UNLIMITED_UNDO", RamblerFeature.UNLIMITED_UNDO in state.selectedFeatures)
    putBool("FEATURE_UNLIMITED_TRANSLATE", RamblerFeature.UNLIMITED_TRANSLATE in state.selectedFeatures)
    putBool("FEATURE_SPELL_CHECKER_CHIPS", RamblerFeature.SPELL_CHECKER_CHIPS in state.selectedFeatures)
    putBool("FEATURE_ACCESSIBILITY_MENU_FIX", RamblerFeature.ACCESSIBILITY_MENU_FIX in state.selectedFeatures)
    putBool("FEATURE_PER_APP_AUTOCORRECT", state.perAppAutocorrectHookInstalled)

    // Flag bindings (resolved or 18.5.4 defaults)
    val flags = state.flagTargets
    putStr("FLAG_NAME_FIELD", flags?.flagNameField ?: "a")
    putStr("FLAG_RECOMPUTE_METHOD", flags?.recomputeMethod?.name ?: "x")
    putStr("FLAG_NOTIFY_METHOD", flags?.notifyMethod ?: "t")

    // Hidden flag OVERRIDE layer bindings (resolved dynamically; fail-closed empty if resolution
    // was attempted and pattern was missing; 18.5.4 defaults only when resolution was not run)
    val hiddenFlags = state.hiddenFlagOverrideTargets
    val hiddenFallback = !state.hiddenFlagOverrideResolutionAttempted
    putStr("HIDDEN_FLAG_FACTORY_CLASS", hiddenFlags?.factoryClass ?: if (hiddenFallback) "okf" else "")
    putStr("HIDDEN_FLAG_PRIORITY_CLASS", hiddenFlags?.priorityClass ?: if (hiddenFallback) "olk" else "")
    putStr("HIDDEN_FLAG_WRITER_FACTORY_METHOD", hiddenFlags?.writerFactoryMethod ?: if (hiddenFallback) "g" else "")
    putStr("HIDDEN_FLAG_SET_BOOL_METHOD", hiddenFlags?.setBoolMethod ?: if (hiddenFallback) "e" else "")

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

    // AndroidX Preference launch bindings (resolved or 18.5.4 defaults)
    val prefLaunch = state.prefLaunchTargets
    putStr("PREF_CONTEXT_FIELD", prefLaunch?.contextField ?: "j")
    putStr("PREF_INTENT_FIELD", prefLaunch?.intentField ?: "s")

    // AgenticDictationExtension fields for per-app custom instructions (resolved or 18.5.4 defaults)
    val bundle = state.sessionBundleTargets
    putStr(
        "AGENTIC_CONTEXT_FIELD",
        bundle?.contextField ?: state.activateHookTargets?.contextField ?: "b",
    )
    putStr("AGENTIC_EDITOR_INFO_FIELD", bundle?.editorInfoField ?: "h")

    // InputConnection wrapper interface methods (resolved or 18.5.4 defaults)
    val pipeline = state.commitPipelineTargets
    val spacing = state.appendSpacingTargets
    putStr("PCN_GET_EDITOR_INFO_METHOD", pipeline?.pcnGetEditorInfoMethod ?: "k")
    putStr("PCN_PERFORM_ACTION_METHOD", pipeline?.pcnPerformActionMethod ?: "y")
    putStr("PCN_GET_SURROUNDING_METHOD", spacing?.surroundingMethodName ?: "l")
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

    // Floating Voice Toolbar / Voice Orb IME language switching & native toolbar bindings (resolved or 18.5.4 defaults)
    val vo = state.voiceOrbTargets
    val vt = state.voiceToolbarParityTargets
    putStr("VOICE_ORB_IME_MANAGER_CLASS", vo?.imeManagerClass ?: "pga")
    putStr("VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD", vo?.imeManagerGetInstance ?: "F")
    putStr("VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD", vo?.imeManagerGetCurrent ?: "C")
    putStr("VOICE_ORB_IME_MANAGER_SWITCH_METHOD", vo?.imeManagerSwitch ?: "l")
    putStr("VOICE_ORB_ENABLED_ENTRIES_CLASS", vo?.enabledEntriesClass ?: "peu")
    putStr("VOICE_ORB_ENABLED_ENTRIES_METHOD", vo?.enabledEntriesMethod ?: "a")
    putStr("VOICE_ORB_SWITCH_SOURCE_CLASS", vo?.switchSourceClass ?: "pfi")
    putStr("VOICE_ORB_SWITCH_SOURCE_FIELD", vo?.switchSourceField ?: "c")
    putStr("VOICE_ORB_NATIVE_TOOLBAR_CLASS", vo?.nativeToolbarClass ?: vt?.modeNotificationClass ?: "msg")
    putStr("VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD", vo?.nativeToolbarOpen ?: vt?.modeNotificationOpenVoiceMethod ?: "p")
    putStr("VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD", vo?.nativeToolbarClose ?: "k")

    // Native Voice Toolbar Rambler+ parity bindings (resolved or 18.5.4 defaults)
    putStr("VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS", vt?.ramblerSelectorClass ?: "nca")
    putStr("VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD", vt?.ramblerSelectorMethod ?: "b")
    putStr("VOICE_TOOLBAR_EVENT_SOURCE_FIELD", vt?.eventSourceField ?: "l")
    putStr("VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS", vt?.accessPointSourceClass ?: "mua")
    putStr("VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD", vt?.accessPointSourceField ?: "a")
    putStr("VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD", vt?.modeNotificationGetMethod ?: "d")
    putStr("VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD", vt?.modeNotificationListField ?: "a")
    putStr("VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD", vt?.modeNotificationIsRamblerMethod ?: "t")
    putStr("VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD", vt?.modeNotificationEndRamblerMethod ?: "g")
    putStr("VOICE_TOOLBAR_MODE_ENUM_CLASS", vt?.modeEnumClass ?: "mqz")
    putStr("VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD", vt?.modeEnumVoiceField ?: "c")

    // Native Gboard UndoExtension / UndoStack / UndoRange bindings (resolved or 18.5.4 defaults)
    val undo = state.undoExtensionTargets
    putStr("UNDO_EXTENSION_CLASS", undo?.undoExtensionClassName ?: "ryr")
    putStr("UNDO_EXTENSION_STACK_FIELD", undo?.undoStackFieldName ?: "c")
    putStr("UNDO_EXTENSION_SUSPENDED_FIELD", undo?.undoSuspendedFieldName ?: "f")
    putStr("UNDO_EXTENSION_STEP_METHOD", undo?.undoStepMethodName ?: "u")
    putStr("UNDO_STACK_GET_RANGE_METHOD", undo?.undoStackGetRangeMethodName ?: "b")
    putStr("UNDO_RANGE_OLDER_FIELD", undo?.undoRangeOlderFieldName ?: "b")
    putStr("UNDO_RANGE_NEWER_FIELD", undo?.undoRangeNewerFieldName ?: "c")
    putStr("UNDO_RANGE_CURRENT_ID_FIELD", undo?.undoRangeCurrentIdFieldName ?: "d")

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
    val code = checkNotNull(implementation)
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
            exceptionType,
            code.newLabelForIndex(start),
            code.newLabelForIndex(end),
            code.newLabelForIndex(handler),
        )
    }
}

internal const val JETSON_VOICE_SETTINGS_XML = "res/xml/setting_jetson_voice.xml"
internal const val RAMBLER_VOICE_TYPING_SETTINGS_XML = "res/xml/setting_rambler_voice_typing.xml"

internal object RamblerResourceStateStore {
    private val byContext = WeakHashMap<ResourcePatchContext, LinkedHashSet<RamblerFeature>>()

    @Synchronized
    fun markSelected(context: ResourcePatchContext, feature: RamblerFeature): Boolean {
        val selected = byContext.getOrPut(context) { linkedSetOf() }
        val wasEmpty = selected.isEmpty()
        selected.add(feature)
        return wasEmpty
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
                    "settings and voice tools are inactive. Select at least 'Rambler Waveform " +
                    "Animation' (or 'Rambler Bangla Phonetic & Multilingual Engine') in the patch " +
                    "list to expose them, then pick a Listening style in Rambler Enhancements.",
            )
            return@finalize
        }

        // 1. Register Activity in AndroidManifest.xml with exported=false + internal action
        //    so Android resolves it inside this exact Gboard/GboardWu package even after Package Rename.
        val installBrandIcon = RamblerFeature.BANGLA_LITE_SCRIPT in selected ||
            RamblerFeature.BANGLA_PHONETIC in selected
        if (installBrandIcon) {
            copyRamblerBanglaLauncherIconAssets()
        }
        document("AndroidManifest.xml").use { manifestDoc ->
            registerSettingsActivity(manifestDoc)
            if (installBrandIcon) {
                applyRamblerBanglaLauncherIconManifest(manifestDoc)
            }
            if (RamblerFeature.CUSTOM_INSTRUCTIONS in selected ||
                RamblerFeature.PRODUCTIVITY_TOOLS in selected
            ) {
                ensureLauncherQueries(manifestDoc)
            }
        }

        // 2. Add settings strings (English + Traditional Chinese if present)
        val stringsByFolder = mapOf(
            "values" to listOf(
                "rambler_enhancements_entry_title" to "Rambler Enhancements",
                "rambler_enhancements_entry_summary" to
                    "Bangla engine, Playground, waveforms, instructions, dictation behavior, Bluetooth audio, voice actions & stats",
                "rambler_custom_instructions_entry_title" to "Custom instructions",
                "rambler_custom_instructions_entry_summary" to
                    "Default prompt, quick presets, per-app rules & per-language rules for Rambler",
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
        val voiceXmls = listOf(
            "res/xml/setting_voice_unified.xml",
            "res/xml/setting_voice.xml",
        )

        // 3. Inject a single clean Rambler Enhancements link inside Gboard's Rambler+ screen
        //    (setting_jetson_voice.xml). Do NOT duplicate it onto the parent Voice typing screen
        //    (setting_voice_unified.xml / setting_voice.xml) when setting_jetson_voice.xml exists.
        var hasRamblerVoiceXml = false
        for (xmlPath in listOf(JETSON_VOICE_SETTINGS_XML, RAMBLER_VOICE_TYPING_SETTINGS_XML)) {
            if (!get(xmlPath).isFile) continue
            document(xmlPath).use { doc ->
                injectExhaustiveJetsonVoicePreferences(doc, selected)
            }
            hasRamblerVoiceXml = true
            injectedCount++
        }

        // 4. Fallback only for Gboard builds that lack setting_jetson_voice.xml / setting_rambler_voice_typing.xml
        if (shouldInjectParentVoiceTypingFallback(hasRamblerVoiceXml)) {
            for (xmlPath in voiceXmls) {
                if (!get(xmlPath).isFile) continue
                document(xmlPath).use { doc ->
                    injectSettingsEntryPreference(doc)
                }
                injectedCount++
            }
        }
        if (injectedCount == 0) {
            throw PatchException(
                "Could not locate any Gboard Voice typing settings XML ($JETSON_VOICE_SETTINGS_XML, ${voiceXmls.joinToString()})",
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
        if (RamblerResourceStateStore.markSelected(this, feature)) {
            // Register RamblerEnhancementsActivity during execute so finalize-only patches
            // (such as gboardAboutPageResourcePatch) detect it regardless of finalize order.
            document("AndroidManifest.xml").use { manifestDoc ->
                registerSettingsActivity(manifestDoc)
            }
        }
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
internal val ramblerBanglaLiteScriptResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.BANGLA_LITE_SCRIPT,
    "Expose Rambler Bangla script policy controls inside Gboard's Rambler voice typing screen.",
)
internal val ramblerBanglaPhoneticResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.BANGLA_PHONETIC,
    "Expose Rambler Bangla phonetic & multilingual engine controls inside Gboard's Rambler voice typing screen.",
)
internal val gboardAmoledDarkKeyboardResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.AMOLED_DARK_KEYBOARD,
    "Expose AMOLED Dark Keyboard toggle inside Rambler Enhancements settings.",
)
internal val gboardClipboardReorderResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.CLIPBOARD_REORDER,
    "Expose Clipboard Drag-to-Reorder toggle inside Rambler Enhancements settings.",
)
internal val ramblerToolbarExtrasResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.RAMBLER_EXTRAS,
    "Expose Rambler Toolbar & Revert Extras controls inside Rambler Enhancements settings.",
)
internal val gboardHiddenFlagsOverrideResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.HIDDEN_FLAGS,
    "Expose Hidden Flags Override toggles inside Rambler Enhancements settings.",
)
internal val ramblerAtMentionSuggestionsResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.AT_MENTION_SUGGESTIONS,
    "Expose At-Mention & Email Strip Suggestions controls inside Rambler Enhancements settings.",
)
internal val ramblerVoiceOrbResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.VOICE_ORB,
    "Expose Native Voice Toolbar and classic grid compact layout controls inside Rambler Enhancements settings.",
)
internal val gboardRowSwipeUndoResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.ROW_SWIPE_UNDO,
    "Expose Row 2 & 3 Swipe Undo & Redo controls inside Patches -> Typing Tools & Gestures settings.",
)
internal val gboardUnlimitedUndoResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.UNLIMITED_UNDO,
    "Expose Unlimited Undo History & Proactive Undo toggles inside Patches -> Typing Tools & Gestures.",
)
internal val gboardUnlimitedTranslateResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.UNLIMITED_TRANSLATE,
    "Expose Unlimited Translate & Chunking controls inside Patches -> Typing Tools & Gestures.",
)
internal val gboardSpellCheckerChipsResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.SPELL_CHECKER_CHIPS,
    "Expose Android 12+ Inline Spell Checker Chips controls inside Patches -> Typing Tools & Gestures.",
)
internal val gboardFeaturesMenuAccessibilityResourcePatch = ramblerFeatureSelectionResourcePatch(
    RamblerFeature.ACCESSIBILITY_MENU_FIX,
    "Expose TalkBack Features Menu Focus fix inside Rambler Enhancements.",
)

private fun zhHantSettingsStrings(): List<Pair<String, String>> = listOf(
    "rambler_enhancements_entry_title" to "Rambler 增強功能",
    "rambler_enhancements_entry_summary" to "孟加拉語引擎、即時測試場、聲波動畫、自訂指示、聽寫行為、藍牙低延遲、語音動作與統計",
    "rambler_custom_instructions_entry_title" to "自訂指示",
    "rambler_custom_instructions_entry_summary" to "Rambler 預設提示詞、快捷範本、依應用程式與依語言規則",
)

internal fun injectExhaustiveJetsonVoicePreferences(
    screenDoc: Document,
    selected: Set<RamblerFeature>,
) {
    if (selected.isEmpty()) return

    val root = screenDoc.documentElement
    val categoryTag = root.preferredCategoryTag()

    // Strip Google Play Services' dead "Help & feedback" preference (and any now-empty trailing
    // stock category) from Voice typing -> Rambler+ so users instead use the working GitHub
    // Help & feedback link inside Rambler Enhancements.
    stripDeadJetsonFeedbackPreferences(screenDoc)

    val categoryKey = "rambler_enh_cat_enhancements"
    if (screenDoc.hasPreferenceKey(categoryKey)) return

    val hubKey = "rambler_enh_hub_entry"
    if (screenDoc.hasPreferenceKey(hubKey)) return
    val hubPref = screenDoc.createElement("Preference").apply {
        setAndroidAttr("key", hubKey)
        setAndroidAttr("persistent", "false")
        setAndroidAttr("title", "@string/rambler_enhancements_entry_title")
        setAndroidAttr("summary", "@string/rambler_enhancements_entry_summary")
    }
    val intent = screenDoc.createElement("intent").apply {
        setAndroidAttr("action", OPEN_SETTINGS_ACTION)
    }
    hubPref.appendChild(intent)

    val category = screenDoc.createElement(categoryTag).apply {
        setAndroidAttr("key", categoryKey)
        setAndroidAttr("title", "@string/rambler_enhancements_entry_title")
    }
    if (RamblerFeature.CUSTOM_INSTRUCTIONS in selected) {
        val ciKey = "rambler_enh_custom_instructions_entry"
        if (!screenDoc.hasPreferenceKey(ciKey)) {
            val ciPref = screenDoc.createElement("Preference").apply {
                setAndroidAttr("key", ciKey)
                setAndroidAttr("persistent", "false")
                setAndroidAttr("title", "@string/rambler_custom_instructions_entry_title")
                setAndroidAttr("summary", "@string/rambler_custom_instructions_entry_summary")
            }
            val ciIntent = screenDoc.createElement("intent").apply {
                setAndroidAttr("action", OPEN_SETTINGS_ACTION)
            }
            val sectionExtra = screenDoc.createElement("extra").apply {
                setAndroidAttr("name", "section")
                setAndroidAttr("value", "custom_instructions")
            }
            ciIntent.appendChild(sectionExtra)
            ciPref.appendChild(ciIntent)
            category.appendChild(ciPref)
        }
    }
    category.appendChild(hubPref)
    root.appendChild(category)
}

private fun stripDeadJetsonFeedbackPreferences(screenDoc: Document) {
    val all = screenDoc.getElementsByTagName("*")
    val toRemove = mutableListOf<Element>()
    for (i in 0 until all.length) {
        val el = all.item(i) as? Element ?: continue
        if (isDeadJetsonFeedbackOrHelpElement(el)) {
            toRemove.add(el)
        }
    }
    val affectedParents = linkedSetOf<Element>()
    for (el in toRemove) {
        val parent = el.parentNode as? Element ?: continue
        parent.removeChild(el)
        affectedParents.add(parent)
    }
    // Remove any stock PreferenceCategory that became empty after removing dead feedback/help items.
    for (parent in affectedParents) {
        val isStockCategory = parent.tagName.endsWith("PreferenceCategory") &&
            parent.androidAttr("key")?.startsWith("rambler_enh_cat_") != true
        if (isStockCategory && parent.childElements().isEmpty()) {
            parent.parentNode?.removeChild(parent)
        }
    }
}

private fun isDeadJetsonFeedbackOrHelpElement(el: Element): Boolean {
    val tag = el.tagName
    if (tag.endsWith("PreferenceCategory")
        || tag.endsWith("PreferenceScreen")
        || tag.endsWith("SwitchPreference")
        || tag.endsWith("SwitchPreferenceCompat")
        || tag.endsWith("CheckBoxPreference")
        || tag.endsWith("TwoStatePreference")
        || tag.endsWith("ListPreference")
        || tag.endsWith("EditTextPreference")
    ) {
        return false
    }
    if (el.childElements().any { it.tagName.contains("Preference") }) {
        return false
    }
    val key = el.androidAttr("key")?.lowercase() ?: return false
    if (key.startsWith("rambler_enh_")) return false
    if (key.contains("haptic") || key.contains("vibrate") || key.contains("sound") || key.contains("audio")) {
        return false
    }
    return key.contains("pref_key_jetson_feedback") ||
        key.contains("jetson_feedback") ||
        key.contains("help_and_feedback") ||
        key.contains("help_feedback") ||
        key.endsWith("_feedback") ||
        key == "feedback" ||
        key.endsWith("_help") ||
        key == "help"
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

private fun Element.preferredCategoryTag(): String =
    childElements()
        .firstOrNull { it.tagName.endsWith("PreferenceCategory") }
        ?.tagName
        ?: "androidx.preference.PreferenceCategory"

internal val RAMBLER_BANGLA_ICON_ASSET_PATHS = listOf(
    "drawable/ic_rambler_bangla_bg.xml",
    "drawable-nodpi/ic_rambler_bangla_fg.png",
    "drawable-nodpi/ic_rambler_bangla_mono.png",
    "mipmap-anydpi-v26/ic_rambler_bangla_launcher.xml",
    "mipmap-mdpi/ic_rambler_bangla_launcher.png",
    "mipmap-hdpi/ic_rambler_bangla_launcher.png",
    "mipmap-xhdpi/ic_rambler_bangla_launcher.png",
    "mipmap-xxhdpi/ic_rambler_bangla_launcher.png",
    "mipmap-xxxhdpi/ic_rambler_bangla_launcher.png",
)

private const val RAMBLER_BANGLA_ICON_RESOURCE_ROOT = "rambler-bangla/icon"
internal const val RAMBLER_BANGLA_LAUNCHER_ICON_REF = "@mipmap/ic_rambler_bangla_launcher"

context(context: ResourcePatchContext)
private fun copyRamblerBanglaLauncherIconAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    for (relPath in RAMBLER_BANGLA_ICON_ASSET_PATHS) {
        val resourcePath = "$RAMBLER_BANGLA_ICON_RESOURCE_ROOT/$relPath"
        val bytes = loader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: throw PatchException("Missing Rambler Bangla launcher icon resource: $resourcePath")
        val targetFile = this["res/$relPath", false]
        targetFile.parentFile?.mkdirs()
        targetFile.outputStream().use { it.write(bytes) }
    }
}

internal fun applyRamblerBanglaLauncherIconManifest(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: throw PatchException("AndroidManifest.xml is missing <application>")
    application.setAndroidAttr("icon", RAMBLER_BANGLA_LAUNCHER_ICON_REF)
    application.setAndroidAttr("roundIcon", RAMBLER_BANGLA_LAUNCHER_ICON_REF)
}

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

internal fun shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml: Boolean): Boolean =
    !hasJetsonVoiceXml

internal fun injectSettingsEntryPreference(screenDoc: Document) {
    val root = screenDoc.documentElement
    val allNodes = screenDoc.getElementsByTagName("*")
    for (i in 0 until allNodes.length) {
        val el = allNodes.item(i) as? Element ?: continue
        if (el.androidAttr("key") == "rambler_enhancements_entry") {
            return
        }
    }

    val categoryTag = root.childElements()
        .firstOrNull { it.tagName.endsWith("PreferenceCategory") }
        ?.tagName
        ?: "PreferenceCategory"

    val category = screenDoc.createElement(categoryTag)
    val pref = screenDoc.createElement("Preference").apply {
        setAndroidAttr("key", "rambler_enhancements_entry")
        setAndroidAttr("persistent", "false")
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
