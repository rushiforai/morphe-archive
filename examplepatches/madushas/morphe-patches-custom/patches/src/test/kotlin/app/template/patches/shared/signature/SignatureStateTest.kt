package app.template.patches.shared.signature

import org.junit.Assert.assertEquals
import org.junit.Test

class SignatureStateTest {

    @Test
    fun `reset clears package name left by a previous run`() {
        extractedPackageName = "com.example.previous"
        resetSignatureRunState()
        assertEquals("", extractedPackageName)
    }
}
