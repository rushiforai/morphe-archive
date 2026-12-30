package app.southstar21.extension.shared.bar;

import android.content.SharedPreferences;
import android.graphics.Color;

import app.southstar21.extension.shared.settings.SystemColors;

/**
 * Everything about the bar's look that can be customized, read every frame by the bar and the
 * preview. {@link #get()} returns a cached snapshot, rebuilt only when a stored setting changes,
 * so reading it per frame costs nothing. The defaults are the look of iOS 26.
 */
final class BarStyle {

    // region Settings

    static final IntSetting OPACITY = new IntSetting("liquid_glass_opacity",
            "Opacity", "How much of the bar is material rather than see-through glass.", false,
            0, 100, "%", () -> 86)
            .help("How solid the bar's material is. Higher values hide more of what's behind the bar, lower values let the feed show more; in dark mode the very edge stays clearer (see Clear edge). The iOS look sits around 86%.");
    static final IntSetting VIBRANCY = new IntSetting("liquid_glass_vibrancy",
            "Vibrancy", "How much the glass boosts the colors behind it.", false,
            50, 200, "%", () -> 125)
            .help("Glass makes the colors behind it a little richer. 100% leaves them as they are, higher values saturate them more, lower ones wash them out.");
    static final IntSetting EDGE_CLARITY = new IntSetting("liquid_glass_edge_clarity",
            "Clear edge", "How clearly the rim shows what it bends in. Dark mode.", false,
            0, 100, "%", () -> 55)
            .help("In dark mode the very edge of the bar is clearer than its middle, so what the rim bends in from outside shows there. This sets how clear that edge is.");
    static final IntSetting RIM = new IntSetting("liquid_glass_rim",
            "Rim", "Brightness of the line around the bar.", false,
            0, 200, "%", () -> 100)
            .help("The thin line of light around the bar. 0% hides it, 200% doubles its brightness.");
    static final IntSetting GLARE = new IntSetting("liquid_glass_glare",
            "End glare", "White glare across the rounded ends. Light mode.", false,
            0, 100, "%", () -> 30)
            .help("In light mode a white glare runs across the bar's rounded ends, like light catching thick glass. This sets how strong it is.");
    static final IntSetting SHADOW = new IntSetting("liquid_glass_shadow",
            "Shadow", "The soft shadow under the bar.", false,
            0, 100, "%", () -> 50)
            .help("The soft shadow the bar casts on the feed under it. Needs Android 12 or newer.");

    // Stored by index: add new options at the end so a saved choice keeps its color.
    private static final int[] TINT_COLORS = {
            0, SystemColors.BLUE, SystemColors.PURPLE, SystemColors.PINK, SystemColors.ORANGE, SystemColors.GREEN, 0xFF40C8E0, 0xFFFFFFFF,
            ChoiceSetting.CUSTOM_COLOR};
    static final ChoiceSetting TINT = new ChoiceSetting("liquid_glass_tint",
            "Tint", "A color mixed into the bar.", false,
            new String[]{"None", "Blue", "Purple", "Pink", "Orange", "Green", "Teal", "White", "Custom"},
            TINT_COLORS, 0, SystemColors.INDIGO)
            .help("Mixes a color into the bar: subtle in light mode, stronger in dark mode. White frosts "
                    + "the bar a lighter grey in dark mode. The last swatch opens a color wheel to pick any color.");

    static final IntSetting HEIGHT = new IntSetting("liquid_glass_height",
            "Height", "How tall the bar is.", false,
            48, 84, "dp", () -> 64)
            .help("How tall the bar is. An ordinary bar is 48dp to 56dp; iOS 26's is about 64dp.");
    static final IntSetting SIDE_MARGIN = new IntSetting("liquid_glass_side_margin",
            "Side margin", "Space between the bar and the screen edges.", false,
            0, 60, "dp", () -> 22)
            .help("Space between the bar and the left and right edges of the screen. Bigger margins make a shorter, more floating bar.");
    static final IntSetting BOTTOM_GAP = new IntSetting("liquid_glass_bottom_gap",
            "Bottom gap", "Space under the bar.", false,
            0, 40, "dp", () -> 8)
            .help("Space between the bar and the navigation buttons or the gesture handle below it, measured the "
                    + "same way for both.");
    static final IntSetting ROUNDNESS = new IntSetting("liquid_glass_roundness",
            "Roundness", "100% is a full pill.", false,
            10, 100, "%", () -> 100)
            .help("How round the bar's corners are. 100% gives a full pill; lower values give a rounded rectangle. The selection follows.");
    static final IntSetting TAB_INSET = new IntSetting("liquid_glass_tab_inset",
            "Tab inset", "Space between the bar's ends and the outer tabs.", false,
            0, 40, "dp", () -> 10)
            .help("Space between the bar's ends and the first and last tabs. More pushes the tabs together.");

