package app.vaas1k.morphe.patches.youtube.expandreadmore

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.vaas1k.morphe.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.vaas1k.morphe.patches.shared.appendAddOnPreferences
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/vaas1k/morphe/extension/youtube/ExpandReadMore;"
private const val CONTEXT_INTERFACE = "Lapp/morphe/extension/shared/patches/components/ContextInterface;"
private const val ELEMENT_PROTO_PARSER_EXTENSION = "Lapp/morphe/extension/shared/patches/ElementProtoParserPatch;"

private const val PREFERENCES = """<screen key="morphe_general_screen">
        <SwitchPreference xmlns:android="http://schemas.android.com/apk/res/android"
            android:key="morphe_expand_read_more" android:defaultValue="true"
            android:title="Expand Read more text"
            android:summaryOn="Truncated text under Read more is shown in full"
            android:summaryOff="Truncated text uses default Read more truncation" />
    </screen>"""

private fun MutableMethod.isTextUtilsIsEmptyCall(index: Int): Boolean {
    val ins = getInstruction(index)
    if (ins.opcode != Opcode.INVOKE_STATIC) return false
    val ref = ins.getReference<MethodReference>() ?: return false
    return ref.definingClass == "Landroid/text/TextUtils;" &&
        ref.name == "isEmpty" &&
        ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;")
}

private fun findConversionContextField(match: Match): FieldReference? {
    for (field in match.classDef.fields) {
        val fieldClass = classDefByOrNull(field.type) ?: continue
        if (fieldClass.interfaces.contains(CONTEXT_INTERFACE)) {
            return field
        }
    }
    for (field in match.classDef.fields) {
        val fieldClass = classDefByOrNull(field.type) ?: continue
        val fieldTypes = fieldClass.fields.map { it.type }.toSet()
        if ("Ljava/lang/StringBuilder;" in fieldTypes &&
            "Ljava/lang/String;" in fieldTypes &&
            "Ljava/lang/ref/WeakReference;" in fieldTypes
        ) {
            return field
        }
    }
    return null
}

/**
 * Patches Litho `TextComponent` (`Lvfh;->aC`) so multi-line texts, "Read more"/"See more"
 * labels, and single-line content cards render with `maxLines = Integer.MAX_VALUE`,
 * no `TruncateAt` ellipsizing/marquee, and no custom truncation label.
 */
