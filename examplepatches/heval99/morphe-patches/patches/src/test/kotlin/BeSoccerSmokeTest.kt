import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.resultadosfutbol.mobile"
private const val SDK = "Lcom/google/android/libraries/ads/mobile/sdk/"
private const val AD_LOAD_CALLBACK = "${SDK}common/AdLoadCallback;"
private const val AD_REQUEST = "${SDK}common/AdRequest;"

class BeSoccerSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `license check is skipped and Google Mobile Ads never initializes or loads`() {
        val root = repoRoot()
        val apk = File(root, "apks/besoccer/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "6.8.0",
            patchNames = setOf("Disable license check", "Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun klass(type: String) = byType[type] ?: error("$type not found in emitted dexes")

        fun assertAllNeutered(owner: String, vararg names: String) {
            for (name in names) {
                val targets = klass(owner).methods.filter {
                    it.implementation != null && it.returnType == "V" && it.name == name
                }
                assertTrue(targets.isNotEmpty(), "no concrete void $owner->$name")
                targets.forEach { assertReturnsEarlyVoid(it, label = "$owner->${it.name}${it.parameterTypes}") }
            }
        }

        // PairIP license check.
        assertReturnsEarlyVoid(
            klass("Lcom/pairip/licensecheck/LicenseClient;").method("checkLicense", listOf("Landroid/content/Context;")),
            label = "LicenseClient.checkLicense(Context)",
        )

        // 1. MobileAds: the init the app calls (Companion.initialize with its listener), every void
        //    that throws without init, and putPublisherFirstPartyIdEnabled answering false.
        val companion = "${SDK}MobileAds\$Companion;"
        assertReturnsEarlyVoid(
            klass(companion).method(
                "initialize",
                listOf(
                    "Landroid/content/Context;",
                    "${SDK}initialization/InitializationConfig;",
                    "${SDK}initialization/OnAdapterInitializationCompleteListener;",
                ),
            ),
            label = "MobileAds.Companion.initialize(Context, InitializationConfig, listener)",
        )
        for (owner in listOf("${SDK}MobileAds;", companion)) {
            assertAllNeutered(
                owner, "initialize", "initializeAdapters", "setRequestConfiguration", "setUserMutedApp",
                "setUserControlledAppVolume", "registerWebView", "openDebugMenu", "openAdInspector", "generateSignal",
            )
            assertForcedBoolean(
                klass(owner).method("putPublisherFirstPartyIdEnabled", listOf("Z")),
                expected = false,
                label = "$owner->putPublisherFirstPartyIdEnabled",
            )
        }

        // 2. Loads: the exact entry points the app calls, then every void load on each format.
        assertReturnsEarlyVoid(
            klass("${SDK}banner/AdView;").method("loadAd", listOf("${SDK}banner/BannerAdRequest;", AD_LOAD_CALLBACK)),
            label = "AdView.loadAd(BannerAdRequest, AdLoadCallback)",
        )
        assertReturnsEarlyVoid(
            klass("${SDK}nativead/NativeAdLoader\$Companion;").method(
                "load", listOf("${SDK}nativead/NativeAdRequest;", "${SDK}nativead/NativeAdLoaderCallback;"),
            ),
            label = "NativeAdLoader.Companion.load(NativeAdRequest, NativeAdLoaderCallback)",
        )
        for (format in listOf("interstitial/InterstitialAd", "rewarded/RewardedAd", "appopen/AppOpenAd")) {
            assertReturnsEarlyVoid(
                klass("$SDK$format\$Companion;").method("load", listOf(AD_REQUEST, AD_LOAD_CALLBACK)),
                label = "$format.Companion.load(AdRequest, AdLoadCallback)",
            )
        }
        assertAllNeutered("${SDK}banner/AdView;", "loadAd", "loadFromAdResponse")
        for (format in listOf(
            "banner/BannerAd", "interstitial/InterstitialAd", "rewarded/RewardedAd",
            "rewardedinterstitial/RewardedInterstitialAd", "appopen/AppOpenAd", "nativead/NativeAdLoader",
        )) {
            assertAllNeutered("$SDK$format;", "load", "loadFromAdResponse")
            assertAllNeutered("$SDK$format\$Companion;", "load", "loadFromAdResponse")
        }

        // 3. Every app call into MobileAds or a load lands on a method that returns at once (the
        //    same scan as the patch; getVersion/isInitialized/getInitializationStatus are safe).
        val safe = setOf("getVersion", "isInitialized", "getInitializationStatus")
        val appCalls = mutableSetOf<String>()
        for (classDef in classes) {
            if (classDef.type.startsWith("Lcom/google/") || classDef.type.startsWith("Lads_mobile_sdk/")) continue
            for (method in classDef.methods) {
                for (instruction in method.instructions()) {
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (!ref.definingClass.startsWith(SDK)) continue
                    val isMobileAds = ref.definingClass == "${SDK}MobileAds;" || ref.definingClass == companion
                    if (!isMobileAds && ref.name !in setOf("load", "loadAd", "loadFromAdResponse")) continue
                    if (isMobileAds && ref.name in safe) continue
                    val target = klass(ref.definingClass).methods.firstOrNull {
                        it.name == ref.name && it.returnType == ref.returnType &&
                            it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
                    }
                    val label = "${classDef.type}->${method.name} calls ${ref.definingClass}->${ref.name}"
                    assertTrue(target != null, "$label: target not found")
                    if (target!!.returnType == "Z") {
                        assertForcedBoolean(target, expected = false, label = label)
                    } else {
                        assertReturnsEarlyVoid(target, label = label)
                    }
                    appCalls += "${ref.definingClass}->${ref.name}"
                }
            }
        }
        // The calls 6.6.0 makes; if one disappears the app has moved and the test must be revisited.
        val expected = setOf(
            "$companion->initialize", "$companion->setUserMutedApp", "$companion->setRequestConfiguration",
            "$companion->registerWebView", "${SDK}banner/AdView;->loadAd",
            "${SDK}nativead/NativeAdLoader\$Companion;->load", "${SDK}interstitial/InterstitialAd\$Companion;->load",
            "${SDK}rewarded/RewardedAd\$Companion;->load", "${SDK}appopen/AppOpenAd\$Companion;->load",
        )
        assertTrue(appCalls.containsAll(expected), "app no longer makes ${expected - appCalls}; found $appCalls")

        assertTelemetryDisabled(classes)
    }

    /** Disable telemetry, every target found the way the patch finds it. */
    private fun assertTelemetryDisabled(classes: List<ClassDef>) {
        // 1. Firebase switches. The Crashlytics getter: the synchronized instance ()Z with
        //    Log.isLoggable("FirebaseCrashlytics") in the class that holds the manifest key.
        val crashlyticsGetters = classes.filter { it.holds("firebase_crashlytics_collection_enabled") }.flatMap { classDef ->
            classDef.methods.filter { method ->
                AccessFlags.DECLARED_SYNCHRONIZED.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "Z" && method.parameterTypes.isEmpty() && "FirebaseCrashlytics" in method.strings() &&
                    method.calls().any { it.definingClass == "Landroid/util/Log;" && it.name == "isLoggable" }
            }
        }
        assertEquals(1, crashlyticsGetters.size, "Crashlytics getters: ${crashlyticsGetters.map { "${it.definingClass}->${it.name}" }}")
        assertFirebaseSwitchesForced(
            classes, analytics = true, crashlytics = true, sessions = true, performance = true,
            crashlyticsGetter = crashlyticsGetters.single(),
        )
        assertStockBehind(crashlyticsGetters.single(), added = 2, label = "Crashlytics data collection getter")

        // 2. AppsFlyer: the sending entry points of every implementation return at once; the
        //    uninstall-token update (push) is the stock method.
        val appsFlyer = classes.filter { it.superclass == "Lcom/appsflyer/AppsFlyerLib;" }
        assertTrue(appsFlyer.isNotEmpty(), "no AppsFlyerLib implementation")
        val sending = setOf("start", "logEvent", "logSession", "logAdRevenue", "sendAdRevenue", "sendAdImpression")
        val neutered = mutableSetOf<String>()
        for (impl in appsFlyer) {
            for (method in impl.methods.filter { it.name in sending && it.returnType == "V" && it.implementation != null }) {
                val label = "${impl.type}->${method.name}${method.parameterTypes}"
                assertReturnsEarlyVoid(method, label = label)
                assertStockBehind(method, added = 1, label = label)
                neutered += method.name
            }
            impl.methods.filter { it.name == "updateServerUninstallToken" && it.implementation != null }.forEach {
                assertStockBody(it, "${impl.type}->updateServerUninstallToken")
            }
        }
        // The calls the app makes (init in its startup coroutine, start on session ready, logEvent,
        // logAdRevenue); if one disappears the SDK or the app has moved.
        assertTrue(neutered.containsAll(setOf("start", "logEvent", "logSession", "logAdRevenue")), "AppsFlyer methods neutered: $neutered")

        // 3. Facebook App Events: the core logEvent (String, Double, Bundle, Z, UUID, operational
        //    parameters) with the kill-switch string returns at once.
        val logEvents = classes.flatMap { it.methods }.filter { method ->
            val parameters = method.parameterTypes.map(CharSequence::toString)
            method.returnType == "V" && "app_events_killswitch" in method.strings() && parameters.size == 6 &&
                parameters.take(5) == listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
        }
        assertEquals(1, logEvents.size, "Facebook logEvent candidates: ${logEvents.map { "${it.definingClass}->${it.name}" }}")
        assertReturnsEarlyVoid(logEvents.single(), label = "Facebook App Events logEvent")
        assertStockBehind(logEvents.single(), added = 1, label = "Facebook App Events logEvent")

        // 4. Facebook UserSettings: the auto-log getter and the advertiser ID getter answer false;
        //    the other setting getters are the stock methods.
        val settings = classes.single { it.holds("com.facebook.sdk.AutoLogAppEventsEnabled") && it.methods.any { m -> m.name == "<clinit>" } }
        val getters = settings.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
        val autoLog = getters.single { "auto_log_app_events_enabled" in it.strings() }
        assertForcedBoolean(autoLog, expected = false, label = "Facebook getAutoLogAppEventsEnabled")
        assertStockBehind(autoLog, added = 2, label = "Facebook getAutoLogAppEventsEnabled")
        val clinit = settings.method("<clinit>").instructions()
        val keyAt = clinit.indexOfFirst { it.stringValue() == "com.facebook.sdk.AdvertiserIDCollectionEnabled" }
        assertTrue(keyAt >= 0, "advertiser ID key not in the Facebook UserSettings initializer")
        val field = clinit.drop(keyAt + 1).first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()
        val advertiserId = getters.filter { getter ->
            getter.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef().name == field.name && it.fieldRef().definingClass == field.definingClass }
        }
        assertEquals(1, advertiserId.size, "Facebook advertiser ID getters: ${advertiserId.map { it.name }}")
        assertForcedBoolean(advertiserId.single(), expected = false, label = "Facebook getAdvertiserIDCollectionEnabled")
        assertStockBehind(advertiserId.single(), added = 2, label = "Facebook getAdvertiserIDCollectionEnabled")
        (getters - autoLog - advertiserId.single()).forEach { assertStockBody(it, "Facebook UserSettings->${it.name}") }
    }
}

