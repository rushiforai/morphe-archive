package app.template.patches.qfxcinemas

import app.template.patches.qfxcinemas.analytics.disableAdvertisingIdPatch
import app.template.patches.qfxcinemas.analytics.disableAppsFlyerAdIdCollectionPatch
import app.template.patches.qfxcinemas.crashlytics.disableCrashlyticsCollectionPatch
import app.template.patches.qfxcinemas.crashlytics.disableCrashlyticsReportingPatch
import app.template.patches.qfxcinemas.firebase.disableFirebaseAnalyticsCollectionPatch
import app.template.patches.qfxcinemas.firebase.disableFirebaseAnalyticsEventLoggingPatch
import app.template.patches.qfxcinemas.firebase.disableFirebaseRemoteConfigFetchPatch
import app.template.patches.qfxcinemas.identity.disableOneSignalIdentityPatch
import app.template.patches.qfxcinemas.integrity.bypassOkHttpCertificatePinningPatch
import app.template.patches.qfxcinemas.manifest.disableBackupPatch
import app.template.patches.shared.Constants
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QfxCinemasSmokeTest {
    @Test
    fun `qfx compatibility metadata is exact`(@TempDir tempDir: Path) {
        val target = Constants.COMPATIBILITY_QFX_CINEMAS.targets.single()
        assertEquals("QFX Cinemas", Constants.COMPATIBILITY_QFX_CINEMAS.name)
        assertEquals("com.exolutus.qfxcinemas", Constants.COMPATIBILITY_QFX_CINEMAS.packageName)
        assertEquals("3.5.41", target.version)
        assertEquals(24, target.minSdk)
        assertTrue(tempDir.toFile().exists())
    }

    @Test
    fun `qfx patch objects load`(@TempDir tempDir: Path) {
        val patches = listOf(
            disableAdvertisingIdPatch,
            disableAppsFlyerAdIdCollectionPatch,
            disableFirebaseAnalyticsCollectionPatch,
            disableFirebaseAnalyticsEventLoggingPatch,
            disableFirebaseRemoteConfigFetchPatch,
            disableCrashlyticsCollectionPatch,
            disableCrashlyticsReportingPatch,
            bypassOkHttpCertificatePinningPatch,
            disableOneSignalIdentityPatch,
            disableBackupPatch,
        )

        assertEquals(10, patches.size)
        assertTrue(patches.all { it.name?.isNotBlank() == true })
        assertTrue(patches.all { it.description?.trimEnd()?.endsWith(".") == true })
        assertTrue(tempDir.resolve("ok").toString().isNotEmpty())
    }
}
