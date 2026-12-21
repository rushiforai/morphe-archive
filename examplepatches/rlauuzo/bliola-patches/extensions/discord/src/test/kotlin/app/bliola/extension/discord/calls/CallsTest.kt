// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.calls

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Timing
import app.reseam.discord.phoenix.host.Voice
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.BeforeClass

class CallsTest {
    /** Whether Java gets Phoenix's timer of [delay] ms. */
    private fun timerSet(delay: Long) = Host.invoke(FakeDiscord.phoenixCall(Timing.Set, Timing.Set(3, delay, null))) != null

    @Test
    fun `forgets a call whose end the last session missed when a new session starts`() {
        board.set(callIdleSwitch, true)
        try {
            FakeDiscord.received("CALL_CREATE", """{"channel_id":"6"}""")
            assertFalse(timerSet(180_000))
            FakeDiscord.received("READY", "{}")
            assertTrue(timerSet(180_000))
        } finally {
            board.set(callIdleSwitch, false)
        }
    }

    @Test
    fun `drops only the three minute timer, only during a call, from when the switch turns on`() {
        // The call starts with the switch off, and the switch turns on mid-call.
        FakeDiscord.received("CALL_CREATE", """{"channel_id":"5"}""")
        assertTrue(timerSet(180_000))
        board.set(callIdleSwitch, true)
        try {
            assertFalse(timerSet(180_000))
            assertTrue(timerSet(5_000))

            FakeDiscord.received("CALL_DELETE", """{"channel_id":"5"}""")
            assertTrue(timerSet(180_000))
        } finally {
            board.set(callIdleSwitch, false)
        }
    }

    // Unit tests run as Android version 0.
    @Test
    fun `keeps DM calls phone calls below Android 12, where the phone mic cannot work`() {
        board.set(phoneMicSwitch, true)
        try {
            val ring = FakeDiscord.phoenixCall(Voice.Ring, Voice.Ring(systemCallExperiment = false, nativePhoneIntegration = true))

            assertContentEquals(ring.copyOf(), Host.invoke(ring))
        } finally {
            board.set(phoneMicSwitch, false)
        }
    }

    companion object {
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var callIdleSwitch: Switch
        private lateinit var phoneMicSwitch: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            callIdleSwitch = board.add("disableCallIdle", "Calls", "Disable call idle", "", default = false, Applies.AT_ONCE)
                .also(::disableCallIdle)
            phoneMicSwitch = board.add("phoneMicWithBluetooth", "Calls", "Phone mic with Bluetooth", "", default = false, Applies.AT_ONCE)
                .also(::phoneMicWithBluetooth)
        }
    }
}
