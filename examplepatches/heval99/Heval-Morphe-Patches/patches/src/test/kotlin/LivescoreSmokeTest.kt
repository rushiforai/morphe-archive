import app.template.patches.livescore.matchtabs.HIDDEN_TAB_CHECK
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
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

private const val PKG = "com.livescore"

private const val SELF_RESTRICTED = "Lcom/livescore/odds/self_restricted/UserSelfRestrictedHelperImpl;"
private const val ANALYTICS = "Lcom/livescore/analytics/"
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private const val CLARITY = "Lcom/microsoft/clarity/Clarity;"

private val EXEMPT_KEYS = listOf(
    "lsm_vote_widget", "global_navigation", "global_shocks", "event_shocks",
    "live_section_shocks", "shocks_notifications", "ls6",
)

class LivescoreSmokeTest {

    @TempDir
    lateinit var workDir: File

    /**
     * Exact times: both relative-time formatters first call ExactTimes.exact with the item time
     * (the shared formatter with its Context), return a non-null result, and otherwise jump to their
     * stock code, which is unchanged.
     */
    @Test
    fun `Exact times returns the exact time from both formatters`() {
        val root = repoRoot()
        val apk = File(root, "apks/livescore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk)
        val patched = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "10.7",
            patchNames = setOf("Exact times"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val exact = "Lapp/template/extension/exacttimes/ExactTimes;"
        check(patched.any { it.type == exact }) { "$exact not merged" }
        fun assertHook(type: String, name: String, params: List<String>, isStatic: Boolean, expectedParams: List<String>) {
            val before = stock.single { it.type == type }.method(name, params)
            val method = patched.single { it.type == type }.method(name, params)
            val insns = method.instructions()
            fun width(type: String) = if (type == "J" || type == "D") 2 else 1
            // Parameter registers: [this] then the parameters; the time is the J right after the
            // Context (static) or after this (instance), so at firstParam + 1 either way.
            val firstParam = method.implementation!!.registerCount - (if (isStatic) 0 else 1) - params.sumOf(::width)
            val start = if (isStatic) firstParam else firstParam + 1
            val hook = insns[0] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
            val ref = (insns[0] as ReferenceInstruction).reference as MethodReference
            check(
                insns[0].opcode == Opcode.INVOKE_STATIC_RANGE && ref.definingClass == exact && ref.name == "exact" &&
                    ref.parameterTypes.map(CharSequence::toString) == expectedParams &&
                    hook.startRegister == start && hook.registerCount == expectedParams.sumOf(::width)
            ) { "$type.$name: does not call exact$expectedParams with the item time first" }
            val result = (insns[1] as OneRegisterInstruction).registerA
            check(insns[1].opcode == Opcode.MOVE_RESULT_OBJECT && result < firstParam) {
                "$type.$name: result register v$result is not a local"
            }
            check(insns[2].opcode == Opcode.IF_EQZ && (insns[2] as OneRegisterInstruction).registerA == result) { "$type.$name: null check" }
            check(insns[3].opcode == Opcode.RETURN_OBJECT && (insns[3] as OneRegisterInstruction).registerA == result) { "$type.$name: return" }
            val code = method.implementation!!.instructions.toList()
            assertEquals(code.take(4).sumOf { it.codeUnits }, code.take(2).sumOf { it.codeUnits } + (insns[2] as OffsetInstruction).codeOffset, "$type.$name: the null check jumps to the stock code")
            assertEquals(before.instructions().map { it.opcode }, insns.drop(4).map { it.opcode }, "$type.$name: stock code after the hook")
        }
        assertHook("Lcom/livescore/utils/text/TimeUtilsKt;", "getElapsedTimeString", listOf("Landroid/content/Context;", "J"), isStatic = true,
            expectedParams = listOf("Landroid/content/Context;", "J"))
        assertHook("Lcom/livescore/feature/watch/adapter/section/ViewHolderWatchVideo;", "getPublicationTimeFromSeconds", listOf("J"), isStatic = false,
            expectedParams = listOf("J"))
    }

    @Test
    fun `Hide betting content, Disable telemetry, Disable ads, Disable nags and Disable update prompts change the targets`() {
        val root = repoRoot()
        val apk = File(root, "apks/livescore/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val stock = patchedApkClasses(apk)
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "10.7",
            patchNames = setOf("Disable ads", "Hide betting content", "Disable telemetry", "Disable nags", "Disable update prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }
        fun cls(type: String): ClassDef = byType[type] ?: error("$type not found in emitted dexes")
        val stockByType = stock.associateBy { it.type }

        // ---- Disable nags: each automatic pop-up returns at once; its stock body follows unchanged. ----
        val chooser = "Lcom/livescore/features/tooltips/PopupChoreographer;"
        val nags = listOf(
            Triple("Lcom/livescore/feedback/FeedbackPopupUseCase;", "handlePopup", listOf(chooser)),
            Triple("Lcom/livescore/features/welcome_login_dialog/LoginPromptPopupUseCase;", "handlePopup", listOf(chooser)),
            Triple("Lcom/livescore/whats_new_modal/WhatsNewDialogExtKt;", "showWhatsNewMEVDialog", listOf(chooser)),
            Triple(
                "Lcom/livescore/architecture/recommended_content/educate_sheet/EducateUserPopupUseCase;", "handlePopup",
                listOf(chooser, "Lcom/livescore/domain/base/Sport;", "Lcom/livescore/architecture/AppRouter;"),
            ),
            Triple("Lgamesys/corp/sportsbook/client/SystemReviewFlowProvider;", "requestSystemReview", listOf("Landroid/app/Activity;")),
        )
        for ((type, name, params) in nags) {
            val patched = cls(type).method(name, params)
            assertReturnsEarlyVoid(patched, "$type->$name")
            assertEquals(
                stockByType.getValue(type).method(name, params).instructions().map { it.opcode },
                patched.instructions().drop(1).map { it.opcode },
                "$type->$name: stock body after the early return",
            )
        }
        // Left alone: the Settings "What's new" row, the tooltips' showPopup, the sync-app and Language sheets.
        for ((type, name) in listOf(
            "Lcom/livescore/whats_new_modal/WhatsNewDialogExtKt;" to "showWhatsNewSettingsDialog",
            "Lcom/livescore/architecture/sync_app/SyncAppPopupKt;" to "showSyncAppPopup",
            "Lcom/livescore/architecture/popups/PopupExtKt;" to "showEcosystemEducationDialog",
        )) {
            assertEquals(
                stockByType.getValue(type).methods.single { it.name == name }.instructions().map { it.opcode },
                cls(type).methods.single { it.name == name }.instructions().map { it.opcode },
                "$type->$name must be left alone",
            )
        }

        // ---- Disable update prompts: only the optional half of isAppUpdateRequired is forced false. ----
        val updateParams = listOf("Lcom/livescore/architecture/config/entities/AppUpdateSettings;")
        val session = "Lcom/livescore/architecture/session/ConfigSessionUseCase;"
        val required = cls(session).method("isAppUpdateRequired", updateParams)
        val reqInsns = required.instructions()
        val dueAt = reqInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isTimeToShowUpdateDialog"
        }
        assertTrue(dueAt > 0, "isAppUpdateRequired: no isTimeToShowUpdateDialog call")
        val due = (reqInsns[dueAt + 1] as OneRegisterInstruction).registerA
        val forcedDue = reqInsns[dueAt + 2]
        assertTrue(
            reqInsns[dueAt + 1].opcode == Opcode.MOVE_RESULT && forcedDue is NarrowLiteralInstruction &&
                forcedDue.narrowLiteral == 0 && (forcedDue as OneRegisterInstruction).registerA == due,
            "isAppUpdateRequired: the update-due result (v$due) is not forced false right after it is read",
        )
        // The force result still decides: the first if-nez reads the isForceUpdate result, the second the forced one.
        val forceAt = reqInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name?.startsWith("isForceUpdate") == true
        }
        val force = (reqInsns[forceAt + 1] as OneRegisterInstruction).registerA
        assertTrue(
            force != due && reqInsns[dueAt + 3].opcode == Opcode.IF_NEZ && (reqInsns[dueAt + 3] as OneRegisterInstruction).registerA == force &&
                reqInsns[dueAt + 4].opcode == Opcode.IF_NEZ && (reqInsns[dueAt + 4] as OneRegisterInstruction).registerA == due,
            "isAppUpdateRequired: the force-update check (v$force) must stay stock",
        )
        assertEquals(
            stockByType.getValue(session).method("isAppUpdateRequired", updateParams).instructions().map { it.opcode },
            reqInsns.filterIndexed { index, _ -> index != dueAt + 2 }.map { it.opcode },
            "isAppUpdateRequired: stock code around the hook",
        )

        // ---- Disable ads ----
        assertForcedBoolean(
            cls("Lcom/livescore/ads/config/AdsRemovalSettings;").method("areAdsDisabled"),
            expected = true,
            label = "AdsRemovalSettings.areAdsDisabled()",
        )
        val gma = "Lcom/google/android/gms/ads/"
        assertAllReturnEarly(classes, "${gma}BaseAdView;", "loadAd")
        assertAllReturnEarly(classes, "${gma}admanager/AdManagerAdView;", "loadAd")
        assertAllReturnEarly(classes, "${gma}AdLoader;", "loadAd", "loadAds")
        assertAllReturnEarly(classes, "${gma}interstitial/InterstitialAd;", "load")
        assertAllReturnEarly(classes, "${gma}admanager/AdManagerInterstitialAd;", "load")
        assertAllReturnEarly(classes, "${gma}rewarded/RewardedAd;", "load")
        assertAllReturnEarly(classes, "${gma}rewardedinterstitial/RewardedInterstitialAd;", "load")
        assertAllReturnEarly(classes, "${gma}appopen/AppOpenAd;", "load")
        // MobileAds.initialize stays (rule 9 does not apply).
        val initialize = cls("${gma}MobileAds;").method("initialize")
        assertTrue(
            initialize.instructions().firstOrNull()?.opcode != Opcode.RETURN_VOID,
            "MobileAds.initialize must be left alone",
        )
        assertAllReturnEarly(classes, "Lcom/blaze/ima/BlazeIMA;", "enableAds")
        assertAllReturnEarly(classes, "Lcom/blaze/gam/BlazeGAM;", "enableCustomNativeAds")
        assertEquals(
            2,
            cls("Lcom/blaze/ima/BlazeIMA;").methods.count { it.name == "enableAds" && it.implementation != null },
            "BlazeIMA.enableAds overloads",
        )
        assertEquals(
            3,
            cls("Lcom/blaze/gam/BlazeGAM;").methods.count { it.name == "enableCustomNativeAds" && it.implementation != null },
            "BlazeGAM.enableCustomNativeAds overloads",
        )

        // ---- Hide betting content ----
        val restricted = cls(SELF_RESTRICTED)
        val gate = restricted.method("isUserBettingSelfRestrictionPassed", listOf("Ljava/lang/String;"))
        val gateInsns = gate.instructions()
        val equalsCall = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
        // Cumulative code-unit address of every instruction, to resolve the branch targets.
        val addresses = gateInsns.runningFold(0) { at, insn -> at + insn.codeUnits }
        val stockStart = EXEMPT_KEYS.size * 4 + 2
        EXEMPT_KEYS.forEachIndexed { i, key ->
            val base = i * 4
            assertEquals(
                key,
                ((gateInsns[base] as ReferenceInstruction).reference as StringReference).string,
                "gate check $i string",
            )
            assertEquals(
                equalsCall,
                ((gateInsns[base + 1] as ReferenceInstruction).reference as MethodReference).let {
                    "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
                },
                "gate check $i call",
            )
            assertEquals(Opcode.MOVE_RESULT, gateInsns[base + 2].opcode, "gate check $i result")
            val branch = gateInsns[base + 3]
            assertEquals(Opcode.IF_NEZ, branch.opcode, "gate check $i branch")
            assertEquals(
                addresses[stockStart],
                addresses[base + 3] + (branch as OffsetInstruction).codeOffset,
                "exempt key $key must fall through to the stock body",
            )
        }
        val hidden = gateInsns[EXEMPT_KEYS.size * 4]
        assertTrue(
            hidden is NarrowLiteralInstruction && hidden.opcode == Opcode.CONST_4 && hidden.narrowLiteral == 0 &&
                gateInsns[stockStart - 1].opcode == Opcode.RETURN &&
                (gateInsns[stockStart - 1] as OneRegisterInstruction).registerA == (hidden as OneRegisterInstruction).registerA,
            "any other key must return false",
        )
        val stockFirst = (gateInsns[stockStart] as ReferenceInstruction).reference as MethodReference
        assertEquals("getClass", stockFirst.name, "the stock body (p1.getClass()) must follow the injection")
        assertForcedBoolean(restricted.method("isAdultAndNotSelfRestricted"), expected = false, label = "isAdultAndNotSelfRestricted()")
        assertForcedBoolean(restricted.method("getBettingAdsHidden"), expected = true, label = "getBettingAdsHidden()")
        // Left alone: the user's odds toggles and the override.
        assertTrue(
            restricted.method("getEnabledOverride").instructions().firstOrNull()?.opcode != Opcode.CONST_4,
            "getEnabledOverride must be left alone",
        )

        // ---- Disable telemetry ----
        // 1. Funnel.
        val universal = cls("${ANALYTICS}UniversalAnalyticsImpl;")
        assertReturnsEarlyVoid(universal.method("track", listOf("${ANALYTICS}UniversalEvent;")), "UniversalAnalyticsImpl.track")
        assertReturnsEarlyVoid(
            universal.method("trackDeeplink", listOf("Landroid/content/Intent;", "Landroid/net/Uri;")),
            "UniversalAnalyticsImpl.trackDeeplink",
        )
        assertReturnsEarlyVoid(universal.method("trackMSClarityEvent", listOf("Ljava/lang/String;")), "UniversalAnalyticsImpl.trackMSClarityEvent")
        assertReturnsEarlyVoid(universal.method("trackScreen", listOf("${ANALYTICS}ScreenTrackData;")), "UniversalAnalyticsImpl.trackScreen")
        for (prefix in listOf("fireScreenViewEvent-", "updateIdentify-")) {
            val methods = universal.methods.filter { it.name.startsWith(prefix) }
            assertTrue(methods.isNotEmpty(), "no $prefix* method")
            methods.forEach { assertReturnsEarlyVoid(it, "UniversalAnalyticsImpl.${it.name}") }
        }
        // enableAnalytics hands the Segment anonymous id to push, so it keeps its body.
        assertTrue(
            universal.methods.filter { it.name == "enableAnalytics" }.all {
                it.instructions().firstOrNull()?.opcode != Opcode.RETURN_VOID
            },
            "UniversalAnalyticsImpl.enableAnalytics must be left alone",
        )

        // 2. SDK enables: the boolean arguments are false before the stock body.
        fun assertArgsForcedFalse(type: String, name: String, parameters: List<String>) {
            val method = cls(type).method(name, parameters)
            val insns = method.instructions()
            val first = method.implementation!!.registerCount - parameters.size
            parameters.indices.forEach { i ->
                val insn = insns[i]
                assertTrue(
                    insn is NarrowLiteralInstruction && insn.opcode == Opcode.CONST_4 && insn.narrowLiteral == 0 &&
                        (insn as OneRegisterInstruction).registerA == first + i,
                    "$type->$name argument ${i + 1} is not forced false; instruction $i is ${insn.opcode}",
                )
            }
            assertTrue(insns.size > parameters.size, "$type->$name lost its stock body")
        }
        assertArgsForcedFalse("${ANALYTICS}FirebaseAnalyticsImpl;", "enable", listOf("Z"))
        assertArgsForcedFalse("${ANALYTICS}SegmentAnalytics;", "enable", listOf("Z", "Z"))
        assertArgsForcedFalse("${ANALYTICS}AmplitudeAnalytics;", "enableAnalytics", listOf("Z", "Z"))
        assertArgsForcedFalse("${ANALYTICS}permutive/PermutiveAnalytics;", "enable", listOf("Z"))

        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = true)
        // 3. Firebase switches, found by the same library strings the patch uses.
        val allMethods = classes.flatMap { c -> c.methods.map { c to it } }
        val analyticsDeactivated = allMethods.filter { (_, m) -> "firebase_analytics_collection_deactivated" in m.strings() }
        assertTrue(analyticsDeactivated.isNotEmpty(), "no firebase_analytics_collection_deactivated reader")
        analyticsDeactivated.forEach { (_, m) ->
            assertTrue(
                m.instructions().any {
                    val field = (it as? ReferenceInstruction)?.reference as? FieldReference
                    it.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == "TRUE"
                },
                "${m.definingClass}->${m.name} does not force Boolean.TRUE for the deactivated flag",
            )
        }
        val crashlyticsLog = allMethods.filter { (_, m) -> m.strings().any { it.startsWith("Crashlytics automatic data collection ") } }
        val arbiterClasses = crashlyticsLog.map { it.first }.distinctBy { it.type }
        assertTrue(arbiterClasses.isNotEmpty(), "no Crashlytics arbiter class")
        val getters = arbiterClasses.flatMap { c ->
            c.methods.filter {
                AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
            }
        }
        assertEquals(1, getters.size, "Crashlytics collection getters")
        assertForcedBoolean(getters.single(), expected = false, label = "Crashlytics isAutomaticDataCollectionEnabled")
        fun assertReturnsBooleanFalseObject(method: Method, label: String) {
            val insns = method.instructions()
            val field = (insns.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
            assertTrue(
                insns.getOrNull(0)?.opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" &&
                    field.name == "FALSE" && insns.getOrNull(1)?.opcode == Opcode.RETURN_OBJECT &&
                    (insns[1] as OneRegisterInstruction).registerA == (insns[0] as OneRegisterInstruction).registerA,
                "$label does not return Boolean.FALSE first",
            )
        }
        val sessions = allMethods.filter { (_, m) ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() && "firebase_sessions_enabled" in m.strings()
        }
        assertEquals(1, sessions.size, "Firebase Sessions override readers")
        assertReturnsBooleanFalseObject(sessions.single().second, "Firebase Sessions override")
        // Performance: the reader that references both flag classes (deactivated and enabled).
        fun flagClass(key: String) = allMethods.single { (_, m) ->
            m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty() && m.instructions().size == 2 &&
                m.strings().singleOrNull() == key
        }.first.type
        val deactivatedFlag = flagClass("firebase_performance_collection_deactivated")
        val enabledFlag = flagClass("firebase_performance_collection_enabled")
        fun Method.references(type: String) = instructions().any {
            val ref = (it as? ReferenceInstruction)?.reference
            (ref is MethodReference && ref.definingClass == type) || (ref is FieldReference && ref.definingClass == type)
        }
        val perfReaders = allMethods.filter { (_, m) ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty() &&
                m.references(deactivatedFlag) && m.references(enabledFlag)
        }
        assertEquals(1, perfReaders.size, "Performance collection readers")
        assertReturnsBooleanFalseObject(perfReaders.single().second, "Firebase Performance reader")

        // 4. AppsFlyer: every concrete method on the subclass(es).
        val appsFlyerImpls = classes.filter { it.superclass == APPSFLYER_LIB }
        assertTrue(appsFlyerImpls.isNotEmpty(), "no AppsFlyerLib implementation")
        val appsFlyerNames = setOf("start", "logEvent", "logSession", "sendAdRevenue", "sendAdImpression")
        val appsFlyerTargets = appsFlyerImpls.flatMap { c ->
            c.methods.filter { it.name in appsFlyerNames && it.returnType == "V" && it.implementation != null }
        }
        assertTrue(appsFlyerTargets.any { it.name == "start" }, "AppsFlyer start not found")
        assertTrue(appsFlyerTargets.any { it.name == "logEvent" }, "AppsFlyer logEvent not found")
        appsFlyerTargets.forEach { assertReturnsEarlyVoid(it, "AppsFlyer ${it.definingClass}->${it.name}") }

        // 5. Microsoft Clarity.
        val clarity = cls(CLARITY)
        val booleanObjectNames = listOf(
            "initialize", "resume", "consent", "startNewSession", "setCustomUserId",
            "setCustomSessionId", "setCurrentScreenName", "setOnSessionStartedCallback",
        )
        for (name in booleanObjectNames) {
            val methods = clarity.methods.filter { it.name == name && it.returnType == "Ljava/lang/Boolean;" }
            assertTrue(methods.isNotEmpty(), "Clarity.$name not found")
            methods.forEach { assertReturnsBooleanFalseObject(it, "Clarity.$name(${it.params().joinToString()})") }
        }
        assertEquals(2, clarity.methods.count { it.name == "initialize" }, "Clarity.initialize overloads")
        for (name in listOf("sendCustomEvent", "setCustomTag")) {
            val methods = clarity.methods.filter { it.name == name && it.returnType == "Z" }
            assertTrue(methods.isNotEmpty(), "Clarity.$name not found")
            methods.forEach { assertForcedBoolean(it, expected = false, label = "Clarity.$name") }
        }
    }

    /**
     * Default team and competition tabs: a page asked for no tab opens the chosen one, the tabs the
     * navigator fills in (Matches, Table) and the scores shortcut row's Overview become the chosen one, and a
     * named tab is returned unchanged.
     */
    @Test
    fun `Default team and competition tabs replace only the default tab`() {
        val root = repoRoot()
        val apk = File(root, "apks/livescore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk).associateBy { it.type }
        val patch = "Default team and competition tabs"
        val patched = applyPatches(
            apk = apk, workDir = File(workDir, "pagetabs"), pkg = PKG, version = "10.7",
            patchNames = setOf(patch), allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf(patch to mapOf("teamTab" to "Squad", "competitionTab" to "Matches")),
        ).associateBy { it.type }

        fun check(owner: String, name: String, params: List<String>, load: (Int) -> List<String>) {
            val before = stock.getValue(owner).method(name, params)
            val after = patched.getValue(owner).method(name, params)
            val end = before.instructions().size - 1
            val register = (before.instructions()[end] as OneRegisterInstruction).registerA
            val expected = before.code().take(end) + "if-nez v$register" + load(register) + "return-object v$register"
            assertEquals(expected, after.code(), "$owner->$name")
            assertEquals(after.instructions().size - 1, branchTargetOf(after.instructions(), end), "$name: a named tab does not go straight to the return")
        }

        val team = "Lcom/livescore/navigation/teams/TeamScreenNavigator\$TabIds;"
        val teamPage = "Lcom/livescore/architecture/team/TeamMainFragment;"
        check(teamPage, "tabIdToOpen_delegate\$lambda\$0", listOf(teamPage), { v ->
            listOf("sget-object v$v $team->Squad:$team", "invoke-virtual[$v] $team->getTabName()Ljava/lang/String;", "move-result-object v$v")
        })
        val competition = "Lcom/livescore/navigation/stages/CompetitionsScreenNavigator\$TabIds;"
        val chosen = "$competition->Matches:$competition"
        check(
            "Lcom/livescore/features/stages/competitions/CompetitionMainFragment;", "getTabIdToOpen", listOf("Z"),
            { v -> listOf("sget-object v$v $chosen") },
        )
        for ((owner, name, tabs) in listOf(
            Triple("Lcom/livescore/navigation/stages/CommonStagesScreenNavigator;", "promiseOpenStage", listOf("Matches", "Table")),
            Triple("Lcom/livescore/architecture/scores/ScoresFragment;", "handleClick", listOf("Overview")),
        )) {
            val before = stock.getValue(owner).methods.single { m -> m.name == name && m.implementation != null }
            val loads = before.code().filter { it.startsWith("sget-object") && it.endsWith(":$competition") }
            assertEquals(tabs.map { "$competition->$it:$competition" }, loads.map { it.substringAfterLast(' ') }, "$owner->$name stock tabs")
            val expected = before.code().map { line -> tabs.fold(line) { text, tab -> text.replace("$competition->$tab:$competition", chosen) } }
            val after = patched.getValue(owner).method(name, before.parameterTypes.map(CharSequence::toString)).code()
            assertEquals(expected, after, "$owner->$name")
        }
    }

    /**
     * Open on Favourites: a start without a link opens Scores as in stock and then Favourites through the
     * activity's own switchScreen; a start with a link jumps past both.
     */
    @Test
    fun `Open on Favourites changes only its own step`() {
        val root = repoRoot()
        val apk = File(root, "apks/livescore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk).associateBy { it.type }
        val patched = applyPatches(
            apk = apk, workDir = File(workDir, "favourites"), pkg = PKG, version = "10.7",
            patchNames = setOf("Open on Favourites"), allPatches = loadAllPatches(newestPatchBundle(root)),
        ).associateBy { it.type }

        val activity = "Lcom/livescore/architecture/NavActivity;"
        val tab = "Lcom/livescore/fragments/screenoptions/BottomMenuItemType;"
        val sport = "Lcom/livescore/domain/base/Sport;"
        val before = stock.getValue(activity).method("onStartWorld", listOf("Z")).code()
        val start = patched.getValue(activity).method("onStartWorld", listOf("Z"))
        val after = start.code()
        val scores = after.indices.single { "->openScores\$default(" in after[it] }
        val first = (start.instructions()[scores] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction).startRegister
        val self = start.implementation!!.registerCount - 2
        assertEquals(
            listOf(
                "sget-object v${first + 2} $tab->FAVORITES:$tab",
                "const/4 v${first + 3} #0",
                "invoke-direct[$self, ${first + 1}, ${first + 2}, ${first + 3}] $activity->switchScreen($sport${tab}Z)V",
            ),
            after.subList(scores + 1, scores + 4), "Favourites opens after Scores",
        )
        assertEquals(before, after.filterIndexed { index, _ -> index !in scores + 1..scores + 3 }, "onStartWorld: stock code around the hook")
        val linkCheck = after.indices.last { it < scores && after[it].startsWith("if-nez") }
        assertEquals(scores + 4, branchTargetOf(start.instructions(), linkCheck), "a start with a link does not skip Favourites")
    }

    /**
     * Hide match tabs: the chosen tabs leave both lists right before the app's own empty check, and the two places
     * that open a tab by its name (a tap, a link) skip a hidden one. Everything else is stock.
     */
    @Test
    fun `Hide match tabs filters both tab lists and the two ways into a tab`() {
        val root = repoRoot()
        val apk = File(root, "apks/livescore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val stock = patchedApkClasses(apk).associateBy { it.type }
        val patched = applyPatches(
            apk = apk, workDir = File(workDir, "matchtabs"), pkg = PKG, version = "10.7",
            patchNames = setOf("Hide match tabs"), allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide match tabs" to mapOf("hideLineups" to true, "hideDraw" to true)),
        ).associateBy { it.type }

        val tab = "Lcom/livescore/sevolution/common/Pill;"
        val destination = "Lcom/livescore/sevolution/common/DetailsDestination;"
        val page = "Lcom/livescore/sevolution/fragment/SevOverviewFragment;"
        val check = "$page->$HIDDEN_TAB_CHECK($destination)Z"
        val hidden = listOf("LINEUPS", "DRAW")

        // The lists: removed in front of isEmpty(), whose own result register carries the tab.
        val mapper = "Lcom/livescore/sevolution/mappers/PillsMapper;"
        val mapperParams = listOf("Lcom/livescore/sevolution/repo/models/SoccerOverviewData;", "Z")
        val stockLists = stock.getValue(mapper).methods.single { it.name == "invoke" && it.params() == mapperParams }
        val lists = patched.getValue(mapper).methods.single { it.name == "invoke" && it.params() == mapperParams }
        val before = stockLists.code()
        val empty = before.indexOfFirst { it.endsWith("Ljava/util/List;->isEmpty()Z") }
        val pages = before[empty].substringAfter('[').substringBefore(']').toInt()
        val row = before.single { it.endsWith("Ljava/util/List;->size()I") }.substringAfter('[').substringBefore(']').toInt()
        val scratch = before[empty + 1].substringAfter("move-result v").toInt()
        val removals = hidden.flatMap {
            listOf(
                "sget-object v$scratch $tab->$it:$tab",
                "invoke-interface[$pages, $scratch] Ljava/util/List;->remove(Ljava/lang/Object;)Z",
                "invoke-interface[$row, $scratch] Ljava/util/List;->remove(Ljava/lang/Object;)Z",
            )
        }
        assertTrue(scratch !in stockLists.liveRegistersAt(empty), "v$scratch is still read behind the insert")
        assertEquals(before.take(empty) + removals + before.drop(empty), lists.code(), "the tab lists")
        val listCode = lists.instructions()
        assertEquals(branchesTo(stockLists.instructions(), empty), branchesTo(listCode, empty), "a match without highlights skips the filter")
        assertEquals(emptyList<Int>(), branchesTo(listCode, empty + removals.size), "a jump skips the filter")

        // The check: no destination is not hidden, a listed tab is.
        val helper = patched.getValue(page).method(HIDDEN_TAB_CHECK, listOf(destination))
        assertEquals(
            listOf("if-eqz v2", "invoke-virtual[2] $destination->getPill()$tab", "move-result-object v0") +
                hidden.flatMap { listOf("sget-object v1 $tab->$it:$tab", "if-eq v0 v1") } +
                listOf("const/4 v0 #0", "return v0", "const/4 v0 #1", "return v0"),
            helper.code(), "the hidden tab check",
        )
        val helperCode = helper.instructions()
        val shown = helperCode.size - 4
        assertEquals(shown, branchTargetOf(helperCode, 0), "no destination")
        hidden.indices.forEach { assertEquals(shown + 2, branchTargetOf(helperCode, 4 + 2 * it), "${hidden[it]} is not hidden") }

        // A tap returns before anything of the stock code ran.
        fun opens(method: Method) = method.implementation != null && method.code().any { "SevDetailsInteractor;->onTabChanged(" in it }
        val openers = stock.getValue(page).methods.filter(::opens)
        assertEquals(2, openers.size, "ways into a tab: ${openers.map { it.name }}")
        val stockTap = openers.single { it.params().lastOrNull() == destination }
        val tap = patched.getValue(page).method(stockTap.name, stockTap.params())
        val argument = tap.implementation!!.registerCount - 1
        assertEquals(
            listOf("invoke-static/range v$argument..+1 $check", "move-result v0", "if-eqz v0", "return-void", "nop") + stockTap.code(),
            tap.code(), "a tap on a hidden tab",
        )
        assertEquals(4, branchTargetOf(tap.instructions(), 2), "a tap on a shown tab")

        // A link to a hidden tab goes on as a link without a tab.
        val stockLink = openers.single { it.name == "navigateByNavArgs" }
        val link = patched.getValue(page).method(stockLink.name, stockLink.params())
        val linkBefore = stockLink.code()
        val open = linkBefore.indexOfFirst { "SevDetailsInteractor;->onTabChanged(" in it }
        val (_, target) = linkBefore[open].substringAfter('[').substringBefore(']').split(", ").map(String::toInt)
        val test = (open downTo 0).first { linkBefore[it] == "if-eqz v$target" }
        val free = linkBefore[test + 2].substringAfter("move-result-object v").toInt()
        assertTrue(free !in stockLink.liveRegistersAt(test), "v$free is still read behind the insert")
        val gate = listOf("invoke-static[$target] $check", "move-result v$free", "if-eqz v$free", "const/4 v$target #0", "nop")
        assertEquals(linkBefore.take(test) + gate + linkBefore.drop(test), link.code(), "a link to a hidden tab")
        val linkCode = link.instructions()
        assertEquals(test + 4, branchTargetOf(linkCode, test + 2), "a link to a shown tab")
        assertEquals(branchesTo(stockLink.instructions(), test), branchesTo(linkCode, test), "a link's tab skips the check")
        assertEquals(emptyList<Int>(), branchesTo(linkCode, test + gate.size), "a jump skips the check")
    }
}
