package app.lowmist.extension.telegramx.theme;

import android.R;
import android.os.Build;

import androidx.annotation.ColorRes;
import androidx.annotation.RequiresApi;

/**
 * What a color is used for, with the colors of the wallpaper palette of Android for it.
 * <p>
 * accent1 is the main color of the wallpaper, neutral1 is for surfaces and neutral2 for less important parts.
 * A larger number is a darker color.
 */
@RequiresApi(Build.VERSION_CODES.S)
enum MonetRole {
    PRIMARY(R.color.system_accent1_600, R.color.system_accent1_200),
    ON_PRIMARY(R.color.system_accent1_0, R.color.system_accent1_900),
    CONTAINER(R.color.system_accent1_100, R.color.system_accent1_800),
    ON_CONTAINER(R.color.system_accent1_900, R.color.system_accent1_100),
    /**
     * Behind everything else. Android has nothing between neutral1_900 and black, so the dark color is calculated.
     */
    PAGE(R.color.system_neutral1_50, R.color.system_neutral1_900),
    SURFACE(R.color.system_neutral1_0, R.color.system_neutral1_900),
    /**
     * Must be visible on top of both {@link #PAGE} and {@link #SURFACE}.
     */
    RAISED(R.color.system_neutral2_100, R.color.system_neutral2_800),
    BUBBLE(R.color.system_neutral1_0, R.color.system_neutral2_800),
    TEXT(R.color.system_neutral1_900, R.color.system_neutral1_100),
    SECONDARY_TEXT(R.color.system_neutral2_700, R.color.system_neutral2_300),
    OUTLINE(R.color.system_neutral2_200, R.color.system_neutral2_700);

    @ColorRes
    final int light;
    @ColorRes
    final int dark;

    MonetRole(@ColorRes int light, @ColorRes int dark) {
        this.light = light;
        this.dark = dark;
    }
}
