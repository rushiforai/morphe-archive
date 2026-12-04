import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "net.smartwod.timer"
private const val RN_PKG = "Lio/invertase/googlemobileads/"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"

class SmartWodSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads neuters the GMA RN module and Disable telemetry forces Firebase off`() {
        val root = repoRoot()
        val apk = File(root, "apks/smartwod/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "1.48.3",
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        fun find(type: String) =
            classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // 1. The RN module's initialize(Promise) resolves Arguments.createArray() and returns
        //    before reaching MobileAds.initialize / setAppMuted.
        val rnInit = find("Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsModule;")
            .method("initialize", listOf("Lcom/facebook/react/bridge/Promise;"))
        val insns = rnInit.instructions()
        fun callAt(index: Int) =
            (insns.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            insns.getOrNull(0)?.opcode == Opcode.INVOKE_STATIC &&
                callAt(0)?.definingClass == "Lcom/facebook/react/bridge/Arguments;" &&
                callAt(0)?.name == "createArray",
            "RN initialize does not start with Arguments.createArray(); got ${callAt(0)}",
        )
        assertTrue(
            insns.getOrNull(2)?.opcode == Opcode.INVOKE_INTERFACE &&
                callAt(2)?.definingClass == "Lcom/facebook/react/bridge/Promise;" &&
                callAt(2)?.name == "resolve",
            "RN initialize does not resolve the promise; got ${callAt(2)}",
        )
        assertTrue(
            insns.getOrNull(3)?.opcode == Opcode.RETURN_VOID,
            "RN initialize does not return after resolving; got ${insns.getOrNull(3)?.opcode}",
        )

        // The hooks below sit on the react-native-google-mobile-ads module surface, whose names
        // React Native keeps (the Google Mobile Ads SDK classes are R8-renamed since 1.48.x).
        fun p(method: Method, fromEnd: Int) = method.implementation!!.registerCount - fromEnd
        fun Method.callAt(index: Int) =
            (instructions().getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference

        // Asserts [method] starts with `invoke-interface {<promise>, ...}, Promise.<name>` at [index]
        // (the promise is the last parameter, so register registerCount - 1) followed by return-void.
        fun assertSettlesPromise(method: Method, index: Int, name: String, label: String) {
            val insn = method.instructions().getOrNull(index)
            val call = method.callAt(index)
            assertTrue(
                insn?.opcode == Opcode.INVOKE_INTERFACE && call?.definingClass == PROMISE &&
                    call.name == name &&
                    (insn as FiveRegisterInstruction).registerC == p(method, 1),
                "$label does not call Promise.$name on its promise parameter; got $call",
            )
            assertEquals(
                Opcode.RETURN_VOID, method.instructions().getOrNull(index + 1)?.opcode,
                "$label does not return after settling the promise",
            )
        }

        // 2. The module's other methods, which forward to MobileAds statics, no longer reach them.
        val module = find("$RN_PKG" + "ReactNativeGoogleMobileAdsModule;")
        assertReturnsEarlyVoid(module.method("setAppMuted", listOf("Z")), label = "setAppMuted")
        assertReturnsEarlyVoid(module.method("setAppVolume", listOf("F")), label = "setAppVolume")
        assertReturnsEarlyVoid(
            module.method("openDebugMenu", listOf("Ljava/lang/String;")),
            label = "openDebugMenu",
        )
        val setConfig = module.method(
            "setRequestConfiguration", listOf("Lcom/facebook/react/bridge/ReadableMap;", PROMISE),
        )
        assertTrue(
            setConfig.instructions().getOrNull(0)?.opcode == Opcode.CONST_4,
            "setRequestConfiguration does not start with const/4 null",
        )
        assertSettlesPromise(setConfig, 1, "resolve", "setRequestConfiguration")
        val inspector = module.method("openAdInspector", listOf(PROMISE))
        assertTrue(
            inspector.instructions().take(2).all { it.opcode == Opcode.CONST_STRING },
            "openAdInspector does not start with two const-string",
        )
        assertSettlesPromise(inspector, 2, "reject", "openAdInspector")

        // 3. Interstitial / app open / rewarded / rewarded interstitial: their xxxLoad / xxxShow
        //    methods forward to the shared base class, whose load reports a failed load through the
        //    library's own "error" ad event and whose show rejects.
        val fullScreenType = "${RN_PKG}ReactNativeGoogleMobileAdsFullScreenAdModule;"
        val fullScreen = find(fullScreenType)
        for (sub in listOf("Interstitial", "AppOpen", "Rewarded", "RewardedInterstitial")) {
            assertEquals(
                fullScreenType, find("${RN_PKG}ReactNativeGoogleMobileAds${sub}Module;").superclass,
                "$sub module no longer extends the shared full-screen module",
            )
        }
        val load = fullScreen.method(
            "load", listOf("I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;"),
        )
        val loadInsns = load.instructions()
        // The patch guards: load keeps >= 7 locals (v0..v6), openAdInspector >= 2, and sendAdEvent is
        // private (it is reached with invoke-direct).
        fun Method.locals() = implementation!!.registerCount - parameterTypes.size - 1
        assertTrue(load.locals() >= 7, "FullScreen load has ${load.locals()} locals, need 7")
        assertTrue(inspector.locals() >= 2, "openAdInspector has ${inspector.locals()} locals, need 2")
        val sendAdEvent = fullScreen.methods.single {
            it.implementation != null && (it.accessFlags and 0x2) != 0 && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Ljava/lang/String;", "I", "Ljava/lang/String;",
                "Lcom/facebook/react/bridge/WritableMap;", "Lcom/facebook/react/bridge/WritableMap;",
            )
        }
        val rangeIdx = loadInsns.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT_RANGE }
        val range = loadInsns.getOrNull(rangeIdx) as? RegisterRangeInstruction
        val rangeCall = load.callAt(rangeIdx)
        assertTrue(
            range != null && rangeCall?.name == sendAdEvent.name &&
                rangeCall.definingClass == fullScreenType && range.startRegister == 1 &&
                range.registerCount == 6 &&
                loadInsns.getOrNull(rangeIdx + 1)?.opcode == Opcode.RETURN_VOID,
            "FullScreen load does not call sendAdEvent(v1..v6) and return; got $rangeCall",
        )
        // v1 = this (p0), v3 = requestId (p1), v4 = adUnitId (p2): read from the stock registers.
        val moves = loadInsns.take(rangeIdx).filterIsInstance<TwoRegisterInstruction>()
            .filter { it.opcode == Opcode.MOVE_OBJECT || it.opcode == Opcode.MOVE }
            .associate { it.registerA to it.registerB }
        val regs = load.implementation!!.registerCount
        assertEquals(mapOf(1 to regs - 4, 3 to regs - 3, 4 to regs - 2), moves, "FullScreen load argument moves")
        assertTrue(
            loadInsns.take(rangeIdx).any { (it as? ReferenceInstruction)?.reference.toString() == "error" },
            "FullScreen load does not send the \"error\" event",
        )
        val show = fullScreen.method(
            "show",
            listOf(
                "I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", PROMISE,
            ),
        )
        assertTrue(
            show.instructions().take(2).all { it.opcode == Opcode.CONST_STRING },
            "FullScreen show does not start with two const-string",
        )
        assertSettlesPromise(show, 2, "reject", "FullScreen show")

        // 4. Native ads: the load promise is rejected from the dead parameter registers, which
        //    must be p1 and p2 (the only free local is v0).
        val nativeLoad = find("${RN_PKG}ReactNativeGoogleMobileAdsNativeModule;").method(
            "load",
            listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", PROMISE),
        )
        val nativeCall = nativeLoad.instructions().getOrNull(2) as FiveRegisterInstruction
        assertTrue(
            nativeLoad.instructions().take(2).all { it.opcode == Opcode.CONST_STRING } &&
                nativeCall.registerC == p(nativeLoad, 1) && nativeCall.registerD == p(nativeLoad, 3) &&
                nativeCall.registerE == p(nativeLoad, 2),
            "native load does not reject its promise with (p3, p1, p2)",
        )
        assertSettlesPromise(nativeLoad, 2, "reject", "native load")

        // 5. Banner: requestAd never sends a request.
        val banner = find("${RN_PKG}ReactNativeGoogleMobileAdsBannerAdViewManager;").methods.single {
            it.name == "requestAd" && it.implementation != null && it.parameterTypes.size == 1
        }
        assertReturnsEarlyVoid(banner, label = "banner requestAd")

        // --- Disable telemetry ---

        // 6. Firebase Analytics (deactivated flag TRUE, ad ID FALSE), the Crashlytics arbiter getter
        //    (false) and the Sessions override (Boolean.FALSE) are forced, each target found by its
        //    library strings and shape; Firebase Performance is not bundled.
        assertFirebaseSwitchesForced(
            classes, analytics = true, crashlytics = true, sessions = true, performance = false,
        )

        // 7. The RN Crashlytics module's sendUnsentReports() returns at once, so locally queued
        //    reports are never uploaded through the explicit-send path.
        assertReturnsEarlyVoid(
            find("Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;")
                .method("sendUnsentReports", emptyList()),
            label = "sendUnsentReports",
        )

        // 8. The React Native analytics module is untouched: its promise-settling methods still
        //    run (the native SDK drops the data), so JS awaiting logEvent resolves.
        val rnAnalytics = find("Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;")
        check(
            rnAnalytics.method(
                "logEvent",
                listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", PROMISE),
            ).instructions().any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addOnCompleteListener"
            },
        ) { "RN analytics logEvent was modified" }
    }
}