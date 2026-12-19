package app.spicetify.patches.spotify.ads

import app.spicetify.patches.spotify.settings.settingsPatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AdSlotsPatchTest {
    @Test
    fun `block ad slot requests depends on settingsPatch and is enabled by default`() {
        assertEquals("Block ad slot requests", adSlotsPatch.name)
        assertTrue(adSlotsPatch.default)
        assertTrue(settingsPatch in adSlotsPatch.dependencies)
    }

    @Test
    fun `standalone ad slot patch is opt-in and independent of settingsPatch`() {
        assertEquals("Block ad slot requests (no settings)", adSlotsStandalonePatch.name)
        assertFalse(adSlotsStandalonePatch.default)
        assertFalse(settingsPatch in adSlotsStandalonePatch.dependencies)
    }
}
