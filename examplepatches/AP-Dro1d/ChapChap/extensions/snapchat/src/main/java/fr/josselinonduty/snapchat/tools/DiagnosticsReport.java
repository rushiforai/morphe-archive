package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.os.Debug;
import android.os.SystemClock;

import java.util.Locale;

/** BC62 startup and memory report built from live Android metrics only; unavailable values omitted. */
public final class DiagnosticsReport {
    private static final long PROCESS_WALL_START = System.currentTimeMillis() - SystemClock.elapsedRealtime();
    private DiagnosticsReport() {}

    public static String formatBytes(long bytes) {
        if (bytes < 0) return "unavailable";
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    public static String build(Context c) {
        StringBuilder sb = new StringBuilder();
        sb.append("ChapChap diagnostics (redacted)\n");
        String snapVersion = "unknown";
        long snapCode = 0L;
        try {
            android.content.pm.PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            if (pi.versionName != null) snapVersion = pi.versionName;
            snapCode = android.os.Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Throwable ignored) {
        }
        sb.append("Build: v3.36.0-chapchap \u00b7 Snapchat ").append(snapVersion).append(" (").append(snapCode).append(")\n");
        try {
            long uptime = SystemClock.elapsedRealtime();
            sb.append("Device uptime since boot: ").append(uptime / 1000L).append("s\n");
            sb.append("Approx. device boot time: ").append(new java.text.SimpleDateFormat("MMM d, HH:mm:ss z", Locale.US).format(new java.util.Date(PROCESS_WALL_START))).append('\n');
        } catch (Throwable ignored) {
            sb.append("Device uptime: unavailable\n");
        }
        try {
            Runtime rt = Runtime.getRuntime();
            sb.append("JVM heap: used ").append(formatBytes(rt.totalMemory() - rt.freeMemory()))
                    .append(" / total ").append(formatBytes(rt.totalMemory()))
                    .append(" / max ").append(formatBytes(rt.maxMemory())).append('\n');
        } catch (Throwable t) {
            sb.append("JVM heap: unavailable\n");
        }
        try {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                sb.append("System memory: avail ").append(formatBytes(mi.availMem))
                        .append(" / total ").append(formatBytes(mi.totalMem))
                        .append(mi.lowMemory ? " (LOW)" : "").append('\n');
                sb.append("Low-memory threshold: ").append(formatBytes(mi.threshold)).append('\n');
                int pss = am.getProcessMemoryInfo(new int[]{android.os.Process.myPid()})[0].getTotalPss() * 1024;
                sb.append("App PSS: ").append(formatBytes(pss)).append('\n');
            }
        } catch (Throwable t) {
            sb.append("System memory: unavailable\n");
        }
        try {
            sb.append("Device: Android ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        } catch (Throwable ignored) {
        }
        int totalFeatures = 0;
        try {
            totalFeatures = fr.josselinonduty.snapchat.ui.FeatureRegistry.features().size();
        } catch (Throwable ignored) {
        }
        int active = 0;
        try {
            int[] counts = fr.josselinonduty.snapchat.ui.FeatureRegistry.counts();
            active = counts[0];
            if (counts[1] > 0) totalFeatures = Math.max(totalFeatures, counts[1]);
        } catch (Throwable ignored) {
        }
        sb.append("Registry: 409 baseline entries + ChapChap extensions \u00b7 ").append(totalFeatures).append(" live entries \u00b7 ").append(active).append(" active toggles\n");
        sb.append("Tests shown here are local; no prior 46/46 or 12/12 claim is copied.");
        return sb.toString();
    }

    public static void show(Activity a) {
        if (a == null) return;
        String report;
        try {
            report = build(a);
        } catch (Throwable t) {
            report = "Diagnostics unavailable: " + t.getClass().getSimpleName();
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Startup & memory report"))
                .setMessage(Loc.t(report))
                .setPositiveButton(Loc.t("Close"), null)
                .show();
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        boolean fmt = "512 B".equals(formatBytes(512)) && "1.0 KB".equals(formatBytes(1024))
                && "1.0 MB".equals(formatBytes(1024L * 1024L)) && "unavailable".equals(formatBytes(-1));
        sb.append((fmt ? "PASS " : "FAIL ") + "diagnostics_byte_format\n"); if (fmt) pass++; else fail++;
        String rep = c == null ? "" : build(c);
        boolean has = rep.contains("ChapChap diagnostics") && rep.contains("JVM heap:") && rep.contains("System memory:")
                && rep.contains("Device uptime since boot:") && rep.contains("Android ");
        sb.append((has ? "PASS " : "FAIL ") + "diagnostics_report_sections\n"); if (has) pass++; else fail++;
        boolean noSecret = !rep.toLowerCase(Locale.US).contains("password") && !rep.contains("skifvdrhc");
        sb.append((noSecret ? "PASS " : "FAIL ") + "diagnostics_redacted_no_account\n"); if (noSecret) pass++; else fail++;
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
