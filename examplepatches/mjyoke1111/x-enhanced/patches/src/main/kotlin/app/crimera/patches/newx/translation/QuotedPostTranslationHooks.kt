package app.crimera.patches.newx.translation

import app.crimera.bytecode.Block
import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.common.valueReachesRegister
import app.crimera.patches.newx.models.patchBridge
import app.crimera.patches.newx.models.requireBridge
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val QUOTED_POST_PACKAGE = "Lcom/x/ui/common/post/quote/"
private const val NESTED_QUOTE_PACKAGE = "Lcom/x/ui/common/post/quote/nested/"
private const val QUOTED_TRANSLATOR_DESCRIPTOR =
    "Lapp/morphe/extension/newx/translation/QuotedPostTranslator;"
private const val QUOTED_OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val QUOTED_STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val QUOTED_COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"

private val QUOTED_MOVE_OBJECT_OPCODES =
    setOf(
        Opcode.MOVE_OBJECT,
        Opcode.MOVE_OBJECT_FROM16,
        Opcode.MOVE_OBJECT_16,
    )

private val QUOTED_COMPOSER_INVOKES =
    setOf(
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL_RANGE,
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_INTERFACE_RANGE,
    )

private object QuotedDisplayTextRangeFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = QUOTED_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("DisplayTextRange(startIdx=")),
)

private object QuotedPostEntityListFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/text/",
    name = "toString",
    returnType = QUOTED_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("PostEntityList(mentions=")),
)

private object NestedQuotePreviewStateFingerprint : Fingerprint(
    definingClass = NESTED_QUOTE_PACKAGE,
    name = "toString",
    returnType = QUOTED_STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("NestedQuotePreviewState(author=")),
)

internal fun resolveQuoteDisplayAndEntityModels(): Pair<String, String> {
    val rangeMatch = QuotedDisplayTextRangeFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX DisplayTextRange model", matches)
    }
    val entityListMatch = QuotedPostEntityListFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX PostEntityList model", matches)
    }
    val rangeDescriptor = rangeMatch.originalClassDef.type
    val entityListDescriptor = entityListMatch.originalClassDef.type
    requirePublicClass(rangeDescriptor)
    requirePublicClass(entityListDescriptor)
    return rangeDescriptor to entityListDescriptor
}

/**
 * Hooks X's shared quoted-post composable right after `startRestartGroup` to translate foreign
 * quoted post text inline and synchronize both `DisplayTextRange` and re-spanned `PostEntityList`.
 */
