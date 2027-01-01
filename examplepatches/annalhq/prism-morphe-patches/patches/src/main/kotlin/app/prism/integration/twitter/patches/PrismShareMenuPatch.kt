package app.prism.integration.twitter.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHEETS = "Lcom/x/ui/common/sheets/"
private const val SHARE = "Lcom/x/share/impl/"
private const val MODEL = "Lcom/x/models/"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val TAP = "Lkotlin/jvm/functions/Function0;"
private const val SELECT = "Lkotlin/jvm/functions/Function1;"
private const val CONTEXT = "Landroid/content/Context;"
private const val EXTENSION = "Lapp/prism/integration/twitter/PrismShareAction;"

internal fun installPrismShareMenu(iconId: Int, labelId: Int) {
    val sheet = Fingerprint(
        definingClass = SHEETS,
        isStatic = true,
        returnType = "V",
        filters = listOf(
            literal(resourceId(ResourceType.STRING, "sharesheet_download")),
            methodCall(parameters = listOf(COMPOSER, "I"), returnType = STRING,
                opcode = Opcode.INVOKE_STATIC, location = MatchAfterImmediately()),
            methodCall("Lkotlin/collections/CollectionsKt;", "createListBuilder", emptyList(), LIST,
                opcode = Opcode.INVOKE_STATIC),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            string("copy_link"),
            string("download"),
            methodCall(SHEETS, parameters = listOf("Lcom/x/icons/", STRING, STRING, TAP, TAP),
                returnType = SHEETS, opcode = Opcode.INVOKE_STATIC, location = MatchAfterWithin(5)),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX share sheet with the stock copy-link and download actions")
    val lookup = sheet.instructionMatches[1]
    val listResult = sheet.instructionMatches[3]
    val factory = sheet.instructionMatches.last()
    val sheetTypes = sheet.originalMethod.parameterTypes.map(CharSequence::toString)
    if (sheetTypes.size != 15 || sheetTypes.first() != STRING || sheetTypes[4] != TAP ||
        sheetTypes[13] != COMPOSER || sheetTypes.last() != "I"
    ) throw PatchException("NewX share sheet URL, dismiss callback, or composer argument changed")

    val (_, iconConstructor) = findNativeDrawable(resourceId(ResourceType.DRAWABLE, "ic_vector_share"))
    if (iconConstructor.definingClass != factory.methodReference.parameterTypes.first().toString()) {
        throw PatchException("NewX share action factory does not use the stock drawable icon type")
    }
    bindPrismBridge(EXTENSION, "createEntry", listOf(TAP, TAP, OBJECT), 3, """
        new-instance v0, ${iconConstructor.definingClass}
        const v1, $iconId
        invoke-direct {v0, v1}, $iconConstructor
        check-cast p2, $COMPOSER
        const v2, $labelId
        invoke-static {p2, v2}, ${lookup.methodReference}
        move-result-object v2
        const-string v1, "prism_save_to_prism"
        invoke-static {v0, v1, v2, p0, p1}, ${factory.methodReference}
        move-result-object v0
        return-object v0
    """)
    bindShareSheetPost(sheet.originalMethod)

    val list = listResult.getInstruction<OneRegisterInstruction>().registerA
    sheet.method.addInstructions(listResult.index + 1, """
        invoke-static {v$list, p0, p4, p13}, $EXTENSION->addToSheet($LIST$STRING$TAP$OBJECT)V
    """)
}

private fun bindShareSheetPost(sheet: MethodReference) {
    val relay = Fingerprint(
        isStatic = true,
        returnType = "V",
        filters = listOf(methodCall(sheet.toString(), opcode = Opcode.INVOKE_STATIC_RANGE)),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX share sheet presenter call")
    val sheetCall = relay.instructionMatches.single()
    val relayMethod = relay.originalMethod
    val relayTypes = relayMethod.parameterTypes.map(CharSequence::toString)
    val sheetArguments = sheetCall.getInstruction<RegisterRangeInstruction>().startRegister
    val forwardedDismiss = lastWrite(relayMethod, sheetCall.index, sheetArguments + 4) as? TwoRegisterInstruction
    if (relayTypes.size != 13 || relayTypes[3] != TAP || forwardedDismiss?.opcode != Opcode.MOVE_OBJECT_FROM16 ||
        forwardedDismiss.registerB != relayMethod.p0Register + 3
    ) throw PatchException("NewX no longer forwards the share dismiss callback to the menu")

    val capture = Fingerprint(
        definingClass = SHARE,
        name = "invoke",
        isStatic = false,
        parameters = List(4) { OBJECT },
        returnType = OBJECT,
        filters = listOf(methodCall(relayMethod)),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX share-sheet content lambda")
    val relayCall = capture.instructionMatches.single()
    val relayArguments = relayCall.getInstruction<RegisterRangeInstruction>().startRegister
    val dismissRead = lastWrite(capture.originalMethod, relayCall.index, relayArguments + 3)
    val dismissField = dismissRead?.getReference<FieldReference>()?.takeIf {
        dismissRead.opcode == Opcode.IGET_OBJECT && it.type == TAP &&
            it.definingClass == capture.originalMethod.definingClass
    } ?: throw PatchException("Expected the captured NewX share-sheet dismiss callback")
    val constructor = capture.originalClassDef.methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("Expected one NewX share-sheet content constructor")
    val dismissStore = constructor.instructions.singleOrNull {
        it.opcode == Opcode.IPUT_OBJECT && it.getReference<FieldReference>() == dismissField
    } as? TwoRegisterInstruction ?: throw PatchException("Expected NewX to store its share dismiss callback")
    val dismissSlot = dismissStore.registerA - constructor.p0Register
    if (dismissStore.registerB != constructor.p0Register || dismissSlot < 1 ||
        constructor.parameterTypes.getOrNull(dismissSlot - 1)?.toString() != TAP
    ) throw PatchException("NewX share-sheet content no longer receives the matched dismiss callback")

    val presenter = Fingerprint(
        isStatic = true,
        returnType = "V",
        filters = listOf(methodCall(constructor), string("shareSheetBottomBar", MatchAfterWithin(18))),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX presenter that builds the post share bottom bar")
    val (url, author, name) = findNativePostLink()
    val parameters = presenter.originalMethod.parameterTypes.map(CharSequence::toString)
    val postIndex = parameters.indexOf(url.definingClass)
    val contextIndex = parameters.indexOf(CONTEXT)
    if (postIndex < 0 || contextIndex < 0 || parameters.any { it == "J" || it == "D" }) {
        throw PatchException("Expected the canonical post and activity context in the NewX share presenter")
    }
    val unit = capture.originalMethod.instructions.mapNotNull { it.getReference<FieldReference>() }.distinct()
        .singleOrNull { it.type == "Lkotlin/Unit;" }
        ?: throw PatchException("Expected the NewX share callback's Kotlin Unit value")
    bindShareDismiss(url, author, name, unit)

    val allocation = presenter.instructionMatches.first()
    val arguments = allocation.getInstruction<RegisterRangeInstruction>().startRegister
    val dismiss = arguments + dismissSlot
    presenter.method.addInstructions(allocation.index, """
        invoke-static {v$dismiss, p$contextIndex, p$postIndex}, $EXTENSION->bindDismiss($TAP$CONTEXT$OBJECT)$TAP
        move-result-object v$dismiss
    """)
}

/** Resolve the same model permalink that NewX uses before building outward share links. */
private fun findNativePostLink(): Triple<MethodReference, MethodReference, MethodReference> {
    val source = Fingerprint(
        definingClass = "Lcom/x/dms/components/sharesheet/",
        name = "<init>",
        filters = listOf(
            fieldAccess(definingClass = MODEL, type = MODEL, opcode = Opcode.IGET_OBJECT),
            methodCall(MODEL, "getUrl", emptyList(), STRING, opcode = Opcode.INVOKE_INTERFACE,
                location = MatchAfterImmediately()),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            string("https://x.com/i/status/", MatchAfterWithin(4)),
        ),
    ).matchAllOrNull()?.singleOrNull()?.instructionMatches
        ?: throw PatchException("Expected the canonical post permalink used by the NewX share state")
    val model = classDefByOrNull(source[0].fieldReference.definingClass)
        ?: throw PatchException("Expected the NewX share post model")
    val delegate = source[1].methodReference
    val url = model.methods.singleOrNull { method ->
        method.name == "getUrl" && method.parameterTypes.isEmpty() && method.returnType == STRING &&
            method.instructions.any { it.getReference<MethodReference>() == delegate }
    } ?: throw PatchException("Expected the native permalink on the NewX share post model")
    val author = Fingerprint(
        definingClass = delegate.definingClass,
        name = delegate.name,
        filters = listOf(
            methodCall(MODEL, parameters = emptyList(), returnType = MODEL, opcode = Opcode.INVOKE_INTERFACE),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            methodCall(MODEL, parameters = emptyList(), returnType = STRING, opcode = Opcode.INVOKE_INTERFACE,
                location = MatchAfterImmediately()),
            string("/status/", MatchAfterWithin(9)),
        ),
    ).matchAllOrNull()?.singleOrNull()?.instructionMatches
        ?: throw PatchException("Expected the post author read used to build the NewX permalink")
    val accessor = author[0].methodReference
    val modelAuthor = model.methods.singleOrNull {
        it.name == accessor.name && it.parameterTypes.isEmpty() && it.returnType == accessor.returnType
    } ?: throw PatchException("Expected a NewX share post author accessor")
    val name = findAuthorName(author[2].methodReference.definingClass)
    return Triple(url, modelAuthor, name)
}

private fun bindShareDismiss(url: MethodReference, author: MethodReference, name: MethodReference, unit: FieldReference) {
    val authorType = name.definingClass
    bindPrismBridge(EXTENSION, "bindDismiss", listOf(TAP, CONTEXT, OBJECT), 3, """
        if-eqz p2, :stock
        check-cast p2, ${url.definingClass}
        invoke-virtual {p2}, $url
        move-result-object v0
        if-eqz v0, :stock
        invoke-virtual {p2}, $author
        move-result-object v1
        instance-of v2, v1, $authorType
        if-nez v2, :read_name
        const/4 v1, 0x0
        goto :wrap
        :read_name
        check-cast v1, $authorType
        invoke-interface {v1}, $name
        move-result-object v1
        :wrap
        sget-object v2, $unit
        invoke-static {p0, p1, v0, v1, v2}, $EXTENSION->wrap($TAP$CONTEXT$STRING$STRING$OBJECT)$TAP
        move-result-object v0
        return-object v0
        :stock
        return-object p0
    """)
}

private fun lastWrite(method: Method, before: Int, register: Int): Instruction? =
    method.instructions.take(before).lastOrNull {
        it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register
    }
