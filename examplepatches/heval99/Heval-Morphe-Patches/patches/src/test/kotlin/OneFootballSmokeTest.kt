import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "de.motain.iliga"
private const val GMA = "Lcom/google/android/gms/ads/"
private const val COMPONENT_MODEL = "Lcom/onefootball/experience/core/model/ComponentModel;"
private const val ADS_PROTO = "Lcom/onefootball/experience/component/ads/generated/Ads\$"

class OneFootballSmokeTest {

    // Finds an ad component parser the way the patch's fingerprints do: parse shape
    // (String, I, ComponentModel, protobuf Any) -> ComponentModel plus the call to the generated
    // properties class's parseFrom (still in the body, after the injected return).
    private fun adComponentParse(classes: List<ClassDef>, properties: String): Method {
        val matches = classes.flatMap { it.methods }.filter { method ->
            method.returnType == COMPONENT_MODEL &&
                method.parameterTypes.size == 4 &&
                method.parameterTypes.take(3).map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "I", COMPONENT_MODEL) &&
                method.parameterTypes[3].startsWith("L") &&
                method.instructions().any {
                    it.methodRef()?.let { ref -> ref.definingClass == ADS_PROTO + properties && ref.name == "parseFrom" } == true
                }
        }
        return matches.singleOrNull() ?: error("expected one parse for $properties, found ${matches.size}")
    }

    /** Asserts `const/4 v0, 0x0` + `return-object v0` at the top. */
    private fun assertReturnsNull(method: Method, label: String) {
        val insns = method.instructions()
        val first = insns.getOrNull(0)
        val second = insns.getOrNull(1)
        assertTrue(
            first?.opcode == Opcode.CONST_4 && (first as NarrowLiteralInstruction).narrowLiteral == 0 &&
                (first as OneRegisterInstruction).registerA == 0 &&
                second?.opcode == Opcode.RETURN_OBJECT && (second as OneRegisterInstruction).registerA == 0,
            "$label does not return null; starts with ${first?.opcode}, ${second?.opcode}"
        )
    }

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable ads, Disable telemetry and Hide betting content change the intended code`() {
        val root = repoRoot()
        val apk = File(root, "apks/onefootball/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "15.156.1",
            patchNames = setOf("Disable ads", "Disable telemetry", "Hide betting content"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        fun klass(type: String) = classes.firstOrNull { it.type == type }
            ?: error("$type not found in emitted dexes")

        // Every MobileAds static void (initialize among them, renamed by R8 from 15.150.0) is a
        // no-op, so nothing can throw for lack of init (rule 9: openDebugMenu is reachable from
        // the internal feature-flag screen). The init entry point is the static void taking a
        // Context first.
        val mobileAds = klass(GMA + "MobileAds;")
        assertMobileAdsStaticsNeutralised(mobileAds, required = emptyList())
        val initLike = mobileAds.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.implementation != null &&
                it.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;"
        }
        assertTrue(initLike.isNotEmpty(), "MobileAds has no static void taking a Context")

        // Every Flutter google_mobile_ads plugin load reports NO_FILL (shared helper).
        assertTrue(assertFlutterGmaPluginLoadsFail(classes).isNotEmpty(), "no plugin load methods found")

        // Native load entry points found by signature: both banner loads (BaseAdView, which AdView
        // extends, and AdManagerAdView) and every other void taking one request in the SDK package
        // or static (Context, String, request, ...) load are no-ops.
        val requests = setOf(GMA + "AdRequest;", GMA + "admanager/AdManagerAdRequest;")
        val bannerBase = klass(GMA + "AdView;").superclass!!
        for (owner in listOf(bannerBase, GMA + "admanager/AdManagerAdView;")) {
            val loadAd = klass(owner).methods.filter { it.name == "loadAd" && it.returnType == "V" && it.implementation != null }
            assertTrue(loadAd.isNotEmpty(), "$owner has no loadAd")
            loadAd.forEach { assertReturnsEarlyVoid(it, label = "$owner.loadAd") }
        }
        var otherLoads = 0
        var instanceLoadsOutsideBanners = 0 // the AdLoader request loads: the app's own native ad path
        var staticLoads = 0 // the full-screen loads (Interstitial, Rewarded, AppOpen, ...)
        for (classDef in classes) for (method in classDef.methods) {
            if (method.implementation == null || method.returnType != "V" || method.name == "<init>" || method.name == "<clinit>") continue
            val p = method.parameterTypes.map(CharSequence::toString)
            val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
            val single = !isStatic && classDef.type.startsWith(GMA) && p.size == 1 && p[0] in requests
            val staticLoad = isStatic && p.size >= 3 && p[0] == "Landroid/content/Context;" &&
                p[1] == "Ljava/lang/String;" && p[2] in requests
            if (single || staticLoad) {
                otherLoads++
                if (staticLoad) staticLoads++
                if (single && classDef.type != bannerBase && classDef.type != GMA + "admanager/AdManagerAdView;") {
                    instanceLoadsOutsideBanners++
                }
                assertReturnsEarlyVoid(method, label = "${classDef.type}->${method.name}(${p.joinToString("")})")
            }
        }
        // 15.150.0 has 11 sites: 2 banner loads, 3 AdLoader-style instance loads, 6 static loads.
        assertTrue(otherLoads >= 3, "expected at least 3 load entry points by signature, found $otherLoads")
        assertTrue(instanceLoadsOutsideBanners >= 1, "no AdLoader-style instance load found outside the banner classes")
        assertTrue(staticLoads >= 5, "expected at least 5 static full-screen loads, found $staticLoads")
        // Both native feed ad component parsers return null, so those ad slots are dropped.
        for (properties in listOf("AdComponentProperties;", "PlaceholderAdComponentProperties;")) {
            val parse = adComponentParse(classes, properties)
            assertReturnsNull(parse, label = "${parse.definingClass}->parse ($properties)")
        }

        // The Flutter ad bridge handlers reply "Ad Blocked" before their own code: the injected
        // block (name check, Result.error, return-void) comes before the original method-name
        // comparison. Found the way the fingerprints find them: handle(MethodCall, Result)V
        // holding the channel method name.
        val bridgeParams = listOf("Lio/flutter/plugin/common/MethodCall;", "Lio/flutter/plugin/common/MethodChannel\$Result;")
        for (channelMethod in listOf("getAdData", "getOMPAdData")) {
            val handle = classes.flatMap { it.methods }.single { method ->
                method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == bridgeParams &&
                    method.instructions().any { (it as? ReferenceInstruction)?.reference?.toString() == channelMethod }
            }
            val insns = handle.instructions()
            val error = insns.indexOfFirst {
                it.methodRef()?.let { ref -> ref.name == "error" && ref.definingClass == bridgeParams[1] } == true
            }
            val blocked = insns.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == "Ad Blocked" }
            val firstReturn = insns.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
            val equals = insns.indexOfFirst { it.methodRef()?.let { ref -> ref.definingClass == "Ljava/lang/String;" && ref.name == "equals" } == true }
            assertTrue(
                insns.first().opcode == Opcode.CONST_STRING && equals in 0 until blocked &&
                    blocked in 0 until error && error < firstReturn && firstReturn <= 10,
                "$channelMethod handler does not reply \"Ad Blocked\" first " +
                    "(equals=$equals, blocked=$blocked, error=$error, return=$firstReturn)"
            )
        }

        assertTelemetry(classes)
        assertBetting(classes)
    }

    /**
     * Exact times: every DateUtils.getRelativeTimeSpanString call (18 x (J), 1 x (Context, J),
     * 4 x (J, J, J, I) on 15.153.1) now calls the ExactTimes method with the same name and
     * descriptor, with the same opcode and registers at the same index, and nothing else in those
     * methods changed. The widget formatter returns ExactTimes.exact(Context, item time) first and
     * otherwise runs its stock code unchanged.
     */
    @Test
    fun `Exact times redirects every relative time`() {
        val root = repoRoot()
        val apk = File(root, "apks/onefootball/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk)
        val patched = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "15.156.1",
            patchNames = setOf("Exact times"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = patched.associateBy { it.type }
        val dateUtils = "Landroid/text/format/DateUtils;"
        val exact = "Lapp/template/extension/exacttimes/ExactTimes;"
        fun Instruction.relative(owner: String) = methodRef()?.takeIf {
            it.definingClass == owner && it.name == "getRelativeTimeSpanString" &&
                (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE)
        }
        fun Instruction.registers(): List<Int> = when (this) {
            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
                (startRegister until startRegister + registerCount).toList()
            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
                listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
            else -> error("not an invoke: $opcode")
        }

        val perOverload = sortedMapOf<String, Int>()
        for (cls in stock) for (method in cls.methods) {
            val before = method.instructions()
            if (before.none { it.relative(dateUtils) != null }) continue
            val after = (byType[cls.type] ?: error("${cls.type} missing")).method(method.name, method.params()).instructions()
            check(before.size == after.size && before.map { it.opcode } == after.map { it.opcode }) {
                "${cls.type}.${method.name}: shape changed"
            }
            for ((index, insn) in before.withIndex()) {
                val call = insn.relative(dateUtils)
                if (call == null) {
                    check(insn.refString() == after[index].refString()) { "${cls.type}.${method.name}[$index]: reference changed" }
                    continue
                }
                val redirected = after[index].relative(exact)
                check(
                    redirected != null && redirected.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString) &&
                        redirected.returnType == call.returnType && after[index].registers() == insn.registers()
                ) { "${cls.type}.${method.name}[$index]: not redirected to $exact with the same descriptor and registers" }
                val key = call.parameterTypes.joinToString(",")
                perOverload[key] = (perOverload[key] ?: 0) + 1
            }
        }
        assertEquals(mapOf("J" to 18, "J,J,J,I" to 4, "Landroid/content/Context;,J" to 1), perOverload.toMap(), "relative-time calls per overload")
        val leftover = patched.filter { cls -> cls.type != exact && cls.methods.any { m -> m.instructions().any { it.relative(dateUtils) != null } } }
        check(leftover.isEmpty()) { "DateUtils relative-time calls remain in ${leftover.map { it.type }}" }

        // ExactTimes itself must keep its real DateUtils fallbacks (and the day-label passthrough):
        // redirected to itself they would recurse forever.
        val helper = byType[exact] ?: error("$exact not merged")
        val overloads = listOf(listOf("J"), listOf("Landroid/content/Context;", "J"), listOf("J", "J", "J", "I"))
        for (params in overloads) {
            val twin = helper.method("getRelativeTimeSpanString", params)
            check(twin.returnType == "Ljava/lang/CharSequence;") { "ExactTimes twin $params" }
            val fallbacks = twin.instructions().mapNotNull { it.methodRef() }.filter { it.name == "getRelativeTimeSpanString" }
            check(fallbacks.isNotEmpty() && fallbacks.all { it.definingClass == dateUtils }) {
                "ExactTimes.getRelativeTimeSpanString$params no longer falls back to DateUtils: ${fallbacks.map { it.definingClass }}"
            }
        }
        val selfCalls = helper.methods.sumOf { m -> m.instructions().count { it.relative(exact) != null } }
        assertEquals(0, selfCalls, "ExactTimes calls its own getRelativeTimeSpanString")

        // Widget: stock (Context, J) hands its own time (p1, p2) on as the second and third argument.
        val utils = "Lde/motain/iliga/utils/DateTimeUtils;"
        val oneArg = stock.single { it.type == utils }.method("formatRelativeTime", listOf("Landroid/content/Context;", "J"))
        val oneArgCall = oneArg.instructions().single { it.methodRef()?.name == "formatRelativeTime" }
        val oneArgParams = oneArg.implementation!!.registerCount - 3
        assertEquals(listOf(oneArgParams, oneArgParams + 1, oneArgParams + 2), oneArgCall.registers().take(3), "stock widget time arguments")

        val full = listOf("Landroid/content/Context;", "J", "J", "J", "J")
        val stockWidget = stock.single { it.type == utils }.method("formatRelativeTime", full)
        val widget = byType.getValue(utils).method("formatRelativeTime", full)
        val insns = widget.instructions()
        val firstParam = widget.implementation!!.registerCount - 9
        val hook = insns[0]
        check(
            hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.let { it.definingClass == exact && it.name == "exact" } == true &&
                hook.registers() == listOf(firstParam, firstParam + 1, firstParam + 2)
        ) { "widget hook does not call exact(p0, p1/p2)" }
        val result = (insns[1] as OneRegisterInstruction).registerA
        check(insns[1].opcode == Opcode.MOVE_RESULT_OBJECT && result < firstParam) { "widget hook result register" }
        check(insns[2].opcode == Opcode.IF_EQZ && (insns[2] as OneRegisterInstruction).registerA == result) { "widget hook null check" }
        check(insns[3].opcode == Opcode.RETURN_OBJECT && (insns[3] as OneRegisterInstruction).registerA == result) { "widget hook return" }
        val target = widget.implementation!!.instructions.take(2).sumOf { it.codeUnits } +
            (insns[2] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction).codeOffset
        assertEquals(widget.implementation!!.instructions.take(4).sumOf { it.codeUnits }, target, "the null check jumps to the stock code")
        assertEquals(stockWidget.instructions().map { it.opcode }, insns.drop(4).map { it.opcode }, "stock widget code after the hook")
    }

    /**
     * Disable rating prompts, Hide main tabs, Start tab, Default match tab and Clean shared links with their
     * default options (all four extra tabs hidden, start on Matches, matches open on Line-up), then Hide main
     * tabs with only TV, Start tab on that hidden tab and Default match tab on Ticker.
     */
    @Test
    fun `Rating, tab, match tab and share link patches change the intended code`() {
        val root = repoRoot()
        val apk = File(root, "apks/onefootball/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk).associateBy { it.type }
        val names = setOf("Disable rating prompts", "Hide main tabs", "Start tab", "Default match tab", "Clean shared links")
        val patched = applyPatches(
            apk = apk, workDir = File(workDir, "defaults"), pkg = PKG, version = "15.156.1",
            patchNames = names, allPatches = loadAllPatches(newestPatchBundle(root)),
        ).associateBy { it.type }

        // Rating: ShowReviewReminder.onStart (the only reachedThreshold caller) returns at once.
        val reminder = patched.getValue("Lcom/onefootball/android/activity/observer/ShowReviewReminder;")
            .method("onStart", listOf("Landroid/app/Activity;"))
        assertReturnsEarlyVoid(reminder, label = "ShowReviewReminder.onStart")
        assertTrue(reminder.referencesString("ReviewBottomSheetDialogFragment"), "ShowReviewReminder.onStart lost its stock body")

        assertTabs(stock, patched, hidden = listOf("GAMES_HUB", "TV", "FLICKS", "MARKETPLACE"))
        assertFlutterTabs(patched, hidden = listOf("games_hub", "tv", "flicks", "marketplace"))
        assertStartTab(patched, tab = "MATCHES", method = "openMatches", flags = "Z")
        assertMatchTab(stock, patched, chosen = "LINE_UP")
        assertCleanLinks(stock, patched)

        val options = applyPatches(
            apk = apk, workDir = File(workDir, "options"), pkg = PKG, version = "15.156.1",
            patchNames = setOf("Hide main tabs", "Start tab", "Default match tab"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf(
                "Hide main tabs" to mapOf("hideGamesHub" to false, "hideTv" to true, "hideFlicks" to false, "hideMarketplace" to false),
                "Start tab" to mapOf("startTab" to "TV"),
                "Default match tab" to mapOf("matchTab" to "TICKER"),
            ),
        ).associateBy { it.type }
        assertTabs(stock, options, hidden = listOf("TV"))
        assertFlutterTabs(options, hidden = listOf("tv"))
        assertStartTab(options, tab = "TV", method = "openDiscovery", flags = "Z")
        assertMatchTab(stock, options, chosen = "TICKER")
    }

    private val tabType = "Lcom/onefootball/android/bottomnavigation/BottomNavigationTabType;"

    /** Instruction index each branch of [insns] jumps to (by code-unit offset). */
    private fun branchTarget(insns: List<Instruction>, index: Int): Int {
        val offsets = insns.runningFold(0) { at, insn -> at + insn.codeUnits }
        val target = offsets[index] + (insns[index] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction).codeOffset
        return offsets.indexOf(target).also { check(it in insns.indices) { "branch at $index lands on no instruction" } }
    }

    private fun Instruction.isBranch() = opcode.name.startsWith("if-") || opcode.name.startsWith("goto")

    /** The tab constants that reach an addTab call on some path from the start of [method]. */
    private fun reachableTabs(method: Method): Set<String> {
        val insns = method.instructions()
        val seen = HashSet<Int>()
        val work = ArrayDeque(listOf(0))
        val tabs = sortedSetOf<String>()
        while (work.isNotEmpty()) {
            val i = work.removeFirst()
            if (i !in insns.indices || !seen.add(i)) continue
            val insn = insns[i]
            val field = (insn.ref() as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)
            if (insn.opcode == Opcode.SGET_OBJECT && field?.definingClass == tabType && insns.getOrNull(i + 1)?.methodRef()?.name == "addTab") {
                tabs += field!!.name
            }
            when {
                insn.opcode.name.startsWith("goto") -> work += branchTarget(insns, i)
                insn.opcode.name.startsWith("if-") -> { work += branchTarget(insns, i); work += i + 1 }
                insn.opcode.name.startsWith("return") || insn.opcode == Opcode.THROW -> {}
                else -> work += i + 1
            }
        }
        return tabs
    }

    /** Instructions as (opcode, reference) pairs, for stock-remainder comparisons. */
    private fun List<Instruction>.shape() = map { it.opcode to it.refString() }

    private fun assertTabs(stock: Map<String, ClassDef>, patched: Map<String, ClassDef>, hidden: List<String>) {
        val impl = "Lcom/onefootball/android/bottomnavigation/BottomNavigationConfiguratorImpl;"
        val params = listOf("Lcom/onefootball/android/bottomnavigation/BottomNavigation;")
        val stockBar = stock.getValue(impl).method("showDefaultBottomNavigation", params)
        val bar = patched.getValue(impl).method("showDefaultBottomNavigation", params)
        val all = setOf("HOME", "MATCHES", "GAMES_HUB", "TV", "FLICKS", "PROFILE", "MARKETPLACE")
        assertEquals(all, reachableTabs(stockBar), "stock bar tabs")
        assertEquals(all - hidden.toSet(), reachableTabs(bar), "tabs the patched bar can add (hidden $hidden)")

        // One goto in front of each hidden block, landing after that block's onClick; no branch lands on
        // the block itself; nothing else changed.
        val insns = bar.instructions()
        val gotos = insns.indices.filter { insns[it].opcode.name.startsWith("goto") }
        val listing = insns.withIndex().joinToString("\n") { (i, insn) ->
            "$i ${insn.opcode.name} ${insn.refString().orEmpty()}" + if (insn.isBranch()) " -> ${branchTarget(insns, i)}" else ""
        }
        assertEquals(hidden.size, gotos.size, "gotos in the patched bar:\n$listing")
        for (type in hidden) {
            val start = insns.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.refString() == "$tabType->$type:$tabType" }
            assertTrue(insns[start - 1].opcode.name.startsWith("goto"), "$type block has no goto in front:\n$listing")
            val onClick = (start until insns.size).first { insns[it].methodRef()?.name == "onClick" }
            assertEquals(onClick + 1, branchTarget(insns, start - 1), "$type goto does not land after its onClick")
            check(insns.indices.none { it != start - 1 && insns[it].isBranch() && branchTarget(insns, it) in start..onClick }) {
                "a branch still lands inside the hidden $type block"
            }
        }
        assertEquals(stockBar.instructions().shape(), insns.filterIndexed { i, _ -> i !in gotos }.shape(), "stock bar code around the gotos")
        // The builder chain still runs on the setupTabs() builder: every addTab and build() uses its register.
        val builder = (insns[insns.indexOfFirst { it.methodRef()?.name == "setupTabs" } + 1] as OneRegisterInstruction).registerA
        insns.filter { it.methodRef()?.name in setOf("addTab", "build") }.forEach {
            assertEquals(builder, (it as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC, "builder register")
        }

        // The highlighted tab: valueOf(saved) -> move-result vR; then per hidden tab sget vT + if-eq vR, vT
        // -> sget vR HOME; goto -> the stock return-object vR.
        val activity = "Lde/motain/iliga/activity/OnefootballActivity;"
        val stockActive = stock.getValue(activity).method("getBottomNavigationActiveTab", emptyList())
        val active = patched.getValue(activity).method("getBottomNavigationActiveTab", emptyList())
        val a = active.instructions()
        val valueOf = a.indexOfFirst { it.methodRef()?.name == "valueOf" }
        val tab = (a[valueOf + 1] as OneRegisterInstruction).registerA
        var i = valueOf + 2
        val checked = mutableListOf<String>()
        val home = valueOf + 2 + hidden.size * 2 + 1
        while (a[i].opcode == Opcode.SGET_OBJECT && a[i + 1].opcode == Opcode.IF_EQ) {
            val scratch = (a[i] as OneRegisterInstruction).registerA
            val cmp = a[i + 1] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
            check(scratch != tab && cmp.registerA == tab && cmp.registerB == scratch) { "hidden-tab check registers at $i" }
            assertEquals(home, branchTarget(a, i + 1), "hidden-tab check at $i does not jump to the HOME fallback")
            checked += a[i].refString()!!.substringAfter("->").substringBefore(":")
            i += 2
        }
        assertEquals(hidden, checked, "hidden tabs checked in getBottomNavigationActiveTab")
        assertTrue(a[i].opcode.name.startsWith("goto"), "no goto past the HOME fallback")
        assertEquals(home + 1, branchTarget(a, i), "goto does not reach the stock return")
        check(a[home].opcode == Opcode.SGET_OBJECT && a[home].refString() == "$tabType->HOME:$tabType" &&
            (a[home] as OneRegisterInstruction).registerA == tab) { "HOME fallback does not write v$tab" }
        check(a[home + 1].opcode == Opcode.RETURN_OBJECT && (a[home + 1] as OneRegisterInstruction).registerA == tab) { "stock return" }
        assertEquals(stockActive.instructions().shape(), (a.take(valueOf + 2) + a.drop(home + 1)).shape(), "stock getBottomNavigationActiveTab around the check")
    }

    /** The Flutter bar's JSON: the hidden tabs are built but not put in the list, and asking for one opens Home. */
    private fun assertFlutterTabs(patched: Map<String, ClassDef>, hidden: List<String>) {
        val route = patched.getValue("Lcom/onefootball/core/navigation/MainContainerNavigation;").methods.single { it.name == "buildRoute" }
        val stock = stockOf(route).instructions()
        val puts = hidden.map { id ->
            val at = stock.indexOfFirst { it.stringRef() == id }
            val put = (at until stock.size).first { stock[it].methodRef()?.let { m -> m.definingClass == "Lorg/json/JSONArray;" && m.name == "put" } == true }
            assertEquals(1, (at until put).count { stock[it].methodRef()?.let { m -> m.definingClass == route.definingClass && m.name == "buildRoute\$tab" } == true }, "$id: its tab")
            put
        }
        assertEquals(hidden.size, puts.toSet().size, "one put per hidden tab")
        val request = route.implementation!!.registerCount - 2 // the first of two parameters
        assertEquals("Ljava/lang/String;", route.parameterTypes.first().toString(), "buildRoute's first parameter")
        val inserted = hidden.flatMap {
            listOf("const-string v0 $it", "invoke-virtual[0, $request] Ljava/lang/Object;->equals(Ljava/lang/Object;)Z", "move-result v0", "if-nez v0")
        } + listOf("goto", "const-string v$request home")
        assertEquals(inserted + stockOf(route).code().filterIndexed { i, _ -> i !in puts }, route.code(), "buildRoute")
        val insns = route.instructions()
        val home = inserted.size - 1
        assertEquals(hidden.indices.map { it * 4 + 3 }, branchesTo(insns, home), "the hidden tabs open Home")
        assertEquals(listOf(home - 1), branchesTo(insns, home + 1), "another tab runs the stock code")
    }

    /** Home is started first and the tab opened on it; with the Flutter bar only the tab is opened. */
    private fun assertStartTab(patched: Map<String, ClassDef>, tab: String, method: String, flags: String) {
        val splash = "Lcom/onefootball/android/activity/FastLaunchSplashScreenActivity;"
        val navigation = "Lcom/onefootball/android/navigation/Navigation;"
        val preferences = "Lcom/onefootball/repository/Preferences;"
        val goHome = patched.getValue(splash).method("goHome", emptyList())
        val self = goHome.implementation!!.registerCount - 1
        val stock = stockOf(goHome).instructions()
        val flutter = stock.indexOfFirst { it.opcode == Opcode.IF_EQZ } + 1
        val end = stock.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        val open = listOf(
            "invoke-virtual[$self] $splash->getNavigation()$navigation", "move-result-object v0", "const/4 v1 #0",
            "invoke-interface[0${", 1".repeat(flags.length)}] $navigation->$method($flags)V",
        )
        val save = listOf(
            "invoke-virtual[$self] $splash->getPreferences()$preferences", "move-result-object v0",
            "const-string v1 $tab", "invoke-interface[0, 1] $preferences->setActiveTab(Ljava/lang/String;)V",
        )
        assertInserted("goHome", goHome, mapOf(flutter to open + "return-void", end to save + open), takesJumps = false)
        // What the new calls name exists, and the tab is one the bar knows.
        listOf(splash to "getNavigation", splash to "getPreferences", navigation to method, preferences to "setActiveTab").forEach { (type, name) ->
            val called = goHome.instructions().mapNotNull { it.methodRef() }.first { it.name == name }
            assertTrue(
                generateSequence(patched[type]) { patched[it.superclass] }.flatMap { it.methods }
                    .any { it.name == name && it.parameterTypes == called.parameterTypes && it.returnType == called.returnType },
                "$type has no $name",
            )
        }
        assertTrue(patched.getValue(tabType).staticFields.any { it.name == tab && it.type == tabType }, "no tab $tab")
    }

    private fun assertMatchTab(stock: Map<String, ClassDef>, patched: Map<String, ClassDef>, chosen: String) {
        val owner = "Lcom/onefootball/core/navigation/Activities\$MatchOverview;"
        val pageType = "Lcom/onefootball/core/navigation/startpage/MatchPageType;"
        val params = listOf(
            "Landroid/content/Context;", "J", "J", "J", "Ljava/lang/String;", "Ljava/lang/String;", "Z",
            "Ljava/lang/String;", pageType, "Ljava/util/Map;", "Ljava/lang/String;",
        )
        val stockIntent = stock.getValue(owner).method("newIntent", params)
        val intent = patched.getValue(owner).method("newIntent", params)
        val insns = intent.instructions()
        val firstParam = intent.implementation!!.registerCount - 14
        val p11 = firstParam + 11
        val overview = (insns[1] as OneRegisterInstruction).registerA
        val copy = (insns[2] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
        check(insns[0].opcode == Opcode.IF_EQZ && (insns[0] as OneRegisterInstruction).registerA == p11) { "newIntent does not test p11 for null first" }
        assertEquals(4, branchTarget(insns, 0), "null page type does not jump to the replacement")
        check(insns[1].opcode == Opcode.SGET_OBJECT && insns[1].refString() == "$pageType->OVERVIEW:$pageType") { "OVERVIEW load" }
        check(insns[2].opcode == Opcode.MOVE_OBJECT_FROM16 && (insns[2] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB == p11) { "p11 copy" }
        val ne = insns[3] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        check(insns[3].opcode == Opcode.IF_NE && ne.registerA == copy && ne.registerB == overview) { "OVERVIEW comparison" }
        assertEquals(6, branchTarget(insns, 3), "another page type does not jump to the stock code")
        check(insns[4].opcode == Opcode.SGET_OBJECT && insns[4].refString() == "$pageType->$chosen:$pageType" &&
            (insns[4] as OneRegisterInstruction).registerA == overview) { "chosen page type load ($chosen)" }
        val store = insns[5] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
        check(insns[5].opcode == Opcode.MOVE_OBJECT_FROM16 && store.registerA == p11 && store.registerB == overview) { "chosen page type is not stored in p11" }
        check(overview < firstParam && copy < firstParam && overview != copy) { "scratch registers v$overview / v$copy overlap parameters" }
        assertEquals(stockIntent.instructions().shape(), insns.drop(6).shape(), "stock newIntent after the hook")
    }

    private fun assertCleanLinks(stock: Map<String, ClassDef>, patched: Map<String, ClassDef>) {
        val generator = "Lcom/onefootball/android/share/SharingDataGenerator;"
        val matchParams = listOf(
            "Lcom/onefootball/android/share/data/SharableMatch;",
            "Lcom/onefootball/android/share/data/SharingTrackingOptions;",
            "Lcom/onefootball/android/share/data/SharingFeatureType;",
        )
        val stockMatch = stock.getValue(generator).method("createSharingData", matchParams).instructions()
        val m = patched.getValue(generator).method("createSharingData", matchParams).instructions()
        val utm = m.indexOfFirst { it.refString() == "&utm_content=match" }
        val toStrings = (utm until m.size).filter { m[it].methodRef()?.let { r -> r.definingClass == "Ljava/lang/StringBuilder;" && r.name == "toString" } == true }
        // Stock builds the link twice: the preview request string, then SharingData.url (the shared link).
        assertEquals(
            stockMatch.drop(stockMatch.indexOfFirst { it.refString() == "&utm_content=match" })
                .count { it.methodRef()?.let { r -> r.definingClass == "Ljava/lang/StringBuilder;" && r.name == "toString" } == true },
            toStrings.size, "every string built after the utm append is cleaned",
        )
        assertTrue(toStrings.size >= 2, "the preview and the shared link are both built after the utm append")
        val cleanedLinks = mutableListOf<Int>()
        for (toString in toStrings) {
            val link = (m[toString + 1] as OneRegisterInstruction).registerA
            val h = m.subList(toString + 2, toString + 8)
            val copy = (h[0] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
            val regex = (h[1] as OneRegisterInstruction).registerA
            val empty = (h[2] as OneRegisterInstruction).registerA
            val call = h[3] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            check(
                h[0].opcode == Opcode.MOVE_OBJECT_FROM16 && (h[0] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB == link &&
                    h[1].refString() == "&utm_[^&]*" && h[2].refString() == "" &&
                    h[3].refString() == "Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;" &&
                    listOf(call.registerC, call.registerD, call.registerE) == listOf(copy, regex, empty) &&
                    h[4].opcode == Opcode.MOVE_RESULT_OBJECT && (h[4] as OneRegisterInstruction).registerA == copy &&
                    h[5].opcode == Opcode.MOVE_OBJECT_FROM16 && (h[5] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).let { it.registerA == link && it.registerB == copy }
            ) { "match link is not cleaned with replaceAll right after toString at $toString (link v$link)" }
            check(setOf(copy, regex, empty, link).size == 4) { "replaceAll registers clash: v$copy v$regex v$empty link v$link" }
            cleanedLinks += link
        }
        val withoutCleaners = m.filterIndexed { i, _ -> toStrings.none { i in (it + 2) until (it + 8) } }
        assertEquals(stockMatch.shape(), withoutCleaners.shape(), "stock match share code around the cleaners")
        assertTrue(m.drop(toStrings.first() + 8).any { it.methodRef()?.name == "generateSharePreview" }, "the first cleaned link is not what the preview request reads")
        // The last cleaned string reaches SharingData.<init> as url (argument 8) without being rewritten.
        val init = (toStrings.last() + 8 until m.size).first { m[it].methodRef()?.let { r -> r.definingClass == "Lcom/onefootball/android/share/data/SharingData;" && r.name == "<init>" } == true }
        val urlArg = (m[init] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction).startRegister + 8
        val lastLink = cleanedLinks.last()
        val moves = m.subList(toStrings.last() + 8, init).filter { (it as? OneRegisterInstruction)?.registerA == urlArg || (it as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)?.registerA == urlArg }
        check(urlArg == lastLink || moves.any { (it as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)?.registerB == lastLink && it.opcode.name.startsWith("move-object") }) {
            "SharingData.url (v$urlArg) does not come from the cleaned link v$lastLink"
        }

        // Video links: right after contains("video") the result is forced to 0 for the branch that reads it.
        for (params in listOf(
            listOf("Ljava/lang/String;", "Ljava/lang/Long;", "Ljava/lang/String;"),
            listOf("Ljava/lang/String;", "Ljava/lang/Long;", "Lde/motain/iliga/deeplink/DeepLinkUri;"),
        )) {
            val stockVideo = stock.getValue(generator).method("enrichWithVideoUtm", params).instructions()
            val v = patched.getValue(generator).method("enrichWithVideoUtm", params).instructions()
            val contains = v.indexOfFirst { it.methodRef()?.name == "contains" }
            val result = (v[contains + 1] as OneRegisterInstruction).registerA
            check(v[contains + 2].opcode == Opcode.CONST_16 && (v[contains + 2] as OneRegisterInstruction).registerA == result &&
                (v[contains + 2] as NarrowLiteralInstruction).narrowLiteral == 0) { "enrichWithVideoUtm$params: contains result not forced to 0" }
            check(v[contains + 3].opcode.name.startsWith("if-") && (v[contains + 3] as OneRegisterInstruction).registerA == result) { "enrichWithVideoUtm$params branch" }
            assertEquals(stockVideo.shape(), (v.take(contains + 2) + v.drop(contains + 3)).shape(), "stock enrichWithVideoUtm$params")
        }

        // Shareable match deep link: the four utm_* puts are gone, everything else is stock.
        val builder = "Lcom/onefootball/core/navigation/deeplink/DeepLinkUriBuilder;"
        val shareParams = listOf("Lcom/onefootball/android/share/data/SharableMatch;", "Ljava/lang/String;")
        val stockShare = stock.getValue(builder).method("buildForShareableMatchView", shareParams).instructions()
        val s = patched.getValue(builder).method("buildForShareableMatchView", shareParams).instructions()
        val put = "Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
        assertEquals(stockShare.count { it.refString() == put } - 4, s.count { it.refString() == put }, "utm puts removed")
        assertEquals(stockShare.filter { it.refString() != put }.shape(), s.filter { it.refString() != put }.shape(), "stock shareable link code")
        val keys = s.withIndex().filter { it.value.refString() == put }.map { (i, _) -> s.subList(maxOf(0, i - 2), i).mapNotNull { it.refString() } }
        check(keys.none { k -> k.any { it.startsWith("utm_") } }) { "a utm_* key still reaches HashMap.put: $keys" }
    }

    private fun Instruction.ref(): Any? = (this as? ReferenceInstruction)?.reference

    private fun Instruction.refString(): String? = ref()?.toString()

    private fun Method.referencesString(value: String) = instructions().any { it.refString() == value }

    /** True when the instruction is `sget-object <reg>, Ljava/lang/Boolean;-><field>`. */
    private fun Instruction.isBooleanField(field: String) =
        opcode == Opcode.SGET_OBJECT && refString() == "Ljava/lang/Boolean;->$field:Ljava/lang/Boolean;"

    private fun assertTelemetry(classes: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        fun klass(type: String) = byType[type] ?: error("$type not found in emitted dexes")
        val allMethods = classes.flatMap { it.methods }

        // 1. The tracking opt-out reads true (const/4 + return, found by class and name).
        assertForcedBoolean(
            klass("Lcom/onefootball/repository/preferences/PreferencesImpl;").method("isTrackingOptedOut", emptyList()),
            expected = true,
            label = "PreferencesImpl.isTrackingOptedOut",
        )

        // 2. Adjust: the sending statics return at once, the listener-taking ones keep their bodies,
        // and initSdk starts by calling Adjust.disable().
        val adjust = klass("Lcom/adjust/sdk/Adjust;")
        val adjustNoOps = mapOf(
            "trackEvent" to listOf("Lcom/adjust/sdk/AdjustEvent;"),
            "trackAdRevenue" to listOf("Lcom/adjust/sdk/AdjustAdRevenue;"),
            "trackPlayStoreSubscription" to listOf("Lcom/adjust/sdk/AdjustPlayStoreSubscription;"),
            "trackThirdPartySharing" to listOf("Lcom/adjust/sdk/AdjustThirdPartySharing;"),
            "trackMeasurementConsent" to listOf("Z"),
            "onResume" to emptyList(),
            "onPause" to emptyList(),
            "setPushToken" to listOf("Ljava/lang/String;", "Landroid/content/Context;"),
            "setReferrer" to listOf("Ljava/lang/String;", "Landroid/content/Context;"),
            "processDeeplink" to listOf("Lcom/adjust/sdk/AdjustDeeplink;", "Landroid/content/Context;"),
            "enable" to emptyList(),
        )
        for ((name, parameters) in adjustNoOps) {
            assertReturnsEarlyVoid(adjust.method(name, parameters), label = "Adjust.$name")
        }
        val initSdk = adjust.method("initSdk", listOf("Lcom/adjust/sdk/AdjustConfig;")).instructions()
        assertTrue(
            initSdk.first().opcode == Opcode.INVOKE_STATIC &&
                initSdk.first().refString() == "Lcom/adjust/sdk/Adjust;->disable()V" &&
                initSdk.any { it.refString()?.startsWith("Lcom/adjust/sdk/AdjustInstance;->initSdk") == true },
            "Adjust.initSdk does not call disable() before the stock body",
        )
        for ((name, parameters) in listOf(
            "getAdid" to listOf("Lcom/adjust/sdk/OnAdidReadListener;"),
            "getAttribution" to listOf("Lcom/adjust/sdk/OnAttributionReadListener;"),
            "isEnabled" to listOf("Landroid/content/Context;", "Lcom/adjust/sdk/OnIsEnabledListener;"),
        )) {
            assertTrue(
                adjust.method(name, parameters).instructions().first().opcode != Opcode.RETURN_VOID,
                "Adjust.$name (callback path) was neutered",
            )
        }

        // 3. comScore Analytics.start(Context) returns at once.
        assertReturnsEarlyVoid(
            klass("Lcom/comscore/Analytics;").method("start", listOf("Landroid/content/Context;")),
            label = "comScore Analytics.start",
        )

        // 4. Firebase switches. Analytics: every read of the deactivated flag is followed by a
        // Boolean.TRUE overwrite and every adid read by Boolean.FALSE; Crashlytics: the arbiter's
        // synchronized getter returns false; Sessions and Performance: Boolean.FALSE first.
        for ((key, field) in listOf(
            "firebase_analytics_collection_deactivated" to "TRUE",
            "google_analytics_adid_collection_enabled" to "FALSE",
        )) {
            val readers = allMethods.filter { it.referencesString(key) }
            assertTrue(readers.isNotEmpty(), "no reader of $key found")
            for (reader in readers) {
                val insns = reader.instructions()
                val at = insns.indexOfFirst { it.refString() == key }
                val forced = insns.drop(at).any { it.isBooleanField(field) }
                assertTrue(forced, "${reader.definingClass}->${reader.name} does not overwrite $key with Boolean.$field")
            }
        }
        val crashlytics = allMethods.filter { it.referencesString("firebase_crashlytics_collection_enabled") }
            .map { it.definingClass }.distinct()
            .flatMap { klass(it).methods }
            .filter {
                AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
            }
        assertTrue(crashlytics.size == 1, "expected one Crashlytics collection getter, found ${crashlytics.size}")
        assertForcedBoolean(crashlytics.single(), expected = false, label = "Crashlytics data collection getter")
        val sessions = allMethods.filter {
            it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.isEmpty() && it.referencesString("firebase_sessions_enabled")
        }
        assertTrue(sessions.size == 1, "expected one Sessions override, found ${sessions.size}")
        assertTrue(sessions.single().instructions().first().isBooleanField("FALSE"), "Sessions override does not return Boolean.FALSE")
        val flagTypes = listOf("firebase_performance_collection_deactivated", "firebase_performance_collection_enabled").map { key ->
            allMethods.single { m ->
                m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty() && m.instructions().let {
                    it.size == 2 && it[0].refString() == key
                }
            }.definingClass
        }
        val performance = allMethods.filter { m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() &&
                flagTypes.all { type -> m.instructions().any { it.refString()?.contains(type) == true } }
        }
        assertTrue(performance.size == 1, "expected one Performance collection reader, found ${performance.size}")
        assertTrue(performance.single().instructions().first().isBooleanField("FALSE"), "Performance reader does not return Boolean.FALSE")

        // 5. The Flutter tracking handlers reply success(Integer 0) on their own method name before
        // the stock body, and still chain: the stock getNext().handle(...) call is intact.
        val bridgeParams = listOf("Lio/flutter/plugin/common/MethodCall;", "Lio/flutter/plugin/common/MethodChannel\$Result;")
        for ((handlerClass, channelMethod) in listOf(
            "LogEventMethodHandler" to "logEvent",
            "TrackXpaEventMethodHandler" to "trackXpaEvent",
            "TrackMatchesStreamFilterEventMethodHandler" to "trackMatchesStreamFilterEvent",
        )) {
            val type = "Lcom/onefootball/core/flutter/methodhandlers/$handlerClass;"
            val handle = klass(type).method("handle", bridgeParams)
            val insns = handle.instructions()
            val named = insns.indexOfFirst { it.opcode == Opcode.CONST_STRING && it.refString() == channelMethod }
            val equals = insns.indexOfFirst { it.methodRefOrNull()?.let { r -> r.definingClass == "Ljava/lang/String;" && r.name == "equals" } == true }
            val valueOf = insns.indexOfFirst { it.methodRefOrNull()?.let { r -> r.definingClass == "Ljava/lang/Integer;" && r.name == "valueOf" } == true }
            val success = insns.indexOfFirst { it.methodRefOrNull()?.let { r -> r.definingClass == bridgeParams[1] && r.name == "success" } == true }
            val firstReturn = insns.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
            assertTrue(
                named == 0 && equals in 1 until valueOf && valueOf in 1 until success && success < firstReturn && firstReturn <= 12,
                "$handlerClass does not reply success(0) first (named=$named, equals=$equals, valueOf=$valueOf, success=$success, return=$firstReturn)",
            )
            assertTrue(
                insns.any { it.methodRefOrNull()?.let { r -> r.name == "getNext" && r.definingClass == type } == true } &&
                    insns.any { it.methodRefOrNull()?.let { r -> r.definingClass == "Lcom/onefootball/core/flutter/methodhandlers/MethodHandler;" && r.name == "handle" } == true },
                "$handlerClass no longer chains to getNext().handle",
            )
        }

        // 6. Facebook App Events: logEvent (shape plus the kill-switch string) and the App Events enqueue.
        val facebookLog = allMethods.filter {
            it.returnType == "V" && it.referencesString("app_events_killswitch") &&
                it.params() == listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
        }
        assertTrue(facebookLog.size == 1, "expected one Facebook logEvent, found ${facebookLog.size}")
        assertReturnsEarlyVoid(facebookLog.single(), label = "Facebook logEvent")
        val enqueue = allMethods.filter {
            it.returnType == "V" && it.referencesString("fb_mobile_activate_app") && it.params().size == 2 &&
                it.params().all { p -> p.startsWith("L") }
        }
        assertTrue(enqueue.size == 1, "expected one Facebook App Events enqueue, found ${enqueue.size}")
        assertReturnsEarlyVoid(enqueue.single(), label = "Facebook App Events enqueue")
    }

    private fun Instruction.methodRefOrNull() = methodRef()

    private fun assertBetting(classes: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        fun klass(type: String) = byType[type] ?: error("$type not found in emitted dexes")

        // The registry's key lookup (Flutter) answers "false" for both betting flags first and keeps
        // the stock switch body behind the :stock label.
        val lookup = klass("Lcom/onefootball/opt/featureflag/generated/AllRemoteFeatureFlags;")
            .method("getFeatureFlagValueByFeatureFlagKeyAsString", listOf("Ljava/lang/String;")).instructions()
        val strings = lookup.take(14).mapNotNull { if (it.opcode == Opcode.CONST_STRING) it.refString() else null }
        assertTrue(
            strings == listOf("betting_card_enabled", "legacy_betting_card_enabled", "false"),
            "key lookup does not start with the betting flag check: $strings",
        )
        assertTrue(
            lookup.take(14).any { it.opcode == Opcode.RETURN_OBJECT } &&
                lookup.any { it.methodRef()?.name == "hashCode" },
            "key lookup lost its return or its stock body",
        )

        // The native flags all read through AbstractFeatureFlag.getValue(); it answers
        // Boolean.FALSE for betting_card_enabled and "false" for the legacy key, then the stock body.
        val getValue = klass("Lcom/onefootball/opt/featureflag/AbstractFeatureFlag;").method("getValue", emptyList()).instructions()
        val head = getValue.take(16)
        assertTrue(
            head.first().methodRef()?.name == "getKey" &&
                head.mapNotNull { if (it.opcode == Opcode.CONST_STRING) it.refString() else null } ==
                listOf("betting_card_enabled", "legacy_betting_card_enabled", "false") &&
                head.any { it.isBooleanField("FALSE") } && head.count { it.opcode == Opcode.RETURN_OBJECT } == 2,
            "AbstractFeatureFlag.getValue does not force the betting flags first",
        )
        assertTrue(
            getValue.any { it.methodRef()?.name == "invoke" },
            "AbstractFeatureFlag.getValue lost its stock body",
        )
    }

    private val startPages = "Lcom/onefootball/core/navigation/startpage/"

    /** The addPage calls of a page adapter constructor: instruction index to page type. */
    private fun addedPages(method: Method, type: String): List<Pair<Int, String>> {
        var page = ""
        return method.instructions().mapIndexedNotNull { index, insn ->
            insn.enumConstantOf(type)?.let { page = it }
            if (insn.methodRef()?.name == "createOfficialTab") page = "OFFICIAL"
            if (insn.methodRef()?.name == "addPage") index to page else null
        }
    }

    /**
     * Hide / Default team and competition tabs: the adapter constructors lose exactly the addPage calls
     * of the hidden tabs, the Shop tab is never added, and only the default tabs of the two pages and
     * their links change.
     */
    @Test
    fun `Team and competition tab patches change only the chosen tabs`() {
        val root = repoRoot()
        val apk = File(root, "apks/onefootball/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk).associateBy { it.type }
        val hide = "Hide team and competition tabs"
        val default = "Default team and competition tabs"
        // Official and Shop are hidden by the default options.
        val patched = applyPatches(
            apk = apk, workDir = File(workDir, "pagetabs"), pkg = PKG, version = "15.156.1",
            patchNames = setOf(hide, default), allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf(
                hide to mapOf(
                    "hideTeamStats" to true, "hideTeamTransfers" to true,
                    "hideCompetitionNews" to true, "hideCompetitionKnockout" to true,
                ),
                default to mapOf("teamTab" to "SQUAD", "competitionTab" to "STATS"),
            ),
        ).associateBy { it.type }
        fun both(type: String, name: String, params: List<String>? = null) =
            stock.getValue(type).method(name, params) to patched.getValue(type).method(name, params)

        val team = "${startPages}TeamPageType;"
        val competition = "${startPages}CompetitionPageType;"
        val teamAdapter = "Lcom/onefootball/team/BaseTeamActivity\$TeamPagerAdapter;"
        for ((adapter, type, hidden, all) in listOf(
            PageCase(teamAdapter, team, setOf("STATS", "OFFICIAL", "TRANSFERS"),
                listOf("HOME", "MATCHES", "SEASON", "STATS", "OFFICIAL", "OFFICIAL", "SQUAD", "TRANSFERS")),
            PageCase("Lcom/onefootball/competition/CompetitionActivity\$CompetitionPagerAdapter;", competition,
                setOf("NEWS", "OFFICIAL", "KNOCKOUT"),
                listOf("OVERVIEW", "MATCHDAY", "TABLE", "OFFICIAL", "OFFICIAL", "KNOCKOUT", "KNOCKOUT", "TRANSFER_NEWS", "NEWS", "STATS", "TEAMS")),
        )) {
            val (before, after) = both(adapter, "<init>")
            val stockPages = addedPages(before, type)
            assertEquals(all, stockPages.map { it.second }, "$adapter stock tabs")
            assertEquals(all.filter { it !in hidden }, addedPages(after, type).map { it.second }, "$adapter tabs left")
            val removed = stockPages.filter { it.second in hidden }.map { it.first }.toSet()
            assertEquals(before.code().filterIndexed { i, _ -> i !in removed }, after.code(), "$adapter: other code changed")
        }
        assertReturnsEarlyVoid(patched.getValue(teamAdapter).method("addStorePage", emptyList()), label = "addStorePage")

        fun assertSwapped(methods: Pair<Method, Method>, from: List<String>, to: String, label: String) {
            val before = methods.first.code()
            assertEquals(from.size, before.count { line -> from.any { line.endsWith(it) } }, "$label: stock loads")
            assertEquals(
                before.map { line -> from.firstOrNull { line.endsWith(it) }?.let { line.removeSuffix(it) + to } ?: line },
                methods.second.code(), "$label: more than the default tab changed",
            )
        }
        val activity = "Lcom/onefootball/team/BaseTeamActivity;"
        assertSwapped(both(activity, "getStartPageType"), listOf("$activity->DEFAULT_PAGE_TYPE:$team"), "$team->SQUAD:$team", "team page")
        val resolvers = "Lcom/onefootball/core/navigation/deeplink/resolver/"
        assertSwapped(both("${resolvers}TeamDeepLinkResolver;", "<init>"), listOf("$team->HOME:$team"), "$team->SQUAD:$team", "team links")
        assertSwapped(
            both("Lcom/onefootball/competition/CompetitionActivity;", "getDefaultPageType"),
            listOf("$competition->OVERVIEW:$competition", "$competition->MATCHDAY:$competition"),
            "$competition->STATS:$competition", "competition page",
        )

        // Competition links: the chosen tab overwrites the register the matcher's constructor reads, right
        // before the matcher is created, on both paths that lead there.
        val (linksBefore, linksAfter) = both("${resolvers}CompetitionsDeepLinkResolver;", "<init>")
        val create = linksBefore.instructions().indexOfFirst { it.opcode == Opcode.NEW_INSTANCE }
        val fallback = linksBefore.instructions()[create + 1] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        val code = linksAfter.code()
        assertEquals("sget-object v${fallback.registerD} $competition->STATS:$competition", code[create], "competition link default")
        assertEquals(linksBefore.code(), code.filterIndexed { i, _ -> i != create }, "competition links: other code changed")
        assertEquals(
            branchesTo(linksBefore.instructions(), create), branchesTo(linksAfter.instructions(), create),
            "a path to the matcher skips the chosen tab",
        )
    }

    private data class PageCase(val adapter: String, val type: String, val hidden: Set<String>, val all: List<String>)
}
