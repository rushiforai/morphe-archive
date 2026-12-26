package app.template.patches.hamrobazar

import app.template.patches.hamrobazar.ads.disableHomeAdModelsPatch
import app.template.patches.hamrobazar.ads.hideRoadblockAdScreenPatch
import app.template.patches.hamrobazar.ads.removeAdvertisingIdPermissionsPatch
import app.template.patches.hamrobazar.analytics.disableAppMeasurementComponentsPatch
import app.template.patches.hamrobazar.analytics.disableFirebaseAnalyticsCollectionPatch
import app.template.patches.hamrobazar.analytics.disableFirebaseAnalyticsScreenReportingPatch
import app.template.patches.hamrobazar.analytics.disableGoogleAnalyticsAdIdCollectionPatch
import app.template.patches.hamrobazar.crashlytics.disableCrashlyticsCollectionPatch
import app.template.patches.hamrobazar.crashlytics.disableCrashlyticsRegistrarPatch
import app.template.patches.hamrobazar.integrity.spoofEmulatorDeviceStatePatch
import app.template.patches.hamrobazar.integrity.spoofRootedDeviceStatePatch
import app.template.patches.hamrobazar.network.bypassAndroidCertificateChainCheckPatch
import app.template.patches.hamrobazar.remoteconfig.disableRemoteConfigFetchPatch
import app.template.patches.shared.Constants
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HamrobazarSmokeTest {
    @Test
    fun `hamrobazar compatibility metadata is exact`(@TempDir tempDir: Path) {
        val target = Constants.COMPATIBILITY_HAMROBAZAR.targets.single()
        assertEquals("Hamrobazar", Constants.COMPATIBILITY_HAMROBAZAR.name)
        assertEquals("com.hamrobazar.android", Constants.COMPATIBILITY_HAMROBAZAR.packageName)
        assertEquals("5.0.14", target.version)
        assertEquals(29, target.minSdk)
        assertTrue(tempDir.toFile().exists())
    }

    @Test
    fun `hamrobazar patch objects load`(@TempDir tempDir: Path) {
        val patches = listOf(
            removeAdvertisingIdPermissionsPatch,
            hideRoadblockAdScreenPatch,
            disableHomeAdModelsPatch,
            disableFirebaseAnalyticsCollectionPatch,
            disableFirebaseAnalyticsScreenReportingPatch,
            disableAppMeasurementComponentsPatch,
            disableGoogleAnalyticsAdIdCollectionPatch,
            disableCrashlyticsCollectionPatch,
            disableCrashlyticsRegistrarPatch,
            disableRemoteConfigFetchPatch,
            spoofRootedDeviceStatePatch,
            spoofEmulatorDeviceStatePatch,
            bypassAndroidCertificateChainCheckPatch,
        )

        assertEquals(13, patches.size)
        assertTrue(patches.all { it.name?.isNotBlank() == true })
        assertTrue(patches.all { it.description?.trimEnd()?.endsWith(".") == true })
        assertTrue(tempDir.resolve("ok").toString().isNotEmpty())
    }
}