internal fun patchQuotedPostAutoTranslation() {
    val rangeMatch = QuotedDisplayTextRangeFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX DisplayTextRange model for quoted-post translation", matches)
    }
    val (_, entityListDescriptor) = resolveQuoteDisplayAndEntityModels()
    val rangeClass = mutableClassDefBy(rangeMatch.originalClassDef.type)

    val rangeTokens = rangeMatch.originalMethod.flattenToStringTokens()
    val rangeStartField = rangeTokens.requireFieldAfterLabel(
        "DisplayTextRange(startIdx=",
        "I",
        "NewX DisplayTextRange startIdx field",
    )
    val rangeEndField = rangeTokens.requireFieldAfterLabel(
        ", endIdx=",
        "I",
        "NewX DisplayTextRange endIdx field",
    )
    val rangeCtor = requireExactlyOne(
        "NewX DisplayTextRange (II)V primary constructor",
        rangeClass.methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.map(CharSequence::toString) == listOf("I", "I")
        },
    )
    val rangeCtorFields = resolveConstructorParameterFields(rangeCtor, rangeClass.type)
    exposeMethod(rangeCtor.toMethodReference())

    val extensionClass = mutableClassDefBy(QUOTED_TRANSLATOR_DESCRIPTOR)
    val createRange = extensionClass.requireBridge(
        "createDisplayTextRange",
        "II",
        QUOTED_OBJECT_DESCRIPTOR,
    ).withQuotedLocals(extensionClass, 3)
    createRange.patchBridge {
        val startParam = createRange.p0Register
        val endParam = startParam + 1
        newInstance(0, rangeClass.type)
        rangeCtorFields.forEachIndexed { idx, field ->
            val reg = idx + 1
            when (field.toString()) {
                rangeStartField.toString() -> move(reg, startParam, "I")
                rangeEndField.toString() -> move(reg, endParam, "I")
                else -> throw PatchException("Unexpected DisplayTextRange constructor field: $field")
            }
        }
        invokeDirect(rangeCtor.toMethodReference(), 0, 1, 2)
        returnObject(0)
    }

    // Resolve all quoted-post text composables taking (String, DisplayTextRange, PostEntityList, Composer)
    // and hook the unique dispatch composable that routes to the compact/expanded renderers.
    val quoteCandidates =
        Fingerprint(
            definingClass = QUOTED_POST_PACKAGE,
            returnType = "V",
            custom = { method, _ ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
                val params = method.parameterTypes.map(CharSequence::toString)
                val rangeIdx = params.indexOf(rangeClass.type)
                rangeIdx > 0 &&
                    params.contains(entityListDescriptor) &&
                    params.contains(QUOTED_COMPOSER_DESCRIPTOR) &&
                    params.take(rangeIdx).contains(QUOTED_STRING_DESCRIPTOR)
            },
        ).scopedMatchAllOrNull().orEmpty()
    if (quoteCandidates.isEmpty()) {
        throw PatchException("NewX quoted-post composables not found in $QUOTED_POST_PACKAGE")
    }

    val candidateRefs = quoteCandidates.map { it.originalMethod.toMethodReference().toString() }.toSet()
    val dispatchMethod = requireExactlyOne(
        "NewX quoted-post dispatch composable",
        quoteCandidates.filter { candidate ->
            val selfRef = candidate.originalMethod.toMethodReference().toString()
            candidate.originalMethod.implementation?.instructions?.any { ins ->
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ins.getReference<MethodReference>()?.toString()?.let { called ->
                        called != selfRef && called in candidateRefs
                    } == true
            } == true
        },
    ).method

    hookQuotedPostComposable(dispatchMethod, rangeClass.type, entityListDescriptor)
}

/**
 * Hooks X's nested quote-of-a-quote preview composable (`com.x.ui.common.post.quote.nested`) after
 * it extracts `text`, `displayTextRange`, and `entityList` (and after its `hasBody` early-return
 * guard, immediately before the `Composer` changed checks).
 */
