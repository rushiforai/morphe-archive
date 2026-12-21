package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class AssertionsTest {

    @Test
    fun `a missing required anchor fails with the anchor name and zero candidates`() {
        val error = assertThrows(PatchException::class.java) {
            requireExactlyOneMatch<String>(null, "ServiceCheckFingerprint")
        }
        assertTrue(error.message!!.contains("ServiceCheckFingerprint"))
        assertTrue(error.message!!.contains("0 candidate"))
    }

    @Test
    fun `an empty required match list also counts as zero candidates`() {
        val error = assertThrows(PatchException::class.java) {
            requireExactlyOneMatch(emptyList<String>(), "ActivityOnCreateFingerprint")
        }
        assertTrue(error.message!!.contains("ActivityOnCreateFingerprint"))
        assertTrue(error.message!!.contains("0 candidate"))
    }

    @Test
    fun `an ambiguous required anchor fails and reports the candidate count`() {
        val error = assertThrows(PatchException::class.java) {
            requireExactlyOneMatch(listOf("a", "b"), "GmsCoreSupportFingerprint")
        }
        assertTrue(error.message!!.contains("GmsCoreSupportFingerprint"))
        assertTrue(error.message!!.contains("2 candidate"))
    }

    @Test
    fun `exactly one required match is returned`() {
        assertEquals("only", requireExactlyOneMatch(listOf("only"), "ServiceCheckFingerprint"))
    }

    @Test
    fun `a missing optional anchor returns null and logs through the shared logger`() {
        val original = System.out
        val captured = ByteArrayOutputStream()
        try {
            System.setOut(PrintStream(captured))
            assertNull(optionalSingleMatch<String>(null, "GooglePlayUtilityFingerprint"))
        } finally {
            System.setOut(original)
        }
        val output = captured.toString()
        assertTrue(output.contains("[morphe]"))
        assertTrue(output.contains("GooglePlayUtilityFingerprint"))
        assertTrue(output.contains("optional anchor not found"))
    }

    @Test
    fun `an ambiguous optional anchor fails instead of guessing`() {
        val error = assertThrows(PatchException::class.java) {
            optionalSingleMatch(listOf("a", "b"), "WidevineSupportFingerprint")
        }
        assertTrue(error.message!!.contains("2 candidates"))
    }
}
