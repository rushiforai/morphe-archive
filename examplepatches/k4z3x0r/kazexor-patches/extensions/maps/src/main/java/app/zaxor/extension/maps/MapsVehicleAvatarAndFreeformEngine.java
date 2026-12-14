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
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * 100% clean-room KazeXor Universal Navigation Vehicle Avatar, Smooth Tunnel Arrow,
 * Freeform Floating Maps Window Launcher, and Live Battery + Speed-Limit Status Strip.
 */
public final class MapsVehicleAvatarAndFreeformEngine {

    public static final int AVATAR_STOCK = 0;
    public static final int AVATAR_CLASSIC_ARROW = 1;
    public static final int AVATAR_SPORT_COUPE = 2;
    public static final int AVATAR_MOTO_GP = 3;
    public static final int AVATAR_DITTO_BLOB = 4;

    private static final String TAG_STATUS_STRIP = "zaxor_maps_status_strip";
    private static final String TAG_VEHICLE_AVATAR = "zaxor_maps_vehicle_avatar";

    private static volatile float smoothedHeadingDeg = 0f;
    private static volatile boolean hasHeading = false;
    private static volatile long lastTunnelPulseMs = 0L;

    private MapsVehicleAvatarAndFreeformEngine() {}

    public static int clampAvatarMode(int mode) {
        if (mode < AVATAR_STOCK || mode > AVATAR_DITTO_BLOB) return AVATAR_STOCK;
        return mode;
    }

    public static String avatarLabel(int mode, boolean vi) {
        switch (clampAvatarMode(mode)) {
            case AVATAR_CLASSIC_ARROW:
                return vi ? "Mũi tên siêu mượt (Smooth Arrow)" : "Smooth Vector Arrow";
            case AVATAR_SPORT_COUPE:
                return vi ? "Xe thể thao Coupe (Mọi chế độ)" : "Sport Coupe (All Travel Modes)";
            case AVATAR_MOTO_GP:
                return vi ? "Mô-tô / Xe máy (Two-Wheeler)" : "Moto GP (Two-Wheeler Avatar)";
            case AVATAR_DITTO_BLOB:
                return vi ? "Ditto Biến Hình (Custom Avatar)" : "Ditto Vehicle Avatar";
            default:
                return vi ? "Mặc định Google Maps" : "Stock Maps Cursor";
        }
    }

    /**
     * Shortest-arc 360-degree exponential moving average heading smoother for 60/120Hz arrow rendering.
     */
    public static float smoothHeadingDeg(float prevDeg, float nextDeg, float alpha) {
        float a = Math.max(0.05f, Math.min(1.0f, alpha));
        float delta = ((nextDeg - prevDeg + 540f) % 360f) - 180f;
        float result = (prevDeg + a * delta) % 360f;
        return result < 0f ? result + 360f : result;
    }

    /**
     * Smooth sinusoidal rhythm alpha [0.45..1.0] for tunnel dead-reckoning arrow pulse.
     */
    public static float computeTunnelRhythmAlpha(long elapsedMs) {
        double phase = (elapsedMs % 1600L) / 1600.0 * (2.0 * Math.PI);
        return (float) (0.725 + 0.275 * Math.sin(phase));
    }

    public static float updateLiveHeading(float rawBearingDeg, boolean smoothEnabled) {
        if (!hasHeading || !smoothEnabled) {
            smoothedHeadingDeg = ((rawBearingDeg % 360f) + 360f) % 360f;
            hasHeading = true;
            return smoothedHeadingDeg;
        }
        smoothedHeadingDeg = smoothHeadingDeg(smoothedHeadingDeg, rawBearingDeg, 0.28f);
        return smoothedHeadingDeg;
    }

