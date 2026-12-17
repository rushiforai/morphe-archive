/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave11Helpers.java
// Java / Android API 26+ / Clean-Room Wave E 6 Exclusive Features (120 -> 125) + AES-256-GCM Vault Backup
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave E (Exclusive Final 6 Features — 120 to 125):
 * <ol>
 *   <li>Per-Contact Private Notes (on-device private CRM notepad per threadKey, excluded from export)</li>
 *   <li>Message Follow-Up Reminder (15m / 1h / 3h / Tomorrow 08:00 local alarm notification)</li>
 *   <li>Encrypted Vault Backup &amp; Restore (PBKDF2-HMAC-SHA256 + AES-256-GCM authenticated .x0r backup)</li>
 *   <li>Independent Messenger Font Scale (85% – 130% without affecting system-wide font size)</li>
 *   <li>Auto-Mute Inline Chat Videos (prevents accidental loud audio in offices/classrooms)</li>
 *   <li>Liquid Glass Chat Quick-Dock (default OFF floating dock for 1-tap access to all X0R tools)</li>
 * </ol>
 * 100% Non-Root, Android API 26 compile-clean, zero hardcoded obfuscated DEX symbols.
 */
@SuppressWarnings("unused")
public final class MessengerWave11Helpers {
    private static final String DOCK_TAG = "zaxor_wave11_quick_dock_pill";
    private static final String REMINDER_CHANNEL_ID = "zaxor_msg_reminders";
    private static final String BACKUP_MAGIC = "X0RV1:";
    private static final int PBKDF2_ITERATIONS = 65_536;
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;
    private static final int GCM_TAG_BITS = 128;

