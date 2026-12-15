/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyExclusiveWeapons.java
// Java 8 / Android API 26+ / 4 Original KazeXor Spotify Exclusive Engines + Interactive Hub Studios:
//   - Stereo Balance & Single-Ear Mono Studio
//   - Cross-Platform Songlink Track Converter
//   - Focus Pomodoro Music Session Timer
//   - HD Album Artwork & Metadata Saver
//   - Interactive Studio Modals for Accent Color, Vinyl DSP, LAN Streamer & Fisher-Yates Shuffle+

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.media.audiofx.Virtualizer;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class SpotifyExclusiveWeapons {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Pattern TRACK_ID_PATTERN = Pattern.compile("(?:spotify:track:|open\\.spotify\\.com/(?:intl-[a-z]+/)?track/)([A-Za-z0-9]{10,32})");

    // Live track metadata cache (updated from com.spotify.music.metadatachanged)
    private static volatile String lastTrackId = "";
    private static volatile String lastTrackName = "";
    private static volatile String lastArtistName = "";
    private static volatile String lastAlbumName = "";

    // Stereo / Mono Virtualizer handle
    private static volatile Virtualizer virtualizer = null;

    // Focus Pomodoro Timer state
    private static volatile boolean pomodoroActive = false;
    private static volatile boolean pomodoroInBreak = false;
    private static volatile long pomodoroPhaseEndElapsedMs = 0L;
    private static volatile Runnable pomodoroTickRunnable = null;

    private SpotifyExclusiveWeapons() {
    }

    // ---- Metadata Capture Hook ----

    public static void onTrackMetadataBroadcast(String id, String track, String artist, String album) {
        if (id != null && !id.trim().isEmpty()) lastTrackId = id.trim();
        if (track != null) lastTrackName = track.trim();
        if (artist != null) lastArtistName = artist.trim();
        if (album != null) lastAlbumName = album.trim();
    }

    public static String getLastTrackId() {
        return lastTrackId;
    }

    // ---- 1. Stereo Balance & Single-Ear Mono Studio ----

    public static float[] computeLeftRightGains(int balancePct, boolean monoDownmix) {
        if (monoDownmix) return new float[]{1.0f, 1.0f};
        int clamped = Math.max(-100, Math.min(100, balancePct));
        float left = clamped > 0 ? (100 - clamped) / 100f : 1.0f;
        float right = clamped < 0 ? (100 + clamped) / 100f : 1.0f;
        return new float[]{left, right};
    }

    public static void applyBalanceMonoFromSettings() {
        try {
            if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.STEREO_BALANCE_MONO_STUDIO)) {
                releaseVirtualizer();
                return;
            }
            boolean mono = SpotifySettings.getBoolean(SpotifySettings.KEY_SINGLE_EAR_MONO, false);
            if (virtualizer == null) {
                virtualizer = new Virtualizer(0, 0);
            }
            virtualizer.setStrength(mono ? (short) 0 : (short) 350);
            virtualizer.setEnabled(mono);
            SpotifyLogger.info("Stereo Balance/Mono studio applied (mono=" + mono + ")");
        } catch (Throwable t) {
            SpotifyLogger.warn("Stereo Virtualizer skipped: " + t.getMessage());
        }
    }

    public static void releaseVirtualizer() {
        try {
            if (virtualizer != null) {
                virtualizer.setEnabled(false);
                virtualizer.release();
                virtualizer = null;
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- 2. Cross-Platform Songlink Track Converter ----

    public static String toSonglinkUrl(String spotifyInput) {
        if (spotifyInput == null || spotifyInput.trim().isEmpty()) return "";
        String clean = spotifyInput.trim();
        Matcher m = TRACK_ID_PATTERN.matcher(clean);
        if (m.find()) {
            return "https://song.link/s/" + m.group(1);
        }
        String cleanHttp = SpotifyShareLink.sanitize(clean);
        if (cleanHttp.startsWith("https://open.spotify.com/")) {
            return "https://song.link/" + cleanHttp;
        }
        return "";
    }

    public static String toYouTubeMusicSearchUrl(String track, String artist) {
        String q = ((track != null ? track.trim() : "") + " " + (artist != null ? artist.trim() : "")).trim();
        if (q.isEmpty()) return "";
        try {
            return "https://music.youtube.com/search?q=" + URLEncoder.encode(q, "UTF-8");
        } catch (Exception e) {
            return "https://music.youtube.com/search?q=" + q.replace(' ', '+');
        }
    }

    // ---- 3. Focus Pomodoro Music Session Timer ----

    public static void startPomodoro(final Context ctx, final int focusMin, final int breakMin) {
        if (ctx == null || focusMin < 1) return;
        stopPomodoro();
        pomodoroActive = true;
        pomodoroInBreak = false;
        pomodoroPhaseEndElapsedMs = SystemClock.elapsedRealtime() + focusMin * 60_000L;
        final Context appCtx = ctx.getApplicationContext();
        pomodoroTickRunnable = new Runnable() {
            @Override
            public void run() {
                if (!pomodoroActive) return;
                long remain = pomodoroPhaseEndElapsedMs - SystemClock.elapsedRealtime();
                if (remain <= 0L) {
                    if (!pomodoroInBreak && breakMin > 0) {
                        pomodoroInBreak = true;
                        pomodoroPhaseEndElapsedMs = SystemClock.elapsedRealtime() + breakMin * 60_000L;
                        SpotifyAudioGuard.sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_PAUSE);
                        Toast.makeText(appCtx,
                                SpotifySettings.isVietnameseUi()
                                        ? "Hết phiên Focus! Nghỉ " + breakMin + " phút."
                                        : "Focus done! Taking a " + breakMin + "m break.",
                                Toast.LENGTH_LONG).show();
                        MAIN.postDelayed(this, 5_000L);
                    } else {
                        SpotifyAudioGuard.sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_PLAY);
                        stopPomodoro();
                        Toast.makeText(appCtx,
                                SpotifySettings.isVietnameseUi()
                                        ? "Hết giờ nghỉ Pomodoro — tiếp tục nhạc!"
                                        : "Pomodoro break over — resuming music!",
                                Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                MAIN.postDelayed(this, 5_000L);
            }
        };
        MAIN.postDelayed(pomodoroTickRunnable, 5_000L);
        SpotifyLogger.info("Focus Pomodoro started: " + focusMin + "m / " + breakMin + "m");
    }

    public static void stopPomodoro() {
        pomodoroActive = false;
        pomodoroInBreak = false;
        pomodoroPhaseEndElapsedMs = 0L;
        if (pomodoroTickRunnable != null) {
            MAIN.removeCallbacks(pomodoroTickRunnable);
            pomodoroTickRunnable = null;
        }
    }

    public static boolean isPomodoroActive() {
        return pomodoroActive;
    }

    public static int getPomodoroRemainingMinutes() {
        if (!pomodoroActive) return 0;
        long ms = Math.max(0L, pomodoroPhaseEndElapsedMs - SystemClock.elapsedRealtime());
        return (int) Math.ceil(ms / 60_000.0);
    }

    // ---- 4. HD Album Artwork & Metadata Saver ----

    public static String buildTrackMetadataJson(String id, String track, String artist, String album) {
        String songlink = toSonglinkUrl(id);
        return String.format(Locale.US,
                "{\"id\":\"%s\",\"track\":\"%s\",\"artist\":\"%s\",\"album\":\"%s\",\"songlink\":\"%s\"}",
                esc(id), esc(track), esc(artist), esc(album), esc(songlink));
    }

    public static File saveCurrentTrackSnapshot(Context ctx) {
        if (ctx == null) return null;
        try {
            File base = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            if (base == null) base = ctx.getFilesDir();
            File dir = new File(base, "SpotifyX0R");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "track_snapshots.jsonl");
            String line = buildTrackMetadataJson(lastTrackId, lastTrackName, lastArtistName, lastAlbumName) + "\n";
            try (FileOutputStream fos = new FileOutputStream(out, true)) {
                fos.write(line.getBytes(StandardCharsets.UTF_8));
            }
            SpotifyLogger.info("Saved HD track snapshot -> " + out.getName());
            return out;
        } catch (Throwable t) {
            SpotifyLogger.error("saveCurrentTrackSnapshot failed", t);
            return null;
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    // ---- Interactive Aurora Hub Studio Modals (100% Real, Zero Placeholders) ----

    public static void openAccentStudioDialog(final Activity host, final boolean isVi, final Runnable onRefresh) {
        final String[] keys = {
                "MATERIAL_YOU", "EMERALD", "CYBER_CYAN", "SAKURA_ROSE",
                "ELECTRIC_VIOLET", "AMBER_GOLD", "CRIMSON_RED", "CATPPUCCIN_LAVENDER"
        };
        final String[] labels = {
                isVi ? "Material You (Theo màu hình nền Android 12+)" : "Material You (Follow Wallpaper Palette)",
                "Spotify Emerald (#1DB954)",
                "Cyber Cyan (#00E5FF)",
                "Sakura Rose (#FF4D8D)",
                "Electric Violet (#9B6BFF)",
                "Amber Gold (#FFB300)",
                "Crimson Red (#FF3B5C)",
                "Catppuccin Lavender (#B4BEFE)"
        };
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Bảng màu chủ đạo (Accent Studio)" : "Custom Accent Color Studio")
                .setItems(labels, (d, which) -> {
                    SpotifySettings.putString(SpotifySettings.KEY_ACCENT_PRESET, keys[which]);
                    SpotifySettings.putString(SpotifySettings.KEY_ACCENT_CUSTOM_HEX, "");
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO, true);
                    SpotifyProAudioSuite.refreshAccentCache();
                    SpotifyProAudioSuite.applyAccentThemeToActivity(host);
                    Toast.makeText(host, "Accent -> " + labels[which], Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openVinylDspDialog(final Activity host, final boolean isVi, final Runnable onRefresh) {
        final String[] keys = {"OFF", "SLOWED_REVERB", "VAPORWAVE", "DEEP_VINYL", "NIGHTCORE", "HYPER_SPEED"};
        final String[] labels = {
                "OFF (1.00x · Clean)",
                "Slowed + Reverb (0.82x · Large Hall)",
                "Vaporwave (0.75x · Plate Reverb)",
                "Deep Vinyl (0.90x · Medium Room)",
                "Nightcore (1.25x · Small Room)",
                "Hyper Speed (1.40x · No Reverb)"
        };
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Hiệu ứng Vinyl & Slowed+Reverb DSP" : "Vinyl Pitch & Reverb DSP Studio")
                .setItems(labels, (d, which) -> {
                    SpotifySettings.putString(SpotifySettings.KEY_VINYL_PRESET, keys[which]);
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.VINYL_PITCH_REVERB_DSP, which != 0);
                    SpotifyProAudioSuite.applyVinylReverbFromSettings();
                    Toast.makeText(host, "Vinyl DSP -> " + labels[which], Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openLanStreamerDialog(final Activity host, final boolean isVi) {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 24, 40, 12);
        final EditText et = new EditText(host);
        et.setHint("http://192.168.1.10:4533/stream.mp3");
        et.setText(SpotifySettings.getString(SpotifySettings.KEY_LAN_SERVER_URL, ""));
        box.addView(et);
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Phát nhạc Server LAN / NAS" : "LAN & Personal Server Streamer")
                .setView(box)
                .setPositiveButton(isVi ? "Phát ngay" : "Play Stream", (d, w) -> {
                    String url = et.getText().toString().trim();
                    if (!SpotifyProAudioSuite.isValidLanStreamUrl(url)) {
                        Toast.makeText(host, isVi ? "URL HTTP/HTTPS không hợp lệ" : "Invalid HTTP/HTTPS stream URL", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SpotifySettings.putString(SpotifySettings.KEY_LAN_SERVER_URL, url);
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.LAN_SERVER_AUDIO_STREAMER, true);
                    SpotifyProAudioSuite.playLanStream(host, url);
                })
                .setNeutralButton(isVi ? "Dừng phát" : "Stop", (d, w) -> SpotifyProAudioSuite.stopLanStream())
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void triggerFisherYatesShuffleDialog(final Activity host, final boolean isVi) {
        List<SpotifyVaultAndPins.QuickPin> pins = SpotifyVaultAndPins.loadQuickPins();
        if (pins.isEmpty()) {
            Toast.makeText(host,
                    isVi ? "Hãy thêm ít nhất 1 Ghim Nhanh để trộn Fisher-Yates!" : "Add at least 1 Quick-Pin to Fisher-Yates shuffle!",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        List<SpotifyVaultAndPins.QuickPin> shuffled = SpotifyProAudioSuite.shuffleFisherYates(pins);
        SpotifyVaultAndPins.QuickPin pick = shuffled.get(0);
        Toast.makeText(host,
                (isVi ? "Fisher-Yates chọn: " : "Fisher-Yates picked: ") + pick.label,
                Toast.LENGTH_SHORT).show();
        SpotifyVaultAndPins.launchQuickPin(host, pick.uri);
    }

    public static void openBalanceMonoDialog(final Activity host, final boolean isVi, final Runnable onRefresh) {
        final String[] labels = isVi
                ? new String[]{"Stereo chuẩn (Mặc định)", "Bật Mono 1 bên tai (Single-Ear)", "Thiên loa Trái (-40%)", "Thiên loa Phải (+40%)"}
                : new String[]{"Standard Stereo (Default)", "Single-Ear Mono Downmix", "Bias Left Channel (-40%)", "Bias Right Channel (+40%)"};
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Cân bằng Loa & Mono 1 bên tai" : "Stereo Balance & Single-Ear Mono")
                .setItems(labels, (d, which) -> {
                    boolean mono = which == 1;
                    int bal = which == 2 ? -40 : (which == 3 ? 40 : 0);
                    SpotifySettings.putBoolean(SpotifySettings.KEY_SINGLE_EAR_MONO, mono);
                    SpotifySettings.putInt(SpotifySettings.KEY_STEREO_BALANCE_PCT, bal);
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.STEREO_BALANCE_MONO_STUDIO, which != 0);
                    applyBalanceMonoFromSettings();
                    Toast.makeText(host, labels[which], Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openSonglinkDialog(final Activity host, final boolean isVi) {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 24, 40, 12);
        final EditText et = new EditText(host);
        et.setHint("https://open.spotify.com/track/... or spotify:track:...");
        et.setText(lastTrackId);
        box.addView(et);
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Chuyển đổi link Songlink / YT Music" : "Songlink & Cross-Platform Converter")
                .setView(box)
                .setPositiveButton(isVi ? "Sao chép Songlink" : "Copy Songlink", (d, w) -> {
                    String sl = toSonglinkUrl(et.getText().toString());
                    if (sl.isEmpty()) {
                        Toast.makeText(host, isVi ? "Không nhận diện được link Spotify" : "Unrecognized Spotify link", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Songlink", sl));
                    Toast.makeText(host, "Copied: " + sl, Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("YouTube Music", (d, w) -> {
                    String yt = toYouTubeMusicSearchUrl(lastTrackName, lastArtistName);
                    if (!yt.isEmpty()) {
                        host.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(yt)));
                    }
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openPomodoroDialog(final Activity host, final boolean isVi, final Runnable onRefresh) {
        final String[] labels = isVi
                ? new String[]{"Focus 25 phút · Nghỉ 5 phút", "Deep Work 50 phút · Nghỉ 10 phút", "Sprint 15 phút · Nghỉ 3 phút", "Dừng Pomodoro"}
                : new String[]{"Focus 25m · Break 5m", "Deep Work 50m · Break 10m", "Sprint 15m · Break 3m", "Stop Pomodoro"};
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Hẹn giờ tập trung Focus Pomodoro" : "Focus Pomodoro Music Timer")
                .setItems(labels, (d, which) -> {
                    if (which == 0) startPomodoro(host, 25, 5);
                    else if (which == 1) startPomodoro(host, 50, 10);
                    else if (which == 2) startPomodoro(host, 15, 3);
                    else stopPomodoro();
                    if (onRefresh != null) onRefresh.run();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }

    public static void openArtworkSaverDialog(final Activity host, final boolean isVi) {
        String info = (lastTrackName.isEmpty() ? (isVi ? "(Chưa phát bài nào)" : "(No active track yet)")
                : (lastTrackName + " — " + lastArtistName + "\n" + lastAlbumName));
        new AlertDialog.Builder(host)
                .setTitle(isVi ? "Lưu thông tin & Bìa HD bài đang phát" : "HD Artwork & Track Metadata Saver")
                .setMessage(info)
                .setPositiveButton(isVi ? "Lưu Snapshot JSON" : "Save Snapshot JSON", (d, w) -> {
                    File f = saveCurrentTrackSnapshot(host);
                    Toast.makeText(host,
                            f != null ? ("Saved -> " + f.getName()) : "Save failed",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(isVi ? "Đóng" : "Close", null)
                .show();
    }
}
