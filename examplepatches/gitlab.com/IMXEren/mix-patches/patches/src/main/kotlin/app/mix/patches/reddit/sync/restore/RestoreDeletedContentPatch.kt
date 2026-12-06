/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.restore

import app.mix.patches.reddit.sync.cosmetics.removalIndicatorPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.GlideClientFingerprint
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/restore/DeletedContentInterceptor;"
private const val VIDEO_PREFIX = "https://images.syncforreddit.com/mix-video/"

private const val MEDIA_FALLBACK = "Lapp/mix/extension/syncforreddit/restore/MediaFallbackInterceptor;"

@Suppress("unused")
val restoreDeletedContentPatch = patch(
    name = "Restore deleted content",
    description = "Restores removed posts, comments and banned-subreddit listings from Arctic Shift, with Wayback fallback for unavailable media.",
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(removalIndicatorPatch, undeleteFilter)

    execute {
        installArchiveClients()
        hookVideoPlayback()
        hookCardPreview()
        hookImageIntent()
        hookMediaSource()
    }
}

/** Installs on both Volley and Glide clients; the player's client is wired separately below. */
private fun installArchiveClients() {
    installOkHttpInterceptor(INTERCEPTOR)
    // Sync's image loader only needs media restored, and stills where its links name videos.
    installOkHttpInterceptor(MEDIA_FALLBACK, GlideClientFingerprint.method)
}

/** Avoids Sync's native player shortcut for archive-proxied videos. */
private fun hookVideoPlayback() {
    VideoViewFingerprint.method.apply {
        val postType = parameterTypes.first().toString()
        val getterIndex = indexOfFirstInstructionOrThrow {
            val reference = getReference<MethodReference>()
            reference?.definingClass == postType && reference.returnType == "Ljava/lang/String;" &&
                    reference.parameterTypes.isEmpty()
        }
        check(getInstruction(getterIndex + 1).opcode == Opcode.MOVE_RESULT_OBJECT)
        val playIndex = indexOfFirstInstructionOrThrow {
            val reference = getReference<MethodReference>()
            reference?.definingClass == definingClass &&
                    reference.returnType == "V" &&
                    reference.parameterTypes.map { it.toString() } ==
                    listOf("Ljava/lang/String;", "Z", "Z")
        }
        addInstructions(
            getterIndex + 2,
            """
                const-string t0, "$VIDEO_PREFIX"
                invoke-virtual {v0, t0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result t0
                if-nez t0, :play
            """,
            ExternalLabel("play", getInstruction(playIndex)),
        )
    }
}

/** Rewrites unavailable preview URLs and keeps full-height archive cards. */
private fun hookCardPreview() {
    CardPreviewFingerprint.method.apply {
        val instructions = implementation!!.instructions.toList()
        val postGetters = instructions.mapNotNull { it.getReference<MethodReference>() }
                .filter { it.parameterTypes.isEmpty() &&
                        runCatching { classDefBy(it.definingClass).sourceFile }.getOrNull() == "Post.java" }
        val stringGetters = postGetters.filter { it.returnType == "Ljava/lang/String;" }
        check(stringGetters.size == 2)
        val heightIndex = instructions.indices.firstOrNull { index ->
            val reference = instructions[index].getReference<MethodReference>()
            reference?.definingClass == definingClass && reference.returnType == "Z" &&
                    index + 2 < instructions.size &&
                    instructions[index + 1].opcode == Opcode.MOVE_RESULT &&
                    instructions[index + 2].opcode == Opcode.XOR_INT_2ADDR
        } ?: error("Missing card preview height decision")
        val postField = instructions.mapNotNull { it.getReference<FieldReference>() }
                .distinctBy { it.toString() }.single {
                    it.definingClass == definingClass && it.type == stringGetters.first().definingClass
                }
        val commentField = instructions.mapNotNull { it.getReference<FieldReference>() }
                .distinctBy { it.toString() }.single {
                    it.definingClass == definingClass && it.type == "Z"
                }
        val ratioIndex = instructions.indexOfFirst { it.opcode == Opcode.DIV_FLOAT_2ADDR }
        check(ratioIndex > 0)
        val widthGetter = instructions.subList(0, ratioIndex).mapNotNull {
            it.getReference<MethodReference>()
        }.last {
            it.definingClass == postField.type && it.returnType == "I" && it.parameterTypes.isEmpty()
        }
        val previewIndex = instructions.indexOfLast {
            it.getReference<MethodReference>() == stringGetters.last()
        }
        check(getInstruction(previewIndex + 1).opcode == Opcode.MOVE_RESULT_OBJECT)
        val postRegister = (getInstruction(previewIndex) as FiveRegisterInstruction).registerC
        val previewRegister = (getInstruction(previewIndex + 1) as OneRegisterInstruction).registerA
        addInstructions(
            previewIndex + 2,
            """
                invoke-virtual {v$postRegister}, ${stringGetters.first()}
                move-result-object v$postRegister
                invoke-static {v$postRegister, v$previewRegister}, $MEDIA_FALLBACK->cardUrl(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$previewRegister
            """,
        )
        val bindIndex = implementation!!.instructions.size - 1
        check(getInstruction(bindIndex).opcode == Opcode.RETURN_VOID)
        addInstructions(bindIndex, """
            iget-object t0, p0, ${postField.definingClass}->${postField.name}:${postField.type}
            invoke-virtual {t0}, ${stringGetters.first()}
            move-result-object t0
            invoke-static {p0, t0}, Lapp/mix/extension/syncforreddit/restore/ArchiveMedia;->bind(Landroid/view/View;Ljava/lang/String;)V
            iget-object t0, p0, ${postField.definingClass}->${postField.name}:${postField.type}
            invoke-virtual {t0}, ${stringGetters.last()}
            move-result-object t0
            invoke-static {p0, t0}, Lapp/mix/extension/syncforreddit/restore/ArchiveMedia;->preview(Landroid/view/View;Ljava/lang/String;)V
        """)
        addInstructions(heightIndex + 2, """
            iget-object t0, p0, ${postField.definingClass}->${postField.name}:${postField.type}
            invoke-virtual {t0}, ${stringGetters.first()}
            move-result-object t0
            iget-boolean t1, p0, ${commentField.definingClass}->${commentField.name}:Z
            iget-object t2, p0, ${postField.definingClass}->${postField.name}:${postField.type}
            invoke-virtual {t2}, $widthGetter
            move-result t2
            invoke-static {t0, v0, t1, t2}, $MEDIA_FALLBACK->fullHeightForCard(Ljava/lang/String;ZZI)Z
            move-result v0
        """)
    }
}

