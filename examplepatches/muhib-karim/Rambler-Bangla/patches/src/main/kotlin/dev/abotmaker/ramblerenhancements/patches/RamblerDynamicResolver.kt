package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import java.util.WeakHashMap

internal data class FlagTargets(val flagClass: MutableClass, val flagNameField: String, val recomputeMethod: MutableMethod, val notifyMethod: String, val resolvedValueRegister: Int, val insertIndex: Int) {}
internal data class HiddenFlagOverrideTargets(val factoryClass: String, val priorityClass: String, val writerFactoryMethod: String, val setBoolMethod: String) {}
internal data class AgenticExtensionTargets(val extensionClass: MutableClass, val contextConstructor: MutableMethod, val contextParamIndex: Int) {}
internal data class AppendSpacingTargets(
    val extensionClass: MutableClass, val targetMethod: MutableMethod, val callIndex: Int, val pcnRegister: Int, val textRegister: Int, val pcnType: String,
    val commitMethodName: String, val surroundingMethodName: String, val pdxType: String, val beforeCursorMethodName: String, val afterCursorMethodName: String,
) {}
internal data class WaveformTargets(
    val shaderType: String, val drawableClass: MutableClass, val drawMethod: MutableMethod, val attachMethod: MutableMethod, val speechLevelMethod: MutableMethod,
    val drawableShaderField: String, val drawableCornerRadiusField: String, val shaderProcessingField: String, val shaderCollapsingField: String, val shaderExitFadeField: String,
    val shaderGlobalAlphaField: String, val legacyControllerType: String, val legacyViewField: String, val legacyStartMethod: MutableMethod, val legacyLevelMethod: MutableMethod,
    val legacyProcessingMethod: MutableMethod, val legacyDoneMethod: MutableMethod, val legacyCloseMethod: MutableMethod,
    val standardVoiceStartMethod: MutableMethod? = null, val standardVoiceLevelMethod: MutableMethod? = null,
    val standardVoiceStopMethod: MutableMethod? = null, val standardVoiceDestroyMethod: MutableMethod? = null,
) {}
internal data class MuseStatsTargets(
    val moduleLoadMethod: String, val ufcInterfaceClass: String, val ufcFeatureEnumClass: String, val ufcEnumFromIdMethod: String, val ufcReadMethod: String,
    val ufcUpdateMethod: String, val functionInterfaceClass: String, val museStatsClass: String, val museStatsDefaultField: String, val museStatsWordsField: String,
    val museStatsExtraDeleteFields: String = "", val museWordClass: String, val museWordDefaultField: String, val museWordTextField: String,
    val protoBaseClass: String, val protoBuilderClass: String, val protoListClass: String, val protoParseMethod: String, val protoToBuilderMethod: String,
    val protoMutableCopyMethod: String, val builderCopyOnWriteMethod: String, val builderBuildMethod: String, val builderInstanceField: String, val listIsModifiableMethod: String,
) {}
internal data class PrefsTargets(val prefsClass: String, val getInstanceMethod: String, val readStringMethod: String, val writeStringMethod: String) {}
internal data class PreferenceLaunchTargets(val preferenceClass: MutableClass, val performClickMethod: MutableMethod, val contextField: String, val intentField: String) {}
internal data class SessionBundleTargets(val bundleMethod: MutableMethod, val contextField: String, val editorInfoField: String, val returnIndicesAndRegisters: List<Pair<Int, Int>>) {}
internal data class ActivateHookTargets(val activateMethod: MutableMethod, val contextField: String) {}
internal data class CommitPipelineTargets(val targetMethod: MutableMethod, val insertIndex: Int, val pcnRegister: Int, val textRegister: Int, val pcnGetEditorInfoMethod: String, val pcnPerformActionMethod: String) {}
internal data class VoiceLifecycleTargets(
    val onVoiceStartMethod: MutableMethod, val onListeningStopMethod: MutableMethod, val onVoiceStopMethod: MutableMethod? = null, val onVoiceStopActiveStringIndex: Int? = null,
    val onVoiceStopAutoRetryStringIndex: Int? = null, val onVoiceErrorMethod: MutableMethod? = null, val onVoiceErrorInactiveStringIndex: Int? = null,
    val onVoiceErrorPendingRetryStringIndex: Int? = null, val abortVoiceSessionMethod: MutableMethod? = null, val abortVoiceSessionActiveStringIndex: Int? = null, val voiceSoundManagerPlayMethod: MutableMethod? = null,
) {}
internal data class AccessPointTargets(
    val orderFactoryMethod: MutableMethod, val controllerOwnerClass: MutableClass, val controllerConstructor: MutableMethod, val immutableSetType: String, val controllerClass: String,
    val controllerOrderHelperField: String, val controllerRegisterMethod: String, val orderHelperClass: String, val orderHelperCatalogField: String, val immutableSetClass: String,
    val immutableSetCopyMethod: String, val descriptorClass: String, val descriptorBuilderFactoryMethod: String, val builderBaseClass: String, val builderConcreteClass: String,
    val builderTokenMethod: String, val builderRunnableMethod: String, val builderBuildMethod: String, val builderIconField: String, val builderLabelField: String,
) {}
internal data class SpacebarTriggerTargets(
    val langPickerClass: MutableClass, val consumeEventMethod: MutableMethod, val initialStateMethod: MutableMethod, val softKeyboardViewClass: MutableClass?,
    val softKeyboardDispatchTouchMethod: MutableMethod?, val eventGetKeyDataMethod: String, val eventActionField: String, val keyDataCodeField: String, val keyDataDataField: String,
    val extGetContextMethod: String, val agenticIsActiveMethod: String, val agenticTriggerMethod: String, val agenticClassName: String, val agenticUiManagerField: String, val uiManagerGetStateMethod: String,
) {}
internal data class VoiceOrbTargets(
    val computeInsetsMethod: MutableMethod, val configurationChangedMethod: MutableMethod?, val accessPointsPanelMeasureMethod: MutableMethod?,
    val imeManagerClass: String, val imeManagerGetInstance: String, val imeManagerGetCurrent: String, val imeManagerSwitch: String, val enabledEntriesClass: String,
    val enabledEntriesMethod: String, val switchSourceClass: String, val switchSourceField: String, val nativeToolbarClass: String, val nativeToolbarOpen: String,
    val nativeToolbarClose: String, val ramblerUiModeSelectMethod: MutableMethod? = null, val ramblerUiVkAreaEnumType: String? = null, val ramblerUiVkAreaEnumField: String? = null,
) {}
internal data class NativeVoiceToolbarRamblerFixTargets(
    val listenerMethod: MutableMethod, val insertIndex: Int, val skipTargetIndex: Int, val currentModeRegister: Int, val startedRegister: Int,
    val facilitatorRegister: Int, val voiceEnumRegister: Int, val modeEnumType: String, val ramblerEnumField: String, val facilitatorType: String, val facilitatorModeField: String,
) {}
internal data class VoiceToolbarParityTargets(
    val launchVoiceMethod: MutableMethod, val launchConstIndex: Int, val launchKeyCodeRegister: Int, val launchEventMoveResultIndex: Int, val launchEventRegister: Int,
    val ramblerSelectorClass: String, val ramblerSelectorMethod: String, val eventSourceField: String, val accessPointSourceClass: String, val accessPointSourceField: String,
    val widgetRamblerIdleMethod: MutableMethod?, val widgetBaseControllerType: String?, val widgetBaseStateField: String?, val widgetBaseStateType: String?,
    val modeNotificationClass: String, val modeNotificationGetMethod: String, val modeNotificationListField: String, val modeNotificationIsRamblerMethod: String,
    val modeNotificationEndRamblerMethod: String, val modeNotificationOpenVoiceMethod: String, val modeEnumClass: String, val modeEnumVoiceField: String,
) {}
internal data class UndoExtensionTargets(
    val undoExtensionClass: MutableClass, val undoExtensionCtor: MutableMethod, val undoExtensionClassName: String, val undoStackFieldName: String, val undoSuspendedFieldName: String,
    val undoStepMethodName: String, val undoStackGetRangeMethodName: String, val undoRangeOlderFieldName: String, val undoRangeNewerFieldName: String,
    val undoRangeCurrentIdFieldName: String, val softKeyboardViewClass: MutableClass,
) {}
internal data class BluetoothAudioTargets(
    val micStreamCtor: MutableMethod?, val micStreamStartRecordingIndex: Int, val micStreamAudioRecordRegister: Int, val voiceInputUtilsClass: MutableClass?,
    val isBluetoothMicEnabledMethod: MutableMethod?, val audioFocusHandlerClass: MutableClass?, val requestFocusMethod: MutableMethod?, val requestFocusTimeoutConstIndex: Int,
    val requestFocusTimeoutRegister: Int, val releaseFocusMethod: MutableMethod?, val releaseFocusClearCallIndex: Int, val releaseFocusAudioManagerRegister: Int,
) {
    fun hasAnyHook(): Boolean = micStreamCtor != null || isBluetoothMicEnabledMethod != null || requestFocusMethod != null || releaseFocusMethod != null
}
internal data class PerAppAutocorrectTargets(val latinImeClass: MutableClass, val shouldAutoCorrectMethod: MutableMethod) {}
internal data class PressEffectTargets(val playerClass: MutableClass, val playSoundMethod: MutableMethod, val basicTapMethod: MutableMethod) {}
internal data class OfflineVoiceTargets(
    val voiceSettingsInitMethod: MutableMethod?, val voiceInputEventMethod: MutableMethod?, val agenticEventMethod: MutableMethod?, val latinImeClass: MutableClass?,
    val latinVoiceCommitMethod: MutableMethod?, val resultListField: String, val tokenTextField: String, val tokenPartialField: String, val eventKeyDataField: String,
    val keyDataCodeField: String, val prefFragFindPreferenceMethod: String = "d", val prefSetSummaryMethod: String = "n", val prefSetEnabledMethod: String = "L",
    val prefFragmentField: String = "t", val selectorListenerField: String = "c", val selectorExtraClickMethod: String = "an", val twoStateSetCheckedMethod: String = "k",
    val voiceIconUpdateMethod: MutableMethod? = null, val voiceIconUpdateIfEqzIndex: Int = -1, val voiceIconUpdateDefReg: Int = -1, val voiceIconDescriptorType: String = "Lmtr;",
    val voiceIconRefreshMethodName: String = "a", val voiceIconContextFieldName: String = "b", val voiceIconStateFieldName: String = "d", val apToBuilderMethodName: String = "d",
    val apBuilderIconResMethodName: String = "i", val apBuilderPressKeyMethodName: String = "p", val apDescriptorClass: String = "mtr", val apBuilderClass: String = "mtm",
    val apBuilderBuildMethod: String = "a", val ngaVoiceEventMethod: MutableMethod? = null, val voiceImeExtensionEventMethod: MutableMethod? = null, val tokenFinalField: String = "d",
    val apBuilderActionsField: String = "a", val apActionEnumClass: String = "qae",
    val voiceImeUtilsGetSessionParamsMethod: MutableMethod? = null,
    val voiceInputManagerStopEventMethod: MutableMethod? = null,
    val sessionParamsPrimaryLangField: String = "b",
    val sessionParamsSecondaryLangsField: String = "c",
    val sessionParamsJetsonField: String = "n",
    val sessionParamsBuilderClass: String = "ktg",
    val sessionParamsBuilderPrimaryField: String = "a",
    val sessionParamsBuilderSecondaryField: String = "b",
    val sessionParamsBuilderBuildMethod: String = "a",
    val languageTagClass: String = "sfc",
    val languageTagFactoryMethod: String = "f",
) {}

internal object RamblerDynamicResolver {
    private const val ANDROIDX_PREFERENCE_TYPE = "Landroidx/preference/Preference;"
    private const val RUNTIME_SHADER_TYPE = "Landroid/graphics/RuntimeShader;"
    private const val DRAWABLE_TYPE = "Landroid/graphics/drawable/Drawable;"
    private const val MODULE_MANAGER_TYPE = "Lcom/google/android/libraries/inputmethod/module/ModuleManager;"
    private const val USER_FEATURE_CACHE_TYPE = "Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;"
    private const val VOICE_CORRECTION_LIST_FRAGMENT_TYPE = "Lcom/google/android/apps/inputmethod/libs/agenticdictation/settings/VoiceCorrectionListFragment;"
    private const val ACCESS_POINTS_PANEL_TYPE = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;"
    private const val INPUT_METHOD_SERVICE_TYPE = "Landroid/inputmethodservice/InputMethodService;"
    private const val INPUT_METHOD_SERVICE_INSETS_TYPE = "Landroid/inputmethodservice/InputMethodService\$Insets;"
    private const val CONFIGURATION_TYPE = "Landroid/content/res/Configuration;"
    private const val AUDIO_MANAGER_TYPE = "Landroid/media/AudioManager;"
    private const val LATIN_IME_TYPE = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
    private const val AGENTIC_EXTENSION_LOG_TAG = "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension"
    private const val ABSTRACT_UI_CONTROLLER_LOG_TAG = "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/AbstractRamblerUiController"
    private const val UNIVERSAL_DICTATION_UI_MANAGER_LOG_TAG = "com/google/android/apps/inputmethod/libs/universaldictation/ui/UniversalDictationUiManager"
    private const val DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG = "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager"
    private const val FLAG_FACTORY_LOG_TAG = "com/google/android/libraries/inputmethod/flag/FlagFactory"
    private const val ACCESSORY_TAG = "AccessoryInputModeNotification"
    private const val ACCESSORY_START_MODE_LOG = "AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify"
    private const val ACCESSORY_END_MODE_LOG = "AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify"
    private const val FLOAT_BITS_0_25 = 0x3e800000
    private const val FLOAT_BITS_0_75 = 0x3f400000
    private const val FLOAT_BITS_1_3 = 0x3fa66666

    private data class RamblerUiModeSelectMatch(val ownerType: String, val method: Method, val vkAreaEnumType: String, val vkAreaEnumField: String)
    private data class AccessoryModeCore(val startModeMethod: Method, val modeEnumType: String, val voiceEnumField: String, val ramblerEnumField: String)

    /** Single-pass inverted index built once per [BytecodePatchContext] for O(1) class, member, string, literal, caller, and annotation lookups. */
    internal class DexScanIndex(
        val allClasses: List<ClassDef>, val byType: Map<String, ClassDef>, private val bySuperclass: Map<String, Any>,
        private val byInterface: Map<String, Any>, private val byFieldType: Map<String, Any>, private val byMethodName: Map<String, Any>,
        private val byMethodParamType: Map<String, Any>, private val byString: Map<String, Any>, private val byIntLiteral: Map<Int, Any>,
        private val byCalledOwner: Map<String, Any>, private val byAnnotationType: Map<String, Any>, val longStrings15kTo22k: List<String>,
    ) {
        @Suppress("UNCHECKED_CAST")
        private fun <K> bucket(map: Map<K, Any>, key: K): List<ClassDef> = when (val v = map[key]) { null -> emptyList(); is ClassDef -> listOf(v); else -> v as List<ClassDef> }
        private fun <K> bucketSize(map: Map<K, Any>, key: K): Int = when (val v = map[key]) { null -> 0; is ClassDef -> 1; else -> (v as List<*>).size }
        fun classesBySuperclass(type: String): List<ClassDef> = bucket(bySuperclass, type)
        fun classesByInterface(type: String): List<ClassDef> = bucket(byInterface, type)
        fun classesByFieldType(type: String): List<ClassDef> = bucket(byFieldType, type)
        fun classesByMethodName(name: String): List<ClassDef> = if (name.length >= 4 && name[0] != '<') bucket(byMethodName, name) else allClasses.filter { c -> c.methods.any { it.name == name } }
        fun classesByParamType(type: String): List<ClassDef> = bucket(byMethodParamType, type)
        fun classesWithString(s: String): List<ClassDef> = if (s.length in 2..4096) bucket(byString, s) else allClasses.filter { it.containsClassString(s) }
        fun classesWithInt(v: Int): List<ClassDef> = if (v < -16 || v > 255) bucket(byIntLiteral, v) else allClasses.filter { c -> c.methods.any { m -> m.hasInstruction { it.literalIntValue() == v } } }
        fun classesCallingOwner(owner: String): List<ClassDef> = bucket(byCalledOwner, owner)
        fun classesWithAnnotation(annType: String): List<ClassDef> = bucket(byAnnotationType, annType)
        fun classWithDumpableTag(tag: String): ClassDef? = classesWithString(tag).firstOrNull { it.hasDumpableTag(tag) }
        fun enumField(enumType: String, name: String): String? = byType[enumType]?.let { findEnumFieldByName(it, name) }
        fun classesWithAllStrings(vararg needles: String): List<ClassDef> {
            if (needles.size <= 1) return if (needles.isEmpty()) allClasses else classesWithString(needles[0])
            var bestIdx = 0; var bestSize = Int.MAX_VALUE
            for (i in needles.indices) { val sz = if (needles[i].length in 2..4096) bucketSize(byString, needles[i]) else Int.MAX_VALUE; if (sz == 0) return emptyList(); if (sz < bestSize) { bestSize = sz; bestIdx = i } }
            val remaining = Array(needles.size - 1) { i -> needles[if (i < bestIdx) i else i + 1] }
            return classesWithString(needles[bestIdx]).filter { it.containsAllClassStrings(*remaining) }
        }
        fun classesWithAnyString(vararg needles: String): List<ClassDef> {
            val nonEmpty = needles.mapNotNull { n -> classesWithString(n).takeIf { it.isNotEmpty() } }
            return if (nonEmpty.size <= 1) nonEmpty.firstOrNull().orEmpty() else LinkedHashSet<ClassDef>().apply { nonEmpty.forEach(::addAll) }.toList()
        }
    }

    private val dexIndexCache = WeakHashMap<BytecodePatchContext, DexScanIndex>()

    @Suppress("UNCHECKED_CAST")
    private fun <K> addToBucket(map: HashMap<K, Any>, key: K, cls: ClassDef) {
        when (val existing = map[key]) {
            null -> map[key] = cls
            is ClassDef -> if (existing !== cls) map[key] = ArrayList<ClassDef>(2).apply { add(existing); add(cls) }
            else -> (existing as ArrayList<ClassDef>).let { if (it[it.size - 1] !== cls) it.add(cls) }
        }
    }

