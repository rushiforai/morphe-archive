// patches/src/test/kotlin/app/zaxor/patches/locket/widget/WidgetControlPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for WidgetControlPatch

package app.zaxor.patches.locket.widget

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WidgetControlPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Widget refresh control", widgetControlPatch.name)
        assertTrue(widgetControlPatch.default)
        assertEquals("com.locket.Locket", widgetControlPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in widgetControlPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in widgetControlPatch.dependencies)
        assertEquals(15, widgetControlPatch.options["refreshIntervalMinutes"]?.default)
        assertEquals(false, widgetControlPatch.options["stealthOpen"]?.default)
    }
}
