/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.app.Activity;
import android.content.Context;
import android.preference.PreferenceScreen;

import org.junit.Before;
import org.junit.Test;
import org.robolectric.RobolectricTestRunner;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.morphe.extension.shared.patches.VideoEffectsPatch;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.shared.settings.preference.VideoEffectSelectionTest")
public class VideoEffectSelectionTest {

    private static final String CODE = "vec3 customEffect(vec2 uv) {\n    return 1.0 - pick(uv);\n}";

    private VideoEffectListPreference list;
    private VideoEffectCustomEffectsPreference custom;

    public static class TestFragment extends AbstractPreferenceFragment {
        VideoEffectListPreference list;
        VideoEffectCustomEffectsPreference custom;

        @Override
        protected void initialize() {
            Activity activity = getActivity();
            PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(activity);
            setPreferenceScreen(screen);

            list = new VideoEffectListPreference(activity);
            list.setKey(SharedYouTubeSettings.VIDEO_EFFECT.key);
            screen.addPreference(list);

            custom = new VideoEffectCustomEffectsPreference(activity);
            custom.setKey(SharedYouTubeSettings.VIDEO_EFFECTS_CUSTOM.key + "_editor");
            screen.addPreference(custom);
        }
    }

    @Before
    public void setUp() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        Field contextField = Utils.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(null, context);

        SharedYouTubeSettings.VIDEO_EFFECT.resetToDefault();
        SharedYouTubeSettings.VIDEO_EFFECTS_CUSTOM.resetToDefault();
    }

    private TestFragment showSettings() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        TestFragment fragment = new TestFragment();
        activity.getFragmentManager().beginTransaction().add(fragment, null).commitNow();
        list = fragment.list;
        custom = fragment.custom;
        return fragment;
    }

    private static Object call(Object target, String name, Class<?>[] types, Object... args) throws Exception {
        Method method = target.getClass().getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private void editEffect(String originalName, String newName) throws Exception {
        Method save = VideoEffectEditor.class.getDeclaredMethod("saveEffect", Context.class, String.class,
                String.class, String.class, boolean.class, Runnable.class);
        save.setAccessible(true);
        save.invoke(null, RuntimeEnvironment.getApplication(), originalName, newName, CODE, true, (Runnable) () -> { });
    }

    private static boolean isPreferenceSyncStuck() throws Exception {
        Field field = AbstractPreferenceFragment.class.getDeclaredField("updatingPreference");
        field.setAccessible(true);
        return field.getBoolean(null);
    }

    private void assertSelected(String expected) throws Exception {
        assertFalse("The preference sync never finished", isPreferenceSyncStuck());
        assertEquals(expected, SharedYouTubeSettings.VIDEO_EFFECT.get());
        assertEquals(expected, list.getValue());
        assertEquals(expected, RuntimeEnvironment.getApplication().getSharedPreferences("revanced", 0)
                .getString(SharedYouTubeSettings.VIDEO_EFFECT.key, ""));
    }

    @Test
    public void everySettingsScreenFollowsTheSelectionThroughPlayerMenuEditAndDelete() throws Exception {
        TestFragment first = showSettings();
        VideoEffectListPreference firstList = first.list;
        firstList.setValue("Enhance (high)");
        assertEquals("Enhance (high)", SharedYouTubeSettings.VIDEO_EFFECT.get());

        // The player menu writes the setting only, while the first settings screen is still alive.
        SharedYouTubeSettings.VIDEO_EFFECT.save("Sharpen");
        assertEquals("Sharpen", firstList.getValue());

        TestFragment second = showSettings();
        VideoEffectListPreference secondList = second.list;
        assertEquals("Sharpen", secondList.getValue());

        // Renamed with the new code: the name stays selected.
        editEffect("Sharpen", "Invert Test");
        assertSelected("Invert Test");
        assertEquals("Invert Test", firstList.getValue());
        assertEquals("Invert Test", secondList.getValue());

        call(second.custom, "deleteEffect", new Class<?>[] {String.class}, "Invert Test");
        assertSelected("");
        assertEquals("", firstList.getValue());

        call(second.custom, "restoreDefaultEffects", new Class<?>[0]);
        assertSelected("");
        assertEquals("", firstList.getValue());
        assertEquals("", secondList.getValue());
    }
}
