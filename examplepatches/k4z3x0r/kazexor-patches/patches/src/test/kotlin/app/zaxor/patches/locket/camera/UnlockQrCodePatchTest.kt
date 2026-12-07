// patches/src/test/kotlin/app/zaxor/patches/locket/camera/UnlockQrCodePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockQrCodePatch

package app.zaxor.patches.locket.camera

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockQrCodePatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Unlock QR code & scanner", unlockQrCodePatch.name)
        assertTrue(unlockQrCodePatch.default)
        assertEquals("com.locket.Locket", unlockQrCodePatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in unlockQrCodePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockQrCodePatch.dependencies)
    }
}
