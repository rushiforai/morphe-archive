/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.settings.ZaloI18n;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean-Room Zalo Elite Chat Guards & Second-Brain Toolkit:
 * <ol>
 *   <li><b>Wrong-Group &amp; Cross-Chat Paste-Mismatch Guard</b>: alerts before sending into
 *       work/large groups when text matches sensitive keywords or was pasted from another chat
 *       within 30 seconds.</li>
 *   <li><b>VN Financial &amp; Deepfake Scam Shield</b>: scores incoming messages/calls from
 *       strangers combining bank account numbers + urgent loan/OTP/APK/VNeID lures.</li>
 *   <li><b>Anti-Edit Message History Diff</b>: captures local pre-edit snapshots (capped ring
 *       buffer, SHA-256 dedup) and computes human-readable word-level diffs.</li>
 *   <li><b>Second-Brain Markdown Clipping</b>: exports messages as Obsidian/Notion-ready
 *       Markdown notes with YAML frontmatter to {@code Downloads/ZaloBrain/}.</li>
 * </ol>
 */
public final class ZaloEliteChatGuards {

    private static final int MAX_EDIT_ENTRIES = 500;
    private static final long CROSS_CHAT_PASTE_WINDOW_MS = 30_000L;
    private static final Pattern BANK_STK_PATTERN = Pattern.compile("\\b\\d{9,16}\\b");
    private static final Pattern APK_OR_VNEID_PATTERN = Pattern.compile(
        "(?i)(\\.apk\\b|vneid|dichvucong|cong an|vien kiem sat|toa an|ma otp|otp\\b|cai ung dung|cap nhat sinh trac)");
    private static final Pattern URGENT_MONEY_PATTERN = Pattern.compile(
        "(?i)(muon tien|vay tien|chuyen khoan gap|ck gap|chuyen gap|ung giup|chuyen ho|gui gap|bi khoa tai khoan)");
    private static final Pattern SENSITIVE_SEND_PATTERN = Pattern.compile(
        "(?i)(mat khau|password|otp\\b|cccd|cmnd|so tai khoan|stk\\b|luong thang|sep\\b|noi xau|bi mat)");

    private static volatile String lastCopiedConvId = "";
    private static volatile String lastCopiedHash = "";
    private static volatile long lastCopiedAtMs = 0L;

    private static final Object EDIT_LOCK = new Object();

    private ZaloEliteChatGuards() { }

    // -------------------------------------------------------------------------
    // 1. Wrong-Group & Cross-Chat Paste-Mismatch Guard
    // -------------------------------------------------------------------------

    public static final class SendRiskVerdict {
        public final boolean shouldWarn;
        public final String reasonCode;
        public final String messageVi;
        public final String messageEn;

        public SendRiskVerdict(boolean shouldWarn, String reasonCode, String messageVi, String messageEn) {
            this.shouldWarn = shouldWarn;
            this.reasonCode = reasonCode;
            this.messageVi = messageVi;
            this.messageEn = messageEn;
        }
    }

