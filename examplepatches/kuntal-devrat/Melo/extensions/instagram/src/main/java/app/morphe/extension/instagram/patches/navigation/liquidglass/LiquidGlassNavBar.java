/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.reflect.Field;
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
    private static Field cdsDialogField;
    private static boolean cdsDialogLookedUp;
    private static Field fragmentViewField;
    private static boolean fragmentViewLookedUp;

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
        try {
            return app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.solidChosen();
        } catch (Throwable ignored) {
            return SharedPref.getBooleanPref(Settings.GLASS_SOLID);
        }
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

    static boolean glassShareMenu() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_SHARE_MENU);
    }

    static boolean glassComments() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_COMMENTS);
    }

    static boolean glassOtherSheets() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_OTHER_SHEETS);
    }

    public static boolean glassModalSheets() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_MODAL_SHEETS);
    }

    static boolean glassExploreSearch() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_EXPLORE_SEARCH);
    }

    static boolean glassExtraHeaders() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_EXTRA_HEADERS);
    }

    static boolean glassDmThread() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_DM_THREAD);
    }

    static boolean glassStoryBar() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_STORY_BAR);
    }

    static boolean glassFeedPills() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_FEED_PILLS);
    }

    static boolean glassAmbientLight() {
        return effectsActive() && SharedPref.getBooleanPref(Settings.GLASS_AMBIENT_LIGHT);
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

    public static void onMainActivityReady(Activity activity) {
        if (activity == null) return;
        try {
            // Core bar, lens, headers, and Reels are owned by unmodified southstar21
            // LiquidGlassNavBarPatch. Melo's ShareSheetGlass owns Share, Comments (with
            // ambient light & deep blur), 3-line/Story/generic menus, and modal/CDS sheets,
            // and OverlayGlassController owns DM threads, Story bar, secondary headers & feed pills.
            ShareSheetGlass.watch(activity);
            if (effectsActive()) {
                OverlayGlassController.watch(activity);
                OverlayGlassController.rescanSoon(activity);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch Melo extra glass overlays", t);
        }
    }

    public static void onSecondaryActivityReady(Activity activity) {
        if (activity == null) return;
        try {
            ShareSheetGlass.watch(activity);
            if (!effectsActive()) return;
            OverlayGlassController.watch(activity);
            OverlayGlassController.rescanSoon(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch Melo extra overlays on modal activity", t);
        }
    }

    /**
     * Hooks {@code IgCdsBottomSheetFragment.onStart()} so FoaCdsContainer sheets hosted in a
     * separate Dialog window (such as Account Switcher) get Liquid Glass blurring the activity behind them.
     */
    public static void onCdsBottomSheetStart(Object fragment, Activity fallbackActivity) {
        if (fragment == null || !effectsActive() || !glassOtherSheets()) return;
        try {
            Dialog dialog = extractCdsDialog(fragment);
            if (dialog == null || dialog.getWindow() == null) return;
            View sheetView = extractFragmentView(fragment);
            if (sheetView == null) {
                sheetView = dialog.findViewById(android.R.id.content);
            }
            if (sheetView == null) return;
            Activity host = unwrapActivity(dialog.getContext());
            if (host == null) host = fallbackActivity;
            if (host == null) return;
            if (!"com.instagram.mainactivity.InstagramMainActivity".equals(host.getClass().getName())
                    && !glassModalSheets()) {
                return;
            }
            ShareSheetGlass.watchDialog(host, dialog, sheetView);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch CDS bottom sheet dialog", t);
        }
    }

    private static Dialog extractCdsDialog(Object fragment) {
        try {
            if (!cdsDialogLookedUp) {
                cdsDialogLookedUp = true;
                for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (Dialog.class.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            cdsDialogField = f;
                            break;
                        }
                    }
                    if (cdsDialogField != null) break;
                }
            }
            if (cdsDialogField == null) return null;
            Object val = cdsDialogField.get(fragment);
            return val instanceof Dialog ? (Dialog) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static View extractFragmentView(Object fragment) {
        try {
            if (!fragmentViewLookedUp) {
                fragmentViewLookedUp = true;
                for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    try {
                        Field f = c.getDeclaredField("mView");
                        if (View.class.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            fragmentViewField = f;
                            break;
                        }
                    } catch (NoSuchFieldException ignored) {
                    }
                }
            }
            if (fragmentViewField == null) return null;
            Object val = fragmentViewField.get(fragment);
            return val instanceof View ? (View) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Activity unwrapActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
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
