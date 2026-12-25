package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val RUNTIME = "Ldev/abotmaker/ramblerenhancements/RamblerRotationRuntime;"
private const val HOST = "Ldev/abotmaker/ramblerenhancements/RamblerRotationRuntime\$Host;"
private const val CONTEXT = "Landroid/content/Context;"
private const val EDITOR = "Landroid/view/inputmethod/EditorInfo;"
private const val ENUM = "Ljava/lang/Enum;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STOP_VOICE_IME = -10066

private data class FinalSpan(
    val list: FieldReference,
    val finalized: FieldReference,
    val flags: FieldReference,
    val safetyBlocked: MethodReference,
    val transcript: FieldReference,
)

internal fun installRamblerRotationHooks(context: BytecodePatchContext, owner: MutableClass): Boolean {
    val deactivate = owner.methods.singleOrNull { it.matches("V") && it.has("onDeactivate") }
        ?: return false
    val activate = owner.methods.singleOrNull {
        it.returnType == "Z" && it.parameterTypes.getOrNull(1)?.toString() == EDITOR && it.has("onActivate")
    } ?: return false
    val updateEditor = owner.methods.singleOrNull {
        it.matches("V", EDITOR, "Z") && it.has("onUpdateEditorInfo")
    } ?: return false
    val abort = owner.methods.singleOrNull { it.matches("V") && it.has("Aborting Jetson session.") }
        ?: return false
    val finish = owner.methods.singleOrNull {
        it.matches("V", "Z") && it.instructions().any { insn -> insn.ref<MethodReference>() == abort }
    } ?: return false
    val submit = owner.methods.singleOrNull {
        it.matches("Z") && it.has("maybeShowOnboardingOrEduAndProceed")
    } ?: return false
    val voiceText = owner.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.size == 3 &&
            it.parameterTypes.last().toString() == STRING &&
            it.has("Extension is not activated, skipping onVoiceText")
    } ?: return false
    val keyEvent = owner.methods.singleOrNull {
        it.returnType == "Z" && it.parameterTypes.size == 1 &&
            it.instructions().any { insn ->
                (insn as? NarrowLiteralInstruction)?.narrowLiteral == STOP_VOICE_IME
            } && it.instructions().any { insn -> insn.ref<MethodReference>() == abort }
    } ?: return false
    if (listOf(abort, finish, voiceText, keyEvent).any { it.localCount() < 2 }) return false

    val contextField = owner.instanceFields.singleOrNull { it.type == CONTEXT } ?: return false
    val deactivateTimer = owner.instanceFields.singleOrNull {
        it.type == "Ljava/util/concurrent/ScheduledFuture;"
    } ?: return false
    val editorField = activate.instructions().firstNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field ->
            it.opcode == Opcode.IPUT_OBJECT && field.type == EDITOR && field.definingClass == owner.type
        }
    } ?: return false
    val delayIndex = deactivate.instructions().indexOfFirst {
        it.ref<MethodReference>()?.toString() == "Ljava/lang/Long;->longValue()J"
    } + 1
    val delayMove = deactivate.instructions().getOrNull(delayIndex) ?: return false
    if (delayMove.opcode != Opcode.MOVE_RESULT_WIDE) return false
    val delayReg = (delayMove as OneRegisterInstruction).registerA
    if (delayReg >= 15 || deactivate.localCount() >= 16) return false
    val cancelTimer = deactivate.instructions().firstNotNullOfOrNull {
        it.ref<MethodReference>()?.takeIf { method ->
            method.definingClass == owner.type && method.matches("V") && method != deactivate
        }
    } ?: return false

    val stateGetter = submit.instructions().firstNotNullOfOrNull {
        val ref = it.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
        if (ref.parameterTypes.isEmpty() && ref.returnType.startsWith("L") &&
            runCatching { context.classDefBy(ref.returnType).superclass }.getOrNull() == ENUM
        ) ref else null
    } ?: return false
    val uiField = owner.instanceFields.singleOrNull { it.type == stateGetter.definingClass } ?: return false
    val recognizerField = submit.instructions().firstNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field ->
            it.opcode == Opcode.IGET_OBJECT && field.definingClass == owner.type
        }
    } ?: return false
    val recognizerActive = abort.instructions().firstNotNullOfOrNull {
        it.ref<MethodReference>()?.takeIf { method ->
            method.definingClass == recognizerField.type && method.matches("Z")
        }
    } ?: return false
    val eventData = keyEvent.instructions().firstNotNullOfOrNull {
        it.ref<MethodReference>()?.takeIf { method ->
            method.definingClass == keyEvent.parameterTypes[0].toString() &&
                method.parameterTypes.isEmpty() && method.returnType.startsWith("L")
        }
    } ?: return false
    val eventCode = keyEvent.instructions().firstNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field ->
            it.opcode == Opcode.IGET && field.definingClass == eventData.returnType && field.type == "I"
        }
    } ?: return false
    val span = finalSpan(voiceText) ?: return false

    owner.interfaces.add(HOST)
    owner.addBridge("morpheRotationDelay", "J", listOf("J"), 6, """
        iget-object v0, p0, $contextField
        iget-object v1, p0, $editorField
        invoke-static {p0, v0, v1, p1, p2}, $RUNTIME->extendDelay($HOST$CONTEXT${EDITOR}J)J
        move-result-wide v0
        return-wide v0
    """)
    // Keep the null return separate so ART never merges the UI controller and enum types.
    owner.addBridge("ramblerRotationUiState", ENUM, emptyList(), 2, """
        iget-object v0, p0, $uiField
        if-eqz v0, :no_state
        invoke-virtual {v0}, $stateGetter
        move-result-object v0
        return-object v0
        :no_state
        const/4 v0, 0x0
        return-object v0
    """)
    owner.addBridge("ramblerRotationStop", "Z", emptyList(), 2, """
        iget-object v0, p0, $recognizerField
        if-eqz v0, :inactive
        invoke-virtual {v0}, $recognizerActive
        move-result v0
        if-eqz v0, :inactive
        invoke-virtual {p0}, $submit
        move-result v0
        return v0
        :inactive
        const/4 v0, 0x0
        return v0
    """)
    owner.addBridge("ramblerRotationFinish", "V", listOf("Z"), 2, """
        invoke-direct {p0}, $cancelTimer
        invoke-virtual {p0, p1}, $finish
        return-void
    """)
    val resultType = voiceText.parameterTypes[0]
    val modeType = voiceText.parameterTypes[1]
    owner.addBridge("ramblerRotationDeliver", "V", listOf(OBJECT, OBJECT, STRING), 4, """
        check-cast p1, $resultType
        check-cast p2, $modeType
        invoke-virtual {p0, p1, p2, p3}, $voiceText
        return-void
    """)
    owner.addBridge("ramblerRotationText", STRING, listOf(OBJECT), 4, """
        if-eqz p1, :invalid
        check-cast p1, $resultType
        iget-object v0, p1, ${span.list}
        invoke-interface {v0}, Ljava/util/List;->size()I
        move-result v1
        const/4 p1, 0x1
        if-ne v1, p1, :invalid
        const/4 v1, 0x0
        invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
        move-result-object v0
        check-cast v0, ${span.finalized.definingClass}
        iget-boolean v1, v0, ${span.finalized}
        if-eqz v1, :invalid
        iget v1, v0, ${span.flags}
        and-int/lit8 v1, v1, 0x40
        if-eqz v1, :invalid
        invoke-static {v0}, ${span.safetyBlocked}
        move-result v1
        if-nez v1, :invalid
        iget-object v0, v0, ${span.transcript}
        return-object v0
        :invalid
        const/4 v0, 0x0
        return-object v0
    """)

    deactivate.addInstructions(delayIndex + 1, """
        invoke-virtual {p0, v$delayReg, v${delayReg + 1}}, ${owner.type}->morpheRotationDelay(J)J
        move-result-wide v$delayReg
    """.trimIndent())
    abort.addGuard("""
        invoke-static/range {p0 .. p0}, $RUNTIME->onAbort($HOST)Z
        move-result v0
        if-eqz v0, :stock
        return-void
    """)
    finish.addGuard("""
        invoke-static/range {p0 .. p1}, $RUNTIME->deferFinish(${HOST}Z)Z
        move-result v0
        if-eqz v0, :stock
        return-void
    """)
    voiceText.addGuard("""
        invoke-static/range {p0 .. p3}, $RUNTIME->onVoiceText($HOST$OBJECT$OBJECT$STRING)Z
        move-result v0
        if-eqz v0, :stock
        return-void
    """)
    keyEvent.addGuard("""
        invoke-static/range {p0 .. p0}, $RUNTIME->ignoreSystemStop($HOST)Z
        move-result v0
        if-eqz v0, :stock
        invoke-virtual/range {p1 .. p1}, $eventData
        move-result-object v0
        if-eqz v0, :stock
        iget v0, v0, $eventCode
        const/16 v1, -0x2752
        if-ne v0, v1, :stock
        const/4 v0, 0x1
        return v0
    """)
    owner.wrapAttach(activate, editorParam = 2)
    owner.wrapAttach(updateEditor, editorParam = 1, deactivateTimer = deactivateTimer)
    return true
}

