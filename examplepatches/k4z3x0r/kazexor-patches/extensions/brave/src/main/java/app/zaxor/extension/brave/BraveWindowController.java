// extensions/brave/src/main/java/app/zaxor/extension/brave/BraveWindowController.java
// Java / Android API 26+ / AMOLED, OLED Dimmer, 120Hz, Keep Awake, FLAG_SECURE, Floating X0R Pill & Safe Cache Cleaner

package app.zaxor.extension.brave;

import android.app.Activity;
import android.app.Dialog;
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
public final class BraveWindowController {

    private static final String DIMMER_TAG = "zaxor_brave_dimmer_overlay";
    private static final String PILL_TAG = "zaxor_brave_floating_pill";
    private static final Set<Window> OWNED_KEEP_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_HIGH_REFRESH = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Window> OWNED_SECURE = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, AmoledOrigin> OWNED_AMOLED = new WeakHashMap<>();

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

    private BraveWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyRecentsShield(activity);
        applyKeepScreenOn(activity);
        applyHighRefreshRate(activity);
        applyAmoledSurface(activity);
        applyNightDimmer(activity);
        syncFloatingPill(activity);
    }

    public static void applyRecentsShield(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = BraveSettings.isFeatureActive(BravePatchFeature.PRIVACY_RECENTS_SHIELD);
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
        boolean want = BraveSettings.isFeatureActive(BravePatchFeature.DISPLAY_COMFORT)
                && BraveSettings.isKeepAwakeEnabled();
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
            if (!BraveSettings.isFeatureActive(BravePatchFeature.FORCE_MAX_REFRESH_RATE)) {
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
                    ? activity.getDisplay()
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
        if (activity instanceof BraveSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!BraveSettings.isFeatureActive(BravePatchFeature.AMOLED_BLACK_THEME)) {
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

    public static void applyNightDimmerToDialog(Context ctx, Dialog dialog) {
        if (ctx == null || dialog == null || dialog.getWindow() == null) return;
        ViewGroup decor = (ViewGroup) dialog.getWindow().getDecorView();
        if (decor != null) applyNightDimmerToDecor(ctx, decor);
    }

    private static void applyNightDimmerToDecor(Context ctx, ViewGroup decor) {
        try {
            boolean on = BraveSettings.isFeatureActive(BravePatchFeature.DISPLAY_COMFORT);
            int level = on ? BraveSettings.getDimmerLevel() : 0;
            View existing = decor.findViewWithTag(DIMMER_TAG);
            if (level <= 0) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            int alpha = Math.round((level / 100f) * 255f);
            int scrim = BraveSettings.isDimmerWarm() ? Color.argb(alpha, 34, 18, 4) : Color.argb(alpha, 0, 0, 0);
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
        if (activity == null || activity instanceof BraveSettingsActivity) return;
        String clsName = activity.getClass().getName();
        if (!clsName.contains("TabbedActivity") && !clsName.contains("BraveActivity")) return;
        Window w = activity.getWindow();
        if (w == null) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;

        View existing = decor.findViewWithTag(PILL_TAG);
        if (!BraveSettings.isFeatureActive(BravePatchFeature.FLOATING_PILL_AND_DIAG)) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            float sx = BraveSettings.getPillX(Float.NaN);
            float sy = BraveSettings.getPillY(Float.NaN);
            existing.setTranslationX(Float.isNaN(sx) ? 0f : sx);
            existing.setTranslationY(Float.isNaN(sy) ? 0f : sy);
            return;
        }

        TextView pill = new TextView(activity);
        pill.setTag(PILL_TAG);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(activity, 11), dp(activity, 6), dp(activity, 11), dp(activity, 6));
        pill.setContentDescription("Brave X0R Settings");
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#FF4500"), Color.parseColor("#FB542B")});
        bg.setCornerRadius(dp(activity, 18));
        bg.setStroke(dp(activity, 1), Color.argb(120, 255, 255, 255));
        pill.setBackground(bg);
        pill.setElevation(dp(activity, 12));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.END | Gravity.BOTTOM;
        lp.setMargins(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 92));

        float sx = BraveSettings.getPillX(Float.NaN);
        float sy = BraveSettings.getPillY(Float.NaN);
        if (!Float.isNaN(sx)) pill.setTranslationX(sx);
        if (!Float.isNaN(sy)) pill.setTranslationY(sy);

        final float[] down = new float[4];
        final boolean[] dragging = new boolean[1];
        final int slop = dp(activity, 8);
        pill.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down[0] = ev.getRawX();
                    down[1] = ev.getRawY();
                    down[2] = v.getTranslationX();
                    down[3] = v.getTranslationY();
                    dragging[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - down[0];
                    float dy = ev.getRawY() - down[1];
                    if (Math.hypot(dx, dy) > slop) dragging[0] = true;
                    if (dragging[0]) {
                        v.setTranslationX(down[2] + dx);
                        v.setTranslationY(down[3] + dy);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (dragging[0]) {
                        BraveSettings.savePillPosition(v.getTranslationX(), v.getTranslationY());
                    } else {
                        BraveRuntime.openSettingsHub(activity);
                    }
                    return true;
                default:
                    return false;
            }
        });
        decor.addView(pill, lp);
    }

    public static long clearAppCacheSafely(Context ctx) {
        if (ctx == null) return 0L;
        long freed = 0L;
        File cache = ctx.getCacheDir();
        if (cache != null && cache.isDirectory()) {
            freed += deleteChildrenSafely(cache.toPath(), 0);
        }
        File ext = ctx.getExternalCacheDir();
        if (ext != null && ext.isDirectory()) {
            freed += deleteChildrenSafely(ext.toPath(), 0);
        }
        return freed;
    }

    private static long deleteChildrenSafely(Path dir, int depth) {
        if (depth > 8) return 0L;
        long bytes = 0L;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
            for (Path child : ds) {
                try {
                    BasicFileAttributes attrs = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                    if (attrs.isSymbolicLink()) continue;
                    if (attrs.isDirectory()) {
                        bytes += deleteChildrenSafely(child, depth + 1);
                        Files.deleteIfExists(child);
                    } else if (attrs.isRegularFile()) {
                        long sz = attrs.size();
                        if (Files.deleteIfExists(child)) bytes += sz;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return bytes;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
