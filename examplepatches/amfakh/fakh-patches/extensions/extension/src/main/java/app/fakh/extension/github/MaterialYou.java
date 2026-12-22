/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import app.fakh.extension.shared.AppRuntime;
import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.RestartBar;

/**
 * Material You for GitHub's Compose color schemes, which define their colors in code, and the Material You and
 * AMOLED black switches. The View colors come from the resource patch, under the {@code round} (Material You) and
 * {@code notlong} (AMOLED black) qualifiers, which {@link #wrap(Context)} turns on or off for every activity.
 */
@SuppressWarnings("unused")
public final class MaterialYou {
    /** Setting keys, also the keys of their rows in Settings. */
    public static final String MATERIAL_YOU = "fakh_material_you";
    public static final String AMOLED = "fakh_amoled";

    // Material 3 surface roles (Android 14), with the neutral tones closest to them on Android 12 and 13.
    private static final boolean ROLES = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE;

    /** Primer blue (0xRRGGBB) of either scheme to the accent tone of the same lightness. */
    private static final Map<Integer, Integer> ACCENTS = new HashMap<>();
    /**
     * Primer gray (0xRRGGBB) to the neutral tone of the same lightness, for translucent grays only: the borders
     * and dividers the palettes build as gray with alpha. Neutral1 has the least wallpaper tint.
     */
    private static final Map<Integer, Integer> TRANSLUCENT_GRAYS = new HashMap<>();
    /** Light neutral background (0xRRGGBB) to the surface role that replaces it. */
    private static final Map<Integer, Integer> LIGHT_SURFACES = new HashMap<>();
    /** Dark neutral background (0xRRGGBB) to the surface role that replaces it. */
    private static final Map<Integer, Integer> DARK_SURFACES = new HashMap<>();
    /** Opaque borders of the light and dark scheme, which only pair with each other. */
    private static final int LIGHT_BORDER = 0xBFC1C9;
    private static final int DARK_BORDER = 0x41434E;
    /**
     * The dark gray of floating action bars (Comment and info on pull requests) in the light and dark scheme. It
     * becomes a tinted dark tone in both, so its white label stays readable.
     */
    private static final int LIGHT_ACTION_BAR = 0x1F1F24;
    private static final int DARK_ACTION_BAR = 0x383A42;
    /** Dark canvas and card colors, which AMOLED black turns black. */
    private static final Set<Integer> AMOLED_SURFACES = new HashSet<>(Arrays.asList(0x050505, 0x0B0B0D, 0x17181C));

