import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "se.footballaddicts.livescore"
private const val ANALYTICS_DEACTIVATED_KEY = "firebase_analytics_collection_deactivated"
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private const val CUSTOMER_INFO = "Lcom/revenuecat/purchases/CustomerInfo;"
private const val FORZA_LEGEND = "Forza Legend"
private const val SIGNATURE_SHA1 = "6e1189e8e56ef029d11b8b16f584330cf3226529"

class ForzaFootballSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    /** The one class whose toString starts with [prefix] (found like the patch). */
    private fun List<ClassDef>.byToStringPrefix(prefix: String): Pair<ClassDef, Method> {
        val found = flatMap { cls ->
            cls.methods.filter { it.name == "toString" && it.strings().any { s -> s.startsWith(prefix) } }.map { cls to it }
        }
        assertEquals(1, found.size, "classes with a \"$prefix\" toString: ${found.map { it.first.type }}")
        return found.single()
    }

    /** The boolean field read right after [label] in the toString (as the patch maps it). */
    private fun booleanAfter(cls: ClassDef, toString: Method, label: String): FieldReference {
        val insns = toString.instructions()
        val at = insns.indexOfFirst { it.stringRef() == label }
        assertTrue(at >= 0, "${cls.type} toString has no \"$label\"")
        return insns.drop(at + 1).first { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.definingClass == cls.type }.fieldRef()!!
    }

    /** The method starts with `sget-object vX, Lkotlin/Unit;->?` + `return-object vX`. */
    private fun assertReturnsUnitFirst(method: Method, diagnostics: String) {
        val insns = method.instructions()
        val read = insns.getOrNull(0)
        val ret = insns.getOrNull(1)
        assertTrue(
            read?.opcode == Opcode.SGET_OBJECT && read.fieldRef()?.definingClass == "Lkotlin/Unit;" &&
                read.fieldRef()?.type == "Lkotlin/Unit;" && ret?.opcode == Opcode.RETURN_OBJECT &&
                (ret as OneRegisterInstruction).registerA == (read as OneRegisterInstruction).registerA,
            "${method.label()} does not return kotlin.Unit first; got ${insns.take(2).map { it.opcode }}\n$diagnostics"
        )
    }

    /**
     * Every constructor of [field]'s class that stores it ends each return-void with
     * `move-object/from16 v0, p0`, `const/4 v1, value`, `iput-boolean v1, v0, field`.
     */
    private fun assertForcedInConstructors(cls: ClassDef, field: FieldReference, value: Boolean, what: String) {
        val smali = "${field.definingClass}->${field.name}:${field.type}"
        val stores = cls.methods.filter { ctor ->
            ctor.name == "<init>" && ctor.instructions().any {
                it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.let { f -> "${f.definingClass}->${f.name}:${f.type}" } == smali
            }
        }
        assertTrue(stores.isNotEmpty(), "$what: no ${cls.type} constructor stores ${field.name}")
        for (ctor in stores) {
            val insns = ctor.instructions()
            val p0 = ctor.implementation!!.registerCount - 1 -
                ctor.parameterTypes.map(CharSequence::toString).sumOf { if (it == "J" || it == "D") 2 else 1 }
            val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
            assertTrue(returns.isNotEmpty(), "$what: ${ctor.label()} has no return-void")
            for (r in returns) {
                val move = insns.getOrNull(r - 3)
                val const = insns.getOrNull(r - 2)
                val put = insns.getOrNull(r - 1)
                val ok = move?.opcode == Opcode.MOVE_OBJECT_FROM16 &&
                    (move as TwoRegisterInstruction).registerA == 0 && move.registerB == p0 &&
                    const?.opcode == Opcode.CONST_4 && (const as OneRegisterInstruction).registerA == 1 &&
                    (const as NarrowLiteralInstruction).narrowLiteral == (if (value) 1 else 0) &&
                    put?.opcode == Opcode.IPUT_BOOLEAN && (put as TwoRegisterInstruction).registerA == 1 &&
                    put.registerB == 0 && put.fieldRef()?.let { "${it.definingClass}->${it.name}:${it.type}" } == smali
                assertTrue(
                    ok,
                    "$what: ${ctor.label()} does not store ${field.name} = $value before return-void $r; " +
                        "got ${insns.subList(maxOf(0, r - 3), r).map { it.opcode }}"
                )
            }
        }
    }

    @Test
    fun `Forza patches unlock Legend, fix push, stop ads and telemetry, hide betting`() {
        val root = repoRoot()
        val apk = File(root, "apks/forzafootball/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "7.0.1",
            patchNames = setOf(
                "Disable ads", "Disable telemetry", "Hide betting content", "Enable Premium", "Spoof signature",
                "Themed icon",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertThemedIcon(workDir, "@drawable/app_icon_foreground", "ic_launcher.xml")
        val diagnostics = "emitted classes=${classes.size}"
        val allMethods = classes.flatMap { it.methods }

        // Disable ads 1: the ad slot load (the only method with the "AdOpportunity" event) returns
        // Unit first.
        val loads = allMethods.filter { "AdOpportunity" in it.strings() && "ads/opportunity" in it.strings() }
        assertEquals(1, loads.size, "ad slot loads: ${loads.map { it.label() }}")
        assertReturnsUnitFirst(loads.single(), diagnostics)

        // Disable ads 2: AdsSettings stores prebidEnabled = false in every storing constructor.
        val (adsSettings, adsToString) = classes.byToStringPrefix("AdsSettings(appVersionName=")
        val prebid = booleanAfter(adsSettings, adsToString, ", prebidEnabled=")
        assertForcedInConstructors(adsSettings, prebid, value = false, what = "Disable ads prebidEnabled")

        // Disable telemetry 1: the single "firebase_analytics_collection_deactivated" read is
        // overwritten with Boolean.TRUE after its move-result.
        val readers = allMethods.filter { ANALYTICS_DEACTIVATED_KEY in it.strings() }
        assertEquals(1, readers.size, "$ANALYTICS_DEACTIVATED_KEY readers: ${readers.map { it.label() }}")
        val readInsns = readers.single().instructions()
        val keyIndex = readInsns.indexOfFirst { it.stringRef() == ANALYTICS_DEACTIVATED_KEY }
        val keyRegister = (readInsns[keyIndex] as OneRegisterInstruction).registerA
        val read = readInsns[keyIndex + 1]
        val readRef = (read as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            read is FiveRegisterInstruction && read.registerCount == 2 && read.registerD == keyRegister &&
                readRef?.returnType == "Ljava/lang/Boolean;",
            "the $ANALYTICS_DEACTIVATED_KEY key is not read through a Boolean get(String); got ${read.opcode} $readRef"
        )
        val move = readInsns[keyIndex + 2]
        val forced = readInsns[keyIndex + 3]
        assertTrue(
            move.opcode == Opcode.MOVE_RESULT_OBJECT && forced.opcode == Opcode.SGET_OBJECT &&
                forced.fieldRef()?.definingClass == "Ljava/lang/Boolean;" && forced.fieldRef()?.name == "TRUE" &&
                (forced as OneRegisterInstruction).registerA == (move as OneRegisterInstruction).registerA,
            "the $ANALYTICS_DEACTIVATED_KEY read is not overwritten with Boolean.TRUE; " +
                "got ${readInsns.drop(keyIndex).take(4).map { it.opcode }}"
        )

        // Disable telemetry 2: the kept Sentry startup initializer returns Unit first.
        val sentry = classes.single { it.type == "Lcom/forzafootball/SentryInitializer;" }
            .method("create", listOf("Landroid/content/Context;"))
        assertReturnsUnitFirst(sentry, diagnostics)

        // Disable telemetry 3: every concrete AppsFlyerLib start / logEvent (and logSession /
        // logAdRevenue) returns at once.
        val appsFlyer = classes.filter { it.superclass == APPSFLYER_LIB }.flatMap { cls ->
            cls.methods.filter {
                it.name in setOf("start", "logEvent", "logSession", "logAdRevenue") && it.returnType == "V" && it.implementation != null
            }
        }
        assertTrue(appsFlyer.any { it.name == "start" }, "no concrete AppsFlyerLib start()")
        assertTrue(appsFlyer.any { it.name == "logEvent" }, "no concrete AppsFlyerLib logEvent()")
        appsFlyer.forEach { assertReturnsEarlyVoid(it, it.label(), diagnostics) }

        // Disable telemetry 4: the Crashlytics arbiter (the synchronized ()Z in the class of the
        // "firebase_crashlytics_collection_enabled manifest flag" logger, calling it) answers false.
        val loggers = allMethods.filter { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                m.strings().any { it.startsWith("firebase_crashlytics_collection_enabled manifest flag") }
        }
        assertEquals(1, loggers.size, "Crashlytics arbiter loggers: ${loggers.map { it.label() }}")
        val logger = loggers.single()
        val arbiters = classes.single { it.type == logger.definingClass }.methods.filter { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) &&
                m.instructions().any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == logger.definingClass && call.name == logger.name
                }
        }
        // The patched getter returns before it reaches the logger call, but the call stays in the body.
        assertEquals(1, arbiters.size, "Crashlytics arbiters: ${arbiters.map { it.label() }}")
        assertForcedBoolean(arbiters.single(), false, "Crashlytics ${arbiters.single().label()}", diagnostics)

        // Hide betting content: Betting stores optedOut = true in every storing constructor.
        val (betting, bettingToString) = classes.byToStringPrefix("Betting(country=")
        val optedOut = booleanAfter(betting, bettingToString, ", optedOut=")
        assertForcedInConstructors(betting, optedOut, value = true, what = "Hide betting content optedOut")

        // Enable Premium: the app's only (CustomerInfo)Z with the "Forza Legend" entitlement id
        // (RevenueCat's active entitlements walk) returns true.
        val legendGates = allMethods.filter {
            it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(CUSTOMER_INFO) &&
                FORZA_LEGEND in it.strings()
        }
        assertEquals(1, legendGates.size, "Forza Legend gates: ${legendGates.map { it.label() }}")
        assertForcedBoolean(legendGates.single(), expected = true, label = "Forza Legend gate", diagnostics = diagnostics)

        // Spoof signature: the extension carries the package and the original certificate, and no
        // PackageManager.getPackageInfo(String, ...) call is left outside it (Firebase
        // Installations reads the SHA-1 through one).
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)
    }

    /**
     * Hide match and tournament tabs: the match page loses exactly the list adds of the hidden tabs, and
     * the tournament tab list is copied without the hidden tabs right before its return.
     */
    @Test
    fun `Hide match and tournament tabs drops only the chosen tabs`() {
        val root = repoRoot()
        val apk = File(root, "apks/forzafootball/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk)
        val patch = "Hide match and tournament tabs"
        // Videos is hidden on both pages by the default options.
        val patched = applyPatches(
            apk = apk, workDir = File(workDir, "pagetabs"), pkg = PKG, version = "7.0.1",
            patchNames = setOf(patch), allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf(
                patch to mapOf(
                    "hideMatchStats" to true, "hideMatchTable" to true,
                    "hideTournamentTable" to true, "hideTournamentPlayoff" to true,
                ),
            ),
        ).associateBy { it.type }
        fun Method.patchedSelf() = patched.getValue(definingClass).method(name, parameterTypes.map(CharSequence::toString))
        /** The one enum with exactly the constants [names]. */
        fun tabEnum(names: Set<String>) = stock.single { cls ->
            cls.superclass == "Ljava/lang/Enum;" &&
                cls.staticFields.filter { it.type == cls.type }.map { it.name }.toSet() == names
        }.type

        // Match page: 7 entries are still created, only the ones left are added to the list.
        val matchTab = tabEnum(setOf("Stats", "Tables", "Knockout", "MatchInfo", "Odds", "Videos", "Lineup"))
        fun Method.entries(): List<Int> = instructions().withIndex().filter { (_, insn) ->
            insn.methodRef()?.let { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(matchTab, "Z") } == true
        }.map { it.index }
        val page = stock.flatMap { it.methods }.single { it.name != "<clinit>" && it.entries().size == 7 }
        val order = listOf("Stats", "Tables", "Knockout", "MatchInfo", "Odds", "Videos", "Lineup")
        val hidden = setOf("Stats", "Tables", "Knockout", "Videos")
        val adds = page.entries().map { it + 1 }
        val insns = page.instructions()
        adds.forEach { assertEquals("add", insns[it].methodRef()?.name, "stock list add at $it") }
        // The tab of each entry, checked against the order: the enum constant in the constructor's second register.
        page.entries().forEachIndexed { n, at ->
            val tab = (insns[at] as FiveRegisterInstruction).registerD
            val load = (at - 1 downTo 0).first { insns[it].enumConstantOf(matchTab) != null && (insns[it] as OneRegisterInstruction).registerA == tab }
            assertEquals(order[n], insns[load].enumConstantOf(matchTab), "entry $n")
        }
        val removed = adds.filterIndexed { n, _ -> order[n] in hidden }.toSet()
        assertEquals(4, removed.size, "removed adds")
        assertEquals(page.code().filterIndexed { i, _ -> i !in removed }, page.patchedSelf().code(), "match page: other code changed")

        // Tournament page.
        val tournamentTab = tabEnum(setOf("Overview", "Playoff", "Table", "Odds", "Matches", "PlayerStats", "Videos"))
        val tabs = stock.filter { it.type != tournamentTab }.flatMap { it.methods }.single { m ->
            m.instructions().any { it.methodRef()?.let { c -> c.definingClass == tournamentTab && c.name == "getEntries" } == true }
        }
        val before = tabs.instructions()
        val after = tabs.patchedSelf()
        val entries = before.indexOfFirst { it.methodRef()?.name == "getEntries" }
        val end = (entries until before.size).first { before[it].opcode == Opcode.RETURN_OBJECT }
        val list = (before[end] as OneRegisterInstruction).registerA
        val (copy, tab) = (0..2).filter { it != list }
        val array = "Ljava/util/ArrayList;"
        val inserted = listOf(
            "check-cast v$list Ljava/util/Collection;",
            "new-instance v$copy $array",
            "invoke-direct[$copy, $list] $array-><init>(Ljava/util/Collection;)V",
        ) + listOf("Table", "Playoff", "Videos").flatMap {
            listOf(
                "sget-object v$tab $tournamentTab->$it:$tournamentTab",
                "invoke-virtual[$copy, $tab] $array->remove(Ljava/lang/Object;)Z",
            )
        } + "move-object v$list v$copy"
        assertEquals(tabs.code().take(end) + inserted + tabs.code().drop(end), after.code(), "tournament tabs")
        val jumps = branchesTo(before, end)
        assertTrue(jumps.isNotEmpty(), "no stock branch to the tournament tabs' return")
        assertEquals(jumps, branchesTo(after.instructions(), end), "a path to the return skips the filter")
    }

    /** Default team and tournament tabs: a missing team tab, the Overview fallback and the app's own tournament links. */
    @Test
    fun `Default team and tournament tabs replaces only the missing tab and Overview`() {
        val root = repoRoot()
        val apk = File(root, "apks/forzafootball/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val patch = "Default team and tournament tabs"

        fun check(folder: String, options: Map<String, String>, team: String?, tournament: String?) {
            val classes = applyPatches(
                apk = apk, workDir = File(workDir, folder), pkg = PKG, version = "7.0.1",
                patchNames = setOf(patch), allPatches = loadAllPatches(newestPatchBundle(root)),
                options = mapOf(patch to options),
            )
            fun tabEnum(names: Set<String>) = classes.single { cls ->
                cls.superclass == "Ljava/lang/Enum;" && cls.staticFields.filter { it.type == cls.type }.map { it.name }.toSet() == names
            }.type
            val teamTab = tabEnum(setOf("Overview", "Table", "Matches", "Squad"))
            val tournamentTab = tabEnum(setOf("Overview", "Playoff", "Table", "Odds", "Matches", "PlayerStats", "Videos"))

            // The routes: one constant replaced, two lines (and a nop) in front of the team page's key.
            val routes = classes.theMethod("routes") { it.parameterTypes.size == 4 && it.strings().containsAll(listOf("team(", "tournament(", "stadium(")) }
            val stockInsns = stockOf(routes).instructions()
            val key = stockInsns.indexOfFirst { it.stringRef() == "team(" }
            val fallback = stockInsns.indices.single { stockInsns[it].enumConstantOf(tournamentTab) == "Overview" }
            assertEquals(teamTab, stockInsns[key - 2].methodRef()?.returnType, "the team page's tab")
            val tab = stockInsns[key - 1].registerOf()
            val expected = stockOf(routes).code().toMutableList()
            if (tournament != null) expected[fallback] = "sget-object v${stockInsns[fallback].registerOf()} $tournamentTab->$tournament:$tournamentTab"
            val added = if (team == null) emptyList() else listOf("if-nez v$tab", "sget-object v$tab $teamTab->$team:$teamTab", "nop")
            expected.addAll(key, added)
            assertEquals(expected, routes.code(), "routes")
            if (team != null) {
                val insns = routes.instructions()
                val jumps = branchesTo(stockInsns, key).size
                assertTrue(jumps > 0, "no stock jump to the team page's key")
                assertEquals(jumps, branchesTo(insns, key).size, "jumps that run the check")
                assertEquals(0, branchesTo(insns, key + 3).size, "jumps past the check")
                assertEquals(key + 2, branchTargetOf(insns, key), "a tab from the link is kept")
            }

            // The link to a tournament page.
            val open = classes.theMethod("link") { it.parameterTypes.size == 3 && it.strings().containsAll(listOf("tournament/", "?tab=")) }
            val stockOpen = stockOf(open).instructions()
            val at = stockOpen.indexOfFirst { it.stringRef() == "tournament/" } - 1
            assertInserted(
                "link", open,
                if (tournament == null) emptyMap() else mapOf(
                    at to listOf("sget-object v0 $tournamentTab->Overview:$tournamentTab", "if-ne v8 v0", "sget-object v8 $tournamentTab->$tournament:$tournamentTab"),
                ),
                takesJumps = false,
            )
        }

        check("tabs-default", emptyMap(), team = "Matches", tournament = "Table")
        check("tabs-tournament", mapOf("teamTab" to "Overview", "tournamentTab" to "PlayerStats"), team = null, tournament = "PlayerStats")
    }
}
