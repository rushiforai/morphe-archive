package dev.jason.gboardpatches.extension.customtheme;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.zip.*;
import org.json.JSONObject;

/** Downloads and permanently stores the versioned Custom Theme preview bundle. */
public final class GboardCustomThemePreviewRepository {
    public static final String VERSION = "v1";
    public static final String URL = "https://github.com/jasonwu1994/Gboard-patches/releases/download/"
            + "custom-theme-previews-v1/custom-theme-previews-v1.zip";
    public static final String SHA256 = "368af5064b2e8ed62800417efd6fa015d12c74a94553002823eade85d8213ee9";

    private static final long MAX_COMPRESSED_BYTES = 12L * 1024L * 1024L, MAX_EXPANDED_BYTES = 16L * 1024L * 1024L;
    private static final long MAX_ENTRY_BYTES = 1L * 1024L * 1024L, MAX_MANIFEST_BYTES = 64L * 1024L, MAX_INDEX_BYTES = 256L * 1024L;
    private static final int MAX_ENTRY_COUNT = 600, CONNECT_TIMEOUT_MS = 15_000, READ_TIMEOUT_MS = 30_000;
    private static final String ASSET_PREFIX = "gboard-custom-themes/", INDEX_FILE = "preview-index.txt";
    private static final Object INSTALL_LOCK = new Object();
    private static String validatedRootPath;
    private static long validatedMarkerModified, validatedManifestModified, validatedManifestLength;

    public interface Progress { void update(long downloaded, long total); void preparing(); }
    private GboardCustomThemePreviewRepository() {}

    public static boolean isInstalled(Context context) {
        File root = versionRoot(context);
        try { validateInstalledBundle(root); rememberValidated(root); return true; }
        catch (Exception ignored) { forgetValidated(); return false; }
    }

    public static File resolve(Context context, String assetPath) {
        if (assetPath == null || !assetPath.startsWith(ASSET_PREFIX + "previews/")) return null;
        File root = versionRoot(context);
        if (!wasValidated(root) && !isInstalled(context)) return null;
        String rel = assetPath.substring((ASSET_PREFIX + "previews/").length());
        if (rel.isEmpty() || rel.contains("\\") || rel.contains("..") || rel.indexOf('\0') >= 0) return null;
        try {
            File file = new File(root, "previews/" + rel);
            return file.getCanonicalPath().startsWith(root.getCanonicalPath() + File.separator) && file.isFile() ? file : null;
        } catch (IOException ignored) { return null; }
    }

    public static void ensureInstalled(Context context, Progress progress) throws Exception {
        synchronized (INSTALL_LOCK) {
            if (isInstalled(context)) return;
            File parent = previewsParent(context), archive = new File(parent, VERSION + ".zip.part");
            GboardThemeImportContract.deleteRecursively(new File(parent, ".staging-" + VERSION));
            archive.delete(); download(archive, progress);
            if (progress != null) progress.preparing();
            try { installVerifiedArchiveLocked(context, archive); } finally { archive.delete(); }
        }
    }

    static void installVerifiedArchive(Context context, File archive) throws Exception {
        synchronized (INSTALL_LOCK) { installVerifiedArchiveLocked(context, archive); }
    }

    private static void installVerifiedArchiveLocked(Context context, File archive) throws Exception {
        File parent = previewsParent(context), staging = new File(parent, ".staging-" + VERSION);
        GboardThemeImportContract.deleteRecursively(staging);
        extractValidated(archive, staging);
        try { GboardThemeImportContract.writeUtf8(new File(staging, ".complete"), GboardThemeImportContract.sha256Hex(new File(staging, INDEX_FILE)) + "\n"); }
        catch (Exception f) { GboardThemeImportContract.deleteRecursively(staging); throw f; }
        validateInstalledBundle(staging);
        File dest = versionRoot(context), oldDest = new File(parent, VERSION + ".old");
        GboardThemeImportContract.deleteRecursively(oldDest); forgetValidated();
        if (dest.exists() && !dest.renameTo(oldDest)) { GboardThemeImportContract.deleteRecursively(staging); throw new IOException("Cannot stage existing preview bundle"); }
        if (!staging.renameTo(dest)) { if (oldDest.isDirectory()) oldDest.renameTo(dest); GboardThemeImportContract.deleteRecursively(staging); throw new IOException("Cannot commit preview bundle"); }
        try {
            validateInstalledBundle(dest); rememberValidated(dest);
            GboardThemeImportContract.deleteRecursively(oldDest); pruneOlderVersionDirectories(parent);
        } catch (Exception f) { GboardThemeImportContract.deleteRecursively(dest); if (oldDest.isDirectory()) oldDest.renameTo(dest); throw f; }
    }

