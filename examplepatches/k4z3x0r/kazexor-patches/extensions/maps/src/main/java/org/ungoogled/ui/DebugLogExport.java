package org.ungoogled.ui;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Captures the last 60 seconds of Maps' own UID logcat buffer (redacted and byte-capped)
 * into a temporary ZIP archive for user-initiated export via Android's Storage Access Framework
 * (ACTION_CREATE_DOCUMENT).
 * Ported from ShindouAris/morphe-patches-google-maps (GPL-3.0).
 */
final class DebugLogExport {
    static final int MAX_LOGCAT_BYTES = 4 * 1024 * 1024;
    private static final long LOGCAT_TIMEOUT_SEC = 10L;
    private static final String ARCHIVE_PREFIX = "maps-debug-";
    private static final String ARCHIVE_SUFFIX = ".zip";

    private static final Pattern LOG_TIME = Pattern.compile("^\\s*(\\d+\\.\\d+)\\s+\\d+\\s+\\d+\\s+[VDIWEFAS]\\s");
    private static final Pattern BEARER_PATTERN = Pattern.compile("(?i)(Bearer\\s+)[A-Za-z0-9._\\-~+/=]{8,}");
    private static final Pattern GOOGLE_API_KEY_PATTERN = Pattern.compile("AIza[0-9A-Za-z_\\-]{20,}");
    private static final Pattern QUERY_SECRET_PATTERN = Pattern.compile(
            "(?i)(\\b(?:access_token|id_token|refresh_token|oauth_token|api_key|apikey|token|auth|cookie|session)\\s*[=:]\\s*)[^&\\s\"'\\],;}{]+");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Pattern COORDS_PATTERN = Pattern.compile("(?<![\\d.])(-?\\d{1,3}\\.\\d{5,})\\s*,\\s*(-?\\d{1,3}\\.\\d{5,})(?![\\d.])");

    private DebugLogExport() {}

    static File capture(Context context, long endMillis) throws IOException, InterruptedException {
        File cacheDir = context.getCacheDir();
        sweepStaleArchives(cacheDir);
        long startMillis = Math.max(0L, endMillis - 60_000L);
        File archive = File.createTempFile(ARCHIVE_PREFIX, ARCHIVE_SUFFIX, cacheDir);
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.putNextEntry(new ZipEntry("logcat.txt"));
                writeLogcat(context, zip, startMillis, endMillis);
                zip.closeEntry();

                zip.putNextEntry(new ZipEntry("metadata.txt"));
                String metadata = "Package: " + context.getPackageName()
                        + "\nAndroid: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                        + "\nDevice: " + Build.MANUFACTURER + " " + Build.MODEL
                        + "\nWindow start (UTC): " + formatUtc(startMillis)
                        + "\nWindow end (UTC): " + formatUtc(endMillis) + "\n";
                zip.write(metadata.getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            return archive;
        } catch (IOException | InterruptedException | RuntimeException e) {
            archive.delete();
            throw e;
        }
    }

    static void sweepStaleArchives(File cacheDir) {
        if (cacheDir == null || !cacheDir.isDirectory()) return;
        File[] files = cacheDir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f != null && f.isFile()) {
                String name = f.getName();
                if (name.startsWith(ARCHIVE_PREFIX) && name.endsWith(ARCHIVE_SUFFIX)) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
    }

    static String redactSensitiveLine(String line) {
        if (line == null || line.isEmpty()) return "";
        String out = BEARER_PATTERN.matcher(line).replaceAll("$1[REDACTED]");
        out = GOOGLE_API_KEY_PATTERN.matcher(out).replaceAll("[REDACTED_API_KEY]");
        out = QUERY_SECRET_PATTERN.matcher(out).replaceAll("$1[REDACTED]");
        out = EMAIL_PATTERN.matcher(out).replaceAll("[REDACTED_EMAIL]");
        out = COORDS_PATTERN.matcher(out).replaceAll("[REDACTED_COORDS]");
        return out;
    }

    static String formatUtc(long epochMillis) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        return fmt.format(new Date(epochMillis));
    }

    static boolean isWithinWindow(String line, double firstSeconds, double lastSeconds, boolean previousState) {
        if (line == null) return false;
        Matcher timestamp = LOG_TIME.matcher(line);
        if (timestamp.find()) {
            double seconds = Double.parseDouble(timestamp.group(1));
            return seconds >= firstSeconds && seconds <= lastSeconds;
        }
        if (line.startsWith("--------- ")) {
            return false;
        }
        return previousState;
    }

    private static void writeLogcat(Context context, ZipOutputStream zip, long startMillis, long endMillis)
            throws IOException, InterruptedException {
        long startSec = startMillis / 1000L;
        long startMs = startMillis % 1000L;
        String since = String.format(Locale.ROOT, "%d.%03d", startSec, startMs);
        List<String> command = new ArrayList<>(Arrays.asList("/system/bin/logcat", "-b", "all", "-t", since,
                "-v", "threadtime", "-v", "epoch", "-v", "usec"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            command.add("--uid=" + android.os.Process.myUid());
        } else if (context.checkSelfPermission(Manifest.permission.READ_LOGS) == PackageManager.PERMISSION_GRANTED) {
            command.add("--pid=" + android.os.Process.myPid());
        }
        command.add("*:V");
        Process logcat = new ProcessBuilder(command).redirectErrorStream(true).start();
        double first = startMillis / 1000.0;
        double last = endMillis / 1000.0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(logcat.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean inWindow = false;
            boolean truncated = false;
            int bytesWritten = 0;
            while ((line = reader.readLine()) != null) {
                inWindow = isWithinWindow(line, first, last, inWindow);
                if (inWindow) {
                    byte[] payload = (redactSensitiveLine(line) + "\n").getBytes(StandardCharsets.UTF_8);
                    if (bytesWritten + payload.length > MAX_LOGCAT_BYTES) {
                        byte[] marker = "\n[TRUNCATED: 4 MB log cap reached]\n".getBytes(StandardCharsets.UTF_8);
                        zip.write(marker);
                        truncated = true;
                        break;
                    }
                    zip.write(payload);
                    bytesWritten += payload.length;
                }
            }
            if (!truncated) {
                if (!logcat.waitFor(LOGCAT_TIMEOUT_SEC, TimeUnit.SECONDS)) {
                    logcat.destroyForcibly();
                    throw new IOException("logcat timed out after " + LOGCAT_TIMEOUT_SEC + "s");
                }
                int status = logcat.exitValue();
                if (status != 0 && bytesWritten == 0) throw new IOException("logcat exited with status " + status);
            }
        } finally {
            logcat.destroyForcibly();
        }
    }
}
