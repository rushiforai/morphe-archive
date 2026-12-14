import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "dk.tv2.nyhedscenter"
private const val VERSION = "2026.12.1-10191:RELEASE"

private val GMA_HOOKS = mapOf(
    "Lcom/google/android/gms/ads/BaseAdView;" to listOf("loadAd"),
    "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" to listOf("loadAd"),
    "Lcom/google/android/gms/ads/AdLoader;" to listOf("loadAd", "loadAds"),
    "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to listOf("load"),
    "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to listOf("load"),
)

class Tv2NyhederSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads neuters every GMA load entry point`() {
        val root = repoRoot()
        val apk = File(root, "apks/tv2nyheder/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable ads"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        var checked = 0
        for ((type, names) in GMA_HOOKS) {
            val classDef = classes.singleOrNull { it.type == type }
                ?: error("$type not found in the emitted dexes")
            for (name in names) {
                val methods = classDef.methods.filter {
                    it.name == name && it.returnType == "V" && it.implementation != null
                }
                check(methods.isNotEmpty()) { "$type->$name not found" }
                methods.forEach { method ->
                    check(method.instructions().firstOrNull()?.opcode == Opcode.RETURN_VOID) {
                        "$type->$name does not return at once"
                    }
                    checked++
                }
            }
        }
        check(checked >= 8) { "only $checked GMA load methods checked" }
    }

    @Test
    fun `Disable telemetry stops Chartbeat and Bugsnag`() {
        val root = repoRoot()
        val apk = File(root, "apks/tv2nyheder/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // 1. Both Chartbeat setupTracker overloads return at once.
        val tracker = classes.singleOrNull { it.type == "Lcom/chartbeat/androidsdk/Tracker;" }
            ?: error("Chartbeat Tracker not found in the emitted dexes")
        val setups = tracker.methods.filter {
            it.name == "setupTracker" && it.returnType == "V" && it.implementation != null
        }
        check(setups.size >= 2) { "setupTracker overloads: ${setups.size}" }
        setups.forEach { method ->
            check(method.instructions().firstOrNull()?.opcode == Opcode.RETURN_VOID) {
                "Tracker->setupTracker(${method.parameterTypes.joinToString()}) does not return at once"
            }
        }

        // 2. Bugsnag's HTTP delivery deliver(String, String, Map, byte[]) (the only caller of the
        //    connection opener; TrafficStats-tagged) returns DeliveryStatus.DELIVERED before any stock
        //    instruction, and the stock body follows unchanged with the stock frame.
        val params = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;", "[B")
        val delivers = classes.filter { it.type.startsWith("Lcom/bugsnag/android/") }.flatMap { c ->
            c.methods.filter { m ->
                m.parameterTypes.map(CharSequence::toString) == params && m.instructions().any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroid/net/TrafficStats;" && ref.name == "setThreadStatsTag"
                }
            }
        }
        check(delivers.size == 1) { "expected one Bugsnag deliver(String, String, Map, byte[]), found ${delivers.size}" }
        val deliver = delivers.single()
        val stock = StockMethods.find(deliver) ?: error("stock Bugsnag deliver not found")
        val insns = deliver.instructions()
        val status = (insns[0] as ReferenceInstruction).reference as FieldReference
        check(insns[0].opcode == Opcode.SGET_OBJECT && status.name == "DELIVERED" &&
            status.type == deliver.returnType && status.definingClass == deliver.returnType) {
            "Bugsnag deliver does not start with sget-object DeliveryStatus.DELIVERED"
        }
        check(insns[1].opcode == Opcode.RETURN_OBJECT &&
            (insns[1] as OneRegisterInstruction).registerA == (insns[0] as OneRegisterInstruction).registerA) {
            "Bugsnag deliver does not return DELIVERED at once"
        }
        check(deliver.implementation!!.registerCount == stock.implementation!!.registerCount) { "frame changed" }
        check(insns.drop(2).map { it.opcode } == stock.instructions().map { it.opcode }) {
            "the stock Bugsnag deliver body changed behind the early return"
        }
    }
}
