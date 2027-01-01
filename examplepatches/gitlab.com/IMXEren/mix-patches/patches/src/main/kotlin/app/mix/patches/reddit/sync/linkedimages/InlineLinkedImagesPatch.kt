/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.linkedimages

import app.mix.patches.reddit.sync.linkedmedia.inlineMediaSpansPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.GlideClientFingerprint
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.upstream.humzakh.fix.inlineimages.HtmlLinkNodeFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HELPER = "Lapp/mix/extension/syncforreddit/media/inline/InlineLinkedImages;"
private const val TENOR_MEDIA = "Lapp/mix/extension/syncforreddit/media/providers/TenorMedia;"
private const val GIPHY_MEDIA = "Lapp/mix/extension/syncforreddit/media/providers/GiphyMedia;"
private const val MEDIA_LINKS = "Lapp/mix/extension/syncforreddit/media/MediaLinks;"
private const val THREAD_MEDIA = "Lapp/mix/extension/syncforreddit/media/cache/ThreadMedia;"
private const val INBOX_IMAGES = "Lapp/mix/extension/syncforreddit/media/inline/InboxImages;"
private const val CACHED_MEDIA = "Lapp/mix/extension/syncforreddit/media/cache/CachedMediaInterceptor;"


@Suppress("unused")
val inlineLinkedImagesPatch = patch(
    name = "Show linked images inline",
    description = "Shows direct Reddit images and Giphy GIFs inline in posts and comments.",
    default = true
) {
    dependsOn(inlineMediaSpansPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val optionsType = HtmlLinkNodeFingerprint.method.parameterTypes[1].toString()
        val span = classDefBy { it.sourceFile == "InlineImageSpan.java" }
        val urlSpan = classDefBy { it.sourceFile == "CustomUrlSpan.java" && it.methods.any { method ->
            method.name == "onLongClick"
        } }.type

        val nodeType = HtmlLinkNodeFingerprint.method.parameterTypes.first().toString()
        val node = classDefBy(nodeType)
        val appendText = node.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/CharSequence;")
        }.name
        val appendStyled = node.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "[Ljava/lang/Object;")
        }.name
        val nodeLength = node.methods.single {
            it.returnType == "I" && it.parameterTypes.isEmpty()
        }.name
        val addSpan = node.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/Object;", "I", "I", "I")
        }.name
        val htmlMethod = HtmlLinkNodeFingerprint.method
        val originalInstructions = htmlMethod.instructions.toList()
        val anchor = originalInstructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.let { ref ->
                ref is StringReference && ref.string == "sync-settings"
            }
        }
        check(anchor > 1) { "Missing link-parser anchor" }
        val textCall = originalInstructions.drop(anchor).firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                it.definingClass == nodeType && it.returnType == "Ljava/lang/String;" &&
                    it.parameterTypes.size == 1
            }
        }

        val childType = textCall.parameterTypes.single().toString()
        val pop = node.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(childType)
        }.name

        val previewField = originalInstructions.firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                it.name == "inlineImagePreviews" && it.type == "Z"
            }
        }
        val settingIndex = originalInstructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name == "inlineImagePreviews"
        }
        check(settingIndex > anchor)
        val previewGetter = (originalInstructions[settingIndex - 2] as ReferenceInstruction)
            .reference as MethodReference
        check(previewGetter.returnType == previewField.definingClass)
        val widthField = originalInstructions.firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                it.definingClass == optionsType && it.type == "I"
            }
        }
        val enabledField = originalInstructions.subList(anchor, settingIndex).asReversed().firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                it.definingClass == optionsType && it.type == "Z"
            }
        }
        val widthRef = "${widthField.definingClass}->${widthField.name}:${widthField.type}"
        val enabledRef = "${enabledField.definingClass}->${enabledField.name}:${enabledField.type}"
        val previewRef = "${previewField.definingClass}->${previewField.name}:${previewField.type}"
        val getterRef = "${previewGetter.definingClass}->${previewGetter.name}()${previewGetter.returnType}"
        val insertAt = htmlMethod.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.let { ref ->
                ref is StringReference && ref.string == "sync-settings"
            }
        }
        htmlMethod.addInstructions(insertAt, """
            iget-boolean t5, p1, $enabledRef
            if-eqz t5, :native_link
            invoke-static {}, $getterRef
            move-result-object t5
            iget-boolean t5, t5, $previewRef
            invoke-static {v2, v3, t5}, $HELPER->imageUrl(Ljava/lang/String;Ljava/lang/String;Z)Ljava/lang/String;
            move-result-object t5
            if-eqz t5, :native_link
            invoke-virtual {p0, v0}, $nodeType->$pop($childType)V
            invoke-virtual {p0}, $nodeType->$nodeLength()I
            move-result t3
            invoke-virtual {v3}, Ljava/lang/String;->length()I
            move-result t2
            sub-int t2, t3, t2
            new-instance t1, $urlSpan
            invoke-direct {t1, v2}, $urlSpan-><init>(Ljava/lang/String;)V
            const/16 t4, 0x21
            invoke-virtual {p0, t1, t2, t3, t4}, $nodeType->$addSpan(Ljava/lang/Object;III)V
            new-instance t0, ${span.type}
            const/4 t1, 0x0
            invoke-direct {t0, t5, t1}, ${span.type}-><init>(Ljava/lang/String;Ljava/lang/Integer;)V
            move-object t1, t5
            iget t5, p1, $widthRef
            invoke-static {t0, t1, t5}, $HELPER->markSpan(Ljava/lang/Object;Ljava/lang/String;I)V
            new-instance t1, $urlSpan
            invoke-direct {t1, v2}, $urlSpan-><init>(Ljava/lang/String;)V
            const/4 t5, 0x2
            new-array t2, t5, [Ljava/lang/Object;
            const/4 t5, 0x0
            aput-object t0, t2, t5
            const/4 t5, 0x1
            aput-object t1, t2, t5
            invoke-static {p0, t2, v3, v2}, $HELPER->deferImage(Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V
            return-void
        """.trimIndent(), ExternalLabel("native_link", htmlMethod.getInstruction(insertAt)))

        installImagePlacement(htmlMethod.definingClass, nodeType, childType, urlSpan, textCall.name,
            appendText, appendStyled, nodeLength)
        installGiphySource(previewField.definingClass, getterRef, span.type, urlSpan)
        installNativeImageClicks(span.type, urlSpan)
        installTenorResolver(urlSpan, span.type)
        installMediaPrefetch(getterRef, previewRef)
    }
}

