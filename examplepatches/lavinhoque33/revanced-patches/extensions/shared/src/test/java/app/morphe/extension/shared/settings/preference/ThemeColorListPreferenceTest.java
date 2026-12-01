/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-30.
 */
package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

import androidx.annotation.NonNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ThemeColorListPreferenceTest {
    private static final CharSequence[] ENTRIES = {"App default", "Black", "Broken", "Custom"};
    private static final CharSequence[] VALUES = {"stock", "amoled_black", "broken", "custom"};

    /** Maps every value to a color of its own, and fails for one value like a missing resource would. */
    private static final class TestPreference extends ThemeColorListPreference {
        TestPreference(Context context, String key) {
            super(context);
            setKey(key);
            setEntries(ENTRIES);
            setEntryValues(VALUES);
        }

        @Override
        protected int getThemeColor(@NonNull Context context, @NonNull String entryValue) {
            return switch (entryValue) {
                case "stock" -> 0xFF0F0F0F;
                case "amoled_black" -> 0xFF000000;
                case "custom" -> 0xFF123456;
                default -> throw new IllegalStateException("No color for " + entryValue);
            };
        }
    }

    @Before
    public void setUp() throws Exception {
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, RuntimeEnvironment.getApplication());
    }

    private static int fillOf(Drawable swatch) {
        return ((GradientDrawable) swatch).getColor().getDefaultColor();
    }

    @Test
    public void everyChoiceGetsASwatchOfItsOwnColor() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication(), "morphe_dark_theme");

        Drawable[] swatches = preference.resolveIconDrawables();

        assertEquals(VALUES.length, swatches.length);
        assertEquals(0xFF0F0F0F, fillOf(swatches[0]));
        assertEquals(0xFF000000, fillOf(swatches[1]));
        assertEquals(0xFF123456, fillOf(swatches[3]));
    }

    @Test
    public void aChoiceWithoutAColorOnlyLeavesItsOwnSwatchOut() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication(), "morphe_dark_theme");

        Drawable[] swatches = preference.resolveIconDrawables();

        assertNull(swatches[2]);
        assertNotNull(swatches[1]);
        assertNotNull(swatches[3]);
    }

    @Test
    @Config(sdk = 28)
    public void customChoiceIsHiddenOfTheThemeSelectorsBeforeAndroid11() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication(), "morphe_dark_theme");

        assertArrayEquals(
                new CharSequence[]{"stock", "amoled_black", "broken"},
                preference.withoutHiddenEntries(VALUES));
        assertArrayEquals(
                new CharSequence[]{"App default", "Black", "Broken"},
                preference.withoutHiddenEntries(ENTRIES));
    }

    @Test
    @Config(sdk = 30)
    public void customChoiceIsOfferedFromAndroid11() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication(), "morphe_light_theme");

        assertArrayEquals(VALUES, preference.withoutHiddenEntries(VALUES));
    }

    @Test
    @Config(sdk = 28)
    public void otherSelectorsKeepTheirLastChoice() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication(), "morphe_some_other_list");

        assertArrayEquals(VALUES, preference.withoutHiddenEntries(VALUES));
    }
}
