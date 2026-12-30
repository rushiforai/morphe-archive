import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

// Issue #287: a patch selection saved before "Spoof signature" and "Spoof install source" existed leaves them out, and
// the scan engine then refuses to start, so no filter works. One older patch alone has to bring both along.
class CamScannerOldSelectionSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `one older patch alone still spoofs the signature and the install source`() {
        val root = repoRoot()
        val apk = File(root, "apks/camscanner/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.intsig.camscanner",
            version = "7.31.5.2612090000",
            patchNames = setOf("Remove PDF watermark"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = 73151,
        )

        assertSpoofSignature(
            classes,
            "com.intsig.camscanner",
            "3573b53feb45b6bc34f56abcae5584c0071df854",
            "Lcom/intsig/camscanner/launch/CsApplication;",
        )
        assertInstallSourceSpoofed(classes, "com.android.vending")
    }
}
