import app.template.patches.flashscore.competitions.COMPETITION_FEATURES
import app.template.patches.flashscore.competitions.HIDE_COMPETITIONS
import app.template.patches.flashscore.competitions.addToCalendarPatch
import app.template.patches.flashscore.competitions.copyMatchDetailsPatch
import app.template.patches.flashscore.competitions.hideCompetitionTypesPatch
import app.template.patches.flashscore.competitions.hideCompetitionsByNamePatch
import app.template.patches.flashscore.competitions.hideCompetitionsPatch
import app.template.patches.flashscore.competitions.hideFinishedMatchesPatch
import app.template.patches.flashscore.competitions.showMatchesByStartTimePatch
import app.template.patches.flashscore.lineup.hideLineupRatingsPatch
import app.template.patches.flashscore.matchtab.DETAIL_TABS
import app.template.patches.flashscore.matchtab.FLASHSCORE_MATCH_TAB
import app.template.patches.flashscore.matchtab.FLASHSCORE_MATCH_TAB_FEATURES
import app.template.patches.flashscore.matchtab.summaryFallbackIndex
import app.template.patches.flashscore.misc.animations.ANIMATION_FEATURES
import app.template.patches.flashscore.misc.betting.HIDE_BETTING
import app.template.patches.flashscore.misc.broadcasting.HIDE_TV_LISTINGS
import app.template.patches.flashscore.misc.broadcasting.hideTvListingsPatch
import app.template.patches.flashscore.misc.clock.flashscoreDateOrderPatch
import app.template.patches.flashscore.misc.clock.twelveHourTimePatch
import app.template.patches.flashscore.misc.logos.HIDE_TEAM_LOGOS
import app.template.patches.flashscore.misc.logos.hideTeamLogosPatch
import app.template.patches.flashscore.misc.news.HIDE_NEWS
import app.template.patches.flashscore.misc.notifications.BLOCK_MARKETING_NOTIFICATIONS
import app.template.patches.flashscore.misc.notifications.blockMarketingNotificationsPatch
import app.template.patches.flashscore.misc.notifications.quietHoursPatch
import app.template.patches.flashscore.misc.notifications.separateAlertTypesPatch
import app.template.patches.flashscore.misc.polls.HIDE_MATCH_POLLS
import app.template.patches.flashscore.misc.polls.hideMatchPollsPatch
import app.template.patches.flashscore.misc.screen.KEEP_SCREEN_ON
import app.template.patches.flashscore.misc.screen.keepScreenOnPatch
import app.template.patches.flashscore.misc.sharing.CLEAN_SHARE_LINKS
import app.template.patches.flashscore.misc.sharing.cleanSharedLinksPatch
import app.template.patches.flashscore.misc.sharing.extraTextPutExtraCalls
import app.template.patches.flashscore.misc.theme.AMOLED_BLACK
import app.template.patches.flashscore.spoiler.SPOILER_FEATURES
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val PKG = "eu.livesport.FlashScore_com"
private const val EVENT_LIST_ACTIVITY = "Leu/livesport/LiveSport_cz/EventListActivity;"
private const val SCREEN_ON = "Lapp/template/extension/flashscore/ScreenOn;"
private const val SHARE_LINKS = "Lapp/template/extension/flashscore/ShareLinks;"
// SHA-1 of the original signing certificate (CN=Pavel Cvetler, O=LiveSport s.r.o.).
private const val SIGNATURE_SHA1 = "fd9fbf3b2dac2390355b54c50a1b716076d79bc1"

