/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.hushtelegram.extension.shared.settings;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;

/**
 * Pause HushTelegram, and the safe mode that turns it on without being asked.
 *
 * <p>Whether a process runs paused is decided once, at the first context, before any hook reads
 * a setting. Paused, every setting that changes Telegram answers its unpatched value
 * ({@link Setting#get()}); saved values stay as they are and come back on the next start.
 *
 * <p>Three things pause a process: the Pause switch, safe mode, and a file named
 * {@value #MARKER_FILE_NAME} in Telegram's own folder under {@code Android/data}, for a phone that
 * can't reach the settings at all. Safe mode turns on after three starts in a row that crashed
 * within a minute. A start is recorded when the process begins and cleared once it has run for a
 * minute, so a record that is still there at the next start belonged to a process that died
 * young. Android 11 and newer say why it died, and only a crash, a native crash or a hang counts;
 * being swiped away or force-stopped does not. Older Android counts the crashes that reached the
 * Java uncaught-exception handler.
 *
 * <p>The Pause switch asks for Telegram's passcode while a lock stands behind it; the marker file and
 * safe mode can't, so those locks keep holding through them ({@link #pausedWithoutPasscode()}). The
 * handler also writes down which HushTelegram classes each crash went through, so a lock whose own
 * code is what keeps crashing can step aside without keeping the loop going.
 */
public final class HushTelegramPause {
    /** Why this process runs paused. */
    public enum Reason { NONE, SWITCH, CRASH_LOOP, MARKER_FILE }

    public static final String MARKER_FILE_NAME = "hushtelegram-safe-mode";
    static final String START_RECORD_NAME = "hushtelegram-start";
    static final String CRASH_STREAK_NAME = "hushtelegram-start-crashes";
    static final String CRASH_TRAIL_NAME = "hushtelegram-last-crash";
    static final String LOCKS_CRASHED_NAME = "hushtelegram-locks-crashed";
    static final long START_WINDOW_MS = 60_000L;
    static final int CRASHES_TO_SAFE_MODE = 3;
    private static final String CRASHED = "crashed";
    /** Added to the start record of a start that held the passcode locks through a pause. */
    private static final String KEPT = "kept";
    private static final String OWN_PACKAGE = "app.hushtelegram.extension.";
    private static final int MAX_TRAIL = 2048;

    private static final AtomicBoolean STARTED = new AtomicBoolean();
    private static final AtomicBoolean CRASH_MARKED = new AtomicBoolean();
    private static volatile Reason reason = Reason.NONE;
    private static volatile Set<String> lastCrash = Collections.emptySet();
    private static volatile boolean locksCrashed;
    private static volatile long startElapsed;
    @Nullable private static volatile File filesDir;
    @Nullable private static volatile Context appContext;

    /** Whether Android still holds this process in its crash state. Tests put an answer here. */
    interface CrashState {
        boolean stillCrashing();
    }

    static CrashState crashState = HushTelegramPause::inErrorState;

    /** Runs while the pause is being decided, so a test can see what a hook sees then. */
    @Nullable static volatile Runnable whileDecidingForTests;

    private HushTelegramPause() {
    }

    /** Runs at the first context of every process. Later calls do nothing. */
    public static void onProcessStart(Context context) {
        if (context == null || !STARTED.compareAndSet(false, true)) return;
        startElapsed = SystemClock.elapsedRealtime();
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        boolean main = false;
        try {
            File dir = context.getFilesDir();
            filesDir = dir;
            main = Utils.isMainProcess();
            if (main) countLastStart(context);
            lastCrash = readTrail(new File(dir, CRASH_TRAIL_NAME));
            locksCrashed = new File(dir, LOCKS_CRASHED_NAME).exists();
        } catch (RuntimeException failure) {
            // Never let the safety net be what stops Telegram from starting.
            Logger.printException(() -> "HushTelegram pause: could not read the last start", failure);
        }
        Runnable probe = whileDecidingForTests;
        if (probe != null) probe.run();
        reason = decide(context);
        Setting.setPausedForProcess(reason != Reason.NONE);
        if (reason != Reason.NONE) {
            Logger.printInfo(() -> "HushTelegram is paused for this start: " + reason);
        }
        if (main && pausedWithoutPasscode()) markKept();
    }

