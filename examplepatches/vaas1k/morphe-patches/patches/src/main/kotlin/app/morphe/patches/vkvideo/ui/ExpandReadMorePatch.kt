package app.morphe.patches.vkvideo.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO_TV
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HELPER_CLASS = "Lapp/morphe/extension/vkvideo/ui/ExpandReadMoreHelper;"
private const val EXPAND_TV = "$HELPER_CLASS->expandTextView(Landroid/widget/TextView;)V"
private const val EXPAND_MULTILINE_TV = "$HELPER_CLASS->expandMultiLineTextView(Landroid/widget/TextView;)V"

private fun paramSlots(method: Method): Int {
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    var slots = if (isStatic) 0 else 1
    for (pt in method.parameterTypes) {
        slots += if (pt == "J" || pt == "D") 2 else 1
    }
    return slots
}

private fun paramRegister(method: Method, paramIndex: Int): Int {
    val impl = method.implementation ?: error("No implementation for ${method.definingClass}->${method.name}")
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val totalSlots = paramSlots(method)
    var offset = if (isStatic) 0 else 1
    for (i in 0 until paramIndex) {
        val pt = method.parameterTypes[i]
        offset += if (pt == "J" || pt == "D") 2 else 1
    }
    return impl.registerCount - totalSlots + offset
}

private fun thisRegister(method: Method): Int {
    val impl = method.implementation ?: error("No implementation for ${method.definingClass}->${method.name}")
    return impl.registerCount - paramSlots(method)
}

private fun findConsecutiveParams(params: List<CharSequence>, seq: List<String>): Int {
    if (params.size < seq.size) return -1
    outer@ for (i in 0..params.size - seq.size) {
        for (j in seq.indices) {
            if (params[i + j].toString() != seq[j]) continue@outer
        }
        return i
    }
    return -1
}

