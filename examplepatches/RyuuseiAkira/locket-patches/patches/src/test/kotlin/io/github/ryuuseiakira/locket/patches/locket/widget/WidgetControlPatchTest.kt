// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/widget/WidgetControlPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for WidgetControlPatch

package io.github.ryuuseiakira.locket.patches.locket.widget

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WidgetControlPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Widget refresh control", widgetControlPatch.name)
        assertTrue(widgetControlPatch.default)
        assertEquals("com.locket.Locket", widgetControlPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in widgetControlPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in widgetControlPatch.dependencies)
        assertEquals(15, widgetControlPatch.options["refreshIntervalMinutes"]?.default)
        assertEquals(false, widgetControlPatch.options["stealthOpen"]?.default)
    }
}
