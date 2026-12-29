/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 837bac40e (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * The category pages, bottom rows, Tap to apply changes and Reset to defaults checked here follow
 * HushGram's settings screen (https://github.com/SysAdminDoc/HushGram, GPL-3.0).
 */
package app.morphe.extension.hushthreads.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.SwitchPreference;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.FailingStore;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.ReopenSettingsAfterRestart;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

/** Exercises the actual dialog host and its filtered view of the original preference model. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class SettingsNavigationTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushThreadsPreferenceFragment page;

    @Before public void open() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PauseForTests.resume();
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
    }

    @After public void close() {
        controller.close();
        PatchFamily.inBuildForTests = null;
        Settings.HIDE_ADS.resetToDefault();
        Settings.SANITIZE_SHARING_LINKS.resetToDefault();
        Settings.BLOCK_RETURN_REFRESH.resetToDefault();
        Settings.RETURN_REFRESH_NO_LIMIT.resetToDefault();
        Settings.EXACT_POST_TIMES.resetToDefault();
        Settings.EXACT_POST_TIMES_KEEP_SHORT.resetToDefault();
        Settings.HIDE_REPOSTS.resetToDefault();
        app.morphe.extension.hushthreads.ads.RepostSettings.ACCOUNTS.resetToDefault();
        app.morphe.extension.hushthreads.misc.ShareDomain.DOMAIN.resetToDefault();
        Settings.PURE_BLACK.resetToDefault();
        Settings.SAVE_POST_LIKES.resetToDefault();
        Settings.HIDE_INSTAGRAM_BUTTON.resetToDefault();
        Settings.HIDE_GHOST_POST_BUBBLES.resetToDefault();
        BaseSettings.PAUSED.resetToDefault();
        BaseSettings.DEBUG.resetToDefault();
        BaseSettings.RISK_NOTICE_DISMISSED.resetToDefault();
        org.robolectric.RuntimeEnvironment.getApplication()
                .getSharedPreferences(SettingsNavigation.VIEW_STORE, Context.MODE_PRIVATE).edit().clear().commit();
        ReopenSettingsAfterRestart.setRestarterForTests(null);
        AbstractPreferenceFragment.restartPending.clear();
        PauseForTests.resume();
    }

    /**
     * The main page with nothing paused or waiting: five group names over the eleven categories,
     * then Report a problem, Show all settings as a list, Show categories as a grid, Export and
     * Import, If your account gets suspended, Support HushThreads and the build line.
     */
    private static final int HOME_ROWS = 24;

    /** The Comments link says what its page holds, as Privacy's and Downloads' do. */
    @Test public void theCommentsLinkSaysWhatItsPageHolds() {
        Preference link = (Preference) list().getItemAtPosition(position("section_Comments"));
        assertEquals("Spam replies by words or links", String.valueOf(link.getSummary()));
    }

    /**
     * Each category opens a page of its own: its tile and name, its rows as they are in the model,
     * Reset to defaults last when it has a switch that can go back. Back returns to the main page.
     */
    @Test public void homeAndEveryCategoryAreReachableWithoutRemovingTheModel() {
        assertNotNull(page.navigation);
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(11, page.sections().size());
        int total = page.getPreferenceScreen().getRootAdapter().getCount();
        Map<String, Object> before = savedValues();
        assertFalse(titles().contains("More settings"));
        assertFalse("the card shows with nothing to say", titles().contains("HushThreads is on"));
        for (Preference section : page.sections()) {
            // Links keep their route ids when a section's title is translated.
            String id = page.navigation.sectionId(section);
            String key = "section_" + id;
            assertTrue("missing link " + id, contains(key));
            tap(key);
            assertEquals(id, page.navigation.route());
            Preference hero = (Preference) list().getItemAtPosition(0);
            assertTrue(id + " doesn't start with its name", hero instanceof SettingsNavigation.Hero);
            assertEquals(String.valueOf(section.getTitle()), String.valueOf(hero.getTitle()));
            int children = ((PreferenceCategory) section).getPreferenceCount();
            for (int child = 0; child < children; child++) {
                assertTrue("the visible row is a copy in " + id,
                        list().getItemAtPosition(child + 1) == ((PreferenceCategory) section).getPreference(child));
            }
            boolean reset = contains(SettingsNavigation.RESET);
            if (reset) assertEquals(id, list().getCount() - 1, position(SettingsNavigation.RESET));
            assertEquals(id, 1 + children + (reset ? 1 : 0), list().getCount());
            assertFalse("a main page row on " + id, contains(SettingsNavigation.REPORT));
            assertEquals(total, page.getPreferenceScreen().getRootAdapter().getCount());
            assertNotNull(page.findPreference(Settings.HIDE_ADS.key));
            assertCategoryToolbar(String.valueOf(section.getTitle()));
            assertTrue(page.navigation.back());
            assertEquals("", page.navigation.route());
            assertEquals(HOME_ROWS, list().getCount());
            assertMainToolbar();
        }
        page.navigation.navigate("Feed");
        assertTrue("Feed has no Reset to defaults", contains(SettingsNavigation.RESET));
        page.navigation.navigate("");
        assertEquals(before, savedValues());
        assertFalse(page.navigation.back());
    }

    /**
     * The categories sit under five names, each on a coloured 30 dp tile, and the main page's own
     * rows follow: Report a problem orange, the list and grid views grey, Export and Import green,
     * If your account gets suspended red and Support HushThreads pink, over the build line.
     */
    @Test public void theMainPageGroupsItsCategoriesAndEndsWithItsOwnRows() {
        Object[][] expected = {
                {"Privacy"}, {"section_Privacy", CategoryTiles.INDIGO},
                {"Content"}, {"section_Feed", CategoryTiles.CYAN}, {"section_Comments", CategoryTiles.CYAN},
                {"section_Posts", CategoryTiles.PURPLE}, {"section_Links", CategoryTiles.TEAL},
                {"Media and storage"}, {"section_Downloads", CategoryTiles.GREEN},
                {"Look"}, {"section_Appearance", CategoryTiles.INDIGO},
                {"App"}, {"section_Updates", CategoryTiles.TEAL}, {"section_Set when you patched", CategoryTiles.PURPLE},
                {"section_Pause, backup and diagnostics", CategoryTiles.GREEN}, {"section_About", CategoryTiles.INDIGO},
                {SettingsNavigation.REPORT, CategoryTiles.ORANGE}, {SettingsNavigation.LIST_TOGGLE, CategoryTiles.GREY},
                {SettingsNavigation.GRID_TOGGLE, CategoryTiles.GREY},
        };
        for (int i = 0; i < expected.length; i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (expected[i].length == 1) {
                assertTrue(i + " isn't a group's name: " + row.getTitle(), row instanceof SettingsNavigation.GroupLabel);
                assertEquals(expected[i][0], String.valueOf(row.getTitle()));
            } else {
                assertEquals(expected[i][0], row.getKey());
                assertEquals(row.getKey(), ((Integer) expected[i][1]).intValue(), CategoryTiles.color(row));
            }
        }
        int at = expected.length;
        for (Preference backup : page.backupRows()) {
            assertTrue(backup.getKey() + " isn't with the bottom rows", backup == list().getItemAtPosition(at++));
            assertEquals(CategoryTiles.GREEN, CategoryTiles.color(backup));
        }
        Preference suspended = (Preference) list().getItemAtPosition(at++);
        assertEquals(SettingsNavigation.SUSPENDED, suspended.getKey());
        assertEquals("If your account gets suspended", String.valueOf(suspended.getTitle()));
        assertEquals(CategoryTiles.RED, CategoryTiles.color(suspended));
        Preference support = (Preference) list().getItemAtPosition(at++);
        assertEquals(HushThreadsPreferenceFragment.SUPPORT, support.getKey());
        assertEquals(CategoryTiles.PINK, CategoryTiles.color(support));
        assertEquals("the build line isn't last", HOME_ROWS - 1, at);
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(30, CategoryTiles.TILE_DP);

        // On their own page Export and Import wear line icons like the rows around them.
        page.navigation.navigate("Pause, backup and diagnostics");
        for (Preference backup : page.backupRows()) {
            assertTrue(contains(backup.getKey()));
            assertEquals(0, CategoryTiles.color(backup));
        }
        page.navigation.navigate("");
        for (Preference backup : page.backupRows()) assertEquals(CategoryTiles.GREEN, CategoryTiles.color(backup));
    }

    /**
     * Support HushThreads is the last row over the build line, a name with no line under it whose
     * tap opens the Ko-fi page in a browser of its own. With no browser a tip names the address and
     * Threads keeps running.
     */
    @Test public void supportIsTheLastRowAndOpensTheProjectPage() {
        Map<String, Object> before = savedValues();
        int count = list().getCount();
        Preference row = (Preference) list().getItemAtPosition(count - 2);
        assertEquals(HushThreadsPreferenceFragment.SUPPORT, row.getKey());
        assertEquals("Support HushThreads", String.valueOf(row.getTitle()));
        assertNull("the Support row carries a line under its name", row.getSummary());
        assertTrue(list().getAdapter().isEnabled(count - 2));

        tap(HushThreadsPreferenceFragment.SUPPORT);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertEquals("https://ko-fi.com/X8K126YVER", started.getDataString());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue("the page would open inside Threads' task", (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertNull(started.getComponent());
        assertEquals("the tap changed the page", count, list().getCount());

        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(true);
        tap(HushThreadsPreferenceFragment.SUPPORT);
        assertEquals("No app on this phone can open the link. The address is " + L10n.isolate("ko-fi.com/X8K126YVER") + ".",
                ShadowToast.getTextOfLatestToast());
        assertFalse(controller.get().isFinishing());
        assertEquals(before, savedValues());
    }

    /** Report a problem, at the foot of the main page, opens GitHub's bug form with the versions and switches filled in. */
    @Test public void reportAProblemOpensAFilledInGitHubForm() throws Exception {
        Map<String, Object> before = savedValues();
        assertEquals("Report a problem isn't first after the categories",
                position("section_About") + 1, position(SettingsNavigation.REPORT));
        tap(SettingsNavigation.REPORT);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        String url = started.getDataString();
        assertTrue(url, url.startsWith("https://github.com/SysAdminDoc/HushThreads/issues/new?template=bug_report.yml&"));
        assertTrue(url, url.length() <= app.morphe.extension.shared.settings.preference.ReportProblem.MAX_LENGTH);
        String decoded = java.net.URLDecoder.decode(url, "UTF-8");
        assertTrue(decoded, decoded.contains("&versions=HushThreads "));
        assertTrue(decoded, decoded.contains(" on Threads "));
        assertTrue(decoded, decoded.contains("&device="));
        assertTrue(decoded, decoded.contains("What happened:"));
        assertTrue(decoded, decoded.contains("What I expected:"));
        // Hide ads starts on, Hide screenshots from Threads starts off.
        assertTrue(decoded, decoded.contains("&additional_context=Switches on: "));
        assertTrue(decoded, decoded.contains("Hide ads"));
        assertFalse(decoded, decoded.contains("Hide screenshots from Threads"));
        assertEquals(before, savedValues());

        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(true);
        tap(SettingsNavigation.REPORT);
        assertEquals("No app on this phone can open the link. The address is "
                + L10n.isolate("github.com/SysAdminDoc/HushThreads/issues") + ".", ShadowToast.getTextOfLatestToast());
        assertFalse(controller.get().isFinishing());
    }

    /**
     * If your account gets suspended opens where it is: four steps and a link to Threads' help
     * page, which a tap opens in a browser. A screen reader hears whether it's open, and can open
     * or fold it.
     */
    @Test public void ifYourAccountGetsSuspendedOpensInPlace() {
        Map<String, Object> before = savedValues();
        Preference suspended = (Preference) list().getItemAtPosition(position(SettingsNavigation.SUSPENDED));
        assertEquals("What to do and how to appeal", String.valueOf(suspended.getSummary()));
        assertFalse(contains(SettingsNavigation.SUSPENDED_HELP));
        tap(SettingsNavigation.SUSPENDED);
        assertTrue(page.navigation.suspendedOpen());
        assertEquals("", page.navigation.route());
        assertEquals(HOME_ROWS + 5, list().getCount());
        int at = position(SettingsNavigation.SUSPENDED);
        assertEquals("It may ask for a video selfie or a photo of your ID. That's Meta's normal check.",
                String.valueOf(((Preference) list().getItemAtPosition(at + 2)).getSummary()));
        assertEquals("When you're back in, turn off the switches marked with a red ! if you'd rather not risk it again.",
                String.valueOf(((Preference) list().getItemAtPosition(at + 4)).getSummary()));
        assertEquals(at + 5, position(SettingsNavigation.SUSPENDED_HELP));
        assertFalse("a step takes a tap", list().getAdapter().isEnabled(at + 1));

        tap(SettingsNavigation.SUSPENDED_HELP);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertEquals("https://help.instagram.com/494292066734215", started.getDataString());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(true);
        tap(SettingsNavigation.SUSPENDED_HELP);
        assertEquals("No app on this phone can open the link. The address is "
                + L10n.isolate("help.instagram.com/494292066734215") + ".", ShadowToast.getTextOfLatestToast());
        assertFalse(controller.get().isFinishing());

        layout(dialog.getView());
        list().setSelection(position(SettingsNavigation.SUSPENDED));
        layout(dialog.getView());
        View row = visibleRow(SettingsNavigation.SUSPENDED);
        AccessibilityNodeInfo open = row.createAccessibilityNodeInfo();
        assertEquals(android.widget.Button.class.getName(), String.valueOf(open.getClassName()));
        assertEquals("Expanded", String.valueOf(open.getStateDescription()));
        assertTrue(open.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE));
        assertFalse(open.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND));
        assertTrue(row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_COLLAPSE, null));
        assertFalse(page.navigation.suspendedOpen());
        assertEquals(HOME_ROWS, list().getCount());
        layout(dialog.getView());
        AccessibilityNodeInfo folded = visibleRow(SettingsNavigation.SUSPENDED).createAccessibilityNodeInfo();
        assertEquals("Collapsed", String.valueOf(folded.getStateDescription()));
        assertTrue(folded.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND));
        assertEquals(before, savedValues());
    }

    /**
     * About your account sits under the bar on the main page only, with the red ! and a Got it
     * that takes it away for good.
     */
    @Test public void theRiskNoticeStaysOnTheMainPageUntilGotIt() {
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        assertNotNull("no About your account notice", notice);
        assertEquals(View.VISIBLE, notice.getVisibility());
        assertTrue(allText(notice).contains("About your account"));
        assertTrue(allText(notice).contains("Meta can see the switches with a red !"));
        page.navigation.navigate("Privacy");
        assertEquals("the notice showed on a category page", View.GONE, notice.getVisibility());
        page.navigation.navigate("");
        assertEquals(View.VISIBLE, notice.getVisibility());

        TextView gotIt = dialog.getView().findViewWithTag(SettingsDialog.RISK_GOT_IT);
        assertEquals("Got it", gotIt.getText().toString());
        assertEquals(android.widget.Button.class.getName(), String.valueOf(gotIt.createAccessibilityNodeInfo().getClassName()));
        assertTrue(gotIt.performClick());
        assertEquals(View.GONE, notice.getVisibility());
        assertTrue(BaseSettings.RISK_NOTICE_DISMISSED.savedValue());
        assertEquals("Got it changed the list", HOME_ROWS, list().getCount());
        recreate();
        assertEquals(View.GONE, dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE).getVisibility());
        page.navigation.navigate("Feed");
        page.navigation.navigate("");
        assertEquals(View.GONE, dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE).getVisibility());
    }

    private static String allText(View view) {
        StringBuilder text = new StringBuilder();
        if (view instanceof TextView) text.append(((TextView) view).getText()).append('\n');
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) text.append(allText(group.getChildAt(i)));
        }
        return text.toString();
    }

    @Test public void categoryClickChangesOnlyTheSettingWhoseRowWasTapped() {
        assertTrue(page.navigation.open(page.findPreference(Settings.SANITIZE_SHARING_LINKS.key)));
        assertEquals("Privacy", page.navigation.route());
        assertTrue(Settings.SANITIZE_SHARING_LINKS.savedValue());
        tap(Settings.SANITIZE_SHARING_LINKS.key);
        assertFalse(Settings.SANITIZE_SHARING_LINKS.savedValue());
        assertTrue(Settings.DISABLE_ANALYTICS.savedValue());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    /**
     * Under a category page's search, a chip per category goes straight to another one, the open
     * one outlined. The main page and search results have none, and a link to a setting opens the
     * page it's on.
     */
    @Test public void theChipsAndSettingLinksGoStraightToAnotherPage() {
        Map<String, Object> before = savedValues();
        View strip = dialog.getView().findViewWithTag(CategoryStrip.TAG);
        assertNotNull("no chip strip", strip);
        assertEquals(View.GONE, strip.getVisibility());
        page.navigation.navigate("Feed");
        assertEquals(View.VISIBLE, strip.getVisibility());
        assertEquals("Feed", ((CategoryStrip) strip).shown());
        for (Preference section : page.sections()) {
            assertNotNull("no chip for " + section.getTitle(),
                    strip.findViewWithTag(CategoryStrip.CHIP + page.navigation.sectionId(section)));
        }
        assertTrue(strip.findViewWithTag(CategoryStrip.CHIP + "Downloads").performClick());
        ShadowLooper.idleMainLooper();
        assertEquals("Downloads", page.navigation.route());
        assertEquals("Downloads", ((CategoryStrip) strip).shown());
        assertTrue(contains(app.morphe.extension.hushthreads.download.SaveSettings.DOWNLOAD_QUALITY.key));
        assertFalse(contains(Settings.HIDE_ADS.key));

        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals("chips over search results", View.GONE, strip.getVisibility());
        assertTrue(page.navigation.back());
        assertEquals(View.VISIBLE, strip.getVisibility());

        assertTrue(page.navigation.open(page.findPreference(Settings.HIDE_ADS.key)));
        assertEquals("Feed", page.navigation.route());
        assertEquals("Feed", ((CategoryStrip) strip).shown());
        // Back goes to the main page, not through the pages opened on the way.
        assertTrue(page.navigation.back());
        assertEquals("", page.navigation.route());
        assertEquals(View.GONE, strip.getVisibility());
        assertFalse(page.navigation.back());
        assertEquals(before, savedValues());
    }

    /**
     * A link at the foot of the categories opens its page at its top, named in the bar beside Back
     * with no header row on the page. Back comes back to the link where the main page was.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aLinkLowOnTheMainPageOpensItsPageAtTheTop() {
        HeaderColumn column = SettingsL10nTest.columnOf(dialog);
        layout(dialog.getView());
        list().setSelection(position("section_About"));
        layout(dialog.getView());
        int was = list().getFirstVisiblePosition();
        assertTrue("the main page didn't scroll", was > 0);
        tap("section_About");
        layout(dialog.getView());
        assertEquals("About", page.navigation.route());
        assertEquals(0, list().getFirstVisiblePosition());
        assertTrue(list().getChildAt(0).getTag() instanceof SettingsNavigation.Hero);
        assertTrue("the page starts with a header row", list().getChildAt(0).getHeight()
                <= Math.round(PageHero.HEIGHT_DP * list().getResources().getDisplayMetrics().density));
        assertEquals(0, column.getScrollY());
        TextView name = dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME);
        assertEquals("About", name.getText().toString());
        assertEquals(View.VISIBLE, name.getVisibility());
        assertTrue(name.isAccessibilityHeading());

        assertTrue(page.navigation.back());
        layout(dialog.getView());
        assertEquals(was, list().getFirstVisiblePosition());
    }

    @Test public void noTimeLimitFollowsTheFeedPositionSwitchWithoutLosingItsChoice() {
        Settings.BLOCK_RETURN_REFRESH.save(false);
        Settings.RETURN_REFRESH_NO_LIMIT.save(true);
        recreate();
        page.navigation.open(page.findPreference(Settings.BLOCK_RETURN_REFRESH.key));
        Preference noLimit = page.findPreference(Settings.RETURN_REFRESH_NO_LIMIT.key);
        assertFalse(noLimit.isEnabled());
        assertTrue(((SwitchPreference) noLimit).isChecked());
        tap(Settings.BLOCK_RETURN_REFRESH.key);
        ShadowLooper.idleMainLooper();
        assertTrue(noLimit.isEnabled());
        assertTrue(Settings.RETURN_REFRESH_NO_LIMIT.savedValue());
        tap(Settings.BLOCK_RETURN_REFRESH.key);
        ShadowLooper.idleMainLooper();
        assertFalse(noLimit.isEnabled());
        assertTrue(Settings.RETURN_REFRESH_NO_LIMIT.savedValue());
    }

    @Test public void theRepostAccountsFollowTheHideRepostsSwitchWithoutLosingTheList() {
        Settings.HIDE_REPOSTS.save(false);
        app.morphe.extension.hushthreads.ads.RepostSettings.ACCOUNTS.save("alice\nbob");
        recreate();
        page.navigation.open(page.findPreference(Settings.HIDE_REPOSTS.key));
        android.preference.EditTextPreference accounts = (android.preference.EditTextPreference)
                page.findPreference(app.morphe.extension.hushthreads.ads.RepostSettings.ACCOUNTS.key);
        assertFalse(accounts.isEnabled());
        assertEquals("alice\nbob", accounts.getText());
        tap(Settings.HIDE_REPOSTS.key);
        ShadowLooper.idleMainLooper();
        assertTrue(accounts.isEnabled());
        tap(Settings.HIDE_REPOSTS.key);
        ShadowLooper.idleMainLooper();
        assertFalse(accounts.isEnabled());
        assertEquals("alice\nbob", app.morphe.extension.hushthreads.ads.RepostSettings.ACCOUNTS.savedValue());
    }

    @Test public void theWebsiteFollowsTheSharedLinksSwitchAndKeepsABareHost() {
        page.navigation.open(page.findPreference(Settings.SANITIZE_SHARING_LINKS.key));
        String key = app.morphe.extension.hushthreads.misc.ShareDomain.DOMAIN.key;
        ShareDomainRow website = (ShareDomainRow) page.findPreference(key);
        assertTrue(website.isEnabled());
        assertTrue(website.getOnPreferenceChangeListener().onPreferenceChange(website, "example.com"));
        assertFalse(website.getOnPreferenceChangeListener().onPreferenceChange(website, "https://Example.org/@a/post/b"));
        ShadowLooper.idleMainLooper();
        assertEquals("example.org", website.getText());
        assertEquals("example.org", app.morphe.extension.hushthreads.misc.ShareDomain.DOMAIN.savedValue());
        assertEquals(ShareDomainRow.summary("example.org"), String.valueOf(website.getSummary()));
        // Something that isn't a website changes nothing.
        assertFalse(website.getOnPreferenceChangeListener().onPreferenceChange(website, "not a website"));
        assertEquals("example.org", website.getText());
        tap(Settings.SANITIZE_SHARING_LINKS.key);
        ShadowLooper.idleMainLooper();
        assertFalse(website.isEnabled());
        assertEquals("example.org", app.morphe.extension.hushthreads.misc.ShareDomain.DOMAIN.savedValue());
        tap(Settings.SANITIZE_SHARING_LINKS.key);
        ShadowLooper.idleMainLooper();
        // Threads' own address is the same as none.
        assertFalse(website.getOnPreferenceChangeListener().onPreferenceChange(website, "www.threads.com"));
        ShadowLooper.idleMainLooper();
        assertEquals("", app.morphe.extension.hushthreads.misc.ShareDomain.DOMAIN.savedValue());
        assertEquals(ShareDomainRow.summary(""), String.valueOf(website.getSummary()));
    }

    @Test public void keepingTheShortTimeFollowsTheDateAndTimeSwitchWithoutLosingItsChoice() {
        Settings.EXACT_POST_TIMES.save(false);
        Settings.EXACT_POST_TIMES_KEEP_SHORT.save(true);
        recreate();
        page.navigation.open(page.findPreference(Settings.EXACT_POST_TIMES.key));
        Preference keepShort = page.findPreference(Settings.EXACT_POST_TIMES_KEEP_SHORT.key);
        assertFalse(keepShort.isEnabled());
        assertTrue(((SwitchPreference) keepShort).isChecked());
        tap(Settings.EXACT_POST_TIMES.key);
        ShadowLooper.idleMainLooper();
        assertTrue(keepShort.isEnabled());
        assertTrue(Settings.EXACT_POST_TIMES_KEEP_SHORT.savedValue());
        tap(Settings.EXACT_POST_TIMES.key);
        ShadowLooper.idleMainLooper();
        assertFalse(keepShort.isEnabled());
        assertTrue(Settings.EXACT_POST_TIMES_KEEP_SHORT.savedValue());
    }

    /**
     * The long-press listener makes the list itself long-clickable, and TalkBack stopped on the
     * whole list to say "List, double-tap and hold to long press". The list keeps the touch long
     * press its rows need and offers a screen reader none of its own.
     */
    @Test public void theListItselfOffersAScreenReaderNoLongPress() {
        layout(dialog.getView());
        AccessibilityNodeInfo info = list().createAccessibilityNodeInfo();
        assertFalse("the list offers a long press", info.isLongClickable());
        assertFalse(info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK));
        assertTrue("a touch long press on a row needs the list long-clickable", list().isLongClickable());
    }

    /**
     * Pause sits in the top bar. A pause that waits for the next start brings up the card, which
     * says only that, with the versions left to the header and the build line. Undo takes it away.
     */
    @Test public void overviewPauseAndUndoUpdateTheSavedSwitchAndRestartNotice() {
        layout(dialog.getView());
        android.widget.Button action = statusAction();
        assertEquals("Pause", action.getText().toString());
        assertTrue(action.getMinimumWidth() <= Math.round(48 * action.getResources().getDisplayMetrics().density));
        assertFalse(titles().contains("HushThreads is on"));
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertTrue(BaseSettings.PAUSED.savedValue());
        Preference card = (Preference) list().getItemAtPosition(0);
        assertEquals("HushThreads is on", String.valueOf(card.getTitle()));
        assertEquals("HushThreads pauses when Threads restarts.", String.valueOf(card.getSummary()));
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        action = statusAction();
        assertEquals("Undo", action.getText().toString());
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertEquals("Pause", statusAction().getText().toString());
        assertFalse("the card stayed with nothing to say", titles().contains("HushThreads is on"));
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.GroupLabel);
        assertEquals(View.GONE, restartBar().getVisibility());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    /** A Resume the store can't keep leaves the pause on screen, in storage and in the switch, and says so. */
    @Test public void aResumeTheStoreCanNotKeepLeavesThePauseAndSaysSo() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        assertEquals("Resume", statusAction().getText().toString());
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_THROWS, FailingStore.Fault.COMMIT_THROWS)) {
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
        }
        layout(dialog.getView());
        assertEquals("Couldn't turn HushThreads back on. Try again.", ShadowToast.getTextOfLatestToast());
        assertTrue(BaseSettings.PAUSED.savedValue());
        assertTrue(Setting.preferences.preferences.getBoolean(BaseSettings.PAUSED.key, false));
        assertTrue(((SwitchPreference) page.findPreference(BaseSettings.PAUSED.key)).isChecked());
        assertEquals("Resume", statusAction().getText().toString());

        // The same tap with the store working turns it back on from the next start.
        statusAction().performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertFalse(((SwitchPreference) page.findPreference(BaseSettings.PAUSED.key)).isChecked());
        assertEquals("Undo", statusAction().getText().toString());
    }

    /** A marker Resume can't remove keeps the Pause switch on, and the card says both steps and no more. */
    @Test public void aMarkerResumeCanNotRemoveKeepsTheSwitchAndSaysWhatToDo() throws Exception {
        File marker = HushThreadsPause.markerFile(controller.get());
        File held = new File(marker, "held");
        // A folder with something in it can't be deleted.
        assertTrue(marker.mkdirs() && held.createNewFile());
        try {
            BaseSettings.PAUSED.save(true);
            PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
            recreate();
            layout(dialog.getView());
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
            layout(dialog.getView());
            assertTrue(BaseSettings.PAUSED.savedValue());
            assertEquals("Resume", statusAction().getText().toString());
            // The build line under the list names the build, so the card's advice is its whole line.
            String line = String.valueOf(((Preference) list().getItemAtPosition(0)).getSummary());
            assertTrue(line, line.contains("couldn't be removed") && line.endsWith("then tap Resume again."));
        } finally {
            held.delete();
            marker.delete();
        }
    }

    private static final String PAUSED_LINE = "Until you resume, every switch but Debug logging acts as if it "
            + "were off. Changes made when you patched stay in.";

    /**
     * Paused, a category page says so under its name, and the saved switches keep showing what was
     * chosen. The line's Resume and Undo keep the row in view where it was, and the page open.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void aPausedCategoryPageKeepsItsPlaceThroughResumeAndUndo() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView(), 1200);
        page.navigation.navigate("Feed");
        layout(dialog.getView(), 1200);
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        Preference line = (Preference) list().getItemAtPosition(1);
        assertEquals("HushThreads is paused", String.valueOf(line.getTitle()));
        assertEquals(PAUSED_LINE, String.valueOf(line.getSummary()));
        assertEquals("the top bar's Pause showed on a category page", View.GONE, statusAction().getVisibility());
        assertTrue("a saved choice was changed to look paused",
                ((SwitchPreference) page.findPreference(Settings.HIDE_ADS.key)).isChecked());
        assertTrue(Settings.HIDE_ADS.savedValue());

        list().scrollListBy(40);
        layout(dialog.getView(), 1200);
        Preference anchor = (Preference) list().getItemAtPosition(list().getFirstVisiblePosition());
        int offset = list().getChildAt(0).getTop();
        android.widget.Button action = lineAction();
        assertEquals("Resume", action.getText().toString());
        assertTrue(action.getMinimumHeight() >= Math.round(48 * action.getResources().getDisplayMetrics().density));
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 1200);
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertEquals("HushThreads turns back on when Threads restarts.",
                String.valueOf(((Preference) list().getItemAtPosition(1)).getSummary()));
        assertEquals("Resume left the page", "Feed", page.navigation.route());
        assertTrue(anchor == list().getItemAtPosition(list().getFirstVisiblePosition()));
        assertEquals(offset, list().getChildAt(0).getTop());

        action = lineAction();
        assertEquals("Undo", action.getText().toString());
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 1200);
        assertTrue(BaseSettings.PAUSED.savedValue());
        assertEquals("Resume", lineAction().getText().toString());
        assertTrue(anchor == list().getItemAtPosition(list().getFirstVisiblePosition()));
        assertEquals(offset, list().getChildAt(0).getTop());
        assertEquals("Feed", page.navigation.route());
    }

    /** The button on a category page's paused line, which has to be laid out. */
    private android.widget.Button lineAction() {
        for (int i = 0; i < list().getChildCount(); i++) {
            Object item = list().getItemAtPosition(list().getFirstVisiblePosition() + i);
            Preference row = (Preference) item;
            String title = String.valueOf(row.getTitle());
            if (!title.equals("HushThreads is paused") && !title.equals("HushThreads is on")) continue;
            android.widget.Button action = firstButton(list().getChildAt(i));
            assertNotNull("no button on the paused line", action);
            return action;
        }
        throw new AssertionError("No paused line on screen");
    }

    /**
     * Search results say it too. A page with nothing Pause turns off, like About, gets no line of
     * its own, and the main page keeps its one card.
     */
    @Test public void pausedSearchSaysSoAndQuietPagesGetNoLine() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        recreate();
        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals(PAUSED_LINE, String.valueOf(((Preference) list().getItemAtPosition(0)).getSummary()));
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertTrue(page.navigation.back());
        for (String quiet : new String[]{"About", "Set when you patched"}) {
            page.navigation.navigate(quiet);
            assertEquals(quiet, page.navigation.route());
            assertFalse(quiet + " has a paused line", titles().contains("HushThreads is paused"));
            assertEquals(quiet, 1 + categoryCount(quiet) + (contains(SettingsNavigation.RESET) ? 1 : 0), list().getCount());
            assertTrue(page.navigation.back());
            assertEquals(1, java.util.Collections.frequency(titles(), "HushThreads is paused"));
            assertEquals(HOME_ROWS + 1, list().getCount());
        }
    }

    /**
     * Pause switched on from its page is owed a restart: the line under the page's name says so,
     * Tap to apply changes comes up under the page, and Undo takes both away. A restart owed for a
     * switch brings the bar on every page, counted for a screen reader, and it goes when nothing
     * is owed any more.
     */
    @Test public void aPauseOrAChangeWaitingOnARestartBringsUpTapToApplyChanges() {
        assertEquals("the bar shows with nothing waiting", View.GONE, restartBar().getVisibility());
        page.navigation.navigate("Pause, backup and diagnostics");
        int rows = list().getCount();
        ShadowToast.reset();
        tap(BaseSettings.PAUSED.key);
        layout(dialog.getView());
        Preference line = (Preference) list().getItemAtPosition(1);
        assertEquals("HushThreads is on", String.valueOf(line.getTitle()));
        assertEquals("HushThreads pauses when Threads restarts.", String.valueOf(line.getSummary()));
        assertEquals(rows + 1, list().getCount());
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        assertEquals("Tap to apply changes", restartBar().getText().toString());
        assertEquals("Restart Threads to apply this change", restartStatus().getText().toString());
        assertNull("the bar and a toast both said it", ShadowToast.getLatestToast());
        lineAction().performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertEquals("Pause, backup and diagnostics", page.navigation.route());
        assertTrue(contains(BaseSettings.PAUSED.key));
        assertEquals("Undo left the bar", View.GONE, restartBar().getVisibility());
        assertEquals("Undo left the line", rows, list().getCount());

        page.navigation.navigate("");
        AbstractPreferenceFragment.restartPending.add(Settings.PURE_BLACK.key);
        for (String section : new String[]{"Feed", "Privacy", "Appearance"}) {
            page.navigation.navigate(section);
            assertEquals(section, View.VISIBLE, restartBar().getVisibility());
            assertTrue(section, list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
            assertEquals(section, 1 + categoryCount(section) + 1, list().getCount());
        }
        page.navigation.navigate("");
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        assertEquals("the bar took a row of the list", HOME_ROWS, list().getCount());
        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertTrue(page.navigation.back());

        // Two changes are counted, and the bar goes once neither is owed.
        AbstractPreferenceFragment.restartPending.add(Settings.HIDE_INSTAGRAM_BUTTON.key);
        page.navigation.restartChanged();
        ShadowLooper.idleMainLooper();
        assertEquals("Restart Threads to apply 2 changes", restartStatus().getText().toString());
        AbstractPreferenceFragment.restartPending.clear();
        page.navigation.restartChanged();
        ShadowLooper.idleMainLooper();
        assertEquals("the bar stayed with nothing waiting", View.GONE, restartBar().getVisibility());
        assertEquals("", restartStatus().getText().toString());
        assertEquals(HOME_ROWS, list().getCount());
    }

    /**
     * A switch that waits for a restart brings Tap to apply changes up as it flips, counted, with
     * no toast and no row taken from the page, and flipping them back takes it away.
     */
    @Test public void flippingARestartGatedSwitchShowsTheBarAtOnce() {
        page.navigation.navigate("Appearance");
        int rows = list().getCount();
        assertEquals(View.GONE, restartBar().getVisibility());
        ShadowToast.reset();
        String[] gated = {Settings.PURE_BLACK.key, Settings.HIDE_INSTAGRAM_BUTTON.key, Settings.HIDE_GHOST_POST_BUBBLES.key};
        String[] counts = {"Restart Threads to apply this change", "Restart Threads to apply 2 changes",
                "Restart Threads to apply 3 changes"};
        for (int i = 0; i < gated.length; i++) {
            tap(gated[i]);
            assertEquals(gated[i], Boolean.TRUE, Setting.getSettingFromPath(gated[i]).savedValue());
            assertEquals(gated[i], View.VISIBLE, restartBar().getVisibility());
            assertEquals(counts[i], restartStatus().getText().toString());
            assertEquals(rows, list().getCount());
            assertNull(gated[i] + " left a toast as well", ShadowToast.getLatestToast());
        }
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, restartStatus().getAccessibilityLiveRegion());

        for (int i = gated.length - 1; i >= 0; i--) {
            tap(gated[i]);
            assertEquals(gated[i], Boolean.FALSE, Setting.getSettingFromPath(gated[i]).savedValue());
            assertEquals(gated[i], i > 0 ? View.VISIBLE : View.GONE, restartBar().getVisibility());
        }
        assertEquals(rows, list().getCount());
        assertEquals("Appearance", page.navigation.route());
        assertEquals("", restartStatus().getText().toString());
    }

    /**
     * A kept font comes off with a press and hold on Font file, at once and with a toast. The row
     * reads as unset again and offers no press and hold, and with Custom font on a restart is owed.
     */
    @Test public void holdingFontFileRemovesTheKeptFont() {
        Context fontContext = controller.get();
        try {
            app.morphe.extension.hushthreads.theme.CustomFontForTests.keepNamed(fontContext, "Inter.ttf");
            Settings.CUSTOM_FONT.save(true);
            recreate();
            page.navigation.navigate("Appearance");
            Preference fontRow = page.findPreference("action_font_file");
            assertEquals(L10n.isolate("Inter.ttf") + " is picked. Tap to pick another, or hold to remove it.",
                    String.valueOf(fontRow.getSummary()));
            int at = position("action_font_file");
            View fontView = list().getAdapter().getView(at, null, list());
            AccessibilityNodeInfo fontNode = fontView.createAccessibilityNodeInfo();
            assertTrue("a screen reader isn't offered the press and hold",
                    fontNode.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK));
            ShadowToast.reset();

            assertTrue(list().getOnItemLongClickListener().onItemLongClick(list(), fontView, at, list().getItemIdAtPosition(at)));
            ShadowLooper.idleMainLooper();

            assertNull(app.morphe.extension.hushthreads.theme.CustomFont.keptName(fontContext));
            assertEquals("No font picked yet. Pick a .ttf or .otf file.", String.valueOf(fontRow.getSummary()));
            assertEquals("Font file removed. Restart Threads to see the change.", ShadowToast.getTextOfLatestToast());
            assertTrue(AbstractPreferenceFragment.restartPending.contains(SettingsBackupPreference.FONT_FILE_CHANGE));
            assertTrue(fontRow.isEnabled());
            assertNull("nothing kept, yet a press and hold", HushThreadsPreferenceFragment.RowSemantics.longPressOf(fontRow));
            assertFalse(list().getOnItemLongClickListener().onItemLongClick(list(), fontView, at, list().getItemIdAtPosition(at)));

            // Off, the font only goes: nothing waits for a restart.
            AbstractPreferenceFragment.restartPending.clear();
            app.morphe.extension.hushthreads.theme.CustomFontForTests.keepNamed(fontContext, "Inter.ttf");
            Settings.CUSTOM_FONT.save(false);
            recreate();
            page.navigation.navigate("Appearance");
            at = position("action_font_file");
            fontView = list().getAdapter().getView(at, null, list());
            assertTrue(list().getOnItemLongClickListener().onItemLongClick(list(), fontView, at, list().getItemIdAtPosition(at)));
            ShadowLooper.idleMainLooper();
            assertNull(app.morphe.extension.hushthreads.theme.CustomFont.keptName(fontContext));
            assertEquals("Font file removed.", ShadowToast.getTextOfLatestToast());
            assertFalse(AbstractPreferenceFragment.restartPending.contains(SettingsBackupPreference.FONT_FILE_CHANGE));
        } finally {
            Settings.CUSTOM_FONT.resetToDefault();
            app.morphe.extension.hushthreads.theme.CustomFontForTests.reset();
        }
    }

    /**
     * Tap to apply changes is the same green in every look, #2E7D32, with its white bold words in
     * the middle at better than 4.5:1, 56 dp tall at least.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void tapToApplyChangesIsGreenWithWhiteWordsInItsMiddle() {
        AbstractPreferenceFragment.restartPending.add(Settings.PURE_BLACK.key);
        page.navigation.restartChanged();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        TextView bar = restartBar();
        assertEquals(View.VISIBLE, bar.getVisibility());
        assertEquals(0xFF2E7D32, SettingsDialog.RESTART_GREEN);
        GradientDrawable fill = (GradientDrawable) ((RippleDrawable) bar.getBackground()).getDrawable(0);
        assertEquals(SettingsDialog.RESTART_GREEN, fill.getColor().getDefaultColor());
        assertEquals(android.graphics.Color.WHITE, bar.getCurrentTextColor());
        assertEquals(Gravity.CENTER_HORIZONTAL, bar.getGravity() & Gravity.HORIZONTAL_GRAVITY_MASK);
        assertTrue(bar.getTypeface().isBold());
        assertTrue(ScreenColorsTest.contrast(android.graphics.Color.WHITE, SettingsDialog.RESTART_GREEN) >= 4.5);
        int floor = Math.round(56 * bar.getResources().getDisplayMetrics().density);
        assertTrue("the bar is " + bar.getHeight() + " px tall", bar.getHeight() >= floor);
        // Under the page, not over a row of it.
        View column = SettingsL10nTest.columnOf(dialog);
        assertTrue(bar.getTop() >= column.getBottom());
    }

    /**
     * A tap on Tap to apply changes restarts at once, with no question first, and changes no saved
     * switch. A screen reader finds it as a button, and its double tap does what a tap does.
     */
    @Test public void tapToApplyChangesRestartsAtOnceAndAScreenReaderFindsItAsAButton() {
        List<Context> restarted = new ArrayList<>();
        ReopenSettingsAfterRestart.setRestarterForTests(restarted::add);
        AbstractPreferenceFragment.restartPending.add(Settings.PURE_BLACK.key);
        page.navigation.restartChanged();
        Map<String, Object> before = savedValues();
        layout(dialog.getView());
        TextView bar = restartBar();
        assertEquals(android.widget.Button.class.getName(), String.valueOf(bar.createAccessibilityNodeInfo().getClassName()));
        assertTrue(bar.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
        assertEquals("the tap didn't restart, or asked first", 1, restarted.size());
        assertNull("the restart waited on a dialog", org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog());
        assertEquals(before, savedValues());
        reopenFromRestart();
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(View.GONE, restartBar().getVisibility());
        assertMainToolbar();
    }

    /** A restart brings back the open page and the row that was in view. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void aRestartReopensThePageAndTheRowInView() {
        List<Context> restarted = new ArrayList<>();
        ReopenSettingsAfterRestart.setRestarterForTests(restarted::add);
        AbstractPreferenceFragment.restartPending.add(Settings.PURE_BLACK.key);
        page.navigation.navigate("Feed");
        page.navigation.navigate("Privacy");
        layout(dialog.getView(), 1200);
        list().setSelectionFromTop(position(Settings.SANITIZE_SHARING_LINKS.key), -24);
        layout(dialog.getView(), 1200);
        String first = ((Preference) list().getItemAtPosition(list().getFirstVisiblePosition())).getKey();
        int offset = list().getChildAt(0).getTop();
        Map<String, Object> before = savedValues();
        restartBar().performClick();
        assertEquals(1, restarted.size());
        assertEquals(before, savedValues());
        reopenFromRestart();
        layout(dialog.getView(), 1200);
        assertEquals("Privacy", page.navigation.route());
        assertEquals(first, ((Preference) list().getItemAtPosition(list().getFirstVisiblePosition())).getKey());
        assertEquals(offset, list().getChildAt(0).getTop());
        assertEquals(View.GONE, restartBar().getVisibility());
        assertEquals(before, savedValues());
        assertCategoryToolbar("Privacy");
        assertTrue(page.navigation.back());
        assertMainToolbar();
    }

    @Test public void restartingFromSearchRestoresItsQueryAndThePageUnderIt() {
        List<Context> restarted = new ArrayList<>();
        ReopenSettingsAfterRestart.setRestarterForTests(restarted::add);
        page.navigation.navigate("Downloads");
        AbstractPreferenceFragment.restartPending.add(Settings.PURE_BLACK.key);
        page.navigation.restartChanged();
        findSearch(dialog.getView()).setText("shared links");
        ShadowLooper.idleMainLooper();
        Map<String, Object> before = savedValues();
        restartBar().performClick();
        assertEquals(1, restarted.size());
        reopenFromRestart();
        assertEquals("shared links", findSearch(dialog.getView()).getText().toString());
        assertTrue(contains(Settings.SANITIZE_SHARING_LINKS.key));
        assertTrue(page.navigation.back());
        assertEquals("Downloads", page.navigation.route());
        assertFalse(contains(Settings.HIDE_ADS.key));
        assertTrue(contains(app.morphe.extension.hushthreads.download.SaveSettings.DOWNLOAD_QUALITY.key));
        assertEquals(before, savedValues());
        assertCategoryToolbar("Downloads");
    }

    /**
     * A page name opens its category. "more", the page More settings had, a page this build
     * doesn't have, and a marker from the screen before category pages whose section was closed
     * open the main page.
     */
    @Test public void aPageRequestOpensItsCategoryAndAnUnknownOneTheMainPage() {
        for (String section : new String[]{"Links", "Appearance"}) {
            reopenOn(section);
            assertEquals(section, page.navigation.route());
            assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
            assertCategoryToolbar(section);
            assertTrue(page.navigation.back());
            assertEquals(HOME_ROWS, list().getCount());
            assertMainToolbar();
            assertFalse(page.navigation.back());
        }
        for (String legacy : new String[]{"more", "A page from another build",
                "hushsettings://accordion?route=Feed&open=Privacy"}) {
            reopenOn(legacy);
            assertEquals(legacy, "", page.navigation.route());
            assertEquals(legacy, HOME_ROWS, list().getCount());
            assertFalse(titles().contains("More settings"));
            assertMainToolbar();
        }
        reopenOn("hushsettings://accordion?route=Privacy&open=Privacy");
        assertEquals("Privacy", page.navigation.route());
    }

    /**
     * Show all settings as a list puts every category's rows on the main page under their
     * headings, with no links to open. The choice is kept for the next time the screen opens, and
     * Show settings by category under the search goes back.
     */
    @Test public void theListViewShowsEverySettingUnderItsHeadingAndIsKept() {
        View toggle = dialog.getView().findViewWithTag(SettingsDialog.VIEW_TOGGLE);
        assertNotNull("no view toggle", toggle);
        assertEquals("the toggle shows over the categories", View.GONE, toggle.getVisibility());
        Preference row = (Preference) list().getItemAtPosition(position(SettingsNavigation.LIST_TOGGLE));
        assertEquals("Show all settings as a list", String.valueOf(row.getTitle()));
        Map<String, Object> before = savedValues();
        tap(SettingsNavigation.LIST_TOGGLE);
        assertTrue(page.navigation.listMode());
        assertEquals(View.VISIBLE, toggle.getVisibility());
        assertEquals("Show settings by category", toggleLabel(toggle));
        int rows = 0;
        for (Preference section : page.sections()) {
            int children = ((PreferenceCategory) section).getPreferenceCount();
            if (children > 0) rows += 1 + children;
            assertFalse("a category link in the list view", contains("section_" + page.navigation.sectionId(section)));
        }
        // Report a problem, If your account gets suspended, Support HushThreads and the build line.
        assertEquals(rows + 4, list().getCount());
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertTrue(contains(Settings.PURE_BLACK.key));
        assertTrue(contains(SettingsNavigation.REPORT));
        assertTrue(contains(SettingsNavigation.SUSPENDED));
        assertTrue(contains(HushThreadsPreferenceFragment.SUPPORT));
        assertFalse(contains(SettingsNavigation.LIST_TOGGLE));
        for (Preference backup : page.backupRows()) assertEquals(0, CategoryTiles.color(backup));

        reopenOn("");
        assertTrue("the list view wasn't kept", page.navigation.listMode());
        assertEquals(rows + 4, list().getCount());
        toggle = dialog.getView().findViewWithTag(SettingsDialog.VIEW_TOGGLE);
        assertTrue(toggle.performClick());
        ShadowLooper.idleMainLooper();
        assertFalse(page.navigation.listMode());
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(View.GONE, toggle.getVisibility());
        reopenOn("");
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(before, savedValues());
    }

    private static String toggleLabel(View toggle) {
        android.view.ViewGroup row = (android.view.ViewGroup) toggle;
        for (int i = 0; i < row.getChildCount(); i++) {
            if (row.getChildAt(i) instanceof TextView) return ((TextView) row.getChildAt(i)).getText().toString();
        }
        throw new AssertionError("the toggle has no label");
    }

    /**
     * Reset to defaults puts the page's switches back the way they started, through their rows,
     * and Undo under the page brings back what they were. A page already at its defaults says so,
     * and Pause and Debug logging are never reset.
     */
    @Test public void resetToDefaultsPutsThePageBackWithUndo() {
        page.navigation.navigate("Feed");
        ShadowToast.reset();
        tap(SettingsNavigation.RESET);
        assertEquals("This page is already at its defaults.", ShadowToast.getTextOfLatestToast());
        assertFalse(dialog.undoShown());

        tap(Settings.HIDE_ADS.key);
        assertFalse(Settings.HIDE_ADS.savedValue());
        tap(SettingsNavigation.RESET);
        assertTrue("Reset left Hide ads off", Settings.HIDE_ADS.savedValue());
        assertTrue(((SwitchPreference) page.findPreference(Settings.HIDE_ADS.key)).isChecked());
        assertTrue(dialog.undoShown());
        View bar = dialog.getView().findViewWithTag(SettingsDialog.UNDO_BAR);
        assertTrue(allText(bar).contains("This page is back to its defaults."));
        TextView undo = bar.findViewWithTag(SettingsDialog.UNDO_ACTION);
        assertEquals("Undo", undo.getText().toString());
        assertEquals(android.widget.Button.class.getName(), String.valueOf(undo.createAccessibilityNodeInfo().getClassName()));
        assertTrue(undo.performClick());
        ShadowLooper.idleMainLooper();
        assertFalse("Undo didn't bring Hide ads back off", Settings.HIDE_ADS.savedValue());
        assertEquals("Settings restored.", ShadowToast.getTextOfLatestToast());
        assertFalse(dialog.undoShown());

        // Undo goes by itself after a while, and when the page changes.
        tap(SettingsNavigation.RESET);
        assertTrue(dialog.undoShown());
        ShadowLooper.idleMainLooper(SettingsDialog.UNDO_SHOWN_MS + 1000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertFalse("Undo stayed", dialog.undoShown());
        tap(Settings.HIDE_ADS.key);
        tap(SettingsNavigation.RESET);
        assertTrue(dialog.undoShown());
        page.navigation.navigate("");
        assertFalse("Undo followed to another page", dialog.undoShown());
        assertTrue(Settings.HIDE_ADS.savedValue());

        assertFalse(page.resettable(page.findPreference(BaseSettings.PAUSED.key)));
        assertFalse(page.resettable(page.findPreference(BaseSettings.DEBUG.key)));
        assertTrue(page.resettable(page.findPreference(Settings.HIDE_ADS.key)));
        page.navigation.navigate("Pause, backup and diagnostics");
        tap(BaseSettings.DEBUG.key);
        assertTrue(BaseSettings.DEBUG.savedValue());
        page.navigation.resetPage();
        ShadowLooper.idleMainLooper();
        assertTrue("Reset turned Debug logging off", BaseSettings.DEBUG.savedValue());
        assertFalse(BaseSettings.PAUSED.savedValue());
    }

    /** The paused line over a real page, for a look before the phone does. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderPausedPages() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        recreate();
        capture("paused-overview");
        page.navigation.navigate("Feed");
        capture("paused-feed");
        assertUncutText(dialog.getView());
        lineAction().performClick();
        ShadowLooper.idleMainLooper();
        capture("paused-feed-resume-pending");
        findSearch(dialog.getView()).setText("links");
        capture("paused-search");
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "ar-rXB-ldrtl-w390dp-h844dp-night-xhdpi")
    public void aPausedPageKeepsItsLineWholeAtLargeRightToLeftText() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            page.navigation.navigate("Privacy");
            layout(dialog.getView());
            assertUncutText(dialog.getView());
            capture("large-rtl-paused-privacy");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    private int categoryCount(String id) {
        for (Preference section : page.sections()) {
            if (id.equals(page.navigation.sectionId(section))) return ((PreferenceCategory) section).getPreferenceCount();
        }
        throw new AssertionError("No section " + id);
    }

    /** Paused, the card says what to do in order. It used to read as if a restart came before Resume. */
    @Test public void aPausedOverviewSaysToTapResumeThenRestart() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        TextView summary = list().getChildAt(0).findViewById(android.R.id.summary);
        assertEquals("Your choices are saved. Tap Resume, then restart Threads.", summary.getText().toString());
        assertEquals("Resume", statusAction().getText().toString());
        assertTrue(((PreferenceCategory) page.sections().get(page.sections().size() - 1)).getPreference(0)
                .getSummary().toString().contains(app.morphe.extension.shared.Utils.getPatchesBuildIdentity()));
    }

    /**
     * At twice the text size the button beside the status text left the name too little room and
     * "HushThreads" broke inside the word. The top bar stacks them, and the logo gives the name its
     * room, so the name keeps whole and Pause stays in full view.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void toolbarPauseRemainsVisibleAtLargeText() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            layout(dialog.getView());
            android.widget.Button action = statusAction();
            TextView title = pageTitle();
            assertEquals("Pause", action.getText().toString());
            assertTrue(action.getParent() == title.getParent().getParent());
            assertEquals("the logo kept its room at twice the size", View.GONE,
                    ((View) title.getParent()).findViewWithTag(SettingsHeader.ICON).getVisibility());
            android.text.Layout lines = title.getLayout();
            assertNotNull(lines);
            assertEquals("\"" + title.getText() + "\" lost its end", 0, lines.getEllipsisCount(0));
            android.graphics.Rect shown = new android.graphics.Rect();
            assertTrue(action.getGlobalVisibleRect(shown));
            assertEquals(action.getHeight(), shown.height());
            assertEquals(action.getWidth(), shown.width());
            assertFalse(titles().contains("HushThreads is on"));
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    private static android.widget.Button firstButton(View view) {
        if (view instanceof android.widget.Button) return (android.widget.Button) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.Button found = firstButton(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * The button's floor is 48 dp, but its frame took the row's height, which the text alone set:
     * on a Galaxy S22 the overview's Pause laid out 39.5 dp tall. Laid out, the top bar's Pause and
     * Resume and the paused card's Resume are 48 dp or more.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w780dp-h1688dp-mdpi")
    public void theStatusButtonsAreLaidOutAtLeast48dpTall() {
        layout(dialog.getView());
        int floor = Math.round(48 * list().getResources().getDisplayMetrics().density);
        assertTrue("Pause is " + statusAction().getHeight() + " px tall", statusAction().getHeight() >= floor);

        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        assertTrue("Resume is " + statusAction().getHeight() + " px tall", statusAction().getHeight() >= floor);
        android.widget.Button card = firstButton(list().getChildAt(0));
        assertNotNull("no Resume on the paused card", card);
        assertEquals("Resume", card.getText().toString());
        assertTrue("the card's Resume is " + card.getHeight() + " px tall", card.getHeight() >= floor);
    }

    private android.widget.Button statusAction() {
        android.widget.Button action = dialog.getView().findViewWithTag(SettingsDialog.PAUSE_ACTION);
        assertNotNull("no Pause in the top bar", action);
        return action;
    }

    /** The name the bar shows: HushThreads' beside its logo, a category's, or the search's title. */
    private TextView pageTitle() {
        View title = dialog.barName();
        assertTrue("no name in the top bar", title instanceof TextView);
        assertEquals(View.VISIBLE, title.getVisibility());
        return (TextView) title;
    }

    private TextView restartBar() {
        TextView bar = dialog.getView().findViewWithTag(SettingsDialog.RESTART_BAR);
        assertNotNull("no Tap to apply changes", bar);
        return bar;
    }

    private TextView restartStatus() {
        TextView status = dialog.getView().findViewWithTag(SettingsDialog.RESTART_STATUS);
        assertNotNull("no restart status for a screen reader", status);
        return status;
    }

    @Test public void searchUsesRealControlsAndClearReturnsHome() {
        EditText search = findSearch(dialog.getView());
        assertNotNull(search);
        search.setText("shared links");
        ShadowLooper.idleMainLooper();
        assertTrue(contains(Settings.SANITIZE_SHARING_LINKS.key));
        tap(Settings.SANITIZE_SHARING_LINKS.key);
        assertFalse(Settings.SANITIZE_SHARING_LINKS.savedValue());
        search.setText("noSuchSetting987654");
        assertEquals(1, list().getCount());
        assertFalse(list().getAdapter().isEnabled(0));
        assertEquals("No matching settings", ((Preference) list().getItemAtPosition(0)).getTitle());
        assertTrue(page.navigation.back());
        assertEquals("", search.getText().toString());
        assertEquals(HOME_ROWS, list().getCount());
    }

    /** Search finds the main page's own rows too, and If your account gets suspended opens with its steps. */
    @Test public void searchFindsTheMainPagesOwnRows() {
        EditText search = findSearch(dialog.getView());
        search.setText("Report a problem");
        assertTrue(contains(SettingsNavigation.REPORT));
        assertTrue(list().getAdapter().isEnabled(position(SettingsNavigation.REPORT)));
        search.setText("suspended");
        assertTrue(contains(SettingsNavigation.SUSPENDED));
        assertTrue(contains(SettingsNavigation.SUSPENDED_HELP));
        assertFalse("search opened it on the main page", page.navigation.suspendedOpen());
        search.setText("Support HushThreads");
        assertTrue(contains(HushThreadsPreferenceFragment.SUPPORT));
        assertTrue(page.navigation.back());
        assertFalse(contains(SettingsNavigation.SUSPENDED_HELP));
        assertEquals(HOME_ROWS, list().getCount());
    }

    /**
     * Search reads each row's patch name in Morphe Manager too, so the name a patch was picked by
     * finds its switch where the row words it another way, and a row that hangs off a switch
     * takes that switch's patch name.
     */
    @Test public void searchFindsARowByItsPatchName() {
        EditText search = findSearch(dialog.getView());
        search.setText("exact");
        assertTrue("Show exact post times finds Show the date and time", contains(Settings.EXACT_POST_TIMES.key));
        assertFalse(contains(Settings.COPY_TEXT.key));
        search.setText("exact post times");
        assertTrue(contains(Settings.EXACT_POST_TIMES.key));
        search.setText("filter");
        assertTrue(contains(app.morphe.extension.hushthreads.comments.CommentSettings.FILTER_COMMENT_PATTERNS.key));
        // The list both filters read hangs off neither switch, and takes both patches' names.
        search.setText("filter feed posts");
        assertTrue(contains(app.morphe.extension.hushthreads.comments.CommentSettings.FILTER_COMMENT_PATTERNS.key));
        search.setText("exact filter");
        assertFalse(contains(Settings.EXACT_POST_TIMES.key));
    }

    /** A saved video's text file switches are found by what they write and by where the file goes. */
    @Test public void searchFindsTheTextFileSwitches() {
        EditText search = findSearch(dialog.getView());
        search.setText("text file");
        assertTrue(contains(Settings.SAVE_POST_AUTHOR.key));
        assertTrue(contains(Settings.SAVE_POST_TEXT.key));
        assertTrue(contains(Settings.SAVE_POST_LIKES.key));
        assertTrue(contains(Settings.SAVE_POST_REPLIES.key));
        search.setText("Documents");
        assertTrue(contains(Settings.SAVE_POST_AUTHOR.key));
        assertTrue(contains(Settings.SAVE_POST_TEXT.key));
        assertTrue(contains(Settings.SAVE_POST_LIKES.key));
        assertTrue(contains(Settings.SAVE_POST_REPLIES.key));
        assertFalse(contains(Settings.SAVE_MEDIA.key));
        search.setText("replies Threads has already loaded");
        assertTrue(contains(Settings.SAVE_POST_REPLIES.key));
        assertTrue(contains(app.morphe.extension.hushthreads.download.SaveSettings.REPLY_LIMIT.key));
        assertFalse(contains(Settings.SAVE_POST_TEXT.key));
    }

    /**
     * Downloads opens with Saved posts. The switch that came with it, for dates and counts, sits
     * beside the text file's other switches and starts off.
     */
    @Test public void downloadsListsSavedPostsFirstAndDatesAndCountsStartOff() {
        tap("section_Downloads");
        int gallery = position("hushthreads_saved_posts");
        assertTrue(gallery >= 0 && gallery < position(Settings.SAVE_MEDIA.key));
        int text = position(Settings.SAVE_POST_TEXT.key);
        int counts = position(Settings.SAVE_POST_LIKES.key);
        int replies = position(Settings.SAVE_POST_REPLIES.key);
        assertTrue(text + " " + counts + " " + replies, text >= 0 && text < counts && counts < replies);
        assertFalse(Settings.SAVE_POST_LIKES.savedValue());
        tap(Settings.SAVE_POST_LIKES.key);
        assertTrue(Settings.SAVE_POST_LIKES.savedValue());
    }

    /**
     * On the S22 with TalkBack, typing a search said only "Edit box": the list changed without a
     * word. The count now sits in a polite live region, written once the typing settles.
     */
    @Test public void searchSpeaksItsResultCountOnceTheTypingSettles() {
        EditText search = findSearch(dialog.getView());
        TextView before = resultCount(dialog.getView());
        assertTrue(before == null || before.getVisibility() == View.GONE);
        java.util.List<String> spoken = new java.util.ArrayList<>();
        search.setText("h");
        TextView count = resultCount(dialog.getView());
        assertNotNull("a live region for the result count", count);
        count.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int before, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int after) { spoken.add(s.toString()); }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });
        search.setText("hi");
        search.setText("hide");
        search.setText("hide ads");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        int rows = 0;
        for (int i = 0; i < list().getCount(); i++) if (!(list().getItemAtPosition(i) instanceof PreferenceCategory)) rows++;
        assertTrue(rows > 0);
        assertEquals(java.util.Collections.singletonList(rows + (rows == 1 ? " setting found" : " settings found")), spoken);
        assertEquals(View.VISIBLE, count.getVisibility());
        search.setText("noSuchSetting987654");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals("0 settings found", count.getText().toString());
        search.setText("");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(View.GONE, count.getVisibility());
    }

    /**
     * Opening a page puts screen-reader focus on its name, and Back puts it on the link the page
     * was opened from, so nobody loses their place. Robolectric's window has no surface and drops
     * accessibility focus on its next traversal, so the test reads the focus events the rows sent.
     */
    @Test public void screenReaderFocusFollowsThePageAndComesBackToItsLink() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        org.robolectric.Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        layout(dialog.getView());
        // Two links near the top, so each is on screen when Back brings the main page back.
        for (String id : new String[]{"Privacy", "Feed"}) {
            int seen = org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents().size();
            tap("section_" + id);
            layout(dialog.getView());
            assertEquals(id, focusedTitle(a11y, seen));
            seen = org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents().size();
            assertTrue(page.navigation.back());
            layout(dialog.getView());
            assertEquals(id, focusedTitle(a11y, seen));
        }
    }

    /** The first text of the last row that took accessibility focus from event [from] on. */
    private static String focusedTitle(android.view.accessibility.AccessibilityManager a11y, int from) {
        String title = null;
        List<android.view.accessibility.AccessibilityEvent> events = org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents();
        for (int i = from; i < events.size(); i++) {
            android.view.accessibility.AccessibilityEvent event = events.get(i);
            if (event.getEventType() != android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) continue;
            title = event.getText().isEmpty() ? null : String.valueOf(event.getText().get(0));
        }
        return title;
    }

    private static TextView resultCount(View view) {
        if (view instanceof TextView && !(view instanceof EditText)
                && view.getAccessibilityLiveRegion() == View.ACCESSIBILITY_LIVE_REGION_POLITE
                && !SettingsDialog.RESTART_STATUS.equals(view.getTag())) return (TextView) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = resultCount(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    @Test public void recreationKeepsTheOpenPageItsRowsAndTheSearchQuery() {
        page.navigation.open(page.findPreference(Settings.SANITIZE_SHARING_LINKS.key));
        recreate();
        assertEquals("Privacy", page.navigation.route());
        assertTrue(contains(Settings.SANITIZE_SHARING_LINKS.key));
        // Privacy includes its nine switches, the website under the shared links switch, the SIM region
        // under Spoof SIM region and the address coverage disclosed by this build, under its name and
        // over Reset to defaults.
        assertEquals(12, categoryCount("Privacy"));
        assertEquals(1 + 12 + 1, list().getCount());
        assertTrue(titles().contains("Analytics address coverage"));
        findSearch(dialog.getView()).setText("shared links");
        recreate();
        assertEquals("shared links", findSearch(dialog.getView()).getText().toString());
        assertTrue(contains(Settings.SANITIZE_SHARING_LINKS.key));
        assertTrue(page.navigation.back());
        assertEquals("clearing the search left the page", "Privacy", page.navigation.route());
    }

    /** The top bar's Back and the phone's Back both clear a search first, then leave the page, then close the screen. */
    @Test public void bothBackPathsClearSearchThenLeaveThePageThenClose() {
        for (boolean toolbar : new boolean[]{true, false}) {
            reopenOn("");
            page.navigation.navigate("Feed");
            findSearch(dialog.getView()).setText("Hide ads");
            android.app.Dialog shown = dialog.getDialog();
            if (toolbar) SettingsL10nTest.backOf(dialog).performClick();
            else shown.onBackPressed();
            ShadowLooper.idleMainLooper();
            assertTrue(shown.isShowing());
            assertEquals("", findSearch(dialog.getView()).getText().toString());
            assertEquals("Feed", page.navigation.route());
            if (toolbar) SettingsL10nTest.backOf(dialog).performClick();
            else shown.onBackPressed();
            ShadowLooper.idleMainLooper();
            assertTrue(shown.isShowing());
            assertEquals("", page.navigation.route());
            assertEquals(HOME_ROWS, list().getCount());
            if (toolbar) SettingsL10nTest.backOf(dialog).performClick();
            else shown.onBackPressed();
            ShadowLooper.idleMainLooper();
            assertFalse("Back stayed on the main page", shown.isShowing());
            assertFalse(controller.get().isFinishing());
        }
    }

    // A window as short as the layouts below, 1200 px, so a page and back and clearing a search
    // keep the row in view where it was.
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void aPageAndBackAndSearchClearKeepTheMainPagesRowInView() {
        forceTouchMode(true);
        try {
            layout(dialog.getView(), 1200);
            assertTrue(list().isInTouchMode());
            list().setSelectionFromTop(position("section_Links"), -24);
            layout(dialog.getView(), 1200);
            Preference anchor = (Preference) list().getItemAtPosition(list().getFirstVisiblePosition());
            assertTrue(list().getFirstVisiblePosition() > 0);
            int offset = list().getChildAt(0).getTop();
            tap("section_Feed");
            layout(dialog.getView(), 1200);
            assertEquals("Feed", page.navigation.route());
            assertEquals(0, list().getFirstVisiblePosition());
            assertTrue(page.navigation.back());
            // Source preference updates can arrive before the new page has laid out.
            ((android.widget.BaseAdapter) page.getPreferenceScreen().getRootAdapter()).notifyDataSetChanged();
            layout(dialog.getView(), 1200);
            assertTrue(anchor == list().getItemAtPosition(list().getFirstVisiblePosition()));
            assertEquals(offset, list().getChildAt(0).getTop());
            findSearch(dialog.getView()).setText("shared links");
            assertTrue(contains(Settings.SANITIZE_SHARING_LINKS.key));
            assertTrue(page.navigation.back());
            layout(dialog.getView(), 1200);
            assertEquals("", page.navigation.route());
            assertTrue(anchor == list().getItemAtPosition(list().getFirstVisiblePosition()));
            assertEquals(offset, list().getChildAt(0).getTop());
        } finally {
            forceTouchMode(false);
        }
    }

    /**
     * The bar's name is the screen's heading and so are the group names; a category link is a
     * button that isn't one, and a switch is a switch.
     */
    @Test public void visibleNavigationAndSearchKeepTheirAccessibilityRoles() {
        layout(dialog.getView());
        assertTrue(pageTitle().createAccessibilityNodeInfo().isHeading());
        View label = list().getChildAt(0);
        assertTrue(label.getTag() instanceof SettingsNavigation.GroupLabel);
        assertTrue("a group's name isn't a heading", label.createAccessibilityNodeInfo().isHeading());
        View feed = visibleRow("section_Feed");
        assertEquals(android.widget.Button.class.getName(), String.valueOf(feed.createAccessibilityNodeInfo().getClassName()));
        assertFalse("a link reads as a heading", feed.createAccessibilityNodeInfo().isHeading());
        assertTrue(feed.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
        assertEquals("Feed", page.navigation.route());
        assertTrue(contains(Settings.HIDE_ADS.key));
        findSearch(dialog.getView()).setText("Hide ads");
        layout(dialog.getView());
        View toggle = list().getChildAt(position(Settings.HIDE_ADS.key) - list().getFirstVisiblePosition());
        assertEquals(android.widget.Switch.class.getName(), String.valueOf(toggle.createAccessibilityNodeInfo().getClassName()));
        assertTrue(toggle.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
        assertFalse(Settings.HIDE_ADS.savedValue());
    }

    /** Both coverage states are rendered through the settings dialog's actual layout. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(shadows = AnalyticsCoverageTest.Status.class,
            instrumentedPackages = "app.morphe.extension.hushthreads.settings")
    public void completeAndPartialAnalyticsCoverageAreReadableOffscreen() throws Exception {
        try {
            AnalyticsCoverageTest.Status.included = true;
            for (int mask : new int[]{7, 1}) {
                AnalyticsCoverageTest.Status.mask = mask;
                recreate();
                page.navigation.open(page.findPreference(Settings.DISABLE_ANALYTICS.key));
                assertTrue(titles().contains("Analytics address coverage"));
                capture(mask == 7 ? "analytics-complete" : "analytics-partial", 1734);
            }
        } finally {
            AnalyticsCoverageTest.Status.mask = 0;
            AnalyticsCoverageTest.Status.included = false;
        }
    }

    /** Feed's link describes the feed rules selected for this build, including single-rule builds. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void feedOverviewAndRowsMatchSelectedRules() throws Exception {
        List<EnumSet<PatchFamily>> selections = Arrays.asList(
                EnumSet.of(PatchFamily.HIDE_ADS),
                EnumSet.of(PatchFamily.HIDE_SUGGESTED_USERS),
                EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_SUGGESTED_USERS));
        String[] summaries = {"Sponsored posts in For you and Following",
                "Suggested accounts in your feed", "Ads and suggested accounts in your feed"};
        String[] names = {"ads-only", "suggestions-only", "both-rules"};
        for (int i = 0; i < selections.size(); i++) {
            PatchFamily.inBuildForTests = selections.get(i);
            recreate();
            assertTrue(contains("section_Feed"));
            Preference feed = (Preference) list().getItemAtPosition(position("section_Feed"));
            assertEquals(summaries[i], String.valueOf(feed.getSummary()));
            capture("feed-overview-" + names[i]);
            tap("section_Feed");
            assertEquals(selections.get(i).contains(PatchFamily.HIDE_ADS), contains(Settings.HIDE_ADS.key));
            assertEquals(selections.get(i).contains(PatchFamily.HIDE_SUGGESTED_USERS),
                    contains(Settings.HIDE_SUGGESTED_USERS.key));
            ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
            capture("feed-" + names[i]);
            // Back on the main page, so the next build's screen opens there.
            assertTrue(page.navigation.back());
            assertEquals("", page.navigation.route());
        }
        PatchFamily.inBuildForTests = EnumSet.noneOf(PatchFamily.class);
        recreate();
        assertFalse(contains("section_Feed"));
    }

    /**
     * A build with one feed switch gets a Feed line about that switch. Builds without Hide ads used
     * to fall through to "Sponsored posts in For you and Following".
     */
    @Test
    public void feedLineNamesTheOnlyFeedSwitchInTheBuild() {
        Object[][] cases = {
                {PatchFamily.HIDE_ADS, "Sponsored posts in For you and Following"},
                {PatchFamily.HIDE_SUGGESTED_USERS, "Suggested accounts in your feed"},
                {PatchFamily.RETURN_REFRESH, "Where you left off in your feed"},
                {PatchFamily.VIDEO_AUTOPLAY, "Videos in your feed"},
                {PatchFamily.VIDEO_LOOPING, "Videos in your feed"},
                {PatchFamily.HIDE_INTEREST_PROMPTS, "Interest prompts in your feed"},
                {PatchFamily.HIDE_LIVE_CHATS, "Live Chats cards in your feed"},
                {PatchFamily.HIDE_REPOSTS, "Reposts in your feed"},
                {PatchFamily.HIDE_AI_LABELED_POSTS, "AI-labeled posts in your feed"},
                {PatchFamily.HIDE_META_AI, "Ask Meta AI in search and on posts"},
                {PatchFamily.HIDE_TRENDS, "Trends and promo cards in your feed"},
                {PatchFamily.HIDE_ACTIVITY_SUGGESTIONS, "Suggestions in your Activity list"},
                {PatchFamily.MAX_IMAGE_QUALITY, "Full size photos in your feed"},
                {PatchFamily.SWIPE_TO_SEARCH, "Swiping from your feed into Search"},
        };
        for (Object[] each : cases) {
            PatchFamily family = (PatchFamily) each[0];
            PatchFamily.inBuildForTests = EnumSet.of(family);
            assertEquals(family.name(), each[1], SettingsNavigation.feedDetail());
            recreate();
            assertTrue(family.name(), contains("section_Feed"));
            Preference feed = (Preference) list().getItemAtPosition(position("section_Feed"));
            assertEquals(family.name(), each[1], String.valueOf(feed.getSummary()));
        }
        PatchFamily.inBuildForTests = EnumSet.noneOf(PatchFamily.class);
        assertNull(SettingsNavigation.feedDetail());
    }

    /**
     * Whichever single patch a build carries, a Feed or Comments link on the main page says what its
     * page holds. A family added to either page without a line of its own left the link bare.
     */
    @Test
    public void everyFeedAndCommentsLinkSaysWhatItsPageHolds() {
        for (PatchFamily family : PatchFamily.values()) {
            PatchFamily.inBuildForTests = EnumSet.of(family);
            recreate();
            for (String section : Arrays.asList("section_Feed", "section_Comments")) {
                if (!contains(section)) continue;
                Preference link = (Preference) list().getItemAtPosition(position(section));
                assertFalse(family.name() + " " + section, android.text.TextUtils.isEmpty(link.getSummary()));
            }
        }
    }

    /** Comments' line follows the filters in the build: replies first, the feed when it's the only one. */
    @Test
    public void commentsLineFollowsTheBuild() {
        Object[][] cases = {
                {EnumSet.of(PatchFamily.FILTER_COMMENTS), "Spam replies by words or links"},
                {EnumSet.of(PatchFamily.FILTER_FEED_POSTS), "Feed posts by words or domains"},
                {EnumSet.of(PatchFamily.FILTER_COMMENTS, PatchFamily.FILTER_FEED_POSTS), "Spam replies by words or links"},
        };
        for (Object[] each : cases) {
            @SuppressWarnings("unchecked") EnumSet<PatchFamily> build = (EnumSet<PatchFamily>) each[0];
            PatchFamily.inBuildForTests = build;
            recreate();
            Preference comments = (Preference) list().getItemAtPosition(position("section_Comments"));
            assertEquals(build.toString(), each[1], String.valueOf(comments.getSummary()));
        }
    }

    /** Posts' line names Copy text, then the post times and the post buttons when the build has them. */
    @Test
    public void postsLineFollowsTheBuild() {
        Object[][] cases = {
                {EnumSet.noneOf(PatchFamily.class), "Copy text when you hold a post"},
                {EnumSet.of(PatchFamily.EXACT_POST_TIMES), "Copy text and exact post times"},
                {EnumSet.of(PatchFamily.HIDE_POST_BUTTONS), "Copy text and the buttons on posts"},
                {EnumSet.of(PatchFamily.HOLD_TO_REPOST), "Copy text and the buttons on posts"},
                {EnumSet.of(PatchFamily.EXACT_POST_TIMES, PatchFamily.HOLD_TO_REPOST),
                        "Copy text, post times and post buttons"},
                {EnumSet.of(PatchFamily.EXACT_POST_TIMES, PatchFamily.HIDE_POST_BUTTONS, PatchFamily.HOLD_TO_REPOST),
                        "Copy text, post times and post buttons"},
        };
        for (Object[] each : cases) {
            @SuppressWarnings("unchecked") EnumSet<PatchFamily> build = (EnumSet<PatchFamily>) each[0];
            PatchFamily.inBuildForTests = build;
            assertEquals(build.toString(), each[1], SettingsNavigation.postsDetail());
            recreate();
            Preference posts = (Preference) list().getItemAtPosition(position("section_Posts"));
            assertEquals(build.toString(), each[1], String.valueOf(posts.getSummary()));
        }
    }

    /** Every page is rendered with the same viewport as the design reference. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderEveryPageAndSearchOffscreen() throws Exception {
        capture("00-overview", 1734);
        // The main page's own rows at its foot, over the build line.
        list().setSelection(list().getCount() - 1);
        capture("00-overview-bottom", 1734);
        assertVisible(HushThreadsPreferenceFragment.SUPPORT);
        assertEquals("Support HushThreads", String.valueOf(((Preference) list().getItemAtPosition(
                position(HushThreadsPreferenceFragment.SUPPORT))).getTitle()));
        page.navigation.setSuspendedOpen(true);
        list().setSelection(list().getCount() - 1);
        capture("00-overview-suspended", 1734);
        page.navigation.setSuspendedOpen(false);
        for (Preference section : page.sections()) {
            page.navigation.open(section);
            String name = section.getTitle().toString().toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", "-");
            int height = name.equals("feed") ? 1829 : 1734;
            capture(name, height);
            if (list().canScrollVertically(1)) {
                list().setSelection(list().getCount() - 1);
                capture(name + "-end", height);
            }
        }
        page.navigation.navigate("Appearance");
        AbstractPreferenceFragment.restartPending.add(Settings.PURE_BLACK.key);
        page.navigation.restartChanged();
        capture("appearance-restart-waiting");
        AbstractPreferenceFragment.restartPending.clear();
        page.navigation.restartChanged();
        tap(Settings.PURE_BLACK.key);
        tap(SettingsNavigation.RESET);
        capture("appearance-reset-undo");
        dialog.hideUndo();
        page.navigation.navigate("");
        findSearch(dialog.getView()).setText("links");
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        capture("search-results");
        findSearch(dialog.getView()).requestFocus();
        capture("search-focused");
        findSearch(dialog.getView()).setText("noSuchSetting987654");
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        capture("search-empty");
        page.navigation.back();
        page.navigation.navigate("Feed");
        DescriptionInfo.open(controller.get(), page.findPreference(Settings.HIDE_ADS.key));
        AlertDialog help = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        captureDialog("dialog-help-hide-ads", help);
        help.dismiss();
        page.navigation.navigate("Pause, backup and diagnostics");
        Preference export = page.findPreference("action_export_diagnostic_report");
        export.getOnPreferenceClickListener().onPreferenceClick(export);
        AlertDialog report = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        captureDialog("dialog-report", report);
        report.dismiss();
        page.navigation.navigate("Downloads");
        for (String[] action : new String[][]{
                {app.morphe.extension.hushthreads.download.SaveSettings.DOWNLOAD_QUALITY.key, "dialog-quality"},
                {app.morphe.extension.hushthreads.download.SaveSettings.SAVE_FOLDER.key, "dialog-folder"},
                {app.morphe.extension.hushthreads.download.SaveSettings.FILENAME_TEMPLATE.key, "dialog-filename"}}) {
            tap(action[0]);
            AlertDialog choice = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
            captureDialog(action[1], choice);
            choice.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        }
        page.navigation.navigate("Pause, backup and diagnostics");
        page.pendingImport = SettingsBackup.parse("{\"format\":\"hushthreads-settings\",\"schema\":1,\"settings\":{\"hushthreads_hide_ads\":false}}").toBundle();
        SettingsBackupPreference.onPageResumed(page);
        captureDialog("dialog-import", page.importPreview);
        page.importPreview.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        page.navigation.navigate("About");
        PreferenceCategory about = (PreferenceCategory) page.sections().get(page.sections().size() - 1);
        Preference licenses = null;
        for (int i = 0; i < about.getPreferenceCount(); i++) {
            if ("Licenses".contentEquals(about.getPreference(i).getTitle())) licenses = about.getPreference(i);
        }
        assertNotNull("no Licenses under About", licenses);
        licenses.getOnPreferenceClickListener().onPreferenceClick(licenses);
        AlertDialog notice = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        captureDialog("dialog-licenses", notice);
        notice.dismiss();
        // Back on the main page, so the screen recreated below opens there.
        page.navigation.navigate("");

        PatchFamily.inBuildForTests = PatchFamily.DEFAULT_SELECTION;
        recreate();
        assertTrue("the default overview isn't the main page", contains("section_Feed"));
        capture("default-overview", 1734);
        for (Preference section : page.sections()) {
            page.navigation.open(section);
            String name = section.getTitle().toString().toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", "-");
            capture("default-" + name, name.equals("feed") ? 1829 : 1734);
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "ar-rXB-ldrtl-w390dp-h844dp-night-xhdpi")
    public void largeRightToLeftPagesKeepTheirCompleteText() throws Exception {
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            capture("large-rtl-overview");
            for (Preference section : page.sections()) {
                page.navigation.open(section);
                layout(dialog.getView());
                assertUncutText(dialog.getView());
            }
            capture("large-rtl-about");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    /**
     * Brazilian Portuguese runs longer than English. Every section still wraps its
     * whole text at twice the text size, and the table is the one on screen.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "pt-rBR-w390dp-h844dp-night-xhdpi")
    public void brazilianPortuguesePagesKeepTheirCompleteText() throws Exception {
        assertEquals("Privacidade", String.valueOf(page.sections().get(1).getTitle()));
        capture("pt-br-overview");
        page.navigation.navigate("Privacy");
        capture("pt-br-privacy");
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            for (Preference section : page.sections()) {
                page.navigation.open(section);
                layout(dialog.getView());
                assertUncutText(dialog.getView());
            }
            page.navigation.navigate("Privacy");
            capture("pt-br-large-privacy");
            page.navigation.navigate("Links");
            capture("pt-br-large-links");
            page.navigation.navigate("Pause, backup and diagnostics");
            capture("pt-br-large-pause");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void recoveryKeepsRetryAndBackVisible() throws Exception {
        dialog.dismiss();
        controller.get().getFragmentManager().executePendingTransactions();
        HushThreadsPreferenceFragment.failNextInitialization = new IllegalStateException("render recovery");
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
        capture("recovery");
        assertNull(page.navigation);
        assertEquals(3, list().getCount());
        assertUncutText(dialog.getView());
    }

    private static void assertUncutText(View view) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view instanceof android.widget.TextView && !(view instanceof EditText)) {
            android.text.Layout text = ((android.widget.TextView) view).getLayout();
            if (text != null) for (int line = 0; line < text.getLineCount(); line++) assertEquals(0, text.getEllipsisCount(line));
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) assertUncutText(group.getChildAt(i));
        }
    }

    private void captureDialog(String name, AlertDialog modal) throws Exception {
        assertNotNull(modal);
        layout(dialog.getView());
        ShadowLooper.idleMainLooper();
        View content = modal.getWindow().getDecorView();
        assertTrue(content.getWidth() > 0 && content.getHeight() > 0);
        Bitmap image = Bitmap.createBitmap(780, 1688, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        dialog.getView().draw(canvas);
        canvas.drawColor(0x99000000);
        canvas.translate((780 - content.getWidth()) / 2f, (1688 - content.getHeight()) / 2f);
        content.draw(canvas);
        File folder = new File("build/reports/settings-design");
        assertTrue(folder.isDirectory() || folder.mkdirs());
        try (FileOutputStream out = new FileOutputStream(new File(folder, name + ".png"))) {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        image.recycle();
    }

    private void capture(String name) throws Exception {
        capture(name, 1688);
    }

    private void capture(String name, int height) throws Exception {
        File folder = new File("build/reports/settings-design");
        assertTrue(folder.isDirectory() || folder.mkdirs());
        View root = dialog.getView();
        layout(root, height);
        // Match the reference raster density while keeping the native viewport 390 dp wide.
        int width = height == 1734 ? 841 : height == 1829 ? 819 : 780;
        float densityScale = width / 780f;
        Bitmap image = Bitmap.createBitmap(width, Math.round(height * densityScale), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.scale(densityScale, densityScale);
        root.draw(canvas);
        try (FileOutputStream out = new FileOutputStream(new File(folder, name + ".png"))) {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        image.recycle();
    }

    private static void layout(View root) {
        layout(root, 1688);
    }

    private static void layout(View root, int height) {
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, height);
        ShadowLooper.idleMainLooper();
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, height);
    }

    private void recreate() {
        controller.recreate();
        ShadowLooper.idleMainLooper();
        dialog = (SettingsDialog) controller.get().getFragmentManager().findFragmentByTag("hushthreads_settings");
        assertNotNull(dialog);
        page = page(dialog);
    }

    /** Closes the screen and shows it again the way a restart does, on [state]. */
    private void reopenOn(String state) {
        if (dialog != null && dialog.isAdded()) dialog.dismissAllowingStateLoss();
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        dialog = SettingsDialog.onPage(state);
        dialog.show(controller.get().getFragmentManager(), "hushthreads_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = page(dialog);
        assertNotNull(page.navigation);
    }

    private void reopenFromRestart() {
        String state = ReopenSettingsAfterRestart.takeFresh(Setting.preferences.preferences, android.os.SystemClock.elapsedRealtime());
        assertNotNull("restart did not save where settings was", state);
        assertNull("restart state was not consumed",
                ReopenSettingsAfterRestart.takeFresh(Setting.preferences.preferences, android.os.SystemClock.elapsedRealtime()));
        AbstractPreferenceFragment.restartPending.clear();
        reopenOn(state);
    }

    /** The main page's bar: Back, HushThreads' logo and name, Pause and the search button, the field folded. */
    private void assertMainToolbar() {
        assertEquals("HushThreads", pageTitle().getText().toString());
        assertTrue(pageTitle().isAccessibilityHeading());
        assertEquals(View.VISIBLE, statusAction().getVisibility());
        assertEquals(View.VISIBLE, dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON).getVisibility());
        assertEquals(View.GONE, ((View) findSearch(dialog.getView()).getParent()).getVisibility());
    }

    /** A category page's bar: Back, the page's name and the search button, the field folded. */
    private void assertCategoryToolbar(String title) {
        assertEquals(title, pageTitle().getText().toString());
        assertEquals("Pause showed on " + title, View.GONE, statusAction().getVisibility());
        assertEquals(View.GONE, dialog.getView().findViewWithTag(SettingsHeader.ROW).getVisibility());
        assertEquals(View.VISIBLE, dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON).getVisibility());
        assertEquals(View.GONE, ((View) findSearch(dialog.getView()).getParent()).getVisibility());
    }

    private void forceTouchMode(boolean touch) {
        Object root = org.robolectric.util.ReflectionHelpers.callInstanceMethod(
                dialog.getDialog().getWindow().getDecorView(), "getViewRootImpl");
        org.robolectric.util.ReflectionHelpers.callInstanceMethod(root, "ensureTouchMode",
                org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, touch));
    }

    private void assertVisible(String key) {
        int row = position(key);
        assertTrue(key + " is off screen at " + row + " of " + list().getFirstVisiblePosition() + ".."
                        + list().getLastVisiblePosition(),
                row >= list().getFirstVisiblePosition() && row <= list().getLastVisiblePosition());
    }

    private View visibleRow(String key) {
        assertVisible(key);
        return list().getChildAt(position(key) - list().getFirstVisiblePosition());
    }

    private static HushThreadsPreferenceFragment page(SettingsDialog dialog) {
        return (HushThreadsPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
    }

    private ListView list() { return dialog.getView().findViewById(android.R.id.list); }

    private boolean contains(String key) {
        return position(key) >= 0;
    }

    private int position(String key) {
        for (int i = 0; i < list().getCount(); i++) {
            if (key.equals(((Preference) list().getItemAtPosition(i)).getKey())) return i;
        }
        return -1;
    }

    private List<String> titles() {
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < list().getCount(); i++) titles.add(String.valueOf(((Preference) list().getItemAtPosition(i)).getTitle()));
        return titles;
    }

    private static Map<String, Object> savedValues() {
        Map<String, Object> values = new TreeMap<>();
        for (Setting<?> setting : Setting.allLoadedSettings()) values.put(setting.key, setting.savedValue());
        return values;
    }

    private void tap(String key) {
        for (int i = 0; i < list().getCount(); i++) {
            if (!key.equals(((Preference) list().getItemAtPosition(i)).getKey())) continue;
            View row = list().getAdapter().getView(i, null, list());
            assertTrue(list().performItemClick(row, i, list().getAdapter().getItemId(i)));
            ShadowLooper.idleMainLooper();
            return;
        }
        fail("No visible row " + key);
    }

    private static EditText findSearch(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findSearch(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // Disclosure behavior ported from Hushfacebook 814acd23.
    @Test public void theOverviewNamesTheDefaultPatchesABuildLacks() {
        assertFalse(contains(HushThreadsPreferenceFragment.MISSING_DEFAULTS));
        controller.close();
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.inBuildForTests.remove(PatchFamily.VERSION_CODE);
        PatchFamily.inBuildForTests.remove(PatchFamily.HIDE_SUGGESTED_USERS);
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
        Map<String, Object> before = savedValues();

        // With no card to sit under, the line opens the page and the first group's name follows it.
        assertEquals(HOME_ROWS + 1, list().getCount());
        assertEquals(0, position(HushThreadsPreferenceFragment.MISSING_DEFAULTS));
        assertTrue(list().getItemAtPosition(1) instanceof SettingsNavigation.GroupLabel);
        Preference row = (Preference) list().getItemAtPosition(0);
        assertEquals("1 default patch isn't in this build", String.valueOf(row.getTitle()));
        assertEquals("Tap to see which.", String.valueOf(row.getSummary()));
        tap(HushThreadsPreferenceFragment.MISSING_DEFAULTS);
        assertEquals("Not in this build: " + L10n.isolate("Hide suggested users") + ". Morphe Manager selects it by "
                + "default. Patch again with it selected to get what it does.", String.valueOf(row.getSummary()));
        tap(HushThreadsPreferenceFragment.MISSING_DEFAULTS);
        assertEquals("Tap to see which.", String.valueOf(row.getSummary()));
        assertEquals(before, savedValues());

        // Paused, the card comes first and the line sits under it.
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        recreate();
        assertEquals("HushThreads is paused", String.valueOf(((Preference) list().getItemAtPosition(0)).getTitle()));
        assertEquals(1, position(HushThreadsPreferenceFragment.MISSING_DEFAULTS));
        assertTrue(list().getItemAtPosition(2) instanceof SettingsNavigation.GroupLabel);
        BaseSettings.PAUSED.resetToDefault();
        PauseForTests.resume();

        controller.close();
        PatchFamily.inBuildForTests.remove(PatchFamily.HIDE_ADS);
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
        row = (Preference) list().getItemAtPosition(position(HushThreadsPreferenceFragment.MISSING_DEFAULTS));
        assertEquals("2 default patches aren't in this build", String.valueOf(row.getTitle()));
        tap(HushThreadsPreferenceFragment.MISSING_DEFAULTS);
        assertEquals("Not in this build: " + L10n.isolate("Hide ads") + " and "
                + L10n.isolate("Hide suggested users") + ". Morphe Manager selects them by default. Patch again with "
                + "them selected to get what they do.", String.valueOf(row.getSummary()));
    }
}