    private static final int[] FONT_SCALES_PCT = new int[]{85, 95, 100, 110, 120, 130};

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-wave11-io");
        t.setDaemon(true);
        return t;
    });

    private static volatile Map<String, String> cachedNotes;
    private static volatile int cachedFontScalePct = -1;

    private MessengerWave11Helpers() {}

    // ── 1. Per-Contact Private Notes ────────────────────────────────────────

    public static String getContactNote(String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return "";
        if (cachedNotes == null) {
            cachedNotes = parseNotesJson(MessengerSettings.getWave11ContactNotesJson());
        }
        String n = cachedNotes.get(threadKey.trim());
        return n != null ? n : "";
    }

    public static void setContactNote(String threadKey, String note) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        Map<String, String> next = new LinkedHashMap<>(
                cachedNotes != null ? cachedNotes : parseNotesJson(MessengerSettings.getWave11ContactNotesJson()));
        if (note == null || note.trim().isEmpty()) {
            next.remove(threadKey.trim());
        } else {
            String trimmed = note.trim();
            if (trimmed.length() > 2000) trimmed = trimmed.substring(0, 2000);
            next.put(threadKey.trim(), trimmed);
        }
        cachedNotes = Collections.unmodifiableMap(next);
        MessengerSettings.setWave11ContactNotesJson(encodeNotesJson(next));
    }

    public static int getContactNotesCount() {
        if (cachedNotes == null) {
            cachedNotes = parseNotesJson(MessengerSettings.getWave11ContactNotesJson());
        }
        return cachedNotes.size();
    }

    public static void showContactNoteGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final String curThread = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
        final String key = (curThread != null && !curThread.trim().isEmpty()) ? curThread.trim() : "global_notepad";
        final String existing = getContactNote(key);

        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        final EditText et = new EditText(act);
        et.setSaveEnabled(false);
        et.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        et.setText(existing);
        et.setHint(MessengerI18n.t(
                "Nhập ghi chú riêng tư (SĐT, địa chỉ, sinh nhật, công nợ...)...",
                "Write a private note (phone, address, birthday, orders...)..."));
        et.setTextColor(0xFFF8FAFC);
        et.setHintTextColor(0xFF64748B);
        et.setMinLines(4);
        et.setGravity(Gravity.TOP | Gravity.START);
        et.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        GradientDrawable etBg = new GradientDrawable();
        etBg.setColor(0x660F172A);
        etBg.setCornerRadius(dp(act, 14));
        etBg.setStroke(dp(act, 1), 0x5538BDF8);
        et.setBackground(etBg);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.bottomMargin = dp(act, 12);
        content.addView(et, elp);

        final Dialog[] dlgRef = new Dialog[1];
        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("💾 Lưu ghi chú riêng tư", "💾 Save private note"),
                MessengerI18n.t("Chỉ lưu cục bộ trên máy · Không bao giờ gửi lên mạng",
                        "Stored locally on-device only · Never uploaded"),
                MessengerI18n.t("Lưu", "Save"), true, v -> {
                    setContactNote(key, et.getText().toString());
                    Toast.makeText(act, MessengerI18n.t("✅ Đã lưu ghi chú riêng tư!", "✅ Private note saved!"),
                            Toast.LENGTH_SHORT).show();
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("📝 Sổ Tay Ghi Chú Riêng", "📝 Private Contact Notes"),
                MessengerI18n.t("Đoạn chat: " + key + " · Tổng " + getContactNotesCount() + " ghi chú",
                        "Thread: " + key + " · " + getContactNotesCount() + " saved notes"),
                content);
    }

    // ── 2. Message Follow-Up Reminder ───────────────────────────────────────

    public static long computeReminderTriggerMs(long nowMs, int optionIdx) {
        switch (optionIdx) {
            case 0: return nowMs + 15L * 60_000L;       // +15 min
            case 1: return nowMs + 60L * 60_000L;       // +1 hour
            case 2: return nowMs + 3L * 60L * 60_000L;  // +3 hours
            default: {
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(nowMs);
                cal.add(Calendar.DAY_OF_YEAR, 1);
                cal.set(Calendar.HOUR_OF_DAY, 8);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                return cal.getTimeInMillis();
            }
        }
    }

    public static void scheduleFollowUpReminder(final Context ctx, final String label, final long delayMs) {
        if (ctx == null || delayMs <= 0L) return;
        final Context appCtx = ctx.getApplicationContext();
        final long cappedDelay = Math.min(delayMs, 24L * 60L * 60_000L);
        new Handler(Looper.getMainLooper()).postDelayed(() -> postReminderNotification(appCtx, label), cappedDelay);
    }

    private static void postReminderNotification(Context ctx, String label) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                        REMINDER_CHANNEL_ID,
                        MessengerI18n.t("Nhắc nhở tin nhắn X0R", "X0R Message Reminders"),
                        NotificationManager.IMPORTANCE_HIGH);
                nm.createNotificationChannel(ch);
            }
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = launch != null ? PendingIntent.getActivity(ctx, 12101, launch, piFlags) : null;

            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, REMINDER_CHANNEL_ID)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(MessengerI18n.t("🔔 Nhắc trả lời tin nhắn (X0R)", "🔔 Follow-Up Reminder (X0R)"))
                    .setContentText(label != null && !label.isEmpty() ? label
                            : MessengerI18n.t("Đến giờ quay lại trả lời tin nhắn quan trọng!", "Time to reply to your flagged chat!"))
                    .setAutoCancel(true);
            if (pi != null) b.setContentIntent(pi);
            nm.notify((int) (System.currentTimeMillis() & 0x7FFF), b.build());
        } catch (Throwable t) {
            MessengerLogger.w("postReminderNotification failed: " + t.getMessage());
        }
    }

    public static void showReminderGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] dlgRef = new Dialog[1];
        String[][] presets = new String[][]{
                {MessengerI18n.t("Sau 15 phút", "In 15 minutes"), MessengerI18n.t("Nhắc nhanh ngay khi rảnh tay", "Quick nudge in 15m"), "15p"},
                {MessengerI18n.t("Sau 1 giờ", "In 1 hour"), MessengerI18n.t("Hợp lý khi đang bận họp / lái xe", "Ideal while driving or in a meeting"), "1h"},
                {MessengerI18n.t("Sau 3 giờ", "In 3 hours"), MessengerI18n.t("Nhắc lại vào cuối buổi", "Remind later in the day"), "3h"},
                {MessengerI18n.t("Sáng mai (08:00)", "Tomorrow morning (08:00)"), MessengerI18n.t("Đỡ quên tin nhắn quan trọng qua đêm", "Never forget overnight messages"), "08:00"}
        };
        for (int i = 0; i < presets.length; i++) {
            final int idx = i;
            final String title = presets[i][0];
            content.addView(buildGlassActionCard(act, title, presets[i][1], presets[i][2], i == 0, v -> {
                long now = System.currentTimeMillis();
                long trigger = computeReminderTriggerMs(now, idx);
                scheduleFollowUpReminder(act, MessengerI18n.t("Nhắc nhở đã hẹn: " + title, "Scheduled reminder: " + title),
                        Math.max(1000L, trigger - now));
                Toast.makeText(act, MessengerI18n.t("🔔 Đã đặt nhắc nhở: " + title, "🔔 Reminder scheduled: " + title),
                        Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            }));
        }
        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🔔 Hẹn Nhắc Trả Lời Tin Nhắn", "🔔 Message Follow-Up Reminder"),
                MessengerI18n.t("Chọn mốc thời gian nhắc lại cục bộ trên thiết bị",
                        "Pick when to receive a local follow-up alert"),
                content);
    }

    // ── 3. Encrypted Vault Backup & Restore (PBKDF2 + AES-256-GCM) ──────────

    /** Encrypts UTF-8 plaintext with PBKDF2-HMAC-SHA256 + AES-256-GCM authenticated encryption. */
    public static byte[] encryptVaultPayload(byte[] plaintext, char[] passphrase) throws Exception {
        if (plaintext == null || passphrase == null || passphrase.length < 4) {
            throw new IllegalArgumentException("Passphrase must be at least 4 characters");
        }
        SecureRandom rng = new SecureRandom();
        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[IV_LEN];
        rng.nextBytes(salt);
        rng.nextBytes(iv);

        SecretKeySpec key = deriveAes256Key(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        byte[] cipherBytes = cipher.doFinal(plaintext);

        ByteArrayOutputStream out = new ByteArrayOutputStream(BACKUP_MAGIC.length() + SALT_LEN + IV_LEN + cipherBytes.length);
        out.write(BACKUP_MAGIC.getBytes(StandardCharsets.US_ASCII));
        out.write(salt);
        out.write(iv);
        out.write(cipherBytes);
        return out.toByteArray();
    }

    /** Decrypts an authenticated AES-256-GCM {@code .x0r} backup payload; throws on wrong passphrase or tamper. */
    public static byte[] decryptVaultPayload(byte[] blob, char[] passphrase) throws Exception {
        byte[] magic = BACKUP_MAGIC.getBytes(StandardCharsets.US_ASCII);
        if (blob == null || blob.length <= magic.length + SALT_LEN + IV_LEN + 16 || passphrase == null) {
            throw new IllegalArgumentException("Invalid encrypted backup payload");
        }
        for (int i = 0; i < magic.length; i++) {
            if (blob[i] != magic[i]) throw new IllegalArgumentException("Unrecognized backup header");
        }
        int pos = magic.length;
        byte[] salt = new byte[SALT_LEN];
        System.arraycopy(blob, pos, salt, 0, SALT_LEN);
        pos += SALT_LEN;
        byte[] iv = new byte[IV_LEN];
        System.arraycopy(blob, pos, iv, 0, IV_LEN);
        pos += IV_LEN;
        int ctLen = blob.length - pos;
        byte[] ct = new byte[ctLen];
        System.arraycopy(blob, pos, ct, 0, ctLen);

        SecretKeySpec key = deriveAes256Key(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        return cipher.doFinal(ct);
    }

    private static SecretKeySpec deriveAes256Key(char[] passphrase, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, 256);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = skf.generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, "AES");
        } finally {
            spec.clearPassword();
        }
    }

    public static void showEncryptedVaultBackupDialog(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final MessengerSettingsUi ui = new MessengerSettingsUi(act, MessengerSettings.resolveUiLight(act));
        LinearLayout body = ui.column();
        ui.add(body, ui.notice(MessengerI18n.t(
                "Toàn bộ Kho tin nhắn thu hồi sẽ được mã hóa AES-256-GCM và lưu vào Download/Zaxor/Messenger/Backups/.",
                "Your entire Recalled Vault will be encrypted with AES-256-GCM and saved to Download/Zaxor/Messenger/Backups/."), false), 0);
        final EditText passEt = ui.pillField(MessengerI18n.t(
                "Nhập mật khẩu mã hóa (tối thiểu 4 ký tự)...",
                "Enter backup passphrase (min 4 chars)..."), 128, true);
        passEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        ui.add(body, passEt, 10);

        MessengerSettingsDialog.showAuroraSheetDialog(
                act, ui,
                MessengerI18n.t("🔐 Sao Lưu Kho Thu Hồi (AES-256)", "🔐 Encrypted Vault Backup (AES-256)"),
                MessengerI18n.t("Xuất tệp .x0r mã hóa đầu-cuối 100% offline",
                        "Export end-to-end encrypted .x0r archive 100% offline"),
                body,
                MessengerI18n.t("Xuất file .x0r", "Export .x0r"),
                () -> {
                    final char[] pass = passEt.getText().toString().toCharArray();
                    if (pass.length < 4) {
                        Toast.makeText(act, MessengerI18n.t("Mật khẩu phải từ 4 ký tự trở lên.", "Passphrase must be 4+ chars."),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    exportEncryptedVaultAsync(act.getApplicationContext(), pass);
                },
                MessengerI18n.t("Hủy", "Cancel"));
    }

    private static void exportEncryptedVaultAsync(final Context ctx, final char[] pass) {
        IO_EXEC.execute(() -> {
            try {
                File vaultFile = new File(ctx.getFilesDir(), "zaxor_messenger_recalled_vault.json");
                if (!vaultFile.isFile() || vaultFile.length() == 0L) {
                    toastMain(ctx, MessengerI18n.t("Kho tin nhắn thu hồi hiện đang trống.", "Recalled Vault is currently empty."));
                    return;
                }
                byte[] plain = readFileBytes(vaultFile);
                byte[] encrypted = encryptVaultPayload(plain, pass);
                String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                String name = "X0R_Vault_Backup_" + ts + ".x0r";

                if (Build.VERSION.SDK_INT >= 29) {
                    ContentResolver cr = ctx.getContentResolver();
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream");
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Zaxor/Messenger/Backups");
                    cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                    Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri != null) {
                        try (OutputStream os = cr.openOutputStream(uri)) {
                            if (os != null) {
                                os.write(encrypted);
                                os.flush();
                            }
                        }
                        cv.clear();
                        cv.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        cr.update(uri, cv, null, null);
                        toastMain(ctx, MessengerI18n.t(
                                "✅ Đã xuất bản sao lưu mã hóa AES-256: " + name,
                                "✅ Exported AES-256 encrypted backup: " + name));
                        return;
                    }
                }
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        "Zaxor/Messenger/Backups");
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
                File out = new File(dir, name);
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    fos.write(encrypted);
                    fos.flush();
                }
                toastMain(ctx, MessengerI18n.t("✅ Đã lưu sao lưu mã hóa: " + name, "✅ Saved encrypted backup: " + name));
            } catch (Throwable t) {
                MessengerLogger.w("exportEncryptedVaultAsync failed: " + t.getMessage());
                toastMain(ctx, MessengerI18n.t("❌ Xuất sao lưu thất bại.", "❌ Encrypted backup failed."));
            }
        });
    }

    // ── 4. Independent Messenger Font Scale (85% – 130%) ────────────────────

    public static int getChatFontScalePct() {
        int s = cachedFontScalePct;
        if (s > 0) return s;
        int stored = clampFontScalePct(MessengerSettings.getWave11FontScalePct());
        cachedFontScalePct = stored;
        return stored;
    }

    public static void setChatFontScalePct(int pct) {
        int clamped = clampFontScalePct(pct);
        cachedFontScalePct = clamped;
        MessengerSettings.setWave11FontScalePct(clamped);
    }

    static int clampFontScalePct(int pct) {
        if (pct < 75 || pct > 150) return 100;
        return pct;
    }

    @SuppressWarnings("deprecation")
    public static void applyChatFontScale(Context ctx) {
        if (ctx == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_CHAT_FONT_SCALE)) return;
        int pct = getChatFontScalePct();
        if (pct == 100) return;
        try {
            Resources res = ctx.getResources();
            Configuration cfg = new Configuration(res.getConfiguration());
            float target = pct / 100f;
            if (Math.abs(cfg.fontScale - target) > 0.01f) {
                cfg.fontScale = target;
                DisplayMetrics dm = res.getDisplayMetrics();
                res.updateConfiguration(cfg, dm);
            }
        } catch (Throwable ignored) {}
    }

    public static void showFontScaleGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final int cur = getChatFontScalePct();
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] dlgRef = new Dialog[1];
        for (final int pct : FONT_SCALES_PCT) {
            boolean sel = (pct == cur);
            String desc = pct == 100
                    ? MessengerI18n.t("Cỡ chữ mặc định hệ thống", "Default system size")
                    : (pct < 100 ? MessengerI18n.t("Gọn hơn · Xem được nhiều dòng tin hơn", "Compact · Fit more messages on screen")
                            : MessengerI18n.t("To rõ hơn · Dễ đọc không mỏi mắt", "Larger · Easier reading"));
            content.addView(buildGlassActionCard(act, pct + "%", desc, sel ? "✓" : "Chọn", sel, v -> {
                setChatFontScalePct(pct);
                applyChatFontScale(act);
                Toast.makeText(act, MessengerI18n.t("🔤 Đã đặt cỡ chữ Messenger: " + pct + "%",
                        "🔤 Messenger font scale set to " + pct + "%"), Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            }));
        }
        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🔤 Cỡ Chữ Riêng Messenger", "🔤 Messenger Font Scale"),
                MessengerI18n.t("Không ảnh hưởng cỡ chữ các ứng dụng khác trên máy",
                        "Applies inside Messenger only without changing system font"),
                content);
    }

    // ── 5. Auto-Mute Inline Chat Videos ─────────────────────────────────────

    public static boolean shouldAutoMuteVideos() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_AUTO_MUTE_VIDEOS);
    }

    public static void maybeMuteVideoPlayer(android.media.MediaPlayer mp) {
        if (mp == null || !shouldAutoMuteVideos()) return;
        try {
            mp.setVolume(0f, 0f);
        } catch (Throwable ignored) {}
    }

    // ── 6. Liquid Glass Chat Quick-Dock (Default OFF) ───────────────────────

    public static void attachQuickDockIfEnabled(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
                View existing = decor.findViewWithTag(DOCK_TAG);
                if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CHAT_QUICK_DOCK)) {
                    if (existing != null) decor.removeView(existing);
                    return;
                }
                if (existing != null) return;
                TextView pill = new TextView(act);
                pill.setTag(DOCK_TAG);
                pill.setText("✦ X0R");
                pill.setTextColor(Color.WHITE);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setPadding(dp(act, 11), dp(act, 6), dp(act, 11), dp(act, 6));
                GradientDrawable bg = new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{0x880B1324, 0x991E3A8A});
                bg.setCornerRadius(dp(act, 18));
                bg.setStroke(dp(act, 1), 0x997DD3FC);
                pill.setBackground(bg);
                pill.setElevation(dp(act, 10));
                pill.setOnClickListener(v -> showQuickDockGlassSheet(act));
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.END | Gravity.CENTER_VERTICAL);
                lp.rightMargin = dp(act, 8);
                decor.addView(pill, lp);
            } catch (Throwable ignored) {}
        });
    }

    public static void showQuickDockGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] dlgRef = new Dialog[1];

        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_CONTACT_NOTES.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("📝 Sổ tay ghi chú đoạn chat này", "📝 Private note for this chat"),
                    MessengerI18n.t("Lưu SĐT, địa chỉ, công nợ riêng tư", "Save private contact notes locally"),
                    "Mở", true, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); showContactNoteGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_MESSAGE_REMINDER.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("🔔 Hẹn nhắc trả lời tin nhắn", "🔔 Set follow-up reminder"),
                    MessengerI18n.t("15 phút · 1 giờ · 3 giờ · Sáng mai", "15m · 1h · 3h · Tomorrow 08:00"),
                    "Hẹn", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); showReminderGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_QUICK_MACROS.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("⚡ Tin nhắn mẫu nhanh & /calc", "⚡ Quick macros & /calc"),
                    MessengerI18n.t("Chép nhanh STK, địa chỉ, câu mẫu", "One-tap snippets & calculator"),
                    "Mở", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave10Helpers.showQuickMacrosGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_SEND_ANY_FILE.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("📎 Gửi tệp bất kỳ (.zip, .pdf, .apk...)", "📎 Send any file attachment"),
                    MessengerI18n.t("Mở trình chọn tài liệu hệ thống", "System document picker bridge"),
                    "Chọn", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave10Helpers.launchAnyFilePicker(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_SMART_CACHE_CLEANER.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("🧹 Dọn rác cache thông minh", "🧹 Smart cache cleaner"),
                    MessengerI18n.t("Giải phóng bộ nhớ · Giữ nguyên Kho X0R", "Reclaim cache · Vault 100% safe"),
                    "Quét", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave10Helpers.showSmartCacheCleanerGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_VAULT_ENCRYPTED_BACKUP.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("🔐 Sao lưu Kho thu hồi (AES-256)", "🔐 Encrypted Vault Backup"),
                    MessengerI18n.t("Xuất file .x0r có mật khẩu bảo vệ", "Export password-protected .x0r file"),
                    "Xuất", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); showEncryptedVaultBackupDialog(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_PHOTO_WATERMARK.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("🛡️ Đóng dấu chìm chống trộm ảnh/CCCD", "🛡️ Photo Anti-Fraud Watermark"),
                    MessengerI18n.t("Đóng chữ chìm chéo trước khi gửi ảnh", "Stamp diagonal text on outgoing photos"),
                    "Studio", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave12Helpers.showPhotoWatermarkGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_VAULT_HTML_EXPORTER.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("📄 Xuất biên bản Kho thu hồi (.HTML)", "📄 Export Vault HTML Dossier"),
                    MessengerI18n.t("Xuất file .html đẹp chuẩn in A4 PDF", "Print-ready A4 HTML evidence report"),
                    "HTML", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave12Helpers.showVaultHtmlExportGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_CUSTOM_ACCENT_COLOR.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("🎨 Studio màu chủ đạo Kính Lỏng", "🎨 Liquid Glass Accent Studio"),
                    MessengerI18n.t("8 bảng màu sang trọng + mã Hex tùy ý", "8 luxury palettes + custom Hex"),
                    "Màu", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave13Helpers.showAccentColorGlassSheet(act); }));
        }
        if (MessengerSettings.isApplied(MessengerPatchFeature.X0R_SESSION_DIAGNOSTICS_DASHBOARD.id)) {
            content.addView(buildGlassActionCard(act,
                    MessengerI18n.t("📊 Chẩn đoán hệ thống X0R", "📊 X0R Live Diagnostics"),
                    MessengerI18n.t("Xem bộ nhớ Heap, số bản vá & báo cáo sạch PII", "Live heap, patch health & zero-PII copy"),
                    "Xem", false, v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); MessengerWave13Helpers.showDiagnosticsCockpitGlassSheet(act); }));
        }

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("✦ Bảng Công Cụ Nhanh X0R", "✦ X0R Liquid Glass Quick-Dock"),
                MessengerI18n.t("Truy cập nhanh mọi vũ khí KazeXor trong 1 chạm",
                        "One-tap access to your KazeXor toolkit"),
                content);
    }

    // ── Shared Liquid Glass Sheet (API 31+ Real Blur + API 26 Fallback) ─────

    private static Dialog showGlassSheet(Activity act, String title, String subtitle, View body) {
        final Dialog dialog = new Dialog(act);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (dialog.getWindow() != null) dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        dialog.setCanceledOnTouchOutside(true);
        final boolean hasBlur = Build.VERSION.SDK_INT >= 31;

        LinearLayout sheet = new LinearLayout(act);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                hasBlur ? new int[]{0x7A0D1629, 0x94070C18} : new int[]{0xEC0C1324, 0xF5060A14});
        float rTop = dp(act, 28);
        bg.setCornerRadii(new float[]{rTop, rTop, rTop, rTop, 0f, 0f, 0f, 0f});
        bg.setStroke(dp(act, 1), 0x59BAE6FD);
        sheet.setBackground(bg);
        sheet.setClipToOutline(true);
        sheet.setPadding(dp(act, 18), dp(act, 12), dp(act, 18), dp(act, 22));

        View handle = new View(act);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x88E2E8F0);
        hBg.setCornerRadius(dp(act, 3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(act, 44), dp(act, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = dp(act, 14);
        sheet.addView(handle, hlp);

        TextView tTv = new TextView(act);
        tTv.setText(title);
        tTv.setTextColor(0xFFF8FAFC);
        tTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        tTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        sheet.addView(tTv);

        TextView sTv = new TextView(act);
        sTv.setText(subtitle);
        sTv.setTextColor(0xFF94A3B8);
        sTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(act, 3);
        slp.bottomMargin = dp(act, 14);
        sheet.addView(sTv, slp);

        sheet.addView(body);

        TextView closeBtn = new TextView(act);
        closeBtn.setText(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setTextColor(0xFFCBD5E1);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setPadding(dp(act, 16), dp(act, 12), dp(act, 16), dp(act, 12));
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(hasBlur ? 0x661E293B : 0xFF1E293B);
        cBg.setCornerRadius(dp(act, 16));
        cBg.setStroke(dp(act, 1), 0x38FFFFFF);
        closeBtn.setBackground(cBg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(act, 6);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        sheet.addView(closeBtn, clp);

        dialog.setContentView(sheet);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            w.setDimAmount(hasBlur ? 0.32f : 0.58f);
            if (Build.VERSION.SDK_INT >= 31) {
                Api31Blur.apply(w);
            }
        }
        sheet.setTranslationY(dp(act, 80));
        sheet.setAlpha(0f);
        sheet.animate().translationY(0f).alpha(1f).setDuration(200).start();
        dialog.show();
        return dialog;
    }

    @TargetApi(31)
    private static final class Api31Blur {
        static void apply(Window w) {
            try {
                w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.setBlurBehindRadius(28);
                w.setAttributes(lp);
                w.setBackgroundBlurRadius(64);
            } catch (Throwable ignored) {}
        }
    }

    private static View buildGlassActionCard(
            Context ctx, String title, String subtitle, String pillText, boolean highlight, View.OnClickListener onClick) {
        final boolean hasBlur = Build.VERSION.SDK_INT >= 31;
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                hasBlur
                        ? (highlight ? new int[]{0x6616305C, 0x520F2242} : new int[]{0x4D1E293B, 0x400F172A})
                        : (highlight ? new int[]{0xFF13223D, 0xFF0F1B33} : new int[]{0xFF111827, 0xFF0D1322}));
        bg.setCornerRadius(dp(ctx, 16));
        bg.setStroke(dp(ctx, 1), highlight ? 0x997DD3FC : 0x40E2E8F0);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 9);
        card.setLayoutParams(lp);

        LinearLayout left = new LinearLayout(ctx);
        left.setOrientation(LinearLayout.VERTICAL);
        TextView tv1 = new TextView(ctx);
        tv1.setText(title);
        tv1.setTextColor(0xFFF1F5F9);
        tv1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv1.setTypeface(Typeface.DEFAULT_BOLD);
        left.addView(tv1);
        TextView tv2 = new TextView(ctx);
        tv2.setText(subtitle);
        tv2.setTextColor(0xFF94A3B8);
        tv2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        left.addView(tv2);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        llp.rightMargin = dp(ctx, 8);
        card.addView(left, llp);

        TextView pill = new TextView(ctx);
        pill.setText(pillText);
        pill.setTextColor(highlight ? 0xFF38BDF8 : 0xFFE2E8F0);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0x73060C1A);
        pbg.setCornerRadius(dp(ctx, 12));
        pbg.setStroke(dp(ctx, 1), highlight ? 0x8038BDF8 : 0x4494A3B8);
        pill.setBackground(pbg);
        card.addView(pill);

        card.setOnClickListener(onClick);
        return card;
    }

    // ── Utilities ───────────────────────────────────────────────────────────

    private static byte[] readFileBytes(File f) throws Exception {
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream baos = new ByteArrayOutputStream((int) f.length())) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) baos.write(buf, 0, n);
            return baos.toByteArray();
        }
    }

    private static Map<String, String> parseNotesJson(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONObject o = new JSONObject(raw);
            Iterator<String> it = o.keys();
            while (it.hasNext()) {
                String k = it.next();
                String v = o.optString(k, "");
                if (!k.isEmpty() && !v.isEmpty()) out.put(k, v);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static String encodeNotesJson(Map<String, String> map) {
        JSONObject o = new JSONObject();
        try {
            for (Map.Entry<String, String> e : map.entrySet()) o.put(e.getKey(), e.getValue());
        } catch (Throwable ignored) {}
        return o.toString();
    }

    private static void toastMain(Context ctx, String msg) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try { Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_LONG).show(); } catch (Throwable ignored) {}
        });
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static void clearTestState() {
        cachedNotes = null;
        cachedFontScalePct = -1;
    }
}