private fun Instruction.stringValue(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.fieldRef(): FieldReference = (this as ReferenceInstruction).reference as FieldReference
private fun Method.strings(): List<String> = instructions().mapNotNull { it.stringValue() }
private fun Method.calls(): List<MethodReference> = instructions().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
private fun ClassDef.holds(value: String) = methods.any { value in it.strings() }

/** Opcode and reference of every instruction, enough to tell the stock code apart. */
private fun List<Instruction>.shape(): List<String> = map { insn ->
    insn.opcode.name + ((insn as? ReferenceInstruction)?.let { " " + ReferenceUtil.getReferenceString(it.reference) } ?: "") +
        ((insn as? OneRegisterInstruction)?.let { " a=${it.registerA}" } ?: "")
}

private fun stock(method: Method, label: String): Method =
    StockMethods.find(method) ?: error("$label: no stock method to compare with")

/** Behind the [added] injected instructions the method is the stock code, registers included. */
private fun assertStockBehind(method: Method, added: Int, label: String) {
    assertEquals(stock(method, label).instructions().shape(), method.instructions().drop(added).shape(), "$label: the code behind the early return is not the stock code")
}

private fun assertStockBody(method: Method, label: String) {
    assertEquals(stock(method, label).instructions().shape(), method.instructions().shape(), "$label changed")
}