/**
 * Places deferred link images where blocks of text start and end, and bridges the extension to Sync's
 * spanned-text builder.
 */
private fun installImagePlacement(
    converterType: String, nodeType: String, childType: String, urlSpan: String,
    removeText: String, appendText: String, appendStyled: String, nodeLength: String,
) {
    val node = classDefBy(nodeType)
    val charAt = node.methods.single {
        it.returnType == "C" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
    }.name
    val find = node.methods.single {
        it.returnType == childType && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Class;")
    }.name
    val helper = mutableClassDefBy(HELPER)
    fun bridge(name: String, body: String) {
        helper.methods.single { it.name == name }.addInstructions(0, body.trimIndent())
    }
    bridge("textLength", """
        check-cast p0, $nodeType
        invoke-virtual {p0}, $nodeType->$nodeLength()I
        move-result t0
        return t0
    """)
    bridge("charAt", """
        check-cast p0, $nodeType
        invoke-virtual {p0, p1}, $nodeType->$charAt(I)C
        move-result t0
        return t0
    """)
    bridge("appendText", """
        check-cast p0, $nodeType
        invoke-virtual {p0, p1}, $nodeType->$appendText(Ljava/lang/CharSequence;)V
        return-void
    """)
    bridge("appendStyled", """
        check-cast p0, $nodeType
        invoke-virtual {p0, p1, p2}, $nodeType->$appendStyled(Ljava/lang/String;[Ljava/lang/Object;)V
        return-void
    """)
    // The newest link span is the link that ends the text, and removing its text drops the span with it.
    bridge("removeLastLink", """
        check-cast p0, $nodeType
        const-class t0, $urlSpan
        invoke-virtual {p0, t0}, $nodeType->$find(Ljava/lang/Class;)$childType
        move-result-object t0
        invoke-virtual {p0, t0}, $nodeType->$removeText($childType)Ljava/lang/String;
        return-void
    """)

    val converter = mutableClassDefBy(converterType)
    val builder = converter.fields.single { it.type == nodeType }.name
    // Sync's start- and end-tag handlers, told apart by their parameters.
    listOf(
        listOf("Ljava/lang/String;"),
        listOf("Ljava/lang/String;", "Lorg/xml/sax/Attributes;"),
    ).forEach { parameters ->
        converter.methods.single { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == parameters &&
                method.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "blockquote"
                } == true
        }.addInstructions(0, """
            iget-object t0, p0, $converterType->$builder:$nodeType
            invoke-static {t0, p1}, $HELPER->blockBoundary(Ljava/lang/Object;Ljava/lang/String;)V
        """.trimIndent())
    }
    // The end of the text: images still waiting are placed before Sync finishes it.
    val build = converter.methods.single { it.returnType == nodeType && it.parameterTypes.isEmpty() }
    val finish = build.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let {
            it.definingClass == converterType && it.type == nodeType
        } == true
    }
    check(finish >= 0) { "Missing text builder read in the converter's build method" }
    build.addInstructions(finish, """
        iget-object t0, p0, $converterType->$builder:$nodeType
        invoke-static {t0}, $HELPER->placeImages(Ljava/lang/Object;)V
    """.trimIndent())
}

