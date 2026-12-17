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
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * 100% original KazeXor Real-Time G-Force Friction Circle, Motorbike/Car Lean-Angle Meter,
 * Eco-Smoothness Scorer, 0–60 / 0–100 km/h GPS Sprint Timer &amp; Hard-Impact Auto-SOS Guard.
 *
 * <p>Uses standard hardware accelerometers &amp; gravity sensors with zero extra Android
 * permissions. All telemetry stays strictly on-device in volatile ring buffers.
 */
public final class MapsCornerAndGForceTelemetryEngine {
    public static final float GRAVITY_MS2 = 9.80665f;
    public static final float HARSH_BRAKE_G = -0.45f;
    public static final float HARSH_ACCEL_G = 0.40f;
    public static final float SHARP_CORNER_G = 0.50f;
    public static final float IMPACT_THRESHOLD_G = 2.80f;
    private static final float IMPACT_MIN_PRE_SPEED_KMH = 20f;
    private static final int TRAIL_CAPACITY = 24;
    private static final long IMPACT_COOLDOWN_MS = 45_000L;

    public static final class SprintState {
        public static final int IDLE = 0;
        public static final int ARMED = 1;
        public static final int RUNNING = 2;
        public static final int FINISHED = 3;

        public int phase = IDLE;
        public long startNs = 0L;
        public float zeroTo60Sec = -1f;
        public float zeroTo100Sec = -1f;

        public void reset() {
            phase = IDLE;
            startNs = 0L;
            zeroTo60Sec = -1f;
            zeroTo100Sec = -1f;
        }
    }

    private static final Object LOCK = new Object();
    private static final float[] TRAIL_LAT = new float[TRAIL_CAPACITY];
    private static final float[] TRAIL_LON = new float[TRAIL_CAPACITY];
    private static int trailCursor = 0;
    private static int trailCount = 0;

    private static volatile float currentLatG = 0f;
    private static volatile float currentLonG = 0f;
    private static volatile float currentTotalG = 0f;
    private static volatile float peakTotalG = 0f;
    private static volatile float currentLeanDeg = 0f;
    private static volatile float peakLeftLeanDeg = 0f;
    private static volatile float peakRightLeanDeg = 0f;
    private static volatile float leanZeroOffsetDeg = 0f;
    private static volatile float smoothnessScore = 100f;
    private static volatile int harshEventCount = 0;
    private static volatile float recentGpsSpeedKmh = 0f;
    private static volatile long lastHarshEventMs = 0L;
    private static volatile long lastImpactPromptMs = 0L;
    private static final SprintState SPRINT = new SprintState();

    // Gravity low-pass fallback when TYPE_LINEAR_ACCELERATION is absent
    private static final float[] FALLBACK_GRAV = new float[3];
    private static boolean fallbackGravInit = false;

    private static SensorManager sensorManager;
    private static SensorEventListener sensorListener;
    private static boolean listening = false;
    private static WeakReference<Activity> hostActivity = new WeakReference<>(null);
    private static WeakReference<View> liveCanvasRef = new WeakReference<>(null);
    private static WeakReference<TextView> liveStatsRef = new WeakReference<>(null);

    private MapsCornerAndGForceTelemetryEngine() {}

    /** Computes total G-force magnitude from linear acceleration components (m/s^2). */
    public static float computeTotalG(float axMs2, float ayMs2, float azMs2) {
        double mag = Math.sqrt((double) axMs2 * axMs2 + (double) ayMs2 * ayMs2 + (double) azMs2 * azMs2);
        return (float) (mag / GRAVITY_MS2);
    }

    /** Computes roll/lean angle in degrees relative to a calibrated mount zero offset. */
    public static float computeLeanAngleDeg(float gx, float gy, float gz, float zeroOffsetDeg) {
        double denom = Math.sqrt((double) gy * gy + (double) gz * gz);
        if (denom < 1e-4) return 0f;
        double raw = Math.toDegrees(Math.atan2(gx, denom));
        float adj = (float) (raw - zeroOffsetDeg);
        return Math.max(-65f, Math.min(65f, adj));
    }

