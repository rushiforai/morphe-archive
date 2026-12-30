package app.southstar21.extension.instagram.liquidglass;

import android.content.SharedPreferences;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * How all of Instagram looks: solid, Liquid Glass or Material 3 Expressive. A style only sets the
 * switches the bar, the header, Reels and the sheets have already, and nothing is touched until one
 * is picked. The header, the share menu and the comments follow it, unless they were picked on
 * their own: on the Style page, or by their own switch.
 */
public final class InstagramStyle {
    public static final int SOLID = 0, GLASS = 1, EXPRESSIVE = 2;
    public static final String[] NAMES = {"Solid", "Liquid Glass", "Material 3 Expressive"};

    /** What can be picked on its own. */
    public static final int HEADER = 0, SHARE = 1, COMMENTS = 2;
    public static final int PARTS = 3;
    public static final String[] PART_NAMES = {"Header", "Share menu", "Comments"};
    /** Reels follow too, but have no choice of their own here: with the solid bars their glass is off anyway. */
    private static final int REELS = 3;

    /** What a part can be set to. */
    public static final int FOLLOW = 0, OWN = 1, GLASSY = 2, SHAPED = 3;

    private static final String[] CHOICES = {"Follow the style", "Instagram's own", "Glass", "Material 3 Expressive"};
    private static final ChoiceSetting[] PICKS = {
            new ChoiceSetting("style_header", "Header", null, false, CHOICES, null, FOLLOW),
            new ChoiceSetting("style_share_menu", "Share menu", null, false, CHOICES, null, FOLLOW),
            new ChoiceSetting("style_comments", "Comments", null, false, CHOICES, null, FOLLOW)};

    /** What the style last set each part's switch to, so a switch changed by hand since can be told. */
    private static final String[] SET_BY_STYLE = {"style_set_header", "style_set_share_menu", "style_set_comments",
            "style_set_reels"};

    private InstagramStyle() {
    }

    /** The picks, stored with the glass's settings and reset with them. */
    static Setting[] picks() {
        return PICKS.clone();
    }

    private static BooleanSetting switchOf(int part) {
        switch (part) {
            case HEADER:
                return LiquidGlassNavBarPatch.HEADER_BLUR;
            case SHARE:
                return LiquidGlassNavBarPatch.GLASS_SHARE_MENU;
            case COMMENTS:
                return LiquidGlassNavBarPatch.GLASS_COMMENTS;
            default:
                return LiquidGlassNavBarPatch.REELS_BLUR;
        }
    }

    /** Every setting picking a style or a part can change, for the menu to compare before and after. */
    public static List<Setting> touched() {
        List<Setting> all = new ArrayList<>(Arrays.asList(LiquidGlassNavBarPatch.SETTINGS.enabled,
                LiquidGlassNavBarPatch.EFFECTS.enabled, LiquidGlassNavBarPatch.SOLID, LiquidGlassNavBarPatch.EXPRESSIVE));
        all.addAll(otherGlass());
        return all;
    }

    /** The glass that shows by its own switch once Liquid Glass is on. */
    private static List<BooleanSetting> otherGlass() {
        return Arrays.asList(LiquidGlassNavBarPatch.HEADER_BLUR, LiquidGlassNavBarPatch.REELS_BLUR,
                LiquidGlassNavBarPatch.GLASS_SHARE_MENU, LiquidGlassNavBarPatch.GLASS_COMMENTS,
                LiquidGlassNavBarPatch.FROSTED_EDGES, LiquidGlassNavBarPatch.GLASS_CHATS,
                LiquidGlassNavBarPatch.REELS_LIGHT_BAR, LiquidGlassNavBarPatch.REELS_SEEK_ALWAYS);
    }

    /** The style in use, by the bar. */
    public static int current() {
        if (LiquidGlassNavBarPatch.expressiveChosen()) return EXPRESSIVE;
        return LiquidGlassNavBarPatch.SOLID.get() ? SOLID : GLASS;
    }

    /** Whether a part shows as glass, whoever chose it. */
    public static boolean glassy(int part) {
        return LiquidGlassNavBarPatch.EFFECTS.enabled.get() && switchOf(part).get();
    }

    /** Whether a part shows in Material 3 Expressive: picked as that, or it follows the style and that's the style. */
    public static boolean expressive(int part) {
        return LiquidGlassNavBarPatch.SETTINGS.isActive() && look(part) == EXPRESSIVE;
    }

