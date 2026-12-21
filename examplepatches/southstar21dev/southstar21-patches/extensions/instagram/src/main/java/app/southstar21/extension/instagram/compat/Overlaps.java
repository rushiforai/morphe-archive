package app.southstar21.extension.instagram.compat;

import android.content.SharedPreferences;

import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Settings;

/**
 * What the Compatibility page asks about: every setting of HushGram or Piko that's on right now
 * and changes something ours changes too, a {@link Compatibility.Clash} or a {@link Yields.Yield},
 * with the choice of whose to keep.
 * <p>
 * Nothing is turned off until the user picks. Keeping theirs turns our side off (a clash) or
 * leaves it paused as it is (a yield). Keeping ours turns their setting off through their own
 * settings. Either takes effect after a restart, and a pick changed again before the restart puts
 * back what the first one turned off.
 */
public final class Overlaps {
    /** Whose setting stays. */
    public enum Side { NONE, THEIRS, OURS }

    /** One overlap, as the page shows it. */
    public static final class Overlap {
        public final Compatibility.Source source;
        final String id;
        /** What both change, in a word or two: "Font", "Tab bar". */
        public final String topic;
        /** Their setting, as their settings name it. */
        public final String theirs;
        /** Ours, as this menu names it. */
        public final String ours;
        /** The line icon for its tile, and the tile's color. */
        public final String icon;
        public final int color;
        /** Instagram closes as it opens while both are on. */
        public final boolean crash;
        /**
         * Why their setting can't be turned off from here, with where to do it instead; null when
         * it can.
         */
        public final String cantTurnOff;
        final Compatibility.Clash clash;
        final Yields.Yield yield;

        private Overlap(Compatibility.Clash clash, Yields.Yield yield, Topic topic, String cantTurnOff) {
            this.clash = clash;
            this.yield = yield;
            this.source = clash != null ? clash.source : yield.source;
            this.id = clash != null ? "clash:" + clash.id : "yield:" + yield.id;
            this.theirs = clash != null ? clash.setting : yield.theirs;
            this.ours = clash != null ? clash.ours : yield.ours;
            this.topic = topic.name;
            this.icon = topic.icon;
            this.color = topic.color;
            this.crash = topic.crash;
            this.cantTurnOff = cantTurnOff;
        }

        /** Where their setting is, e.g. "HushGram settings > Layout > Font". */
        public String where() {
            return clash != null ? clash.where() : yield.where();
        }
    }

    /** How the page names and draws an overlap. */
    private static final class Topic {
        final String name, icon;
        final int color;
        final boolean crash;
        /** Their preference keys, which keeping ours turns off. Empty: nothing to turn off from here. */
        final String[] keys;

        Topic(String name, String icon, int color, boolean crash, String... keys) {
            this.name = name;
            this.icon = icon;
            this.color = color;
            this.crash = crash;
            this.keys = keys;
        }
    }

    private static final int INDIGO = SystemColors.INDIGO, RED = 0xFFFF453A, PURPLE = SystemColors.PURPLE_LIGHT, BLUE = SystemColors.BLUE,
            ORANGE = SystemColors.ORANGE, SLATE = 0xFF6E7A99, PINK = SystemColors.PINK, CYAN = 0xFF32ADE6, GREEN = SystemColors.GREEN,
            VIOLET = SystemColors.PURPLE, TEAL = 0xFF40C8E0;

    private static final Map<String, Topic> TOPICS = new HashMap<>();

