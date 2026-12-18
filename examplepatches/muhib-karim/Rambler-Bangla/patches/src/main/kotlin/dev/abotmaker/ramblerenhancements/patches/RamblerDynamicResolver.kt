package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.WeakHashMap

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
        micStreamCtor != null || isBluetoothMicEnabledMethod != null ||
            requestFocusMethod != null || releaseFocusMethod != null
}

internal data class PerAppAutocorrectTargets(
    val latinImeClass: MutableClass,
    val shouldAutoCorrectMethod: MutableMethod,
)

internal data class OfflineVoiceTargets(
    val voiceSettingsInitMethod: MutableMethod?,
    val voiceInputEventMethod: MutableMethod?,
    val agenticEventMethod: MutableMethod?,
    val latinImeClass: MutableClass?,
    val latinVoiceCommitMethod: MutableMethod?,
    val resultListField: String,
    val tokenTextField: String,
    val tokenPartialField: String,
    val eventKeyDataField: String,
    val keyDataCodeField: String,
    val prefFragFindPreferenceMethod: String = "d",
    val prefSetSummaryMethod: String = "n",
    val prefSetEnabledMethod: String = "L",
    val prefFragmentField: String = "t",
    val selectorListenerField: String = "c",
    val selectorExtraClickMethod: String = "an",
    val twoStateSetCheckedMethod: String = "k",
    val voiceIconUpdateMethod: MutableMethod? = null,
    val voiceIconUpdateIfEqzIndex: Int = -1,
    val voiceIconUpdateDefReg: Int = -1,
    val voiceIconDescriptorType: String = "Lmtr;",
    val voiceIconRefreshMethodName: String = "a",
    val voiceIconContextFieldName: String = "b",
    val voiceIconStateFieldName: String = "d",
    val apToBuilderMethodName: String = "d",
    val apBuilderIconResMethodName: String = "i",
    val apBuilderPressKeyMethodName: String = "p",
    val apDescriptorClass: String = "mtr",
    val apBuilderClass: String = "mtm",
    val apBuilderBuildMethod: String = "a",
    val ngaVoiceEventMethod: MutableMethod? = null,
    val voiceImeExtensionEventMethod: MutableMethod? = null,
    val tokenFinalField: String = "d",
    val apBuilderActionsField: String = "a",
    val apActionEnumClass: String = "qae",
)

internal object RamblerDynamicResolver {
    private const val ANDROIDX_PREFERENCE_TYPE = "Landroidx/preference/Preference;"
    private const val RUNTIME_SHADER_TYPE = "Landroid/graphics/RuntimeShader;"
    private const val DRAWABLE_TYPE = "Landroid/graphics/drawable/Drawable;"
    private const val MODULE_MANAGER_TYPE = "Lcom/google/android/libraries/inputmethod/module/ModuleManager;"
    private const val USER_FEATURE_CACHE_TYPE = "Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;"
    private const val VOICE_CORRECTION_LIST_FRAGMENT_TYPE =
        "Lcom/google/android/apps/inputmethod/libs/agenticdictation/settings/VoiceCorrectionListFragment;"
    private const val ACCESS_POINTS_PANEL_TYPE = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;"
    private const val INPUT_METHOD_SERVICE_TYPE = "Landroid/inputmethodservice/InputMethodService;"
    private const val INPUT_METHOD_SERVICE_INSETS_TYPE = "Landroid/inputmethodservice/InputMethodService\$Insets;"
    private const val CONFIGURATION_TYPE = "Landroid/content/res/Configuration;"
    private const val AGENTIC_EXTENSION_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension"
    private const val ABSTRACT_UI_CONTROLLER_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/AbstractRamblerUiController"
    private const val DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager"
    private const val FLAG_FACTORY_LOG_TAG = "com/google/android/libraries/inputmethod/flag/FlagFactory"
    private const val ACCESSORY_START_MODE_LOG = "AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify"
    private const val ACCESSORY_END_MODE_LOG = "AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify"
    private const val FLOAT_BITS_0_25 = 0x3e800000
    private const val FLOAT_BITS_0_75 = 0x3f400000
    private const val FLOAT_BITS_1_3 = 0x3fa66666

    private data class RamblerUiModeSelectMatch(
        val ownerType: String, val method: Method, val vkAreaEnumType: String, val vkAreaEnumField: String,
    )

    private data class AccessoryModeCore(
        val startModeMethod: Method, val modeEnumType: String, val voiceEnumField: String, val ramblerEnumField: String,
    )

    private class DexScanIndex(
        val allClasses: List<ClassDef>,
        val byType: Map<String, ClassDef>,
        val bySuperclass: Map<String, List<ClassDef>>,
        val byInterface: Map<String, List<ClassDef>>,
    )

    private val dexIndexCache = WeakHashMap<BytecodePatchContext, DexScanIndex>()

    private fun buildDexScanIndex(forEachClass: ((ClassDef) -> Unit) -> Unit): DexScanIndex {
        val allClasses = ArrayList<ClassDef>(16_384)
        val byType = HashMap<String, ClassDef>(16_384)
        val bySuperclass = HashMap<String, ArrayList<ClassDef>>(2_048)
        val byInterface = HashMap<String, ArrayList<ClassDef>>(2_048)
        forEachClass { cls ->
            allClasses.add(cls)
            byType[cls.type] = cls
            cls.superclass?.let { sc ->
                bySuperclass.getOrPut(sc) { ArrayList() }.add(cls)
            }
            for (iface in cls.interfaces) {
                byInterface.getOrPut(iface) { ArrayList() }.add(cls)
            }
        }
        return DexScanIndex(allClasses, byType, bySuperclass, byInterface)
    }

    private fun dexIndex(context: BytecodePatchContext): DexScanIndex =
        synchronized(dexIndexCache) {
            dexIndexCache.getOrPut(context) {
                buildDexScanIndex { block -> context.classDefForEach(block) }
            }
        }

    private fun ClassDef.containsClassString(needle: String): Boolean =
        methods.any { it.containsString(needle) }

    private fun ClassDef.containsAnyClassString(predicate: (String) -> Boolean): Boolean =
        methods.any { m -> m.hasInstruction { insn -> insn.stringRefOrNull?.let(predicate) == true } }

    private fun ClassDef.containsAllClassStrings(vararg needles: String): Boolean {
        if (needles.isEmpty()) return true
        if (needles.size == 1) return containsClassString(needles[0])
        check(needles.size <= 31)
        var mask = 0
        val fullMask = (1 shl needles.size) - 1
        for (m in methods) {
            val insns = m.implementation?.instructions ?: continue
            for (insn in insns) {
                val s = insn.stringRefOrNull ?: continue
                for (i in needles.indices) {
                    if ((mask and (1 shl i)) == 0 && s == needles[i]) {
                        mask = mask or (1 shl i)
                        if (mask == fullMask) return true
                    }
                }
            }
        }
        return false
    }

