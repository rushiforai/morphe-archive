/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosLocalVaultEngine.java
// Java / Android API 26+ / Portable AES-256-GCM + PBKDF2-HMAC-SHA256 (100k) Local Encrypted Vault (.kxv)

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * portable AES-256-GCM encrypted media vault ({@code .kxv} format) independent of
 * Google Locked Folder and MicroG account state.
 *
 * <p><b>KXV1 Authenticated Container Specification:</b></p>
 * <ul>
 *   <li>Bytes {@code 0..3}: ASCII magic {@code "KXV1"}</li>
 *   <li>Byte {@code 4}: format version 1 (legacy) or 2 (streamed)</li>
 *   <li>Bytes {@code 5..20}: 16-byte CSPRNG salt</li>
 *   <li>Bytes {@code 21..32}: 12-byte CSPRNG GCM IV</li>
 *   <li>Bytes {@code 33..36}: 4-byte BE PBKDF2-HMAC-SHA256 iteration count (default {@code 100,000})</li>
 *   <li>Bytes {@code 37..40}: 4-byte BE UTF-8 metadata JSON length ({@code <= 4096})</li>
 *   <li>Bytes {@code 41..41+metaLen-1}: UTF-8 metadata JSON ({@code name}, {@code mime}, legacy {@code size})</li>
 *   <li>Version 1 has one AES-GCM payload. Version 2 stores BE32 plaintext length, ciphertext and a 16-byte tag per record. The authenticated zero-length record ends the file. Each record binds the header as AAD and XORs its zero-based index into the low 64 bits of the IV.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosLocalVaultEngine {

    public static final String VAULT_SUBDIR = "zaxor_local_vault";
    public static final String DECOY_VAULT_SUBDIR = "zaxor_local_vault_decoy";
    public static final int MAX_VAULT_ITEM_BYTES = 32 * 1024 * 1024; // 32 MiB bounded item cap
    public static final int DEFAULT_PBKDF2_ITERS = 100_000;
    private static final int MIN_PBKDF2_ITERS = 10_000;
    private static final int MAX_PBKDF2_ITERS = 1_000_000;
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;
    private static final int FIXED_HEADER_LEN = 4 + 1 + SALT_LEN + IV_LEN + 4 + 4; // 41 bytes
    private static final int MAX_META_BYTES = 4096;
    private static final int GCM_TAG_BITS = 128;

    private static final SecureRandom RNG = new SecureRandom();

    public static final class VaultPayload {
        public final String fileName;
        public final String mimeType;
        public final byte[] plaintext;

        public VaultPayload(String fileName, String mimeType, byte[] plaintext) {
            this.fileName = fileName != null ? fileName : "vault_item";
            this.mimeType = mimeType != null ? mimeType : "application/octet-stream";
            this.plaintext = plaintext;
        }
    }

    public static final class VaultEntryInfo {
        public final File file;
        public final String fileName;
        public final String mimeType;
        public final long encryptedBytes;

        public VaultEntryInfo(File file, String fileName, String mimeType, long encryptedBytes) {
            this.file = file;
            this.fileName = fileName;
            this.mimeType = mimeType;
            this.encryptedBytes = encryptedBytes;
        }
    }

    private PhotosLocalVaultEngine() {
    }

    public static byte[] encryptToKxv(byte[] plaintext, String fileName, String mimeType, char[] passphrase) throws Exception {
        return encryptToKxv(plaintext, fileName, mimeType, passphrase, DEFAULT_PBKDF2_ITERS);
    }

    public static byte[] encryptToKxv(
            byte[] plaintext,
            String fileName,
            String mimeType,
            char[] passphrase,
            int iterations
    ) throws Exception {
        if (plaintext == null || plaintext.length == 0 || plaintext.length > MAX_VAULT_ITEM_BYTES) {
            throw new IllegalArgumentException("Invalid vault payload size");
        }
        if (passphrase == null || passphrase.length < 4) {
            throw new IllegalArgumentException("Passphrase must be at least 4 characters");
        }
        int iters = Math.max(MIN_PBKDF2_ITERS, Math.min(MAX_PBKDF2_ITERS, iterations));

        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[IV_LEN];
        RNG.nextBytes(salt);
        RNG.nextBytes(iv);

        String safeName = sanitizeDisplayName(fileName);
        String safeMime = (mimeType != null && !mimeType.trim().isEmpty()) ? mimeType.trim() : "application/octet-stream";
        JSONObject meta = new JSONObject();
        meta.put("name", safeName);
        meta.put("mime", safeMime);
        meta.put("size", plaintext.length);
        byte[] metaBytes = meta.toString().getBytes(StandardCharsets.UTF_8);
        if (metaBytes.length > MAX_META_BYTES) {
            throw new IllegalArgumentException("Vault metadata too large");
        }

        byte[] header = new byte[FIXED_HEADER_LEN + metaBytes.length];
        header[0] = 'K';
        header[1] = 'X';
        header[2] = 'V';
        header[3] = '1';
        header[4] = 0x01;
        System.arraycopy(salt, 0, header, 5, SALT_LEN);
        System.arraycopy(iv, 0, header, 21, IV_LEN);
        putIntBE(header, 33, iters);
        putIntBE(header, 37, metaBytes.length);
        System.arraycopy(metaBytes, 0, header, FIXED_HEADER_LEN, metaBytes.length);

        byte[] keyBytes = deriveAes256Key(passphrase, salt, iters);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_BITS, iv));
            cipher.updateAAD(header);
            byte[] cipherText = cipher.doFinal(plaintext);

            byte[] out = new byte[header.length + cipherText.length];
            System.arraycopy(header, 0, out, 0, header.length);
            System.arraycopy(cipherText, 0, out, header.length, cipherText.length);
            PhotosHooks.recordHit("local_vault_encrypt");
            return out;
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }
    }

    /**
     * Authenticates header AAD and decrypts a {@code KXV1} container. Fails closed (throws) on
     * wrong passphrase, corrupted header, or tampered ciphertext.
     */
    public static VaultPayload decryptFromKxv(byte[] kxvBytes, char[] passphrase) throws Exception {
        if (kxvBytes == null || kxvBytes.length < FIXED_HEADER_LEN + 17) {
            throw new IllegalArgumentException("Truncated KXV container");
        }
        if (passphrase == null || passphrase.length < 4) {
            throw new IllegalArgumentException("Invalid passphrase");
        }
        if (kxvBytes[0] != 'K' || kxvBytes[1] != 'X' || kxvBytes[2] != 'V' || kxvBytes[3] != '1' || kxvBytes[4] != 0x01) {
            throw new IllegalArgumentException("Unrecognized KXV magic/version");
        }
        byte[] salt = Arrays.copyOfRange(kxvBytes, 5, 21);
        byte[] iv = Arrays.copyOfRange(kxvBytes, 21, 33);
        int iters = getIntBE(kxvBytes, 33);
        int metaLen = getIntBE(kxvBytes, 37);
        if (iters < MIN_PBKDF2_ITERS || iters > MAX_PBKDF2_ITERS || metaLen <= 0 || metaLen > MAX_META_BYTES) {
            throw new IllegalArgumentException("Invalid KXV header bounds");
        }
        int headerEnd = FIXED_HEADER_LEN + metaLen;
        if (headerEnd >= kxvBytes.length - 16) {
            throw new IllegalArgumentException("KXV ciphertext missing");
        }

        byte[] header = Arrays.copyOfRange(kxvBytes, 0, headerEnd);
        byte[] keyBytes = deriveAes256Key(passphrase, salt, iters);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_BITS, iv));
            cipher.updateAAD(header);
            byte[] plain = cipher.doFinal(kxvBytes, headerEnd, kxvBytes.length - headerEnd);

            JSONObject meta = new JSONObject(new String(kxvBytes, FIXED_HEADER_LEN, metaLen, StandardCharsets.UTF_8));
            String name = sanitizeDisplayName(meta.optString("name", "restored_media"));
            String mime = meta.optString("mime", "image/jpeg");
            PhotosHooks.recordHit("local_vault_decrypt");
            return new VaultPayload(name, mime, plain);
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }
    }

    public static VaultEntryInfo peekEntryHeader(File kxvFile) {
        if (kxvFile == null || !kxvFile.isFile()) return null;
        try (FileInputStream fis = new FileInputStream(kxvFile)) {
            byte[] fixed = new byte[FIXED_HEADER_LEN];
            DataInputStream input = new DataInputStream(fis);
            input.readFully(fixed);
            if (fixed[4] != 1 && fixed[4] != 2) return null;
            if (fixed[0] != 'K' || fixed[1] != 'X' || fixed[2] != 'V' || fixed[3] != '1') return null;
            int metaLen = getIntBE(fixed, 37);
            if (metaLen <= 0 || metaLen > MAX_META_BYTES) return null;
            byte[] metaBuf = new byte[metaLen];
            input.readFully(metaBuf);
            JSONObject meta = new JSONObject(new String(metaBuf, StandardCharsets.UTF_8));
            return new VaultEntryInfo(
                    kxvFile,
                    sanitizeDisplayName(meta.optString("name", kxvFile.getName())),
                    meta.optString("mime", "application/octet-stream"),
                    kxvFile.length()
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static File getVaultDir(Context ctx) {
        if (ctx == null) return null;
        String subdir = PhotosAppLock.isDecoySessionActive() ? DECOY_VAULT_SUBDIR : VAULT_SUBDIR;
        File dir = new File(ctx.getFilesDir(), subdir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File nomedia = new File(dir, ".nomedia");
        if (!nomedia.exists()) {
            try {
                nomedia.createNewFile();
            } catch (Throwable ignored) {
            }
        }
        return dir;
    }

    public static List<VaultEntryInfo> listLocalVaultEntries(Context ctx) {
        File dir = getVaultDir(ctx);
        if (dir == null || !dir.isDirectory()) return Collections.emptyList();
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return Collections.emptyList();
        List<VaultEntryInfo> out = new ArrayList<>();
        for (File f : files) {
            if (!f.isFile() || !f.getName().endsWith(".kxv")) continue;
            VaultEntryInfo info = peekEntryHeader(f);
            if (info != null) out.add(info);
        }
        Collections.sort(out, new Comparator<VaultEntryInfo>() {
            @Override
            public int compare(VaultEntryInfo a, VaultEntryInfo b) {
                return Long.compare(b.file.lastModified(), a.file.lastModified());
            }
        });
        return out;
    }

    public static void openVaultStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Runnable open = () -> showVaultStudioUnlocked(activity);
        if (PhotosAppLock.isLockEnabled()) {
            PhotosAppLock.confirmSensitiveChange(activity, open, null);
        } else {
            open.run();
        }
    }

    private static void showVaultStudioUnlocked(Activity activity) {
        VAULT_IO.execute(() -> {
            List<VaultEntryInfo> entries = listLocalVaultEntries(activity);
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) showVaultMenu(activity, entries);
            });
        });
    }

    private static void showVaultMenu(Activity activity, List<VaultEntryInfo> entries) {
        String[] items = {
                PhotosI18n.t("Lock Photo / Video into AES-256 Vault",
                        "Khóa ảnh / video vào két AES-256-GCM"),
                PhotosI18n.t("Browse Local Vault (" + entries.size() + " encrypted items)",
                        "Mở két sắt cục bộ (" + entries.size() + " tệp mã hóa)"),
                PhotosI18n.t("Import & Decrypt Portable .kxv Backup File",
                        "Nhập & giải mã tệp két di động (.kxv)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Encrypted Vault (AES-256-GCM)", "Két sắt di động AES-256"),
                PhotosI18n.t("Offline authenticated encryption & portable .kxv backup", "Mã hóa cục bộ không phụ thuộc tài khoản Google"),
                items, which -> {
                    if (which == 0 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickVaultMedia();
                    } else if (which == 1) {
                        showLocalVaultEntriesDialog(activity, entries);
                    } else if (which == 2 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickKxvBackup();
                    }
                });
    }

    private static void showLocalVaultEntriesDialog(Activity activity, List<VaultEntryInfo> entries) {
        if (entries.isEmpty()) {
            Toast.makeText(activity,
                    PhotosI18n.t("Local Vault is empty", "Két sắt hiện chưa có tệp nào"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            VaultEntryInfo e = entries.get(i);
            labels[i] = e.fileName + "\n" + PhotosStorageHygieneEngine.formatBytes(e.encryptedBytes);
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Encrypted Vault Items", "Các tệp trong két AES-256"),
                PhotosI18n.t(entries.size() + " encrypted files", entries.size() + " tệp đang được mã hóa"),
                labels, which -> showSingleEntryActions(activity, entries.get(which)));
    }

    private static void showSingleEntryActions(Activity activity, VaultEntryInfo entry) {
        String[] ops = {
                PhotosI18n.t("Decrypt & Restore to Gallery", "Giải mã & khôi phục ra thư viện"),
                PhotosI18n.t("Export Portable .kxv File (SAF)", "Xuất tệp két di động .kxv (SAF)"),
                PhotosI18n.t("Permanently Delete from Vault", "Xóa vĩnh viễn khỏi két")
        };
        PhotosAuroraModal.showActions(activity, entry.fileName,
                PhotosStorageHygieneEngine.formatBytes(entry.encryptedBytes) + " \u2022 AES-256-GCM",
                ops, which -> {
                    if (which == 0) {
                        promptPassphrase(activity, false, pass -> restoreAsync(activity, null, entry.file, pass));
                    } else if (which == 1 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafExportKxvFile(entry.file, entry.fileName + ".kxv");
                    } else if (which == 2) {
                        VAULT_IO.execute(() -> notifyVault(activity, entry.file.delete()
                                ? PhotosI18n.t("Deleted from Vault", "Đã xóa khỏi két")
                                : PhotosI18n.t("Delete failed", "Xóa thất bại")));
                    }
                });
    }

    // KXV1/version 2 uses independent authenticated records so even buffering GCM
    // providers hold at most one chunk. A mandatory authenticated empty record seals EOF.
    private static final int CHUNK = 256 * 1024;
    private static final java.util.concurrent.ExecutorService VAULT_IO =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    private static byte[] record(int mode, SecretKeySpec key, byte[] header, long index,
            byte[] input, int length) throws Exception {
        byte[] nonce = Arrays.copyOfRange(header, 21, 33);
        for (int i = 0; i < 8; i++) nonce[11 - i] ^= (byte) (index >>> (8 * i));
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, key, new GCMParameterSpec(GCM_TAG_BITS, nonce));
        cipher.updateAAD(header);
        return cipher.doFinal(input, 0, length);
    }

    static void encryptStream(InputStream in, OutputStream out, String name, String mime, char[] pass) throws Exception {
        if (pass == null || pass.length < 4) throw new IllegalArgumentException("Invalid passphrase");
        byte[] meta = new JSONObject().put("name", sanitizeDisplayName(name))
                .put("mime", mime == null ? "application/octet-stream" : mime).toString().getBytes(StandardCharsets.UTF_8);
        if (meta.length > MAX_META_BYTES) throw new IOException("Metadata too long");
        byte[] header = new byte[FIXED_HEADER_LEN + meta.length];
        RNG.nextBytes(header); // independent 128-bit salt and 96-bit nonce seed per file
        putIntBE(header, 0, 0x4b585631);
        header[4] = 2;
        putIntBE(header, 33, DEFAULT_PBKDF2_ITERS);
        putIntBE(header, 37, meta.length);
        System.arraycopy(meta, 0, header, FIXED_HEADER_LEN, meta.length);
        DataOutputStream dest = new DataOutputStream(out);
        dest.write(header);
        byte[] buf = new byte[CHUNK];
        byte[] raw = deriveAes256Key(pass, Arrays.copyOfRange(header, 5, 21), DEFAULT_PBKDF2_ITERS);
        try {
            SecretKeySpec key = new SecretKeySpec(raw, "AES");
            long index = 0;
            while (true) {
                int size = 0;
                while (size < CHUNK) {
                    int n = in.read(buf, size, CHUNK - size);
                    if (n < 0) break;
                    if (n == 0) throw new IOException("Stalled input");
                    size += n;
                }
                if (size == 0 && index == 0) throw new IOException("Empty media");
                dest.writeInt(size);
                dest.write(record(Cipher.ENCRYPT_MODE, key, header, index++, buf, size));
                if (size == 0) return;
            }
        } finally {
            Arrays.fill(raw, (byte) 0);
            Arrays.fill(buf, (byte) 0);
        }
    }

    // The caller owns a private staging file and may publish only after successful return.
    static VaultPayload decryptStream(InputStream source, OutputStream stage, char[] pass) throws Exception {
        if (pass == null || pass.length < 4) throw new IllegalArgumentException("Invalid passphrase");
        DataInputStream in = new DataInputStream(source);
        byte[] fixed = new byte[FIXED_HEADER_LEN];
        in.readFully(fixed);
        int iterations = getIntBE(fixed, 33), length = getIntBE(fixed, 37);
        if (getIntBE(fixed, 0) != 0x4b585631 || (fixed[4] != 1 && fixed[4] != 2)
                || iterations < MIN_PBKDF2_ITERS || iterations > MAX_PBKDF2_ITERS
                || length < 1 || length > MAX_META_BYTES) throw new IOException("Invalid KXV header");
        byte[] header = Arrays.copyOf(fixed, FIXED_HEADER_LEN + length);
        in.readFully(header, FIXED_HEADER_LEN, length);
        JSONObject meta = new JSONObject(new String(header, FIXED_HEADER_LEN, length, StandardCharsets.UTF_8));
        int legacySize = fixed[4] == 1 ? meta.getInt("size") : 0;
        if (fixed[4] == 1 && (legacySize < 1 || legacySize > MAX_VAULT_ITEM_BYTES)) throw new IOException("Invalid legacy size");
        byte[] buf = new byte[(fixed[4] == 1 ? legacySize : CHUNK) + 16];
        byte[] raw = deriveAes256Key(pass, Arrays.copyOfRange(header, 5, 21), iterations);
        try {
            SecretKeySpec key = new SecretKeySpec(raw, "AES");
            for (long index = 0; ; index++) {
                int size = fixed[4] == 1 ? legacySize : in.readInt();
                if (size < 0 || size > buf.length - 16 || (size == 0 && index == 0)) throw new IOException("Invalid record");
                in.readFully(buf, 0, size + 16);
                byte[] plain = record(Cipher.DECRYPT_MODE, key, header, index, buf, size + 16);
                try { stage.write(plain); } finally { Arrays.fill(plain, (byte) 0); }
                if (size == 0 || fixed[4] == 1) break;
            }
            if (in.read() != -1) throw new IOException("Trailing data");
            return new VaultPayload(sanitizeDisplayName(meta.getString("name")), meta.getString("mime"), null);
        } finally {
            Arrays.fill(raw, (byte) 0);
        }
    }

    private static void notifyVault(Activity host, String message) {
        host.runOnUiThread(() -> {
            if (!host.isFinishing() && !host.isDestroyed()) Toast.makeText(host, message, Toast.LENGTH_LONG).show();
        });
    }

    public static void encryptUriIntoLocalVault(Activity activity, Uri uri, String displayName, String mimeType) {
        promptPassphrase(activity, true, pass -> VAULT_IO.execute(() -> {
            File partial = null;
            try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                File dir = getVaultDir(activity);
                if (in == null || dir == null) throw new IOException("Vault unavailable");
                partial = File.createTempFile("enc", ".part", dir);
                try (FileOutputStream out = new FileOutputStream(partial)) {
                    encryptStream(in, out, displayName, mimeType, pass);
                    out.getFD().sync();
                }
                byte[] id = new byte[16];
                RNG.nextBytes(id);
                if (!partial.renameTo(new File(dir, toHex(id) + ".kxv"))) throw new IOException("Commit failed");
                PhotosHooks.recordHit("local_vault_encrypt");
                notifyVault(activity, PhotosI18n.t("Encrypted in local vault", "Đã mã hóa vào két cục bộ"));
            } catch (Exception e) {
                notifyVault(activity, PhotosI18n.t("Encryption failed", "Mã hóa thất bại"));
            } finally {
                Arrays.fill(pass, '\0');
                if (partial != null) partial.delete();
            }
        }));
    }

    public static void decryptKxvUriToGallery(Activity host, Uri uri) {
        promptPassphrase(host, false, pass -> restoreAsync(host, uri, null, pass));
    }

    private static void restoreAsync(Activity host, Uri uri, File file, char[] pass) {
        VAULT_IO.execute(() -> {
            File stage = null;
            try (InputStream in = file == null ? host.getContentResolver().openInputStream(uri) : new FileInputStream(file)) {
                if (in == null) throw new IOException("Cannot read vault");
                File stagingDir = new File(host.getNoBackupFilesDir(), "kxv-restore");
                if (!stagingDir.isDirectory() && !stagingDir.mkdir()) throw new IOException("No private staging directory");
                File[] stale = stagingDir.listFiles();
                if (stale != null) for (File item : stale) {
                    if (item.getName().endsWith(".part")) item.delete();
                }
                stage = File.createTempFile("restore", ".part", stagingDir);
                VaultPayload info;
                try (FileOutputStream out = new FileOutputStream(stage)) {
                    info = decryptStream(in, out, pass);
                }
                Uri saved = PhotosMotionPhotoEngine.saveFileToPublicMediaStore(host, stage, info.mimeType,
                        "Unlocked_" + info.fileName, info.mimeType.toLowerCase(Locale.ROOT).startsWith("video/"), 0L);
                if (saved == null) throw new IOException("MediaStore write failed");
                PhotosHooks.recordHit("local_vault_decrypt");
                notifyVault(host, PhotosI18n.t("Restored to gallery", "Đã khôi phục vào thư viện"));
            } catch (Exception e) {
                notifyVault(host, PhotosI18n.t("Restore failed. Check password, file and free space.",
                        "Không thể khôi phục. Kiểm tra mật khẩu, tệp và dung lượng trống."));
            } finally {
                Arrays.fill(pass, '\0');
                if (stage != null) stage.delete();
            }
        });
    }

    private interface PassCallback {
        void onPass(char[] passphrase);
    }

    private static void promptPassphrase(Activity activity, boolean creating, PassCallback cb) {
        PhotosAuroraModal.showInput(activity,
                creating
                        ? PhotosI18n.t("Set Encryption Passphrase", "Đặt mật khẩu mã hóa két")
                        : PhotosI18n.t("Enter Vault Passphrase", "Nhập mật khẩu giải mã"),
                PhotosI18n.t("PBKDF2 + AES-256-GCM authenticated encryption", "Bảo mật PBKDF2 + AES-256-GCM cục bộ"),
                PhotosI18n.t("Vault passphrase (min 4 chars)", "Mật khẩu két (tối thiểu 4 ký tự)"),
                "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 128,
                PhotosI18n.t("Confirm", "Xác nhận"), raw -> {
                    String s = raw != null ? raw : "";
                    if (s.length() < 4) {
                        Toast.makeText(activity,
                                PhotosI18n.t("Passphrase must be at least 4 characters",
                                        "Mật khẩu phải từ 4 ký tự trở lên"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    cb.onPass(s.toCharArray());
                });
    }

    private static byte[] deriveAes256Key(char[] passphrase, byte[] salt, int iterations) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, iterations, 256);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    private static String sanitizeDisplayName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "media_item";
        String clean = raw.trim().replace('\\', '_').replace('/', '_').replace("..", "_");
        if (clean.length() > 96) clean = clean.substring(clean.length() - 96);
        return clean;
    }

    private static void putIntBE(byte[] b, int off, int v) {
        b[off] = (byte) ((v >>> 24) & 0xFF);
        b[off + 1] = (byte) ((v >>> 16) & 0xFF);
        b[off + 2] = (byte) ((v >>> 8) & 0xFF);
        b[off + 3] = (byte) (v & 0xFF);
    }

    private static int getIntBE(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }
}