private fun patchTextComponent() {
    val match = TextComponentOnCreateLayoutFingerprint.match()
    val method = match.method
    val ellipsisIndex = match.instructionMatches.first().index
    val lastIndex = method.instructions.lastIndex

    val firstIsEmptyIndex = (ellipsisIndex - 1 downTo 0).firstOrNull { method.isTextUtilsIsEmptyCall(it) }
        ?: throw PatchException("Could not find first TextUtils.isEmpty call in ${method.definingClass}")
    val truncReg = method.getInstruction<FiveRegisterInstruction>(firstIsEmptyIndex).registerC

    val ifLezIndex = (firstIsEmptyIndex + 1..lastIndex).firstOrNull {
        method.getInstruction(it).opcode == Opcode.IF_LEZ
    } ?: throw PatchException("Could not find maxLines IF_LEZ guard in ${method.definingClass}")

    val maxLinesIputIndex = (ifLezIndex + 1..minOf(ifLezIndex + 6, lastIndex)).firstOrNull { index ->
        val ins = method.getInstruction(index)
        ins.opcode == Opcode.IPUT && ins.getReference<FieldReference>()?.type == "I"
    } ?: throw PatchException("Could not find maxLines IPUT in ${method.definingClass}")
    val maxLinesIputIns = method.getInstruction<TwoRegisterInstruction>(maxLinesIputIndex)
    val maxLinesReg = maxLinesIputIns.registerA
    val holderReg = maxLinesIputIns.registerB
    val maxLinesFieldRef = method.getInstruction(maxLinesIputIndex).getReference<FieldReference>()!!

    val secondIsEmptyIndex = (ellipsisIndex + 1..lastIndex).firstOrNull { method.isTextUtilsIsEmptyCall(it) }
        ?: throw PatchException("Could not find second TextUtils.isEmpty call in ${method.definingClass}")
    val truncReg2 = method.getInstruction<FiveRegisterInstruction>(secondIsEmptyIndex).registerC

    val customEllipsisIputIndex = (secondIsEmptyIndex + 1..minOf(secondIsEmptyIndex + 6, lastIndex)).firstOrNull { index ->
        val ins = method.getInstruction(index)
        ins.opcode == Opcode.IPUT_OBJECT && ins.getReference<FieldReference>()?.type == "Ljava/lang/CharSequence;"
    } ?: throw PatchException("Could not find customEllipsis IPUT_OBJECT in ${method.definingClass}")

    val contextField = findConversionContextField(match)
    val edits = mutableListOf<Pair<Int, String>>()

    // 0. Hook Lhnr;->y (main CharSequence) before it is stored so watch-page "...more" opens inline.
    if (contextField != null) {
        val textIputIndex = (0 until maxLinesIputIndex).firstOrNull { index ->
            val ins = method.getInstruction(index)
            if (ins.opcode != Opcode.IPUT_OBJECT) return@firstOrNull false
            val ref = ins.getReference<FieldReference>() ?: return@firstOrNull false
            ref.definingClass == maxLinesFieldRef.definingClass && ref.type == "Ljava/lang/CharSequence;"
        }
        if (textIputIndex != null) {
            val textIputIns = method.getInstruction<TwoRegisterInstruction>(textIputIndex)
            val textReg = textIputIns.registerA
            val textHolderReg = textIputIns.registerB
            val ctxTextReg = method.findFreeRegister(textIputIndex, textReg, textHolderReg)
            if (textReg < 16 && ctxTextReg < 16) {
                edits += textIputIndex to """
                    move-object/from16 v$ctxTextReg, p0
                    iget-object v$ctxTextReg, v$ctxTextReg, $contextField
                    invoke-static { v$ctxTextReg, v$textReg }, $EXTENSION_CLASS->onLithoTextLoaded(Ljava/lang/Object;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                    move-result-object v$textReg
                """
            }
        }
    }

    // 1. Hook customEllipsisText assignment: clear label whenever maxLines was expanded or Read more label is present.
    val tmpEllipsisReg = method.findFreeRegister(customEllipsisIputIndex, truncReg2, holderReg)
    if (holderReg < 16 && tmpEllipsisReg < 16) {
        edits += customEllipsisIputIndex to """
            iget v$tmpEllipsisReg, v$holderReg, $maxLinesFieldRef
            invoke-static { v$truncReg2, v$tmpEllipsisReg }, $EXTENSION_CLASS->overrideTruncationTextIfExpanded(Ljava/lang/CharSequence;I)Ljava/lang/CharSequence;
            move-result-object v$truncReg2
        """
    } else {
        edits += customEllipsisIputIndex to """
            invoke-static { v$truncReg2 }, $EXTENSION_CLASS->overrideTruncationText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object v$truncReg2
        """
    }

    // 2. Hook Lhnp;->d(TruncateAt) calls so TruncateAt (END / MARQUEE / etc.) is cleared when expanded.
    val builderInnerField = classDefByOrNull(maxLinesFieldRef.definingClass)?.let { holderClass ->
        (maxLinesIputIndex + 1..lastIndex).firstNotNullOfOrNull { idx ->
            val ins = method.getInstruction(idx)
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@firstNotNullOfOrNull null
            val ref = ins.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroid/text/TextUtils\$TruncateAt;")
            ) {
                classDefByOrNull(ref.definingClass)?.fields?.firstOrNull {
                    it.type == maxLinesFieldRef.definingClass
                }
            } else {
                null
            }
        }
    }

    if (builderInnerField != null) {
        for (idx in (maxLinesIputIndex + 1)..lastIndex) {
            val ins = method.getInstruction(idx)
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) continue
            val ref = ins.getReference<MethodReference>() ?: continue
            if (ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroid/text/TextUtils\$TruncateAt;")
            ) {
                val callIns = method.getInstruction<FiveRegisterInstruction>(idx)
                val builderReg = callIns.registerC
                val truncAtReg = callIns.registerD
                val tmpReg = method.findFreeRegister(idx, builderReg, truncAtReg)
                if (builderReg < 16 && truncAtReg < 16 && tmpReg < 16) {
                    edits += idx to """
                        iget-object v$tmpReg, v$builderReg, $builderInnerField
                        iget v$tmpReg, v$tmpReg, $maxLinesFieldRef
                        invoke-static { v$truncAtReg, v$tmpReg }, $EXTENSION_CLASS->overrideEllipsizeIfExpanded(Landroid/text/TextUtils${'$'}TruncateAt;I)Landroid/text/TextUtils${'$'}TruncateAt;
                        move-result-object v$truncAtReg
                    """
                }
            }
        }
    }

    // 3. Hook maxLines assignment with ConversionContext awareness.
    val ctxReg = if (contextField != null) {
        method.findFreeRegister(maxLinesIputIndex, maxLinesReg, truncReg, holderReg)
    } else {
        Int.MAX_VALUE
    }
    if (contextField != null && ctxReg < 16 && maxLinesReg < 16 && truncReg < 16) {
        edits += maxLinesIputIndex to """
            move-object/from16 v$ctxReg, p0
            iget-object v$ctxReg, v$ctxReg, $contextField
            invoke-static { v$maxLinesReg, v$truncReg, v$ctxReg }, $EXTENSION_CLASS->overrideMaxLines(ILjava/lang/CharSequence;Ljava/lang/Object;)I
            move-result v$maxLinesReg
        """
    } else {
        edits += maxLinesIputIndex to """
            invoke-static { v$maxLinesReg, v$truncReg }, $EXTENSION_CLASS->overrideMaxLines(ILjava/lang/CharSequence;)I
            move-result v$maxLinesReg
        """
    }

    // Apply in strictly descending instruction index order so earlier indices remain valid.
    for ((idx, code) in edits.sortedByDescending { it.first }) {
        method.addInstructionsAtControlFlowLabel(idx, code)
    }
}