private fun hookImageIntent() {
    ImageIntentFingerprint.method.apply {
        val end = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        addInstructions(end, """
            move-object/from16 t0, p0
            invoke-static {t0}, $MEDIA_FALLBACK->dropUnavailablePreview(Landroid/content/Intent;)V
        """)
    }
}

/** Installs the interceptor on ExoPlayer's independent OkHttp client. */
private fun hookMediaSource() {
    MediaSourceFingerprint.method.apply {
        val instructions = implementation!!.instructions.toList()
        val factoryIndex = instructions.indexOfLast {
            it.getReference<MethodReference>()?.definingClass ==
                    "Lcom/google/android/exoplayer2/source/ProgressiveMediaSource${'$'}Factory;" &&
                    it.getReference<MethodReference>()?.name == "<init>"
        }
        val defaultIndex = (0 until factoryIndex).last {
            instructions[it].getReference<MethodReference>()?.returnType ==
                    "Lcom/google/android/exoplayer2/upstream/DataSource${'$'}Factory;"
        }
        val singletonIndex = defaultIndex - 2
        val singleton = instructions[singletonIndex].getReference<MethodReference>()!!
        val factory = instructions.mapNotNull { it.getReference<MethodReference>() }
                .single { it.definingClass == singleton.returnType &&
                        it.returnType == "Lcom/google/android/exoplayer2/ext/okhttp/OkHttpDataSource${'$'}Factory;" }
        val clientCall = classDefBy(singleton.returnType).methods.single { it.name == "<init>" }
                .implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }
                .single { it.returnType == "Lokhttp3/OkHttpClient;" }
        val clientClass = classDefBy(clientCall.definingClass)
        val clientGetter = clientClass.methods.single { it.name == clientCall.name &&
                it.parameterTypes == clientCall.parameterTypes && it.returnType == clientCall.returnType }
        val clientField = clientGetter.implementation!!.instructions.mapNotNull {
            if (it.opcode == Opcode.SGET_OBJECT) it.getReference<FieldReference>() else null
        }.single()
        val clientBuilder = mutableClassDefBy(clientClass).methods.single { method ->
            method.implementation?.instructions?.any {
                it.opcode == Opcode.SPUT_OBJECT && it.getReference<FieldReference>() == clientField
            } == true
        }
        val builderIndex = clientBuilder.indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.toString() ==
                    "Lokhttp3/OkHttpClient${'$'}Builder;-><init>()V"
        }
        val builderRegister = (clientBuilder.getInstruction(builderIndex) as FiveRegisterInstruction).registerC
        clientBuilder.addInstructions(builderIndex + 1,
            "invoke-static {v$builderRegister}, $INTERCEPTOR->install(Lokhttp3/OkHttpClient${'$'}Builder;)Lokhttp3/OkHttpClient${'$'}Builder;")
        check(singleton.parameterTypes.isEmpty())
        addInstructions(
            singletonIndex,
            """
                const-string t0, "$VIDEO_PREFIX"
                invoke-virtual {p0, t0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :default
                invoke-static {}, $singleton
                move-result-object t0
                invoke-virtual {t0}, $factory
                move-result-object v1
                goto :factory
            """,
            ExternalLabel("default", getInstruction(singletonIndex)),
            ExternalLabel("factory", getInstruction(factoryIndex)),
        )
    }
}
