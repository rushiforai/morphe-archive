// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderWindowController.java
// Java / Android API 26+ / Unified Window surfaces (AMOLED, Dimmer, 120Hz, Keep Awake, Floating X0R Pill,
// Double-Back Exit (fragment-safe root guard), Legal Settings row, Banner hiding, Symlink-safe Cache Cleaner)

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class TinderWindowController {

    private static final String DIMMER_TAG = "zaxor_tinder_dimmer_overlay";
    private static final String PILL_TAG = "zaxor_tinder_floating_pill";
    private static final String LEGAL_ROW_TAG = "zaxor_tinder_legal_row";
    private static final String MAIN_ACTIVITY_NAME = "com.tinder.main.internal.MainActivity";
    private static final String AUTH_START_ACTIVITY_NAME = "com.tinder.feature.auth.internal.activity.AuthStartActivity";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Window> OWNED_KEEP_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_HIGH_REFRESH = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, AmoledOrigin> OWNED_AMOLED = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> OWNED_ORIENTATION = new WeakHashMap<>();

    private static volatile long lastBackPressMs;

    private static final class AmoledOrigin {
        final int statusBarColor;
        final int navBarColor;
        final Drawable decorBg;

        AmoledOrigin(int statusBarColor, int navBarColor, Drawable decorBg) {
            this.statusBarColor = statusBarColor;
            this.navBarColor = navBarColor;
            this.decorBg = decorBg;
        }
    }

    private TinderWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        TinderAppLock.applyRecentsShield(activity);
        applyKeepScreenOn(activity);
        applyOrientationLock(activity);
        applyHighRefreshRate(activity);
        applyAmoledSurface(activity);
        applyNightDimmer(activity);
        syncFloatingPill(activity);
    }

    public static void applyOrientationLock(Activity activity) {
        if (activity == null || activity instanceof TinderSettingsActivity) return;
        try {
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.ORIENTATION_LOCK)) {
                Integer orig;
                synchronized (OWNED_ORIENTATION) {
                    orig = OWNED_ORIENTATION.remove(activity);
                }
                if (orig != null && activity.getRequestedOrientation() != orig) {
                    activity.setRequestedOrientation(orig);
                }
                return;
            }
            int mode = TinderSettings.getOrientationMode();
            int targetOrient;
            if (mode == TinderSettings.ORIENT_SENSOR_PORTRAIT) {
                targetOrient = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT;
            } else if (mode == TinderSettings.ORIENT_FULL_SENSOR) {
                targetOrient = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
            } else {
                targetOrient = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            }
            synchronized (OWNED_ORIENTATION) {
                if (!OWNED_ORIENTATION.containsKey(activity)) {
                    OWNED_ORIENTATION.put(activity, activity.getRequestedOrientation());
                }
            }
            if (activity.getRequestedOrientation() != targetOrient) {
                activity.setRequestedOrientation(targetOrient);
                TinderHooks.recordHit(TinderPatchFeature.ORIENTATION_LOCK.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyKeepScreenOn(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean wantOn = TinderSettings.isFeatureActive(TinderPatchFeature.KEEP_SCREEN_ON);
        try {
            if (wantOn) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    synchronized (OWNED_KEEP_ON) {
                        OWNED_KEEP_ON.add(w);
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            } else {
                boolean owned;
                synchronized (OWNED_KEEP_ON) {
                    owned = OWNED_KEEP_ON.remove(w);
                }
                if (owned) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyHighRefreshRate(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.HIGH_REFRESH_RATE)) {
                boolean owned;
                synchronized (OWNED_HIGH_REFRESH) {
                    owned = OWNED_HIGH_REFRESH.remove(w);
                }
                if (owned) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    if (lp != null && (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f)) {
                        lp.preferredDisplayModeId = 0;
                        lp.preferredRefreshRate = 0f;
                        w.setAttributes(lp);
                    }
                }
                return;
            }
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode[] modes = display.getSupportedModes();
            if (modes == null || modes.length == 0) return;
            Display.Mode current = display.getMode();
            Display.Mode best = current;
            for (Display.Mode m : modes) {
                if (m.getPhysicalWidth() == current.getPhysicalWidth()
                        && m.getPhysicalHeight() == current.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && lp.preferredDisplayModeId != best.getModeId()) {
                synchronized (OWNED_HIGH_REFRESH) {
                    OWNED_HIGH_REFRESH.add(w);
                }
                lp.preferredDisplayModeId = best.getModeId();
                lp.preferredRefreshRate = best.getRefreshRate();
                w.setAttributes(lp);
                TinderHooks.recordHit(TinderPatchFeature.HIGH_REFRESH_RATE.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyAmoledSurface(Activity activity) {
        if (activity instanceof TinderSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!TinderSettings.isFeatureActive(TinderPatchFeature.AMOLED_THEME)) {
                AmoledOrigin orig;
                synchronized (OWNED_AMOLED) {
                    orig = OWNED_AMOLED.remove(w);
                }
                if (orig != null) {
                    w.setStatusBarColor(orig.statusBarColor);
                    w.setNavigationBarColor(orig.navBarColor);
                    View decor = w.getDecorView();
                    if (decor != null) {
                        decor.setBackground(orig.decorBg);
                    }
                }
                return;
            }
            int uiMode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (uiMode != Configuration.UI_MODE_NIGHT_YES) return;
            View decor = w.getDecorView();
            synchronized (OWNED_AMOLED) {
                if (!OWNED_AMOLED.containsKey(w)) {
                    OWNED_AMOLED.put(w, new AmoledOrigin(
                            w.getStatusBarColor(),
                            w.getNavigationBarColor(),
                            decor != null ? decor.getBackground() : null));
                }
            }
            w.setStatusBarColor(Color.BLACK);
            w.setNavigationBarColor(Color.BLACK);
            if (decor != null) {
                decor.setBackgroundColor(Color.BLACK);
            }
            TinderHooks.recordHit(TinderPatchFeature.AMOLED_THEME.featureId);
        } catch (Throwable ignored) {
        }
    }

    public static void applyNightDimmer(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;
        applyNightDimmerToDecor(activity, decor);
    }

    public static void applyNightDimmerToDialog(Context ctx, android.app.Dialog dialog) {
        if (ctx == null || dialog == null || dialog.getWindow() == null) return;
        ViewGroup decor = (ViewGroup) dialog.getWindow().getDecorView();
        if (decor != null) {
            applyNightDimmerToDecor(ctx, decor);
        }
    }

    private static void applyNightDimmerToDecor(Context ctx, ViewGroup decor) {
        try {
            boolean enabled = TinderSettings.isFeatureActive(TinderPatchFeature.SCREEN_COMFORT_DIMMER);
            int level = enabled ? TinderSettings.getDimmerLevel() : 0;
            View existing = decor.findViewWithTag(DIMMER_TAG);
            if (level <= 0) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            int alpha = Math.round((level / 100f) * 255f);
            boolean warm = TinderSettings.isDimmerWarm();
            int scrimColor = warm
                    ? Color.argb(alpha, 34, 18, 4)
                    : Color.argb(alpha, 0, 0, 0);
            if (existing == null) {
                View overlay = new View(ctx);
                overlay.setTag(DIMMER_TAG);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                overlay.setElevation(dp(ctx, 64));
                overlay.setBackgroundColor(scrimColor);
                decor.addView(overlay, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                existing.setBackgroundColor(scrimColor);
                existing.bringToFront();
            }
            TinderHooks.recordHit(TinderPatchFeature.SCREEN_COMFORT_DIMMER.featureId);
        } catch (Throwable ignored) {
        }
    }

    // ---- Draggable Obsidian-Flame Floating X0R Quick-Access Pill (In-Window, Zero Overlay Permission) ----

    public static void syncFloatingPill(Activity activity) {
        if (activity == null) return;
        String clsName = activity.getClass().getName();
        if (!MAIN_ACTIVITY_NAME.equals(clsName) && !AUTH_START_ACTIVITY_NAME.equals(clsName)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;

        View existing = decor.findViewWithTag(PILL_TAG);
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.FLOATING_SETTINGS_PILL)) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            float sx = TinderSettings.getPillX(Float.NaN);
            float sy = TinderSettings.getPillY(Float.NaN);
            existing.setTranslationX(Float.isNaN(sx) ? 0f : sx);
            existing.setTranslationY(Float.isNaN(sy) ? 0f : sy);
            existing.bringToFront();
            return;
        }
        try {
            TextView pill = new TextView(activity);
            pill.setTag(PILL_TAG);
            pill.setText("X0R");
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setContentDescription("Tinder X0R");
            pill.setElevation(dp(activity, 24));
            int hPad = dp(activity, 11);
            int vPad = dp(activity, 6);
            pill.setPadding(hPad, vPad, hPad, vPad);

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor("#E6FE3C72"), Color.parseColor("#E6FF655B")});
            bg.setCornerRadius(dp(activity, 18));
            bg.setStroke(dp(activity, 1), Color.parseColor("#66FFD700"));
            pill.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(activity, 88);
            lp.rightMargin = dp(activity, 12);

            float savedX = TinderSettings.getPillX(Float.NaN);
            float savedY = TinderSettings.getPillY(Float.NaN);
            if (!Float.isNaN(savedX) && !Float.isNaN(savedY)) {
                pill.setTranslationX(savedX);
                pill.setTranslationY(savedY);
            }

            final float[] downRaw = new float[2];
            final float[] startTrans = new float[2];
            final boolean[] dragged = new boolean[1];
            final int slop = dp(activity, 8);

            pill.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRaw[0] = ev.getRawX();
                        downRaw[1] = ev.getRawY();
                        startTrans[0] = v.getTranslationX();
                        startTrans[1] = v.getTranslationY();
                        dragged[0] = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - downRaw[0];
                        float dy = ev.getRawY() - downRaw[1];
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) {
                            dragged[0] = true;
                        }
                        if (dragged[0]) {
                            float nextX = startTrans[0] + dx;
                            float nextY = startTrans[1] + dy;
                            int dw = decor.getWidth();
                            int dh = decor.getHeight();
                            if (dw > 0 && dh > 0) {
                                float minX = -(dw - v.getWidth() - dp(activity, 24));
                                float maxX = dp(activity, 8);
                                float minY = -dp(activity, 64);
                                float maxY = dh - v.getHeight() - dp(activity, 128);
                                nextX = Math.max(minX, Math.min(maxX, nextX));
                                nextY = Math.max(minY, Math.min(maxY, nextY));
                            }
                            v.setTranslationX(nextX);
                            v.setTranslationY(nextY);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragged[0]) {
                            TinderSettings.savePillPosition(v.getTranslationX(), v.getTranslationY());
                        } else {
                            TinderRuntime.openSettingsHub(activity);
                        }
                        return true;
                    default:
                        return false;
                }
            });

            decor.addView(pill, lp);
            TinderHooks.recordHit(TinderPatchFeature.FLOATING_SETTINGS_PILL.featureId);
        } catch (Throwable e) {
            TinderLogger.warn("Failed to attach Floating X0R pill", e);
        }
    }

    // ---- Double-Back Exit (Root Back-Stack Safe — Never Hijacks Child Fragments or Dispatchers!) ----

    public static boolean shouldInterceptMainBackPress(Activity activity) {
        if (activity == null || !TinderSettings.isFeatureActive(TinderPatchFeature.DOUBLE_BACK_EXIT)) {
            return false;
        }
        if (!isAtRootBackStack(activity)) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (now - lastBackPressMs <= 2000L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        TinderHooks.recordHit(TinderPatchFeature.DOUBLE_BACK_EXIT.featureId);
        Toast.makeText(activity,
                TinderI18n.t("Press Back again to exit Tinder", "Bấm Back lần nữa để thoát Tinder"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    /**
     * Ensures Double-Back to Exit only intercepts when MainActivity is genuinely at its root destination:
     * zero Fragment back-stack entries and no enabled AndroidX OnBackPressedDispatcher callbacks.
     */
    private static boolean isAtRootBackStack(Activity activity) {
        try {
            Method getFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = getFm.invoke(activity);
            if (fm != null) {
                Method getCount = fm.getClass().getMethod("getBackStackEntryCount");
                Object c = getCount.invoke(fm);
                if (c instanceof Integer && (Integer) c > 0) {
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method getDisp = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object disp = getDisp.invoke(activity);
            if (disp != null) {
                Method hasEnabled = disp.getClass().getMethod("hasEnabledCallbacks");
                Object en = hasEnabled.invoke(disp);
                if (en instanceof Boolean && (Boolean) en) {
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    // ---- Native Tinder UI Injection & Plan-Banner Hiding (Zero Hardcoded Hex Resource IDs!) ----

    /**
     * Injects a clean 'Tinder X0R' row into LegalSettingsFragment (res/layout/legal_settings_fragment).
     * Posts onto the view queue so index-0 injection runs cleanly after onViewCreated binds views.
     */
    public static void injectLegalSettingsRow(View fragmentRoot) {
        if (fragmentRoot == null) return;
        fragmentRoot.post(() -> injectLegalSettingsRowNow(fragmentRoot));
    }

    private static void injectLegalSettingsRowNow(View fragmentRoot) {
        if (fragmentRoot == null) return;
        Context ctx = fragmentRoot.getContext();
        if (ctx == null) return;
        try {
            if (fragmentRoot.findViewWithTag(LEGAL_ROW_TAG) != null) return;
            int containerId = ctx.getResources().getIdentifier("linearLayoutLegal", "id", ctx.getPackageName());
            View container = containerId != 0 ? fragmentRoot.findViewById(containerId) : fragmentRoot;
            if (!(container instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) container;

            LinearLayout row = new LinearLayout(ctx);
            row.setTag(LEGAL_ROW_TAG);
            row.setOrientation(LinearLayout.VERTICAL);
            int hPad = dp(ctx, 16);
            int vPad = dp(ctx, 14);
            row.setPadding(hPad, vPad, hPad, vPad);
            row.setClickable(true);
            row.setFocusable(true);

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(Color.parseColor("#1A1A22"));
            cardBg.setCornerRadius(dp(ctx, 12));
            cardBg.setStroke(dp(ctx, 1), Color.parseColor("#66FE3C72"));
            row.setBackground(cardBg);

            TextView title = new TextView(ctx);
            title.setText("Tinder X0R · " + TinderI18n.t("Control Hub", "Trung tâm điều khiển"));
            title.setTextColor(Color.parseColor("#FE3C72"));
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(title);

            TextView sub = new TextView(ctx);
            sub.setText(TinderI18n.t(
                    "Configure swipe tools, ad blockers, privacy & OLED display",
                    "Tùy chỉnh Rewind, chặn QC, bảo mật & giao diện OLED"));
            sub.setTextColor(Color.parseColor("#B0B0BC"));
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setPadding(0, dp(ctx, 3), 0, 0);
            row.addView(sub);

            row.setOnClickListener(v -> TinderRuntime.openSettingsHub(ctx));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
            parent.addView(row, 0, lp);
        } catch (Throwable e) {
            TinderLogger.warn("injectLegalSettingsRow failed", e);
        }
    }

    /**
     * Hides Gold/Platinum/Plus promo cards inside RevenueSettingsPurchaseView while keeping Super Likes & Boosts intact.
     */
    public static void hideSettingsTierCards(View revenueView) {
        if (revenueView == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        revenueView.post(() -> hideSettingsTierCardsNow(revenueView));
    }

    private static void hideSettingsTierCardsNow(View revenueView) {
        if (revenueView == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        Context ctx = revenueView.getContext();
        if (ctx == null) return;
        String pkg = ctx.getPackageName();
        String[] promoIds = {"get_tinder_gold", "get_tinder_platinum", "get_tinder_plus"};
        boolean anyHidden = false;
        for (String name : promoIds) {
            try {
                int id = ctx.getResources().getIdentifier(name, "id", pkg);
                if (id != 0) {
                    View card = revenueView.findViewById(id);
                    if (card != null && card.getVisibility() != View.GONE) {
                        card.setVisibility(View.GONE);
                        anyHidden = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (anyHidden) {
            TinderHooks.recordPlanBannerBlocked();
        }
    }

    /**
     * Hides compose_preferences_banner inside PremiumDiscoveryPreferencesFragment.
     */
    public static void hideDiscoveryPrefsBanner(Object fragment) {
        if (fragment == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        MAIN.post(() -> hideDiscoveryPrefsBannerNow(fragment));
    }

    private static void hideDiscoveryPrefsBannerNow(Object fragment) {
        if (fragment == null || !TinderHooks.isPlanBannerRemovalActive()) return;
        try {
            Method getView = fragment.getClass().getMethod("getView");
            Object vObj = getView.invoke(fragment);
            if (!(vObj instanceof View)) return;
            View root = (View) vObj;
            Context ctx = root.getContext();
            if (ctx == null) return;
            int id = ctx.getResources().getIdentifier("compose_preferences_banner", "id", ctx.getPackageName());
            if (id != 0) {
                View banner = root.findViewById(id);
                if (banner != null && banner.getVisibility() != View.GONE) {
                    banner.setVisibility(View.GONE);
                    TinderHooks.recordPlanBannerBlocked();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Symlink-Safe NIO Cache Cleaner with Canonical Root Containment (Preserves login & SharedPreferences!) ----

    public static long[] clearAppCachesSafely(Context ctx) {
        long freedBytes = 0L;
        long removedFiles = 0L;
        if (ctx == null) return new long[]{0L, 0L};
        File[] roots = new File[]{ctx.getCacheDir(), ctx.getCodeCacheDir(), ctx.getExternalCacheDir()};
        for (File root : roots) {
            if (root == null) continue;
            try {
                Path rootPath = root.toPath();
                if (!Files.exists(rootPath, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(rootPath)) continue;
                Path canonicalRoot = rootPath.toRealPath();
                long[] res = deleteChildrenNoFollow(canonicalRoot, canonicalRoot, 0);
                freedBytes += res[0];
                removedFiles += res[1];
            } catch (Throwable ignored) {
            }
        }
        return new long[]{freedBytes, removedFiles};
    }

    private static long[] deleteChildrenNoFollow(Path canonicalRoot, Path dir, int depth) {
        long bytes = 0L;
        long count = 0L;
        if (dir == null || depth > 8) return new long[]{0L, 0L};
        try {
            if (Files.isSymbolicLink(dir) || !dir.toRealPath().startsWith(canonicalRoot)) {
                return new long[]{0L, 0L};
            }
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                for (Path child : stream) {
                    try {
                        BasicFileAttributes attrs = Files.readAttributes(
                                child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                        if (attrs.isSymbolicLink()) continue;
                        if (!child.toRealPath(LinkOption.NOFOLLOW_LINKS).startsWith(canonicalRoot)) continue;
                        if (attrs.isDirectory()) {
                            long[] sub = deleteChildrenNoFollow(canonicalRoot, child, depth + 1);
                            bytes += sub[0];
                            count += sub[1];
                            Files.deleteIfExists(child);
                        } else if (attrs.isRegularFile()) {
                            long len = attrs.size();
                            if (Files.deleteIfExists(child)) {
                                bytes += len;
                                count++;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new long[]{bytes, count};
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
