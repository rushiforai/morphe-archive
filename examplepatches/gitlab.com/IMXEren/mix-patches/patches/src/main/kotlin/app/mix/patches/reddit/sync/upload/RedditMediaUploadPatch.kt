/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.upload

import app.mix.patches.reddit.sync.api.spoofClientPatch
import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.fixes.fixCommentSubmissionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.shared.PostParserFingerprint
import app.mix.patches.reddit.sync.web.webSessionFallbackPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val GALLERY_LINKS = "Lapp/mix/extension/syncforreddit/upload/GalleryLinks;"
private const val UPLOADS = "Lapp/mix/extension/syncforreddit/upload/MediaUploads;"
private const val SUBMISSIONS = "Lapp/mix/extension/syncforreddit/upload/MediaSubmissions;"
private const val VIDEO_COMMENTS = "Lapp/mix/extension/syncforreddit/upload/VideoComments;"
private const val MAP = "Ljava/util/Map;"
private const val BASIC_NETWORK = "Lcom/android/volley/toolbox/BasicNetwork;"
private const val EDIT_FRAGMENT = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/EditFragment;"
private const val EDITOR_VIEW = "Lcom/laurencedawson/reddit_sync/ui/views/editor/EditorView;"

@Suppress("unused")
val redditMediaUploadPatch = patch(
    name = "Use Reddit media uploads",
    description = "Uploads images, galleries and videos to Reddit instead of the anonymous Imgur upload. " +
            "Video comments need a web session.",
) {
    compatibleWith(COMPATIBILITY_SYNC)
    // Video comments are finished through the web session that patch maintains.
    dependsOn(sharedExtensionPatch, spoofClientPatch, webSessionFallbackPatch, fixCommentSubmissionPatch)

    execute {
        UploadManagerFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p3}, $UPLOADS->upload(Landroid/content/Context;Landroid/net/Uri;$LISTENER$ERROR_LISTENER)V
                return-void
            """.trimIndent(),
        )
        installPicker()
        installSubmit()
        installVideoComments()
        installPostEditImageButton()
        installGalleryLinks()
        listOf(CommentRequestFingerprint, EditPostRequestFingerprint).forEach {
            val constructor = it.method
            constructor.passParamsAtReturn("$SUBMISSIONS->prepareText($MAP)V")
            val params = constructor.paramsField()
            mutableClassDefBy(constructor.definingClass).methods.single { method ->
                method.name == "parseNetworkResponse" && method.parameterTypes == listOf(NETWORK_RESPONSE)
            }.addInstructions(
                0,
                """
                    move-object/from16 t0, p0
                    iget-object t0, t0, $params
                    move-object/from16 t1, p1
                    invoke-static {t0, t1}, $SUBMISSIONS->textResponse($MAP$NETWORK_RESPONSE)$NETWORK_RESPONSE
                    move-result-object t0
                    move-object/from16 p1, t0
                """.trimIndent(),
            )
        }
    }
}

/** A tapped link to a gallery image opens that post's gallery at the image. */
private fun installGalleryLinks() {
    GalleryRequestFingerprint.method.apply {
        val cache = indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.name == "setShouldCache"
        }
        check(getInstruction(cache - 1).opcode == Opcode.CONST_4)
        replaceInstruction(
            cache - 1,
            "invoke-static/range {p0 .. p1}, $GALLERY_LINKS->cache(Lcom/android/volley/Request;Ljava/lang/String;)Z",
        )
        addInstructions(cache, "move-result p1")
    }
    PostParserFingerprint.method.apply {
        val add = indexOfFirstInstructionReversedOrThrow {
            getReference<MethodReference>()?.let {
                it.definingClass == "Ljava/util/ArrayList;" && it.name == "add"
            } == true
        }
        val values = getInstruction<FiveRegisterInstruction>(add).registerD
        addInstructions(
            add,
            """
                invoke-static {p2, v$values}, $GALLERY_LINKS->postValues(Lorg/json/JSONObject;Landroid/content/ContentValues;)V
            """.trimIndent(),
        )
    }
    GalleryResponseFingerprint.method.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $GALLERY_LINKS->gallery(Lcom/android/volley/Request;$NETWORK_RESPONSE)$NETWORK_RESPONSE
            move-result-object p1
        """.trimIndent(),
    )
}

