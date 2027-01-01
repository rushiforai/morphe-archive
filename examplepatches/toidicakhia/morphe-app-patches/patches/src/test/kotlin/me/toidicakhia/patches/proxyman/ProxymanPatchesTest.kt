package me.toidicakhia.patches.proxyman

import app.morphe.patcher.patch.Patch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY

class ProxymanPatchesTest {
    private val allPatches: List<Patch> = listOf(
        proxymanBypassPairIpPatch,
        proxymanUnlockProPatch,
        proxymanDisableTelemetryPatch,
        proxymanSkipOnboardingPatch,
        proxymanHideProUpsellPatch,
        proxymanDisableAutoPaywallPatch,
        proxymanHideRatePromptPatch,
        proxymanTrustUserCertificatesPatch,
        proxymanExtraPatch,
    )

    @Test
    fun `all Proxyman patches target the Proxyman compatibility`() {
        assertEquals(9, allPatches.size)
        val names = allPatches.map { assertNotNull(it.name, "Proxyman patch must have a name") }
        assertEquals(9, names.toSet().size)
        for (patch in allPatches) {
            val compatibility = assertNotNull(patch.compatibility)
            assertTrue(PROXYMAN_COMPATIBILITY in compatibility, "Unexpected compatibility on ${patch.name}")
        }
    }

    @Test
    fun `feature patches pull in the PairIP bypass`() {
        val featurePatches = allPatches - proxymanBypassPairIpPatch
        for (patch in featurePatches) {
            assertTrue(
                proxymanBypassPairIpPatch in patch.dependencies,
                "Expected ${patch.name} to depend on Bypass PairIP",
            )
        }
    }

    @Test
    fun `defaults match the documented patch behaviour`() {
        assertTrue(proxymanBypassPairIpPatch.default == true)
        assertTrue(proxymanUnlockProPatch.default == true)
        assertTrue(proxymanDisableTelemetryPatch.default == true)
        assertTrue(proxymanSkipOnboardingPatch.default == true)
        assertTrue(proxymanHideProUpsellPatch.default == true)
        assertTrue(proxymanDisableAutoPaywallPatch.default == true)
        assertTrue(proxymanHideRatePromptPatch.default == true)
        assertTrue(proxymanExtraPatch.default == true)
        assertFalse(proxymanTrustUserCertificatesPatch.default == true)
    }
}
