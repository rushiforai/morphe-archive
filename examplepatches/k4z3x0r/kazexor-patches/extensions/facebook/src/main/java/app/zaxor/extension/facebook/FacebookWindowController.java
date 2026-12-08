// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookWindowController.java
// Java / Android API 26+ / Synchronized FLAG_SECURE ownership, OLED Dimmer, 120Hz, Root-Only Back Guard & Dynamic Pill

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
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

import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraTokens;

public final class FacebookWindowController {

    private static final String DIMMER_TAG = "zaxor_fb_oled_dimmer";
    private static final String PILL_TAG = "zaxor_fb_floating_pill";
    private static final Set<Window> OWNED_SECURE_WINDOWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static volatile long lastBackPressMs = 0L;

    private FacebookWindowController() {}

    public static boolean isSecureOwned(Window window) {
        return window != null && OWNED_SECURE_WINDOWS.contains(window);
    }

    /**
     * Strictly scoped double-Back exit guard: ONLY intercepts on FbMainTabActivity when it is the task root
     * and has zero fragments on its backstack, so Back navigation inside profiles, comments, photos, or
     * sub-screens works 100% natively!
     */
    public static boolean interceptBackPress(Activity activity) {
        if (activity == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.FLOATING_PILL_BACK_GUARD)) {
            return false;
        }
        if (!activity.getClass().getName().endsWith("FbMainTabActivity")) {
            return false;
        }
        if (!activity.isTaskRoot() || hasFragmentBackStack(activity)) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        try {
            boolean vi = FacebookI18n.isVietnamese();
            Toast.makeText(activity,
                    vi ? "Nhấn Back lần nữa để thoát Facebook X0R" : "Press Back again to exit Facebook X0R",
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
        return true;
    }

    private static boolean hasFragmentBackStack(Activity activity) {
        try {
            Method getSfm = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = getSfm.invoke(activity);
            if (fm != null) {
                Method getCount = fm.getClass().getMethod("getBackStackEntryCount");
                Object cnt = getCount.invoke(fm);
                if (cnt instanceof Integer && (Integer) cnt > 0) return true;
            }
        } catch (Throwable ignored) {}
        try {
            if (activity.getFragmentManager() != null && activity.getFragmentManager().getBackStackEntryCount() > 0) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyRecentsShield(activity);
        applyHdrClamp(activity);
        applyHighRefreshRate(activity);
        applyDimmerOverlay(activity);
        applyFloatingPill(activity);
    }

    public static void applyHdrClamp(Activity activity) {
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.DISABLE_HDR_BRIGHTNESS)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (w.getColorMode() == android.content.pm.ActivityInfo.COLOR_MODE_HDR) {
                w.setColorMode(android.content.pm.ActivityInfo.COLOR_MODE_DEFAULT);
            }
            if (Build.VERSION.SDK_INT >= 34) {
                FacebookHooks.setDesiredHdrHeadroom(w, 1.0f);
            }
        } catch (Throwable ignored) {}
    }

