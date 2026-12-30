package app.southstar21.extension.instagram.liquidglass;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;

/** A setting in a garage: what the stage does while it's touched, and when it has nothing to change. */
final class GarageItem {
    /** While touched: nothing special, a close-up of the bar's left or right end, a press and a glide, tab changes. */
    static final int PLAIN = 0, LEFT_END = 1, RIGHT_END = 2, PRESS = 3, HOP = 4;

    /** A category: an icon, and the settings under it. */
    static final class Category {
        final String name, icon;
        final List<GarageItem> items = new ArrayList<>();

        Category(String name, String icon, GarageItem... items) {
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
    Predicate<Garage> shown;
    final List<Mask> masks = new ArrayList<>();
    /** A few choices with a name each, instead of a switch. */
    String[] names;

    GarageItem(Setting setting) {
        this.setting = setting;
    }

    GarageItem act(int act) {
        this.act = act;
        return this;
    }

    GarageItem theme(boolean dark) {
        this.dark = dark;
        return this;
    }

    GarageItem sdk(int minSdk) {
        this.minSdk = minSdk;
        return this;
    }

    GarageItem when(Predicate<Garage> shown) {
        this.shown = shown;
        return this;
    }

    GarageItem names(String... names) {
        this.names = names;
        return this;
    }

    GarageItem hiddenBy(Setting by, IntPredicate hides, String why, String fix, int fixTo) {
        masks.add(new Mask(by, hides, why, fix, fixTo));
        return this;
    }

    static List<Category> glass() {
        String flat = "Refraction %s turns the glass flat, and this goes with it.";
        IntPredicate none = v -> v == 0;
        Setting refraction = LiquidGlassNavBarPatch.REFRACTION, opacity = NavbarStyle.OPACITY;
        List<Category> all = new ArrayList<>();
        all.add(new Category("Looks", "grid"));
        all.add(new Category("Glass", "glass",
                new GarageItem(LiquidGlassNavBarPatch.BLUR_RADIUS).sdk(31)
                        .hiddenBy(opacity, v -> v > 86, "Opacity %s covers most of the blur.", "Lower to 50%", 50),
                new GarageItem(refraction).act(LEFT_END).sdk(33)
                        .hiddenBy(opacity, v -> v > 86, "Opacity %s covers most of the bend.", "Lower to 30%", 30),
                new GarageItem(opacity),
                new GarageItem(NavbarStyle.VIBRANCY).sdk(33)
                        .hiddenBy(opacity, v -> v > 86, "Opacity %s covers most of the colors.", "Lower to 50%", 50)
                        .hiddenBy(refraction, none, flat, "Raise to 60%", 60)));
        all.add(new Category("Light", "light",
                new GarageItem(NavbarStyle.RIM),
                new GarageItem(NavbarStyle.EDGE_CLARITY).act(LEFT_END).theme(true).sdk(33)
                        .hiddenBy(refraction, none, flat, "Raise to 60%", 60),
                new GarageItem(NavbarStyle.GLARE).act(RIGHT_END).theme(false).sdk(33)
                        .hiddenBy(refraction, none, flat, "Raise to 60%", 60),
                new GarageItem(NavbarStyle.SHADOW).sdk(31),
                new GarageItem(LiquidGlassNavBarPatch.TILT_LIGHT).sdk(33)));
        all.add(new Category("Color", "palette", new GarageItem(NavbarStyle.TINT)));
        all.add(new Category("Shape", "corner",
                new GarageItem(NavbarStyle.HEIGHT), new GarageItem(NavbarStyle.SIDE_MARGIN),
                new GarageItem(NavbarStyle.BOTTOM_GAP), new GarageItem(NavbarStyle.ROUNDNESS),
                new GarageItem(NavbarStyle.TAB_INSET)));
        all.add(new Category("Selected", "pill",
                new GarageItem(NavbarStyle.SELECTION_SHADE)
                        .when(g -> g.value(LiquidGlassNavBarPatch.GLASSY_PILL) == 0),
                new GarageItem(NavbarStyle.SELECTION_WIDTH), new GarageItem(NavbarStyle.SELECTION_INSET),
                new GarageItem(LiquidGlassNavBarPatch.GLASSY_PILL)));
        Setting press = LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE;
        all.add(new Category("Press", "touch",
                new GarageItem(press).act(PRESS).names("iOS", "southstar21"),
                new GarageItem(NavbarStyle.DROP_SIZE).act(PRESS).when(g -> g.value(press) != 0),
                new GarageItem(LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING).act(PRESS).when(g -> g.value(press) == 0),
                new GarageItem(LiquidGlassNavBarPatch.EDGE_COLORS).act(PRESS).sdk(33)
                        .when(g -> g.value(press) != 0 || g.value(LiquidGlassNavBarPatch.GLASS_WHILE_DRAGGING) != 0)));
        return all;
    }

    static List<Category> expressive() {
        List<Category> all = new ArrayList<>();
        all.add(new Category("Looks", "grid"));
        all.add(new Category("Bar", "tabs",
                new GarageItem(LiquidGlassNavBarPatch.EXPRESSIVE_BAR), new GarageItem(LiquidGlassNavBarPatch.EXPRESSIVE_NAMES)));
        all.add(new Category("Color", "palette",
                new GarageItem(LiquidGlassNavBarPatch.EXPRESSIVE_COLORS), new GarageItem(ExpressiveLook.FILL)));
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
                item.when(g -> ExpressiveLook.applies(item.setting, g.value(LiquidGlassNavBarPatch.EXPRESSIVE_BAR) + 1));
            }
        }
        return all;
    }

    boolean isShown(Garage garage) {
        return shown == null || shown.test(garage);
    }

    /**
     * What hides this now, or null. Opacity at its usual value isn't worth a word: that's how the
     * glass is meant to look.
     */
    Mask mask(Garage garage) {
        for (Mask mask : masks) if (mask.hides.test(garage.value(mask.by))) return mask;
        return null;
    }

    boolean isSlider() {
        return setting instanceof IntSetting;
    }
}
