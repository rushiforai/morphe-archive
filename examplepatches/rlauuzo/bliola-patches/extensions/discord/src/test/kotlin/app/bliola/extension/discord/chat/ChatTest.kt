// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import kotlin.test.Test
import kotlin.test.assertEquals

class ChatTest {
    @Test
    fun `adds seconds to a 12-hour clock Discord sets with a narrow space`() {
        val clocks = listOf("1:05 PM" to "1:05:42 PM", "13:05" to "13:05:42")
        assertEquals("Today at 1:05:42 PM", withSeconds("Today at 1:05\u202FPM", clocks))
    }

    @Test
    fun `adds seconds to the clock after a date that holds the same digits`() {
        val clocks = listOf("1.05 ap." to "1.05.42 ap.", "1.05" to "1.05.42")
        assertEquals("11.05.2026 klo 1.05.42", withSeconds("11.05.2026 klo 1.05", clocks))
    }

    @Test
    fun `leaves a date alone when it only holds the clock's digits`() {
        val clocks = listOf("1.05" to "1.05.42", "01.05" to "01.05.42")
        listOf("21.05.2026", "1.05.2026", "01.05.2026").forEach { assertEquals(it, withSeconds(it, clocks)) }
    }

    @Test
    fun `adds seconds to the clock before a date that starts with the same digits`() {
        assertEquals("1.05.42 1.05.2026", withSeconds("1.05 1.05.2026", listOf("1.05" to "1.05.42")))
    }
}