    static final IntSetting SELECTION_SHADE = new IntSetting("liquid_glass_selection_shade",
            "Selection shade", "How strongly the selected tab's capsule stands out.", false,
            0, 300, "%", () -> 100)
            .help("How strongly the capsule behind the selected tab stands out. 0% hides it.");
    static final IntSetting SELECTION_WIDTH = new IntSetting("liquid_glass_selection_width",
            "Selection width", "How much wider than its tab the capsule is.", false,
            0, 30, "dp", () -> 10)
            .help("How much wider than its tab the selection capsule is.");
    static final IntSetting SELECTION_INSET = new IntSetting("liquid_glass_selection_inset",
            "Selection inset", "Space between the capsule and the bar's top and bottom.", false,
            0, 14, "dp", () -> 4)
            .help("Space between the selection capsule and the bar's top and bottom. 0dp makes it fill the bar's height.");
    static final IntSetting DROP_SIZE = new IntSetting("liquid_glass_drop_size",
            "Drop size", "How much the selection swells while pressed.", false,
            100, 170, "%", () -> 130)
            .help("With the southstar21 style, pressing a tab swells the selection into a drop of glass. This sets how big the drop gets; past about 120% it pokes out of the bar.");

    static final IntSetting SHRUNK_SIZE = new IntSetting("liquid_glass_shrunk_size",
            "Shrunk size", "The bar's size while shrunk by scrolling.", false,
            50, 100, "%", () -> 83)
            .help("Scrolling down a feed shrinks the bar out of the way. This sets how small it gets.");

    // endregion

    // region Snapshot

    /** Where a bar gets its values: normally {@link #get()}, a demo overrides some. */
    interface Source {
        BarStyle get();
    }

    final float blurDp;
    /** 0..1 */
    final float refraction;
    final float opacity;
    final float vibrancy;
    final float edgeClarity;
    final float rim;
    final float glare;
    final float shadow;
    /** The tint color, or 0 for none. */
    final int tint;
    final int heightDp;
    final int sideMarginDp;
    final int bottomGapDp;
    /** 0..1, 1 = a full pill. */
    final float roundness;
    final int tabInsetDp;
    final float selectionShade;
    final int selectionWidthDp;
    final int selectionInsetDp;
    final float dropScale;
    final float shrunkScale;
    final boolean southstar21;
    final boolean glassyPill;
    /** iOS style: the capsule turns into clear glass while pressed (off: stays grey, like iOS). */
    final boolean glassWhileDragging;
    /** 0..1, 0.5 by default. */
    final float edgeColors;
    final boolean haptics;
    /** A tap on another tab opens it once the selection has glided there. */
    final boolean switchAfterGlide;
    /** A plain opaque pill: nothing behind the bar is recorded, blurred or bent. */
    final boolean solid;
    /** The Material 3 Expressive bar ({@link ExpressiveLayout#TOOLBAR} and so on), or 0 for none. Always solid. */
    final int expressive;
    /** Which of {@link ExpressiveColors#NAMES} it takes its colors from. */
    final int expressiveColors;
    /** The color to make them from when that is Custom. */
    final int expressiveSeed;
    /** The rest of what the Expressive garage sets. */
    final ExpressiveLook expressiveLook;
    /** Whether the docked bar shows its tabs' names. */
    final boolean expressiveNames;
    /** The tilt the glint follows: the phone's. */
    float tilt() {
        return TiltLight.angle();
    }

    /** The glass highlight moves as the phone tilts. */
    final boolean tiltLight;
    final boolean shrinkOnScroll;
    /** Scroll hides the bar. Off means shrink, including when the choice was never stored. */
    final boolean hideOnScroll;
    /** The page blurs towards the bottom of the screen behind the bar. */
    final boolean frostedEdge;
    /** That blur is only a thin lip. */
    final boolean edgeOnly;
    /** Changes whenever any value does. */
    final int version;

    private static BarStyle current;
    private static int changes;
    private static boolean listening;
    /** Held here: the preferences only keep listeners weakly. */
    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (prefs, key) -> stale();

