/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-15.
 */

package app.morphe.patches.youtube.player.icons

import app.morphe.patches.shared.layout.branding.IconBounds
import app.morphe.patches.shared.layout.branding.vectorPathBounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class GhostAndDelayIconGeometryTest {
    @Test
    fun switchingGhostModeDoesNotResizeOrMoveTheGlyph() {
        for (style in listOf("", "_bold")) {
            val off = artworkBounds("ghostplay/drawable/morphe_ghost_play_button_off$style.xml")
            val on = artworkBounds("ghostplay/drawable/morphe_ghost_play_button_on$style.xml")

            assertEquals(off.left, on.left, 0.65)
            assertEquals(off.top, on.top, 0.65)
            assertEquals(off.right, on.right, 0.65)
            assertEquals(off.bottom, on.bottom, 0.65)
        }
    }

    @Test
    fun bothDelayIconsLeaveClearSpaceAroundTheStopwatch() {
        val directory = "youtube/videodelaybutton/drawable"
        val thin = artworkBounds("$directory/morphe_video_delay_button.xml")
        val bold = artworkBounds("$directory/morphe_video_delay_button_bold.xml")

        for (bounds in listOf(thin, bold)) {
            assertTrue("The stopwatch should fit the top action row", bounds.bottom - bounds.top in 17.0..20.0)
            assertTrue("The stopwatch should not fill the button", bounds.right - bounds.left in 14.0..18.0)
            assertEquals(12.0, (bounds.left + bounds.right) / 2, 0.25)
        }
        assertEquals(thin.bottom - thin.top, bold.bottom - bold.top, 0.5)
    }

    private fun artworkBounds(resource: String): IconBounds {
        val input = checkNotNull(javaClass.getResourceAsStream("/$resource")) { resource }
        val document = input.use { DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it) }
        val vector = document.getElementsByTagName("vector").item(0) as Element
        val width = vector.getAttribute("android:width").removeSuffix("dp").toDouble()
        val height = vector.getAttribute("android:height").removeSuffix("dp").toDouble()
        val scaleX = width / vector.number("viewportWidth")
        val scaleY = height / vector.number("viewportHeight")
        val bounds = IconBounds()
        val paths = vector.getElementsByTagName("path")

        for (index in 0 until paths.length) {
            val path = paths.item(index) as Element
            val pathBounds = checkNotNull(vectorPathBounds(path.getAttribute("android:pathData"))) { resource }
            val halfStroke = path.number("strokeWidth") / 2
            for ((x, y) in listOf(
                (pathBounds.left - halfStroke) to (pathBounds.top - halfStroke),
                (pathBounds.right + halfStroke) to (pathBounds.bottom + halfStroke),
            )) {
                bounds.include(
                    scaledPosition(path, x, "X") * scaleX,
                    scaledPosition(path, y, "Y") * scaleY,
                )
            }
        }
        return bounds
    }

    private fun scaledPosition(path: Element, value: Double, axis: String): Double {
        var position = value
        var group = path.parentNode as Element
        while (group.tagName == "group") {
            val pivot = group.number("pivot$axis")
            position = (position - pivot) * group.number("scale$axis", 1.0) + pivot + group.number("translate$axis")
            group = group.parentNode as Element
        }
        return position
    }

    private fun Element.number(attribute: String, default: Double = 0.0): Double =
        getAttribute("android:$attribute").toDoubleOrNull() ?: default
}
