/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patches.reddit.ad.resolveHideAdsTargets
import app.morphe.patches.reddit.layout.clutter.resolveHideClutterTargets
import app.morphe.patches.reddit.layout.density.resolveListingViewModeToEnum
import app.morphe.patches.reddit.layout.filter.resolveListingConstructor
import app.morphe.patches.reddit.layout.media.resolveDisableAutoplayTargets
import app.morphe.patches.reddit.layout.navigation.resolveBottomNavTargets
import app.morphe.patches.reddit.layout.navigation.resolveDisableAutoRefreshTargets
import app.morphe.patches.reddit.layout.navigation.resolveFeedRefreshTargets
import app.morphe.patches.reddit.layout.navigation.resolveHideNavigationTargets
import app.morphe.patches.reddit.layout.navigation.resolveHomePagerOnAttach
import app.morphe.patches.reddit.layout.navigation.resolveRAllSidebarTargets
import app.morphe.patches.reddit.layout.navigation.resolveRestoreRAllTargets
import app.morphe.patches.reddit.misc.incognito.resolveIncognitoForegroundCheck
import app.morphe.patches.reddit.misc.incognito.resolveIncognitoTransitionSheetCheck
import app.morphe.patches.reddit.misc.incognito.resolvePersistentIncognitoTargets
import app.morphe.patches.reddit.misc.incognito.resolveQuickIncognitoToggleTargets
import app.morphe.patches.reddit.misc.incognito.resolveSessionDispatch
import app.morphe.patches.reddit.misc.incognito.resolveSessionEventFactory
import app.morphe.patches.reddit.misc.incognito.resolveSessionEventNames
import app.morphe.patches.reddit.misc.incognito.resolveSessionManager
import app.morphe.patches.reddit.misc.settings.resolveApplicationOnCreate
import app.morphe.patches.reddit.misc.tracking.resolveDisableTelemetryTargets
import app.morphe.patches.reddit.misc.tracking.resolveShareLinkTarget
import com.android.tools.smali.dexlib2.iface.ClassDef
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Every resolver must find its target in both Reddit 2026.49.0 builds, in 2026.50.0 and in 2026.51.0, which are all
 * obfuscated differently.
 * The expected names show what each lookup lands on, so a resolver that drifts to the wrong method fails here.
 */
class BuildCompatibilityTest {
    private data class Expected(
        val previewAutoplayClass: String,
        val autoRefresh: String,
        val incognitoState: String,
        val tabModel: String,
        val tabFactory: String,
        val onTabSelected: String,
        val buildTabs: String,
        val selectTabById: String,
        val sessionEventFactory: String,
        val incognitoToggle: String,
        val gamesSection: String,
        val homePagerOnAttach: String,
        val sessionManager: String,
        val enterIncognitoBuilder: String,
        val sidebarRowClass: String,
        val sidebarOnItemClick: String,
        val loginBuilder: String,
        val nuxController: String,
        val nuxShow: String,
        val gamesTabEligible: String,
        val currentFeedGetter: String,
        val feedRefresh: String,
    )

    @Test
    fun `resolvers match build 2649050`() = check(
        RedditApkmTestFixture.loadClasses(RedditApkmTestFixture.BUILD_2649050),
        Expected(
            "Lyed0;", "i", "Lo6r;", "Lhl6;", "Lv7a0;", "k", "n", "Z5", "Ltko0;",
            "O", "V", "U3", "Lcom/reddit/session/h;", "d",
            "Lrkl;", "e", "e", "Lcom/reddit/incognito/nux/f;", "i", "c", "L5", "u1",
        ),
    )

    @Test
    fun `resolvers match build 2649001`() = check(
        RedditApkmTestFixture.loadClasses(RedditApkmTestFixture.BUILD_2649001),
        Expected(
            "Ljoo;", "j", "Lc6r;", "Ljl6;", "Lw7a0;", "l", "o", "Q5", "Lelo0;",
            "O", "V", "U3", "Lcom/reddit/session/h;", "d",
            "Likl;", "e", "e", "Lcom/reddit/incognito/nux/f;", "i", "c", "I5", "u1",
        ),
    )

    @Test
    fun `resolvers match build 2650001`() = check(
        RedditApkmTestFixture.loadClasses(RedditApkmTestFixture.BUILD_2650001),
        Expected(
            "Lzic;", "j", "Lher;", "Lon6;", "Luja0;", "l", "t", "g6", "Lt0p0;",
            "P", "U", "b4", "Lcom/reddit/session/i;", "b",
            "Ljpl;", "e", "e", "Lcom/reddit/incognito/nux/f;", "i", "c", "S5", "z1",
        ),
    )

