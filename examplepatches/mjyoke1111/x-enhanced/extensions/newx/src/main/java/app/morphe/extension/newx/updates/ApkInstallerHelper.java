package app.morphe.extension.newx.updates;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Package inspection, HTTPS-only manifest/APK download with SHA-256 verification, and
 * {@link PackageInstaller.Session} installation helpers.
 */
final class ApkInstallerHelper {
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_JSON_BYTES = 512 * 1024;
    private static final int BUFFER_BYTES = 16 * 1024;

    interface ProgressListener {
        void onProgress(long downloadedBytes, long totalBytes);
    }

    private ApkInstallerHelper() {
    }

    static List<String> supportedAbis() {
        return Arrays.asList(Build.SUPPORTED_ABIS);
    }

    static String readInstalledVersionName(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.versionName == null ? "" : info.versionName;
        } catch (Throwable ignored) {
            return "";
        }
    }

    static long readInstalledVersionCode(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.getLongVersionCode();
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    static String readInstalledSigningCertSha256(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo info = pm.getPackageInfo(
                    context.getPackageName(),
                    PackageManager.GET_SIGNING_CERTIFICATES
            );
            String cert = extractCertSha256(info);
            if (!cert.isEmpty()) return cert;
            @SuppressWarnings("deprecation")
            PackageInfo legacy = pm.getPackageInfo(
                    context.getPackageName(),
                    PackageManager.GET_SIGNATURES
            );
            return extractCertSha256(legacy);
        } catch (Throwable ignored) {
            return "";
        }
    }

    static boolean hasInstallPackagesPermission(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(
                    context.getPackageName(),
                    PackageManager.GET_PERMISSIONS
            );
            if (info.requestedPermissions == null) return false;
            for (String permission : info.requestedPermissions) {
                if (Manifest.permission.REQUEST_INSTALL_PACKAGES.equals(permission)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean canRequestPackageInstalls(Context context) {
        try {
            return context.getPackageManager().canRequestPackageInstalls();
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Intent createUnknownSourcesSettingsIntent(Context context) {
        return new Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + context.getPackageName())
        );
    }

    static String fetchUrl(String rawUrl) throws IOException {
        HttpURLConnection conn = openHttpsFollowingRedirects(rawUrl, "application/json", null);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code + " fetching update feed");
            }
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                int total = 0;
                while ((read = in.read(buffer)) != -1) {
                    total += read;
                    if (total > MAX_JSON_BYTES) {
                        throw new IOException("Update feed response exceeded size limit");
                    }
                    out.write(buffer, 0, read);
                }
                return out.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            conn.disconnect();
        }
    }

    static void downloadAndVerifyApk(
            String rawUrl,
            @Nullable String expectedSha256,
            File destFile,
            @Nullable ProgressListener listener,
            @Nullable AtomicBoolean cancelled
    ) throws IOException {
        File parent = destFile.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Could not create update download directory");
        }
        File tempFile = new File(destFile.getAbsolutePath() + ".tmp");
        deleteQuietly(tempFile);

        HttpURLConnection conn = openHttpsFollowingRedirects(rawUrl, "*/*", cancelled);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code + " downloading APK");
            }
            long totalBytes = conn.getContentLengthLong();
            MessageDigest digest = sha256Digest();
            long downloaded = 0L;

            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 OutputStream out = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[BUFFER_BYTES];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    if (cancelled != null && cancelled.get()) {
                        throw new IOException("Download cancelled");
                    }
                    out.write(buffer, 0, read);
                    digest.update(buffer, 0, read);
                    downloaded += read;
                    if (listener != null) {
                        listener.onProgress(downloaded, totalBytes);
                    }
                }
                out.flush();
            }

            String expectedHex = UpdateManifest.normalizeSha256Hex(expectedSha256);
            if (!expectedHex.isEmpty()) {
                String actualHex = toHex(digest.digest());
                if (!expectedHex.equals(actualHex)) {
                    throw new IOException("SHA-256 verification failed");
                }
            }

            deleteQuietly(destFile);
            if (!tempFile.renameTo(destFile)) {
                throw new IOException("Could not finalize downloaded update file");
            }
        } catch (IOException | RuntimeException e) {
            deleteQuietly(tempFile);
            throw e;
        } finally {
            conn.disconnect();
        }
    }

    /** Verifies {@code file} matches {@code expectedSha256}, deleting {@code file} on mismatch. */
    static boolean verifyFileSha256AndDeleteOnMismatch(File file, String expectedSha256) throws IOException {
        String normalizedExpected = UpdateManifest.normalizeSha256Hex(expectedSha256);
        if (normalizedExpected.isEmpty()) {
            throw new IllegalArgumentException("Invalid expected SHA-256 hex");
        }
        MessageDigest digest = sha256Digest();
        try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
            byte[] buffer = new byte[BUFFER_BYTES];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        String actual = toHex(digest.digest());
        if (!normalizedExpected.equals(actual)) {
            deleteQuietly(file);
            return false;
        }
        return true;
    }

    /**
     * Checks the signing certificate of a single-APK archive against {@code expectedCertSha256}.
     * Returns {@code true} if it matches or if archive metadata cannot be inspected (e.g., split bundles);
     * returns {@code false} only when an extracted archive certificate clearly mismatches.
     */
    static boolean verifyArchiveCertSha256(
            Context context,
            File apkFile,
            @Nullable String expectedCertSha256
    ) {
        String expected = UpdateManifest.normalizeSha256Hex(expectedCertSha256);
        if (expected.isEmpty()) return true;
        try {
            if (isSplitApkArchive(apkFile)) return true;
            PackageManager pm = context.getPackageManager();
            PackageInfo info = pm.getPackageArchiveInfo(
                    apkFile.getAbsolutePath(),
                    PackageManager.GET_SIGNING_CERTIFICATES
            );
            String actual = extractCertSha256(info);
            if (actual.isEmpty()) {
                @SuppressWarnings("deprecation")
                PackageInfo legacy = pm.getPackageArchiveInfo(
                        apkFile.getAbsolutePath(),
                        PackageManager.GET_SIGNATURES
                );
                actual = extractCertSha256(legacy);
            }
            return actual.isEmpty() || expected.equals(actual);
        } catch (Throwable ignored) {
            return true;
        }
    }

    static void installPackageFile(Context context, File file) throws IOException {
        boolean splitArchive = isSplitApkArchive(file);
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        int sessionId = installer.createSession(params);
        PackageInstaller.Session session = null;
        try {
            session = installer.openSession(sessionId);
            if (splitArchive) {
                writeSplitArchiveToSession(session, file);
            } else {
                writeSingleApkToSession(session, file);
            }

            Intent statusIntent = new Intent(context, AppUpdateInstallReceiver.class);
            statusIntent.setPackage(context.getPackageName());
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flags |= PendingIntent.FLAG_MUTABLE;
            }
            PendingIntent callback = PendingIntent.getBroadcast(context, sessionId, statusIntent, flags);
            session.commit(callback.getIntentSender());
        } catch (IOException | RuntimeException e) {
            if (session != null) {
                try {
                    session.abandon();
                } catch (Throwable ignored) {
                }
            }
            if (e instanceof IOException io) throw io;
            throw new IOException("Failed to start PackageInstaller session", e);
        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    static URL validateHttpsRedirect(URL baseUrl, @Nullable String location) throws IOException {
        if (location == null || location.trim().isEmpty()) {
            throw new IOException("Redirect response missing Location header");
        }
        URL next = new URL(baseUrl, location.trim());
        if (!"https".equalsIgnoreCase(next.getProtocol())
                || next.getHost() == null
                || next.getHost().isEmpty()) {
            throw new IOException("Blocked non-HTTPS redirect: " + next.getProtocol());
        }
        return next;
    }

    private static HttpURLConnection openHttpsFollowingRedirects(
            String rawUrl,
            String acceptHeader,
            @Nullable AtomicBoolean cancelled
    ) throws IOException {
        String safeUrl = UpdateManifest.sanitizeHttpsUrl(rawUrl);
        if (safeUrl.isEmpty()) {
            throw new IOException("Update URL must use HTTPS");
        }
        URL url = new URL(safeUrl);
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            if (cancelled != null && cancelled.get()) {
                throw new IOException("Download cancelled");
            }
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", acceptHeader);
            String patchVersion = AppUpdateConfig.installedPatchVersion();
            conn.setRequestProperty(
                    "User-Agent",
                    "X-Enhanced-Updater/" + (patchVersion.isEmpty() ? "dev" : patchVersion)
            );
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307
                    || code == 308) {
                String location = conn.getHeaderField("Location");
                conn.disconnect();
                url = validateHttpsRedirect(url, location);
                continue;
            }
            return conn;
        }
        throw new IOException("Too many redirects");
    }

    private static boolean isSplitApkArchive(File file) throws IOException {
        boolean hasNestedApk = false;
        boolean hasTopManifest = false;
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String name = entry.getName();
                if ("AndroidManifest.xml".equals(name)) {
                    hasTopManifest = true;
                } else if (!name.contains("/") && name.toLowerCase(Locale.ROOT).endsWith(".apk")) {
                    hasNestedApk = true;
                }
            }
        }
        return hasNestedApk && !hasTopManifest;
    }

    private static void writeSingleApkToSession(PackageInstaller.Session session, File file) throws IOException {
        long size = file.length();
        try (InputStream in = new BufferedInputStream(new FileInputStream(file));
             OutputStream out = session.openWrite("base.apk", 0, size > 0 ? size : -1L)) {
            copyStream(in, out);
            session.fsync(out);
        }
    }

    private static void writeSplitArchiveToSession(PackageInstaller.Session session, File file) throws IOException {
        int written = 0;
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String name = entry.getName();
                if (name.contains("/") || !name.toLowerCase(Locale.ROOT).endsWith(".apk")) {
                    continue;
                }
                String splitName = "split_" + written + ".apk";
                long size = entry.getSize();
                try (OutputStream out = session.openWrite(splitName, 0, size >= 0 ? size : -1L)) {
                    copyStream(zip, out);
                    session.fsync(out);
                }
                written++;
            }
        }
        if (written == 0) {
            throw new IOException("Split archive contains no APK entries");
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[BUFFER_BYTES];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

    @SuppressWarnings("deprecation")
    private static String extractCertSha256(@Nullable PackageInfo info) {
        if (info == null) return "";
        Signature[] signers = null;
        SigningInfo signingInfo = info.signingInfo;
        if (signingInfo != null) {
            signers = signingInfo.hasMultipleSigners()
                    ? signingInfo.getApkContentsSigners()
                    : signingInfo.getSigningCertificateHistory();
        }
        if ((signers == null || signers.length == 0) && info.signatures != null) {
            signers = info.signatures;
        }
        if (signers == null || signers.length == 0 || signers[0] == null) return "";
        try {
            byte[] digest = sha256Digest().digest(signers[0].toByteArray());
            return toHex(digest);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static MessageDigest sha256Digest() throws IOException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 unavailable", e);
        }
    }

    static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            int v = b & 0xFF;
            if (v < 0x10) sb.append('0');
            sb.append(Integer.toHexString(v));
        }
        return sb.toString();
    }

    static void deleteQuietly(@Nullable File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
