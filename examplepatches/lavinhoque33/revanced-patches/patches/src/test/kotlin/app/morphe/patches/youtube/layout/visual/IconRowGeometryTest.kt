/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.visual

import app.morphe.util.buildPreferenceIconRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

/** YouTube's own row and icon frame (`preference_material.xml`, `image_frame.xml` of YouTube 20.05 to 21.41). */
private const val MATERIAL_ROW = """
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:gravity="center_vertical" android:background="?android:selectableItemBackground"
    android:paddingLeft="?android:listPreferredItemPaddingLeft"
    android:paddingRight="?android:listPreferredItemPaddingRight"
    android:clipToPadding="false" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:baselineAligned="false" android:minHeight="?android:listPreferredItemHeightSmall"
    android:paddingStart="?android:listPreferredItemPaddingStart"
    android:paddingEnd="?android:listPreferredItemPaddingEnd">
    <include layout="@layout/image_frame" />
    <RelativeLayout android:layout_width="0.0dp" android:layout_height="wrap_content" android:layout_weight="1.0">
        <TextView android:id="@android:id/title"
            android:layout_width="wrap_content" android:layout_height="wrap_content" />
    </RelativeLayout>
</LinearLayout>
"""

private const val ICON_FRAME = """
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:gravity="start|center" android:orientation="horizontal" android:id="@id/icon_frame"
    android:paddingLeft="0.0dp" android:paddingTop="4.0dp" android:paddingRight="8.0dp" android:paddingBottom="4.0dp"
    android:layout_width="wrap_content" android:layout_height="wrap_content" android:minWidth="56.0dp"
    android:paddingStart="0.0dp" android:paddingEnd="8.0dp">
    <androidx.preference.internal.PreferenceImageView android:id="@android:id/icon"
        android:layout_width="wrap_content" android:layout_height="wrap_content"
        app:maxHeight="48.0dp" app:maxWidth="48.0dp" />
</LinearLayout>
"""

class IconRowGeometryTest {
    @Test
    fun regularAndBoldIconsAreCenteredOnTheStockIconAndShareItsLabelStart() {
        val stock = stockIconRowGeometry()
        val regular = regularIconRowGeometry()

        val stockCenter = stock.paddingStartDp + stock.iconSizeDp / 2
        val regularCenter = regular.paddingStartDp + regular.iconSizeDp / 2

        assertEquals(stockCenter, regularCenter)
        assertEquals(stock.titleInsetDp, regular.titleInsetDp)
    }

    @Test
    fun regularRowKeepsTheAppIconViewAndStartsTheLabelWhereTheStockRowDoes() {
        val regular = regularIconRowGeometry()
        val row = parse(MATERIAL_ROW)

        buildPreferenceIconRow(
            row,
            parse(ICON_FRAME),
            regular.paddingStartDp,
            regular.titleInsetDp,
            regular.iconSizeDp,
            keepAppIconView = true,
        )

        val root = row.documentElement
        val frame = elementWithId(root, "@android:id/icon_frame")
        val icon = elementWithId(root, "@android:id/icon")

        val frameWidth = frame.getAttribute("android:layout_width").removeSuffix("dp").toInt()
        assertEquals(stockIconRowGeometry().titleInsetDp, regular.paddingStartDp + frameWidth)
        assertTrue("The 48 dp icon fits the frame", frameWidth >= regular.iconSizeDp)
        assertEquals("androidx.preference.internal.PreferenceImageView", icon.tagName)
    }

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.trim().byteInputStream())

    private fun elementWithId(root: Element, id: String): Element {
        val all = root.getElementsByTagName("*")
        return (0 until all.length).map { all.item(it) as Element }.first { it.getAttribute("android:id") == id }
    }
}