internal fun FlashscoreRun.assertSettingsEntry() {
    // Spoof signature: the extension returns Flashscore's package and original certificate,
    // and every PackageManager.getPackageInfo(String, ...) call is routed through it.
    assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)

    // Patch settings: the Settings screen calls the row entry right after setContentView.
    val settings = classes.singleOrNull { it.type == "Leu/livesport/LiveSport_cz/view/settings/SettingsActivity;" }
        ?: error("SettingsActivity not found")
    val onCreate = settings.method("onCreate", listOf("Landroid/os/Bundle;"))
    val entryCall = onCreate.instructions().withIndex().singleOrNull { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Lapp/template/extension/flashscore/HevalControlsEntry;" && ref.name == "addRow"
    } ?: error("SettingsActivity.onCreate does not call HevalControlsEntry.addRow")
    val setContentView = onCreate.instructions().withIndex().singleOrNull { (_, insn) ->
        (insn as? ReferenceInstruction)?.reference.let { (it as? MethodReference)?.name == "setContentView" }
    } ?: error("SettingsActivity.onCreate has no setContentView")
    assertTrue(
        entryCall.index == setContentView.index + 1,
        "addRow is at ${entryCall.index}, not directly after setContentView at ${setContentView.index}",
    )

    // The "Patch settings" row itself is a resource patch; its decoded layout is not asserted
    // here because the harness reads the patcher's decode cache, which a later resource patch
    // can reset depending on execution order. The CLI run (aapt2: the include and the
    // re-constrained version label) and the emulator check cover it.
    // Animation speed: App.onCreate initialises the hooks right after super.onCreate, the
    // Compose duration-scale read goes through the extension, and both features are in the
    // Patch settings registry.
    val app = classes.singleOrNull { it.type == "Leu/livesport/LiveSport_cz/App;" } ?: error("App class not found")
    val appOnCreate = app.method("onCreate", emptyList())
    val appInsns = appOnCreate.instructions()
    val superIndex = appInsns.indexOfFirst {
        (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onCreate"
    }
    val initCall = appInsns.indexOfFirst {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Lapp/template/extension/flashscore/AnimationSpeed;" && ref.name == "init"
    }
    assertEquals(superIndex + 1, initCall, "AnimationSpeed.init is not directly after super.onCreate")

    fun Instruction.callsAnimationScale() = (this as? ReferenceInstruction)?.reference.let { reference ->
        val ref = reference as? MethodReference
        ref?.definingClass == "Lapp/template/extension/flashscore/AnimationSpeed;" && ref.name == "durationScale"
    }
    fun Instruction.readsValueAnimatorScale() = (this as? ReferenceInstruction)?.reference.let { reference ->
        val ref = reference as? MethodReference
        ref?.definingClass == "Landroid/animation/ValueAnimator;" && ref.name == "getDurationScale"
    }
    val scaleCalls = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }
        .flatMap { it.methods }.filter { it.implementation != null }
        .flatMap { it.instructions() }
        .count { it.callsAnimationScale() }
    val directReads = classes.filterNot { it.type.startsWith("Lapp/template/extension/") }
        .flatMap { it.methods }.filter { it.implementation != null }
        .flatMap { it.instructions() }
        .count { it.readsValueAnimatorScale() }
    assertTrue(scaleCalls > 0, "no duration-scale read goes through AnimationSpeed")
    assertEquals(0, directReads, "a ValueAnimator.getDurationScale read is left outside the extension")
}

/** [modelRead]: see [assertMarketingPopupsBlocked]. */
internal fun FlashscoreRun.assertScreenKeptOn(modelRead: Int) {
    val resumeInsns = klass(EVENT_LIST_ACTIVITY).method("onResume", emptyList()).instructions()
    // Keep screen on (2026-12-18): EventListActivity.onResume / onPause start with the ScreenOn hook
    // on p0 (the activity), and the stock body follows unchanged (the remote-dialog edit above aside).
    val screenOnActivity = klass(EVENT_LIST_ACTIVITY)
    val stockEventList = original.getValue(EVENT_LIST_ACTIVITY)
    for ((name, hook) in listOf("onResume" to "keepScreenOn", "onPause" to "releaseScreen")) {
        val method = screenOnActivity.method(name, emptyList())
        val insns = method.instructions()
        val first = insns.first()
        val call = (first as ReferenceInstruction).reference as MethodReference
        val p0 = method.implementation!!.registerCount - 1
        assertTrue(
            first.opcode == Opcode.INVOKE_STATIC_RANGE && call.definingClass == SCREEN_ON && call.name == hook &&
                (first as RegisterRangeInstruction).startRegister == p0 && first.registerCount == 1,
            "EventListActivity.$name does not start with ScreenOn.$hook(p0)\n$diagnostics",
        )
        if (name == "onPause") {
            val stock = stockEventList.method(name, emptyList()).instructions()
            assertEquals(stock.map { it.shape() }, insns.drop(1).map { it.shape() }, "EventListActivity.onPause body changed")
        }
    }
    // onResume: without the hook (index 0) and the remote-dialog null (modelRead + 1) the body equals
    // stock instruction by instruction; branch offsets shift around the null, so each branch is checked
    // by the stock instruction it lands on instead.
    val stockResume = stockEventList.method("onResume", emptyList()).instructions()
    val resumeNull = modelRead + 1
    val keptResume = resumeInsns.indices.filter { it != 0 && it != resumeNull }
    assertEquals(stockResume.size, keptResume.size, "onResume grew by more than the two known insertions")
    assertEquals(
        stockEventList.method("onResume", emptyList()).implementation!!.registerCount,
        screenOnActivity.method("onResume", emptyList()).implementation!!.registerCount,
        "onResume register count changed",
    )
    fun Instruction.shapeWithoutOffset() = shape().replace(Regex(" off=-?\\d+"), "")
    // A branch landing on one of the insertions maps to nothing and fails.
    val stockIndexOf = keptResume.withIndex().associate { (stockIndex, patchedIndex) -> patchedIndex to stockIndex }
    for ((stockIndex, patchedIndex) in keptResume.withIndex()) {
        val patched = resumeInsns[patchedIndex]
        val stock = stockResume[stockIndex]
        assertEquals(stock.shapeWithoutOffset(), patched.shapeWithoutOffset(), "onResume instruction $stockIndex changed")
        if (stock is OffsetInstruction) {
            val landsOn = resumeInsns.indexOfInstruction(resumeInsns.branchTarget(patchedIndex))
            assertEquals(
                stockResume.indexOfInstruction(stockResume.branchTarget(stockIndex)), landsOn?.let { stockIndexOf[it] },
                "onResume branch $stockIndex lands elsewhere than in stock",
            )
        }
    }
}

