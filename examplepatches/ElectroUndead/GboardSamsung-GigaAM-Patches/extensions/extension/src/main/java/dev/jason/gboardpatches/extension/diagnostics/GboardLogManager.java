package dev.jason.gboardpatches.extension.diagnostics;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Process;
import android.provider.MediaStore;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardSamsungHapticsEngine;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettings;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardWhatsNewSheet;
import dev.jason.gboardpatches.extension.shiftcase.GboardShiftCaseSettings;
import dev.jason.gboardpatches.extension.toprownumberhints.GboardTopRowNumberHintsSettings;

/**
 * Lightweight, Direct-Boot-safe diagnostic logger and crash capture manager.
 * Logging is OFF by default and only records patch events when explicitly enabled by the user.
 */
public final class GboardLogManager {
    public static final String PREF_KEY_LOG_ENABLED = "pref_diagnostics_log_enabled";
    private static final String LOG_TAG = "GboardSamsung";
    private static final String DOWNLOAD_SUBDIR = "GboardSamsung-logs";
    private static final String LAST_CRASH_FILE = "gboard_last_crash.txt";
    private static final int MAX_EVENTS = 1500;
    private static final int MAX_LOGCAT_LINES = 4000;
    private static final int MAX_SUMMARY_ITEMS = 35;
    private static final int MAX_SHARE_CHARS = 100_000;

    private static final Object LOCK = new Object();
    private static final ArrayDeque<EventEntry> EVENTS = new ArrayDeque<EventEntry>(MAX_EVENTS);
    private static volatile boolean cachedEnabled = false;
    private static volatile boolean enabledLoaded = false;
    private static volatile boolean crashHandlerInstalled = false;

    private static final class EventEntry {
        final String level;
        final String tag;
        final String message;
        final String firstTime;
        String lastTime;
        int count;

        EventEntry(String level, String tag, String message, String time) {
            this.level = level;
            this.tag = tag;
            this.message = message;
            this.firstTime = time;
            this.lastTime = time;
            this.count = 1;
        }

        String format() {
            if (count <= 1) {
                return firstTime + " " + level + "/" + tag + ": " + message;
            }
            return firstTime + ".." + lastTime + " " + level + "/" + tag
                    + ": " + message + " (x" + count + ")";
        }
    }

    private GboardLogManager() {
    }

    public static boolean isEnabled() {
        return cachedEnabled;
    }

