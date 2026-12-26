package app.patchlab.obsidian;

import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Verified backup & standard JCA cryptography engine:
 * - AES-256-GCM + PBKDF2WithHmacSHA256 (310,000 iterations) — no custom crypto.
 * - Incremental/full ZIP backups with SHA-256 manifest, integrity verification, and selective restore.
 */
public final class PatchLabBackupCrypto {
    private static final byte[] MAGIC = new byte[]{'P', 'L', 'E', 'N', 'C', '1'};
    private static final int PBKDF2_ITERS = 310000;
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12;

    private PatchLabBackupCrypto() {}

    public static String sha256Hex(byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public static String sha256File(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = fis.read(buf)) > 0) md.update(buf, 0, n);
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static SecretKeySpec deriveKey(String passphrase, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(passphrase.toCharArray(), salt, PBKDF2_ITERS, 256);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = skf.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static byte[] encryptBytes(byte[] plain, String passphrase) throws Exception {
        if (passphrase == null || passphrase.length() < 8) {
            throw new IllegalArgumentException("Passphrase must be at least 8 characters");
        }
        SecureRandom rng = new SecureRandom();
        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[IV_LEN];
        rng.nextBytes(salt);
        rng.nextBytes(iv);
        SecretKeySpec key = deriveKey(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD(MAGIC);
        byte[] ct = cipher.doFinal(plain);
        ByteArrayOutputStream out = new ByteArrayOutputStream(MAGIC.length + SALT_LEN + IV_LEN + ct.length);
        out.write(MAGIC);
        out.write(salt);
        out.write(iv);
        out.write(ct);
        return out.toByteArray();
    }

    public static byte[] decryptBytes(byte[] blob, String passphrase) throws Exception {
        int headerLen = MAGIC.length + SALT_LEN + IV_LEN;
        if (blob == null || blob.length <= headerLen) {
            throw new IllegalArgumentException("Invalid encrypted payload");
        }
        for (int i = 0; i < MAGIC.length; i++) {
            if (blob[i] != MAGIC[i]) throw new IllegalArgumentException("Bad PLENC1 header");
        }
        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[IV_LEN];
        System.arraycopy(blob, MAGIC.length, salt, 0, SALT_LEN);
        System.arraycopy(blob, MAGIC.length + SALT_LEN, iv, 0, IV_LEN);
        byte[] ct = new byte[blob.length - headerLen];
        System.arraycopy(blob, headerLen, ct, 0, ct.length);

        SecretKeySpec key = deriveKey(passphrase, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD(MAGIC);
        return cipher.doFinal(ct);
    }

    public static String encryptTextBase64(String plainText, String passphrase) throws Exception {
        byte[] enc = encryptBytes(plainText.getBytes(StandardCharsets.UTF_8), passphrase);
        return Base64.encodeToString(enc, Base64.NO_WRAP);
    }

    public static String decryptTextBase64(String b64, String passphrase) throws Exception {
        byte[] dec = decryptBytes(Base64.decode(b64, Base64.DEFAULT), passphrase);
        return new String(dec, StandardCharsets.UTF_8);
    }

    public static JSONObject createVaultBackup(File vaultRoot, File outFile, String passphrase, long sinceMs) throws Exception {
        if (vaultRoot == null || !vaultRoot.isDirectory()) {
            throw new IllegalArgumentException("Vault directory does not exist");
        }
        File parent = outFile.getParentFile();
        if (parent != null) parent.mkdirs();

        ByteArrayOutputStream zipBuf = new ByteArrayOutputStream();
        JSONArray manifestEntries = new JSONArray();
        int count = 0;
        long totalBytes = 0;
        File rootCanon = vaultRoot.getCanonicalFile();
        try (ZipOutputStream zos = new ZipOutputStream(zipBuf)) {
            count = zipRecursive(rootCanon, rootCanon, "", zos, manifestEntries, sinceMs);
            for (int i = 0; i < manifestEntries.length(); i++) {
                totalBytes += manifestEntries.getJSONObject(i).optLong("size", 0);
            }
            JSONObject manifest = new JSONObject();
            manifest.put("format", "patchlab-obsidian-backup-v1");
            manifest.put("createdAt", System.currentTimeMillis());
            manifest.put("incrementalSince", sinceMs);
            manifest.put("fileCount", count);
            manifest.put("totalUncompressedBytes", totalBytes);
            manifest.put("files", manifestEntries);
            zos.putNextEntry(new ZipEntry("_patchlab_manifest.json"));
            zos.write(manifest.toString(2).getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        byte[] finalBytes = zipBuf.toByteArray();
        boolean encrypted = passphrase != null && !passphrase.isEmpty();
        if (encrypted) {
            finalBytes = encryptBytes(finalBytes, passphrase);
        }
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(finalBytes);
        }
        JSONObject res = new JSONObject();
        res.put("path", outFile.getAbsolutePath());
        res.put("encrypted", encrypted);
        res.put("fileCount", count);
        res.put("archiveBytes", finalBytes.length);
        res.put("sha256", sha256Hex(finalBytes));
        return res;
    }

    private static int zipRecursive(File rootCanon, File dir, String relPrefix, ZipOutputStream zos, JSONArray manifest, long sinceMs) throws Exception {
        int count = 0;
        File[] children = dir.listFiles();
        if (children == null) return 0;
        String rootPrefix = rootCanon.getPath();
        if (!rootPrefix.endsWith(File.separator)) rootPrefix += File.separator;
        for (File f : children) {
            String name = f.getName();
            if (name.equals(".patchlab-backups") || name.equals(".trash") || name.equals(".git")) continue;
            if (relPrefix.equals(".obsidian") && name.equals("cache")) continue;
            String rel = relPrefix.isEmpty() ? name : (relPrefix + "/" + name);
            if (!PatchLabSecurity.isSafeRelativePath(rel)) continue;
            if (f.isDirectory()) {
                // Guard against symlink cycles escaping vault root
                String canonDir = f.getCanonicalPath();
                if (!canonDir.startsWith(rootPrefix)) continue;
                count += zipRecursive(rootCanon, f, rel, zos, manifest, sinceMs);
            } else if (f.isFile()) {
                if (sinceMs > 0 && f.lastModified() < sinceMs) continue;
                byte[] data = readFileBytes(f);
                zos.putNextEntry(new ZipEntry(rel));
                zos.write(data);
                zos.closeEntry();
                JSONObject item = new JSONObject();
                item.put("path", rel);
                item.put("size", data.length);
                item.put("mtime", f.lastModified());
                item.put("sha256", sha256Hex(data));
                manifest.put(item);
                count++;
            }
        }
        return count;
    }

    public static JSONObject verifyAndRestoreBackup(File backupFile, File vaultRoot, String passphrase,
                                                    Set<String> onlyPaths, boolean dryRunVerifyOnly) throws Exception {
        byte[] raw = readFileBytes(backupFile);
        boolean encrypted = raw.length > MAGIC.length && raw[0] == 'P' && raw[1] == 'L' && raw[2] == 'E' && raw[3] == 'N' && raw[4] == 'C' && raw[5] == '1';
        byte[] zipBytes = encrypted ? decryptBytes(raw, passphrase) : raw;

        JSONObject manifest = null;
        java.util.HashMap<String, byte[]> files = new java.util.HashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = zis.read(buf)) > 0) bos.write(buf, 0, n);
                byte[] data = bos.toByteArray();
                if ("_patchlab_manifest.json".equals(e.getName())) {
                    manifest = new JSONObject(new String(data, StandardCharsets.UTF_8));
                } else {
                    files.put(e.getName(), data);
                }
            }
        }

        int verified = 0;
        int mismatches = 0;
        if (manifest != null) {
            JSONArray arr = manifest.optJSONArray("files");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.getJSONObject(i);
                    String p = item.getString("path");
                    String expected = item.getString("sha256");
                    byte[] data = files.get(p);
                    if (data != null && expected.equals(sha256Hex(data))) {
                        verified++;
                    } else {
                        mismatches++;
                    }
                }
            }
        }
        if (mismatches > 0) {
            throw new SecurityException("Backup integrity check failed: " + mismatches + " corrupted file(s)");
        }

        int restored = 0;
        if (!dryRunVerifyOnly && vaultRoot != null) {
            for (java.util.Map.Entry<String, byte[]> entry : files.entrySet()) {
                String rel = entry.getKey();
                if (onlyPaths != null && !onlyPaths.isEmpty() && !onlyPaths.contains(rel)) continue;
                File target = PatchLabSecurity.resolveWithinRoot(vaultRoot, rel);
                File parent = target.getParentFile();
                if (parent != null) parent.mkdirs();
                try (FileOutputStream fos = new FileOutputStream(target)) {
                    fos.write(entry.getValue());
                }
                restored++;
            }
        }

        JSONObject out = new JSONObject();
        out.put("verifiedFiles", verified);
        out.put("mismatches", mismatches);
        out.put("encrypted", encrypted);
        out.put("restoredFiles", restored);
        out.put("dryRun", dryRunVerifyOnly);
        return out;
    }

    private static byte[] readFileBytes(File f) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.min(f.length(), 1024 * 1024));
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = fis.read(buf)) > 0) bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }
}
