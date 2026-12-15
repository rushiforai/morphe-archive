package app.morphe.extension.shared.patches;

import android.os.Build;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.net.URL;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import app.morphe.extension.shared.Logger;

/**
 * Unified CDN asset downloader for both authentic Google Fonts and AI/MDD models.
 * Handles atomic file writes (.tmp -> rename), retry logic with backoff,
 * content verification, permission adjustments, and concurrent download deduplication.
 */
public final class CdnAssetDownloader {
    private static final String TAG = "CdnAssetDownloader";
    private static final Set<String> ACTIVE_DOWNLOADS = Collections.synchronizedSet(new HashSet<>());
    private static final int BUFFER_SIZE = 16384;
    private static final int DEFAULT_MAX_RETRIES = 10;
    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 60000;
    // How long to wait after a DNS failure before retrying (DNS drops typically last ~60s)
    private static final long DNS_BACKOFF_MS = 35_000L;
    // How long to wait after a generic network error
    private static final long NET_BACKOFF_MS = 3_000L;

    private CdnAssetDownloader() {}

    public static boolean isTrustedCdnUrl(String urlStr) {
        if (urlStr == null || urlStr.isEmpty()) return false;
        try {
            URI uri = new URI(urlStr);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                    || uri.getRawUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != 443)) {
                return false;
            }
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            return host.equals("gvt1.com") || host.endsWith(".gvt1.com")
                    || host.equals("gstatic.com") || host.endsWith(".gstatic.com")
                    || host.equals("dl.google.com")
                    || host.equals("googleapis.com") || host.endsWith(".googleapis.com")
                    || host.equals("googleusercontent.com") || host.endsWith(".googleusercontent.com");
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private static HttpURLConnection openTrustedCdnConnection(String urlStr) throws IOException {
        String current = urlStr;
        for (int hops = 0; hops <= 5; hops++) {
            if (!isTrustedCdnUrl(current)) {
                throw new IOException("Blocked untrusted CDN URL or redirect");
            }
            URI uri = URI.create(current);
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            try {
                int code = conn.getResponseCode();
                if (code != 301 && code != 302 && code != 303 && code != 307 && code != 308) {
                    return conn;
                }
                String location = conn.getHeaderField("Location");
                if (location == null || location.isEmpty()) {
                    throw new IOException("Missing CDN redirect Location");
                }
                current = uri.resolve(new URI(location)).toString();
            } catch (IOException | URISyntaxException | IllegalArgumentException e) {
                conn.disconnect();
                if (e instanceof IOException) throw (IOException) e;
                throw new IOException("Invalid CDN redirect Location", e);
            }
            conn.disconnect();
        }
        throw new IOException("Too many CDN redirects");
    }

