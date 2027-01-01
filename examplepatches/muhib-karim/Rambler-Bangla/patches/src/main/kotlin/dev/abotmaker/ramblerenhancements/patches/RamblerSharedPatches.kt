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
    name = "Gboard", packageName = GBOARD_PACKAGE, appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(VERIFIED_GBOARD_VERSION, isExperimental = false, description = "Verified target (works alongside Gboard Patches / GboardWu)."),
        AppTarget(EXPERIMENTAL_GBOARD_VERSION, isExperimental = true, description = "Experimental standalone target (without Gboard Patches)."),
    ),
)
internal const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
internal const val OPEN_SETTINGS_ACTION = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"
internal const val SETTINGS_ACTIVITY_CLASS = "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
private const val EXT_PKG = "Ldev/abotmaker/ramblerenhancements"
internal const val DYNAMIC_CONFIG_TYPE = "$EXT_PKG/RamblerDynamicConfig;"
internal const val FLAG_RUNTIME_TYPE = "$EXT_PKG/RamblerFlagRuntime;"
internal const val CONTACTS_RUNTIME_TYPE = "$EXT_PKG/RamblerContactsRuntime;"
internal const val WAVEFORM_RUNTIME_TYPE = "$EXT_PKG/RamblerWaveformRuntime;"
internal const val LEGACY_WAVEFORM_RUNTIME_TYPE = "$EXT_PKG/RamblerLegacyWaveformRuntime;"
internal const val STANDARD_WAVEFORM_HOST_TYPE = "$EXT_PKG/RamblerStandardWaveformHost;"
internal const val PREF_LAUNCHER_TYPE = "$EXT_PKG/RamblerPreferenceLauncher;"
internal const val CUSTOM_INSTR_RULES_TYPE = "$EXT_PKG/RamblerCustomInstructionRules;"
internal const val TEXT_PIPELINE_TYPE = "$EXT_PKG/RamblerTextPipeline;"
internal const val DICTATION_STATS_TYPE = "$EXT_PKG/RamblerDictationStats;"
internal const val DICTATION_SOUNDS_TYPE = "$EXT_PKG/RamblerDictationSounds;"
internal const val TOOLBAR_ACCESS_POINT_TYPE = "$EXT_PKG/RamblerToolbarAccessPoint;"
internal const val SPACEBAR_TRIGGER_TYPE = "$EXT_PKG/RamblerSpacebarTrigger;"
internal const val AT_MENTION_STRIP_RUNTIME_TYPE = "$EXT_PKG/RamblerAtMentionStripRuntime;"
internal const val VOICE_ORB_RUNTIME_TYPE = "$EXT_PKG/RamblerVoiceOrbRuntime;"
internal const val VOICE_ORB_LANGUAGE_BRIDGE_TYPE = "$EXT_PKG/RamblerVoiceOrbLanguageBridge;"
internal const val VOICE_TOOLBAR_RUNTIME_TYPE = "$EXT_PKG/RamblerVoiceToolbarRuntime;"
internal const val ROW_SWIPE_UNDO_RUNTIME_TYPE = "$EXT_PKG/RamblerRowSwipeRuntime;"
internal const val BLUETOOTH_AUDIO_RUNTIME_TYPE = "$EXT_PKG/RamblerBluetoothAudioRuntime;"
internal const val PER_APP_AUTOCORRECT_RUNTIME_TYPE = "$EXT_PKG/RamblerPerAppAutocorrectRuntime;"
internal const val OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE = "$EXT_PKG/RamblerOfflineVoiceSelectorRuntime;"
internal const val VOICE_TRANSLATE_RUNTIME_TYPE = "$EXT_PKG/RamblerVoiceTranslateRuntime;"
internal const val STANDARD_VOICE_RUNTIME_TYPE = "$EXT_PKG/RamblerStandardVoiceRuntime;"
internal const val XML_CACHE_GUARD_TYPE = "$EXT_PKG/RamblerXmlCacheGuard;"
internal const val AKKHOR_LAYOUT_RUNTIME_TYPE = "$EXT_PKG/RamblerAkkhorLayoutRuntime;"
internal const val LIVE_THEMES_RUNTIME_TYPE = "$EXT_PKG/RamblerLiveThemesRuntime;"
internal const val TYPE_EXPANDED_CHILD_LINEAR_LAYOUT = "Lcom/google/android/libraries/inputmethod/widgets/ExpandedChildLinearLayout;"

internal enum class RamblerFeature {
    WAVEFORM, CUSTOM_INSTRUCTIONS, PERSONAL_DICTIONARY, CONTACT_NAMES, CURSOR_EDITING, APP_CONTEXT, PRODUCTIVITY_TOOLS, BANGLA_LITE_SCRIPT, BANGLA_PHONETIC,
    RAMBLER_EXTRAS, HIDDEN_FLAGS, AT_MENTION_SUGGESTIONS, AMOLED_DARK_KEYBOARD, CLIPBOARD_REORDER, VOICE_ORB, ROW_SWIPE_UNDO, UNLIMITED_UNDO, UNLIMITED_TRANSLATE,
    SPELL_CHECKER_CHIPS, ACCESSIBILITY_MENU_FIX, BANGLA_AKKHOR_LAYOUT, BANGLA_RIDMIK_LAYOUTS, LIVE_THEMES,
}

internal class RamblerPatchRunState {
    val selectedFeatures = linkedSetOf<RamblerFeature>()
    var flagTargets: FlagTargets? = null; var hiddenFlagOverrideTargets: HiddenFlagOverrideTargets? = null; var hiddenFlagOverrideResolutionAttempted = false
    var agenticTargets: AgenticExtensionTargets? = null; var appendSpacingTargets: AppendSpacingTargets? = null; var waveformTargets: WaveformTargets? = null
    var museStatsTargets: MuseStatsTargets? = null; var prefsTargets: PrefsTargets? = null; var prefLaunchTargets: PreferenceLaunchTargets? = null
    var sessionBundleTargets: SessionBundleTargets? = null; var activateHookTargets: ActivateHookTargets? = null; var commitPipelineTargets: CommitPipelineTargets? = null
    var voiceLifecycleTargets: VoiceLifecycleTargets? = null; var accessPointTargets: AccessPointTargets? = null; var spacebarTriggerTargets: SpacebarTriggerTargets? = null
    var nativeAtMentionTargets: NativeAtMentionTargets? = null; var voiceOrbTargets: VoiceOrbTargets? = null; var nativeVoiceToolbarRamblerFixTargets: NativeVoiceToolbarRamblerFixTargets? = null
    var voiceToolbarParityTargets: VoiceToolbarParityTargets? = null; var undoExtensionTargets: UndoExtensionTargets? = null; var bluetoothAudioTargets: BluetoothAudioTargets? = null
    var perAppAutocorrectTargets: PerAppAutocorrectTargets? = null; var perAppAutocorrectHookInstalled = false; var offlineVoiceTargets: OfflineVoiceTargets? = null
    var rowSwipeTouchHookInstalled = false; var agenticCtorHooked = false; var offlineVoiceDevUnlock = false
    var ridmikImeTargets: RidmikImeTargets? = null
}

internal data class NativeAtMentionTargets(
    val imeActiveBundleMethod: String, val textCandidatesUpdatedMethod: String, val bundleWrapperField: String, val wrapperControllerField: String, val wrapperActiveMethod: String,
    val controllerAppendMethod: String, val candidateClass: String, val candidateBuilderClass: String, val builderCopyMethod: String, val wrapperKeyboardField: String,
    val keyboardGetStatesMethod: String, val keyboardHasStateMethod: String, val keyboardChangeStateMethod: String,
) {}

internal object RamblerPatchStateStore {
    private val byContext = WeakHashMap<BytecodePatchContext, RamblerPatchRunState>()
    @Synchronized fun state(context: BytecodePatchContext): RamblerPatchRunState = byContext.getOrPut(context) { RamblerPatchRunState() }
    @Synchronized fun take(context: BytecodePatchContext): RamblerPatchRunState? = byContext.remove(context)
}

private val FLAG_HOOK_FEATURES = setOf(CUSTOM_INSTRUCTIONS, PERSONAL_DICTIONARY, CONTACT_NAMES, CURSOR_EDITING, APP_CONTEXT, PRODUCTIVITY_TOOLS, BANGLA_LITE_SCRIPT, BANGLA_PHONETIC, RAMBLER_EXTRAS, HIDDEN_FLAGS, AT_MENTION_SUGGESTIONS, VOICE_ORB, ROW_SWIPE_UNDO, UNLIMITED_UNDO, UNLIMITED_TRANSLATE, SPELL_CHECKER_CHIPS)
private val HIDDEN_FLAG_OVERRIDE_FEATURES = setOf(HIDDEN_FLAGS, RAMBLER_EXTRAS, VOICE_ORB, PRODUCTIVITY_TOOLS, PERSONAL_DICTIONARY, CONTACT_NAMES)
private val ACTIVATE_HOOK_FEATURES = setOf(CUSTOM_INSTRUCTIONS, PRODUCTIVITY_TOOLS, BANGLA_PHONETIC, BANGLA_LITE_SCRIPT)
private val INPUT_VIEW_LIFECYCLE_FEATURES = setOf(AT_MENTION_SUGGESTIONS, VOICE_ORB, ROW_SWIPE_UNDO, LIVE_THEMES)
private fun Set<RamblerFeature>.anyOf(vararg f: RamblerFeature) = f.any { it in this }

internal val ramblerSharedExtensionPatch = bytecodePatch(description = "Attach Rambler Enhancements runtime extension and wire dynamically fingerprinted bindings.") {
    compatibleWith(COMPATIBILITY_GBOARD); extendWith("extensions/rambler-enhancements.rve"); execute { }
    finalize {
        val state = RamblerPatchStateStore.take(this) ?: return@finalize; val selected = state.selectedFeatures.ifEmpty { return@finalize }
        fun ensureAgentic() = state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this).also { state.agenticTargets = it }
        if (needsFlagHook(selected)) {
            installConflictFreeFlagHook(state.flagTargets ?: RamblerDynamicResolver.resolveFlagTargets(this).also { state.flagTargets = it })
            (state.nativeVoiceToolbarRamblerFixTargets ?: RamblerDynamicResolver.resolveNativeVoiceToolbarRamblerFixTargets(this)?.also { state.nativeVoiceToolbarRamblerFixTargets = it })?.let(::installNativeVoiceToolbarRamblerFixHook)
            (state.voiceToolbarParityTargets ?: RamblerDynamicResolver.resolveVoiceToolbarParityTargets(this)?.also { state.voiceToolbarParityTargets = it })?.let { installVoiceToolbarLaunchParityHook(it); installWidgetRamblerIdleRestoreHook(it) }
        }
        if (needsHiddenFlagOverrideTargets(selected)) { state.hiddenFlagOverrideResolutionAttempted = true; if (state.hiddenFlagOverrideTargets == null) state.hiddenFlagOverrideTargets = RamblerDynamicResolver.resolveHiddenFlagOverrideTargets(this, state.flagTargets) }
        if (selected.anyOf(PERSONAL_DICTIONARY, CONTACT_NAMES, CURSOR_EDITING, APP_CONTEXT, PRODUCTIVITY_TOOLS, VOICE_ORB) && !state.agenticCtorHooked) { installAgenticCtorStartupHook(ensureAgentic()); state.agenticCtorHooked = true }
        if (PERSONAL_DICTIONARY in selected && state.museStatsTargets == null) state.museStatsTargets = RamblerDynamicResolver.resolveMuseStatsTargets(this, ensureAgentic().contextConstructor)
        if (selected.anyOf(CUSTOM_INSTRUCTIONS, PERSONAL_DICTIONARY, CURSOR_EDITING, APP_CONTEXT, PRODUCTIVITY_TOOLS, VOICE_ORB) && state.prefsTargets == null) state.prefsTargets = RamblerDynamicResolver.resolvePrefsTargets(this, ensureAgentic().extensionClass)
        if (needsWaveformAudioFeedHooks(selected)) installWaveformAudioFeedHooks(state.waveformTargets ?: RamblerDynamicResolver.resolveWaveformTargets(this).also { state.waveformTargets = it })
        if (needsSessionBundleHook(selected)) installPerAppCustomInstructionHook(RamblerDynamicResolver.resolveSessionBundleTargets(ensureAgentic().extensionClass).also { state.sessionBundleTargets = it })
        if (needsActivateHook(selected)) installExtensionActivateHook(RamblerDynamicResolver.resolveActivateHookTargets(ensureAgentic().extensionClass).also { state.activateHookTargets = it })
        if (selected.anyOf(PRODUCTIVITY_TOOLS, BANGLA_PHONETIC)) {
            val spacing = state.appendSpacingTargets ?: RamblerDynamicResolver.resolveAppendSpacingTargets(this, ensureAgentic().extensionClass).also { state.appendSpacingTargets = it }
            installCommitPipelineHook(RamblerDynamicResolver.resolveCommitPipelineTargets(this, spacing).also { state.commitPipelineTargets = it })
        }
        if (PRODUCTIVITY_TOOLS in selected || needsVoiceStartKeyboardSyncHook(selected)) {
            val lifecycle = RamblerDynamicResolver.resolveVoiceLifecycleTargets(this, ensureAgentic().extensionClass).also { state.voiceLifecycleTargets = it }
            if (PRODUCTIVITY_TOOLS in selected) installVoiceLifecycleStatsHooks(lifecycle) else installVoiceStartKeyboardSyncHook(lifecycle)
        }
        installExplicitPreferenceLaunchHook(RamblerDynamicResolver.resolvePreferenceLaunchTargets(this).also { state.prefLaunchTargets = it })
        if (needsAccessPointHooks(selected)) {
            RamblerDynamicResolver.resolveAccessPointTargets(this)?.let { state.accessPointTargets = it; installToolbarAccessPointHooks(it) }
            (state.agenticTargets ?: runCatching { RamblerDynamicResolver.resolveAgenticExtension(this) }.getOrNull()?.also { state.agenticTargets = it })?.let { ag ->
                val sp = state.spacebarTriggerTargets ?: RamblerDynamicResolver.resolveSpacebarTriggerTargets(this, ag.extensionClass)?.also { state.spacebarTriggerTargets = it }
                installAgenticExtensionCaptureHook(ag); if (needsProductivityAccessPointAndSpacebarHooks(selected) && sp != null) installSpacebarTriggerHooks(ag, sp)
            }
        }
        if (VOICE_ORB in selected) {
            val vo = state.voiceOrbTargets ?: RamblerDynamicResolver.resolveVoiceOrbTargets(this).also { state.voiceOrbTargets = it }
            installVoiceOrbComputeInsetsHook(vo.computeInsetsMethod); vo.configurationChangedMethod?.let(::installVoiceOrbConfigurationChangedHook); vo.accessPointsPanelMeasureMethod?.let(::installAccessPointsPanelCompactHook)
            if (vo.ramblerUiModeSelectMethod != null && vo.ramblerUiVkAreaEnumType != null && vo.ramblerUiVkAreaEnumField != null) installFloatingBottomBarSuppressionHook(vo.ramblerUiModeSelectMethod, vo.ramblerUiVkAreaEnumType, vo.ramblerUiVkAreaEnumField)
        }
        if (AT_MENTION_SUGGESTIONS in selected) state.nativeAtMentionTargets = installAtMentionLifecycleHooks(this)
        val softKeyboardDef = RamblerDynamicResolver.dexIndex(this).byType[TYPE_SOFT_KEYBOARD_VIEW]
        if (softKeyboardDef != null) { installRowSwipeTouchHook(mutableClassDefBy(softKeyboardDef.type)); state.rowSwipeTouchHookInstalled = true }
        else if (ROW_SWIPE_UNDO in selected) failPatch("FAIL-CLOSED: SoftKeyboardView not found; cannot install Row Swipe Undo & Redo touch hook.")
        if (ROW_SWIPE_UNDO in selected) (state.undoExtensionTargets ?: RamblerDynamicResolver.resolveUndoExtensionTargets(this)?.also { state.undoExtensionTargets = it })?.let(::installRowSwipeUndoExtensionHook)
        if (selected.anyOf(VOICE_ORB, PRODUCTIVITY_TOOLS, BANGLA_PHONETIC, CUSTOM_INSTRUCTIONS, BANGLA_LITE_SCRIPT, RAMBLER_EXTRAS)) {
            (state.bluetoothAudioTargets ?: RamblerDynamicResolver.resolveBluetoothAudioTargets(this).also { state.bluetoothAudioTargets = it }).takeIf { it.hasAnyHook() }?.let(::installBluetoothAudioHooks)
        }
        if (selected.anyOf(PRODUCTIVITY_TOOLS, BANGLA_PHONETIC, ROW_SWIPE_UNDO, RAMBLER_EXTRAS)) {
            (state.perAppAutocorrectTargets ?: RamblerDynamicResolver.resolvePerAppAutocorrectTargets(this)?.also { state.perAppAutocorrectTargets = it })?.let { installPerAppAutocorrectHooks(it); state.perAppAutocorrectHookInstalled = true }
        }
        runCatching { state.agenticTargets ?: RamblerDynamicResolver.resolveAgenticExtension(this).also { state.agenticTargets = it } }.getOrNull()?.let { installAgenticExtensionCaptureHook(it) }
        installVoiceOrbInputViewLifecycleHooks(this, state.voiceOrbTargets)
        installOfflineVoiceAndTranslateHooks(this, state.offlineVoiceTargets ?: RamblerDynamicResolver.resolveOfflineVoiceTargets(this).also { state.offlineVoiceTargets = it })
        installXmlCacheGuardHook(this)
        rewriteDynamicConfigClinit(state)
    }
}

