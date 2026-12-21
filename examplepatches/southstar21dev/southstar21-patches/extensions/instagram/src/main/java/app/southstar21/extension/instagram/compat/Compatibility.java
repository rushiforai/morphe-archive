package app.southstar21.extension.instagram.compat;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;

import app.southstar21.extension.instagram.BuildConfig;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.settings.Settings;

/**
 * Settings of other patch sources that are known to break these patches, found by patching
 * Instagram with both and trying each one: HushGram and Piko. The menu always lists what's known
 * about each, shows the ones that are on right now and can turn them off, and a toast says so
 * once when a new one shows up.
 */
public final class Compatibility {
    /** Ids of the clashes the toast already told about. Not a setting, so Reset leaves it alone. */
    private static final String SEEN_KEY = "compat_hushgram_seen";
    private static final long TOAST_DELAY_MS = 2500;

    /** The Instagram release these patches target, from the patches' one place for it: "459". */
    private static final String PATCHED_RELEASE = BuildConfig.INSTAGRAM_VERSION.split("\\.")[0];
    /** The Instagram build Piko 3.12.0 was tested on, and the release it supports. */
    private static final String PIKO_TESTED_ON = "456.1";
    private static final String PIKO_RELEASE = PIKO_TESTED_ON.split("\\.")[0];

    private static boolean checkedThisRun;

    private Compatibility() {
    }

    /** The other patch sets people combine with these. */
    public enum Source {
        HUSHGRAM("HushGram", "Tested with HushGram 0.0.26 on Instagram " + PATCHED_RELEASE + ".",
                "Its settings open from the top of Instagram's Settings and activity."),
        PIKO("Piko", "Tested with Piko 3.12.0 on Instagram " + PIKO_TESTED_ON + ".",
                "Its settings open from Instagram's Settings and activity.");

        public final String title;
        /** Which versions the list was made with. */
        public final String tested;
        /** Where its settings are, for when they can't be opened from here. */
        public final String settingsHint;

        Source(String title, String tested, String settingsHint) {
            this.title = title;
            this.tested = tested;
            this.settingsHint = settingsHint;
        }

        /** Whether its patches are in this Instagram. */
        public boolean installed() {
            return this == HUSHGRAM ? HushGram.installed() : Piko.installed();
        }

        /** Paused as a whole (HushGram only), so none of its settings can clash. */
        public boolean paused() {
            return this == HUSHGRAM && HushGram.installed() && HushGram.paused();
        }

        /** Its preferences, where its switches live. Null without a context. */
        SharedPreferences preferences() {
            return this == HUSHGRAM ? HushGram.preferences() : Piko.preferences();
        }

        /** The prefix of every key it stores; null when its keys share none. */
        String keyPrefix() {
            return this == HUSHGRAM ? "hushgram_" : null;
        }
    }

    /** A setting of another patch set that breaks one of these patches while both are on. */
    public static final class Clash {
        public final Source source;
        final String id;
        /** Its preference key; turning it off resets or clears it. */
        final String key;
        /** The setting's name, as its own settings show it. */
        public final String setting;
        /** The section of its settings it's in. */
        public final String section;
        /** The patch of ours it clashes with, as this menu names it. */
        public final String ours;
        /** What goes wrong. */
        public final String problem;
        /** What these patches do about it. */
        public final String handled;
        /** Whether Instagram needs a restart after it's changed. */
        public final boolean restart;
        private final BooleanSupplier theirsOn;
        private final BooleanSupplier oursOn;

        Clash(Source source, String id, String key, String setting, String section, String ours, String problem,
              String handled, boolean restart, BooleanSupplier theirsOn, BooleanSupplier oursOn) {
            this.source = source;
            this.id = id;
            this.key = key;
            this.setting = setting;
            this.section = section;
            this.ours = ours;
            this.problem = problem;
            this.handled = handled;
            this.restart = restart;
            this.theirsOn = theirsOn;
            this.oursOn = oursOn;
        }

