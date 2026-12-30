import app.template.patches.scores365.lists.COMPETITIONS_HELPER
import app.template.patches.scores365.lists.COUNTRIES_HELPER
import app.template.patches.scores365.spoiler.ADD_VIDEO
import app.template.patches.scores365.spoiler.ASKED_ONCE
import app.template.patches.scores365.spoiler.HEADER_STATISTICS
import app.template.patches.scores365.spoiler.SCORE_FIELDS
import app.template.patches.scores365.spoiler.SCORE_READS
import app.template.patches.scores365.spoiler.SET_ROW_STATUS
import app.template.patches.scores365.spoiler.SPOILER_FEATURES
import app.template.patches.scores365.spoiler.SPOILER_SCORES
import app.template.patches.scores365.spoiler.SPOILER_TABLES
import app.template.patches.scores365.spoiler.SPOILER_TABS
import app.template.patches.scores365.spoiler.ScoreRead
import app.template.patches.scores365.spoiler.TABLE_GROUPS_BRIDGE
import app.template.patches.scores365.spoiler.TABLE_ROWS_BRIDGE
import app.template.patches.scores365.spoiler.callee
import app.template.patches.scores365.spoiler.foulsRead
import app.template.patches.scores365.spoiler.insightsRead
import app.template.patches.scores365.spoiler.scoreTexts
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.scores365"
private const val SPOILER_FREE = "Lapp/template/extension/scores365/SpoilerFree;"
private const val GAME_OBJ = "Lcom/scores365/entitys/GameObj;"
private const val ROW_BINDING = "Lcom/scores365/viewslibrary/databinding/ScoresGameItemLayoutBinding;"
private const val ENTITLEMENT_STATE = "Lcom/scores365/billingClient/entitlement/EntitlementState;"
private const val GATE_ACTIVITY = "Lcom/scores365/gameCenter/GameCenterBaseActivity;"
private const val SPLASH = "Lcom/scores365/ui/Splash;"
private const val SIGNATURE_SHA1 = "47f994bd2eac89f4aeea0aa1d95cb3ba3ec3f1a1"

private const val ADS_REMOVED = "isUserAdsRemoved="
private val FORCE_SHOW_ADS = setOf("forceShowAds", "force_show_ads") // renamed in 15.0.1
private const val PURCHASE_FLAG = "IsUserRemovedAdsPackageBuying"
private val UPDATE_EXTRAS = setOf("ForceUpdateDialog", "NewVersionPopup")

class Scores365SmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `365Scores patches unlock premium, remove ads and update prompts, and route GMS to MicroG RE`() {
        val root = repoRoot()
        val apk = File(root, "apks/365scores/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val stock = patchedApkClasses(apk)
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "15.0.4",
            patchNames = setOf(
                "Disable ads", "Enable Premium", "Disable update prompts", "GmsCore support", "Spoof signature",
                "Spoiler-free mode", "Patch settings", "Hide competitions", "Hide countries", "AMOLED black",
                "Themed icon", "Disable nags", "Hide main tabs", "Disable telemetry", "Keep screen on during matches",
                "Hide match tabs", "Default match tab", "Hide competition cards",
                "Hide competition types", "Hide competitions by name", "Hide finished matches", "Copy match details",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        assertMountHost(classes, "com.facebook.CustomTabMainActivity")
        val byType = classes.associateBy { it.type }

        assertDisableAds(classes)
        assertEnablePremium(byType)
        assertDisableUpdatePrompts(classes)
        assertGmsCoreSupport(classes, workDir, PKG, SPLASH, SIGNATURE_SHA1)
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)
        assertSpoilerFree(classes, byType)
        assertSpoilerScreens(classes, stock)
        assertPatchSettingsEntry(classes)
        assertProfileShortcut(byType)
        assertHideLists(byType)
        assertDisableNags(classes, stock)
        assertHideMainTabs(classes, stock)
        assertMatchTabs(classes, stock)
        assertCompetitionCards(classes, stock)
        assertCompetitionFilters(classes)
        assertHideFinished(classes, stock)
        assertCopyMatch(classes, stock)
        assertDisableTelemetry(classes, stock)
        assertKeepScreenOn(byType, stock)
        assertAmoledBlack(workDir)
        assertThemedIcon(workDir, "@drawable/ic_launcher_foreground",
            "ic_launcher.xml", "ic_launcher_round.xml")
    }

    /** AMOLED black: the five dark theme colors of the decoded values/colors.xml carry the AMOLED values. */
    private fun assertAmoledBlack(workDir: File) {
        val colors = workDir.walkTopDown().singleOrNull { it.name == "colors.xml" && it.parentFile.name == "values" }
            ?: error("res/values/colors.xml was not decoded under $workDir")
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(colors)
        val nodes = doc.getElementsByTagName("color")
        val values = (0 until nodes.length).associate { index ->
            val node = nodes.item(index) as org.w3c.dom.Element
            node.getAttribute("name") to node.textContent.trim().lowercase().let { if (it.length == 9 && it.startsWith("#ff")) "#" + it.substring(3) else it }
        }
        val expected = mapOf(
            "dark_theme_card_background" to "#0a0a0a", "dark_theme_scores_new" to "#0a0a0a",
            "dark_theme_surface_secondary" to "#0a0a0a", "dark_theme_toolbar_color" to "#000000",
            "dark_theme_picks_trend_card" to "#121212",
        )
        for ((name, value) in expected) assertEquals(value, values[name], "AMOLED black: $name")
        // The dark background stays pure black and the dividers are not touched.
        assertEquals("#000000", values["dark_theme_background"], "dark_theme_background")
        assertEquals("#3a4145", values["dark_theme_divider_color"], "dark_theme_divider_color")
    }

    /**
     * Hide competitions / Hide countries: GamesObj.getGames(), getCompetitions() and getCountries() hand the response
     * and its map to ListFilters (filterGames / filterCompetitions / filterCountries). The stock getters read the map into the
     * register of the response, so the calls must come first and pass two different registers.
     */
    private fun assertHideLists(byType: Map<String, ClassDef>) {
        val filters = "Lapp/template/extension/scores365/ListFilters;"
        check(byType[filters] != null) { "ListFilters is not in the patched dex" }
        val games = byType["Lcom/scores365/entitys/GamesObj;"] ?: error("GamesObj not found")
        val map = "Ljava/util/LinkedHashMap;"
        val type = games.type
        assertEquals(
            listOf(
                "iget-object v0 v1 $type->games:$map",
                "if-eqz v0",
                "invoke-static[1, 0] $filters->filterGames(Ljava/lang/Object;Ljava/util/Map;)Ljava/util/Map;",
                "move-result-object v0",
                "return-object v0",
                "iget-object v1 v1 $type->games:$map",
            ),
            games.method("getGames", emptyList()).code().take(6), "GamesObj.getGames",
        )
        assertEquals(5, branchTargetOf(games.method("getGames", emptyList()).instructions(), 1), "GamesObj.getGames without games runs the stock code")
        for ((what, helper) in listOf("Competitions" to COMPETITIONS_HELPER, "Countries" to COUNTRIES_HELPER)) {
            assertEquals(
                listOf("invoke-static[0] $type->$helper($type)$map", "move-result-object v0", "return-object v0"),
                games.method("get$what", emptyList()).code().take(3), "GamesObj.get$what",
            )
            assertEquals(
                listOf(
                    "iget-object v0 v1 $type->${what.lowercase()}:$map",
                    "invoke-static[1, 0] $filters->filter$what(Ljava/lang/Object;$map)$map",
                    "move-result-object v0",
                    "return-object v0",
                ),
                games.methods.single { it.name == helper }.code(), "GamesObj.$helper",
            )
        }
        // "All scores" keeps its rows when the loaded games are all hidden.
        val collection = byType.values.single { cls -> cls.methods.any { it.name == "toString" && "GameCollection(games=" in it.strings() } }
        val add = collection.methods.single { it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", type) }
        val code = add.code()
        val at = code.indexOfFirst { "$filters->noGames" in it }
        val list = add.implementation!!.registerCount - 2
        assertTrue(at > 1 && code[at - 2].endsWith("Ljava/util/List;->isEmpty()Z"), "noGames does not follow games.isEmpty(): ${code.take(6)}")
        assertTrue(code[at].startsWith("invoke-static/range") && code[at].endsWith("$filters->noGames(Ljava/util/List;Ljava/lang/Object;)Z"), code[at])
        val call = add.instructions()[at] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        assertEquals(list to 2, call.startRegister to call.registerCount, "noGames gets the games and the response")
        assertEquals(code[at - 1], code[at + 1], "noGames answers into the register of isEmpty()")
        assertTrue(code[at + 2].startsWith("if-eqz ${code[at + 1].substringAfter("move-result ")}"), "the answer is not asked: ${code[at + 2]}")
    }

    /**
     * The Patch settings row: the Settings page's list builder (found by its "Change Server" title,
     * as the patch does) adds a "Patch settings" row built with the same row class before its single
     * return, and the row click handler (the builder class's (I)V method) asks SettingsEntry.handles
     * first and returns when it answers true.
     */
    private fun assertPatchSettingsEntry(classes: List<ClassDef>) {
        val all = classes.flatMap { cls -> cls.methods.filter { it.implementation != null } }
        val builders = all.filter { method -> "Change Server" in method.strings() }
        assertEquals(1, builders.size, "Settings list builders")
        val build = builders.single().instructions()
        val titleAt = build.indexOfFirst { it.stringRef() == "Patch settings" }
        assertTrue(titleAt >= 0, "list builder: no Patch settings row")
        val returnAt = build.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        assertTrue(titleAt < returnAt, "list builder: the row is added before the return")
        // Each row's constructor is the first (String, int, int) <init> after its title string.
        fun constructorAfter(title: String): MethodReference {
            val at = build.indexOfFirst { it.stringRef() == title }
            assertTrue(at >= 0, "list builder: no $title row")
            return build.drop(at).firstNotNullOf { insn ->
                insn.methodRef()?.takeIf { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I", "I") }
            }
        }
        assertEquals(constructorAfter("Change Server").definingClass, constructorAfter("Patch settings").definingClass, "both rows use the same row class")
        assertTrue(build.any { it is WideLiteralInstruction && it.wideLiteral == 0x5EE7L }, "list builder: the row id 0x5EE7")

        val clicks = all.filter { method ->
            method.definingClass == builders.single().definingClass &&
                method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("I")
        }
        assertEquals(1, clicks.size, "Settings row click handlers")
        val click = clicks.single().instructions()
        val handlesAt = click.indexOfFirst { it.methodRef()?.definingClass == "Lapp/template/extension/scores365/SettingsEntry;" && it.methodRef()?.name == "handles" }
        assertTrue(handlesAt > 0, "click handler: no SettingsEntry.handles call")
        assertEquals(Opcode.MOVE_RESULT, click[handlesAt + 1].opcode, "handles result is read")
        assertTrue(click[handlesAt + 2].opcode == Opcode.IF_EQZ, "handles result is tested")
        assertEquals(Opcode.RETURN_VOID, click[handlesAt + 3].opcode, "a handled click returns")
    }

    /**
     * #264: DashboardTopBarBrandView.onAttachedToWindow passes the brand view (p0) to
     * PatchSettingsShortcut.addToTopBar right after super; the stock body follows unchanged.
     */
    private fun assertProfileShortcut(byType: Map<String, ClassDef>) {
        val shortcut = "Lapp/template/extension/scores365/PatchSettingsShortcut;"
        val brand = byType["Lcom/scores365/dashboard/topbar/DashboardTopBarBrandView;"] ?: error("DashboardTopBarBrandView not found")
        val attached = brand.methods.single { it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() }
        val insns = attached.instructions()
        val p0 = attached.implementation!!.registerCount - 1
        val superAt = insns.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER && it.methodRef()?.name == "onAttachedToWindow" }
        assertEquals(0, superAt, "onAttachedToWindow: super is no longer first")
        val hook = insns[superAt + 1]
        assertTrue(hook.opcode == Opcode.INVOKE_STATIC_RANGE && hook.methodRef()?.definingClass == shortcut && hook.methodRef()?.name == "addToTopBar" &&
            hook.methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/View;") &&
            (hook as RegisterRangeInstruction).startRegister == p0 && hook.registerCount == 1,
            "onAttachedToWindow does not call addToTopBar(p0) after super; got ${hook.opcode} ${hook.methodRef()}")
        assertEquals(1, insns.count { it.methodRef()?.definingClass == shortcut }, "addToTopBar is called once")
        // The stock body follows: the once-only flag read on p0.
        val next = insns[superAt + 2]
        assertTrue(next.opcode == Opcode.IGET_BOOLEAN && (next as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB == p0,
            "onAttachedToWindow: stock code moved; got ${next.opcode}")
        val strings = byType[shortcut]?.methods?.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } } ?: error("$shortcut not in the patched dex")
        assertTrue("iv_top_profile_avatar" in strings && "iv_app_logo" in strings, "addToTopBar does not look up the avatar and logo ids")
        assertTrue("Lapp/template/extension/hevalcontrols/ui/ProfileShortcut;" in byType, "ProfileShortcut is not in the patched dex")
    }

