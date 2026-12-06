/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.inlineimages

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MAX_INLINE_IMAGE_DIMENSION_PX = 8192
private const val NEW_ASPECT_RATIO_THRESHOLD = 0.05f
private const val CAPTION_TEXT_SIZE = 0.75f
private const val CAPTION_EXTENSION_DESCRIPTOR = "Lapp/mix/extension/syncforreddit/media/inline/InlineImageCaptionExtension;"
private const val CLICKABLE_SPAN_DESCRIPTOR = "Lapp/mix/extension/syncforreddit/media/inline/InlineImageClickableSpan;"

@Suppress("unused")
val inlineImagesPatch = patch(
    name = "Fix inline images",
    description = "Fixes images in text posts showing as plain links instead of rendering inline. Also adds captions below the images where applicable.",
    default = true
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        installNativeImageLongClick()
        installCaptionViewer()
        val urlSpanType = classDefByStrings("sync-flair://")
            .single { it.sourceFile == "CustomUrlSpan.java" }
            .type

        // The text node, passed in as the first parameter. Its two append methods are resolved by
        // signature.
        val nodeType = HtmlLinkNodeFingerprint.method.parameterTypes.first().toString()
        val node = classDefBy(nodeType)
        val appendText = node.methods.single {
            it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
        }.name
        val appendStyled = node.methods.single {
            it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "[Ljava/lang/Object;")
        }.name

        installHtmlImageLimits()
        installCaptionSpan(urlSpanType)
        installCaptionText(nodeType, appendText, appendStyled)
        installViewerTitle()
    }
}

private fun installNativeImageLongClick() {
    val nativeSpan = classDefBy { definition ->
        definition.sourceFile == "CustomUrlSpan.java" &&
            definition.methods.any { it.name == "onLongClick" }
    }
    val clickableInterface = classDefBy { definition ->
        definition.sourceFile == "CustomClickableSpan.java" &&
            definition.methods.any { it.name == "onLongClick" }
    }
    mutableClassDefBy(CLICKABLE_SPAN_DESCRIPTOR).interfaces.add(clickableInterface.type)
    mutableClassDefBy(CLICKABLE_SPAN_DESCRIPTOR).methods.single { it.name == "longClick" }
        .addInstructions(0, """
            new-instance t0, ${nativeSpan.type}
            invoke-direct {t0, p0}, ${nativeSpan.type}-><init>(Ljava/lang/String;)V
            invoke-virtual {t0, p1}, ${nativeSpan.type}->onLongClick(Landroid/view/View;)V
            return-void
        """.trimIndent())
}

private fun installCaptionViewer() {
    val imageLink = classDefBy { definition ->
        definition.sourceFile == "LinkHelper.java" && definition.methods.any { method ->
            method.parameters.size == 10 && method.returnType == "Z" &&
                method.parameters.first().type == "Landroid/content/Context;"
        }
    }.methods.single { method ->
        method.parameters.size == 10 && method.returnType == "Z" &&
            method.parameters.first().type == "Landroid/content/Context;"
    }
    val imageLinkRef = "${imageLink.definingClass}->${imageLink.name}(" +
        imageLink.parameters.joinToString("") { it.type } + ")${imageLink.returnType}"
    val imageMethod = mutableClassDefBy(CAPTION_EXTENSION_DESCRIPTOR)
        .methods.single { it.name == "openImageWithCaption" }
    imageMethod.addInstructions(0, """
        move-object/from16 t0, p0
        const/4 t1, 0x0
        const/4 t2, 0x0
        move-object/from16 t3, p1
        const/4 t4, 0x0
        move-object/from16 t5, p2
        const/4 t6, 0x0
        const/4 t7, 0x0
        const/4 t8, 0x0
        const/4 t9, 0x0
        invoke-static/range {t0 .. t9}, $imageLinkRef
        move-result t0
        return t0
    """.trimIndent())
}

private fun installHtmlImageLimits() {
    HtmlLinkNodeFingerprint.method.apply {
        val instructions = this.implementation?.instructions?.toList() ?: emptyList()

        val dimensionThresholdIndex = instructions.indexOfFirst { instr ->
            (instr as? NarrowLiteralInstruction)?.narrowLiteral == 2000
        }
        check(dimensionThresholdIndex != -1) { "Could not find the 2000px image dimension threshold" }
        replaceInstruction(dimensionThresholdIndex, "const v3, $MAX_INLINE_IMAGE_DIMENSION_PX")

        val aspectRatioThresholdIndex = instructions.indexOfFirst { instr ->
            (instr as? NarrowLiteralInstruction)?.narrowLiteral == 0.2f.toRawBits()
        }
        check(aspectRatioThresholdIndex != -1) { "Could not find the 0.2f aspect ratio threshold" }
        replaceInstruction(aspectRatioThresholdIndex, "const v3, ${NEW_ASPECT_RATIO_THRESHOLD.toRawBits()}")
    }
}

