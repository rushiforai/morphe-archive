// extensions/chess/src/main/java/app/zaxor/extension/chess/x0r/ChessWaveVStudio.java
// Java / Android API 26+ / Strictly Fair-Play Post-Game & UI Wave V Engine for Chess X0R:
// 1. Okabe-Ito Color-Blind Safe Palette
// 2. Session Fatigue & Tilt-Break Reminder Timer
// 3. High-Contrast Low-Time Clock Accessibility Boost (WCAG AAA)
// 4. Offline Post-Game PGN & Study Notes Vault (strictly blocked on live/puzzle screens)
// 5. Thermal & Battery-Aware Board Animation Governor

package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.gamereview.GameReview;

@SuppressWarnings("unused")
public final class ChessWaveVStudio {

    // 1. Okabe-Ito scientifically validated color-blind safe palette (protanopia / deuteranopia / tritanopia)
    public static final int OKABE_LIGHT_SQUARE = 0xFFF2E6B1;
    public static final int OKABE_DARK_SQUARE = 0xFF0072B2;
    public static final int OKABE_ARROW_PRIMARY = 0xFFD55E00;
    public static final int OKABE_ARROW_SECONDARY = 0xFF009E73;
    public static final int OKABE_CHECK_HIGHLIGHT = 0xFFCC79A7;

    // 3. High-contrast clock accessibility colors (WCAG AAA >= 7:1)
    public static final int CLOCK_NORMAL_FG = 0xFFFFFFFF;
    public static final int CLOCK_NORMAL_BG = 0xE60F172A;
    public static final int CLOCK_LOW_TIME_FG = 0xFFFFFFFF;
    public static final int CLOCK_LOW_TIME_BG = 0xF0991B1B;

    public static final int DEFAULT_TILT_BREAK_MIN = 40;
    public static final long TILT_COOLDOWN_MS = 15L * 60L * 1000L;
    public static final String KEY_PGN_VAULT_JSON = "x0r_chess_wavev_pgn_vault_json";
    public static final int MAX_PGN_NOTES = 64;

    private static final Pattern CLOCK_PATTERN = Pattern.compile("^(\\d{1,2}):(\\d{2})(?:\\.(\\d))?$");

    private static final WeakHashMap<TextView, SavedClockStyle> OWNED_CLOCK_VIEWS = new WeakHashMap<>();
    private static final WeakHashMap<Window, Float> OWNED_REFRESH_ORIG = new WeakHashMap<>();

    private static volatile long sessionResumeElapsedMs;
    private static volatile long accumulatedSessionMs;
    private static volatile long lastTiltPromptElapsedMs;

    private ChessWaveVStudio() {
    }

    // ---- 1. Okabe-Ito Color-Blind Safe Palette ----

    public static int resolvePaletteColor(String role, int stockColor, boolean enabled) {
        if (!enabled || role == null) return stockColor;
        switch (role) {
            case "light_square": return OKABE_LIGHT_SQUARE;
            case "dark_square": return OKABE_DARK_SQUARE;
            case "arrow_primary": return OKABE_ARROW_PRIMARY;
            case "arrow_secondary": return OKABE_ARROW_SECONDARY;
            case "check_highlight": return OKABE_CHECK_HIGHLIGHT;
            default: return stockColor;
        }
    }

    public static boolean isColorblindPaletteActive() {
        return Features.colorblindHighlightPalettePatched()
                && Features.isEnabled(Features.CHESS_COLORBLIND_HIGHLIGHT_PALETTE);
    }

    public static int resolveColorblindColor(String role, int stockColor) {
        return resolvePaletteColor(role, stockColor, isColorblindPaletteActive());
    }

    public static int resolveColorblindColor(String role, int stockColor, boolean enabled) {
        return resolvePaletteColor(role, stockColor, enabled);
    }

    public static int resolvePaletteColorLive(String role, int stockColor) {
        return resolvePaletteColor(role, stockColor, isColorblindPaletteActive());
    }

    // ---- 2. Session Fatigue & Tilt-Break Reminder Timer ----

    public static boolean isTiltBreakDue(
            long accumulatedMs,
            int limitMinutes,
            long nowMs,
            long lastPromptMs,
            boolean enabled
    ) {
        if (!enabled) return false;
        int clamped = Math.max(15, Math.min(180, limitMinutes));
        if (accumulatedMs < clamped * 60_000L) return false;
        return lastPromptMs <= 0L || (nowMs - lastPromptMs) >= TILT_COOLDOWN_MS;
    }

