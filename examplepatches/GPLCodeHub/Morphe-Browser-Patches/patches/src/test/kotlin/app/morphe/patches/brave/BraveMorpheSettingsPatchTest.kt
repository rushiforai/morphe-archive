package app.morphe.patches.brave

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BraveMorpheSettingsPatchTest {
    @Test
    fun `patch metadata is default on and non-experimental across all Brave channels`() {
        assertEquals(MORPHE_SETTINGS_PATCH_NAME, braveMorpheSettingsPatch.name)
        assertTrue(braveMorpheSettingsPatch.default)
        assertTrue(braveMorpheSettingsPatch.dependencies.isNotEmpty())

        val compat = braveMorpheSettingsPatch.compatibility.orEmpty().toList()
        assertEquals(6, compat.size)
        for (entry in compat) {
            assertEquals(false, entry.targets.single().isExperimental)
            assertEquals(null, entry.targets.single().version)
        }
    }

    @Test
    fun `video-player script wires MorphePrefs sync and feature toggles`() {
        val stream = object {}.javaClass.classLoader?.getResourceAsStream(VIDEO_PLAYER_SCRIPT_RESOURCE)
            ?: error("Missing $VIDEO_PLAYER_SCRIPT_RESOURCE")
        val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        assertTrue(text.contains("__bvp_sync"))
        assertTrue(text.contains("__bvp_cfg_v3:"))
        assertTrue(text.contains("bvpConfigV1"))
        assertTrue(text.contains("__bvp_request_v1"))
        assertTrue(text.contains("cfg.floatingBar"))
        assertTrue(text.contains("cfg.longPressSpeed"))
        assertTrue(text.contains("cfg.doubleTapSeek"))
        assertTrue(text.contains("cfg.fitToScreen"))
    }
}
