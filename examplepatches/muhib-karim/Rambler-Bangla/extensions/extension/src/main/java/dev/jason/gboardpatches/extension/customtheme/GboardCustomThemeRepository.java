package dev.jason.gboardpatches.extension.customtheme;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.UUID;
import java.util.zip.*;

/** Verified, atomic on-demand cache for reviewed theme packs. */
public final class GboardCustomThemeRepository {
    private static final int CONNECT_TIMEOUT_MS = 15_000, READ_TIMEOUT_MS = 30_000;
    private GboardCustomThemeRepository() {}
    public interface Progress { void update(long downloaded, long total); }

    public static boolean isCached(Context context, GboardCustomThemeCatalog.Pack pack) {
        try { File cached = cachedPack(context, pack); return cached.isFile() && pack.sha256.equals(GboardThemeImportContract.sha256Hex(cached)); }
        catch (Throwable ignored) { return false; }
    }

    /** UI-only marker; verified files are committed atomically, so existence is sufficient. */
    public static boolean isCachePresent(Context context, GboardCustomThemeCatalog.Pack pack) {
        try { return cachedPack(context, pack).isFile(); } catch (Throwable ignored) { return false; }
    }

    public static int deletePackCache(Context context, GboardCustomThemeCatalog.Pack pack) {
        int removed = 0;
        try {
            File cached = cachedPack(context, pack);
            if (cached.delete()) removed++;
            if (new File(cached.getParentFile(), pack.sha256 + ".part").delete()) removed++;
        } catch (Throwable ignored) {}
        return removed;
    }

    public static File extractTheme(Context context, GboardCustomThemeCatalog.Pack pack, GboardCustomThemeCatalog.Theme theme, Progress progress) throws Exception {
        File outer = resolvePack(context, pack, progress), exports = new File(cacheRoot(context), "exports");
        GboardThemeImportContract.ensureDir(exports, "Cannot create cache directory");
        File output = new File(exports, theme.name.replaceAll("[^A-Za-z0-9._-]", "_") + "-" + UUID.randomUUID() + ".zip");
        try (ZipFile zip = new ZipFile(outer)) {
            ZipEntry entry = zip.getEntry(theme.entry);
            if (entry == null || entry.isDirectory()) throw new IOException("Theme is missing from pack");
            if (entry.getSize() > GboardThemeImportContract.MAX_INNER_THEME_BYTES) throw new IOException("Theme exceeds size limit");
            try (InputStream input = zip.getInputStream(entry)) {
                GboardThemeImportContract.copyBounded(input, output, GboardThemeImportContract.MAX_INNER_THEME_BYTES,
                        true, null, -1L, "Theme data is empty", "Theme data exceeds size limit");
            }
            return output;
        } catch (Exception failure) { output.delete(); throw failure; }
    }

    public static int clearCache(Context context) {
        int removed = 0; File root;
        try { root = cacheRoot(context); } catch (IOException ignored) { return 0; }
        for (String child : new String[]{"packs", "exports"}) {
            File[] files = new File(root, child).listFiles();
            if (files != null) for (File file : files) if (file.isFile() && file.delete()) removed++;
        }
        return removed;
    }

    private static File resolvePack(Context context, GboardCustomThemeCatalog.Pack pack, Progress progress) throws Exception {
        File cached = cachedPack(context, pack);
        if (cached.isFile() && pack.sha256.equals(GboardThemeImportContract.sha256Hex(cached))) {
            if (progress != null) progress.update(pack.bytes, pack.bytes);
            return cached;
        }
        cached.delete();
        File staging = new File(cached.getParentFile(), pack.sha256 + ".part"); staging.delete();
        HttpURLConnection conn = null;
        try {
            URL url = new URL(pack.url);
            if (!"https".equalsIgnoreCase(url.getProtocol())) throw new IOException("HTTPS is required");
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS); conn.setReadTimeout(READ_TIMEOUT_MS); conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("Accept", "application/zip, application/octet-stream");
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) throw new IOException("Theme source HTTP " + status);
            long length = conn.getContentLengthLong();
            if (length > GboardThemeImportContract.MAX_SOURCE_BYTES) throw new IOException("Pack exceeds size limit");
            try (InputStream input = conn.getInputStream()) {
                GboardThemeImportContract.copyBounded(input, staging, GboardThemeImportContract.MAX_SOURCE_BYTES, true,
                        progress == null ? null : progress::update, length > 0 ? length : pack.bytes, "Theme data is empty", "Theme data exceeds size limit");
            }
            if (!pack.sha256.equals(GboardThemeImportContract.sha256Hex(staging))) throw new IOException("Pack SHA-256 mismatch");
            if (!staging.renameTo(cached)) throw new IOException("Cannot commit theme pack cache");
            return cached;
        } finally { if (conn != null) conn.disconnect(); if (!cached.isFile()) staging.delete(); }
    }

    private static File cachedPack(Context context, GboardCustomThemeCatalog.Pack pack) throws IOException {
        File packs = new File(cacheRoot(context), "packs");
        GboardThemeImportContract.ensureDir(packs, "Cannot create cache directory");
        return new File(packs, pack.sha256 + ".pack");
    }

    private static File cacheRoot(Context context) throws IOException {
        File root = new File(context.getCacheDir(), "custom-theme-gallery");
        GboardThemeImportContract.ensureDir(root, "Cannot create cache directory");
        return root;
    }
}
