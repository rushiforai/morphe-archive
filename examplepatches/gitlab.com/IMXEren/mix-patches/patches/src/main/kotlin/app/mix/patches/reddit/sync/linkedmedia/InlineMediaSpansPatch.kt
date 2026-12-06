/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.linkedmedia

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HELPER = "Lapp/mix/extension/syncforreddit/media/inline/InlineMediaSpans;"

// Shared span layout, preview and touch support for linked images and videos.
internal val inlineMediaSpansPatch = patch {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val span = classDefBy { it.sourceFile == "InlineImageSpan.java" }
        val drawable = span.fields.single { it.type == "Landroid/graphics/drawable/Drawable;" }
        val view = span.fields.single { it.type == "Ljava/lang/ref/WeakReference;" }
        installSpan(span.type, "${span.type}->${drawable.name}:${drawable.type}",
            "${span.type}->${view.name}:${view.type}")
        installPreview(span.type)
        val textView = mutableClassDefBy(classDefBy {
            it.sourceFile == "SpannableTextView.java" && it.methods.any { method ->
                method.name == "onTouchEvent" && method.returnType == "Z"
            }
        }.type)
        textView.methods.single { it.name == "onTouchEvent" }.apply {
            addInstructions(0, """
                invoke-static {p0, p1}, $HELPER->handleTouch(Landroid/widget/TextView;Landroid/view/MotionEvent;)Z
                move-result t0
                if-eqz t0, :native_touch
                const/4 t0, 0x1
                return t0
            """.trimIndent(), ExternalLabel("native_touch", getInstruction(0)))
        }
    }
}

private fun installSpan(spanType: String, drawableRef: String, viewRef: String) {
    val spanClass = mutableClassDefBy(spanType)
    val load = spanClass.methods.single { method ->
        method.returnType == "V" && method.parameterTypes.size == 1 &&
            method.instructions.any { instruction ->
                instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.parameterTypes?.map(CharSequence::toString) == listOf("I", "I")
            }
    }
    val loadInterface = load.parameterTypes.single()
    val loadMethod = load.instructions.firstNotNullOf { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            it.parameterTypes.map(CharSequence::toString) == listOf("I", "I") && it.returnType == "V"
        }
    }
    load.addInstructions(0, """
        iget-object t0, p0, $viewRef
        invoke-static {p0, t0}, $HELPER->requestWidth(Ljava/lang/Object;Ljava/lang/ref/WeakReference;)I
        move-result t0
        if-lez t0, :native_load
        invoke-interface {p1, t0, t0}, $loadInterface->${loadMethod.name}(II)V
        return-void
    """.trimIndent(), ExternalLabel("native_load", load.getInstruction(0)))

    val bindView = spanClass.methods.single { method ->
        method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) ==
            listOf("Landroid/widget/TextView;")
    }
    bindView.addInstructions(0, """
        invoke-static {p0, p1}, $HELPER->viewAttached(Ljava/lang/Object;Landroid/widget/TextView;)V
    """.trimIndent())

    val failed = spanClass.methods.single { method ->
        method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) ==
            listOf("Landroid/graphics/drawable/Drawable;") && method.instructions.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "Load failed: "
        }
    }
    failed.addInstructions(0, """
        invoke-static {p0}, $HELPER->onLoadFailed(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :native_failure
        return-void
    """.trimIndent(), ExternalLabel("native_failure", failed.getInstruction(0)))

    spanClass.methods.single { it.name == "chooseHeight" }.apply {
        addInstructions(0, """
            invoke-static {p0, p6}, $HELPER->chooseHeight(Ljava/lang/Object;Landroid/graphics/Paint${'$'}FontMetricsInt;)V
        """.trimIndent())
    }

    spanClass.methods.single { it.name == "drawBackground" }.apply {
        val width = instructions.firstNotNullOfOrNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                instruction.opcode == Opcode.IPUT && it.definingClass == spanType && it.type == "I"
            }
        } ?: error("Inline span width field missing")
        addInstructions(0, """
            move-object/from16 t0, p0
            iget-object t1, t0, $drawableRef
            move-object/from16 t2, p1
            move/from16 t3, p3
            move/from16 t4, p4
            move/from16 t5, p5
            invoke-static/range {t0 .. t5}, $HELPER->draw(Ljava/lang/Object;Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;III)I
            move-result t0
            if-eqz t0, :native_background
            move-object/from16 t1, p0
            iput t0, t1, $spanType->${width.name}:I
            return-void
        """.trimIndent(), ExternalLabel("native_background", getInstruction(0)))
    }

    val loaded = spanClass.methods.single { method ->
        method.parameterTypes.size == 2 && method.parameterTypes.first().toString() ==
            "Landroid/graphics/drawable/Drawable;" && method.instructions.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "Loaded: "
        }
    }
    val returnIndex = loaded.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    loaded.addInstructions(returnIndex, """
        iget-object t0, p0, $drawableRef
        iget-object t1, p0, $viewRef
        invoke-static {p0, t0, t1}, $HELPER->onLoaded(Ljava/lang/Object;Landroid/graphics/drawable/Drawable;Ljava/lang/ref/WeakReference;)V
    """.trimIndent())
}

