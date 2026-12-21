package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.jason.gboardpatches.patches.gboard.shared.isReference
import java.io.File

private const val IOS_EMOJI_RUNTIME = "Ldev/electroundead/gboardvoice/iosemoji/GboardIosEmojiRuntime;"
private const val IOS_EMOJI_FONT_RES = "iosemoji/AppleColorEmoji.ttf"
private const val IOS_EMOJI_ASSET_PATH = "fonts/AppleColorEmoji.ttf"

internal val iosEmojiBytecodePatch = bytecodePatch(
    description = "Hook Gboard emoji rendering (EmojiView, EmojiSpan, TextViews, and glyph checker) to use Apple Color Emoji.",
) {
    compatibleWith(VoiceConstants.STOCK)
    dependsOn(voiceExtensionCarrierPatch)

    execute {
        hookEmojiViewBitmapRenderer()
        hookEmojiCompatSpanDraw()
        hookTransformationTextViewHelper()
        hookAutoCenterScaleTextView()
        hookUnicodeRenderableChecker()
    }
}

@Suppress("unused")
val gboardIosEmojiPatch = resourcePatch(
    name = "iOS Emoji",
    description = "Replaces Gboard's emoji rendering (emoji picker, popups, keys, and suggestions) with Apple Color Emoji.",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)
    dependsOn(iosEmojiBytecodePatch)

    finalize {
        val cl = VoiceConstants::class.java.classLoader
        val stream = cl.getResourceAsStream(IOS_EMOJI_FONT_RES)
            ?: error("iOS Emoji font resource not found: $IOS_EMOJI_FONT_RES")
        val target = File(get("assets"), IOS_EMOJI_ASSET_PATH)
        target.parentFile?.mkdirs()
        stream.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
    }
}