    /** Notes on this start's record that it holds the passcode locks, for the next start to judge. */
    private static void markKept() {
        File dir = filesDir;
        if (dir == null) return;
        File record = new File(dir, START_RECORD_NAME);
        String current = read(record);
        if (current != null && !current.contains(KEPT)) write(record, current.trim() + " " + KEPT);
    }

    public static Reason reason() {
        return reason;
    }

    /**
     * Whether this process runs paused without anyone giving a passcode: from the marker file, which
     * anyone with the unlocked phone and a cable can make, or from crash-loop safe mode. A lock that
     * only Telegram's passcode may lift holds through these, where the Pause switch asks for it.
     */
    public static boolean pausedWithoutPasscode() {
        Reason why = reason;
        return why == Reason.MARKER_FILE || why == Reason.CRASH_LOOP;
    }

    /**
     * Whether a start that ran paused without a passcode, and so held those locks, crashed in its
     * first minute. Until HushTelegram is turned back on, the locks then let go the way each can, so
     * they never keep a crash loop going.
     */
    public static boolean locksCrashedWhilePaused() {
        return locksCrashed;
    }

    /**
     * Whether the last crash went through any of [classes], HushTelegram's own classes by simple
     * name (a nested class counts as the one around it). A start that ran unpaused for a minute, or
     * turning HushTelegram back on, forgets it.
     */
    public static boolean lastCrashWentThrough(String... classes) {
        Set<String> trail = lastCrash;
        for (String name : classes) {
            if (trail.contains(name)) return true;
        }
        return false;
    }

    /** Writes down HushTelegram's classes [crash] went through, causes included, for the next start. */
    static void recordCrash(Throwable crash) {
        File dir = filesDir;
        if (dir == null) return;
        Set<String> names = new LinkedHashSet<>();
        Throwable at = crash;
        for (int depth = 0; at != null && depth < 8; depth++, at = at.getCause()) {
            StackTraceElement[] frames = at.getStackTrace();
            for (int i = 0; i < frames.length && i < 256; i++) {
                String type = frames[i].getClassName();
                if (!type.startsWith(OWN_PACKAGE)) continue;
                String simple = type.substring(type.lastIndexOf('.') + 1);
                int nested = simple.indexOf('$');
                names.add(nested < 0 ? simple : simple.substring(0, nested));
            }
        }
        StringBuilder text = new StringBuilder();
        for (String name : names) {
            if (text.length() + name.length() + 1 > MAX_TRAIL) break;
            text.append(name).append('\n');
        }
        write(new File(dir, CRASH_TRAIL_NAME), text.toString());
    }

    private static Set<String> readTrail(File file) {
        if (!file.exists()) return Collections.emptySet();
        byte[] buffer = new byte[MAX_TRAIL];
        try (FileInputStream in = new FileInputStream(file)) {
            int length = 0;
            int read;
            while (length < buffer.length && (read = in.read(buffer, length, buffer.length - length)) > 0) length += read;
            Set<String> names = new HashSet<>();
            for (String name : new String(buffer, 0, length, StandardCharsets.US_ASCII).split("\n")) {
                if (!name.trim().isEmpty()) names.add(name.trim());
            }
            return Collections.unmodifiableSet(names);
        } catch (IOException | RuntimeException unreadable) {
            return Collections.emptySet();
        }
    }

    /** Forgets the last crash and that the locks let go, once nothing calls for them any more. */
    private static void forgetCrashes(File dir) {
        //noinspection ResultOfMethodCallIgnored
        new File(dir, CRASH_TRAIL_NAME).delete();
        //noinspection ResultOfMethodCallIgnored
        new File(dir, LOCKS_CRASHED_NAME).delete();
    }

    /** The same answer every setting gives: this process runs paused. */
    public static boolean isPaused() {
        return Setting.isPaused();
    }

    /**
     * Turns the marker file, safe mode and the Pause switch off, and starts the crash count again.
     * The change applies from the next start. The two switches go in one commit and only once the
     * marker is gone, so a step that fails leaves the pause the person had rather than part of it.
     * The crash count is reset last: one that can't be only lets safe mode count on from where it was.
     *
     * @return why the next start still runs paused, read back from what was kept; NONE when it won't.
     */
    public static Reason turnBackOn(Context context) {
        File marker = markerFile(context);
        if (marker == null || !marker.exists() || marker.delete()) {
            Map<Setting<?>, Object> on = new HashMap<>();
            on.put(BaseSettings.SAFE_MODE, false);
            on.put(BaseSettings.PAUSED, false);
            try {
                Setting.saveAll(on);
                File dir = filesDir != null ? filesDir : context.getFilesDir();
                write(new File(dir, CRASH_STREAK_NAME), "0");
                forgetCrashes(dir);
            } catch (IOException | RuntimeException failure) {
                Logger.printException(() -> "HushTelegram pause: could not turn back on", failure);
            }
        }
        return decide(context);
    }