    private fun buildDexScanIndex(forEachClass: ((ClassDef) -> Unit) -> Unit): DexScanIndex {
        val allClasses = ArrayList<ClassDef>(16_384); val byType = HashMap<String, ClassDef>(16_384); val bySuper = HashMap<String, Any>(2_048)
        val byIface = HashMap<String, Any>(2_048); val byField = HashMap<String, Any>(4_096); val byMethod = HashMap<String, Any>(4_096)
        val byParam = HashMap<String, Any>(4_096); val byStr = HashMap<String, Any>(32_768); val byInt = HashMap<Int, Any>(16_384)
        val byCaller = HashMap<String, Any>(8_192); val byAnn = HashMap<String, Any>(512); val longStrings = ArrayList<String>(4)
        fun indexAnns(anns: Set<Annotation>, cls: ClassDef) { for (a in anns) if (!a.type.startsWith("Ldalvik/annotation/")) addToBucket(byAnn, a.type, cls) }
        fun indexStr(s: String, cls: ClassDef) { if (s.length in 15_000..22_000) longStrings.add(s); if (s.length in 2..4096) addToBucket(byStr, s, cls) }
        fun String.isIndexType() = startsWith("L") && this != TYPE_OBJECT && this != TYPE_STRING

        forEachClass { cls ->
            allClasses.add(cls); byType[cls.type] = cls; cls.superclass?.let { addToBucket(bySuper, it, cls) }
            cls.interfaces.forEach { addToBucket(byIface, it, cls) }; indexAnns(cls.annotations, cls)
            for (f in cls.instanceFields) { if (f.type.isIndexType()) addToBucket(byField, f.type, cls); indexAnns(f.annotations, cls) }
            for (f in cls.staticFields) { (f.initialValue as? StringEncodedValue)?.value?.let { indexStr(it, cls) }; indexAnns(f.annotations, cls) }
            for (m in cls.methods) {
                if (m.name.length >= 4 && m.name[0] != '<') addToBucket(byMethod, m.name, cls)
                m.parameterTypes.forEach { p -> p.toString().takeIf(String::isIndexType)?.let { addToBucket(byParam, it, cls) } }; indexAnns(m.annotations, cls)
                for (insn in m.implementation?.instructions ?: continue) {
                    if (insn is ReferenceInstruction) when (val ref = insn.reference) {
                        is StringReference -> indexStr(ref.string, cls)
                        is MethodReference -> if (ref.definingClass.startsWith("L") && !ref.definingClass.startsWith("Ljava/lang/")) addToBucket(byCaller, ref.definingClass, cls)
                    } else if (insn is NarrowLiteralInstruction) insn.narrowLiteral.takeIf { it < -16 || it > 255 }?.let { addToBucket(byInt, it, cls) }
                }
            }
        }
        return DexScanIndex(allClasses, byType, bySuper, byIface, byField, byMethod, byParam, byStr, byInt, byCaller, byAnn, longStrings)
    }

    internal fun dexIndex(context: BytecodePatchContext): DexScanIndex = synchronized(dexIndexCache) { dexIndexCache.getOrPut(context) { buildDexScanIndex { context.classDefForEach(it) } } }
    private fun ClassDef.containsClassString(needle: String): Boolean = methods.any { it.containsString(needle) }
    private fun ClassDef.containsAnyClassString(pred: (String) -> Boolean): Boolean = methods.any { m -> m.hasInstruction { it.stringRefOrNull?.let(pred) == true } }
    private fun ClassDef.containsAllClassStrings(vararg needles: String): Boolean {
        if (needles.size <= 1) return needles.isEmpty() || containsClassString(needles[0])
        check(needles.size <= 31); var mask = 0; val fullMask = (1 shl needles.size) - 1
        for (m in methods) for (insn in m.implementation?.instructions ?: continue) {
            val s = insn.stringRefOrNull ?: continue
            for (i in needles.indices) if ((mask and (1 shl i)) == 0 && s == needles[i]) { mask = mask or (1 shl i); if (mask == fullMask) return true }
        }
        return false
    }
    private inline fun List<ClassDef>.collectMethodPairs(pred: (Method) -> Boolean): List<Pair<ClassDef, Method>> = flatMap { c -> c.methods.filter(pred).map { c to it } }
    private fun findInstanceFieldName(insns: List<Instruction>, owner: ClassDef, fieldType: String, reversed: Boolean = false, verb: String = "resolve", label: String): String =
        insns.findFieldReadName(owner.type, fieldType, reversed = reversed) ?: owner.instanceFields.firstOrNull { it.type == fieldType }?.name ?: failPatch("Could not $verb $label field on ${owner.type}")
    private fun Instruction.comparesRegs(a: Int, b: Int) = this is TwoRegisterInstruction && ((registerA == a && registerB == b) || (registerA == b && registerB == a))

    private inline fun findEnumFieldInClinit(
        enumDef: ClassDef, fastFieldName: String?, lookahead: Int, requireRegMatch: Boolean, matchCtor: (MethodReference, List<Int>, Map<Int, Any>) -> Boolean,
    ): String? {
        if (fastFieldName != null && enumDef.staticFields.any { it.name == fastFieldName && it.type == enumDef.type }) return fastFieldName
        val insns = enumDef.methods.firstOrNull { it.name == "<clinit>" }?.insns ?: return null; val regVals = mutableMapOf<Int, Any>()
        for (i in insns.indices) {
            val insn = insns[i]
            when (insn.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16 -> (insn as? OneRegisterInstruction)?.registerA?.let { r -> insn.literalIntValue()?.let { regVals[r] = it } ?: regVals.remove(r) }
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> (insn as? OneRegisterInstruction)?.registerA?.let { r -> insn.stringRefOrNull?.let { regVals[r] = it } ?: regVals.remove(r) }
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> (insn as? TwoRegisterInstruction)?.let { t -> (regVals[t.registerB] as? Int)?.let { regVals[t.registerA] = it } ?: regVals.remove(t.registerA) }
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> (insn as? TwoRegisterInstruction)?.let { t -> (regVals[t.registerB] as? String)?.let { regVals[t.registerA] = it } ?: regVals.remove(t.registerA) }
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> {
                    val ref = insn.methodRefIf(name = "<init>") ?: continue; val regs = insn.invokeRegisters() ?: continue
                    if (matchCtor(ref, regs, regVals)) for (j in (i + 1) until minOf(insns.size, i + lookahead)) {
                        if (!requireRegMatch || (insns[j] as? OneRegisterInstruction)?.registerA == regs[0]) insns[j].fieldRefIf(Opcode.SPUT_OBJECT, enumDef.type, enumDef.type)?.let { return it.name }
                    }
                }
                else -> clearOverwrittenRegister(insn, regVals)
            }
        }
        return null
    }

    fun resolvePreferenceLaunchTargets(context: BytecodePatchContext): PreferenceLaunchTargets {
        val prefDef = dexIndex(context).byType[ANDROIDX_PREFERENCE_TYPE] ?: failPatch("Could not locate $ANDROIDX_PREFERENCE_TYPE in target APK")
        val prefClass = context.mutableClassDefBy(prefDef.type)
        val performClick = prefClass.methods.firstOrNull { m -> m.matchesSig(params = emptyList(), returnType = "V") && m.hasInstruction { it.methodRefIf(TYPE_CONTEXT, "startActivity", listOf(TYPE_INTENT)) != null } }
            ?: failPatch("Could not locate performClick()V calling Context.startActivity(Intent) on $ANDROIDX_PREFERENCE_TYPE")
        val insns = performClick.insns
        return PreferenceLaunchTargets(
            prefClass, performClick,
            findInstanceFieldName(insns, prefClass, TYPE_CONTEXT, reversed = true, verb = "locate", label = "Context"),
            findInstanceFieldName(insns, prefClass, TYPE_INTENT, reversed = true, verb = "locate", label = "Intent"),
        )
    }

    fun resolveFlagTargets(context: BytecodePatchContext): FlagTargets {
        val found = dexIndex(context).classesWithAllStrings("Clearing default value is disallowed [", "Resetting default value is disallowed [", "Invalid flag: ").firstOrNull()
            ?: failPatch("Could not locate Gboard's internal flag class (expected strings like 'Clearing default value is disallowed ['). This Gboard version may be unsupported.")
        val flagClass = context.mutableClassDefBy(found.type)
        val flagNameField = flagClass.instanceFields.singleOrNull { it.type == TYPE_STRING }?.name ?: failPatch("Could not uniquely resolve flag name String field on ${flagClass.type}")
        fun Instruction.isSnapshotCtor() = isInvokeDirect() && methodRefIf(name = "<init>", params = listOf(TYPE_OBJECT, "I")) != null
        val recomputeMethod = flagClass.singleMethodOrFail("internal flag recompute ()Z method") { it.matchesSig(params = emptyList(), returnType = "Z") && it.isPrivate && it.hasInstruction(Instruction::isSnapshotCtor) }
        val notifyMethod = findFlagNotifyMethod(flagClass, recomputeMethod.name) ?: failPatch("Could not locate flag listener notify ()V method on ${flagClass.type}")
        val impl = recomputeMethod.requireImpl("Flag recompute method ${recomputeMethod.name}"); val insns = impl.instructions
        val snapshotCtor = insns.firstOrNull(Instruction::isSnapshotCtor) ?: failPatch("Could not locate flag snapshot constructor call in ${flagClass.type}->${recomputeMethod.name}")
        val resolvedValueReg = snapshotCtor.invokeArgRegister(1) ?: failPatch("Unexpected snapshot constructor opcode ${snapshotCtor.opcode}")
        val arrayLoadIndex = insns.indices.firstOrNull { insns[it].opcode == Opcode.AGET_OBJECT && (insns[it] as? OneRegisterInstruction)?.registerA == resolvedValueReg }
            ?: failPatch("Could not find array layer load in ${flagClass.type}->${recomputeMethod.name}")
        val equalsIndex = ((arrayLoadIndex + 1) until insns.size).firstOrNull { insns[it].methodRefOrNull?.let { r -> (r.definingClass == TYPE_OBJECT && r.name == "equals") || r.name == "deepEquals" } == true }
            ?: failPatch("Could not find equality check in ${flagClass.type}->${recomputeMethod.name}")
        val snapshotReg = insns.firstNotNullOfOrNull { insn -> insn.fieldRefIf(Opcode.IGET_OBJECT, flagClass.type)?.takeIf { it.type != TYPE_OBJECT_ARRAY }?.let { (insn as? TwoRegisterInstruction)?.registerA } }
            ?: failPatch("Could not identify snapshot field register in ${flagClass.type}->${recomputeMethod.name}")
        val insertIndex = findPostLoopSnapshotCheckIndex(insns, arrayLoadIndex, equalsIndex, snapshotReg) ?: failPatch("Could not locate post-loop snapshot check in ${flagClass.type}->${recomputeMethod.name}")
        val thisReg = impl.registerCount - 1
        if (resolvedValueReg > 15 || thisReg > 15) failPatch("Flag recompute registers exceed 4-bit invoke range: this=v$thisReg, value=v$resolvedValueReg")
        return FlagTargets(flagClass, flagNameField, recomputeMethod, notifyMethod, resolvedValueReg, insertIndex)
    }

    internal fun findPostLoopSnapshotCheckIndex(instructions: List<Instruction>, arrayLoadIndex: Int, equalsIndex: Int, snapshotReg: Int): Int? {
        for (idx in (arrayLoadIndex + 1) until equalsIndex) {
            val insn = instructions[idx]
            if (insn.opcode == Opcode.IF_EQZ && (insn as? OneRegisterInstruction)?.registerA == snapshotReg) return idx
            if (insn is OneRegisterInstruction && insn.opcode.setsRegister() && insn.registerA == snapshotReg) return null
        }
        return null
    }

    private fun findFlagNotifyMethod(flagClass: MutableClass, recomputeName: String): String? {
        for (method in flagClass.methods) {
            if (method.name == recomputeName) continue; val insns = method.insns
            val callIdx = insns.indices.firstOrNull { insns[it].methodRefIf(flagClass.type, recomputeName, emptyList()) != null } ?: continue
            for (idx in (callIdx + 1) until minOf(insns.size, callIdx + 12)) {
                val ref = insns[idx].methodRefIf(flagClass.type, params = emptyList(), returnType = "V"); if (ref != null && ref.name != "<init>") return ref.name
            }
        }
        return null
    }

    fun resolveHiddenFlagOverrideTargets(context: BytecodePatchContext, flagTargets: FlagTargets? = null): HiddenFlagOverrideTargets? {
        val dex = dexIndex(context); val priorityEnumDef = resolveFlagPriorityEnum(dex, flagTargets) ?: return null
        fun findSetBoolMethod(writerType: String): String? {
            val visited = hashSetOf<String>(); val queue = ArrayDeque<String>().apply { add(writerType) }; val candidates = linkedSetOf<String>()
            while (queue.isNotEmpty() && visited.size < 16) {
                val nextType = queue.removeFirst(); if (!visited.add(nextType)) continue
                val def = dex.byType[nextType] ?: continue
                def.methods.filterTo(mutableListOf()) { it.matchesSig(params = listOf(TYPE_STRING, "Z"), returnType = "V", static = false, public = true) }.forEach { candidates += it.name }
                if (candidates.isNotEmpty()) return candidates.singleOrNull()
                def.interfaces.filterTo(queue) { it !in visited }; def.superclass?.takeIf { it != TYPE_OBJECT && it !in visited }?.let(queue::add)
            }
            return null
        }
        val matches = dex.classesByParamType(priorityEnumDef.type).flatMap { cls ->
            cls.methods.mapNotNull { m ->
                if (m.matchesSig(params = listOf(priorityEnumDef.type), static = true) && m.returnType.startsWith("L") && m.returnType != priorityEnumDef.type) {
                    findSetBoolMethod(m.returnType)?.let { Triple(cls, m.name, it) }
                } else null
            }
        }
        val winner = when { matches.size == 1 -> matches.single(); matches.size > 1 -> matches.singleOrNull { it.first.containsClassString(FLAG_FACTORY_LOG_TAG) } ?: return null; else -> return null }
        return HiddenFlagOverrideTargets(descriptorToJavaName(winner.first.type), descriptorToJavaName(priorityEnumDef.type), winner.second, winner.third)
    }

    private fun resolveFlagPriorityEnum(dex: DexScanIndex, flagTargets: FlagTargets?): ClassDef? {
        flagTargets?.flagClass?.staticFields?.asSequence()?.map { it.type }?.filter { it.startsWith("[L") && it.endsWith(";") }?.map { it.substring(1) }
            ?.distinct()?.mapNotNull(dex.byType::get)?.filter { it.superclass == TYPE_ENUM && findEnumFieldByName(it, "OVERRIDE") != null }?.toList()?.singleOrNull()?.let { return it }
        return dex.classesWithAllStrings("OVERRIDE", "PHENOTYPE", "DEFAULT").singleOrNull { cls ->
            cls.superclass == TYPE_ENUM && cls.methods.any { it.name == "<clinit>" && it.containsAllStrings("OVERRIDE", "PHENOTYPE", "DEFAULT") } && findEnumFieldByName(cls, "OVERRIDE") != null
        }
    }

    fun resolveAgenticExtension(context: BytecodePatchContext): AgenticExtensionTargets {
        fun Method.isContextCtor() = name == "<init>" && parameterTypes.firstOrNull()?.toString() == TYPE_CONTEXT
        val found = dexIndex(context).classesWithString(AGENTIC_EXTENSION_LOG_TAG).firstOrNull { it.methods.any(Method::isContextCtor) && it.containsClassString(AGENTIC_EXTENSION_LOG_TAG) }
            ?: failPatch("Could not locate AgenticDictationExtension with <init>(Context, ...) in target APK. This Gboard version may be unsupported.")
        val extensionClass = context.mutableClassDefBy(found.type); return AgenticExtensionTargets(extensionClass, extensionClass.methods.first(Method::isContextCtor), 1)
    }

