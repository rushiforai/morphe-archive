package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShopeePhCompatibilityTest {
    @Test
    fun `SHOPEE_PH_COMPATIBILITY pins verified com shopee ph 3 88 18 APKM build`() {
        val compat = Constants.SHOPEE_PH_COMPATIBILITY
        assertEquals("com.shopee.ph", compat.packageName)
        assertEquals("Shopee PH", compat.name)
        assertEquals("Shopee Philippines shopping app.", compat.description)
        assertEquals(ApkFileType.APKM, compat.apkFileType)
        assertEquals(0xFC5830, compat.appIconColor)
        assertEquals(
            setOf("621c7b228d3e8f84278a445b228b82a9acfca7e45ef7a0fadb1cada7d87e1a02"),
            compat.signatures,
        )
        assertEquals(1, compat.targets.size)
        val target = compat.targets.single()
        assertEquals("3.88.18", target.version)
        assertEquals(23, target.minSdk)
        val versionCodes = assertNotNull(target.versionCodes)
        assertTrue(versionCodes.values.all { it == 38818 })
    }

    @Test
    fun `every Shopee patch targets both Shopee VN and Shopee PH`() {
        val patches = listOf(
            shopeeBypassSslPinningPatch,
            shopeeDarkThemePatch,
            shopeeDarkThemeResourcesPatch,
            shopeeDailyCheckinPatch,
            shopeeDailyFarmSchedulePatch,
            shopeeDisableAnalyticsPatch,
            shopeeDisableRootDetectionPatch,
            shopeeDisableUpdatePromptPatch,
            shopeeFacebookLoginPatch,
            shopeeFarmAssistantPatch,
            shopeeFarmFriendsPatch,
            shopeeFarmRainwaterPatch,
            shopeeFarmResourcesPatch,
            shopeeMicroGSupportPatch,
            shopeeRemoveAdsPatch,
            shopeeSpoofSignaturePatch,
        )
        for (patch in patches) {
            val packages = patch.compatibility.orEmpty().map { it.packageName }.toSet()
            assertTrue(
                "com.shopee.vn" in packages && "com.shopee.ph" in packages,
                "Expected ${patch.name} to declare both Shopee VN and Shopee PH, got $packages",
            )
        }
    }
}
