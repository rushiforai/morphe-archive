package me.toidicakhia.patches.wifikey

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WiFiKeyExtraPatchTest {

    @Test
    fun `WiFi Master Extra is hidden and always-on`() {
        val patch = wifiKeyExtraPatch
        assertNull(patch.name, "WiFi Master Extra must stay unnamed so Morphe does not list it")
        assertTrue(patch.default == true)
        assertTrue(
            patch.compatibility.orEmpty().any { it.packageName == "com.halo.wifikey.wifilocating" },
        )
    }

    @Test
    fun `signature check pulls in the hidden Extra patch for every WiFi Master patch`() {
        // Every user-facing WiFi Master patch depends on wifiKeySignatureCheckPatch,
        // so this single dependency keeps the Extra screen applied automatically.
        assertTrue(wifiKeyExtraPatch in wifiKeySignatureCheckPatch.dependencies)
        assertFalse(
            wifiKeySignatureCheckPatch in wifiKeyExtraPatch.dependencies,
            "Extra must not depend back on the signature check (dependency cycle)",
        )
    }

    @Test
    fun `wrapped early-return blocks fall through to the stock body when off`() {
        val block = wrapEarlyReturnBlock(
            "removeAds",
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            "wifikey_extra_ads_continue",
        )
        assertTrue(block.contains("Lme/toidicakhia/extension/wifikey/WiFiKeyExtraRuntime;->removeAds()Z"))
        assertTrue(block.contains("if-eqz v0, :wifikey_extra_ads_continue"))
        assertTrue(block.contains(":wifikey_extra_ads_continue"))
    }
}
