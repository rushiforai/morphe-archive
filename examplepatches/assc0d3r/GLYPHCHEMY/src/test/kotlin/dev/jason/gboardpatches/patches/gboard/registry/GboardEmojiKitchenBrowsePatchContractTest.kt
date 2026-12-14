package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.EMOJI_KITCHEN_BROWSE_FEATURE_MARKER
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse.gboardEmojiKitchenBrowseFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEmojiKitchenBrowsePatchContractTest {
    @Test
    fun `emoji kitchen browse is independently selectable, default enabled, and requires no settings UI`() {
        val patch = gboardEmojiKitchenBrowsePatch
        assertEquals("Emoji Kitchen Browse", patch.name)
        assertTrue(patch.default)
        assertEquals(
            listOf(
                gboardPatchesExtensionCarrierPatch,
                gboardEmojiKitchenBrowseFeatureMarkerPatch,
                gboardEmojiKitchenBrowseFlagValuePatch,
            ),
            patch.dependencies.toList(),
        )
        assertSame(
            patch,
            GboardPublishedPatchCatalog.morpheRegistrations.single {
                it.name == "Emoji Kitchen Browse"
            },
        )
        assertEquals(
            "dev.jason.gboardpatches.feature.emoji_kitchen_browse",
            EMOJI_KITCHEN_BROWSE_FEATURE_MARKER,
        )
    }
}