private fun finalSpan(voiceText: MutableMethod): FinalSpan? {
    val insns = voiceText.instructions()
    val valid = insns.indexOfFirst { it.ref<StringReference>()?.string == "Valid span received" }
    if (valid < 0) return null
    val validation = insns.take(valid)
    val resultType = voiceText.parameterTypes[0].toString()
    val list = validation.firstNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field ->
            it.opcode == Opcode.IGET_OBJECT && field.definingClass == resultType
        }
    } ?: return null
    val partials = validation.indexOfFirst {
        it.ref<StringReference>()?.string == "Unexpected partials received. Not processing the streaming spans."
    }
    if (partials < 0) return null
    val finalized = validation.take(partials).lastNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field -> it.opcode == Opcode.IGET_BOOLEAN && field.type == "Z" }
    } ?: return null
    val spanType = finalized.definingClass
    val flags = validation.firstNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field -> it.opcode == Opcode.IGET && field.definingClass == spanType }
    } ?: return null
    val afterValid = insns.drop(valid).take(24)
    if (afterValid.none { it.ref<TypeReference>()?.type == spanType && it.opcode == Opcode.CHECK_CAST }) {
        return null
    }
    val safety = afterValid.firstNotNullOfOrNull {
        it.ref<MethodReference>()?.takeIf { method -> it.opcode == Opcode.INVOKE_STATIC && method.matches("Z", spanType) }
    } ?: return null
    val text = afterValid.firstNotNullOfOrNull {
        it.ref<FieldReference>()?.takeIf { field -> field.definingClass == spanType && field.type == STRING }
    } ?: return null
    return FinalSpan(list, finalized, flags, safety, text)
}

