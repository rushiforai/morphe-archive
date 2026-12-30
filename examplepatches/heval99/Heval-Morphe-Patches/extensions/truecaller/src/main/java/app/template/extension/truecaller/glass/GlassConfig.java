package app.template.extension.truecaller.glass;

/**
 * The floating glass bar's default look and the plain decisions around it. The look can be changed
 * on the Navigation bar page of Patch settings (NavigationBarPage, ported from hxreborn); these
 * constants are its defaults, so with nothing changed on the page the bar looks as it did before
 * the page existed. Plain Java, so a JVM unit test can check it.
 */
public final class GlassConfig {
    /** Blur radius of the page behind the bar, in dp (upstream FloatingNavigationView default). */
    public static final int BLUR_STRENGTH_DP = 7;

    /** Alpha (0-255) of the stock bar colour drawn over the blur (upstream FloatingNavigationView default). */
    public static final int TINT_ALPHA = 150;

    /** The Bar opacity slider position (percent) that gives TINT_ALPHA: round(59 * 255 / 100) = 150. */
    public static final int TINT_OPACITY_PERCENT = 59;

    /**
     * Bar height relative to the stock bar's own row height, in percent (upstream HEIGHT default).
     * Values below 100 only shrink the bar while labels are off (contentHeight keeps the labelled row).
     */
    public static final int HEIGHT_PERCENT = 100;

    /** Bar width from the narrowest fit (0) to the full width (50), upstream WIDTH default. */
    public static final int WIDTH_STEP = 0;

    /** Largest WIDTH_STEP, the upstream slider range. */
    public static final int WIDTH_STEPS = 50;

    /** Width steps below the natural fit, down to the compact bar (COMPACT_TAB_DP per labelled tab). */
    public static final int WIDTH_NARROW_STEPS = 25;

    /** Space each button takes, in dp; 0 is auto (upstream BUTTON_SPACING default). */
    public static final int BUTTON_SPACING_DP = 0;

    /** Gap below the bar inside the view, in dp (upstream BOTTOM_MARGIN default). */
    public static final int BOTTOM_MARGIN_DP = 0;

    /** Visibility of the thin edge around the bar, in percent (upstream EDGE default). */
    public static final int EDGE_PERCENT = 100;

    /** Edge refraction of the blurred page, in percent of the shipped strength (GlassSurface). */
    public static final int REFRACTION_PERCENT = 100;

    /** Light along the top and the edge of the bar, in percent; off as shipped. */
    public static final int SHINE_PERCENT = 0;

    /** Fine grain on the glass, in percent; off as shipped. */
    public static final int GRAIN_PERCENT = 0;

    /** The pill behind the selected tab is drawn while the bar is at rest (#252). */
    public static final boolean SHOW_SELECTION = true;

    /** The selection grows into a magnifying lens while pressed (Android 13+). */
    public static final boolean GLASS_LENS = true;

    /** The selection can be dragged across the tabs. */
    public static final boolean SWIPE_BETWEEN_TABS = true;

    /** Each tab opens while it is dragged over (off upstream: some apps feel jumpy). */
    public static final boolean SWITCH_WHILE_DRAGGING = false;

    /** A tick when a drag crosses a tab. */
    public static final boolean HAPTIC_FEEDBACK = true;

    /** Labels under the icons (the page's Labels choice: always, selected tab only or off). */
    public static final boolean SHOW_LABELS = true;

    /** Gap between the bar and the system navigation bar (gesture handle or buttons), in dp. */
    public static final int SYSTEM_BAR_GAP_DP = 8;

    /** The floating bar is shown only while the stock bar has at least this many visible tabs. */
    public static final int MIN_TABS = 2;

    /**
     * The screen the search button beside the bar opens (#279), or null where the app has no such
     * button (the Navigation bar page then hides its rows). Truecaller has none: its main screen
     * already has a search field.
     */
    public static final String SEARCH_ACTIVITY = null;

    /** Android 12, the first version that can blur the page behind the bar (RenderEffect). */
    static final int BLUR_SDK = 31;

    /** The search button is off until it is switched on. */
    public static final boolean SEARCH_BUTTON = false;

    /** Gap between the bar and the search button, in dp. */
    public static final int SEARCH_GAP_DP = 8;

    /**
     * Narrowest labelled tab beside the search button, in dp: five tabs, the gap and a 48 dp button
     * fit on a 360 dp phone (5 x 56 + 8 + 8 + 48 = 344).
     */
    public static final int COMPACT_TAB_DP = 56;

    private GlassConfig() {
    }

    /**
     * Whether the bar is drawn solid because Android has no blur (#278): the style is then always Tinted, the bar
     * is opaque until Bar opacity is lowered, and the page offers only what works without blur.
     */
    static boolean drawsSolid(int sdk) {
        return sdk < BLUR_SDK;
    }

