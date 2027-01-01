package app.prism.integration.twitter.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

internal const val DEDICATED_ACTION = "Lapp/prism/integration/twitter/PrismDedicatedAction;"
private const val BAR = "Lcom/x/inlineactionbar/"
private const val POST = "Lcom/x/urt/items/post/"
private const val WRAPPED_COMPOSABLE = "Landroidx/compose/runtime/internal/"
private const val FOUNDATION_LAYOUT = "Landroidx/compose/foundation/layout/"
private const val STRING = "Ljava/lang/String;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val LIST = "Ljava/util/List;"
private const val INDEX_SET = "Ljava/util/LinkedHashSet;"
private const val SELECT_ARGS = "I${ARRAY_LIST}${ARRAY_LIST}I${ARRAY_LIST}"
private const val MENU = "Lkotlin/jvm/functions/Function1;"

internal fun installDedicatedInlineAction(
    stockIcon: Method,
    lookup: MethodReference,
    iconRender: MethodReference,
    iconConstructor: MethodReference,
    unit: FieldReference,
    iconId: Int,
    savedIconId: Int,
    labelId: Int,
    editLabelId: Int,
) {
    val postType = findInlinePlacementFlag().definingClass
    val barState = Fingerprint(
        definingClass = BAR,
        name = "toString",
        filters = listOf(string("InlineActionBarState(entries=")),
    ).matchAllOrNull()?.singleOrNull()?.originalClassDef
        ?: throw PatchException("Expected one NewX inline action bar state")
    val stateConstructor = barState.methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 9 && it.parameterTypes.last().toString() == MENU
    } ?: throw PatchException("Expected the NewX inline action bar state constructor with an event callback")
    val stateFields = stateConstructor.instructions.mapNotNull { instruction ->
        instruction.getReference<FieldReference>()?.takeIf { field ->
            field.definingClass == barState.type && instruction.opcode in setOf(Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN)
        }
    }
    val stores = stateConstructor.instructions.filter { it.getReference<FieldReference>() in stateFields }
    if (stateFields.map { it.type } != stateConstructor.parameterTypes.map(CharSequence::toString) ||
        stores.withIndex().any { (index, instruction) ->
            val registers = instruction as TwoRegisterInstruction
            registers.registerA != stateConstructor.implementation!!.registerCount - 9 + index ||
                registers.registerB != stateConstructor.implementation!!.registerCount - 10
        }
    ) throw PatchException("NewX inline action bar fields no longer follow the state constructor")

    val useSite = Fingerprint(
        isStatic = true,
        parameters = listOf(postType, FOUNDATION_LAYOUT, POST, "Lkotlin/jvm/functions/Function0;", "Lcom/x/urt/scroll/",
            MODIFIER, COMPOSER, "I"),
        returnType = "V",
        filters = listOf(
            fieldAccess(definingClass = postType, type = barState.type, opcode = Opcode.IGET_OBJECT),
            methodCall(definingClass = BAR, returnType = "V", opcode = Opcode.INVOKE_STATIC_RANGE),
        ),
    ).matchAllOrNull()?.singleOrNull() ?: throw PatchException("Expected one main NewX post action row")
    val (stateFieldRead, rowCall) = useSite.instructionMatches
    val row = rowCall.methodReference
    val rowParameters = row.parameterTypes.map(CharSequence::toString)
    if (rowParameters.firstOrNull() != barState.type ||
        rowParameters.getOrNull(1)?.startsWith(WRAPPED_COMPOSABLE) != true ||
        rowParameters.count { it == COMPOSER } != 1 || rowParameters.last() != "I"
    ) throw PatchException("NewX post action row arguments changed")
    val stateRegister = rowCall.getInstruction<RegisterRangeInstruction>().startRegister
    val leadingParameters = rowParameters.takeWhile { it != COMPOSER }
    val composerRegister = stateRegister + leadingParameters.size + leadingParameters.count { it == "J" || it == "D" }
    val rowCode = useSite.originalMethod.instructions.take(rowCall.index)
    val stateMove = rowCode.lastOrNull {
        it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == stateRegister
    } as? TwoRegisterInstruction
    if (stateMove?.opcode != Opcode.MOVE_OBJECT_FROM16) {
        throw PatchException("NewX action bar call does not receive the matched post state")
    }
    val stateSourceIndex = rowCode.take(rowCode.indexOf(stateMove)).indexOfLast {
        it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == stateMove.registerB
    }
    val stateSource = rowCode.getOrNull(stateSourceIndex) as? TwoRegisterInstruction
    if (stateSource?.opcode != Opcode.IGET_OBJECT ||
        stateSource.getReference<FieldReference>() != stateFieldRead.fieldReference
    ) throw PatchException("NewX action bar state does not come from the matched post")
    val postRegister = stateSource.registerB
    if (rowCode.drop(stateSourceIndex + 1).any {
            it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.let { write ->
                write.registerA == postRegister || (it.opcode.setsWideRegister() && write.registerA + 1 == postRegister)
            } == true
        }
    ) throw PatchException("NewX overwrites the post register before rendering the action row")

    val context = Fingerprint(
        isStatic = true,
        parameters = listOf(postType, "${POST}grok/", MODIFIER, WRAPPED_COMPOSABLE, COMPOSER, "I", "I"),
        filters = listOf(
            fieldAccess(definingClass = "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;",
                opcode = Opcode.SGET_OBJECT),
            methodCall(returnType = OBJECT, opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately()),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            checkCast("Landroid/content/Context;", MatchAfterImmediately()),
        ),
    ).matchAllOrNull()?.singleOrNull()?.instructionMatches
        ?: throw PatchException("Expected the NewX Compose activity context")

    bindDedicatedState(stateConstructor, stateFields, postType, context[0].fieldReference,
        context[1].methodReference, unit)
    bindSnapshotState()
    bindDedicatedDrawing(
        stockIcon, useSite.originalMethod, lookup, iconRender, iconConstructor, iconId, savedIconId, labelId, editLabelId,
    )
    bindDedicatedLayout(row, stateFields.last())

    useSite.method.addInstructions(rowCall.index, """
        move-object/from16 t0, v$stateRegister
        move-object/from16 t1, v$postRegister
        move-object/from16 t2, v$composerRegister
        invoke-static/range {t0 .. t2}, $DEDICATED_ACTION->bindState($OBJECT$OBJECT$OBJECT)$OBJECT
        move-result-object v$stateRegister
        check-cast v$stateRegister, ${barState.type}
    """)
}

