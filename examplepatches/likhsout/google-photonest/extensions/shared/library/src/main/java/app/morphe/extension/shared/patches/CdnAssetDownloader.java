package app.morphe.extension.shared.patches;

import android.os.Build;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.shared.Logger;

/** Unified trusted-CDN asset downloader with atomic writes, SHA-1 verification, and backoff retries. */
public final class CdnAssetDownloader {
    private static final String TAG = "CdnAssetDownloader";
    private static final Set<String> ACTIVE_DOWNLOADS = Collections.synchronizedSet(new HashSet<>());
    private static final int BUFFER_SIZE = 16384;
    private static final int DEFAULT_MAX_RETRIES = 10;
    private static final char[] HEX_CHARS = "0123456789abcdef".toCharArray();

    private CdnAssetDownloader() {}

    public static boolean isTrustedCdnUrl(String urlStr) {
        if (urlStr == null || urlStr.isEmpty()) return false;
        try {
            URI uri = new URI(urlStr);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getRawUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != 443)) return false;
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            for (String allowed : new String[]{"gvt1.com", "gstatic.com", "googleapis.com", "googleusercontent.com"}) {
                if (host.equals(allowed) || host.endsWith("." + allowed)) return true;
            }
            return host.equals("dl.google.com");
        } catch (URISyntaxException e) { return false; }
    }

    private static HttpURLConnection openTrustedCdnConnection(String urlStr) throws IOException {
        String cur = urlStr;
        for (int hops = 0; hops <= 5; hops++) {
            if (!isTrustedCdnUrl(cur)) throw new IOException("Blocked untrusted CDN URL or redirect");
            URI uri = URI.create(cur);
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(60000);
            conn.setInstanceFollowRedirects(false);
            try {
                int code = conn.getResponseCode();
                if (code != 301 && code != 302 && code != 303 && code != 307 && code != 308) return conn;
                String loc = conn.getHeaderField("Location");
                if (loc == null || loc.isEmpty()) throw new IOException("Missing CDN redirect Location");
                cur = uri.resolve(new URI(loc)).toString();
            } catch (IOException | URISyntaxException | IllegalArgumentException e) {
                conn.disconnect();
                throw (e instanceof IOException) ? (IOException) e : new IOException("Invalid CDN redirect Location", e);
            }
            conn.disconnect();
        }
        throw new IOException("Too many CDN redirects");
    }

    public static String bytesToHex(byte[] bytes) {
        if (bytes == null) return null;
        char[] hex = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hex[i * 2] = HEX_CHARS[v >>> 4];
            hex[i * 2 + 1] = HEX_CHARS[v & 0x0F];
        }
        return new String(hex);
    }

    public static String calculateSha1(File file) {
        if (file == null || !file.exists() || file.length() <= 0) return null;
        try (InputStream is = new BufferedInputStream(new FileInputStream(file))) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buf = new byte[BUFFER_SIZE];
            int n;
            while ((n = is.read(buf)) != -1) md.update(buf, 0, n);
            return bytesToHex(md.digest());
        } catch (Throwable t) { return null; }
    }

    public static boolean download(String urlStr, File destFile) { return download(urlStr, destFile, DEFAULT_MAX_RETRIES, null); }
    public static boolean download(String urlStr, File destFile, String expectedSha1) { return download(urlStr, destFile, DEFAULT_MAX_RETRIES, expectedSha1); }
    public static boolean download(String urlStr, File destFile, int maxRetries) { return download(urlStr, destFile, maxRetries, null); }

    public static boolean download(String urlStr, File destFile, int maxRetries, String expectedSha1) {
        if (urlStr == null || urlStr.isEmpty() || destFile == null) return false;
        if (destFile.exists() && destFile.length() > 0) {
            if (expectedSha1 == null || expectedSha1.isEmpty() || expectedSha1.equalsIgnoreCase(calculateSha1(destFile))) return true;
            destFile.delete();
        }
        String pathKey = destFile.getAbsolutePath();
        if (!ACTIVE_DOWNLOADS.add(pathKey)) return false;

        File parentDir = destFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) parentDir.mkdirs();
        unlockDirectory(parentDir);

        File tempFile = new File(pathKey + ".tmp");
        if (tempFile.exists()) tempFile.delete();

        try {
            for (int attempt = 1; attempt <= maxRetries; attempt++) {
                final int curAttempt = attempt;
                try {
                    HttpURLConnection conn = openTrustedCdnConnection(urlStr);
                    try {
                        int code = conn.getResponseCode();
                        if (code < 200 || code >= 300) {
                            Logger.printInfo(() -> TAG + ": HTTP " + code + " downloading " + destFile.getName());
                            continue;
                        }
                        long expectedLen = resolveExpectedLength(conn);
                        long totalRead = 0;
                        try (InputStream is = new BufferedInputStream(conn.getInputStream());
                             FileOutputStream fos = new FileOutputStream(tempFile)) {
                            byte[] buf = new byte[BUFFER_SIZE];
                            int n;
                            while ((n = is.read(buf)) != -1) { fos.write(buf, 0, n); totalRead += n; }
                            fos.flush();
                        }
                        if ((expectedLen > 0 && totalRead != expectedLen)
                                || (expectedSha1 != null && !expectedSha1.isEmpty() && !expectedSha1.equalsIgnoreCase(calculateSha1(tempFile)))) {
                            tempFile.delete();
                            Thread.sleep(1500);
                            continue;
                        }
                        if (tempFile.exists() && tempFile.length() > 0) {
                            if (destFile.exists()) destFile.delete();
                            if (tempFile.renameTo(destFile)) {
                                destFile.setReadable(true, true); destFile.setWritable(true, true);
                                return true;
                            }
                        }
                    } finally { conn.disconnect(); }
                } catch (Throwable t) {
                    Logger.printInfo(() -> TAG + ": Download error (" + destFile.getName() + " #" + curAttempt + "): " + t.getMessage());
                    if (tempFile.exists()) tempFile.delete();
                    boolean dnsFail = (t instanceof UnknownHostException)
                            || (t.getMessage() != null && t.getMessage().contains("No address associated with hostname"));
                    try { Thread.sleep(dnsFail ? 35_000L : 3_000L * attempt); } catch (InterruptedException ignored) {}
                }
            }
        } finally {
            if (tempFile.exists()) tempFile.delete();
            ACTIVE_DOWNLOADS.remove(pathKey);
        }
        return destFile.exists() && destFile.length() > 0;
    }

    private static long resolveExpectedLength(HttpURLConnection conn) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) return conn.getContentLengthLong();
        String cl = conn.getHeaderField("Content-Length");
        if (cl != null && !cl.isEmpty()) {
            try { long v = Long.parseLong(cl.trim()); if (v > 0) return v; } catch (Exception ignored) {}
        }
        return conn.getContentLength();
    }

    public static void unlockOwnerDirectory(File dir) { setDirPerms(dir, true, true); }
    public static void unlockDirectory(File dir) { setDirPerms(dir, false, true); }
    public static void lockDirectory(File dir) { setDirPerms(dir, false, false); }

    private static void setDirPerms(File dir, boolean ownerOnly, boolean writable) {
        if (dir == null || !dir.exists()) return;
        try {
            if (!ownerOnly) {
                for (File p = dir; p != null && p.getAbsolutePath().contains("datadownload"); p = p.getParentFile()) {
                    p.setExecutable(true, false);
                }
            }
            if (writable) {
                dir.setReadable(true, ownerOnly); dir.setWritable(true, ownerOnly); dir.setExecutable(true, ownerOnly);
            }
            File[] children = dir.listFiles();
            if (children != null) {
                for (File c : children) {
                    c.setReadable(true, ownerOnly);
                    c.setWritable(writable, ownerOnly);
                    if (!writable || c.isDirectory()) c.setExecutable(true, ownerOnly);
                }
            }
            if (!writable) {
                dir.setWritable(false, false); dir.setReadable(true, false); dir.setExecutable(true, false);
            }
        } catch (Throwable ignored) {}
    }
}
