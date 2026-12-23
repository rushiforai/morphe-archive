package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowManager;

/**
 * Window-size/layout-mode resolver for the Harpy shell and pages.
 *
 * Modes:
 *   auto   - tablet when the current window is at least 600x480dp (phone landscape
 *            and narrow split-screen windows stay mobile).
 *   mobile - force the phone shell (single column + capsule navigation).
 *   tablet - force tablet shell when width >= 600dp; safely falls back to mobile
 *            on narrower windows so forced tablet mode never overflows a phone.
 *
 * Layout always uses the current window configuration, never view/decor heights, so
 * the soft keyboard (IME) resizing the content area cannot collapse two-pane layouts
 * or flip the shell mode. When IME is visible the caller keeps the pre-IME height.
 */
final class HarpyLayout {

    static final String MODE_AUTO = "auto";
    static final String MODE_MOBILE = "mobile";
    static final String MODE_TABLET = "tablet";

    static final int TIER_COMPACT = 0;
    static final int TIER_MEDIUM = 1;
    static final int TIER_EXPANDED = 2;
    static final int TIER_WIDE = 3;

    static final int TABLET_MIN_WIDTH_DP = 600;
    static final int TABLET_MIN_HEIGHT_DP = 480;
    static final int EXPANDED_MIN_WIDTH_DP = 840;
    static final int WIDE_MIN_WIDTH_DP = 1200;
    static final int ICON_RAIL_WIDTH_DP = 76;
    static final int SIDEBAR_WIDTH_DP = 232;
    static final int TABLET_CONTENT_MAX_DP = 680;
    static final int MOBILE_WIDE_CONTENT_MAX_DP = 600;
    static final int SIDE_COLUMN_WIDTH_DP = 300;
    static final String PREF_SIDE_COLUMN = "sideColumnEnabled";
    static final boolean SIDE_COLUMN_DEFAULT = true;

    static final int POSTURE_STANDARD = 0;
    static final int POSTURE_BOOK = 1;
    static final int POSTURE_TABLETOP = 2;
    static final int POSTURE_SPLIT = 3;

    final String prefMode;
    final int widthDp;
    final int heightDp;
    final boolean tablet;
    final int tier;
    final int posture;
    final int sidebarWidthDp;
    final int maxContentWidthDp;

    private HarpyLayout(String prefMode, int widthDp, int heightDp, boolean tablet,
                        int tier, int posture, int sidebarWidthDp, int maxContentWidthDp) {
        this.prefMode = prefMode;
        this.widthDp = widthDp;
        this.heightDp = heightDp;
        this.tablet = tablet;
        this.tier = tier;
        this.posture = posture;
        this.sidebarWidthDp = sidebarWidthDp;
        this.maxContentWidthDp = maxContentWidthDp;
    }

    static String normalizeMode(String raw) {
        String value = raw != null ? raw.trim().toLowerCase(java.util.Locale.ROOT) : "";
        if (MODE_TABLET.equals(value)) return MODE_TABLET;
        if (MODE_MOBILE.equals(value) || "phone".equals(value)) return MODE_MOBILE;
        return MODE_AUTO;
    }

    static HarpyLayout resolve(Context context, String prefMode) {
        Configuration config = context != null && context.getResources() != null
                ? context.getResources().getConfiguration() : null;
        int widthDp = config != null ? config.screenWidthDp : 0;
        int heightDp = config != null ? config.screenHeightDp : 0;
        if (widthDp <= 0 || heightDp <= 0) {
            DisplayMetrics dm = context != null && context.getResources() != null
                    ? context.getResources().getDisplayMetrics() : null;
            float density = dm != null && dm.density > 0f ? dm.density : 1f;
            if (dm != null) {
                if (widthDp <= 0) widthDp = Math.round(dm.widthPixels / density);
                if (heightDp <= 0) heightDp = Math.round(dm.heightPixels / density);
            }
        }
        return fromSize(prefMode, widthDp, heightDp, detectMultiWindow(context));
    }

    /**
     * Resolve against an incoming Configuration. If IME is visible and only the
     * height shrank (same width), keep the previous stable height so keyboards never
     * drop the shell/two-pane below the height threshold.
     */
    static HarpyLayout resolveStable(Context context, String prefMode, Configuration config,
                                     HarpyLayout previous, boolean imeVisible) {
        int widthDp = config != null ? config.screenWidthDp : 0;
        int heightDp = config != null ? config.screenHeightDp : 0;
        if (widthDp <= 0 || heightDp <= 0) {
            return resolve(context, prefMode);
        }
        if (imeVisible && previous != null
                && widthDp == previous.widthDp && heightDp < previous.heightDp) {
            heightDp = previous.heightDp;
        }
        return fromSize(prefMode, widthDp, heightDp, detectMultiWindow(context));
    }

