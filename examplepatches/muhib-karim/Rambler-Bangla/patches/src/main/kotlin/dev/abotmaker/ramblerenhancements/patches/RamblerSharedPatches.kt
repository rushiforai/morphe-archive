package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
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
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.abotmaker.ramblerenhancements.patches.RamblerFeature.*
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
        AppTarget(VERIFIED_GBOARD_VERSION, isExperimental = false, description = "Verified target (works alongside Gboard Patches / GboardWu)."),
        AppTarget(EXPERIMENTAL_GBOARD_VERSION, isExperimental = true, description = "Experimental standalone target (without Gboard Patches)."),
    ),
)
internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val OPEN_SETTINGS_ACTION = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"
internal const val SETTINGS_ACTIVITY_CLASS = "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
internal const val DYNAMIC_CONFIG_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerDynamicConfig;"
internal const val FLAG_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;"
internal const val CONTACTS_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerContactsRuntime;"
internal const val WAVEFORM_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;"
internal const val LEGACY_WAVEFORM_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerLegacyWaveformRuntime;"
internal const val PREF_LAUNCHER_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerPreferenceLauncher;"
internal const val CUSTOM_INSTR_RULES_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerCustomInstructionRules;"
internal const val TEXT_PIPELINE_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerTextPipeline;"
internal const val DICTATION_STATS_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerDictationStats;"
internal const val DICTATION_SOUNDS_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerDictationSounds;"
internal const val TOOLBAR_ACCESS_POINT_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerToolbarAccessPoint;"
internal const val SPACEBAR_TRIGGER_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerSpacebarTrigger;"
internal const val AT_MENTION_STRIP_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerAtMentionStripRuntime;"
internal const val VOICE_ORB_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerVoiceOrbRuntime;"
internal const val VOICE_TOOLBAR_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerVoiceToolbarRuntime;"
internal const val ROW_SWIPE_UNDO_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerRowSwipeRuntime;"
internal const val BLUETOOTH_AUDIO_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerBluetoothAudioRuntime;"
internal const val PER_APP_AUTOCORRECT_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerPerAppAutocorrectRuntime;"
internal const val OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerOfflineVoiceSelectorRuntime;"
internal const val VOICE_TRANSLATE_RUNTIME_TYPE = "Ldev/abotmaker/ramblerenhancements/RamblerVoiceTranslateRuntime;"

internal enum class RamblerFeature {
    WAVEFORM, CUSTOM_INSTRUCTIONS, PERSONAL_DICTIONARY, CONTACT_NAMES, CURSOR_EDITING,
    APP_CONTEXT, PRODUCTIVITY_TOOLS, BANGLA_LITE_SCRIPT, BANGLA_PHONETIC, RAMBLER_EXTRAS,
    HIDDEN_FLAGS, AT_MENTION_SUGGESTIONS, AMOLED_DARK_KEYBOARD, CLIPBOARD_REORDER, VOICE_ORB,
    ROW_SWIPE_UNDO, UNLIMITED_UNDO, UNLIMITED_TRANSLATE, SPELL_CHECKER_CHIPS, ACCESSIBILITY_MENU_FIX,
    BANGLA_AKKHOR_LAYOUT,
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
    var offlineVoiceTargets: OfflineVoiceTargets? = null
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
    val builderCopyMethod: String,
    val wrapperKeyboardField: String,
    val keyboardGetStatesMethod: String,
    val keyboardHasStateMethod: String,
    val keyboardChangeStateMethod: String,
)

internal object RamblerPatchStateStore {
    private val byContext = WeakHashMap<BytecodePatchContext, RamblerPatchRunState>()

    @Synchronized
    fun state(context: BytecodePatchContext): RamblerPatchRunState = byContext.getOrPut(context) { RamblerPatchRunState() }

    @Synchronized
    fun take(context: BytecodePatchContext): RamblerPatchRunState? = byContext.remove(context)
}

private val FLAG_HOOK_FEATURES = setOf(
    CUSTOM_INSTRUCTIONS, PERSONAL_DICTIONARY, CONTACT_NAMES, CURSOR_EDITING, APP_CONTEXT,
    PRODUCTIVITY_TOOLS, BANGLA_LITE_SCRIPT, BANGLA_PHONETIC, RAMBLER_EXTRAS, HIDDEN_FLAGS,
    AT_MENTION_SUGGESTIONS, VOICE_ORB, ROW_SWIPE_UNDO, UNLIMITED_UNDO, UNLIMITED_TRANSLATE, SPELL_CHECKER_CHIPS,
)
private val HIDDEN_FLAG_OVERRIDE_FEATURES = setOf(HIDDEN_FLAGS, RAMBLER_EXTRAS, VOICE_ORB, PRODUCTIVITY_TOOLS, PERSONAL_DICTIONARY, CONTACT_NAMES)
private val AGENTIC_CTOR_FEATURES = setOf(PERSONAL_DICTIONARY, CONTACT_NAMES, CURSOR_EDITING, APP_CONTEXT, PRODUCTIVITY_TOOLS, VOICE_ORB)
private val PREFS_FEATURES = setOf(CUSTOM_INSTRUCTIONS, PERSONAL_DICTIONARY, CURSOR_EDITING, APP_CONTEXT, PRODUCTIVITY_TOOLS, VOICE_ORB)
private val ACTIVATE_HOOK_FEATURES = setOf(CUSTOM_INSTRUCTIONS, PRODUCTIVITY_TOOLS, BANGLA_PHONETIC, BANGLA_LITE_SCRIPT)
private val INPUT_VIEW_LIFECYCLE_FEATURES = setOf(AT_MENTION_SUGGESTIONS, VOICE_ORB, ROW_SWIPE_UNDO)
private val ROW_SWIPE_TOUCH_FEATURES = setOf(ROW_SWIPE_UNDO, VOICE_ORB, PRODUCTIVITY_TOOLS)
private val BLUETOOTH_AUDIO_FEATURES = setOf(VOICE_ORB, PRODUCTIVITY_TOOLS, BANGLA_PHONETIC, CUSTOM_INSTRUCTIONS, BANGLA_LITE_SCRIPT, RAMBLER_EXTRAS)
private val PER_APP_AUTOCORRECT_FEATURES = setOf(PRODUCTIVITY_TOOLS, BANGLA_PHONETIC, ROW_SWIPE_UNDO, RAMBLER_EXTRAS)

internal val ramblerSharedExtensionPatch = bytecodePatch(
    description = "Attach Rambler Enhancements runtime extension and wire dynamically fingerprinted bindings.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    extendWith("extensions/rambler-enhancements.rve")

    execute { }

    finalize {
        val state = RamblerPatchStateStore.take(this) ?: return@finalize
        val selected = state.selectedFeatures
        if (selected.isEmpty()) return@finalize

        fun ensureAgentic() = state.agenticTargets
            ?: RamblerDynamicResolver.resolveAgenticExtension(this).also { state.agenticTargets = it }

        if (needsFlagHook(selected)) {
            val flags = state.flagTargets ?: RamblerDynamicResolver.resolveFlagTargets(this).also { state.flagTargets = it }
            installConflictFreeFlagHook(flags)
            (state.nativeVoiceToolbarRamblerFixTargets
                ?: RamblerDynamicResolver.resolveNativeVoiceToolbarRamblerFixTargets(this)
                    ?.also { state.nativeVoiceToolbarRamblerFixTargets = it })
                ?.let(::installNativeVoiceToolbarRamblerFixHook)
            (state.voiceToolbarParityTargets
                ?: RamblerDynamicResolver.resolveVoiceToolbarParityTargets(this)
                    ?.also { state.voiceToolbarParityTargets = it })
                ?.let {
                    installVoiceToolbarLaunchParityHook(it)
                    installWidgetRamblerIdleRestoreHook(it)
                }
        }

        if (needsHiddenFlagOverrideTargets(selected)) {
            state.hiddenFlagOverrideResolutionAttempted = true
            if (state.hiddenFlagOverrideTargets == null) {
                state.hiddenFlagOverrideTargets = RamblerDynamicResolver.resolveHiddenFlagOverrideTargets(this, state.flagTargets)
            }
        }

        if (selected.any { it in AGENTIC_CTOR_FEATURES } && !state.agenticCtorHooked) {
            installAgenticCtorStartupHook(ensureAgentic())
            state.agenticCtorHooked = true
        }
        if (PERSONAL_DICTIONARY in selected && state.museStatsTargets == null) {
            state.museStatsTargets = RamblerDynamicResolver.resolveMuseStatsTargets(this, ensureAgentic().contextConstructor)
        }
        if (selected.any { it in PREFS_FEATURES } && state.prefsTargets == null) {
            state.prefsTargets = RamblerDynamicResolver.resolvePrefsTargets(this, ensureAgentic().extensionClass)
        }
        if (needsWaveformAudioFeedHooks(selected)) {
            installWaveformAudioFeedHooks(
                state.waveformTargets ?: RamblerDynamicResolver.resolveWaveformTargets(this).also { state.waveformTargets = it },
            )
        }
        if (needsSessionBundleHook(selected)) {
            installPerAppCustomInstructionHook(
                RamblerDynamicResolver.resolveSessionBundleTargets(ensureAgentic().extensionClass).also { state.sessionBundleTargets = it },
            )
        }
        if (needsActivateHook(selected)) {
            installExtensionActivateHook(
                RamblerDynamicResolver.resolveActivateHookTargets(ensureAgentic().extensionClass).also { state.activateHookTargets = it },
            )
        }
        if (PRODUCTIVITY_TOOLS in selected || BANGLA_PHONETIC in selected) {
            val spacing = state.appendSpacingTargets
                ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, ensureAgentic().extensionClass)
                    .also { state.appendSpacingTargets = it }
            installCommitPipelineHook(
                RamblerDynamicResolver.resolveCommitPipelineTargets(this, spacing).also { state.commitPipelineTargets = it },
            )
        }
        if (PRODUCTIVITY_TOOLS in selected || needsVoiceStartKeyboardSyncHook(selected)) {
            val lifecycle = RamblerDynamicResolver.resolveVoiceLifecycleTargets(this, ensureAgentic().extensionClass)
                .also { state.voiceLifecycleTargets = it }
            if (PRODUCTIVITY_TOOLS in selected) installVoiceLifecycleStatsHooks(lifecycle)
            else installVoiceStartKeyboardSyncHook(lifecycle)
        }

        installExplicitPreferenceLaunchHook(
            RamblerDynamicResolver.resolvePreferenceLaunchTargets(this).also { state.prefLaunchTargets = it },
        )

        if (needsAccessPointHooks(selected)) {
            RamblerDynamicResolver.resolveAccessPointTargets(this)?.let {
                state.accessPointTargets = it
                installToolbarAccessPointHooks(it)
            }
            val agenticForTrigger = state.agenticTargets
                ?: runCatching { RamblerDynamicResolver.resolveAgenticExtension(this) }.getOrNull()?.also { state.agenticTargets = it }
            if (agenticForTrigger != null) {
                val spacebar = state.spacebarTriggerTargets
                    ?: RamblerDynamicResolver.resolveSpacebarTriggerTargets(this, agenticForTrigger.extensionClass)
                        ?.also { state.spacebarTriggerTargets = it }
                installAgenticExtensionCaptureHook(agenticForTrigger)
                if (needsProductivityAccessPointAndSpacebarHooks(selected) && spacebar != null) {
                    installSpacebarTriggerHooks(agenticForTrigger, spacebar)
                }
            }
        }

        if (VOICE_ORB in selected) {
            val voiceOrb = state.voiceOrbTargets ?: RamblerDynamicResolver.resolveVoiceOrbTargets(this).also { state.voiceOrbTargets = it }
            installVoiceOrbComputeInsetsHook(voiceOrb.computeInsetsMethod)
            voiceOrb.configurationChangedMethod?.let(::installVoiceOrbConfigurationChangedHook)
            voiceOrb.accessPointsPanelMeasureMethod?.let(::installAccessPointsPanelCompactHook)
            val uiModeSelect = voiceOrb.ramblerUiModeSelectMethod
            val vkAreaEnumType = voiceOrb.ramblerUiVkAreaEnumType
            val vkAreaEnumField = voiceOrb.ramblerUiVkAreaEnumField
            if (uiModeSelect != null && vkAreaEnumType != null && vkAreaEnumField != null) {
                installFloatingBottomBarSuppressionHook(uiModeSelect, vkAreaEnumType, vkAreaEnumField)
            }
        }

        if (AT_MENTION_SUGGESTIONS in selected) {
            state.nativeAtMentionTargets = installAtMentionLifecycleHooks(this)
        }

        if (selected.any { it in ROW_SWIPE_TOUCH_FEATURES }) {
            val softKeyboardDef = classDefByOrNull(TYPE_SOFT_KEYBOARD_VIEW)
            if (softKeyboardDef != null) {
                installRowSwipeTouchHook(mutableClassDefBy(softKeyboardDef.type))
                state.rowSwipeTouchHookInstalled = true
            } else if (ROW_SWIPE_UNDO in selected) {
                failPatch("FAIL-CLOSED: SoftKeyboardView not found; cannot install Row Swipe Undo & Redo touch hook.")
            }
            if (ROW_SWIPE_UNDO in selected) {
                (state.undoExtensionTargets
                    ?: RamblerDynamicResolver.resolveUndoExtensionTargets(this)?.also { state.undoExtensionTargets = it })
                    ?.let(::installRowSwipeUndoExtensionHook)
            }
        }

        if (selected.any { it in BLUETOOTH_AUDIO_FEATURES }) {
            val bt = state.bluetoothAudioTargets
                ?: RamblerDynamicResolver.resolveBluetoothAudioTargets(this).also { state.bluetoothAudioTargets = it }
            if (bt.hasAnyHook()) installBluetoothAudioHooks(bt)
        }

        if (selected.any { it in PER_APP_AUTOCORRECT_FEATURES }) {
            (state.perAppAutocorrectTargets
                ?: RamblerDynamicResolver.resolvePerAppAutocorrectTargets(this)?.also { state.perAppAutocorrectTargets = it })
                ?.let {
                    installPerAppAutocorrectHooks(it)
                    state.perAppAutocorrectHookInstalled = true
                }
        }

        installVoiceOrbInputViewLifecycleHooks(this, state.voiceOrbTargets)
        val offline = state.offlineVoiceTargets
            ?: RamblerDynamicResolver.resolveOfflineVoiceTargets(this).also { state.offlineVoiceTargets = it }
        installOfflineVoiceAndTranslateHooks(this, offline)

        rewriteDynamicConfigClinit(state)
    }
}