/** [urlSpanType] is Sync's native clickable span, resolved from its flair URL anchor. */
private fun installCaptionSpan(urlSpanType: String) {
    HtmlLinkNodeFingerprint.method.apply {
        val aspectRatioThresholdIndex = this.instructions.indexOfFirst { instr ->
            (instr as? NarrowLiteralInstruction)?.narrowLiteral == NEW_ASPECT_RATIO_THRESHOLD.toRawBits()
        }
        check(aspectRatioThresholdIndex != -1) { "Could not find the aspect ratio threshold" }

        val imageSpanConstructorIndex = this.instructions.withIndex().first { (index, instr) ->
            index > aspectRatioThresholdIndex &&
                (instr as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is TypeReference && ref.type == urlSpanType
                } == true
        }.index
        val imageSpanRegister =
            (this.getInstruction<ReferenceInstruction>(imageSpanConstructorIndex) as OneRegisterInstruction).registerA

        // swaps the span the node was given for one that opens the image with its caption as the
        // viewer's title. v11 is left alone for the append logic below.
        removeInstructions(imageSpanConstructorIndex, 2)
        addInstructions(
            imageSpanConstructorIndex,
            """
                invoke-static {v11}, $CAPTION_EXTENSION_DESCRIPTOR->buildCaption(Ljava/lang/String;)Ljava/lang/String;
                move-result-object t0
                new-instance v$imageSpanRegister, $CLICKABLE_SPAN_DESCRIPTOR
                invoke-direct {v$imageSpanRegister, v2, t0}, $CLICKABLE_SPAN_DESCRIPTOR-><init>(Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent()
        )
    }
}

/** Appends a caption on all three HTML return paths using the parser's resolved node methods. */
private fun installCaptionText(nodeType: String, appendText: String, appendStyled: String) {
    HtmlLinkNodeFingerprint.method.apply {
        val heightMarkerIndex = this.instructions.indexOfFirst { instr ->
            (instr as? ReferenceInstruction)?.reference?.let { ref ->
                ref is StringReference && ref.string == "&height"
            } == true
        }
        check(heightMarkerIndex != -1) { "Could not find the \"&height\" marker" }

        // pack link text + untruncated URL (v2 gets cut at "&height" below) into
        // v11, the only register free for the rest of this method.
        addInstructions(
            heightMarkerIndex,
            """
                new-instance v11, Ljava/lang/StringBuilder;
                invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V
                invoke-virtual {v11, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                const-string t0, "\u0001"
                invoke-virtual {v11, t0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v11
            """.trimIndent()
        )

        val returnVoidIndex = this.instructions.withIndex().first { (index, instr) ->
            index > heightMarkerIndex + 1 && instr.opcode == Opcode.RETURN_VOID
        }.index

        val returnVoidInstruction = this.getInstruction(returnVoidIndex)

        // 3 sibling branches reach this return-void, 2 via `goto`
        // inserting once here would let those gotos skip right past it, so insert at all 3 origins.
        val insertionPoints = this.instructions.withIndex().mapNotNull { (index, instr) ->
            when {
                index >= returnVoidIndex -> null
                (instr.opcode == Opcode.GOTO || instr.opcode == Opcode.GOTO_16 || instr.opcode == Opcode.GOTO_32) &&
                    (instr as BuilderOffsetInstruction).target.location.index == returnVoidIndex -> index
                else -> null
            }
        } + returnVoidIndex

        insertionPoints.sortedDescending().forEach { insertionIndex ->
            addInstructions(
                insertionIndex,
                """
                    invoke-static {v11}, $CAPTION_EXTENSION_DESCRIPTOR->buildCaption(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v11
                    if-eqz v11, :no_caption

                    const-string t0, "\n"
                    invoke-virtual {p0, t0}, $nodeType->$appendText(Ljava/lang/CharSequence;)V

                    const/4 t0, 0x2
                    new-array t0, t0, [Ljava/lang/Object;

                    new-instance t1, Landroid/text/style/RelativeSizeSpan;
                    const t2, ${CAPTION_TEXT_SIZE.toRawBits()}
                    invoke-direct {t1, t2}, Landroid/text/style/RelativeSizeSpan;-><init>(F)V
                    const/4 t2, 0x0
                    aput-object t1, t0, t2

                    new-instance t1, Landroid/text/style/AlignmentSpan${'$'}Standard;
                    sget-object t2, Landroid/text/Layout${'$'}Alignment;->ALIGN_CENTER:Landroid/text/Layout${'$'}Alignment;
                    invoke-direct {t1, t2}, Landroid/text/style/AlignmentSpan${'$'}Standard;-><init>(Landroid/text/Layout${'$'}Alignment;)V
                    const/4 t2, 0x1
                    aput-object t1, t0, t2

                    invoke-virtual {p0, v11, t0}, $nodeType->$appendStyled(Ljava/lang/String;[Ljava/lang/Object;)V
                """.trimIndent(),
                ExternalLabel("no_caption", returnVoidInstruction)
            )
        }
    }
}

private fun installViewerTitle() {
    SingleImageActivityBuildFragmentFingerprint.method.apply {
        val n4CallInstruction = this.instructions.first { instr ->
            (instr.opcode == Opcode.INVOKE_STATIC || instr.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                (instr as ReferenceInstruction).reference.let { ref ->
                    ref is MethodReference && ref.name == "n4"
                }
        } as RegisterRangeInstruction

        // n4's "title" arg (vStart+5) is hardcoded null; replace it with I0()'s
        // url_title value so a caption set via url_title actually renders.
        val titleRegister = n4CallInstruction.startRegister + 5

        val titleArgIndex = this.instructions.indexOfFirst { instr ->
            instr.opcode == Opcode.CONST_4 && (instr as OneRegisterInstruction).registerA == titleRegister
        }
        check(titleArgIndex != -1) { "Could not find the const/4 setting the title register to null" }

        removeInstructions(titleArgIndex, 1)
        addInstructions(
            titleArgIndex,
            """
                invoke-virtual {p0}, Lcom/laurencedawson/reddit_sync/ui/activities/media/AbstractImageActivity;->I0()Ljava/lang/String;
                move-result-object v$titleRegister
            """.trimIndent()
        )
    }
}
