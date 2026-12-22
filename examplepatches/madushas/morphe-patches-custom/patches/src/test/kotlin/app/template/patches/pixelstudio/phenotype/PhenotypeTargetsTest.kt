package app.template.patches.pixelstudio.phenotype

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PhenotypeTargetsTest {
    @Test
    fun `Phenotype reader has the exact package and flag parameters`() {
        val description = phenotypeFlagReader.toString()
        assertTrue(description.contains("Lpma;"))
        assertTrue(description.contains("name=a"))
        assertTrue(description.contains("Loqk;"))
    }

    @Test
    fun `override gate returns Nwu boolean and preserves stock fallback`() {
        val gate = phenotypeOverrideGate(linkedMapOf("45704442" to true, "123" to false))

        assertTrue(gate.contains("45704442"))
        assertTrue(gate.contains("const/4 v0, 0x1"))
        assertTrue(gate.contains("const/4 v0, 0x0"))
        assertTrue(gate.contains("Lnwu;->P(Z)Loqk;"))
        assertTrue(gate.contains("return-object v0"))
        assertTrue(gate.contains("invoke-virtual {p2, v0}"))
    }

    @Test
    fun `flag options are validated and conflicts fail closed`() {
        assertEquals(
            linkedMapOf("45704442" to true, "123" to false),
            parseFlagOverrides("45704442", "123"),
        )
        assertThrows(PatchException::class.java) {
            parseFlagOverrides("45704442", "45704442")
        }
        assertThrows(PatchException::class.java) {
            parseFlagOverrides("not-a-flag", "")
        }
    }
}
