/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * 100% clean-room KazeXor UI declutter, multi-touch pinch zoom controls,
 * review-badge helper, and diagnostic log exporter for Google Maps.
 *
 * <p>Operates strictly via standard Android {@link ViewGroup} traversal and
 * {@link MotionEvent} synthesis without relying on obfuscated Maps classes or hex IDs.
 */
public final class MapsViewDeclutterAndZoomEngine {

    private static final String TAG_ZOOM_CLUSTER = "zaxor_maps_zoom_cluster";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> LISTENERS =
            new WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener>();
    private static WeakReference<Activity> lastActivity = new WeakReference<Activity>(null);

    // Speed-Adaptive Auto-Zoom & 3D Tilt state (FR-MAP-02)
    public static final int SPEED_BAND_UNKNOWN = 0;
    public static final int SPEED_BAND_CITY = 1;
    public static final int SPEED_BAND_HIGHWAY = 2;
    private static final long AUTO_ZOOM_COOLDOWN_MS = 12_000L;
    private static volatile int currentSpeedBand = SPEED_BAND_UNKNOWN;
    private static volatile long lastAutoZoomElapsedMs = 0L;

    public enum SpeedAutoZoomAction {
        NONE,
        ZOOM_IN_AND_TILT_3D,
        ZOOM_OUT_AND_FLATTEN
    }

    /** Pure-JVM state transition with hysteresis (+8 km/h) and cooldown (12s) for unit tests & GPS fixes. */
    public static SpeedAutoZoomAction evaluateSpeedAutoZoom(
            float speedKmh, int cityMaxKmh, long nowElapsedMs) {
        if (speedKmh < 8f) return SpeedAutoZoomAction.NONE;
        if (lastAutoZoomElapsedMs > 0L && (nowElapsedMs - lastAutoZoomElapsedMs) < AUTO_ZOOM_COOLDOWN_MS) {
            return SpeedAutoZoomAction.NONE;
        }
        int cityLimit = Math.max(20, Math.min(80, cityMaxKmh));
        int highwayLimit = cityLimit + 30; // e.g. 50 km/h city -> 80 km/h highway
        if (speedKmh <= cityLimit && currentSpeedBand != SPEED_BAND_CITY) {
            currentSpeedBand = SPEED_BAND_CITY;
            lastAutoZoomElapsedMs = nowElapsedMs;
            return SpeedAutoZoomAction.ZOOM_IN_AND_TILT_3D;
        }
        if (speedKmh >= highwayLimit && currentSpeedBand != SPEED_BAND_HIGHWAY) {
            currentSpeedBand = SPEED_BAND_HIGHWAY;
            lastAutoZoomElapsedMs = nowElapsedMs;
            return SpeedAutoZoomAction.ZOOM_OUT_AND_FLATTEN;
        }
        return SpeedAutoZoomAction.NONE;
    }

    static void resetSpeedAutoZoomForTests() {
        currentSpeedBand = SPEED_BAND_UNKNOWN;
        lastAutoZoomElapsedMs = 0L;
    }

