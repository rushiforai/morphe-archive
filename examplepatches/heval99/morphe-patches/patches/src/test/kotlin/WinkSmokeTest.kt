import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.MAX_LOAD_SHOW_HOOKS
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.meitu.wink"
private const val VERSION = "3.21.5"
private const val VERSION_CODE = 32105

class WinkSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Wink Google Mobile Ads and AppLovin MAX are disabled`() {
        val root = repoRoot()
        val apk = File(root, "apks/wink/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable ads"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = VERSION_CODE,
        )

        val mobileAds = classes.firstOrNull { it.type == "Lcom/google/android/gms/ads/MobileAds;" }
            ?: error("MobileAds class not found in emitted dexes")
        assertMobileAdsStaticsNeutralised(mobileAds, listOf("initialize"))

        for ((type, names) in GMA_LOAD_HOOKS) {
            assertAllReturnEarly(classes, type, *names.toTypedArray())
        }
        for ((type, names) in MAX_LOAD_SHOW_HOOKS) {
            assertAllReturnEarly(classes, type, *names.toTypedArray())
        }
        assertMaxAdViewHidden(classes)
    }
}