        /** Where to turn it off, e.g. "HushGram settings > Liquid glass > Glass tab bar". */
        public String where() {
            return source.title + " settings > " + section + " > " + setting;
        }

        boolean active() {
            try {
                return oursOn.getAsBoolean() && theirsOn.getAsBoolean();
            } catch (Throwable t) {
                return false;
            }
        }

        /** Whether their setting is on, ours on or not. */
        boolean theirsOn() {
            try {
                return theirsOn.getAsBoolean();
            } catch (Throwable t) {
                return false;
            }
        }
    }

    /**
     * Something found by patching or using both that needs nothing turned off: a clash these
     * patches now work around, or a limit to know about. Shown as information only.
     */
    public static final class Note {
        public final Source source;
        /** Their side: a patch or setting, as they name it. */
        public final String theirs;
        /** Our side, as this menu names it. */
        public final String ours;
        public final String problem;
        public final String handled;

        Note(Source source, String theirs, String ours, String problem, String handled) {
            this.source = source;
            this.theirs = theirs;
            this.ours = ours;
            this.problem = problem;
            this.handled = handled;
        }
    }

    private static final String GLASS_TAB_BAR = "glass_tab_bar";
    private static final String NAVIGATION_BAR = "Navigation bar";

    /** Every known clash, in the order the menu lists them. */
    private static List<Clash> all() {
        Source h = Source.HUSHGRAM;
        BooleanSupplier bar = LiquidGlassNavBarPatch::barActive;
        return Arrays.asList(
                new Clash(h, GLASS_TAB_BAR, "hushgram_glass_tab_bar",
                        "Glass tab bar", "Liquid glass", NAVIGATION_BAR,
                        "Both restyle the same tab bar. Ours takes its place, so HushGram's glass bar never "
                                + "shows and its look and size settings do nothing.",
                        "Can't be shared, so keep the one you want to see. With HushGram before 0.0.26 the "
                                + "bar could disappear; then a badge at the bottom of the screen leads here, "
                                + "since the way to this menu goes with the bar.",
                        true,
                        () -> HushGram.inBuild("glassTabBar") && HushGram.bool("hushgram_glass_tab_bar", false),
                        bar),
                new Clash(h, "slide_tabs", "hushgram_glass_tab_bar_slide",
                        "Slide across the tabs", "Tab bar", NAVIGATION_BAR,
                        "Dragging along the bar moves HushGram's highlight, and the glass selection stays put.",
                        "Nothing to share: it belongs to HushGram's glass tab bar. Turn it off here.",
                        true,
                        () -> HushGram.inBuild("glassTabBar")
                                && HushGram.bool("hushgram_glass_tab_bar_slide", false),
                        bar),
                new Clash(h, "hide_on_scroll", "hushgram_glass_tab_bar_hide_on_scroll",
                        "Hide the tab bar as you scroll", "Tab bar", NAVIGATION_BAR,
                        "The bar doesn't slide all the way off: a strip of it and the blur under it stay at "
                                + "the bottom of the screen.",
                        "Our bar has Shrink while scrolling for this. Turn HushGram's off here.",
                        true,
                        () -> HushGram.inBuild("glassTabBar")
                                && HushGram.bool("hushgram_glass_tab_bar_hide_on_scroll", false),
                        bar),
                new Clash(h, "hide_on_reels", "hushgram_glass_tab_bar_reels_hide",
                        "Hide the tab bar on Reels", "Tab bar", NAVIGATION_BAR,
                        "On Reels the bar doesn't slide all the way off: a strip of it stays at the bottom of "
                                + "the screen.",
                        "Reels glass keeps working while the bar is slid off. The strip left behind "
                                + "can't be fixed from our side.",
                        true,
                        () -> HushGram.inBuild("glassTabBar")
                                && !"NEVER".equals(HushGram.string("hushgram_glass_tab_bar_reels_hide", "NEVER")),
                        bar),
                new Clash(h, "blur_reel_bars", "hushgram_blur_reel_bars",
                        "Blur the bars around a reel", "Liquid glass", "Liquid Glass > Reels glass",
                        "On Reels the bar turns white and its icons disappear.",
                        "With Reels glass on, ours blurs that part of the reel and keeps the bar right, "
                                + "so it only clashes with Reels glass off. Keeping HushGram's turns Blur "
                                + "under Reels on.",
                        false,
                        () -> HushGram.inBuild("reelBlurBars") && HushGram.bool("hushgram_blur_reel_bars", false),
                        () -> LiquidGlassNavBarPatch.barActive() && !LiquidGlassNavBarPatch.reelsBlurActive()),
                new Clash(h, "fit_reel", "hushgram_fit_reel_screen",
                        "Show the whole reel", "Reels", "Liquid Glass > Reels glass",
                        "Does nothing: Reels glass zooms every reel to fill the screen.",
                        "The two want opposite things, so turn off one of them.",
                        false,
                        () -> HushGram.inBuild("fullScreenBars") && HushGram.bool("hushgram_fit_reel_screen", false),
                        LiquidGlassNavBarPatch::reelsBlurActive),
                new Clash(h, "match_frame_rate", "hushgram_match_video_frame_rate",
                        "Match the video's frame rate", "Layout", "Navigation bar > Blur videos behind the bar",
                        "Reels and videos stutter. HushGram sees the videos Blur videos plays and locks the "
                                + "whole screen to their frame rate, glass and scrolling included.",
                        "Without Blur videos, Instagram plays videos where HushGram doesn't look. Can't be "
                                + "shared, so turn off one of the two.",
                        false,
                        () -> HushGram.inBuild("refreshRate")
                                && HushGram.bool("hushgram_match_video_frame_rate", false),
                        LiquidGlassNavBarPatch::blurVideosActive)
        );
    }

