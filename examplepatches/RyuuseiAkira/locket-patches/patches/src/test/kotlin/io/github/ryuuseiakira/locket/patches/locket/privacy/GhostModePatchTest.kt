// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/GhostModePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for GhostModePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GhostModePatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Ghost mode", ghostModePatch.name)
        assertTrue(ghostModePatch.default)
        assertEquals(1, ghostModePatch.compatibility?.size)
        assertEquals("com.locket.Locket", ghostModePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in ghostModePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in ghostModePatch.dependencies)
        assertTrue(ghostModePatch.description?.contains("Toggle in Settings: Restart") == true)
        assertTrue(ghostModePatch.description?.contains("mark-as-viewed") == true)
    }

    @Test
    fun `real bundle GhostMomentManualView rewrites all 5 Locket view sites and isolates shared dispatcher`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH") ?: return
        val bundleFile = File(bundlePath)
        if (!bundleFile.isFile) return

        val rawBundle = bundleFile.readBytes()
        val stockDoc = HbcDocument.parse(rawBundle)
        val result = HermesPatcher.patch(rawBundle, HermesMutation.GhostMomentManualView())

        assertEquals(5, result.appliedSites.size)
        val suffixes = result.appliedSites.map { it.label.substringAfterLast(':') }.toSet()
        assertEquals(
            setOf(
                "ghostActionDispatcher",
                "androidMarkMomentAsViewed",
                "historyProviderViewedSync",
                "historyCellMetadataProps",
                "historyCellMetadataView",
            ),
            suffixes,
        )

        // Verify dispatcher function isolation did not disturb its siblings sharing the stock offset.
        val patchedDoc = HbcDocument.parse(result.bytes)
        val dispatcherIdx = result.appliedSites.first { it.label.endsWith(":ghostActionDispatcher") }.functionIndex
        val stockDispatcherOff = stockDoc.readFunctionMeta(dispatcherIdx).codeOffset
        assertNotEquals(stockDispatcherOff, patchedDoc.readFunctionMeta(dispatcherIdx).codeOffset)
        var intactSiblings = 0
        for (i in 0 until patchedDoc.functionCount) {
            if (i != dispatcherIdx && stockDoc.readFunctionMeta(i).codeOffset == stockDispatcherOff) {
                assertEquals(stockDispatcherOff, patchedDoc.readFunctionMeta(i).codeOffset)
                intactSiblings++
            }
        }
        assertTrue(intactSiblings > 0, "Expected stock siblings sharing dispatcher offset to remain intact")

        // Verify SHA-1 footer.
        val expectedSha1 = MessageDigest.getInstance("SHA-1").digest(result.bytes.copyOf(result.bytes.size - 20))
        assertTrue(expectedSha1.contentEquals(result.bytes.copyOfRange(result.bytes.size - 20, result.bytes.size)))
    }
}
