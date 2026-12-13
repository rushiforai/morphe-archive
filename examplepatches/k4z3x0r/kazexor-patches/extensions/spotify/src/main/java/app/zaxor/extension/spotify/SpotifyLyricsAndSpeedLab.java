/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyLyricsAndSpeedLab.java
// Java / Android API 26+ / Spotify Lyrics Copy & Timed .LRC Exporter + Custom Music/Podcast Speed Studio

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Clean-room Spotify X0R studio for:
 * 1. Capturing/copying lyrics and exporting timed {@code .lrc} / {@code .txt} files cleanly via
 *    Android scoped storage ({@code Documents/SpotifyX0R}).
 * 2. Live Custom Music & Podcast Playback Speed presets ({@code 0.5x} – {@code 3.0x}).
 */
@SuppressWarnings("unused")
public final class SpotifyLyricsAndSpeedLab {

    private static final String PREFS = "x0r_spotify_lyrics_speed";
    private static final String KEY_SPEED_X100 = "sp_custom_speed_x100";
    private static final String KEY_PITCH_LOCK = "sp_speed_pitch_lock";
    private static final int MAX_LYRICS_LINES = 300;

    private static volatile String currentTrackTitle = "Spotify_Track";
    private static final CopyOnWriteArrayList<String> CAPTURED_LYRICS = new CopyOnWriteArrayList<>();