    private static void checkTiltBreakOnResume(Activity activity) {
        boolean active = Features.sessionTiltBreakGuardPatched()
                && Features.isEnabled(Features.CHESS_SESSION_TILT_BREAK_GUARD);
        if (!active) {
            sessionResumeElapsedMs = 0L;
            accumulatedSessionMs = 0L;
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (sessionResumeElapsedMs <= 0L) {
            sessionResumeElapsedMs = now;
        } else {
            long total = accumulatedSessionMs + Math.max(0L, now - sessionResumeElapsedMs);
            if (isTiltBreakDue(total, DEFAULT_TILT_BREAK_MIN, now, lastTiltPromptElapsedMs, true)) {
                lastTiltPromptElapsedMs = now;
                try {
                    Toast.makeText(activity,
                            ChessI18n.t(
                                    "Bạn đã chơi cờ liên tục " + DEFAULT_TILT_BREAK_MIN + " phút — nghỉ vài phút để giữ phong độ nhé!",
                                    "You have been playing for " + DEFAULT_TILT_BREAK_MIN + " min — take a short break to avoid tilt!"),
                            Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void onActivityPaused() {
        long start = sessionResumeElapsedMs;
        if (start > 0L) {
            long now = SystemClock.elapsedRealtime();
            accumulatedSessionMs += Math.max(0L, now - start);
            sessionResumeElapsedMs = 0L;
        }
    }

    // ---- 3. High-Contrast Low-Time Clock Accessibility Boost ----

    private static final class SavedClockStyle {
        final ColorStateList colors;
        final Drawable background;
        final Typeface typeface;

        SavedClockStyle(TextView tv) {
            this.colors = tv.getTextColors();
            this.background = tv.getBackground();
            this.typeface = tv.getTypeface();
        }
    }

    /** Parses a chess clock string ("0:24", "0:08.4", "10:00") into remaining seconds, or -1 if not a clock. */
    public static int parseClockSeconds(CharSequence text) {
        if (text == null) return -1;
        String s = text.toString().trim();
        Matcher m = CLOCK_PATTERN.matcher(s);
        if (!m.matches()) return -1;
        try {
            int mins = Integer.parseInt(m.group(1));
            int secs = Integer.parseInt(m.group(2));
            if (secs >= 60) return -1;
            return mins * 60 + secs;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    public static boolean isLowTimeSeconds(int seconds, int lowTimeThresholdSec) {
        return seconds >= 0 && seconds <= Math.max(5, Math.min(120, lowTimeThresholdSec));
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

    public static int resolveClockBackgroundColor(int remainingSec, boolean enabled) {
        if (!enabled || remainingSec < 0) return 0;
        return isLowTimeSeconds(remainingSec, 30) ? CLOCK_LOW_TIME_BG : CLOCK_NORMAL_BG;
    }

    private static void applyHighContrastClock(Activity activity) {
        boolean active = Features.highContrastClockA11yPatched()
                && Features.isEnabled(Features.CHESS_HIGH_CONTRAST_CLOCK_A11Y);
        if (!active) {
            restoreOwnedClockViews();
            return;
        }
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        float density = activity.getResources().getDisplayMetrics().density;
        decor.post(() -> {
            if (!Features.isEnabled(Features.CHESS_HIGH_CONTRAST_CLOCK_A11Y)) {
                restoreOwnedClockViews();
                return;
            }
            walkClockViews((ViewGroup) decor, density, 0);
        });
    }

    private static void walkClockViews(ViewGroup root, float density, int depth) {
        if (root == null || depth > 14) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                int secs = parseClockSeconds(tv.getText());
                if (secs >= 0) {
                    synchronized (OWNED_CLOCK_VIEWS) {
                        if (!OWNED_CLOCK_VIEWS.containsKey(tv)) {
                            OWNED_CLOCK_VIEWS.put(tv, new SavedClockStyle(tv));
                        }
                    }
                    int bgCol = resolveClockBackgroundColor(secs, true);
                    tv.setTextColor(isLowTimeSeconds(secs, 30) ? CLOCK_LOW_TIME_FG : CLOCK_NORMAL_FG);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                    GradientDrawable gd = new GradientDrawable();
                    gd.setColor(bgCol);
                    gd.setCornerRadius(8f * density);
                    tv.setBackground(gd);
                }
            } else if (child instanceof ViewGroup) {
                walkClockViews((ViewGroup) child, density, depth + 1);
            }
        }
    }

    private static void restoreOwnedClockViews() {
        synchronized (OWNED_CLOCK_VIEWS) {
            Iterator<Map.Entry<TextView, SavedClockStyle>> it = OWNED_CLOCK_VIEWS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedClockStyle> e = it.next();
                TextView tv = e.getKey();
                SavedClockStyle orig = e.getValue();
                if (tv != null && orig != null) {
                    try {
                        if (orig.colors != null) tv.setTextColor(orig.colors);
                        tv.setBackground(orig.background);
                        tv.setTypeface(orig.typeface);
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    // ---- 4. Offline Post-Game PGN & Study Notes Vault (STRICTLY FAIR-PLAY POST-GAME ONLY!) ----

    public static final class PgnStudyEntry {
        public final long id;
        public final String eco;
        public final String title;
        public final String pgn;
        public final String note;

        public PgnStudyEntry(long id, String eco, String title, String pgn, String note) {
            this.id = id;
            this.eco = eco;
            this.title = title;
            this.pgn = pgn;
            this.note = note;
        }
    }

    public static String sanitizeStudyText(String raw, int maxLen) {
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

    public static boolean isAllowedVaultUiScreen(String screenClassName) {
        if (screenClassName == null || screenClassName.trim().isEmpty()) return false;
        if ("app.zaxor.extension.chess.settings.ChessX0RSettingsActivity".equals(screenClassName)) {
            return true;
        }
        return !GameReview.isLiveMatch(screenClassName);
    }

    /**
     * Saves a post-game PGN study note locally. Strictly enforces Fair-Play (fail-closed):
     * refuses null/blank screen names and any active live/daily/puzzle/bot screen!
     */
    public static boolean savePgnStudyNote(
            SharedPreferences sp,
            String screenClassName,
            String eco,
            String title,
            String pgn,
            String note,
            boolean enabled
    ) {
        if (!enabled || sp == null) return false;
        // Strict Fair-Play gate (fail-closed): null, blank, and live/daily/puzzle/bot screens are ALWAYS blocked
        if (GameReview.isLiveMatch(screenClassName)) {
            return false;
        }
        String cleanPgn = sanitizeStudyText(pgn, 4096);
        if (cleanPgn.isEmpty()) return false;
        String cleanEco = sanitizeStudyText(eco, 12).toUpperCase(Locale.US);
        String cleanTitle = sanitizeStudyText(title, 96);
        if (cleanTitle.isEmpty()) cleanTitle = "Post-Game Study";
        String cleanNote = sanitizeStudyText(note, 512);

        List<PgnStudyEntry> cur = listPgnStudyNotes(sp, true);
        long id = System.currentTimeMillis();
        for (PgnStudyEntry e : cur) {
            if (e.id >= id) id = e.id + 1L;
        }
        cur.add(0, new PgnStudyEntry(id, cleanEco, cleanTitle, cleanPgn, cleanNote));
        while (cur.size() > MAX_PGN_NOTES) cur.remove(cur.size() - 1);
        return persistPgnNotes(sp, cur);
    }

    public static List<PgnStudyEntry> listPgnStudyNotes(SharedPreferences sp, boolean enabled) {
        List<PgnStudyEntry> out = new ArrayList<>();
        if (!enabled || sp == null) return out;
        String raw = sp.getString(KEY_PGN_VAULT_JSON, null);
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_PGN_NOTES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String pgn = sanitizeStudyText(o.optString("pgn", ""), 4096);
                if (pgn.isEmpty()) continue;
                out.add(new PgnStudyEntry(
                        o.optLong("id", i + 1L),
                        sanitizeStudyText(o.optString("eco", ""), 12),
                        sanitizeStudyText(o.optString("title", "Post-Game Study"), 96),
                        pgn,
                        sanitizeStudyText(o.optString("note", ""), 512)
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static String exportPgnStudyPack(SharedPreferences sp, boolean enabled) {
        if (!enabled) return "";
        List<PgnStudyEntry> list = listPgnStudyNotes(sp, true);
        if (list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (PgnStudyEntry e : list) {
            sb.append("[Event \"").append(e.title.replace('"', '\'')).append("\"]\n");
            if (!e.eco.isEmpty()) {
                sb.append("[ECO \"").append(e.eco.replace('"', '\'')).append("\"]\n");
            }
            sb.append(e.pgn);
            if (!e.note.isEmpty()) {
                sb.append(" { ").append(e.note.replace('}', ')')).append(" }");
            }
            sb.append("\n\n");
        }
        return sb.toString();
    }

    public static boolean deletePgnStudyNote(SharedPreferences sp, long id, boolean enabled) {
        if (!enabled || sp == null) return false;
        List<PgnStudyEntry> cur = listPgnStudyNotes(sp, true);
        boolean removed = false;
        for (Iterator<PgnStudyEntry> it = cur.iterator(); it.hasNext(); ) {
            if (it.next().id == id) {
                it.remove();
                removed = true;
                break;
            }
        }
        return removed && persistPgnNotes(sp, cur);
    }

    public static boolean clearPgnStudyNotes(SharedPreferences sp, boolean enabled) {
        if (!enabled || sp == null) return false;
        sp.edit().remove(KEY_PGN_VAULT_JSON).apply();
        return true;
    }

    /**
     * Opens the Offline Post-Game PGN & Study Notes Vault dialog (fail-closed against live matches).
     */
    public static void openPgnStudyVaultDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String screenClass = activity.getClass().getName();
        if (!isAllowedVaultUiScreen(screenClass) || Utils.hasActiveLiveGameplayActivity()) {
            Utils.toast(ChessI18n.t(
                    "Kho PGN Study Vault bị khóa trong ván đấu trực tiếp (Chế độ Fair-Play).",
                    "PGN Study Vault is strictly blocked during live/daily/puzzle matches (Fair-Play)."));
            return;
        }
        if (!Features.localPgnNotesVaultPatched() || !Features.isEnabled(Features.CHESS_LOCAL_PGN_NOTES_VAULT)) {
            Utils.toast(ChessI18n.t(
                    "Hãy bật Kho PGN hậu-ván trong cài đặt Chess X0R trước.",
                    "Enable Offline post-game PGN & study notes vault in Chess X0R settings first."));
            return;
        }
        SharedPreferences sp = Features.preferences();
        if (sp == null) return;
        List<PgnStudyEntry> notes = listPgnStudyNotes(sp, true);
        boolean canSaveHere = !GameReview.isLiveMatch(screenClass);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(ChessI18n.t(
                "Kho PGN & Ghi chú hậu-ván (" + notes.size() + "/" + MAX_PGN_NOTES + ")",
                "Post-Game PGN Study Vault (" + notes.size() + "/" + MAX_PGN_NOTES + ")"));
        if (notes.isEmpty()) {
            b.setMessage(ChessI18n.t(
                    "Chưa có ghi chú PGN nào được lưu.\nChỉ hoạt động trên ván đấu đã kết thúc / Game Review (100% Fair-Play).",
                    "No post-game PGN study notes saved yet.\nStrictly available for finished/archived/review games (100% Fair-Play)."));
        } else {
            String[] items = new String[notes.size()];
            for (int i = 0; i < notes.size(); i++) {
                PgnStudyEntry e = notes.get(i);
                String prefix = e.eco.isEmpty() ? "" : "[" + e.eco + "] ";
                String snippet = e.pgn.length() > 48 ? e.pgn.substring(0, 48) + "..." : e.pgn;
                items[i] = prefix + e.title + "\n" + snippet;
            }
            b.setItems(items, (dialog, which) -> {
                if (which < 0 || which >= notes.size()) return;
                openPgnStudyEntryDetailDialog(activity, sp, notes.get(which));
            });
        }

        if (!notes.isEmpty()) {
            b.setNeutralButton(ChessI18n.t("Xuất PGN", "Export PGN"), (d, w) -> {
                String pack = exportPgnStudyPack(sp, true);
                if (!pack.isEmpty()) {
                    copyTextToClipboard(activity, "Chess X0R PGN Vault", pack);
                    Utils.toast(ChessI18n.t(
                            "Đã sao chép " + notes.size() + " ván PGN vào bộ nhớ tạm.",
                            "Copied " + notes.size() + " PGN study entries to clipboard."));
                }
            });
        }
        if (canSaveHere) {
            b.setPositiveButton(ChessI18n.t("+ Thêm ghi chú", "+ Add Note"), (d, w) ->
                    openAddPgnStudyNoteDialog(activity, sp, screenClass));
        } else if (!notes.isEmpty()) {
            b.setPositiveButton(ChessI18n.t("Xóa hết", "Clear All"), (d, w) -> {
                clearPgnStudyNotes(sp, true);
                Utils.toast(ChessI18n.t("Đã xóa sạch kho PGN hậu-ván.", "Cleared PGN study vault."));
            });
        }
        b.setNegativeButton(ChessI18n.t("Đóng", "Close"), null);
        try {
            b.show();
        } catch (Throwable ignored) {
        }
    }

    private static void openPgnStudyEntryDetailDialog(Activity activity, SharedPreferences sp, PgnStudyEntry entry) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || entry == null) return;
        StringBuilder msg = new StringBuilder();
        if (!entry.eco.isEmpty()) msg.append("ECO: ").append(entry.eco).append("\n\n");
        msg.append(entry.pgn);
        if (!entry.note.isEmpty()) msg.append("\n\nNote:\n").append(entry.note);
        new AlertDialog.Builder(activity)
                .setTitle(entry.title)
                .setMessage(msg.toString())
                .setPositiveButton(ChessI18n.t("Sao chép PGN", "Copy PGN"), (d, w) -> {
                    copyTextToClipboard(activity, entry.title, entry.pgn);
                    Utils.toast(ChessI18n.t("Đã sao chép PGN.", "PGN copied."));
                })
                .setNeutralButton(ChessI18n.t("Xóa", "Delete"), (d, w) -> {
                    deletePgnStudyNote(sp, entry.id, true);
                    openPgnStudyVaultDialog(activity);
                })
                .setNegativeButton(ChessI18n.t("Quay lại", "Back"), (d, w) -> openPgnStudyVaultDialog(activity))
                .show();
    }

    private static void openAddPgnStudyNoteDialog(Activity activity, SharedPreferences sp, String screenClass) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (GameReview.isLiveMatch(screenClass) || Utils.hasActiveLiveGameplayActivity()) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16f * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, pad / 2);

        EditText titleIn = new EditText(activity);
        titleIn.setHint(ChessI18n.t("Tiêu đề ván học (VD: Sicilian Najdorf)", "Study title (e.g. Sicilian Najdorf)"));
        titleIn.setSingleLine(true);
        EditText ecoIn = new EditText(activity);
        ecoIn.setHint("ECO (e.g. B90)");
        ecoIn.setSingleLine(true);
        EditText pgnIn = new EditText(activity);
        pgnIn.setHint("PGN (e.g. 1. e4 c5 2. Nf3 d6)");
        pgnIn.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        EditText noteIn = new EditText(activity);
        noteIn.setHint(ChessI18n.t("Ghi chú rút kinh nghiệm...", "Post-game takeaway note..."));
        noteIn.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        box.addView(titleIn);
        box.addView(ecoIn);
        box.addView(pgnIn);
        box.addView(noteIn);

        new AlertDialog.Builder(activity)
                .setTitle(ChessI18n.t("Lưu ghi chú PGN hậu-ván", "Save Post-Game PGN Note"))
                .setView(box)
                .setPositiveButton(ChessI18n.t("Lưu", "Save"), (d, w) -> {
                    boolean ok = savePgnStudyNote(
                            sp,
                            screenClass,
                            ecoIn.getText() == null ? "" : ecoIn.getText().toString(),
                            titleIn.getText() == null ? "" : titleIn.getText().toString(),
                            pgnIn.getText() == null ? "" : pgnIn.getText().toString(),
                            noteIn.getText() == null ? "" : noteIn.getText().toString(),
                            true
                    );
                    Utils.toast(ok
                            ? ChessI18n.t("Đã lưu ghi chú PGN vào kho học tập.", "Saved PGN note to study vault.")
                            : ChessI18n.t("Không thể lưu (thiếu PGN hoặc đang trong ván đấu).", "Could not save (missing PGN or live match active)."));
                    if (ok) openPgnStudyVaultDialog(activity);
                })
                .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
                .show();
    }

    private static void copyTextToClipboard(Context ctx, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean persistPgnNotes(SharedPreferences sp, List<PgnStudyEntry> list) {
        try {
            JSONArray arr = new JSONArray();
            for (PgnStudyEntry e : list) {
                JSONObject o = new JSONObject();
                o.put("id", e.id);
                o.put("eco", e.eco);
                o.put("title", e.title);
                o.put("pgn", e.pgn);
                o.put("note", e.note);
                arr.put(o);
            }
            sp.edit().putString(KEY_PGN_VAULT_JSON, arr.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- 5. Thermal & Battery-Aware Board Animation Governor ----

    public static boolean shouldThrottleBoardAnimations(
            boolean enabled,
            int thermalStatus,
            int batteryPct,
            boolean charging
    ) {
        if (!enabled) return false;
        if (thermalStatus >= 2 /* PowerManager.THERMAL_STATUS_MODERATE */) return true;
        return !charging && batteryPct >= 0 && batteryPct <= 15;
    }

    public static float resolveAnimationScale(boolean enabled, int thermalStatus, int batteryPct, boolean charging) {
        return shouldThrottleBoardAnimations(enabled, thermalStatus, batteryPct, charging) ? 0.5f : 1.0f;
    }

    private static void applyThermalBoardGovernor(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean enabled = Features.thermalBoardGovernorPatched()
                && Features.isEnabled(Features.CHESS_THERMAL_BOARD_GOVERNOR);
        int thermal = readThermalStatus(activity);
        int[] bat = readBatteryInfo(activity);
        boolean throttle = shouldThrottleBoardAnimations(enabled, thermal, bat[0], bat[1] == 1);
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp == null) return;
            if (throttle) {
                synchronized (OWNED_REFRESH_ORIG) {
                    if (!OWNED_REFRESH_ORIG.containsKey(w)) {
                        OWNED_REFRESH_ORIG.put(w, lp.preferredRefreshRate);
                    }
                }
                if (Math.abs(lp.preferredRefreshRate - 60f) > 0.5f) {
                    lp.preferredRefreshRate = 60f;
                    lp.preferredDisplayModeId = 0;
                    w.setAttributes(lp);
                }
            } else {
                Float orig;
                synchronized (OWNED_REFRESH_ORIG) {
                    orig = OWNED_REFRESH_ORIG.remove(w);
                }
                if (orig != null && Math.abs(lp.preferredRefreshRate - orig) > 0.5f) {
                    lp.preferredRefreshRate = orig;
                    w.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static int readThermalStatus(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 29) return 0;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            return pm != null ? Api29.getCurrentThermalStatus(pm) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static final class Api29 {
        static int getCurrentThermalStatus(PowerManager pm) {
            return pm.getCurrentThermalStatus();
        }
    }

    private static int[] readBatteryInfo(Context ctx) {
        try {
            Intent bat = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (bat != null) {
                int level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int status = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
                int pct = (level >= 0 && scale > 0) ? Math.round((level * 100f) / scale) : -1;
                return new int[]{pct, charging ? 1 : 0};
            }
        } catch (Throwable ignored) {
        }
        return new int[]{-1, 0};
    }

    // ---- Activity Lifecycle Dispatch ----

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getClass().getName().contains("ChessX0RSettingsActivity")) return;
        checkTiltBreakOnResume(activity);
        applyHighContrastClock(activity);
        applyThermalBoardGovernor(activity);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w != null) {
            synchronized (OWNED_REFRESH_ORIG) {
                OWNED_REFRESH_ORIG.remove(w);
            }
        }
        if (!Features.isEnabled(Features.CHESS_HIGH_CONTRAST_CLOCK_A11Y)) {
            restoreOwnedClockViews();
        }
    }

    public static void resetForTesting() {
        sessionResumeElapsedMs = 0L;
        accumulatedSessionMs = 0L;
        lastTiltPromptElapsedMs = 0L;
        synchronized (OWNED_CLOCK_VIEWS) {
            OWNED_CLOCK_VIEWS.clear();
        }
        synchronized (OWNED_REFRESH_ORIG) {
            OWNED_REFRESH_ORIG.clear();
        }
    }
}
