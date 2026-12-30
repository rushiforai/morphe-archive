package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.shared.settings.Tr;

/**
 * How the glass beyond the tab bar looks: one Frost, Milk and Rim light for every part (the header,
 * Reels, the share menu and comments), which a part can swap for its own with {@link #PART_OWN},
 * and a few things only one part has. Tuned in the Glass studio. Every value is a step from 0 to
 * 10, and every default is the look the glass had before these existed, so nothing changes until
 * someone moves a slider. The effects read the multipliers below, never the raw steps.
 */
public final class GlassLook {
    private GlassLook() {
    }

    /** The parts, in the studio's order. */
    public static final int HEADER = 0, REELS = 1, SHARE = 2, COMMENTS = 3;

    /** Frost 4, Milk 5 and Rim light 6 are the glass as it always was. */
    public static final int FROST_DEFAULT = 4, MILK_DEFAULT = 5, RIM_DEFAULT = 6;

    /**
     * Before each part had its own switch, this one switch shared the look between all of them.
     * No page shows it now: it only says what {@link #PART_OWN} starts at, so a part that kept its
     * own look keeps it.
     */
    public static final BooleanSetting SAME_EVERYWHERE = new BooleanSetting("glass_look_same",
            "Same glass everywhere", "Frost, Milk and Rim light are the same on every part.", false, true);

    /** Each part uses its own Frost, Milk and Rim light, not the ones every part shares. */
    public static final BooleanSetting[] PART_OWN = {own("glass_look_header_own", "Own feel for Header"),
            own("glass_look_reels_own", "Own feel for Reels"), own("glass_look_share_own", "Own feel for Share menu"),
            own("glass_look_comments_own", "Own feel for Comments")};

    public static final IntSetting FROST = frost("glass_look_frost");
    public static final IntSetting MILK = milk("glass_look_milk");
    public static final IntSetting RIM = rim("glass_look_rim");

    /** Each part's own Frost, Milk and Rim light, used while its {@link #PART_OWN} is on. */
    public static final IntSetting[] PART_FROST = {frost("glass_look_header_frost"),
            frost("glass_look_reels_frost"), frost("glass_look_share_frost"), frost("glass_look_comments_frost")};
    public static final IntSetting[] PART_MILK = {milk("glass_look_header_milk"),
            milk("glass_look_reels_milk"), milk("glass_look_share_milk"), milk("glass_look_comments_milk")};
    public static final IntSetting[] PART_RIM = {rim("glass_look_header_rim"),
            rim("glass_look_reels_rim"), rim("glass_look_share_rim"), rim("glass_look_comments_rim")};

    /**
     * The parts' own look, their switches and the old shared switch: reset with the patch, though
     * no row of the menu shows them.
     */
    static app.southstar21.extension.instagram.settings.Setting[] partSettings() {
        app.southstar21.extension.instagram.settings.Setting[] all =
                new app.southstar21.extension.instagram.settings.Setting[PART_FROST.length * 4 + 1];
        for (int i = 0; i < PART_FROST.length; i++) {
            all[i * 4] = PART_OWN[i];
            all[i * 4 + 1] = PART_FROST[i];
            all[i * 4 + 2] = PART_MILK[i];
            all[i * 4 + 3] = PART_RIM[i];
        }
        all[all.length - 1] = SAME_EVERYWHERE;
        return all;
    }

    /** Off unless the old shared switch was off, when every part kept its own look. */
    private static BooleanSetting own(String key, String title) {
        return new BooleanSetting(key, title,
                "Its own Frost, Milk and Rim light, not the ones every part shares.", false,
                () -> !SAME_EVERYWHERE.get());
    }

    /** Whether part {@code part} uses its own look (in the studio's draft while it's open). */
    public static boolean ownFeel(int part) {
        return get(PART_OWN[part]);
    }

    /** How far below the header the blur reaches. */
    public static final IntSetting HEADER_REACH = step("glass_look_header_reach", "Reach",
            "How far below the header the blur reaches.", false, 5);
    /**
     * The blur at the top of the screen and behind the bar is only a thin lip at the screen's
     * edge. Off, both look as they did before this existed.
     */
    public static final BooleanSetting EDGE_ONLY = new BooleanSetting("glass_look_edge_only",
            "Edge only", "The header's blur, and the blur behind the bar, shrink to a thin lip.", false, false);
    /**
     * With Edge only, the top lip is 16dp from the physical edge, so it does not cover the status
     * bar. Off, Edge only still covers the status bar and eases out over 16dp.
     */
    public static final BooleanSetting THIN_TOP_EDGE = new BooleanSetting("glass_look_thin_top_edge",
            "Thin top edge",
            "Top lip stays at the screen's edge instead of covering the status bar. "
            + "Needs Edge only. Best with Hide status bar.",
            false, false);
    /** How tall the frosted strip under a reel's caption is. */
    public static final IntSetting REELS_STRIP = step("glass_look_reels_strip", "Strip height",
            "How tall the frosted strip under a reel's caption is.", true, 5);
    /** How round the share menu's top corners are. */
    public static final IntSetting SHARE_ROUND = step("glass_look_share_round", "Roundness",
            "How round the share menu's top corners are.", false, 6);
    /** How round the comments sheet's top corners are. */
    public static final IntSetting COMMENTS_ROUND = step("glass_look_comments_round", "Roundness",
            "How round the comments sheet's top corners are.", false, 6);
    /** The share menu's grey buttons (Add to story, Copy link and the rest) get glass (read with {@link #get(BooleanSetting)}). */
    public static final BooleanSetting SHARE_BUTTONS = new BooleanSetting("glass_look_share_buttons",
            "Glass buttons", "Add to story, Copy link and the rest.", false, true);
    /** The field you type a comment in gets glass. */
    public static final BooleanSetting COMMENTS_FIELD = new BooleanSetting("glass_look_comments_field",
            "Glass text field", "The field you type a comment in.", false, true);

