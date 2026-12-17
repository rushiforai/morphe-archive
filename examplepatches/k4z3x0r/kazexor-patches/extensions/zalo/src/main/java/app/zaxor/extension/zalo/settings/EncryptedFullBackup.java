/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Passphrase-encrypted Full X0R Vault Backup ({@code .kxbackup}) using authenticated
 * AES-256-GCM + PBKDF2-HMAC-SHA256 (120,000 iterations, AAD-bound header).
 *
 * <p>Bundles portable X0R Settings alongside per-account Notes, Bookmarks, Recalled Vault,
 * OA Allowlist/Blocklist, Share Sheet Pins, Chat Highlights, and Reminder Templates in a single
 * authenticated offline file. Passphrases are never stored, cached, or logged.
 */
public final class EncryptedFullBackup extends Fragment {
    private static final String TAG = "EncryptedFullBackup";
    private static final String FOLDER = "Zaxor";
    private static final int PICK_ENCRYPTED_BACKUP = 1094;

    public static final byte[] MAGIC = new byte[] { 'K', 'X', 'B', 'K' };
    public static final byte VERSION = 1;
    public static final int SALT_BYTES = 16;
    public static final int IV_BYTES = 12;
    public static final int HEADER_BYTES = 4 + 1 + SALT_BYTES + IV_BYTES;
    public static final int GCM_TAG_BITS = 128;
    public static final int PBKDF2_ITERATIONS = 120_000;
    public static final int KEY_BITS = 256;
    public static final int MIN_PASSPHRASE_LEN = 6;
    public static final int MAX_ENVELOPE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_VAULT_FILES_TOTAL_BYTES = 8 * 1024 * 1024;
    private static final int MAX_SINGLE_VAULT_FILE_BYTES = 2 * 1024 * 1024;

    private static final String[] VAULT_FILE_PREFIXES = {
        "zaxor_reminders_",
        "zaxor_bookmarks_",
        "zaxor_contact_notes_",
        "zaxor_recalled_",
        "zaxor_call_rec_index_",
        "zaxor_call_shield_",
        "zaxor_notif_history_",
    };

    private static final String[] PRIVATE_PREF_PREFIXES = {
        ZaxorPrefs.OA_ALLOWLIST_UIDS,
        ZaxorPrefs.OA_BLOCKED_UIDS,
        ZaxorPrefs.SHARE_SHEET_PINNED_UIDS,
        ZaxorPrefs.CLEAN_CHAT_HIGHLIGHTED_IDS,
        ZaxorPrefs.CLEAN_CHAT_CUSTOM_NAMES_PREFIX,
        ZaxorPrefs.CLEAN_CHAT_HIDDEN_PREVIEW_IDS,
        ZaxorPrefs.CLEAN_CHAT_HIDDEN_AVATAR_IDS,
        ZaxorPrefs.CLEAN_CHAT_NO_UNREAD_IDS,
        ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX,
        ZaxorPrefs.READ_ONLY_CHAT_IDS,
        ZaxorPrefs.SEND_GUARD_CHAT_IDS,
        ZaxorPrefs.MUTE_ALL_GROUP_OVERRIDE,
        ZaxorPrefs.WORK_QUIET_SCHEDULE_JSON,
    };

    private static final String ARG_DARK = "dark";
    private static final String ARG_VI = "vi";

    private boolean darkMode;
    private boolean vi;
    private Runnable onRestored;

    // ==================== Pure-JVM AES-256-GCM + PBKDF2 container ====================