    /** What to run when a value changed: the live bars, which draw nothing while nothing moves. */
    private static final java.util.Set<Runnable> WATCHERS = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** {@code changed} is held weakly: keep it. */
    static void watch(Runnable changed) {
        get();
        WATCHERS.add(changed);
    }

    static void unwatch(Runnable changed) {
        WATCHERS.remove(changed);
    }

    /** Other preferences are in place: listen to those. */
    static void startOver() {
        listening = false;
        stale();
    }

    /** Something changed: every value is read again. */
    static void stale() {
        changes++;
        for (Runnable r : new java.util.ArrayList<>(WATCHERS)) if (r != null) r.run();
    }

    /** Values that replace the stored ones, by setting key (booleans as 0 or 1), or null. */
    private final java.util.Map<String, Integer> overrides;

    private BarStyle(int version, java.util.Map<String, Integer> overrides) {
        this.version = version;
        this.overrides = overrides;
        blurDp = i(BarSettings.BLUR_RADIUS);
        refraction = i(BarSettings.REFRACTION) / 100f;
        opacity = i(OPACITY) / 100f;
        // The live bar only: glass standing down (see BarApp#glassYields) becomes the plain solid bar.
        expressive = b(BarSettings.SOLID) && b(BarSettings.EXPRESSIVE)
                ? choice(BarSettings.EXPRESSIVE_BAR) + 1 : ExpressiveLayout.NONE;
        expressiveColors = choice(BarSettings.EXPRESSIVE_COLORS);
        Integer seed = overrides != null ? overrides.get(BarSettings.EXPRESSIVE_COLORS.customKey()) : null;
        expressiveSeed = seed != null ? seed | 0xFF000000 : BarSettings.EXPRESSIVE_COLORS.getCustomColor();
        expressiveLook = expressive == ExpressiveLayout.NONE ? ExpressiveLook.PLAIN : new ExpressiveLook(this::of);
        expressiveNames = b(BarSettings.EXPRESSIVE_NAMES);
        boolean plain = expressive == ExpressiveLayout.NONE;
        vibrancy = i(VIBRANCY) / 100f;
        edgeClarity = i(EDGE_CLARITY) / 100f;
        rim = i(RIM) / 100f;
        glare = i(GLARE) / 100f;
        // The Expressive bars draw their own (see ExpressivePainter).
        shadow = plain ? i(SHADOW) / 100f : 0f;
        Integer tintOverride = overrides != null ? overrides.get(TINT.key) : null;
        int tintIndex = tintOverride != null ? tintOverride : TINT.get();
        tintIndex = Math.max(0, Math.min(TINT_COLORS.length - 1, tintIndex));
        Integer customOverride = overrides != null ? overrides.get(TINT.customKey()) : null;
        tint = TINT.isCustom(tintIndex)
                ? (customOverride != null ? customOverride | 0xFF000000 : TINT.getCustomColor())
                : TINT_COLORS[tintIndex];
        // Their sizes are the Expressive garage's, not the Shape sliders'.
        heightDp = plain ? i(HEIGHT) : expressiveLook.heightDp(expressive);
        sideMarginDp = i(SIDE_MARGIN);
        bottomGapDp = plain ? i(BOTTOM_GAP) : docked() ? 0 : expressiveLook.gapDp;
        roundness = plain ? i(ROUNDNESS) / 100f : 1f;
        tabInsetDp = plain ? i(TAB_INSET) : Math.round(ExpressiveLayout.tabInsetDp(expressive) * expressiveLook.size);
        selectionShade = i(SELECTION_SHADE) / 100f;
        selectionWidthDp = i(SELECTION_WIDTH);
        selectionInsetDp = i(SELECTION_INSET);
        dropScale = i(DROP_SIZE) / 100f;
        // They fold to the open tab instead of getting smaller.
        shrunkScale = plain ? i(SHRUNK_SIZE) / 100f : 1f;
        // The live bar is Solid while its glass stands down (see BarApp#glassYields); previews show what's picked.
        solid = b(BarSettings.SOLID)
                || (overrides == null && BarKit.app().glassYields());
        // The solid bar has none of the glass: its selection is the plain capsule.
        southstar21 = !solid && b(BarSettings.SOUTHSTAR21_STYLE);
        glassyPill = !solid && b(BarSettings.GLASSY_PILL);
        glassWhileDragging = !solid && b(BarSettings.GLASS_WHILE_DRAGGING);
        // Not while the glass stands down: what it stands down for has the bottom of the screen then.
        frostedEdge = b(BarSettings.FROSTED_EDGE) && !docked() && (!solid || b(BarSettings.SOLID));
        edgeOnly = b(BarSettings.EDGE_ONLY);
        edgeColors = i(BarSettings.EDGE_COLORS) / 100f;
        haptics = b(BarSettings.HAPTICS);
        switchAfterGlide = b(BarSettings.SWITCH_AFTER_GLIDE);
        // The glint only moves on Android 13+, where the motion sensor is read (see GlassLens).
        tiltLight = !solid && b(BarSettings.TILT_LIGHT)
                && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU;
        shrinkOnScroll = b(BarSettings.SHRINK_ON_SCROLL);
        hideOnScroll = choice(BarSettings.SCROLL_ACTION) == BarSettings.SCROLL_HIDE;
    }

