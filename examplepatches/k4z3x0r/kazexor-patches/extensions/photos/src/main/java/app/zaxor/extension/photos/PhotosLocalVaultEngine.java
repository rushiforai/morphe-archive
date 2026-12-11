/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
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

import java.io.ByteArrayOutputStream;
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
 * Clean-room portable AES-256-GCM encrypted media vault ({@code .kxv} format) independent of
 * Google Locked Folder and MicroG account state.
 *
 * <p><b>KXV1 Authenticated Container Specification:</b></p>
 * <ul>
 *   <li>Bytes {@code 0..3}: ASCII magic {@code "KXV1"}</li>
 *   <li>Byte {@code 4}: format version {@code 0x01}</li>
 *   <li>Bytes {@code 5..20}: 16-byte CSPRNG salt</li>
 *   <li>Bytes {@code 21..32}: 12-byte CSPRNG GCM IV</li>
 *   <li>Bytes {@code 33..36}: 4-byte BE PBKDF2-HMAC-SHA256 iteration count (default {@code 100,000})</li>
 *   <li>Bytes {@code 37..40}: 4-byte BE UTF-8 metadata JSON length ({@code <= 4096})</li>
 *   <li>Bytes {@code 41..41+metaLen-1}: UTF-8 metadata JSON ({@code name}, {@code mime}, {@code size})</li>
 *   <li>Remaining bytes: AES-256-GCM ciphertext + 128-bit auth tag with entire header bound as AAD.</li>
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
            if (fis.read(fixed) != FIXED_HEADER_LEN) return null;
            if (fixed[0] != 'K' || fixed[1] != 'X' || fixed[2] != 'V' || fixed[3] != '1') return null;
            int metaLen = getIntBE(fixed, 37);
            if (metaLen <= 0 || metaLen > MAX_META_BYTES) return null;
            byte[] metaBuf = new byte[metaLen];
            if (fis.read(metaBuf) != metaLen) return null;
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
        List<VaultEntryInfo> entries = listLocalVaultEntries(activity);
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
                        promptPassphrase(activity, false, pass -> decryptFileToGalleryAsync(activity, entry.file, pass));
                    } else if (which == 1 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafExportKxvFile(entry.file, entry.fileName + ".kxv");
                    } else if (which == 2) {
                        boolean deleted = entry.file.delete();
                        Toast.makeText(activity,
                                deleted ? PhotosI18n.t("Deleted from Vault", "Đã xóa khỏi két")
                                        : PhotosI18n.t("Delete failed", "Xóa thất bại"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public static void encryptUriIntoLocalVault(Activity activity, Uri uri, String displayName, String mimeType) {
        promptPassphrase(activity, true, pass -> {
            final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
            Toast.makeText(activity,
                    PhotosI18n.t("Encrypting with AES-256-GCM…", "Đang mã hóa AES-256-GCM…"),
                    Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                try (InputStream in = appCtx.getContentResolver().openInputStream(uri);
                     ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                    if (in == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > MAX_VAULT_ITEM_BYTES) {
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                    PhotosI18n.t("File exceeds 32 MB Vault cap", "Tệp vượt quá giới hạn 32 MB của Két"),
                                    Toast.LENGTH_LONG).show());
                            return;
                        }
                        bos.write(buf, 0, n);
                    }
                    byte[] kxv = encryptToKxv(bos.toByteArray(), displayName, mimeType, pass);
                    File dir = getVaultDir(appCtx);
                    if (dir == null) return;
                    byte[] rand = new byte[12];
                    RNG.nextBytes(rand);
                    File outFile = new File(dir, toHex(rand) + ".kxv");
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        fos.write(kxv);
                    }
                    activity.runOnUiThread(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            Toast.makeText(activity,
                                    PhotosI18n.t("Encrypted & locked in Local Vault!",
                                            "Đã mã hóa AES-256 và cất an toàn vào Két cục bộ!"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Throwable e) {
                    PhotosLogger.warn("Vault encrypt failed", e);
                } finally {
                    Arrays.fill(pass, '\0');
                }
            }, "PhotosX0R-VaultEnc").start();
        });
    }

    public static void decryptKxvUriToGallery(Activity activity, Uri kxvUri) {
        promptPassphrase(activity, false, pass -> {
            final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
            new Thread(() -> {
                try (InputStream in = appCtx.getContentResolver().openInputStream(kxvUri);
                     ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                    if (in == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > MAX_VAULT_ITEM_BYTES + 8192) return;
                        bos.write(buf, 0, n);
                    }
                    VaultPayload p = decryptFromKxv(bos.toByteArray(), pass);
                    boolean isVideo = p.mimeType.toLowerCase(Locale.ROOT).startsWith("video/");
                    Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(
                            appCtx, p.plaintext, p.mimeType, "Unlocked_" + p.fileName, isVideo);
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            saved != null
                                    ? PhotosI18n.t("Decrypted & restored: " + p.fileName,
                                            "Đã giải mã & khôi phục: " + p.fileName)
                                    : PhotosI18n.t("Restore failed", "Khôi phục thất bại"),
                            Toast.LENGTH_LONG).show());
                } catch (Throwable e) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("Wrong passphrase or tampered .kxv file",
                                    "Sai mật khẩu hoặc tệp .kxv bị hỏng/chỉnh sửa"),
                            Toast.LENGTH_LONG).show());
                } finally {
                    Arrays.fill(pass, '\0');
                }
            }, "PhotosX0R-VaultDecUri").start();
        });
    }

    private static void decryptFileToGalleryAsync(Activity activity, File kxvFile, char[] pass) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            try (FileInputStream fis = new FileInputStream(kxvFile);
                 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
                VaultPayload p = decryptFromKxv(bos.toByteArray(), pass);
                boolean isVideo = p.mimeType.toLowerCase(Locale.ROOT).startsWith("video/");
                Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(
                        appCtx, p.plaintext, p.mimeType, "Unlocked_" + p.fileName, isVideo);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Decrypted to Gallery: " + p.fileName,
                                        "Đã giải mã ra Thư viện: " + p.fileName)
                                : PhotosI18n.t("Restore failed", "Khôi phục thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        PhotosI18n.t("Wrong Vault passphrase", "Sai mật khẩu Két sắt"),
                        Toast.LENGTH_LONG).show());
            } finally {
                Arrays.fill(pass, '\0');
            }
        }, "PhotosX0R-VaultDecFile").start();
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