    /** Updates eco-smoothness score [0..100] from lateral/longitudinal G sample. */
    public static float updateSmoothnessScore(float currentScore, float latG, float lonG, boolean penalizeNow) {
        float score = Math.max(0f, Math.min(100f, currentScore));
        if (penalizeNow) {
            if (lonG < HARSH_BRAKE_G) score -= 4.5f;
            else if (lonG > HARSH_ACCEL_G) score -= 3.0f;
            else if (Math.abs(latG) > SHARP_CORNER_G) score -= 3.5f;
        } else if (Math.abs(latG) < 0.20f && Math.abs(lonG) < 0.20f) {
            score += 0.08f;
        }
        return Math.max(0f, Math.min(100f, score));
    }

    /** Pure deterministic GPS sprint stopwatch update (0-60 & 0-100 km/h). */
    public static void stepSprintTimer(SprintState state, float speedKmh, long nowNs) {
        if (state == null || Float.isNaN(speedKmh) || speedKmh < 0f) return;
        if (speedKmh < 2.0f) {
            if (state.phase != SprintState.ARMED) {
                state.phase = SprintState.ARMED;
                state.startNs = 0L;
            }
            return;
        }
        if (state.phase == SprintState.ARMED && speedKmh >= 3.0f) {
            state.phase = SprintState.RUNNING;
            state.startNs = nowNs;
            state.zeroTo60Sec = -1f;
            state.zeroTo100Sec = -1f;
            return;
        }
        if (state.phase == SprintState.RUNNING && state.startNs > 0L && nowNs >= state.startNs) {
            float elapsedSec = (nowNs - state.startNs) / 1_000_000_000f;
            if (elapsedSec > 45f) {
                state.phase = SprintState.IDLE;
                return;
            }
            if (state.zeroTo60Sec < 0f && speedKmh >= 60.0f) {
                state.zeroTo60Sec = elapsedSec;
            }
            if (state.zeroTo100Sec < 0f && speedKmh >= 100.0f) {
                state.zeroTo100Sec = elapsedSec;
                state.phase = SprintState.FINISHED;
            }
        }
    }

    /** Returns true if a severe G-force spike qualifies for Crash/Impact Auto-SOS prompt. */
    public static boolean isImpactSpike(float totalG, float preSpeedKmh) {
        return totalG >= IMPACT_THRESHOLD_G && preSpeedKmh >= IMPACT_MIN_PRE_SPEED_KMH;
    }

    public static void calibrateMountZero() {
        leanZeroOffsetDeg = leanZeroOffsetDeg + currentLeanDeg;
        currentLeanDeg = 0f;
        peakLeftLeanDeg = 0f;
        peakRightLeanDeg = 0f;
    }

    public static void resetSessionStats() {
        synchronized (LOCK) {
            trailCursor = 0;
            trailCount = 0;
            currentLatG = 0f;
            currentLonG = 0f;
            currentTotalG = 0f;
            peakTotalG = 0f;
            peakLeftLeanDeg = 0f;
            peakRightLeanDeg = 0f;
            smoothnessScore = 100f;
            harshEventCount = 0;
            SPRINT.reset();
        }
    }

