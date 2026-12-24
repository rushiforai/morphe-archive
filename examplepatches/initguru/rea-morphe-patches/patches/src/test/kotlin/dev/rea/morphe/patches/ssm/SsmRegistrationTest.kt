package dev.rea.morphe.patches.ssm

import dev.rea.morphe.patches.common.DiagnosticCode
import dev.rea.morphe.patches.common.PatchDiagnosticException
import dev.rea.morphe.patches.common.SSM_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.SSM_SPEC_MODE
import dev.rea.morphe.patches.common.SelectionStatus
import dev.rea.morphe.patches.common.SpecMode
import dev.rea.morphe.patches.common.SsmSpec
import dev.rea.morphe.patches.common.SsmSpecLoader
import dev.rea.morphe.patches.common.ValidationPhase
import dev.rea.morphe.patches.common.selectSsmSpec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class SsmRegistrationTest {
    @Test
    fun `selectSsmSpec returns the bundled spec selection for the pinned package and version`() {
        val spec = bundledSpec()
        assertEquals(SpecMode.PINNED, SSM_SPEC_MODE)
        assertEquals("ssm-release-signer", SSM_SIGNER_POLICY_ID)
        for (allowUnverifiedVersion in listOf(false, true)) {
            val selection = selectSsmSpec(
                spec,
                "com.sktelecom.ssm",
                "5.5.14.2648",
                allowUnverifiedVersion = allowUnverifiedVersion,
            )
            assertEquals(SelectionStatus.KNOWN_PINNED, selection.status)
            assertTrue(selection.versionVerified)
            assertSame(spec, selection.registration.payload)
        }
    }

    @Test
    fun `selectSsmSpec rejects mutated spec identity before selection`() {
        val spec = bundledSpec()
        for (mutated in listOf(
            spec.copy(packageName = "com.example.other"),
            spec.copy(versionName = "9.9.9"),
        )) {
            val error = assertThrows(IllegalArgumentException::class.java) {
                selectSsmSpec(mutated, "com.sktelecom.ssm", "5.5.14.2648", allowUnverifiedVersion = true)
            }
            assertEquals(
                "SSM spec targets ${mutated.packageName} ${mutated.versionName}, " +
                    "but this patch targets com.sktelecom.ssm 5.5.14.2648",
                error.message,
            )
        }
    }

    @Test
    fun `selectSsmSpec rejects wrong package or unknown version even with opt in`() {
        val spec = bundledSpec()
        for ((packageName, versionName) in listOf(
            "com.example.other" to "5.5.14.2648",
            "com.sktelecom.ssm" to "5.5.14.2649",
            "com.sktelecom.ssm" to " ",
        )) {
            for (allowUnverifiedVersion in listOf(false, true)) {
                val error = assertThrows(PatchDiagnosticException::class.java) {
                    selectSsmSpec(spec, packageName, versionName, allowUnverifiedVersion)
                }
                assertEquals(ValidationPhase.SELECTION, error.diagnostic.phase)
                assertEquals(DiagnosticCode.SELECTION_NONE, error.diagnostic.code)
            }
        }
    }

    @Test
    fun `selectSsmSpec supports mode dependent portable statuses`() {
        val spec = bundledSpec()
        val known = selectSsmSpec(
            spec,
            "com.sktelecom.ssm",
            "5.5.14.2648",
            allowUnverifiedVersion = false,
            mode = SpecMode.PORTABLE,
        )
        assertEquals(SelectionStatus.KNOWN_PORTABLE, known.status)
        assertTrue(known.versionVerified)
        assertSame(spec, known.registration.payload)

        val unverified = selectSsmSpec(
            spec,
            "com.sktelecom.ssm",
            "5.5.14.2649",
            allowUnverifiedVersion = true,
            mode = SpecMode.PORTABLE,
        )
        assertEquals(SelectionStatus.UNVERIFIED_PORTABLE, unverified.status)
        assertFalse(unverified.versionVerified)
        assertSame(spec, unverified.registration.payload)

        val optInRequired = assertThrows(PatchDiagnosticException::class.java) {
            selectSsmSpec(
                spec,
                "com.sktelecom.ssm",
                "5.5.14.2649",
                allowUnverifiedVersion = false,
                mode = SpecMode.PORTABLE,
            )
        }
        assertEquals(ValidationPhase.SELECTION, optInRequired.diagnostic.phase)
        assertEquals(DiagnosticCode.SELECTION_UNVERIFIED, optInRequired.diagnostic.code)
    }

    private fun bundledSpec(): SsmSpec {
        val stream = SsmSpecLoader::class.java.classLoader?.getResourceAsStream("ssm/v5_5_14_2648.json")
        assertNotNull(stream, "ssm/v5_5_14_2648.json must be bundled")
        return stream!!.use { SsmSpecLoader.load(it) }
    }
}