internal fun installAtMentionLifecycleHooks(context: BytecodePatchContext): NativeAtMentionTargets {
    val dex = RamblerDynamicResolver.dexIndex(context); var imeClassType: String? = null; var inputViewFieldName: String? = null
    for (cls in dex.classesByFieldType(TYPE_INPUT_VIEW)) {
        val field = cls.instanceFields.firstOrNull { it.type == TYPE_INPUT_VIEW } ?: continue
        if (cls.methods.any { it.matchesSig("onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), "V") } && cls.methods.any { it.matchesSig("onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), "V") } && cls.methods.any { it.matchesSig("onWindowHidden", emptyList(), "V") }) {
            if (imeClassType != null) failPatch("FAIL-CLOSED: Multiple InputMethodService classes own InputView field: $imeClassType and ${cls.type}")
            imeClassType = cls.type; inputViewFieldName = field.name
        }
    }
    val resolvedClass = imeClassType ?: failPatch("FAIL-CLOSED: Could not find InputMethodService class with $TYPE_INPUT_VIEW field")
    val imeClass = context.mutableClassDefBy(resolvedClass); installAtMentionLifecycleHooksOnClass(imeClass, "$resolvedClass->${inputViewFieldName!!}:$TYPE_INPUT_VIEW")

    val bundleMatches = dex.classesWithString("InputBundle.activate")
    val bundleDef = bundleMatches.singleOrNull() ?: failPatch(if (bundleMatches.size > 1) "FAIL-CLOSED: Multiple InputBundle classes found: ${bundleMatches[0].type} and ${bundleMatches[1].type}" else "FAIL-CLOSED: Could not locate Gboard InputBundle class for native @mention strip")
    val bundleType = bundleDef.type
    val textCandidatesMethod = bundleDef.methods.singleOrNull { m -> m.matchesSig(params = listOf("Z"), returnType = "V") && m.hasInstruction { it.isInvokeVirtual() && it.methodRefIf(params = emptyList(), returnType = "Z") != null } }
        ?: failPatch("FAIL-CLOSED: Could not find InputBundle.textCandidatesUpdated(Z)V on $bundleType")
    val tcInsns = textCandidatesMethod.insns
    val bundleWrapperFieldRef = tcInsns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IGET_OBJECT, bundleType) } ?: failPatch("FAIL-CLOSED: Could not resolve KeyboardWrapper field in $bundleType->${textCandidatesMethod.name}")
    val wrapperType = bundleWrapperFieldRef.type
    val wrapperControllerFieldRef = tcInsns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IGET_OBJECT, wrapperType) } ?: failPatch("FAIL-CLOSED: Could not resolve candidate controller field on $wrapperType")
    val wrapperActiveMethodRef = tcInsns.firstNotNullOfOrNull { if (it.isInvokeVirtual()) it.methodRefIf(wrapperType, params = emptyList(), returnType = "Z") else null }
    val controllerType = wrapperControllerFieldRef.type; val controllerDef = dex.byType[controllerType] ?: failPatch("FAIL-CLOSED: Missing candidate controller class $controllerType")
    val appendMethod = controllerDef.methods.singleOrNull { m -> val p = m.paramTypeList; m.returnType == "V" && p.size == 3 && p[0] == "Ljava/util/List;" && p[1].startsWith("L") && p[2] == "Z" } ?: failPatch("FAIL-CLOSED: Could not find appendTextCandidates(List, Candidate, Z)V on $controllerType")
    val candidateType = appendMethod.parameterTypes[1].toString(); val candidateDef = dex.byType[candidateType] ?: failPatch("FAIL-CLOSED: Missing Candidate class $candidateType")
    val builderType = candidateDef.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString().startsWith("L") }?.parameterTypes?.single()?.toString() ?: failPatch("FAIL-CLOSED: Could not find Candidate(Builder) constructor on $candidateType")
    val builderDef = dex.byType[builderType] ?: failPatch("FAIL-CLOSED: Missing Candidate.Builder class $builderType")
    val builderCopyMethod = builderDef.methods.singleOrNull { it.matchesSig(params = listOf(candidateType), returnType = "V") } ?: failPatch("FAIL-CLOSED: Could not find Builder.copyFrom($candidateType)V on $builderType")

    val bundleHolders = linkedSetOf<ClassDef>().apply {
        val q = ArrayDeque<Pair<ClassDef, Int>>(); dex.classesByFieldType(bundleType).filter { c -> c.instanceFields.any { it.type == bundleType } }.forEach { q.add(it to 0) }
        while (q.isNotEmpty()) { val (c, depth) = q.removeFirst(); if (add(c) && depth < 4) dex.classesBySuperclass(c.type).forEach { q.add(it to (depth + 1)) } }
    }
    val delegateMatches = ArrayList<Pair<ClassDef, Method>>(2); val appendMatches = ArrayList<Pair<ClassDef, Method>>(2)
    for (cls in bundleHolders) for (m in cls.methods) {
        val p = m.paramTypeList
        if (m.returnType == "V" && p.size == 2 && p[0] == "I" && p[1] == "Z" && m.hasInstruction { it.isInvokeInterface() && it.methodRefIf(params = listOf("I", "Z"), returnType = "V") != null }) delegateMatches += cls to m
        if (m.returnType == "V" && p.size == 3 && p[0] == "Ljava/util/List;" && p[1] == candidateType && p[2] == "Z" && m.hasInstruction { (it.isInvokeInterface() || it.isInvokeVirtual()) && it.methodRefIf(controllerType, appendMethod.name, p, "V") != null }) appendMatches += cls to m
    }
    val (delegateClassDef, requestCandidatesMethod) = delegateMatches.singleOrNull() ?: failPatch("FAIL-CLOSED: Expected 1 IKeyboardDelegate.requestCandidates(IZ)V referencing $bundleType, found ${delegateMatches.size}")
    val (appendDelegateClassDef, imeDelegateAppendMethod) = appendMatches.singleOrNull() ?: failPatch("FAIL-CLOSED: Expected 1 IImeDelegate.appendTextCandidates(List, $candidateType, Z)V referencing $bundleType, found ${appendMatches.size}")

    val changeStateMethod = appendDelegateClassDef.methods.singleOrNull { it.matchesSig(params = listOf("J", "Z"), returnType = "V") } ?: failPatch("FAIL-CLOSED: Could not find changeState(JZ)V on ${appendDelegateClassDef.type}")
    val gdInsns = changeStateMethod.insns; val wrapperFieldCandidates = gdInsns.mapNotNull { it.fieldRefIf(Opcode.IGET_OBJECT, wrapperType) }
    val keyboardChangeStateRef = gdInsns.firstNotNullOfOrNull { insn -> if (insn.isInvokeInterface() || insn.isInvokeVirtual()) insn.methodRefIf(params = listOf("J", "Z"), returnType = "V")?.takeIf { r -> wrapperFieldCandidates.any { it.type == r.definingClass } } else null }
        ?: failPatch("FAIL-CLOSED: Could not resolve Keyboard.changeState(JZ)V call in ${appendDelegateClassDef.type}->${changeStateMethod.name}")
    val wrapperKeyboardFieldRef = wrapperFieldCandidates.first { it.type == keyboardChangeStateRef.definingClass }
    val keyboardDef = dex.byType[wrapperKeyboardFieldRef.type] ?: failPatch("FAIL-CLOSED: Missing Keyboard class ${wrapperKeyboardFieldRef.type}")
    val keyboardGetStatesMethod = keyboardDef.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = "J") } ?: failPatch("FAIL-CLOSED: Could not resolve Keyboard.getStates()J on ${keyboardDef.type}")
    val keyboardHasStateRef = gdInsns.firstNotNullOfOrNull { insn -> if (insn.isInvokeInterface() || insn.isInvokeVirtual()) insn.methodRefIf(wrapperKeyboardFieldRef.type, params = listOf("J"), returnType = "Z") else null }
        ?: failPatch("FAIL-CLOSED: Could not resolve Keyboard.hasState(J)Z call in ${appendDelegateClassDef.type}->${changeStateMethod.name}")
    val activeBundleMethod = imeClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = bundleType) } ?: failPatch("FAIL-CLOSED: Could not find getActiveInputBundle()$bundleType on ${imeClass.type}")
    val handleEventMethod = imeClass.methods.singleOrNull { m ->
        m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString().startsWith("L") && (m.implementation?.instructions?.size ?: 0) > 100 &&
            dex.byType[m.parameterTypes[0].toString()]?.instanceFields?.any { it.name == "b" && it.type.startsWith("[L") } == true
    } ?: failPatch("FAIL-CLOSED: Could not find handleEvent(Event)Z on ${imeClass.type}")

    installNativeTextCandidatesUpdatedHook(context.mutableMethod(bundleType, textCandidatesMethod))
    installNativeRequestCandidatesHook(context.mutableMethod(delegateClassDef.type, requestCandidatesMethod))
    installNativeAppendCandidatesHook(context.mutableMethod(appendDelegateClassDef.type, imeDelegateAppendMethod))
    installNativeHandleEventHook(handleEventMethod)
    return NativeAtMentionTargets(
        activeBundleMethod.name, textCandidatesMethod.name, bundleWrapperFieldRef.name, wrapperControllerFieldRef.name, wrapperActiveMethodRef?.name ?: "p",
        appendMethod.name, descriptorToJavaName(candidateType), descriptorToJavaName(builderType), builderCopyMethod.name,
        wrapperKeyboardFieldRef.name, keyboardGetStatesMethod.name, keyboardHasStateRef.name, keyboardChangeStateRef.name,
    )
}

