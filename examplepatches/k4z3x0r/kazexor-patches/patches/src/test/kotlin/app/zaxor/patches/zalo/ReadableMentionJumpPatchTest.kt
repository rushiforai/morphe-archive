/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ReadableMentionJumpPatchTest {
    companion object {
        @JvmStatic fun main(args: Array<String>) {
            ReadableMentionJumpPatchTest().apply {
                bothScaleAndKeepTheirDirection()
                refusesDriftBeforeEitherEdit()
            }
            println("ReadableMentionJump: PASS (2 fixture tests)")
        }
    }

    private val ns = "http://schemas.android.com/apk/res/android"
    private fun view(direction: String): Element = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse("""
        <com.zing.zalo.ui.widget.RobotoTextView xmlns:android="$ns" android:layout_width="wrap_content"
            android:layout_height="wrap_content" android:textSize="@dimen/f0"
            android:drawableStart="@drawable/ic_chevron_double_${direction}_line_24" android:drawablePadding="6dp"/>
        """.trimIndent().byteInputStream()).documentElement

    @Test fun bothScaleAndKeepTheirDirection() {
        val up = view("up")
        val down = view("down")
        scaleMentionJumpButtons(up, down)
        for ((root, direction) in listOf(up to "up", down to "down")) {
            assertEquals("14sp", root.getAttributeNS(ns, "textSize"))
            assertEquals("48dp", root.getAttributeNS(ns, "minWidth"))
            assertEquals("48dp", root.getAttributeNS(ns, "minHeight"))
            assertEquals("wrap_content", root.getAttributeNS(ns, "layout_height"))
            assertEquals("@drawable/ic_chevron_double_${direction}_line_24", root.getAttributeNS(ns, "drawableStart"))
            assertEquals("6dp", root.getAttributeNS(ns, "drawablePadding"))
        }
    }

    @Test fun refusesDriftBeforeEitherEdit() {
        val up = view("up")
        val widerStockView = view("down").apply { setAttributeNS(ns, "android:minWidth", "64dp") }
        for (bad in listOf(view("up"), view("down").apply { setAttributeNS(ns, "android:minHeight", "99dp") }, widerStockView, up)) {
            assertFailsWith<IllegalArgumentException> { scaleMentionJumpButtons(up, bad) }
            assertEquals("@dimen/f0", up.getAttributeNS(ns, "textSize"))
            assertEquals("", up.getAttributeNS(ns, "minHeight"))
            assertEquals("", up.getAttributeNS(ns, "minWidth"))
        }
        assertEquals("64dp", widerStockView.getAttributeNS(ns, "minWidth"))
    }
}