    @Test
    fun `resolvers match build 2651001`() = check(
        RedditApkmTestFixture.loadClasses(RedditApkmTestFixture.BUILD_2651001),
        Expected(
            "Lrg7;", "j", "Lcdr;", "Lco6;", "Lema0;", "n", "u", "i6", "Lt0p0;",
            "P", "U", "a4", "Lcom/reddit/session/i;", "f",
            "Lfpl;", "e", "g", "Lcom/reddit/incognito/nux/e;", "h", "b", "U5", "y1",
        ),
    )

    private fun check(classes: List<ClassDef>, expected: Expected) {
        // Resolvers that look up stable names must still work.
        resolveHideAdsTargets(classes)
        resolveShareLinkTarget(classes)
        resolveDisableTelemetryTargets(classes)
        val nux = resolveQuickIncognitoToggleTargets(classes)
        assertEquals(expected.nuxController, nux.nuxController.type)
        assertEquals("e", nux.nuxEligible.name)
        assertEquals(expected.nuxShow, nux.nuxShow.name)
        val hideNav = resolveHideNavigationTargets(classes)
        assertEquals("Lcom/reddit/devplatform/data/repository/d;", hideNav.gamesTabEligible.definingClass)
        assertEquals(expected.gamesTabEligible, hideNav.gamesTabEligible.name)
        assertEquals("Lcom/reddit/devplatform/data/repository/g;", hideNav.gamesDrawerEligible.definingClass)
        assertEquals("f", hideNav.gamesDrawerEligible.name)
        resolveListingViewModeToEnum(classes)
        resolveApplicationOnCreate(classes)
        resolveListingConstructor(classes)

        assertEquals(expected.previewAutoplayClass, resolveDisableAutoplayTargets(classes).previewAutoplayGetter.definingClass)
        assertEquals(expected.autoRefresh, resolveDisableAutoRefreshTargets(classes).homePagerAutoRefresh.name)
        assertEquals(expected.incognitoState, resolveIncognitoForegroundCheck(classes).definingClass)

        val nav = resolveBottomNavTargets(classes)
        assertEquals(expected.tabModel, nav.tabModel)
        assertEquals(expected.tabFactory, nav.factoryClass.type)
        assertEquals(nav.buildTabs.returnType, nav.freezeCall.returnType)

        val rAll = resolveRestoreRAllTargets(classes)
        assertEquals(expected.onTabSelected, rAll.onTabSelected.name)
        assertEquals(expected.buildTabs, rAll.buildTabs.name)
        assertEquals(expected.selectTabById, rAll.selectTabById.name)

        assertEquals(expected.sessionEventFactory, resolveSessionEventFactory(classes).type)

        assertEquals(expected.incognitoToggle, resolvePersistentIncognitoTargets(classes).toggleMethod.name)
        assertEquals(expected.gamesSection, resolveHideClutterTargets(classes).buildGamesSection.name)
        assertEquals(expected.homePagerOnAttach, resolveHomePagerOnAttach(classes).name)
        val sessionManager = resolveSessionManager(classes)
        assertEquals(expected.sessionManager, sessionManager.type)
        assertEquals("D", resolveSessionDispatch(classes, sessionManager).name)
        val events = resolveSessionEventNames(classes)
        assertEquals(expected.enterIncognitoBuilder, events.enterIncognito)
        assertEquals(expected.loginBuilder, events.login)

        val refresh = resolveFeedRefreshTargets(classes)
        assertEquals(expected.homePagerOnAttach, refresh.homePagerOnAttach.name)
        assertEquals(expected.currentFeedGetter, refresh.currentFeedGetter)
        assertEquals(expected.feedRefresh, refresh.feedRefresh)

        val sheetCheck = resolveIncognitoTransitionSheetCheck(classes)
        assertEquals("Lcom/reddit/incognito/data/d;", sheetCheck.definingClass)
        assertEquals("a", sheetCheck.name)

        val sidebar = resolveRAllSidebarTargets(classes)
        assertEquals(expected.sidebarRowClass, sidebar.rowConstructor.definingClass)
        assertEquals(expected.sidebarOnItemClick, sidebar.onItemClick.name)
    }
}
