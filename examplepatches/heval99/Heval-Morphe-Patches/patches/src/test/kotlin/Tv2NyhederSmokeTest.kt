import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "dk.tv2.nyhedscenter"
private const val VERSION = "2026.12.1-10191:RELEASE"
private const val NO_ADS_LOADER = "Playing media without ads, as no AdsLoader was provided."
private const val NO_ADS_PROVIDER =
    "Playing media without ads. Configure ad support by calling setAdsLoaderProvider and setAdViewProvider."
private const val ADOBE_NULL_STATUS_LOG = "setPrivacyStatus failed - privacyStatus is null."
private const val PLAYER_CONFIGURATION = "PlayerConfiguration(articleUrl="

private val GEMIUS_EVENTS = listOf(
    "Lcom/gemius/sdk/audience/BaseEvent;",
    "Lcom/gemius/sdk/audience/NetpanelEvent;",
    "Lcom/gemius/sdk/audience/AudienceEvent;",
)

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
    fun `Disable ads neuters every GMA load entry point and Turn off video autoplay gates autoplay on full screen`() {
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
            patchNames = setOf("Disable ads", "Turn off video autoplay"),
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

        // 2. Video ads: media3's createMediaSource (found by its two "Playing media without ads" logs)
        //    gains exactly one instruction, a null written into the register that holds the factory's
        //    ads-loader provider right after it is read in the ads tail. Everything else is stock.
        val creates = classes.flatMap { c -> c.methods.toList() }.filter { m ->
            m.parameterTypes.size == 1 && m.instructions().any { it.string() == NO_ADS_LOADER } &&
                m.instructions().any { it.string() == NO_ADS_PROVIDER }
        }
        check(creates.size == 1) { "expected one media3 createMediaSource, found ${creates.size}" }
        val create = creates.single()
        val stock = StockMethods.find(create) ?: error("stock createMediaSource not found")
        val insns = create.instructions()
        val stockInsns = stock.instructions()
        check(insns.size == stockInsns.size + 1) { "createMediaSource gained ${insns.size - stockInsns.size} instructions" }
        val at = insns.indices.first { i -> i >= stockInsns.size || insns[i].opcode != stockInsns[i].opcode }
        check(insns.filterIndexed { i, _ -> i != at }.map { it.opcode } == stockInsns.map { it.opcode }) {
            "createMediaSource changed beyond one inserted instruction"
        }
        check(create.implementation!!.registerCount == stock.implementation!!.registerCount) { "frame changed" }
        val nulled = insns[at]
        check(nulled.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16) && (nulled as NarrowLiteralInstruction).narrowLiteral == 0) {
            "inserted instruction is ${nulled.opcode}, not a null constant"
        }
        val register = (nulled as OneRegisterInstruction).registerA
        val read = insns[at - 1]
        val field = (read as ReferenceInstruction).reference as FieldReference
        check(read.opcode == Opcode.IGET_OBJECT && field.definingClass == create.definingClass &&
            (read as TwoRegisterInstruction).registerA == register) {
            "the null does not overwrite a factory field read (${read.opcode} $field)"
        }
        val noLoader = insns.indexOfFirst { it.string() == NO_ADS_LOADER }
        val contentReturn = (noLoader - 1 downTo 0).first { insns[it].opcode == Opcode.RETURN_OBJECT }
        check(at - 1 in contentReturn + 1 until noLoader) { "the nulled read is not in the ads tail" }
        // Stock: that field is the provider, the one the tail dereferences before the "no AdsLoader" log.
        check((at + 1 until noLoader).any { j ->
            insns[j].opcode == Opcode.IGET_OBJECT && (insns[j] as TwoRegisterInstruction).registerB == register
        }) { "the nulled field is not dereferenced before the \"no AdsLoader\" log" }

        // 3. Turn off video autoplay: PlayerConfiguration (found by its toString prefix) gains one
        //    and-int/2addr in its primary constructor, isAutoPlay &= isFullScreen right before
        //    isAutoPlay is stored; everything else is stock.
        val configs = classes.filter { c ->
            c.methods.any { m -> m.name == "toString" && m.instructions().any { it.string() == PLAYER_CONFIGURATION } }
        }
        check(configs.size == 1) { "expected one PlayerConfiguration, found ${configs.size}" }
        val config = configs.single()
        val toString = config.method("toString", emptyList())
        val toStringInsns = toString.instructions()
        val labels = toStringInsns.mapNotNull { it.string() }.filter { it.startsWith(", is") }
        check(labels.take(3) == listOf(", isMuted=", ", isAutoPlay=", ", isFullScreen=")) { "toString labels $labels" }
        val flags = toStringInsns.filter { it.opcode == Opcode.IGET_BOOLEAN }
            .map { ((it as ReferenceInstruction).reference as FieldReference).name }
        val init = config.method("<init>", listOf("Ljava/lang/String;", "Z", "Z", "Z", "Z", "Z"))
        val stockInit = StockMethods.find(init) ?: error("stock PlayerConfiguration constructor not found")
        val initInsns = init.instructions()
        val stockInitInsns = stockInit.instructions()
        fun store(insns: List<Instruction>, field: String) = insns.indexOfFirst {
            it.opcode == Opcode.IPUT_BOOLEAN && ((it as ReferenceInstruction).reference as FieldReference).name == field
        }
        val autoPlayStore = store(stockInitInsns, flags[1])
        val registers = stockInit.implementation!!.registerCount
        // Stock: p3 is isAutoPlay and p4 isFullScreen (p0 this, p1 articleUrl, p2 isMuted).
        val autoPlay = (stockInitInsns[autoPlayStore] as TwoRegisterInstruction).registerA
        val fullScreen = (stockInitInsns[store(stockInitInsns, flags[2])] as TwoRegisterInstruction).registerA
        check(autoPlay == registers - 4 && fullScreen == registers - 3) {
            "stock stores isAutoPlay from v$autoPlay and isFullScreen from v$fullScreen (frame $registers)"
        }
        check(stockInitInsns.none { it is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction }) {
            "stock constructor is not straight-line"
        }
        val and = initInsns[autoPlayStore]
        check(and.opcode == Opcode.AND_INT_2ADDR && (and as TwoRegisterInstruction).registerA == autoPlay &&
            and.registerB == fullScreen) {
            "instruction before the isAutoPlay store is ${and.opcode}, not and-int/2addr v$autoPlay, v$fullScreen"
        }
        check(initInsns.filterIndexed { i, _ -> i != autoPlayStore }.map { it.opcode } == stockInitInsns.map { it.opcode }) {
            "PlayerConfiguration constructor changed beyond the inserted and-int"
        }
        check(initInsns.filterIndexed { i, _ -> i != autoPlayStore }.map { (it as? TwoRegisterInstruction)?.registerA } ==
            stockInitInsns.map { (it as? TwoRegisterInstruction)?.registerA }) { "constructor store registers changed" }
        check(init.implementation!!.registerCount == registers) { "constructor frame changed" }
    }

    @Test
    fun `Disable telemetry stops Chartbeat, Gemius, Adobe and Bugsnag`() {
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

        // 3. Gemius audience: all three sendEvent overrides return at once.
        for (type in GEMIUS_EVENTS) {
            val send = classes.singleOrNull { it.type == type }?.methods?.single {
                it.name == "sendEvent" && it.parameterTypes.isEmpty() && it.returnType == "V"
            } ?: error("$type not found in the emitted dexes")
            assertReturnsEarlyVoid(send, "$type.sendEvent")
        }

        // 4. Adobe: setPrivacyStatus (found by its null-argument log) first loads OPT_OUT of its own
        //    parameter enum into p0, then runs the stock body unchanged in the stock frame.
        val setters = classes.flatMap { c -> c.methods.toList() }.filter { m ->
            m.parameterTypes.size == 1 && m.instructions().any { it.string() == ADOBE_NULL_STATUS_LOG }
        }
        check(setters.size == 1) { "expected one Adobe setPrivacyStatus, found ${setters.size}" }
        val setter = setters.single()
        val statusType = setter.parameterTypes.single().toString()
        val stockSetter = StockMethods.find(setter) ?: error("stock setPrivacyStatus not found")
        val setterInsns = setter.instructions()
        val forced = (setterInsns[0] as? ReferenceInstruction)?.reference as? FieldReference
        check(setterInsns[0].opcode == Opcode.SGET_OBJECT && forced?.name == "OPT_OUT" &&
            forced.definingClass == statusType && forced.type == statusType) {
            "setPrivacyStatus does not start with sget-object $statusType->OPT_OUT"
        }
        val p0 = setter.implementation!!.registerCount - 1
        check((setterInsns[0] as OneRegisterInstruction).registerA == p0) { "OPT_OUT is not written into p0 (v$p0)" }
        check(setter.implementation!!.registerCount == stockSetter.implementation!!.registerCount) { "setPrivacyStatus frame changed" }
        check(setterInsns.drop(1).map { it.opcode } == stockSetter.instructions().map { it.opcode }) {
            "the stock setPrivacyStatus body changed behind the forced status"
        }
        // Stock: OPT_OUT is the enum constant built with "optedout" (its name and value strings sit between the
        // previous constant's sput-object and its own).
        val statusInit = classes.single { it.type == statusType }.methods.single { it.name == "<clinit>" }.instructions()
        val optOutPut = statusInit.indexOfFirst {
            it.opcode == Opcode.SPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).name == "OPT_OUT"
        }
        check(optOutPut > 0) { "$statusType has no OPT_OUT initialiser" }
        val previousPut = (optOutPut - 1 downTo 0).firstOrNull { statusInit[it].opcode == Opcode.SPUT_OBJECT } ?: -1
        val optOutStrings = statusInit.subList(previousPut + 1, optOutPut).mapNotNull { it.string() }
        check("optedout" in optOutStrings && "OPT_OUT" in optOutStrings) {
            "$statusType.OPT_OUT is not the \"optedout\" status (strings $optOutStrings)"
        }
    }
}

private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
