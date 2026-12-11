package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Patch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributionsPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardSecondToolbarPatchContractTest {
    @Test
    fun `second toolbar row is an independent default patch`() {
        val patch = GboardPublishedPatchCatalog.morpheRegistrations.single {
            it.name == "Second Toolbar Row"
        }
        assertSame(gboardSecondToolbarRowPatch, patch)
        assertTrue(patch.default)
        assertTrue(patch.dependencies.contains(gboardSecondToolbarFeatureMarkerPatch))
        assertTrue(patch.dependencies.contains(gboardSecondToolbarLifecyclePatch))
        assertTrue(patch.dependencies.contains(gboardAccessPointContributionsPatch))
        assertNoPublicDependency(patch)
        assertEquals(
            setOf("second_toolbar_row.runtime"),
            GboardTargetAdmission.admittedContributionIdsByFeature["second_toolbar_row"],
        )
    }

    private fun assertNoPublicDependency(patch: Patch<*>) {
        val publicNames = GboardPublishedPatchCatalog.morpheRegistrations.mapNotNull { it.name }
        assertTrue(patch.dependencies.none { it.name in publicNames })
    }
}