    static {
        // Clashes: their key is the clash's own.
        TOPICS.put("clash:glass_tab_bar", new Topic("Tab bar", "tabs", INDIGO, false));
        TOPICS.put("clash:slide_tabs", new Topic("Sliding across tabs", "touch", INDIGO, false));
        TOPICS.put("clash:hide_on_scroll", new Topic("Bar while scrolling", "scroll", INDIGO, false));
        TOPICS.put("clash:hide_on_reels", new Topic("Bar on Reels", "reels", PINK, false));
        TOPICS.put("clash:blur_reel_bars", new Topic("Bars around reels", "reels", PINK, false));
        TOPICS.put("clash:fit_reel", new Topic("Reel size", "expand", PINK, false));
        TOPICS.put("clash:match_frame_rate", new Topic("Video frame rate", "video", TEAL, false));
        // Yields.
        TOPICS.put("yield:bar_screen_edges", new Topic("Glass", "frost", RED, true, "hushgram_glass_screen_edges"));
        TOPICS.put("yield:bar_top_bar_band", new Topic("Blur under the bar", "frost", RED, true,
                "hushgram_see_through_home_top_bar"));
        TOPICS.put("yield:bar_activity_edges", new Topic("Blur under the bar", "frost", RED, true,
                "hushgram_glass_activity_edges"));
        TOPICS.put("yield:look_accent", new Topic("Colors", "palette", PURPLE, false, "hushgram_accent_color"));
        TOPICS.put("yield:look_black", new Topic("Dark mode", "moon", SLATE, false));
        TOPICS.put("yield:look_font", new Topic("Font", "type", BLUE, false, "hushgram_font"));
        TOPICS.put("yield:look_header", new Topic("Home header", "text", VIOLET, false,
                "hushgram_header_text", "hushgram_header_picture"));
        TOPICS.put("yield:look_ring_color", new Topic("Story rings", "ring", ORANGE, false, "hushgram_story_ring_color"));
        TOPICS.put("yield:look_ring_size", new Topic("Story size", "stories", ORANGE, false, "hushgram_story_ring_size"));
        TOPICS.put("yield:look_story_bar", new Topic("Story progress bar", "timer", ORANGE, false,
                "hushgram_thicker_story_bar"));
        TOPICS.put("yield:look_post_corners", new Topic("Post corners", "corner", CYAN, false,
                "hushgram_rounded_post_corners"));
        TOPICS.put("yield:look_ambient", new Topic("Glow around posts", "light", ORANGE, false, "hushgram_ambient_light"));
        TOPICS.put("yield:look_reel_bars", new Topic("Glow on Reels", "reels", PINK, false, "hushgram_blur_reel_bars"));
        TOPICS.put("yield:look_glass_chat", new Topic("Chats", "message", GREEN, false, "hushgram_glass_chat"));
        TOPICS.put("yield:look_screen_edges", new Topic("Frosted edges", "frost", CYAN, false,
                "hushgram_glass_screen_edges"));
        TOPICS.put("yield:look_material_you", new Topic("Colors", "palette", PURPLE, false, "material_you_theme"));
        TOPICS.put("yield:look_amoled", new Topic("Dark mode", "moon", SLATE, false, "amoled_theme"));
        TOPICS.put("yield:look_piko_font", new Topic("Font", "type", BLUE, false));
        TOPICS.put("yield:look_piko_rings", new Topic("Story size", "stories", ORANGE, false, "customise_story_ring_size"));
    }

    /** Piko's story ring size when it's left as Instagram has it. */
    private static final String PIKO_RING_DEFAULT = "100";

    /** Overlaps where theirs was kept. Kept across launches, so they stop asking. */
    private static final String KEPT_KEY = "compat_kept_theirs";

    /** Picks made since Instagram started, by id: they show as picked until the restart. */
    private static final Map<String, Side> picked = new HashMap<>();
    /** Overlaps picked since Instagram started, so they stay listed after their setting goes off. */
    private static final Map<String, Overlap> pickedOverlaps = new HashMap<>();
    /**
     * Their values before keeping ours turned them off, to put back if the pick changes. By
     * overlap and key: two overlaps can share a key, and each puts back only what it turned off.
     */
    private static final Map<String, Object> theirsBefore = new HashMap<>();
    private static final Object MISSING = new Object();

    private Overlaps() {
    }

    /**
     * The overlaps of {@code source} that are on right now, plus the ones picked since Instagram
     * started. Empty without it, or while it's paused.
     */
    public static List<Overlap> now(Compatibility.Source source) {
        List<Overlap> list = new ArrayList<>();
        if (!source.installed() || source.paused()) return list;
        List<String> seen = new ArrayList<>();
        for (Yields.Yield yield : Yields.known(source)) {
            String id = "yield:" + yield.id;
            if (Yields.isOn(yield) || picked.containsKey(id)) {
                list.add(overlap(null, yield));
                seen.add(id);
            }
        }
        for (Compatibility.Clash clash : Compatibility.clashes(source)) {
            String id = "clash:" + clash.id;
            if (Compatibility.isOn(clash) || picked.containsKey(id)) {
                list.add(overlap(clash, null));
                seen.add(id);
            }
        }
        // A pick that ended both sides' overlap (ours turned off by keeping theirs) stays listed.
        for (Overlap o : pickedOverlaps.values()) {
            if (o.source == source && !seen.contains(o.id)) list.add(o);
        }
        return list;
    }