private fun bindDedicatedState(
    constructor: MethodReference,
    fields: List<FieldReference>,
    postType: String,
    contextLocal: FieldReference,
    consume: MethodReference,
    unit: FieldReference,
) {
    val stateType = constructor.definingClass
    val postId = findPostField(postType, "postId")
    val author = findPostField(postType, "author")
    val screenName = findPermalinkScreenName(postId.type, author.type)
    val name = findAuthorName(author.type)
    val copyFields = fields.dropLast(1).mapIndexed { index, field ->
        val opcode = if (field.type == "Z") "iget-boolean" else "iget-object"
        "$opcode v${index + 1}, p0, $field"
    }.joinToString("\n")

    bindDedicatedBridge("bindState", listOf(OBJECT, OBJECT, OBJECT), 13, """
        sget-boolean v0, $PRISM_ACTION->enabled:Z
        if-eqz v0, :stock
        check-cast p0, $stateType
        check-cast p1, $postType
        check-cast p2, ${consume.definingClass}
        iget-object v3, p1, $postId
        if-eqz v3, :stock
        invoke-static {v3}, Ljava/lang/String;->valueOf($OBJECT)$STRING
        move-result-object v3
        iget-object v7, p1, $author
        const/4 v4, 0x0
        const/4 v5, 0x0
        if-eqz v7, :author_read
        invoke-interface {v7}, $screenName
        move-result-object v4
        invoke-interface {v7}, $name
        move-result-object v5
        :author_read
        sget-object v2, $contextLocal
        invoke-virtual {p2, v2}, $consume
        move-result-object v2
        check-cast v2, Landroid/content/Context;
        iget-object v1, p0, ${fields.last()}
        sget-object v6, $unit
        new-instance v0, $DEDICATED_ACTION
        invoke-direct/range {v0 .. v6}, $DEDICATED_ACTION-><init>(${MENU}Landroid/content/Context;$STRING$STRING$STRING$OBJECT)V
        move-object v9, v0
        new-instance v0, $stateType
        $copyFields
        invoke-direct/range {v0 .. v9}, $constructor
        return-object v0
        :stock
        return-object p0
    """)
}