    /** Encrypts and GZIP-compresses {@code plaintext} into a {@code .kxbackup} authenticated envelope. */
    public static byte[] encryptPayload(byte[] plaintext, char[] passphrase) throws GeneralSecurityException, IOException {
        if (plaintext == null) throw new IllegalArgumentException("plaintext is null");
        if (passphrase == null || passphrase.length < MIN_PASSPHRASE_LEN) {
            throw new IllegalArgumentException("Passphrase must be at least " + MIN_PASSPHRASE_LEN + " characters");
        }
        char[] pwCopy = Arrays.copyOf(passphrase, passphrase.length);
        byte[] keyBytes = null;
        try {
            byte[] compressed = gzip(plaintext);
            SecureRandom rng = new SecureRandom();
            byte[] salt = new byte[SALT_BYTES];
            byte[] iv = new byte[IV_BYTES];
            rng.nextBytes(salt);
            rng.nextBytes(iv);

            byte[] header = new byte[HEADER_BYTES];
            System.arraycopy(MAGIC, 0, header, 0, 4);
            header[4] = VERSION;
            System.arraycopy(salt, 0, header, 5, SALT_BYTES);
            System.arraycopy(iv, 0, header, 5 + SALT_BYTES, IV_BYTES);

            keyBytes = deriveKey(pwCopy, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            cipher.updateAAD(header);
            byte[] ciphertext = cipher.doFinal(compressed);

            byte[] envelope = new byte[HEADER_BYTES + ciphertext.length];
            System.arraycopy(header, 0, envelope, 0, HEADER_BYTES);
            System.arraycopy(ciphertext, 0, envelope, HEADER_BYTES, ciphertext.length);
            return envelope;
        } finally {
            Arrays.fill(pwCopy, '\0');
            if (keyBytes != null) Arrays.fill(keyBytes, (byte) 0);
        }
    }

    /** Verifies AAD + GCM tag and decrypts a {@code .kxbackup} authenticated envelope back to plaintext. */
    public static byte[] decryptPayload(byte[] envelope, char[] passphrase) throws GeneralSecurityException, IOException {
        if (envelope == null || envelope.length < HEADER_BYTES + 16 || envelope.length > MAX_ENVELOPE_BYTES) {
            throw new GeneralSecurityException("Invalid .kxbackup container size");
        }
        if (passphrase == null || passphrase.length == 0) {
            throw new GeneralSecurityException("Passphrase required");
        }
        for (int i = 0; i < 4; i++) {
            if (envelope[i] != MAGIC[i]) {
                throw new GeneralSecurityException("Invalid .kxbackup magic header");
            }
        }
        if (envelope[4] != VERSION) {
            throw new GeneralSecurityException("Unsupported .kxbackup version: " + envelope[4]);
        }
        char[] pwCopy = Arrays.copyOf(passphrase, passphrase.length);
        byte[] keyBytes = null;
        try {
            byte[] header = Arrays.copyOfRange(envelope, 0, HEADER_BYTES);
            byte[] salt = Arrays.copyOfRange(envelope, 5, 5 + SALT_BYTES);
            byte[] iv = Arrays.copyOfRange(envelope, 5 + SALT_BYTES, HEADER_BYTES);

            keyBytes = deriveKey(pwCopy, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            cipher.updateAAD(header);
            byte[] compressed = cipher.doFinal(envelope, HEADER_BYTES, envelope.length - HEADER_BYTES);
            return gunzip(compressed, MAX_ENVELOPE_BYTES);
        } finally {
            Arrays.fill(pwCopy, '\0');
            if (keyBytes != null) Arrays.fill(keyBytes, (byte) 0);
        }
    }

    /** Strict filename validator preventing path traversal during vault file export/import. */
    public static boolean isSafeVaultFileName(String name) {
        if (name == null || name.isEmpty() || name.length() > 140) return false;
        if (name.contains("/") || name.contains("\\") || name.contains("..")) return false;
        boolean prefixOk = false;
        for (String p : VAULT_FILE_PREFIXES) {
            if (name.startsWith(p)) {
                prefixOk = true;
                break;
            }
        }
        if (!prefixOk) return false;
        return name.endsWith(".json") || name.endsWith(".kxv");
    }

    /** Strict private-pref key allowlist (explicitly excludes biometric PIN hashes & secrets). */
    public static boolean isPortablePrivatePrefKey(String key) {
        if (key == null || key.isEmpty()) return false;
        for (String prefix : PRIVATE_PREF_PREFIXES) {
            if (key.startsWith(prefix)) return true;
        }
        return false;
    }

    private static byte[] deriveKey(char[] passphrase, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, KEY_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] gzip(byte[] raw) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(baos)) {
            gz.write(raw);
        }
        return baos.toByteArray();
    }

