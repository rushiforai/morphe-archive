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
import android.content.SharedPreferences;
import android.location.Location;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 100% original KazeXor Offline Proximity Geo-Fence &amp; Commuter Arrival Wake-Up Alarm Engine.
 *
 * <p>Allows commuters and long-distance travelers (sleeper bus, train, taxi) to set up to 10
 * purely on-device proximity wake alarms (Enter or Exit radius: 200m–10km). Zero Google Play
 * Geofencing API dependency, zero cloud upload, with multi-pulse pure-Java PCM wake siren,
 * haptic waveform vibration, dismissible wake dialog, and optional Android System TTS callout.
 */
public final class MapsGeoFenceAndDestinationWakeAlarmEngine {
    public static final String PREFS_NAME = "zaxor_maps_geo_alarms";
    private static final String KEY_ALARMS_JSON = "alarms_v1";
    public static final int MAX_ALARMS = 10;
    public static final int MIN_RADIUS_M = 100;
    public static final int MAX_RADIUS_M = 20_000;
    private static final double REARM_HYSTERESIS = 1.35;

    public static final class GeoAlarm {
        public final String id;
        public final String name;
        public final double lat;
        public final double lng;
        public final int radiusMeters;
        public final boolean triggerOnExit;
        public boolean enabled;
        public boolean triggered;

        public GeoAlarm(String id, String name, double lat, double lng,
                int radiusMeters, boolean triggerOnExit, boolean enabled, boolean triggered) {
            this.id = (id != null && !id.isEmpty()) ? id : String.valueOf(System.currentTimeMillis());
            this.name = (name != null && !name.trim().isEmpty()) ? name.trim() : "Destination";
            this.lat = lat;
            this.lng = lng;
            this.radiusMeters = Math.max(MIN_RADIUS_M, Math.min(MAX_RADIUS_M, radiusMeters));
            this.triggerOnExit = triggerOnExit;
            this.enabled = enabled;
            this.triggered = triggered;
        }
    }

    private static final List<GeoAlarm> ALARMS = new ArrayList<>();
    private static boolean loaded = false;
    private static volatile String nearestSummaryBadge = "";
    private static volatile boolean sirenActive = false;

    private MapsGeoFenceAndDestinationWakeAlarmEngine() {}

    public static synchronized boolean hasActiveAlarms(Context ctx) {
        ensureLoaded(ctx);
        for (GeoAlarm a : ALARMS) {
            if (a.enabled) return true;
        }
        return false;
    }

    public static synchronized int activeAlarmCount(Context ctx) {
        ensureLoaded(ctx);
        int c = 0;
        for (GeoAlarm a : ALARMS) {
            if (a.enabled) c++;
        }
        return c;
    }

    public static synchronized boolean addAlarm(Context ctx, GeoAlarm alarm) {
        if (alarm == null || !MapsParkingSpot.isValidLatLng(alarm.lat, alarm.lng)) return false;
        ensureLoaded(ctx);
        if (ALARMS.size() >= MAX_ALARMS) return false;
        ALARMS.add(alarm);
        if (ctx != null) persist(ctx);
        return true;
    }

    public static synchronized void clearAll(Context ctx) {
        ALARMS.clear();
        nearestSummaryBadge = "";
        loaded = true;
        if (ctx != null) prefs(ctx).edit().remove(KEY_ALARMS_JSON).apply();
    }

    /**
     * Pure deterministic geofence evaluation against a coordinate fix.
     * Returns newly fired alarms and applies hysteresis re-arming.
     */
    public static List<GeoAlarm> evaluateAlarms(List<GeoAlarm> alarms, double lat, double lng) {
        List<GeoAlarm> fired = new ArrayList<>();
        if (alarms == null || !MapsParkingSpot.isValidLatLng(lat, lng)) return fired;
        for (GeoAlarm a : alarms) {
            if (a == null || !a.enabled) continue;
            double dist = MapsTripComputer.haversineMeters(lat, lng, a.lat, a.lng);
            if (!a.triggerOnExit) {
                if (dist <= a.radiusMeters) {
                    if (!a.triggered) {
                        a.triggered = true;
                        fired.add(a);
                    }
                } else if (dist >= a.radiusMeters * REARM_HYSTERESIS) {
                    a.triggered = false;
                }
            } else {
                if (dist > a.radiusMeters) {
                    if (!a.triggered) {
                        a.triggered = true;
                        fired.add(a);
                    }
                } else if (dist <= a.radiusMeters / REARM_HYSTERESIS) {
                    a.triggered = false;
                }
            }
        }
        return fired;
    }