    /** The marker that pauses HushTelegram from outside the app, or null when there is no storage. */
    @Nullable
    public static File markerFile(Context context) {
        File dir = context.getExternalFilesDir(null);
        return dir == null ? null : new File(dir, MARKER_FILE_NAME);
    }

    /** Whether the next start runs paused, as things stand now. */
    public static boolean pausesNextStart(Context context) {
        return decide(context) != Reason.NONE;
    }

    static Reason decide(Context context) {
        File marker = markerFile(context);
        if (marker != null && marker.exists()) return Reason.MARKER_FILE;
        if (BaseSettings.SAFE_MODE.savedValue()) return Reason.CRASH_LOOP;
        if (BaseSettings.PAUSED.savedValue()) return Reason.SWITCH;
        return Reason.NONE;
    }

    /**
     * Reads the record the last start left, if it died before clearing it, adds it to the streak
     * of young crashes, and leaves a record for this start.
     */
    private static void countLastStart(Context context) {
        File dir = filesDir;
        if (dir == null) return;
        File record = new File(dir, START_RECORD_NAME);
        File streakFile = new File(dir, CRASH_STREAK_NAME);
        String last = read(record);
        if (last != null) {
            boolean crashedYoung = diedYoungFromACrash(context, last);
            if (crashedYoung && Arrays.asList(last.trim().split(" ")).contains(KEPT)) {
                write(new File(dir, LOCKS_CRASHED_NAME), "1");
                Logger.printInfo(() -> "HushTelegram pause: the last start held the locks and crashed young");
            }
            int streak = crashedYoung ? parseCount(read(streakFile)) + 1 : 0;
            if (streak >= CRASHES_TO_SAFE_MODE) {
                BaseSettings.SAFE_MODE.save(true);
                streak = 0;
                Logger.printInfo(() -> "HushTelegram safe mode: three starts in a row crashed within a minute");
            }
            write(streakFile, Integer.toString(streak));
        }
        write(record, Process.myPid() + " " + System.currentTimeMillis());
        installCrashMark();
        new Handler(Looper.getMainLooper()).postDelayed(HushTelegramPause::survivedTheStart, START_WINDOW_MS);
    }

    /**
     * A minute in, this start did not crash: the record goes and the streak ends.
     *
     * <p>A crash the handler marked can still be ending the process at this point. Android holds
     * a process that crashed again open behind its "keeps stopping" dialog, and a crash off the
     * main thread leaves this looper running meanwhile, so clearing the record here would forget
     * the crash. While Android still has the process in its crash state the record stays for the
     * next start to judge. An exception a later handler swallowed leaves no crash state, and
     * that start did survive.
     */
    static void survivedTheStart() {
        File dir = filesDir;
        if (dir == null) return;
        if (CRASH_MARKED.get() && crashState.stillCrashing()) return;
        //noinspection ResultOfMethodCallIgnored
        new File(dir, START_RECORD_NAME).delete();
        write(new File(dir, CRASH_STREAK_NAME), "0");
        // Paused, the locks may still be held back by the last crash; running whole for a minute, nothing is.
        if (reason == Reason.NONE) forgetCrashes(dir);
    }

    private static boolean inErrorState() {
        Context context = appContext;
        if (context == null) return false;
        try {
            ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.ProcessErrorStateInfo> errors =
                    manager == null ? null : manager.getProcessesInErrorState();
            if (errors == null) return false;
            int pid = Process.myPid();
            for (ActivityManager.ProcessErrorStateInfo error : errors) {
                if (error.pid == pid) return true;
            }
        } catch (RuntimeException unanswered) {
            Logger.printException(() -> "HushTelegram pause: could not ask for the crash state", unanswered);
        }
        return false;
    }