    public static void applyRecentsShield(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean wantSecure = FacebookAppLock.isRecentsShieldRequired();
        if (wantSecure) {
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            OWNED_SECURE_WINDOWS.add(w);
        } else if (OWNED_SECURE_WINDOWS.remove(w)) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    public static void applyHighRefreshRate(Activity activity) {
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.OLED_DIMMER_120HZ)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            Display display = Build.VERSION.SDK_INT >= 30 ? activity.getDisplay() : w.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode[] modes = display.getSupportedModes();
            if (modes == null || modes.length == 0) return;
            Display.Mode cur = display.getMode();
            Display.Mode best = cur;
            for (Display.Mode m : modes) {
                if (cur != null && m.getPhysicalWidth() == cur.getPhysicalWidth()
                        && m.getPhysicalHeight() == cur.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null && (cur == null || best.getModeId() != cur.getModeId())) {
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static int resolveDimmerColor() {
        boolean active = FacebookSettings.isFeatureActive(FacebookPatchFeature.OLED_DIMMER_120HZ);
        int pct = FacebookSettings.getDimmerIntensityPct();
        if (active && FacebookSettings.isDimmerAutoNight()) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            boolean night = (hour >= 22 || hour < 6);
            if (!night) pct = 0;
            else if (pct == 0) pct = 25;
        }
        if (!active || pct <= 0) return 0;
        int alpha = Math.min(200, Math.round(pct * 2.55f));
        return FacebookSettings.isDimmerWarm()
                ? Color.argb(alpha, 32, 16, 4)
                : Color.argb(alpha, 0, 0, 0);
    }

    public static void applyDimmerOverlay(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        applyDimmerToContainer(activity, content);
    }

    public static void applyDimmerToDialog(Dialog dialog) {
        if (dialog == null || dialog.getWindow() == null) return;
        ViewGroup decor = dialog.getWindow().getDecorView() instanceof ViewGroup
                ? (ViewGroup) dialog.getWindow().getDecorView() : null;
        if (decor != null) applyDimmerToContainer(dialog.getContext(), decor);
    }

    private static void applyDimmerToContainer(android.content.Context ctx, ViewGroup content) {
        View existing = content.findViewWithTag(DIMMER_TAG);
        int color = resolveDimmerColor();
        if (color == 0) {
            if (existing != null) content.removeView(existing);
            return;
        }
        if (existing == null) {
            View scrim = new View(ctx);
            scrim.setTag(DIMMER_TAG);
            scrim.setClickable(false);
            scrim.setFocusable(false);
            scrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            scrim.setBackgroundColor(color);
            content.addView(scrim, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(color);
            existing.bringToFront();
        }
    }

    public static void removeFloatingPill(Activity activity) {
        if (activity == null) return;
        try {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            View existing = content.findViewWithTag(PILL_TAG);
            if (existing != null) content.removeView(existing);
        } catch (Throwable ignored) {}
    }

    public static void applyFloatingPill(Activity activity) {
        if (activity instanceof FacebookSettingsActivity) return;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        View existing = content.findViewWithTag(PILL_TAG);
        boolean show = FacebookSettings.isFeatureActive(FacebookPatchFeature.FLOATING_PILL_BACK_GUARD)
                && !FacebookAppLock.isCurrentlyLocked();
        if (!show) {
            if (existing != null) content.removeView(existing);
            return;
        }
        if (existing != null) {
            existing.bringToFront();
            return;
        }

        float d = activity.getResources().getDisplayMetrics().density;
        int initW = activity.getResources().getDisplayMetrics().widthPixels;
        int initH = activity.getResources().getDisplayMetrics().heightPixels;
        int pillW = Math.round(50 * d);
        int pillH = Math.round(30 * d);
        int margin = Math.round(10 * d);

        TextView pill = new TextView(activity);
        pill.setTag(PILL_TAG);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette pal = AuroraTokens.resolve(activity, cfg, FacebookSettingsDialog.facebookBrandSpec(activity));
        pill.setBackground(AuroraGraphics.makeGlassCard(activity, pal, true, false, 0));
        pill.setElevation(Math.round(8 * d));
        pill.setAlpha(0.88f);

        int defX = Math.max(margin, initW - pillW - margin);
        int defY = Math.max(Math.round(88 * d), Math.round(initH * 0.28f));
        int savedX = clamp(FacebookSettings.getPillX(defX), margin, Math.max(margin, initW - pillW - margin));
        int savedY = clamp(FacebookSettings.getPillY(defY), Math.round(48 * d), Math.max(Math.round(48 * d), initH - pillH - Math.round(88 * d)));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(pillW, pillH);
        lp.leftMargin = savedX;
        lp.topMargin = savedY;

        final float[] down = new float[4];
        final boolean[] moved = new boolean[1];
        pill.setOnTouchListener((v, ev) -> {
            int curW = content.getWidth() > 0 ? content.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
            int curH = content.getHeight() > 0 ? content.getHeight() : activity.getResources().getDisplayMetrics().heightPixels;
            FrameLayout.LayoutParams curLp = (FrameLayout.LayoutParams) v.getLayoutParams();
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                down[0] = ev.getRawX();
                down[1] = ev.getRawY();
                down[2] = curLp.leftMargin;
                down[3] = curLp.topMargin;
                moved[0] = false;
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                float dx = ev.getRawX() - down[0];
                float dy = ev.getRawY() - down[1];
                if (Math.hypot(dx, dy) > 8 * d) moved[0] = true;
                if (moved[0]) {
                    curLp.leftMargin = clamp(Math.round(down[2] + dx), margin, Math.max(margin, curW - pillW - margin));
                    curLp.topMargin = clamp(Math.round(down[3] + dy), Math.round(48 * d), Math.max(Math.round(48 * d), curH - pillH - Math.round(88 * d)));
                    v.setLayoutParams(curLp);
                }
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (!moved[0] && action == MotionEvent.ACTION_UP) {
                    FacebookRuntime.openSettingsHub(activity);
                } else {
                    int snapX = (curLp.leftMargin + pillW / 2 < curW / 2) ? margin : Math.max(margin, curW - pillW - margin);
                    curLp.leftMargin = snapX;
                    v.setLayoutParams(curLp);
                    FacebookSettings.setPillPosition(snapX, curLp.topMargin);
                }
                return true;
            }
            return false;
        });

        content.addView(pill, lp);
        pill.bringToFront();
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