    /** What's known that needs nothing turned off, in the order the menu lists it. */
    private static List<Note> notes() {
        Source h = Source.HUSHGRAM;
        Source p = Source.PIKO;
        return Arrays.asList(
                new Note(h, "Stop Reels scrolling", "Disable Reels",
                        "HushGram refused to patch next to Disable Reels.",
                        "Fixed: Disable Reels hooks in where HushGram doesn't look. Both patch in either "
                                + "order."),
                new Note(h, "Hide suggested posts", "Disable Reels",
                        "HushGram refused to patch next to Disable Reels.",
                        "Fixed: Disable Reels filters Explore at another step. Both patch in either order."),
                new Note(h, "Keep a seek bar on Reels", "Liquid Glass > Reels glass",
                        "HushGram refused to patch next to Reels glass's seek bar on every reel.",
                        "Fixed: both read the same setting and now patch together. With both on, every "
                                + "reel keeps its seek bar."),
                new Note(h, "Smoother video playback", "Navigation bar > Blur videos behind the bar",
                        "HushGram plays reels and feed videos on a layer of their own, which the glass "
                                + "can't see through. Blur videos needs them drawn with the rest of the app.",
                        "While Blur videos is on, the video player follows it, so HushGram's setting does "
                                + "nothing there. Turn Blur videos off to use HushGram's."),
                new Note(h, "Space above the tab bar", "Liquid Glass > Reels glass",
                        "HushGram moves a reel and its caption up from the tab bar.",
                        "With Reels glass on, reels run on behind our bar and their caption sits just "
                                + "above it, so HushGram's space does nothing. Turn Reels glass off to use it."),
                new Note(p, "Instagram version", "All patches",
                        "Piko supports Instagram " + PIKO_RELEASE + ", these patches " + PATCHED_RELEASE + ". On "
                                + PATCHED_RELEASE + " Piko's Add settings fails, "
                                + "even without these patches, and every Piko patch with it.",
                        "On " + PIKO_RELEASE + " both patch together, in either order, and nothing clashes."),
                new Note(p, "Custom emoji font", NAVIGATION_BAR,
                        "Piko's font patch refused to patch next to the Navigation bar's preview.",
                        "Fixed: the preview leaves alone what Piko counts. Both patch in either order.")
        );
    }

