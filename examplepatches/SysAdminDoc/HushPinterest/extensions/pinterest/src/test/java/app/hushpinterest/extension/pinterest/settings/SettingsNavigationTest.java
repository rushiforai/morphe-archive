/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.SwitchPreference;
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

import app.hushpinterest.extension.pinterest.NativeDialogCapture;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.AppLanguage;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.FailingStore;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;
import app.hushpinterest.extension.shared.settings.Setting;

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
    private HushPinterestPreferenceFragment page;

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
        PatchFamily.capabilitiesForTests = null;
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_AI_PINS.resetToDefault();
        BaseSettings.PAUSED.resetToDefault();
        BaseSettings.DEBUG.resetToDefault();
        BaseSettings.HUSH_LANGUAGE.resetToDefault();
        BaseSettings.RISK_NOTICE_DISMISSED.resetToDefault();
        org.robolectric.RuntimeEnvironment.getApplication()
                .getSharedPreferences(SettingsNavigation.VIEW_STORE, Context.MODE_PRIVATE).edit().clear().commit();
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.clear();
        app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart.setRestarterForTests(null);
        PauseForTests.resume();
    }

    /**
     * The main page with nothing paused or waiting: five group names over the ten categories, then
     * Report a problem, Show all settings as a list, Show categories as a grid, Export and Import,
     * If your account gets suspended and Support HushPinterest.
     */
    private static final int HOME_ROWS = 22;

    /** The route IDs, which stay English whatever language the titles are in, in home page order. */
    private static final String[] PAGES = {"Feed", "Privacy", "Pin actions", "Interface", "Links", "Notifications",
            "Pinterest's own settings", "Updates", "Pause, backup and diagnostics", "About"};

    @Test @Config(sdk = {29, 30, 33, 36})
    public void homeAndEveryCategoryAreReachableWithoutRemovingTheModel() {
        assertNotNull(page.navigation);
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(10, page.sections().size());
        int total = page.getPreferenceScreen().getRootAdapter().getCount();
        Map<String, Object> before = savedValues();
        assertFalse("Quick setups is back", titles().contains("Quick setups"));
        assertFalse(titles().contains("More settings"));
        assertFalse("the card shows with nothing to say", titles().contains("HushPinterest is on"));
        for (Preference section : page.sections()) {
            // Every page has its own row on the main page, so it's one tap away.
            String row = null;
            for (String id : PAGES) if (L10n.t(id).contentEquals(section.getTitle())) row = "section_" + id;
            assertTrue(section.getTitle() + " has no row on the main page", row != null && contains(row));
            tap(row);
            assertEquals(String.valueOf(section.getTitle()), screenTitle());
            // The page starts with its tile and name, then its rows as they are in the model, and
            // ends with Reset to defaults when it has a switch or pick that can go back.
            Preference hero = (Preference) list().getItemAtPosition(0);
            assertTrue(row + " doesn't start with its name", hero instanceof SettingsNavigation.Hero);
            assertEquals(String.valueOf(section.getTitle()), String.valueOf(hero.getTitle()));
            int children = ((PreferenceCategory) section).getPreferenceCount();
            for (int child = 0; child < children; child++) {
                assertSame("the visible row is a copy in " + row,
                        ((PreferenceCategory) section).getPreference(child), list().getItemAtPosition(child + 1));
            }
            boolean reset = contains(SettingsNavigation.RESET);
            if (reset) assertEquals(row, list().getCount() - 1, position(SettingsNavigation.RESET));
            assertEquals(row, 1 + children + (reset ? 1 : 0), list().getCount());
            assertFalse("a main page row on " + section.getTitle(), contains(SettingsNavigation.REPORT));
            assertEquals(total, page.getPreferenceScreen().getRootAdapter().getCount());
            assertNotNull(page.findPreference(Settings.HIDE_ADS.key));
            // And one Back from it: no page sits behind another.
            assertTrue(page.navigation.back());
            assertEquals("", page.navigation.route());
            assertEquals(HOME_ROWS, list().getCount());
            assertFalse(section.getTitle() + " wasn't opened from the main page", page.navigation.back());
        }
        assertEquals(HOME_ROWS, list().getCount());
        page.navigation.navigate("Feed");
        assertTrue("Feed has no Reset to defaults", contains(SettingsNavigation.RESET));
        page.navigation.navigate("");
        assertNothingChanged(before);
    }

    /**
     * The categories sit under five names, each on a colored 30 dp tile, Privacy first, and the
     * main page's own rows follow: Report a problem orange, the list and grid views grey, Export
     * and Import green, If your account gets suspended red and Support HushPinterest pink, last.
     */
    @Test public void theMainPageGroupsItsCategoriesAndEndsWithItsOwnRows() {
        Object[][] expected = {
                {"Privacy"}, {"section_Privacy", CategoryTiles.INDIGO},
                {"Content"}, {"section_Feed", CategoryTiles.CYAN}, {"section_Links", CategoryTiles.TEAL},
                {"Media and storage"}, {"section_Pin actions", CategoryTiles.GREEN},
                {"Look"}, {"section_Interface", CategoryTiles.INDIGO},
                {"App"}, {"section_Notifications", CategoryTiles.RED},
                {"section_Pinterest's own settings", CategoryTiles.INDIGO}, {"section_Updates", CategoryTiles.TEAL},
                {"section_Pause, backup and diagnostics", CategoryTiles.GREEN}, {"section_About", CategoryTiles.INDIGO},
                {SettingsNavigation.REPORT, CategoryTiles.ORANGE}, {SettingsNavigation.LIST_TOGGLE, CategoryTiles.GREY},
                {SettingsNavigation.GRID_TOGGLE, CategoryTiles.GREY},
        };
        for (int i = 0; i < expected.length; i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (expected[i].length == 1) {
                assertTrue(i + " isn't a group's name: " + row.getTitle(), row instanceof SettingsNavigation.GroupLabel);
                assertEquals(expected[i][0], String.valueOf(row.getTitle()));
                assertFalse("a group's name takes a tap", list().getAdapter().isEnabled(i));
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
        assertEquals(HushPinterestPreferenceFragment.SUPPORT, support.getKey());
        assertEquals(CategoryTiles.PINK, CategoryTiles.color(support));
        assertEquals("Support isn't last", HOME_ROWS, at);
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
     * If your account gets suspended opens where it is: four steps and a link to Pinterest's help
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
        assertEquals("Appeal from Pinterest's help page below, using the email on your account. "
                        + "Pinterest looks at it and gets back to you.",
                String.valueOf(((Preference) list().getItemAtPosition(at + 2)).getSummary()));
        assertEquals("When you're back in, turn off the switches marked with a red ! if you'd rather not risk it again.",
                String.valueOf(((Preference) list().getItemAtPosition(at + 4)).getSummary()));
        assertEquals(at + 5, position(SettingsNavigation.SUSPENDED_HELP));
        assertFalse("a step takes a tap", list().getAdapter().isEnabled(at + 1));
        assertEquals("Support isn't last with the steps open",
                HushPinterestPreferenceFragment.SUPPORT, ((Preference) list().getItemAtPosition(at + 6)).getKey());

        tap(SettingsNavigation.SUSPENDED_HELP);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertEquals(HushPinterestPreferenceFragment.SUSPENDED_HELP_URL, started.getDataString());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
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
        assertNothingChanged(before);
    }

    /**
     * About your account sits at the top of the main page only, says in one line what the red !
     * means, and has a Got it that takes it away for good. See them lists the red ! switches, and
     * the whole note, with what's been seen happen to accounts so far, is under About.
     */
    @Test public void theRiskNoticeStaysOnTheMainPageUntilGotIt() {
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        assertNotNull("no About your account notice", notice);
        assertEquals(View.VISIBLE, notice.getVisibility());
        String text = allText(notice);
        assertTrue(text, text.contains("About your account"));
        assertTrue(text, text.contains("Pinterest can see the switches with a red !, so leave those off if you're worried."));
        assertFalse("the card still holds the whole note", text.contains("So far we haven't seen"));
        assertFalse("the notice claims bans nobody reported", text.toLowerCase(java.util.Locale.US).contains("can get banned"));
        // Title and line read at a row's sizes (17sp and 14sp, as in HushGram's card), not smaller.
        float sp = notice.getResources().getDisplayMetrics().scaledDensity;
        assertEquals(17 * sp, textView(notice, "About your account").getTextSize(), 0.01f);
        assertEquals(14 * sp, textView(notice, "Pinterest can see the switches").getTextSize(), 0.01f);

        TextView seeThem = dialog.getView().findViewWithTag(SettingsDialog.RISK_SEE_THEM);
        assertEquals(View.VISIBLE, seeThem.getVisibility());
        assertEquals(android.widget.Button.class.getName(), String.valueOf(seeThem.createAccessibilityNodeInfo().getClassName()));
        assertTrue(seeThem.performClick());
        ShadowLooper.idleMainLooper();
        android.app.AlertDialog marked = (android.app.AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        assertNotNull("See them opened nothing", marked);
        assertTrue(marked.isShowing());
        assertTrue("See them didn't list the red ! switches", marked.getListView().getCount() > 0);
        marked.dismiss();
        ShadowLooper.idleMainLooper();

        page.navigation.navigate("About");
        tap(HushPinterestPreferenceFragment.ABOUT_ACCOUNT);
        ShadowLooper.idleMainLooper();
        android.app.AlertDialog note = (android.app.AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        assertTrue(note.isShowing());
        TextView message = note.findViewById(android.R.id.message);
        assertEquals(SettingsDialog.riskText(), message.getText().toString());
        assertTrue(message.getText().toString().contains("So far we haven't seen any reports of Pinterest accounts being banned"));
        note.dismiss();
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

    /**
     * Show all settings as a list puts every page's rows under their headings on the main page,
     * with the switch back to the categories under search. The choice is kept for the next open.
     */
    @Test public void theListViewShowsEverySettingUnderItsHeadingAndIsKept() {
        Map<String, Object> before = savedValues();
        tap(SettingsNavigation.LIST_TOGGLE);
        assertTrue(page.navigation.listMode());
        assertEquals("", page.navigation.route());
        int rows = 0;
        for (Preference section : page.sections()) {
            assertTrue("no heading for " + section.getTitle(), position(section) >= 0);
            rows += 1 + ((PreferenceCategory) section).getPreferenceCount();
        }
        // The headings and their rows, Report a problem, If your account gets suspended and Support.
        assertEquals(rows + 3, list().getCount());
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertFalse("the list view kept the switch to itself", contains(SettingsNavigation.LIST_TOGGLE));
        assertFalse(contains(SettingsNavigation.GRID_TOGGLE));
        assertEquals(HushPinterestPreferenceFragment.SUPPORT,
                ((Preference) list().getItemAtPosition(list().getCount() - 1)).getKey());
        View back = dialog.getView().findViewWithTag(SettingsDialog.VIEW_TOGGLE);
        assertNotNull("no way back to the categories", back);
        assertEquals(View.VISIBLE, back.getVisibility());
        assertEquals("Show settings by category\n", allText(back));

        recreate();
        assertTrue("the list view wasn't kept", page.navigation.listMode());
        assertEquals(rows + 3, list().getCount());
        back = dialog.getView().findViewWithTag(SettingsDialog.VIEW_TOGGLE);
        assertTrue(back.performClick());
        ShadowLooper.idleMainLooper();
        assertFalse(page.navigation.listMode());
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals(View.GONE, back.getVisibility());
        assertNothingChanged(before);
    }

    /**
     * Show categories as a grid swaps the rows and their group names for one tile per category,
     * kept for the next open, and the same row brings the rows back.
     */
    @Test public void theGridViewShowsATilePerCategoryAndIsKept() {
        Map<String, Object> before = savedValues();
        tap(SettingsNavigation.GRID_TOGGLE);
        assertTrue(page.navigation.gridMode());
        assertEquals("Show categories as rows", titleOf(SettingsNavigation.GRID_TOGGLE));
        assertFalse(contains("section_Feed"));
        for (Preference row : rows()) assertFalse("a group name over the tiles", row instanceof SettingsNavigation.GroupLabel);
        assertEquals("Report a problem isn't right under the tiles", 1, position(SettingsNavigation.REPORT));
        recreate();
        assertTrue("the grid wasn't kept", page.navigation.gridMode());
        tap(SettingsNavigation.GRID_TOGGLE);
        assertFalse(page.navigation.gridMode());
        assertEquals("Show categories as a grid", titleOf(SettingsNavigation.GRID_TOGGLE));
        assertEquals(HOME_ROWS, list().getCount());
        assertNothingChanged(before);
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

    /** The first TextView under [view] whose text starts with [start]. */
    private static TextView textView(View view, String start) {
        if (view instanceof TextView && ((TextView) view).getText().toString().startsWith(start)) return (TextView) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = textView(group.getChildAt(i), start);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The bound row on screen for [key]. */
    private View visibleRow(String key) {
        for (int i = 0; i < list().getChildCount(); i++) {
            View child = list().getChildAt(i);
            if (child.getTag() instanceof Preference && key.equals(((Preference) child.getTag()).getKey())) return child;
        }
        throw new AssertionError("no row on screen for " + key);
    }

    private List<Preference> rows() {
        List<Preference> rows = new ArrayList<>();
        for (int i = 0; i < list().getCount(); i++) rows.add((Preference) list().getItemAtPosition(i));
        return rows;
    }

    private int position(Preference item) {
        for (int i = 0; i < list().getCount(); i++) if (list().getItemAtPosition(i) == item) return i;
        return -1;
    }

    @Test public void theHomePageEndsWithSupportWhichOpensKoFi() {
        Map<String, Object> before = savedValues();
        int last = list().getCount() - 1;
        Preference row = (Preference) list().getItemAtPosition(last);
        assertEquals(HushPinterestPreferenceFragment.SUPPORT, row.getKey());
        assertEquals("Support HushPinterest", String.valueOf(row.getTitle()));
        // The row is its name alone. It had "Buy me a coffee on Ko-fi" under it until that line was dropped.
        assertNull("the support row has a line under its name again", row.getSummary());
        assertEquals(SettingsNavigation.SUSPENDED, ((Preference) list().getItemAtPosition(last - 1)).getKey());
        assertTrue(list().getAdapter().isEnabled(last));

        tap(HushPinterestPreferenceFragment.SUPPORT);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertEquals("https://ko-fi.com/X8K126YVER", started.getDataString());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue("the page would open inside Pinterest's task",
                (started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertNull(started.getComponent());
        assertEquals("the tap left the home page", last + 1, list().getCount());

        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(true);
        tap(HushPinterestPreferenceFragment.SUPPORT);
        assertEquals("No app can open " + L10n.isolate("ko-fi.com/X8K126YVER") + ".",
                ShadowToast.getTextOfLatestToast());
        assertFalse(controller.get().isFinishing());
        assertNothingChanged(before);
    }

    /** The Notifications page leads to Android's page for this app's notifications, and a search finds the way. */
    @Test public void theNotificationsPageOpensAndroidsNotificationSettingsAndChangesNothing() {
        Map<String, Object> before = savedValues();
        page.navigation.navigate("Notifications");
        assertTrue(contains(Settings.FIX_PUSH_NOTIFICATIONS.key));
        tap(HushPinterestPreferenceFragment.NOTIFICATION_SETTINGS);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS, started.getAction());
        assertEquals(controller.get().getPackageName(), started.getStringExtra(android.provider.Settings.EXTRA_APP_PACKAGE));
        assertNothingChanged(before);

        while (page.navigation.back()) { }
        findSearch(dialog.getView()).setText("notification settings");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue(contains(HushPinterestPreferenceFragment.NOTIFICATION_SETTINGS));
    }

    @Test public void categoryClickChangesOnlyTheSettingWhoseRowWasTapped() {
        assertTrue(page.navigation.open(page.findPreference(Settings.HIDE_AI_PINS.key)));
        // It joined Manager's default selection with its switch off.
        assertFalse(Settings.HIDE_AI_PINS.savedValue());
        tap(Settings.HIDE_AI_PINS.key);
        assertTrue(Settings.HIDE_AI_PINS.savedValue());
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
        for (String id : PAGES) assertNotNull("no chip for " + id, strip.findViewWithTag(CategoryStrip.CHIP + id));
        assertTrue(strip.findViewWithTag(CategoryStrip.CHIP + "Pin actions").performClick());
        ShadowLooper.idleMainLooper();
        assertEquals("Pin actions", page.navigation.route());
        assertEquals("Pin actions", ((CategoryStrip) strip).shown());
        assertTrue(contains(Settings.DOWNLOAD_PINS.key));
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
        assertNothingChanged(before);
    }

    /** A category page's tabs run in the order the main page's group cards list the categories. */
    @Test public void theTabsFollowTheMainPagesGroupOrder() {
        List<String> mainPage = new ArrayList<>();
        for (int i = 0; i < list().getCount(); i++) {
            String key = ((Preference) list().getItemAtPosition(i)).getKey();
            if (key != null && key.startsWith("section_")) mainPage.add(key.substring("section_".length()));
        }
        assertEquals("categories on the main page", PAGES.length, mainPage.size());
        page.navigation.navigate(mainPage.get(mainPage.size() - 1));
        ShadowLooper.idleMainLooper();
        android.view.ViewGroup tabs = (android.view.ViewGroup) ((CategoryStrip) dialog.getView()
                .findViewWithTag(CategoryStrip.TAG)).getChildAt(0);
        List<String> tabOrder = new ArrayList<>();
        for (int i = 0; i < tabs.getChildCount(); i++) {
            tabOrder.add(String.valueOf(tabs.getChildAt(i).getTag()).substring(CategoryStrip.CHIP.length()));
        }
        assertEquals(mainPage, tabOrder);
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
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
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

    /**
     * Reset to defaults puts the page's switches and picks back the way they started, through their
     * rows, and Undo under the page brings back what they were. A page already at its defaults says
     * so, and Pause and Debug logging are never reset.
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
        TextView said = dialog.getView().findViewWithTag(SettingsDialog.UNDO_STATUS);
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, said.getAccessibilityLiveRegion());
        untilSaid();
        assertEquals("This page is back to its defaults. Undo", said.getText().toString());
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

    /**
     * Switches Pinterest can see lists every switch with the red !, ticked while it's on. A tick there
     * is the switch's own row changing, Restart Pinterest shows the moment one needs a restart, and
     * Turn them all off turns off the ones that are on with the Undo Reset to defaults leaves.
     */
    @Test public void switchesPinterestCanSeeTurnsThemAllOffWithUndo() {
        try {
            Settings.ORIGINAL_IMAGES.save(true);
            page.refreshSwitches();
            page.navigation.navigate("Privacy");
            org.robolectric.shadows.ShadowAlertDialog.reset();
            tap(PinterestSeesPreference.KEY);
            android.app.AlertDialog sheet = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("the list didn't open", sheet);
            android.widget.ListView items = sheet.getListView();
            Map<String, Integer> at = new java.util.HashMap<>();
            for (int i = 0; i < items.getCount(); i++) at.put(String.valueOf(items.getItemAtPosition(i)), i);
            java.util.Set<String> marked = new java.util.HashSet<>();
            for (String key : PinterestSees.KEYS) marked.add(String.valueOf(page.findPreference(key).getTitle()));
            assertEquals("the list is the switches with the red !", marked, at.keySet());
            for (String key : PinterestSees.KEYS) {
                Preference row = page.findPreference(key);
                assertEquals(key, ((android.preference.TwoStatePreference) row).isChecked(),
                        items.isItemChecked(at.get(String.valueOf(row.getTitle()))));
            }
            assertEquals("nothing waits for a restart yet", View.GONE,
                    sheet.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).getVisibility());

            int analytics = at.get(String.valueOf(page.findPreference(Settings.DISABLE_ANALYTICS.key).getTitle()));
            items.performItemClick(items.getAdapter().getView(analytics, null, items), analytics, items.getItemIdAtPosition(analytics));
            ShadowLooper.idleMainLooper();
            assertFalse("the tick left Disable analytics on", Settings.DISABLE_ANALYTICS.savedValue());
            assertEquals("Disable analytics waits for a restart", View.VISIBLE,
                    sheet.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).getVisibility());

            assertTrue(sheet.getButton(android.app.AlertDialog.BUTTON_NEUTRAL).performClick());
            ShadowLooper.idleMainLooper();
            assertFalse(Settings.HIDE_ADVERTISING_ID.savedValue());
            assertFalse(Settings.ORIGINAL_IMAGES.savedValue());
            assertFalse("the list stayed open", sheet.isShowing());
            assertTrue(dialog.undoShown());
            View bar = dialog.getView().findViewWithTag(SettingsDialog.UNDO_BAR);
            assertTrue(allText(bar).contains("The switches Pinterest can see are off."));
            assertTrue(bar.findViewWithTag(SettingsDialog.UNDO_ACTION).performClick());
            ShadowLooper.idleMainLooper();
            assertTrue("Undo left Hide advertising ID off", Settings.HIDE_ADVERTISING_ID.savedValue());
            assertTrue(Settings.ORIGINAL_IMAGES.savedValue());
            assertFalse("Undo turned on a switch that was off already", Settings.DISABLE_ANALYTICS.savedValue());
        } finally {
            Settings.DISABLE_ANALYTICS.resetToDefault();
            Settings.HIDE_ADVERTISING_ID.resetToDefault();
            Settings.ORIGINAL_IMAGES.resetToDefault();
            Settings.BEST_VIDEO_QUALITY.resetToDefault();
        }
    }

    /** A pick goes back to where it started with the switches, and Undo brings the pick back too. */
    @Test public void resetToDefaultsPutsAPickBackToo() {
        app.hushpinterest.extension.shared.settings.StringSetting tab =
                app.hushpinterest.extension.pinterest.ui.LandingTab.TAB;
        String other = app.hushpinterest.extension.pinterest.ui.LandingTab.SEARCH;
        assertNotEquals("the control: the pick has to leave its default", tab.defaultValue, other);
        try {
            Preference row = page.findPreference("action_landing_tab");
            assertTrue("Opening tab isn't a pick Reset reaches", page.resettable(row));
            assertTrue(page.navigation.open(row));
            ((HushPinterestPreferenceFragment.Pick) row).choose(other);
            assertEquals(other, tab.get());
            tap(SettingsNavigation.RESET);
            assertEquals("Reset left the opening tab", tab.defaultValue, tab.get());
            TextView undo = dialog.getView().findViewWithTag(SettingsDialog.UNDO_ACTION);
            assertTrue(undo.performClick());
            ShadowLooper.idleMainLooper();
            assertEquals("Undo didn't bring the opening tab back", other, tab.get());
        } finally {
            app.hushpinterest.extension.pinterest.ui.LandingTab.TAB.resetToDefault();
        }
    }

    /**
     * With nothing to say the main page has no status card: the header says it all. A pause from
     * its own page brings the card up on the main page with Undo, and Undo takes both away.
     */
    @Test public void overviewPauseAndUndoUpdateTheSavedSwitchAndRestartNotice() {
        assertFalse("the card shows with nothing to say", titles().contains("HushPinterest is on"));
        page.navigation.navigate("Pause, backup and diagnostics");
        tap(BaseSettings.PAUSED.key);
        assertTrue(BaseSettings.PAUSED.savedValue());
        page.navigation.back();
        layout(dialog.getView());
        Preference card = (Preference) list().getItemAtPosition(0);
        assertEquals("HushPinterest is on", String.valueOf(card.getTitle()));
        assertTrue(String.valueOf(card.getSummary()).contains("pauses when Pinterest restarts"));
        android.widget.Button action = statusAction();
        assertEquals("Undo", action.getText().toString());
        assertTrue(action.getMinimumHeight() >= Math.round(48 * action.getResources().getDisplayMetrics().density));
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertFalse("the card stayed after Undo", titles().contains("HushPinterest is on"));
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void atNormalTextTheOverviewActionHasAFullWidthLineBelowItsSummary() {
        assertEquals(1f, controller.get().getResources().getConfiguration().fontScale, 0f);
        // The card shows while a pause waits for the next start.
        BaseSettings.PAUSED.save(true);
        recreate();
        layout(dialog.getView());
        View row = list().getChildAt(0);
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        android.widget.Button action = statusAction();
        assertEquals("Undo", action.getText().toString());
        assertEquals(summary.getParent(), action.getParent());
        assertTrue("the action overlaps its summary", action.getTop() >= summary.getBottom());
        android.view.ViewGroup column = (android.view.ViewGroup) summary.getParent();
        assertEquals("the action doesn't start at the text column's edge", column.getPaddingLeft(), action.getLeft());
        assertEquals("the action doesn't fill the text column", column.getWidth() - column.getPaddingRight(), action.getRight());
        int touchTarget = Math.round(48 * action.getResources().getDisplayMetrics().density);
        assertTrue("the action is shorter than a 48 dp touch target", action.getHeight() >= touchTarget);
        assertEquals("the status name was squeezed onto extra lines", 1, title.getLineCount());
        NativeDialogCapture.assertReadable(title);
        NativeDialogCapture.assertReadable(summary);
        NativeDialogCapture.assertReadable(action);
        assertTrue("the action's label exceeds its available width", action.getLayout().getWidth()
                <= action.getWidth() - action.getCompoundPaddingLeft() - action.getCompoundPaddingRight());
    }

    /** A Resume the store can't keep leaves the pause on screen, in storage and in the switch, and says so. */
    @Test public void aResumeTheStoreCanNotKeepLeavesThePauseAndSaysSo() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        assertEquals("Resume", statusAction().getText().toString());
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_THROWS, FailingStore.Fault.COMMIT_THROWS)) {
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
        }
        layout(dialog.getView());
        assertEquals("Couldn't turn HushPinterest back on. Try again.", ShadowToast.getTextOfLatestToast());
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

    /** A marker Resume can't remove keeps the Pause switch on, and the card says both steps. */
    @Test public void aMarkerResumeCanNotRemoveKeepsTheSwitchAndSaysWhatToDo() throws Exception {
        File marker = HushPinterestPause.markerFile(controller.get());
        File held = new File(marker, "held");
        // A folder with something in it can't be deleted.
        assertTrue(marker.mkdirs() && held.createNewFile());
        try {
            BaseSettings.PAUSED.save(true);
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            recreate();
            layout(dialog.getView());
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
            layout(dialog.getView());
            assertTrue(BaseSettings.PAUSED.savedValue());
            assertEquals("Resume", statusAction().getText().toString());
            String line = String.valueOf(((Preference) list().getItemAtPosition(0)).getSummary());
            assertTrue(line, line.startsWith("Delete ") && line.endsWith("then tap Resume again."));
        } finally {
            held.delete();
            marker.delete();
        }
    }

    private static final String PAUSED_LINE = "Until you resume, every switch but Debug logging acts as if it "
            + "were off. Changes made when you patched stay in.";

    /**
     * Paused, a category page opens with a short line that says so, and the saved switches keep
     * showing what was chosen. Resume and Undo act from that line, the page stays where it was, and
     * Back returns to the overview where it was.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void aPausedCategoryPageSaysSoAndKeepsItsPlaceThroughResumeAndUndo() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView(), 1200);
        list().scrollListBy(120);
        int homePosition = list().getFirstVisiblePosition();
        int homeOffset = list().getChildAt(0).getTop();

        page.navigation.navigate("Feed");
        layout(dialog.getView(), 1200);
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        Preference line = (Preference) list().getItemAtPosition(1);
        assertEquals("HushPinterest is paused", String.valueOf(line.getTitle()));
        assertEquals(PAUSED_LINE, String.valueOf(line.getSummary()));
        assertFalse("the line reads as a button of its own", list().getAdapter().isEnabled(1));
        assertTrue("a saved choice was changed to look paused",
                ((SwitchPreference) page.findPreference(Settings.HIDE_ADS.key)).isChecked());
        assertTrue(Settings.HIDE_ADS.savedValue());

        list().scrollListBy(40);
        layout(dialog.getView(), 1200);
        int position = list().getFirstVisiblePosition();
        int offset = list().getChildAt(0).getTop();
        android.widget.Button action = pageAction();
        assertEquals("Resume", action.getText().toString());
        assertTrue(action.getMinimumHeight() >= Math.round(48 * action.getResources().getDisplayMetrics().density));
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 1200);
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertEquals("HushPinterest turns back on when Pinterest restarts.",
                String.valueOf(((Preference) list().getItemAtPosition(1)).getSummary()));
        assertTrue("Resume left the page", contains(Settings.HIDE_ADS.key));
        assertEquals(position, list().getFirstVisiblePosition());
        assertEquals(offset, list().getChildAt(0).getTop());

        action = pageAction();
        assertEquals("Undo", action.getText().toString());
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 1200);
        assertTrue(BaseSettings.PAUSED.savedValue());
        assertEquals(PAUSED_LINE, String.valueOf(((Preference) list().getItemAtPosition(1)).getSummary()));
        assertEquals("Resume", pageAction().getText().toString());
        assertEquals(position, list().getFirstVisiblePosition());
        assertEquals(offset, list().getChildAt(0).getTop());

        assertTrue(page.navigation.back());
        layout(dialog.getView(), 1200);
        assertEquals(homePosition, list().getFirstVisiblePosition());
        assertEquals(homeOffset, list().getChildAt(0).getTop());
    }

    /** Cancelling a pending Pause must not clamp a page after its status line disappears. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void undoPendingPauseKeepsTheCategoryOffset() throws Exception {
        pendingPauseUndoKeepsOffset("Pause, backup and diagnostics", null, false);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void undoPendingPauseKeepsTheSearchOffset() throws Exception {
        pendingPauseUndoKeepsOffset(null, "backup", false);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void undoPendingPauseKeepsTheOffsetWithAnExistingRestartNotice() throws Exception {
        pendingPauseUndoKeepsOffset("Pause, backup and diagnostics", null, true);
    }

    private void pendingPauseUndoKeepsOffset(String route, String search, boolean restart) throws Exception {
        int normalBottomPadding = list().getPaddingBottom();
        if (restart) app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                BaseSettings.DEBUG.key);
        BaseSettings.PAUSED.save(true);
        if (search == null) page.navigation.navigate(route);
        else findSearch(dialog.getView()).setText(search);
        layout(dialog.getView(), 1200);
        list().scrollListBy(40);
        layout(dialog.getView(), 1200);
        int position = list().getFirstVisiblePosition();
        int offset = list().getChildAt(0).getTop();
        assertTrue("regression needs a genuinely scrolled page", offset < 0);
        assertEquals("Undo", pageAction().getText().toString());
        pageAction().performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 1200);
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertFalse(HushPinterestPause.isPaused());
        assertEquals(position, list().getFirstVisiblePosition());
        assertEquals(offset, list().getChildAt(0).getTop());
        assertFalse(titles().contains("HushPinterest is on"));
        // The change that was waiting before keeps Tap to apply changes under the page.
        assertEquals(restart ? View.VISIBLE : View.GONE, restartBar().getVisibility());
        if (restart) assertEquals("Restart Pinterest to apply this change", restartStatus().getText().toString());
        capture("undo-pending-" + (restart ? "restart" : search == null ? "category" : "search"), 1200);

        page.navigation.navigate("About");
        layout(dialog.getView(), 1200);
        assertEquals(normalBottomPadding, list().getPaddingBottom());
        assertEquals(0, list().getFirstVisiblePosition());
        findSearch(dialog.getView()).setText("Hide");
        layout(dialog.getView(), 1200);
        assertEquals(normalBottomPadding, list().getPaddingBottom());
        assertFalse(titles().contains("HushPinterest is on"));
    }

    /** Search results say it too, and a page with nothing Pause turns off, like About, doesn't. */
    @Test public void pausedSearchSaysSoAndPagesPauseDoesNotReachStayAsTheyAre() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.CRASH_LOOP);
        recreate();
        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals(PAUSED_LINE, String.valueOf(((Preference) list().getItemAtPosition(0)).getSummary()));
        assertTrue(contains(Settings.HIDE_ADS.key));
        page.navigation.back();
        page.navigation.navigate("Links");
        // The optional Visit browser switch follows Pause, alongside Android's link settings.
        assertEquals("Links has a Pause-controlled browser switch", 1 + categoryCount("Links") + 1 + resetRow(),
                list().getCount());
        assertTrue(contains(Settings.EXTERNAL_BROWSER.key));
        assertEquals(PAUSED_LINE, String.valueOf(((Preference) list().getItemAtPosition(1)).getSummary()));
        assertFalse(contains(Settings.HIDE_ADS.key));
        while (page.navigation.back()) { }
        page.navigation.navigate("About");
        assertEquals("About", 1 + categoryCount("About") + resetRow(), list().getCount());
        assertFalse("About has a paused line", titles().contains("HushPinterest is paused"));
        while (page.navigation.back()) { }
        // The Feed page holds switches Pause turns off, so the line is under its name.
        page.navigation.navigate("Feed");
        assertEquals("Feed has Pause-controlled switches", 1 + categoryCount("Feed") + 1 + resetRow(), list().getCount());
        assertEquals("HushPinterest is paused", String.valueOf(((Preference) list().getItemAtPosition(1)).getTitle()));
        assertEquals(PAUSED_LINE, String.valueOf(((Preference) list().getItemAtPosition(1)).getSummary()));
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertTrue(contains(Settings.HIDE_AI_PINS.key));
    }

    /**
     * A category's row is its name alone, in the full build and in one with a single patch, and a
     * category whose patches aren't in the build has no row.
     */
    @Test public void aCategoryRowIsItsNameAloneAndOnlyWhenThisBuildHasItsPage() {
        assertNoCategoryHasALine(10);
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS);
        recreate();
        assertTrue(contains("section_Feed"));
        assertNoCategoryHasALine(6);
        // With no patch in the build there is no Feed page at all.
        PatchFamily.inBuildForTests = EnumSet.noneOf(PatchFamily.class);
        recreate();
        assertFalse(contains("section_Feed"));
        // The five pages every build has under their two groups (Content over Links; App over
        // Pinterest's own settings, Updates, Pause, backup and diagnostics and About), then the
        // seven bottom rows. A group with no page in this build has no name on the page.
        assertEquals(14, list().getCount());
        assertEquals("Content", String.valueOf(((Preference) list().getItemAtPosition(0)).getTitle()));
        assertEquals("section_Links", ((Preference) list().getItemAtPosition(1)).getKey());
        assertEquals("App", String.valueOf(((Preference) list().getItemAtPosition(2)).getTitle()));
        for (String empty : new String[] {"Privacy", "Media and storage", "Look"}) {
            assertFalse("an empty " + empty + " group", titles().contains(empty));
        }
    }

    /**
     * Rows line up down their card: a main page glyph sits halfway down its row, and every name is
     * in the one regular weight. A category's rows start with their names, with no icon at all.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void everyIconSitsHalfwayDownItsRowBesideARegularName() {
        for (String route : new String[] {"", "Interface", "Pause, backup and diagnostics"}) {
            page.navigation.navigate(route);
            int icons = 0;
            int names = 0;
            for (int i = 0; i < list().getCount(); i++) {
                Preference item = (Preference) list().getItemAtPosition(i);
                View row = drawn(i);
                View icon = row.findViewById(android.R.id.icon);
                android.widget.TextView name = row.findViewById(android.R.id.title);
                if (name == null || item instanceof SettingsNavigation.GroupLabel) continue;
                String which = route + ": " + item.getTitle();
                assertEquals(which + "'s name isn't regular", 400, name.getTypeface().getWeight());
                names++;
                boolean shown = icon != null && icon.getVisibility() == View.VISIBLE
                        && ((View) icon.getParent()).getVisibility() == View.VISIBLE;
                if (!route.isEmpty()) {
                    assertFalse(which + " starts with an icon", shown);
                    continue;
                }
                if (item.getIcon() == null || !shown) continue;
                icons++;
                assertEquals(which + "'s icon isn't halfway down",
                        (row.getHeight() + row.getPaddingTop() - row.getPaddingBottom()) / 2f,
                        topIn(icon, row) + icon.getHeight() / 2f, 3f);
            }
            assertTrue(route + " has " + names + " names", names >= 3);
            if (route.isEmpty()) assertTrue("the main page has " + icons + " glyphs", icons >= 5);
        }
    }

    /** A group's name takes a line and a little room, not a whole row's height. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aGroupsNameStaysCloseToItsCard() {
        int names = 0;
        for (int i = 0; i < list().getCount(); i++) {
            if (!(list().getItemAtPosition(i) instanceof SettingsNavigation.GroupLabel)) continue;
            names++;
            View row = drawn(i);
            assertTrue(list().getItemAtPosition(i) + " is " + row.getHeight() / 2 + " dp tall", row.getHeight() <= 2 * 48);
        }
        assertEquals(5, names);
    }

    /** Reset to defaults is a button: its name in the middle of the row, in the heading blue, with no icon. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void resetToDefaultsReadsAsAButton() {
        page.navigation.navigate("Interface");
        View row = drawn(position(SettingsNavigation.RESET));
        android.widget.TextView name = row.findViewById(android.R.id.title);
        assertEquals(ScreenColors.DEFAULT.heading, name.getCurrentTextColor());
        android.text.Layout text = name.getLayout();
        float middle = name.getTotalPaddingLeft() + (text.getLineLeft(0) + text.getLineRight(0)) / 2;
        for (View at = name; at != row; at = (View) at.getParent()) middle += at.getLeft();
        assertEquals("the name isn't in the middle", row.getWidth() / 2f, middle, 4f);
        assertNull(((Preference) list().getItemAtPosition(position(SettingsNavigation.RESET))).getIcon());
    }

    /**
     * The tabs are names alone: the open one in the title color over a blue underline, the rest
     * grey with the page showing under them, no outline or fill on any.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void onlyTheOpenTabIsUnderlined() {
        page.navigation.navigate("Privacy");
        layout(dialog.getView());
        ScreenColors colors = ScreenColors.DEFAULT;
        View open = dialog.getView().findViewWithTag(CategoryStrip.CHIP + "Privacy");
        View closed = dialog.getView().findViewWithTag(CategoryStrip.CHIP + "Links");
        assertEquals(colors.title, ((TextView) ((android.view.ViewGroup) open).getChildAt(0)).getCurrentTextColor());
        assertEquals(colors.summary, ((TextView) ((android.view.ViewGroup) closed).getChildAt(0)).getCurrentTextColor());
        assertEquals("the open tab's underline", colors.heading, tabPixel(open, true));
        assertEquals("the open tab has a fill", 0, tabPixel(open, false) >>> 24);
        assertEquals("a closed tab has an underline", 0, tabPixel(closed, true) >>> 24);
        assertEquals("a closed tab has an edge", 0, tabPixel(closed, false) >>> 24);
    }

    /** The color of [tab] at the middle of its bottom edge, or at its top. */
    private static int tabPixel(View tab, boolean bottom) {
        android.graphics.Bitmap pixels = android.graphics.Bitmap.createBitmap(tab.getWidth(), tab.getHeight(),
                android.graphics.Bitmap.Config.ARGB_8888);
        tab.draw(new android.graphics.Canvas(pixels));
        int color = pixels.getPixel(tab.getWidth() / 2, bottom ? tab.getHeight() - 1 : 0);
        pixels.recycle();
        return color;
    }

    /** Every category's name fits whole on the bar's one line at the usual text size. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aPagesNameTakesOneLineInTheBar() {
        for (String id : PAGES) {
            page.navigation.navigate(id);
            layout(dialog.getView());
            TextView name = dialog.getView().findViewWithTag(SettingsDialog.PAGE_NAME);
            assertEquals(id, name.getText().toString());
            assertEquals(id + " wraps in the bar", 1, name.getLineCount());
            assertEquals(id + " lost its end", name.getText().length(), name.getLayout().getLineEnd(0));
        }
    }

    /** Row [position] of the list, laid out at the screen's width. */
    private View drawn(int position) {
        View row = list().getAdapter().getView(position, null, list());
        row.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        row.layout(0, 0, 780, row.getMeasuredHeight());
        return row;
    }

    private static int topIn(View view, View row) {
        int y = 0;
        for (View at = view; at != row; at = (View) at.getParent()) y += at.getTop();
        return y;
    }

    private void assertNoCategoryHasALine(int categories) {
        int found = 0;
        for (int i = 0; i < list().getCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(i);
            if (row.getKey() == null || !row.getKey().startsWith("section_")) continue;
            found++;
            assertNull(row.getTitle() + " has a line under its name", row.getSummary());
        }
        assertEquals(categories, found);
    }

    /**
     * Pause switched on from its own page is owed a restart: the page says so, Tap to apply changes
     * comes up under the page, and Undo takes both back. A change owed a restart brings the bar up
     * on every page and in search, and it takes no row of any list.
     */
    @Test public void aPauseOrAChangeWaitingOnARestartBringsUpTapToApplyChanges() {
        assertEquals("the bar shows with nothing waiting", View.GONE, restartBar().getVisibility());
        page.navigation.navigate("Pause, backup and diagnostics");
        int rows = list().getCount();
        ShadowToast.reset();
        tap(BaseSettings.PAUSED.key);
        layout(dialog.getView());
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        Preference line = (Preference) list().getItemAtPosition(1);
        assertEquals("HushPinterest is on", String.valueOf(line.getTitle()));
        assertEquals("HushPinterest pauses when Pinterest restarts.", String.valueOf(line.getSummary()));
        assertEquals("the line is the only row added", rows + 1, list().getCount());
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        assertEquals("Tap to apply changes", restartBar().getText().toString());
        assertEquals("Restart Pinterest to apply this change", restartStatus().getText().toString());
        assertNull("the bar and a toast both said it", ShadowToast.getLatestToast());
        pageAction().performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertEquals("Pause, backup and diagnostics", page.navigation.route());
        assertEquals(BaseSettings.PAUSED.key, ((Preference) list().getItemAtPosition(1)).getKey());
        assertEquals("Undo left the bar", View.GONE, restartBar().getVisibility());
        assertEquals("Undo left the line", rows, list().getCount());

        while (page.navigation.back()) { }
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.HIDE_ADS.key);
        for (String section : new String[] {"Feed", "Links", "Interface"}) {
            page.navigation.navigate(section);
            assertEquals(section, View.VISIBLE, restartBar().getVisibility());
            assertTrue(section, list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
            assertEquals(section, 1 + categoryCount(section) + resetRow(), list().getCount());
            assertTrue(page.navigation.back());
        }
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        assertEquals("the bar took a row of the main page", HOME_ROWS, list().getCount());
        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, restartBar().getVisibility());
        assertTrue(contains(Settings.HIDE_ADS.key));
        assertTrue(page.navigation.back());

        // Two changes are counted, and the bar goes once neither is owed.
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.FIX_PUSH_NOTIFICATIONS.key);
        page.navigation.restartChanged();
        ShadowLooper.idleMainLooper();
        assertEquals("Restart Pinterest to apply 2 changes", restartStatus().getText().toString());
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.clear();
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
        page.navigation.navigate("Interface");
        int rows = list().getCount();
        assertEquals(View.GONE, restartBar().getVisibility());
        ShadowToast.reset();
        BooleanSetting[] gated = {Settings.HIDE_SCREENSHOT_SHARE, Settings.CUSTOM_SPLASH_LOGO};
        String[] counts = {"Restart Pinterest to apply this change", "Restart Pinterest to apply 2 changes"};
        try {
            for (int i = 0; i < gated.length; i++) {
                tap(gated[i].key);
                assertTrue(gated[i].key, gated[i].savedValue());
                assertEquals(gated[i].key, View.VISIBLE, restartBar().getVisibility());
                assertEquals(counts[i], restartStatus().getText().toString());
                assertEquals(rows, list().getCount());
                assertNull(gated[i].key + " left a toast as well", ShadowToast.getLatestToast());
            }
            assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, restartStatus().getAccessibilityLiveRegion());

            for (int i = gated.length - 1; i >= 0; i--) {
                tap(gated[i].key);
                assertFalse(gated[i].key, gated[i].savedValue());
                assertEquals(gated[i].key, i > 0 ? View.VISIBLE : View.GONE, restartBar().getVisibility());
            }
            assertEquals(rows, list().getCount());
            assertEquals("Interface", page.navigation.route());
            assertEquals("", restartStatus().getText().toString());
        } finally {
            for (BooleanSetting setting : gated) setting.resetToDefault();
        }
    }

    /**
     * Tap to apply changes is the same green in every look, #2E7D32, with its white bold words in
     * the middle at better than 4.5:1, 56 dp tall at least, and under the page, not over a row of it.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void tapToApplyChangesIsGreenWithWhiteWordsInItsMiddle() {
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.HIDE_ADS.key);
        page.navigation.restartChanged();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        TextView bar = restartBar();
        assertEquals(View.VISIBLE, bar.getVisibility());
        assertEquals(0xFF2E7D32, SettingsDialog.RESTART_GREEN);
        android.graphics.drawable.GradientDrawable fill = (android.graphics.drawable.GradientDrawable)
                ((android.graphics.drawable.RippleDrawable) bar.getBackground()).getDrawable(0);
        assertEquals(SettingsDialog.RESTART_GREEN, fill.getColor().getDefaultColor());
        assertEquals(android.graphics.Color.WHITE, bar.getCurrentTextColor());
        assertEquals(android.view.Gravity.CENTER_HORIZONTAL,
                bar.getGravity() & android.view.Gravity.HORIZONTAL_GRAVITY_MASK);
        assertTrue(bar.getTypeface().isBold());
        assertTrue(ScreenColorsTest.contrast(android.graphics.Color.WHITE, SettingsDialog.RESTART_GREEN) >= 4.5);
        float density = bar.getResources().getDisplayMetrics().density;
        assertTrue("the bar is " + bar.getHeight() + " px tall", bar.getHeight() >= Math.round(56 * density));
        // The glyph's tile at the start and the chevron at the end are as wide, so the words sit in the middle.
        android.graphics.drawable.Drawable[] ends = bar.getCompoundDrawablesRelative();
        assertNotNull(ends[0]);
        assertNotNull(ends[2]);
        assertEquals(ends[0].getBounds().width(), ends[2].getBounds().width());
        View column = SettingsL10nTest.columnOf(dialog);
        assertTrue("the bar sits over the page", bar.getTop() >= column.getBottom());
    }

    /**
     * A tap on Tap to apply changes restarts at once, with no question first, and changes no saved
     * switch. A screen reader finds it as a button, and its double tap does what a tap does.
     */
    @Test public void tapToApplyChangesRestartsAtOnceAndAScreenReaderFindsItAsAButton() {
        List<android.content.Context> restarted = new ArrayList<>();
        app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart.setRestarterForTests(restarted::add);
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.HIDE_ADS.key);
        page.navigation.restartChanged();
        Map<String, Object> before = savedValues();
        layout(dialog.getView());
        TextView bar = restartBar();
        assertEquals(android.widget.Button.class.getName(), String.valueOf(bar.createAccessibilityNodeInfo().getClassName()));
        assertTrue(bar.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
        assertEquals("the tap didn't restart, or asked first", 1, restarted.size());
        assertNull("the restart waited on a dialog", org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog());
        assertNothingChanged(before);
        reopenFromRestart();
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals("HushPinterest", screenTitle());
        assertEquals(View.GONE, restartBar().getVisibility());
    }

    /**
     * Tap to apply changes restarts Pinterest into the page it was tapped on, and from a search into
     * the page the search started on.
     */
    @Test public void aRestartLandsBackOnThePageItWasTappedOn() {
        List<android.content.Context> restarted = new ArrayList<>();
        app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart.setRestarterForTests(restarted::add);
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.FIX_PUSH_NOTIFICATIONS.key);
        page.navigation.navigate("Notifications");
        Map<String, Object> before = savedValues();
        restartBar().performClick();
        assertEquals(1, restarted.size());
        assertNothingChanged(before);
        reopenFromRestart();
        assertEquals("Notifications", page.navigation.route());
        assertEquals("Notifications", screenTitle());
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        assertEquals(View.GONE, restartBar().getVisibility());
        assertTrue(page.navigation.back());
        assertEquals("HushPinterest", screenTitle());

        page.navigation.navigate("Links");
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.FIX_PUSH_NOTIFICATIONS.key);
        page.navigation.restartChanged();
        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertTrue(contains(Settings.HIDE_ADS.key));
        restartBar().performClick();
        assertEquals(2, restarted.size());
        reopenFromRestart();
        assertEquals("Links", page.navigation.route());
        assertTrue(contains(Settings.EXTERNAL_BROWSER.key));
        assertNothingChanged(before);
    }

    /** Asked to open on a page, as after that restart, the screen starts there with its title and an empty search box. */
    @Test public void aScreenAskedToStartOnAPageOpensThere() {
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        dialog = SettingsDialog.onPage("Links");
        dialog.show(controller.get().getFragmentManager(), "hushpinterest_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = page(dialog);
        assertTrue(contains(Settings.EXTERNAL_BROWSER.key));
        assertEquals(1 + categoryCount("Links") + resetRow(), list().getCount());
        // The field is folded under the bar's search button until that opens it.
        assertTrue(dialog.searchFolded());
        assertEquals(View.VISIBLE, dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON).getVisibility());
        assertEquals("", findSearch(dialog.getView()).getText().toString());
        assertTrue(page.navigation.back());
        assertTrue("Back from Links didn't go home", contains(SettingsNavigation.REPORT) && contains("section_Links"));
        assertFalse(page.navigation.back());

        // A page this build doesn't have opens the first page. So does "more", which a restart from
        // the More settings page left in its marker before that page's rows moved to the home page.
        for (String gone : new String[] {"No such page", "more"}) {
            dialog.dismissAllowingStateLoss();
            ShadowLooper.idleMainLooper();
            dialog = SettingsDialog.onPage(gone);
            dialog.show(controller.get().getFragmentManager(), "hushpinterest_settings");
            controller.get().getFragmentManager().executePendingTransactions();
            ShadowLooper.idleMainLooper();
            page = page(dialog);
            assertEquals(gone, HOME_ROWS, list().getCount());
            assertEquals(gone, "HushPinterest", screenTitle());
            assertTrue(gone, dialog.searchFolded());
            assertEquals(gone, View.VISIBLE, dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON).getVisibility());
            assertFalse(gone, page.navigation.back());
        }
    }

    /**
     * A switch that waits on a restart is put back on the value Pinterest runs with, and the
     * setting's own clearing of its stored value fails, so the page's listener has to put the row
     * and the store right. The change landed all the same: the restart it no longer needs comes
     * off the row's count, and the switch's next flip is taken like any other.
     */
    @Test public void aRecoveredChangeThatLandedKeepsTheRestartCountAndItsNextFlipHolds() {
        BooleanSetting share = Settings.HIDE_SCREENSHOT_SHARE;
        SwitchPreference row = (SwitchPreference) page.findPreference(share.key);
        SwitchPreference analytics = (SwitchPreference) page.findPreference(Settings.DISABLE_ANALYTICS.key);
        try {
            row.setChecked(true);
            analytics.setChecked(!Settings.DISABLE_ANALYTICS.defaultValue);
            assertEquals("Restart Pinterest to apply 2 changes", restartTitle());

            ShadowToast.reset();
            // Going back to a default has the setting clear its stored value, and that write is lost.
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.LOST)) {
                row.setChecked(false);
            }
            assertTrue("the control: the change didn't go through the listener's recovery",
                    ShadowToast.showedToast("The setting couldn't finish updating. Its saved value is shown."));
            assertHolds(share, false);
            assertEquals("a restart the recovered change no longer needs is still counted",
                    "Restart Pinterest to apply this change", restartTitle());

            row.setChecked(true);
            assertHolds(share, true);
            assertEquals("Restart Pinterest to apply 2 changes", restartTitle());
        } finally {
            share.resetToDefault();
            Settings.DISABLE_ANALYTICS.resetToDefault();
        }
    }

    /** The screen's restart count, which a screen reader hears while Tap to apply changes shows. */
    private String restartTitle() {
        ShadowLooper.idleMainLooper();
        assertEquals("no Tap to apply changes", View.VISIBLE, restartBar().getVisibility());
        return restartStatus().getText().toString();
    }

    private TextView restartBar() {
        TextView bar = dialog.getView().findViewWithTag(SettingsDialog.RESTART_BAR);
        assertNotNull("no Tap to apply changes", bar);
        return bar;
    }

    private TextView restartStatus() {
        untilSaid();
        TextView status = dialog.getView().findViewWithTag(SettingsDialog.RESTART_STATUS);
        assertNotNull("no restart status for a screen reader", status);
        return status;
    }

    /** Past the wait before a live line's words are read. */
    private static void untilSaid() {
        ShadowLooper.idleMainLooper(SettingsDialog.SAID_AFTER_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /** Shows the screen again the way Pinterest does after the restart, from the marker it left. */
    private void reopenFromRestart() {
        String state = app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart
                .takeFresh(Setting.preferences.preferences, android.os.SystemClock.elapsedRealtime());
        assertNotNull("the restart didn't save where settings was", state);
        assertNull("the marker was kept for a second start", app.hushpinterest.extension.shared.settings.preference
                .ReopenSettingsAfterRestart.takeFresh(Setting.preferences.preferences, android.os.SystemClock.elapsedRealtime()));
        app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.clear();
        dialog.dismissAllowingStateLoss();
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        dialog = SettingsDialog.onPage(state);
        dialog.show(controller.get().getFragmentManager(), "hushpinterest_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = page(dialog);
    }

    /** [setting] answers [expected] in its row on the open page, in the typed setting and in the store. */
    private void assertHolds(BooleanSetting setting, boolean expected) {
        Preference row = page.findPreference(setting.key);
        assertNotNull("no row for " + setting.key, row);
        assertEquals(setting.key + " row", expected, ((SwitchPreference) row).isChecked());
        assertEquals(setting.key + " setting", expected, setting.savedValue());
        assertEquals(setting.key + " store", expected, setting.persistedValue());
    }

    /** Report a problem opens GitHub's bug form in a browser with the versions and switches filled in. */
    @Test public void reportAProblemOpensAFilledInGitHubForm() throws Exception {
        Map<String, Object> before = savedValues();
        tap(SettingsNavigation.REPORT);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        String url = started.getDataString();
        assertTrue(url, url.startsWith("https://github.com/SysAdminDoc/HushPinterest/issues/new?template=bug_report.yml&"));
        assertTrue(url, url.length() <= app.hushpinterest.extension.shared.settings.preference.ReportProblem.MAX_LENGTH);
        String decoded = java.net.URLDecoder.decode(url, "UTF-8");
        assertTrue(decoded, decoded.contains("&versions=HushPinterest "));
        assertTrue(decoded, decoded.contains(" on Pinterest "));
        assertTrue(decoded, decoded.contains("&device="));
        assertTrue(decoded, decoded.contains("What happened:"));
        assertTrue(decoded, decoded.contains("What I expected:"));
        // Hide ads starts on, Hide AI-labeled pins starts off.
        assertTrue(decoded, decoded.contains("Switches on: Hide ads"));
        assertFalse(decoded, decoded.contains("Hide AI-labeled pins"));
        assertNothingChanged(before);

        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(true);
        tap(SettingsNavigation.REPORT);
        assertEquals("No app can open " + L10n.isolate("github.com/SysAdminDoc/HushPinterest") + ".",
                ShadowToast.getTextOfLatestToast());
        assertFalse(controller.get().isFinishing());
    }

    /** The paused line on real pages, dark and light, for a look before the phone does. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderPausedPages() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        page.navigation.navigate("Feed");
        capture("paused-feed");
        assertUncutText(dialog.getView());
        pageAction().performClick();
        ShadowLooper.idleMainLooper();
        capture("paused-feed-resume-pending");
        page.navigation.back();
        findSearch(dialog.getView()).setText("links");
        capture("paused-search");
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(sdk = {29, 30, 33, 36}, qualifiers = "ar-rXB-ldrtl-w390dp-h844dp-night-xhdpi")
    public void aPausedPageKeepsItsLineWholeAtLargeRightToLeftText() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            page.navigation.navigate("Feed");
            layout(dialog.getView());
            assertUncutText(dialog.getView());
            // The line is under the page's name.
            View row = list().getChildAt(1);
            TextView summary = row.findViewById(android.R.id.summary);
            android.widget.Button action = pageAction();
            assertEquals(summary.getParent(), action.getParent());
            assertTrue("the large-text page action isn't under its summary", action.getTop() >= summary.getBottom());
            NativeDialogCapture.assertReadable(action);
            capture("large-rtl-paused-feed");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    /** Beside the button on the smallest screen, the card's words had room for a few letters a line. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w262dp-h567dp-night-440dpi")
    public void onANarrowScreenResumeSitsUnderAPausedPagesLine() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        page.navigation.navigate("Feed");
        layout(dialog.getView(), 720, 1345);
        TextView summary = list().getChildAt(1).findViewById(android.R.id.summary);
        assertTrue("Resume still takes the words' room", pageAction().getTop() >= summary.getBottom()
                && pageAction().getParent() == summary.getParent());
    }

    /** The button on the status line in view, under a page's name or atop search results. */
    private android.widget.Button pageAction() {
        for (int i = 0; i < list().getChildCount(); i++) {
            Preference row = (Preference) list().getItemAtPosition(list().getFirstVisiblePosition() + i);
            String title = String.valueOf(row.getTitle());
            if (!title.equals(L10n.t("HushPinterest is paused")) && !title.equals(L10n.t("HushPinterest is on"))) continue;
            android.widget.Button action = firstButton(list().getChildAt(i));
            assertNotNull("no action in the page's status row", action);
            return action;
        }
        throw new AssertionError("no status line on screen");
    }

    private int categoryCount(String title) {
        for (Preference section : page.sections()) {
            if (title.contentEquals(section.getTitle())) return ((PreferenceCategory) section).getPreferenceCount();
        }
        throw new AssertionError("No section " + title);
    }

    /** One for the open page's Reset to defaults, which only a page with a switch or pick has. */
    private int resetRow() {
        return contains(SettingsNavigation.RESET) ? 1 : 0;
    }

    /** Paused, the overview says what to do in order. It used to read as if a restart came before Resume. */
    @Test public void aPausedOverviewSaysToTapResumeThenRestart() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        TextView summary = list().getChildAt(0).findViewById(android.R.id.summary);
        assertEquals("Your choices are saved. Tap Resume, then restart Pinterest.", String.valueOf(summary.getText()));
    }

    /**
     * The overview keeps its separate action line at twice the text size, so the status name
     * doesn't break inside a word and the explanation still has the whole column to wrap in.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void atLargeTextTheStatusActionSitsUnderItsText() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            BaseSettings.PAUSED.save(true);
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            recreate();
            layout(dialog.getView());
            View row = list().getChildAt(0);
            TextView title = row.findViewById(android.R.id.title);
            TextView summary = row.findViewById(android.R.id.summary);
            android.text.Layout lines = title.getLayout();
            for (int line = 0; line + 1 < lines.getLineCount(); line++) {
                char last = title.getText().charAt(lines.getLineEnd(line) - 1);
                assertTrue("\"" + title.getText() + "\" breaks inside a word after line " + line, Character.isWhitespace(last));
            }
            assertEquals(View.GONE, row.findViewById(android.R.id.widget_frame).getVisibility());
            android.widget.Button action = firstButton(row);
            assertNotNull("no Resume button in the status row", action);
            assertEquals(summary.getParent(), action.getParent());
            assertTrue("the button isn't under the text", action.getTop() >= summary.getBottom());
            assertEquals("Resume", action.getText().toString());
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

    private android.widget.Button statusAction() {
        android.widget.Button action = firstButton(list().getChildAt(0));
        assertNotNull("no action in the overview's status row", action);
        return action;
    }

    @Test public void searchUsesRealControlsAndClearReturnsHome() {
        EditText search = findSearch(dialog.getView());
        assertNotNull(search);
        search.setText("ai-labeled");
        ShadowLooper.idleMainLooper();
        assertTrue(contains(Settings.HIDE_AI_PINS.key));
        tap(Settings.HIDE_AI_PINS.key);
        assertTrue(Settings.HIDE_AI_PINS.savedValue());
        search.setText("noSuchSetting987654");
        assertEquals(1, list().getCount());
        assertFalse(list().getAdapter().isEnabled(0));
        assertEquals("No matching settings", ((Preference) list().getItemAtPosition(0)).getTitle());
        assertTrue(page.navigation.back());
        assertEquals("", search.getText().toString());
        assertEquals(HOME_ROWS, list().getCount());
    }

    /**
     * The search button is on every page and searches all of them from there. Clearing the field,
     * or Back, goes back to the page it started on, even after the screen is recreated mid-search;
     * Back folds the field too, and Back from that page goes home.
     */
    @Test public void aSearchFromAPageFindsAnySettingAndGoesBackToThatPage() {
        page.navigation.navigate("Interface");
        assertEquals("Interface", screenTitle());
        int interfaceRows = list().getCount();
        EditText search = findSearch(dialog.getView());
        assertTrue("the field shows before the button opens it", dialog.searchFolded());
        assertTrue(dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BUTTON).performClick());
        assertEquals(View.VISIBLE, ((View) search.getParent()).getVisibility());
        assertTrue(search.hasFocus());
        search.setText("ai-labeled");
        ShadowLooper.idleMainLooper();
        assertTrue("a Feed switch found from Interface", contains(Settings.HIDE_AI_PINS.key));
        assertEquals("Search settings", screenTitle());
        search.setText("");
        ShadowLooper.idleMainLooper();
        assertEquals("Interface", screenTitle());
        assertEquals(interfaceRows, list().getCount());
        search.setText("ai-labeled");
        recreate();
        search = findSearch(dialog.getView());
        assertEquals("ai-labeled", search.getText().toString());
        assertTrue(page.navigation.back());
        assertEquals("", search.getText().toString());
        assertEquals("Interface", screenTitle());
        assertEquals(interfaceRows, list().getCount());
        assertTrue("Back left the field open", dialog.searchFolded());
        assertTrue(page.navigation.back());
        assertEquals("HushPinterest", screenTitle());
        assertEquals(HOME_ROWS, list().getCount());
    }

    /** A row with no summary used to carry the word "null" into the search text and come up for it. */
    @Test public void aRowWithoutASummaryDoesNotMatchTheWordNull() {
        PreferenceCategory category = null;
        for (int i = 0; i < page.getPreferenceScreen().getPreferenceCount() && category == null; i++) {
            Preference entry = page.getPreferenceScreen().getPreference(i);
            if (entry instanceof PreferenceCategory) category = (PreferenceCategory) entry;
        }
        assertNotNull("a category to put a bare row in", category);
        Preference bare = new Preference(page.getContext());
        bare.setKey("bareRow");
        bare.setTitle("Bare row");
        category.addPreference(bare);
        EditText search = findSearch(dialog.getView());
        search.setText("null");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertFalse(contains("bareRow"));
        assertEquals("No matching settings", ((Preference) list().getItemAtPosition(0)).getTitle());
        search.setText("bare row");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue(contains("bareRow"));
    }

    /**
     * The hint labels the field; a content description on top of it would replace the typed text
     * in a screen reader's reading. Clear hides itself once the field is empty, so it hands focus
     * back to the field instead of dropping it.
     */
    @Test public void theSearchFieldIsLabeledByItsHintAndClearHandsFocusBack() {
        EditText search = findSearch(dialog.getView());
        assertNull(search.getContentDescription());
        assertEquals("Search settings", search.getHint().toString());
        View clear = ((android.view.ViewGroup) search.getParent()).getChildAt(2);
        assertEquals("Clear search", String.valueOf(clear.getContentDescription()));
        assertEquals(View.INVISIBLE, clear.getVisibility());
        search.setText("ads");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(View.VISIBLE, clear.getVisibility());
        assertTrue(clear.performClick());
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals("", search.getText().toString());
        assertEquals(View.INVISIBLE, clear.getVisibility());
        assertTrue("the field has focus after Clear", search.isFocused());
        assertEquals(HOME_ROWS, list().getCount());
    }

    /**
     * A tapped Check now changes its row's text when the check ends, and a screen reader is handed
     * that text too: it's written once into a polite live region that stays with the screen, so
     * nothing takes focus and no announcement is sent. The daily check settings starts on its own
     * ends through the same listener and stays quiet, since nobody is waiting on it.
     */
    @Test @Config(sdk = {29, 36})
    public void aTappedCheckNowIsReadOnceFromALiveStatusAndTheAutomaticCheckIsNot() throws Exception {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        TextView status = dialog.getView().findViewWithTag(SettingsDialog.CHECK_STATUS);
        List<String> read = liveReadings(status);
        View focused = focusOnTheList();
        Preference checkNow = page.findPreference(HushPinterestPreferenceFragment.CHECK_NOW);

        // The automatic check ending: the row changes, nothing is read.
        page.releaseCheckFinished();
        String idle = ReleaseCheck.checkNowSummary();
        assertNotNull("Check now always has something to say", idle);
        assertEquals(idle, String.valueOf(checkNow.getSummary()));
        assertEquals("a check nobody tapped is not read", java.util.Collections.emptyList(), read);
        assertEquals("", status.getText().toString());

        // A tap: the check runs against a GitHub that answers with a newer release.
        ReleaseCheck.Transport original = ReleaseCheck.transport;
        ReleaseCheck.transport = new FakeGitHub().then(FakeGitHub.Reply.release("v0.2.0", null));
        String result;
        try {
            assertTrue(checkNow.getOnPreferenceClickListener().onPreferenceClick(checkNow));
            ReleaseCheckForTests.settle();
            result = ReleaseCheck.checkNowSummary();
            assertEquals("read while the list was still drawing again", java.util.Collections.emptyList(), read);
            untilSaid();
            assertEquals(java.util.Collections.singletonList(result), read);
            assertEquals(result, String.valueOf(checkNow.getSummary()));
            // The next automatic ending is quiet again.
            page.releaseCheckFinished();
            assertEquals(1, read.size());
            assertSame("the result took focus", focused, dialog.getDialog().getCurrentFocus());
            assertNothingAnnounced(a11y);
        } finally {
            ReleaseCheck.transport = original;
            ReleaseCheckForTests.forget();
        }
    }

    /**
     * The changes a restart applies are counted in a polite live region that stays with the screen,
     * because Tap to apply changes says only what a tap does. Each new count is read
     * once, the list being drawn again with the same count says nothing, nothing takes focus and no
     * announcement is sent.
     */
    @Test @Config(sdk = {29, 36})
    public void theRestartCountIsReadOnceFromALiveStatusWithoutMovingFocus() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        TextView status = dialog.getView().findViewWithTag(SettingsDialog.RESTART_STATUS);
        List<String> read = liveReadings(status);
        assertEquals("", status.getText().toString());
        View focused = focusOnTheList();
        SwitchPreference share = (SwitchPreference) page.findPreference(Settings.HIDE_SCREENSHOT_SHARE.key);
        SwitchPreference analytics = (SwitchPreference) page.findPreference(Settings.DISABLE_ANALYTICS.key);
        assertNotNull("no Hide screenshot share row", share);
        assertNotNull("no Disable analytics row", analytics);
        String one = "Restart Pinterest to apply this change";
        try {
            share.setChecked(true);
            untilSaid();
            assertEquals(java.util.Collections.singletonList(one), read);
            assertEquals(View.VISIBLE, restartBar().getVisibility());

            // A switch that needs no restart, and the list drawn again: the count is the same, so nothing more is read.
            ((SwitchPreference) page.findPreference(Settings.HIDE_TOPIC_SUGGESTIONS.key)).setChecked(true);
            page.navigation.restartChanged();
            untilSaid();
            assertEquals(1, read.size());

            analytics.setChecked(!Settings.DISABLE_ANALYTICS.defaultValue);
            untilSaid();
            assertEquals(Arrays.asList(one, "Restart Pinterest to apply 2 changes"), read);

            // One put back: the count that's left is read. The other put back: the bar goes, and an empty line says nothing.
            analytics.setChecked(Settings.DISABLE_ANALYTICS.defaultValue);
            untilSaid();
            assertEquals(Arrays.asList(one, "Restart Pinterest to apply 2 changes", one), read);
            share.setChecked(false);
            untilSaid();
            assertEquals(3, read.size());
            assertEquals("", status.getText().toString());
            assertEquals(View.GONE, restartBar().getVisibility());
            assertSame("the count took focus", focused, dialog.getDialog().getCurrentFocus());
            assertNothingAnnounced(a11y);
        } finally {
            Settings.HIDE_SCREENSHOT_SHARE.resetToDefault();
            Settings.DISABLE_ANALYTICS.resetToDefault();
            Settings.HIDE_TOPIC_SUGGESTIONS.resetToDefault();
        }
    }

    /**
     * Asks the list to take input focus, as it has while a row in it is being read, and answers
     * whatever holds focus then. Something has to: a focus that's nowhere can't be seen to stay put.
     */
    private View focusOnTheList() {
        list().requestFocus();
        View focused = dialog.getDialog().getCurrentFocus();
        assertNotNull("nothing holds focus, so nothing could be seen to keep it", focused);
        return focused;
    }

    /**
     * What a screen reader is handed from [status] from here on: the line's words each time it sends
     * the text change of a polite live region that's on show. An empty line says nothing.
     */
    private static List<String> liveReadings(TextView status) {
        assertNotNull("no live status line", status);
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, status.getAccessibilityLiveRegion());
        assertTrue("a line that isn't on show sends nothing", status.isShown());
        assertTrue("the line is left out of what a screen reader is given", status.isImportantForAccessibility());
        List<String> read = new ArrayList<>();
        status.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void sendAccessibilityEventUnchecked(View host, android.view.accessibility.AccessibilityEvent event) {
                boolean textChanged = event.getEventType() == android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                        && (event.getContentChangeTypes() & android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT) != 0;
                if (textChanged && host.isShown() && status.length() > 0) read.add(status.getText().toString());
                super.sendAccessibilityEventUnchecked(host, event);
            }
        });
        return read;
    }

    /** Nothing was sent as an announcement, which a screen reader may ignore and Android 16 deprecates. */
    private static void assertNothingAnnounced(android.view.accessibility.AccessibilityManager a11y) {
        for (android.view.accessibility.AccessibilityEvent event : org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents()) {
            assertNotEquals(android.view.accessibility.AccessibilityEvent.TYPE_ANNOUNCEMENT, event.getEventType());
        }
    }

    @Test public void interfaceRowsNameTheirOwnSurfaceAndRefreshBoundary() {
        summaryContains(Settings.HIDE_SCREENSHOT_SHARE.key, "share a screenshot", "Restart Pinterest", "Screenshots still work");
        summaryContains(Settings.HIDE_ASSISTANT.key, "AI Assistant", "next time the screen updates", "Search works as usual");
        summaryContains(Settings.HIDE_AI_TIPS.key, "marked AI tip", "some pins you open", "Only some accounts get it", "next pin you open");
        summaryContains(Settings.HIDE_SEARCH_HISTORY.key, "recent searches", "next time the screen updates", "doesn't delete your account's search history");
        summaryContains(Settings.HIDE_NAV_CREATE.key, "Create in the bottom bar", "at the top of Home", "next time they update");
        summaryContains(Settings.HIDE_NAV_NOTIFICATIONS.key, "Notifications in the bottom bar", "Inbox at the top of Home", "next time they update");
        summaryContains(Settings.HIDE_NAV_SEARCH.key, "Search in the bottom bar", "next time the bar updates");
        summaryContains(Settings.SEARCH_BAR_TOP.key, "Some accounts", "keyboard can cover it", "back at the top", "usual bottom bar", "Restart Pinterest");
        summaryContains(Settings.SEARCH_TAB_KEYBOARD.key, "pressing Search in the bottom bar again", "opens the keyboard");
        summaryContains(Settings.HIDE_NAV_BADGE.key, "red dot on Notifications", "top of Home",
                "notifications still come in", "next time the dot updates");
        summaryContains(Settings.MESSAGES_TAB.key, "end of the bottom bar", "unread messages", "next time the bar updates");
        summaryContains(Settings.HIDE_BAR_NAMES.key, "names out from under the icons", "icons only", "Restart Pinterest");
        summaryContains(Settings.BLANK_SEARCH_PAGE.key, "only the search bar", "Searching works as usual", "next time the page updates");
        summaryContains(Settings.HIDE_SEARCH_SUGGESTIONS.key, "colored searches under the search bar", "filter button stays", "next time you search");
        summaryContains(Settings.HIDE_HOME_TABS.key, "row of tabs", "top of Home", "next time Home updates");
        summaryContains(Settings.HIDE_HEADER_BUTTONS.key, "icon buttons at the end of the top bar", "next time the bar updates", "account controls stay");
        summaryContains(Settings.HIDE_PAID_LINKS.key, "pins tagged Paid link", "pay their creator", "Your own pins stay");
        summaryContains(Settings.HIDE_CREATOR_HUB.key, "Creator Hub button", "Keep track of what inspires you",
                "still in Pinterest's settings", "next time your profile loads");
        summaryContains(Settings.BLACK_BOTTOM_BAR.key, "In dark mode", "bottom bar pure black", "Light mode stays", "next time the bar redraws");
        summaryContains(Settings.BLACK_GESTURE_STRIP.key, "In dark mode", "gesture bar", "once Pinterest's launch logo is gone", "Pinterest's color");
        summaryContains(Settings.BLACK_COMMENTS.key, "In dark mode", "comments sheet and its reply bar pure black", "Light mode stays", "next time you open comments");
        summaryContains(Settings.BLACK_PIN_MENU.key, "In dark mode", "a pin's menu pure black", "Light mode stays", "next time you open the menu");
        summaryContains(Settings.BLACK_SAVE_SHEET.key, "In dark mode", "lists your boards when you save a pin pure black", "Light mode stays", "next time you save a pin");
        summaryContains(Settings.BLACK_SHEETS.key, "In dark mode", "menus and sheets that slide up pure black", "Light mode stays", "next time you open one");
        summaryContains(Settings.BLACK_BOARDS.key, "In dark mode", "floats over a board", "Light mode stays", "next time you open a board or your profile");
        summaryContains(Settings.BLACK_TOASTS.key, "In dark mode", "save or download a pin", "Light mode stays", "next message");
        summaryContains(Settings.BLACK_BUTTONS.key, "In dark mode", "gray buttons", "keeps their labels", "next time Pinterest draws a button");
        summaryContains(Settings.TRANSPARENT_GESTURE_BAR.key, "gesture bar", "some accounts", "next time Pinterest starts");
        summaryContains(Settings.TRANSPARENT_STATUS_BAR.key, "status bar", "clock", "stay readable", "next time Pinterest starts");
        summaryContains(Settings.HIDE_DOWNLOAD_TOASTS.key, "started or finished", "Errors still show", "download notification stays");
        summaryContains(Settings.HIDE_CLOSEUP_BACK.key, "back arrow that floats over a pin", "back gesture or button", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_LENS.key, "visual search button", "Search image in the pin menu still works", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_SEARCH_LABEL.key, "Search image label", "first pins each day", "Tapping the lens still searches", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_LIKE.key, "heart under a pin you open", "its count", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_COMMENTS.key, "comment button under a pin you open", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_SHARE.key, "share button under a pin you open", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_MORE.key, "three dots under a pin you open", "Download pin included", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_REMIX.key, "Remix button on a pin you open", "next pin you open");
        summaryContains(Settings.HIDE_CLOSEUP_VISIT_SITE.key, "Visit site button under a pin that links to a website", "next pin you open");
        summaryContains(Settings.SMALLER_SAVE_BUTTON.key, "red Save button on a pin you open", "four fifths of its size", "next pin you open");
        summaryContains(Settings.SAVE_COLOR_ON_RED_BUTTONS.key, "other red buttons", "Follow and Done", "Pick that color first");
        summaryContains(Settings.HIDE_PIN_MENU_COLLAGE.key, "Add to collage and Remix collage", "pin menus you open from now on", "already open won't change");
        summaryContains(Settings.HIDE_PIN_MENU_VISUAL_SEARCH.key, "Search image", "pin menus you open from now on", "already open won't change");
        summaryContains(Settings.HIDE_PIN_MENU_PIN_BOOST.key, "Promote pin", "pin menus you open from now on", "already open won't change");
        summaryContains(Settings.HIDE_PIN_MENU_ROWS.key, "rows you pick", "pin menus you open from now on", "already open won't change");
        summaryContains(Settings.COPY_IMAGE.key, "full-size picture on the clipboard", "Needs Download pins on", "Videos don't get the row");
        summaryContains(Settings.SHARE_IMAGE.key, "full-size picture itself, not a link", "Android's share menu", "Needs Download pins on", "Videos don't get the row");
        summaryContains(Settings.SAVE_DOWNLOADED_PINS.key, "also saves it to your profile", "Grid and board downloads", "Needs Download pins on");
        summaryContains(Settings.DOWNLOAD_SAVED_PINS.key, "also downloads it", "from any screen", "Needs Download pins on");
        summaryContains(Settings.SHUFFLE_BOARDS.key, "Shuffle to a board's menu", "Original order and puts them back", "Nothing changes on Pinterest");
        summaryContains(Settings.LONG_PRESS_HIDE_SAVE.key, "Pinterest's Save button", "long-press menu", "Saving from the pin itself still works");
        summaryContains(Settings.LONG_PRESS_HIDE_SEND.key, "Pinterest's Send button", "long-press menu", "Sharing from the pin itself still works");
        summaryContains(Settings.LONG_PRESS_HIDE_SEND_APP.key, "straight to WhatsApp or the app you last shared with", "long-press menu", "Send still lists every app");
        summaryContains(Settings.LONG_PRESS_HIDE_SEARCH.key, "Pinterest's Search image button", "long-press menu", "The lens on a pin you open still searches");
        summaryContains(Settings.LONG_PRESS_HIDE_SEE_MORE.key, "the heart and the crossed-out eye", "long-press menu");
        summaryContains("action_long_press_menu", "which menu opens when you long-press a grid pin", "round one or its list of named buttons", "works only on the round one");
        summaryContains(Settings.LONG_PRESS_VIEW.key, "View to a grid pin's long-press menu", "full screen without opening the pin", "Pinch or double-tap to zoom",
                "Swipe sideways for the next pin");
        summaryContains(Settings.VIEWER_ARROWS.key, "arrow buttons", "pins before and after it in the grid", "Swiping sideways works either way");
        summaryContains(Settings.LONG_PRESS_COPY.key, "Copy to a grid pin's long-press menu", "full-size picture on the clipboard", "Videos don't get it");
        summaryContains(Settings.LONG_PRESS_DELETE.key, "Delete to the long-press menu on pins you made", "Unsave Pin on pins you saved",
                "Pinterest asks before it removes one", "Other people's pins don't get it");
        summaryContains(Settings.LONG_PRESS_STAYS.key, "without choosing leaves it open", "so you can tap a button", "Tap outside it or press Back");
        summaryContains(Settings.HIDE_COMMENTS.key, "comments and comment previews under pins", "next time the screen updates", "doesn't change who can comment");
        summaryContains(Settings.HIDE_SUGGESTED_REPLIES.key, "suggested replies next to the comment box", "write and post your own comment", "next time you open comments");
        summaryContains(Settings.HIDE_COMMENT_PREVIEWS.key, "comment photos shown under a pin", "comment box and the way into all comments stay", "next time the screen updates");
        summaryContains(Settings.HIDE_TOPIC_SUGGESTIONS.key, "\"Ideas you might love\" row of topic bubbles under pins", "next time Pinterest shows it", "Comments and related pins stay");
        summaryContains(Settings.HIDE_INBOX_UPDATES.key, "Updates section out of your Inbox", "Pinterest doesn't load it", "Your messages stay");
        summaryContains(Settings.HIDE_HOME_SUGGESTIONS.key, "\"More ideas for your board\"", "\"See more like this?\" bubble off pins", "next time Home loads");
        summaryContains(Settings.HIDE_REFINE_SEARCH.key, "\"Refine your search\" lists of suggested searches", "pins close up", "next time results load");
        summaryContains(Settings.HIDE_BLOCKED_PEOPLE.key, "accounts you've blocked", "home feed, search and related pins",
                "Open Blocked accounts in Pinterest's settings once", "Knows no blocked accounts yet.");
        summaryContains(Settings.BOARDS_OPEN_ON_SAVES.key, "open on All saves", "\"Show recommendations first\"",
                "one tap away", "nothing changes on your account", "next time you open a board");
        summaryContains(Settings.HIDE_SAVED_PINS.key, "out of your home feed", "Your boards still show them");
        summaryContains(Settings.BACK_LEAVES_HOME.key, "scrolled down Home", "Back leaves Pinterest",
                "instead of jumping to the top");
        summaryContains(Settings.HIDE_REFRESH_PILL.key, "pill that offers new pins", "after you've been away",
                "Pull down on Home");
        summaryContains(Settings.HIDE_OFFLINE_BANNER.key, "says you're offline, then back online",
                "next time your connection drops");
        summaryContains(Settings.HIDE_TIPS.key, "how-to tips", "hint on the Save button", "first-time tours",
                "\"Invite collaborators\" pop-up after you save", "already open stays");
        summaryContains(Settings.HIDE_SAVE_BUTTON_HINT.key, "Only the save-for-later hint", "on the Save button",
                "Every other tip keeps showing", "already open stays");
        summaryContains(Settings.HIDE_SAVED_PINS_ELSEWHERE.key, "out of search results", "More to explore pins under a pin you open",
                "Your boards still show them");
        summaryContains(Settings.QUIET_EMAIL_REMINDER.key, "optional reminder to confirm your email", "already open stays", "sign-in still work as usual");
        summaryContains(Settings.HIDE_SURVEY_PROMPTS.key, "\"Got a minute?\" survey invite", "the way Maybe later does",
                "sponsored polls don't pop up", "already open stays");
        summaryContains(Settings.HIDE_POPUP_BANNERS.key, "banners Pinterest pops up over your feed",
                "\"Shop recommended merchants\"", "the way their X does", "already open stays");
        summaryContains(Settings.HIDE_RELATED_PINS.key, "grid of more pins", "doesn't load", "next pin you open");
        summaryContains(Settings.HIDE_CREATOR_NAME.key, "creator's name and badge", "picture stays",
                "still opens their profile", "next pin you open");
        summaryContains(Settings.HIDE_PIN_AUTHOR.key, "creator's whole row", "picture and name", "next pin you open");
        summaryContains(Settings.HIDE_PIN_DESCRIPTION.key, "title and description", "likes and comments bar stays", "posted date and image size");
        summaryContains(Settings.SHOW_IMAGE_SIZE.key, "picture's size", "largest copy", "original a download saves",
                "Videos show nothing");
        summaryContains(Settings.SWIPE_TO_CLOSE_PINS.key, "pulling it down", "Back and the back arrow", "next pin you open");
        summaryContains(Settings.PIN_PAGE_ARROWS.key, "arrow buttons", "pins before and after it", "Swiping works either way",
                "Drag an arrow", "next pin you open");
        summaryContains(Settings.PLAIN_ARROWS.key, "on pin pages and in View", "without their dark circle", "soft shadow",
                "white picture");
        summaryContains(Settings.VOLUME_KEYS_CHANGE_PINS.key, "in View", "volume down goes to the next pin",
                "don't change the volume there", "work as always");
        summaryContains(Settings.LOAD_PINS_AHEAD.key, "keeps more pins ready", "quick swipes don't wait",
                "Pinterest keeps one", "next pin you open");
        summaryContains(Settings.SWIPE_BETWEEN_PINS.key, "sideways", "new accounts", "after a long break",
                "they turn it on too", "next pin you open");
        summaryContains(Settings.PIN_PAGE_FULL_SCREEN.key, "side of a pin you opened", "just under the next arrow",
                "swipe sideways", "leave on the last pin you saw", "Videos are skipped", "next pin you open");
        summaryContains(Settings.FULL_SIZE_PROFILE_PHOTOS.key, "profile photo", "full size", "next profile you open");
        summaryContains(Settings.BEST_VIDEO_QUALITY.key, "largest size", "more data", "next video you open");
        summaryContains(Settings.BOARD_SEARCH.key, "search box to the Save to sheet", "more than 10 boards",
                "next time you save a pin");
        summaryContains(Settings.BOARD_ORDER_WHEN_SAVING.key, "Save to sheet", "custom order", "A to Z");
        summaryContains(Settings.ALWAYS_ASK_FOR_BOARD.key, "straight to your profile", "Save to sheet",
                "Profile row", "next time you save a pin");
        summaryContains(Settings.LIKE_COMMENT_HISTORY.key, "pins you like", "comments you post", "stays on this phone");
        summaryContains(Settings.NO_PIN_VIDEO_AUTOPLAY.key, "tap play", "go back to", "next pin you open");
        summaryContains(Settings.START_PIN_VIDEOS_MUTED.key, "sound off", "speaker", "next pin you open");
        summaryContains(Settings.PINCH_TO_ZOOM_ONLY.key, "full screen", "look like it", "next time you pinch");
        summaryContains(Settings.HIDE_HIGHLIGHT_RING.key, "thick blue ring", "buttons such as Save");
        summaryContains(Settings.HIDE_VISUAL_SEARCH_THUMBNAILS.key, "lens button", "stack of cropped pictures", "next pin you open");
        summaryContains(Settings.FOLD_RELATED_PINS.key, "arrow under a pin", "don't load until you tap it", "last choice is kept", "Hide related pins wins");
        summaryContains(Settings.LET_SCREEN_SLEEP.key, "keeps the screen on while a video is on it", "usual timeout",
                "next pin you open");
        summaryContains(Settings.CUSTOM_SAVE_SOUND.key, "sound you pick below", "when you save a pin",
                "With no sound picked, Pinterest's plays");
        summaryContains(Settings.SILENT_SAVE_TAPS.key, "soft tap", "tap Save on a pin", "pick a board",
                "sound you picked above still plays", "next pins and boards");
        summaryContains(Settings.CUSTOM_FONT.key, "font you pick below", "the system font or a font file", "Icons keep their own font",
                "Restart Pinterest");
        summaryContains(Settings.CUSTOM_SPLASH_LOGO.key, "logo picked when patching", "Android 13 and newer",
                "from the next start");
        summaryContains(Settings.HIDE_HOLIDAY_ANIMATION.key, "seasonal animation", "straight to Home",
                "Pinterest's own logo stays", "next time Pinterest starts");
        summaryContains(Settings.HIDE_BOARD_TAB_BUTTON.key, "See board button", "board tab on Home", "next time the tab opens");
        summaryContains(Settings.HIDE_BOARD_TAB_SUBTITLE.key, "More ideas for", "only the board name", "next time the tab opens");
        summaryContains(Settings.BOARD_TAB_COVERS.key, "Long-press", "board tab on Home", "go black");
    }

    @Test public void aliasesKeepAccentMatchingGroupingAndTheSpokenResultCount() {
        Map<String, Object> before = savedValues();
        EditText search = findSearch(dialog.getView());
        search.setText("  ÍCONS  toolbar   interface  ");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(2, list().getCount());
        assertTrue(list().getItemAtPosition(0) instanceof PreferenceCategory);
        assertEquals("Interface", ((Preference) list().getItemAtPosition(0)).getTitle());
        assertSame(page.findPreference(Settings.HIDE_HEADER_BUTTONS.key), list().getItemAtPosition(1));
        assertEquals("1 setting found", resultCount(dialog.getView()).getText().toString());
        assertNothingChanged(before);
        search.setText("toolbar icons noSuchTerm987654");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals("0 settings found", resultCount(dialog.getView()).getText().toString());
        assertFalse(contains(Settings.HIDE_HEADER_BUTTONS.key));
    }

    @Test public void aliasesCannotAddRowsForPatchesThisBuildDoesNotHave() {
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS);
        recreate();
        for (Map.Entry<String, String> alias : SettingsNavigation.localizedSearchAliases().entrySet()) {
            assertNull(page.findPreference(alias.getKey()));
            findSearch(dialog.getView()).setText(alias.getValue());
            ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
            assertFalse(alias.getKey(), contains(alias.getKey()));
            assertEquals("0 settings found", resultCount(dialog.getView()).getText().toString());
            assertEquals(1, list().getCount());
            assertEquals("No matching settings", ((Preference) list().getItemAtPosition(0)).getTitle());
        }
    }

    @Test public void theAmoledWordsFindTheBlackSurfacesABuildWithoutTheBarStillHas() {
        EnumSet<PatchFamily.Capability> withoutBar = EnumSet.allOf(PatchFamily.Capability.class);
        withoutBar.remove(PatchFamily.Capability.BOTTOM_BAR);
        PatchFamily.capabilitiesForTests = withoutBar;
        recreate();
        assertNull(page.findPreference(Settings.BLACK_BOTTOM_BAR.key));
        findSearch(dialog.getView()).setText("theme amoled");
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue(contains(Settings.BLACK_COMMENTS.key));
        assertTrue(contains(Settings.BLACK_PIN_MENU.key));
        assertTrue(contains(Settings.BLACK_SAVE_SHEET.key));
        assertTrue(contains(Settings.BLACK_SHEETS.key));
        assertTrue(contains(Settings.BLACK_BOARDS.key));
        assertTrue(contains(Settings.BLACK_TOASTS.key));
        assertFalse(contains(Settings.BLACK_BOTTOM_BAR.key));
    }

    @Test public void alternateSearchWordsFindTheActualRowsInEveryShippedLanguage() {
        String[][] languages = {{"en", null}, {"de", "de"}, {"es", "es"}, {"in-rID", "in"}, {"pt-rBR", "pt-rbr"},
                {"ru", "ru"}, {"tr", "tr"}, {"uk", "uk"}, {"pl", "pl"}, {"ar", "ar"}};
        Map<String, String> english = SettingsNavigation.localizedSearchAliases();
        for (String[] language : languages) {
            controller.close();
            org.robolectric.RuntimeEnvironment.setQualifiers("+" + language[0]);
            controller = Robolectric.buildActivity(Activity.class).setup().visible();
            dialog = SettingsL10nTest.show(controller.get());
            page = page(dialog);
            Map<String, String> table = language[1] == null ? new TreeMap<>() : SettingsL10nTest.TranslationsForTests.of(language[1]);
            for (Map.Entry<String, String> alias : english.entrySet()) {
                String words = table.getOrDefault(alias.getValue(), alias.getValue());
                // All words must match together, whatever order they were typed in.
                List<String> terms = Arrays.asList(words.split("\\s+"));
                java.util.Collections.reverse(terms);
                findSearch(dialog.getView()).setText(String.join("  ", terms));
                ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
                assertTrue(language[0] + ": " + words + " missed " + alias.getKey(), contains(alias.getKey()));
                assertSame(page.findPreference(alias.getKey()), list().getItemAtPosition(position(alias.getKey())));
            }
        }
    }

    private void summaryContains(String key, String... details) {
        Preference row = page.findPreference(key);
        assertNotNull(key, row);
        String summary = String.valueOf(row.getSummary());
        for (String detail : details) assertTrue(key + ": " + summary, summary.contains(detail));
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
     * On the S22, Back left TalkBack's focus on the whole screen, so a screen reader user lost
     * their place in the list. It goes back to the row the page was opened from. Robolectric's
     * window has no surface and drops accessibility focus on its next traversal, so the test
     * reads the focus event the row sent rather than the row's state afterwards.
     */
    @Test public void backPutsScreenReaderFocusOnTheRowThePageCameFrom() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        org.robolectric.Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        layout(dialog.getView());
        page.navigation.navigate("Feed");
        layout(dialog.getView());
        page.navigation.back();
        layout(dialog.getView());
        assertEquals("Feed", focusedTitle(a11y));
        // About is the last of the App group, further down the main page than Feed. The list goes
        // back to where it was scrolled when the row was tapped, so the row is there to take the
        // focus.
        list().setSelection(position("section_About"));
        layout(dialog.getView());
        tap("section_About");
        layout(dialog.getView());
        assertEquals("About", screenTitle());
        page.navigation.back();
        layout(dialog.getView());
        assertEquals("About", focusedTitle(a11y));
        assertEquals("HushPinterest", screenTitle());
    }

    /** The first text of the last row that took accessibility focus. */
    private static String focusedTitle(android.view.accessibility.AccessibilityManager a11y) {
        String title = null;
        for (android.view.accessibility.AccessibilityEvent event : org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents()) {
            if (event.getEventType() != android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) continue;
            title = event.getText().isEmpty() ? null : String.valueOf(event.getText().get(0));
        }
        return title;
    }

    private static TextView resultCount(View view) {
        if (view instanceof TextView && !(view instanceof EditText)
                && view.getAccessibilityLiveRegion() == View.ACCESSIBILITY_LIVE_REGION_POLITE) return (TextView) view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = resultCount(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    @Test @Config(sdk = {29, 30, 33, 36})
    public void recreationKeepsTheCategoryAndSearchQuery() {
        page.navigation.open(page.findPreference(Settings.CHECK_FOR_RELEASES.key));
        recreate();
        assertTrue(contains(Settings.CHECK_FOR_RELEASES.key));
        assertEquals(1 + categoryCount("Updates") + resetRow(), list().getCount());
        assertTrue(contains(Settings.DISABLE_UPDATE_NAG.key));
        page.navigation.back();
        findSearch(dialog.getView()).setText("new releases");
        recreate();
        assertEquals("new releases", findSearch(dialog.getView()).getText().toString());
        assertTrue(contains(Settings.CHECK_FOR_RELEASES.key));
    }

    @Test public void bothBackPathsReturnToTheIndexBeforeClosingTheDialog() {
        page.navigation.open(page.findPreference(Settings.HIDE_ADS.key));
        SettingsL10nTest.backOf(dialog).performClick();
        assertTrue(dialog.getDialog().isShowing());
        assertEquals(HOME_ROWS, list().getCount());
        page.navigation.navigate("About");
        dialog.getDialog().onBackPressed();
        // About opens from the home page like every other page, so one Back is home again.
        assertTrue(dialog.getDialog().isShowing());
        assertEquals(HOME_ROWS, list().getCount());
        assertEquals("HushPinterest", screenTitle());
        dialog.getDialog().onBackPressed();
        ShadowLooper.idleMainLooper();
        assertFalse(controller.get().isFinishing());
    }

    /**
     * A screen reader's scroll while the logo and the search show takes them up first. The list is
     * as tall as the screen below the bar, so its own scroll went by the rows past the bottom edge.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h400dp-night-xhdpi")
    public void aReadersScrollTakesTheTopUpBeforeTheRows() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        HeaderColumn column = SettingsL10nTest.columnOf(dialog);
        // Tall enough that one page takes the whole top up.
        layout(dialog.getView(), 1200);
        assertTrue("nothing of the list is past the bottom", column.hiddenBelow() > 0);
        assertEquals(0, column.getScrollY());
        int sent = org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents().size();

        assertTrue(list().performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null));
        ShadowLooper.idleMainLooper();
        assertEquals("rows are still past the bottom", 0, column.hiddenBelow());
        assertEquals("the rows went by with the top", 0, list().getFirstVisiblePosition());
        assertEquals(0, list().getChildAt(0).getTop());
        boolean told = false;
        List<android.view.accessibility.AccessibilityEvent> events = org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents();
        for (android.view.accessibility.AccessibilityEvent event : events.subList(sent, events.size())) {
            told |= event.getEventType() == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SCROLLED
                    && android.widget.ListView.class.getName().contentEquals(event.getClassName());
        }
        assertTrue("the reader isn't told that the list it asked moved", told);

        // From the first row the way back brings the top down again.
        assertTrue(canScroll(list(), android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD));
        assertTrue(list().performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD, null));
        assertEquals(0, column.getScrollY());
        assertFalse(canScroll(list(), android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD));

        // The column itself goes the same way: up, and back only while the list is at its first row.
        assertTrue(column.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null));
        assertTrue(canScroll(column, android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD));
        list().scrollListBy(100);
        assertFalse(canScroll(column, android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD));
        list().scrollListBy(-100);
        assertTrue(column.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD, null));
        assertEquals(0, column.getScrollY());
    }

    /**
     * A search typed on a hardware keyboard leaves touch mode, so the list keeps its first switch in
     * view and can end a little off its top, with the header pulled halfway down to show the box.
     * The first touch then took the rest of the header up before it landed, and hit another row.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w262dp-h567dp-night-440dpi")
    public void aTouchAfterTypingLeavesThePageWhereItWas() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        HeaderColumn column = SettingsL10nTest.columnOf(dialog);
        EditText search = findSearch(dialog.getView());
        // A top taller than the results the screen shows under it, as the notice is in a long
        // language or at a large text size, so the first switch starts below the screen.
        dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE).setMinimumHeight(Math.round(360 * 2.75f));
        touchMode(true);
        search.requestFocus();
        touchMode(false);
        // The keyboard takes the lower part of the screen, then goes again.
        layout(dialog.getView(), 720, 790);
        search.setText("Pause HushPinterest");
        search.setSelection(search.length());
        layout(dialog.getView(), 720, 790);
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        // The window's own layout shows every row. The screen under test is 9 px too short for them.
        assertEquals("the results don't fit the window", list().getCount(), list().getChildCount());
        int rows = list().getChildAt(list().getChildCount() - 1).getBottom() - list().getChildAt(0).getTop();
        layout(dialog.getView(), 720, 790);
        int screen = 790 - list().getHeight() + rows - 9;
        layout(dialog.getView(), 720, screen);
        search.setSelection(0);
        search.setSelection(search.length());
        layout(dialog.getView(), 720, screen);
        assertFalse("the list is at its top, so nothing is left to test", HeaderColumn.atTop(list()));
        assertTrue("the search box left the screen while typing", shows(search));
        int was = column.getScrollY();
        assertTrue("the header is out of the way already", was > 0 && column.hiddenBelow() > 0);

        // The tap goes to whatever is under the finger right after this.
        touchMode(true);
        assertEquals("the page moved under the finger", was, column.getScrollY());
        layout(dialog.getView(), 720, screen);
        assertTrue(search.isFocused());
        assertEquals("the page moved after the touch", was, column.getScrollY());

        // Flinging through the results still takes the header out of the way.
        search.setText("Hide");
        layout(dialog.getView(), 720, screen);
        assertTrue("the header is out of the way already", column.hiddenBelow() > 0);
        list().fling(4000);
        ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals("the header stayed halfway over a fling", 0, column.hiddenBelow());
    }

    /** Switches between a touch and a hardware keyboard, as Android does on the first of either. */
    private void touchMode(boolean on) {
        org.robolectric.util.ReflectionHelpers.callInstanceMethod(org.robolectric.util.ReflectionHelpers.callInstanceMethod(
                dialog.getDialog().getWindow().getDecorView(), "getViewRootImpl"), "ensureTouchMode",
                org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, on));
    }

    /** Whether the middle of [view], where a field has its text, shows below the bar. */
    private boolean shows(View view) {
        HeaderColumn column = SettingsL10nTest.columnOf(dialog);
        android.graphics.Rect at = new android.graphics.Rect(0, 0, view.getWidth(), view.getHeight());
        column.offsetDescendantRectToMyCoords(view, at);
        return at.centerY() > column.getScrollY() + column.pinnedBottom() && at.centerY() < column.getScrollY() + column.getHeight();
    }

    /** A page that fits the list, with rows past the bottom while the top shows, says it scrolls. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aShortPagesHiddenRowsCanBeReachedByAReader() {
        page.navigation.navigate("Updates");
        // The open search field sits over the list; folded, nothing but the tabs would.
        dialog.openSearch();
        HeaderColumn column = SettingsL10nTest.columnOf(dialog);
        int height = 400;
        do layout(dialog.getView(), height += 20);
        while (height < 3000 && list().canScrollVertically(1));
        assertFalse("the page never fit its list", list().canScrollVertically(1));
        assertTrue("nothing of the list is past the bottom", column.hiddenBelow() > 0);
        assertTrue(canScroll(list(), android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD));
        assertTrue(list().performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null));
        assertEquals(0, column.hiddenBelow());
        assertFalse("there's nothing more to show", canScroll(list(), android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD));
    }

    /**
     * With a keyboard the list keeps a selected row and goes back to it whenever it lays out again.
     * The row a screen reader is on becomes that row, so a change on the page leaves the list, and
     * the reader's focus, where they are.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h400dp-night-xhdpi")
    public void theListStaysWithTheReaderWhenItLaysOutAgain() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        page.navigation.navigate("Interface");
        layout(dialog.getView(), 800);
        // What the first key pressed does.
        org.robolectric.util.ReflectionHelpers.callInstanceMethod(org.robolectric.util.ReflectionHelpers.callInstanceMethod(
                dialog.getDialog().getWindow().getDecorView(), "getViewRootImpl"), "ensureTouchMode",
                org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, false));
        assertFalse(list().isInTouchMode());
        list().requestFocus();
        list().setSelection(1);
        layout(dialog.getView(), 800);
        assertEquals(1, list().getSelectedItemPosition());
        for (int i = 0; i < 4; i++) list().scrollListBy(300);
        int first = list().getFirstVisiblePosition();
        assertTrue("the page didn't scroll past its selected row", first > 1);
        int top = list().getChildAt(0).getTop();

        View row = list().getChildAt(1);
        int read = list().getPositionForView(row);
        row.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 800);
        page.navigation.restartChanged();
        layout(dialog.getView(), 800);
        assertEquals("the list jumped", first, list().getFirstVisiblePosition());
        assertEquals(top, list().getChildAt(0).getTop());
        assertEquals(read, list().getSelectedItemPosition());
        // That's for the list alone. Said in front of every row, "selected" tells nobody anything.
        View selected = list().getChildAt(read - first);
        assertTrue("the list doesn't mark its row", selected.isSelected());
        assertFalse("the reader says selected before the row", selected.createAccessibilityNodeInfo().isSelected());
    }

    /**
     * TalkBack moves its focus to the row a list says is selected. After Back the list said so for
     * the row it was put at and again for each row TalkBack went to, so with a keyboard two rows of
     * the main page took the focus from each other without end. Only a key moves the reader now.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h400dp-night-xhdpi")
    public void onlyAKeyTellsTheReaderThatTheSelectionMoved() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        org.robolectric.util.ReflectionHelpers.callInstanceMethod(org.robolectric.util.ReflectionHelpers.callInstanceMethod(
                dialog.getDialog().getWindow().getDecorView(), "getViewRootImpl"), "ensureTouchMode",
                org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, false));
        assertFalse(list().isInTouchMode());
        list().requestFocus();
        layout(dialog.getView(), 800);
        ShadowLooper.idleMainLooper();

        int sent = selectedEvents(a11y);
        page.navigation.navigate("Privacy");
        layout(dialog.getView(), 800);
        ShadowLooper.idleMainLooper();
        page.navigation.back();
        layout(dialog.getView(), 800);
        ShadowLooper.idleMainLooper();
        assertTrue("the list has no selection to speak of", list().getSelectedItemPosition() >= 0);
        assertEquals("the reader was sent to the row the page was put at", sent, selectedEvents(a11y));

        // The reader goes to another row, as it does on its own or under a finger.
        int before = list().getSelectedItemPosition();
        View row = null;
        for (int i = list().getChildCount() - 1; i >= 0 && row == null; i--) {
            int position = list().getFirstVisiblePosition() + i;
            if (position != before && list().getAdapter().isEnabled(position)) row = list().getChildAt(i);
        }
        assertNotNull(row);
        int read = list().getPositionForView(row);
        row.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 800);
        ShadowLooper.idleMainLooper();
        assertEquals("the list didn't follow the reader", read, list().getSelectedItemPosition());
        assertEquals("the reader was sent to the row it was on", sent, selectedEvents(a11y));

        // An arrow key moves it, there and back.
        for (int key : new int[]{android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN}) {
            int from = list().getSelectedItemPosition();
            sent = selectedEvents(a11y);
            list().dispatchKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, key));
            list().dispatchKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, key));
            ShadowLooper.idleMainLooper();
            assertTrue("the key didn't move the selection", from != list().getSelectedItemPosition());
            assertEquals("the reader isn't told that a key moved the selection", sent + 1, selectedEvents(a11y));
        }
    }

    /**
     * The card that says HushPinterest is paused comes in over the Pause switch, and goes again. A
     * list gives a reader's focus back by position, so it went to the heading above the switch, then
     * to the row below it, and the switch's new state was never read.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h400dp-night-xhdpi")
    public void theReaderStaysOnPauseWhenItsCardComesAndGoes() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        org.robolectric.Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        findSearch(dialog.getView()).setText("Pause HushPinterest");
        layout(dialog.getView(), 800);
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 800);
        String pause = String.valueOf(page.findPreference(BaseSettings.PAUSED.key).getTitle());
        for (int press = 0; press < 2; press++) {
            int at = position(BaseSettings.PAUSED.key);
            View row = list().getChildAt(at - list().getFirstVisiblePosition());
            // The event alone: Robolectric's window takes the focus itself away on its next traversal.
            row.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);
            ShadowLooper.idleMainLooper();
            assertEquals(pause, focusedTitle(a11y));
            int read = focusEvents(a11y);

            tap(BaseSettings.PAUSED.key);
            layout(dialog.getView(), 800);
            ShadowLooper.idleMainLooper();
            assertTrue("the card didn't come or go", at != position(BaseSettings.PAUSED.key));
            assertTrue("the reader isn't put back on the switch", focusEvents(a11y) > read);
            assertEquals(pause, focusedTitle(a11y));
        }
    }

    /** How often a row took accessibility focus. */
    private static int focusEvents(android.view.accessibility.AccessibilityManager a11y) {
        int count = 0;
        for (android.view.accessibility.AccessibilityEvent event : org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents()) {
            if (event.getEventType() == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) count++;
        }
        return count;
    }

    /**
     * Undo comes up under the page and takes its height from the list. Reset to defaults is the last
     * row, so it slid past the end and the list put the reader on the switch above it, which talked
     * over the offer. The row stays in view under the reader, and Undo stays long enough to reach.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h400dp-night-xhdpi")
    public void theReaderStaysOnResetWhenUndoComesUp() {
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        org.robolectric.Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        page.navigation.navigate("Feed");
        tap(Settings.HIDE_ADS.key);
        layout(dialog.getView(), 800);
        SettingsL10nTest.columnOf(dialog).collapse();
        for (int i = 0; i < 40 && list().canScrollVertically(1); i++) list().scrollListBy(300);
        layout(dialog.getView(), 800);
        int reset = position(SettingsNavigation.RESET);
        View row = list().getChildAt(reset - list().getFirstVisiblePosition());
        assertNotNull("Reset to defaults isn't on the screen", row);
        // The event alone: Robolectric's window takes the focus itself away on its next traversal.
        row.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);
        ShadowLooper.idleMainLooper();
        assertEquals("Reset to defaults", focusedTitle(a11y));
        int tall = list().getHeight();

        page.navigation.resetPage();
        layout(dialog.getView(), 800);
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        layout(dialog.getView(), 800);
        assertTrue(dialog.undoShown());
        assertTrue("Undo took no height from the list", list().getHeight() < tall);
        row = list().getChildAt(reset - list().getFirstVisiblePosition());
        assertNotNull("the row under the reader slid past the end", row);
        assertTrue(row.getBottom() <= list().getHeight());
        assertEquals("Reset to defaults", focusedTitle(a11y));

        // It outlasts its usual time, and a reader on it keeps it.
        ShadowLooper.idleMainLooper(SettingsDialog.UNDO_SHOWN_MS + 1000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue("Undo left before a reader could get to it", dialog.undoShown());
        View undo = dialog.getView().findViewWithTag(SettingsDialog.UNDO_ACTION);
        assertTrue(undo.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null));
        assertTrue(undo.isAccessibilityFocused());
        assertTrue(undo.performClick());
        ShadowLooper.idleMainLooper();
        layout(dialog.getView(), 800);
        assertFalse(dialog.undoShown());
        assertFalse(Settings.HIDE_ADS.savedValue());
        assertEquals("the reader was left nowhere", "Reset to defaults", focusedTitle(a11y));
    }

    /** How often the settings list said that its selection moved. */
    private static int selectedEvents(android.view.accessibility.AccessibilityManager a11y) {
        int count = 0;
        for (android.view.accessibility.AccessibilityEvent event : org.robolectric.Shadows.shadowOf(a11y).getSentAccessibilityEvents()) {
            if (event.getEventType() == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SELECTED
                    && android.widget.ListView.class.getName().contentEquals(event.getClassName())) count++;
        }
        return count;
    }

    private static boolean canScroll(View view, android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction way) {
        android.view.accessibility.AccessibilityNodeInfo info = view.createAccessibilityNodeInfo();
        return info.isScrollable() && info.getActionList().contains(way);
    }

    // A window as short as the layouts below, 400 px, so the window's own layout leaves both the
    // overview and the page opened from it taller than the list and neither snaps back to the top.
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h200dp-night-xhdpi")
    public void aNewPageStartsAtTheTopAfterThePreviousPageWasScrolled() {
        Object root = org.robolectric.util.ReflectionHelpers.callInstanceMethod(
                dialog.getDialog().getWindow().getDecorView(), "getViewRootImpl");
        org.robolectric.util.ReflectionHelpers.callInstanceMethod(root, "ensureTouchMode",
                org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, true));
        try {
            layout(dialog.getView(), 400);
            assertTrue(list().isInTouchMode());
            list().scrollListBy(120);
            int homePosition = list().getFirstVisiblePosition();
            int homeOffset = list().getChildAt(0).getTop();
            assertTrue(homePosition > 0 || homeOffset < 0);
            page.navigation.navigate("Pause, backup and diagnostics");
            // Preference updates can arrive after navigation but before the next layout.
            ((android.widget.BaseAdapter) page.getPreferenceScreen().getRootAdapter()).notifyDataSetChanged();
            layout(dialog.getView(), 400);
            assertEquals(0, list().getFirstVisiblePosition());
            assertEquals(list().getPaddingTop(), list().getChildAt(0).getTop());
            list().scrollListBy(100);
            assertTrue(list().getFirstVisiblePosition() > 0 || list().getChildAt(0).getTop() < 0);
            // Back is home, where the list was left, and the next page starts at its top again.
            assertTrue(page.navigation.back());
            layout(dialog.getView(), 400);
            assertEquals(homePosition, list().getFirstVisiblePosition());
            assertEquals(homeOffset, list().getChildAt(0).getTop());
            page.navigation.navigate("About");
            layout(dialog.getView(), 400);
            assertEquals(0, list().getFirstVisiblePosition());
            assertEquals(list().getPaddingTop(), list().getChildAt(0).getTop());
            assertTrue(page.navigation.back());
            layout(dialog.getView(), 400);
            assertEquals(homePosition, list().getFirstVisiblePosition());
            assertEquals(homeOffset, list().getChildAt(0).getTop());
        } finally {
            org.robolectric.util.ReflectionHelpers.callInstanceMethod(root, "ensureTouchMode",
                    org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, false));
        }
    }

    @Test public void visibleNavigationAndSearchKeepTheirAccessibilityRoles() {
        layout(dialog.getView());
        View heading = list().getChildAt(2);
        assertTrue(heading.createAccessibilityNodeInfo().isHeading());
        View feed = list().getChildAt(3);
        assertEquals(android.widget.Button.class.getName(), feed.createAccessibilityNodeInfo().getClassName());
        assertTrue(feed.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
        // Under the page's name.
        assertEquals("Hide ads", ((Preference) list().getItemAtPosition(1)).getTitle());
        page.navigation.back();
        findSearch(dialog.getView()).setText("Hide ads");
        layout(dialog.getView());
        View toggle = list().getChildAt(position(Settings.HIDE_ADS.key) - list().getFirstVisiblePosition());
        assertEquals(android.widget.Switch.class.getName(), toggle.createAccessibilityNodeInfo().getClassName());
        assertTrue(toggle.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
        assertFalse(Settings.HIDE_ADS.savedValue());
    }

    /**
     * The switches live in one application-wide store, and Pinterest can hold several accounts. The
     * About row and both backup rows say so, and each shipped language's word for accounts finds
     * all three in search.
     */
    @Test public void theAccountScopeIsSearchableInEveryShippedLanguage() {
        String[][] languages = {{"en", null}, {"de", "de"}, {"es", "es"}, {"in-rID", "in"}, {"pt-rBR", "pt-rbr"},
                {"ru", "ru"}, {"tr", "tr"}, {"uk", "uk"}, {"pl", "pl"}, {"ar", "ar"}};
        for (String[] language : languages) {
            controller.close();
            org.robolectric.RuntimeEnvironment.setQualifiers("+" + language[0]);
            controller = Robolectric.buildActivity(Activity.class).setup().visible();
            dialog = SettingsL10nTest.show(controller.get());
            page = page(dialog);
            Map<String, String> table = language[1] == null ? new TreeMap<>() : SettingsL10nTest.TranslationsForTests.of(language[1]);
            String word = table.getOrDefault("Accounts", "Accounts").toLowerCase(java.util.Locale.ROOT);
            findSearch(dialog.getView()).setText(word);
            ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
            List<String> found = new ArrayList<>();
            for (int i = 0; i < list().getCount(); i++) {
                Object item = list().getItemAtPosition(i);
                if (item instanceof Preference && !(item instanceof PreferenceCategory)) found.add(String.valueOf(((Preference) item).getTitle()));
            }
            for (String title : Arrays.asList("Accounts", "Export settings", "Import settings")) {
                assertTrue(language[0] + ": searching " + word + " misses " + title + " in " + found,
                        found.contains(table.getOrDefault(title, title)));
            }
        }
    }

    /** All pages are rendered with the same viewport as the design reference. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderEveryPageAndSearchOffscreen() throws Exception {
        capture("00-overview");
        for (Preference section : page.sections()) {
            page.navigation.open(section);
            capture(section.getTitle().toString().toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", "-"));
        }
        // Back from the last page is home, which runs past a phone's height now that the More
        // settings pages are listed on it.
        assertTrue(page.navigation.back());
        assertEquals(HOME_ROWS, list().getCount());
        list().setSelection(list().getCount() - 1);
        capture("00-overview-bottom");
        list().setSelectionFromTop(0, 0);
        findSearch(dialog.getView()).setText("links");
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        capture("search-results");
        findSearch(dialog.getView()).setText("noSuchSetting987654");
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        capture("search-empty");
        page.navigation.back();
        page.navigation.navigate("Pause, backup and diagnostics");
        Preference export = page.findPreference("action_export_diagnostic_report");
        export.getOnPreferenceClickListener().onPreferenceClick(export);
        AlertDialog report = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        captureDialog("dialog-report", report);
        report.dismiss();
        page.pendingImport = SettingsBackup.parse("{\"format\":\"hushpinterest-settings\",\"schema\":1,\"settings\":{\"hushpinterest_hide_ads\":false}}").toBundle();
        SettingsBackupPreference.onPageResumed(page);
        captureDialog("dialog-import", page.importPreview);
        page.importPreview.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        page.navigation.navigate("About");
        PreferenceCategory about = (PreferenceCategory) page.sections().get(page.sections().size() - 1);
        Preference licenses = null;
        for (int i = 0; i < about.getPreferenceCount(); i++) {
            if ("Licenses".contentEquals(about.getPreference(i).getTitle())) licenses = about.getPreference(i);
        }
        assertNotNull("no Licenses row on About", licenses);
        licenses.getOnPreferenceClickListener().onPreferenceClick(licenses);
        AlertDialog notice = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        captureDialog("dialog-licenses", notice);
        notice.dismiss();
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "ar-rXB-ldrtl-w390dp-h844dp-night-xhdpi")
    public void largeRightToLeftPagesKeepTheirCompleteText() throws Exception {
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            captureWholeHome("large-rtl-overview");
            for (Preference section : page.sections()) {
                page.navigation.open(section);
                layout(dialog.getView());
                assertUncutText(dialog.getView());
            }
            capture("large-rtl-about");
            captureWholeInterface("large-rtl-interface");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    /**
     * Brazilian Portuguese runs longer than English. Every page still wraps its
     * whole text at twice the text size, and the table is the one on screen.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "pt-rBR-w390dp-h844dp-night-xhdpi")
    public void brazilianPortuguesePagesKeepTheirCompleteText() throws Exception {
        assertEquals("Atualizações", String.valueOf(page.findPreference(Settings.CHECK_FOR_RELEASES.key)
                .getParent().getTitle()));
        capture("pt-br-overview");
        page.navigation.navigate("Feed");
        capture("pt-br-feed");
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            // The screen comes back on Feed, the page it was left on. One Back is home.
            assertTrue("the screen didn't come back on the page it was left on", page.navigation.back());
            captureWholeHome("pt-br-large-overview");
            for (Preference section : page.sections()) {
                page.navigation.open(section);
                layout(dialog.getView());
                assertUncutText(dialog.getView());
            }
            page.navigation.navigate("Feed");
            capture("pt-br-large-feed");
            page.navigation.navigate("Links");
            capture("pt-br-large-links");
            page.navigation.navigate("Pause, backup and diagnostics");
            capture("pt-br-large-pause");
            captureWholeInterface("pt-br-large-interface");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    /**
     * The home page from its status card to Support, a screen at a time: both headings and every
     * page row keep their whole text, and the last rows are drawn as well as the first.
     */
    private void captureWholeHome(String name) throws Exception {
        assertEquals(HOME_ROWS, list().getCount());
        for (int i = 0; i < list().getCount(); i++) {
            list().setSelectionFromTop(i, 0);
            layout(dialog.getView());
            assertUncutText(dialog.getView());
        }
        capture(name + "-bottom");
        list().setSelectionFromTop(0, 0);
        capture(name);
    }

    private void captureWholeInterface(String name) throws Exception {
        page.navigation.navigate("Interface");
        for (int i = 0; i < list().getCount(); i++) {
            list().setSelectionFromTop(i, 0);
            layout(dialog.getView());
            assertUncutText(dialog.getView());
        }
        capture(name + "-bottom");
        list().setSelectionFromTop(0, 0);
        capture(name);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void recoveryKeepsRetryAndBackVisible() throws Exception {
        dialog.dismiss();
        controller.get().getFragmentManager().executePendingTransactions();
        HushPinterestPreferenceFragment.failNextInitialization = new IllegalStateException("render recovery");
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
        capture("recovery");
        assertNull(page.navigation);
        assertEquals(3, list().getCount());
        assertUncutText(dialog.getView());
    }

    /**
     * English for HushPinterest is picked from its row and the open screen is drawn again in it at
     * once: the same page, the same activity, no restart owed, and Pinterest still in Turkish. The
     * choice is there after the screen is rebuilt, and following Pinterest again brings the Turkish
     * back the same way.
     */
    @Test @Config(qualifiers = "tr-w390dp-h844dp-night-xhdpi")
    public void pickingEnglishDrawsTheOpenPageAgainAtOnceAndPinterestStaysTurkish() throws Exception {
        Map<String, String> turkish = SettingsL10nTest.TranslationsForTests.of("tr");
        Activity activity = controller.get();
        java.util.Locale phone = java.util.Locale.getDefault();
        page.navigation.navigate("Pause, backup and diagnostics");
        int rows = list().getCount();
        assertEquals(turkish.get("Pause, backup and diagnostics"), screenTitle());
        assertEquals(turkish.get("Pause HushPinterest"), titleOf(BaseSettings.PAUSED.key));
        assertEquals(turkish.get("HushPinterest language"), titleOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals(turkish.get("Same as Pinterest"), summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        View chip = dialog.getView().findViewWithTag(CategoryStrip.CHIP + "Links");
        assertTrue(allText(chip), allText(chip).contains(turkish.get("Links")));

        pickLanguage(1);
        chip = dialog.getView().findViewWithTag(CategoryStrip.CHIP + "Links");
        assertTrue("the page's chips stayed Turkish: " + allText(chip), allText(chip).contains("Links"));
        assertSame("the activity was recreated", activity, controller.get());
        assertFalse(activity.isFinishing());
        assertTrue(dialog.getDialog().isShowing());
        assertEquals("Pause, backup and diagnostics", screenTitle());
        assertEquals("the page changed under the choice", rows, list().getCount());
        assertEquals("Pause HushPinterest", titleOf(BaseSettings.PAUSED.key));
        assertEquals("HushPinterest language", titleOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals("English", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals("Back", String.valueOf(SettingsL10nTest.backOf(dialog).getContentDescription()));
        assertEquals("Search settings", String.valueOf(findSearch(dialog.getView()).getHint()));
        assertEquals("a language change asked for a restart", View.GONE, restartBar().getVisibility());
        assertEquals(AppLanguage.EN, BaseSettings.HUSH_LANGUAGE.persistedValue());
        // Pinterest's language and the phone's are where they were, and the rows are still built
        // on Pinterest's own context, which is where a path's menu labels are read from.
        assertEquals("tr", org.robolectric.RuntimeEnvironment.getApplication().getResources().getConfiguration()
                .getLocales().get(0).getLanguage());
        assertEquals("tr", activity.getResources().getConfiguration().getLocales().get(0).getLanguage());
        assertEquals(phone, java.util.Locale.getDefault());
        assertEquals("tr", page.findPreference(HushPinterestPreferenceFragment.LANGUAGE).getContext().getResources()
                .getConfiguration().getLocales().get(0).getLanguage());

        recreate();
        assertEquals("Pause, backup and diagnostics", screenTitle());
        assertEquals("English", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        while (page.navigation.back()) { }
        assertTrue(titles().toString(), titles().contains("If your account gets suspended"));
        assertEquals("HushPinterest", screenTitle());

        page.navigation.navigate("Pause, backup and diagnostics");
        pickLanguage(0);
        assertEquals(turkish.get("Pause, backup and diagnostics"), screenTitle());
        assertEquals(turkish.get("Pause HushPinterest"), titleOf(BaseSettings.PAUSED.key));
        assertEquals(turkish.get("Same as Pinterest"), summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals(turkish.get("Back"), String.valueOf(SettingsL10nTest.backOf(dialog).getContentDescription()));
        assertFalse("following Pinterest left a choice in the store",
                Setting.preferences.preferences.contains(BaseSettings.HUSH_LANGUAGE.key));
        recreate();
        assertEquals(turkish.get("Same as Pinterest"), summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        app.hushpinterest.extension.shared.Utils.awaitBackgroundTasksForTests();
    }

    /** A language Pinterest isn't in works the same way, Brazil's Portuguese included, whose table has a region. */
    @Test @Config(qualifiers = "tr-w390dp-h844dp-night-xhdpi")
    public void pickingAnotherLanguageDrawsThePageInIt() throws Exception {
        Map<String, String> portuguese = SettingsL10nTest.TranslationsForTests.of("pt-rbr");
        page.navigation.navigate("Pause, backup and diagnostics");
        pickLanguage(1 + app.hushpinterest.extension.shared.L10n.languages().indexOf(AppLanguage.PT));
        assertEquals(portuguese.get("Pause, backup and diagnostics"), screenTitle());
        assertEquals(portuguese.get("Pause HushPinterest"), titleOf(BaseSettings.PAUSED.key));
        assertEquals("Portugu" + (char) 0xEA + "s (Brasil)", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals(AppLanguage.PT, BaseSettings.HUSH_LANGUAGE.persistedValue());
        recreate();
        assertEquals(portuguese.get("Pause HushPinterest"), titleOf(BaseSettings.PAUSED.key));
        app.hushpinterest.extension.shared.Utils.awaitBackgroundTasksForTests();
    }

    /**
     * On a phone where Pinterest is already in English the two choices read the same, so Android has
     * no configuration change to report. The choice is saved, shown and kept all the same, and the
     * page stays where it was. Paused, the row still works: the choice is HushPinterest's own state.
     */
    @Test public void pickingEnglishWherePinterestIsEnglishIsSavedWithNoConfigurationChange() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        recreate();
        Activity activity = controller.get();
        android.content.res.Configuration before = new android.content.res.Configuration(
                activity.getResources().getConfiguration());
        page.navigation.navigate("Pause, backup and diagnostics");
        int rows = list().getCount();
        assertEquals("Same as Pinterest", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));

        pickLanguage(1);
        assertEquals("English", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals("Pause, backup and diagnostics", screenTitle());
        assertEquals(rows, list().getCount());
        assertEquals(AppLanguage.EN, BaseSettings.HUSH_LANGUAGE.persistedValue());
        assertEquals("a paused HushPinterest ignored its own language", AppLanguage.EN, BaseSettings.HUSH_LANGUAGE.get());
        assertEquals("the phone's configuration changed", 0, before.diff(activity.getResources().getConfiguration()));
        assertSame(activity, controller.get());
        assertTrue("Pause was changed by the language", BaseSettings.PAUSED.savedValue());

        recreate();
        assertEquals("English", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        pickLanguage(0);
        assertEquals("Same as Pinterest", summaryOf(HushPinterestPreferenceFragment.LANGUAGE));
        assertEquals(AppLanguage.DEFAULT, BaseSettings.HUSH_LANGUAGE.persistedValue());
        app.hushpinterest.extension.shared.Utils.awaitBackgroundTasksForTests();
    }

    /**
     * English picked on a phone that reads right to left lays HushPinterest's screen and its dialogs
     * out left to right, with the way back pointing left. Pinterest's own window keeps its direction,
     * and following Pinterest again mirrors the screen back.
     */
    @Test @Config(qualifiers = "ar-rXB-ldrtl-w390dp-h844dp-night-xhdpi")
    public void englishPickedOnARightToLeftPhoneLaysTheScreenOutLeftToRight() throws Exception {
        page.navigation.navigate("Pause, backup and diagnostics");
        layout(dialog.getView());
        assertEquals("the control: Pinterest's direction before the choice", View.LAYOUT_DIRECTION_RTL,
                SettingsL10nTest.backOf(dialog).getDrawable().getLayoutDirection());

        pickLanguage(1);
        layout(dialog.getView());
        assertEquals("Pause HushPinterest", titleOf(BaseSettings.PAUSED.key));
        assertEquals(View.LAYOUT_DIRECTION_LTR, dialog.getView().getLayoutDirection());
        assertEquals(View.LAYOUT_DIRECTION_LTR, list().getLayoutDirection());
        assertEquals(View.LAYOUT_DIRECTION_LTR, SettingsL10nTest.backOf(dialog).getDrawable().getLayoutDirection());
        tap(HushPinterestPreferenceFragment.LANGUAGE);
        AlertDialog choices = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        ShadowLooper.idleMainLooper();
        assertEquals(View.LAYOUT_DIRECTION_LTR, choices.getListView().getLayoutDirection());
        assertEquals("Cancel's strip still reads right to left", View.LAYOUT_DIRECTION_LTR,
                ((View) choices.getButton(AlertDialog.BUTTON_NEGATIVE).getParent()).getLayoutDirection());
        assertEquals("Android's own window direction was changed", View.LAYOUT_DIRECTION_RTL,
                choices.getWindow().getDecorView().getLayoutDirection());
        choices.dismiss();
        assertEquals("Pinterest's direction changed", View.LAYOUT_DIRECTION_RTL,
                controller.get().getResources().getConfiguration().getLayoutDirection());

        pickLanguage(0);
        layout(dialog.getView());
        assertEquals(View.LAYOUT_DIRECTION_RTL, SettingsL10nTest.backOf(dialog).getDrawable().getLayoutDirection());
        assertEquals(View.LAYOUT_DIRECTION_RTL, list().getLayoutDirection());
        app.hushpinterest.extension.shared.Utils.awaitBackgroundTasksForTests();
    }

    /** The other way round: Arabic picked while Pinterest reads left to right mirrors the screen and its dialogs. */
    @Test @Config(qualifiers = "en-rUS-ldltr-w390dp-h844dp-night-xhdpi")
    public void arabicPickedOnALeftToRightPhoneLaysTheScreenOutRightToLeft() throws Exception {
        page.navigation.navigate("Pause, backup and diagnostics");
        layout(dialog.getView());
        assertEquals("the control: Pinterest's direction before the choice", View.LAYOUT_DIRECTION_LTR,
                SettingsL10nTest.backOf(dialog).getDrawable().getLayoutDirection());

        pickLanguage(1 + app.hushpinterest.extension.shared.L10n.languages().indexOf(AppLanguage.AR));
        layout(dialog.getView());
        String title = titleOf(BaseSettings.PAUSED.key);
        assertEquals(SettingsL10nTest.TranslationsForTests.of("ar").get("Pause HushPinterest"), title);
        assertEquals("the Arabic title reads left to right", Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC,
                Character.getDirectionality(title.codePointAt(0)));
        assertEquals(View.LAYOUT_DIRECTION_RTL, dialog.getView().getLayoutDirection());
        assertEquals(View.LAYOUT_DIRECTION_RTL, list().getLayoutDirection());
        View row = list().getChildAt(position(BaseSettings.PAUSED.key) - list().getFirstVisiblePosition());
        View control = row.findViewById(android.R.id.widget_frame);
        assertTrue("the switch isn't on the left", control.getWidth() > 0
                && offsetIn(control, row).right < offsetIn(row.findViewById(android.R.id.title), row).right);
        assertEquals(View.LAYOUT_DIRECTION_RTL, SettingsL10nTest.backOf(dialog).getDrawable().getLayoutDirection());
        assertTrue("the way back isn't on the right", SettingsL10nTest.backOf(dialog).getLeft()
                > ((View) SettingsL10nTest.backOf(dialog).getParent()).getWidth() / 2);
        tap(HushPinterestPreferenceFragment.LANGUAGE);
        AlertDialog choices = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        ShadowLooper.idleMainLooper();
        assertEquals(View.LAYOUT_DIRECTION_RTL, choices.getListView().getLayoutDirection());
        assertEquals("Cancel's strip still reads left to right", View.LAYOUT_DIRECTION_RTL,
                ((View) choices.getButton(AlertDialog.BUTTON_NEGATIVE).getParent()).getLayoutDirection());
        choices.dismiss();
        assertEquals("Pinterest's direction changed", View.LAYOUT_DIRECTION_LTR,
                controller.get().getResources().getConfiguration().getLayoutDirection());

        pickLanguage(0);
        layout(dialog.getView());
        assertEquals(View.LAYOUT_DIRECTION_LTR, SettingsL10nTest.backOf(dialog).getDrawable().getLayoutDirection());
        assertEquals(View.LAYOUT_DIRECTION_LTR, list().getLayoutDirection());
        app.hushpinterest.extension.shared.Utils.awaitBackgroundTasksForTests();
    }

    /**
     * Pinterest's own style for lists is fixed to left to right, and the page's list is built with
     * it, so an Arabic page kept its icons on the left and its switches on the right.
     */
    @Test public void pinterestsListStyleDoesNotDecideWhichWayTheRowsRead() {
        android.widget.ListView styled = new android.widget.ListView(controller.get());
        styled.setId(android.R.id.list);
        styled.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        android.widget.FrameLayout parent = new android.widget.FrameLayout(controller.get());
        parent.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        parent.addView(styled);
        controller.get().setContentView(parent);
        assertEquals("the control: the style's own direction", View.LAYOUT_DIRECTION_LTR, styled.getLayoutDirection());

        page.onViewCreated(parent, null);
        layout(parent);
        assertEquals(View.LAYOUT_DIRECTION_RTL, styled.getLayoutDirection());
    }

    /** Taps the language row, then the choice at [which] in its list. The page is a new one afterwards. */
    private void pickLanguage(int which) {
        tap(HushPinterestPreferenceFragment.LANGUAGE);
        AlertDialog choices = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        ListView options = choices.getListView();
        assertEquals("the choice in force isn't the marked one", 1 + app.hushpinterest.extension.shared.L10n.languages()
                .indexOf(BaseSettings.HUSH_LANGUAGE.savedValue()), options.getCheckedItemPosition());
        assertTrue(options.performItemClick(options.getAdapter().getView(which, null, options), which,
                options.getAdapter().getItemId(which)));
        ShadowLooper.idleMainLooper();
        assertFalse("the list of languages stayed open", choices.isShowing());
        HushPinterestPreferenceFragment drawn = page(dialog);
        assertNotSame("the page wasn't drawn again", page, drawn);
        page = drawn;
    }

    /** The name the bar shows: HushPinterest's beside its logo, a category's, or the search's title. */
    private String screenTitle() {
        return String.valueOf(((TextView) dialog.barName()).getText());
    }

    /** The title of a row in view, or of one on another page. Some rows only the navigation holds. */
    private String titleOf(String key) {
        int at = position(key);
        Preference row = at < 0 ? page.findPreference(key) : (Preference) list().getItemAtPosition(at);
        return String.valueOf(row.getTitle());
    }

    private String summaryOf(String key) {
        return String.valueOf(page.findPreference(key).getSummary());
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
        try (FileOutputStream out = new FileOutputStream(new File("build/reports/settings-design", name + ".png"))) {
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
        Bitmap image = Bitmap.createBitmap(780, height, Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(image));
        try (FileOutputStream out = new FileOutputStream(new File(folder, name + ".png"))) {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        image.recycle();
    }

    private static void layout(View root) {
        layout(root, 1688);
    }

    private static void layout(View root, int height) {
        layout(root, 780, height);
    }

    private static void layout(View root, int width, int height) {
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
        ShadowLooper.idleMainLooper();
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
    }

    private void recreate() {
        controller.recreate();
        ShadowLooper.idleMainLooper();
        dialog = (SettingsDialog) controller.get().getFragmentManager().findFragmentByTag("hushpinterest_settings");
        assertNotNull(dialog);
        page = page(dialog);
    }

    private static HushPinterestPreferenceFragment page(SettingsDialog dialog) {
        return (HushPinterestPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
    }

    private ListView list() { return dialog.getView().findViewById(android.R.id.list); }

    private boolean contains(String key) {
        return position(key) >= 0;
    }

    /** Where [view] is in [row], one of its parents. */
    private static android.graphics.Rect offsetIn(View view, View row) {
        android.graphics.Rect bounds = new android.graphics.Rect(0, 0, view.getWidth(), view.getHeight());
        ((android.view.ViewGroup) row).offsetDescendantRectToMyCoords(view, bounds);
        return bounds;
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

    /**
     * Every saved value is what [before] says. A setting whose class first loaded since then, as
     * the download folder's does when its page opens, has nothing to compare with, so it has to be
     * at its default.
     */
    private static void assertNothingChanged(Map<String, Object> before) {
        Map<String, Object> expected = new TreeMap<>(before);
        for (Setting<?> setting : Setting.allLoadedSettings()) expected.putIfAbsent(setting.key, setting.defaultValue);
        assertEquals(expected, savedValues());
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
}