    /** Whether the buttons beside a reel are Material 3 Expressive. */
    static boolean expressiveReels() {
        return LiquidGlassNavBarPatch.expressiveChosen() && LiquidGlassNavBarPatch.SETTINGS.isActive()
                && LiquidGlassNavBarPatch.EXPRESSIVE_REELS.get();
    }

    /** Whether the play and mute buttons in the middle of a reel are Material 3 Expressive. */
    static boolean expressiveReelCenter() {
        return LiquidGlassNavBarPatch.expressiveChosen() && LiquidGlassNavBarPatch.SETTINGS.isActive()
                && LiquidGlassNavBarPatch.EXPRESSIVE_REELS_CENTER.get();
    }

    /** Which style a part looks like now. */
    private static int look(int part) {
        if (glassy(part)) return GLASS;
        // Its glass turned off by hand says nothing against shapes.
        int stored = PICKS[part].get();
        return stored == SHAPED || stored == FOLLOW && current() == EXPRESSIVE ? EXPRESSIVE : SOLID;
    }

    /** What a part is set to: {@link #FOLLOW}, or what it was picked as, here or by its own switch. */
    public static int pick(int part) {
        int pick = pickOrSwitch(part);
        return pick == OWN && look(part) == EXPRESSIVE ? FOLLOW : pick;
    }

    /** As {@link #pick}, with glass turned off by hand as {@link #OWN} whatever the style. */
    private static int pickOrSwitch(int part) {
        int stored = PICKS[part].get();
        // With all of the glass off its switches say nothing.
        if (!LiquidGlassNavBarPatch.EFFECTS.enabled.get()) return stored;
        // Its own switch, flipped since, says more than what was picked here before.
        if (stored == FOLLOW && !byHand(part)) return FOLLOW;
        if (switchOf(part).get()) return GLASSY;
        return stored == SHAPED ? SHAPED : OWN;
    }

    /** Whether a part's switch was last set by the user, not by a style or by default. */
    private static boolean byHand(int part) {
        SharedPreferences prefs = Settings.preferencesOrNull(), state = Settings.stateOrNull();
        BooleanSetting s = switchOf(part);
        // Never stored, or reset since.
        if (prefs == null || !prefs.contains(s.key)) return false;
        if (state != null && state.contains(SET_BY_STYLE[part])) return s.get() != state.getBoolean(SET_BY_STYLE[part], false);
        // Before there were styles: glass turned off is kept off, glass turned on goes with the style.
        return s.isChanged() && !s.get();
    }

    /** Whether every part looks as the style in use would have it. */
    public static boolean matches() {
        for (int part = 0; part < PARTS; part++) if (look(part) != current()) return false;
        return true;
    }

    /** The parts that don't look like the style because they were picked on their own. */
    public static List<Integer> pickedApart() {
        List<Integer> parts = new ArrayList<>();
        for (int part = 0; part < PARTS; part++) {
            if (pick(part) != FOLLOW && look(part) != current()) parts.add(part);
        }
        return parts;
    }

    /** Switches all of Instagram to a style; parts picked on their own stay as they are. */
    public static void pickStyle(int style) {
        boolean glass = style == GLASS;
        // Read before anything changes: what was picked by hand is kept as a pick from here on.
        int[] picks = new int[PARTS];
        for (int part = 0; part < PARTS; part++) picks[part] = pickOrSwitch(part);
        boolean reelsByHand = byHand(REELS);

        put(LiquidGlassNavBarPatch.SETTINGS.enabled, true);
        LiquidGlassNavBarPatch.pickStyle(!glass, style == EXPRESSIVE);
        if (glass) lightUp(-1);
        for (int part = 0; part < PARTS; part++) {
            if (picks[part] == FOLLOW) follow(part, glass);
            // Glass off by hand stays only that: it keeps glass away, not shapes.
            else if (picks[part] != OWN && PICKS[part].get() != picks[part]) PICKS[part].set(picks[part]);
        }
        if (glass && !reelsByHand) follow(REELS, true);
    }

    /** Sets one part on its own ({@link #OWN}, {@link #GLASSY}, {@link #SHAPED}), or lets it {@link #FOLLOW} the style again. */
    public static void pickPart(int part, int pick) {
        PICKS[part].set(pick);
        boolean glass = pick == FOLLOW ? current() == GLASS : pick == GLASSY;
        if (glass) lightUp(part);
        if (pick == FOLLOW) follow(part, glass);
        else {
            put(switchOf(part), glass);
            forget(part);
        }
    }

