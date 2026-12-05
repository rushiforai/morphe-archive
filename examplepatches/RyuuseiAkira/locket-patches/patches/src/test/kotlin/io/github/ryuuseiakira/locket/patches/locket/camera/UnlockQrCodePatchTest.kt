// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockQrCodePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for UnlockQrCodePatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnlockQrCodePatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Unlock QR code & scanner", unlockQrCodePatch.name)
        assertTrue(unlockQrCodePatch.default)
        assertEquals("com.locket.Locket", unlockQrCodePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in unlockQrCodePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockQrCodePatch.dependencies)
    }
}
