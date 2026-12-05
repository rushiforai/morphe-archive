package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/**
 * Every hook is a pure prepend at index 0 (static call, optional early return) — never a method
 * rename, wrapper, register rewrite, or new method on a Gboard class. That keeps the target
 * methods' names, strings and shapes intact for GboardWu's / Rambler Enhancements' own
 * fingerprints, and lets their index-0 hooks stack in either patch order.
 */
internal object Hooks {
    const val TRIGGER_LABEL = "rce_stock_rambler_trigger"
    const val PREF_CLICK_LABEL = "rce_stock_pref_click"
    const val ABORT_LABEL = "rce_stock_abort_voice_session"

    private const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
    private const val OBJECT = "Ljava/lang/Object;"

    private fun MutableMethod.paramWords(): Int =
        parameterTypes.fold(0) { acc, it -> acc + if (it.toString() == "J" || it.toString() == "D") 2 else 1 } +
            if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

    private fun MutableMethod.localRegisters(): Int {
        val impl = implementation ?: throw PatchException("$definingClass->$name has no body")
        return impl.registerCount - paramWords()
    }

    /** `C()Z`: `if (CustomEndpointRuntime.interceptTrigger(this)) return true;` */
    fun installTriggerHook(trigger: MutableMethod) {
        check(trigger.returnType == "Z" && trigger.parameterTypes.isEmpty())
        if (trigger.localRegisters() < 1) {
            throw PatchException("Rambler trigger ${trigger.name} has no local register for the guard")
        }
        val first = trigger.implementation!!.instructions.firstOrNull()
            ?: throw PatchException("Rambler trigger ${trigger.name} is empty")
        trigger.addInstructionsWithLabels(
            0,
            """
            invoke-static/range {p0 .. p0}, $RUNTIME_TYPE->interceptTrigger($OBJECT)Z
            move-result v0
            if-eqz v0, :$TRIGGER_LABEL
            const/4 v0, 0x1
            return v0
            """.trimIndent(),
            ExternalLabel(TRIGGER_LABEL, first),
        )
    }

