import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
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

private const val PKG = "com.astrapaging.vff"
private const val ADVERT_PLUGIN = "Lcom/izosa/advert/AdvertPlugin;"
private const val PLUGIN_CALL = "Lcom/getcapacitor/PluginCall;"
private const val MOBILE_ADS = "Lcom/google/android/gms/ads/MobileAds;"
private const val ANALYTICS_PLUGIN = "Lcom/getcapacitor/community/firebaseanalytics/FirebaseAnalytics;"

class VesselFinderSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `license check, Advert plugin handlers, GMA and analytics are patched`() {
        val root = repoRoot()
        val apk = File(root, "apks/vff/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "6.8.0",
            patchNames = setOf("Disable license check", "Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        fun cls(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

        // Disable license check: PairIP.
        assertReturnsEarlyVoid(
            cls("Lcom/pairip/licensecheck/LicenseClient;").method("checkLicense", listOf("Landroid/content/Context;")),
            label = "LicenseClient.checkLicense(Context)",
        )

        // Disable ads, step 1: every @PluginMethod handler(PluginCall) on the Advert plugin starts
        // with call.resolve() on its PluginCall parameter, then return-void. Found like the patch.
        val plugin = cls(ADVERT_PLUGIN)
        val handlers = plugin.methods.filter { m ->
            m.returnType == "V" && m.implementation != null &&
                m.parameterTypes.map(CharSequence::toString) == listOf(PLUGIN_CALL) &&
                m.annotations.any { it.type == "Lcom/getcapacitor/PluginMethod;" }
        }
        val names = handlers.map { it.name }.toSet()
        assertTrue(names.containsAll(listOf("show", "hide", "resize", "fullscreen")), "Advert handlers found: $names")
        for (handler in handlers) {
            val insns = handler.instructions()
            val label = "AdvertPlugin.${handler.name}(PluginCall)"
            val resolve = insns.getOrNull(0)
            val ref = (resolve as? ReferenceInstruction)?.reference as? MethodReference
            // p1 (the PluginCall) is the last register of the frame.
            val callRegister = handler.implementation!!.registerCount - 1
            assertTrue(
                resolve?.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == PLUGIN_CALL &&
                    ref.name == "resolve" && ref.parameterTypes.isEmpty() &&
                    (resolve as FiveRegisterInstruction).registerC == callRegister,
                "$label does not resolve its call first; found ${resolve?.opcode} $ref",
            )
            assertTrue(
                insns.getOrNull(1)?.opcode == Opcode.RETURN_VOID,
                "$label does not return after resolving; found ${insns.getOrNull(1)?.opcode}",
            )
        }

        // Step 2: the plugin method that calls MobileAds.initialize (initializeMobileAdsSdk)
        // returns at once.
        val initializers = plugin.methods.filter { m ->
            m.instructions().any {
                val r = (it as? ReferenceInstruction)?.reference as? MethodReference
                r?.definingClass == MOBILE_ADS && r.name == "initialize"
            }
        }
        assertTrue(initializers.isNotEmpty(), "no AdvertPlugin method calls MobileAds.initialize")
        initializers.forEach { assertReturnsEarlyVoid(it, label = "AdvertPlugin.${it.name}") }

        // Step 3: rule 9, every MobileAds static void is a no-op and first-party id answers false.
        assertMobileAdsStaticsNeutralised(cls(MOBILE_ADS))

        // Disable telemetry, step 1: Firebase Analytics only (deactivated TRUE, ad ID FALSE);
        // Crashlytics, Sessions and Performance keys are absent. Each read only gains its Boolean
        // overwrite of the move-result register.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = false, sessions = false, performance = false)
        assertAnalyticsReadsKeepStock(classes, "firebase_analytics_collection_deactivated", "TRUE")
        assertAnalyticsReadsKeepStock(classes, "google_analytics_adid_collection_enabled", "FALSE")

        // Step 2: every @PluginMethod handler of the Capacitor analytics plugin resolves its call
        // and returns, with the stock body behind; load() keeps its stock body.
        val analytics = cls(ANALYTICS_PLUGIN)
        val analyticsHandlers = analytics.methods.filter { m ->
            m.returnType == "V" && m.implementation != null &&
                m.parameterTypes.map(CharSequence::toString) == listOf(PLUGIN_CALL) &&
                m.annotations.any { it.type == "Lcom/getcapacitor/PluginMethod;" }
        }
        val analyticsNames = analyticsHandlers.map { it.name }.toSet()
        assertTrue(
            analyticsNames.containsAll(listOf("setUserId", "setUserProperty", "logEvent", "setScreenName", "setCollectionEnabled")),
            "analytics plugin handlers found: $analyticsNames",
        )
        for (handler in analyticsHandlers) {
            val insns = handler.instructions()
            val label = "FirebaseAnalytics plugin ${handler.name}(PluginCall)"
            val ref = (insns.getOrNull(0) as? ReferenceInstruction)?.reference as? MethodReference
            assertTrue(
                insns.getOrNull(0)?.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == PLUGIN_CALL &&
                    ref.name == "resolve" && ref.parameterTypes.isEmpty() &&
                    (insns[0] as FiveRegisterInstruction).registerC == handler.implementation!!.registerCount - 1 &&
                    insns.getOrNull(1)?.opcode == Opcode.RETURN_VOID,
                "$label does not resolve its call and return first; found ${insns.take(2).map { it.opcode }}",
            )
            assertStockApartFrom(handler, setOf(0, 1), label)
        }
        assertStockApartFrom(analytics.method("load", emptyList()), emptySet(), "FirebaseAnalytics plugin load()")
    }
}

private fun Instruction.shape() = buildString {
    append(opcode)
    if (this@shape is OneRegisterInstruction) append(" a=").append(registerA)
    (this@shape as? ReferenceInstruction)?.let { append(" r=").append(it.reference) }
}

/** [method] is its stock body plus exactly the instructions at [injected] (patched-body indices). */
private fun assertStockApartFrom(method: Method, injected: Set<Int>, label: String) {
    val stock = StockMethods.find(method) ?: error("$label is not in the stock APK")
    assertEquals(
        stock.instructions().map { it.shape() },
        method.instructions().filterIndexed { index, _ -> index !in injected }.map { it.shape() },
        "$label: the stock body is not intact around the hook",
    )
}

/** Each method reading [key] gains one sget-object Boolean.[value] per read, right after its move-result-object. */
private fun assertAnalyticsReadsKeepStock(classes: List<ClassDef>, key: String, value: String) {
    val readers = classes.flatMap { it.methods }.filter { method ->
        method.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == key }
    }
    assertTrue(readers.isNotEmpty(), "no \"$key\" reader in the emitted dexes")
    for (reader in readers) {
        val insns = reader.instructions()
        val reads = insns.count { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == key }
        val injected = insns.indices.filter { index ->
            val field = (insns[index] as? ReferenceInstruction)?.reference as? FieldReference
            insns[index].opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" &&
                field.name == value && insns.getOrNull(index - 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
        }.toSet()
        assertEquals(reads, injected.size, "${reader.definingClass}->${reader.name}: overwrites per \"$key\" read")
        assertStockApartFrom(reader, injected, "${reader.definingClass}->${reader.name}")
    }
}
