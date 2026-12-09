/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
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
package app.hushtumblr.extension.tumblr.settings;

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
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtumblr.extension.shared.SettingsContextRule;

/**
 * At a large text size the settings page runs past one screen, and the sections near its end take
 * swiping to reach. A row at the top lists the sections, a tap on one scrolls its heading to the top, and Back
 * goes back once to where the list was before closing the page as it always did.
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
    public void theMainPageListsEveryCategoryInItsGroup() {
        SettingsDialog dialog = show();
        HushTumblrPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);

        // With all well there's no status card: the groups come first, each name over its
        // categories, and the main page's own rows end it with Support last.
        Map<String, List<String>> groups = new LinkedHashMap<>();
        List<String> group = null;
        int at = 0;
        for (; at < list.getCount(); at++) {
            Preference row = (Preference) list.getItemAtPosition(at);
            if (SettingsNavigation.REPORT.equals(row.getKey())) break;
            if (row instanceof SettingsNavigation.GroupLabel) {
                group = new ArrayList<>();
                groups.put(row.getTitle().toString(), group);
                continue;
            }
            assertNotNull("a category above the first group's name: " + row.getTitle(), group);
            assertTrue(row.getKey(), row.getKey().startsWith("section_"));
            group.add(row.getTitle().toString());
        }
        assertEquals(Arrays.asList("Privacy", "Content", "Look", "App"), new ArrayList<>(groups.keySet()));
        assertEquals(Arrays.asList("Privacy"), groups.get("Privacy"));
        assertEquals(Arrays.asList("Feed", "Posts", "Notifications"), groups.get("Content"));
        assertEquals(Arrays.asList("Interface"), groups.get("Look"));
        List<String> app = groups.get("App");
        assertEquals(Arrays.asList("Links", "Tumblr's own settings", "Updates"), app.subList(0, 3));
        assertEquals("About", app.get(app.size() - 1));
        List<String> listed = new ArrayList<>();
        for (List<String> members : groups.values()) listed.addAll(members);
        List<String> expected = new ArrayList<>();
        for (Preference section : page.sections()) expected.add(section.getTitle().toString());
        assertEquals(new java.util.HashSet<>(expected), new java.util.HashSet<>(listed));
        assertEquals(expected.size(), listed.size());

        List<String> after = new ArrayList<>();
        for (; at < list.getCount(); at++) after.add(((Preference) list.getItemAtPosition(at)).getKey());
        assertEquals(Arrays.asList(SettingsNavigation.REPORT, SettingsNavigation.VIEW_TOGGLE, SettingsNavigation.GRID_TOGGLE,
                "action_export_settings", "action_import_settings", SettingsNavigation.SUSPENDED,
                HushTumblrPreferenceFragment.SUPPORT), after);
    }

    @Test
    public void aSectionComesToTheTopAndBackReturnsOnceBeforeClosing() {
        SettingsDialog dialog = show();
        HushTumblrPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);
        assertEquals(0, list.getFirstVisiblePosition());

        Preference privacy = sectionTitled(page, "Privacy");
        assertTrue(page.jumpTo(privacy));
        relayout(list);
        // The page's name, its rows, then Reset to defaults.
        assertEquals(((android.preference.PreferenceCategory) privacy).getPreferenceCount() + 2, list.getCount());
        assertEquals(privacy, ((Preference) list.getItemAtPosition(1)).getParent());

        dialog.getDialog().onBackPressed();
        relayout(list);
        assertTrue("Back closed the page instead of going back", dialog.getDialog().isShowing());
        // The group's name at 0 can't be selected, so outside touch mode the same rule lands on
        // the row under it, Privacy.
        assertTrue("Back didn't return to the top: " + list.getFirstVisiblePosition(), list.getFirstVisiblePosition() <= 1);

        dialog.getDialog().onBackPressed();
        assertFalse("a second Back should close the page", dialog.getDialog().isShowing());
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

    private static HushTumblrPreferenceFragment page(SettingsDialog dialog) {
        Object page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no settings page in the dialog", page instanceof HushTumblrPreferenceFragment);
        return (HushTumblrPreferenceFragment) page;
    }

    private static Preference sectionTitled(HushTumblrPreferenceFragment page, String title) {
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
