/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketZaxorArchive.java
// Java / Android API 26+ / AES-256-GCM + PBKDF2WithHmacSHA256 All-in-One .zaxor Archive Backup (Settings + LUT + Font)

package app.zaxor.extension.locket;

import android.content.Context;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypted binary {@code .zaxor} All-in-One backup container using standard JCA
 * {@code PBKDF2WithHmacSHA256} (310,000 iterations, 16-byte random salt) + {@code AES/GCM/NoPadding}
 * (256-bit key, 12-byte random IV, 128-bit auth tag with full 32-byte header bound as GCM AAD).
 *
 * <p>Bundles {@link LocketBackupManager} JSON settings plus custom imported {@code .cube} LUT files
 * and custom {@code .ttf/.otf} font files into a single portable archive, enforcing strict allowlisted
 * zip extraction, per-entry and cumulative decompression caps (zip-bomb protection), and atomic
 * validated asset restoration.
 */
@SuppressWarnings("unused")
public final class LocketZaxorArchive {

    static final byte[] MAGIC = new byte[]{'Z', 'X', 'R', '1'};
    static final int MIN_PASSPHRASE_LENGTH = 8;
    private static final int SALT_BYTES = 16;
    private static final int IV_BYTES = 12;
    private static final int HEADER_BYTES = MAGIC.length + SALT_BYTES + IV_BYTES;
    private static final int GCM_TAG_BITS = 128;
    private static final int PBKDF2_ITERATIONS = 310_000;
    private static final int MAX_ARCHIVE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_JSON_BYTES = 2 * 1024 * 1024;
    private static final int MAX_LUT_BYTES = 2 * 1024 * 1024;
    private static final int MAX_FONT_BYTES = 8 * 1024 * 1024;
    private static final int MAX_TOTAL_UNCOMPRESSED_BYTES = 12 * 1024 * 1024;

    private static final String ENTRY_BACKUP_JSON = "backup.json";
    private static final String ENTRY_CUSTOM_LUT = "assets/custom.cube";
    private static final String ENTRY_CUSTOM_FONT = "assets/custom.font";

    /** Decrypted, validated, unapplied archive ready for user confirmation + biometric auth. */
    public static final class DecryptedArchive {
        public final LocketBackupManager.ImportPlan plan;
        public final byte[] customLut;
        public final byte[] customFont;

        DecryptedArchive(LocketBackupManager.ImportPlan plan, byte[] customLut, byte[] customFont) {
            this.plan = plan;
            this.customLut = customLut;
            this.customFont = customFont;
        }

        public boolean hasCustomLut() {
            return customLut != null && customLut.length > 32;
        }

        public boolean hasCustomFont() {
            return customFont != null && customFont.length >= 256;
        }
    }

    public static final class RestoreResult {
        public final LocketBackupManager.ImportPlan plan;
        public final boolean restoredCustomLut;
        public final boolean restoredCustomFont;

        RestoreResult(LocketBackupManager.ImportPlan plan, boolean restoredCustomLut, boolean restoredCustomFont) {
            this.plan = plan;
            this.restoredCustomLut = restoredCustomLut;
            this.restoredCustomFont = restoredCustomFont;
        }
    }

