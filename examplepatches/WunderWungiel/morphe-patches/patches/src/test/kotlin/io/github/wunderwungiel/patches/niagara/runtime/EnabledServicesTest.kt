package io.github.wunderwungiel.patches.niagara.runtime

import kotlin.test.*

class EnabledServicesTest {
    private val app = "bitpit.launcher"
    private val service = "bitpit.launcher.lock_screen.LockScreenService"
    private val own = "$app/$service"
    private val other = "org.kde.kdeconnect_tp/org.kde.kdeconnect.KdeConnectAccessibilityService"

    @Test
    fun `turning the service off and on keeps the services of other apps`() {
        val off = EnabledServices.without("$own:$other", app, service)
        assertEquals(other, off)
        assertEquals("$other:$own", EnabledServices.with(off, app, service))
    }

    @Test
    fun `an enabled service is not added twice`() {
        assertEquals("$own:$other", EnabledServices.with("$own:$other", app, service))
    }

    @Test
    fun `an empty or missing list works`() {
        for (list in listOf(null, "")) {
            assertFalse(EnabledServices.contains(list, app, service))
            assertEquals("", EnabledServices.without(list, app, service))
            assertEquals(own, EnabledServices.with(list, app, service))
        }
    }

    @Test
    fun `the short form counts and similar services do not`() {
        assertTrue(EnabledServices.contains("$other:$app/.lock_screen.LockScreenService", app, service))
        for (similar in listOf("$app.beta/$service", "$app/${service}2", app)) {
            assertFalse(EnabledServices.contains(similar, app, service))
            assertEquals(similar, EnabledServices.without(similar, app, service))
        }
    }
}