/** Post edits can't add media to a submitted gallery, so their image button explains the limit. */
private fun installPostEditImageButton() {
    val editRequest = classDefBy { it.sourceFile == "OAuthEditPostRequest.java" }.type
    val fragment = mutableClassDefBy(EDIT_FRAGMENT)
    // The post-edit save creates the edit request from the post being edited.
    val save = fragment.methods.single { method ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == editRequest
        } == true
    }
    val init = save.indexOfFirstInstructionOrThrow {
        getReference<MethodReference>()?.let { it.definingClass == editRequest && it.name == "<init>" } == true
    }
    val post = save.getInstruction<ReferenceInstruction>(init - 3).reference as FieldReference
    val editorField = fragment.fields.single { it.type == EDITOR_VIEW }

    // The post-edit setup fills the editor with that post's text.
    fragment.methods.filter { method ->
        method != save && method.implementation?.instructions?.let { instructions ->
            instructions.any { it.getReference<FieldReference>() == post } && instructions.any {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<MethodReference>()?.let { call ->
                    call.definingClass == EDITOR_VIEW && call.parameterTypes == listOf("Ljava/lang/String;")
                        && call.returnType == "V"
                } == true
            }
        } == true
    }.minBy { it.implementation!!.instructions.count() }.apply {
        addInstructions(
            indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
            """
                iget-object t0, p0, $EDIT_FRAGMENT->${editorField.name}:$EDITOR_VIEW
                invoke-static {t0}, $UPLOADS->editingPost(Landroid/view/View;)V
            """.trimIndent(),
        )
    }

    // The method applying every formatting button's visibility from Sync's settings.
    mutableClassDefBy(EDITOR_VIEW).methods.single { method ->
        method.implementation?.instructions?.let { instructions ->
            instructions.any { it.getReference<FieldReference>()?.name == "formattingButtonImage" } &&
                instructions.any { it.getReference<MethodReference>()?.name == "setVisibility" }
        } == true
    }.apply {
        addInstructions(
            indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
            "invoke-static {p0}, $UPLOADS->editorButtons(Landroid/view/View;)V",
        )
    }
}

private fun installVideoComments() {
    installOkHttpInterceptor(VIDEO_COMMENTS)
}

private fun installPicker() {
    EditorPickerFingerprint.method.apply {
        val start = indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.name == "startActivityForResult"
        }
        val intent = getInstruction<FiveRegisterInstruction>(start).registerD
        addInstructions(start, "invoke-static {v$intent}, $UPLOADS->editorPicker(Landroid/content/Intent;)V")
    }
    // The comment editor's thread and whether it edits an existing comment decide video eligibility.
    val subredditGetter = classDefBy { it.sourceFile == "AutoValue_Post.java" }.methods.single {
        it.returnType == "Landroid/content/ContentValues;" && it.parameters.isEmpty()
    }.implementation!!.instructions.toList().let { instructions ->
        val key = instructions.indexOfFirst { it.getReference<StringReference>()?.string == "subreddit" }
        (key downTo 0).firstNotNullOf { index ->
            instructions[index].getReference<MethodReference>()
                ?.takeIf { it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }
        }.name
    }
    mutableClassDefBy(EDIT_FRAGMENT).apply {
        val post = fields.single { field ->
            methods.any { method ->
                method.implementation?.instructions?.toList()?.let { instructions ->
                    val key = instructions.indexOfFirst { it.getReference<StringReference>()?.string == "post_parent" }
                    key >= 0 && instructions.drop(key).firstNotNullOfOrNull {
                        it.takeIf { it.opcode == Opcode.IPUT_OBJECT }?.getReference<FieldReference>()
                    }?.name == field.name
                } == true
            }
        }
        val editing = fields.single { it.type == "Z" }
        // The view setup ends by recording whether the editor edits an existing comment.
        methods.single { method ->
            method.returnType == "Landroid/view/View;" && method.implementation?.instructions?.any {
                it.opcode == Opcode.IPUT_BOOLEAN && it.getReference<FieldReference>()?.name == editing.name
            } == true
        }.apply {
            addInstructions(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT),
                """
                    iget-object t1, p0, $EDIT_FRAGMENT->${post.name}:${post.type}
                    iget-boolean t2, p0, $EDIT_FRAGMENT->${editing.name}:Z
                    const-string t0, "$subredditGetter"
                    invoke-static {p1, t1, t2, t0}, $UPLOADS->composing(Landroid/view/View;Ljava/lang/Object;ZLjava/lang/String;)V
                """.trimIndent(),
            )
        }
    }
    EditorTitleFingerprint.method.apply {
        val index = indexOfFirstInstructionOrThrow {
            getReference<StringReference>()?.string == EDITOR_TITLE
        }
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(index, "const-string v$register, \"Upload single media\"")
    }
    // Sync only shows the message of its own Imgur error type; every upload error now carries one.
    EditorUploadErrorFingerprint.method.apply {
        val index = indexOfFirstInstructionOrThrow(Opcode.INSTANCE_OF)
        val check = getInstruction<TwoRegisterInstruction>(index)
        replaceInstruction(
            index,
            "instance-of v${check.registerA}, v${check.registerB}, Lcom/android/volley/VolleyError;",
        )
    }
    SubmitPickerFingerprint.method.apply {
        val start = indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.name == "startActivityForResult"
        }
        addInstructions(start, "invoke-static/range {p1 .. p1}, $UPLOADS->submitPicker(Landroid/content/Intent;)V")
    }
    SubmitResultFingerprint.method.addInstructions(
        0,
        "invoke-static/range {p1 .. p3}, $UPLOADS->picked(IILandroid/content/Intent;)V",
    )
    SubmitUploadErrorFingerprint.method.apply {
        val index = indexOfFirstInstructionOrThrow {
            getReference<StringReference>()?.string == "Failed to upload image"
        }
        val register = getInstruction<OneRegisterInstruction>(index).registerA
        replaceInstruction(index, "const-string v$register, \"Failed to upload media\"")
    }
}