internal fun FlashscoreRun.assertSharedLinksCleaned() {
    // Clean shared links (2026-12-18): the news share (the only method with the OneLink template)
    // puts EXTRA_TEXT through ShareLinks.putExtra with the stock registers; every other call stays.
    fun Method.isNewsShare() = returnType == "Ljava/lang/Object;" &&
        strings().any { it.startsWith("https://flashscore.onelink.me/") } && strings().any { "deep_link_sub1=" in it } &&
        "android.intent.extra.TEXT" in strings()
    val newsShare = classes.flatMap { it.methods }.single { it.isNewsShare() }
    val stockShare = original.getValue(newsShare.definingClass).methods.single {
        it.name == newsShare.name && it.params() == newsShare.params()
    }
    val stockShareInsns = stockShare.instructions()
    val stockTextCall = stockShareInsns.extraTextPutExtraCalls().single()
    val shareInsns = newsShare.instructions()
    assertEquals(stockShareInsns.size, shareInsns.size, "the news share changed size")
    val hooked = shareInsns[stockTextCall] as FiveRegisterInstruction
    val stockCall = stockShareInsns[stockTextCall] as FiveRegisterInstruction
    val hookedRef = (hooked as ReferenceInstruction).reference as MethodReference
    assertTrue(
        hooked.opcode == Opcode.INVOKE_STATIC && hookedRef.definingClass == SHARE_LINKS && hookedRef.name == "putExtra" &&
            hookedRef.parameterTypes.map(CharSequence::toString) ==
            listOf("Landroid/content/Intent;", "Ljava/lang/String;", "Ljava/lang/String;") &&
            hookedRef.returnType == "Landroid/content/Intent;",
        "the news share's EXTRA_TEXT putExtra is not ShareLinks.putExtra\n$diagnostics",
    )
    assertEquals(
        listOf(stockCall.registerCount, stockCall.registerC, stockCall.registerD, stockCall.registerE),
        listOf(hooked.registerCount, hooked.registerC, hooked.registerD, hooked.registerE),
        "ShareLinks.putExtra does not take the stock registers (intent, key, text)",
    )
    for (i in shareInsns.indices) {
        if (i != stockTextCall) assertEquals(stockShareInsns[i].shape(), shareInsns[i].shape(), "news share instruction $i changed")
    }
}

