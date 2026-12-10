package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Patch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowPanelLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeGesturePatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipePointerPatch
import dev.jason.gboardpatches.patches.gboard.features.toprowswipe.gboardTopRowSwipeSoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributions1803Patch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardSnippetsAndSecondToolbarPatchContractTest {
    @Test
    fun `snippets and scripts wires both toolbar panel lifecycle and classic top row swipe hooks`() {
        val patch = GboardPublishedPatchCatalog.morpheRegistrations.single {
            it.name == "Snippets & Scripts"
        }
        assertSame(gboardCustomTopRowSwipePatch, patch)
        assertTrue(patch.default)
        assertTrue(patch.dependencies.contains(gboardTopRowSwipeFeatureMarkerPatch))
        assertTrue(patch.dependencies.contains(gboardTopRowPanelLifecyclePatch))
        assertTrue(patch.dependencies.contains(gboardAccessPointContributions1803Patch))
        assertTrue(patch.dependencies.contains(gboardTopRowSwipeSoftKeyPatch))
        assertTrue(patch.dependencies.contains(gboardTopRowSwipePointerPatch))
        assertTrue(patch.dependencies.contains(gboardTopRowSwipeGesturePatch))
        assertNoPublicDependency(patch)
        assertEquals(
            setOf(
                "swipeable_custom_top_row.soft_key_before",
                "swipeable_custom_top_row.soft_key_after",
                "swipeable_custom_top_row.pointer",
                "swipeable_custom_top_row.gesture",
                "swipeable_custom_top_row.runtime",
            ),
            GboardTargetAdmission.admittedContributionIdsByFeature["swipeable_custom_top_row"],
        )
        assertEquals(
            7,
            RuntimeCallId.entries.count { call -> call.name.startsWith("TOP_ROW_SWIPE_") },
        )
    }

    @Test
    fun `second toolbar row is an independent default patch`() {
        val patch = GboardPublishedPatchCatalog.morpheRegistrations.single {
            it.name == "Second Toolbar Row"
        }
        assertSame(gboardSecondToolbarRowPatch, patch)
        assertTrue(patch.default)
        assertTrue(patch.dependencies.contains(gboardSecondToolbarFeatureMarkerPatch))
        assertTrue(patch.dependencies.contains(gboardSecondToolbarLifecyclePatch))
        assertTrue(patch.dependencies.contains(gboardAccessPointContributions1803Patch))
        assertNoPublicDependency(patch)
        assertEquals(
            setOf("second_toolbar_row.runtime"),
            GboardTargetAdmission.admittedContributionIdsByFeature["second_toolbar_row"],
        )
    }

    private fun assertNoPublicDependency(patch: Patch) {
        val publicNames = GboardPublishedPatchCatalog.morpheRegistrations.mapNotNull { it.name }
        assertTrue(patch.dependencies.none { it.name in publicNames })
    }
}
