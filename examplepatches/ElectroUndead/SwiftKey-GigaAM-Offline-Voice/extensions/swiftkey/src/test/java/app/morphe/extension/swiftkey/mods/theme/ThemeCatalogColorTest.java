package app.morphe.extension.swiftkey.mods.theme;

import android.app.Activity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class ThemeCatalogColorTest {

    private void assertVisibleThemeColors(int themeResId) {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        activity.setTheme(themeResId);

        int[] attrs = {
                android.R.attr.textColorPrimary,
                android.R.attr.textColorSecondary,
                android.R.attr.colorAccent
        };
        for (int attr : attrs) {
            int color = ThemeCatalogScreen.resolveThemeColor(activity, attr);
            int alpha = (color >>> 24) & 0xFF;
            assertTrue(
                    "Expected visible color for attr 0x" + Integer.toHexString(attr)
                            + " under theme 0x" + Integer.toHexString(themeResId)
                            + " but got 0x" + Integer.toHexString(color),
                    alpha >= 0x20
            );
        }
    }

    @Test
    public void resolveThemeColor_dayNightTheme_returnsOpaqueColorsNotResourceIds() {
        assertVisibleThemeColors(android.R.style.Theme_DeviceDefault_DayNight);
    }

    @Test
    public void resolveThemeColor_lightTheme_returnsOpaqueColorsNotResourceIds() {
        assertVisibleThemeColors(android.R.style.Theme_DeviceDefault_Light);
    }

    @Test
    public void resolveThemeColor_darkTheme_returnsOpaqueColorsNotResourceIds() {
        assertVisibleThemeColors(android.R.style.Theme_DeviceDefault);
    }
}