internal fun installNativeTextCandidatesUpdatedHook(method: MutableMethod) {
    method.addEntryHookIfMissing(AT_MENTION_STRIP_RUNTIME_TYPE, "onTextCandidatesUpdated", "invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onTextCandidatesUpdated(Ljava/lang/Object;Z)Z\nmove-result p1", label = "textCandidatesUpdated")
}
internal fun installNativeRequestCandidatesHook(method: MutableMethod) {
    method.prependGuardedHookIfMissing("requestCandidates", "rambler_stock_request_candidates", "invoke-static {p0, p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->trySupplyNativeCandidatesFromDelegate(Ljava/lang/Object;I)Z\nmove-result v0\nif-eqz v0, :rambler_stock_request_candidates\nreturn-void", minRegs = 4, maxRegs = 16, guardRefSubstr = "RamblerAtMentionStripRuntime;->trySupplyNativeCandidatesFromDelegate")
}
internal fun installNativeAppendCandidatesHook(method: MutableMethod) {
    method.prependGuardedHookIfMissing("appendTextCandidates", "rambler_stock_append_candidates", "invoke-static/range {p0 .. p3}, $AT_MENTION_STRIP_RUNTIME_TYPE->onNativeAppendTextCandidates(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;Z)Z\nmove-result v0\nif-eqz v0, :rambler_stock_append_candidates\nreturn-void", minRegs = 5, maxRegs = 16, guardRefSubstr = "RamblerAtMentionStripRuntime;->onNativeAppendTextCandidates")
}
internal fun installNativeHandleEventHook(method: MutableMethod) {
    method.prependGuardedHookIfMissing("handleEvent", "rambler_stock_handle_event", "invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->tryHandleNativeCandidateEvent(Ljava/lang/Object;Ljava/lang/Object;)Z\nmove-result v0\nif-eqz v0, :rambler_stock_handle_event\nconst/4 v0, 0x1\nreturn v0", minRegs = 3, guardRefSubstr = "RamblerAtMentionStripRuntime;->tryHandleNativeCandidateEvent")
}
internal fun findLeadingInvokeInsertIndex(instructions: List<Instruction>, skipStatic: Boolean, skipDirect: Boolean): Int {
    var insertAt = 0
    while (insertAt < instructions.size && ((skipStatic && instructions[insertAt].isInvokeStatic()) || (skipDirect && instructions[insertAt].isInvokeDirect()))) { insertAt++; if (insertAt < instructions.size && instructions[insertAt].isMoveResult()) insertAt++ }
    return insertAt
}
internal fun installVoiceOrbInputViewLifecycleHooks(context: BytecodePatchContext, voiceOrbTargets: VoiceOrbTargets? = null) {
    installVoiceOrbInputViewLifecycleHooks({ block -> RamblerDynamicResolver.dexIndex(context).classesByFieldType(TYPE_INPUT_VIEW).forEach(block) }, context::mutableClassDefBy, voiceOrbTargets)
}
internal fun installVoiceOrbInputViewLifecycleHooks(forEachClass: ((ClassDef) -> Unit) -> Unit, mutableClassDefBy: (String) -> MutableClass, voiceOrbTargets: VoiceOrbTargets? = null) {
    fun Method.isOnStartInputView() = matchesSig("onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), "V")
    val resolved = linkedMapOf<String, MutableClass>()
    voiceOrbTargets?.computeInsetsMethod?.definingClass?.let { type -> mutableClassDefBy(type).takeIf { c -> c.methods.any(Method::isOnStartInputView) }?.let { resolved[it.type] = it } }
    forEachClass { cls -> if (cls.instanceFields.any { it.type == TYPE_INPUT_VIEW } && cls.methods.any(Method::isOnStartInputView)) resolved.putIfAbsent(cls.type, mutableClassDefBy(cls.type)) }
    if (resolved.isEmpty()) failPatch("FAIL-CLOSED: Could not find InputMethodService class with onStartInputView")
    resolved.values.forEach(::installInputViewLifecycleHooksOnClass)
}
private fun MutableClass.installDirectImeHelperHook(targetMethod: MutableMethod, helperName: String, helperParamTypes: List<String>, helperRegisters: Int, invokeArgs: String, helperBody: String) {
    val insns = targetMethod.implementation?.instructions ?: return
    val helperRef = "$type->$helperName(${helperParamTypes.joinToString("")})V"
    addHelperMethodIfMissing(helperName, helperParamTypes, "V", AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, helperRegisters, helperBody)
    if (targetMethod.hasMethodDescriptor(helperRef)) return
    if ((targetMethod.implementation?.registerCount ?: 8) > 16) failPatch("FAIL-CLOSED: Unexpected registerCount > 16 in $type->${targetMethod.name}")
    targetMethod.addInstructions(findLeadingInvokeInsertIndex(insns, skipStatic = false, skipDirect = true), "invoke-direct $invokeArgs, $helperRef")
}
internal fun installInputViewLifecycleHooksOnClass(imeClass: MutableClass) {
    val onStart = imeClass.methods.single { it.matchesSig("onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), "V") }; val startInsns = onStart.requireImpl("onStartInputView").instructions
    if (!onStart.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onInputViewStarted")) onStart.addInstructions(findLeadingInvokeInsertIndex(startInsns, true, false), "invoke-static/range {p0 .. p1}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewStarted(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V")
    imeClass.methods.firstOrNull { it.matchesSig("onWindowHidden", emptyList(), "V") }?.takeIf { it.implementation != null && !it.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onInputWindowHidden") }?.addInstructions(0, "invoke-static {}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputWindowHidden()V")
    imeClass.methods.firstOrNull { it.matchesSig("onFinishInputView", listOf("Z"), "V") }?.let { m -> val ins = m.implementation?.instructions ?: return@let; if (!m.hasMethodRefContaining("RamblerAtMentionStripRuntime;->onInputViewFinished")) m.addInstructions(findLeadingInvokeInsertIndex(ins, true, false), "invoke-static/range {p0 .. p0}, $AT_MENTION_STRIP_RUNTIME_TYPE->onInputViewFinished(Ljava/lang/Object;)V") }
    imeClass.methods.firstOrNull { it.matchesSig("onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), "V") }?.let { imeClass.installDirectImeHelperHook(it, "ramblerBanglaVoiceOrbSelection", listOf("I", "I"), 3, "{p0, p3, p4}", "invoke-static {p0, p1, p2}, $VOICE_ORB_RUNTIME_TYPE->onSelectionUpdated(Ljava/lang/Object;II)V\nreturn-void") }
    imeClass.methods.firstOrNull { it.matchesSig("onViewClicked", listOf("Z"), "V") }?.let { imeClass.installDirectImeHelperHook(it, "ramblerBanglaVoiceOrbViewClicked", listOf("Z"), 2, "{p0, p1}", "invoke-static {p0, p1}, $VOICE_ORB_RUNTIME_TYPE->onEditorViewClicked(Ljava/lang/Object;Z)V\nreturn-void") }
    imeClass.methods.firstOrNull { it.matchesSig("onShowInputRequested", listOf("I", "Z"), "Z") }?.let { imeClass.installDirectImeHelperHook(it, "ramblerBanglaVoiceOrbShowRequested", listOf("Z"), 2, "{p0, p2}", "invoke-static {p0, p1}, $VOICE_ORB_RUNTIME_TYPE->onShowInputRequested(Ljava/lang/Object;Z)V\nreturn-void") }
    imeClass.methods.firstOrNull { it.matchesSig("onCurrentInputMethodSubtypeChanged", listOf("Landroid/view/inputmethod/InputMethodSubtype;"), "V") }?.let { m ->
        val ins = m.implementation?.instructions ?: return@let
        if (!m.hasMethodRefContaining("RamblerVoiceOrbLanguageBridge;->onGboardSubtypeChanged")) {
            val idx = findLeadingInvokeInsertIndex(ins, skipStatic = true, skipDirect = true)
            m.addInstructions(idx, "invoke-static/range {p0 .. p1}, $VOICE_ORB_LANGUAGE_BRIDGE_TYPE->onGboardSubtypeChanged(Ljava/lang/Object;Landroid/view/inputmethod/InputMethodSubtype;)V")
        }
    }
}
internal fun installAtMentionLifecycleHooksOnClass(imeClass: MutableClass, inputViewFieldRef: String) {
    installInputViewLifecycleHooksOnClass(imeClass); val onUpdate = imeClass.methods.single { it.matchesSig("onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), "V") }.also { it.requireImpl("onUpdateSelection") }
    imeClass.installDirectImeHelperHook(onUpdate, "ramblerBanglaAtMentionSelection", listOf("I", "I"), 4, "{p0, p3, p4}", "iget-object v0, p0, $inputViewFieldRef\ninvoke-static {p0, v0, p1, p2}, $AT_MENTION_STRIP_RUNTIME_TYPE->onSelectionUpdated(Ljava/lang/Object;Landroid/view/View;II)V\nreturn-void")
}
internal fun installExtensionActivateHook(targets: ActivateHookTargets) { targets.activateMethod.addInstructions(0, "invoke-static/range {p0 .. p1}, $TEXT_PIPELINE_TYPE->onExtensionActivate(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V") }
internal fun installCommitPipelineHook(targets: CommitPipelineTargets) {
    targets.targetMethod.addInstructions(targets.insertIndex, "invoke-static {v${targets.pcnRegister}, v${targets.textRegister}}, $TEXT_PIPELINE_TYPE->processCommitText(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v${targets.textRegister}")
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

internal fun installWaveformAudioFeedHooks(targets: WaveformTargets) {
    val speechImpl = targets.speechLevelMethod.requireRegs("Rambler speech-level method", min = 3)
    targets.speechLevelMethod.addEntryHookIfMissing(WAVEFORM_RUNTIME_TYPE, "onSpeechLevel", invokeStaticAuto(speechImpl.registerCount, "p0, p1, p2", "p0 .. p2", "$WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V"))
    targets.legacyStartMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onSessionStart", "invoke-static {}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onSessionStart()V")
    targets.legacyLevelMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onListeningLevel", "invoke-static/range {p0 .. p1}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onListeningLevel(Ljava/lang/Object;I)V")
    targets.legacyProcessingMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onProcessing", "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onProcessing(Ljava/lang/Object;)V")
    targets.legacyDoneMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop", "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V")
    installLegacyWaveformCloseHook(targets)
    installStandardVoiceWaveformHooks(targets)
}
internal fun installStandardVoiceWaveformHooks(targets: WaveformTargets) {
    targets.standardVoiceStartMethod?.addEntryHookIfMissing(STANDARD_WAVEFORM_HOST_TYPE, "onStandardVoiceStart", "invoke-static/range {p1 .. p1}, $STANDARD_WAVEFORM_HOST_TYPE->onStandardVoiceStart(Landroid/content/Context;)V", minRegs = 2, label = "StandardVoice.start")
    targets.standardVoiceLevelMethod?.addEntryHookIfMissing(STANDARD_WAVEFORM_HOST_TYPE, "onStandardSpeechLevel", "invoke-static/range {p1 .. p1}, $STANDARD_WAVEFORM_HOST_TYPE->onStandardSpeechLevel(I)V", minRegs = 2, label = "StandardVoice.level")
    targets.standardVoiceStopMethod?.addEntryHookIfMissing(STANDARD_WAVEFORM_HOST_TYPE, "onStandardVoiceStop", "invoke-static {}, $STANDARD_WAVEFORM_HOST_TYPE->onStandardVoiceStop()V", minRegs = 1, label = "StandardVoice.stop")
    targets.standardVoiceDestroyMethod?.addEntryHookIfMissing(STANDARD_WAVEFORM_HOST_TYPE, "onStandardVoiceStop", "invoke-static {}, $STANDARD_WAVEFORM_HOST_TYPE->onStandardVoiceStop()V", minRegs = 1, label = "StandardVoice.destroy")
}
internal fun installVoiceOrbComputeInsetsHook(computeInsetsMethod: MutableMethod) {
    computeInsetsMethod.requireRegs("onComputeInsets", min = 2)
    if (!computeInsetsMethod.hasMethodCall(VOICE_ORB_RUNTIME_TYPE, "adjustComputeInsets")) {
        computeInsetsMethod.replaceReturnVoidsWithHook("invoke-static/range {p0 .. p1}, $VOICE_ORB_RUNTIME_TYPE->adjustComputeInsets(Ljava/lang/Object;Landroid/inputmethodservice/InputMethodService\$Insets;)V", "onComputeInsets (${computeInsetsMethod.definingClass}->${computeInsetsMethod.name}) has no return-void")
    }
}
internal fun installVoiceOrbConfigurationChangedHook(configChangedMethod: MutableMethod) {
    configChangedMethod.addEntryHookIfMissing(VOICE_ORB_RUNTIME_TYPE, "onConfigurationChanged", "invoke-static/range {p0 .. p1}, $VOICE_ORB_RUNTIME_TYPE->onConfigurationChanged(Ljava/lang/Object;Landroid/content/res/Configuration;)V", minRegs = 2, label = "onConfigurationChanged")
}
internal fun installFloatingBottomBarSuppressionHook(modeSelectMethod: MutableMethod, vkAreaEnumType: String, vkAreaEnumField: String) {
    if (!modeSelectMethod.isStatic || modeSelectMethod.parameterTypes.isNotEmpty()) failPatch("DefaultRamblerUiManager mode selector must be static 0-arg for safe v0 scratch usage: ${modeSelectMethod.definingClass}->${modeSelectMethod.name}")
    modeSelectMethod.prependGuardedHookIfMissing("DefaultRamblerUiManager mode selector", "rambler_stock_ui_area", "invoke-static {}, $VOICE_ORB_RUNTIME_TYPE->isFloatingModeActive()Z\nmove-result v0\nif-eqz v0, :rambler_stock_ui_area\nsget-object v0, $vkAreaEnumType->$vkAreaEnumField:$vkAreaEnumType\nreturn-object v0", minRegs = 1, guardRefSubstr = "$VOICE_ORB_RUNTIME_TYPE->isFloatingModeActive")
}
internal fun installAccessPointsPanelCompactHook(onMeasureMethod: MutableMethod) {
    onMeasureMethod.addEntryHookIfMissing(VOICE_ORB_RUNTIME_TYPE, "compactLegacyAccessPointsPanel", "invoke-static/range {p0 .. p0}, $VOICE_ORB_RUNTIME_TYPE->compactLegacyAccessPointsPanel(Landroid/view/ViewGroup;)V", minRegs = 3, label = "AccessPointsPanel.onMeasure")
}
internal fun installNativeVoiceToolbarRamblerFixHook(targets: NativeVoiceToolbarRamblerFixTargets) {
    val method = targets.listenerMethod; val insns = method.requireImpl("VoiceKeyboardFacilitator listener method").instructions
    if (targets.insertIndex < 0 || targets.insertIndex >= targets.skipTargetIndex || targets.skipTargetIndex >= insns.size) failPatch("Invalid Native Voice Toolbar Rambler fix indices: insert=${targets.insertIndex}, skip=${targets.skipTargetIndex}, size=${insns.size}")
    val startedReg = targets.startedRegister; val curReg = targets.currentModeRegister; val facReg = targets.facilitatorRegister; val voiceReg = targets.voiceEnumRegister
    if (listOf(startedReg, curReg, facReg, voiceReg).any { it !in 0..15 }) failPatch("Native Voice Toolbar Rambler fix registers must be 4-bit (<16): started=v$startedReg, cur=v$curReg, fac=v$facReg, voice=v$voiceReg")
    if (startedReg == curReg || startedReg == facReg || startedReg == voiceReg) failPatch("Native Voice Toolbar Rambler fix scratch register v$startedReg collides with live registers (cur=v$curReg, fac=v$facReg, voice=v$voiceReg)")
    if (insns.take(targets.skipTargetIndex).any { it.fieldRefIf(Opcode.SGET_OBJECT, targets.modeEnumType, targets.modeEnumType, targets.ramblerEnumField) != null }) return
    method.addInstructionsWithLabels(
        targets.insertIndex,
        "sget-object v$startedReg, ${targets.modeEnumType}->${targets.ramblerEnumField}:${targets.modeEnumType}\nif-ne v$curReg, v$startedReg, :not_rambler_transition\niput-object v$curReg, v$facReg, ${targets.facilitatorType}->${targets.facilitatorModeField}:${targets.modeEnumType}\ngoto/16 :rambler_continue",
        ExternalLabel("not_rambler_transition", method.getInstruction(targets.insertIndex)), ExternalLabel("rambler_continue", method.getInstruction(targets.skipTargetIndex)),
    )
}
internal fun installVoiceToolbarLaunchParityHook(targets: VoiceToolbarParityTargets) {
    val method = targets.launchVoiceMethod; val insns = method.requireImpl("VoiceImeUtils launch method").instructions
    if (targets.launchConstIndex < 0 || targets.launchEventMoveResultIndex <= targets.launchConstIndex || targets.launchEventMoveResultIndex >= insns.size) failPatch("Invalid Voice Toolbar launch parity indices: const=${targets.launchConstIndex}, eventMove=${targets.launchEventMoveResultIndex}, size=${insns.size}")
    val keyReg = targets.launchKeyCodeRegister; val eventReg = targets.launchEventRegister
    if (keyReg !in 0..255 || eventReg !in 0..65535) failPatch("Voice Toolbar launch parity registers out of range: keyReg=v$keyReg, eventReg=v$eventReg")
    if (method.hasMethodCall(VOICE_TOOLBAR_RUNTIME_TYPE, "resolveLaunchVoiceKeyCode")) return
    method.addInstructions(targets.launchEventMoveResultIndex + 1, invokeStaticSingle("v$eventReg", eventReg, "$VOICE_TOOLBAR_RUNTIME_TYPE->prepareLaunchEventForRamblerIfNeeded(Ljava/lang/Object;)V"))
    method.addInstructions(targets.launchConstIndex + 1, "${invokeStaticSingle("v$keyReg", keyReg, "$VOICE_TOOLBAR_RUNTIME_TYPE->resolveLaunchVoiceKeyCode(I)I")}\nmove-result v$keyReg")
}
internal fun installWidgetRamblerIdleRestoreHook(targets: VoiceToolbarParityTargets) {
    val method = targets.widgetRamblerIdleMethod ?: return
    val baseType = targets.widgetBaseControllerType ?: failPatch("Missing widgetBaseControllerType for widget Rambler idle hook")
    val stateField = targets.widgetBaseStateField ?: failPatch("Missing widgetBaseStateField for widget Rambler idle hook")
    val stateType = targets.widgetBaseStateType ?: failPatch("Missing widgetBaseStateType for widget Rambler idle hook")
    val impl = method.requireImpl("Widget Rambler idle method"); if (method.hasMethodCall(VOICE_TOOLBAR_RUNTIME_TYPE, "capturePreIdleWidgetState")) return
    val thisReg = impl.registerCount - 1; if (thisReg !in 1..15) failPatch("Widget Rambler idle method register layout unsupported (registerCount=${impl.registerCount}, thisReg=v$thisReg)")
    method.replaceReturnVoidsWithHook("invoke-static {}, $VOICE_TOOLBAR_RUNTIME_TYPE->restoreVoiceToolbarAfterRamblerIdle()V", "Widget Rambler idle method has no return-void instruction")
    method.addInstructions(0, "iget-object v0, v$thisReg, $baseType->$stateField:$stateType\ninvoke-static {v0}, $VOICE_TOOLBAR_RUNTIME_TYPE->capturePreIdleWidgetState(Ljava/lang/Object;)V")
}
internal fun installLegacyWaveformCloseHook(targets: WaveformTargets) { installLegacyWaveformCloseHook(targets.legacyCloseMethod) }
internal fun installLegacyWaveformCloseHook(closeMethod: MutableMethod) { closeMethod.addEntryHookIfMissing(LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop", "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V") }

internal fun installVoiceLifecycleStatsHooks(targets: VoiceLifecycleTargets) {
    targets.onVoiceStartMethod.addInstructions(0, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStart()V\ninvoke-static/range {p0 .. p0}, $TEXT_PIPELINE_TYPE->onVoiceStart(Ljava/lang/Object;)V")
    targets.onListeningStopMethod.addInstructions(0, "invoke-static {}, $DICTATION_STATS_TYPE->onListeningStop()V")
    targets.onVoiceStopMethod?.let { m ->
        val size = m.implementation?.instructions?.size ?: return@let
        listOfNotNull(
            targets.onVoiceStopActiveStringIndex?.takeIf { it + 1 <= size }?.let { (it + 1) to "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceStop()V" },
            targets.onVoiceStopAutoRetryStringIndex?.takeIf { it + 1 <= size }?.let { (it + 1) to "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorPendingRetry()V" },
        ).sortedByDescending { it.first }.forEach { (idx, smali) -> m.addInstructions(idx, smali) }
    }
    targets.onVoiceErrorMethod?.let { m ->
        val size = m.implementation?.instructions?.size ?: return@let; val returnIndices = m.returnVoidIndices().ifEmpty { return@let }
        data class ErrorEdit(val index: Int, val replaceReturn: Boolean, val smali: String)
        val edits = buildList {
            add(ErrorEdit(0, false, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorBegin()V"))
            targets.onVoiceErrorInactiveStringIndex?.takeIf { it + 1 <= size }?.let { add(ErrorEdit(it + 1, false, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorInactive()V")) }
            targets.onVoiceErrorPendingRetryStringIndex?.takeIf { it + 1 <= size }?.let { add(ErrorEdit(it + 1, false, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorPendingRetry()V")) }
            returnIndices.forEach { add(ErrorEdit(it, true, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceErrorFinished()V")) }
        }
        for (edit in edits.sortedWith(compareByDescending<ErrorEdit> { it.index }.thenByDescending { it.replaceReturn })) {
            if (edit.replaceReturn) { m.replaceInstruction(edit.index, edit.smali); m.addInstructions(edit.index + 1, "return-void") } else m.addInstructions(edit.index, edit.smali)
        }
    }
    targets.abortVoiceSessionMethod?.let { m -> val idx = targets.abortVoiceSessionActiveStringIndex ?: return@let; if (idx + 1 <= (m.implementation?.instructions?.size ?: return@let)) m.addInstructions(idx + 1, "invoke-static {}, $DICTATION_STATS_TYPE->onVoiceAbort()V") }
    targets.voiceSoundManagerPlayMethod?.takeIf { (it.implementation?.registerCount ?: 0) >= 3 }?.addInstructions(0, "invoke-static {}, $DICTATION_SOUNDS_TYPE->shouldSuppressStockVoiceSound()Z\nmove-result v0\nif-eqz v0, :rambler_allow_stock_sound\nreturn-void\n:rambler_allow_stock_sound\nnop")
}
internal fun installVoiceStartKeyboardSyncHook(targets: VoiceLifecycleTargets) { targets.onVoiceStartMethod.addInstructions(0, "invoke-static/range {p0 .. p0}, $TEXT_PIPELINE_TYPE->onVoiceStart(Ljava/lang/Object;)V") }

internal fun installToolbarAccessPointHooks(targets: AccessPointTargets) {
    val orderMethod = targets.orderFactoryMethod; val orderImpl = orderMethod.requireImpl("AccessPoint order factory")
    if (!orderMethod.hasMethodRefContaining("RamblerToolbarAccessPoint;->includeOrderCatalog")) {
        val localRegs = orderImpl.registerCount - 5; check(localRegs >= 2) { "AccessPoint order factory needs >= 2 local registers, found $localRegs" }
        orderMethod.addInstructions(0, "move-object/from16 v0, p0\nmove-object/from16 v1, p3\ninvoke-static {v0, v1}, $TOOLBAR_ACCESS_POINT_TYPE->includeOrderCatalog(Landroid/content/Context;Ljava/lang/Object;)Ljava/lang/Object;\nmove-result-object v0\nmove-object/from16 p3, v0\ncheck-cast p3, ${targets.immutableSetType}")
    }
    val owner = targets.controllerOwnerClass; val ctor = targets.controllerConstructor
    if (owner.methods.any { it.name == "<init>" && it.parameterTypes.lastOrNull()?.toString() == TOOLBAR_ACCESS_POINT_TYPE }) return
    val origImpl = ctor.requireImpl("AccessPoint controller constructor"); check(ctor.returnVoidIndices().isNotEmpty()) { "AccessPoint controller constructor has no return-void" }
    val origParams = ctor.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }; val origParamTypes = origParams.map { it.type }
    check(origParamTypes.size == 2 && origParamTypes[0] == TYPE_CONTEXT) { "Unexpected AccessPoint controller constructor signature: $origParamTypes" }
    val p2IsWide = origParamTypes[1] == "J" || origParamTypes[1] == "D"
    val delegateCtor = ImmutableMethod(owner.type, "<init>", origParams + ImmutableMethodParameter(TOOLBAR_ACCESS_POINT_TYPE, emptySet(), null), "V", AccessFlags.PRIVATE.value or AccessFlags.CONSTRUCTOR.value, emptySet(), emptySet(), ImmutableMethodImplementation(origImpl.registerCount + 1, origImpl.instructions, origImpl.tryBlocks, origImpl.debugItems)).toMutable()
    val delegateArgs = if (p2IsWide) "{p0, p1, p2, p3, v0}" else "{p0, p1, p2, v0}"
    val wrapperCtor = ImmutableMethod(owner.type, "<init>", origParams, "V", ctor.accessFlags, ctor.annotations, ctor.hiddenApiRestrictions, MutableMethodImplementation(if (p2IsWide) 5 else 4)).toMutable()
    wrapperCtor.addInstructions(0, "const/4 v0, 0x0\ninvoke-direct $delegateArgs, ${owner.type}-><init>(${origParamTypes.joinToString("")}$TOOLBAR_ACCESS_POINT_TYPE)V\ninvoke-static/range {p0 .. p1}, $TOOLBAR_ACCESS_POINT_TYPE->afterControllerCreated(Ljava/lang/Object;Landroid/content/Context;)V\nreturn-void")
    owner.methods.remove(ctor); owner.methods.add(delegateCtor); owner.methods.add(wrapperCtor)
}

internal fun installPerAppCustomInstructionHook(targets: SessionBundleTargets) {
    for ((retIndex, bundleReg) in targets.returnIndicesAndRegisters.asReversed()) {
        targets.bundleMethod.replaceInstruction(retIndex, "invoke-static {v$bundleReg}, $CUSTOM_INSTR_RULES_TYPE->applyPerAppCustomInstruction(Landroid/os/Bundle;)V")
        targets.bundleMethod.addInstructions(retIndex + 1, "return-object v$bundleReg")
    }
    targets.bundleMethod.addInstructions(0, "invoke-static {p0}, $CUSTOM_INSTR_RULES_TYPE->captureSessionContext(Ljava/lang/Object;)V")
}
private fun installExplicitPreferenceLaunchHook(targets: PreferenceLaunchTargets) {
    targets.performClickMethod.prependGuardedHookIfMissing("Preference.performClick", "rambler_stock_pref_click", "invoke-static {p0}, $PREF_LAUNCHER_TYPE->maybeLaunch(Ljava/lang/Object;)Z\nmove-result v0\nif-eqz v0, :rambler_stock_pref_click\nreturn-void", minRegs = 2, maxRegs = 16, guardRefSubstr = "$PREF_LAUNCHER_TYPE->maybeLaunch")
}
private fun installConflictFreeFlagHook(targets: FlagTargets) {
    targets.recomputeMethod.addInstructions(targets.insertIndex, "invoke-static {p0, v${targets.resolvedValueRegister}}, $FLAG_RUNTIME_TYPE->applyResolvedFlag(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\nmove-result-object v${targets.resolvedValueRegister}")
}
internal fun installAgenticCtorStartupHook(targets: AgenticExtensionTargets) {
    val ctor = targets.contextConstructor; val impl = ctor.requireImpl("AgenticDictationExtension.<init>")
    val superInitIdx = impl.instructions.indexOfFirst { it.isInvokeDirect() && it.methodRefIf(targets.extensionClass.superclass, "<init>") != null }
    if (superInitIdx < 0) failPatch("AgenticDictationExtension.<init> is missing super.<init> call on ${targets.extensionClass.type}")
    val pIdx = targets.contextParamIndex
    ctor.addInstructions(superInitIdx + 1, invokeStaticSingle("p$pIdx", maxOf(impl.registerCount - 1 - ctor.paramWordCount + pIdx, pIdx), "$CONTACTS_RUNTIME_TYPE->onRamblerStart(Landroid/content/Context;)V"))
}
internal fun installAgenticExtensionCaptureHook(agenticTargets: AgenticExtensionTargets) {
    val ctor = agenticTargets.contextConstructor; val ctorImpl = ctor.requireImpl("AgenticDictationExtension.<init>")
    if (!ctor.hasMethodCall(SPACEBAR_TRIGGER_TYPE, "onAgenticExtensionCreated")) {
        ctor.replaceReturnVoidsWithHook(invokeStaticSingle("p0", ctorImpl.registerCount - 1 - ctor.paramWordCount, "$SPACEBAR_TRIGGER_TYPE->onAgenticExtensionCreated(Ljava/lang/Object;)V"), "AgenticDictationExtension.<init> has no return-void")
    }
}
internal fun installSpacebarTriggerHooks(agenticTargets: AgenticExtensionTargets, targets: SpacebarTriggerTargets) {
    installAgenticExtensionCaptureHook(agenticTargets)
    val consumeMethod = targets.consumeEventMethod; val consumeImpl = consumeMethod.requireImpl("LanguagePickerExtension.consumeEvent")
    if (!consumeMethod.hasMethodCall(SPACEBAR_TRIGGER_TYPE, "maybeHandleSpaceLongPress")) {
        val localRegs = consumeImpl.registerCount - 2; check(localRegs >= 1) { "LanguagePickerExtension.consumeEvent needs >= 1 local register, found $localRegs" }
        val invokeConsume = invokeStaticAuto(consumeImpl.registerCount, "p0, p1", "p0 .. p1", "$SPACEBAR_TRIGGER_TYPE->maybeHandleSpaceLongPress(Ljava/lang/Object;Ljava/lang/Object;)Z")
        consumeMethod.prependGuardedHook("LanguagePickerExtension.consumeEvent", "rambler_stock_lang_picker_event", "$invokeConsume\nmove-result v0\nif-eqz v0, :rambler_stock_lang_picker_event\nconst/4 v0, 0x1\nreturn v0")
    }
    val langPickerClass = targets.langPickerClass; val stockMethod = targets.initialStateMethod.also { it.requireImpl("LanguagePickerExtension.getInitialKeyboardState") }
    langPickerClass.wrapMethodWithHelper(stockMethod, "morpheRamblerStockInitialState", wrapperRegisters = 7, copyWrapperMetadata = false, withLabels = true,
        body = "invoke-direct {p0, p1, p2}, ${langPickerClass.type}->morpheRamblerStockInitialState(${stockMethod.paramTypeList.joinToString("")})J\nmove-result-wide v0\ninvoke-static {p0}, $SPACEBAR_TRIGGER_TYPE->shouldClearNoImePickerState(Ljava/lang/Object;)Z\nmove-result v2\nif-eqz v2, :rambler_keep_initial_state\nconst-wide v2, -0x10000000001L\nand-long/2addr v0, v2\n:rambler_keep_initial_state\nreturn-wide v0")
    targets.softKeyboardViewClass?.let { skv ->
        targets.softKeyboardDispatchTouchMethod?.let { dt ->
            skv.wrapMethodWithHelper(dt, "morpheRamblerStockDispatchTouch", wrapperRegisters = 3,
                body = "invoke-static {p1}, $SPACEBAR_TRIGGER_TYPE->onKeyboardTouchEvent(Landroid/view/MotionEvent;)V\ninvoke-direct {p0, p1}, ${skv.type}->morpheRamblerStockDispatchTouch(Landroid/view/MotionEvent;)Z\nmove-result v0\nreturn v0")
        }
    }
}

internal fun installBluetoothAudioHooks(targets: BluetoothAudioTargets) {
    targets.micStreamCtor?.let { micCtor ->
        if (targets.micStreamStartRecordingIndex >= 0 && targets.micStreamAudioRecordRegister >= 0 && !micCtor.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "configureAudioRecordBeforeStart")) {
            val r = targets.micStreamAudioRecordRegister
            micCtor.replaceInstruction(targets.micStreamStartRecordingIndex, "invoke-static/range {v$r .. v$r}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->configureAudioRecordBeforeStart(Landroid/media/AudioRecord;)V")
            micCtor.addInstructions(targets.micStreamStartRecordingIndex + 1, "invoke-virtual/range {v$r .. v$r}, Landroid/media/AudioRecord;->startRecording()V")
        }
    }
    targets.voiceInputUtilsClass?.let { cls ->
        targets.isBluetoothMicEnabledMethod?.let { m ->
            cls.wrapMethodWithHelper(m, "morpheRamblerStockUseBtMic", wrapperRegisters = 2, helperAccessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                body = "invoke-static {p0}, ${cls.type}->morpheRamblerStockUseBtMic(Landroid/content/Context;)Z\nmove-result v0\ninvoke-static {p0, v0}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->overrideUseBluetoothMic(Landroid/content/Context;Z)Z\nmove-result v0\nreturn v0")
        }
    }
    val focusClass = targets.audioFocusHandlerClass; val reqMethod = targets.requestFocusMethod; val stockReqHelper = "morpheRamblerStockRequestFocus"
    if (focusClass != null && reqMethod != null && reqMethod.implementation != null && focusClass.methods.none { it.name == stockReqHelper }) {
        if (targets.requestFocusTimeoutConstIndex >= 0 && targets.requestFocusTimeoutRegister >= 0 && !reqMethod.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "resolveScoTimeoutMs")) {
            val reg = targets.requestFocusTimeoutRegister
            reqMethod.addInstructions(targets.requestFocusTimeoutConstIndex + 1, "invoke-static/range {v$reg .. v${reg + 1}}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->resolveScoTimeoutMs(J)J\nmove-result-wide v$reg")
        }
        focusClass.wrapMethodWithHelper(reqMethod, stockReqHelper, wrapperRegisters = 3, body = "invoke-static {}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->onAudioFocusRequested()V\ninvoke-direct {p0, p1}, ${focusClass.type}->$stockReqHelper(Ljava/lang/Runnable;)Z\nmove-result v0\nreturn v0")
    }
    targets.releaseFocusMethod?.let { relMethod ->
        if (targets.releaseFocusClearCallIndex >= 0 && targets.releaseFocusAudioManagerRegister >= 0 && !relMethod.hasMethodCall(BLUETOOTH_AUDIO_RUNTIME_TYPE, "handleClearCommunicationDevice")) {
            val amReg = targets.releaseFocusAudioManagerRegister
            relMethod.replaceInstruction(targets.releaseFocusClearCallIndex, "invoke-static/range {v$amReg .. v$amReg}, $BLUETOOTH_AUDIO_RUNTIME_TYPE->handleClearCommunicationDevice(Landroid/media/AudioManager;)V")
        }
    }
}
internal fun installPerAppAutocorrectHooks(targets: PerAppAutocorrectTargets) {
    val latinImeClass = targets.latinImeClass; val stockMethod = targets.shouldAutoCorrectMethod; val stockHelper = "morpheRamblerStockShouldAutoCorrect"
    latinImeClass.wrapMethodWithHelper(stockMethod, stockHelper, wrapperRegisters = 4, withLabels = true,
        body = "invoke-static {p1}, $PER_APP_AUTOCORRECT_RUNTIME_TYPE->shouldDisableAutocorrect(Landroid/view/inputmethod/EditorInfo;)Z\nmove-result v0\nif-eqz v0, :rambler_stock_ac\nconst/4 v0, 0x0\nreturn v0\n:rambler_stock_ac\ninvoke-direct {p0, p1, p2}, ${latinImeClass.type}->$stockHelper(${stockMethod.paramTypeList.joinToString("")})${stockMethod.returnType}\nmove-result v0\nreturn v0")
}
private fun installVoiceEventInterceptHook(mutableClassDefBy: (String) -> MutableClass, evMethod: MutableMethod?, helper: String, stockLabel: String) {
    evMethod ?: return; val owner = mutableClassDefBy(evMethod.definingClass); val evType = evMethod.paramTypeList.single()
    owner.wrapMethodWithHelper(evMethod, helper, wrapperRegisters = 3, withLabels = true,
        body = "invoke-static {p1}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->maybeInterceptVoiceEvent(Ljava/lang/Object;)Z\nmove-result v0\nif-eqz v0, :$stockLabel\nconst/4 v0, 0x1\nreturn v0\n:$stockLabel\ninvoke-direct {p0, p1}, ${owner.type}->$helper($evType)Z\nmove-result v0\nreturn v0")
}
internal fun installOfflineVoiceAndTranslateHooks(context: BytecodePatchContext, targets: OfflineVoiceTargets) { installOfflineVoiceAndTranslateHooks(context::mutableClassDefBy, targets) }
internal fun installOfflineVoiceAndTranslateHooks(mutableClassDefBy: (String) -> MutableClass, targets: OfflineVoiceTargets) {
    targets.voiceSettingsInitMethod?.let { m ->
        val owner = mutableClassDefBy(m.definingClass); val h = "morpheRamblerStockVoiceSettingsInit"
        owner.wrapMethodWithHelper(m, h, wrapperRegisters = 2, body = "invoke-direct {p0}, ${owner.type}->$h()V\ninvoke-static {p0}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->afterInitializePreferences(Ljava/lang/Object;)V\nreturn-void")
    }
    installVoiceEventInterceptHook(mutableClassDefBy, targets.voiceInputEventMethod, "morpheRamblerStockOfflineVoiceEvent", "rambler_stock_voice_ev")
    installVoiceEventInterceptHook(mutableClassDefBy, targets.agenticEventMethod, "morpheRamblerStockOfflineAgenticEvent", "rambler_stock_ag_ev")
    installVoiceEventInterceptHook(mutableClassDefBy, targets.ngaVoiceEventMethod, "morpheRamblerStockOfflineNgaVoiceEvent", "rambler_stock_nga_ev")
    installVoiceEventInterceptHook(mutableClassDefBy, targets.voiceImeExtensionEventMethod, "morpheRamblerStockOfflineVoiceExtEvent", "rambler_stock_vext_ev")
    val latinClass = targets.latinImeClass; val latinCommit = targets.latinVoiceCommitMethod
    if (latinClass != null && latinCommit != null) {
        latinClass.wrapMethodWithHelper(latinCommit, "morpheRamblerStockVoiceCommit", wrapperRegisters = 5, withLabels = true,
            body = "invoke-static/range {p0 .. p3}, $STANDARD_VOICE_RUNTIME_TYPE->beforeStandardLatinVoiceResult(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z\nmove-result v0\nif-eqz v0, :rambler_stock_voice_commit\nreturn-void\n:rambler_stock_voice_commit\ninvoke-direct/range {p0 .. p3}, ${latinClass.type}->morpheRamblerStockVoiceCommit(${latinCommit.paramTypeList.joinToString("")})V\ninvoke-static/range {p0 .. p3}, $VOICE_TRANSLATE_RUNTIME_TYPE->onStandardLatinVoiceResult(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V\nreturn-void")
    }
    targets.voiceImeUtilsGetSessionParamsMethod?.let { spMethod ->
        val owner = mutableClassDefBy(spMethod.definingClass); val helper = "morpheRamblerStockGetSessionParams"; val retType = spMethod.returnType
        owner.wrapMethodWithHelper(spMethod, helper, wrapperRegisters = 4, withLabels = false,
            body = "invoke-direct {p0, p1, p2}, ${owner.type}->$helper(${spMethod.paramTypeList.joinToString("")})$retType\nmove-result-object v0\ninvoke-static {v0, p1}, $STANDARD_VOICE_RUNTIME_TYPE->rewriteSessionParamsIfNeeded(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)Ljava/lang/Object;\nmove-result-object v0\ncheck-cast v0, $retType\nreturn-object v0")
    }
    targets.voiceInputManagerStopEventMethod?.let { stopMethod ->
        stopMethod.prependGuardedHookIfMissing("VoiceInputManagerWrapper.onStopEvent", "rambler_stock_vim_stop_ev",
            "invoke-static {p1}, $STANDARD_VOICE_RUNTIME_TYPE->shouldIgnoreStopEvent(Ljava/lang/Object;)Z\nmove-result v0\nif-eqz v0, :rambler_stock_vim_stop_ev\nreturn-void",
            minRegs = 3, guardRefSubstr = "$STANDARD_VOICE_RUNTIME_TYPE->shouldIgnoreStopEvent")
    }
    targets.voiceIconUpdateMethod?.let { iconMethod ->
        val impl = iconMethod.implementation; val ifEqzIndex = targets.voiceIconUpdateIfEqzIndex; val defReg = targets.voiceIconUpdateDefReg
        if (impl != null && ifEqzIndex in 0 until impl.instructions.size && !iconMethod.hasMethodCall(OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, "maybeRewriteVoiceAccessPoint")) {
            val p0Reg = impl.registerCount - 1 - iconMethod.paramWordCount
            if (p0Reg in 0..15 && defReg in 0..15 && defReg != p0Reg) {
                iconMethod.addInstructions(ifEqzIndex + 1, "invoke-static {p0, v$defReg}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->maybeRewriteVoiceAccessPoint(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\nmove-result-object v$defReg\ncheck-cast v$defReg, ${targets.voiceIconDescriptorType}")
                if (!iconMethod.hasMethodCall(OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, "captureVoiceIconModule")) iconMethod.addInstructions(0, "invoke-static/range {p0 .. p0}, $OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE->captureVoiceIconModule(Ljava/lang/Object;)V")
            }
        }
    }
}
internal fun installXmlCacheGuardHook(context: BytecodePatchContext) {
    installXmlCacheGuardHook(RamblerDynamicResolver.dexIndex(context).byType, context::mutableClassDefBy)
}
internal fun installXmlCacheGuardHook(classesByType: Map<String, ClassDef>, mutableClassDefBy: (String) -> MutableClass) {
    var appCls = classesByType["Lcom/google/android/apps/inputmethod/latin/HiltLatinApp;"]
        ?: classesByType.values.firstOrNull { cls ->
            (cls.type.endsWith("/LatinApp;") || cls.type.endsWith("/GboardApplication;")) &&
                generateSequence(cls) { c -> c.superclass?.let(classesByType::get) }
                    .any { it.superclass == "Landroid/app/Application;" }
        }
        ?: failPatch("FAIL-CLOSED: Could not locate Gboard Application class for XML cache guard")
    var cur: ClassDef? = appCls
    var target: ClassDef? = null
    val visited = hashSetOf<String>()
    while (cur != null && visited.add(cur.type)) {
        if (cur.methods.any { !it.isStatic && it.matchesSig("onCreate", emptyList(), "V") && it.implementation != null }) {
            target = cur
            break
        }
        cur = cur.superclass?.let(classesByType::get)
    }
    val owner = target?.let { mutableClassDefBy(it.type) }
        ?: failPatch("FAIL-CLOSED: Could not locate Application.onCreate()V in ${appCls.type} hierarchy for XML cache guard")
    val onCreate = owner.methods.single { !it.isStatic && it.matchesSig("onCreate", emptyList(), "V") && it.implementation != null }
    onCreate.addEntryHookIfMissing(
        XML_CACHE_GUARD_TYPE, "maybePurgeStaleCaches",
        "invoke-static/range {p0 .. p0}, $XML_CACHE_GUARD_TYPE->maybePurgeStaleCaches(Landroid/content/Context;)V",
        minRegs = 1, label = "Application.onCreate XML cache guard",
    )
}
internal fun installRowSwipeUndoHooks(targets: UndoExtensionTargets) { installRowSwipeUndoExtensionHook(targets); installRowSwipeTouchHook(targets.softKeyboardViewClass) }
internal fun installRowSwipeUndoExtensionHook(targets: UndoExtensionTargets) {
    val ctor = targets.undoExtensionCtor.also { it.requireImpl("UndoExtension.<init>") }
    if (ctor.hasMethodCall(ROW_SWIPE_UNDO_RUNTIME_TYPE, "onUndoExtensionCreated")) return
    for (retIdx in ctor.returnVoidIndices().ifEmpty { failPatch("UndoExtension.<init> has no return-void on ${targets.undoExtensionClass.type}") }.asReversed()) {
        ctor.addInstructions(retIdx, "invoke-static/range {p0 .. p0}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onUndoExtensionCreated(Ljava/lang/Object;)V")
    }
}
internal fun installRowSwipeTouchHook(softKeyboardClass: MutableClass) {
    val nextHelper = "morpheRamblerRowSwipeNextDispatchTouch"; if (softKeyboardClass.methods.any { it.name == nextHelper }) return
    val dispatchTouch = softKeyboardClass.singleMethodOrFail("dispatchTouchEvent(Landroid/view/MotionEvent;)Z") { it.matchesSig("dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z") }
        .also { it.requireImpl("FAIL-CLOSED: ${softKeyboardClass.type}->dispatchTouchEvent(Landroid/view/MotionEvent;)Z") }
    softKeyboardClass.wrapMethodWithHelper(dispatchTouch, nextHelper, wrapperRegisters = 3, withLabels = true,
        body = "invoke-static {p0, p1}, $ROW_SWIPE_UNDO_RUNTIME_TYPE->onKeyboardTouchEvent(Landroid/view/View;Landroid/view/MotionEvent;)Z\nmove-result v0\nif-eqz v0, :rambler_row_swipe_next\nconst/4 v0, 0x1\nreturn v0\n:rambler_row_swipe_next\ninvoke-direct {p0, p1}, ${softKeyboardClass.type}->$nextHelper(Landroid/view/MotionEvent;)Z\nmove-result v0\nreturn v0")
}

private fun BytecodePatchContext.rewriteDynamicConfigClinit(state: RamblerPatchRunState) = rewriteDynamicConfigClinitOnClass(mutableClassDefBy(DYNAMIC_CONFIG_TYPE), state)

internal fun rewriteDynamicConfigClinitOnClass(configClass: MutableClass, state: RamblerPatchRunState) {
    configClass.methods.removeAll { it.name == "<clinit>" }
    val clinit = ImmutableMethod(configClass.type, "<clinit>", emptyList(), "V", AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value, emptySet(), emptySet(), MutableMethodImplementation(2)).toMutable()
    val sb = StringBuilder()
    fun putBool(field: String, v: Boolean) { sb.appendLine("const/4 v0, ${if (v) "0x1" else "0x0"}\nsput-boolean v0, $DYNAMIC_CONFIG_TYPE->$field:Z") }
    for (feature in RamblerFeature.entries) putBool("FEATURE_${feature.name}", feature in state.selectedFeatures && (feature != ROW_SWIPE_UNDO || state.rowSwipeTouchHookInstalled))
    putBool("FEATURE_PER_APP_AUTOCORRECT", state.perAppAutocorrectHookInstalled)
    putBool("OFFLINE_VOICE_DEV_BUILD", state.offlineVoiceDevUnlock)
    sb.appendLine("const v0, 0x${AKKHOR_DEFAULT_ZWNJ_VIEW_ID.toString(16)}\nsput v0, $DYNAMIC_CONFIG_TYPE->AKKHOR_ZWNJ_VIEW_ID:I")

    val fl = state.flagTargets; val hf = state.hiddenFlagOverrideTargets; val hfFb = !state.hiddenFlagOverrideResolutionAttempted
    val wf = state.waveformTargets; val ms = state.museStatsTargets; val pr = state.prefsTargets; val pl = state.prefLaunchTargets
    val sbT = state.sessionBundleTargets; val pi = state.commitPipelineTargets; val sp = state.appendSpacingTargets; val ap = state.accessPointTargets
    val sbTr = state.spacebarTriggerTargets; val am = state.nativeAtMentionTargets; val vo = state.voiceOrbTargets; val vt = state.voiceToolbarParityTargets
    val un = state.undoExtensionTargets; val ov = state.offlineVoiceTargets

    val entries = listOf(
        "FLAG_NAME_FIELD" to (fl?.flagNameField ?: "a"), "FLAG_RECOMPUTE_METHOD" to (fl?.recomputeMethod?.name ?: "x"), "FLAG_NOTIFY_METHOD" to (fl?.notifyMethod ?: "t"),
        "HIDDEN_FLAG_FACTORY_CLASS" to (hf?.factoryClass ?: if (hfFb) "okf" else ""), "HIDDEN_FLAG_PRIORITY_CLASS" to (hf?.priorityClass ?: if (hfFb) "olk" else ""),
        "HIDDEN_FLAG_WRITER_FACTORY_METHOD" to (hf?.writerFactoryMethod ?: if (hfFb) "g" else ""), "HIDDEN_FLAG_SET_BOOL_METHOD" to (hf?.setBoolMethod ?: if (hfFb) "e" else ""),
        "DRAWABLE_SHADER_FIELD" to (wf?.drawableShaderField ?: "e"), "DRAWABLE_CORNER_RADIUS_FIELD" to (wf?.drawableCornerRadiusField ?: "h"),
        "SHADER_PROCESSING_FIELD" to (wf?.shaderProcessingField ?: "l"), "SHADER_COLLAPSING_FIELD" to (wf?.shaderCollapsingField ?: "i"),
        "SHADER_EXIT_FADE_FIELD" to (wf?.shaderExitFadeField ?: "j"), "SHADER_GLOBAL_ALPHA_FIELD" to (wf?.shaderGlobalAlphaField ?: "o"), "LEGACY_CONTROLLER_VIEW_FIELD" to (wf?.legacyViewField ?: "e"),
        "MODULE_LOAD_METHOD" to (ms?.moduleLoadMethod ?: "b"), "UFC_INTERFACE_CLASS" to (ms?.ufcInterfaceClass ?: "see"), "UFC_FEATURE_ENUM_CLASS" to (ms?.ufcFeatureEnumClass ?: "sdo"),
        "UFC_ENUM_FROM_ID_METHOD" to (ms?.ufcEnumFromIdMethod ?: "a"), "UFC_READ_METHOD" to (ms?.ufcReadMethod ?: "c"), "UFC_UPDATE_METHOD" to (ms?.ufcUpdateMethod ?: "n"),
        "FUNCTION_INTERFACE_CLASS" to (ms?.functionInterfaceClass ?: "wgh"), "MUSE_STATS_CLASS" to (ms?.museStatsClass ?: "scf"), "MUSE_STATS_DEFAULT_FIELD" to (ms?.museStatsDefaultField ?: "a"),
        "MUSE_STATS_WORDS_FIELD" to (ms?.museStatsWordsField ?: "b"), "MUSE_STATS_EXTRA_DELETE_FIELDS" to (ms?.museStatsExtraDeleteFields ?: ""),
        "MUSE_WORD_CLASS" to (ms?.museWordClass ?: "sce"), "MUSE_WORD_DEFAULT_FIELD" to (ms?.museWordDefaultField ?: "a"), "MUSE_WORD_TEXT_FIELD" to (ms?.museWordTextField ?: "b"),
        "PROTO_BASE_CLASS" to (ms?.protoBaseClass ?: "aaln"), "PROTO_BUILDER_CLASS" to (ms?.protoBuilderClass ?: "aali"), "PROTO_LIST_CLASS" to (ms?.protoListClass ?: "aamd"),
        "PROTO_PARSE_METHOD" to (ms?.protoParseMethod ?: "t"), "PROTO_TO_BUILDER_METHOD" to (ms?.protoToBuilderMethod ?: "o"), "PROTO_MUTABLE_COPY_METHOD" to (ms?.protoMutableCopyMethod ?: "E"),
        "BUILDER_COPY_ON_WRITE_METHOD" to (ms?.builderCopyOnWriteMethod ?: "t"), "BUILDER_BUILD_METHOD" to (ms?.builderBuildMethod ?: "o"), "BUILDER_INSTANCE_FIELD" to (ms?.builderInstanceField ?: "b"),
        "LIST_IS_MODIFIABLE_METHOD" to (ms?.listIsModifiableMethod ?: "c"), "PREFS_CLASS" to (pr?.prefsClass ?: "qvt"), "PREFS_GET_INSTANCE_METHOD" to (pr?.getInstanceMethod ?: "I"),
        "PREFS_READ_STRING_METHOD" to (pr?.readStringMethod ?: "d"), "PREFS_WRITE_STRING_METHOD" to (pr?.writeStringMethod ?: "i"),
        "PREF_CONTEXT_FIELD" to (pl?.contextField ?: "j"), "PREF_INTENT_FIELD" to (pl?.intentField ?: "s"),
        "AGENTIC_CONTEXT_FIELD" to (sbT?.contextField ?: state.activateHookTargets?.contextField ?: "b"), "AGENTIC_EDITOR_INFO_FIELD" to (sbT?.editorInfoField ?: "h"),
        "PCN_GET_EDITOR_INFO_METHOD" to (pi?.pcnGetEditorInfoMethod ?: "k"), "PCN_PERFORM_ACTION_METHOD" to (pi?.pcnPerformActionMethod ?: "y"), "PCN_GET_SURROUNDING_METHOD" to (sp?.surroundingMethodName ?: "l"),
        "PDX_BEFORE_CURSOR_METHOD" to (sp?.beforeCursorMethodName ?: "n"), "PDX_AFTER_CURSOR_METHOD" to (sp?.afterCursorMethodName ?: "m"),
        "AP_CONTROLLER_CLASS" to (ap?.controllerClass ?: "mwv"), "AP_CONTROLLER_ORDER_HELPER_FIELD" to (ap?.controllerOrderHelperField ?: "g"), "AP_CONTROLLER_REGISTER_METHOD" to (ap?.controllerRegisterMethod ?: "g"),
        "AP_ORDER_HELPER_CLASS" to (ap?.orderHelperClass ?: "mwg"), "AP_ORDER_HELPER_CATALOG_FIELD" to (ap?.orderHelperCatalogField ?: "c"),
        "AP_IMMUTABLE_SET_CLASS" to (ap?.immutableSetClass ?: "wpa"), "AP_IMMUTABLE_SET_COPY_METHOD" to (ap?.immutableSetCopyMethod ?: "n"),
        "AP_DESCRIPTOR_CLASS" to (ap?.descriptorClass ?: ov?.apDescriptorClass ?: "mtr"), "AP_DESCRIPTOR_BUILDER_FACTORY_METHOD" to (ap?.descriptorBuilderFactoryMethod ?: "c"),
        "AP_BUILDER_BASE_CLASS" to (ap?.builderBaseClass ?: ov?.apBuilderClass ?: "mtm"), "AP_BUILDER_CONCRETE_CLASS" to (ap?.builderConcreteClass ?: ov?.apBuilderClass ?: "mtm"),
        "AP_BUILDER_TOKEN_METHOD" to (ap?.builderTokenMethod ?: "l"), "AP_BUILDER_RUNNABLE_METHOD" to (ap?.builderRunnableMethod ?: "q"),
        "AP_BUILDER_BUILD_METHOD" to (ap?.builderBuildMethod ?: ov?.apBuilderBuildMethod ?: "a"), "AP_BUILDER_ICON_FIELD" to (ap?.builderIconField ?: "c"), "AP_BUILDER_LABEL_FIELD" to (ap?.builderLabelField ?: "d"),
        "AP_TO_BUILDER_METHOD" to (ov?.apToBuilderMethodName ?: "d"), "AP_BUILDER_ICON_RES_METHOD" to (ov?.apBuilderIconResMethodName ?: "i"), "AP_BUILDER_PRESS_KEY_METHOD" to (ov?.apBuilderPressKeyMethodName ?: "p"),
        "AP_BUILDER_ACTIONS_FIELD" to (ov?.apBuilderActionsField ?: "a"), "AP_ACTION_ENUM_CLASS" to (ov?.apActionEnumClass ?: "qae"),
        "SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD" to (sbTr?.eventGetKeyDataMethod ?: "g"), "SPACEBAR_LP_EVENT_ACTION_FIELD" to (sbTr?.eventActionField ?: "a"),
        "SPACEBAR_LP_KEYDATA_CODE_FIELD" to (sbTr?.keyDataCodeField ?: "c"), "SPACEBAR_LP_KEYDATA_DATA_FIELD" to (sbTr?.keyDataDataField ?: "e"),
        "SPACEBAR_LP_EXT_GET_CONTEXT_METHOD" to (sbTr?.extGetContextMethod ?: "ac"), "SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD" to (sbTr?.agenticIsActiveMethod ?: "ag"),
        "SPACEBAR_LP_AGENTIC_TRIGGER_METHOD" to (sbTr?.agenticTriggerMethod ?: "C"), "SPACEBAR_LP_AGENTIC_CLASS" to (sbTr?.agenticClassName ?: "fhv"),
        "SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD" to (sbTr?.agenticUiManagerField ?: "c"), "SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD" to (sbTr?.uiManagerGetStateMethod ?: "h"),
        "AT_MENTION_IME_ACTIVE_BUNDLE_METHOD" to (am?.imeActiveBundleMethod ?: "ah"), "AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD" to (am?.textCandidatesUpdatedMethod ?: "K"),
        "AT_MENTION_BUNDLE_WRAPPER_FIELD" to (am?.bundleWrapperField ?: "k"), "AT_MENTION_WRAPPER_CONTROLLER_FIELD" to (am?.wrapperControllerField ?: "s"),
        "AT_MENTION_WRAPPER_ACTIVE_METHOD" to (am?.wrapperActiveMethod ?: "p"), "AT_MENTION_CONTROLLER_APPEND_METHOD" to (am?.controllerAppendMethod ?: "c"),
        "AT_MENTION_CANDIDATE_CLASS" to (am?.candidateClass ?: "owu"), "AT_MENTION_CANDIDATE_BUILDER_CLASS" to (am?.candidateBuilderClass ?: "owr"), "AT_MENTION_BUILDER_COPY_METHOD" to (am?.builderCopyMethod ?: "b"),
        "AT_MENTION_WRAPPER_KEYBOARD_FIELD" to (am?.wrapperKeyboardField ?: "d"), "AT_MENTION_KEYBOARD_GET_STATES_METHOD" to (am?.keyboardGetStatesMethod ?: "en"),
        "AT_MENTION_KEYBOARD_HAS_STATE_METHOD" to (am?.keyboardHasStateMethod ?: "eA"), "AT_MENTION_KEYBOARD_CHANGE_STATE_METHOD" to (am?.keyboardChangeStateMethod ?: "ev"),
        "VOICE_ORB_IME_MANAGER_CLASS" to (vo?.imeManagerClass ?: "pga"), "VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD" to (vo?.imeManagerGetInstance ?: "F"),
        "VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD" to (vo?.imeManagerGetCurrent ?: "C"), "VOICE_ORB_IME_MANAGER_SWITCH_METHOD" to (vo?.imeManagerSwitch ?: "l"),
        "VOICE_ORB_ENABLED_ENTRIES_CLASS" to (vo?.enabledEntriesClass ?: "peu"), "VOICE_ORB_ENABLED_ENTRIES_METHOD" to (vo?.enabledEntriesMethod ?: "a"),
        "VOICE_ORB_SWITCH_SOURCE_CLASS" to (vo?.switchSourceClass ?: "pfi"), "VOICE_ORB_SWITCH_SOURCE_FIELD" to (vo?.switchSourceField ?: "c"),
        "VOICE_ORB_NATIVE_TOOLBAR_CLASS" to (vo?.nativeToolbarClass ?: vt?.modeNotificationClass ?: "msg"),
        "VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD" to (vo?.nativeToolbarOpen ?: vt?.modeNotificationOpenVoiceMethod ?: "p"), "VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD" to (vo?.nativeToolbarClose ?: "k"),
        "VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS" to (vt?.ramblerSelectorClass ?: "nca"), "VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD" to (vt?.ramblerSelectorMethod ?: "b"),
        "VOICE_TOOLBAR_EVENT_SOURCE_FIELD" to (vt?.eventSourceField ?: "l"), "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS" to (vt?.accessPointSourceClass ?: "mua"),
        "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD" to (vt?.accessPointSourceField ?: "a"), "VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD" to (vt?.modeNotificationGetMethod ?: "d"),
        "VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD" to (vt?.modeNotificationListField ?: "a"), "VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD" to (vt?.modeNotificationIsRamblerMethod ?: "t"),
        "VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD" to (vt?.modeNotificationEndRamblerMethod ?: "g"), "VOICE_TOOLBAR_MODE_ENUM_CLASS" to (vt?.modeEnumClass ?: "mqz"),
        "VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD" to (vt?.modeEnumVoiceField ?: "c"), "UNDO_EXTENSION_CLASS" to (un?.undoExtensionClassName ?: "ryr"),
        "UNDO_EXTENSION_STACK_FIELD" to (un?.undoStackFieldName ?: "c"), "UNDO_EXTENSION_SUSPENDED_FIELD" to (un?.undoSuspendedFieldName ?: "f"), "UNDO_EXTENSION_STEP_METHOD" to (un?.undoStepMethodName ?: "u"),
        "UNDO_STACK_GET_RANGE_METHOD" to (un?.undoStackGetRangeMethodName ?: "b"), "UNDO_RANGE_OLDER_FIELD" to (un?.undoRangeOlderFieldName ?: "b"),
        "UNDO_RANGE_NEWER_FIELD" to (un?.undoRangeNewerFieldName ?: "c"), "UNDO_RANGE_CURRENT_ID_FIELD" to (un?.undoRangeCurrentIdFieldName ?: "d"),
        "LATIN_IME_RESULT_LIST_FIELD" to (ov?.resultListField ?: "b"), "LATIN_IME_TOKEN_TEXT_FIELD" to (ov?.tokenTextField ?: "c"),
        "LATIN_IME_TOKEN_FINAL_FIELD" to (ov?.tokenFinalField ?: "d"), "LATIN_IME_TOKEN_PARTIAL_FIELD" to (ov?.tokenPartialField ?: "e"),
        "OFFLINE_EVENT_KEYDATA_FIELD" to (ov?.eventKeyDataField ?: "b"), "OFFLINE_KEYDATA_CODE_FIELD" to (ov?.keyDataCodeField ?: "c"),
        "PREF_FRAG_FIND_PREFERENCE_METHOD" to (ov?.prefFragFindPreferenceMethod ?: "d"), "PREF_SET_SUMMARY_METHOD" to (ov?.prefSetSummaryMethod ?: "n"),
        "PREF_SET_ENABLED_METHOD" to (ov?.prefSetEnabledMethod ?: "L"), "PREF_FRAGMENT_FIELD" to (ov?.prefFragmentField ?: "t"),
        "SELECTOR_LISTENER_FIELD" to (ov?.selectorListenerField ?: "c"), "SELECTOR_EXTRA_CLICK_METHOD" to (ov?.selectorExtraClickMethod ?: "an"),
        "TWO_STATE_SET_CHECKED_METHOD" to (ov?.twoStateSetCheckedMethod ?: "k"), "VOICE_ICON_REFRESH_METHOD" to (ov?.voiceIconRefreshMethodName ?: "a"),
        "VOICE_ICON_CONTEXT_FIELD" to (ov?.voiceIconContextFieldName ?: "b"), "VOICE_ICON_STATE_FIELD" to (ov?.voiceIconStateFieldName ?: "d"),
        "SESSION_PARAMS_PRIMARY_LANG_FIELD" to (ov?.sessionParamsPrimaryLangField ?: "b"),
        "SESSION_PARAMS_SECONDARY_LANGS_FIELD" to (ov?.sessionParamsSecondaryLangsField ?: "c"),
        "SESSION_PARAMS_JETSON_FIELD" to (ov?.sessionParamsJetsonField ?: "n"),
        "SESSION_PARAMS_BUILDER_CLASS" to (ov?.sessionParamsBuilderClass ?: "ktg"),
        "SESSION_PARAMS_BUILDER_PRIMARY_FIELD" to (ov?.sessionParamsBuilderPrimaryField ?: "a"),
        "SESSION_PARAMS_BUILDER_SECONDARY_FIELD" to (ov?.sessionParamsBuilderSecondaryField ?: "b"),
        "SESSION_PARAMS_BUILDER_BUILD_METHOD" to (ov?.sessionParamsBuilderBuildMethod ?: "a"),
        "LANGUAGE_TAG_CLASS" to (ov?.languageTagClass ?: "sfc"),
        "LANGUAGE_TAG_FACTORY_METHOD" to (ov?.languageTagFactoryMethod ?: "f"),
        "RIDMIK_IME_CONTEXT_FIELD" to (state.ridmikImeTargets?.imeContextField ?: "C"),
        "RIDMIK_IME_DELEGATE_FIELD" to (state.ridmikImeTargets?.imeDelegateField ?: "D"),
        "RIDMIK_IME_DEF_FIELD" to (state.ridmikImeTargets?.imeDefField ?: "F"),
        "RIDMIK_IME_EDITOR_INFO_FIELD" to (state.ridmikImeTargets?.imeEditorInfoField ?: "H"),
        "RIDMIK_IMEDEF_GROUP_FIELD" to (state.ridmikImeTargets?.imeDefGroupField ?: "h"),
        "RIDMIK_KBDGROUP_VARIANT_FIELD" to (state.ridmikImeTargets?.kbdGroupVariantField ?: "c"),
        "RIDMIK_KBDTYPE_NAME_FIELD" to (state.ridmikImeTargets?.kbdTypeNameField ?: "m"),
        "RIDMIK_DELEGATE_SET_COMPOSING_METHOD" to (state.ridmikImeTargets?.delegateSetComposing ?: "t"),
        "RIDMIK_DELEGATE_COMMIT_TEXT_METHOD" to (state.ridmikImeTargets?.delegateCommitText ?: "e"),
        "RIDMIK_DELEGATE_FINISH_COMPOSING_METHOD" to (state.ridmikImeTargets?.delegateFinishComposing ?: "j"),
        "RIDMIK_DELEGATE_TEXT_CANDIDATES_UPDATED_METHOD" to (state.ridmikImeTargets?.delegateTextCandidatesUpdated ?: "w"),
        "RIDMIK_DELEGATE_APPEND_CANDIDATES_METHOD" to (state.ridmikImeTargets?.delegateAppendCandidates ?: "a"),
        "RIDMIK_DELEGATE_BEFORE_CURSOR_METHOD" to (state.ridmikImeTargets?.delegateBeforeCursor ?: "gh"),
        "RIDMIK_DELEGATE_AFTER_CURSOR_METHOD" to (state.ridmikImeTargets?.delegateAfterCursor ?: "gg"),
        "RIDMIK_DELEGATE_REPLACE_TEXT_METHOD" to (state.ridmikImeTargets?.delegateReplaceText ?: "r"),
    )
    for ((fieldName, value) in entries) sb.appendLine("const-string v0, \"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\"\nsput-object v0, $DYNAMIC_CONFIG_TYPE->$fieldName:Ljava/lang/String;")
    clinit.addInstructions(0, sb.appendLine("return-void").toString().trimIndent()); configClass.methods.add(clinit)
}

internal const val JETSON_VOICE_SETTINGS_XML = "res/xml/setting_jetson_voice.xml"
internal const val RAMBLER_VOICE_TYPING_SETTINGS_XML = "res/xml/setting_rambler_voice_typing.xml"

internal object RamblerResourceStateStore {
    private val byContext = WeakHashMap<ResourcePatchContext, LinkedHashSet<RamblerFeature>>()
    @Synchronized fun markSelected(context: ResourcePatchContext, feature: RamblerFeature): Boolean = byContext.getOrPut(context) { linkedSetOf() }.let { s -> s.isEmpty().also { s.add(feature) } }
    @Synchronized fun takeSelected(context: ResourcePatchContext): Set<RamblerFeature> = byContext.remove(context) ?: emptySet()
}

internal val ramblerSharedSettingsResourcePatch = resourcePatch(
    description = "Register standalone Rambler Enhancements settings Activity and inject exhaustive Rambler voice typing & Voice typing settings controls.",
) {
    compatibleWith(COMPATIBILITY_GBOARD); execute { }
    finalize {
        val selected = RamblerResourceStateStore.takeSelected(this)
        if (selected.isEmpty()) {
            println("Rambler Enhancements: no Rambler feature selected - Hex waveform animations, settings and voice tools are inactive. Select at least 'Rambler Waveform Animation' (or 'Rambler Bangla Phonetic & Multilingual Engine') in the patch list to expose them, then pick a Listening style in Rambler Enhancements.")
            return@finalize
        }
        val installBrandIcon = BANGLA_LITE_SCRIPT in selected || BANGLA_PHONETIC in selected
        if (installBrandIcon) copyBundledAssets("rambler-bangla/icon", "res", RAMBLER_BANGLA_ICON_ASSET_PATHS, "Rambler Bangla launcher icon")
        copyBundledAssets("rambler-bangla/voice/drawable", "res/drawable", RAMBLER_VOICE_DRAWABLE_NAMES, "Rambler voice drawable")
        copyBundledAssets("rambler-bangla/xml", "res/xml", RAMBLER_BANGLA_XML_ASSET_NAMES, "Rambler Bangla XML")
        copyBundledAssets(OFFLINE_NATIVE_RESOURCE_ROOT, "assets/rambler-offline-native/arm64-v8a", OFFLINE_NATIVE_ASSET_NAMES, "Offline Voice native payload")
        copyBundledAssets(RAMBLER_ML_RESOURCE_ROOT, "assets/$RAMBLER_ML_RESOURCE_ROOT", RAMBLER_ML_ASSET_NAMES, "Rambler ML asset")
        document("AndroidManifest.xml").use { m ->
            registerSettingsActivity(m); registerOfflineInferenceService(m); registerBanglaAiContextServices(m)
            if (installBrandIcon) applyRamblerBanglaLauncherIconManifest(m)
            if (CUSTOM_INSTRUCTIONS in selected || PRODUCTIVITY_TOOLS in selected) ensureLauncherQueries(m)
        }
        val localized = listOf(
            Triple("rambler_enhancements_entry_title", "Rambler Enhancements", "Rambler 增強功能"),
            Triple("rambler_enhancements_entry_summary", "Bangla engine, Playground, waveforms, instructions, dictation behavior, Bluetooth audio, voice actions & stats", "孟加拉語引擎、即時測試場、聲波動畫、自訂指示、聽寫行為、藍牙低延遲、語音動作與統計"),
            Triple("rambler_custom_instructions_entry_title", "Custom instructions", "自訂指示"),
            Triple("rambler_custom_instructions_entry_summary", "Default prompt, quick presets, per-app rules & per-language rules for Rambler", "Rambler 預設提示詞、快捷範本、依應用程式與依語言規則"),
            Triple("rambler_voice_offline_title", "Offline (Beta)", "離線 (Beta)"),
            Triple("rambler_voice_routing_title", "Per-language voice mode", "各語言的語音模式"),
            Triple("rambler_voice_routing_summary", "Choose Standard, Rambler+ or Offline for বাংলা, BN • EN and English (US)", "為孟加拉文、混合輸入和英文分別選擇標準、Rambler+ 或離線模式"),
            Triple("rambler_voice_offline_summary", "Beta — 100% on-device voice typing (may contain errors)", "Beta — 100% 裝置端離線語音輸入（可能有誤）"),
            Triple("rambler_bangla_ai_notif_service_label", "Rambler Bangla Smart Reply Context", "Rambler 孟加拉語智慧回覆內容"),
            Triple("rambler_bangla_ai_a11y_service_label", "Rambler Bangla Screen Context", "Rambler 孟加拉語螢幕內容"),
            Triple("rambler_bangla_ai_a11y_service_desc", "Optional read-only context for on-device Bangla smart replies and suggestions. Stays strictly in RAM and skips passwords, OTPs, and banking apps.", "選用的唯讀螢幕內容，用於裝置端孟加拉語智慧回覆與建議。僅保留在記憶體中，並略過密碼、驗證碼與銀行應用程式。"),
        )
        for ((folder, isZh) in listOf("values" to false, "values-zh-rTW" to true, "values-b+zh+Hant" to true)) {
            val path = "res/$folder/strings.xml"; if (folder == "values" || get(path).isFile) document(path).use { doc -> localized.forEach { (k, en, zh) -> ensureString(doc, k, if (isZh) zh else en) } }
        }
        var injectedCount = 0; var hasRamblerVoiceXml = false
        for (xmlPath in listOf(JETSON_VOICE_SETTINGS_XML, RAMBLER_VOICE_TYPING_SETTINGS_XML)) if (get(xmlPath).isFile) { document(xmlPath).use { injectExhaustiveJetsonVoicePreferences(it, selected) }; hasRamblerVoiceXml = true; injectedCount++ }
        val unifiedVoiceXml = "res/xml/setting_voice_unified.xml"
        if (get(unifiedVoiceXml).isFile) {
            document(unifiedVoiceXml).use { doc ->
                injectOfflineVoiceSelectorPreference(doc)
                if (BANGLA_LITE_SCRIPT in selected || BANGLA_PHONETIC in selected) injectVoiceRoutingPreference(doc)
            }
            injectedCount++
        }
        val voiceXmls = listOf(unifiedVoiceXml, "res/xml/setting_voice.xml")
        if (shouldInjectParentVoiceTypingFallback(hasRamblerVoiceXml)) for (xmlPath in voiceXmls) if (get(xmlPath).isFile) { document(xmlPath).use(::injectSettingsEntryPreference); injectedCount++ }
        if (injectedCount == 0) failPatch("Could not locate any Gboard Voice typing settings XML ($JETSON_VOICE_SETTINGS_XML, ${voiceXmls.joinToString()})")
    }
}

private fun resPatch(feature: RamblerFeature, description: String) = resourcePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(ramblerSharedSettingsResourcePatch)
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
internal val ramblerLiveThemesResourcePatch = resPatch(LIVE_THEMES, "Expose Live Themes & Effects inside Patches -> Appearance & Theme.")

private fun Element.appendSettingsPreference(key: String, title: String = "@string/rambler_enhancements_entry_title", summary: String = "@string/rambler_enhancements_entry_summary", sectionExtra: String? = null) {
    appendElement("Preference", "key" to key, "persistent" to "false", "title" to title, "summary" to summary) {
        appendElement("intent", "action" to OPEN_SETTINGS_ACTION) { if (sectionExtra != null) appendElement("extra", "name" to "section", "value" to sectionExtra) }
    }
}
internal fun injectExhaustiveJetsonVoicePreferences(screenDoc: Document, selected: Set<RamblerFeature>) {
    if (selected.isEmpty()) return; val root = screenDoc.documentElement; stripDeadJetsonFeedbackPreferences(screenDoc)
    if (screenDoc.hasPreferenceKey("rambler_enh_cat_enhancements") || screenDoc.hasPreferenceKey("rambler_enh_hub_entry")) return
    root.appendElement(root.preferredCategoryTag(), "key" to "rambler_enh_cat_enhancements", "title" to "@string/rambler_enhancements_entry_title") {
        if (CUSTOM_INSTRUCTIONS in selected && !screenDoc.hasPreferenceKey("rambler_enh_custom_instructions_entry")) appendSettingsPreference("rambler_enh_custom_instructions_entry", "@string/rambler_custom_instructions_entry_title", "@string/rambler_custom_instructions_entry_summary", "custom_instructions")
        appendSettingsPreference("rambler_enh_hub_entry")
    }
}
private val PRESERVED_PREF_TAG_SUFFIXES = listOf("PreferenceCategory", "PreferenceScreen", "SwitchPreference", "SwitchPreferenceCompat", "CheckBoxPreference", "TwoStatePreference", "ListPreference", "EditTextPreference")
private fun stripDeadJetsonFeedbackPreferences(screenDoc: Document) {
    val all = screenDoc.getElementsByTagName("*"); val toRemove = (0 until all.length).mapNotNull { (all.item(it) as? Element)?.takeIf(::isDeadJetsonFeedbackOrHelpElement) }
    val affectedParents = linkedSetOf<Element>(); for (el in toRemove) (el.parentNode as? Element)?.let { p -> p.removeChild(el); affectedParents += p }
    for (p in affectedParents) if (p.tagName.endsWith("PreferenceCategory") && p.androidAttr("key")?.startsWith("rambler_enh_cat_") != true && p.childElements().isEmpty()) p.parentNode?.removeChild(p)
}
private fun isDeadJetsonFeedbackOrHelpElement(el: Element): Boolean {
    if (PRESERVED_PREF_TAG_SUFFIXES.any { el.tagName.endsWith(it) } || el.childElements().any { "Preference" in it.tagName }) return false
    val key = el.androidAttr("key")?.lowercase() ?: return false
    if (key.startsWith("rambler_enh_") || listOf("haptic", "vibrate", "sound", "audio").any { it in key }) return false
    return "pref_key_jetson_feedback" in key || "jetson_feedback" in key || "help_and_feedback" in key || "help_feedback" in key || key.endsWith("_feedback") || key == "feedback" || key.endsWith("_help") || key == "help"
}
private fun Document.hasPreferenceKey(key: String): Boolean = getElementsByTagName("*").let { all -> (0 until all.length).any { (all.item(it) as? Element)?.androidAttr("key") == key } }
private fun Element.preferredCategoryTag(default: String = "androidx.preference.PreferenceCategory"): String = childElements().firstOrNull { it.tagName.endsWith("PreferenceCategory") }?.tagName ?: default

internal val RAMBLER_BANGLA_ICON_ASSET_PATHS = listOf(
    "drawable/ic_rambler_bangla_bg.xml", "drawable-nodpi/ic_rambler_bangla_fg.png", "drawable-nodpi/ic_rambler_bangla_mono.png",
    "mipmap-anydpi-v26/ic_rambler_bangla_launcher.xml", "mipmap-mdpi/ic_rambler_bangla_launcher.png", "mipmap-hdpi/ic_rambler_bangla_launcher.png",
    "mipmap-xhdpi/ic_rambler_bangla_launcher.png", "mipmap-xxhdpi/ic_rambler_bangla_launcher.png", "mipmap-xxxhdpi/ic_rambler_bangla_launcher.png",
)
internal const val RAMBLER_BANGLA_LAUNCHER_ICON_REF = "@mipmap/ic_rambler_bangla_launcher"
private const val RAMBLER_ML_RESOURCE_ROOT = "rambler_ml"
private val RAMBLER_ML_ASSET_NAMES = listOf("rblm_v5.bin.gz", "lexicon_spoken.bin.gz", "lexicon_valid.bin.gz", "loan_table.bin.gz", "banglish.bin.gz", "rblr_v2.bin.gz", "rbpn_v2.bin.gz", "english_words.bin.gz", "rbcs_v2.bin.gz", "avro_phonetic.bin.gz", "avro_autocorrect.bin.gz")
private const val OFFLINE_NATIVE_RESOURCE_ROOT = "offline-voice-native/arm64-v8a"
internal val OFFLINE_NATIVE_ASSET_NAMES = listOf("libonnxruntime.so.gz", "libsherpa-onnx-jni.so.gz", "librambler_shobdo_ort.so.gz", "libhexspeech.so.gz", "libhexllm.so.gz", "libtinyasr_jni.so.gz")
internal const val OFFLINE_INFERENCE_SERVICE_CLASS = "dev.abotmaker.ramblerenhancements.RamblerOfflineInferenceService"
internal const val OFFLINE_INFERENCE_PROCESS = ":offline_voice"
internal const val BANGLA_AI_NOTIF_LISTENER_CLASS = "dev.abotmaker.ramblerenhancements.RamblerBanglaNotificationListenerService"
internal const val BANGLA_AI_ACCESSIBILITY_SERVICE_CLASS = "dev.abotmaker.ramblerenhancements.RamblerBanglaContextAccessibilityService"
private val RAMBLER_BANGLA_XML_ASSET_NAMES = listOf("rambler_context_a11y_config.xml")
private val RAMBLER_VOICE_DRAWABLE_NAMES = listOf("ic_voice_offline_hex.xml", "ic_voice_offline_hex_key_vector.xml", "ic_voice_offline_hex_key.xml")

private fun ResourcePatchContext.copyBundledAssets(srcPrefix: String, dstPrefix: String, names: List<String>, label: String) {
    val loader = object {}.javaClass.classLoader
    for (name in names) {
        val bytes = loader.getResourceAsStream("$srcPrefix/$name")?.use { it.readBytes() } ?: failPatch("Missing $label resource: $srcPrefix/$name")
        this["$dstPrefix/$name", false].apply { parentFile?.mkdirs(); writeBytes(bytes) }
    }
}
private fun Document.requireAppElement(): Element = documentElement.childElements("application").firstOrNull() ?: failPatch("AndroidManifest.xml is missing <application>")
internal fun applyRamblerBanglaLauncherIconManifest(manifestDoc: Document) {
    manifestDoc.requireAppElement().apply { setAndroidAttr("icon", RAMBLER_BANGLA_LAUNCHER_ICON_REF); setAndroidAttr("roundIcon", RAMBLER_BANGLA_LAUNCHER_ICON_REF) }
}
internal fun registerSettingsActivity(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement; val application = manifestDoc.requireAppElement(); val installPerm = "android.permission.REQUEST_INSTALL_PACKAGES"
    if (manifest.childElements("uses-permission").none { it.androidAttr("name") == installPerm }) manifest.insertBefore(manifestDoc.element("uses-permission", "name" to installPerm), application)
    val activity = application.childElements("activity").firstOrNull { it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS } ?: application.appendElement("activity")
    listOf("name" to SETTINGS_ACTIVITY_CLASS, "exported" to "false", "launchMode" to "singleTop", "theme" to "@android:style/Theme.DeviceDefault.Settings", "label" to "@string/rambler_enhancements_entry_title").forEach { (k, v) -> activity.setAndroidAttr(k, v) }
    val filter = activity.childElements("intent-filter").firstOrNull { f -> f.childElements("action").any { it.androidAttr("name") == OPEN_SETTINGS_ACTION } } ?: activity.appendElement("intent-filter")
    if (filter.childElements("action").none { it.androidAttr("name") == OPEN_SETTINGS_ACTION }) filter.appendElement("action", "name" to OPEN_SETTINGS_ACTION)
    if (filter.childElements("category").none { it.androidAttr("name") == "android.intent.category.DEFAULT" }) filter.appendElement("category", "name" to "android.intent.category.DEFAULT")
}
internal fun registerOfflineInferenceService(manifestDoc: Document) {
    val application = manifestDoc.requireAppElement()
    val service = application.childElements("service").firstOrNull { it.androidAttr("name") == OFFLINE_INFERENCE_SERVICE_CLASS } ?: application.appendElement("service")
    service.setAndroidAttr("name", OFFLINE_INFERENCE_SERVICE_CLASS); service.setAndroidAttr("exported", "false"); service.setAndroidAttr("process", OFFLINE_INFERENCE_PROCESS)
}
internal fun registerBanglaAiContextServices(manifestDoc: Document) {
    val application = manifestDoc.requireAppElement()
    val notifAction = "android.service.notification.NotificationListenerService"
    val notifService = application.childElements("service").firstOrNull { it.androidAttr("name") == BANGLA_AI_NOTIF_LISTENER_CLASS } ?: application.appendElement("service")
    listOf("name" to BANGLA_AI_NOTIF_LISTENER_CLASS, "label" to "@string/rambler_bangla_ai_notif_service_label", "permission" to "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE", "exported" to "true").forEach { (k, v) -> notifService.setAndroidAttr(k, v) }
    val notifFilter = notifService.childElements("intent-filter").firstOrNull { f -> f.childElements("action").any { it.androidAttr("name") == notifAction } } ?: notifService.appendElement("intent-filter")
    if (notifFilter.childElements("action").none { it.androidAttr("name") == notifAction }) notifFilter.appendElement("action", "name" to notifAction)

    val a11yAction = "android.accessibilityservice.AccessibilityService"
    val a11yService = application.childElements("service").firstOrNull { it.androidAttr("name") == BANGLA_AI_ACCESSIBILITY_SERVICE_CLASS } ?: application.appendElement("service")
    listOf("name" to BANGLA_AI_ACCESSIBILITY_SERVICE_CLASS, "label" to "@string/rambler_bangla_ai_a11y_service_label", "permission" to "android.permission.BIND_ACCESSIBILITY_SERVICE", "exported" to "true").forEach { (k, v) -> a11yService.setAndroidAttr(k, v) }
    val a11yFilter = a11yService.childElements("intent-filter").firstOrNull { f -> f.childElements("action").any { it.androidAttr("name") == a11yAction } } ?: a11yService.appendElement("intent-filter")
    if (a11yFilter.childElements("action").none { it.androidAttr("name") == a11yAction }) a11yFilter.appendElement("action", "name" to a11yAction)
    val a11yMeta = a11yService.childElements("meta-data").firstOrNull { it.androidAttr("name") == "android.accessibilityservice" } ?: a11yService.appendElement("meta-data")
    a11yMeta.setAndroidAttr("name", "android.accessibilityservice"); a11yMeta.setAndroidAttr("resource", "@xml/rambler_context_a11y_config")
}
internal fun ensureLauncherQueries(manifestDoc: Document) {
    val manifest = manifestDoc.documentElement
    val queries = manifest.childElements("queries").firstOrNull() ?: manifestDoc.element("queries").also { val app = manifest.childElements("application").firstOrNull(); if (app != null) manifest.insertBefore(it, app) else manifest.appendChild(it) }
    if (queries.childElements("intent").none { el -> el.childElements("action").any { it.androidAttr("name") == "android.intent.action.MAIN" } && el.childElements("category").any { it.androidAttr("name") == "android.intent.category.LAUNCHER" } }) {
        queries.appendElement("intent") { appendElement("action", "name" to "android.intent.action.MAIN"); appendElement("category", "name" to "android.intent.category.LAUNCHER") }
    }
}
internal fun shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml: Boolean): Boolean = !hasJetsonVoiceXml
internal fun injectOfflineVoiceSelectorPreference(screenDoc: Document) {
    if (screenDoc.hasPreferenceKey("dictation_type_offline")) return
    val selectorTag = "com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference"
    val allNodes = screenDoc.getElementsByTagName(selectorTag); val selectors = (0 until allNodes.length).mapNotNull { allNodes.item(it) as? Element }
    val traditionalEl = selectors.firstOrNull { el ->
        val k = el.androidAttr("key").orEmpty(); val f = el.androidAttr("fragment").orEmpty()
        k == "dictation_type_traditional" || "dictation_type_traditional" in k || "7f140928" in k || "TraditionalVoiceSettingsFragment" in f
    } ?: selectors.lastOrNull() ?: return
    val offlineEl = screenDoc.element(selectorTag, "icon" to "@drawable/ic_voice_offline_hex", "persistent" to "false", "title" to "@string/rambler_voice_offline_title", "key" to "dictation_type_offline", "summary" to "@string/rambler_voice_offline_summary")
    val parent = traditionalEl.parentNode ?: return; traditionalEl.nextSibling?.let { parent.insertBefore(offlineEl, it) } ?: parent.appendChild(offlineEl)
}
internal fun injectVoiceRoutingPreference(screenDoc: Document) {
    if (screenDoc.hasPreferenceKey("rambler_voice_routing")) return
    screenDoc.documentElement.appendSettingsPreference("rambler_voice_routing", "@string/rambler_voice_routing_title", "@string/rambler_voice_routing_summary", "voice_routing")
}
internal fun injectSettingsEntryPreference(screenDoc: Document) {
    if (screenDoc.hasPreferenceKey("rambler_enhancements_entry")) return
    screenDoc.documentElement.let { it.appendElement(it.preferredCategoryTag("PreferenceCategory")) { appendSettingsPreference("rambler_enhancements_entry") } }
}
internal fun ensureString(stringsDoc: Document, name: String, value: String) {
    val root = stringsDoc.documentElement
    if (root.childElements("string").none { it.getAttribute("name") == name }) root.appendChild(stringsDoc.createElement("string").apply { setAttribute("name", name); textContent = value })
}
