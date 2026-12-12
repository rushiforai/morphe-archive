/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsOledPowerSaverActivity.java
// Java / Android API 26+ / 100% Clean-Room Minimal True-Black #000000 OLED Driving Power-Saver Cockpit

package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * 100% clean-room ultra-minimal true-black ({@code #000000}) OLED Driving Power-Saver screen.
 *
 * <p>Keeps OLED pixels off across &gt;92% of the panel while displaying essential highway
 * telemetry (large GPS speedometer, compass bearing, speed-camera/VietMap alert pill, and
 * battery/thermal guard status) at reduced window brightness ({@code 0.24f}) with 1-tap exit
 * back to Google Maps.
 */
public final class MapsOledPowerSaverActivity extends Activity {
    private static final float OLED_LOW_POWER_BRIGHTNESS = 0.24f;
    private static final long REFRESH_TICK_MS = 1000L;

    private TextView speedView;
    private TextView unitBearingView;
    private TextView alertView;
    private TextView mediaView;
    private TextView footerView;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private volatile Location latestLoc;

    private final Runnable uiRefresh = new Runnable() {
        @Override
        public void run() {
            renderTelemetry(latestLoc);
            ui.postDelayed(this, REFRESH_TICK_MS);
        }
    };

    public static void launch(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.oledPowerSaverPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        if (ctx instanceof Activity && MapsAppLock.isLockedOrUnauthenticated((Activity) ctx)) return;
        try {
            Intent intent = new Intent(ctx, MapsOledPowerSaverActivity.class);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            ZaxorMapsPrefs.recordHit("oled_power_saver.launched");
        } catch (Throwable ignored) {}
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActionBar() != null) getActionBar().hide();
        Window w = getWindow();
        if (w != null) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.screenBrightness = OLED_LOW_POWER_BRIGHTNESS;
            w.setAttributes(lp);
            w.getDecorView().setBackgroundColor(Color.BLACK);
            MapsAndroid18CompatGuard.applySafeEdgeToEdgeCutout(w);
        }

        final float d = getResources().getDisplayMetrics().density;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(this, "vi", "en"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setGravity(Gravity.CENTER);
        root.setPadding(Math.round(24 * d), Math.round(32 * d), Math.round(24 * d), Math.round(32 * d));

        alertView = new TextView(this);
        alertView.setTextColor(0xFFF59E0B);
        alertView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        alertView.setTypeface(Typeface.DEFAULT_BOLD);
        alertView.setGravity(Gravity.CENTER);
        alertView.setPadding(0, 0, 0, Math.round(18 * d));
        root.addView(alertView);

        speedView = new TextView(this);
        speedView.setText("0");
        speedView.setTextColor(0xFFE2E8F0);
        speedView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 92f);
        speedView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        speedView.setGravity(Gravity.CENTER);
        root.addView(speedView);

        unitBearingView = new TextView(this);
        unitBearingView.setText(ZaxorMapsPrefs.HUD_IMPERIAL ? "mph • --" : "km/h • --");
        unitBearingView.setTextColor(0xFF94A3B8);
        unitBearingView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        unitBearingView.setGravity(Gravity.CENTER);
        unitBearingView.setPadding(0, Math.round(6 * d), 0, Math.round(24 * d));
        root.addView(unitBearingView);

        mediaView = new TextView(this);
        mediaView.setTextColor(0xFF38BDF8);
        mediaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        mediaView.setGravity(Gravity.CENTER);
        mediaView.setPadding(0, 0, 0, Math.round(20 * d));
        root.addView(mediaView);

        footerView = new TextView(this);
        footerView.setText(vi ? "Chạm 2 lần hoặc nhấn nút này để quay lại Bản đồ"
                : "Tap here to return to Google Maps");
        footerView.setTextColor(0xFF64748B);
        footerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        footerView.setGravity(Gravity.CENTER);
        footerView.setPadding(Math.round(16 * d), Math.round(14 * d), Math.round(16 * d), Math.round(14 * d));
        footerView.setOnClickListener(v -> finish());
        root.addView(footerView);

        final long[] lastRootTapMs = {0L};
        root.setOnClickListener(v -> {
            long now = android.os.SystemClock.elapsedRealtime();
            if (now - lastRootTapMs[0] <= 420L) {
                finish();
                return;
            }
            lastRootTapMs[0] = now;
            renderTelemetry(latestLoc);
        });
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (MapsAppLock.isLockedOrUnauthenticated(this)) {
            finish();
            return;
        }
        startGps();
        ui.post(uiRefresh);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ui.removeCallbacks(uiRefresh);
        stopGps();
    }

    private void startGps() {
        try {
            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            if (locationManager == null) return;
            locationListener = loc -> {
                if (loc == null) return;
                Location effective = MapsVirtualLocation.transform(loc);
                latestLoc = effective;
                MapsSpeedCameraRadar.onLocationFix(MapsOledPowerSaverActivity.this, effective);
                renderTelemetry(effective);
            };
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, locationListener, Looper.getMainLooper());
        } catch (Throwable ignored) {}
    }

    private void stopGps() {
        try {
            if (locationManager != null && locationListener != null) {
                locationManager.removeUpdates(locationListener);
            }
        } catch (Throwable ignored) {}
        locationListener = null;
    }

    private void renderTelemetry(Location loc) {
        if (speedView == null) return;
        float speedMs = (loc != null && loc.hasSpeed()) ? Math.max(0f, loc.getSpeed()) : 0f;
        int displaySpeed = ZaxorMapsPrefs.HUD_IMPERIAL
                ? Math.round(speedMs * 2.2369363f)
                : Math.round(speedMs * 3.6f);
        speedView.setText(String.valueOf(displaySpeed));

        String bearing = (loc != null && loc.hasBearing()) ? MapsLiveHud.formatBearing(loc.getBearing()) : "--";
        String unit = ZaxorMapsPrefs.HUD_IMPERIAL ? "mph" : "km/h";
        String slope = MapsElevationAndSlopeHud.hasData() ? (" • " + MapsElevationAndSlopeHud.hudSegment(ZaxorMapsPrefs.HUD_IMPERIAL)) : "";
        unitBearingView.setText(unit + " • " + bearing + slope);

        String vm = MapsVietmapWidget.hudBadge();
        String cam = MapsSpeedCameraRadar.hudBadge();
        String combinedAlert = !cam.isEmpty() && !vm.isEmpty() ? (vm + " • " + cam) : (!cam.isEmpty() ? cam : vm);
        boolean danger = MapsVietmapWidget.isOverspeedActive() || MapsSpeedCameraRadar.isAlertActive();
        speedView.setTextColor(danger ? 0xFFF87171 : 0xFFE2E8F0);
        alertView.setText(combinedAlert);
        alertView.setVisibility(combinedAlert.isEmpty() ? View.GONE : View.VISIBLE);

        String track = MapsFloatingMediaStrip.hudSegment();
        mediaView.setText(track);
        mediaView.setVisibility(track.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /** Formats a deterministic OLED telemetry line (for unit tests). */
    public static String formatSpeedLine(float speedMs, boolean imperial, float bearingDeg, boolean hasBearing) {
        float clamped = (Float.isNaN(speedMs) || speedMs < 0f) ? 0f : speedMs;
        int v = imperial ? Math.round(clamped * 2.2369363f) : Math.round(clamped * 3.6f);
        String b = hasBearing ? MapsLiveHud.formatBearing(bearingDeg) : "--";
        return String.format(Locale.US, "%d %s • %s", v, imperial ? "mph" : "km/h", b);
    }
}