@Suppress("unused")
val expandReadMorePatch = bytecodePatch(
    name = "Expand Read More",
    description = "Automatically expands truncated video titles, descriptions, comments, and clips text without tapping 'Show more' / 'Ещё'.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)
    compatibleWith(COMPATIBILITY_VK_VIDEO_TV)

    extendWith("extensions/vkvideo.mpe")

    execute {
        var ellipsizeHelperMatched = false
        var aboutVideoRedesignMatched = false
        var composeExpandableMatched = false
        var commentInitialStateMatched = false
        var baseExpandableMatched = false
        var viewVkExpandableMatched = false
        var expandableGroupMatched = false
        var appCompatOnMeasureMatched = false

        var ellipsizeHelperCls: ClassDef? = null
        var aboutVideoRedesignCls: ClassDef? = null
        var composeExpandableCls: ClassDef? = null
        val commentExpandableClasses = mutableListOf<ClassDef>()
        var baseExpandableCls: ClassDef? = null

        classDefForEach { cls ->
            when (cls.sourceFile) {
                "TextViewEllipsizeEnd.kt" -> if (ellipsizeHelperCls == null && cls.type != "Lcom/vk/core/view/TextViewEllipsizeEnd;") {
                    ellipsizeHelperCls = cls
                }
                "AboutVideoDescriptionRedesignDelegate.kt" -> if (aboutVideoRedesignCls == null && cls.fields.any { it.type == "Lcom/vk/core/view/TextViewEllipsizeEnd;" }) {
                    aboutVideoRedesignCls = cls
                }
                "VkExpandableText.kt" -> if (composeExpandableCls == null && cls.methods.any { m ->
                        AccessFlags.STATIC.isSet(m.accessFlags) &&
                            m.parameterTypes.size >= 18 &&
                            m.parameterTypes[1].toString() == "Z" &&
                            findConsecutiveParams(
                                m.parameterTypes,
                                listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/String;")
                            ) >= 0
                    }
                ) {
                    composeExpandableCls = cls
                }
                "CommentExpandableText.kt" -> if (!cls.type.contains("\$")) {
                    commentExpandableClasses.add(cls)
                }
                "BaseExpandableText.kt" -> if (baseExpandableCls == null && !cls.type.contains("\$") && cls.methods.any {
                        it.name == "setShouldTruncate" &&
                            it.returnType == "V" &&
                            it.parameterTypes.map(CharSequence::toString) == listOf("Z")
                    }
                ) {
                    baseExpandableCls = cls
                }
            }
        }

        // 1. TextViewEllipsizeEnd helper (Lm62/d0;->a(IIZ)Ljava/lang/CharSequence;)
        ellipsizeHelperCls?.let { cls ->
            val textViewField = cls.fields.firstOrNull { it.type == "Landroid/widget/TextView;" } ?: return@let
            val widthField = cls.fields.firstOrNull { it.type == "I" } ?: return@let
            val charSeqFields = cls.fields.filter { it.type == "Ljava/lang/CharSequence;" }
            if (charSeqFields.size < 2) return@let

            val method = cls.methods.firstOrNull {
                it.returnType == "Ljava/lang/CharSequence;" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "Z")
            } ?: return@let

            val instructions = method.implementation?.instructions?.toList() ?: return@let
            var suffixFieldName: String? = null
            var fullTextFieldName: String? = null

            for (i in 0 until instructions.size - 1) {
                val ins = instructions[i]
                val next = instructions[i + 1]
                if (ins.opcode == Opcode.IGET_OBJECT) {
                    val fRef = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (fRef.definingClass == cls.type && fRef.type == "Ljava/lang/CharSequence;") {
                        if (next.opcode == Opcode.INVOKE_DIRECT) {
                            val mRef = (next as ReferenceInstruction).reference as? MethodReference
                            if (mRef?.definingClass == "Landroid/text/SpannableStringBuilder;" && mRef.name == "<init>") {
                                suffixFieldName = fRef.name
                            }
                        }
                    }
                }
            }

            if (suffixFieldName != null) {
                for (i in 0 until instructions.size - 1) {
                    val ins = instructions[i]
                    val next = instructions[i + 1]
                    if (ins.opcode == Opcode.IGET_OBJECT && next.opcode == Opcode.INVOKE_INTERFACE) {
                        val fRef = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                        val mRef = (next as ReferenceInstruction).reference as? MethodReference ?: continue
                        if (fRef.definingClass == cls.type &&
                            fRef.type == "Ljava/lang/CharSequence;" &&
                            fRef.name != suffixFieldName &&
                            mRef.definingClass == "Ljava/lang/CharSequence;" &&
                            mRef.name == "length"
                        ) {
                            fullTextFieldName = fRef.name
                            break
                        }
                    }
                }
            }

            if (fullTextFieldName != null && fullTextFieldName != suffixFieldName) {
                val mutableMethod = mutableClassDefBy(cls).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                val selfReg = thisRegister(mutableMethod)
                val smali = if (selfReg >= 16) {
                    """
                        move-object/from16 v0, p0
                        move/from16 v1, p1
                        iput v1, v0, ${cls.type}->${widthField.name}:I
                        iget-object v1, v0, ${cls.type}->${textViewField.name}:Landroid/widget/TextView;
                        invoke-static { v1 }, $EXPAND_TV
                        iget-object v0, v0, ${cls.type}->${fullTextFieldName}:Ljava/lang/CharSequence;
                        return-object v0
                    """
                } else {
                    """
                        iput p1, p0, ${cls.type}->${widthField.name}:I
                        iget-object v0, p0, ${cls.type}->${textViewField.name}:Landroid/widget/TextView;
                        invoke-static { v0 }, $EXPAND_TV
                        iget-object v0, p0, ${cls.type}->${fullTextFieldName}:Ljava/lang/CharSequence;
                        return-object v0
                    """
                }
                mutableMethod.addInstructions(0, smali)
                ellipsizeHelperMatched = true
                println("ExpandReadMorePatch: hooked TextViewEllipsizeEnd helper ${cls.type}->${method.name} (full=$fullTextFieldName, suffix=$suffixFieldName)")
            }
        }

        // 2. AboutVideoDescriptionRedesignDelegate ViewHolder <init>
        aboutVideoRedesignCls?.let { cls ->
            val titleField = cls.fields.firstOrNull { it.type == "Landroidx/appcompat/widget/AppCompatTextView;" } ?: return@let
            val descField = cls.fields.firstOrNull { it.type == "Lcom/vk/core/view/components/text/links/VkLinkedText;" } ?: return@let
            val ellipsizeField = cls.fields.firstOrNull { it.type == "Lcom/vk/core/view/TextViewEllipsizeEnd;" } ?: return@let

            val ctor = cls.methods.firstOrNull { it.name == "<init>" } ?: return@let
            val mutableCtor = mutableClassDefBy(cls).methods.first {
                it.name == "<init>" && it.parameterTypes == ctor.parameterTypes
            }
            val insns = mutableCtor.implementation?.instructions?.toList() ?: return@let
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (retIdx < 0) return@let

            val selfReg = thisRegister(mutableCtor)
            val smali = if (selfReg >= 16) {
                """
                    move-object/from16 v0, p0
                    iget-object v1, v0, ${cls.type}->${titleField.name}:${titleField.type}
                    invoke-static { v1 }, $EXPAND_TV
                    iget-object v1, v0, ${cls.type}->${descField.name}:${descField.type}
                    invoke-static { v1 }, $EXPAND_TV
                    iget-object v1, v0, ${cls.type}->${ellipsizeField.name}:${ellipsizeField.type}
                    invoke-static { v1 }, $EXPAND_TV
                """
            } else {
                """
                    iget-object v0, p0, ${cls.type}->${titleField.name}:${titleField.type}
                    invoke-static { v0 }, $EXPAND_TV
                    iget-object v0, p0, ${cls.type}->${descField.name}:${descField.type}
                    invoke-static { v0 }, $EXPAND_TV
                    iget-object v0, p0, ${cls.type}->${ellipsizeField.name}:${ellipsizeField.type}
                    invoke-static { v0 }, $EXPAND_TV
                """
            }
            mutableCtor.addInstructions(retIdx, smali)
            aboutVideoRedesignMatched = true
            println("ExpandReadMorePatch: hooked AboutVideoDescriptionRedesignDelegate ${cls.type}-><init> (${titleField.name}, ${descField.name}, ${ellipsizeField.name})")
        }

        // 3a. Compose VkExpandableText (Lcom/vk/core/compose/component/db;->d)
        composeExpandableCls?.let { cls ->
            val targetMethod = cls.methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size >= 18 &&
                    m.parameterTypes[1].toString() == "Z" &&
                    findConsecutiveParams(
                        m.parameterTypes,
                        listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/String;")
                    ) >= 0
            }.maxByOrNull { it.parameterTypes.size } ?: return@let

            val seqIdx = findConsecutiveParams(
                targetMethod.parameterTypes,
                listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/String;")
            )
            val mutableMethod = mutableClassDefBy(cls).methods.first {
                it.name == targetMethod.name && it.parameterTypes == targetMethod.parameterTypes
            }
            val isExpandedReg = paramRegister(mutableMethod, 1)
            val expandedMaxLinesReg = paramRegister(mutableMethod, seqIdx + 1)
            val collapseTextReg = paramRegister(mutableMethod, seqIdx + 3)

            val localCount = (mutableMethod.implementation?.registerCount ?: 0) - paramSlots(mutableMethod)
            if (localCount >= 1 && isExpandedReg < 256 && expandedMaxLinesReg < 256 && collapseTextReg < 256) {
                mutableMethod.addInstructions(
                    0,
                    """
                        const/4 v0, 0x1
                        move/from16 v$isExpandedReg, v0
                        const v0, 0x7fffffff
                        move/from16 v$expandedMaxLinesReg, v0
                        const/4 v0, 0x0
                        move-object/from16 v$collapseTextReg, v0
                    """
                )
                composeExpandableMatched = true
                println("ExpandReadMorePatch: hooked Compose VkExpandableText ${cls.type}->${mutableMethod.name} (expanded=v$isExpandedReg, maxLines=v$expandedMaxLinesReg, collapse=v$collapseTextReg)")
            }
        }

        // 3b. CommentExpandableText.kt initial state Boolean.FALSE -> Boolean.TRUE
        for (cls in commentExpandableClasses) {
            for (method in cls.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (i in 0 until insns.size - 1) {
                    val ins = insns[i]
                    val next = insns[i + 1]
                    if (ins.opcode == Opcode.SGET_OBJECT && next.opcode == Opcode.INVOKE_STATIC) {
                        val fRef = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                        val mRef = (next as ReferenceInstruction).reference as? MethodReference ?: continue
                        if (fRef.definingClass == "Ljava/lang/Boolean;" &&
                            fRef.name == "FALSE" &&
                            fRef.type == "Ljava/lang/Boolean;" &&
                            mRef.definingClass.startsWith("Landroidx/compose/runtime/")
                        ) {
                            val reg = (ins as OneRegisterInstruction).registerA
                            val mutableMethod = mutableClassDefBy(cls).methods.first {
                                it.name == method.name && it.parameterTypes == method.parameterTypes
                            }
                            mutableMethod.replaceInstruction(i, "sget-object v$reg, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
                            commentInitialStateMatched = true
                            println("ExpandReadMorePatch: flipped CommentExpandableText initial state to TRUE in ${cls.type}->${method.name} at [$i]")
                            break
                        }
                    }
                }
            }
        }

        // 4a. BaseExpandableText.setShouldTruncate(Z)V
        baseExpandableCls?.let { cls ->
            val m = cls.methods.firstOrNull {
                it.name == "setShouldTruncate" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Z")
            } ?: return@let
            val mutableMethod = mutableClassDefBy(cls).methods.first {
                it.name == m.name && it.parameterTypes == m.parameterTypes
            }
            val argReg = paramRegister(mutableMethod, 0)
            val smali = if (argReg >= 16) {
                """
                    const/4 v0, 0x0
                    move/from16 v$argReg, v0
                """
            } else {
                "const/4 p1, 0x0"
            }
            mutableMethod.addInstructions(0, smali)
            baseExpandableMatched = true
            println("ExpandReadMorePatch: disabled truncation in ${cls.type}->setShouldTruncate(Z)V")
        }

        // 4b. View VkExpandableText collapse method (G()V)
        classDefByOrNull("Lcom/vk/core/view/components/text/expandable/VkExpandableText;")?.let { cls ->
            val collapseMethod = cls.methods.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes.isEmpty() && run {
                    val insns = m.implementation?.instructions?.toList() ?: return@run false
                    var sawTrue = false
                    insns.any { ins ->
                        if (ins.opcode == Opcode.CONST_4 && (ins as NarrowLiteralInstruction).narrowLiteral == 1) {
                            sawTrue = true
                            false
                        } else if (sawTrue && ins.opcode == Opcode.INVOKE_VIRTUAL) {
                            val mRef = (ins as ReferenceInstruction).reference as? MethodReference
                            mRef?.name == "setShouldTruncate" && mRef.parameterTypes.map(CharSequence::toString) == listOf("Z")
                        } else {
                            false
                        }
                    }
                }
            }
            if (collapseMethod != null) {
                val mutableMethod = mutableClassDefBy(cls).methods.first {
                    it.name == collapseMethod.name && it.parameterTypes == collapseMethod.parameterTypes
                }
                val selfReg = thisRegister(mutableMethod)
                val smali = if (selfReg >= 16) {
                    """
                        move-object/from16 v0, p0
                        invoke-static { v0 }, $EXPAND_TV
                        const/4 v1, 0x0
                        invoke-virtual { v0, v1 }, ${cls.superclass}->setShouldTruncate(Z)V
                        return-void
                    """
                } else {
                    """
                        invoke-static { p0 }, $EXPAND_TV
                        const/4 v0, 0x0
                        invoke-virtual { p0, v0 }, ${cls.superclass}->setShouldTruncate(Z)V
                        return-void
                    """
                }
                mutableMethod.addInstructions(0, smali)
                viewVkExpandableMatched = true
                println("ExpandReadMorePatch: hooked View VkExpandableText collapse ${cls.type}->${mutableMethod.name}()")
            }
        }

        // 5. ExpandableTextViewGroup.setMaxLines(I)V + onMeasure(II)V
        classDefByOrNull("Lcom/vk/core/view/ExpandableTextViewGroup;")?.let { cls ->
            val setMax = cls.methods.firstOrNull {
                it.name == "setMaxLines" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I")
            }
            val onMeasure = cls.methods.firstOrNull {
                it.name == "onMeasure" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I", "I")
            }
            val textField = cls.fields.firstOrNull { it.type == "Lcom/vk/core/view/links/LinkedTextView;" }

            if (setMax != null && onMeasure != null && textField != null) {
                val mutableCls = mutableClassDefBy(cls)
                mutableCls.methods.first { it.name == "setMaxLines" && it.parameterTypes == setMax.parameterTypes }
                    .addInstructions(0, "const p1, 0x7fffffff")

                val mutableMeasure = mutableCls.methods.first { it.name == "onMeasure" && it.parameterTypes == onMeasure.parameterTypes }
                val selfReg = thisRegister(mutableMeasure)
                val smali = if (selfReg >= 16) {
                    """
                        move-object/from16 v0, p0
                        iget-object v0, v0, ${cls.type}->${textField.name}:${textField.type}
                        invoke-static { v0 }, $EXPAND_TV
                    """
                } else {
                    """
                        iget-object v0, p0, ${cls.type}->${textField.name}:${textField.type}
                        invoke-static { v0 }, $EXPAND_TV
                    """
                }
                mutableMeasure.addInstructions(0, smali)
                expandableGroupMatched = true
                println("ExpandReadMorePatch: hooked ExpandableTextViewGroup setMaxLines + onMeasure (${textField.name})")
            }
        }

        // 6. AppCompatTextView.onMeasure(II)V
        classDefByOrNull("Landroidx/appcompat/widget/AppCompatTextView;")?.let { cls ->
            val onMeasure = cls.methods.firstOrNull {
                it.name == "onMeasure" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I", "I")
            }
            if (onMeasure != null) {
                val mutableMeasure = mutableClassDefBy(cls).methods.first {
                    it.name == "onMeasure" && it.parameterTypes == onMeasure.parameterTypes
                }
                val selfReg = thisRegister(mutableMeasure)
                val smali = if (selfReg >= 16) {
                    """
                        move-object/from16 v0, p0
                        invoke-static { v0 }, $EXPAND_MULTILINE_TV
                    """
                } else {
                    """
                        invoke-static { p0 }, $EXPAND_MULTILINE_TV
                    """
                }
                mutableMeasure.addInstructions(0, smali)
                appCompatOnMeasureMatched = true
                println("ExpandReadMorePatch: hooked AppCompatTextView->onMeasure(II)V (p0=v$selfReg)")
            }
        }

        if (!ellipsizeHelperMatched) println("WARNING: ExpandReadMorePatch: TextViewEllipsizeEnd helper not matched")
        if (!aboutVideoRedesignMatched) println("WARNING: ExpandReadMorePatch: AboutVideoDescriptionRedesignDelegate not matched")
        if (!composeExpandableMatched) println("WARNING: ExpandReadMorePatch: Compose VkExpandableText not matched")
        if (!commentInitialStateMatched) println("WARNING: ExpandReadMorePatch: CommentExpandableText initial state not matched")
        if (!baseExpandableMatched) println("WARNING: ExpandReadMorePatch: BaseExpandableText.setShouldTruncate not matched")
        if (!viewVkExpandableMatched) println("WARNING: ExpandReadMorePatch: View VkExpandableText collapse not matched")
        if (!expandableGroupMatched) println("WARNING: ExpandReadMorePatch: ExpandableTextViewGroup not matched")
        if (!appCompatOnMeasureMatched) println("WARNING: ExpandReadMorePatch: AppCompatTextView.onMeasure not matched")
    }
}