    public static void onLocationFix(final Activity activity, Location loc) {
        if (loc == null || !ZaxorMapsPrefs.routeOptimizerAlarmPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            nearestSummaryBadge = "";
            return;
        }
        List<GeoAlarm> fired;
        double nearestDist = Double.MAX_VALUE;
        synchronized (MapsGeoFenceAndDestinationWakeAlarmEngine.class) {
            ensureLoaded(activity);
            if (ALARMS.isEmpty()) {
                nearestSummaryBadge = "";
                return;
            }
            fired = evaluateAlarms(ALARMS, loc.getLatitude(), loc.getLongitude());
            for (GeoAlarm a : ALARMS) {
                if (!a.enabled) continue;
                double d = MapsTripComputer.haversineMeters(loc.getLatitude(), loc.getLongitude(), a.lat, a.lng);
                if (d < nearestDist) nearestDist = d;
            }
            if (!fired.isEmpty() && activity != null) persist(activity);
        }
        if (nearestDist < Double.MAX_VALUE) {
            if (ZaxorMapsPrefs.HUD_IMPERIAL) {
                nearestSummaryBadge = nearestDist >= 160.9344
                        ? String.format(Locale.US, "WAKE %.1fmi", nearestDist / 1609.344)
                        : String.format(Locale.US, "WAKE %dft", Math.round(nearestDist * 3.28084));
            } else {
                nearestSummaryBadge = nearestDist >= 1000.0
                        ? String.format(Locale.US, "WAKE %.1fkm", nearestDist / 1000.0)
                        : String.format(Locale.US, "WAKE %dm", Math.round(nearestDist));
            }
        } else {
            nearestSummaryBadge = "";
        }
        if (!fired.isEmpty() && activity != null) {
            triggerWakeSequence(activity, fired.get(0));
        }
    }

