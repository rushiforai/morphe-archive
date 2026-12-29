package app.morphe.extension.pinedrama.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.preference.TwoStatePreference;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.ReplacementSpan;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.preference.PineDramaPreferenceFragment;
import app.morphe.extension.pinedrama.settings.preference.RestartPendingPreference;
import app.morphe.extension.pinedrama.settings.preference.SectionHeadingPreference;
import app.morphe.extension.pinedrama.settings.preference.SettingsActionBanner;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;

/**
 * The settings screen in the look every Hush package shares (HushGram's SettingsDialog, by way of
 * Hushfeed's SettingsRedesignTest): the grouped main page with its risk notice and tools,
 * categories that open as pages of their own with chips and Reset to defaults, the red mark on
 * what TikTok can see, and the green restart button. Everything is found by key and shown text,
 * the way a reader finds it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "w480dp-h960dp-night-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class SettingsRedesignTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private static final String RISK_NOTICE = "hushpine_risk_notice";
    private static final String RISK_AGAIN = "hushpine_risk_notice_again";
    private static final String RISK_LINE = "TikTok can see this.";
    private static final String BAN_LINE = "TikTok can see this. Using it might get your account banned.";
    /** The ban line as a row says it: led by the "!" the red mark is drawn over. */
    private static final String MARKED = "! " + BAN_LINE;
    private static final String RISK_TITLE = "About your PineDrama account";
    private final Map<Field, Boolean> statuses = new LinkedHashMap<>();

    public static class ThemeActivity extends Activity {
        @Override public void onCreate(Bundle state) {
            setTheme(android.R.style.Theme_Material_NoActionBar);
            super.onCreate(state);
            // Where the settings screen's Undo bar goes, as PineDramaActivityHook marks it.
            findViewById(android.R.id.content).setTag(SettingsActionBanner.CONTENT_ROOT_TAG);
        }
    }

    @Before public void installEveryPatch() throws Exception {
        for (Field field : SettingsStatus.class.getDeclaredFields()) {
            if (field.getType() == boolean.class && Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                statuses.put(field, field.getBoolean(null));
                field.setBoolean(null, true);
            }
        }
    }

    @After public void restoreStatuses() throws Exception {
        for (var entry : statuses.entrySet()) entry.getKey().setBoolean(null, entry.getValue());
        Settings.RISK_NOTICE_DISMISSED.resetToDefault();
        RestartPendingPreference.setRestarterForTests(null);
    }

    @Test public void theMainPageGroupsItsCategoriesAndEndsWithItsTools() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            PreferenceScreen screen = home.getPreferenceScreen();
            List<String> groups = new ArrayList<>();
            for (int index = 0; index < screen.getPreferenceCount(); index++) {
                Preference row = screen.getPreference(index);
                if (row instanceof SectionHeadingPreference) groups.add(String.valueOf(row.getTitle()));
            }
            assertEquals(Arrays.asList("Privacy", "Content", "Media and storage", "Look", "App"), groups);
            assertEquals("Pause and diagnostics",
                    String.valueOf(home.findPreference("section_diagnostics").getTitle()));
            ListView list = list(home);
            assertTrue("Privacy isn't the first category",
                    positionOf(list, "section_privacy") < positionOf(list, "section_feed_filter"));
            int report = positionOf(list, "action_report_problem");
            int export = positionOf(list, "action_export_settings");
            int restore = positionOf(list, "action_import_settings");
            int suspended = positionOf(list, "hushpine_suspended");
            int support = positionOf(list, "action_support_hushpine");
            assertTrue("Export settings isn't on the main page", export >= 0);
            assertEquals("Export settings", String.valueOf(home.findPreference("action_export_settings").getTitle()));
            assertEquals("Import settings", String.valueOf(home.findPreference("action_import_settings").getTitle()));
            assertTrue("the tools aren't in their order: report " + report + ", export " + export
                            + ", import " + restore + ", suspended " + suspended + ", support " + support,
                    report < export && export < restore && restore < suspended && suspended < support);
            assertEquals("Support is the last row", support, lastRow(list));
        }
    }

    @Test public void theRiskNoticeLeadsTheMainPageUntilGotIt() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            int notice = positionOf(list, RISK_NOTICE);
            assertTrue("the risk notice isn't on the main page", notice >= 0);
            assertTrue("the risk notice sits over the search", notice < positionOf(list, "action_search_settings"));
            View card = rendered(list, notice);
            assertNotNull(findText(card, RISK_TITLE));
            View gotIt = card.findViewWithTag("hushpine_risk_notice_got_it");
            assertNotNull("the notice has no Got it", gotIt);
            assertEquals("Got it", String.valueOf(((TextView) gotIt).getText()));
            assertTrue(gotIt.performClick());
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertNull("Got it left the notice up", home.findPreference(RISK_NOTICE));
            assertEquals(-1, positionOf(list, RISK_NOTICE));

            PineDramaPreferenceFragment again = attach(activity, null);
            assertNull("the notice came back after Got it", again.findPreference(RISK_NOTICE));
        }
    }

    /**
     * The notice claims only what reports show: the card says in one sentence what TikTok can see,
     * and the whole note in About says no PineDrama account bans have been reported.
     */
    @Test public void theNoticeSaysOnlyWhatReportsShow() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            String words = allText(rendered(list, positionOf(list, RISK_NOTICE)));
            assertTrue("the card doesn't say what TikTok can see: " + words,
                    words.contains("TikTok can see the switches with a red !"));
            assertClaimsNoBans("the card", words);

            Preference about = home.findPreference("hub_about");
            assertTrue(about.getOnPreferenceClickListener().onPreferenceClick(about));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Preference again = home.findPreference(RISK_AGAIN);
            assertTrue(again.getOnPreferenceClickListener().onPreferenceClick(again));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            android.app.AlertDialog shown = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("About's notice row showed nothing", shown);
            String note = String.valueOf(Shadows.shadowOf(shown).getMessage());
            assertTrue("the note names the company: " + note,
                    note.contains("TikTok, the company behind PineDrama"));
            assertTrue("the note says what reports show: " + note,
                    note.contains("we haven't seen any reports of PineDrama accounts being banned"));
            assertClaimsNoBans("the note", note);
            shown.dismiss();
        }
    }

    /** The kept ban-risk switches say they might get the account banned; nothing claims more. */
    private static void assertClaimsNoBans(String where, String words) {
        assertFalse(where + " claims bans no one has reported: " + words,
                words.contains("can suspend") || words.contains("could get banned")
                        || words.contains("spare account"));
    }

    /**
     * After Got it, About HushPine still has the notice: its last row shows the same words in a
     * dialog and turns nothing back on.
     */
    @Test public void aboutReadsTheNoticeAgainAfterGotIt() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            Settings.RISK_NOTICE_DISMISSED.save(true);
            PineDramaPreferenceFragment home = attach(activity, null);
            assertNull("the notice stays off the top", home.findPreference(RISK_NOTICE));
            Preference about = home.findPreference("hub_about");
            assertTrue(about.getOnPreferenceClickListener().onPreferenceClick(about));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Preference again = home.findPreference(RISK_AGAIN);
            assertNotNull("About has no row for the notice", again);
            assertSame("the row isn't in About", about, again.getParent());
            assertEquals(RISK_TITLE, String.valueOf(again.getTitle()));
            assertFalse(again.isPersistent());

            assertTrue(again.getOnPreferenceClickListener().onPreferenceClick(again));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            android.app.AlertDialog shown = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("a tap showed nothing", shown);
            assertTrue(shown.isShowing());
            assertEquals(RISK_TITLE, String.valueOf(Shadows.shadowOf(shown).getTitle()));
            String message = String.valueOf(Shadows.shadowOf(shown).getMessage());
            assertTrue("not the notice's words: " + message,
                    message.startsWith("TikTok, the company behind PineDrama, doesn't allow changed versions")
                            && message.endsWith("Leave those off if you'd rather play it safe."));
            assertTrue("reading it again turned the notice back on", Settings.RISK_NOTICE_DISMISSED.get());
            shown.dismiss();
        }
    }

    @Test public void whatTikTokCanSeeIsMarkedRedAndSaysSo() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "PRIVACY");
            ListView list = list(page);
            View marked = rendered(list, positionOf(list, Settings.STOP_WATCH_HISTORY.key));
            TextView summary = marked.findViewById(android.R.id.summary);
            assertNotNull(summary);
            assertEquals(View.VISIBLE, summary.getVisibility());
            assertTrue("Keep videos out of watch history doesn't say TikTok sees it: " + summary.getText(),
                    String.valueOf(summary.getText()).contains(RISK_LINE));
            // HushGram's 2026-12-28 rows: no icon at the start; the red ! leads the line itself.
            ImageView icon = marked.findViewById(android.R.id.icon);
            assertTrue("a page row kept a leading icon", icon == null || !icon.isShown());
            CharSequence line = summary.getText();
            int bang = String.valueOf(line).lastIndexOf("! " + RISK_LINE);
            assertTrue("the line doesn't start with the red !: " + line, bang >= 0);
            assertEquals("the ! isn't drawn as the mark", 1, ((android.text.Spanned) line)
                    .getSpans(bang, bang + 1, android.text.style.ReplacementSpan.class).length);

            View plain = rendered(list, positionOf(list, Settings.HIDE_VPN.key));
            TextView plainSummary = plain.findViewById(android.R.id.summary);
            assertFalse("Hide a VPN connection got the line TikTok-visible switches carry",
                    plainSummary != null && String.valueOf(plainSummary.getText()).contains(RISK_LINE));
        }
    }

    /**
     * The switches that might get the account banned (the owner's call, 2026-12-08) wear the red
     * "!" with a line that says so: on their page, in the list view and in search. A screen reader
     * hears the line after the row's own description, and a "?" opens the description with the
     * line under it. A switch TikTok only sees keeps its plain line.
     */
    @Test public void whatMightGetTheAccountBannedIsMarkedRedAndSaysSo() throws Exception {
        String[][] rows = {
                {"PRIVACY", Settings.DISABLE_ANALYTICS.key, "Stop analytics and tracking"},
                {"INTERFACE", Settings.HIDE_CAPTCHA_POPUPS.key, "Hide CAPTCHA popups"},
                {"INBOX", Settings.KEEP_UNSENT_MESSAGES.key, "Keep unsent messages"},
        };
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            int sheets = 0;
            for (String[] row : rows) {
                PineDramaPreferenceFragment page = attach(activity, row[0]);
                ListView list = list(page);
                Preference preference = page.findPreference(row[1]);
                assertNotNull(row[2] + " isn't on its page", preference);
                assertEquals(row[2], String.valueOf(preference.getTitle()));
                View shown = rendered(list, positionOf(list, row[1]));
                assertBanned(row[2] + " on its page", shown);

                TextView title = shown.findViewById(android.R.id.title);
                if (!badged(title)) continue;
                assertTrue(row[2] + "'s ? takes the tap", press(title, title.getWidth() - 2));
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                android.app.AlertDialog sheet = ShadowAlertDialog.getLatestAlertDialog();
                assertNotNull(row[2] + "'s ? opened nothing", sheet);
                String said = String.valueOf(Shadows.shadowOf(sheet).getMessage());
                // Keep unsent messages says how many it kept, so its description stays in the row
                // and the sheet has the line alone, under the picture.
                String description = String.valueOf(preference.getSummary());
                TextView line = shown.findViewById(android.R.id.summary);
                boolean inSight = line != null && String.valueOf(line.getText()).startsWith(description);
                assertEquals(row[2] + "'s description in the row",
                        row[1].equals(Settings.KEEP_UNSENT_MESSAGES.key), inSight);
                assertEquals(row[2] + "'s help sheet",
                        inSight ? MARKED : description + "\n" + MARKED, said);
                sheet.dismiss();
                ShadowAlertDialog.reset();
                sheets++;
            }
            assertTrue("no ban-marked row had a ? to open", sheets > 0);

            // A screen reader: the description stays in the row, and the line comes after it.
            AccessibilityManager accessibility =
                    (AccessibilityManager) activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
            Shadows.shadowOf(accessibility).setTouchExplorationEnabled(true);
            try {
                PineDramaPreferenceFragment page = attach(activity, "PRIVACY");
                ListView list = list(page);
                Preference preference = page.findPreference(Settings.DISABLE_ANALYTICS.key);
                TextView summary = rendered(list, positionOf(list, Settings.DISABLE_ANALYTICS.key))
                        .findViewById(android.R.id.summary);
                String heard = String.valueOf(summary.getText());
                assertEquals("what a screen reader hears", preference.getSummary() + "\n" + MARKED, heard);
            } finally {
                Shadows.shadowOf(accessibility).setTouchExplorationEnabled(false);
            }

            // The list view shows every page open, rows and marks as on their pages.
            Settings.SETTINGS_AS_LIST.save(true);
            try {
                ListView all = list(attach(activity, null));
                for (String[] row : rows) {
                    assertBanned(row[2] + " in the list view", rendered(all, positionOf(all, row[1])));
                }
            } finally {
                Settings.SETTINGS_AS_LIST.resetToDefault();
            }

            // Search: each one found by its name carries the line in its result.
            for (String[] row : rows) {
                PineDramaPreferenceFragment search = search(activity, row[2]);
                ListView results = list(search);
                int found = -1;
                for (int position = 0; position < results.getAdapter().getCount(); position++) {
                    Object item = results.getAdapter().getItem(position);
                    if (item instanceof Preference && row[2].equals(String.valueOf(((Preference) item).getTitle()))) {
                        found = position;
                    }
                }
                assertTrue(row[2] + " isn't in its own search", found >= 0);
                assertBanned(row[2] + " in search", rendered(results, found));
            }

            // A switch TikTok only sees doesn't claim more than that.
            PineDramaPreferenceFragment privacy = attach(activity, "PRIVACY");
            ListView list = list(privacy);
            TextView watch = rendered(list, positionOf(list, Settings.STOP_WATCH_HISTORY.key))
                    .findViewById(android.R.id.summary);
            assertTrue(String.valueOf(watch.getText()).contains(RISK_LINE));
            assertFalse("Keep videos out of Watch history says it might get the account banned",
                    String.valueOf(watch.getText()).contains("banned"));
        }
    }

    /** A row that wears the red "!" and the ban line, in red. */
    private static void assertBanned(String where, View row) {
        TextView summary = row.findViewById(android.R.id.summary);
        assertNotNull(where + ": no summary", summary);
        assertEquals(where + ": the line is hidden", View.VISIBLE, summary.getVisibility());
        CharSequence text = summary.getText();
        assertTrue(where + " doesn't say it might get the account banned: " + text,
                String.valueOf(text).endsWith(BAN_LINE));
        assertTrue(where + ": the line isn't red", text instanceof Spanned
                && ((Spanned) text).getSpans(text.length() - BAN_LINE.length(), text.length(),
                        ForegroundColorSpan.class).length > 0);
        int bang = text.length() - MARKED.length();
        assertTrue(where + ": the line isn't led by a red !: " + text,
                bang >= 0 && String.valueOf(text).startsWith(MARKED, bang));
        assertTrue(where + ": the ! isn't drawn as the red mark",
                ((Spanned) text).getSpans(bang, bang + 1, ReplacementSpan.class).length > 0);
        ImageView icon = row.findViewById(android.R.id.icon);
        Drawable lead = icon == null ? null : icon.getDrawable();
        assertFalse(where + ": the red ! still takes the row's icon",
                lead != null && "Bang".equals(lead.getClass().getSimpleName()));
    }

    private static boolean badged(TextView title) {
        if (title == null) return false;
        Drawable end = title.getCompoundDrawablesRelative()[2];
        return end != null && end.getClass().getSimpleName().matches("Mark|Beside");
    }

    private static boolean press(TextView title, float x) {
        long now = SystemClock.uptimeMillis();
        float y = title.getHeight() / 2f;
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 50, MotionEvent.ACTION_UP, x, y, 0);
        boolean taken = title.dispatchTouchEvent(down);
        title.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        return taken;
    }

    /** The search screen with [query] typed, the way SettingsSearchSummaryTest types one. */
    private static PineDramaPreferenceFragment search(Activity activity, String query) throws Exception {
        PineDramaPreferenceFragment fragment = new PineDramaPreferenceFragment();
        Bundle arguments = new Bundle();
        arguments.putBoolean("morphe_settings_search", true);
        fragment.setArguments(arguments);
        activity.getFragmentManager().beginTransaction().replace(android.R.id.content, fragment).commit();
        activity.getFragmentManager().executePendingTransactions();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Field input = PineDramaPreferenceFragment.class.getDeclaredField("searchInput");
        input.setAccessible(true);
        Object box = input.get(fragment);
        box.getClass().getMethod("setQuery", String.class).invoke(box, query);
        java.lang.reflect.Method update =
                PineDramaPreferenceFragment.class.getDeclaredMethod("updateSearchResults", String.class);
        update.setAccessible(true);
        update.invoke(fragment, query);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return fragment;
    }

    @Test public void aCategoryOpensAsAPageWithChipsAndBackReturnsToTheMainPage() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            assertNull("chips show on the main page", home.getView().findViewWithTag("hushpine_category_strip"));
            Preference playback = home.findPreference("section_playback");
            assertTrue(playback.getOnPreferenceClickListener().onPreferenceClick(playback));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSame("the page replaced the settings fragment", home,
                    activity.getFragmentManager().findFragmentById(android.R.id.content));
            assertTrue("Playback's rows aren't on its page", positionOf(list, Settings.AUTO_ADVANCE.key) >= 0);
            assertEquals("the other categories stayed under Playback's page", -1, positionOf(list, "section_downloads"));
            assertEquals(-1, positionOf(list, "action_report_problem"));
            assertEquals("the notice shows on a page", -1, positionOf(list, RISK_NOTICE));
            // The page is a filter over the whole list, so each row it draws has to be its own
            // and not the one at the same place on the main page.
            Preference autoAdvance = home.findPreference(Settings.AUTO_ADVANCE.key);
            TextView drawn = rendered(list, positionOf(list, Settings.AUTO_ADVANCE.key))
                    .findViewById(android.R.id.title);
            assertNotNull("Auto scroll's row has no title", drawn);
            assertEquals("the page drew another row in Auto scroll's place",
                    String.valueOf(autoAdvance.getTitle()), String.valueOf(drawn.getText()));

            View strip = home.getView().findViewWithTag("hushpine_category_strip");
            assertNotNull("an open page has no chips", strip);
            View downloads = strip.findViewWithTag("section_downloads");
            assertNotNull("there's no Downloads chip", downloads);
            assertTrue(strip.findViewWithTag("section_playback").isSelected());
            assertTrue(downloads.performClick());
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("the chip didn't open Downloads", positionOf(list, Settings.DOWNLOAD_VIDEO_QUALITY.key) >= 0);
            assertEquals("Playback's rows stayed on the Downloads page", -1, positionOf(list, Settings.AUTO_ADVANCE.key));

            ViewGroup toolbar = home.getView().findViewWithTag("hushpine_toolbar");
            assertTrue(toolbar.getChildAt(0).performClick());
            activity.getFragmentManager().executePendingTransactions();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse("Back on a page left settings", activity.isFinishing());
            assertTrue("Back didn't bring the categories back", positionOf(list, "section_playback") >= 0
                    && positionOf(list, "section_downloads") >= 0);
            assertEquals(-1, positionOf(list, Settings.DOWNLOAD_VIDEO_QUALITY.key));
            assertNull("chips stayed on the main page", home.getView().findViewWithTag("hushpine_category_strip"));
        }
    }

    @Test public void resetToDefaultsPutsThePageBackAndUndoRestoresIt() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            Settings.AUTO_ADVANCE.save(true);
            Settings.FIT_VIDEO_TO_SCREEN.save(!Settings.FIT_VIDEO_TO_SCREEN.defaultValue);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            Preference reset = page.findPreference("action_reset_page");
            assertNotNull("the page has no Reset to defaults", reset);
            assertEquals("Reset to defaults", String.valueOf(reset.getTitle()));
            ListView list = list(page);
            assertSame("Reset to defaults isn't the page's last row", reset, list.getAdapter().getItem(lastRow(list)));

            assertTrue(reset.getOnPreferenceClickListener().onPreferenceClick(reset));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(Settings.AUTO_ADVANCE.defaultValue, Settings.AUTO_ADVANCE.get());
            assertEquals(Settings.FIT_VIDEO_TO_SCREEN.defaultValue, Settings.FIT_VIDEO_TO_SCREEN.get());
            assertEquals(Settings.AUTO_ADVANCE.defaultValue,
                    ((TwoStatePreference) page.findPreference(Settings.AUTO_ADVANCE.key)).isChecked());
            View decor = activity.getWindow().getDecorView();
            TextView message = decor.findViewWithTag("hushpine_settings_action_message");
            assertNotNull("the reset said nothing", message);
            assertEquals("Page reset to defaults", String.valueOf(message.getText()));
            TextView undo = decor.findViewWithTag("hushpine_settings_action_button");
            assertEquals("Undo", String.valueOf(undo.getText()));
            assertTrue(undo.performClick());
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("Undo didn't put Auto scroll back", Settings.AUTO_ADVANCE.get());
            assertEquals(!Settings.FIT_VIDEO_TO_SCREEN.defaultValue, Settings.FIT_VIDEO_TO_SCREEN.get());

            // Undo also brought back anything an earlier test left off its default on this page,
            // so reset it once more; a reset right after a reset has nothing left to change.
            assertTrue(reset.getOnPreferenceClickListener().onPreferenceClick(reset));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(reset.getOnPreferenceClickListener().onPreferenceClick(reset));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            message = decor.findViewWithTag("hushpine_settings_action_message");
            assertEquals("a reset left these off their defaults: " + offDefaults(list),
                    "This page is already at its defaults", String.valueOf(message.getText()));
        } finally {
            Settings.AUTO_ADVANCE.resetToDefault();
            Settings.FIT_VIDEO_TO_SCREEN.resetToDefault();
        }
    }

    /** Reset covers the tabs to keep and a checklist's ticks too (S22, 12-22: Rewards stayed left out). */
    @Test public void resetPutsPickedTabsAndTickedPopupsBackToo() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            Settings.BOTTOM_NAVIGATION_TABS.save("HOME,DISCOVER,PROFILE");
            PineDramaPreferenceFragment tabs = attach(activity, "FEED_NAVIGATION");
            Preference reset = tabs.findPreference("action_reset_page");
            assertTrue(reset.getOnPreferenceClickListener().onPreferenceClick(reset));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("the reset left a tab out", Settings.BOTTOM_NAVIGATION_TABS.defaultValue,
                    Settings.BOTTOM_NAVIGATION_TABS.savedValue());
            assertUndoBringsBack(activity, Settings.BOTTOM_NAVIGATION_TABS, "HOME,DISCOVER,PROFILE");

            Settings.POPUP_LABEL_PICKS.save("update app");
            PineDramaPreferenceFragment screen = attach(activity, "INTERFACE");
            reset = screen.findPreference("action_reset_page");
            assertTrue(reset.getOnPreferenceClickListener().onPreferenceClick(reset));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("the reset left a popup ticked", "", Settings.POPUP_LABEL_PICKS.savedValue());
            assertUndoBringsBack(activity, Settings.POPUP_LABEL_PICKS, "update app");
        } finally {
            Settings.BOTTOM_NAVIGATION_TABS.resetToDefault();
            Settings.POPUP_LABEL_PICKS.resetToDefault();
        }
    }

    private static void assertUndoBringsBack(Activity activity, Setting<?> setting, Object value) {
        View undo = activity.getWindow().getDecorView().findViewWithTag("hushpine_settings_action_button");
        assertNotNull("the reset offers no Undo", undo);
        assertTrue(undo.performClick());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("Undo didn't bring " + setting.key + " back", value, setting.savedValue());
    }

    /**
     * A restart-gated switch flipped shows the green button pinned under the page, and flipped
     * back it goes away. A press restarts PineDrama.
     */
    @Test public void aPendingRestartIsAGreenTapToApplyButton() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            Settings.AUTO_ADVANCE.save(false);
            List<Object> restarted = new ArrayList<>();
            RestartPendingPreference.setRestarterForTests(restarted::add);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            assertFalse("the button shows with nothing owed", page.restartButtonShown());
            TwoStatePreference autoAdvance = (TwoStatePreference) page.findPreference(Settings.AUTO_ADVANCE.key);
            autoAdvance.setChecked(true);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("a restart-gated switch owes no restart", page.restartButtonShown());
            ListView list = list(page);
            for (int position = 0; position < list.getAdapter().getCount(); position++) {
                Object item = list.getAdapter().getItem(position);
                assertFalse("the restart is a row in the list again",
                        item instanceof Preference && "hushpine_restart_pending".equals(((Preference) item).getKey()));
            }
            TextView button = page.getView().findViewWithTag(RestartPendingPreference.ROW_TAG);
            assertNotNull(button);
            assertTrue("the button isn't under the list", isAfter(page.getView(), list, button));
            // The button is the restart: no white bar with one of its own comes up beside it.
            View banner = activity.getWindow().getDecorView().findViewWithTag("hushpine_settings_action_button");
            assertTrue("a second restart button came up: " + (banner == null ? "" : ((TextView) banner).getText()),
                    banner == null || !banner.isShown());
            assertEquals("Tap to apply changes", String.valueOf(button.getText()));
            Drawable background = button.getBackground();
            assertTrue("the button has no ripple", background instanceof RippleDrawable);
            Drawable surface = ((RippleDrawable) background).getDrawable(0);
            assertTrue(surface instanceof GradientDrawable);
            assertEquals("the button isn't green", 0xFF2E7D32,
                    ((GradientDrawable) surface).getColor().getDefaultColor());
            Drawable[] ends = button.getCompoundDrawablesRelative();
            assertNotNull("the button has no restart glyph", ends[0]);
            assertNotNull("the button has no chevron", ends[2]);
            assertTrue(String.valueOf(button.getContentDescription()).startsWith("Tap to apply changes"));
            assertTrue(button.performClick());
            assertEquals("a press didn't restart", 1, restarted.size());

            autoAdvance.setChecked(false);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse("flipped back, the button stayed", page.restartButtonShown());
        } finally {
            Settings.AUTO_ADVANCE.resetToDefault();
        }
    }

    @Test public void aRestartFromACategoryPageComesBackToThatPage() throws Exception {
        try {
            String marker;
            try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
                Activity activity = owner.get();
                Utils.setContext(activity);
                Settings.AUTO_ADVANCE.save(false);
                List<Object> restarted = new ArrayList<>();
                RestartPendingPreference.setRestarterForTests(restarted::add);
                PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
                ((TwoStatePreference) page.findPreference(Settings.AUTO_ADVANCE.key)).setChecked(true);
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                TextView button = page.getView().findViewWithTag(RestartPendingPreference.ROW_TAG);
                assertTrue(button.performClick());
                assertEquals("a press didn't restart", 1, restarted.size());
                marker = Setting.preferences.preferences.getString(SettingsReturn.PAGE_KEY, null);
            }
            assertNotNull("the restart noted no page to come back to", marker);

            try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
                Activity activity = owner.get();
                Utils.setContext(activity);
                PineDramaPreferenceFragment back = PineDramaPreferenceFragment.forPage(marker);
                assertNotNull("the noted page " + marker + " opens nothing", back);
                activity.getFragmentManager().beginTransaction().replace(android.R.id.content, back).commit();
                activity.getFragmentManager().executePendingTransactions();
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                ListView list = list(back);
                assertTrue("the restart didn't land on Playback's page",
                        positionOf(list, Settings.AUTO_ADVANCE.key) >= 0);
                assertEquals("the restart landed on the main page", -1, positionOf(list, "section_downloads"));
                assertNotNull("the page came back without its chips",
                        back.getView().findViewWithTag("hushpine_category_strip"));
            }
        } finally {
            Settings.AUTO_ADVANCE.resetToDefault();
            Setting.preferences.preferences.edit()
                    .remove(SettingsReturn.PAGE_KEY).remove(SettingsReturn.AT_KEY).commit();
        }
    }

    /**
     * The risk card wears the red ! its words point at, and the "!" in its words is red too
     * (S22, 12-12: no mark showed, and the "!" in the sentence was plain grey).
     */
    @Test public void theRiskNoticeShowsTheRedMarkItsWordsPointAt() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            View card = rendered(list, positionOf(list, RISK_NOTICE));
            ImageView bang = card.findViewById(android.R.id.icon);
            assertNotNull("the card has no mark", bang == null ? null : bang.getDrawable());
            assertEquals("the card's red ! is hidden", View.VISIBLE, bang.getVisibility());
            assertTrue("the mark has no room", bang.getWidth() > 0 && bang.getHeight() > 0);
            TextView words = card.findViewById(android.R.id.summary);
            CharSequence text = words.getText();
            int mark = String.valueOf(text).indexOf('!');
            assertTrue("the card's words name no red !: " + text, mark >= 0);
            assertTrue("the words carry no color of their own", text instanceof android.text.Spanned);
            android.text.style.ForegroundColorSpan[] colors = ((android.text.Spanned) text)
                    .getSpans(mark, mark + 1, android.text.style.ForegroundColorSpan.class);
            assertEquals("the ! in the words is plain grey", 1, colors.length);
            int red = colors[0].getForegroundColor();
            assertTrue("the ! isn't red: " + Integer.toHexString(red),
                    android.graphics.Color.red(red) > 180 && android.graphics.Color.green(red) < 120);
            assertNotEquals(words.getCurrentTextColor(), red);

            // Its words keep as much room at the card's end as at its start (S22, 12-22: they ran
            // to within a few dp of the edge).
            int start = words.getLeft();
            int end = card.getWidth() - words.getRight();
            assertTrue("the words sit " + start + " px in at one side and " + end + " at the other",
                    start > 0 && Math.abs(start - end) <= 1);
            // The title's line stops at the same edge, for the languages it fills.
            View title = card.findViewById(android.R.id.title);
            android.graphics.Rect line = new android.graphics.Rect(0, 0, title.getWidth(), title.getHeight());
            ((ViewGroup) card).offsetDescendantRectToMyCoords(title, line);
            assertTrue("the title ends " + (card.getWidth() - line.right) + " px in and the words " + end,
                    Math.abs(card.getWidth() - line.right - end) <= 1);
        }
    }

    /**
     * A category's page names itself in the bar by Back, in plain text, however far it scrolls,
     * with search at the bar's end; the main page's bar carries HushPine's logo and name instead
     * (HushGram's 2026-12-28 bar).
     */
    @Test public void aPagesBarNamesThePageAndTheMainPagesNamesHushPine() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            ListView list = list(page);
            assertTrue(positionOf(list, Settings.AUTO_ADVANCE.key) >= 0);
            View brand = page.getView().findViewWithTag("hushpine_bar_brand");
            assertNotEquals("the page's bar shows HushPine's name", View.VISIBLE, brand.getVisibility());
            TextView name = page.getView().findViewWithTag("hushpine_bar_page_name");
            assertEquals(View.VISIBLE, name.getVisibility());
            assertEquals("Playback", String.valueOf(name.getText()));
            assertFalse("the page's name wears the gradient", app.morphe.extension.pinedrama.settings.preference.ShimmerTitle.wears(name));
            rendered(list, list.getAdapter().getCount() - 1);
            assertEquals("the bar lost the page's name once it scrolled", View.VISIBLE, name.getVisibility());
            ViewGroup toolbar = page.getView().findViewWithTag("hushpine_toolbar");
            assertTrue("the bar has no back arrow", toolbar.getChildAt(0).isShown());
            View search = page.getView().findViewWithTag("hushpine_bar_search");
            assertTrue("the page's bar has no search", search.isShown());
            assertSame(search, toolbar.getChildAt(toolbar.getChildCount() - 1));

            PineDramaPreferenceFragment home = attach(activity, null);
            rendered(list(home), list(home).getAdapter().getCount() - 1);
            assertEquals("the main page's bar lost its name", View.VISIBLE,
                    ((TextView) home.getView().findViewWithTag("hushpine_page_title")).getVisibility());
            assertEquals(View.VISIBLE, home.getView().findViewWithTag("hushpine_bar_brand").getVisibility());
            assertNotEquals(View.VISIBLE, home.getView().findViewWithTag("hushpine_bar_page_name").getVisibility());
        }
    }

    /**
     * On a page, Search comes first and the chips right under it, as a row of the page; once they
     * scroll away a copy with a hairline under it stays pinned over the rows (S22, 12-12: the
     * chips sat above Search).
     */
    @Test public void aPageShowsSearchThenItsChipsAndPinsThemOnceTheyScrollAway() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            ListView list = list(page);
            int search = positionOf(list, "action_search_settings");
            int chips = positionOf(list, "hushpine_category_chips");
            assertTrue("the page has no Search", search >= 0);
            assertEquals("the chips aren't right under Search", search + 1, chips);
            View strip = rendered(list, chips).findViewWithTag("hushpine_category_strip");
            assertNotNull("the chips' row shows no chips", strip);
            assertTrue(strip.findViewWithTag("section_playback").isSelected());
            assertNull("the row under Search has a hairline", strip.findViewWithTag("hushpine_category_strip_hairline"));
            ViewGroup pinned = page.getView().findViewWithTag("hushpine_pinned_chips");
            assertNotNull(pinned);
            assertEquals("a pinned copy shows while the chips are in sight", 0, pinned.getChildCount());

            rendered(list, list.getAdapter().getCount() - 1);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("the chips scrolled away and nothing pinned them", pinned.getChildCount() > 0);
            View copy = pinned.getChildAt(0);
            // A jump to a row pins them inside the list's own layout pass (S22, 12-22: no height).
            assertTrue("the pinned copy takes no room", copy.getHeight() > 0 && pinned.getHeight() > 0);
            assertNotNull("the pinned copy has no hairline", copy.findViewWithTag("hushpine_category_strip_hairline"));
            assertNotNull(copy.findViewWithTag("section_downloads"));
            int[] listAt = new int[2];
            int[] copyAt = new int[2];
            list.getLocationInWindow(listAt);
            copy.getLocationInWindow(copyAt);
            assertEquals("the copy isn't over the list's top", listAt[1], copyAt[1]);

            rendered(list, 0);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("the copy stayed with the chips back in sight", 0, pinned.getChildCount());
        }
    }

    @Test public void theSuspendedStepsOpenInPlaceAndLinkToTikToksHelp() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            Preference suspended = home.findPreference("hushpine_suspended");
            assertNotNull("there's no If your account gets suspended row", suspended);
            assertEquals("If your account gets suspended", String.valueOf(suspended.getTitle()));
            assertEquals(-1, positionOf(list, "hushpine_suspended_steps"));
            assertTrue(suspended.getOnPreferenceClickListener().onPreferenceClick(suspended));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSame(home, activity.getFragmentManager().findFragmentById(android.R.id.content));
            int steps = positionOf(list, "hushpine_suspended_steps");
            assertEquals("the steps don't open right under the row", positionOf(list, "hushpine_suspended") + 1, steps);
            Preference help = home.findPreference("hushpine_suspended_help");
            assertEquals("TikTok's help page for banned accounts", String.valueOf(help.getTitle()));
            assertTrue(help.getOnPreferenceClickListener().onPreferenceClick(help));
            Intent opened = Shadows.shadowOf(activity).getNextStartedActivity();
            assertNotNull("the help link opened nothing", opened);
            assertEquals(Intent.ACTION_VIEW, opened.getAction());
            assertEquals("https://support.tiktok.com/en/safety-hc/account-and-user-safety/content-violations-and-bans",
                    String.valueOf(opened.getData()));
        }
    }

    private static PineDramaPreferenceFragment attach(Activity activity, String section) {
        PineDramaPreferenceFragment fragment = new PineDramaPreferenceFragment();
        if (section != null) {
            Bundle arguments = new Bundle();
            arguments.putString("morphe_settings_section", section);
            fragment.setArguments(arguments);
        }
        activity.getFragmentManager().beginTransaction().replace(android.R.id.content, fragment).commit();
        activity.getFragmentManager().executePendingTransactions();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return fragment;
    }

    private static ListView list(PineDramaPreferenceFragment fragment) {
        return fragment.getView().findViewById(android.R.id.list);
    }

    private static int lastRow(ListView list) {
        int last = -1;
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            if (list.getAdapter().getItem(position) instanceof Preference) last = position;
        }
        return last;
    }

    /** Whether [later] comes after [earlier] among [root]'s views, in drawing order. */
    private static boolean isAfter(View root, View earlier, View later) {
        List<View> order = new ArrayList<>();
        collect(root, order);
        return order.indexOf(earlier) >= 0 && order.indexOf(later) > order.indexOf(earlier);
    }

    private static void collect(View view, List<View> into) {
        into.add(view);
        if (view instanceof ListView) return;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), into);
        }
    }

    /** The settings behind the list's rows that aren't at their defaults, for a failure message. */
    private static List<String> offDefaults(ListView list) {
        List<String> off = new ArrayList<>();
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            Object item = list.getAdapter().getItem(position);
            if (!(item instanceof Preference) || ((Preference) item).getKey() == null) continue;
            Setting<?> setting = Setting.getSettingFromPath(((Preference) item).getKey());
            if (setting != null && !java.util.Objects.equals(setting.savedValue(), setting.defaultValue)) {
                off.add(setting.key + "=" + setting.savedValue());
            }
        }
        return off;
    }

    private static int positionOf(ListView list, String key) {
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            Object item = list.getAdapter().getItem(position);
            if (item instanceof Preference && key.equals(((Preference) item).getKey())) return position;
        }
        return -1;
    }

    private static View rendered(ListView list, int position) {
        assertTrue("the row isn't in the list", position >= 0);
        list.setSelectionFromTop(position, 0);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        View row = list.getChildAt(position - list.getFirstVisiblePosition());
        assertNotNull("the row didn't render", row);
        return row;
    }

    private static String allText(View view) {
        StringBuilder text = new StringBuilder();
        if (view instanceof TextView) text.append(((TextView) view).getText()).append(' ');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) text.append(allText(group.getChildAt(i)));
        }
        return text.toString();
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.equals(String.valueOf(((TextView) view).getText()))) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findText(group.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
