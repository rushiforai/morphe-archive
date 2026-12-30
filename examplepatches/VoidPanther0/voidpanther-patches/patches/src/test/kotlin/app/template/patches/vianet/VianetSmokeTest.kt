package app.template.patches.vianet

import app.template.patches.shared.Constants
import app.template.patches.vianet.ads.removeAdServicesPermissionsPatch
import app.template.patches.vianet.analytics.disableAppMeasurementEventLoggingPatch
import app.template.patches.vianet.analytics.disableFirebaseAnalyticsScreenTrackingPatch
import app.template.patches.vianet.billing.fakePackageOrderStatusPatch
import app.template.patches.vianet.crashlytics.disableCrashlyticsRegistrarPatch
import app.template.patches.vianet.dashboard.suppressDashboardNoticesPatch
import app.template.patches.vianet.dashboard.suppressRouterRestartDialogPatch
import app.template.patches.vianet.kyc.disableKycUpdatePromptPatch
import app.template.patches.vianet.network.bypassCertificatePinningPatch
import app.template.patches.vianet.network.redirectApiBaseUrlPatch
import app.template.patches.vianet.network.removeAuthorizationHeaderPatch
import app.template.patches.vianet.network.removePlatformHeaderPatch
import app.template.patches.vianet.notifications.suppressFcmTokenRegistrationPatch
import app.template.patches.vianet.notifications.suppressPushNotificationsPatch
import app.template.patches.vianet.security.hardenWebViewSettingsPatch
import app.template.patches.vianet.security.unexportNotificationActivityPatch
import app.template.patches.vianet.ui.bypassForcedInAppUpdatePatch
import app.template.patches.vianet.ui.ignoreTokenExpiredRedirectPatch
import app.template.patches.vianet.ui.splashTargetRoutingPatch
import app.template.patches.vianet.ui.updateCancelFallbackPatch
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VianetSmokeTest {
    @Test
    fun `vianet compatibility metadata is exact`(@TempDir tempDir: Path) {
        val target = Constants.COMPATIBILITY_VIANET.targets.single()
        assertEquals("Vianet", Constants.COMPATIBILITY_VIANET.name)
        assertEquals("com.app.vianet", Constants.COMPATIBILITY_VIANET.packageName)
        assertEquals("3.2.3", target.version)
        assertEquals(23, target.minSdk)
        assertTrue(tempDir.toFile().exists())
    }

    @Test
    fun `vianet patch objects load`(@TempDir tempDir: Path) {
        val patches = listOf(
            removeAdServicesPermissionsPatch,
            disableFirebaseAnalyticsScreenTrackingPatch,
            disableAppMeasurementEventLoggingPatch,
            disableCrashlyticsRegistrarPatch,
            suppressPushNotificationsPatch,
            suppressFcmTokenRegistrationPatch,
            fakePackageOrderStatusPatch,
            disableKycUpdatePromptPatch,
            suppressDashboardNoticesPatch,
            suppressRouterRestartDialogPatch,
            bypassCertificatePinningPatch,
            removeAuthorizationHeaderPatch,
            redirectApiBaseUrlPatch,
            removePlatformHeaderPatch,
            unexportNotificationActivityPatch,
            hardenWebViewSettingsPatch,
            bypassForcedInAppUpdatePatch,
            updateCancelFallbackPatch,
            ignoreTokenExpiredRedirectPatch,
            splashTargetRoutingPatch,
        )

        assertEquals(20, patches.size)
        assertEquals(20, patches.mapNotNull { it.name }.distinct().size)
        assertTrue(patches.all { it.name?.isNotBlank() == true })
        assertTrue(patches.all { it.description?.trimEnd()?.endsWith(".") == true })
        assertTrue(tempDir.resolve("ok").toString().isNotEmpty())
    }
}