private fun installPreview(spanType: String) {
    val imageLoader = mutableClassDefBy(classDefBy { candidate ->
        candidate.sourceFile == "SpannableTextViewStringBuilder.java" &&
            candidate.methods.any { method -> method.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                    ?.string == "Settings shortcut"
            } }
    }.type).methods.single { method -> method.instructions.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)
            ?.string == "Settings shortcut"
    } }
    val sizeAnchor = imageLoader.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)
            ?.string == "Settings shortcut"
    }
    val imageUrl = classDefBy(spanType).methods.single {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
    }.name
    val glideLoadIndex = imageLoader.instructions.drop(sizeAnchor).indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                reference.definingClass.startsWith("Lcom/bumptech/glide/")
        } == true
    } + sizeAnchor
    check(glideLoadIndex > sizeAnchor && glideLoadIndex - sizeAnchor < 40) {
        "Missing inline media Glide load"
    }
    imageLoader.addInstructions(glideLoadIndex, """
        invoke-virtual {v1}, $spanType->$imageUrl()Ljava/lang/String;
        move-result-object t0
        invoke-static {v1, v9, t0}, $HELPER->previewUrl(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
        move-result-object v9
    """.trimIndent())
    val overrideIndex = imageLoader.instructions.drop(sizeAnchor).indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            reference.parameterTypes.map(CharSequence::toString) == listOf("I", "I") &&
                reference.returnType == reference.definingClass
        } == true
    } + sizeAnchor
    check(overrideIndex > sizeAnchor && overrideIndex - sizeAnchor < 70) {
        "Missing inline media Glide size override"
    }
    imageLoader.addInstructions(overrideIndex, """
        invoke-static {v1, v6}, $HELPER->requestWidth(Ljava/lang/Object;Ljava/lang/ref/WeakReference;)I
        move-result t0
        if-lez t0, :native_size
        move v9, t0
        invoke-static {v1, v6, t0}, $HELPER->requestHeight(Ljava/lang/Object;Ljava/lang/ref/WeakReference;I)I
        move-result v8
    """.trimIndent(), ExternalLabel("native_size", imageLoader.getInstruction(overrideIndex)))

    val centerCrop = classDefBy { it.sourceFile == "CenterCrop.java" }.type
    val fitCenter = classDefBy { it.sourceFile == "FitCenter.java" }.type
    val cropAt = imageLoader.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            reference.definingClass == centerCrop && reference.name == "<init>"
        } == true
    }
    check(cropAt >= 0) { "Missing inline media crop transform" }
    imageLoader.addInstructions(cropAt + 1, """
        invoke-static {v1}, $HELPER->fitsInside(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :native_crop
        new-instance v8, $fitCenter
        invoke-direct {v8}, $fitCenter-><init>()V
    """.trimIndent(), ExternalLabel("native_crop", imageLoader.getInstruction(cropAt + 1)))

    val roundedCorners = classDefBy { it.sourceFile == "GranularRoundedCorners.java" }.type
    val cornersAt = imageLoader.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            reference.definingClass == roundedCorners && reference.name == "<init>"
        } == true
    }
    check(cornersAt >= 0) { "Missing inline media corner transform" }
    imageLoader.addInstructions(cornersAt, """
        invoke-static {v1}, $HELPER->isInline(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :native_corners
        const/4 t0, 0x0
        invoke-direct {v4, t0, t0, t0, t0}, $roundedCorners-><init>(FFFF)V
        goto :corners_done
    """.trimIndent(),
        ExternalLabel("native_corners", imageLoader.getInstruction(cornersAt)),
        ExternalLabel("corners_done", imageLoader.getInstruction(cornersAt + 1)))
}
