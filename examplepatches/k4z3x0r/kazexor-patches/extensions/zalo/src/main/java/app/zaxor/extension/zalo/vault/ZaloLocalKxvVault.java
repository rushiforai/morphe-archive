/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Offline AES-256-GCM Local Vault (`.kxv` KXV2 format) with Decoy PIN.
 *
 * <p>Replaces external third-party S3 attachment vaulting with a 100% local, zero-server
 * authenticated-encryption vault inside Zalo's app-private storage: PBKDF2-HMAC-SHA256
 * (100,000 iterations) + AES-256-GCM (128-bit auth tag) + isolated Decoy PIN compartment.</p>
 */
public final class ZaloLocalKxvVault {
    private static final String TAG = "ZaloLocalKxvVault";
    private static final byte[] MAGIC_KXV2 = new byte[] { 'K', 'X', 'V', '2' };
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final int PBKDF2_ITERS = 100_000;
    private static final SecureRandom RNG = new SecureRandom();

    private ZaloLocalKxvVault() { }

    public static final class VaultEntry {
        public final File file;
        public final String title;
        public final long sizeBytes;

        public VaultEntry(File file, String title, long sizeBytes) {
            this.file = file;
            this.title = title;
            this.sizeBytes = sizeBytes;
        }
    }

    /** Pure AES-256-GCM KXV2 encryption (100% JVM unit-testable, zero Android dependencies). */
    public static byte[] encryptKxv2(byte[] plaintext, char[] pin, String aadLabel) throws GeneralSecurityException {
        if (plaintext == null || pin == null || pin.length < 4) {
            throw new GeneralSecurityException("PIN must be at least 4 characters");
        }
        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[IV_LEN];
        RNG.nextBytes(salt);
        RNG.nextBytes(iv);
        byte[] keyBytes = deriveKey(pin, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            if (aadLabel != null && !aadLabel.isEmpty()) {
                cipher.updateAAD(aadLabel.getBytes(StandardCharsets.UTF_8));
            }
            byte[] ct = cipher.doFinal(plaintext);
            ByteArrayOutputStream out = new ByteArrayOutputStream(MAGIC_KXV2.length + SALT_LEN + IV_LEN + ct.length);
            out.write(MAGIC_KXV2, 0, MAGIC_KXV2.length);
            out.write(salt, 0, SALT_LEN);
            out.write(iv, 0, IV_LEN);
            out.write(ct, 0, ct.length);
            return out.toByteArray();
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }
    }

    /** Pure AES-256-GCM KXV2 decryption; throws on wrong PIN or any tampered byte. */
    public static byte[] decryptKxv2(byte[] blob, char[] pin, String aadLabel) throws GeneralSecurityException {
        if (blob == null || blob.length <= MAGIC_KXV2.length + SALT_LEN + IV_LEN + 16) {
            throw new GeneralSecurityException("Malformed KXV2 container");
        }
        for (int i = 0; i < MAGIC_KXV2.length; i++) {
            if (blob[i] != MAGIC_KXV2[i]) throw new GeneralSecurityException("Invalid KXV2 magic header");
        }
        if (pin == null || pin.length < 4) throw new GeneralSecurityException("Invalid PIN");
        byte[] salt = Arrays.copyOfRange(blob, 4, 4 + SALT_LEN);
        byte[] iv = Arrays.copyOfRange(blob, 4 + SALT_LEN, 4 + SALT_LEN + IV_LEN);
        byte[] ct = Arrays.copyOfRange(blob, 4 + SALT_LEN + IV_LEN, blob.length);
        byte[] keyBytes = deriveKey(pin, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            if (aadLabel != null && !aadLabel.isEmpty()) {
                cipher.updateAAD(aadLabel.getBytes(StandardCharsets.UTF_8));
            }
            return cipher.doFinal(ct);
        } finally {
            Arrays.fill(keyBytes, (byte) 0);
        }
    }

