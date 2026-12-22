package app.morphe.extension.chmate;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Android ANR traces and exit reports, imported on next startup without blocking main. */
final class AnrLogs {
    private static final int TRACE_LIMIT = 1024 * 1024;
    private static final int MAIN_SECTION_LIMIT = 8_000;
    private static final Pattern PROCESS_START = Pattern.compile("(?m)^----- pid (\\d+) at [^\\r\\n]*");
    private static final Pattern SECTION_END = Pattern.compile("(?m)^(?:\"|----- ).*");
    private static final Pattern MAIN_HEADER = Pattern.compile("(?m)^\"main\"(?:[ \\t][^\\r\\n]*)?\\r?$");
    private static final Pattern JAVA_FRAME = Pattern.compile("(?m)^[ \\t]+at[ \\t]+\\S+");

    static void collect(Context context) {
        if (Build.VERSION.SDK_INT < 30
                || !context.getPackageName().equals(android.app.Application.getProcessName())) return;
        new Thread(() -> read(context), "Haiagaru-ANR-log").start();
    }

    private static void read(Context context) {
        try {
            ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return;
            SharedPreferences saved = context.getSharedPreferences("haiagaru-anr-log", 0);
            List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(context.getPackageName(), 0, 32);
            Set<String> done = new HashSet<>(saved.getStringSet("recorded", Collections.emptySet()));
            for (ApplicationExitInfo exit : exits) {
                int reason = exit.getReason();
                if (reason != ApplicationExitInfo.REASON_ANR
                        && reason != ApplicationExitInfo.REASON_USER_REQUESTED) continue;
                String key = exit.getTimestamp() + ":" + exit.getPid() + ":" + exit.getProcessName();
                if (done.contains(key)) continue;
                String trace;
                try (InputStream input = exit.getTraceInputStream()) {
                    trace = input == null ? "" : readTrace(input);
                } catch (IOException | RuntimeException unavailable) {
                    trace = "";
                }
                if (!isAnrExit(reason, trace, exit.getPid())) continue;
                boolean confirmedExit = reason == ApplicationExitInfo.REASON_ANR;
                StringBuilder report = new StringBuilder("Haiagaru ANR log\nType: ");
                report.append(confirmedExit ? "Android confirmed ANR exit" : "Android retained ANR trace after user exit")
                        .append('\n');
                try {
                    report.append("Installed version at collection: ").append(context.getPackageManager()
                            .getPackageInfo(context.getPackageName(), 0).versionName).append('\n');
                } catch (Exception ignored) {}
                report.append(Haiagaru.logVersionLines(context));
                report.append("Time: ").append(formatTime(exit.getTimestamp())).append("\nPackage: ").append(context.getPackageName())
                        .append("\nProcess: ").append(exit.getProcessName()).append("\nPID: ").append(exit.getPid())
                        .append("\nAndroid: ").append(Build.VERSION.RELEASE).append("\nDevice: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                        .append("\nDescription: ").append(exit.getDescription()).append("\nRecorded on next startup; this is not a Java exception.\n\n");
                String main = mainSection(trace, exit.getPid());
                boolean hasJavaFrames = hasJavaFrames(main);
                AnrMainThreadSampler.Sample sample = confirmedExit && !hasJavaFrames
                        && context.getPackageName().equals(exit.getProcessName())
                        ? AnrMainThreadSampler.forExit(context, exit.getPid(), exit.getTimestamp()) : null;
                appendTrace(report, trace, main, hasJavaFrames, sample);
                Haiagaru.writeReportLog(context, "ANR", exit.getTimestamp(),
                        "chmate-anr-" + exit.getTimestamp() + "-" + exit.getPid() + ".txt", report.toString());
                done.add(key);
            }
            if (done.size() > 128) {
                ArrayList<String> keys = new ArrayList<>(done);
                Collections.sort(keys);
                done = new HashSet<>(keys.subList(keys.size() - 128, keys.size()));
            }
            saved.edit().putStringSet("recorded", done).apply();
        } catch (Exception error) {
            android.util.Log.w("Haiagaru", "Unable to collect ANR exit logs", error);
        } finally {
            CrashReportDelivery.flush(context);
        }
    }

    private static String readTrace(InputStream input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while (bytes.size() < TRACE_LIMIT
                && (count = input.read(buffer, 0, Math.min(buffer.length, TRACE_LIMIT - bytes.size()))) != -1) {
            bytes.write(buffer, 0, count);
        }
        String trace = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        return bytes.size() == TRACE_LIMIT ? trace + "\n[Trace limited to 1 MiB]\n" : trace;
    }

    static void appendTrace(StringBuilder report, String trace, int pid, AnrMainThreadSampler.Sample sample) {
        String main = mainSection(trace, pid);
        appendTrace(report, trace, main, hasJavaFrames(main), sample);
    }

    static boolean isAnrExit(int reason, String trace, int pid) {
        if (reason == ApplicationExitInfo.REASON_ANR) return true;
        // Android may attach a prior ANR trace to a later user-requested exit.
        // An ordinary force-stop or a trace for a different process is not an ANR report.
        return reason == ApplicationExitInfo.REASON_USER_REQUESTED && pid > 0
                && PROCESS_START.matcher(trace).find() && !mainSection(trace, pid).isEmpty();
    }

    private static boolean hasJavaFrames(String main) {
        return !main.isEmpty() && JAVA_FRAME.matcher(main).find();
    }

    private static void appendTrace(StringBuilder report, String trace, String main,
                                    boolean hasJavaFrames, AnrMainThreadSampler.Sample sample) {
        if (!main.isEmpty()) {
            report.append("Main-thread stack (Android ANR trace):\n").append(main).append("\n\n");
        }
        if (!hasJavaFrames && sample != null) {
            report.append("Main-thread stack (Haiagaru sample during a stall):\n")
                    .append("Sample time: ").append(formatTime(sample.time))
                    .append("\nMain looper delay at sample: ").append(sample.delay).append(" ms\n")
                    .append(sample.stack).append('\n');
        } else if (!hasJavaFrames) {
            report.append("Main-thread Java stack unavailable.\n\n");
        }
        if (!trace.isEmpty()) report.append("Full Android ANR trace:\n").append(trace);
        else report.append("Android ANR trace unavailable.\n");
    }

    private static String mainSection(String trace, int pid) {
        Matcher process = PROCESS_START.matcher(trace);
        int start = 0, end = trace.length();
        if (process.find()) {
            String expected = Integer.toString(pid);
            while (!expected.equals(process.group(1))) {
                if (!process.find()) return "";
            }
            start = process.end();
            if (process.find()) end = process.start();
        }
        Matcher header = MAIN_HEADER.matcher(trace).region(start, end);
        if (!header.find()) return "";
        Matcher next = SECTION_END.matcher(trace).region(header.end(), end);
        if (next.find()) end = next.start();
        end = Math.min(end, header.start() + MAIN_SECTION_LIMIT);
        if (end < trace.length() && end > header.start() && Character.isHighSurrogate(trace.charAt(end - 1))) end--;
        return trace.substring(header.start(), end).trim();
    }

    private static String formatTime(long timestamp) {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).format(new Date(timestamp));
    }

    private AnrLogs() {}
}
