/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * The cases follow HushThreads' SettingsNavigationTest for the settings look it took from HushGram
 * (https://github.com/SysAdminDoc/HushGram, GPL-3.0): the header, About your account with Got it,
 * the chips under a page's search, Reset to defaults with Undo, and If your account gets suspended.
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.Intent;
import android.preference.Preference;
import android.preference.SwitchPreference;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;
import java.util.Map;
import java.util.TreeMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.shared.ui.ShimmerTitle;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class SettingsPagesTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    /**
     * The main page with nothing paused or waiting: five group names over thirteen categories and
     * Changed switches, then Report a problem, the list and grid views, Export and Import, If your
     * account gets suspended and Support HushTelegram.
     */
    private static final int HOME_ROWS = 26;

    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushTelegramPreferenceFragment page;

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
        SettingsNavigation.RISK_NOTICE_DISMISSED.resetToDefault();
        Settings.HIDE_ADS.resetToDefault();
        BaseSettings.DEBUG.resetToDefault();
        AbstractPreferenceFragment.restartPending.clear();
        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(false);
        PauseForTests.resume();
    }

    /**
     * The main page's bar holds the app's logo and name beside Back, in the title colour with no
     * gradient, and a category page's bar names that page with no logo. No header row or version
     * line sits under the bar.
     */
    @Test public void theBarNamesTheAppOnTheMainPageAndTheCategoryOnItsPage() {
        TextView name = dialog.getView().findViewWithTag(SettingsDialog.PAGE_TITLE);
        assertEquals("HushTelegram", name.getText().toString());
        assertEquals(ScreenColors.DEFAULT.title, name.getCurrentTextColor());
        assertFalse("the bar's name still wears a gradient", ShimmerTitle.wears(name));
        ImageView logo = dialog.getView().findViewWithTag(SettingsHeader.ICON);
        assertNotNull("no logo", logo.getDrawable());
        assertEquals(View.VISIBLE, logo.getVisibility());
        assertSame("the logo isn't in the bar", name.getParent(), logo.getParent());
        assertFalse("a version line still shows", allText(dialog.getView()).contains("Version "));
        page.navigation.navigate("Privacy");
        assertEquals("Privacy", name.getText().toString());
        assertEquals("the logo showed on a category page", View.GONE, logo.getVisibility());
        page.navigation.navigate("");
        assertEquals("HushTelegram", name.getText().toString());
        assertEquals(View.VISIBLE, logo.getVisibility());
    }

    /**
     * About your account sits under the bar on the main page only, says in one line what the red !
     * means, with no claim about bans, and its Got it takes it away for good.
     */
    @Test public void theRiskNoticeStaysOnTheMainPageUntilGotIt() {
        View notice = dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE);
        assertNotNull("no About your account notice", notice);
        assertEquals(View.VISIBLE, notice.getVisibility());
        assertTrue(allText(notice).contains("About your account"));
        assertTrue(allText(notice).contains("Telegram can see the switches with a red !"));
        assertFalse("the card still talks about bans", allText(notice).contains("banned"));
        page.navigation.navigate("Privacy");
        assertEquals("the notice showed on a category page", View.GONE, notice.getVisibility());
        page.navigation.navigate("");
        assertEquals(View.VISIBLE, notice.getVisibility());

        TextView gotIt = dialog.getView().findViewWithTag(SettingsDialog.RISK_GOT_IT);
        assertEquals("Got it", gotIt.getText().toString());
        assertEquals(android.widget.Button.class.getName(), String.valueOf(gotIt.createAccessibilityNodeInfo().getClassName()));
        assertTrue(gotIt.performClick());
        assertEquals(View.GONE, notice.getVisibility());
        assertTrue(SettingsNavigation.RISK_NOTICE_DISMISSED.get());
        assertEquals("Got it changed the list", HOME_ROWS, list().getCount());
        recreate();
        assertEquals(View.GONE, dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE).getVisibility());
        page.navigation.navigate("Links");
        page.navigation.navigate("");
        assertEquals(View.GONE, dialog.getView().findViewWithTag(SettingsDialog.RISK_NOTICE).getVisibility());
    }

    /**
     * If your account gets suspended opens where it is: four steps and a link to Telegram's help
     * page, which a tap opens in a browser. A screen reader hears whether it's open, and can open
     * or fold it.
     */
    @Test public void ifYourAccountGetsSuspendedOpensInPlace() {
        Map<String, Object> before = savedValues();
        assertEquals(HOME_ROWS, list().getCount());
        Preference suspended = (Preference) list().getItemAtPosition(position(SettingsNavigation.SUSPENDED));
        assertEquals("What to do and how to appeal", String.valueOf(suspended.getSummary()));
        assertFalse(contains(SettingsNavigation.SUSPENDED_HELP));
        tap(SettingsNavigation.SUSPENDED);
        assertTrue(page.navigation.suspendedOpen());
        assertEquals("", page.navigation.route());
        assertEquals(HOME_ROWS + 5, list().getCount());
        int at = position(SettingsNavigation.SUSPENDED);
        assertTrue(String.valueOf(((Preference) list().getItemAtPosition(at + 1)).getSummary()).contains("@SpamBot"));
        assertEquals("When you're back in, you can turn off the switches marked with a red ! to play it safe.",
                String.valueOf(((Preference) list().getItemAtPosition(at + 4)).getSummary()));
        assertEquals(at + 5, position(SettingsNavigation.SUSPENDED_HELP));
        assertFalse("a step takes a tap", list().getAdapter().isEnabled(at + 1));
        assertEquals("Support HushTelegram stays last", HushTelegramPreferenceFragment.SUPPORT,
                ((Preference) list().getItemAtPosition(list().getCount() - 1)).getKey());

        tap(SettingsNavigation.SUSPENDED_HELP);
        Intent started = org.robolectric.Shadows.shadowOf(controller.get().getApplication()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertEquals("https://telegram.org/faq_spam", started.getDataString());
        assertTrue(started.hasCategory(Intent.CATEGORY_BROWSABLE));
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication()).checkActivities(true);
        tap(SettingsNavigation.SUSPENDED_HELP);
        assertEquals("Can't open the link. Go to " + L10n.isolate("telegram.org/faq_spam") + ".",
                ShadowToast.getTextOfLatestToast());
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
        assertNotNull("the help link wears no chevron",
                visibleRow(SettingsNavigation.SUSPENDED_HELP).findViewWithTag(ScreenColors.CHEVRON));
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
     * At the top of a category page, a tab per category goes straight to another one, the open one
     * underlined. The main page and search results have none, and a link to a setting opens the
     * page it's on.
     */
    @Test public void theChipsAndSettingLinksGoStraightToAnotherPage() {
        Map<String, Object> before = savedValues();
        View strip = dialog.getView().findViewWithTag(CategoryStrip.TAG);
        assertNotNull("no chip strip", strip);
        assertEquals(View.GONE, strip.getVisibility());
        page.navigation.navigate("Privacy");
        assertEquals(View.VISIBLE, strip.getVisibility());
        assertEquals("Privacy", ((CategoryStrip) strip).shown());
        int chips = 0;
        for (Preference section : page.sections()) {
            String id = String.valueOf(section.getTitle());
            if ("Settings backup".equals(id)) continue;
            chips++;
            assertNotNull("no chip for " + id, strip.findViewWithTag(CategoryStrip.CHIP + id));
        }
        assertEquals(13, chips);
        assertTrue(strip.findViewWithTag(CategoryStrip.CHIP + "Links").performClick());
        ShadowLooper.idleMainLooper();
        assertEquals("Links", page.navigation.route());
        assertEquals("Links", ((CategoryStrip) strip).shown());
        assertEquals(SettingsNavigation.PAGE_PREFIX + "Links", ((Preference) list().getItemAtPosition(0)).getKey());
        assertFalse(contains(Settings.HIDE_ADS.key));

        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals("chips over search results", View.GONE, strip.getVisibility());
        assertTrue(page.navigation.back());
        assertEquals(View.VISIBLE, strip.getVisibility());

        assertTrue(page.navigation.open(page.findPreference(Settings.HIDE_ADS.key)));
        assertEquals("Ads", page.navigation.route());
        assertEquals("Ads", ((CategoryStrip) strip).shown());
        // Back goes to the main page, not through the pages opened on the way.
        assertTrue(page.navigation.back());
        assertEquals("", page.navigation.route());
        assertEquals(View.GONE, strip.getVisibility());
        assertFalse(page.navigation.back());
        assertEquals(before, savedValues());
    }

    /**
     * A link at the foot of the categories opens its page at its top, name first, with the main
     * page's header out of the way. Back comes back to the link where the main page was.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aLinkLowOnTheMainPageOpensItsPageAtTheTop() {
        HeaderColumn column = (HeaderColumn) ((ViewGroup) dialog.getView()).getChildAt(0);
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
        assertEquals(0, column.getScrollY());
        assertTrue("the page starts with a header row", list().getChildAt(0).getHeight()
                <= Math.round(PageHero.HEIGHT_DP * list().getResources().getDisplayMetrics().density));
        TextView name = dialog.getView().findViewWithTag(SettingsDialog.PAGE_TITLE);
        assertEquals("About", name.getText().toString());
        assertEquals(View.VISIBLE, name.getVisibility());
        assertTrue(name.isAccessibilityHeading());

        assertTrue(page.navigation.back());
        layout(dialog.getView());
        assertEquals(was, list().getFirstVisiblePosition());
    }

    /**
     * The bar's search button on a page scrolled down its rows opens the whole field under the bar,
     * and the rows stay where they were. The device pass found the field's top edge about 13 px under
     * the bar's line on Look and feel: the list's next layout pass, which moves nothing, took the
     * newly opened top up again, and the focused field then pulled back only its own text area.
     */
    @Test public void searchOpensWholeUnderTheBarOnAScrolledPage() {
        HeaderColumn column = (HeaderColumn) ((ViewGroup) dialog.getView()).getChildAt(0);
        page.navigation.navigate("Look and feel");
        layout(dialog.getView());
        list().setSelection(3);
        layout(dialog.getView());
        int first = list().getFirstVisiblePosition();
        assertTrue("the page didn't scroll", first > 0);
        dialog.openSearch();
        layout(dialog.getView());
        // The keyboard comes up and the window shrinks, so the list is measured and laid out again.
        View root = dialog.getView();
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 780, 1000);
            ShadowLooper.idleMainLooper();
        }
        View box = dialog.getView().findViewWithTag(SettingsDialog.SEARCH_BOX);
        assertEquals(View.VISIBLE, box.getVisibility());
        assertTrue("the field lost its focus", findSearch(dialog.getView()).isFocused());
        assertTrue("the field's top runs " + (column.pinnedBottom() - (box.getTop() - column.getScrollY()))
                        + " px under the bar", box.getTop() - column.getScrollY() >= column.pinnedBottom());
        assertEquals("the rows moved", first, list().getFirstVisiblePosition());
    }

    /**
     * Reset to defaults puts the page's switches back the way they started, through their rows,
     * and Undo under the page brings back what they were. A page already at its defaults says so,
     * the tool pages have no Reset, and Pause and Debug logging are never reset.
     */
    @Test public void resetToDefaultsPutsThePageBackWithUndo() {
        page.navigation.navigate("Ads");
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

        assertFalse(HushTelegramPreferenceFragment.resettable(page.findPreference(BaseSettings.PAUSED.key)));
        assertFalse(HushTelegramPreferenceFragment.resettable(page.findPreference(BaseSettings.DEBUG.key)));
        assertTrue(HushTelegramPreferenceFragment.resettable(page.findPreference(Settings.HIDE_ADS.key)));
        for (String tools : new String[]{"Pause", "Diagnostics", "About"}) {
            page.navigation.navigate(tools);
            assertFalse(tools + " has Reset to defaults", contains(SettingsNavigation.RESET));
        }
    }

    /**
     * A page's choices go back with its switches: the row says so at once, and Undo brings the
     * choice back. A page where only a choice was changed isn't at its defaults.
     */
    @Test public void resetToDefaultsTakesThePagesChoicesWithIt() throws Exception {
        Settings.VIDEO_SEEK_SECONDS.save(5);
        try {
            recreate();
            openPageWith(HushTelegramPreferenceFragment.VIDEO_SEEK_ROW);
            Preference seek = page.findPreference(HushTelegramPreferenceFragment.VIDEO_SEEK_ROW);
            assertEquals(HushTelegramPreferenceFragment.videoSeekSummary(5), String.valueOf(seek.getSummary()));
            ShadowToast.reset();
            tap(SettingsNavigation.RESET);
            settle();
            assertEquals("Reset left Double tap skips at 5 seconds", 10, (int) Settings.VIDEO_SEEK_SECONDS.savedValue());
            assertEquals(HushTelegramPreferenceFragment.videoSeekSummary(10), String.valueOf(seek.getSummary()));
            assertNull(ShadowToast.getTextOfLatestToast());
            assertTrue(dialog.undoShown());
            assertTrue(dialog.getView().findViewWithTag(SettingsDialog.UNDO_ACTION).performClick());
            settle();
            assertEquals("Undo didn't bring 5 seconds back", 5, (int) Settings.VIDEO_SEEK_SECONDS.savedValue());
            assertEquals(HushTelegramPreferenceFragment.videoSeekSummary(5), String.valueOf(seek.getSummary()));
            assertEquals("Settings restored.", ShadowToast.getTextOfLatestToast());

            tap(SettingsNavigation.RESET);
            settle();
            ShadowToast.reset();
            tap(SettingsNavigation.RESET);
            assertEquals("This page is already at its defaults.", ShadowToast.getTextOfLatestToast());
        } finally {
            Settings.VIDEO_SEEK_SECONDS.resetToDefault();
        }
    }

    /**
     * Every choice Reset reaches is a row on a page that offers it, and goes back to its default
     * with that page. What was typed, a picture picked for the banner and what the duress passcode
     * does stay as they were.
     */
    @Test public void resetToDefaultsReachesEveryChoiceAndLeavesTheRest() throws Exception {
        Map<Setting<?>, Runnable> picks = SettingsPicks.all();
        Map<String, Setting<?>> choices = HushTelegramPreferenceFragment.resettableChoices();
        assertEquals("a choice has no pick to try", new java.util.HashSet<>(choices.values()), picks.keySet());
        try {
            for (Map.Entry<Setting<?>, Runnable> pick : picks.entrySet()) {
                pick.getValue().run();
                assertNotEquals(pick.getKey().key + " kept its default", pick.getKey().defaultValue, pick.getKey().savedValue());
            }
            Settings.STORAGE_FOLDER_NAME.save("Mine");
            Settings.DURESS_ACTION.save("wipe");
            recreate();
            for (Map.Entry<String, Setting<?>> choice : choices.entrySet()) {
                // The picture behind the lists takes Android 13, so this phone has no row for it.
                if (HushTelegramPreferenceFragment.LIST_BACKGROUND_ROW.equals(choice.getKey())
                        && !app.hushtelegram.extension.telegram.misc.ListBackground.supported()) continue;
                openPageWith(choice.getKey());
                assertTrue(choice.getKey() + " is on a page with no Reset", contains(SettingsNavigation.RESET));
                tap(SettingsNavigation.RESET);
                settle();
                assertEquals(choice.getKey() + " stayed", choice.getValue().defaultValue, choice.getValue().savedValue());
            }
            // Telegram reads its folders once at its start, so this one waits for a restart like a tap on it does.
            assertTrue("no restart asked for", AbstractPreferenceFragment.restartPending.contains(Settings.STORAGE_KINDS_LEFT_OUT.key));
            assertEquals("Reset took a typed name", "Mine", Settings.STORAGE_FOLDER_NAME.savedValue());
            assertEquals("Reset changed what the duress passcode does", "wipe", Settings.DURESS_ACTION.savedValue());

            Settings.CHAT_LIST_BANNER.save(app.hushtelegram.extension.telegram.misc.ChatListBanner.PICTURE);
            Settings.CHAT_LIST_BANNER_OPACITY.save(60);
            openPageWith(HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW);
            tap(SettingsNavigation.RESET);
            settle();
            assertEquals("Reset took a picked picture", app.hushtelegram.extension.telegram.misc.ChatListBanner.PICTURE,
                    Settings.CHAT_LIST_BANNER.savedValue());
            assertEquals(100, (int) Settings.CHAT_LIST_BANNER_OPACITY.savedValue());
        } finally {
            for (Setting<?> choice : picks.keySet()) choice.resetToDefault();
            Settings.STORAGE_FOLDER_NAME.resetToDefault();
            Settings.DURESS_ACTION.resetToDefault();
        }
    }

    /** While a settings file is being read in, Reset waits: the import saves on another thread and either could win. */
    @Test public void resetToDefaultsWaitsForAnImport() throws Exception {
        Settings.VIDEO_SEEK_SECONDS.save(5);
        try {
            recreate();
            openPageWith(HushTelegramPreferenceFragment.VIDEO_SEEK_ROW);
            AbstractPreferenceFragment.settingImportInProgress = true;
            tap(SettingsNavigation.RESET);
            settle();
            assertEquals("Wait for the settings import to finish, then save again.", ShadowToast.getTextOfLatestToast());
            assertEquals(5, (int) Settings.VIDEO_SEEK_SECONDS.savedValue());
            assertFalse(dialog.undoShown());
        } finally {
            AbstractPreferenceFragment.settingImportInProgress = false;
            Settings.VIDEO_SEEK_SECONDS.resetToDefault();
        }
    }

    /**
     * With the passcode switches on, Reset leaves Hide picked chats and Hide accounts on: turning
     * either off takes the passcode, which Reset doesn't ask for. Without them both go back.
     */
    @Test public void resetToDefaultsIsNoWayRoundThePasscode() throws Exception {
        app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.use("2468");
        try {
            Settings.HIDDEN_CHATS.save(true);
            Settings.HIDDEN_CHATS_PASSCODE.save(true);
            Settings.HIDE_ACCOUNTS.save(true);
            Settings.HIDDEN_ACCOUNTS_LOCK.save(true);
            recreate();
            for (BooleanSetting hide : new BooleanSetting[]{Settings.HIDDEN_CHATS, Settings.HIDE_ACCOUNTS}) {
                openPageWith(hide.key);
                tap(SettingsNavigation.RESET);
                settle();
                assertTrue("Reset turned off " + hide.key + " without the passcode", hide.savedValue());
            }
            assertTrue(Settings.HIDDEN_CHATS_PASSCODE.savedValue());
            assertTrue(Settings.HIDDEN_ACCOUNTS_LOCK.savedValue());

            Settings.HIDDEN_CHATS_PASSCODE.save(false);
            Settings.HIDDEN_ACCOUNTS_LOCK.save(false);
            recreate();
            for (BooleanSetting hide : new BooleanSetting[]{Settings.HIDDEN_CHATS, Settings.HIDE_ACCOUNTS}) {
                openPageWith(hide.key);
                tap(SettingsNavigation.RESET);
                settle();
                assertFalse(hide.key + " stayed on with no passcode in the way", hide.savedValue());
            }
        } finally {
            app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.restore();
            Settings.HIDDEN_CHATS.resetToDefault();
            Settings.HIDDEN_CHATS_PASSCODE.resetToDefault();
            Settings.HIDE_ACCOUNTS.resetToDefault();
            Settings.HIDDEN_ACCOUNTS_LOCK.resetToDefault();
        }
    }

    /**
     * Reset and Undo do what a tap on the switch does, not only save it: powered-off accounts come
     * back to Telegram the moment the switch goes off. A change the row turns down is left alone.
     */
    @Test public void resetToDefaultsDoesWhatATapOnEachSwitchDoes() throws Exception {
        Settings.POWER_OFF_ACCOUNTS.save(true);
        try {
            recreate();
            openPageWith(Settings.POWER_OFF_ACCOUNTS.key);
            SwitchPreference row = (SwitchPreference) page.findPreference(Settings.POWER_OFF_ACCOUNTS.key);
            Preference.OnPreferenceChangeListener own = row.getOnPreferenceChangeListener();
            assertNotNull(own);
            java.util.List<Object> told = new java.util.ArrayList<>();
            row.setOnPreferenceChangeListener((changed, value) -> {
                told.add(value);
                return own.onPreferenceChange(changed, value);
            });
            tap(SettingsNavigation.RESET);
            settle();
            assertFalse(Settings.POWER_OFF_ACCOUNTS.savedValue());
            assertEquals("Reset only saved the switch", java.util.Arrays.asList((Object) false), told);
            assertTrue(dialog.getView().findViewWithTag(SettingsDialog.UNDO_ACTION).performClick());
            settle();
            assertTrue(Settings.POWER_OFF_ACCOUNTS.savedValue());
            assertEquals("Undo only saved the switch", java.util.Arrays.asList((Object) false, true), told);

            row.setOnPreferenceChangeListener((changed, value) -> false);
            tap(SettingsNavigation.RESET);
            settle();
            assertTrue("Reset went past a row that turned the change down", Settings.POWER_OFF_ACCOUNTS.savedValue());
        } finally {
            Settings.POWER_OFF_ACCOUNTS.resetToDefault();
        }
    }

    /** Opens the switch page that shows the row for [key]. */
    private void openPageWith(String key) {
        for (PatchFamily.Page switches : PatchFamily.Page.values()) {
            page.navigation.navigate(switches.title);
            if (contains(key)) return;
        }
        fail("no page shows " + key);
    }

    /** Lets a choice's save finish: its write on the worker, then its answer on the main thread. */
    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
    }

    private static String allText(View view) {
        StringBuilder text = new StringBuilder();
        if (view instanceof TextView) text.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) text.append(allText(group.getChildAt(i)));
        }
        return text.toString();
    }

    private static void layout(View root) {
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1688, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, 1688);
        ShadowLooper.idleMainLooper();
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1688, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, 1688);
    }

    private void recreate() {
        controller.recreate();
        ShadowLooper.idleMainLooper();
        dialog = (SettingsDialog) controller.get().getFragmentManager().findFragmentByTag("hushtelegram_settings");
        assertNotNull(dialog);
        page = page(dialog);
    }

    private View visibleRow(String key) {
        int at = position(key);
        assertTrue("no row " + key, at >= 0);
        View row = list().getChildAt(at - list().getFirstVisiblePosition());
        assertNotNull(key + " isn't on screen", row);
        return row;
    }

    private static HushTelegramPreferenceFragment page(SettingsDialog dialog) {
        return (HushTelegramPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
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

    private void tap(String key) {
        int at = position(key);
        assertTrue("No visible row " + key, at >= 0);
        View row = list().getAdapter().getView(at, null, list());
        assertTrue(list().performItemClick(row, at, list().getAdapter().getItemId(at)));
        ShadowLooper.idleMainLooper();
    }

    private static EditText findSearch(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = findSearch(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Map<String, Object> savedValues() {
        Map<String, Object> values = new TreeMap<>();
        for (Setting<?> setting : Setting.allLoadedSettings()) values.put(setting.key, setting.savedValue());
        return values;
    }
}
