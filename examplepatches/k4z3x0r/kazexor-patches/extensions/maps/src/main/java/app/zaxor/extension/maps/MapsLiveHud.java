/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Original Zaxor Feature: Draggable Live GPS HUD overlay inside MapsActivity.
 *
 * 100% non-root: uses standard Android LocationManager (when location permission is already
 * granted to Maps) to show live GPS speed (km/h or mph), compass bearing, altitude, and
 * accuracy even outside turn-by-turn navigation. Tap the pill to copy clean GPS coordinates,
 * geo: URI, Google Maps link, or OpenStreetMap link. Off by default; zero overhead when OFF.
 */
public final class MapsLiveHud {
    private static final String TAG_HUD = "zaxor_live_gps_hud";
    private static final String[] CARDINALS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    private static WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static WeakReference<AlertDialog> activeDialog = new WeakReference<>(null);
    private static LocationManager locationManager;
    private static LocationListener listener;
    private static volatile Location lastLocation;
    private static volatile boolean lastLocationSynthetic = false;
    private static volatile boolean lastLocationTransformed = false;
    private static volatile long lastGpsFixElapsedMs = 0L;
    private static final long GPS_FRESHNESS_MS = 10_000L;

    private MapsLiveHud() {}

    public static void dismissDialog() {
        AlertDialog dlg = activeDialog.get();
        activeDialog = new WeakReference<>(null);
        if (dlg != null) {
            try {
                if (dlg.isShowing()) dlg.dismiss();
            } catch (Throwable ignored) {}
        }
    }

    public static void refreshIfAttached() {
        refreshUi(lastLocation);
    }

    public static Location getLastLocation() {
        return lastLocation;
    }

