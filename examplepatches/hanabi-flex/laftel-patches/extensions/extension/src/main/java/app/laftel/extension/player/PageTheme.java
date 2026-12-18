package app.laftel.extension.player;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.TextView;

import app.laftel.extension.settings.PatchSettings;

/**
 * Colors of the patch views on the player page (not full screen): the seek row and the bookmark
 * list below the phone page's episode list, and the tablet's strip at the bottom of the episode
 * pane. They follow Laftel's light or dark theme, with the app's design tokens (as the patch
 * settings screen, 3.124.0). Views over the video (full screen rows, the floating bookmark button,
 * the moment editor) stay dark: they sit on the picture, not on the page.
 */
final class PageTheme {

    private PageTheme() {
    }

    /**
     * Whether the page is in Laftel's dark theme, read from a text of the page itself (its
     * "에피소드" title: light text on a dark page). The status bar is not reliable on the player:
     * the app forces its style there (VideoPlayerStatusBar sets light-content while it hides the
     * bar, 3.124.0 bundle; review theme #1).
     *
     * @return the theme, or null when the text does not tell (then use {@link #isDark(Context)}).
     */
    static Boolean fromText(View pageText) {
        if (!(pageText instanceof TextView)) return null;
        // React Native sets the JS color as a ForegroundColorSpan in the text; the TextView's own
        // color stays the AppCompat default (th2: it read light in the app's dark theme).
        CharSequence text = ((TextView) pageText).getText();
        if (!(text instanceof Spanned)) return null;
        Spanned spanned = (Spanned) text;
        ForegroundColorSpan[] spans = spanned.getSpans(0, spanned.length(), ForegroundColorSpan.class);
        if (spans.length == 0) return null;
        int color = spans[spans.length - 1].getForegroundColor();
        if (Color.alpha(color) <= 0x80) return null;
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return luminance > 0.5;
    }

    /** Whether the screen is in Laftel's dark theme (from the status bar icons of the screen). */
    static boolean isDark(Context context) {
        Activity activity = PlayerOverlay.activityOf(context);
        if (activity != null) return PatchSettings.isDarkTheme(activity);
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Pill background: the app's divider/chip gray. */
    static int pill(boolean dark) {
        return dark ? 0xFF323232 : 0xFFEEEEEE;
    }

    static int text(boolean dark) {
        return dark ? 0xFFF7F7F7 : 0xFF121212;
    }

    /** Text of a switch that is off. */
    static int textOff(boolean dark) {
        return dark ? 0xFFABABAB : 0xFF505050;
    }

    /** Hints such as "저장한 북마크가 없습니다". */
    static int textTertiary(boolean dark) {
        return dark ? 0xFFABABAB : 0xFF8A8A8A;
    }

    /** The ✕ of a bookmark. */
    static int textClose(boolean dark) {
        return dark ? 0xCCF7F7F7 : 0x99121212;
    }

    static int ripple(boolean dark) {
        return dark ? 0x33FFFFFF : 0x1A000000;
    }

    /** Track of a switch that is off (the thumb is white). */
    static int switchOff(boolean dark) {
        return dark ? 0x66FFFFFF : 0x40000000;
    }

    /** The tablet strip: the page background, so it reads as part of the pane. */
    static int strip(boolean dark) {
        return dark ? 0xFF121212 : 0xFFFFFFFF;
    }

    /** The line above the tablet strip, as the app's section dividers. */
    static int divider(boolean dark) {
        return dark ? 0xFF323232 : 0xFFEEEEEE;
    }
}
