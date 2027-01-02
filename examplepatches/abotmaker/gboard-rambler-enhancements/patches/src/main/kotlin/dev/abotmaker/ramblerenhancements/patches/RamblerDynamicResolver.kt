package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal data class FlagTargets(
    val flagClass: MutableClass,
    val flagNameField: String,
    val recomputeMethod: MutableMethod,
    val notifyMethod: String,
    val valueMethod: String?,
    val resolvedValueRegister: Int,
    val insertIndex: Int,
    val flagManagerClass: String = "",
    val flagEditorFactoryMethod: String = "",
    val flagLayerEnumClass: String = "",
    val flagEditorSetBoolMethod: String = "",
)

internal data class AgenticExtensionTargets(
    val extensionClass: MutableClass,
    val contextConstructor: MutableMethod,
    val contextParamIndex: Int,
)

internal data class AppendSpacingTargets(
    val extensionClass: MutableClass,
    val targetMethod: MutableMethod,
    val callIndex: Int,
    val pcnRegister: Int,
    val textRegister: Int,
    val pcnType: String,
    val commitMethodName: String,
    val surroundingMethodName: String,
    val pdxType: String,
    val beforeCursorMethodName: String,
    val afterCursorMethodName: String,
)

internal data class WaveformTargets(
    val shaderType: String,
    val drawableClass: MutableClass,
    val drawMethod: MutableMethod,
    val attachMethod: MutableMethod,
    val speechLevelMethod: MutableMethod,
    val drawableShaderField: String,
    val drawableCornerRadiusField: String,
    val shaderProcessingField: String,
    val shaderCollapsingField: String,
    val shaderExitFadeField: String,
    val shaderGlobalAlphaField: String,
)

internal data class MuseStatsTargets(
    val moduleLoadMethod: String,
    val ufcInterfaceClass: String,
    val ufcFeatureEnumClass: String,
    val ufcEnumFromIdMethod: String,
    val ufcReadMethod: String,
    val ufcUpdateMethod: String,
    val functionInterfaceClass: String,
    val museStatsClass: String,
    val museStatsDefaultField: String,
    val museStatsWordsField: String,
    val museStatsExtraDeleteFields: String = "",
    val museWordClass: String,
    val museWordDefaultField: String,
    val museWordTextField: String,
    val protoBaseClass: String,
    val protoBuilderClass: String,
    val protoListClass: String,
    val protoParseMethod: String,
    val protoToBuilderMethod: String,
    val protoMutableCopyMethod: String,
    val builderCopyOnWriteMethod: String,
    val builderBuildMethod: String,
    val builderInstanceField: String,
    val listIsModifiableMethod: String,
)

internal data class PrefsTargets(
    val prefsClass: String,
    val getInstanceMethod: String,
    val readStringMethod: String,
    val writeStringMethod: String,
)

internal data class PreferenceLaunchTargets(
    val preferenceClass: MutableClass,
    val performClickMethod: MutableMethod,
    val contextField: String,
    val intentField: String,
    val keyField: String = "r",
    val setVisibleMethod: String = "W",
)

internal data class ImeLifecycleTargets(
    val serviceClass: MutableClass,
    val onStartInputViewMethod: MutableMethod,
    val onFinishInputViewMethod: MutableMethod?,
    val inputConnectionProviderClass: String = "",
    val setInputConnectionProviderMethod: String = "",
)

internal data class VoiceSettingsVisibilityTargets(
    val voiceSettingsClass: MutableClass,
    val selectorUpdateMethod: MutableMethod?,
    val setupUnifiedLayoutMethod: MutableMethod?,
)

internal data class AppStartupTargets(
    val ownerClass: MutableClass,
    val onCreateMethod: MutableMethod,
)

internal data class SessionBundleTargets(
    val bundleMethod: MutableMethod,
    val contextField: String,
    val editorInfoField: String,
    val returnIndicesAndRegisters: List<Pair<Int, Int>>,
)

internal data class RamblerToolbarFlagReadSite(
    val method: MutableMethod,
    val insertIndex: Int,
    val boolRegister: Int,
    val isCursorPositionFlag: Boolean,
)

internal data class RamblerMinimizeButtonTargets(
    val alToolbarFieldDescriptor: String,
    val cursorPositionFieldDescriptor: String?,
    val sites: List<RamblerToolbarFlagReadSite>,
)

internal data class RamblerCloseButtonTargets(
    val controller: MutableClass,
    val rootField: FieldReference,
    val waveformField: FieldReference,
    val stateField: FieldReference,
    val cancelField: FieldReference,
    val anchorIdGetter: MethodReference,
    val rightAnchorIdGetter: MethodReference?,
    val bindMethod: MutableMethod,
    val unbindMethod: MutableMethod,
    val stateMethods: List<MutableMethod>,
)

internal data class MicIconTargets(
    val shownMethod: MutableMethod,
    val insertIndex: Int,
    val viewRegister: Int,
    val providerRegister: Int,
    val flagsField: String,
)

internal data class VoiceKeyboardTargets(
    val startMethod: MutableMethod,
    val callIndex: Int,
    val insertIndex: Int,
    val dataRegister: Int,
    val handlerRegister: Int,
    val paramsRegister: Int,
    val contextRegister: Int,
    val typeRegister: Int,
    val contextField: String,
    val typeMethod: String,
)

/** One place that opens Google's voice keyboard: the call, and the register it is given. */
internal data class VoiceKeyboardLaunch(
    val method: MutableMethod,
    val callIndex: Int,
    val contextRegister: Int,
)

internal data class AccessoryModeTargets(
    val modeClassName: String,
    val minimizeMethodName: String,
    val expandMethodName: String,
)

internal data class CollapsedWidgetThemeTargets(
    val widgetOnLayoutMethod: MutableMethod,
    val insertIndex: Int,
    val styledInflaterBgColorMethod: String,
    val styledInflaterFgColorMethod: String,
)

internal data class ActivateHookTargets(
    val activateMethod: MutableMethod,
    val contextField: String,
)

internal data class CommitPipelineTargets(
    val targetMethod: MutableMethod,
    val insertIndex: Int,
    val pcnRegister: Int,
    val textRegister: Int,
    val pcnGetEditorInfoMethod: String,
    val pcnPerformActionMethod: String,
    val pcnBeginBatchEditMethod: String = "n",
    val pcnEndBatchEditMethod: String = "u",
    val pcnDeleteSurroundingMethod: String = "t",
    val pcnCommitTextMethod: String = "r",
    /** Holds whether Gboard only inserts new words, or null if that could not be proven. */
    val appendedRegister: Int? = null,
)

internal data class VoiceLifecycleTargets(
    val onVoiceStartMethod: MutableMethod,
    val onListeningStopMethod: MutableMethod,
    val onVoiceStopMethod: MutableMethod? = null,
    val onVoiceStopActiveStringIndex: Int? = null,
    val onVoiceStopAutoRetryStringIndex: Int? = null,
    val onVoiceErrorMethod: MutableMethod? = null,
    val onVoiceErrorInactiveStringIndex: Int? = null,
    val onVoiceErrorPendingRetryStringIndex: Int? = null,
    val abortVoiceSessionMethod: MutableMethod? = null,
    val abortVoiceSessionActiveStringIndex: Int? = null,
    val voiceSoundManagerPlayMethod: MutableMethod? = null,
)

internal data class LearnedFixesTargets(
    val onAppInputContextChangedMethod: MutableMethod?,
    val onDeactivateMethod: MutableMethod?,
)

internal data class AccessPointTargets(
    val orderFactoryMethod: MutableMethod,
    val controllerConstructor: MutableMethod,
    val immutableSetType: String,
    val controllerClass: String,
    val controllerOrderHelperField: String,
    val controllerRegisterMethod: String,
    val orderHelperClass: String,
    val orderHelperCatalogField: String,
    val immutableSetClass: String,
    val immutableSetCopyMethod: String,
    val descriptorClass: String,
    val descriptorBuilderFactoryMethod: String,
    val builderBaseClass: String,
    val builderConcreteClass: String,
    val builderTokenMethod: String,
    val builderRunnableMethod: String,
    val builderBuildMethod: String,
    val builderIconField: String,
    val builderLabelField: String,
    val placement: ToolbarPlacementTargets? = null,
)

/**
 * What it takes to move a button onto the visible toolbar. Optional: without it the buttons are
 * still registered and simply wait in the four-dots menu.
 */
internal data class ToolbarPlacementTargets(
    val showMethod: MutableMethod,
    /** Index of the {@code List.subList(0, visibleCount)} call the hook goes in front of. */
    val showHookIndex: Int,
    val showCountRegister: Int,
    val placeMethod: String,
    val refreshMethod: String,
    /** Every registered button in the user's order, visible ones first. */
    val buttonsMethod: String,
    val removeMethod: String?,
    val orderField: String,
    val orderClass: String,
    val orderCustomizedMethod: String,
    val orderReloadMethod: String?,
    val orderStoreCountMethod: String?,
)

internal data class SpacebarTriggerTargets(
    val langPickerClass: MutableClass,
    val consumeEventMethod: MutableMethod,
    val initialStateMethod: MutableMethod,
    val softKeyboardViewClass: MutableClass?,
    val softKeyboardDispatchTouchMethod: MutableMethod?,
    val eventGetKeyDataMethod: String,
    val eventActionField: String,
    val keyDataCodeField: String,
    val keyDataDataField: String,
    val extGetContextMethod: String,
    val agenticIsActiveMethod: String,
    val agenticTriggerMethod: String,
    val agenticAbortMethod: String = "",
    val agenticClassName: String,
    val agenticUiManagerField: String,
    val uiManagerGetStateMethod: String,
)

internal object RamblerDynamicResolver {
    private const val CONTEXT_TYPE = "Landroid/content/Context;"
    private const val INTENT_TYPE = "Landroid/content/Intent;"
    private const val BUNDLE_TYPE = "Landroid/os/Bundle;"
    private const val EDITOR_INFO_TYPE = "Landroid/view/inputmethod/EditorInfo;"
    private const val ANDROIDX_PREFERENCE_TYPE = "Landroidx/preference/Preference;"
    private const val VIEW_TYPE = "Landroid/view/View;"
    private const val VOICE_BUTTON_LABEL = "android.speech.SpeechRecognizer.VoiceDictationButton"
    /** Bit the voice button sets for the mic that starts Rambler. */
    private const val RAMBLER_MIC_FLAG = 0x40
    internal const val VOICE_START_LOG = "handling LAUNCH_VOICE_IME, data=%s [RD]"
    private const val VOICE_KEYBOARD_LOG =
        "[Jetson] Neither S3 nor Lite model is available. Falling back to Voice IME."
    private const val VOICE_KEYBOARD_OPEN_FAILED =
        "Failed to launch the auxiliary IME with packagePrefix: %s, subtypeMode: %s"
    private const val VOICE_KEYBOARD_LISTEN_FAILED = "Failed to launch Voice IME."
    private const val CANVAS_TYPE = "Landroid/graphics/Canvas;"
    private const val CHAR_SEQUENCE_TYPE = "Ljava/lang/CharSequence;"
    private const val STRING_TYPE = "Ljava/lang/String;"
    private const val OBJECT_TYPE = "Ljava/lang/Object;"
    private const val OBJECT_ARRAY_TYPE = "[Ljava/lang/Object;"
    private const val RUNTIME_SHADER_TYPE = "Landroid/graphics/RuntimeShader;"
    private const val DRAWABLE_TYPE = "Landroid/graphics/drawable/Drawable;"
    private const val MODULE_MANAGER_TYPE =
        "Lcom/google/android/libraries/inputmethod/module/ModuleManager;"
    private const val USER_FEATURE_CACHE_TYPE =
        "Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;"
    private const val OVERRIDE_FLAG_PREFERENCE_TYPE =
        "Lcom/google/android/apps/inputmethod/latin/preference/OverrideFlagPreference;"
    private const val VOICE_CORRECTION_LIST_FRAGMENT_TYPE =
        "Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;"
    private const val VOICE_SETTINGS_FRAGMENT_TYPE =
        "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;"
    private const val CUSTOM_SELECTOR_PREF_TYPE =
        "Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;"
    private const val HILT_LATIN_APP_TYPE =
        "Lcom/google/android/apps/inputmethod/latin/HiltLatinApp;"
    private const val ANDROID_APPLICATION_TYPE = "Landroid/app/Application;"
    private const val WIDGET_SOFT_KEYBOARD_VIEW_TYPE =
        "Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;"
    private const val COLOR_STATE_LIST_TYPE = "Landroid/content/res/ColorStateList;"

    private const val AGENTIC_EXTENSION_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension"
    private const val ABSTRACT_UI_CONTROLLER_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/AbstractRamblerUiController"

    private const val FLOAT_BITS_0_25 = 0x3e800000
    private const val FLOAT_BITS_0_75 = 0x3f400000
    private const val FLOAT_BITS_1_3 = 0x3fa66666

    fun resolvePreferenceLaunchTargets(context: BytecodePatchContext): PreferenceLaunchTargets {
        val prefClassDef = context.classDefByOrNull(ANDROIDX_PREFERENCE_TYPE)
            ?: throw PatchException("Could not locate $ANDROIDX_PREFERENCE_TYPE in target APK")
        val prefClass = context.mutableClassDefBy(prefClassDef.type)

        val performClick = prefClass.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.hasInstruction { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == CONTEXT_TYPE &&
                        ref.name == "startActivity" &&
                        ref.parameterTypes.map { it.toString() } == listOf(INTENT_TYPE)
                }
        } ?: throw PatchException(
            "Could not locate performClick()V calling Context.startActivity(Intent) on $ANDROIDX_PREFERENCE_TYPE",
        )

