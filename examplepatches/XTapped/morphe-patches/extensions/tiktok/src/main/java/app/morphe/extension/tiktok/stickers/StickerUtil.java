package app.morphe.extension.tiktok.stickers;

import android.system.Os;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/** Small framework-only helpers shared by the sticker pipeline. */
final class StickerUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private StickerUtil() {}

    static String randomHex(int bytes) {
        byte[] value = new byte[bytes];
        RANDOM.nextBytes(value);
        return hex(value, 0, value.length);
    }

    static String hex(byte[] bytes, int offset, int length) {
        char[] chars = new char[length * 2];
        for (int i = 0; i < length; i++) {
            int b = bytes[offset + i] & 0xff;
            chars[i * 2] = HEX[b >>> 4];
            chars[i * 2 + 1] = HEX[b & 0x0f];
        }
        return new String(chars);
    }

    static byte[] sha256(byte[]... parts) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (byte[] part : parts) {
                if (part != null) digest.update(part);
            }
            return digest.digest();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static String sha256Hex(byte[] data) {
        return hex(sha256(data), 0, 32);
    }

    static String sha256Hex(String text) {
        return hex(sha256(text.getBytes(StandardCharsets.UTF_8)), 0, 32);
    }

    static String sha256Hex16(byte[]... parts) {
        return hex(sha256(parts), 0, 8);
    }

    static byte[] readAll(InputStream in, long maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        long total = 0;
        int read;
        while ((read = in.read(buffer)) > 0) {
            total += read;
            if (total > maxBytes) throw new IOException("input too large");
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    static byte[] readFile(File file, long maxBytes) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            return readAll(in, maxBytes);
        }
    }

    static void writeFile(File file, byte[] data) throws IOException {
        writeFile(file, data, true);
    }

    /**
     * Writes a staged asset without an fsync per file. Staging assets are only published after
     * the manifest and root index are durably replaced; syncing every sticker made batch
     * preparation needlessly slow on flash storage.
     */
    static void writeFileFast(File file, byte[] data) throws IOException {
        writeFile(file, data, false);
    }

    private static void writeFile(File file, byte[] data, boolean sync) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("could not create directory");
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
            if (sync) out.getFD().sync();
        }
    }

    /** Replaces {@code target} with {@code data} using a synced temp file and one atomic rename. */
    static void writeAtomic(File target, byte[] data) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("could not create directory");
        }
        File temp = new File(parent, "." + target.getName() + ".tmp-" + randomHex(6));
        boolean renamed = false;
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(data);
                out.getFD().sync();
            }
            try {
                Os.rename(temp.getAbsolutePath(), target.getAbsolutePath());
            } catch (Exception error) {
                if (!temp.renameTo(target)) throw new IOException("could not replace " + target.getName(), error);
            }
            renamed = true;
        } finally {
            if (!renamed) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        }
    }

    /**
     * Disposable-cache variant of {@link #writeAtomic} without an fsync per entry. Readers reject
     * incomplete or corrupt cache entries, which then simply get regenerated.
     */
    static void writeAtomicFast(File target, byte[] data) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("could not create directory");
        }
        File temp = new File(parent, "." + target.getName() + ".tmp-" + randomHex(6));
        boolean renamed = false;
        try {
            writeFileFast(temp, data);
            if (!renameAtomic(temp, target)) {
                throw new IOException("could not replace " + target.getName());
            }
            renamed = true;
        } finally {
            if (!renamed) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        }
    }

    static boolean renameAtomic(File source, File target) {
        try {
            Os.rename(source.getAbsolutePath(), target.getAbsolutePath());
            return true;
        } catch (Exception ignored) {
            return source.renameTo(target);
        }
    }

    static List<String> splitUrls(String csv) {
        List<String> out = new ArrayList<>();
        if (csv == null) return out;
        for (String part : csv.split(",")) {
            String value = part.trim();
            if (!value.isEmpty()) out.add(value);
        }
        return out;
    }

    static void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteRecursively(child);
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    static byte[] intBytes(int value) {
        return new byte[]{(byte) value, (byte) (value >>> 8), (byte) (value >>> 16), (byte) (value >>> 24)};
    }
}
