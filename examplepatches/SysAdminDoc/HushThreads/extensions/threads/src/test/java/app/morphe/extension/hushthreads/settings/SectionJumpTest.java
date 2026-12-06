/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 837bac40 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.morphe.extension.hushthreads.settings;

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

import app.morphe.extension.shared.SettingsContextRule;

/**
 * Every section has a row on the main list, in its group. A requested section opens on its own
 * page at the top, Back comes to the main list, and Back again closes settings.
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
    }

    @After
    public void restore() {
        if (controller != null) controller.close();
        PatchFamily.inBuildForTests = null;
    }

    @Test
    public void theMainListGroupsEveryCategoryWithoutAMoreHeading() {
        SettingsDialog dialog = show();
        HushThreadsPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);

        // HushThreads is on, so no status card: the groups lead, each name over its categories.
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < list.getCount(); i++) {
            Preference row = (Preference) list.getItemAtPosition(i);
            rows.add(row instanceof SettingsNavigation.GroupLabel ? "# " + row.getTitle()
                    : row.hasKey() && row.getKey().startsWith("section_") ? String.valueOf(row.getTitle())
                    : row.hasKey() ? row.getKey() : "build");
        }
        assertEquals(java.util.Arrays.asList(
                "# Privacy", "Privacy",
                "# Content", "Feed", "Comments", "Posts", "Links",
                "# Media and storage", "Downloads",
                "# Look", "Appearance",
                "# App", "Updates", "Set when you patched", "Pause, backup and diagnostics", "About",
                SettingsNavigation.REPORT, SettingsNavigation.LIST_TOGGLE, SettingsNavigation.GRID_TOGGLE,
                "action_export_settings", "action_import_settings",
                SettingsNavigation.SUSPENDED, HushThreadsPreferenceFragment.SUPPORT, "build"), rows);
        assertEquals(page.sections().size(), 11);
        assertFalse(rows.contains("More settings"));
        assertFalse(rows.contains("Browse settings"));
    }

    @Test
    public void aSectionOpensOnItsOwnPageAndBackComesHomeThenCloses() {
        SettingsDialog dialog = show();
        HushThreadsPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);
        assertEquals(0, list.getFirstVisiblePosition());

        Preference privacy = sectionTitled(page, "Privacy");
        assertTrue(page.jumpTo(privacy));
        relayout(list);
        assertEquals("Privacy", page.navigation.route());
        // The page's name and tile, its rows, then Reset to defaults.
        int rows = ((android.preference.PreferenceCategory) privacy).getPreferenceCount();
        assertEquals(1 + rows + 1, list.getCount());
        assertTrue(list.getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        assertTrue(privacy == ((Preference) list.getItemAtPosition(1)).getParent());
        assertEquals(SettingsNavigation.RESET, ((Preference) list.getItemAtPosition(rows + 1)).getKey());
        assertEquals(0, list.getFirstVisiblePosition());
        assertTrue(page.backFromJump());
        assertEquals("", page.navigation.route());
        assertFalse(page.backFromJump());
        dialog.getDialog().onBackPressed();
        assertFalse("Back should close settings from the main page", dialog.getDialog().isShowing());
        assertFalse("Back should leave Threads running", controller.get().isFinishing());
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

    private static HushThreadsPreferenceFragment page(SettingsDialog dialog) {
        Object page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no settings page in the dialog", page instanceof HushThreadsPreferenceFragment);
        return (HushThreadsPreferenceFragment) page;
    }

    private static Preference sectionTitled(HushThreadsPreferenceFragment page, String title) {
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