/**
 * Patches Litho `TextViewComponent` measure and bounds-defined passes (`Lvfk;->ah`, `Lvfk;->ag`)
 * so `maxLines` becomes `Integer.MAX_VALUE` whenever multi-line or "Read more" truncation is present.
 */
private fun patchTextViewComponentLayout(match: Match) {
    val method = match.method
    val ellipsisIndex = match.instructionMatches.first().index
    val lastIndex = method.instructions.lastIndex
    val truncReg = method.getInstruction<OneRegisterInstruction>(ellipsisIndex).registerA

    val maxIntIndex = (ellipsisIndex + 1..minOf(ellipsisIndex + 25, lastIndex)).firstOrNull { index ->
        val ins = method.getInstruction(index)
        ins.opcode == Opcode.CONST && (ins as? NarrowLiteralInstruction)?.narrowLiteral == Int.MAX_VALUE
    } ?: return

    val moveResultIndex = (maxIntIndex - 1 downTo maxOf(ellipsisIndex + 1, maxIntIndex - 5)).firstOrNull {
        method.getInstruction(it).opcode == Opcode.MOVE_RESULT
    } ?: return
    val maxLinesReg = method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA

    if (truncReg < 16 && maxLinesReg < 16) {
        method.addInstructions(
            moveResultIndex + 1,
            """
                invoke-static { v$maxLinesReg, v$truncReg }, $EXTENSION_CLASS->overrideMaxLines(ILjava/lang/CharSequence;)I
                move-result v$maxLinesReg
            """
        )
    }
}