    private static IntSetting frost(String key) {
        return step(key, "Frost", "How strongly what's behind the glass is blurred.", false, FROST_DEFAULT);
    }

    private static IntSetting milk(String key) {
        return step(key, "Milk", "How much white (or black, in dark mode) is mixed into the glass.", false,
                MILK_DEFAULT);
    }

    private static IntSetting rim(String key) {
        return step(key, "Rim light", "How bright the light along the glass's edge is.", false, RIM_DEFAULT);
    }

    private static IntSetting step(String key, String title, String summary, boolean restart, int def) {
        return new IntSetting(key, title, summary, restart, 0, 10, "", () -> def);
    }

    // region Draft

    /**
     * The studio's values while it's open and not applied yet, by setting key, or null. The
     * effects read through it, so the studio's previews (the real glass) show the draft. Only
     * the studio sets it, and it covers Instagram meanwhile.
     */
    private static java.util.Map<String, Integer> draft;
    private static int version;

    /** Goes up whenever a value may have changed: effects that cache values compare it. */
    public static int version() {
        return version;
    }

    /** Sets (or with null clears) the studio's draft. */
    public static void setDraft(java.util.Map<String, Integer> values) {
        draft = values == null ? null : new java.util.HashMap<>(values);
        version++;
    }

    /** Call after the stored settings changed (applied, reset). */
    public static void changed() {
        version++;
    }

    public static int get(IntSetting setting) {
        java.util.Map<String, Integer> d = draft;
        Integer v = d != null ? d.get(setting.key) : null;
        return v != null ? Math.max(setting.min, Math.min(setting.max, v)) : setting.get();
    }

    public static boolean get(BooleanSetting setting) {
        java.util.Map<String, Integer> d = draft;
        Integer v = d != null ? d.get(setting.key) : null;
        return v != null ? v != 0 : setting.get();
    }

    // endregion

    // region Values the effects use

    public static int frostStep(int part) {
        return get(ownFeel(part) ? PART_FROST[part] : FROST);
    }

    public static int milkStep(int part) {
        return get(ownFeel(part) ? PART_MILK[part] : MILK);
    }

    public static int rimStep(int part) {
        return get(ownFeel(part) ? PART_RIM[part] : RIM);
    }

    /**
     * Blur radii are multiplied by this: 1 at the default, a quarter at 0, and at most one and a
     * half at 10, so the strongest frost costs about what today's glass does.
     */
    public static float frost(int part) {
        return frostScale(frostStep(part));
    }

    public static float frostScale(int step) {
        if (step <= FROST_DEFAULT) return 0.25f + 0.75f * step / FROST_DEFAULT;
        return 1f + 0.5f * (step - FROST_DEFAULT) / (10f - FROST_DEFAULT);
    }

    /**
     * Tint alphas are multiplied by this (and clamped): 1 at the default, 2 at 10. Below the
     * default it eases down to {@link #milkFloor}, not to nothing: Instagram's dark text sits right
     * on the sheets and under the header, and would be lost on a clear sheet over a photo.
     */
    public static float milk(int part) {
        int step = milkStep(part);
        if (step >= MILK_DEFAULT) return step / (float) MILK_DEFAULT;
        float floor = milkFloor(part);
        return floor + (1f - floor) * step / (float) MILK_DEFAULT;
    }

    /**
     * The least milk a part keeps, so what's written on it stays readable: more on the sheets
     * (rows of text) than under the header (a title and the clock), more the less frost there is
     * (a thin blur leaves the photo's shapes behind the words), none on Reels (white words on video).
     */
    static float milkFloor(int part) {
        if (part == REELS) return 0f;
        float thin = Math.max(0f, 1f - frost(part));
        return part == HEADER ? 0.3f + 0.25f * thin : 0.45f + 0.35f * thin;
    }

    /** Rim and sheen alphas are multiplied by this (and clamped): 1 at the default, 0 at 0. */
    public static float rim(int part) {
        return rimStep(part) / (float) RIM_DEFAULT;
    }

    /** From half to one and a half times today's, 1 at the default step 5. */
    public static float headerReach() {
        return 0.5f + get(HEADER_REACH) / 10f;
    }

    /** True while {@link #EDGE_ONLY} is on: a thin lip at the screen's edge, not the long band. */
    public static boolean edgeOnly() {
        return get(EDGE_ONLY);
    }

    /** True while Edge only and Thin top edge are both on: the top lip does not cover the status bar. */
    public static boolean thinTopEdge() {
        return get(EDGE_ONLY) && get(THIN_TOP_EDGE);
    }

    /** From half to one and a half times today's, 1 at the default step 5. */
    public static float reelsStrip() {
        return 0.5f + get(REELS_STRIP) / 10f;
    }

    /** The share menu's corner radius in dp: 30 at the default, square at 0, 50 at 10. */
    public static float shareCornerDp() {
        return cornerDp(get(SHARE_ROUND));
    }

    /** The comments sheet's corner radius in dp: 30 at the default, square at 0, 50 at 10. */
    public static float commentsCornerDp() {
        return cornerDp(get(COMMENTS_ROUND));
    }

    static float cornerDp(int step) {
        return step <= 6 ? 30f * step / 6f : 30f + 20f * (step - 6) / 4f;
    }

    /** Clamps a scaled alpha to 0..255. */
    public static int alpha(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    // endregion
}