    /**
     * Spoiler-free mode: each hook calls its own SpoilerFree entry point, and each entry point asks
     * its own surface switch (isSurfaceOn with its SURFACE_* constant) before it looks at the marks.
     */
    private fun assertSpoilerFree(classes: List<ClassDef>, byType: Map<String, ClassDef>) {
        val extension = byType[SPOILER_FREE] ?: error("SpoilerFree is not in the patched dex")

        // The surface each extension entry point checks: the constant loaded into the argument of
        // its isSurfaceOn(int) calls.
        fun Method.surfaces(): Set<Int> {
            val insns = instructions()
            return insns.indices.filter { insns[it].isSpoilerCall("isSurfaceOn") }.map { at ->
                val register = (insns[at] as FiveRegisterInstruction).registerC
                val load = insns.subList(0, at).lastOrNull {
                    it is OneRegisterInstruction && it.registerA == register && it.opcode.setsRegister()
                }
                (load as? NarrowLiteralInstruction)?.narrowLiteral ?: error("$name: isSurfaceOn argument is not a constant")
            }.toSet()
        }
        val expectedSurfaces = mapOf(
            "blocksNotification" to setOf(0), "blocksInAppAlert" to setOf(0), "rowScoreText" to setOf(1),
            "afterRowBound" to setOf(3, 4), "afterScoreBox" to setOf(2, 3, 4), "statusText" to setOf(3),
        )
        for ((name, surfaces) in expectedSurfaces) {
            val method = extension.methods.single { it.name == name }
            assertEquals(surfaces, method.surfaces(), "SpoilerFree.$name surface checks")
        }

        val all = classes.flatMap { cls -> cls.methods.filter { it.implementation != null } }
        fun Method.hasString(prefix: String) = instructions().any { it.stringRef()?.startsWith(prefix) == true }

        // 1. The notification handler returns at entry when blocksNotification(p1) says so.
        val handler = all.single {
            it.params() == listOf("Lcom/scores365/entitys/GCMNotificationObj;", "Ljava/lang/Boolean;") &&
                it.hasString("IAA silencing push notification")
        }
        val h = handler.instructions()
        assertRangeCall(h[0], "blocksNotification", handler.p(1)..handler.p(1), "notification handler")
        assertEquals(
            listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), h.subList(1, 4).map { it.opcode },
            "notification handler: spoiler path",
        )
        assertEquals(4, h.branchTarget(2), "notification handler: an unmarked notification does not reach the stock code")

