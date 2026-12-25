/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val SHARE_CONTAINER = "com.zing.zalo.ui.widget.CustomRelativeLayout"

internal fun labelShareActions(root: Element) {
    fun Element.attribute(name: String) = getAttributeNS(ANDROID, name)
    require(root.tagName == "LinearLayout" && root.getElementsByTagName(SHARE_CONTAINER).length == 1) {
        "Share layout root changed"
    }
    val container = root.getElementsByTagName(SHARE_CONTAINER).item(0) as Element
    val children = container.getElementsByTagName("*")
    val elements = (0 until children.length).map { children.item(it) as Element }
    fun find(id: String, tag: String): Element {
        val matches = elements.filter { it.attribute("id") in setOf("@id/$id", "@+id/$id") }
        val target = matches.singleOrNull()
        require(target?.tagName == tag) { "Share control $id missing, changed or ambiguous" }
        return checkNotNull(target)
    }
    val send = find("floating_btn_send", "com.androidquery.util.RecyclingImageView")
    val retry = find("btn_retry", "ImageButton")
    val continueAction = find("btn_continue", "com.zing.zalo.ui.widget.RobotoTextView")
    require(listOf(send, retry).none { it.hasAttributeNS(ANDROID, "contentDescription") } &&
        send.attribute("layout_height").matches(Regex("48(?:\\.0+)?di?p")) &&
        retry.attribute("visibility") == "gone" && retry.attribute("src").startsWith("@drawable/") &&
        continueAction.parentNode === container && continueAction.attribute("text") == "@string/continue_text" &&
        continueAction.attribute("layout_height") == "wrap_content" &&
        continueAction.attribute("textSize").matches(Regex("14(?:\\.0+)?di?p"))) {
        "Share control layout changed"
    }
    send.setAttributeNS(ANDROID, "android:contentDescription", "@string/str_send")
    retry.setAttributeNS(ANDROID, "android:contentDescription", "@string/str_retry")
    continueAction.setAttributeNS(ANDROID, "android:textSize", "14sp")
}

@Suppress("unused")
val accessibleShareActionsPatch = patch(
    name = "Accessible Share Actions",
    description = "Experimental. Labels Send and Retry for screen readers and scales the Continue label with Android font size. Select when patching.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("03 · Studios & Productivity")
    execute {
        document("res/layout/share_view.xml").use { xml -> labelShareActions(xml.documentElement) }
        registerApplied(PatchId.ACCESSIBLE_SHARE_ACTIONS)
    }
}
