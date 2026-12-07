// patches/src/test/kotlin/app/zaxor/patches/locket/privacy/AccountExportAndLinkPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for AccountExportAndLinkPatch

package app.zaxor.patches.locket.privacy

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AccountExportAndLinkPatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Account export & copy link", accountExportAndLinkPatch.name)
        assertTrue(accountExportAndLinkPatch.default)
        assertEquals("com.locket.Locket", accountExportAndLinkPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in accountExportAndLinkPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in accountExportAndLinkPatch.dependencies)
    }
}
