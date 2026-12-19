import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "lequipe.fr"
private const val GMA = "Lcom/google/android/gms/ads/"
private const val AD_MANAGER_REQUEST = "${GMA}admanager/AdManagerAdRequest;"
private val LOAD_NAMES = setOf("load", "loadAd", "loadAds")
private val RETURNS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)
private val LOAD_CLASSES = listOf(
    "BaseAdView",
    "AdLoader",
    "admanager/AdManagerAdView",
    "admanager/AdManagerInterstitialAd",
    "interstitial/InterstitialAd",
    "rewarded/RewardedAd",
    "rewardedinterstitial/RewardedInterstitialAd",
    "appopen/AppOpenAd",
).map { "$GMA$it;" }

// Types the runtime provides; anything else an injected instruction names must be in the dex.
private val FRAMEWORK_PREFIXES = listOf("Ljava/", "Ljavax/", "Landroid/", "Ldalvik/", "[")

class LequipeSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads neuters every GMA load, Disable telemetry silences Firebase, Chartbeat, Piano and Facebook`() {
        val root = repoRoot()
        val apk = File(root, "apks/lequipe/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "10.73.0",
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun classDef(type: String) = byType[type] ?: error("$type not found in emitted dexes")
        val hooked = mutableListOf<Method>()

        // Step 1 (rule 9): every MobileAds static void, registerWebView included (the app calls it).
        val mobileAds = classDef("${GMA}MobileAds;")
        assertMobileAdsStaticsNeutralised(mobileAds, GMA_THROWING_STATICS + "registerWebView")
        hooked += mobileAds.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
                (it.returnType == "V" && it.name != "<clinit>" || it.name == "putPublisherFirstPartyIdEnabled")
        }

        // Step 2: the mandatory loads, then every concrete void load / loadAd / loadAds.
        val required = listOf(
            classDef("${GMA}admanager/AdManagerAdView;").method("loadAd", listOf(AD_MANAGER_REQUEST)),
            classDef("${GMA}admanager/AdManagerInterstitialAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    AD_MANAGER_REQUEST,
                    "${GMA}admanager/AdManagerInterstitialAdLoadCallback;",
                ),
            ),
            classDef("${GMA}BaseAdView;").method("loadAd", listOf("${GMA}AdRequest;")),
            classDef("${GMA}interstitial/InterstitialAd;").method(
                "load",
                listOf(
                    "Landroid/content/Context;",
                    "Ljava/lang/String;",
                    "${GMA}AdRequest;",
                    "${GMA}interstitial/InterstitialAdLoadCallback;",
                ),
            ),
        )
        required.forEach {
            assertTrue(it.implementation != null, "${it.label()} is not concrete")
            assertReturnsEarlyVoid(it, label = it.label())
        }
        val loads = LOAD_CLASSES.mapNotNull { byType[it] }.flatMap { classDef ->
            classDef.methods.filter { it.name in LOAD_NAMES && it.returnType == "V" && it.implementation != null }
        }
        loads.forEach { assertReturnsEarlyVoid(it, label = it.label()) }
        hooked += loads

        // Step 3: every GMA load call in the APK resolves (class, then superclasses) to a patched
        // load. The app's banner coroutine(s) call AdManagerAdView.loadAd (two in 10.70.0, one in 10.71.1) and its bidding
        // interstitial calls AdManagerInterstitialAd.load (v21$h$a, mh3$f$a, w21$f$a in 10.70.0);
        // they are found by what they call, the same way the patch checks them.
        val patchedKeys = loads.map { it.key() }.toSet()
        val appCallers = mutableMapOf<String, MutableSet<String>>()
        for (caller in classes) {
            for (method in caller.methods) {
                for (instruction in method.instructions()) {
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (!ref.definingClass.startsWith(GMA) || ref.name !in LOAD_NAMES || ref.returnType != "V") continue
                    val target = resolve(byType, ref)
                    assertTrue(
                        target != null && target.key() in patchedKeys,
                        "${caller.type}->${method.name} calls $ref, which resolves to unpatched ${target?.key()}",
                    )
                    if (!caller.type.startsWith("Lcom/google/")) {
                        appCallers.getOrPut(target!!.key()) { mutableSetOf() } += caller.type
                    }
                }
            }
        }
        val bannerCallers = appCallers[required[0].key()].orEmpty()
        val interstitialCallers = appCallers[required[1].key()].orEmpty()
        assertTrue(
            bannerCallers.isNotEmpty(),
            "expected the banner coroutine to call AdManagerAdView.loadAd, found $bannerCallers",
        )
        assertTrue(
            interstitialCallers.isNotEmpty(),
            "expected the bidding interstitial to call AdManagerInterstitialAd.load, found none",
        )

        // ---- Disable telemetry ----
        fun Method.strings() = instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        fun methodsWith(value: String) = classes.flatMap { c -> c.methods.filter { value in it.strings() } }
        fun Method.params() = parameterTypes.map(CharSequence::toString)

        // Step T1: Firebase switches. Every "deactivated" read is overwritten with TRUE and every adid
        // read with FALSE in the register the read landed in.
        for ((key, value) in listOf(
            "firebase_analytics_collection_deactivated" to "TRUE",
            "google_analytics_adid_collection_enabled" to "FALSE",
        )) {
            val readers = methodsWith(key)
            assertTrue(readers.isNotEmpty(), "no \"$key\" reader")
            for (method in readers) {
                assertChangedFromStock(method, "\"$key\" reader ${method.label()}")
                val insns = method.instructions()
                insns.indices.filter { ((insns[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == key }.forEach { at ->
                    val call = (at + 1 until insns.size).first {
                        val ref = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null && ref.returnType == "Ljava/lang/Boolean;" && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                    }
                    val result = insns[call + 1] as OneRegisterInstruction
                    val overwrite = insns[call + 2]
                    val field = (overwrite as? ReferenceInstruction)?.reference as? FieldReference
                    assertTrue(
                        insns[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT && overwrite.opcode == Opcode.SGET_OBJECT &&
                            field?.definingClass == "Ljava/lang/Boolean;" && field.name == value &&
                            (overwrite as OneRegisterInstruction).registerA == result.registerA,
                        "\"$key\" read in ${method.label()} is not overwritten with Boolean.$value in its result register",
                    )
                }
            }
        }
        fun assertReturnsFalseObject(method: Method, label: String) {
            assertChangedFromStock(method, label)
            val insns = method.instructions()
            val field = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
            assertTrue(
                insns[0].opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == "FALSE" &&
                    insns[1].opcode == Opcode.RETURN_OBJECT &&
                    (insns[1] as OneRegisterInstruction).registerA == (insns[0] as OneRegisterInstruction).registerA,
                "$label must return Boolean.FALSE at once",
            )
        }
        val arbiter = classDef("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;")
        assertForcedBoolean(
            arbiter.methods.single {
                AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
            },
            expected = false,
            label = "Crashlytics isAutomaticDataCollectionEnabled",
        )
        assertReturnsFalseObject(
            classDef("Lcom/google/firebase/sessions/settings/LocalOverrideSettings;").method("getSessionEnabled"),
            "Sessions LocalOverrideSettings.getSessionEnabled",
        )
        val perfForced = classDef("Lcom/google/firebase/perf/config/ConfigResolver;").methods.filter { m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() && m.instructions().size >= 2 &&
                m.instructions()[0].opcode == Opcode.SGET_OBJECT && m.instructions()[1].opcode == Opcode.RETURN_OBJECT &&
                ((m.instructions()[0] as ReferenceInstruction).reference as FieldReference).name == "FALSE" &&
                StockMethods.find(m)?.instructions()?.firstOrNull()?.opcode != Opcode.SGET_OBJECT
        }
        assertEquals(1, perfForced.size, "expected one Performance collection reader forced to FALSE, found ${perfForced.map { it.name }}")
        assertReturnsFalseObject(perfForced.single(), "Performance collection reader ${perfForced.single().name}")

        // kotlin.Unit as this build names it, and the INSTANCE every suspend hook must return.
        val unitType = classes.single { c -> c.methods.any { it.name == "toString" && "kotlin.Unit" in it.strings() } }.type
        fun assertReturnsUnit(method: Method, label: String) {
            assertChangedFromStock(method, label)
            val insns = method.instructions()
            val field = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
            assertTrue(
                insns[0].opcode == Opcode.SGET_OBJECT && field?.definingClass == unitType && field.type == unitType &&
                    insns[1].opcode == Opcode.RETURN_OBJECT &&
                    (insns[1] as OneRegisterInstruction).registerA == (insns[0] as OneRegisterInstruction).registerA,
                "$label must return $unitType INSTANCE at once; got ${insns[0].opcode} $field, ${insns[1].opcode}",
            )
            hooked += method
        }
        fun singleWith(params: List<String>, vararg strings: String) = classes.flatMap { c ->
            c.methods.filter { m ->
                m.returnType == "Ljava/lang/Object;" && m.params().size == params.size &&
                    m.params().zip(params).all { (have, want) -> have.startsWith(want) } && m.strings().containsAll(strings.toList())
            }
        }.also { assertEquals(1, it.size, "expected one method $params with ${strings.toList()}") }.single()

        // Step T2: Chartbeat never set up; the app wrapper returns Unit.
        val setup = classDef("Lcom/chartbeat/androidsdk/Tracker;").method(
            "setupTracker",
            listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/content/Context;", "Z"),
        )
        assertReturnsEarlyVoid(setup, "Tracker.setupTracker(String, String, Context, boolean)")
        assertReturnsUnit(singleWith(listOf("L"), "applyUserStatus : ", "chartbeat"), "Chartbeat wrapper applyUserStatus")
        assertReturnsUnit(
            singleWith(
                listOf("Landroid/content/Context;", "Lfr/amaury/entitycore/stats/StatEntity;", "Ljava/lang/String;", "Ljava/lang/String;", "L"),
                "hit url : ",
            ),
            "Chartbeat wrapper trackView",
        )
        assertReturnsUnit(singleWith(listOf("Ljava/lang/String;", "L"), "user left view url : "), "Chartbeat wrapper userLeftView")

        // Step T3: every suspend send method of the Piano sender (page, click, publisher, media).
        val pianoAnchor = classes.flatMap { it.methods }.single { m ->
            m.returnType == "Ljava/lang/Object;" && m.strings().containsAll(listOf("PianoAnalyticsSender", "event_reason"))
        }
        val pianoSenders = classDef(pianoAnchor.definingClass).methods.filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Ljava/lang/Object;" && "PianoAnalyticsSender" in m.strings()
        }
        assertEquals(9, pianoSenders.size, "expected the 9 Piano send methods of 10.73.0, found ${pianoSenders.map { it.name }}")
        pianoSenders.forEach { assertReturnsUnit(it, "Piano sender ${it.label()}") }

        // Step T4: Facebook app events.
        assertReturnsEarlyVoid(
            classDef("Lcom/facebook/appevents/AppEventsLoggerImpl;").method(
                "logEvent",
                listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;"),
            ),
            "AppEventsLoggerImpl.logEvent funnel",
        )
        assertForcedBoolean(
            classDef("Lcom/facebook/FacebookSdk;").method("getAutoLogAppEventsEnabled"),
            expected = false,
            label = "FacebookSdk.getAutoLogAppEventsEnabled",
        )

        // Injected code may only name classes that exist in the emitted dex (or the framework):
        // a missing class (e.g. an R8-renamed kotlinx type) would crash with NoClassDefFoundError.
        for (method in hooked) {
            val injected = method.instructions().let { insns ->
                insns.take(insns.indexOfFirst { it.opcode in RETURNS } + 1)
            }
            assertTrue(injected.isNotEmpty(), "${method.label()} has no injected return")
            val types = injected.flatMap { instruction ->
                when (val ref = (instruction as? ReferenceInstruction)?.reference) {
                    is TypeReference -> listOf(ref.type)
                    is MethodReference -> listOf(ref.definingClass, ref.returnType) + ref.parameterTypes.map { it.toString() }
                    is FieldReference -> listOf(ref.definingClass, ref.type)
                    else -> emptyList()
                }
            }.filter { it.startsWith("L") && FRAMEWORK_PREFIXES.none(it::startsWith) }
            types.forEach { type ->
                assertTrue(type in byType, "${method.label()} injects a reference to $type, which is not in the dex")
            }
        }
    }

    private fun Method.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString(", ")})"

    // The class the reference names, then its superclasses, as the runtime resolves it.
    private fun resolve(byType: Map<String, ClassDef>, ref: MethodReference): Method? {
        var type: String? = ref.definingClass
        while (type != null) {
            val classDef = byType[type] ?: return null
            classDef.methods.firstOrNull {
                it.name == ref.name && it.returnType == ref.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
            }?.let { return it }
            type = classDef.superclass
        }
        return null
    }
}
