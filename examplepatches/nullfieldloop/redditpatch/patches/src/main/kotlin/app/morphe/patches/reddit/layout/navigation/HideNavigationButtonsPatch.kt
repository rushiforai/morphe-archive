/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.insns
import app.morphe.patches.reddit.shared.methodRef
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import app.morphe.patches.reddit.shared.referencesType
import app.morphe.patches.reddit.shared.setExtensionString
import app.morphe.patches.reddit.shared.usesField
import app.morphe.patches.reddit.shared.usesString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val DEVPLATFORM_REPOSITORY_PACKAGE = "Lcom/reddit/devplatform/data/repository/"
internal const val ANSWERS_PREFS = "Lcom/reddit/answers/data/preferences/a;"
internal const val BOTTOM_NAV_CLICK_HANDLER = "Lcom/reddit/launch/bottomnav/b;"
internal const val RIF_BOTTOM_TOOLBAR_HELPER = "Lapp/morphe/extension/reddit/RifBottomToolbarHelper;"
internal const val SESSION_MODE = "Lcom/reddit/session/mode/common/SessionMode;"

/**
 * Reddit's Compose bottom bar, found by shape because its classes are obfuscated differently per build
 * (build 2649050 / 2649001): the tab model `hl6` / `jl6` (BottomNavTabUiModel), the tab factory `v7a0` / `w7a0`
 * that holds one template per tab and builds the visible list in `a(Z)`, and the `m0(Iterable)` call (`a57` /
 * another grab-bag class) that freezes that list.
 */
internal data class BottomNavTargets(
    val tabModel: String,
    val factoryClass: ClassDef,
    val buildTabs: Method,
    val freezeCallIndex: Int,
    val freezeCall: MethodReference,
)

