// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.appearance

import app.morphe.util.asSequence
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import org.w3c.dom.Element

class DogIconsTest {
    // A second entry that is on would put Discord in the launcher twice.
    @Test
    fun `adds a dog beside each icon's entry without turning it on`() {
        val aliases = DOG_ICONS.joinToString("") {
            """<activity-alias android:name="com.discord.main.${it.entry}" android:enabled="${it.entry == "MainDefault"}" />"""
        }
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse("<manifest><application>$aliases</application></manifest>".byteInputStream())

        addDogEntries(manifest)

        val entries = manifest.getElementsByTagName("activity-alias").asSequence().map { it as Element }.toList()
        assertEquals(
            DOG_ICONS.flatMap { listOf("com.discord.main.${it.entry}", "com.discord.main.${it.entry}Dog") },
            entries.map { it.getAttribute("android:name") }
        )
        assertEquals(
            listOf("com.discord.main.MainDefault"),
            entries.filter { it.getAttribute("android:enabled") == "true" }.map { it.getAttribute("android:name") }
        )
    }
}
