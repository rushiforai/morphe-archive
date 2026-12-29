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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.preference.Preference;
import android.view.View;
import android.widget.ListView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.Setting;

/**
 * At a large text size the settings page runs past one screen. The main page lists every section
 * under its group's name, a tap or a jump from search opens that section as its own page from the
 * top, and Back goes home once before it closes the dialog.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w411dp-h891dp-xxhdpi")
@SuppressWarnings("deprecation")
public class SectionJumpTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private ActivityController<Activity> controller;

    @Before
    public void everyPatchIn() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        // A setting keeps the value it last held in memory across test classes, whatever the store
        // says, so a switch another class left changed would land on the Changed page here.
        for (Setting<?> setting : Setting.allLoadedSettings()) setting.resetToDefault();
    }

    @After
    public void restore() {
        if (controller != null) controller.close();
        PatchFamily.inBuildForTests = null;
    }

    @Test
    public void theHomeListsEverySectionInItsGroupAndOpensEachAsItsOwnPage() {
        SettingsDialog dialog = show();
        HushTelegramPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);

        // HushTelegram is on and nothing is waiting, so no status card: a group's name leads the list.
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < list.getCount(); i++) keys.add(String.valueOf(((Preference) list.getItemAtPosition(i)).getKey()));
        assertTrue(((Preference) list.getItemAtPosition(0)) instanceof SettingsNavigation.GroupLabel);
        List<String> headings = new ArrayList<>();
        for (String key : keys) if (key.startsWith("section_")) headings.add(key);
        // Changed switches ends the App group, then Report a problem follows the groups.
        int last = keys.indexOf(headings.get(headings.size() - 1));
        assertEquals(SettingsNavigation.CHANGED, keys.get(last + 1));
        assertEquals(SettingsNavigation.REPORT, keys.get(last + 2));
        assertEquals(HushTelegramPreferenceFragment.SUPPORT, keys.get(keys.size() - 1));
        // Every section but Settings backup, whose Export and Import sit at the bottom of the page.
        List<String> expected = new ArrayList<>();
        for (Preference section : page.sections()) {
            if (!"Settings backup".contentEquals(String.valueOf(section.getTitle()))) expected.add("section_" + section.getTitle());
        }
        assertEquals(new java.util.HashSet<>(expected), new java.util.HashSet<>(headings));
        assertEquals(expected.size(), headings.size());
        assertTrue(keys.contains("action_export_settings"));
        assertTrue(keys.contains("action_import_settings"));
        // The switch sections lead, grouped by what they're about, then the app's own pages.
        assertEquals("section_Ads", headings.get(0));
        assertTrue(headings.indexOf("section_Privacy") < headings.indexOf("section_Links"));
        assertTrue(headings.indexOf("section_Links") < headings.indexOf("section_Look and feel"));
        assertTrue(headings.indexOf("section_Look and feel") < headings.indexOf("section_Updates"));

        // A tap opens the section as its own page, its name on top and its rows under it.
        Preference links = (Preference) list.getItemAtPosition(keys.indexOf("section_Links"));
        assertTrue(links.getOnPreferenceClickListener().onPreferenceClick(links));
        relayout(list);
        assertTrue(page.navigation.showing("Links"));
        assertEquals(SettingsNavigation.PAGE_PREFIX + "Links", ((Preference) list.getItemAtPosition(0)).getKey());
        assertTrue(list.getCount() > ((android.preference.PreferenceCategory) sectionTitled(page, "Links")).getPreferenceCount());
        for (int i = 0; i < list.getCount(); i++) {
            assertFalse("another section's link is on the Links page",
                    String.valueOf(((Preference) list.getItemAtPosition(i)).getKey()).startsWith("section_"));
        }
    }

    @Test
    public void aJumpOpensTheSectionsPageFromTheTopAndBackGoesHomeThenCloses() {
        SettingsDialog dialog = show();
        HushTelegramPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);
        assertEquals(0, list.getFirstVisiblePosition());

        Preference privacy = sectionTitled(page, "Privacy");
        assertTrue(page.jumpTo(privacy));
        relayout(list);
        assertTrue(page.navigation.showing("Privacy"));
        assertEquals(0, list.getFirstVisiblePosition());
        assertEquals(SettingsNavigation.PAGE_PREFIX + "Privacy", ((Preference) list.getItemAtPosition(0)).getKey());

        dialog.getDialog().onBackPressed();
        relayout(list);
        assertTrue("Back from a page should go home first", dialog.getDialog().isShowing());
        assertFalse(page.navigation.showing("Privacy"));
        assertEquals("section_Ads", ((Preference) list.getItemAtPosition(1)).getKey());

        dialog.getDialog().onBackPressed();
        assertFalse("Back on the main page should close the dialog", dialog.getDialog().isShowing());
    }

    @Test
    public void backFromChangedSwitchesReturnsHomeOnceBeforeClosing() {
        SettingsDialog dialog = show();
        HushTelegramPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);
        Preference changed = null;
        for (int i = 0; i < list.getCount(); i++) {
            Preference item = (Preference) list.getItemAtPosition(i);
            if (SettingsNavigation.CHANGED.equals(item.getKey())) changed = item;
        }
        assertNotNull(changed);
        assertTrue(page.navigation != null && changed.getOnPreferenceClickListener().onPreferenceClick(changed));
        relayout(list);
        assertEquals("No changed switches", ((Preference) list.getItemAtPosition(1)).getTitle());

        dialog.getDialog().onBackPressed();
        relayout(list);
        assertTrue("Back closed the dialog instead of going home", dialog.getDialog().isShowing());
        assertEquals("section_Ads", ((Preference) list.getItemAtPosition(1)).getKey());

        dialog.getDialog().onBackPressed();
        assertFalse("a second Back should close the dialog", dialog.getDialog().isShowing());
    }

    @Test
    public void withoutAJumpBackClosesThePageAsBefore() {
        SettingsDialog dialog = show();
        laidOut(dialog);
        assertFalse(page(dialog).backFromJump());
        dialog.getDialog().onBackPressed();
        assertFalse(dialog.getDialog().isShowing());
    }

    private SettingsDialog show() {
        if (controller == null) controller = Robolectric.buildActivity(Activity.class).setup();
        return SettingsL10nTest.show(controller.get());
    }

    private static HushTelegramPreferenceFragment page(SettingsDialog dialog) {
        Object page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no settings page in the dialog", page instanceof HushTelegramPreferenceFragment);
        return (HushTelegramPreferenceFragment) page;
    }

    private static Preference sectionTitled(HushTelegramPreferenceFragment page, String title) {
        for (Preference section : page.sections()) {
            if (title.contentEquals(String.valueOf(section.getTitle()))) return section;
        }
        throw new AssertionError("no section titled " + title);
    }

    /** The list laid out a phone screen tall, so it has somewhere to scroll to. */
    private ListView laidOut(SettingsDialog dialog) {
        ListView list = dialog.getView().findViewById(android.R.id.list);
        assertNotNull("no list in the dialog", list);
        relayout(list);
        return list;
    }

    private void relayout(ListView list) {
        int width = controller.get().getResources().getDisplayMetrics().widthPixels;
        int height = controller.get().getResources().getDisplayMetrics().heightPixels;
        list.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, width, height);
    }
}