private fun MutableClass.wrapAttach(
    method: MutableMethod, editorParam: Int, deactivateTimer: FieldReference? = null,
) {
    val original = method.implementation ?: error("Missing attachment method body")
    val originalName = "morpheRotationStock${method.name}"
    val descriptor = method.parameterTypes.joinToString("")
    val returnType = method.returnType
    val parameters = method.parameters
    val stock = ImmutableMethod(type, originalName, parameters, returnType, AccessFlags.PRIVATE.value,
        emptySet(), emptySet(), original).toMutable()
    val wrapper = ImmutableMethod(type, method.name, parameters, returnType, method.accessFlags,
        method.annotations, method.hiddenApiRestrictions,
        MutableMethodImplementation(parameters.size + 2)).toMutable()
    val stockCall = "invoke-direct/range {p0 .. p${parameters.size}}, $type->$originalName($descriptor)$returnType"
    val after = "invoke-static {p0, p$editorParam}, $RUNTIME->afterAttach($HOST$EDITOR)V"
    val call = if (deactivateTimer == null) """
        $stockCall
        move-result v0
        if-eqz v0, :done
        $after
        :done
        return v0
    """ else """
        $stockCall
        iget-object v0, p0, $deactivateTimer
        if-nez v0, :done
        $after
        :done
        return-void
    """
    val skip = if (returnType == "Z") "const/4 v0, 0x0\nreturn v0" else "return-void"
    wrapper.addInstructionsWithLabels(0, """
        invoke-static {p0, p$editorParam}, $RUNTIME->beforeAttach($HOST$EDITOR)Z
        move-result v0
        if-eqz v0, :attach
        $skip
        :attach
        $call
    """.trimIndent())
    methods.remove(method)
    methods.add(stock)
    methods.add(wrapper)
}

private fun MutableClass.addBridge(
    name: String, returnType: String, parameters: List<String>, registers: Int, code: String,
) {
    val method = ImmutableMethod(
        type, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        returnType, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        emptySet(), emptySet(), MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructionsWithLabels(0, code.trimIndent())
    methods.add(method)
}

private fun MutableMethod.addGuard(code: String) {
    addInstructionsWithLabels(0, code.trimIndent(), ExternalLabel("stock", implementation!!.instructions.first()))
}

private fun MutableMethod.localCount() = (implementation?.registerCount ?: 0) - parameterTypes.size - 1
private fun MutableMethod.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
private fun MutableMethod.has(value: String) = instructions().any { it.ref<StringReference>()?.string == value }
private fun MethodReference.matches(result: String, vararg params: String) =
    returnType == result && parameterTypes.map(CharSequence::toString) == params.toList()

private inline fun <reified T> Instruction.ref(): T? = (this as? ReferenceInstruction)?.reference as? T

private inline fun <T, R : Any> List<T>.lastNotNullOfOrNull(transform: (T) -> R?): R? =
    asReversed().firstNotNullOfOrNull(transform)
