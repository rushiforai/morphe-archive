package sofabaton

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import org.junit.Assert.*
import org.junit.Test
import sofabaton.shared.checkIdentity
import sofabaton.shared.sofaBaton
import sofabaton.shared.stockInput
import sofabaton.shared.uniqueSite

class FeaturesTest {
    private val features = listOf(manualUpdatesPatch, cataloguesPatch, lightingPatch, backupPatch)
    private val optional = features + accountFreePatch

    private fun closure(patches: List<Patch>): Set<Patch> {
        val result = linkedSetOf<Patch>()
        fun visit(patch: Patch) {
            if (result.add(patch)) patch.dependencies.forEach(::visit)
        }
        patches.forEach(::visit)
        return result
    }

    @Test fun independentFeaturesRequirePrivacyAndOnlyOneSettingsOwner() {
        val baseline = closure(listOf(privacyBaselinePatch))
        assertTrue(stockInput in baseline)
        for (patch in optional + privacyBaselinePatch) {
            assertEquals(patch != accountFreePatch, patch.default)
            assertEquals(listOf(sofaBaton), patch.compatibility)
            assertFalse(patch.category.isNullOrBlank())
        }
        assertTrue(closure(emptyList()).isEmpty())
        for (mask in 1..31) {
            val selected = optional.filterIndexed { i, _ -> mask and (1 shl i) != 0 }
            val resolved = closure(selected)
            assertEquals(resolved, closure(selected.reversed() + privacyBaselinePatch))
            assertEquals((selected + privacyBaselinePatch).toSet(), resolved.filter { it.name != null }.toSet())
            // Account-free setup has no runtime controls and installs no preferences owner.
            val settingsOwners = if (selected.any { it != accountFreePatch }) 1 else 0
            assertEquals(settingsOwners, (resolved - baseline - selected.toSet()).size)
        }
    }

    @Test fun metadataChecksAreIndependentOfPickerFiltering() {
        val pkg = "www.romateck.com.u1"
        val signer = setOf("9982b022ea70284211a7a53a0e7fba95ed3351d2f124a1542a834ae2450d3a3f")
        checkIdentity(pkg, "4.1.6", "167", signer)
        assertThrows(PatchException::class.java) { checkIdentity("other", "4.1.6", "167", signer) }
        assertThrows(PatchException::class.java) { checkIdentity(pkg, "4.1.5", "167", signer) }
        assertThrows(PatchException::class.java) { checkIdentity(pkg, "4.1.6", "168", signer) }
        for (invalid in listOf(emptySet(), setOf("different"), signer + "unexpected"))
            assertThrows(PatchException::class.java) { checkIdentity(pkg, "4.1.6", "167", invalid) }
    }

    @Test fun stockVersionAndCardinality() {
        val target = sofaBaton.targets.single()
        assertTrue(target.supports("4.1.6", 167))
        assertFalse(target.supports("4.1.6", 168))
        assertFalse(target.supports("4.1.5", 167))
        assertEquals(1, listOf(1).uniqueSite("single"))
        for (invalid in listOf(emptyList(), listOf(1, 2))) {
            assertThrows(PatchException::class.java) { invalid.uniqueSite("ambiguous") }
        }
    }
}
