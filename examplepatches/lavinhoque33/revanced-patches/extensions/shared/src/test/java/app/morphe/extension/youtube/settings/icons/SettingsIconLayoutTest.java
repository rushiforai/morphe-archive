/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-27.
 */

package app.morphe.extension.youtube.settings.icons;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.preference.PreferenceFragment;
import android.preference.SwitchPreference;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Switch;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 34})
@SuppressWarnings("deprecation")
public class SettingsIconLayoutTest {
    public static class TestFragment extends PreferenceFragment {
    }

    @Test
    public void changingIconLayoutKeepsThePressedSwitchForBothToggleDirections() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            var fragment = new TestFragment();
            activity.getFragmentManager().beginTransaction().add(fragment, "test").commitNow();
            var screen = fragment.getPreferenceManager().createPreferenceScreen(activity);
            var preference = new SwitchPreference(activity);

            // Use the platform switch layout as the replacement, without needing the patched APK resources.
            int switchLayout = preference.getLayoutResource();
            preference.setLayoutResource(android.R.layout.simple_list_item_1);
            preference.setRecycleEnabled(true);
            SettingsIcons.setIconLayout(preference, switchLayout);
            screen.addPreference(preference);

            var list = new ListView(activity);
            var adapter = screen.getRootAdapter();
            var pressedRow = adapter.getView(0, null, list);
            ViewGroup widgets = pressedRow.findViewById(android.R.id.widget_frame);
            Switch thumb = (Switch) widgets.getChildAt(0);
            assertFalse(thumb.isChecked());

            preference.setChecked(true);
            assertSame(pressedRow, adapter.getView(0, pressedRow, list));
            assertTrue(thumb.isChecked());

            preference.setChecked(false);
            assertSame(pressedRow, adapter.getView(0, pressedRow, list));
            assertFalse(thumb.isChecked());
        }
    }
}
