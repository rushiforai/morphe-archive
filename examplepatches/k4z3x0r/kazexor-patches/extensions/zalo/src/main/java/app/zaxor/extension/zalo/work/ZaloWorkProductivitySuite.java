/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.work;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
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
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import app.zaxor.extension.zalo.chat.ZaloEliteChatGuards;
import app.zaxor.extension.zalo.settings.ZaloI18n;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean-Room Zalo Work &amp; Productivity Elite Suite:
 * <ol>
 *   <li><b>Local Scheduled Message Queue</b>: offline scheduled message reminders with 1-tap
 *       copy/prefill at trigger time (zero unauthorized background API calls).</li>
 *   <li><b>Unreplied Radar &amp; Daily Work Digest</b>: identifies messages awaiting reply and
 *       summarizes urgent tasks, deadlines, and Vietnamese currency amounts offline.</li>
 *   <li><b>Off-Duty Work Stealth Mode</b>: 1-tap weekend/after-hours switch hiding work-tagged
 *       groups and muting their alerts while keeping family/VIP chats active.</li>
 *   <li><b>Incremental Encrypted Archive (.kxz) &amp; Offline Full-Text Search</b>: AES-256-GCM
 *       portable archive export + Vietnamese diacritic-insensitive full-text search.</li>
 * </ol>
 */
public final class ZaloWorkProductivitySuite {

    private static final int MAX_SCHEDULED_MESSAGES = 100;
    private static final int PBKDF2_ITERS = 65_536;
    private static final int GCM_TAG_BITS = 128;
    private static final Pattern ACTION_PATTERN = Pattern.compile(
        "(?i)(\\?|\\bgap\\b|\\bdeadline\\b|\\btruoc\\s+\\d{1,2}h|\\bck\\b|chuyen khoan|gui giup|xac nhan|bao gia)");
    private static final Pattern VN_AMOUNT_PATTERN = Pattern.compile(
        "(?i)\\b(\\d+(?:[.,]\\d+)?)\\s*(k|tr|trieu|nghin|ngan|vnd|d)(?:(\\d{1,2})\\b)?");

    private ZaloWorkProductivitySuite() { }

    // -------------------------------------------------------------------------
    // 1. Local Scheduled Message Queue
    // -------------------------------------------------------------------------

    public static final class ScheduledMessage {
        public final String id;
        public final String recipient;
        public final String message;
        public final long triggerAtMs;
        public final boolean sent;

        public ScheduledMessage(String id, String recipient, String message, long triggerAtMs, boolean sent) {
            this.id = id;
            this.recipient = recipient;
            this.message = message;
            this.triggerAtMs = triggerAtMs;
            this.sent = sent;
        }
    }

