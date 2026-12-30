package app.southstar21.extension.youtubemusic.logo;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.compat.Compatibility;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Custom logo: the logo in the top left of Home in another color or size, with another name, without
 * one, or not there at all. It keeps its place in the bar either way, so a long press on it still
 * opens the southstar21 Patches menu.
 */
@SuppressWarnings("unused")
public final class CustomLogoPatch {
    /** What shows, in the menu's order. */
    public static final String[] SHOW_NAMES = {"Logo and name", "Logo only", "Name only", "Nothing"};
    /** The colors, in the menu's order. */
    public static final String[] COLOR_NAMES = {"Red", "Orange", "Green", "Blue", "Purple", "White", "Custom"};
    private static final int[] COLORS = {0xFFFF0033, SystemColors.ORANGE_LIGHT, SystemColors.GREEN_LIGHT, SystemColors.INSTAGRAM_BLUE,
            SystemColors.PURPLE_LIGHT, 0xFFFFFFFF};
    public static final int CUSTOM = COLOR_NAMES.length - 1;
    public static final String[] SIZE_NAMES = {"Small", "Default", "Large", "Largest"};
    /** In dp; YouTube Music's is 26. */
    private static final float[] SIZES = {21f, 26f, 31f, 36f};
    /** The name YouTube Music's own logo has. */
    public static final String OWN_NAME = "Music";
    public static final int MAX_NAME = 16;
    /** Morphe Patches' Change header puts another picture there. */
    private static final String MORPHE_KEY = "morphe_header_logo";

    private static WeakReference<ImageView> logo = new WeakReference<>(null);
    /** YouTube Music's own picture on that logo, and the one this gave it. */
    private static Drawable own;
    private static Drawable given;
    /** What {@link #given} was drawn from. */
    private static String look = "";
    private static Typeface font;
    private static Boolean morphe;

    private CustomLogoPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /** Whether Morphe Patches' own header is in the app and chosen: the logo is theirs then. */
    public static boolean morpheOn() {
        if (morphe == null) morphe = Compatibility.morpheChanged(MORPHE_KEY, "DEFAULT");
        return morphe;
    }

    /** Whether any of the settings is away from YouTube Music's own logo. */
    private static boolean changed() {
        return Settings.logoShow() != 0 || Settings.logoColor() != 0 || Settings.logoSize() != 1 || !Settings.logoName().isEmpty();
    }

    /** Called with Home's logo on each layout: YouTube Music may have put its own picture back. */
    public static void apply(View view) {
        try {
            if (!isIncluded() || !(view instanceof ImageView)) return;
            ImageView image = (ImageView) view;
            if (logo.get() != image) {
                logo = new WeakReference<>(image);
                own = null;
                given = null;
            }
            boolean on = changed() && !morpheOn();
            Drawable shown = image.getDrawable();
            if (!on) {
                if (given != null && shown == given) image.setImageDrawable(own);
                given = null;
                return;
            }
            if (shown != given || given == null) own = shown;
            String now = Settings.logoShow() + "|" + Settings.logoColor() + "|" + Settings.logoHue() + "|"
                    + Settings.logoSize() + "|" + Settings.logoNameColored() + "|" + Settings.logoName();
            if (given == null || !now.equals(look)) {
                look = now;
                given = drawable(image.getContext());
            }
            if (shown != given) image.setImageDrawable(given);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Custom logo", t);
        }
    }

    /** A setting changed. */
    public static void refresh() {
        ImageView image = logo.get();
        if (image != null) apply(image);
    }

    /** The logo as set, at its size in the bar. */
    public static LogoDrawable drawable(Context context) {
        int size = Settings.logoSize();
        return drawable(context, SIZES[size >= 0 && size < SIZES.length ? size : 1]
                * context.getResources().getDisplayMetrics().density);
    }

    /** The logo as set, with its mark this big (pixels). */
    public static LogoDrawable drawable(Context context, float size) {
        int show = Settings.logoShow();
        int color = color(Settings.logoColor());
        String name = Settings.logoName().isEmpty() ? OWN_NAME : Settings.logoName();
        return new LogoDrawable(color, Settings.logoNameColored() ? color : 0xFFFFFFFF, show == 0 || show == 2 ? name : null,
                show == 0 || show == 1, size, font(context));
    }

    /** How the chosen size compares to YouTube Music's. */
    public static float scale() {
        int size = Settings.logoSize();
        return SIZES[size >= 0 && size < SIZES.length ? size : 1] / SIZES[1];
    }

    public static int color(int choice) {
        if (choice == CUSTOM) return Color.HSVToColor(new float[]{Settings.logoHue(), 0.85f, 1f});
        return COLORS[choice >= 0 && choice < COLORS.length ? choice : 0];
    }

    /** YouTube Sans, which YouTube Music has among its own fonts. */
    private static Typeface font(Context context) {
        if (font == null) {
            int id = Res.id(context, "youtube_sans_bold_font", "font");
            try {
                if (id != 0) font = context.getResources().getFont(id);
            } catch (Throwable t) {
                Log.w(YouTubeMusicHooks.TAG, "No YouTube Sans", t);
            }
            if (font == null) font = Typeface.create("sans-serif", Typeface.BOLD);
        }
        return font;
    }
}