internal fun FlashscoreRun.assertDefaultMatchTab() {
    // Default match tab (2026-12-13): in the match navigator ((destination, OpenedFrom)V) the null-tab fallback
    // `sget-object vT, DetailTabs.SUMMARY` is preceded by `const-class vT DetailTabs; invoke-static/range {vT}
    // MatchTab.pick(Class); move-result-object vT; if-eqz vT -> the SUMMARY load; check-cast vT DetailTabs;
    // goto -> the stock instruction after the SUMMARY load`, vT being the stock register of that load; the
    // stock if-nez (a tab was passed) still jumps past the new code, to the same instruction as the goto.
    fun Method.isNavigatorShape() = returnType == "V" && parameterTypes.size == 2 &&
        parameterTypes[1].toString() == "Leu/livesport/multiplatform/navigation/OpenedFrom;"
    val stockNavigator = original.values.flatMap { it.methods }.single { it.isNavigatorShape() && summaryFallbackIndex(it) >= 0 }
    val navigator = classes.single { it.type == stockNavigator.definingClass }.methods.single {
        it.name == stockNavigator.name && it.parameterTypes == stockNavigator.parameterTypes
    }
    val nav = navigator.instructions()
    val stockNav = stockNavigator.instructions()
    val stockAt = summaryFallbackIndex(stockNavigator)
    val tabRegister = (stockNav[stockAt] as OneRegisterInstruction).registerA
    val at = nav.indexOfFirst { (it as? ReferenceInstruction)?.reference.let { r -> r is MethodReference && r.definingClass == FLASHSCORE_MATCH_TAB } } - 1
    assertEquals(stockAt, at, "the new code sits where the stock SUMMARY load was")
    assertEquals(stockNav.size + 6, nav.size, "Default match tab adds six instructions")
    val pickRef = (nav[at + 1] as? ReferenceInstruction)?.reference as? MethodReference
    assertTrue(
        nav[at].opcode == Opcode.CONST_CLASS && (nav[at] as OneRegisterInstruction).registerA == tabRegister &&
            ((nav[at] as ReferenceInstruction).reference as TypeReference).type == DETAIL_TABS &&
            nav[at + 1].opcode == Opcode.INVOKE_STATIC_RANGE && (nav[at + 1] as RegisterRangeInstruction).startRegister == tabRegister &&
            (nav[at + 1] as RegisterRangeInstruction).registerCount == 1 &&
            pickRef?.definingClass == FLASHSCORE_MATCH_TAB && pickRef.name == "pick" &&
            nav[at + 2].opcode == Opcode.MOVE_RESULT_OBJECT && (nav[at + 2] as OneRegisterInstruction).registerA == tabRegister &&
            nav[at + 3].opcode == Opcode.IF_EQZ && (nav[at + 3] as OneRegisterInstruction).registerA == tabRegister &&
            nav[at + 4].opcode == Opcode.CHECK_CAST && (nav[at + 4] as OneRegisterInstruction).registerA == tabRegister &&
            nav[at + 5].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32),
        "Default match tab: unexpected code before the SUMMARY load: ${nav.subList(at, at + 7).map { it.opcode }}",
    )
    assertTrue(nav.branchTarget(at + 3) === nav[at + 6], "if-eqz must land on the stock SUMMARY load")
    assertTrue(nav.branchTarget(at + 5) === nav[at + 7], "goto must land on the stock instruction after the SUMMARY load")
    assertTrue(nav.branchTarget(at - 1) === nav[at + 7], "the stock if-nez (tab passed) must still skip the new code")
    assertEquals(stockNav[stockAt + 1].opcode, nav[at + 7].opcode, "the arguments call follows unchanged")
    assertEquals(stockNav.branchTarget(stockAt - 1)?.opcode, nav[at + 7].opcode, "stock if-nez target")
}

internal fun FlashscoreRun.assertRegistry() {

    val registry = classes.singleOrNull { it.type == "Lapp/template/extension/hevalcontrols/Registry;" }
        ?: error("Registry class not merged")
    val encoded = registry.method("encoded", emptyList()).instructions()
        .mapNotNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
        }
        .singleOrNull { it.startsWith("hevalcontrols-registry:") }
        ?: error("Registry.encoded() was not rewritten")
    for (id in listOf("flashscore.animations_off", "flashscore.animations_fast")) {
        assertTrue(id in encoded, "Patch settings registry has no $id")
    }
    // The registry lists exactly the Flashscore features (any record order: execution order),
    // the betting, polls and news switches among them with their category and restart flag.
    val wantedRegistry = encodeRegistry(
        ANIMATION_FEATURES + listOf(
            BLOCK_MARKETING_NOTIFICATIONS, HIDE_BETTING, HIDE_MATCH_POLLS, HIDE_NEWS, HIDE_TV_LISTINGS, AMOLED_BLACK,
            HIDE_TEAM_LOGOS, KEEP_SCREEN_ON, CLEAN_SHARE_LINKS,
        ) + FLASHSCORE_OPT_IN_FEATURES + SPOILER_FEATURES + COMPETITION_FEATURES + FLASHSCORE_MATCH_TAB_FEATURES.map { it.second },
    ).split('\n')
    val gotRegistry = encoded.split('\n')
    assertTrue(
        gotRegistry.first() == wantedRegistry.first() && gotRegistry.size == wantedRegistry.size &&
            gotRegistry.toSet() == wantedRegistry.toSet(),
        "Registry.encoded() is\n${gotRegistry.joinToString("\n")}\nexpected (any order)\n${wantedRegistry.joinToString("\n")}",
    )
    for (feature in listOf(HIDE_BETTING, HIDE_MATCH_POLLS, HIDE_NEWS, HIDE_TV_LISTINGS, HIDE_TEAM_LOGOS)) {
        assertTrue(feature.restartRequired && feature.default, "${feature.id} must be a restart-required switch that starts on")
    }
    assertEquals("Betting and promotions", HIDE_BETTING.category)
    assertEquals("Match page", HIDE_TV_LISTINGS.category)
    assertEquals("News", HIDE_NEWS.category)
}

