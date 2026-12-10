package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.getMutableFields
import dev.jason.gboardpatches.patches.gboard.shared.getMutableImplementation
import dev.jason.gboardpatches.patches.gboard.shared.getMutableMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** AgenticDictationExtension (Rambler) bindings: `fhv` in Gboard 18.5.4. */
internal data class AgenticTargets(
    val extensionClass: MutableClass,
    /** `C()Z` in 18.5.4: Rambler mic / Spacebar trigger (`maybeShowOnboardingOrEduAndProceed`). */
    val triggerMethod: MutableMethod,
    /** `I(EditorInfo)V` in 18.5.4: `onActivateInternal`. */
    val activateMethod: MutableMethod,
    /** `hj()V` in 18.5.4: `onDeactivate` (optional). */
    val deactivateMethod: MutableMethod?,
    val contextField: String,
    val uiManagerField: String?,
    val uiStateGetter: String?,
)

/** Gboard's InputConnection wrapper interface (`pcn` in 18.5.4) + provider on the extension. */
internal data class InputConnectionTargets(
    val pcnType: String,
    val wrapperImplType: String,
    val providerMethod: String,
    val commitText: String,
    val setComposingText: String,
    val finishComposingText: String,
    val textBeforeCursor: String?,
    val textAfterCursor: String?,
    val selectedText: String?,
    val editorInfo: String?,
)

internal data class PreferenceTargets(
    val performClickMethod: MutableMethod,
    val contextField: String,
    val intentField: String,
)

/**
 * Gboard's native Rambler UI controller (`AgenticDictationUiManager`, `fkj` in 18.5.4) reached
 * through the extension's UI manager field. Optional: when any piece is missing the extension
 * falls back to its own status pill.
 */
internal data class NativeUiTargets(
    /** `Lfkj;` in 18.5.4 (declared type of `fhv.c`). */
    val uiManagerType: String,
    /** `Lfkw;` in 18.5.4: IDLING / WAITING / LISTENING / PROCESSING / RETRYING / ERROR. */
    val stateEnumType: String,
    /** `x(Lfkw;)V` in 18.5.4: `RamblerUiManager.updateUiState(state, null)` + state store. */
    val setStateMethod: String,
    /** `w(I)V` in 18.5.4: speech level 0–100 → light-bar shader (RE's Hex waveform hook). */
    val speechLevelMethod: String?,
    /** `x()V` in 18.5.4: `abortVoiceSession`, run by the native header's Close button. */
    val abortMethod: MutableMethod?,
)

internal data class ResolvedTargets(
    val agentic: AgenticTargets,
    val inputConnection: InputConnectionTargets,
    val preference: PreferenceTargets,
    /** Optional `LatinIME.<init>()V` hook so the status overlay always reaches the live IME window. */
    val imeConstructor: MutableMethod? = null,
    /** Optional native Rambler UI bindings (null → status pill fallback). */
    val nativeUi: NativeUiTargets? = null,
)

/**
 * Resolves every hook target purely from stable, non-obfuscated anchors (log tags, trace
 * strings, framework types) — no hard-coded obfuscated names — so it keeps working across Gboard
 * builds and regardless of whether GboardWu / Rambler Enhancements already modified the classes.
 */
internal object DynamicResolver {
    const val AGENTIC_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension"
    const val TRIGGER_ANCHOR = "maybeShowOnboardingOrEduAndProceed"
    const val ACTIVATE_ANCHOR = "onActivateInternal"
    const val DEACTIVATE_ANCHOR = "onDeactivate"
    const val IC_TRACE_PREFIX = "InputConnectionWrapper."
    const val ABORT_ANCHOR = "abortVoiceSession"
    const val UI_MANAGER_LOG_TAG =
        "com/google/android/apps/inputmethod/libs/agenticdictation/ui/AgenticDictationUiManager"
    val NATIVE_UI_STATES = listOf("IDLING", "WAITING", "LISTENING", "PROCESSING")