private fun bindDedicatedLayout(row: MethodReference, actionSink: FieldReference) {
    val rowOwner = classDefByOrNull(row.definingClass)
        ?: throw PatchException("NewX inline row owner was not found")
    val packed = rowOwner.methods.singleOrNull {
        it.parameterTypes.map(CharSequence::toString).let { types ->
            types.size == 10 && types.first().startsWith(FOUNDATION_LAYOUT) &&
                types.subList(1, 6) == listOf("F", "F", "Z", "F", "F") &&
                types[6] == MODIFIER && types[7].startsWith(WRAPPED_COMPOSABLE)
        }
    } ?: throw PatchException("Expected one NewX packed action row")
    val padding = packed.parameterTypes.first().toString()
    val rowMethod = mutableClassDefBy(row.definingClass).methods.single { it == row }
    val rowCode = rowMethod.instructions
    val measureCall = rowCode.indexOfFirst { it.getReference<MethodReference>() == packed }
    val renderConstructor = rowCode.mapNotNull { it.getReference<MethodReference>() }.distinct().singleOrNull {
        it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == actionSink.definingClass &&
            it.parameterTypes.size == 20
    } ?: throw PatchException("Expected one NewX action row content lambda")
    val captureIndex = rowCode.indexOfFirst { it.getReference<MethodReference>() == renderConstructor }
    val capture = rowCode[captureIndex] as? RegisterRangeInstruction
        ?: throw PatchException("Expected a NewX inline content capture range")
    val foundPackedBranch = (captureIndex + 1 until measureCall).filter {
        rowCode[it].opcode == Opcode.IF_EQZ
    }.firstOrNull() ?: throw PatchException("NewX inline row no longer selects its packed layout after capture")
    val packedBranch = foundPackedBranch + 3
    if (rowCode.getOrNull(packedBranch)?.opcode != Opcode.IF_EQZ) {
        throw PatchException("Expected a packed layout condition after the NewX row visibility check")
    }
    val packedFlag = (rowCode[packedBranch] as OneRegisterInstruction).registerA
    val contentClass = mutableClassDefBy(renderConstructor.definingClass)
    val flag = ImmutableField(contentClass.type, "prismPackedRow", "Z",
        AccessFlags.PUBLIC.value or AccessFlags.SYNTHETIC.value, null, emptySet(), emptySet()).toMutable()
    contentClass.fields.add(flag)
    rowMethod.addInstructions(captureIndex + 1, """
        move/from16 t0, v$packedFlag
        iput-boolean t0, v${capture.startRegister}, $flag
    """)

    val stateField = contentClass.fields.singleOrNull { it.type == actionSink.definingClass }
        ?: throw PatchException("Expected one NewX row content state field")
    val content = contentClass.methods.singleOrNull { it.name == "invoke" && it.parameterTypes.size == 3 }
        ?: throw PatchException("Expected the NewX action row content renderer")
    val code = content.instructions
    val supplementary = code.withIndex().filter { (_, instruction) ->
        val ref = instruction.getReference<MethodReference>()
        ref?.definingClass == row.definingClass && ref.parameterTypes.size == 5 &&
            ref.parameterTypes[1].toString() == padding && ref.parameterTypes[2].toString() == "F" &&
            ref.parameterTypes[3].toString() == COMPOSER
    }
    if (supplementary.size != 2) throw PatchException("Expected the two NewX supplementary action positions")
    val (index, instruction) = supplementary.last()
    val iconSize = code[index - 1] as? TwoRegisterInstruction
    val arguments = instruction as? FiveRegisterInstruction
    if (iconSize?.opcode != Opcode.MOVE_FROM16 || arguments?.registerE != iconSize.registerA ||
        code[index + 2].opcode != Opcode.GOTO || code[index + 6].opcode != Opcode.GOTO
    ) throw PatchException("Expected the two NewX completion paths of the active action row")
    val startGroup = code[index + 4].getReference<MethodReference>()
    val endGroup = code[index + 1].getReference<MethodReference>()
    if (startGroup?.parameterTypes != listOf("I") || startGroup.returnType != "V" ||
        endGroup?.parameterTypes != listOf("Z") || endGroup.returnType != "V" ||
        code[index + 5].getReference<MethodReference>() != endGroup
    ) throw PatchException("Expected the adjacent NewX supplementary action composition group")

    for (exit in listOf(index + 6, index + 2)) {
        content.addInstructions(exit, """
            move-object/from16 t0, p0
            iget-boolean t0, t0, $flag
            if-eqz t0, :prism_no_child
            const t0, 0x50524953
            invoke-virtual {v${arguments.registerF}, t0}, $startGroup
            move-object/from16 t0, p0
            iget-object t0, t0, $stateField
            iget-object t0, t0, $actionSink
            invoke-static {t0, v${arguments.registerF}, v${iconSize.registerB}}, $DEDICATED_ACTION->render($OBJECT${OBJECT}F)V
            const/4 t0, 0x0
            invoke-virtual {v${arguments.registerF}, t0}, $endGroup
            :prism_no_child
        """)
    }

    val policy = packed.instructions.mapNotNull { it.getReference<MethodReference>() }.distinct().singleOrNull {
        val types = it.parameterTypes.map(CharSequence::toString)
        it.name == "<init>" && it.definingClass.startsWith(BAR) && types.size == 9 &&
            types.first() == padding && types[1].startsWith("Landroidx/compose/ui/unit/") &&
            types.drop(2) == List(6) { "F" } + "Z"
    } ?: throw PatchException("Expected the NewX packed action row measure policy")
    val measure = mutableClassDefBy(policy.definingClass).methods.singleOrNull {
        it.parameterTypes.size == 3 && it.parameterTypes[1].toString() == LIST &&
            it.parameterTypes[2].toString() == "J" && it.returnType.startsWith("Landroidx/compose/ui/layout/")
    } ?: throw PatchException("Expected the NewX packed row measurement function")
    bindDedicatedMeasurement(rowOwner.type, measure)
}

