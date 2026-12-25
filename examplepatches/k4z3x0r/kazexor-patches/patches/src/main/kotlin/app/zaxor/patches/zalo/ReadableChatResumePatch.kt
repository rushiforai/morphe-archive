/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val RESUME_VIEW = "com.zing.zalo.ui.chat.widget.jumpbutton.WhereLeftJumpFloatingView"
private const val RESUME_TEXT = "com.zing.zalo.ui.widget.RobotoTextView"

internal fun makeChatResumeButtonReadable(root: Element) {
    fun Element.attr(name: String) = getAttributeNS(ANDROID, name)
    val children = (0 until root.childNodes.length).mapNotNull { root.childNodes.item(it) as? Element }
    val icon = children.singleOrNull { it.tagName == "ImageView" }
    val label = children.singleOrNull {
        it.tagName == RESUME_TEXT && it.attr("id") in setOf("@id/tv_content", "@+id/tv_content") &&
            it.attr("text") == "@string/str_where_left_jump"
    }
    require(root.tagName == RESUME_VIEW && root.attr("layout_height") == "wrap_content" &&
        root.attr("layout_width") == "wrap_content" && !root.hasAttributeNS(ANDROID, "minHeight") &&
        !root.hasAttributeNS(ANDROID, "minWidth") && children.size == 2 && icon != null && label != null &&
        !icon.hasAttributeNS(ANDROID, "contentDescription") && !icon.hasAttributeNS(ANDROID, "onClick") &&
        icon.attr("clickable") in setOf("", "false") &&
        label.attr("layout_height").matches(Regex("36(?:\\.0+)?di?p")) &&
        !label.hasAttributeNS(ANDROID, "paddingTop") && !label.hasAttributeNS(ANDROID, "paddingBottom")) {
        "Chat resume layout changed or is ambiguous"
    }
    val originalLabel = checkNotNull(label)
    val decorativeIcon = checkNotNull(icon)
    root.setAttributeNS(ANDROID, "android:minWidth", "48dp")
    root.setAttributeNS(ANDROID, "android:minHeight", "48dp")
    originalLabel.setAttributeNS(ANDROID, "android:layout_height", "wrap_content")
    originalLabel.setAttributeNS(ANDROID, "android:paddingTop", "6dp")
    originalLabel.setAttributeNS(ANDROID, "android:paddingBottom", "6dp")
    decorativeIcon.setAttributeNS(ANDROID, "android:importantForAccessibility", "no")
}

@Suppress("unused")
val readableChatResumePatch = patch(
    name = "Readable Chat Resume Button",
    description = "Experimental. Gives the native chat resume action a larger touch area and room for larger text. Select when patching.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("03 · Studios & Productivity")
    execute {
        document("res/layout/chat_btn_jump_where_left.xml").use { document ->
            makeChatResumeButtonReadable(document.documentElement)
        }
        registerApplied(PatchId.READABLE_CHAT_RESUME_BUTTON)
    }
}
