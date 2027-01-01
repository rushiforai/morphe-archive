/*
 * Copyright 2026 IMXEren, wchill.
 * https://gitlab.com/IMXEren/mix-patches
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.restore

import app.mix.patches.reddit.sync.cosmetics.removalIndicatorPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.captureOkHttpClient
import app.mix.patches.reddit.sync.shared.GlideClientFingerprint
import app.mix.patches.reddit.sync.shared.PostsRequestConstructorFingerprint
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.shared.themePatch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val LAZY_THREAD = "Lapp/mix/extension/syncforreddit/restore/LazyThreadRestore;"
private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/restore/DeletedContentInterceptor;"
private const val VIDEO_PREFIX = "https://images.syncforreddit.com/mix-video/"
private const val RESTORED_AVATARS = "Lapp/mix/extension/syncforreddit/restore/RestoredAvatars;"
private const val COMMENT_HOLDER = "Lcom/laurencedawson/reddit_sync/ui/viewholders/comments/CommentHolder;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"

private const val MEDIA_FALLBACK = "Lapp/mix/extension/syncforreddit/restore/MediaFallbackInterceptor;"

@Suppress("unused")
val restoreDeletedContentPatch = patch(
    name = "Restore deleted content",
    description = "Restores removed posts, comments and banned-subreddit listings from Arctic Shift, with Wayback fallback for unavailable media.",
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(removalIndicatorPatch, undeleteFilter, themePatch)

    execute {
        installArchiveClients()
        hookLazyFeedRestore()
        hookLazyThreadRestore()
        hookRestoredAvatars()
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

    captureOkHttpClient(RESTORED_AVATARS)
}


private fun hookLazyThreadRestore() {
    val context = "Landroid/content/Context;"
    val string = "Ljava/lang/String;"
    val uri = "Landroid/net/Uri;"
    val method = CommentsResponseFingerprint.method
    val code = method.implementation!!.instructions.toList()
    val nativeParser = code.mapNotNull { it.getReference<MethodReference>() }.single {
        it.parameterTypes == listOf(context, string, "I") && it.returnType == "Ljava/util/ArrayList;"
    }
    val provider = code.first { it.getReference<MethodReference>()?.name == "bulkInsert" }.let {
        code[code.indexOf(it) - 1].getReference<FieldReference>()!!.definingClass
    }
    val initializer = classDefBy(provider).methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
    val restoreUri = initializer.dropWhile {
        it.getReference<StringReference>()?.string?.endsWith("/restore_removed") != true
    }.first { it.opcode == Opcode.SPUT_OBJECT }.getReference<FieldReference>()!!
    val bridge = mutableClassDefBy(LAZY_THREAD)
    val access = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
    bridge.define("contentUri", emptyList(), uri, "sget-object v0, $restoreUri\nreturn-object v0", access)
    bridge.define("parseNative", listOf(context, string), "Ljava/util/List;", """
        const/4 v0, 0x1
        invoke-static {p0, p1, v0}, $nativeParser
        move-result-object v0
        return-object v0
    """.trimIndent(), access)
    val network = "Lcom/android/volley/NetworkResponse;"
    bridge.define("replay", listOf("Ljava/lang/Object;", network), "V", """
        check-cast p0, ${method.definingClass}
        invoke-virtual {p0, p1}, ${method.definingClass}->${method.name}($network)Lcom/android/volley/Response;
        return-void
    """.trimIndent(), access)
    listOf(CommentsResponseFingerprint to 0, MoreCommentsResponseFingerprint to 1).forEach { (fingerprint, more) ->
        fingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val notifyAt = instructions.indexOfFirst { it.getReference<MethodReference>()?.name == "notifyChange" }
            val listing = (instructions[notifyAt] as FiveRegisterInstruction).registerD
            val contextField = instructions.take(notifyAt).last { it.opcode == Opcode.IGET_OBJECT &&
                    it.getReference<FieldReference>()?.type == context }.getReference<FieldReference>()!!
            addInstructions(notifyAt + 1, """
                move-object/from16 t0, p0
                iget-object t0, t0, $contextField
                move-object/from16 t1, p1
                move-object/from16 t2, v$listing
                const/4 t3, $more
                move-object/from16 t4, p0
                invoke-static {t0, t2, t4, t1, t3}, $LAZY_THREAD->afterInsert($context${uri}Ljava/lang/Object;${network}Z)V
            """.trimIndent())
        }
    }
    hookThreadCursor()
    hookGuardedThreadWrites(provider)
}

private fun hookThreadCursor() {
    val cursor = "Landroid/database/Cursor;"
    val fragment = mutableClassDefBy("Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;")
    val recycler = fragment.fields.single { it.type.endsWith("/CommentsRecyclerView;") }
    val bind = fragment.methods.single { it.parameterTypes == listOf(cursor) &&
        it.implementation?.instructions?.any { inst ->
            inst.getReference<StringReference>()?.string == "Restoring the state of the CommentsRecyclerView"
        } == true }
    bind.addInstructions(0, """
        move-object/from16 t0, p0
        iget-object t0, t0, $recycler
        move-object/from16 t1, p1
        invoke-static {t0, t1}, $LAZY_THREAD->beforeCursor(Landroid/view/ViewGroup;$cursor)V
    """.trimIndent())
}

private fun hookGuardedThreadWrites(provider: String) {
    val update = mutableClassDefBy(provider).methods.single { it.name == "update" && it.parameterTypes.size == 4 }
    val helper = update.implementation!!.instructions.first {
        it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.definingClass == provider
    }.getReference<FieldReference>()!!
    update.addInstructions(0, """
        move-object/from16 t0, p1
        move-object/from16 t1, p4
        invoke-static {t0, t1}, $LAZY_THREAD->isGuardedUpdate(Landroid/net/Uri;[Ljava/lang/String;)Z
        move-result t0
        if-eqz t0, :native_update
        move-object/from16 t0, p0
        iget-object t0, t0, $helper
        move-object/from16 t2, p2
        move-object/from16 t3, p3
        invoke-static {t0, t2, t3, t1}, $LAZY_THREAD->guardedUpdate(Landroid/database/sqlite/SQLiteOpenHelper;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I
        move-result t0
        return t0
        :native_update
        nop
    """.trimIndent())
}

private fun hookLazyFeedRestore() {
    val lazy = "Lapp/mix/extension/syncforreddit/restore/LazyFeedRestore;"
    val ctx = "Landroid/content/Context;"
    val json = "Lorg/json/JSONObject;"
    val string = "Ljava/lang/String;"
    val uri = "Landroid/net/Uri;"
    val list = "Ljava/util/ArrayList;"
    val method = mutableClassDefBy(PostsRequestConstructorFingerprint.method.definingClass).methods.single {
        it.implementation?.instructions?.any { inst ->
            inst.getReference<MethodReference>()?.name == "bulkInsert"
        } == true
    }
    val code = method.implementation!!.instructions.toList()
    val bulk = code.indexOfFirst { it.getReference<MethodReference>()?.name == "bulkInsert" }
    check(code[bulk + 1].opcode == Opcode.MOVE_RESULT)
    val inserted = (code[bulk] as FiveRegisterInstruction).registerE
    val clear = code.subList(0, bulk).indexOfLast {
        it.getReference<MethodReference>()?.name == "update"
    }
    val replace = code.subList(0, clear).last { it.opcode == Opcode.IGET_BOOLEAN }
        .getReference<FieldReference>()!!
    val context = code.subList(0, bulk).last { it.opcode == Opcode.IGET_OBJECT &&
            it.getReference<FieldReference>()?.type == ctx }.getReference<FieldReference>()!!
    val buildMembership = code.subList(0, bulk).indexOfLast {
        it.getReference<MethodReference>()?.parameterTypes == listOf("Ljava/util/List;", string, "I")
    }
    val listKey = code.subList(0, buildMembership).last { it.opcode == Opcode.IGET_OBJECT &&
            it.getReference<FieldReference>()?.type == string }.getReference<FieldReference>()!!
    val parser = code.subList(0, bulk).mapNotNull { it.getReference<MethodReference>() }.single {
        it.parameterTypes == listOf(ctx, "I", json, list, "Z", string)
    }
    val root = code.drop(bulk + 2).first { it.getReference<MethodReference>()?.name == "getJSONObject" }
        .let { (it as FiveRegisterInstruction).registerC }
    val listingUri = code[bulk - 1].getReference<FieldReference>()!!
    val provider = classDefBy(listingUri.definingClass).methods.single { it.name == "<clinit>" }
        .implementation!!.instructions.toList()
    val restoreUri = provider.indexOfFirst {
        it.getReference<StringReference>()?.string?.endsWith("/restore_removed") == true
    }.let { from -> provider.drop(from + 1).first { it.opcode == Opcode.SPUT_OBJECT }
        .getReference<FieldReference>()!! }
    val bridge = mutableClassDefBy(lazy)
    val access = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
    bridge.define("postUri", emptyList(), uri, "sget-object v0, $restoreUri\nreturn-object v0", access)
    bridge.define("listingUri", emptyList(), uri, "sget-object v0, $listingUri\nreturn-object v0", access)
    bridge.define("parseNative", listOf(ctx, json, list, string, "I"), "V", """
        move-object v0, p0
        move v1, p4
        move-object v2, p1
        move-object v3, p2
        const/4 v4, 0x0
        move-object v5, p3
        invoke-static/range {v0 .. v5}, $parser
        return-void
    """.trimIndent(), access)
    method.addInstructions(bulk + 2, """
        move-object/from16 t0, p0
        iget-object t1, t0, $context
        iget-object t2, t0, $listKey
        iget-boolean t4, t0, $replace
        move-object/from16 t0, v$root
        move-object/from16 t3, v$inserted
        invoke-static {t1, t0, t2, t3, t4}, $lazy->afterInsert($ctx$json$string[Landroid/content/ContentValues;Z)V
    """.trimIndent())
    hookLazyFeedAnchor(lazy)
}

private fun hookLazyFeedAnchor(lazy: String) {
    val cursor = "Landroid/database/Cursor;"
    val recycler = "Landroidx/recyclerview/widget/RecyclerView;"
    val view = "Landroid/view/View;"
    val viewGroup = "Landroid/view/ViewGroup;"
    val fragment = classDefBy("Lcom/laurencedawson/reddit_sync/ui/fragments/posts/VerticalPostsFragment;")
    val forward = fragment.methods.single { it.parameterTypes == listOf(cursor) &&
        it.implementation?.instructions?.any { inst ->
            inst.getReference<StringReference>()?.string == "LOADING NEW CURSOR: "
        } == true }
    val adapterSet = forward.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }
        .single { it.parameterTypes == listOf(cursor) && it.returnType == "V" &&
            !it.definingClass.startsWith("Lcom/laurencedawson/") }
    val adapter = mutableClassDefBy(adapterSet.definingClass)
    val recyclerField = adapter.fields.single { it.type == recycler }
    adapter.methods.single { it.name == adapterSet.name && it.parameterTypes == listOf(cursor) }.addInstructions(0, """
        iget-object t0, p0, $recyclerField
        invoke-static {t0}, $lazy->beforeCursor($viewGroup)V
    """.trimIndent())
    val recyclerClass = mutableClassDefBy(recycler)
    val setScrollState = recyclerClass.methods.single { candidate ->
        candidate.parameterTypes == listOf("I") && candidate.returnType == "V" &&
                candidate.implementation?.instructions?.map { it.opcode } == listOf(
                    Opcode.IGET, Opcode.IF_NE, Opcode.RETURN_VOID, Opcode.IPUT, Opcode.CONST_4,
                    Opcode.IF_EQ, Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID,
                )
    }
    val stateField = setScrollState.getInstruction(0).getReference<FieldReference>()!!
    val stateGetter = recyclerClass.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "I" && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                it.implementation?.instructions?.firstOrNull()?.getReference<FieldReference>() == stateField
    }
    setScrollState.addInstructions(8, "invoke-static/range {p0 .. p1}, $lazy->scrollIdle(${viewGroup}I)V")
    mutableClassDefBy(lazy).define("scrollState", listOf(viewGroup), "I", """
        check-cast p0, $recycler
        invoke-virtual {p0}, $stateGetter
        move-result v0
        return v0
    """.trimIndent(), AccessFlags.STATIC.value)
    val getter = classDefBy(recycler).methods.single { it.parameterTypes == listOf(view) &&
        it.implementation?.instructions?.any { inst ->
            inst.getReference<StringReference>()?.string == " is not a direct child of "
        } == true && it.returnType.endsWith("c0;") }
    val holder = getter.returnType
    val manager = "Landroidx/recyclerview/widget/RecyclerView\$p;"
    val linear = "Landroidx/recyclerview/widget/LinearLayoutManager;"
    val rect = "Landroid/graphics/Rect;"
    val layout = recyclerClass.methods.single { it.parameterTypes.isEmpty() && it.returnType == manager &&
        it.implementation?.instructions?.map { inst -> inst.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT) }
    val position = recyclerClass.methods.single { it.parameterTypes == listOf(view) && it.returnType == "I" &&
        it.implementation?.instructions?.any { inst ->
            inst.getReference<MethodReference>()?.name == "getAbsoluteAdapterPosition"
        } == true }
    val scrollWithOffset = classDefBy(linear).methods.single { it.parameterTypes == listOf("I", "I") &&
        it.returnType == "V" && AccessFlags.PUBLIC.isSet(it.accessFlags) }
    val bounds = recyclerClass.methods.single { it.parameterTypes == listOf(view, rect) &&
        it.returnType == "V" && AccessFlags.PUBLIC.isSet(it.accessFlags) }
    mutableClassDefBy(lazy).define("pinAnchor", listOf(viewGroup, view, "I"), "V", """
        check-cast p0, $recycler
        invoke-virtual {p0, p1}, $position
        move-result v0
        if-ltz v0, :done
        invoke-virtual {p0}, $layout
        move-result-object v1
        instance-of v2, v1, $linear
        if-eqz v2, :done
        check-cast v1, $linear
        invoke-virtual {v1, v0, p2}, $scrollWithOffset
        :done
        return-void
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
    mutableClassDefBy(lazy).define("decoratedBounds", listOf(viewGroup, view, rect), "V", """
        check-cast p0, $recycler
        invoke-virtual {p0, p1, p2}, $bounds
        return-void
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
    mutableClassDefBy(lazy).define("holderId", listOf(viewGroup, view), "J", """
        check-cast p0, $recycler
        invoke-virtual {p0, p1}, $getter
        move-result-object v0
        if-eqz v0, :missing
        invoke-virtual {v0}, $holder->getItemId()J
        move-result-wide v0
        return-wide v0
        :missing
        const-wide/16 v0, -0x1
        return-wide v0
    """.trimIndent(), AccessFlags.PRIVATE.value or AccessFlags.STATIC.value)
}

private fun hookRestoredAvatars() {
    val bind = mutableClassDefBy(COMMENT_HOLDER).methods.single { method ->
        method.implementation?.instructions?.any {
            it.getReference<FieldReference>()?.name == "commentsAuthorProfilePic"
        } == true
    }
    val code = bind.implementation!!.instructions.toList()
    val setting = code.indexOfFirst { it.getReference<FieldReference>()?.name == "commentsAuthorProfilePic" }
    val with = (setting until code.size).first {
        val method = code[it].getReference<MethodReference>()
        method?.definingClass?.startsWith("Lcom/bumptech/glide/") == true &&
                method.parameterTypes == listOf("Landroid/content/Context;")
    }
    val context = with - 2
    val appContext = code[context].getReference<MethodReference>()!!
    val glide = code[with].getReference<MethodReference>()!!
    val into = (with until code.size).first { code[it].getReference<MethodReference>()?.parameterTypes == listOf(IMAGE_VIEW) }
    val methods = code.subList(with + 1, into + 1).mapNotNull { it.getReference<MethodReference>() }
    check(methods.size == 6)
    val (comment, picture, load, transformCtor, transform) = methods
    val display = methods.last()
    val image = code.subList(with, into).mapNotNull { it.getReference<FieldReference>() }.single { it.type == IMAGE_VIEW }
    val skip = (into until code.size).first { code[it].opcode == Opcode.GOTO }
    val clear = classDefBy(glide.returnType).methods.single {
        it.returnType == "V" && it.parameterTypes == listOf("Landroid/view/View;") && AccessFlags.PUBLIC.isSet(it.accessFlags)
    }
    bind.addInstructions(context, """
        move-object/from16 t0, p0
        iget-object t1, t0, $image
        invoke-virtual {t0}, $comment
        move-result-object t0
        invoke-virtual {t0}, $picture
        move-result-object t0
        invoke-static {t1, t0}, $RESTORED_AVATARS->bind(${IMAGE_VIEW}Ljava/lang/String;)Z
        move-result t0
        if-nez t0, :bound
    """, ExternalLabel("bound", bind.getInstruction(skip)))
    bind.addInstructions(setting, """
        move-object/from16 t0, p0
        iget-object t0, t0, $image
        invoke-static {t0}, $RESTORED_AVATARS->unbind($IMAGE_VIEW)V
    """)

    mutableClassDefBy(RESTORED_AVATARS).define(
        "showNative", listOf(IMAGE_VIEW, "Ljava/lang/String;"), "V",
        """
            invoke-static {}, $appContext
            move-result-object v0
            invoke-static {v0}, $glide
            move-result-object v0
            if-eqz p1, :clear
            invoke-virtual {v0, p1}, $load
            move-result-object v0
            new-instance v1, ${transformCtor.definingClass}
            invoke-direct {v1}, $transformCtor
            invoke-virtual {v0, v1}, $transform
            move-result-object v0
            check-cast v0, ${display.definingClass}
            invoke-virtual {v0, p0}, $display
            return-void
            :clear
            invoke-virtual {v0, p0}, ${clear.definingClass}->${clear.name}(Landroid/view/View;)V
            return-void
        """.trimIndent(),
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    )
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
            invoke-static {p0}, $MEDIA_FALLBACK->dropUnavailablePreview(Landroid/content/Intent;)V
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
