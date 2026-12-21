// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeTest {
    @Test
    fun `follows the page, not the banner of the profile the button is on`() {
        assertEquals(Theme.DARK, Theme.of(listOf(null, 0xFFFEE75C, null, 0xFF111214), night = false))
    }

    @Test
    fun `tells Discord's themes apart by the page's color`() {
        assertEquals(Theme.ONYX, Theme.of(listOf(0xFF0A0A0C), night = false))
        assertEquals(Theme.LIGHT, Theme.of(listOf(0xFFFFFFFF), night = true))
        assertEquals(Theme.DARK, Theme.of(listOf(0xFF242429), night = false))
        assertEquals(Theme.ASH, Theme.of(listOf(0xFF393A41), night = false))
    }

    @Test
    fun `skips backgrounds that are not opaque`() {
        assertEquals(Theme.ONYX, Theme.of(listOf(0xFF000000, 0x80FFFFFF), night = false))
    }

    @Test
    fun `follows the system without an opaque background`() {
        assertEquals(Theme.DARK, Theme.of(listOf(null, 0x00000000), night = true))
        assertEquals(Theme.LIGHT, Theme.of(emptyList(), night = false))
    }
}
