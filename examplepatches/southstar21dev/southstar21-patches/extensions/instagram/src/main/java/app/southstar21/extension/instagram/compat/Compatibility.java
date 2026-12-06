package app.southstar21.extension.instagram.compat;

import android.app.Activity;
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

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.settings.Settings;

/**
 * Settings of other patch sources that are known to break these patches, found by patching
 * Instagram with both and trying each one. Only HushGram so far. The menu lists the ones that
 * are on and can turn them off, and a toast says so once when a new one shows up.
 */
public final class Compatibility {
    /** Ids of the clashes the toast already told about. Not a setting, so Reset leaves it alone. */
    private static final String SEEN_KEY = "compat_hushgram_seen";
    private static final long TOAST_DELAY_MS = 2500;

    private static boolean checkedThisRun;

    private Compatibility() {
    }

    /** A HushGram setting that breaks one of these patches while both are on. */
    public static final class Clash {
        final String id;
        /** HushGram's preference key for it; resetting it turns the setting off. */
        final String key;
        /** The setting's name, as HushGram's settings show it. */
        public final String setting;
        /** The section of HushGram's settings it's in. */
        public final String section;
        /** What goes wrong in these patches. */
        public final String problem;
        /** Whether HushGram needs Instagram restarted after it's changed. */
        public final boolean restart;
        private final BooleanSupplier hushOn;
        private final BooleanSupplier oursOn;

        Clash(String id, String key, String setting, String section, String problem, boolean restart,
              BooleanSupplier hushOn, BooleanSupplier oursOn) {
            this.id = id;
            this.key = key;
            this.setting = setting;
            this.section = section;
            this.problem = problem;
            this.restart = restart;
            this.hushOn = hushOn;
            this.oursOn = oursOn;
        }

        /** Where to turn it off, e.g. "HushGram settings > Tab bar > Glass tab bar". */
        public String where() {
            return "HushGram settings > " + section + " > " + setting;
        }

        boolean active() {
            try {
                return oursOn.getAsBoolean() && hushOn.getAsBoolean();
            } catch (Throwable t) {
                return false;
            }
        }
    }

    private static final String GLASS_TAB_BAR = "glass_tab_bar";
    private static final String TAB_BAR = "Tab bar";
    private static final String REELS = "Reels";

    /** Every known clash, in the order the menu lists them. */
    private static List<Clash> all() {
        BooleanSupplier bar = LiquidGlassNavBarPatch::barActive;
        return Arrays.asList(
                new Clash(GLASS_TAB_BAR, "hushgram_glass_tab_bar",
                        "Glass tab bar", TAB_BAR,
                        "HushGram restyles the same tab bar as the Navigation bar patch. The two fight over its "
                                + "size and the bar disappears.",
                        true,
                        () -> HushGram.inBuild("glassTabBar") && HushGram.bool("hushgram_glass_tab_bar", false),
                        bar),
                new Clash("slide_tabs", "hushgram_glass_tab_bar_slide",
                        "Slide across the tabs", TAB_BAR,
                        "Dragging along the bar moves HushGram's highlight, and the glass selection stays put.",
                        true,
                        () -> HushGram.inBuild("glassTabBar")
                                && HushGram.bool("hushgram_glass_tab_bar_slide", false),
                        bar),
                new Clash("hide_on_scroll", "hushgram_glass_tab_bar_hide_on_scroll",
                        "Hide the tab bar as you scroll", TAB_BAR,
                        "The bar doesn't slide all the way off: a strip of it and the blur under it stay at "
                                + "the bottom of the screen.",
                        true,
                        () -> HushGram.inBuild("glassTabBar")
                                && HushGram.bool("hushgram_glass_tab_bar_hide_on_scroll", false),
                        bar),
                new Clash("hide_on_reels", "hushgram_glass_tab_bar_reels_hide",
                        "Hide the tab bar on Reels", TAB_BAR,
                        "On Reels the bar doesn't slide all the way off: a strip of it stays at the bottom of "
                                + "the screen.",
                        true,
                        () -> !"NEVER".equals(HushGram.string("hushgram_glass_tab_bar_reels_hide", "NEVER")),
                        bar),
                new Clash("blur_reel_bars", "hushgram_blur_reel_bars",
                        "Blur the bars around a reel", REELS,
                        "On Reels the bar turns white and its icons disappear. Blur under Reels (Liquid Glass "
                                + "> Reels) blurs that part of the reel instead.",
                        false,
                        () -> HushGram.inBuild("reelBlurBars") && HushGram.bool("hushgram_blur_reel_bars", false),
                        () -> LiquidGlassNavBarPatch.barActive() && !LiquidGlassNavBarPatch.reelsBlurActive()),
                new Clash("fit_reel", "hushgram_fit_reel_screen",
                        "Show the whole reel", REELS,
                        "Does nothing while Blur under Reels (Liquid Glass > Reels) is on: it zooms every reel "
                                + "to fill the screen. Turn off one of the two.",
                        false,
                        () -> HushGram.inBuild("fullScreenBars") && HushGram.bool("hushgram_fit_reel_screen", false),
                        LiquidGlassNavBarPatch::reelsBlurActive)
        );
    }

