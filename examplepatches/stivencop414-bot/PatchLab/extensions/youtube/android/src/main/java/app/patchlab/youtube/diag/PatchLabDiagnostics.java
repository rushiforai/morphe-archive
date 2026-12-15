package app.patchlab.youtube.diag;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Debug;
import android.util.Log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Locale;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.audio.AudioEngine;
import app.patchlab.youtube.downloads.DownloadsEngine;
import app.patchlab.youtube.feed.SmartFeedEngine;
import app.patchlab.youtube.perf.PerformanceEngine;
import app.patchlab.youtube.promo.PromoBlocker;
import app.patchlab.youtube.ryd.RydEngine;

/**
 * PatchLab Crash Diagnostics & Runtime Telemetry.
 *
 * - Installs a non-intrusive UncaughtExceptionHandler wrapper that persists sanitized
 *   crash traces locally, identifies related PatchLab modules when present, and redacts
 *   all credentials/tokens/emails before storing.
 * - Provides live memory/runtime/patch diagnostic snapshots for the About & Diagnostics screen.
 */
public final class PatchLabDiagnostics {
    private static final String TAG = "PatchLab-Diag";
    private static final String DIAG_PREFS = "patchlab_diagnostics";
    private static volatile boolean installed = false;

    private PatchLabDiagnostics() {}

