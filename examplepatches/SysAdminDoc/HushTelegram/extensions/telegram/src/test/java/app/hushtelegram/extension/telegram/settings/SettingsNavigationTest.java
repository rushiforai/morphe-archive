/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.SwitchPreference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.FailingStore;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;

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
import org.robolectric.shadows.ShadowAlertDialog;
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
        PatchFamily.capabilitiesForTests = null;
        Settings.HIDE_ADS.resetToDefault();
        Settings.REVEAL_SPOILERS.resetToDefault();
        Settings.DISABLE_UPDATE_CHECKS.resetToDefault();
        SettingsNavigation.PLAIN_ROWS.resetToDefault();
        BaseSettings.PAUSED.resetToDefault();
        app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.remove(
                Settings.HIDE_ADS.key);
        app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.remove(
                Settings.REVEAL_SPOILERS.key);
        PauseForTests.resume();
    }

    @Test @Config(sdk = {28, 30, 33, 36})
    public void homeAndEveryCategoryAreReachableWithoutRemovingTheModel() {
        assertNotNull(page.navigation);
        // Nothing is paused, so there is no status card: five group names over thirteen section
        // rows and Changed switches, then Report a problem, the list and grid rows, Export and
        // Import, If your account gets suspended and Support HushTelegram. Settings backup holds
        // only Export and Import, which sit at the bottom, so it has no row of its own.
        assertEquals(26, list().getCount());
        assertEquals(14, page.sections().size());
        assertFalse(contains("section_Settings backup"));
        int total = page.getPreferenceScreen().getRootAdapter().getCount();
        for (Preference section : page.sections()) {
            String id = section.getTitle().toString();
            assertFalse(id + " starts open", page.navigation.showing(id));
            assertEquals(id + " lists rows on the main page", 0, sectionRows(id).size());
            assertTrue(page.navigation.open(section));
            assertTrue(page.navigation.showing(id));
            // The page leads with its own name and tile.
            assertEquals(SettingsNavigation.PAGE_PREFIX + id, ((Preference) list().getItemAtPosition(0)).getKey());
            PreferenceCategory category = (PreferenceCategory) section;
            // Every row once, plus a heading per group on the two split sections.
            int groups = 0;
            for (PatchFamily.Group group : PatchFamily.Group.values()) {
                if (group.page.title.contentEquals(section.getTitle())) groups++;
            }
            assertEquals(category.getPreferenceCount() + groups, sectionRows(id).size());
            for (int i = 0; i < category.getPreferenceCount(); i++) {
                assertEquals(1, occurrences(category.getPreference(i)));
            }
            assertEquals(total, page.getPreferenceScreen().getRootAdapter().getCount());
            assertNotNull(page.findPreference(Settings.HIDE_ADS.key));
            // Back goes to the main page, which has no page to go back from.
            assertTrue(page.navigation.back());
            assertFalse(page.navigation.showing(id));
            assertEquals(0, sectionRows(id).size());
            assertFalse(page.navigation.back());
        }
        assertEquals(26, list().getCount());
    }

    @Test public void categoryClickChangesOnlyTheSettingWhoseRowWasTapped() {
        assertTrue(page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)));
        assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
        tap(Settings.DISABLE_UPDATE_CHECKS.key);
        assertFalse(Settings.DISABLE_UPDATE_CHECKS.savedValue());
        assertTrue(Settings.DISABLE_ANALYTICS.savedValue());
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    /** Each task has its own page, named in the phone's language, while search still reaches every original control. */
    @Test public void pauseBackupAndDiagnosticsPagesOpenInEveryShippedLanguage() {
        String[][] languages = {{"en", null}, {"bg", "bg"}, {"de", "de"}, {"es", "es"}, {"in-rID", "in"}, {"it", "it"}, {"pt-rBR", "pt-rbr"}, {"ru", "ru"}, {"tr", "tr"}};
        for (String[] language : languages) {
            controller.close();
            org.robolectric.RuntimeEnvironment.setQualifiers("+" + language[0]);
            controller = Robolectric.buildActivity(Activity.class).setup().visible();
            dialog = SettingsL10nTest.show(controller.get());
            page = page(dialog);
            Map<String, String> table = language[1] == null ? new TreeMap<>() : SettingsL10nTest.TranslationsForTests.of(language[1]);
            for (String[] group : controlGroups()) {
                String title = table.getOrDefault(group[0], group[0]);
                if (language[1] != null) assertTrue(group[0] + " has no " + language[0] + " translation", table.containsKey(group[0]));
                // Leave the last search for the main page.
                while (page.navigation.back()) { }
                // Settings backup's rows sit at the main page's bottom, so it has no row there.
                assertEquals("Settings backup".equals(group[0]), !contains("section_" + group[0]));
                assertFalse(page.navigation.showing(group[0]));
                page.navigation.navigate(group[0]);
                assertTrue(page.navigation.showing(group[0]));
                assertEquals(title, ((Preference) list().getItemAtPosition(0)).getTitle());
                assertEquals("unexpected controls on " + title, group.length - 1, sectionRows(group[0]).size());
                for (int i = 1; i < group.length; i++) {
                    Preference control = page.findPreference(group[i]);
                    assertEquals(title, control.getParent().getTitle());
                    assertSame(control, list().getItemAtPosition(position(group[i])));
                    page.navigation.search(control.getTitle().toString());
                    assertSame("search lost " + group[i], control, list().getItemAtPosition(position(group[i])));
                    assertEquals("search repeated " + group[i], 1, occurrences(group[i]));
                    assertTrue(page.navigation.open(control));
                    assertTrue("opening " + group[i] + " left " + title + " closed", page.navigation.showing(group[0]));
                }
                page.navigation.search(title);
                for (int i = 1; i < group.length; i++) assertEquals("group search lost " + group[i], 1, occurrences(group[i]));
            }
        }
    }

    /** The screen title is spoken once as a heading, each section keeps its localized name, and every control wraps at either text size. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void groupedPagesKeepTheirHeadingsAndAllControlsAtNormalAndDoubleText() {
        String[] languages = {"en", "bg", "de", "es", "in-rID", "it", "pt-rBR", "ru", "tr"};
        try {
            for (String language : languages) for (float scale : new float[]{1f, 2f}) {
                controller.close();
                org.robolectric.RuntimeEnvironment.setQualifiers("+" + language);
                org.robolectric.RuntimeEnvironment.setFontScale(scale);
                controller = Robolectric.buildActivity(Activity.class).setup().visible();
                dialog = SettingsL10nTest.show(controller.get());
                page = page(dialog);
                for (String[] group : controlGroups()) {
                    page.navigation.navigate(group[0]);
                    layout(dialog.getView());
                    // The bar keeps the page's name for a screen reader while the page's own top
                    // row shows it.
                    TextView heading = pageTitle();
                    assertEquals(L10n.t(group[0]), heading.getText().toString());
                    assertTrue(heading.createAccessibilityNodeInfo().isHeading());
                    assertEquals(L10n.t(group[0]), String.valueOf(((Preference) list().getItemAtPosition(0)).getTitle()));
                    assertEquals(group.length - 1, sectionRows(group[0]).size());
                    for (int i = 1; i < group.length; i++) {
                        int position = position(group[i]);
                        list().setSelection(position);
                        layout(dialog.getView());
                        View row = list().getChildAt(position - list().getFirstVisiblePosition());
                        assertNotNull(language + " at " + scale + " hid " + group[i], row);
                        android.view.accessibility.AccessibilityNodeInfo info = row.createAccessibilityNodeInfo();
                        assertFalse(group[i] + " repeats the page heading", info.isHeading());
                        assertTrue(group[i] + " has no double tap", info.isClickable());
                        assertEquals(page.findPreference(group[i]) instanceof SwitchPreference
                                ? android.widget.Switch.class.getName() : android.widget.Button.class.getName(), info.getClassName());
                        TextView title = row.findViewById(android.R.id.title);
                        TextView summary = row.findViewById(android.R.id.summary);
                        String name = String.valueOf(page.findPreference(group[i]).getTitle());
                        assertNotEquals(heading.getText().toString(), name);
                        assertCompleteText(title);
                        if (page.findPreference(group[i]) instanceof SwitchPreference
                                || DescriptionInfo.marked(title)) {
                            // A switch's description, or what Export and Import do, sits behind
                            // the ? at its title's end, and a screen reader hears the name alone.
                            assertEquals(name, title.getText().toString().substring(0, name.length()));
                            assertTrue(group[i] + " has no ? after its name", DescriptionInfo.marked(title));
                            assertEquals(name, String.valueOf(title.getContentDescription()));
                            assertEquals(View.GONE, summary.getVisibility());
                        } else {
                            assertEquals(name, title.getText().toString());
                            assertCompleteText(summary);
                        }
                    }
                }
            }
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    private static String[][] controlGroups() {
        return new String[][]{{"Pause", BaseSettings.PAUSED.key, SettingsNavigation.LOCK},
                {"Settings backup", "action_export_settings", "action_import_settings"},
                {"Diagnostics", BaseSettings.DEBUG.key, "action_export_diagnostic_report", "action_clear_diagnostic_data"}};
    }

    private TextView pageTitle() {
        return dialog.getView().findViewWithTag(SettingsDialog.PAGE_TITLE);
    }

    private int occurrences(String key) {
        int found = 0;
        for (int i = 0; i < list().getCount(); i++) if (key.equals(((Preference) list().getItemAtPosition(i)).getKey())) found++;
        return found;
    }

    private int occurrences(Preference row) {
        int found = 0;
        for (int i = 0; i < list().getCount(); i++) if (list().getItemAtPosition(i) == row) found++;
        return found;
    }

    /**
     * Conversations and Look and feel open split under their headings, in the order the groups are
     * listed, each heading spoken as one and never tappable. A row with no switch of its own stays
     * under the switch it belongs to, and a link to a row brings its heading into view with it.
     * The groups sit under the page's own name.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theLongPagesAreSplitUnderHeadingsInGroupOrder() {
        for (PatchFamily.Page split : new PatchFamily.Page[]{PatchFamily.Page.CONVERSATIONS, PatchFamily.Page.LOOK}) {
            page.navigation.navigate(split.title);
            layout(dialog.getView());
            List<String> headings = new ArrayList<>();
            List<String> expected = new ArrayList<>();
            for (PatchFamily.Group group : PatchFamily.Group.values()) if (group.page == split) expected.add(group.title);
            PatchFamily.Group current = null;
            int first = position(SettingsNavigation.PAGE_PREFIX + split.title) + 1;
            int last = first + sectionRows(split.title).size();
            for (int i = first; i < last; i++) {
                Preference item = (Preference) list().getItemAtPosition(i);
                if (item instanceof PreferenceCategory) {
                    headings.add(String.valueOf(item.getTitle()));
                    assertFalse(item.getTitle() + " is tappable", list().getAdapter().isEnabled(i));
                    list().setSelection(i);
                    layout(dialog.getView());
                    View row = list().getChildAt(i - list().getFirstVisiblePosition());
                    assertTrue(item.getTitle() + " isn't a heading", row.createAccessibilityNodeInfo().isHeading());
                    for (PatchFamily.Group group : PatchFamily.Group.values()) {
                        if (group.title.contentEquals(item.getTitle())) current = group;
                    }
                    continue;
                }
                // Settings look is about the settings screen, not a patch, so it heads Look and feel on its own.
                if (i == first && split == PatchFamily.Page.LOOK && SettingsNavigation.SETTINGS_LOOK.equals(item.getKey())) continue;
                assertNotNull(item.getTitle() + " comes before any heading", current);
                PatchFamily owner = item.hasKey() ? PatchFamily.Group.owner(item.getKey()) : null;
                if (owner != null) assertSame(item.getTitle() + " is under " + current, current, PatchFamily.Group.of(owner));
            }
            assertEquals(expected, headings);
        }
        page.navigation.navigate(PatchFamily.Page.CHAT_LIST.title);
        assertEquals(position(Settings.HIDE_STORIES.key) + 1, position(Settings.STORIES_JOINED_ONLY.key));
        page.navigation.navigate(PatchFamily.Page.CONVERSATIONS.title);
        assertEquals(position(Settings.HIDE_TRANSLATE_BAR.key) + 1, position(Settings.HIDE_PINNED_BAR.key));
        assertEquals(position(Settings.HIDE_PINNED_BAR.key) + 1, position(Settings.ALWAYS_SHOW_TRANSLATE_BAR.key));
        assertEquals(position(Settings.ALWAYS_SHOW_TRANSLATE_BAR.key) + 1, position(Settings.OUTSIDE_TRANSLATE.key));
        assertEquals(position(Settings.MESSAGE_MENU_EDIT_COPY.key) + 1, position(Settings.MESSAGE_MENU_READ_AS_TEXT.key));
        assertEquals(position(Settings.MESSAGE_MENU_READ_AS_TEXT.key) + 1, position(Settings.READ_AS_TEXT_SERVICE.key));
        assertEquals(position(Settings.READ_AS_TEXT_SERVICE.key) + 1, position(Settings.LINK_PREVIEW_PHOTO.key));
        assertEquals(position(Settings.LINK_PREVIEW_PHOTO.key) + 1, position(Settings.VIEW_JSON.key));
        assertEquals(position(Settings.VIEW_JSON.key) + 1, position(Settings.MESSAGE_MENU_ASSISTANT.key));
        assertEquals(position(Settings.MESSAGE_MENU_ASSISTANT.key) + 1, position(AssistantEditor.SERVICE_KEY));
        assertEquals(position(AssistantEditor.SERVICE_KEY) + 1, position(AssistantEditor.PROMPTS_KEY));
        assertEquals(position(AssistantEditor.PROMPTS_KEY) + 1, position(Settings.MESSAGE_MENU_ASSISTANT_FILES.key));
        assertEquals(position(Settings.MESSAGE_MENU_ASSISTANT_FILES.key) + 1, position(Settings.MESSAGE_MENU_ASSISTANT_UNREAD.key));
        assertEquals(position(Settings.MESSAGE_MENU_ASSISTANT_UNREAD.key) + 1, position(Settings.MESSAGE_COMBINE.key));
        assertEquals(position(HushTelegramPreferenceFragment.SHOW_HIDDEN) + 1, position(Settings.HIDE_PICKED.key));
        assertEquals(position(Settings.HIDE_PICKED.key) + 1, position(HushTelegramPreferenceFragment.PICKED_FILTERS_ROW));
        assertEquals(position(Settings.MESSAGE_MENU_ADD_FILTER.key) + 1, position(Settings.ALSO_DELETE_CHECKED.key));
        assertEquals(position(Settings.MESSAGE_MENU_RELOAD.key) + 1, position(Settings.MESSAGE_MENU_BOOKMARKS.key));
        assertEquals(position(Settings.HIDE_BLOCKED_IN_GROUPS.key) + 1, position(Settings.IGNORE_LIST.key));
        assertEquals(position(Settings.IGNORE_LIST.key) + 1, position(HushTelegramPreferenceFragment.IGNORED_USERS_ROW));
        assertEquals(position(Settings.HIDE_BY_KEYWORD.key) + 1, position(FilterEditor.GROUPS));
        assertEquals(position(FilterEditor.GROUPS) + 1, position(FilterEditor.CHANNELS));
        assertEquals(position(Settings.KEEP_DELETED_MESSAGES.key) + 1, position(Settings.RED_DELETED_LABEL.key));
        assertEquals(position(Settings.RED_DELETED_LABEL.key) + 1, position(Settings.FADE_DELETED.key));
        assertEquals(position(Settings.FADE_DELETED.key) + 1, position(MarkEditor.DELETED_KEY));
        assertEquals(position(MarkEditor.DELETED_KEY) + 1, position(MarkEditor.EDITED_KEY));
        assertEquals(position(MarkEditor.EDITED_KEY) + 1, position(HushTelegramPreferenceFragment.CLEAR_KEPT));
        assertEquals(position(HushTelegramPreferenceFragment.CLEAR_KEPT) + 1, position(HushTelegramPreferenceFragment.KEPT_DAYS_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.KEPT_DAYS_ROW) + 1, position(Settings.KEEP_OWN_DELETED.key));
        assertEquals(position(Settings.KEEP_OWN_DELETED.key) + 1, position(Settings.KEEP_DELETED_SKIP_BOTS.key));
        assertEquals(position(Settings.KEEP_DELETED_SKIP_BOTS.key) + 1, position(Settings.KEEP_EDIT_HISTORY.key));
        assertEquals(position(Settings.KEEP_EDIT_HISTORY.key) + 1, position(HushTelegramPreferenceFragment.EDIT_MEDIA_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.EDIT_MEDIA_ROW) + 1, position(HushTelegramPreferenceFragment.EDIT_KINDS_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.EDIT_KINDS_ROW) + 1, position(HushTelegramPreferenceFragment.EDITS_KEPT_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.EDITS_KEPT_ROW) + 1, position(HushTelegramPreferenceFragment.EDITS_LEFT_OUT_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.EDITS_LEFT_OUT_ROW) + 1, position(HushTelegramPreferenceFragment.EDIT_HOURS_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.EDIT_HOURS_ROW) + 1, position(HushTelegramPreferenceFragment.EDITS_FOREVER_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.EDITS_FOREVER_ROW) + 1, position(HushTelegramPreferenceFragment.CLEAR_EDITS));
        assertEquals(position(HushTelegramPreferenceFragment.CLEAR_EDITS) + 1, position(Settings.KEEP_TIMED_MEDIA.key));
        assertEquals(position(Settings.KEEP_TIMED_MEDIA.key) + 1, position(Settings.KEEP_TIMED_OPENED.key));
        assertEquals(position(Settings.KEEP_TIMED_OPENED.key) + 1, position(Settings.KEEP_SECRET_TIMED.key));
        assertEquals(position(Settings.KEEP_SECRET_TIMED.key) + 1, position(Settings.KEEP_REMOVED_CHATS.key));
        page.navigation.navigate(PatchFamily.Page.LOOK.title);
        assertEquals(position(Settings.CHANGE_STICKER_SIZE.key) + 1, position(HushTelegramPreferenceFragment.STICKER_SIZE_ROW));
        assertEquals(position(Settings.KEEP_STICKER_CACHE.key) + 1, position(HushTelegramPreferenceFragment.STICKER_PANEL_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.STICKER_PANEL_ROW) + 1, position(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW) + 1, position(HushTelegramPreferenceFragment.CACHE_SIZE_ROW));
        assertEquals(position(Settings.HOLIDAY_LOOK.key) + 1, position(TitleEmojiEditor.KEY));
        assertEquals(position(TitleEmojiEditor.KEY) + 1, position(Settings.CHAT_LIST_TITLE.key));
        assertEquals(position(Settings.CHAT_LIST_TITLE.key) + 1, position(TitleEmojiEditor.TITLE_KEY));
        assertEquals(position(TitleEmojiEditor.TITLE_KEY) + 1, position(HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW) + 1, position(HushTelegramPreferenceFragment.BANNER_OPACITY_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.BANNER_OPACITY_ROW) + 1, position(HushTelegramPreferenceFragment.BANNER_ZOOM_ROW));
        assertEquals(position(Settings.AMOLED_BLACK.key) - 1, titles().indexOf("Theme"));
        // The two background picture rows take Android 13, so this phone doesn't list them.
        assertEquals(-1, position(Settings.LIST_BACKGROUND.key));
        assertEquals(-1, position(HushTelegramPreferenceFragment.LIST_BACKGROUND_ROW));
        assertEquals(position(Settings.AMOLED_BLACK.key) + 1, position(Settings.IGNORE_CHAT_WALLPAPERS.key));
        assertEquals(position(Settings.IGNORE_CHAT_WALLPAPERS.key) + 1, position(Settings.PLAIN_REPLIES.key));
        assertEquals(position(Settings.PLAIN_REPLIES.key) + 1, position(Settings.DYNAMIC_COLORS.key));
        assertEquals(position(Settings.USE_SYSTEM_FONT.key) + 1, position(HushTelegramPreferenceFragment.FONT_FILE_ROW));
        assertEquals(position(HushTelegramPreferenceFragment.FONT_FILE_ROW) + 1, position(HushTelegramPreferenceFragment.CODE_FONT_ROW));
        assertEquals(position(Settings.COPY_PROFILE_NAME.key) + 1, position(Settings.ADMIN_LIST.key));
        assertEquals(position(Settings.ADMIN_LIST.key) + 1, position(Settings.SHOW_PACK_CREATOR.key));
        assertTrue(page.navigation.open(page.findPreference(Settings.HIDE_TRANSLATE_BAR.key)));
        layout(dialog.getView());
        assertEquals("Translation", String.valueOf(((Preference) list().getItemAtPosition(list().getFirstVisiblePosition())).getTitle()));
        // Further down a group, the row itself is what comes to the top.
        assertTrue(page.navigation.open(page.findPreference(Settings.OUTSIDE_TRANSLATE.key)));
        layout(dialog.getView());
        assertEquals(position(Settings.OUTSIDE_TRANSLATE.key), list().getFirstVisiblePosition());
        // Search isn't split: a match on these pages sits under its page's name as before.
        page.navigation.search("sticker size");
        assertFalse(titles().contains("Messages and stickers"));
        assertTrue(contains(Settings.CHANGE_STICKER_SIZE.key));
    }

    private static void assertCompleteText(TextView view) {
        assertNotNull(view);
        android.text.Layout text = view.getLayout();
        assertNotNull(view.getText() + " wasn't laid out", text);
        int last = text.getLineCount() - 1;
        assertEquals(view.getText().length(), text.getLineEnd(last));
        for (int line = 0; line <= last; line++) assertEquals(0, text.getEllipsisCount(line));
        assertTrue(view.getText() + " was clipped vertically", text.getLineBottom(last)
                <= view.getHeight() - view.getCompoundPaddingTop() - view.getCompoundPaddingBottom());
    }

    /** While Ultra lite mode is on, the status card is drawn and says so in what it shows, not only in its model. */
    @Test public void theStatusCardSaysUltraLiteModeIsOn() {
        SwitchPreference lite = (SwitchPreference) page.findPreference(Settings.ULTRA_LITE.key);
        try {
            turn(lite, true);
            assertSame(page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
            assertEquals("Your switches are working.\nUltra lite mode is on. Pictures and downloads wait for a tap.",
                    ((TextView) list().getChildAt(0).findViewById(android.R.id.summary)).getText().toString());
            assertEquals("Pause", statusAction().getText().toString());
            turn(lite, false);
            assertNotSame(page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
        } finally {
            Settings.ULTRA_LITE.resetToDefault();
            app.hushtelegram.extension.telegram.misc.UltraLiteForTests.reset();
        }
    }

    /** What a tap on [row]'s switch does, then the main page as it's drawn next. */
    private void turn(SwitchPreference row, boolean on) {
        assertTrue(row.getOnPreferenceChangeListener().onPreferenceChange(row, on));
        row.setChecked(on);
        ShadowLooper.idleMainLooper();
        page.navigation.restartChanged();
        // The card comes in above the row the list was on.
        list().setSelection(0);
        layout(dialog.getView());
    }

    /**
     * The main page's bar holds Back, the brand and Search, as on the settings template's main page,
     * with no Pause pill beside them (device pass, 2026-12-30). Pause stays on its own page.
     */
    @Test public void theMainPagesBarHoldsNoPauseButton() {
        layout(dialog.getView());
        android.view.ViewGroup bar = (android.view.ViewGroup) pageTitle().getParent();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            assertFalse("the bar shows a button: " + (child instanceof TextView ? ((TextView) child).getText() : child),
                    child instanceof android.widget.Button && child.getVisibility() == View.VISIBLE);
        }
        page.navigation.navigate("Pause");
        ShadowLooper.idleMainLooper();
        assertTrue("the Pause page lost its switch", page.navigation.showing("Pause"));
        assertTrue(page.findPreference(BaseSettings.PAUSED.key) instanceof SwitchPreference);
    }

    @Test public void overviewUndoUpdatesTheSavedSwitchAndRestartNotice() {
        layout(dialog.getView());
        // Nothing is paused, so no status card is drawn.
        assertNotSame(page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
        page.navigation.navigate("Pause");
        tap(BaseSettings.PAUSED.key);
        assertTrue(page.navigation.back());
        layout(dialog.getView());
        assertTrue(BaseSettings.PAUSED.savedValue());
        // A pause waiting for a restart brings the card up, and the card carries the button.
        assertSame(page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
        assertTrue(((Preference) list().getItemAtPosition(0)).getSummary().toString()
                .contains("pauses when Telegram restarts"));
        list().setSelection(0);
        layout(dialog.getView());
        android.widget.Button action = statusAction();
        assertEquals("Undo", action.getText().toString());
        assertTrue(action.getMinimumWidth() <= Math.round(48 * action.getResources().getDisplayMetrics().density));
        assertTrue("a keyboard on the button wouldn't show",
                action.getBackground().isStateful());
        action.performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertNotSame("the card stayed after Undo", page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
        assertTrue(Settings.HIDE_ADS.savedValue());
    }

    /**
     * Paused, locked chats open like any other after the restart, so the status card's Pause takes
     * the passcode they ask for, the way the Pause row does: a cancel or a wrong passcode leaves
     * HushTelegram running, and only the right one pauses it. Moved here from the bar's Pause when
     * that button went: the card's Pause goes through the same act() and its ask.
     */
    @Test public void theStatusCardsPauseAsksForThePasscodeWhileChatsAreLocked() {
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.HIDDEN_CHATS, PatchFamily.Capability.CHAT_LOCK,
                PatchFamily.Capability.ULTRA_LITE);
        app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.use("2468");
        Settings.CHAT_LOCK.save(true);
        // Ultra lite mode brings the card up while nothing is paused, with Pause on it.
        SwitchPreference lite = (SwitchPreference) page.findPreference(Settings.ULTRA_LITE.key);
        try {
            turn(lite, true);
            assertEquals("Pause", statusAction().getText().toString());
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
            assertFalse("nothing is paused before the passcode", BaseSettings.PAUSED.savedValue());
            // The settings dialog is the latest one until a question goes up over it.
            android.app.Dialog latest = ShadowAlertDialog.getLatestDialog();
            assertTrue("the card's Pause asks first", latest instanceof AlertDialog);
            AlertDialog prompt = (AlertDialog) latest;
            assertEquals("Passcode needed", String.valueOf(org.robolectric.Shadows.shadowOf(prompt).getTitle()));
            prompt.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertFalse("a cancel leaves it running", BaseSettings.PAUSED.savedValue());

            layout(dialog.getView());
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
            AlertDialog again = (AlertDialog) ShadowAlertDialog.getLatestDialog();
            EditText typed = again.findViewById(android.R.id.edit);
            typed.setText("1111");
            again.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertFalse("a wrong passcode leaves it running", BaseSettings.PAUSED.savedValue());
            typed.setText("2468");
            again.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("the right one pauses it", BaseSettings.PAUSED.savedValue());
        } finally {
            app.hushtelegram.extension.telegram.misc.AppPasscodeForTests.restore();
            Settings.CHAT_LOCK.resetToDefault();
            Settings.ULTRA_LITE.resetToDefault();
            app.hushtelegram.extension.telegram.misc.UltraLiteForTests.reset();
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theSupportRowIsACardThatShowsKeyboardSelection() {
        View row = list().getAdapter().getView(list().getCount() - 1, null, list());
        row.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(96, View.MeasureSpec.EXACTLY));
        row.layout(0, 0, 780, 96);
        row.getBackground().setBounds(0, 0, 780, 96);
        Bitmap idle = Bitmap.createBitmap(780, 96, Bitmap.Config.ARGB_8888);
        row.getBackground().draw(new Canvas(idle));
        // The ring runs along the card's inset from the row's edge.
        int ringX = Math.round(ScreenColors.CARD_INSET * list().getResources().getDisplayMetrics().density) + 1;
        assertEquals("the row isn't a card of its own", ScreenColors.DEFAULT.card, idle.getPixel(390, 48));
        assertNotEquals("the ring shows before a keyboard selects the row", ScreenColors.DEFAULT.accent, idle.getPixel(ringX, 48));
        row.setSelected(true);
        Bitmap selected = Bitmap.createBitmap(780, 96, Bitmap.Config.ARGB_8888);
        row.getBackground().draw(new Canvas(selected));
        assertEquals("keyboard selection must be visible", ScreenColors.DEFAULT.accent,
                selected.getPixel(ringX, 48));
        idle.recycle();
        selected.recycle();
    }

    /** A Resume the store can't keep leaves the pause on screen, in storage and in the switch, and says so. */
    @Test public void aResumeTheStoreCanNotKeepLeavesThePauseAndSaysSo() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        assertEquals("Resume", statusAction().getText().toString());
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_THROWS, FailingStore.Fault.COMMIT_THROWS)) {
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
        }
        layout(dialog.getView());
        assertEquals("Couldn't turn HushTelegram back on. Try again.", ShadowToast.getTextOfLatestToast());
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
        File marker = HushTelegramPause.markerFile(controller.get());
        File held = new File(marker, "held");
        // A folder with something in it can't be deleted.
        assertTrue(marker.mkdirs() && held.createNewFile());
        try {
            BaseSettings.PAUSED.save(true);
            PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
            recreate();
            layout(dialog.getView());
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
            layout(dialog.getView());
            assertTrue(BaseSettings.PAUSED.savedValue());
            assertEquals("Resume", statusAction().getText().toString());
            String line = String.valueOf(((Preference) list().getItemAtPosition(0)).getSummary());
            assertTrue(line, line.contains("couldn't be removed") && line.endsWith("then tap Resume again."));
        } finally {
            held.delete();
            marker.delete();
        }
    }

    private static final String PAUSED_LINE = "Until you resume, every switch except Debug logging acts as if it were off. Your choices stay "
            + "saved. Edits made when you patched stay in.";

    /**
     * Paused, a section's page says so in a line under its name, and the saved switches keep
     * showing what was chosen. Resume and Undo act from that line, and the list stays where it was
     * when the line's wording changes.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void aPausedCategoryPageSaysSoAndKeepsItsPlaceThroughResumeAndUndo() {
        BaseSettings.PAUSED.save(true);
        Settings.REVEAL_SPOILERS.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView(), 1200);
        Preference card = (Preference) list().getItemAtPosition(0);
        assertSame(page.getPreferenceScreen().getPreference(0), card);
        assertEquals("HushTelegram is paused", String.valueOf(card.getTitle()));
        // The page has its own line under its name instead of the main page's card.
        tap("section_Conversations");
        layout(dialog.getView(), 1200);
        assertEquals(0, occurrences(card));
        assertEquals(SettingsNavigation.PAGE_PREFIX + "Conversations", ((Preference) list().getItemAtPosition(0)).getKey());
        Preference pageLine = (Preference) list().getItemAtPosition(1);
        assertEquals("HushTelegram is paused", String.valueOf(pageLine.getTitle()));
        assertEquals(PAUSED_LINE, String.valueOf(pageLine.getSummary()));
        // The paused line acts at once on a tap (it takes the pause off the next start), so a
        // screen reader hears it as a button that can be clicked.
        android.view.accessibility.AccessibilityNodeInfo lineNode = list().getChildAt(1).createAccessibilityNodeInfo();
        assertTrue("the paused card can't be pressed", lineNode.isClickable());
        assertTrue("the paused card has no click action", lineNode.getActionList()
                .contains(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK));
        assertEquals(android.widget.Button.class.getName(), String.valueOf(lineNode.getClassName()));
        assertTrue("a saved choice was changed to look paused",
                ((SwitchPreference) page.findPreference(Settings.REVEAL_SPOILERS.key)).isChecked());
        assertTrue(Settings.REVEAL_SPOILERS.savedValue());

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
        assertEquals("HushTelegram turns back on when Telegram restarts.",
                String.valueOf(((Preference) list().getItemAtPosition(1)).getSummary()));
        assertTrue("Resume closed the section", contains(Settings.REVEAL_SPOILERS.key));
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
        assertTrue("Undo closed the section", page.navigation.showing("Conversations"));
    }

    /** The paused line's double tap presses the button it shows, so a screen reader can Resume and Undo from the line. */
    @Test public void aScreenReadersDoubleTapOnThePausedLinePressesItsButton() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        recreate();
        page.navigation.navigate("Conversations");
        layout(dialog.getView());
        assertEquals("Resume", pageAction().getText().toString());
        int click = android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK;
        assertTrue("the line took no double tap", list().getChildAt(1).performAccessibilityAction(click, null));
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse("the double tap didn't Resume", BaseSettings.PAUSED.savedValue());
        assertEquals("Undo", pageAction().getText().toString());
        assertTrue(list().getChildAt(1).performAccessibilityAction(click, null));
        ShadowLooper.idleMainLooper();
        assertTrue("the double tap didn't Undo", BaseSettings.PAUSED.savedValue());
        assertTrue(page.navigation.showing("Conversations"));
    }

    /** Cancelling a pending Pause must not clamp the list after its status card or line disappears. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void undoPendingPauseKeepsTheCategoryOffset() throws Exception {
        pendingPauseUndoKeepsOffset("Conversations", null, false);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void undoPendingPauseKeepsTheSearchOffset() throws Exception {
        pendingPauseUndoKeepsOffset(null, "Hide", false);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w390dp-h600dp-night-xhdpi")
    public void undoPendingPauseKeepsTheOffsetWithAnExistingRestartNotice() throws Exception {
        pendingPauseUndoKeepsOffset("Conversations", null, true);
    }

    private void pendingPauseUndoKeepsOffset(String route, String search, boolean restart) throws Exception {
        int normalBottomPadding = list().getPaddingBottom();
        if (restart) app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.REVEAL_SPOILERS.key);
        BaseSettings.PAUSED.save(true);
        page.navigation.restartChanged();
        if (search == null) {
            // The page opens with its own line under its name, which carries Undo.
            layout(dialog.getView(), 1200);
            tap("section_" + route);
        } else {
            findSearch(dialog.getView()).setText(search);
        }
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
        assertFalse(HushTelegramPause.isPaused());
        assertEquals(position, list().getFirstVisiblePosition());
        assertEquals(offset, list().getChildAt(0).getTop());
        if (restart) {
            assertTrue("the change waiting on a restart lost Tap to apply changes", restartShown());
            assertEquals("Restart Telegram to apply this change", restartStatus());
        } else {
            assertFalse(titles().contains("HushTelegram is on"));
        }
        capture("undo-pending-" + (restart ? "restart" : search == null ? "category" : "search"), 1200);

        page.navigation.navigate("About");
        layout(dialog.getView(), 1200);
        assertEquals(normalBottomPadding, list().getPaddingBottom());
        assertEquals("About's name isn't at the top", 0, list().getFirstVisiblePosition());
        findSearch(dialog.getView()).setText("Hide");
        layout(dialog.getView(), 1200);
        assertEquals(normalBottomPadding, list().getPaddingBottom());
        assertFalse(titles().contains("HushTelegram is on"));
    }

    /**
     * Search results say it too. A page with a switch Pause turns off says it once under its name,
     * and a page or search that holds nothing Pause turns off, like About and its licenses,
     * doesn't carry the line.
     */
    @Test public void pausedSearchAndPagesSayItOnceWhereItApplies() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        recreate();
        findSearch(dialog.getView()).setText("Hide ads");
        ShadowLooper.idleMainLooper();
        assertEquals(PAUSED_LINE, String.valueOf(((Preference) list().getItemAtPosition(0)).getSummary()));
        assertTrue(contains(Settings.HIDE_ADS.key));
        page.navigation.back();
        assertSame(page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
        assertEquals("HushTelegram is paused", String.valueOf(((Preference) list().getItemAtPosition(0)).getTitle()));
        page.navigation.navigate("Links");
        assertEquals("Links has Pause-controlled switches", categoryCount("Links"), sectionRows("Links").size());
        assertEquals("the page's paused line", 1, paused());
        assertTrue(contains(Settings.OPEN_EXTERNAL_LINKS.key));
        assertTrue(contains(Settings.STRIP_LINK_TRACKING.key));
        page.navigation.navigate("About");
        assertEquals("About", categoryCount("About"), sectionRows("About").size());
        assertEquals("About holds nothing Pause turns off", 0, paused());
        // A search that only reaches rows Pause doesn't turn off has no line.
        page.navigation.search("licenses");
        assertTrue(titles().contains("Licenses"));
        assertEquals("a search of About drew a paused line", 0, paused());
        page.navigation.search("");
        // Without either link family the same Links section still has no Pause-controlled setting.
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS);
        recreate();
        page.navigation.navigate("Links");
        assertEquals("Links without the link patches", categoryCount("Links"), sectionRows("Links").size());
        assertFalse(contains(Settings.OPEN_EXTERNAL_LINKS.key));
        assertFalse(contains(Settings.STRIP_LINK_TRACKING.key));
    }

    /** How many rows are titled as the paused status. */
    private int paused() {
        int found = 0;
        for (String title : titles()) if (title.equals("HushTelegram is paused")) found++;
        return found;
    }

    /** A home row names only what its page holds in this build, down to the ad hooks inserted. */
    @Test public void homeLinesNameOnlyWhatThisBuildPutOnTheirPages() {
        assertEquals("Ads in channels and search, and more", homeLine("Ads"));
        assertEquals("Usage reports and call diagnostics, and more", homeLine("Privacy"));
        for (String quiet : new String[] {"Chat list", "Conversations", "Playback", "Notifications", "Look and feel"}) {
            assertTrue("missing page " + quiet, contains("section_" + quiet));
            assertNull(quiet, homeLine(quiet));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.DISABLE_ANALYTICS);
        recreate();
        assertEquals("Ads in channels and search", homeLine("Ads"));
        assertEquals("Usage reports", homeLine("Privacy"));
        assertFalse("a page with nothing on it", contains("section_Conversations"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_STORIES, PatchFamily.DISABLE_CALL_DEBUG);
        recreate();
        assertFalse("an Ads page with nothing on it", contains("section_Ads"));
        assertEquals("Call diagnostics", homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_POPULAR_APPS);
        recreate();
        assertEquals("Ads in channels and search, and more", homeLine("Ads"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.HIDE_COMMERCE);
        recreate();
        assertEquals("Ads in channels and search, and more", homeLine("Ads"));
        // A switch on another page adds nothing to the Ads line.
        for (PatchFamily elsewhere : EnumSet.of(PatchFamily.DISABLE_CHAT_SWIPE, PatchFamily.QUIET_CONTACTS_NAG,
                PatchFamily.HOLIDAY_LOOK, PatchFamily.HIDE_RECOMMENDATIONS)) {
            PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS, elsewhere);
            recreate();
            assertEquals(elsewhere.name(), "Ads in channels and search", homeLine("Ads"));
            PatchFamily.inBuildForTests = EnumSet.of(elsewhere);
            recreate();
            assertFalse(elsewhere.name(), contains("section_Ads"));
        }
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS, PatchFamily.DISABLE_DRAFT_PREVIEWS);
        recreate();
        assertEquals("Usage reports, and more", homeLine("Privacy"));
        // The draft switch is off as shipped, but a page holding only it still names what it holds.
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_DRAFT_PREVIEWS);
        recreate();
        assertEquals("Draft link previews", homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.GALLERY_CAMERA_ON_TAP);
        recreate();
        assertEquals("Gallery camera", homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_DRAFT_PREVIEWS, PatchFamily.GALLERY_CAMERA_ON_TAP);
        recreate();
        assertEquals("Draft link previews, and more", homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_CALL_DEBUG, PatchFamily.GALLERY_CAMERA_ON_TAP);
        recreate();
        assertEquals("Call diagnostics, and more", homeLine("Privacy"));
        // The phone number switch moved here from Chats: it adds "and more", and alone names nothing.
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.DISABLE_ANALYTICS, PatchFamily.HIDE_PHONE_NUMBER);
        recreate();
        assertEquals("Usage reports, and more", homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.GALLERY_CAMERA_ON_TAP, PatchFamily.HIDE_PHONE_NUMBER);
        recreate();
        assertEquals("Gallery camera, and more", homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_PHONE_NUMBER);
        recreate();
        assertTrue(contains("section_Privacy"));
        assertNull(homeLine("Privacy"));
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHANNEL_ADS, PatchFamily.Capability.VIDEO_ADS);
        recreate();
        assertEquals("Ads in channels, and more", homeLine("Ads"));
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.SEARCH_ADS);
        recreate();
        assertEquals("Ads in search, and more", homeLine("Ads"));
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        recreate();
        assertNull(homeLine("Ads"));
    }

    /**
     * Pause switched on from its own page is owed a restart: the page's line says so, Tap to apply
     * changes comes up under the page, and Undo takes both back. A change owed a restart keeps the
     * bar up on every page, the list holds only the page's own rows, and the screen's live status
     * counts what waits.
     */
    @Test public void aPauseOrAChangeWaitingOnARestartBringsUpTheRestartBar() {
        page.navigation.navigate("Pause");
        assertFalse(restartShown());
        tap(BaseSettings.PAUSED.key);
        layout(dialog.getView());
        Preference line = (Preference) list().getItemAtPosition(1);
        assertEquals("HushTelegram is on", String.valueOf(line.getTitle()));
        assertEquals("HushTelegram pauses when Telegram restarts.", String.valueOf(line.getSummary()));
        assertTrue("the pause waiting on a restart has no bar", restartShown());
        assertEquals("Restart Telegram to apply this change", restartStatus());
        assertNull("a restart saved message went to a toast instead of the bar", ShadowToast.getLatestToast());
        assertEquals("Undo", pageAction().getText().toString());
        pageAction().performClick();
        ShadowLooper.idleMainLooper();
        layout(dialog.getView());
        assertFalse(BaseSettings.PAUSED.savedValue());
        assertFalse(restartShown());
        assertEquals("", restartStatus());
        assertTrue(page.navigation.back());

        app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.HIDE_ADS.key);
        page.navigation.restartChanged();
        assertTrue("the main page has no bar", restartShown());
        page.navigation.navigate("Ads");
        layout(dialog.getView());
        assertTrue("the Ads page has no bar", restartShown());
        assertEquals(categoryCount("Ads"), sectionRows("Ads").size());
        assertFalse("the restart sits in the list", titles().contains("Restart Telegram to apply this change"));
        page.navigation.navigate("Privacy");
        assertTrue(restartShown());

        // Two changes are counted, and the bar goes once neither is owed.
        app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.USE_SYSTEM_FONT.key);
        page.navigation.restartChanged();
        assertEquals("Restart Telegram to apply 2 changes", restartStatus());
        app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.clear();
        page.navigation.restartChanged();
        assertFalse(restartShown());
        assertEquals("", restartStatus());
    }

    /**
     * Tap to apply changes is green in every look with white bold text in its middle, which reads
     * at 4.5:1 or better, and a screen reader calls it a button.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theRestartBarIsAGreenButtonWithReadableText() {
        TextView bar = dialog.getView().findViewWithTag(SettingsDialog.RESTART_BAR);
        assertEquals("Tap to apply changes", String.valueOf(bar.getText()));
        assertEquals(android.graphics.Color.WHITE, bar.getCurrentTextColor());
        assertTrue(bar.getTypeface() != null && bar.getTypeface().isBold());
        assertEquals(android.view.Gravity.CENTER, bar.getGravity() & android.view.Gravity.CENTER);
        assertTrue(ScreenColorsTest.contrast(android.graphics.Color.WHITE, SettingsDialog.RESTART_GREEN) >= 4.5);
        float density = bar.getResources().getDisplayMetrics().density;
        assertTrue(bar.getMinHeight() >= Math.round(56 * density));
        assertEquals(android.widget.Button.class.getName(), String.valueOf(bar.createAccessibilityNodeInfo().getClassName()));
        android.graphics.drawable.Drawable[] ends = bar.getCompoundDrawablesRelative();
        assertNotNull("no restart glyph at the start", ends[0]);
        assertNotNull("no chevron at the end", ends[2]);
        // The chevron is as wide as the glyph's tile, so the text sits in the bar's middle.
        assertEquals(ends[0].getBounds().width(), ends[2].getBounds().width());
    }

    /** A switch that needs a restart brings the bar up the moment it's flipped, and flipping it back takes it away. */
    @Test public void flippingARestartGatedSwitchShowsTheBarAtOnce() {
        try {
            page.navigation.navigate("Look and feel");
            assertFalse(restartShown());
            tap(Settings.USE_SYSTEM_FONT.key);
            assertTrue(Settings.USE_SYSTEM_FONT.savedValue());
            assertTrue(restartShown());
            assertEquals("Restart Telegram to apply this change", restartStatus());
            assertNull("the restart was said in a toast with nothing to tap", ShadowToast.getLatestToast());
            tap(Settings.USE_SYSTEM_FONT.key);
            assertFalse(Settings.USE_SYSTEM_FONT.savedValue());
            assertFalse(restartShown());
        } finally {
            Settings.USE_SYSTEM_FONT.resetToDefault();
        }
    }

    /** The bar restarts Telegram and leaves a marker that opens the screen again on this page. */
    @Test public void theRestartBarRestartsIntoThePageItWasTappedOn() {
        List<android.content.Context> restarted = new ArrayList<>();
        app.hushtelegram.extension.shared.settings.preference.ReopenSettingsAfterRestart.setRestarterForTests(restarted::add);
        app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment.restartPending.add(
                Settings.USE_SYSTEM_FONT.key);
        page.navigation.navigate("Look and feel");
        Map<String, Object> before = savedValues();
        assertTrue(restartShown());
        dialog.getView().findViewWithTag(SettingsDialog.RESTART_BAR).performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(1, restarted.size());
        assertEquals(before, savedValues());
        String marker = app.hushtelegram.extension.shared.settings.preference.ReopenSettingsAfterRestart
                .takeFresh(Setting.preferences.preferences, android.os.SystemClock.elapsedRealtime());
        assertNotNull(marker);
        assertTrue(marker, marker.startsWith(SettingsNavigation.RESTART_STATE + "?"));
        android.os.Bundle state = SettingsNavigation.restartState(marker);
        assertNotNull(state);
        assertEquals("Look and feel", state.getString("route"));
        assertEquals("", state.getString("query"));

        // A screen started with the marker comes back on that page.
        reopen(marker);
        assertTrue(page.navigation.showing("Look and feel"));
        assertTrue(contains(Settings.USE_SYSTEM_FONT.key));
        assertFalse(page.navigation.showing("Ads"));

        // A marker an older build left, with its sections open in place, opens the last one opened.
        reopen(SettingsNavigation.RESTART_STATE + "?open=Ads&open=Links&query=");
        assertTrue(page.navigation.showing("Links"));
        assertTrue(contains(Settings.OPEN_EXTERNAL_LINKS.key));
        reopen(SettingsNavigation.RESTART_STATE + "?open=No%20such%20page");
        assertEquals("", page.navigation.route());
    }

    private void reopen(String start) {
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        dialog = SettingsDialog.onPage(start);
        dialog.show(controller.get().getFragmentManager(), "hushtelegram_settings");
        controller.get().getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        page = page(dialog);
    }

    /** Asked to open on a page, as after that restart, the screen starts on that page. */
    @Test public void aScreenAskedToStartOnAPageOpensThere() {
        reopen("Links");
        assertEquals("Links", dialog.startPage());
        assertTrue(page.navigation.showing("Links"));
        assertTrue(contains(Settings.OPEN_EXTERNAL_LINKS.key));
        assertEquals(categoryCount("Links"), sectionRows("Links").size());
        assertEquals("Links", String.valueOf(((Preference) list().getItemAtPosition(0)).getTitle()));
        assertTrue("Back from the page goes to the main page", page.navigation.back());
        assertTrue(contains("section_Links"));
        assertFalse(page.navigation.back());

        // A page this build doesn't have opens the main page.
        reopen("No such page");
        assertEquals(26, list().getCount());
        assertEquals("", page.navigation.route());
    }

    /** The paused card on the home list and over an open section, dark and light, for a look before the phone does. */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderPausedPages() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        recreate();
        capture("paused-home");
        assertUncutText(dialog.getView());
        page.navigation.navigate("Conversations");
        capture("paused-feed");
        assertUncutText(dialog.getView());
        list().setSelection(0);
        layout(dialog.getView());
        pageAction().performClick();
        ShadowLooper.idleMainLooper();
        capture("paused-feed-resume-pending");
        findSearch(dialog.getView()).setText("links");
        capture("paused-search");
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(sdk = {28, 30, 33, 36}, qualifiers = "ar-rXB-ldrtl-w390dp-h844dp-night-xhdpi")
    public void aPausedPageKeepsItsLineWholeAtLargeRightToLeftText() throws Exception {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            page.navigation.navigate("Privacy");
            layout(dialog.getView());
            assertUncutText(dialog.getView());
            // The page's line, under its name, keeps every word at the top of the list too.
            list().setSelection(0);
            layout(dialog.getView());
            assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
            assertEquals(L10n.t("HushTelegram is paused"), String.valueOf(((Preference) list().getItemAtPosition(1)).getTitle()));
            assertEquals(L10n.t("Resume"), pageAction().getText().toString());
            assertUncutText(dialog.getView());
            capture("large-rtl-paused-privacy");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    /** The Resume or Undo on a page's or a search's paused line, which has to be laid out. */
    private android.widget.Button pageAction() {
        for (int i = 0; i < list().getChildCount(); i++) {
            View action = list().getChildAt(i).findViewWithTag("hushtelegram_status_action");
            if (action != null) return (android.widget.Button) action;
        }
        throw new AssertionError("No paused line on screen in " + titles());
    }

    /**
     * The rows [id]'s page draws under its name, in order, with the headings of a split page and
     * without Reset to defaults or a pause line. Empty while another page shows.
     */
    private List<Preference> sectionRows(String id) {
        List<Preference> rows = new ArrayList<>();
        int top = position(SettingsNavigation.PAGE_PREFIX + id);
        if (top < 0) return rows;
        PreferenceCategory category = null;
        for (Preference section : page.sections()) {
            if (L10n.t(id).contentEquals(section.getTitle())) category = (PreferenceCategory) section;
        }
        assertNotNull("no section " + id, category);
        for (int i = top + 1; i < list().getCount(); i++) {
            Preference item = (Preference) list().getItemAtPosition(i);
            if (item instanceof HushTelegramPreferenceFragment.Heading || item.getParent() == category) rows.add(item);
        }
        return rows;
    }

    /** Whether Tap to apply changes is under the page. */
    private boolean restartShown() {
        View bar = dialog.getView().findViewWithTag(SettingsDialog.RESTART_BAR);
        assertNotNull("the screen has no restart bar", bar);
        return bar.getVisibility() == View.VISIBLE;
    }

    /** What the screen's live status reads while a change waits for a restart, "" otherwise. */
    private String restartStatus() {
        TextView status = dialog.getView().findViewWithTag(SettingsDialog.RESTART_STATUS);
        return String.valueOf(status.getText());
    }

    private int categoryCount(String title) {
        for (Preference section : page.sections()) {
            if (title.contentEquals(section.getTitle())) return ((PreferenceCategory) section).getPreferenceCount();
        }
        throw new AssertionError("No section " + title);
    }

    /** Paused, the overview says what to do in order. It used to read as if a restart came before Resume. */
    @Test public void aPausedOverviewSaysToTapResumeThenRestart() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        TextView summary = list().getChildAt(0).findViewById(android.R.id.summary);
        assertEquals("Your choices are saved. Tap Resume, then restart Telegram.", String.valueOf(summary.getText()));
    }

    /**
     * At twice the text size the button beside the status text left the name too little room and
     * "HushTelegram" broke inside the word. From one and a half times, the button goes under the text.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void atLargeTextTheStatusActionSitsUnderItsText() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        org.robolectric.RuntimeEnvironment.setFontScale(2f);
        try {
            recreate();
            layout(dialog.getView());
            View row = list().getChildAt(0);
            assertSame(page.getPreferenceScreen().getPreference(0), list().getItemAtPosition(0));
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

    /** The status card's Pause, Resume or Undo, on the main page. */
    private android.widget.Button statusAction() {
        View first = list().getChildAt(0);
        View card = first == null ? null : first.findViewWithTag("hushtelegram_status_action");
        assertNotNull("no status card is drawn to carry the button", card);
        return (android.widget.Button) card;
    }

    @Test public void searchUsesRealControlsAndClearReturnsHome() {
        EditText search = findSearch(dialog.getView());
        assertNotNull(search);
        search.setText("update checks");
        ShadowLooper.idleMainLooper();
        assertTrue(contains(Settings.DISABLE_UPDATE_CHECKS.key));
        tap(Settings.DISABLE_UPDATE_CHECKS.key);
        assertFalse(Settings.DISABLE_UPDATE_CHECKS.savedValue());
        search.setText("noSuchSetting987654");
        assertEquals(1, list().getCount());
        assertFalse(list().getAdapter().isEnabled(0));
        assertEquals("No matching settings", ((Preference) list().getItemAtPosition(0)).getTitle());
        assertTrue(page.navigation.back());
        assertEquals("", search.getText().toString());
        assertEquals(26, list().getCount());
    }

    /** A row with no summary used to carry the word "null" into its search text. */
    @Test public void aRowWithNoSummaryIsNotFoundByTheWordNull() {
        Preference row = page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key);
        row.setSummary(null);
        page.navigation.search("update checks null");
        assertEquals(1, list().getCount());
        assertEquals("No matching settings", ((Preference) list().getItemAtPosition(0)).getTitle());
        page.navigation.search("update checks");
        assertTrue("the row is still found by its title", contains(Settings.DISABLE_UPDATE_CHECKS.key));
    }

    /**
     * Search finds a backup or report row by its own summary, not by the line it shows while it
     * runs or the result it keeps afterwards. During an import the Export row read "Importing
     * settings", so a search for "Import settings" listed it under a count of one, and a row
     * searched by its own words went missing until the run was over.
     */
    @Test public void searchFindsARunningRowByItsOwnSummary() throws Exception {
        String file = new org.json.JSONObject().put("format", SettingsBackup.FORMAT).put("schema", SettingsBackup.SCHEMA)
                .put("settings", new org.json.JSONObject().put(Settings.HIDE_ADS.key, false)).toString();
        String loads = String.valueOf(page.findPreference("action_import_settings").getSummary());
        try (FailingStore store = FailingStore.holding()) {
            page.pendingImport = SettingsBackup.parse(file).toBundle();
            SettingsBackupPreference.showPreview(page);
            org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()
                    .getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
            assertTrue("the import never reached its commit", store.awaitHeld());
            assertEquals("Importing settings",
                    String.valueOf(page.findPreference("action_export_settings").getSummary()));

            page.navigation.search("import settings");
            assertTrue(contains("action_import_settings"));
            assertFalse("the Export row was found by the running line", contains("action_export_settings"));
            page.navigation.search(loads);
            assertTrue("the Import row was lost to the running line", contains("action_import_settings"));

            store.letGo();
            for (int round = 0; round < 3; round++) {
                app.hushtelegram.extension.shared.Utils.awaitBackgroundTasksForTests();
                ShadowLooper.idleMainLooper();
            }
        }
        assertEquals("Settings imported. 1 switch changed.\n" + loads,
                String.valueOf(page.findPreference("action_import_settings").getSummary()));
        page.navigation.search("settings imported switch changed");
        assertFalse("the Import row was found by its result line", contains("action_import_settings"));
        page.navigation.search(loads);
        assertTrue(contains("action_import_settings"));

        Preference report = page.findPreference("action_export_diagnostic_report");
        String resting = String.valueOf(report.getSummary());
        report.getOnPreferenceClickListener().onPreferenceClick(report);
        org.robolectric.Shadows.shadowOf(org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(0);
        assertEquals("Preparing the diagnostic report", String.valueOf(report.getSummary()));
        page.navigation.search("preparing the diagnostic report");
        assertFalse("the report row was found by the running line", contains("action_export_diagnostic_report"));
        page.navigation.search(resting);
        assertTrue("the report row was lost to the running line", contains("action_export_diagnostic_report"));
        app.hushtelegram.extension.shared.Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertEquals(resting, String.valueOf(report.getSummary()));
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
        // A page hands focus to its own name, and Back hands it to the row the page opened from,
        // so the place isn't lost.
        tap("section_Privacy");
        layout(dialog.getView());
        assertTrue(page.navigation.showing("Privacy"));
        assertEquals("Privacy", focusedTitle(a11y));
        assertTrue(page.navigation.back());
        layout(dialog.getView());
        assertFalse(page.navigation.showing("Privacy"));
        assertEquals("Privacy", focusedTitle(a11y));
        tap("section_About");
        layout(dialog.getView());
        assertTrue(page.navigation.showing("About"));
        assertEquals("About", focusedTitle(a11y));
        assertTrue(page.navigation.back());
        layout(dialog.getView());
        assertEquals("About", focusedTitle(a11y));
        // Back from Changed switches returns to the row that opened it.
        list().setSelection(titles().indexOf("Changed switches"));
        layout(dialog.getView());
        tap(SettingsNavigation.CHANGED);
        layout(dialog.getView());
        assertTrue(page.navigation.back());
        layout(dialog.getView());
        assertEquals("Changed switches", focusedTitle(a11y));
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

    @Test @Config(sdk = {28, 30, 33, 36})
    public void recreationKeepsTheOpenSectionAndSearchQuery() {
        page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key));
        recreate();
        assertTrue(contains(Settings.DISABLE_UPDATE_CHECKS.key));
        assertTrue(page.navigation.showing("Updates"));
        assertFalse(page.navigation.showing("Ads"));
        // Updates: Turn off Telegram's update checks, Check for new HushTelegram releases and Check now.
        assertEquals(3, sectionRows("Updates").size());
        findSearch(dialog.getView()).setText("update checks");
        recreate();
        assertEquals("update checks", findSearch(dialog.getView()).getText().toString());
        assertTrue(contains(Settings.DISABLE_UPDATE_CHECKS.key));
    }

    @Test public void bothBackPathsReturnHomeFromChangedSwitchesBeforeClosingTheDialog() {
        tap(SettingsNavigation.CHANGED);
        assertEquals("Changed switches", pageTitle().getText().toString());
        SettingsL10nTest.backOf(dialog).performClick();
        assertTrue(dialog.getDialog().isShowing());
        assertEquals(26, list().getCount());
        assertEquals("HushTelegram", pageTitle().getText().toString());
        tap(SettingsNavigation.CHANGED);
        dialog.getDialog().onBackPressed();
        assertTrue(dialog.getDialog().isShowing());
        assertEquals(26, list().getCount());
        // A section's page goes back to the main page first, and Back there closes the screen.
        page.navigation.navigate("About");
        android.app.Dialog shown = dialog.getDialog();
        shown.onBackPressed();
        assertTrue("Back from About closed the screen", shown.isShowing());
        assertEquals("", page.navigation.route());
        shown.onBackPressed();
        ShadowLooper.idleMainLooper();
        assertFalse("system Back left the dialog up", shown.isShowing());
        assertFalse(controller.get().isFinishing());

        // The toolbar's arrow on the home list closes it as well.
        dialog = SettingsL10nTest.show(controller.get());
        page = page(dialog);
        shown = dialog.getDialog();
        assertTrue(shown.isShowing());
        SettingsL10nTest.backOf(dialog).performClick();
        ShadowLooper.idleMainLooper();
        assertFalse("the toolbar's arrow left the dialog up", shown.isShowing());
        assertFalse(controller.get().isFinishing());
    }

    /**
     * The home page ends with Support HushTelegram, under Report a problem. A tap opens the Ko-fi page
     * in a browser of its own, and with no browser a tip names the address and Telegram keeps running.
     */
    @Test public void theHomePageEndsWithSupportWhichOpensKoFi() {
        Map<String, Object> before = savedValues();
        int last = list().getCount() - 1;
        Preference row = (Preference) list().getItemAtPosition(last);
        assertEquals(HushTelegramPreferenceFragment.SUPPORT, row.getKey());
        assertEquals("Support HushTelegram", String.valueOf(row.getTitle()));
        assertNull("the support row is its title alone", row.getSummary());
        assertEquals(SettingsNavigation.SUSPENDED, ((Preference) list().getItemAtPosition(last - 1)).getKey());
        assertTrue("Report a problem isn't over the bottom rows",
                position(SettingsNavigation.REPORT) < position(SettingsNavigation.LIST_TOGGLE));
        assertTrue(list().getAdapter().isEnabled(last));

        tap(HushTelegramPreferenceFragment.SUPPORT);
        android.content.Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(android.content.Intent.ACTION_VIEW, started.getAction());
        assertEquals("https://ko-fi.com/X8K126YVER", started.getDataString());
        assertTrue(started.hasCategory(android.content.Intent.CATEGORY_BROWSABLE));
        assertTrue("the page would open inside Telegram's task",
                (started.getFlags() & android.content.Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertNull(started.getComponent());
        assertEquals("the tap left the home page", last + 1, list().getCount());

        org.robolectric.shadows.ShadowApplication application =
                org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication());
        application.checkActivities(true);
        try {
            tap(HushTelegramPreferenceFragment.SUPPORT);
            assertEquals("Can't open the link. Go to " + L10n.isolate("ko-fi.com/X8K126YVER") + ".",
                    ShadowToast.getTextOfLatestToast());
            assertFalse(controller.get().isFinishing());
        } finally {
            application.checkActivities(false);
        }
        assertEquals(before, savedValues());
        assertEquals(26, list().getCount());
    }

    /**
     * The main page leads with the switch sections under their group names while nothing is
     * paused, the groups in the shared order, and the lock isn't on it (Matt, 2026-10-16).
     */
    @Test public void theHomePageLeadsWithTheSwitchSections() {
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.GroupLabel);
        assertEquals("section_Ads", ((Preference) list().getItemAtPosition(1)).getKey());
        List<String> groups = new ArrayList<>();
        for (int i = 0; i < list().getCount(); i++) {
            Object item = list().getItemAtPosition(i);
            if (item instanceof SettingsNavigation.GroupLabel) groups.add(String.valueOf(((Preference) item).getTitle()));
        }
        assertEquals(Arrays.asList("Privacy", "Content", "Media and storage", "Look", "App"), groups);
        assertFalse("a heading above the sections", titles().contains("Browse settings"));
        assertFalse(contains(SettingsNavigation.LOCK));
        assertEquals(26, list().getCount());
    }

    /** The lock sits on the Pause page under Pause, search finds it, and its row reads the lock's state as it's drawn. */
    @Test public void theLockSitsOnThePausePage() {
        page.navigation.navigate("Pause");
        assertTrue("the lock comes after Pause", position(BaseSettings.PAUSED.key) < position(SettingsNavigation.LOCK));
        Preference lock = page.findPreference(SettingsNavigation.LOCK);
        assertEquals("Lock HushTelegram settings", String.valueOf(lock.getTitle()));
        long[] now = {1_800_000_000_000L};
        SettingsLockForTests.handClocks(now);
        try {
            tap(SettingsNavigation.LOCK);
            assertEquals(SettingsLock.State.JUST_LOCKED, SettingsLock.state());
            assertEquals("Unlock now", String.valueOf(lock.getTitle()));
            now[0] += SettingsLock.QUICK_UNLOCK_MILLIS;
            assertEquals(SettingsLock.State.LOCKED, SettingsLock.state());
            assertEquals("Start unlock", String.valueOf(lock.getTitle()));
            View drawn = list().getAdapter().getView(position(SettingsNavigation.LOCK), null, list());
            assertEquals("Start unlock", String.valueOf(((android.widget.TextView) drawn.findViewById(android.R.id.title)).getText()));
            while (page.navigation.back()) { }
            page.navigation.search("start unlock");
            assertTrue("search lost the lock", contains(SettingsNavigation.LOCK));
        } finally {
            SettingsLockForTests.forget();
        }
    }

    /**
     * Settings look heads Look and feel, says which look is on, and a tap redraws every page in the
     * other one (#18). The choice is the screen's own.
     */
    @Test public void theSettingsLookRowSwitchesThePagesBetweenCardsAndPlainRows() throws Exception {
        int dp = Math.round(list().getResources().getDisplayMetrics().density);
        page.navigation.navigate("Look and feel");
        int at = position(SettingsNavigation.SETTINGS_LOOK);
        assertTrue("no Settings look row on Look and feel", at >= 0);
        for (int i = 0; i < at; i++) {
            Preference before = (Preference) list().getItemAtPosition(i);
            assertFalse("a switch came before Settings look", before instanceof android.preference.TwoStatePreference);
        }
        Preference look = (Preference) list().getItemAtPosition(at);
        assertEquals("Settings look", String.valueOf(look.getTitle()));
        assertEquals("Cards. Tap for plain rows.", String.valueOf(look.getSummary()));
        // Cards keep the text clear of the card's edge and its inset.
        assertEquals((ScreenColors.CARD_INSET + ScreenColors.CARD_TEXT) * dp,
                list().getAdapter().getView(position(Settings.AMOLED_BLACK.key), null, list()).getPaddingStart());

        tap(SettingsNavigation.SETTINGS_LOOK);
        assertTrue(SettingsNavigation.PLAIN_ROWS.savedValue());
        assertEquals("Plain rows. Tap for cards.", String.valueOf(look.getSummary()));
        assertTrue("the page left Look and feel", contains(Settings.AMOLED_BLACK.key));
        View plain = list().getAdapter().getView(position(Settings.AMOLED_BLACK.key), null, list());
        assertEquals(16 * dp, plain.getPaddingStart());
        assertTrue(plain.getBackground() instanceof android.graphics.drawable.RippleDrawable);

        page.navigation.search("plain rows");
        assertTrue("search lost the look row", contains(SettingsNavigation.SETTINGS_LOOK));
        page.navigation.search("");

        assertTrue("the look has to hold while paused", SettingsNavigation.PLAIN_ROWS.isKeptWhenPaused());
        assertFalse(SettingsBackup.create().contains(SettingsNavigation.PLAIN_ROWS.key));

        page.navigation.navigate("Look and feel");
        tap(SettingsNavigation.SETTINGS_LOOK);
        assertFalse(SettingsNavigation.PLAIN_ROWS.savedValue());
        assertEquals("Cards. Tap for plain rows.", String.valueOf(look.getSummary()));
        assertEquals((ScreenColors.CARD_INSET + ScreenColors.CARD_TEXT) * dp,
                list().getAdapter().getView(position(Settings.AMOLED_BLACK.key), null, list()).getPaddingStart());
    }

    private static final String LOCKED_NOTE = "Settings are locked. Tap Start unlock, then wait 24 hours.";

    /**
     * The settings lock (#17) sits on the Pause page. Locked, a switch, Reset to defaults, the status
     * card's Pause, the Pause switch, import and every chooser leave their setting as it is and say
     * why, while Resume, Debug logging, Export and the lock row itself still work.
     */
    @Test public void lockedEverySettingStaysAsItIsAndSaysWhy() {
        long[] now = {1_800_000_000_000L};
        SettingsLockForTests.handClocks(now);
        try {
            page.navigation.navigate("Pause");
            Preference lock = (Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK));
            assertEquals("Lock HushTelegram settings", String.valueOf(lock.getTitle()));
            assertEquals("Makes every setting here read-only. A tap within 10 min unlocks them again. After that, unlocking takes 24 hours.",
                    String.valueOf(lock.getSummary()));
            assertTrue("the lock row acts at once", ((HushTelegramPreferenceFragment.Row) lock).actsOnTap());
            tap(SettingsNavigation.LOCK);
            assertEquals("Settings locked. Changed your mind? Tap again within 10 min.", ShadowToast.getTextOfLatestToast());
            assertTrue(SettingsLock.locked());
            assertEquals("Unlock now", String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK))).getTitle()));
            now[0] += SettingsLock.QUICK_UNLOCK_MILLIS;
            assertEquals("Start unlock", String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK))).getTitle()));
            Map<String, Object> before = savedValues();

            // A switch, tapped on its page.
            assertTrue(page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)));
            ShadowToast.reset();
            tap(Settings.DISABLE_UPDATE_CHECKS.key);
            assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
            assertTrue(((SwitchPreference) page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)).isChecked());
            assertEquals(LOCKED_NOTE, ShadowToast.getTextOfLatestToast());
            while (page.navigation.back()) { }

            // Reset to defaults leaves a page as it is and offers no Undo.
            page.navigation.navigate("Privacy");
            ShadowToast.reset();
            tap(SettingsNavigation.RESET);
            assertEquals(LOCKED_NOTE, ShadowToast.getTextOfLatestToast());
            assertFalse("Reset offered Undo while locked", dialog.undoShown());
            while (page.navigation.back()) { }

            // The Pause switch turned on.
            page.navigation.navigate("Pause");
            ShadowToast.reset();
            tap(BaseSettings.PAUSED.key);
            assertFalse(BaseSettings.PAUSED.savedValue());
            assertEquals(LOCKED_NOTE, ShadowToast.getTextOfLatestToast());
            assertFalse(((SwitchPreference) page.findPreference(BaseSettings.PAUSED.key)).isChecked());

            // A pause set before the lock can still be taken back, by the switch or by Undo on the card.
            BaseSettings.PAUSED.save(true);
            page.refreshSwitches();
            tap(BaseSettings.PAUSED.key);
            assertFalse("Resume was turned down", BaseSettings.PAUSED.savedValue());
            BaseSettings.PAUSED.save(true);
            page.refreshSwitches();
            while (page.navigation.back()) { }
            page.navigation.restartChanged();
            list().setSelection(0);
            layout(dialog.getView());
            assertEquals("Undo", statusAction().getText().toString());
            statusAction().performClick();
            ShadowLooper.idleMainLooper();
            assertFalse("Undo on a pause was turned down", BaseSettings.PAUSED.savedValue());

            // Debug logging only changes what a report holds, so it flips either way.
            page.navigation.navigate("Diagnostics");
            assertFalse(BaseSettings.DEBUG.savedValue());
            tap(BaseSettings.DEBUG.key);
            assertTrue("Debug logging was turned down", BaseSettings.DEBUG.savedValue());
            tap(BaseSettings.DEBUG.key);
            assertFalse(BaseSettings.DEBUG.savedValue());
            while (page.navigation.back()) { }

            // Import is turned down before a file is picked. Export still saves one.
            page.navigation.navigate("Settings backup");
            org.robolectric.shadows.ShadowActivity activity = org.robolectric.Shadows.shadowOf(controller.get());
            ShadowToast.reset();
            tap("action_import_settings");
            assertNull("import opened a file picker", activity.getNextStartedActivityForResult());
            assertEquals(LOCKED_NOTE, ShadowToast.getTextOfLatestToast());
            tap("action_export_settings");
            org.robolectric.shadows.ShadowActivity.IntentForResult export = activity.getNextStartedActivityForResult();
            assertNotNull("export didn't open a file picker", export);
            assertEquals(android.content.Intent.ACTION_CREATE_DOCUMENT, export.intent.getAction());
            while (page.navigation.back()) { }

            // Every chooser: sticker and avatar size, recent stickers, the cache size, both download speed limits, IPv4 or IPv6, the chat list banner with its opacity and zoom, the font file, both filter lists, the title
            // emoji and title text, the translation service and language, the push app, Open a chat by ID, the proxy
            // lists, the V2Ray links and server, the device in Active sessions and the link preview rules. The background
            // picture row takes Android 13, so HushTelegramPreferenceFragmentTest tries it locked there.
            android.app.Dialog shown = org.robolectric.shadows.ShadowDialog.getLatestDialog();
            for (String key : Arrays.asList(HushTelegramPreferenceFragment.STICKER_SIZE_ROW, HushTelegramPreferenceFragment.STICKER_PANEL_ROW,
                    HushTelegramPreferenceFragment.RECENT_STICKERS_ROW, HushTelegramPreferenceFragment.CACHE_SIZE_ROW,
                    HushTelegramPreferenceFragment.WIFI_LIMIT_ROW, HushTelegramPreferenceFragment.MOBILE_LIMIT_ROW,
                    HushTelegramPreferenceFragment.IP_FIRST_ROW,
                    HushTelegramPreferenceFragment.AVATAR_SIZE_ROW,
                    HushTelegramPreferenceFragment.CHAT_LIST_BANNER_ROW, HushTelegramPreferenceFragment.BANNER_OPACITY_ROW,
                    HushTelegramPreferenceFragment.BANNER_ZOOM_ROW,
                    HushTelegramPreferenceFragment.FONT_FILE_ROW, FilterEditor.GROUPS,
                    FilterEditor.CHANNELS, TitleEmojiEditor.KEY, TitleEmojiEditor.TITLE_KEY, StorageFolderEditor.KEY, TranslateServiceEditor.KEY, TranslateTargetPicker.KEY,
                    UnifiedPushPicker.KEY, OpenByIdEditor.KEY, ProxyListsEditor.KEY, V2RayEditor.LINKS_KEY, V2RayEditor.SERVER_KEY,
                    SessionDeviceEditor.KEY, LinkPreviewRulesEditor.KEY, TextReplacementsEditor.KEY)) {
                Preference row = page.findPreference(key);
                assertNotNull(key, row);
                shown = org.robolectric.shadows.ShadowDialog.getLatestDialog();
                ShadowToast.reset();
                assertTrue(row.getOnPreferenceClickListener().onPreferenceClick(row));
                ShadowLooper.idleMainLooper();
                assertSame(key + " opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
                assertEquals(key, LOCKED_NOTE, ShadowToast.getTextOfLatestToast());
            }
            page.showStickerSizes(controller.get(), page.findPreference(HushTelegramPreferenceFragment.STICKER_SIZE_ROW));
            assertSame("sticker sizes opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
            page.showStickerPanelSizes(controller.get(), page.findPreference(HushTelegramPreferenceFragment.STICKER_PANEL_ROW));
            assertSame("sticker panel sizes opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
            page.showRecentStickerCounts(controller.get(), page.findPreference(HushTelegramPreferenceFragment.RECENT_STICKERS_ROW));
            assertSame("recent sticker counts opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
            page.showCacheSizes(controller.get(), page.findPreference(HushTelegramPreferenceFragment.CACHE_SIZE_ROW));
            assertSame("cache sizes opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
            page.showSpeedLimits(controller.get(), page.findPreference(HushTelegramPreferenceFragment.WIFI_LIMIT_ROW), Settings.DOWNLOAD_LIMIT_WIFI);
            assertSame("speed limits opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
            page.showAvatarSizes(controller.get(), page.findPreference(HushTelegramPreferenceFragment.AVATAR_SIZE_ROW));
            assertSame("avatar sizes opened while locked", shown, org.robolectric.shadows.ShadowDialog.getLatestDialog());
            // Every setting that was loaded when the lock went on holds what it held then.
            Map<String, Object> after = savedValues();
            after.keySet().retainAll(before.keySet());
            assertEquals(before, after);
        } finally {
            SettingsLockForTests.forget();
            BaseSettings.PAUSED.resetToDefault();
            BaseSettings.DEBUG.resetToDefault();
        }
    }

    /**
     * Start unlock waits 24 hours, which the row counts down and can cancel. Once the wait has run
     * the lock is off and a switch flips again.
     */
    @Test public void anUnlockWaitsADayCanBeCanceledAndThenLetsSwitchesChange() {
        long[] now = {1_800_000_000_000L};
        SettingsLockForTests.handClocks(now);
        try {
            page.navigation.navigate("Pause");
            tap(SettingsNavigation.LOCK);
            now[0] += SettingsLock.QUICK_UNLOCK_MILLIS;
            tap(SettingsNavigation.LOCK);
            assertEquals("Unlock started. Settings open in 24 hours unless you cancel.", ShadowToast.getTextOfLatestToast());
            Preference lock = (Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK));
            assertEquals("Cancel unlock", String.valueOf(lock.getTitle()));
            assertEquals("Settings unlock in 24 h 0 min. Tap to cancel and keep them locked.", String.valueOf(lock.getSummary()));

            // An hour on, the row and a turned-down switch both say how long is left.
            now[0] += 60 * 60 * 1000L;
            page.navigation.restartChanged();
            assertEquals("Settings unlock in 23 h 0 min. Tap to cancel and keep them locked.",
                    String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK))).getSummary()));
            assertTrue(page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)));
            tap(Settings.DISABLE_UPDATE_CHECKS.key);
            assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
            assertEquals("Settings are locked. They unlock in 23 h 0 min.", ShadowToast.getTextOfLatestToast());

            // Canceled, the settings stay locked however long passes.
            page.navigation.navigate("Pause");
            tap(SettingsNavigation.LOCK);
            assertEquals("Unlock canceled. Settings stay locked.", ShadowToast.getTextOfLatestToast());
            now[0] += 3 * SettingsLock.WAIT_MILLIS;
            page.navigation.restartChanged();
            assertEquals("Start unlock", String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK))).getTitle()));

            // Started again and left to run, the lock comes off and the switch flips.
            tap(SettingsNavigation.LOCK);
            now[0] += SettingsLock.WAIT_MILLIS;
            page.navigation.restartChanged();
            assertEquals("Lock HushTelegram settings",
                    String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK))).getTitle()));
            assertTrue(page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)));
            tap(Settings.DISABLE_UPDATE_CHECKS.key);
            assertFalse(Settings.DISABLE_UPDATE_CHECKS.savedValue());
        } finally {
            SettingsLockForTests.forget();
        }
    }

    /**
     * A lock tapped in a hurry (#23): for ten minutes the row reads Unlock now, a turned-down switch
     * says so, and the next tap takes the lock off at once so the switch flips again.
     */
    @Test public void aLockTappedInAHurryComesOffWithTheNextTap() {
        long[] now = {1_800_000_000_000L};
        SettingsLockForTests.handClocks(now);
        try {
            page.navigation.navigate("Pause");
            tap(SettingsNavigation.LOCK);
            now[0] += 3 * 60 * 1000L;
            page.navigation.restartChanged();
            Preference lock = (Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK));
            assertEquals("Unlock now", String.valueOf(lock.getTitle()));
            assertEquals("Locked just now. Tap within 7 min to unlock right away. After that, unlocking takes 24 hours.",
                    String.valueOf(lock.getSummary()));
            assertTrue(page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)));
            tap(Settings.DISABLE_UPDATE_CHECKS.key);
            assertTrue(Settings.DISABLE_UPDATE_CHECKS.savedValue());
            assertEquals("Settings are locked. Tap Unlock now within 7 min.", ShadowToast.getTextOfLatestToast());

            page.navigation.navigate("Pause");
            tap(SettingsNavigation.LOCK);
            assertEquals("Settings unlocked. They change as usual again.", ShadowToast.getTextOfLatestToast());
            assertEquals(SettingsLock.State.OFF, SettingsLock.state());
            assertEquals("Lock HushTelegram settings",
                    String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.LOCK))).getTitle()));
            assertTrue(page.navigation.open(page.findPreference(Settings.DISABLE_UPDATE_CHECKS.key)));
            tap(Settings.DISABLE_UPDATE_CHECKS.key);
            assertFalse(Settings.DISABLE_UPDATE_CHECKS.savedValue());
        } finally {
            SettingsLockForTests.forget();
            Settings.DISABLE_UPDATE_CHECKS.resetToDefault();
        }
    }

    /**
     * Changed switches lists the switches that aren't the way they started, a default-on one turned
     * off among them, each under its page's title. Flipping one there goes through its own row and
     * takes it off the page, a flip the lock turns down keeps it there, and the page comes back as it
     * was when the screen is recreated.
     */
    @Test public void changedSwitchesShowsWhatDiffersAndFlipsItBack() {
        List<String> home = titles();
        assertEquals("it sits just above Report a problem", home.indexOf("Report a problem") - 1, home.indexOf("Changed switches"));
        assertEquals("Every switch is the way it started.", changedLine());
        tap(SettingsNavigation.CHANGED);
        assertEquals("Changed switches", pageTitle().getText().toString());
        // Its page opens with its name, as a section's does.
        assertTrue(list().getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        assertEquals(Arrays.asList("Changed switches", "No changed switches"), titles());
        assertTrue(page.navigation.back());

        Settings.HIDE_ADS.save(false);
        Settings.REVEAL_SPOILERS.save(true);
        page.refreshSwitches();
        assertEquals("2 switches differ from how they started. Open to flip any of them back.", changedLine());
        tap(SettingsNavigation.CHANGED);
        assertEquals(new HashSet<>(Arrays.asList(Settings.HIDE_ADS.key, Settings.REVEAL_SPOILERS.key)), switchesShown());
        for (String key : switchesShown()) {
            int at = position(key);
            while (!(list().getItemAtPosition(at) instanceof PreferenceCategory)) at--;
            assertSame(key + " isn't under its page's title", page.findPreference(key).getParent(), list().getItemAtPosition(at));
        }

        tap(Settings.REVEAL_SPOILERS.key);
        assertFalse("the flip went through the row", Settings.REVEAL_SPOILERS.savedValue());
        assertEquals("a switch put back leaves the page", Collections.singleton(Settings.HIDE_ADS.key), switchesShown());

        recreate();
        assertEquals("Changed switches", pageTitle().getText().toString());
        assertEquals(Collections.singleton(Settings.HIDE_ADS.key), switchesShown());
        assertTrue(page.navigation.back());
        assertEquals("1 switch differs from how it started. Open to flip it back.", changedLine());

        long[] now = {1_800_000_000_000L};
        SettingsLockForTests.handClocks(now);
        try {
            page.navigation.navigate("Pause");
            tap(SettingsNavigation.LOCK);
            now[0] += SettingsLock.QUICK_UNLOCK_MILLIS;
            page.navigation.navigate("");
            tap(SettingsNavigation.CHANGED);
            ShadowToast.reset();
            tap(Settings.HIDE_ADS.key);
            assertEquals(LOCKED_NOTE, ShadowToast.getTextOfLatestToast());
            assertFalse(Settings.HIDE_ADS.savedValue());
            assertEquals("a flip turned down keeps the row", Collections.singleton(Settings.HIDE_ADS.key), switchesShown());
        } finally {
            SettingsLockForTests.forget();
        }
        assertTrue(page.navigation.back());
        assertTrue(contains(SettingsNavigation.CHANGED));
    }

    /** The line under the home page's Changed switches row. */
    private String changedLine() {
        return String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.CHANGED))).getSummary());
    }

    /** The keys of the switch rows the list shows now. */
    private Set<String> switchesShown() {
        Set<String> keys = new HashSet<>();
        for (int i = 0; i < list().getCount(); i++) {
            Object item = list().getItemAtPosition(i);
            if (item instanceof SwitchPreference) keys.add(((Preference) item).getKey());
        }
        return keys;
    }

    /** Report a problem opens GitHub's bug form in a browser with the versions and switches filled in. */
    @Test public void reportAProblemOpensAFilledInGitHubForm() throws Exception {
        Map<String, Object> before = savedValues();
        List<String> home = titles();
        assertEquals("Opens a GitHub report with your versions and settings filled in. Add what happened.",
                String.valueOf(((Preference) list().getItemAtPosition(position(SettingsNavigation.REPORT))).getSummary()));
        tap(SettingsNavigation.REPORT);
        android.content.Intent started = org.robolectric.Shadows.shadowOf(controller.get()).getNextStartedActivity();
        assertNotNull("nothing opened", started);
        assertEquals(android.content.Intent.ACTION_VIEW, started.getAction());
        assertTrue(started.hasCategory(android.content.Intent.CATEGORY_BROWSABLE));
        assertTrue((started.getFlags() & android.content.Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertNull(started.getComponent());
        String url = started.getDataString();
        assertTrue(url, url.startsWith("https://github.com/SysAdminDoc/HushTelegram/issues/new?template=bug_report.yml&"));
        assertTrue(url, url.length() <= app.hushtelegram.extension.shared.settings.preference.ReportProblem.MAX_LENGTH);
        String decoded = java.net.URLDecoder.decode(url, "UTF-8");
        assertTrue(decoded, decoded.contains("&versions=HushTelegram "));
        assertTrue(decoded, decoded.contains(" on Telegram "));
        assertTrue(decoded, decoded.contains("&device="));
        assertTrue(decoded, decoded.contains("What happened:"));
        assertTrue(decoded, decoded.contains("What I expected:"));
        // Hide ads starts on, Hide contacts on Telegram starts off.
        assertTrue(decoded, decoded.contains("&additional_context=Switches on: "));
        String switches = decoded.substring(decoded.indexOf("&additional_context=Switches on: "));
        assertTrue(switches, switches.contains("Hide ads"));
        assertFalse(switches, switches.contains("Hide contacts on Telegram"));
        assertEquals("the tap left the home page", home, titles());

        org.robolectric.shadows.ShadowApplication application =
                org.robolectric.Shadows.shadowOf(org.robolectric.RuntimeEnvironment.getApplication());
        application.checkActivities(true);
        try {
            tap(SettingsNavigation.REPORT);
            assertEquals("Can't open the link. Go to " + L10n.isolate("github.com/SysAdminDoc/HushTelegram") + ".",
                    ShadowToast.getTextOfLatestToast());
            assertFalse(controller.get().isFinishing());
        } finally {
            application.checkActivities(false);
        }
        assertEquals(before, savedValues());
    }

    // A window as short as the layouts below, 400 px, so the window's own layout leaves the home
    // list taller than the list and it doesn't snap back to the top.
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
            // A page sent to from the scrolled main page comes to its top.
            page.navigation.navigate("Pause");
            layout(dialog.getView(), 400);
            assertEquals(0, list().getFirstVisiblePosition());
            assertEquals(list().getPaddingTop(), list().getChildAt(0).getTop());
            list().scrollListBy(100);
            // Preference updates can arrive after navigation but before the next layout.
            page.navigation.navigate("Diagnostics");
            ((android.widget.BaseAdapter) page.getPreferenceScreen().getRootAdapter()).notifyDataSetChanged();
            layout(dialog.getView(), 400);
            assertEquals(0, list().getFirstVisiblePosition());
            assertEquals(list().getPaddingTop(), list().getChildAt(0).getTop());
            // Back goes to the main page where it was left.
            assertTrue(page.navigation.back());
            layout(dialog.getView(), 400);
            assertFalse(page.navigation.showing("Diagnostics"));
            assertEquals(homePosition, list().getFirstVisiblePosition());
            assertEquals(homeOffset, list().getChildAt(0).getTop());
            list().scrollListBy(60);
            layout(dialog.getView(), 400);
            int placePosition = list().getFirstVisiblePosition();
            int placeOffset = list().getChildAt(0).getTop();
            // A search takes the list to its top, and clearing it returns to the place it left.
            page.navigation.search("hide");
            layout(dialog.getView(), 400);
            assertEquals(0, list().getFirstVisiblePosition());
            assertEquals(list().getPaddingTop(), list().getChildAt(0).getTop());
            assertTrue(page.navigation.back());
            layout(dialog.getView(), 400);
            assertEquals(placePosition, list().getFirstVisiblePosition());
            assertEquals(placeOffset, list().getChildAt(0).getTop());
        } finally {
            org.robolectric.util.ReflectionHelpers.callInstanceMethod(root, "ensureTouchMode",
                    org.robolectric.util.ReflectionHelpers.ClassParameter.from(boolean.class, false));
        }
    }

    @Test public void visibleNavigationAndSearchKeepTheirAccessibilityRoles() {
        layout(dialog.getView());
        View feed = list().getChildAt(position("section_Ads") - list().getFirstVisiblePosition());
        android.view.accessibility.AccessibilityNodeInfo info = feed.createAccessibilityNodeInfo();
        // A section's row opens a page, so it's a button, and the group name over it is the heading.
        assertFalse("a section row is spoken as a heading", info.isHeading());
        assertEquals(android.widget.Button.class.getName(), info.getClassName());
        assertFalse(info.getActionList().contains(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND));
        View group = list().getChildAt(0);
        assertTrue("a group's name isn't a heading", group.createAccessibilityNodeInfo().isHeading());
        assertTrue(feed.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
        assertTrue(page.navigation.showing("Ads"));
        assertEquals("Hide ads", ((Preference) list().getItemAtPosition(position(SettingsNavigation.PAGE_PREFIX + "Ads") + 1)).getTitle());
        layout(dialog.getView());
        // The page's name sits in the bar, beside Back.
        View name = dialog.getView().findViewWithTag(SettingsDialog.PAGE_TITLE);
        assertEquals("Ads", ((TextView) name).getText().toString());
        assertTrue("the page's name isn't a heading", name.createAccessibilityNodeInfo().isHeading());
        assertTrue(page.navigation.back());
        assertFalse(page.navigation.showing("Ads"));
        findSearch(dialog.getView()).setText("Hide ads");
        layout(dialog.getView());
        View toggle = list().getChildAt(position(Settings.HIDE_ADS.key) - list().getFirstVisiblePosition());
        assertEquals(android.widget.Switch.class.getName(), toggle.createAccessibilityNodeInfo().getClassName());
        assertTrue(toggle.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
        assertFalse(Settings.HIDE_ADS.savedValue());
    }

    /**
     * The switches live in one application-wide store, and Telegram can hold several accounts. The
     * About row and both backup rows say so, and each shipped language's word for accounts finds
     * all three in search.
     */
    @Test public void theAccountScopeIsSearchableInEveryShippedLanguage() {
        String[][] languages = {{"en", null}, {"bg", "bg"}, {"de", "de"}, {"es", "es"}, {"in-rID", "in"}, {"it", "it"}, {"pt-rBR", "pt-rbr"}, {"ru", "ru"}, {"tr", "tr"}};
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
    public void switchDescriptionsUseTheRowWidthAndTheRowStillChangesTheSavedChoice() {
        page.navigation.navigate("Ads");
        layout(dialog.getView());
        // Behind the ? for most people, a description stays under its title for a screen reader.
        assertEquals(View.GONE, list().getChildAt(position(Settings.HIDE_ADS.key) - list().getFirstVisiblePosition())
                .findViewById(android.R.id.summary).getVisibility());
        android.view.accessibility.AccessibilityManager a11y = controller.get().getSystemService(android.view.accessibility.AccessibilityManager.class);
        org.robolectric.Shadows.shadowOf(a11y).setEnabled(true);
        org.robolectric.Shadows.shadowOf(a11y).setTouchExplorationEnabled(true);
        page.navigation.restartChanged();
        layout(dialog.getView());
        // The first switch under the Ads page's name.
        int at = position(Settings.HIDE_ADS.key);
        assertEquals(position(SettingsNavigation.PAGE_PREFIX + "Ads") + 1, at);
        View row = list().getChildAt(at - list().getFirstVisiblePosition());
        TextView summary = row.findViewById(android.R.id.summary);
        TextView title = row.findViewById(android.R.id.title);
        assertTrue("the switch must not narrow its explanation", summary.getWidth() > title.getWidth());
        assertEquals(row.getWidth() - row.getPaddingLeft() - row.getPaddingRight(), summary.getWidth());
        SwitchPreference preference = (SwitchPreference) list().getItemAtPosition(at);
        boolean previous = preference.isChecked();
        list().performItemClick(row, at, list().getItemIdAtPosition(at));
        ShadowLooper.idleMainLooper();
        assertEquals(!previous, preference.isChecked());
        assertEquals(!previous, Settings.HIDE_ADS.get());
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(sdk = 33)
    public void overviewActionKeepsItsFullTouchHeight() {
        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        recreate();
        layout(dialog.getView());
        View action = statusAction();
        int minimum = Math.round(48 * action.getResources().getDisplayMetrics().density);
        assertTrue("Resume touch target was clipped to the text column", action.getHeight() >= minimum);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderEveryPageAndSearchOffscreen() throws Exception {
        capture("00-overview");
        for (Preference section : page.sections()) {
            // A fresh window avoids reusing native renderer display lists from another bitmap.
            recreate();
            page.navigation.navigate(section.getTitle().toString());
            capture(section.getTitle().toString().toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", "-"));
        }
        recreate();
        for (String tool : new String[]{"Links", "Updates", "Ways in", "Pause", "Settings backup", "Diagnostics", "About"}) {
            page.navigation.navigate(tool);
        }
        capture("tool-sections");
        findSearch(dialog.getView()).setText("links");
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        capture("search-results");
        findSearch(dialog.getView()).setText("noSuchSetting987654");
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
        capture("search-empty");
        page.navigation.back();
        page.navigation.navigate("Diagnostics");
        Preference export = page.findPreference("action_export_diagnostic_report");
        export.getOnPreferenceClickListener().onPreferenceClick(export);
        AlertDialog report = (AlertDialog) org.robolectric.shadows.ShadowDialog.getLatestDialog();
        captureDialog("dialog-report", report);
        report.dismiss();
        page.navigation.navigate("Settings backup");
        page.pendingImport = SettingsBackup.parse("{\"format\":\"hushtelegram-settings\",\"schema\":1,\"settings\":{\"hushtelegram_hide_ads\":false}}").toBundle();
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
     * Brazilian Portuguese runs longer than English. Every page still wraps its
     * whole text at twice the text size, and the table is the one on screen.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "pt-rBR-w390dp-h844dp-night-xhdpi")
    public void brazilianPortuguesePagesKeepTheirCompleteText() throws Exception {
        assertEquals("Lista de conversas", String.valueOf(page.sections().get(1).getTitle()));
        assertEquals("Privacidade", String.valueOf(page.sections().get(6).getTitle()));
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
            page.navigation.navigate("Pause");
            capture("pt-br-large-pause");
        } finally {
            org.robolectric.RuntimeEnvironment.setFontScale(1f);
        }
    }

    /**
     * German at twice the text size broke its compounds at whichever letter filled the line
     * (S22, 2026-10-30). Every title and summary on every page hyphenates as German.
     */
    @Test @Config(sdk = 36, qualifiers = "de-w390dp-h844dp-night-xhdpi")
    public void germanRowsHyphenateAsGerman() {
        Set<String> checked = new HashSet<>();
        for (Preference section : page.sections()) {
            assertTrue(page.navigation.open(section));
            for (int i = 0; i < list().getCount(); i++) {
                View row = list().getAdapter().getView(i, null, list());
                for (int id : new int[]{android.R.id.title, android.R.id.summary}) {
                    TextView text = row.findViewById(id);
                    if (text == null || text.getText().length() == 0) continue;
                    String label = String.valueOf(text.getText());
                    assertEquals(label, android.text.Layout.HYPHENATION_FREQUENCY_NORMAL, text.getHyphenationFrequency());
                    assertEquals(label, "de", text.getTextLocale().getLanguage());
                    checked.add(label);
                }
            }
        }
        assertTrue("only " + checked.size() + " texts", checked.size() > 150);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void recoveryKeepsRetryAndBackVisible() throws Exception {
        dialog.dismiss();
        controller.get().getFragmentManager().executePendingTransactions();
        HushTelegramPreferenceFragment.failNextInitialization = new IllegalStateException("render recovery");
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
        invalidateTree(root);
        Bitmap image = Bitmap.createBitmap(780, height, Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(image));
        try (FileOutputStream out = new FileOutputStream(new File(folder, name + ".png"))) {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        image.recycle();
    }

    private static void invalidateTree(View view) {
        view.invalidate();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) invalidateTree(group.getChildAt(i));
        }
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
        dialog = (SettingsDialog) controller.get().getFragmentManager().findFragmentByTag("hushtelegram_settings");
        assertNotNull(dialog);
        page = page(dialog);
    }

    private static HushTelegramPreferenceFragment page(SettingsDialog dialog) {
        return (HushTelegramPreferenceFragment) dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
    }

    private ListView list() { return dialog.getView().findViewById(android.R.id.list); }

    /** The line under a home row, or null when it has none. */
    private String homeLine(String id) {
        for (int i = 0; i < list().getCount(); i++) {
            Object item = list().getItemAtPosition(i);
            if (item instanceof Preference && ("section_" + id).equals(((Preference) item).getKey())) {
                CharSequence summary = ((Preference) item).getSummary();
                return summary == null ? null : summary.toString();
            }
        }
        throw new AssertionError("no home row for " + id);
    }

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

    private static void resetWays() {
        for (app.hushtelegram.extension.shared.settings.BooleanSetting way : SettingsRoutes.all()) way.resetToDefault();
    }

    /** The four ways in sit together on one section, each a switch, all on until changed (#29). */
    @Test public void waysInHasFourSwitchesAllOn() {
        page.navigation.navigate("Ways in");
        for (app.hushtelegram.extension.shared.settings.BooleanSetting way : SettingsRoutes.all()) {
            assertTrue(way.key + " isn't a visible row", position(way.key) >= 0);
            Preference row = page.findPreference(way.key);
            assertTrue(row instanceof SwitchPreference);
            assertTrue(way.key + " starts off", ((SwitchPreference) row).isChecked());
        }
    }

    /** A way can go off while another is on, and the last one on can't: the switch stays on and a toast says why. */
    @Test public void theLastWayInStaysOn() {
        try {
            page.navigation.navigate("Ways in");
            tap(SettingsRoutes.TITLE_PRESS.key);
            tap(SettingsRoutes.SIDE_MENU_ROW.key);
            tap(SettingsRoutes.SHORTCUT.key);
            assertFalse(SettingsRoutes.TITLE_PRESS.savedValue());
            assertFalse(SettingsRoutes.SIDE_MENU_ROW.savedValue());
            assertFalse(SettingsRoutes.SHORTCUT.savedValue());
            ShadowToast.reset();
            tap(SettingsRoutes.SETTINGS_ROW.key);
            assertTrue("the last way was turned off", SettingsRoutes.SETTINGS_ROW.savedValue());
            assertTrue(((SwitchPreference) page.findPreference(SettingsRoutes.SETTINGS_ROW.key)).isChecked());
            assertEquals("Keep one way into HushTelegram settings", ShadowToast.getTextOfLatestToast());
            // Another can come back on, and then the first can go.
            tap(SettingsRoutes.TITLE_PRESS.key);
            assertTrue(SettingsRoutes.TITLE_PRESS.savedValue());
            tap(SettingsRoutes.SETTINGS_ROW.key);
            assertFalse(SettingsRoutes.SETTINGS_ROW.savedValue());
        } finally {
            resetWays();
        }
    }

    /** The lock holds the four switches like the rest of the screen, so the ways that are on stay on. */
    @Test public void theLockHoldsTheWaysInSwitches() {
        long[] now = {1_800_000_000_000L};
        SettingsLockForTests.handClocks(now);
        try {
            page.navigation.navigate("Ways in");
            assertTrue(SettingsLock.lock());
            assertTrue(SettingsLock.refuses());
            tap(SettingsRoutes.TITLE_PRESS.key);
            assertTrue("the lock let a way go off", SettingsRoutes.TITLE_PRESS.savedValue());
            assertTrue(SettingsRoutes.titlePress());
            assertTrue(SettingsRoutes.settingsRow());
            assertTrue(SettingsRoutes.sideMenuRow());
            assertTrue(SettingsRoutes.shortcut());
        } finally {
            SettingsLockForTests.forget();
            resetWays();
        }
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