    private LocketZaxorArchive() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP);
    }

    /** Exports an AES-256-GCM encrypted `.zaxor` byte array using a wipeable char[] passphrase. */
    public static byte[] exportEncryptedArchive(
            Context context,
            char[] passphrase,
            boolean includeAntiUnsendVault
    ) throws IOException, GeneralSecurityException {
        validatePassphrase(passphrase);
        String backupJson = LocketBackupManager.exportBackupJson(context, includeAntiUnsendVault);
        byte[] customLutBytes = readOptionalFile(new File(context.getFilesDir(), "zaxor_luts/custom.cube"), MAX_LUT_BYTES);
        byte[] customFontBytes = readOptionalFile(LocketCustomFontManager.getCustomFontFile(context), MAX_FONT_BYTES);
        byte[] plainZip = packZipEntries(backupJson, customLutBytes, customFontBytes);
        return encryptBytes(plainZip, passphrase);
    }

    /** Convenience overload accepting String passphrase (copies & wipes internal char[] buffer). */
    public static byte[] exportEncryptedArchive(
            Context context,
            String passphrase,
            boolean includeAntiUnsendVault
    ) throws IOException, GeneralSecurityException {
        if (passphrase == null) {
            throw new IOException("Passphrase must be at least " + MIN_PASSPHRASE_LENGTH + " characters");
        }
        char[] chars = passphrase.toCharArray();
        try {
            return exportEncryptedArchive(context, chars, includeAntiUnsendVault);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    /**
     * Decrypts, validates, and parses a `.zaxor` archive without mutating any app state, enabling
     * UI confirmation + biometric authorization prior to calling {@link #applyDecryptedArchive}.
     */
    public static DecryptedArchive decryptAndParseArchive(
            byte[] encryptedArchive,
            char[] passphrase
    ) throws IOException, GeneralSecurityException {
        validatePassphrase(passphrase);
        if (encryptedArchive == null || encryptedArchive.length < HEADER_BYTES + 16) {
            throw new IOException("Invalid or truncated .zaxor archive");
        }
        if (encryptedArchive.length > MAX_ARCHIVE_BYTES) {
            throw new IOException("Archive exceeds 16 MiB safety limit");
        }
        byte[] plainZip = decryptBytes(encryptedArchive, passphrase);

        String backupJson = null;
        byte[] customLut = null;
        byte[] customFont = null;
        int totalUncompressed = 0;

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(plainZip))) {
            ZipEntry entry;
            int entryCount = 0;
            while ((entry = zis.getNextEntry()) != null) {
                entryCount++;
                if (entryCount > 8) {
                    throw new IOException("Too many archive entries");
                }
                String name = entry.getName();
                if (name == null || name.contains("..") || name.startsWith("/") || name.contains("\\")) {
                    throw new IOException("Rejected unsafe archive entry path");
                }
                int entryLimit;
                if (ENTRY_BACKUP_JSON.equals(name)) {
                    if (backupJson != null) throw new IOException("Duplicate backup.json entry");
                    entryLimit = MAX_JSON_BYTES;
                } else if (ENTRY_CUSTOM_LUT.equals(name)) {
                    if (customLut != null) throw new IOException("Duplicate custom LUT entry");
                    entryLimit = MAX_LUT_BYTES;
                } else if (ENTRY_CUSTOM_FONT.equals(name)) {
                    if (customFont != null) throw new IOException("Duplicate custom font entry");
                    entryLimit = MAX_FONT_BYTES;
                } else {
                    // Reject non-allowlisted entries BEFORE decompressing any bytes (zip-bomb defense).
                    throw new IOException("Unexpected archive entry: " + name);
                }

                int remainingBudget = MAX_TOTAL_UNCOMPRESSED_BYTES - totalUncompressed;
                int effectiveCap = Math.min(entryLimit, Math.max(0, remainingBudget));
                byte[] data = readBoundedStream(zis, effectiveCap);
                totalUncompressed += data.length;

                if (ENTRY_BACKUP_JSON.equals(name)) {
                    backupJson = new String(data, StandardCharsets.UTF_8);
                } else if (ENTRY_CUSTOM_LUT.equals(name)) {
                    customLut = data;
                } else if (ENTRY_CUSTOM_FONT.equals(name)) {
                    customFont = data;
                }
                zis.closeEntry();
            }
        }

        if (backupJson == null || backupJson.trim().isEmpty()) {
            throw new IOException("Archive is missing backup.json");
        }

        LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(backupJson);
        return new DecryptedArchive(plan, customLut, customFont);
    }

    /** Atomically applies an already-confirmed {@link DecryptedArchive} to Settings, LUT, and Font stores. */
    public static RestoreResult applyDecryptedArchive(Context context, DecryptedArchive archive) {
        if (context == null || archive == null || archive.plan == null) {
            throw new IllegalArgumentException("Invalid decrypted archive");
        }
        LocketBackupManager.applyImportPlan(context, archive.plan);

        boolean lutRestored = false;
        if (archive.hasCustomLut()) {
            try {
                // Preserve whatever LUT_3D_PRESET the backup plan explicitly restored.
                String restoredPreset = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
                LocketLutEngine.importCustomCubeStream(
                        context, new ByteArrayInputStream(archive.customLut), LocketLutEngine.getCustomLutName());
                if (restoredPreset != null && !restoredPreset.isEmpty()) {
                    LocketPatchesSettings.setOptionString(context, LocketPatchOption.LUT_3D_PRESET, restoredPreset);
                }
                lutRestored = true;
            } catch (Throwable t) {
                LocketPatchesLogger.warn("ZaxorArchive", "Custom LUT restore skipped: " + t.getMessage());
            }
        }

        boolean fontRestored = false;
        if (archive.hasCustomFont()) {
            fontRestored = LocketCustomFontManager.importCustomFontBytes(context, archive.customFont);
        }

        return new RestoreResult(archive.plan, lutRestored, fontRestored);
    }

    /** Convenience one-step decrypt + validate + apply for callers/tests that already completed auth. */
    public static RestoreResult importEncryptedArchive(
            Context context,
            byte[] encryptedArchive,
            String passphrase
    ) throws IOException, GeneralSecurityException {
        if (passphrase == null) {
            throw new IOException("Passphrase must be at least " + MIN_PASSPHRASE_LENGTH + " characters");
        }
        char[] chars = passphrase.toCharArray();
        try {
            DecryptedArchive archive = decryptAndParseArchive(encryptedArchive, chars);
            return applyDecryptedArchive(context, archive);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    static byte[] packZipEntries(String backupJson, byte[] customLut, byte[] customFont) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(8192);
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            writeZipEntry(zos, ENTRY_BACKUP_JSON, backupJson.getBytes(StandardCharsets.UTF_8));
            if (customLut != null && customLut.length > 0 && customLut.length <= MAX_LUT_BYTES) {
                writeZipEntry(zos, ENTRY_CUSTOM_LUT, customLut);
            }
            if (customFont != null && customFont.length > 0 && customFont.length <= MAX_FONT_BYTES) {
                writeZipEntry(zos, ENTRY_CUSTOM_FONT, customFont);
            }
        }
        return baos.toByteArray();
    }

    static byte[] encryptBytes(byte[] plaintext, String passphrase) throws GeneralSecurityException {
        char[] chars = passphrase.toCharArray();
        try {
            return encryptBytes(plaintext, chars);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    static byte[] encryptBytes(byte[] plaintext, char[] passphrase) throws GeneralSecurityException {
        SecureRandom rng = new SecureRandom();
        byte[] salt = new byte[SALT_BYTES];
        byte[] iv = new byte[IV_BYTES];
        rng.nextBytes(salt);
        rng.nextBytes(iv);

        byte[] header = new byte[HEADER_BYTES];
        int pos = 0;
        System.arraycopy(MAGIC, 0, header, pos, MAGIC.length); pos += MAGIC.length;
        System.arraycopy(salt, 0, header, pos, SALT_BYTES); pos += SALT_BYTES;
        System.arraycopy(iv, 0, header, pos, IV_BYTES);

        SecretKeySpec key = deriveAesKey(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        cipher.updateAAD(header);
        byte[] ct = cipher.doFinal(plaintext);

        byte[] out = new byte[HEADER_BYTES + ct.length];
        System.arraycopy(header, 0, out, 0, HEADER_BYTES);
        System.arraycopy(ct, 0, out, HEADER_BYTES, ct.length);
        return out;
    }

    static byte[] decryptBytes(byte[] blob, String passphrase) throws GeneralSecurityException, IOException {
        char[] chars = passphrase.toCharArray();
        try {
            return decryptBytes(blob, chars);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    static byte[] decryptBytes(byte[] blob, char[] passphrase) throws GeneralSecurityException, IOException {
        if (blob == null || blob.length < HEADER_BYTES + 16) {
            throw new IOException("Malformed .zaxor payload");
        }
        for (int i = 0; i < MAGIC.length; i++) {
            if (blob[i] != MAGIC[i]) {
                throw new IOException("Not a valid ZXR1 .zaxor archive");
            }
        }
        int pos = MAGIC.length;
        byte[] salt = Arrays.copyOfRange(blob, pos, pos + SALT_BYTES); pos += SALT_BYTES;
        byte[] iv = Arrays.copyOfRange(blob, pos, pos + IV_BYTES); pos += IV_BYTES;

        SecretKeySpec key = deriveAesKey(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
        cipher.updateAAD(blob, 0, HEADER_BYTES);
        return cipher.doFinal(blob, pos, blob.length - pos);
    }

    private static SecretKeySpec deriveAesKey(char[] passphrase, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, 256);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = skf.generateSecret(spec).getEncoded();
            try {
                return new SecretKeySpec(keyBytes, "AES");
            } finally {
                Arrays.fill(keyBytes, (byte) 0);
            }
        } finally {
            spec.clearPassword();
        }
    }

    private static void validatePassphrase(char[] passphrase) throws IOException {
        if (passphrase == null) {
            throw new IOException("Passphrase must be at least " + MIN_PASSPHRASE_LENGTH + " characters");
        }
        int start = 0;
        int end = passphrase.length;
        while (start < end && passphrase[start] <= ' ') start++;
        while (end > start && passphrase[end - 1] <= ' ') end--;
        if ((end - start) < MIN_PASSPHRASE_LENGTH) {
            throw new IOException("Passphrase must be at least " + MIN_PASSPHRASE_LENGTH + " characters");
        }
    }

    private static void writeZipEntry(ZipOutputStream zos, String name, byte[] bytes) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(bytes);
        zos.closeEntry();
    }

    private static byte[] readOptionalFile(File file, int maxBytes) {
        if (file == null || !file.isFile() || file.length() <= 0L || file.length() > maxBytes) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return readBoundedStream(fis, maxBytes);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] readBoundedStream(java.io.InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
        byte[] buf = new byte[16384];
        int total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("Entry exceeds safety limit (" + maxBytes + " bytes)");
            }
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }
}