    public static synchronized void install(final Context ctx) {
        if (installed || ctx == null) return;
        installed = true;
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    recordCrash(app, t, e);
                } catch (Throwable ignored) {
                }
                if (prev != null) {
                    prev.uncaughtException(t, e);
                }
            }
        });
        Log.i(TAG, "PatchLabDiagnostics installed (bundle=" + PatchLabPrefs.BUNDLE_VERSION + ")");
    }

    private static void recordCrash(Context ctx, Thread thread, Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String raw = sw.toString();
        String module = identifyPatchLabModule(raw);
        String sanitized = sanitize(raw);
        if (sanitized.length() > 3000) sanitized = sanitized.substring(0, 3000);
        SharedPreferences sp = ctx.getSharedPreferences(DIAG_PREFS, Context.MODE_PRIVATE);
        int count = sp.getInt("crash_count", 0) + 1;
        sp.edit()
                .putInt("crash_count", count)
                .putLong("last_crash_ts", System.currentTimeMillis())
                .putString("last_crash_thread", thread != null ? thread.getName() : "unknown")
                .putString("last_crash_module", module)
                .putString("last_crash_trace", sanitized)
                .apply();
    }

    public static String identifyPatchLabModule(String stack) {
        if (stack == null) return "none";
        if (stack.contains("app.patchlab.youtube.ryd")) return "Return YouTube Dislike";
        if (stack.contains("app.patchlab.youtube.downloads")) return "Downloads Engine";
        if (stack.contains("app.patchlab.youtube.perf")) return "Performance Engine";
        if (stack.contains("app.patchlab.youtube.player")) return "Advanced Player";
        if (stack.contains("app.patchlab.youtube.audio")) return "Advanced Audio Engine";
        if (stack.contains("app.patchlab.youtube.feed")) return "Smart Feed";
        if (stack.contains("app.patchlab.settings")) return "PatchLab Settings";
        if (stack.contains("app.patchlab.sponsorblock")) return "SponsorBlock";
        if (stack.contains("app.patchlab.video")) return "Spoof Video Streams";
        if (stack.contains("app.patchlab.ads")) return "Ad Blocker";
        if (stack.contains("app.patchlab.shorts")) return "Shorts Blocker";
        return "YouTube Core / External";
    }

    public static String sanitize(String input) {
        if (input == null) return "";
        String s = input;
        s = s.replaceAll("(?i)(bearer\\s+)[A-Za-z0-9._\\-+/=]{8,}", "$1[REDACTED]");
        s = s.replaceAll("(?i)(api[_-]?key\\s*[:=]\\s*)[A-Za-z0-9._\\-]{8,}", "$1[REDACTED]");
        s = s.replaceAll("(?i)(AIza[0-9A-Za-z_\\-]{20,}|sk-[A-Za-z0-9_\\-]{16,})", "[REDACTED_KEY]");
        s = s.replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "[REDACTED_EMAIL]");
        return s;
    }

    public static String buildDiagnosticReport(Context ctx) {
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long maxMb = rt.maxMemory() / (1024L * 1024L);
        long nativeMb = Debug.getNativeHeapAllocatedSize() / (1024L * 1024L);
        List<String> patches = PatchLabPrefs.getInstalledPatches();

        SharedPreferences sp = ctx != null ? ctx.getSharedPreferences(DIAG_PREFS, Context.MODE_PRIVATE) : null;
        int crashes = sp != null ? sp.getInt("crash_count", 0) : 0;
        String noneLabel = PatchLabPrefs.tr("Ninguno", "None");
        String lastMod = sp != null ? sp.getString("last_crash_module", noneLabel) : noneLabel;
        if ("Ninguno".equals(lastMod) || "none".equalsIgnoreCase(lastMod)) lastMod = noneLabel;

        StringBuilder sb = new StringBuilder();
        sb.append("PatchLab Bundle: v").append(PatchLabPrefs.BUNDLE_VERSION).append('\n');
        sb.append("YouTube: ").append(PatchLabPrefs.getHostAppVersion(ctx)).append('\n');
        sb.append("Android SDK: ").append(Build.VERSION.SDK_INT)
                .append(" (").append(Build.VERSION.RELEASE).append(", ").append(Build.SUPPORTED_ABIS[0]).append(")\n");
        sb.append(PatchLabPrefs.tr("Dispositivo: ", "Device: "))
                .append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        sb.append(PatchLabPrefs.tr("Memoria JVM: ", "JVM Memory: "))
                .append(usedMb).append(" / ").append(maxMb)
                .append(PatchLabPrefs.tr(" MB | Nativa: ", " MB | Native: "))
                .append(nativeMb).append(" MB\n");
        sb.append(PatchLabPrefs.tr("Perfil rendimiento: ", "Performance profile: ")).append(PatchLabPrefs.getPerfProfile())
                .append(PatchLabPrefs.tr(" | Red: ", " | Network: ")).append(PerformanceEngine.getConnectionLabel())
                .append(PatchLabPrefs.tr(" | RAM clase: ", " | RAM class: ")).append(PerformanceEngine.getMemoryClassMb()).append(" MB")
                .append(PatchLabPrefs.tr(" | Caché HTTP: ", " | HTTP Cache: ")).append(PerformanceEngine.getActiveHttpDiskCacheMb()).append(" MB")
                .append(PatchLabPrefs.tr(" | QUIC ads bloq.: ", " | QUIC ads blocked: ")).append(PerformanceEngine.getBlockedQuicHints())
                .append(PatchLabPrefs.tr(" | Telemetría omitida: ", " | Telemetry skipped: ")).append(PerformanceEngine.getTelemetryListenersSkipped())
                .append(" | TrimMem: ").append(PerformanceEngine.getTrimEventsHandled()).append('\n');
        sb.append("Audio: ").append(AudioEngine.getAudioRouteSummary(ctx)).append('\n');
        sb.append(PatchLabPrefs.tr("RYD caché: ", "RYD cache: ")).append(RydEngine.getCacheSize()).append(" videos\n");
        sb.append(PatchLabPrefs.tr("Descargas: ", "Downloads: ")).append(DownloadsEngine.getActiveCount())
                .append(PatchLabPrefs.tr(" activas, ", " active, "))
                .append(DownloadsEngine.getCompletedCount())
                .append(PatchLabPrefs.tr(" completadas (", " completed ("))
                .append(PatchLabPrefs.getDownloadsParallelThreads()).append("x)\n");
        sb.append(PatchLabPrefs.tr("Promos/Premium bloqueadas: ", "Promos/Premium blocked: "))
                .append(PromoBlocker.getBlockedCount()).append('\n');
        sb.append(PatchLabPrefs.tr("Smart Feed filtrados: ", "Smart Feed filtered: "))
                .append(SmartFeedEngine.getFilteredCount()).append('\n');
        sb.append(PatchLabPrefs.tr("Parches activos (", "Active patches ("))
                .append(patches.size()).append("): ").append(patches.toString()).append('\n');
        sb.append(PatchLabPrefs.tr("Crashes registrados: ", "Recorded crashes: ")).append(crashes)
                .append(PatchLabPrefs.tr(" | Último módulo: ", " | Last module: ")).append(lastMod).append('\n');
        return sb.toString();
    }

    public static String getLastCrashTrace(Context ctx) {
        String emptyMsg = PatchLabPrefs.tr("Sin errores registrados.", "No crashes recorded.");
        if (ctx == null) return emptyMsg;
        SharedPreferences sp = ctx.getSharedPreferences(DIAG_PREFS, Context.MODE_PRIVATE);
        String trace = sp.getString("last_crash_trace", "");
        return trace.isEmpty() ? emptyMsg : trace;
    }

    public static void clearCrashLogs(Context ctx) {
        if (ctx != null) {
            ctx.getSharedPreferences(DIAG_PREFS, Context.MODE_PRIVATE).edit().clear().apply();
        }
    }

    private static volatile long lastPlaybackDebugLogMs = 0L;

    /**
     * Emits sanitized /videoplayback query flags (no IP/signature) when PatchLab debug logging is on.
     */
    public static void logVideoPlaybackIfDebug(String url) {
        if (url == null || !PatchLabPrefs.isEnabled("debug_logging", false)) return;
        long now = android.os.SystemClock.elapsedRealtime();
        if (now - lastPlaybackDebugLogMs < 2000L) return;
        lastPlaybackDebugLogMs = now;
        try {
            android.net.Uri u = android.net.Uri.parse(url);
            Log.i("PatchLab-Spoof", "videoplayback c=" + u.getQueryParameter("c")
                    + " itag=" + u.getQueryParameter("itag")
                    + " pcm2=" + u.getQueryParameter("pcm2")
                    + " epbp=" + u.getQueryParameter("epbp")
                    + " ump=" + u.getQueryParameter("ump")
                    + " rn=" + u.getQueryParameter("rn")
                    + " range=" + u.getQueryParameter("range"));
        } catch (Throwable ignored) {
        }
    }
}