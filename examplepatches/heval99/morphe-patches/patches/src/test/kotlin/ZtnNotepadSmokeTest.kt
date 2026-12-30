import app.template.patches.ztnnotepad.telemetry.APPVESTOR_BILLING_NO_OPS
import app.template.patches.ztnnotepad.telemetry.APPVESTOR_BILLING_STATS
import app.template.patches.ztnnotepad.telemetry.APPVESTOR_STATS
import app.template.patches.ztnnotepad.telemetry.APPVESTOR_STATS_NO_OPS
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.ztnstudio.notepad"

private val AD_LOADS = mapOf(
    "Lcom/applovin/mediation/ads/MaxAdView;" to listOf("loadAd", "startAutoRefresh"),
    "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to listOf("loadAd", "showAd"),
    "Lcom/applovin/mediation/ads/MaxRewardedAd;" to listOf("loadAd", "showAd"),
    "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to listOf("loadAd", "showAd"),
    "Lcom/applovin/mediation/nativeAds/MaxNativeAdLoader;" to listOf("loadAd"),
    "Lcom/google/android/gms/ads/BaseAdView;" to listOf("loadAd"),
    "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" to listOf("loadAd"),
    "Lcom/google/android/gms/ads/AdLoader;" to listOf("loadAd", "loadAds"),
    "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to listOf("load"),
    "Lcom/facebook/ads/InterstitialAd;" to listOf("loadAd"),
    "Lcom/facebook/ads/AdView;" to listOf("loadAd"),
    "Lcom/facebook/ads/RewardedVideoAd;" to listOf("loadAd"),
)

class ZtnNotepadSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `premium getters are forced, every ad SDK load is neutered and telemetry is off`() {
        val root = repoRoot()
        val apk = File(root, "apks/ztnnotepad/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "5.4.4.19080",
            patchNames = setOf("Enable Premium", "Disable ads", "Disable telemetry", "Themed icon"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertThemedIcon(workDir, "@drawable/ic_launcher_foreground", "ic_launcher.xml")
        fun klass(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        val premiumData = klass("Lcom/ztnstudio/notepad/buy_ad_free/billing/model/UserPremiumData;")
        val premiumGetter = premiumData.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        assertForcedBoolean(premiumGetter, expected = true, label = "UserPremiumData.${premiumGetter.name}()")

        // The forced body no longer holds the pref key, so find the getter by shape only.
        val adFree = klass("Lcom/ztnstudio/notepad/buy_ad_free/BuyAdFreePreferenceHelper;")
        val adFreeGetter = adFree.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        assertForcedBoolean(adFreeGetter, expected = true, label = "BuyAdFreePreferenceHelper.${adFreeGetter.name}()")

        // 5.4.4 mediates through AppLovin MAX with Meta and GMA underneath: every load is neutered.
        val diagnostics = "emitted classes=${classes.size}"
        for ((owner, names) in AD_LOADS) {
            val cls: ClassDef = klass(owner)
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
        assertMaxAdViewHidden(classes)

        // Disable telemetry 1: Firebase Analytics, Crashlytics and Sessions switches (no Performance).
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // Disable telemetry 2: the Meta logging setup and event sender, found by their log lines and
        // shape as the patch does, return at once; the stock body stays behind the return.
        fun Method.holds(prefix: String) = implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith(prefix) == true
        } == true
        fun holder(prefix: String, parameters: List<String>): Method = classes.flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == parameters && it.holds(prefix)
        }
        val setup = holder("Initialised (isLoggingEnabled=", listOf("Landroid/app/Application;"))
        assertReturnsEarlyVoid(setup, "Meta logging setup ${setup.definingClass}->${setup.name}", diagnostics)
        assertTrue(
            setup.implementation!!.instructions.any {
                (it as? ReferenceInstruction)?.reference?.toString()?.startsWith("Lcom/facebook/appevents/AppEventsLogger\$Companion;") == true
            },
            "Meta logging setup no longer holds its stock AppEventsLogger activation",
        )
        val sender = holder(
            "Logging Meta event: ",
            listOf("Lcom/facebook/appevents/AppEventsLogger;", "Ljava/lang/String;", "Ljava/lang/String;", "D"),
        )
        assertReturnsEarlyVoid(sender, "Meta event sender ${sender.definingClass}->${sender.name}", diagnostics)

        // Disable telemetry 3: every Appvestor stats setup / dispatch void returns at once.
        for ((owner, names) in listOf(APPVESTOR_STATS to APPVESTOR_STATS_NO_OPS, APPVESTOR_BILLING_STATS to APPVESTOR_BILLING_NO_OPS)) {
            val cls = klass(owner)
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
    }
}