        // 1a. The banner of the app's own alerts returns at entry when the alert's match or competition is marked. The
        // two numbers are the fields the alert's own toString calls gameId and competitionId, in that order.
        val banner = all.single {
            it.returnType == "V" && it.params().let { p -> p.size == 2 && p[0] == "Landroid/content/Context;" } && "in_app_alerts_show" in it.strings()
        }
        val b = banner.instructions()
        assertEquals(
            listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET, Opcode.IGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID),
            b.take(7).map { it.opcode }, "in-app alert: spoiler path",
        )
        assertEquals(listOf(0, banner.p(2)), (b[0] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, "in-app alert: the alert's register")
        assertEquals(listOf(1, 0, 0, 0), b.subList(1, 3).flatMap { (it as TwoRegisterInstruction).let { r -> listOf(r.registerA, r.registerB) } }, "in-app alert: field registers")
        assertTrue(b[3].isSpoilerCall("blocksInAppAlert"), "in-app alert: ${b[3].methodRef()}")
        assertEquals(listOf(0, 1), b[3].args(), "in-app alert: (match, competition)")
        assertEquals(listOf(0, 0), b.subList(4, 6).map { (it as OneRegisterInstruction).registerA }, "in-app alert: answer register")
        assertEquals(7, b.branchTarget(5), "in-app alert: an unmarked match does not reach the stock code")
        assertEquals(1, all.sumOf { m -> m.instructions().count { it.isSpoilerCall("blocksInAppAlert") } }, "in-app alert hooks")
        val described = byType.getValue(banner.params()[1]).methods.single { it.name == "toString" }.instructions()
        assertTrue(described.any { it.stringRef() == "InAppAlertEvent(gameId=" } && described.any { it.stringRef() == ", competitionId=" }, "the alert's toString")
        val numbers = described.filter { it.opcode == Opcode.IGET }.take(2).map { it.fieldRef()!!.name }
        assertEquals(numbers, listOf(b[2], b[1]).map { it.fieldRef()!!.name }, "in-app alert: match and competition fields")

        // 2. and 3. Both toggles go into the bell's group right after the bell's addView: the match
        // page toolbar builder and the entity page header observer. The latter also hands over its page, whose field the
        // bell was just read from.
        fun assertToggleAfterBell(method: Method, bellArgs: Int, helper: String, label: String, withPage: Boolean = false) {
            val insns = method.instructions()
            val bell = insns.indices.single {
                insns[it].methodRef()?.let { r -> r.name == "addView" && r.parameterTypes.size == bellArgs } == true
            }
            val group = (insns[bell] as? FiveRegisterInstruction)?.registerC ?: (insns[bell] as RegisterRangeInstruction).startRegister
            if (withPage) {
                assertTrue(insns[bell + 1].opcode == Opcode.INVOKE_STATIC && insns[bell + 1].isSpoilerCall(helper), "$label: ${insns[bell + 1].methodRef()}")
                assertEquals(listOf(group, (insns[bell - 1] as TwoRegisterInstruction).registerB), insns[bell + 1].args(), "$label: (group, page)")
            } else {
                assertRangeCall(insns[bell + 1], helper, group..group, label)
            }
            assertEquals(1, insns.count { it.isSpoilerCall(helper) }, "$label: $helper calls")
        }
        val toolbar = byType.getValue(GATE_ACTIVITY).methods.single {
            it.returnType == "V" && it.params() == listOf("Landroid/view/ViewGroup;") && it.hasString("Error adding notification bell")
        }
        assertToggleAfterBell(toolbar, 2, "addMatchToggle", "match toolbar")
        val header = all.single {
            it.name == "onChanged" && it.hasString("SingleEntityMainPage") && it.hasString("Error adding notification bell")
        }
        assertToggleAfterBell(header, 3, "addCompetitionToggle", "entity header", withPage = true)

        // The name of a marked competition comes from the page's own getter of what it shows.
        val entity = extension.methods.single { it.name == "pageEntity" }.instructions()
        assertEquals(
            listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), entity.take(4).map { it.opcode },
            "pageEntity body",
        )
        val getter = entity[1].methodRef()!!
        assertEquals("Lcom/scores365/entitys/BaseObj;", getter.returnType, "pageEntity getter")
        val headerCode = header.instructions()
        val hook = headerCode.indexOfFirst { it.isSpoilerCall("addCompetitionToggle") }
        assertEquals(headerCode[hook - 2].fieldRef()!!.definingClass, getter.definingClass, "pageEntity asks another page")

        // The toggle knows a competition page by the number the app puts in the intent: LEAGUE of its page enum, 1 in
        // 15.0.4 (eDashboardEntityType, where 1 is a sport, is another enum).
        val stub = extension.methods.single { it.name == "competitionType" }.instructions()
        assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.IGET, Opcode.RETURN), stub.take(3).map { it.opcode }, "competitionType body")
        assertEquals(1, stub.take(3).map { (it as OneRegisterInstruction).registerA }.toSet().size, "competitionType registers")
        val pages = byType.getValue(stub[0].fieldRef()!!.definingClass)
        assertEquals("Ljava/lang/Enum;", pages.superclass, "competitionType does not read an enum")
        val made = pages.methods.single { it.name == "<clinit>" }.instructions()
        val league = made.indexOfFirst { it.opcode == Opcode.SPUT_OBJECT && it.fieldRef()?.name == stub[0].fieldRef()!!.name }
        assertEquals("LEAGUE", made.take(league).mapNotNull { it.stringRef() }.last(), "competitionType page")
        val init = made.take(league).last { it.methodRef()?.name == "<init>" }
        assertEquals(listOf("Ljava/lang/String;", "I", "I", "I"), init.methodRef()!!.parameterTypes.map(CharSequence::toString), "the page enum's constructor")
        val number = made.take(league).last { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == init.args()[3] }
        assertEquals(1, (number as NarrowLiteralInstruction).narrowLiteral, "the number of a competition page")
        val open = byType.getValue("Lcom/scores365/dashboard/singleEntity/SingleEntityDashboardActivity;").methods.single { it.strings().contains("entitytype") }
        val value = stub[1].fieldRef()!!
        assertTrue(open.instructions().any { it.opcode == Opcode.IGET && it.fieldRef()?.let { ref -> ref.definingClass == value.definingClass && ref.name == value.name } == true }, "the page does not write ${value.name}")

        // 4. Row score formatter: kickoff time at entry for a marked match.
        val formatter = all.single {
            it.returnType == "Ljava/lang/String;" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.params() == listOf(GAME_OBJ, "Z", "Lcom/scores365/entitys/extensions/AbnormalGameStatusTexts;")
        }
        val f = formatter.instructions()
        assertRangeCall(f[0], "rowScoreText", formatter.p(0)..formatter.p(0), "row formatter")
        assertEquals(
            listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.RETURN_OBJECT), f.subList(1, 4).map { it.opcode },
            "row formatter: spoiler path",
        )
        assertEquals(4, f.branchTarget(2), "row formatter: an unmarked match does not reach the stock code")

        // 5. Row binder: afterRowBound(binding, item, game) before every return.
        val binder = all.single { m ->
            m.returnType == "V" && m.params().let { it.size >= 4 && it[1] == ROW_BINDING && it[3] == GAME_OBJ } &&
                m.instructions().any { it.methodRef()?.let { r -> r.definingClass == formatter.definingClass && r.name == formatter.name } == true }
        }
        assertHookBeforeEveryReturn(binder, "afterRowBound", binder.p(1)..binder.p(3), "row binder")

        // 6. The score box of cards and pop-ups: ScoreBoxView's binder hands (this, game) to beforeScoreBox at entry
        // (it reuses its parameter registers later), and calls afterScoreBox() before every return.
        val scoreBox = byType.getValue("Lcom/scores365/Design/components/view/ScoreBoxView;").methods.single {
            it.returnType == "V" && it.params() == listOf(GAME_OBJ)
        }
        val s = scoreBox.instructions()
        assertRangeCall(s[0], "beforeScoreBox", scoreBox.p(0)..scoreBox.p(1), "score box")
        val boxReturns = s.indices.filter { s[it].opcode == Opcode.RETURN_VOID }
        assertTrue(boxReturns.isNotEmpty(), "score box: no return-void")
        for (index in boxReturns) {
            assertTrue(
                s[index - 1].opcode == Opcode.INVOKE_STATIC && s[index - 1].isSpoilerCall("afterScoreBox"),
                "score box: return at $index is not preceded by SpoilerFree.afterScoreBox(); got ${s[index - 1].opcode}",
            )
        }
        assertEquals(boxReturns.size, s.count { it.isSpoilerCall("afterScoreBox") }, "score box: afterScoreBox calls")
    }

    /** The method of [classes] with the same owner, name and signature as [method]. */
    private fun sameIn(classes: List<ClassDef>, method: Method): Method = classes.single { it.type == method.definingClass }.methods.single {
        it.name == method.name && it.params() == method.params() && it.returnType == method.returnType
    }

    /** [method] starts with `if (<call>(<registers>)) <answer>`, then its stock code. */
    private fun assertAnswersFirst(
        stock: List<ClassDef>, method: Method, call: String, registers: IntRange, answer: List<Opcode>, result: Opcode = Opcode.MOVE_RESULT,
    ) {
        val label = "${method.definingClass}->${method.name}"
        val code = method.instructions()
        val ref = code[0].methodRef()
        assertEquals(call, "${ref?.definingClass}->${ref?.name}", "$label: first call")
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[0].opcode, "$label: first call")
        assertEquals(registers.toList(), code[0].args(), "$label: arguments of $call")
        assertEquals(result, code[1].opcode, "$label: kind of answer")
        val asked = (code[1] as OneRegisterInstruction).registerA
        assertTrue(asked < method.p(0), "$label: the answer overwrites a parameter")
        assertTrue(code[2].opcode == Opcode.IF_EQZ && (code[2] as OneRegisterInstruction).registerA == asked, "$label: the answer is not asked")
        val end = 3 + answer.size
        assertEquals(answer, code.subList(3, end).map { it.opcode }, "$label: hidden answer")
        assertEquals(end, code.branchTarget(2), "$label: any other match does not run the stock code")
        assertStockRemainder(sameIn(stock, method), method, (0 until end).toList(), label)
    }

    /** Spoiler-free mode outside lists and header: match page cards, every other score read, standings. */
    private fun assertSpoilerScreens(classes: List<ClassDef>, stock: List<ClassDef>) {
        val byType = classes.associateBy { it.type }
        val all = classes.flatMap { cls -> cls.methods.filter { it.implementation != null } }
        val game = byType.getValue(GAME_OBJ)

        // 1. The switches these hooks ask, and the registered features.
        fun surfaceOf(type: String, name: String): Int {
            val code = byType.getValue(type).methods.single { it.name == name && it.params().firstOrNull() == "Ljava/lang/Object;" }.instructions()
            val at = code.indices.single { code[it].isSpoilerCall("isSurfaceOn") }
            val load = code.take(at).last { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == code[at].args().single() }
            return (load as NarrowLiteralInstruction).narrowLiteral
        }
        assertEquals(2, surfaceOf(SPOILER_TABS, "hides"), "SpoilerTabs.hides surface")
        assertEquals(6, surfaceOf(SPOILER_TABLES, "rows"), "SpoilerTables.rows surface")
        for (hook in listOf("teamFouls", "hockeyStrength", "headerStatistics")) {
            val code = byType.getValue(SPOILER_SCORES).methods.single { it.name == hook }.instructions()
            val asks = code.indices.single { code[it].methodRef()?.name == "hides" }
            val surface = code.take(asks).last { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == code[asks].args()[0] }
            assertEquals(2, (surface as NarrowLiteralInstruction).narrowLiteral, "SpoilerScores.$hook surface")
        }
        val registry = registryOf(classes)
        for (feature in SPOILER_FEATURES) assertTrue(feature.id in registry, "${feature.id} is not registered")
        assertEquals(listOf("scores365.spoiler_keep_final"), SPOILER_FEATURES.filter { !it.kind.isList && !it.default }.map { it.id }, "switches that start off")
        val ids = byType.getValue(SPOILER_FREE).methods.flatMap { it.strings() }.toSet()
        for (feature in SPOILER_FEATURES) assertTrue(feature.id in ids, "SpoilerFree does not know ${feature.id}")

        // 2. The page's update compares the signature, which has the hidden state added.
        val signature = game.method("availabilitySignature", emptyList())
        val sig = signature.instructions()
        val end = sig.indices.single { sig[it].opcode == Opcode.RETURN }
        val hash = (sig[end] as OneRegisterInstruction).registerA
        assertEquals("$SPOILER_TABS->signature", sig[end - 3].methodRef()?.let { "${it.definingClass}->${it.name}" }, "signature hook")
        assertEquals(listOf(signature.p(0)), sig[end - 3].args(), "signature hook argument")
        val extra = (sig[end - 2] as OneRegisterInstruction).registerA
        assertTrue(sig[end - 2].opcode == Opcode.MOVE_RESULT && extra != hash && extra < signature.p(0), "the hidden state overwrites v$extra")
        assertEquals(Opcode.ADD_INT_2ADDR, sig[end - 1].opcode, "the hidden state is not added")
        assertEquals(hash to extra, (sig[end - 1] as TwoRegisterInstruction).let { it.registerA to it.registerB }, "the hidden state is not added to the hash")
        assertStockRemainder(sameIn(stock, signature), signature, listOf(end - 3, end - 2, end - 1), "availabilitySignature")
        val update = byType.getValue(GATE_ACTIVITY).methods.single { m -> m.implementation != null && m.strings().any { it.startsWith("updating UI for game, startingTab=") } }
        assertTrue(update.instructions().any { it.methodRef()?.name == "availabilitySignature" }, "the page update does not compare the signature")
        val refresh = byType.getValue(SPOILER_TABS).methods.single { it.name == "refreshPage" }
        val run = refresh.instructions()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), run.take(4).map { it.opcode }, "refreshPage body")
        assertEquals("$GATE_ACTIVITY->${update.name}", run[2].methodRef()!!.let { "${it.definingClass}->${it.name}" }, "refreshPage does not run the page update")
        assertEquals(listOf(refresh.p(0), refresh.p(1)), run[2].args(), "refreshPage arguments")

        // 3. The live tracker and the news, league position and player cards.
        val tracker = game.method("shouldShowLiveMatchTracker", emptyList())
        assertAnswersFirst(stock, tracker, "$SPOILER_TABS->hides", tracker.p(0)..tracker.p(0), listOf(Opcode.CONST_4, Opcode.RETURN))
        assertEquals(0, (tracker.instructions()[3] as NarrowLiteralInstruction).narrowLiteral, "a hidden match shows the tracker")
        for (text in listOf("GCDETAILS_RECAP", "GAME_CENTER_STANDING_POSITION")) {
            val cards = all.single { text in it.strings() }
            val at = cards.p(cards.params().indexOf(GAME_OBJ) + 1)
            assertAnswersFirst(stock, cards, "$SPOILER_TABS->hides", at..at, listOf(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT))
        }
        val players = all.single { m -> m.definingClass != GAME_OBJ && m.instructions().any { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == "getExpectedGoalies" } == true } }
        assertEquals(listOf(GAME_OBJ, GATE_ACTIVITY), players.params().let { listOf(it.first(), it.last()) }, "player cards")
        assertAnswersFirst(stock, players, "$SPOILER_TABS->hides", players.p(1)..players.p(1), listOf(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT))

        // 4. Details: the match state goes through detailsNotStarted(state, game) before the branch on it.
        val details = all.single { "Error creating live game details list" in it.strings() }
        val d = details.instructions()
        val asked = d.indexOfFirst { it.methodRef()?.name == "getIsNotStarted" }
        val state = (d[asked + 1] as OneRegisterInstruction).registerA
        val shown = (d.take(asked).last { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.type == GAME_OBJ } as TwoRegisterInstruction).registerA
        assertEquals("$SPOILER_TABS->detailsNotStarted", d[asked + 2].methodRef()?.let { "${it.definingClass}->${it.name}" }, "Details state hook")
        assertEquals(listOf(state, shown), d[asked + 2].args(), "detailsNotStarted(state, game) registers")
        for ((at, opcode) in listOf(asked + 3 to Opcode.MOVE_RESULT, asked + 4 to Opcode.IF_EQZ)) {
            assertEquals(opcode to state, d[at].opcode to (d[at] as OneRegisterInstruction).registerA, "Details state at $at")
        }
        assertEquals(sameIn(stock, details).instructions().opcodesWithoutPadding().size + 2, d.opcodesWithoutPadding().size, "Details builder size")
        // The cards of a match that has not started come from the one place asked above.
        assertTrue(d.any { it.callee() == "${players.definingClass}->${players.name}(${players.params().joinToString("")})${players.returnType}" }, "Details does not make the player cards")

        // 5. The bridges, and every score read outside GameObj going through them.
        val insights = insightsRead(game.methods.single { it.name == "getWinningProbabilityInsights" }.returnType)
        val scoreReads = SCORE_READS + foulsRead(game.methods.single { it.name == "getTeamFoulsObj" }.returnType)
        for (read in scoreReads + insights + HEADER_STATISTICS) {
            val bridge = game.methods.single { it.name == read.bridge }
            assertTrue(AccessFlags.STATIC.isSet(bridge.accessFlags) && AccessFlags.PUBLIC.isSet(bridge.accessFlags), "${read.bridge} is not public static")
            val b = bridge.instructions()
            assertEquals(read.getter to (0..read.parameters.length).map { bridge.p(it) }, b[0].methodRef()?.name to b[0].args(), "${read.bridge} getter")
            val value = (b[1] as OneRegisterInstruction).registerA
            assertTrue(value < bridge.p(0), "${read.bridge} overwrites the game")
            assertEquals("${read.owner}->${read.hook}", b[2].methodRef()?.let { "${it.definingClass}->${it.name}" }, "${read.bridge} hook")
            assertEquals(listOf(bridge.p(0), value), b[2].args(), "${read.bridge} hook arguments")
            assertTrue(byType.getValue(read.owner).methods.any {
                it.name == read.hook && it.params() == listOf("Ljava/lang/Object;", read.erased) && it.returnType == read.erased
            }, "${read.owner} has no ${read.hook}(Object, ${read.erased})")
            if (read.returns != read.erased) assertEquals(read.returns, ((b[4] as ReferenceInstruction).reference as TypeReference).type, "${read.bridge} cast")
        }
        val scoreBox = "Lcom/scores365/Design/components/view/ScoreBoxView;"
        fun isRowFormatter(m: Method) = m.returnType == "Ljava/lang/String;" && m.params() == listOf(GAME_OBJ, "Z", "Lcom/scores365/entitys/extensions/AbnormalGameStatusTexts;")
        fun readsOf(m: Method, name: (ScoreRead) -> String) = m.instructions().withIndex().mapNotNull { (index, insn) ->
            scoreReads.find { read -> insn.methodRef()?.let { it.definingClass == GAME_OBJ && it.name == name(read) } == true }?.let { index to it }
        }
        var redirected = 0
        for (cls in stock) {
            if (cls.type == GAME_OBJ) continue
            for (before in cls.methods) {
                if (before.implementation == null) continue
                val reads = readsOf(before) { it.getter }
                if (reads.isEmpty()) continue
                val after = sameIn(classes, before)
                val label = "${cls.type}->${before.name}"
                if (cls.type == scoreBox || isRowFormatter(before)) {
                    assertEquals(reads.map { it.second }, readsOf(after) { it.getter }.map { it.second }, "$label keeps the real score")
                    continue
                }
                assertEquals(emptyList<Any>(), readsOf(after) { it.getter }, "$label still reads a score")
                val sent = readsOf(after) { it.bridge }
                assertEquals(reads.map { it.second }, sent.map { it.second }, "$label bridges")
                val old = before.instructions()
                val new = after.instructions()
                for ((from, to) in reads.zip(sent)) {
                    assertEquals(old[from.first].args(), new[to.first].args(), "$label: registers of ${from.second.getter}")
                    val range = old[from.first].opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    assertEquals(if (range) Opcode.INVOKE_STATIC_RANGE else Opcode.INVOKE_STATIC, new[to.first].opcode, "$label: ${to.second.bridge}")
                    redirected++
                }
            }
        }
        assertTrue(redirected > 100, "only $redirected score reads were redirected")
        assertNothingElseReadsAScore(classes, stock)
        assertHeader(classes, stock)

        // 6. The three texts of a missing score.
        val text = byType.getValue("Lcom/scores365/entitys/extensions/GameExtensionsKt;").methods.single {
            it.returnType == "Ljava/lang/String;" && it.params() == listOf(GAME_OBJ, "Z")
        }
        val t = text.instructions()
        assertEquals("$SPOILER_SCORES->text", t[0].methodRef()?.let { "${it.definingClass}->${it.name}" }, "score text hook")
        assertEquals(listOf(text.p(0)), t[0].args(), "score text argument")
        assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.RETURN_OBJECT), t.subList(1, 4).map { it.opcode }, "score text")
        assertEquals(4, t.branchTarget(2), "score text: any other match does not run the stock code")
        val pairRef = t.mapNotNull { it.methodRef() }.first { it.parameterTypes.map(CharSequence::toString) == listOf("I", "I", "Ljava/lang/String;") }
        val pair = byType.getValue(pairRef.definingClass).methods.single { it.name == pairRef.name && it.params() == listOf("I", "I", "Ljava/lang/String;") }
        assertAnswersFirst(stock, pair, "$SPOILER_SCORES->bothHidden", pair.p(0)..pair.p(1), listOf(Opcode.RETURN_OBJECT))
        assertEquals(pair.p(2), (pair.instructions()[3] as OneRegisterInstruction).registerA, "the hidden pair is not its separator")
        val stringScore = byType.getValue("Lcom/scores365/entitys/ScoreObj;").method("getStringScore", emptyList())
        assertAnswersFirst(stock, stringScore, "$SPOILER_SCORES->isHidden", stringScore.p(0)..stringScore.p(0), listOf(Opcode.CONST_STRING, Opcode.RETURN_OBJECT))
        assertEquals("", stringScore.instructions()[3].stringRef(), "the text of a hidden score")

        // 7. Standings: the one getter of a table's rows reads them through SpoilerTables.rows(table, rows).
        val table = byType.getValue("Lcom/scores365/entitys/TableObj;")
        val getter = table.method("getCompetitionTable", emptyList())
        val rows = table.methods.single { it.name == TABLE_ROWS_BRIDGE }
        val g = getter.instructions()
        assertEquals(TABLE_ROWS_BRIDGE to listOf(getter.p(0)), g[0].methodRef()?.name to g[0].args(), "getCompetitionTable reads its rows")
        val stockGetter = sameIn(stock, getter).instructions()
        assertEquals(Opcode.MOVE_RESULT_OBJECT to (stockGetter[0] as OneRegisterInstruction).registerA, g[1].opcode to (g[1] as OneRegisterInstruction).registerA, "the rows' register")
        assertEquals(stockGetter.drop(1).map { it.opcode }, g.drop(2).map { it.opcode }, "getCompetitionTable: the stock code changed")
        val w = rows.instructions()
        assertEquals(listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), w.map { it.opcode }, "rows bridge")
        assertEquals(stockGetter[0].fieldRef()!!.name, w[0].fieldRef()!!.name, "rows bridge field")
        assertEquals("$SPOILER_TABLES->rows", w[1].methodRef()!!.let { "${it.definingClass}->${it.name}" }, "rows bridge call")
        assertEquals(listOf(rows.p(0), (w[0] as OneRegisterInstruction).registerA), w[1].args(), "rows(table, rows) registers")

        // The page of a table with groups asks the real rows which groups there are, and nothing else does.
        val groupRows = table.methods.single { it.name == TABLE_GROUPS_BRIDGE }
        assertEquals(listOf(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT), groupRows.instructions().map { it.opcode }, "group rows bridge")
        assertEquals(stockGetter[0].fieldRef()!!.name, groupRows.instructions()[0].fieldRef()!!.name, "group rows bridge field")
        val groups = all.single { m -> m.strings().any { it.startsWith("creating groups page items, competition=") } }
        val stockGroups = sameIn(stock, groups).instructions()
        val at = stockGroups.indices.single { stockGroups[it].methodRef()?.name == "getCompetitionTable" }
        assertEquals("${table.type}->$TABLE_GROUPS_BRIDGE(${table.type})Ljava/util/List;", groups.instructions()[at].callee(), "standings groups")
        assertEquals(stockGroups[at].args(), groups.instructions()[at].args(), "standings groups: the table")
        assertEquals(stockGroups.size, groups.instructions().size, "standings groups: size")
        assertEquals(1, all.sumOf { m -> m.instructions().count { it.methodRef()?.name == TABLE_GROUPS_BRIDGE } }, "readers of the real rows")
        val card = stockGroups.mapNotNull { it.methodRef() }.single { ref ->
            ref.definingClass == groups.definingClass && all.any { m -> m.definingClass == ref.definingClass && m.name == ref.name && m.strings().any { it.startsWith("creating inner table items") } }
        }
        val inner = all.single { m -> m.definingClass == card.definingClass && m.name == card.name && m.params() == card.parameterTypes.map(CharSequence::toString) }
        assertTrue(inner.instructions().any { it.methodRef()?.name == "getCompetitionTable" }, "the rows of a group are not asked")
    }

    /** The match page header: its status and clock, and what it draws next to the score. */
    private fun assertHeader(classes: List<ClassDef>, stock: List<ClassDef>) {
        val all = classes.flatMap { cls -> cls.methods.filter { it.implementation != null } }
        fun Method.calls(owner: String, name: String) = instructions().any { insn -> insn.methodRef()?.let { it.definingClass == owner && it.name == name } == true }

        // 1. The app's status texts: a blank first, on the game. No other class turns the game time into a text.
        val extensions = "Lcom/scores365/entitys/extensions/GameExtensionsKt;"
        val texts = all.filter { it.definingClass == extensions && it.returnType == "Ljava/lang/CharSequence;" && it.params() == listOf(GAME_OBJ) }
        assertEquals(2, texts.size, "status texts")
        assertEquals(1, texts.count { it.calls(GAME_OBJ, "getGameTimeToDisplay") }, "the status text")
        for (text in texts) {
            assertAnswersFirst(stock, text, "$SPOILER_FREE->statusText", text.p(0)..text.p(0), listOf(Opcode.RETURN_OBJECT), Opcode.MOVE_RESULT_OBJECT)
            assertEquals((text.instructions()[1] as OneRegisterInstruction).registerA, (text.instructions()[3] as OneRegisterInstruction).registerA, "${text.name}: the blank")
        }
        assertEquals(texts.filter { it.calls(GAME_OBJ, "getGameTimeToDisplay") }, all.filter { it.definingClass != GAME_OBJ && it.calls(GAME_OBJ, "getGameTimeToDisplay") }, "readers of the shown time")

        // 2. The two clocks: (game, text view) in this order, whatever the order of the method's own parameters.
        val textView = "Landroid/widget/TextView;"
        val headerClock = all.single { it.definingClass != GAME_OBJ && it.calls(GAME_OBJ, "getPreciseGameTimeAt") }
        assertEquals(listOf(textView, GAME_OBJ), headerClock.params(), "the header's clock")
        val rowClock = all.single { AccessFlags.STATIC.isSet(it.accessFlags) && it.params() == listOf(GAME_OBJ, "Lcom/scores365/entitys/StatusObj;", textView) && it.calls("Lcom/scores365/entitys/StatusObj;", "getHasGameTime") }
        for ((clock, passed) in listOf(headerClock to listOf(headerClock.p(2), headerClock.p(1)), rowClock to listOf(rowClock.p(0), rowClock.p(2)))) {
            val label = "${clock.definingClass}->${clock.name}"
            val code = clock.instructions()
            assertEquals("$SPOILER_FREE->blanksClock(Ljava/lang/Object;$textView)Z", code[0].callee(), "$label hook")
            assertEquals(passed, code[0].args(), "$label: (game, clock)")
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), code.subList(1, 4).map { it.opcode }, "$label: hidden answer")
            assertEquals(1, code.subList(1, 3).map { (it as OneRegisterInstruction).registerA }.toSet().size, "$label: the answer is not asked")
            assertTrue((code[1] as OneRegisterInstruction).registerA < clock.p(0), "$label: the answer overwrites a parameter")
            assertEquals(4, code.branchTarget(2), "$label: any other match does not run the stock code")
            assertStockRemainder(sameIn(stock, clock), clock, (0..3).toList(), label)
        }

        // 2b. The row with set scores writes the status name itself: the one reader that asks for the hidden one.
        val setRow = all.single { m -> m.definingClass != GAME_OBJ && m.instructions().any { it.callee() == SET_ROW_STATUS.bridgeSmali } }
        assertEquals(listOf(GAME_OBJ, "Lcom/scores365/entitys/CompetitionObj;"), setRow.params().take(2), "the row with set scores")
        assertTrue(!setRow.calls(GAME_OBJ, "getGameStatusName"), "the row with set scores still reads the real status")
        val setCode = setRow.instructions()
        val asked = setCode.indexOfFirst { it.callee() == SET_ROW_STATUS.bridgeSmali }
        val status = (setCode[asked + 1] as OneRegisterInstruction).registerA
        val shown = setCode.subList(asked, asked + 5).single { it.methodRef()?.name == "setText" }
        assertEquals(status, shown.args()[1], "the row with set scores does not show the asked status")
        val stockCall = sameIn(stock, setRow).instructions().single { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == "getGameStatusName" } == true }
        assertEquals(stockCall.args(), setCode[asked].args(), "the row with set scores asks about another match")
        val statusBridge = classes.single { it.type == GAME_OBJ }.methods.single { it.name == SET_ROW_STATUS.bridge }.instructions()
        assertEquals("$SPOILER_SCORES->statusName(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;", statusBridge.single { it.opcode == Opcode.INVOKE_STATIC }.callee())

        // 3. Fouls, power play, shots, bases and who has the ball: written out here, so a getter missing from the
        //    patch's list is noticed. The statistics stay real everywhere but in the header.
        val outside = all.filter { it.definingClass != GAME_OBJ }
        for (getter in listOf("getTeamFoulsObj", "getHockeyStrength", "getBaseballStatusObj", "getPossession")) {
            assertEquals(emptyList<String>(), outside.filter { it.calls(GAME_OBJ, getter) }.map { "${it.definingClass}->${it.name}" }, "still read $getter")
        }
        val header = outside.single { it.calls(GAME_OBJ, "morpheHockeyStrength") }
        assertEquals(headerClock.definingClass, header.definingClass, "the header")
        for (bridge in listOf("morpheTeamFouls", "morphePossession", HEADER_STATISTICS.bridge)) assertTrue(header.calls(GAME_OBJ, bridge), "the header does not ask $bridge")
        val old = sameIn(stock, header).instructions().filter { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == "getStatistics" } == true }
        val new = header.instructions().filter { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == HEADER_STATISTICS.bridge } == true }
        assertTrue(old.isNotEmpty() && !header.calls(GAME_OBJ, "getStatistics"), "the header still reads the statistics")
        assertEquals(old.map { it.args() }, new.map { it.args() }, "the header's statistics: registers")
        assertEquals(listOf(header.name), outside.filter { it.calls(GAME_OBJ, HEADER_STATISTICS.bridge) }.map { it.name }, "readers of the header's statistics")
        assertTrue(outside.any { it.calls(GAME_OBJ, "getStatistics") }, "the statistics of other screens changed")
    }

    /**
     * What the patch's own list of getters would not notice when it is incomplete: these names are written out here,
     * and nothing outside GameObj may call them any more (the header's score box and the row formatter have hooks of
     * their own). Also the two lists read from the field, the numbers written into a text and the video cards.
     */
    private fun assertNothingElseReadsAScore(classes: List<ClassDef>, stock: List<ClassDef>) {
        val models = setOf(GAME_OBJ, "Lcom/scores365/entitys/ScoreObj;")
        fun methodsOf(all: List<ClassDef>) = all.filter { it.type != GAME_OBJ }.flatMap { cls ->
            cls.methods.filter { m -> m.implementation != null && m.instructions().any { it.methodRef()?.definingClass in models || it.fieldRef()?.definingClass in models } }
        }
        fun Method.label() = "$definingClass->$name"
        val after = methodsOf(classes)
        val before = methodsOf(stock)

        // 1. Getters. The red card count is what a row falls back to when the events name no red card.
        val getters = listOf(
            "getScores", "getAggregatedScore", "getSingleScore", "getSingleStringScore", "getWinner", "getToQualify", "getWinDescription",
            "getMajorEvents", "getRedCardsCount", "getLatestNotification", "getActiveVarEvents", "tournamentPenaltyScore", "getGameSummaryPopupUrl",
        )
        val ownHook = setOf("Lcom/scores365/Design/components/view/ScoreBoxView;")
        for (getter in getters) {
            fun readers(methods: List<Method>) = methods.filter { m -> m.instructions().any { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == getter } == true } }
                .filterNot { it.definingClass in ownHook || it.params().lastOrNull() == "Lcom/scores365/entitys/extensions/AbnormalGameStatusTexts;" }.map { it.label() }
            assertTrue(readers(before).isNotEmpty(), "stock: nothing reads $getter")
            assertEquals(emptyList<String>(), readers(after), "still read $getter")
        }

        // 2. Fields: the list goes through SpoilerScores, with its game, before anything else can use it.
        for ((field, hook) in SCORE_FIELDS) {
            fun reads(m: Method) = m.instructions().withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.IGET_OBJECT && insn.fieldRef()?.let { it.definingClass == GAME_OBJ && it.name == field } == true
            }.map { it.index }
            assertTrue(before.sumOf { reads(it).size } > 0, "stock: nothing reads $field")
            assertEquals(before.sumOf { reads(it).size }, after.sumOf { reads(it).size }, "reads of $field")
            for (method in after) {
                val code = method.instructions()
                val indexes = reads(method)
                // The stories button: a later read only runs when the first one, which is asked, answered a list.
                for (index in if (field in ASKED_ONCE) indexes.drop(1) else emptyList()) {
                    assertTrue(code[index + 1].callee()?.startsWith(SPOILER_SCORES) != true, "${method.label()}: $field is asked again at $index")
                }
                for (index in if (field in ASKED_ONCE) indexes.take(1) else indexes) {
                    val read = code[index] as TwoRegisterInstruction
                    val label = "${method.label()}: $field at $index"
                    assertEquals("$SPOILER_SCORES->$hook(Ljava/lang/Object;Ljava/util/ArrayList;)Ljava/util/ArrayList;", code[index + 1].callee(), label)
                    assertEquals(listOf(read.registerB, read.registerA), code[index + 1].args(), "$label: (game, list)")
                    assertEquals(Opcode.MOVE_RESULT_OBJECT to read.registerA, code[index + 2].opcode to (code[index + 2] as OneRegisterInstruction).registerA, "$label: answer")
                }
            }
        }

        // 3. Numbers: no answer of getScore() goes into a text any more except through SpoilerScores, same registers.
        val written = before.associateWith { scoreTexts(it.instructions()) }.filterValues { it.isNotEmpty() }
        for (known in listOf("TipsterDoubleTipItem", "TipsterGameItem")) {
            assertTrue(written.keys.any { it.definingClass.endsWith("/$known;") }, "stock: $known writes no score, so the search is broken")
        }
        // 15 methods and 40 calls in 15.0.4, counted by a second search that also follows switch cases.
        assertTrue(written.size >= 15 && written.values.sumOf { it.size } >= 40, "stock: only ${written.size} methods write a score into a text: ${written.keys.map { it.label() }}")
        assertEquals(emptyList<String>(), after.filter { scoreTexts(it.instructions()).isNotEmpty() }.map { it.label() }, "still write -1 into a text")
        for ((method, texts) in written) {
            val now = sameIn(classes, method).instructions()
            val masked = now.filter { insn -> texts.values.any { it.masked == insn.callee() } }
            assertEquals(texts.values.map { it.masked }, masked.map { it.callee() }, "${method.label()}: masked texts")
            assertEquals(texts.keys.map { method.instructions()[it].args() }, masked.map { it.args() }, "${method.label()}: registers")
        }
        val helpers = classes.single { it.type == SPOILER_SCORES }.methods.map { m -> "${m.definingClass}->${m.name}(${m.params().joinToString("")})${m.returnType}" }.toSet()
        for (callee in written.values.flatMap { it.values }.map { it.masked } + ADD_VIDEO) assertTrue(callee in helpers, "$callee does not exist")

        // 4. Video highlight cards: every place that makes one hands (list, card) to addVideo instead of ArrayList.add.
        val card = before.single { m -> listOf("getVideos", "getScores").all { name -> m.instructions().any { it.methodRef()?.let { ref -> ref.definingClass == GAME_OBJ && ref.name == name } == true } } }.definingClass
        fun Instruction.makesCard() = methodRef()?.let { it.definingClass == card && it.name == "<init>" } == true
        val makers = before.filter { m -> m.definingClass != card && m.instructions().any { it.makesCard() } }
        assertTrue(makers.isNotEmpty(), "stock: nothing makes a video card")
        for (method in makers) {
            val old = method.instructions()
            val new = sameIn(classes, method).instructions()
            assertEquals(old.count { it.makesCard() }, new.count { it.callee() == ADD_VIDEO }, "${method.label()}: video cards")
            fun List<Instruction>.adds(callee: String) = indices.filter { this[it].makesCard() }.map { made ->
                val row = this[made].args().first()
                drop(made + 1).first { it.callee() == callee && it.args()[1] == row }.args()
            }
            assertEquals(old.adds("Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"), new.adds(ADD_VIDEO), "${method.label()}: (list, card) registers")
        }
    }

    private fun Instruction.isSpoilerCall(name: String) = methodRef()?.let { it.definingClass == SPOILER_FREE && it.name == name } == true

    private fun assertRangeCall(insn: Instruction, name: String, registers: IntRange, label: String) {
        assertTrue(
            insn.opcode == Opcode.INVOKE_STATIC_RANGE && insn.isSpoilerCall(name),
            "$label: expected invoke-static/range SpoilerFree.$name, got ${insn.opcode} ${insn.methodRef()}",
        )
        val range = insn as RegisterRangeInstruction
        assertEquals(registers, range.startRegister until range.startRegister + range.registerCount, "$label: $name arguments")
    }

    private fun assertHookBeforeEveryReturn(method: Method, name: String, registers: IntRange, label: String) {
        val insns = method.instructions()
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        assertTrue(returns.isNotEmpty(), "$label: no return-void")
        for (index in returns) assertRangeCall(insns[index - 1], name, registers, "$label (return at $index)")
        assertEquals(returns.size, insns.count { it.isSpoilerCall(name) }, "$label: $name calls")
    }

    /** The real register index of parameter p[index]. */
    private fun Method.p(index: Int): Int {
        val ins = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
            parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }.sum()
        return implementation!!.registerCount - ins + index
    }

    /** The instruction index the offset instruction at [index] jumps to. */
    private fun List<Instruction>.branchTarget(index: Int): Int {
        val offsets = runningFold(0) { address, insn -> address + insn.codeUnits }
        return offsets.indexOf(offsets[index] + (this[index] as OffsetInstruction).codeOffset)
    }

    /** The 14.9.8 ad stack is app-layer: the entitlement gates, plus every activity's own gate. */
    private fun assertDisableAds(classes: List<ClassDef>) {
        val owner = classes.firstOrNull { cls -> cls.methods.any { it.isEntitlementGate() } }
            ?: error("no class with a ()Z gate logging \"$ADS_REMOVED\"")
        val removed = owner.methods.singleOrNull { it.isEntitlementGate() }
            ?: error("expected exactly one \"$ADS_REMOVED\" gate in ${owner.type}")
        assertForcedBoolean(removed, expected = true, label = "${owner.type}.${removed.name}()")

        val sibling = owner.methods.singleOrNull { method ->
            method !== removed &&
                method.returnType == "Z" && method.parameterTypes.isEmpty() && method.implementation != null &&
                !method.strings().contains(ADS_REMOVED) &&
                PURCHASE_FLAG in method.strings() && method.strings().any { it in FORCE_SHOW_ADS }
        } ?: error("no sibling gate reading $FORCE_SHOW_ADS + $PURCHASE_FLAG in ${owner.type}")
        assertForcedBoolean(sibling, expected = true, label = "${owner.type}.${sibling.name}()")

        // Every concrete app ad gate returns false, including the readable base activities.
        val gates = classes.flatMap { cls ->
            cls.methods.filter {
                it.name in setOf("showAdsForContext", "isBannerNeedToBeShown") &&
                    it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
            }.map { cls to it }
        }
        check(gates.any { (cls, _) -> cls.type == GATE_ACTIVITY }) { "no app ad gate patched in $GATE_ACTIVITY" }
        for ((cls, method) in gates) {
            assertForcedBoolean(method, expected = false, label = "${cls.type}.${method.name}()")
        }
    }

    private fun assertEnablePremium(byType: Map<String, ClassDef>) {
        // The constructor overwrites the five feature flags (p1..p5) with true before storing them.
        val state = byType[ENTITLEMENT_STATE] ?: error("$ENTITLEMENT_STATE not found")
        val constructor = state.method(
            "<init>",
            listOf("Z", "Z", "Z", "Z", "Z", "Ljava/util/Set;", "Ljava/util/List;", "J", "Z"),
        )
        // p0 = this; parameters take 1+1+1+1+1+1+1+2+1 = 10 registers.
        val p1 = constructor.implementation!!.registerCount - 10
        val insns = constructor.instructions()
        for (slot in 0 until 5) {
            val insn = insns.getOrNull(slot)
            check(
                insn?.opcode == Opcode.CONST_16 &&
                    (insn as OneRegisterInstruction).registerA == p1 + slot &&
                    (insn as WideLiteralInstruction).wideLiteral == 1L
            ) {
                "EntitlementState.<init> instruction $slot is not const/16 p${slot + 1}, 0x1; got ${insn?.opcode}"
            }
        }

        // The Gson-restored cache skips the constructor, so the getters are forced too.
        for (getter in listOf(
            "isPremium", "getAdsFree", "getTipster", "getPlus", "getDelayedNotifications", "getNotificationSounds",
        )) {
            assertForcedBoolean(state.method(getter, emptyList()), expected = true, label = "EntitlementState.$getter()")
        }

        // 15.0.4's Remove ads screen selects APPROVEMENT_SCREEN from getAdsFree(); the forced getter
        // covers it, so there is no grace-key rename to assert.
    }

    private fun assertDisableUpdatePrompts(classes: List<ClassDef>) {
        val readers = classes.flatMap { cls -> cls.methods.filter { it.isUpdateReader() }.map { cls to it } }
        check(readers.size == 2) { "expected 2 onCreate update readers, found ${readers.map { it.first.type }}" }
        for ((cls, onCreate) in readers) {
            val strings = onCreate.instructions().mapNotNull { it.stringRef() }
            for (key in UPDATE_EXTRAS) {
                check(key !in strings) { "${cls.type}.onCreate still reads the \"$key\" extra" }
                check("morphe_disabled_$key" in strings) { "${cls.type}.onCreate is missing the renamed \"$key\" key" }
            }
        }
    }

    private fun enumWith(classes: List<ClassDef>, names: List<String>): ClassDef = classes.single { cls ->
        cls.superclass == "Ljava/lang/Enum;" && cls.methods.any { it.name == "<clinit>" && it.strings().containsAll(names) }
    }

    /** A call of one of GameObj's bridges counts as the stock call it replaces; assertNothingElseReadsAScore checks the bridges. */
    private fun Instruction.asStockGetter(): Instruction {
        val ref = methodRef()?.takeIf { opcode == Opcode.INVOKE_STATIC && it.definingClass == GAME_OBJ && it.name.startsWith("morphe") } ?: return this
        val registers = args()
        assertEquals(ref.parameterTypes.size, registers.size, "bridge ${ref.name}")
        return ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, registers.size, registers.getOrElse(0) { 0 }, registers.getOrElse(1) { 0 }, 0, 0, 0, ref)
    }

    /** The patched opcodes with [inserted] (indexes into the patched list) removed equal the stock opcodes. */
    private fun assertStockRemainder(stock: Method, patched: Method, inserted: Collection<Int>, label: String) {
        assertEquals(
            stock.instructions().opcodesWithoutPadding(),
            patched.instructions().filterIndexed { index, _ -> index !in inserted }.map { it.asStockGetter() }.opcodesWithoutPadding(),
            "$label: the stock code around the hook changed",
        )
    }

    /** The code from [from] on writes [register] before anything reads it, in a straight line. */
    private fun assertDead(code: List<Instruction>, from: Int, register: Int) {
        for (i in from until code.size) {
            val insn = code[i]
            val reads = when (insn) {
                is FiveRegisterInstruction -> insn.args()
                is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
                is TwoRegisterInstruction -> listOfNotNull(insn.registerB, insn.registerA.takeUnless { insn.opcode.setsRegister() })
                is OneRegisterInstruction -> listOfNotNull(insn.registerA.takeUnless { insn.opcode.setsRegister() })
                else -> emptyList()
            }
            assertTrue(register !in reads, "stock reads scratch v$register at $i before writing it")
            if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == register) return
            assertTrue(insn !is OffsetInstruction, "a branch at $i comes before the stock code writes v$register")
        }
    }

    /** The nop that aligns a switch or array payload comes and goes with the code size before it. */
    private fun List<Instruction>.opcodesWithoutPadding() = filterIndexed { index, insn ->
        insn.opcode != Opcode.NOP || getOrNull(index + 1)?.opcode?.name?.endsWith("-payload") != true
    }.map { it.opcode }

    /**
     * Disable nags: the popup gate answers false at once for the rating, tournament, onboarding, follow and
     * notification popups (and runs its stock body for any other type), and the sorting popup's
     * "already shown" flag reads as true right after it is loaded.
     */
    private fun assertDisableNags(classes: List<ClassDef>, stock: List<ClassDef>) {
        val names = listOf("RateUs", "TournamentPromotion", "EncourageOnboarding", "UpdateApp", "MyScoresSortingSwitch", "FollowPopup")
        val popupType = enumWith(classes, names)
        val clinit = popupType.method("<clinit>").instructions()
        fun fieldOf(name: String): String {
            val at = clinit.indexOfFirst { it.stringRef() == name }
            return ((clinit.drop(at).first { it.opcode == Opcode.SPUT_OBJECT } as ReferenceInstruction).reference as FieldReference).name
        }
        val nagFields = listOf(
            "RateUs", "TournamentPromotion", "EncourageOnboarding", "FollowPopup", "FollowEntityByUserBehaviour", "NotificationPromoNotification",
        ).map(::fieldOf)

        val decisionKeys = listOf("MIN_DAYS_RATE_US_MSG", "WIZARD_POPUP_ACTIVATION", "EncourageMe", "my_scores_sorting_switch_popup_shown")
        fun decisionIn(all: List<ClassDef>) = all.flatMap { it.methods }.single { it.returnType == "V" && it.strings().containsAll(decisionKeys) }
        val decision = decisionIn(classes)
        val gateRef = decision.instructions().mapNotNull { it.methodRef() }
            .filter { it.returnType == "Z" && it.parameterTypes.firstOrNull()?.toString() == popupType.type }
            .distinctBy { "${it.definingClass}->${it.name}" }.single()
        fun gateIn(all: List<ClassDef>) = all.single { it.type == gateRef.definingClass }.methods.single {
            it.name == gateRef.name && it.parameterTypes.map(CharSequence::toString) == gateRef.parameterTypes.map(CharSequence::toString)
        }
        val gate = gateIn(classes)
        val insns = gate.instructions()
        val p0 = gate.p(0)
        nagFields.forEachIndexed { i, field ->
            val load = insns[i * 2]
            val ref = (load as? ReferenceInstruction)?.reference as? FieldReference
            check(load.opcode == Opcode.SGET_OBJECT && ref?.definingClass == popupType.type && ref.name == field) {
                "popup gate check $i does not load ${popupType.type}->$field; got ${load.opcode} $ref"
            }
            val compare = insns[i * 2 + 1]
            check(
                compare.opcode == Opcode.IF_EQ && (compare as TwoRegisterInstruction).registerA == p0 &&
                    compare.registerB == (load as OneRegisterInstruction).registerA && load.registerA < p0
            ) { "popup gate check $i does not compare the type (p0 = v$p0) with a local" }
        }
        val gotoAt = nagFields.size * 2
        val nagAt = gotoAt + 1
        check(insns[gotoAt].opcode == Opcode.GOTO && insns.branchTarget(gotoAt) == nagAt + 2) { "popup gate: other types must jump to the stock body" }
        nagFields.indices.forEach { i -> check(insns.branchTarget(i * 2 + 1) == nagAt) { "popup gate check $i does not jump to the false answer" } }
        val falseValue = insns[nagAt]
        check(
            falseValue is NarrowLiteralInstruction && falseValue.narrowLiteral == 0 && insns[nagAt + 1].opcode == Opcode.RETURN &&
                (insns[nagAt + 1] as OneRegisterInstruction).registerA == (falseValue as OneRegisterInstruction).registerA
        ) { "popup gate: a nag type does not return false" }
        assertStockRemainder(gateIn(stock), gate, (0 until nagAt + 2).toList(), "popup gate")

        val decisionInsns = decision.instructions()
        val keyAt = decisionInsns.indexOfFirst { it.stringRef() == "my_scores_sorting_switch_popup_shown" }
        val readAt = (keyAt + 1..keyAt + 3).first { decisionInsns[it].methodRef()?.name == "getBoolean" }
        val flag = (decisionInsns[readAt + 1] as OneRegisterInstruction).registerA
        val forced = decisionInsns[readAt + 2]
        check(
            decisionInsns[readAt + 1].opcode == Opcode.MOVE_RESULT && forced is NarrowLiteralInstruction && forced.narrowLiteral == 1 &&
                (forced as OneRegisterInstruction).registerA == flag
        ) { "the sorting popup flag (v$flag) is not forced to true after it is read" }
        val branch = decisionInsns[readAt + 3]
        check(branch.opcode == Opcode.IF_EQZ && (branch as OneRegisterInstruction).registerA == flag) { "the stock check of the sorting flag moved" }
        assertStockRemainder(decisionIn(stock), decision, listOf(readAt + 2), "popup decision")
    }

    /**
     * Hide main tabs: table() carries every tab's menu id, every return of the menu builder goes
     * through filterMainTabs, the apply-tab method writes the visibleTab answer back to the selected
     * tab field, and the deep link's tab id goes through selectableId before its Scores comparison.
     */
    private fun assertHideMainTabs(classes: List<ClassDef>, stock: List<ClassDef>) {
        val mainTabs = "Lapp/template/extension/scores365/MainTabs;"
        val dashboard = "Lcom/scores365/dashboard/MainDashboardActivity;"
        val tabNames = listOf("SCORES", "PICKS", "MEDIA", "FOLLOWING", "MORE", "FIFTH_BTN", "SPECIAL", "SPECIAL_FIFTH", "BETTING_FIFTH_BTN")
        val tabEnum = enumWith(classes, tabNames)
        val extension = classes.single { it.type == mainTabs }

        // The switches the hooks read exist in the extension (a switch that changes nothing would not).
        val ids = app.template.patches.scores365.tabs.MAIN_TAB_FEATURES.map { it.id }
        val extensionStrings = extension.methods.flatMap { it.strings() } + extension.fields.mapNotNull { (it.initialValue as? com.android.tools.smali.dexlib2.iface.value.StringEncodedValue)?.value }
        assertTrue(extensionStrings.containsAll(ids), "MainTabs does not read every switch: ${ids - extensionStrings.toSet()}")

        // table(): the literal loaded right before each const-string NAME in <clinit> is that tab's id.
        val clinit = tabEnum.method("<clinit>").instructions()
        val expected = tabNames.joinToString(";") { name ->
            val at = clinit.indexOfFirst { it.stringRef() == name }
            "$name=${(clinit[at - 1] as NarrowLiteralInstruction).narrowLiteral}"
        }
        val table = extension.method("table", emptyList()).instructions()
        assertEquals(expected, table.first().stringRef(), "MainTabs.table()")
        assertEquals(Opcode.RETURN_OBJECT, table[1].opcode, "MainTabs.table() return")

        val keys = listOf("MainDashboardActivity.getMenuItems: picksTabEnabled=", "MOBILE_MENU_SCORES")
        fun builderIn(all: List<ClassDef>) = all.single { it.type == dashboard }.methods.single {
            it.returnType == "Ljava/util/ArrayList;" && it.parameterTypes.isEmpty() && it.strings().containsAll(keys)
        }
        val builder = builderIn(classes)
        val insns = builder.instructions()
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        assertEquals(builderIn(stock).instructions().count { it.opcode == Opcode.RETURN_OBJECT }, returns.size, "menu builder returns")
        for (ret in returns) {
            val register = (insns[ret] as OneRegisterInstruction).registerA
            val call = insns[ret - 2]
            check(
                call.opcode == Opcode.INVOKE_STATIC_RANGE && call.methodRef()?.definingClass == mainTabs && call.methodRef()?.name == "filterMainTabs" &&
                    (call as RegisterRangeInstruction).startRegister == register && call.registerCount == 1 &&
                    insns[ret - 1].opcode == Opcode.MOVE_RESULT_OBJECT && (insns[ret - 1] as OneRegisterInstruction).registerA == register
            ) { "menu builder return at $ret (v$register) is not filtered" }
        }
        assertStockRemainder(builderIn(stock), builder, returns.flatMap { listOf(it - 2, it - 1) }, "menu builder")

        fun applyIn(all: List<ClassDef>) = all.single { it.type == dashboard }.methods.single {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.strings().containsAll(listOf("MOBILE_MENU_SCORES", "reported_landing_page"))
        }
        val apply = applyIn(classes)
        val a = apply.instructions()
        val read = a[0] as TwoRegisterInstruction
        val selected = (a[0] as ReferenceInstruction).reference as FieldReference
        val tab = read.registerA
        check(a[0].opcode == Opcode.IGET_OBJECT && selected.type == tabEnum.type && read.registerB == apply.p(0)) { "apply-tab: the stock read of the selected tab moved" }
        check(a[1].opcode == Opcode.INVOKE_STATIC && a[1].methodRef()?.definingClass == mainTabs && a[1].methodRef()?.name == "visibleTab" &&
            (a[1] as FiveRegisterInstruction).registerCount == 1 && (a[1] as FiveRegisterInstruction).registerC == tab) { "apply-tab: visibleTab is not called with the selected tab (v$tab)" }
        check(a[2].opcode == Opcode.MOVE_RESULT_OBJECT && (a[2] as OneRegisterInstruction).registerA == tab) { "apply-tab: visibleTab result" }
        check(a[3].opcode == Opcode.CHECK_CAST && (a[3] as OneRegisterInstruction).registerA == tab &&
            ((a[3] as ReferenceInstruction).reference as TypeReference).type == tabEnum.type) { "apply-tab: cast" }
        val write = a[4] as TwoRegisterInstruction
        check(a[4].opcode == Opcode.IPUT_OBJECT && write.registerA == tab && write.registerB == apply.p(0) &&
            ((a[4] as ReferenceInstruction).reference as FieldReference).name == selected.name) { "apply-tab: the answer is not written back to ${selected.name}" }
        assertStockRemainder(applyIn(stock), apply, listOf(1, 2, 3, 4), "apply-tab")

        // The deep link(s): dashboard methods that read an eDashboardSection and now call selectableId.
        val hooked = classes.single { it.type == dashboard }.methods.filter { m ->
            m.instructions().any { it.methodRef()?.let { ref -> ref.definingClass == "Lcom/scores365/entitys/eDashboardSection;" && ref.name == "create" } == true } &&
                m.instructions().any { it.methodRef()?.name == "selectableId" }
        }
        assertTrue(hooked.isNotEmpty(), "deep link: no dashboard method calls selectableId")
        for (deepLink in hooked) assertDeepLink(deepLink, stock.single { it.type == dashboard }.method(deepLink.name, deepLink.parameterTypes.map(CharSequence::toString)), mainTabs)
    }

    /** The registers of a 35c call. */
    private fun Instruction.args(): List<Int> = when (this) {
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> (this as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount) }
    }

    private fun registryOf(classes: List<ClassDef>): String =
        classes.single { it.type == "Lapp/template/extension/hevalcontrols/Registry;" }.method("encoded", emptyList()).strings()
            .single { it.startsWith("hevalcontrols-registry:") }

    /**
     * Hide match tabs / Default match tab: the tab groups pass through MatchTabs.hide right before the builder
     * reads them, a card's link to a hidden tab returns first, and the first build of the page writes
     * MatchTabs.start's answer into the activity and its view model unless the page already exists, restores
     * its tabs or came from a notification. Every read uses the stock call's registers.
     */
    private fun assertMatchTabs(classes: List<ClassDef>, stock: List<ClassDef>) {
        val matchTabs = "Lapp/template/extension/scores365/MatchTabs;"
        val names = app.template.patches.scores365.matchpage.MATCH_TABS.map { it.first }
        val tab = enumWith(classes, names + "DETAILS").type
        val extension = classes.single { it.type == matchTabs }
        assertTrue(extension.methods.flatMap { it.strings() }.containsAll(names), "MatchTabs does not know every tab of the patch")

        // 1. The builder.
        fun builderIn(all: List<ClassDef>) = all.flatMap { it.methods }.single { m ->
            m.returnType == "Ljava/util/ArrayList;" && m.parameterTypes.firstOrNull()?.toString() == tab &&
                m.strings().containsAll(listOf("SUB_TAB_NAVIGATION_GC_DETAILS", "SUB_TAB_NAVIGATION_GC_HIGHLIGHTS"))
        }
        val stockBuilder = builderIn(stock)
        val builder = builderIn(classes)
        val insns = builder.instructions()
        val hideAt = insns.indices.single { insns[it].methodRef()?.definingClass == matchTabs }
        assertTrue(insns[hideAt].opcode == Opcode.INVOKE_STATIC && insns[hideAt].methodRef()!!.name == "hide", "match tab builder hook")
        // Spoiler-free mode filters the same groups: the game goes to a scratch register, then SpoilerTabs.filter(groups, game).
        val filterAt = insns.indices.single { insns[it].methodRef()?.definingClass == SPOILER_TABS }
        assertTrue(insns[filterAt].opcode == Opcode.INVOKE_STATIC && insns[filterAt].methodRef()!!.name == "filter", "spoiler tab filter")
        val hooks = setOf(hideAt, filterAt - 1, filterAt)
        val read = hooks.max() + 1
        assertEquals((read - 3 until read).toSet(), hooks, "the two tab hooks are not next to each other")
        assertEquals("entrySet", insns[read].methodRef()?.name, "the groups are not read right after the hooks")
        val groups = insns[read].args().single()
        assertEquals(listOf(groups), insns[hideAt].args(), "MatchTabs.hide gets another register than the groups")
        val gameCopy = insns[filterAt - 1] as TwoRegisterInstruction
        assertEquals(Opcode.MOVE_OBJECT_FROM16 to builder.p(2), insns[filterAt - 1].opcode to gameCopy.registerB, "the filter does not get the builder's game")
        assertEquals(listOf(groups, gameCopy.registerA), insns[filterAt].args(), "SpoilerTabs.filter(groups, game) registers")
        assertTrue(gameCopy.registerA != groups, "the game overwrites the groups")
        assertDead(insns, read, gameCopy.registerA)
        assertStockRemainder(stockBuilder, builder, hooks, "match tab builder")

        // 2. A card's link to a tab.
        fun linkIn(all: List<ClassDef>) = all.single { it.type == GATE_ACTIVITY }.methods.single { m ->
            m.parameterTypes.size == 4 && m.parameterTypes[0].toString() == tab && m.parameterTypes[2].toString() == "Z" && "recent_form_card" in m.strings()
        }
        val link = linkIn(classes)
        val l = link.instructions()
        val expected = mapOf(
            matchTabs to ("isHidden" to listOf(link.p(1))),
            SPOILER_TABS to ("refusesLink" to listOf(link.p(0), link.p(1))),
        )
        for (at in listOf(0, 4)) {
            assertEquals(Opcode.INVOKE_STATIC, l[at].opcode, "tab link hook at $at")
            val call = l[at].methodRef()!!
            assertEquals(expected[call.definingClass], call.name to l[at].args(), "tab link hook at $at (${call.definingClass})")
            val answer = (l[at + 1] as OneRegisterInstruction).registerA
            assertTrue(l[at + 1].opcode == Opcode.MOVE_RESULT && answer < link.p(0), "the answer at $at lands in a parameter register")
            assertTrue(l[at + 2].opcode == Opcode.IF_EQZ && (l[at + 2] as OneRegisterInstruction).registerA == answer && l.branchTarget(at + 2) == at + 4, "a visible tab does not run on at $at")
            assertEquals(Opcode.RETURN_VOID, l[at + 3].opcode, "a hidden tab does not return at $at")
        }
        assertEquals(expected.keys, setOf(l[0], l[4]).map { it.methodRef()!!.definingClass }.toSet(), "both link hooks")
        assertStockRemainder(linkIn(stock), link, (0 until 8).toList(), "tab link")

        // 3. The first build of the page.
        fun pageIn(all: List<ClassDef>) = all.single { it.type == GATE_ACTIVITY }.methods.single { "creating UI for game=" in it.strings() }
        val page = pageIn(classes)
        val s = page.instructions()
        val build = s.indices.single { s[it].methodRef()?.let { c -> c.definingClass == builder.definingClass && c.name == builder.name } == true }
        val (_, startTab, game) = s[build].args()
        val pages = (s[build + 1] as OneRegisterInstruction).registerA
        val startRead = s.take(build).last { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.type == tab }
        val start = startRead.fieldRef()!!
        val activity = (startRead as TwoRegisterInstruction).registerB
        assertEquals(startTab, startRead.registerA, "stock: the builder does not get the start tab")
        val at = build + 2
        assertEquals(
            listOf(
                Opcode.IGET_OBJECT, Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN, Opcode.IF_NEZ,
                Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT,
            ),
            (at until at + 13).map { s[it].opcode }, "Default match tab hook opcodes",
        )
        val value = (s[at] as TwoRegisterInstruction).registerA
        val model = (s[at + 4] as TwoRegisterInstruction).registerA
        assertEquals(5, setOf(value, model, activity, pages, game).size, "the hook's scratch registers clash: v$value v$model")
        for (i in listOf(0, 2, 4, 7, 11)) {
            assertEquals(activity, (s[at + i] as TwoRegisterInstruction).registerB, "hook instruction $i does not use the activity")
            assertEquals(GATE_ACTIVITY, s[at + i].fieldRef()!!.definingClass, "hook instruction $i is not an activity field")
        }
        for (i in listOf(1, 3, 6)) assertEquals(at + 13, s.branchTarget(at + i), "check $i does not go to the stock code")
        // The adapter and the restored tabs are the two fields the stock code reads next.
        val next = s.drop(at + 13).filter { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == GATE_ACTIVITY }.take(2).map { it.fieldRef()!!.name }
        assertEquals(next, listOf(s[at].fieldRef()!!.name, s[at + 2].fieldRef()!!.name), "adapter and restored tabs")
        assertEquals(listOf(start.name, start.name), listOf(s[at + 7].fieldRef()!!.name, s[at + 11].fieldRef()!!.name), "the start tab field")
        assertEquals("start", s[at + 8].methodRef()!!.let { if (it.definingClass == matchTabs) it.name else "" }, "MatchTabs.start call")
        assertEquals(listOf(value, pages, game), s[at + 8].args(), "MatchTabs.start(tab, pages, game) registers")
        assertEquals(tab, ((s[at + 10] as ReferenceInstruction).reference as TypeReference).type, "the answer's cast")
        val current = s[at + 12].fieldRef()!!
        assertTrue(current.type == tab && current.definingClass == s[at + 4].fieldRef()!!.type, "the view model's current tab")
        assertEquals(listOf(value, model), (s[at + 12] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, "the view model write")
        assertEquals(current.definingClass, s[at + 5].fieldRef()!!.definingClass, "the notification flag")
        // Straight-line stock code writes both scratch registers before anything reads them.
        for (scratch in listOf(value, model)) assertDead(s, at + 13, scratch)
        assertStockRemainder(pageIn(stock), page, (at until at + 13).toList(), "first build of the match page")

        // 4. The stubs only use their own parameter register.
        for ((name, type) in listOf("tabOf" to tab, "tabsOf" to "Ljava/util/LinkedHashMap;")) {
            val stub = extension.methods.single { it.name == name }
            val body = stub.instructions().take(3)
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode }, "$name body")
            assertEquals(type, body[1].fieldRef()!!.type, "$name reads")
            assertEquals(((body[0] as ReferenceInstruction).reference as TypeReference).type, body[1].fieldRef()!!.definingClass, "$name cast")
            assertTrue(body.all { (it as OneRegisterInstruction).registerA == stub.p(0) }, "$name writes another register than p0")
        }
        assertEquals(
            insns.mapNotNull { it.methodRef() }.filter { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(tab, "Ljava/lang/String;") }.map { it.definingClass }.distinct(),
            listOf(extension.methods.single { it.name == "tabOf" }.instructions()[1].fieldRef()!!.definingClass), "tabOf reads the builder's tab entries",
        )

        val features = app.template.patches.scores365.matchpage.HIDE_MATCH_TAB_FEATURES + app.template.patches.scores365.matchpage.DEFAULT_MATCH_TAB_FEATURES
        val encoded = registryOf(classes)
        for (feature in features) assertTrue(feature.id in encoded && !feature.default, "${feature.id} is not registered as off")
    }

    /**
     * Hide competition cards: the page's card map passes through CompetitionCards.hide right before the stock
     * code sorts it, on every path, and typeOf asks the card itself.
     */
    private fun assertCompetitionCards(classes: List<ClassDef>, stock: List<ClassDef>) {
        val cards = app.template.patches.scores365.competition.SCORES365_COMPETITION_CARDS
        val extension = classes.single { it.type == cards }
        val table = extension.methods.flatMap { it.strings() }
        for ((key, _, type) in app.template.patches.scores365.competition.COMPETITION_CARDS) {
            assertTrue(key in table && type in table, "CompetitionCards has no $key/$type")
        }
        val hooked = classes.flatMap { it.methods }.single { m ->
            // Not the extension itself: its anonymous callbacks call back into CompetitionCards.
            !m.definingClass.startsWith("Lapp/template/") && m.instructions().any { it.methodRef()?.definingClass == cards }
        }
        val insns = hooked.instructions()
        val at = insns.indices.single { insns[it].methodRef()?.definingClass == cards }
        assertTrue(insns[at].opcode == Opcode.INVOKE_STATIC && insns[at].methodRef()!!.name == "hide", "competition card hook")
        assertTrue(insns[at + 1].opcode == Opcode.INVOKE_STATIC && insns[at + 1].methodRef()?.returnType == "Ljava/util/List;", "the map is not sorted right after the hook")
        assertEquals(insns[at + 1].args(), insns[at].args(), "CompetitionCards.hide gets another register than the card map")
        val put = insns.take(at).last { it.methodRef()?.let { c -> c.definingClass == "Ljava/util/HashMap;" && c.name == "put" } == true }
        assertEquals(put.args()[0], insns[at].args()[0], "the hook does not get the map the cards went into")
        val jumps = insns.indices.filter { insns[it] is OffsetInstruction && insns[it].opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA) }
        assertTrue(jumps.none { insns.branchTarget(it) == at + 1 }, "a jump skips CompetitionCards.hide")
        val stockMethod = stock.single { it.type == hooked.definingClass }.method(hooked.name, hooked.parameterTypes.map(CharSequence::toString))
        assertStockRemainder(stockMethod, hooked, listOf(at), "competition page rows")

        val typeOf = extension.methods.single { it.name == "typeOf" }
        val body = typeOf.instructions().take(4)
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode }, "typeOf body")
        val read = insns.mapNotNull { it.methodRef() }.first { it.name == "getCardType" }
        assertEquals("${read.definingClass}->${read.returnType}", body[1].methodRef()!!.let { "${it.definingClass}->${it.returnType}" }, "typeOf asks the interface the page asks")
        assertEquals(listOf(typeOf.p(0)), body[1].args(), "typeOf argument")
        assertTrue(listOf(0, 2, 3).all { (body[it] as OneRegisterInstruction).registerA == typeOf.p(0) }, "typeOf writes another register than p0")

        val encoded = registryOf(classes)
        for (feature in app.template.patches.scores365.competition.COMPETITION_CARD_FEATURES) {
            assertTrue(feature.id in encoded && !feature.default, "${feature.id} is not registered as off")
        }
    }

    private fun assertDeepLink(deepLink: Method, stockMethod: Method, mainTabs: String) {
        val d = deepLink.instructions()
        val hookAt = d.indexOfFirst { it.methodRef()?.name == "selectableId" }
        val compareAt = hookAt + 2
        val selectAt = compareAt + 2
        check(d[selectAt].methodRef()?.name == "setSelectedItemId") { "deep link: setSelectedItemId does not follow the comparison" }
        val id = (d[selectAt] as FiveRegisterInstruction).registerD
        check(d[compareAt].opcode == Opcode.IF_EQ && id in listOf((d[compareAt] as TwoRegisterInstruction).registerA, (d[compareAt] as TwoRegisterInstruction).registerB)) {
            "deep link: the stock comparison of the tab id moved"
        }
        check(d[hookAt].opcode == Opcode.INVOKE_STATIC && d[hookAt].methodRef()?.definingClass == mainTabs && d[hookAt].methodRef()?.name == "selectableId" &&
            (d[hookAt] as FiveRegisterInstruction).registerC == id && d[hookAt + 1].opcode == Opcode.MOVE_RESULT &&
            (d[hookAt + 1] as OneRegisterInstruction).registerA == id) { "deep link: selectableId is not applied to the tab id (v$id)" }
        // Every branch (if-*, goto); switch payload offsets are not instruction targets here.
        val jumps = d.indices.filter { d[it] is OffsetInstruction && d[it].opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA) }
        check(jumps.none { d.branchTarget(it) == compareAt }) { "deep link: a jump skips selectableId" }
        check(jumps.any { d.branchTarget(it) == hookAt }) { "deep link: the jump to the comparison does not run selectableId" }
        assertStockRemainder(stockMethod, deepLink, listOf(hookAt, hookAt + 1), "deep link ${deepLink.name}")
    }

    private fun Method.calls(owner: String, name: String) =
        instructions().any { it.methodRef()?.let { ref -> ref.definingClass == owner && ref.name == name } == true }

    /**
     * Disable telemetry: the in-house analytics sink returns at once, the Firebase switches read as
     * off (Crashlytics through the arbiter getter found by shape), every AppsFlyerLib implementation's
     * start/logEvent/logSession/logAdRevenue returns at once, and Facebook's core logEvent returns while
     * its auto-log and advertiser ID getters answer false. Every target is found as the patch finds it.
     */
    private fun assertDisableTelemetry(classes: List<ClassDef>, stock: List<ClassDef>) {
        val all = classes.flatMap { cls -> cls.methods.filter { it.implementation != null } }

        // 1. In-house analytics: the facade (holder of the background-flush log line) has one static
        // void taking the event class (the data class whose toString starts "AnalyticsEvent(eventName=").
        val eventType = all.single { m ->
            m.name == "toString" && m.parameterTypes.isEmpty() && m.strings().any { it.startsWith("AnalyticsEvent(eventName=") }
        }.definingClass
        val facade = classes.single { cls -> cls.methods.any { "app moved to background, submitting analytics data" in it.strings() } }
        val sinks = facade.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.params() == listOf(eventType) && it.implementation != null
        }
        assertEquals(1, sinks.size, "analytics sinks taking $eventType in ${facade.type}")
        val sink = sinks.single()
        assertReturnsEarlyVoid(sink, "${facade.type}.${sink.name}($eventType) (analytics sink)")
        val stockSink = stock.single { it.type == facade.type }.method(sink.name, listOf(eventType))
        assertTrue(stockSink.calls("Ljava/util/concurrent/Executor;", "execute"), "stock analytics sink no longer posts to an executor")
        assertStockRemainder(stockSink, sink, listOf(0), "analytics sink")

        // 2. Firebase: Analytics (and ad ID), Sessions and Performance as the shared helper sets them;
        // Crashlytics through the synchronized arbiter getter (log line stripped by R8).
        val crashGetters = all.filter { m ->
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Z" && m.parameterTypes.isEmpty() && "FirebaseCrashlytics" in m.strings() &&
                m.calls("Landroid/util/Log;", "isLoggable") && m.calls("Lcom/google/firebase/FirebaseApp;", "isDataCollectionDefaultEnabled")
        }
        assertEquals(1, crashGetters.size, "Crashlytics data collection getters: ${crashGetters.map { "${it.definingClass}->${it.name}" }}")
        assertFirebaseSwitchesForced(
            classes, analytics = true, crashlytics = true, sessions = true, performance = true,
            crashlyticsGetter = crashGetters.single(),
        )

        // 3. AppsFlyer: every send entry point of every AppsFlyerLib implementation returns at once.
        val sendNames = setOf("start", "logEvent", "logSession", "logAdRevenue", "sendAdRevenue", "sendAdImpression")
        val appsFlyer = classes.filter { it.superclass == "Lcom/appsflyer/AppsFlyerLib;" }
        assertTrue(appsFlyer.isNotEmpty(), "no AppsFlyerLib implementation")
        val sends = appsFlyer.flatMap { cls ->
            cls.methods.filter { it.name in sendNames && it.returnType == "V" && it.implementation != null }
        }
        for (method in sends) assertReturnsEarlyVoid(method, "${method.definingClass}.${method.name}${method.params()} (AppsFlyer)")
        assertTrue(sends.map { it.name }.toSet().containsAll(setOf("start", "logEvent", "logSession", "logAdRevenue")),
            "AppsFlyer send methods patched: ${sends.map { it.name }}")
        assertTrue(sends.count { it.name == "start" } >= 2 && sends.count { it.name == "logEvent" } >= 2, "AppsFlyer start/logEvent overloads")

        // 4. Facebook App Events: the core logEvent (kill-switch string, five fixed parameter types).
        val logEvents = all.filter { m ->
            m.returnType == "V" && "app_events_killswitch" in m.strings() && m.params().let {
                it.size == 6 && it.take(5) == listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
            }
        }
        assertEquals(1, logEvents.size, "Facebook logEvent cores")
        assertReturnsEarlyVoid(logEvents.single(), "${logEvents.single().definingClass}.${logEvents.single().name} (Facebook logEvent)")

        // 5. Facebook UserSettings: the auto-log getter and the advertiser ID getter answer false.
        val settings = classes.single { cls ->
            cls.methods.any { it.name == "<clinit>" && "com.facebook.sdk.AutoLogAppEventsEnabled" in it.strings() } &&
                cls.methods.any { it.returnType == "Z" && it.parameterTypes.isEmpty() && "auto_log_app_events_enabled" in it.strings() }
        }
        val autoLog = settings.methods.single { it.returnType == "Z" && it.parameterTypes.isEmpty() && "auto_log_app_events_enabled" in it.strings() }
        assertForcedBoolean(autoLog, expected = false, label = "${settings.type}.${autoLog.name}() (Facebook auto-log)")
        val clinit = settings.method("<clinit>").instructions()
        val keyAt = clinit.indexOfFirst { it.stringRef() == "com.facebook.sdk.AdvertiserIDCollectionEnabled" }
        val field = (clinit.drop(keyAt + 1).first { it.opcode == Opcode.SPUT_OBJECT } as ReferenceInstruction).reference as FieldReference
        val advertiserId = settings.methods.single { m ->
            m.returnType == "Z" && m.parameterTypes.isEmpty() && m.instructions().any { insn ->
                insn.opcode == Opcode.SGET_OBJECT && ((insn as ReferenceInstruction).reference as FieldReference).name == field.name
            }
        }
        assertForcedBoolean(advertiserId, expected = false, label = "${settings.type}.${advertiserId.name}() (Facebook advertiser ID)")
    }

    /**
     * Keep screen on during matches: GameCenterBaseActivity.onResume / onPause start with the ScreenOn
     * hook on p0 (the activity) and the stock body follows unchanged; ScreenOn reads its own switch and
     * sets FLAG_KEEP_SCREEN_ON (0x80); the switch is in the Patch settings registry. The patch is on in
     * Manager, its switch registers off.
     */
    private fun assertKeepScreenOn(byType: Map<String, ClassDef>, stock: List<ClassDef>) {
        val screenOn = "Lapp/template/extension/scores365/ScreenOn;"
        val feature = app.template.patches.scores365.misc.screen.KEEP_SCREEN_ON
        val extension = byType[screenOn] ?: error("ScreenOn is not in the patched dex")
        val keep = extension.method("keepScreenOn", listOf("Landroid/app/Activity;"))
        assertTrue(feature.id in keep.strings(), "ScreenOn.keepScreenOn does not read ${feature.id}")
        assertTrue(keep.calls("Landroid/view/Window;", "addFlags") &&
            keep.instructions().any { it is NarrowLiteralInstruction && it.narrowLiteral == 0x80 }, "ScreenOn.keepScreenOn does not add FLAG_KEEP_SCREEN_ON")
        assertTrue(extension.method("releaseScreen", listOf("Landroid/app/Activity;")).calls("Landroid/view/Window;", "clearFlags"),
            "ScreenOn.releaseScreen does not clear the flag")

        val activity = byType.getValue(GATE_ACTIVITY)
        val stockActivity = stock.single { it.type == GATE_ACTIVITY }
        for ((name, hook) in listOf("onResume" to "keepScreenOn", "onPause" to "releaseScreen")) {
            val method = activity.method(name, emptyList())
            val insns = method.instructions()
            val first = insns.first()
            assertTrue(
                first.opcode == Opcode.INVOKE_STATIC_RANGE && first.methodRef()?.definingClass == screenOn && first.methodRef()?.name == hook &&
                    (first as RegisterRangeInstruction).startRegister == method.p(0) && first.registerCount == 1,
                "GameCenterBaseActivity.$name does not start with ScreenOn.$hook(p0); got ${first.opcode} ${first.methodRef()}",
            )
            assertEquals(1, insns.count { it.methodRef()?.definingClass == screenOn }, "GameCenterBaseActivity.$name: ScreenOn calls")
            assertStockRemainder(stockActivity.method(name, emptyList()), method, listOf(0), "GameCenterBaseActivity.$name")
        }

        val encoded = byType["Lapp/template/extension/hevalcontrols/Registry;"]?.method("encoded", emptyList())?.strings()
            ?.singleOrNull { it.startsWith("hevalcontrols-registry:") } ?: error("Registry.encoded() was not rewritten")
        assertTrue(feature.id in encoded, "Patch settings registry has no ${feature.id}")
        assertEquals(true, app.template.patches.scores365.misc.screen.keepScreenOnPatch.default, "Keep screen on during matches Manager default")
        assertEquals(false, feature.default, "${feature.id} must register off")
    }

    private fun Method.isEntitlementGate(): Boolean =
        returnType == "Z" && parameterTypes.isEmpty() && implementation != null &&
            strings().contains(ADS_REMOVED)

    private fun Method.isUpdateReader(): Boolean =
        name == "onCreate" && returnType == "V" && parameterTypes == listOf("Landroid/os/Bundle;") &&
            implementation != null &&
            strings().containsAll(UPDATE_EXTRAS.map { "morphe_disabled_$it" })

    /** Hide competition types / by name: the ids ListFilters asks are registered, off, the words as a words row. */
    private fun assertCompetitionFilters(classes: List<ClassDef>) {
        val features = app.template.patches.scores365.lists.COMPETITION_TYPE_FEATURES + app.template.patches.scores365.lists.HIDDEN_NAMES
        assertEquals(listOf("women", "youth", "reserves", "friendlies", "lower", "names").map { "scores365.hide_$it" }, features.map { it.id }, "competition filter ids")
        val rules = classes.single { it.type == "Lapp/template/extension/scores365/ListFilters\$Rules;" }.methods.single { it.name == "read" }
        val rows = registryOf(classes).lines().associateBy { it.substringBefore('\t') }
        for (feature in features) {
            assertTrue(feature.id in rules.strings(), "ListFilters does not read ${feature.id}")
            assertTrue(feature.id in rows && !feature.default, "${feature.id} is not registered as off")
        }
        assertEquals("words", rows.getValue("scores365.hide_names").split('\t')[8], "the kind of the words row")
        // The hooks themselves are the ones of "Hide competitions" (assertHideLists).
        val filters = "Lapp/template/extension/scores365/ListFilters;"
        assertCompetitionGroups(classes.associateBy { it.type }, filters, "Lapp/template/extension/hevalcontrols/CompetitionKinds;")
        assertCountryLists(
            classes.associateBy { it.type }, filters,
            listOf(app.template.patches.scores365.lists.HIDDEN_COUNTRIES.id, app.template.patches.scores365.lists.HIDDEN_COUNTRIES_IN_SPORT.id),
            app.template.patches.scores365.lists.ONLY_SHOW_COUNTRIES.id,
        )
        val asked = classes.single { it.type == filters }.methods.flatMap { it.strings() }
        for (getter in listOf("getSid", "isFemale", "isCompetitorTypeNational", "isInternational", "isCountryNotReal")) {
            assertTrue(getter in asked, "ListFilters does not read $getter")
        }
    }

    /**
     * Hide finished matches: both All Scores row builders pass the matches they just asked for, with their
     * competition and section, through FinishedMatches.filter and walk its answer; nothing else calls it.
     */
    private fun assertHideFinished(classes: List<ClassDef>, stock: List<ClassDef>) {
        val finished = app.template.patches.scores365.matches.SCORES365_FINISHED
        val competition = "Lcom/scores365/entitys/CompetitionObj;"
        val hooked = classes.filter { !it.type.startsWith("Lapp/template/") }.flatMap { it.methods }
            .filter { m -> m.instructions().any { it.methodRef()?.definingClass == finished } }
        assertEquals(2, hooked.size, "methods that filter finished matches: ${hooked.map { it.definingClass + it.name }}")
        assertEquals(1, hooked.count { "AllScoresData" in it.strings() }, "the page's own row builder")
        assertEquals(2, hooked.count { m -> m.instructions().any { it.fieldRef()?.name == "showInHalfExpandedMode" } }, "both read the half expanded mark")

        for (method in hooked) {
            val label = "${method.definingClass}->${method.name}"
            val insns = method.instructions()
            val at = insns.indices.single { insns[it].methodRef()?.definingClass == finished }
            val stockMethod = stock.single { it.type == method.definingClass }.method(method.name, method.parameterTypes.map(CharSequence::toString))
            assertStockRemainder(stockMethod, method, listOf(at - 1, at, at + 1), label)

            val (matches, scratch, section) = insns[at].args()
            assertEquals(3, setOf(matches, scratch, section).size, "$label: the hook's registers clash")
            assertEquals("filter", insns[at].methodRef()!!.name, "$label hook")
            assertEquals(listOf("I", "Z"), insns[at - 3].methodRef()!!.parameterTypes.map(CharSequence::toString), "$label: the matches are not read before the hook")
            assertEquals(matches, (insns[at - 2] as OneRegisterInstruction).registerA, "$label: filter does not get the matches")
            val move = insns[at - 1] as TwoRegisterInstruction
            val parameter = method.parameterTypes.indexOfFirst { it.toString() == competition } + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
            assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, scratch, method.p(parameter)), listOf(insns[at - 1].opcode, move.registerA, move.registerB), "$label: the competition")
            assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, matches), listOf(insns[at + 1].opcode, (insns[at + 1] as OneRegisterInstruction).registerA), "$label: the answer")
            assertTrue(insns[at + 2].methodRef()?.name == "iterator" && insns[at + 2].args() == listOf(matches), "$label does not walk the answer")

            // The section register holds the enum with POPULAR: it is loaded from a field or parameter of that type.
            val load = insns.take(at).last { it is TwoRegisterInstruction && it.opcode.setsRegister() && it.registerA == section }
            val type = load.fieldRef()?.type ?: method.parameterTypes[(load as TwoRegisterInstruction).registerB - method.p(1)].toString()
            val names = classes.single { it.type == type }.methods.single { it.name == "<clinit>" }.strings()
            assertTrue(names.containsAll(listOf("POPULAR", "REGULAR", "FINAL")), "$label: $type is not the section enum")

            // The stock code writes the scratch register before it reads it, on the straight way after the hook.
            for (index in at + 2..insns.lastIndex) {
                val insn = insns[index]
                assertTrue(insn !is OffsetInstruction, "$label: a branch comes before v$scratch is written")
                val writes = insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == scratch
                if (insn is FiveRegisterInstruction) assertTrue(scratch !in insn.args(), "$label reads v$scratch at $index")
                if (insn is TwoRegisterInstruction) assertTrue(insn.registerB != scratch, "$label reads v$scratch at $index")
                if (writes) break
            }
        }

        val gameOf = classes.single { it.type == finished }.methods.single { it.name == "gameOf" }
        val body = gameOf.instructions().take(3)
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode }, "gameOf body")
        assertEquals(GAME_OBJ, body[1].fieldRef()!!.type, "gameOf reads")
        assertEquals(((body[0] as ReferenceInstruction).reference as TypeReference).type, body[1].fieldRef()!!.definingClass, "gameOf cast")
        assertTrue(body.all { (it as OneRegisterInstruction).registerA == gameOf.p(0) }, "gameOf writes another register than p0")
        for (method in hooked) {
            assertTrue(method.instructions().any { it.fieldRef()?.toString() == body[1].fieldRef().toString() }, "${method.name} walks other items")
        }
        val feature = app.template.patches.scores365.matches.HIDE_FINISHED
        assertTrue(feature.id in registryOf(classes) && !feature.default, "${feature.id} is not registered as off")
    }

    /**
     * Copy match details: the page's bell method calls the new helper at its start and again after the bell was
     * added; the helper hands the toolbar group, the current match and its competition to MatchCopy.update.
     */
    private fun assertCopyMatch(classes: List<ClassDef>, stock: List<ClassDef>) {
        val copy = app.template.patches.scores365.matchpage.SCORES365_MATCH_COPY
        val helperName = app.template.patches.scores365.matchpage.COPY_HELPER
        val page = classes.single { it.type == GATE_ACTIVITY }
        val callers = page.methods.filter { m -> m.instructions().any { it.methodRef()?.name == helperName } }
        assertEquals(1, callers.size, "methods that call $helperName")
        val bell = callers.single()
        val insns = bell.instructions()
        val calls = insns.indices.filter { insns[it].methodRef()?.name == helperName }
        val added = insns.indices.single { insns[it].methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Landroid/view/ViewGroup;") && insns[it].methodRef()?.definingClass == GATE_ACTIVITY }
        assertEquals(listOf(0, added + 1), calls, "$helperName runs first and after the bell")
        assertTrue(calls.all { insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].args() == listOf(bell.p(0)) }, "$helperName does not get the page")
        assertEquals(Opcode.RETURN_VOID, insns[added + 2].opcode, "the bell branch returns after the hook")
        assertStockRemainder(stock.single { it.type == GATE_ACTIVITY }.method(bell.name, emptyList()), bell, calls, "bell method")

        val helper = page.methods.single { it.name == helperName }
        val h = helper.instructions()
        assertEquals(
            listOf(
                Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
                Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.RETURN_VOID,
            ),
            h.map { it.opcode }, "$helperName body",
        )
        val stockReads = insns.mapNotNull { it.fieldRef()?.toString() }
        for (index in listOf(0, 2, 4, 6)) assertTrue(h[index].fieldRef().toString() in stockReads, "$helperName reads ${h[index].fieldRef()}, which the bell method does not")
        assertEquals(listOf(GAME_OBJ, "Lcom/scores365/entitys/CompetitionObj;"), listOf(h[2].fieldRef()!!.type, h[3].fieldRef()!!.type), "match and competition")
        assertEquals(h[0].fieldRef()!!.type, h[3].fieldRef()!!.definingClass, "the competition comes from the page's view model")
        assertTrue(listOf(1, 5).all { h.branchTarget(it) == 8 }, "$helperName: a missing view model or toolbar does not return")
        assertTrue(h[7].methodRef()!!.let { it.definingClass == copy && it.name == "update" }, "$helperName does not call MatchCopy.update")
        assertEquals(listOf(6, 2, 3).map { (h[it] as OneRegisterInstruction).registerA }, h[7].args(), "MatchCopy.update(group, match, competition) registers")

        val feature = app.template.patches.scores365.matchpage.COPY_MATCH
        assertTrue(feature.id in registryOf(classes) && !feature.default, "${feature.id} is not registered as off")
    }
}
