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
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

final class DebugLogExport {
    private static final Pattern LOG_TIME = Pattern.compile("^\\s*(\\d+\\.\\d+)\\s+\\d+\\s+\\d+\\s+[VDIWEFAS]\\s");

    private DebugLogExport() {}

    static File capture(Context context, Instant end) throws IOException, InterruptedException {
        Instant start = end.minusSeconds(60);
        File archive = File.createTempFile("maps-debug-", ".zip", context.getCacheDir());
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.putNextEntry(new ZipEntry("logcat.txt"));
                writeLogcat(context, zip, start, end);
                zip.closeEntry();

                zip.putNextEntry(new ZipEntry("metadata.txt"));
                String metadata = "Package: " + context.getPackageName()
                        + "\nAndroid: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                        + "\nDevice: " + Build.MANUFACTURER + " " + Build.MODEL
                        + "\nWindow start (UTC): " + start
                        + "\nWindow end (UTC): " + end + "\n";
                zip.write(metadata.getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            return archive;
        } catch (IOException | InterruptedException | RuntimeException e) {
            archive.delete();
            throw e;
        }
    }

    private static void writeLogcat(Context context, ZipOutputStream zip, Instant start, Instant end)
            throws IOException, InterruptedException {
        String since = String.format(Locale.ROOT, "%d.%03d", start.getEpochSecond(), start.getNano() / 1_000_000);
        List<String> command = new ArrayList<>(Arrays.asList("/system/bin/logcat", "-b", "all", "-t", since,
                "-v", "threadtime", "-v", "epoch", "-v", "usec"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            command.add("--uid=" + android.os.Process.myUid());
        } else if (context.checkSelfPermission(Manifest.permission.READ_LOGS) == PackageManager.PERMISSION_GRANTED) {
            // Older logcat versions filter by PID, and logd already filters ordinary apps by UID.
            command.add("--pid=" + android.os.Process.myPid());
        }
        command.add("*:V");
        Process logcat = new ProcessBuilder(command).redirectErrorStream(true).start();
        double first = start.toEpochMilli() / 1000.0;
        double last = end.toEpochMilli() / 1000.0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(logcat.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean inWindow = false;
            while ((line = reader.readLine()) != null) {
                Matcher timestamp = LOG_TIME.matcher(line);
                if (timestamp.find()) {
                    double seconds = Double.parseDouble(timestamp.group(1));
                    inWindow = seconds >= first && seconds <= last;
                } else if (line.startsWith("--------- ")) {
                    inWindow = false;
                }
                if (inWindow) zip.write((line + "\n").getBytes(StandardCharsets.UTF_8));
            }
            int status = logcat.waitFor();
            if (status != 0) throw new IOException("logcat exited with status " + status);
        } finally {
            logcat.destroy();
        }
    }
}
