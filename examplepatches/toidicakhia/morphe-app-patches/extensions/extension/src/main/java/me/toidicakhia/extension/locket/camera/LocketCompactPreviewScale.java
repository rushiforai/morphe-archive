package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import java.lang.ref.WeakReference;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiDensity;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/**
 * Shrinks every dp-sized control (dock pill, Friends pill, avatars,
 * shutter touch targets) on short cover displays by lowering the
 * activity resource density to 80%. The px/aspect-driven preview
 * keeps its size and stays full-bleed; only dp-based elements shrink.
 * Tall screens are left untouched. When folding or unfolding does not
 * already restart the activity, {@link #refresh} does.
 */
public final class LocketCompactPreviewScale {
    static final float MAX_COMPACT_COVER_LONG_EDGE_DP = 560.0f;
    private static final float DENSITY_FACTOR = 0.8f;
    private static boolean densityApplied;
    private static boolean callbacksRegistered;
    private static volatile boolean coverLayout;
    private static volatile boolean compactCoverDisplayEligible;
    private static volatile float historyViewportHeightDp;
    private static volatile Function0<?> returnToCameraAction;
    private static volatile Object cachedKotlinUnit;
    private static volatile WeakReference<Activity> activityRef = new WeakReference<>(null);

    /**
     * Resolves Kotlin's Unit singleton reflectively so the extension does not
     * hardcode `Lkotlin/Unit;->INSTANCE` (which R8 minifies to `a` in release APKs).
     */
    private static Object resolveKotlinUnit() {
        Object unit = cachedKotlinUnit;
        if (unit != null) {
            return unit;
        }
        try {
            for (ReflectField field : Reflect.declaredFields(Unit.class)) {
                if (field.isStatic() && field.getType() == Unit.class) {
                    unit = field.get(null);
                    cachedKotlinUnit = unit;
                    return unit;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final class ReturnToCameraHolder {
        static final Function0<Object> DISPATCHER = new Function0<Object>() {
            @Override
            public Object invoke() {
                Function0<?> action = returnToCameraAction;
                if (action != null) {
                    try {
                        return action.invoke();
                    } catch (Throwable t) {
                        LocketLogger.w("LocketExtra", "Failed to invoke return-to-camera action", t);
                    }
                }
                return resolveKotlinUnit();
            }
        };
    }

    private static final float COVER_HISTORY_REPLY_BOTTOM_DP = 76.0f;
    private static final float COVER_HISTORY_CARD_BOTTOM_DP = 136.0f;
    private static final float COVER_HISTORY_BYLINE_RESERVE_DP = 48.0f;
    private static final float COVER_HISTORY_MIN_CARD_DP = 120.0f;

    private LocketCompactPreviewScale() {}

    /**
     * Captures the stock floating dock's Home/Camera callback (`oq7.c` arg 2)
     * so the Z Flip cover History bar's Move-to-top button can jump back to
     * the top (Camera) while the floating dock itself is collapsed.
     */
    public static void captureReturnToCamera(Object action) {
        if (action instanceof Function0<?>) {
            returnToCameraAction = (Function0<?>) action;
        }
    }

    /**
     * Stable Function0 dispatcher for the Z Flip cover Move-to-top button.
     */
    public static Function0<?> getReturnToCameraAction() {
        return ReturnToCameraHolder.DISPATCHER;
    }

    /**
     * Records the current History viewer BoxWithConstraints height (in dp)
     * so {@link #clampHistoryCardSize} can size the square photo card to fit
     * above the byline and reply bar on short cover screens.
     */
    public static void setHistoryViewportHeight(float maxHeightDp) {
        historyViewportHeightDp = maxHeightDp;
    }

    /**
     * Clamps the History photo card side length on cover screens so the 1:1
     * square photo and the sender byline below it fit inside the vertical
     * budget instead of squishing the photo and crushing the byline to 0px.
     */
    public static float clampHistoryCardSize(float cardSizeDp, float statusBarDp, float headerDp, float navBarDp) {
        if (!coverLayout) {
            return cardSizeDp;
        }
        float maxHeightDp = historyViewportHeightDp;
        if (maxHeightDp <= 0.0f) {
            return cardSizeDp;
        }
        float available = maxHeightDp
                - statusBarDp
                - headerDp
                - navBarDp
                - COVER_HISTORY_CARD_BOTTOM_DP
                - COVER_HISTORY_BYLINE_RESERVE_DP;
        if (available < COVER_HISTORY_MIN_CARD_DP) {
            available = COVER_HISTORY_MIN_CARD_DP;
        }
        return Math.min(cardSizeDp, available);
    }

    /**
     * Bottom reserve above navBar for the History card column (158dp stock).
     */
    public static float historyCardBottomOffset(float stockDp) {
        return coverLayout ? COVER_HISTORY_CARD_BOTTOM_DP : stockDp;
    }

    /**
     * Bottom offset above navBar for the History reply/activity bar (102dp stock).
     */
    public static float historyReplyBottomOffset(float stockDp) {
        return coverLayout ? COVER_HISTORY_REPLY_BOTTOM_DP : stockDp;
    }

    /**
     * Returns whether the given viewport belongs to a physically compact
     * cover screen (e.g. Z Flip / Razr+ outer display) rather than a regular
     * phone rotated to landscape.
     */
    static boolean isCompactCoverViewport(int widthPx, int heightPx, int systemDensityDpi) {
        if (widthPx <= 0 || heightPx <= 0 || systemDensityDpi <= 0) {
            return false;
        }
        float aspect = heightPx / (float) widthPx;
        float longEdgeDp = Math.max(widthPx, heightPx) * 160.0f / systemDensityDpi;
        return aspect < 1.8f && longEdgeDp <= MAX_COMPACT_COVER_LONG_EDGE_DP;
    }

    /**
     * Returns whether the 80% compact density scaling should be applied for
     * the given viewport metrics.
     */
    static boolean shouldApplyCompactDensity(int widthPx, int heightPx, int systemDensityDpi) {
        return isCompactCoverViewport(widthPx, heightPx, systemDensityDpi) && (heightPx / (float) widthPx) < 1.5f;
    }

    /**
     * Called from the camera layout calculation with the stock
     * short-screen flag (maxHeight/maxWidth below 1.8). The shutter
     * row reads it back to stack its buttons vertically on cover
     * screens instead of laying them out in a row. Gated by physical
     * cover-screen eligibility so landscape rotation on regular phones
     * cannot activate cover layout. The flag is also refreshed from the
     * window metrics in {@link #applyDensity}.
     */
    public static void setCoverLayout(boolean cover) {
        boolean next = cover && compactCoverDisplayEligible;
        if (coverLayout != next) {
            coverLayout = next;
            LocketCoverRail.onCoverLayoutChanged(activityRef.get());
        }
    }

    static void setCompactCoverDisplayEligibleForTest(boolean eligible) {
        compactCoverDisplayEligible = eligible;
    }

    static void resetForTest() {
        densityApplied = false;
        callbacksRegistered = false;
        coverLayout = false;
        compactCoverDisplayEligible = false;
        historyViewportHeightDp = 0.0f;
        returnToCameraAction = null;
        cachedKotlinUnit = null;
        activityRef = new WeakReference<>(null);
    }

    /**
     * Whether the camera screen last composed on a short cover viewport.
     */
    public static boolean isCoverLayout() {
        return coverLayout;
    }

    public static void apply(Activity activity) {
        if (activity == null
                || activity.isFinishing()
                || activity.isDestroyed()
                || !LocketSettings.COMPACT_PREVIEW.isApplied()) {
            return;
        }
        if (activityRef.get() != activity) {
            activityRef = new WeakReference<>(activity);
            densityApplied = false;
            watchWindowSize(activity);
        }
        applyDensity(activity);
        if (!callbacksRegistered) {
            Application application = activity.getApplication();
            if (application == null) {
                return;
            }
            callbacksRegistered = true;
            application.registerComponentCallbacks(new ComponentCallbacks2() {
                @Override
                public void onConfigurationChanged(Configuration newConfig) {
                    Activity current = activityRef.get();
                    if (current != null) {
                        refresh(current);
                    }
                }

                @Override
                public void onLowMemory() {}

                @Override
                public void onTrimMemory(int level) {}
            });
        }
    }

    /**
     * The application callback can run before the activity has its new size, so check again once
     * the window is laid out.
     */
    private static void watchWindowSize(Activity activity) {
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // recreate() keeps the old window, which loses Locket's edge-to-edge layout.
            decor.post(() -> window.setDecorFitsSystemWindows(false));
        }
        decor.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            boolean resized = right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop;
            Activity current = activityRef.get();
            if (resized && oldRight > oldLeft && current != null) {
                view.post(() -> refresh(current));
            }
        });
    }

    /**
     * Reapplies the density after a resize. Locket's composed screen does not follow the cover
     * flag, so moving between the cover and main screen rebuilds the activity.
     */
    private static void refresh(Activity activity) {
        if (activityRef.get() != activity || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int systemDensityDpi = Resources.getSystem().getDisplayMetrics().densityDpi;
        if (metrics.widthPixels > 0 && metrics.heightPixels > 0 && systemDensityDpi > 0
                && isCompactCoverViewport(metrics.widthPixels, metrics.heightPixels, systemDensityDpi) != coverLayout) {
            // Ignore further callbacks until the new activity calls apply().
            activityRef = new WeakReference<>(null);
            activity.recreate();
            return;
        }
        applyDensity(activity);
    }

    private static void applyDensity(Activity activity) {
        Resources resources = activity.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        int widthPx = metrics.widthPixels;
        int heightPx = metrics.heightPixels;
        if (widthPx <= 0 || heightPx <= 0) {
            return;
        }
        // Always derive from the system density so repeated calls (for
        // example after a fold) cannot compound the scaling.
        int systemDensityDpi = Resources.getSystem().getDisplayMetrics().densityDpi;
        if (systemDensityDpi <= 0) {
            return;
        }
        boolean compactEligible = isCompactCoverViewport(widthPx, heightPx, systemDensityDpi);
        compactCoverDisplayEligible = compactEligible;
        // Mirror the stock camera short-screen criterion on compact cover
        // displays so the shutter row stacks vertically without tripping on
        // regular phones rotated to landscape.
        boolean prevCoverLayout = coverLayout;
        coverLayout = compactEligible;
        if (prevCoverLayout != coverLayout) {
            LocketCoverRail.onCoverLayoutChanged(activity);
        }
        // An explicit activity DPI takes precedence over automatic cover scaling.
        if (LocketUiDensity.hasActivityOverride(activity)) {
            return;
        }
        if (LocketSettings.isPaused() || !shouldApplyCompactDensity(widthPx, heightPx, systemDensityDpi)) {
            if (densityApplied) {
                Configuration configuration = new Configuration(resources.getConfiguration());
                configuration.densityDpi = systemDensityDpi;
                resources.updateConfiguration(configuration, metrics);
                densityApplied = false;
            }
            return;
        }
        int newDensityDpi = Math.round(systemDensityDpi * DENSITY_FACTOR);
        if (resources.getConfiguration().densityDpi == newDensityDpi) {
            densityApplied = true;
            return;
        }
        Configuration configuration = new Configuration(resources.getConfiguration());
        configuration.densityDpi = newDensityDpi;
        resources.updateConfiguration(configuration, metrics);
        densityApplied = true;
    }
}