    /** Every known clash of {@code source}, on or not. */
    public static List<Clash> clashes(Source source) {
        List<Clash> list = new ArrayList<>();
        for (Clash clash : all()) if (clash.source == source) list.add(clash);
        return list;
    }

    /** The notes about {@code source}. */
    public static List<Note> notes(Source source) {
        List<Note> list = new ArrayList<>();
        for (Note note : notes()) if (note.source == source) list.add(note);
        return list;
    }

    /** Whether {@code clash} is on right now. */
    public static boolean isOn(Clash clash) {
        return clash.source.installed() && !clash.source.paused() && clash.active();
    }

    /** Whether HushGram's Glass tab bar is on next to the navigation bar, which hides the tab bar. */
    static boolean glassTabBarClash() {
        if (!HushGram.installed() || HushGram.paused()) return false;
        for (Clash clash : all()) if (clash.id.equals(GLASS_TAB_BAR)) return clash.active();
        return false;
    }

    /** Whether HushGram's Glass tab bar itself is on, whether or not ours is. */
    static boolean glassTabBarOn() {
        if (!HushGram.installed() || HushGram.paused()) return false;
        for (Clash clash : all()) if (clash.id.equals(GLASS_TAB_BAR)) return clash.theirsOn();
        return false;
    }

    /**
     * Called whenever Instagram's main screen gets focus: keeps the Glass tab bar badge up to date,
     * and starts watching the other sets' settings for a clash being turned on.
     */
    public static void onFocus(Activity activity) {
        boolean hush = HushGram.installed();
        if (!hush && !Piko.installed()) return;
        if (hush) ClashBadge.update(activity);
        ClashWarning.watch(activity);
    }

    /** The clash {@code source}'s setting {@code key} belongs to, if it's on right now; null otherwise. */
    static Clash activeFor(Source source, String key) {
        if (key == null || !source.installed() || source.paused()) return null;
        for (Clash clash : all()) {
            if (clash.source == source && clash.key.equals(key) && clash.active()) return clash;
        }
        return null;
    }

    public static boolean hushGramInstalled() {
        return HushGram.installed();
    }