/** Downloads a thread's comment media as it loads, under Sync's own preload settings. */
private fun installMediaPrefetch(getterRef: String, previewRef: String) {

    installOkHttpInterceptor(THREAD_MEDIA)
    installOkHttpInterceptor(INBOX_IMAGES)
    installOkHttpInterceptor(CACHED_MEDIA, GlideClientFingerprint.method)
    val threadMedia = mutableClassDefBy(THREAD_MEDIA)
    val preload = PreloadAllowedFingerprint.method
    threadMedia.methods.single { it.name == "preloadAllowed" }.addInstructions(0, """
        invoke-static {p0}, ${preload.definingClass}->${preload.name}(I)Z
        move-result t0
        return t0
    """.trimIndent())
    threadMedia.methods.single { it.name == "previewsEnabled" }.addInstructions(0, """
        invoke-static {}, $getterRef
        move-result-object t0
        iget-boolean t0, t0, $previewRef
        return t0
    """.trimIndent())
    val post = classDefBy { it.sourceFile == "Post.java" &&
        it.methods.any { method -> method.name == "<init>" }
    }
    val value = classDefBy { it.sourceFile == "\$\$AutoValue_Post.java" && it.superclass == post.type }
    val idField = value.methods.single { it.name == "<init>" }.instructions.firstNotNullOf { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
            instruction.opcode == Opcode.IPUT_OBJECT && it.type == "Ljava/lang/String;"
        }
    }
    val idGetter = value.methods.single { method -> method.returnType == "Ljava/lang/String;" &&
        method.parameterTypes.isEmpty() && method.instructions.count() == 2 && method.instructions.any { instruction ->
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as? ReferenceInstruction)?.reference == idField
        }
    }
    threadMedia.methods.single { it.name == "postId" }.addInstructions(0, """
        check-cast p0, ${post.type}
        invoke-virtual {p0}, ${post.type}->${idGetter.name}()Ljava/lang/String;
        move-result-object t0
        return-object t0
    """.trimIndent())
}

