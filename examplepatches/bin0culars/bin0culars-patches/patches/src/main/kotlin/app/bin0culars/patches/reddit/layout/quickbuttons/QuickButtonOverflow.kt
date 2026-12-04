package app.bin0culars.patches.reddit.layout.quickbuttons

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FUNCTION1_TYPE = "Lkotlin/jvm/functions/Function1;"
private const val OVERFLOW_EVENT_CLASS = "Lcom/reddit/feeds/ui/events/OnOverflowMenuOpened;"
private const val OVERFLOW_MENU_TYPE = "Lcom/reddit/feeds/ui/OverflowMenuType;"
private const val OVERFLOW_MENU_TRIGGER = "Lcom/reddit/feeds/ui/OverflowMenuTrigger;"
private const val DETAIL_VIEW_MODEL_CLASS = "Lcom/reddit/postdetail/refactor/RedditPostDetailViewModel;"
private const val TOP_BAR_OVERFLOW_HANDLER_CLASS =
    "Lcom/reddit/postdetail/refactor/events/handlers/topappbar/TopAppBarOnOverflowMenuClickedEventHandler;"
private const val LINK_TYPE = "Lcom/reddit/domain/model/Link;"

internal fun findUnitReturn(method: Method): Pair<Int, FieldReference> {
    val instrs = method.instructions.toList()
    return (instrs.size - 2 downTo 0).firstNotNullOfOrNull { i ->
        val sget = instrs[i]
        val ret = instrs[i + 1]
        if (sget.opcode == Opcode.SGET_OBJECT && ret.opcode == Opcode.RETURN_OBJECT) {
            val field = (sget as? ReferenceInstruction)?.reference as? FieldReference
            if (field?.definingClass == "Lkotlin/Unit;" &&
                (sget as OneRegisterInstruction).registerA == (ret as OneRegisterInstruction).registerA
            ) {
                i to field
            } else {
                null
            }
        } else {
            null
        }
    } ?: throw PatchException("Could not find Unit return in ${method.definingClass}->${method.name}")
}

private fun isMoveOpcode(opcode: Opcode): Boolean = when (opcode) {
    Opcode.MOVE,
    Opcode.MOVE_FROM16,
    Opcode.MOVE_16,
    Opcode.MOVE_OBJECT,
    Opcode.MOVE_OBJECT_FROM16,
    Opcode.MOVE_OBJECT_16,
    -> true

    else -> false
}

private fun findBackwardIget(
    instrs: List<Instruction>,
    fromExclusive: Int,
    targetReg: Int,
    opcode: Opcode,
    expectedType: String,
): FieldReference? {
    var reg = targetReg
    var result: FieldReference? = null
    var i = fromExclusive - 1
    var done = false
    while (i >= 0 && !done) {
        val instr = instrs[i]
        val oneReg = instr as? OneRegisterInstruction
        when {
            instr.opcode == Opcode.CHECK_CAST ||
                oneReg == null ||
                !instr.opcode.setsRegister() ||
                oneReg.registerA != reg -> i--

            instr.opcode == opcode -> {
                val ref = (instr as? ReferenceInstruction)?.reference as? FieldReference
                if (ref != null && ref.type == expectedType) {
                    result = ref
                }
                done = true
            }

            isMoveOpcode(instr.opcode) -> {
                reg = (instr as TwoRegisterInstruction).registerB
                i--
            }

            else -> done = true
        }
    }
    return result
}

private data class RepostIgets(
    val linkId: FieldReference,
    val uniqueId: FieldReference,
    val promoted: FieldReference,
    val sink: FieldReference,
)