    /** Whether HushGram's Glass tab bar is on next to the navigation bar, which hides the tab bar. */
    static boolean glassTabBarClash() {
        if (!HushGram.installed() || HushGram.paused()) return false;
        for (Clash clash : all()) if (clash.id.equals(GLASS_TAB_BAR)) return clash.active();
        return false;
    }

    /**
     * Called whenever Instagram's main screen gets focus: keeps the Glass tab bar badge up to date,
     * and starts watching HushGram's settings for a clash being turned on.
     */
    public static void onFocus(Activity activity) {
        if (!HushGram.installed()) return;
        ClashBadge.update(activity);
        ClashWarning.watch(activity);
    }

    /** The clash HushGram's setting {@code key} belongs to, if it's on right now; null otherwise. */
    static Clash activeFor(String key) {
        if (key == null || !HushGram.installed() || HushGram.paused()) return null;
        for (Clash clash : all()) if (clash.key.equals(key) && clash.active()) return clash;
        return null;
    }

    public static boolean hushGramInstalled() {
        return HushGram.installed();
    }

    /**
     * HushGram's settings that aren't at their defaults, as stored: it never stores a default, so
     * everything under its prefix is a change. Empty without HushGram. Never throws.
     */
    public static java.util.Map<String, ?> hushGramChanged() {
        java.util.Map<String, Object> changed = new java.util.HashMap<>();
        if (!HushGram.installed()) return changed;
        try {
            android.content.SharedPreferences prefs = HushGram.preferences();
            if (prefs == null) return changed;
            for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                if (e.getKey() != null && e.getKey().startsWith("hushgram_") && e.getValue() != null) {
                    changed.put(e.getKey(), e.getValue());
                }
            }
        } catch (Throwable ignored) {
            // Nothing readable.
        }
        return changed;
    }

    /** The name HushGram's settings show for {@code key}, if it's one of the known clashes; else null. */
    public static String clashTitle(String key) {
        for (Clash clash : all()) if (clash.key.equals(key)) return clash.setting;
        return null;
    }

    /** Whether HushGram's setting {@code key} is a known clash that's on right now. */
    public static boolean clashOn(String key) {
        try {
            return activeFor(key) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /** HushGram paused or in safe mode, so none of its settings can clash. */
    public static boolean hushGramPaused() {
        return HushGram.installed() && HushGram.paused();
    }

    /** The clashes that are on right now. Empty without HushGram, or while it's paused. */
    public static List<Clash> active() {
        List<Clash> active = new ArrayList<>();
        if (!HushGram.installed() || HushGram.paused()) return active;
        for (Clash clash : all()) if (clash.active()) active.add(clash);
        return active;
    }

    /**
     * Turns HushGram's side of {@code clash} off. True if Instagram needs a restart for it to
     * take effect.
     */
    public static boolean turnOff(Clash clash) {
        return HushGram.reset(clash.key) && clash.restart;
    }

    /** Turns every clash in {@code clashes} off. True if Instagram needs a restart. */
    public static boolean turnOffAll(List<Clash> clashes) {
        boolean restart = false;
        for (Clash clash : clashes) restart |= turnOff(clash);
        return restart;
    }

    /** Opens HushGram's settings. False if it couldn't. */
    public static boolean openHushGramSettings(Activity activity) {
        return HushGram.openSettings(activity);
    }

    /**
     * Once per launch, a little after Instagram is on screen: a toast if a clash is on that the
     * toast hasn't told about before. Turning one off and on again doesn't bring the toast back.
     */
    public static void checkOnLaunch(Activity activity) {
        if (checkedThisRun) return;
        checkedThisRun = true;
        if (!HushGram.installed()) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                // Glass tab bar has its own badge, which stays up until it's fixed.
                List<Clash> active = new ArrayList<>();
                for (Clash clash : active()) if (!clash.id.equals(GLASS_TAB_BAR)) active.add(clash);
                Set<String> now = new HashSet<>();
                for (Clash clash : active) now.add(clash.id);
                Set<String> seen = Settings.storedSet(SEEN_KEY);
                if (seen.containsAll(now)) return;
                seen.addAll(now);
                Settings.storeSet(SEEN_KEY, seen);
                // Android cuts a toast off after two lines, so it stays short.
                String message;
                if (active.size() == 1) {
                    message = "A HushGram setting clashes with southstar21 Patches. See Compatibility.";
                } else {
                    message = active.size() + " HushGram settings clash with southstar21 Patches. See Compatibility.";
                }
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
            } catch (Throwable t) {
                Log.e(InstagramHooks.TAG, "Compatibility check failed", t);
            }
        }, TOAST_DELAY_MS);
    }
}