    private static byte[] gunzip(byte[] compressed, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = gz.read(buf)) >= 0) {
                if (out.size() + n > maxBytes) {
                    throw new IOException("Decompressed backup exceeds safety limit");
                }
                out.write(buf, 0, n);
            }
        }
        return out.toByteArray();
    }

    // ==================== Bundle serialization & restoration ====================

    static byte[] buildVaultBundleJson(Context context) throws IOException {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("bundleFormat", "kazexor-full-vault");
        root.put("bundleVersion", 1);
        root.put("createdAt", System.currentTimeMillis());

        SharedPreferences prefs = ZaxorPrefs.of(context);
        Map<String, ?> allPrefs = prefs.getAll();
        root.put("settingsJson", SettingsBackup.exportToJson(allPrefs, ZaxorBuildInfo.version()));

        Map<String, Object> privatePrefs = new LinkedHashMap<>();
        if (allPrefs != null) {
            for (Map.Entry<String, ?> e : allPrefs.entrySet()) {
                String k = e.getKey();
                Object v = e.getValue();
                if (!isPortablePrivatePrefKey(k) || v == null) continue;
                if (v instanceof String) {
                    Map<String, Object> w = new LinkedHashMap<>();
                    w.put("t", "s");
                    w.put("v", v);
                    privatePrefs.put(k, w);
                } else if (v instanceof Set) {
                    List<Object> arr = new ArrayList<>();
                    for (Object item : (Set<?>) v) {
                        if (item instanceof String) arr.add(item);
                    }
                    Map<String, Object> w = new LinkedHashMap<>();
                    w.put("t", "ss");
                    w.put("v", arr);
                    privatePrefs.put(k, w);
                }
            }
        }
        root.put("privatePrefs", privatePrefs);

        Map<String, Object> filesObj = new LinkedHashMap<>();
        File filesDir = context.getFilesDir();
        if (filesDir == null || !filesDir.isDirectory()) throw new IOException("Vault directory unavailable");
        File[] list = filesDir.listFiles();
        if (list == null) throw new IOException("Cannot list vault files");
        int totalBytes = 0;
        for (File f : list) {
            if (!isSafeVaultFileName(f.getName())) continue;
            if (!f.isFile() || Files.isSymbolicLink(f.toPath())) throw new IOException("Invalid vault file");
            long len = f.length();
            if (len > MAX_SINGLE_VAULT_FILE_BYTES || totalBytes + len > MAX_VAULT_FILES_TOTAL_BYTES) {
                throw new IOException("Vault size limit exceeded");
            }
            byte[] raw = readFileBytes(f);
            if (raw == null || raw.length != len) throw new IOException("Cannot read a stable vault file");
            filesObj.put(f.getName(), Base64.getEncoder().encodeToString(raw));
            totalBytes += raw.length;
        }
        root.put("files", filesObj);
        return SimpleJson.stringify(root, false).getBytes(StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    static synchronized int applyVaultBundleJson(Context context, byte[] plaintext) throws Exception {
        String raw = new String(plaintext, StandardCharsets.UTF_8);
        Map<String, Object> root = SimpleJson.parseObject(raw);
        if (!"kazexor-full-vault".equals(root.get("bundleFormat"))) {
            throw new IllegalArgumentException("Unrecognized vault bundle format");
        }
        SharedPreferences prefs = ZaxorPrefs.of(context);
        SharedPreferences.Editor editor = prefs.edit();
        int restoredItems = 0;
        Object settingsJsonObj = root.get("settingsJson");
        if (settingsJsonObj instanceof String) {
            SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson((String) settingsJsonObj);
            if (!parsed.isOk()) throw new IOException("Invalid backup settings");
            if (!parsed.entries.isEmpty()) {
                restoredItems += SettingsBackup.stageParsed(editor, parsed);
            }
        }
        Object privObj = root.get("privatePrefs");
        if (privObj instanceof Map) {
            for (Map.Entry<String, Object> e : ((Map<String, Object>) privObj).entrySet()) {
                String k = e.getKey();
                if (!isPortablePrivatePrefKey(k) || !(e.getValue() instanceof Map)) continue;
                Map<String, Object> w = (Map<String, Object>) e.getValue();
                Object t = w.get("t");
                Object v = w.get("v");
                if ("s".equals(t) && v instanceof String) {
                    editor.putString(k, (String) v);
                    restoredItems++;
                } else if ("ss".equals(t) && v instanceof List) {
                    Set<String> set = new HashSet<>();
                    for (Object elem : (List<?>) v) {
                        if (elem instanceof String) set.add((String) elem);
                    }
                    editor.putStringSet(k, set);
                    restoredItems++;
                }
            }
        }
        File dir = context.getFilesDir();
        Map<File, File> staged = new LinkedHashMap<>();
        Map<File, File> originals = new LinkedHashMap<>();
        List<File> published = new ArrayList<>();
        List<File> cleanup = new ArrayList<>();
        int total = 0;
        try {
            Object files = root.get("files");
            if (files != null && !(files instanceof Map)) throw new IOException("Invalid vault files");
            if (files instanceof Map) {
                for (Map.Entry<String, Object> entry : ((Map<String, Object>) files).entrySet()) {
                    String name = entry.getKey();
                    if (!isSafeVaultFileName(name) || !(entry.getValue() instanceof String)) {
                        throw new IOException("Invalid vault entry");
                    }
                    if (dir == null) throw new IOException("Vault directory unavailable");
                    File target = new File(dir, name);
                    if (Files.isSymbolicLink(target.toPath()) || (target.exists() && !target.isFile())) {
                        throw new IOException("Invalid vault destination");
                    }
                    byte[] data = Base64.getDecoder().decode((String) entry.getValue());
                    total += data.length;
                    if (data.length > MAX_SINGLE_VAULT_FILE_BYTES || total > MAX_VAULT_FILES_TOTAL_BYTES) {
                        throw new IOException("Vault size limit exceeded");
                    }
                    File tmp = File.createTempFile("kx-import-", ".tmp", dir);
                    cleanup.add(tmp);
                    try (FileOutputStream out = new FileOutputStream(tmp)) {
                        out.write(data);
                        out.getFD().sync();
                    }
                    staged.put(target, tmp);
                    if (target.exists()) {
                        File original = File.createTempFile("kx-original-", ".tmp", dir);
                        cleanup.add(original);
                        Files.copy(target.toPath(), original.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        originals.put(target, original);
                    }
                }
            }
            for (Map.Entry<File, File> entry : staged.entrySet()) {
                replaceAtomically(entry.getValue(), entry.getKey());
                published.add(entry.getKey());
            }
            if (restoredItems > 0 && !editor.commit()) throw new IOException("Preference commit failed");
            return restoredItems + published.size();
        } catch (Exception failure) {
            for (File target : published) {
                File original = originals.get(target);
                try {
                    if (original == null) Files.deleteIfExists(target.toPath());
                    else replaceAtomically(original, target);
                } catch (IOException rollbackFailure) {
                    cleanup.remove(original);
                    failure.addSuppressed(rollbackFailure);
                }
            }
            throw failure;
        } finally {
            for (File tmp : cleanup) {
                try { Files.deleteIfExists(tmp.toPath()); } catch (IOException ignored) { }
            }
            invalidateRestoredVaultCaches();
            app.zaxor.extension.zalo.extras.ZaloRemoteConfig.invalidateCache();
        }
    }

    private static void replaceAtomically(File source, File target) throws IOException {
        Files.move(source.toPath(), target.toPath(),
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void invalidateRestoredVaultCaches() {
        try { app.zaxor.extension.zalo.call.CallRecordingIndex.invalidateCache(); } catch (Throwable ignored) { }
        try { app.zaxor.extension.zalo.call.SmartCallShield.invalidateCache(); } catch (Throwable ignored) { }
        try { app.zaxor.extension.zalo.chat.ZaloRecalledVaultStore.invalidateCache(); } catch (Throwable ignored) { }
        try { app.zaxor.extension.zalo.messages.ZaloWorkQuietSchedule.invalidateCache(); } catch (Throwable ignored) { }
        try { app.zaxor.extension.zalo.messages.ChatTags.invalidateCache(); } catch (Throwable ignored) { }
        try { app.zaxor.extension.zalo.messages.CleanChatList.invalidateCache(); } catch (Throwable ignored) { }
        try { app.zaxor.extension.zalo.messages.NotificationRules.invalidateCache(); } catch (Throwable ignored) { }
    }

    private static byte[] readFileBytes(File f) {
        try (FileInputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) f.length());
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
            return out.toByteArray();
        } catch (IOException ignored) {
            return null;
        }
    }

    // ==================== Interactive UI & SAF Export/Import ====================

    /** Opens the Encrypted Full Vault Backup dialog from X0R Settings. */
    public static void showBackupManager(Context context, boolean darkMode, boolean vi, Runnable onRestored) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        int theme = darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] choices = vi
            ? new String[] {
                "🔐 Xuất sao lưu toàn bộ (.kxbackup — AES-256-GCM)",
                "🔓 Khôi phục từ tệp .kxbackup đã mã hóa"
            }
            : new String[] {
                "🔐 Export full encrypted vault (.kxbackup — AES-256-GCM)",
                "🔓 Restore from encrypted .kxbackup file"
            };
        new AlertDialog.Builder(activity, theme)
            .setTitle(vi ? "Sao lưu toàn bộ Aurora (mã hóa)" : "Encrypted Full Aurora Vault Backup")
            .setItems(choices, (dlg, which) -> {
                if (which == 0) {
                    promptExportPassphrase(activity, darkMode, vi);
                } else {
                    startImportPicker(activity, darkMode, vi, onRestored);
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static void promptExportPassphrase(Activity activity, boolean darkMode, boolean vi) {
        int theme = darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(activity, 18);
        body.setPadding(pad, ZaloUi.px(activity, 10), pad, ZaloUi.px(activity, 6));

        EditText p1 = new EditText(activity);
        p1.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        p1.setHint(vi ? "Nhập mật khẩu mã hóa (>= 6 ký tự)" : "Enter encryption passphrase (>= 6 chars)");
        body.addView(p1);

        EditText p2 = new EditText(activity);
        p2.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        p2.setHint(vi ? "Nhập lại mật khẩu để xác nhận" : "Confirm passphrase");
        body.addView(p2);

        new AlertDialog.Builder(activity, theme)
            .setTitle(vi ? "Đặt mật khẩu tệp .kxbackup" : "Set .kxbackup passphrase")
            .setMessage(vi
                ? "Tệp được mã hóa cục bộ bằng AES-256-GCM + PBKDF2 (120.000 vòng). Mật khẩu KHÔNG lưu trên máy — hãy ghi nhớ cẩn thận!"
                : "Encrypted locally with AES-256-GCM + PBKDF2 (120k iterations). Your passphrase is never stored — keep it safe!")
            .setView(body)
            .setPositiveButton(vi ? "Mã hóa & Lưu" : "Encrypt & Save", (dlg, which) -> {
                String s1 = p1.getText() == null ? "" : p1.getText().toString();
                String s2 = p2.getText() == null ? "" : p2.getText().toString();
                if (s1.length() < MIN_PASSPHRASE_LEN) {
                    Toast.makeText(activity,
                        vi ? "Mật khẩu phải từ 6 ký tự trở lên" : "Passphrase must be at least 6 characters",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                if (!s1.equals(s2)) {
                    Toast.makeText(activity,
                        vi ? "Mật khẩu xác nhận không khớp" : "Passphrases do not match",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                final char[] pw = s1.toCharArray();
                final Context appCtx = activity.getApplicationContext();
                Toast.makeText(appCtx, vi ? "Đang mã hóa kho Aurora..." : "Encrypting Aurora vault...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    try {
                        byte[] bundle = buildVaultBundleJson(appCtx);
                        byte[] envelope = encryptPayload(bundle, pw);
                        String path = writeBackupToDownloads(appCtx, envelope);
                        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(appCtx,
                            vi ? "Đã lưu bản sao lưu mã hóa: " + path : "Saved encrypted backup: " + path,
                            Toast.LENGTH_LONG).show());
                    } catch (Throwable failure) {
                        ZaxorLog.w(Patch.CORE, TAG, "encrypted export failed", failure);
                        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(appCtx,
                            vi ? "Xuất sao lưu mã hóa thất bại" : "Encrypted export failed",
                            Toast.LENGTH_LONG).show());
                    } finally {
                        Arrays.fill(pw, '\0');
                    }
                }, "zaxor-vault-export").start();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }

    private static String writeBackupToDownloads(Context context, byte[] envelope) throws IOException {
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        String filename = "zaxor-vault-" + stamp + ".kxbackup";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
            ContentResolver resolver = context.getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("MediaStore insert returned null");
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) throw new IOException("openOutputStream returned null");
                out.write(envelope);
            }
            return "Download/" + FOLDER + "/" + filename;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), FOLDER);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cannot create Download/" + FOLDER);
        File target = new File(dir, filename);
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(envelope);
        }
        return "Download/" + FOLDER + "/" + filename;
    }

    @SuppressWarnings("deprecation")
    private static void startImportPicker(Activity activity, boolean darkMode, boolean vi, Runnable onRestored) {
        EncryptedFullBackup frag = new EncryptedFullBackup();
        Bundle args = new Bundle();
        args.putBoolean(ARG_DARK, darkMode);
        args.putBoolean(ARG_VI, vi);
        frag.setArguments(args);
        frag.onRestored = onRestored;
        activity.getFragmentManager().beginTransaction().add(frag, TAG).commitAllowingStateLoss();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        darkMode = args != null && args.getBoolean(ARG_DARK, false);
        vi = args != null && args.getBoolean(ARG_VI, true);
        if (savedInstanceState != null) {
            finishSelf();
            return;
        }
        try {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("*/*");
            startActivityForResult(pick, PICK_ENCRYPTED_BACKUP);
        } catch (ActivityNotFoundException err) {
            Activity a = getActivity();
            if (a != null) {
                Toast.makeText(a, vi ? "Không tìm thấy trình chọn tệp" : "No file picker available",
                    Toast.LENGTH_SHORT).show();
            }
            finishSelf();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Activity activity = getActivity();
        if (requestCode != PICK_ENCRYPTED_BACKUP || resultCode != Activity.RESULT_OK
                || data == null || data.getData() == null || activity == null) {
            finishSelf();
            return;
        }
        final Uri uri = data.getData();
        promptImportPassphrase(activity, uri);
    }

    private void promptImportPassphrase(Activity activity, Uri uri) {
        int theme = darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        EditText pwInput = new EditText(activity);
        pwInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        pwInput.setHint(vi ? "Nhập mật khẩu giải mã .kxbackup" : "Enter .kxbackup decryption passphrase");

        new AlertDialog.Builder(activity, theme)
            .setTitle(vi ? "Giải mã tệp .kxbackup" : "Decrypt .kxbackup")
            .setView(pwInput)
            .setPositiveButton(vi ? "Giải mã & Khôi phục" : "Decrypt & Restore", (dlg, which) -> {
                String rawPw = pwInput.getText() == null ? "" : pwInput.getText().toString();
                final char[] pw = rawPw.toCharArray();
                final Context appCtx = activity.getApplicationContext();
                final Runnable cb = onRestored;
                new Thread(() -> {
                    try {
                        byte[] envelope = readUriBytes(appCtx, uri);
                        byte[] plain = decryptPayload(envelope, pw);
                        int count = applyVaultBundleJson(appCtx, plain);
                        new Handler(Looper.getMainLooper()).post(() -> {
                            Toast.makeText(appCtx,
                                vi ? "Đã khôi phục thành công " + count + " mục Aurora!"
                                    : "Restored " + count + " Aurora items successfully!",
                                Toast.LENGTH_LONG).show();
                            if (cb != null) cb.run();
                        });
                    } catch (GeneralSecurityException badAuth) {
                        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(appCtx,
                            vi ? "Sai mật khẩu hoặc tệp .kxbackup đã bị hỏng"
                                : "Wrong passphrase or corrupted .kxbackup file",
                            Toast.LENGTH_LONG).show());
                    } catch (Throwable failure) {
                        ZaxorLog.w(Patch.CORE, TAG, "encrypted import failed", failure);
                        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(appCtx,
                            vi ? "Khôi phục .kxbackup thất bại" : "Encrypted restore failed",
                            Toast.LENGTH_LONG).show());
                    } finally {
                        Arrays.fill(pw, '\0');
                    }
                }, "zaxor-vault-import").start();
                finishSelf();
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", (dlg, which) -> finishSelf())
            .setOnCancelListener(dlg -> finishSelf())
            .show();
    }

    private static byte[] readUriBytes(Context context, Uri uri) throws IOException {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Cannot open backup URI");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) {
                if (out.size() + n > MAX_ENVELOPE_BYTES) {
                    throw new IOException("Backup file exceeds 16 MB limit");
                }
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    @SuppressWarnings("deprecation")
    private void finishSelf() {
        try {
            Activity a = getActivity();
            if (a != null && !a.isDestroyed()) {
                a.getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (RuntimeException ignored) { }
    }
}
