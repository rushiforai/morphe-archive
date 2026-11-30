package app.bin0culars.patches.reddit.layout.fullscreenreply

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private fun fillBridge(name: String, locals: Int, smali: String) {
    val extClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = extClass.methods.firstOrNull { it.name == name }
        ?: fail("Could not find bridge stub $name in $EXTENSION_CLASS")
    val paramRegisters = stub.parameterTypes.sumOf {
        val type = it.toString()
        if (type == "J" || type == "D") 2 else 1
    }
    val params = stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        params,
        stub.returnType,
        stub.accessFlags,
        null,
        null,
        MutableMethodImplementation(paramRegisters + locals),
    ).toMutable().apply {
        addInstructions(0, smali.trimIndent())
    }
    extClass.methods.remove(stub)
    extClass.methods.add(replacement)
}

private fun fillSgetObjectBridge(name: String, field: FieldReference) {
    fillBridge(
        name,
        locals = 1,
        smali = """
            sget-object v0, ${field.toSmali()}
            return-object v0
        """,
    )
}

private fun fillButtonModifierBridge(emptyModifierField: FieldReference, paddingRef: MethodReference) {
    fillBridge(
        "buttonModifier",
        locals = 6,
        smali = """
            sget-object v0, ${emptyModifierField.toSmali()}
            const/4 v1, 0x0
            const/high16 v2, 0x41000000
            const/4 v3, 0x0
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-static/range { v0 .. v5 }, ${paddingRef.toSmali()}
            move-result-object v0
            return-object v0
        """,
    )
}

private fun fillDrawIconBridge(
    drawIconRef: MethodReference,
    iconType: String,
    modifierType: String,
    composerType: String,
) {
    // 0x18 defaults the colour and tint params so the icon inherits the button's content colour.
    fillBridge(
        "drawIcon",
        locals = 9,
        smali = """
            check-cast p0, $iconType
            check-cast p2, $modifierType
            check-cast p5, $composerType
            move-object v0, p0
            move-object v1, p1
            move-object v2, p2
            move-wide v3, p3
            const/4 v5, 0x0
            move-object v6, p5
            const/4 v7, 0x0
            const/16 v8, 0x18
            invoke-static/range { v0 .. v8 }, ${drawIconRef.toSmali()}
            return-void
        """,
    )
}

