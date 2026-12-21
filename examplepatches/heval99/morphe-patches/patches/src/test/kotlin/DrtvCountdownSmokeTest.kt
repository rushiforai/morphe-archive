import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * "Next episode countdown" with a non-default length. A class of its own, so the fingerprints
 * (cached top-level objects) match against this run's classes only; DrtvSmokeTest covers the
 * default.
 */
class DrtvCountdownSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `DRTV next episode countdown uses the chosen length`() {
        val root = repoRoot()
        val apk = File(root, "apks/drtv/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "dk.dr.webplayer",
            version = "4.40.6",
            patchNames = setOf("Next episode countdown"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Next episode countdown" to mapOf("seconds" to 12)),
        )

        assertDrtvCountdown(classes, patchedApkClasses(apk), 12_000)
    }
}
