import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "dk.bold"

private val GMA_HOOKS = mapOf(
    "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
    "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" to setOf("loadAd"),
    "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load"),
)

class BoldSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.type(type: String): ClassDef =
        firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

    @Test
    fun `Disable ads neuters every Google Mobile Ads load and Disable telemetry turns Firebase off`() {
        val root = repoRoot()
        val apk = File(root, "apks/bold/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "6.5.2",
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"

        for ((owner, names) in GMA_HOOKS) {
            val cls = classes.type(owner)
            for (name in names) {
                val methods = cls.methods.filter {
                    it.name == name && it.returnType == "V" && it.implementation != null
                }
                assertTrue(methods.isNotEmpty(), "$owner has no concrete void $name")
                methods.forEach {
                    assertReturnsEarlyVoid(it, "$owner->$name(${it.parameterTypes.joinToString()})", diagnostics)
                }
            }
        }

        // Disable telemetry: measurement logEvent returns, the Crashlytics collection arbiter and
        // Firebase Performance answer false.
        classes.type("Lcom/google/android/gms/measurement/api/AppMeasurementSdk;").methods
            .filter { it.name == "logEvent" && it.implementation != null }
            .also { assertTrue(it.isNotEmpty(), "AppMeasurementSdk has no concrete logEvent") }
            .forEach { assertReturnsEarlyVoid(it, "AppMeasurementSdk.logEvent", diagnostics) }
        val holders = classes.filter { c ->
            c.methods.any { m ->
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "firebase_crashlytics_collection_enabled"
                } == true
            }
        }
        assertTrue(holders.isNotEmpty(), "no Crashlytics collection holder found\n$diagnostics")
        holders.forEach { h ->
            h.methods.filter { it.implementation != null && it.returnType == "Z" && it.parameterTypes.isEmpty() }
                .forEach { assertForcedBoolean(it, expected = false, label = "${h.type}->${it.name}", diagnostics) }
        }
        assertForcedBoolean(
            classes.type("Lcom/google/firebase/perf/config/ConfigResolver;").method("isPerformanceMonitoringEnabled", emptyList()),
            expected = false, label = "ConfigResolver.isPerformanceMonitoringEnabled", diagnostics,
        )
    }
}