    /**
     * Resolves the best available Location fix for Control Hub dialogs (SOS Card, Compass Radar,
     * Parked-Car Saver, Local Places Vault, Quick Notes): prefers active HUD fix, then Virtual GPS
     * teleport pin, then Android's freshest cached LocationManager fix if location permission is
     * granted. Never triggers permission prompts or network requests.
     */
    public static Location resolveBestKnownLocation(Context ctx) {
        Location cur = lastLocation;
        if (MapsVirtualLocation.isActive()) {
            if (cur == null) {
                Location synth = MapsVirtualLocation.synthesizeTeleportLocation();
                if (synth != null) return synth;
            } else if (!lastLocationTransformed) {
                return MapsVirtualLocation.transform(cur);
            }
        }
        if (cur != null && MapsParkingSpot.isValidLatLng(cur.getLatitude(), cur.getLongitude())) {
            return cur;
        }
        if (ctx == null) return null;
        try {
            boolean fine = ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            boolean coarse = ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            if (!fine && !coarse) return null;
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return null;
            String[] providers = fine
                    ? new String[] { LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER }
                    : new String[] { LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER };
            Location best = null;
            for (String p : providers) {
                try {
                    Location cand = lm.getLastKnownLocation(p);
                    if (cand == null || !MapsParkingSpot.isValidLatLng(cand.getLatitude(), cand.getLongitude())) {
                        continue;
                    }
                    if (best == null || cand.getTime() > best.getTime()) {
                        best = cand;
                    }
                } catch (Throwable ignored) {}
            }
            if (best != null && MapsVirtualLocation.isActive()) {
                best = MapsVirtualLocation.transform(best);
            }
            return best;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** True iff any clean-room GPS telemetry engine currently needs foreground location updates. */
    public static boolean hasAnyTelemetrySubscriber(Activity activity) {
        if (ZaxorMapsPrefs.isMasterPaused()) return false;
        if (ZaxorMapsPrefs.liveHudPatched() && ZaxorMapsPrefs.LIVE_HUD) return true;
        if (ZaxorMapsPrefs.speedCameraRadarPatched() && (ZaxorMapsPrefs.SPEED_CAM_RADAR_ENABLED || ZaxorMapsPrefs.SPEEDING_CHIME_ENABLED)) return true;
        if (ZaxorMapsPrefs.localPlacesVaultPatched() && ZaxorMapsPrefs.LOCAL_TIMELINE_ENABLED) return true;
        if (MapsGpxRecorder.isRecording() || MapsTripComputer.isActive()) return true;
        if (MapsWindshieldHudProjector.isActive()) return true;
        if (ZaxorMapsPrefs.gForceTelemetryPatched() && (ZaxorMapsPrefs.GFORCE_TELEMETRY_ENABLED || ZaxorMapsPrefs.IMPACT_SOS_GUARD)) return true;
        if (ZaxorMapsPrefs.gnssSkyplotPatched() && ZaxorMapsPrefs.GNSS_MONITOR_ENABLED) return true;
        if (ZaxorMapsPrefs.routeOptimizerAlarmPatched() && MapsGeoFenceAndDestinationWakeAlarmEngine.hasActiveAlarms(activity)) return true;
        return false;
    }

    /** Ensures the unified GPS Telemetry Bus is running whenever any engine requires location fixes. */
    public static void ensureTelemetryRunning(Activity activity) {
        if (activity == null || MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        currentActivity = new WeakReference<>(activity);
        if (hasAnyTelemetrySubscriber(activity)) {
            if (listener == null) {
                startLocationUpdates(activity);
            }
        } else {
            stopLocationUpdates();
        }
    }

    public static void onResume(Activity activity) {
        if (activity == null) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (MapsAppLock.isLockedOrUnauthenticated(activity) || ZaxorMapsPrefs.isMasterPaused()) {
                detach(activity);
                return;
            }
            currentActivity = new WeakReference<>(activity);
            boolean showPill = ZaxorMapsPrefs.liveHudPatched() && ZaxorMapsPrefs.LIVE_HUD;
            if (!showPill) {
                removePillOnly(activity);
                ensureTelemetryRunning(activity);
                return;
            }
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View existing = decor.findViewWithTag(TAG_HUD);
            if (existing == null) {
                View pill = buildPill(activity);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.END);
                lp.topMargin = dp(activity, 248);
                lp.rightMargin = dp(activity, 12);
                decor.addView(pill, lp);
                ZaxorMapsPrefs.recordHit("hud.attached");
                existing = pill;
            }
            if (MapsVirtualLocation.isActive()) {
                Location synth = MapsVirtualLocation.synthesizeTeleportLocation();
                if (synth != null) {
                    lastLocation = synth;
                    lastLocationSynthetic = true;
                    lastLocationTransformed = true;
                    updatePillViews(existing, synth);
                } else {
                    updatePillViews(existing, lastLocation);
                }
            } else {
                if (lastLocationSynthetic) {
                    lastLocation = null;
                    lastLocationSynthetic = false;
                    lastLocationTransformed = false;
                }
                updatePillViews(existing, lastLocation);
            }
            startLocationUpdates(activity);
            MapsVietmapWidget.onForegroundResume(activity);
        } catch (Throwable ignored) {}
    }

    public static void onPause(Activity activity) {
        Activity active = currentActivity.get();
        if (active == null || activity == null || active == activity) {
            stopLocationUpdates();
            MapsVietmapWidget.onForegroundPause();
        }
    }

    public static void hideWhileLocked(Activity activity) {
        dismissDialog();
        MapsVietmapWidget.onForegroundPause();
        if (activity == null) return;
        detach(activity);
    }

    private static void removePillOnly(Activity activity) {
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View existing = decor.findViewWithTag(TAG_HUD);
            if (existing != null) decor.removeView(existing);
        } catch (Throwable ignored) {}
    }

    private static void detach(Activity activity) {
        stopLocationUpdates();
        MapsVietmapWidget.onForegroundPause();
        removePillOnly(activity);
    }