private fun bindDedicatedMeasurement(rowOwner: String, measure: MutableMethod) {
    val selectors = measure.instructions.withIndex().filter { (_, instruction) ->
        val ref = instruction.getReference<MethodReference>()
        ref?.definingClass == rowOwner && ref.returnType == INDEX_SET &&
            ref.parameterTypes.joinToString("") == SELECT_ARGS
    }
    val selector = selectors.mapNotNull { it.value.getReference<MethodReference>() }.distinct().singleOrNull()
    if (selectors.size != 3 || selector == null) throw PatchException("Expected three NewX packed row slot selections")
    val parent = measure.instructions.mapNotNull { it.getReference<MethodReference>() }.distinct().singleOrNull {
        it.definingClass == rowOwner && it.parameterTypes.size == 1 &&
            it.parameterTypes[0].startsWith("Landroidx/compose/ui/layout/") && it.returnType.startsWith(BAR)
    } ?: throw PatchException("Expected the NewX action cell parent data resolver")
    val resolveParent = classDefByOrNull(rowOwner)?.methods?.single { it == parent }?.instructions
        ?.mapNotNull { it.getReference<MethodReference>() }?.singleOrNull {
            it.definingClass == parent.parameterTypes.single().toString() && it.returnType == OBJECT
        } ?: throw PatchException("Expected the NewX action cell parent data accessor")
    val slotType = parent.returnType
    val slotConstructor = classDefByOrNull(slotType)?.methods?.singleOrNull {
        it.name == "<init>" && it.parameterTypes.size == 3
    } ?: throw PatchException("Expected the NewX icon-only cell metadata constructor")
    val kind = classDefByOrNull(slotConstructor.parameterTypes.last().toString())?.fields?.singleOrNull {
        it.name == "IconOnly"
    } ?: throw PatchException("Expected the NewX icon-only cell kind")
    val toPixels = measure.instructions.mapNotNull { it.getReference<MethodReference>() }.distinct().singleOrNull {
        it.definingClass.startsWith("Landroidx/compose/ui/unit/") && it.parameterTypes == listOf("F") && it.returnType == "I"
    } ?: throw PatchException("Expected the NewX action dimension conversion")

    bindDedicatedBridge("createSlot", emptyList(), 4, """
        new-instance v0, $slotType
        const/4 v1, 0x0
        const/4 v2, 0x1
        sget-object v3, $kind
        invoke-direct {v0, v1, v2, v3}, $slotConstructor
        return-object v0
    """)
    bindDedicatedBridge("parentData", listOf(OBJECT), 2, """
        check-cast p0, ${resolveParent.definingClass}
        invoke-interface {p0}, $resolveParent
        move-result-object v0
        return-object v0
    """)
    bindDedicatedBridge("tapTarget", listOf(OBJECT), 2, """
        check-cast p0, ${toPixels.definingClass}
        const/high16 v0, 0x42400000
        invoke-interface {p0, v0}, $toPixels
        move-result v0
        return v0
    """)
    bindDedicatedBridge("selectNative", selector.parameterTypes.map(CharSequence::toString), 5, """
        invoke-static/range {p0 .. p4}, $selector
        move-result-object v0
        return-object v0
    """)

    for ((index, instruction) in selectors.asReversed()) {
        val args = instruction as FiveRegisterInstruction
        val previousSize = measure.instructions.size
        measure.addInstructions(index, """
            move/from16 t0, v${args.registerC}
            move-object/from16 t1, v${args.registerD}
            move-object/from16 t2, v${args.registerE}
            move/from16 t3, v${args.registerF}
            move-object/from16 t4, v${args.registerG}
            move-object/from16 t5, p2
            move-object/from16 t6, p1
            const/16 t7, ${if (index == selectors.last().index) 1 else 0}
            invoke-static/range {t0 .. t7}, $DEDICATED_ACTION->selectSlots($SELECT_ARGS$LIST${OBJECT}Z)$INDEX_SET
        """)
        measure.removeInstructions(index + measure.instructions.size - previousSize, 1)
    }
}

internal fun bindDedicatedBridge(name: String, parameters: List<String>, locals: Int, code: String) =
    bindPrismBridge(DEDICATED_ACTION, name, parameters, locals, code)