    /** `onActivateInternal(EditorInfo)V`: observe-only static call (works with >16 registers). */
    fun installActivateHook(activate: MutableMethod) {
        check(activate.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO))
        activate.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $RUNTIME_TYPE->onActivate($OBJECT$EDITOR_INFO)V",
        )
    }

    /** `onDeactivate()V`: observe-only static call so an open mic never outlives the keyboard. */
    fun installDeactivateHook(deactivate: MutableMethod) {
        check(deactivate.parameterTypes.isEmpty())
        deactivate.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $RUNTIME_TYPE->onDeactivate($OBJECT)V",
        )
    }

    /**
     * `abortVoiceSession()V` (native Rambler header Close button): early-return ONLY when a
     * custom-endpoint session was active and has been cancelled, so Google's abort path never
     * runs for our sessions; otherwise falls through to stock.
     */
    fun installAbortHook(abort: MutableMethod) {
        check(abort.returnType == "V" && abort.parameterTypes.isEmpty())
        if (abort.localRegisters() < 1) {
            throw PatchException("abortVoiceSession ${abort.name} has no local register for the guard")
        }
        val first = abort.implementation!!.instructions.firstOrNull()
            ?: throw PatchException("abortVoiceSession ${abort.name} is empty")
        abort.addInstructionsWithLabels(
            0,
            """
            invoke-static/range {p0 .. p0}, $RUNTIME_TYPE->onAbortVoiceSession($OBJECT)Z
            move-result v0
            if-eqz v0, :$ABORT_LABEL
            return-void
            """.trimIndent(),
            ExternalLabel(ABORT_LABEL, first),
        )
    }

    /**
     * `Preference.performClick()V`: early-return ONLY when our launcher handled our own
     * `OPEN_SETTINGS` action; every other click falls through to the next hook / stock code.
     */
    fun installPreferenceLaunchHook(performClick: MutableMethod) {
        if (performClick.localRegisters() < 1) {
            throw PatchException("Preference.performClick has no local register")
        }
        val first = performClick.implementation!!.instructions.firstOrNull()
            ?: throw PatchException("Preference.performClick is empty")
        performClick.addInstructionsWithLabels(
            0,
            """
            invoke-static/range {p0 .. p0}, $PREF_LAUNCHER_TYPE->maybeLaunch($OBJECT)Z
            move-result v0
            if-eqz v0, :$PREF_CLICK_LABEL
            return-void
            """.trimIndent(),
            ExternalLabel(PREF_CLICK_LABEL, first),
        )
    }

    /** `LatinIME.<init>()V`: capture live `InputMethodService` right before `return-void`. */
    fun installImeCreatedHook(ctor: MutableMethod) {
        val insns = ctor.implementation?.instructions
            ?: throw PatchException("LatinIME.<init> has no body")
        val retIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        if (retIndices.isEmpty()) {
            throw PatchException("LatinIME.<init> has no return-void")
        }
        val call =
            "invoke-static/range {p0 .. p0}, $RUNTIME_TYPE->onImeCreated(Landroid/inputmethodservice/InputMethodService;)V"
        for (idx in retIndices.asReversed()) {
            ctor.addInstructions(idx, call)
        }
    }

    /** True if [method] already contains one of our extension calls (idempotency guard). */
    fun isHooked(method: MutableMethod): Boolean {
        val insns = method.implementation?.instructions ?: return false
        return insns.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass.startsWith(EXTENSION_DESCRIPTOR_PREFIX)
        }
    }

    /**
     * Rewrites `CustomEndpointConfig.<clinit>` with the resolved bindings. D8 may fold constant
     * initializers into static_values and emit a 0-register (or no) clinit, so a fresh 2-register
     * implementation is always synthesized.
     */
    fun rewriteConfigClinit(configClass: MutableClass, values: Map<String, String>) {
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
        sb.appendLine("const/4 v0, 0x1")
        sb.appendLine("sput-boolean v0, ${configClass.type}->PATCHED:Z")
        for ((field, value) in values) {
            val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
            sb.appendLine("const-string v0, \"$escaped\"")
            sb.appendLine("sput-object v0, ${configClass.type}->$field:Ljava/lang/String;")
        }
        sb.appendLine("return-void")
        clinit.addInstructions(0, sb.toString().trimEnd())
        configClass.methods.add(clinit)
    }

    fun configValues(t: ResolvedTargets): LinkedHashMap<String, String> {
        val a = t.agentic
        val ic = t.inputConnection
        return linkedMapOf(
            "AGENTIC_CLASS" to descriptorToJava(a.extensionClass.type),
            "AGENTIC_TRIGGER_METHOD" to a.triggerMethod.name,
            "AGENTIC_CONTEXT_FIELD" to a.contextField,
            "AGENTIC_PCN_PROVIDER_METHOD" to ic.providerMethod,
            "AGENTIC_UI_MANAGER_FIELD" to (a.uiManagerField ?: ""),
            "UI_MANAGER_GET_STATE_METHOD" to (a.uiStateGetter ?: ""),
            "PCN_CLASS" to descriptorToJava(ic.pcnType),
            "PCN_COMMIT_TEXT_METHOD" to ic.commitText,
            "PCN_SET_COMPOSING_TEXT_METHOD" to ic.setComposingText,
            "PCN_FINISH_COMPOSING_METHOD" to ic.finishComposingText,
            "PCN_TEXT_BEFORE_CURSOR_METHOD" to (ic.textBeforeCursor ?: ""),
            "PCN_TEXT_AFTER_CURSOR_METHOD" to (ic.textAfterCursor ?: ""),
            "PCN_SELECTED_TEXT_METHOD" to (ic.selectedText ?: ""),
            "PCN_GET_EDITOR_INFO_METHOD" to (ic.editorInfo ?: ""),
            "PREF_CONTEXT_FIELD" to t.preference.contextField,
            "PREF_INTENT_FIELD" to t.preference.intentField,
            "UI_STATE_CLASS" to (t.nativeUi?.stateEnumType?.let(::descriptorToJava) ?: ""),
            "UI_MANAGER_SET_STATE_METHOD" to (t.nativeUi?.setStateMethod ?: ""),
            "UI_MANAGER_SPEECH_LEVEL_METHOD" to (t.nativeUi?.speechLevelMethod ?: ""),
            "AGENTIC_ABORT_METHOD" to (t.nativeUi?.abortMethod?.name ?: ""),
        )
    }

    private fun descriptorToJava(d: String): String =
        if (d.startsWith("L") && d.endsWith(";")) d.substring(1, d.length - 1).replace('/', '.') else d
}