    /**
     * The settings of {@code source} that aren't at their defaults, as stored: HushGram never
     * stores a default, so everything under its prefix is a change; Piko stores what was
     * touched. Empty without it. Never throws.
     */
    public static java.util.Map<String, ?> changed(Source source) {
        java.util.Map<String, Object> changed = new java.util.HashMap<>();
        if (!source.installed()) return changed;
        try {
            SharedPreferences prefs = source.preferences();
            if (prefs == null) return changed;
            String prefix = source.keyPrefix();
            for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                if (e.getKey() != null && e.getValue() != null
                        && (prefix == null || e.getKey().startsWith(prefix))) {
                    changed.put(e.getKey(), e.getValue());
                }
            }
        } catch (Throwable ignored) {
            // Nothing readable.
        }
        return changed;
    }

    /** HushGram's changed settings, see {@link #changed}. */
    public static java.util.Map<String, ?> hushGramChanged() {
        return changed(Source.HUSHGRAM);
    }

    /** The name the settings show for {@code key}, if it's one of the known clashes; else null. */
    public static String clashTitle(String key) {
        for (Clash clash : all()) if (clash.key.equals(key)) return clash.setting;
        return null;
    }

    /** Whether the setting {@code key} (of any source) is a known clash that's on right now. */
    public static boolean clashOn(String key) {
        try {
            for (Source source : Source.values()) if (activeFor(source, key) != null) return true;
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    /** The clashes of {@code source} that are on right now. Empty without it, or while it's paused. */
    public static List<Clash> active(Source source) {
        if (!source.installed() || source.paused()) return Collections.emptyList();
        List<Clash> active = new ArrayList<>();
        for (Clash clash : all()) if (clash.source == source && clash.active()) active.add(clash);
        return active;
    }

    /** Every clash that's on right now, of any source. */
    public static List<Clash> active() {
        List<Clash> active = new ArrayList<>();
        for (Source source : Source.values()) active.addAll(active(source));
        return active;
    }

    /**
     * Turns {@code clash}'s setting off, through its own settings. True if Instagram needs a
     * restart for it to take effect.
     */
    public static boolean turnOff(Clash clash) {
        return switchOff(clash) && clash.restart;
    }

    /** Turns {@code clash}'s setting off, through its own settings. False if that didn't work. */
    static boolean switchOff(Clash clash) {
        return clash.source == Source.HUSHGRAM ? HushGram.reset(clash.key) : Piko.turnOff(clash.key);
    }

    /** Opens {@code source}'s settings. False if it couldn't. */
    public static boolean openSettings(Source source, Activity activity) {
        return source == Source.HUSHGRAM ? HushGram.openSettings(activity) : Piko.openSettings(activity);
    }

    /**
     * Once per launch, a little after Instagram is on screen: a toast if a clash is on, or one of
     * our changes has stood down (see {@link Yields}), that the toast hasn't told about before.
     * Turning one off and on again doesn't bring the toast back.
     */
    public static void checkOnLaunch(Activity activity) {
        if (checkedThisRun) return;
        checkedThisRun = true;
        if (!HushGram.installed() && !Piko.installed()) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                // Glass tab bar has its own badge, which stays up until it's fixed.
                List<Clash> active = new ArrayList<>();
                for (Clash clash : active()) if (!clash.id.equals(GLASS_TAB_BAR)) active.add(clash);
                List<Yields.Yield> yields = Yields.active();
                Set<String> now = new HashSet<>();
                Set<Source> sources = new HashSet<>();
                for (Clash clash : active) {
                    now.add(seenId(clash));
                    sources.add(clash.source);
                }
                for (Yields.Yield yield : yields) now.add(Yields.seenId(yield));
                Set<String> seen = Settings.storedSet(SEEN_KEY);
                if (seen.containsAll(now)) return;
                seen.addAll(now);
                Settings.storeSet(SEEN_KEY, seen);
                // Android cuts a toast off after two lines, so it stays short.
                String message;
                if (!yields.isEmpty() && !active.isEmpty()) {
                    message = (active.size() + yields.size()) + " settings overlap with other patches. Pick whose "
                            + "to keep in Compatibility.";
                } else if (yields.size() == 1) {
                    Yields.Yield yield = yields.get(0);
                    message = yield.toastText();
                } else if (!yields.isEmpty()) {
                    message = yields.size() + " settings overlap with other patches. Pick whose to keep in "
                            + "Compatibility.";
                } else if (sources.size() > 1) {
                    message = active.size() + " settings of other patches clash with southstar21 Patches. "
                            + "See Compatibility.";
                } else if (active.size() == 1) {
                    message = "A " + active.get(0).source.title
                            + " setting clashes with southstar21 Patches. See Compatibility.";
                } else {
                    message = active.size() + " " + active.get(0).source.title
                            + " settings clash with southstar21 Patches. See Compatibility.";
                }
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
            } catch (Throwable t) {
                Log.e(InstagramHooks.TAG, "Compatibility check failed", t);
            }
        }, TOAST_DELAY_MS);
    }

    /** HushGram's ids are stored bare, as they were before Piko was added. */
    private static String seenId(Clash clash) {
        if (clash.source == Source.HUSHGRAM) return clash.id;
        return clash.source.name().toLowerCase(Locale.ROOT) + ":" + clash.id;
    }
}
