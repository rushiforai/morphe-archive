package app.template.patches.welovedeals.premium

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class UnlockPremiumPatchTest {
    @Test
    fun `missing native library fails closed`() {
        val missing = File("/definitely/not/a/real/libapp.so")

        assertThrows(PatchException::class.java) {
            requireNativeLibrary(missing)
        }
    }

    @Test
    fun `existing native library is returned for patching`() {
        val existing = File.createTempFile("libapp", ".so")

        assertSame(existing, requireNativeLibrary(existing))
    }
}
