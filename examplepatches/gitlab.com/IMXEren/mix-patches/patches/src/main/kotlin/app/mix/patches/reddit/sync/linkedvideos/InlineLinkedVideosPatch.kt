/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.linkedvideos

import app.mix.patches.reddit.sync.linkedmedia.inlineMediaSpansPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.upstream.humzakh.fix.inlineimages.HtmlLinkNodeFingerprint
import app.mix.patches.reddit.sync.upstream.humzakh.fix.redditvideolink.redditVideoLinkPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val VIDEO = "Lapp/mix/extension/syncforreddit/media/video/RedditInlineVideo;"
private const val IMAGES = "Lapp/mix/extension/syncforreddit/media/inline/InlineLinkedImages;"

@Suppress("unused")
val inlineLinkedVideosPatch = patch(
    name = "Show linked videos inline",
    description = "Shows Reddit videos embedded in post text and comments inline.",
    default = true,
) {
    dependsOn(inlineMediaSpansPatch, redditVideoLinkPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val parser = mutableClassDefBy(classDefBy { definition ->
            definition.sourceFile == "PostParserHelper.java" && definition.methods.any { method ->
                method.parameterTypes.size == 8 && method.parameterTypes[2].toString() == "Lorg/json/JSONObject;"
            }
        }.type).methods.single { method ->
            method.parameterTypes.size == 8 && method.parameterTypes[2].toString() == "Lorg/json/JSONObject;"
        }
        parser.addInstructions(0, """
            invoke-static/range {p2 .. p2}, $VIDEO->expandPostEmbeds(Lorg/json/JSONObject;)V
        """.trimIndent())

        val htmlLink = HtmlLinkNodeFingerprint.method
        val nodeType = htmlLink.parameterTypes.first().toString()
        val optionsType = htmlLink.parameterTypes[1].toString()
        val node = classDefBy(nodeType)
        val length = node.methods.single { it.returnType == "I" && it.parameterTypes.isEmpty() }.name
        val addSpan = node.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/Object;", "I", "I", "I")
        }.name
        val sourceAt = htmlLink.instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "sync-settings"
        }
        check(sourceAt > 1)
        val textCall = htmlLink.instructions.drop(sourceAt).firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { reference ->
                reference.definingClass == nodeType && reference.returnType == "Ljava/lang/String;" &&
                    reference.parameterTypes.size == 1
            }
        }
        val childType = textCall.parameterTypes.single().toString()
        val pop = node.methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(childType)
        }.name
        val settingAt = htmlLink.instructions.drop(sourceAt).indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name == "inlineImagePreviews"
        } + sourceAt
        check(settingAt > sourceAt)
        val animated = (htmlLink.instructions[settingAt] as ReferenceInstruction).reference as FieldReference
        val enabled = htmlLink.instructions.subList(sourceAt, settingAt).asReversed().firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                it.definingClass == optionsType && it.type == "Z"
            }
        }
        val getter = (htmlLink.instructions[settingAt - 2] as ReferenceInstruction).reference as MethodReference
        check(getter.returnType == animated.definingClass)
        val getterRef = "${getter.definingClass}->${getter.name}()${getter.returnType}"
        val spanType = classDefBy { it.sourceFile == "InlineImageSpan.java" }.type
        val urlSpan = classDefBy { it.sourceFile == "CustomUrlSpan.java" && it.methods.any { method ->
            method.name == "onLongClick"
        } }.type
        val converter = mutableClassDefBy(htmlLink.definingClass)
        converter.define("appendRedditVideo", listOf(nodeType, "Ljava/lang/String;"), "V", """
            new-instance v0, $spanType
            const/4 v1, 0x0
            invoke-direct {v0, p1, v1}, $spanType-><init>(Ljava/lang/String;Ljava/lang/Integer;)V
            invoke-static {v0, p1}, $VIDEO->mark(Ljava/lang/Object;Ljava/lang/String;)V
            new-instance v2, $urlSpan
            invoke-direct {v2, p1}, $urlSpan-><init>(Ljava/lang/String;)V
            const/4 v3, 0x2
            new-array v3, v3, [Ljava/lang/Object;
            const/4 v4, 0x0
            aput-object v0, v3, v4
            const/4 v4, 0x1
            aput-object v2, v3, v4
            invoke-static {p0, v3}, $IMAGES->deferMedia(Ljava/lang/Object;[Ljava/lang/Object;)V
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        // A linked video follows its block like a linked image, so the sentence and its formatting stay whole.
        converter.define("deferRedditVideo", listOf(nodeType, "Ljava/lang/String;", "Ljava/lang/String;",
            "Ljava/lang/String;"), "V", """
            new-instance v0, $spanType
            const/4 v1, 0x0
            invoke-direct {v0, p1, v1}, $spanType-><init>(Ljava/lang/String;Ljava/lang/Integer;)V
            invoke-static {v0, p1}, $VIDEO->mark(Ljava/lang/Object;Ljava/lang/String;)V
            new-instance v2, $urlSpan
            invoke-direct {v2, p1}, $urlSpan-><init>(Ljava/lang/String;)V
            const/4 v3, 0x2
            new-array v3, v3, [Ljava/lang/Object;
            const/4 v4, 0x0
            aput-object v0, v3, v4
            const/4 v4, 0x1
            aput-object v2, v3, v4
            invoke-static {p0, v3, p2, p3}, $IMAGES->deferImage(Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        val append = "${converter.type}->appendRedditVideo(${nodeType}Ljava/lang/String;)V"
        val defer = "${converter.type}->deferRedditVideo(${nodeType}Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V"
        val imageCall = htmlLink.instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.name == "imageUrl" && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z")
            } == true
        }
        val linkAt = if (imageCall >= 5) imageCall - 5 else sourceAt
        check(linkAt >= 0 && (imageCall < 0 ||
            ((htmlLink.instructions[linkAt] as? ReferenceInstruction)?.reference
                as? FieldReference)?.name == enabled.name))
        htmlLink.addInstructions(linkAt, """
            iget-boolean t5, p1, ${enabled.definingClass}->${enabled.name}:Z
            if-eqz t5, :native_reddit_link
            invoke-static {}, $getterRef
            move-result-object t5
            iget-boolean t5, t5, ${animated.definingClass}->${animated.name}:Z
            if-eqz t5, :native_reddit_link
            invoke-static {v2}, $VIDEO->playlist(Ljava/lang/String;)Ljava/lang/String;
            move-result-object t5
            if-eqz t5, :native_reddit_link
            invoke-virtual {p0, v0}, $nodeType->$pop($childType)V
            invoke-virtual {p0}, $nodeType->$length()I
            move-result t3
            invoke-virtual {v3}, Ljava/lang/String;->length()I
            move-result t2
            sub-int t2, t3, t2
            new-instance t1, $urlSpan
            invoke-direct {t1, v2}, $urlSpan-><init>(Ljava/lang/String;)V
            const/16 t4, 0x21
            invoke-virtual {p0, t1, t2, t3, t4}, $nodeType->$addSpan(Ljava/lang/Object;III)V
            move-object/from16 t0, p0
            move-object t1, t5
            move-object t2, v3
            move-object t3, v2
            invoke-static/range {t0 .. t3}, $defer
            return-void
        """.trimIndent(), ExternalLabel("native_reddit_link", htmlLink.getInstruction(linkAt)))

        val htmlImage = converter.methods.single { method ->
            method.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "giphy%7C"
            }
        }
        val imageAt = htmlImage.instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Lorg/xml/sax/Attributes;" && reference.name == "getValue"
            } == true
        }
        check(imageAt >= 0)
        htmlImage.addInstructions(imageAt + 2, """
            invoke-static {p1}, $VIDEO->playlist(Ljava/lang/String;)Ljava/lang/String;
            move-result-object t0
            if-eqz t0, :native_reddit_image
            move-object/from16 t1, p0
            move-object t2, t0
            invoke-static/range {t1 .. t2}, $append
            return-void
        """.trimIndent(), ExternalLabel("native_reddit_image", htmlImage.getInstruction(imageAt + 2)))

        val click = mutableClassDefBy(urlSpan).methods.single { method ->
            method.name == "onClick" && method.parameterTypes.map(CharSequence::toString) ==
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
        val videoClass = mutableClassDefBy(VIDEO)
        videoClass.methods.single { method ->
            method.name == "open" && method.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/View;", "Ljava/lang/String;")
        }.addInstructions(0, """
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object t0
            invoke-static {t0, p1}, $linkRef
            return-void
        """.trimIndent())

        val holdMatches = mutableClassDefBy(urlSpan).methods.filter { it.name == "onLongClick" }
        check(holdMatches.size == 1) { "Native URL span hold candidates: ${holdMatches.size}" }
        val nativeHold = holdMatches.single()
        val modelMatches = nativeHold.instructions.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? MethodReference
        }.filter { it.name == "F" && it.parameterTypes.map(CharSequence::toString) ==
            listOf("Ljava/lang/String;") && it.returnType.startsWith("Lxa/") }
            .distinctBy { "${it.definingClass}->${it.name}(${it.parameterTypes})${it.returnType}" }
        check(modelMatches.size == 1) { "Native peek model candidates: ${modelMatches.size}" }
        val peekModel = modelMatches.single()
        val peekMatches = nativeHold.instructions.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? MethodReference
        }.filter { it.definingClass.endsWith("/ImagePeekDialogFragment;") &&
            it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/content/Context;", peekModel.returnType) && it.returnType == "V" }
            .distinctBy { "${it.definingClass}->${it.name}(${it.parameterTypes})${it.returnType}" }
        check(peekMatches.size == 1) { "Native peek candidates: ${peekMatches.size}" }
        val nativePeek = peekMatches.single()
        videoClass.methods.single { it.name == "peek" &&
            it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/View;", "Ljava/lang/String;") }.addInstructions(0, """
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object t0
            invoke-static {p1}, ${peekModel.definingClass}->${peekModel.name}(Ljava/lang/String;)${peekModel.returnType}
            move-result-object t1
            invoke-static {t0, t1}, ${nativePeek.definingClass}->${nativePeek.name}(Landroid/content/Context;${peekModel.returnType})V
            return-void
        """.trimIndent())

        val peekCallback = mutableClassDefBy(classDefBy { candidate ->
            candidate.sourceFile == "ImagePeekDialogFragment.java" && candidate.methods.any { method ->
                method.name == "onGlobalLayout" && method.instructions.any { instruction ->
                    ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                        ?.string == "Opening reddit video: "
                }
            }
        }.type)
        val peekLayout = peekCallback.methods.single { it.name == "onGlobalLayout" }
        val rewriteAt = peekLayout.instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass.startsWith("Ly7/") && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/lang/String;") && it.returnType == "Ljava/lang/String;"
            } == true
        }
        check(rewriteAt > 0) { "Native Reddit peek playlist rewrite missing" }
        val fragment = peekCallback.fields.single { it.type == nativePeek.definingClass }
        val sourceField = peekLayout.instructions.drop(rewriteAt).firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                instruction.opcode == com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT &&
                    it.definingClass == nativePeek.definingClass && it.type == "Ljava/lang/String;"
            }
        }
        val renderSource = peekLayout.instructions.drop(rewriteAt).firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                it.definingClass == nativePeek.definingClass && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
        }
        peekLayout.addInstructions(rewriteAt, """
            invoke-static {v0}, $VIDEO->peekPlaylist(Ljava/lang/String;)Ljava/lang/String;
            move-result-object t0
            if-eqz t0, :native_peek_playlist
            iget-object t1, p0, ${peekCallback.type}->${fragment.name}:${fragment.type}
            iput-object t0, t1, ${sourceField.definingClass}->${sourceField.name}:${sourceField.type}
            invoke-virtual {t1, t0}, ${renderSource.definingClass}->${renderSource.name}(Ljava/lang/String;)V
            return-void
        """.trimIndent(), ExternalLabel("native_peek_playlist", peekLayout.getInstruction(rewriteAt)))

        val native = mutableClassDefBy(classDefBy { candidate ->
            candidate.sourceFile == "SimpleExoPlayerTextureView.java" && candidate.methods.any {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/lang/String;", "Z", "Z")
            }
        }.type)
        val nativeType = native.type
        val controlInit = native.methods.single { method ->
            method.instructions.count { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                    ?.name == "setOnClickListener"
            } == 3
        }
        val controlListeners = controlInit.instructions.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? TypeReference)
                ?.takeIf { instruction.opcode == Opcode.NEW_INSTANCE }?.type
        }.filter { type ->
            type.substringBeforeLast('/') == nativeType.substringBeforeLast('/') &&
                classDefBy(type).interfaces.any { it.toString() == "Landroid/view/View\$OnClickListener;" }
        }.distinct()
        check(controlListeners.size == 3) { "Native inline video control listeners missing" }
        for (type in controlListeners) {
            mutableClassDefBy(type).methods.single {
                it.name == "onClick" && it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/view/View;")
            }.addInstructions(0, "invoke-static {p1}, $VIDEO->nativeControlClick(Landroid/view/View;)V")
        }
        val nativePlay = native.methods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Z", "Z")
        } ?: error("Native feed video source method missing: $nativeType")
        val nativeRelease = native.methods.singleOrNull { method ->
            method.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/google/android/exoplayer2/Player;" && it.name == "release"
                } == true
            }
        } ?: error("Native feed video release method missing: $nativeType")
        val playerField = native.fields.singleOrNull {
            it.type == "Lcom/google/android/exoplayer2/ExoPlayer;"
        } ?: error("Native feed video player field missing: $nativeType")
        native.define("pauseLinked", emptyList(), "V", """
            iget-object v0, p0, $nativeType->${playerField.name}:${playerField.type}
            const/4 v1, 0x0
            invoke-interface {v0, v1}, Lcom/google/android/exoplayer2/Player;->setPlayWhenReady(Z)V
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value)
        native.define("resumeLinked", emptyList(), "V", """
            iget-object v0, p0, $nativeType->${playerField.name}:${playerField.type}
            const/4 v1, 0x1
            invoke-interface {v0, v1}, Lcom/google/android/exoplayer2/Player;->setPlayWhenReady(Z)V
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value)
        fun bridge(name: String, types: List<String>, code: String) {
            videoClass.methods.singleOrNull {
                it.name == name && it.parameterTypes.map(CharSequence::toString) == types
            }?.addInstructions(0, code.trimIndent()) ?: error("Native feed video bridge missing: $name")
        }
        bridge("createNative", listOf("Landroid/content/Context;"), """
            new-instance t0, $nativeType
            invoke-direct {t0, p0}, $nativeType-><init>(Landroid/content/Context;)V
            return-object t0
        """)
        bridge("playNative", listOf("Landroid/view/View;", "Ljava/lang/String;"), """
            check-cast p0, $nativeType
            const/4 t0, 0x1
            invoke-virtual {p0, p1, t0, t0}, $nativeType->${nativePlay.name}(Ljava/lang/String;ZZ)V
            return-void
        """)
        bridge("pauseNative", listOf("Landroid/view/View;"), """
            check-cast p0, $nativeType
            invoke-virtual {p0}, $nativeType->pauseLinked()V
            return-void
        """)
        bridge("resumeNative", listOf("Landroid/view/View;"), """
            check-cast p0, $nativeType
            invoke-virtual {p0}, $nativeType->resumeLinked()V
            return-void
        """)
        bridge("releaseNative", listOf("Landroid/view/View;"), """
            check-cast p0, $nativeType
            invoke-virtual {p0}, $nativeType->${nativeRelease.name}()V
            return-void
        """)

        val listener = mutableClassDefBy(classDefBy { candidate ->
            candidate.sourceFile == "SimpleExoPlayerTextureView.java" &&
                candidate.interfaces.any { it.toString() == "Lcom/google/android/exoplayer2/Player\$Listener;" } &&
                candidate.fields.any { it.type == nativeType } &&
                candidate.methods.any { it.name == "onRenderedFirstFrame" }
        }.type)
        val owner = listener.fields.single { it.type == nativeType }
        listener.methods.single { it.name == "onVideoSizeChanged" && it.parameterTypes.size == 1 }
            .addInstructions(0, """
                iget-object t0, p0, ${listener.type}->${owner.name}:${owner.type}
                invoke-static {t0, p1}, $VIDEO->videoSize(Landroid/view/View;Ljava/lang/Object;)V
            """.trimIndent())
        listener.methods.single { it.name == "onRenderedFirstFrame" && it.parameterTypes.isEmpty() }.apply {
            val fade = instructions.indexOfFirst { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/view/ViewPropertyAnimator;" && it.name == "alpha"
                } == true
            }
            check(fade > 0 && fade + 1 < instructions.size) { "Native first-frame fade missing" }
            addInstructions(0, """
                iget-object t0, p0, ${listener.type}->${owner.name}:${owner.type}
                invoke-static {t0}, $VIDEO->frameReady(Landroid/view/View;)Z
                move-result t0
                if-eqz t0, :native_fade
                goto :after_fade
            """.trimIndent(),
                ExternalLabel("native_fade", getInstruction(0)),
                ExternalLabel("after_fade", getInstruction(fade + 1)))
        }
    }
}