    static HarpyLayout fromSize(String prefMode, int widthDp, int heightDp) {
        return fromSize(prefMode, widthDp, heightDp, false);
    }

    static HarpyLayout fromSize(String prefMode, int widthDp, int heightDp,
                                boolean multiWindow) {
        String mode = normalizeMode(prefMode);
        int safeWidth = Math.max(0, widthDp);
        int safeHeight = Math.max(0, heightDp);
        boolean tablet;
        if (MODE_MOBILE.equals(mode)) {
            tablet = false;
        } else if (MODE_TABLET.equals(mode)) {
            // Height guard is relaxed for the shell; two-pane panels still check
            // height >= 480dp themselves.
            tablet = safeWidth >= TABLET_MIN_WIDTH_DP;
        } else {
            tablet = safeWidth >= TABLET_MIN_WIDTH_DP
                    && safeHeight >= TABLET_MIN_HEIGHT_DP;
        }
        int tier;
        if (!tablet) {
            tier = TIER_COMPACT;
        } else if (safeWidth >= WIDE_MIN_WIDTH_DP) {
            tier = TIER_WIDE;
        } else if (safeWidth >= EXPANDED_MIN_WIDTH_DP) {
            tier = TIER_EXPANDED;
        } else {
            tier = TIER_MEDIUM;
        }
        int posture = resolvePosture(tablet, safeWidth, safeHeight, multiWindow);
        boolean iconRail = tier == TIER_MEDIUM
                || posture == POSTURE_TABLETOP
                || posture == POSTURE_SPLIT;
        int sidebarDp = tablet
                ? (iconRail ? ICON_RAIL_WIDTH_DP : SIDEBAR_WIDTH_DP)
                : 0;
        int contentMaxDp = tablet
                ? TABLET_CONTENT_MAX_DP
                : (safeWidth >= TABLET_MIN_WIDTH_DP ? MOBILE_WIDE_CONTENT_MAX_DP : 0);
        return new HarpyLayout(mode, safeWidth, safeHeight, tablet, tier, posture,
                sidebarDp, contentMaxDp);
    }

    /**
     * Framework-only fold/window posture heuristic (no androidx.window / WindowInsets):
     * - BOOK: portrait or near-square unfolded/tablet window (e.g. inner foldable display)
     * - TABLETOP: short wide window where vertical space is limited (half-folded/stand)
     * - SPLIT: window noticeably smaller than the maximum window (split-screen/freeform)
     */
    private static int resolvePosture(boolean tablet, int widthDp, int heightDp,
                                      boolean multiWindow) {
        int posture = POSTURE_STANDARD;
        if (tablet && widthDp > 0 && heightDp > 0) {
            if (heightDp >= widthDp * 1.15f
                    || (heightDp >= widthDp * 0.9f && widthDp <= 1100)) {
                posture = POSTURE_BOOK;
            } else if (heightDp < 600 && widthDp >= heightDp * 1.5f) {
                posture = POSTURE_TABLETOP;
            }
        }
        if (tablet && multiWindow) posture = POSTURE_SPLIT;
        return posture;
    }

