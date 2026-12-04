package app.template.patches.nikerunclub.oidc

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertThrows
import org.junit.Test

class NikeObfuscatorGateBypassPatchTest {
    @Test
    fun `zero patched native gates fails closed`() {
        assertThrows(PatchException::class.java) {
            requirePatchedGateCount(0)
        }
    }

    @Test
    fun `at least one patched native gate is accepted`() {
        requirePatchedGateCount(1)
    }
}
