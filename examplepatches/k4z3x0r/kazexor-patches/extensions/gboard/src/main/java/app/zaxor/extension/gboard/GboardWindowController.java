// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardWindowController.java
// Java / Android API 26+ / AMOLED Surface, OLED Dimmer, 120Hz, Floating X0R Pill, IME Helper & Symlink-Safe Cache Cleaner

package app.zaxor.extension.gboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class GboardWindowController {

    private static final String DIMMER_TAG = "zaxor_gboard_dimmer_overlay";
    private static final String PILL_TAG = "zaxor_gboard_floating_pill";
    private static final String SETTINGS_ACTIVITY_NAME = "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";

    private static final Set<Window> OWNED_HIGH_REFRESH = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, AmoledOrigin> OWNED_AMOLED = new WeakHashMap<>();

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

    private GboardWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyHighRefreshRate(activity);
        applyAmoledSurface(activity);
        applyNightDimmer(activity);
        syncFloatingPill(activity);
    }

    @SuppressWarnings("deprecation")
    public static void applyHighRefreshRate(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!GboardSettings.isFeatureActive(GboardPatchFeature.HIGH_REFRESH_RATE)) {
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
                GboardHooks.recordHit(GboardPatchFeature.HIGH_REFRESH_RATE.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyAmoledSurface(Activity activity) {
        if (activity instanceof GboardSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!GboardSettings.isFeatureActive(GboardPatchFeature.AMOLED_BLACK_THEME)) {
                AmoledOrigin orig;
                synchronized (OWNED_AMOLED) {
                    orig = OWNED_AMOLED.remove(w);
                }
                if (orig != null) {
                    w.setStatusBarColor(orig.statusBarColor);
                    w.setNavigationBarColor(orig.navBarColor);
                    View decor = w.getDecorView();
                    if (decor != null) decor.setBackground(orig.decorBg);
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
            if (decor != null) decor.setBackgroundColor(Color.BLACK);
            GboardHooks.recordHit(GboardPatchFeature.AMOLED_BLACK_THEME.featureId);
        } catch (Throwable ignored) {
        }
    }

    public static void applyNightDimmer(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor != null) applyNightDimmerToDecor(activity, decor);
    }

    public static void applyNightDimmerToDialog(Context ctx, android.app.Dialog dialog) {
        if (ctx == null || dialog == null || dialog.getWindow() == null) return;
        ViewGroup decor = (ViewGroup) dialog.getWindow().getDecorView();
        if (decor != null) applyNightDimmerToDecor(ctx, decor);
    }

    private static void applyNightDimmerToDecor(Context ctx, ViewGroup decor) {
        try {
            boolean enabled = GboardSettings.isFeatureActive(GboardPatchFeature.SCREEN_COMFORT_DIMMER);
            int level = enabled ? GboardSettings.getDimmerLevel() : 0;
            View existing = decor.findViewWithTag(DIMMER_TAG);
            if (level <= 0) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            int alpha = Math.round((level / 100f) * 255f);
            boolean warm = GboardSettings.isDimmerWarm();
            int scrimColor = warm ? Color.argb(alpha, 34, 18, 4) : Color.argb(alpha, 0, 0, 0);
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
            GboardHooks.recordHit(GboardPatchFeature.SCREEN_COMFORT_DIMMER.featureId);
        } catch (Throwable ignored) {
        }
    }

    public static void syncFloatingPill(Activity activity) {
        if (activity == null || activity instanceof GboardSettingsActivity) return;
        String clsName = activity.getClass().getName();
        if (!SETTINGS_ACTIVITY_NAME.equals(clsName) && !clsName.endsWith("SettingsActivity")) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;

        View existing = decor.findViewWithTag(PILL_TAG);
        if (!GboardSettings.isFeatureActive(GboardPatchFeature.FLOATING_SETTINGS_PILL)) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            float sx = GboardSettings.getPillX(Float.NaN);
            float sy = GboardSettings.getPillY(Float.NaN);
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
            pill.setContentDescription("Gboard X0R");
            pill.setElevation(dp(activity, 24));
            pill.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 12), dp(activity, 6));

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor("#E64285F4"), Color.parseColor("#E600BFA5")});
            bg.setCornerRadius(dp(activity, 18));
            bg.setStroke(dp(activity, 1), Color.parseColor("#66FFFFFF"));
            pill.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(activity, 88);
            lp.rightMargin = dp(activity, 14);

            float savedX = GboardSettings.getPillX(Float.NaN);
            float savedY = GboardSettings.getPillY(Float.NaN);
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
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) dragged[0] = true;
                        if (dragged[0]) {
                            float nextX = startTrans[0] + dx;
                            float nextY = startTrans[1] + dy;
                            int dw = decor.getWidth();
                            int dh = decor.getHeight();
                            if (dw > 0 && dh > 0) {
                                nextX = Math.max(-(dw - v.getWidth() - dp(activity, 24)), Math.min(dp(activity, 8), nextX));
                                nextY = Math.max(-dp(activity, 64), Math.min(dh - v.getHeight() - dp(activity, 128), nextY));
                            }
                            v.setTranslationX(nextX);
                            v.setTranslationY(nextY);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragged[0]) {
                            GboardSettings.savePillPosition(v.getTranslationX(), v.getTranslationY());
                        } else {
                            GboardRuntime.openSettingsHub(activity);
                        }
                        return true;
                    default:
                        return false;
                }
            });

            decor.addView(pill, lp);
            GboardHooks.recordHit(GboardPatchFeature.FLOATING_SETTINGS_PILL.featureId);
        } catch (Throwable e) {
            GboardLogger.warn("Failed to attach Floating X0R pill", e);
        }
    }

    // ---- IME Status, System Picker & Process Restart Helpers ----

    public static boolean isThisImeEnabled(Context ctx) {
        if (ctx == null) return false;
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm == null) return false;
            String pkg = ctx.getPackageName();
            List<InputMethodInfo> list = imm.getEnabledInputMethodList();
            if (list == null) return false;
            for (InputMethodInfo info : list) {
                if (pkg.equals(info.getPackageName())) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void openSystemImeSettings(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable e) {
            GboardLogger.warn("Failed to open IME settings", e);
        }
    }

    public static void showInputMethodPicker(Context ctx) {
        if (ctx == null) return;
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        } catch (Throwable e) {
            GboardLogger.warn("Failed to show IME picker", e);
        }
    }

    public static void restartGboardProcess(Activity activity) {
        try {
            if (activity != null) activity.finishAffinity();
        } catch (Throwable ignored) {
        }
        Process.killProcess(Process.myPid());
    }

    // ---- Symlink-Safe NIO Cache Cleaner ----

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
            if (Files.isSymbolicLink(dir) || !dir.toRealPath().startsWith(canonicalRoot)) return new long[]{0L, 0L};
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