    static boolean diedYoungFromACrash(Context context, String record) {
        String[] parts = record.trim().split(" ");
        int pid;
        long started;
        try {
            pid = Integer.parseInt(parts[0]);
            started = parts.length > 1 ? Long.parseLong(parts[1]) : 0L;
        } catch (RuntimeException unreadable) {
            return false;
        }
        boolean markedByHandler = Arrays.asList(parts).subList(Math.min(2, parts.length), parts.length).contains(CRASHED);
        // Android 9 and 10 keep no exit reasons, so there only the handler's mark can say.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return markedByHandler;
        ApplicationExitInfo exit = firstExitSince(context, pid, started);
        if (exit != null) {
            int reason = exit.getReason();
            boolean crash = reason == ApplicationExitInfo.REASON_CRASH
                    || reason == ApplicationExitInfo.REASON_CRASH_NATIVE
                    || reason == ApplicationExitInfo.REASON_ANR;
            // Android writes a crash down when it is reported, before any "keeps stopping"
            // dialog holds the process open, so the first record since the start says when
            // the crash happened. A process that lived past the minute by the clock on the
            // wall, the device asleep or not, did not die young.
            return crash && exit.getTimestamp() - started <= START_WINDOW_MS;
        }
        return markedByHandler;
    }

    /**
     * The earliest exit Android recorded for the pid since the start, or null when there is
     * none. A record older than the start belonged to an earlier process that had the same pid.
     */
    @Nullable
    @RequiresApi(Build.VERSION_CODES.R)
    private static ApplicationExitInfo firstExitSince(Context context, int pid, long started) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) return null;
        List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(null, pid, 16);
        ApplicationExitInfo first = null;
        if (exits == null) return null;
        for (ApplicationExitInfo exit : exits) {
            if (exit.getPid() != pid || exit.getTimestamp() < started) continue;
            if (first == null || exit.getTimestamp() < first.getTimestamp()) first = exit;
        }
        return first;
    }

    /**
     * Marks the start record when an uncaught exception ends the process inside the first
     * minute, for Android before 11, which keeps no exit reasons. The handler only writes a
     * word to a file and hands the crash on.
     */
    private static void installCrashMark() {
        Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
        if (current instanceof CrashMark) return;
        Thread.setDefaultUncaughtExceptionHandler(new CrashMark(current));
    }

    static void markCrash() {
        File dir = filesDir;
        if (dir == null || SystemClock.elapsedRealtime() - startElapsed > START_WINDOW_MS) return;
        if (!CRASH_MARKED.compareAndSet(false, true)) return;
        File record = new File(dir, START_RECORD_NAME);
        String current = read(record);
        if (current != null && !current.trim().endsWith(CRASHED)) write(record, current.trim() + " " + CRASHED);
    }

    private static final class CrashMark implements Thread.UncaughtExceptionHandler {
        private final Thread.UncaughtExceptionHandler delegate;

        CrashMark(Thread.UncaughtExceptionHandler delegate) {
            this.delegate = delegate;
        }

        @Override
        public void uncaughtException(Thread thread, Throwable throwable) {
            try {
                markCrash();
            } catch (Throwable ignored) {
                // The crash belongs to the handler after this one.
            }
            try {
                recordCrash(throwable);
            } catch (Throwable ignored) {
                // Same: losing the trail only means the next start can't tell where it crashed.
            }
            if (delegate != null) delegate.uncaughtException(thread, throwable);
        }
    }

    static int parseCount(@Nullable String text) {
        if (text == null) return 0;
        try {
            return Math.max(0, Integer.parseInt(text.trim()));
        } catch (NumberFormatException unreadable) {
            return 0;
        }
    }

    @Nullable
    static String read(File file) {
        if (!file.exists()) return null;
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[64];
            int length = in.read(buffer);
            return length <= 0 ? "" : new String(buffer, 0, length, StandardCharsets.US_ASCII);
        } catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    static void write(File file, String text) {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(text.getBytes(StandardCharsets.US_ASCII));
        } catch (IOException | RuntimeException failure) {
            Logger.printException(() -> "HushTelegram pause: could not write " + file.getName(), failure);
        }
    }

    static void pauseForTests(Reason why) {
        reason = why;
        Setting.setPausedForProcess(why != Reason.NONE);
    }

    static void crashForTests(boolean locks, String... classes) {
        locksCrashed = locks;
        lastCrash = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(classes)));
    }

    static void resetForTests() {
        STARTED.set(false);
        CRASH_MARKED.set(false);
        reason = Reason.NONE;
        lastCrash = Collections.emptySet();
        locksCrashed = false;
        filesDir = null;
        appContext = null;
        crashState = HushTelegramPause::inErrorState;
        Setting.setPausedForProcess(false);
    }
}
