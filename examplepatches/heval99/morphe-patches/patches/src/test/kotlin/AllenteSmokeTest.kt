import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "com.canaldigital.go"
private const val VERSION = "6.3.0.0"
private const val ANALYTICS_MODULE = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;"
private const val PERF_MODULE = "Lio/invertase/firebase/perf/ReactNativeFirebasePerfModule;"
private const val NEW_RELIC_MODULE = "Lcom/NewRelic/NRMModularAgentModule;"

private val TELEMETRY_META = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
)

class AllenteSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable telemetry pins collection off, never starts New Relic and sets the Firebase switches`() {
        val root = repoRoot()
        val apk = File(root, "apks/allente/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // 1. setAnalyticsCollectionEnabled and setPerformanceCollectionEnabled always receive
        // Boolean.FALSE in their first parameter register (p1), followed by the stock body.
        for ((type, name) in listOf(ANALYTICS_MODULE to "setAnalyticsCollectionEnabled", PERF_MODULE to "setPerformanceCollectionEnabled")) {
            val module = classes.singleOrNull { it.type == type } ?: error("$type not found in the emitted dexes")
            val switch = module.method(name)
            val insns = switch.instructions()
            val first = insns.firstOrNull()
            val field = ((first as? ReferenceInstruction)?.reference) as? FieldReference
            check(
                first?.opcode == Opcode.SGET_OBJECT &&
                    field?.definingClass == "Ljava/lang/Boolean;" && field.name == "FALSE",
            ) { "$name does not force Boolean.FALSE" }
            val p1 = switch.implementation!!.registerCount - switch.parameterTypes.size
            check((first as OneRegisterInstruction).registerA == p1) { "$name writes v${first.registerA}, not p1 (v$p1)" }
            val stock = StockMethods.find(switch) ?: error("$type.$name not in the stock APK")
            check(insns.drop(1).map { it.opcode } == stock.instructions().map { it.opcode }) { "$name lost its stock body" }
        }

        // 2. New Relic's startAgent returns at once, so NewRelic.start never runs.
        val newRelic = classes.singleOrNull { it.type == NEW_RELIC_MODULE } ?: error("$NEW_RELIC_MODULE not found")
        assertReturnsEarlyVoid(newRelic.method("startAgent"), label = "$NEW_RELIC_MODULE.startAgent")
        // The other bridge methods (isAgentStarted, setUserId, ...) keep their stock bodies.
        val isStarted = newRelic.method("isAgentStarted")
        check(isStarted.instructions().map { it.opcode } == StockMethods.find(isStarted)!!.instructions().map { it.opcode }) {
            "$NEW_RELIC_MODULE.isAgentStarted changed"
        }

        // 3. The Firebase switches are set exactly once on <application>.
        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("firebase_sessions_enabled") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml with the telemetry meta-data under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        fun Element.children(tag: String) =
            getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
        val application = manifest.children("application").single()
        val metaData = application.children("meta-data")
            .filter { it.parentNode == application }
            .groupBy({ it.getAttribute("android:name") }, { it.getAttribute("android:value") })
        for ((name, value) in TELEMETRY_META) {
            check(metaData[name] == listOf(value)) { "meta-data $name is ${metaData[name]}, expected [$value]" }
        }
    }
}