private fun installTenorResolver(urlSpan: String, spanType: String) {
    val inlineImage = mutableClassDefBy(classDefBy { definition ->
        definition.sourceFile == "SyncHtmlToSpannedConverter.java" &&
            definition.methods.any { method -> method.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "tenor.com"
            } }
    }.type).methods.single { method -> method.instructions.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "tenor.com"
    } }
    val inlineSpan = inlineImage.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            reference.definingClass == spanType && reference.name == "<init>" &&
                reference.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Ljava/lang/Integer;")
        } == true
    }
    check(inlineSpan >= 0) { "Missing native Tenor inline-image span" }
    inlineImage.addInstructions(inlineSpan + 1,
        "invoke-static {v1, v2}, $HELPER->markTenor(Ljava/lang/Object;Ljava/lang/String;)V")
    val longClick = mutableClassDefBy(urlSpan).methods.single { method ->
        method.name == "onLongClick" &&
            method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
    }
    val urlClass = mutableClassDefBy(urlSpan)
    val url = urlClass.methods.single {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
    }
    val click = urlClass.methods.single {
        it.name == "onClick" && it.parameterTypes.map(CharSequence::toString) ==
            listOf("Landroid/view/View;")
    }
    val nativeLink = click.instructions.mapNotNull { instruction ->
        (instruction as? ReferenceInstruction)?.reference as? MethodReference
    }.distinctBy { "${it.definingClass}->${it.name}" }.single { reference ->
        reference.returnType == "Z" && reference.parameterTypes.map(CharSequence::toString) ==
            listOf("Landroid/content/Context;", "Ljava/lang/String;")
    }
    val linkRef = "${nativeLink.definingClass}->${nativeLink.name}(" +
        nativeLink.parameterTypes.joinToString("") + ")${nativeLink.returnType}"
    mutableClassDefBy(TENOR_MEDIA).define("openViewer",
        listOf("Landroid/view/View;", "Ljava/lang/String;"), "V", """
        invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        invoke-static {v0, p1}, $linkRef
        return-void
    """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
    click.addInstructions(0, """
        invoke-virtual {p0}, $urlSpan->${url.name}()Ljava/lang/String;
        move-result-object t0
        invoke-static {t0}, $TENOR_MEDIA->isTenorLanding(Ljava/lang/String;)Z
        move-result t1
        if-eqz t1, :native_click
        invoke-static {p1, t0}, $TENOR_MEDIA->open(Landroid/view/View;Ljava/lang/String;)V
        return-void
    """.trimIndent(), ExternalLabel("native_click", click.getInstruction(0)))
    val peek = longClick.instructions.firstNotNullOf { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { reference ->
            reference.returnType == "V" && reference.parameterTypes.size == 2 &&
                reference.definingClass.startsWith("Lcom/laurencedawson") &&
                reference.parameterTypes[1].toString().startsWith("L")
        }
    }
    val peekModel = longClick.instructions.firstNotNullOf { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { reference ->
            reference.returnType == peek.parameterTypes[1].toString() &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }
    }
    val peekRef = "${peek.definingClass}->${peek.name}(" +
        peek.parameterTypes.joinToString("") + ")${peek.returnType}"
    val modelRef = "${peekModel.definingClass}->${peekModel.name}(" +
        peekModel.parameterTypes.joinToString("") + ")${peekModel.returnType}"
    longClick.addInstructions(0, """
        invoke-virtual {p0}, $urlSpan->${url.name}()Ljava/lang/String;
        move-result-object t0
        invoke-static {t0}, $TENOR_MEDIA->isTenorPage(Ljava/lang/String;)Z
        move-result t1
        if-eqz t1, :native_long_click
        invoke-static {t0}, $TENOR_MEDIA->holdUrl(Ljava/lang/String;)Ljava/lang/String;
        move-result-object t0
        invoke-static {t0}, $modelRef
        move-result-object t2
        invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object t0
        invoke-static {t0, t2}, $peekRef
        return-void
    """.trimIndent(), ExternalLabel("native_long_click", longClick.getInstruction(0)))

    val inlineClass = classDefBy { definition ->
        definition.sourceFile == "SpannableTextViewStringBuilder.java" && definition.methods.any { method ->
            method.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "tenor.com"
            }
        }
    }
    val inlineLoad = mutableClassDefBy(inlineClass.type).methods.single { method ->
        method.instructions.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "tenor.com"
        } && method.instructions.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "Settings shortcut"
        }
    }
    val tenorAt = inlineLoad.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "tenor.com"
    }

    val diskCache = classDefBy { definition ->
        definition.sourceFile == "DiskCacheStrategy.java" &&
            definition.fields.count { field -> field.type == definition.type } == 5
    }
    val none = classDefBy { definition ->
        definition.sourceFile == "DiskCacheStrategy.java" && definition.superclass == diskCache.type &&
            definition.methods.filter { it.returnType == "Z" }.let { methods ->
                methods.size == 4 && methods.all { method ->
                    method.instructions.firstOrNull()?.let { instruction ->
                        instruction.opcode == Opcode.CONST_4 &&
                            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0
                    } == true
                }
            }
    }
    val initializer = diskCache.methods.single { it.name == "<clinit>" }
    val noneAt = initializer.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == none.type
    }
    check(noneAt >= 0)
    val noneField = initializer.instructions.drop(noneAt + 1).firstNotNullOf { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { reference ->
            instruction.opcode == Opcode.SPUT_OBJECT && reference.definingClass == diskCache.type
        }
    }
    val options = classDefBy { definition ->
        definition.sourceFile == "BaseRequestOptions.java" && definition.methods.any { method ->
            method.returnType == definition.type &&
                method.parameterTypes.map(CharSequence::toString) == listOf(diskCache.type)
        }
    }
    val disableDisk = options.methods.single { method ->
        method.returnType == options.type &&
            method.parameterTypes.map(CharSequence::toString) == listOf(diskCache.type)
    }
    val loadAt = inlineLoad.instructions.withIndex().indexOfFirst { (index, instruction) ->
        index > tenorAt && ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            reference.returnType == "Lcom/bumptech/glide/f;" &&
                reference.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
        } == true
    }
    check(loadAt > tenorAt && inlineLoad.getInstruction(loadAt + 1).opcode == Opcode.MOVE_RESULT_OBJECT)
    inlineLoad.addInstructions(loadAt + 2, """
        invoke-static {v9}, $TENOR_MEDIA->isTenorModel(Ljava/lang/Object;)Z
        move-result t0
        if-eqz t0, :normal_cache
        sget-object t0, ${noneField.definingClass}->${noneField.name}:${noneField.type}
        invoke-virtual {v2, t0}, ${options.type}->${disableDisk.name}(${diskCache.type})${options.type}
        move-result-object v2
        check-cast v2, Lcom/bumptech/glide/f;
    """.trimIndent(), ExternalLabel("normal_cache", inlineLoad.getInstruction(loadAt + 2)))

    val fetcher = mutableClassDefBy(classDefBy { it.sourceFile == "OkHttpStreamFetcher.java" }.type)
    val factory = fetcher.fields.single { it.type == "Lokhttp3/Call${'$'}Factory;" }
    val factoryRef = "${factory.definingClass}->${factory.name}:${factory.type}"
    fetcher.methods.single { it.name == "onResponse" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("Lokhttp3/Call;", "Lokhttp3/Response;")
    }.addInstructions(0, """
        iget-object t0, p0, $factoryRef
        invoke-static {t0, p1, p2}, $TENOR_MEDIA->resolve(Lokhttp3/Call${'$'}Factory;Lokhttp3/Call;Lokhttp3/Response;)Lokhttp3/Response;
        move-result-object p2
    """.trimIndent())
}