        val insns = performClick.implementation?.instructions?.toList().orEmpty()
        val intentField = insns.asReversed().firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (insn.opcode == Opcode.IGET_OBJECT &&
                ref?.definingClass == ANDROIDX_PREFERENCE_TYPE &&
                ref.type == INTENT_TYPE
            ) {
                ref.name
            } else {
                null
            }
        } ?: prefClass.instanceFields.firstOrNull { it.type == INTENT_TYPE }?.name
            ?: throw PatchException("Could not locate Intent field on $ANDROIDX_PREFERENCE_TYPE")

        val contextField = insns.asReversed().firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (insn.opcode == Opcode.IGET_OBJECT &&
                ref?.definingClass == ANDROIDX_PREFERENCE_TYPE &&
                ref.type == CONTEXT_TYPE
            ) {
                ref.name
            } else {
                null
            }
        } ?: prefClass.instanceFields.firstOrNull { it.type == CONTEXT_TYPE }?.name
            ?: throw PatchException("Could not locate Context field on $ANDROIDX_PREFERENCE_TYPE")

        val keyField = resolvePreferenceKeyField(prefClass) ?: "r"
        val setVisibleMethod = resolvePreferenceSetVisibleMethod(prefClass) ?: "W"

        return PreferenceLaunchTargets(
            preferenceClass = prefClass,
            performClickMethod = performClick,
            contextField = contextField,
            intentField = intentField,
            keyField = keyField,
            setVisibleMethod = setVisibleMethod,
        )
    }

    internal fun resolvePreferenceKeyField(prefClass: ClassDef): String? {
        val setKeyMethod = prefClass.methods.firstOrNull { method ->
            method.parameterTypes.map { it.toString() } == listOf(STRING_TYPE) &&
                method.returnType == "V" &&
                method.containsString("Preference does not have a key assigned.")
        }
        val fromSetKey = setKeyMethod?.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (insn.opcode == Opcode.IPUT_OBJECT &&
                ref?.definingClass == prefClass.type &&
                ref.type == STRING_TYPE
            ) {
                ref.name
            } else {
                null
            }
        }
        if (fromSetKey != null) return fromSetKey

        // Fallback: hasKey()Z returns !TextUtils.isEmpty(this.keyField)
        for (method in prefClass.methods) {
            if (method.parameterTypes.isNotEmpty() || method.returnType != "Z") continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            if (insns.size > 10) continue
            val callsIsEmpty = insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/text/TextUtils;" && ref.name == "isEmpty"
            }
            if (!callsIsEmpty) continue
            val readKey = insns.firstNotNullOfOrNull { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (insn.opcode == Opcode.IGET_OBJECT &&
                    ref?.definingClass == prefClass.type &&
                    ref.type == STRING_TYPE
                ) {
                    ref.name
                } else {
                    null
                }
            }
            if (readKey != null) return readKey
        }
        return null
    }

    internal fun resolvePreferenceSetVisibleMethod(prefClass: ClassDef): String? {
        // AndroidX Preference.setVisible(boolean):
        //   if (this.mVisible != visible) {
        //       this.mVisible = visible;
        //       if (mListener != null) mListener.onPreferenceVisibilityChange(this);
        //   }
        // Uniquely distinguished from setEnabled/setSelectable/setIconSpaceReserved because it
        // invokes a listener method taking (Landroidx/preference/Preference;)V rather than calling
        // Preference.notifyChanged()V.
        return prefClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.parameterTypes.map { it.toString() } == listOf("Z") &&
                method.returnType == "V" &&
                method.implementation?.instructions?.let { insns ->
                    val writesBoolField = insns.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        insn.opcode == Opcode.IPUT_BOOLEAN &&
                            ref?.definingClass == prefClass.type &&
                            ref.type == "Z"
                    }
                    val notifiesListenerWithPref = insns.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null &&
                            ref.definingClass != prefClass.type &&
                            ref.parameterTypes.map { it.toString() } == listOf(prefClass.type) &&
                            ref.returnType == "V"
                    }
                    val callsZeroArgSelfNotify = insns.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null &&
                            ref.definingClass == prefClass.type &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V"
                    }
                    writesBoolField && notifiesListenerWithPref && !callsZeroArgSelfNotify
                } == true
        }?.name
    }

    fun resolveVoiceSettingsVisibilityTargets(
        context: BytecodePatchContext,
    ): VoiceSettingsVisibilityTargets? {
        val voiceDef = context.classDefByOrNull(VOICE_SETTINGS_FRAGMENT_TYPE) ?: return null
        val voiceClass = context.mutableClassDefBy(voiceDef.type)

        val selectorCandidates = voiceClass.methods.filter { method ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                !method.name.startsWith("morphe") &&
                method.returnType == "V" &&
                method.parameterTypes.size == 4 &&
                method.parameterTypes[0].toString() == "Z" &&
                method.parameterTypes[2].toString() == CUSTOM_SELECTOR_PREF_TYPE &&
                method.parameterTypes[3].toString() == CUSTOM_SELECTOR_PREF_TYPE &&
                method.implementation != null
        }
        val selectorUpdate = selectorCandidates.firstOrNull {
            (it.accessFlags and AccessFlags.PUBLIC.value) != 0
        } ?: selectorCandidates.firstOrNull()

        val setupUnifiedLayout = voiceClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                !method.name.startsWith("morphe") &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.implementation != null &&
                (method.containsString("Jetson or Traditional preference is null") ||
                    method.containsString("setupUnifiedLayout"))
        }

        if (selectorUpdate == null && setupUnifiedLayout == null) {
            return null
        }
        return VoiceSettingsVisibilityTargets(
            voiceSettingsClass = voiceClass,
            selectorUpdateMethod = selectorUpdate,
            setupUnifiedLayoutMethod = setupUnifiedLayout,
        )
    }

    fun resolveAppStartupTargets(context: BytecodePatchContext): AppStartupTargets? {
        // Walk HiltLatinApp -> superclass chain for the concrete Application.onCreate()V.
        var curType: String? = HILT_LATIN_APP_TYPE
        var depth = 0
        while (curType != null && curType != ANDROID_APPLICATION_TYPE && depth < 12) {
            val clsDef = context.classDefByOrNull(curType) ?: break
            val hasOnCreate = clsDef.methods.any { method ->
                (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.name == "onCreate" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V" &&
                    method.implementation != null
            }
            if (hasOnCreate) {
                val owner = context.mutableClassDefBy(clsDef.type)
                val onCreate = owner.methods.first { method ->
                    (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        method.name == "onCreate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" &&
                        method.implementation != null
                }
                return AppStartupTargets(ownerClass = owner, onCreateMethod = onCreate)
            }
            curType = clsDef.superclass
            depth++
        }
        return null
    }

    /**
     * Finds where Gboard's voice button keeps the view it was just given, and the field that says
     * which mic it shows. Null when either can't be told for certain; the icon then stays Gboard's.
     */
    fun resolveMicIconTargets(context: BytecodePatchContext): MicIconTargets? {
        val labelled = mutableListOf<Pair<ClassDef, Method>>()
        context.classDefForEach { cls ->
            cls.methods.filterTo(mutableListOf()) { method ->
                method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf(VIEW_TYPE) &&
                    method.containsString(VOICE_BUTTON_LABEL) &&
                    findMicViewStore(method) != null
            }.forEach { labelled.add(cls to it) }
        }
        // Other voice buttons carry the same label. Only this one also knows the Rambler mic.
        val matches = labelled.mapNotNull { (owner, shown) ->
            val storeIndex = findMicViewStore(shown) ?: return@mapNotNull null
            val store = shown.implementation!!.instructions.elementAt(storeIndex)
            val providerType =
                ((store as ReferenceInstruction).reference as FieldReference).definingClass
            context.classDefByOrNull(providerType)?.let(::findMicFlagsField)
                ?.let { flags -> Triple(owner to shown, storeIndex, flags) }
        }
        val (found, storeIndex, flagsField) = matches.singleOrNull() ?: return null
        val (owner, shown) = found
        val registers = shown.implementation!!.instructions.elementAt(storeIndex)
            as? TwoRegisterInstruction ?: return null
        if (registers.registerA > 15 || registers.registerB > 15) return null
        val mutableShown = context.mutableClassDefBy(owner.type).methods.firstOrNull {
            it.name == shown.name && it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(VIEW_TYPE)
        } ?: return null
        return MicIconTargets(
            shownMethod = mutableShown,
            insertIndex = storeIndex + 1,
            viewRegister = registers.registerA,
            providerRegister = registers.registerB,
            flagsField = flagsField,
        )
    }

    /**
     * Finds where Gboard starts listening, right after it knows for what and before it changes
     * anything, and the method that says how it will listen. Null when that isn't certain.
     */
    fun resolveVoiceKeyboardTargets(context: BytecodePatchContext): VoiceKeyboardTargets? {
        val starts = mutableListOf<Pair<ClassDef, Method>>()
        val choosers = mutableListOf<Method>()
        context.classDefForEach { cls ->
            cls.methods.forEach { method ->
                if (method.containsString(VOICE_START_LOG)) starts.add(cls to method)
                if (method.returnType.startsWith("L") && method.parameterTypes.size == 2 &&
                    (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                    method.containsString(VOICE_KEYBOARD_LOG)
                ) {
                    choosers.add(method)
                }
            }
        }
        val (owner, start) = starts.singleOrNull() ?: return null
        val chooser = choosers.singleOrNull() ?: return null
        val site = findVoiceKeyboardSite(owner, start, chooser) ?: return null
        val mutableStart = context.mutableClassDefBy(owner.type).methods.firstOrNull {
            it.name == start.name && it.returnType == start.returnType &&
                it.parameterTypes.map { p -> p.toString() } ==
                start.parameterTypes.map { p -> p.toString() }
        } ?: return null
        return site(mutableStart)
    }

    internal fun findVoiceKeyboardSite(
        owner: ClassDef,
        start: Method,
        chooser: Method,
    ): ((MutableMethod) -> VoiceKeyboardTargets)? {
        val chooserParams = chooser.parameterTypes.map { it.toString() }
        if (start.returnType != "Z" || chooserParams.firstOrNull() != CONTEXT_TYPE) return null
        val instructions = start.implementation?.instructions?.toList() ?: return null
        val log = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == VOICE_START_LOG
        }
        if (log < 0) return null
        val call = (log + 1 until instructions.size).firstOrNull { index ->
            ((instructions[index] as? ReferenceInstruction)?.reference as? MethodReference)
                ?.returnType == chooserParams[1]
        } ?: return null
        val invoke = instructions[call] as? FiveRegisterInstruction ?: return null
        val result = instructions.getOrNull(call + 1) as? OneRegisterInstruction ?: return null
        if (invoke.registerCount != 3 || result.opcode != Opcode.MOVE_RESULT_OBJECT) return null
        // The handler was just read from; its own context sits in a field next to that.
        val handlerIndex = (call - 1 downTo log).firstOrNull {
            val insn = instructions[it]
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).definingClass == owner.type
        } ?: return null
        val handler = instructions[handlerIndex] as TwoRegisterInstruction
        val handlerKept = (handlerIndex..call + 1).none {
            val insn = instructions[it]
            insn.opcode.setsRegister() &&
                (insn as? OneRegisterInstruction)?.registerA == handler.registerB
        }
        if (!handlerKept) return null
        val contextField = owner.fields.filter {
            it.type == CONTEXT_TYPE && (it.accessFlags and AccessFlags.STATIC.value) == 0
        }.singleOrNull() ?: return null
        val scratch = listOf(invoke.registerC, invoke.registerD)
        val used = scratch + handler.registerB + result.registerA
        if (used.distinct().size != 4 || used.any { it > 15 }) return null
        val free = scratch.map { overwrittenAt(instructions, call + 2, it) ?: return null }.max()
        if (!isPlainRun(start, instructions, handlerIndex, free)) return null
        return { mutableStart ->
            VoiceKeyboardTargets(
                startMethod = mutableStart,
                callIndex = call,
                insertIndex = call + 2,
                dataRegister = invoke.registerE,
                handlerRegister = handler.registerB,
                paramsRegister = result.registerA,
                contextRegister = scratch[0],
                typeRegister = scratch[1],
                contextField = "${owner.type}->${contextField.name}:$CONTEXT_TYPE",
                typeMethod = "${chooser.definingClass}->${chooser.name}(" +
                    chooserParams.joinToString("") + ")${chooser.returnType}",
            )
        }
    }

    /** Whether code from one place to the other can only be run in order: no jumps in, no catches. */
    internal fun isPlainRun(
        method: Method,
        instructions: List<Instruction>,
        from: Int,
        to: Int,
    ): Boolean {
        val addresses = instructions.runningFold(0) { at, insn -> at + insn.codeUnits }
        val inside = (addresses[from] + 1)..addresses[to]
        val payloadOwners = mutableMapOf<Int, Int>()
        instructions.forEachIndexed { index, insn ->
            if (insn !is OffsetInstruction) return@forEachIndexed
            val target = addresses[index] + insn.codeOffset
            if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                payloadOwners[target] = addresses[index]
            } else if (target in inside) {
                return false
            }
        }
        instructions.forEachIndexed { index, insn ->
            if (insn !is SwitchPayload) return@forEachIndexed
            val owner = payloadOwners[addresses[index]] ?: return false
            if (insn.switchElements.any { owner + it.offset in inside }) return false
        }
        return method.implementation!!.tryBlocks.none { block ->
            block.startCodeAddress <= inside.last &&
                block.startCodeAddress + block.codeUnitCount > inside.first
        }
    }

    /**
     * Finds the places that open Google's voice keyboard without having tried to listen first.
     * The one that has tried is left out: it has started a session that needs its own ending.
     */
    fun resolveVoiceKeyboardLaunches(context: BytecodePatchContext): List<VoiceKeyboardLaunch> {
        var launcher: Method? = null
        context.classDefForEach { cls ->
            if (launcher != null || !cls.collectStrings().contains(VOICE_KEYBOARD_OPEN_FAILED)) {
                return@classDefForEach
            }
            val open = cls.methods.singleOrNull { it.containsString(VOICE_KEYBOARD_OPEN_FAILED) }
                ?: return@classDefForEach
            launcher = cls.methods.singleOrNull { method ->
                method.returnType == "Z" && method.containsString("voice") &&
                    method.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                    method.hasInstruction { it.callsTo(open) }
            }
        }
        val opens = launcher ?: return emptyList()
        val found = mutableListOf<Triple<ClassDef, Method, Int>>()
        context.classDefForEach { cls ->
            cls.methods.forEach { method ->
                val calls = method.implementation?.instructions?.withIndex()
                    ?.filter { it.value.callsTo(opens) }.orEmpty()
                if (calls.size == 1 && !method.containsString(VOICE_KEYBOARD_LISTEN_FAILED)) {
                    found.add(Triple(cls, method, calls.single().index))
                }
            }
        }
        return found.mapNotNull { (owner, method, index) ->
            val register = voiceKeyboardLaunchRegister(method, index) ?: return@mapNotNull null
            context.mutableClassDefBy(owner.type).methods.firstOrNull {
                it.name == method.name && it.returnType == method.returnType &&
                    it.parameterTypes.map { p -> p.toString() } ==
                    method.parameterTypes.map { p -> p.toString() }
            }?.let { VoiceKeyboardLaunch(it, index, register) }
        }
    }

    /** The register the context is in, when the answer goes back into that same register. */
    internal fun voiceKeyboardLaunchRegister(method: Method, callIndex: Int): Int? {
        val instructions = method.implementation?.instructions?.toList() ?: return null
        val call = instructions.getOrNull(callIndex) as? FiveRegisterInstruction ?: return null
        val result = instructions.getOrNull(callIndex + 1) ?: return null
        if (call.registerCount != 1 || result.opcode != Opcode.MOVE_RESULT ||
            (result as OneRegisterInstruction).registerA != call.registerC ||
            callIndex + 2 >= instructions.size
        ) return null
        return call.registerC
    }

    private fun Instruction.callsTo(target: Method): Boolean {
        val called = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
        return called.definingClass == target.definingClass && called.name == target.name &&
            called.returnType == target.returnType &&
            called.parameterTypes.map { it.toString() } == target.parameterTypes.map { it.toString() }
    }

    /** Where the register gets a new value in the plain run of code from here, before any read. */
    private fun overwrittenAt(
        instructions: List<Instruction>,
        from: Int,
        register: Int,
    ): Int? {
        for (index in from until instructions.size) {
            val insn = instructions[index]
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_4, Opcode.CONST_16,
                Opcode.CONST, Opcode.SGET_OBJECT, Opcode.SGET_BOOLEAN,
                Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT ->
                    if ((insn as OneRegisterInstruction).registerA == register) return index
                Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN -> {
                    insn as TwoRegisterInstruction
                    if (insn.registerB == register) return null
                    if (insn.registerA == register) return index
                }
                Opcode.CHECK_CAST ->
                    if ((insn as OneRegisterInstruction).registerA == register) return null
                Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_STATIC,
                Opcode.INVOKE_DIRECT -> {
                    insn as FiveRegisterInstruction
                    val read = listOf(
                        insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG,
                    ).take(insn.registerCount)
                    if (register in read) return null
                }
                else -> return null
            }
        }
        return null
    }

    /** The last place a view is kept before the voice button's label is set on it. */
    internal fun findMicViewStore(method: Method): Int? {
        val instructions = method.implementation?.instructions?.toList() ?: return null
        val label = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                VOICE_BUTTON_LABEL
        }
        if (label < 0) return null
        return (label - 1 downTo 0).firstOrNull { index ->
            val insn = instructions[index]
            insn.opcode == Opcode.IPUT_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).type == VIEW_TYPE
        }
    }

    /** The int the voice button is switched with, in the one method that asks it for the Rambler mic. */
    internal fun findMicFlagsField(provider: ClassDef): String? =
        provider.methods.filter { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf("I") &&
                method.hasInstruction {
                    it.opcode == Opcode.AND_INT_LIT8 && it.literalIntValue() == RAMBLER_MIC_FLAG
                }
        }.mapNotNull { method ->
            method.implementation!!.instructions
                // Only the number the method was called with, never another field it happens to set.
                .filter {
                    it.opcode == Opcode.IPUT &&
                        (it as TwoRegisterInstruction).registerA ==
                        method.implementation!!.registerCount - 1
                }
                .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
                .firstOrNull { it.definingClass == provider.type && it.type == "I" }
                ?.name
        }.distinct().singleOrNull()

    fun resolveFlagTargets(context: BytecodePatchContext): FlagTargets {
        var flagClassDef: ClassDef? = null
        context.classDefForEach { cls ->
            if (flagClassDef != null) return@classDefForEach
            val strings = cls.collectStrings()
            if (strings.contains("Clearing default value is disallowed [") &&
                strings.contains("Resetting default value is disallowed [") &&
                strings.contains("Invalid flag: ")
            ) {
                flagClassDef = cls
            }
        }
        val foundClassDef = flagClassDef ?: throw PatchException(
            "Could not locate Gboard's internal flag class (expected strings like " +
                "'Clearing default value is disallowed ['). This Gboard version may be unsupported.",
        )
        val flagClass = context.mutableClassDefBy(foundClassDef.type)

        val flagNameField = flagClass.instanceFields.singleOrNull { it.type == STRING_TYPE }?.name
            ?: throw PatchException(
                "Could not uniquely resolve flag name String field on ${flagClass.type}",
            )

        val recomputeMethod = flagClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "Z" &&
                (method.accessFlags and AccessFlags.PRIVATE.value) != 0 &&
                method.hasInstruction { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    insn.opcode == Opcode.INVOKE_DIRECT &&
                        ref?.name == "<init>" &&
                        ref.parameterTypes.map { it.toString() } == listOf(OBJECT_TYPE, "I")
                }
        } ?: throw PatchException(
            "Could not locate internal flag recompute ()Z method on ${flagClass.type}",
        )

        val notifyMethod = findFlagNotifyMethod(flagClass, recomputeMethod.name)
            ?: throw PatchException(
                "Could not locate flag listener notify ()V method on ${flagClass.type}",
            )

        // The class has three getters of the same shape: the value in use, the default and the
        // server override. Only the first one can fail with this message.
        val valueMethod = flagClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == OBJECT_TYPE &&
                method.hasInstruction { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "Invalid flag: "
                }
        }?.name

        val instructions = recomputeMethod.implementation?.instructions
            ?: throw PatchException("Flag recompute method ${recomputeMethod.name} has no body")

        // Identify the resolved value register (v8 in 18.5.4) via <okr>-><init>(Object, I)V
        // and verify it matches Object.equals(prev, resolved) or Objects.deepEquals(prev, resolved).
        val snapshotCtorCall = instructions.firstOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                ref?.name == "<init>" &&
                ref.parameterTypes.map { it.toString() } == listOf(OBJECT_TYPE, "I")
        } ?: throw PatchException("Could not locate flag snapshot constructor call in ${flagClass.type}->${recomputeMethod.name}")

        val resolvedValueReg = when (snapshotCtorCall) {
            is FiveRegisterInstruction -> snapshotCtorCall.registerD
            is RegisterRangeInstruction -> snapshotCtorCall.startRegister + 1
            else -> throw PatchException("Unexpected snapshot constructor opcode ${snapshotCtorCall.opcode}")
        }

        // Find the first aget-object reading from this.g ([Ljava/lang/Object;) into resolvedValueReg.
        val arrayLoadIndex = instructions.indices.firstOrNull { idx ->
            val insn = instructions[idx]
            insn.opcode == Opcode.AGET_OBJECT &&
                (insn as? OneRegisterInstruction)?.registerA == resolvedValueReg
        } ?: throw PatchException("Could not find array layer load in ${flagClass.type}->${recomputeMethod.name}")

        // Find the first Object.equals / Objects.deepEquals comparing old and resolvedValueReg.
        val equalsIndex = instructions.indices.firstOrNull { idx ->
            if (idx <= arrayLoadIndex) return@firstOrNull false
            val ref = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@firstOrNull false
            (ref.definingClass == OBJECT_TYPE && ref.name == "equals") ||
                ref.name == "deepEquals"
        } ?: throw PatchException("Could not find equality check in ${flagClass.type}->${recomputeMethod.name}")

        // Find the `if-eqz vSnapshot, ...` guarding the comparison block right after the layer loop.
        // We pick the snapshot register from instruction 0 (`iget-object v0, p0, Loki;.f:Lokr;`).
        val snapshotReg = instructions.firstOrNull { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == flagClass.type &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type != OBJECT_ARRAY_TYPE
        }?.let { (it as? TwoRegisterInstruction)?.registerA }
            ?: throw PatchException("Could not identify snapshot field register in ${flagClass.type}->${recomputeMethod.name}")

        // The convergence block after the loop runs `const/4 ...` then `if-eqz vSnapshot, ...`
        // (checking `if (okrVar != null)`) before comparing `vPrev` and `vResolved`. Inserting right
        // at the FIRST `if-eqz vSnapshot` after `arrayLoadIndex` executes on EVERY loop exit path
        // (including first-time creation when `okrVar == null`!). Using `lastOrNull` would falsely
        // match a later `if-eqz` after R8 reuses `vSnapshot` for `this.e` inside `if (okrVar != null)`.
        val insertIndex = findPostLoopSnapshotCheckIndex(
            instructions = instructions,
            arrayLoadIndex = arrayLoadIndex,
            equalsIndex = equalsIndex,
            snapshotReg = snapshotReg,
        ) ?: throw PatchException(
            "Could not locate post-loop snapshot check in ${flagClass.type}->${recomputeMethod.name}",
        )

        val registerCount = recomputeMethod.implementation!!.registerCount
        val thisReg = registerCount - 1
        if (resolvedValueReg > 15 || thisReg > 15) {
            throw PatchException(
                "Flag recompute registers exceed 4-bit invoke range: this=v$thisReg, value=v$resolvedValueReg",
            )
        }

        val overrideEditor = resolveFlagOverrideEditorTargets(context)

        return FlagTargets(
            flagClass = flagClass,
            flagNameField = flagNameField,
            recomputeMethod = recomputeMethod,
            notifyMethod = notifyMethod,
            valueMethod = valueMethod,
            resolvedValueRegister = resolvedValueReg,
            insertIndex = insertIndex,
            flagManagerClass = overrideEditor?.flagManagerClass.orEmpty(),
            flagEditorFactoryMethod = overrideEditor?.flagEditorFactoryMethod.orEmpty(),
            flagLayerEnumClass = overrideEditor?.flagLayerEnumClass.orEmpty(),
            flagEditorSetBoolMethod = overrideEditor?.flagEditorSetBoolMethod.orEmpty(),
        )
    }

    private data class FlagOverrideEditorTargets(
        val flagManagerClass: String,
        val flagEditorFactoryMethod: String,
        val flagLayerEnumClass: String,
        val flagEditorSetBoolMethod: String,
    )

    private fun resolveFlagOverrideEditorTargets(
        context: BytecodePatchContext,
    ): FlagOverrideEditorTargets? {
        val prefDef = context.classDefByOrNull(OVERRIDE_FLAG_PREFERENCE_TYPE) ?: return null
        val setCheckedMethod = prefDef.virtualMethods.firstOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf("Z") &&
                m.returnType == "V" &&
                m.implementation != null
        } ?: return null

        val insns = setCheckedMethod.implementation?.instructions?.toList().orEmpty()
        var managerType: String? = null
        var factoryMethod: String? = null
        var layerEnumType: String? = null
        var editorType: String? = null
        var setBoolMethod: String? = null

        for (insn in insns) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (insn.opcode == Opcode.INVOKE_STATIC &&
                ref.parameterTypes.size == 1 &&
                ref.returnType.startsWith("L")
            ) {
                val paramType = ref.parameterTypes[0].toString()
                val enumDef = context.classDefByOrNull(paramType)
                if (enumDef?.superclass == "Ljava/lang/Enum;") {
                    managerType = ref.definingClass
                    factoryMethod = ref.name
                    layerEnumType = paramType
                    editorType = ref.returnType
                }
            } else if (editorType != null &&
                (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_VIRTUAL) &&
                ref.definingClass == editorType &&
                ref.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, "Z") &&
                ref.returnType == "V"
            ) {
                setBoolMethod = ref.name
                break
            }
        }

        if (managerType == null || factoryMethod == null || layerEnumType == null || setBoolMethod == null) {
            return null
        }
        return FlagOverrideEditorTargets(
            flagManagerClass = descriptorToJavaName(managerType),
            flagEditorFactoryMethod = factoryMethod,
            flagLayerEnumClass = descriptorToJavaName(layerEnumType),
            flagEditorSetBoolMethod = setBoolMethod,
        )
    }

    internal fun findPostLoopSnapshotCheckIndex(
        instructions: List<Instruction>,
        arrayLoadIndex: Int,
        equalsIndex: Int,
        snapshotReg: Int,
    ): Int? {
        for (idx in (arrayLoadIndex + 1) until equalsIndex) {
            val insn = instructions[idx]
            if (insn.opcode == Opcode.IF_EQZ &&
                (insn as? OneRegisterInstruction)?.registerA == snapshotReg
            ) {
                return idx
            }
            // Stop if snapshotReg is overwritten before we hit its post-loop null check.
            if (insn is OneRegisterInstruction &&
                insn.opcode.setsRegister() &&
                insn.registerA == snapshotReg
            ) {
                return null
            }
        }
        return null
    }

    private fun findFlagNotifyMethod(flagClass: MutableClass, recomputeName: String): String? {
        // In q(olk, Object) / l(olk) / n(Object, Z), immediately after invoke-direct recomputeMethod,
        // Gboard invokes `this.<notify>()` when recompute returned true.
        for (method in flagClass.methods) {
            if (method.name == recomputeName) continue
            val insns = method.implementation?.instructions ?: continue
            val callIdx = insns.indices.firstOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == flagClass.type && ref.name == recomputeName && ref.parameterTypes.isEmpty()
            } ?: continue
            for (idx in (callIdx + 1) until minOf(insns.size, callIdx + 12)) {
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ?: continue
                if (ref.definingClass == flagClass.type &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "V" &&
                    ref.name != "<init>"
                ) {
                    return ref.name
                }
            }
        }
        return null
    }

    fun resolveAgenticExtension(context: BytecodePatchContext): AgenticExtensionTargets {
        var agenticDef: ClassDef? = null
        context.classDefForEach { cls ->
            if (agenticDef != null) return@classDefForEach
            val hasContextCtor = cls.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterTypes.isNotEmpty() &&
                    method.parameterTypes.first().toString() == CONTEXT_TYPE
            }
            if (!hasContextCtor) return@classDefForEach
            val strings = cls.collectStrings()
            if (strings.contains(AGENTIC_EXTENSION_LOG_TAG)) {
                agenticDef = cls
            }
        }
        val found = agenticDef ?: throw PatchException(
            "Could not locate AgenticDictationExtension with <init>(Context, ...) in target APK. This Gboard version may be unsupported.",
        )
        val extensionClass = context.mutableClassDefBy(found.type)
        val ctor = extensionClass.methods.first { method ->
            method.name == "<init>" &&
                method.parameterTypes.isNotEmpty() &&
                method.parameterTypes.first().toString() == CONTEXT_TYPE
        }
        return AgenticExtensionTargets(
            extensionClass = extensionClass,
            contextConstructor = ctor,
            contextParamIndex = 1, // p0 = this, p1 = Context
        )
    }

    fun resolveSessionBundleTargets(extensionClass: MutableClass): SessionBundleTargets {
        val bundleMethod = extensionClass.methods.singleOrNull { method ->
            method.returnType == BUNDLE_TYPE &&
                method.containsString("user_preferences") &&
                method.containsString("{CUSTOM_INSTRUCTION}")
        } ?: throw PatchException(
            "Could not uniquely locate AgenticDictationExtension Bundle builder containing " +
                "'user_preferences' and '{CUSTOM_INSTRUCTION}' on ${extensionClass.type}",
        )

        val impl = bundleMethod.implementation
            ?: throw PatchException("Session Bundle builder ${bundleMethod.name} has no body")
        val insns = impl.instructions.toList()

        val contextField = insns.firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (insn.opcode == Opcode.IGET_OBJECT &&
                ref?.definingClass == extensionClass.type &&
                ref.type == CONTEXT_TYPE
            ) {
                ref.name
            } else {
                null
            }
        } ?: extensionClass.instanceFields.firstOrNull { it.type == CONTEXT_TYPE }?.name
            ?: throw PatchException("Could not resolve Context field on ${extensionClass.type}")

        val editorInfoField = insns.firstNotNullOfOrNull { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (insn.opcode == Opcode.IGET_OBJECT &&
                ref?.definingClass == extensionClass.type &&
                ref.type == EDITOR_INFO_TYPE
            ) {
                ref.name
            } else {
                null
            }
        } ?: extensionClass.instanceFields.firstOrNull { it.type == EDITOR_INFO_TYPE }?.name
            ?: throw PatchException("Could not resolve EditorInfo field on ${extensionClass.type}")

        val returns = insns.mapIndexedNotNull { idx, insn ->
            if (insn.opcode == Opcode.RETURN_OBJECT) {
                idx to (insn as OneRegisterInstruction).registerA
            } else {
                null
            }
        }
        if (returns.isEmpty()) {
            throw PatchException("Session Bundle builder ${bundleMethod.name} has no return-object")
        }
        val paramWords = bundleMethod.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        }
        val thisReg = impl.registerCount - 1 - paramWords
        if (thisReg > 15 || returns.any { (_, reg) -> reg > 15 }) {
            throw PatchException(
                "Session Bundle builder registers exceed 4-bit invoke range: this=v$thisReg, returns=$returns",
            )
        }
        return SessionBundleTargets(
            bundleMethod = bundleMethod,
            contextField = contextField,
            editorInfoField = editorInfoField,
            returnIndicesAndRegisters = returns,
        )
    }

    fun resolveAppendSpacingTargets(
        context: BytecodePatchContext,
        extensionClass: MutableClass,
    ): AppendSpacingTargets {
        data class Candidate(
            val method: MutableMethod,
            val callIndex: Int,
            val ref: MethodReference,
        )
        val candidates = mutableListOf<Candidate>()
        for (method in extensionClass.methods) {
            val insns = method.implementation?.instructions ?: continue
            insns.forEachIndexed { idx, insn ->
                if (insn.opcode != Opcode.INVOKE_INTERFACE && insn.opcode != Opcode.INVOKE_INTERFACE_RANGE) {
                    return@forEachIndexed
                }
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEachIndexed
                if (ref.parameterTypes.map { it.toString() } == listOf("I", "I", CHAR_SEQUENCE_TYPE) &&
                    ref.returnType == "Z"
                ) {
                    candidates.add(Candidate(method, idx, ref))
                }
            }
        }
        val hit = candidates.singleOrNull() ?: throw PatchException(
            "Expected exactly 1 Rambler direct-append commit call (IILjava/lang/CharSequence;)Z " +
                "in ${extensionClass.type}, found ${candidates.size}",
        )

        val pcnType = hit.ref.definingClass
        val pcnClass = context.classDefByOrNull(pcnType) ?: throw PatchException(
            "Could not resolve input connection interface $pcnType",
        )

        // Find (III)L<pdx>; on pcn where <pdx> has two ()CharSequence methods calling subSequence.
        var resolvedSurroundingMethod: String? = null
        var resolvedPdxType: String? = null
        var resolvedBefore: String? = null
        var resolvedAfter: String? = null

        for (method in pcnClass.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf("I", "I", "I")) continue
            val retType = method.returnType
            if (!retType.startsWith("L")) continue
            val pdxClass = context.classDefByOrNull(retType) ?: continue
            val pair = resolveSurroundingTextBeforeAfter(pdxClass)
            if (pair != null) {
                resolvedSurroundingMethod = method.name
                resolvedPdxType = retType
                resolvedBefore = pair.first
                resolvedAfter = pair.second
                break
            }
        }

        if (resolvedSurroundingMethod == null || resolvedPdxType == null ||
            resolvedBefore == null || resolvedAfter == null
        ) {
            throw PatchException(
                "Could not dynamically resolve surrounding-text (III) and before/after CharSequence methods from $pcnType",
            )
        }

        val callInstruction = hit.method.implementation!!.instructions[hit.callIndex]
        val (pcnReg, textReg) = when (callInstruction.opcode) {
            Opcode.INVOKE_INTERFACE -> {
                val five = callInstruction as FiveRegisterInstruction
                five.registerC to five.registerF
            }
            Opcode.INVOKE_INTERFACE_RANGE -> {
                val range = callInstruction as RegisterRangeInstruction
                range.startRegister to (range.startRegister + 3)
            }
            else -> throw PatchException("Unexpected append commit opcode ${callInstruction.opcode}")
        }
        if (pcnReg > 15 || textReg > 15) {
            throw PatchException(
                "Append commit registers exceed 4-bit invoke range: pcn=v$pcnReg, text=v$textReg",
            )
        }

        return AppendSpacingTargets(
            extensionClass = extensionClass,
            targetMethod = hit.method,
            callIndex = hit.callIndex,
            pcnRegister = pcnReg,
            textRegister = textReg,
            pcnType = pcnType,
            commitMethodName = hit.ref.name,
            surroundingMethodName = resolvedSurroundingMethod,
            pdxType = resolvedPdxType,
            beforeCursorMethodName = resolvedBefore,
            afterCursorMethodName = resolvedAfter,
        )
    }

    fun resolveActivateHookTargets(extensionClass: MutableClass): ActivateHookTargets {
        val activateMethod = extensionClass.methods.singleOrNull { method ->
            method.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO_TYPE) &&
                method.returnType == "V" &&
                method.containsString("onActivateInternal")
        } ?: throw PatchException(
            "Could not uniquely locate onActivateInternal(EditorInfo)V on ${extensionClass.type}",
        )
        val impl = activateMethod.implementation
            ?: throw PatchException("onActivateInternal ${activateMethod.name} has no body")
        if (impl.registerCount < 2) {
            throw PatchException(
                "onActivateInternal ${activateMethod.name} has unexpected register count ${impl.registerCount}",
            )
        }
        val contextField = extensionClass.instanceFields
            .firstOrNull { it.type == CONTEXT_TYPE }
            ?.name
            ?: "b"
        return ActivateHookTargets(
            activateMethod = activateMethod,
            contextField = contextField,
        )
    }

    fun resolveCommitPipelineTargets(
        context: BytecodePatchContext,
        spacing: AppendSpacingTargets,
    ): CommitPipelineTargets {
        val insns = spacing.targetMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Commit target method ${spacing.targetMethod.name} has no body")

        // Walk backward from the direct-append call (spacing.callIndex) to the `if-eqz` branch
        // that separates direct-append from diff-edit, then find the `beginBatchEdit()V` call
        // on `pcn` right before that branch. Inserting at `beginBatchIndex + 1` transforms
        // `vText` for BOTH direct-append and diff-edit paths while keeping incoming jump labels
        // pointing at `beginBatchEdit`.
        val branchIdx = ((spacing.callIndex - 1) downTo maxOf(0, spacing.callIndex - 16))
            .firstOrNull { idx -> insns[idx].opcode == Opcode.IF_EQZ }
            ?: throw PatchException(
                "Could not locate direct-append branch before callIndex=${spacing.callIndex} in " +
                    "${spacing.extensionClass.type}->${spacing.targetMethod.name}",
            )

        val beginBatchIdx = ((branchIdx - 1) downTo maxOf(0, branchIdx - 16))
            .firstOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_INTERFACE && insn.opcode != Opcode.INVOKE_INTERFACE_RANGE) {
                    return@firstOrNull false
                }
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@firstOrNull false
                if (ref.definingClass != spacing.pcnType ||
                    ref.parameterTypes.isNotEmpty() ||
                    ref.returnType != "V"
                ) {
                    return@firstOrNull false
                }
                val recvReg = when (insn) {
                    is FiveRegisterInstruction -> insn.registerC
                    is RegisterRangeInstruction -> insn.startRegister
                    else -> -1
                }
                recvReg == spacing.pcnRegister
            } ?: throw PatchException(
            "Could not locate beginBatchEdit()V on ${spacing.pcnType} before branchIdx=$branchIdx in " +
                "${spacing.extensionClass.type}->${spacing.targetMethod.name}",
        )

        val pcnClass = context.classDefByOrNull(spacing.pcnType) ?: throw PatchException(
            "Could not resolve input connection interface ${spacing.pcnType}",
        )
        val getEditorInfoMethod = pcnClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == EDITOR_INFO_TYPE
        }?.name ?: throw PatchException(
            "Could not resolve ()EditorInfo method on ${spacing.pcnType}",
        )

        val beginBatchRef = (insns[beginBatchIdx] as? ReferenceInstruction)?.reference as? MethodReference
        val beginBatchMethod = beginBatchRef?.name ?: "n"
        var performActionMethod: String? = null
        var deleteSurroundingMethod: String? = null
        var commitTextMethod: String? = null
        var endBatchMethod: String? = null
        context.classDefForEach { cls ->
            if (performActionMethod != null) return@classDefForEach
            if (!cls.interfaces.contains(spacing.pcnType)) return@classDefForEach
            val found = cls.methods.firstOrNull { method ->
                method.parameterTypes.map { it.toString() } == listOf("I") &&
                    method.returnType == "V" &&
                    method.containsString("InputConnectionWrapper.performEditorAction")
            }
            if (found != null) {
                performActionMethod = found.name
                deleteSurroundingMethod = cls.methods.firstOrNull { m ->
                    m.parameterTypes.map { it.toString() } == listOf("I", "I") &&
                        m.returnType == "V" &&
                        m.containsString("InputConnectionWrapper.deleteSurroundingText")
                }?.name
                commitTextMethod = cls.methods.firstOrNull { m ->
                    m.parameterTypes.map { it.toString() } == listOf(CHAR_SEQUENCE_TYPE, "I") &&
                        m.returnType == "V" &&
                        m.containsString("InputConnectionWrapper.commitText")
                }?.name
                // replaceTextWithStyle wraps its mutations with beginBatchEdit() / endBatchEdit().
                val replaceWithStyle = cls.methods.firstOrNull { m ->
                    m.containsString("InputConnectionWrapper.replaceTextWithStyle")
                }
                val rwsInsns = replaceWithStyle?.implementation?.instructions?.toList().orEmpty()
                val batchDelegates = rwsInsns.mapNotNull { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                        return@mapNotNull null
                    }
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                    if (ref.parameterTypes.size == 1 && ref.returnType == "V") ref else null
                }
                if (batchDelegates.size >= 2) {
                    val endDelegate = batchDelegates.last()
                    endBatchMethod = cls.methods.firstOrNull { m ->
                        m.parameterTypes.isEmpty() &&
                            m.returnType == "V" &&
                            m.name != beginBatchMethod &&
                            m.hasInstruction { insn ->
                                (insn as? ReferenceInstruction)?.reference == endDelegate
                            }
                    }?.name
                }
            }
        }
        val resolvedPerformAction = performActionMethod ?: throw PatchException(
            "Could not resolve performEditorAction(I)V implementation of ${spacing.pcnType}",
        )

        return CommitPipelineTargets(
            targetMethod = spacing.targetMethod,
            insertIndex = beginBatchIdx + 1,
            pcnRegister = spacing.pcnRegister,
            textRegister = spacing.textRegister,
            pcnGetEditorInfoMethod = getEditorInfoMethod,
            pcnPerformActionMethod = resolvedPerformAction,
            pcnBeginBatchEditMethod = beginBatchMethod,
            pcnEndBatchEditMethod = endBatchMethod ?: "u",
            pcnDeleteSurroundingMethod = deleteSurroundingMethod ?: "t",
            pcnCommitTextMethod = commitTextMethod ?: "r",
            appendedRegister = resolveAppendedRegister(insns, beginBatchIdx + 1, branchIdx),
        )
    }

    /**
     * The register that decides between inserting only the new words and replacing the whole text.
     * Gboard keeps `Optional.isPresent()` in it. Only returned if it holds that answer on every way
     * through the code, both at the hook and at the branch, as reading anything else there would
     * keep the class from loading. Counting words works without it.
     */
    internal fun resolveAppendedRegister(
        insns: List<Instruction>,
        insertIndex: Int,
        branchIndex: Int,
    ): Int? {
        if (insertIndex !in 1..branchIndex) return null
        val register = (insns.getOrNull(branchIndex) as? OneRegisterInstruction)
            ?.takeIf { it.opcode == Opcode.IF_EQZ }
            ?.registerA ?: return null
        val presentIdx = (insertIndex - 1 downTo 0).firstOrNull { idx ->
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "isPresent" && ref.returnType == "Z" &&
                ref.parameterTypes.isEmpty() && ref.definingClass.endsWith("/util/Optional;")
        } ?: return null
        val answerIdx = presentIdx + 1
        if (insns[answerIdx].opcode != Opcode.MOVE_RESULT) return null

        val addresses = IntArray(insns.size)
        for (idx in 1 until insns.size) addresses[idx] = addresses[idx - 1] + insns[idx - 1].codeUnits
        val indexAt = addresses.withIndex().associate { (idx, address) -> address to idx }
        fun nextOf(idx: Int): List<Int> {
            val insn = insns[idx]
            val next = mutableListOf<Int>()
            if (insn.opcode.canContinue()) next.add(idx + 1)
            if (insn is OffsetInstruction) {
                val target = indexAt[addresses[idx] + insn.codeOffset]
                val payload = target?.let { insns[it] } as? SwitchPayload
                if (payload != null) {
                    payload.switchElements.mapNotNullTo(next) { indexAt[addresses[idx] + it.offset] }
                } else if (target != null) {
                    next.add(target)
                }
            }
            return next
        }

        // Follows every way from the answer to the branch. The value is the registers that hold the
        // answer there whichever way was taken.
        val region = answerIdx..branchIndex
        val holding = arrayOfNulls<Set<Int>>(insns.size)
        val open = ArrayDeque<Int>()
        fun reach(idx: Int, registers: Set<Int>) {
            if (idx !in region) return
            val known = holding[idx]
            val merged = known?.intersect(registers) ?: registers
            if (merged != known) {
                holding[idx] = merged
                open.add(idx)
            }
        }
        reach(answerIdx, emptySet())
        for (idx in insns.indices) {
            // Code that gets in without asking for the answer, and error handlers, don't have it.
            if (idx !in region && idx != presentIdx) nextOf(idx).forEach { reach(it, emptySet()) }
            if (idx in region && insns[idx].opcode == Opcode.MOVE_EXCEPTION) reach(idx, emptySet())
        }
        while (open.isNotEmpty()) {
            val idx = open.removeFirst()
            val insn = insns[idx]
            val before = holding[idx].orEmpty()
            var after = before
            if (insn is OneRegisterInstruction && insn.opcode.setsRegister()) {
                after = after - insn.registerA
                if (insn.opcode.setsWideRegister()) after = after - (insn.registerA + 1)
                val isCopy = insn is TwoRegisterInstruction && insn.registerB in before &&
                    (insn.opcode == Opcode.MOVE || insn.opcode == Opcode.MOVE_FROM16 ||
                        insn.opcode == Opcode.MOVE_16)
                if (idx == answerIdx || isCopy) after = after + insn.registerA
            }
            nextOf(idx).forEach { reach(it, after) }
        }
        return register.takeIf {
            holding[insertIndex]?.contains(it) == true && holding[branchIndex]?.contains(it) == true
        }
    }

    fun resolveVoiceLifecycleTargets(
        context: BytecodePatchContext,
        extensionClass: MutableClass,
    ): VoiceLifecycleTargets {
        val onVoiceStart = extensionClass.methods.singleOrNull { method ->
            method.returnType == "V" &&
                method.containsString("onVoiceStart")
        } ?: throw PatchException(
            "Could not uniquely locate onVoiceStart(...)V on ${extensionClass.type}",
        )
        val onListeningStop = extensionClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.containsString("onListeningStop")
        } ?: throw PatchException(
            "Could not uniquely locate onListeningStop()V on ${extensionClass.type}",
        )

        val onVoiceStop = extensionClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.containsString("onVoiceStop")
        }
        val onVoiceStopInactiveIdx = onVoiceStop?.findStringInstructionIndex(
            "onVoiceStop called after extension inactivation.",
        )
        val onVoiceStopAutoRetryIdx = onVoiceStop?.findStringInstructionIndex(
            "Auto-retrying session on voice stop",
        )
        // R8 hoists the "onVoiceStop" Flogger literal before the !ag() check, while
        // "agentic_dictation_session_limit_reminder" only runs in the active branch right
        // before the auto-retry check (verified in Gboard 18.5.4 and 18.6.10).
        val onVoiceStopActiveIdx = onVoiceStop?.findStringInstructionIndex(
            "agentic_dictation_session_limit_reminder",
        ) ?: onVoiceStop?.findStringInstructionIndexInRange(
            value = "onVoiceStop",
            afterExclusive = onVoiceStopInactiveIdx,
            beforeExclusive = onVoiceStopAutoRetryIdx,
        )

        val onVoiceError = extensionClass.methods.singleOrNull { method ->
            method.parameterTypes.size == 1 &&
                method.returnType == "V" &&
                method.containsString("onVoiceError")
        }
        val onVoiceErrorInactiveIdx = onVoiceError?.findStringInstructionIndex(
            "onVoiceError called after extension inactivation.",
        )
        val onVoiceErrorPendingRetryIdx = onVoiceError?.findStringInstructionIndex(
            "Pending auto-retry on voice error: %s",
        )

        val abortVoiceSession = extensionClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.containsString("Aborting Jetson session.")
        }
        val abortVoiceSessionActiveIdx = abortVoiceSession?.findStringInstructionIndex(
            "Aborting Jetson session.",
        )

        val voiceSoundManagerPlay = resolveVoiceSoundManagerPlayMethod(context)

        return VoiceLifecycleTargets(
            onVoiceStartMethod = onVoiceStart,
            onListeningStopMethod = onListeningStop,
            onVoiceStopMethod = onVoiceStop,
            onVoiceStopActiveStringIndex = onVoiceStopActiveIdx,
            onVoiceStopAutoRetryStringIndex = onVoiceStopAutoRetryIdx,
            onVoiceErrorMethod = onVoiceError,
            onVoiceErrorInactiveStringIndex = onVoiceErrorInactiveIdx,
            onVoiceErrorPendingRetryStringIndex = onVoiceErrorPendingRetryIdx,
            abortVoiceSessionMethod = abortVoiceSession,
            abortVoiceSessionActiveStringIndex = abortVoiceSessionActiveIdx,
            voiceSoundManagerPlayMethod = voiceSoundManagerPlay,
        )
    }

    private fun resolveVoiceSoundManagerPlayMethod(context: BytecodePatchContext): MutableMethod? {
        var matchedClassType: String? = null
        context.classDefForEach { cls ->
            if (matchedClassType != null) return@classDefForEach
            val strings = cls.collectStrings()
            if ("com/google/android/libraries/inputmethod/voice/VoiceSoundManager" in strings &&
                "VoiceSoundManager.java" in strings
            ) {
                matchedClassType = cls.type
            }
        }
        val clsType = matchedClassType ?: return null
        val mutableCls = context.mutableClassDefBy(clsType)
        return mutableCls.methods.singleOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.parameterTypes.map { it.toString() } == listOf("I") &&
                method.returnType == "V" &&
                (method.containsString("createAndWriteAudioTrack") || method.containsString("playSound"))
        }
    }

    private fun MutableMethod.findStringInstructionIndex(value: String): Int? {
        val insns = implementation?.instructions ?: return null
        return insns.indices.firstOrNull { idx ->
            ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == value
        }
    }

    private fun MutableMethod.findStringInstructionIndexInRange(
        value: String,
        afterExclusive: Int?,
        beforeExclusive: Int?,
    ): Int? {
        val insns = implementation?.instructions ?: return null
        val start = if (afterExclusive != null) afterExclusive + 1 else 0
        val endExclusive = beforeExclusive ?: insns.size
        if (start >= endExclusive) return null
        return (start until endExclusive).firstOrNull { idx ->
            ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == value
        }
    }

    fun resolveLearnedFixesTargets(
        context: BytecodePatchContext,
        extensionClass: MutableClass,
    ): LearnedFixesTargets {
        var onAppInputContextChanged: MutableMethod? = null
        context.classDefForEach { cls ->
            if (onAppInputContextChanged != null) return@classDefForEach
            val match = cls.methods.firstOrNull { method ->
                (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes.first().toString().startsWith("L") &&
                    method.returnType == "V" &&
                    method.containsString("onAppInputContextChanged") &&
                    method.containsString("InputContext cleared due to: %s")
            }
            if (match != null) {
                val mutableCls = context.mutableClassDefBy(cls.type)
                onAppInputContextChanged = mutableCls.methods.firstOrNull { m ->
                    m.name == match.name &&
                        m.parameterTypes.map { it.toString() } == match.parameterTypes.map { it.toString() } &&
                        m.returnType == match.returnType
                }
            }
        }
        val onDeactivate = extensionClass.methods.singleOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.containsString("onDeactivate")
        }
        return LearnedFixesTargets(
            onAppInputContextChangedMethod = onAppInputContextChanged,
            onDeactivateMethod = onDeactivate,
        )
    }

    private fun resolveSurroundingTextBeforeAfter(pdxClass: ClassDef): Pair<String, String>? {
        var beforeMethod: String? = null
        var afterMethod: String? = null
        for (method in pdxClass.methods) {
            if (method.parameterTypes.isNotEmpty() || method.returnType != CHAR_SEQUENCE_TYPE) continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            val callsSubSequence = insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == CHAR_SEQUENCE_TYPE && ref.name == "subSequence"
            }
            if (!callsSubSequence) continue
            val callsLength = insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == CHAR_SEQUENCE_TYPE && ref.name == "length"
            }
            val passesZeroStart = insns.any { insn ->
                insn is NarrowLiteralInstruction && insn.narrowLiteral == 0
            }
            if (callsLength) {
                afterMethod = method.name
            } else if (passesZeroStart) {
                beforeMethod = method.name
            }
        }
        return if (beforeMethod != null && afterMethod != null) {
            beforeMethod to afterMethod
        } else {
            null
        }
    }

    fun resolveWaveformTargets(context: BytecodePatchContext): WaveformTargets {
        // 1. Find Rambler light-bar RuntimeShader subclass (fkm in 18.5.4).
        var shaderClassDef: ClassDef? = null
        context.classDefForEach { cls ->
            if (shaderClassDef != null) return@classDefForEach
            if (cls.superclass != RUNTIME_SHADER_TYPE) return@classDefForEach
            val strings = cls.collectStrings()
            if (strings.any { it.contains("uniform float globalAlpha;") && it.contains("featuredRoundedRect") }) {
                shaderClassDef = cls
            }
        }
        val shaderDef = shaderClassDef ?: throw PatchException(
            "Could not locate Rambler light-bar RuntimeShader class (AGSL globalAlpha/featuredRoundedRect). " +
                "This Gboard version may have refactored the Rambler light bar.",
        )

        // 2. Find light-bar Drawable subclass (fkl in 18.5.4) that owns a field of type shaderDef.type.
        var drawableClassDef: ClassDef? = null
        var drawableShaderField: String? = null
        context.classDefForEach { cls ->
            if (drawableClassDef != null) return@classDefForEach
            if (cls.superclass != DRAWABLE_TYPE) return@classDefForEach
            val field = cls.instanceFields.firstOrNull { it.type == shaderDef.type } ?: return@classDefForEach
            drawableClassDef = cls
            drawableShaderField = field.name
        }
        val foundDrawableDef = drawableClassDef ?: throw PatchException(
            "Could not locate Rambler light-bar Drawable holding ${shaderDef.type}",
        )
        val drawableClass = context.mutableClassDefBy(foundDrawableDef.type)
        val drawMethod = drawableClass.methods.singleOrNull { method ->
            method.name == "draw" &&
                method.parameterTypes.map { it.toString() } == listOf(CANVAS_TYPE) &&
                method.returnType == "V"
        } ?: throw PatchException("Could not locate draw(Canvas)V on ${drawableClass.type}")

        // Corner radius field: float instance field on drawableClass read inside draw(Canvas).
        val cornerRadiusField = drawMethod.implementation?.instructions
            ?.mapNotNull { insn ->
                if (insn.opcode != Opcode.IGET) return@mapNotNull null
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (ref?.definingClass == drawableClass.type && ref.type == "F") ref.name else null
            }
            ?.firstOrNull()
            ?: drawableClass.instanceFields.firstOrNull { it.type == "F" }?.name
            ?: throw PatchException("Could not resolve corner-radius float field on ${drawableClass.type}")

        // 3. Find speech-level method (I, <drawable>, View)V and attach method (View, <drawable>)V,
        //    plus shader processing/collapsing/exitFade/globalAlpha fields!
        var speechLevelOwner: String? = null
        var speechLevelName: String? = null
        var attachOwner: String? = null
        var attachName: String? = null
        var processingField: String? = null
        var globalAlphaField: String? = null
        var exitFadeField: String? = null
        var collapsingField: String? = null

        context.classDefForEach { cls ->
            for (method in cls.methods) {
                val params = method.parameterTypes.map { it.toString() }
                if (speechLevelOwner == null &&
                    method.returnType == "V" &&
                    params == listOf("I", drawableClass.type, VIEW_TYPE)
                ) {
                    speechLevelOwner = cls.type
                    speechLevelName = method.name
                }
                if (attachOwner == null &&
                    method.returnType == "V" &&
                    params == listOf(VIEW_TYPE, drawableClass.type)
                ) {
                    val isUiController = cls.collectStrings().contains(ABSTRACT_UI_CONTROLLER_LOG_TAG) ||
                        method.hasInstruction { insn ->
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                            ref?.definingClass == VIEW_TYPE && ref.name == "setBackground"
                        }
                    if (isUiController) {
                        attachOwner = cls.type
                        attachName = method.name
                    }
                }
                if (processingField == null &&
                    method.containsString("in_noiseRatio") &&
                    method.containsFloatLiteral(FLOAT_BITS_1_3)
                ) {
                    processingField = findTrueBooleanFieldWrite(method, shaderDef.type)
                }
                if ((globalAlphaField == null || exitFadeField == null || collapsingField == null) &&
                    method.name == "doFrame" &&
                    params == listOf("J") &&
                    method.containsString("globalAlpha") &&
                    method.referencesType(shaderDef.type)
                ) {
                    val fields = resolveShaderDoFrameFields(method, shaderDef.type)
                    if (fields != null) {
                        globalAlphaField = fields.globalAlpha
                        exitFadeField = fields.exitFade
                        collapsingField = fields.collapsing
                    }
                }
            }
        }

        val resolvedSpeechOwner = speechLevelOwner ?: throw PatchException(
            "Could not locate Rambler speech-level method (I, ${drawableClass.type}, View)V",
        )
        val resolvedAttachOwner = attachOwner ?: throw PatchException(
            "Could not locate Rambler attach method (View, ${drawableClass.type})V",
        )
        val resolvedProcessing = processingField ?: throw PatchException(
            "Could not locate processing boolean field on ${shaderDef.type}",
        )
        val resolvedGlobalAlpha = globalAlphaField ?: throw PatchException(
            "Could not locate globalAlpha float field on ${shaderDef.type}",
        )
        val resolvedExitFade = exitFadeField ?: throw PatchException(
            "Could not locate exit-fade boolean field on ${shaderDef.type}",
        )
        val resolvedCollapsing = collapsingField ?: throw PatchException(
            "Could not locate collapsing boolean field on ${shaderDef.type}",
        )

        val speechLevelMethod = context.mutableClassDefBy(resolvedSpeechOwner).methods.single {
            it.name == speechLevelName &&
                it.parameterTypes.map { p -> p.toString() } == listOf("I", drawableClass.type, VIEW_TYPE)
        }
        val attachMethod = context.mutableClassDefBy(resolvedAttachOwner).methods.single {
            it.name == attachName &&
                it.parameterTypes.map { p -> p.toString() } == listOf(VIEW_TYPE, drawableClass.type)
        }

        return WaveformTargets(
            shaderType = shaderDef.type,
            drawableClass = drawableClass,
            drawMethod = drawMethod,
            attachMethod = attachMethod,
            speechLevelMethod = speechLevelMethod,
            drawableShaderField = drawableShaderField!!,
            drawableCornerRadiusField = cornerRadiusField,
            shaderProcessingField = resolvedProcessing,
            shaderCollapsingField = resolvedCollapsing,
            shaderExitFadeField = resolvedExitFade,
            shaderGlobalAlphaField = resolvedGlobalAlpha,
        )
    }

    private data class DoFrameShaderFields(
        val globalAlpha: String,
        val exitFade: String,
        val collapsing: String,
    )

    private fun resolveShaderDoFrameFields(method: Method, shaderType: String): DoFrameShaderFields? {
        val insns = method.implementation?.instructions?.toList() ?: return null
        // 1. globalAlpha: float field on shaderType read right before setFloatUniform("globalAlpha", vReg).
        var globalAlpha: String? = null
        for (i in insns.indices) {
            val strRef = (insns[i] as? ReferenceInstruction)?.reference as? StringReference
            if (strRef?.string == "globalAlpha") {
                for (j in i until minOf(insns.size, i + 8)) {
                    val fRef = (insns[j] as? ReferenceInstruction)?.reference as? FieldReference
                    if (insns[j].opcode == Opcode.IGET && fRef?.definingClass == shaderType && fRef.type == "F") {
                        globalAlpha = fRef.name
                        break
                    }
                }
                if (globalAlpha == null) {
                    for (j in (i - 1) downTo maxOf(0, i - 6)) {
                        val fRef = (insns[j] as? ReferenceInstruction)?.reference as? FieldReference
                        if (insns[j].opcode == Opcode.IGET && fRef?.definingClass == shaderType && fRef.type == "F") {
                            globalAlpha = fRef.name
                            break
                        }
                    }
                }
                break
            }
        }
        if (globalAlpha == null) return null

        // Collect all `iget-boolean ... shaderType->field:Z` indices in order.
        val boolReads = insns.indices.mapNotNull { idx ->
            if (insns[idx].opcode != Opcode.IGET_BOOLEAN) return@mapNotNull null
            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@mapNotNull null
            if (ref.definingClass == shaderType && ref.type == "Z") idx to ref.name else null
        }

        // 2. exitFade: boolean branch guarding the write to globalAlpha (`iput ... globalAlpha`) + 166L.
        var exitFade: String? = null
        // 3. collapsing: boolean branch guarding 0.25f (0x3e800000) and 0.75f (0x3f400000) + 333L.
        var collapsing: String? = null

        for (b in boolReads.indices) {
            val (startIdx, fieldName) = boolReads[b]
            val endIdx = if (b + 1 < boolReads.size) boolReads[b + 1].first else insns.size
            val slice = insns.subList(startIdx, minOf(endIdx, startIdx + 35))
            val writesGlobalAlpha = slice.any { insn ->
                insn.opcode == Opcode.IPUT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        it.definingClass == shaderType && it.name == globalAlpha
                    } == true
            }
            val has166 = slice.any { it.literalLongValue() == 166L }
            val has025 = slice.any { it.literalIntValue() == FLOAT_BITS_0_25 }
            val has075 = slice.any { it.literalIntValue() == FLOAT_BITS_0_75 }
            if (exitFade == null && writesGlobalAlpha && has166) {
                exitFade = fieldName
            }
            if (collapsing == null && has025 && has075) {
                collapsing = fieldName
            }
        }

        return if (exitFade != null && collapsing != null) {
            DoFrameShaderFields(globalAlpha, exitFade, collapsing)
        } else {
            null
        }
    }

    private fun findTrueBooleanFieldWrite(method: Method, ownerType: String): String? {
        val insns = method.implementation?.instructions?.toList() ?: return null
        val regConstValue = mutableMapOf<Int, Int>()
        for (insn in insns) {
            when (insn.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> {
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    val lit = (insn as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
                    regConstValue[reg] = lit
                }
                Opcode.IPUT_BOOLEAN -> {
                    val two = insn as? TwoRegisterInstruction ?: continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == ownerType && ref.type == "Z" && regConstValue[two.registerA] == 1) {
                        return ref.name
                    }
                }
                else -> {
                    // Clear tracked register if overwritten by another instruction.
                    if (insn is OneRegisterInstruction && insn.opcode.setsRegister()) {
                        regConstValue.remove(insn.registerA)
                    }
                }
            }
        }
        return null
    }

    fun resolveMuseStatsTargets(
        context: BytecodePatchContext,
        agenticCtor: Method,
    ): MuseStatsTargets {
        // 1. ModuleManager load method from AgenticDictationExtension.<init>
        val moduleLoadMethod = agenticCtor.implementation?.instructions
            ?.mapNotNull { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@mapNotNull null
                if (ref.definingClass == MODULE_MANAGER_TYPE &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Class;") &&
                    ref.returnType.startsWith("L")
                ) {
                    ref.name
                } else {
                    null
                }
            }
            ?.firstOrNull()
            ?: throw PatchException("Could not resolve ModuleManager module-load method from AgenticDictationExtension.<init>")

        // 2. Locate UserFeatureCache interface (see / akof) and its feature enum (sdo / aknd)
        //    directly from the unobfuscated UserFeatureCache class (works even when R8 renames enum constants!).
        val ufcImplDef = context.classDefByOrNull(USER_FEATURE_CACHE_TYPE) ?: throw PatchException(
            "Could not locate $USER_FEATURE_CACHE_TYPE",
        )
        var ufcInterfaceDef: ClassDef? = null
        var ufcEnumDef: ClassDef? = null
        var ufcReadMethod: String? = null
        for (ifaceType in ufcImplDef.interfaces) {
            val iface = context.classDefByOrNull(ifaceType) ?: continue
            val readM = iface.methods.firstOrNull { m ->
                val params = m.parameterTypes.map { it.toString() }
                params.size == 2 &&
                    params[1] == "Ljava/lang/Class;" &&
                    params[0].startsWith("L") &&
                    m.returnType.startsWith("L") &&
                    context.classDefByOrNull(params[0])?.superclass == "Ljava/lang/Enum;"
            }
            if (readM != null) {
                ufcInterfaceDef = iface
                ufcEnumDef = context.classDefByOrNull(readM.parameterTypes[0].toString())
                ufcReadMethod = readM.name
                break
            }
        }
        val foundUfcIface = ufcInterfaceDef ?: throw PatchException(
            "Could not locate UserFeatureCache interface from $USER_FEATURE_CACHE_TYPE",
        )
        val foundUfcEnum = ufcEnumDef ?: throw PatchException(
            "Could not locate UserFeatureCache feature enum from ${foundUfcIface.type}",
        )
        val ufcEnumFromIdMethod = foundUfcEnum.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.map { it.toString() } == listOf("I") &&
                m.returnType == foundUfcEnum.type
        }?.name ?: throw PatchException(
            "Could not locate static (I)${foundUfcEnum.type} lookup method on ${foundUfcEnum.type}",
        )
        // Identify the static enum field for feature id 23 (MUSE_STATS), even if R8 renamed it.
        val museStatsFieldName = findEnumFieldForFeatureId(foundUfcEnum, 23) ?: "MUSE_STATS"

        // 3. Find caller invoking ufcInterface update (enum, Class, fn)V with a MuseStats proto class
        //    (identified by having an instance field implementing List & RandomAccess, and an element
        //    class with String fields).
        var ufcUpdateMethod: String? = null
        var functionInterfaceType: String? = null
        var museStatsDef: ClassDef? = null
        var museWordDef: ClassDef? = null
        var protoListDef: ClassDef? = null
        var museStatsWordsField: String? = null

        context.classDefForEach { cls ->
            if (museStatsDef != null) return@classDefForEach
            for (method in cls.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
                        ?: continue
                    if (ref.definingClass != foundUfcIface.type || ref.returnType != "V") continue
                    val params = ref.parameterTypes.map { it.toString() }
                    if (params.size != 3 || params[0] != foundUfcEnum.type || params[1] != "Ljava/lang/Class;") continue
                    val fnType = params[2]
                    val fnDef = context.classDefByOrNull(fnType) ?: continue
                    if (!fnDef.methods.any { it.name == "apply" && it.parameterTypes.size == 1 }) continue

                    // Look back a few instructions for `const-class <candidateStats>`
                    for (back in (i - 1) downTo maxOf(0, i - 10)) {
                        if (insns[back].opcode != Opcode.CONST_CLASS) continue
                        val candType = ((insns[back] as? ReferenceInstruction)?.reference as? TypeReference)
                            ?.type ?: continue
                        val candDef = context.classDefByOrNull(candType) ?: continue
                        val listField = candDef.instanceFields.firstOrNull { field ->
                            val fDef = context.classDefByOrNull(field.type)
                            fDef != null &&
                                fDef.interfaces.contains("Ljava/util/List;") &&
                                fDef.interfaces.contains("Ljava/util/RandomAccess;")
                        } ?: continue
                        val wordType = findProtoRepeatedElementType(candDef) ?: continue
                        val wordClass = context.classDefByOrNull(wordType) ?: continue
                        if (wordClass.instanceFields.count { it.type == STRING_TYPE } < 1) continue

                        // Verify this call site specifically passes feature 23 (MUSE_STATS enum field or fromId(23)).
                        val usesMuseStats = (maxOf(0, i - 16) until i).any { k ->
                            val insnK = insns[k]
                            val r = (insnK as? ReferenceInstruction)?.reference
                            (insnK.opcode == Opcode.SGET_OBJECT &&
                                r is FieldReference &&
                                r.definingClass == foundUfcEnum.type &&
                                r.name == museStatsFieldName) ||
                                (insnK.opcode == Opcode.INVOKE_STATIC &&
                                    r is MethodReference &&
                                    r.definingClass == foundUfcEnum.type &&
                                    r.name == ufcEnumFromIdMethod &&
                                    (maxOf(0, k - 3) until k).any { p -> insns[p].literalIntValue() == 23 })
                        }
                        if (!usesMuseStats) continue

                        ufcUpdateMethod = ref.name
                        functionInterfaceType = fnType
                        museStatsDef = candDef
                        museWordDef = wordClass
                        protoListDef = context.classDefByOrNull(listField.type)
                        museStatsWordsField = listField.name
                        break
                    }
                    if (museStatsDef != null) break
                }
                if (museStatsDef != null) break
            }
        }

        val statsClass = museStatsDef ?: throw PatchException(
            "Could not locate MUSE_STATS protobuf class & update method on ${foundUfcIface.type}",
        )
        val wordClass = museWordDef!!
        val listClass = protoListDef!!

        // On Gboard 18.8+, MuseStats has multiple repeated MuseWord lists (fields #1, #3, #4, #9, #10).
        // Speech biasing readers (NewS3Recognizer, PersonalWordList, JetsonLiteHandler) read proto field #3
        // (`b` on 18.5.4, `d` on 18.8.x). Always resolve the exact field read by Gboard's biasing pipeline.
        val resolvedBiasingWordsField = resolveMuseStatsBiasingWordsField(
            context = context,
            statsClass = statsClass,
            listType = listClass.type,
        ) ?: museStatsWordsField!!

        val extraDeleteFields = resolveMuseStatsExtraDeleteFields(
            context = context,
            statsClass = statsClass,
            listType = listClass.type,
            functionInterfaceType = functionInterfaceType!!,
            primaryWordsField = resolvedBiasingWordsField,
        )

        val statsDefaultField = statsClass.staticFields.singleOrNull { it.type == statsClass.type }?.name
            ?: throw PatchException("Could not resolve default instance field on ${statsClass.type}")
        val wordDefaultField = wordClass.staticFields.singleOrNull { it.type == wordClass.type }?.name
            ?: throw PatchException("Could not resolve default instance field on ${wordClass.type}")

        // Word spelling field: first String field name listed in wordClass's protobuf descriptor array
        val wordTextField = findFirstProtoStringField(wordClass)
            ?: wordClass.instanceFields.firstOrNull { it.type == STRING_TYPE }?.name
            ?: throw PatchException("Could not resolve word String field on ${wordClass.type}")

        val protoBaseType = statsClass.superclass ?: throw PatchException("Missing proto superclass on ${statsClass.type}")
        val protoBaseDef = context.classDefByOrNull(protoBaseType) ?: throw PatchException(
            "Could not load proto base class $protoBaseType",
        )

        val protoBuilderType = findProtoBuilderType(context, statsClass, protoBaseDef) ?: throw PatchException(
            "Could not resolve protobuf Builder class from ${statsClass.type}",
        )
        val protoBuilderDef = context.classDefByOrNull(protoBuilderType) ?: throw PatchException(
            "Could not load protobuf Builder class $protoBuilderType",
        )

        val protoParseMethod = protoBaseDef.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.map { it.toString() } == listOf(protoBaseType, "[B") &&
                m.returnType == protoBaseType
        }?.name ?: throw PatchException("Could not resolve parseFrom(proto, byte[]) on $protoBaseType")

        val protoMutableCopyMethod = protoBaseDef.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.map { it.toString() } == listOf(listClass.type) &&
                m.returnType == listClass.type
        }?.name ?: throw PatchException("Could not resolve mutableCopy(${listClass.type}) on $protoBaseType")

        // toBuilder() is the ()Builder method on protoBaseDef that also calls mergeFrom (largest code units
        // among public final ()Builder methods: l/n = 9 units, o = 12 units in 18.5.4).
        val protoToBuilderMethod = protoBaseDef.methods
            .filter { m ->
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == protoBuilderType
            }
            .maxByOrNull { it.implementation?.instructions?.sumOf { insn -> insn.codeUnits } ?: 0 }
            ?.name ?: throw PatchException("Could not resolve toBuilder() on $protoBaseType")

        val builderInstanceField = protoBuilderDef.instanceFields.singleOrNull { f ->
            f.type == protoBaseType && (f.accessFlags and AccessFlags.FINAL.value) == 0
        }?.name ?: throw PatchException("Could not resolve mutable instance field on $protoBuilderType")

        val builderCopyOnWriteMethod = protoBuilderDef.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                (m.accessFlags and AccessFlags.FINAL.value) != 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.implementation?.instructions?.firstOrNull()?.let { first ->
                    val ref = (first as? ReferenceInstruction)?.reference as? FieldReference
                    first.opcode == Opcode.IGET_OBJECT &&
                        ref?.definingClass == protoBuilderType &&
                        ref.name == builderInstanceField
                } == true &&
                m.hasInstruction { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == protoBaseType && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                }
        }?.name ?: throw PatchException("Could not resolve copyOnWrite() on $protoBuilderType")

        // build(): public final ()protoBaseType method on protoBuilderDef invoked by bridge ()Laamr;
        val builderBuildMethod = protoBuilderDef.methods
            .filter { m ->
                (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                    (m.accessFlags and AccessFlags.FINAL.value) != 0 &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == protoBaseType
            }
            .firstOrNull { m ->
                m.hasInstruction { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == protoBuilderType && ref.parameterTypes.isEmpty() && ref.returnType == protoBaseType
                }
            }?.name ?: throw PatchException("Could not resolve build() on $protoBuilderType")

        val listIsModifiableMethod = listClass.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Z"
        }?.name ?: throw PatchException("Could not resolve isModifiable()Z on ${listClass.type}")

        return MuseStatsTargets(
            moduleLoadMethod = moduleLoadMethod,
            ufcInterfaceClass = descriptorToJavaName(foundUfcIface.type),
            ufcFeatureEnumClass = descriptorToJavaName(foundUfcEnum.type),
            ufcEnumFromIdMethod = ufcEnumFromIdMethod,
            ufcReadMethod = ufcReadMethod!!,
            ufcUpdateMethod = ufcUpdateMethod!!,
            functionInterfaceClass = descriptorToJavaName(functionInterfaceType),
            museStatsClass = descriptorToJavaName(statsClass.type),
            museStatsDefaultField = statsDefaultField,
            museStatsWordsField = resolvedBiasingWordsField,
            museStatsExtraDeleteFields = extraDeleteFields.joinToString(","),
            museWordClass = descriptorToJavaName(wordClass.type),
            museWordDefaultField = wordDefaultField,
            museWordTextField = wordTextField,
            protoBaseClass = descriptorToJavaName(protoBaseType),
            protoBuilderClass = descriptorToJavaName(protoBuilderType),
            protoListClass = descriptorToJavaName(listClass.type),
            protoParseMethod = protoParseMethod,
            protoToBuilderMethod = protoToBuilderMethod,
            protoMutableCopyMethod = protoMutableCopyMethod,
            builderCopyOnWriteMethod = builderCopyOnWriteMethod,
            builderBuildMethod = builderBuildMethod,
            builderInstanceField = builderInstanceField,
            listIsModifiableMethod = listIsModifiableMethod,
        )
    }

    fun resolvePrefsTargets(
        context: BytecodePatchContext,
        extensionClass: ClassDef,
    ): PrefsTargets {
        // Inside AgenticDictationExtension, find "pref_key_always_show_agentic_dictation_onboarding"
        // and the static (Context)L<qvt>; call right before it.
        var prefsType: String? = null
        var getInstanceName: String? = null
        for (method in extensionClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val strIdx = insns.indices.firstOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? StringReference
                ref?.string == "pref_key_always_show_agentic_dictation_onboarding"
            } ?: continue
            for (back in (strIdx - 1) downTo maxOf(0, strIdx - 6)) {
                val ref = (insns[back] as? ReferenceInstruction)?.reference as? MethodReference
                    ?: continue
                if (insns[back].opcode == Opcode.INVOKE_STATIC &&
                    ref.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                    ref.returnType == ref.definingClass
                ) {
                    prefsType = ref.definingClass
                    getInstanceName = ref.name
                    break
                }
            }
            if (prefsType != null) break
        }
        val resolvedPrefsType = prefsType ?: throw PatchException(
            "Could not locate Gboard Preferences class from AgenticDictationExtension",
        )
        val prefsDef = context.classDefByOrNull(resolvedPrefsType) ?: throw PatchException(
            "Could not load Gboard Preferences class $resolvedPrefsType",
        )
        val readStringMethod = prefsDef.virtualMethods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                m.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, STRING_TYPE) &&
                m.returnType == STRING_TYPE
        }?.name ?: throw PatchException("Could not resolve readString(String, String)String on $resolvedPrefsType")

        val writeStringMethod = prefsDef.virtualMethods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                m.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, STRING_TYPE) &&
                m.returnType == "V"
        }?.name ?: throw PatchException("Could not resolve writeString(String, String)V on $resolvedPrefsType")

        return PrefsTargets(
            prefsClass = descriptorToJavaName(resolvedPrefsType),
            getInstanceMethod = getInstanceName!!,
            readStringMethod = readStringMethod,
            writeStringMethod = writeStringMethod,
        )
    }

    private fun findEnumFieldForFeatureId(enumDef: ClassDef, featureId: Int): String? {
        if (enumDef.staticFields.any { it.name == "MUSE_STATS" && it.type == enumDef.type }) {
            return "MUSE_STATS"
        }
        val clinit = enumDef.methods.firstOrNull { it.name == "<clinit>" } ?: return null
        val insns = clinit.implementation?.instructions?.toList() ?: return null
        val regInts = mutableMapOf<Int, Int>()
        for (i in insns.indices) {
            val insn = insns[i]
            val lit = insn.literalIntValue()
            if (lit != null && insn is OneRegisterInstruction) {
                regInts[insn.registerA] = lit
                continue
            }
            if (insn.opcode == Opcode.INVOKE_DIRECT) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == enumDef.type &&
                    ref.name == "<init>" &&
                    ref.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, "I", "I")
                ) {
                    val five = insn as? FiveRegisterInstruction ?: continue
                    val passedId = regInts[five.registerF]
                    if (passedId == featureId) {
                        for (j in (i + 1) until minOf(insns.size, i + 4)) {
                            if (insns[j].opcode == Opcode.SPUT_OBJECT) {
                                val fRef = (insns[j] as? ReferenceInstruction)?.reference as? FieldReference
                                if (fRef?.definingClass == enumDef.type && fRef.type == enumDef.type) {
                                    return fRef.name
                                }
                            }
                        }
                    }
                }
            }
        }
        return null
    }

    private fun resolveMuseStatsBiasingWordsField(
        context: BytecodePatchContext,
        statsClass: ClassDef,
        listType: String,
    ): String? {
        val candidateListFields = statsClass.instanceFields
            .filter { it.type == listType }
            .map { it.name }
            .toSet()
        if (candidateListFields.size <= 1) {
            return candidateListFields.firstOrNull()
        }

        // Strategy 1: Inspect Gboard's speech biasing readers directly (NewS3Recognizer,
        // PersonalWordList, JetsonLiteHandler) for the exact MuseStats list field they iterate.
        val biasingReaderMarkers = listOf(
            "Failed to read MuseStats from UFC [NewS3Recognizer]",
            "Failed to load the personal wordlist [news3]",
            "Failed to read MuseStats from UFC [JetsonLiteHandler]",
        )
        val markerHits = LinkedHashMap<String, String>()
        context.classDefForEach { cls ->
            if (markerHits.size == biasingReaderMarkers.size) return@classDefForEach
            for (method in cls.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val matchedMarker = biasingReaderMarkers.firstOrNull { marker ->
                    marker !in markerHits && method.containsString(marker)
                } ?: continue
                val readField = insns.firstNotNullOfOrNull { insn ->
                    if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        ?: return@firstNotNullOfOrNull null
                    if (ref.definingClass == statsClass.type &&
                        ref.type == listType &&
                        ref.name in candidateListFields
                    ) {
                        ref.name
                    } else {
                        null
                    }
                }
                if (readField != null) {
                    markerHits[matchedMarker] = readField
                }
            }
        }
        for (marker in biasingReaderMarkers) {
            markerHits[marker]?.let { return it }
        }

        // Strategy 2: Decode the protobuf-lite RawMessageInfo descriptor in statsClass.a(int, Object)
        // to pick proto field #3 (the canonical biasing list across 18.5.4 and 18.8.x).
        return findProtoRepeatedFieldByNumber(statsClass, candidateListFields, targetFieldNumber = 3)
    }

    private fun resolveMuseStatsExtraDeleteFields(
        context: BytecodePatchContext,
        statsClass: ClassDef,
        listType: String,
        functionInterfaceType: String,
        primaryWordsField: String,
    ): List<String> {
        val candidateListFields = statsClass.instanceFields
            .filter { it.type == listType }
            .map { it.name }
            .toSet()
        if (candidateListFields.size <= 1) {
            return emptyList()
        }

        // Locate VoiceCorrectionListFragment's delete updater lambda (implements functionInterfaceType,
        // references VoiceCorrectionListFragment, and writes all Voice-Correction-managed list fields).
        val discovered = LinkedHashSet<String>()
        context.classDefForEach { cls ->
            if (!cls.interfaces.contains(functionInterfaceType)) return@classDefForEach
            for (method in cls.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val refsFragment = insns.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    (ref is FieldReference && ref.definingClass == VOICE_CORRECTION_LIST_FRAGMENT_TYPE) ||
                        (ref is MethodReference && ref.definingClass == VOICE_CORRECTION_LIST_FRAGMENT_TYPE)
                }
                if (!refsFragment) continue
                val writtenFields = insns.mapNotNull { insn ->
                    if (insn.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        ?: return@mapNotNull null
                    if (ref.definingClass == statsClass.type &&
                        ref.type == listType &&
                        ref.name in candidateListFields
                    ) {
                        ref.name
                    } else {
                        null
                    }
                }.toSet()
                if (writtenFields.size >= 2 && primaryWordsField in writtenFields) {
                    writtenFields.filterTo(discovered) { it != primaryWordsField }
                }
            }
        }
        return discovered.sorted()
    }

    internal fun findProtoRepeatedFieldByNumber(
        statsDef: ClassDef,
        candidateListFields: Set<String>,
        targetFieldNumber: Int,
    ): String? {
        for (method in statsDef.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf("I", OBJECT_TYPE)) continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            // Collect string constants in order: the RawMessageInfo string precedes or accompanies
            // the field-name string constants placed into the Object[] descriptor array.
            val rawInfo = insns.mapNotNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
            }.firstOrNull { str ->
                str.length >= 12 && str[0].code in 0..0x1f && str.any { it.code == 0x1b }
            } ?: continue
            val fieldNamesInOrder = insns.mapNotNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
            }.filter { it in candidateListFields }
            if (fieldNamesInOrder.isEmpty()) continue

            // Scan RawMessageInfo entries starting after the 10-varint header (flags, fieldCount,
            // oneofCount, hasBitsCount, minField, maxField, numEntries, mapCount, repeatedCount,
            // checkInitialized). Each repeated message field has type 0x1B (27) and matches
            // fieldNamesInOrder sequentially.
            var pos = 0
            fun readRawVarint(): Int? {
                if (pos >= rawInfo.length) return null
                var value = rawInfo[pos++].code
                if (value < 0xD800) return value
                var result = value and 0x1FFF
                var shift = 13
                while (pos < rawInfo.length) {
                    value = rawInfo[pos++].code
                    if (value < 0xD800) {
                        return result or (value shl shift)
                    }
                    result = result or ((value and 0x1FFF) shl shift)
                    shift += 13
                }
                return null
            }
            val header = IntArray(10)
            var headerOk = true
            for (h in 0 until 10) {
                val v = readRawVarint()
                if (v == null) {
                    headerOk = false
                    break
                }
                header[h] = v
            }
            if (!headerOk) continue
            val numEntries = header[6]
            val hasBitsCount = header[3]
            var repeatedIdx = 0
            for (entry in 0 until numEntries) {
                val fieldNum = readRawVarint() ?: break
                val fieldTypeWithBits = readRawVarint() ?: break
                val fieldType = fieldTypeWithBits and 0xFF
                // Singular fields in proto2/editions (type <= 17) carry an extra hasBit slot varint.
                if (hasBitsCount > 0 && fieldType <= 17) {
                    readRawVarint() ?: break
                }
                // Message list = 27 (0x1B), Group list = 49 (0x31)
                if (fieldType == 27 || fieldType == 49) {
                    val name = fieldNamesInOrder.getOrNull(repeatedIdx)
                    if (fieldNum == targetFieldNumber && name != null) {
                        return name
                    }
                    repeatedIdx++
                }
            }
        }
        return null
    }

    private fun findProtoRepeatedElementType(statsDef: ClassDef): String? {
        for (method in statsDef.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf("I", OBJECT_TYPE)) continue
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.CONST_CLASS) {
                    val type = ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    if (type != null && type != statsDef.type) {
                        return type
                    }
                }
            }
        }
        return null
    }

    private fun findProtoBuilderType(
        context: BytecodePatchContext,
        statsDef: ClassDef,
        protoBaseDef: ClassDef,
    ): String? {
        val protoBaseType = protoBaseDef.type
        // Strategy 1: direct `new <Builder>(protoBase)` in statsDef.a(int, Object)
        for (method in statsDef.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf("I", OBJECT_TYPE)) continue
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.INVOKE_DIRECT) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref?.name == "<init>" && ref.parameterTypes.map { it.toString() } == listOf(protoBaseType)) {
                        return ref.definingClass
                    }
                }
            }
        }
        // Strategy 2: return type of protoBase's `public final ()<Builder>` method whose class
        // holds a mutable instance field of type protoBaseType.
        return protoBaseDef.methods
            .filter { m ->
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType.startsWith("L") &&
                    m.returnType != protoBaseType
            }
            .map { it.returnType }
            .distinct()
            .firstOrNull { candType ->
                val candDef = context.classDefByOrNull(candType) ?: return@firstOrNull false
                candDef.instanceFields.any { f ->
                    f.type == protoBaseType && (f.accessFlags and AccessFlags.FINAL.value) == 0
                }
            }
    }

    private fun findFirstProtoStringField(wordDef: ClassDef): String? {
        val stringFields = wordDef.instanceFields.filter { it.type == STRING_TYPE }.map { it.name }.toSet()
        for (method in wordDef.methods) {
            if (method.parameterTypes.map { it.toString() } != listOf("I", OBJECT_TYPE)) continue
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (str != null && str in stringFields) {
                    return str
                }
            }
        }
        return null
    }

    /**
     * Locates Gboard's primary {@code InputMethodService} subclass so Quick Action Chips can
     * read/transform any typed or selected text via {@code getCurrentInputConnection()} and clear
     * cleanly when the keyboard closes.
     */
    fun resolveImeLifecycleTargets(context: BytecodePatchContext): ImeLifecycleTargets? {
        val matches = mutableListOf<ClassDef>()
        context.classDefForEach { cls ->
            if (cls.superclass == "Landroid/inputmethodservice/InputMethodService;" &&
                cls.methods.any { m ->
                    m.name == "onStartInputView" &&
                        m.returnType == "V" &&
                        m.parameterTypes.map { it.toString() } ==
                        listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
                }
            ) {
                matches.add(cls)
            }
        }
        if (matches.isEmpty()) {
            return null
        }
        if (matches.size > 1) {
            throw PatchException(
                "Expected a single InputMethodService subclass with onStartInputView, found: " +
                    matches.joinToString { it.type },
            )
        }
        val serviceMutable = context.mutableClassDefBy(matches.single().type)
        val onStart = serviceMutable.methods.singleOrNull { m ->
            m.name == "onStartInputView" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } ==
                listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
        } ?: return null
        val onFinish = serviceMutable.methods.singleOrNull { m ->
            m.name == "onFinishInputView" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Z")
        }
        val (providerClass, setProviderMethod) = resolveInputConnectionProviderBinding(serviceMutable)
        return ImeLifecycleTargets(
            serviceClass = serviceMutable,
            onStartInputViewMethod = onStart,
            onFinishInputViewMethod = onFinish,
            inputConnectionProviderClass = providerClass,
            setInputConnectionProviderMethod = setProviderMethod,
        )
    }

    internal fun resolveInputConnectionProviderBinding(serviceClass: ClassDef): Pair<String, String> {
        val updateMethod = serviceClass.methods.firstOrNull { m ->
            m.parameterTypes.isNotEmpty() &&
                m.parameterTypes[0].toString().startsWith("L") &&
                m.containsString("updateInputConnectionProvider(), reset=%s")
        } ?: return "" to ""
        val providerType = updateMethod.parameterTypes[0].toString()
        val setter = serviceClass.methods.firstOrNull { m ->
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(providerType) &&
                m.hasInstruction { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null &&
                        ref.definingClass == serviceClass.type &&
                        ref.name == updateMethod.name
                }
        } ?: return "" to ""
        return descriptorToJavaName(providerType) to setter.name
    }

    /**
     * Dynamically fingerprints Gboard's Toolbar Access Point catalog, controller, and descriptor
     * builder classes (verified on both Gboard 18.5.4 and 18.8.0) so a draggable "Rambler"
     * shortcut can be registered cleanly alongside GboardWu.
     */
    fun resolveAccessPointTargets(context: BytecodePatchContext): AccessPointTargets? {
        var orderClassDef: ClassDef? = null
        var orderHelperDef: ClassDef? = null
        var controllerDef: ClassDef? = null
        var descriptorDef: ClassDef? = null
        var concreteBuilderDef: ClassDef? = null

        context.classDefForEach { cls ->
            val strings = cls.collectStrings()
            if (orderClassDef == null &&
                "AbstractAccessPointOrder.java" in strings &&
                "pref_key_access_points_showing_order" in strings
            ) {
                orderClassDef = cls
            }
            if (orderHelperDef == null &&
                "AccessPointOrderHelper.java" in strings &&
                "Invalid access points count on bar %d" in strings
            ) {
                orderHelperDef = cls
            }
            if (controllerDef == null &&
                "AccessPointsListHolderController.java" in strings &&
                "No ListHolderControllerDelegate!" in strings
            ) {
                controllerDef = cls
            }
            if (descriptorDef == null &&
                "Cannot set shortcuts after calling shortcutsBuilder()" in strings
            ) {
                descriptorDef = cls
            }
            if (concreteBuilderDef == null &&
                "Missing required properties:" in strings &&
                "Null stringId" in strings &&
                " a11yClickActionLabel" in strings
            ) {
                concreteBuilderDef = cls
            }
        }

        val orderCls = orderClassDef ?: return null
        val orderHelperCls = orderHelperDef ?: return null
        val controllerCls = controllerDef ?: return null
        val descriptorCls = descriptorDef ?: return null
        val concreteBuilderCls = concreteBuilderDef ?: return null

        val orderMutable = context.mutableClassDefBy(orderCls.type)
        val orderFactory = orderMutable.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == orderCls.type &&
                m.parameterTypes.size == 5 &&
                m.parameterTypes[0].toString() == CONTEXT_TYPE &&
                m.parameterTypes[3].toString() == m.parameterTypes[4].toString() &&
                m.parameterTypes[3].toString().startsWith("L")
        } ?: return null

        val immutableSetType = orderFactory.parameterTypes[3].toString()
        val immutableSetDef = context.classDefByOrNull(immutableSetType) ?: return null
        val immutableSetCopy = immutableSetDef.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == immutableSetType &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/util/Collection;")
        } ?: return null

        val orderHelperCatalogField = orderHelperCls.instanceFields.singleOrNull { f ->
            f.type == immutableSetType
        }?.name ?: return null

        val controllerMutable = context.mutableClassDefBy(controllerCls.type)
        val controllerCtor = controllerMutable.methods.singleOrNull { m ->
            m.name == "<init>" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == CONTEXT_TYPE
        } ?: return null
        val controllerOrderHelperField = controllerCls.instanceFields.singleOrNull { f ->
            f.type == orderHelperCls.type
        }?.name ?: return null
        val controllerRegisterMethod = controllerCls.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(descriptorCls.type, "Z")
        }?.name ?: return null

        val builderBaseType = if (concreteBuilderCls.superclass != null &&
            concreteBuilderCls.superclass != OBJECT_TYPE
        ) {
            concreteBuilderCls.superclass!!
        } else {
            concreteBuilderCls.type
        }
        val builderBaseDef = context.classDefByOrNull(builderBaseType) ?: concreteBuilderCls

        val descriptorBuilderFactory = descriptorCls.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.isEmpty() &&
                (m.returnType == builderBaseType || m.returnType == concreteBuilderCls.type)
        }?.name ?: return null

        val builderTokenMethod = concreteBuilderCls.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(STRING_TYPE) &&
                m.containsString("Null stringId")
        } ?: return null

        // Determine which String field tokenMethod writes so we identify the other String field (label)
        val tokenWrittenField = builderTokenMethod.implementation?.instructions
            ?.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IPUT_OBJECT) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (ref?.definingClass == concreteBuilderCls.type && ref.type == STRING_TYPE) {
                        ref.name
                    } else {
                        null
                    }
                } else {
                    null
                }
            }

        val builderIconField = concreteBuilderCls.instanceFields.singleOrNull { f ->
            f.type == "Landroid/graphics/drawable/Icon;"
        }?.name ?: return null

        val builderLabelField = concreteBuilderCls.instanceFields
            .filter { f -> f.type == STRING_TYPE && f.name != tokenWrittenField }
            .singleOrNull()?.name ?: return null

        val builderRunnableMethod = (builderBaseDef.methods + concreteBuilderCls.methods)
            .firstOrNull { m ->
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Runnable;")
            }?.name ?: return null

        // Prefer the non-abstract build() wrapper on the base builder (e.g. aadm.b() on 18.8.0,
        // mtm.a() on 18.5.4) so actions/params maps are finalized before constructing AccessPointDef.
        val builderBuildMethod = builderBaseDef.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == descriptorCls.type
        }?.name ?: concreteBuilderCls.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == descriptorCls.type
        }?.name ?: return null

        return AccessPointTargets(
            orderFactoryMethod = orderFactory,
            controllerConstructor = controllerCtor,
            immutableSetType = immutableSetType,
            controllerClass = descriptorToJavaName(controllerCls.type),
            controllerOrderHelperField = controllerOrderHelperField,
            controllerRegisterMethod = controllerRegisterMethod,
            orderHelperClass = descriptorToJavaName(orderHelperCls.type),
            orderHelperCatalogField = orderHelperCatalogField,
            immutableSetClass = descriptorToJavaName(immutableSetType),
            immutableSetCopyMethod = immutableSetCopy.name,
            descriptorClass = descriptorToJavaName(descriptorCls.type),
            descriptorBuilderFactoryMethod = descriptorBuilderFactory,
            builderBaseClass = descriptorToJavaName(builderBaseType),
            builderConcreteClass = descriptorToJavaName(concreteBuilderCls.type),
            builderTokenMethod = builderTokenMethod.name,
            builderRunnableMethod = builderRunnableMethod,
            builderBuildMethod = builderBuildMethod,
            builderIconField = builderIconField,
            builderLabelField = builderLabelField,
            placement = resolveToolbarPlacement(orderCls, orderHelperCls, controllerMutable),
        )
    }

    /**
     * Finds Gboard's own "drop this button at position N" and "redraw the toolbar" code by shape.
     * Returns null when anything is unclear, so an unknown Gboard keeps today's behaviour.
     */
    internal fun resolveToolbarPlacement(
        orderCls: ClassDef,
        orderHelperCls: ClassDef,
        controllerCls: MutableClass,
    ): ToolbarPlacementTargets? {
        fun Method.hasShape(returnType: String, vararg parameters: String): Boolean =
            (accessFlags and AccessFlags.STATIC.value) == 0 &&
                name != "<init>" &&
                this.returnType == returnType &&
                parameterTypes.map { it.toString() } == parameters.toList()

        fun Method.callsMethod(owner: String, target: Method): Boolean = hasInstruction { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null &&
                ref.definingClass == owner &&
                ref.name == target.name &&
                ref.returnType == target.returnType &&
                ref.parameterTypes.map { it.toString() } ==
                target.parameterTypes.map { it.toString() }
        }

        val listType = "Ljava/util/List;"
        val helperType = orderHelperCls.type
        val controllerType = controllerCls.type

        val orderField = orderHelperCls.instanceFields
            .singleOrNull { it.type == orderCls.type }?.name ?: return null
        val customizedMethod = orderCls.methods.singleOrNull { m ->
            m.hasShape("Z") && (m.accessFlags and AccessFlags.ABSTRACT.value) != 0
        }?.name ?: return null
        val countMethod = orderHelperCls.methods.singleOrNull { it.hasShape("I", "I") } ?: return null
        val saveMethod = orderHelperCls.methods.singleOrNull { it.hasShape("V", listType) }
            ?: return null

        val showMethod = controllerCls.methods.singleOrNull { m ->
            m.hasShape("V", listType) && m.callsMethod(helperType, countMethod)
        } ?: return null
        val refreshMethod = controllerCls.methods.singleOrNull { m ->
            m.hasShape("V") && m.callsMethod(controllerType, showMethod)
        } ?: return null
        val buttonsMethod = controllerCls.methods.singleOrNull { m ->
            m.hasShape(listType) && refreshMethod.callsMethod(controllerType, m)
        }?.name ?: return null
        val placeMethod = controllerCls.methods.singleOrNull { m ->
            m.hasShape("V", STRING_TYPE, "I", "Z") && m.callsMethod(helperType, saveMethod)
        }?.name ?: return null

        val showImpl = showMethod.implementation ?: return null
        val instructions = showImpl.instructions.toList()
        val hookIndex = instructions.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == listType && ref.name == "subList"
        }
        val subListCall = instructions.getOrNull(hookIndex) as? FiveRegisterInstruction ?: return null
        val controllerRegister = showImpl.registerCount - 2
        val controllerOverwritten = instructions.take(hookIndex).any { insn ->
            insn.opcode.setsRegister() &&
                (insn as? OneRegisterInstruction)?.registerA == controllerRegister
        }
        if (controllerRegister > 15 || controllerOverwritten) return null

        return ToolbarPlacementTargets(
            showMethod = showMethod,
            showHookIndex = hookIndex,
            showCountRegister = subListCall.registerE,
            placeMethod = placeMethod,
            refreshMethod = refreshMethod.name,
            buttonsMethod = buttonsMethod,
            // The other (String)V method also edits the saved order, which must stay as it is.
            removeMethod = controllerCls.methods.singleOrNull { m ->
                m.hasShape("V", STRING_TYPE) && !m.referencesType(helperType)
            }?.name,
            orderField = orderField,
            orderClass = descriptorToJavaName(orderCls.type),
            orderCustomizedMethod = customizedMethod,
            orderReloadMethod = orderHelperCls.methods.singleOrNull { it.hasShape("V") }?.name,
            orderStoreCountMethod = orderHelperCls.methods.singleOrNull { it.hasShape("V", "I") }?.name,
        )
    }

    /**
     * Dynamically fingerprints Gboard's {@code LanguagePickerExtension} ({@code Lpvd;} in 18.5.4,
     * {@code Lafzt;} in 18.8.0) and {@code AgenticDictationExtension}'s activation/trigger methods
     * so long-pressing the Spacebar toggles Rambler dictation with zero conflict against GboardWu.
     */
    fun resolveSpacebarTriggerTargets(
        context: BytecodePatchContext,
        agenticClass: MutableClass,
    ): SpacebarTriggerTargets? {
        var langPickerDef: ClassDef? = null
        context.classDefForEach { cls ->
            if (langPickerDef != null) return@classDefForEach
            val strings = cls.collectStrings()
            if ("floating_globe" in strings &&
                "space_long_press_ime_picker" in strings &&
                "LanguagePicker" in strings
            ) {
                langPickerDef = cls
            }
        }
        val foundLangPicker = langPickerDef ?: return null
        val langPickerClass = context.mutableClassDefBy(foundLangPicker.type)

        val consumeEventMethod = langPickerClass.methods.singleOrNull { m ->
            m.parameterTypes.size == 1 &&
                m.returnType == "Z" &&
                m.containsString("floating_globe") &&
                m.containsString("space") &&
                m.hasInstruction { it.literalIntValue() == -10022 }
        } ?: return null

        val eventType = consumeEventMethod.parameterTypes[0].toString()
        val eventActionField = context.classDefByOrNull(eventType)?.instanceFields?.firstOrNull { f ->
            val fieldCls = context.classDefByOrNull(f.type)
            fieldCls?.superclass == "Ljava/lang/Enum;" && "LONG_PRESS" in fieldCls.collectStrings()
        }?.name ?: "a"
        val consumeInsns = consumeEventMethod.implementation?.instructions?.toList() ?: return null

        val keyDataGetterRef = consumeInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == eventType &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType.startsWith("L")
            ) {
                ref
            } else {
                null
            }
        } ?: return null
        val keyDataType = keyDataGetterRef.returnType

        val keyDataCodeField = consumeInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET) return@firstNotNullOfOrNull null
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == keyDataType && ref.type == "I") ref.name else null
        } ?: return null

        val keyDataDataField = consumeInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == keyDataType && ref.type == OBJECT_TYPE) ref.name else null
        } ?: return null

        val extGetContextMethod = consumeInsns.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@firstNotNullOfOrNull null
            if ((ref.definingClass == langPickerClass.type ||
                    ref.definingClass == langPickerClass.superclass) &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == CONTEXT_TYPE
            ) {
                ref.name
            } else {
                null
            }
        } ?: return null

        val initialStateMethod = langPickerClass.methods.singleOrNull { m ->
            !m.name.startsWith("morpheRambler") &&
                (m.accessFlags and AccessFlags.PRIVATE.value) == 0 &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == EDITOR_INFO_TYPE &&
                m.returnType == "J" &&
                m.hasInstruction { it.literalLongValue() == 0x10000000000L }
        } ?: return null

        val agenticTriggerMethodObj = agenticClass.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "Z" &&
                m.containsString("maybeShowOnboardingOrEduAndProceed")
        } ?: return null
        val agenticTriggerMethod = agenticTriggerMethodObj.name

        // Extract UI manager field (e.g. `c:Lfkj;` / `c:Lkuh;`) and its state getter (`h()Lfkw;` / `h()Lkvc;`)
        // from the `c.h() != IDLING` guard right at the top of `agenticTriggerMethod` (`C()Z`).
        var agenticUiManagerField = "c"
        var uiManagerGetStateMethod = "h"
        val triggerInsns = agenticTriggerMethodObj.implementation?.instructions?.toList().orEmpty()
        for (i in triggerInsns.indices) {
            val insn = triggerInsns[i]
            if (insn.opcode != Opcode.IGET_OBJECT) continue
            val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (fieldRef.definingClass != agenticClass.type) continue
            val uiMgrType = fieldRef.type
            val stateCall = ((i + 1)..minOf(triggerInsns.lastIndex, i + 8)).firstNotNullOfOrNull { j ->
                val call = triggerInsns[j]
                if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    return@firstNotNullOfOrNull null
                }
                val mRef = (call as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@firstNotNullOfOrNull null
                if (mRef.definingClass == uiMgrType &&
                    mRef.parameterTypes.isEmpty() &&
                    mRef.returnType.startsWith("L") &&
                    context.classDefByOrNull(mRef.returnType)?.superclass == "Ljava/lang/Enum;"
                ) {
                    mRef.name
                } else {
                    null
                }
            }
            if (stateCall != null) {
                agenticUiManagerField = fieldRef.name
                uiManagerGetStateMethod = stateCall
                break
            }
        }

        val softKeyboardViewClass = context.classDefByOrNull(
            "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
        )?.let { skvDef ->
            context.mutableClassDefBy(skvDef.type)
        }
        val softKeyboardDispatchTouchMethod = softKeyboardViewClass?.methods?.singleOrNull { m ->
            m.name == "dispatchTouchEvent" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;") &&
                m.returnType == "Z"
        }

        val agenticConsumeMethod = agenticClass.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.parameterTypes.map { it.toString() } == listOf(eventType) &&
                m.returnType == "Z"
        } ?: return null

        val agenticIsActiveMethod = agenticConsumeMethod.implementation?.instructions
            ?.firstNotNullOfOrNull { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL &&
                    insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE
                ) {
                    return@firstNotNullOfOrNull null
                }
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@firstNotNullOfOrNull null
                if ((ref.definingClass == agenticClass.type ||
                        ref.definingClass == agenticClass.superclass) &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Z"
                ) {
                    ref.name
                } else {
                    null
                }
            } ?: return null

        val agenticAbortMethod = agenticClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType == "V" &&
                method.containsString("Aborting Jetson session.")
        }?.name.orEmpty()

        return SpacebarTriggerTargets(
            langPickerClass = langPickerClass,
            consumeEventMethod = consumeEventMethod,
            initialStateMethod = initialStateMethod,
            softKeyboardViewClass = softKeyboardViewClass,
            softKeyboardDispatchTouchMethod = softKeyboardDispatchTouchMethod,
            eventGetKeyDataMethod = keyDataGetterRef.name,
            eventActionField = eventActionField,
            keyDataCodeField = keyDataCodeField,
            keyDataDataField = keyDataDataField,
            extGetContextMethod = extGetContextMethod,
            agenticIsActiveMethod = agenticIsActiveMethod,
            agenticTriggerMethod = agenticTriggerMethod,
            agenticAbortMethod = agenticAbortMethod,
            agenticClassName = descriptorToJavaName(agenticClass.type),
            agenticUiManagerField = agenticUiManagerField,
            uiManagerGetStateMethod = uiManagerGetStateMethod,
        )
    }

    private const val ENABLE_RAMBLER_AL_TOOLBAR_FLAG = "enable_rambler_al_toolbar"
    private const val ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG =
        "enable_rambler_toolbar_at_cursor_position"

    private data class FlagFieldId(
        val definingClass: String,
        val name: String,
        val type: String,
    ) {
        fun descriptor(): String = "$definingClass->$name:$type"

        fun matches(ref: FieldReference): Boolean =
            ref.definingClass == definingClass && ref.name == name && ref.type == type
    }

    /**
     * Resolves Gboard's static flag fields for {@code enable_rambler_al_toolbar} and
     * {@code enable_rambler_toolbar_at_cursor_position} along with every bytecode read site
     * ({@code sget-object -> invoke g() -> move-result-object -> check-cast Boolean -> booleanValue -> move-result}).
     *
     * <p>Hooking at the read sites lets Rambler Enhancements offer a live toggle for Gboard's
     * native minimize-keyboard arrow without modifying GboardWu's {@code oki.g()} hook.</p>
     */
    fun resolveRamblerMinimizeButtonTargets(
        context: BytecodePatchContext,
    ): RamblerMinimizeButtonTargets? {
        var alToolbarField: FlagFieldId? = null
        var cursorPositionField: FlagFieldId? = null

        context.classDefForEach { cls ->
            if (alToolbarField != null && cursorPositionField != null) return@classDefForEach
            if (cls.type.startsWith("Ldev/")) return@classDefForEach
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val insns = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
            if (alToolbarField == null) {
                alToolbarField = findStaticFlagFieldInClinit(insns, ENABLE_RAMBLER_AL_TOOLBAR_FLAG)
            }
            if (cursorPositionField == null) {
                cursorPositionField = findStaticFlagFieldInClinit(
                    insns,
                    ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG,
                )
            }
        }

        val resolvedAlField = alToolbarField ?: return null
        val resolvedCursorField = cursorPositionField

        data class RawSite(
            val classType: String,
            val methodName: String,
            val paramTypes: List<String>,
            val returnType: String,
            val insertIndex: Int,
            val boolRegister: Int,
            val isCursorPositionFlag: Boolean,
        )

        val rawSites = mutableListOf<RawSite>()
        var alSiteCount = 0

        context.classDefForEach { cls ->
            if (cls.type.startsWith("Ldev/")) return@classDefForEach
            for (method in cls.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val paramTypes = method.parameterTypes.map { it.toString() }
                for (i in insns.indices) {
                    val sget = insns[i]
                    if (sget.opcode != Opcode.SGET_OBJECT) continue
                    val fieldRef = (sget as? ReferenceInstruction)?.reference as? FieldReference
                        ?: continue
                    val isCursor = when {
                        resolvedAlField.matches(fieldRef) -> false
                        resolvedCursorField != null && resolvedCursorField.matches(fieldRef) -> true
                        else -> continue
                    }
                    val flagReg = (sget as? OneRegisterInstruction)?.registerA ?: continue
                    val match = matchBooleanFlagGetterSequence(insns, i, flagReg) ?: continue
                    val nextInsn = insns.getOrNull(match.insertIndex)
                    val nextRef = (nextInsn as? ReferenceInstruction)?.reference as? MethodReference
                    if (nextRef != null &&
                        nextRef.definingClass == FLAG_RUNTIME_TYPE &&
                        (nextRef.name == "overrideRamblerAlToolbar" ||
                            nextRef.name == "overrideRamblerToolbarAtCursor")
                    ) {
                        if (!isCursor) alSiteCount++
                        continue
                    }
                    if (!isCursor) alSiteCount++
                    rawSites.add(
                        RawSite(
                            classType = cls.type,
                            methodName = method.name,
                            paramTypes = paramTypes,
                            returnType = method.returnType,
                            insertIndex = match.insertIndex,
                            boolRegister = match.boolRegister,
                            isCursorPositionFlag = isCursor,
                        ),
                    )
                }
            }
        }

        // Stock 18.5.4 and 18.8.3 each have 11 read sites for enable_rambler_al_toolbar
        // (RamblerUiVkController, DefaultRamblerUiManager, mode listener, WidgetViewShowingController, etc.).
        if (alSiteCount < 3 || rawSites.isEmpty()) {
            return null
        }

        val mutableClasses = mutableMapOf<String, MutableClass>()
        val resolvedSites = rawSites.mapNotNull { raw ->
            val mutableClass = mutableClasses.getOrPut(raw.classType) {
                context.mutableClassDefBy(raw.classType)
            }
            val mutableMethod = mutableClass.methods.firstOrNull { m ->
                m.name == raw.methodName &&
                    m.returnType == raw.returnType &&
                    m.parameterTypes.map { it.toString() } == raw.paramTypes
            } ?: return@mapNotNull null
            RamblerToolbarFlagReadSite(
                method = mutableMethod,
                insertIndex = raw.insertIndex,
                boolRegister = raw.boolRegister,
                isCursorPositionFlag = raw.isCursorPositionFlag,
            )
        }

        if (resolvedSites.count { !it.isCursorPositionFlag } < 3) {
            return null
        }

        return RamblerMinimizeButtonTargets(
            alToolbarFieldDescriptor = resolvedAlField.descriptor(),
            cursorPositionFieldDescriptor = resolvedCursorField?.descriptor(),
            sites = resolvedSites,
        )
    }

    private data class FlagReadMatch(
        val insertIndex: Int,
        val boolRegister: Int,
    )

    private fun findStaticFlagFieldInClinit(
        insns: List<Instruction>,
        flagName: String,
    ): FlagFieldId? {
        for (i in insns.indices) {
            val strRef = (insns[i] as? ReferenceInstruction)?.reference as? StringReference
                ?: continue
            if (strRef.string != flagName) continue

            val upper = minOf(insns.lastIndex, i + 8)
            var flagObjType: String? = null
            var flagObjReg: Int? = null
            for (j in (i + 1)..upper) {
                val insn = insns[j]
                if (flagObjType == null &&
                    (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE)
                ) {
                    val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (mRef != null &&
                        mRef.parameterTypes.firstOrNull()?.toString() == STRING_TYPE &&
                        mRef.returnType.startsWith("L") &&
                        mRef.returnType != STRING_TYPE
                    ) {
                        val move = insns.getOrNull(j + 1)
                        if (move?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                            flagObjType = mRef.returnType
                            flagObjReg = (move as? OneRegisterInstruction)?.registerA
                        }
                    }
                    continue
                }
                if (flagObjType != null && insn.opcode == Opcode.SPUT_OBJECT) {
                    val reg = (insn as? OneRegisterInstruction)?.registerA
                    val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (fRef != null &&
                        fRef.type == flagObjType &&
                        (flagObjReg == null || reg == flagObjReg)
                    ) {
                        return FlagFieldId(fRef.definingClass, fRef.name, fRef.type)
                    }
                }
            }
        }
        return null
    }

    private fun matchBooleanFlagGetterSequence(
        insns: List<Instruction>,
        sgetIndex: Int,
        flagReg: Int,
    ): FlagReadMatch? {
        val searchEnd = minOf(insns.lastIndex - 4, sgetIndex + 3)
        for (j in (sgetIndex + 1)..searchEnd) {
            val call = insns[j]
            if (call.opcode != Opcode.INVOKE_INTERFACE &&
                call.opcode != Opcode.INVOKE_INTERFACE_RANGE &&
                call.opcode != Opcode.INVOKE_VIRTUAL &&
                call.opcode != Opcode.INVOKE_VIRTUAL_RANGE
            ) {
                continue
            }
            val getterRef = (call as? ReferenceInstruction)?.reference as? MethodReference
                ?: continue
            if (getterRef.parameterTypes.isNotEmpty() || getterRef.returnType != OBJECT_TYPE) {
                continue
            }
            val receiverReg = when (call) {
                is FiveRegisterInstruction -> if (call.registerCount == 1) call.registerC else -1
                is RegisterRangeInstruction -> if (call.registerCount == 1) call.startRegister else -1
                else -> -1
            }
            if (receiverReg != flagReg) continue

            val moveObj = insns[j + 1]
            if (moveObj.opcode != Opcode.MOVE_RESULT_OBJECT) continue
            val objReg = (moveObj as? OneRegisterInstruction)?.registerA ?: continue

            val cast = insns[j + 2]
            if (cast.opcode != Opcode.CHECK_CAST) continue
            val castReg = (cast as? OneRegisterInstruction)?.registerA ?: continue
            val castType = ((cast as? ReferenceInstruction)?.reference as? TypeReference)?.type
            if (castReg != objReg || castType != "Ljava/lang/Boolean;") continue

            val unbox = insns[j + 3]
            if (unbox.opcode != Opcode.INVOKE_VIRTUAL && unbox.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                continue
            }
            val unboxRef = (unbox as? ReferenceInstruction)?.reference as? MethodReference
                ?: continue
            if (unboxRef.definingClass != "Ljava/lang/Boolean;" ||
                unboxRef.name != "booleanValue" ||
                unboxRef.parameterTypes.isNotEmpty() ||
                unboxRef.returnType != "Z"
            ) {
                continue
            }
            val unboxReg = when (unbox) {
                is FiveRegisterInstruction -> if (unbox.registerCount == 1) unbox.registerC else -1
                is RegisterRangeInstruction -> if (unbox.registerCount == 1) unbox.startRegister else -1
                else -> -1
            }
            if (unboxReg != objReg) continue

            val moveBool = insns[j + 4]
            if (moveBool.opcode != Opcode.MOVE_RESULT) continue
            val boolReg = (moveBool as? OneRegisterInstruction)?.registerA ?: continue
            return FlagReadMatch(insertIndex = j + 5, boolRegister = boolReg)
        }
        return null
    }

    fun resolveCollapsedWidgetThemeTargets(
        context: BytecodePatchContext,
    ): CollapsedWidgetThemeTargets? {
        val widgetClassDef = context.classDefByOrNull(WIDGET_SOFT_KEYBOARD_VIEW_TYPE) ?: return null
        val widgetClass = context.mutableClassDefBy(widgetClassDef.type)
        val onLayout = widgetClass.methods.firstOrNull { method ->
            method.name == "onLayout" &&
                method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf("Z", "I", "I", "I", "I")
        } ?: return null

        val insns = onLayout.implementation?.instructions?.toList() ?: return null
        val superIdx = insns.indices.firstOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_SUPER && insn.opcode != Opcode.INVOKE_SUPER_RANGE) {
                return@firstOrNull false
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "onLayout" &&
                ref.parameterTypes.map { it.toString() } == listOf("Z", "I", "I", "I", "I")
        }
        val insertIndex = if (superIdx != null) superIdx + 1 else 0

        val (bgMethod, fgMethod) = resolveStyledInflaterColorMethods(context)
        return CollapsedWidgetThemeTargets(
            widgetOnLayoutMethod = onLayout,
            insertIndex = insertIndex,
            styledInflaterBgColorMethod = bgMethod,
            styledInflaterFgColorMethod = fgMethod,
        )
    }

    fun resolveRamblerCloseButtonTargets(context: BytecodePatchContext): RamblerCloseButtonTargets? {
        val viewGroupType = "Landroid/view/ViewGroup;"
        val runnableType = "Ljava/lang/Runnable;"
        var controllerType: String? = null
        context.classDefForEach { cls ->
            if (controllerType != null || !AccessFlags.ABSTRACT.isSet(cls.accessFlags)) {
                return@classDefForEach
            }
            if (cls.instanceFields.none { it.type == runnableType }) return@classDefForEach
            if (cls.methods.any { it.containsString("ramble_close") && it.containsString("push_to_ramble") }) {
                controllerType = cls.type
            }
        }
        val controller = context.mutableClassDefBy(controllerType ?: return null)
        val resetKeys = controller.methods.singleOrNull {
            it.containsString("ramble_close") && it.containsString("push_to_ramble")
        } ?: return null
        val stateType = resetKeys.parameterTypes.firstOrNull()?.toString() ?: return null
        val stateClass = context.classDefByOrNull(stateType) ?: return null
        if (stateClass.superclass != "Ljava/lang/Enum;" ||
            !stateClass.collectStrings().containsAll(listOf("IDLING", "WAITING", "LISTENING", "PROCESSING"))
        ) return null

        val fields = controller.instanceFields
        val state = fields.singleOrNull { it.type == stateType } ?: return null
        val root = fields.singleOrNull { it.type == viewGroupType } ?: return null
        val waveform = fields.singleOrNull {
            it.type == VIEW_TYPE && AccessFlags.PROTECTED.isSet(it.accessFlags)
        } ?: return null
        val cancel = fields.singleOrNull { it.type == runnableType } ?: return null

        fun Instruction.writes(field: FieldReference): Boolean =
            opcode == Opcode.IPUT_OBJECT && (this as? ReferenceInstruction)?.reference == field

        val bind = controller.methods.singleOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf(viewGroupType) &&
                it.hasInstruction { insn -> insn.writes(root) }
        } ?: return null
        val unbind = controller.methods.singleOrNull {
            it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                it.hasInstruction { insn -> insn.writes(root) }
        } ?: return null

        // The base controller binds the minimize/expand slot first and the microphone slot second.
        val bindInsns = bind.implementation?.instructions?.toList() ?: return null
        val anchorLookup = bindInsns.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "findViewById" && ref.returnType == VIEW_TYPE
        }
        val anchorGetter = (bindInsns.getOrNull(anchorLookup - 2) as? ReferenceInstruction)
            ?.reference as? MethodReference ?: return null
        if (anchorGetter.definingClass != controller.type || anchorGetter.returnType != "I" ||
            anchorGetter.parameterTypes.isNotEmpty()
        ) return null

        // The second findViewById in bind() resolves the right-side microphone / tick button (y()).
        val rightLookup = bindInsns.drop(anchorLookup + 1).indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "findViewById" && ref.returnType == VIEW_TYPE
        }.let { if (it >= 0) it + anchorLookup + 1 else -1 }
        val rightAnchorGetter = if (rightLookup >= 2) {
            ((bindInsns.getOrNull(rightLookup - 2) as? ReferenceInstruction)
                ?.reference as? MethodReference)?.takeIf {
                it.definingClass == controller.type &&
                    it.returnType == "I" &&
                    it.parameterTypes.isEmpty()
            }
        } else {
            null
        }

        val stateMethods = controller.methods.filter { method ->
            method.name != "<init>" && method.hasInstruction { it.writes(state) }
        }
        if (stateMethods.isEmpty()) return null
        return RamblerCloseButtonTargets(
            controller, root, waveform, state, cancel, anchorGetter, rightAnchorGetter,
            bind, unbind, stateMethods,
        )
    }

    fun resolveAccessoryModeTargets(context: BytecodePatchContext): AccessoryModeTargets? {
        var modeClass: ClassDef? = null
        context.classDefForEach { cls ->
            if (modeClass != null || cls.type.startsWith("Ldev/")) return@classDefForEach
            val strings = cls.collectStrings()
            if (strings.contains("AccessoryInputModeNotification") &&
                strings.contains("AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify") &&
                strings.contains("AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify")
            ) {
                modeClass = cls
            }
        }
        return resolveAccessoryModeTargetsFromModeClass(modeClass ?: return null) { type ->
            context.classDefByOrNull(type)
        }
    }

    internal fun resolveAccessoryModeTargetsFromModeClass(
        modeClass: ClassDef,
        classLookup: (String) -> ClassDef?,
    ): AccessoryModeTargets? {
        val startModeMethod = modeClass.methods.firstOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[1].toString() == "Z" &&
                method.containsString("AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify")
        } ?: return null
        val endModeMethod = modeClass.methods.firstOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "V" &&
                method.containsString("AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify")
        } ?: return null

        val enumType = startModeMethod.parameterTypes[0].toString()
        val enumClass = classLookup(enumType) ?: return null
        val clinitInsns = enumClass.methods.firstOrNull { it.name == "<clinit>" }
            ?.implementation?.instructions?.toList() ?: return null
        val ramblerStrIdx = clinitInsns.indexOfFirst { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "RAMBLER"
        }
        if (ramblerStrIdx < 0) return null
        var ramblerField: FieldReference? = null
        for (i in (ramblerStrIdx + 1)..minOf(ramblerStrIdx + 8, clinitInsns.lastIndex)) {
            val insn = clinitInsns[i]
            if (insn.opcode == Opcode.SPUT_OBJECT) {
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (ref != null && ref.definingClass == enumType && ref.type == enumType) {
                    ramblerField = ref
                    break
                }
            }
        }
        val targetField = ramblerField ?: return null

        fun Method.readsFieldAndCalls(field: FieldReference, target: MethodReference): Boolean {
            if (!AccessFlags.STATIC.isSet(accessFlags) ||
                returnType != "V" ||
                parameterTypes.isNotEmpty()
            ) {
                return false
            }
            var readsField = false
            var callsTarget = false
            val insns = implementation?.instructions ?: return false
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference
                if (insn.opcode == Opcode.SGET_OBJECT && ref == field) {
                    readsField = true
                } else if (insn.opcode == Opcode.INVOKE_STATIC && ref == target) {
                    callsTarget = true
                }
            }
            return readsField && callsTarget
        }

        val minimizeMethod = modeClass.methods.firstOrNull {
            it.readsFieldAndCalls(targetField, startModeMethod)
        } ?: return null
        val expandMethod = modeClass.methods.firstOrNull {
            it.readsFieldAndCalls(targetField, endModeMethod)
        } ?: return null
        return AccessoryModeTargets(
            modeClassName = descriptorToJavaName(modeClass.type),
            minimizeMethodName = minimizeMethod.name,
            expandMethodName = expandMethod.name,
        )
    }

    private fun resolveStyledInflaterColorMethods(
        context: BytecodePatchContext,
    ): Pair<String, String> {
        var styledInflaterClass: ClassDef? = null
        var bgHelperClass: ClassDef? = null
        context.classDefForEach { classDef ->
            if (classDef.type.startsWith("Ldev/")) return@classDefForEach
            if (styledInflaterClass == null &&
                classDef.methods.any { it.containsString("StyledLayoutInflater.applyStyles") }
            ) {
                styledInflaterClass = classDef
            }
            if (bgHelperClass == null &&
                classDef.methods.any { it.containsString("inflateBackgroundColorFromTag(...)") }
            ) {
                bgHelperClass = classDef
            }
        }
        val inflater = styledInflaterClass ?: return "" to ""
        val bgWrapperMethodName = bgHelperClass?.let(::findInflateBgColorWrapperMethodName)
        val twoArgColorMethods = inflater.methods.filter { method ->
            method.returnType == COLOR_STATE_LIST_TYPE &&
                method.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, "I")
        }
        if (twoArgColorMethods.isEmpty()) return "" to ""

        val bgWrapper = twoArgColorMethods.firstOrNull { it.name == bgWrapperMethodName }
            ?: return "" to ""
        val fgWrapper = twoArgColorMethods.firstOrNull { it.name != bgWrapper.name }

        val bgSingle = extractSingleArgColorLookupMethod(bgWrapper).orEmpty()
        val fgSingle = fgWrapper?.let(::extractSingleArgColorLookupMethod).orEmpty()
        return bgSingle to fgSingle
    }

    private fun findInflateBgColorWrapperMethodName(helperClass: ClassDef): String? {
        for (method in helperClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val markerIdx = insns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "inflateBackgroundColorFromTag(...)"
            }
            if (markerIdx < 0) continue
            for (i in markerIdx - 1 downTo 0) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_INTERFACE &&
                    insn.opcode != Opcode.INVOKE_INTERFACE_RANGE &&
                    insn.opcode != Opcode.INVOKE_VIRTUAL &&
                    insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE
                ) {
                    continue
                }
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: continue
                if (ref.returnType == COLOR_STATE_LIST_TYPE &&
                    ref.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, "I")
                ) {
                    return ref.name
                }
            }
        }
        return null
    }

    private fun extractSingleArgColorLookupMethod(method: Method): String? {
        val insns = method.implementation?.instructions ?: return null
        for (insn in insns) {
            if (insn.opcode != Opcode.INVOKE_INTERFACE &&
                insn.opcode != Opcode.INVOKE_INTERFACE_RANGE &&
                insn.opcode != Opcode.INVOKE_VIRTUAL &&
                insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE
            ) {
                continue
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.returnType == COLOR_STATE_LIST_TYPE &&
                ref.parameterTypes.map { it.toString() } == listOf(STRING_TYPE)
            ) {
                return ref.name
            }
        }
        return null
    }

    private fun descriptorToJavaName(descriptor: String): String {
        require(descriptor.startsWith("L") && descriptor.endsWith(";")) {
            "Expected class descriptor, got $descriptor"
        }
        return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
    }

    private fun BytecodePatchContext.classDefByOrNull(type: String): ClassDef? =
        runCatching { classDefBy(type) }.getOrNull()

    private fun ClassDef.collectStrings(): Set<String> {
        val result = mutableSetOf<String>()
        for (method in methods) {
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference as? StringReference
                if (ref != null) result.add(ref.string)
            }
        }
        return result
    }

    private fun Method.hasInstruction(predicate: (Instruction) -> Boolean): Boolean =
        implementation?.instructions?.any(predicate) == true

    private fun Method.containsString(needle: String): Boolean = hasInstruction { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == needle
    }

    private fun Method.containsFloatLiteral(bits: Int): Boolean = hasInstruction { insn ->
        insn.literalIntValue() == bits
    }

    private fun Method.referencesType(typeDescriptor: String): Boolean = hasInstruction { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference
        (ref is TypeReference && ref.type == typeDescriptor) ||
            (ref is FieldReference && (ref.definingClass == typeDescriptor || ref.type == typeDescriptor)) ||
            (ref is MethodReference && ref.definingClass == typeDescriptor)
    }

    private fun Instruction.literalIntValue(): Int? =
        (this as? NarrowLiteralInstruction)?.narrowLiteral

    private fun Instruction.literalLongValue(): Long? = when (this) {
        is WideLiteralInstruction -> wideLiteral
        is NarrowLiteralInstruction -> narrowLiteral.toLong()
        else -> null
    }
}