    public static String formatBatteryPill(int pct, boolean charging) {
        int clamped = Math.max(0, Math.min(100, pct));
        return (charging ? "⚡" : "🔋") + clamped + "%";
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()) {
            removeOverlays(activity);
            return;
        }
        if (ZaxorMapsPrefs.hybridAndStatusPatched()
                && (ZaxorMapsPrefs.SHOW_BATTERY_ICON || ZaxorMapsPrefs.FORCE_SPEED_LIMIT_BADGE)) {
            attachStatusStrip(activity);
        } else {
            removeByTag(activity, TAG_STATUS_STRIP);
        }
        if (ZaxorMapsPrefs.vehicleAvatarPatched()
                && (ZaxorMapsPrefs.NAV_VEHICLE_AVATAR != AVATAR_STOCK || ZaxorMapsPrefs.TUNNEL_ARROW_RHYTHM)) {
            attachVehiclePreviewBadge(activity);
        } else {
            removeByTag(activity, TAG_VEHICLE_AVATAR);
        }
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeOverlays(activity);
    }

    private static void removeOverlays(Activity activity) {
        removeByTag(activity, TAG_STATUS_STRIP);
        removeByTag(activity, TAG_VEHICLE_AVATAR);
    }

    private static void removeByTag(Activity activity, String tag) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(tag);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static void attachStatusStrip(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeByTag(activity, TAG_STATUS_STRIP);

            LinearLayout strip = new LinearLayout(activity);
            strip.setTag(TAG_STATUS_STRIP);
            strip.setOrientation(LinearLayout.HORIZONTAL);
            strip.setGravity(Gravity.CENTER_VERTICAL);

            if (ZaxorMapsPrefs.SHOW_BATTERY_ICON) {
                Intent bat = activity.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                int level = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) : -1;
                int scale = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100) : 100;
                int status = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1) : -1;
                int pct = (level >= 0 && scale > 0) ? Math.round((level * 100f) / scale) : 0;
                boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
                TextView batTv = new TextView(activity);
                batTv.setText(formatBatteryPill(pct, charging));
                batTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                batTv.setTypeface(Typeface.DEFAULT_BOLD);
                batTv.setTextColor(pct <= 15 && !charging ? 0xFFFF6B6B : Color.WHITE);
                batTv.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 8), dp(activity, 4));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xD80F172A);
                bg.setCornerRadius(dp(activity, 12));
                bg.setStroke(dp(activity, 1), 0x8038BDF8);
                batTv.setBackground(bg);
                strip.addView(batTv);
                ZaxorMapsPrefs.recordHit("status.battery_icon");
            }

            if (ZaxorMapsPrefs.FORCE_SPEED_LIMIT_BADGE) {
                int limit = ZaxorMapsPrefs.SPEED_ALERT_KMH > 0 ? ZaxorMapsPrefs.SPEED_ALERT_KMH : 60;
                TextView sign = new TextView(activity);
                sign.setText(String.valueOf(limit));
                sign.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                sign.setTypeface(Typeface.DEFAULT_BOLD);
                sign.setTextColor(0xFF111827);
                sign.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(Color.WHITE);
                circle.setStroke(dp(activity, 3), 0xFFDC2626);
                sign.setBackground(circle);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 34));
                slp.leftMargin = dp(activity, 6);
                strip.addView(sign, slp);
                ZaxorMapsPrefs.recordHit("status.speed_limit_sign");
            }

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(activity, 110);
            lp.rightMargin = dp(activity, 12);
            root.addView(strip, lp);
        } catch (Throwable ignored) {}
    }

    private static void attachVehiclePreviewBadge(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeByTag(activity, TAG_VEHICLE_AVATAR);

            VehicleAvatarView avatarView = new VehicleAvatarView(activity, ZaxorMapsPrefs.NAV_VEHICLE_AVATAR);
            avatarView.setTag(TAG_VEHICLE_AVATAR);
            if (ZaxorMapsPrefs.TUNNEL_ARROW_RHYTHM) {
                lastTunnelPulseMs = SystemClock.uptimeMillis();
                avatarView.setAlpha(computeTunnelRhythmAlpha(lastTunnelPulseMs));
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(activity, 36), dp(activity, 36));
            lp.gravity = Gravity.BOTTOM | Gravity.START;
            lp.leftMargin = dp(activity, 12);
            lp.bottomMargin = dp(activity, 168);
            root.addView(avatarView, lp);
            ZaxorMapsPrefs.recordHit("vehicle.avatar_active");
        } catch (Throwable ignored) {}
    }

    /**
     * Launches Google Maps in Android Freeform floating window mode (API 24+ safe).
     */
    public static boolean launchFreeformWindow(Activity activity) {
        if (activity == null) return false;
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
            if (launch == null) return false;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT
                    | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int w = Math.round(dm.widthPixels * 0.72f);
            int h = Math.round(dm.heightPixels * 0.48f);
            int left = (dm.widthPixels - w) / 2;
            int top = Math.round(dm.heightPixels * 0.12f);
            ActivityOptions opts = ActivityOptions.makeBasic();
            if (Build.VERSION.SDK_INT >= 24) {
                opts.setLaunchBounds(new Rect(left, top, left + w, top + h));
            }
            activity.startActivity(launch, opts.toBundle());
            ZaxorMapsPrefs.recordHit("freeform.launched");
            return true;
        } catch (Throwable t) {
            Toast.makeText(activity,
                    MapsI18n.isVietnamese(activity)
                            ? "Bật 'Cho phép cửa sổ tự do (Freeform)' trong Tùy chọn nhà phát triển để mở Maps nổi"
                            : "Enable 'Freeform windows' in Developer Options to float Maps",
                    Toast.LENGTH_LONG).show();
            return false;
        }
    }

    public static void showVehicleAvatarDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        String[] items = new String[]{
                avatarLabel(AVATAR_STOCK, vi),
                avatarLabel(AVATAR_CLASSIC_ARROW, vi),
                avatarLabel(AVATAR_SPORT_COUPE, vi),
                avatarLabel(AVATAR_MOTO_GP, vi),
                avatarLabel(AVATAR_DITTO_BLOB, vi)
        };
        int cur = clampAvatarMode(ZaxorMapsPrefs.NAV_VEHICLE_AVATAR);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Biểu tượng Xe dẫn đường (Mọi chế độ)" : "Navigation Vehicle Avatar (All Modes)")
                .setSingleChoiceItems(items, cur, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_NAV_VEHICLE_AVATAR, clampAvatarMode(which));
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static final class VehicleAvatarView extends View {
        private final int mode;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        VehicleAvatarView(Context ctx, int mode) {
            super(ctx);
            this.mode = clampAvatarMode(mode);
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(3f);
            strokePaint.setColor(Color.WHITE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = Math.min(cx, cy) - 4f;
            if (mode == AVATAR_DITTO_BLOB) {
                fillPaint.setColor(0xFFD88CE8);
                canvas.drawCircle(cx, cy, r * 0.85f, fillPaint);
                canvas.drawCircle(cx, cy, r * 0.85f, strokePaint);
                fillPaint.setColor(0xFF1F122B);
                canvas.drawCircle(cx - r * 0.25f, cy - r * 0.12f, 2.5f, fillPaint);
                canvas.drawCircle(cx + r * 0.25f, cy - r * 0.12f, 2.5f, fillPaint);
            } else if (mode == AVATAR_MOTO_GP) {
                fillPaint.setColor(0xFFEF4444);
                canvas.drawRoundRect(cx - r * 0.42f, cy - r * 0.85f, cx + r * 0.42f, cy + r * 0.85f, r * 0.4f, r * 0.4f, fillPaint);
                canvas.drawRoundRect(cx - r * 0.42f, cy - r * 0.85f, cx + r * 0.42f, cy + r * 0.85f, r * 0.4f, r * 0.4f, strokePaint);
            } else if (mode == AVATAR_SPORT_COUPE) {
                fillPaint.setColor(0xFF14B8A6);
                canvas.drawRoundRect(cx - r * 0.58f, cy - r * 0.85f, cx + r * 0.58f, cy + r * 0.85f, r * 0.35f, r * 0.35f, fillPaint);
                canvas.drawRoundRect(cx - r * 0.58f, cy - r * 0.85f, cx + r * 0.58f, cy + r * 0.85f, r * 0.35f, r * 0.35f, strokePaint);
            } else {
                fillPaint.setColor(0xFF2563EB);
                Path p = new Path();
                p.moveTo(cx, cy - r);
                p.lineTo(cx + r * 0.8f, cy + r * 0.8f);
                p.lineTo(cx, cy + r * 0.42f);
                p.lineTo(cx - r * 0.8f, cy + r * 0.8f);
                p.close();
                canvas.drawPath(p, fillPaint);
                canvas.drawPath(p, strokePaint);
            }
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
