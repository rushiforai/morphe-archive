import app.template.patches.shared.liveRegistersAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "dk.bold"
private const val MATCH = "Ldk/bold/networking/Match;"
private const val ODDS_ITEM = "Ldk/bold/networking/OddsItem;"
private const val MATCH_DETAILS_FRAGMENT = "Ldk/bold/matchdetails/MatchDetailsFragment;"

private fun Instruction.calls(owner: String, name: String): Boolean {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference
    return ref?.definingClass == owner && ref.name == name
}

private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** Opcode, registers, literal and reference: equal lists mean identical code. */
private fun Instruction.sig(): String = buildString {
    append(opcode)
    if (this@sig is OneRegisterInstruction) append(" a=").append(registerA)
    if (this@sig is TwoRegisterInstruction) append(" b=").append(registerB)
    if (this@sig is FiveRegisterInstruction) append(" regs=").append(listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount))
    if (this@sig is NarrowLiteralInstruction) append(" n=").append(narrowLiteral)
    if (this@sig is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(reference))
}

/** Index of the instruction [insns][from] (an if/goto) jumps to. */
private fun branchTarget(insns: List<Instruction>, from: Int): Int {
    val offsets = insns.runningFold(0) { at, insn -> at + insn.codeUnits }
    val target = offsets[from] + (insns[from] as OffsetInstruction).codeOffset
    return offsets.indexOf(target).also { check(it in insns.indices) { "branch $from lands on no instruction" } }
}

private fun Method.stock(): Method = StockMethods.find(this) ?: error("stock $definingClass->$name not found")

private val GMA_HOOKS = mapOf(
    "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
    "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" to setOf("loadAd"),
    "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to setOf("load"),
    "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load"),
)

class BoldSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.type(type: String): ClassDef =
        firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")

    @Test
    fun `Disable ads, Disable telemetry, Hide betting content and Keep screen on emit the expected bytecode`() {
        val root = repoRoot()
        val apk = File(root, "apks/bold/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "6.5.2",
            patchNames = setOf("Disable ads", "Disable telemetry", "Hide betting content", "Keep screen on"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"

        for ((owner, names) in GMA_HOOKS) {
            val cls = classes.type(owner)
            for (name in names) {
                val methods = cls.methods.filter {
                    it.name == name && it.returnType == "V" && it.implementation != null
                }
                assertTrue(methods.isNotEmpty(), "$owner has no concrete void $name")
                methods.forEach {
                    assertReturnsEarlyVoid(it, "$owner->$name(${it.parameterTypes.joinToString()})", diagnostics)
                }
            }
        }

        // Disable telemetry: measurement logEvent returns, the Crashlytics collection arbiter and
        // Firebase Performance answer false.
        classes.type("Lcom/google/android/gms/measurement/api/AppMeasurementSdk;").methods
            .filter { it.name == "logEvent" && it.implementation != null }
            .also { assertTrue(it.isNotEmpty(), "AppMeasurementSdk has no concrete logEvent") }
            .forEach { assertReturnsEarlyVoid(it, "AppMeasurementSdk.logEvent", diagnostics) }
        val holders = classes.filter { c ->
            c.methods.any { m ->
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "firebase_crashlytics_collection_enabled"
                } == true
            }
        }
        assertTrue(holders.isNotEmpty(), "no Crashlytics collection holder found\n$diagnostics")
        holders.forEach { h ->
            h.methods.filter { it.implementation != null && it.returnType == "Z" && it.parameterTypes.isEmpty() }
                .forEach { assertForcedBoolean(it, expected = false, label = "${h.type}->${it.name}", diagnostics) }
        }
        assertForcedBoolean(
            classes.type("Lcom/google/firebase/perf/config/ConfigResolver;").method("isPerformanceMonitoringEnabled", emptyList()),
            expected = false, label = "ConfigResolver.isPerformanceMonitoringEnabled", diagnostics,
        )

        // Hide betting content: the match page's odds binder (found like the patch: no-arg void that
        // calls Match.getOdds and OddsItem.getOdds1 and checks "binding") gains exactly one
        // instruction, a null written over the first getOdds() result.
        val binders = classes.flatMap { it.methods.toList() }.filter { m ->
            m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.instructions().any { it.calls(MATCH, "getOdds") } &&
                m.instructions().any { it.calls(ODDS_ITEM, "getOdds1") } &&
                m.instructions().any { it.string() == "binding" }
        }
        check(binders.size == 1) { "expected one odds binder, found ${binders.size}" }
        val bind = binders.single()
        val stockBind = bind.stock()
        val bindInsns = bind.instructions()
        val stockBindInsns = stockBind.instructions()
        val call = stockBindInsns.indexOfFirst { it.calls(MATCH, "getOdds") }
        check(stockBindInsns[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT) { "stock getOdds() result is not kept" }
        val odds = (stockBindInsns[call + 1] as OneRegisterInstruction).registerA
        val nulled = bindInsns[call + 2]
        check(nulled.opcode == Opcode.CONST_4 && (nulled as NarrowLiteralInstruction).narrowLiteral == 0 &&
            (nulled as OneRegisterInstruction).registerA == odds) {
            "instruction after the first getOdds() result is ${nulled.sig()}, not const/4 v$odds, 0x0"
        }
        check(bindInsns.filterIndexed { i, _ -> i != call + 2 }.map { it.sig() } == stockBindInsns.map { it.sig() }) {
            "the odds binder changed beyond the inserted null"
        }
        check(bind.implementation!!.registerCount == stockBind.implementation!!.registerCount) { "odds binder frame changed" }
        // Stock: the read jumps to the null check of that register, whose null branch lands on the tail
        // that sets the odds container GONE.
        check(stockBindInsns[call + 2].opcode == Opcode.GOTO) { "stock read is not followed by a goto" }
        val joined = branchTarget(stockBindInsns, call + 2)
        val nullCheck = (joined until stockBindInsns.size).first { i ->
            stockBindInsns[i] is OneRegisterInstruction && (stockBindInsns[i] as OneRegisterInstruction).registerA == odds
        }
        check(stockBindInsns[nullCheck].opcode == Opcode.IF_EQZ) {
            "first use of v$odds after the read is ${stockBindInsns[nullCheck].sig()}, not its null check"
        }
        val hide = branchTarget(stockBindInsns, nullCheck)
        val tail = stockBindInsns.subList(hide, (hide + 6).coerceAtMost(stockBindInsns.size))
        val gone = tail.indexOfFirst { it.calls("Landroid/view/View;", "setVisibility") }
        check(gone > 0 && (tail[gone - 1] as? NarrowLiteralInstruction)?.narrowLiteral == 8 &&
            tail.drop(gone + 1).firstOrNull()?.opcode == Opcode.RETURN_VOID) {
            "the null branch does not land on setVisibility(GONE); return-void (${tail.map { it.sig() }})"
        }

        // Keep screen on: right after the super call, MatchDetailsFragment.onViewCreated sets
        // keepScreenOn on its view parameter, through a scratch register that is dead in stock.
        val created = classes.type(MATCH_DETAILS_FRAGMENT).method("onViewCreated", listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
        val stockCreated = created.stock()
        val createdInsns = created.instructions()
        val stockCreatedInsns = stockCreated.instructions()
        val superCall = stockCreatedInsns.indexOfFirst {
            it.opcode == Opcode.INVOKE_SUPER && ((it as ReferenceInstruction).reference as MethodReference).name == "onViewCreated"
        }
        check(superCall >= 0) { "stock onViewCreated has no super call" }
        val registers = stockCreated.implementation!!.registerCount
        val view = (stockCreatedInsns[superCall] as FiveRegisterInstruction).registerD
        check(view == registers - 2) { "super call does not pass p1 (v${registers - 2}) as the view, but v$view" }
        val const = createdInsns[superCall + 1]
        check(const.opcode == Opcode.CONST_4 && (const as NarrowLiteralInstruction).narrowLiteral == 1) {
            "onViewCreated does not load true after the super call (${const.sig()})"
        }
        val flag = (const as OneRegisterInstruction).registerA
        val keep = createdInsns[superCall + 2] as FiveRegisterInstruction
        check(createdInsns[superCall + 2].opcode == Opcode.INVOKE_VIRTUAL &&
            (keep as ReferenceInstruction).reference.let { ReferenceUtil.getReferenceString(it) } ==
            "Landroid/view/View;->setKeepScreenOn(Z)V" &&
            keep.registerCount == 2 && keep.registerC == view && keep.registerD == flag) {
            "onViewCreated does not call view.setKeepScreenOn(true) (${createdInsns[superCall + 2].sig()})"
        }
        // The scratch may be a parameter register that is dead here (6.5.2: the Bundle, never read again).
        check(flag != view && flag != registers - 3) { "v$flag overwrites the view or this (frame $registers)" }
        check(flag !in stockCreated.liveRegistersAt(superCall + 1)) { "v$flag is live in stock onViewCreated after the super call" }
        check(createdInsns.filterIndexed { i, _ -> i != superCall + 1 && i != superCall + 2 }.map { it.sig() } ==
            stockCreatedInsns.map { it.sig() }) { "onViewCreated changed beyond the two inserted instructions" }
        check(created.implementation!!.registerCount == registers) { "onViewCreated frame changed" }
    }
}
