import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.melodis.midomiMusicIdentifier.freemium"

private fun Instruction.isBooleanField(name: String): Boolean {
    val field = (this as? ReferenceInstruction)?.reference as? FieldReference
    return opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == name
}

/** Each Boolean get([key]) read in [method] is followed by its move-result-object and an overwrite of that register with Boolean.[value]. */
private fun assertConfigReadForced(method: Method, key: String, value: String, label: String) {
    val insns = method.instructions()
    val keys = insns.indices.filter { insns[it].stringRef() == key }
    assertTrue(keys.isNotEmpty(), "$label: no \"$key\" read")
    for (at in keys) {
        val read = (at + 1 until insns.size).first { insns[it].methodRef()?.returnType == "Ljava/lang/Boolean;" }
        val result = insns[read + 1]
        assertEquals(Opcode.MOVE_RESULT_OBJECT, result.opcode, "$label: the \"$key\" read keeps no result")
        val overwrite = insns[read + 2]
        assertTrue(overwrite.isBooleanField(value), "$label: the \"$key\" result is not overwritten with Boolean.$value; got ${overwrite.opcode}")
        assertEquals(
            (result as OneRegisterInstruction).registerA,
            (overwrite as OneRegisterInstruction).registerA,
            "$label: Boolean.$value lands in another register than the \"$key\" result",
        )
    }
}

class SoundHoundSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `The patches change the ad SDKs, the first-party logger, the partner check and the consent form`() {
        val root = repoRoot()
        val apk = File(root, "apks/soundhound/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "10.5.8",
            patchNames = setOf("Disable ads", "Disable telemetry", "Skip ad consent form"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        fun find(type: String) =
            classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        val mobileAds = find("Lcom/google/android/gms/ads/MobileAds;")
        assertReturnsEarlyVoid(
            mobileAds.method("initialize", listOf("Landroid/content/Context;")),
            label = "MobileAds.initialize(Context)",
        )
        assertReturnsEarlyVoid(
            mobileAds.method(
                "initialize",
                listOf(
                    "Landroid/content/Context;",
                    "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;",
                ),
            ),
            label = "MobileAds.initialize(Context, Listener)",
        )
        // Background prefetch must not start either.
        assertReturnsEarlyVoid(
            mobileAds.method(
                "startPreload",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/util/List;",
                    "Lcom/google/android/gms/ads/preload/PreloadCallback;",
                ),
            ),
            label = "MobileAds.startPreload(Context, List, PreloadCallback)",
        )
        // Rule 9: no MobileAds static can throw for lack of init.
        assertMobileAdsStaticsNeutralised(mobileAds)

        // AdView only inherits loadAd from BaseAdView.
        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/BaseAdView;")
                .method("loadAd", listOf("Lcom/google/android/gms/ads/AdRequest;")),
            label = "BaseAdView.loadAd(AdRequest)",
        )

