/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08.
 */

package app.morphe.patches.music.layout.visual

import app.morphe.util.buildPreferenceIconRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.abs

/** Music's own row and icon frame (`preference_material.xml`, `image_frame.xml` of YouTube Music 6.20 to 9.40). */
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
    <RelativeLayout android:paddingTop="16.0dp" android:paddingBottom="16.0dp" android:layout_width="0.0dp"
        android:layout_height="wrap_content" android:layout_weight="1.0">
        <TextView android:id="@android:id/title"
            android:layout_width="wrap_content" android:layout_height="wrap_content" />
        <TextView android:id="@android:id/summary"
            android:layout_width="wrap_content" android:layout_height="wrap_content" />
    </RelativeLayout>
    <LinearLayout android:id="@android:id/widget_frame" android:paddingLeft="16.0dp" android:paddingRight="0.0dp"
        android:layout_width="wrap_content" android:layout_height="match_parent"
        android:paddingStart="16.0dp" android:paddingEnd="0.0dp" />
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

/** The label start Music's native row has today, whatever the icon size. */
private const val NATIVE_LABEL_INSET_DP = 80

/** Glyph ink measured on the rvxtest emulator: right of a stock-size 24 dp icon, and of the 48 dp regular box. */
private const val STOCK_GLYPH_RIGHT_INSET_DP = 3.0
private const val BOX_GLYPH_RIGHT_INSET_DP = 17.9

class IconRowLayoutTest {
    private val combinations = listOf(
        Triple(false, false, "regular native row"),
        Triple(false, true, "regular RVX row"),
        Triple(true, false, "stock-size native row"),
        Triple(true, true, "stock-size RVX row"),
    )

    @Test
    fun labelIsCloserToTheIconThanMusicsNativeRowAndTheIconStaysPut() {
        combinations.forEach { (stockSize, rvxRow, name) ->
            val geometry = iconRowGeometry(stockSize, rvxRow)

            assertTrue("$name label inset ${geometry.titleInsetDp}", geometry.titleInsetDp < NATIVE_LABEL_INSET_DP)
            // The native list and the stock-size RVX rows start their icon at Music's 24 dp row padding.
            // Regular RVX rows used the framework row, which starts it 4 dp earlier.
            val expectedIconStart = if (rvxRow && !stockSize) 20 else 24
            assertEquals("$name icon start", expectedIconStart, geometry.paddingStartDp)
        }
    }

    @Test
    fun glyphToLabelGapMatchesYouTubeSettingsInEveryStyle() {
        combinations.forEach { (stockSize, rvxRow, name) ->
            val geometry = iconRowGeometry(stockSize, rvxRow)
            val glyphInset = if (stockSize) STOCK_GLYPH_RIGHT_INSET_DP else BOX_GLYPH_RIGHT_INSET_DP

            val gapDp = geometry.titleInsetDp - (geometry.paddingStartDp + geometry.iconSizeDp - glyphInset)

            // YouTube's native settings measure 19.3 dp, Music's native row 25.9 dp (regular) and 35 dp (stock size).
            assertTrue("$name gap $gapDp", abs(gapDp - 21.0) <= 1.0)
        }
    }

    @Test
    fun iconRowKeepsTheIconViewAndTheTextBlock() {
        combinations.forEach { (stockSize, rvxRow, name) ->
            val geometry = iconRowGeometry(stockSize, rvxRow)
            val row = parse(MATERIAL_ROW)

            buildPreferenceIconRow(
                row,
                parse(ICON_FRAME),
                geometry.paddingStartDp,
                geometry.titleInsetDp,
                geometry.iconSizeDp,
                keepAppIconView = !stockSize,
            )

            val root = row.documentElement
            val frame = elementWithId(root, "@android:id/icon_frame")
            val icon = elementWithId(root, "@android:id/icon")

            if (stockSize) {
                // The stock-size glyph is drawn in a fixed 24 dp view.
                assertEquals("$name icon view", "ImageView", icon.tagName)
                assertEquals("$name icon width", "24dp", icon.getAttribute("android:layout_width"))
                assertEquals("$name icon height", "24dp", icon.getAttribute("android:layout_height"))
            } else {
                // The app's own view stays, so any icon up to its 48 dp limit is drawn at its own size.
                assertEquals("$name icon view", "androidx.preference.internal.PreferenceImageView", icon.tagName)
                assertEquals("$name icon width", "wrap_content", icon.getAttribute("android:layout_width"))
                assertEquals("$name icon limit", "48.0dp", icon.getAttribute("app:maxWidth"))
            }

            val frameWidth = dp(frame.getAttribute("android:layout_width"))
            assertEquals("$name label start", geometry.titleInsetDp, geometry.paddingStartDp + frameWidth)
            assertTrue("$name icon fits the frame", frameWidth >= geometry.iconSizeDp)

            // The frame replaces the include, in front of the text, and nothing else of the row is lost.
            assertEquals(0, root.getElementsByTagName("include").length)
            assertSame(frame, root.getElementsByTagName("*").item(0))
            listOf("title", "summary", "widget_frame").forEach { id ->
                assertNotNull("$name $id", elementWithId(root, "@android:id/$id"))
            }
        }
    }

    @Test
    fun rowPaddingStaysRelativeSoRightToLeftMirrors() {
        val geometry = iconRowGeometry(stockIconSize = false, rvxRow = false)
        val row = parse(MATERIAL_ROW)

        buildPreferenceIconRow(
            row,
            parse(ICON_FRAME),
            geometry.paddingStartDp,
            geometry.titleInsetDp,
            geometry.iconSizeDp,
        )

        val root = row.documentElement
        // The end padding of the row still follows the theme, and the start padding has both spellings.
        assertEquals("24dp", root.getAttribute("android:paddingStart"))
        assertEquals("24dp", root.getAttribute("android:paddingLeft"))
        assertEquals("?android:listPreferredItemPaddingEnd", root.getAttribute("android:paddingEnd"))

        val frame = elementWithId(root, "@android:id/icon_frame")
        assertEquals("0dp", frame.getAttribute("android:paddingEnd"))
        assertEquals("0dp", frame.getAttribute("android:paddingRight"))
        assertEquals("start|center", frame.getAttribute("android:gravity"))
    }

    @Test
    fun rowThatLeavesNoRoomForTheIconIsRejectedInsteadOfClipping() {
        assertThrows(IllegalArgumentException::class.java) {
            buildPreferenceIconRow(parse(MATERIAL_ROW), parse(ICON_FRAME), 24, 60, 48)
        }
    }

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.trim().byteInputStream())

    private fun dp(value: String): Int = value.removeSuffix("dp").toInt()

    private fun elementWithId(root: Element, id: String): Element {
        val all = root.getElementsByTagName("*")
        return (0 until all.length).map { all.item(it) as Element }.first { it.getAttribute("android:id") == id }
    }
}
