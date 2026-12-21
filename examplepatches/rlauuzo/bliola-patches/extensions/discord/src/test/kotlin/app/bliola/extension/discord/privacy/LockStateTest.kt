// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.privacy

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LockStateTest {
    private val lock = LockState()

    private fun start(now: Long, enabled: Boolean = true) = lock.onStarted(now, enabled)

    private fun stop(now: Long, recreating: Boolean = false) = lock.onStopped(now, recreating)

    @Test
    fun `a new process is locked until the user unlocks it`() {
        start(0)
        assertTrue(lock.locked)

        lock.unlock()
        assertFalse(lock.locked)
    }

    @Test
    fun `locks again only after the grace period away`() {
        start(0)
        lock.unlock()

        stop(1_000)
        start(1_000 + GRACE_PERIOD - 1)
        assertFalse(lock.locked)

        stop(100_000)
        start(100_000 + GRACE_PERIOD)
        assertTrue(lock.locked)
    }

    @Test
    fun `a short trip away from the lock does not open it`() {
        start(0)

        stop(1_000)
        start(2_000)

        assertTrue(lock.locked)
    }

    @Test
    fun `turning the lock on in the menu neither locks at once nor on a short trip away`() {
        start(0, enabled = false)
        assertFalse(lock.locked)

        stop(1_000)
        start(2_000, enabled = true)
        assertFalse(lock.locked)

        stop(3_000)
        start(3_000 + GRACE_PERIOD, enabled = true)
        assertTrue(lock.locked)
    }

    @Test
    fun `opens when the phone no longer has a screen lock to ask for`() {
        start(0)

        stop(1_000)
        start(2_000, enabled = false)

        assertFalse(lock.locked)
    }

    @Test
    fun `an activity over another, or one Android makes anew, is not a trip away`() {
        start(0)
        lock.unlock()

        start(1_000)
        stop(2_000)
        start(2_000 + GRACE_PERIOD)
        assertFalse(lock.locked)

        stop(50_000)
        stop(50_000, recreating = true)
        start(50_000 + GRACE_PERIOD)
        assertFalse(lock.locked)
    }
}