private fun fillDrawTextBridge(textRef: MethodReference) {
    val paramTypes = textRef.parameterTypes.map { it.toString() }
    val composerIdx = paramTypes.size - 4
    val lines = mutableListOf("check-cast p1, ${paramTypes[composerIdx]}")
    var reg = 0
    paramTypes.forEachIndexed { idx, type ->
        when {
            idx == 0 -> lines.add("move-object/from16 v$reg, p0")
            idx == composerIdx -> lines.add("move-object/from16 v$reg, p1")
            idx == paramTypes.lastIndex -> lines.add("const v$reg, 0x3fffe")
            type == "J" || type == "D" -> lines.add("const-wide/16 v$reg, 0x0")
            else -> lines.add(if (reg <= 15) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0")
        }
        reg += if (type == "J" || type == "D") 2 else 1
    }
    lines.add("invoke-static/range { v0 .. v${reg - 1} }, ${textRef.toSmali()}")
    lines.add("return-void")
    fillBridge("drawText", locals = reg, smali = lines.joinToString("\n"))
}

private fun fillDrawButtonBridge(buttonRef: MethodReference, secondaryStyleField: FieldReference) {
    val params = buttonRef.parameterTypes.map { it.toString() }
    fillBridge(
        "drawButton",
        locals = 17,
        smali = """
            check-cast p0, Lkotlin/jvm/functions/Function0;
            check-cast p1, ${params[1]}
            check-cast p2, Lkotlin/jvm/functions/Function2;
            check-cast p3, Lkotlin/jvm/functions/Function2;
            check-cast p4, ${params[13]}
            move-object/from16 v0, p0
            move-object/from16 v1, p1
            move-object/from16 v2, p2
            move-object/from16 v3, p3
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            const/4 v8, 0x0
            sget-object v9, ${secondaryStyleField.toSmali()}
            sget-object v10, Lcom/reddit/ui/compose/ds/ButtonSize;->Small:Lcom/reddit/ui/compose/ds/ButtonSize;
            const/4 v11, 0x0
            const/4 v12, 0x0
            move-object/from16 v13, p4
            const/4 v14, 0x0
            const/4 v15, 0x0
            const/16 v16, 0x19f0
            invoke-static/range { v0 .. v16 }, ${buttonRef.toSmali()}
            return-void
        """,
    )
}

private fun registerOffsetForParam(parameterTypes: List<CharSequence>, paramIndex: Int): Int {
    var offset = 0
    for (i in 0 until paramIndex) {
        val type = parameterTypes[i].toString()
        offset += if (type == "J" || type == "D") 2 else 1
    }
    return offset
}

private fun buildDrawQuoteButtonCall(
    method: MutableMethod,
    insertIdx: Int,
    regs: List<Int>,
): String {
    val (arg0, arg1, composerReg) = regs
    val hookCall = "$EXTENSION_CLASS->drawQuoteButton(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"
    return when {
        regs.all { it <= 15 } -> "invoke-static { v$arg0, v$arg1, v$composerReg }, $hookCall"

        arg1 == arg0 + 1 && composerReg == arg1 + 1 -> "invoke-static/range { v$arg0 .. v$composerReg }, $hookCall"

        else -> {
            val needed = regs.count { it > 15 }
            val freeProvider = method.getFreeRegisterProvider(insertIdx, needed, arg0, arg1, composerReg)
            val lines = mutableListOf<String>()
            val mapped = regs.map { reg ->
                if (reg <= 15) {
                    reg
                } else {
                    freeProvider.getFreeRegister4Bit().also { lines.add("move-object/from16 v$it, v$reg") }
                }
            }
            lines.add("invoke-static { v${mapped[0]}, v${mapped[1]}, v${mapped[2]} }, $hookCall")
            lines.joinToString("\n")
        }
    }
}

private fun hookReplyPreview(
    method: MutableMethod,
    modifierType: String,
    composerType: String,
) {
    val postBodyTextTagIdx = ReplyPreviewFingerprint.instructionMatches[1].index
    val instructions = method.instructions
    val selectableTextRef = (postBodyTextTagIdx + 1 until instructions.size).firstNotNullOfOrNull { i ->
        val ref = instructions[i].invokeRefOrNull(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
            ?: return@firstNotNullOfOrNull null
        val params = ref.parameterTypes.map { it.toString() }
        val shapeMatches = ref.returnType == "V" &&
            params.size >= 6 &&
            params[0] == "Ljava/lang/String;" &&
            params[1] == "Lkotlin/jvm/functions/Function1;" &&
            params[2] == modifierType &&
            params.contains(composerType)
        if (shapeMatches) ref else null
    } ?: fail("Could not find selectable-text composable after composer_post_body_text_tag")

    val targetSmali = selectableTextRef.toSmali()
    val callIndices = instructions.indices.filter { i ->
        instructions[i].invokeRefOrNull(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)?.toSmali() == targetSmali
    }
    if (callIndices.size < 2) {
        fail("Expected at least 2 calls to $targetSmali, found ${callIndices.size}")
    }

    val lastCallIdx = callIndices.last()
    val regs = instructions[lastCallIdx].registersUsed
    val composerParamIdx = selectableTextRef.parameterTypes.indexOfFirst { it.toString() == composerType }
    val composerRegOffset = registerOffsetForParam(selectableTextRef.parameterTypes, composerParamIdx)
    val insertIdx = lastCallIdx + 1
    val smali = buildDrawQuoteButtonCall(method, insertIdx, listOf(regs[0], regs[1], regs[composerRegOffset]))
    method.addInstructions(insertIdx, smali)
}

internal fun hookQuoteButton() {
    val replyPreviewMethod = ReplyPreviewFingerprint.method
    val instructions = replyPreviewMethod.instructions

    val drawIconRef = findDrawIconRef(instructions)
    val drawIconParams = drawIconRef.parameterTypes.map { it.toString() }
    val iconType = drawIconParams[0]
    val modifierType = drawIconParams[2]
    val composerType = drawIconParams[5]

    val paddingRef = findPaddingRef(instructions, modifierType)
    val emptyModifierField = findEmptyModifierField(instructions, modifierType)
    val quoteIconField = findQuoteIconField(iconType)
    val buttonRef = RedditButtonFingerprint.method
    val secondaryStyleField = findSecondaryButtonStyleField()
    val textRef = findTextComposableRef()

    fillSgetObjectBridge("quoteIcon", quoteIconField)
    fillSgetObjectBridge("emptyModifier", emptyModifierField)
    fillButtonModifierBridge(emptyModifierField, paddingRef)
    fillDrawIconBridge(drawIconRef, iconType, modifierType, composerType)
    fillDrawTextBridge(textRef)
    fillDrawButtonBridge(buttonRef, secondaryStyleField)

    hookReplyPreview(replyPreviewMethod, modifierType, composerType)
}