    fun resolveSessionBundleTargets(extensionClass: MutableClass): SessionBundleTargets {
        val bundleMethod = extensionClass.singleMethodOrFail("AgenticDictationExtension Bundle builder containing 'user_preferences' and '{CUSTOM_INSTRUCTION}'") {
            it.returnType == TYPE_BUNDLE && it.containsAllStrings("user_preferences", "{CUSTOM_INSTRUCTION}")
        }
        val impl = bundleMethod.requireImpl("Session Bundle builder ${bundleMethod.name}"); val insns = impl.instructions.toList()
        val returns = insns.mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_OBJECT) idx to (insn as OneRegisterInstruction).registerA else null }
        if (returns.isEmpty()) failPatch("Session Bundle builder ${bundleMethod.name} has no return-object")
        val thisReg = impl.registerCount - 1 - bundleMethod.paramWordCount
        if (thisReg > 15 || returns.any { it.second > 15 }) failPatch("Session Bundle builder registers exceed 4-bit invoke range: this=v$thisReg, returns=$returns")
        return SessionBundleTargets(bundleMethod, findInstanceFieldName(insns, extensionClass, TYPE_CONTEXT, label = "Context"), findInstanceFieldName(insns, extensionClass, TYPE_EDITOR_INFO, label = "EditorInfo"), returns)
    }

    fun resolveAppendSpacingTargets(context: BytecodePatchContext, extensionClass: MutableClass): AppendSpacingTargets {
        val candidates = extensionClass.methods.flatMap { method ->
            method.insns.mapIndexedNotNull { idx, insn -> if (insn.isInvokeInterface()) insn.methodRefIf(params = listOf("I", "I", TYPE_CHAR_SEQUENCE), returnType = "Z")?.let { Triple(method, idx, it) } else null }
        }
        val (targetMethod, callIndex, ref) = candidates.singleOrNull() ?: failPatch("Expected exactly 1 Rambler direct-append commit call (IILjava/lang/CharSequence;)Z in ${extensionClass.type}, found ${candidates.size}")
        val dex = dexIndex(context); val pcnType = ref.definingClass
        val pcnClass = dex.byType[pcnType] ?: failPatch("Could not resolve input connection interface $pcnType")
        val surrounding = pcnClass.methods.firstNotNullOfOrNull { m ->
            if (m.matchesSig(params = listOf("I", "I", "I")) && m.returnType.startsWith("L")) dex.byType[m.returnType]?.let(::resolveSurroundingTextBeforeAfter)?.let { (b, a) -> listOf(m.name, m.returnType, b, a) } else null
        } ?: failPatch("Could not dynamically resolve surrounding-text (III) and before/after CharSequence methods from $pcnType")
        val callInsn = targetMethod.insns[callIndex]
        val pcnReg = callInsn.invokeArgRegister(0) ?: failPatch("Unexpected append commit opcode ${callInsn.opcode}")
        val textReg = callInsn.invokeArgRegister(3) ?: failPatch("Unexpected append commit opcode ${callInsn.opcode}")
        if (pcnReg > 15 || textReg > 15) failPatch("Append commit registers exceed 4-bit invoke range: pcn=v$pcnReg, text=v$textReg")
        return AppendSpacingTargets(extensionClass, targetMethod, callIndex, pcnReg, textReg, pcnType, ref.name, surrounding[0], surrounding[1], surrounding[2], surrounding[3])
    }

    fun resolveActivateHookTargets(extensionClass: MutableClass): ActivateHookTargets {
        val activateMethod = extensionClass.singleMethodOrFail("onActivateInternal(EditorInfo)V") { it.matchesSig(params = listOf(TYPE_EDITOR_INFO), returnType = "V") && it.containsString("onActivateInternal") }
        activateMethod.requireRegs("onActivateInternal ${activateMethod.name}", min = 2)
        return ActivateHookTargets(activateMethod, extensionClass.instanceFields.firstOrNull { it.type == TYPE_CONTEXT }?.name ?: "b")
    }

    fun resolveCommitPipelineTargets(context: BytecodePatchContext, spacing: AppendSpacingTargets): CommitPipelineTargets {
        val insns = spacing.targetMethod.insns.takeIf { it.isNotEmpty() } ?: failPatch("Commit target method ${spacing.targetMethod.name} has no body")
        val branchIdx = ((spacing.callIndex - 1) downTo maxOf(0, spacing.callIndex - 16)).firstOrNull { insns[it].opcode == Opcode.IF_EQZ }
            ?: failPatch("Could not locate direct-append branch before callIndex=${spacing.callIndex} in ${spacing.extensionClass.type}->${spacing.targetMethod.name}")
        val beginBatchIdx = ((branchIdx - 1) downTo maxOf(0, branchIdx - 16)).firstOrNull { idx ->
            insns[idx].isInvokeInterface() && insns[idx].methodRefIf(spacing.pcnType, params = emptyList(), returnType = "V") != null && insns[idx].invokeArgRegister(0) == spacing.pcnRegister
        } ?: failPatch("Could not locate beginBatchEdit()V on ${spacing.pcnType} before branchIdx=$branchIdx in ${spacing.extensionClass.type}->${spacing.targetMethod.name}")
        val dex = dexIndex(context); val pcnClass = dex.byType[spacing.pcnType] ?: failPatch("Could not resolve input connection interface ${spacing.pcnType}")
        val getEditorInfo = pcnClass.findMethodOrFail("()EditorInfo method") { it.matchesSig(params = emptyList(), returnType = TYPE_EDITOR_INFO) }.name
        val performAction = dex.classesByInterface(spacing.pcnType).firstNotNullOfOrNull { cls ->
            cls.methods.firstOrNull { it.matchesSig(params = listOf("I"), returnType = "V") && it.containsString("InputConnectionWrapper.performEditorAction") }
        }?.name ?: failPatch("Could not resolve performEditorAction(I)V implementation of ${spacing.pcnType}")
        return CommitPipelineTargets(spacing.targetMethod, beginBatchIdx + 1, spacing.pcnRegister, spacing.textRegister, getEditorInfo, performAction)
    }

    fun resolveVoiceLifecycleTargets(context: BytecodePatchContext, extensionClass: MutableClass): VoiceLifecycleTargets {
        val onVoiceStart = extensionClass.singleMethodOrFail("onVoiceStart(...)V") { it.returnType == "V" && it.containsString("onVoiceStart") }
        val onListeningStop = extensionClass.singleMethodOrFail("onListeningStop()V") { it.matchesSig(params = emptyList(), returnType = "V") && it.containsString("onListeningStop") }
        val onVoiceStop = extensionClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = "V") && it.containsString("onVoiceStop") }
        val stopInactiveIdx = onVoiceStop?.findStringIndex("onVoiceStop called after extension inactivation.")
        val stopAutoRetryIdx = onVoiceStop?.findStringIndex("Auto-retrying session on voice stop")
        val stopActiveIdx = onVoiceStop?.findStringIndex("agentic_dictation_session_limit_reminder") ?: onVoiceStop?.findStringIndex("onVoiceStop", (stopInactiveIdx ?: -1) + 1, stopAutoRetryIdx ?: Int.MAX_VALUE)
        val onVoiceError = extensionClass.methods.singleOrNull { it.parameterTypes.size == 1 && it.returnType == "V" && it.containsString("onVoiceError") }
        val abortVoiceSession = extensionClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = "V") && it.containsString("Aborting Jetson session.") }
        val soundManagerPlay = dexIndex(context).classesWithAllStrings("com/google/android/libraries/inputmethod/voice/VoiceSoundManager", "VoiceSoundManager.java").firstOrNull()?.let { cls ->
            context.mutableClassDefBy(cls.type).methods.singleOrNull { it.matchesSig(params = listOf("I"), returnType = "V", static = false) && (it.containsString("createAndWriteAudioTrack") || it.containsString("playSound")) }
        }
        return VoiceLifecycleTargets(
            onVoiceStart, onListeningStop, onVoiceStop, stopActiveIdx, stopAutoRetryIdx, onVoiceError,
            onVoiceError?.findStringIndex("onVoiceError called after extension inactivation."), onVoiceError?.findStringIndex("Pending auto-retry on voice error: %s"),
            abortVoiceSession, abortVoiceSession?.findStringIndex("Aborting Jetson session."), soundManagerPlay,
        )
    }

    private fun resolveSurroundingTextBeforeAfter(pdxClass: ClassDef): Pair<String, String>? {
        var beforeMethod: String? = null; var afterMethod: String? = null
        for (m in pdxClass.methods) {
            if (!m.matchesSig(params = emptyList(), returnType = TYPE_CHAR_SEQUENCE)) continue
            val insns = m.insns; if (insns.none { it.methodRefIf(TYPE_CHAR_SEQUENCE, "subSequence") != null }) continue
            if (insns.any { it.methodRefIf(TYPE_CHAR_SEQUENCE, "length") != null }) afterMethod = m.name else if (insns.any { it.literalIntValue() == 0 }) beforeMethod = m.name
        }
        return if (beforeMethod != null && afterMethod != null) beforeMethod to afterMethod else null
    }

    fun resolveWaveformTargets(context: BytecodePatchContext): WaveformTargets {
        val dex = dexIndex(context)
        val shaderDef = dex.classesBySuperclass(RUNTIME_SHADER_TYPE).firstOrNull { it.containsAnyClassString { s -> "uniform float globalAlpha;" in s && "featuredRoundedRect" in s } }
            ?: failPatch("Could not locate Rambler light-bar RuntimeShader class (AGSL globalAlpha/featuredRoundedRect). This Gboard version may have refactored the Rambler light bar.")
        val foundDrawableDef = dex.classesBySuperclass(DRAWABLE_TYPE).firstOrNull { it.instanceFields.any { f -> f.type == shaderDef.type } } ?: failPatch("Could not locate Rambler light-bar Drawable holding ${shaderDef.type}")
        val drawableShaderField = foundDrawableDef.instanceFields.first { it.type == shaderDef.type }.name
        val drawableClass = context.mutableClassDefBy(foundDrawableDef.type)
        val drawMethod = drawableClass.singleMethodOrFail("draw(Canvas)V") { it.matchesSig("draw", listOf(TYPE_CANVAS), "V", static = false) }
        val cornerRadiusField = drawMethod.insns.findFieldReadName(drawableClass.type, "F", Opcode.IGET) ?: drawableClass.instanceFields.firstOrNull { it.type == "F" }?.name
            ?: failPatch("Could not resolve corner-radius float field on ${drawableClass.type}")

        var speechLevelHit: Pair<String, Method>? = null; var attachHit: Pair<String, Method>? = null
        for (cls in dex.classesByParamType(drawableClass.type)) {
            for (m in cls.methods) {
                if (speechLevelHit == null && m.matchesSig(params = listOf("I", drawableClass.type, TYPE_VIEW), returnType = "V", static = true)) speechLevelHit = cls.type to m
                if (attachHit == null && m.matchesSig(params = listOf(TYPE_VIEW, drawableClass.type), returnType = "V", static = false) && (m.hasMethodCall(TYPE_VIEW, "setBackground") || cls.containsClassString(ABSTRACT_UI_CONTROLLER_LOG_TAG))) attachHit = cls.type to m
            }
            if (speechLevelHit != null && attachHit != null) break
        }
        val (resolvedSpeechOwner, speechLevelDef) = speechLevelHit ?: failPatch("Could not locate Rambler speech-level method (I, ${drawableClass.type}, View)V")
        val (resolvedAttachOwner, attachDef) = attachHit ?: failPatch("Could not locate Rambler attach method (View, ${drawableClass.type})V")
        val processingField = dex.classesWithString("in_noiseRatio").firstNotNullOfOrNull { cls ->
            cls.methods.firstNotNullOfOrNull { m -> if (m.containsString("in_noiseRatio") && m.hasInstruction { it.literalIntValue() == FLOAT_BITS_1_3 }) findTrueBooleanFieldWrite(m, shaderDef.type) else null }
        } ?: failPatch("Could not locate processing boolean field on ${shaderDef.type}")
        val (globalAlpha, exitFade, collapsing) = dex.classesWithString("globalAlpha").firstNotNullOfOrNull { cls ->
            cls.methods.firstNotNullOfOrNull { m -> if (m.matchesSig("doFrame", listOf("J")) && m.containsString("globalAlpha") && m.referencesType(shaderDef.type)) resolveShaderDoFrameFields(m, shaderDef.type) else null }
        } ?: failPatch("Could not locate doFrame shader fields (globalAlpha/exitFade/collapsing) on ${shaderDef.type}")

        val speechLevelMethod = context.mutableMethod(resolvedSpeechOwner, speechLevelDef); val controllerClass = context.mutableClassDefBy(resolvedAttachOwner); val attachMethod = context.mutableMethod(resolvedAttachOwner, attachDef)
        val legacyLevel = controllerClass.singleMethodOrFail("Rambler controller speech-level method (I)V") { it.matchesSig(params = listOf("I"), returnType = "V", static = false) && it.hasMethodCall(resolvedSpeechOwner, speechLevelDef.name) }
        val legacyNoArg = controllerClass.methods.filter { it.matchesSig(params = emptyList(), returnType = "V", static = false) && it.hasMethodCall(resolvedAttachOwner, attachDef.name) }
        fun Method.invokesDrawable() = hasInstruction { it.methodRefOrNull?.returnType == drawableClass.type }
        val legacyProcessing = legacyNoArg.singleOrNull { it.containsString("in_noiseRatio") } ?: failPatch("Could not locate Rambler controller processing method on $resolvedAttachOwner")
        val legacyStart = legacyNoArg.singleOrNull { !it.containsString("in_noiseRatio") && it.invokesDrawable() } ?: failPatch("Could not locate Rambler controller session-start method on $resolvedAttachOwner")
        val legacyDone = legacyNoArg.singleOrNull { !it.containsString("in_noiseRatio") && !it.invokesDrawable() } ?: failPatch("Could not locate Rambler controller done method on $resolvedAttachOwner")
        val legacyClose = controllerClass.singleMethodOrFail("Rambler controller close method (Z)V") { it.matchesSig(params = listOf("Z"), returnType = "V", static = false) && it.hasMethodCall(TYPE_VIEW, "setBackground") }
        val legacyViewField = legacyLevel.insns.mapNotNull { it.fieldRefIf(Opcode.IGET_OBJECT, resolvedAttachOwner, TYPE_VIEW)?.name }.distinct().singleOrNull()
            ?: failPatch("Could not resolve the light-bar host View field on $resolvedAttachOwner")
        val stdUiDef = dex.classesWithString(UNIVERSAL_DICTATION_UI_MANAGER_LOG_TAG).firstOrNull()
        val stdStartDef = stdUiDef?.methods?.singleOrNull { m ->
            !m.isStatic && m.returnType == "V" && m.paramTypeList == listOf(TYPE_CONTEXT, "I", "Z", TYPE_RUNNABLE) && m.containsString("showDictationUi")
        }
        val stdLevelDef = stdUiDef?.methods?.singleOrNull { m ->
            !m.isStatic && m.returnType == "V" && m.paramTypeList == listOf("I") && m.hasInstruction {
                it.methodRefOrNull?.let { r -> r.parameterTypes.size == 1 && r.parameterTypes[0].toString() == "I" && r.returnType == "V" } == true
            }
        }
        val stdStopDef = stdUiDef?.methods?.singleOrNull { m ->
            !m.isStatic && m.returnType == "V" && m.paramTypeList == listOf("Z", "Z") && m.hasInstruction {
                it.methodRefOrNull?.let { r -> r.parameterTypes.size == 2 && r.parameterTypes[0].toString() == "Z" && r.parameterTypes[1].toString() == "Z" && r.returnType == "V" } == true
            }
        }
        val stdDestroyDef = stdUiDef?.methods?.singleOrNull { m ->
            !m.isStatic && m.returnType == "V" && m.paramTypeList.isEmpty()
                && m.hasInstruction { it.fieldRefIf(Opcode.IGET, stdUiDef.type, "I") != null }
                && m.hasInstruction { it.opcode == Opcode.ADD_INT_LIT8 && it.literalIntValue() == -1 }
        }
        val stdStart = stdStartDef?.let { context.mutableMethod(stdUiDef.type, it) }
        val stdLevel = stdLevelDef?.let { context.mutableMethod(stdUiDef.type, it) }
        val stdStop = stdStopDef?.let { context.mutableMethod(stdUiDef.type, it) }
        val stdDestroy = stdDestroyDef?.let { context.mutableMethod(stdUiDef.type, it) }
        return WaveformTargets(
            shaderDef.type, drawableClass, drawMethod, attachMethod, speechLevelMethod, drawableShaderField, cornerRadiusField, processingField, collapsing,
            exitFade, globalAlpha, resolvedAttachOwner, legacyViewField, legacyStart, legacyLevel, legacyProcessing, legacyDone, legacyClose,
            stdStart, stdLevel, stdStop, stdDestroy,
        )
    }

    private fun resolveShaderDoFrameFields(method: Method, shaderType: String): Triple<String, String, String>? {
        val insns = method.insns; val gaIdx = insns.indexOfFirst { it.stringRefOrNull == "globalAlpha" }.takeIf { it >= 0 } ?: return null
        val globalAlpha = (gaIdx until minOf(insns.size, gaIdx + 8)).firstNotNullOfOrNull { insns[it].fieldRefIf(Opcode.IGET, shaderType, "F")?.name }
            ?: ((gaIdx - 1) downTo maxOf(0, gaIdx - 6)).firstNotNullOfOrNull { insns[it].fieldRefIf(Opcode.IGET, shaderType, "F")?.name } ?: return null
        val boolReads = insns.indices.mapNotNull { idx -> insns[idx].fieldRefIf(Opcode.IGET_BOOLEAN, shaderType, "Z")?.let { idx to it.name } }
        var exitFade: String? = null; var collapsing: String? = null
        for (b in boolReads.indices) {
            val (startIdx, fieldName) = boolReads[b]; val slice = insns.subList(startIdx, minOf(boolReads.getOrNull(b + 1)?.first ?: insns.size, startIdx + 35))
            if (exitFade == null && slice.any { it.fieldRefIf(Opcode.IPUT, shaderType, name = globalAlpha) != null } && slice.any { it.literalLongValue() == 166L }) exitFade = fieldName
            if (collapsing == null && slice.any { it.literalIntValue() == FLOAT_BITS_0_25 } && slice.any { it.literalIntValue() == FLOAT_BITS_0_75 }) collapsing = fieldName
        }
        return if (exitFade != null && collapsing != null) Triple(globalAlpha, exitFade, collapsing) else null
    }

    private fun findTrueBooleanFieldWrite(method: Method, ownerType: String): String? {
        val regConst = mutableMapOf<Int, Int>()
        for (insn in method.insns) when (insn.opcode) {
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> (insn as? OneRegisterInstruction)?.registerA?.let { reg -> insn.literalIntValue()?.let { regConst[reg] = it } }
            Opcode.IPUT_BOOLEAN -> (insn as? TwoRegisterInstruction)?.let { two -> insn.fieldRefIf(Opcode.IPUT_BOOLEAN, ownerType, "Z")?.takeIf { regConst[two.registerA] == 1 }?.let { return it.name } }
            else -> if (insn is OneRegisterInstruction && insn.opcode.setsRegister()) regConst.remove(insn.registerA)
        }
        return null
    }

    fun resolveMuseStatsTargets(context: BytecodePatchContext, agenticCtor: Method): MuseStatsTargets {
        val dex = dexIndex(context)
        val moduleLoadMethod = agenticCtor.insns.firstNotNullOfOrNull { it.methodRefIf(MODULE_MANAGER_TYPE, params = listOf(TYPE_CLASS))?.takeIf { r -> r.returnType.startsWith("L") }?.name }
            ?: failPatch("Could not resolve ModuleManager module-load method from AgenticDictationExtension.<init>")
        val ufcImplDef = dex.byType[USER_FEATURE_CACHE_TYPE] ?: failPatch("Could not locate $USER_FEATURE_CACHE_TYPE")
        val (foundUfcIface, foundUfcEnum, ufcReadMethod) = ufcImplDef.interfaces.firstNotNullOfOrNull { ifaceType ->
            val iface = dex.byType[ifaceType] ?: return@firstNotNullOfOrNull null
            val readM = iface.methods.firstOrNull { m -> val p = m.paramTypeList; p.size == 2 && p[1] == TYPE_CLASS && p[0].startsWith("L") && m.returnType.startsWith("L") && dex.byType[p[0]]?.superclass == TYPE_ENUM }
                ?: return@firstNotNullOfOrNull null
            Triple(iface, dex.byType[readM.parameterTypes[0].toString()] ?: return@firstNotNullOfOrNull null, readM.name)
        } ?: failPatch("Could not locate UserFeatureCache interface & feature enum from $USER_FEATURE_CACHE_TYPE")

        val ufcEnumFromIdMethod = foundUfcEnum.findMethodOrFail("static (I)${foundUfcEnum.type} lookup method") { it.matchesSig(params = listOf("I"), returnType = foundUfcEnum.type, static = true) }.name
        val museStatsFieldName = findEnumFieldForFeatureId(foundUfcEnum, 23) ?: "MUSE_STATS"
        var ufcUpdateMethod: String? = null; var fnIfaceType: String? = null; var museStatsDef: ClassDef? = null; var museWordDef: ClassDef? = null; var protoListDef: ClassDef? = null; var wordsField: String? = null
        outer@ for (cls in dex.classesCallingOwner(foundUfcIface.type)) for (method in cls.methods) {
            val insns = method.insns
            for (i in insns.indices) {
                val ref = insns[i].methodRefIf(foundUfcIface.type, returnType = "V") ?: continue
                if (ref.parameterTypes.size != 3 || ref.parameterTypes[0].toString() != foundUfcEnum.type || ref.parameterTypes[1].toString() != TYPE_CLASS) continue
                val fnType = ref.parameterTypes[2].toString(); if (dex.byType[fnType]?.methods?.none { it.name == "apply" && it.parameterTypes.size == 1 } != false) continue
                for (back in (i - 1) downTo maxOf(0, i - 10)) {
                    if (insns[back].opcode != Opcode.CONST_CLASS) continue
                    val candDef = insns[back].typeRefOrNull?.let(dex.byType::get) ?: continue
                    val listField = candDef.instanceFields.firstOrNull { f -> dex.byType[f.type]?.let { "Ljava/util/List;" in it.interfaces && "Ljava/util/RandomAccess;" in it.interfaces } == true } ?: continue
                    val wordClass = findProtoRepeatedElementType(candDef)?.let(dex.byType::get) ?: continue
                    if (wordClass.instanceFields.none { it.type == TYPE_STRING }) continue
                    val usesMuseStats = (maxOf(0, i - 16) until i).any { k ->
                        insns[k].fieldRefIf(Opcode.SGET_OBJECT, foundUfcEnum.type, name = museStatsFieldName) != null ||
                            (insns[k].isInvokeStatic() && insns[k].methodRefIf(foundUfcEnum.type, ufcEnumFromIdMethod) != null && (maxOf(0, k - 3) until k).any { insns[it].literalIntValue() == 23 })
                    }
                    if (usesMuseStats) { ufcUpdateMethod = ref.name; fnIfaceType = fnType; museStatsDef = candDef; museWordDef = wordClass; protoListDef = dex.byType[listField.type]; wordsField = listField.name; break@outer }
                }
            }
        }
        val statsClass = museStatsDef ?: failPatch("Could not locate MUSE_STATS protobuf class & update method on ${foundUfcIface.type}")
        val wordClass = museWordDef!!; val listClass = protoListDef!!
        val resolvedWordsField = resolveMuseStatsBiasingWordsField(dex, statsClass, listClass.type) ?: wordsField!!
        val extraDeleteFields = resolveMuseStatsExtraDeleteFields(dex, statsClass, listClass.type, fnIfaceType!!, resolvedWordsField)
        val statsDefaultField = statsClass.staticFields.singleOrNull { it.type == statsClass.type }?.name ?: failPatch("Could not resolve default instance field on ${statsClass.type}")
        val wordDefaultField = wordClass.staticFields.singleOrNull { it.type == wordClass.type }?.name ?: failPatch("Could not resolve default instance field on ${wordClass.type}")
        val wordTextField = findFirstProtoStringField(wordClass) ?: wordClass.instanceFields.firstOrNull { it.type == TYPE_STRING }?.name ?: failPatch("Could not resolve word String field on ${wordClass.type}")
        val protoBaseType = statsClass.superclass ?: failPatch("Missing proto superclass on ${statsClass.type}")
        val protoBaseDef = dex.byType[protoBaseType] ?: failPatch("Could not load proto base class $protoBaseType")
        val protoBuilderType = findProtoBuilderType(dex, statsClass, protoBaseDef) ?: failPatch("Could not resolve protobuf Builder class from ${statsClass.type}")
        val protoBuilderDef = dex.byType[protoBuilderType] ?: failPatch("Could not load protobuf Builder class $protoBuilderType")
        val protoParseMethod = protoBaseDef.findMethodOrFail("parseFrom(proto, byte[])") { it.matchesSig(params = listOf(protoBaseType, "[B"), returnType = protoBaseType, static = true) }.name
        val protoMutableCopyMethod = protoBaseDef.findMethodOrFail("mutableCopy(${listClass.type})") { it.matchesSig(params = listOf(listClass.type), returnType = listClass.type, static = true) }.name
        val protoToBuilderMethod = protoBaseDef.methods.filter { it.matchesSig(params = emptyList(), returnType = protoBuilderType, static = false, public = true) }
            .maxByOrNull { it.implementation?.instructions?.sumOf { insn -> insn.codeUnits } ?: 0 }?.name ?: failPatch("Could not resolve toBuilder() on $protoBaseType")
        val builderInstanceField = protoBuilderDef.instanceFields.singleOrNull { it.type == protoBaseType && !AccessFlags.FINAL.isSet(it.accessFlags) }?.name ?: failPatch("Could not resolve mutable instance field on $protoBuilderType")
        val builderCopyOnWriteMethod = protoBuilderDef.findMethodOrFail("copyOnWrite()") { m ->
            m.matchesSig(params = emptyList(), returnType = "V", public = true, final = true) && m.insns.firstOrNull()?.fieldRefIf(Opcode.IGET_OBJECT, protoBuilderType, name = builderInstanceField) != null &&
                m.hasInstruction { it.methodRefIf(protoBaseType, params = emptyList(), returnType = "Z") != null }
        }.name
        val builderBuildMethod = protoBuilderDef.methods.firstOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = protoBaseType, public = true, final = true) && m.hasInstruction { it.methodRefIf(protoBuilderType, params = emptyList(), returnType = protoBaseType) != null }
        }?.name ?: failPatch("Could not resolve build() on $protoBuilderType")
        val listIsModifiableMethod = listClass.findMethodOrFail("isModifiable()Z") { it.matchesSig(params = emptyList(), returnType = "Z") }.name
        return MuseStatsTargets(
            moduleLoadMethod, descriptorToJavaName(foundUfcIface.type), descriptorToJavaName(foundUfcEnum.type), ufcEnumFromIdMethod, ufcReadMethod, ufcUpdateMethod!!,
            descriptorToJavaName(fnIfaceType), descriptorToJavaName(statsClass.type), statsDefaultField, resolvedWordsField, extraDeleteFields.joinToString(","),
            descriptorToJavaName(wordClass.type), wordDefaultField, wordTextField, descriptorToJavaName(protoBaseType), descriptorToJavaName(protoBuilderType), descriptorToJavaName(listClass.type),
            protoParseMethod, protoToBuilderMethod, protoMutableCopyMethod, builderCopyOnWriteMethod, builderBuildMethod, builderInstanceField, listIsModifiableMethod,
        )
    }

    fun resolvePrefsTargets(context: BytecodePatchContext, extensionClass: ClassDef): PrefsTargets {
        val hit = extensionClass.methods.firstNotNullOfOrNull { method ->
            val insns = method.insns; val strIdx = insns.indexOfFirst { it.stringRefOrNull == "pref_key_always_show_agentic_dictation_onboarding" }.takeIf { it >= 0 } ?: return@firstNotNullOfOrNull null
            ((strIdx - 1) downTo maxOf(0, strIdx - 6)).firstNotNullOfOrNull { back -> insns[back].takeIf { it.isInvokeStatic() }?.methodRefIf(params = listOf(TYPE_CONTEXT))?.takeIf { it.returnType == it.definingClass } }
        } ?: failPatch("Could not locate Gboard Preferences class from AgenticDictationExtension")
        val prefsDef = dexIndex(context).byType[hit.definingClass] ?: failPatch("Could not load Gboard Preferences class ${hit.definingClass}")
        val readString = prefsDef.virtualMethods.singleOrNull { it.matchesSig(params = listOf(TYPE_STRING, TYPE_STRING), returnType = TYPE_STRING, public = true) }?.name ?: failPatch("Could not resolve readString(String, String)String on ${hit.definingClass}")
        val writeString = prefsDef.virtualMethods.singleOrNull { it.matchesSig(params = listOf(TYPE_STRING, TYPE_STRING), returnType = "V", public = true) }?.name ?: failPatch("Could not resolve writeString(String, String)V on ${hit.definingClass}")
        return PrefsTargets(descriptorToJavaName(hit.definingClass), hit.name, readString, writeString)
    }

    private fun resolveMuseStatsBiasingWordsField(dex: DexScanIndex, statsClass: ClassDef, listType: String): String? {
        val candidates = statsClass.instanceFields.filter { it.type == listType }.map { it.name }.toSet(); if (candidates.size <= 1) return candidates.firstOrNull()
        val markers = listOf("Failed to read MuseStats from UFC [NewS3Recognizer]", "Failed to load the personal wordlist [news3]", "Failed to read MuseStats from UFC [JetsonLiteHandler]")
        val hits = LinkedHashMap<String, String>()
        for (cls in dex.classesWithAnyString(*markers.toTypedArray())) {
            if (hits.size == markers.size) break
            for (method in cls.methods) {
                val matched = markers.firstOrNull { it !in hits && method.containsString(it) } ?: continue
                method.insns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IGET_OBJECT, statsClass.type, listType)?.name?.takeIf { n -> n in candidates } }?.let { hits[matched] = it }
            }
        }
        return markers.firstNotNullOfOrNull(hits::get) ?: findProtoRepeatedFieldByNumber(statsClass, candidates, 3)
    }

    private fun resolveMuseStatsExtraDeleteFields(dex: DexScanIndex, statsClass: ClassDef, listType: String, fnIfaceType: String, primaryField: String): List<String> {
        val candidates = statsClass.instanceFields.filter { it.type == listType }.map { it.name }.toSet(); if (candidates.size <= 1) return emptyList()
        return dex.classesByInterface(fnIfaceType).flatMapTo(linkedSetOf()) { cls ->
            cls.methods.filter { it.referencesType(VOICE_CORRECTION_LIST_FRAGMENT_TYPE) }.flatMap { m ->
                val written = m.insns.mapNotNull { it.fieldRefIf(Opcode.IPUT_OBJECT, statsClass.type, listType)?.name?.takeIf { n -> n in candidates } }.toSet()
                if (written.size >= 2 && primaryField in written) written.filter { it != primaryField } else emptyList()
            }
        }.sorted()
    }

    internal fun findProtoRepeatedFieldByNumber(statsDef: ClassDef, candidateListFields: Set<String>, targetFieldNumber: Int): String? {
        for (method in statsDef.methods) {
            if (method.paramTypeList != listOf("I", TYPE_OBJECT)) continue
            val strings = method.insns.mapNotNull { it.stringRefOrNull }
            val rawInfo = strings.firstOrNull { it.length >= 12 && it[0].code in 0..0x1f && it.any { c -> c.code == 0x1b } } ?: continue
            val fieldNames = strings.filter { it in candidateListFields }.ifEmpty { continue }; var pos = 0
            fun readRawVarint(): Int? {
                if (pos >= rawInfo.length) return null; var value = rawInfo[pos++].code; if (value < 0xD800) return value
                var result = value and 0x1FFF; var shift = 13
                while (pos < rawInfo.length) { value = rawInfo[pos++].code; if (value < 0xD800) return result or (value shl shift); result = result or ((value and 0x1FFF) shl shift); shift += 13 }
                return null
            }
            val header = IntArray(10) { readRawVarint() ?: return null }; var repeatedIdx = 0
            for (entry in 0 until header[6]) {
                val fieldNum = readRawVarint() ?: break; val fieldType = (readRawVarint() ?: break) and 0xFF
                if (header[3] > 0 && fieldType <= 17) readRawVarint() ?: break
                if (fieldType == 27 || fieldType == 49) { val name = fieldNames.getOrNull(repeatedIdx++); if (fieldNum == targetFieldNumber && name != null) return name }
            }
        }
        return null
    }

    internal fun findEnumFieldForFeatureId(enumDef: ClassDef, featureId: Int): String? =
        findEnumFieldInClinit(enumDef, "MUSE_STATS", lookahead = 4, requireRegMatch = false) { ref, regs, regVals ->
            ref.definingClass == enumDef.type && ref.parameterTypes.map { it.toString() } == listOf(TYPE_STRING, "I", "I") && regs.size == 4 && (regVals[regs[3]] as? Int) == featureId
        }
    internal fun findEnumFieldByName(enumDef: ClassDef, enumName: String): String? =
        findEnumFieldInClinit(enumDef, enumName, lookahead = 5, requireRegMatch = true) { ref, regs, regVals ->
            val p = ref.parameterTypes; (ref.definingClass == enumDef.type || ref.definingClass == TYPE_ENUM) && p.size >= 2 && p[0].toString() == TYPE_STRING && p[1].toString() == "I" && regs.size >= 3 && regVals[regs[1]] == enumName
        }

    private fun findProtoRepeatedElementType(statsDef: ClassDef): String? = statsDef.methods.filter { it.paramTypeList == listOf("I", TYPE_OBJECT) }
        .firstNotNullOfOrNull { m -> m.insns.firstNotNullOfOrNull { if (it.opcode == Opcode.CONST_CLASS) it.typeRefOrNull?.takeIf { t -> t != statsDef.type } else null } }
    private fun findProtoBuilderType(dex: DexScanIndex, statsDef: ClassDef, protoBaseDef: ClassDef): String? {
        val baseType = protoBaseDef.type
        statsDef.methods.filter { it.paramTypeList == listOf("I", TYPE_OBJECT) }.firstNotNullOfOrNull { m ->
            m.insns.firstNotNullOfOrNull { if (it.isInvokeDirect()) it.methodRefIf(name = "<init>", params = listOf(baseType))?.definingClass else null }
        }?.let { return it }
        return protoBaseDef.methods.filter { it.matchesSig(params = emptyList(), static = false, public = true) && it.returnType.startsWith("L") && it.returnType != baseType }
            .map { it.returnType }.distinct().firstOrNull { dex.byType[it]?.instanceFields?.any { f -> f.type == baseType && !AccessFlags.FINAL.isSet(f.accessFlags) } == true }
    }
    private fun findFirstProtoStringField(wordDef: ClassDef): String? {
        val stringFields = wordDef.instanceFields.filter { it.type == TYPE_STRING }.map { it.name }.toSet()
        return wordDef.methods.filter { it.paramTypeList == listOf("I", TYPE_OBJECT) }.firstNotNullOfOrNull { m -> m.insns.firstNotNullOfOrNull { it.stringRefOrNull?.takeIf { s -> s in stringFields } } }
    }
    private fun <T> clearOverwrittenRegister(insn: Instruction, map: MutableMap<Int, T>) {
        if (insn is OneRegisterInstruction) { if (insn.opcode.setsRegister()) map.remove(insn.registerA); if (insn.opcode.setsWideRegister()) map.remove(insn.registerA + 1) }
    }

    fun resolveAccessPointTargets(context: BytecodePatchContext): AccessPointTargets? {
        val dex = dexIndex(context)
        val orderCls = dex.classesWithAllStrings("AbstractAccessPointOrder.java", "pref_key_access_points_showing_order").firstOrNull() ?: return null
        val orderHelperCls = dex.classesWithAllStrings("AccessPointOrderHelper.java", "Invalid access points count on bar %d").firstOrNull() ?: return null
        val controllerCls = dex.classesWithAllStrings("AccessPointsListHolderController.java", "No ListHolderControllerDelegate!").firstOrNull() ?: return null
        val descriptorCls = dex.classesWithString("Cannot set shortcuts after calling shortcutsBuilder()").firstOrNull() ?: return null
        val concreteBuilderCls = dex.classesWithAllStrings("Missing required properties:", "Null stringId", " a11yClickActionLabel").firstOrNull() ?: return null
        val orderFactory = context.mutableClassDefBy(orderCls.type).methods.singleOrNull { m -> val p = m.paramTypeList; m.isStatic && m.returnType == orderCls.type && p.size == 5 && p[0] == TYPE_CONTEXT && p[3] == p[4] && p[3].startsWith("L") } ?: return null
        val immutableSetType = orderFactory.parameterTypes[3].toString()
        val immutableSetCopy = dex.byType[immutableSetType]?.methods?.singleOrNull { it.matchesSig(params = listOf("Ljava/util/Collection;"), returnType = immutableSetType, static = true) } ?: return null
        val orderHelperCatalogField = orderHelperCls.instanceFields.singleOrNull { it.type == immutableSetType }?.name ?: return null
        val controllerMutable = context.mutableClassDefBy(controllerCls.type)
        val controllerCtor = controllerMutable.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == TYPE_CONTEXT } ?: return null
        val controllerOrderHelperField = controllerMutable.instanceFields.singleOrNull { it.type == orderHelperCls.type }?.name ?: return null
        val controllerRegisterMethod = controllerMutable.methods.singleOrNull { it.matchesSig(params = listOf(descriptorCls.type, "Z"), returnType = "V", static = false) }?.name ?: return null
        val builderBaseType = concreteBuilderCls.superclass?.takeIf { it != TYPE_OBJECT } ?: concreteBuilderCls.type
        val builderBaseDef = dex.byType[builderBaseType] ?: concreteBuilderCls
        val descriptorBuilderFactory = descriptorCls.methods.singleOrNull { it.matchesSig(params = emptyList(), static = true) && (it.returnType == builderBaseType || it.returnType == concreteBuilderCls.type) }?.name ?: return null
        val builderTokenMethod = concreteBuilderCls.methods.singleOrNull { it.matchesSig(params = listOf(TYPE_STRING), returnType = "V", static = false) && it.containsString("Null stringId") } ?: return null
        val tokenWrittenField = builderTokenMethod.insns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IPUT_OBJECT, concreteBuilderCls.type, TYPE_STRING)?.name }
        val builderIconField = concreteBuilderCls.instanceFields.singleOrNull { it.type == "Landroid/graphics/drawable/Icon;" }?.name ?: return null
        val builderLabelField = concreteBuilderCls.instanceFields.singleOrNull { it.type == TYPE_STRING && it.name != tokenWrittenField }?.name ?: return null
        val builderMethods = builderBaseDef.methods + concreteBuilderCls.methods
        val builderRunnableMethod = builderMethods.firstOrNull { it.matchesSig(params = listOf(TYPE_RUNNABLE), returnType = "V", static = false, abstract = false) }?.name ?: return null
        val builderBuildMethod = builderMethods.firstOrNull { it.matchesSig(params = emptyList(), returnType = descriptorCls.type, static = false, abstract = false) }?.name ?: return null
        return AccessPointTargets(
            orderFactory, controllerMutable, controllerCtor, immutableSetType, descriptorToJavaName(controllerCls.type), controllerOrderHelperField, controllerRegisterMethod,
            descriptorToJavaName(orderHelperCls.type), orderHelperCatalogField, descriptorToJavaName(immutableSetType), immutableSetCopy.name, descriptorToJavaName(descriptorCls.type),
            descriptorBuilderFactory, descriptorToJavaName(builderBaseType), descriptorToJavaName(concreteBuilderCls.type), builderTokenMethod.name, builderRunnableMethod, builderBuildMethod, builderIconField, builderLabelField,
        )
    }

    fun resolveSpacebarTriggerTargets(context: BytecodePatchContext, agenticClass: MutableClass): SpacebarTriggerTargets? {
        val dex = dexIndex(context)
        val langPickerDef = dex.classesWithAllStrings("floating_globe", "space_long_press_ime_picker", "LanguagePicker").firstOrNull() ?: return null
        val langPickerClass = context.mutableClassDefBy(langPickerDef.type)
        val consumeEventMethod = langPickerClass.methods.singleOrNull { it.parameterTypes.size == 1 && it.returnType == "Z" && it.containsAllStrings("floating_globe", "space") && it.hasInstruction { i -> i.literalIntValue() == -10022 } } ?: return null
        val eventType = consumeEventMethod.parameterTypes[0].toString()
        val eventActionField = dex.byType[eventType]?.instanceFields?.firstOrNull { f -> dex.byType[f.type]?.let { it.superclass == TYPE_ENUM && it.containsClassString("LONG_PRESS") } == true }?.name ?: "a"
        val consumeInsns = consumeEventMethod.insns.takeIf { it.isNotEmpty() } ?: return null
        val keyDataGetterRef = consumeInsns.firstNotNullOfOrNull { if (it.isInvokeVirtual()) it.methodRefIf(eventType, params = emptyList())?.takeIf { r -> r.returnType.startsWith("L") } else null } ?: return null
        val keyDataType = keyDataGetterRef.returnType
        val keyDataCodeField = consumeInsns.findFieldReadName(keyDataType, "I", Opcode.IGET) ?: return null
        val keyDataDataField = consumeInsns.findFieldReadName(keyDataType, TYPE_OBJECT) ?: return null
        val extGetContextMethod = consumeInsns.firstNotNullOfOrNull { insn ->
            if (insn.isInvokeVirtual()) insn.methodRefIf(params = emptyList(), returnType = TYPE_CONTEXT)?.takeIf { it.definingClass == langPickerClass.type || it.definingClass == langPickerClass.superclass }?.name else null
        } ?: return null
        val initialStateMethod = langPickerClass.methods.singleOrNull { m ->
            !m.name.startsWith("morpheRambler") && !m.isPrivate && m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == TYPE_EDITOR_INFO && m.returnType == "J" && m.hasInstruction { it.literalLongValue() == 0x10000000000L }
        } ?: return null
        val agenticTriggerMethodObj = agenticClass.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = "Z", static = false) && it.containsString("maybeShowOnboardingOrEduAndProceed") } ?: return null
        var agenticUiManagerField = "c"; var uiManagerGetStateMethod = "h"
        val triggerInsns = agenticTriggerMethodObj.insns
        for (i in triggerInsns.indices) {
            val fieldRef = triggerInsns[i].fieldRefIf(Opcode.IGET_OBJECT, agenticClass.type) ?: continue
            val stateCall = ((i + 1)..minOf(triggerInsns.lastIndex, i + 8)).firstNotNullOfOrNull { j ->
                if (triggerInsns[j].isInvokeVirtual()) triggerInsns[j].methodRefIf(fieldRef.type, params = emptyList())?.takeIf { it.returnType.startsWith("L") && dex.byType[it.returnType]?.superclass == TYPE_ENUM }?.name else null
            }
            if (stateCall != null) { agenticUiManagerField = fieldRef.name; uiManagerGetStateMethod = stateCall; break }
        }
        val softKeyboardViewClass = dex.byType[TYPE_SOFT_KEYBOARD_VIEW]?.let { context.mutableClassDefBy(it.type) }
        val softKeyboardDispatchTouchMethod = softKeyboardViewClass?.methods?.singleOrNull { it.matchesSig("dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z") }
        val agenticConsumeMethod = agenticClass.methods.singleOrNull { it.matchesSig(params = listOf(eventType), returnType = "Z", static = false) } ?: return null
        val agenticIsActiveMethod = agenticConsumeMethod.insns.firstNotNullOfOrNull { insn ->
            if (insn.isInvokeVirtual()) insn.methodRefIf(params = emptyList(), returnType = "Z")?.takeIf { it.definingClass == agenticClass.type || it.definingClass == agenticClass.superclass }?.name else null
        } ?: return null
        return SpacebarTriggerTargets(
            langPickerClass, consumeEventMethod, initialStateMethod, softKeyboardViewClass, softKeyboardDispatchTouchMethod, keyDataGetterRef.name, eventActionField,
            keyDataCodeField, keyDataDataField, extGetContextMethod, agenticIsActiveMethod, agenticTriggerMethodObj.name, descriptorToJavaName(agenticClass.type), agenticUiManagerField, uiManagerGetStateMethod,
        )
    }

    fun resolveVoiceOrbTargets(context: BytecodePatchContext): VoiceOrbTargets = resolveVoiceOrbTargetsImpl(dexIndex(context), context::mutableClassDefBy)
    internal fun resolveVoiceOrbTargets(forEachClass: ((ClassDef) -> Unit) -> Unit, classDefByOrNull: (String) -> ClassDef?, mutableClassDefBy: (String) -> MutableClass): VoiceOrbTargets =
        resolveVoiceOrbTargetsImpl(buildDexScanIndex(forEachClass), mutableClassDefBy)

    private fun resolveVoiceOrbTargetsImpl(dex: DexScanIndex, mutableClassDefBy: (String) -> MutableClass): VoiceOrbTargets {
        val computeInsetsCandidates = dex.classesByMethodName("onComputeInsets").collectMethodPairs { it.matchesSig("onComputeInsets", listOf(INPUT_METHOD_SERVICE_INSETS_TYPE), "V", static = false, abstract = false) && it.implementation != null }
        if (computeInsetsCandidates.isEmpty()) failPatch("Could not locate InputMethodService.onComputeInsets(InputMethodService\$Insets)V in target APK.")
        val imeManagerDef = dex.classWithDumpableTag("InputMethodEntryManager"); val enabledEntriesTagDef = dex.classWithDumpableTag("EnabledInputMethodEntriesNotification"); val toolbarDef = dex.classWithDumpableTag(ACCESSORY_TAG)
        val (defaultUiManagerClinitCandidates, defaultUiManagerAnyMethodCandidates) = dex.classesWithString(DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG).partition { cls -> cls.methods.any { it.name == "<clinit>" && it.containsString(DEFAULT_RAMBLER_UI_MANAGER_LOG_TAG) } }
        fun scoreComputeInsets(pair: Pair<ClassDef, Method>): Long {
            val (cls, m) = pair; var s = 0L
            if ((cls.accessFlags and (AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value)) == 0) s += 100L; if (cls.superclass == INPUT_METHOD_SERVICE_TYPE) s += 50L
            if (m.referencesType(TYPE_INPUT_VIEW) || cls.instanceFields.any { it.type == TYPE_INPUT_VIEW }) s += 40L
            if (m.hasInstruction { it.fieldRefOrNull?.let { f -> f.definingClass == INPUT_METHOD_SERVICE_INSETS_TYPE && f.name == "visibleTopInsets" } == true }) s += 40L
            return s * 1_000_000L + (m.implementation?.instructions?.count() ?: 0).coerceAtMost(999_999).toLong()
        }
        val computeInsetsClass = mutableClassDefBy(computeInsetsCandidates.maxByOrNull(::scoreComputeInsets)!!.first.type)
        val computeInsetsMethod = computeInsetsClass.singleMethodOrFail("mutable onComputeInsets(InputMethodService\$Insets)V") { it.matchesSig("onComputeInsets", listOf(INPUT_METHOD_SERVICE_INSETS_TYPE), "V", static = false, abstract = false) }
        val configurationChangedMethod = computeInsetsClass.methods.singleOrNull { it.matchesSig("onConfigurationChanged", listOf(CONFIGURATION_TYPE), "V", static = false, abstract = false) && it.implementation != null }
        val accessPointsPanelMeasureMethod = dex.byType[ACCESS_POINTS_PANEL_TYPE]?.let { p -> mutableClassDefBy(p.type).methods.singleOrNull { it.matchesSig("onMeasure", listOf("I", "I"), "V", static = false, abstract = false) && it.implementation != null } }

        var imeManagerClass = "pga"; var imeManagerGetInstance = "F"; var imeManagerGetCurrent = "C"; var imeManagerSwitch = "l"
        var enabledEntriesClass = "peu"; var enabledEntriesMethod = "a"; var switchSourceClass = "pfi"; var switchSourceField = "c"
        var nativeToolbarClass = "msg"; var nativeToolbarOpen = "p"; var nativeToolbarClose = "k"; var resolvedEnabledEntries = false
        imeManagerDef?.let { mgr ->
            imeManagerClass = descriptorToJavaName(mgr.type)
            mgr.methods.singleOrNull { it.matchesSig(params = listOf(TYPE_CONTEXT), returnType = mgr.type, static = true) }?.let { imeManagerGetInstance = it.name }
            mgr.methods.singleOrNull { m -> val p = m.paramTypeList; !m.isStatic && m.returnType == "V" && p.size == 2 && p[0].startsWith("L") && p[1].startsWith("L") && m.containsString("setCurrentInputMethodEntry") }?.let { sw ->
                imeManagerSwitch = sw.name; val entryType = sw.parameterTypes[0].toString(); val sourceType = sw.parameterTypes[1].toString()
                mgr.methods.singleOrNull { it.matchesSig(params = emptyList(), returnType = entryType, static = false) }?.let { imeManagerGetCurrent = it.name }
                switchSourceClass = descriptorToJavaName(sourceType); dex.enumField(sourceType, "LANGUAGE_PICKER")?.let { switchSourceField = it }
                sw.insns.firstNotNullOfOrNull { insn ->
                    (if (insn.isInvokeStatic()) insn.methodRefIf(params = emptyList()) else null)?.takeIf { it.returnType.startsWith("L") && it.returnType != sourceType && it.definingClass != mgr.type && dex.byType[it.definingClass]?.hasDumpableTag("EnabledInputMethodEntriesNotification") == true }
                }?.let { enabledEntriesClass = descriptorToJavaName(it.definingClass); enabledEntriesMethod = it.name; resolvedEnabledEntries = true }
            }
        }
        if (!resolvedEnabledEntries) enabledEntriesTagDef?.let { h ->
            h.methods.singleOrNull { it.matchesSig(params = emptyList(), static = true) && it.returnType.startsWith("L") && it.returnType != h.type }?.let { enabledEntriesClass = descriptorToJavaName(h.type); enabledEntriesMethod = it.name }
        }
        toolbarDef?.let { tb ->
            nativeToolbarClass = descriptorToJavaName(tb.type)
            tb.methods.singleOrNull { m -> val p = m.paramTypeList; m.isStatic && m.returnType == "V" && p.size == 2 && p[0].startsWith("L") && p[1] == "Z" && m.containsString(ACCESSORY_START_MODE_LOG) }?.let { startM ->
                val modeEnumType = startM.parameterTypes[0].toString(); val voiceEnum = dex.enumField(modeEnumType, "VOICE"); val modeArrType = "[$modeEnumType"
                val removeM = tb.methods.singleOrNull { it.matchesSig(params = listOf(modeArrType), returnType = "V", static = true) && it.containsString(ACCESSORY_END_MODE_LOG) }
                    ?: tb.methods.firstOrNull { it.matchesSig(params = listOf(modeArrType), returnType = "V", static = true) }
                if (voiceEnum != null) {
                    findStaticModeInvoker(tb, startM, listOf(modeEnumType, "Z"), modeEnumType, voiceEnum)?.let { nativeToolbarOpen = it }
                    findStaticModeInvoker(tb, removeM, listOf(modeArrType), modeEnumType, voiceEnum)?.let { nativeToolbarClose = it }
                }
            }
        }

        fun matchUiModeSelect(owner: ClassDef, method: Method, requireNames: Boolean): RamblerUiModeSelectMatch? {
            if (!method.matchesSig(params = emptyList(), static = true, abstract = false)) return null
            val retType = method.returnType; if (!retType.startsWith("L") || retType == TYPE_STRING || retType == TYPE_OBJECT || retType == owner.type) return null
            val retEnumDef = dex.byType[retType]; if (retEnumDef != null && retEnumDef.superclass != TYPE_ENUM) return null
            val insns = method.insns.takeIf { it.size >= 6 } ?: return null; val codeAddrs = insns.buildCodeAddresses()
            val condIdx = insns.indices.firstOrNull { insns[it].isInvokeStatic() && insns[it].methodRefIf(toolbarDef?.type, params = emptyList(), returnType = "Z") != null } ?: return null
            val condReg = insns.getOrNull(condIdx + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT }?.let { (it as? OneRegisterInstruction)?.registerA } ?: return null
            val branchIdx = ((condIdx + 2) until insns.size).firstOrNull { (insns[it].opcode == Opcode.IF_EQZ || insns[it].opcode == Opcode.IF_NEZ) && (insns[it] as? OneRegisterInstruction)?.registerA == condReg } ?: return null
            val targetIdx = insns.resolveBranchTargetIndex(codeAddrs, branchIdx)?.takeIf { it > branchIdx } ?: return null
            fun enumSgets(r: IntRange) = buildSet { for (i in r) insns[i].fieldRefIf(Opcode.SGET_OBJECT, retType, retType)?.let { add(it.name) } }
            if (enumSgets(insns.indices).size != 2) return null
            val fallthrough = enumSgets((branchIdx + 1) until targetIdx).singleOrNull() ?: return null; val target = enumSgets(targetIdx until insns.size).singleOrNull() ?: return null
            if (fallthrough == target || ((branchIdx + 1) until insns.size).none { insns[it].opcode == Opcode.RETURN_OBJECT }) return null
            val isEqz = insns[branchIdx].opcode == Opcode.IF_EQZ; val vkField = if (isEqz) fallthrough else target; val widgetField = if (isEqz) target else fallthrough
            val headerEnum = retEnumDef?.let { findEnumFieldByName(it, "HEADER") }; val widgetEnum = retEnumDef?.let { findEnumFieldByName(it, "WIDGET") }
            if (requireNames && (headerEnum == null || widgetEnum == null)) return null
            if (headerEnum != null && widgetEnum != null && (vkField != headerEnum || widgetField != widgetEnum)) return null
            return RamblerUiModeSelectMatch(owner.type, method, retType, vkField)
        }

        val defaultUiManagerDef: ClassDef? = when {
            defaultUiManagerClinitCandidates.size == 1 -> defaultUiManagerClinitCandidates.single()
            defaultUiManagerClinitCandidates.size > 1 -> failPatch("FAIL-CLOSED: Ambiguous DefaultRamblerUiManager classes: ${defaultUiManagerClinitCandidates.map { it.type }}")
            defaultUiManagerAnyMethodCandidates.isNotEmpty() -> {
                val filtered = defaultUiManagerAnyMethodCandidates.filter { cls -> cls.methods.any { m -> m.matchesSig(params = emptyList(), static = true, abstract = false) && m.returnType.startsWith("L") && m.returnType != TYPE_STRING && m.returnType != TYPE_OBJECT && m.returnType != cls.type && m.implementation != null } }
                when { filtered.size == 1 -> filtered.single(); filtered.size > 1 -> failPatch("FAIL-CLOSED: Ambiguous DefaultRamblerUiManager fallback classes: ${filtered.map { it.type }}"); else -> null }
            }
            else -> null
        }
        val modeSelectMatch: RamblerUiModeSelectMatch? = when {
            defaultUiManagerDef != null -> defaultUiManagerDef.methods.mapNotNull { matchUiModeSelect(defaultUiManagerDef, it, false) }.singleOrNull()
                ?: failPatch("FAIL-CLOSED: DefaultRamblerUiManager (${defaultUiManagerDef.type}) exists in target APK, but its static zero-arg view-area mode selector did not match uniquely.")
            toolbarDef != null -> {
                val structural = dex.classesCallingOwner(toolbarDef.type).filter { it.type != toolbarDef.type }.flatMap { cls -> cls.methods.mapNotNull { matchUiModeSelect(cls, it, true) } }
                if (structural.size > 1) failPatch("FAIL-CLOSED: Multiple structural DefaultRamblerUiManager mode-selector matches found: ${structural.map { "${it.ownerType}->${it.method.name}" }}")
                structural.singleOrNull()
            }
            else -> null
        }
        val ramblerUiModeSelectMethod = modeSelectMatch?.let { m -> mutableClassDefBy(m.ownerType).singleMethodOrFail("${m.ownerType}->${m.method.name}()${m.vkAreaEnumType}") { it.matchesSig(m.method.name, emptyList(), m.vkAreaEnumType, static = true) } }
        return VoiceOrbTargets(
            computeInsetsMethod, configurationChangedMethod, accessPointsPanelMeasureMethod, imeManagerClass, imeManagerGetInstance, imeManagerGetCurrent, imeManagerSwitch,
            enabledEntriesClass, enabledEntriesMethod, switchSourceClass, switchSourceField, nativeToolbarClass, nativeToolbarOpen, nativeToolbarClose,
            ramblerUiModeSelectMethod, modeSelectMatch?.vkAreaEnumType, modeSelectMatch?.vkAreaEnumField,
        )
    }

    private fun findStaticModeInvoker(ownerDef: ClassDef, targetMethod: Method?, targetParams: List<String>, modeEnumType: String, enumFieldName: String): String? =
        targetMethod?.let { t ->
            ownerDef.methods.singleOrNull { m ->
                m.matchesSig(params = emptyList(), returnType = "V", static = true) && m.hasInstruction { it.isInvokeStatic() && it.methodRefIf(ownerDef.type, t.name, targetParams) != null } &&
                    m.hasInstruction { it.fieldRefIf(Opcode.SGET_OBJECT, modeEnumType, modeEnumType, enumFieldName) != null }
            }?.name
        }

    private fun resolveAccessoryModeCore(byType: (String) -> ClassDef?, accessoryMode: ClassDef): AccessoryModeCore {
        val startModeMethod = accessoryMode.findMethodOrFail("AccessoryInputModeNotification.notifyStartMode") { m -> val p = m.paramTypeList; m.isStatic && m.returnType == "V" && p.size == 2 && p[0].startsWith("L") && p[1] == "Z" && m.containsString(ACCESSORY_START_MODE_LOG) }
        val modeEnumType = startModeMethod.parameterTypes[0].toString(); val modeEnumDef = byType(modeEnumType) ?: failPatch("Could not resolve mode enum $modeEnumType")
        return AccessoryModeCore(startModeMethod, modeEnumType, findEnumFieldByName(modeEnumDef, "VOICE") ?: failPatch("Could not locate VOICE enum field on $modeEnumType"), findEnumFieldByName(modeEnumDef, "RAMBLER") ?: failPatch("Could not locate RAMBLER enum field on $modeEnumType"))
    }

    fun resolveNativeVoiceToolbarRamblerFixTargets(context: BytecodePatchContext): NativeVoiceToolbarRamblerFixTargets? {
        val dex = dexIndex(context)
        val facilitator = dex.classesWithAnyString("com/google/android/apps/inputmethod/libs/voiceime/VoiceKeyboardFacilitator", "VoiceKeyboardFacilitator.java", "keyboard is not ready, pending to show voice UI [UD]").firstOrNull() ?: return null
        val accessoryMode = dex.classWithDumpableTag(ACCESSORY_TAG) ?: return null; val core = resolveAccessoryModeCore(dex.byType::get, accessoryMode)
        val facilitatorModeField = facilitator.instanceFields.singleOrNull { it.type == core.modeEnumType } ?: failPatch("Could not locate unique ${core.modeEnumType} mode field on VoiceKeyboardFacilitator (${facilitator.type})")
        data class Guard(val clsType: String, val name: String, val params: List<String>, val insertIdx: Int, val skipIdx: Int, val curReg: Int, val startedReg: Int, val facReg: Int, val voiceReg: Int)
        fun scanGuard(clsType: String, method: Method): Guard? {
            if (!method.isConcreteInstance || method.returnType != "V" || method.parameterTypes.size != 3 || method.parameterTypes[2].toString() != TYPE_VIEW) return null
            val insns = method.insns.takeIf { it.size >= 10 } ?: return null; val codeAddrs = insns.buildCodeAddresses()
            for (i in 0 until insns.size - 6) {
                if (!insns[i].isInvokeStatic() || insns[i].methodRefIf(accessoryMode.type, params = emptyList(), returnType = core.modeEnumType) == null) continue
                val curReg = insns.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.let { (it as? OneRegisterInstruction)?.registerA } ?: continue
                var startedReg: Int? = null; var facReg: Int? = null; var voiceReg: Int? = null; var ifNeIdx: Int? = null; var ifEqIdx: Int? = null; var ifEqzIdx: Int? = null; var skipTargetIdx: Int? = null
                fun recordSkip(j: Int, onHit: (Int) -> Unit) { val t = insns.resolveBranchTargetIndex(codeAddrs, j) ?: return; if (skipTargetIdx == null || skipTargetIdx == t) { skipTargetIdx = t; onHit(j) } }
                for (j in (i + 2) until minOf(insns.size, i + 10)) when (val insn = insns[j]) {
                    is TwoRegisterInstruction -> when (insn.opcode) {
                        Opcode.IGET_OBJECT -> insn.fieldRefIf(Opcode.IGET_OBJECT, facilitator.type, core.modeEnumType, facilitatorModeField.name)?.let { startedReg = insn.registerA; facReg = insn.registerB }
                        Opcode.IF_NE -> if (startedReg != null && voiceReg != null && insn.comparesRegs(startedReg!!, voiceReg!!)) recordSkip(j) { ifNeIdx = it }
                        Opcode.IF_EQ -> if (voiceReg != null && insn.comparesRegs(curReg, voiceReg!!)) recordSkip(j) { ifEqIdx = it }
                        else -> Unit
                    }
                    is OneRegisterInstruction -> when (insn.opcode) {
                        Opcode.SGET_OBJECT -> insn.fieldRefIf(Opcode.SGET_OBJECT, core.modeEnumType, core.modeEnumType, core.voiceEnumField)?.let { voiceReg = insn.registerA }
                        Opcode.IF_EQZ -> if (insn.registerA == curReg) recordSkip(j) { ifEqzIdx = it }
                        else -> Unit
                    }
                }
                val sReg = startedReg ?: continue; val fReg = facReg ?: continue; val vReg = voiceReg ?: continue
                val insertIdx = maxOf(ifNeIdx ?: continue, ifEqIdx ?: continue, ifEqzIdx ?: continue) + 1; val targetIdx = skipTargetIdx ?: continue
                if (insertIdx >= targetIdx) continue; val body = insns.subList(insertIdx, targetIdx)
                if (body.any { it is TwoRegisterInstruction && it.registerB == fReg && it.fieldRefIf(Opcode.IPUT_OBJECT, facilitator.type, core.modeEnumType, facilitatorModeField.name) != null } && body.any { it.opcode == Opcode.RETURN_VOID }) {
                    return Guard(clsType, method.name, method.paramTypeList, insertIdx, targetIdx, curReg, sReg, fReg, vReg)
                }
            }
            return null
        }
        val m = dex.classesByFieldType(facilitator.type).flatMap { cls -> cls.methods.mapNotNull { scanGuard(cls.type, it) } }.let {
            it.singleOrNull() ?: failPatch("Expected exactly 1 VoiceKeyboardFacilitator widget-mode guard on ${facilitator.type}, found ${it.size}")
        }
        val mutableMethod = context.mutableClassDefBy(m.clsType).singleMethodOrFail("mutable ${m.clsType}->${m.name}") { it.matchesSig(m.name, m.params, "V") }
        val live = scanGuard(m.clsType, mutableMethod) ?: failPatch("Could not re-locate widget-mode guard on mutable ${m.clsType}->${m.name}")
        return NativeVoiceToolbarRamblerFixTargets(mutableMethod, live.insertIdx, live.skipIdx, live.curReg, live.startedReg, live.facReg, live.voiceReg, core.modeEnumType, core.ramblerEnumField, facilitator.type, facilitatorModeField.name)
    }

    fun resolveVoiceToolbarParityTargets(context: BytecodePatchContext): VoiceToolbarParityTargets? {
        val dex = dexIndex(context); val accessoryMode = dex.classWithDumpableTag(ACCESSORY_TAG) ?: return null
        val launchCandidates = dex.classesWithString("dispatching LAUNCH_VOICE_IME, data=%s [RD]").collectMethodPairs {
            it.matchesSig(params = listOf(TYPE_STRING, "Ljava/util/function/Consumer;"), returnType = "V", static = true) && it.containsString("dispatching LAUNCH_VOICE_IME, data=%s [RD]")
        }.ifEmpty { return null }
        val (launchClassDef, launchMethodDef) = launchCandidates.singleOrNull() ?: failPatch("Expected exactly 1 VoiceImeUtils.sendLaunchVoiceEventToInputBundle method, found ${launchCandidates.size}")
        val selectorCandidates = dex.classesWithString("pref_key_switch_to_muse").collectMethodPairs { it.matchesSig(params = listOf(TYPE_CONTEXT), returnType = "Z", static = true) && it.containsString("pref_key_switch_to_muse") }
        val (selectorClassDef, selectorMethodDef) = selectorCandidates.singleOrNull() ?: failPatch("Expected exactly 1 static Rambler selector method referencing pref_key_switch_to_muse, found ${selectorCandidates.size}")
        val abstractUiControllerDef = dex.classesWithString(ABSTRACT_UI_CONTROLLER_LOG_TAG).firstOrNull { cls -> cls.methods.any { it.name == "<clinit>" && it.containsString(ABSTRACT_UI_CONTROLLER_LOG_TAG) } }

        val mutableLaunchMethod = context.mutableMethod(launchClassDef.type, launchMethodDef)
        val launchInsns = mutableLaunchMethod.insns.takeIf { it.isNotEmpty() } ?: failPatch("Launch voice method ${launchClassDef.type}->${launchMethodDef.name} has no body")
        var constIdx = -1; var keyCodeReg = -1; var eventMoveIdx = -1; var eventReg = -1; var eventType: String? = null
        outer@ for (i in launchInsns.indices) {
            val insn = launchInsns[i]; if (insn.literalIntValue() != -10042 || insn !is OneRegisterInstruction) continue
            for (j in (i + 1) until minOf(launchInsns.size - 1, i + 4)) {
                val mRef = launchInsns[j].takeIf { it.isInvokeStatic() }?.methodRefIf(params = listOf("I", TYPE_OBJECT))?.takeIf { it.returnType.startsWith("L") }
                val moveRes = launchInsns.getOrNull(j + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
                if (mRef != null && moveRes != null) { constIdx = i; keyCodeReg = insn.registerA; eventMoveIdx = j + 1; eventReg = moveRes.registerA; eventType = mRef.returnType; break@outer }
            }
        }
        val resolvedEventType = eventType?.takeIf { constIdx >= 0 && eventMoveIdx >= 0 } ?: failPatch("Could not locate -10042 -> Event.create(I, Object) pattern in ${launchClassDef.type}->${launchMethodDef.name}")
        val agEventCandidates = dex.classesWithInt(-10217).flatMap { cls -> cls.methods.filter { it.matchesSig(params = listOf(resolvedEventType), returnType = "Z", static = false) && it.hasInstruction { i -> i.literalIntValue() == -10217 } } }
        val agInsns = (agEventCandidates.singleOrNull() ?: failPatch("Expected exactly 1 non-static ($resolvedEventType)Z -10217 handler for event source fingerprinting, found ${agEventCandidates.size}"))
            .insns.takeIf { it.isNotEmpty() } ?: failPatch("AgenticDictationExtension event handler has no body")
        var eventSourceTriple: Triple<String, String, String>? = null
        srcLoop@ for (i in agInsns.indices) {
            if (agInsns[i].literalIntValue() != -10217) continue
            for (j in (i + 1) until minOf(agInsns.size - 5, i + 30)) {
                val iget = agInsns[j] as? TwoRegisterInstruction ?: continue; val fRef = iget.fieldRefIf(Opcode.IGET_OBJECT, resolvedEventType, TYPE_OBJECT) ?: continue
                val next1 = agInsns.getOrNull(j + 1) as? OneRegisterInstruction ?: continue; val sRef = next1.fieldRefIf(Opcode.SGET_OBJECT, type = TYPE_OBJECT) ?: continue
                if (agInsns.getOrNull(j + 2)?.let { it.opcode == Opcode.IF_EQ && it.comparesRegs(iget.registerA, next1.registerA) } == true) {
                    eventSourceTriple = Triple(fRef.name, descriptorToJavaName(sRef.definingClass), sRef.name); break@srcLoop
                }
            }
        }
        val (eventSourceField, accessPointSourceClass, accessPointSourceField) = eventSourceTriple ?: failPatch("Could not locate event source Object field / access-point marker on $resolvedEventType in -10217 handler")

        val core = resolveAccessoryModeCore(dex.byType::get, accessoryMode)
        val endModeMethod = accessoryMode.findMethodOrFail("AccessoryInputModeNotification.notifyEndMode") { it.isStatic && it.returnType == "V" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString().startsWith("[L") && it.containsString(ACCESSORY_END_MODE_LOG) }
        val getNotificationMethod = accessoryMode.findMethodOrFail("static current-instance getter") { it.matchesSig(params = emptyList(), returnType = accessoryMode.type, static = true) }
        val modesListField = accessoryMode.instanceFields.singleOrNull() ?: failPatch("Expected single mode-stack instance field on ${accessoryMode.type}, found ${accessoryMode.instanceFields.count()}")
        fun Method.modeEnumFields() = buildSet { insns.forEach { it.fieldRefIf(Opcode.SGET_OBJECT, core.modeEnumType, core.modeEnumType)?.let { f -> add(f.name) } } }
        val isRamblerMethod = accessoryMode.findMethodOrFail("isRamblerMode()") { it.matchesSig(params = emptyList(), returnType = "Z", static = true) && it.modeEnumFields() == setOf(core.ramblerEnumField) }
        fun modeTrigger(expectedField: String, calleeName: String, label: String) = accessoryMode.findMethodOrFail("$label()") { m ->
            m.matchesSig(params = emptyList(), returnType = "V", static = true) && m.modeEnumFields() == setOf(expectedField) && m.hasInstruction { it.isInvokeStatic() && it.methodRefIf(accessoryMode.type, calleeName) != null }
        }
        val endRamblerMethod = modeTrigger(core.ramblerEnumField, endModeMethod.name, "endRamblerMode")
        val openVoiceMethod = modeTrigger(core.voiceEnumField, core.startModeMethod.name, "startVoiceMode")

        var widgetIdleMethod: MutableMethod? = null; var widgetBaseControllerType: String? = null; var widgetBaseStateField: String? = null; var widgetBaseStateType: String? = null
        abstractUiControllerDef?.let { baseUiDef ->
            val stateFields = baseUiDef.instanceFields.filter { f -> dex.enumField(f.type, "IDLING") != null }
            val stateField = stateFields.singleOrNull() ?: failPatch("Could not locate unique IDLING state enum field on AbstractRamblerUiController (${baseUiDef.type}), found ${stateFields.size}")
            val idlingEnumField = dex.enumField(stateField.type, "IDLING") ?: failPatch("Could not locate IDLING field on ${stateField.type}")
            val baseIdleMethod = baseUiDef.methods.singleOrNull { m ->
                m.matchesSig(params = emptyList(), returnType = "V", static = false, abstract = false) &&
                    m.hasInstruction { it.fieldRefIf(Opcode.SGET_OBJECT, stateField.type, name = idlingEnumField) != null } &&
                    m.hasInstruction { it.fieldRefIf(Opcode.IPUT_OBJECT, baseUiDef.type, name = stateField.name) != null }
            }
            if (baseIdleMethod != null) {
                val widgetMatches = dex.classesBySuperclass(baseUiDef.type).collectMethodPairs { m ->
                    m.matchesSig(baseIdleMethod.name, emptyList(), "V", static = false, abstract = false) && m.containsString("layout") && m.hasInstruction { it.isInvokeSuper() && it.methodRefIf(baseUiDef.type, baseIdleMethod.name) != null }
                }
                if (widgetMatches.size > 1) failPatch("Expected at most 1 non-AL widget Rambler idle controller subclassing ${baseUiDef.type}, found ${widgetMatches.size}")
                widgetMatches.singleOrNull()?.let { (wCls, wMethod) -> widgetIdleMethod = context.mutableMethod(wCls.type, wMethod); widgetBaseControllerType = baseUiDef.type; widgetBaseStateField = stateField.name; widgetBaseStateType = stateField.type }
            }
        }
        return VoiceToolbarParityTargets(
            mutableLaunchMethod, constIdx, keyCodeReg, eventMoveIdx, eventReg, descriptorToJavaName(selectorClassDef.type), selectorMethodDef.name,
            eventSourceField, accessPointSourceClass, accessPointSourceField, widgetIdleMethod, widgetBaseControllerType, widgetBaseStateField, widgetBaseStateType,
            descriptorToJavaName(accessoryMode.type), getNotificationMethod.name, modesListField.name, isRamblerMethod.name, endRamblerMethod.name,
            openVoiceMethod.name, descriptorToJavaName(core.modeEnumType), core.voiceEnumField,
        )
    }

    fun resolveUndoExtensionTargets(context: BytecodePatchContext): UndoExtensionTargets? {
        val dex = dexIndex(context)
        val softKeyboardClass = dex.byType[TYPE_SOFT_KEYBOARD_VIEW]?.let { context.mutableClassDefBy(it.type) } ?: return null
        val undoExtDef = dex.classesWithString("com/google/android/libraries/inputmethod/undo/UndoExtension").singleOrNull() ?: return null
        val undoStackDef = dex.classesWithString("com/google/android/libraries/inputmethod/undo/UndoStack").firstOrNull { it.type != undoExtDef.type } ?: return null
        val undoRangeDef = dex.classesWithString("UndoRange(olderChunks=").singleOrNull { it.methods.any { m -> m.name == "toString" && m.parameterTypes.isEmpty() && m.containsString("UndoRange(olderChunks=") } } ?: return null
        val undoStackField = undoExtDef.instanceFields.singleOrNull { it.type == undoStackDef.type } ?: return null
        val undoSuspendedField = undoExtDef.instanceFields.singleOrNull { it.type == "Z" } ?: return null
        val undoStepMethod = undoExtDef.methods.singleOrNull { m -> m.matchesSig(params = listOf("I"), returnType = "V", static = false) && m.hasInstruction { it.opcode == Opcode.ADD_INT || it.opcode == Opcode.ADD_INT_2ADDR } && !m.hasInstruction { it.methodRefOrNull?.name == "hasPrevious" } } ?: return null
        val undoStackGetRangeMethod = undoStackDef.methods.singleOrNull { m -> m.matchesSig(params = emptyList(), returnType = undoRangeDef.type, static = false) && !m.hasInstruction { it.methodRefOrNull?.name == "clear" } } ?: return null
        val toStringInsns = undoRangeDef.methods.singleOrNull { it.matchesSig("toString", emptyList()) }?.insns ?: return null
        var lastStr: String? = null; var olderField: String? = null; var newerField: String? = null; var currentIdField: String? = null
        for (insn in toStringInsns) when (insn.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> lastStr = insn.stringRefOrNull
            Opcode.IGET -> insn.fieldRefIf(Opcode.IGET, undoRangeDef.type, "I")?.name?.let { fName ->
                when (lastStr) { "UndoRange(olderChunks=" -> if (olderField == null) olderField = fName; ", newerChunks=" -> if (newerField == null) newerField = fName; ", currentChunkId=" -> if (currentIdField == null) currentIdField = fName }
            }
            else -> Unit
        }
        if (olderField == null || newerField == null || currentIdField == null) return null
        val mutableUndoExt = context.mutableClassDefBy(undoExtDef.type)
        val undoCtor = mutableUndoExt.methods.singleOrNull { it.name == "<init>" && it.implementation != null } ?: return null
        return UndoExtensionTargets(mutableUndoExt, undoCtor, descriptorToJavaName(undoExtDef.type), undoStackField.name, undoSuspendedField.name, undoStepMethod.name, undoStackGetRangeMethod.name, olderField, newerField, currentIdField, softKeyboardClass)
    }

    fun resolveBluetoothAudioTargets(context: BytecodePatchContext): BluetoothAudioTargets {
        val dex = dexIndex(context)
        val micStreamClassType = dex.classesBySuperclass("Ljava/io/InputStream;").firstOrNull { cls ->
            cls.instanceFields.any { it.type == "Landroid/media/AudioRecord;" } && cls.methods.firstOrNull { it.matchesSig("<init>", emptyList(), "V") }?.let { ctor ->
                ctor.implementation != null && (ctor.containsString("couldn't start recording") || cls.methods.any { it.containsString("MicrophoneInputStream") }) &&
                    ctor.insns.firstOrNull { it.methodRefIf("Landroid/media/AudioRecord;", "startRecording", emptyList(), "V") != null }?.invokeArgRegister(0) != null
            } == true
        }?.type
        var btFlagOwnerType: String? = null; var btFlagFieldName: String? = null
        for (cls in dex.classesWithString("enable_use_bluetooth_setting")) {
            val insns = cls.methods.firstOrNull { it.name == "<clinit>" }?.insns.orEmpty(); val idx = insns.indexOfFirst { it.stringRefOrNull == "enable_use_bluetooth_setting" }
            if (idx >= 0) ((idx + 1) until minOf(insns.size, idx + 8)).firstNotNullOfOrNull { insns[it].fieldRefIf(Opcode.SPUT_OBJECT, cls.type)?.name }?.let { btFlagOwnerType = cls.type; btFlagFieldName = it }
            if (btFlagOwnerType != null) break
        }
        fun isClearCommCall(insn: Instruction): Boolean {
            val ref = insn.methodRefOrNull ?: return false
            val direct = insn.methodRefIf(AUDIO_MANAGER_TYPE, "clearCommunicationDevice", emptyList(), "V") != null
            val outline = insn.isInvokeStatic() && ref.returnType == "V" && ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString() == AUDIO_MANAGER_TYPE &&
                ("ExternalSyntheticApiModelOutline" in ref.definingClass || dex.byType[ref.definingClass]?.methods?.any { m -> m.matchesSig(ref.name, listOf(AUDIO_MANAGER_TYPE)) && m.hasMethodCall(AUDIO_MANAGER_TYPE, "clearCommunicationDevice") } == true)
            return (direct || outline) && insn.invokeArgRegister(0) != null
        }
        var focusHandlerClassType: String? = null; var focusReqMethodName: String? = null; var focusRelMethodName: String? = null
        for (cls in dex.classesWithString("com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler")) {
            if (cls.instanceFields.none { it.type == AUDIO_MANAGER_TYPE }) continue; focusHandlerClassType = cls.type
            for (method in cls.methods) {
                if (focusReqMethodName == null && method.matchesSig(params = listOf(TYPE_RUNNABLE), returnType = "Z", static = false) && method.containsString("Current device is not the desired bluetooth device. Setting it now.")) focusReqMethodName = method.name
                else if (focusRelMethodName == null && method.matchesSig(params = emptyList(), returnType = "V", static = false) && method.containsString("Clearing communication device.")) {
                    val insns = method.insns; val mIdx = insns.indexOfFirst { it.stringRefOrNull == "Clearing communication device." }
                    if (mIdx >= 0 && ((mIdx + 1) until minOf(insns.size, mIdx + 12)).any { isClearCommCall(insns[it]) }) focusRelMethodName = method.name
                }
            }
            break
        }
        val voiceUtilsHit = if (btFlagOwnerType != null && btFlagFieldName != null) {
            dex.classesWithString("com/google/android/libraries/inputmethod/voice/utils/VoiceInputUtils").firstNotNullOfOrNull { cls ->
                val target = cls.methods.firstOrNull { m -> m.matchesSig(params = listOf(TYPE_CONTEXT), returnType = "Z", static = true) && m.hasInstruction { it.fieldRefOrNull?.let { f -> f.definingClass == btFlagOwnerType && f.name == btFlagFieldName } == true } } ?: return@firstNotNullOfOrNull null
                context.mutableClassDefBy(cls.type).let { mut -> mut to mut.methods.firstOrNull { it.matchesSig(target.name, listOf(TYPE_CONTEXT), "Z", static = true) } }
            }
        } else null
        var micStreamStartIdx = -1; var micStreamRecReg = -1
        val micCtor = micStreamClassType?.let { context.mutableClassDefBy(it).methods.firstOrNull { m -> m.matchesSig("<init>", emptyList(), "V") } }
        micCtor?.insns?.let { insns -> val startIdx = insns.indexOfFirst { it.methodRefIf("Landroid/media/AudioRecord;", "startRecording", emptyList(), "V") != null }; if (startIdx >= 0) insns[startIdx].invokeArgRegister(0)?.let { micStreamStartIdx = startIdx; micStreamRecReg = it } }
        val focusClass = focusHandlerClassType?.let(context::mutableClassDefBy)
        var focusReqTimeoutIdx = -1; var focusReqTimeoutReg = -1
        val focusReqMethod = focusReqMethodName?.let { name -> focusClass?.methods?.firstOrNull { it.matchesSig(name, listOf(TYPE_RUNNABLE), "Z", static = false) } }
        focusReqMethod?.insns?.let { insns ->
            val mIdx = insns.indexOfFirst { it.stringRefOrNull == "Current device is not the desired bluetooth device. Setting it now." }
            if (mIdx >= 0) reqLoop@ for (i in (mIdx + 1) until minOf(insns.size, mIdx + 35)) {
                if (insns[i].methodRefIf("Landroid/os/Handler;", "postDelayed", listOf(TYPE_RUNNABLE, "J")) == null) continue
                val delayArgReg = insns[i].invokeArgRegister(2)
                for (back in (i - 1) downTo maxOf(mIdx, i - 8)) {
                    val regA = (insns[back] as? OneRegisterInstruction)?.registerA
                    if (insns[back].opcode in setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE) && insns[back].literalLongValue() == 2000L && regA != null && (delayArgReg == null || delayArgReg == regA)) { focusReqTimeoutIdx = back; focusReqTimeoutReg = regA; break@reqLoop }
                }
            }
        }
        var focusRelClearIdx = -1; var focusRelAmReg = -1
        val focusRelMethod = focusRelMethodName?.let { name -> focusClass?.methods?.firstOrNull { it.matchesSig(name, emptyList(), "V", static = false) } }
        focusRelMethod?.insns?.let { insns ->
            val mIdx = insns.indexOfFirst { it.stringRefOrNull == "Clearing communication device." }
            if (mIdx >= 0) ((mIdx + 1) until minOf(insns.size, mIdx + 12)).firstOrNull { isClearCommCall(insns[it]) }?.let { idx -> focusRelClearIdx = idx; focusRelAmReg = insns[idx].invokeArgRegister(0)!! }
        }
        return BluetoothAudioTargets(micCtor, micStreamStartIdx, micStreamRecReg, voiceUtilsHit?.first, voiceUtilsHit?.second, focusClass, focusReqMethod, focusReqTimeoutIdx, focusReqTimeoutReg, focusRelMethod, focusRelClearIdx, focusRelAmReg)
    }

    fun resolvePerAppAutocorrectTargets(context: BytecodePatchContext): PerAppAutocorrectTargets? {
        val latinImeDef = dexIndex(context).byType[LATIN_IME_TYPE] ?: return null
        var targetName: String? = null; var targetParams: List<String>? = null
        latinImeDef.methods.firstOrNull { it.containsString("updateEnableInlineSuggestionsOnDecoderSideFlags") }?.let { builder ->
            var seenAnchor = false
            for (insn in builder.insns) {
                if (insn.stringRefOrNull == "updateEnableInlineSuggestionsOnDecoderSideFlags") { seenAnchor = true; continue }; if (!seenAnchor) continue
                val mRef = insn.methodRefIf(LATIN_IME_TYPE, returnType = "Z") ?: continue; val params = mRef.parameterTypes.map { it.toString() }
                if (params.size == 2 && params[0] == TYPE_EDITOR_INFO && params[1].startsWith("L")) { targetName = mRef.name; targetParams = params; break }
            }
        }
        if (targetName == null || targetParams == null) {
            latinImeDef.methods.filter { m -> val p = m.paramTypeList; !m.isStatic && m.returnType == "Z" && p.size == 2 && p[0] == TYPE_EDITOR_INFO && p[1].startsWith("L") && m.hasInstruction { it.methodRefIf(params = listOf("I", "Z"), returnType = "Z") != null } }
                .firstOrNull { cand -> val cp = cand.paramTypeList; latinImeDef.methods.any { it.matchesSig(params = listOf(TYPE_EDITOR_INFO), returnType = "Z") && it.hasInstruction { insn -> insn.methodRefIf(LATIN_IME_TYPE, cand.name, cp) != null } } }
                ?.let { targetName = it.name; targetParams = it.paramTypeList }
        }
        val rName = targetName ?: return null; val rParams = targetParams ?: return null
        val mutableClass = context.mutableClassDefBy(LATIN_IME_TYPE)
        val mutableMethod = mutableClass.methods.firstOrNull { it.matchesSig(rName, rParams, "Z", static = false) } ?: return null
        return PerAppAutocorrectTargets(mutableClass, mutableMethod)
    }

    fun resolveOfflineVoiceTargets(context: BytecodePatchContext): OfflineVoiceTargets = resolveOfflineVoiceTargetsImpl(dexIndex(context), context::mutableClassDefBy)
    fun resolveOfflineVoiceTargets(forEachClass: ((ClassDef) -> Unit) -> Unit, mutableClassDefBy: (String) -> MutableClass): OfflineVoiceTargets =
        resolveOfflineVoiceTargetsImpl(buildDexScanIndex(forEachClass), mutableClassDefBy)

    private fun resolveOfflineVoiceTargetsImpl(dex: DexScanIndex, mutableClassDefBy: (String) -> MutableClass): OfflineVoiceTargets {
        val voiceSettingsType = "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;"; val twoStatePrefType = "Landroidx/preference/TwoStatePreference;"
        val selectorPrefType = "Lcom/android/settingslib/widget/SelectorWithWidgetPreference;"; val customSelectorType = "Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;"
        val viewOnClickListenerType = "Landroid/view/View\$OnClickListener;"
        val voiceSettingsDef = dex.byType[voiceSettingsType]
        val voiceInitDef = voiceSettingsDef?.methods?.firstOrNull { m ->
            m.matchesSig(params = emptyList(), returnType = "V", static = false) && m.hasInstruction { it.fieldRefOrNull?.definingClass == selectorPrefType } &&
                m.hasInstruction { it.methodRefIf(selectorPrefType, returnType = "V") != null || it.methodRefIf(customSelectorType, returnType = "V") != null }
        }
        val voiceInitMutable = voiceInitDef?.let { def -> mutableClassDefBy(voiceSettingsType).methods.firstOrNull { it.matchesSig(def.name, emptyList(), "V", static = false) } }
        var prefFragFindPreferenceMethod = "d"; var cur: ClassDef? = voiceSettingsDef; val seen = HashSet<String>()
        while (cur != null && seen.add(cur.type)) {
            cur.methods.firstOrNull { it.matchesSig(params = listOf(TYPE_CHAR_SEQUENCE), returnType = ANDROIDX_PREFERENCE_TYPE, static = false) }?.let { prefFragFindPreferenceMethod = it.name; break }
            cur = cur.superclass?.let(dex.byType::get)
        }
        val voiceInitInsns = voiceInitDef?.insns.orEmpty()
        fun findPrefVoid1Call(owners: Set<String>, paramType: String) = voiceInitInsns.firstNotNullOfOrNull { insn ->
            insn.methodRefOrNull?.takeIf { it.definingClass in owners && it.returnType == "V" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == paramType }?.name
        }
        val selectorAndCustom = setOf(selectorPrefType, customSelectorType)
        val prefSetSummaryMethod = findPrefVoid1Call(selectorAndCustom + ANDROIDX_PREFERENCE_TYPE + twoStatePrefType, TYPE_CHAR_SEQUENCE) ?: "n"
        val prefSetEnabledMethod = dex.byType[customSelectorType]?.methods?.firstOrNull { it.matchesSig(params = listOf("Z"), returnType = "V", static = false) }?.name ?: "L"
        val prefFragmentField = voiceInitInsns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IPUT_OBJECT, ANDROIDX_PREFERENCE_TYPE, TYPE_STRING)?.name } ?: "t"
        val selectorListenerField = voiceInitInsns.firstNotNullOfOrNull { insn ->
            val f = insn.fieldRefIf(Opcode.IPUT_OBJECT, selectorPrefType)?.takeIf { it.type != viewOnClickListenerType } ?: return@firstNotNullOfOrNull null
            val single = dex.byType[f.type]?.takeIf { AccessFlags.INTERFACE.isSet(it.accessFlags) }?.methods?.singleOrNull() ?: return@firstNotNullOfOrNull null
            if (single.parameterTypes.isEmpty() && single.returnType == "V") f.name else null
        } ?: "c"
        val selectorExtraClickMethod = findPrefVoid1Call(selectorAndCustom, viewOnClickListenerType) ?: "an"
        val twoStateSetCheckedMethod = findPrefVoid1Call(selectorAndCustom + twoStatePrefType, "Z") ?: "k"

        var eventType: String? = null; var eventKeyDataField = "b"; var keyDataCodeField = "c"; var voiceEventOwnerDef: ClassDef? = null; var voiceEventMethodDef: Method? = null; var bestScore = Int.MIN_VALUE
        fun resolveVoiceKeyDataArrayField(evClass: ClassDef, pType: String, insns: List<Instruction>): Field? {
            val resolved = insns.mapNotNull { (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, pType)?.takeIf { r -> r.type.startsWith("[L") } }.mapNotNull { ref -> evClass.instanceFields.firstOrNull { it.name == ref.name && it.type == ref.type } }
            return resolved.firstOrNull { it.type == "[Lcom/google/android/libraries/inputmethod/metadata/KeyData;" }
                ?: resolved.firstOrNull { f -> val elem = f.type.substring(1); insns.any { (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET, elem, "I") != null } } ?: resolved.firstOrNull()
        }
        for (cls in dex.classesWithInt(-10042)) for (m in cls.methods) {
            if (m.isStatic || m.returnType != "Z" || m.parameterTypes.size != 1) continue
            val insns = m.insns; if (insns.none { it.literalIntValue() == -10042 } || insns.none { it.literalIntValue() == -10043 }) continue
            val pType = m.parameterTypes[0].toString(); val evClass = dex.byType[pType] ?: continue; val arrField = resolveVoiceKeyDataArrayField(evClass, pType, insns) ?: continue
            val elemType = arrField.type.substring(1); val insnCodeField = insns.firstNotNullOfOrNull { (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET, elemType, "I")?.name }
            val resolvedCodeField = insnCodeField ?: dex.byType[elemType]?.instanceFields?.firstOrNull { it.type == "I" }?.name
            var score = if (insnCodeField != null) 10 else 0
            if (cls.containsClassString("VoiceInputHandler") || cls.containsClassString("VoiceInputManagerWrapper")) score += 50
            if (arrField.type == "[Lcom/google/android/libraries/inputmethod/metadata/KeyData;") score += 20
            if (voiceEventMethodDef == null || score > bestScore) { bestScore = score; eventKeyDataField = arrField.name; if (resolvedCodeField != null) keyDataCodeField = resolvedCodeField; eventType = pType; voiceEventOwnerDef = cls; voiceEventMethodDef = m }
        }
        fun toMutableEventMethod(owner: ClassDef?, def: Method?): MutableMethod? =
            if (owner != null && def != null && eventType != null) mutableClassDefBy(owner.type).methods.firstOrNull { it.matchesSig(def.name, listOf(eventType!!), "Z", static = false) } else null
        val voiceInputEventMethod = toMutableEventMethod(voiceEventOwnerDef, voiceEventMethodDef)
        var agenticOwnerDef: ClassDef? = null; var agenticMethodDef: Method? = null; var ngaOwnerDef: ClassDef? = null; var ngaMethodDef: Method? = null; var voiceImeExtOwnerDef: ClassDef? = null; var voiceImeExtMethodDef: Method? = null
        eventType?.let { resolvedEv ->
            agLoop@ for (cls in dex.classesWithInt(-10217)) {
                cls.methods.firstOrNull { it.matchesSig(params = listOf(resolvedEv), returnType = "Z", static = false) && it.hasInstruction { insn -> insn.literalIntValue() == -10217 } }?.let { agenticOwnerDef = cls; agenticMethodDef = it; break@agLoop }
            }
            for (cls in dex.classesWithInt(-10042)) for (m in cls.methods) {
                if (!m.matchesSig(params = listOf(resolvedEv), returnType = "Z", static = false) || m.insns.none { it.literalIntValue() == -10042 }) continue
                val isNga = cls.containsAnyClassString { "NgaVoiceInputHandlerSwitcher" in it } || m.hasInstruction { it.stringRefOrNull?.contains("NgaVoiceInputHandlerSwitcher") == true }
                if (ngaMethodDef == null && isNga) { ngaOwnerDef = cls; ngaMethodDef = m }
                if (voiceImeExtMethodDef == null && !isNga && (cls.containsAnyClassString { "VoiceImeExtension" in it } || m.hasInstruction { it.stringRefOrNull?.let { s -> "VoiceImeExtension" in s || "LAUNCH_VOICE_IME" in s } == true })) { voiceImeExtOwnerDef = cls; voiceImeExtMethodDef = m }
            }
        }
        val agenticEventMethod = toMutableEventMethod(agenticOwnerDef, agenticMethodDef); val ngaVoiceEventMethod = toMutableEventMethod(ngaOwnerDef, ngaMethodDef); val voiceImeExtensionEventMethod = toMutableEventMethod(voiceImeExtOwnerDef, voiceImeExtMethodDef)

        val latinImeDef = dex.byType[LATIN_IME_TYPE]; var latinCommitMethodDef: Method? = null; var resultListField = "b"; var tokenTextField = "c"; var tokenFinalField = "d"; var tokenPartialField = "e"
        if (latinImeDef != null) {
            latinCommitMethodDef = latinImeDef.methods.firstOrNull { m ->
                !m.isStatic && m.returnType == "V" && m.parameterTypes.size == 3 && m.parameterTypes[2].toString() == TYPE_STRING &&
                    m.hasInstruction { it.methodRefIf("Ljava/lang/StringBuilder;", "toString", returnType = TYPE_STRING) != null } &&
                    dex.byType[m.parameterTypes[0].toString()]?.instanceFields?.any { f -> dex.byType[f.type]?.let { "Ljava/util/List;" in it.interfaces } == true } == true
            }
            latinCommitMethodDef?.let { commitDef ->
                dex.byType[commitDef.parameterTypes[0].toString()]?.instanceFields?.firstOrNull { f -> dex.byType[f.type]?.let { "Ljava/util/List;" in it.interfaces } == true }?.let { resultListField = it.name }
                val insns = commitDef.insns; val strGet = insns.firstNotNullOfOrNull { it.fieldRefIf(Opcode.IGET_OBJECT, type = TYPE_STRING) }
                if (strGet != null) {
                    tokenTextField = strGet.name; val tokType = strGet.definingClass; val tokDef = dex.byType[tokType]
                    fun resolvePredBoolField(range: IntRange): String? {
                        for (idx in range) {
                            val predDef = insns.getOrNull(idx)?.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.typeRefOrNull?.let(dex.byType::get) ?: continue
                            predDef.methods.firstNotNullOfOrNull { pm -> if (pm.isStatic || pm.returnType != "Z" || pm.parameterTypes.size != 1) null else pm.insns.firstNotNullOfOrNull { (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_BOOLEAN, tokType, "Z")?.name } }?.let { return it }
                        }
                        return null
                    }
                    val toStringIdx = insns.indexOfFirst { it.methodRefIf("Ljava/lang/StringBuilder;", "toString", returnType = TYPE_STRING) != null }
                    if (toStringIdx >= 0) { resolvePredBoolField(0 until toStringIdx)?.let { tokenPartialField = it }; resolvePredBoolField((toStringIdx + 1)..insns.lastIndex)?.let { tokenFinalField = it } }
                    if (tokenFinalField == "d") tokDef?.instanceFields?.firstOrNull { it.type == "Z" && it.name == "d" }?.let { tokenFinalField = it.name }
                    if (tokenPartialField == "e") tokDef?.instanceFields?.firstOrNull { it.type == "Z" && it.name == "e" }?.let { tokenPartialField = it.name }
                }
            }
        }
        val latinMutableClass = latinCommitMethodDef?.let { mutableClassDefBy(LATIN_IME_TYPE) }
        val latinVoiceCommitMethod = latinCommitMethodDef?.let { def -> latinMutableClass?.methods?.firstOrNull { it.matchesSig(def.name, def.paramTypeList, "V", static = false) } }

        val voiceIconLogTag = "com/google/android/apps/inputmethod/latin/voiceicon/VoiceIconAccessPointProviderModule"
        val voiceIconModuleDef = dex.classesWithString(voiceIconLogTag).firstOrNull { cls -> cls.containsClassString(voiceIconLogTag) && cls.methods.any { it.matchesSig(params = listOf("I"), returnType = "V", static = false) } }
        val updateCandidates = voiceIconModuleDef?.methods?.filter { it.matchesSig(params = listOf("I"), returnType = "V", static = false) }.orEmpty()
        fun Instruction.isNotifyApInvoke() = isInvokeStatic() && methodRefOrNull?.let { r -> r.returnType == "V" && r.parameterTypes.size == 3 && r.parameterTypes[0].toString().startsWith("L") && r.parameterTypes[1].toString() == "Z" && r.parameterTypes[2].toString() == "[I" } == true
        val voiceIconUpdateDef = updateCandidates.singleOrNull() ?: updateCandidates.firstOrNull { it.hasInstruction(Instruction::isNotifyApInvoke) }
        val voiceIconMutable = voiceIconModuleDef?.let { mutableClassDefBy(it.type) }
        val voiceIconUpdateMethod = voiceIconUpdateDef?.let { def -> voiceIconMutable?.methods?.firstOrNull { it.matchesSig(def.name, listOf("I"), "V", static = false) } }
        val updateInsns = voiceIconUpdateMethod?.insns.orEmpty()
        val addApCallIdx = updateInsns.indexOfFirst { insn ->
            insn.isNotifyApInvoke() && insn.methodRefOrNull?.definingClass?.let(dex.byType::get)?.let { o -> o.containsClassString("AddAccessPointNotification.notifyInternal->NotificationCenter.notify") || o.methods.any { it.containsString("AddAccessPointNotification") } } != false
        }.takeIf { it >= 0 } ?: updateInsns.indexOfFirst(Instruction::isNotifyApInvoke)

        var voiceIconUpdateIfEqzIndex = -1; var voiceIconUpdateDefReg = -1; var voiceIconDescriptorType = "Lmtr;"
        if (addApCallIdx >= 0) {
            val arg0Reg = updateInsns[addApCallIdx].invokeArgRegister(0); val descType = updateInsns[addApCallIdx].methodRefOrNull?.parameterTypes?.getOrNull(0)?.toString()
            if (arg0Reg != null && descType != null) (addApCallIdx - 1 downTo 0).firstOrNull { updateInsns[it].opcode == Opcode.IF_EQZ && (updateInsns[it] as? OneRegisterInstruction)?.registerA == arg0Reg }
                ?.let { voiceIconUpdateIfEqzIndex = it; voiceIconUpdateDefReg = arg0Reg; voiceIconDescriptorType = descType }
        }
        val voiceIconRefreshMethodName = if (voiceIconModuleDef != null && voiceIconUpdateDef != null) {
            voiceIconModuleDef.methods.firstOrNull { m -> m.matchesSig(params = emptyList(), returnType = "V", static = false) && m.hasInstruction { it.methodRefIf(voiceIconModuleDef.type, voiceIconUpdateDef.name, listOf("I"), "V") != null } }?.name ?: "a"
        } else "a"
        val voiceIconContextFieldName = voiceIconModuleDef?.instanceFields?.singleOrNull { it.type == TYPE_CONTEXT }?.name ?: "b"
        val voiceIconStateFieldName = voiceIconModuleDef?.instanceFields?.singleOrNull { it.type == "I" }?.name ?: "d"
        val buildCallRef = updateInsns.firstNotNullOfOrNull { if (it.isInvokeVirtual()) it.methodRefIf(params = emptyList(), returnType = voiceIconDescriptorType) else null }
        val descriptorDef = dex.byType[voiceIconDescriptorType]
        val apBuilderType = buildCallRef?.definingClass ?: descriptorDef?.methods?.firstNotNullOfOrNull { m ->
            if (!m.isStatic && m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && dex.byType[m.returnType]?.methods?.any { it.matchesSig(params = emptyList(), returnType = voiceIconDescriptorType, static = false) } == true) m.returnType else null
        } ?: "Lmtm;"
        val apBuilderDef = dex.byType[apBuilderType]
        val apBuilderBuildMethod = buildCallRef?.name ?: apBuilderDef?.methods?.firstOrNull { it.matchesSig(params = emptyList(), returnType = voiceIconDescriptorType, static = false) }?.name ?: "a"
        val apToBuilderMethodName = descriptorDef?.methods?.singleOrNull { it.matchesSig(params = emptyList(), returnType = apBuilderType, static = false) }?.name ?: "d"

        fun findBuilderIntCall(params: List<String>, matchLit: (Int) -> Boolean): String? {
            for (i in updateInsns.indices) {
                val lit = updateInsns[i].literalIntValue() ?: continue; if (!matchLit(lit)) continue
                val constReg = (updateInsns[i] as? OneRegisterInstruction)?.registerA ?: continue
                for (j in (i + 1)..minOf(updateInsns.lastIndex, i + 6)) {
                    val insn = updateInsns[j]; if (insn.isInvokeVirtual()) insn.methodRefIf(apBuilderType, params = params, returnType = "V")?.takeIf { insn.invokeArgRegister(1) == constReg }?.let { return it.name }
                    if (insn.writesRegister(constReg)) break
                }
            }
            return null
        }
        val apBuilderIconResMethodName = findBuilderIntCall(listOf("I")) { it == 0x7f0805ec } ?: findBuilderIntCall(listOf("I")) { (it and -0x10000) == 0x7f080000 }
            ?: apBuilderDef?.methods?.firstOrNull { m -> m.matchesSig(params = listOf("I"), returnType = "V", static = false) && m.hasInstruction { it.opcode == Opcode.OR_INT_LIT8 && it.literalIntValue() == 0x1 } }?.name ?: "i"
        val apBuilderPressKeyMethodName = findBuilderIntCall(listOf("I", TYPE_OBJECT)) { it == -10042 } ?: apBuilderDef?.methods?.singleOrNull { it.matchesSig(params = listOf("I", TYPE_OBJECT), returnType = "V", static = false) }?.name ?: "p"
        val apDescriptorClass = if (voiceIconDescriptorType.startsWith("L") && voiceIconDescriptorType.endsWith(";")) descriptorToJavaName(voiceIconDescriptorType) else "mtr"
        val apBuilderClass = if (apBuilderType.startsWith("L") && apBuilderType.endsWith(";")) descriptorToJavaName(apBuilderType) else "mtm"
        var apBuilderActionsField = "a"; var apActionEnumClass = "qae"
        apBuilderDef?.methods?.firstOrNull { m ->
            !m.isStatic && m.returnType == "V" && m.paramTypeList.size == 1 && m.paramTypeList[0].startsWith("L") && m.hasInstruction { (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, apBuilderType) != null } &&
                m.hasInstruction { val fRef = (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, m.paramTypeList[0]); fRef != null && dex.byType[fRef.type]?.superclass == TYPE_ENUM }
        }?.let { addAction ->
            val actionParam = addAction.paramTypeList[0]
            addAction.insns.firstNotNullOfOrNull { (it as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, apBuilderType)?.name }?.let { apBuilderActionsField = it }
            addAction.insns.firstNotNullOfOrNull { insn -> (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_OBJECT, actionParam)?.takeIf { dex.byType[it.type]?.superclass == TYPE_ENUM }?.type }?.let { apActionEnumClass = descriptorToJavaName(it) }
        }
        var voiceImeUtilsGetSessionParamsMethod: MutableMethod? = null
        var sessionParamsPrimaryLangField = "b"; var sessionParamsSecondaryLangsField = "c"; var sessionParamsJetsonField = "n"
        var sessionParamsBuilderClass = "ktg"; var sessionParamsBuilderPrimaryField = "a"; var sessionParamsBuilderSecondaryField = "b"; var sessionParamsBuilderBuildMethod = "a"
        var languageTagClass = "sfc"; var languageTagFactoryMethod = "f"
        val voiceImeMatch = dex.classesWithString("com/google/android/apps/inputmethod/libs/voiceime/VoiceImeUtils")
            .firstNotNullOfOrNull { cls ->
                val m = cls.methods.firstOrNull { m ->
                    !m.isStatic && m.paramTypeList == listOf(TYPE_EDITOR_INFO, TYPE_OBJECT) && m.returnType.startsWith("L") &&
                        m.hasInstruction { it.stringRefOrNull?.contains("Unrecognized OnDeviceFallbackReason") == true }
                }
                if (m != null) cls to m else null
            }
        val voiceImeUtilsDef = voiceImeMatch?.first
        val getSessionParamsDef = voiceImeMatch?.second
        if (voiceImeUtilsDef != null && getSessionParamsDef != null) {
            val paramsType = getSessionParamsDef.returnType
            val paramsDef = dex.byType[paramsType]
            voiceImeUtilsGetSessionParamsMethod = mutableClassDefBy(voiceImeUtilsDef.type).methods
                .firstOrNull { it.matchesSig(getSessionParamsDef.name, getSessionParamsDef.paramTypeList, paramsType, static = false) }
            val builderDef = getSessionParamsDef.insns.mapNotNull { insn ->
                if (insn.opcode == Opcode.NEW_INSTANCE) insn.typeRefOrNull?.let(dex.byType::get) else null
            }.firstOrNull { cand ->
                cand.methods.any { it.name == "<init>" && it.paramTypeList == listOf(paramsType) && it.returnType == "V" } &&
                    cand.methods.any { !it.isStatic && it.parameterTypes.isEmpty() && it.returnType == paramsType }
            }
            if (builderDef != null) {
                sessionParamsBuilderClass = descriptorToJavaName(builderDef.type)
                builderDef.methods.firstOrNull { !it.isStatic && it.parameterTypes.isEmpty() && it.returnType == paramsType }?.let { sessionParamsBuilderBuildMethod = it.name }
                builderDef.instanceFields.singleOrNull { it.type == "Ljava/util/Collection;" }?.let { sessionParamsBuilderSecondaryField = it.name }
                val langField = builderDef.instanceFields.firstOrNull { f ->
                    val fDef = dex.byType[f.type]
                    fDef != null && f.type != "Ljava/util/Collection;" && f.type != TYPE_STRING &&
                        fDef.methods.any { it.isStatic && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.paramTypeList == listOf(TYPE_STRING) && it.returnType == f.type }
                }
                if (langField != null) {
                    sessionParamsBuilderPrimaryField = langField.name
                    languageTagClass = descriptorToJavaName(langField.type)
                    val tagDef = dex.byType[langField.type]
                    val strFactories = tagDef?.methods?.filter {
                        it.isStatic && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.paramTypeList == listOf(TYPE_STRING) && it.returnType == langField.type
                    }.orEmpty()
                    val factoryMethod = strFactories.firstOrNull { m ->
                        m.hasInstruction { it.methodRefIf(TYPE_STRING, "replace", listOf("C", "C"), TYPE_STRING) != null }
                    } ?: strFactories.firstOrNull()
                    if (factoryMethod != null) languageTagFactoryMethod = factoryMethod.name
                    paramsDef?.instanceFields?.singleOrNull { it.type == langField.type }?.let { sessionParamsPrimaryLangField = it.name }
                }
            }
            paramsDef?.instanceFields?.singleOrNull { it.type == "Ljava/util/Collection;" }?.let { sessionParamsSecondaryLangsField = it.name }
            paramsDef?.methods?.firstOrNull { !it.isStatic && it.matchesSig("toString", emptyList(), TYPE_STRING) }?.let { ts ->
                val tsInsns = ts.insns
                val schema = tsInsns.firstNotNullOfOrNull { insn -> insn.stringRefOrNull?.takeIf { "jetsonVoiceInput" in it && ";" in it } }
                val jetsonIdx = schema?.split(';')?.indexOf("jetsonVoiceInput") ?: -1
                if (jetsonIdx >= 0) {
                    val regToBoolField = hashMapOf<Int, String>()
                    for (idx in tsInsns.indices) {
                        val insn = tsInsns[idx]
                        val fRef = (insn as? TwoRegisterInstruction)?.fieldRefIf(Opcode.IGET_BOOLEAN, paramsType, "Z")
                        if (fRef != null) {
                            val boolReg = (insn as TwoRegisterInstruction).registerA
                            regToBoolField[boolReg] = fRef.name
                            val next = tsInsns.getOrNull(idx + 1)
                            val move = tsInsns.getOrNull(idx + 2)
                            if (next != null && next.isInvokeStatic() && next.methodRefIf("Ljava/lang/Boolean;", "valueOf", listOf("Z"), "Ljava/lang/Boolean;") != null &&
                                move is OneRegisterInstruction && move.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                regToBoolField[move.registerA] = fRef.name
                            }
                            continue
                        }
                        if (insn.opcode == Opcode.APUT_OBJECT) {
                            val regs = insn as? com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction23x ?: continue
                            val prevLit = (idx - 1 downTo maxOf(0, idx - 4)).firstNotNullOfOrNull { k ->
                                tsInsns[k].takeIf { (it as? OneRegisterInstruction)?.registerA == regs.registerC }?.literalIntValue()
                            }
                            if (prevLit == jetsonIdx) regToBoolField[regs.registerA]?.let { sessionParamsJetsonField = it }
                        }
                    }
                }
            }
        }
        val vimMatch = dex.classesWithString("com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper")
            .filter { cls -> cls.containsClassString("VoiceInputManager.startVoiceInput") }
            .firstNotNullOfOrNull { cls ->
                val m = cls.methods.firstOrNull { m ->
                    if (m.isStatic || !AccessFlags.PUBLIC.isSet(m.accessFlags) || m.returnType != "V" || m.parameterTypes.size != 1) false
                    else {
                        val pDef = dex.byType[m.parameterTypes[0].toString()]
                        pDef != null && pDef.superclass == TYPE_ENUM &&
                            pDef.containsClassString("SELECTION_CHANGE") &&
                            pDef.containsClassString("ABORT_COMPOSING") &&
                            !pDef.containsClassString("RECOGNITION_ERROR") &&
                            !pDef.containsClassString("SHUTDOWN")
                    }
                }
                if (m != null) cls to m else null
            }
        val vimWrapperDef = vimMatch?.first
        val vimStopDef = vimMatch?.second
        val voiceInputManagerStopEventMethod = if (vimWrapperDef != null && vimStopDef != null) {
            mutableClassDefBy(vimWrapperDef.type).methods.firstOrNull { it.matchesSig(vimStopDef.name, vimStopDef.paramTypeList, "V", static = false) }
        } else null

        return OfflineVoiceTargets(
            voiceInitMutable, voiceInputEventMethod, agenticEventMethod, latinMutableClass, latinVoiceCommitMethod, resultListField, tokenTextField,
            tokenPartialField, eventKeyDataField, keyDataCodeField, prefFragFindPreferenceMethod, prefSetSummaryMethod, prefSetEnabledMethod,
            prefFragmentField, selectorListenerField, selectorExtraClickMethod, twoStateSetCheckedMethod, voiceIconUpdateMethod, voiceIconUpdateIfEqzIndex,
            voiceIconUpdateDefReg, voiceIconDescriptorType, voiceIconRefreshMethodName, voiceIconContextFieldName, voiceIconStateFieldName,
            apToBuilderMethodName, apBuilderIconResMethodName, apBuilderPressKeyMethodName, apDescriptorClass, apBuilderClass, apBuilderBuildMethod,
            ngaVoiceEventMethod, voiceImeExtensionEventMethod, tokenFinalField, apBuilderActionsField, apActionEnumClass,
            voiceImeUtilsGetSessionParamsMethod, voiceInputManagerStopEventMethod,
            sessionParamsPrimaryLangField, sessionParamsSecondaryLangsField, sessionParamsJetsonField,
            sessionParamsBuilderClass, sessionParamsBuilderPrimaryField, sessionParamsBuilderSecondaryField,
            sessionParamsBuilderBuildMethod, languageTagClass, languageTagFactoryMethod,
        )
    }

    fun resolvePressEffectTargets(context: BytecodePatchContext): PressEffectTargets =
        resolvePressEffectTargets(dexIndex(context), context::mutableClassDefBy)

    internal fun resolvePressEffectTargets(forEachClass: ((ClassDef) -> Unit) -> Unit, mutableClassDefBy: (String) -> MutableClass): PressEffectTargets =
        resolvePressEffectTargets(buildDexScanIndex(forEachClass), mutableClassDefBy)

    internal fun resolvePressEffectTargets(dex: DexScanIndex, mutableClassDefBy: (String) -> MutableClass): PressEffectTargets {
        val candidates = dex.classesWithAllStrings(
            "PressEffectPlayerImpl.playSound",
            "PressEffectPlayerImpl.performBasicTapEffect",
        )
        val playerDef = candidates.singleOrNull()
            ?: failPatch("FAIL-CLOSED: Expected exactly 1 PressEffectPlayerImpl class, found ${candidates.size}: ${candidates.map { it.type }}")
        val playerClass = mutableClassDefBy(playerDef.type)
        val params = listOf(TYPE_VIEW, "I")
        val playSound = playerClass.methods.filter { !it.isStatic && it.matchesSig(params = params, returnType = "V") && it.containsString("PressEffectPlayerImpl.playSound") }
            .singleOrNull()
            ?: failPatch("FAIL-CLOSED: Expected unique PressEffectPlayerImpl.playSound(View, int)V on ${playerClass.type}")
        val basicTap = playerClass.methods.filter { !it.isStatic && it.matchesSig(params = params, returnType = "V") && it.containsString("PressEffectPlayerImpl.performBasicTapEffect") }
            .singleOrNull()
            ?: failPatch("FAIL-CLOSED: Expected unique PressEffectPlayerImpl.performBasicTapEffect(View, int)V on ${playerClass.type}")
        return PressEffectTargets(playerClass, playSound, basicTap)
    }
}
