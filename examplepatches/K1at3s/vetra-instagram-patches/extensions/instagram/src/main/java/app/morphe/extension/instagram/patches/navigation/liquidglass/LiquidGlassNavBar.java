/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.app.Activity;
import android.content.res.Resources;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.WeakHashMap;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;

/**
 * Coordinates installation and runtime configuration of the Liquid Glass engine on
 * {@code InstagramMainActivity}.
 */
public final class LiquidGlassNavBar {
    public static final String TAG = "MeloLiquidGlass";

    private static final WeakHashMap<View, LiquidGlassController> installed = new WeakHashMap<>();

    private LiquidGlassNavBar() {
    }

    public static boolean barActive() {
        return SettingsStatus.glassNavigationBar && SharedPref.getBooleanPref(Settings.GLASS_NAVIGATION_BAR);
    }

    public static boolean effectsActive() {
        return barActive() && SharedPref.getBooleanPref(Settings.GLASS_EFFECTS);
    }

    static boolean extendContent() {
        return SharedPref.getBooleanPref(Settings.GLASS_EXTEND_CONTENT);
    }

    static boolean blurVideos() {
        return SharedPref.getBooleanPref(Settings.GLASS_BLUR_VIDEOS);
    }

    static boolean bottomBlur() {
        return SharedPref.getBooleanPref(Settings.GLASS_BOTTOM_BLUR);
    }

    static boolean solid() {
        return SharedPref.getBooleanPref(Settings.GLASS_SOLID);
    }

    static boolean solidReels() {
        return extendContent() && SharedPref.getBooleanPref(Settings.GLASS_SOLID_REELS);
    }

    static boolean headerBlur() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_HEADER_BLUR);
    }

    static boolean glassHeaderButtons() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_HEADER_BUTTONS);
    }

    static boolean whiteHeaderTitle() {
        return SharedPref.getBooleanPref(Settings.GLASS_WHITE_HEADER_TITLE);
    }

    static boolean reelsFullScreen() {
        return SharedPref.getBooleanPref(Settings.GLASS_REELS_FULL_SCREEN);
    }

    static boolean reelsClearGlass() {
        return SharedPref.getBooleanPref(Settings.GLASS_REELS_CLEAR_GLASS);
    }

    public static boolean iosAnimations() {
        return barActive() && SharedPref.getBooleanPref(Settings.GLASS_IOS_ANIMATIONS);
    }

    // Share sheet and comments stay stock Android: no glass on those surfaces.
    static boolean glassShareMenu() {
        return false;
    }

    static boolean glassComments() {
        return false;
    }

    static boolean dmGlass() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_DM_SCREEN);
    }

    /**
     * Called by the video player hook: returning false selects TextureView instead of SurfaceView
     * so live video pixels pass through the view hierarchy and can be blurred by glass.
     */
    public static boolean useSurfaceView(boolean original) {
        try {
            if (original && barActive() && blurVideos() && !solid()) return false;
        } catch (Throwable t) {
            Log.e(TAG, "SurfaceView check failed", t);
        }
        return original;
    }

    public static void onAnyActivityResumed(Activity activity) {
        if (activity == null) return;
        String name = activity.getClass().getName();
        if (name.startsWith("app.morphe.")) return;
        try {
            if (effectsActive()) {
                DirectThreadGlass.watch(activity);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch for DM glass", t);
        }
    }

    public static void onMainActivityReady(Activity activity) {
        if (activity == null) return;
        try {
            if (effectsActive()) {
                ShareSheetGlass.watch(activity);
                DirectThreadGlass.watch(activity);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch for share/comments sheets", t);
        }
        if (!barActive()) return;
        installTabBar(activity);
    }

    /**
     * Installs on {@code tab_bar} before Instagram draws its first frame so the stock bar never
     * flashes at startup.
     */
    public static void installBeforeFirstDraw(Activity activity) {
        if (activity == null || !barActive()) return;
        int barId = findId(activity, "tab_bar");
        if (barId == 0) return;
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        decor.getViewTreeObserver().removeOnPreDrawListener(this);
                        return true;
                    }
                    View bar = activity.findViewById(barId);
                    if (bar == null) return true;
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    if (installed.containsKey(bar)) return true;
                    return !installTabBar(activity);
                } catch (Throwable t) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    Log.e(TAG, "Early tab bar install failed", t);
                    return true;
                }
            }
        });
    }

    private static boolean installTabBar(Activity activity) {
        try {
            View bar = findView(activity, "tab_bar");
            if (!(bar instanceof ViewGroup) || installed.containsKey(bar)) return false;
            if (!(bar.getParent() instanceof ViewGroup)) return false;

            LiquidGlassController controller = new LiquidGlassController(
                    (ViewGroup) bar,
                    findView(activity, "tab_bar_shadow"),
                    extendContent()
            );
            controller.install();
            installed.put(bar, controller);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to install liquid glass tab bar", t);
            return false;
        }
    }

    private static View findView(Activity activity, String name) {
        int id = findId(activity, name);
        return id == 0 ? null : activity.findViewById(id);
    }

    private static int findId(Activity activity, String name) {
        return findId((android.content.Context) activity, name);
    }

    static int findId(android.content.Context context, String name) {
        if (context == null) return 0;
        Resources res = context.getResources();
        int id = res.getIdentifier(name, "id", context.getPackageName());
        if (id == 0) id = res.getIdentifier(name, "id", "com.instagram.android");
        return id;
    }
}
