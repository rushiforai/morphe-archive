package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.gamereview.LichessSecurity;

/**
 * 100% Fair-Play, Strictly Post-Game FEN Study Bookmarks Vault.
 * Saves interesting positions from finished/archived/review boards along with ECO classification
 * and personal study notes locally on-device (max 64 entries) and exports PGN study packs.
 * Fail-closed: refuses to attach or capture on live, daily, puzzle, or in-progress bot games.
 */
public final class FenStudyVault {
    public static final int MAX_ENTRIES = 64;
    public static final int MAX_NOTE_LEN = 240;
    public static final int MAX_FEN_LEN = 128;
    public static final int MAX_ECO_LEN = 16;
    public static final int MAX_OPENING_LEN = 96;
    private static final Pattern STRICT_FEN_PATTERN = Pattern.compile(
            "^[pnbrqkPNBRQK1-8/]{15,72} [wb] (-|[KQkq]{1,4}) (-|[a-h][36])(?: \\d{1,4} \\d{1,4})?$");
    private static final String PREFS = "zaxor_chess_study_vault";
    private static final String KEY_ENTRIES = "bookmarks_json";

    public static final class Entry {
        public final String fen;
        public final String key;
        public final String eco;
        public final String openingName;
        public final String note;
        public final long savedAtMs;

        public Entry(String fen, String eco, String openingName, String note, long savedAtMs) {
            this.fen = fen == null ? "" : fen.trim();
            this.key = positionKey(this.fen);
            this.eco = sanitizeHeaderField(eco, MAX_ECO_LEN);
            this.openingName = sanitizeHeaderField(openingName, MAX_OPENING_LEN);
            this.note = sanitizeNote(note);
            this.savedAtMs = savedAtMs;
        }
    }

    private FenStudyVault() {}

    public static boolean enabled() {
        return Features.fenStudyVaultPatched() && Features.isEnabled(Features.FEN_STUDY_VAULT);
    }

    /** Strictly fail-closed Fair-Play screen guard matching PgnExport's post-game allowlist. */
    public static boolean canBookmarkScreen(String activityClassName) {
        return PgnExport.isAllowedPostGameScreen(activityClassName);
    }

    public static boolean isValidFen(String fen) {
        if (fen == null) return false;
        String t = fen.trim();
        if (t.isEmpty() || t.length() > MAX_FEN_LEN) return false;
        if (!STRICT_FEN_PATTERN.matcher(t).matches()) return false;
        int sp = t.indexOf(' ');
        if (sp <= 0) return false;
        String[] ranks = t.substring(0, sp).split("/", -1);
        return ranks.length == 8;
    }

    public static String positionKey(String fen) {
        if (fen == null) return "";
        String[] parts = fen.trim().split("\\s+");
        if (parts.length >= 2) return parts[0] + " " + parts[1];
        return fen.trim();
    }

    public static String sanitizeHeaderField(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            if (c == '"') c = '\'';
            else if (c == '[' || c == '{') c = '(';
            else if (c == ']' || c == '}') c = ')';
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static String sanitizeNote(String raw) {
        return sanitizeHeaderField(raw, MAX_NOTE_LEN);
    }

    public static List<Entry> upsertEntry(List<Entry> current, String fen, String eco, String openingName, String note, long nowMs) {
        List<Entry> out = new ArrayList<>();
        if (!isValidFen(fen)) {
            if (current != null) out.addAll(current);
            return out;
        }
        Entry next = new Entry(fen, eco, openingName, note, nowMs);
        out.add(next);
        if (current != null) {
            for (Entry e : current) {
                if (e == null || next.key.equals(e.key)) continue;
                out.add(e);
                if (out.size() >= MAX_ENTRIES) break;
            }
        }
        return out;
    }

    public static List<Entry> removeEntry(List<Entry> current, String posKey) {
        List<Entry> out = new ArrayList<>();
        if (current == null) return out;
        for (Entry e : current) {
            if (e != null && (posKey == null || !posKey.equals(e.key))) {
                out.add(e);
            }
        }
        return out;
    }

    public static String serialize(List<Entry> entries) {
        JSONArray arr = new JSONArray();
        if (entries != null) {
            int limit = Math.min(entries.size(), MAX_ENTRIES);
            for (int i = 0; i < limit; i++) {
                Entry e = entries.get(i);
                if (e == null || !isValidFen(e.fen)) continue;
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("fen", e.fen);
                    obj.put("eco", e.eco);
                    obj.put("opening", e.openingName);
                    obj.put("note", e.note);
                    obj.put("savedAt", e.savedAtMs);
                    arr.put(obj);
                } catch (Throwable ignored) {}
            }
        }
        return arr.toString();
    }