    static {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Links, buttons and selected states: very light tints, mid blues, GitHub blue, and the dark blues.
            ACCENTS.put(0xF1F8FF, android.R.color.system_accent1_10);
            ACCENTS.put(0xF5FAFF, android.R.color.system_accent1_10);
            ACCENTS.put(0xDBEDFF, android.R.color.system_accent1_50);
            ACCENTS.put(0xDDF4FF, android.R.color.system_accent1_50);
            ACCENTS.put(0xE5F2FF, android.R.color.system_accent1_50);
            ACCENTS.put(0xC8E1FF, android.R.color.system_accent1_100);
            ACCENTS.put(0xD1E6FF, android.R.color.system_accent1_100);
            ACCENTS.put(0x85BEFF, android.R.color.system_accent1_200);
            ACCENTS.put(0x79B8FF, android.R.color.system_accent1_300);
            ACCENTS.put(0x2188FF, android.R.color.system_accent1_400);
            ACCENTS.put(0x2E8FFF, android.R.color.system_accent1_400);
            ACCENTS.put(0x388BFD, android.R.color.system_accent1_400);
            ACCENTS.put(0x006EDB, android.R.color.system_accent1_500);
            ACCENTS.put(0x0D6EDB, android.R.color.system_accent1_500);
            ACCENTS.put(0x0576FF, android.R.color.system_accent1_500);
            ACCENTS.put(0x0366D6, android.R.color.system_accent1_600);
            ACCENTS.put(0x005CC5, android.R.color.system_accent1_600);
            ACCENTS.put(0x0C65C9, android.R.color.system_accent1_600);
            ACCENTS.put(0x044289, android.R.color.system_accent1_700);
            ACCENTS.put(0x0B498F, android.R.color.system_accent1_700);
            ACCENTS.put(0x032F62, android.R.color.system_accent1_800);
            ACCENTS.put(0x05264C, android.R.color.system_accent1_800);
            ACCENTS.put(0x063366, android.R.color.system_accent1_800);
            ACCENTS.put(0x082A52, android.R.color.system_accent1_800);
            // Checked switch tracks, hardcoded in the switch component: light and dark.
            ACCENTS.put(0xB3D1F5, android.R.color.system_accent1_200);
            ACCENTS.put(0x183564, android.R.color.system_accent1_800);
            TRANSLUCENT_GRAYS.put(0x41434E, android.R.color.system_neutral1_700);
            TRANSLUCENT_GRAYS.put(0x525560, android.R.color.system_neutral1_600);
            TRANSLUCENT_GRAYS.put(0x6C6F7E, android.R.color.system_neutral1_500);
            TRANSLUCENT_GRAYS.put(0x9194A1, android.R.color.system_neutral1_400);
            TRANSLUCENT_GRAYS.put(0xBFC1C9, android.R.color.system_neutral1_200);
            TRANSLUCENT_GRAYS.put(0xD6D7DC, android.R.color.system_neutral1_100);
            // Light: cards, bars and plain pages; the canvas behind cards; inset fields; borders. Code blocks (#F7F7F9)
            // keep their gray, so diffs stay easy to read.
            LIGHT_SURFACES.put(0xFFFFFF, ROLES ? android.R.color.system_surface_light : android.R.color.system_neutral2_50);
            LIGHT_SURFACES.put(0xFBFBFC, ROLES ? android.R.color.system_surface_light : android.R.color.system_neutral2_50);
            LIGHT_SURFACES.put(0xEFF0F5, ROLES ? android.R.color.system_surface_container_low_light : android.R.color.system_neutral2_100);
            LIGHT_SURFACES.put(0xE3E4E8, ROLES ? android.R.color.system_surface_container_highest_light : android.R.color.system_neutral2_100);
            LIGHT_SURFACES.put(LIGHT_BORDER, ROLES ? android.R.color.system_surface_container_highest_light : android.R.color.system_neutral2_200);
            // Dark: the canvas, cards a step lighter, raised surfaces of sheets, menus and dialogs, borders.
            DARK_SURFACES.put(0x050505, ROLES ? android.R.color.system_surface_dark : android.R.color.system_neutral1_1000);
            DARK_SURFACES.put(0x0B0B0D, ROLES ? android.R.color.system_surface_dark : android.R.color.system_neutral1_1000);
            DARK_SURFACES.put(0x17181C, ROLES ? android.R.color.system_surface_container_dark : android.R.color.system_neutral1_900);
            DARK_SURFACES.put(0x1F1F24, ROLES ? android.R.color.system_surface_container_high_dark : android.R.color.system_neutral2_800);
            DARK_SURFACES.put(0x2E2F37, ROLES ? android.R.color.system_surface_container_high_dark : android.R.color.system_neutral2_800);
            DARK_SURFACES.put(0x383A42, ROLES ? android.R.color.system_surface_container_high_dark : android.R.color.system_neutral2_800);
            DARK_SURFACES.put(DARK_BORDER, ROLES ? android.R.color.system_surface_container_highest_dark : android.R.color.system_neutral2_700);
        }
    }

    /** A dark scheme field that AMOLED black turns black, with the color it has otherwise. */
    private static final class AmoledField {
        final Object scheme;
        final Field field;
        final long normal;

        AmoledField(Object scheme, Field field, long normal) {
            this.scheme = scheme;
            this.field = field;
            this.normal = normal;
        }
    }

    /** A light and dark scheme pair with the fields it had before any recoloring, to recolor again when the theme changes. */
    private static final class Scheme {
        final Object light;
        final Object dark;
        final Field[] fields;
        final long[] lightOriginal;
        final long[] darkOriginal;

        Scheme(Object light, Object dark, Field[] fields) throws ReflectiveOperationException {
            this.light = light;
            this.dark = dark;
            this.fields = fields;
            lightOriginal = new long[fields.length];
            darkOriginal = new long[fields.length];
            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);
                lightOriginal[i] = fields[i].getLong(light);
                darkOriginal[i] = fields[i].getLong(dark);
            }
        }
    }

    private static final List<Scheme> SCHEMES = new ArrayList<>();
    /** Bumped when the theme changes, so screens created before it are recreated when they come back. */
    private static int generation;
    private static final Map<Activity, Integer> CREATED_GENERATION = new WeakHashMap<>();

    /** Every dark canvas and card field of the schemes, to switch AMOLED black while the app runs. */
    private static final List<AmoledField> AMOLED_FIELDS = new ArrayList<>();

    // Read once per process, except AMOLED black, which switches in place: Material You needs a restart.
    private static boolean[] materialYou;
    private static Boolean amoled;

    private MaterialYou() {
    }

    /**
     * Injected at the end of the static initializers that build GitHub's Compose color schemes, once per pair of
     * light and dark scheme. Rewrites both in place, before any screen or derived theme reads them.
     *
     * <p>Blues become the accent in either scheme. A neutral becomes a surface role only when the same field is a
     * neutral background in both schemes, such as white in light and near-black in dark: white text on buttons
     * stays white in both, so it is left alone. With Material You off, only AMOLED black applies. The dark
     * canvas and card fields are remembered, so AMOLED black can be switched while the app runs.
     *
     * @param light the light scheme, whose fields are packed Compose colors
     * @param dark  the dark scheme, of the same class
     */
    public static void schemes(Object light, Object dark) {
        Context context = AppRuntime.application();
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        boolean black = isAmoled(context);
        Integer lightAccent = system(context, android.R.color.system_accent1_600, false);
        Integer darkAccent = system(context, android.R.color.system_accent1_200, true);
        List<Field> fields = new ArrayList<>();
        for (Field field : light.getClass().getDeclaredFields()) {
            if (field.getType() == long.class && !Modifier.isStatic(field.getModifiers())) fields.add(field);
        }
        try {
            synchronized (SCHEMES) {
                SCHEMES.add(new Scheme(light, dark, fields.toArray(new Field[0])));
            }
        } catch (ReflectiveOperationException ignored) {
        }
        for (Field field : fields) remap(context, light, field, dark, field, black, lightAccent, darkAccent);
    }

    /**
     * Applies the chosen themes to what a running app can still change: every scheme goes back to its original
     * colors and is recolored, and the caches of the choices and of the XML colors are dropped, so the screens
     * created from now on read the new ones. Accents copied from the palettes at startup, and what was built
     * from them, wait for a restart.
     */
    static void reapply() {
        Context context = AppRuntime.application();
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        generation++;
        materialYou = null;
        AppTheme.reset();
        synchronized (AMOLED_FIELDS) {
            AMOLED_FIELDS.clear();
        }
        boolean black = isAmoled(context);
        Integer lightAccent = system(context, android.R.color.system_accent1_600, false);
        Integer darkAccent = system(context, android.R.color.system_accent1_200, true);
        synchronized (SCHEMES) {
            for (Scheme scheme : SCHEMES) {
                try {
                    for (int i = 0; i < scheme.fields.length; i++) {
                        scheme.fields[i].setLong(scheme.light, scheme.lightOriginal[i]);
                        scheme.fields[i].setLong(scheme.dark, scheme.darkOriginal[i]);
                    }
                } catch (ReflectiveOperationException ignored) {
                }
                for (Field field : scheme.fields) {
                    remap(context, scheme.light, field, scheme.dark, field, black, lightAccent, darkAccent);
                }
            }
        }
    }

    /**
     * Recolors one light and dark color pair: the action bar, a surface or a blue.
     *
     * @param context     the application context
     * @param light       the object holding the light color
     * @param lightField  the packed light color field of {@code light}
     * @param dark        the object holding the dark color
     * @param darkField   the packed dark color field of {@code dark}
     * @param black       whether AMOLED black is on
     * @param lightAccent the accent for light blues
     * @param darkAccent  the accent for dark blues
     */
    private static void remap(Context context, Object light, Field lightField, Object dark, Field darkField,
                              boolean black, Integer lightAccent, Integer darkAccent) {
        try {
            lightField.setAccessible(true);
            darkField.setAccessible(true);
            long lightColor = lightField.getLong(light);
            long darkColor = darkField.getLong(dark);
            // Only sRGB colors, whose color space id in the low bits is 0.
            if ((lightColor & 0x3FL) != 0 || (darkColor & 0x3FL) != 0) return;
            int lightArgb = (int) (lightColor >>> 32);
            int darkArgb = (int) (darkColor >>> 32);
            if (lightArgb == (0xFF000000 | LIGHT_ACTION_BAR) && darkArgb == (0xFF000000 | DARK_ACTION_BAR)) {
                Integer lightBar = system(context, android.R.color.system_neutral1_800, false);
                Integer darkBar = system(context, ROLES
                        ? android.R.color.system_surface_container_highest_dark : android.R.color.system_neutral2_700, true);
                if (lightBar != null) lightField.setLong(light, pack(lightBar));
                if (darkBar != null) darkField.setLong(dark, pack(darkBar));
                if (lightBar != null || darkBar != null) return;
            }
            Integer lightSurface = opaque(lightArgb) ? LIGHT_SURFACES.get(lightArgb & 0xFFFFFF) : null;
            Integer darkSurface = opaque(darkArgb) ? DARK_SURFACES.get(darkArgb & 0xFFFFFF) : null;
            // A side whose partner is a background gray left alone, such as the code gray of light buttons.
            if (lightSurface == null && darkSurface != null && background(lightArgb, false)) lightSurface = 0;
            if (darkSurface == null && lightSurface != null && background(darkArgb, true)) darkSurface = 0;
            if (lightSurface != null && darkSurface != null
                    && ((lightArgb & 0xFFFFFF) == LIGHT_BORDER) == ((darkArgb & 0xFFFFFF) == DARK_BORDER)) {
                Integer lightTone = lightSurface == 0 ? null : system(context, lightSurface, false);
                Integer darkTone = darkSurface == 0 ? null : system(context, darkSurface, true);
                if (lightTone != null) lightField.setLong(light, pack(lightTone));
                long normal = darkTone != null ? pack(darkTone) : darkColor;
                if (AMOLED_SURFACES.contains(darkArgb & 0xFFFFFF)) {
                    synchronized (AMOLED_FIELDS) {
                        AMOLED_FIELDS.add(new AmoledField(dark, darkField, normal));
                    }
                    if (black) normal = pack(0xFF000000);
                }
                darkField.setLong(dark, normal);
                return;
            }
            Integer accent = accent(context, lightArgb, lightAccent, false);
            if (accent != null) lightField.setLong(light, pack(accent));
            accent = accent(context, darkArgb, darkAccent, true);
            if (accent != null) darkField.setLong(dark, pack(accent));
        } catch (ReflectiveOperationException ignored) {
        }
    }

    /**
     * Injected at the end of the static initializers of GitHub's Compose palettes, once per color. The schemes and
     * a few components (switch tracks, progress bars) copy these colors, so their blues are replaced here first.
     *
     * @param packed a packed Compose color
     * @return the accent tone (blues) or neutral tone (translucent grays) of the same lightness, with the
     *     color's own alpha, or {@code packed}
     */
    public static long paletteColor(long packed) {
        if ((packed & 0x3FL) != 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return packed;
        Context context = AppRuntime.application();
        if (context == null) return packed;
        int argb = (int) (packed >>> 32);
        Integer tone = ACCENTS.get(argb & 0xFFFFFF);
        if (tone == null && !opaque(argb)) tone = TRANSLUCENT_GRAYS.get(argb & 0xFFFFFF);
        Integer color = tone == null ? null : system(context, tone, app.fakh.extension.shared.MaterialYou.night(context));
        if (color == null) return packed;
        return pack((argb & 0xFF000000) | (color & 0xFFFFFF));
    }

    /**
     * Injected after each blue color literal in code, such as the checked track of switches, which components
     * pass as a plain ARGB long instead of reading a palette.
     *
     * @param argb an opaque ARGB color as a long
     * @return the accent tone of the same lightness, or {@code argb}
     */
    public static long colorLiteral(long argb) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return argb;
        Context context = AppRuntime.application();
        if (context == null) return argb;
        Integer tone = ACCENTS.get((int) argb & 0xFFFFFF);
        Integer color = tone == null ? null : system(context, tone, app.fakh.extension.shared.MaterialYou.night(context));
        return color == null ? argb : color & 0xFFFFFFFFL;
    }

    /**
     * Injected into the constructor of the WebView that renders markdown: lets its page ask for the link color.
     *
     * @param view the new markdown view
     */
    public static void markdownView(WebView view) {
        view.addJavascriptInterface(new MarkdownColors(view.getContext()), "fakhColors");
    }

    /** What the markdown page can ask the app about colors. */
    public static final class MarkdownColors {
        private final Context context;

        private MarkdownColors(Context context) {
            this.context = context;
        }

        /**
         * The accent for links, the same tones as the links of the app's own screens.
         *
         * @param dark whether the page is dark
         * @return the color as {@code #rrggbb}, or an empty string with Material You off
         */
        @JavascriptInterface
        public String link(boolean dark) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return "";
            Integer color = system(context, dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600, dark);
            return color == null ? "" : String.format("#%06x", color & 0xFFFFFF);
        }
    }

    /**
     * The accent that replaces a Primer blue: the tone of the same lightness for an opaque blue, and the main
     * accent with the blue's own alpha for a translucent one (selected tab pills, pressed rows).
     *
     * @return the new ARGB color, or null when [argb] is not a Primer blue or nothing recolors the mode
     */
    private static Integer accent(Context context, int argb, Integer mainAccent, boolean dark) {
        Integer tone = ACCENTS.get(argb & 0xFFFFFF);
        if (tone == null || mainAccent == null) return null;
        if (opaque(argb)) return system(context, tone, dark);
        return (argb & 0xFF000000) | (mainAccent & 0xFFFFFF);
    }

    /**
     * What a system color of Material You is in a mode: the chosen theme's tone of it, the wallpaper's with Material
     * You on, or null when the mode keeps GitHub's colors.
     */
    static Integer system(Context context, int id, boolean dark) {
        CodeThemes.Theme theme = AppTheme.theme(dark);
        if (theme != null) return AppTheme.tone(context, theme, id);
        return isMaterialYou(dark) ? context.getColor(id) : null;
    }

    private static boolean opaque(int argb) {
        return (argb >>> 24) == 0xFF;
    }

    /**
     * Whether a color is an opaque, untinted gray of the kind a background has in its mode: near white in light mode,
     * near black in dark mode. Text and icon colors, such as white labels on dark buttons, are not.
     */
    private static boolean background(int argb, boolean dark) {
        int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        return opaque(argb) && max - min <= 12 && (dark ? max <= 0x40 : min >= 0xE0);
    }

    /** An ARGB color as a packed sRGB Compose Color. */
    private static long pack(int argb) {
        return (argb & 0xFFFFFFFFL) << 32;
    }

    /**
     * Injected at the start of AppCompatActivity.attachBaseContext. Selects the resource patch's colors, which
     * sit under two screen qualifiers that phones never report on their own terms here: {@code round} for
     * Material You and {@code notlong} for AMOLED black. Both are forced on or off from the settings, so the
     * real screen shape never picks them.
     *
     * @param base the activity's base context
     * @return a context with the screen shape overridden
     */
    public static Context wrap(Context base) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return base;
        watchActivities(base);
        int layout = base.getResources().getConfiguration().screenLayout;
        Configuration override = new Configuration();
        // Layout direction bits left at 0 keep the base context's own direction.
        override.screenLayout = layout & ~(Configuration.SCREENLAYOUT_LONG_MASK | Configuration.SCREENLAYOUT_ROUND_MASK
                | Configuration.SCREENLAYOUT_LAYOUTDIR_MASK)
                | (isAmoled(base) ? Configuration.SCREENLAYOUT_LONG_NO : Configuration.SCREENLAYOUT_LONG_YES)
                | (isMaterialYou(app.fakh.extension.shared.MaterialYou.night(base))
                        ? Configuration.SCREENLAYOUT_ROUND_YES : Configuration.SCREENLAYOUT_ROUND_NO);
        Context wrapped = base.createConfigurationContext(override);
        AppTheme.install(wrapped, isAmoled(base));
        return wrapped;
    }

    /**
     * Called after a switch in the Fakh Patches section was toggled, which already saved its new state in the
     * background. Saves it again synchronously, so a restart cannot lose it. AMOLED black applies right away;
     * Material You offers a restart, since the palettes and everything copied from them are built once per process.
     *
     * @param context the settings screen's context
     * @param key     the switch's key
     */
    public static void toggled(Context context, String key, Object preference) {
        if (PatchMenu.opens(key)) {
            PatchMenu.open(context, key);
            return;
        }
        if (Backup.opens(key)) {
            Backup.open(context, key);
            return;
        }
        if (ChoiceSheets.opens(key)) {
            ChoiceSheets.open(activity(context), key, preference);
            return;
        }
        boolean on = Features.saved(key);
        Features.set(key, on);
        Activity activity = activity(context);
        if (AMOLED.equals(key)) {
            setAmoled(on);
            if (activity != null) activity.recreate();
        } else if (activity != null && Features.needsRestart(key)) {
            showRestartBar(activity);
        }
    }

    /** Injected at the start of onCreatePreferences: the Settings fragment that the choice sheets are opened from. */
    public static void settings(Object fragment) {
        ChoiceSheets.settings(fragment);
    }

    /** Saves the Pitch black switch and applies it right away, by recreating the screen it was switched on. */
    static void setPitchBlack(Activity activity, boolean on) {
        Features.set(AMOLED, on);
        setAmoled(on);
        ChoiceSheets.recreatePage(activity);
    }

    /** Whether the dark backgrounds are black. */
    static boolean pitchBlack() {
        return Features.on(AMOLED);
    }

    /** Turns the remembered dark canvas and card fields black, or back to their normal color. */
    private static void setAmoled(boolean on) {
        amoled = on;
        synchronized (AMOLED_FIELDS) {
            for (AmoledField entry : AMOLED_FIELDS) {
                try {
                    entry.field.setLong(entry.scheme, on ? pack(0xFF000000) : entry.normal);
                } catch (ReflectiveOperationException ignored) {
                }
            }
        }
    }

    /** The Black setting each activity was created with. */
    private static final Map<Activity, Boolean> CREATED_BLACK = new WeakHashMap<>();
    private static boolean watching;
    /** Whether the first screen of the process showed in dark mode, or null before it resumed. */
    private static Boolean startedDark;
    /** Whether a change waits for a restart, which ends this process and with it the flag. */
    private static boolean restartPending;

    /**
     * Recreates an activity that comes back to the front with the other AMOLED black setting: the screens behind Settings were created before the switch, and their View colors come from their
     * base context. A Settings screen that comes to the front while a change waits for a restart gets the restart bar.
     */
    private static void watchActivities(Context context) {
        if (watching || !(context.getApplicationContext() instanceof Application)) return;
        watching = true;
        ((Application) context.getApplicationContext()).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                CREATED_BLACK.put(activity, isAmoled(activity));
                CREATED_GENERATION.put(activity, generation);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                // A recreated screen gets the system's white scrim behind the three-button navigation bar, which a
                // cold start does not have; the page's own background shows there instead.
                activity.getWindow().setNavigationBarContrastEnforced(false);
                // The palettes were built for the mode the process started in; the other mode needs a restart. The
                // screen's mode counts, since the app's Theme setting can differ from the phone's mode.
                if (startedDark == null) startedDark = app.fakh.extension.shared.MaterialYou.night(activity);
                if (startedDark != null && startedDark != app.fakh.extension.shared.MaterialYou.night(activity)
                        && !CodeThemes.choice(false).equals(CodeThemes.choice(true))) {
                    restartPending = true;
                }
                Boolean black = CREATED_BLACK.get(activity);
                Integer created = CREATED_GENERATION.get(activity);
                if (black != null && black != isAmoled(activity) || created != null && created != generation) {
                    activity.recreate();
                } else if (restartPending && (startedDark != app.fakh.extension.shared.MaterialYou.night(activity)
                        || PatchMenu.SETTINGS_ACTIVITY.equals(activity.getClass().getName()))) {
                    // A new screen is not attached yet, and the bar needs its insets.
                    activity.getWindow().getDecorView().post(() -> keepRestartBar(activity));
                }
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    /**
     * Says the change applies after a restart, with a Restart action. The bar stays, on this and every other Settings
     * screen, until the app restarts.
     */
    static void showRestartBar(Activity activity) {
        restartPending = true;
        watchActivities(activity);
        keepRestartBar(activity);
    }

    /** Draws the restart bar again, when a change waits for a restart, so it pads what the screen shows now. */
    static void refreshRestartBar(Activity activity) {
        if (restartPending) keepRestartBar(activity);
    }

    /** Draws the restart bar over a Settings screen and pads its list, so the last row can scroll above the bar. */
    private static void keepRestartBar(Activity activity) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;
        boolean night = app.fakh.extension.shared.MaterialYou.night(activity);
        // The theme's accent, or the wallpaper's, in the tone a dark bar takes; null keeps the default blue.
        View bar = RestartBar.keep(activity, navigationBarHeight(root),
                system(activity, android.R.color.system_accent1_200, night));
        if (bar == null) return;
        bar.post(() -> {
            ViewGroup list = root.findViewById(activity.getResources()
                    .getIdentifier("recycler_view", "id", activity.getPackageName()));
            // A page of the extension hides the list and scrolls its own column.
            if (list != null && list.getVisibility() == View.GONE) list = root.findViewWithTag(ChoiceSheets.PAGE_TAG);
            if (list == null) return;
            // How far the bar reaches into the list, from the list's own bottom, which may end above the navigation bar.
            int[] listAt = new int[2];
            int[] barAt = new int[2];
            list.getLocationInWindow(listAt);
            bar.getLocationInWindow(barAt);
            list.setClipToPadding(false);
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(),
                    Math.max(list.getPaddingBottom(), listAt[1] + list.getHeight() - barAt[1]));
        });
    }

    /** Height of the navigation bar under the content, which edge-to-edge screens draw behind. */
    private static int navigationBarHeight(View root) {
        WindowInsets insets = root.getRootWindowInsets();
        return insets == null ? 0 : insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
    }

    /** The activity behind a view's context, which preferences wrap in a themed context. */
    static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Whether a mode takes the wallpaper's colors, as the process started with: a change waits for a restart. */
    static boolean isMaterialYou(boolean dark) {
        if (materialYou == null) materialYou = new boolean[]{CodeThemes.materialYou(false), CodeThemes.materialYou(true)};
        return materialYou[dark ? 1 : 0];
    }

    private static boolean isAmoled(Context context) {
        if (amoled == null) amoled = Features.on(AMOLED);
        return amoled;
    }

}
