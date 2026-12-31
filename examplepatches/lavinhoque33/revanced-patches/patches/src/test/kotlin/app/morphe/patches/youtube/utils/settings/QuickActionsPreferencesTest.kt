/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-30
 */

package app.morphe.patches.youtube.utils.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class QuickActionsPreferencesTest {
    @Test
    fun excludedFullscreenLeavesNoOrphanControls() = checkTree(fullscreen = false, opacity = false)

    @Test
    fun missingHookKeepsOtherQuickActions() = checkTree(fullscreen = true, opacity = false)

    @Test
    fun mountedDrawableHookAddsOpacityImmediatelyBeforeTopMargin() = checkTree(fullscreen = true, opacity = true)

    private fun checkTree(fullscreen: Boolean, opacity: Boolean) {
        val markers = buildList {
            add("PREFERENCE_SCREEN: PLAYER")
            if (fullscreen) add("SETTINGS: FULLSCREEN_COMPONENTS")
            if (opacity) add("SETTINGS: QUICK_ACTIONS_OPACITY")
        }
        val template = requireNotNull(javaClass.getResourceAsStream("/youtube/settings/xml/revanced_prefs.xml"))
            .bufferedReader().use { it.readText() }
        val xml = ResourceUtils.enablePreferences(template, markers.toTypedArray())
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        val nodes = document.getElementsByTagName("*")
        val elements = (0 until nodes.length).map { nodes.item(it) as Element }
        fun keyed(key: String) = elements.filter { it.getAttribute("android:key") == key }

        val screens = keyed("revanced_preference_screen_fullscreen")
        val margins = keyed("revanced_quick_actions_top_margin")
        val sliders = keyed("revanced_quick_actions_background_opacity")
        assertEquals(if (fullscreen) 1 else 0, screens.size)
        assertEquals(screens.size, margins.size)
        assertEquals(if (opacity) 1 else 0, sliders.size)
        if (!fullscreen) return

        val category = margins.single().parentNode as Element
        assertEquals("@string/revanced_preference_category_quick_actions", category.getAttribute("android:title"))
        assertEquals(screens.single(), category.parentNode)
        val controls = elements.filter { it.parentNode == category }
        val marginIndex = controls.indexOf(margins.single())
        if (opacity) {
            assertEquals(sliders.single(), controls[marginIndex - 1])
            assertEquals("app.morphe.extension.shared.settings.preference.SliderPreference", sliders.single().tagName)
        }
        val precedingSwitch = keyed("revanced_hide_quick_actions_open_playlist_button").single()
        assertEquals(precedingSwitch, controls[marginIndex - 1 - sliders.size])
    }
}
