package app.southstar21.extension.shared.bar;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

/** A setting in a garage: what the stage does while it's touched, and when it has nothing to change. */
public final class GarageItem {
    /** While touched: nothing special, a close-up of the bar's left or right end, a press and a glide, tab changes. */
    public static final int PLAIN = 0, LEFT_END = 1, RIGHT_END = 2, PRESS = 3, HOP = 4;

    /** What a garage's settings are on its stage now. */
    public interface Values {
        int value(Setting setting);
    }

    /** A category: an icon, and the settings under it. */
    public static final class Category {
        final String name, icon;
        final List<GarageItem> items = new ArrayList<>();

        /**
         * @param icon  grid, glass, light, palette, corner, pill, touch, tabs, resize, bolt or note
         * @param items none for the page with the looks
         */
        public Category(String name, String icon, GarageItem... items) {
            this.name = name;
            this.icon = icon;
            for (GarageItem item : items) this.items.add(item);
        }
    }

    /** Another setting that can hide this one, and how to undo that. */
    static final class Mask {
        final Setting by;
        final IntPredicate hides;
        final String why, fix;
        final int fixTo;

        Mask(Setting by, IntPredicate hides, String why, String fix, int fixTo) {
            this.by = by;
            this.hides = hides;
            this.why = why;
            this.fix = fix;
            this.fixTo = fixTo;
        }
    }

    final Setting setting;
    int act;
    /** Only shows in this theme: true dark, false light, null both. */
    Boolean dark;
    int minSdk;
    /** Whether the bar in the garage has any use for it; null for always. */
    Predicate<Values> shown;
    final List<Mask> masks = new ArrayList<>();
    /** A few choices with a name each, instead of a switch, and what they are about. */
    String[] names;
    String question;

    public GarageItem(Setting setting) {
        this.setting = setting;
    }

    /** What the stage does while it is touched: {@link #PLAIN} and so on. */
    public GarageItem act(int act) {
        this.act = act;
        return this;
    }

    /** Only shows in the dark, or only in the light: the stage goes there while it is touched. */
    public GarageItem theme(boolean dark) {
        this.dark = dark;
        return this;
    }

    /** Needs this version of Android to show, and says so on an older one. */
    public GarageItem sdk(int minSdk) {
        this.minSdk = minSdk;
        return this;
    }

    /** Only listed while {@code shown} says so. */
    public GarageItem when(Predicate<Values> shown) {
        this.shown = shown;
        return this;
    }

    /** A switch as two choices with a name each, under a line saying what they are about. */
    public GarageItem names(String question, String... names) {
        this.question = question;
        this.names = names;
        return this;
    }

    /**
     * Another setting can hide what this one does: the garage says so, and offers to fix it.
     *
     * @param why   may hold %s, for what the other one is at
     * @param fixTo what the fix sets the other one to
     */
    public GarageItem hiddenBy(Setting by, IntPredicate hides, String why, String fix, int fixTo) {
        masks.add(new Mask(by, hides, why, fix, fixTo));
        return this;
    }

    static List<Category> glass() {
        String flat = "Refraction %s turns the glass flat, and this goes with it.";
        IntPredicate none = v -> v == 0;
        Setting refraction = BarSettings.REFRACTION, opacity = BarStyle.OPACITY;
        List<Category> all = new ArrayList<>();
        all.add(new Category("Looks", "grid"));
        all.add(new Category("Glass", "glass",
                new GarageItem(BarSettings.BLUR_RADIUS).sdk(31)
                        .hiddenBy(opacity, v -> v > 86, "Opacity %s covers most of the blur.", "Lower to 50%", 50),
                new GarageItem(refraction).act(LEFT_END).sdk(33)
                        .hiddenBy(opacity, v -> v > 86, "Opacity %s covers most of the bend.", "Lower to 30%", 30),
                new GarageItem(opacity),
                new GarageItem(BarStyle.VIBRANCY).sdk(33)
                        .hiddenBy(opacity, v -> v > 86, "Opacity %s covers most of the colors.", "Lower to 50%", 50)
                        .hiddenBy(refraction, none, flat, "Raise to 60%", 60)));
        all.add(new Category("Light", "light",
                new GarageItem(BarStyle.RIM),
                new GarageItem(BarStyle.EDGE_CLARITY).act(LEFT_END).theme(true).sdk(33)
                        .hiddenBy(refraction, none, flat, "Raise to 60%", 60),
                new GarageItem(BarStyle.GLARE).act(RIGHT_END).theme(false).sdk(33)
                        .hiddenBy(refraction, none, flat, "Raise to 60%", 60),
                new GarageItem(BarStyle.SHADOW).sdk(31),
                new GarageItem(BarSettings.TILT_LIGHT).sdk(33)));
        all.add(new Category("Color", "palette", new GarageItem(BarStyle.TINT)));
        all.add(new Category("Shape", "corner",
                new GarageItem(BarStyle.HEIGHT), new GarageItem(BarStyle.SIDE_MARGIN),
                new GarageItem(BarStyle.BOTTOM_GAP), new GarageItem(BarStyle.ROUNDNESS),
                new GarageItem(BarStyle.TAB_INSET)));
        all.add(new Category("Selected", "pill",
                new GarageItem(BarStyle.SELECTION_SHADE)
                        .when(g -> g.value(BarSettings.GLASSY_PILL) == 0),
                new GarageItem(BarStyle.SELECTION_WIDTH), new GarageItem(BarStyle.SELECTION_INSET),
                new GarageItem(BarSettings.GLASSY_PILL)));
        Setting press = BarSettings.SOUTHSTAR21_STYLE;
        all.add(new Category("Press", "touch",
                new GarageItem(press).act(PRESS).names("When you press it", "iOS", "southstar21"),
                new GarageItem(BarStyle.DROP_SIZE).act(PRESS).when(g -> g.value(press) != 0),
                new GarageItem(BarSettings.GLASS_WHILE_DRAGGING).act(PRESS).when(g -> g.value(press) == 0),
                new GarageItem(BarSettings.EDGE_COLORS).act(PRESS).sdk(33)
                        .when(g -> g.value(press) != 0 || g.value(BarSettings.GLASS_WHILE_DRAGGING) != 0)));
        all.add(edge());
        return all;
    }

