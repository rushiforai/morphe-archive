import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * AdGuard's Android TV build (issue #221) is a separate APK of the same version with its own
 * versionCode, so it needs its own AppTarget and its own fixture. It is a separate R8 run, so
 * assertAdGuardPremium deliberately names no class: the same shape assertions must hold here.
 *
 * Its own class (not a second method in AdGuardSmokeTest) because the settings are top-level
 * Fingerprint objects: forkEvery = 1 gives this class a fresh JVM, so no match from the phone APK
 * can leak into this run.
 */
class AdGuardTvSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `AdGuard TV premium state is forced to a lifetime license`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard-tv/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardPremium(root, workDir, apk, 42423002, expectActivateLicenseKey = false)
    }

    @Test
    fun `AdGuard TV update check always reports up to date`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard-tv/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardUpdateCheckDisabled(root, File(workDir, "update"), apk, 42423002)
    }

    @Test
    fun `AdGuard TV filter update errors are logged`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard-tv/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardFilterUpdateLogging(root, File(workDir, "flm"), apk, 42423002)
    }

    @Test
    fun `AdGuard TV retries filter downloads that broke off`() {
        val root = repoRoot()
        val apk = File(root, "apks/adguard-tv/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        assertAdGuardFilterDownloadRetry(root, File(workDir, "retry"), apk, 42423002)
    }
}