    public static List<ScheduledMessage> loadScheduledQueue(Context context) {
        List<ScheduledMessage> out = new ArrayList<>();
        if (context == null) return out;
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.SCHEDULED_MESSAGES_JSON, "[]");
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new ScheduledMessage(
                    o.optString("id", ""),
                    o.optString("r", ""),
                    o.optString("m", ""),
                    o.optLong("t", 0L),
                    o.optBoolean("s", false)
                ));
            }
        } catch (Throwable ignored) { }
        return out;
    }

    public static boolean addScheduledMessage(Context context, String recipient, String message, long triggerAtMs) {
        if (context == null || message == null || message.trim().isEmpty() || triggerAtMs <= 0L) return false;
        List<ScheduledMessage> list = loadScheduledQueue(context);
        if (list.size() >= MAX_SCHEDULED_MESSAGES) {
            list.remove(0);
        }
        String id = "sch_" + System.currentTimeMillis() + "_" + list.size();
        list.add(new ScheduledMessage(id, recipient == null ? "" : recipient.trim(), message.trim(), triggerAtMs, false));
        saveScheduledQueue(context, list);
        return true;
    }

    public static List<ScheduledMessage> findDueMessages(List<ScheduledMessage> queue, long nowMs) {
        List<ScheduledMessage> due = new ArrayList<>();
        if (queue == null) return due;
        for (ScheduledMessage m : queue) {
            if (!m.sent && m.triggerAtMs > 0L && m.triggerAtMs <= nowMs) {
                due.add(m);
            }
        }
        return due;
    }

    private static void saveScheduledQueue(Context context, List<ScheduledMessage> list) {
        try {
            JSONArray arr = new JSONArray();
            for (ScheduledMessage m : list) {
                JSONObject o = new JSONObject();
                o.put("id", m.id);
                o.put("r", m.recipient);
                o.put("m", m.message);
                o.put("t", m.triggerAtMs);
                o.put("s", m.sent);
                arr.put(o);
            }
            ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.SCHEDULED_MESSAGES_JSON, arr.toString()).apply();
        } catch (Throwable ignored) { }
    }

    // -------------------------------------------------------------------------
    // 2. Unreplied Radar & Daily Work Digest
    // -------------------------------------------------------------------------

    public static final class ChatSnippet {
        public final String chatName;
        public final String lastText;
        public final boolean lastFromMe;
        public final long timestampMs;

        public ChatSnippet(String chatName, String lastText, boolean lastFromMe, long timestampMs) {
            this.chatName = chatName == null ? "" : chatName;
            this.lastText = lastText == null ? "" : lastText;
            this.lastFromMe = lastFromMe;
            this.timestampMs = timestampMs;
        }
    }

    public static final class WorkDigestReport {
        public final List<ChatSnippet> unrepliedActionable;
        public final long totalVnAmountVnd;
        public final int totalScanned;

        public WorkDigestReport(List<ChatSnippet> unrepliedActionable, long totalVnAmountVnd, int totalScanned) {
            this.unrepliedActionable = Collections.unmodifiableList(unrepliedActionable);
            this.totalVnAmountVnd = totalVnAmountVnd;
            this.totalScanned = totalScanned;
        }
    }

    /** Analyzes snippets offline to find unreplied actionable chats and sum Vietnamese amounts. */
    public static WorkDigestReport buildWorkDigest(List<ChatSnippet> snippets) {
        List<ChatSnippet> unreplied = new ArrayList<>();
        long sumVnd = 0L;
        if (snippets == null) return new WorkDigestReport(unreplied, 0L, 0);

        for (ChatSnippet s : snippets) {
            if (s == null || s.lastText.trim().isEmpty()) continue;
            String folded = ZaloEliteChatGuards.foldVietnamese(s.lastText);
            if (!s.lastFromMe && ACTION_PATTERN.matcher(folded).find()) {
                unreplied.add(s);
            }
            sumVnd += parseVnAmountsSumVnd(folded);
        }
        return new WorkDigestReport(unreplied, sumVnd, snippets.size());
    }

    public static long parseVnAmountsSumVnd(String foldedText) {
        if (foldedText == null || foldedText.isEmpty()) return 0L;
        long total = 0L;
        Matcher m = VN_AMOUNT_PATTERN.matcher(foldedText);
        while (m.find()) {
            try {
                String numRaw = m.group(1).replace(',', '.');
                double val = Double.parseDouble(numRaw);
                String unit = m.group(2).toLowerCase(Locale.US);
                String tailFrac = m.group(3);
                if (tailFrac != null && !tailFrac.isEmpty() && !numRaw.contains(".")) {
                    val += Double.parseDouble("0." + tailFrac);
                }
                if ("k".equals(unit) || "nghin".equals(unit) || "ngan".equals(unit)) {
                    total += Math.round(val * 1_000.0);
                } else if ("tr".equals(unit) || "trieu".equals(unit)) {
                    total += Math.round(val * 1_000_000.0);
                } else {
                    total += Math.round(val);
                }
            } catch (Throwable ignored) { }
        }
        return total;
    }

    // -------------------------------------------------------------------------
    // 3. Off-Duty Work Stealth Mode
    // -------------------------------------------------------------------------

    public static boolean isOffDutyWorkStealthActive(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.OFF_DUTY_WORK_STEALTH, false);
    }

    public static void setOffDutyWorkStealth(Context context, boolean active) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.OFF_DUTY_WORK_STEALTH, active).apply();
    }

    public static Set<String> loadWorkKeywords(Context context) {
        Set<String> out = new HashSet<>();
        String raw = context != null
            ? ZaxorPrefs.of(context).getString(ZaxorPrefs.OFF_DUTY_WORK_KEYWORDS, "cong viec,cty,team,du an,work,phong")
            : "cong viec,cty,team,du an,work,phong";
        if (raw == null) return out;
        for (String part : raw.split(",")) {
            String f = ZaloEliteChatGuards.foldVietnamese(part).trim();
            if (!f.isEmpty()) out.add(f);
        }
        return out;
    }

    /** Returns true if a chat should be hidden/muted while Off-Duty Work Stealth is active. */
    public static boolean isWorkChatSuppressed(boolean offDutyActive, String chatName,
            List<String> chatTags, Set<String> workKeywords) {
        if (!offDutyActive) return false;
        if (workKeywords == null || workKeywords.isEmpty()) return false;
        String foldedName = ZaloEliteChatGuards.foldVietnamese(chatName);
        for (String kw : workKeywords) {
            if (!kw.isEmpty() && foldedName.contains(kw)) return true;
        }
        if (chatTags != null) {
            for (String tag : chatTags) {
                String foldedTag = ZaloEliteChatGuards.foldVietnamese(tag);
                for (String kw : workKeywords) {
                    if (!kw.isEmpty() && foldedTag.contains(kw)) return true;
                }
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // 4. Incremental Encrypted Archive (.kxz) & Offline Full-Text Search
    // -------------------------------------------------------------------------

    public static final class ArchiveEntry {
        public final String id;
        public final String chatName;
        public final String sender;
        public final String body;
        public final long timestampMs;

        public ArchiveEntry(String id, String chatName, String sender, String body, long timestampMs) {
            this.id = id == null ? "" : id;
            this.chatName = chatName == null ? "" : chatName;
            this.sender = sender == null ? "" : sender;
            this.body = body == null ? "" : body;
            this.timestampMs = timestampMs;
        }
    }

    /** Encrypts archive entries into a portable AES-256-GCM .kxz JSON envelope (pure Java, API 26+). */
    public static String encryptArchive(List<ArchiveEntry> entries, char[] passphrase) throws Exception {
        if (passphrase == null || passphrase.length < 4) {
            throw new IllegalArgumentException("Passphrase must be at least 4 characters");
        }
        StringBuilder sb = new StringBuilder();
        if (entries != null) {
            for (ArchiveEntry e : entries) {
                sb.append(b64Encode(e.id)).append('\t')
                    .append(b64Encode(e.chatName)).append('\t')
                    .append(b64Encode(e.sender)).append('\t')
                    .append(b64Encode(e.body)).append('\t')
                    .append(e.timestampMs).append('\n');
            }
        }
        byte[] plaintext = sb.toString().getBytes(StandardCharsets.UTF_8);
        SecureRandom rng = new SecureRandom();
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        rng.nextBytes(salt);
        rng.nextBytes(iv);

        SecretKeySpec key = deriveAesKey(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] ciphertext = cipher.doFinal(plaintext);

        int count = entries != null ? entries.size() : 0;
        return "{\"fmt\":\"kxz-v1\",\"count\":" + count
            + ",\"salt\":\"" + java.util.Base64.getEncoder().encodeToString(salt)
            + "\",\"iv\":\"" + java.util.Base64.getEncoder().encodeToString(iv)
            + "\",\"data\":\"" + java.util.Base64.getEncoder().encodeToString(ciphertext) + "\"}";
    }

    /** Decrypts a .kxz AES-256-GCM archive envelope back into searchable entries. */
    public static List<ArchiveEntry> decryptArchive(String kxzJson, char[] passphrase) throws Exception {
        if (kxzJson == null || !kxzJson.contains("\"fmt\":\"kxz-v1\"")) {
            throw new IllegalArgumentException("Unsupported archive format");
        }
        String saltB64 = extractJsonStringField(kxzJson, "salt");
        String ivB64 = extractJsonStringField(kxzJson, "iv");
        String dataB64 = extractJsonStringField(kxzJson, "data");
        if (saltB64 == null || ivB64 == null || dataB64 == null) {
            throw new IllegalArgumentException("Corrupt archive envelope");
        }
        byte[] salt = java.util.Base64.getDecoder().decode(saltB64);
        byte[] iv = java.util.Base64.getDecoder().decode(ivB64);
        byte[] data = java.util.Base64.getDecoder().decode(dataB64);

        SecretKeySpec key = deriveAesKey(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] plain = cipher.doFinal(data);

        String payload = new String(plain, StandardCharsets.UTF_8);
        List<ArchiveEntry> out = new ArrayList<>();
        if (payload.isEmpty()) return out;
        for (String line : payload.split("\n")) {
            if (line.isEmpty()) continue;
            String[] cols = line.split("\t", -1);
            if (cols.length < 5) continue;
            long ts = 0L;
            try { ts = Long.parseLong(cols[4]); } catch (Throwable ignored) { }
            out.add(new ArchiveEntry(
                b64Decode(cols[0]),
                b64Decode(cols[1]),
                b64Decode(cols[2]),
                b64Decode(cols[3]),
                ts
            ));
        }
        return out;
    }

    private static String b64Encode(String raw) {
        return java.util.Base64.getEncoder().encodeToString(
            (raw == null ? "" : raw).getBytes(StandardCharsets.UTF_8));
    }

    private static String b64Decode(String b64) {
        if (b64 == null || b64.isEmpty()) return "";
        return new String(java.util.Base64.getDecoder().decode(b64), StandardCharsets.UTF_8);
    }

    private static String extractJsonStringField(String json, String key) {
        String needle = "\"" + key + "\":\"";
        int idx = json.indexOf(needle);
        if (idx < 0) return null;
        int start = idx + needle.length();
        int end = json.indexOf('"', start);
        return end > start ? json.substring(start, end) : null;
    }

    /** Vietnamese diacritic-insensitive offline full-text search across archive entries. */
    public static List<ArchiveEntry> searchArchiveOffline(List<ArchiveEntry> entries, String query) {
        List<ArchiveEntry> hits = new ArrayList<>();
        if (entries == null || query == null || query.trim().isEmpty()) return hits;
        String[] tokens = ZaloEliteChatGuards.foldVietnamese(query).trim().split("\\s+");
        for (ArchiveEntry e : entries) {
            String hay = ZaloEliteChatGuards.foldVietnamese(e.chatName + " " + e.sender + " " + e.body);
            boolean allMatch = true;
            for (String tok : tokens) {
                if (!tok.isEmpty() && !hay.contains(tok)) {
                    allMatch = false;
                    break;
                }
            }
            if (allMatch) hits.add(e);
        }
        return hits;
    }

    private static SecretKeySpec deriveAesKey(char[] passphrase, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, PBKDF2_ITERS, 256);
        try {
            byte[] keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, "AES");
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean exportEncryptedArchiveToDownloads(Context context, String fileName, String kxzPayload) {
        if (context == null || kxzPayload == null) return false;
        String safe = (fileName != null && fileName.endsWith(".kxz"))
            ? fileName.replaceAll("[^A-Za-z0-9._-]", "_")
            : "zalo_archive_" + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date()) + ".kxz";
        try {
            byte[] bytes = kxzPayload.getBytes(StandardCharsets.UTF_8);
            if (Build.VERSION.SDK_INT >= 29) {
                return Api29ArchiveWriter.write(context, safe, bytes);
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "ZaloArchive");
            if (!dir.exists() && !dir.mkdirs()) return false;
            try (FileOutputStream fos = new FileOutputStream(new File(dir, safe))) {
                fos.write(bytes);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class Api29ArchiveWriter {
        static boolean write(Context ctx, String fileName, byte[] data) throws Exception {
            ContentResolver cr = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream");
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ZaloArchive");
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
    // Interactive Aurora Studio
    // -------------------------------------------------------------------------

    public static void openWorkSuiteStudio(Activity activity, boolean darkMode) {
        openWorkSuiteStudio(activity, darkMode, null);
    }

    public static void openWorkSuiteStudio(Activity activity, boolean darkMode, Runnable onRefresh) {
        if (activity == null) return;
        boolean vi = "vi".equals(ZaloI18n.effectiveLang(activity));
        boolean offDuty = isOffDutyWorkStealthActive(activity);
        int queueCount = loadScheduledQueue(activity).size();

        String[] items = new String[] {
            (offDuty ? "[ON] " : "[OFF] ") + (vi ? "Chế độ Nghỉ Ngơi (Ẩn sạch nhóm Công việc)" : "Off-Duty Work Stealth Mode"),
            vi ? "Hàng đợi Hẹn giờ gửi tin (" + queueCount + " tin)" : "Scheduled Message Queue (" + queueCount + ")",
            vi ? "Thêm tin nhắn hẹn giờ mới" : "Add Scheduled Message",
            vi ? "Tùy chỉnh từ khóa nhóm Công việc" : "Configure Work Group Keywords",
            vi ? "Xuất Kho Lưu Trữ Mã Hóa (.kxz)" : "Export Encrypted Archive (.kxz)"
        };

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Trợ Lý Công Việc & Hẹn Giờ" : "Work Focus & Scheduler Studio")
            .setItems(items, (d, which) -> {
                if (which == 0) {
                    setOffDutyWorkStealth(activity, !offDuty);
                    Toast.makeText(activity, !offDuty
                        ? (vi ? "Đã bật Chế độ Nghỉ Ngơi — ẩn nhóm Công việc" : "Off-Duty Work Stealth ON")
                        : (vi ? "Đã tắt Chế độ Nghỉ Ngơi" : "Off-Duty Work Stealth OFF"), Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                } else if (which == 1) {
                    showQueueDialog(activity, darkMode, vi);
                } else if (which == 2) {
                    showAddScheduledDialog(activity, darkMode, vi);
                } else if (which == 3) {
                    showWorkKeywordsDialog(activity, darkMode, vi);
                } else if (which == 4) {
                    showExportArchiveDialog(activity, darkMode, vi);
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static void showQueueDialog(Activity activity, boolean darkMode, boolean vi) {
        List<ScheduledMessage> list = loadScheduledQueue(activity);
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.US);
        StringBuilder sb = new StringBuilder();
        if (list.isEmpty()) {
            sb.append(vi ? "Chưa có tin nhắn hẹn giờ nào." : "No scheduled messages yet.");
        } else {
            for (ScheduledMessage m : list) {
                sb.append("• [").append(fmt.format(new Date(m.triggerAtMs))).append("] ")
                    .append(m.recipient.isEmpty() ? "Chat" : m.recipient).append(":\n  ")
                    .append(m.message).append("\n\n");
            }
        }
        ScrollView sv = new ScrollView(activity);
        TextView tv = ZaloUi.text(activity, sb.toString().trim(), darkMode);
        tv.setPadding(36, 24, 36, 24);
        sv.addView(tv);
        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Tin Nhắn Hẹn Giờ Cục Bộ" : "Local Scheduled Queue")
            .setView(sv)
            .setPositiveButton(vi ? "Sao chép tin gần nhất" : "Copy Latest", (d, w) -> {
                if (!list.isEmpty()) {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("ZaloScheduled", list.get(list.size() - 1).message));
                        Toast.makeText(activity, vi ? "Đã sao chép vào khay nhớ tạm" : "Copied to clipboard", Toast.LENGTH_SHORT).show();
                    }
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static void showAddScheduledDialog(Activity activity, boolean darkMode, boolean vi) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 20, 36, 8);
        EditText rcpt = new EditText(activity);
        rcpt.setHint(vi ? "Tên người nhận / Nhóm" : "Recipient / Group");
        ZaloUi.styleDialogEditText(rcpt, activity, darkMode);
        EditText msg = new EditText(activity);
        msg.setHint(vi ? "Nội dung tin nhắn..." : "Message text...");
        ZaloUi.styleDialogEditText(msg, activity, darkMode);
        EditText mins = new EditText(activity);
        mins.setHint(vi ? "Nhắc sau bao nhiêu phút? (mặc định 60)" : "Minutes from now (default 60)");
        ZaloUi.styleDialogEditText(mins, activity, darkMode);
        box.addView(rcpt);
        box.addView(msg);
        box.addView(mins);

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Hẹn Giờ Gửi Tin (An Toàn 100%)" : "Schedule Local Message")
            .setView(box)
            .setPositiveButton(vi ? "Lưu lịch" : "Schedule", (d, w) -> {
                long delayMin = 60L;
                try {
                    long parsed = Long.parseLong(mins.getText().toString().trim());
                    if (parsed > 0 && parsed <= 43_200) delayMin = parsed;
                } catch (Throwable ignored) { }
                boolean ok = addScheduledMessage(activity, rcpt.getText().toString(),
                    msg.getText().toString(), System.currentTimeMillis() + delayMin * 60_000L);
                Toast.makeText(activity, ok
                    ? (vi ? "Đã hẹn giờ sau " + delayMin + " phút" : "Scheduled in " + delayMin + " min")
                    : (vi ? "Nội dung không được để trống" : "Message cannot be empty"), Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }

    private static void showWorkKeywordsDialog(Activity activity, boolean darkMode, boolean vi) {
        EditText et = new EditText(activity);
        et.setText(ZaxorPrefs.of(activity).getString(ZaxorPrefs.OFF_DUTY_WORK_KEYWORDS, "cong viec,cty,team,du an,work,phong"));
        ZaloUi.styleDialogEditText(et, activity, darkMode);
        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Từ Khóa Nhóm Công Việc (phân cách dấu phẩy)" : "Work Group Keywords (CSV)")
            .setView(et)
            .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                ZaxorPrefs.of(activity).edit().putString(ZaxorPrefs.OFF_DUTY_WORK_KEYWORDS, et.getText().toString().trim()).apply();
                Toast.makeText(activity, vi ? "Đã cập nhật từ khóa Công việc" : "Work keywords updated", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }

    private static void showExportArchiveDialog(Activity activity, boolean darkMode, boolean vi) {
        EditText pass = new EditText(activity);
        pass.setHint(vi ? "Nhập mật khẩu mã hóa AES-256 (>= 4 ký tự)" : "AES-256 passphrase (>= 4 chars)");
        ZaloUi.styleDialogEditText(pass, activity, darkMode);
        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Xuất Kho Lưu Trữ Mã Hóa (.kxz)" : "Export Encrypted .kxz Archive")
            .setView(pass)
            .setPositiveButton(vi ? "Mã hóa & Xuất" : "Encrypt & Export", (d, w) -> {
                char[] pw = pass.getText().toString().toCharArray();
                try {
                    List<ArchiveEntry> entries = new ArrayList<>();
                    for (ScheduledMessage m : loadScheduledQueue(activity)) {
                        entries.add(new ArchiveEntry(m.id, m.recipient, "Scheduled", m.message, m.triggerAtMs));
                    }
                    String kxz = encryptArchive(entries, pw);
                    boolean ok = exportEncryptedArchiveToDownloads(activity, null, kxz);
                    Toast.makeText(activity, ok
                        ? (vi ? "Đã xuất vào Downloads/ZaloArchive/" : "Exported to Downloads/ZaloArchive/")
                        : (vi ? "Xuất thất bại" : "Export failed"), Toast.LENGTH_LONG).show();
                } catch (Throwable ex) {
                    Toast.makeText(activity, ex.getMessage(), Toast.LENGTH_SHORT).show();
                } finally {
                    Arrays.fill(pw, '\0');
                }
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }
}
