// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AccountExportAndLinkPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for AccountExportAndLinkPatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AccountExportAndLinkPatchTest {
    @Test
    fun `patch metadata, defaults, and dependencies are configured properly`() {
        assertEquals("Account export & copy link", accountExportAndLinkPatch.name)
        assertTrue(accountExportAndLinkPatch.default)
        assertEquals("com.locket.Locket", accountExportAndLinkPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in accountExportAndLinkPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in accountExportAndLinkPatch.dependencies)
    }
}
