/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.restore

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val POST_MENU = "PostMoreBottomSheetFragment.java"
private const val PERMALINK_PREFIX = "https://www.reddit.com/r/"
private const val ROW = "com.laurencedawson.reddit_sync.ui.views.core.MaterialRow"

/** Adds rows, found by their tag, to Sync's post options sheet after the row with id [after]. */
internal fun addPostMenuRows(after: String, vararg rows: Triple<String, String, String>) {
    document("res/layout/dialog_bottom_post_more.xml").use { document ->
        val elements = document.getElementsByTagName(ROW)
        var previous = (0 until elements.length).map { elements.item(it) as Element }
            .single { it.getAttribute("android:id") == "@id/$after" }
        val parent = previous.parentNode
        rows.forEach { (tag, title, icon) ->
            val row = document.createElement(ROW)
            row.setAttribute("android:tag", tag)
            row.setAttribute("android:layout_width", "match_parent")
            row.setAttribute("android:layout_height", "wrap_content")
            row.setAttribute("app:rowImageSrc", icon)
            row.setAttribute("app:rowTitle", title)
            parent.insertBefore(row, previous.nextSibling)
            previous = row
        }
    }
}

/**
 * Calls [method] `(View, String link, String subreddit, String id)` once the post options sheet has
 * bound its rows, with the sheet's view and the post it is for.
 */
internal fun onPostMenuShown(method: String) {
    val menu = classDefBy { it.sourceFile == POST_MENU }
    val postType = classDefBy { it.sourceFile == "Post.java" }.type
    val getter = menu.methods.single { it.returnType == postType && it.parameterTypes.isEmpty() }
    val click = menu.methods.single { candidate ->
        candidate.implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == PERMALINK_PREFIX
        } == true
    }
    val clickInstructions = click.implementation!!.instructions.toList()
    fun getterAfter(anchor: String): MethodReference {
        val at = clickInstructions.indexOfFirst { it.getReference<StringReference>()?.string == anchor }
        require(at >= 0) { "Missing post permalink anchor $anchor" }
        return clickInstructions.drop(at + 1).mapNotNull { it.getReference<MethodReference>() }
            .first { it.definingClass == postType && it.returnType == "Ljava/lang/String;" }
    }
    val subredditGetter = getterAfter(PERMALINK_PREFIX)
    val idGetter = getterAfter("/comments/")
    val linkGetter = clickInstructions.take(
        clickInstructions.indexOfFirst { it.getReference<StringReference>()?.string == PERMALINK_PREFIX }
    ).mapNotNull { it.getReference<MethodReference>() }
        .last { it.definingClass == postType && it.returnType == "Ljava/lang/String;" }
    val viewCreated = menu.methods.single {
        it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") && it.returnType == "V"
    }
    val index = viewCreated.implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.definingClass == "Lbutterknife/ButterKnife;"
    }
    require(index >= 0) { "Missing post-menu view binding" }
    mutableClassDefBy(menu.type).methods.single { it.name == viewCreated.name && it.parameterTypes == viewCreated.parameterTypes }
        .addInstructions(index + 1, """
            invoke-virtual {p0}, $getter
            move-result-object t0
            invoke-virtual {t0}, $linkGetter
            move-result-object t1
            invoke-virtual {t0}, $subredditGetter
            move-result-object t2
            invoke-virtual {t0}, $idGetter
            move-result-object t0
            invoke-static {p1, t1, t2, t0}, $method(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        """.trimIndent())
}
