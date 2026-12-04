/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-03.
 */
package app.morphe.extension.youtube.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

import androidx.annotation.NonNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.lang.reflect.Field;

import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SettingsIconListPreferenceTest {
    private static final CharSequence[] ENTRIES = {"Plain", "Colored", "Missing", "Broken"};
    private static final CharSequence[] VALUES = {"PLAIN", "COLORED", "MISSING", "BROKEN"};

    private static final int PLAIN_ID = 1;
    private static final int COLORED_ID = 2;

    private static final int OWN_COLOR = 0xFFE53935;
    private static final int GLYPH_SIZE_PX = 24;

    /** The app has no icon for MISSING, and BROKEN is not a choice of the list. */
    private static final class TestPreference extends SettingsIconListPreference {
        TestPreference(Context context) {
            super(context);
            setEntries(ENTRIES);
            setEntryValues(VALUES);
        }

        @Override
        protected int getIconIdentifier(@NonNull String choice) {
            return switch (choice) {
                case "PLAIN" -> PLAIN_ID;
                case "COLORED" -> COLORED_ID;
                case "MISSING" -> 0;
                default -> throw new IllegalArgumentException("Not a choice: " + choice);
            };
        }

        @Override
        protected boolean keepsOwnColors(@NonNull String choice) {
            return choice.equals("COLORED");
        }

        @Override
        protected Drawable loadIcon(@NonNull Context context, int identifier) {
            GradientDrawable icon = new GradientDrawable();
            icon.setColor(identifier == COLORED_ID ? OWN_COLOR : Color.GRAY);
            icon.setSize(GLYPH_SIZE_PX, GLYPH_SIZE_PX);
            return icon;
        }
    }

    @Before
    public void setUp() throws Exception {
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, RuntimeEnvironment.getApplication());
    }

    private static Bitmap bitmapOf(Drawable preview) {
        return ((BitmapDrawable) preview).getBitmap();
    }

    @Test
    public void aChoiceWithoutAnIconAndAChoiceThatFailsOnlyLeaveTheirOwnPreviewOut() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication());

        Drawable[] previews = preference.resolveIconDrawables();

        assertEquals(VALUES.length, previews.length);
        assertNotNull(previews[0]);
        assertNotNull(previews[1]);
        assertNull(previews[2]);
        assertNull(previews[3]);
    }

    @Test
    public void anIconTakesTheColorOfTheTextOfTheTheme() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication());

        Bitmap tile = bitmapOf(preference.resolveIconDrawables()[0]);

        // The middle of the tile is the icon, which was gray before it got the color of the theme.
        assertEquals(BaseThemeUtils.getAppForegroundColor(), tile.getPixel(tile.getWidth() / 2, tile.getHeight() / 2));
    }

    @Test
    public void anIconWithColorsOfItsOwnKeepsThem() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication());

        Bitmap tile = bitmapOf(preference.resolveIconDrawables()[1]);

        assertEquals(OWN_COLOR, tile.getPixel(tile.getWidth() / 2, tile.getHeight() / 2));
    }

    @Test
    public void everyChoiceHasTheTileOfTheAppIconList() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication());
        float density = RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;

        Drawable[] previews = preference.resolveIconDrawables();

        int edge = Math.round(48 * density);
        for (int i : new int[]{0, 1}) {
            assertEquals(edge, bitmapOf(previews[i]).getWidth());
            assertEquals(edge, bitmapOf(previews[i]).getHeight());
        }
    }

    @Test
    public void anIconSmallerThanTheTileKeepsItsSizeInTheMiddle() {
        TestPreference preference = new TestPreference(RuntimeEnvironment.getApplication());

        Bitmap tile = bitmapOf(preference.resolveIconDrawables()[0]);
        int middle = tile.getHeight() / 2;
        int iconLeft = (tile.getWidth() - GLYPH_SIZE_PX) / 2;

        assertEquals(BaseThemeUtils.getAppForegroundColor(), tile.getPixel(iconLeft + 1, middle));
        assertEquals(BaseThemeUtils.getAppBackgroundColor(), tile.getPixel(iconLeft - 3, middle));
    }

    @Test
    public void iconsAreCenteredAtTheirOwnSizeAndScaledDownToFit() {
        assertEquals(new Rect(12, 12, 36, 36), SettingsIconListPreference.fitIcon(48, 24, 24));
        assertEquals(new Rect(0, 0, 48, 48), SettingsIconListPreference.fitIcon(48, 48, 48));
        assertEquals(new Rect(0, 0, 48, 48), SettingsIconListPreference.fitIcon(48, 96, 96));
        // Wide icons keep their shape.
        assertEquals(new Rect(0, 12, 48, 36), SettingsIconListPreference.fitIcon(48, 96, 48));
    }

    @Test
    public void anIconWithoutASizeFillsTheTile() {
        assertEquals(new Rect(0, 0, 48, 48), SettingsIconListPreference.fitIcon(48, -1, -1));
    }
}
