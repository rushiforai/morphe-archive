import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.MAX_LOAD_SHOW_HOOKS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.meitu.wink"
private const val VERSION = "3.24.5"
private const val VERSION_CODE = 32405

class WinkSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Wink ads and telemetry are disabled`() {
        val root = repoRoot()
        val apk = File(root, "apks/wink/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = VERSION_CODE,
        )

        val mobileAds = classes.firstOrNull { it.type == "Lcom/google/android/gms/ads/MobileAds;" }
            ?: error("MobileAds class not found in emitted dexes")
        assertMobileAdsStaticsNeutralised(mobileAds, listOf("initialize"))

        for ((type, names) in GMA_LOAD_HOOKS) {
            assertAllReturnEarly(classes, type, *names.toTypedArray())
        }
        for ((type, names) in MAX_LOAD_SHOW_HOOKS) {
            assertAllReturnEarly(classes, type, *names.toTypedArray())
        }
        assertMaxAdViewHidden(classes)

        // Disable telemetry 1: Firebase Analytics only (no Crashlytics, Sessions or Performance).
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = false, sessions = false, performance = false)

        // Disable telemetry 2: Facebook auto-logging and advertiser ID answer false, no install
        // ping, and the App Events core logEvent and enqueue return at once.
        fun klass(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")
        val facebook = klass("Lcom/facebook/FacebookSdk;")
        assertForcedBoolean(facebook.method("getAutoLogAppEventsEnabled", listOf()), expected = false, label = "FacebookSdk.getAutoLogAppEventsEnabled")
        assertForcedBoolean(facebook.method("getAdvertiserIDCollectionEnabled", listOf()), expected = false, label = "FacebookSdk.getAdvertiserIDCollectionEnabled")
        assertReturnsEarlyVoid(
            facebook.method("publishInstallAsync", listOf("Landroid/content/Context;", "Ljava/lang/String;")),
            "FacebookSdk.publishInstallAsync",
        )

        fun Method.holds(string: String) = implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == string
        } == true
        val logEvent = classes.flatMap { it.methods }.single {
            it.returnType == "V" && it.holds("app_events_killswitch") &&
                it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
        }
        assertReturnsEarlyVoid(logEvent, "App Events core logEvent ${logEvent.definingClass}")
        val enqueue = classes.flatMap { it.methods }.single {
            it.returnType == "V" && it.holds("fb_mobile_activate_app") &&
                it.parameterTypes.size == 2 && it.parameterTypes.all { type -> type.startsWith("L") }
        }
        assertReturnsEarlyVoid(enqueue, "App Events enqueue ${enqueue.definingClass}")

        // Adjust stays stock: the go.link deep links resolve only through an initialised SDK.
        val adjust = klass("Lcom/adjust/sdk/Adjust;")
        for (name in listOf("initSdk", "processAndResolveDeeplink")) {
            val method = adjust.methods.single { it.name == name }
            assertTrue(method.instructions().first().opcode != Opcode.RETURN_VOID, "Adjust.$name was changed")
        }
    }
}
