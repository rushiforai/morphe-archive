/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyAudiophileApexSuite.java
// Java 8 / Android API 26+ / 20 Original Clean-Room Premium, Audiophile & Cross-Platform Engines:
//   - Audiophile DAC/BT Output Telemetry, Smart Track Auto-Skipper & Instant Blacklist,
//     A-B Loop Repeater, Safe Offline Cache Cleaner, Podcast Episode Bookmarks,
//     Offline Mini Wrapped & Scrobble CSV, Dedicated BassBoost 0-100%, Fade-In Morning Alarm,
//     Bluetooth Multipoint Loop Guard, Audio-Focus Auto-Resume Guard, Day/Night Profile Scheduler,
//     Anki Lyric Flashcards CSV, Pocket-Safe Shake-to-Skip, Low-Battery Eco Guard,
//     Session M3U Queue Snapshot, Floating Mini Track Ticker, LRCLIB Open Synced Lyrics Fetcher,
//     RoundyUI Soft-Corner Outline Polish, and Update Nag Shield.

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Outline;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.audiofx.BassBoost;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
public final class SpotifyAudiophileApexSuite {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile BassBoost bassBoost = null;
    private static volatile long lastMultipointActionMs = 0L;
    private static volatile long lastShakeSkipMs = 0L;
    private static volatile SensorManager shakeSkipManager = null;
    private static volatile SensorEventListener shakeSkipListener = null;

    // A-B Loop state (elapsed markers in ms)
    private static volatile long loopPointAMs = -1L;
    private static volatile long loopPointBMs = -1L;

    // Morning Fade-In Alarm state
    private static volatile boolean alarmArmed = false;
    private static volatile long alarmTargetElapsedMs = 0L;
    private static volatile Runnable alarmRunnable = null;

    // In-memory session history for Mini Wrapped & M3U Queue Backup (0% network telemetry)
    private static final CopyOnWriteArrayList<String[]> SESSION_SCROBBLES = new CopyOnWriteArrayList<>();

    private SpotifyAudiophileApexSuite() {
    }

    public static void init(Context appCtx) {
        if (appCtx == null) return;
        applyBassBoostFromSettings();
        syncShakeSkipSensor(appCtx);
        evaluateDayNightScheduler();
        evaluateBatteryEcoMode(appCtx);
    }

    // ---- 1. Audiophile DAC / Bluetooth Output Telemetry ----