    private SpotifyLyricsAndSpeedLab() {
    }

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx.getApplicationContext() : SpotifySettings.getAppContext();
        if (c == null) return null;
        try {
            return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── 1. Lyrics Copy & Timed .LRC Exporter ─────────────────────────────────

    public static void setCurrentTrackTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            currentTrackTitle = title.trim();
        }
    }

    public static void recordLyricLine(long startTimeMs, String text) {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.LYRICS_LRC_EXPORTER)) {
            return;
        }
        if (text == null || text.trim().isEmpty()) return;
        String entry = startTimeMs >= 0
                ? formatLrcTimestamp(startTimeMs) + text.trim()
                : text.trim();
        if (!CAPTURED_LYRICS.contains(entry) && CAPTURED_LYRICS.size() < MAX_LYRICS_LINES) {
            CAPTURED_LYRICS.add(entry);
        }
    }

    public static void clearCapturedLyrics() {
        CAPTURED_LYRICS.clear();
    }

    static String formatLrcTimestamp(long ms) {
        long clamped = Math.max(0L, ms);
        long minutes = clamped / 60000L;
        long seconds = (clamped % 60000L) / 1000L;
        long centis = (clamped % 1000L) / 10L;
        return String.format(Locale.US, "[%02d:%02d.%02d] ", minutes, seconds, centis);
    }

    public static String buildCapturedLrcText() {
        StringBuilder sb = new StringBuilder();
        sb.append("[ti:").append(currentTrackTitle).append("]\n");
        sb.append("[by:Spotify X0R Aurora]\n");
        for (String line : CAPTURED_LYRICS) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    public static void openLyricsDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B0F17);
        root.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (14 * dp));

        TextView heading = new TextView(activity);
        heading.setText(vi ? "Sao chép & Xuất Lyrics (.LRC)" : "Copy & Export Timed Lyrics (.LRC)");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(16f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(heading);

        TextView sub = new TextView(activity);
        sub.setText(vi
                ? ("Đã ghi nhận " + CAPTURED_LYRICS.size() + " dòng lời bài hát. Bạn có thể dán/chỉnh sửa rồi sao chép hoặc xuất tệp .lrc vào Documents/SpotifyX0R.")
                : ("Captured " + CAPTURED_LYRICS.size() + " lyric lines. Edit or paste lyrics below to copy or export as .lrc into Documents/SpotifyX0R."));
        sub.setTextColor(0xFF94A3B8);
        sub.setTextSize(12f);
        sub.setPadding(0, (int) (6 * dp), 0, (int) (8 * dp));
        root.addView(sub);

        final EditText editor = new EditText(activity);
        editor.setTextColor(0xFFE2E8F0);
        editor.setHintTextColor(0xFF64748B);
        editor.setHint(vi ? "[00:12.34] Dòng lời bài hát..." : "[00:12.34] Lyric line...");
        editor.setMinLines(6);
        editor.setMaxLines(12);
        editor.setText(CAPTURED_LYRICS.isEmpty() ? "" : buildCapturedLrcText());
        root.addView(editor);

        new AlertDialog.Builder(activity)
                .setView(root)
                .setPositiveButton(vi ? "Xuất tệp .LRC" : "Export .LRC", (d, w) -> {
                    String content = editor.getText() != null ? editor.getText().toString().trim() : "";
                    if (content.isEmpty()) {
                        Toast.makeText(activity, vi ? "Chưa có nội dung lời bài hát" : "Lyrics content is empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    exportLrcFile(activity, content, vi);
                })
                .setNeutralButton(vi ? "Sao chép" : "Copy All", (d, w) -> {
                    String content = editor.getText() != null ? editor.getText().toString().trim() : "";
                    if (content.isEmpty()) return;
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Spotify Lyrics", content));
                        Toast.makeText(activity, vi ? "Đã sao chép lời bài hát" : "Copied lyrics", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void exportLrcFile(Activity activity, String content, boolean vi) {
        String safeName = currentTrackTitle.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (safeName.isEmpty()) safeName = "lyrics";
        String fileName = safeName + "_" + System.currentTimeMillis() + ".lrc";
        try {
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/SpotifyX0R");
                Uri uri = activity.getContentResolver().insert(MediaStore.Files.getContentUri("external"), cv);
                if (uri != null) {
                    try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                        if (out != null) out.write(bytes);
                    }
                    Toast.makeText(activity, vi ? ("Đã xuất: " + fileName) : ("Exported: " + fileName), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            File dir = new File(activity.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "SpotifyX0R");
            if (!dir.exists()) dir.mkdirs();
            File outFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(bytes);
            }
            Toast.makeText(activity, vi ? ("Đã xuất: " + outFile.getName()) : ("Exported: " + outFile.getName()), Toast.LENGTH_SHORT).show();
        } catch (Throwable ex) {
            Toast.makeText(activity, (vi ? "Lỗi xuất .LRC: " : "Export failed: ") + ex.getClass().getSimpleName(), Toast.LENGTH_SHORT).show();
        }
    }

    // ── 2. Custom Music & Podcast Playback Speed Studio ──────────────────────

    public static float getPlaybackSpeed() {
        SharedPreferences sp = prefs(null);
        int x100 = sp != null ? sp.getInt(KEY_SPEED_X100, 100) : 100;
        return Math.max(0.5f, Math.min(3.0f, x100 / 100f));
    }

    public static void setPlaybackSpeed(Context ctx, float speed) {
        SharedPreferences sp = prefs(ctx);
        if (sp == null) return;
        int x100 = Math.round(Math.max(0.5f, Math.min(3.0f, speed)) * 100f);
        sp.edit().putInt(KEY_SPEED_X100, x100).apply();
    }

    public static boolean isPitchLockEnabled() {
        SharedPreferences sp = prefs(null);
        return sp == null || sp.getBoolean(KEY_PITCH_LOCK, true);
    }

    public static void openSpeedDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final float[] presets = {0.5f, 0.75f, 0.85f, 1.0f, 1.15f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f};
        final String[] labels = new String[presets.length + 1];
        float cur = getPlaybackSpeed();
        for (int i = 0; i < presets.length; i++) {
            boolean sel = Math.abs(presets[i] - cur) < 0.02f;
            labels[i] = (sel ? "✓ " : "") + String.format(Locale.US, "%.2fx", presets[i]);
        }
        final boolean pitchLock = isPitchLockEnabled();
        labels[presets.length] = (pitchLock ? "✓ " : "")
                + (vi ? "Giữ nguyên tông giọng (Pitch Lock)" : "Preserve Vocal Pitch (Pitch Lock)");

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tốc độ phát Nhạc & Podcast (0.5x–3.0x)" : "Music & Podcast Speed (0.5x–3.0x)")
                .setItems(labels, (d, which) -> {
                    if (which < presets.length) {
                        setPlaybackSpeed(activity, presets[which]);
                        Toast.makeText(activity,
                                (vi ? "Tốc độ phát: " : "Playback Speed: ") + String.format(Locale.US, "%.2fx", presets[which]),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        SharedPreferences sp = prefs(activity);
                        if (sp != null) sp.edit().putBoolean(KEY_PITCH_LOCK, !pitchLock).apply();
                        Toast.makeText(activity,
                                vi ? (!pitchLock ? "Đã bật Pitch Lock" : "Đã tắt Pitch Lock")
                                        : (!pitchLock ? "Pitch Lock ON" : "Pitch Lock OFF"),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }
}