    private static boolean detectMultiWindow(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 30) return false;
        try {
            WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return false;
            Rect current = wm.getCurrentWindowMetrics().getBounds();
            Rect maximum = wm.getMaximumWindowMetrics().getBounds();
            if (current == null || maximum == null) return false;
            long currentArea = (long) current.width() * current.height();
            long maximumArea = (long) maximum.width() * maximum.height();
            if (currentArea <= 0L || maximumArea <= 0L) return false;
            return currentArea < (long) (maximumArea * 0.85f);
        } catch (Throwable ignored) {
            return false;
        }
    }

    boolean isTablet() {
        return tablet;
    }

    boolean isIconRail() {
        return tablet && sidebarWidthDp <= ICON_RAIL_WIDTH_DP;
    }

    boolean isExpandedSidebar() {
        return tablet && sidebarWidthDp > ICON_RAIL_WIDTH_DP;
    }

    boolean isBookPosture() {
        return posture == POSTURE_BOOK;
    }

    boolean isTabletopPosture() {
        return posture == POSTURE_TABLETOP;
    }

    boolean isSplitPosture() {
        return posture == POSTURE_SPLIT;
    }

    boolean isWide() {
        return tablet && tier == TIER_WIDE;
    }

    /** Wide tier can host the optional right-hand info/trends column. */
    boolean canUseSideColumn() {
        if (!tablet || tier != TIER_WIDE || heightDp < TABLET_MIN_HEIGHT_DP) return false;
        // Hide the side column in short wide/tabletop/split windows; it would leave
        // too little vertical room and competes with split content.
        return !(heightDp < 600 && widthDp > 0 && widthDp >= heightDp * 1.5f);
    }

    int sideColumnWidthPx(Context context) {
        return canUseSideColumn() ? dp(context, SIDE_COLUMN_WIDTH_DP) : 0;
    }

    static boolean readSideColumnEnabled(Context context) {
        if (context == null) return SIDE_COLUMN_DEFAULT;
        try {
            return context.getSharedPreferences("f4t_harpy", Context.MODE_PRIVATE)
                    .getBoolean(PREF_SIDE_COLUMN, SIDE_COLUMN_DEFAULT);
        } catch (Throwable ignored) {
            return SIDE_COLUMN_DEFAULT;
        }
    }

    /** Two-pane panels additionally require enough height to avoid cramped splits. */
    boolean canUseTwoPane() {
        return tablet && tier >= TIER_EXPANDED && heightDp >= TABLET_MIN_HEIGHT_DP;
    }

    static int dp(Context context, int value) {
        if (context == null || context.getResources() == null) return value;
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static float density(Context context) {
        if (context == null || context.getResources() == null) return 1f;
        float d = context.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }

    int sidebarWidthPx(Context context) {
        return dp(context, sidebarWidthDp);
    }

    int maxContentWidthPx(Context context) {
        return maxContentWidthDp > 0 ? dp(context, maxContentWidthDp) : 0;
    }

    /** Current window width in dp-derived pixels (not physical screen assumptions). */
    int resolvedWindowWidthPx(Context context) {
        if (widthDp > 0) return Math.round(widthDp * density(context));
        if (context != null && context.getResources() != null) {
            int dp = context.getResources().getConfiguration().screenWidthDp;
            if (dp > 0) return Math.round(dp * density(context));
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            if (dm != null) return dm.widthPixels;
        }
        return 0;
    }

    int resolvedWindowHeightPx(Context context) {
        if (heightDp > 0) return Math.round(heightDp * density(context));
        if (context != null && context.getResources() != null) {
            int dp = context.getResources().getConfiguration().screenHeightDp;
            if (dp > 0) return Math.round(dp * density(context));
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            if (dm != null) return dm.heightPixels;
        }
        return 0;
    }

    /**
     * Approximate width of a single full-width content page after the sidebar and
     * centered max-width constraint. Used by pages that need a container-ish width
     * before Android has measured their views.
     */
    int resolvedPageContentWidthPx(Context context) {
        int window = resolvedWindowWidthPx(context);
        if (window <= 0) return 0;
        int sideColumn = canUseSideColumn() && readSideColumnEnabled(context)
                ? sideColumnWidthPx(context) : 0;
        int available = Math.max(0, window - sidebarWidthPx(context) - sideColumn);
        int max = maxContentWidthPx(context);
        if (max > 0 && available > max) return max;
        return available;
    }

    static int windowWidthPx(Context context) {
        return activeForSizing(context).resolvedWindowWidthPx(context);
    }

    static int windowHeightPx(Context context) {
        return activeForSizing(context).resolvedWindowHeightPx(context);
    }

    static int pageContentWidthPx(Context context) {
        return activeForSizing(context).resolvedPageContentWidthPx(context);
    }

    static int sheetPanelMaxWidthPx(Context context) {
        if (context == null) return 0;
        HarpyLayout resolved = activeForSizing(context);
        if (!resolved.isTablet() && resolved.widthDp < TABLET_MIN_WIDTH_DP) return 0;
        int max = dp(context, 480);
        int window = resolved.resolvedWindowWidthPx(context);
        int limit = window - dp(context, 32);
        if (window > 0 && limit > 0 && max > limit) {
            max = Math.max(dp(context, 220), limit);
        }
        return max;
    }

    static HarpyLayout active(Context context) {
        return activeForSizing(context);
    }

    private static HarpyLayout activeForSizing(Context context) {
        HarpyLayout active = HarpyActivity.currentLayoutForSizing();
        if (active != null) return active;
        return resolve(context, readPrefMode(context));
    }

    private static String readPrefMode(Context context) {
        if (context == null) return MODE_AUTO;
        try {
            return context.getSharedPreferences("f4t_harpy", Context.MODE_PRIVATE)
                    .getString("layoutMode", MODE_AUTO);
        } catch (Throwable ignored) {
            return MODE_AUTO;
        }
    }
}