internal fun patchNestedQuotedPostAutoTranslation() {
    val (rangeDescriptor, entityListDescriptor) = resolveQuoteDisplayAndEntityModels()
    val stateMatch = NestedQuotePreviewStateFingerprint.scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX NestedQuotePreviewState model", matches)
    }
    val nestedStateType = stateMatch.originalClassDef.type
    requirePublicClass(nestedStateType)

    val stateTokens = stateMatch.originalMethod.flattenToStringTokens()
    val textField = stateTokens.requireFieldAfterLabel(
        ", text=",
        QUOTED_STRING_DESCRIPTOR,
        "NewX NestedQuotePreviewState text field",
    )
    val rangeField = stateTokens.requireFieldAfterLabel(
        ", displayTextRange=",
        rangeDescriptor,
        "NewX NestedQuotePreviewState displayTextRange field",
    )
    val entityListField = stateTokens.requireFieldAfterLabel(
        ", entityList=",
        entityListDescriptor,
        "NewX NestedQuotePreviewState entityList field",
    )

    val bodyMatch = Fingerprint(
        definingClass = NESTED_QUOTE_PACKAGE,
        returnType = "V",
        filters = listOf(string("nested_quote_body")),
        custom = { method, _ ->
            if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
            val params = method.parameterTypes.map(CharSequence::toString)
            params.contains(nestedStateType) && params.contains(QUOTED_COMPOSER_DESCRIPTOR)
        },
    ).scopedMatchAllOrNull().orEmpty().let { matches ->
        requireExactlyOne("NewX nested-quote body composable", matches)
    }
    val bodyMethod = bodyMatch.method
    val instructions = bodyMethod.instructions.toList()

    fun uniqueFieldRead(field: FieldReference, label: String) = requireExactlyOne(
        "$label read in $bodyMethod",
        instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ins.getReference<FieldReference>()?.toString() == field.toString()
        },
    )

    val textRead = uniqueFieldRead(textField, "NewX nested-quote text")
    val rangeRead = uniqueFieldRead(rangeField, "NewX nested-quote displayTextRange")
    val entityListRead = uniqueFieldRead(entityListField, "NewX nested-quote entityList")
    val textReg = (textRead.value as TwoRegisterInstruction).registerA
    val rangeReg = (rangeRead.value as TwoRegisterInstruction).registerA
    val entityListReg = (entityListRead.value as TwoRegisterInstruction).registerA
    val lastReadIndex = maxOf(textRead.index, rangeRead.index, entityListRead.index)
    val watchedReads = listOf(
        textRead.index to textReg,
        rangeRead.index to rangeReg,
        entityListRead.index to entityListReg,
    )

    val composerChangedCalls = instructions.withIndex().filter { (idx, ins) ->
        if (idx <= lastReadIndex) return@filter false
        if (ins.opcode !in QUOTED_COMPOSER_INVOKES) return@filter false
        val ref = ins.getReference<MethodReference>() ?: return@filter false
        if (!ref.definingClass.startsWith("Landroidx/compose/runtime/") ||
            ref.returnType != "Z" ||
            ref.parameterTypes.map(CharSequence::toString) != listOf(QUOTED_OBJECT_DESCRIPTOR)
        ) return@filter false
        val argReg = ins.registersUsed.getOrNull(1) ?: return@filter false
        watchedReads.any { (readIdx, readReg) ->
            instructions.valueReachesRegister(readIdx, readReg, idx, argReg)
        }
    }
    val hookIndex = composerChangedCalls.minOfOrNull { it.index }
        ?: throw PatchException("NewX nested-quote Composer.changed check not found after field reads in $bodyMethod")

    for ((readIdx, readReg) in watchedReads) {
        if (!instructions.valueReachesRegister(readIdx, readReg, hookIndex, readReg)) {
            throw PatchException(
                "NewX nested-quote register v$readReg was overwritten before Composer check in $bodyMethod",
            )
        }
    }

    bodyMethod.insertHook(
        index = hookIndex,
        excludedRegisters = setOf(textReg, rangeReg, entityListReg),
        relocateBranchTargets = true,
    ) {
        emitQuotedTranslationHook(
            translatorMethodName = "translateNestedQuotedPost",
            textReg = textReg,
            rangeReg = rangeReg,
            entityListReg = entityListReg,
            rangeDescriptor = rangeDescriptor,
            entityListDescriptor = entityListDescriptor,
        )
    }
}

private fun hookQuotedPostComposable(
    method: MutableMethod,
    rangeDescriptor: String,
    entityListDescriptor: String,
) {
    val params = method.parameterTypes.map(CharSequence::toString)
    val rangeParamIndex = requireExactlyOne(
        "NewX quoted-post DisplayTextRange parameter in $method",
        params.withIndex().filter { it.value == rangeDescriptor },
    ).index
    val entityListParamIndex = requireExactlyOne(
        "NewX quoted-post PostEntityList parameter in $method",
        params.withIndex().filter { it.value == entityListDescriptor },
    ).index
    val textParamIndex = requireExactlyOne(
        "NewX quoted-post text String parameter before DisplayTextRange in $method",
        params.withIndex().filter { it.index < rangeParamIndex && it.value == QUOTED_STRING_DESCRIPTOR },
    ).index

    val instructions = method.instructions.toList()
    val startRestartIndex = requireExactlyOne(
        "NewX quoted-post startRestartGroup call in $method",
        instructions.withIndex().filter { (index, instruction) ->
            if (index > 40) return@filter false
            if (instruction.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)) return@filter false
            val ref = instruction.getReference<MethodReference>() ?: return@filter false
            ref.definingClass.startsWith("Landroidx/compose/runtime/") &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                ref.returnType == ref.definingClass
        },
    ).index

    val hookIndex =
        if (instructions.getOrNull(startRestartIndex + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            startRestartIndex + 2
        } else {
            startRestartIndex + 1
        }

    val textReg = method.quotedParameterRegister(textParamIndex)
    val rangeReg = method.quotedParameterRegister(rangeParamIndex)
    val entityListReg = method.quotedParameterRegister(entityListParamIndex)

    // Verify none of the three registers was already copied into a local before startRestartGroup.
    val watchedRegs = setOf(textReg, rangeReg, entityListReg)
    val premoved = (0 until hookIndex).any { idx ->
        val ins = instructions[idx]
        ins.opcode in QUOTED_MOVE_OBJECT_OPCODES &&
            ins is TwoRegisterInstruction &&
            ins.registerB in watchedRegs
    }
    if (premoved) {
        throw PatchException("NewX quoted-post parameter register was copied before startRestartGroup in $method")
    }

    method.insertHook(
        index = hookIndex,
        excludedRegisters = setOf(textReg, rangeReg, entityListReg),
        relocateBranchTargets = true,
    ) {
        emitQuotedTranslationHook(
            translatorMethodName = "translateQuotedPost",
            textReg = textReg,
            rangeReg = rangeReg,
            entityListReg = entityListReg,
            rangeDescriptor = rangeDescriptor,
            entityListDescriptor = entityListDescriptor,
        )
    }
}