private fun patchTextViewComponentMount() {
    val match = TextViewComponentOnMountFingerprint.matchOrNull() ?: return
    val method = match.method
    val ellipsisIndex = match.instructionMatches.first().index
    val lastIndex = method.instructions.lastIndex

    val mountTextIndex = (ellipsisIndex + 1..lastIndex).firstOrNull { index ->
        val ins = method.getInstruction(index)
        if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
        val ref = ins.getReference<MethodReference>() ?: return@firstOrNull false
        ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } == listOf(
                "Ljava/lang/CharSequence;",
                "Ljava/lang/CharSequence;",
                "I"
            )
    } ?: return

    val callIns = method.getInstruction<FiveRegisterInstruction>(mountTextIndex)
    val truncReg = callIns.registerE
    val maxLinesReg = callIns.registerF

    if (truncReg < 16 && maxLinesReg < 16) {
        method.addInstructionsAtControlFlowLabel(
            mountTextIndex,
            """
                invoke-static { v$maxLinesReg, v$truncReg }, $EXTENSION_CLASS->overrideMaxLinesForMount(ILjava/lang/CharSequence;)I
                move-result v$maxLinesReg
            """
        )
    }
}

private fun patchExpandableTextComponent() {
    val match = ExpandableTextComponentInitialStateFingerprint.matchOrNull() ?: return
    val method = match.method
    val sgetIndex = match.instructionMatches.first().index
    val reg = method.getInstruction<OneRegisterInstruction>(sgetIndex).registerA

    if (reg < 16) {
        method.addInstructions(
            sgetIndex + 1,
            """
                invoke-static { v$reg }, $EXTENSION_CLASS->overrideInitialExpandedState(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object v$reg
            """
        )
    }
}

private fun patchYouTubeTextView() {
    val match = YouTubeTextViewTruncateRunFingerprint.matchOrNull() ?: return
    val method = match.method
    val removeIndex = match.instructionMatches.first().index
    val tmpReg = method.getInstruction<FiveRegisterInstruction>(removeIndex).registerC

    val viewIgetIndex = (removeIndex - 1 downTo 0).firstOrNull { index ->
        val ins = method.getInstruction(index)
        ins.opcode == Opcode.IGET_OBJECT &&
            ins.getReference<FieldReference>()?.type == "Lcom/google/android/libraries/youtube/common/ui/YouTubeTextView;"
    } ?: return
    val viewReg = method.getInstruction<TwoRegisterInstruction>(viewIgetIndex).registerA

    val truncField = match.classDef.fields.firstOrNull { it.type == "Landroid/text/SpannableString;" } ?: return

    if (tmpReg < 16 && viewReg < 16) {
        method.addInstructions(
            removeIndex + 1,
            """
                move-object/from16 v$tmpReg, p0
                iget-object v$tmpReg, v$tmpReg, $truncField
                invoke-static { v$viewReg, v$tmpReg }, $EXTENSION_CLASS->expandYouTubeTextView(Landroid/widget/TextView;Ljava/lang/CharSequence;)Z
                move-result v$tmpReg
                if-eqz v$tmpReg, :morphe_expand_read_more_continue
                return-void
                :morphe_expand_read_more_continue
                nop
            """
        )
    }
}

private fun patchNativeTextViewSetText(match: Match) {
    val method = match.method
    method.addInstructions(
        0,
        """
            invoke-static { p0 }, $EXTENSION_CLASS->expandTextView(Landroid/widget/TextView;)V
        """
    )
}

