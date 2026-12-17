/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.tabs;

import android.content.res.Resources;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The floating tab bar (#30).
 *
 * <p>Threads already has a way to lay its tab bar over the screen instead of below it: the feed
 * scrolls on underneath, its last post stops above the bar, and the bar slides off the bottom as
 * you scroll down and back as you scroll up. A server flag decides who gets it. {@link #overlay}
 * sits where the tabs screen reads that flag, and answers yes while the switch is on.
 *
 * <p>In that mode Threads paints the bar edge to edge in the theme's bar color. {@link #barColor}
 * keeps that color and answers transparent instead, and {@link #pill} gives the bar's modifier a
 * margin, a soft shadow, a hairline ring and a rounded fill of the same color, a little see-through.
 * {@link #tab} puts a rounded highlight behind the tab you're on. The fill, ring and highlight are
 * worked out from the theme's color, so they follow light mode, dark mode and Pure black.
 *
 * <p>In that mode Threads also keeps a compose button in the screen's bottom corner, under the bar,
 * and shows it as the bar slides away. The pill is see-through, so {@link #button} fades that
 * button with how far the bar has slid away: gone while the bar is all there, all there once the
 * bar is gone.
 *
 * <p>Threads draws the bar and the feed in one view, so nothing here can blur the feed behind the
 * bar the way a separate window could. The fill is see-through instead.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and Threads gets its own
 * answers back. The screen keeps the mode it started with until something on it changes, so a
 * change of the switch waits for a restart.
 */
public final class FloatingTabBar {
    /** Space between the bar and the screen's sides, in dp. */
    static final float SIDE_MARGIN_DP = 16f;
    /** Space above and below the bar, in dp. Below it, the navigation bar's own space comes first. */
    static final float END_MARGIN_DP = 8f;
    /** How high the bar floats, for its shadow, in dp. */
    static final float ELEVATION_DP = 6f;
    /** Space around the highlight inside the tab you're on, in dp. */
    static final float HIGHLIGHT_SIDE_DP = 6f;
    static final float HIGHLIGHT_END_DP = 4f;
    /** How much of the theme's bar color the fill keeps, out of 255. */
    static final int FILL_ALPHA = 0xe0;
    /** How much white a dark bar's fill takes on, out of 255, so it stands out from a black feed. */
    static final int DARK_LIFT = 0x10;
    /** The ring and highlight on a dark bar, and on a light one: white or black, out of 255. */
    static final int DARK_RING_ALPHA = 0x26;
    static final int LIGHT_RING_ALPHA = 0x14;
    static final int DARK_HIGHLIGHT_ALPHA = 0x24;
    static final int LIGHT_HIGHLIGHT_ALPHA = 0x14;
    /** A Compose color with nothing in it. */
    static final long TRANSPARENT = 0L;

    static final String FLOATED = "floated the tab bar";
    static final String PAINTED = "drew the floating bar";
    static final String HIGHLIGHTED = "highlighted the tab you're on";
    static final String FADED = "faded the compose button under the bar";
    static final String NO_SLIDE = "left the compose button as drawn: no slide to fade it by";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left the tab bar to Threads: ";

    /** The theme's bar color Threads asked for last, a Compose color, and whether there is one yet. */
    private static volatile long themeColor;
    private static volatile boolean themeKnown;
    /** The outcome last logged. Threads asks each time it draws the screen, so a log line marks a change. */
    private static volatile String lastLogged;

    private FloatingTabBar() { }

    /**
     * Where the tabs screen reads the flag that lays the bar over the screen and hides it while
     * you scroll, with Threads' answer, non-zero for yes. Answers yes while the switch is on, and
     * Threads' answer otherwise. Never throws.
     */
    public static boolean overlay(int threads) {
        boolean theirs = threads != 0;
        try {
            HookStatus.invoked(FamilyNames.FLOATING_TAB_BAR);
            String off = offBecause();
            HookStatus.counted(FamilyNames.FLOATING_TAB_BAR, off == null ? FLOATED : LEFT_TO_THREADS + off);
            String outcome = off == null ? "the tab bar floats" : "Threads lays out its own tab bar, " + off;
            if (!outcome.equals(lastLogged)) {
                lastLogged = outcome;
                Logger.printDebug(() -> "Floating tab bar: " + outcome);
            }
            return off == null || theirs;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FLOATING_TAB_BAR, "tab bar mode", failure);
            return theirs;
        }
    }

    /**
     * The color Threads paints the overlaid bar with, edge to edge, a Compose color. Kept for the
     * pill, and transparent while the switch is on, so only the pill shows. Never throws.
     */
    public static long barColor(long threads) {
        try {
            themeColor = threads;
            themeKnown = true;
            return on() ? TRANSPARENT : threads;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FLOATING_TAB_BAR, "bar color", failure);
            return threads;
        }
    }

    /**
     * The modifier Threads hands its bottom bar, with the pill added at its end while the switch
     * is on: a margin, a shadow and a ring, then the fill the tabs sit on. Never throws.
     */
    public static Object pill(Object modifier) {
        try {
            if (modifier == null || !themeKnown || !on()) return modifier;
            Object shape = pillShape();
            if (shape == null) return modifier;
            long theme = themeColor;
            float density = density();
            Object pill = padding(modifier, SIDE_MARGIN_DP, END_MARGIN_DP);
            pill = layer(pill, shape, ELEVATION_DP * density);
            pill = paint(pill, shape, ring(theme));
            // One pixel of the ring shows around the fill.
            pill = padding(pill, 1f / density, 1f / density);
            pill = paint(pill, shape, fill(theme));
            HookStatus.counted(FamilyNames.FLOATING_TAB_BAR, PAINTED);
            return pill;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FLOATING_TAB_BAR, "bar shape", failure);
            return modifier;
        }
    }

    /**
     * The modifier of one tab of the bottom bar, with whether it's the tab you're on, non-zero for
     * yes. The tab you're on gets a rounded highlight behind it while the switch is on. Never throws.
     */
    public static Object tab(Object modifier, int selected) {
        try {
            if (selected == 0 || modifier == null || !themeKnown || !on()) return modifier;
            Object shape = pillShape();
            if (shape == null) return modifier;
            Object tab = padding(modifier, HIGHLIGHT_SIDE_DP, HIGHLIGHT_END_DP);
            tab = paint(tab, shape, highlight(themeColor));
            HookStatus.counted(FamilyNames.FLOATING_TAB_BAR, HIGHLIGHTED);
            return tab;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FLOATING_TAB_BAR, "tab highlight", failure);
            return modifier;
        }
    }

    /**
     * The modifier of the compose button Threads keeps under the overlaid bar, with how far the bar
     * has slid away, as the Float Threads' own lambda for it answers: 0 while it's all there, 1 once
     * it's gone. While the switch is on, the button shows only as much as the bar has slid away, so
     * it doesn't show through the see-through pill, and while none of it shows it's shrunk to
     * nothing, so it takes no taps. Anything but a number leaves the button as Threads draws it.
     * Never throws.
     */
    public static Object button(Object modifier, Object hidden) {
        try {
            if (modifier == null || !on()) return modifier;
            if (!(hidden instanceof Number)) {
                HookStatus.counted(FamilyNames.FLOATING_TAB_BAR, NO_SLIDE);
                return modifier;
            }
            float alpha = buttonAlpha(((Number) hidden).floatValue());
            Object faded = fade(modifier, buttonScale(alpha), alpha);
            HookStatus.counted(FamilyNames.FLOATING_TAB_BAR, FADED);
            return faded;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FLOATING_TAB_BAR, "compose button", failure);
            return modifier;
        }
    }

    /**
     * How much of the compose button shows, from 0 to 1, for how far the bar has slid away. Threads
     * divides by the bar's height to get that, so it's not a number before the bar is measured,
     * and the button stays hidden then, as it is under Threads' own bar.
     */
    static float buttonAlpha(float hidden) {
        if (!(hidden > 0f)) return 0f;
        return Math.min(hidden, 1f);
    }

    /** The compose button's size, 1 for as drawn, and 0 while none of it shows, so it can't be tapped. */
    static float buttonScale(float alpha) {
        return alpha > 0f ? 1f : 0f;
    }

    /** Forgets the theme's color, as a fresh start of Threads would. For tests. */
    static void forgetTheme() {
        themeKnown = false;
        themeColor = 0L;
        lastLogged = null;
    }

    /** Whether the switch applies now. Reads no setting before they're ready. */
    private static boolean on() {
        return offBecause() == null;
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.FLOATING_TAB_BAR.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }

    private static float density() {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return density > 0f ? density : 1f;
    }

    /** The pill's fill: the theme's bar color, a little see-through, and lifted a touch on a dark bar. */
    static long fill(long theme) {
        if (!isSrgb(theme)) return theme;
        int argb = argb(theme);
        int rgb = isDark(argb) ? lift(argb, DARK_LIFT) : argb & 0xffffff;
        int alpha = ((argb >>> 24) * FILL_ALPHA) / 0xff;
        return color((alpha << 24) | rgb);
    }

    /** The hairline around the pill: faint white on a dark bar, faint black on a light one. */
    static long ring(long theme) {
        if (!isSrgb(theme)) return TRANSPARENT;
        return isDark(argb(theme)) ? color((DARK_RING_ALPHA << 24) | 0xffffff) : color(LIGHT_RING_ALPHA << 24);
    }

    /** The highlight behind the tab you're on: white on a dark bar, black on a light one, both faint. */
    static long highlight(long theme) {
        if (!isSrgb(theme)) return TRANSPARENT;
        return isDark(argb(theme)) ? color((DARK_HIGHLIGHT_ALPHA << 24) | 0xffffff) : color(LIGHT_HIGHLIGHT_ALPHA << 24);
    }

    /** Whether a Compose color is in sRGB, whose ARGB sits in its top half with color space 0 below. */
    static boolean isSrgb(long color) {
        return (color & 0x3fL) == 0;
    }

    static int argb(long color) {
        return (int) (color >>> 32);
    }

    /** The Compose color of an sRGB ARGB color. */
    static long color(int argb) {
        return (argb & 0xffffffffL) << 32;
    }

    static boolean isDark(int argb) {
        int r = (argb >> 16) & 0xff;
        int g = (argb >> 8) & 0xff;
        int b = argb & 0xff;
        return r * 299 + g * 587 + b * 114 < 128 * 1000;
    }

    /** The RGB of {@code argb} with {@code amount} out of 255 of white mixed in. */
    private static int lift(int argb, int amount) {
        int r = (argb >> 16) & 0xff;
        int g = (argb >> 8) & 0xff;
        int b = argb & 0xff;
        r += ((0xff - r) * amount) / 0xff;
        g += ((0xff - g) * amount) / 0xff;
        b += ((0xff - b) * amount) / 0xff;
        return (r << 16) | (g << 8) | b;
    }

    /**
     * Threads' padding of a modifier, {@code horizontal} dp on each side and {@code vertical} dp
     * above and below. The patch writes Threads' own call in; unpatched, the modifier comes back.
     */
    static Object padding(Object modifier, float horizontal, float vertical) {
        return modifier;
    }

    /**
     * Threads' graphics layer on a modifier, clipped to {@code shape} and casting a shadow
     * {@code elevation} pixels high. The patch writes Threads' own call in.
     */
    static Object layer(Object modifier, Object shape, float elevation) {
        return modifier;
    }

    /**
     * Threads' graphics layer on a modifier, drawn {@code scale} times its size and {@code alpha}
     * opaque, with no clip. The patch writes Threads' own call in; unpatched, the modifier comes back.
     */
    static Object fade(Object modifier, float scale, float alpha) {
        return modifier;
    }

    /** Threads' background of a modifier, {@code color} filling {@code shape}. The patch writes Threads' own call in. */
    static Object paint(Object modifier, Object shape, long color) {
        return modifier;
    }

    /** Threads' fully rounded shape, or null before the patch writes its read in. */
    static Object pillShape() {
        return null;
    }
}
