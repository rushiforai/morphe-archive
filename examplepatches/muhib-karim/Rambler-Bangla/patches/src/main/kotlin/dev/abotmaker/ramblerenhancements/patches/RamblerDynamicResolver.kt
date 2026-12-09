package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
    val resolvedValueRegister: Int,
    val insertIndex: Int,
)

internal data class HiddenFlagOverrideTargets(
    val factoryClass: String,
    val priorityClass: String,
    val writerFactoryMethod: String,
    val setBoolMethod: String,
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
    // Android 10-12 host: Gboard's controller skips its RuntimeShader light bar below API 33.
    val legacyControllerType: String,
    val legacyViewField: String,
    val legacyStartMethod: MutableMethod,
    val legacyLevelMethod: MutableMethod,
    val legacyProcessingMethod: MutableMethod,
    val legacyDoneMethod: MutableMethod,
    val legacyCloseMethod: MutableMethod,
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
)

internal data class SessionBundleTargets(
    val bundleMethod: MutableMethod,
    val contextField: String,
    val editorInfoField: String,
    val returnIndicesAndRegisters: List<Pair<Int, Int>>,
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

internal data class AccessPointTargets(
    val orderFactoryMethod: MutableMethod,
    val controllerOwnerClass: MutableClass,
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
    val agenticClassName: String,
    val agenticUiManagerField: String,
    val uiManagerGetStateMethod: String,
)

internal data class VoiceOrbTargets(
    val computeInsetsMethod: MutableMethod,
    val configurationChangedMethod: MutableMethod?,
    val accessPointsPanelMeasureMethod: MutableMethod?,
    val imeManagerClass: String,
    val imeManagerGetInstance: String,
    val imeManagerGetCurrent: String,
    val imeManagerSwitch: String,
    val enabledEntriesClass: String,
    val enabledEntriesMethod: String,
    val switchSourceClass: String,
    val switchSourceField: String,
    val nativeToolbarClass: String,
    val nativeToolbarOpen: String,
    val nativeToolbarClose: String,
    val ramblerUiModeSelectMethod: MutableMethod? = null,
    val ramblerUiVkAreaEnumType: String? = null,
    val ramblerUiVkAreaEnumField: String? = null,
)

internal data class NativeVoiceToolbarRamblerFixTargets(
    val listenerMethod: MutableMethod,
    val insertIndex: Int,
    val skipTargetIndex: Int,
    val currentModeRegister: Int,
    val startedRegister: Int,
    val facilitatorRegister: Int,
    val voiceEnumRegister: Int,
    val modeEnumType: String,
    val ramblerEnumField: String,
    val facilitatorType: String,
    val facilitatorModeField: String,
)

internal data class VoiceToolbarParityTargets(
    val launchVoiceMethod: MutableMethod,
    val launchConstIndex: Int,
    val launchKeyCodeRegister: Int,
    val launchEventMoveResultIndex: Int,
    val launchEventRegister: Int,
    val ramblerSelectorClass: String,
    val ramblerSelectorMethod: String,
    val eventSourceField: String,
    val accessPointSourceClass: String,
    val accessPointSourceField: String,
    val widgetRamblerIdleMethod: MutableMethod?,
    val widgetBaseControllerType: String?,
    val widgetBaseStateField: String?,
    val widgetBaseStateType: String?,
    val modeNotificationClass: String,
    val modeNotificationGetMethod: String,
    val modeNotificationListField: String,
    val modeNotificationIsRamblerMethod: String,
    val modeNotificationEndRamblerMethod: String,
    val modeNotificationOpenVoiceMethod: String,
    val modeEnumClass: String,
    val modeEnumVoiceField: String,
)

internal data class UndoExtensionTargets(
    val undoExtensionClass: MutableClass,
    val undoExtensionCtor: MutableMethod,
    val undoExtensionClassName: String,
    val undoStackFieldName: String,
    val undoSuspendedFieldName: String,
    val undoStepMethodName: String,
    val undoStackGetRangeMethodName: String,
    val undoRangeOlderFieldName: String,
    val undoRangeNewerFieldName: String,
    val undoRangeCurrentIdFieldName: String,
    val softKeyboardViewClass: MutableClass,
)

internal data class BluetoothAudioTargets(
    val micStreamCtor: MutableMethod?,
    val micStreamStartRecordingIndex: Int,
    val micStreamAudioRecordRegister: Int,
    val voiceInputUtilsClass: MutableClass?,
    val isBluetoothMicEnabledMethod: MutableMethod?,
    val audioFocusHandlerClass: MutableClass?,
    val requestFocusMethod: MutableMethod?,
    val requestFocusTimeoutConstIndex: Int,
    val requestFocusTimeoutRegister: Int,
    val releaseFocusMethod: MutableMethod?,
    val releaseFocusClearCallIndex: Int,
    val releaseFocusAudioManagerRegister: Int,
) {
    fun hasAnyHook(): Boolean =
        micStreamCtor != null ||
            isBluetoothMicEnabledMethod != null ||
            requestFocusMethod != null ||
            releaseFocusMethod != null
}

internal data class PerAppAutocorrectTargets(
    val latinImeClass: MutableClass,
    val shouldAutoCorrectMethod: MutableMethod,
)

internal object RamblerDynamicResolver {
    private const val CONTEXT_TYPE = "Landroid/content/Context;"
    private const val INTENT_TYPE = "Landroid/content/Intent;"
    private const val BUNDLE_TYPE = "Landroid/os/Bundle;"
    private const val EDITOR_INFO_TYPE = "Landroid/view/inputmethod/EditorInfo;"
    private const val ANDROIDX_PREFERENCE_TYPE = "Landroidx/preference/Preference;"
    private const val VIEW_TYPE = "Landroid/view/View;"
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
    private const val VOICE_CORRECTION_LIST_FRAGMENT_TYPE =
        "Lcom/google/android/apps/inputmethod/libs/agenticdictation/settings/VoiceCorrectionListFragment;"
    private const val ACCESS_POINTS_PANEL_TYPE =
        "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;"
    private const val INPUT_METHOD_SERVICE_TYPE =
        "Landroid/inputmethodservice/InputMethodService;"
    private const val INPUT_METHOD_SERVICE_INSETS_TYPE =
        "Landroid/inputmethodservice/InputMethodService\$Insets;"
    private const val CONFIGURATION_TYPE = "Landroid/content/res/Configuration;"
    private const val INPUT_VIEW_TYPE =
        "Lcom/google/android/libraries/inputmethod/inputview/InputView;"

    private const val AGENTIC_EXTENSION_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension"
    private const val ABSTRACT_UI_CONTROLLER_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/AbstractRamblerUiController"
    private const val DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager"
    private const val FLAG_FACTORY_LOG_TAG =
        "com/google/android/libraries/inputmethod/flag/FlagFactory"

    private const val FLOAT_BITS_0_25 = 0x3e800000
    private const val FLOAT_BITS_0_75 = 0x3f400000
    private const val FLOAT_BITS_1_3 = 0x3fa66666

    private data class RamblerUiModeSelectMatch(
        val ownerType: String,
        val method: Method,
        val vkAreaEnumType: String,
        val vkAreaEnumField: String,
    )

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

        return PreferenceLaunchTargets(
            preferenceClass = prefClass,
            performClickMethod = performClick,
            contextField = contextField,
            intentField = intentField,
        )
    }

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
                    (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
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

        return FlagTargets(
            flagClass = flagClass,
            flagNameField = flagNameField,
            recomputeMethod = recomputeMethod,
            notifyMethod = notifyMethod,
            resolvedValueRegister = resolvedValueReg,
            insertIndex = insertIndex,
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

    /**
     * Dynamically fingerprints Gboard's native OVERRIDE flag-writer pipeline
     * ({@code FlagFactory.getWriter(FlagPriority.OVERRIDE).setBoolean(String, boolean)} —
     * {@code okf.g(olk.OVERRIDE) -> okp/okq.e(String, boolean)} in 18.5.4) with zero hardcoded
     * obfuscated names. Returns {@code null} (fail-closed) when the pattern is missing or ambiguous.
     */
    fun resolveHiddenFlagOverrideTargets(
        context: BytecodePatchContext,
        flagTargets: FlagTargets? = null,
    ): HiddenFlagOverrideTargets? {
        val priorityEnumDef = resolveFlagPriorityEnum(context, flagTargets) ?: return null

        fun findSetBoolMethod(writerType: String): String? {
            val visited = hashSetOf<String>()
            val queue = mutableListOf(writerType)
            val candidates = linkedSetOf<String>()
            while (queue.isNotEmpty() && visited.size < 16) {
                val nextType = queue.removeAt(0)
                if (!visited.add(nextType)) continue
                val def = context.classDefByOrNull(nextType) ?: continue
                for (m in def.methods) {
                    if ((m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        (m.accessFlags and AccessFlags.PUBLIC.value) != 0 &&
                        m.returnType == "V" &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[0].toString() == STRING_TYPE &&
                        m.parameterTypes[1].toString() == "Z"
                    ) {
                        candidates += m.name
                    }
                }
                if (candidates.isNotEmpty()) {
                    return candidates.singleOrNull()
                }
                for (iface in def.interfaces) {
                    if (iface !in visited) queue += iface
                }
                val sup = def.superclass
                if (sup != null && sup != OBJECT_TYPE && sup !in visited) {
                    queue += sup
                }
            }
            return null
        }

        val matches = mutableListOf<Triple<ClassDef, String, String>>()
        context.classDefForEach { cls ->
            for (m in cls.methods) {
                if ((m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == priorityEnumDef.type &&
                    m.returnType.startsWith("L") &&
                    m.returnType.endsWith(";") &&
                    m.returnType != priorityEnumDef.type
                ) {
                    val setBool = findSetBoolMethod(m.returnType)
                    if (setBool != null) {
                        matches += Triple(cls, m.name, setBool)
                    }
                }
            }
        }

        val winner = when {
            matches.size == 1 -> matches.single()
            matches.size > 1 -> matches.filter { (cls, _, _) ->
                cls.collectStrings().contains(FLAG_FACTORY_LOG_TAG)
            }.singleOrNull() ?: return null
            else -> return null
        }

        return HiddenFlagOverrideTargets(
            factoryClass = descriptorToJavaName(winner.first.type),
            priorityClass = descriptorToJavaName(priorityEnumDef.type),
            writerFactoryMethod = winner.second,
            setBoolMethod = winner.third,
        )
    }

    private fun resolveFlagPriorityEnum(
        context: BytecodePatchContext,
        flagTargets: FlagTargets?,
    ): ClassDef? {
        if (flagTargets != null) {
            val fromFlagClass = flagTargets.flagClass.staticFields
                .asSequence()
                .map { it.type }
                .filter { it.startsWith("[L") && it.endsWith(";") }
                .map { it.substring(1) }
                .distinct()
                .mapNotNull { context.classDefByOrNull(it) }
                .filter { def ->
                    def.superclass == "Ljava/lang/Enum;" &&
                        findEnumFieldByName(def, "OVERRIDE") != null
                }
                .toList()
            if (fromFlagClass.size == 1) {
                return fromFlagClass.single()
            }
        }

        val candidates = mutableListOf<ClassDef>()
        context.classDefForEach { cls ->
            if (cls.superclass == "Ljava/lang/Enum;" &&
                cls.methods.any { m ->
                    m.name == "<clinit>" &&
                        m.containsString("OVERRIDE") &&
                        m.containsString("PHENOTYPE") &&
                        m.containsString("DEFAULT")
                } &&
                findEnumFieldByName(cls, "OVERRIDE") != null
            ) {
                candidates += cls
            }
        }
        return candidates.singleOrNull()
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

        var performActionMethod: String? = null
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
        )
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
                (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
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
                val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
                if (speechLevelOwner == null &&
                    isStatic &&
                    method.returnType == "V" &&
                    params == listOf("I", drawableClass.type, VIEW_TYPE)
                ) {
                    speechLevelOwner = cls.type
                    speechLevelName = method.name
                }
                if (attachOwner == null &&
                    !isStatic &&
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
                (it.accessFlags and AccessFlags.STATIC.value) != 0 &&
                it.parameterTypes.map { p -> p.toString() } == listOf("I", drawableClass.type, VIEW_TYPE)
        }
        val attachMethod = context.mutableClassDefBy(resolvedAttachOwner).methods.single {
            it.name == attachName &&
                (it.accessFlags and AccessFlags.STATIC.value) == 0 &&
                it.parameterTypes.map { p -> p.toString() } == listOf(VIEW_TYPE, drawableClass.type)
        }

        // 4. Android 10-12 host. AbstractRamblerUiController gates every light-bar call on
        //    SDK_INT >= 33 (RuntimeShader), so below API 33 Gboard never creates the bar and the
        //    draw hook above never runs. Resolve the controller's lifecycle methods so the
        //    extension can host the Hex bar itself on those devices.
        val controllerClass = context.mutableClassDefBy(resolvedAttachOwner)
        fun Method.invokes(owner: String, name: String): Boolean = hasInstruction { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == owner && ref.name == name
        }
        fun Method.invokesReturning(type: String): Boolean = hasInstruction { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.returnType == type
        }
        fun Method.isInstance(): Boolean = (accessFlags and AccessFlags.STATIC.value) == 0
        fun Method.params(): List<String> = parameterTypes.map { it.toString() }

        val legacyLevel = controllerClass.methods.filter {
            it.isInstance() && it.returnType == "V" && it.params() == listOf("I") &&
                it.invokes(resolvedSpeechOwner, speechLevelName!!)
        }.singleOrNull() ?: throw PatchException(
            "Could not locate Rambler controller speech-level method (I)V on $resolvedAttachOwner",
        )
        val legacyNoArg = controllerClass.methods.filter {
            it.isInstance() && it.returnType == "V" && it.params().isEmpty() &&
                it.invokes(resolvedAttachOwner, attachName!!)
        }
        val legacyProcessing = legacyNoArg.singleOrNull { it.containsString("in_noiseRatio") }
            ?: throw PatchException("Could not locate Rambler controller processing method on $resolvedAttachOwner")
        val legacyStart = legacyNoArg.singleOrNull {
            !it.containsString("in_noiseRatio") && it.invokesReturning(drawableClass.type)
        } ?: throw PatchException("Could not locate Rambler controller session-start method on $resolvedAttachOwner")
        val legacyDone = legacyNoArg.singleOrNull {
            !it.containsString("in_noiseRatio") && !it.invokesReturning(drawableClass.type)
        } ?: throw PatchException("Could not locate Rambler controller done method on $resolvedAttachOwner")
        val legacyClose = controllerClass.methods.filter {
            it.isInstance() && it.returnType == "V" && it.params() == listOf("Z") &&
                it.invokes(VIEW_TYPE, "setBackground")
        }.singleOrNull() ?: throw PatchException(
            "Could not locate Rambler controller close method (Z)V on $resolvedAttachOwner",
        )
        val legacyViewField = legacyLevel.implementation?.instructions
            ?.mapNotNull { insn ->
                if (insn.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (ref?.definingClass == resolvedAttachOwner && ref.type == VIEW_TYPE) ref.name else null
            }
            ?.distinct()
            ?.singleOrNull()
            ?: throw PatchException("Could not resolve the light-bar host View field on $resolvedAttachOwner")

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
            legacyControllerType = resolvedAttachOwner,
            legacyViewField = legacyViewField,
            legacyStartMethod = legacyStart,
            legacyLevelMethod = legacyLevel,
            legacyProcessingMethod = legacyProcessing,
            legacyDoneMethod = legacyDone,
            legacyCloseMethod = legacyClose,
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
                                ((insnK.opcode == Opcode.INVOKE_STATIC ||
                                    insnK.opcode == Opcode.INVOKE_STATIC_RANGE) &&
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
            functionInterfaceClass = descriptorToJavaName(functionInterfaceType!!),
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
                if ((insns[back].opcode == Opcode.INVOKE_STATIC ||
                        insns[back].opcode == Opcode.INVOKE_STATIC_RANGE) &&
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
            val rawInfo = insns.mapNotNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
            }.firstOrNull { str ->
                str.length >= 12 && str[0].code in 0..0x1f && str.any { it.code == 0x1b }
            } ?: continue
            val fieldNamesInOrder = insns.mapNotNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
            }.filter { it in candidateListFields }
            if (fieldNamesInOrder.isEmpty()) continue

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
                if (hasBitsCount > 0 && fieldType <= 17) {
                    readRawVarint() ?: break
                }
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

    internal fun findEnumFieldForFeatureId(enumDef: ClassDef, featureId: Int): String? {
        if (enumDef.staticFields.any { it.name == "MUSE_STATS" && it.type == enumDef.type }) {
            return "MUSE_STATS"
        }
        val clinit = enumDef.methods.firstOrNull { it.name == "<clinit>" } ?: return null
        val insns = clinit.implementation?.instructions?.toList() ?: return null
        val regInts = mutableMapOf<Int, Int>()
        for (i in insns.indices) {
            val insn = insns[i]
            when (insn.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> {
                    if (insn is OneRegisterInstruction) {
                        val lit = insn.literalIntValue()
                        if (lit != null) {
                            regInts[insn.registerA] = lit
                        } else {
                            regInts.remove(insn.registerA)
                        }
                    }
                    continue
                }
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> {
                    if (insn is TwoRegisterInstruction) {
                        val moved = regInts[insn.registerB]
                        if (moved != null) {
                            regInts[insn.registerA] = moved
                        } else {
                            regInts.remove(insn.registerA)
                        }
                    }
                    continue
                }
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass == enumDef.type &&
                        ref.name == "<init>" &&
                        ref.parameterTypes.map { it.toString() } == listOf(STRING_TYPE, "I", "I")
                    ) {
                        val idReg = when (insn) {
                            is FiveRegisterInstruction -> if (insn.registerCount == 4) insn.registerF else null
                            is RegisterRangeInstruction -> if (insn.registerCount == 4) insn.startRegister + 3 else null
                            else -> null
                        }
                        val passedId = if (idReg != null) regInts[idReg] else null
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
                    continue
                }
                else -> {
                    if (insn is OneRegisterInstruction) {
                        if (insn.opcode.setsRegister()) {
                            regInts.remove(insn.registerA)
                        }
                        if (insn.opcode.setsWideRegister()) {
                            regInts.remove(insn.registerA + 1)
                        }
                    }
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
                if (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) {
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
            controllerOwnerClass = controllerMutable,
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
            agenticClassName = descriptorToJavaName(agenticClass.type),
            agenticUiManagerField = agenticUiManagerField,
            uiManagerGetStateMethod = uiManagerGetStateMethod,
        )
    }

    /**
     * Dynamically fingerprints Gboard's {@code InputMethodService.onComputeInsets} &
     * {@code onConfigurationChanged}, legacy {@code AccessPointsPanel.onMeasure},
     * {@code InputMethodEntryManager} (language switching),
     * {@code EnabledInputMethodEntriesNotification} (enabled keyboard list),
     * {@code AccessoryInputModeNotification} (native Collapsed Voice Toolbar open/close), and
     * {@code DefaultRamblerUiManager}'s static view-area mode selector ({@code Lfln;->g()Lqcl;}
     * on 18.5.4) so the v40.1.0 Floating Voice Toolbar & Shrinkable Circular Orb works across
     * obfuscated Gboard versions without hardcoded names.
     */
    fun resolveVoiceOrbTargets(context: BytecodePatchContext): VoiceOrbTargets =
        resolveVoiceOrbTargets(
            forEachClass = { block -> context.classDefForEach(block) },
            classDefByOrNull = { type -> context.classDefByOrNull(type) },
            mutableClassDefBy = { type -> context.mutableClassDefBy(type) },
        )

    internal fun resolveVoiceOrbTargets(
        forEachClass: ((ClassDef) -> Unit) -> Unit,
        classDefByOrNull: (String) -> ClassDef?,
        mutableClassDefBy: (String) -> MutableClass,
    ): VoiceOrbTargets {
        val computeInsetsCandidates = mutableListOf<Pair<ClassDef, Method>>()
        var imeManagerDef: ClassDef? = null
        var enabledEntriesTagDef: ClassDef? = null
        var nativeToolbarDef: ClassDef? = null
        val defaultUiManagerClinitCandidates = mutableListOf<ClassDef>()
        val defaultUiManagerAnyMethodCandidates = mutableListOf<ClassDef>()
        val allClasses = mutableListOf<ClassDef>()

        forEachClass { cls ->
            allClasses.add(cls)
            var matchedUiMgrInClinit = false
            var matchedUiMgrInOtherMethod = false
            for (method in cls.methods) {
                if (method.name == "onComputeInsets" &&
                    (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    (method.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                    method.returnType == "V" &&
                    method.parameterTypes.map { it.toString() } == listOf(INPUT_METHOD_SERVICE_INSETS_TYPE) &&
                    method.implementation != null
                ) {
                    computeInsetsCandidates.add(cls to method)
                }
                if (method.name == "getDumpableTag" &&
                    (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == STRING_TYPE
                ) {
                    if (imeManagerDef == null && method.containsString("InputMethodEntryManager")) {
                        imeManagerDef = cls
                    }
                    if (enabledEntriesTagDef == null &&
                        method.containsString("EnabledInputMethodEntriesNotification")
                    ) {
                        enabledEntriesTagDef = cls
                    }
                    if (nativeToolbarDef == null &&
                        method.containsString("AccessoryInputModeNotification")
                    ) {
                        nativeToolbarDef = cls
                    }
                }
                if (method.name == "<clinit>" &&
                    method.containsString(DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG)
                ) {
                    matchedUiMgrInClinit = true
                } else if (!matchedUiMgrInClinit &&
                    method.containsString(DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG)
                ) {
                    matchedUiMgrInOtherMethod = true
                }
            }
            if (matchedUiMgrInClinit) {
                defaultUiManagerClinitCandidates.add(cls)
            } else if (matchedUiMgrInOtherMethod) {
                defaultUiManagerAnyMethodCandidates.add(cls)
            }
        }

        if (computeInsetsCandidates.isEmpty()) {
            throw PatchException(
                "Could not locate InputMethodService.onComputeInsets(InputMethodService\$Insets)V in target APK.",
            )
        }

        fun scoreComputeInsets(pair: Pair<ClassDef, Method>): Long {
            val (cls, method) = pair
            var score = 0L
            val isConcrete = (cls.accessFlags and (AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value)) == 0
            if (isConcrete) score += 100L
            if (cls.superclass == INPUT_METHOD_SERVICE_TYPE) score += 50L
            if (method.referencesType(INPUT_VIEW_TYPE) ||
                cls.instanceFields.any { it.type == INPUT_VIEW_TYPE }
            ) {
                score += 40L
            }
            val referencesVisibleTopInsets = method.hasInstruction { insn ->
                val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                fRef?.definingClass == INPUT_METHOD_SERVICE_INSETS_TYPE &&
                    fRef.name == "visibleTopInsets"
            }
            if (referencesVisibleTopInsets) score += 40L
            val insnCount = (method.implementation?.instructions?.count() ?: 0).coerceAtMost(999_999)
            return score * 1_000_000L + insnCount.toLong()
        }

        val bestComputeInsets = computeInsetsCandidates.maxByOrNull { scoreComputeInsets(it) }!!
        val computeInsetsClass = mutableClassDefBy(bestComputeInsets.first.type)
        val computeInsetsMethod = computeInsetsClass.methods.singleOrNull { m ->
            m.name == "onComputeInsets" &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(INPUT_METHOD_SERVICE_INSETS_TYPE)
        } ?: throw PatchException(
            "Could not resolve mutable onComputeInsets(InputMethodService\$Insets)V on ${computeInsetsClass.type}",
        )

        val configurationChangedMethod = computeInsetsClass.methods.singleOrNull { m ->
            m.name == "onConfigurationChanged" &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(CONFIGURATION_TYPE) &&
                m.implementation != null
        }

        val accessPointsPanelMeasureMethod = classDefByOrNull(ACCESS_POINTS_PANEL_TYPE)
            ?.let { panelDef ->
                val mutablePanel = mutableClassDefBy(panelDef.type)
                mutablePanel.methods.singleOrNull { m ->
                    m.name == "onMeasure" &&
                        (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                        m.returnType == "V" &&
                        m.parameterTypes.map { it.toString() } == listOf("I", "I") &&
                        m.implementation != null
                }
            }

        // Verified Gboard 18.5.4 defaults; overridden dynamically when resolved below.
        var imeManagerClass = "pga"
        var imeManagerGetInstance = "F"
        var imeManagerGetCurrent = "C"
        var imeManagerSwitch = "l"
        var enabledEntriesClass = "peu"
        var enabledEntriesMethod = "a"
        var switchSourceClass = "pfi"
        var switchSourceField = "c"
        var nativeToolbarClass = "msg"
        var nativeToolbarOpen = "p"
        var nativeToolbarClose = "k"

        var resolvedEnabledEntries = false
        val mgrDef = imeManagerDef
        if (mgrDef != null) {
            imeManagerClass = descriptorToJavaName(mgrDef.type)
            mgrDef.methods.singleOrNull { m ->
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                    m.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                    m.returnType == mgrDef.type
            }?.let { imeManagerGetInstance = it.name }

            val switchMethod = mgrDef.methods.singleOrNull { m ->
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.parameterTypes[1].toString().startsWith("L") &&
                    m.containsString("setCurrentInputMethodEntry")
            }
            if (switchMethod != null) {
                imeManagerSwitch = switchMethod.name
                val entryType = switchMethod.parameterTypes[0].toString()
                val sourceType = switchMethod.parameterTypes[1].toString()

                mgrDef.methods.singleOrNull { m ->
                    (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        m.parameterTypes.isEmpty() &&
                        m.returnType == entryType
                }?.let { imeManagerGetCurrent = it.name }

                switchSourceClass = descriptorToJavaName(sourceType)
                classDefByOrNull(sourceType)?.let { sourceEnumDef ->
                    findEnumFieldByName(sourceEnumDef, "LANGUAGE_PICKER")?.let { field ->
                        switchSourceField = field
                    }
                }

                val switchInsns = switchMethod.implementation?.instructions?.toList().orEmpty()
                val enabledCall = switchInsns.firstNotNullOfOrNull { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        return@firstNotNullOfOrNull null
                    }
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@firstNotNullOfOrNull null
                    if (ref.parameterTypes.isEmpty() &&
                        ref.returnType.startsWith("L") &&
                        ref.returnType != sourceType &&
                        ref.definingClass != mgrDef.type
                    ) {
                        val defCls = classDefByOrNull(ref.definingClass)
                        val isEnabledHolder = defCls?.methods?.any { dm ->
                            dm.name == "getDumpableTag" &&
                                dm.parameterTypes.isEmpty() &&
                                dm.containsString("EnabledInputMethodEntriesNotification")
                        } == true
                        if (isEnabledHolder) ref else null
                    } else {
                        null
                    }
                }
                if (enabledCall != null) {
                    enabledEntriesClass = descriptorToJavaName(enabledCall.definingClass)
                    enabledEntriesMethod = enabledCall.name
                    resolvedEnabledEntries = true
                }
            }
        }

        val holderDef = enabledEntriesTagDef
        if (!resolvedEnabledEntries && holderDef != null) {
            val staticGetter = holderDef.methods.singleOrNull { m ->
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType.startsWith("L") &&
                    m.returnType != holderDef.type
            }
            if (staticGetter != null) {
                enabledEntriesClass = descriptorToJavaName(holderDef.type)
                enabledEntriesMethod = staticGetter.name
            }
        }

        val toolbarDef = nativeToolbarDef
        if (toolbarDef != null) {
            nativeToolbarClass = descriptorToJavaName(toolbarDef.type)
            val startModeMethod = toolbarDef.methods.singleOrNull { m ->
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.parameterTypes[1].toString() == "Z" &&
                    m.containsString("AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify")
            }
            if (startModeMethod != null) {
                val modeEnumType = startModeMethod.parameterTypes[0].toString()
                val modeEnumDef = classDefByOrNull(modeEnumType)
                val voiceEnumField = modeEnumDef?.let { findEnumFieldByName(it, "VOICE") }
                val modeEnumArrayType = "[$modeEnumType"

                fun findStaticModeInvoker(
                    targetMethod: Method?,
                    targetParams: List<String>,
                    enumFieldName: String,
                ): String? {
                    if (targetMethod == null) return null
                    return toolbarDef.methods.singleOrNull { m ->
                        (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                            m.parameterTypes.isEmpty() &&
                            m.returnType == "V" &&
                            m.hasInstruction { insn ->
                                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                                (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                                    mr?.definingClass == toolbarDef.type &&
                                    mr.name == targetMethod.name &&
                                    mr.parameterTypes.map { it.toString() } == targetParams
                            } &&
                            m.hasInstruction { insn ->
                                val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
                                insn.opcode == Opcode.SGET_OBJECT &&
                                    fr?.definingClass == modeEnumType &&
                                    fr.name == enumFieldName &&
                                    fr.type == modeEnumType
                            }
                    }?.name
                }

                // Exit-mode dispatcher accepts varargs/array of mode enum: static D([Lmqz;)V
                val removeModesMethod = toolbarDef.methods.singleOrNull { m ->
                    (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                        m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == modeEnumArrayType &&
                        m.returnType == "V" &&
                        m.containsString("AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify")
                } ?: toolbarDef.methods.firstOrNull { m ->
                    (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                        m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == modeEnumArrayType &&
                        m.returnType == "V"
                }

                if (voiceEnumField != null) {
                    findStaticModeInvoker(startModeMethod, listOf(modeEnumType, "Z"), voiceEnumField)
                        ?.let { nativeToolbarOpen = it }
                    findStaticModeInvoker(removeModesMethod, listOf(modeEnumArrayType), voiceEnumField)
                        ?.let { nativeToolbarClose = it }
                }
            }
        }

        // Resolve DefaultRamblerUiManager static zero-arg view-area mode selector
        // (Lfln;->g()Lqcl; on 18.5.4) that calls AccessoryInputModeNotification.x()Z and returns
        // either normal VK (HEADER, Lqcl.a) or bottom-popup widget (WIDGET, Lqcl.d).
        fun matchRamblerUiModeSelectMethod(
            owner: ClassDef,
            method: Method,
            requireHeaderWidgetEnumNames: Boolean,
        ): RamblerUiModeSelectMatch? {
            if ((method.accessFlags and AccessFlags.STATIC.value) == 0 ||
                (method.accessFlags and AccessFlags.ABSTRACT.value) != 0 ||
                method.parameterTypes.isNotEmpty()
            ) {
                return null
            }
            val retType = method.returnType
            if (!retType.startsWith("L") ||
                retType == STRING_TYPE ||
                retType == OBJECT_TYPE ||
                retType == owner.type
            ) {
                return null
            }
            val retEnumDef = classDefByOrNull(retType)
            if (retEnumDef != null && retEnumDef.superclass != "Ljava/lang/Enum;") {
                return null
            }
            val insns = method.implementation?.instructions?.toList() ?: return null
            if (insns.size < 6) return null

            val codeAddrs = IntArray(insns.size)
            var addr = 0
            for (k in insns.indices) {
                codeAddrs[k] = addr
                addr += insns[k].codeUnits
            }

            fun resolveBranchTargetIndex(branchIdx: Int): Int? {
                val insn = insns[branchIdx]
                val targetAddr = if (insn is BuilderOffsetInstruction) {
                    insn.target.location.codeAddress
                } else {
                    val off = (insn as? OffsetInstruction)?.codeOffset ?: return null
                    codeAddrs[branchIdx] + off
                }
                val idx = codeAddrs.indexOfFirst { it == targetAddr }
                return if (idx >= 0) idx else null
            }

            // Locate static zero-arg ()Z call (AccessoryInputModeNotification.x()Z when present).
            val condInvokeIdx = insns.indices.firstOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                    return@firstOrNull false
                }
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@firstOrNull false
                val ownerMatches = toolbarDef == null || mr.definingClass == toolbarDef.type
                ownerMatches && mr.parameterTypes.isEmpty() && mr.returnType == "Z"
            } ?: return null

            val moveRes = insns.getOrNull(condInvokeIdx + 1) ?: return null
            if (moveRes.opcode != Opcode.MOVE_RESULT) return null
            val condReg = (moveRes as? OneRegisterInstruction)?.registerA ?: return null

            val branchIdx = ((condInvokeIdx + 2) until insns.size).firstOrNull { idx ->
                val insn = insns[idx]
                (insn.opcode == Opcode.IF_EQZ || insn.opcode == Opcode.IF_NEZ) &&
                    (insn as? OneRegisterInstruction)?.registerA == condReg
            } ?: return null

            val targetIdx = resolveBranchTargetIndex(branchIdx) ?: return null
            if (targetIdx <= branchIdx) return null

            fun enumSgetsInRange(range: IntRange): Set<String> {
                val found = linkedSetOf<String>()
                for (i in range) {
                    val insn = insns[i]
                    if (insn.opcode == Opcode.SGET_OBJECT) {
                        val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        if (fr?.definingClass == retType && fr.type == retType) {
                            found += fr.name
                        }
                    }
                }
                return found
            }

            val allEnumFields = enumSgetsInRange(insns.indices)
            if (allEnumFields.size != 2) return null

            val fallthroughFields = enumSgetsInRange((branchIdx + 1) until targetIdx)
            val targetFields = enumSgetsInRange(targetIdx until insns.size)
            if (fallthroughFields.size != 1 || targetFields.size != 1) return null
            val fallthroughField = fallthroughFields.single()
            val targetField = targetFields.single()
            if (fallthroughField == targetField) return null

            val hasReturnObject = ((branchIdx + 1) until insns.size).any {
                insns[it].opcode == Opcode.RETURN_OBJECT
            }
            if (!hasReturnObject) return null

            val branchOp = insns[branchIdx].opcode
            val vkField = if (branchOp == Opcode.IF_EQZ) fallthroughField else targetField
            val widgetField = if (branchOp == Opcode.IF_EQZ) targetField else fallthroughField

            val headerEnumField = retEnumDef?.let { findEnumFieldByName(it, "HEADER") }
            val widgetEnumField = retEnumDef?.let { findEnumFieldByName(it, "WIDGET") }
            if (requireHeaderWidgetEnumNames && (headerEnumField == null || widgetEnumField == null)) {
                return null
            }
            if (headerEnumField != null && widgetEnumField != null) {
                if (vkField != headerEnumField || widgetField != widgetEnumField) {
                    return null
                }
            }

            return RamblerUiModeSelectMatch(
                ownerType = owner.type,
                method = method,
                vkAreaEnumType = retType,
                vkAreaEnumField = vkField,
            )
        }

        val defaultUiManagerDef: ClassDef? = when {
            defaultUiManagerClinitCandidates.size == 1 -> defaultUiManagerClinitCandidates.single()
            defaultUiManagerClinitCandidates.size > 1 -> throw PatchException(
                "FAIL-CLOSED: Ambiguous DefaultRamblerUiManager classes: " +
                    defaultUiManagerClinitCandidates.map { it.type },
            )
            defaultUiManagerAnyMethodCandidates.isNotEmpty() -> {
                val filtered = defaultUiManagerAnyMethodCandidates.filter { cls ->
                    cls.methods.any { m ->
                        (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                            (m.accessFlags and AccessFlags.ABSTRACT.value) == 0 &&
                            m.parameterTypes.isEmpty() &&
                            m.returnType.startsWith("L") &&
                            m.returnType != STRING_TYPE &&
                            m.returnType != OBJECT_TYPE &&
                            m.returnType != cls.type &&
                            m.implementation != null
                    }
                }
                when {
                    filtered.size == 1 -> filtered.single()
                    filtered.size > 1 -> throw PatchException(
                        "FAIL-CLOSED: Ambiguous DefaultRamblerUiManager fallback classes: " +
                            filtered.map { it.type },
                    )
                    else -> null
                }
            }
            else -> null
        }

        var ramblerUiModeSelectMethod: MutableMethod? = null
        var ramblerUiVkAreaEnumType: String? = null
        var ramblerUiVkAreaEnumField: String? = null

        val modeSelectMatch: RamblerUiModeSelectMatch? = if (defaultUiManagerDef != null) {
            val matches = defaultUiManagerDef.methods.mapNotNull { m ->
                matchRamblerUiModeSelectMethod(
                    owner = defaultUiManagerDef,
                    method = m,
                    requireHeaderWidgetEnumNames = false,
                )
            }
            if (matches.size != 1) {
                throw PatchException(
                    "FAIL-CLOSED: DefaultRamblerUiManager (${defaultUiManagerDef.type}) exists in " +
                        "target APK, but its static zero-arg view-area mode selector did not match " +
                        "uniquely (found ${matches.size} matches).",
                )
            }
            matches.single()
        } else if (toolbarDef != null) {
            // Structural fallback if log tag string is ever stripped in a future Gboard build:
            // requires exact HEADER/WIDGET enum constants and AccessoryInputModeNotification ()Z call.
            val structuralMatches = allClasses
                .filter { it.type != toolbarDef.type }
                .flatMap { cls ->
                    cls.methods.mapNotNull { m ->
                        matchRamblerUiModeSelectMethod(
                            owner = cls,
                            method = m,
                            requireHeaderWidgetEnumNames = true,
                        )
                    }
                }
            if (structuralMatches.size > 1) {
                throw PatchException(
                    "FAIL-CLOSED: Multiple structural DefaultRamblerUiManager mode-selector " +
                        "matches found: ${structuralMatches.map { "${it.ownerType}->${it.method.name}" }}",
                )
            }
            structuralMatches.singleOrNull()
        } else {
            null
        }

        if (modeSelectMatch != null) {
            val mutableUiMgr = mutableClassDefBy(modeSelectMatch.ownerType)
            ramblerUiModeSelectMethod = mutableUiMgr.methods.singleOrNull { m ->
                m.name == modeSelectMatch.method.name &&
                    (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == modeSelectMatch.vkAreaEnumType
            } ?: throw PatchException(
                "FAIL-CLOSED: Could not resolve mutable ${modeSelectMatch.ownerType}->" +
                    "${modeSelectMatch.method.name}()${modeSelectMatch.vkAreaEnumType}",
            )
            ramblerUiVkAreaEnumType = modeSelectMatch.vkAreaEnumType
            ramblerUiVkAreaEnumField = modeSelectMatch.vkAreaEnumField
        }

        return VoiceOrbTargets(
            computeInsetsMethod = computeInsetsMethod,
            configurationChangedMethod = configurationChangedMethod,
            accessPointsPanelMeasureMethod = accessPointsPanelMeasureMethod,
            imeManagerClass = imeManagerClass,
            imeManagerGetInstance = imeManagerGetInstance,
            imeManagerGetCurrent = imeManagerGetCurrent,
            imeManagerSwitch = imeManagerSwitch,
            enabledEntriesClass = enabledEntriesClass,
            enabledEntriesMethod = enabledEntriesMethod,
            switchSourceClass = switchSourceClass,
            switchSourceField = switchSourceField,
            nativeToolbarClass = nativeToolbarClass,
            nativeToolbarOpen = nativeToolbarOpen,
            nativeToolbarClose = nativeToolbarClose,
            ramblerUiModeSelectMethod = ramblerUiModeSelectMethod,
            ramblerUiVkAreaEnumType = ramblerUiVkAreaEnumType,
            ramblerUiVkAreaEnumField = ramblerUiVkAreaEnumField,
        )
    }

    /**
     * Dynamically fingerprints Gboard's {@code VoiceKeyboardFacilitator} companion-widget
     * {@code KeyboardViewListener} callback ({@code Lkrt.gi(Lqch;Lqcl;Landroid/view/View;)V} on
     * Gboard 18.5.4) that erroneously calls {@code VoiceInputManager.stopListeningVoice(USER_TERMINATED)}
     * when tapping Rambler+ inside the built-in horizontal or vertical Native Voice Toolbar
     * ({@code VOICE -> RAMBLER} transition).
     *
     * Returns {@code null} only when {@code VoiceKeyboardFacilitator} or
     * {@code AccessoryInputModeNotification} is absent (e.g. minimal synthetic unit-test DEXes).
     * Throws [PatchException] if both classes are present in a real Gboard APK yet the exact
     * guard pattern cannot be matched.
     */
    fun resolveNativeVoiceToolbarRamblerFixTargets(
        context: BytecodePatchContext,
    ): NativeVoiceToolbarRamblerFixTargets? {
        var facilitatorDef: ClassDef? = null
        var accessoryModeDef: ClassDef? = null

        context.classDefForEach { cls ->
            for (method in cls.methods) {
                if (facilitatorDef == null && (
                        method.containsString(
                            "com/google/android/apps/inputmethod/libs/voiceime/VoiceKeyboardFacilitator",
                        ) ||
                            method.containsString("VoiceKeyboardFacilitator.java") ||
                            method.containsString("keyboard is not ready, pending to show voice UI [UD]")
                        )
                ) {
                    facilitatorDef = cls
                }
                if (accessoryModeDef == null &&
                    method.name == "getDumpableTag" &&
                    (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == STRING_TYPE &&
                    method.containsString("AccessoryInputModeNotification")
                ) {
                    accessoryModeDef = cls
                }
            }
        }

        val facilitator = facilitatorDef ?: return null
        val accessoryMode = accessoryModeDef ?: return null

        val startModeMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString().startsWith("L") &&
                m.parameterTypes[1].toString() == "Z" &&
                m.containsString("AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify")
        } ?: throw PatchException(
            "Could not locate AccessoryInputModeNotification.notifyStartMode on ${accessoryMode.type}",
        )

        val modeEnumType = startModeMethod.parameterTypes[0].toString()
        val modeEnumDef = context.classDefByOrNull(modeEnumType)
            ?: throw PatchException("Could not resolve mode enum $modeEnumType")
        val voiceEnumField = findEnumFieldByName(modeEnumDef, "VOICE")
            ?: throw PatchException("Could not locate VOICE enum field on $modeEnumType")
        val ramblerEnumField = findEnumFieldByName(modeEnumDef, "RAMBLER")
            ?: throw PatchException("Could not locate RAMBLER enum field on $modeEnumType")

        val facilitatorModeField = facilitator.instanceFields.singleOrNull { it.type == modeEnumType }
            ?: throw PatchException(
                "Could not locate unique $modeEnumType mode field on VoiceKeyboardFacilitator (${facilitator.type})",
            )

        data class MatchedGuard(
            val listenerClassType: String,
            val methodName: String,
            val parameterTypes: List<String>,
            val insertIndex: Int,
            val skipTargetIndex: Int,
            val currentModeRegister: Int,
            val startedRegister: Int,
            val facilitatorRegister: Int,
            val voiceEnumRegister: Int,
        )

        val matches = mutableListOf<MatchedGuard>()
        context.classDefForEach { cls ->
            if (cls.instanceFields.none { it.type == facilitator.type }) return@classDefForEach
            for (method in cls.methods) {
                if ((method.accessFlags and (AccessFlags.STATIC.value or AccessFlags.ABSTRACT.value)) != 0) {
                    continue
                }
                if (method.returnType != "V" || method.parameterTypes.size != 3) continue
                if (method.parameterTypes[2].toString() != VIEW_TYPE) continue
                val insns = method.implementation?.instructions?.toList() ?: continue
                if (insns.size < 10) continue

                val codeAddrs = IntArray(insns.size)
                var addr = 0
                for (k in insns.indices) {
                    codeAddrs[k] = addr
                    addr += insns[k].codeUnits
                }
                fun resolveTargetIdx(branchIdx: Int): Int? {
                    val off = (insns[branchIdx] as? OffsetInstruction)?.codeOffset ?: return null
                    val targetAddr = codeAddrs[branchIdx] + off
                    val idx = codeAddrs.indexOfFirst { it == targetAddr }
                    return if (idx >= 0) idx else null
                }

                for (i in 0 until insns.size - 6) {
                    val call = insns[i]
                    if (call.opcode != Opcode.INVOKE_STATIC && call.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        continue
                    }
                    val callRef = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (callRef.definingClass != accessoryMode.type ||
                        callRef.parameterTypes.isNotEmpty() ||
                        callRef.returnType != modeEnumType
                    ) {
                        continue
                    }
                    val moveRes = insns.getOrNull(i + 1) ?: continue
                    if (moveRes.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                    val curReg = (moveRes as? OneRegisterInstruction)?.registerA ?: continue

                    var startedReg: Int? = null
                    var facReg: Int? = null
                    var voiceReg: Int? = null
                    var ifNeIdx: Int? = null
                    var ifEqIdx: Int? = null
                    var ifEqzIdx: Int? = null
                    var skipTargetIdx: Int? = null

                    val windowEnd = minOf(insns.size, i + 10)
                    for (j in (i + 2) until windowEnd) {
                        val insn = insns[j]
                        when (insn.opcode) {
                            Opcode.IGET_OBJECT -> {
                                val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                                if (fRef != null &&
                                    fRef.definingClass == facilitator.type &&
                                    fRef.name == facilitatorModeField.name &&
                                    fRef.type == modeEnumType &&
                                    insn is TwoRegisterInstruction
                                ) {
                                    startedReg = insn.registerA
                                    facReg = insn.registerB
                                }
                            }
                            Opcode.SGET_OBJECT -> {
                                val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                                if (fRef != null &&
                                    fRef.definingClass == modeEnumType &&
                                    fRef.name == voiceEnumField &&
                                    fRef.type == modeEnumType &&
                                    insn is OneRegisterInstruction
                                ) {
                                    voiceReg = insn.registerA
                                }
                            }
                            Opcode.IF_NE -> {
                                val sReg = startedReg
                                val vReg = voiceReg
                                if (sReg != null && vReg != null && insn is TwoRegisterInstruction &&
                                    ((insn.registerA == sReg && insn.registerB == vReg) ||
                                        (insn.registerA == vReg && insn.registerB == sReg))
                                ) {
                                    val t = resolveTargetIdx(j)
                                    if (t != null && (skipTargetIdx == null || skipTargetIdx == t)) {
                                        skipTargetIdx = t
                                        ifNeIdx = j
                                    }
                                }
                            }
                            Opcode.IF_EQ -> {
                                val vReg = voiceReg
                                if (vReg != null && insn is TwoRegisterInstruction &&
                                    ((insn.registerA == curReg && insn.registerB == vReg) ||
                                        (insn.registerA == vReg && insn.registerB == curReg))
                                ) {
                                    val t = resolveTargetIdx(j)
                                    if (t != null && (skipTargetIdx == null || skipTargetIdx == t)) {
                                        skipTargetIdx = t
                                        ifEqIdx = j
                                    }
                                }
                            }
                            Opcode.IF_EQZ -> {
                                if (insn is OneRegisterInstruction && insn.registerA == curReg) {
                                    val t = resolveTargetIdx(j)
                                    if (t != null && (skipTargetIdx == null || skipTargetIdx == t)) {
                                        skipTargetIdx = t
                                        ifEqzIdx = j
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }

                    val sReg = startedReg
                    val fReg = facReg
                    val vReg = voiceReg
                    val nIdx = ifNeIdx
                    val eIdx = ifEqIdx
                    val zIdx = ifEqzIdx
                    val targetIdx = skipTargetIdx
                    if (sReg == null || fReg == null || vReg == null ||
                        nIdx == null || eIdx == null || zIdx == null || targetIdx == null
                    ) {
                        continue
                    }

                    val insertIdx = maxOf(nIdx, eIdx, zIdx) + 1
                    if (insertIdx >= targetIdx) continue

                    // Confirm the body before skipTargetIdx clears facilitatorModeField (Lkru.d = null)
                    // and returns immediately after terminating voice listening.
                    var clearsModeField = false
                    var hasReturnVoid = false
                    for (k in insertIdx until targetIdx) {
                        val bodyInsn = insns[k]
                        if (bodyInsn.opcode == Opcode.IPUT_OBJECT && bodyInsn is TwoRegisterInstruction) {
                            val fRef = (bodyInsn as? ReferenceInstruction)?.reference as? FieldReference
                            if (bodyInsn.registerB == fReg &&
                                fRef?.definingClass == facilitator.type &&
                                fRef.name == facilitatorModeField.name &&
                                fRef.type == modeEnumType
                            ) {
                                clearsModeField = true
                            }
                        } else if (bodyInsn.opcode == Opcode.RETURN_VOID) {
                            hasReturnVoid = true
                        }
                    }
                    if (!clearsModeField || !hasReturnVoid) continue

                    matches.add(
                        MatchedGuard(
                            listenerClassType = cls.type,
                            methodName = method.name,
                            parameterTypes = method.parameterTypes.map { it.toString() },
                            insertIndex = insertIdx,
                            skipTargetIndex = targetIdx,
                            currentModeRegister = curReg,
                            startedRegister = sReg,
                            facilitatorRegister = fReg,
                            voiceEnumRegister = vReg,
                        ),
                    )
                    break
                }
            }
        }

        val match = matches.singleOrNull()
            ?: throw PatchException(
                "Expected exactly 1 VoiceKeyboardFacilitator widget-mode guard on ${facilitator.type}, " +
                    "found ${matches.size}",
            )

        val mutableListenerClass = context.mutableClassDefBy(match.listenerClassType)
        val mutableMethod = mutableListenerClass.methods.singleOrNull { m ->
            m.name == match.methodName &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == match.parameterTypes
        } ?: throw PatchException(
            "Could not resolve mutable ${match.listenerClassType}->${match.methodName}",
        )

        return NativeVoiceToolbarRamblerFixTargets(
            listenerMethod = mutableMethod,
            insertIndex = match.insertIndex,
            skipTargetIndex = match.skipTargetIndex,
            currentModeRegister = match.currentModeRegister,
            startedRegister = match.startedRegister,
            facilitatorRegister = match.facilitatorRegister,
            voiceEnumRegister = match.voiceEnumRegister,
            modeEnumType = modeEnumType,
            ramblerEnumField = ramblerEnumField,
            facilitatorType = facilitator.type,
            facilitatorModeField = facilitatorModeField.name,
        )
    }

    /**
     * Dynamically fingerprints Gboard's native Voice Toolbar launch dispatch
     * ({@code VoiceImeUtils.sendLaunchVoiceEventToInputBundle}), canonical Rambler selector
     * ({@code pref_key_switch_to_muse}), {@code AgenticDictationExtension} access-point event
     * source guard ({@code -10217}), non-AL widget Rambler idle controller, and
     * {@code AccessoryInputModeNotification} mode stack bindings with zero hardcoded obfuscated
     * names.
     *
     * Returns {@code null} when VoiceImeUtils / AccessoryInputModeNotification are absent (e.g.
     * minimal synthetic test DEXes). Throws [PatchException] if target classes are present in a
     * real Gboard APK yet a required pattern cannot be matched unambiguously.
     */
    fun resolveVoiceToolbarParityTargets(
        context: BytecodePatchContext,
    ): VoiceToolbarParityTargets? {
        val launchCandidates = mutableListOf<Pair<ClassDef, Method>>()
        val selectorCandidates = mutableListOf<Pair<ClassDef, Method>>()
        var accessoryModeDef: ClassDef? = null
        var abstractUiControllerDef: ClassDef? = null

        context.classDefForEach { cls ->
            for (method in cls.methods) {
                val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
                if (isStatic &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == STRING_TYPE &&
                    method.parameterTypes[1].toString() == "Ljava/util/function/Consumer;" &&
                    method.containsString("dispatching LAUNCH_VOICE_IME, data=%s [RD]")
                ) {
                    launchCandidates += cls to method
                }
                if (isStatic &&
                    method.returnType == "Z" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == CONTEXT_TYPE &&
                    method.containsString("pref_key_switch_to_muse")
                ) {
                    selectorCandidates += cls to method
                }
                if (accessoryModeDef == null &&
                    method.name == "getDumpableTag" &&
                    !isStatic &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == STRING_TYPE &&
                    method.containsString("AccessoryInputModeNotification")
                ) {
                    accessoryModeDef = cls
                }
                if (abstractUiControllerDef == null &&
                    method.name == "<clinit>" &&
                    method.containsString(
                        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/AbstractRamblerUiController",
                    )
                ) {
                    abstractUiControllerDef = cls
                }
            }
        }

        if (launchCandidates.isEmpty() || accessoryModeDef == null) {
            return null
        }

        val (launchClassDef, launchMethodDef) = launchCandidates.singleOrNull()
            ?: throw PatchException(
                "Expected exactly 1 VoiceImeUtils.sendLaunchVoiceEventToInputBundle method, " +
                    "found ${launchCandidates.size}",
            )
        val (selectorClassDef, selectorMethodDef) = selectorCandidates.singleOrNull()
            ?: throw PatchException(
                "Expected exactly 1 static Rambler selector method referencing pref_key_switch_to_muse, " +
                    "found ${selectorCandidates.size}",
            )

        val launchInsns = launchMethodDef.implementation?.instructions?.toList()
            ?: throw PatchException("Launch voice method ${launchClassDef.type}->${launchMethodDef.name} has no body")
        var constIdx = -1
        var keyCodeReg = -1
        var eventMoveIdx = -1
        var eventReg = -1
        var eventType: String? = null
        for (i in launchInsns.indices) {
            val insn = launchInsns[i]
            if (insn.literalIntValue() == -10042 && insn is OneRegisterInstruction) {
                val candKeyReg = insn.registerA
                val searchEnd = minOf(launchInsns.size - 1, i + 4)
                for (j in (i + 1) until searchEnd) {
                    val call = launchInsns[j]
                    if (call.opcode != Opcode.INVOKE_STATIC && call.opcode != Opcode.INVOKE_STATIC_RANGE) {
                        continue
                    }
                    val mRef = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (mRef.parameterTypes.size == 2 &&
                        mRef.parameterTypes[0].toString() == "I" &&
                        mRef.parameterTypes[1].toString() == OBJECT_TYPE &&
                        mRef.returnType.startsWith("L")
                    ) {
                        val moveRes = launchInsns.getOrNull(j + 1)
                        if (moveRes?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                            moveRes is OneRegisterInstruction
                        ) {
                            constIdx = i
                            keyCodeReg = candKeyReg
                            eventMoveIdx = j + 1
                            eventReg = moveRes.registerA
                            eventType = mRef.returnType
                            break
                        }
                    }
                }
                if (constIdx >= 0) break
            }
        }
        if (constIdx < 0 || eventMoveIdx < 0 || eventType == null) {
            throw PatchException(
                "Could not locate -10042 -> Event.create(I, Object) pattern in " +
                    "${launchClassDef.type}->${launchMethodDef.name}",
            )
        }

        // Fingerprint event source field (Lohe->l) and access-point source marker (Lmua->a)
        // directly from AgenticDictationExtension's unique non-static (Event)Z -10217 handler.
        val agEventCandidates = mutableListOf<Method>()
        context.classDefForEach { cls ->
            for (method in cls.methods) {
                val isStatic = (method.accessFlags and AccessFlags.STATIC.value) != 0
                if (!isStatic &&
                    method.returnType == "Z" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == eventType &&
                    method.hasInstruction { it.literalIntValue() == -10217 }
                ) {
                    agEventCandidates += method
                }
            }
        }
        val agEventMethod = agEventCandidates.singleOrNull()
            ?: throw PatchException(
                "Expected exactly 1 non-static ($eventType)Z -10217 handler for event source fingerprinting, " +
                    "found ${agEventCandidates.size}",
            )
        val agInsns = agEventMethod.implementation?.instructions?.toList()
            ?: throw PatchException("AgenticDictationExtension event handler has no body")
        var resolvedEventSourceField: String? = null
        var resolvedAccessPointSourceClass: String? = null
        var resolvedAccessPointSourceField: String? = null
        for (i in agInsns.indices) {
            if (agInsns[i].literalIntValue() != -10217) continue
            val windowEnd = minOf(agInsns.size - 5, i + 30)
            for (j in (i + 1) until windowEnd) {
                val iget = agInsns[j]
                if (iget.opcode != Opcode.IGET_OBJECT || iget !is TwoRegisterInstruction) continue
                val fRef = (iget as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (fRef.definingClass != eventType || fRef.type != OBJECT_TYPE) continue
                val next1 = agInsns.getOrNull(j + 1)
                val next2 = agInsns.getOrNull(j + 2)
                if (next1?.opcode == Opcode.SGET_OBJECT &&
                    next1 is OneRegisterInstruction &&
                    next2?.opcode == Opcode.IF_EQ &&
                    next2 is TwoRegisterInstruction
                ) {
                    val sRef = (next1 as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (sRef.type == OBJECT_TYPE &&
                        ((next2.registerA == iget.registerA && next2.registerB == next1.registerA) ||
                            (next2.registerB == iget.registerA && next2.registerA == next1.registerA))
                    ) {
                        resolvedEventSourceField = fRef.name
                        resolvedAccessPointSourceClass = descriptorToJavaName(sRef.definingClass)
                        resolvedAccessPointSourceField = sRef.name
                        break
                    }
                }
            }
            if (resolvedEventSourceField != null) break
        }
        val eventSourceField = resolvedEventSourceField
            ?: throw PatchException("Could not locate event source Object field on $eventType in -10217 handler")
        val accessPointSourceClass = resolvedAccessPointSourceClass
            ?: throw PatchException("Could not locate access-point source class in -10217 handler")
        val accessPointSourceField = resolvedAccessPointSourceField
            ?: throw PatchException("Could not locate access-point source marker field in -10217 handler")

        // Fingerprint AccessoryInputModeNotification (Lmsg) stack query/end/open bindings.
        val accessoryMode = accessoryModeDef!!
        val startModeMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString().startsWith("L") &&
                m.parameterTypes[1].toString() == "Z" &&
                m.containsString("AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify")
        } ?: throw PatchException(
            "Could not locate AccessoryInputModeNotification.notifyStartMode on ${accessoryMode.type}",
        )
        val endModeMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString().startsWith("[L") &&
                m.containsString("AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify")
        } ?: throw PatchException(
            "Could not locate AccessoryInputModeNotification.notifyEndMode on ${accessoryMode.type}",
        )
        val modeEnumType = startModeMethod.parameterTypes[0].toString()
        val modeEnumDef = context.classDefByOrNull(modeEnumType)
            ?: throw PatchException("Could not resolve mode enum $modeEnumType")
        val voiceEnumField = findEnumFieldByName(modeEnumDef, "VOICE")
            ?: throw PatchException("Could not locate VOICE enum field on $modeEnumType")
        val ramblerEnumField = findEnumFieldByName(modeEnumDef, "RAMBLER")
            ?: throw PatchException("Could not locate RAMBLER enum field on $modeEnumType")

        val getNotificationMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == accessoryMode.type
        } ?: throw PatchException(
            "Could not locate static current-instance getter on ${accessoryMode.type}",
        )
        val modesListField = accessoryMode.instanceFields.singleOrNull()
            ?: throw PatchException(
                "Expected single mode-stack instance field on ${accessoryMode.type}, " +
                    "found ${accessoryMode.instanceFields.count()}",
            )

        fun Method.referencedModeEnumFields(): Set<String> {
            val fields = linkedSetOf<String>()
            val body = implementation?.instructions ?: return fields
            for (ins in body) {
                if (ins.opcode == Opcode.SGET_OBJECT) {
                    val fRef = (ins as? ReferenceInstruction)?.reference as? FieldReference
                    if (fRef?.definingClass == modeEnumType && fRef.type == modeEnumType) {
                        fields += fRef.name
                    }
                }
            }
            return fields
        }

        val isRamblerMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "Z" &&
                m.referencedModeEnumFields() == setOf(ramblerEnumField)
        } ?: throw PatchException(
            "Could not locate isRamblerMode() on ${accessoryMode.type}",
        )
        val endRamblerMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.referencedModeEnumFields() == setOf(ramblerEnumField) &&
                m.hasInstruction { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == accessoryMode.type && ref.name == endModeMethod.name
                        } == true
                }
        } ?: throw PatchException(
            "Could not locate endRamblerMode() on ${accessoryMode.type}",
        )
        val openVoiceMethod = accessoryMode.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.referencedModeEnumFields() == setOf(voiceEnumField) &&
                m.hasInstruction { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == accessoryMode.type && ref.name == startModeMethod.name
                        } == true
                }
        } ?: throw PatchException(
            "Could not locate startVoiceMode() on ${accessoryMode.type}",
        )

        // Optional non-AL widget Rambler idle controller (Lflw.c()V extending AbstractRamblerUiController).
        var widgetIdleMethod: MutableMethod? = null
        var widgetBaseControllerType: String? = null
        var widgetBaseStateField: String? = null
        var widgetBaseStateType: String? = null
        val baseUiDef = abstractUiControllerDef
        if (baseUiDef != null) {
            val stateFieldCandidates = baseUiDef.instanceFields.filter { field ->
                val fClass = context.classDefByOrNull(field.type)
                fClass != null &&
                    fClass.superclass == "Ljava/lang/Enum;" &&
                    findEnumFieldByName(fClass, "IDLING") != null
            }
            val stateField = stateFieldCandidates.singleOrNull()
                ?: throw PatchException(
                    "Could not locate unique IDLING state enum field on AbstractRamblerUiController " +
                        "(${baseUiDef.type}), found ${stateFieldCandidates.size}",
                )
            val stateEnumDef = context.classDefByOrNull(stateField.type)
                ?: throw PatchException("Could not resolve state enum ${stateField.type}")
            val idlingEnumField = findEnumFieldByName(stateEnumDef, "IDLING")
                ?: throw PatchException("Could not locate IDLING field on ${stateField.type}")

            val baseIdleMethod = baseUiDef.methods.singleOrNull { m ->
                (m.accessFlags and (AccessFlags.STATIC.value or AccessFlags.ABSTRACT.value)) == 0 &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "V" &&
                    m.hasInstruction { ins ->
                        ins.opcode == Opcode.SGET_OBJECT &&
                            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                                ref.definingClass == stateField.type && ref.name == idlingEnumField
                            } == true
                    } &&
                    m.hasInstruction { ins ->
                        ins.opcode == Opcode.IPUT_OBJECT &&
                            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                                ref.definingClass == baseUiDef.type && ref.name == stateField.name
                            } == true
                    }
            }
            if (baseIdleMethod != null) {
                val widgetMatches = mutableListOf<Pair<ClassDef, Method>>()
                context.classDefForEach { cls ->
                    if (cls.superclass != baseUiDef.type) return@classDefForEach
                    for (m in cls.methods) {
                        if ((m.accessFlags and (AccessFlags.STATIC.value or AccessFlags.ABSTRACT.value)) != 0) {
                            continue
                        }
                        if (m.name == baseIdleMethod.name &&
                            m.parameterTypes.isEmpty() &&
                            m.returnType == "V" &&
                            m.containsString("layout") &&
                            m.hasInstruction { ins ->
                                (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                        ref.definingClass == baseUiDef.type && ref.name == baseIdleMethod.name
                                    } == true
                            }
                        ) {
                            widgetMatches += cls to m
                        }
                    }
                }
                if (widgetMatches.size > 1) {
                    throw PatchException(
                        "Expected at most 1 non-AL widget Rambler idle controller subclassing " +
                            "${baseUiDef.type}, found ${widgetMatches.size}",
                    )
                }
                if (widgetMatches.size == 1) {
                    val (wCls, wMethod) = widgetMatches.single()
                    val mutableWClass = context.mutableClassDefBy(wCls.type)
                    widgetIdleMethod = mutableWClass.methods.single {
                        it.name == wMethod.name && it.parameterTypes.isEmpty() && it.returnType == "V"
                    }
                    widgetBaseControllerType = baseUiDef.type
                    widgetBaseStateField = stateField.name
                    widgetBaseStateType = stateField.type
                }
            }
        }

        val mutableLaunchClass = context.mutableClassDefBy(launchClassDef.type)
        val mutableLaunchMethod = mutableLaunchClass.methods.single {
            it.name == launchMethodDef.name &&
                it.returnType == "V" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == STRING_TYPE &&
                it.parameterTypes[1].toString() == "Ljava/util/function/Consumer;"
        }

        return VoiceToolbarParityTargets(
            launchVoiceMethod = mutableLaunchMethod,
            launchConstIndex = constIdx,
            launchKeyCodeRegister = keyCodeReg,
            launchEventMoveResultIndex = eventMoveIdx,
            launchEventRegister = eventReg,
            ramblerSelectorClass = descriptorToJavaName(selectorClassDef.type),
            ramblerSelectorMethod = selectorMethodDef.name,
            eventSourceField = eventSourceField,
            accessPointSourceClass = accessPointSourceClass,
            accessPointSourceField = accessPointSourceField,
            widgetRamblerIdleMethod = widgetIdleMethod,
            widgetBaseControllerType = widgetBaseControllerType,
            widgetBaseStateField = widgetBaseStateField,
            widgetBaseStateType = widgetBaseStateType,
            modeNotificationClass = descriptorToJavaName(accessoryMode.type),
            modeNotificationGetMethod = getNotificationMethod.name,
            modeNotificationListField = modesListField.name,
            modeNotificationIsRamblerMethod = isRamblerMethod.name,
            modeNotificationEndRamblerMethod = endRamblerMethod.name,
            modeNotificationOpenVoiceMethod = openVoiceMethod.name,
            modeEnumClass = descriptorToJavaName(modeEnumType),
            modeEnumVoiceField = voiceEnumField,
        )
    }

    /**
     * Dynamically fingerprints Gboard's built-in {@code UndoExtension}, {@code UndoStack},
     * {@code UndoRange}, and {@code SoftKeyboardView} with zero hardcoded obfuscated names.
     */
    fun resolveUndoExtensionTargets(context: BytecodePatchContext): UndoExtensionTargets? {
        val softKeyboardDef = context.classDefByOrNull(
            "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
        ) ?: return null
        val softKeyboardClass = context.mutableClassDefBy(softKeyboardDef.type)

        val undoExtCandidates = mutableListOf<ClassDef>()
        val undoStackCandidates = mutableListOf<ClassDef>()
        val undoRangeCandidates = mutableListOf<ClassDef>()

        context.classDefForEach { cls ->
            if (cls.methods.any {
                    it.containsString("com/google/android/libraries/inputmethod/undo/UndoExtension")
                }
            ) {
                undoExtCandidates += cls
            }
            if (cls.methods.any {
                    it.containsString("com/google/android/libraries/inputmethod/undo/UndoStack")
                }
            ) {
                undoStackCandidates += cls
            }
            if (cls.methods.any { m ->
                    m.name == "toString" &&
                        m.parameterTypes.isEmpty() &&
                        m.containsString("UndoRange(olderChunks=")
                }
            ) {
                undoRangeCandidates += cls
            }
        }

        val undoExtDef = undoExtCandidates.singleOrNull() ?: return null
        val undoStackDef = undoStackCandidates.firstOrNull { it.type != undoExtDef.type }
            ?: return null
        val undoRangeDef = undoRangeCandidates.singleOrNull() ?: return null

        val undoStackField = undoExtDef.instanceFields.singleOrNull { it.type == undoStackDef.type }
            ?: return null
        val undoSuspendedField = undoExtDef.instanceFields.singleOrNull { it.type == "Z" }
            ?: return null

        val undoStepMethod = undoExtDef.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.parameterTypes.map { it.toString() } == listOf("I") &&
                m.returnType == "V" &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.ADD_INT || insn.opcode == Opcode.ADD_INT_2ADDR
                } == true &&
                m.implementation?.instructions?.none { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.name == "hasPrevious"
                } == true
        } ?: return null

        val undoStackGetRangeMethod = undoStackDef.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == undoRangeDef.type &&
                m.implementation?.instructions?.none { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.name == "clear"
                } == true
        } ?: return null

        val toStringMethod = undoRangeDef.methods.singleOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty()
        } ?: return null
        val toStringInsns = toStringMethod.implementation?.instructions?.toList() ?: return null
        var lastStr: String? = null
        var olderField: String? = null
        var newerField: String? = null
        var currentIdField: String? = null
        for (insn in toStringInsns) {
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                    lastStr = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }
                Opcode.IGET -> {
                    val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (fRef?.definingClass == undoRangeDef.type && fRef.type == "I") {
                        when (lastStr) {
                            "UndoRange(olderChunks=" -> if (olderField == null) olderField = fRef.name
                            ", newerChunks=" -> if (newerField == null) newerField = fRef.name
                            ", currentChunkId=" -> if (currentIdField == null) currentIdField = fRef.name
                        }
                    }
                }
                else -> {}
            }
        }
        if (olderField == null || newerField == null || currentIdField == null) {
            return null
        }

        val mutableUndoExt = context.mutableClassDefBy(undoExtDef.type)
        val undoCtor = mutableUndoExt.methods.singleOrNull { m ->
            m.name == "<init>" && m.implementation != null
        } ?: return null

        return UndoExtensionTargets(
            undoExtensionClass = mutableUndoExt,
            undoExtensionCtor = undoCtor,
            undoExtensionClassName = descriptorToJavaName(undoExtDef.type),
            undoStackFieldName = undoStackField.name,
            undoSuspendedFieldName = undoSuspendedField.name,
            undoStepMethodName = undoStepMethod.name,
            undoStackGetRangeMethodName = undoStackGetRangeMethod.name,
            undoRangeOlderFieldName = olderField,
            undoRangeNewerFieldName = newerField,
            undoRangeCurrentIdFieldName = currentIdField,
            softKeyboardViewClass = softKeyboardClass,
        )
    }

    internal fun findEnumFieldByName(enumDef: ClassDef, enumName: String): String? {
        if (enumDef.staticFields.any { it.name == enumName && it.type == enumDef.type }) {
            return enumName
        }
        val clinit = enumDef.methods.firstOrNull { it.name == "<clinit>" } ?: return null
        val insns = clinit.implementation?.instructions?.toList() ?: return null
        val regStrings = mutableMapOf<Int, String>()
        for (i in insns.indices) {
            val insn = insns[i]
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                    val reg = (insn as? OneRegisterInstruction)?.registerA
                    val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                    if (reg != null) {
                        if (str != null) {
                            regStrings[reg] = str
                        } else {
                            regStrings.remove(reg)
                        }
                    }
                    continue
                }
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                    if (insn is TwoRegisterInstruction) {
                        val moved = regStrings[insn.registerB]
                        if (moved != null) {
                            regStrings[insn.registerA] = moved
                        } else {
                            regStrings.remove(insn.registerA)
                        }
                    }
                    continue
                }
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.name == "<init>" &&
                        (ref.definingClass == enumDef.type || ref.definingClass == "Ljava/lang/Enum;") &&
                        ref.parameterTypes.size >= 2 &&
                        ref.parameterTypes[0].toString() == STRING_TYPE &&
                        ref.parameterTypes[1].toString() == "I"
                    ) {
                        val (recvReg, nameReg) = when (insn) {
                            is FiveRegisterInstruction -> if (insn.registerCount >= 3) {
                                insn.registerC to insn.registerD
                            } else {
                                null to null
                            }
                            is RegisterRangeInstruction -> if (insn.registerCount >= 3) {
                                insn.startRegister to (insn.startRegister + 1)
                            } else {
                                null to null
                            }
                            else -> null to null
                        }
                        if (recvReg != null && nameReg != null && regStrings[nameReg] == enumName) {
                            for (j in (i + 1) until minOf(insns.size, i + 5)) {
                                val next = insns[j]
                                if (next.opcode == Opcode.SPUT_OBJECT &&
                                    (next as? OneRegisterInstruction)?.registerA == recvReg
                                ) {
                                    val fRef = (next as? ReferenceInstruction)?.reference as? FieldReference
                                    if (fRef?.definingClass == enumDef.type && fRef.type == enumDef.type) {
                                        return fRef.name
                                    }
                                }
                            }
                        }
                    }
                    continue
                }
                else -> {
                    if (insn is OneRegisterInstruction) {
                        if (insn.opcode.setsRegister()) {
                            regStrings.remove(insn.registerA)
                        }
                        if (insn.opcode.setsWideRegister()) {
                            regStrings.remove(insn.registerA + 1)
                        }
                    }
                }
            }
        }
        return null
    }

    /**
     * Dynamically fingerprints Gboard's low-latency Bluetooth voice audio targets without hardcoded
     * obfuscated names:
     * <ul>
     *   <li>{@code MicrophoneInputStream.<init>()} ({@code Laaxf;} in 18.5.4) calling
     *       {@code AudioRecord.startRecording()}.</li>
     *   <li>{@code VoiceInputUtils.isBluetoothMicEnabled(Context)} ({@code Ltgq.b} in 18.5.4)
     *       reading {@code enable_use_bluetooth_setting}.</li>
     *   <li>{@code AudioFocusHandler.requestFocus(Runnable)} &amp; {@code releaseFocus()}
     *       ({@code Ltfq.d} / {@code Ltfq.a} in 18.5.4) managing {@code setCommunicationDevice}
     *       with its {@code 2000ms} timeout and immediate {@code clearCommunicationDevice()}.</li>
     * </ul>
     */
    fun resolveBluetoothAudioTargets(context: BytecodePatchContext): BluetoothAudioTargets {
        var micStreamClassType: String? = null
        var micStreamStartIdx = -1
        var micStreamRecReg = -1

        var btFlagOwnerType: String? = null
        var btFlagFieldName: String? = null

        var voiceUtilsClassType: String? = null
        var voiceUtilsMethodName: String? = null

        var focusHandlerClassType: String? = null
        var focusReqMethodName: String? = null
        var focusReqTimeoutIdx = -1
        var focusReqTimeoutReg = -1
        var focusRelMethodName: String? = null
        var focusRelClearIdx = -1
        var focusRelAmReg = -1

        // Pass 1: find MicrophoneInputStream, enable_use_bluetooth_setting flag field, and AudioFocusHandler.
        context.classDefForEach { cls ->
            // 1. MicrophoneInputStream (extends InputStream, holds AudioRecord, calls startRecording in <init>()V)
            if (micStreamClassType == null &&
                cls.superclass == "Ljava/io/InputStream;" &&
                cls.instanceFields.any { it.type == "Landroid/media/AudioRecord;" }
            ) {
                val ctor = cls.methods.firstOrNull { m ->
                    m.name == "<init>" && m.parameterTypes.isEmpty() && m.returnType == "V"
                }
                val insns = ctor?.implementation?.instructions?.toList()
                if (ctor != null && insns != null &&
                    (ctor.containsString("couldn't start recording") ||
                        cls.methods.any { it.containsString("MicrophoneInputStream") })
                ) {
                    val startIdx = insns.indexOfFirst { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroid/media/AudioRecord;" &&
                            ref.name == "startRecording" &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V"
                    }
                    if (startIdx >= 0) {
                        val reg = extractInvokeArgRegister(insns[startIdx], 0)
                        if (reg != null) {
                            micStreamClassType = cls.type
                            micStreamStartIdx = startIdx
                            micStreamRecReg = reg
                        }
                    }
                }
            }

            // 2. Locate enable_use_bluetooth_setting static flag field (Lsgy;->i in 18.5.4)
            if (btFlagOwnerType == null) {
                val clinit = cls.methods.firstOrNull { it.name == "<clinit>" }
                val insns = clinit?.implementation?.instructions?.toList()
                if (insns != null) {
                    for (idx in insns.indices) {
                        val sRef = (insns[idx] as? ReferenceInstruction)?.reference as? StringReference
                        if (sRef?.string == "enable_use_bluetooth_setting") {
                            for (j in (idx + 1) until minOf(insns.size, idx + 8)) {
                                if (insns[j].opcode == Opcode.SPUT_OBJECT) {
                                    val fRef = (insns[j] as? ReferenceInstruction)?.reference as? FieldReference
                                    if (fRef != null && fRef.definingClass == cls.type) {
                                        btFlagOwnerType = cls.type
                                        btFlagFieldName = fRef.name
                                        break
                                    }
                                }
                            }
                            if (btFlagOwnerType != null) break
                        }
                    }
                }
            }

            // 3. AudioFocusHandler (contains logger path, holds AudioManager)
            if (focusHandlerClassType == null &&
                cls.instanceFields.any { it.type == "Landroid/media/AudioManager;" } &&
                cls.methods.any { it.containsString("com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler") }
            ) {
                focusHandlerClassType = cls.type
                for (method in cls.methods) {
                    val insns = method.implementation?.instructions?.toList() ?: continue
                    val params = method.parameterTypes.map { it.toString() }
                    if (focusReqMethodName == null &&
                        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        params == listOf("Ljava/lang/Runnable;") &&
                        method.returnType == "Z" &&
                        method.containsString("Current device is not the desired bluetooth device. Setting it now.")
                    ) {
                        focusReqMethodName = method.name
                        val markerIdx = insns.indexOfFirst { insn ->
                            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                                "Current device is not the desired bluetooth device. Setting it now."
                        }
                        if (markerIdx >= 0) {
                            for (i in (markerIdx + 1) until minOf(insns.size, markerIdx + 35)) {
                                val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
                                if (ref?.definingClass == "Landroid/os/Handler;" &&
                                    ref.name == "postDelayed" &&
                                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Runnable;", "J")
                                ) {
                                    val delayArgReg = extractInvokeArgRegister(insns[i], 2)
                                    for (back in (i - 1) downTo maxOf(markerIdx, i - 8)) {
                                        val op = insns[back].opcode
                                        val isWideConst = op == Opcode.CONST_WIDE_16 ||
                                            op == Opcode.CONST_WIDE_32 ||
                                            op == Opcode.CONST_WIDE
                                        val lit = if (isWideConst) insns[back].literalLongValue() else null
                                        val regA = (insns[back] as? OneRegisterInstruction)?.registerA
                                        if (lit == 2000L && regA != null &&
                                            (delayArgReg == null || delayArgReg == regA)
                                        ) {
                                            focusReqTimeoutIdx = back
                                            focusReqTimeoutReg = regA
                                            break
                                        }
                                    }
                                    if (focusReqTimeoutIdx >= 0) break
                                }
                            }
                        }
                    } else if (focusRelMethodName == null &&
                        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                        params.isEmpty() &&
                        method.returnType == "V" &&
                        method.containsString("Clearing communication device.")
                    ) {
                        val markerIdx = insns.indexOfFirst { insn ->
                            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                                "Clearing communication device."
                        }
                        if (markerIdx >= 0) {
                            for (i in (markerIdx + 1) until minOf(insns.size, markerIdx + 12)) {
                                val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
                                    ?: continue
                                val isDirectClear = ref.definingClass == "Landroid/media/AudioManager;" &&
                                    ref.name == "clearCommunicationDevice" &&
                                    ref.parameterTypes.isEmpty() &&
                                    ref.returnType == "V"
                                val isOutlineClear =
                                    (insns[i].opcode == Opcode.INVOKE_STATIC ||
                                        insns[i].opcode == Opcode.INVOKE_STATIC_RANGE) &&
                                        ref.parameterTypes.map { it.toString() } == listOf("Landroid/media/AudioManager;") &&
                                        ref.returnType == "V" &&
                                        (ref.definingClass.contains("ExternalSyntheticApiModelOutline") ||
                                            context.classDefByOrNull(ref.definingClass)?.methods?.any { m ->
                                                m.name == ref.name &&
                                                    m.parameterTypes.map { it.toString() } == listOf("Landroid/media/AudioManager;") &&
                                                    m.hasInstruction { inner ->
                                                        val innerRef = (inner as? ReferenceInstruction)?.reference as? MethodReference
                                                        innerRef?.definingClass == "Landroid/media/AudioManager;" &&
                                                            innerRef.name == "clearCommunicationDevice"
                                                    }
                                            } == true)
                                if (isDirectClear || isOutlineClear) {
                                    val amReg = extractInvokeArgRegister(insns[i], 0)
                                    if (amReg != null) {
                                        focusRelMethodName = method.name
                                        focusRelClearIdx = i
                                        focusRelAmReg = amReg
                                        break
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pass 2: locate VoiceInputUtils.isBluetoothMicEnabled(Context)Z reading btFlagOwnerType->btFlagFieldName.
        if (btFlagOwnerType != null && btFlagFieldName != null) {
            context.classDefForEach { cls ->
                if (voiceUtilsClassType != null) return@classDefForEach
                if (!cls.methods.any { it.containsString("com/google/android/libraries/inputmethod/voice/utils/VoiceInputUtils") }) {
                    return@classDefForEach
                }
                val target = cls.methods.firstOrNull { m ->
                    (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                        m.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                        m.returnType == "Z" &&
                        m.hasInstruction { insn ->
                            val fRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                            fRef?.definingClass == btFlagOwnerType && fRef.name == btFlagFieldName
                        }
                }
                if (target != null) {
                    voiceUtilsClassType = cls.type
                    voiceUtilsMethodName = target.name
                }
            }
        }

        val micCtor = micStreamClassType?.let { type ->
            context.mutableClassDefBy(type).methods.firstOrNull { m ->
                m.name == "<init>" && m.parameterTypes.isEmpty() && m.returnType == "V"
            }
        }
        val voiceUtilsClass = voiceUtilsClassType?.let { context.mutableClassDefBy(it) }
        val voiceUtilsMethod = voiceUtilsClass?.methods?.firstOrNull { m ->
            m.name == voiceUtilsMethodName &&
                (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameterTypes.map { it.toString() } == listOf(CONTEXT_TYPE) &&
                m.returnType == "Z"
        }
        val focusClass = focusHandlerClassType?.let { context.mutableClassDefBy(it) }
        val focusReqMethod = focusClass?.methods?.firstOrNull { m ->
            m.name == focusReqMethodName &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Runnable;") &&
                m.returnType == "Z"
        }
        val focusRelMethod = focusClass?.methods?.firstOrNull { m ->
            m.name == focusRelMethodName &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "V"
        }

        return BluetoothAudioTargets(
            micStreamCtor = micCtor,
            micStreamStartRecordingIndex = micStreamStartIdx,
            micStreamAudioRecordRegister = micStreamRecReg,
            voiceInputUtilsClass = voiceUtilsClass,
            isBluetoothMicEnabledMethod = voiceUtilsMethod,
            audioFocusHandlerClass = focusClass,
            requestFocusMethod = focusReqMethod,
            requestFocusTimeoutConstIndex = focusReqTimeoutIdx,
            requestFocusTimeoutRegister = focusReqTimeoutReg,
            releaseFocusMethod = focusRelMethod,
            releaseFocusClearCallIndex = focusRelClearIdx,
            releaseFocusAudioManagerRegister = focusRelAmReg,
        )
    }

    /**
     * Resolves {@code LatinIme}'s central auto-correction eligibility method
     * ({@code LatinIme.y(EditorInfo, ypu)Z} in Gboard 18.5.4) without hardcoded obfuscated names.
     *
     * <p>Primary anchor: inside {@code LatinIme}, locates the decoder runtime-params builder
     * containing the unobfuscated log tag {@code "updateEnableInlineSuggestionsOnDecoderSideFlags"}
     * and extracts its {@code invoke-virtual} call to {@code LatinIme.<m>(EditorInfo, <enum>)Z}.
     * Structural fallback: locates a non-static {@code LatinIme.<m>(EditorInfo, L...;)Z} invoked
     * by a 1-arg {@code (EditorInfo)Z} delegate method and calling a {@code (IZ)Z} prefs getter.</p>
     */
    fun resolvePerAppAutocorrectTargets(context: BytecodePatchContext): PerAppAutocorrectTargets? {
        val latinImeType = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
        val latinImeDef = context.classDefByOrNull(latinImeType) ?: return null

        var targetName: String? = null
        var targetParams: List<String>? = null

        // Primary anchor: decoder config builder logging "updateEnableInlineSuggestionsOnDecoderSideFlags"
        val builderMethod = latinImeDef.methods.firstOrNull {
            it.containsString("updateEnableInlineSuggestionsOnDecoderSideFlags")
        }
        if (builderMethod != null) {
            val insns = builderMethod.implementation?.instructions?.toList() ?: emptyList()
            var seenAnchor = false
            for (insn in insns) {
                val strRef = (insn as? ReferenceInstruction)?.reference as? StringReference
                if (strRef?.string == "updateEnableInlineSuggestionsOnDecoderSideFlags") {
                    seenAnchor = true
                    continue
                }
                if (!seenAnchor) continue
                val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ?: continue
                val params = mRef.parameterTypes.map { it.toString() }
                if (mRef.definingClass == latinImeType &&
                    mRef.returnType == "Z" &&
                    params.size == 2 &&
                    params[0] == EDITOR_INFO_TYPE &&
                    params[1].startsWith("L")
                ) {
                    targetName = mRef.name
                    targetParams = params
                    break
                }
            }
        }

        // Structural fallback: (EditorInfo)Z delegate invoking LatinIme.<m>(EditorInfo, L...;)Z
        if (targetName == null || targetParams == null) {
            val candidates = latinImeDef.methods.filter { m ->
                val params = m.parameterTypes.map { it.toString() }
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    m.returnType == "Z" &&
                    params.size == 2 &&
                    params[0] == EDITOR_INFO_TYPE &&
                    params[1].startsWith("L") &&
                    m.hasInstruction { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null && ref.returnType == "Z" &&
                            ref.parameterTypes.map { it.toString() } == listOf("I", "Z")
                    }
            }
            val delegated = candidates.firstOrNull { cand ->
                val candParams = cand.parameterTypes.map { it.toString() }
                latinImeDef.methods.any { caller ->
                    caller.returnType == "Z" &&
                        caller.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO_TYPE) &&
                        caller.hasInstruction { insn ->
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                            ref != null && ref.definingClass == latinImeType &&
                                ref.name == cand.name &&
                                ref.parameterTypes.map { it.toString() } == candParams
                        }
                }
            }
            if (delegated != null) {
                targetName = delegated.name
                targetParams = delegated.parameterTypes.map { it.toString() }
            }
        }

        val resolvedName = targetName ?: return null
        val resolvedParams = targetParams ?: return null
        val mutableClass = context.mutableClassDefBy(latinImeType)
        val mutableMethod = mutableClass.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.name == resolvedName &&
                m.returnType == "Z" &&
                m.parameterTypes.map { it.toString() } == resolvedParams
        } ?: return null

        return PerAppAutocorrectTargets(
            latinImeClass = mutableClass,
            shouldAutoCorrectMethod = mutableMethod,
        )
    }

    private fun extractInvokeArgRegister(insn: Instruction, argIndex: Int): Int? = when (insn) {
        is FiveRegisterInstruction -> when (argIndex) {
            0 -> if (insn.registerCount >= 1) insn.registerC else null
            1 -> if (insn.registerCount >= 2) insn.registerD else null
            2 -> if (insn.registerCount >= 3) insn.registerE else null
            3 -> if (insn.registerCount >= 4) insn.registerF else null
            4 -> if (insn.registerCount >= 5) insn.registerG else null
            else -> null
        }
        is RegisterRangeInstruction ->
            if (argIndex < insn.registerCount) insn.startRegister + argIndex else null
        else -> null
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
