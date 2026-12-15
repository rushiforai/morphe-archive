package app.template.extension.truecaller.glass;

/**
 * The floating glass bar's fixed look and the plain decisions around it. Upstream these came from
 * slider settings; here they are hxreborn's defaults as constants (there is one on/off switch, in
 * Patch settings). Plain Java, so a JVM unit test can check it.
 */
public final class GlassConfig {
    /** Blur radius of the page behind the bar, in dp (upstream FloatingNavigationView default). */
    public static final int BLUR_STRENGTH_DP = 7;

    /** Alpha (0-255) of the stock bar colour drawn over the blur (upstream FloatingNavigationView default). */
    public static final int TINT_ALPHA = 150;

    /** Bar height relative to the stock bar's own row height, in percent (upstream HEIGHT default). */
    public static final int HEIGHT_PERCENT = 100;

    /** Bar width from the narrowest fit (0) to the full width (50), upstream WIDTH default. */
    public static final int WIDTH_STEP = 0;

    /** Largest WIDTH_STEP, the upstream slider range. */
    public static final int WIDTH_STEPS = 50;

    /** Space each button takes, in dp; 0 is auto (upstream BUTTON_SPACING default). */
    public static final int BUTTON_SPACING_DP = 0;

    /** Gap below the bar inside the view, in dp (upstream BOTTOM_MARGIN default). */
    public static final int BOTTOM_MARGIN_DP = 0;

    /** Visibility of the thin edge around the bar, in percent (upstream EDGE default). */
    public static final int EDGE_PERCENT = 100;

    /** The selection grows into a magnifying lens while pressed (Android 13+). */
    public static final boolean GLASS_LENS = true;

    /** The selection can be dragged across the tabs. */
    public static final boolean SWIPE_BETWEEN_TABS = true;

    /** Each tab opens while it is dragged over (off upstream: some apps feel jumpy). */
    public static final boolean SWITCH_WHILE_DRAGGING = false;

    /** A tick when a drag crosses a tab. */
    public static final boolean HAPTIC_FEEDBACK = true;

    /** Labels under the icons. */
    public static final boolean SHOW_LABELS = true;

    /** Gap between the bar and the system navigation bar (gesture handle or buttons), in dp. */
    public static final int SYSTEM_BAR_GAP_DP = 8;

    /** The floating bar is shown only while the stock bar has at least this many visible tabs. */
    public static final int MIN_TABS = 2;

    private GlassConfig() {
    }

    /** The first id that was found (non-zero), else 0. */
    public static int firstFound(int... ids) {
        if (ids == null) return 0;
        for (int id : ids) {
            if (id != 0) return id;
        }
        return 0;
    }

    /** Whether the floating bar is shown for a stock bar with this many visible tabs. */
    public static boolean showsBar(int shownTabs) {
        return shownTabs >= MIN_TABS;
    }

    /**
     * The space the page keeps free at the bottom: the floating bar and its margin while the bar is
     * shown, otherwise the system navigation bar (the stock bar padded itself for it).
     */
    public static int reservedSpace(boolean barShown, int barHeight, int barMargin, int systemBarBottom) {
        if (barShown) return Math.max(0, barHeight) + Math.max(0, barMargin);
        return Math.max(0, systemBarBottom);
    }

    /** Bottom margin of the floating bar: above the system navigation bar plus a small gap. */
    public static int barMargin(int systemBarBottom, int gapPx) {
        return Math.max(0, systemBarBottom) + Math.max(0, gapPx);
    }

    static float fraction(int percent) {
        return percent / 100f;
    }
}