private fun BytecodePatchContext.hookEmojiViewBitmapRenderer() {
    val emojiViewClass = mutableClassDefByOrNull(
        "Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;",
    ) ?: error("iOS Emoji: EmojiView class not found")

    val oggType = emojiViewClass.fields.firstNotNullOfOrNull { field ->
        val type = field.type
        if (!type.startsWith("L") || type.startsWith("Landroid/") || type.startsWith("Ljava/")) {
            null
        } else {
            val candidate = mutableClassDefByOrNull(type)
            val fieldTypes = candidate?.fields?.mapTo(hashSetOf()) { it.type }.orEmpty()
            if ("Landroid/text/TextPaint;" in fieldTypes &&
                "Landroid/graphics/Canvas;" in fieldTypes &&
                "Landroid/graphics/Rect;" in fieldTypes &&
                "Landroid/graphics/Typeface;" in fieldTypes
            ) {
                type
            } else {
                null
            }
        }
    } ?: error("iOS Emoji: EmojiView bitmap renderer helper class not found")

    val callMethod = mutableClassDefByOrNull { classDef ->
        "Ljava/util/concurrent/Callable;" in classDef.interfaces &&
            classDef.methods.any { method ->
                method.name == "call" &&
                    method.parameterTypes.isEmpty() &&
                    method.implementation?.instructions?.let { insns ->
                        insns.any { it.isReference(oggType) } &&
                            insns.any { it.isReference("Landroid/text/TextPaint;->set(Landroid/graphics/Paint;)V") } &&
                            insns.any { it.isReference("Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V") }
                    } == true
            }
    }?.methods?.first { it.name == "call" && it.parameterTypes.isEmpty() }
        ?: error("iOS Emoji: EmojiView Callable.call() not found")

    val insns = callMethod.implementation?.instructions.orEmpty()
    val oggCheckCastIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.CHECK_CAST &&
            ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == oggType
    }
    check(oggCheckCastIdx >= 0) { "iOS Emoji: check-cast to $oggType not found in ${callMethod.definingClass}" }

    val paintSetIdx = (oggCheckCastIdx + 1 until insns.size).firstOrNull { idx ->
        insns[idx].isReference("Landroid/text/TextPaint;->set(Landroid/graphics/Paint;)V")
    } ?: error("iOS Emoji: TextPaint.set not found after $oggType cast")

    val paintReg = (insns[paintSetIdx] as? FiveRegisterInstruction)?.registerC
        ?: (insns[paintSetIdx] as? RegisterRangeInstruction)?.startRegister
        ?: error("iOS Emoji: unable to determine TextPaint register")

    callMethod.addInstructionsWithLabels(
        paintSetIdx + 1,
        """
            invoke-static {v$paintReg}, $IOS_EMOJI_RUNTIME->applyEmojiTypeface(Landroid/graphics/Paint;)Z
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookEmojiCompatSpanDraw() {
    val spanClass = mutableClassDefByOrNull { classDef ->
        classDef.superclass == "Landroid/text/style/ReplacementSpan;" &&
            classDef.methods.any { method ->
                method.name == "<init>" &&
                    method.implementation?.instructions?.any {
                        it.isReference("metadata cannot be null")
                    } == true
            }
    } ?: error("iOS Emoji: EmojiSpan class not found")

    val drawMethod = spanClass.methods.firstOrNull { method ->
        method.name == "draw" &&
            method.parameterTypes == listOf(
                "Landroid/graphics/Canvas;",
                "Ljava/lang/CharSequence;",
                "I",
                "I",
                "F",
                "I",
                "I",
                "I",
                "Landroid/graphics/Paint;",
            ) &&
            method.returnType == "V"
    } ?: error("iOS Emoji: EmojiSpan.draw method not found in ${spanClass.type}")

    checkLocalRegisters(drawMethod)
    drawMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p1 .. p9}, $IOS_EMOJI_RUNTIME->drawEmojiSpan(Landroid/graphics/Canvas;Ljava/lang/CharSequence;IIFIIILandroid/graphics/Paint;)Z
            move-result v0
            if-eqz v0, :ios_emoji_stock_span
            return-void
            :ios_emoji_stock_span
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookTransformationTextViewHelper() {
    val helperClass = findClassByLogTag(
        "com/google/android/libraries/inputmethod/widgets/text/TransformationTextViewHelper",
    )
    val methodImplClass = mutableClassDefByOrNull { classDef ->
        "Landroid/text/method/TransformationMethod;" in classDef.interfaces &&
            classDef.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterTypes == listOf(helperClass.type)
            }
    } ?: error("iOS Emoji: TransformationTextViewHelper TransformationMethod not found")

    val getTransformation = methodImplClass.methods.firstOrNull { method ->
        method.name == "getTransformation" &&
            method.parameterTypes == listOf("Ljava/lang/CharSequence;", "Landroid/view/View;") &&
            method.returnType == "Ljava/lang/CharSequence;"
    } ?: error("iOS Emoji: getTransformation not found in ${methodImplClass.type}")

    checkLocalRegisters(getTransformation)
    getTransformation.addInstructionsWithLabels(
        0,
        """
            invoke-static {p1}, $IOS_EMOJI_RUNTIME->transformText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object v0
            if-eqz v0, :ios_emoji_stock_transform
            return-object v0
            :ios_emoji_stock_transform
            nop
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookAutoCenterScaleTextView() {
    val acstv = mutableClassDefByOrNull(
        "Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;",
    ) ?: error("iOS Emoji: AutoCenterScaleTextView not found")

    val emojiCompatManager = findClassByLogTag(
        "com/google/android/libraries/inputmethod/emoji/renderer/EmojiCompatManager",
    )

    val setText = acstv.methods.firstOrNull { method ->
        method.name == "setText" &&
            method.parameterTypes == listOf(
                "Ljava/lang/CharSequence;",
                "Landroid/widget/TextView\$BufferType;",
            ) &&
            method.returnType == "V"
    } ?: error("iOS Emoji: AutoCenterScaleTextView.setText not found")

    val insns = setText.implementation?.instructions.orEmpty()
    val sgetIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == emojiCompatManager.type
    }
    check(sgetIdx >= 0) { "iOS Emoji: EmojiCompatManager reference not found in AutoCenterScaleTextView.setText" }
    val scratchReg = (insns[sgetIdx] as OneRegisterInstruction).registerA

    val superSetTextIdx = (sgetIdx + 1 until insns.size).firstOrNull { idx ->
        insns[idx].opcode == Opcode.INVOKE_SUPER &&
            ((insns[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setText"
    } ?: error("iOS Emoji: super.setText not found in AutoCenterScaleTextView.setText")

    val forcePlatformIdx = (superSetTextIdx - 1 downTo sgetIdx + 1).firstOrNull { idx ->
        insns[idx].opcode == Opcode.IPUT_BOOLEAN
    } ?: error("iOS Emoji: boolean field store before super.setText not found")

    setText.addInstructionsWithLabels(
        sgetIdx,
        """
            invoke-static {p1}, $IOS_EMOJI_RUNTIME->shouldUsePlatformTextViewForEmoji(Ljava/lang/CharSequence;)Z
            move-result v$scratchReg
            if-eqz v$scratchReg, :ios_emoji_stock_acstv
            goto :ios_emoji_force_platform
            :ios_emoji_stock_acstv
            nop
        """.trimIndent(),
        ExternalLabel("ios_emoji_force_platform", setText.getInstruction(forcePlatformIdx)),
    )
}

private fun BytecodePatchContext.hookUnicodeRenderableChecker() {
    val checkerClass = findClassByLogTag(
        "com/google/android/libraries/inputmethod/emoji/renderer/UnicodeRenderableChecker",
    )

    val singleArg = checkerClass.methods.firstOrNull { method ->
        method.parameterTypes == listOf("Ljava/lang/String;") && method.returnType == "Z"
    } ?: error("iOS Emoji: UnicodeRenderableChecker.hasGlyph(String) not found")

    val twoArg = checkerClass.methods.firstOrNull { method ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0] == "Ljava/lang/String;" &&
            method.returnType == "Z"
    } ?: error("iOS Emoji: UnicodeRenderableChecker.hasGlyph(String, CompatMetaData) not found")

    for (method in listOf(singleArg, twoArg)) {
        checkLocalRegisters(method)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $IOS_EMOJI_RUNTIME->hasGlyphIfEnabled(Ljava/lang/String;)I
                move-result v0
                if-ltz v0, :ios_emoji_stock_checker
                return v0
                :ios_emoji_stock_checker
                nop
            """.trimIndent(),
        )
    }
}

private fun BytecodePatchContext.findClassByLogTag(tag: String): MutableClass =
    mutableClassDefByOrNull { classDef ->
        classDef.methods.any { method ->
            method.name == "<clinit>" &&
                method.implementation?.instructions?.any { it.isReference(tag) } == true
        }
    } ?: error("iOS Emoji: class with log tag '$tag' not found")

private fun checkLocalRegisters(method: MutableMethod) {
    val impl = checkNotNull(method.implementation) {
        "iOS Emoji: missing implementation in ${method.definingClass}->${method.name}"
    }
    val paramWords = 1 + method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    check(impl.registerCount - paramWords >= 1) {
        "iOS Emoji: need at least 1 local register in ${method.definingClass}->${method.name}"
    }
}
