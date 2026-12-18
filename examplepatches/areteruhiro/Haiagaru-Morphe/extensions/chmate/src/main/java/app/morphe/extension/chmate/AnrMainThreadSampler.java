package app.morphe.extension.chmate;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.AtomicFile;
import android.util.Log;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

/** Keeps a small local sample when the main looper stops acknowledging work. */
final class AnrMainThreadSampler {
    private static final long CHECK_MS = 1_000;
    private static final long STALL_MS = 4_000;
    private static final long REFRESH_MS = 15_000;
    private static final long MAX_BEFORE_EXIT_MS = 120_000;
    private static final int MAX_FILES = 8;
    private static final int FORMAT_VERSION = 1;
    private static final int MAX_STACK_CHARS = 8_000;
    private static boolean started;

    private final File directory;
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile boolean acknowledged = true;
    private final Runnable acknowledge = () -> acknowledged = true;
    private long postedAt;
    private long sampledAt;

    private AnrMainThreadSampler(File directory) {
        this.directory = directory;
    }

    static synchronized void start(Context context) {
        if (started || android.os.Build.VERSION.SDK_INT < 30
                || !context.getPackageName().equals(android.app.Application.getProcessName())) return;
        // Resolve private storage on the worker, before its first sample.
        Thread worker = new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
            new AnrMainThreadSampler(directory(context)).run();
        }, "Haiagaru-ANR-sampler");
        worker.start();
        started = true;
    }

    private void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                check();
                Thread.sleep(CHECK_MS);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException error) {
                Log.w("Haiagaru", "ANR sampler stopped", error);
                return;
            }
        }
    }

    private void check() {
        long now = SystemClock.uptimeMillis();
        if (acknowledged) {
            postedAt = now;
            sampledAt = 0;
            acknowledged = false;
            main.post(acknowledge);
            return;
        }
        long delay = now - postedAt;
        if (delay < STALL_MS || (sampledAt != 0 && now - sampledAt < REFRESH_MS)) return;
        sampledAt = now;
        long capturedAt = System.currentTimeMillis();
        Thread thread = main.getLooper().getThread();
        StackTraceElement[] frames = thread.getStackTrace();
        if (acknowledged || frames.length == 0) return;
        StringBuilder stack = new StringBuilder();
        for (StackTraceElement frame : frames) {
            String line = "    at " + frame + "\n";
            if (stack.length() + line.length() > MAX_STACK_CHARS) break;
            stack.append(line);
        }
        if (stack.length() == 0) return;
        try {
            save(new Sample(capturedAt, delay, stack.toString()));
        } catch (IOException error) {
            Log.w("Haiagaru", "Unable to save ANR main-thread sample", error);
        }
    }

    private void save(Sample sample) throws IOException {
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Cannot create sample directory");
        File base = new File(directory, Process.myPid() + ".sample");
        AtomicFile file = new AtomicFile(base);
        FileOutputStream stream = file.startWrite();
        try {
            DataOutputStream data = new DataOutputStream(stream);
            data.writeInt(FORMAT_VERSION);
            data.writeLong(sample.time);
            data.writeLong(sample.delay);
            data.writeUTF(sample.stack);
            file.finishWrite(stream);
        } catch (IOException | RuntimeException error) {
            file.failWrite(stream);
            throw error;
        }
        File[] older = directory.listFiles(entry -> entry.getName().endsWith(".sample") && !entry.equals(base));
        if (older == null || older.length < MAX_FILES) return;
        Arrays.sort(older, Comparator.comparingLong(File::lastModified).reversed());
        for (int i = MAX_FILES - 1; i < older.length; i++) new AtomicFile(older[i]).delete();
    }

    static Sample forExit(Context context, int pid, long exitTime) {
        if (pid <= 0 || pid == Process.myPid()) return null;
        AtomicFile file = new AtomicFile(new File(directory(context), pid + ".sample"));
        try (DataInputStream data = new DataInputStream(file.openRead())) {
            if (data.readInt() != FORMAT_VERSION) return null;
            long time = data.readLong();
            long delay = data.readLong();
            long beforeExit = exitTime - time;
            if (beforeExit < 0 || beforeExit > MAX_BEFORE_EXIT_MS || delay < STALL_MS) return null;
            return new Sample(time, delay, data.readUTF());
        } catch (IOException unavailable) {
            return null;
        }
    }

    private static File directory(Context context) {
        return new File(context.getNoBackupFilesDir(), "haiagaru-anr-samples");
    }

    static final class Sample {
        final long time;
        final long delay;
        final String stack;

        Sample(long time, long delay, String stack) {
            this.time = time;
            this.delay = delay;
            this.stack = stack;
        }
    }
}