    /** Generates a 3-pulse rising PCM 16-bit wake siren cleanly in pure Java. */
    public static short[] generateWakeSirenPcm(int sampleRateHz, int durationMs) {
        int total = Math.max(1, (sampleRateHz * durationMs) / 1000);
        short[] pcm = new short[total];
        int third = Math.max(1, total / 3);
        double[] freqs = { 880.0, 1174.66, 1567.98 };
        for (int i = 0; i < total; i++) {
            int seg = Math.min(2, i / third);
            int localI = i - seg * third;
            double env = Math.sin(Math.PI * localI / Math.max(1, third));
            double val = Math.sin(2.0 * Math.PI * freqs[seg] * i / sampleRateHz) * env * 16000.0;
            pcm[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(val)));
        }
        return pcm;
    }

    private static void triggerWakeSequence(final Activity activity, final GeoAlarm alarm) {
        ZaxorMapsPrefs.recordHit("geo_alarm.triggered");
        sirenActive = true;
        // Sound + Vibration
        new Thread(() -> {
            AudioTrack track = null;
            try {
                int sr = 22050;
                short[] pcm = generateWakeSirenPcm(sr, 750);
                track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sr)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(pcm.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep(800L);
            } catch (Throwable ignored) {
            } finally {
                if (track != null) {
                    try { track.release(); } catch (Throwable ignored) {}
                }
            }
        }, "zaxor-geo-alarm").start();

        try {
            Vibrator vib = (Vibrator) activity.getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createWaveform(new long[] {0, 350, 200, 350, 200, 500}, -1));
            }
        } catch (Throwable ignored) {}

        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        String spoken = vi
                ? ("Báo thức đến điểm: " + alarm.name)
                : ("Arrival alarm triggered for " + alarm.name);
        speakWakeCallout(activity, spoken);

        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            try {
                AlertDialog dlg = new AlertDialog.Builder(activity)
                        .setTitle(vi ? "Báo Thức Đến Điểm!" : "Proximity Arrival Alarm!")
                        .setMessage(String.format(Locale.US,
                                vi ? "Bạn đã %s vùng %dm quanh: %s"
                                        : "You have %s the %dm zone around: %s",
                                alarm.triggerOnExit ? (vi ? "rời khỏi" : "exited") : (vi ? "tiến vào" : "entered"),
                                alarm.radiusMeters, alarm.name))
                        .setPositiveButton(vi ? "Đã tỉnh — Tắt báo thức" : "Dismiss Alarm", (d, w) -> {
                            sirenActive = false;
                            synchronized (MapsGeoFenceAndDestinationWakeAlarmEngine.class) {
                                alarm.enabled = false;
                                persist(activity);
                            }
                        })
                        .setNegativeButton(vi ? "Giữ kích hoạt" : "Keep Armed", (d, w) -> sirenActive = false)
                        .create();
                MapsWindowSecurity.secureDialog(activity, dlg);
                dlg.show();
            } catch (Throwable ignored) {}
        });
    }

    public static String hudBadge() {
        if (!ZaxorMapsPrefs.routeOptimizerAlarmPatched() || ZaxorMapsPrefs.isMasterPaused()) return "";
        return nearestSummaryBadge;
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        final float d = activity.getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(14 * d);
        box.setPadding(pad, pad, pad, pad);

        TextView summary = new TextView(activity);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        summary.setText(vi
                ? "Báo thức đang bật: " + activeAlarmCount(activity) + "/" + MAX_ALARMS + "\nThêm báo thức địa điểm (xe khách/tàu hỏa ngủ không lỡ trạm):"
                : "Active proximity alarms: " + activeAlarmCount(activity) + "/" + MAX_ALARMS + "\nAdd an offline arrival/exit wake-up geofence:");
        box.addView(summary);

        final EditText etName = new EditText(activity);
        etName.setHint(vi ? "Tên trạm / điểm đến (VD: Bến xe Mỹ Đình)" : "Destination name (e.g. Central Station)");
        box.addView(etName);

        final EditText etCoords = new EditText(activity);
        etCoords.setHint("21.028511, 105.854165");
        box.addView(etCoords);

        final int[] radii = { 200, 500, 1000, 2000, 5000, 10000 };
        final String[] labels = ZaxorMapsPrefs.HUD_IMPERIAL
                ? new String[]{ "650 ft", "0.3 mi", "0.6 mi", "1.2 mi", "3.1 mi", "6.2 mi" }
                : new String[]{ "200 m", "500 m", "1 km", "2 km", "5 km", "10 km" };
        final Spinner spRadius = new Spinner(activity);
        spRadius.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_spinner_dropdown_item, labels));
        spRadius.setSelection(2); // 1 km default
        box.addView(spRadius);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Báo Thức Địa Điểm Ngoại Tuyến (Geo-Fence)" : "Offline Proximity Wake-Up Alarm")
                .setView(box)
                .setPositiveButton(vi ? "Đặt Báo Thức" : "Arm Alarm", (dialog, which) -> {
                    List<MapsRouteStopOptimizerAndCorridorEngine.StopNode> parsed =
                            MapsRouteStopOptimizerAndCorridorEngine.parseStopsText(etCoords.getText().toString());
                    if (parsed.isEmpty()) {
                        Toast.makeText(activity,
                                vi ? "Tọa độ không hợp lệ!" : "Invalid coordinates!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    MapsRouteStopOptimizerAndCorridorEngine.StopNode pt = parsed.get(0);
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) name = pt.name;
                    int r = radii[Math.max(0, Math.min(radii.length - 1, spRadius.getSelectedItemPosition()))];
                    boolean ok = addAlarm(activity, new GeoAlarm(
                            "ga_" + System.currentTimeMillis(), name, pt.lat, pt.lng, r, false, true, false));
                    if (ok) MapsLiveHud.ensureTelemetryRunning(activity);
                    Toast.makeText(activity,
                            ok ? (vi ? "Đã bật báo thức đến " + name + " (" + r + "m)!" : "Armed arrival alarm for " + name + "!")
                                    : (vi ? "Đã đầy 10 báo thức!" : "Max 10 alarms reached!"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(vi ? "Xóa tất cả" : "Clear All", (dialog, which) -> {
                    clearAll(activity);
                    Toast.makeText(activity, vi ? "Đã xóa tất cả báo thức!" : "Cleared all alarms!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        dlg.show();
    }

    private static synchronized void ensureLoaded(Context ctx) {
        if (loaded || ctx == null) return;
        loaded = true;
        try {
            JSONArray arr = new JSONArray(prefs(ctx).getString(KEY_ALARMS_JSON, "[]"));
            for (int i = 0; i < arr.length() && ALARMS.size() < MAX_ALARMS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                if (!MapsParkingSpot.isValidLatLng(lat, lng)) continue;
                ALARMS.add(new GeoAlarm(
                        o.optString("id", ""), o.optString("n", "Destination"),
                        lat, lng, o.optInt("r", 1000),
                        o.optBoolean("exit", false), o.optBoolean("en", true), o.optBoolean("tr", false)));
            }
        } catch (Throwable ignored) {}
    }

    private static void persist(Context ctx) {
        try {
            JSONArray arr = new JSONArray();
            for (GeoAlarm a : ALARMS) {
                JSONObject o = new JSONObject();
                o.put("id", a.id);
                o.put("n", a.name);
                o.put("lat", a.lat);
                o.put("lng", a.lng);
                o.put("r", a.radiusMeters);
                o.put("exit", a.triggerOnExit);
                o.put("en", a.enabled);
                o.put("tr", a.triggered);
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY_ALARMS_JSON, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private static void speakWakeCallout(final Context ctx, final String text) {
        if (ctx == null || text == null || text.isEmpty()) return;
        try {
            final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            final android.speech.tts.TextToSpeech[] holder = new android.speech.tts.TextToSpeech[1];
            holder[0] = new android.speech.tts.TextToSpeech(app, status -> {
                try {
                    android.speech.tts.TextToSpeech tts = holder[0];
                    if (tts != null && status == android.speech.tts.TextToSpeech.SUCCESS) {
                        tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "zaxor_wake_" + System.currentTimeMillis());
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            try { tts.shutdown(); } catch (Throwable ignored) {}
                        }, 6000L);
                    } else if (tts != null) {
                        tts.shutdown();
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
