/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.translation

import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references
import app.mix.patches.reddit.sync.settings.strings
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val PACKAGE = "Lapp/mix/extension/syncforreddit/translation/"
private const val BRIDGE = "${PACKAGE}TranslatorBridge;"
private const val TASK_RESULT = "${PACKAGE}TaskResult;"
private const val TRANSLATION = "${PACKAGE}Translation;"
internal const val COMMENTS = "${PACKAGE}CommentTranslation;"
internal const val POSTS = "${PACKAGE}PostTranslation;"
private const val TOGGLE = "${PACKAGE}PostTranslation\$Toggle;"
private const val VIEWS = "Lcom/laurencedawson/reddit_sync/ui/views/"
private const val TITLE_VIEW = "${VIEWS}text/spannable/children/posts/PostTitleTextView;"
private const val SIMPLE_SELFTEXT = "${VIEWS}posts/simple/SimpleSelftextPreviewTextView;"
private const val CARD_SELFTEXT = "${VIEWS}posts/cards/CardSelftextPreviewTextView;"
private const val HTML_VIEW = "${VIEWS}text/spannable/children/HtmlTextView;"
private const val TABLE_VIEW = "${VIEWS}text/spannable/children/HtmlTableView;"
private const val SWIPE_HOLDER = "Lcom/laurencedawson/reddit_sync/ui/viewholders/posts/simple_swipe/SimpleSwipeHolder;"
private const val TEXT_VIEW = "Lcom/laurencedawson/reddit_sync/ui/views/comments/CommentsHtmlTextView;"
private const val LIST_COMMENT_HOLDER = "Lcom/laurencedawson/reddit_sync/ui/viewholders/posts/PostCommentHolder;"
private const val TASK = "Lcom/google/android/gms/tasks/Task;"
private const val SUCCESS = "Lcom/google/android/gms/tasks/OnSuccessListener;"
private const val FAILURE = "Lcom/google/android/gms/tasks/OnFailureListener;"
private const val OPTIONS_BUILDER = "Lcom/google/mlkit/nl/translate/TranslatorOptions\$Builder;"
private const val OPTIONS = "Lcom/google/mlkit/nl/translate/TranslatorOptions;"
private const val TRANSLATOR = "Lcom/google/mlkit/nl/translate/Translator;"
internal const val CONDITIONS_BUILDER = "Lcom/google/mlkit/common/model/DownloadConditions\$Builder;"
private const val CONDITIONS = "Lcom/google/mlkit/common/model/DownloadConditions;"
private const val IDENTIFIER = "Lcom/google/mlkit/nl/languageid/LanguageIdentifier;"
private const val STATIC = 0x9 // public static

/** Translates comments in place as they are shown, with a button to switch them back. */
internal fun installAutoTranslation(translateSheet: String) {
    addToggleButton()
    installTranslatorBridge(translateSheet)
    installCommentHooks()
}

