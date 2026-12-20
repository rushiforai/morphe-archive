package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout.gboardAccessibilityLayoutFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout.gboardAccessibilityLayoutFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenu1853Patch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu.gboardAccessPointsMenuFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadPreferencePatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.emojisize.gboardEmojiSizeFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardAccessPointPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardModePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardFiveFlagPatchesContractTest {
    @Test
    fun fivePublicPatchesRemainIndependentAndExact1853Only() {
        val expected = mapOf(
            gboardEmojiSizePatch to listOf(gboardPatchesSettingsPatch, gboardEmojiSizeFeatureMarkerPatch, gboardEmojiSizeFlagValuePatch),
            gboardCursorTrackpadPatch to listOf(gboardPatchesSettingsPatch, gboardCursorTrackpadFeatureMarkerPatch, gboardCursorTrackpadFlagValuePatch, gboardCursorTrackpadPreferencePatch),
            gboardAccessPointsMenuStylePatch to listOf(gboardPatchesSettingsPatch, gboardAccessPointsMenuFeatureMarkerPatch, gboardAccessPointsMenuFlagValuePatch, gboardAccessPointsMenu1853Patch),
            gboardSplitKeyboardPatch to listOf(gboardPatchesSettingsPatch, gboardSplitKeyboardFeatureMarkerPatch, gboardSplitKeyboardAccessPointPatch, gboardSplitKeyboardModePatch),
            gboardAccessibilityLayoutPatch to listOf(gboardPatchesSettingsPatch, gboardAccessibilityLayoutFeatureMarkerPatch, gboardAccessibilityLayoutFlagValuePatch),
        )
        assertEquals(PATCH_NAMES.toSet(), expected.keys.map { it.name }.toSet())
        expected.forEach { (patch, deps) ->
            assertTrue(patch.default)
            assertEquals(deps, patch.dependencies.toList())
            assertEquals(GBOARD_TARGET_VER, patch.compatibility!!.single().targets.single().version)
        }
    }

    @Test
    fun generatedCatalogContainsExactlyOneRowForEachFeature() {
        val names = GboardPublishedPatchCatalog.morpheRegistrations.map { it.name }
        PATCH_NAMES.forEach { expected -> assertEquals(1, names.count { it == expected }) }
    }

    @Test
    fun splitKeyboardInstallsItsAccessPointAndModePatchesWithoutPromotionFlagOverride() {
        val block = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt", false)
            .substringAfter("val gboardSplitKeyboardPatch").substringBefore("val gboardAccessibilityLayoutPatch")
        assertTrue(block.contains("gboardSplitKeyboardAccessPointPatch") && block.contains("gboardSplitKeyboardModePatch"))
        assertFalse(block.contains("gboardSplitKeyboardFlagValuePatch"))
    }

    private companion object {
        val PATCH_NAMES = listOf("Change emoji size", "Enable cursor trackpad mode", "Access Points menu style", "Enable split keyboard", "Enable accessibility layout")
    }
}
