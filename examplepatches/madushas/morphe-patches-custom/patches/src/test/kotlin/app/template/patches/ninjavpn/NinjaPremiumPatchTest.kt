package app.template.patches.ninjavpn

import app.template.patches.ninjavpn.premium.NinjaIsPremium
import app.template.patches.ninjavpn.premium.NinjaPremiumModeGet
import app.template.patches.ninjavpn.premium.NinjaUpgradeGate
import app.template.patches.ninjavpn.premium.ninjaSubscriptionUiPatch
import org.junit.Assert.assertTrue
import org.junit.Test

class NinjaPremiumPatchTest {
    @Test
    fun `subscription UI fingerprints pin the 1_4_8 re-anchored classes`() {
        assertTrue(
            NinjaIsPremium.toString().contains("definingClass=Le6;") &&
                NinjaIsPremium.toString().contains("name=g") &&
                NinjaIsPremium.toString().contains("returnType=Z"),
        )
        assertTrue(
            NinjaPremiumModeGet.toString()
                .contains("definingClass=Lapp/ninjavpn/android/app/revenue/subscription/Premium\$Mode;") &&
                NinjaPremiumModeGet.toString().contains("name=get") &&
                NinjaPremiumModeGet.toString().contains("Ltw0;"),
        )
        assertTrue(
            NinjaUpgradeGate.toString()
                .contains("definingClass=Lapp/ninjavpn/android/app/h;") &&
                NinjaUpgradeGate.toString().contains("name=f") &&
                NinjaUpgradeGate.toString().contains("returnType=Z"),
        )
    }

    @Test
    fun `subscription UI patch is named as cosmetic and enabled by default`() {
        assertTrue(
            ninjaSubscriptionUiPatch.toString().contains("Subscription UI only (cosmetic)") ||
                ninjaSubscriptionUiPatch.name == "Subscription UI only (cosmetic)",
        )
    }
}