private fun resolveRepostIgets(repostMethod: Method, ctorIdx: Int): RepostIgets {
    val instrs = repostMethod.instructions.toList()
    val ctorInstr = instrs[ctorIdx]
    val ctorRef = (ctorInstr as ReferenceInstruction).reference as MethodReference
    val ctorRegs = ctorInstr.registersUsed
    val boolParamIdx = ctorRef.parameterTypes.indexOfFirst { it.toString() == "Z" }
    val promotedRegOffset = if (boolParamIdx >= 0) {
        1 + ctorRef.parameterTypes.take(boolParamIdx).sumOf { paramWidth(it.toString()) }
    } else {
        Int.MAX_VALUE
    }
    if (boolParamIdx < 0 || ctorRegs.size < 3 || ctorRegs.size <= promotedRegOffset) {
        throw PatchException("Unexpected OnClickRepost.<init> signature in ${repostMethod.definingClass}")
    }

    val linkId = findBackwardIget(instrs, ctorIdx, ctorRegs[1], Opcode.IGET_OBJECT, "Ljava/lang/String;")
    val uniqueId = findBackwardIget(instrs, ctorIdx, ctorRegs[2], Opcode.IGET_OBJECT, "Ljava/lang/String;")
    val promoted = findBackwardIget(instrs, ctorIdx, ctorRegs[promotedRegOffset], Opcode.IGET_BOOLEAN, "Z")

    val invokeLimit = minOf(ctorIdx + 10, instrs.size)
    val invokeSinkIdx = (ctorIdx + 1 until invokeLimit).firstOrNull { i ->
        val instr = instrs[i]
        val isInvoke = instr.opcode == Opcode.INVOKE_INTERFACE || instr.opcode == Opcode.INVOKE_INTERFACE_RANGE
        val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
        isInvoke && ref?.definingClass == FUNCTION1_TYPE && ref.name == "invoke"
    }
    val sinkReg = invokeSinkIdx?.let { instrs[it].registersUsed.firstOrNull() }
    val sink = sinkReg?.let { findBackwardIget(instrs, invokeSinkIdx, it, Opcode.IGET_OBJECT, FUNCTION1_TYPE) }

    if (listOf(linkId, uniqueId, promoted, sink).contains(null)) {
        throw PatchException("Could not resolve OnClickRepost fields in ${repostMethod.definingClass}")
    }

    return RepostIgets(
        requireNotNull(linkId),
        requireNotNull(uniqueId),
        requireNotNull(promoted),
        requireNotNull(sink),
    )
}

private fun resolveOverflowPostIdField(elementType: String): Pair<FieldReference, String> {
    val overflowClass = classDefBy(OVERFLOW_EVENT_CLASS)
    val overflowCtor = overflowClass.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 7 &&
            method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            method.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            method.parameterTypes[2].toString() == "Z" &&
            method.parameterTypes[3].toString() == OVERFLOW_MENU_TYPE &&
            method.parameterTypes[4].toString() == OVERFLOW_MENU_TRIGGER &&
            method.parameterTypes[6].toString() == "Z"
    } ?: throw PatchException("Could not find <init> in $OVERFLOW_EVENT_CLASS")
    val postIdType = overflowCtor.parameterTypes[5].toString()
    val ctorParams = overflowCtor.parameterTypes.joinToString("") { it.toString() }
    val postIdField = classDefBy(elementType).fields.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == postIdType
    } ?: throw PatchException("Could not find $postIdType field in $elementType")
    return postIdField to ctorParams
}