        val adLoader = find("Lcom/google/android/gms/ads/AdLoader;")
        assertReturnsEarlyVoid(
            adLoader.method("loadAd", listOf("Lcom/google/android/gms/ads/AdRequest;")),
            label = "AdLoader.loadAd(AdRequest)",
        )
        assertReturnsEarlyVoid(
            adLoader.method(
                "loadAds",
                listOf("Lcom/google/android/gms/ads/AdRequest;", "I"),
            ),
            label = "AdLoader.loadAds(AdRequest, int)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/interstitial/InterstitialAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Lcom/google/android/gms/ads/AdRequest;",
                    "Lcom/google/android/gms/ads/interstitial/InterstitialAdLoadCallback;",
                ),
            ),
            label = "InterstitialAd.load(Context, String, AdRequest, Callback)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/rewarded/RewardedAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Lcom/google/android/gms/ads/AdRequest;",
                    "Lcom/google/android/gms/ads/rewarded/RewardedAdLoadCallback;",
                ),
            ),
            label = "RewardedAd.load(Context, String, AdRequest, Callback)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Lcom/google/android/gms/ads/AdRequest;",
                    "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAdLoadCallback;",
                ),
            ),
            label = "RewardedInterstitialAd.load(Context, String, AdRequest, Callback)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/appopen/AppOpenAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Lcom/google/android/gms/ads/AdRequest;",
                    "Lcom/google/android/gms/ads/appopen/AppOpenAd\$AppOpenAdLoadCallback;",
                ),
            ),
            label = "AppOpenAd.load(Context, String, AdRequest, Callback)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/admanager/AdManagerAdView;")
                .method(
                    "loadAd",
                    listOf("Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;"),
                ),
            label = "AdManagerAdView.loadAd(AdManagerAdRequest)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;",
                    "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAdLoadCallback;",
                ),
            ),
            label = "AdManagerInterstitialAd.load(Context, String, AdManagerAdRequest, Callback)",
        )

        assertReturnsEarlyVoid(
            find("Lcom/facebook/ads/AudienceNetworkAds;")
                .method("initialize", listOf("Landroid/content/Context;")),
            label = "AudienceNetworkAds.initialize(Context)",
        )

        // ---- Disable telemetry ----
        fun ClassDef.hasString(value: String) = methods.any { m -> m.instructions().any { it.stringRef() == value } }
        fun Method.calls(owner: String, name: String) = instructions().count {
            val ref = it.methodRef()
            ref?.definingClass == owner && ref.name == name
        }

        // 1. Firebase (obfuscated SDK classes, found by the manifest keys like the shared helper):
        // the analytics deactivated read answers TRUE and the adid read FALSE, the Crashlytics
        // arbiter getter answers false, the Sessions override answers Boolean.FALSE.
        val deactivatedReaders = classes.flatMap { c ->
            c.methods.filter { m -> m.instructions().any { it.stringRef() == "firebase_analytics_collection_deactivated" } }
        }
        assertTrue(deactivatedReaders.isNotEmpty(), "no analytics deactivated reader")
        deactivatedReaders.forEach {
            assertConfigReadForced(it, "firebase_analytics_collection_deactivated", "TRUE", "${it.definingClass}->${it.name}")
        }
        classes.flatMap { c ->
            c.methods.filter { m -> m.instructions().any { it.stringRef() == "google_analytics_adid_collection_enabled" } }
        }.also { assertTrue(it.isNotEmpty(), "no analytics adid reader") }.forEach {
            assertConfigReadForced(it, "google_analytics_adid_collection_enabled", "FALSE", "${it.definingClass}->${it.name}")
        }
        val arbiterGetters = classes.filter { it.hasString("firebase_crashlytics_collection_enabled") }.flatMap { c ->
            c.methods.filter {
                AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
            }
        }
        assertEquals(1, arbiterGetters.size, "one Crashlytics data collection getter")
        assertForcedBoolean(arbiterGetters.single(), expected = false, label = "Crashlytics isAutomaticDataCollectionEnabled")
        val sessionsOverride = classes.flatMap { c ->
            c.methods.filter { m ->
                m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() &&
                    m.instructions().any { it.stringRef() == "firebase_sessions_enabled" }
            }
        }.single()
        assertChangedFromStock(sessionsOverride, "Sessions override")
        sessionsOverride.instructions().let {
            assertTrue(it[0].isBooleanField("FALSE") && it[1].opcode == Opcode.RETURN_OBJECT, "Sessions override must return Boolean.FALSE first")
            assertEquals((it[0] as OneRegisterInstruction).registerA, (it[1] as OneRegisterInstruction).registerA, "Sessions override returns another register")
        }

        // 2. First-party logger: log returns at once; addLogToQueue (session bookkeeping) is stock.
        val loggerBase = find("Lcom/soundhound/logger/LoggerBase;")
        assertReturnsEarlyVoid(loggerBase.method("log", listOf("Lcom/soundhound/logger/LogEvent;")), label = "LoggerBase.log(LogEvent)")
        val addLogToQueue = loggerBase.method("addLogToQueue", listOf("Lcom/soundhound/logger/LogEvent;"))
        assertEquals(Opcode.MONITOR_ENTER, addLogToQueue.instructions().first().opcode, "LoggerBase.addLogToQueue must stay stock")

        // 3. Uploader: uploadFile answers true without sending; uploadFiles still deletes the file
        // and notifies the logger service.
        val uploader = find("Lcom/soundhound/logger/processor/fileprocessor/FileUploader;")
        assertForcedBoolean(uploader.method("uploadFile", listOf("Ljava/io/File;")), expected = true, label = "FileUploader.uploadFile(File)")
        val uploadFiles = uploader.method("uploadFiles")
        assertEquals(1, uploadFiles.calls("Ljava/io/File;", "delete"), "uploadFiles must still delete the sent file")
        assertEquals(
            1,
            uploadFiles.calls("Lcom/soundhound/logger/LoggerBase\$UploadLogsEventCompletionNotifier;", "uploadComplete"),
            "uploadFiles must still notify the logger service",
        )

        // 4. Localytics profile attributes.
        val loggerMgr = find("Lcom/melodis/midomiMusicIdentifier/appcommon/logger/LoggerMgr;")
        val scope = "Lcom/localytics/androidx/Localytics\$ProfileScope;"
        assertReturnsEarlyVoid(
            loggerMgr.method("setLLProfileAttribute", listOf("Ljava/lang/String;", "Ljava/lang/String;", scope)),
            label = "LoggerMgr.setLLProfileAttribute(String, String, ProfileScope)",
        )
        assertReturnsEarlyVoid(
            loggerMgr.method("setLLProfileAttribute", listOf("Ljava/lang/String;", "J", scope)),
            label = "LoggerMgr.setLLProfileAttribute(String, long, ProfileScope)",
        )

        // 5. Partner check: the partner list is Collections.emptyList(), and update() keeps its
        // update request and response handling but no longer sends the "partners" report.
        assertReturnsMethodCall(
            find("Lcom/soundhound/serviceapi/response/CheckForUpdateResponse\$UpdateInformation;").method("getPartners"),
            targetClass = "Ljava/util/Collections;",
            targetName = "emptyList",
            label = "UpdateInformation.getPartners()",
        )
        val update = find("Lcom/melodis/midomiMusicIdentifier/appcommon/application/CheckForUpdateThread;").method("update", listOf())
        val stockUpdate = StockMethods.find(update) ?: error("stock CheckForUpdateThread.update() missing")
        val serviceApi = "Lcom/soundhound/serviceapi/ServiceApi;"
        assertEquals(2, stockUpdate.calls(serviceApi, "makeRequest"), "stock update() sends the update request and the partners report")
        assertEquals(1, update.calls(serviceApi, "makeRequest"), "patched update() keeps only the update request")
        val insns = update.instructions()
        val partners = insns.indexOfFirst { it.stringRef() == "partners" }
        val response = insns.indexOfFirst {
            it.methodRef()?.let { r -> r.definingClass.endsWith("/CheckForUpdateSet;") && r.name == "response" } == true
        }
        val request = insns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == serviceApi && r.name == "makeRequest" } == true }
        assertTrue(request in 0 until partners && response in 0 until partners, "the update request and its response handling stay before \"partners\"")
        assertEquals(stockUpdate.instructions().size, insns.size, "update() must only swap the report call, not add or drop instructions")
        assertTrue(insns.drop(partners).any { it.opcode == Opcode.NOP }, "the partners report call must be a nop")

        // 6. Facebook SDK flags.
        val facebook = find("Lcom/facebook/FacebookSdk;")
        assertForcedBoolean(facebook.method("getAutoLogAppEventsEnabled", listOf()), expected = false, label = "FacebookSdk.getAutoLogAppEventsEnabled")
        assertForcedBoolean(facebook.method("getAdvertiserIDCollectionEnabled", listOf()), expected = false, label = "FacebookSdk.getAdvertiserIDCollectionEnabled")

        // 7. Skip ad consent form: after the consent check the splash screen goes on as when there is no form to load.
        val manager = "Lcom/soundhound/android/adverts/ump/ConsentManager;"
        val checked = classes.theMethod("consent check") { it.definingClass == manager && "Consent update success. Status=" in it.strings() }
        val stockChecked = stockOf(checked).instructions()
        val available = stockChecked.indices.filter { stockChecked[it].methodRef()?.name == "isConsentFormAvailable" }
        assertEquals(2, available.size, "the check logs whether there is a form, then asks for it")
        val without = assertGoesOnWithoutForm("consent check", checked, branch = available.last() + 2)
        // INSTANCE.finish(callback, activity), with this lambda's own (consent, activity, callback) parameters.
        val first = stockOf(checked).implementation!!.registerCount - 3
        assertEquals("$manager->INSTANCE:$manager", stockChecked[without].fieldRef().toString(), "without a form: the manager")
        val instance = stockChecked[without].registerOf()
        assertEquals(
            "invoke-direct[$instance, ${first + 2}, ${first + 1}] $manager->finish(Lkotlin/jvm/functions/Function0;Landroid/app/Activity;)V",
            stockChecked[without + 1].code(), "without a form: the callback",
        )
        assertEquals(Opcode.RETURN_VOID, stockChecked[without + 2].opcode, "without a form: more than the callback")
        assertCallsBackOnce("consent check", classes, stockChecked[without + 1].methodRef()!!)
    }
}