/** Calls into Sync's translator the way its translate sheets do, as its method names are shortened. */
private fun installTranslatorBridge(translateSheet: String) {
    val calls = mutableListOf<MethodReference>()
    classDefForEach { candidate ->
        if (candidate.sourceFile != translateSheet) return@classDefForEach
        candidate.methods.forEach { method -> calls += method.references() }
    }
    fun call(owner: String, result: String, vararg parameters: String) = calls.first {
        it.definingClass == owner && it.returnType == result && it.parameterTypes == parameters.toList()
    }
    // Sync sets the source language first, then the target.
    val (setSource, setTarget) = calls.filter {
        it.definingClass == OPTIONS_BUILDER && it.parameterTypes == listOf("Ljava/lang/String;")
    }.distinctBy { it.name }.also { check(it.size == 2) }
    val build = call(OPTIONS_BUILDER, OPTIONS)
    val translation = calls.first { it.returnType == TRANSLATOR && it.parameterTypes == listOf(OPTIONS) }
    val conditions = calls.filter { it.definingClass == CONDITIONS_BUILDER && it.parameterTypes.isEmpty() && it.name != "<init>" }
        .distinctBy { it.name }
    // Sync only asks for Wi-Fi, then builds.
    val requireWifi = conditions.single { it.returnType == CONDITIONS_BUILDER }
    val buildConditions = conditions.single { it.returnType == CONDITIONS }
    val download = call(TRANSLATOR, TASK, CONDITIONS)
    val translate = call(TRANSLATOR, TASK, "Ljava/lang/String;")
    val identification = calls.first { it.returnType == IDENTIFIER && it.parameterTypes.isEmpty() }
    val identify = call(IDENTIFIER, TASK, "Ljava/lang/String;")
    val onSuccess = call(TASK, TASK, SUCCESS)
    val onFailure = call(TASK, TASK, FAILURE)

    mutableClassDefBy(BRIDGE).apply {
        define("identify", listOf("Ljava/lang/String;"), "Ljava/lang/Object;", """
            invoke-static {}, ${identification.definingClass}->${identification.name}()$IDENTIFIER
            move-result-object v0
            invoke-interface {v0, p0}, $IDENTIFIER->${identify.name}(Ljava/lang/String;)$TASK
            move-result-object v0
            return-object v0
        """.trimIndent(), STATIC)
        define("client", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/Object;", """
            new-instance v0, $OPTIONS_BUILDER
            invoke-direct {v0}, $OPTIONS_BUILDER-><init>()V
            invoke-virtual {v0, p0}, $OPTIONS_BUILDER->${setSource.name}(Ljava/lang/String;)$OPTIONS_BUILDER
            move-result-object v0
            invoke-virtual {v0, p1}, $OPTIONS_BUILDER->${setTarget.name}(Ljava/lang/String;)$OPTIONS_BUILDER
            move-result-object v0
            invoke-virtual {v0}, $OPTIONS_BUILDER->${build.name}()$OPTIONS
            move-result-object v0
            invoke-static {v0}, ${translation.definingClass}->${translation.name}($OPTIONS)$TRANSLATOR
            move-result-object v0
            return-object v0
        """.trimIndent(), STATIC)
        define("requireWifi", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", """
            check-cast p0, $CONDITIONS_BUILDER
            invoke-virtual {p0}, $CONDITIONS_BUILDER->${requireWifi.name}()$CONDITIONS_BUILDER
            move-result-object p0
            return-object p0
        """.trimIndent(), STATIC)
        define("download", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", """
            new-instance v0, $CONDITIONS_BUILDER
            invoke-direct {v0}, $CONDITIONS_BUILDER-><init>()V
            invoke-static {v0}, $TRANSLATION->conditions(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $CONDITIONS_BUILDER
            invoke-virtual {v0}, $CONDITIONS_BUILDER->${buildConditions.name}()$CONDITIONS
            move-result-object v0
            check-cast p0, $TRANSLATOR
            invoke-interface {p0, v0}, $TRANSLATOR->${download.name}($CONDITIONS)$TASK
            move-result-object v0
            return-object v0
        """.trimIndent(), STATIC)
        define("translate", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "Ljava/lang/Object;", """
            check-cast p0, $TRANSLATOR
            invoke-interface {p0, p1}, $TRANSLATOR->${translate.name}(Ljava/lang/String;)$TASK
            move-result-object v0
            return-object v0
        """.trimIndent(), STATIC)
        define("listen", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "V", """
            check-cast p0, $TASK
            invoke-virtual {p0, p1}, $TASK->${onSuccess.name}($SUCCESS)$TASK
            invoke-virtual {p0, p1}, $TASK->${onFailure.name}($FAILURE)$TASK
            return-void
        """.trimIndent(), STATIC)
    }

    mutableClassDefBy(TASK_RESULT).apply {
        interfaces.add(SUCCESS)
        interfaces.add(FAILURE)
        // The listener methods' names are shortened in Sync.
        define(classDefBy(SUCCESS).methods.single().name, listOf("Ljava/lang/Object;"), "V", """
            invoke-virtual {p0, p1}, $TASK_RESULT->succeeded(Ljava/lang/Object;)V
            return-void
        """.trimIndent())
        define(classDefBy(FAILURE).methods.single().name, listOf("Ljava/lang/Exception;"), "V", """
            invoke-virtual {p0, p1}, $TASK_RESULT->failed(Ljava/lang/Exception;)V
            return-void
        """.trimIndent())
    }
}

/** The post or comment model's getter for the value Sync saves under [key]. */
internal fun postGetter(key: String): MethodReference {
    val model = classDefBy { it.sourceFile == "AutoValue_Post.java" }
    val getters = model.methods.single { method -> method.strings().contains("body_processed") && method.strings().contains("_id") }
        .implementation!!.instructions.toList()
    val at = getters.indexOfFirst { it.getReference<StringReference>()?.string == key }
    check(at >= 0)
    return (at downTo 0).map { getters[it].getReference<MethodReference>() }.first { it != null && it.parameterTypes.isEmpty() }!!
}

private fun installCommentHooks() {
    val html = postGetter("body_processed")
    val id = postGetter("_id")

    // Comment text is read where Sync shows it, so a translation replaces it for display only.
    val bind = mutableClassDefBy(TEXT_VIEW).methods.single { method ->
        method.references().any { it.name == html.name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" } &&
            method.parameterTypes.size == 2
    }
    bind.replaceGetter(html.name, "invoke-static {p0, p1, p2}, $COMMENTS->body(Landroid/view/View;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;")

    val comment = bind.parameterTypes[0].toString()
    mutableClassDefBy(COMMENTS).apply {
        define("htmlNative", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", """
            check-cast p0, $comment
            invoke-virtual {p0}, $comment->${html.name}()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """.trimIndent(), STATIC)
        define("idNative", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", """
            check-cast p0, $comment
            invoke-virtual {p0}, $comment->${id.name}()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """.trimIndent(), STATIC)
        define("redrawNative", listOf("Landroid/view/View;", "Ljava/lang/Object;", "Ljava/lang/String;"), "V", """
            check-cast p0, $TEXT_VIEW
            check-cast p1, $comment
            invoke-virtual {p0, p1, p2}, $TEXT_VIEW->${bind.name}(${comment}Ljava/lang/String;)V
            return-void
        """.trimIndent(), STATIC)
    }

    installListCommentHook(comment, html)
    installPostHooks(comment, postGetter("title"), postGetter("selftext_processed"))
    installTextPostHooks(comment, postGetter("selftext_processed"), postGetter("selftext_processed_preview"))
}

/** Comments in lists such as a profile are shown by another holder, which reads the HTML the same way. */
private fun installListCommentHook(comment: String, html: MethodReference) {
    val holder = mutableClassDefBy(LIST_COMMENT_HOLDER)
    val bind = holder.methods.single { method ->
        method.parameterTypes.firstOrNull() == comment && method.references().any { it.name == html.name && it.parameterTypes.isEmpty() }
    }
    val instructions = bind.implementation!!.instructions.toList()
    val read = instructions.indexOfFirst { it.getReference<MethodReference>()?.let { ref -> ref.name == html.name && ref.parameterTypes.isEmpty() } == true }
    // Sync passes the HTML straight on to the text view with its text options.
    val show = instructions[read + 2] as FiveRegisterInstruction
    val shown = instructions[read + 2].getReference<MethodReference>()!!
    val commentRegister = (instructions[read] as FiveRegisterInstruction).registerC
    bind.replaceInstruction(
        read,
        "invoke-static {v${show.registerC}, v${show.registerD}, v$commentRegister}, $COMMENTS->listBody(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/String;",
    )
    val options = shown.parameterTypes[0].toString()
    mutableClassDefBy(COMMENTS).define("redrawListNative", listOf("Landroid/view/View;", "Ljava/lang/Object;", "Ljava/lang/Object;"), "V", """
        invoke-static {p0, p1, p2}, $COMMENTS->listBody(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/String;
        move-result-object v0
        check-cast p0, ${shown.definingClass}
        check-cast p1, $options
        invoke-virtual {p0, p1, v0}, ${shown.definingClass}->${shown.name}(${options}Ljava/lang/String;)V
        return-void
    """.trimIndent(), STATIC)
}

/** Post titles are translated where Sync builds them, and post text where Sync shows it. */
private fun installPostHooks(post: String, title: MethodReference, selftext: MethodReference) {
    val titleView = mutableClassDefBy(TITLE_VIEW)
    val titleBind = titleView.methods.single { it.parameterTypes == listOf(post) && it.returnType == "V" }
    // Sync's title builder trims the title before adding it, and the translation goes in its place.
    val builder = titleBind.references().single { it.parameterTypes.size == 3 && it.parameterTypes[1] == "Landroid/widget/TextView;" }
    val build = mutableClassDefBy(builder.definingClass).methods.single {
        it.name == builder.name && it.parameterTypes == builder.parameterTypes
    }
    val instructions = build.implementation!!.instructions.toList()
    val trim = instructions.indices.first { index ->
        instructions[index].getReference<MethodReference>()?.name == "trim" &&
            instructions[index - 2].getReference<MethodReference>()?.name == title.name
    }
    val register = (instructions[trim] as FiveRegisterInstruction).registerC
    // The builder keeps its spans apart from its text, so the icon is added through its own append.
    val builderType = build.parameterTypes[0].toString()
    val add = (trim until instructions.size).first { index ->
        instructions[index].getReference<MethodReference>()?.let {
            it.definingClass == builderType && it.parameterTypes == listOf("Ljava/lang/CharSequence;")
        } == true
    }
    build.addInstruction(add + 1, "invoke-static {p0, p1, p2}, $POSTS->icon(Ljava/lang/Object;Landroid/widget/TextView;Ljava/lang/Object;)V")
    build.replaceInstruction(
        trim,
        "invoke-static {v$register, p1, p2}, $POSTS->title(Ljava/lang/String;Landroid/widget/TextView;Ljava/lang/Object;)Ljava/lang/String;",
    )
    val append = classDefBy(builderType).methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;", "[Ljava/lang/Object;") && it.returnType == "V"
    }

    val bodies = listOf(SIMPLE_SELFTEXT, CARD_SELFTEXT).map { type ->
        mutableClassDefBy(type).methods.single { method ->
            method.parameterTypes == listOf(post, "Z") && method.references().any { it.name == selftext.name }
        }.also {
            // The expanded flag's register is reused before the text is read, so it is recorded first.
            it.replaceGetter(selftext.name, "invoke-static {p1}, $POSTS->body(Ljava/lang/Object;)Ljava/lang/String;")
            it.addInstruction(0, "invoke-static {p0, p1, p2}, $POSTS->bindBody(Landroid/view/View;Ljava/lang/Object;Z)V")
        }
    }

    // Taps on the icon reach the toggle through Sync's own clickable span type.
    val spanType = classDefBy { it.sourceFile == "SpannableTextView.java" }.methods.single { it.name == "onTouchEvent" }
        .implementation!!.instructions.first { it.opcode == Opcode.CONST_CLASS }.getReference<TypeReference>()!!.type
    mutableClassDefBy(TOGGLE).interfaces.add(spanType)

    mutableClassDefBy(POSTS).apply {
        define("appendNative", listOf("Ljava/lang/Object;", "Ljava/lang/String;", "[Ljava/lang/Object;"), "V", """
            check-cast p0, $builderType
            invoke-virtual {p0, p1, p2}, $builderType->${append.name}(Ljava/lang/String;[Ljava/lang/Object;)V
            return-void
        """.trimIndent(), STATIC or AccessFlags.VARARGS.value)
        define("selftextNative", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", """
            check-cast p0, $post
            invoke-virtual {p0}, $post->${selftext.name}()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """.trimIndent(), STATIC)
        define("redrawTitleNative", listOf("Landroid/view/View;", "Ljava/lang/Object;", "Z"), "Z", """
            instance-of v0, p0, $TITLE_VIEW
            if-eqz v0, :not_title
            if-eqz p2, :not_title
            check-cast p0, $TITLE_VIEW
            check-cast p1, $post
            invoke-virtual {p0, p1}, $TITLE_VIEW->${titleBind.name}($post)V
            :not_title
            return v0
        """.trimIndent(), STATIC)
        define("redrawBodyNative", listOf("Landroid/view/View;", "Ljava/lang/Object;", "Z"), "V", buildString {
            appendLine("check-cast p1, $post")
            listOf(SIMPLE_SELFTEXT, CARD_SELFTEXT).zip(bodies).forEachIndexed { index, (type, method) ->
                appendLine("instance-of v0, p0, $type")
                appendLine("if-eqz v0, :next_$index")
                appendLine("move-object v1, p0")
                appendLine("check-cast v1, $type")
                appendLine("invoke-virtual {v1, p1, p2}, $type->${method.name}(${post}Z)V")
                appendLine("return-void")
                appendLine(":next_$index")
            }
            appendLine("return-void")
        }, STATIC)
    }
}

/** Text posts show their text in other views: whole in threads and the swipe layout, and its start in lists. */
private fun installTextPostHooks(post: String, selftext: MethodReference, preview: MethodReference) {
    val table = mutableClassDefBy(TABLE_VIEW).methods.single { it.parameterTypes == listOf(post) && it.returnType == "V" }
    val showTable = table.references().single { it.definingClass == TABLE_VIEW }
    table.replaceGetter(selftext.name, "invoke-static {p0, p1}, $POSTS->body(Landroid/view/View;Ljava/lang/Object;)Ljava/lang/String;")

    // The swipe layout reads the text twice, first to check for any, then to show it.
    val swipe = mutableClassDefBy(SWIPE_HOLDER).methods.single { method ->
        method.references().any { it.definingClass == post && it.name == selftext.name }
    }
    val instructions = swipe.implementation!!.instructions.toList()
    val show = instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { call ->
            call.definingClass == HTML_VIEW && call.parameterTypes == listOf("Ljava/lang/String;")
        } == true
    }
    val read = show - 2
    check(read > 0 && instructions[read].getReference<MethodReference>()?.name == selftext.name)
    val viewRegister = (instructions[show] as FiveRegisterInstruction).registerC
    val postRegister = (instructions[read] as FiveRegisterInstruction).registerC
    val showHtml = instructions[show].getReference<MethodReference>()!!
    swipe.replaceInstruction(
        read,
        "invoke-static {v$viewRegister, v$postRegister}, $POSTS->body(Landroid/view/View;Ljava/lang/Object;)Ljava/lang/String;",
    )

    val showPreview = listOf(SIMPLE_SELFTEXT, CARD_SELFTEXT).map { type ->
        val method = mutableClassDefBy(type).methods.single { method ->
            method.references().any { it.definingClass == post && it.name == preview.name }
        }
        method.replaceGetter(preview.name, "invoke-static {p0, p1}, $POSTS->preview(Landroid/view/View;Ljava/lang/Object;)Ljava/lang/String;")
        method.references().last { it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "V" }
    }.first()

    mutableClassDefBy(POSTS).apply {
        define("previewNative", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", """
            check-cast p0, $post
            invoke-virtual {p0}, $post->${preview.name}()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """.trimIndent(), STATIC)
        define("showBodyNative", listOf("Landroid/view/View;", "Ljava/lang/String;"), "V", """
            instance-of v0, p0, $TABLE_VIEW
            if-eqz v0, :html
            check-cast p0, $TABLE_VIEW
            invoke-virtual {p0, p1}, $TABLE_VIEW->${showTable.name}(Ljava/lang/String;)V
            return-void
            :html
            check-cast p0, $HTML_VIEW
            invoke-virtual {p0, p1}, $HTML_VIEW->${showHtml.name}(Ljava/lang/String;)V
            return-void
        """.trimIndent(), STATIC)
        define("showPreviewNative", listOf("Landroid/view/View;", "Ljava/lang/String;"), "V", """
            check-cast p0, ${showPreview.definingClass}
            invoke-virtual {p0, p1}, ${showPreview.definingClass}->${showPreview.name}(Ljava/lang/String;)V
            return-void
        """.trimIndent(), STATIC)
    }
}

/** Replaces each call of the getter [name] with [call], whose result takes the getter's place. */
private fun MutableMethod.replaceGetter(name: String, call: String) {
    implementation!!.instructions.toList().withIndex().filter { (_, instruction) ->
        instruction.getReference<MethodReference>()?.let { it.name == name && it.parameterTypes.isEmpty() } == true
    }.map { it.index }.reversed().forEach { replaceInstruction(it, call) }
}

/** A translate button in the comment's author row, before Sync's new and collapse indicators. */
private fun addToggleButton() {
    document("res/layout/holder_comment.xml").use { document ->
        val header = (document.getElementsByTagName("FrameLayout").item(0) as Element)
        header.setAttribute("android:layout_toLeftOf", "@+id/mix_translate_toggle")
        document.createElement("ImageView").apply {
            setAttribute("android:id", "@+id/mix_translate_toggle")
            setAttribute("android:tag", "mix_translate_toggle")
            // As tall as the avatar, so the row keeps its height and the icon sits level with the text.
            setAttribute("android:layout_width", "28.0dp")
            setAttribute("android:layout_height", "22.0dp")
            setAttribute("android:paddingLeft", "7.0dp")
            setAttribute("android:paddingRight", "7.0dp")
            setAttribute("android:paddingTop", "4.0dp")
            setAttribute("android:paddingBottom", "4.0dp")
            setAttribute("android:layout_marginLeft", "4.0dp")
            setAttribute("android:layout_centerVertical", "true")
            setAttribute("android:layout_toLeftOf", "@id/comment_row_new")
            setAttribute("android:layout_alignWithParentIfMissing", "true")
            setAttribute("android:src", "@drawable/outline_translate_24")
            setAttribute("android:background", "?android:selectableItemBackgroundBorderless")
            setAttribute("android:visibility", "gone")
        }.let { header.parentNode.insertBefore(it, header.nextSibling) }
    }
}