    /** The Expressive bar along the bottom edge: pages end above it. */
    boolean docked() {
        return expressive == ExpressiveLayout.DOCKED;
    }

    /** Whether this is one of the Expressive bars that float above the bottom of the screen. */
    boolean floating() {
        return expressive != ExpressiveLayout.NONE && !docked();
    }

    private int of(Setting setting) {
        if (setting instanceof IntSetting) return i((IntSetting) setting);
        if (setting instanceof ChoiceSetting) return choice((ChoiceSetting) setting);
        return b((BooleanSetting) setting) ? 1 : 0;
    }

    private int i(IntSetting setting) {
        Integer value = overrides != null ? overrides.get(setting.key) : null;
        return value != null ? value : setting.get();
    }

    private boolean b(BooleanSetting setting) {
        Integer value = overrides != null ? overrides.get(setting.key) : null;
        return value != null ? value != 0 : setting.get();
    }

    private int choice(ChoiceSetting setting) {
        Integer value = overrides != null ? overrides.get(setting.key) : null;
        int index = value != null ? value : setting.get();
        if (index < 0 || index >= setting.labels.length) return setting.getDefault();
        return index;
    }

    /** The current values. Cheap: rebuilt only after a setting changed. */
    static BarStyle get() {
        if (!listening) listening = BarKit.addChangeListener(LISTENER);
        // Until the preferences are there, nothing can tell us about changes: rebuild each time.
        if (current == null || current.version != changes || !listening) current = new BarStyle(changes, null);
        return current;
    }

    /**
     * The current values with some replaced, for a demo or a comparison. Not cached; the
     * version differs whenever the stored settings or the overrides do.
     */
    static BarStyle withOverrides(java.util.Map<String, Integer> overrides) {
        get();
        return new BarStyle(31 * (changes + 1) + overrides.hashCode() + 0x40000000, overrides);
    }

    // endregion

    // region Presets, defaults and demos

    /**
     * Looks to apply in one tap from the preview, by name. Each starts from the defaults
     * (the southstar21 look) and changes the values listed, by setting key.
     */
    static final java.util.Map<String, java.util.Map<String, Integer>> PRESETS = new java.util.LinkedHashMap<>();

    static {
        PRESETS.put("southstar21", new java.util.HashMap<>());
        PRESETS.put("iOS", preset("liquid_glass_southstar21_style", 0));
        PRESETS.put("Clear", preset(
                "liquid_glass_opacity", 55, "liquid_glass_blur_radius", 2, "liquid_glass_refraction", 80,
                "liquid_glass_edge_clarity", 85, "liquid_glass_vibrancy", 140, "liquid_glass_rim", 120));
        PRESETS.put("Frosted", preset(
                "liquid_glass_opacity", 92, "liquid_glass_blur_radius", 16, "liquid_glass_refraction", 40,
                "liquid_glass_vibrancy", 110, "liquid_glass_edge_clarity", 30));
        PRESETS.put("Bold", preset(
                "liquid_glass_height", 72, "liquid_glass_selection_shade", 200, "liquid_glass_selection_width", 16,
                "liquid_glass_rim", 160, "liquid_glass_shadow", 80));
        PRESETS.put("Minimal", preset(
                "liquid_glass_height", 56, "liquid_glass_side_margin", 40, "liquid_glass_rim", 40,
                "liquid_glass_shadow", 10, "liquid_glass_selection_shade", 60, "liquid_glass_glare", 0));
        PRESETS.put("Neon", preset(
                "liquid_glass_tint", 2, "liquid_glass_vibrancy", 180, "liquid_glass_rim", 180,
                "liquid_glass_opacity", 75, "liquid_glass_refraction", 90, "liquid_glass_southstar21_style", 1));
    }