private fun installSubmit() {
    val constructor = SubmitRequestFingerprint.method
    val params = constructor.paramsField()
    constructor.passParamsAtReturn("$SUBMISSIONS->prepareSubmit($MAP)V")

    mutableClassDefBy(constructor.definingClass).apply {
        define(
            "getUrl", emptyList(), "Ljava/lang/String;",
            """
                invoke-super {p0}, $superclass->getUrl()Ljava/lang/String;
                move-result-object v0
                iget-object v1, p0, $params
                invoke-static {v0, v1}, $SUBMISSIONS->submitUrl(Ljava/lang/String;$MAP)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        define(
            "getBody", emptyList(), "[B",
            """
                iget-object v0, p0, $params
                invoke-static {v0}, $SUBMISSIONS->submitBody($MAP)[B
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        define(
            "getBodyContentType", emptyList(), "Ljava/lang/String;",
            """
                iget-object v0, p0, $params
                invoke-static {v0}, $SUBMISSIONS->submitContentType($MAP)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }

    mutableClassDefBy(BASIC_NETWORK).methods.first { it.name == "createOkHttp3RequestBody" }.apply {
        addInstructions(
            0,
            """
                invoke-static {p0}, $SUBMISSIONS->requestBody(Lcom/android/volley/Request;)Lokhttp3/RequestBody;
                move-result-object t0
                if-eqz t0, :form
                return-object t0
            """.trimIndent(),
            ExternalLabel("form", getInstruction(0)),
        )
    }

    SubmitResponseFingerprint.method.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $SUBMISSIONS->submitResponse(Lcom/android/volley/Request;$NETWORK_RESPONSE)$NETWORK_RESPONSE
            move-result-object p1
        """.trimIndent(),
    )
}

/** The Volley form map every Sync request fills in its constructor. */
private fun MutableMethod.paramsField() = implementation!!.instructions.firstNotNullOf {
    it.getReference<FieldReference>()?.takeIf { field -> field.type == MAP }
}.let { "${it.definingClass}->${it.name}:${it.type}" }

private fun MutableMethod.passParamsAtReturn(target: String) {
    val field = paramsField()
    addInstructions(
        indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
        """
            move-object/from16 t0, p0
            iget-object t0, t0, $field
            invoke-static {t0}, $target
        """.trimIndent(),
    )
}
