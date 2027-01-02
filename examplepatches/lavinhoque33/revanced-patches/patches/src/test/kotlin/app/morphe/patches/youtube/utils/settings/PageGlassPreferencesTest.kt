/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class PageGlassPreferencesTest {
    @Test
    fun independentPageSurfacesSurviveWithoutNavigationAndExcludedOnesDisappear() {
        val template = requireNotNull(javaClass.getResourceAsStream("/youtube/settings/xml/revanced_prefs.xml"))
            .bufferedReader().use { it.readText() }
        val builder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val surfaces = mapOf(
            "GLASS_TOP_BAR" to "top_bar",
            "GLASS_REFRESH_INDICATOR" to "refresh_indicator",
            "MINIPLAYER_TAB_GLASS" to "miniplayer_tab",
        )
        for (enabled in surfaces.keys + "none") {
            val markers = buildList {
                add("PREFERENCE_SCREEN: GENERAL")
                if (enabled == "MINIPLAYER_TAB_GLASS") {
                    add("PREFERENCE_SCREEN: PLAYER")
                    add("SETTINGS: MINIPLAYER_COMPONENTS")
                }
                if (enabled in surfaces) add("SETTINGS: $enabled")
            }
            val xml = ResourceUtils.enablePreferences(template, markers.toTypedArray())
            val root = builder.parse(xml.byteInputStream()).documentElement
            pruneLiquidGlassSettings(root)
            arrangeYouTubeSettings(root)
            val nodes = root.getElementsByTagName("*")
            val keys = (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:key") }
            assertEquals(enabled in surfaces, "morphe_liquid_glass_screen" in keys)
            assertEquals(enabled == "GLASS_TOP_BAR", "morphe_top_bar_glass_opacity" in keys)
            for ((patch, name) in surfaces) {
                assertEquals(enabled == patch, "morphe_${name}_glass" in keys)
                assertEquals(enabled == patch, "morphe_liquid_glass_$name" in keys)
            }
        }
    }
}