    /** Forgets the picks: every part follows the style. */
    public static void followEverywhere() {
        for (int part = 0; part < PARTS; part++) pickPart(part, FOLLOW);
    }

    private static void follow(int part, boolean glass) {
        put(switchOf(part), glass);
        SharedPreferences state = Settings.stateOrNull();
        if (state != null) state.edit().putBoolean(SET_BY_STYLE[part], glass).apply();
    }

    private static void forget(int part) {
        SharedPreferences state = Settings.stateOrNull();
        if (state != null) state.edit().remove(SET_BY_STYLE[part]).apply();
    }

    /**
     * Turns Liquid Glass on for {@code part} (-1: for the whole style). The rest of it was off
     * with it, whatever its switches say, and for one part it stays off.
     */
    private static void lightUp(int part) {
        BooleanSetting master = LiquidGlassNavBarPatch.EFFECTS.enabled;
        if (master.get()) return;
        if (part >= 0) {
            BooleanSetting keep = switchOf(part);
            for (BooleanSetting s : otherGlass()) if (s != keep) put(s, false);
            for (int other = 0; other <= REELS; other++) {
                // Turned off by us, not by hand: a style may turn it on again.
                if (other == part || other < PARTS && PICKS[other].get() != FOLLOW) continue;
                follow(other, false);
            }
        }
        put(master, true);
    }

    private static void put(BooleanSetting setting, boolean value) {
        if (setting.get() != value) setting.set(value);
    }

    // region What the page says

    /** What the bar is now. */
    public static String barValue() {
        if (!LiquidGlassNavBarPatch.SETTINGS.enabled.get()) return "Instagram's own";
        switch (current()) {
            case SOLID:
                return "Solid bar";
            case GLASS:
                return "Glass bar";
            default:
                return LiquidGlassNavBarPatch.EXPRESSIVE_BAR.labels[LiquidGlassNavBarPatch.EXPRESSIVE_BAR.get()];
        }
    }

    /** What a part looks like now. */
    public static String partValue(int part) {
        if (glassy(part)) return "Glass";
        return expressive(part) ? "Material 3 Expressive" : "Instagram's own";
    }

    /** What Reels look like now. */
    public static String reelsValue() {
        if (!LiquidGlassNavBarPatch.SETTINGS.enabled.get()) return "Instagram's own";
        if (current() == GLASS) {
            if (!glassy(REELS) || !LiquidGlassNavBarPatch.BLUR_VIDEOS.get()) return "Instagram's own";
            boolean strip = LiquidGlassNavBarPatch.REELS_FROSTED_STRIP.get();
            boolean clear = LiquidGlassNavBarPatch.REELS_CLEAR_GLASS.get();
            return strip && clear ? "Frosted strip, clear bar" : strip ? "Frosted strip" : "Runs behind the bar";
        }
        if (LiquidGlassNavBarPatch.solidFullScreenSet()) {
            return current() == EXPRESSIVE && LiquidGlassNavBarPatch.EXPRESSIVE_REELS.get()
                    ? "Full screen, round buttons" : "Full screen";
        }
        if (expressiveReels()) return "Round buttons";
        return reelsRunBehindSolid() ? "Runs behind the bar" : "Instagram's own";
    }

    private static boolean reelsRunBehindSolid() {
        return LiquidGlassNavBarPatch.EXTEND_CONTENT.get() && LiquidGlassNavBarPatch.SOLID_REELS.get()
                && LiquidGlassNavBarPatch.floats();
    }

    /** The setting the Reels row leads to, on the Navigation bar page or (with glass) in the Glass studio. */
    public static Setting reelsSetting() {
        if (current() == GLASS) return LiquidGlassNavBarPatch.REELS_BLUR;
        if (current() == EXPRESSIVE) return LiquidGlassNavBarPatch.EXPRESSIVE_REELS;
        return LiquidGlassNavBarPatch.EXTEND_CONTENT.get() && LiquidGlassNavBarPatch.floats()
                ? LiquidGlassNavBarPatch.SOLID_REELS : LiquidGlassNavBarPatch.EXTEND_CONTENT;
    }

    /** A style's name for a sentence or a screen reader. */
    public static String name(int style) {
        return Tr.t(NAMES[style]);
    }

    // endregion
}