    /**
     * One side of the system bars before Android 11, which has no insets per type: the window inset also holds
     * the keyboard and the stable one stays while the bars are hidden, so it is the smaller of the two.
     */
    static int systemBarInset(int windowInset, int stableInset) {
        return Math.max(0, Math.min(windowInset, stableInset));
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

    /** Whether the search button is shown: the app has a search screen and the switch is on. */
    static boolean showsSearchButton(String searchActivity, boolean switchedOn) {
        return searchActivity != null && switchedOn;
    }

    /** Whether the search button sits left of the bar: at the start in a left-to-right layout. */
    static boolean searchButtonOnLeft(boolean atStart, boolean rightToLeft) {
        return atStart != rightToLeft;
    }

    /**
     * The search button's size beside the bar: the bar's height, else the touch size, whichever
     * still leaves the bar's narrowest fit and the gap within the available width; 0 when neither
     * does (the button is then hidden for that layout).
     */
    static int searchButtonSize(int availableWidth, int minimumBarWidth, int barHeight, int minimumTouch, int gap) {
        if (minimumBarWidth + gap + barHeight <= availableWidth) return barHeight;
        final int small = Math.min(barHeight, minimumTouch);
        if (small > 0 && minimumBarWidth + gap + small <= availableWidth) return small;
        return 0;
    }

    /** The compact bar width beside the search button: each tab at {@code tabWidth}, plus the insets. */
    static int compactBarWidth(int tabs, int tabWidth, int insets) {
        return Math.max(0, tabs) * Math.max(0, tabWidth) + Math.max(0, insets);
    }

    /**
     * The bar width for a Width step: 0 is the natural fit, 1..WIDTH_STEPS grow towards {@code full}
     * (never below the natural fit), -1..-WIDTH_NARROW_STEPS shrink towards {@code compact}.
     */
    static int barWidth(int step, int compact, int natural, int full) {
        if (step >= 0) {
            final int widest = Math.max(natural, full);
            return natural + Math.round((widest - natural) * (Math.min(step, WIDTH_STEPS) / (float) WIDTH_STEPS));
        }
        final int narrowest = Math.min(compact, natural);
        return natural - Math.round((natural - narrowest)
                * (Math.min(-step, WIDTH_NARROW_STEPS) / (float) WIDTH_NARROW_STEPS));
    }

    /** Height of the selection pill around an icon (labels off): {@code wanted}, at most the bar's {@code span}. */
    static float iconPillHeight(float span, float wanted) {
        return Math.min(span, Math.max(0f, wanted));
    }

    /** Top of a pill of {@code height} centred on the icon, kept inside {@code top..bottom}. */
    static float iconPillTop(float top, float bottom, float iconCenterY, float height) {
        return Math.max(top, Math.min(bottom - height, iconCenterY - height / 2f));
    }

    /** The bar width beside a button of {@code buttonSize}: never wider than the room left for it. */
    static int barWidthBesideButton(int barWidth, int availableWidth, int buttonSize, int gap) {
        return Math.max(0, Math.min(barWidth, availableWidth - buttonSize - gap));
    }

    static float fraction(int percent) {
        return percent / 100f;
    }

    /** Material's label visibility mode "unlabeled" (NavigationBarView.LABEL_VISIBILITY_UNLABELED). */
    static final int LABEL_VISIBILITY_UNLABELED = 2;

    /** Gravity.CENTER, kept as a plain constant for the JVM unit test. */
    private static final int GRAVITY_CENTER = 0x11;

    /**
     * Whether an icon slot (Material's content container) is already centred: CENTER gravity with
     * equal top and bottom margins, as Material's icon-only layout sets it.
     */
    static boolean centeredIcon(int gravity, int topMargin, int bottomMargin) {
        return gravity == GRAVITY_CENTER && topMargin == bottomMargin;
    }

    /**
     * The width a tab needs before the gap is added: with labels the whole Material item (label
     * included), without labels only its icon, so hidden labels no longer widen the bar.
     */
    static int tabContentWidth(boolean labels, int itemWidth, int iconWidth) {
        return (labels || iconWidth <= 0) ? itemWidth : iconWidth;
    }

    /**
     * The lowest bar height that still fits the tabs: with labels the stock row (capped at the base
     * height, as before), without labels the tallest icon with the pill padding around it; never
     * below the minimum touch size.
     */
    static int contentHeight(boolean labels, int rowHeight, int baseHeight, int iconHeight, int padding,
            int minimumTouch) {
        final int content = (labels || iconHeight <= 0) ? Math.min(rowHeight, baseHeight)
                : iconHeight + 2 * Math.max(0, padding);
        return Math.max(content, minimumTouch);
    }
}