    public static List<Entry> deserialize(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        List<Entry> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            int n = Math.min(arr.length(), MAX_ENTRIES);
            for (int i = 0; i < n; i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String fen = obj.optString("fen", "");
                if (!isValidFen(fen)) continue;
                out.add(new Entry(
                    fen,
                    obj.optString("eco", ""),
                    obj.optString("opening", ""),
                    obj.optString("note", ""),
                    obj.optLong("savedAt", 0L)
                ));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    /** Formats all saved study positions into a standards-compliant multi-game PGN study pack. */
    public static String exportStudyPack(List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy.MM.dd", Locale.US);
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            if (e == null || !isValidFen(e.fen)) continue;
            if (sb.length() > 0) sb.append("\n\n");
            sb.append("[Event \"Chess X0R Study #").append(i + 1).append("\"]\n");
            sb.append("[Site \"Chess X0R Study Vault\"]\n");
            sb.append("[Date \"").append(fmt.format(new Date(e.savedAtMs > 0 ? e.savedAtMs : System.currentTimeMillis()))).append("\"]\n");
            if (!e.eco.isEmpty()) sb.append("[ECO \"").append(e.eco.replace("\"", "'")).append("\"]\n");
            if (!e.openingName.isEmpty()) sb.append("[Opening \"").append(e.openingName.replace("\"", "'")).append("\"]\n");
            sb.append("[SetUp \"1\"]\n");
            sb.append("[FEN \"").append(e.fen).append("\"]\n");
            sb.append("[Result \"*\"]\n\n");
            if (!e.note.isEmpty()) {
                sb.append("{ ").append(e.note).append(" } ");
            }
            sb.append('*');
        }
        return sb.toString();
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx != null ? ctx.getApplicationContext() : Utils.context();
        return app == null ? null : app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static List<Entry> loadAll(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return Collections.emptyList();
        return deserialize(p.getString(KEY_ENTRIES, ""));
    }

    public static void saveAll(Context ctx, List<Entry> entries) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            p.edit().putString(KEY_ENTRIES, serialize(entries)).apply();
        }
    }

    public static boolean savePosition(Context ctx, String activityClassName, String fen, String note) {
        if (!canBookmarkScreen(activityClassName) || !isValidFen(fen)) return false;
        OpeningExplorer.Opening op = OpeningExplorer.identify(fen);
        String eco = op != null ? op.eco : "";
        String name = op != null ? op.name : "";
        List<Entry> updated = upsertEntry(loadAll(ctx), fen, eco, name, note, System.currentTimeMillis());
        saveAll(ctx, updated);
        return true;
    }

    public static void updateNote(Context ctx, Entry target, String note) {
        if (target == null) return;
        List<Entry> updated = upsertEntry(loadAll(ctx), target.fen, target.eco, target.openingName, note, System.currentTimeMillis());
        saveAll(ctx, updated);
    }

    public static void deletePosition(Context ctx, String posKey) {
        saveAll(ctx, removeEntry(loadAll(ctx), posKey));
    }

    public static void clearAll(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p != null) p.edit().remove(KEY_ENTRIES).apply();
    }

    public static void promptSaveCurrentPosition(Activity activity, String fen) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || !canBookmarkScreen(activity.getClass().getName())) return;
        if (!isValidFen(fen)) {
            Utils.toast(ChessI18n.t("Chưa có thế cờ hậu-ván hợp lệ để lưu", "No valid post-game position loaded yet"));
            return;
        }
        OpeningExplorer.Opening op = OpeningExplorer.identify(fen);
        String header = op != null ? op.badge() : ChessI18n.t("Thế cờ phân tích hậu-ván", "Post-Game Study Position");
        EditText input = new EditText(activity);
        input.setHint(ChessI18n.t("Ghi chú bài học (VD: Bỏ lỡ đòn Rxc3+)", "Study note (e.g. Missed Rxc3+ tactic)"));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        int pad = Utils.dp(16);
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(pad, Utils.dp(8), pad, Utils.dp(4));
        wrap.addView(input);

        new AlertDialog.Builder(activity)
            .setTitle(ChessI18n.t("Lưu vào Kho thế cờ (Study Vault)", "Save to FEN Study Vault"))
            .setMessage(header + "\n" + fen)
            .setView(wrap)
            .setPositiveButton(ChessI18n.t("Lưu", "Save"), (d, w) -> {
                String note = input.getText() == null ? "" : input.getText().toString();
                if (savePosition(activity, activity.getClass().getName(), fen, note)) {
                    Utils.toast(ChessI18n.t("Đã lưu thế cờ vào Kho học tập!", "Position saved to Study Vault!"));
                }
            })
            .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
            .show();
    }

    public static void copyEntryFen(Context ctx, Entry entry) {
        if (ctx == null || entry == null) return;
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Chess Study FEN", entry.fen));
            Utils.toast(ChessI18n.t("Đã sao chép FEN!", "FEN copied to clipboard!"));
        }
    }

    public static void copyVaultStudyPack(Context ctx) {
        if (ctx == null) return;
        List<Entry> all = loadAll(ctx);
        if (all.isEmpty()) {
            Utils.toast(ChessI18n.t("Kho thế cờ đang trống", "Study Vault is empty"));
            return;
        }
        String pack = exportStudyPack(all);
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Chess X0R Study Pack PGN", pack));
            Utils.toast(ChessI18n.t("Đã sao chép " + all.size() + " thế cờ (PGN Study Pack)!", "Copied " + all.size() + " positions as PGN Study Pack!"));
        }
    }

    public static void openInLichess(Context ctx, Entry entry) {
        if (ctx == null || entry == null) return;
        String url = PgnExport.lichessAnalysisUrl(entry.fen);
        if (!LichessSecurity.isTrustedLichessUrl(url)) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable ignored) {
            Utils.toast(ChessI18n.t("Không thể mở trình duyệt", "Could not open browser"));
        }
    }
}