    /** Called by MapsLiveHud on live GPS fix updates (FR-MAP-02). */
    public static void onLocationFix(final Activity activity, android.location.Location loc) {
        if (activity == null || loc == null || !loc.hasSpeed()) return;
        if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.navZoomControlsPatched()
                || !ZaxorMapsPrefs.SPEED_AUTO_ZOOM_TILT) {
            return;
        }
        float kmh = Math.max(0f, loc.getSpeed() * 3.6f);
        final SpeedAutoZoomAction action = evaluateSpeedAutoZoom(
                kmh, ZaxorMapsPrefs.SPEED_AUTO_ZOOM_CITY_KMH, SystemClock.elapsedRealtime());
        if (action == SpeedAutoZoomAction.NONE) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (action == SpeedAutoZoomAction.ZOOM_IN_AND_TILT_3D) {
                    performSyntheticPinch(activity, true);
                    MAIN.postDelayed(new Runnable() {
                        @Override public void run() { performSyntheticTilt(activity, true); }
                    }, 220L);
                    ZaxorMapsPrefs.recordHit("zoom.speed_auto_city");
                } else if (action == SpeedAutoZoomAction.ZOOM_OUT_AND_FLATTEN) {
                    performSyntheticPinch(activity, false);
                    MAIN.postDelayed(new Runnable() {
                        @Override public void run() { performSyntheticTilt(activity, false); }
                    }, 220L);
                    ZaxorMapsPrefs.recordHit("zoom.speed_auto_highway");
                }
            }
        });
    }

    private MapsViewDeclutterAndZoomEngine() {}

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        lastActivity = new WeakReference<Activity>(activity);
        if (ZaxorMapsPrefs.isMasterPaused()) {
            removeZoomOverlay(activity);
            return;
        }
        if (ZaxorMapsPrefs.navZoomControlsPatched() && ZaxorMapsPrefs.NAV_ZOOM_CONTROLS) {
            attachZoomOverlay(activity);
        } else {
            removeZoomOverlay(activity);
        }
        boolean declutterNeeded = (ZaxorMapsPrefs.declutterUiPatched()
                && (ZaxorMapsPrefs.HIDE_ADS_CLUTTER || ZaxorMapsPrefs.HIDE_SIGNIN_PROMPTS
                        || ZaxorMapsPrefs.TRIM_ACCOUNT_MENU))
                || MapsMapUiTweaks.shouldDisableSurveys()
                || MapsUpdateGuard.shouldBlockUpdates();
        if (declutterNeeded) {
            installLayoutDeclutter(activity);
            runDeclutterPass(activity);
        }
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeLayoutDeclutter(activity);
    }

    private static void installLayoutDeclutter(final Activity activity) {
        try {
            if (LISTENERS.containsKey(activity)) return;
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;
            ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
                private long lastPassMs = 0L;

                @Override
                public void onGlobalLayout() {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastPassMs < 350L) return;
                    lastPassMs = now;
                    runDeclutterPass(activity);
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            LISTENERS.put(activity, listener);
        } catch (Throwable ignored) {}
    }

    private static void removeLayoutDeclutter(Activity activity) {
        try {
            ViewTreeObserver.OnGlobalLayoutListener listener = LISTENERS.remove(activity);
            if (listener == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (decor != null && decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().removeOnGlobalLayoutListener(listener);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Walks standard Android View hierarchy using semantic text/contentDescription matching
     * to hide sponsored ad cards, AI promo chips, and sign-in nags cleanly.
     */
    public static int runDeclutterPass(Activity activity) {
        if (activity == null || ZaxorMapsPrefs.isMasterPaused()) return 0;
        if (!ZaxorMapsPrefs.declutterUiPatched()
                && !ZaxorMapsPrefs.disableSurveysPatched()
                && !ZaxorMapsPrefs.updateBypassPatched()) {
            return 0;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return 0;
        int hidden = scanAndDeclutter(decor, 0);
        if (hidden > 0) {
            ZaxorMapsPrefs.recordHit("ui.decluttered");
        }
        return hidden;
    }

    private static int scanAndDeclutter(View view, int depth) {
        if (view == null || depth > 18 || view.getVisibility() == View.GONE) return 0;
        Object tag = view.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return 0;

        int hidden = 0;
        if (view instanceof TextView) {
            CharSequence txt = ((TextView) view).getText();
            CharSequence desc = view.getContentDescription();
            String combined = ((txt != null ? txt.toString() : "") + " " + (desc != null ? desc.toString() : ""))
                    .trim()
                    .toLowerCase(Locale.ROOT);
            if (shouldHideSemanticText(combined)) {
                View target = resolveHideTarget(view);
                if (target != null && target.getVisibility() != View.GONE) {
                    target.setVisibility(View.GONE);
                    hidden++;
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                hidden += scanAndDeclutter(vg.getChildAt(i), depth + 1);
            }
        }
        return hidden;
    }

    static boolean shouldHideSemanticText(String lower) {
        if (lower == null || lower.isEmpty()) return false;
        if (ZaxorMapsPrefs.declutterUiPatched() && ZaxorMapsPrefs.HIDE_ADS_CLUTTER) {
            if ("sponsored".equals(lower) || "ad".equals(lower) || "quảng cáo".equals(lower)
                    || "được tài trợ".equals(lower) || lower.contains("ask maps")
                    || lower.contains("try ask maps")) {
                return true;
            }
        }
        if (ZaxorMapsPrefs.declutterUiPatched() && ZaxorMapsPrefs.HIDE_SIGNIN_PROMPTS) {
            if (lower.equals("sign in") || lower.equals("đăng nhập")
                    || lower.contains("sign in to google")
                    || lower.contains("đăng nhập vào google")
                    || lower.contains("turn on timeline")
                    || lower.contains("get the most out of maps")) {
                return true;
            }
        }
        if (ZaxorMapsPrefs.declutterUiPatched() && ZaxorMapsPrefs.TRIM_ACCOUNT_MENU) {
            if (lower.contains("manage your google account")
                    || lower.contains("quản lý tài khoản google")
                    || lower.contains("your data in maps")
                    || lower.contains("dữ liệu của bạn trong maps")) {
                return true;
            }
        }
        if (MapsMapUiTweaks.shouldDisableSurveys()) {
            if (lower.contains("how was your trip")
                    || lower.contains("rate your experience")
                    || lower.contains("shake to send feedback")
                    || lower.contains("đánh giá chuyến đi")
                    || lower.contains("lắc để gửi phản hồi")) {
                return true;
            }
        }
        if (MapsUpdateGuard.shouldBlockUpdates()) {
            if (lower.contains("update google maps")
                    || lower.contains("new version of google maps")
                    || lower.contains("cập nhật google maps")
                    || lower.contains("phiên bản mới của maps")) {
                return true;
            }
        }
        return false;
    }

    private static View resolveHideTarget(View leaf) {
        View cur = leaf;
        for (int i = 0; i < 3; i++) {
            if (!(cur.getParent() instanceof ViewGroup)) break;
            ViewGroup parent = (ViewGroup) cur.getParent();
            if (parent.getChildCount() <= 4 && parent.getHeight() > 0 && parent.getHeight() < dp(leaf.getContext(), 140)) {
                cur = parent;
            } else {
                break;
            }
        }
        return cur;
    }

    // -------------------------------------------------------------------------
    // Clean-Room Multi-Touch Pinch Zoom Synthesizer (+ / -)
    // -------------------------------------------------------------------------

    private static void attachZoomOverlay(final Activity activity) {
        try {
            if (activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            if (root.findViewWithTag(TAG_ZOOM_CLUSTER) != null) return;

            LinearLayout cluster = new LinearLayout(activity);
            cluster.setTag(TAG_ZOOM_CLUSTER);
            cluster.setOrientation(LinearLayout.VERTICAL);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xDD111827);
            bg.setCornerRadius(dp(activity, 14));
            bg.setStroke(dp(activity, 1), 0x6614B8A6);
            cluster.setBackground(bg);
            cluster.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            TextView plus = makeZoomButton(activity, "+");
            plus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    performSyntheticPinch(activity, true);
                }
            });

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    dp(activity, 44), dp(activity, 44));
            btnLp.gravity = Gravity.CENTER_HORIZONTAL;

            View divider = new View(activity);
            divider.setBackgroundColor(0x33FFFFFF);
            LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                    dp(activity, 28), dp(activity, 1));
            divLp.gravity = Gravity.CENTER_HORIZONTAL;
            divLp.setMargins(dp(activity, 4), dp(activity, 2), dp(activity, 4), dp(activity, 2));

            TextView minus = makeZoomButton(activity, "−");
            minus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    performSyntheticPinch(activity, false);
                }
            });

            cluster.addView(plus, btnLp);
            cluster.addView(divider, divLp);
            cluster.addView(minus, btnLp);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.END | Gravity.TOP;
            lp.rightMargin = dp(activity, 14);
            int screenH = activity.getResources().getDisplayMetrics().heightPixels;
            int savedPct = Math.max(18, Math.min(82, ZaxorMapsPrefs.ZOOM_CLUSTER_Y_PCT));
            lp.topMargin = Math.max(dp(activity, 120), Math.round(screenH * (savedPct / 100f)) - dp(activity, 50));

            // Drag handle so users on any screen ratio can slide +/- vertically out of the middle (MAP-02 polish).
            TextView grip = new TextView(activity);
            grip.setText("≡");
            grip.setTextColor(0x99FFFFFF);
            grip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            grip.setGravity(Gravity.CENTER);
            grip.setPadding(0, dp(activity, 2), 0, dp(activity, 2));
            grip.setOnTouchListener(new View.OnTouchListener() {
                private float downRawY;
                private int startTop;

                @Override
                public boolean onTouch(View v, MotionEvent ev) {
                    FrameLayout.LayoutParams curLp = (FrameLayout.LayoutParams) cluster.getLayoutParams();
                    int h = root.getHeight() > 0 ? root.getHeight() : screenH;
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downRawY = ev.getRawY();
                            startTop = curLp.topMargin;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            int next = Math.max(dp(activity, 96),
                                    Math.min(h - dp(activity, 170), startTop + Math.round(ev.getRawY() - downRawY)));
                            curLp.topMargin = next;
                            cluster.setLayoutParams(curLp);
                            return true;
                        case MotionEvent.ACTION_UP:
                            int pct = Math.max(18, Math.min(82, Math.round(((curLp.topMargin + dp(activity, 50)) * 100f) / Math.max(1, h))));
                            ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_ZOOM_CLUSTER_Y_PCT, pct);
                            return true;
                        default:
                            return false;
                    }
                }
            });
            cluster.addView(grip, 0, new LinearLayout.LayoutParams(dp(activity, 44), dp(activity, 20)));
            root.addView(cluster, lp);
        } catch (Throwable ignored) {}
    }

    private static void removeZoomOverlay(Activity activity) {
        try {
            if (activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            View existing = root.findViewWithTag(TAG_ZOOM_CLUSTER);
            if (existing != null) root.removeView(existing);
        } catch (Throwable ignored) {}
    }

    private static TextView makeZoomButton(Context ctx, String label) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setMinimumWidth(dp(ctx, 44));
        tv.setMinimumHeight(dp(ctx, 44));
        return tv;
    }

    /**
     * Synthesizes a smooth 2-finger pinch gesture on the center of the active window so
     * zooming works across all Google Maps versions without touching obfuscated map controllers.
     */
    public static void performSyntheticPinch(final Activity activity, final boolean zoomIn) {
        if (activity == null || activity.getWindow() == null) return;
        final View decor = activity.getWindow().getDecorView();
        final float cx = decor.getWidth() * 0.5f;
        final float cy = decor.getHeight() * 0.5f;
        if (cx <= 0f || cy <= 0f) return;

        final float startOffset = zoomIn ? dp(activity, 36) : dp(activity, 130);
        final float endOffset = zoomIn ? dp(activity, 145) : dp(activity, 30);
        final int steps = 8;
        final long baseTime = SystemClock.uptimeMillis();

        dispatchTwoFingerEvent(decor, baseTime, baseTime, MotionEvent.ACTION_DOWN, cx, cy - startOffset, cx, cy + startOffset, 1);
        dispatchTwoFingerEvent(decor, baseTime, baseTime + 10,
                MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                cx, cy - startOffset, cx, cy + startOffset, 2);

        for (int s = 1; s <= steps; s++) {
            final int step = s;
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    float t = step / (float) steps;
                    float cur = startOffset + (endOffset - startOffset) * t;
                    long now = baseTime + 15L + step * 16L;
                    dispatchTwoFingerEvent(decor, baseTime, now, MotionEvent.ACTION_MOVE,
                            cx, cy - cur, cx, cy + cur, 2);
                    if (step == steps) {
                        dispatchTwoFingerEvent(decor, baseTime, now + 8L,
                                MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                                cx, cy - cur, cx, cy + cur, 2);
                        dispatchTwoFingerEvent(decor, baseTime, now + 14L,
                                MotionEvent.ACTION_UP, cx, cy - cur, cx, cy + cur, 1);
                    }
                }
            }, s * 16L);
        }
        ZaxorMapsPrefs.recordHit(zoomIn ? "zoom.in" : "zoom.out");
    }

    /**
     * Synthesizes a smooth 2-finger parallel vertical drag gesture (Google Maps standard 3D tilt gesture)
     * so city-speed auto-tilt works across all Maps versions without touching obfuscated camera APIs.
     */
    public static void performSyntheticTilt(final Activity activity, final boolean tilt3d) {
        if (activity == null || activity.getWindow() == null) return;
        final View decor = activity.getWindow().getDecorView();
        final float cx = decor.getWidth() * 0.5f;
        final float cy = decor.getHeight() * 0.52f;
        if (cx <= 0f || cy <= 0f) return;

        final float halfGapX = dp(activity, 48);
        final float travelY = dp(activity, tilt3d ? -68 : 68); // 2-finger slide up = tilt 3D, slide down = flatten
        final int steps = 7;
        final long baseTime = SystemClock.uptimeMillis();

        dispatchTwoFingerEvent(decor, baseTime, baseTime, MotionEvent.ACTION_DOWN,
                cx - halfGapX, cy, cx + halfGapX, cy, 1);
        dispatchTwoFingerEvent(decor, baseTime, baseTime + 10,
                MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                cx - halfGapX, cy, cx + halfGapX, cy, 2);

        for (int s = 1; s <= steps; s++) {
            final int step = s;
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    float y = cy + travelY * (step / (float) steps);
                    long now = baseTime + 15L + step * 16L;
                    dispatchTwoFingerEvent(decor, baseTime, now, MotionEvent.ACTION_MOVE,
                            cx - halfGapX, y, cx + halfGapX, y, 2);
                    if (step == steps) {
                        dispatchTwoFingerEvent(decor, baseTime, now + 8L,
                                MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                                cx - halfGapX, y, cx + halfGapX, y, 2);
                        dispatchTwoFingerEvent(decor, baseTime, now + 14L,
                                MotionEvent.ACTION_UP, cx - halfGapX, y, cx + halfGapX, y, 1);
                    }
                }
            }, s * 16L);
        }
        ZaxorMapsPrefs.recordHit(tilt3d ? "zoom.tilt_3d" : "zoom.tilt_flat");
    }

    private static void dispatchTwoFingerEvent(
            View target, long downTime, long eventTime, int action,
            float x0, float y0, float x1, float y1, int count) {
        try {
            MotionEvent.PointerProperties[] props = new MotionEvent.PointerProperties[count];
            MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[count];
            for (int i = 0; i < count; i++) {
                props[i] = new MotionEvent.PointerProperties();
                props[i].id = i;
                props[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
                coords[i] = new MotionEvent.PointerCoords();
                coords[i].x = i == 0 ? x0 : x1;
                coords[i].y = i == 0 ? y0 : y1;
                coords[i].pressure = 1.0f;
                coords[i].size = 1.0f;
            }
            MotionEvent ev = MotionEvent.obtain(downTime, eventTime, action, count, props, coords,
                    0, 0, 1.0f, 1.0f, 0, 0, 0, 0);
            target.dispatchTouchEvent(ev);
            ev.recycle();
        } catch (Throwable ignored) {}
    }

    // -------------------------------------------------------------------------
    // Clean-Room Debug Log Export
    // -------------------------------------------------------------------------

    public static File exportDebugSnapshot(Context ctx) {
        if (ctx == null) return null;
        try {
            File dir = ctx.getExternalFilesDir("zaxor_logs");
            if (dir == null) dir = new File(ctx.getFilesDir(), "zaxor_logs");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "maps_x0r_diag_" + System.currentTimeMillis() + ".txt");
            String report = ZaxorMapsPrefs.buildDiagnosticReport(ctx);
            FileOutputStream fos = new FileOutputStream(out);
            try {
                fos.write(report.getBytes(StandardCharsets.UTF_8));
            } finally {
                fos.close();
            }
            Toast.makeText(ctx,
                    MapsI18n.t(ctx, "Đã xuất nhật ký: ", "Exported diagnostic log: ") + out.getName(),
                    Toast.LENGTH_SHORT).show();
            ZaxorMapsPrefs.recordHit("debug.export");
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Activity getLastActivity() {
        return lastActivity.get();
    }

    private static int dp(Context ctx, int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }
}
