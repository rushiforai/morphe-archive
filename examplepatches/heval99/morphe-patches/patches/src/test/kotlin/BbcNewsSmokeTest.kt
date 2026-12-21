import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "bbc.mobile.news.ww"
private const val AD_MANAGER_AD_VIEW = "Lcom/google/android/gms/ads/admanager/AdManagerAdView;"
private const val FULL_SCREEN = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsFullScreenAdModule;"
private const val NATIVE = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsNativeModule;"

class BbcNewsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.type(type: String): ClassDef =
        firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

    private fun Method.calls(): List<MethodReference> = instructions()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    /** Absolute register of parameter [index] of an instance method (p0 is `this`). */
    private fun Method.parameterRegister(index: Int): Int {
        val widths = params().map { if (it == "J" || it == "D") 2 else 1 }
        // p0 sits at registerCount - (parameter registers) - 1; parameter 0 right after it.
        return implementation!!.registerCount - widths.sum() + widths.take(index).sum()
    }

    /**
     * The method settles parameter [index] (the Promise or Callback) and returns, in one of the two
     * shapes the patch emits:
     * - two or more locals: move-object/from16 v0, <stock parameter register>, the value into v1
     *   ([valueOps]), [settleClass]->[settleName] on {v0, v1}, return-void;
     * - fewer locals (R8 reused the parameter registers): the value into the first other one-word
     *   parameter register, the settle call on {<stock parameter register>, that register}, return-void.
     * Returns the index of the first value instruction.
     */
    private fun assertSettles(
        method: Method,
        index: Int,
        valueOps: List<Opcode>,
        settleClass: String,
        settleName: String,
        label: String,
    ): Int {
        assertChangedFromStock(method, label)
        val insns = method.instructions()
        val widths = method.params().map { if (it == "J" || it == "D") 2 else 1 }
        val locals = method.implementation!!.registerCount - 1 - widths.sum()
        val start: Int
        val target: Int
        val value: Int
        if (locals >= 2) {
            val move = insns[0] as TwoRegisterInstruction
            assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[0].opcode, "$label: first instruction")
            assertEquals(0, move.registerA, "$label: parameter copied into v0")
            assertEquals(method.parameterRegister(index), move.registerB, "$label: copies the stock parameter register")
            start = 1; target = 0; value = 1
        } else {
            val scratch = widths.indices.first { it != index && widths[it] == 1 }
            start = 0; target = method.parameterRegister(index); value = method.parameterRegister(scratch)
        }
        assertEquals(valueOps, insns.subList(start, start + valueOps.size).map { it.opcode }, "$label: value ops")
        assertEquals(value, (insns[start + valueOps.size - 1] as OneRegisterInstruction).registerA, "$label: value register")
        val settle = insns[start + valueOps.size]
        val call = (settle as ReferenceInstruction).reference as MethodReference
        assertEquals(Opcode.INVOKE_INTERFACE, settle.opcode, "$label: settle opcode")
        assertEquals("$settleClass->$settleName", "${call.definingClass}->${call.name}", "$label: settle call")
        val args = settle as FiveRegisterInstruction
        assertEquals(listOf(target, value), listOf(args.registerC, args.registerD), "$label: settles {parameter, value}")
        assertEquals(2, args.registerCount, "$label: two arguments")
        assertEquals(Opcode.RETURN_VOID, insns[start + valueOps.size + 1].opcode, "$label: returns after settling")
        return start
    }

    @Test
    fun `Disable ads, Disable telemetry, Disable rating prompts and Spoof signature change the real code`() {
        val root = repoRoot()
        val apk = File(root, "apks/bbcnews/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "2026.12.0",
            patchNames = setOf("Disable ads", "Disable telemetry", "Disable rating prompts", "Spoof signature"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"

        // 1 and 2. Banners: every concrete void loadAd on AdManagerAdView and on its superclass
        // (BaseAdView, renamed by R8), found the way the patch does.
        val adManager = classes.type(AD_MANAGER_AD_VIEW)
        val baseAdView = classes.type(adManager.superclass!!)
        for (cls in listOf(baseAdView, adManager)) {
            val loads = cls.methods.filter { it.name == "loadAd" && it.returnType == "V" && it.implementation != null }
            assertTrue(loads.isNotEmpty(), "${cls.type} has no concrete void loadAd")
            loads.forEach { assertReturnsEarlyVoid(it, "${cls.type}->loadAd", diagnostics) }
        }

        // 3. Full-screen load reports an error event (sendAdEvent) with a no-fill map, then returns.
        val fullScreen = classes.type(FULL_SCREEN)
        val load = fullScreen.methods.single {
            it.name == "load" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;")
        }
        val loadCalls = load.calls()
        assertEquals(
            "Lcom/facebook/react/bridge/Arguments;",
            loadCalls.firstOrNull()?.definingClass,
            "full-screen load must start by building the error map; $diagnostics",
        )
        assertTrue(
            loadCalls.any { it.definingClass == FULL_SCREEN && it.parameterTypes.size == 5 && it.returnType == "V" },
            "full-screen load must call sendAdEvent",
        )
        assertEquals(
            Opcode.RETURN_VOID,
            load.instructions().first { it.opcode == Opcode.RETURN_VOID }.opcode,
        )
        // The first return-void comes right after the sendAdEvent call: the stock body is dead code.
        val loadOps = load.instructions().map { it.opcode }
        assertEquals(
            Opcode.INVOKE_DIRECT_RANGE,
            loadOps[loadOps.indexOf(Opcode.RETURN_VOID) - 1],
            "full-screen load must return straight after sendAdEvent",
        )

        // 4. Native load rejects the promise with a no-fill code and returns.
        val nativeLoad = classes.type(NATIVE).methods.single {
            it.name == "load" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;",
            )
        }
        val nativeCall = nativeLoad.calls().first()
        assertEquals("Lcom/facebook/react/bridge/Promise;", nativeCall.definingClass)
        assertEquals("reject", nativeCall.name)
        val nativeOps = nativeLoad.instructions().map { it.opcode }
        assertEquals(
            Opcode.RETURN_VOID,
            nativeOps[nativeOps.indexOf(Opcode.INVOKE_INTERFACE) + 1],
            "native load must return straight after reject",
        )

        // --- Disable telemetry ---

        // T1. BBC Echo / ATI and comScore view events: the AnalyticsManager bridge entry points
        // return at once. Echo stays uncreated, so the other bridge methods skip on their null check.
        val analytics = classes.type("Lcom/mobile/analytics/AnalyticsManager;")
        val map = "Lcom/facebook/react/bridge/ReadableMap;"
        val string = "Ljava/lang/String;"
        assertReturnsEarlyVoid(analytics.method("initialise", listOf(map)), "AnalyticsManager.initialise")
        assertReturnsEarlyVoid(
            analytics.methods.single { it.name == "initialiseEcho" && it.params().size == 3 },
            "AnalyticsManager.initialiseEcho",
        )
        assertReturnsEarlyVoid(analytics.method("trackViewEvent", listOf(string, map)), "trackViewEvent")
        assertReturnsEarlyVoid(analytics.method("trackUserAction", listOf(string, string, map)), "trackUserAction")
        assertReturnsEarlyVoid(analytics.method("setComscoreceUserConsent", listOf(string)), "setComscoreceUserConsent")
        // Not a target: setDeviceId still runs (it checks Echo itself).
        assertTrue(analytics.method("setDeviceId").instructions().first().opcode != Opcode.RETURN_VOID)

        // T2. comScore: the lifecycle callback calling Analytics.start (found as the patch finds it)
        // returns at once; it is the only app-side caller.
        val comscoreStarts = classes.flatMap { it.methods }.filter { method ->
            method.name == "onActivityResumed" && method.params() == listOf("Landroid/app/Activity;") &&
                method.calls().any { it.definingClass == "Lcom/comscore/Analytics;" && it.name == "start" }
        }
        assertEquals(1, comscoreStarts.size, "one comScore start callback expected")
        assertReturnsEarlyVoid(comscoreStarts.single(), "comScore onActivityResumed")

        // T3. Chartbeat bridge.
        val chartbeat = classes.type("Lcom/mobile/chartbeat/Chartbeat;")
        assertReturnsEarlyVoid(chartbeat.method("setupTracker", listOf("D", string)), "Chartbeat.setupTracker")
        assertReturnsEarlyVoid(chartbeat.method("trackView", listOf(map)), "Chartbeat.trackView")
        assertReturnsEarlyVoid(chartbeat.method("userLeftView", listOf(string)), "Chartbeat.userLeftView")
        assertReturnsEarlyVoid(chartbeat.method("stopTracker", emptyList()), "Chartbeat.stopTracker")

        // T4. Permutive: startSDK returns; every bridge method that reaches the SDK accessor
        // resolves its promise (getCohorts with an empty array, the rest with null) and returns.
        val permutive = classes.type("Lcom/mobile/permutive/PermutiveModule;")
        val promise = "Lcom/facebook/react/bridge/Promise;"
        assertReturnsEarlyVoid(permutive.method("startSDK", emptyList()), "Permutive.startSDK")
        val sdkUsers = permutive.methods.filter { method ->
            method.calls().any {
                it.definingClass == permutive.type && it.returnType == "Lcom/permutive/android/Permutive;" &&
                    it.parameterTypes.isEmpty()
            } &&
                (method.accessFlags and 0x0001) != 0
        }
        assertTrue(
            sdkUsers.map { it.name }.containsAll(listOf("getCohorts", "createPageTracker", "updateIdentity", "videoEventTracker")),
            "Permutive SDK users: ${sdkUsers.map { it.name }}",
        )
        for (method in sdkUsers) {
            assertEquals(promise, method.params().last(), "${method.name} ends in a Promise")
            if (method.name == "getCohorts") {
                val start = assertSettles(
                    method, method.params().lastIndex, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT),
                    promise, "resolve", "Permutive.getCohorts",
                )
                val created = (method.instructions()[start] as ReferenceInstruction).reference as MethodReference
                assertEquals("createArray", created.name, "getCohorts resolves an empty array")
            } else {
                assertSettles(method, method.params().lastIndex, listOf(Opcode.CONST_4), promise, "resolve", "Permutive.${method.name}")
            }
        }
        // Not targets: initialise only stores the config, getGoogleCustomTargeting resolves an empty map.
        assertTrue(permutive.method("initialise").calls().any { it.name == "getString" })
        assertEquals(Opcode.CONST_STRING, permutive.method("getGoogleCustomTargeting").instructions().first().opcode)

        // T5. AppsFlyer bridge: start and ad revenue return; init and logEvent settle with "Success".
        val appsFlyer = classes.type("Lcom/appsflyer/reactnative/RNAppsFlyerModule;")
        val callback = "Lcom/facebook/react/bridge/Callback;"
        assertReturnsEarlyVoid(appsFlyer.method("startSdk", emptyList()), "AppsFlyer startSdk")
        assertReturnsEarlyVoid(appsFlyer.method("logAdRevenue", listOf(map)), "AppsFlyer logAdRevenue")
        val successArray = listOf(Opcode.CONST_STRING, Opcode.FILLED_NEW_ARRAY, Opcode.MOVE_RESULT_OBJECT)
        for ((name, params, index) in listOf(
            Triple("initSdkWithCallBack", listOf(map, callback, callback), 1),
            Triple("logEvent", listOf(string, map, callback, callback), 2),
        )) {
            val method = appsFlyer.method(name, params)
            val start = assertSettles(method, index, successArray, callback, "invoke", "AppsFlyer $name")
            val insns = method.instructions()
            assertEquals("Success", ((insns[start] as ReferenceInstruction).reference as StringReference).string)
            val valueRegister = (insns[start] as OneRegisterInstruction).registerA
            val array = insns[start + 1] as FiveRegisterInstruction
            assertEquals(listOf(1, valueRegister), listOf(array.registerCount, array.registerC), "$name: the array holds the string")
        }
        for ((name, params) in listOf(
            "initSdkWithPromise" to listOf(map, promise),
            "logEventWithPromise" to listOf(string, map, promise),
        )) {
            val method = appsFlyer.method(name, params)
            val start = assertSettles(method, params.lastIndex, listOf(Opcode.CONST_STRING), promise, "resolve", "AppsFlyer $name")
            assertEquals("Success", ((method.instructions()[start] as ReferenceInstruction).reference as StringReference).string)
        }

        // T6. Firebase Analytics deactivated (ad ID off), Crashlytics arbiter false, Sessions off,
        // each found by library strings and shape; Performance is not bundled.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // T7. RN Crashlytics explicit upload.
        assertReturnsEarlyVoid(
            classes.type("Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;")
                .method("sendUnsentReports", emptyList()),
            "sendUnsentReports",
        )

        // Disable rating prompts: AppRatingManager.requestInAppReview (the RN module's Play review
        // request) returns at once with its stock body intact behind the return; requestReview, which
        // opens the Play Store page, is not changed.
        val rating = classes.type("Lcom/mobile/apprating/AppRatingManager;")
        val inAppReview = rating.method("requestInAppReview", emptyList())
        assertReturnsEarlyVoid(inAppReview, "AppRatingManager.requestInAppReview")
        val stockInAppReview = StockMethods.find(inAppReview) ?: error("stock requestInAppReview not found")
        assertEquals(
            stockInAppReview.instructions().map { it.opcode },
            inAppReview.instructions().drop(1).map { it.opcode },
            "requestInAppReview: the stock body behind the early return changed",
        )
        val requestReview = rating.method("requestReview", emptyList())
        val stockRequestReview = StockMethods.find(requestReview) ?: error("stock requestReview not found")
        assertEquals(
            stockRequestReview.instructions().map { it.opcode },
            requestReview.instructions().map { it.opcode },
            "AppRatingManager.requestReview must stay stock",
        )

        // Spoof signature: the extension carries the package and the BBC Worldwide certificate
        // (SHA-1 from META-INF/BNDLTOOL.RSA), and no direct getPackageInfo(String, ...) call is left.
        assertSpoofSignature(classes, PKG, "25a95fddc952150c80b9c33ab8d17d8e8e139f40")
    }
}