    private const val CONTEXT_TYPE = "Landroid/content/Context;"
    private const val INTENT_TYPE = "Landroid/content/Intent;"
    private const val EDITOR_INFO_TYPE = "Landroid/view/inputmethod/EditorInfo;"
    private const val CHAR_SEQUENCE_TYPE = "Ljava/lang/CharSequence;"
    private const val OBJECT_TYPE = "Ljava/lang/Object;"
    internal const val ANDROIDX_PREFERENCE_TYPE = "Landroidx/preference/Preference;"
    internal const val LATIN_IME_TYPE = "Lcom/android/inputmethod/latin/LatinIME;"

    fun resolveAll(index: ClassIndex): ResolvedTargets {
        val agentic = resolveAgentic(index)
        return ResolvedTargets(
            agentic = agentic,
            inputConnection = resolveInputConnection(index, agentic.extensionClass),
            preference = resolvePreference(index),
            imeConstructor = resolveImeConstructor(index),
            nativeUi = resolveNativeUi(index, agentic),
        )
    }

    /**
     * Resolves the native Rambler UI controller from the trigger's own `c.h()` guard:
     * the UI manager field's declared class must carry the `AgenticDictationUiManager` log tag,
     * the getter's enum must define IDLING/WAITING/LISTENING/PROCESSING, and the setter / speech
     * level methods are recognized by shape (never by name). Returns null instead of throwing so
     * an unrecognized build keeps working with the status pill.
     */
    fun resolveNativeUi(index: ClassIndex, agentic: AgenticTargets): NativeUiTargets? {
        val ext = agentic.extensionClass
        val fieldName = agentic.uiManagerField ?: return null
        val getterName = agentic.uiStateGetter ?: return null
        val uiType = ext.getMutableFields().firstOrNull { it.name == fieldName && !AccessFlags.STATIC.isSet(it.accessFlags) }
            ?.type ?: return null
        val uiDef = index.classByType(uiType) ?: return null
        if (!uiDef.containsStringLiteral(UI_MANAGER_LOG_TAG)) return null
        val enumType = uiDef.methods.firstOrNull { m ->
            m.name == getterName && m.parameterTypes.isEmpty() && !m.isStatic()
        }?.returnType ?: return null
        val enumDef = index.classByType(enumType) ?: return null
        if (enumDef.superclass != "Ljava/lang/Enum;") return null
        val clinit = enumDef.methods.firstOrNull { it.name == "<clinit>" } ?: return null
        if (NATIVE_UI_STATES.any { !clinit.containsString(it) }) return null

        // x(fkw)V: delegates (state, …) to the RamblerUiManager AND stores it via this.s(fkw).
        val setters = uiDef.methods.filter { m ->
            !m.isStatic() && m.returnType == "V" && m.parameterTypes.map { it.toString() } == listOf(enumType) &&
                m.hasInstruction { insn ->
                    val r = insn.methodRef()
                    r != null && r.definingClass != uiType && r.parameterTypes.size >= 2 &&
                        r.parameterTypes.first().toString() == enumType
                } &&
                m.hasInstruction { insn ->
                    val r = insn.methodRef()
                    r != null && r.definingClass == uiType && r.returnType == "V" &&
                        r.parameterTypes.map { it.toString() } == listOf(enumType)
                }
        }
        val setter = setters.singleOrNull() ?: return null

        // w(I)V: the only (I)V that gates on a UI state constant before forwarding the level.
        val level = uiDef.methods.filter { m ->
            !m.isStatic() && m.returnType == "V" && m.parameterTypes.map { it.toString() } == listOf("I") &&
                m.hasInstruction { insn ->
                    insn.opcode == Opcode.SGET_OBJECT && insn.fieldRef()?.type == enumType
                }
        }.singleOrNull()

        val abort = ext.methods.filter { m ->
            !m.isStatic() && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.containsString(ABORT_ANCHOR)
        }.singleOrNull()

        return NativeUiTargets(
            uiManagerType = uiType,
            stateEnumType = enumType,
            setStateMethod = setter.name,
            speechLevelMethod = level?.name,
            abortMethod = abort,
        )
    }

