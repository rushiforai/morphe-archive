import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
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

private const val PKG = "com.wunderground.android.weather"

private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.isStaticField(owner: String, name: String): Boolean {
    val field = (this as? ReferenceInstruction)?.reference as? FieldReference
    return opcode == Opcode.SGET_OBJECT && field?.definingClass == owner && field.name == name
}

/** Each Boolean get([key]) read in [method] is followed by its move-result-object and an overwrite of that register with Boolean.[value]. */
private fun assertConfigReadForced(method: Method, key: String, value: String, label: String) {
    val insns = method.instructions()
    val keys = insns.indices.filter { insns[it].string() == key }
    assertTrue(keys.isNotEmpty(), "$label: no \"$key\" read")
    for (at in keys) {
        val read = (at + 1 until insns.size).first { insns[it].methodRef()?.returnType == "Ljava/lang/Boolean;" }
        val result = insns[read + 1]
        assertEquals(Opcode.MOVE_RESULT_OBJECT, result.opcode, "$label: the \"$key\" read keeps no result")
        val overwrite = insns[read + 2]
        assertTrue(
            overwrite.isStaticField("Ljava/lang/Boolean;", value),
            "$label: the \"$key\" result is not overwritten with Boolean.$value; got ${overwrite.opcode}",
        )
        assertEquals(
            (result as OneRegisterInstruction).registerA,
            (overwrite as OneRegisterInstruction).registerA,
            "$label: Boolean.$value lands in another register than the \"$key\" result",
        )
    }
}

/** The method now starts with `sget-object vX, Unit.INSTANCE; return-object vX`. */
private fun assertReturnsUnit(method: Method, label: String) {
    assertChangedFromStock(method, label)
    val insns = method.instructions()
    assertTrue(insns[0].isStaticField("Lkotlin/Unit;", "INSTANCE"), "$label must load Unit.INSTANCE first; got ${insns[0].opcode}")
    assertEquals(Opcode.RETURN_OBJECT, insns[1].opcode, "$label must return Unit at once")
    assertEquals(
        (insns[0] as OneRegisterInstruction).registerA,
        (insns[1] as OneRegisterInstruction).registerA,
        "$label returns another register than Unit",
    )
}

class WeatherUndergroundSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Remove ads, Disable telemetry and Disable rating prompts change the ad-free getters, the analytics SDK entry points and the rating dialog`() {
        val root = repoRoot()
        val apk = File(root, "apks/wunderground/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "6.20.1",
            patchNames = setOf("Remove ads", "Disable telemetry", "Disable rating prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        fun klass(type: String) = classes.firstOrNull { it.type == type }
            ?: error("$type not found in emitted dexes")

        assertForcedBoolean(
            klass("Lcom/wunderground/android/weather/utils/AirlockValueUtil;").method("isAdFreePurchased"),
            expected = true, label = "AirlockValueUtil.isAdFreePurchased()",
        )
        assertForcedBoolean(
            klass("Lcom/wunderground/android/weather/app/inapp/PremiumHelper;").method("isAdsFreePurchased"),
            expected = true, label = "PremiumHelper.isAdsFreePurchased()",
        )
        assertForcedBoolean(
            klass("Lcom/wunderground/android/weather/app/WUApplication;").method("isAdsFreeV2User"),
            expected = true, label = "WUApplication.isAdsFreeV2User()",
        )
        assertReturnsEarlyVoid(
            klass("Lcom/wunderground/android/weather/app/features/FeatureManager;").method("initAdManagers"),
            label = "FeatureManager.initAdManagers()",
        )

        // ---- Disable telemetry ----

        // 1. Firebase: analytics deactivated read TRUE and adid read FALSE (obfuscated
        // measurement classes, found by key), Crashlytics arbiter getter false, Sessions
        // override Boolean.FALSE.
        for ((key, value) in listOf(
            "firebase_analytics_collection_deactivated" to "TRUE",
            "google_analytics_adid_collection_enabled" to "FALSE",
        )) {
            val readers = classes.flatMap { c -> c.methods.filter { m -> m.instructions().any { it.string() == key } } }
            assertTrue(readers.isNotEmpty(), "no \"$key\" reader")
            readers.forEach { assertConfigReadForced(it, key, value, "${it.definingClass}->${it.name}") }
        }
        val arbiter = klass("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;")
        val getter = arbiter.methods.single {
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
        assertForcedBoolean(getter, expected = false, label = "Crashlytics isAutomaticDataCollectionEnabled")
        val sessions = klass("Lcom/google/firebase/sessions/settings/LocalOverrideSettings;").method("getSessionEnabled")
        assertChangedFromStock(sessions, "LocalOverrideSettings.getSessionEnabled")
        sessions.instructions().let {
            assertTrue(
                it[0].isStaticField("Ljava/lang/Boolean;", "FALSE") && it[1].opcode == Opcode.RETURN_OBJECT,
                "Sessions override must return Boolean.FALSE first",
            )
            assertEquals(
                (it[0] as OneRegisterInstruction).registerA,
                (it[1] as OneRegisterInstruction).registerA,
                "Sessions override returns another register",
            )
        }

        // 2. AppsFlyer wrappers; the conversion listener registration stays stock.
        val wuAppsFlyer = klass("Lcom/wunderground/android/weather/appsflyer/AppsFlyerWrapper;")
        val twcAppsFlyer = klass("Lcom/weather/util/analytics/appsflyer/AppsFlyerWrapper;")
        assertReturnsEarlyVoid(wuAppsFlyer.method("startTracking"), label = "WU AppsFlyerWrapper.startTracking")
        assertReturnsEarlyVoid(twcAppsFlyer.method("startTracking"), label = "TWC AppsFlyerWrapper.startTracking")
        assertReturnsEarlyVoid(wuAppsFlyer.method("trackEvent"), label = "WU AppsFlyerWrapper.trackEvent")
        assertReturnsEarlyVoid(twcAppsFlyer.method("trackEvent"), label = "TWC AppsFlyerWrapper.trackEvent")
        assertEquals(
            Opcode.INVOKE_STATIC,
            wuAppsFlyer.method("registerConversionListener").instructions().first().opcode,
            "WU AppsFlyerWrapper.registerConversionListener must stay stock",
        )

        // 3. mParticle service entry points return Unit; getClient stays stock.
        val service = klass("Lcom/wunderground/android/weather/mparticle/MainMParticleAnalyticsService;")
        fun suspendEntry(name: String) = service.methods.single { it.name == name && it.returnType == "Ljava/lang/Object;" }
        val stubbed = listOf(
            "start", "started", "logEvent", "login", "register", "logout", "reset", "setDeviceLocation", "setUserAttributes",
        )
        for (name in stubbed) {
            val method = suspendEntry(name)
            assertEquals(
                "Lkotlin/coroutines/Continuation;",
                method.parameterTypes.last().toString(),
                "$name must be the suspend entry point",
            )
            assertReturnsUnit(method, "MainMParticleAnalyticsService.$name")
        }
        assertEquals(
            Opcode.INVOKE_STATIC,
            service.method("getClient").instructions().first().opcode,
            "getClient must still read MParticle.getInstance()",
        )
        // start and logout are the service paths that launch MParticle.start (withContext on
        // Main); both now return before that launch.
        for (name in listOf("start", "logout")) {
            val launch = suspendEntry(name).instructions().indexOfFirst {
                it.methodRef()?.let { r -> r.definingClass == "Lkotlinx/coroutines/BuildersKt;" && r.name == "withContext" } == true
            }
            assertTrue(launch > 1, "$name must still hold its stock withContext launch behind the early return")
        }

        // 4. BeaconKit: sendBeacons builds BeaconResults(event.getEventName(), new LinkedHashMap)
        // from the event parameter and returns it before any beacon is built.
        val sendBeacons = klass("Lcom/weather/beaconkit/StandardBeaconService;").method("sendBeacons")
        assertChangedFromStock(sendBeacons, "StandardBeaconService.sendBeacons")
        val insns = sendBeacons.instructions()
        val eventRegister = sendBeacons.implementation!!.registerCount - 1
        val getName = insns[0]
        assertEquals("getEventName", getName.methodRef()?.name, "sendBeacons must read the event name first")
        assertEquals(eventRegister, (getName as FiveRegisterInstruction).registerC, "the event name must come from the event parameter")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[1].opcode, "the event name must be kept")
        val nameRegister = (insns[1] as OneRegisterInstruction).registerA
        assertEquals(
            "Ljava/util/LinkedHashMap;",
            ((insns[2] as ReferenceInstruction).reference as TypeReference).type,
            "an empty result map is created",
        )
        val mapRegister = (insns[2] as OneRegisterInstruction).registerA
        assertEquals("<init>", insns[3].methodRef()?.name, "the result map is initialised")
        assertEquals(mapRegister, (insns[3] as FiveRegisterInstruction).registerC, "the new map is the one initialised")
        assertEquals(
            "Lcom/weather/beaconkit/BeaconResults;",
            ((insns[4] as ReferenceInstruction).reference as TypeReference).type,
            "BeaconResults is created",
        )
        val resultRegister = (insns[4] as OneRegisterInstruction).registerA
        val ctor = insns[5] as FiveRegisterInstruction
        assertEquals("Lcom/weather/beaconkit/BeaconResults;", insns[5].methodRef()?.definingClass, "BeaconResults constructor")
        assertEquals(
            listOf(resultRegister, nameRegister, mapRegister),
            listOf(ctor.registerC, ctor.registerD, ctor.registerE),
            "BeaconResults(name, map)",
        )
        assertTrue(nameRegister != mapRegister && nameRegister != resultRegister, "name, map and result use separate registers")
        assertEquals(Opcode.RETURN_OBJECT, insns[6].opcode, "sendBeacons returns the empty result at once")
        assertEquals(resultRegister, (insns[6] as OneRegisterInstruction).registerA, "sendBeacons returns the new BeaconResults")

        // ---- Disable rating prompts ----
        // The initial smart-ratings dialog returns at once and keeps its stock body behind; the
        // home screen still reads the ratings, calls it and bumps the launch counter the stock way.
        val dialog = klass("Lcom/wunderground/android/weather/ui/smartrating/SmartRatingsDialog;").method(
            "showInitialDialog",
            listOf("Landroid/content/Context;", "Lcom/wunderground/android/weather/ui/smartrating/SmartRatings;"),
        )
        assertReturnsEarlyVoid(dialog, label = "SmartRatingsDialog.showInitialDialog")
        assertEquals(
            StockMethods.find(dialog)!!.instructions().map { it.opcode },
            dialog.instructions().drop(1).map { it.opcode },
            "showInitialDialog must keep its stock body behind the return-void",
        )
        val display = klass("Lcom/wunderground/android/weather/ui/home/HomeScreenActivity;").method("displaySmartRatings")
        assertEquals(
            StockMethods.find(display)!!.instructions().map { it.opcode },
            display.instructions().map { it.opcode },
            "HomeScreenActivity.displaySmartRatings must stay stock",
        )
        assertTrue(
            display.instructions().any { it.methodRef()?.name == "showInitialDialog" } &&
                display.instructions().any { it.methodRef()?.name == "incrementLaunchCount" },
            "displaySmartRatings must still call showInitialDialog and incrementLaunchCount",
        )
    }
}