internal fun installAtMentionLifecycleHooks(context: BytecodePatchContext): NativeAtMentionTargets {
    var imeClassType: String? = null
    var inputViewFieldName: String? = null
    val classByType = hashMapOf<String, ClassDef>()
    var inputBundleClass: ClassDef? = null

    context.classDefForEach { cls ->
        classByType[cls.type] = cls
        val field = cls.instanceFields.firstOrNull { it.type == TYPE_INPUT_VIEW }
        if (field != null &&
            cls.methods.any { it.matchesSig("onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), "V") } &&
            cls.methods.any { it.matchesSig("onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), "V") } &&
            cls.methods.any { it.matchesSig("onWindowHidden", emptyList(), "V") }
        ) {
            if (imeClassType != null) failPatch("FAIL-CLOSED: Multiple InputMethodService classes own InputView field: $imeClassType and ${cls.type}")
            imeClassType = cls.type
            inputViewFieldName = field.name
        }
        if (cls.methods.any { it.containsString("InputBundle.activate") }) {
            if (inputBundleClass != null && inputBundleClass!!.type != cls.type) {
                failPatch("FAIL-CLOSED: Multiple InputBundle classes found: ${inputBundleClass!!.type} and ${cls.type}")
            }
            inputBundleClass = cls
        }
    }
    val resolvedClass = imeClassType ?: failPatch("FAIL-CLOSED: Could not find InputMethodService class with $TYPE_INPUT_VIEW field")
    val imeClass = context.mutableClassDefBy(resolvedClass)
    installAtMentionLifecycleHooksOnClass(imeClass, "$resolvedClass->${inputViewFieldName!!}:$TYPE_INPUT_VIEW")

    val bundleDef = inputBundleClass ?: failPatch("FAIL-CLOSED: Could not locate Gboard InputBundle class for native @mention strip")
    val bundleType = bundleDef.type

    val textCandidatesMethod = bundleDef.methods.singleOrNull { m ->
        m.matchesSig(params = listOf("Z"), returnType = "V") &&
            m.hasInstruction { it.isInvokeVirtual() && it.methodRefIf(params = emptyList(), returnType = "Z") != null }
    } ?: failPatch("FAIL-CLOSED: Could not find InputBundle.textCandidatesUpdated(Z)V on $bundleType")

    val tcInsns = textCandidatesMethod.insns
    val bundleWrapperFieldRef = tcInsns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IGET_OBJECT, bundleType) }
        ?: failPatch("FAIL-CLOSED: Could not resolve KeyboardWrapper field in $bundleType->${textCandidatesMethod.name}")
    val wrapperType = bundleWrapperFieldRef.type
    val wrapperControllerFieldRef = tcInsns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IGET_OBJECT, wrapperType) }
        ?: failPatch("FAIL-CLOSED: Could not resolve candidate controller field on $wrapperType")
    val wrapperActiveMethodRef = tcInsns.firstNotNullOfOrNull {
        if (it.isInvokeVirtual()) it.methodRefIf(wrapperType, params = emptyList(), returnType = "Z") else null
    }

    val controllerType = wrapperControllerFieldRef.type
    val controllerDef = classByType[controllerType] ?: failPatch("FAIL-CLOSED: Missing candidate controller class $controllerType")
    val appendMethod = controllerDef.methods.singleOrNull { m ->
        val p = m.paramTypeList
        m.returnType == "V" && p.size == 3 && p[0] == "Ljava/util/List;" && p[1].startsWith("L") && p[2] == "Z"
    } ?: failPatch("FAIL-CLOSED: Could not find appendTextCandidates(List, Candidate, Z)V on $controllerType")
    val candidateType = appendMethod.parameterTypes[1].toString()
    val candidateDef = classByType[candidateType] ?: failPatch("FAIL-CLOSED: Missing Candidate class $candidateType")
    val builderType = candidateDef.methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString().startsWith("L")
    }?.parameterTypes?.single()?.toString()
        ?: failPatch("FAIL-CLOSED: Could not find Candidate(Builder) constructor on $candidateType")

    val builderDef = classByType[builderType] ?: failPatch("FAIL-CLOSED: Missing Candidate.Builder class $builderType")
    val builderCopyMethod = builderDef.methods.singleOrNull {
        it.matchesSig(params = listOf(candidateType), returnType = "V")
    } ?: failPatch("FAIL-CLOSED: Could not find Builder.copyFrom($candidateType)V on $builderType")

    fun hasBundleField(cls: ClassDef): Boolean {
        var cur: ClassDef? = cls
        repeat(5) {
            val c = cur ?: return false
            if (c.instanceFields.any { it.type == bundleType }) return true
            cur = classByType[c.superclass]
        }
        return false
    }
    val delegateMatches = classByType.values.filter(::hasBundleField).flatMap { cls ->
        cls.methods.filter { m ->
            m.matchesSig(params = listOf("I", "Z"), returnType = "V") &&
                m.hasInstruction { it.isInvokeInterface() && it.methodRefIf(params = listOf("I", "Z"), returnType = "V") != null }
        }.map { cls to it }
    }
    val (delegateClassDef, requestCandidatesMethod) = delegateMatches.singleOrNull()
        ?: failPatch("FAIL-CLOSED: Expected 1 IKeyboardDelegate.requestCandidates(IZ)V referencing $bundleType, found ${delegateMatches.size}")

    val appendMatches = classByType.values.filter(::hasBundleField).flatMap { cls ->
        cls.methods.filter { m ->
            val p = m.paramTypeList
            m.returnType == "V" && p.size == 3 &&
                p[0] == "Ljava/util/List;" && p[1] == candidateType && p[2] == "Z" &&
                m.hasInstruction {
                    (it.isInvokeInterface() || it.isInvokeVirtual()) &&
                        it.methodRefIf(controllerType, appendMethod.name, p, "V") != null
                }
        }.map { cls to it }
    }
    val (appendDelegateClassDef, imeDelegateAppendMethod) = appendMatches.singleOrNull()
        ?: failPatch("FAIL-CLOSED: Expected 1 IImeDelegate.appendTextCandidates(List, $candidateType, Z)V referencing $bundleType, found ${appendMatches.size}")

    val changeStateMethod = appendDelegateClassDef.methods.singleOrNull {
        it.matchesSig(params = listOf("J", "Z"), returnType = "V")
    } ?: failPatch("FAIL-CLOSED: Could not find changeState(JZ)V on ${appendDelegateClassDef.type}")
    val gdInsns = changeStateMethod.insns
    val wrapperFieldCandidates = gdInsns.mapNotNull { it.fieldRefIf(Opcode.IGET_OBJECT, wrapperType) }
    val keyboardChangeStateRef = gdInsns.firstNotNullOfOrNull { insn ->
        if (insn.isInvokeInterface() || insn.isInvokeVirtual()) {
            insn.methodRefIf(params = listOf("J", "Z"), returnType = "V")
                ?.takeIf { ref -> wrapperFieldCandidates.any { it.type == ref.definingClass } }
        } else {
            null
        }
    } ?: failPatch("FAIL-CLOSED: Could not resolve Keyboard.changeState(JZ)V call in ${appendDelegateClassDef.type}->${changeStateMethod.name}")
    val wrapperKeyboardFieldRef = wrapperFieldCandidates.first { it.type == keyboardChangeStateRef.definingClass }
    val keyboardDef = classByType[wrapperKeyboardFieldRef.type]
        ?: failPatch("FAIL-CLOSED: Missing Keyboard class ${wrapperKeyboardFieldRef.type}")
    val keyboardGetStatesMethod = keyboardDef.methods.singleOrNull {
        it.matchesSig(params = emptyList(), returnType = "J")
    } ?: failPatch("FAIL-CLOSED: Could not resolve Keyboard.getStates()J on ${keyboardDef.type}")
    val keyboardHasStateRef = gdInsns.firstNotNullOfOrNull { insn ->
        if (insn.isInvokeInterface() || insn.isInvokeVirtual()) {
            insn.methodRefIf(wrapperKeyboardFieldRef.type, params = listOf("J"), returnType = "Z")
        } else {
            null
        }
    } ?: failPatch("FAIL-CLOSED: Could not resolve Keyboard.hasState(J)Z call in ${appendDelegateClassDef.type}->${changeStateMethod.name}")

    val activeBundleMethod = imeClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = bundleType) }
        ?: failPatch("FAIL-CLOSED: Could not find getActiveInputBundle()$bundleType on ${imeClass.type}")
    val handleEventMethod = imeClass.methods.singleOrNull { m ->
        m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString().startsWith("L") &&
            (m.implementation?.instructions?.size ?: 0) > 100 &&
            classByType[m.parameterTypes[0].toString()]?.instanceFields?.any { it.name == "b" && it.type.startsWith("[L") } == true
    } ?: failPatch("FAIL-CLOSED: Could not find handleEvent(Event)Z on ${imeClass.type}")

    installNativeTextCandidatesUpdatedHook(
        context.mutableClassDefBy(bundleType).methods.single { it.matchesSig(textCandidatesMethod.name, listOf("Z"), "V") },
    )
    installNativeRequestCandidatesHook(
        context.mutableClassDefBy(delegateClassDef.type).methods.single { it.matchesSig(requestCandidatesMethod.name, listOf("I", "Z"), "V") },
    )
    installNativeAppendCandidatesHook(
        context.mutableClassDefBy(appendDelegateClassDef.type).methods.single {
            val p = it.paramTypeList
            it.name == imeDelegateAppendMethod.name && it.returnType == "V" &&
                p.size == 3 && p[0] == "Ljava/util/List;" && p[1] == candidateType && p[2] == "Z"
        },
    )
    installNativeHandleEventHook(handleEventMethod)

    return NativeAtMentionTargets(
        activeBundleMethod.name, textCandidatesMethod.name, bundleWrapperFieldRef.name,
        wrapperControllerFieldRef.name, wrapperActiveMethodRef?.name ?: "p", appendMethod.name,
        descriptorToJavaName(candidateType), descriptorToJavaName(builderType),
        builderCopyMethod.name, wrapperKeyboardFieldRef.name,
        keyboardGetStatesMethod.name, keyboardHasStateRef.name, keyboardChangeStateRef.name,
    )
}

