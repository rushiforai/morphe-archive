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
import java.nio.file.Files;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

final class DebugLogExport {
    private static final Duration LOG_WINDOW = Duration.ofMinutes(5);
    private static final Pattern LOG_TIME = Pattern.compile("^\\s*(\\d+\\.\\d+)\\s+\\d+\\s+\\d+\\s+[VDIWEFAS]\\s");

    private DebugLogExport() {}

    static File capture(Context context, Instant end) throws IOException, InterruptedException {
        Instant start = end.minus(LOG_WINDOW);
        File archive = File.createTempFile("maps-debug-", ".zip", context.getCacheDir());
        try {
            try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
                zip.putNextEntry(new ZipEntry("logcat.txt"));
                int entries = writeLogcat(context, zip, start, end);
                zip.closeEntry();

                zip.putNextEntry(new ZipEntry("metadata.txt"));
                String metadata = "Package: " + context.getPackageName()
                        + "\nAndroid: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                        + "\nDevice: " + Build.MANUFACTURER + " " + Build.MODEL
                        + "\nWindow start (UTC): " + start
                        + "\nWindow end (UTC): " + end
                        + "\nLog entries: " + entries + "\n";
                zip.write(metadata.getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            return archive;
        } catch (IOException | InterruptedException | RuntimeException e) {
            archive.delete();
            throw e;
        }
    }

    static boolean hasLogs(File archive) throws IOException {
        try (ZipFile zip = new ZipFile(archive)) {
            ZipEntry logs = zip.getEntry("logcat.txt");
            return logs != null && logs.getSize() > 0;
        }
    }

    private static int writeLogcat(Context context, ZipOutputStream zip, Instant start, Instant end)
            throws IOException, InterruptedException {
        String since = String.format(Locale.ROOT, "%d.%03d", start.getEpochSecond(), start.getNano() / 1_000_000);
        List<String> command = logcatCommand("all");
        command.addAll(Arrays.asList("-t", since));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            command.add("--uid=" + android.os.Process.myUid());
        } else if (context.checkSelfPermission(Manifest.permission.READ_LOGS) == PackageManager.PERMISSION_GRANTED) {
            command.add("--pid=" + android.os.Process.myPid());
        }
        File dump = File.createTempFile("maps-logcat-", ".txt", context.getCacheDir());
        try {
            IOException firstFailure = null;
            try {
                dumpLogcat(command, dump);
            } catch (IOException e) {
                firstFailure = e;
            }
            if (firstFailure == null) {
                int entries = writeWindow(dump, zip, start, end);
                if (entries > 0) return entries;
            }

            // Some logcat builds reject an option or return nothing for an epoch start time.
            // Read the available buffer for this process and apply the same time window locally.
            List<String> fallback = logcatCommand("main,system,events,crash");
            fallback.add("-d");
            fallback.add("--pid=" + android.os.Process.myPid());
            try {
                dumpLogcat(fallback, dump);
            } catch (IOException e) {
                if (firstFailure != null) e.addSuppressed(firstFailure);
                throw e;
            }
            return writeWindow(dump, zip, start, end);
        } finally {
            dump.delete();
        }
    }

    private static List<String> logcatCommand(String buffers) {
        return new ArrayList<>(Arrays.asList("/system/bin/logcat", "-b", buffers,
                "-v", "threadtime", "-v", "epoch", "-v", "usec"));
    }

    private static void dumpLogcat(List<String> command, File dump) throws IOException, InterruptedException {
        command.add("*:V");
        Process logcat = new ProcessBuilder(command).redirectError(new File("/dev/null")).redirectOutput(dump).start();
        try {
            if (!logcat.waitFor(10, TimeUnit.SECONDS)) throw new IOException("Timed out reading logcat");
            int status = logcat.exitValue();
            if (status != 0) throw new IOException("logcat exited with status " + status);
        } finally {
            logcat.destroyForcibly();
        }
    }

    private static int writeWindow(File dump, ZipOutputStream zip, Instant start, Instant end) throws IOException {
        double first = start.toEpochMilli() / 1000.0;
        double last = end.toEpochMilli() / 1000.0;
        int entries = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(dump.toPath()), StandardCharsets.UTF_8))) {
            String line;
            boolean inWindow = false;
            while ((line = reader.readLine()) != null) {
                Matcher timestamp = LOG_TIME.matcher(line);
                if (timestamp.find()) {
                    double seconds = Double.parseDouble(timestamp.group(1));
                    inWindow = seconds >= first && seconds <= last;
                    if (inWindow) entries++;
                } else if (line.startsWith("--------- ")) {
                    inWindow = false;
                }
                if (inWindow) zip.write((line + "\n").getBytes(StandardCharsets.UTF_8));
            }
        }
        return entries;
    }
}
