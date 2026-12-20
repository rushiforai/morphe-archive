package dev.jason.gboardpatches.extension.customtheme;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;

/** Stable archive rules and shared I/O helpers for the Custom Theme catalog, downloader, and installer. */
public final class GboardThemeImportContract {
    public static final long MAX_SOURCE_BYTES = 16L * 1024L * 1024L, MAX_INNER_THEME_BYTES = 16L * 1024L * 1024L,
            MAX_METADATA_BYTES = 1024L * 1024L, MAX_THEME_ENTRY_BYTES = 32L * 1024L * 1024L, MAX_THEME_UNCOMPRESSED_BYTES = 64L * 1024L * 1024L;
    public static final int MAX_THEME_ENTRY_COUNT = 128;

    interface ByteProgress { void update(long done, long total); }
    static final class InnerTheme { final String entry, name; InnerTheme(String entry, String name) { this.entry = entry; this.name = name; } }
    static final class PackArchive {
        final boolean directTheme; final List<InnerTheme> innerThemes;
        PackArchive(boolean directTheme, List<InnerTheme> innerThemes) { this.directTheme = directTheme; this.innerThemes = innerThemes; }
    }

    private GboardThemeImportContract() {}
    public static boolean isRootMetadata(String name) { return "metadata.json".equals(name) || "metadata.binarypb".equals(name); }
    public static String stockCompatibleFileName(long nowMillis, int suffix) { return String.format(Locale.US, "user_theme_package_%015d_%02d.zip", Math.max(0L, nowMillis), suffix); }
    static void ensureDir(File dir, String errorMsg) throws IOException { if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException(errorMsg); }

    public static boolean isSafeEntryName(String name) {
        if (name == null || name.isEmpty() || name.indexOf('\0') >= 0 || name.indexOf('\\') >= 0 || name.startsWith("/")) return false;
        for (String segment : name.split("/", -1)) if ("..".equals(segment)) return false;
        return true;
    }

    static long copyBounded(InputStream in, File dst, long limit, boolean sync, ByteProgress progress,
            long totalBytes, String emptyMsg, String limitMsg) throws IOException {
        long total = 0L; byte[] buffer = new byte[32 * 1024];
        try (FileOutputStream out = new FileOutputStream(dst, false)) {
            for (int read; (read = in.read(buffer)) >= 0; ) {
                if (read == 0) continue;
                total += read;
                if (total > limit) throw new IOException(limitMsg);
                out.write(buffer, 0, read);
                if (progress != null) progress.update(total, totalBytes);
            }
            out.flush();
            if (sync) out.getFD().sync();
        }
        if (total == 0L) throw new IOException(emptyMsg);
        return total;
    }

    static byte[] sha256Bytes(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[32 * 1024];
            for (int read; (read = in.read(buffer)) >= 0; ) if (read > 0) digest.update(buffer, 0, read);
        }
        return digest.digest();
    }

    static String sha256Hex(File file) throws Exception {
        StringBuilder hex = new StringBuilder(64);
        for (byte b : sha256Bytes(file)) hex.append(String.format(Locale.US, "%02x", b & 0xff));
        return hex.toString();
    }

    static String readUtf8(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buffer = new byte[16 * 1024];
        for (int read; (read = in.read(buffer)) >= 0; ) if (read > 0) out.write(buffer, 0, read);
        return out.toString(StandardCharsets.UTF_8.name());
    }

    static String readUtf8(File file, String shortReadError) throws IOException {
        byte[] bytes = new byte[(int) file.length()]; int offset = 0;
        try (InputStream in = new FileInputStream(file)) {
            while (offset < bytes.length) { int read = in.read(bytes, offset, bytes.length - offset); if (read < 0) break; offset += read; }
        }
        if (offset != bytes.length) throw new IOException(shortReadError);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    static void writeUtf8(File file, String value) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file, false)) { out.write(value.getBytes(StandardCharsets.UTF_8)); out.flush(); out.getFD().sync(); }
    }

    static void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteRecursively(child);
        file.delete();
    }

    static PackArchive inspectPackArchive(File file) throws IOException {
        boolean direct = false; List<InnerTheme> themes = new ArrayList<>();
        try (ZipFile zip = new ZipFile(file)) {
            int count = 0;
            for (ZipEntry entry : Collections.list(zip.entries())) {
                if (++count > 512) throw new IOException("ZIP contains too many entries");
                String name = entry.getName();
                if (!isSafeEntryName(name)) throw new IOException("Unsafe ZIP entry");
                direct |= isRootMetadata(name);
                if (!entry.isDirectory() && name.toLowerCase(Locale.US).endsWith(".zip")) {
                    String base = new File(name).getName();
                    themes.add(new InnerTheme(name, base.substring(0, base.length() - 4)));
                    if (themes.size() > MAX_THEME_ENTRY_COUNT) throw new IOException("Theme pack contains too many themes");
                }
            }
        }
        themes.sort(Comparator.comparing(t -> t.name, String.CASE_INSENSITIVE_ORDER));
        return new PackArchive(direct, themes);
    }
}
