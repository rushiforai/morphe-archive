package app.southstar21.extension.instagram.liquidglass;

import java.util.function.ToIntFunction;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.ExpressiveShapes;

/**
 * What the Expressive garage changes about an Expressive bar, on top of which bar it is and its
 * colors. The defaults are Material's own sizes and springs.
 */
final class ExpressiveLook {
    /** How the bar is filled; stored by index. */
    static final int AUTO = 0, SOFT = 1, TINTED = 2, VIVID = 3;
    static final ChoiceSetting FILL = new ChoiceSetting("expressive_fill",
            "Fill", "How much color the bar itself has.", false,
            new String[]{"Auto", "Soft", "Tinted", "Vivid"}, null, AUTO);
    /** The toolbar's shape for each choice after the first, which has one for each tab. */
    private static final int[] SHAPES = {ExpressiveShapes.COOKIE_9, ExpressiveShapes.COOKIE_7, ExpressiveShapes.CLOVER,
            ExpressiveShapes.SUNNY, ExpressiveShapes.COOKIE_4, ExpressiveShapes.CIRCLE};
    static final ChoiceSetting SHAPE = new ChoiceSetting("expressive_shape",
            "Shape", "The shape behind the open tab.", false,
            new String[]{"Mix", "Cookie", "Flower", "Clover", "Sun", "Square", "Circle"}, null, 0);
    static final BooleanSetting SPIN = new BooleanSetting("expressive_spin",
            "Spin", "The shape turns as it travels.", false, true);
    static final IntSetting CORNERS = new IntSetting("expressive_corners",
            "Roundness", "How round the bar's corners are.", false, 0, 100, "%", () -> 100);
    static final IntSetting SIZE = new IntSetting("expressive_size",
            "Bar size", "How big the whole bar is.", false, 80, 115, "%", () -> 100);
    static final IntSetting SPREAD = new IntSetting("expressive_spread",
            "Spacing", "How far apart the tabs are.", false, 80, 125, "%", () -> 100);
    static final IntSetting ICONS = new IntSetting("expressive_icons",
            "Icon size", "How big the icons are.", false, 80, 125, "%", () -> 100);
    static final IntSetting GAP = new IntSetting("expressive_gap",
            "Height above the edge", "The space under the bar.", false, 0, 40, "dp", () -> 8);
    static final IntSetting SHADOW = new IntSetting("expressive_shadow",
            "Shadow", "How deep the shadow under the bar is.", false, 0, 100, "%", () -> 50);
    static final IntSetting BOUNCE = new IntSetting("expressive_bounce",
            "Bounce", "How far things swing past where they stop.", false, 0, 100, "%", () -> 50);
    static final IntSetting SPEED = new IntSetting("expressive_speed",
            "Speed", "How fast the bar moves.", false, 60, 160, "%", () -> 100);
    static final IntSetting GLOW = new IntSetting("expressive_glow",
            "Light", "How bright the light around the bar is.", false, 0, 100, "%", () -> 100);
    static final BooleanSetting EDGES = new BooleanSetting("expressive_glow_edges",
            "Light the screen's edges", "The light runs along the edges of the screen too.", false, true);

    /** All of them, for resetting. */
    static Setting[] settings() {
        return new Setting[]{FILL, SHAPE, SPIN, CORNERS, SIZE, SPREAD, ICONS, GAP, SHADOW, BOUNCE, SPEED, GLOW, EDGES};
    }

    static final ExpressiveLook PLAIN = new ExpressiveLook(s -> s instanceof IntSetting ? ((IntSetting) s).getDefault()
            : s instanceof ChoiceSetting ? ((ChoiceSetting) s).getDefault() : ((BooleanSetting) s).getDefault() ? 1 : 0);

    final int fill, gapDp;
    /** One of {@link ExpressiveShapes}, or -1 for a different one on each tab. */
    final int shape;
    final boolean spin, edges;
    /** 1 as designed. */
    final float size, spread, icons, corners, shadow, glow;
    private final float bounce, speed;

    /** @param values a setting's value, switches as 0 or 1 */
    ExpressiveLook(ToIntFunction<Setting> values) {
        fill = values.applyAsInt(FILL);
        shape = shapeAt(values.applyAsInt(SHAPE));
        spin = values.applyAsInt(SPIN) != 0;
        edges = values.applyAsInt(EDGES) != 0;
        gapDp = values.applyAsInt(GAP);
        size = values.applyAsInt(SIZE) / 100f;
        spread = values.applyAsInt(SPREAD) / 100f;
        icons = values.applyAsInt(ICONS) / 100f;
        corners = values.applyAsInt(CORNERS) / 100f;
        shadow = values.applyAsInt(SHADOW) / 50f;
        glow = values.applyAsInt(GLOW) / 100f;
        bounce = values.applyAsInt(BOUNCE) / 100f;
        speed = values.applyAsInt(SPEED) / 100f;
    }

    /** The {@link ExpressiveShapes} shape of a choice, or -1 for the first: a different one on each tab. */
    static int shapeAt(int choice) {
        return choice <= 0 || choice > SHAPES.length ? -1 : SHAPES[choice - 1];
    }

    /** Whether {@code setting} changes anything about the bar {@code kind}. */
    static boolean applies(Setting setting, int kind) {
        if (setting == FILL) return kind != ExpressiveLayout.GLOW;
        if (setting == SHAPE || setting == SPIN) return kind == ExpressiveLayout.TOOLBAR;
        if (setting == CORNERS) return kind != ExpressiveLayout.GLOW && kind != ExpressiveLayout.DOCKED;
        if (setting == SPREAD || setting == GAP || setting == SHADOW) return kind != ExpressiveLayout.DOCKED;
        if (setting == GLOW || setting == EDGES) return kind == ExpressiveLayout.GLOW;
        if (setting == LiquidGlassNavBarPatch.EXPRESSIVE_NAMES) return kind == ExpressiveLayout.DOCKED;
        return true;
    }

    /** The bar's height, in whole dp. */
    int heightDp(int kind) {
        return Math.round(ExpressiveLayout.heightDp(kind) * size);
    }

    /** A spring's stiffness at the chosen speed. */
    float stiffness(float usual) {
        return usual * speed * speed;
    }

    /** A spring's damping with the chosen bounce: none of it at 0, about twice as much at 100. */
    float damping(float usual) {
        return bounce <= 0.5f ? 1f + (usual - 1f) * bounce * 2f : usual * (1f - 0.9f * (bounce - 0.5f));
    }
}