private fun patchFeedOpenOverflow() {
    val repostMethod = FeedRepostClickFingerprint.method
    val ctorIdx = FeedRepostClickFingerprint.instructionMatches.first().index
    val igets = resolveRepostIgets(repostMethod, ctorIdx)

    val lambdaClass = FeedRepostClickFingerprint.classDef
    val lambdaType = lambdaClass.type
    val holderType = igets.sink.definingClass
    val elementType = igets.linkId.definingClass
    val lambdaHolderField = lambdaClass.fields.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == holderType
    } ?: throw PatchException("Could not find $holderType field in $lambdaType")
    val lambdaElementField = lambdaClass.fields.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == elementType
    } ?: throw PatchException("Could not find $elementType field in $lambdaType")

    val (postIdField, overflowCtorParams) = resolveOverflowPostIdField(elementType)

    fillBridge(
        "feedOpenOverflow",
        locals = 9,
        """
            instance-of v0, p0, $lambdaType
            if-eqz v0, :not_feed
            check-cast p0, $lambdaType
            iget-object v8, p0, $lambdaType->${lambdaHolderField.name}:$holderType
            if-eqz v8, :not_feed
            iget-object v8, v8, $holderType->${igets.sink.name}:$FUNCTION1_TYPE
            if-eqz v8, :not_feed
            iget-object p0, p0, $lambdaType->${lambdaElementField.name}:$elementType
            if-eqz p0, :not_feed
            new-instance v0, $OVERFLOW_EVENT_CLASS
            iget-object v1, p0, $elementType->${igets.linkId.name}:Ljava/lang/String;
            iget-object v2, p0, $elementType->${igets.uniqueId.name}:Ljava/lang/String;
            iget-boolean v3, p0, $elementType->${igets.promoted.name}:Z
            sget-object v4, $OVERFLOW_MENU_TYPE->POST_DEFAULT:$OVERFLOW_MENU_TYPE
            sget-object v5, $OVERFLOW_MENU_TRIGGER->MENU_ICON:$OVERFLOW_MENU_TRIGGER
            iget-object v6, p0, $elementType->${postIdField.name}:${postIdField.type}
            const/4 v7, 0x0
            invoke-direct/range { v0 .. v7 }, $OVERFLOW_EVENT_CLASS-><init>($overflowCtorParams)V
            invoke-interface { v8, v0 }, $FUNCTION1_TYPE->invoke(Ljava/lang/Object;)Ljava/lang/Object;
            const/4 v0, 0x1
            return v0
            :not_feed
            const/4 v0, 0x0
            return v0
        """,
    )
}

private fun hookShowActionSheet() {
    val showMethod = ShowActionSheetFingerprint.method
    val (_, unitField) = findUnitReturn(showMethod)
    val originalFirst = showMethod.instructions.firstOrNull()
        ?: throw PatchException("No instructions in ${showMethod.definingClass}->${showMethod.name}")
    val invokeCall = if (showMethod.p0Register > 15) {
        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onFeedOverflowReady(Ljava/lang/Object;)Z"
    } else {
        "invoke-static { p0 }, $EXTENSION_CLASS->onFeedOverflowReady(Ljava/lang/Object;)Z"
    }
    showMethod.addInstructionsWithLabels(
        0,
        """
            $invokeCall
            move-result v0
            if-eqz v0, :show
            sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}
            return-object v0
        """.trimIndent(),
        ExternalLabel("show", originalFirst),
    )
}

private fun patchPostDetailLink() {
    val topBarHandlerClass = classDefBy(TOP_BAR_OVERFLOW_HANDLER_CLASS)
    val linkHelperRef = topBarHandlerClass.methods
        .filter { it.name == "handleEvent" }
        .firstNotNullOfOrNull { method ->
            method.implementation?.instructions?.firstNotNullOfOrNull { instr ->
                if (instr.opcode == Opcode.INVOKE_STATIC || instr.opcode == Opcode.INVOKE_STATIC_RANGE) {
                    val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.takeIf { it.returnType == LINK_TYPE && it.parameterTypes.size == 1 }
                } else {
                    null
                }
            }
        } ?: throw PatchException("Could not find Link helper in $TOP_BAR_OVERFLOW_HANDLER_CLASS->handleEvent")

    val stateProducerType = linkHelperRef.parameterTypes[0].toString()
    val stateProducerField = classDefBy(DETAIL_VIEW_MODEL_CLASS).fields.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == stateProducerType
    } ?: throw PatchException("Could not find $stateProducerType field in $DETAIL_VIEW_MODEL_CLASS")

    fillBridge(
        "detailLink",
        locals = 1,
        """
            if-eqz p0, :null_vm
            check-cast p0, $DETAIL_VIEW_MODEL_CLASS
            iget-object v0, p0, $DETAIL_VIEW_MODEL_CLASS->${stateProducerField.name}:$stateProducerType
            if-eqz v0, :null_vm
            invoke-static { v0 }, ${linkHelperRef.definingClass}->${linkHelperRef.name}($stateProducerType)$LINK_TYPE
            move-result-object v0
            return-object v0
            :null_vm
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

internal fun patchOverflowQuickButtons(unitField: FieldReference) {
    fillBridge(
        "kotlinUnit",
        locals = 1,
        """
            sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}
            return-object v0
        """,
    )
    patchFeedOpenOverflow()
    hookShowActionSheet()
    patchPostDetailLink()
}