    private static View buildPill(final Activity activity) {
        LinearLayout box = new LinearLayout(activity);
        box.setTag(TAG_HUD);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 6));
        box.setElevation(dp(activity, 6));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD9111318);
        bg.setCornerRadius(dp(activity, 14));
        bg.setStroke(dp(activity, 1), 0x554285F4);
        box.setBackground(bg);

        TextView speedTv = new TextView(activity);
        speedTv.setTag("speed");
        speedTv.setTextColor(Color.WHITE);
        speedTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        speedTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        speedTv.setText(ZaxorMapsPrefs.HUD_IMPERIAL ? "-- mph" : "-- km/h");
        box.addView(speedTv);

        TextView metaTv = new TextView(activity);
        metaTv.setTag("meta");
        metaTv.setTextColor(0xFFB8C2CC);
        metaTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        metaTv.setText(MapsI18n.t(activity, "Đang dò GPS…", "Acquiring GPS…"));
        box.addView(metaTv);

        // Smooth drag + click detection
        box.setOnTouchListener(new View.OnTouchListener() {
            float downRawX, downRawY, startX, startY;
            boolean dragged;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = event.getRawX();
                        downRawY = event.getRawY();
                        startX = v.getTranslationX();
                        startY = v.getTranslationY();
                        dragged = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - downRawX;
                        float dy = event.getRawY() - downRawY;
                        if (Math.abs(dx) > 8 || Math.abs(dy) > 8) dragged = true;
                        if (dragged) {
                            v.setTranslationX(startX + dx);
                            v.setTranslationY(startY + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!dragged) showCoordinateActions(activity);
                        return true;
                    default:
                        return false;
                }
            }
        });
        updatePillViews(box, lastLocation);
        return box;
    }

    private static void startLocationUpdates(Activity activity) {
        if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        stopLocationUpdates();
        Context appCtx = activity.getApplicationContext();
        LocationManager lm = (LocationManager) (appCtx != null ? appCtx : activity).getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        locationManager = lm;
        try {
            Location cached = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (cached == null) cached = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            boolean transformed = false;
            if (MapsVirtualLocation.isActive()) {
                cached = cached != null ? MapsVirtualLocation.transform(cached) : MapsVirtualLocation.synthesizeTeleportLocation();
                transformed = true;
            }
            if (cached != null) {
                lastLocation = cached;
                lastLocationTransformed = transformed;
                refreshUi(cached);
            }
        } catch (Throwable ignored) {}

        listener = new LocationListener() {
            @Override public void onLocationChanged(Location rawLoc) {
                if (rawLoc == null) return;
                boolean virtualActive = MapsVirtualLocation.isActive();
                Location loc = virtualActive ? MapsVirtualLocation.transform(rawLoc) : rawLoc;
                if (loc == null) return;
                long now = SystemClock.elapsedRealtime();
                String prov = rawLoc.getProvider();
                if (LocationManager.GPS_PROVIDER.equals(prov)) {
                    lastGpsFixElapsedMs = now;
                } else if (LocationManager.NETWORK_PROVIDER.equals(prov)
                        && lastGpsFixElapsedMs > 0L
                        && (now - lastGpsFixElapsedMs) < GPS_FRESHNESS_MS) {
                    return; // Preserve fresh GPS speed & bearing instead of flickering to 0 km/h
                }
                lastLocation = loc;
                lastLocationSynthetic = false;
                lastLocationTransformed = virtualActive;
                MapsGpxRecorder.onLocationFix(loc);
                MapsTripComputer.onLocationFix(loc);
                MapsElevationAndSlopeHud.onLocationFix(loc);
                MapsSpeedLimitAlert.onLocationFix(loc);
                MapsDrivingGuard.onLocationFix(loc);
                MapsCornerAndGForceTelemetryEngine.onLocationFix(loc);
                MapsGnssSatelliteAndTunnelDeadReckoningEngine.onLocationFix(loc);
                Activity curAct = currentActivity.get();
                if (curAct != null) {
                    MapsLocalPlacesVault.onLocationFix(curAct, loc);
                    MapsSpeedCameraRadar.onLocationFix(curAct, loc);
                    MapsWindshieldHudProjector.syncOverlay(curAct, loc);
                    MapsGeoFenceAndDestinationWakeAlarmEngine.onLocationFix(curAct, loc);
                    MapsViewDeclutterAndZoomEngine.onLocationFix(curAct, loc);
                }
                refreshUi(loc);
            }
            @Override public void onStatusChanged(String p, int s, Bundle e) {}
            @Override public void onProviderEnabled(String p) {}
            @Override public void onProviderDisabled(String p) {}
        };
        try {
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener, Looper.getMainLooper());
            }
        } catch (Throwable ignored) {}
        try {
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 4000L, 5f, listener, Looper.getMainLooper());
            }
        } catch (Throwable ignored) {}
    }

    private static void stopLocationUpdates() {
        try {
            if (locationManager != null && listener != null) {
                locationManager.removeUpdates(listener);
            }
        } catch (Throwable ignored) {}
        listener = null;
        locationManager = null;
    }

    private static void refreshUi(final Location loc) {
        Activity a = currentActivity.get();
        if (a == null || a.isFinishing()) return;
        a.runOnUiThread(() -> {
            try {
                View pill = a.getWindow().getDecorView().findViewWithTag(TAG_HUD);
                if (pill != null) updatePillViews(pill, loc);
            } catch (Throwable ignored) {}
        });
    }

    private static void updatePillViews(View pill, Location loc) {
        TextView speedTv = pill.findViewWithTag("speed");
        TextView metaTv = pill.findViewWithTag("meta");
        if (speedTv == null || metaTv == null) return;
        String vBadge = MapsVirtualLocation.badgeText();
        String pBadge = MapsParkingSpot.hudBadge(pill.getContext());
        String tripSeg = MapsTripComputer.hudSegment(ZaxorMapsPrefs.HUD_IMPERIAL);
        String spdBadge = MapsSpeedLimitAlert.hudBadge();
        String vmBadge = MapsVietmapWidget.hudBadge();
        String camBadge = MapsSpeedCameraRadar.hudBadge();
        String mediaBadge = MapsFloatingMediaStrip.hudSegment();
        String drvBadge = MapsDrivingGuard.hudBadge();
        String thermBadge = MapsThermalShield.hudBadge();
        String gnssBadge = MapsGnssSatelliteAndTunnelDeadReckoningEngine.hudBadge();
        String alarmBadge = MapsGeoFenceAndDestinationWakeAlarmEngine.hudBadge();
        String gBadge = MapsCornerAndGForceTelemetryEngine.hudBadge();
        boolean overspeed = (loc != null && MapsSpeedLimitAlert.isOverspeedActive())
                || MapsVietmapWidget.isOverspeedActive()
                || MapsSpeedCameraRadar.isAlertActive();
        speedTv.setTextColor(overspeed ? 0xFFFF5252 : Color.WHITE);
        if (pill.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) pill.getBackground()).setStroke(
                    dp(pill.getContext(), 1),
                    overspeed ? 0xCCFF5252 : (MapsThermalShield.isOverheating() ? 0xCCFFB300 : 0x554285F4));
        }
        if (loc == null) {
            speedTv.setText(ZaxorMapsPrefs.HUD_IMPERIAL ? "-- mph" : "-- km/h");
            StringBuilder fallback = new StringBuilder();
            if (!vmBadge.isEmpty()) fallback.append('[').append(vmBadge).append("] ");
            if (!vBadge.isEmpty()) fallback.append('[').append(vBadge).append("] ");
            if (!pBadge.isEmpty()) fallback.append('[').append(pBadge).append("] ");
            if (!thermBadge.isEmpty()) fallback.append('[').append(thermBadge).append("] ");
            if (!tripSeg.isEmpty()) fallback.append(tripSeg).append(" \u00B7 ");
            if (MapsGpxRecorder.isRecording()) fallback.append("REC(").append(MapsGpxRecorder.pointCount()).append(") ");
            fallback.append(MapsI18n.t(pill.getContext(), "Đang dò GPS…", "Acquiring GPS…"));
            metaTv.setText(fallback.toString());
            return;
        }
        float speedMs = loc.hasSpeed() ? Math.max(0f, loc.getSpeed()) : 0f;
        if (ZaxorMapsPrefs.HUD_IMPERIAL) {
            int mph = Math.round(speedMs * 2.2369363f);
            speedTv.setText(mph + " mph");
        } else {
            int kmh = Math.round(speedMs * 3.6f);
            speedTv.setText(kmh + " km/h");
        }
        String heading = loc.hasBearing() ? formatBearing(loc.getBearing()) : "--";
        String elevSeg = MapsElevationAndSlopeHud.hudSegment(ZaxorMapsPrefs.HUD_IMPERIAL);
        String alt = !elevSeg.isEmpty() ? elevSeg : (loc.hasAltitude() ? (Math.round(loc.getAltitude()) + "m") : "--");
        String acc = loc.hasAccuracy() ? ("\u00B1" + Math.round(loc.getAccuracy()) + "m") : "";
        StringBuilder meta = new StringBuilder();
        if (!spdBadge.isEmpty()) meta.append('[').append(spdBadge).append("] ");
        if (!vmBadge.isEmpty()) meta.append('[').append(vmBadge).append("] ");
        if (!camBadge.isEmpty()) meta.append('[').append(camBadge).append("] ");
        if (!alarmBadge.isEmpty()) meta.append('[').append(alarmBadge).append("] ");
        if (!gnssBadge.isEmpty()) meta.append('[').append(gnssBadge).append("] ");
        if (!gBadge.isEmpty()) meta.append('[').append(gBadge).append("] ");
        if (!vBadge.isEmpty()) meta.append('[').append(vBadge).append("] ");
        if (!pBadge.isEmpty()) meta.append('[').append(pBadge).append("] ");
        if (!drvBadge.isEmpty()) meta.append('[').append(drvBadge).append("] ");
        if (!thermBadge.isEmpty()) meta.append('[').append(thermBadge).append("] ");
        if (!mediaBadge.isEmpty()) meta.append(mediaBadge).append(" \u00B7 ");
        if (!tripSeg.isEmpty()) meta.append(tripSeg).append(" \u00B7 ");
        if (MapsGpxRecorder.isRecording()) meta.append("REC(").append(MapsGpxRecorder.pointCount()).append(") ");
        meta.append(heading).append(" \u00B7 ").append(alt);
        if (!acc.isEmpty()) meta.append(" \u00B7 ").append(acc);
        metaTv.setText(meta.toString());
    }

    public static String formatBearing(float degrees) {
        float norm = ((degrees % 360f) + 360f) % 360f;
        int rounded = Math.round(norm) % 360;
        int idx = Math.round(rounded / 45f) % 8;
        return CARDINALS[idx] + " " + rounded + "\u00B0";
    }

    /** Opens the 1-touch GPS Toolkit, Coordinates, Parked-Car & Navigation Tools dialog (reachable from both Main Hub Pill and Live GPS HUD). */
    public static void showCoordinateActions(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || MapsAppLock.isLockedOrUnauthenticated(activity)) return;
        final Location activeLoc = resolveBestKnownLocation(activity);
        final boolean hasLoc = activeLoc != null;
        final double lat = hasLoc ? activeLoc.getLatitude() : 0.0;
        final double lng = hasLoc ? activeLoc.getLongitude() : 0.0;
        final String coords = hasLoc ? String.format(Locale.US, "%.6f, %.6f", lat, lng) : "";
        final String dms = hasLoc ? MapsCoordToolkit.formatDms(lat, lng) : "";
        final String plusCode = hasLoc ? MapsCoordToolkit.encodePlusCode(lat, lng) : "";
        final String gmaps = hasLoc ? String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", lat, lng) : "";
        final String osm = hasLoc ? MapsCoordToolkit.buildOsmUrl(lat, lng) : "";
        final String geo = hasLoc ? MapsCoordToolkit.buildGeoUri(lat, lng) : "";
        final boolean gpxPatched = ZaxorMapsPrefs.gpxRecorderPatched();
        final boolean rec = MapsGpxRecorder.isRecording();
        final boolean parkPatched = ZaxorMapsPrefs.parkingSpotPatched() && !ZaxorMapsPrefs.isMasterPaused();
        final boolean hasParked = parkPatched && MapsParkingSpot.hasSpot(activity);
        final boolean tripPatched = ZaxorMapsPrefs.tripComputerPatched() && !ZaxorMapsPrefs.isMasterPaused();
        final boolean tripRunning = MapsTripComputer.isActive();

        java.util.List<String> items = new java.util.ArrayList<>();
        java.util.List<Runnable> actions = new java.util.ArrayList<>();
        if (hasLoc) {
            items.add(MapsI18n.t(activity, "Sao chép tọa độ (" + coords + ")", "Copy coordinates (" + coords + ")"));
            actions.add(() -> copy(activity, coords));
            items.add(MapsI18n.t(activity, "Sao chép DMS (" + dms + ")", "Copy DMS (" + dms + ")"));
            actions.add(() -> copy(activity, dms));
            items.add(MapsI18n.t(activity, "Sao chép Plus Code (" + plusCode + ")", "Copy Plus Code (" + plusCode + ")"));
            actions.add(() -> copy(activity, plusCode));
            items.add(MapsI18n.t(activity, "Sao chép link Google Maps sạch", "Copy clean Google Maps link"));
            actions.add(() -> copy(activity, gmaps));
            items.add(MapsI18n.t(activity, "Sao chép link OpenStreetMap", "Copy OpenStreetMap link"));
            actions.add(() -> copy(activity, osm));
            items.add(MapsI18n.t(activity, "Mở bằng ứng dụng bản đồ khác (OsmAnd/Organic/Waze)", "Open in external map app (OsmAnd/Organic/Waze)"));
            actions.add(() -> MapsCoordToolkit.openExternalNavChooser(activity, lat, lng));
            items.add(MapsI18n.t(activity, "Chia sẻ tọa độ / geo: URI", "Share coordinates / geo: URI"));
            actions.add(() -> {
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, coords + "\n" + plusCode + "\n" + gmaps + "\n" + geo);
                    activity.startActivity(Intent.createChooser(send, "Share location"));
                } catch (Throwable ignored) {}
            });
        }
        items.add(MapsI18n.t(activity, "Đổi đơn vị (km/h ↔ mph)", "Switch speed unit (km/h ↔ mph)"));
        actions.add(() -> {
            ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_HUD_IMPERIAL, !ZaxorMapsPrefs.HUD_IMPERIAL);
            refreshUi(activeLoc);
        });
        if (parkPatched) {
            items.add(MapsI18n.t(activity, "Lưu vị trí đỗ xe tại đây (Chọn thời gian / Không giới hạn)",
                    "Save parked car here (Choose timer / Unlimited)"));
            actions.add(() -> {
                if (!hasLoc) {
                    Toast.makeText(activity, MapsI18n.t(activity, "Chưa có tín hiệu GPS", "Waiting for GPS fix"), Toast.LENGTH_SHORT).show();
                    return;
                }
                MapsParkingSpot.showSaveSpotTimerDialog(activity, lat, lng, () -> refreshUi(activeLoc));
            });
            if (hasParked) {
                items.add(MapsI18n.t(activity, "Sửa thời gian đồng hồ đỗ xe (" + MapsParkingSpot.hudBadge(activity) + ")",
                        "Edit parked car timer (" + MapsParkingSpot.hudBadge(activity) + ")"));
                actions.add(() -> MapsParkingSpot.showEditTimerDialog(activity, () -> refreshUi(activeLoc)));
                items.add(MapsI18n.t(activity, "Dẫn đường quay lại xe đã đỗ", "Walk back to parked car"));
                actions.add(() -> MapsParkingSpot.navigateBack(activity));
                items.add(MapsI18n.t(activity, "Xóa vị trí đỗ xe đã lưu", "Clear saved parking spot"));
                actions.add(() -> {
                    MapsParkingSpot.clearSpot(activity);
                    refreshUi(activeLoc);
                });
            }
        }
        if (ZaxorMapsPrefs.compassRadarPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
            items.add(MapsI18n.t(activity, "La bàn số & Radar tìm xe đỗ", "Digital Compass & Parked-Car Radar"));
            actions.add(() -> MapsCompassRadar.showDialog(activity, lat, lng, hasLoc));
        }
        if (ZaxorMapsPrefs.gpxWaypointImporterPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
            items.add(MapsI18n.t(activity, "Nhập điểm tọa độ GPX ngoại tuyến", "Import GPX Waypoints (Offline)"));
            actions.add(() -> MapsGpxImporter.showImportDialog(activity));
        }
        if (tripPatched) {
            items.add(tripRunning
                    ? MapsI18n.t(activity, "Dừng đồng hồ chuyến đi (" + MapsTripComputer.summaryLine(activity, ZaxorMapsPrefs.HUD_IMPERIAL) + ")",
                            "Stop trip computer (" + MapsTripComputer.summaryLine(activity, ZaxorMapsPrefs.HUD_IMPERIAL) + ")")
                    : MapsI18n.t(activity, "Bắt đầu đo quãng đường & chi phí xăng/điện", "Start trip computer & fuel/EV cost"));
            actions.add(() -> {
                if (tripRunning) MapsTripComputer.stop();
                else MapsTripComputer.start();
                refreshUi(activeLoc);
            });
        }
        if (gpxPatched) {
            items.add(rec
                    ? MapsI18n.t(activity, "Dừng ghi hành trình GPX (" + MapsGpxRecorder.summaryLine(ZaxorMapsPrefs.HUD_IMPERIAL) + ")",
                            "Stop GPX recording (" + MapsGpxRecorder.summaryLine(ZaxorMapsPrefs.HUD_IMPERIAL) + ")")
                    : MapsI18n.t(activity, "Bắt đầu ghi hành trình GPX mới", "Start new GPX trip recording"));
            actions.add(() -> {
                if (rec) MapsGpxRecorder.stopTrip();
                else MapsGpxRecorder.startNewTrip();
                refreshUi(activeLoc);
            });
            if (MapsGpxRecorder.pointCount() > 0) {
                items.add(MapsI18n.t(activity, "Chia sẻ file GPX (" + MapsGpxRecorder.pointCount() + " điểm)",
                        "Share GPX track (" + MapsGpxRecorder.pointCount() + " pts)"));
                actions.add(() -> MapsGpxRecorder.shareGpxText(activity));
            }
        }
        if (MapsSosCard.isEnabled()) {
            items.add(MapsI18n.t(activity, "Thẻ Tọa Độ Khẩn Cấp (SOS)", "Emergency SOS Coordinate Card"));
            actions.add(() -> MapsSosCard.show(activity, activeLoc));
        }
        if (MapsQuickNotes.isEnabled()) {
            if (hasLoc) {
                items.add(MapsI18n.t(activity, "Lưu điểm đánh dấu ngoại tuyến tại đây", "Save offline waypoint note here"));
                actions.add(() -> MapsQuickNotes.showAddDialog(activity, lat, lng, null));
            }
            int noteCount = MapsQuickNotes.count(activity);
            if (noteCount > 0) {
                items.add(MapsI18n.t(activity, "Mở sổ điểm đánh dấu (" + noteCount + ")", "Open offline waypoints (" + noteCount + ")"));
                actions.add(() -> MapsQuickNotes.showVaultDialog(activity, hasLoc ? new double[] {lat, lng} : null, null));
            }
        }
        if (ZaxorMapsPrefs.windshieldHudPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
            items.add(MapsI18n.t(activity, "Chiếu Gương Kính Lái (Windshield HUD)", "Project Mirrored Windshield HUD"));
            actions.add(() -> MapsWindshieldHudProjector.toggle(activity));
        }
        if (ZaxorMapsPrefs.gForceTelemetryPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
            items.add(MapsI18n.t(activity, "G-Force, Góc Nghiêng & Sprint Studio", "G-Force, Lean-Angle & Sprint Studio"));
            actions.add(() -> MapsCornerAndGForceTelemetryEngine.showDialog(activity));
        }
        if (ZaxorMapsPrefs.routeOptimizerAlarmPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
            items.add(MapsI18n.t(activity, "Tối ưu Lộ trình Đa điểm (TSP 2-Opt)", "Offline Multi-Stop Route Optimizer"));
            actions.add(() -> MapsRouteStopOptimizerAndCorridorEngine.showDialog(activity));
            items.add(MapsI18n.t(activity, "Báo Thức Địa Điểm Ngoại Tuyến (Geo-Fence)", "Offline Arrival Wake-Up Alarm"));
            actions.add(() -> MapsGeoFenceAndDestinationWakeAlarmEngine.showDialog(activity));
        }
        if (ZaxorMapsPrefs.gnssSkyplotPatched() && !ZaxorMapsPrefs.isMasterPaused()) {
            items.add(MapsI18n.t(activity, "Radar Vệ tinh GNSS & Dẫn đường Hầm", "GNSS Skyplot Radar & Tunnel DR"));
            actions.add(() -> MapsGnssSatelliteAndTunnelDeadReckoningEngine.showDialog(activity));
        }

        dismissDialog();
        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Zaxor GPS HUD & Tọa độ", "Zaxor GPS HUD & Toolkit"))
                .setItems(items.toArray(new String[0]), (d, which) -> {
                    if (MapsAppLock.isLockedOrUnauthenticated(activity)) return;
                    if (which >= 0 && which < actions.size()) actions.get(which).run();
                })
                .setNegativeButton(MapsI18n.t(activity, "Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        activeDialog = new WeakReference<>(dlg);
        dlg.show();
    }

    private static void copy(Context ctx, String value) {
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            ClipData clip = ClipData.newPlainText("Zaxor GPS", value);
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                } catch (Throwable ignored) {}
            }
            cm.setPrimaryClip(clip);
        }
        boolean maskToast = ZaxorMapsPrefs.privacyShieldPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && ZaxorMapsPrefs.PRIVACY_SHIELD_MODE != MapsPrivacyShield.MODE_OFF;
        Toast.makeText(ctx,
                maskToast
                        ? MapsI18n.t(ctx, "Đã sao chép vị trí vào bộ nhớ tạm", "Location copied to clipboard")
                        : MapsI18n.t(ctx, "Đã sao chép: ", "Copied: ") + value,
                Toast.LENGTH_SHORT).show();
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
