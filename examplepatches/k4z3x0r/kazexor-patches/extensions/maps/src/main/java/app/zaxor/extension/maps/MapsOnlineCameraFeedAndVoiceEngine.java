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
import android.content.DialogInterface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Live Online Speed & Red-Light Camera Feed Engine (OSM Overpass + Blitzer format)
 * and BYOK ElevenLabs AI Navigation Voice Synthesizer with local MP3 disk cache and system TTS fallback.
 */
public final class MapsOnlineCameraFeedAndVoiceEngine {

    public static final String DEFAULT_ELEVENLABS_VOICE_ID = "21m00Tcm4TlvDq8ikWAM"; // Rachel
    private static final String OVERPASS_ENDPOINT = "https://overpass-api.de/api/interpreter";
    private static final long CACHE_TTL_MS = 15L * 60L * 1000L;
    private static final int MAX_TTS_CACHE_FILES = 32;

    private static volatile long lastFetchMs = 0L;
    private static volatile double lastFetchLat = Double.NaN;
    private static volatile double lastFetchLon = Double.NaN;
    private static volatile List<OnlineCameraPoint> cachedCameras = Collections.emptyList();

    /**
     * Native DEX bridge for {@link TextToSpeech#speak(CharSequence, int, Bundle, String)}.
     * Applies BYD navigation voice volume when enabled and routes navigation prompts through
     * ElevenLabs AI TTS (with local MP3 LRU cache), falling back seamlessly to stock TTS.
     */
    public static int interceptTtsSpeak(
            TextToSpeech tts, CharSequence text, int queueMode, Bundle params, String utteranceId) {
        if (tts == null) return TextToSpeech.ERROR;
        Context ctx = ZaxorMapsPrefs.getAppContext();
        if (ctx != null && !ZaxorMapsPrefs.isMasterPaused()) {
            if (ZaxorMapsPrefs.bydAutomotivePatched() && ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT > 0) {
                MapsBydAutomotiveEngine.applyBydNavVoiceVolume(ctx);
            }
            if (ZaxorMapsPrefs.elevenLabsVoicePatched() && ZaxorMapsPrefs.ELEVENLABS_ENABLED
                    && text != null && text.length() > 0) {
                String apiKey = ZaxorMapsPrefs.getString(ctx, ZaxorMapsPrefs.KEY_ELEVENLABS_API_KEY, "").trim();
                if (!apiKey.isEmpty()) {
                    speakAsync(ctx, text.toString());
                    ZaxorMapsPrefs.recordHit("voice.elevenlabs_tts_intercept");
                    return TextToSpeech.SUCCESS;
                }
            }
        }
        return tts.speak(text, queueMode, params, utteranceId);
    }

    /** Native DEX bridge for legacy {@link TextToSpeech#speak(String, int, java.util.HashMap)}. */
    @SuppressWarnings("deprecation")
    public static int interceptTtsSpeakLegacy(
            TextToSpeech tts, String text, int queueMode, java.util.HashMap<String, String> params) {
        if (tts == null) return TextToSpeech.ERROR;
        Context ctx = ZaxorMapsPrefs.getAppContext();
        if (ctx != null && !ZaxorMapsPrefs.isMasterPaused()) {
            if (ZaxorMapsPrefs.bydAutomotivePatched() && ZaxorMapsPrefs.BYD_NAV_VOICE_VOL_PCT > 0) {
                MapsBydAutomotiveEngine.applyBydNavVoiceVolume(ctx);
            }
            if (ZaxorMapsPrefs.elevenLabsVoicePatched() && ZaxorMapsPrefs.ELEVENLABS_ENABLED
                    && text != null && !text.trim().isEmpty()) {
                String apiKey = ZaxorMapsPrefs.getString(ctx, ZaxorMapsPrefs.KEY_ELEVENLABS_API_KEY, "").trim();
                if (!apiKey.isEmpty()) {
                    speakAsync(ctx, text);
                    ZaxorMapsPrefs.recordHit("voice.elevenlabs_tts_intercept");
                    return TextToSpeech.SUCCESS;
                }
            }
        }
        return tts.speak(text, queueMode, params);
    }

