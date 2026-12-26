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

class AccessibleShareActionsPatchTest {
    private val ns = "http://schemas.android.com/apk/res/android"
    private val stock = """
        <LinearLayout xmlns:android="$ns">
          <com.zing.zalo.ui.widget.CustomRelativeLayout>
            <FrameLayout>
              <ImageButton android:id="@id/btn_retry" android:src="@drawable/retry" android:visibility="gone"/>
              <com.androidquery.util.RecyclingImageView android:id="@+id/floating_btn_send" android:layout_height="48.0dip"/>
            </FrameLayout>
            <com.zing.zalo.ui.widget.RobotoTextView android:id="@id/btn_continue" android:textSize="14dp"
                android:text="@string/continue_text" android:layout_height="wrap_content"/>
          </com.zing.zalo.ui.widget.CustomRelativeLayout>
        </LinearLayout>
    """.trimIndent()

    private fun parse(xml: String): Element = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray())).documentElement

    @Test fun addsStockDescriptionsAndScalesContinueWithoutChangingVisibilityOrIdentifiers() {
        val root = parse(stock)
        labelShareActions(root)
        val retry = root.getElementsByTagName("ImageButton").item(0) as Element
        val send = root.getElementsByTagName("com.androidquery.util.RecyclingImageView").item(0) as Element
        val finish = root.getElementsByTagName("com.zing.zalo.ui.widget.RobotoTextView").item(0) as Element
        assertEquals("@string/str_retry", retry.getAttributeNS(ns, "contentDescription"))
        assertEquals("gone", retry.getAttributeNS(ns, "visibility"))
        assertEquals("@string/str_send", send.getAttributeNS(ns, "contentDescription"))
        assertEquals("@+id/floating_btn_send", send.getAttributeNS(ns, "id"))
        assertEquals("14sp", finish.getAttributeNS(ns, "textSize"))
        assertEquals("@string/continue_text", finish.getAttributeNS(ns, "text"))
    }

    @Test fun rejectsDriftWithoutPartialChanges() {
        val samples = listOf(stock.replace("<ImageButton", "<ImageButton android:contentDescription=\"Already labeled\""),
            stock.replace("14dp", "16dp"), stock.replace("</FrameLayout>",
                "<View android:id=\"@id/floating_btn_send\"/></FrameLayout>"))
        for (sample in samples) {
            val root = parse(sample)
            val before = root.cloneNode(true)
            assertFailsWith<IllegalArgumentException> { labelShareActions(root) }
            assertTrue(root.isEqualNode(before))
        }
    }

    @Test fun remainsIndependentAndRequiresTheStockSdk() {
        assertFalse(accessibleShareActionsPatch.default)
        assertTrue(accessibleShareActionsPatch.dependencies.isEmpty())
        val targets = checkNotNull(accessibleShareActionsPatch.compatibility).single().targets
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