    fun resolveImeConstructor(index: ClassIndex): MutableMethod? {
        if (index.classByType(LATIN_IME_TYPE) == null) return null
        val cls = index.mutable(LATIN_IME_TYPE)
        return cls.getMutableMethods().singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.isEmpty() && m.returnType == "V"
        }
    }

    fun resolveAgentic(index: ClassIndex): AgenticTargets {
        val candidates = index.classesWithString(AGENTIC_LOG_TAG).filter { cls ->
            cls.methods.any { m ->
                m.name == "<init>" && m.parameterTypes.firstOrNull()?.toString() == CONTEXT_TYPE
            }
        }
        val def = candidates.singleOrNull() ?: throw PatchException(
            "Expected exactly one AgenticDictationExtension (log tag + <init>(Context, …)), " +
                "found ${candidates.map { it.type }}. Unsupported Gboard build?",
        )
        val cls = index.mutable(def.type)

        val trigger = cls.getMutableMethods().filter { m ->
            !m.isStatic() && m.parameterTypes.isEmpty() && m.returnType == "Z" &&
                m.containsString(TRIGGER_ANCHOR)
        }.singleOrNull() ?: throw PatchException(
            "Could not uniquely locate the Rambler trigger ()Z containing '$TRIGGER_ANCHOR' on ${cls.type}",
        )

        val activate = cls.getMutableMethods().filter { m ->
            !m.isStatic() && m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO_TYPE) &&
                m.containsString(ACTIVATE_ANCHOR)
        }.singleOrNull() ?: throw PatchException(
            "Could not uniquely locate onActivateInternal(EditorInfo)V on ${cls.type}",
        )

        val deactivate = cls.getMutableMethods().filter { m ->
            !m.isStatic() && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.containsString(DEACTIVATE_ANCHOR)
        }.singleOrNull()

        val contextField = cls.getFields().firstOrNull { f ->
            !AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType() == CONTEXT_TYPE
        }?.getName() ?: throw PatchException("No Context field on ${cls.getType()}")

        // UI manager + state getter from the trigger's own `c.h() != IDLING` guard (optional).
        var uiField: String? = null
        var uiGetter: String? = null
        val insns = trigger.getMutableImplementation()?.instructions?.toList().orEmpty()
        loop@ for (i in insns.indices) {
            val f = insns[i].fieldRef() ?: continue
            if (insns[i].opcode != Opcode.IGET_OBJECT || f.definingClass != cls.type) continue
            for (j in (i + 1)..minOf(insns.lastIndex, i + 8)) {
                val m = insns[j].methodRef() ?: continue
                if ((insns[j].opcode == Opcode.INVOKE_VIRTUAL || insns[j].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    m.definingClass == f.type && m.parameterTypes.isEmpty() &&
                    index.classByType(m.returnType)?.superclass == "Ljava/lang/Enum;"
                ) {
                    uiField = f.name
                    uiGetter = m.name
                    break@loop
                }
            }
        }

        return AgenticTargets(
            extensionClass = cls,
            triggerMethod = trigger,
            activateMethod = activate,
            deactivateMethod = deactivate,
            contextField = contextField,
            uiManagerField = uiField,
            uiStateGetter = uiGetter,
        )
    }

    fun resolveInputConnection(index: ClassIndex, extensionClass: ClassDef): InputConnectionTargets {
        // Zero-arg instance methods on the extension returning an object type: pcn provider candidates.
        val providers = extensionClass.methods.filter { m ->
            !m.isStatic() && m.parameterTypes.isEmpty() && m.returnType.startsWith("L")
        }.groupBy { it.returnType }

        data class Hit(val iface: String, val impl: ClassDef, val provider: String)
        val hits = index.classesWithString(IC_TRACE_PREFIX + "commitText").flatMap { impl ->
            impl.interfaces.mapNotNull { iface ->
                providers[iface]?.singleOrNull()?.let { Hit(iface, impl, it.name) }
            }
        }.distinctBy { it.iface to it.impl.type }
        val hit = hits.singleOrNull() ?: throw PatchException(
            "Expected one InputConnection wrapper implementing an interface returned by " +
                "${extensionClass.type}, found ${hits.map { it.impl.type + ":" + it.iface }}",
        )
        val ifaceDef = index.classByType(hit.iface)
            ?: throw PatchException("Could not load InputConnection wrapper interface ${hit.iface}")

        fun traced(op: String, params: List<String>, ret: String): String? {
            val m = hit.impl.methods.firstOrNull { method ->
                method.containsString(IC_TRACE_PREFIX + op) &&
                    method.parameterTypes.map { it.toString() } == params &&
                    method.returnType == ret
            } ?: return null
            // Must be declared on the interface we call through.
            return m.name.takeIf { name ->
                ifaceDef.methods.any { it.name == name && it.parameterTypes.map { p -> p.toString() } == params }
            }
        }

        val commit = traced("commitText", listOf(CHAR_SEQUENCE_TYPE, "I"), "V")
            ?: throw PatchException("Could not resolve InputConnectionWrapper.commitText on ${hit.impl.type}")
        val composing = traced("setComposingText", listOf(CHAR_SEQUENCE_TYPE, "I", OBJECT_TYPE), "V")
            ?: throw PatchException("Could not resolve InputConnectionWrapper.setComposingText on ${hit.impl.type}")
        val finish = traced("finishComposingText", emptyList(), "V")
            ?: throw PatchException("Could not resolve InputConnectionWrapper.finishComposingText on ${hit.impl.type}")
        val editorInfo = ifaceDef.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() && m.returnType == EDITOR_INFO_TYPE
        }?.name

        return InputConnectionTargets(
            pcnType = hit.iface,
            wrapperImplType = hit.impl.type,
            providerMethod = hit.provider,
            commitText = commit,
            setComposingText = composing,
            finishComposingText = finish,
            textBeforeCursor = traced("getTextBeforeCursor", listOf("I"), CHAR_SEQUENCE_TYPE),
            textAfterCursor = traced("getTextAfterCursor", listOf("I"), CHAR_SEQUENCE_TYPE),
            selectedText = traced("getSelectedText", emptyList(), CHAR_SEQUENCE_TYPE),
            editorInfo = editorInfo,
        )
    }

    fun resolvePreference(index: ClassIndex): PreferenceTargets {
        index.classByType(ANDROIDX_PREFERENCE_TYPE)
            ?: throw PatchException("Could not locate $ANDROIDX_PREFERENCE_TYPE in target APK")
        val cls = index.mutable(ANDROIDX_PREFERENCE_TYPE)
        val candidates = cls.getMutableMethods().filter { m ->
            !m.isStatic() && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.hasInstruction { insn ->
                    val ref = insn.methodRef()
                    ref?.definingClass == CONTEXT_TYPE && ref.name == "startActivity" &&
                        ref.parameterTypes.map { it.toString() } == listOf(INTENT_TYPE)
                }
        }
        val performClick = candidates.singleOrNull() ?: throw PatchException(
            "Expected one Preference.performClick()V calling Context.startActivity(Intent), " +
                "found ${candidates.map { it.name }}",
        )
        val insns = performClick.getMutableImplementation()?.instructions?.toList().orEmpty()
        fun lastFieldOfType(type: String): String? = insns.asReversed().firstNotNullOfOrNull { insn ->
            val f = insn.fieldRef()
            if (insn.opcode == Opcode.IGET_OBJECT && f?.definingClass == ANDROIDX_PREFERENCE_TYPE &&
                f.type == type
            ) {
                f.name
            } else {
                null
            }
        }
        val intentField = lastFieldOfType(INTENT_TYPE)
            ?: cls.getMutableFields().firstOrNull { it.type == INTENT_TYPE }?.name
            ?: throw PatchException("Could not locate Intent field on $ANDROIDX_PREFERENCE_TYPE")
        val contextField = lastFieldOfType(CONTEXT_TYPE)
            ?: cls.getMutableFields().firstOrNull { it.type == CONTEXT_TYPE }?.name
            ?: throw PatchException("Could not locate Context field on $ANDROIDX_PREFERENCE_TYPE")
        return PreferenceTargets(performClick, contextField, intentField)
    }

    // --- helpers ------------------------------------------------------------------------------

    private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

    internal fun Method.hasInstruction(predicate: (Instruction) -> Boolean): Boolean =
        implementation?.instructions?.any(predicate) == true

    internal fun Method.containsString(needle: String): Boolean = hasInstruction { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == needle
    }

    private fun Instruction.fieldRef(): FieldReference? =
        (this as? ReferenceInstruction)?.reference as? FieldReference

    private fun Instruction.methodRef(): MethodReference? =
        (this as? ReferenceInstruction)?.reference as? MethodReference
}