internal fun resolveBottomNavTargets(classes: Collection<ClassDef>): BottomNavTargets {
    val clickHandler = classes.firstOrNull { it.type == BOTTOM_NAV_CLICK_HANDLER }
        ?: throw PatchException("Missing bottom nav click handler: $BOTTOM_NAV_CLICK_HANDLER")
    val tabModel = clickHandler.fields.singleOrNull { it.name == "b" }?.type
        ?: throw PatchException("Missing tab model field b in $BOTTOM_NAV_CLICK_HANDLER")

    val factories = classes.filter { cls ->
        cls.fields.count { it.type == tabModel } >= 6 && cls.fields.any { it.type == SESSION_MODE } &&
            cls.methods.any { it.name == "a" && it.params == listOf("Z") }
    }
    val factoryClass = factories.singleOrNull()
        ?: throw PatchException("Expected one bottom nav tab factory for $tabModel, found ${factories.map { it.type }}")
    val buildTabs = factoryClass.methods.single { it.name == "a" && it.params == listOf("Z") }

    val insns = buildTabs.insns
    val freezeCallIndex = insns.indexOfLast { insn ->
        insn.opcode == Opcode.INVOKE_STATIC && methodRef(insn)?.let {
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;") &&
                it.returnType == buildTabs.returnType
        } == true
    }
    if (freezeCallIndex < 0 || freezeCallIndex + 2 >= insns.size || insns[freezeCallIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Could not find the tab list freeze call in ${factoryClass.type}->a(Z)")
    }
    return BottomNavTargets(tabModel, factoryClass, buildTabs, freezeCallIndex, methodRef(insns[freezeCallIndex])!!)
}

internal data class HideNavigationTargets(
    val gamesTabEligible: Method,
    val gamesDrawerEligible: Method,
    val answersPrefWrite: Method,
)

internal fun resolveHideNavigationTargets(classes: Collection<ClassDef>): HideNavigationTargets {
    val byType = classes.associateBy { it.type }

    // The Games tab eligibility repository (devplatform repository `d`), found by its preference keys. Its
    // eligibility check is the one (J)Z method: c in 2026.49.0 and 2026.50.0, b in 2026.51.0.
    val gamesRepos = classes.filter { cls ->
        cls.type.startsWith(DEVPLATFORM_REPOSITORY_PACKAGE) &&
            cls.methods.any { it.usesString("devvit_games_tab") } &&
            cls.methods.any { it.usesString("is_eligible_") }
    }
    val gamesRepo = gamesRepos.singleOrNull()
        ?: throw PatchException("Expected one games eligibility repo, found ${gamesRepos.map { it.type }}")
    val gamesTabEligible = gamesRepo.methods.singleOrNull { it.params == listOf("J") && it.returnType == "Z" }
        ?: throw PatchException("Expected unique games eligibility method in ${gamesRepo.type}")

    // The Devvit data repository (devplatform repository `g`), found by its log tag. Its one ()Z method is the
    // games drawer flag.
    val devvitRepos = classes.filter { cls ->
        cls.type.startsWith(DEVPLATFORM_REPOSITORY_PACKAGE) &&
            cls.methods.any { it.usesString("devplat-custompost-devvitdatarepository") }
    }
    val devvitRepo = devvitRepos.singleOrNull()
        ?: throw PatchException("Expected one Devvit data repo, found ${devvitRepos.map { it.type }}")
    val gamesDrawerEligible = devvitRepo.methods.singleOrNull { it.params.isEmpty() && it.returnType == "Z" }
        ?: throw PatchException("Expected unique Devvit games flag method in ${devvitRepo.type}")

    val answersPrefs = byType[ANSWERS_PREFS]
        ?: throw PatchException("Missing Reddit Answers prefs: $ANSWERS_PREFS")
    val answersPrefWrite = answersPrefs.methods.singleOrNull {
        it.name == "a" && it.params == listOf("Ljava/lang/String;") && it.returnType == "V"
    } ?: throw PatchException("Expected unique Reddit Answers prefs method in $ANSWERS_PREFS")

    return HideNavigationTargets(gamesTabEligible, gamesDrawerEligible, answersPrefWrite)
}

internal const val HOME_FEED_SCREEN = "Lcom/reddit/feeds/home/impl/ui/HomeFeedScreen;"
internal const val ON_FEED_REFRESH = "Lcom/reddit/feeds/ui/events/OnFeedRefresh;"
internal const val HOME_PAGER_SCROLL_TO_TOP =
    "Lcom/reddit/feedslegacy/switcher/impl/homepager/compose/HomePagerScreen\$HomePagerRevamped\$onScrollToTop\$1\$1\$1;"

/**
 * How the Refresh button reloads the feed the way Reddit's own "back to top and refresh" does:
 * HomePagerScreen's current-feed getter (`L5` in 2649050), which Home's scroll-to-top coroutine uses, and the feed
 * screens' scroll-to-top-and-refresh method (`u1` in 2649050), which sends a manual OnFeedRefresh. Home, Popular,
 * Latest, News and Following all implement it through the same interface, so one name works for each.
 */
internal data class FeedRefreshTargets(
    val homePagerOnAttach: Method,
    val currentFeedGetter: String,
    val feedRefresh: String,
)

internal fun resolveFeedRefreshTargets(classes: Collection<ClassDef>): FeedRefreshTargets {
    val byType = classes.associateBy { it.type }

    val scrollToTop = byType[HOME_PAGER_SCROLL_TO_TOP]
        ?: throw PatchException("Missing Home scroll-to-top coroutine: $HOME_PAGER_SCROLL_TO_TOP")
    val getter = scrollToTop.methods.asSequence().flatMap { it.insns.asSequence() }.mapNotNull { methodRef(it) }
        .firstOrNull { it.definingClass == HOME_PAGER_SCREEN && it.parameterTypes.isEmpty() && it.returnType == BASE_SCREEN }
        ?: throw PatchException("Missing HomePagerScreen current-feed getter in $HOME_PAGER_SCROLL_TO_TOP")

    val homeFeed = byType[HOME_FEED_SCREEN] ?: throw PatchException("Missing HomeFeedScreen: $HOME_FEED_SCREEN")
    val refreshes = homeFeed.methods.filter { m ->
        m.params.isEmpty() && m.returnType == "V" && m.referencesType(ON_FEED_REFRESH) &&
            m.usesField("Lcom/reddit/feeds/ui/events/FeedRefreshType;", "REFRESH_HOME_BACK_TO_TOP")
    }
    val refresh = refreshes.singleOrNull()
        ?: throw PatchException("Expected one back-to-top refresh in $HOME_FEED_SCREEN, found ${refreshes.map { it.name }}")
    // It must come from an interface the feed screens share, or other feeds wouldn't have it under this name.
    val shared = homeFeed.interfaces.any { iface ->
        byType[iface]?.methods?.any { it.name == refresh.name && it.params.isEmpty() && it.returnType == "V" } == true
    }
    if (!shared) throw PatchException("$HOME_FEED_SCREEN->${refresh.name}() is not an interface method")

    return FeedRefreshTargets(resolveHomePagerOnAttach(classes), getter.name, refresh.name)
}

@Suppress("unused")
val hideNavigationButtonsPatch = patch(
    name = "Hide navigation clutter",
    description = "Hides the Games tab and Reddit Answers, and adds RIF-style Refresh and Incognito buttons to the " +
        "bottom bar (the buttons can be switched off in redditpatch settings).",
    default = true,
) {
    category("Layout")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val targets = resolveHideNavigationTargets(allClasses())
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """.trimIndent()
        mutable(targets.gamesTabEligible).addInstructions(0, returnFalse)
        mutable(targets.gamesDrawerEligible).addInstructions(0, returnFalse)
        mutable(targets.answersPrefWrite).addInstructions(0, "return-void")

        // The Refresh button reloads the current Home feed through Reddit's own back-to-top refresh.
        val refresh = resolveFeedRefreshTargets(allClasses())
        setExtensionString(RIF_BOTTOM_TOOLBAR_HELPER, "currentFeedMethodName", refresh.currentFeedGetter)
        setExtensionString(RIF_BOTTOM_TOOLBAR_HELPER, "feedRefreshMethodName", refresh.feedRefresh)
        mutable(refresh.homePagerOnAttach).addInstructions(
            0,
            "invoke-static { p0 }, $RIF_BOTTOM_TOOLBAR_HELPER->onHomePagerAttached(Ljava/lang/Object;)V",
        )

        val nav = resolveBottomNavTargets(allClasses())

        // 1. Capture the native bottom nav tab factory at constructor exit to build native Compose Refresh and Anon
        //    tabs using Reddit's own icons & labels.
        val tabFactoryClass = mutableClassDefBy(nav.factoryClass.type)
        val tabFactoryInit = tabFactoryClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Could not find constructor in ${nav.factoryClass.type}")
        val initReturns = tabFactoryInit.implementation?.instructions?.toList().orEmpty()
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
        for (retIdx in initReturns.asReversed()) {
            tabFactoryInit.addInstructions(
                retIdx,
                """
                    invoke-static/range { p0 .. p0 }, $RIF_BOTTOM_TOOLBAR_HELPER->onTabFactoryCreated(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        // 2. Customize the native tab list inside the factory's a(Z) right after it is frozen, then freeze it
        //    again, so Reddit's own Compose bottom toolbar renders [Home, Refresh, Anon, Inbox].
        val buildTabsMethod = mutable(nav.buildTabs)
        val buildInsns = buildTabsMethod.implementation!!.instructions.toList()
        val listReg = (buildInsns[nav.freezeCallIndex] as FiveRegisterInstruction).registerC
        val retReg = (buildInsns[nav.freezeCallIndex + 1] as OneRegisterInstruction).registerA
        val freeze = nav.freezeCall
        // Insert at freezeCallIndex + 2 (after the loop's branch target on the call) so the loop exit never jumps
        // over our customization hook.
        buildTabsMethod.addInstructions(
            nav.freezeCallIndex + 2,
            """
                invoke-static { v$listReg }, $RIF_BOTTOM_TOOLBAR_HELPER->customizeBottomNavTabs(Ljava/util/List;)V
                invoke-static { v$listReg }, ${freeze.definingClass}->${freeze.name}(Ljava/lang/Iterable;)${freeze.returnType}
                move-result-object v$retReg
            """.trimIndent(),
        )

        // 3. Intercept native Compose bottom nav clicks in com.reddit.launch.bottomnav.b.invoke()
        //    so tapping Refresh or Anon runs our action and returns Unit.INSTANCE.
        val clickHandlerClass = mutableClassDefBy(BOTTOM_NAV_CLICK_HANDLER)
        val invokeMethod = clickHandlerClass.methods.firstOrNull {
            it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Could not find invoke()Ljava/lang/Object; in $BOTTOM_NAV_CLICK_HANDLER")
        invokeMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, $BOTTOM_NAV_CLICK_HANDLER->b:${nav.tabModel}
                invoke-static { v0 }, $RIF_BOTTOM_TOOLBAR_HELPER->handleNativeTabClick(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :continue_nav_click
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
                :continue_nav_click
                nop
            """.trimIndent(),
        )
    }
}
