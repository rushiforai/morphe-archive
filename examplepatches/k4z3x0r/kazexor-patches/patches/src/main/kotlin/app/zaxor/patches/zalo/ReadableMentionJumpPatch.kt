/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val NS = "http://schemas.android.com/apk/res/android"
private const val ROOT = "com.zing.zalo.ui.widget.RobotoTextView"

internal fun scaleMentionJumpButtons(up: Element, down: Element) {
    fun validate(root: Element, direction: String): Boolean {
        fun attr(name: String) = root.getAttributeNS(NS, name)
        return root.tagName == ROOT && attr("layout_width") == "wrap_content" &&
            attr("layout_height") == "wrap_content" && attr("textSize") == "@dimen/f0" &&
            attr("drawableStart") == "@drawable/ic_chevron_double_${direction}_line_24" &&
            !root.hasAttributeNS(NS, "minHeight") && !root.hasAttributeNS(NS, "minWidth") &&
            !root.hasAttributeNS(NS, "text")
    }
    require(up !== down && validate(up, "up") && validate(down, "down")) {
        "Native mention jump layout changed or is ambiguous"
    }
    for (root in listOf(up, down)) {
        root.setAttributeNS(NS, "android:textSize", "14sp")
        root.setAttributeNS(NS, "android:minWidth", "48dp")
        root.setAttributeNS(NS, "android:minHeight", "48dp")
    }
}

val readableMentionJumpPatch = patch(
    name = "Readable Mention Jump Buttons",
    description = "Makes the existing mention jump buttons easier to read and tap. Select when patching.",
    default = false,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("03 · Studios & Productivity")
    execute {
        document("res/layout/chat_btn_jump_mention_up.xml").use { up ->
            document("res/layout/chat_btn_jump_mention_down.xml").use { down ->
                scaleMentionJumpButtons(up.documentElement, down.documentElement)
            }
        }
        registerApplied(PatchId.READABLE_MENTION_JUMP_BUTTONS)
    }
}
