/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Color;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 34})
@SuppressWarnings("deprecation")
public class RvxSettingsSectionTest {
    @Test
    public void pruningKeepsNavigableSettingsAndDropsEmptyGroups() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            var fragment = new TestPreferenceFragment();
            activity.getFragmentManager().beginTransaction().add(fragment, "test").commitNow();
            var manager = fragment.getPreferenceManager();
            var root = manager.createPreferenceScreen(activity);
            fragment.setPreferenceScreen(root);

            var absentSection = new RvxSectionPreferenceCategory(activity, null);
            var populatedSection = new RvxSectionPreferenceCategory(activity, null);
            root.addPreference(absentSection);
            root.addPreference(populatedSection);

            PreferenceScreen absentScreen = manager.createPreferenceScreen(activity);
            absentScreen.setKey("empty-screen");
            absentSection.addPreference(absentScreen);
            var emptyChapter = new RvxChapterPreferenceCategory(activity);
            emptyChapter.setTitle("Empty chapter");
            absentScreen.addPreference(emptyChapter);

            PreferenceScreen promoted = manager.createPreferenceScreen(activity);
            promoted.setKey("captions");
            populatedSection.addPreference(promoted);
            var row = new Preference(activity);
            row.setKey("caption-language");
            promoted.addPreference(row);

            RvxSectionPreferenceCategory.prepareRoot(root);

            assertEquals(1, root.getPreferenceCount());
            assertSame(populatedSection, root.getPreference(0));
            assertNull(root.findPreference("empty-screen"));
            assertSame(row, root.findPreference("caption-language"));
            assertSame(promoted, row.getParent());
        }
    }

    @Test
    public void chapterKeepsOriginalCaseAndUsesTheThemeForeground() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            var title = new TextView(controller.get());
            title.setText("Video quality");
            title.setAllCaps(true);
            title.setTextSize(14);
            float stockSize = title.getTextSize();

            RvxChapterPreferenceCategory.styleTitle(title, Color.WHITE);
            assertEquals("Video quality", title.getText().toString());
            assertNull(title.getTransformationMethod());
            assertTrue(title.getTextSize() > stockSize);
            assertEquals(Color.WHITE, title.getCurrentTextColor());

            RvxChapterPreferenceCategory.styleTitle(title, Color.BLACK);
            assertEquals(Color.BLACK, title.getCurrentTextColor());
        }
    }

    public static class TestPreferenceFragment extends PreferenceFragment {
    }
}
