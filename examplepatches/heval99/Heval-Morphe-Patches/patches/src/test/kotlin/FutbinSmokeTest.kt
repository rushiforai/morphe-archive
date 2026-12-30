import app.template.patches.futbin.misc.rating.GLOBAL_ACTIVITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.futbin"
private const val GMA = "Lcom/google/android/gms/ads/"

class FutbinSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads turns off the ad switch, app ad paths, Anzu and GMA, Disable telemetry turns off Firebase and comScore`() {
        assertEquals(true, app.template.patches.futbin.misc.rating.disableRatingPromptsPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/futbin/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "27.20",
            patchNames = setOf("Disable ads", "Disable telemetry", "Themed icon", "Disable rating prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertThemedIcon(workDir, "@drawable/ic_launcher_foreground", "ic_launcher.xml")

        fun klass(type: String) = classes.firstOrNull { it.type == type }
            ?: error("$type not found in emitted dexes")

        // Disable rating prompts: the only user of Play's review library returns at once.
        val review = classes.filter { it.sourceFile?.startsWith("com.google.android.play:review") == true }.map { it.type }.toSet()
        val askers = classes.filter { it.type !in review }.flatMap { it.methods }
            .filter { m -> m.instructions().any { insn -> insn.methodRef()?.let { it.definingClass in review && it.params() == listOf("Landroid/content/Context;") } == true } }
        assertEquals(listOf(GLOBAL_ACTIVITY), askers.map { it.definingClass }, "users of the review library: ${askers.map { it.name }}")
        assertInserted("rating prompt", askers.single(), mapOf(0 to listOf("return-void")))

        // The app is obfuscated: find its methods by log-line prefix or preference key, as the
        // patch does. returnEarly prepends, so the original strings are still there.
        val appMethods = classes.filter { it.type.startsWith("Lx/") || it.type.startsWith("Lcom/futbin/") }
            .flatMap { it.methods }
        fun byString(prefix: String) = appMethods.filter { m -> m.strings().any { it.startsWith(prefix) } }
            .also { assertEquals(1, it.size, "methods with \"$prefix\": ${it.map { m -> "${m.definingClass}->${m.name}" }}") }
            .single()

        // 1. The isAdAllowed preference getter reads false.
        val adAllowed = appMethods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                "preferences.ad.allowed.key" in it.strings()
        }
        assertForcedBoolean(adAllowed, expected = false, label = "isAdAllowed preference getter")

        // 2. FbApplication's GAM/Nimbus init.
        val initAds = byString("Ad Log -> int GAM")
        assertEquals("Lcom/futbin/FbApplication;", initAds.definingClass)
        assertReturnsEarlyVoid(initAds, label = "FbApplication ad SDK init")

        // 3. GAM controller interstitial show (the Nimbus fallback path).
        assertReturnsEarlyVoid(byString("GAM -> !isInterstitialGapPassed"), label = "GAM showInterstitial")

        // 4. Nimbus init and every request entry point.
        val nimbusInit = byString("GAM -> Nimbus -> initAds")
        assertReturnsEarlyVoid(nimbusInit, label = "Nimbus init")
        assertReturnsEarlyVoid(byString("GAM -> Nimbus -> Bottom loadBottomBanner"), label = "Nimbus bottom banner")
        assertForcedBoolean(byString("Amazon Home MREC: -> APS requested"), expected = false, label = "Nimbus in-feed banner request")
        val nimbusInterstitial = klass(nimbusInit.definingClass).methods.single {
            it.parameterTypes.firstOrNull()?.toString() == "Landroid/app/Activity;" && "interstitial" in it.strings()
        }
        assertReturnsEarlyVoid(nimbusInterstitial, label = "Nimbus interstitial")

        // 5. Anzu slot init: isInitialized() forced false, so the stock "SDK not started" branch
        // hides the ad area and returns before creating an AnzuAdView. The patch replaces the
        // invoke + move-result with const 0 + nop, leaving the stock IF_NEZ branch next.
        val anzu = byString("Anzu consent: [Squad Builder] -> SDK not started").instructions()
        val forcedIndex = anzu.indices.firstOrNull { i ->
            i + 1 < anzu.size && anzu[i + 1].opcode == Opcode.NOP &&
                (anzu[i].opcode == Opcode.CONST_4 || anzu[i].opcode == Opcode.CONST_16) &&
                (anzu[i] as NarrowLiteralInstruction).narrowLiteral == 0
        } ?: error("Anzu init has no forced isInitialized value")
        val forced = anzu[forcedIndex]
        val branch = anzu[forcedIndex + 2]
        assertTrue(
            branch.opcode == Opcode.IF_NEZ &&
                (branch as OneRegisterInstruction).registerA == (forced as OneRegisterInstruction).registerA,
            "Anzu forced value is not followed by the stock IF_NEZ branch: ${branch.opcode}"
        )

        // 6. GMA: both initialize overloads, every format's load entry point, and the
        // app-open preloader.
        val initialize = klass(GMA + "MobileAds;").methods.filter { it.name == "initialize" }
        assertEquals(2, initialize.size, "MobileAds.initialize overloads")
        initialize.forEach { assertReturnsEarlyVoid(it, label = "MobileAds.initialize(${it.parameterTypes.size})") }
        // Rule 9: no MobileAds static can throw for lack of init.
        assertMobileAdsStaticsNeutralised(klass(GMA + "MobileAds;"))

        for (type in listOf(
            GMA + "BaseAdView;",
            GMA + "AdLoader;",
            GMA + "interstitial/InterstitialAd;",
            GMA + "rewarded/RewardedAd;",
            GMA + "rewardedinterstitial/RewardedInterstitialAd;",
            GMA + "appopen/AppOpenAd;",
            GMA + "admanager/AdManagerAdView;",
            GMA + "admanager/AdManagerInterstitialAd;",
        )) {
            val loads = klass(type).methods.filter { (it.name == "load" || it.name == "loadAd") && it.returnType == "V" }
            assertTrue(loads.isNotEmpty(), "$type has no load entry point")
            loads.forEach { assertReturnsEarlyVoid(it, label = "$type.${it.name}") }
        }

        val starts = klass(GMA + "appopen/AppOpenAdPreloader;").methods.filter { it.name == "start" && it.returnType == "Z" }
        assertTrue(starts.isNotEmpty(), "AppOpenAdPreloader has no start(...)")
        starts.forEach { assertForcedBoolean(it, expected = false, label = "AppOpenAdPreloader.start(${it.parameterTypes.size})") }

        // Disable telemetry 1. Firebase Analytics (deactivated TRUE, ad ID FALSE) and the Crashlytics
        // arbiter getter (false); Sessions and Performance are not in the dex.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = false, performance = false)

        // 2. The comScore starter (publisher ID "7161055", getConfiguration + start(Context)) returns at
        // once; behind the return-void it is the stock body.
        val comScoreStarters = appMethods.filter { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() && "7161055" in m.strings() &&
                m.instructions().any { insn ->
                    val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == "Lcom/comscore/Analytics;" && call.name == "start"
                }
        }
        assertEquals(1, comScoreStarters.size, "comScore starters: ${comScoreStarters.map { "${it.definingClass}->${it.name}" }}")
        val comScore = comScoreStarters.single()
        assertReturnsEarlyVoid(comScore, label = "comScore starter ${comScore.definingClass}->${comScore.name}")
        val stockComScore = StockMethods.find(comScore) ?: error("stock comScore starter not found")
        assertEquals(stockComScore.code(), comScore.code().drop(1), "comScore starter: the stock body behind the return changed")
        // The comScore SDK itself and the consent callback that enables Analytics stay stock.
        val comScoreSdk = klass("Lcom/comscore/Analytics;").methods.filter { it.name == "start" && it.implementation != null }
        assertTrue(comScoreSdk.isNotEmpty(), "no concrete comScore Analytics.start")
        comScoreSdk.forEach { assertEquals(StockMethods.find(it)?.code(), it.code(), "comScore Analytics.start changed") }
        val consent = appMethods.filter { m ->
            m.strings().any { it.startsWith("OneTrust -> setupCrashlytics() ") }
        }.also { assertTrue(it.isNotEmpty(), "no OneTrust -> setupCrashlytics() method") }
        consent.forEach { assertEquals(StockMethods.find(it)?.code(), it.code(), "${it.definingClass}->${it.name} changed") }
    }

    // Opcode and reference of every instruction: equal lists mean the stock code.
    private fun Method.code(): List<String> = instructions().map { insn ->
        "${insn.opcode} ${(insn as? ReferenceInstruction)?.reference}"
    }
}