    fun resolvePreferenceLaunchTargets(context: BytecodePatchContext): PreferenceLaunchTargets {
        val prefClassDef = dexIndex(context).byType[ANDROIDX_PREFERENCE_TYPE]
            ?: failPatch("Could not locate $ANDROIDX_PREFERENCE_TYPE in target APK")
        val prefClass = context.mutableClassDefBy(prefClassDef.type)
        val performClick = prefClass.methods.firstOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = "V") &&
                m.hasInstruction { it.methodRefIf(TYPE_CONTEXT, "startActivity", listOf(TYPE_INTENT)) != null }
        } ?: failPatch("Could not locate performClick()V calling Context.startActivity(Intent) on $ANDROIDX_PREFERENCE_TYPE")

        val insns = performClick.insns
        fun fieldOf(type: String, label: String) =
            insns.findFieldReadName(ANDROIDX_PREFERENCE_TYPE, type, reversed = true)
                ?: prefClass.instanceFields.firstOrNull { it.type == type }?.name
                ?: failPatch("Could not locate $label field on $ANDROIDX_PREFERENCE_TYPE")
        return PreferenceLaunchTargets(prefClass, performClick, fieldOf(TYPE_CONTEXT, "Context"), fieldOf(TYPE_INTENT, "Intent"))
    }

    fun resolveFlagTargets(context: BytecodePatchContext): FlagTargets {
        val foundClassDef = dexIndex(context).allClasses.firstOrNull {
            it.containsAllClassStrings("Clearing default value is disallowed [", "Resetting default value is disallowed [", "Invalid flag: ")
        } ?: failPatch("Could not locate Gboard's internal flag class (expected strings like 'Clearing default value is disallowed ['). This Gboard version may be unsupported.")
        val flagClass = context.mutableClassDefBy(foundClassDef.type)
        val flagNameField = flagClass.instanceFields.singleOrNull { it.type == TYPE_STRING }?.name
            ?: failPatch("Could not uniquely resolve flag name String field on ${flagClass.type}")

        fun Instruction.isSnapshotCtor() = isInvokeDirect() && methodRefIf(name = "<init>", params = listOf(TYPE_OBJECT, "I")) != null
        val recomputeMethod = flagClass.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = "Z") && it.isPrivate && it.hasInstruction(Instruction::isSnapshotCtor)
        } ?: failPatch("Could not locate internal flag recompute ()Z method on ${flagClass.type}")
        val notifyMethod = findFlagNotifyMethod(flagClass, recomputeMethod.name)
            ?: failPatch("Could not locate flag listener notify ()V method on ${flagClass.type}")

        val impl = recomputeMethod.implementation ?: failPatch("Flag recompute method ${recomputeMethod.name} has no body")
        val insns = impl.instructions
        val snapshotCtor = insns.firstOrNull(Instruction::isSnapshotCtor)
            ?: failPatch("Could not locate flag snapshot constructor call in ${flagClass.type}->${recomputeMethod.name}")
        val resolvedValueReg = snapshotCtor.invokeArgRegister(1)
            ?: failPatch("Unexpected snapshot constructor opcode ${snapshotCtor.opcode}")
        val arrayLoadIndex = insns.indices.firstOrNull {
            insns[it].opcode == Opcode.AGET_OBJECT && (insns[it] as? OneRegisterInstruction)?.registerA == resolvedValueReg
        } ?: failPatch("Could not find array layer load in ${flagClass.type}->${recomputeMethod.name}")
        val equalsIndex = ((arrayLoadIndex + 1) until insns.size).firstOrNull { idx ->
            val ref = insns[idx].methodRefOrNull ?: return@firstOrNull false
            (ref.definingClass == TYPE_OBJECT && ref.name == "equals") || ref.name == "deepEquals"
        } ?: failPatch("Could not find equality check in ${flagClass.type}->${recomputeMethod.name}")
        val snapshotReg = insns.firstNotNullOfOrNull { insn ->
            insn.fieldRefIf(Opcode.IGET_OBJECT, flagClass.type)
                ?.takeIf { it.type != TYPE_OBJECT_ARRAY }
                ?.let { (insn as? TwoRegisterInstruction)?.registerA }
        } ?: failPatch("Could not identify snapshot field register in ${flagClass.type}->${recomputeMethod.name}")

        val insertIndex = findPostLoopSnapshotCheckIndex(insns, arrayLoadIndex, equalsIndex, snapshotReg)
            ?: failPatch("Could not locate post-loop snapshot check in ${flagClass.type}->${recomputeMethod.name}")
        val thisReg = impl.registerCount - 1
        if (resolvedValueReg > 15 || thisReg > 15) {
            failPatch("Flag recompute registers exceed 4-bit invoke range: this=v$thisReg, value=v$resolvedValueReg")
        }
        return FlagTargets(flagClass, flagNameField, recomputeMethod, notifyMethod, resolvedValueReg, insertIndex)
    }

    internal fun findPostLoopSnapshotCheckIndex(
        instructions: List<Instruction>,
        arrayLoadIndex: Int,
        equalsIndex: Int,
        snapshotReg: Int,
    ): Int? {
        for (idx in (arrayLoadIndex + 1) until equalsIndex) {
            val insn = instructions[idx]
            if (insn.opcode == Opcode.IF_EQZ && (insn as? OneRegisterInstruction)?.registerA == snapshotReg) return idx
            if (insn is OneRegisterInstruction && insn.opcode.setsRegister() && insn.registerA == snapshotReg) return null
        }
        return null
    }

    private fun findFlagNotifyMethod(flagClass: MutableClass, recomputeName: String): String? {
        for (method in flagClass.methods) {
            if (method.name == recomputeName) continue
            val insns = method.implementation?.instructions ?: continue
            val callIdx = insns.indices.firstOrNull {
                insns[it].methodRefIf(flagClass.type, recomputeName, emptyList()) != null
            } ?: continue
            for (idx in (callIdx + 1) until minOf(insns.size, callIdx + 12)) {
                val ref = insns[idx].methodRefIf(flagClass.type, params = emptyList(), returnType = "V")
                if (ref != null && ref.name != "<init>") return ref.name
            }
        }
        return null
    }

    fun resolveHiddenFlagOverrideTargets(
        context: BytecodePatchContext,
        flagTargets: FlagTargets? = null,
    ): HiddenFlagOverrideTargets? {
        val dex = dexIndex(context)
        val priorityEnumDef = resolveFlagPriorityEnum(dex, flagTargets) ?: return null

        fun findSetBoolMethod(writerType: String): String? {
            val visited = hashSetOf<String>()
            val queue = ArrayDeque<String>().apply { add(writerType) }
            val candidates = linkedSetOf<String>()
            while (queue.isNotEmpty() && visited.size < 16) {
                val nextType = queue.removeFirst()
                if (!visited.add(nextType)) continue
                val def = dex.byType[nextType] ?: continue
                def.methods.forEach { m ->
                    if (m.matchesSig(params = listOf(TYPE_STRING, "Z"), returnType = "V", static = false, public = true)) {
                        candidates += m.name
                    }
                }
                if (candidates.isNotEmpty()) return candidates.singleOrNull()
                def.interfaces.filterTo(queue) { it !in visited }
                def.superclass?.takeIf { it != TYPE_OBJECT && it !in visited }?.let(queue::add)
            }
            return null
        }

        val matches = mutableListOf<Triple<ClassDef, String, String>>()
        for (cls in dex.allClasses) {
            for (m in cls.methods) {
                if (m.isStatic && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == priorityEnumDef.type &&
                    m.returnType.startsWith("L") && m.returnType.endsWith(";") && m.returnType != priorityEnumDef.type
                ) {
                    findSetBoolMethod(m.returnType)?.let { matches += Triple(cls, m.name, it) }
                }
            }
        }
        val winner = when {
            matches.size == 1 -> matches.single()
            matches.size > 1 -> matches.singleOrNull { it.first.containsClassString(FLAG_FACTORY_LOG_TAG) } ?: return null
            else -> return null
        }
        return HiddenFlagOverrideTargets(
            descriptorToJavaName(winner.first.type), descriptorToJavaName(priorityEnumDef.type), winner.second, winner.third,
        )
    }

    private fun resolveFlagPriorityEnum(dex: DexScanIndex, flagTargets: FlagTargets?): ClassDef? {
        flagTargets?.flagClass?.staticFields?.asSequence()
            ?.map { it.type }?.filter { it.startsWith("[L") && it.endsWith(";") }?.map { it.substring(1) }
            ?.distinct()?.mapNotNull(dex.byType::get)
            ?.filter { it.superclass == TYPE_ENUM && findEnumFieldByName(it, "OVERRIDE") != null }
            ?.toList()?.singleOrNull()?.let { return it }
        return dex.bySuperclass[TYPE_ENUM].orEmpty().filter { cls ->
            cls.methods.any { it.name == "<clinit>" && it.containsAllStrings("OVERRIDE", "PHENOTYPE", "DEFAULT") } &&
                findEnumFieldByName(cls, "OVERRIDE") != null
        }.singleOrNull()
    }

    fun resolveAgenticExtension(context: BytecodePatchContext): AgenticExtensionTargets {
        fun Method.isContextCtor() = name == "<init>" && parameterTypes.firstOrNull()?.toString() == TYPE_CONTEXT
        val found = dexIndex(context).allClasses.firstOrNull {
            it.methods.any(Method::isContextCtor) && it.containsClassString(AGENTIC_EXTENSION_LOG_TAG)
        } ?: failPatch("Could not locate AgenticDictationExtension with <init>(Context, ...) in target APK. This Gboard version may be unsupported.")
        val extensionClass = context.mutableClassDefBy(found.type)
        return AgenticExtensionTargets(extensionClass, extensionClass.methods.first(Method::isContextCtor), 1)
    }

    fun resolveSessionBundleTargets(extensionClass: MutableClass): SessionBundleTargets {
        val bundleMethod = extensionClass.methods.singleOrNull {
            it.returnType == TYPE_BUNDLE && it.containsAllStrings("user_preferences", "{CUSTOM_INSTRUCTION}")
        } ?: failPatch("Could not uniquely locate AgenticDictationExtension Bundle builder containing 'user_preferences' and '{CUSTOM_INSTRUCTION}' on ${extensionClass.type}")
        val impl = bundleMethod.implementation ?: failPatch("Session Bundle builder ${bundleMethod.name} has no body")
        val insns = impl.instructions.toList()
        fun fieldOf(type: String, label: String) =
            insns.findFieldReadName(extensionClass.type, type)
                ?: extensionClass.instanceFields.firstOrNull { it.type == type }?.name
                ?: failPatch("Could not resolve $label field on ${extensionClass.type}")
        val returns = insns.mapIndexedNotNull { idx, insn ->
            if (insn.opcode == Opcode.RETURN_OBJECT) idx to (insn as OneRegisterInstruction).registerA else null
        }
        if (returns.isEmpty()) failPatch("Session Bundle builder ${bundleMethod.name} has no return-object")
        val thisReg = impl.registerCount - 1 - bundleMethod.paramWordCount
        if (thisReg > 15 || returns.any { it.second > 15 }) {
            failPatch("Session Bundle builder registers exceed 4-bit invoke range: this=v$thisReg, returns=$returns")
        }
        return SessionBundleTargets(bundleMethod, fieldOf(TYPE_CONTEXT, "Context"), fieldOf(TYPE_EDITOR_INFO, "EditorInfo"), returns)
    }

    fun resolveAppendSpacingTargets(context: BytecodePatchContext, extensionClass: MutableClass): AppendSpacingTargets {
        val candidates = extensionClass.methods.flatMap { method ->
            method.implementation?.instructions?.mapIndexedNotNull { idx, insn ->
                if (!insn.isInvokeInterface()) return@mapIndexedNotNull null
                val ref = insn.methodRefIf(params = listOf("I", "I", TYPE_CHAR_SEQUENCE), returnType = "Z") ?: return@mapIndexedNotNull null
                Triple(method, idx, ref)
            }.orEmpty()
        }
        val (targetMethod, callIndex, ref) = candidates.singleOrNull() ?: failPatch(
            "Expected exactly 1 Rambler direct-append commit call (IILjava/lang/CharSequence;)Z in ${extensionClass.type}, found ${candidates.size}",
        )
        val dex = dexIndex(context)
        val pcnType = ref.definingClass
        val pcnClass = dex.byType[pcnType] ?: failPatch("Could not resolve input connection interface $pcnType")
        val surrounding = pcnClass.methods.firstNotNullOfOrNull { m ->
            if (m.parameterTypes.size != 3 || !m.returnType.startsWith("L") || m.paramTypeList != listOf("I", "I", "I")) return@firstNotNullOfOrNull null
            val pdx = dex.byType[m.returnType] ?: return@firstNotNullOfOrNull null
            val (before, after) = resolveSurroundingTextBeforeAfter(pdx) ?: return@firstNotNullOfOrNull null
            listOf(m.name, m.returnType, before, after)
        } ?: failPatch("Could not dynamically resolve surrounding-text (III) and before/after CharSequence methods from $pcnType")

        val callInsn = targetMethod.implementation!!.instructions[callIndex]
        val pcnReg = callInsn.invokeArgRegister(0) ?: failPatch("Unexpected append commit opcode ${callInsn.opcode}")
        val textReg = callInsn.invokeArgRegister(3) ?: failPatch("Unexpected append commit opcode ${callInsn.opcode}")
        if (pcnReg > 15 || textReg > 15) failPatch("Append commit registers exceed 4-bit invoke range: pcn=v$pcnReg, text=v$textReg")
        return AppendSpacingTargets(
            extensionClass, targetMethod, callIndex, pcnReg, textReg, pcnType, ref.name,
            surrounding[0], surrounding[1], surrounding[2], surrounding[3],
        )
    }

    fun resolveActivateHookTargets(extensionClass: MutableClass): ActivateHookTargets {
        val activateMethod = extensionClass.methods.singleOrNull {
            it.matchesSig(params = listOf(TYPE_EDITOR_INFO), returnType = "V") && it.containsString("onActivateInternal")
        } ?: failPatch("Could not uniquely locate onActivateInternal(EditorInfo)V on ${extensionClass.type}")
        val impl = activateMethod.implementation ?: failPatch("onActivateInternal ${activateMethod.name} has no body")
        if (impl.registerCount < 2) failPatch("onActivateInternal ${activateMethod.name} has unexpected register count ${impl.registerCount}")
        return ActivateHookTargets(activateMethod, extensionClass.instanceFields.firstOrNull { it.type == TYPE_CONTEXT }?.name ?: "b")
    }

    fun resolveCommitPipelineTargets(context: BytecodePatchContext, spacing: AppendSpacingTargets): CommitPipelineTargets {
        val insns = spacing.targetMethod.implementation?.instructions?.toList()
            ?: failPatch("Commit target method ${spacing.targetMethod.name} has no body")
        val branchIdx = ((spacing.callIndex - 1) downTo maxOf(0, spacing.callIndex - 16))
            .firstOrNull { insns[it].opcode == Opcode.IF_EQZ }
            ?: failPatch("Could not locate direct-append branch before callIndex=${spacing.callIndex} in ${spacing.extensionClass.type}->${spacing.targetMethod.name}")
        val beginBatchIdx = ((branchIdx - 1) downTo maxOf(0, branchIdx - 16)).firstOrNull { idx ->
            insns[idx].isInvokeInterface() &&
                insns[idx].methodRefIf(spacing.pcnType, params = emptyList(), returnType = "V") != null &&
                insns[idx].invokeArgRegister(0) == spacing.pcnRegister
        } ?: failPatch("Could not locate beginBatchEdit()V on ${spacing.pcnType} before branchIdx=$branchIdx in ${spacing.extensionClass.type}->${spacing.targetMethod.name}")

        val dex = dexIndex(context)
        val pcnClass = dex.byType[spacing.pcnType] ?: failPatch("Could not resolve input connection interface ${spacing.pcnType}")
        val getEditorInfo = pcnClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = TYPE_EDITOR_INFO) }?.name
            ?: failPatch("Could not resolve ()EditorInfo method on ${spacing.pcnType}")
        val performAction = dex.byInterface[spacing.pcnType].orEmpty().firstNotNullOfOrNull { cls ->
            cls.methods.firstOrNull {
                it.matchesSig(params = listOf("I"), returnType = "V") && it.containsString("InputConnectionWrapper.performEditorAction")
            }
        }?.name ?: failPatch("Could not resolve performEditorAction(I)V implementation of ${spacing.pcnType}")

        return CommitPipelineTargets(spacing.targetMethod, beginBatchIdx + 1, spacing.pcnRegister, spacing.textRegister, getEditorInfo, performAction)
    }

    fun resolveVoiceLifecycleTargets(context: BytecodePatchContext, extensionClass: MutableClass): VoiceLifecycleTargets {
        val onVoiceStart = extensionClass.methods.singleOrNull { it.returnType == "V" && it.containsString("onVoiceStart") }
            ?: failPatch("Could not uniquely locate onVoiceStart(...)V on ${extensionClass.type}")
        val onListeningStop = extensionClass.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = "V") && it.containsString("onListeningStop")
        } ?: failPatch("Could not uniquely locate onListeningStop()V on ${extensionClass.type}")
        val onVoiceStop = extensionClass.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = "V") && it.containsString("onVoiceStop")
        }
        val stopInactiveIdx = onVoiceStop?.findStringIndex("onVoiceStop called after extension inactivation.")
        val stopAutoRetryIdx = onVoiceStop?.findStringIndex("Auto-retrying session on voice stop")
        val stopActiveIdx = onVoiceStop?.findStringIndex("agentic_dictation_session_limit_reminder")
            ?: onVoiceStop?.findStringIndex("onVoiceStop", (stopInactiveIdx ?: -1) + 1, stopAutoRetryIdx ?: Int.MAX_VALUE)
        val onVoiceError = extensionClass.methods.singleOrNull {
            it.parameterTypes.size == 1 && it.returnType == "V" && it.containsString("onVoiceError")
        }
        val abortVoiceSession = extensionClass.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = "V") && it.containsString("Aborting Jetson session.")
        }
        val soundManagerPlay = dexIndex(context).allClasses.firstOrNull {
            it.containsAllClassStrings("com/google/android/libraries/inputmethod/voice/VoiceSoundManager", "VoiceSoundManager.java")
        }?.let { cls ->
            context.mutableClassDefBy(cls.type).methods.singleOrNull {
                it.matchesSig(params = listOf("I"), returnType = "V", static = false) &&
                    (it.containsString("createAndWriteAudioTrack") || it.containsString("playSound"))
            }
        }
        return VoiceLifecycleTargets(
            onVoiceStart, onListeningStop, onVoiceStop, stopActiveIdx, stopAutoRetryIdx,
            onVoiceError,
            onVoiceError?.findStringIndex("onVoiceError called after extension inactivation."),
            onVoiceError?.findStringIndex("Pending auto-retry on voice error: %s"),
            abortVoiceSession, abortVoiceSession?.findStringIndex("Aborting Jetson session."),
            soundManagerPlay,
        )
    }

    private fun resolveSurroundingTextBeforeAfter(pdxClass: ClassDef): Pair<String, String>? {
        var beforeMethod: String? = null
        var afterMethod: String? = null
        for (method in pdxClass.methods) {
            if (!method.matchesSig(params = emptyList(), returnType = TYPE_CHAR_SEQUENCE)) continue
            val insns = method.insns
            if (insns.none { it.methodRefIf(TYPE_CHAR_SEQUENCE, "subSequence") != null }) continue
            if (insns.any { it.methodRefIf(TYPE_CHAR_SEQUENCE, "length") != null }) afterMethod = method.name
            else if (insns.any { it.literalIntValue() == 0 }) beforeMethod = method.name
        }
        return if (beforeMethod != null && afterMethod != null) beforeMethod to afterMethod else null
    }

    fun resolveWaveformTargets(context: BytecodePatchContext): WaveformTargets {
        val dex = dexIndex(context)
        val shaderDef = dex.bySuperclass[RUNTIME_SHADER_TYPE].orEmpty().firstOrNull { cls ->
            cls.containsAnyClassString { "uniform float globalAlpha;" in it && "featuredRoundedRect" in it }
        } ?: failPatch("Could not locate Rambler light-bar RuntimeShader class (AGSL globalAlpha/featuredRoundedRect). This Gboard version may have refactored the Rambler light bar.")

        val foundDrawableDef = dex.bySuperclass[DRAWABLE_TYPE].orEmpty().firstOrNull {
            it.instanceFields.any { f -> f.type == shaderDef.type }
        } ?: failPatch("Could not locate Rambler light-bar Drawable holding ${shaderDef.type}")
        val drawableShaderField = foundDrawableDef.instanceFields.first { it.type == shaderDef.type }.name
        val drawableClass = context.mutableClassDefBy(foundDrawableDef.type)
        val drawMethod = drawableClass.methods.singleOrNull {
            it.matchesSig("draw", listOf(TYPE_CANVAS), "V", static = false)
        } ?: failPatch("Could not locate draw(Canvas)V on ${drawableClass.type}")
        val cornerRadiusField = drawMethod.insns.findFieldReadName(drawableClass.type, "F", Opcode.IGET)
            ?: drawableClass.instanceFields.firstOrNull { it.type == "F" }?.name
            ?: failPatch("Could not resolve corner-radius float field on ${drawableClass.type}")

        var speechLevelOwner: String? = null
        var speechLevelName: String? = null
        var attachOwner: String? = null
        var attachName: String? = null
        var processingField: String? = null
        var doFrameFields: Triple<String, String, String>? = null

        for (cls in dex.allClasses) {
            for (method in cls.methods) {
                val pCount = method.parameterTypes.size
                if (speechLevelOwner == null && pCount == 3 && method.isStatic && method.returnType == "V" &&
                    method.paramTypeList == listOf("I", drawableClass.type, TYPE_VIEW)
                ) {
                    speechLevelOwner = cls.type
                    speechLevelName = method.name
                }
                if (attachOwner == null && pCount == 2 && !method.isStatic && method.returnType == "V" &&
                    method.paramTypeList == listOf(TYPE_VIEW, drawableClass.type) &&
                    (method.hasMethodCall(TYPE_VIEW, "setBackground") || cls.containsClassString(ABSTRACT_UI_CONTROLLER_LOG_TAG))
                ) {
                    attachOwner = cls.type
                    attachName = method.name
                }
                if (processingField == null && method.containsString("in_noiseRatio") && method.hasInstruction { it.literalIntValue() == FLOAT_BITS_1_3 }) {
                    processingField = findTrueBooleanFieldWrite(method, shaderDef.type)
                }
                if (doFrameFields == null && method.name == "doFrame" && pCount == 1 &&
                    method.parameterTypes[0].toString() == "J" &&
                    method.containsString("globalAlpha") && method.referencesType(shaderDef.type)
                ) {
                    doFrameFields = resolveShaderDoFrameFields(method, shaderDef.type)
                }
            }
            if (speechLevelOwner != null && attachOwner != null && processingField != null && doFrameFields != null) break
        }

        val resolvedSpeechOwner = speechLevelOwner ?: failPatch("Could not locate Rambler speech-level method (I, ${drawableClass.type}, View)V")
        val resolvedAttachOwner = attachOwner ?: failPatch("Could not locate Rambler attach method (View, ${drawableClass.type})V")
        val resolvedProcessing = processingField ?: failPatch("Could not locate processing boolean field on ${shaderDef.type}")
        val (globalAlpha, exitFade, collapsing) = doFrameFields
            ?: failPatch("Could not locate doFrame shader fields (globalAlpha/exitFade/collapsing) on ${shaderDef.type}")

        val speechLevelMethod = context.mutableClassDefBy(resolvedSpeechOwner).methods.single {
            it.matchesSig(speechLevelName, listOf("I", drawableClass.type, TYPE_VIEW), static = true)
        }
        val controllerClass = context.mutableClassDefBy(resolvedAttachOwner)
        val attachMethod = controllerClass.methods.single {
            it.matchesSig(attachName, listOf(TYPE_VIEW, drawableClass.type), static = false)
        }
        val legacyLevel = controllerClass.methods.singleOrNull {
            it.matchesSig(params = listOf("I"), returnType = "V", static = false) && it.hasMethodCall(resolvedSpeechOwner, speechLevelName!!)
        } ?: failPatch("Could not locate Rambler controller speech-level method (I)V on $resolvedAttachOwner")

        val legacyNoArg = controllerClass.methods.filter {
            it.matchesSig(params = emptyList(), returnType = "V", static = false) && it.hasMethodCall(resolvedAttachOwner, attachName!!)
        }
        fun Method.invokesDrawable() = hasInstruction { it.methodRefOrNull?.returnType == drawableClass.type }
        val legacyProcessing = legacyNoArg.singleOrNull { it.containsString("in_noiseRatio") }
            ?: failPatch("Could not locate Rambler controller processing method on $resolvedAttachOwner")
        val legacyStart = legacyNoArg.singleOrNull { !it.containsString("in_noiseRatio") && it.invokesDrawable() }
            ?: failPatch("Could not locate Rambler controller session-start method on $resolvedAttachOwner")
        val legacyDone = legacyNoArg.singleOrNull { !it.containsString("in_noiseRatio") && !it.invokesDrawable() }
            ?: failPatch("Could not locate Rambler controller done method on $resolvedAttachOwner")
        val legacyClose = controllerClass.methods.singleOrNull {
            it.matchesSig(params = listOf("Z"), returnType = "V", static = false) && it.hasMethodCall(TYPE_VIEW, "setBackground")
        } ?: failPatch("Could not locate Rambler controller close method (Z)V on $resolvedAttachOwner")
        val legacyViewField = legacyLevel.insns
            .mapNotNull { it.fieldRefIf(Opcode.IGET_OBJECT, resolvedAttachOwner, TYPE_VIEW)?.name }
            .distinct().singleOrNull()
            ?: failPatch("Could not resolve the light-bar host View field on $resolvedAttachOwner")

        return WaveformTargets(
            shaderDef.type, drawableClass, drawMethod, attachMethod, speechLevelMethod,
            drawableShaderField, cornerRadiusField, resolvedProcessing, collapsing, exitFade, globalAlpha,
            resolvedAttachOwner, legacyViewField, legacyStart, legacyLevel, legacyProcessing, legacyDone, legacyClose,
        )
    }

    private fun resolveShaderDoFrameFields(method: Method, shaderType: String): Triple<String, String, String>? {
        val insns = method.insns
        val gaIdx = insns.indexOfFirst { it.stringRefOrNull == "globalAlpha" }.takeIf { it >= 0 } ?: return null
        val globalAlpha = (gaIdx until minOf(insns.size, gaIdx + 8))
            .firstNotNullOfOrNull { insns[it].fieldRefIf(Opcode.IGET, shaderType, "F")?.name }
            ?: ((gaIdx - 1) downTo maxOf(0, gaIdx - 6))
                .firstNotNullOfOrNull { insns[it].fieldRefIf(Opcode.IGET, shaderType, "F")?.name }
            ?: return null

        val boolReads = insns.indices.mapNotNull { idx ->
            insns[idx].fieldRefIf(Opcode.IGET_BOOLEAN, shaderType, "Z")?.let { idx to it.name }
        }
        var exitFade: String? = null
        var collapsing: String? = null
        for (b in boolReads.indices) {
            val (startIdx, fieldName) = boolReads[b]
            val endIdx = boolReads.getOrNull(b + 1)?.first ?: insns.size
            val slice = insns.subList(startIdx, minOf(endIdx, startIdx + 35))
            if (exitFade == null && slice.any { it.fieldRefIf(Opcode.IPUT, shaderType, name = globalAlpha) != null } &&
                slice.any { it.literalLongValue() == 166L }
            ) exitFade = fieldName
            if (collapsing == null && slice.any { it.literalIntValue() == FLOAT_BITS_0_25 } &&
                slice.any { it.literalIntValue() == FLOAT_BITS_0_75 }
            ) collapsing = fieldName
        }
        return if (exitFade != null && collapsing != null) Triple(globalAlpha, exitFade, collapsing) else null
    }

    private fun findTrueBooleanFieldWrite(method: Method, ownerType: String): String? {
        val regConst = mutableMapOf<Int, Int>()
        for (insn in method.insns) {
            when (insn.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> {
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    regConst[reg] = insn.literalIntValue() ?: continue
                }
                Opcode.IPUT_BOOLEAN -> {
                    val two = insn as? TwoRegisterInstruction ?: continue
                    val ref = insn.fieldRefIf(Opcode.IPUT_BOOLEAN, ownerType, "Z") ?: continue
                    if (regConst[two.registerA] == 1) return ref.name
                }
                else -> if (insn is OneRegisterInstruction && insn.opcode.setsRegister()) regConst.remove(insn.registerA)
            }
        }
        return null
    }

    fun resolveMuseStatsTargets(context: BytecodePatchContext, agenticCtor: Method): MuseStatsTargets {
        val dex = dexIndex(context)
        val moduleLoadMethod = agenticCtor.insns.firstNotNullOfOrNull {
            it.methodRefIf(MODULE_MANAGER_TYPE, params = listOf(TYPE_CLASS))?.takeIf { r -> r.returnType.startsWith("L") }?.name
        } ?: failPatch("Could not resolve ModuleManager module-load method from AgenticDictationExtension.<init>")

        val ufcImplDef = dex.byType[USER_FEATURE_CACHE_TYPE] ?: failPatch("Could not locate $USER_FEATURE_CACHE_TYPE")
        val ufcTriple = ufcImplDef.interfaces.firstNotNullOfOrNull { ifaceType ->
            val iface = dex.byType[ifaceType] ?: return@firstNotNullOfOrNull null
            val readM = iface.methods.firstOrNull { m ->
                m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == TYPE_CLASS &&
                    m.parameterTypes[0].toString().startsWith("L") && m.returnType.startsWith("L") &&
                    dex.byType[m.parameterTypes[0].toString()]?.superclass == TYPE_ENUM
            } ?: return@firstNotNullOfOrNull null
            Triple(iface, dex.byType[readM.parameterTypes[0].toString()] ?: return@firstNotNullOfOrNull null, readM.name)
        } ?: failPatch("Could not locate UserFeatureCache interface & feature enum from $USER_FEATURE_CACHE_TYPE")
        val (foundUfcIface, foundUfcEnum, ufcReadMethod) = ufcTriple

        val ufcEnumFromIdMethod = foundUfcEnum.methods.singleOrNull {
            it.matchesSig(params = listOf("I"), returnType = foundUfcEnum.type, static = true)
        }?.name ?: failPatch("Could not locate static (I)${foundUfcEnum.type} lookup method on ${foundUfcEnum.type}")
        val museStatsFieldName = findEnumFieldForFeatureId(foundUfcEnum, 23) ?: "MUSE_STATS"

        var ufcUpdateMethod: String? = null
        var functionInterfaceType: String? = null
        var museStatsDef: ClassDef? = null
        var museWordDef: ClassDef? = null
        var protoListDef: ClassDef? = null
        var museStatsWordsField: String? = null

        for (cls in dex.allClasses) {
            if (museStatsDef != null) break
            for (method in cls.methods) {
                val insns = method.insns
                for (i in insns.indices) {
                    val ref = insns[i].methodRefIf(foundUfcIface.type, returnType = "V") ?: continue
                    if (ref.parameterTypes.size != 3 ||
                        ref.parameterTypes[0].toString() != foundUfcEnum.type ||
                        ref.parameterTypes[1].toString() != TYPE_CLASS
                    ) continue
                    val fnType = ref.parameterTypes[2].toString()
                    val fnDef = dex.byType[fnType] ?: continue
                    if (fnDef.methods.none { it.name == "apply" && it.parameterTypes.size == 1 }) continue

                    for (back in (i - 1) downTo maxOf(0, i - 10)) {
                        if (insns[back].opcode != Opcode.CONST_CLASS) continue
                        val candDef = insns[back].typeRefOrNull?.let(dex.byType::get) ?: continue
                        val listField = candDef.instanceFields.firstOrNull { f ->
                            val fDef = dex.byType[f.type]
                            fDef != null && "Ljava/util/List;" in fDef.interfaces && "Ljava/util/RandomAccess;" in fDef.interfaces
                        } ?: continue
                        val wordClass = findProtoRepeatedElementType(candDef)?.let(dex.byType::get) ?: continue
                        if (wordClass.instanceFields.none { it.type == TYPE_STRING }) continue

                        val usesMuseStats = (maxOf(0, i - 16) until i).any { k ->
                            insns[k].fieldRefIf(Opcode.SGET_OBJECT, foundUfcEnum.type, name = museStatsFieldName) != null ||
                                (insns[k].isInvokeStatic() &&
                                    insns[k].methodRefIf(foundUfcEnum.type, ufcEnumFromIdMethod) != null &&
                                    (maxOf(0, k - 3) until k).any { insns[it].literalIntValue() == 23 })
                        }
                        if (!usesMuseStats) continue

                        ufcUpdateMethod = ref.name
                        functionInterfaceType = fnType
                        museStatsDef = candDef
                        museWordDef = wordClass
                        protoListDef = dex.byType[listField.type]
                        museStatsWordsField = listField.name
                        break
                    }
                    if (museStatsDef != null) break
                }
                if (museStatsDef != null) break
            }
        }

        val statsClass = museStatsDef ?: failPatch("Could not locate MUSE_STATS protobuf class & update method on ${foundUfcIface.type}")
        val wordClass = museWordDef!!
        val listClass = protoListDef!!
        val resolvedBiasingWordsField = resolveMuseStatsBiasingWordsField(dex, statsClass, listClass.type) ?: museStatsWordsField!!
        val extraDeleteFields = resolveMuseStatsExtraDeleteFields(dex, statsClass, listClass.type, functionInterfaceType!!, resolvedBiasingWordsField)

        val statsDefaultField = statsClass.staticFields.singleOrNull { it.type == statsClass.type }?.name
            ?: failPatch("Could not resolve default instance field on ${statsClass.type}")
        val wordDefaultField = wordClass.staticFields.singleOrNull { it.type == wordClass.type }?.name
            ?: failPatch("Could not resolve default instance field on ${wordClass.type}")
        val wordTextField = findFirstProtoStringField(wordClass)
            ?: wordClass.instanceFields.firstOrNull { it.type == TYPE_STRING }?.name
            ?: failPatch("Could not resolve word String field on ${wordClass.type}")

        val protoBaseType = statsClass.superclass ?: failPatch("Missing proto superclass on ${statsClass.type}")
        val protoBaseDef = dex.byType[protoBaseType] ?: failPatch("Could not load proto base class $protoBaseType")
        val protoBuilderType = findProtoBuilderType(dex, statsClass, protoBaseDef)
            ?: failPatch("Could not resolve protobuf Builder class from ${statsClass.type}")
        val protoBuilderDef = dex.byType[protoBuilderType] ?: failPatch("Could not load protobuf Builder class $protoBuilderType")

        val protoParseMethod = protoBaseDef.methods.singleOrNull {
            it.matchesSig(params = listOf(protoBaseType, "[B"), returnType = protoBaseType, static = true)
        }?.name ?: failPatch("Could not resolve parseFrom(proto, byte[]) on $protoBaseType")
        val protoMutableCopyMethod = protoBaseDef.methods.singleOrNull {
            it.matchesSig(params = listOf(listClass.type), returnType = listClass.type, static = true)
        }?.name ?: failPatch("Could not resolve mutableCopy(${listClass.type}) on $protoBaseType")
        val protoToBuilderMethod = protoBaseDef.methods
            .filter { it.matchesSig(params = emptyList(), returnType = protoBuilderType, static = false, public = true) }
            .maxByOrNull { it.implementation?.instructions?.sumOf { insn -> insn.codeUnits } ?: 0 }
            ?.name ?: failPatch("Could not resolve toBuilder() on $protoBaseType")
        val builderInstanceField = protoBuilderDef.instanceFields.singleOrNull {
            it.type == protoBaseType && !AccessFlags.FINAL.isSet(it.accessFlags)
        }?.name ?: failPatch("Could not resolve mutable instance field on $protoBuilderType")
        val builderCopyOnWriteMethod = protoBuilderDef.methods.singleOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = "V", public = true, final = true) &&
                m.insns.firstOrNull()?.fieldRefIf(Opcode.IGET_OBJECT, protoBuilderType, name = builderInstanceField) != null &&
                m.hasInstruction { it.methodRefIf(protoBaseType, params = emptyList(), returnType = "Z") != null }
        }?.name ?: failPatch("Could not resolve copyOnWrite() on $protoBuilderType")
        val builderBuildMethod = protoBuilderDef.methods.firstOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = protoBaseType, public = true, final = true) &&
                m.hasInstruction { it.methodRefIf(protoBuilderType, params = emptyList(), returnType = protoBaseType) != null }
        }?.name ?: failPatch("Could not resolve build() on $protoBuilderType")
        val listIsModifiableMethod = listClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = "Z") }?.name
            ?: failPatch("Could not resolve isModifiable()Z on ${listClass.type}")

        return MuseStatsTargets(
            moduleLoadMethod, descriptorToJavaName(foundUfcIface.type), descriptorToJavaName(foundUfcEnum.type),
            ufcEnumFromIdMethod, ufcReadMethod, ufcUpdateMethod!!, descriptorToJavaName(functionInterfaceType),
            descriptorToJavaName(statsClass.type), statsDefaultField, resolvedBiasingWordsField,
            extraDeleteFields.joinToString(","), descriptorToJavaName(wordClass.type), wordDefaultField, wordTextField,
            descriptorToJavaName(protoBaseType), descriptorToJavaName(protoBuilderType), descriptorToJavaName(listClass.type),
            protoParseMethod, protoToBuilderMethod, protoMutableCopyMethod,
            builderCopyOnWriteMethod, builderBuildMethod, builderInstanceField, listIsModifiableMethod,
        )
    }

    fun resolvePrefsTargets(context: BytecodePatchContext, extensionClass: ClassDef): PrefsTargets {
        val hit = extensionClass.methods.firstNotNullOfOrNull { method ->
            val insns = method.insns
            val strIdx = insns.indexOfFirst { it.stringRefOrNull == "pref_key_always_show_agentic_dictation_onboarding" }
                .takeIf { it >= 0 } ?: return@firstNotNullOfOrNull null
            ((strIdx - 1) downTo maxOf(0, strIdx - 6)).firstNotNullOfOrNull { back ->
                insns[back].takeIf { it.isInvokeStatic() }
                    ?.methodRefIf(params = listOf(TYPE_CONTEXT))
                    ?.takeIf { it.returnType == it.definingClass }
            }
        } ?: failPatch("Could not locate Gboard Preferences class from AgenticDictationExtension")

        val prefsDef = dexIndex(context).byType[hit.definingClass]
            ?: failPatch("Could not load Gboard Preferences class ${hit.definingClass}")
        val readString = prefsDef.virtualMethods.singleOrNull {
            it.matchesSig(params = listOf(TYPE_STRING, TYPE_STRING), returnType = TYPE_STRING, public = true)
        }?.name ?: failPatch("Could not resolve readString(String, String)String on ${hit.definingClass}")
        val writeString = prefsDef.virtualMethods.singleOrNull {
            it.matchesSig(params = listOf(TYPE_STRING, TYPE_STRING), returnType = "V", public = true)
        }?.name ?: failPatch("Could not resolve writeString(String, String)V on ${hit.definingClass}")
        return PrefsTargets(descriptorToJavaName(hit.definingClass), hit.name, readString, writeString)
    }

    private fun resolveMuseStatsBiasingWordsField(dex: DexScanIndex, statsClass: ClassDef, listType: String): String? {
        val candidateFields = statsClass.instanceFields.filter { it.type == listType }.map { it.name }.toSet()
        if (candidateFields.size <= 1) return candidateFields.firstOrNull()
        val markers = listOf(
            "Failed to read MuseStats from UFC [NewS3Recognizer]",
            "Failed to load the personal wordlist [news3]",
            "Failed to read MuseStats from UFC [JetsonLiteHandler]",
        )
        val hits = LinkedHashMap<String, String>()
        for (cls in dex.allClasses) {
            if (hits.size == markers.size) break
            for (method in cls.methods) {
                val matched = markers.firstOrNull { it !in hits && method.containsString(it) } ?: continue
                method.insns.firstNotNullOfOrNull {
                    it.fieldRefIf(Opcode.IGET_OBJECT, statsClass.type, listType)?.name?.takeIf { n -> n in candidateFields }
                }?.let { hits[matched] = it }
            }
        }
        return markers.firstNotNullOfOrNull(hits::get) ?: findProtoRepeatedFieldByNumber(statsClass, candidateFields, 3)
    }

    private fun resolveMuseStatsExtraDeleteFields(
        dex: DexScanIndex,
        statsClass: ClassDef,
        listType: String,
        functionInterfaceType: String,
        primaryWordsField: String,
    ): List<String> {
        val candidateFields = statsClass.instanceFields.filter { it.type == listType }.map { it.name }.toSet()
        if (candidateFields.size <= 1) return emptyList()
        val discovered = LinkedHashSet<String>()
        for (cls in dex.byInterface[functionInterfaceType].orEmpty()) {
            for (method in cls.methods) {
                val insns = method.insns
                val refsFragment = insns.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    (ref is FieldReference && ref.definingClass == VOICE_CORRECTION_LIST_FRAGMENT_TYPE) ||
                        (ref is MethodReference && ref.definingClass == VOICE_CORRECTION_LIST_FRAGMENT_TYPE)
                }
                if (!refsFragment) continue
                val written = insns.mapNotNull {
                    it.fieldRefIf(Opcode.IPUT_OBJECT, statsClass.type, listType)?.name?.takeIf { n -> n in candidateFields }
                }.toSet()
                if (written.size >= 2 && primaryWordsField in written) written.filterTo(discovered) { it != primaryWordsField }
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
            if (method.paramTypeList != listOf("I", TYPE_OBJECT)) continue
            val strings = method.insns.mapNotNull { it.stringRefOrNull }
            val rawInfo = strings.firstOrNull { it.length >= 12 && it[0].code in 0..0x1f && it.any { c -> c.code == 0x1b } }
                ?: continue
            val fieldNames = strings.filter { it in candidateListFields }
            if (fieldNames.isEmpty()) continue

            var pos = 0
            fun readRawVarint(): Int? {
                if (pos >= rawInfo.length) return null
                var value = rawInfo[pos++].code
                if (value < 0xD800) return value
                var result = value and 0x1FFF
                var shift = 13
                while (pos < rawInfo.length) {
                    value = rawInfo[pos++].code
                    if (value < 0xD800) return result or (value shl shift)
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
            var repeatedIdx = 0
            for (entry in 0 until header[6]) {
                val fieldNum = readRawVarint() ?: break
                val fieldType = (readRawVarint() ?: break) and 0xFF
                if (header[3] > 0 && fieldType <= 17) readRawVarint() ?: break
                if (fieldType == 27 || fieldType == 49) {
                    val name = fieldNames.getOrNull(repeatedIdx++)
                    if (fieldNum == targetFieldNumber && name != null) return name
                }
            }
        }
        return null
    }

    internal fun findEnumFieldForFeatureId(enumDef: ClassDef, featureId: Int): String? {
        if (enumDef.staticFields.any { it.name == "MUSE_STATS" && it.type == enumDef.type }) return "MUSE_STATS"
        val insns = enumDef.methods.firstOrNull { it.name == "<clinit>" }?.insns ?: return null
        val regInts = mutableMapOf<Int, Int>()
        for (i in insns.indices) {
            val insn = insns[i]
            when (insn.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> {
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    insn.literalIntValue()?.let { regInts[reg] = it } ?: regInts.remove(reg)
                }
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> {
                    val two = insn as? TwoRegisterInstruction ?: continue
                    regInts[two.registerB]?.let { regInts[two.registerA] = it } ?: regInts.remove(two.registerA)
                }
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> {
                    insn.methodRefIf(enumDef.type, "<init>", listOf(TYPE_STRING, "I", "I")) ?: continue
                    val idReg = insn.invokeRegisters()?.takeIf { it.size == 4 }?.get(3)
                    if (idReg != null && regInts[idReg] == featureId) {
                        for (j in (i + 1) until minOf(insns.size, i + 4)) {
                            insns[j].fieldRefIf(Opcode.SPUT_OBJECT, enumDef.type, enumDef.type)?.let { return it.name }
                        }
                    }
                }
                else -> clearOverwrittenRegister(insn, regInts)
            }
        }
        return null
    }

    private fun findProtoRepeatedElementType(statsDef: ClassDef): String? =
        statsDef.methods.filter { it.paramTypeList == listOf("I", TYPE_OBJECT) }.firstNotNullOfOrNull { m ->
            m.insns.firstNotNullOfOrNull { if (it.opcode == Opcode.CONST_CLASS) it.typeRefOrNull?.takeIf { t -> t != statsDef.type } else null }
        }

    private fun findProtoBuilderType(dex: DexScanIndex, statsDef: ClassDef, protoBaseDef: ClassDef): String? {
        val baseType = protoBaseDef.type
        statsDef.methods.filter { it.paramTypeList == listOf("I", TYPE_OBJECT) }.firstNotNullOfOrNull { m ->
            m.insns.firstNotNullOfOrNull {
                if (it.isInvokeDirect()) it.methodRefIf(name = "<init>", params = listOf(baseType))?.definingClass else null
            }
        }?.let { return it }
        return protoBaseDef.methods
            .filter { it.matchesSig(params = emptyList(), static = false, public = true) && it.returnType.startsWith("L") && it.returnType != baseType }
            .map { it.returnType }.distinct()
            .firstOrNull { cand ->
                dex.byType[cand]?.instanceFields?.any { it.type == baseType && !AccessFlags.FINAL.isSet(it.accessFlags) } == true
            }
    }

    private fun findFirstProtoStringField(wordDef: ClassDef): String? {
        val stringFields = wordDef.instanceFields.filter { it.type == TYPE_STRING }.map { it.name }.toSet()
        return wordDef.methods.filter { it.paramTypeList == listOf("I", TYPE_OBJECT) }.firstNotNullOfOrNull { m ->
            m.insns.firstNotNullOfOrNull { it.stringRefOrNull?.takeIf { s -> s in stringFields } }
        }
    }

    private fun <T> clearOverwrittenRegister(insn: Instruction, map: MutableMap<Int, T>) {
        if (insn is OneRegisterInstruction) {
            if (insn.opcode.setsRegister()) map.remove(insn.registerA)
            if (insn.opcode.setsWideRegister()) map.remove(insn.registerA + 1)
        }
    }

    fun resolveAccessPointTargets(context: BytecodePatchContext): AccessPointTargets? {
        val dex = dexIndex(context)
        var orderClassDef: ClassDef? = null
        var orderHelperDef: ClassDef? = null
        var controllerDef: ClassDef? = null
        var descriptorDef: ClassDef? = null
        var concreteBuilderDef: ClassDef? = null

        for (cls in dex.allClasses) {
            if (orderClassDef != null && orderHelperDef != null && controllerDef != null &&
                descriptorDef != null && concreteBuilderDef != null
            ) break
            var mOrder = 0
            var mHelper = 0
            var mCtrl = 0
            var mDesc = false
            var mBuilder = 0
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                for (insn in insns) {
                    when (insn.stringRefOrNull ?: continue) {
                        "AbstractAccessPointOrder.java" -> if (orderClassDef == null) mOrder = mOrder or 1
                        "pref_key_access_points_showing_order" -> if (orderClassDef == null) mOrder = mOrder or 2
                        "AccessPointOrderHelper.java" -> if (orderHelperDef == null) mHelper = mHelper or 1
                        "Invalid access points count on bar %d" -> if (orderHelperDef == null) mHelper = mHelper or 2
                        "AccessPointsListHolderController.java" -> if (controllerDef == null) mCtrl = mCtrl or 1
                        "No ListHolderControllerDelegate!" -> if (controllerDef == null) mCtrl = mCtrl or 2
                        "Cannot set shortcuts after calling shortcutsBuilder()" -> if (descriptorDef == null) mDesc = true
                        "Missing required properties:" -> if (concreteBuilderDef == null) mBuilder = mBuilder or 1
                        "Null stringId" -> if (concreteBuilderDef == null) mBuilder = mBuilder or 2
                        " a11yClickActionLabel" -> if (concreteBuilderDef == null) mBuilder = mBuilder or 4
                    }
                }
            }
            if (orderClassDef == null && mOrder == 3) orderClassDef = cls
            if (orderHelperDef == null && mHelper == 3) orderHelperDef = cls
            if (controllerDef == null && mCtrl == 3) controllerDef = cls
            if (descriptorDef == null && mDesc) descriptorDef = cls
            if (concreteBuilderDef == null && mBuilder == 7) concreteBuilderDef = cls
        }

        val orderCls = orderClassDef ?: return null
        val orderHelperCls = orderHelperDef ?: return null
        val controllerCls = controllerDef ?: return null
        val descriptorCls = descriptorDef ?: return null
        val concreteBuilderCls = concreteBuilderDef ?: return null

        val orderFactory = context.mutableClassDefBy(orderCls.type).methods.singleOrNull { m ->
            val p = m.paramTypeList
            m.isStatic && m.returnType == orderCls.type && p.size == 5 && p[0] == TYPE_CONTEXT && p[3] == p[4] && p[3].startsWith("L")
        } ?: return null
        val immutableSetType = orderFactory.parameterTypes[3].toString()
        val immutableSetCopy = dex.byType[immutableSetType]?.methods?.singleOrNull {
            it.matchesSig(params = listOf("Ljava/util/Collection;"), returnType = immutableSetType, static = true)
        } ?: return null
        val orderHelperCatalogField = orderHelperCls.instanceFields.singleOrNull { it.type == immutableSetType }?.name ?: return null

        val controllerMutable = context.mutableClassDefBy(controllerCls.type)
        val controllerCtor = controllerMutable.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == TYPE_CONTEXT
        } ?: return null
        val controllerOrderHelperField = controllerMutable.instanceFields.singleOrNull { it.type == orderHelperCls.type }?.name ?: return null
        val controllerRegisterMethod = controllerMutable.methods.singleOrNull {
            it.matchesSig(params = listOf(descriptorCls.type, "Z"), returnType = "V", static = false)
        }?.name ?: return null

        val builderBaseType = concreteBuilderCls.superclass?.takeIf { it != TYPE_OBJECT } ?: concreteBuilderCls.type
        val builderBaseDef = dex.byType[builderBaseType] ?: concreteBuilderCls
        val descriptorBuilderFactory = descriptorCls.methods.singleOrNull {
            it.matchesSig(params = emptyList(), static = true) && (it.returnType == builderBaseType || it.returnType == concreteBuilderCls.type)
        }?.name ?: return null
        val builderTokenMethod = concreteBuilderCls.methods.singleOrNull {
            it.matchesSig(params = listOf(TYPE_STRING), returnType = "V", static = false) && it.containsString("Null stringId")
        } ?: return null
        val tokenWrittenField = builderTokenMethod.insns.firstNotNullOfOrNull {
            it.fieldRefIf(Opcode.IPUT_OBJECT, concreteBuilderCls.type, TYPE_STRING)?.name
        }
        val builderIconField = concreteBuilderCls.instanceFields.singleOrNull { it.type == "Landroid/graphics/drawable/Icon;" }?.name ?: return null
        val builderLabelField = concreteBuilderCls.instanceFields.singleOrNull { it.type == TYPE_STRING && it.name != tokenWrittenField }?.name ?: return null
        val builderMethods = builderBaseDef.methods + concreteBuilderCls.methods
        val builderRunnableMethod = builderMethods.firstOrNull {
            it.matchesSig(params = listOf(TYPE_RUNNABLE), returnType = "V", static = false, abstract = false)
        }?.name ?: return null
        val builderBuildMethod = builderMethods.firstOrNull {
            it.matchesSig(params = emptyList(), returnType = descriptorCls.type, static = false, abstract = false)
        }?.name ?: return null

        return AccessPointTargets(
            orderFactory, controllerMutable, controllerCtor, immutableSetType,
            descriptorToJavaName(controllerCls.type), controllerOrderHelperField, controllerRegisterMethod,
            descriptorToJavaName(orderHelperCls.type), orderHelperCatalogField,
            descriptorToJavaName(immutableSetType), immutableSetCopy.name,
            descriptorToJavaName(descriptorCls.type), descriptorBuilderFactory,
            descriptorToJavaName(builderBaseType), descriptorToJavaName(concreteBuilderCls.type),
            builderTokenMethod.name, builderRunnableMethod, builderBuildMethod, builderIconField, builderLabelField,
        )
    }

    fun resolveSpacebarTriggerTargets(context: BytecodePatchContext, agenticClass: MutableClass): SpacebarTriggerTargets? {
        val dex = dexIndex(context)
        val langPickerDef = dex.allClasses.firstOrNull {
            it.containsAllClassStrings("floating_globe", "space_long_press_ime_picker", "LanguagePicker")
        } ?: return null
        val langPickerClass = context.mutableClassDefBy(langPickerDef.type)

        val consumeEventMethod = langPickerClass.methods.singleOrNull {
            it.parameterTypes.size == 1 && it.returnType == "Z" &&
                it.containsAllStrings("floating_globe", "space") &&
                it.hasInstruction { insn -> insn.literalIntValue() == -10022 }
        } ?: return null
        val eventType = consumeEventMethod.parameterTypes[0].toString()
        val eventActionField = dex.byType[eventType]?.instanceFields?.firstOrNull { f ->
            dex.byType[f.type]?.let { it.superclass == TYPE_ENUM && it.containsClassString("LONG_PRESS") } == true
        }?.name ?: "a"

        val consumeInsns = consumeEventMethod.implementation?.instructions?.toList() ?: return null
        val keyDataGetterRef = consumeInsns.firstNotNullOfOrNull {
            if (it.isInvokeVirtual()) it.methodRefIf(eventType, params = emptyList())?.takeIf { r -> r.returnType.startsWith("L") } else null
        } ?: return null
        val keyDataType = keyDataGetterRef.returnType
        val keyDataCodeField = consumeInsns.findFieldReadName(keyDataType, "I", Opcode.IGET) ?: return null
        val keyDataDataField = consumeInsns.findFieldReadName(keyDataType, TYPE_OBJECT) ?: return null
        val extGetContextMethod = consumeInsns.firstNotNullOfOrNull { insn ->
            if (!insn.isInvokeVirtual()) return@firstNotNullOfOrNull null
            insn.methodRefIf(params = emptyList(), returnType = TYPE_CONTEXT)
                ?.takeIf { it.definingClass == langPickerClass.type || it.definingClass == langPickerClass.superclass }?.name
        } ?: return null

        val initialStateMethod = langPickerClass.methods.singleOrNull { m ->
            !m.name.startsWith("morpheRambler") && !m.isPrivate &&
                m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == TYPE_EDITOR_INFO &&
                m.returnType == "J" && m.hasInstruction { it.literalLongValue() == 0x10000000000L }
        } ?: return null

        val agenticTriggerMethodObj = agenticClass.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = "Z", static = false) &&
                it.containsString("maybeShowOnboardingOrEduAndProceed")
        } ?: return null

        var agenticUiManagerField = "c"
        var uiManagerGetStateMethod = "h"
        val triggerInsns = agenticTriggerMethodObj.insns
        for (i in triggerInsns.indices) {
            val fieldRef = triggerInsns[i].fieldRefIf(Opcode.IGET_OBJECT, agenticClass.type) ?: continue
            val stateCall = ((i + 1)..minOf(triggerInsns.lastIndex, i + 8)).firstNotNullOfOrNull { j ->
                if (!triggerInsns[j].isInvokeVirtual()) return@firstNotNullOfOrNull null
                triggerInsns[j].methodRefIf(fieldRef.type, params = emptyList())
                    ?.takeIf { it.returnType.startsWith("L") && dex.byType[it.returnType]?.superclass == TYPE_ENUM }?.name
            }
            if (stateCall != null) {
                agenticUiManagerField = fieldRef.name
                uiManagerGetStateMethod = stateCall
                break
            }
        }

        val softKeyboardViewClass = dex.byType[TYPE_SOFT_KEYBOARD_VIEW]?.let { context.mutableClassDefBy(it.type) }
        val softKeyboardDispatchTouchMethod = softKeyboardViewClass?.methods?.singleOrNull {
            it.matchesSig("dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z")
        }
        val agenticConsumeMethod = agenticClass.methods.singleOrNull {
            it.matchesSig(params = listOf(eventType), returnType = "Z", static = false)
        } ?: return null
        val agenticIsActiveMethod = agenticConsumeMethod.insns.firstNotNullOfOrNull { insn ->
            if (!insn.isInvokeVirtual()) return@firstNotNullOfOrNull null
            insn.methodRefIf(params = emptyList(), returnType = "Z")
                ?.takeIf { it.definingClass == agenticClass.type || it.definingClass == agenticClass.superclass }?.name
        } ?: return null

        return SpacebarTriggerTargets(
            langPickerClass, consumeEventMethod, initialStateMethod, softKeyboardViewClass, softKeyboardDispatchTouchMethod,
            keyDataGetterRef.name, eventActionField, keyDataCodeField, keyDataDataField, extGetContextMethod,
            agenticIsActiveMethod, agenticTriggerMethodObj.name, descriptorToJavaName(agenticClass.type),
            agenticUiManagerField, uiManagerGetStateMethod,
        )
    }

    fun resolveVoiceOrbTargets(context: BytecodePatchContext): VoiceOrbTargets {
        val dex = dexIndex(context)
        return resolveVoiceOrbTargets(
            forEachClass = { block -> dex.allClasses.forEach(block) },
            classDefByOrNull = dex.byType::get,
            mutableClassDefBy = context::mutableClassDefBy,
        )
    }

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
            allClasses += cls
            var matchedUiMgrInClinit = false
            var matchedUiMgrInOther = false
            for (method in cls.methods) {
                if (method.matchesSig("onComputeInsets", listOf(INPUT_METHOD_SERVICE_INSETS_TYPE), "V", static = false, abstract = false) &&
                    method.implementation != null
                ) computeInsetsCandidates += cls to method
                if (method.matchesSig("getDumpableTag", emptyList(), TYPE_STRING, static = false)) {
                    if (imeManagerDef == null && method.containsString("InputMethodEntryManager")) imeManagerDef = cls
                    if (enabledEntriesTagDef == null && method.containsString("EnabledInputMethodEntriesNotification")) enabledEntriesTagDef = cls
                    if (nativeToolbarDef == null && method.containsString("AccessoryInputModeNotification")) nativeToolbarDef = cls
                }
                if (method.containsString(DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG)) {
                    if (method.name == "<clinit>") matchedUiMgrInClinit = true else if (!matchedUiMgrInClinit) matchedUiMgrInOther = true
                }
            }
            if (matchedUiMgrInClinit) defaultUiManagerClinitCandidates += cls
            else if (matchedUiMgrInOther) defaultUiManagerAnyMethodCandidates += cls
        }

        if (computeInsetsCandidates.isEmpty()) {
            failPatch("Could not locate InputMethodService.onComputeInsets(InputMethodService\$Insets)V in target APK.")
        }

        fun scoreComputeInsets(pair: Pair<ClassDef, Method>): Long {
            val (cls, method) = pair
            var score = 0L
            if ((cls.accessFlags and (AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value)) == 0) score += 100L
            if (cls.superclass == INPUT_METHOD_SERVICE_TYPE) score += 50L
            if (method.referencesType(TYPE_INPUT_VIEW) || cls.instanceFields.any { it.type == TYPE_INPUT_VIEW }) score += 40L
            if (method.hasInstruction { it.fieldRefOrNull?.let { f -> f.definingClass == INPUT_METHOD_SERVICE_INSETS_TYPE && f.name == "visibleTopInsets" } == true }) score += 40L
            return score * 1_000_000L + (method.implementation?.instructions?.count() ?: 0).coerceAtMost(999_999).toLong()
        }

        val computeInsetsClass = mutableClassDefBy(computeInsetsCandidates.maxByOrNull(::scoreComputeInsets)!!.first.type)
        val computeInsetsMethod = computeInsetsClass.methods.singleOrNull {
            it.matchesSig("onComputeInsets", listOf(INPUT_METHOD_SERVICE_INSETS_TYPE), "V", static = false, abstract = false)
        } ?: failPatch("Could not resolve mutable onComputeInsets(InputMethodService\$Insets)V on ${computeInsetsClass.type}")
        val configurationChangedMethod = computeInsetsClass.methods.singleOrNull {
            it.matchesSig("onConfigurationChanged", listOf(CONFIGURATION_TYPE), "V", static = false, abstract = false) && it.implementation != null
        }
        val accessPointsPanelMeasureMethod = classDefByOrNull(ACCESS_POINTS_PANEL_TYPE)?.let { panelDef ->
            mutableClassDefBy(panelDef.type).methods.singleOrNull {
                it.matchesSig("onMeasure", listOf("I", "I"), "V", static = false, abstract = false) && it.implementation != null
            }
        }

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

        imeManagerDef?.let { mgrDef ->
            imeManagerClass = descriptorToJavaName(mgrDef.type)
            mgrDef.methods.singleOrNull {
                it.matchesSig(params = listOf(TYPE_CONTEXT), returnType = mgrDef.type, static = true)
            }?.let { imeManagerGetInstance = it.name }
            mgrDef.methods.singleOrNull { m ->
                val p = m.paramTypeList
                !m.isStatic && m.returnType == "V" && p.size == 2 && p[0].startsWith("L") && p[1].startsWith("L") &&
                    m.containsString("setCurrentInputMethodEntry")
            }?.let { switchMethod ->
                imeManagerSwitch = switchMethod.name
                val entryType = switchMethod.parameterTypes[0].toString()
                val sourceType = switchMethod.parameterTypes[1].toString()
                mgrDef.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = entryType, static = false) }
                    ?.let { imeManagerGetCurrent = it.name }
                switchSourceClass = descriptorToJavaName(sourceType)
                classDefByOrNull(sourceType)?.let { findEnumFieldByName(it, "LANGUAGE_PICKER") }?.let { switchSourceField = it }

                switchMethod.insns.firstNotNullOfOrNull { insn ->
                    if (!insn.isInvokeStatic()) return@firstNotNullOfOrNull null
                    val ref = insn.methodRefIf(params = emptyList()) ?: return@firstNotNullOfOrNull null
                    if (ref.returnType.startsWith("L") && ref.returnType != sourceType && ref.definingClass != mgrDef.type &&
                        classDefByOrNull(ref.definingClass)?.hasDumpableTag("EnabledInputMethodEntriesNotification") == true
                    ) ref else null
                }?.let { enabledCall ->
                    enabledEntriesClass = descriptorToJavaName(enabledCall.definingClass)
                    enabledEntriesMethod = enabledCall.name
                    resolvedEnabledEntries = true
                }
            }
        }

        if (!resolvedEnabledEntries) {
            enabledEntriesTagDef?.let { holderDef ->
                holderDef.methods.singleOrNull {
                    it.matchesSig(params = emptyList(), static = true) && it.returnType.startsWith("L") && it.returnType != holderDef.type
                }?.let {
                    enabledEntriesClass = descriptorToJavaName(holderDef.type)
                    enabledEntriesMethod = it.name
                }
            }
        }

        val toolbarDef = nativeToolbarDef
        if (toolbarDef != null) {
            nativeToolbarClass = descriptorToJavaName(toolbarDef.type)
            val startModeMethod = toolbarDef.methods.singleOrNull { m ->
                val p = m.paramTypeList
                m.isStatic && m.returnType == "V" && p.size == 2 && p[0].startsWith("L") && p[1] == "Z" &&
                    m.containsString(ACCESSORY_START_MODE_LOG)
            }
            if (startModeMethod != null) {
                val modeEnumType = startModeMethod.parameterTypes[0].toString()
                val voiceEnumField = classDefByOrNull(modeEnumType)?.let { findEnumFieldByName(it, "VOICE") }
                val modeEnumArrayType = "[$modeEnumType"
                val removeModesMethod = toolbarDef.methods.singleOrNull {
                    it.matchesSig(params = listOf(modeEnumArrayType), returnType = "V", static = true) && it.containsString(ACCESSORY_END_MODE_LOG)
                } ?: toolbarDef.methods.firstOrNull {
                    it.matchesSig(params = listOf(modeEnumArrayType), returnType = "V", static = true)
                }
                if (voiceEnumField != null) {
                    findStaticModeInvoker(toolbarDef, startModeMethod, listOf(modeEnumType, "Z"), modeEnumType, voiceEnumField)?.let { nativeToolbarOpen = it }
                    findStaticModeInvoker(toolbarDef, removeModesMethod, listOf(modeEnumArrayType), modeEnumType, voiceEnumField)?.let { nativeToolbarClose = it }
                }
            }
        }

        fun matchRamblerUiModeSelectMethod(owner: ClassDef, method: Method, requireHeaderWidgetNames: Boolean): RamblerUiModeSelectMatch? {
            if (!method.matchesSig(params = emptyList(), static = true, abstract = false)) return null
            val retType = method.returnType
            if (!retType.startsWith("L") || retType == TYPE_STRING || retType == TYPE_OBJECT || retType == owner.type) return null
            val retEnumDef = classDefByOrNull(retType)
            if (retEnumDef != null && retEnumDef.superclass != TYPE_ENUM) return null
            val insns = method.implementation?.instructions?.toList() ?: return null
            if (insns.size < 6) return null

            val codeAddrs = insns.buildCodeAddresses()
            val condInvokeIdx = insns.indices.firstOrNull {
                insns[it].isInvokeStatic() && insns[it].methodRefIf(toolbarDef?.type, params = emptyList(), returnType = "Z") != null
            } ?: return null
            val condReg = insns.getOrNull(condInvokeIdx + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT }
                ?.let { (it as? OneRegisterInstruction)?.registerA } ?: return null
            val branchIdx = ((condInvokeIdx + 2) until insns.size).firstOrNull {
                (insns[it].opcode == Opcode.IF_EQZ || insns[it].opcode == Opcode.IF_NEZ) &&
                    (insns[it] as? OneRegisterInstruction)?.registerA == condReg
            } ?: return null
            val targetIdx = insns.resolveBranchTargetIndex(codeAddrs, branchIdx)?.takeIf { it > branchIdx } ?: return null

            fun enumSgetsIn(range: IntRange) = buildSet {
                for (i in range) insns[i].fieldRefIf(Opcode.SGET_OBJECT, retType, retType)?.let { add(it.name) }
            }
            if (enumSgetsIn(insns.indices).size != 2) return null
            val fallthroughField = enumSgetsIn((branchIdx + 1) until targetIdx).singleOrNull() ?: return null
            val targetField = enumSgetsIn(targetIdx until insns.size).singleOrNull() ?: return null
            if (fallthroughField == targetField || ((branchIdx + 1) until insns.size).none { insns[it].opcode == Opcode.RETURN_OBJECT }) return null

            val isEqz = insns[branchIdx].opcode == Opcode.IF_EQZ
            val vkField = if (isEqz) fallthroughField else targetField
            val widgetField = if (isEqz) targetField else fallthroughField
            val headerEnum = retEnumDef?.let { findEnumFieldByName(it, "HEADER") }
            val widgetEnum = retEnumDef?.let { findEnumFieldByName(it, "WIDGET") }
            if (requireHeaderWidgetNames && (headerEnum == null || widgetEnum == null)) return null
            if (headerEnum != null && widgetEnum != null && (vkField != headerEnum || widgetField != widgetEnum)) return null
            return RamblerUiModeSelectMatch(owner.type, method, retType, vkField)
        }

        val defaultUiManagerDef: ClassDef? = when {
            defaultUiManagerClinitCandidates.size == 1 -> defaultUiManagerClinitCandidates.single()
            defaultUiManagerClinitCandidates.size > 1 ->
                failPatch("FAIL-CLOSED: Ambiguous DefaultRamblerUiManager classes: ${defaultUiManagerClinitCandidates.map { it.type }}")
            defaultUiManagerAnyMethodCandidates.isNotEmpty() -> {
                val filtered = defaultUiManagerAnyMethodCandidates.filter { cls ->
                    cls.methods.any { m ->
                        m.matchesSig(params = emptyList(), static = true, abstract = false) &&
                            m.returnType.startsWith("L") && m.returnType != TYPE_STRING &&
                            m.returnType != TYPE_OBJECT && m.returnType != cls.type && m.implementation != null
                    }
                }
                when {
                    filtered.size == 1 -> filtered.single()
                    filtered.size > 1 -> failPatch("FAIL-CLOSED: Ambiguous DefaultRamblerUiManager fallback classes: ${filtered.map { it.type }}")
                    else -> null
                }
            }
            else -> null
        }

        val modeSelectMatch: RamblerUiModeSelectMatch? = when {
            defaultUiManagerDef != null -> {
                val matches = defaultUiManagerDef.methods.mapNotNull { matchRamblerUiModeSelectMethod(defaultUiManagerDef, it, false) }
                matches.singleOrNull() ?: failPatch(
                    "FAIL-CLOSED: DefaultRamblerUiManager (${defaultUiManagerDef.type}) exists in target APK, " +
                        "but its static zero-arg view-area mode selector did not match uniquely (found ${matches.size} matches).",
                )
            }
            toolbarDef != null -> {
                val structural = allClasses.filter { it.type != toolbarDef.type }.flatMap { cls ->
                    cls.methods.mapNotNull { matchRamblerUiModeSelectMethod(cls, it, true) }
                }
                if (structural.size > 1) {
                    failPatch("FAIL-CLOSED: Multiple structural DefaultRamblerUiManager mode-selector matches found: ${structural.map { "${it.ownerType}->${it.method.name}" }}")
                }
                structural.singleOrNull()
            }
            else -> null
        }

        val ramblerUiModeSelectMethod = modeSelectMatch?.let { match ->
            mutableClassDefBy(match.ownerType).methods.singleOrNull {
                it.matchesSig(match.method.name, emptyList(), match.vkAreaEnumType, static = true)
            } ?: failPatch("FAIL-CLOSED: Could not resolve mutable ${match.ownerType}->${match.method.name}()${match.vkAreaEnumType}")
        }

        return VoiceOrbTargets(
            computeInsetsMethod, configurationChangedMethod, accessPointsPanelMeasureMethod,
            imeManagerClass, imeManagerGetInstance, imeManagerGetCurrent, imeManagerSwitch,
            enabledEntriesClass, enabledEntriesMethod, switchSourceClass, switchSourceField,
            nativeToolbarClass, nativeToolbarOpen, nativeToolbarClose,
            ramblerUiModeSelectMethod, modeSelectMatch?.vkAreaEnumType, modeSelectMatch?.vkAreaEnumField,
        )
    }

    private fun findStaticModeInvoker(
        ownerDef: ClassDef,
        targetMethod: Method?,
        targetParams: List<String>,
        modeEnumType: String,
        enumFieldName: String,
    ): String? = targetMethod?.let { target ->
        ownerDef.methods.singleOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = "V", static = true) &&
                m.hasInstruction { it.isInvokeStatic() && it.methodRefIf(ownerDef.type, target.name, targetParams) != null } &&
                m.hasInstruction { it.fieldRefIf(Opcode.SGET_OBJECT, modeEnumType, modeEnumType, enumFieldName) != null }
        }?.name
    }

    private fun resolveAccessoryModeCore(byType: (String) -> ClassDef?, accessoryMode: ClassDef): AccessoryModeCore {
        val startModeMethod = accessoryMode.methods.singleOrNull { m ->
            val p = m.paramTypeList
            m.isStatic && m.returnType == "V" && p.size == 2 && p[0].startsWith("L") && p[1] == "Z" &&
                m.containsString(ACCESSORY_START_MODE_LOG)
        } ?: failPatch("Could not locate AccessoryInputModeNotification.notifyStartMode on ${accessoryMode.type}")
        val modeEnumType = startModeMethod.parameterTypes[0].toString()
        val modeEnumDef = byType(modeEnumType) ?: failPatch("Could not resolve mode enum $modeEnumType")
        val voiceEnumField = findEnumFieldByName(modeEnumDef, "VOICE") ?: failPatch("Could not locate VOICE enum field on $modeEnumType")
        val ramblerEnumField = findEnumFieldByName(modeEnumDef, "RAMBLER") ?: failPatch("Could not locate RAMBLER enum field on $modeEnumType")
        return AccessoryModeCore(startModeMethod, modeEnumType, voiceEnumField, ramblerEnumField)
    }

    fun resolveNativeVoiceToolbarRamblerFixTargets(context: BytecodePatchContext): NativeVoiceToolbarRamblerFixTargets? {
        val dex = dexIndex(context)
        var facilitatorDef: ClassDef? = null
        var accessoryModeDef: ClassDef? = null
        for (cls in dex.allClasses) {
            if (facilitatorDef == null && cls.methods.any {
                    it.containsString("com/google/android/apps/inputmethod/libs/voiceime/VoiceKeyboardFacilitator") ||
                        it.containsString("VoiceKeyboardFacilitator.java") ||
                        it.containsString("keyboard is not ready, pending to show voice UI [UD]")
                }
            ) facilitatorDef = cls
            if (accessoryModeDef == null && cls.hasDumpableTag("AccessoryInputModeNotification")) accessoryModeDef = cls
            if (facilitatorDef != null && accessoryModeDef != null) break
        }
        val facilitator = facilitatorDef ?: return null
        val accessoryMode = accessoryModeDef ?: return null
        val core = resolveAccessoryModeCore(dex.byType::get, accessoryMode)
        val facilitatorModeField = facilitator.instanceFields.singleOrNull { it.type == core.modeEnumType }
            ?: failPatch("Could not locate unique ${core.modeEnumType} mode field on VoiceKeyboardFacilitator (${facilitator.type})")

        data class Guard(
            val clsType: String, val name: String, val params: List<String>,
            val insertIdx: Int, val skipIdx: Int, val curReg: Int, val startedReg: Int, val facReg: Int, val voiceReg: Int,
        )
        fun scanGuard(clsType: String, method: Method): Guard? {
            if (!method.isConcreteInstance || method.returnType != "V" ||
                method.parameterTypes.size != 3 || method.parameterTypes[2].toString() != TYPE_VIEW
            ) return null
            val insns = method.insns
            if (insns.size < 10) return null
            val codeAddrs = insns.buildCodeAddresses()

            for (i in 0 until insns.size - 6) {
                if (!insns[i].isInvokeStatic() ||
                    insns[i].methodRefIf(accessoryMode.type, params = emptyList(), returnType = core.modeEnumType) == null
                ) continue
                val curReg = insns.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
                    ?.let { (it as? OneRegisterInstruction)?.registerA } ?: continue

                var startedReg: Int? = null
                var facReg: Int? = null
                var voiceReg: Int? = null
                var ifNeIdx: Int? = null
                var ifEqIdx: Int? = null
                var ifEqzIdx: Int? = null
                var skipTargetIdx: Int? = null
                fun recordSkip(j: Int, onHit: (Int) -> Unit) {
                    val t = insns.resolveBranchTargetIndex(codeAddrs, j) ?: return
                    if (skipTargetIdx == null || skipTargetIdx == t) {
                        skipTargetIdx = t
                        onHit(j)
                    }
                }
                fun TwoRegisterInstruction.compares(a: Int, b: Int) =
                    (registerA == a && registerB == b) || (registerA == b && registerB == a)

                for (j in (i + 2) until minOf(insns.size, i + 10)) {
                    val insn = insns[j]
                    when (insn.opcode) {
                        Opcode.IGET_OBJECT -> if (insn is TwoRegisterInstruction &&
                            insn.fieldRefIf(Opcode.IGET_OBJECT, facilitator.type, core.modeEnumType, facilitatorModeField.name) != null
                        ) {
                            startedReg = insn.registerA
                            facReg = insn.registerB
                        }
                        Opcode.SGET_OBJECT -> if (insn is OneRegisterInstruction &&
                            insn.fieldRefIf(Opcode.SGET_OBJECT, core.modeEnumType, core.modeEnumType, core.voiceEnumField) != null
                        ) voiceReg = insn.registerA
                        Opcode.IF_NE -> {
                            val sReg = startedReg
                            val vReg = voiceReg
                            if (sReg != null && vReg != null && insn is TwoRegisterInstruction && insn.compares(sReg, vReg)) {
                                recordSkip(j) { ifNeIdx = it }
                            }
                        }
                        Opcode.IF_EQ -> {
                            val vReg = voiceReg
                            if (vReg != null && insn is TwoRegisterInstruction && insn.compares(curReg, vReg)) {
                                recordSkip(j) { ifEqIdx = it }
                            }
                        }
                        Opcode.IF_EQZ -> if (insn is OneRegisterInstruction && insn.registerA == curReg) recordSkip(j) { ifEqzIdx = it }
                        else -> Unit
                    }
                }

                val sReg = startedReg ?: continue
                val fReg = facReg ?: continue
                val vReg = voiceReg ?: continue
                val nIdx = ifNeIdx ?: continue
                val eIdx = ifEqIdx ?: continue
                val zIdx = ifEqzIdx ?: continue
                val targetIdx = skipTargetIdx ?: continue
                val insertIdx = maxOf(nIdx, eIdx, zIdx) + 1
                if (insertIdx >= targetIdx) continue

                val body = insns.subList(insertIdx, targetIdx)
                val clearsMode = body.any {
                    it is TwoRegisterInstruction && it.registerB == fReg &&
                        it.fieldRefIf(Opcode.IPUT_OBJECT, facilitator.type, core.modeEnumType, facilitatorModeField.name) != null
                }
                if (!clearsMode || body.none { it.opcode == Opcode.RETURN_VOID }) continue
                return Guard(clsType, method.name, method.paramTypeList, insertIdx, targetIdx, curReg, sReg, fReg, vReg)
            }
            return null
        }

        val matches = mutableListOf<Guard>()
        for (cls in dex.allClasses) {
            if (cls.instanceFields.none { it.type == facilitator.type }) continue
            for (method in cls.methods) {
                val hit = scanGuard(cls.type, method) ?: continue
                matches += hit
            }
        }

        val m = matches.singleOrNull()
            ?: failPatch("Expected exactly 1 VoiceKeyboardFacilitator widget-mode guard on ${facilitator.type}, found ${matches.size}")
        val mutableMethod = context.mutableClassDefBy(m.clsType).methods.singleOrNull { it.matchesSig(m.name, m.params, "V") }
            ?: failPatch("Could not resolve mutable ${m.clsType}->${m.name}")
        val live = scanGuard(m.clsType, mutableMethod)
            ?: failPatch("Could not re-locate widget-mode guard on mutable ${m.clsType}->${m.name}")
        return NativeVoiceToolbarRamblerFixTargets(
            mutableMethod, live.insertIdx, live.skipIdx, live.curReg, live.startedReg, live.facReg, live.voiceReg,
            core.modeEnumType, core.ramblerEnumField, facilitator.type, facilitatorModeField.name,
        )
    }

    fun resolveVoiceToolbarParityTargets(context: BytecodePatchContext): VoiceToolbarParityTargets? {
        val dex = dexIndex(context)
        val launchCandidates = mutableListOf<Pair<ClassDef, Method>>()
        val selectorCandidates = mutableListOf<Pair<ClassDef, Method>>()
        var accessoryModeDef: ClassDef? = null
        var abstractUiControllerDef: ClassDef? = null

        for (cls in dex.allClasses) {
            for (method in cls.methods) {
                if (method.isStatic && method.returnType == "V" && method.parameterTypes.size == 2 &&
                    method.matchesSig(params = listOf(TYPE_STRING, "Ljava/util/function/Consumer;"), returnType = "V", static = true) &&
                    method.containsString("dispatching LAUNCH_VOICE_IME, data=%s [RD]")
                ) launchCandidates += cls to method
                if (method.isStatic && method.returnType == "Z" && method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == TYPE_CONTEXT &&
                    method.containsString("pref_key_switch_to_muse")
                ) selectorCandidates += cls to method
                if (accessoryModeDef == null && method.matchesSig("getDumpableTag", emptyList(), TYPE_STRING, static = false) &&
                    method.containsString("AccessoryInputModeNotification")
                ) accessoryModeDef = cls
                if (abstractUiControllerDef == null && method.name == "<clinit>" && method.containsString(ABSTRACT_UI_CONTROLLER_LOG_TAG)) {
                    abstractUiControllerDef = cls
                }
            }
        }

        val accessoryMode = accessoryModeDef ?: return null
        if (launchCandidates.isEmpty()) return null
        val (launchClassDef, launchMethodDef) = launchCandidates.singleOrNull()
            ?: failPatch("Expected exactly 1 VoiceImeUtils.sendLaunchVoiceEventToInputBundle method, found ${launchCandidates.size}")
        val (selectorClassDef, selectorMethodDef) = selectorCandidates.singleOrNull()
            ?: failPatch("Expected exactly 1 static Rambler selector method referencing pref_key_switch_to_muse, found ${selectorCandidates.size}")

        val mutableLaunchMethod = context.mutableClassDefBy(launchClassDef.type).methods.single {
            it.matchesSig(launchMethodDef.name, listOf(TYPE_STRING, "Ljava/util/function/Consumer;"), "V")
        }
        val launchInsns = mutableLaunchMethod.implementation?.instructions?.toList()
            ?: failPatch("Launch voice method ${launchClassDef.type}->${launchMethodDef.name} has no body")
        var constIdx = -1
        var keyCodeReg = -1
        var eventMoveIdx = -1
        var eventReg = -1
        var eventType: String? = null
        for (i in launchInsns.indices) {
            val insn = launchInsns[i]
            if (insn.literalIntValue() != -10042 || insn !is OneRegisterInstruction) continue
            for (j in (i + 1) until minOf(launchInsns.size - 1, i + 4)) {
                val mRef = launchInsns[j].takeIf { it.isInvokeStatic() }
                    ?.methodRefIf(params = listOf("I", TYPE_OBJECT))?.takeIf { it.returnType.startsWith("L") }
                val moveRes = launchInsns.getOrNull(j + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
                if (mRef != null && moveRes != null) {
                    constIdx = i
                    keyCodeReg = insn.registerA
                    eventMoveIdx = j + 1
                    eventReg = moveRes.registerA
                    eventType = mRef.returnType
                    break
                }
            }
            if (constIdx >= 0) break
        }
        val resolvedEventType = eventType?.takeIf { constIdx >= 0 && eventMoveIdx >= 0 }
            ?: failPatch("Could not locate -10042 -> Event.create(I, Object) pattern in ${launchClassDef.type}->${launchMethodDef.name}")

        val agEventCandidates = mutableListOf<Method>()
        for (cls in dex.allClasses) {
            cls.methods.filterTo(agEventCandidates) {
                !it.isStatic && it.returnType == "Z" && it.parameterTypes.size == 1 &&
                    it.parameterTypes[0].toString() == resolvedEventType &&
                    it.hasInstruction { insn -> insn.literalIntValue() == -10217 }
            }
        }
        val agInsns = (agEventCandidates.singleOrNull() ?: failPatch(
            "Expected exactly 1 non-static ($resolvedEventType)Z -10217 handler for event source fingerprinting, found ${agEventCandidates.size}",
        )).implementation?.instructions?.toList() ?: failPatch("AgenticDictationExtension event handler has no body")

        var eventSourceTriple: Triple<String, String, String>? = null
        for (i in agInsns.indices) {
            if (agInsns[i].literalIntValue() != -10217) continue
            for (j in (i + 1) until minOf(agInsns.size - 5, i + 30)) {
                val iget = agInsns[j] as? TwoRegisterInstruction ?: continue
                val fRef = iget.fieldRefIf(Opcode.IGET_OBJECT, resolvedEventType, TYPE_OBJECT) ?: continue
                val next1 = agInsns.getOrNull(j + 1) as? OneRegisterInstruction ?: continue
                val sRef = next1.fieldRefIf(Opcode.SGET_OBJECT, type = TYPE_OBJECT) ?: continue
                val next2 = agInsns.getOrNull(j + 2) as? TwoRegisterInstruction ?: continue
                if (next2.opcode == Opcode.IF_EQ &&
                    ((next2.registerA == iget.registerA && next2.registerB == next1.registerA) ||
                        (next2.registerB == iget.registerA && next2.registerA == next1.registerA))
                ) {
                    eventSourceTriple = Triple(fRef.name, descriptorToJavaName(sRef.definingClass), sRef.name)
                    break
                }
            }
            if (eventSourceTriple != null) break
        }
        val (eventSourceField, accessPointSourceClass, accessPointSourceField) = eventSourceTriple
            ?: failPatch("Could not locate event source Object field / access-point marker on $resolvedEventType in -10217 handler")

        val core = resolveAccessoryModeCore(dex.byType::get, accessoryMode)
        val endModeMethod = accessoryMode.methods.singleOrNull {
            it.isStatic && it.returnType == "V" && it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString().startsWith("[L") && it.containsString(ACCESSORY_END_MODE_LOG)
        } ?: failPatch("Could not locate AccessoryInputModeNotification.notifyEndMode on ${accessoryMode.type}")
        val getNotificationMethod = accessoryMode.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = accessoryMode.type, static = true)
        } ?: failPatch("Could not locate static current-instance getter on ${accessoryMode.type}")
        val modesListField = accessoryMode.instanceFields.singleOrNull()
            ?: failPatch("Expected single mode-stack instance field on ${accessoryMode.type}, found ${accessoryMode.instanceFields.count()}")

        fun Method.modeEnumFields() = buildSet {
            insns.forEach { it.fieldRefIf(Opcode.SGET_OBJECT, core.modeEnumType, core.modeEnumType)?.let { f -> add(f.name) } }
        }
        val isRamblerMethod = accessoryMode.methods.singleOrNull {
            it.matchesSig(params = emptyList(), returnType = "Z", static = true) && it.modeEnumFields() == setOf(core.ramblerEnumField)
        } ?: failPatch("Could not locate isRamblerMode() on ${accessoryMode.type}")
        fun modeTrigger(expectedField: String, calleeName: String, label: String) = accessoryMode.methods.singleOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = "V", static = true) &&
                m.modeEnumFields() == setOf(expectedField) &&
                m.hasInstruction { it.isInvokeStatic() && it.methodRefIf(accessoryMode.type, calleeName) != null }
        } ?: failPatch("Could not locate $label() on ${accessoryMode.type}")
        val endRamblerMethod = modeTrigger(core.ramblerEnumField, endModeMethod.name, "endRamblerMode")
        val openVoiceMethod = modeTrigger(core.voiceEnumField, core.startModeMethod.name, "startVoiceMode")

        var widgetIdleMethod: MutableMethod? = null
        var widgetBaseControllerType: String? = null
        var widgetBaseStateField: String? = null
        var widgetBaseStateType: String? = null
        abstractUiControllerDef?.let { baseUiDef ->
            val stateFields = baseUiDef.instanceFields.filter { field ->
                dex.byType[field.type]?.let { it.superclass == TYPE_ENUM && findEnumFieldByName(it, "IDLING") != null } == true
            }
            val stateField = stateFields.singleOrNull() ?: failPatch(
                "Could not locate unique IDLING state enum field on AbstractRamblerUiController (${baseUiDef.type}), found ${stateFields.size}",
            )
            val idlingEnumField = dex.byType[stateField.type]?.let { findEnumFieldByName(it, "IDLING") }
                ?: failPatch("Could not locate IDLING field on ${stateField.type}")
            val baseIdleMethod = baseUiDef.methods.singleOrNull { m ->
                m.matchesSig(params = emptyList(), returnType = "V", static = false, abstract = false) &&
                    m.hasInstruction { it.fieldRefIf(Opcode.SGET_OBJECT, stateField.type, name = idlingEnumField) != null } &&
                    m.hasInstruction { it.fieldRefIf(Opcode.IPUT_OBJECT, baseUiDef.type, name = stateField.name) != null }
            }
            if (baseIdleMethod != null) {
                val widgetMatches = mutableListOf<Pair<ClassDef, Method>>()
                for (cls in dex.bySuperclass[baseUiDef.type].orEmpty()) {
                    cls.methods.filter { m ->
                        m.matchesSig(baseIdleMethod.name, emptyList(), "V", static = false, abstract = false) &&
                            m.containsString("layout") &&
                            m.hasInstruction { it.isInvokeSuper() && it.methodRefIf(baseUiDef.type, baseIdleMethod.name) != null }
                    }.forEach { widgetMatches += cls to it }
                }
                if (widgetMatches.size > 1) {
                    failPatch("Expected at most 1 non-AL widget Rambler idle controller subclassing ${baseUiDef.type}, found ${widgetMatches.size}")
                }
                widgetMatches.singleOrNull()?.let { (wCls, wMethod) ->
                    widgetIdleMethod = context.mutableClassDefBy(wCls.type).methods.single { it.matchesSig(wMethod.name, emptyList(), "V") }
                    widgetBaseControllerType = baseUiDef.type
                    widgetBaseStateField = stateField.name
                    widgetBaseStateType = stateField.type
                }
            }
        }

        return VoiceToolbarParityTargets(
            mutableLaunchMethod, constIdx, keyCodeReg, eventMoveIdx, eventReg,
            descriptorToJavaName(selectorClassDef.type), selectorMethodDef.name,
            eventSourceField, accessPointSourceClass, accessPointSourceField,
            widgetIdleMethod, widgetBaseControllerType, widgetBaseStateField, widgetBaseStateType,
            descriptorToJavaName(accessoryMode.type), getNotificationMethod.name, modesListField.name,
            isRamblerMethod.name, endRamblerMethod.name, openVoiceMethod.name,
            descriptorToJavaName(core.modeEnumType), core.voiceEnumField,
        )
    }

    fun resolveUndoExtensionTargets(context: BytecodePatchContext): UndoExtensionTargets? {
        val dex = dexIndex(context)
        val softKeyboardClass = dex.byType[TYPE_SOFT_KEYBOARD_VIEW]?.let { context.mutableClassDefBy(it.type) } ?: return null
        val undoExtCandidates = mutableListOf<ClassDef>()
        val undoStackCandidates = mutableListOf<ClassDef>()
        val undoRangeCandidates = mutableListOf<ClassDef>()
        for (cls in dex.allClasses) {
            if (cls.methods.any { it.containsString("com/google/android/libraries/inputmethod/undo/UndoExtension") }) undoExtCandidates += cls
            if (cls.methods.any { it.containsString("com/google/android/libraries/inputmethod/undo/UndoStack") }) undoStackCandidates += cls
            if (cls.methods.any { it.name == "toString" && it.parameterTypes.isEmpty() && it.containsString("UndoRange(olderChunks=") }) undoRangeCandidates += cls
        }

        val undoExtDef = undoExtCandidates.singleOrNull() ?: return null
        val undoStackDef = undoStackCandidates.firstOrNull { it.type != undoExtDef.type } ?: return null
        val undoRangeDef = undoRangeCandidates.singleOrNull() ?: return null
        val undoStackField = undoExtDef.instanceFields.singleOrNull { it.type == undoStackDef.type } ?: return null
        val undoSuspendedField = undoExtDef.instanceFields.singleOrNull { it.type == "Z" } ?: return null
        val undoStepMethod = undoExtDef.methods.singleOrNull { m ->
            m.matchesSig(params = listOf("I"), returnType = "V", static = false) &&
                m.hasInstruction { it.opcode == Opcode.ADD_INT || it.opcode == Opcode.ADD_INT_2ADDR } &&
                !m.hasInstruction { it.methodRefOrNull?.name == "hasPrevious" }
        } ?: return null
        val undoStackGetRangeMethod = undoStackDef.methods.singleOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = undoRangeDef.type, static = false) &&
                !m.hasInstruction { it.methodRefOrNull?.name == "clear" }
        } ?: return null

        val toStringInsns = undoRangeDef.methods.singleOrNull { it.matchesSig("toString", emptyList()) }?.insns ?: return null
        var lastStr: String? = null
        var olderField: String? = null
        var newerField: String? = null
        var currentIdField: String? = null
        for (insn in toStringInsns) {
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> lastStr = insn.stringRefOrNull
                Opcode.IGET -> {
                    val fName = insn.fieldRefIf(Opcode.IGET, undoRangeDef.type, "I")?.name ?: continue
                    when (lastStr) {
                        "UndoRange(olderChunks=" -> if (olderField == null) olderField = fName
                        ", newerChunks=" -> if (newerField == null) newerField = fName
                        ", currentChunkId=" -> if (currentIdField == null) currentIdField = fName
                    }
                }
                else -> Unit
            }
        }
        if (olderField == null || newerField == null || currentIdField == null) return null
        val mutableUndoExt = context.mutableClassDefBy(undoExtDef.type)
        val undoCtor = mutableUndoExt.methods.singleOrNull { it.name == "<init>" && it.implementation != null } ?: return null
        return UndoExtensionTargets(
            mutableUndoExt, undoCtor, descriptorToJavaName(undoExtDef.type),
            undoStackField.name, undoSuspendedField.name, undoStepMethod.name, undoStackGetRangeMethod.name,
            olderField, newerField, currentIdField, softKeyboardClass,
        )
    }

    internal fun findEnumFieldByName(enumDef: ClassDef, enumName: String): String? {
        if (enumDef.staticFields.any { it.name == enumName && it.type == enumDef.type }) return enumName
        val insns = enumDef.methods.firstOrNull { it.name == "<clinit>" }?.insns ?: return null
        val regStrings = mutableMapOf<Int, String>()
        for (i in insns.indices) {
            val insn = insns[i]
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    insn.stringRefOrNull?.let { regStrings[reg] = it } ?: regStrings.remove(reg)
                }
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                    val two = insn as? TwoRegisterInstruction ?: continue
                    regStrings[two.registerB]?.let { regStrings[two.registerA] = it } ?: regStrings.remove(two.registerA)
                }
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> {
                    val ref = insn.methodRefIf(name = "<init>") ?: continue
                    val p = ref.parameterTypes
                    if ((ref.definingClass == enumDef.type || ref.definingClass == TYPE_ENUM) &&
                        p.size >= 2 && p[0].toString() == TYPE_STRING && p[1].toString() == "I"
                    ) {
                        val regs = insn.invokeRegisters()?.takeIf { it.size >= 3 } ?: continue
                        if (regStrings[regs[1]] == enumName) {
                            for (j in (i + 1) until minOf(insns.size, i + 5)) {
                                if ((insns[j] as? OneRegisterInstruction)?.registerA == regs[0]) {
                                    insns[j].fieldRefIf(Opcode.SPUT_OBJECT, enumDef.type, enumDef.type)?.let { return it.name }
                                }
                            }
                        }
                    }
                }
                else -> clearOverwrittenRegister(insn, regStrings)
            }
        }
        return null
    }

    fun resolveBluetoothAudioTargets(context: BytecodePatchContext): BluetoothAudioTargets {
        val dex = dexIndex(context)
        var micStreamClassType: String? = null
        var micStreamStartIdx = -1
        var micStreamRecReg = -1
        var btFlagOwnerType: String? = null
        var btFlagFieldName: String? = null
        var focusHandlerClassType: String? = null
        var focusReqMethodName: String? = null
        var focusReqTimeoutIdx = -1
        var focusReqTimeoutReg = -1
        var focusRelMethodName: String? = null
        var focusRelClearIdx = -1
        var focusRelAmReg = -1

        for (cls in dex.bySuperclass["Ljava/io/InputStream;"].orEmpty()) {
            if (cls.instanceFields.none { it.type == "Landroid/media/AudioRecord;" }) continue
            val ctor = cls.methods.firstOrNull { it.matchesSig("<init>", emptyList(), "V") } ?: continue
            if (ctor.implementation != null &&
                (ctor.containsString("couldn't start recording") || cls.methods.any { it.containsString("MicrophoneInputStream") })
            ) {
                val insns = ctor.insns
                val startIdx = insns.indexOfFirst { it.methodRefIf("Landroid/media/AudioRecord;", "startRecording", emptyList(), "V") != null }
                if (startIdx >= 0 && insns[startIdx].invokeArgRegister(0) != null) {
                    micStreamClassType = cls.type
                    break
                }
            }
        }

        for (cls in dex.allClasses) {
            if (btFlagOwnerType == null) {
                val insns = cls.methods.firstOrNull { it.name == "<clinit>" }?.insns.orEmpty()
                for (idx in insns.indices) {
                    if (insns[idx].stringRefOrNull != "enable_use_bluetooth_setting") continue
                    ((idx + 1) until minOf(insns.size, idx + 8))
                        .firstNotNullOfOrNull { insns[it].fieldRefIf(Opcode.SPUT_OBJECT, cls.type)?.name }
                        ?.let {
                            btFlagOwnerType = cls.type
                            btFlagFieldName = it
                        }
                    if (btFlagOwnerType != null) break
                }
            }

            if (focusHandlerClassType == null && cls.instanceFields.any { it.type == "Landroid/media/AudioManager;" } &&
                cls.methods.any { it.containsString("com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler") }
            ) {
                focusHandlerClassType = cls.type
                for (method in cls.methods) {
                    val insns = method.insns
                    if (focusReqMethodName == null && method.matchesSig(params = listOf(TYPE_RUNNABLE), returnType = "Z", static = false) &&
                        method.containsString("Current device is not the desired bluetooth device. Setting it now.")
                    ) {
                        focusReqMethodName = method.name
                    } else if (focusRelMethodName == null && method.matchesSig(params = emptyList(), returnType = "V", static = false) &&
                        method.containsString("Clearing communication device.")
                    ) {
                        val markerIdx = insns.indexOfFirst { it.stringRefOrNull == "Clearing communication device." }
                        if (markerIdx >= 0) {
                            for (i in (markerIdx + 1) until minOf(insns.size, markerIdx + 12)) {
                                val ref = insns[i].methodRefOrNull ?: continue
                                val isDirect = insns[i].methodRefIf("Landroid/media/AudioManager;", "clearCommunicationDevice", emptyList(), "V") != null
                                val isOutline = insns[i].isInvokeStatic() && ref.returnType == "V" &&
                                    ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "Landroid/media/AudioManager;" &&
                                    ("ExternalSyntheticApiModelOutline" in ref.definingClass ||
                                        dex.byType[ref.definingClass]?.methods?.any { m ->
                                            m.matchesSig(ref.name, listOf("Landroid/media/AudioManager;")) &&
                                                m.hasMethodCall("Landroid/media/AudioManager;", "clearCommunicationDevice")
                                        } == true)
                                if ((isDirect || isOutline) && insns[i].invokeArgRegister(0) != null) {
                                    focusRelMethodName = method.name
                                    break
                                }
                            }
                        }
                    }
                }
            }
            if (btFlagOwnerType != null && focusHandlerClassType != null) break
        }

        val voiceUtilsHit = if (btFlagOwnerType != null && btFlagFieldName != null) {
            dex.allClasses.firstOrNull { cls ->
                cls.methods.any { it.containsString("com/google/android/libraries/inputmethod/voice/utils/VoiceInputUtils") } &&
                    cls.methods.any { m ->
                        m.matchesSig(params = listOf(TYPE_CONTEXT), returnType = "Z", static = true) &&
                            m.hasInstruction { it.fieldRefOrNull?.let { f -> f.definingClass == btFlagOwnerType && f.name == btFlagFieldName } == true }
                    }
            }?.let { cls ->
                val target = cls.methods.first { m ->
                    m.matchesSig(params = listOf(TYPE_CONTEXT), returnType = "Z", static = true) &&
                        m.hasInstruction { it.fieldRefOrNull?.let { f -> f.definingClass == btFlagOwnerType && f.name == btFlagFieldName } == true }
                }
                val mutable = context.mutableClassDefBy(cls.type)
                mutable to mutable.methods.firstOrNull { it.matchesSig(target.name, listOf(TYPE_CONTEXT), "Z", static = true) }
            }
        } else null

        val micCtor = micStreamClassType?.let { t -> context.mutableClassDefBy(t).methods.firstOrNull { it.matchesSig("<init>", emptyList(), "V") } }
        if (micCtor != null) {
            val insns = micCtor.insns
            val startIdx = insns.indexOfFirst { it.methodRefIf("Landroid/media/AudioRecord;", "startRecording", emptyList(), "V") != null }
            if (startIdx >= 0) insns[startIdx].invokeArgRegister(0)?.let { reg ->
                micStreamStartIdx = startIdx
                micStreamRecReg = reg
            }
        }
        val focusClass = focusHandlerClassType?.let(context::mutableClassDefBy)
        val focusReqMethod = focusReqMethodName?.let { name -> focusClass?.methods?.firstOrNull { it.matchesSig(name, listOf(TYPE_RUNNABLE), "Z", static = false) } }
        if (focusReqMethod != null) {
            val insns = focusReqMethod.insns
            val markerIdx = insns.indexOfFirst { it.stringRefOrNull == "Current device is not the desired bluetooth device. Setting it now." }
            if (markerIdx >= 0) {
                for (i in (markerIdx + 1) until minOf(insns.size, markerIdx + 35)) {
                    if (insns[i].methodRefIf("Landroid/os/Handler;", "postDelayed", listOf(TYPE_RUNNABLE, "J")) == null) continue
                    val delayArgReg = insns[i].invokeArgRegister(2)
                    for (back in (i - 1) downTo maxOf(markerIdx, i - 8)) {
                        val op = insns[back].opcode
                        val regA = (insns[back] as? OneRegisterInstruction)?.registerA
                        if (op in setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE) &&
                            insns[back].literalLongValue() == 2000L && regA != null &&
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
        val focusRelMethod = focusRelMethodName?.let { name -> focusClass?.methods?.firstOrNull { it.matchesSig(name, emptyList(), "V", static = false) } }
        if (focusRelMethod != null) {
            val insns = focusRelMethod.insns
            val markerIdx = insns.indexOfFirst { it.stringRefOrNull == "Clearing communication device." }
            if (markerIdx >= 0) {
                for (i in (markerIdx + 1) until minOf(insns.size, markerIdx + 12)) {
                    val ref = insns[i].methodRefOrNull ?: continue
                    val isDirect = insns[i].methodRefIf("Landroid/media/AudioManager;", "clearCommunicationDevice", emptyList(), "V") != null
                    val isOutline = insns[i].isInvokeStatic() && ref.returnType == "V" &&
                        ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == "Landroid/media/AudioManager;" &&
                        ("ExternalSyntheticApiModelOutline" in ref.definingClass ||
                            dex.byType[ref.definingClass]?.methods?.any { m ->
                                m.matchesSig(ref.name, listOf("Landroid/media/AudioManager;")) &&
                                    m.hasMethodCall("Landroid/media/AudioManager;", "clearCommunicationDevice")
                            } == true)
                    if (isDirect || isOutline) {
                        insns[i].invokeArgRegister(0)?.let { amReg ->
                            focusRelClearIdx = i
                            focusRelAmReg = amReg
                        }
                        if (focusRelClearIdx >= 0) break
                    }
                }
            }
        }

        return BluetoothAudioTargets(
            micCtor, micStreamStartIdx, micStreamRecReg, voiceUtilsHit?.first, voiceUtilsHit?.second,
            focusClass, focusReqMethod, focusReqTimeoutIdx, focusReqTimeoutReg, focusRelMethod, focusRelClearIdx, focusRelAmReg,
        )
    }

    fun resolvePerAppAutocorrectTargets(context: BytecodePatchContext): PerAppAutocorrectTargets? {
        val latinImeType = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
        val latinImeDef = dexIndex(context).byType[latinImeType] ?: return null

        var targetName: String? = null
        var targetParams: List<String>? = null
        latinImeDef.methods.firstOrNull { it.containsString("updateEnableInlineSuggestionsOnDecoderSideFlags") }?.let { builder ->
            var seenAnchor = false
            for (insn in builder.insns) {
                if (insn.stringRefOrNull == "updateEnableInlineSuggestionsOnDecoderSideFlags") {
                    seenAnchor = true
                    continue
                }
                if (!seenAnchor) continue
                val mRef = insn.methodRefIf(latinImeType, returnType = "Z") ?: continue
                val params = mRef.parameterTypes.map { it.toString() }
                if (params.size == 2 && params[0] == TYPE_EDITOR_INFO && params[1].startsWith("L")) {
                    targetName = mRef.name
                    targetParams = params
                    break
                }
            }
        }
        if (targetName == null || targetParams == null) {
            latinImeDef.methods
                .filter { m ->
                    val p = m.paramTypeList
                    !m.isStatic && m.returnType == "Z" && p.size == 2 && p[0] == TYPE_EDITOR_INFO && p[1].startsWith("L") &&
                        m.hasInstruction { it.methodRefIf(params = listOf("I", "Z"), returnType = "Z") != null }
                }
                .firstOrNull { cand ->
                    val candParams = cand.paramTypeList
                    latinImeDef.methods.any { caller ->
                        caller.matchesSig(params = listOf(TYPE_EDITOR_INFO), returnType = "Z") &&
                            caller.hasInstruction { it.methodRefIf(latinImeType, cand.name, candParams) != null }
                    }
                }?.let {
                    targetName = it.name
                    targetParams = it.paramTypeList
                }
        }

        val resolvedName = targetName ?: return null
        val resolvedParams = targetParams ?: return null
        val mutableClass = context.mutableClassDefBy(latinImeType)
        val mutableMethod = mutableClass.methods.firstOrNull {
            it.matchesSig(resolvedName, resolvedParams, "Z", static = false)
        } ?: return null
        return PerAppAutocorrectTargets(mutableClass, mutableMethod)
    }

    fun resolveOfflineVoiceTargets(context: BytecodePatchContext): OfflineVoiceTargets =
        resolveOfflineVoiceTargetsImpl(dexIndex(context), context::mutableClassDefBy)

    fun resolveOfflineVoiceTargets(
        forEachClass: ((ClassDef) -> Unit) -> Unit,
        mutableClassDefBy: (String) -> MutableClass,
    ): OfflineVoiceTargets = resolveOfflineVoiceTargetsImpl(buildDexScanIndex(forEachClass), mutableClassDefBy)

    private fun resolveOfflineVoiceTargetsImpl(
        dex: DexScanIndex,
        mutableClassDefBy: (String) -> MutableClass,
    ): OfflineVoiceTargets {

        // 1. VoiceSettingsFragment (aJ()V initializer) — never wraps aC/ac/f/aE.
        val voiceSettingsType = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;"
        val twoStatePrefType = "Landroidx/preference/TwoStatePreference;"
        val selectorPrefType = "Lcom/android/settingslib/widget/SelectorWithWidgetPreference;"
        val customSelectorType = "Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;"
        val viewOnClickListenerType = "Landroid/view/View\$OnClickListener;"
        val voiceSettingsDef = dex.byType[voiceSettingsType]
        val voiceSettingsMutable = if (voiceSettingsDef != null) mutableClassDefBy(voiceSettingsType) else null
        val voiceInitDef = voiceSettingsDef?.methods?.firstOrNull { m ->
            !m.isStatic && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.insns.any { insn ->
                    val f = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
                    f?.definingClass == selectorPrefType
                } &&
                m.insns.any { insn ->
                    insn.methodRefIf(selectorPrefType, returnType = "V") != null ||
                        insn.methodRefIf(customSelectorType, returnType = "V") != null
                }
        }
        val voiceInitMutable = voiceInitDef?.let { def ->
            voiceSettingsMutable?.methods?.firstOrNull { it.matchesSig(def.name, emptyList(), "V", static = false) }
        }

        var prefFragFindPreferenceMethod = "d"
        run {
            var cur: ClassDef? = voiceSettingsDef
            val seen = HashSet<String>()
            while (cur != null && seen.add(cur.type)) {
                val hit = cur.methods.firstOrNull { m ->
                    !m.isStatic && m.parameterTypes.size == 1 &&
                        m.parameterTypes[0].toString() == TYPE_CHAR_SEQUENCE &&
                        m.returnType == ANDROIDX_PREFERENCE_TYPE
                }
                if (hit != null) {
                    prefFragFindPreferenceMethod = hit.name
                    break
                }
                cur = cur.superclass?.let { dex.byType[it] }
            }
        }

        val voiceInitInsns = voiceInitDef?.insns.orEmpty()
        val prefSummaryOwnerTypes = setOf(
            ANDROIDX_PREFERENCE_TYPE,
            twoStatePrefType,
            selectorPrefType,
            customSelectorType,
        )
        val prefSetSummaryMethod = voiceInitInsns.firstNotNullOfOrNull { insn ->
            insn.methodRefOrNull?.takeIf { ref ->
                ref.definingClass in prefSummaryOwnerTypes &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == TYPE_CHAR_SEQUENCE
            }?.name
        } ?: "n"

        val prefSetEnabledMethod = dex.byType[customSelectorType]?.methods?.firstOrNull { m ->
            !m.isStatic && m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Z" && m.returnType == "V"
        }?.name ?: "L"

        val prefFragmentField = voiceInitInsns.firstNotNullOfOrNull { insn ->
            insn.fieldRefIf(Opcode.IPUT_OBJECT, ANDROIDX_PREFERENCE_TYPE, TYPE_STRING)?.name
        } ?: "t"

        val selectorListenerField = voiceInitInsns.firstNotNullOfOrNull { insn ->
            val f = insn.fieldRefIf(Opcode.IPUT_OBJECT, selectorPrefType) ?: return@firstNotNullOfOrNull null
            if (f.type == viewOnClickListenerType) return@firstNotNullOfOrNull null
            val ifaceClass = dex.byType[f.type] ?: return@firstNotNullOfOrNull null
            if (!AccessFlags.INTERFACE.isSet(ifaceClass.accessFlags)) return@firstNotNullOfOrNull null
            val singleMethod = ifaceClass.methods.singleOrNull() ?: return@firstNotNullOfOrNull null
            if (singleMethod.parameterTypes.isEmpty() && singleMethod.returnType == "V") f.name else null
        } ?: "c"

        val selectorExtraClickMethod = voiceInitInsns.firstNotNullOfOrNull { insn ->
            insn.methodRefOrNull?.takeIf { ref ->
                (ref.definingClass == selectorPrefType || ref.definingClass == customSelectorType) &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == viewOnClickListenerType
            }?.name
        } ?: "an"

        val twoStateSetCheckedMethod = voiceInitInsns.firstNotNullOfOrNull { insn ->
            insn.methodRefOrNull?.takeIf { ref ->
                (ref.definingClass == twoStatePrefType ||
                    ref.definingClass == selectorPrefType ||
                    ref.definingClass == customSelectorType) &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Z"
            }?.name
        } ?: "k"

        // 2. VoiceInputManagerWrapper (-10042 / -10043), NgaVoiceInputHandlerSwitcher,
        // VoiceImeExtension$4, and AgenticDictationExtension (-10217) event handlers.
        var eventType: String? = null
        var eventKeyDataField = "b"
        var keyDataCodeField = "c"
        var voiceEventOwnerDef: ClassDef? = null
        var voiceEventMethodDef: Method? = null
        var voiceEventBestScore = Int.MIN_VALUE

        fun resolveVoiceKeyDataArrayField(
            evClass: ClassDef,
            pType: String,
            insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
        ): com.android.tools.smali.dexlib2.iface.Field? {
            val accessedArrRefs = insns.mapNotNull { insn ->
                (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, pType)
                    ?.takeIf { it.type.startsWith("[L") }
            }
            if (accessedArrRefs.isEmpty()) return null
            val resolvedFields = accessedArrRefs.mapNotNull { ref ->
                evClass.instanceFields.firstOrNull { it.name == ref.name && it.type == ref.type }
            }
            if (resolvedFields.isEmpty()) return null
            return resolvedFields.firstOrNull { f ->
                f.type == "[Lcom/google/android/libraries/inputmethod/metadata/KeyData;"
            } ?: resolvedFields.firstOrNull { f ->
                val elemType = f.type.substring(1)
                insns.any { insn ->
                    (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET, elemType, "I") != null
                }
            } ?: resolvedFields.firstOrNull()
        }

        for (cls in dex.allClasses) {
            for (m in cls.methods) {
                if (m.isStatic || m.returnType != "Z" || m.parameterTypes.size != 1) continue
                val insns = m.insns
                val hasStart = insns.any { it.literalIntValue() == -10042 }
                val hasStop = insns.any { it.literalIntValue() == -10043 }
                if (hasStart && hasStop) {
                    val pType = m.parameterTypes[0].toString()
                    val evClass = dex.byType[pType] ?: continue
                    val arrField = resolveVoiceKeyDataArrayField(evClass, pType, insns) ?: continue
                    val elemType = arrField.type.substring(1)
                    val elemClass = dex.byType[elemType]
                    val insnCodeField = insns.firstNotNullOfOrNull { insn ->
                        (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET, elemType, "I")?.name
                    }
                    val resolvedCodeField = insnCodeField
                        ?: elemClass?.instanceFields?.firstOrNull { it.type == "I" }?.name
                    var score = 0
                    if (insnCodeField != null) score += 10
                    if (cls.containsClassString("VoiceInputHandler") || cls.containsClassString("VoiceInputManagerWrapper")) {
                        score += 50
                    }
                    if (arrField.type == "[Lcom/google/android/libraries/inputmethod/metadata/KeyData;") {
                        score += 20
                    }
                    if (voiceEventMethodDef == null || score > voiceEventBestScore) {
                        voiceEventBestScore = score
                        eventKeyDataField = arrField.name
                        if (resolvedCodeField != null) keyDataCodeField = resolvedCodeField
                        eventType = pType
                        voiceEventOwnerDef = cls
                        voiceEventMethodDef = m
                    }
                }
            }
        }
        val voiceInputEventMethod = if (voiceEventOwnerDef != null && voiceEventMethodDef != null && eventType != null) {
            mutableClassDefBy(voiceEventOwnerDef.type).methods.firstOrNull {
                it.matchesSig(voiceEventMethodDef.name, listOf(eventType), "Z", static = false)
            }
        } else null

        var agenticOwnerDef: ClassDef? = null
        var agenticMethodDef: Method? = null
        var ngaOwnerDef: ClassDef? = null
        var ngaMethodDef: Method? = null
        var voiceImeExtOwnerDef: ClassDef? = null
        var voiceImeExtMethodDef: Method? = null
        if (eventType != null) {
            val resolvedEv = eventType
            for (cls in dex.allClasses) {
                for (m in cls.methods) {
                    if (m.isStatic || m.returnType != "Z" ||
                        m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != resolvedEv
                    ) continue
                    val insns = m.insns
                    if (agenticMethodDef == null && insns.any { it.literalIntValue() == -10217 }) {
                        agenticOwnerDef = cls
                        agenticMethodDef = m
                    }
                    val hasStart = insns.any { it.literalIntValue() == -10042 }
                    if (hasStart) {
                        val isNga = cls.containsAnyClassString { it.contains("NgaVoiceInputHandlerSwitcher") } ||
                            m.hasInstruction { it.stringRefOrNull?.contains("NgaVoiceInputHandlerSwitcher") == true }
                        if (ngaMethodDef == null && isNga) {
                            ngaOwnerDef = cls
                            ngaMethodDef = m
                        }
                        if (voiceImeExtMethodDef == null && !isNga &&
                            (cls.containsAnyClassString { it.contains("VoiceImeExtension") } ||
                                m.hasInstruction { insn ->
                                    val s = insn.stringRefOrNull
                                    s != null && (s.contains("VoiceImeExtension") || s.contains("LAUNCH_VOICE_IME"))
                                })
                        ) {
                            voiceImeExtOwnerDef = cls
                            voiceImeExtMethodDef = m
                        }
                    }
                }
            }
        }
        fun toMutableEventMethod(owner: ClassDef?, def: Method?): MutableMethod? =
            if (owner != null && def != null && eventType != null) {
                mutableClassDefBy(owner.type).methods.firstOrNull {
                    it.matchesSig(def.name, listOf(eventType), "Z", static = false)
                }
            } else null

        val agenticEventMethod = toMutableEventMethod(agenticOwnerDef, agenticMethodDef)
        val ngaVoiceEventMethod = toMutableEventMethod(ngaOwnerDef, ngaMethodDef)
        val voiceImeExtensionEventMethod = toMutableEventMethod(voiceImeExtOwnerDef, voiceImeExtMethodDef)

        // 3. LatinIme voice result commit handler (Laaru; Lsgm; Ljava/lang/String;)V.
        val latinImeType = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
        val latinImeDef = dex.byType[latinImeType]
        var latinCommitMethodDef: Method? = null
        var resultListField = "b"
        var tokenTextField = "c"
        var tokenFinalField = "d"
        var tokenPartialField = "e"
        if (latinImeDef != null) {
            latinCommitMethodDef = latinImeDef.methods.firstOrNull { m ->
                !m.isStatic && m.returnType == "V" && m.parameterTypes.size == 3 &&
                    m.parameterTypes[2].toString() == TYPE_STRING &&
                    m.insns.any { it.methodRefIf("Ljava/lang/StringBuilder;", "toString", returnType = TYPE_STRING) != null } &&
                    dex.byType[m.parameterTypes[0].toString()]?.instanceFields?.any {
                        val fClass = dex.byType[it.type]
                        fClass != null && "Ljava/util/List;" in fClass.interfaces
                    } == true
            }
            if (latinCommitMethodDef != null) {
                val resClass = dex.byType[latinCommitMethodDef.parameterTypes[0].toString()]
                resClass?.instanceFields?.firstOrNull {
                    val fc = dex.byType[it.type]
                    fc != null && "Ljava/util/List;" in fc.interfaces
                }?.let { resultListField = it.name }

                val insns = latinCommitMethodDef.insns
                val strGet = insns.firstNotNullOfOrNull { insn ->
                    val tw = insn as? TwoRegisterInstruction ?: return@firstNotNullOfOrNull null
                    val f = (tw as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: return@firstNotNullOfOrNull null
                    if (tw.opcode == Opcode.IGET_OBJECT && f.type == TYPE_STRING) f else null
                }
                if (strGet != null) {
                    tokenTextField = strGet.name
                    val tokType = strGet.definingClass
                    val tokDef = dex.byType[tokType]

                    fun resolvePredicateTokenBoolField(range: IntRange): String? {
                        for (idx in range) {
                            val insn = insns.getOrNull(idx) ?: continue
                            if (insn.opcode != Opcode.NEW_INSTANCE) continue
                            val predType = insn.typeRefOrNull ?: continue
                            val predDef = dex.byType[predType] ?: continue
                            for (pm in predDef.methods) {
                                if (pm.isStatic || pm.returnType != "Z" || pm.parameterTypes.size != 1) continue
                                val hit = pm.insns.firstNotNullOfOrNull { pi ->
                                    (pi as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_BOOLEAN, tokType, "Z")?.name
                                }
                                if (hit != null) return hit
                            }
                        }
                        return null
                    }

                    val toStringIdx = insns.indexOfFirst {
                        it.methodRefIf("Ljava/lang/StringBuilder;", "toString", returnType = TYPE_STRING) != null
                    }
                    if (toStringIdx >= 0) {
                        resolvePredicateTokenBoolField(0 until toStringIdx)?.let { tokenPartialField = it }
                        resolvePredicateTokenBoolField((toStringIdx + 1)..insns.lastIndex)?.let { tokenFinalField = it }
                    }
                    if (tokenFinalField == "d") {
                        tokDef?.instanceFields?.firstOrNull { it.type == "Z" && it.name == "d" }
                            ?.let { tokenFinalField = it.name }
                    }
                    if (tokenPartialField == "e") {
                        tokDef?.instanceFields?.firstOrNull { it.type == "Z" && it.name == "e" }
                            ?.let { tokenPartialField = it.name }
                    }
                }
            }
        }
        val latinMutableClass = if (latinCommitMethodDef != null) mutableClassDefBy(latinImeType) else null
        val latinVoiceCommitMethod = latinCommitMethodDef?.let { def ->
            latinMutableClass?.methods?.firstOrNull {
                it.matchesSig(def.name, def.parameterTypes.map { p -> p.toString() }, "V", static = false)
            }
        }

        // 4. VoiceIconAccessPointProviderModule (Lfhc;) & AccessPointDef / Builder icon rewrite bindings.
        val voiceIconLogTag = "com/google/android/apps/inputmethod/latin/voiceicon/VoiceIconAccessPointProviderModule"
        val voiceIconModuleDef = dex.allClasses.firstOrNull { cls ->
            cls.containsClassString(voiceIconLogTag) &&
                cls.methods.any { !it.isStatic && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "I" && it.returnType == "V" }
        }
        val updateCandidates = voiceIconModuleDef?.methods?.filter {
            !it.isStatic && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "I" && it.returnType == "V"
        }.orEmpty()
        val voiceIconUpdateDef = updateCandidates.singleOrNull()
            ?: updateCandidates.firstOrNull { m ->
                m.hasInstruction { insn ->
                    insn.isInvokeStatic() && insn.methodRefOrNull?.let { ref ->
                        ref.returnType == "V" && ref.parameterTypes.size == 3 &&
                            ref.parameterTypes[0].toString().startsWith("L") &&
                            ref.parameterTypes[1].toString() == "Z" &&
                            ref.parameterTypes[2].toString() == "[I"
                    } == true
                }
            }
        val voiceIconMutable = voiceIconModuleDef?.let { mutableClassDefBy(it.type) }
        val voiceIconUpdateMethod = voiceIconUpdateDef?.let { def ->
            voiceIconMutable?.methods?.firstOrNull { it.matchesSig(def.name, listOf("I"), "V", static = false) }
        }
        val updateInsns = voiceIconUpdateMethod?.insns.orEmpty()
        val addApCallIdx = updateInsns.indexOfFirst { insn ->
            insn.isInvokeStatic() && insn.methodRefOrNull?.let { ref ->
                ref.returnType == "V" && ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0].toString().startsWith("L") &&
                    ref.parameterTypes[1].toString() == "Z" &&
                    ref.parameterTypes[2].toString() == "[I" &&
                    dex.byType[ref.definingClass]?.let { owner ->
                        owner.containsClassString("AddAccessPointNotification.notifyInternal->NotificationCenter.notify") ||
                            owner.methods.any { it.containsString("AddAccessPointNotification") }
                    } != false
            } == true
        }.takeIf { it >= 0 } ?: updateInsns.indexOfFirst { insn ->
            insn.isInvokeStatic() && insn.methodRefOrNull?.let { ref ->
                ref.returnType == "V" && ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0].toString().startsWith("L") &&
                    ref.parameterTypes[1].toString() == "Z" &&
                    ref.parameterTypes[2].toString() == "[I"
            } == true
        }
        var voiceIconUpdateIfEqzIndex = -1
        var voiceIconUpdateDefReg = -1
        var voiceIconDescriptorType = "Lmtr;"
        if (addApCallIdx >= 0) {
            val addApInsn = updateInsns[addApCallIdx]
            val arg0Reg = addApInsn.invokeArgRegister(0)
            val descType = addApInsn.methodRefOrNull?.parameterTypes?.getOrNull(0)?.toString()
            if (arg0Reg != null && descType != null) {
                val eqzIdx = (addApCallIdx - 1 downTo 0).firstOrNull { idx ->
                    updateInsns[idx].opcode == Opcode.IF_EQZ &&
                        (updateInsns[idx] as? OneRegisterInstruction)?.registerA == arg0Reg
                }
                if (eqzIdx != null) {
                    voiceIconUpdateIfEqzIndex = eqzIdx
                    voiceIconUpdateDefReg = arg0Reg
                    voiceIconDescriptorType = descType
                }
            }
        }
        val voiceIconRefreshMethodName = if (voiceIconModuleDef != null && voiceIconUpdateDef != null) {
            voiceIconModuleDef.methods.firstOrNull { m ->
                !m.isStatic && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                    m.hasInstruction {
                        it.methodRefIf(voiceIconModuleDef.type, voiceIconUpdateDef.name, listOf("I"), "V") != null
                    }
            }?.name ?: "a"
        } else {
            "a"
        }
        val voiceIconContextFieldName = voiceIconModuleDef?.instanceFields
            ?.singleOrNull { it.type == TYPE_CONTEXT }?.name ?: "b"
        val voiceIconStateFieldName = voiceIconModuleDef?.instanceFields
            ?.singleOrNull { it.type == "I" }?.name ?: "d"

        val buildCallRef = updateInsns.firstNotNullOfOrNull { insn ->
            if (!insn.isInvokeVirtual()) return@firstNotNullOfOrNull null
            insn.methodRefIf(params = emptyList(), returnType = voiceIconDescriptorType)
        }
        val descriptorDef = dex.byType[voiceIconDescriptorType]
        val apBuilderType = buildCallRef?.definingClass ?: descriptorDef?.methods?.firstNotNullOfOrNull { m ->
            if (!m.isStatic && m.parameterTypes.isEmpty() && m.returnType.startsWith("L")) {
                val candidateBuilder = dex.byType[m.returnType]
                if (candidateBuilder?.methods?.any { bm ->
                        !bm.isStatic && bm.parameterTypes.isEmpty() && bm.returnType == voiceIconDescriptorType
                    } == true
                ) {
                    m.returnType
                } else {
                    null
                }
            } else {
                null
            }
        } ?: "Lmtm;"
        val apBuilderDef = dex.byType[apBuilderType]
        val apBuilderBuildMethod = buildCallRef?.name
            ?: apBuilderDef?.methods?.firstOrNull {
                !it.isStatic && it.parameterTypes.isEmpty() && it.returnType == voiceIconDescriptorType
            }?.name ?: "a"
        val apToBuilderMethodName = descriptorDef?.methods?.singleOrNull {
            !it.isStatic && it.parameterTypes.isEmpty() && it.returnType == apBuilderType
        }?.name ?: "d"

        fun findBuilderIntMethodForConst(targetConst: Int?, maskPrefix: Int? = null): String? {
            for (i in updateInsns.indices) {
                val lit = updateInsns[i].literalIntValue() ?: continue
                val matches = if (targetConst != null) {
                    lit == targetConst
                } else if (maskPrefix != null) {
                    (lit and -0x10000) == maskPrefix
                } else {
                    false
                }
                if (!matches) continue
                val constReg = (updateInsns[i] as? OneRegisterInstruction)?.registerA ?: continue
                for (j in (i + 1)..minOf(updateInsns.lastIndex, i + 6)) {
                    val insn = updateInsns[j]
                    if (insn.isInvokeVirtual()) {
                        val ref = insn.methodRefIf(owner = apBuilderType, params = listOf("I"), returnType = "V")
                        if (ref != null && insn.invokeArgRegister(1) == constReg) {
                            return ref.name
                        }
                    }
                    if (insn.writesRegister(constReg)) break
                }
            }
            return null
        }

        val apBuilderIconResMethodName = findBuilderIntMethodForConst(targetConst = 0x7f0805ec)
            ?: findBuilderIntMethodForConst(targetConst = null, maskPrefix = 0x7f080000)
            ?: apBuilderDef?.methods?.firstOrNull { m ->
                !m.isStatic && m.returnType == "V" && m.paramTypeList == listOf("I") &&
                    m.hasInstruction { insn -> insn.opcode == Opcode.OR_INT_LIT8 && insn.literalIntValue() == 0x1 }
            }?.name ?: "i"

        var resolvedPressKeyMethod: String? = null
        for (i in updateInsns.indices) {
            if (updateInsns[i].literalIntValue() != -10042) continue
            val keyReg = (updateInsns[i] as? OneRegisterInstruction)?.registerA ?: continue
            for (j in (i + 1)..minOf(updateInsns.lastIndex, i + 6)) {
                val insn = updateInsns[j]
                if (insn.isInvokeVirtual()) {
                    val ref = insn.methodRefIf(owner = apBuilderType, params = listOf("I", TYPE_OBJECT), returnType = "V")
                    if (ref != null && insn.invokeArgRegister(1) == keyReg) {
                        resolvedPressKeyMethod = ref.name
                        break
                    }
                }
                if (insn.writesRegister(keyReg)) break
            }
            if (resolvedPressKeyMethod != null) break
        }
        val apBuilderPressKeyMethodName = resolvedPressKeyMethod
            ?: apBuilderDef?.methods?.singleOrNull {
                !it.isStatic && it.returnType == "V" && it.paramTypeList == listOf("I", TYPE_OBJECT)
            }?.name ?: "p"

        val apDescriptorClass = if (voiceIconDescriptorType.startsWith("L") && voiceIconDescriptorType.endsWith(";")) {
            descriptorToJavaName(voiceIconDescriptorType)
        } else {
            "mtr"
        }
        val apBuilderClass = if (apBuilderType.startsWith("L") && apBuilderType.endsWith(";")) {
            descriptorToJavaName(apBuilderType)
        } else {
            "mtm"
        }

        var apBuilderActionsField = "a"
        var apActionEnumClass = "qae"
        val addActionMethod = apBuilderDef?.methods?.firstOrNull { m ->
            !m.isStatic && m.returnType == "V" && m.paramTypeList.size == 1 &&
                m.paramTypeList[0].startsWith("L") &&
                m.insns.any { insn ->
                    (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, apBuilderType) != null
                } &&
                m.insns.any { insn ->
                    val actionParam = m.paramTypeList[0]
                    val fRef = (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, actionParam)
                    fRef != null && dex.byType[fRef.type]?.superclass == TYPE_ENUM
                }
        }
        if (addActionMethod != null) {
            val actionParam = addActionMethod.paramTypeList[0]
            addActionMethod.insns.firstNotNullOfOrNull { insn ->
                (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, apBuilderType)?.name
            }?.let { apBuilderActionsField = it }
            addActionMethod.insns.firstNotNullOfOrNull { insn ->
                val fRef = (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, actionParam)
                if (fRef != null && dex.byType[fRef.type]?.superclass == TYPE_ENUM) fRef.type else null
            }?.let { apActionEnumClass = descriptorToJavaName(it) }
        }

        return OfflineVoiceTargets(
            voiceSettingsInitMethod = voiceInitMutable,
            voiceInputEventMethod = voiceInputEventMethod,
            agenticEventMethod = agenticEventMethod,
            latinImeClass = latinMutableClass,
            latinVoiceCommitMethod = latinVoiceCommitMethod,
            resultListField = resultListField,
            tokenTextField = tokenTextField,
            tokenPartialField = tokenPartialField,
            eventKeyDataField = eventKeyDataField,
            keyDataCodeField = keyDataCodeField,
            prefFragFindPreferenceMethod = prefFragFindPreferenceMethod,
            prefSetSummaryMethod = prefSetSummaryMethod,
            prefSetEnabledMethod = prefSetEnabledMethod,
            prefFragmentField = prefFragmentField,
            selectorListenerField = selectorListenerField,
            selectorExtraClickMethod = selectorExtraClickMethod,
            twoStateSetCheckedMethod = twoStateSetCheckedMethod,
            voiceIconUpdateMethod = voiceIconUpdateMethod,
            voiceIconUpdateIfEqzIndex = voiceIconUpdateIfEqzIndex,
            voiceIconUpdateDefReg = voiceIconUpdateDefReg,
            voiceIconDescriptorType = voiceIconDescriptorType,
            voiceIconRefreshMethodName = voiceIconRefreshMethodName,
            voiceIconContextFieldName = voiceIconContextFieldName,
            voiceIconStateFieldName = voiceIconStateFieldName,
            apToBuilderMethodName = apToBuilderMethodName,
            apBuilderIconResMethodName = apBuilderIconResMethodName,
            apBuilderPressKeyMethodName = apBuilderPressKeyMethodName,
            apDescriptorClass = apDescriptorClass,
            apBuilderClass = apBuilderClass,
            apBuilderBuildMethod = apBuilderBuildMethod,
            ngaVoiceEventMethod = ngaVoiceEventMethod,
            voiceImeExtensionEventMethod = voiceImeExtensionEventMethod,
            tokenFinalField = tokenFinalField,
            apBuilderActionsField = apBuilderActionsField,
            apActionEnumClass = apActionEnumClass,
        )
    }
}
