// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/SaveMomentsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for SaveMomentsPatch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SaveMomentsPatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Save & share any moment", saveMomentsPatch.name)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, saveMomentsPatch.category)
        assertTrue(saveMomentsPatch.default)
        assertEquals("com.locket.Locket", saveMomentsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in saveMomentsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in saveMomentsPatch.dependencies)
        assertTrue(saveMomentsPatch.description?.contains("Toggle in Settings: Restart") == true)
        assertTrue(saveMomentsPatch.description?.contains("MP4") == true)
    }
}