internal fun FlashscoreRun.assertDefaults() {
    // Default review (owner 2026-11-23). Registered defaults: the quick-hide switch starts off, the
    // polls and marketing switches stay on. Manager defaults: polls off, marketing on (and Calm),
    // competitions on since 2026-12-27: a patch whose switch starts off is selected, so its row can be found.
    assertEquals(false, HIDE_COMPETITIONS.default, "flashscore.hide_competitions must register off")
    // Every switch that moves the app to its older lists (SpoilerFree.legacyListsWanted) takes a restart.
    for (feature in SPOILER_FEATURES + COMPETITION_FEATURES + FLASHSCORE_OPT_IN_FEATURES) {
        val movesLists = feature.id.substringAfter('.') in setOf("spoiler_free", "hide_competitions", "copy_match", "calendar", "hidden_countries", "hide_finished", "start_times", "hide_names")
        assertTrue(!movesLists || feature.restartRequired, "${feature.id} must ask for a restart")
    }
    assertTrue(HIDE_MATCH_POLLS.default, "flashscore.hide_match_polls must register on")
    assertTrue(BLOCK_MARKETING_NOTIFICATIONS.default && BLOCK_MARKETING_NOTIFICATIONS.calm, "marketing blocker is on and Calm")
    assertEquals(true, hideCompetitionsPatch.default, "Hide competitions Manager default")
    assertEquals(false, hideMatchPollsPatch.default, "Hide match polls Manager default")
    // Hide TV listings (2026-12-15) is opt-in in Manager like the polls switch.
    assertEquals(false, hideTvListingsPatch.default, "Hide TV listings Manager default")
    assertEquals(true, blockMarketingNotificationsPatch.default, "Block marketing notifications Manager default")
    // Keep screen on is selected and registers off (like Sofascore's); the logo switch starts on once its
    // patch is selected, so that patch is opt-in in Manager; the link patch is selected (2026-12-27).
    assertEquals(false, hideTeamLogosPatch.default, "Hide team logos Manager default")
    assertEquals(true, keepScreenOnPatch.default, "Keep screen on Manager default")
    assertEquals(true, cleanSharedLinksPatch.default, "Clean shared links Manager default")
    assertEquals(false, KEEP_SCREEN_ON.default, "flashscore.keep_screen_on must register off")
    assertTrue(CLEAN_SHARE_LINKS.default && !CLEAN_SHARE_LINKS.restartRequired, "flashscore.clean_share_links registers on, live")
    assertEquals("Lists", HIDE_TEAM_LOGOS.category)
    assertEquals(
        setOf(
            "hide_betting", "spoiler_free", "spoiler_notifications", "spoiler_lists", "spoiler_match_page", "spoiler_standings",
            "block_marketing_notifications",
        ).map { "flashscore.$it" }.sorted(),
        (ANIMATION_FEATURES + listOf(BLOCK_MARKETING_NOTIFICATIONS, HIDE_BETTING, HIDE_MATCH_POLLS, HIDE_NEWS, HIDE_TV_LISTINGS) +
            SPOILER_FEATURES + COMPETITION_FEATURES).filter { it.calm }.map { it.id }.sorted(),
        "Flashscore Calm switches",
    )

    // The additions since 2026-12-24 are off (or empty) in Patch settings, selected in Manager and not part of Calm mode.
    for (feature in FLASHSCORE_OPT_IN_FEATURES) assertTrue(!feature.default && !feature.calm, "${feature.id} must register off")
    for (patch in listOf(
        hideFinishedMatchesPatch, showMatchesByStartTimePatch, hideCompetitionTypesPatch, hideCompetitionsByNamePatch, quietHoursPatch, twelveHourTimePatch,
        flashscoreDateOrderPatch, copyMatchDetailsPatch, addToCalendarPatch, hideLineupRatingsPatch, separateAlertTypesPatch,
        app.template.patches.flashscore.misc.news.hideNewsWordsPatch,
    )) assertEquals(true, patch.default, "${patch.name} Manager default")
}
