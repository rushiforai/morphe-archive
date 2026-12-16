package me.toidicakhia.patches.netmonster

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NetMonsterFixGoogleMapsPatchTest {
    @Test
    fun `mapsApiKey option rejects newlines and control characters`() {
        @Suppress("UNCHECKED_CAST")
        val opt = netMonsterFixGoogleMapsPatch.options["mapsApiKey"] as Option<String>
        try {
            opt.value = ""
            opt.value = "AIzaSyExampleKey_123-456"
            assertEquals("AIzaSyExampleKey_123-456", opt.value)
            opt.value = """AIza"Sy\Key"""
            assertFailsWith<OptionException.ValueValidationException> {
                opt.value = "AIzaSyKey\ninjected"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                opt.value = "AIzaSyKey\rinjected"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                opt.value = "AIzaSyKey\tinjected"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                opt.value = "AIzaSyKey\u0000injected"
            }
        } finally {
            opt.reset()
        }
    }
}