/** Places a comment's Giphy GIF after its block, like every other inline media. */
private fun installGiphySource(previewClass: String, getterRef: String, spanType: String, urlSpan: String) {
    val htmlImage = mutableClassDefBy(classDefBy {
        it.sourceFile == "SyncHtmlToSpannedConverter.java" && it.methods.any { method ->
            method.instructions.any { instruction -> ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "giphy%7C" }
        }
    }.type).methods.single { method ->
        method.instructions.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "giphy%7C" }
    }
    val sourceAt = htmlImage.instructions.indexOfFirst { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
            reference.definingClass == "Lorg/xml/sax/Attributes;" && reference.name == "getValue"
        } == true
    }
    check(sourceAt >= 0) { "Missing Giphy image source" }
    val animatedField = classDefBy(previewClass).fields.single {
        it.name == "commentsAnimatedImages" && it.type == "Z"
    }
    val animatedRef = "${animatedField.definingClass}->${animatedField.name}:Z"
    mutableClassDefBy(TENOR_MEDIA).methods.single { it.name == "animationsEnabled" }
        .addInstructions(0, """
            invoke-static {}, $getterRef
            move-result-object t0
            iget-boolean t0, t0, $animatedRef
            return t0
        """.trimIndent())
    htmlImage.addInstructions(sourceAt + 2, """
        invoke-static {p1}, $GIPHY_MEDIA->poster(Ljava/lang/String;)Ljava/lang/String;
        move-result-object t0
        if-eqz t0, :native_image
        new-instance t1, $spanType
        const/4 t2, 0x0
        invoke-direct {t1, t0, t2}, $spanType-><init>(Ljava/lang/String;Ljava/lang/Integer;)V
        move-object t3, t0
        invoke-static {p1}, $GIPHY_MEDIA->video(Ljava/lang/String;)Ljava/lang/String;
        move-result-object t2
        invoke-static {}, $getterRef
        move-result-object t0
        iget-boolean t0, t0, $animatedRef
        invoke-static {t1, t2, t0, t3}, $HELPER->markVideo(Ljava/lang/Object;Ljava/lang/String;ZLjava/lang/String;)V
        new-instance t3, $urlSpan
        invoke-direct {t3, t2}, $urlSpan-><init>(Ljava/lang/String;)V
        const/4 t2, 0x2
        new-array t4, t2, [Ljava/lang/Object;
        const/4 t2, 0x0
        aput-object t1, t4, t2
        const/4 t2, 0x1
        aput-object t3, t4, t2
        invoke-static {p0, t4}, $HELPER->deferMedia(Ljava/lang/Object;[Ljava/lang/Object;)V
        return-void
    """.trimIndent(), ExternalLabel("native_image", htmlImage.getInstruction(sourceAt + 2)))
}

