package app.southstar21.extension.youtubemusic.compat;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

import app.southstar21.extension.shared.compat.MorphePreferences;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.player.PlayerTweaksPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Settings of Morphe Patches' own YouTube Music patches that are known to break these patches,
 * found by patching YouTube Music with both and trying each one. The menu's Compatibility page
 * lists all of them, marks the ones that are on and can turn them off, and a toast says so once
 * whenever one goes from off to on.
 */
public final class Compatibility {
    /** Ids of the clashes the toast told about that are still on. Not a setting: Reset leaves it. */
    private static final String WARNED_KEY = "compat_morphe_warned";
    private static final long TOAST_DELAY_MS = 2500;

    private static SharedPreferences.OnSharedPreferenceChangeListener listener;
    private static boolean checkPending;

    private Compatibility() {
    }

    /** A Morphe Patches setting that breaks one of these patches while both are on. */
    public static final class Clash {
        final String id;
        /** Morphe Patches' preference key for it; resetting it turns the setting off. */
        final String key;
        /** The setting's name, as Morphe Patches' settings show it. */
        public final String setting;
        /** Where it is in Morphe Patches' settings. */
        public final String where;
        /** The patch of ours it breaks. */
        public final String ours;
        /** What goes wrong. */
        public final String problem;
        /** Whether YouTube Music needs a restart once it's turned off. */
        public final boolean restart;
        private final BooleanSupplier oursIncluded;
        private final BooleanSupplier oursOn;

        Clash(String id, String key, String setting, String where, String ours, String problem, boolean restart,
              BooleanSupplier oursIncluded, BooleanSupplier oursOn) {
            this.id = id;
            this.key = key;
            this.setting = setting;
            this.where = where;
            this.ours = ours;
            this.problem = problem;
            this.restart = restart;
            this.oursIncluded = oursIncluded;
            this.oursOn = oursOn;
        }

        /** Whether Morphe Patches' patch with this setting is in this YouTube Music. */
        public boolean theirsInBuild() {
            return MorpheSettings.inBuild(key);
        }

        /** Whether our patch it clashes with is in this YouTube Music. */
        public boolean oursInBuild() {
            try {
                return oursIncluded.getAsBoolean();
            } catch (Throwable t) {
                return false;
            }
        }

        /** Morphe Patches' setting is on, whether or not ours is. */
        public boolean theirsOn() {
            try {
                return theirsInBuild() && MorpheSettings.bool(key, false);
            } catch (Throwable t) {
                return false;
            }
        }

        /** Both sides on: the clash shows. */
        public boolean active() {
            try {
                return oursInBuild() && oursOn.getAsBoolean() && theirsOn();
            } catch (Throwable t) {
                return false;
            }
        }

        /** Where to find it: "In Morphe Patches' settings > Navigation > Navigation bar". */
        public String path() {
            return Tr.f("In Morphe Patches' settings > %s", where);
        }
    }

    private static final String GLASS_BAR = "Liquid Glass";
    private static final String NAVIGATION_BAR = "Navigation > Navigation bar";

    /** Every known clash, in the order the page lists them. */
    public static List<Clash> all() {
        BooleanSupplier glass = LiquidGlassNavBarPatch::isIncluded;
        BooleanSupplier always = () -> true;
        // With Morphe Patches' glass bar on, the Liquid Glass bar stands down (from the next start
        // on), so their settings that only clash with it don't.
        BooleanSupplier ourBar = () -> !morpheGlassBarOn();
        BooleanSupplier player = PlayerTweaksPatch::isIncluded;
        BooleanSupplier fades = () -> Settings.fadeIn() > 0 || Settings.fadeOut() > 0;
        return Arrays.asList(
                new Clash("glass_navigation_bar", GLASS_BAR_KEY,
                        "Enable glass navigation bar", NAVIGATION_BAR, GLASS_BAR,
                        "Both restyle the same tab bar and undo each other's layout on every frame, which made "
                                + "YouTube Music stutter. While it's on, the Liquid Glass bar stays off and Morphe Patches' "
                                + "glass bar shows, with its floating mini player instead of the docked album art.",
                        true, glass, always),
                new Clash("hide_navigation_bar", "morphe_music_hide_navigation_bar",
                        "Hide navigation bar", NAVIGATION_BAR, GLASS_BAR,
                        "The glass bar goes with the tab bar, and the mini player stretches across the bottom of "
                                + "the screen instead of docking beside it.",
                        true, glass, ourBar),
                new Clash("glass_miniplayer", "morphe_music_miniplayer_glass",
                        "Enable glass effect", "Player > Miniplayer", GLASS_BAR,
                        "Morphe Patches' square glass frame is drawn around the round album art docked beside the bar, "
                                + "and covers its progress ring.",
                        true, glass, ourBar),
                new Clash("crossfade", "morphe_music_crossfade_enabled",
                        "Enable crossfade", "Player > Crossfade", "Player tweaks (fades)",
                        "Both fade between songs. The fade out quiets a song's end before the crossfade starts, and "
                                + "the fade in lowers both songs while they play together, so the crossfade is "
                                + "hardly heard. Or set Fade in and Fade out to Off in Player tweaks.",
                        true, player, fades)
        );
    }