private fun patchMultiplatformParagraph() {
    val layoutMatch = MultiplatformTextLayoutFingerprint.matchOrNull() ?: return
    val hasTruncAltMatch = ParagraphHasTruncatedAltFingerprint.matchOrNull() ?: return
    val method = layoutMatch.method

    val callIndex = (method.instructions.lastIndex downTo 0).firstOrNull { index ->
        val ins = method.getInstruction(index)
        if (ins.opcode != Opcode.INVOKE_DIRECT_RANGE) return@firstOrNull false
        val params = ins.getReference<MethodReference>()?.parameterTypes?.map { it.toString() }
            ?: return@firstOrNull false
        params.size >= 2 &&
            params[0] == "Lcom/google/android/libraries/multiplatform/elements/text/experimental/Paragraph;" &&
            params[1] == "I"
    } ?: return

    val rangeIns = method.getInstruction<RegisterRangeInstruction>(callIndex)
    val paragraphReg = rangeIns.startRegister + 1
    val maxLinesReg = rangeIns.startRegister + 2
    val tmpReg = method.findFreeRegister(callIndex, paragraphReg, maxLinesReg)

    if (paragraphReg < 16 && maxLinesReg < 16 && tmpReg < 16) {
        method.addInstructionsAtControlFlowLabel(
            callIndex,
            """
                invoke-virtual { v$paragraphReg }, ${hasTruncAltMatch.method}
                move-result v$tmpReg
                invoke-static { v$maxLinesReg, v$tmpReg }, $EXTENSION_CLASS->overrideMaxLinesIfFlagged(IZ)I
                move-result v$maxLinesReg
            """
        )
    }
}

private fun patchStaticLayoutBuilderMaxLines(match: Match) {
    val method = match.method
    val setMaxIndex = match.instructionMatches[1].index
    val maxReg = method.getInstruction<FiveRegisterInstruction>(setMaxIndex).registerD

    if (maxReg < 16) {
        method.addInstructionsAtControlFlowLabel(
            setMaxIndex,
            """
                invoke-static { v$maxReg }, $EXTENSION_CLASS->overrideMultiLineMaxLines(I)I
                move-result v$maxReg
            """
        )
    }
}

private fun patchMultiplatformTextTypeLayout() {
    val match = MultiplatformTextTypeLayoutFingerprint.matchOrNull() ?: return
    val method = match.method
    val moveResultIndex = match.instructionMatches.first().index + 1
    if (moveResultIndex > method.instructions.lastIndex) return
    val moveIns = method.getInstruction(moveResultIndex)
    if (moveIns.opcode != Opcode.MOVE_RESULT) return
    val maxLinesReg = (moveIns as OneRegisterInstruction).registerA

    if (maxLinesReg < 16) {
        method.addInstructions(
            moveResultIndex + 1,
            """
                invoke-static { v$maxLinesReg }, $EXTENSION_CLASS->overrideMultiLineMaxLines(I)I
                move-result v$maxLinesReg
            """
        )
    }
}