private fun installNativeImageClicks(spanType: String, urlSpan: String) {
    val clickable = classDefBy { it.sourceFile == "CustomClickableSpan.java" }.type
    val imageUrl = classDefBy(spanType).methods.single {
        it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
    }.name
    val span = mutableClassDefBy(spanType)
    span.interfaces.add(clickable)
    for ((action, bridge) in listOf("onClick" to "clickImage", "onLongClick" to "holdImage")) {
        mutableClassDefBy(TENOR_MEDIA).methods.single { it.name == bridge }
            .addInstructions(0, """
                check-cast p1, $spanType
                invoke-virtual {p1, p0}, $spanType->$action(Landroid/view/View;)V
                return-void
            """.trimIndent())
    }
    for (action in listOf("onClick", "onLongClick")) {
        val hold = if (action == "onLongClick") """
            invoke-static {p0, v0}, $HELPER->holdUrl(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
        """.trimIndent() else ""
        span.define(action, listOf("Landroid/view/View;"), "V", """
            invoke-virtual {p0}, $spanType->$imageUrl()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $MEDIA_LINKS->original(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            $hold
            new-instance v1, $urlSpan
            invoke-direct {v1, v0}, $urlSpan-><init>(Ljava/lang/String;)V
            invoke-virtual {v1, p1}, $urlSpan->$action(Landroid/view/View;)V
            return-void
        """.trimIndent())
    }
}
