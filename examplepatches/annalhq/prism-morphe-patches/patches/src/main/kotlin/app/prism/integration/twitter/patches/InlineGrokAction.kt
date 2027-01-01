package app.prism.integration.twitter.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchBeforeWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val POST = "Lcom/x/urt/items/post/"
private const val GROK = "${POST}grok/"
private const val CONTEXT = "Landroid/content/Context;"
private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"
private const val TAP = "Lkotlin/jvm/functions/Function0;"
private const val MENU = "Lkotlin/jvm/functions/Function1;"
private const val COMPOSABLE = "Landroidx/compose/runtime/internal/"
internal const val PRISM_ACTION = "Lapp/prism/integration/twitter/PrismInlineAction;"

internal fun replaceInlineGrokAction(
    unit: FieldReference,
    labelId: Int,
    editLabelId: Int,
    stringLookup: MethodReference,
    iconClass: String,
): FieldReference {
    val inlineFlag = findInlinePlacementFlag()
    val postId = findPostField(inlineFlag.definingClass, "postId")
    val author = findPostField(inlineFlag.definingClass, "author")
    val screenName = findPermalinkScreenName(postId.type, author.type)
    val displayName = findAuthorName(author.type)
    val wrapper = Fingerprint(
        isStatic = true,
        returnType = "V",
        parameters = listOf(inlineFlag.definingClass, GROK, MODIFIER, COMPOSABLE, COMPOSER, "I", "I"),
        filters = listOf(
            fieldAccess(
                definingClass = "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;",
                opcode = Opcode.SGET_OBJECT,
            ),
            checkCast(CONTEXT, MatchAfterWithin(4)),
            fieldAccess(
                definingClass = inlineFlag.definingClass,
                type = LIST,
                opcode = Opcode.IGET_OBJECT,
                location = MatchAfterImmediately(),
            ),
            methodCall(
                definingClass = POST,
                name = "<init>",
                parameters = listOf(inlineFlag.definingClass, "B"),
                opcode = Opcode.INVOKE_DIRECT,
                location = MatchAfterWithin(18),
            ),
            checkCast(TAP, MatchAfterWithin(3)),
            methodCall(
                returnType = "V",
                parameters = listOf(
                    GROK, LIST, "Z", TAP, MENU, "Landroidx/compose/material3/", MODIFIER,
                    COMPOSABLE, COMPOSER, "I", "I",
                ),
                opcode = Opcode.INVOKE_STATIC_RANGE,
            ),
            opcode(Opcode.MOVE_OBJECT, MatchBeforeWithin(4)),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX post renderer that binds the Grok action to its post")

    val matches = wrapper.instructionMatches
    val context = matches[1].getInstruction<OneRegisterInstruction>().registerA
    val menu = matches[2].getInstruction<TwoRegisterInstruction>()
    val post = menu.registerB
    val originalTap = matches[3].getInstruction<FiveRegisterInstruction>()
    val tap = matches[4].getInstruction<OneRegisterInstruction>().registerA
    val sharedCall = matches[5]
    val tapMove = matches[6].getInstruction<TwoRegisterInstruction>()
    val sharedArguments = sharedCall.getInstruction<RegisterRangeInstruction>().startRegister
    if (originalTap.registerC != tap || originalTap.registerD != post ||
        tapMove.registerA != sharedArguments + 3 || tapMove.registerB != tap || menu.registerA != sharedArguments + 1
    ) {
        throw PatchException("NewX Grok callback or menu does not flow into the expected action parameters")
    }

    // Read the post and author from the same AvailablePost captured by the native callback.
    val insertion = matches[4].index + 1
    wrapper.method.addInstructions(
        insertion,
        """
            sget-boolean t5, $PRISM_ACTION->enabled:Z
            if-eqz t5, :stock_action
            iget-boolean t5, v$post, $inlineFlag
            if-eqz t5, :stock_action
            move-object/from16 t0, v$context
            iget-object t5, v$post, $postId
            invoke-static/range {t5 .. t5}, Ljava/lang/String;->valueOf($OBJECT)$STRING
            move-result-object t1
            iget-object t5, v$post, $author
            if-nez t5, :read_author
            const/16 t2, 0x0
            const/16 t3, 0x0
            goto :create_action
            :read_author
            invoke-interface/range {t5 .. t5}, $screenName
            move-result-object t2
            invoke-interface/range {t5 .. t5}, $displayName
            move-result-object t3
            :create_action
            sget-object t4, $unit
            invoke-static/range {t0 .. t4}, $PRISM_ACTION->create($CONTEXT$STRING$STRING$STRING$OBJECT)$TAP
            move-result-object v$tap
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v${menu.registerA}
        """,
        ExternalLabel("stock_action", insertion),
    )

    adaptSharedGrokButton(sharedCall.methodReference, stringLookup, labelId, editLabelId)
    return bindPrismSavedState(iconClass, postId, wrapper.originalMethod)
}

internal fun findAuthorName(authorType: String): MethodReference {
    val authorClass = classDefByOrNull(authorType)
    if (authorClass == null || !AccessFlags.INTERFACE.isSet(authorClass.accessFlags)) {
        throw PatchException("Expected a NewX author interface for the post display name")
    }
    return authorClass.methods.singleOrNull {
        it.name == "getName" && it.parameterTypes.isEmpty() && it.returnType == STRING &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("Expected one getName() String accessor on the NewX post author interface")
}

internal fun findPostField(postType: String, name: String): FieldReference {
    val match = Fingerprint(
        definingClass = postType,
        name = "toString",
        isStatic = false,
        parameters = emptyList(),
        returnType = STRING,
        filters = listOf(
            string(", $name="),
            methodCall(
                "Ljava/lang/StringBuilder;", "append", listOf(STRING),
                opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately(),
            ),
            fieldAccess(
                definingClass = postType, type = "Lcom/x/models/", opcode = Opcode.IGET_OBJECT,
                location = MatchAfterImmediately(),
            ),
            methodCall(
                "Ljava/lang/StringBuilder;", "append", listOf(OBJECT),
                opcode = Opcode.INVOKE_VIRTUAL, location = MatchAfterImmediately(),
            ),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Could not identify NewX AvailablePost.$name")

    val (label, appendLabel, field, appendValue) = match.instructionMatches
    val read = field.getInstruction<TwoRegisterInstruction>()
    val labelArgs = appendLabel.getInstruction<FiveRegisterInstruction>()
    val valueArgs = appendValue.getInstruction<FiveRegisterInstruction>()
    val receiver = match.originalMethod.implementation?.registerCount?.minus(1)
    if (labelArgs.registerD != label.getInstruction<OneRegisterInstruction>().registerA ||
        valueArgs.registerC != labelArgs.registerC || valueArgs.registerD != read.registerA ||
        read.registerB != receiver
    ) {
        throw PatchException("NewX AvailablePost.$name does not feed the matching debug label")
    }
    return field.fieldReference
}

internal fun findPermalinkScreenName(postIdType: String, authorType: String): MethodReference {
    val match = Fingerprint(
        definingClass = "Lcom/x/models/",
        name = "getUrl",
        isStatic = false,
        parameters = emptyList(),
        returnType = STRING,
        filters = listOf(
            methodCall(authorType, parameters = emptyList(), returnType = STRING, opcode = Opcode.INVOKE_INTERFACE),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            methodCall(
                name = "getId", parameters = emptyList(), returnType = postIdType,
                opcode = Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately(),
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            fieldAccess(
                definingClass = postIdType, type = "J", opcode = Opcode.IGET_WIDE,
                location = MatchAfterImmediately(),
            ),
            string("https://x.com/", MatchAfterImmediately()),
            string("/status/", MatchAfterImmediately()),
            methodCall(
                parameters = listOf(STRING, STRING, STRING, "J"), returnType = STRING,
                opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately(),
            ),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Could not identify the screen-name accessor used by the native NewX post permalink")

    val matches = match.instructionMatches
    val permalink = matches[7].getInstruction<FiveRegisterInstruction>()
    if (permalink.registerD != matches[1].getInstruction<OneRegisterInstruction>().registerA ||
        permalink.registerF != matches[4].getInstruction<TwoRegisterInstruction>().registerA
    ) {
        throw PatchException("NewX post permalink does not use the matched screen name and post ID")
    }
    return matches[0].methodReference
}

internal fun findInlinePlacementFlag(): FieldReference {
    val post = Fingerprint(
        definingClass = POST,
        name = "toString",
        parameters = emptyList(),
        returnType = STRING,
        filters = listOf(
            string("AvailablePost(entryId="),
            string(", showsAskGrokInActionBar="),
            string(", usesLightweightPostRegionTracker=", MatchAfterImmediately()),
            fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
            fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
            methodCall(
                parameters = listOf("Ljava/lang/StringBuilder;", "Z", STRING, "Z", STRING),
                returnType = "V",
                opcode = Opcode.INVOKE_STATIC,
                location = MatchAfterImmediately(),
            ),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Could not identify the NewX AvailablePost inline Grok placement flag")

    val matches = post.instructionMatches
    val append = matches[5].getInstruction<FiveRegisterInstruction>()
    val flag = matches[4]
    if (flag.fieldReference.definingClass != post.originalMethod.definingClass ||
        append.registerE != matches[1].getInstruction<OneRegisterInstruction>().registerA ||
        append.registerF != flag.getInstruction<TwoRegisterInstruction>().registerA
    ) {
        throw PatchException("NewX AvailablePost does not describe the matched field as its inline Grok placement flag")
    }
    return flag.fieldReference
}

internal fun adaptSharedGrokButton(button: MethodReference, stringLookup: MethodReference, labelId: Int, editLabelId: Int) {
    val nativeMenuLabel = resourceId(ResourceType.STRING, "ask_grok_menu_action")
    val renderer = Fingerprint(
        definingClass = button.definingClass,
        name = button.name,
        parameters = button.parameterTypes.map(CharSequence::toString),
        returnType = "V",
        filters = listOf(
            methodCall(
                definingClass = "Landroidx/compose/ui/input/pointer/",
                returnType = MODIFIER,
                parameters = listOf(
                    MODIFIER, OBJECT, OBJECT, "Landroidx/compose/ui/input/pointer/PointerInputEventHandler;",
                ),
                opcode = Opcode.INVOKE_STATIC,
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            literal(nativeMenuLabel, location = MatchAfterWithin(5)),
            methodCall(stringLookup, MatchAfterImmediately()),
            // This default-argument mask retains Compose's long-click label and callback.
            literal(0x18c, location = MatchAfterWithin(5)),
            methodCall(
                definingClass = "Landroidx/compose/foundation/",
                returnType = MODIFIER,
                parameters = listOf(
                    MODIFIER, "Landroidx/compose/foundation/interaction/", "Landroidx/compose/foundation/",
                    "Z", STRING, "Landroidx/compose/ui/semantics/", STRING, TAP, TAP, "Z", TAP, "I",
                ),
                opcode = Opcode.INVOKE_STATIC_RANGE,
                location = MatchAfterWithin(16),
            ),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX Grok button with a native pointer handler and combined click action")

    val (pointer, pointerResult, _, lookup, defaults) = renderer.instructionMatches
    val click = renderer.instructionMatches.last()
    val modifier = pointer.getInstruction<FiveRegisterInstruction>().registerC
    val decorated = pointerResult.getInstruction<OneRegisterInstruction>().registerA
    val composer = lookup.getInstruction<FiveRegisterInstruction>().registerC
    val clickStart = click.getInstruction<RegisterRangeInstruction>().startRegister
    if (defaults.getInstruction<OneRegisterInstruction>().registerA != clickStart + 11) {
        throw PatchException("NewX combined click does not use the expected long-click defaults")
    }
    val clickLabel = clickStart + 4
    val longClickLabel = clickStart + 6
    val longClickAction = clickStart + 7
    val method = renderer.method
    method.addInstructions(
        click.index,
        """
            move-object/from16 t0, p3
            instance-of t0, t0, $PRISM_ACTION
            if-eqz t0, :native_click
            move-object/from16 t0, p3
            check-cast t0, $PRISM_ACTION
            invoke-virtual {t0}, $PRISM_ACTION->longPress()$TAP
            move-result-object v$longClickAction
            const t0, $editLabelId
            invoke-static {v$composer, t0}, $stringLookup
            move-result-object v$longClickLabel
            const t0, $labelId
            invoke-static {v$composer, t0}, $stringLookup
            move-result-object v$clickLabel
        """,
        ExternalLabel("native_click", click),
    )

    // Grok's pointer modifier dispatches menu gestures separately from Compose's combined click.
    method.addInstructions(
        pointer.index,
        """
            move-object/from16 t0, p3
            instance-of t0, t0, $PRISM_ACTION
            if-eqz t0, :native_pointer
            move-object v$decorated, v$modifier
            goto :after_pointer
        """,
        ExternalLabel("native_pointer", pointer),
        ExternalLabel("after_pointer", pointerResult.index + 1),
    )
}