    public static void onLocationFix(Location loc) {
        if (loc == null || !ZaxorMapsPrefs.gForceTelemetryPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        float speedKmh = loc.hasSpeed() ? Math.max(0f, loc.getSpeed() * 3.6f) : 0f;
        recentGpsSpeedKmh = speedKmh;
        synchronized (LOCK) {
            stepSprintTimer(SPRINT, speedKmh, SystemClock.elapsedRealtimeNanos());
        }
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        hostActivity = new WeakReference<>(activity);
        if (!ZaxorMapsPrefs.gForceTelemetryPatched() || ZaxorMapsPrefs.isMasterPaused()
                || (!ZaxorMapsPrefs.GFORCE_TELEMETRY_ENABLED && !ZaxorMapsPrefs.IMPACT_SOS_GUARD)) {
            stopSensors();
            return;
        }
        startSensors(activity);
    }

    public static void onActivityPause() {
        stopSensors();
    }

    private static synchronized void startSensors(Context ctx) {
        if (listening || ctx == null) return;
        Context app = ctx.getApplicationContext();
        SensorManager sm = (SensorManager) (app != null ? app : ctx).getSystemService(Context.SENSOR_SERVICE);
        if (sm == null) return;
        Sensor linAcc = sm.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
        Sensor rawAcc = linAcc == null ? sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
        Sensor grav = sm.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (linAcc == null && rawAcc == null && grav == null) return;

        sensorManager = sm;
        fallbackGravInit = false;
        sensorListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (event == null || event.values == null || event.values.length < 3) return;
                int type = event.sensor.getType();
                if (type == Sensor.TYPE_GRAVITY) {
                    float lean = computeLeanAngleDeg(event.values[0], event.values[1], event.values[2], leanZeroOffsetDeg);
                    currentLeanDeg = lean;
                    if (lean < peakLeftLeanDeg) peakLeftLeanDeg = lean;
                    if (lean > peakRightLeanDeg) peakRightLeanDeg = lean;
                    refreshLiveDialog();
                    return;
                }
                float ax = event.values[0];
                float ay = event.values[1];
                float az = event.values[2];
                if (type == Sensor.TYPE_ACCELEROMETER) {
                    if (!fallbackGravInit) {
                        FALLBACK_GRAV[0] = ax;
                        FALLBACK_GRAV[1] = ay;
                        FALLBACK_GRAV[2] = az;
                        fallbackGravInit = true;
                    }
                    final float alpha = 0.80f;
                    FALLBACK_GRAV[0] = alpha * FALLBACK_GRAV[0] + (1f - alpha) * ax;
                    FALLBACK_GRAV[1] = alpha * FALLBACK_GRAV[1] + (1f - alpha) * ay;
                    FALLBACK_GRAV[2] = alpha * FALLBACK_GRAV[2] + (1f - alpha) * az;
                    ax -= FALLBACK_GRAV[0];
                    ay -= FALLBACK_GRAV[1];
                    az -= FALLBACK_GRAV[2];
                }
                float latG = ax / GRAVITY_MS2;
                float lonG = ay / GRAVITY_MS2;
                float totalG = computeTotalG(ax, ay, az);
                ingestAccelerationSample(latG, lonG, totalG);
            }

            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };
        try {
            if (linAcc != null) sm.registerListener(sensorListener, linAcc, SensorManager.SENSOR_DELAY_UI);
            else if (rawAcc != null) sm.registerListener(sensorListener, rawAcc, SensorManager.SENSOR_DELAY_UI);
            if (grav != null) sm.registerListener(sensorListener, grav, SensorManager.SENSOR_DELAY_UI);
            listening = true;
            ZaxorMapsPrefs.recordHit("gforce.sensors_active");
        } catch (Throwable ignored) {
            stopSensors();
        }
    }

    static void ingestAccelerationSample(float latG, float lonG, float totalG) {
        long now = SystemClock.elapsedRealtime();
        boolean harsh = lonG < HARSH_BRAKE_G || lonG > HARSH_ACCEL_G || Math.abs(latG) > SHARP_CORNER_G;
        boolean countHarsh = harsh && (now - lastHarshEventMs >= 2500L);
        if (countHarsh) {
            lastHarshEventMs = now;
        }
        synchronized (LOCK) {
            currentLatG = latG;
            currentLonG = lonG;
            currentTotalG = totalG;
            if (totalG > peakTotalG) peakTotalG = totalG;
            TRAIL_LAT[trailCursor] = latG;
            TRAIL_LON[trailCursor] = lonG;
            trailCursor = (trailCursor + 1) % TRAIL_CAPACITY;
            if (trailCount < TRAIL_CAPACITY) trailCount++;
            if (countHarsh) harshEventCount++;
            smoothnessScore = updateSmoothnessScore(smoothnessScore, latG, lonG, countHarsh);
        }
        if (ZaxorMapsPrefs.IMPACT_SOS_GUARD && isImpactSpike(totalG, recentGpsSpeedKmh)
                && (now - lastImpactPromptMs >= IMPACT_COOLDOWN_MS)) {
            lastImpactPromptMs = now;
            triggerImpactCountdownDialog(totalG);
        }
        refreshLiveDialog();
    }

    private static synchronized void stopSensors() {
        if (!listening) return;
        listening = false;
        try {
            if (sensorManager != null && sensorListener != null) {
                sensorManager.unregisterListener(sensorListener);
            }
        } catch (Throwable ignored) {}
        sensorListener = null;
        sensorManager = null;
    }

    private static void triggerImpactCountdownDialog(final float peakG) {
        final Activity act = hostActivity.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        ZaxorMapsPrefs.recordHit("gforce.impact_alert");
        act.runOnUiThread(() -> {
            try {
                final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(act, "vi", "en"));
                final boolean[] cancelled = {false};
                final Handler handler = new Handler(Looper.getMainLooper());
                final int[] secondsLeft = {15};
                AlertDialog dlg = new AlertDialog.Builder(act)
                        .setTitle(vi ? "Phát hiện Va chạm Mạnh!" : "Severe Impact Detected!")
                        .setMessage(String.format(Locale.US,
                                vi ? "Cảm biến ghi nhận lực %.2fg. Tự động mở Thẻ Cấp cứu SOS sau 15 giây nếu không hủy."
                                        : "Sensor detected %.2fg impact. Opening Emergency SOS Card in 15s unless cancelled.",
                                peakG))
                        .setCancelable(false)
                        .setNegativeButton(vi ? "Tôi ổn — Hủy SOS" : "I'm OK — Cancel", (d, w) -> cancelled[0] = true)
                        .setPositiveButton(vi ? "Mở SOS Ngay" : "Open SOS Now", (d, w) -> {
                            cancelled[0] = true;
                            MapsSosCard.show(act, MapsLiveHud.resolveBestKnownLocation(act));
                        })
                        .create();
                MapsWindowSecurity.secureDialog(act, dlg);
                dlg.show();

                Runnable tick = new Runnable() {
                    @Override
                    public void run() {
                        if (cancelled[0] || !dlg.isShowing()) return;
                        secondsLeft[0]--;
                        if (secondsLeft[0] <= 0) {
                            try { dlg.dismiss(); } catch (Throwable ignored) {}
                            MapsSosCard.show(act, MapsLiveHud.resolveBestKnownLocation(act));
                        } else {
                            dlg.setMessage(String.format(Locale.US,
                                    vi ? "Cảm biến ghi nhận lực %.2fg. Tự động mở SOS sau %d giây..."
                                            : "Sensor detected %.2fg impact. Opening SOS in %ds...",
                                    peakG, secondsLeft[0]));
                            handler.postDelayed(this, 1000L);
                        }
                    }
                };
                handler.postDelayed(tick, 1000L);
            } catch (Throwable ignored) {}
        });
    }

    public static String hudBadge() {
        if (!ZaxorMapsPrefs.gForceTelemetryPatched() || !ZaxorMapsPrefs.GFORCE_TELEMETRY_ENABLED
                || ZaxorMapsPrefs.isMasterPaused()) {
            return "";
        }
        return String.format(Locale.US, "%.2fg %d\u00B0 ECO:%d",
                currentTotalG, Math.round(Math.abs(currentLeanDeg)), Math.round(smoothnessScore));
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        startSensors(activity);
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        final float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Math.round(14 * d);
        box.setPadding(pad, pad, pad, pad);

        FrictionCircleView circle = new FrictionCircleView(activity);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(Math.round(230 * d), Math.round(230 * d));
        clp.bottomMargin = Math.round(10 * d);
        box.addView(circle, clp);

        TextView stats = new TextView(activity);
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        stats.setText(formatStatsText(vi));
        box.addView(stats);

        liveCanvasRef = new WeakReference<>(circle);
        liveStatsRef = new WeakReference<>(stats);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "G-Force, Góc Nghiêng & Sprint Studio" : "G-Force, Lean-Angle & Sprint Studio")
                .setView(box)
                .setNeutralButton(vi ? "Đặt lại 0° (Calibrate)" : "Zero Mount (0°)", (dialog, which) -> {
                    calibrateMountZero();
                    Toast.makeText(activity,
                            vi ? "Đã hiệu chuẩn góc nghiêng 0°!" : "Mount lean angle calibrated to 0°!",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Reset Phiên" : "Reset Session", (dialog, which) -> resetSessionStats())
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }

    private static String formatStatsText(boolean vi) {
        String s60 = SPRINT.zeroTo60Sec > 0f ? String.format(Locale.US, "%.2fs", SPRINT.zeroTo60Sec) : "--";
        String s100 = SPRINT.zeroTo100Sec > 0f ? String.format(Locale.US, "%.2fs", SPRINT.zeroTo100Sec) : "--";
        boolean imp = ZaxorMapsPrefs.HUD_IMPERIAL;
        String sprintPair = imp ? "0–37 mph: %s · 0–62 mph: %s" : "0–60 km/h: %s · 0–100 km/h: %s";
        return String.format(Locale.US,
                vi ? ("Lực G hiện tại: %.2fg (Đỉnh: %.2fg)\nGóc nghiêng: %.1f° (Trái %.1f° / Phải %.1f°)\nĐiểm lái êm (Eco): %d/100 (Phanh/Vào cua gắt: %d)\nSprint GPS: " + sprintPair)
                        : ("Live G-Force: %.2fg (Peak: %.2fg)\nLean Angle: %.1f° (L %.1f° / R %.1f°)\nSmoothness Eco-Score: %d/100 (Harsh events: %d)\nGPS Sprint: " + sprintPair),
                currentTotalG, peakTotalG,
                currentLeanDeg, Math.abs(peakLeftLeanDeg), Math.abs(peakRightLeanDeg),
                Math.round(smoothnessScore), harshEventCount, s60, s100);
    }

    private static void refreshLiveDialog() {
        View c = liveCanvasRef.get();
        TextView tv = liveStatsRef.get();
        if (c == null && tv == null) return;
        Activity act = hostActivity.get();
        if (act == null || act.isFinishing()) return;
        act.runOnUiThread(() -> {
            if (c != null) c.invalidate();
            if (tv != null) {
                boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(act, "vi", "en"));
                tv.setText(formatStatsText(vi));
            }
        });
    }

    private static final class FrictionCircleView extends View {
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        FrictionCircleView(Context context) {
            super(context);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setColor(0xFF334155);
            ringPaint.setStrokeWidth(2.5f);

            axisPaint.setColor(0xFF475569);
            axisPaint.setStrokeWidth(1.5f);

            trailPaint.setColor(0x8838BDF8);
            dotPaint.setColor(0xFF14B8A6);

            textPaint.setColor(0xFF94A3B8);
            textPaint.setTextSize(26f);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF0B1120);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float maxR = Math.min(cx, cy) - 18f;
            if (maxR <= 10f) return;

            // Concentric 0.5g, 1.0g, 1.5g rings
            canvas.drawCircle(cx, cy, maxR * 0.333f, ringPaint);
            canvas.drawCircle(cx, cy, maxR * 0.666f, ringPaint);
            canvas.drawCircle(cx, cy, maxR, ringPaint);
            canvas.drawLine(cx - maxR, cy, cx + maxR, cy, axisPaint);
            canvas.drawLine(cx, cy - maxR, cx, cy + maxR, axisPaint);
            canvas.drawText("1.5g", cx, cy - maxR + 28f, textPaint);

            synchronized (LOCK) {
                for (int i = 0; i < trailCount; i++) {
                    float px = cx + Math.max(-1.5f, Math.min(1.5f, TRAIL_LAT[i])) / 1.5f * maxR;
                    float py = cy - Math.max(-1.5f, Math.min(1.5f, TRAIL_LON[i])) / 1.5f * maxR;
                    canvas.drawCircle(px, py, 5f, trailPaint);
                }
                float dx = cx + Math.max(-1.5f, Math.min(1.5f, currentLatG)) / 1.5f * maxR;
                float dy = cy - Math.max(-1.5f, Math.min(1.5f, currentLonG)) / 1.5f * maxR;
                dotPaint.setColor(currentTotalG >= 0.65f ? 0xFFFF5252 : 0xFF14B8A6);
                canvas.drawCircle(dx, dy, 12f, dotPaint);
            }
        }
    }
}
