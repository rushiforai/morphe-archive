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

private const val PKG = "fm.castbox.audiobook.radio.podcast"

class CastboxSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads neuters SDK inits and loads, Disable telemetry silences the event sinks and SDK switches, Disable rating prompts stops the rater`() {
        val root = repoRoot()
        val apk = File(root, "apks/castbox/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "11.27.0-261014339",
            patchNames = setOf("Disable ads", "Disable telemetry", "Disable rating prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val mobileAds = classes.firstOrNull { it.type == "Lcom/google/android/gms/ads/MobileAds;" }
            ?: error("MobileAds not found in emitted dexes")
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
        // Rule 9: no MobileAds static can throw for lack of init.
        assertMobileAdsStaticsNeutralised(mobileAds)

        // The terminal interstitial overload is showAd(String, String, Activity);
        // patching only the first match left real ads showing on other apps.
        val maxInterstitial =
            classes.firstOrNull { it.type == "Lcom/applovin/mediation/ads/MaxInterstitialAd;" }
                ?: error("MaxInterstitialAd not found in emitted dexes")
        assertReturnsEarlyVoid(
            maxInterstitial.method(
                "showAd",
                listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/app/Activity;"),
            ),
            label = "MaxInterstitialAd.showAd(String, String, Activity)",
        )

        // MAX never starts: the app calls AppLovinSdk.initialize itself.
        assertAllReturnEarly(classes, "Lcom/applovin/sdk/AppLovinSdk;", "initialize")

        // Banners. GMA's loadAd lives on BaseAdView and AdManagerAdView (AdView declares none;
        // hooking "AdView" matched nothing). The app's own banner/MREC slots are MaxAdView
        // loadAd + startAutoRefresh, and the unfilled view must stay GONE.
        assertAllReturnEarly(classes, "Lcom/google/android/gms/ads/BaseAdView;", "loadAd")
        assertAllReturnEarly(classes, "Lcom/google/android/gms/ads/admanager/AdManagerAdView;", "loadAd")
        assertAllReturnEarly(classes, "Lcom/applovin/mediation/ads/MaxAdView;", "loadAd", "startAutoRefresh")
        assertMaxAdViewHidden(classes)

        // GMA full-screen statics (reached through the bundled TradPlus/BidMachine adapters).
        assertAllReturnEarly(classes, "Lcom/google/android/gms/ads/interstitial/InterstitialAd;", "load")
        assertAllReturnEarly(classes, "Lcom/google/android/gms/ads/rewarded/RewardedAd;", "load")

        // ---- Disable telemetry ----
        fun klass(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // 1. Firebase switches: every "deactivated" read is overwritten with TRUE and every adid
        // read with FALSE in the register the read landed in; the Crashlytics arbiter getter answers
        // false; the Sessions override and the Performance reader return FALSE.
        assertKeyReadsForced(classes, "firebase_analytics_collection_deactivated", "TRUE")
        assertKeyReadsForced(classes, "google_analytics_adid_collection_enabled", "FALSE")
        assertCrashlyticsGetterForced(classes)
        assertReturnsBooleanFalse(
            classes.methodsWith("firebase_sessions_enabled")
                .single { it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.isEmpty() },
            "Sessions local override",
        )
        assertPerformanceReaderForced(classes)

        // 2. The app's event logger: both sinks return at once (found the way the patch finds them).
        val sinkStrings = listOf("extend_session", "item_category", "fb_content_type")
        assertReturnsEarlyVoid(
            classes.singleMethod(listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"), sinkStrings),
            "event logger event(name, category, item, params)",
        )
        assertReturnsEarlyVoid(
            classes.singleMethod(listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/util/Map;"), sinkStrings),
            "event logger event(name, category, item, value, params)",
        )

        // 3. CastBoxEventLogger.setUserProperty.
        assertReturnsEarlyVoid(
            klass("Lfm/castbox/audio/radio/podcast/data/CastBoxEventLogger;")
                .method("setUserProperty", listOf("Ljava/lang/String;", "Ljava/lang/String;")),
            "CastBoxEventLogger.setUserProperty",
        )

        // 4. Facebook app events: the funnel returns, automatic logging reads false.
        assertReturnsEarlyVoid(
            klass("Lcom/facebook/appevents/AppEventsLoggerImpl;").method(
                "logEvent",
                listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;"),
            ),
            "AppEventsLoggerImpl.logEvent funnel",
        )
        assertForcedBoolean(
            klass("Lcom/facebook/FacebookSdk;").method("getAutoLogAppEventsEnabled"),
            expected = false,
            label = "FacebookSdk.getAutoLogAppEventsEnabled",
        )

        // ---- Disable rating prompts ----
        // The rater gate answers false and the rater dialog returns at once (found the way the
        // patch finds them); both keep their stock bodies behind the early return.
        assertRaterDisabled(classes)
    }
}

private val RATER_KEYS = listOf("rater_show_time", "rater_last_rate", "rater_remind_times")

/** [method] is its stock body with exactly [added] instructions in front. */
private fun assertStockBehind(method: Method, added: Int, label: String) {
    val stock = StockMethods.find(method) ?: error("$label has no stock counterpart")
    assertEquals(
        stock.instructions().map { it.opcode },
        method.instructions().drop(added).map { it.opcode },
        "$label must keep its stock body behind the $added inserted instruction(s)",
    )
}

private fun assertRaterDisabled(classes: List<ClassDef>) {
    val gates = classes.flatMap { c ->
        c.methods.filter { m -> m.returnType == "Z" && m.parameterTypes.size == 1 && m.strings().containsAll(RATER_KEYS) }
    }
    assertEquals(1, gates.size, "expected one rater gate, found ${gates.map { "${it.definingClass}->${it.name}" }}")
    val gate = gates.single()
    assertEquals("Landroid/content/Context;", gate.parameterTypes.single().toString(), "Castbox's rater gate takes a Context")
    assertForcedBoolean(gate, expected = false, label = "rater gate")
    assertStockBehind(gate, 2, "rater gate")

    val show = classes.singleMethod(listOf("Landroid/app/Activity;"), listOf("app.rater", "rate_imp", "rater_show_time"))
    assertEquals(gate.definingClass, show.definingClass, "the rater dialog lives in the gate's class")
    assertReturnsEarlyVoid(show, "rater dialog")
    assertStockBehind(show, 1, "rater dialog")
}

private fun Method.strings(): List<String> =
    instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

private fun List<ClassDef>.methodsWith(value: String): List<Method> =
    flatMap { c -> c.methods.filter { value in it.strings() } }

/** The one concrete void method with exactly [parameters] that holds every one of [strings]. */
private fun List<ClassDef>.singleMethod(parameters: List<String>, strings: List<String>): Method {
    val found = flatMap { c ->
        c.methods.filter { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == parameters &&
                m.strings().containsAll(strings)
        }
    }
    assertEquals(1, found.size, "expected one void ($parameters) method holding $strings, found ${found.map { "${it.definingClass}->${it.name}" }}")
    return found.single()
}

private fun assertReturnsBooleanFalse(method: Method, label: String) {
    assertChangedFromStock(method, label)
    val insns = method.instructions()
    val field = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
    assertTrue(
        insns[0].opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == "FALSE" &&
            insns[1].opcode == Opcode.RETURN_OBJECT &&
            (insns[1] as OneRegisterInstruction).registerA == (insns[0] as OneRegisterInstruction).registerA,
        "$label must start with sget-object Boolean.FALSE then return-object of that register; got ${insns[0].opcode} $field, ${insns[1].opcode}",
    )
}

/**
 * Every const-string [key] feeds a Boolean get(String) whose move-result-object is directly
 * followed by `sget-object <same register>, Boolean.[value]`.
 */
private fun assertKeyReadsForced(classes: List<ClassDef>, key: String, value: String) {
    val readers = classes.methodsWith(key)
    assertTrue(readers.isNotEmpty(), "no \"$key\" reader found")
    var forced = 0
    for (method in readers) {
        assertChangedFromStock(method, "\"$key\" reader ${method.definingClass}->${method.name}")
        val insns = method.instructions()
        insns.indices.filter { ((insns[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == key }.forEach { at ->
            val call = (at + 1 until insns.size).first {
                val ref = (insns[it] as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.returnType == "Ljava/lang/Boolean;" && ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }
            val result = insns[call + 1]
            assertEquals(Opcode.MOVE_RESULT_OBJECT, result.opcode, "\"$key\" read result is not kept in ${method.name}")
            val overwrite = insns[call + 2]
            val field = (overwrite as? ReferenceInstruction)?.reference as? FieldReference
            assertTrue(
                overwrite.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == value &&
                    (overwrite as OneRegisterInstruction).registerA == (result as OneRegisterInstruction).registerA,
                "\"$key\" read in ${method.definingClass}->${method.name} is not overwritten with Boolean.$value in the result register",
            )
            forced++
        }
    }
    assertTrue(forced > 0, "no \"$key\" read was forced")
}

/** The arbiter's synchronized ()Z data collection getter, in the class reading the Crashlytics key, answers false. */
private fun assertCrashlyticsGetterForced(classes: List<ClassDef>) {
    val owners = classes.methodsWith("firebase_crashlytics_collection_enabled").map { it.definingClass }.toSet()
    val getters = classes.filter { it.type in owners }.flatMap { c ->
        c.methods.filter {
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
    }
    assertEquals(1, getters.size, "expected one Crashlytics data collection getter in $owners")
    assertForcedBoolean(getters.single(), expected = false, label = "Crashlytics isAutomaticDataCollectionEnabled")
}

private fun Method.references(type: String) = instructions().any { insn ->
    when (val ref = (insn as? ReferenceInstruction)?.reference) {
        is TypeReference -> ref.type == type
        is FieldReference -> ref.definingClass == type
        is MethodReference -> ref.definingClass == type
        else -> false
    }
}

/**
 * The Performance ConfigResolver reader returns FALSE: exactly one ()Boolean method that uses the
 * enabled flag (and, directly or through a sibling reader, the deactivated flag) was changed to
 * return Boolean.FALSE at once. In this build R8 kept the deactivated check in its own reader, so
 * the enabled reader alone references the enabled flag (the shared helper's second shape).
 */
private fun assertPerformanceReaderForced(classes: List<ClassDef>) {
    fun flag(key: String) = classes.methodsWith(key).single { m ->
        m.instructions().size == 2 && m.instructions()[1].opcode == Opcode.RETURN_OBJECT
    }.definingClass
    val deactivated = flag("firebase_performance_collection_deactivated")
    val enabled = flag("firebase_performance_collection_enabled")
    val forced = classes.flatMap { c ->
        c.methods.filter { m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() && m.references(enabled) &&
                m.instructions().firstOrNull()?.opcode == Opcode.SGET_OBJECT &&
                StockMethods.find(m)?.instructions()?.firstOrNull()?.opcode != Opcode.SGET_OBJECT
        }
    }
    assertEquals(1, forced.size, "expected one forced Performance reader using $enabled, found ${forced.map { "${it.definingClass}->${it.name}" }}")
    val reader = forced.single()
    val readsDeactivated = reader.references(deactivated) || classes.single { it.type == reader.definingClass }.methods.any { sibling ->
        sibling.returnType == "Ljava/lang/Boolean;" && sibling.parameterTypes.isEmpty() && sibling.references(deactivated) &&
            reader.instructions().any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == sibling.definingClass && ref.name == sibling.name
            }
    }
    assertTrue(readsDeactivated, "the forced Performance reader must be the one that checks $deactivated")
    assertReturnsBooleanFalse(reader, "Performance collection reader")
}