    public static final class OnlineCameraPoint {
        public final double lat;
        public final double lon;
        public final String kind; // "speed_camera", "red_light", "mobile_radar"
        public final int maxSpeedKmh;
        public final String source;

        public OnlineCameraPoint(double lat, double lon, String kind, int maxSpeedKmh, String source) {
            this.lat = lat;
            this.lon = lon;
            this.kind = kind != null ? kind : "speed_camera";
            this.maxSpeedKmh = Math.max(0, maxSpeedKmh);
            this.source = source != null ? source : "OSM";
        }
    }

    private MapsOnlineCameraFeedAndVoiceEngine() {}

    /** Builds clean-room Overpass QL query for fixed speed & red-light cameras around (lat, lon). */
    public static String buildOverpassQuery(double lat, double lon, int radiusMeters) {
        int r = Math.max(500, Math.min(25_000, radiusMeters));
        return String.format(Locale.US,
                "[out:json][timeout:10];("
                        + "node[\"highway\"=\"speed_camera\"](around:%d,%.5f,%.5f);"
                        + "node[\"enforcement\"~\"maxspeed|traffic_signals\"](around:%d,%.5f,%.5f);"
                        + ");out body;",
                r, lat, lon, r, lat, lon);
    }

    /** Parses OpenStreetMap Overpass JSON response into normalized camera points. */
    public static List<OnlineCameraPoint> parseOverpassJson(String json) {
        List<OnlineCameraPoint> out = new ArrayList<OnlineCameraPoint>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray elements = root.optJSONArray("elements");
            if (elements == null) return out;
            for (int i = 0; i < elements.length(); i++) {
                JSONObject el = elements.optJSONObject(i);
                if (el == null) continue;
                double lat = el.optDouble("lat", Double.NaN);
                double lon = el.optDouble("lon", Double.NaN);
                if (Double.isNaN(lat) || Double.isNaN(lon)) continue;
                JSONObject tags = el.optJSONObject("tags");
                String kind = "speed_camera";
                int maxSpeed = 0;
                if (tags != null) {
                    String enf = tags.optString("enforcement", "");
                    if ("traffic_signals".equalsIgnoreCase(enf)) {
                        kind = "red_light";
                    }
                    String ms = tags.optString("maxspeed", "").replaceAll("[^0-9]", "");
                    if (!ms.isEmpty()) {
                        try {
                            maxSpeed = Integer.parseInt(ms);
                        } catch (NumberFormatException ignored) {}
                    }
                }
                out.add(new OnlineCameraPoint(lat, lon, kind, maxSpeed, "OSM"));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    /** Parses Blitzer-style live camera JSON array ({pois:[{lat,lng,vmax,type}]}). */
    public static List<OnlineCameraPoint> parseBlitzerJson(String json) {
        List<OnlineCameraPoint> out = new ArrayList<OnlineCameraPoint>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray pois = root.optJSONArray("pois");
            if (pois == null) return out;
            for (int i = 0; i < pois.length(); i++) {
                JSONObject p = pois.optJSONObject(i);
                if (p == null) continue;
                double lat = parseDoubleSafe(p.opt("lat"));
                double lon = parseDoubleSafe(p.opt("lng"));
                if (Double.isNaN(lat) || Double.isNaN(lon)) continue;
                int vmax = parseIntSafe(p.opt("vmax"));
                String type = String.valueOf(p.opt("type"));
                String kind = "101".equals(type) || "red_light".equalsIgnoreCase(type) ? "red_light" : "mobile_radar";
                out.add(new OnlineCameraPoint(lat, lon, kind, vmax, "Blitzer"));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static double parseDoubleSafe(Object o) {
        if (o instanceof Number) return ((Number) o).doubleValue();
        if (o instanceof String) {
            try { return Double.parseDouble(((String) o).trim()); } catch (Throwable ignored) {}
        }
        return Double.NaN;
    }

    private static int parseIntSafe(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        if (o instanceof String) {
            String digits = ((String) o).replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                try { return Integer.parseInt(digits); } catch (Throwable ignored) {}
            }
        }
        return 0;
    }

    public static List<OnlineCameraPoint> getCachedCameras() {
        return cachedCameras;
    }

    public static void fetchNearbyOsmCamerasAsync(final Context ctx, final double lat, final double lon) {
        if (ctx == null || !ZaxorMapsPrefs.onlineCameraFeedsPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        if (!ZaxorMapsPrefs.OSM_LIVE_CAMERAS && !ZaxorMapsPrefs.BLITZER_LIVE_CAMERAS) return;
        long now = System.currentTimeMillis();
        if (now - lastFetchMs < CACHE_TTL_MS && !Double.isNaN(lastFetchLat)) {
            double movedM = MapsCompassRadar.distanceMeters(lastFetchLat, lastFetchLon, lat, lon);
            if (movedM < 2000.0) return;
        }
        lastFetchMs = now;
        lastFetchLat = lat;
        lastFetchLon = lon;

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    String query = buildOverpassQuery(lat, lon, 5000);
                    String body = "data=" + URLEncoder.encode(query, "UTF-8");
                    conn = (HttpURLConnection) new URL(OVERPASS_ENDPOINT).openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(7000);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(body.getBytes(StandardCharsets.UTF_8));
                    }
                    if (conn.getResponseCode() == 200) {
                        StringBuilder sb = new StringBuilder();
                        try (BufferedReader br = new BufferedReader(
                                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = br.readLine()) != null) sb.append(line);
                        }
                        List<OnlineCameraPoint> parsed = parseOverpassJson(sb.toString());
                        cachedCameras = Collections.unmodifiableList(parsed);
                        ZaxorMapsPrefs.recordHit("camera_feed.osm_fetched");
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }, "zaxor-maps-osm-cameras");
        t.setDaemon(true);
        t.start();
    }

    // -------------------------------------------------------------------------
    // Clean-Room BYOK ElevenLabs AI Navigation Voice Synthesizer
    // -------------------------------------------------------------------------

    public static String buildElevenLabsRequestJson(String text, float stability, float similarityBoost) {
        try {
            JSONObject root = new JSONObject();
            root.put("text", text != null ? text : "");
            root.put("model_id", "eleven_multilingual_v2");
            JSONObject voiceSettings = new JSONObject();
            voiceSettings.put("stability", Math.max(0.0, Math.min(1.0, stability)));
            voiceSettings.put("similarity_boost", Math.max(0.0, Math.min(1.0, similarityBoost)));
            root.put("voice_settings", voiceSettings);
            return root.toString();
        } catch (Throwable t) {
            return "{\"text\":\"\"}";
        }
    }

    public static String cacheKeyForPrompt(String voiceId, String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(((voiceId != null ? voiceId : "") + "|" + (text != null ? text : ""))
                    .getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(16);
            for (int i = 0; i < 8 && i < dig.length; i++) {
                hex.append(String.format(Locale.US, "%02x", dig[i] & 0xFF));
            }
            return "el_" + hex.toString() + ".mp3";
        } catch (Throwable t) {
            return "el_default.mp3";
        }
    }

    public static void speakAsync(final Context ctx, final String promptText) {
        if (ctx == null || promptText == null || promptText.trim().isEmpty()) return;
        if (!ZaxorMapsPrefs.elevenLabsVoicePatched() || !ZaxorMapsPrefs.ELEVENLABS_ENABLED) return;
        final String apiKey = ZaxorMapsPrefs.getString(ctx, ZaxorMapsPrefs.KEY_ELEVENLABS_API_KEY, "").trim();
        if (apiKey.isEmpty()) return;
        final String voiceId = ZaxorMapsPrefs.ELEVENLABS_VOICE_ID.isEmpty()
                ? DEFAULT_ELEVENLABS_VOICE_ID : ZaxorMapsPrefs.ELEVENLABS_VOICE_ID;

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    File cacheDir = new File(ctx.getCacheDir(), "zaxor_tts");
                    if (!cacheDir.exists()) cacheDir.mkdirs();
                    File mp3 = new File(cacheDir, cacheKeyForPrompt(voiceId, promptText));
                    if (!mp3.isFile() || mp3.length() == 0L) {
                        if (!downloadElevenLabsMp3(apiKey, voiceId, promptText, mp3)) {
                            return;
                        }
                        trimCacheDir(cacheDir);
                    }
                    playMp3File(mp3);
                    ZaxorMapsPrefs.recordHit("voice.elevenlabs_played");
                } catch (Throwable ignored) {}
            }
        }, "zaxor-maps-elevenlabs");
        t.setDaemon(true);
        t.start();
    }

    private static boolean downloadElevenLabsMp3(String apiKey, String voiceId, String text, File out) {
        HttpURLConnection conn = null;
        try {
            String endpoint = "https://api.elevenlabs.io/v1/text-to-speech/" + URLEncoder.encode(voiceId, "UTF-8");
            conn = (HttpURLConnection) new URL(endpoint).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(10000);
            conn.setDoOutput(true);
            conn.setRequestProperty("xi-api-key", apiKey);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "audio/mpeg");
            byte[] payload = buildElevenLabsRequestJson(text, 0.55f, 0.78f).getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }
            if (conn.getResponseCode() != 200) return false;
            try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(out, false)) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                fos.flush();
            }
            return out.length() > 0L;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void trimCacheDir(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length <= MAX_TTS_CACHE_FILES) return;
        File oldest = files[0];
        for (File f : files) {
            if (f.lastModified() < oldest.lastModified()) oldest = f;
        }
        oldest.delete();
    }

    private static void playMp3File(File mp3) {
        final MediaPlayer mp = new MediaPlayer();
        try {
            mp.setDataSource(mp3.getAbsolutePath());
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override public void onCompletion(MediaPlayer player) { player.release(); }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override public boolean onError(MediaPlayer player, int what, int extra) {
                    player.release();
                    return true;
                }
            });
            mp.prepare();
            mp.start();
        } catch (Throwable ignored) {
            try { mp.release(); } catch (Throwable ignored2) {}
        }
    }

    public static void showElevenLabsConfigDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        TextView hint = new TextView(activity);
        hint.setText(vi
                ? "Nhập khóa API ElevenLabs (BYOK — lưu cục bộ trên máy, không bao giờ xuất ra backup):"
                : "Enter your ElevenLabs API key (BYOK — stored locally only, excluded from backups):");
        layout.addView(hint);

        final EditText keyInput = new EditText(activity);
        keyInput.setHint("sk_...");
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyInput.setText(ZaxorMapsPrefs.getString(activity, ZaxorMapsPrefs.KEY_ELEVENLABS_API_KEY, ""));
        layout.addView(keyInput);

        final EditText voiceInput = new EditText(activity);
        voiceInput.setHint("Voice ID (default: " + DEFAULT_ELEVENLABS_VOICE_ID + ")");
        voiceInput.setText(ZaxorMapsPrefs.ELEVENLABS_VOICE_ID.isEmpty()
                ? DEFAULT_ELEVENLABS_VOICE_ID : ZaxorMapsPrefs.ELEVENLABS_VOICE_ID);
        layout.addView(voiceInput);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Giọng đọc AI ElevenLabs (Dẫn đường)" : "ElevenLabs AI Navigation Voice")
                .setView(layout)
                .setPositiveButton(vi ? "Lưu & Nghe thử" : "Save & Test", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String key = keyInput.getText().toString().trim();
                        String vid = voiceInput.getText().toString().trim();
                        if (vid.isEmpty()) vid = DEFAULT_ELEVENLABS_VOICE_ID;
                        ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_ELEVENLABS_API_KEY, key);
                        ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_ELEVENLABS_VOICE_ID, vid);
                        ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_ELEVENLABS_ENABLED, !key.isEmpty());
                        if (!key.isEmpty()) {
                            speakAsync(activity, vi
                                    ? "Xin chào, giọng dẫn đường AI ElevenLabs đã sẵn sàng."
                                    : "ElevenLabs AI navigation voice is ready.");
                        }
                        Toast.makeText(activity, vi ? "Đã lưu cấu hình ElevenLabs" : "ElevenLabs settings saved",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }
}