    public static boolean isEnabled(Context context) {
        if (enabledLoaded) {
            return cachedEnabled;
        }
        if (context == null) {
            return cachedEnabled;
        }
        if (!GboardPatchesSettings.isUserUnlocked(context)) {
            return false;
        }
        boolean value = GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> prefs.getBoolean(PREF_KEY_LOG_ENABLED, false),
                false);
        cachedEnabled = value;
        enabledLoaded = true;
        return value;
    }

    public static boolean setEnabled(Context context, boolean enabled) {
        cachedEnabled = enabled;
        enabledLoaded = true;
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            boolean ok = prefs.edit().putBoolean(PREF_KEY_LOG_ENABLED, enabled).commit();
            if (enabled) {
                log("Diag", "Verbose diagnostics logging enabled");
            }
            return ok;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Installs a chained uncaught exception handler once per process. */
    public static void installCrashHandler(Context context) {
        if (crashHandlerInstalled || context == null) {
            return;
        }
        synchronized (LOCK) {
            if (crashHandlerInstalled) {
                return;
            }
            Context app = context.getApplicationContext();
            Context safeContext = app != null ? app : context;
            Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                try {
                    recordCrash(safeContext, thread, throwable);
                } catch (Throwable ignored) {
                    // Never mask the original crash.
                }
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
            crashHandlerInstalled = true;
        }
    }

    public static void log(String tag, String message) {
        if (!cachedEnabled) {
            return;
        }
        String t = safeTag(tag);
        String msg = message == null ? "" : message;
        boolean emittedNew = addEvent("I", t, msg);
        if (emittedNew) {
            try {
                Log.i(LOG_TAG, "[" + t + "] " + msg);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void logWarn(String tag, String message) {
        if (!cachedEnabled) {
            return;
        }
        String t = safeTag(tag);
        String msg = message == null ? "" : message;
        addEvent("W", t, msg);
        try {
            Log.w(LOG_TAG, "[" + t + "] " + msg);
        } catch (Throwable ignored) {
        }
    }

    public static void logError(String tag, String message, Throwable throwable) {
        if (!cachedEnabled && throwable == null) {
            return;
        }
        String t = safeTag(tag);
        String details = message == null ? "" : message;
        if (throwable != null) {
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            details = details.isEmpty() ? sw.toString() : details + "\n" + sw;
        }
        addEvent("E", t, details);
        try {
            Log.e(LOG_TAG, "[" + t + "] " + details);
        } catch (Throwable ignored) {
        }
    }

    public static String readLastCrash(Context context) {
        if (context == null || !GboardPatchesSettings.isUserUnlocked(context)) {
            return "";
        }
        File file = lastCrashFile(context);
        if (file == null || !file.isFile()) {
            return "";
        }
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[(int) Math.min(file.length(), 128 * 1024)];
            int read = in.read(buf);
            return read <= 0 ? "" : new String(buf, 0, read, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void clearLogs(Context context) {
        synchronized (LOCK) {
            EVENTS.clear();
        }
        if (context != null && GboardPatchesSettings.isUserUnlocked(context)) {
            try {
                File file = lastCrashFile(context);
                if (file != null && file.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            java.lang.Process process = Runtime.getRuntime().exec(new String[]{"logcat", "-c"});
            process.waitFor();
        } catch (Throwable ignored) {
        }
    }

    public static String buildFullLogReport(Context context) {
        StringBuilder sb = new StringBuilder(32 * 1024);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        sb.append("=== GboardSamsung Diagnostic Log ===\n");
        sb.append("Time: ").append(sdf.format(new Date())).append('\n');
        sb.append("Patches version: ").append(GboardWhatsNewSheet.getCurrentPatchesVersion()).append('\n');
        sb.append("Build version: ").append(dev.jason.gboardpatches.extension.BuildConfig.PATCH_VERSION).append('\n');
        sb.append("Gboard base: ").append(GboardWhatsNewSheet.getGboardBaseVersion()).append('\n');
        if (context != null) {
            sb.append("Package: ").append(context.getPackageName()).append('\n');
            sb.append("Verbose logging enabled: ").append(isEnabled(context)).append('\n');
        }
        sb.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Build: ").append(Build.DISPLAY).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ')
                .append(Build.MODEL).append(" (").append(Build.DEVICE).append(")\n");
        sb.append("Locale: ").append(Locale.getDefault().toLanguageTag()).append('\n');
        if (context != null) {
            try {
                boolean osDark = (context.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                sb.append("OS dark mode: ").append(osDark).append('\n');
            } catch (Throwable ignored) {
            }
        }
        sb.append("PID: ").append(Process.myPid()).append("\n\n");

        appendConfigSnapshot(sb, context);

        sb.append("--- Patch Events (").append(eventCount()).append(" unique entries, deduped) ---\n");
        synchronized (LOCK) {
            if (EVENTS.isEmpty()) {
                sb.append("(none recorded yet; enable verbose logging to capture events)\n");
            } else {
                for (EventEntry entry : EVENTS) {
                    sb.append(entry.format()).append('\n');
                }
            }
        }

        sb.append("\n--- Last Crash Report ---\n");
        String crash = readLastCrash(context);
        if (crash.isEmpty()) {
            sb.append("(none)\n");
        } else {
            sb.append(crash).append('\n');
        }

        sb.append("\n--- Crash Buffer (logcat -b crash) ---\n");
        String crashBuffer = captureCrashBuffer();
        if (crashBuffer.isEmpty()) {
            sb.append("(empty)\n");
        } else {
            sb.append(crashBuffer);
        }

        String rawLogcat = captureLogcat();
        appendLogcatAnomalySummary(sb, rawLogcat);
        sb.append("\n--- Process Logcat (tail ").append(MAX_LOGCAT_LINES).append(") ---\n");
        sb.append(rawLogcat);
        return sb.toString();
    }

    private static void appendConfigSnapshot(StringBuilder sb, Context context) {
        sb.append("--- Active Mode & Conflict Check ---\n");
        if (context == null) {
            sb.append("(no context)\n\n");
            return;
        }
        try {
            boolean liquid = GboardLiquidGlassSettings.isEnabled(context);
            boolean tilt = GboardPatchesSettings.readRuntimeSetting(
                    context, GboardLiquidGlassSettings::readTiltLightEnabled, false);
            boolean liquidPopupOpacityEnabled = GboardPatchesSettings.readRuntimeSetting(
                    context, GboardLiquidGlassSettings::readPopupOpacityEnabled, false);
            int liquidPopupOpacity = GboardPatchesSettings.readRuntimeSetting(
                    context, GboardLiquidGlassSettings::readPopupOpacity, 95);
            boolean frosted = GboardPatchesSettings.readRuntimeSetting(
                    context, GboardFrostedGlassSettings::readEnabled, false);
            boolean amoled = GboardPatchesSettings.readRuntimeSetting(
                    context, GboardFrostedGlassSettings::readAmoledBlackEnabled, false);
            boolean keyFx = GboardKeyEffectsSettings.isEffectsMasterEnabled(context);
            boolean customSound = GboardKeyEffectsSettings.isCustomSoundEnabled(context);
            String activePack = GboardKeyEffectsSettings.getActiveSoundPack(context);
            boolean deleteHoldSound = GboardKeyEffectsSettings.isDeleteHoldSoundEnabled(context);
            boolean deleteHoldHaptic = GboardKeyEffectsSettings.isDeleteHoldHapticEnabled(context);
            int hapticsProfile = GboardSamsungHapticsEngine.getProfile(context);
            boolean deleteAccent = GboardSamsungHapticsEngine.isDeleteAccentEnabled(context);
            boolean cursorSwipeHaptic = GboardSamsungHapticsEngine.isCursorSwipeHapticEnabled(context);
            boolean shiftCase = GboardShiftCaseSettings.readEnabled(context);
            String shiftCaseMode = GboardShiftCaseSettings.readMode(context);
            boolean shiftCaseSelOnly = GboardShiftCaseSettings.readSelectionOnly(context);
            boolean topRowNumHints = GboardPatchesSettings.readRuntimeSetting(
                    context,
                    prefs -> prefs.getBoolean(GboardTopRowNumberHintsSettings.PREF_KEY_ENABLED, false),
                    false);
            boolean secondToolbar = GboardPatchesSettings.readRuntimeSetting(
                    context,
                    prefs -> prefs.getBoolean(GboardSecondToolbarConfig.PREF_KEY_ENABLED, false),
                    false);
            boolean customTheme = GboardPatchesSettings.readRuntimeSetting(
                    context,
                    prefs -> prefs.getBoolean("pref_custom_theme_enabled", false),
                    false);

            sb.append("liquidGlass=").append(liquid)
                    .append(" tiltLight=").append(tilt)
                    .append(" liquidPopupOpacityEnabled=").append(liquidPopupOpacityEnabled)
                    .append(" liquidPopupOpacity=").append(liquidPopupOpacity)
                    .append(" frostedGlass=").append(frosted)
                    .append(" amoledBlack=").append(amoled).append('\n');
            sb.append("keyEffects=").append(keyFx)
                    .append(" customSound=").append(customSound)
                    .append(" activeSoundPack=").append(activePack == null ? "" : activePack)
                    .append(" deleteHoldSound=").append(deleteHoldSound)
                    .append(" deleteHoldHaptic=").append(deleteHoldHaptic).append('\n');
            sb.append("samsungHapticsProfile=").append(hapticsProfile)
                    .append(" deleteAccent=").append(deleteAccent)
                    .append(" cursorSwipeHaptic=").append(cursorSwipeHaptic).append('\n');
            sb.append("shiftCase=").append(shiftCase)
                    .append(" mode=").append(shiftCaseMode)
                    .append(" selectionOnly=").append(shiftCaseSelOnly)
                    .append(" hideTopRowNumHints=").append(topRowNumHints)
                    .append(" secondToolbar=").append(secondToolbar)
                    .append(" customTheme=").append(customTheme).append('\n');

            int activeVisualModes = (liquid ? 1 : 0) + (frosted ? 1 : 0) + (amoled ? 1 : 0);
            if (activeVisualModes > 1) {
                sb.append("[ANOMALY] Multiple visual modes enabled simultaneously! ")
                        .append("liquid=").append(liquid)
                        .append(" frosted=").append(frosted)
                        .append(" amoled=").append(amoled).append('\n');
            } else {
                sb.append("visualModeConflict=none\n");
            }
        } catch (Throwable error) {
            sb.append("(failed to read config snapshot: ").append(error.getMessage()).append(")\n");
        }
        sb.append('\n');
    }

    private static void appendLogcatAnomalySummary(StringBuilder sb, String rawLogcat) {
        sb.append("\n--- Logcat Error & Warning Summary ---\n");
        if (rawLogcat == null || rawLogcat.isEmpty()) {
            sb.append("(empty)\n");
            return;
        }
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        int errTotal = 0;
        int warnTotal = 0;
        String[] lines = rawLogcat.split("\n");
        for (String line : lines) {
            boolean isErr = line.contains(" E/") || line.contains(" F/") || line.contains(" A/");
            boolean isWarn = line.contains(" W/");
            if (!isErr && !isWarn) {
                continue;
            }
            if (isErr) errTotal++;
            if (isWarn) warnTotal++;
            int start = line.indexOf(isErr ? " E/" : " W/");
            if (start < 0) start = line.indexOf(isErr ? " F/" : " A/");
            String key = start >= 0 ? line.substring(start + 1) : line;
            if (key.length() > 160) key = key.substring(0, 160);
            Integer prev = counts.get(key);
            counts.put(key, prev == null ? 1 : prev + 1);
        }
        sb.append("Total E/F/A: ").append(errTotal).append(" | Total W: ").append(warnTotal).append('\n');
        List<Map.Entry<String, Integer>> sorted = new ArrayList<Map.Entry<String, Integer>>(counts.entrySet());
        Collections.sort(sorted, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        int shown = 0;
        for (Map.Entry<String, Integer> e : sorted) {
            if (shown >= MAX_SUMMARY_ITEMS) break;
            sb.append("  ").append(e.getValue()).append("x ").append(e.getKey()).append('\n');
            shown++;
        }
    }

    /**
     * Saves the full diagnostic report to Download/GboardSamsung-logs/ using MediaStore on
     * Android 10+ (no storage permission required) and direct file I/O on Android 9 and below.
     *
     * @return display path on success, or null on failure
     */
    public static String saveLogToDownloads(Context context) {
        if (context == null) {
            return null;
        }
        String content = buildFullLogReport(context);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        String fileName = "gboardsamsung-log-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                + ".txt";
        String relativeDir = Environment.DIRECTORY_DOWNLOADS + "/" + DOWNLOAD_SUBDIR;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);

                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    return null;
                }
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) {
                        return null;
                    }
                    out.write(bytes);
                    out.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(uri, done, null, null);
                return "Download/" + DOWNLOAD_SUBDIR + "/" + fileName;
            } catch (Throwable error) {
                logError("Diag", "MediaStore save failed", error);
                return null;
            }
        }

        try {
            File dir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    DOWNLOAD_SUBDIR);
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            File outFile = new File(dir, fileName);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(bytes);
                out.flush();
            }
            return "Download/" + DOWNLOAD_SUBDIR + "/" + fileName;
        } catch (Throwable error) {
            logError("Diag", "Legacy save failed", error);
            return null;
        }
    }

    public static void shareText(Context context, String chooserTitle, String text) {
        if (context == null || text == null) {
            return;
        }
        String payload = text;
        if (payload.length() > MAX_SHARE_CHARS) {
            payload = "[...truncated to last " + MAX_SHARE_CHARS + " chars...]\n"
                    + payload.substring(payload.length() - MAX_SHARE_CHARS);
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "GboardSamsung Log "
                + GboardWhatsNewSheet.getCurrentPatchesVersion());
        send.putExtra(Intent.EXTRA_TEXT, payload);
        Intent chooser = Intent.createChooser(send, chooserTitle);
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(chooser);
    }

    private static void recordCrash(Context context, Thread thread, Throwable throwable) {
        if (!GboardPatchesSettings.isUserUnlocked(context)) {
            return;
        }
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        pw.println("Time: " + sdf.format(new Date()));
        pw.println("Patches version: " + GboardWhatsNewSheet.getCurrentPatchesVersion());
        pw.println("Gboard base: " + GboardWhatsNewSheet.getGboardBaseVersion());
        pw.println("Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        pw.println("Device: " + Build.MANUFACTURER + " " + Build.MODEL);
        pw.println("Thread: " + (thread == null ? "unknown" : thread.getName()));
        pw.println();
        if (throwable != null) {
            throwable.printStackTrace(pw);
        }
        pw.flush();
        File file = lastCrashFile(context);
        if (file == null) {
            return;
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(sw.toString().getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (Throwable ignored) {
            // Never mask the original crash.
        }
    }

    private static File lastCrashFile(Context context) {
        try {
            File dir = context.getFilesDir();
            return dir == null ? null : new File(dir, LAST_CRASH_FILE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String captureLogcat() {
        StringBuilder sb = new StringBuilder();
        java.lang.Process process = null;
        try {
            String[] cmd = new String[]{
                    "logcat", "-d", "-v", "time",
                    "--pid=" + Process.myPid(),
                    "-t", String.valueOf(MAX_LOGCAT_LINES)
            };
            process = Runtime.getRuntime().exec(cmd);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            process.waitFor();
        } catch (Throwable error) {
            sb.append("(failed to read logcat: ").append(error.getMessage()).append(")\n");
        } finally {
            if (process != null) {
                try {
                    process.destroy();
                } catch (Throwable ignored) {
                }
            }
        }
        return sb.toString();
    }

    private static String captureCrashBuffer() {
        StringBuilder sb = new StringBuilder();
        java.lang.Process process = null;
        try {
            String[] cmd = new String[]{
                    "logcat", "-d", "-b", "crash", "-v", "time", "-t", "200"
            };
            process = Runtime.getRuntime().exec(cmd);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            process.waitFor();
        } catch (Throwable error) {
            sb.append("(failed to read crash buffer: ").append(error.getMessage()).append(")\n");
        } finally {
            if (process != null) {
                try {
                    process.destroy();
                } catch (Throwable ignored) {
                }
            }
        }
        return sb.toString();
    }

    /** Returns true if a new entry was appended (false when collapsed into the previous entry). */
    private static boolean addEvent(String level, String tag, String message) {
        String now = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
        synchronized (LOCK) {
            EventEntry last = EVENTS.peekLast();
            if (last != null
                    && last.level.equals(level)
                    && last.tag.equals(tag)
                    && last.message.equals(message)) {
                last.count++;
                last.lastTime = now;
                return false;
            }
            if (EVENTS.size() >= MAX_EVENTS) {
                EVENTS.removeFirst();
            }
            EVENTS.addLast(new EventEntry(level, tag, message, now));
            return true;
        }
    }

    private static int eventCount() {
        synchronized (LOCK) {
            return EVENTS.size();
        }
    }

    private static String safeTag(String tag) {
        return tag == null || tag.isEmpty() ? "Patch" : tag;
    }
}