    private static byte[] deriveKey(char[] pin, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(pin, salt, PBKDF2_ITERS, 256);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    public static String hashPinWithSalt(char[] pin, byte[] salt) throws GeneralSecurityException {
        byte[] k = deriveKey(pin, salt);
        try {
            StringBuilder sb = new StringBuilder(64);
            for (byte b : k) sb.append(String.format(java.util.Locale.US, "%02x", b & 0xFF));
            return sb.toString();
        } finally {
            Arrays.fill(k, (byte) 0);
        }
    }

    public static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    private static File vaultDir(Context ctx, boolean decoy) {
        File dir = new File(ctx.getFilesDir(), decoy ? "zaxor_kxv_decoy" : "zaxor_kxv_primary");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static List<VaultEntry> listEntries(Context ctx, boolean decoy) {
        List<VaultEntry> out = new ArrayList<>();
        if (ctx == null) return out;
        File[] files = vaultDir(ctx, decoy).listFiles();
        if (files == null) return out;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".kxv")) {
                String title = f.getName().substring(0, f.getName().length() - 4);
                out.add(new VaultEntry(f, title, f.length()));
            }
        }
        return out;
    }

    public static int primaryEntryCount(Context ctx) {
        return listEntries(ctx, false).size();
    }

    /** Opens the Aurora X0R v5.0 Local AES-256 Vault Studio with real/decoy PIN separation. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.BIOMETRIC_APP_LOCK, activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);
        String savedHash = ZaxorPrefs.of(activity).getString(ZaxorPrefs.LOCAL_KXV_PIN_HASH, "");
        if (savedHash.isEmpty()) {
            AuroraComponents.showGlassInputModal(activity, brand,
                vi ? "Thiết lập Mã PIN Két sắt AES-256" : "Set Local AES-256 Vault PIN",
                vi ? "Mã PIN dùng để mã hóa ghi chú & dữ liệu mật cục bộ 100% ngoại tuyến (PBKDF2-100k + AES-GCM)."
                    : "PIN encrypts private notes & secrets locally offline (PBKDF2-100k + AES-256-GCM).",
                vi ? "Tối thiểu 4 số (vd: 2468)" : "At least 4 digits", "",
                android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                16, vi ? "Tạo Két" : "Create Vault", raw -> {
                    String pin = raw == null ? "" : raw.trim();
                    if (pin.length() < 4) {
                        Toast.makeText(activity, vi ? "PIN phải từ 4 ký tự trở lên" : "PIN must be >= 4 chars", Toast.LENGTH_LONG).show();
                        return;
                    }
                    try {
                        byte[] salt = new byte[SALT_LEN];
                        RNG.nextBytes(salt);
                        String saltHex = toHex(salt);
                        String hash = hashPinWithSalt(pin.toCharArray(), salt);
                        ZaxorPrefs.of(activity).edit()
                            .putString(ZaxorPrefs.LOCAL_KXV_PIN_SALT, saltHex)
                            .putString(ZaxorPrefs.LOCAL_KXV_PIN_HASH, hash)
                            .apply();
                        showUnlockedVault(activity, pin.toCharArray(), false, vi);
                    } catch (Throwable e) {
                        ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "vault init failed", e);
                    }
                });
            return;
        }
        AuroraComponents.showGlassInputModal(activity, brand,
            vi ? "Mở khóa Két sắt AES-256 (.kxv)" : "Unlock Local AES-256 Vault (.kxv)",
            vi ? "Nhập PIN chính (hoặc PIN chim mồi nếu đã thiết lập)" : "Enter Primary PIN (or Decoy PIN if configured)",
            "••••", "",
            android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD,
            16, vi ? "Mở khóa" : "Unlock", raw -> {
                String pin = raw == null ? "" : raw.trim();
                if (pin.length() < 4) return;
                try {
                    byte[] salt = fromHex(ZaxorPrefs.of(activity).getString(ZaxorPrefs.LOCAL_KXV_PIN_SALT, ""));
                    String attempt = hashPinWithSalt(pin.toCharArray(), salt);
                    if (constantTimeEquals(attempt, savedHash)) {
                        showUnlockedVault(activity, pin.toCharArray(), false, vi);
                        return;
                    }
                    String decoyHash = ZaxorPrefs.of(activity).getString(ZaxorPrefs.LOCAL_KXV_DECOY_HASH, "");
                    if (!decoyHash.isEmpty() && constantTimeEquals(attempt, decoyHash)) {
                        showUnlockedVault(activity, pin.toCharArray(), true, vi);
                        return;
                    }
                    Toast.makeText(activity, vi ? "Sai mã PIN két sắt" : "Wrong vault PIN", Toast.LENGTH_SHORT).show();
                } catch (Throwable e) {
                    ZaxorLog.swallowedOnce(Patch.BIOMETRIC_APP_LOCK, TAG, "unlock failed", e);
                }
            });
    }

    private static void showUnlockedVault(Activity activity, char[] pin, boolean decoy, boolean vi) {
        List<VaultEntry> entries = listEntries(activity, decoy);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);
        List<String> items = new ArrayList<>();
        items.add(vi ? "+ Thêm mục mật mới (Mã hóa AES-256-GCM)\nLưu số tài khoản, mật khẩu, ghi chú bí mật nội bộ"
            : "+ Add Encrypted Secret Note (AES-256-GCM)\nStore bank credentials or private notes offline");
        if (!decoy) {
            items.add(vi ? "Đặt Mã PIN Chim Mồi (Decoy PIN)\nMở ra két rỗng giả lập khi bị ép nhập mã PIN"
                : "Set Decoy PIN\nOpens an isolated empty decoy vault under coercion");
        }
        for (VaultEntry e : entries) {
            items.add(e.title + "\n" + e.sizeBytes + " B • AES-256-GCM (.kxv)");
        }
        final int offset = decoy ? 1 : 2;
        ZaloUi.showGlassSingleChoice(activity,
            vi ? "Két sắt cục bộ AES-256 (.kxv)" : "Local AES-256 Vault (.kxv)",
            vi ? (entries.size() + " mục đang mã hóa • 100% không lên mây")
                : (entries.size() + " encrypted entries • 100% offline"),
            items.toArray(new String[0]), -1, which -> {
                if (which == 0) {
                    promptAddEntry(activity, pin, decoy, vi);
                } else if (!decoy && which == 1) {
                    promptSetDecoyPin(activity, pin, vi);
                } else {
                    int idx = which - offset;
                    if (idx >= 0 && idx < entries.size()) {
                        openDecryptedEntry(activity, entries.get(idx), pin, decoy, vi);
                    }
                }
            });
    }

    private static void promptAddEntry(Activity activity, char[] pin, boolean decoy, boolean vi) {
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            vi ? "Thêm mục mật AES-256" : "Add AES-256 Secret",
            vi ? "Định dạng: Tiêu đề | Nội dung bí mật" : "Format: Title | Secret content",
            vi ? "STK Dự phòng | VCB 1012345678" : "Backup Key | ...", "",
            android.text.InputType.TYPE_CLASS_TEXT, 500,
            vi ? "Mã hóa & Lưu" : "Encrypt & Save", raw -> {
                if (raw == null || raw.trim().isEmpty()) return;
                String[] parts = raw.split("\\|", 2);
                String title = parts[0].trim().replaceAll("[^A-Za-z0-9._ -]", "_");
                if (title.isEmpty()) title = "Secret_" + System.currentTimeMillis();
                String body = parts.length > 1 ? parts[1].trim() : parts[0].trim();
                try {
                    byte[] enc = encryptKxv2(body.getBytes(StandardCharsets.UTF_8), pin, title);
                    File target = new File(vaultDir(activity, decoy), title + ".kxv");
                    try (FileOutputStream fos = new FileOutputStream(target)) {
                        fos.write(enc);
                    }
                    Toast.makeText(activity, vi ? "Đã mã hóa AES-256-GCM thành công!" : "Encrypted with AES-256-GCM!", Toast.LENGTH_SHORT).show();
                    showUnlockedVault(activity, pin, decoy, vi);
                } catch (Throwable e) {
                    Toast.makeText(activity, vi ? "Lỗi mã hóa: " + e.getMessage() : "Encryption error", Toast.LENGTH_LONG).show();
                }
            });
    }

    private static void promptSetDecoyPin(Activity activity, char[] primaryPin, boolean vi) {
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            vi ? "Đặt Mã PIN Chim Mồi (Decoy)" : "Configure Decoy PIN",
            vi ? "Phải khác mã PIN chính. Nhập mã này sẽ mở khoang trống riêng biệt."
                : "Must differ from Primary PIN. Opens an isolated decoy compartment.",
            "0000", "",
            android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD,
            16, vi ? "Lưu PIN Chim Mồi" : "Save Decoy PIN", raw -> {
                String dp = raw == null ? "" : raw.trim();
                if (dp.length() < 4 || dp.equals(new String(primaryPin))) {
                    Toast.makeText(activity, vi ? "PIN chim mồi phải >= 4 số và khác PIN chính" : "Decoy PIN must differ from primary", Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    byte[] salt = fromHex(ZaxorPrefs.of(activity).getString(ZaxorPrefs.LOCAL_KXV_PIN_SALT, ""));
                    String hash = hashPinWithSalt(dp.toCharArray(), salt);
                    ZaxorPrefs.of(activity).edit().putString(ZaxorPrefs.LOCAL_KXV_DECOY_HASH, hash).apply();
                    Toast.makeText(activity, vi ? "Đã bật Mã PIN Chim Mồi!" : "Decoy PIN enabled!", Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) { }
            });
    }

    private static void openDecryptedEntry(Activity activity, VaultEntry entry, char[] pin, boolean decoy, boolean vi) {
        try {
            byte[] blob = readAll(entry.file);
            byte[] plain = decryptKxv2(blob, pin, entry.title);
            String text = new String(plain, StandardCharsets.UTF_8);
            AuroraComponents.showGlassMessageModal(activity, ZaloUi.brandSpec(activity),
                entry.title, vi ? "Đã giải mã cục bộ (AES-256-GCM)" : "Decrypted locally (AES-256-GCM)",
                text, false,
                vi ? "Xóa vĩnh viễn" : "Shred Entry", () -> {
                    entry.file.delete();
                    Toast.makeText(activity, vi ? "Đã hủy mục mật" : "Entry shredded", Toast.LENGTH_SHORT).show();
                    showUnlockedVault(activity, pin, decoy, vi);
                },
                vi ? "Đóng" : "Close", null, null, null);
        } catch (Throwable e) {
            Toast.makeText(activity, vi ? "Không thể giải mã (tệp lỗi hoặc sai khóa)" : "Decryption failed", Toast.LENGTH_LONG).show();
        }
    }

    private static byte[] readAll(File f) throws java.io.IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.min(f.length(), 1024 * 1024));
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    private static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) sb.append(String.format(java.util.Locale.US, "%02x", b & 0xFF));
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        if (hex == null || hex.length() < 2) return new byte[SALT_LEN];
        int len = hex.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
