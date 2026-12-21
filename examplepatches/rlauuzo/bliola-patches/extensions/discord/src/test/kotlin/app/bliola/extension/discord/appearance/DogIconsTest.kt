// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.appearance

import kotlin.test.Test
import kotlin.test.assertEquals

class DogIconsTest {
    private val entries = setOf("main.MainDefault", "main.MainDefaultDog", "main.MainPastel")

    private fun shown(entry: String, dogs: Boolean) = entryToShow(entry, entries, dogs)

    @Test
    fun `swaps an icon for its dog and back`() {
        assertEquals("main.MainDefaultDog", shown("main.MainDefault", dogs = true))
        assertEquals("main.MainDefault", shown("main.MainDefaultDog", dogs = false))
    }

    @Test
    fun `keeps an icon that already shows as chosen`() {
        assertEquals("main.MainDefaultDog", shown("main.MainDefaultDog", dogs = true))
        assertEquals("main.MainDefault", shown("main.MainDefault", dogs = false))
    }

    // Naming an entry the app lacks would make Android throw as Discord starts.
    @Test
    fun `keeps Discord's icon when it has no dog`() {
        assertEquals("main.MainPastel", shown("main.MainPastel", dogs = true))
    }

    // Use Bliola icons also puts the dog on the notification icons, which only the default icon should keep.
    @Test
    fun `gives notifications the logo of the app icon`() {
        assertEquals("dog_", notificationPrefix("main.MainGalaxyDog"))
        assertEquals("discord_", notificationPrefix("main.MainGalaxy"))
        assertEquals(null, notificationPrefix("main.MainDefault"))
    }
}
