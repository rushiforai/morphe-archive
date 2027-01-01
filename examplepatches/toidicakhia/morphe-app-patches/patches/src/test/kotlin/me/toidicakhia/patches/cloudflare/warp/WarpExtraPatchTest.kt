package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.Patch
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

class WarpExtraPatchTest {

    private val namedPatches: List<Patch> = listOf(
        bypassSniCensorshipPatch,
        customDnsResolverPatch,
        disableAnalyticsPatch,
        disableCrashReportingPatch,
        disableSslPinningPatch,
        disableUpdateNagPatch,
        endpointOverridesPatch,
        familiesBlockTypePatch,
        hideUpsellPatch,
        manageDevicesGatePatch,
        managedDeviceBypassPatch,
        notificationCleanupPatch,
        postQuantumPatch,
        tunnelProtocolPatch,
        turnOffActionPatch,
        unlockConnectionModesPatch,
        unlockWarpPlusPatch,
    )

    @Test
    fun `1_1_1_1 Extra is hidden and always-on`() {
        val patch = warpExtraPatch
        assertNull(patch.name, "1.1.1.1 Extra must stay unnamed so Morphe does not list it")
        assertTrue(patch.default == true)
        assertTrue(patch.compatibility.orEmpty().contains(WARP_COMPATIBILITY))
        assertTrue(warpAboutPatch in patch.dependencies)
    }

    @Test
    fun `every named WARP patch pulls in the hidden Extra patch`() {
        for (patch in namedPatches) {
            assertNotNull(patch.name, "Expected a named WARP patch")
            assertTrue(
                warpExtraPatch in patch.dependencies,
                "Expected ${patch.name} to depend on the hidden 1.1.1.1 Extra patch",
            )
            assertTrue(
                warpAboutPatch in patch.dependencies,
                "Expected ${patch.name} to depend on the hidden WARP About patch",
            )
        }
    }

    @Test
    fun `runtime switch gates return early only while the setting is on`() {
        val helper = java.io.File(
            listOf(
                "patches/src/main/kotlin/me/toidicakhia/patches/cloudflare/warp/WarpExtraHooks.kt",
                "../patches/src/main/kotlin/me/toidicakhia/patches/cloudflare/warp/WarpExtraHooks.kt",
            ).first {
                java.io.File(it).isFile
            },
        )
        val source = helper.readText()
        assertTrue(source.contains("WarpExtraRuntime"))
        assertTrue(source.contains("if-eqz v0, :" + "\$label"))
        assertTrue(source.contains("return-void"))
    }

    @Test
    fun `Extra activity uses the host settings theme`() {
        val patch = java.io.File(
            listOf(
                "patches/src/main/kotlin/me/toidicakhia/patches/cloudflare/warp/WarpExtraPatch.kt",
                "../patches/src/main/kotlin/me/toidicakhia/patches/cloudflare/warp/WarpExtraPatch.kt",
            ).first {
                java.io.File(it).isFile
            },
        )
        val source = patch.readText()
        assertTrue(source.contains("@style/AppTheme.Settings"))
        assertTrue(source.contains("sensorPortrait"))
    }

    @Test
    fun `Extra entry sits next to Advanced in WARP Settings`() {
        val patch = java.io.File(
            listOf(
                "patches/src/main/kotlin/me/toidicakhia/patches/cloudflare/warp/WarpExtraPatch.kt",
                "../patches/src/main/kotlin/me/toidicakhia/patches/cloudflare/warp/WarpExtraPatch.kt",
            ).first {
                java.io.File(it).isFile
            },
        )
        val patchSource = patch.readText()
        assertTrue(patchSource.contains("WarpSettingsActivity"))
        assertTrue(patchSource.contains("attachSettingsRow"))

        val runtime = java.io.File(
            listOf(
                "extensions/extension/src/main/java/me/toidicakhia/extension/warp/WarpExtraRuntime.java",
                "../extensions/extension/src/main/java/me/toidicakhia/extension/warp/WarpExtraRuntime.java",
            ).first {
                java.io.File(it).isFile
            },
        )
        val runtimeSource = runtime.readText()
        assertTrue(runtimeSource.contains("moreSettingsBtn"))
    }
}
