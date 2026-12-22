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
import java.util.List;

import app.hushpinterest.extension.shared.SettingsContextRule;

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
    public void theRowUnderTheStatusCardListsEverySectionInOrder() {
        SettingsDialog dialog = show();
        HushPinterestPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);

        // With nothing to say, there's no status card: the page starts with its first group's name,
        // and every section is one row under its group's name, each group in turn.
        assertTrue(list.getItemAtPosition(0) instanceof SettingsNavigation.GroupLabel);
        List<String> titles = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int i = 0;
        for (; i < list.getCount(); i++) {
            Preference row = (Preference) list.getItemAtPosition(i);
            if (SettingsNavigation.REPORT.equals(row.getKey())) break;
            if (row instanceof SettingsNavigation.GroupLabel) {
                labels.add(row.getTitle().toString());
                continue;
            }
            assertNotNull(row.getTitle() + " opens nothing", row.getOnPreferenceClickListener());
            titles.add(row.getTitle().toString());
        }
        List<String> expectedLabels = new ArrayList<>();
        List<String> expected = new ArrayList<>();
        for (int group = 0; group < CategoryTiles.GROUPS; group++) {
            boolean named = false;
            for (Preference section : page.sections()) {
                String id = section.getTitle().toString();
                if (CategoryTiles.groupOf(id) != group) continue;
                if (!named) expectedLabels.add(CategoryTiles.groupTitle(group));
                named = true;
                expected.add(id);
            }
        }
        assertEquals(expectedLabels, labels);
        assertEquals(expected, titles);
        assertEquals(page.sections().size(), titles.size());
        assertTrue(titles.contains("Updates"));
        assertTrue(titles.contains("Links"));
        // Then the bottom rows, in their order, and Support HushPinterest last.
        List<String> bottom = new ArrayList<>();
        for (; i < list.getCount(); i++) bottom.add(((Preference) list.getItemAtPosition(i)).getKey());
        assertEquals(Arrays.asList(SettingsNavigation.REPORT, SettingsNavigation.LIST_TOGGLE,
                SettingsNavigation.GRID_TOGGLE, "action_export_settings", "action_import_settings",
                SettingsNavigation.SUSPENDED, HushPinterestPreferenceFragment.SUPPORT), bottom);
    }

    @Test
    public void aSectionComesToTheTopAndBackReturnsOnceBeforeClosing() {
        SettingsDialog dialog = show();
        HushPinterestPreferenceFragment page = page(dialog);
        ListView list = laidOut(dialog);
        assertEquals(0, list.getFirstVisiblePosition());

        Preference privacy = sectionTitled(page, "Feed");
        assertTrue(page.jumpTo(privacy));
        relayout(list);
        // The page's name on top, its rows, then Reset to defaults.
        int rows = ((android.preference.PreferenceCategory) privacy).getPreferenceCount();
        assertEquals(rows + 2, list.getCount());
        assertTrue(list.getItemAtPosition(0) instanceof SettingsNavigation.Hero);
        assertEquals("the page doesn't open at its name", 0, list.getFirstVisiblePosition());
        for (int row = 1; row <= rows; row++) {
            assertEquals(privacy, ((Preference) list.getItemAtPosition(row)).getParent());
        }
        assertEquals(SettingsNavigation.RESET, ((Preference) list.getItemAtPosition(rows + 1)).getKey());

        dialog.getDialog().onBackPressed();
        relayout(list);
        assertTrue("Back closed the page instead of going back", dialog.getDialog().isShowing());
        assertEquals("Back didn't return to the top", 0, list.getFirstVisiblePosition());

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

    private static HushPinterestPreferenceFragment page(SettingsDialog dialog) {
        Object page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no settings page in the dialog", page instanceof HushPinterestPreferenceFragment);
        return (HushPinterestPreferenceFragment) page;
    }

    private static Preference sectionTitled(HushPinterestPreferenceFragment page, String title) {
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