private fun patchByteStore() {
    val setMatches = ByteStoreSetBytesFingerprint.matchAll()
    setMatches.forEach { match ->
        match.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->overrideByteStoreState(Ljava/lang/String;[B)[B
                move-result-object p2
            """
        )
    }

    ByteStoreSetBytesWithMetadataFingerprint.matchAll().forEach { match ->
        match.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->overrideByteStoreState(Ljava/lang/String;[B)[B
                move-result-object p2
            """
        )
    }

    ByteStoreGetBytesFingerprint.matchAll().forEach { match ->
        val method = match.method
        val returnIndices = method.instructions.indices.filter {
            method.getInstruction(it).opcode == Opcode.RETURN_OBJECT
        }.reversed()
        for (idx in returnIndices) {
            val retReg = method.getInstruction<OneRegisterInstruction>(idx).registerA
            if (retReg < 16) {
                method.addInstructionsAtControlFlowLabel(
                    idx,
                    """
                        invoke-static { p1, v$retReg }, $EXTENSION_CLASS->overrideByteStoreState(Ljava/lang/String;[B)[B
                        move-result-object v$retReg
                    """
                )
            }
        }
    }

    val setNames = setMatches.map { it.method.name }.sorted()
    val primarySetMethodName = if ("m" in setNames) "m" else setNames.lastOrNull()
    if (primarySetMethodName != null) {
        ByteStoreCppProxyConstructorFingerprint.matchOrNull()?.let { ctorMatch ->
            val ctorMethod = ctorMatch.method
            val returnIndices = ctorMethod.instructions.indices.filter {
                ctorMethod.getInstruction(it).opcode == Opcode.RETURN_VOID
            }.reversed()
            for (idx in returnIndices) {
                ctorMethod.addInstructionsAtControlFlowLabel(
                    idx,
                    """
                        const-string v0, "$primarySetMethodName"
                        invoke-static { p0, v0 }, $EXTENSION_CLASS->registerByteStore(Ljava/lang/Object;Ljava/lang/String;)V
                    """
                )
            }
        }
    }
}

private fun patchElementProtoParser() {
    val match = ElementProtoParserFingerprint.matchOrNull() ?: return

    val hookedMethod = match.classDef.methods.firstOrNull { m ->
        m.implementation != null && m.instructions.any { ins ->
            ins.opcode == Opcode.INVOKE_STATIC &&
                ins.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == ELEMENT_PROTO_PARSER_EXTENSION &&
                        ref.name == "setHookedElement"
                } == true
        }
    }

    if (hookedMethod != null) {
        val setHookedIndex = hookedMethod.instructions.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_STATIC &&
                ins.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass == ELEMENT_PROTO_PARSER_EXTENSION &&
                        ref.name == "setHookedElement"
                } == true
        }
        if (setHookedIndex >= 0) {
            val hookedReg = hookedMethod.getInstruction<FiveRegisterInstruction>(setHookedIndex).registerD
            if (hookedReg < 16) {
                hookedMethod.addInstructionsAtControlFlowLabel(
                    setHookedIndex,
                    """
                        invoke-static { v$hookedReg }, $EXTENSION_CLASS->onElementLoaded([B)[B
                        move-result-object v$hookedReg
                    """
                )
            }
        }
        return
    }

    val method = match.method
    val returnIndices = method.instructions.indices.filter {
        method.getInstruction(it).opcode == Opcode.RETURN_OBJECT
    }.reversed()
    for (idx in returnIndices) {
        val retReg = method.getInstruction<OneRegisterInstruction>(idx).registerA
        if (retReg < 16) {
            method.addInstructionsAtControlFlowLabel(
                idx,
                """
                    invoke-static { v$retReg }, $EXTENSION_CLASS->onElementLoaded([B)[B
                    move-result-object v$retReg
                """
            )
        }
    }
}

@Suppress("unused")
val expandReadMorePatch = patch(
    name = "Expand Read More",
    description = "Shows truncated text (video titles, descriptions under Read more / See more, " +
        "comments, posts, and expandable blocks) immediately and in full. " +
        "Fetches full titles/descriptions when truncated server-side. " +
        "Apply together with the official Morphe patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    execute {
        appendAddOnPreferences(PREFERENCES)

        patchTextComponent()
        TextViewComponentOnMeasureFingerprint.matchOrNull()?.let(::patchTextViewComponentLayout)
        TextViewComponentOnBoundsDefinedFingerprint.matchOrNull()?.let(::patchTextViewComponentLayout)
        patchTextViewComponentMount()
        patchExpandableTextComponent()
        patchYouTubeTextView()
        YouTubeTextViewSetTextFingerprint.matchOrNull()?.let(::patchNativeTextViewSetText)
        YouTubeAppCompatTextViewSetTextFingerprint.matchOrNull()?.let(::patchNativeTextViewSetText)
        patchMultiplatformParagraph()
        LithoTextLayoutBuilderFingerprint.matchOrNull()?.let(::patchStaticLayoutBuilderMaxLines)
        ExtraStaticLayoutBuilderFingerprint.matchOrNull()?.let(::patchStaticLayoutBuilderMaxLines)
        patchMultiplatformTextTypeLayout()
        MultiplatformStaticLayoutFingerprint.matchAll().forEach { match ->
            if (match.method.parameters.firstOrNull()?.toString() == "Ljava/lang/CharSequence;") {
                patchStaticLayoutBuilderMaxLines(match)
            }
        }
        patchByteStore()
        patchElementProtoParser()
    }
}