    private static java.util.Map<String, Integer> preset(Object... keysAndValues) {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) map.put((String) keysAndValues[i], (Integer) keysAndValues[i + 1]);
        return map;
    }

    /** What {@code settings} are set to, with {@code color}'s own custom color. */
    static java.util.Map<String, Integer> stored(java.util.List<Setting> settings, ChoiceSetting color) {
        java.util.Map<String, Integer> current = new java.util.HashMap<>();
        for (Setting setting : settings) {
            if (setting instanceof IntSetting) current.put(setting.key, ((IntSetting) setting).get());
            else if (setting instanceof ChoiceSetting) current.put(setting.key, ((ChoiceSetting) setting).get());
            else if (setting instanceof BooleanSetting) current.put(setting.key, ((BooleanSetting) setting).get() ? 1 : 0);
        }
        // The Custom color, which presets leave alone.
        current.put(color.customKey(), color.getCustomColor());
        return current;
    }

    /** Stores {@code values} (by setting key, as {@link #stored} gives them); others are left alone. */
    static void store(java.util.Map<String, Integer> values, java.util.List<Setting> settings, ChoiceSetting color) {
        for (Setting setting : settings) {
            Integer value = values.get(setting.key);
            if (value == null) continue;
            if (setting instanceof IntSetting) {
                if (((IntSetting) setting).get() != value) ((IntSetting) setting).set(value);
            } else if (setting instanceof ChoiceSetting) {
                if (((ChoiceSetting) setting).get() != value) ((ChoiceSetting) setting).set(value);
            } else if (setting instanceof BooleanSetting) {
                if (((BooleanSetting) setting).get() != (value != 0)) ((BooleanSetting) setting).set(value != 0);
            }
        }
        Integer custom = values.get(color.customKey());
        if (custom != null && (custom | 0xFF000000) != color.getCustomColor()) color.setCustomColor(custom);
    }

    /** What {@code settings} are when nobody has touched them. */
    static java.util.Map<String, Integer> defaults(java.util.List<Setting> settings) {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        for (Setting setting : settings) {
            if (setting instanceof IntSetting) map.put(setting.key, ((IntSetting) setting).getDefault());
            else if (setting instanceof ChoiceSetting) map.put(setting.key, ((ChoiceSetting) setting).getDefault());
            else if (setting instanceof BooleanSetting) map.put(setting.key, ((BooleanSetting) setting).getDefault() ? 1 : 0);
        }
        return map;
    }

    /** The settings that make up a glass or solid bar's look; the Expressive ones' are {@link GarageKind}'s. */
    static java.util.List<Setting> lookSettings() {
        return java.util.Arrays.asList(BarSettings.SOUTHSTAR21_STYLE, BarSettings.BLUR_RADIUS, BarSettings.REFRACTION,
                OPACITY, VIBRANCY, EDGE_CLARITY, RIM, GLARE, SHADOW, TINT, BarSettings.TILT_LIGHT, HEIGHT, SIDE_MARGIN,
                BOTTOM_GAP, ROUNDNESS, TAB_INSET, SELECTION_SHADE, SELECTION_WIDTH, SELECTION_INSET,
                BarSettings.GLASSY_PILL, BarSettings.GLASS_WHILE_DRAGGING, BarSettings.EDGE_COLORS, DROP_SIZE,
                BarSettings.FROSTED_EDGE, BarSettings.EDGE_ONLY);
    }

    // endregion

    /**
     * The glass material's color at {@code alpha}: iOS's near black rgb(12, 14, 17)
     * in dark mode or near white rgb(250, 250, 252) in light mode, or the app's own, with the tint mixed in.
     */
    int material(boolean dark, int alpha) {
        int base = BarKit.app().surface(dark);
        if (base == 0) base = dark ? 0xFF0C0E11 : 0xFFFAFAFC;
        int r = Color.red(base), g = Color.green(base), b = Color.blue(base);
        if (tint != 0) {
            float k = dark ? 0.32f : 0.16f;
            r = Math.round(r + (Color.red(tint) - r) * k);
            g = Math.round(g + (Color.green(tint) - g) * k);
            b = Math.round(b + (Color.blue(tint) - b) * k);
        }
        return Color.argb(alpha, r, g, b);
    }
}
