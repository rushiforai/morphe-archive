/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.reddit;

import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.system.Os;
import android.system.OsConstants;
import android.util.AtomicFile;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Records what the main thread is doing while it hangs or keeps a CPU core busy. The samples are kept
 * across restarts, as a hung app usually has to be closed before a report can be saved.
 */
final class CpuStallWatchdog {
    private static final String TAG = "MixCpuStall";
    private static final String HISTORY = "cpu-stalls.txt";
    private static final long INTERVAL_MS = 2_000;
    private static final long STALL_MS = 2_500;
    private static final int MAIN_CPU_PERCENT = 65;
    /** Busy samples in a row before one is recorded, so opening a screen isn't. */
    private static final int BUSY_SAMPLES = 2;
    private static final long REPEAT_MS = 60_000;
    private static final int BURST_SAMPLES = 3;
    private static final int MAX_SAMPLES = 12;
    private static final int MAX_FRAMES = 60;
    private static final String SEPARATOR = "\n--\n";

    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(
            task -> new Thread(task, TAG));
    private final Handler main = new Handler(Looper.getMainLooper());
    private final File mainStat = new File("/proc/self/task/" + Process.myPid() + "/stat");
    private final long ticksPerSecond = Os.sysconf(OsConstants._SC_CLK_TCK);
    private final File directory;
    private volatile long acknowledged;
    private final Runnable acknowledge = () -> acknowledged = SystemClock.uptimeMillis();
    // The rest is only used on the worker.
    private long posted;
    private long previousUptime;
    private long previousProcessCpu;
    private long previousMainCpu;
    private long previousGc;
    private long since;
    private long nextBurst;
    private int samples;
    private int busy;

    private CpuStallWatchdog(File directory) {
        this.directory = directory;
    }

    static CpuStallWatchdog start(File directory) {
        CpuStallWatchdog watchdog = new CpuStallWatchdog(directory);
        watchdog.worker.scheduleWithFixedDelay(watchdog::sample, 0, INTERVAL_MS, TimeUnit.MILLISECONDS);
        return watchdog;
    }

    void stop() {
        worker.shutdownNow();
        main.removeCallbacks(acknowledge);
    }

    private void sample() {
        long now = SystemClock.uptimeMillis();
        long elapsed = now - previousUptime;
        long processCpu = Process.getElapsedCpuTime();
        long mainCpu = mainCpuMillis();
        long gc = gcMillis();
        // Android freezes apps in the background, which holds up this thread too and isn't a hang.
        boolean frozen = elapsed > 2 * INTERVAL_MS;
        long lag = !frozen && posted > acknowledged ? now - posted : 0;
        if (frozen || posted <= acknowledged) {
            main.removeCallbacks(acknowledge);
            posted = now;
            main.post(acknowledge);
        }
        if (!frozen) {
            int mainPercent = percent(mainCpu, previousMainCpu, elapsed);
            busy = mainPercent >= MAIN_CPU_PERCENT ? busy + 1 : 0;
            if (lag >= STALL_MS || busy >= BUSY_SAMPLES) {
                if (since == 0) since = now - Math.max(lag, busy * INTERVAL_MS);
                if (now >= nextBurst) {
                    nextBurst = now + REPEAT_MS;
                    samples = BURST_SAMPLES;
                }
                if (samples > 0) {
                    samples--;
                    record("lasted=" + (now - since) + "ms mainLag=" + lag + "ms mainCpu=" + mainPercent + "% processCpu="
                            + percent(processCpu, previousProcessCpu, elapsed) + "% gc="
                            + (gc < 0 || previousGc < 0 ? -1 : gc - previousGc) + "ms");
                }
            } else if (busy == 0 && lag == 0) {
                since = 0;
                samples = 0;
            }
        }
        previousUptime = now;
        previousProcessCpu = processCpu;
        previousMainCpu = mainCpu;
        previousGc = gc;
    }

    private static int percent(long total, long previous, long elapsed) {
        return total < 0 || previous < 0 || elapsed <= 0 ? -1 : (int) (100 * (total - previous) / elapsed);
    }

    private long mainCpuMillis() {
        try (BufferedReader reader = new BufferedReader(new FileReader(mainStat))) {
            // The fields after the thread's name, which can hold spaces. User and system time are the 12th and 13th.
            String stat = reader.readLine();
            String[] fields = stat.substring(stat.lastIndexOf(')') + 2).split(" ");
            return (Long.parseLong(fields[11]) + Long.parseLong(fields[12])) * 1000 / ticksPerSecond;
        } catch (IOException | RuntimeException error) {
            return -1;
        }
    }

    private static long gcMillis() {
        String time = Debug.getRuntimeStat("art.gc.gc-time");
        return time == null ? -1 : Long.parseLong(time);
    }

    private void record(String state) {
        StackTraceElement[] stack = main.getLooper().getThread().getStackTrace();
        StringBuilder entry = new StringBuilder(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT)
                .format(new Date())).append(' ').append(state).append('\n');
        for (int i = 0; i < Math.min(MAX_FRAMES, stack.length); i++) {
            entry.append("  at ").append(stack[i].getClassName()).append('.').append(stack[i].getMethodName())
                    .append(':').append(stack[i].getLineNumber()).append('\n');
        }
        Log.w(TAG, state);
        synchronized (CpuStallWatchdog.class) {
            if (!directory.isDirectory() && !directory.mkdirs()) return;
            String[] old = saved(directory).split(SEPARATOR);
            StringBuilder text = new StringBuilder();
            for (int i = Math.max(0, old.length - MAX_SAMPLES + 1); i < old.length; i++) {
                if (!old[i].isEmpty()) text.append(old[i]).append(SEPARATOR);
            }
            text.append(entry);
            AtomicFile history = history(directory);
            FileOutputStream output = null;
            try {
                output = history.startWrite();
                output.write(text.toString().getBytes(StandardCharsets.UTF_8));
                history.finishWrite(output);
            } catch (IOException error) {
                history.failWrite(output);
            }
        }
    }

    private static AtomicFile history(File directory) {
        return new AtomicFile(new File(directory, HISTORY));
    }

    /** The samples kept, oldest first, or an empty text. */
    static synchronized String saved(File directory) {
        try {
            return new String(history(directory).readFully(), StandardCharsets.UTF_8);
        } catch (IOException none) {
            return "";
        }
    }

    static synchronized void clear(File directory) {
        history(directory).delete();
    }
}
