package app.template.patches.foodmandu

import app.template.patches.foodmandu.ads.removeAdvertisingIdPermissionsPatch
import app.template.patches.foodmandu.ads.spoofAdvertisingIdPatch
import app.template.patches.foodmandu.analytics.disableFirebaseAnalyticsCollectionPatch
import app.template.patches.foodmandu.analytics.disableFirebaseAnalyticsScreenReportingPatch
import app.template.patches.foodmandu.analytics.disableFirebaseInstanceIdPatch
import app.template.patches.foodmandu.billing.disableFacebookIapTrackingPatch
import app.template.patches.foodmandu.network.bypassOkHttpCertificatePinningPatch
import app.template.patches.foodmandu.ui.hidePaymentPromoBannersPatch
import app.template.patches.foodmandu.ui.hideStorePromoBannersPatch
import app.template.patches.foodmandu.ui.hideStorePromoCardsPatch
import app.template.patches.foodmandu.ui.hideStoreSubCategoryBannersPatch
import app.template.patches.foodmandu.update.disableInAppUpdatePromptPatch
import app.template.patches.shared.Constants
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FoodmanduSmokeTest {
    @Test
    fun `foodmandu compatibility metadata is exact`(@TempDir tempDir: Path) {
        val target = Constants.COMPATIBILITY_FOODMANDU.targets.single()
        assertEquals("Foodmandu", Constants.COMPATIBILITY_FOODMANDU.name)
        assertEquals("com.app.foodmandu", Constants.COMPATIBILITY_FOODMANDU.packageName)
        assertEquals("5.4.2", target.version)
        assertEquals(28, target.minSdk)
        assertTrue(tempDir.toFile().exists())
    }

    @Test
    fun `foodmandu patch objects load`(@TempDir tempDir: Path) {
        val patches = listOf(
            spoofAdvertisingIdPatch,
            removeAdvertisingIdPermissionsPatch,
            disableFirebaseAnalyticsCollectionPatch,
            disableFirebaseAnalyticsScreenReportingPatch,
            disableFirebaseInstanceIdPatch,
            disableFacebookIapTrackingPatch,
            bypassOkHttpCertificatePinningPatch,
            disableInAppUpdatePromptPatch,
            hideStorePromoBannersPatch,
            hidePaymentPromoBannersPatch,
            hideStorePromoCardsPatch,
            hideStoreSubCategoryBannersPatch,
        )

        assertEquals(12, patches.size)
        assertTrue(patches.all { it.name?.isNotBlank() == true })
        assertTrue(patches.all { it.description?.trimEnd()?.endsWith(".") == true })
        assertTrue(tempDir.resolve("ok").toString().isNotEmpty())
    }
}