internal fun installNativeTextCandidatesUpdatedHook(method: MutableMethod) {
    method.requireImpl("textCandidatesUpdated")
    if (method.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onTextCandidatesUpdated")) return
    method.addInstructions(
        0,
        """
        invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onTextCandidatesUpdated(Ljava/lang/Object;Z)Z
        move-result p1
        """.trimIndent(),
    )
}

internal fun installNativeRequestCandidatesHook(method: MutableMethod) {
    val impl = method.requireImpl("requestCandidates")
    if (method.hasMethodRefContaining("RamblerAtMentionStripRuntime;->trySupplyNativeCandidatesFromDelegate")) return
    if (impl.registerCount !in 4..16) {
        failPatch("FAIL-CLOSED: requestCandidates register count out of range (need 4..16): ${impl.registerCount}")
    }
    method.prependGuardedHook(
        "requestCandidates", "rambler_stock_request_candidates",
        """
        invoke-static {p0, p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->trySupplyNativeCandidatesFromDelegate(Ljava/lang/Object;I)Z
        move-result v0
        if-eqz v0, :rambler_stock_request_candidates
        return-void
        """,
    )
}

internal fun installNativeAppendCandidatesHook(method: MutableMethod) {
    val impl = method.requireImpl("appendTextCandidates")
    if (method.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onNativeAppendTextCandidates")) return
    if (impl.registerCount !in 5..16) {
        failPatch("FAIL-CLOSED: appendTextCandidates register count out of range (need 5..16): ${impl.registerCount}")
    }
    method.prependGuardedHook(
        "appendTextCandidates", "rambler_stock_append_candidates",
        """
        invoke-static/range {p0 .. p3}, $AT_MENTION_STRIP_RUNTIME_TYPE->onNativeAppendTextCandidates(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;Z)Z
        move-result v0
        if-eqz v0, :rambler_stock_append_candidates
        return-void
        """,
    )
}

internal fun installNativeHandleEventHook(method: MutableMethod) {
    val impl = method.requireImpl("handleEvent")
    if (method.hasMethodRefContaining("RamblerAtMentionStripRuntime;->tryHandleNativeCandidateEvent")) return
    if (impl.registerCount < 3) {
        failPatch("FAIL-CLOSED: handleEvent register count too small (need >= 3 for local v0 + p0/p1): ${impl.registerCount}")
    }
    method.prependGuardedHook(
        "handleEvent", "rambler_stock_handle_event",
        """
        invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->tryHandleNativeCandidateEvent(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :rambler_stock_handle_event
        const/4 v0, 0x1
        return v0
        """,
    )
}

internal fun findLeadingInvokeInsertIndex(instructions: List<Instruction>, skipStatic: Boolean, skipDirect: Boolean): Int {
    var insertAt = 0
    while (insertAt < instructions.size) {
        val insn = instructions[insertAt]
        if (!((skipStatic && insn.isInvokeStatic()) || (skipDirect && insn.isInvokeDirect()))) break
        insertAt++
        if (insertAt < instructions.size &&
            instructions[insertAt].opcode in setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT)
        ) insertAt++
    }
    return insertAt
}

internal fun installVoiceOrbInputViewLifecycleHooks(context: BytecodePatchContext, voiceOrbTargets: VoiceOrbTargets? = null) =
    installVoiceOrbInputViewLifecycleHooks(
        forEachClass = { block -> context.classDefForEach { block(it) } },
        mutableClassDefBy = context::mutableClassDefBy,
        voiceOrbTargets = voiceOrbTargets,
    )

internal fun installVoiceOrbInputViewLifecycleHooks(
    forEachClass: ((ClassDef) -> Unit) -> Unit,
    mutableClassDefBy: (String) -> MutableClass,
    voiceOrbTargets: VoiceOrbTargets? = null,
) {
    fun Method.isOnStartInputView() = matchesSig("onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), "V")
    val resolvedClasses = linkedMapOf<String, MutableClass>()
    voiceOrbTargets?.computeInsetsMethod?.definingClass?.let { type ->
        mutableClassDefBy(type).takeIf { cls -> cls.methods.any(Method::isOnStartInputView) }
            ?.let { resolvedClasses[it.type] = it }
    }
    forEachClass { cls ->
        if (cls.instanceFields.any { it.type == TYPE_INPUT_VIEW } && cls.methods.any(Method::isOnStartInputView)) {
            resolvedClasses.putIfAbsent(cls.type, mutableClassDefBy(cls.type))
        }
    }
    if (resolvedClasses.isEmpty()) {
        failPatch("FAIL-CLOSED: Could not find InputMethodService class with onStartInputView")
    }
    for (imeClass in resolvedClasses.values) {
        installInputViewLifecycleHooksOnClass(imeClass)
    }
}

private fun MutableClass.installDirectImeHelperHook(
    targetMethod: MutableMethod,
    helperName: String,
    helperParamTypes: List<String>,
    helperRegisters: Int,
    invokeArgs: String,
    helperBody: String,
) {
    val insns = targetMethod.implementation?.instructions ?: return
    val helperRef = "$type->$helperName(${helperParamTypes.joinToString("")})V"
    addHelperMethodIfMissing(helperName, helperParamTypes, "V", AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, helperRegisters, helperBody)
    if (targetMethod.hasMethodDescriptor(helperRef)) return
    if ((targetMethod.implementation?.registerCount ?: 8) > 16) {
        failPatch("FAIL-CLOSED: Unexpected registerCount > 16 in $type->${targetMethod.name}")
    }
    targetMethod.addInstructions(findLeadingInvokeInsertIndex(insns, skipStatic = false, skipDirect = true), "invoke-direct $invokeArgs, $helperRef")
}

internal fun installInputViewLifecycleHooksOnClass(imeClass: MutableClass) {
    val onStart = imeClass.methods.single { it.matchesSig("onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), "V") }
    val startInsns = onStart.requireImpl("onStartInputView").instructions
    if (!onStart.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onInputViewStarted")) {
        onStart.addInstructions(
            findLeadingInvokeInsertIndex(startInsns, skipStatic = true, skipDirect = false),
            "invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewStarted(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V",
        )
    }
    imeClass.methods.firstOrNull { it.matchesSig("onWindowHidden", emptyList(), "V") }?.let { onHidden ->
        if (onHidden.implementation != null && !onHidden.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onInputWindowHidden")) {
            onHidden.addInstructions(0, "invoke-static {}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputWindowHidden()V")
        }
    }
    imeClass.methods.firstOrNull { it.matchesSig("onFinishInputView", listOf("Z"), "V") }?.let { onFinishView ->
        val finishInsns = onFinishView.implementation?.instructions ?: return@let
        if (!onFinishView.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onInputViewFinished")) {
            onFinishView.addInstructions(
                findLeadingInvokeInsertIndex(finishInsns, skipStatic = true, skipDirect = false),
                "invoke-static/range {p0 .. p0}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewFinished(Ljava/lang/Object;)V",
            )
        }
    }
    imeClass.methods.firstOrNull { it.matchesSig("onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), "V") }?.let {
        imeClass.installDirectImeHelperHook(
            it, "ramblerBanglaVoiceOrbSelection", listOf("I", "I"), 3, "{p0, p3, p4}",
            "invoke-static {p0, p1, p2}, $VOICE_ORB_RUNTIME_TYPE->onSelectionUpdated(Ljava/lang/Object;II)V\nreturn-void",
        )
    }
    imeClass.methods.firstOrNull { it.matchesSig("onViewClicked", listOf("Z"), "V") }?.let {
        imeClass.installDirectImeHelperHook(
            it, "ramblerBanglaVoiceOrbViewClicked", listOf("Z"), 2, "{p0, p1}",
            "invoke-static {p0, p1}, $VOICE_ORB_RUNTIME_TYPE->onEditorViewClicked(Ljava/lang/Object;Z)V\nreturn-void",
        )
    }
    imeClass.methods.firstOrNull { it.matchesSig("onShowInputRequested", listOf("I", "Z"), "Z") }?.let {
        imeClass.installDirectImeHelperHook(
            it, "ramblerBanglaVoiceOrbShowRequested", listOf("Z"), 2, "{p0, p2}",
            "invoke-static {p0, p1}, $VOICE_ORB_RUNTIME_TYPE->onShowInputRequested(Ljava/lang/Object;Z)V\nreturn-void",
        )
    }
}

internal fun installAtMentionLifecycleHooksOnClass(imeClass: MutableClass, inputViewFieldRef: String) {
    installInputViewLifecycleHooksOnClass(imeClass)
    val onUpdate = imeClass.methods.single { it.matchesSig("onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), "V") }
    onUpdate.requireImpl("onUpdateSelection")
    imeClass.installDirectImeHelperHook(
        onUpdate, "ramblerBanglaAtMentionSelection", listOf("I", "I"), 4, "{p0, p3, p4}",
        """
        iget-object v0, p0, $inputViewFieldRef
        invoke-static {p0, v0, p1, p2}, $AT_MENTION_STRIP_RUNTIME_TYPE->onSelectionUpdated(Ljava/lang/Object;Landroid/view/View;II)V
        return-void
        """,
    )
}

internal fun installExtensionActivateHook(targets: ActivateHookTargets) {
    targets.activateMethod.addInstructions(
        0, "invoke-static/range {p0 .. p1}, $TEXT_PIPELINE_TYPE->onExtensionActivate(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V",
    )
}

internal fun installCommitPipelineHook(targets: CommitPipelineTargets) {
    targets.targetMethod.addInstructions(
        targets.insertIndex,
        """
        invoke-static {v${targets.pcnRegister}, v${targets.textRegister}}, $TEXT_PIPELINE_TYPE->processCommitText(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
        move-result-object v${targets.textRegister}
        """.trimIndent(),
    )
}

internal fun needsFlagHook(selected: Set<RamblerFeature>): Boolean = selected.any { it in FLAG_HOOK_FEATURES }
internal fun needsHiddenFlagOverrideTargets(selected: Set<RamblerFeature>): Boolean = selected.any { it in HIDDEN_FLAG_OVERRIDE_FEATURES }
internal fun needsSessionBundleHook(selected: Set<RamblerFeature>): Boolean = CUSTOM_INSTRUCTIONS in selected || BANGLA_PHONETIC in selected
internal fun needsActivateHook(selected: Set<RamblerFeature>): Boolean = selected.any { it in ACTIVATE_HOOK_FEATURES }
internal fun needsVoiceStartKeyboardSyncHook(selected: Set<RamblerFeature>): Boolean = BANGLA_PHONETIC in selected || BANGLA_LITE_SCRIPT in selected
internal fun needsAccessPointHooks(selected: Set<RamblerFeature>): Boolean = PRODUCTIVITY_TOOLS in selected || VOICE_ORB in selected
internal fun needsProductivityAccessPointAndSpacebarHooks(selected: Set<RamblerFeature>): Boolean = PRODUCTIVITY_TOOLS in selected
internal fun needsInputViewLifecycleHooks(selected: Set<RamblerFeature>): Boolean = selected.any { it in INPUT_VIEW_LIFECYCLE_FEATURES }
internal fun needsWaveformAudioFeedHooks(selected: Set<RamblerFeature>): Boolean = WAVEFORM in selected || VOICE_ORB in selected

private fun MutableMethod.addEntryHookIfMissing(owner: String, methodName: String, smali: String) {
    requireImpl("$definingClass->$name")
    if (!hasMethodCall(owner, methodName)) addInstructions(0, smali)
}

internal fun installWaveformAudioFeedHooks(targets: WaveformTargets) {
    val speechImpl = targets.speechLevelMethod.requireImpl("Rambler speech-level method")
    if (speechImpl.registerCount < 3) failPatch("Rambler speech-level register count too small: ${speechImpl.registerCount}")
    val speechInvoke = if (speechImpl.registerCount <= 16) {
        "invoke-static {p0, p1, p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V"
    } else {
        "invoke-static/range {p0 .. p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V"
    }
    targets.speechLevelMethod.addEntryHookIfMissing(WAVEFORM_RUNTIME_TYPE, "onSpeechLevel", speechInvoke)
    targets.legacyStartMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onSessionStart", "invoke-static {}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onSessionStart()V")
    targets.legacyLevelMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onListeningLevel", "invoke-static/range {p0 .. p1}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onListeningLevel(Ljava/lang/Object;I)V")
    targets.legacyProcessingMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onProcessing", "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onProcessing(Ljava/lang/Object;)V")
    targets.legacyDoneMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop", "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V")
    installLegacyWaveformCloseHook(targets)
}

internal fun installVoiceOrbComputeInsetsHook(computeInsetsMethod: MutableMethod) {
    val impl = computeInsetsMethod.requireImpl("onComputeInsets")
    if (impl.registerCount < 2) failPatch("onComputeInsets register count too small (need >= 2 for p0..p1): ${impl.registerCount}")
    if (computeInsetsMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "adjustComputeInsets")) return
    computeInsetsMethod.replaceReturnVoidsWithHook(
        "invoke-static/range {p0 .. p1}, $VOICE_ORB_RUNTIME_TYPE->adjustComputeInsets(Ljava/lang/Object;Landroid/inputmethodservice/InputMethodService\$Insets;)V",
        "onComputeInsets (${computeInsetsMethod.definingClass}->${computeInsetsMethod.name}) has no return-void",
    )
}

internal fun installVoiceOrbConfigurationChangedHook(configChangedMethod: MutableMethod) {
    val impl = configChangedMethod.requireImpl("onConfigurationChanged")
    if (impl.registerCount < 2) failPatch("onConfigurationChanged register count too small (need >= 2 for p0..p1): ${impl.registerCount}")
    configChangedMethod.addEntryHookIfMissing(
        VOICE_ORB_RUNTIME_TYPE, "onConfigurationChanged",
        "invoke-static/range {p0 .. p1}, $VOICE_ORB_RUNTIME_TYPE->onConfigurationChanged(Ljava/lang/Object;Landroid/content/res/Configuration;)V",
    )
}

internal fun installFloatingBottomBarSuppressionHook(modeSelectMethod: MutableMethod, vkAreaEnumType: String, vkAreaEnumField: String) {
    val impl = modeSelectMethod.requireImpl("DefaultRamblerUiManager mode selector")
    if (impl.registerCount < 1) failPatch("DefaultRamblerUiManager mode selector register count too small (need >= 1 for v0): ${impl.registerCount}")
    if (!modeSelectMethod.isStatic || modeSelectMethod.parameterTypes.isNotEmpty()) {
        failPatch("DefaultRamblerUiManager mode selector must be static 0-arg for safe v0 scratch usage: ${modeSelectMethod.definingClass}->${modeSelectMethod.name}")
    }
    if (modeSelectMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "isFloatingModeActive")) return
    modeSelectMethod.prependGuardedHook(
        "DefaultRamblerUiManager mode selector", "rambler_stock_ui_area",
        """
        invoke-static {}, $VOICE_ORB_RUNTIME_TYPE->isFloatingModeActive()Z
        move-result v0
        if-eqz v0, :rambler_stock_ui_area
        sget-object v0, $vkAreaEnumType->$vkAreaEnumField:$vkAreaEnumType
        return-object v0
        """,
    )
}

internal fun installAccessPointsPanelCompactHook(onMeasureMethod: MutableMethod) {
    val impl = onMeasureMethod.requireImpl("AccessPointsPanel.onMeasure")
    if (impl.registerCount < 3) failPatch("AccessPointsPanel.onMeasure register count too small (need >= 3 for p0..p2): ${impl.registerCount}")
    onMeasureMethod.addEntryHookIfMissing(
        VOICE_ORB_RUNTIME_TYPE, "compactLegacyAccessPointsPanel",
        "invoke-static/range {p0 .. p0}, $VOICE_ORB_RUNTIME_TYPE->compactLegacyAccessPointsPanel(Landroid/view/ViewGroup;)V",
    )
}

internal fun installNativeVoiceToolbarRamblerFixHook(targets: NativeVoiceToolbarRamblerFixTargets) {
    val method = targets.listenerMethod
    val insns = method.requireImpl("VoiceKeyboardFacilitator listener method").instructions
    if (targets.insertIndex < 0 || targets.insertIndex >= targets.skipTargetIndex || targets.skipTargetIndex >= insns.size) {
        failPatch("Invalid Native Voice Toolbar Rambler fix indices: insert=${targets.insertIndex}, skip=${targets.skipTargetIndex}, size=${insns.size}")
    }
    val startedReg = targets.startedRegister
    val curReg = targets.currentModeRegister
    val facReg = targets.facilitatorRegister
    val voiceReg = targets.voiceEnumRegister
    if (listOf(startedReg, curReg, facReg, voiceReg).any { it !in 0..15 }) {
        failPatch("Native Voice Toolbar Rambler fix registers must be 4-bit (<16): started=v$startedReg, cur=v$curReg, fac=v$facReg, voice=v$voiceReg")
    }
    if (startedReg == curReg || startedReg == facReg || startedReg == voiceReg) {
        failPatch("Native Voice Toolbar Rambler fix scratch register v$startedReg collides with live registers (cur=v$curReg, fac=v$facReg, voice=v$voiceReg)")
    }
    if (insns.take(targets.skipTargetIndex).any {
            it.fieldRefIf(Opcode.SGET_OBJECT, targets.modeEnumType, targets.modeEnumType, targets.ramblerEnumField) != null
        }
    ) return
    method.addInstructionsWithLabels(
        targets.insertIndex,
        """
        sget-object v$startedReg, ${targets.modeEnumType}->${targets.ramblerEnumField}:${targets.modeEnumType}
        if-ne v$curReg, v$startedReg, :not_rambler_transition
        iput-object v$curReg, v$facReg, ${targets.facilitatorType}->${targets.facilitatorModeField}:${targets.modeEnumType}
        goto/16 :rambler_continue
        """.trimIndent(),
        ExternalLabel("not_rambler_transition", method.getInstruction(targets.insertIndex)),
        ExternalLabel("rambler_continue", method.getInstruction(targets.skipTargetIndex)),
    )
}

internal fun installVoiceToolbarLaunchParityHook(targets: VoiceToolbarParityTargets) {
    val method = targets.launchVoiceMethod
    val insns = method.requireImpl("VoiceImeUtils launch method").instructions
    if (targets.launchConstIndex < 0 || targets.launchEventMoveResultIndex <= targets.launchConstIndex || targets.launchEventMoveResultIndex >= insns.size) {
        failPatch("Invalid Voice Toolbar launch parity indices: const=${targets.launchConstIndex}, eventMove=${targets.launchEventMoveResultIndex}, size=${insns.size}")
    }
    val keyReg = targets.launchKeyCodeRegister
    val eventReg = targets.launchEventRegister
    if (keyReg !in 0..255 || eventReg !in 0..65535) {
        failPatch("Voice Toolbar launch parity registers out of range: keyReg=v$keyReg, eventReg=v$eventReg")
    }
    if (method.hasMethodCall(VOICE_TOOLBAR_RUNTIME_TYPE, "resolveLaunchVoiceKeyCode")) return
    method.addInstructions(
        targets.launchEventMoveResultIndex + 1,
        invokeStaticSingle("v$eventReg", eventReg, "$VOICE_TOOLBAR_RUNTIME_TYPE->prepareLaunchEventForRamblerIfNeeded(Ljava/lang/Object;)V"),
    )
    val resolveInvoke = invokeStaticSingle("v$keyReg", keyReg, "$VOICE_TOOLBAR_RUNTIME_TYPE->resolveLaunchVoiceKeyCode(I)I")
    method.addInstructions(targets.launchConstIndex + 1, "$resolveInvoke\nmove-result v$keyReg")
}

internal fun installWidgetRamblerIdleRestoreHook(targets: VoiceToolbarParityTargets) {
    val method = targets.widgetRamblerIdleMethod ?: return
    val baseType = targets.widgetBaseControllerType ?: failPatch("Missing widgetBaseControllerType for widget Rambler idle hook")
    val stateField = targets.widgetBaseStateField ?: failPatch("Missing widgetBaseStateField for widget Rambler idle hook")
    val stateType = targets.widgetBaseStateType ?: failPatch("Missing widgetBaseStateType for widget Rambler idle hook")
    val impl = method.requireImpl("Widget Rambler idle method")
    if (method.hasMethodCall(VOICE_TOOLBAR_RUNTIME_TYPE, "capturePreIdleWidgetState")) return
    val thisReg = impl.registerCount - 1
    if (thisReg !in 1..15) failPatch("Widget Rambler idle method register layout unsupported (registerCount=${impl.registerCount}, thisReg=v$thisReg)")
    method.replaceReturnVoidsWithHook(
        "invoke-static {}, $VOICE_TOOLBAR_RUNTIME_TYPE->restoreVoiceToolbarAfterRamblerIdle()V",
        "Widget Rambler idle method has no return-void instruction",
    )
    method.addInstructions(
        0,
        """
        iget-object v0, v$thisReg, $baseType->$stateField:$stateType
        invoke-static {v0}, $VOICE_TOOLBAR_RUNTIME_TYPE->capturePreIdleWidgetState(Ljava/lang/Object;)V
        """.trimIndent(),
    )
}

internal fun installLegacyWaveformCloseHook(targets: WaveformTargets) = installLegacyWaveformCloseHook(targets.legacyCloseMethod)

internal fun installLegacyWaveformCloseHook(closeMethod: MutableMethod) {
    closeMethod.addEntryHookIfMissing(
        LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop",
        "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V",
    )
}

internal fun installVoiceLifecycleStatsHooks(targets: VoiceLifecycleTargets) {
    targets.onVoiceStartMethod.addInstructions(
        0,
        """
        invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStart()V
        invoke-static/range {p0 .. p0}, $TEXT_PIPELINE_TYPE->onVoiceStart(Ljava/lang/Object;)V
        """.trimIndent(),
    )
    targets.onListeningStopMethod.addInstructions(0, "invoke-static {}, $DICTATION_STATS_TYPE->onListeningStop()V")

    targets.onVoiceStopMethod?.let { onVoiceStop ->
        val size = onVoiceStop.implementation?.instructions?.size ?: return@let
        listOfNotNull(
            targets.onVoiceStopActiveStringIndex?.takeIf { it + 1 <= size }
                ?.let { (it + 1) to "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStop()V" },
            targets.onVoiceStopAutoRetryStringIndex?.takeIf { it + 1 <= size }
                ?.let { (it + 1) to "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorPendingRetry()V" },
        ).sortedByDescending { it.first }.forEach { (idx, smali) -> onVoiceStop.addInstructions(idx, smali) }
    }

    targets.onVoiceErrorMethod?.let { onVoiceError ->
        val size = onVoiceError.implementation?.instructions?.size ?: return@let
        val returnIndices = onVoiceError.returnVoidIndices()
        if (returnIndices.isEmpty()) return@let
        data class ErrorEdit(val index: Int, val replaceReturn: Boolean, val smali: String)
        val edits = buildList {
            add(ErrorEdit(0, false, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorBegin()V"))
            targets.onVoiceErrorInactiveStringIndex?.takeIf { it + 1 <= size }?.let {
                add(ErrorEdit(it + 1, false, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorInactive()V"))
            }
            targets.onVoiceErrorPendingRetryStringIndex?.takeIf { it + 1 <= size }?.let {
                add(ErrorEdit(it + 1, false, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorPendingRetry()V"))
            }
            returnIndices.forEach { add(ErrorEdit(it, true, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorFinished()V")) }
        }
        for (edit in edits.sortedWith(compareByDescending<ErrorEdit> { it.index }.thenByDescending { it.replaceReturn })) {
            if (edit.replaceReturn) {
                onVoiceError.replaceInstruction(edit.index, edit.smali)
                onVoiceError.addInstructions(edit.index + 1, "return-void")
            } else {
                onVoiceError.addInstructions(edit.index, edit.smali)
            }
        }
    }

    targets.abortVoiceSessionMethod?.let { abortMethod ->
        val abortIdx = targets.abortVoiceSessionActiveStringIndex ?: return@let
        val size = abortMethod.implementation?.instructions?.size ?: return@let
        if (abortIdx + 1 <= size) abortMethod.addInstructions(abortIdx + 1, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceAbort()V")
    }

    targets.voiceSoundManagerPlayMethod?.takeIf { (it.implementation?.registerCount ?: 0) >= 3 }?.addInstructions(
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

internal fun installVoiceStartKeyboardSyncHook(targets: VoiceLifecycleTargets) {
    targets.onVoiceStartMethod.addInstructions(0, "invoke-static/range {p0 .. p0}, $TEXT_PIPELINE_TYPE->onVoiceStart(Ljava/lang/Object;)V")
}

internal fun installToolbarAccessPointHooks(targets: AccessPointTargets) {
    val orderMethod = targets.orderFactoryMethod
    val orderImpl = orderMethod.requireImpl("AccessPoint order factory")
    if (!orderMethod.hasMethodRefContaining("RamblerToolbarAccessPoint;->includeOrderCatalog")) {
        val localRegs = orderImpl.registerCount - 5
        check(localRegs >= 2) { "AccessPoint order factory needs >= 2 local registers, found $localRegs" }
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
    if (owner.methods.any { it.name == "<init>" && it.parameterTypes.lastOrNull()?.toString() == TOOLBAR_ACCESS_POINT_TYPE }) return
    val origImpl = ctor.requireImpl("AccessPoint controller constructor")
    check(ctor.returnVoidIndices().isNotEmpty()) { "AccessPoint controller constructor has no return-void" }
    val origParams = ctor.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }
    val origParamTypes = origParams.map { it.type }
    check(origParamTypes.size == 2 && origParamTypes[0] == TYPE_CONTEXT) {
        "Unexpected AccessPoint controller constructor signature: $origParamTypes"
    }
    val p2IsWide = origParamTypes[1] == "J" || origParamTypes[1] == "D"
    val delegateCtor = ImmutableMethod(
        owner.type, "<init>", origParams + ImmutableMethodParameter(TOOLBAR_ACCESS_POINT_TYPE, emptySet(), null), "V",
        AccessFlags.PRIVATE.value or AccessFlags.CONSTRUCTOR.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(origImpl.registerCount + 1, origImpl.instructions, origImpl.tryBlocks, origImpl.debugItems),
    ).toMutable()
    val delegateArgs = if (p2IsWide) "{p0, p1, p2, p3, v0}" else "{p0, p1, p2, v0}"
    val wrapperCtor = ImmutableMethod(
        owner.type, "<init>", origParams, "V", ctor.accessFlags, ctor.annotations, ctor.hiddenApiRestrictions,
        MutableMethodImplementation(if (p2IsWide) 5 else 4),
    ).toMutable()
    wrapperCtor.addInstructions(
        0,
        """
        const/4 v0, 0x0
        invoke-direct $delegateArgs, ${owner.type}-><init>(${origParamTypes.joinToString("")}$TOOLBAR_ACCESS_POINT_TYPE)V
        invoke-static/range {p0 .. p1}, $TOOLBAR_ACCESS_POINT_TYPE->afterControllerCreated(Ljava/lang/Object;Landroid/content/Context;)V
        return-void
        """.trimIndent(),
    )
    owner.methods.remove(ctor)
    owner.methods.add(delegateCtor)
    owner.methods.add(wrapperCtor)
}

internal fun installPerAppCustomInstructionHook(targets: SessionBundleTargets) {
    for ((retIndex, bundleReg) in targets.returnIndicesAndRegisters.asReversed()) {
        targets.bundleMethod.replaceInstruction(
            retIndex, "invoke-static {v$bundleReg}, $CUSTOM_INSTR_RULES_TYPE->applyPerAppCustomInstruction(Landroid/os/Bundle;)V",
        )
        targets.bundleMethod.addInstructions(retIndex + 1, "return-object v$bundleReg")
    }
    targets.bundleMethod.addInstructions(0, "invoke-static {p0}, $CUSTOM_INSTR_RULES_TYPE->captureSessionContext(Ljava/lang/Object;)V")
}

private fun installExplicitPreferenceLaunchHook(targets: PreferenceLaunchTargets) {
    val impl = targets.performClickMethod.requireImpl("Preference.performClick")
    if (impl.registerCount !in 2..16) failPatch("Preference.performClick register count out of range: ${impl.registerCount}")
    targets.performClickMethod.prependGuardedHook(
        "Preference.performClick", "rambler_stock_pref_click",
        """
        invoke-static {p0}, $PREF_LAUNCHER_TYPE->maybeLaunch(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :rambler_stock_pref_click
        return-void
        """,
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
    val impl = ctor.requireImpl("AgenticDictationExtension.<init>")
    val superInitIdx = impl.instructions.indexOfFirst {
        it.isInvokeDirect() && it.methodRefIf(targets.extensionClass.superclass, "<init>") != null
    }
    if (superInitIdx < 0) failPatch("AgenticDictationExtension.<init> is missing super.<init> call on ${targets.extensionClass.type}")
    val pIdx = targets.contextParamIndex
    val actualContextReg = impl.registerCount - 1 - ctor.paramWordCount + pIdx
    ctor.addInstructions(
        superInitIdx + 1,
        invokeStaticSingle("p$pIdx", maxOf(actualContextReg, pIdx), "$CONTACTS_RUNTIME_TYPE->onRamblerStart(Landroid/content/Context;)V"),
    )
}

internal fun installAgenticExtensionCaptureHook(agenticTargets: AgenticExtensionTargets) {
    val ctor = agenticTargets.contextConstructor
    val ctorImpl = ctor.requireImpl("AgenticDictationExtension.<init>")
    if (ctor.hasMethodCall(SPACEBAR_TRIGGER_TYPE, "onAgenticExtensionCreated")) return
    ctor.replaceReturnVoidsWithHook(
        invokeStaticSingle("p0", ctorImpl.registerCount - 1 - ctor.paramWordCount, "$SPACEBAR_TRIGGER_TYPE->onAgenticExtensionCreated(Ljava/lang/Object;)V"),
        "AgenticDictationExtension.<init> has no return-void",
    )
}

internal fun installSpacebarTriggerHooks(agenticTargets: AgenticExtensionTargets, targets: SpacebarTriggerTargets) {
    installAgenticExtensionCaptureHook(agenticTargets)

    val consumeMethod = targets.consumeEventMethod
    val consumeImpl = consumeMethod.requireImpl("LanguagePickerExtension.consumeEvent")
    if (!consumeMethod.hasMethodCall(SPACEBAR_TRIGGER_TYPE, "maybeHandleSpaceLongPress")) {
        val localRegs = consumeImpl.registerCount - 2
        check(localRegs >= 1) { "LanguagePickerExtension.consumeEvent needs >= 1 local register, found $localRegs" }
        val invokeConsume = if (consumeImpl.registerCount <= 16) {
            "invoke-static {p0, p1}, $SPACEBAR_TRIGGER_TYPE->maybeHandleSpaceLongPress(Ljava/lang/Object;Ljava/lang/Object;)Z"
        } else {
            "invoke-static/range {p0 .. p1}, $SPACEBAR_TRIGGER_TYPE->maybeHandleSpaceLongPress(Ljava/lang/Object;Ljava/lang/Object;)Z"
        }
        consumeMethod.prependGuardedHook(
            "LanguagePickerExtension.consumeEvent", "rambler_stock_lang_picker_event",
            """
            $invokeConsume
            move-result v0
            if-eqz v0, :rambler_stock_lang_picker_event
            const/4 v0, 0x1
            return v0
            """,
        )
    }

    val langPickerClass = targets.langPickerClass
    val stockMethod = targets.initialStateMethod
    stockMethod.requireImpl("LanguagePickerExtension.getInitialKeyboardState")
    val helperName = "morpheRamblerStockInitialState"
    langPickerClass.wrapMethodWithHelper(
        stockMethod, helperName, wrapperRegisters = 7, copyWrapperMetadata = false, withLabels = true,
        body = """
            invoke-direct {p0, p1, p2}, ${langPickerClass.type}->$helperName(${stockMethod.paramTypeList.joinToString("")})J
            move-result-wide v0
            invoke-static {p0}, $SPACEBAR_TRIGGER_TYPE->shouldClearNoImePickerState(Ljava/lang/Object;)Z
            move-result v2
            if-eqz v2, :rambler_keep_initial_state
            const-wide v2, -0x10000000001L
            and-long/2addr v0, v2
            :rambler_keep_initial_state
            return-wide v0
        """,
    )

    val skv = targets.softKeyboardViewClass
    val dispatchTouch = targets.softKeyboardDispatchTouchMethod
    val dispatchHelper = "morpheRamblerStockDispatchTouch"
    if (skv != null && dispatchTouch != null) {
        skv.wrapMethodWithHelper(
            dispatchTouch, dispatchHelper, wrapperRegisters = 3,
            body = """
                invoke-static {p1}, $SPACEBAR_TRIGGER_TYPE->onKeyboardTouchEvent(Landroid/view/MotionEvent;)V
                invoke-direct {p0, p1}, ${skv.type}->$dispatchHelper(Landroid/view/MotionEvent;)Z
                move-result v0
                return v0
            """,
        )
    }
}

internal fun installBluetoothAudioHooks(targets: BluetoothAudioTargets) {
    targets.micStreamCtor?.let { micCtor ->
        if (targets.micStreamStartRecordingIndex >= 0 && targets.micStreamAudioRecordRegister >= 0 &&
            !micCtor.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "configureAudioRecordBeforeStart")
        ) {
            val reg = targets.micStreamAudioRecordRegister
            micCtor.replaceInstruction(
                targets.micStreamStartRecordingIndex,
                "invoke-static/range {v$reg .. v$reg}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->configureAudioRecordBeforeStart(Landroid/media/AudioRecord;)V",
            )
            micCtor.addInstructions(targets.micStreamStartRecordingIndex + 1, "invoke-virtual/range {v$reg .. v$reg}, Landroid/media/AudioRecord;->startRecording()V")
        }
    }

    val utilsClass = targets.voiceInputUtilsClass
    val utilsMethod = targets.isBluetoothMicEnabledMethod
    val stockBtHelper = "morpheRamblerStockUseBtMic"
    if (utilsClass != null && utilsMethod != null) {
        utilsClass.wrapMethodWithHelper(
            utilsMethod, stockBtHelper, wrapperRegisters = 2,
            helperAccessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            body = """
                invoke-static {p0}, ${utilsClass.type}->$stockBtHelper(Landroid/content/Context;)Z
                move-result v0
                invoke-static {p0, v0}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->overrideUseBluetoothMic(Landroid/content/Context;Z)Z
                move-result v0
                return v0
            """,
        )
    }

    val focusClass = targets.audioFocusHandlerClass
    val reqMethod = targets.requestFocusMethod
    val stockReqHelper = "morpheRamblerStockRequestFocus"
    if (focusClass != null && reqMethod != null && reqMethod.implementation != null && focusClass.methods.none { it.name == stockReqHelper }) {
        if (targets.requestFocusTimeoutConstIndex >= 0 && targets.requestFocusTimeoutRegister >= 0 &&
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
        focusClass.wrapMethodWithHelper(
            reqMethod, stockReqHelper, wrapperRegisters = 3,
            body = """
                invoke-static {}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->onAudioFocusRequested()V
                invoke-direct {p0, p1}, ${focusClass.type}->$stockReqHelper(Ljava/lang/Runnable;)Z
                move-result v0
                return v0
            """,
        )
    }

    targets.releaseFocusMethod?.let { relMethod ->
        if (targets.releaseFocusClearCallIndex >= 0 && targets.releaseFocusAudioManagerRegister >= 0 &&
            !relMethod.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "handleClearCommunicationDevice")
        ) {
            val amReg = targets.releaseFocusAudioManagerRegister
            relMethod.replaceInstruction(
                targets.releaseFocusClearCallIndex,
                "invoke-static/range {v$amReg .. v$amReg}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->handleClearCommunicationDevice(Landroid/media/AudioManager;)V",
            )
        }
    }
}

internal fun installPerAppAutocorrectHooks(targets: PerAppAutocorrectTargets) {
    val latinImeClass = targets.latinImeClass
    val stockMethod = targets.shouldAutoCorrectMethod
    val stockHelper = "morpheRamblerStockShouldAutoCorrect"
    latinImeClass.wrapMethodWithHelper(
        stockMethod, stockHelper, wrapperRegisters = 4, withLabels = true,
        body = """
            invoke-static {p1}, $PER_APP_AUTOCORRECT_RUNTIME_TYPE->shouldDisableAutocorrect(Landroid/view/inputmethod/EditorInfo;)Z
            move-result v0
            if-eqz v0, :rambler_stock_ac
            const/4 v0, 0x0
            return v0
            :rambler_stock_ac
            invoke-direct {p0, p1, p2}, ${latinImeClass.type}->$stockHelper(${stockMethod.paramTypeList.joinToString("")})${stockMethod.returnType}
            move-result v0
            return v0
        """,
    )
}

private fun installVoiceEventInterceptHook(
    mutableClassDefBy: (String) -> MutableClass,
    evMethod: MutableMethod?,
    helper: String,
    stockLabel: String,
) {
    evMethod ?: return
    val owner = mutableClassDefBy(evMethod.definingClass)
    if (owner.methods.any { it.name == helper }) return
    val evType = evMethod.paramTypeList.single()
    owner.wrapMethodWithHelper(
        evMethod, helper, wrapperRegisters = 3, withLabels = true,
        body = """
            invoke-static {p1}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->maybeInterceptVoiceEvent(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :$stockLabel
            const/4 v0, 0x1
            return v0
            :$stockLabel
            invoke-direct {p0, p1}, ${owner.type}->$helper($evType)Z
            move-result v0
            return v0
        """,
    )
}

internal fun installOfflineVoiceAndTranslateHooks(context: BytecodePatchContext, targets: OfflineVoiceTargets) =
    installOfflineVoiceAndTranslateHooks(context::mutableClassDefBy, targets)

internal fun installOfflineVoiceAndTranslateHooks(
    mutableClassDefBy: (String) -> MutableClass,
    targets: OfflineVoiceTargets,
) {
    targets.voiceSettingsInitMethod?.let { initMethod ->
        val owner = mutableClassDefBy(initMethod.definingClass)
        val helper = "morpheRamblerStockVoiceSettingsInit"
        if (owner.methods.none { it.name == helper }) {
            owner.wrapMethodWithHelper(
                initMethod, helper, wrapperRegisters = 2,
                body = """
                    invoke-direct {p0}, ${owner.type}->$helper()V
                    invoke-static {p0}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->afterInitializePreferences(Ljava/lang/Object;)V
                    return-void
                """,
            )
        }
    }
    installVoiceEventInterceptHook(
        mutableClassDefBy, targets.voiceInputEventMethod, "morpheRamblerStockOfflineVoiceEvent", "rambler_stock_voice_ev",
    )
    installVoiceEventInterceptHook(
        mutableClassDefBy, targets.agenticEventMethod, "morpheRamblerStockOfflineAgenticEvent", "rambler_stock_ag_ev",
    )
    installVoiceEventInterceptHook(
        mutableClassDefBy, targets.ngaVoiceEventMethod, "morpheRamblerStockOfflineNgaVoiceEvent", "rambler_stock_nga_ev",
    )
    installVoiceEventInterceptHook(
        mutableClassDefBy, targets.voiceImeExtensionEventMethod, "morpheRamblerStockOfflineVoiceExtEvent", "rambler_stock_vext_ev",
    )
    val latinClass = targets.latinImeClass
    val latinCommit = targets.latinVoiceCommitMethod
    if (latinClass != null && latinCommit != null) {
        val helper = "morpheRamblerStockVoiceCommit"
        if (latinClass.methods.none { it.name == helper }) {
            val desc = latinCommit.paramTypeList.joinToString("")
            latinClass.wrapMethodWithHelper(
                latinCommit, helper, wrapperRegisters = 4, withLabels = false,
                body = """
                    invoke-direct/range {p0 .. p3}, ${latinClass.type}->$helper($desc)V
                    invoke-static/range {p0 .. p3}, $VOICE_TRANSLATE_RUNTIME_TYPE->onStandardLatinVoiceResult(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
                    return-void
                """,
            )
        }
    }
    targets.voiceIconUpdateMethod?.let { iconMethod ->
        val impl = iconMethod.implementation
        val ifEqzIndex = targets.voiceIconUpdateIfEqzIndex
        val defReg = targets.voiceIconUpdateDefReg
        if (impl != null && ifEqzIndex >= 0 && ifEqzIndex < impl.instructions.size &&
            !iconMethod.hasMethodCall(OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, "maybeRewriteVoiceAccessPoint")
        ) {
            val p0Reg = impl.registerCount - 1 - iconMethod.paramWordCount
            if (p0Reg in 0..15 && defReg in 0..15 && defReg != p0Reg) {
                val apDescriptorType = targets.voiceIconDescriptorType
                // Patch higher index first so index 0 insertion does not shift ifEqzIndex.
                iconMethod.addInstructions(
                    ifEqzIndex + 1,
                    """
                    invoke-static {p0, v$defReg}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->maybeRewriteVoiceAccessPoint(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$defReg
                    check-cast v$defReg, $apDescriptorType
                    """.trimIndent(),
                )
                if (!iconMethod.hasMethodCall(OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, "captureVoiceIconModule")) {
                    iconMethod.addInstructions(
                        0,
                        "invoke-static/range {p0 .. p0}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->captureVoiceIconModule(Ljava/lang/Object;)V",
                    )
                }
            }
        }
    }
}

internal fun installRowSwipeUndoHooks(targets: UndoExtensionTargets) {
    installRowSwipeUndoExtensionHook(targets)
    installRowSwipeTouchHook(targets.softKeyboardViewClass)
}

internal fun installRowSwipeUndoExtensionHook(targets: UndoExtensionTargets) {
    val ctor = targets.undoExtensionCtor
    ctor.requireImpl("UndoExtension.<init>")
    if (ctor.hasMethodCall(ROW_SWIPE_UNDO_RUNTIME_TYPE, "onUndoExtensionCreated")) return
    val returnIndices = ctor.returnVoidIndices()
    if (returnIndices.isEmpty()) failPatch("UndoExtension.<init> has no return-void on ${targets.undoExtensionClass.type}")
    for (retIdx in returnIndices.asReversed()) {
        ctor.addInstructions(retIdx, "invoke-static/range {p0 .. p0}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onUndoExtensionCreated(Ljava/lang/Object;)V")
    }
}

internal fun installRowSwipeTouchHook(softKeyboardClass: MutableClass) {
    val nextHelper = "morpheRamblerRowSwipeNextDispatchTouch"
    if (softKeyboardClass.methods.any { it.name == nextHelper }) return
    val dispatchTouch = softKeyboardClass.methods.singleOrNull {
        it.matchesSig("dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z")
    } ?: failPatch("FAIL-CLOSED: ${softKeyboardClass.type}->dispatchTouchEvent(Landroid/view/MotionEvent;)Z not found.")
    dispatchTouch.requireImpl("FAIL-CLOSED: ${softKeyboardClass.type}->dispatchTouchEvent(Landroid/view/MotionEvent;)Z")
    softKeyboardClass.wrapMethodWithHelper(
        dispatchTouch, nextHelper, wrapperRegisters = 3, withLabels = true,
        body = """
            invoke-static {p0, p1}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onKeyboardTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :rambler_row_swipe_next
            const/4 v0, 0x1
            return v0
            :rambler_row_swipe_next
            invoke-direct {p0, p1}, ${softKeyboardClass.type}->$nextHelper(Landroid/view/MotionEvent;)Z
            move-result v0
            return v0
        """,
    )
}

private fun BytecodePatchContext.rewriteDynamicConfigClinit(state: RamblerPatchRunState) =
    rewriteDynamicConfigClinitOnClass(mutableClassDefBy(DYNAMIC_CONFIG_TYPE), state)

internal fun rewriteDynamicConfigClinitOnClass(configClass: MutableClass, state: RamblerPatchRunState) {
    configClass.methods.removeAll { it.name == "<clinit>" }
    val clinit = ImmutableMethod(
        configClass.type, "<clinit>", emptyList(), "V",
        AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value, emptySet(), emptySet(), MutableMethodImplementation(2),
    ).toMutable()

    val sb = StringBuilder()
    fun putBool(fieldName: String, value: Boolean) {
        sb.appendLine("const/4 v0, ${if (value) "0x1" else "0x0"}")
        sb.appendLine("sput-boolean v0, $DYNAMIC_CONFIG_TYPE->$fieldName:Z")
    }
    fun putStrings(vararg entries: Pair<String, String>) {
        for ((fieldName, value) in entries) {
            val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
            sb.appendLine("const-string v0, \"$escaped\"")
            sb.appendLine("sput-object v0, $DYNAMIC_CONFIG_TYPE->$fieldName:Ljava/lang/String;")
        }
    }

    for (feature in RamblerFeature.entries) {
        putBool("FEATURE_${feature.name}", feature in state.selectedFeatures && (feature != ROW_SWIPE_UNDO || state.rowSwipeTouchHookInstalled))
    }
    putBool("FEATURE_PER_APP_AUTOCORRECT", state.perAppAutocorrectHookInstalled)

    val flags = state.flagTargets
    val hiddenFlags = state.hiddenFlagOverrideTargets
    val hiddenFallback = !state.hiddenFlagOverrideResolutionAttempted
    val wf = state.waveformTargets
    val ms = state.museStatsTargets
    val prefs = state.prefsTargets
    val prefLaunch = state.prefLaunchTargets
    val bundle = state.sessionBundleTargets
    val pipeline = state.commitPipelineTargets
    val spacing = state.appendSpacingTargets
    val ap = state.accessPointTargets
    val sp = state.spacebarTriggerTargets
    val am = state.nativeAtMentionTargets
    val vo = state.voiceOrbTargets
    val vt = state.voiceToolbarParityTargets
    val undo = state.undoExtensionTargets
    val offline = state.offlineVoiceTargets

    putStrings(
        "FLAG_NAME_FIELD" to (flags?.flagNameField ?: "a"),
        "FLAG_RECOMPUTE_METHOD" to (flags?.recomputeMethod?.name ?: "x"),
        "FLAG_NOTIFY_METHOD" to (flags?.notifyMethod ?: "t"),
        "HIDDEN_FLAG_FACTORY_CLASS" to (hiddenFlags?.factoryClass ?: if (hiddenFallback) "okf" else ""),
        "HIDDEN_FLAG_PRIORITY_CLASS" to (hiddenFlags?.priorityClass ?: if (hiddenFallback) "olk" else ""),
        "HIDDEN_FLAG_WRITER_FACTORY_METHOD" to (hiddenFlags?.writerFactoryMethod ?: if (hiddenFallback) "g" else ""),
        "HIDDEN_FLAG_SET_BOOL_METHOD" to (hiddenFlags?.setBoolMethod ?: if (hiddenFallback) "e" else ""),
        "DRAWABLE_SHADER_FIELD" to (wf?.drawableShaderField ?: "e"),
        "DRAWABLE_CORNER_RADIUS_FIELD" to (wf?.drawableCornerRadiusField ?: "h"),
        "SHADER_PROCESSING_FIELD" to (wf?.shaderProcessingField ?: "l"),
        "SHADER_COLLAPSING_FIELD" to (wf?.shaderCollapsingField ?: "i"),
        "SHADER_EXIT_FADE_FIELD" to (wf?.shaderExitFadeField ?: "j"),
        "SHADER_GLOBAL_ALPHA_FIELD" to (wf?.shaderGlobalAlphaField ?: "o"),
        "LEGACY_CONTROLLER_VIEW_FIELD" to (wf?.legacyViewField ?: "e"),
        "MODULE_LOAD_METHOD" to (ms?.moduleLoadMethod ?: "b"),
        "UFC_INTERFACE_CLASS" to (ms?.ufcInterfaceClass ?: "see"),
        "UFC_FEATURE_ENUM_CLASS" to (ms?.ufcFeatureEnumClass ?: "sdo"),
        "UFC_ENUM_FROM_ID_METHOD" to (ms?.ufcEnumFromIdMethod ?: "a"),
        "UFC_READ_METHOD" to (ms?.ufcReadMethod ?: "c"),
        "UFC_UPDATE_METHOD" to (ms?.ufcUpdateMethod ?: "n"),
        "FUNCTION_INTERFACE_CLASS" to (ms?.functionInterfaceClass ?: "wgh"),
        "MUSE_STATS_CLASS" to (ms?.museStatsClass ?: "scf"),
        "MUSE_STATS_DEFAULT_FIELD" to (ms?.museStatsDefaultField ?: "a"),
        "MUSE_STATS_WORDS_FIELD" to (ms?.museStatsWordsField ?: "b"),
        "MUSE_STATS_EXTRA_DELETE_FIELDS" to (ms?.museStatsExtraDeleteFields ?: ""),
        "MUSE_WORD_CLASS" to (ms?.museWordClass ?: "sce"),
        "MUSE_WORD_DEFAULT_FIELD" to (ms?.museWordDefaultField ?: "a"),
        "MUSE_WORD_TEXT_FIELD" to (ms?.museWordTextField ?: "b"),
        "PROTO_BASE_CLASS" to (ms?.protoBaseClass ?: "aaln"),
        "PROTO_BUILDER_CLASS" to (ms?.protoBuilderClass ?: "aali"),
        "PROTO_LIST_CLASS" to (ms?.protoListClass ?: "aamd"),
        "PROTO_PARSE_METHOD" to (ms?.protoParseMethod ?: "t"),
        "PROTO_TO_BUILDER_METHOD" to (ms?.protoToBuilderMethod ?: "o"),
        "PROTO_MUTABLE_COPY_METHOD" to (ms?.protoMutableCopyMethod ?: "E"),
        "BUILDER_COPY_ON_WRITE_METHOD" to (ms?.builderCopyOnWriteMethod ?: "t"),
        "BUILDER_BUILD_METHOD" to (ms?.builderBuildMethod ?: "o"),
        "BUILDER_INSTANCE_FIELD" to (ms?.builderInstanceField ?: "b"),
        "LIST_IS_MODIFIABLE_METHOD" to (ms?.listIsModifiableMethod ?: "c"),
        "PREFS_CLASS" to (prefs?.prefsClass ?: "qvt"),
        "PREFS_GET_INSTANCE_METHOD" to (prefs?.getInstanceMethod ?: "I"),
        "PREFS_READ_STRING_METHOD" to (prefs?.readStringMethod ?: "d"),
        "PREFS_WRITE_STRING_METHOD" to (prefs?.writeStringMethod ?: "i"),
        "PREF_CONTEXT_FIELD" to (prefLaunch?.contextField ?: "j"),
        "PREF_INTENT_FIELD" to (prefLaunch?.intentField ?: "s"),
        "AGENTIC_CONTEXT_FIELD" to (bundle?.contextField ?: state.activateHookTargets?.contextField ?: "b"),
        "AGENTIC_EDITOR_INFO_FIELD" to (bundle?.editorInfoField ?: "h"),
        "PCN_GET_EDITOR_INFO_METHOD" to (pipeline?.pcnGetEditorInfoMethod ?: "k"),
        "PCN_PERFORM_ACTION_METHOD" to (pipeline?.pcnPerformActionMethod ?: "y"),
        "PCN_GET_SURROUNDING_METHOD" to (spacing?.surroundingMethodName ?: "l"),
        "PDX_BEFORE_CURSOR_METHOD" to (spacing?.beforeCursorMethodName ?: "n"),
        "PDX_AFTER_CURSOR_METHOD" to (spacing?.afterCursorMethodName ?: "m"),
        "AP_CONTROLLER_CLASS" to (ap?.controllerClass ?: "mwv"),
        "AP_CONTROLLER_ORDER_HELPER_FIELD" to (ap?.controllerOrderHelperField ?: "g"),
        "AP_CONTROLLER_REGISTER_METHOD" to (ap?.controllerRegisterMethod ?: "g"),
        "AP_ORDER_HELPER_CLASS" to (ap?.orderHelperClass ?: "mwg"),
        "AP_ORDER_HELPER_CATALOG_FIELD" to (ap?.orderHelperCatalogField ?: "c"),
        "AP_IMMUTABLE_SET_CLASS" to (ap?.immutableSetClass ?: "wpa"),
        "AP_IMMUTABLE_SET_COPY_METHOD" to (ap?.immutableSetCopyMethod ?: "n"),
        "AP_DESCRIPTOR_CLASS" to (ap?.descriptorClass ?: offline?.apDescriptorClass ?: "mtr"),
        "AP_DESCRIPTOR_BUILDER_FACTORY_METHOD" to (ap?.descriptorBuilderFactoryMethod ?: "c"),
        "AP_BUILDER_BASE_CLASS" to (ap?.builderBaseClass ?: offline?.apBuilderClass ?: "mtm"),
        "AP_BUILDER_CONCRETE_CLASS" to (ap?.builderConcreteClass ?: offline?.apBuilderClass ?: "mtm"),
        "AP_BUILDER_TOKEN_METHOD" to (ap?.builderTokenMethod ?: "l"),
        "AP_BUILDER_RUNNABLE_METHOD" to (ap?.builderRunnableMethod ?: "q"),
        "AP_BUILDER_BUILD_METHOD" to (ap?.builderBuildMethod ?: offline?.apBuilderBuildMethod ?: "a"),
        "AP_BUILDER_ICON_FIELD" to (ap?.builderIconField ?: "c"),
        "AP_BUILDER_LABEL_FIELD" to (ap?.builderLabelField ?: "d"),
        "AP_TO_BUILDER_METHOD" to (offline?.apToBuilderMethodName ?: "d"),
        "AP_BUILDER_ICON_RES_METHOD" to (offline?.apBuilderIconResMethodName ?: "i"),
        "AP_BUILDER_PRESS_KEY_METHOD" to (offline?.apBuilderPressKeyMethodName ?: "p"),
        "AP_BUILDER_ACTIONS_FIELD" to (offline?.apBuilderActionsField ?: "a"),
        "AP_ACTION_ENUM_CLASS" to (offline?.apActionEnumClass ?: "qae"),
        "SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD" to (sp?.eventGetKeyDataMethod ?: "g"),
        "SPACEBAR_LP_EVENT_ACTION_FIELD" to (sp?.eventActionField ?: "a"),
        "SPACEBAR_LP_KEYDATA_CODE_FIELD" to (sp?.keyDataCodeField ?: "c"),
        "SPACEBAR_LP_KEYDATA_DATA_FIELD" to (sp?.keyDataDataField ?: "e"),
        "SPACEBAR_LP_EXT_GET_CONTEXT_METHOD" to (sp?.extGetContextMethod ?: "ac"),
        "SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD" to (sp?.agenticIsActiveMethod ?: "ag"),
        "SPACEBAR_LP_AGENTIC_TRIGGER_METHOD" to (sp?.agenticTriggerMethod ?: "C"),
        "SPACEBAR_LP_AGENTIC_CLASS" to (sp?.agenticClassName ?: "fhv"),
        "SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD" to (sp?.agenticUiManagerField ?: "c"),
        "SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD" to (sp?.uiManagerGetStateMethod ?: "h"),
        "AT_MENTION_IME_ACTIVE_BUNDLE_METHOD" to (am?.imeActiveBundleMethod ?: "ah"),
        "AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD" to (am?.textCandidatesUpdatedMethod ?: "K"),
        "AT_MENTION_BUNDLE_WRAPPER_FIELD" to (am?.bundleWrapperField ?: "k"),
        "AT_MENTION_WRAPPER_CONTROLLER_FIELD" to (am?.wrapperControllerField ?: "s"),
        "AT_MENTION_WRAPPER_ACTIVE_METHOD" to (am?.wrapperActiveMethod ?: "p"),
        "AT_MENTION_CONTROLLER_APPEND_METHOD" to (am?.controllerAppendMethod ?: "c"),
        "AT_MENTION_CANDIDATE_CLASS" to (am?.candidateClass ?: "owu"),
        "AT_MENTION_CANDIDATE_BUILDER_CLASS" to (am?.candidateBuilderClass ?: "owr"),
        "AT_MENTION_BUILDER_COPY_METHOD" to (am?.builderCopyMethod ?: "b"),
        "AT_MENTION_WRAPPER_KEYBOARD_FIELD" to (am?.wrapperKeyboardField ?: "d"),
        "AT_MENTION_KEYBOARD_GET_STATES_METHOD" to (am?.keyboardGetStatesMethod ?: "en"),
        "AT_MENTION_KEYBOARD_HAS_STATE_METHOD" to (am?.keyboardHasStateMethod ?: "eA"),
        "AT_MENTION_KEYBOARD_CHANGE_STATE_METHOD" to (am?.keyboardChangeStateMethod ?: "ev"),
        "VOICE_ORB_IME_MANAGER_CLASS" to (vo?.imeManagerClass ?: "pga"),
        "VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD" to (vo?.imeManagerGetInstance ?: "F"),
        "VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD" to (vo?.imeManagerGetCurrent ?: "C"),
        "VOICE_ORB_IME_MANAGER_SWITCH_METHOD" to (vo?.imeManagerSwitch ?: "l"),
        "VOICE_ORB_ENABLED_ENTRIES_CLASS" to (vo?.enabledEntriesClass ?: "peu"),
        "VOICE_ORB_ENABLED_ENTRIES_METHOD" to (vo?.enabledEntriesMethod ?: "a"),
        "VOICE_ORB_SWITCH_SOURCE_CLASS" to (vo?.switchSourceClass ?: "pfi"),
        "VOICE_ORB_SWITCH_SOURCE_FIELD" to (vo?.switchSourceField ?: "c"),
        "VOICE_ORB_NATIVE_TOOLBAR_CLASS" to (vo?.nativeToolbarClass ?: vt?.modeNotificationClass ?: "msg"),
        "VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD" to (vo?.nativeToolbarOpen ?: vt?.modeNotificationOpenVoiceMethod ?: "p"),
        "VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD" to (vo?.nativeToolbarClose ?: "k"),
        "VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS" to (vt?.ramblerSelectorClass ?: "nca"),
        "VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD" to (vt?.ramblerSelectorMethod ?: "b"),
        "VOICE_TOOLBAR_EVENT_SOURCE_FIELD" to (vt?.eventSourceField ?: "l"),
        "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS" to (vt?.accessPointSourceClass ?: "mua"),
        "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD" to (vt?.accessPointSourceField ?: "a"),
        "VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD" to (vt?.modeNotificationGetMethod ?: "d"),
        "VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD" to (vt?.modeNotificationListField ?: "a"),
        "VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD" to (vt?.modeNotificationIsRamblerMethod ?: "t"),
        "VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD" to (vt?.modeNotificationEndRamblerMethod ?: "g"),
        "VOICE_TOOLBAR_MODE_ENUM_CLASS" to (vt?.modeEnumClass ?: "mqz"),
        "VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD" to (vt?.modeEnumVoiceField ?: "c"),
        "UNDO_EXTENSION_CLASS" to (undo?.undoExtensionClassName ?: "ryr"),
        "UNDO_EXTENSION_STACK_FIELD" to (undo?.undoStackFieldName ?: "c"),
        "UNDO_EXTENSION_SUSPENDED_FIELD" to (undo?.undoSuspendedFieldName ?: "f"),
        "UNDO_EXTENSION_STEP_METHOD" to (undo?.undoStepMethodName ?: "u"),
        "UNDO_STACK_GET_RANGE_METHOD" to (undo?.undoStackGetRangeMethodName ?: "b"),
        "UNDO_RANGE_OLDER_FIELD" to (undo?.undoRangeOlderFieldName ?: "b"),
        "UNDO_RANGE_NEWER_FIELD" to (undo?.undoRangeNewerFieldName ?: "c"),
        "UNDO_RANGE_CURRENT_ID_FIELD" to (undo?.undoRangeCurrentIdFieldName ?: "d"),
        "LATIN_IME_RESULT_LIST_FIELD" to (offline?.resultListField ?: "b"),
        "LATIN_IME_TOKEN_TEXT_FIELD" to (offline?.tokenTextField ?: "c"),
        "LATIN_IME_TOKEN_FINAL_FIELD" to (offline?.tokenFinalField ?: "d"),
        "LATIN_IME_TOKEN_PARTIAL_FIELD" to (offline?.tokenPartialField ?: "e"),
        "OFFLINE_EVENT_KEYDATA_FIELD" to (offline?.eventKeyDataField ?: "b"),
        "OFFLINE_KEYDATA_CODE_FIELD" to (offline?.keyDataCodeField ?: "c"),
        "PREF_FRAG_FIND_PREFERENCE_METHOD" to (offline?.prefFragFindPreferenceMethod ?: "d"),
        "PREF_SET_SUMMARY_METHOD" to (offline?.prefSetSummaryMethod ?: "n"),
        "PREF_SET_ENABLED_METHOD" to (offline?.prefSetEnabledMethod ?: "L"),
        "PREF_FRAGMENT_FIELD" to (offline?.prefFragmentField ?: "t"),
        "SELECTOR_LISTENER_FIELD" to (offline?.selectorListenerField ?: "c"),
        "SELECTOR_EXTRA_CLICK_METHOD" to (offline?.selectorExtraClickMethod ?: "an"),
        "TWO_STATE_SET_CHECKED_METHOD" to (offline?.twoStateSetCheckedMethod ?: "k"),
        "VOICE_ICON_REFRESH_METHOD" to (offline?.voiceIconRefreshMethodName ?: "a"),
        "VOICE_ICON_CONTEXT_FIELD" to (offline?.voiceIconContextFieldName ?: "b"),
        "VOICE_ICON_STATE_FIELD" to (offline?.voiceIconStateFieldName ?: "d"),
    )
    sb.appendLine("return-void")
    clinit.addInstructions(0, sb.toString().trimIndent())
    configClass.methods.add(clinit)
}

internal fun MutableClass.addHelperMethodIfMissing(
    name: String, parameterTypes: List<String>, returnType: String, accessFlags: Int, registerCount: Int, body: String,
) {
    if (methods.any { it.matchesSig(name, parameterTypes, returnType) }) return
    val trimmed = body.trimIndent()
    val method = ImmutableMethod(
        type, name, parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) }, returnType,
        accessFlags, emptySet(), emptySet(), MutableMethodImplementation(registerCount),
    ).toMutable()
    method.addInstructions(0, trimmed)
    method.retainHelperExceptionMetadata(trimmed)
    methods.add(method)
}

private fun MutableMethod.retainHelperExceptionMetadata(body: String) {
    val lines = body.lineSequence().map { it.substringBefore('#').trim() }.toList()
    val catchLines = lines.filter { it.startsWith(".catch") }
    if (catchLines.isEmpty()) return
    val pattern = Regex("""^\.catch(?:(all)|\s+(L[^;]+;))\s+\{(:[^\s}]+)\s+\.\.\s+(:[^\s}]+)\}\s+(:[^\s]+)$""")
    val catches = catchLines.map { checkNotNull(pattern.matchEntire(it)) { "Unsupported helper catch directive: $it" } }
    val labels = mutableMapOf<String, Int>()
    var insnCount = 0
    for (line in lines) {
        when {
            line.isEmpty() -> Unit
            line.startsWith(':') -> check(labels.put(line, insnCount) == null) { "Duplicate helper label: $line" }
            line.startsWith('.') -> check(
                !line.startsWith(".packed-switch") && !line.startsWith(".sparse-switch") && !line.startsWith(".array-data"),
            ) { "Catch-bearing helper payloads require full-method assembly" }
            else -> insnCount++
        }
    }
    val code = checkNotNull(implementation)
    check(insnCount == code.instructions.size) { "Helper catch label/instruction layout drift: $definingClass->$name" }
    check(code.tryBlocks.isEmpty()) { "Helper assembler already supplied exception metadata" }
    for (match in catches) {
        fun idx(group: Int) = checkNotNull(labels[match.groupValues[group]]) { "Undefined helper catch label: ${match.groupValues[group]}" }
        val start = idx(3)
        val end = idx(4)
        val handler = idx(5)
        check(start < end && end <= insnCount && handler < insnCount) { "Invalid helper exception range: $definingClass->$name" }
        code.addCatch(match.groupValues[2].takeIf(String::isNotEmpty), code.newLabelForIndex(start), code.newLabelForIndex(end), code.newLabelForIndex(handler))
    }
}

internal const val JETSON_VOICE_SETTINGS_XML = "res/xml/setting_jetson_voice.xml"
internal const val RAMBLER_VOICE_TYPING_SETTINGS_XML = "res/xml/setting_rambler_voice_typing.xml"

internal object RamblerResourceStateStore {
    private val byContext = WeakHashMap<ResourcePatchContext, LinkedHashSet<RamblerFeature>>()

    @Synchronized
    fun markSelected(context: ResourcePatchContext, feature: RamblerFeature): Boolean {
        val selected = byContext.getOrPut(context) { linkedSetOf() }
        return selected.isEmpty().also { selected.add(feature) }
    }

    @Synchronized
    fun takeSelected(context: ResourcePatchContext): Set<RamblerFeature> = byContext.remove(context) ?: emptySet()
}

internal val ramblerSharedSettingsResourcePatch = resourcePatch(
    description = "Register standalone Rambler Enhancements settings Activity and inject exhaustive Rambler voice typing & Voice typing settings controls.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute { }
    finalize {
        val selected = RamblerResourceStateStore.takeSelected(this)
        if (selected.isEmpty()) {
            println(
                "Rambler Enhancements: no Rambler feature selected - Hex waveform animations, " +
                    "settings and voice tools are inactive. Select at least 'Rambler Waveform " +
                    "Animation' (or 'Rambler Bangla Phonetic & Multilingual Engine') in the patch " +
                    "list to expose them, then pick a Listening style in Rambler Enhancements.",
            )
            return@finalize
        }

        val installBrandIcon = BANGLA_LITE_SCRIPT in selected || BANGLA_PHONETIC in selected
        if (installBrandIcon) copyRamblerBanglaLauncherIconAssets()
        copyRamblerVoiceDrawableAssets()
        copyRamblerOfflineNativeAssets()
        copyRamblerMlAssets()
        document("AndroidManifest.xml").use { manifestDoc ->
            registerSettingsActivity(manifestDoc)
            registerOfflineInferenceService(manifestDoc)
            if (installBrandIcon) applyRamblerBanglaLauncherIconManifest(manifestDoc)
            if (CUSTOM_INSTRUCTIONS in selected || PRODUCTIVITY_TOOLS in selected) ensureLauncherQueries(manifestDoc)
        }

        val zhHant = listOf(
            "rambler_enhancements_entry_title" to "Rambler 增強功能",
            "rambler_enhancements_entry_summary" to "孟加拉語引擎、即時測試場、聲波動畫、自訂指示、聽寫行為、藍牙低延遲、語音動作與統計",
            "rambler_custom_instructions_entry_title" to "自訂指示",
            "rambler_custom_instructions_entry_summary" to "Rambler 預設提示詞、快捷範本、依應用程式與依語言規則",
            "rambler_voice_offline_title" to "離線",
            "rambler_voice_offline_summary" to "100% 裝置端離線語音輸入",
        )
        val stringsByFolder = mapOf(
            "values" to listOf(
                "rambler_enhancements_entry_title" to "Rambler Enhancements",
                "rambler_enhancements_entry_summary" to "Bangla engine, Playground, waveforms, instructions, dictation behavior, Bluetooth audio, voice actions & stats",
                "rambler_custom_instructions_entry_title" to "Custom instructions",
                "rambler_custom_instructions_entry_summary" to "Default prompt, quick presets, per-app rules & per-language rules for Rambler",
                "rambler_voice_offline_title" to "Offline",
                "rambler_voice_offline_summary" to "100% on-device voice typing",
            ),
            "values-zh-rTW" to zhHant,
            "values-b+zh+Hant" to zhHant,
        )
        for ((folder, pairs) in stringsByFolder) {
            val path = "res/$folder/strings.xml"
            if (folder != "values" && !get(path).isFile) continue
            document(path).use { doc -> pairs.forEach { (k, v) -> ensureString(doc, k, v) } }
        }

        var injectedCount = 0
        var hasRamblerVoiceXml = false
        for (xmlPath in listOf(JETSON_VOICE_SETTINGS_XML, RAMBLER_VOICE_TYPING_SETTINGS_XML)) {
            if (!get(xmlPath).isFile) continue
            document(xmlPath).use { injectExhaustiveJetsonVoicePreferences(it, selected) }
            hasRamblerVoiceXml = true
            injectedCount++
        }
        val unifiedVoiceXml = "res/xml/setting_voice_unified.xml"
        if (get(unifiedVoiceXml).isFile) {
            document(unifiedVoiceXml).use(::injectOfflineVoiceSelectorPreference)
            injectedCount++
        }
        val voiceXmls = listOf(unifiedVoiceXml, "res/xml/setting_voice.xml")
        if (shouldInjectParentVoiceTypingFallback(hasRamblerVoiceXml)) {
            for (xmlPath in voiceXmls) {
                if (!get(xmlPath).isFile) continue
                document(xmlPath).use(::injectSettingsEntryPreference)
                injectedCount++
            }
        }
        if (injectedCount == 0) {
            failPatch("Could not locate any Gboard Voice typing settings XML ($JETSON_VOICE_SETTINGS_XML, ${voiceXmls.joinToString()})")
        }
    }
}

private fun resPatch(feature: RamblerFeature, description: String) = resourcePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedSettingsResourcePatch)
    execute { if (RamblerResourceStateStore.markSelected(this, feature)) document("AndroidManifest.xml").use(::registerSettingsActivity) }
}

internal val ramblerWaveformResourcePatch = resPatch(WAVEFORM, "Expose Hex waveform settings directly inside Gboard's Rambler voice typing screen.")
internal val ramblerCustomInstructionsResourcePatch = resPatch(CUSTOM_INSTRUCTIONS, "Expose Custom instructions directly inside Gboard's Rambler voice typing screen.")
internal val ramblerPersonalDictionaryResourcePatch = resPatch(PERSONAL_DICTIONARY, "Expose Use dictionary words toggle and Voice dictionary manager inside Gboard's Rambler voice typing screen.")
internal val ramblerContactNamesResourcePatch = resPatch(CONTACT_NAMES, "Expose Contact names sync inside Gboard's Rambler voice typing screen.")
internal val ramblerCursorEditingResourcePatch = resPatch(CURSOR_EDITING, "Expose Append-only dictation and Cursor-aware editing toggles inside Gboard's Rambler voice typing screen.")
internal val ramblerAppContextResourcePatch = resPatch(APP_CONTEXT, "Expose App context toggle inside Gboard's Rambler voice typing screen.")
internal val ramblerProductivityToolsResourcePatch = resPatch(PRODUCTIVITY_TOOLS, "Expose Hands-free voice actions, Snippets, Find/Replace, History, Auto retry, and Backup inside Gboard's Rambler voice typing screen.")
internal val ramblerBanglaLiteScriptResourcePatch = resPatch(BANGLA_LITE_SCRIPT, "Expose Rambler Bangla script policy controls inside Gboard's Rambler voice typing screen.")
internal val ramblerBanglaPhoneticResourcePatch = resPatch(BANGLA_PHONETIC, "Expose Rambler Bangla phonetic & multilingual engine controls inside Gboard's Rambler voice typing screen.")
internal val gboardAmoledDarkKeyboardResourcePatch = resPatch(AMOLED_DARK_KEYBOARD, "Expose AMOLED Dark Keyboard toggle inside Rambler Enhancements settings.")
internal val gboardClipboardReorderResourcePatch = resPatch(CLIPBOARD_REORDER, "Expose Clipboard Drag-to-Reorder toggle inside Rambler Enhancements settings.")
internal val ramblerToolbarExtrasResourcePatch = resPatch(RAMBLER_EXTRAS, "Expose Rambler Toolbar & Revert Extras controls inside Rambler Enhancements settings.")
internal val gboardHiddenFlagsOverrideResourcePatch = resPatch(HIDDEN_FLAGS, "Expose Hidden Flags Override toggles inside Rambler Enhancements settings.")
internal val ramblerAtMentionSuggestionsResourcePatch = resPatch(AT_MENTION_SUGGESTIONS, "Expose At-Mention & Email Strip Suggestions controls inside Rambler Enhancements settings.")
internal val ramblerVoiceOrbResourcePatch = resPatch(VOICE_ORB, "Expose Native Voice Toolbar and classic grid compact layout controls inside Rambler Enhancements settings.")
internal val gboardRowSwipeUndoResourcePatch = resPatch(ROW_SWIPE_UNDO, "Expose Row 2 & 3 Swipe Undo & Redo controls inside Patches -> Typing Tools & Gestures settings.")
internal val gboardUnlimitedUndoResourcePatch = resPatch(UNLIMITED_UNDO, "Expose Unlimited Undo History & Proactive Undo toggles inside Patches -> Typing Tools & Gestures.")
internal val gboardUnlimitedTranslateResourcePatch = resPatch(UNLIMITED_TRANSLATE, "Expose Unlimited Translate & Chunking controls inside Patches -> Typing Tools & Gestures.")
internal val gboardSpellCheckerChipsResourcePatch = resPatch(SPELL_CHECKER_CHIPS, "Expose Android 12+ Inline Spell Checker Chips controls inside Patches -> Typing Tools & Gestures.")
internal val gboardFeaturesMenuAccessibilityResourcePatch = resPatch(ACCESSIBILITY_MENU_FIX, "Expose TalkBack Features Menu Focus fix inside Rambler Enhancements.")

private fun Element.appendSettingsPreference(
    key: String,
    title: String = "@string/rambler_enhancements_entry_title",
    summary: String = "@string/rambler_enhancements_entry_summary",
    sectionExtra: String? = null,
) {
    appendElement("Preference", "key" to key, "persistent" to "false", "title" to title, "summary" to summary) {
        appendElement("intent", "action" to OPEN_SETTINGS_ACTION) {
            if (sectionExtra != null) appendElement("extra", "name" to "section", "value" to sectionExtra)
        }
    }
}

internal fun injectExhaustiveJetsonVoicePreferences(screenDoc: Document, selected: Set<RamblerFeature>) {
    if (selected.isEmpty()) return
    val root = screenDoc.documentElement
    stripDeadJetsonFeedbackPreferences(screenDoc)
    if (screenDoc.hasPreferenceKey("rambler_enh_cat_enhancements") || screenDoc.hasPreferenceKey("rambler_enh_hub_entry")) return
    root.appendElement(root.preferredCategoryTag(), "key" to "rambler_enh_cat_enhancements", "title" to "@string/rambler_enhancements_entry_title") {
        if (CUSTOM_INSTRUCTIONS in selected && !screenDoc.hasPreferenceKey("rambler_enh_custom_instructions_entry")) {
            appendSettingsPreference(
                "rambler_enh_custom_instructions_entry",
                "@string/rambler_custom_instructions_entry_title",
                "@string/rambler_custom_instructions_entry_summary",
                sectionExtra = "custom_instructions",
            )
        }
        appendSettingsPreference("rambler_enh_hub_entry")
    }
}

private val PRESERVED_PREF_TAG_SUFFIXES = listOf(
    "PreferenceCategory", "PreferenceScreen", "SwitchPreference", "SwitchPreferenceCompat",
    "CheckBoxPreference", "TwoStatePreference", "ListPreference", "EditTextPreference",
)

private fun stripDeadJetsonFeedbackPreferences(screenDoc: Document) {
    val all = screenDoc.getElementsByTagName("*")
    val toRemove = (0 until all.length).mapNotNull { (all.item(it) as? Element)?.takeIf(::isDeadJetsonFeedbackOrHelpElement) }
    val affectedParents = linkedSetOf<Element>()
    for (el in toRemove) {
        val parent = el.parentNode as? Element ?: continue
        parent.removeChild(el)
        affectedParents += parent
    }
    for (parent in affectedParents) {
        if (parent.tagName.endsWith("PreferenceCategory") &&
            parent.androidAttr("key")?.startsWith("rambler_enh_cat_") != true &&
            parent.childElements().isEmpty()
        ) parent.parentNode?.removeChild(parent)
    }
}

private fun isDeadJetsonFeedbackOrHelpElement(el: Element): Boolean {
    if (PRESERVED_PREF_TAG_SUFFIXES.any { el.tagName.endsWith(it) } || el.childElements().any { "Preference" in it.tagName }) return false
    val key = el.androidAttr("key")?.lowercase() ?: return false
    if (key.startsWith("rambler_enh_") || listOf("haptic", "vibrate", "sound", "audio").any { it in key }) return false
    return "pref_key_jetson_feedback" in key || "jetson_feedback" in key ||
        "help_and_feedback" in key || "help_feedback" in key ||
        key.endsWith("_feedback") || key == "feedback" || key.endsWith("_help") || key == "help"
}

private fun Document.hasPreferenceKey(key: String): Boolean {
    val all = getElementsByTagName("*")
    return (0 until all.length).any { (all.item(it) as? Element)?.androidAttr("key") == key }
}

private fun Element.preferredCategoryTag(default: String = "androidx.preference.PreferenceCategory"): String =
    childElements().firstOrNull { it.tagName.endsWith("PreferenceCategory") }?.tagName ?: default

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
private const val RAMBLER_ML_RESOURCE_ROOT = "rambler_ml"
private val RAMBLER_ML_ASSET_NAMES = listOf(
    "rblm_v5.bin.gz",
    "lexicon_spoken.bin.gz",
    "lexicon_valid.bin.gz",
    "loan_table.bin.gz",
    "banglish.bin.gz",
    "rblr_v2.bin.gz",
    "rbpn_v2.bin.gz",
    "english_words.bin.gz",
    "rbcs_v2.bin.gz",
)

private const val OFFLINE_NATIVE_RESOURCE_ROOT = "offline-voice-native/arm64-v8a"
internal val OFFLINE_NATIVE_ASSET_NAMES = listOf(
    "libonnxruntime.so.gz",
    "libsherpa-onnx-jni.so.gz",
    "librambler_shobdo_ort.so.gz",
    "libhexspeech.so.gz",
)
internal const val OFFLINE_INFERENCE_SERVICE_CLASS = "dev.abotmaker.ramblerenhancements.RamblerOfflineInferenceService"
internal const val OFFLINE_INFERENCE_PROCESS = ":offline_voice"

private val RAMBLER_VOICE_DRAWABLE_NAMES = listOf(
    "ic_voice_offline_hex.xml",
    "ic_voice_offline_hex_key_vector.xml",
    "ic_voice_offline_hex_key.xml",
)

context(context: ResourcePatchContext)
private fun copyRamblerVoiceDrawableAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    for (name in RAMBLER_VOICE_DRAWABLE_NAMES) {
        val resourcePath = "rambler-bangla/voice/drawable/$name"
        val bytes = loader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: failPatch("Missing Rambler voice drawable resource: $resourcePath")
        this["res/drawable/$name", false].apply {
            parentFile?.mkdirs()
            writeBytes(bytes)
        }
    }
}

context(context: ResourcePatchContext)
private fun copyRamblerOfflineNativeAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    for (name in OFFLINE_NATIVE_ASSET_NAMES) {
        val resourcePath = "$OFFLINE_NATIVE_RESOURCE_ROOT/$name"
        val bytes = loader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: failPatch("Missing Offline Voice native payload resource: $resourcePath")
        this["assets/rambler-offline-native/arm64-v8a/$name", false].apply {
            parentFile?.mkdirs()
            writeBytes(bytes)
        }
    }
}

context(context: ResourcePatchContext)
private fun copyRamblerBanglaLauncherIconAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    for (relPath in RAMBLER_BANGLA_ICON_ASSET_PATHS) {
        val resourcePath = "$RAMBLER_BANGLA_ICON_RESOURCE_ROOT/$relPath"
        val bytes = loader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: failPatch("Missing Rambler Bangla launcher icon resource: $resourcePath")
        this["res/$relPath", false].apply {
            parentFile?.mkdirs()
            writeBytes(bytes)
        }
    }
}

context(context: ResourcePatchContext)
private fun copyRamblerMlAssets() = with(context) {
    val loader = object {}.javaClass.classLoader
    for (assetName in RAMBLER_ML_ASSET_NAMES) {
        val resourcePath = "$RAMBLER_ML_RESOURCE_ROOT/$assetName"
        val bytes = loader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: failPatch("Missing Rambler ML asset resource: $resourcePath")
        this["assets/$resourcePath", false].apply {
            parentFile?.mkdirs()
            writeBytes(bytes)
        }
    }
}

internal fun applyRamblerBanglaLauncherIconManifest(manifestDoc: Document) {
    val app = manifestDoc.documentElement.childElements("application").firstOrNull()
        ?: failPatch("AndroidManifest.xml is missing <application>")
    app.setAndroidAttr("icon", RAMBLER_BANGLA_LAUNCHER_ICON_REF)
    app.setAndroidAttr("roundIcon", RAMBLER_BANGLA_LAUNCHER_ICON_REF)
}

internal fun registerSettingsActivity(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: failPatch("AndroidManifest.xml is missing <application>")
    val installPerm = "android.permission.REQUEST_INSTALL_PACKAGES"
    if (manifest.childElements("uses-permission").none { it.androidAttr("name") == installPerm }) {
        manifest.insertBefore(manifestDoc.element("uses-permission", "name" to installPerm), application)
    }
    val activity = application.childElements("activity").firstOrNull { it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS }
        ?: application.appendElement("activity")
    for ((k, v) in listOf(
        "name" to SETTINGS_ACTIVITY_CLASS, "exported" to "false", "launchMode" to "singleTop",
        "theme" to "@android:style/Theme.DeviceDefault.Settings", "label" to "@string/rambler_enhancements_entry_title",
    )) activity.setAndroidAttr(k, v)

    val filter = activity.childElements("intent-filter").firstOrNull { f ->
        f.childElements("action").any { it.androidAttr("name") == OPEN_SETTINGS_ACTION }
    } ?: activity.appendElement("intent-filter")
    if (filter.childElements("action").none { it.androidAttr("name") == OPEN_SETTINGS_ACTION }) {
        filter.appendElement("action", "name" to OPEN_SETTINGS_ACTION)
    }
    if (filter.childElements("category").none { it.androidAttr("name") == "android.intent.category.DEFAULT" }) {
        filter.appendElement("category", "name" to "android.intent.category.DEFAULT")
    }
}

internal fun registerOfflineInferenceService(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: failPatch("AndroidManifest.xml is missing <application>")
    val service = application.childElements("service").firstOrNull {
        it.androidAttr("name") == OFFLINE_INFERENCE_SERVICE_CLASS
    } ?: application.appendElement("service")
    service.setAndroidAttr("name", OFFLINE_INFERENCE_SERVICE_CLASS)
    service.setAndroidAttr("exported", "false")
    service.setAndroidAttr("process", OFFLINE_INFERENCE_PROCESS)
}

internal fun ensureLauncherQueries(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val queries = manifest.childElements("queries").firstOrNull() ?: manifestDoc.element("queries").also {
        val appEl = manifest.childElements("application").firstOrNull()
        if (appEl != null) manifest.insertBefore(it, appEl) else manifest.appendChild(it)
    }
    val hasLauncher = queries.childElements("intent").any { intentEl ->
        intentEl.childElements("action").any { it.androidAttr("name") == "android.intent.action.MAIN" } &&
            intentEl.childElements("category").any { it.androidAttr("name") == "android.intent.category.LAUNCHER" }
    }
    if (!hasLauncher) {
        queries.appendElement("intent") {
            appendElement("action", "name" to "android.intent.action.MAIN")
            appendElement("category", "name" to "android.intent.category.LAUNCHER")
        }
    }
}

internal fun shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml: Boolean): Boolean = !hasJetsonVoiceXml

internal fun injectOfflineVoiceSelectorPreference(screenDoc: Document) {
    if (screenDoc.hasPreferenceKey("dictation_type_offline")) return
    val selectorTag = "com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference"
    val allNodes = screenDoc.getElementsByTagName(selectorTag)
    val selectors = (0 until allNodes.length).mapNotNull { allNodes.item(it) as? Element }
    val traditionalEl = selectors.firstOrNull { el ->
        val k = el.androidAttr("key").orEmpty()
        val f = el.androidAttr("fragment").orEmpty()
        k == "dictation_type_traditional" || k.contains("dictation_type_traditional") ||
            k.contains("7f140928") || "TraditionalVoiceSettingsFragment" in f
    } ?: selectors.lastOrNull() ?: return

    val offlineEl = screenDoc.createElement(selectorTag).apply {
        setAndroidAttr("icon", "@drawable/ic_voice_offline_hex")
        setAndroidAttr("persistent", "false")
        setAndroidAttr("title", "@string/rambler_voice_offline_title")
        setAndroidAttr("key", "dictation_type_offline")
        setAndroidAttr("summary", "@string/rambler_voice_offline_summary")
    }
    val parent = traditionalEl.parentNode ?: return
    val next = traditionalEl.nextSibling
    if (next != null) parent.insertBefore(offlineEl, next) else parent.appendChild(offlineEl)
}

internal fun injectSettingsEntryPreference(screenDoc: Document) {
    if (screenDoc.hasPreferenceKey("rambler_enhancements_entry")) return
    val root = screenDoc.documentElement
    root.appendElement(root.preferredCategoryTag("PreferenceCategory")) {
        appendSettingsPreference("rambler_enhancements_entry")
    }
}

internal fun ensureString(stringsDoc: Document, name: String, value: String) {
    val root = stringsDoc.documentElement
    if (root.childElements("string").any { it.getAttribute("name") == name }) return
    root.appendChild(
        stringsDoc.createElement("string").apply {
            setAttribute("name", name)
            textContent = value
        },
    )
}

internal fun Element.childElements(tagName: String? = null): List<Element> =
    (0 until childNodes.length).mapNotNull {
        (childNodes.item(it) as? Element)?.takeIf { el -> tagName == null || el.tagName == tagName }
    }

internal fun Element.androidAttr(localName: String): String? =
    getAttributeNS(ANDROID_NS, localName).takeIf(String::isNotBlank)
        ?: getAttribute("android:$localName").takeIf(String::isNotBlank)

internal fun Element.setAndroidAttr(localName: String, value: String) =
    setAttributeNS(ANDROID_NS, "android:$localName", value)