private fun Block.emitQuotedTranslationHook(
    translatorMethodName: String,
    textReg: Int,
    rangeReg: Int,
    entityListReg: Int,
    rangeDescriptor: String,
    entityListDescriptor: String,
) {
    val resultReg = scratchRegister(RegisterLimit.FOUR_BIT)
    val arg1Reg = scratchRegister(RegisterLimit.FOUR_BIT)
    val arg2Reg = scratchRegister(RegisterLimit.FOUR_BIT)

    move(resultReg, textReg, QUOTED_STRING_DESCRIPTOR)
    move(arg1Reg, rangeReg, QUOTED_OBJECT_DESCRIPTOR)
    move(arg2Reg, entityListReg, QUOTED_OBJECT_DESCRIPTOR)
    invokeStatic(
        methodReference(
            "$QUOTED_TRANSLATOR_DESCRIPTOR->$translatorMethodName(" +
                "$QUOTED_STRING_DESCRIPTOR$QUOTED_OBJECT_DESCRIPTOR$QUOTED_OBJECT_DESCRIPTOR)$QUOTED_OBJECT_DESCRIPTOR",
        ),
        resultReg,
        arg1Reg,
        arg2Reg,
    )
    moveResult(resultReg, QUOTED_OBJECT_DESCRIPTOR)
    ifEqz(resultReg, Target.Original)

    invokeStatic(
        methodReference(
            "$QUOTED_TRANSLATOR_DESCRIPTOR->resultText($QUOTED_OBJECT_DESCRIPTOR)$QUOTED_STRING_DESCRIPTOR",
        ),
        resultReg,
    )
    moveResult(arg1Reg, QUOTED_STRING_DESCRIPTOR)
    move(textReg, arg1Reg, QUOTED_STRING_DESCRIPTOR)

    invokeStatic(
        methodReference(
            "$QUOTED_TRANSLATOR_DESCRIPTOR->resultDisplayTextRange($QUOTED_OBJECT_DESCRIPTOR)$QUOTED_OBJECT_DESCRIPTOR",
        ),
        resultReg,
    )
    moveResult(arg1Reg, QUOTED_OBJECT_DESCRIPTOR)
    checkCast(arg1Reg, rangeDescriptor)
    move(rangeReg, arg1Reg, rangeDescriptor)

    invokeStatic(
        methodReference(
            "$QUOTED_TRANSLATOR_DESCRIPTOR->resultEntityList($QUOTED_OBJECT_DESCRIPTOR)$QUOTED_OBJECT_DESCRIPTOR",
        ),
        resultReg,
    )
    moveResult(arg1Reg, QUOTED_OBJECT_DESCRIPTOR)
    checkCast(arg1Reg, entityListDescriptor)
    move(entityListReg, arg1Reg, entityListDescriptor)
}

private fun MutableMethod.withQuotedLocals(owner: MutableClass, locals: Int): MutableMethod {
    val impl = implementation
        ?: throw PatchException("NewX quoted-post bridge has no implementation: $this")
    val currentLocals = impl.registerCount - numberOfParameterRegisters
    if (currentLocals >= locals) return this
    return cloneMutable(additionalRegisters = locals - currentLocals).also { clone ->
        owner.methods.remove(this)
        owner.methods.add(clone)
    }
}

private fun MutableMethod.quotedParameterRegister(parameterIndex: Int): Int {
    val parameterStart = p0Register + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return parameterStart + parameterTypes.take(parameterIndex).sumOf { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
}
