package app.aqua.extension.facebook.ui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.settings.FacebookSettings;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.glass.GlassBar;
import app.aqua.extension.glass.ViewTabs;

/**
 * Controls Facebook's native bottom navigation tab bar toggle and attaches the real-time GPU
 * Liquid Glass navigation bar ({@link GlassBar}, ported from Prophet1218/Facebook-patches)
 * onto {@code FbMainTabActivity} with scroll auto-hide and live Aqua Settings toggling.
 */
@SuppressWarnings("unused")
public final class FacebookLiquidGlassNavBar {
    private static final String TAG = "AquaFbNav";
    private static final String MAIN_ACTIVITY = "com.facebook.katana.activity.FbMainTabActivity";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private FacebookLiquidGlassNavBar() { }

    /**
     * Hooked at the entry of Facebook's native bottom-tab-bar gate ({@code LX/01xk;->A05(FbUserSession)Z}).
     * Returning true enables Facebook's official built-in bottom navigation tab bar layout.
     */
    public static boolean isBottomTabBarEnabled() {
        return FacebookPrefs.bool(
            FacebookPrefs.BOTTOM_NAV_BAR,
            FacebookPrefs.DEFAULT_BOTTOM_NAV_BAR
        );
    }

    /** Live enabled check used by {@link GlassBar} on every frame / settings toggle. */
    public static boolean isGlassEnabled(Activity activity) {
        if (!FacebookSettings.liquidGlassNavRegistered()) return false;
        if (!isBottomTabBarEnabled()) return false;
        return FacebookPrefs.bool(
            activity,
            FacebookPrefs.LIQUID_GLASS_NAV,
            FacebookPrefs.DEFAULT_LIQUID_GLASS_NAV
        );
    }

    /** Live auto-hide on scroll check used by {@link GlassBar}. */
    public static boolean isHideOnScrollEnabled(Activity activity) {
        return FacebookPrefs.bool(
            activity,
            FacebookPrefs.HIDE_TAB_BAR_ON_SCROLL,
            FacebookPrefs.DEFAULT_HIDE_TAB_BAR_ON_SCROLL
        );
    }

    /** Live surface style check used by {@link GlassBar}: true = Classic Facebook pill, false = Liquid Glass. */
    public static boolean isCleanSurface(Activity activity) {
        return FacebookPrefs.getInt(
            activity,
            FacebookPrefs.LIQUID_GLASS_STYLE,
            FacebookPrefs.DEFAULT_LIQUID_GLASS_STYLE
        ) == FacebookPrefs.GLASS_STYLE_CLASSIC;
    }

    /** Called live when the user switches floating tab bar style in Aqua Settings. */
    public static void setGlassStyle(Activity activity, int style) {
        FacebookPrefs.setInt(activity, FacebookPrefs.LIQUID_GLASS_STYLE, style);
        GlassBar.refreshAll();
    }

    /** Returns the configured Liquid Glass transparency percent in [0, 100]. */
    public static int glassTransparencyPercent(Activity activity) {
        int val = FacebookPrefs.getInt(
            activity,
            FacebookPrefs.LIQUID_GLASS_TRANSPARENCY,
            FacebookPrefs.DEFAULT_LIQUID_GLASS_TRANSPARENCY
        );
        return Math.max(0, Math.min(100, val));
    }

    /** Maps transparency percent (0..100) to shader tint (1.0 = most frosted, 0.0 = clearest). */
    public static float glassTint(Activity activity) {
        return (100 - glassTransparencyPercent(activity)) / 100f;
    }

    /** Called live when the user adjusts the Liquid Glass transparency slider in Aqua Settings. */
    public static void setGlassTransparency(Activity activity, int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        FacebookPrefs.setInt(activity, FacebookPrefs.LIQUID_GLASS_TRANSPARENCY, clamped);
        GlassBar.refreshAll();
    }

    /** Returns the configured FloatingView width scale percent in [75, 120]. */
    public static int glassWidthPercent(Activity activity) {
        int val = FacebookPrefs.getInt(
            activity,
            FacebookPrefs.LIQUID_GLASS_WIDTH_PCT,
            FacebookPrefs.DEFAULT_LIQUID_GLASS_WIDTH_PCT
        );
        return Math.max(75, Math.min(120, val));
    }

    /** Returns the FloatingView width scale factor (0.75..1.20). */
    public static float glassWidthScale(Activity activity) {
        return glassWidthPercent(activity) / 100f;
    }

    /** Called live when the user adjusts the FloatingView width slider in Aqua Settings. */
    public static void setGlassWidthPercent(Activity activity, int percent) {
        int clamped = Math.max(75, Math.min(120, percent));
        FacebookPrefs.setInt(activity, FacebookPrefs.LIQUID_GLASS_WIDTH_PCT, clamped);
        GlassBar.refreshAll();
    }