    /**
     * Calculates the SHA-1 hexadecimal hash of a given file.
     * Returns null if file is null, does not exist, or is empty.
     */
    private static final char[] HEX_CHARS = "0123456789abcdef".toCharArray();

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
        try (InputStream is = new BufferedInputStream(new java.io.FileInputStream(file))) {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return bytesToHex(digest.digest());
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Downloads an asset from the given CDN URL to the destination file.
     * Uses atomic temporary file writes to prevent corrupted or partial downloads.
     *
     * @param urlStr   CDN URL
     * @param destFile Target destination file
     * @return true if destination file exists and is valid, false otherwise.
     */
    public static boolean download(String urlStr, File destFile) {
        return download(urlStr, destFile, DEFAULT_MAX_RETRIES, null);
    }

    public static boolean download(String urlStr, File destFile, String expectedSha1) {
        return download(urlStr, destFile, DEFAULT_MAX_RETRIES, expectedSha1);
    }

    /**
     * Downloads an asset with configurable retry count.
     */
    public static boolean download(String urlStr, File destFile, int maxRetries) {
        return download(urlStr, destFile, maxRetries, null);
    }

    public static boolean download(String urlStr, File destFile, int maxRetries, String expectedSha1) {
        if (urlStr == null || urlStr.isEmpty() || destFile == null) {
            return false;
        }

        if (destFile.exists() && destFile.length() > 0) {
            if (expectedSha1 == null || expectedSha1.isEmpty()) {
                return true;
            }
            String existingSha = calculateSha1(destFile);
            if (expectedSha1.equalsIgnoreCase(existingSha)) {
                return true;
            }
            Logger.printInfo(() -> TAG + ": Corrupted file on disk: " + destFile.getName() + " (expected " + expectedSha1 + ", got " + existingSha + "). Purging and re-downloading...");
            destFile.delete();
        }

        String pathKey = destFile.getAbsolutePath();
        if (!ACTIVE_DOWNLOADS.add(pathKey)) {
            Logger.printDebug(() -> TAG + ": Download already in progress for " + destFile.getName());
            return false;
        }

        File parentDir = destFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        unlockDirectory(parentDir);

        File tempFile = new File(destFile.getAbsolutePath() + ".tmp");
        if (tempFile.exists()) {
            tempFile.delete();
        }

        try {
            for (int attempt = 1; attempt <= maxRetries; attempt++) {
                final int currentAttempt = attempt;
                try {
                    Logger.printDebug(() -> TAG + ": Downloading " + destFile.getName() + " from " + urlStr + " (attempt " + currentAttempt + "/" + maxRetries + ")");

                    HttpURLConnection conn = openTrustedCdnConnection(urlStr);
                    try {
                        int responseCode = conn.getResponseCode();

                        if (responseCode >= 200 && responseCode < 300) {
                            final long expectedLength;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                expectedLength = conn.getContentLengthLong();
                            } else {
                                long clVal = -1;
                                String cl = conn.getHeaderField("Content-Length");
                                if (cl != null && !cl.isEmpty()) {
                                    try {
                                        clVal = Long.parseLong(cl.trim());
                                    } catch (Exception ignored) {}
                                }
                                if (clVal <= 0) {
                                    clVal = conn.getContentLength();
                                }
                                expectedLength = clVal;
                            }
                            long totalBytesRead = 0;

                            try (InputStream is = new BufferedInputStream(conn.getInputStream());
                                 FileOutputStream fos = new FileOutputStream(tempFile)) {
                                byte[] buffer = new byte[BUFFER_SIZE];
                                int read;
                                while ((read = is.read(buffer)) != -1) {
                                    fos.write(buffer, 0, read);
                                    totalBytesRead += read;
                                }
                                fos.flush();
                            }

                            // Verify integrity against Content-Length if provided
                            if (expectedLength > 0 && totalBytesRead != expectedLength) {
                                final long finalBytesRead = totalBytesRead;
                                Logger.printInfo(() -> TAG + ": Incomplete download for " + destFile.getName() + " (read " + finalBytesRead + " of " + expectedLength + " bytes). Retrying...");
                                tempFile.delete();
                                Thread.sleep(1500);
                                continue;
                            }

                            // Verify SHA-1 cryptographic hash if expected hash is provided
                            if (expectedSha1 != null && !expectedSha1.isEmpty()) {
                                String actualSha = calculateSha1(tempFile);
                                if (!expectedSha1.equalsIgnoreCase(actualSha)) {
                                    Logger.printInfo(() -> TAG + ": SHA-1 mismatch for " + destFile.getName() + " (expected " + expectedSha1 + ", got " + actualSha + "). Retrying...");
                                    tempFile.delete();
                                    Thread.sleep(1500);
                                    continue;
                                }
                            }

                            if (tempFile.exists() && tempFile.length() > 0) {
                                if (destFile.exists()) {
                                    destFile.delete();
                                }
                                boolean renamed = tempFile.renameTo(destFile);
                                if (renamed) {
                                    destFile.setReadable(true, true);
                                    destFile.setWritable(true, true);
                                    final long finalSize = destFile.length();
                                    Logger.printInfo(() -> TAG + ": Successfully downloaded " + destFile.getName() + " (" + finalSize + " bytes)");
                                    return true;
                                } else {
                                    Logger.printInfo(() -> TAG + ": Failed to rename temp file to " + destFile.getAbsolutePath());
                                }
                            }
                        } else {
                            final int finalStatusCode = responseCode;
                            Logger.printInfo(() -> TAG + ": HTTP " + finalStatusCode + " while downloading " + destFile.getName() + " from " + urlStr);
                        }
                    } finally {
                        conn.disconnect();
                    }
                } catch (Throwable t) {
                    Logger.printInfo(() -> TAG + ": Error downloading " + destFile.getName() + " on attempt " + currentAttempt + ": " + t.getMessage());
                    if (tempFile.exists()) {
                        tempFile.delete();
                    }
                    // DNS failures need a long wait — the router drop typically lasts 30-90s.
                    // Generic errors only need a short backoff.
                    boolean isDnsFailure = (t instanceof UnknownHostException)
                            || (t.getMessage() != null && t.getMessage().contains("No address associated with hostname"));
                    long waitMs = isDnsFailure ? DNS_BACKOFF_MS : (NET_BACKOFF_MS * attempt);
                    if (isDnsFailure) {
                        Logger.printInfo(() -> TAG + ": DNS failure detected, waiting " + (waitMs / 1000) + "s before retry...");
                    }
                    try {
                        Thread.sleep(waitMs);
                    } catch (InterruptedException ignored) {}
                }
            }
        } finally {
            if (tempFile.exists()) {
                tempFile.delete();
            }
            ACTIVE_DOWNLOADS.remove(pathKey);
        }

        return destFile.exists() && destFile.length() > 0;
    }

    /**
     * Unlocks directory and children strictly for the app owner UID (0700 / 0600),
     * avoiding world-readable/world-writable permissions on sensitive dirs such as shared_prefs.
     */
    public static void unlockOwnerDirectory(File dir) {
        if (dir == null || !dir.exists()) return;
        try {
            dir.setReadable(true, true);
            dir.setWritable(true, true);
            dir.setExecutable(true, true);
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    child.setReadable(true, true);
                    child.setWritable(true, true);
                    if (child.isDirectory()) {
                        child.setExecutable(true, true);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Unlocks file permissions for the given directory to ensure downloads can write.
     */
    public static void unlockDirectory(File dir) {
        if (dir == null || !dir.exists()) return;
        try {
            File parent = dir;
            while (parent != null && parent.getAbsolutePath().contains("datadownload")) {
                parent.setExecutable(true, false);
                parent = parent.getParentFile();
            }
            dir.setReadable(true, false);
            dir.setWritable(true, false);
            dir.setExecutable(true, false);
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    child.setReadable(true, false);
                    child.setWritable(true, false);
                    if (child.isDirectory()) {
                        child.setExecutable(true, false);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Locks file permissions to read-only/executable to safeguard against GMS deletion.
     */
    public static void lockDirectory(File dir) {
        if (dir == null || !dir.exists()) return;
        try {
            File parent = dir;
            while (parent != null && parent.getAbsolutePath().contains("datadownload")) {
                parent.setExecutable(true, false);
                parent = parent.getParentFile();
            }
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    f.setWritable(false, false);
                    f.setReadable(true, false);
                    f.setExecutable(true, false);
                }
            }
            dir.setWritable(false, false);
            dir.setReadable(true, false);
            dir.setExecutable(true, false);
        } catch (Throwable ignored) {}
    }
}