    private static void download(File destination, Progress progress) throws Exception {
        HttpURLConnection conn = null; boolean verified = false;
        try {
            URL url = new URL(URL); if (!"https".equalsIgnoreCase(url.getProtocol())) throw new IOException("HTTPS is required");
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS); conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(true); conn.setRequestProperty("Accept", "application/zip, application/octet-stream");
            int response = conn.getResponseCode();
            if (response < 200 || response >= 300) throw new IOException("Preview HTTP " + response);
            if (!"https".equalsIgnoreCase(conn.getURL().getProtocol())) throw new IOException("Preview redirect must use HTTPS");
            long length = conn.getContentLengthLong(); if (length > MAX_COMPRESSED_BYTES) throw new IOException("Preview bundle is too large");
            try (InputStream in = conn.getInputStream()) {
                GboardThemeImportContract.copyBounded(in, destination, MAX_COMPRESSED_BYTES, true, progress == null ? null : progress::update,
                        length > 0 ? length : -1L, "Preview data is empty", "Preview data exceeds size limit");
            }
            if (!SHA256.equals(GboardThemeImportContract.sha256Hex(destination))) throw new IOException("Preview bundle SHA-256 mismatch");
            verified = true;
        } finally { if (conn != null) conn.disconnect(); if (!verified) destination.delete(); }
    }

    private static void extractValidated(File archive, File staging) throws Exception {
        if (!staging.mkdirs()) throw new IOException("Cannot create preview staging directory");
        long expanded = 0L, previewBytes = 0L; int entries = 0, previewEntries = 0; List<String> index = new ArrayList<>();
        try (ZipFile zip = new ZipFile(archive)) {
            for (Enumeration<? extends ZipEntry> it = zip.entries(); it.hasMoreElements(); ) {
                ZipEntry e = it.nextElement(); if (e.isDirectory()) continue;
                if (++entries > MAX_ENTRY_COUNT) throw new IOException("Too many preview files");
                String name = e.getName(); if (!isSafeEntry(name)) throw new IOException("Unsafe preview path");
                if (e.getSize() > MAX_ENTRY_BYTES) throw new IOException("Preview file is too large");
                File out = new File(staging, name); if (out.getParentFile() != null) GboardThemeImportContract.ensureDir(out.getParentFile(), "Cannot create preview directory");
                try (InputStream in = zip.getInputStream(e)) {
                    long copied = GboardThemeImportContract.copyBounded(in, out, MAX_ENTRY_BYTES, true, null, -1L, "Preview data is empty", "Preview data exceeds size limit");
                    expanded += copied;
                    if (name.startsWith("previews/")) { previewEntries++; previewBytes += copied; index.add(copied + "\t" + name); }
                    if (expanded > MAX_EXPANDED_BYTES) throw new IOException("Preview bundle expands beyond limit");
                }
            }
            File mf = new File(staging, "manifest.json");
            if (entries < 2 || !mf.isFile() || !new File(staging, "previews").isDirectory()) throw new IOException("Preview bundle is incomplete");
            JSONObject manifest = new JSONObject(GboardThemeImportContract.readUtf8(mf, "Cannot read preview manifest"));
            if (manifest.getInt("schemaVersion") != 1 || !VERSION.equals(manifest.getString("bundleVersion"))
                    || manifest.getInt("previewCount") != previewEntries || manifest.getLong("totalUncompressedBytes") != previewBytes) {
                throw new IOException("Preview manifest does not match bundle contents");
            }
            Collections.sort(index); StringBuilder joined = new StringBuilder();
            for (String line : index) joined.append(line).append('\n');
            GboardThemeImportContract.writeUtf8(new File(staging, INDEX_FILE), joined.toString());
        } catch (Exception failure) { GboardThemeImportContract.deleteRecursively(staging); throw failure; }
    }

    private static void validateInstalledBundle(File root) throws Exception {
        File marker = new File(root, ".complete"), mf = new File(root, "manifest.json"), idx = new File(root, INDEX_FILE), previewsRoot = new File(root, "previews");
        if (!marker.isFile() || !mf.isFile() || !idx.isFile() || !previewsRoot.isDirectory()) throw new IOException("Preview bundle is incomplete");
        if (marker.length() < 64L || marker.length() > 128L || mf.length() <= 0L || mf.length() > MAX_MANIFEST_BYTES || idx.length() <= 0L || idx.length() > MAX_INDEX_BYTES) {
            throw new IOException("Preview metadata has invalid size");
        }
        JSONObject manifest = new JSONObject(GboardThemeImportContract.readUtf8(mf, "Cannot read preview manifest"));
        int expCount = manifest.getInt("previewCount"); long expBytes = manifest.getLong("totalUncompressedBytes");
        if (manifest.getInt("schemaVersion") != 1 || !VERSION.equals(manifest.getString("bundleVersion")) || expCount <= 0 || expCount >= MAX_ENTRY_COUNT || expBytes <= 0L || expBytes > MAX_EXPANDED_BYTES) {
            throw new IOException("Preview manifest is invalid");
        }
        String recHash = GboardThemeImportContract.readUtf8(marker, "Cannot read preview manifest").trim();
        if (recHash.length() != 64 || !recHash.equalsIgnoreCase(GboardThemeImportContract.sha256Hex(idx))) throw new IOException("Preview index is not committed");
        Map<String, Long> expFiles = parseIndex(idx, expCount, expBytes);
        String rootPath = root.getCanonicalPath() + File.separator; int actCount = 0; long actBytes = 0L;
        Deque<File> pending = new ArrayDeque<>(); pending.add(previewsRoot);
        while (!pending.isEmpty()) {
            File[] children = pending.removeFirst().listFiles(); if (children == null) throw new IOException("Cannot inspect preview directory");
            for (File child : children) {
                if (!child.getCanonicalPath().startsWith(rootPath)) throw new IOException("Preview path escapes cache root");
                if (child.isDirectory()) { pending.addLast(child); continue; }
                String rel = root.toURI().relativize(child.toURI()).getPath();
                if (!child.isFile() || !isSafeEntry(rel)) throw new IOException("Unexpected preview cache entry");
                long len = child.length(); Long expLen = expFiles.remove(rel);
                if (expLen == null || len != expLen || len <= 0L || len > MAX_ENTRY_BYTES) throw new IOException("Preview cache entry has invalid size");
                if (++actCount > expCount || (actBytes += len) > expBytes) throw new IOException("Preview cache exceeds manifest");
            }
        }
        if (!expFiles.isEmpty() || actCount != expCount || actBytes != expBytes) throw new IOException("Preview cache does not match manifest");
    }

    private static Map<String, Long> parseIndex(File idx, int expCount, long expBytes) throws Exception {
        Map<String, Long> files = new HashMap<>(); long bytes = 0L;
        for (String line : GboardThemeImportContract.readUtf8(idx, "Cannot read preview manifest").split("\n")) {
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
            if (line.isEmpty()) continue;
            int sep = line.indexOf('\t'); if (sep <= 0 || sep == line.length() - 1) throw new IOException("Invalid preview index entry");
            long len; try { len = Long.parseLong(line.substring(0, sep)); } catch (NumberFormatException f) { throw new IOException("Invalid preview index size", f); }
            String path = line.substring(sep + 1);
            if (!isSafeEntry(path) || len <= 0L || len > MAX_ENTRY_BYTES || files.put(path, len) != null) throw new IOException("Invalid preview index path");
            if (files.size() > expCount || (bytes += len) > expBytes) throw new IOException("Preview index exceeds manifest");
        }
        if (files.size() != expCount || bytes != expBytes) throw new IOException("Preview index does not match manifest");
        return files;
    }

    private static synchronized void rememberValidated(File root) throws IOException {
        validatedRootPath = root.getCanonicalPath();
        validatedMarkerModified = new File(root, ".complete").lastModified();
        File m = new File(root, "manifest.json"); validatedManifestModified = m.lastModified(); validatedManifestLength = m.length();
    }

    private static synchronized boolean wasValidated(File root) {
        if (validatedRootPath == null) return false;
        try {
            File marker = new File(root, ".complete"), m = new File(root, "manifest.json");
            return validatedRootPath.equals(root.getCanonicalPath()) && marker.isFile() && m.isFile()
                    && marker.lastModified() == validatedMarkerModified && m.lastModified() == validatedManifestModified && m.length() == validatedManifestLength;
        } catch (IOException ignored) { return false; }
    }

    private static synchronized void forgetValidated() { validatedRootPath = null; validatedMarkerModified = validatedManifestModified = validatedManifestLength = 0L; }

    private static boolean isSafeEntry(String name) {
        return name.equals("manifest.json") || (name.startsWith("previews/") && !name.endsWith("/") && !name.contains("\\") && !name.contains("..")
                && name.indexOf('\0') < 0 && (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".webp")));
    }

    private static File previewsParent(Context context) {
        File p = new File(context.getFilesDir(), "custom-theme-gallery/previews");
        if (!p.isDirectory() && !p.mkdirs()) throw new IllegalStateException("Cannot create preview directory");
        return p;
    }

    private static File versionRoot(Context context) { return new File(previewsParent(context), VERSION); }

    private static void pruneOlderVersionDirectories(File parent) {
        long curVer = numericVersion(VERSION); if (curVer < 0L) return;
        try {
            File[] children = parent.listFiles(); if (children == null) return;
            for (File c : children) { long v = numericVersion(c.getName()); if (c.isDirectory() && v >= 0L && v < curVer) deleteVersionTreeSafely(parent, c); }
        } catch (Throwable ignored) {}
    }

    private static long numericVersion(String v) {
        if (v == null || v.length() < 2 || v.charAt(0) != 'v') return -1L;
        for (int i = 1; i < v.length(); i++) if (!Character.isDigit(v.charAt(i))) return -1L;
        try { return Long.parseLong(v.substring(1)); } catch (NumberFormatException ignored) { return -1L; }
    }

    private static void deleteVersionTreeSafely(File root, File file) {
        try {
            String rootPath = root.getCanonicalPath() + File.separator;
            File can = file.getCanonicalFile(), exp = new File(file.getParentFile().getCanonicalFile(), file.getName()).getAbsoluteFile();
            if (!can.equals(exp) || !can.getPath().startsWith(rootPath)) return;
            File[] children = file.listFiles(); if (children != null) for (File c : children) deleteVersionTreeSafely(root, c);
            file.delete();
        } catch (IOException | SecurityException ignored) {}
    }
}