    /** Returns the configured FloatingView height in dp in [42, 68]. */
    public static int glassHeightDp(Activity activity) {
        int val = FacebookPrefs.getInt(
            activity,
            FacebookPrefs.LIQUID_GLASS_HEIGHT_DP,
            FacebookPrefs.DEFAULT_LIQUID_GLASS_HEIGHT_DP
        );
        return Math.max(42, Math.min(68, val));
    }

    /** Returns the FloatingView height in dp as float. */
    public static float glassHeightDpFloat(Activity activity) {
        return (float) glassHeightDp(activity);
    }

    /** Called live when the user adjusts the FloatingView height slider in Aqua Settings. */
    public static void setGlassHeightDp(Activity activity, int heightDp) {
        int clamped = Math.max(42, Math.min(68, heightDp));
        FacebookPrefs.setInt(activity, FacebookPrefs.LIQUID_GLASS_HEIGHT_DP, clamped);
        GlassBar.refreshAll();
    }

    /** Called live when the user toggles Bottom Navigation Bar in Aqua Settings. */
    public static void toggleBottomTabBar(Activity activity, boolean enabled) {
        FacebookPrefs.setBool(activity, FacebookPrefs.BOTTOM_NAV_BAR, enabled);
        GlassBar.refreshAll();
        boolean vi = FacebookEnv.isVietnamese(activity);
        recreateMainTabOrToast(
            activity,
            vi
                ? (enabled ? "Đã chuyển thanh điều hướng xuống dưới" : "Đã chuyển thanh điều hướng lên trên")
                : (enabled ? "Moved navigation bar to bottom" : "Moved navigation bar to top"),
            vi ? "Mở lại Facebook để áp dụng vị trí thanh điều hướng"
                : "Reopen Facebook to apply navigation bar position"
        );
    }

    /** Called live when the user toggles Hide Tab Bar On Scroll in Aqua Settings. */
    public static void toggleHideOnScroll(Activity activity, boolean enabled) {
        FacebookPrefs.setBool(activity, FacebookPrefs.HIDE_TAB_BAR_ON_SCROLL, enabled);
        GlassBar.refreshAll();
        Activity mainTab = FacebookEnv.mainTabActivity();
        if (mainTab != null && !mainTab.isFinishing() && !mainTab.isDestroyed()) {
            MAIN.postDelayed(() -> {
                try {
                    if (!mainTab.isFinishing() && !mainTab.isDestroyed()) {
                        mainTab.recreate();
                    }
                } catch (Throwable failure) {
                    Log.w(TAG, "Unable to recreate FbMainTabActivity", failure);
                }
            }, 180L);
        }
    }

    private static void recreateMainTabOrToast(Activity activity, String liveMsg, String reopenMsg) {
        Activity mainTab = FacebookEnv.mainTabActivity();
        if (mainTab != null && !mainTab.isFinishing() && !mainTab.isDestroyed()) {
            Toast.makeText(activity, liveMsg, Toast.LENGTH_SHORT).show();
            MAIN.postDelayed(() -> {
                try {
                    if (!mainTab.isFinishing() && !mainTab.isDestroyed()) {
                        mainTab.recreate();
                    }
                } catch (Throwable failure) {
                    Log.w(TAG, "Unable to recreate FbMainTabActivity", failure);
                }
            }, 180L);
        } else {
            Toast.makeText(activity, reopenMsg, Toast.LENGTH_SHORT).show();
        }
    }

    /** Hooked in FbMainTabActivity / FbFragmentActivity onCreate(Bundle). */
    public static void onMainActivityCreate(Activity activity) {
        if (activity == null) return;
        GlassBar.attach(
            activity,
            MAIN_ACTIVITY,
            ViewTabs.FACEBOOK,
            FacebookLiquidGlassNavBar::isGlassEnabled,
            FacebookLiquidGlassNavBar::isHideOnScrollEnabled,
            true,
            false,
            FacebookLiquidGlassNavBar::isCleanSurface,
            FacebookLiquidGlassNavBar::glassTint,
            FacebookLiquidGlassNavBar::glassWidthScale,
            FacebookLiquidGlassNavBar::glassHeightDpFloat
        );
    }

    /** Hooked in FbFragmentActivity.onResume() for FbMainTabActivity as an idempotent backup. */
    public static void onActivityResume(Activity activity) {
        if (activity == null || !FacebookSettings.liquidGlassNavRegistered()) return;
        GlassBar.attach(
            activity,
            MAIN_ACTIVITY,
            ViewTabs.FACEBOOK,
            FacebookLiquidGlassNavBar::isGlassEnabled,
            FacebookLiquidGlassNavBar::isHideOnScrollEnabled,
            true,
            true,
            FacebookLiquidGlassNavBar::isCleanSurface,
            FacebookLiquidGlassNavBar::glassTint,
            FacebookLiquidGlassNavBar::glassWidthScale,
            FacebookLiquidGlassNavBar::glassHeightDpFloat
        );
    }

    /** Called live when the user toggles Liquid Glass in Aqua Settings. */
    public static void refresh(Activity activity) {
        GlassBar.refreshAll();
    }
}