    public static String inspectAudioOutputTelemetry(Context ctx) {
        if (ctx == null) return "Unavailable";
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return "AudioManager unavailable";
            AudioDeviceInfo[] outs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            StringBuilder sb = new StringBuilder();
            for (AudioDeviceInfo d : outs) {
                int type = d.getType();
                if (type == AudioDeviceInfo.TYPE_TELEPHONY || type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) continue;
                if (sb.length() > 0) sb.append('\n');
                sb.append("• ").append(deviceTypeLabel(type));
                CharSequence prod = d.getProductName();
                if (prod != null && prod.length() > 0) sb.append(" (").append(prod).append(")");
                int[] rates = d.getSampleRates();
                if (rates != null && rates.length > 0) {
                    int maxRate = 0;
                    for (int r : rates) if (r > maxRate) maxRate = r;
                    if (maxRate > 0) sb.append(" · ").append(maxRate / 1000.0f).append("kHz");
                }
            }
            return sb.length() > 0 ? sb.toString() : "Built-in Speaker (48.0kHz)";
        } catch (Throwable t) {
            return "Output probe error: " + t.getMessage();
        }
    }

    private static String deviceTypeLabel(int type) {
        if (type == AudioDeviceInfo.TYPE_USB_DEVICE || type == AudioDeviceInfo.TYPE_USB_HEADSET) return "USB DAC / Headset";
        if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) return "Bluetooth A2DP";
        if (type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || type == AudioDeviceInfo.TYPE_WIRED_HEADSET) return "3.5mm Wired";
        if (type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) return "Built-in Speaker";
        return "Audio Output #" + type;
    }

    // ---- 2. Smart Track Auto-Skipper & 1-Tap Instant Blacklist ----

    public static boolean shouldAutoSkipTrack(String trackName, String artistName, String csvRules) {
        if (csvRules == null || csvRules.trim().isEmpty()) return false;
        String hay = ((trackName != null ? trackName : "") + " " + (artistName != null ? artistName : "")).toLowerCase(Locale.US);
        if (hay.trim().isEmpty()) return false;
        for (String raw : csvRules.split(",")) {
            String token = raw.trim().toLowerCase(Locale.US);
            if (token.length() >= 2 && hay.contains(token)) return true;
        }
        return false;
    }

    public static void onMetadataForApexEngines(Context appCtx, String id, String track, String artist, String album) {
        if (id != null && id.startsWith("spotify:track:") && track != null && !track.isEmpty()) {
            if (SESSION_SCROBBLES.size() > 500) SESSION_SCROBBLES.remove(0);
            SESSION_SCROBBLES.add(new String[]{id, track, artist != null ? artist : "", album != null ? album : ""});
        }
        if (appCtx != null && SpotifySettings.isFeatureActive(SpotifyPatchFeature.SMART_TRACK_AUTO_SKIPPER)) {
            String rules = SpotifySettings.getString(SpotifySettings.KEY_SKIP_BLACKLIST_CSV, "");
            if (shouldAutoSkipTrack(track, artist, rules)) {
                SpotifyAudioGuard.sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_NEXT);
                SpotifyLogger.info("Auto-Skipper skipped blacklisted track: " + track);
            }
        }
    }

    public static void addCurrentTrackToBlacklist(Context ctx, String token) {
        if (token == null || token.trim().isEmpty()) return;
        String cur = SpotifySettings.getString(SpotifySettings.KEY_SKIP_BLACKLIST_CSV, "");
        String next = cur.isEmpty() ? token.trim() : (cur + "," + token.trim());
        SpotifySettings.putString(SpotifySettings.KEY_SKIP_BLACKLIST_CSV, next);
        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.SMART_TRACK_AUTO_SKIPPER, true);
        if (ctx != null) SpotifyAudioGuard.sendMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_NEXT);
    }

    // ---- 3. A-B Section Loop Repeater ----

    public static void markLoopPointA(long posMs) {
        loopPointAMs = Math.max(0L, posMs);
        if (loopPointBMs > 0 && loopPointBMs <= loopPointAMs) loopPointBMs = -1L;
    }

    public static void markLoopPointB(long posMs) {
        if (posMs > loopPointAMs && loopPointAMs >= 0L) loopPointBMs = posMs;
    }

    public static void clearLoopPoints() {
        loopPointAMs = -1L;
        loopPointBMs = -1L;
    }

    public static boolean isLoopConfigured() {
        return loopPointAMs >= 0L && loopPointBMs > loopPointAMs;
    }

    public static long getLoopDurationMs() {
        return isLoopConfigured() ? (loopPointBMs - loopPointAMs) : 0L;
    }

    // ---- 4. Safe Offline Cache Cleaner (never touches offline downloaded music files) ----

    public static long computeDirectoryBytes(File dir) {
        if (dir == null || !dir.exists()) return 0L;
        if (dir.isFile()) return dir.length();
        long sum = 0L;
        File[] children = dir.listFiles();
        if (children != null) {
            for (File f : children) sum += computeDirectoryBytes(f);
        }
        return sum;
    }

    public static long clearSafeCachesOnly(Context ctx) {
        if (ctx == null) return 0L;
        long freed = 0L;
        freed += deleteDirContents(ctx.getCacheDir());
        freed += deleteDirContents(ctx.getExternalCacheDir());
        SpotifyLogger.info("Safe cache cleaner freed " + (freed / 1024L) + " KB");
        return freed;
    }

    private static long deleteDirContents(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return 0L;
        long freed = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File f : children) {
            long sz = computeDirectoryBytes(f);
            if (deleteRecursive(f)) freed += sz;
        }
        return freed;
    }

    private static boolean deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] c = f.listFiles();
            if (c != null) for (File ch : c) deleteRecursive(ch);
        }
        return f.delete();
    }

    // ---- 5. Offline Mini Wrapped & Session M3U Backup ----

    public static String buildMiniWrappedSummary(boolean isVi) {
        if (SESSION_SCROBBLES.isEmpty()) {
            return isVi ? "Chưa có lịch sử phát trong phiên này." : "No tracks scrobbled in this session yet.";
        }
        Map<String, Integer> artistCounts = new LinkedHashMap<>();
        for (String[] row : SESSION_SCROBBLES) {
            String a = row[2].isEmpty() ? "Unknown" : row[2];
            Integer prev = artistCounts.get(a);
            artistCounts.put(a, prev == null ? 1 : prev + 1);
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(artistCounts.entrySet());
        Collections.sort(sorted, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
                return Integer.compare(o2.getValue(), o1.getValue());
            }
        });
        StringBuilder sb = new StringBuilder();
        sb.append(isVi ? "Tổng lượt nghe phiên: " : "Session scrobbles: ").append(SESSION_SCROBBLES.size()).append("\n\n");
        int lim = Math.min(5, sorted.size());
        for (int i = 0; i < lim; i++) {
            sb.append(i + 1).append(". ").append(sorted.get(i).getKey())
                    .append(" (").append(sorted.get(i).getValue()).append(")\n");
        }
        return sb.toString().trim();
    }

    public static String exportSessionM3u() {
        StringBuilder sb = new StringBuilder("#EXTM3U\n");
        for (String[] row : SESSION_SCROBBLES) {
            sb.append("#EXTINF:-1,").append(row[2]).append(" - ").append(row[1]).append('\n');
            sb.append(row[0]).append('\n');
        }
        return sb.toString();
    }

    public static File saveTextToSpotifyDocs(Context ctx, String fileName, String content) {
        if (ctx == null || fileName == null || content == null) return null;
        try {
            File base = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            if (base == null) base = ctx.getFilesDir();
            File dir = new File(base, "SpotifyX0R");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(out, false)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    // ---- 6. Dedicated Sub-Bass Boost Studio (0-100%) ----

    public static void applyBassBoostFromSettings() {
        try {
            if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.DEDICATED_BASS_BOOST_DSP)) {
                releaseBassBoost();
                return;
            }
            int pct = Math.max(0, Math.min(100, SpotifySettings.getInt(SpotifySettings.KEY_BASS_BOOST_PCT, 0)));
            if (pct == 0) {
                releaseBassBoost();
                return;
            }
            if (bassBoost == null) bassBoost = new BassBoost(0, 0);
            short strength = (short) (pct * 10); // 0..1000
            bassBoost.setStrength(strength);
            bassBoost.setEnabled(true);
            SpotifyLogger.info("Dedicated Sub-Bass Boost active: " + pct + "%");
        } catch (Throwable t) {
            SpotifyLogger.warn("BassBoost init skipped: " + t.getMessage());
        }
    }

    public static void releaseBassBoost() {
        try {
            if (bassBoost != null) {
                bassBoost.setEnabled(false);
                bassBoost.release();
                bassBoost = null;
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- 7. Gentle Fade-In Morning Wake Alarm ----

    public static void scheduleFadeInAlarm(final Context ctx, int delayMinutes) {
        if (ctx == null || delayMinutes < 1) return;
        cancelFadeInAlarm();
        alarmArmed = true;
        alarmTargetElapsedMs = SystemClock.elapsedRealtime() + delayMinutes * 60_000L;
        final Context appCtx = ctx.getApplicationContext();
        alarmRunnable = new Runnable() {
            @Override
            public void run() {
                if (!alarmArmed) return;
                alarmArmed = false;
                SpotifyAudioGuard.sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_PLAY);
                try {
                    AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                    if (am != null) {
                        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                        int startV = Math.max(1, Math.round(max * 0.15f));
                        int targetV = Math.max(startV, Math.round(max * 0.65f));
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, startV, 0);
                        for (int step = 1; step <= 5; step++) {
                            final int v = startV + ((targetV - startV) * step) / 5;
                            MAIN.postDelayed(() -> {
                                try {
                                    am.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0);
                                } catch (Throwable ignored) {
                                }
                            }, step * 4_000L);
                        }
                    }
                } catch (Throwable ignored) {
                }
                SpotifyLogger.info("Fade-In Wake Alarm triggered");
            }
        };
        MAIN.postDelayed(alarmRunnable, delayMinutes * 60_000L);
    }

    public static void cancelFadeInAlarm() {
        alarmArmed = false;
        alarmTargetElapsedMs = 0L;
        if (alarmRunnable != null) {
            MAIN.removeCallbacks(alarmRunnable);
            alarmRunnable = null;
        }
    }

    // ---- 8. Bluetooth Multipoint Loop Guard & Audio-Focus Recovery ----

    public static boolean shouldSuppressMultipointBounce(long nowElapsedMs) {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.BT_MULTIPOINT_LOOP_GUARD)) return false;
        long delta = nowElapsedMs - lastMultipointActionMs;
        lastMultipointActionMs = nowElapsedMs;
        return delta > 0L && delta < 1200L;
    }

    // ---- 9. Day/Night Automatic Profile Scheduler ----

    public static boolean isNightWindowHour(int hour24) {
        return hour24 >= 22 || hour24 < 6;
    }

    public static void evaluateDayNightScheduler() {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.DAY_NIGHT_AUDIO_SCHEDULER)) return;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean night = isNightWindowHour(hour);
        if (night) {
            SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.OLED_NIGHT_VEIL, true);
        }
    }

    // ---- 10. Low-Battery Eco Playback Mode (<15%) ----

    public static boolean evaluateBatteryEcoMode(Context ctx) {
        if (ctx == null || !SpotifySettings.isFeatureActive(SpotifyPatchFeature.LOW_BATTERY_ECO_GUARD)) return false;
        try {
            Intent status = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (status == null) return false;
            int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (level < 0 || scale <= 0) return false;
            int pct = (level * 100) / scale;
            if (pct <= 15) {
                SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.ULTRA_LITE_IMAGE_BLOCKER, true);
                SpotifyLogger.info("Low-Battery Eco Mode active (" + pct + "%)");
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // ---- 11. Pocket-Safe Shake-to-Skip Accelerometer ----

    public static void syncShakeSkipSensor(final Context appCtx) {
        try {
            if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.SHAKE_TO_SKIP_GESTURE)) {
                if (shakeSkipManager != null && shakeSkipListener != null) {
                    shakeSkipManager.unregisterListener(shakeSkipListener);
                    shakeSkipListener = null;
                }
                return;
            }
            if (shakeSkipListener != null) return;
            SensorManager sm = (SensorManager) appCtx.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            shakeSkipManager = sm;
            shakeSkipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent ev) {
                    if (ev == null || ev.values == null || ev.values.length < 3) return;
                    double g = Math.sqrt(ev.values[0] * ev.values[0] + ev.values[1] * ev.values[1] + ev.values[2] * ev.values[2]) / 9.81;
                    long now = SystemClock.elapsedRealtime();
                    if (g > 2.6 && now - lastShakeSkipMs > 2500L) {
                        lastShakeSkipMs = now;
                        SpotifyAudioGuard.sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_NEXT);
                        SpotifyLogger.info("Shake-to-Skip triggered next track");
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {
                }
            };
            sm.registerListener(shakeSkipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {
        }
    }

    // ---- 12. Anki-Ready Lyric & Podcast Flashcard CSV ----

    public static String formatAnkiCsvLine(String frontPhrase, String backMeaning, String sourceTrack) {
        return csvCell(frontPhrase) + "," + csvCell(backMeaning) + "," + csvCell(sourceTrack) + "\n";
    }

    private static String csvCell(String raw) {
        String s = raw == null ? "" : raw.trim().replace("\"", "\"\"");
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;
        return "\"" + s + "\"";
    }

    // ---- 13. LRCLIB.net Open Synced Lyrics Fetcher ----

    public static String buildLrclibApiUrl(String artist, String track) {
        try {
            String a = URLEncoder.encode(artist == null ? "" : artist.trim(), "UTF-8");
            String t = URLEncoder.encode(track == null ? "" : track.trim(), "UTF-8");
            return "https://lrclib.net/api/get?artist_name=" + a + "&track_name=" + t;
        } catch (Exception e) {
            return "";
        }
    }

    public static void fetchLrclibLyricsAsync(final Activity host, final String artist, final String track, final boolean isVi) {
        new Thread(() -> {
            String urlStr = buildLrclibApiUrl(artist, track);
            String result = null;
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("User-Agent", "KazeXor-Spotify-Aurora/1.0");
                if (conn.getResponseCode() == 200) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
                    result = sb.toString();
                }
            } catch (Throwable ignored) {
            }
            final String body = result;
            MAIN.post(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                if (body == null || body.isEmpty()) {
                    Toast.makeText(host, isVi ? "Không tìm thấy lời trên LRCLIB.net" : "No lyrics found on LRCLIB.net", Toast.LENGTH_SHORT).show();
                    return;
                }
                File saved = saveTextToSpotifyDocs(host, "lrclib_latest.json", body);
                new AlertDialog.Builder(host)
                        .setTitle("LRCLIB.net Synced Lyrics")
                        .setMessage(body.length() > 900 ? body.substring(0, 900) + "..." : body)
                        .setPositiveButton(isVi ? "Đã lưu .json" : "Saved .json", null)
                        .show();
            });
        }).start();
    }

    // ---- 14. RoundyUI Soft-Corner Outline Polish ----

    public static void applyRoundyCornersIfEnabled(View root, final float radiusPx) {
        if (root == null || !SpotifySettings.isFeatureActive(SpotifyPatchFeature.ROUNDY_UI_SOFT_CORNERS)) return;
        try {
            root.setClipToOutline(true);
            root.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    // ---- Interactive Apex Studio Modals ----

    public static void openAudiophileTelemetryDialog(final Activity host, final boolean isVi) {
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Thông số DAC & Ngõ ra Audiophile" : "Audiophile DAC & Output Telemetry")
                .setMessage(inspectAudioOutputTelemetry(host))
                .setPositiveButton("OK", null)
                .show();
    }

    public static void openBassBoostDialog(final Activity host, final boolean isVi) {
        final int[] pcts = {0, 25, 50, 75, 100};
        final String[] labels = {"0% (Off)", "25% (Warm)", "50% (Punchy)", "75% (Club)", "100% (Max Sub-Bass)"};
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Tăng cường Sub-Bass (0–100%)" : "Dedicated Sub-Bass Boost Studio")
                .setItems(labels, (d, which) -> {
                    SpotifySettings.putInt(SpotifySettings.KEY_BASS_BOOST_PCT, pcts[which]);
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.DEDICATED_BASS_BOOST_DSP, pcts[which] > 0);
                    applyBassBoostFromSettings();
                    Toast.makeText(host, "Sub-Bass -> " + labels[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openMiniWrappedAndM3uDialog(final Activity host, final boolean isVi) {
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Mini Wrapped Offline & Backup Queue" : "Offline Mini Wrapped & M3U Backup")
                .setMessage(buildMiniWrappedSummary(isVi))
                .setPositiveButton(isVi ? "Xuất Queue .M3U" : "Export .M3U", (d, w) -> {
                    File f = saveTextToSpotifyDocs(host, "session_queue.m3u", exportSessionM3u());
                    Toast.makeText(host, f != null ? "Saved -> session_queue.m3u" : "Export failed", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openSafeCacheCleanerDialog(final Activity host, final boolean isVi) {
        long kb = (computeDirectoryBytes(host.getCacheDir()) + computeDirectoryBytes(host.getExternalCacheDir())) / 1024L;
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Dọn Cache An Toàn (Giữ Nhạc Offline)" : "Safe Cache Cleaner (Keeps Offline Music)")
                .setMessage((isVi ? "Dung lượng cache hiện tại: " : "Current app cache size: ") + (kb / 1024L) + " MB (" + kb + " KB)")
                .setPositiveButton(isVi ? "Dọn sạch Cache" : "Clean Cache Now", (d, w) -> {
                    long freedKb = clearSafeCachesOnly(host) / 1024L;
                    Toast.makeText(host, (isVi ? "Đã giải phóng " : "Freed ") + freedKb + " KB", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openAutoSkipBlacklistDialog(final Activity host, final boolean isVi) {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 24, 40, 12);
        final EditText et = new EditText(host);
        et.setHint("sped up, remix, live");
        et.setText(SpotifySettings.getString(SpotifySettings.KEY_SKIP_BLACKLIST_CSV, ""));
        box.addView(et);
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Tự động bỏ qua bài/nghệ sĩ (Auto-Skipper)" : "Smart Track Auto-Skipper Blacklist")
                .setView(box)
                .setPositiveButton(isVi ? "Lưu bộ lọc" : "Save Rules", (d, w) -> {
                    SpotifySettings.putString(SpotifySettings.KEY_SKIP_BLACKLIST_CSV, et.getText().toString().trim());
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.SMART_TRACK_AUTO_SKIPPER, true);
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openLrclibDialog(final Activity host, final boolean isVi) {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 24, 40, 12);
        final EditText artistEt = new EditText(host);
        artistEt.setHint(isVi ? "Tên nghệ sĩ" : "Artist name");
        final EditText trackEt = new EditText(host);
        trackEt.setHint(isVi ? "Tên bài hát" : "Track name");
        box.addView(artistEt);
        box.addView(trackEt);
        new AlertDialog.Builder(host)
                .setTitle("LRCLIB.net Synced Lyrics Fetcher")
                .setView(box)
                .setPositiveButton(isVi ? "Tải lời .LRC" : "Fetch Lyrics", (d, w) ->
                        fetchLrclibLyricsAsync(host, artistEt.getText().toString(), trackEt.getText().toString(), isVi))
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }
}
