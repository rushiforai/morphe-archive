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

class ReadablePhotoSelectionCountPatchTest {
    private val ns = "http://schemas.android.com/apk/res/android"
    private val stock = """
        <RelativeLayout xmlns:android="$ns" android:tag="layout/media_picker_view_0">
            <FrameLayout android:id="@id/bottom_controls" android:layout_alignParentBottom="true">
                <com.zing.zalo.ui.widget.RobotoTextView android:id="@+id/selected_photo_count_text"
                    android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="@dimen/f0"/>
            </FrameLayout>
            <FrameLayout android:id="@id/send_layout" android:clickable="true"/>
        </RelativeLayout>
    """.trimIndent()
    private fun parse(xml: String): Element = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray())).documentElement

    @Test fun changesOnlyCountTextSize() {
        val root = parse(stock)
        scalePhotoSelectionCount(root)
        assertTrue(root.isEqualNode(parse(stock.replace("@dimen/f0", "14sp"))))
    }

    @Test fun rejectsAmbiguousOrChangedBindingWithoutMutation() {
        val samples = listOf(stock.replace("@dimen/f0", "16sp"), stock.replace("@id/send_layout", "@id/other"),
            stock.replace("wrap_content\" android:textSize", "48dp\" android:textSize"),
            stock.replace("</FrameLayout>", "<View android:id=\"@id/selected_photo_count_text\"/></FrameLayout>"))
        for (sample in samples) {
            val root = parse(sample)
            val before = root.cloneNode(true)
            assertFailsWith<IllegalArgumentException> { scalePhotoSelectionCount(root) }
            assertTrue(root.isEqualNode(before))
        }
    }

    @Test fun isOptInAndIndependent() {
        assertFalse(readablePhotoSelectionCountPatch.default)
        assertTrue(readablePhotoSelectionCountPatch.dependencies.isEmpty())
        val targets = checkNotNull(readablePhotoSelectionCountPatch.compatibility).single().targets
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