    private static Overlap overlap(Compatibility.Clash clash, Yields.Yield yield) {
        String id = clash != null ? "clash:" + clash.id : "yield:" + yield.id;
        Overlap known = pickedOverlaps.get(id);
        if (known != null) return known;
        Topic topic = TOPICS.get(id);
        if (topic == null) topic = new Topic(clash != null ? clash.setting : yield.theirs, "warning", ORANGE, false);
        String cant = null;
        if (yield != null && topic.keys.length == 0) {
            cant = yield.ignoresPause()
                    ? "It's a " + yield.source.title + " patch, not a switch. Patch Instagram again without it."
                    : "Turn it off in " + yield.where() + ".";
        }
        return new Overlap(clash, yield, topic, cant);
    }

    /** How many of {@code source}'s overlaps have no pick yet. */
    public static int toPick(Compatibility.Source source) {
        int n = 0;
        for (Overlap o : now(source)) if (side(o) == Side.NONE) n++;
        return n;
    }

    /** Whose setting {@code o} keeps: picked since the start, or theirs kept before. */
    public static Side side(Overlap o) {
        Side now = picked.get(o.id);
        if (now != null) return now;
        if (!Settings.storedSet(KEPT_KEY).contains(o.id)) return Side.NONE;
        // Theirs was kept by changing our switch, and it's been changed back since: it's a new clash to pick.
        if (o.clash != null && oursSwitch(o) != null && Compatibility.isOn(o.clash)) return Side.NONE;
        return Side.THEIRS;
    }

