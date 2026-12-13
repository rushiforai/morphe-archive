/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixWaveVController.java
// Java / Android API 26+ / Wave V Runtime Engine (Widevine L1 & official playback licensing 100% intact):
// Night-Mode Dialogue Leveler, Binge Session Eye-Break Guard, High-Contrast WCAG AA Subtitle Box,
// Thermal-Aware Playback Refresh Governor & Offline Episode Timecode Watch-Notes Vault

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.PersistableBundle;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class NetflixWaveVController {

    // WCAG AAA high-contrast subtitle styling (#FFFFF8E7 on #E605070A -> ~19.4:1 contrast)
    public static final int SUBTITLE_HC_TEXT_ARGB = 0xFFFFF8E7;
    public static final int SUBTITLE_HC_BG_ARGB = 0xE605070A;

    public static final int DEFAULT_BINGE_LIMIT_MIN = 45;
    public static final long BINGE_COOLDOWN_MS = 15L * 60L * 1000L;
    public static final int MAX_WATCH_NOTES = 100;
    public static final String KEY_WATCH_NOTES_JSON = "nf_wavev_watch_notes_json";
    private static final String WATCH_NOTES_PREF_FILE = "zaxor_nf_watch_notes_vault";

    private static final WeakHashMap<TextView, SavedSubtitleStyle> OWNED_SUBTITLE_VIEWS = new WeakHashMap<>();

    private static volatile SharedPreferences testWatchNotesPrefs;
    private static volatile String memoryWatchNotesJson = "";
    private static long nextNoteIdSeq = 1L;
    private static volatile long playerStartElapsedMs;
    private static volatile long accumulatedPlayerMs;
    private static volatile long lastBreakNoticeElapsedMs;

    private static final class Api29 {
        static int getCurrentThermalStatus(PowerManager pm) {
            return pm.getCurrentThermalStatus();
        }
    }

    private static final class Api30 {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private NetflixWaveVController() {
    }

    // ---- 1. Night-Mode Dynamic Audio Range Leveler (consolidated under AUDIO_VOLUME_BOOST) ----

    public static String resolveNightDialoguePreset(String basePreset) {
        if (basePreset != null && !NetflixAudioDsp.PRESET_OFF.equals(basePreset)) {
            return basePreset;
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.AUDIO_VOLUME_BOOST)
                && NetflixAudioDsp.PRESET_NIGHT_DRC.equals(NetflixSettings.getAudioDspPreset())) {
            return NetflixAudioDsp.PRESET_NIGHT_DRC;
        }
        return NetflixAudioDsp.PRESET_OFF;
    }

    // ---- 2. Binge-Watch Session Timer & Eye-Break Notice (consolidated under WATCH_TIME_GUARD) ----

    public static boolean isEyeBreakDue(long continuousWatchMs, int limitMinutes, long nowMs, long lastNoticeMs) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCH_TIME_GUARD)) {
            return false;
        }
        int clamped = Math.max(15, Math.min(180, limitMinutes));
        if (continuousWatchMs < clamped * 60_000L) return false;
        return lastNoticeMs <= 0L || (nowMs - lastNoticeMs) >= BINGE_COOLDOWN_MS;
    }

    public static void onPlayerResumed(Activity activity) {
        if (activity == null) return;
        applyHighContrastSubtitleOverlay(activity);
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCH_TIME_GUARD)) {
            playerStartElapsedMs = 0L;
            accumulatedPlayerMs = 0L;
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (playerStartElapsedMs <= 0L) {
            playerStartElapsedMs = now;
        } else {
            int configuredLimit = NetflixSettings.getWatchGuardMinutes();
            int limitMin = configuredLimit > 0 ? configuredLimit : DEFAULT_BINGE_LIMIT_MIN;
            long total = accumulatedPlayerMs + Math.max(0L, now - playerStartElapsedMs);
            if (isEyeBreakDue(total, limitMin, now, lastBreakNoticeElapsedMs)) {
                lastBreakNoticeElapsedMs = now;
                try {
                    Toast.makeText(activity,
                            NetflixI18n.t(
                                    "Bạn đã xem phim liên tục " + limitMin + " phút — hãy thư giãn mắt vài phút nhé!",
                                    "You have been watching for " + limitMin + " min — take a quick eye break!"),
                            Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void onPlayerPaused() {
        long start = playerStartElapsedMs;
        if (start > 0L) {
            long now = SystemClock.elapsedRealtime();
            accumulatedPlayerMs += Math.max(0L, now - start);
            playerStartElapsedMs = 0L;
        }
    }

    // ---- 3. High-Contrast WCAG AA Subtitle Backdrop Enhancer ----

    private static final class SavedSubtitleStyle {
        final ColorStateList colors;
        final Drawable background;

        SavedSubtitleStyle(TextView tv) {
            this.colors = tv.getTextColors();
            this.background = tv.getBackground();
        }
    }

    public static double computeContrastRatio(int fgArgb, int bgArgb) {
        double l1 = relativeLuminance(fgArgb);
        double l2 = relativeLuminance(bgArgb);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearize(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearize(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearize((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int resolveSubtitleBackdropColor() {
        return NetflixSettings.isActive(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX)
                ? SUBTITLE_HC_BG_ARGB
                : 0;
    }

    public static boolean isSubtitleViewCandidate(String className, String idName) {
        String c = className != null ? className.toLowerCase(Locale.ROOT) : "";
        String i = idName != null ? idName.toLowerCase(Locale.ROOT) : "";
        return c.contains("subtitle") || c.contains("caption")
                || i.contains("subtitle") || i.contains("caption");
    }

    private static void applyHighContrastSubtitleOverlay(Activity activity) {
        if (activity == null) return;
        if (!NetflixSettings.isActive(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX)) {
            restoreOwnedSubtitleViews();
            return;
        }
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        float density = activity.getResources().getDisplayMetrics().density;
        decor.post(() -> {
            if (!NetflixSettings.isActive(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX)) {
                restoreOwnedSubtitleViews();
                return;
            }
            walkSubtitleViews(activity, (ViewGroup) decor, density, 0);
        });
    }

    private static void walkSubtitleViews(Context ctx, ViewGroup root, float density, int depth) {
        if (root == null || depth > 14) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                String idName = "";
                try {
                    if (tv.getId() != View.NO_ID) {
                        idName = ctx.getResources().getResourceEntryName(tv.getId());
                    }
                } catch (Throwable ignored) {
                }
                if (isSubtitleViewCandidate(tv.getClass().getName(), idName)) {
                    synchronized (OWNED_SUBTITLE_VIEWS) {
                        if (!OWNED_SUBTITLE_VIEWS.containsKey(tv)) {
                            OWNED_SUBTITLE_VIEWS.put(tv, new SavedSubtitleStyle(tv));
                        }
                    }
                    tv.setTextColor(SUBTITLE_HC_TEXT_ARGB);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(SUBTITLE_HC_BG_ARGB);
                    bg.setCornerRadius(6f * density);
                    tv.setBackground(bg);
                }
            } else if (child instanceof ViewGroup) {
                walkSubtitleViews(ctx, (ViewGroup) child, density, depth + 1);
            }
        }
    }

    private static void restoreOwnedSubtitleViews() {
        synchronized (OWNED_SUBTITLE_VIEWS) {
            Iterator<Map.Entry<TextView, SavedSubtitleStyle>> it = OWNED_SUBTITLE_VIEWS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedSubtitleStyle> e = it.next();
                TextView tv = e.getKey();
                SavedSubtitleStyle orig = e.getValue();
                if (tv != null && orig != null) {
                    try {
                        if (orig.colors != null) tv.setTextColor(orig.colors);
                        tv.setBackground(orig.background);
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    // ---- 4. Thermal-Aware UI Refresh Governor During Playback ----

    public static boolean shouldCapRefreshTo60Hz(boolean isPlayer, int thermalStatus) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.NF_THERMAL_PLAYBACK_GOVERNOR)) {
            return false;
        }
        return isPlayer && thermalStatus >= 2 /* PowerManager.THERMAL_STATUS_MODERATE */;
    }

    public static int readThermalStatus(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 29) return 0;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            return pm != null ? Api29.getCurrentThermalStatus(pm) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @SuppressWarnings("deprecation")
    public static Display getDisplayCompat(Activity activity) {
        if (activity == null) return null;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Display d = Api30.getDisplay(activity);
                if (d != null) return d;
            } catch (Throwable ignored) {
            }
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }

    // ---- 5. Offline Episode Timecode & Watch-Notes Vault ----

    public static final class WatchTimecodeNote {
        public final long id;
        public final String showTitle;
        public final String episodeLabel;
        public final long timecodeMs;
        public final String noteText;

        public WatchTimecodeNote(long id, String showTitle, String episodeLabel, long timecodeMs, String noteText) {
            this.id = id;
            this.showTitle = showTitle;
            this.episodeLabel = episodeLabel;
            this.timecodeMs = Math.max(0L, timecodeMs);
            this.noteText = noteText;
        }
    }

    public static String formatTimecode(long ms) {
        long totalSec = Math.max(0L, ms) / 1000L;
        long h = totalSec / 3600L;
        long m = (totalSec % 3600L) / 60L;
        long s = totalSec % 60L;
        if (h > 0L) {
            return String.format(Locale.ROOT, "%02d:%02d:%02d", h, m, s);
        }
        return String.format(Locale.ROOT, "%02d:%02d", m, s);
    }

    public static String sanitizeNote(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\t') continue;
            if ((c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static List<WatchTimecodeNote> addWatchNote(
            List<WatchTimecodeNote> current,
            String showTitle,
            String episodeLabel,
            long timecodeMs,
            String noteText,
            long nowMs
    ) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)) {
            return current != null ? current : Collections.emptyList();
        }
        String cleanTitle = sanitizeNote(showTitle, 80);
        String cleanNote = sanitizeNote(noteText, 320);
        if (cleanTitle.isEmpty() || cleanNote.isEmpty()) {
            return current != null ? current : Collections.emptyList();
        }
        List<WatchTimecodeNote> next = new ArrayList<>(current != null ? current : Collections.emptyList());
        long id = nowMs > 0L ? nowMs : System.currentTimeMillis();
        next.add(0, new WatchTimecodeNote(id, cleanTitle, sanitizeNote(episodeLabel, 32), timecodeMs, cleanNote));
        while (next.size() > MAX_WATCH_NOTES) {
            next.remove(next.size() - 1);
        }
        return next;
    }

    public static String exportWatchNotesJson(List<WatchTimecodeNote> notes) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)) {
            return "";
        }
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-nf-watch-notes-v1");
            JSONArray arr = new JSONArray();
            if (notes != null) {
                int count = 0;
                for (WatchTimecodeNote n : notes) {
                    if (n == null || count >= MAX_WATCH_NOTES) break;
                    JSONObject o = new JSONObject();
                    o.put("id", n.id);
                    o.put("title", n.showTitle);
                    o.put("ep", n.episodeLabel);
                    o.put("tcMs", n.timecodeMs);
                    o.put("note", n.noteText);
                    arr.put(o);
                    count++;
                }
            }
            root.put("notes", arr);
            return root.toString(2);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static List<WatchTimecodeNote> parseWatchNotesJson(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        List<WatchTimecodeNote> out = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-nf-watch-notes-v1".equals(root.optString("schema", ""))) return Collections.emptyList();
            JSONArray arr = root.optJSONArray("notes");
            if (arr == null) return Collections.emptyList();
            int limit = Math.min(arr.length(), MAX_WATCH_NOTES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String title = sanitizeNote(o.optString("title", ""), 80);
                String note = sanitizeNote(o.optString("note", ""), 320);
                if (title.isEmpty() || note.isEmpty()) continue;
                out.add(new WatchTimecodeNote(
                        o.optLong("id", i + 1L),
                        title,
                        sanitizeNote(o.optString("ep", ""), 32),
                        o.optLong("tcMs", 0L),
                        note
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static long parseTimecodeMs(String raw) {
        if (raw == null) return 0L;
        String s = raw.trim();
        if (s.isEmpty()) return 0L;
        try {
            String[] parts = s.split(":");
            if (parts.length == 1) {
                long sec = Long.parseLong(parts[0].trim());
                return Math.max(0L, sec) * 1000L;
            }
            if (parts.length == 2) {
                long min = Long.parseLong(parts[0].trim());
                long sec = Long.parseLong(parts[1].trim());
                return Math.max(0L, min * 60L + sec) * 1000L;
            }
            if (parts.length == 3) {
                long hr = Long.parseLong(parts[0].trim());
                long min = Long.parseLong(parts[1].trim());
                long sec = Long.parseLong(parts[2].trim());
                return Math.max(0L, hr * 3600L + min * 60L + sec) * 1000L;
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    static void initWatchNotesPrefsForTesting(SharedPreferences sp) {
        testWatchNotesPrefs = sp;
    }

    public static synchronized List<WatchTimecodeNote> loadWatchNotes() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)) {
            return Collections.emptyList();
        }
        return parseWatchNotesJson(readWatchNotesRaw());
    }

    public static synchronized List<WatchTimecodeNote> saveWatchNote(
            String showTitle,
            String episodeLabel,
            long timecodeMs,
            String noteText
    ) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)) {
            return Collections.emptyList();
        }
        List<WatchTimecodeNote> current = loadWatchNotes();
        long now = System.currentTimeMillis();
        long id = Math.max(now, nextNoteIdSeq);
        nextNoteIdSeq = id + 1L;
        List<WatchTimecodeNote> updated = addWatchNote(current, showTitle, episodeLabel, timecodeMs, noteText, id);
        if (updated.size() != current.size()
                || (!updated.isEmpty() && (current.isEmpty() || updated.get(0).id != current.get(0).id))) {
            writeWatchNotesRaw(exportWatchNotesJson(updated));
        }
        return updated;
    }

    public static synchronized boolean removeWatchNote(long id) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)) {
            return false;
        }
        List<WatchTimecodeNote> items = new ArrayList<>(loadWatchNotes());
        boolean removed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).id == id) {
                items.remove(i);
                removed = true;
            }
        }
        if (removed) {
            writeWatchNotesRaw(exportWatchNotesJson(items));
        }
        return removed;
    }

    public static synchronized int importWatchNotesJson(String json) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)
                || json == null || json.trim().isEmpty()) {
            return -1;
        }
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-nf-watch-notes-v1".equals(root.optString("schema", ""))) return -1;
            List<WatchTimecodeNote> parsed = parseWatchNotesJson(json);
            writeWatchNotesRaw(exportWatchNotesJson(parsed));
            return parsed.size();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static synchronized void clearWatchNotes() {
        memoryWatchNotesJson = "";
        try {
            SharedPreferences sp = resolveWatchNotesPrefs();
            if (sp != null) {
                sp.edit().remove(KEY_WATCH_NOTES_JSON).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static AlertDialog openWatchNotesVaultDialog(Activity activity) {
        return openWatchNotesVaultDialog(activity, null);
    }

    public static AlertDialog openWatchNotesVaultDialog(final Activity activity, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        if (!NetflixSettings.isActive(NetflixPatchFeature.WATCHLIST_NOTES)) {
            Toast.makeText(activity,
                    NetflixI18n.t(
                            "Hãy bật tính năng 'Sổ tay phim & Ghi chú tập đang xem' trước.",
                            "Enable 'Local watchlist, episode & timecode notes' first."),
                    Toast.LENGTH_SHORT).show();
            return null;
        }

        ScrollView scroll = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        EditText showEt = new EditText(activity);
        showEt.setHint(NetflixI18n.t("Tên phim / series (bắt buộc)", "Show or movie title (required)"));
        showEt.setSingleLine(true);
        root.addView(showEt);

        EditText epEt = new EditText(activity);
        epEt.setHint(NetflixI18n.t("Tập (vd: S1E4, tùy chọn)", "Episode label (e.g. S1E4, optional)"));
        epEt.setSingleLine(true);
        root.addView(epEt);

        EditText tcEt = new EditText(activity);
        tcEt.setHint(NetflixI18n.t("Timecode (vd: 05:12 hoặc 1:02:05)", "Timecode (e.g. 05:12 or 1:02:05)"));
        tcEt.setSingleLine(true);
        root.addView(tcEt);

        EditText noteEt = new EditText(activity);
        noteEt.setHint(NetflixI18n.t("Ghi chú cảnh / chi tiết cốt truyện…", "Scene or episode watch note…"));
        noteEt.setMinLines(2);
        noteEt.setMaxLines(5);
        root.addView(noteEt);

        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);

        Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listBox.removeAllViews();
            List<WatchTimecodeNote> notes = loadWatchNotes();
            if (notes.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(NetflixI18n.t("Chưa có ghi chú timecode nào.", "No offline watch-timecode notes yet."));
                empty.setPadding(0, dp(activity, 8), 0, dp(activity, 8));
                listBox.addView(empty);
                return;
            }
            for (WatchTimecodeNote n : notes) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
                card.setBackgroundColor(0x228888AA);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(activity, 6);
                card.setLayoutParams(lp);

                TextView headTv = new TextView(activity);
                String header = n.showTitle
                        + (!n.episodeLabel.isEmpty() ? " · " + n.episodeLabel : "")
                        + " [" + formatTimecode(n.timecodeMs) + "]";
                headTv.setText(header);
                headTv.setTypeface(Typeface.DEFAULT_BOLD);
                headTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                card.addView(headTv);

                TextView bodyTv = new TextView(activity);
                bodyTv.setText(n.noteText);
                bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                card.addView(bodyTv);

                LinearLayout btnRow = new LinearLayout(activity);
                btnRow.setOrientation(LinearLayout.HORIZONTAL);
                Button copyBtn = new Button(activity);
                copyBtn.setText(NetflixI18n.t("Sao chép", "Copy"));
                copyBtn.setOnClickListener(v -> {
                    copySensitive(activity, "Netflix Aurora Watch Note", header + "\n" + n.noteText);
                    Toast.makeText(activity,
                            NetflixI18n.t("Đã sao chép ghi chú.", "Copied watch note."),
                            Toast.LENGTH_SHORT).show();
                });
                Button delBtn = new Button(activity);
                delBtn.setText(NetflixI18n.t("Xóa", "Delete"));
                delBtn.setOnClickListener(v -> {
                    removeWatchNote(n.id);
                    renderRef[0].run();
                    if (onUpdated != null) onUpdated.run();
                });
                btnRow.addView(copyBtn);
                btnRow.addView(delBtn);
                card.addView(btnRow);
                listBox.addView(card);
            }
        };

        Button saveBtn = new Button(activity);
        saveBtn.setText(NetflixI18n.t("Lưu ghi chú timecode", "Save Timecode Note"));
        saveBtn.setOnClickListener(v -> {
            String title = showEt.getText().toString();
            String body = noteEt.getText().toString();
            if (sanitizeNote(title, 80).isEmpty() || sanitizeNote(body, 320).isEmpty()) {
                Toast.makeText(activity,
                        NetflixI18n.t("Nhập tên phim và nội dung ghi chú.", "Enter both show title and note text."),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            long tcMs = parseTimecodeMs(tcEt.getText().toString());
            saveWatchNote(title, epEt.getText().toString(), tcMs, body);
            showEt.setText("");
            epEt.setText("");
            tcEt.setText("");
            noteEt.setText("");
            renderRef[0].run();
            if (onUpdated != null) onUpdated.run();
        });
        root.addView(saveBtn);
        root.addView(listBox);
        renderRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Sổ ghi chú Timecode (Ngoại tuyến)", "Offline Timecode Watch-Notes Vault"))
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Đóng", "Close"), null)
                .setNeutralButton(NetflixI18n.t("Xuất JSON", "Export JSON"), (d, w) -> {
                    String json = exportWatchNotesJson(loadWatchNotes());
                    if (json.isEmpty()) return;
                    copySensitive(activity, "Netflix Aurora Watch Notes JSON", json);
                    Toast.makeText(activity,
                            NetflixI18n.t("Đã sao chép JSON ghi chú.", "Copied watch notes JSON."),
                            Toast.LENGTH_SHORT).show();
                })
                .create();
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
        return dialog;
    }

    private static SharedPreferences resolveWatchNotesPrefs() {
        SharedPreferences tp = testWatchNotesPrefs;
        if (tp != null) return tp;
        Context ctx = NetflixSettings.getAppContext();
        if (ctx != null) {
            return ctx.getSharedPreferences(WATCH_NOTES_PREF_FILE, Context.MODE_PRIVATE);
        }
        return null;
    }

    private static String readWatchNotesRaw() {
        try {
            SharedPreferences sp = resolveWatchNotesPrefs();
            if (sp != null) {
                return sp.getString(KEY_WATCH_NOTES_JSON, "");
            }
        } catch (Throwable ignored) {
        }
        return memoryWatchNotesJson;
    }

    private static void writeWatchNotesRaw(String json) {
        memoryWatchNotesJson = json != null ? json : "";
        try {
            SharedPreferences sp = resolveWatchNotesPrefs();
            if (sp != null) {
                sp.edit().putString(KEY_WATCH_NOTES_JSON, memoryWatchNotesJson).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void copySensitive(Context context, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText(label, text);
            if (Build.VERSION.SDK_INT >= 24) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    public static void onPlayerDestroyed() {
        if (!NetflixSettings.isActive(NetflixPatchFeature.NF_HIGH_CONTRAST_SUBTITLE_BOX)) {
            restoreOwnedSubtitleViews();
        }
    }

    public static void resetForTesting() {
        playerStartElapsedMs = 0L;
        accumulatedPlayerMs = 0L;
        lastBreakNoticeElapsedMs = 0L;
        nextNoteIdSeq = 1L;
        clearWatchNotes();
        testWatchNotesPrefs = null;
        synchronized (OWNED_SUBTITLE_VIEWS) {
            OWNED_SUBTITLE_VIEWS.clear();
        }
    }
}
