/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.SwitchPreference;
import android.util.SparseBooleanArray;
import android.widget.ListView;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.telegram.misc.AppPasscodeForTests;
import app.hushtelegram.extension.telegram.misc.DuressWipe;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The settings page shows what's saved. Pause turns the features off and leaves every saved choice
 * as it is, so the page reads the same then, and an import changes the choices under a page that's open.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class SavedChoicesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** The one row that's there to say whether HushTelegram is paused. */
    private static final List<String> STATUS_CARD = Arrays.asList("HushTelegram is on", "HushTelegram is paused");

    private Map<Setting<?>, Runnable> picks;

    @Before public void everyPatchIsIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        picks = SettingsPicks.all();
        PauseForTests.resume();
    }

    @After public void restore() {
        PauseForTests.resume();
        PatchFamily.inBuildForTests = null;
        AppPasscodeForTests.restore();
        for (Setting<?> choice : picks.keySet()) choice.resetToDefault();
        for (Setting<?> each : carried()) each.resetToDefault();
        for (Setting<?> each : new Setting<?>[]{Settings.DURESS_ACTION, Settings.HIDDEN_CHATS, Settings.HIDDEN_CHATS_PASSCODE,
                Settings.HIDE_ACCOUNTS, Settings.HIDDEN_ACCOUNTS_LOCK}) each.resetToDefault();
        AbstractPreferenceFragment.restartPending.clear();
    }

    @Test public void everyRowSaysTheSameWhilePaused() {
        pickEverything();
        fillTheLists();
        Settings.DURESS_ACTION.save(DuressWipe.DELETE_ALL);
        Map<String, String> before = rowTexts();
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertSameTexts(before, rowTexts());
    }

    /** An import writes the choices while the page is up, and tells it to look again. */
    @Test public void aPageLeftOpenShowsWhatAnImportBrought() {
        Map<String, String> open = new TreeMap<>();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            for (Map.Entry<Setting<?>, Runnable> pick : picks.entrySet()) {
                if (carried().contains(pick.getKey())) pick.getValue().run();
            }
            fillTheLists();
            for (Setting<?> each : carried()) {
                assertNotEquals(each.key + " has nothing to try", each.defaultValue, each.savedValue());
            }
            page.refreshSwitches();
            ShadowLooper.idleMainLooper();
            collect(page.getPreferenceScreen(), open);
        }
        assertSameTexts(rowTexts(), open);
    }

    /** Every choice, list and text a settings file brings, its switches aside. */
    private static Set<Setting<?>> carried() {
        Set<Setting<?>> carried = new LinkedHashSet<>(SettingsBackup.NUMBERS);
        carried.addAll(SettingsBackup.TEXTS);
        carried.addAll(SettingsBackup.FILTER_LISTS);
        return carried;
    }

    /** What's typed or picked by hand, so it's no choice from a list. */
    private static void fillTheLists() {
        Settings.IGNORED_USERS.save("5,6");
        Settings.IGNORED_IN_GROUPS.save("-7:8");
        Settings.HIDDEN_VOICES.save("-7:9");
        Settings.HIDDEN_PROFILE_PICTURES.save("7:42");
        Settings.PICKED_FILTERS.save("s\t5\tCat\nf\t-6\tNews");
        Settings.MESSAGE_FILTERS_GROUPS.save("giveaway");
        Settings.MESSAGE_FILTERS_CHANNELS.save("giveaway\ncasino");
        Settings.TITLE_EMOJI.save("*");
        Settings.CHAT_LIST_TITLE_TEXT.save("Chats");
        Settings.STORAGE_FOLDER_NAME.save("Mine");
        Settings.LINK_PREVIEW_RULE_LIST.save("x.com -> fixupx.com");
        Settings.TEXT_REPLACEMENT_LIST.save("omw -> On my way");
        Settings.TRANSLATE_TYPED_TARGET.save("de");
        Settings.LOCAL_NAME_LIST.save("5\tSam");
        Settings.KEPT_REMOVED_CHATS.save("-1001234567890,-42");
        Settings.READ_AS_TEXT_LANGUAGE.save("de-DE");
        Settings.DELETED_MARK.save("gone");
        Settings.EDITED_MARK.save("changed");
    }

    private static void assertSameTexts(Map<String, String> expected, Map<String, String> actual) {
        List<String> changed = new ArrayList<>();
        for (Map.Entry<String, String> row : expected.entrySet()) {
            String now = actual.get(row.getKey());
            if (!row.getValue().equals(now)) changed.add(row.getKey() + "\n    should be " + row.getValue() + "\n    is        " + now);
        }
        assertEquals("a row doesn't show what's saved", "", String.join("\n", changed));
        assertEquals(expected.keySet(), actual.keySet());
    }

    @Test public void everyListOpensOnTheSavedChoiceWhilePaused() {
        pickEverything();
        Settings.DURESS_ACTION.save(DuressWipe.DELETE_ALL);
        Map<String, String> before = tickedInLists();
        assertTrue("only these lists opened: " + before.keySet(), before.size() > 15);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(before, tickedInLists());
    }

    /** The passcode guards this page whether or not the features run, or pausing would be the way round it. */
    @Test public void pausingIsNoWayRoundThePasscode() {
        AppPasscodeForTests.use("2468");
        Settings.HIDDEN_CHATS.save(true);
        Settings.HIDDEN_CHATS_PASSCODE.save(true);
        Settings.HIDE_ACCOUNTS.save(true);
        Settings.HIDDEN_ACCOUNTS_LOCK.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            for (String key : new String[]{HushTelegramPreferenceFragment.HIDDEN_CHATS_ROW,
                    HushTelegramPreferenceFragment.HIDDEN_ACCOUNTS_ROW}) {
                Preference row = page.findPreference(key);
                assertEquals("Locked with your Telegram passcode.", String.valueOf(row.getSummary()));
                assertAsksForThePasscode(key, () -> row.getOnPreferenceClickListener().onPreferenceClick(row));
            }
            for (Setting<?> each : new Setting<?>[]{Settings.HIDDEN_CHATS, Settings.HIDDEN_CHATS_PASSCODE,
                    Settings.HIDE_ACCOUNTS, Settings.HIDDEN_ACCOUNTS_LOCK}) {
                SwitchPreference row = (SwitchPreference) page.findPreference(each.key);
                assertAsksForThePasscode(each.key, () -> assertFalse(each.key + " went off without the passcode",
                        row.getOnPreferenceChangeListener().onPreferenceChange(row, false)));
            }
            assertFalse("Reset to defaults would turn it off",
                    HushTelegramPreferenceFragment.resettable(page.findPreference(Settings.HIDDEN_CHATS.key)));
            assertFalse("Reset to defaults would turn it off",
                    HushTelegramPreferenceFragment.resettable(page.findPreference(Settings.HIDE_ACCOUNTS.key)));
        }
    }

    private static void assertAsksForThePasscode(String what, Runnable tap) {
        ShadowDialog.reset();
        tap.run();
        ShadowLooper.idleMainLooper();
        Dialog prompt = ShadowDialog.getLatestDialog();
        assertNotNull(what + " opened nothing", prompt);
        assertNotNull(what + " didn't ask for the passcode", prompt.findViewById(android.R.id.edit));
        prompt.dismiss();
    }

    private void pickEverything() {
        assertEquals("a choice has no pick to try",
                new HashSet<>(HushTelegramPreferenceFragment.resettableChoices().values()), picks.keySet());
        for (Runnable pick : picks.values()) pick.run();
    }

    /** Each row's text, under its key or, without one, its title. */
    private static Map<String, String> rowTexts() {
        Map<String, String> texts = new TreeMap<>();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            collect(pageOf(controller).getPreferenceScreen(), texts);
        }
        return texts;
    }

    private static void collect(PreferenceGroup group, Map<String, String> texts) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) {
                collect((PreferenceGroup) row, texts);
                continue;
            }
            String name = row.hasKey() ? row.getKey() : String.valueOf(row.getTitle());
            if (!STATUS_CARD.contains(name)) texts.put(name, row.getTitle() + ": " + row.getSummary());
        }
    }

    /** What's ticked as each choice's list opens, for the ones that open a list. */
    private static Map<String, String> tickedInLists() {
        Map<String, String> ticked = new TreeMap<>();
        List<String> keys = new ArrayList<>(HushTelegramPreferenceFragment.resettableChoices().keySet());
        keys.add(HushTelegramPreferenceFragment.DURESS_ACTION_ROW);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            for (String key : keys) {
                Preference row = page.findPreference(key);
                assertNotNull("no row for " + key, row);
                ShadowAlertDialog.reset();
                row.getOnPreferenceClickListener().onPreferenceClick(row);
                ShadowLooper.idleMainLooper();
                AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
                ListView list = dialog == null ? null : dialog.getListView();
                if (list != null && list.getChoiceMode() != ListView.CHOICE_MODE_NONE) ticked.put(key, ticks(list));
                if (dialog != null) dialog.dismiss();
            }
        }
        return ticked;
    }

    private static String ticks(ListView list) {
        SparseBooleanArray checked = list.getCheckedItemPositions();
        List<Integer> on = new ArrayList<>();
        for (int i = 0; i < list.getCount(); i++) if (checked != null && checked.get(i)) on.add(i);
        return on.toString();
    }

    private static HushTelegramPreferenceFragment pageOf(ActivityController<Activity> controller) {
        HushTelegramPreferenceFragment page = new HushTelegramPreferenceFragment();
        controller.get().getFragmentManager().beginTransaction().add(android.R.id.content, page).commitNow();
        return page;
    }
}