    /** The clashes that are on right now. Empty without Morphe Patches. */
    public static List<Clash> active() {
        List<Clash> active = new ArrayList<>();
        if (!MorpheSettings.installed()) return active;
        for (Clash clash : all()) if (clash.active()) active.add(clash);
        return active;
    }

    /** Morphe Patches' changed settings, for a report: {title, value, "clash" or ""}. Null without them. */
    public static List<String[]> changed() {
        SharedPreferences stored = MorpheSettings.installed() ? MorpheSettings.preferences() : null;
        if (stored == null) return null;
        List<String> clashing = new ArrayList<>();
        for (Clash clash : active()) clashing.add(clash.key);
        try {
            return MorphePreferences.changed(stored.getAll(), clashing);
        } catch (Throwable t) {
            return new ArrayList<>();
        }
    }

    /** Morphe Patches' preference key for their glass navigation bar. */
    private static final String GLASS_BAR_KEY = "morphe_music_navigation_bar_glass";

    /**
     * Whether Morphe Patches' own glass navigation bar is on. Both glass bars restyle the same tab
     * bar and put their own padding back on every frame, so the app drew only a few frames a
     * second: the Liquid Glass bar stays off while theirs is on.
     */
    public static boolean morpheGlassBarOn() {
        try {
            return MorpheSettings.inBuild(GLASS_BAR_KEY) && MorpheSettings.bool(GLASS_BAR_KEY, false);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether the Morphe Patches switch stored under {@code key} is in this app and on. */
    public static boolean morpheOn(String key) {
        try {
            return MorpheSettings.inBuild(key) && MorpheSettings.bool(key, false);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether the Morphe Patches choice stored under {@code key} is in this app and isn't {@code fallback}. */
    public static boolean morpheChanged(String key, String fallback) {
        try {
            return MorpheSettings.inBuild(key) && !fallback.equals(MorpheSettings.text(key, fallback));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether Morphe Patches' YouTube Music extension is in this app. */
    public static boolean morpheInstalled() {
        return MorpheSettings.installed();
    }

    /** Turns Morphe Patches' side of {@code clash} off. True if YouTube Music needs a restart for it. */
    public static boolean turnOff(Clash clash) {
        return MorpheSettings.reset(clash.key) && clash.restart;
    }

    /**
     * Called whenever YouTube Music's main screen gets focus: warns about a clash that came on
     * since the last look, and from then on watches Morphe Patches' settings, so turning one on
     * in their screen is told about right away.
     */
    public static void onFocus(Activity activity) {
        try {
            if (!MorpheSettings.installed()) return;
            watch();
            scheduleCheck(TOAST_DELAY_MS);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Compatibility check failed", t);
        }
    }

    /** Listens to Morphe Patches' preferences, once. Held here: Android keeps listeners weakly. */
    private static synchronized void watch() {
        if (listener != null) return;
        SharedPreferences prefs = MorpheSettings.preferences();
        if (prefs == null) return;
        Set<String> keys = new HashSet<>();
        for (Clash clash : all()) keys.add(clash.key);
        listener = (p, key) -> {
            if (key == null || keys.contains(key)) scheduleCheck(300);
        };
        prefs.registerOnSharedPreferenceChangeListener(listener);
    }

    /** A check a little later, after their setting has its new value in memory too. */
    private static void scheduleCheck(long delayMs) {
        synchronized (Compatibility.class) {
            if (checkPending) return;
            checkPending = true;
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            synchronized (Compatibility.class) {
                checkPending = false;
            }
            check();
        }, delayMs);
    }

    /**
     * A toast for each clash that came on since the last check. A clash that goes off is
     * forgotten, so turning it on again warns again.
     */
    private static void check() {
        try {
            Context context = Settings.context();
            if (context == null) return;
            List<Clash> active = active();
            Set<String> now = new HashSet<>();
            for (Clash clash : active) now.add(clash.id);
            Set<String> warned = Settings.storedSet(WARNED_KEY);
            List<Clash> fresh = new ArrayList<>();
            for (Clash clash : active) if (!warned.contains(clash.id)) fresh.add(clash);
            if (!warned.equals(now)) Settings.storeSet(WARNED_KEY, now);
            if (fresh.isEmpty()) return;
            // Android cuts a toast off after two lines, so it stays short.
            String message = Tr.n(fresh.size(), "A Morphe Patches setting now clashes with southstar21 Patches. See Compatibility.",
                    "%s Morphe Patches settings clash with southstar21 Patches. See Compatibility.");
            Toast.makeText(context, Tr.t(message), Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Compatibility check failed", t);
        }
    }
}