    /**
     * Keeps {@code side}'s setting of {@code o}. True when something changed that a restart
     * applies. Never throws.
     */
    public static boolean keep(Overlap o, Side side) {
        try {
            if (side == Side.NONE || side(o) == side) return false;
            if (side == Side.OURS && o.cantTurnOff != null) return false;
            boolean changed = side == Side.OURS ? keepOurs(o) : keepTheirs(o);
            picked.put(o.id, side);
            pickedOverlaps.put(o.id, o);
            Set<String> kept = Settings.storedSet(KEPT_KEY);
            if (side == Side.THEIRS) kept.add(o.id);
            else kept.remove(o.id);
            Settings.storeSet(KEPT_KEY, kept);
            return changed;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Turns their setting off, and ours back on if keeping theirs turned it off. */
    private static boolean keepOurs(Overlap o) {
        boolean changed = restoreOurs(o);
        SharedPreferences prefs = o.source.preferences();
        for (String key : keys(o)) {
            String before = o.id + "|" + key;
            if (prefs != null && !theirsBefore.containsKey(before)) {
                Object value = prefs.getAll().get(key);
                theirsBefore.put(before, value == null ? MISSING : value);
            }
            changed |= turnOff(o.source, key);
        }
        return changed;
    }

    /**
     * Puts their setting back if keeping ours turned it off, and changes our switch for a clash:
     * off, or on for Reels glass. A yield's side of ours already stands down while theirs is on.
     */
    private static boolean keepTheirs(Overlap o) {
        boolean changed = restoreTheirs(o);
        BooleanSetting ours = oursSwitch(o);
        boolean to = turnsOn(o);
        if (ours != null && ours.get() != to) {
            ourBefore.put(o.id, new Object[]{ours, !to});
            ours.set(to);
            changed = true;
        }
        return changed;
    }

    /** Our switch and its value before keeping theirs changed it, by overlap. */
    private static final Map<String, Object[]> ourBefore = new HashMap<>();

    private static boolean restoreOurs(Overlap o) {
        Object[] before = ourBefore.remove(o.id);
        if (before == null) return false;
        ((BooleanSetting) before[0]).set((Boolean) before[1]);
        return true;
    }

    /**
     * HushGram's Blur the bars around a reel only clashes with Reels glass off, so keeping it
     * turns Reels glass on, where it can take effect (it needs Blur videos, glass rather than
     * Solid, and Android 12), instead of the whole Navigation bar off.
     */
    private static boolean blurInstead(Overlap o) {
        if (o.clash == null || !"blur_reel_bars".equals(o.clash.id)) return false;
        BooleanSetting videos = LiquidGlassNavBarPatch.blurVideosSwitch();
        return videos != null && videos.get() && !LiquidGlassNavBarPatch.solidChosen()
                && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S;
    }

    /** Whether keeping theirs turns our switch on (Reels glass) rather than off. */
    private static boolean turnsOn(Overlap o) {
        return blurInstead(o);
    }

    private static boolean restoreTheirs(Overlap o) {
        SharedPreferences prefs = o.source.preferences();
        if (prefs == null) return false;
        boolean changed = false;
        SharedPreferences.Editor edit = prefs.edit();
        for (String key : keys(o)) {
            String before = o.id + "|" + key;
            if (!theirsBefore.containsKey(before)) continue;
            Object value = theirsBefore.remove(before);
            if (value == MISSING) edit.remove(key);
            else if (value instanceof Boolean) edit.putBoolean(key, (Boolean) value);
            else if (value instanceof String) edit.putString(key, (String) value);
            else if (value instanceof Integer) edit.putInt(key, (Integer) value);
            else if (value instanceof Long) edit.putLong(key, (Long) value);
            else if (value instanceof Float) edit.putFloat(key, (Float) value);
            else continue;
            changed = true;
        }
        if (changed) edit.commit();
        return changed;
    }

    /** Their keys that keeping ours turns off. */
    private static String[] keys(Overlap o) {
        if (o.clash != null) return new String[]{o.clash.key};
        Topic topic = TOPICS.get(o.id);
        return topic == null ? new String[0] : topic.keys;
    }

    private static boolean turnOff(Compatibility.Source source, String key) {
        if (source == Compatibility.Source.HUSHGRAM) return HushGram.reset(key);
        if (key.equals("customise_story_ring_size")) return Piko.putString(key, PIKO_RING_DEFAULT);
        return Piko.turnOff(key);
    }

    /** Our switch that keeping theirs changes, for a clash; null for a yield. */
    private static BooleanSetting oursSwitch(Overlap o) {
        if (o.clash == null) return null;
        if (blurInstead(o)) return LiquidGlassNavBarPatch.reelsBlurSwitch();
        switch (o.clash.id) {
            case "fit_reel":
                return LiquidGlassNavBarPatch.reelsBlurSwitch();
            case "match_frame_rate":
                return LiquidGlassNavBarPatch.blurVideosSwitch();
            default:
                return LiquidGlassNavBarPatch.SETTINGS.enabled;
        }
    }

    /** A known conflict as the page lists it: on or not, with what happens while both are on. */
    public static final class Known {
        public final String theirs, ours, what, icon;
        public final int color;

        Known(String theirs, String ours, String what, String icon, int color) {
            this.theirs = theirs;
            this.ours = ours;
            this.what = what;
            this.icon = icon;
            this.color = color;
        }
    }

    /** Every known conflict of {@code source}, installed or not, then what was found in testing. */
    public static List<Known> known(Compatibility.Source source) {
        List<Known> list = new ArrayList<>();
        for (Compatibility.Clash clash : Compatibility.clashes(source)) {
            Topic t = TOPICS.get("clash:" + clash.id);
            list.add(new Known(clash.setting, clash.ours, clash.problem, t != null ? t.icon : "warning",
                    t != null ? t.color : ORANGE));
        }
        for (Yields.Yield yield : Yields.known(source)) {
            Topic t = TOPICS.get("yield:" + yield.id);
            list.add(new Known(yield.theirs, yield.ours, yield.problem, t != null ? t.icon : "palette",
                    t != null ? t.color : PURPLE));
        }
        for (Compatibility.Note note : Compatibility.notes(source)) {
            String icon = note.theirs.contains("Reels") || note.ours.contains("Reels") ? "reels"
                    : note.theirs.contains("font") ? "type" : "warning";
            list.add(new Known(note.theirs, note.ours, note.problem + " " + note.handled, icon, SLATE));
        }
        return list;
    }

    /** What keeping theirs does to ours, e.g. "Your Navigation bar turns off". */
    public static String keepTheirsText(Overlap o) {
        BooleanSetting ours = oursSwitch(o);
        if (ours == null) return "Your " + o.ours + " pauses";
        if (turnsOn(o)) return "Your Reels glass turns on";
        // Reels glass can't take effect here: the bar goes, as for the other clashes.
        if (o.clash != null && "blur_reel_bars".equals(o.clash.id)) return "Your Navigation bar turns off";
        return "Your " + o.ours + " turns off";
    }

    /**
     * For the banner's Keep it on: keeps theirs where that changes nothing but a switch of ours that
     * makes the clash go (Reels glass). True when it did, and a restart applies it.
     */
    static boolean keepTheirsFromBanner(Compatibility.Clash clash) {
        Overlap o = overlap(clash, null);
        return turnsOn(o) && keep(o, Side.THEIRS);
    }

    /** Whether the banner's Keep it on turns Reels glass on for {@code clash}. */
    static boolean keepTurnsBlurOn(Compatibility.Clash clash) {
        return turnsOn(overlap(clash, null));
    }

    /** What keeping ours does to theirs, e.g. "HushGram's Font turns off". */
    public static String keepOursText(Overlap o) {
        return o.source.title + "'s " + o.theirs + " turns off";
    }
}
