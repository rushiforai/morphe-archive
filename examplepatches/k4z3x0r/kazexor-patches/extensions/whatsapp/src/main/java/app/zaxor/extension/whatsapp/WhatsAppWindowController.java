// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppWindowController.java
// Java / Android API 26+ / AMOLED, Dimmer, 120Hz, Keep Awake, FLAG_SECURE, Floating X0R Pill, Double-Back Exit & Cache Cleaner

package app.zaxor.extension.whatsapp;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class WhatsAppWindowController {

    private static final String DIMMER_TAG = "zaxor_whatsapp_dimmer_overlay";
    private static final String PILL_TAG = "zaxor_whatsapp_floating_pill";
    private static final Set<Window> OWNED_KEEP_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_HIGH_REFRESH = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_SECURE = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, AmoledOrigin> OWNED_AMOLED = new WeakHashMap<>();

    private static volatile long lastBackPressMs;

    private static final class AmoledOrigin {
        final int statusBarColor;
        final int navBarColor;
        final Drawable decorBg;

        AmoledOrigin(int s, int n, Drawable bg) {
            this.statusBarColor = s;
            this.navBarColor = n;
            this.decorBg = bg;
        }
    }

    private static final class Api30 {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private WhatsAppWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyRecentsShield(activity);
        applyKeepScreenOn(activity);
        applyHighRefreshRate(activity);
        applyAmoledSurface(activity);
        applyNightDimmer(activity);
        syncFloatingPill(activity);
        WhatsAppWaveVHelpers.applyActivityGuards(activity);
    }

    public static void applyRecentsShield(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.PRIVACY_RECENTS_SHIELD);
        try {
            if (want) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                    synchronized (OWNED_SECURE) { OWNED_SECURE.add(w); }
                    w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            } else {
                boolean owned;
                synchronized (OWNED_SECURE) { owned = OWNED_SECURE.remove(w); }
                if (owned) w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyKeepScreenOn(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.KEEP_SCREEN_ON);
        try {
            if (want) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    synchronized (OWNED_KEEP_ON) { OWNED_KEEP_ON.add(w); }
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            } else {
                boolean owned;
                synchronized (OWNED_KEEP_ON) { owned = OWNED_KEEP_ON.remove(w); }
                if (owned) w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyHighRefreshRate(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIGH_REFRESH_RATE)) {
                boolean owned;
                synchronized (OWNED_HIGH_REFRESH) { owned = OWNED_HIGH_REFRESH.remove(w); }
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
                    ? Api30.getDisplay(activity)
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode[] modes = display.getSupportedModes();
            if (modes == null || modes.length == 0) return;
            Display.Mode cur = display.getMode();
            Display.Mode best = cur;
            for (Display.Mode m : modes) {
                if (m.getPhysicalWidth() == cur.getPhysicalWidth()
                        && m.getPhysicalHeight() == cur.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && lp.preferredDisplayModeId != best.getModeId()) {
                synchronized (OWNED_HIGH_REFRESH) { OWNED_HIGH_REFRESH.add(w); }
                lp.preferredDisplayModeId = best.getModeId();
                lp.preferredRefreshRate = best.getRefreshRate();
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyAmoledSurface(Activity activity) {
        if (activity instanceof WhatsAppSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.AMOLED_THEME)) {
                AmoledOrigin orig;
                synchronized (OWNED_AMOLED) { orig = OWNED_AMOLED.remove(w); }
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
                            w.getStatusBarColor(), w.getNavigationBarColor(),
                            decor != null ? decor.getBackground() : null));
                }
            }
            w.setStatusBarColor(Color.BLACK);
            w.setNavigationBarColor(Color.BLACK);
            if (decor != null) decor.setBackgroundColor(Color.BLACK);
        } catch (Throwable ignored) {
        }
    }

    public static void applyNightDimmer(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        if (decor != null) applyNightDimmerToDecor(activity, decor);
    }

    public static void applyNightDimmerToDialog(Context ctx, android.app.Dialog dialog) {
        if (ctx == null || dialog == null || dialog.getWindow() == null) return;
        ViewGroup decor = (ViewGroup) dialog.getWindow().getDecorView();
        if (decor != null) applyNightDimmerToDecor(ctx, decor);
    }

    private static void applyNightDimmerToDecor(Context ctx, ViewGroup decor) {
        try {
            boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.SCREEN_COMFORT_DIMMER);
            int level = on ? WhatsAppSettings.getDimmerLevel() : 0;
            View existing = decor.findViewWithTag(DIMMER_TAG);
            if (level <= 0) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            int alpha = Math.round((level / 100f) * 255f);
            int scrim = WhatsAppSettings.isDimmerWarm() ? Color.argb(alpha, 34, 18, 4) : Color.argb(alpha, 0, 0, 0);
            if (existing == null) {
                View overlay = new View(ctx);
                overlay.setTag(DIMMER_TAG);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                overlay.setElevation(dp(ctx, 64));
                overlay.setBackgroundColor(scrim);
                decor.addView(overlay, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                existing.setBackgroundColor(scrim);
                existing.bringToFront();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void syncFloatingPill(Activity activity) {
        if (activity == null || activity instanceof WhatsAppSettingsActivity) return;
        String clsName = activity.getClass().getName();
        if (!clsName.endsWith("HomeActivity") && !clsName.endsWith(".Main")) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;

        View existing = decor.findViewWithTag(PILL_TAG);
        if (!WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.FLOATING_SETTINGS_PILL)) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            float sx = WhatsAppSettings.getPillX(Float.NaN);
            float sy = WhatsAppSettings.getPillY(Float.NaN);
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
            pill.setContentDescription("WhatsApp X0R");
            pill.setElevation(dp(activity, 24));
            pill.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 12), dp(activity, 6));

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor("#E625D366"), Color.parseColor("#E6128C7E")});
            bg.setCornerRadius(dp(activity, 18));
            bg.setStroke(dp(activity, 1), Color.parseColor("#66FFFFFF"));
            pill.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(activity, 92);
            lp.rightMargin = dp(activity, 14);

            float sx = WhatsAppSettings.getPillX(Float.NaN);
            float sy = WhatsAppSettings.getPillY(Float.NaN);
            if (!Float.isNaN(sx) && !Float.isNaN(sy)) {
                pill.setTranslationX(sx);
                pill.setTranslationY(sy);
            }

            final float[] down = new float[2];
            final float[] start = new float[2];
            final boolean[] dragged = new boolean[1];
            final int slop = dp(activity, 8);
            pill.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down[0] = ev.getRawX(); down[1] = ev.getRawY();
                        start[0] = v.getTranslationX(); start[1] = v.getTranslationY();
                        dragged[0] = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - down[0];
                        float dy = ev.getRawY() - down[1];
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) dragged[0] = true;
                        if (dragged[0]) {
                            float nx = start[0] + dx;
                            float ny = start[1] + dy;
                            int dw = decor.getWidth(), dh = decor.getHeight();
                            if (dw > 0 && dh > 0) {
                                nx = Math.max(-(dw - v.getWidth() - dp(activity, 24)), Math.min(dp(activity, 8), nx));
                                ny = Math.max(-dp(activity, 64), Math.min(dh - v.getHeight() - dp(activity, 128), ny));
                            }
                            v.setTranslationX(nx);
                            v.setTranslationY(ny);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragged[0]) WhatsAppSettings.savePillPosition(v.getTranslationX(), v.getTranslationY());
                        else WhatsAppRuntime.openSettingsHub(activity);
                        return true;
                    default:
                        return false;
                }
            });
            decor.addView(pill, lp);
        } catch (Throwable ignored) {
        }
    }

    public static boolean shouldInterceptHomeBackPress(Activity activity) {
        if (activity == null || !WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = System.currentTimeMillis();
        if (now - lastBackPressMs <= 2000L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.DOUBLE_BACK_EXIT.featureId);
        Toast.makeText(activity,
                WhatsAppI18n.t("Press Back again to exit WhatsApp", "Bấm Back lần nữa để thoát WhatsApp"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static long[] clearAppCachesSafely(Context ctx) {
        long freedBytes = 0L, removedFiles = 0L;
        if (ctx == null) return new long[]{0L, 0L};
        for (File root : new File[]{ctx.getCacheDir(), ctx.getCodeCacheDir(), ctx.getExternalCacheDir()}) {
            if (root == null) continue;
            try {
                Path rp = root.toPath();
                if (!Files.exists(rp, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(rp)) continue;
                Path canon = rp.toRealPath();
                long[] r = deleteNoFollow(canon, canon, 0);
                freedBytes += r[0]; removedFiles += r[1];
            } catch (Throwable ignored) {
            }
        }
        return new long[]{freedBytes, removedFiles};
    }

    private static long[] deleteNoFollow(Path canon, Path dir, int depth) {
        long bytes = 0L, count = 0L;
        if (dir == null || depth > 8) return new long[]{0L, 0L};
        try {
            if (Files.isSymbolicLink(dir) || !dir.toRealPath().startsWith(canon)) return new long[]{0L, 0L};
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                for (Path child : ds) {
                    try {
                        BasicFileAttributes a = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                        if (a.isSymbolicLink() || !child.toRealPath(LinkOption.NOFOLLOW_LINKS).startsWith(canon)) continue;
                        if (a.isDirectory()) {
                            long[] sub = deleteNoFollow(canon, child, depth + 1);
                            bytes += sub[0]; count += sub[1];
                            Files.deleteIfExists(child);
                        } else if (a.isRegularFile() && Files.deleteIfExists(child)) {
                            bytes += a.size(); count++;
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
