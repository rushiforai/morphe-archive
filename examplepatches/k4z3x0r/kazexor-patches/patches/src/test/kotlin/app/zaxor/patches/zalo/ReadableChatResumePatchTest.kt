/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.SupportedAbi
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReadableChatResumePatchTest {
    private val ns = "http://schemas.android.com/apk/res/android"
    private val stock = """
        <com.zing.zalo.ui.chat.widget.jumpbutton.WhereLeftJumpFloatingView
            xmlns:android="$ns" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:gravity="center_vertical" android:orientation="horizontal" android:background="@drawable/pill">
            <ImageView android:layout_width="36dp" android:layout_height="36dp" android:src="@drawable/arrow" />
            <com.zing.zalo.ui.widget.RobotoTextView android:id="@id/tv_content"
                android:layout_width="wrap_content" android:layout_height="36.0dip"
                android:text="@string/str_where_left_jump" android:layout_marginEnd="8dp" />
        </com.zing.zalo.ui.chat.widget.jumpbutton.WhereLeftJumpFloatingView>
    """.trimIndent()
    private fun parse(xml: String) = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray())).documentElement
    private fun Element.attr(name: String) = getAttributeNS(ns, name)

    @Test fun expandsTargetAndTextWhileRetainingNativeLabelAndIcon() {
        val root = parse(stock)
        makeChatResumeButtonReadable(root)
        val icon = root.getElementsByTagName("ImageView").item(0) as Element
        val label = root.getElementsByTagName("com.zing.zalo.ui.widget.RobotoTextView").item(0) as Element
        assertEquals("48dp", root.attr("minHeight"))
        assertEquals("48dp", root.attr("minWidth"))
        assertEquals("@drawable/pill", root.attr("background"))
        assertEquals("wrap_content", label.attr("layout_height"))
        assertEquals("6dp", label.attr("paddingTop"))
        assertEquals("6dp", label.attr("paddingBottom"))
        assertEquals("8dp", label.attr("layout_marginEnd"))
        assertEquals("@string/str_where_left_jump", label.attr("text"))
        assertEquals("@id/tv_content", label.attr("id"))
        assertEquals("no", icon.attr("importantForAccessibility"))
        assertEquals("@drawable/arrow", icon.attr("src"))
    }

    @Test fun rejectsWrongLabelAnInteractiveIconAndUnexpectedHeightWithoutMutation() {
        val samples = listOf(stock.replace("@string/str_where_left_jump", "@string/other"),
            stock.replace("<ImageView ", "<ImageView android:onClick=\"open\" "),
            stock.replace("36.0dip", "40dp"))
        for (sample in samples) {
            val root = parse(sample)
            val original = root.cloneNode(true)
            assertFailsWith<IllegalArgumentException> { makeChatResumeButtonReadable(root) }
            assertTrue(root.isEqualNode(original))
        }
    }

    @Test fun isIndependentAndRetainsStockSdk() {
        assertFalse(readableChatResumePatch.default)
        assertTrue(readableChatResumePatch.dependencies.isEmpty())
        val targets = checkNotNull(readableChatResumePatch.compatibility).single().targets
        assertEquals(3, targets.size)
        assertEquals(32, targets.single { it.version == "26.12.01" }.minSdk)
        val preview = targets.single { it.version == "26.12.02" }
        assertEquals(29, preview.minSdk)
        assertTrue(preview.isExperimental)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 261202903), preview.versionCodes)
        val r1 = targets.single { it.version == "26.12.02.r1" }
        assertEquals(24, r1.minSdk)
        assertTrue(r1.isExperimental)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 261202911), r1.versionCodes)
    }
}