    /** What shows on a bar without glass ({@link BarSettings#solidLook}). */
    static List<Category> solid() {
        List<Category> all = new ArrayList<>();
        all.add(new Category("Color", "palette", new GarageItem(BarStyle.TINT)));
        all.add(new Category("Light", "light", new GarageItem(BarStyle.RIM), new GarageItem(BarStyle.SHADOW).sdk(31)));
        all.add(new Category("Shape", "corner",
                new GarageItem(BarStyle.HEIGHT), new GarageItem(BarStyle.SIDE_MARGIN),
                new GarageItem(BarStyle.BOTTOM_GAP), new GarageItem(BarStyle.ROUNDNESS),
                new GarageItem(BarStyle.TAB_INSET)));
        all.add(new Category("Selected", "pill",
                new GarageItem(BarStyle.SELECTION_SHADE), new GarageItem(BarStyle.SELECTION_WIDTH),
                new GarageItem(BarStyle.SELECTION_INSET)));
        all.add(edge());
        return all;
    }

    /** The blur along the bottom of the screen: every style's but the docked bar's. */
    private static Category edge() {
        return new Category("Screen edge", "edge", new GarageItem(BarSettings.FROSTED_EDGE),
                new GarageItem(BarSettings.EDGE_ONLY).when(g -> g.value(BarSettings.FROSTED_EDGE) != 0));
    }

    static List<Category> expressive() {
        List<Category> all = new ArrayList<>();
        all.add(new Category("Looks", "grid"));
        all.add(new Category("Bar", "tabs",
                new GarageItem(BarSettings.EXPRESSIVE_BAR), new GarageItem(BarSettings.EXPRESSIVE_NAMES)));
        all.add(new Category("Color", "palette",
                new GarageItem(BarSettings.EXPRESSIVE_COLORS), new GarageItem(ExpressiveLook.FILL)));
        all.add(new Category("Shape", "corner",
                new GarageItem(ExpressiveLook.SHAPE), new GarageItem(ExpressiveLook.SPIN).act(HOP),
                new GarageItem(ExpressiveLook.CORNERS), new GarageItem(ExpressiveLook.SHADOW)));
        all.add(new Category("Light", "light", new GarageItem(ExpressiveLook.GLOW).act(HOP),
                new GarageItem(ExpressiveLook.EDGES).act(HOP)));
        all.add(new Category("Size", "resize",
                new GarageItem(ExpressiveLook.SIZE), new GarageItem(ExpressiveLook.SPREAD),
                new GarageItem(ExpressiveLook.ICONS), new GarageItem(ExpressiveLook.GAP)));
        all.add(new Category("Motion", "bolt",
                new GarageItem(ExpressiveLook.BOUNCE).act(HOP), new GarageItem(ExpressiveLook.SPEED).act(HOP)));
        for (Category category : all) {
            for (GarageItem item : category.items) {
                item.when(g -> ExpressiveLook.applies(item.setting, g.value(BarSettings.EXPRESSIVE_BAR) + 1));
            }
        }
        Category edge = edge();
        for (GarageItem item : edge.items) {
            Predicate<Values> shown = item.shown;
            item.when(g -> g.value(BarSettings.EXPRESSIVE_BAR) + 1 != ExpressiveLayout.DOCKED
                    && (shown == null || shown.test(g)));
        }
        all.add(edge);
        return all;
    }

    boolean isShown(Values garage) {
        if (setting == BarStyle.BOTTOM_GAP && BarKit.app().padsBelow()) return false;
        return BarKit.app().offers(setting.key) && (shown == null || shown.test(garage));
    }

    /**
     * What hides this now, or null. Opacity at its usual value isn't worth a word: that's how the
     * glass is meant to look.
     */
    Mask mask(Values garage) {
        for (Mask mask : masks) if (mask.hides.test(garage.value(mask.by))) return mask;
        return null;
    }
}
