import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.podcast.podcasts"

class PodcastRepublicSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads, Disable telemetry, Disable rating prompts and Skip launch splash screen change their hooks`() {
        val root = repoRoot()
        val apk = File(root, "apks/podcastrepublic/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "9.17.0-260909124",
            patchNames = setOf("Disable ads", "Disable telemetry", "Disable rating prompts", "Skip launch splash screen"),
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

        // GMA full-screen statics (the app's own interstitial loader uses InterstitialAd.load).
        assertAllReturnEarly(classes, "Lcom/google/android/gms/ads/interstitial/InterstitialAd;", "load")
        assertAllReturnEarly(classes, "Lcom/google/android/gms/ads/rewarded/RewardedAd;", "load")

        // ---- Disable telemetry ----
        fun klass(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // 1. Firebase switches: every "deactivated" read is overwritten with TRUE and every adid
        // read with FALSE in the register the read landed in; the Crashlytics arbiter getter answers
        // false; the Sessions override returns FALSE. Performance is not bundled.
        assertKeyReadsForced(classes, "firebase_analytics_collection_deactivated", "TRUE")
        assertKeyReadsForced(classes, "google_analytics_adid_collection_enabled", "FALSE")
        assertCrashlyticsGetterForced(classes)
        assertReturnsBooleanFalse(
            classes.methodsWith("firebase_sessions_enabled")
                .single { it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.isEmpty() },
            "Sessions local override",
        )

        // 2. The app's event logger sinks (found the way the patch finds them) return at once.
        val event = classes.singleMethod(
            listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/HashMap;", "Z"),
            listOf("item_category", "user_action", "fb_content_type"),
        )
        assertReturnsEarlyVoid(event, "event logger event(name, category, item, params, flag)")
        val logger = klass(event.definingClass)
        assertReturnsEarlyVoid(
            classes.singleMethod(listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), listOf("item_category", "value", "fb_content_type")),
            "event logger event(value, name, category, item)",
        )
        assertReturnsEarlyVoid(
            classes.singleMethod(listOf("Landroidx/fragment/app/FragmentActivity;", "Ljava/lang/String;"), listOf("screen", "item_category", "fb_content_type")),
            "event logger screen(activity, name)",
        )
        assertReturnsEarlyVoid(
            classes.singleMethod(listOf("J", "Ljava/lang/String;"), listOf("screen_life", "fb_content_type")),
            "event logger screenLife(duration, name)",
        )
        val userProperty = classes.flatMap { c -> c.methods }.filter { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                m.instructions().any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Lcom/google/firebase/analytics/FirebaseAnalytics;" && ref.name == "setUserProperty"
                }
        }
        assertEquals(1, userProperty.size, "expected one app setUserProperty sink")
        assertReturnsEarlyVoid(userProperty.single(), "event logger setUserProperty")

        // The ad-free time window reads the logger's days-since-first-launch ()J method, which
        // must stay intact (it reads "firstLaunchDate").
        val firstLaunch = logger.methods.single { it.returnType == "J" && it.parameterTypes.isEmpty() && "firstLaunchDate" in it.strings() }
        assertTrue(firstLaunch.instructions().first().opcode == Opcode.INVOKE_STATIC, "days-since-first-launch must stay stock")
        assertTrue(
            StockMethods.find(firstLaunch)?.instructions()?.size == firstLaunch.instructions().size,
            "days-since-first-launch must be unchanged",
        )

        // 3. Facebook app events: the funnel returns, automatic logging reads false.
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
        // 1. The rater (Castbox code): the gate answers false and the dialog returns at once,
        // found the way the patch finds them; both keep their stock bodies behind.
        val gates = classes.flatMap { c ->
            c.methods.filter { m -> m.returnType == "Z" && m.parameterTypes.size == 1 && m.strings().containsAll(RATER_KEYS) }
        }
        assertEquals(1, gates.size, "expected one rater gate, found ${gates.map { "${it.definingClass}->${it.name}" }}")
        val gate = gates.single()
        assertEquals("Landroid/app/Activity;", gate.parameterTypes.single().toString(), "Podcast Republic's rater gate takes an Activity")
        assertForcedBoolean(gate, expected = false, label = "rater gate")
        assertStockBehind(gate, 2, "rater gate")
        val show = classes.singleMethod(listOf("Landroid/app/Activity;"), listOf("app.rater", "rate_imp", "rater_show_time"))
        assertEquals(gate.definingClass, show.definingClass, "the rater dialog lives in the gate's class")
        assertReturnsEarlyVoid(show, "rater dialog")
        assertStockBehind(show, 1, "rater dialog")

        // 2. The automatic share dialog and pop-up of the player and the episode drawer.
        val player = klass("Lfm/castbox/ui/podcast/player/AudioSubPlayerActivity;")
        val drawer = klass("Lfm/castbox/ui/views/SlidingDrawer/FeedItemDetailSlidingDrawer;")
        for ((method, label) in listOf(
            player.method("showShareDialog", listOf("Z")) to "AudioSubPlayerActivity.showShareDialog",
            player.method("showSharePopupWindow", listOf()) to "AudioSubPlayerActivity.showSharePopupWindow",
            drawer.method("showShareDialog", listOf()) to "FeedItemDetailSlidingDrawer.showShareDialog",
            drawer.method("showSharePopupWindow", listOf()) to "FeedItemDetailSlidingDrawer.showSharePopupWindow",
        )) {
            assertReturnsEarlyVoid(method, label)
            assertStockBehind(method, 1, label)
        }
        // The favourite handlers still reach the (now empty) share methods the stock way.
        val favourite = player.method("onAddToFavorite", listOf())
        assertEquals(
            StockMethods.find(favourite)!!.instructions().map { it.opcode },
            favourite.instructions().map { it.opcode },
            "AudioSubPlayerActivity.onAddToFavorite must stay stock",
        )

        // ---- Skip launch splash screen ----
        // The splash check answers false; MainActivity.onCreate still asks it before starting the
        // splash activity.
        val splashCheck = classes.flatMap { c ->
            c.methods.filter { m ->
                m.returnType == "Z" && m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                    m.strings().containsAll(listOf("splash_display_interval", "MainActivityPrefs", "prefSplashLastLaunchTime"))
            }
        }.single()
        assertEquals("Lfm/castbox/ui/main/MainPresenter;", splashCheck.definingClass, "the splash check is MainPresenter's")
        assertForcedBoolean(splashCheck, expected = false, label = "MainPresenter.checkLaunchSplashScreen")
        assertStockBehind(splashCheck, 2, "MainPresenter.checkLaunchSplashScreen")
        val onCreate = klass("Lfm/castbox/ui/main/MainActivity;").method("onCreate", listOf("Landroid/os/Bundle;"))
        assertTrue(
            onCreate.instructions().any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == splashCheck.definingClass && ref.name == splashCheck.name
            },
            "MainActivity.onCreate must still call the splash check",
        )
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


