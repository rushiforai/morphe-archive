package dev.rea.morphe.patches.store

import dev.rea.morphe.patches.common.DiagnosticCode
import dev.rea.morphe.patches.common.PatchDiagnosticException
import dev.rea.morphe.patches.common.SelectionStatus
import dev.rea.morphe.patches.common.SpecMode
import dev.rea.morphe.patches.common.STORE_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.STORE_SPEC_MODE
import dev.rea.morphe.patches.common.StoreSpec
import dev.rea.morphe.patches.common.StoreSpecLoader
import dev.rea.morphe.patches.common.ValidationPhase
import dev.rea.morphe.patches.common.selectStoreSpec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class StoreRegistrationTest {
    @Test
    fun `selectStoreSpec returns the bundled spec selection for the pinned package and version`() {
        val spec = bundledSpec()
        assertEquals(SpecMode.PINNED, STORE_SPEC_MODE)
        assertEquals("store-release-signer", STORE_SIGNER_POLICY_ID)
        for (allowUnverifiedVersion in listOf(false, true)) {
            val selection = selectStoreSpec(
                spec,
                "com.skhy.store",
                "1.26.0",
                allowUnverifiedVersion = allowUnverifiedVersion,
            )
            assertEquals(SelectionStatus.KNOWN_PINNED, selection.status)
            assertTrue(selection.versionVerified)
            assertSame(spec, selection.registration.payload)
        }
    }

    @Test
    fun `selectStoreSpec rejects mutated spec identity before selection`() {
        val spec = bundledSpec()
        for (mutated in listOf(
            spec.copy(packageName = "com.example.other"),
            spec.copy(versionName = "9.9.9"),
        )) {
            val error = assertThrows(IllegalArgumentException::class.java) {
                selectStoreSpec(mutated, "com.skhy.store", "1.26.0", allowUnverifiedVersion = true)
            }
            assertEquals(
                "Store spec targets ${mutated.packageName} ${mutated.versionName}, " +
                    "but this patch targets com.skhy.store 1.26.0",
                error.message,
            )
        }
    }

    @Test
    fun `selectStoreSpec rejects wrong package or unknown version even with opt in`() {
        val spec = bundledSpec()
        for ((packageName, versionName) in listOf(
            "com.example.other" to "1.26.0",
            "com.skhy.store" to "1.26.1",
            "com.skhy.store" to " ",
        )) {
            for (allowUnverifiedVersion in listOf(false, true)) {
                val error = assertThrows(PatchDiagnosticException::class.java) {
                    selectStoreSpec(spec, packageName, versionName, allowUnverifiedVersion)
                }
                assertEquals(ValidationPhase.SELECTION, error.diagnostic.phase)
                assertEquals(DiagnosticCode.SELECTION_NONE, error.diagnostic.code)
            }
        }
    }

    @Test
    fun `selectStoreSpec supports mode dependent portable statuses`() {
        val spec = bundledSpec()
        val known = selectStoreSpec(
            spec,
            "com.skhy.store",
            "1.26.0",
            allowUnverifiedVersion = false,
            mode = SpecMode.PORTABLE,
        )
        assertEquals(SelectionStatus.KNOWN_PORTABLE, known.status)
        assertTrue(known.versionVerified)
        assertSame(spec, known.registration.payload)

        val unverified = selectStoreSpec(
            spec,
            "com.skhy.store",
            "1.26.1",
            allowUnverifiedVersion = true,
            mode = SpecMode.PORTABLE,
        )
        assertEquals(SelectionStatus.UNVERIFIED_PORTABLE, unverified.status)
        assertFalse(unverified.versionVerified)
        assertSame(spec, unverified.registration.payload)

        val optInRequired = assertThrows(PatchDiagnosticException::class.java) {
            selectStoreSpec(
                spec,
                "com.skhy.store",
                "1.26.1",
                allowUnverifiedVersion = false,
                mode = SpecMode.PORTABLE,
            )
        }
        assertEquals(ValidationPhase.SELECTION, optInRequired.diagnostic.phase)
        assertEquals(DiagnosticCode.SELECTION_UNVERIFIED, optInRequired.diagnostic.code)
    }

    private fun bundledSpec(): StoreSpec {
        val stream = StoreSpecLoader::class.java.classLoader?.getResourceAsStream("store/v1_26_0.json")
        assertNotNull(stream, "store/v1_26_0.json must be bundled")
        return stream!!.use { StoreSpecLoader.load(it) }
    }
}
