// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ZoomTapStopsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ZoomTapStopsPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.hermes.CameraControlsRewriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ZoomTapStopsPatchTest {
    @Test
    fun `patch metadata, defaults, options, and dependencies are configured properly`() {
        assertEquals("Extended zoom tap stops", zoomTapStopsPatch.name)
        assertTrue(zoomTapStopsPatch.default)
        assertEquals("com.locket.Locket", zoomTapStopsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in zoomTapStopsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in zoomTapStopsPatch.dependencies)
        assertEquals("0.5, 1, 2, 3", zoomTapStopsPatch.options["zoomStops"]?.default)
        assertEquals(true, zoomTapStopsPatch.options["alwaysShowZoomButton"]?.default)
    }

    @Test
    fun `parseZoomStops parses presets, decimals, dedupes, sorts, and rejects invalid inputs`() {
        assertEquals(listOf(0.5, 1.0, 3.0), CameraControlsRewriter.parseZoomStops("0.5, 1, 3"))
        assertEquals(listOf(0.5, 1.0, 2.0, 3.0), CameraControlsRewriter.parseZoomStops("3x, 0.5x, 2, 1, 1.0"))
        assertEquals(listOf(0.5, 1.0, 1.5, 3.0), CameraControlsRewriter.parseZoomStops("0.5 · 1 · 1.5 · 3"))
        assertEquals("0.5, 1, 3", CameraControlsRewriter.formatZoomStopsEditable(listOf(0.5, 1.0, 3.0)))

        assertFailsWith<IllegalArgumentException> { CameraControlsRewriter.parseZoomStops("") }
        assertFailsWith<IllegalArgumentException> { CameraControlsRewriter.parseZoomStops("1") }
        assertFailsWith<IllegalArgumentException> { CameraControlsRewriter.parseZoomStops("0.2, 1") }
        assertFailsWith<IllegalArgumentException> { CameraControlsRewriter.parseZoomStops("0.5, 12") }
        assertFailsWith<IllegalArgumentException> { CameraControlsRewriter.parseZoomStops("0.5, 1, 2, 3, 4, 5, 6, 7, 8") }
    }
}
