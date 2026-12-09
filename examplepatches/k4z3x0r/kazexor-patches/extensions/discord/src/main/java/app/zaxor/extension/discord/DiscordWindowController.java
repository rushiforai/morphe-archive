// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordWindowController.java
// Java / Android API 26+ / AMOLED, 120Hz, Owned Keep-Screen-On, OLED Dimmer, Double-Back, Floating Pill & NIO Cache Cleaner

package app.zaxor.extension.discord;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Calendar;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class DiscordWindowController {

    private static final String DIMMER_TAG = "zaxor_discord_oled_dimmer";
    private static final String PILL_TAG = "zaxor_discord_floating_pill";
    private static final long DOUBLE_BACK_WINDOW_MS = 2000L;
    private static final int MAX_CACHE_DEPTH = 16;

    private static final Set<Window> OWNED_KEEP_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile long lastBackPressMs;

    private DiscordWindowController() {
    }

    public static boolean isMainActivity(Activity activity) {
        if (activity == null) return false;
        String cls = activity.getClass().getName();
        return cls.endsWith(".MainActivity") || cls.contains("com.discord.main.MainActivity");
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean isSettings = activity instanceof DiscordSettingsActivity;
        boolean isMain = isMainActivity(activity);
        try {
            applyAmoledWindow(activity);
            applyHighRefreshRate(activity);
            applyKeepScreenOn(activity, !isSettings);
            applyNightDimmer(activity);
            applyOledBurnInGuard(activity, !isSettings);
            if (!isSettings) {
                applyFloatingPill(activity, isMain);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w != null) {
            synchronized (OWNED_KEEP_ON) {
                OWNED_KEEP_ON.remove(w);
            }
        }
    }

    private static boolean isSystemDarkMode(Context ctx) {
        int ui = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return ui == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void applyAmoledWindow(Activity activity) {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.AMOLED_DARK_THEME)) return;
        if (!isSystemDarkMode(activity)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            w.setStatusBarColor(Color.BLACK);
            w.setNavigationBarColor(Color.BLACK);
            DiscordLogger.recordHit("amoled_window");
        } catch (Throwable ignored) {
        }
    }

    private static void applyHighRefreshRate(Activity activity) {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.HIGH_REFRESH_RATE)) return;
        if (DiscordNativeWaveO.shouldThrottleForThermalOrBattery(activity)) {
            DiscordLogger.recordHit("thermal_battery_throttled_hz");
            return;
        }
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : w.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode cur = display.getMode();
            Display.Mode best = null;
            float bestHz = 0f;
            for (Display.Mode m : display.getSupportedModes()) {
                if (cur != null && (m.getPhysicalWidth() != cur.getPhysicalWidth()
                        || m.getPhysicalHeight() != cur.getPhysicalHeight())) {
                    continue;
                }
                if (m.getRefreshRate() > bestHz) {
                    bestHz = m.getRefreshRate();
                    best = m;
                }
            }
            if (best != null && bestHz > 61f) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp.preferredDisplayModeId != best.getModeId()) {
                    lp.preferredDisplayModeId = best.getModeId();
                    w.setAttributes(lp);
                    DiscordLogger.recordHit("high_refresh_rate");
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyKeepScreenOn(Activity activity, boolean eligible) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = eligible && DiscordSettings.isFeatureActive(DiscordPatchFeature.KEEP_SCREEN_AWAKE);
        try {
            if (want) {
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
                if (owned) w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean shouldDimmerShowNow() {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.OLED_NIGHT_DIMMER)) return false;
        int pct = DiscordSettings.getDimmerIntensityPct();
        if (pct <= 0) return false;
        if (!DiscordSettings.isDimmerAutoNight()) return true;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 20 || hour < 7;
    }

    private static int computeDimmerColor() {
        int pct = DiscordSettings.getDimmerIntensityPct();
        int alpha = clamp((int) Math.round(pct * 2.55), 0, 170);
        return DiscordSettings.isDimmerWarm()
                ? Color.argb(alpha, 28, 14, 4)
                : Color.argb(alpha, 0, 0, 0);
    }

    public static void applyNightDimmer(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        applyDimmerToDecor(activity, activity.getWindow().getDecorView());
    }

    public static void applyNightDimmerToDialog(Context ctx, Dialog dialog) {
        if (ctx == null || dialog == null || dialog.getWindow() == null) return;
        applyDimmerToDecor(ctx, dialog.getWindow().getDecorView());
    }

    private static void applyDimmerToDecor(Context ctx, View decor) {
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(DIMMER_TAG);
        if (!shouldDimmerShowNow()) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        int color = computeDimmerColor();
        if (existing != null) {
            existing.setBackgroundColor(color);
            return;
        }
        View scrim = new View(ctx);
        scrim.setTag(DIMMER_TAG);
        scrim.setBackgroundColor(color);
        scrim.setClickable(false);
        scrim.setFocusable(false);
        scrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        scrim.setElevation(999f);
        vg.addView(scrim, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        DiscordLogger.recordHit("oled_night_dimmer");
    }

    private static void applyOledBurnInGuard(Activity activity, boolean eligible) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        if (!eligible || !DiscordSettings.isFeatureActive(DiscordPatchFeature.OLED_BURNIN_GUARD)) {
            if (decor.getTranslationX() != 0f || decor.getTranslationY() != 0f) {
                decor.setTranslationX(0f);
                decor.setTranslationY(0f);
            }
            return;
        }
        // Subtle 1px periodic micro-shift (4-phase 60s orbit) to reduce OLED static chrome wear.
        int phase = (int) ((SystemClock.elapsedRealtime() / 60_000L) & 3L);
        float dx = (phase == 1) ? 1f : (phase == 3 ? -1f : 0f);
        float dy = (phase == 2) ? 1f : (phase == 0 ? 0f : 0f);
        decor.setTranslationX(dx);
        decor.setTranslationY(dy);
        DiscordLogger.recordHit("oled_burnin_guard");
    }

    // ---- Back-Stack-Safe Double-Back Exit ----

    private static boolean hasInAppBackHandlers(Activity activity) {
        try {
            Method m = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = m.invoke(activity);
            if (fm != null) {
                Object cnt = fm.getClass().getMethod("getBackStackEntryCount").invoke(fm);
                if (cnt instanceof Integer && (Integer) cnt > 0) return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Method m = activity.getClass().getMethod("getOnBackPressedDispatcher");
            Object disp = m.invoke(activity);
            if (disp != null) {
                Object has = disp.getClass().getMethod("hasEnabledCallbacks").invoke(disp);
                if (Boolean.TRUE.equals(has)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !isMainActivity(activity)) return false;
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.DOUBLE_BACK_EXIT)) return false;
        if (hasInAppBackHandlers(activity)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs <= DOUBLE_BACK_WINDOW_MS) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        DiscordLogger.recordHit("double_back_exit");
        Toast.makeText(activity,
                DiscordI18n.t("Nhấn Quay lại lần nữa để thoát Discord", "Press Back again to exit Discord"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    // ---- Draggable Floating X0R Pill (Zero Overlay Permission) ----

    private static void applyFloatingPill(Activity activity, boolean isMain) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(PILL_TAG);

        boolean want = isMain && DiscordSettings.isFeatureActive(DiscordPatchFeature.FLOATING_SETTINGS_PILL)
                && !DiscordAppLock.isCurrentlyLocked();
        if (!want) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pillW = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 50f, dm));
        int pillH = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 30f, dm));
        int margin = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12f, dm));
        int minTop = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 72f, dm));
        int bottomInset = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 120f, dm));

        if (existing != null) {
            int maxXExisting = Math.max(margin, dm.widthPixels - pillW - margin);
            int maxYExisting = Math.max(minTop, dm.heightPixels - pillH - minTop);
            existing.setX(clamp((int) existing.getX(), margin, maxXExisting));
            existing.setY(clamp((int) existing.getY(), minTop, maxYExisting));
            return;
        }

        TextView pill = new TextView(activity);
        pill.setTag(PILL_TAG);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setContentDescription("Discord X0R Settings");
        pill.setElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10f, dm));

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#E65865F2"), Color.parseColor("#E67C3AED")});
        bg.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16f, dm));
        bg.setStroke(Math.max(1, Math.round(dm.density)), Color.parseColor("#66FFFFFF"));
        pill.setBackground(bg);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(pillW, pillH);
        int maxX = Math.max(margin, dm.widthPixels - pillW - margin);
        int maxY = Math.max(minTop, dm.heightPixels - pillH - bottomInset);
        pill.setX(clamp(DiscordSettings.getPillX(maxX), margin, maxX));
        pill.setY(clamp(DiscordSettings.getPillY(maxY - Math.round(40f * dm.density)), minTop, maxY));

        final int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        final float[] drag = new float[5];
        pill.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    drag[0] = ev.getRawX();
                    drag[1] = ev.getRawY();
                    drag[2] = v.getX();
                    drag[3] = v.getY();
                    drag[4] = 0f;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - drag[0];
                    float dy = ev.getRawY() - drag[1];
                    if (Math.hypot(dx, dy) > touchSlop) drag[4] = 1f;
                    int curMaxX = Math.max(margin, vg.getWidth() - v.getWidth() - margin);
                    int curMaxY = Math.max(minTop, vg.getHeight() - v.getHeight() - minTop);
                    v.setX(clamp((int) (drag[2] + dx), margin, curMaxX));
                    v.setY(clamp((int) (drag[3] + dy), minTop, curMaxY));
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (ev.getActionMasked() == MotionEvent.ACTION_UP && drag[4] < 0.5f) {
                        DiscordLogger.recordHit("floating_pill_tap");
                        DiscordAppLock.runWhenUnlocked(activity, () -> DiscordRuntime.openSettingsHub(activity));
                    } else {
                        int curMaxX2 = Math.max(margin, vg.getWidth() - v.getWidth() - margin);
                        int snappedX = (v.getX() + v.getWidth() / 2f) < (vg.getWidth() / 2f) ? margin : curMaxX2;
                        v.animate().x(snappedX).setDuration(180L).start();
                        DiscordSettings.setPillPosition(snappedX, (int) v.getY());
                    }
                    return true;
                default:
                    return false;
            }
        });
        vg.addView(pill, lp);
        DiscordLogger.recordHit("floating_settings_pill");
    }

    // ---- Hardened NIO Symlink-Safe Cache Cleaner ----

    public static long measureCacheBytes(Context ctx) {
        if (ctx == null) return 0L;
        return measureRootSafe(ctx.getCacheDir()) + measureRootSafe(ctx.getExternalCacheDir());
    }

    public static long clearCacheSafe(Context ctx) {
        if (ctx == null) return 0L;
        long before = measureCacheBytes(ctx);
        clearRootSafe(ctx.getCacheDir());
        clearRootSafe(ctx.getExternalCacheDir());
        long after = measureCacheBytes(ctx);
        DiscordLogger.recordHit("cache_clean");
        return Math.max(0L, before - after);
    }

    private static Path resolveSafeRoot(File dir) {
        if (dir == null) return null;
        try {
            Path p = dir.toPath();
            BasicFileAttributes attrs = Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (attrs.isSymbolicLink() || !attrs.isDirectory()) return null;
            return p.toRealPath(LinkOption.NOFOLLOW_LINKS);
        } catch (Throwable failClosed) {
            return null;
        }
    }

    private static long measureRootSafe(File dir) {
        Path root = resolveSafeRoot(dir);
        return root != null ? dirSizeSafe(root, root, 0) : 0L;
    }

    private static void clearRootSafe(File dir) {
        Path root = resolveSafeRoot(dir);
        if (root == null) return;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(root)) {
            if (ds instanceof java.nio.file.SecureDirectoryStream) {
                deleteChildrenSecure((java.nio.file.SecureDirectoryStream<Path>) ds, 0);
                return;
            }
        } catch (Throwable ignored) {
        }
        deleteChildrenSafe(root, root, 0);
    }

    private static void deleteChildrenSecure(java.nio.file.SecureDirectoryStream<Path> sds, int depth) {
        if (depth > MAX_CACHE_DEPTH) return;
        for (Path entry : sds) {
            Path rel = entry.getFileName();
            if (rel == null) continue;
            try {
                BasicFileAttributes attrs = sds.getFileAttributeView(rel, java.nio.file.attribute.BasicFileAttributeView.class, LinkOption.NOFOLLOW_LINKS).readAttributes();
                if (attrs.isSymbolicLink()) continue;
                if (attrs.isDirectory()) {
                    try (java.nio.file.SecureDirectoryStream<Path> child = sds.newDirectoryStream(rel, LinkOption.NOFOLLOW_LINKS)) {
                        deleteChildrenSecure(child, depth + 1);
                    }
                    sds.deleteDirectory(rel);
                } else {
                    sds.deleteFile(rel);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static long dirSizeSafe(Path realRoot, Path dir, int depth) {
        if (depth > MAX_CACHE_DEPTH) return 0L;
        long sum = 0L;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot)) continue;
                    if (attrs.isDirectory()) sum += dirSizeSafe(realRoot, realChild, depth + 1);
                    else if (attrs.isRegularFile()) sum += attrs.size();
                } catch (Throwable failClosed) {
                }
            }
        } catch (Throwable failClosed) {
        }
        return sum;
    }

    private static void deleteChildrenSafe(Path realRoot, Path dir, int depth) {
        if (depth > MAX_CACHE_DEPTH) return;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path child : stream) {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    Path realChild = child.toRealPath(LinkOption.NOFOLLOW_LINKS);
                    if (!realChild.startsWith(realRoot) || realChild.equals(realRoot)) continue;
                    if (attrs.isDirectory()) deleteChildrenSafe(realRoot, realChild, depth + 1);
                    Files.deleteIfExists(realChild);
                } catch (Throwable failClosed) {
                }
            }
        } catch (Throwable failClosed) {
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
