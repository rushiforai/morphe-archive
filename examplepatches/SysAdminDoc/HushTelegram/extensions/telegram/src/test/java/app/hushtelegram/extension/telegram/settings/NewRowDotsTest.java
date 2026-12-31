/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 9aecf67 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.*;

import android.app.Activity;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.text.Spanned;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ListView;
import android.widget.TextView;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.PauseForTests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;

/**
 * The dot on a switch this build added, and on the main page's row, tile and chip of the section
 * that holds it (#96). It stays three days from the first time the phone shows the switch, and goes
 * for good once the switch is flipped (#167).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w390dp-h844dp-night-xhdpi")
@SuppressWarnings("deprecation")
public class NewRowDotsTest {
    /** A fixed day for the dots' clock, so the three days are counted from a known start. */
    private static final long START = 1_800_000_000_000L;
    private static final long HOUR = 60L * 60 * 1000;
    private static final long DAY = NewRowDots.DAY;

    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private ActivityController<Activity> controller;
    private SettingsDialog dialog;
    private HushTelegramPreferenceFragment page;

    @Before public void open() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PauseForTests.resume();
        NewRowDots.nowForTests = START;
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        show();
    }

    @After public void close() {
        controller.close();
        NewRowDots.nowForTests = 0;
        PatchFamily.inBuildForTests = null;
        PauseForTests.resume();
    }

    @Test public void aFreshInstallShowsNoDotAndCountsEverySectionRowSeen() {
        for (Preference section : headed()) assertFalse(dotted(heading(section)));
        Set<String> seen = seen();
        assertTrue(seen.contains(Settings.REVEAL_SPOILERS.key));
        assertTrue(seen.contains(Settings.HIDE_ADS.key));
        // Only saved settings count: a section heading is no setting.
        for (String key : seen) assertFalse(key, key.startsWith("section_"));
    }

    @Test public void aNewSwitchKeepsItsDotsForThreeDaysFromTheFirstTimeItShows() {
        String key = Settings.REVEAL_SPOILERS.key;
        reopenWithUnseen(key);
        PreferenceCategory holder = holder(key);
        String id = holder.getTitle().toString();

        // On the main page: the section's row has the dot, read aloud after its name, and no other row does.
        View head = heading(holder);
        assertTrue(dotted(head));
        TextView title = head.findViewById(android.R.id.title);
        assertEquals(holder.getTitle() + ", New", String.valueOf(title.getContentDescription()));
        assertEquals(holder.getTitle().toString(), NewRowDots.plain(title.getText()).toString());
        for (Preference section : headed()) {
            if (section != holder) assertFalse(section.getTitle() + " has a dot", dotted(heading(section)));
        }
        // The switch itself hasn't shown yet, so its days haven't started.
        assertEquals(0L, foundAt(key));

        // Its page: the dot sits on the new switch, and only that switch, and its three days start.
        assertTrue(page.navigation.open(page.findPreference(key)));
        assertTrue(page.navigation.showing(id));
        assertEquals(-1, position("section_" + id));
        assertTrue(dotted(row(key)));
        assertEquals(START, foundAt(key));
        for (int i = 0; i < holder.getPreferenceCount(); i++) {
            String other = holder.getPreference(i).getKey();
            if (other != null && !other.equals(key) && position(other) >= 0) assertFalse(other, dotted(row(other)));
        }

        // A search lists rows from everywhere, so it shows no dots and changes nothing.
        page.navigation.search("spoiler");
        ShadowLooper.idleMainLooper();
        assertTrue(position(key) >= 0);
        assertFalse(dotted(row(key)));
        page.navigation.search("");
        ShadowLooper.idleMainLooper();
        assertTrue(dotted(row(key)));

        // Back on the main page the same day, the dot is still on the section's row, so it can be found again.
        NewRowDots.nowForTests = START + HOUR;
        back();
        assertTrue(page.navigation.showing(""));
        assertTrue(dotted(heading(holder)));
        assertFalse(seen().contains(key));

        // Two days on, in the settings opened again: on the row and on the switch, still counted from the first day.
        NewRowDots.nowForTests = START + 2 * DAY;
        reopen();
        assertTrue(dotted(heading(holder)));
        assertTrue(page.navigation.open(page.findPreference(key)));
        assertTrue(dotted(row(key)));
        assertEquals(START, foundAt(key));
        back();

        // A moment short of three days it's there; at three days it's gone, and the switch counts seen.
        NewRowDots.nowForTests = START + 3 * DAY - 1;
        reopen();
        assertTrue(dotted(heading(holder)));
        NewRowDots.nowForTests = START + 3 * DAY;
        reopen();
        assertFalse(dotted(heading(holder)));
        assertTrue(seen().contains(key));
        assertFalse(store().contains(NewRowDots.FOUND + key));
        assertTrue(page.navigation.open(page.findPreference(key)));
        assertFalse(dotted(row(key)));
    }

    @Test public void closingTheSettingsWithThePageOpenStartsItsDays() {
        String key = Settings.HIDE_ADS.key;
        reopenWithUnseen(key);
        assertTrue(page.navigation.open(holder(key)));
        reopen();
        assertEquals(START, foundAt(key));
        assertFalse(seen().contains(key));
        assertTrue(dotted(heading(holder(key))));
        NewRowDots.nowForTests = START + 3 * DAY;
        reopen();
        assertTrue(seen().contains(key));
        assertFalse(dotted(heading(holder(key))));
    }

    @Test public void flippingANewSwitchTakesItsDotsAwayForGood() {
        String key = Settings.REVEAL_SPOILERS.key;
        reopenWithUnseen(key);
        PreferenceCategory holder = holder(key);
        assertTrue(page.navigation.open(page.findPreference(key)));
        assertTrue(dotted(row(key)));
        assertFalse(Settings.REVEAL_SPOILERS.get());

        tap(key);
        assertTrue(Settings.REVEAL_SPOILERS.get());
        assertTrue(seen().contains(key));
        assertFalse(store().contains(NewRowDots.FOUND + key));
        assertFalse(dotted(row(key)));

        // Flipping it back doesn't bring the dot back, here or on the main page, the same day or later.
        tap(key);
        assertFalse(Settings.REVEAL_SPOILERS.get());
        assertFalse(dotted(row(key)));
        back();
        assertFalse(dotted(heading(holder)));
        reopen();
        assertFalse(dotted(heading(holder)));
    }

    @Test public void aSwitchFirstShownLaterGetsThreeDaysOfItsOwn() {
        String early = Settings.HIDE_ADS.key;
        String late = Settings.REVEAL_SPOILERS.key;
        reopenWithUnseen(early, late);
        PreferenceCategory earlyPage = holder(early);
        PreferenceCategory latePage = holder(late);
        assertNotSame(earlyPage, latePage);

        // Day 0: only the first one's page is visited.
        assertTrue(page.navigation.open(page.findPreference(early)));
        assertTrue(dotted(row(early)));
        back();
        assertEquals(START, foundAt(early));
        assertEquals(0L, foundAt(late));

        // Day 2: the other one shows for the first time.
        NewRowDots.nowForTests = START + 2 * DAY;
        reopen();
        assertTrue(page.navigation.open(page.findPreference(late)));
        assertTrue(dotted(row(late)));
        back();
        assertEquals(START + 2 * DAY, foundAt(late));

        // Day 3: the first one's days are over, the other one's aren't.
        NewRowDots.nowForTests = START + 3 * DAY;
        reopen();
        assertFalse(dotted(heading(earlyPage)));
        assertTrue(dotted(heading(latePage)));

        // Day 5: both are gone.
        NewRowDots.nowForTests = START + 5 * DAY;
        reopen();
        assertFalse(dotted(heading(latePage)));
        assertTrue(seen().contains(early));
        assertTrue(seen().contains(late));
    }

    @Test public void anOlderBuildsSeenListStaysSeenAndOnlyWhatItNeverListedIsNew() {
        // A file from before the days came: the seen list alone, with one switch this build added missing from it.
        String key = Settings.REVEAL_SPOILERS.key;
        Set<String> before = seen();
        assertTrue(before.remove(key));
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        store().edit().clear().putStringSet(NewRowDots.SEEN, before).commit();
        show();

        PreferenceCategory holder = holder(key);
        for (Preference section : headed()) {
            assertEquals(section.getTitle().toString(), section == holder, dotted(heading(section)));
        }
        // Nothing it listed starts a count of its own, so a visit to every page shows one dot.
        for (Preference section : page.sections()) {
            assertTrue(page.navigation.open(section));
            ListView list = list();
            for (int i = 0; i < list.getCount(); i++) {
                Preference row = (Preference) list.getItemAtPosition(i);
                if (row.getKey() == null || !before.contains(row.getKey())) continue;
                assertFalse(row.getKey(), dotted(list.getAdapter().getView(i, null, list)));
            }
            back();
        }
        for (String name : store().getAll().keySet()) {
            if (name.startsWith(NewRowDots.FOUND)) assertEquals(NewRowDots.FOUND + key, name);
        }
        assertEquals(before, withoutKey(seen(), key));
    }

    @Test public void theCategorysTileCarriesTheDotAndItsTabDoesNot() {
        String key = Settings.REVEAL_SPOILERS.key;
        reopenWithUnseen(key);
        PreferenceCategory holder = holder(key);
        String id = holder.getTitle().toString();

        // The grid: the tile of the section holding the new switch, read aloud with "New", and no other.
        page.navigation.showAsGrid(true);
        ShadowLooper.idleMainLooper();
        View grid = row(CategoryGrid.KEY);
        for (Preference section : page.sections()) {
            View tile = CategoryGrid.tileOf(grid, section.getTitle().toString());
            if (tile == null) continue;
            assertEquals(section.getTitle().toString(), section == holder, dotted(tile));
        }
        View tile = CategoryGrid.tileOf(grid, id);
        assertNotNull(tile);
        AccessibilityNodeInfo info = AccessibilityNodeInfo.obtain();
        tile.onInitializeAccessibilityNodeInfo(info);
        assertTrue(String.valueOf(info.getContentDescription()),
                String.valueOf(info.getContentDescription()).startsWith(holder.getTitle() + ", New"));
        page.navigation.showAsGrid(false);
        ShadowLooper.idleMainLooper();

        // Another page's tabs go by their names alone (the 2026-12-28 redesign): no dot on the
        // holder's tab either.
        Preference other = null;
        for (Preference section : page.sections()) {
            if (section != holder && ((PreferenceCategory) section).getPreferenceCount() > 0) {
                other = section;
                break;
            }
        }
        assertNotNull(other);
        assertTrue(page.navigation.open(other));
        View strip = dialog.getView().findViewWithTag(CategoryStrip.TAG);
        assertNotNull(strip);
        View chip = strip.findViewWithTag(CategoryStrip.CHIP + id);
        assertNotNull("no tab for " + id, chip);
        assertFalse(dotted(chip));
        assertFalse(dotted(strip.findViewWithTag(CategoryStrip.CHIP + other.getTitle())));

        // Its tab opens the page, where the switch has the dot.
        assertTrue(chip.performClick());
        ShadowLooper.idleMainLooper();
        assertTrue(page.navigation.showing(id));
        assertTrue(dotted(row(key)));
        assertFalse(dotted(strip.findViewWithTag(CategoryStrip.CHIP + id)));
    }

    @Test public void theLongListShowsTheDotAndStartsItsDays() {
        String key = Settings.REVEAL_SPOILERS.key;
        reopenWithUnseen(key);
        page.navigation.showAsList(true);
        ShadowLooper.idleMainLooper();
        assertTrue(dotted(row(key)));
        assertEquals(START, foundAt(key));
        page.navigation.showAsList(false);
        ShadowLooper.idleMainLooper();
    }

    @Test public void aStartAheadOfTheClockStartsAgainWhenTheSwitchShows() {
        String key = Settings.REVEAL_SPOILERS.key;
        Set<String> seen = seen();
        assertTrue(seen.remove(key));
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        store().edit().putStringSet(NewRowDots.SEEN, seen).putLong(NewRowDots.FOUND + key, START + 10 * DAY).commit();
        show();
        assertTrue(dotted(heading(holder(key))));
        assertTrue(page.navigation.open(page.findPreference(key)));
        assertTrue(dotted(row(key)));
        assertEquals(START, foundAt(key));
    }

    @Test public void aStoredValueOfAnotherKindStartsOverWithNoDots() {
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        store().edit().clear().putString(NewRowDots.SEEN, "not a set").commit();
        show();
        for (Preference section : headed()) assertFalse(dotted(heading(section)));
    }

    private void reopenWithUnseen(String... keys) {
        Set<String> seen = seen();
        for (String key : keys) assertTrue(key, seen.remove(key));
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        store().edit().putStringSet(NewRowDots.SEEN, seen).commit();
        show();
    }

    private void reopen() {
        dialog.dismissAllowingStateLoss();
        ShadowLooper.idleMainLooper();
        show();
    }

    private void show() {
        dialog = SettingsL10nTest.show(controller.get());
        page = SettingsL10nTest.pageOf(dialog);
    }

    private void back() {
        SettingsL10nTest.backOf(dialog).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(page.navigation.showing(""));
    }

    private void tap(String key) {
        int at = position(key);
        assertTrue("no visible row " + key, at >= 0);
        View row = list().getAdapter().getView(at, null, list());
        assertTrue(list().performItemClick(row, at, list().getAdapter().getItemId(at)));
        ShadowLooper.idleMainLooper();
    }

    private static SharedPreferences store() {
        return RuntimeEnvironment.getApplication().getSharedPreferences(NewRowDots.FILE, 0);
    }

    private static Set<String> seen() {
        return new HashSet<>(store().getStringSet(NewRowDots.SEEN, new HashSet<>()));
    }

    private static Set<String> withoutKey(Set<String> keys, String key) {
        Set<String> rest = new HashSet<>(keys);
        rest.remove(key);
        return rest;
    }

    private static long foundAt(String key) {
        return store().getLong(NewRowDots.FOUND + key, 0L);
    }

    /** The sections with a row on the main page. */
    private java.util.List<Preference> headed() {
        java.util.List<Preference> shown = new java.util.ArrayList<>();
        for (Preference section : page.sections()) {
            if (position("section_" + section.getTitle()) >= 0) shown.add(section);
        }
        assertFalse(shown.isEmpty());
        return shown;
    }

    private PreferenceCategory holder(String key) {
        Preference row = page.findPreference(key);
        assertNotNull(key, row);
        for (Preference section : page.sections()) {
            if (row.getParent() == section) return (PreferenceCategory) section;
        }
        throw new AssertionError("no section holds " + key);
    }

    private ListView list() { return dialog.getView().findViewById(android.R.id.list); }

    private int position(String key) {
        for (int i = 0; i < list().getCount(); i++) {
            if (key.equals(((Preference) list().getItemAtPosition(i)).getKey())) return i;
        }
        return -1;
    }

    private View row(String key) {
        int at = position(key);
        assertTrue("no visible row " + key, at >= 0);
        return list().getAdapter().getView(at, null, list());
    }

    private View heading(Preference section) {
        return row("section_" + section.getTitle());
    }

    /**
     * Whether [row]'s title ends in the dot, right after its own text. A row's title spans the row
     * up to its switch, so an end drawable stood by the switch instead (S22, 2026-11-17).
     */
    private static boolean dotted(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title == null || !NewRowDots.TAG.equals(title.getTag())) return false;
        CharSequence text = title.getText();
        if (!(text instanceof Spanned) || text.length() < 2 || text.charAt(text.length() - 1) != NewRowDots.HOLDER) return false;
        NewRowDots.Dot[] dots = ((Spanned) text).getSpans(0, text.length(), NewRowDots.Dot.class);
        assertEquals(1, dots.length);
        assertEquals(text.length() - 1, ((Spanned) text).getSpanStart(dots[0]));
        // The title's end holds a switch's ? at most, never the dot.
        android.graphics.drawable.Drawable end = title.getCompoundDrawablesRelative()[2];
        assertTrue("the dot sits by the switch", end == null || end instanceof DescriptionInfo.Mark);
        return true;
    }
}