    public static boolean isWrongGroupGuardEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.WRONG_GROUP_GUARD_ENABLED, false);
    }

    /** Records a copy event from a conversation for cross-chat paste mismatch detection. */
    public static void recordCopiedFromChat(String convId, String text, long nowMs) {
        if (convId == null || convId.trim().isEmpty() || text == null || text.trim().isEmpty()) return;
        lastCopiedConvId = convId.trim();
        lastCopiedHash = sha256Hex(text.trim());
        lastCopiedAtMs = nowMs;
    }

    public static void clearCopyTrackerForTest() {
        lastCopiedConvId = "";
        lastCopiedHash = "";
        lastCopiedAtMs = 0L;
    }

    /** Pure decision engine for Wrong-Group & Cross-Chat Paste-Mismatch Guard. */
    public static SendRiskVerdict evaluateSendRisk(String targetConvId, String text,
            boolean isWorkOrLargeGroup, long nowMs) {
        if (text == null || text.trim().isEmpty()) {
            return new SendRiskVerdict(false, "EMPTY", "", "");
        }
        String trimmed = text.trim();
        String safeTarget = targetConvId != null ? targetConvId.trim() : "";

        // Check 1: Cross-chat paste mismatch within 30 seconds
        if (!safeTarget.isEmpty() && !lastCopiedConvId.isEmpty()
                && !safeTarget.equals(lastCopiedConvId)
                && lastCopiedAtMs > 0L
                && (nowMs - lastCopiedAtMs) >= 0L
                && (nowMs - lastCopiedAtMs) <= CROSS_CHAT_PASTE_WINDOW_MS
                && sha256Hex(trimmed).equals(lastCopiedHash)) {
            return new SendRiskVerdict(
                true,
                "CROSS_CHAT_PASTE",
                "Nội dung này vừa được sao chép từ một cuộc trò chuyện khác (< 30 giây). Kiểm tra lại đúng phòng chat trước khi gửi!",
                "This text was copied from another chat (< 30s ago). Verify the target chat before sending!"
            );
        }

        // Check 2: Sensitive content sent to a work / large group
        if (isWorkOrLargeGroup) {
            String folded = foldVietnamese(trimmed);
            if (SENSITIVE_SEND_PATTERN.matcher(folded).find()) {
                return new SendRiskVerdict(
                    true,
                    "SENSITIVE_IN_WORK_GROUP",
                    "Phát hiện từ khóa nhạy cảm (mật khẩu / OTP / CCCD / STK / nội bộ) khi gửi vào nhóm Công việc.",
                    "Sensitive keyword detected (password / OTP / ID / bank / internal) while sending to a Work/Large group."
                );
            }
        }
        return new SendRiskVerdict(false, "SAFE", "", "");
    }

    // -------------------------------------------------------------------------
    // 2. VN Financial & Deepfake Scam Shield
    // -------------------------------------------------------------------------

    public enum ScamLevel {
        SAFE,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    public static final class ScamAssessment {
        public final ScamLevel level;
        public final int score;
        public final List<String> reasonsVi;
        public final List<String> reasonsEn;

        public ScamAssessment(ScamLevel level, int score, List<String> reasonsVi, List<String> reasonsEn) {
            this.level = level;
            this.score = score;
            this.reasonsVi = Collections.unmodifiableList(reasonsVi);
            this.reasonsEn = Collections.unmodifiableList(reasonsEn);
        }
    }

    public static boolean isScamShieldEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, false);
    }

    /** Pure VN financial & impersonation scam risk scorer. */
    public static ScamAssessment assessScamRisk(String text, boolean isStrangerOrNewContact, boolean isIncomingCall) {
        List<String> vi = new ArrayList<>();
        List<String> en = new ArrayList<>();
        int score = 0;

        if (isIncomingCall && isStrangerOrNewContact) {
            score += 35;
            vi.add("Cuộc gọi từ người lạ — tuyệt đối không cài tệp .apk và không đọc mã OTP.");
            en.add("Incoming call from a stranger — never install .apk files or read OTP codes.");
        }

        if (text != null && !text.trim().isEmpty()) {
            String folded = foldVietnamese(text);
            boolean hasStk = BANK_STK_PATTERN.matcher(folded).find();
            boolean hasUrgentMoney = URGENT_MONEY_PATTERN.matcher(folded).find();
            boolean hasApkOrVneid = APK_OR_VNEID_PATTERN.matcher(folded).find();

            if (hasApkOrVneid) {
                score += 55;
                vi.add("Chứa dấu hiệu giả mạo Công an / VNeID / OTP hoặc dụ cài tệp .apk.");
                en.add("Contains impersonation / VNeID / OTP or malicious .apk install lure.");
            }
            if (hasUrgentMoney) {
                score += 35;
                vi.add("Chứa dấu hiệu thúc giục mượn tiền / chuyển khoản gấp.");
                en.add("Contains urgent money-borrowing / wire-transfer pressure.");
            }
            if (hasStk && (hasUrgentMoney || isStrangerOrNewContact)) {
                score += 30;
                vi.add("Có số tài khoản ngân hàng đi kèm ngữ cảnh rủi ro.");
                en.add("Contains a bank account number in a high-risk context.");
            }
            if (isStrangerOrNewContact && (hasUrgentMoney || hasApkOrVneid)) {
                score += 20;
                vi.add("Gửi từ người lạ hoặc tài khoản chưa kết bạn.");
                en.add("Sent by a stranger or unverified account.");
            }
        }

        ScamLevel level = ScamLevel.SAFE;
        if (score >= 80) level = ScamLevel.CRITICAL;
        else if (score >= 55) level = ScamLevel.HIGH;
        else if (score >= 30) level = ScamLevel.MEDIUM;

        return new ScamAssessment(level, score, vi, en);
    }

    // -------------------------------------------------------------------------
    // 3. Anti-Edit / Message Edit History Diff
    // -------------------------------------------------------------------------

    public static final class EditRecord {
        public final String msgId;
        public final String convId;
        public final String sender;
        public final String originalText;
        public final String editedText;
        public final long editedAtMs;

        public EditRecord(String msgId, String convId, String sender,
                String originalText, String editedText, long editedAtMs) {
            this.msgId = msgId;
            this.convId = convId;
            this.sender = sender;
            this.originalText = originalText;
            this.editedText = editedText;
            this.editedAtMs = editedAtMs;
        }
    }

    public static boolean isAntiEditEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.ANTI_EDIT_HISTORY_ENABLED, false);
    }

    /** Records an observed message edit into local storage (capped at 500 entries, deduped). */
    public static boolean recordMessageEdit(Context context, String msgId, String convId,
            String sender, String originalText, String editedText, long nowMs) {
        if (context == null || originalText == null || editedText == null) return false;
        String orig = originalText.trim();
        String next = editedText.trim();
        if (orig.isEmpty() || orig.equals(next)) return false;

        synchronized (EDIT_LOCK) {
            List<EditRecord> all = loadEditHistory(context);
            String key = safeStr(msgId) + "|" + sha256Hex(orig + "->" + next);
            for (EditRecord r : all) {
                String rk = safeStr(r.msgId) + "|" + sha256Hex(r.originalText + "->" + r.editedText);
                if (key.equals(rk)) return false;
            }
            all.add(0, new EditRecord(safeStr(msgId), safeStr(convId), safeStr(sender), orig, next, nowMs));
            while (all.size() > MAX_EDIT_ENTRIES) {
                all.remove(all.size() - 1);
            }
            saveEditHistoryLocked(context, all);
            return true;
        }
    }

    public static List<EditRecord> loadEditHistory(Context context) {
        List<EditRecord> out = new ArrayList<>();
        if (context == null) return out;
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.ANTI_EDIT_HISTORY_JSON, "[]");
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new EditRecord(
                    o.optString("id", ""),
                    o.optString("c", ""),
                    o.optString("s", ""),
                    o.optString("o", ""),
                    o.optString("e", ""),
                    o.optLong("t", 0L)
                ));
            }
        } catch (Throwable ignored) { }
        return out;
    }

    private static void saveEditHistoryLocked(Context context, List<EditRecord> list) {
        try {
            JSONArray arr = new JSONArray();
            for (EditRecord r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.msgId);
                o.put("c", r.convId);
                o.put("s", r.sender);
                o.put("o", r.originalText);
                o.put("e", r.editedText);
                o.put("t", r.editedAtMs);
                arr.put(o);
            }
            ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.ANTI_EDIT_HISTORY_JSON, arr.toString()).apply();
        } catch (Throwable ignored) { }
    }

    /** Produces a concise inline diff string showing removed/added tokens. */
    public static String formatInlineDiff(String originalText, String editedText) {
        String orig = originalText == null ? "" : originalText.trim();
        String edit = editedText == null ? "" : editedText.trim();
        if (orig.equals(edit)) return edit;
        String[] a = orig.split("\\s+");
        String[] b = edit.split("\\s+");
        int prefix = 0;
        while (prefix < a.length && prefix < b.length && a[prefix].equals(b[prefix])) prefix++;
        int suffix = 0;
        while (suffix < (a.length - prefix) && suffix < (b.length - prefix)
                && a[a.length - 1 - suffix].equals(b[b.length - 1 - suffix])) suffix++;

        StringBuilder removed = new StringBuilder();
        for (int i = prefix; i < a.length - suffix; i++) {
            if (removed.length() > 0) removed.append(' ');
            removed.append(a[i]);
        }
        StringBuilder added = new StringBuilder();
        for (int i = prefix; i < b.length - suffix; i++) {
            if (added.length() > 0) added.append(' ');
            added.append(b[i]);
        }
        StringBuilder out = new StringBuilder();
        if (removed.length() > 0) out.append("[-").append(removed).append("]");
        if (added.length() > 0) {
            if (out.length() > 0) out.append(" -> ");
            out.append("[+").append(added).append("]");
        }
        return out.toString();
    }

    // -------------------------------------------------------------------------
    // 4. Second-Brain Markdown Clipping (Obsidian / Notion)
    // -------------------------------------------------------------------------

    /** Builds a clean Obsidian/Notion Markdown note with YAML frontmatter. */
    public static String buildMarkdownNote(String title, String sender, String conversation,
            String body, List<String> tags, long timestampMs) {
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String dateStr = iso.format(new Date(timestampMs > 0 ? timestampMs : System.currentTimeMillis()));
        StringBuilder sb = new StringBuilder(256);
        sb.append("---\n");
        sb.append("source: Zalo\n");
        sb.append("date: \"").append(dateStr).append("\"\n");
        sb.append("sender: \"").append(escapeYaml(sender)).append("\"\n");
        sb.append("conversation: \"").append(escapeYaml(conversation)).append("\"\n");
        sb.append("tags:\n  - zalo\n");
        if (tags != null) {
            for (String tag : tags) {
                String clean = sanitizeTag(tag);
                if (!clean.isEmpty() && !"zalo".equalsIgnoreCase(clean)) {
                    sb.append("  - ").append(clean).append('\n');
                }
            }
        }
        sb.append("---\n\n");
        sb.append("# ").append(title != null && !title.trim().isEmpty() ? title.trim() : "Zalo Clip").append("\n\n");
        sb.append(body == null ? "" : body.trim()).append('\n');
        return sb.toString();
    }

    public static String buildSafeMarkdownFileName(String title, long timestampMs) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        String stamp = fmt.format(new Date(timestampMs > 0 ? timestampMs : System.currentTimeMillis()));
        String base = foldVietnamese(title == null ? "zalo_clip" : title)
            .replaceAll("[^A-Za-z0-9_-]+", "_")
            .replaceAll("^_+|_+$", "");
        if (base.isEmpty()) base = "zalo_clip";
        if (base.length() > 40) base = base.substring(0, 40);
        return stamp + "_" + base + ".md";
    }

    /** Saves a Markdown clip into Downloads/ZaloBrain/ cleanly on API 26–38. */
    public static boolean exportMarkdownClip(Context context, String fileName, String markdownContent) {
        if (context == null || markdownContent == null) return false;
        String safeName = fileName != null && fileName.endsWith(".md")
            ? fileName.replaceAll("[^A-Za-z0-9._-]", "_")
            : buildSafeMarkdownFileName(fileName, System.currentTimeMillis());
        try {
            byte[] bytes = markdownContent.getBytes(StandardCharsets.UTF_8);
            if (Build.VERSION.SDK_INT >= 29) {
                return Api29BrainWriter.write(context, safeName, bytes);
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "ZaloBrain");
            if (!dir.exists() && !dir.mkdirs()) return false;
            File out = new File(dir, safeName);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(bytes);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class Api29BrainWriter {
        static boolean write(Context ctx, String fileName, byte[] data) throws Exception {
            ContentResolver cr = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/markdown");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ZaloBrain");
            Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return false;
            try (OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) return false;
                os.write(data);
            }
            return true;
        }
    }

    // -------------------------------------------------------------------------
    // Interactive Aurora Studios (Anti-Scam, Anti-Edit Diff, Second-Brain Clip)
    // -------------------------------------------------------------------------

    public static void openGuardStudio(Activity activity, boolean darkMode) {
        if (activity == null) return;
        boolean vi = "vi".equals(ZaloI18n.effectiveLang(activity));
        boolean wrongGroupOn = isWrongGroupGuardEnabled(activity);
        boolean scamOn = isScamShieldEnabled(activity);
        boolean antiEditOn = isAntiEditEnabled(activity);
        int editCount = loadEditHistory(activity).size();

        String[] items = new String[] {
            (wrongGroupOn ? "[ON] " : "[OFF] ") + (vi ? "Cảnh báo gửi nhầm nhóm & dán chéo chat" : "Wrong-Group & Cross-Chat Paste Guard"),
            (scamOn ? "[ON] " : "[OFF] ") + (vi ? "Khiên chống lừa đảo STK / VNeID / .apk" : "VN Financial & Deepfake Scam Shield"),
            (antiEditOn ? "[ON] " : "[OFF] ") + (vi ? "Lưu lịch sử tin nhắn bị sửa (" + editCount + ")" : "Anti-Edit Message History (" + editCount + ")"),
            vi ? "Kiểm tra nhanh nội dung nghi lừa đảo" : "Quick Scam Risk Checker",
            vi ? "Xem lịch sử tin nhắn đã sửa (Diff)" : "View Edited Message Diff History",
            vi ? "Lưu nhanh ghi chú Markdown (ZaloBrain)" : "Clip Note to Second-Brain (.md)"
        };

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Khiên Chat Tinh Hoa & Second-Brain" : "Elite Chat Guards & Second-Brain")
            .setItems(items, (d, which) -> {
                if (which == 0) {
                    ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.WRONG_GROUP_GUARD_ENABLED, !wrongGroupOn).apply();
                    Toast.makeText(activity, !wrongGroupOn
                        ? (vi ? "Đã bật Cảnh báo gửi nhầm nhóm" : "Wrong-Group Guard ON")
                        : (vi ? "Đã tắt Cảnh báo gửi nhầm nhóm" : "Wrong-Group Guard OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.VN_SCAM_SHIELD_ENABLED, !scamOn).apply();
                    Toast.makeText(activity, !scamOn
                        ? (vi ? "Đã bật Khiên chống lừa đảo VN" : "VN Scam Shield ON")
                        : (vi ? "Đã tắt Khiên chống lừa đảo VN" : "VN Scam Shield OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 2) {
                    ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.ANTI_EDIT_HISTORY_ENABLED, !antiEditOn).apply();
                    Toast.makeText(activity, !antiEditOn
                        ? (vi ? "Đã bật Lưu lịch sử tin bị sửa" : "Anti-Edit History ON")
                        : (vi ? "Đã tắt Lưu lịch sử tin bị sửa" : "Anti-Edit History OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 3) {
                    showScamCheckerDialog(activity, darkMode, vi);
                } else if (which == 4) {
                    showEditHistoryDialog(activity, darkMode, vi);
                } else if (which == 5) {
                    showMarkdownClipDialog(activity, darkMode, vi);
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static void showScamCheckerDialog(Activity activity, boolean darkMode, boolean vi) {
        EditText input = new EditText(activity);
        input.setHint(vi ? "Dán tin nhắn có STK / yêu cầu chuyển tiền / link..." : "Paste suspicious message...");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        ZaloUi.styleDialogEditText(input, activity, darkMode);
        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Soi Rủi Ro Lừa Đảo VN" : "VN Scam Risk Inspector")
            .setView(input)
            .setPositiveButton(vi ? "Phân tích" : "Analyze", (d, w) -> {
                ScamAssessment a = assessScamRisk(input.getText().toString(), true, false);
                StringBuilder msg = new StringBuilder();
                msg.append(vi ? "Mức độ: " : "Level: ").append(a.level.name())
                    .append(" (").append(a.score).append("/100)\n\n");
                List<String> list = vi ? a.reasonsVi : a.reasonsEn;
                if (list.isEmpty()) {
                    msg.append(vi ? "Chưa phát hiện dấu hiệu lừa đảo phổ biến." : "No common scam signals detected.");
                } else {
                    for (String r : list) msg.append("• ").append(r).append('\n');
                }
                new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
                    .setTitle(vi ? "Kết quả phân tích" : "Scam Assessment")
                    .setMessage(msg.toString().trim())
                    .setPositiveButton("OK", null)
                    .show();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }

    private static void showEditHistoryDialog(Activity activity, boolean darkMode, boolean vi) {
        List<EditRecord> list = loadEditHistory(activity);
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.US);
        if (list.isEmpty()) {
            sb.append(vi ? "Chưa có tin nhắn bị sửa nào được ghi nhận." : "No edited messages recorded yet.");
        } else {
            int max = Math.min(list.size(), 40);
            for (int i = 0; i < max; i++) {
                EditRecord r = list.get(i);
                sb.append("[").append(fmt.format(new Date(r.editedAtMs))).append("] ")
                    .append(r.sender.isEmpty() ? "?" : r.sender).append('\n')
                    .append("  Gốc: ").append(r.originalText).append('\n')
                    .append("  Mới: ").append(r.editedText).append('\n')
                    .append("  Diff: ").append(formatInlineDiff(r.originalText, r.editedText)).append("\n\n");
            }
        }
        ScrollView sv = new ScrollView(activity);
        TextView tv = ZaloUi.text(activity, sb.toString().trim(), darkMode);
        tv.setPadding(36, 24, 36, 24);
        sv.addView(tv);
        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Lịch Sử Tin Nhắn Đã Sửa" : "Edited Message Diff History")
            .setView(sv)
            .setPositiveButton("OK", null)
            .show();
    }

    private static void showMarkdownClipDialog(Activity activity, boolean darkMode, boolean vi) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 20, 36, 8);
        EditText title = new EditText(activity);
        title.setHint(vi ? "Tiêu đề ghi chú (vd: Bao gia khach A)" : "Note title");
        ZaloUi.styleDialogEditText(title, activity, darkMode);
        EditText body = new EditText(activity);
        body.setHint(vi ? "Nội dung tin nhắn cần lưu..." : "Message content to clip...");
        body.setMinLines(3);
        ZaloUi.styleDialogEditText(body, activity, darkMode);
        box.addView(title);
        box.addView(body);

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Lưu Vào Kho Ghi Chú (ZaloBrain)" : "Save to Second-Brain (.md)")
            .setView(box)
            .setPositiveButton(vi ? "Lưu .md" : "Save .md", (d, w) -> {
                long now = System.currentTimeMillis();
                String t = title.getText().toString().trim();
                String b = body.getText().toString().trim();
                String md = buildMarkdownNote(t, "Me", "Zalo", b, Collections.singletonList("clip"), now);
                String name = buildSafeMarkdownFileName(t, now);
                boolean ok = exportMarkdownClip(activity, name, md);
                Toast.makeText(activity, ok
                    ? (vi ? "Đã lưu Downloads/ZaloBrain/" + name : "Saved Downloads/ZaloBrain/" + name)
                    : (vi ? "Không thể lưu tệp Markdown" : "Failed to save Markdown"), Toast.LENGTH_LONG).show();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public static String foldVietnamese(String input) {
        if (input == null) return "";
        String norm = Normalizer.normalize(input, Normalizer.Form.NFD);
        String stripped = norm.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return stripped.replace('\u0111', 'd').replace('\u0110', 'D').toLowerCase(Locale.US);
    }

    private static String escapeYaml(String raw) {
        if (raw == null) return "";
        return raw.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").trim();
    }

    private static String sanitizeTag(String tag) {
        if (tag == null) return "";
        return foldVietnamese(tag).replaceAll("[^a-z0-9_-]+", "");
    }

    private static String safeStr(String s) {
        return s == null ? "" : s.trim();
    }

    private static String sha256Hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) sb.append(String.format(Locale.US, "%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable ignored) {
            return Integer.toHexString(value.hashCode());
        }
    }
}
