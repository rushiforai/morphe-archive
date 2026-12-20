/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings.preference.widgets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.drawable.InsetDrawable;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.view.View;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class InstagramPreferenceStyleTest {
    public static class Host extends PreferenceActivity {}

    private Host host;
    private Context context;

    @Before
    public void setUp() {
        host = Robolectric.buildActivity(Host.class).create().get();
        context = host;
        Utils.setContext(host.getApplicationContext());
        host.getPreferenceManager().setSharedPreferencesName(Constants.PIKO_SETTINGS);
    }

    private static Preference pref(Context context, String key) {
        Preference preference = new Preference(context);
        preference.setKey(key);
        return preference;
    }

    @Test
    public void cardGroupsAreBoundedByCategories() {
        PreferenceScreen screen = host.getPreferenceManager().createPreferenceScreen(host);

        Preference leading = pref(context, "leading");
        screen.addPreference(leading);

        PreferenceCategory section = new CategoryPref(context);
        section.setTitle("Section");
        screen.addPreference(section);

        Preference first = pref(context, "first");
        Preference middle = pref(context, "middle");
        Preference last = pref(context, "last");
        section.addPreference(first);
        section.addPreference(middle);
        section.addPreference(last);

        Preference trailing = pref(context, "trailing");
        screen.addPreference(trailing);

        assertTrue(InstagramPreferenceStyle.isFirstInGroup(leading));
        assertTrue(InstagramPreferenceStyle.isLastInGroup(leading));

        assertTrue(InstagramPreferenceStyle.isFirstInGroup(first));
        assertFalse(InstagramPreferenceStyle.isLastInGroup(first));
        assertFalse(InstagramPreferenceStyle.isFirstInGroup(middle));
        assertFalse(InstagramPreferenceStyle.isLastInGroup(middle));
        assertFalse(InstagramPreferenceStyle.isFirstInGroup(last));
        assertTrue(InstagramPreferenceStyle.isLastInGroup(last));

        assertTrue(InstagramPreferenceStyle.isFirstInGroup(trailing));
        assertTrue(InstagramPreferenceStyle.isLastInGroup(trailing));
    }

    @Test
    public void rowUsesCardBackgroundAndIosSwitch() {
        Preference preference = pref(context, "switch");
        preference.setTitle("Title");
        preference.setSummary("Summary");

        View view = InstagramPreferenceStyle.createPreferenceView(
                context,
                InstagramPreferenceStyle.TRAILING_SWITCH
        );
        InstagramPreferenceStyle.bindText(preference, view);

        assertNotNull(InstagramPreferenceStyle.findSwitch(view));
        assertTrue(view.getBackground() instanceof InsetDrawable);
        TextView title = view.findViewWithTag("piko_instagram_pref_title");
        assertNotNull(title);
        assertEquals("Title", title.getText().toString());
    }
}
