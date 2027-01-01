package app.voidhack.extension.applemusic.diagnostics;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

final class DiagnosticsStore {
    private static final String RECORD = "=== ";
    private static final int CRASH_LIMIT = 128 * 1024;
    private static final int DEBUG_LIMIT = 256 * 1024;
    private final File root;
    private final ArrayDeque<String> recent = new ArrayDeque<>();
    private final Object debugLock = new Object();
    private volatile int generation;
    private final ThreadPoolExecutor writer = new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(128), task -> {
                Thread worker = new Thread(task, "Nich87 logs");
                worker.setDaemon(true);
                return worker;
            }, new ThreadPoolExecutor.DiscardOldestPolicy());

    DiagnosticsStore(File rootDir) {
        root = rootDir;
    }

    void log(char level, String tag, String message, boolean verbose) {
        if (!verbose && level != 'W' && level != 'E') return;
        int current = generation;
        String line = new Date() + " " + level + "/" + tag + ": " + message + "\n";
        String safe = LogSanitizer.sanitizeText(line);
        String entry = safe.length() <= 8192 ? safe : safe.substring(0, 8192) + "…\n";
        if (!verbose) {
            synchronized (recent) {
                if (current != generation) return;
                if (recent.size() == 200) recent.removeFirst();
                recent.addLast(entry);
            }
            return;
        }
        writer.execute(() -> {
            synchronized (debugLock) {
                if (current != generation) return;
                try {
                    append("debug", entry, DEBUG_LIMIT);
                } catch (IOException | RuntimeException ignored) {}
            }
        });
    }

    void emergencyWrite(Thread thread, Throwable error) {
        try {
            recordCrash(System.currentTimeMillis(), "Uncaught Java exception on " + thread.getName()
                    + "\n" + LogSanitizer.formatThrowable(error));
        } catch (Throwable ignored) {
            // Never interfere with the application's fatal exception handler.
        }
    }

    synchronized void recordCrash(long timestamp, String text) throws IOException {
        append("crashes", RECORD + new Date(timestamp) + " ===\n" + LogSanitizer.sanitizeText(text) + "\n\n",
                CRASH_LIMIT);
    }

    private void append(String name, String text, int limit) throws IOException {
        root.mkdirs();
        File active = new File(root, name + ".log");
        File previous = new File(root, name + ".prev.log");
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > limit) {
            int end = limit - 1;
            while ((bytes[end] & 0xc0) == 0x80) end--;
            bytes = Arrays.copyOf(bytes, end + 1);
            bytes[end] = '\n';
        }
        if (active.length() + bytes.length > limit && !active.renameTo(previous)) {
            throw new IOException("Log rotation failed");
        }
        try (FileOutputStream stream = new FileOutputStream(active, true)) {
            stream.write(bytes);
        }
    }

    private String read(String name, int limit) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (String suffix : new String[]{".prev.log", ".log"}) {
            File file = new File(root, name + suffix);
            if (!file.isFile()) continue;
            try (FileInputStream input = new FileInputStream(file)) {
                int remaining = limit;
                while (remaining > 0) {
                    int count = input.read(buffer, 0, Math.min(remaining, buffer.length));
                    if (count < 0) break;
                    result.write(buffer, 0, count);
                    remaining -= count;
                }
            }
        }
        return result.toString("UTF-8");
    }

    synchronized String crashes() throws IOException {
        return read("crashes", CRASH_LIMIT);
    }

    int crashCount() throws IOException {
        String text = crashes();
        int count = text.startsWith(RECORD) ? 1 : 0;
        for (int index = 0; (index = text.indexOf("\n" + RECORD, index)) >= 0; index++) count++;
        return count;
    }

    String debugLogs() throws IOException {
        StringBuilder result = new StringBuilder();
        synchronized (debugLock) {
            result.append(read("debug", DEBUG_LIMIT));
        }
        String[] snapshot;
        synchronized (recent) {
            snapshot = recent.toArray(new String[0]);
        }
        for (String line : snapshot) result.append(line);
        return result.toString();
    }

    String report(String version) throws IOException {
        return LogSanitizer.sanitizeText(version + "\n=== Crashes & process exits ===\n" + crashes()
                + "\n=== Patch logs ===\n" + debugLogs());
    }

    private Properties exitState() throws IOException {
        Properties state = new Properties();
        File file = new File(root, "exit_state.properties");
        if (file.isFile()) {
            try (FileInputStream input = new FileInputStream(file)) {
                state.load(input);
            }
        }
        return state;
    }

    private void saveState(Properties state) throws IOException {
        root.mkdirs();
        File temp = new File(root, "exit_state.tmp");
        try (FileOutputStream output = new FileOutputStream(temp)) {
            state.store(output, null);
        }
        if (!temp.renameTo(new File(root, "exit_state.properties"))) throw new IOException("Exit state write failed");
    }

    private static boolean accept(Properties state, long time, int pid, int reason) {
        return time > Long.parseLong(state.getProperty("clearedBeforeMillis", "0"))
                && !state.containsKey(time + ":" + pid + ":" + reason);
    }

    synchronized boolean needsExit(long time, int pid, int reason) throws IOException {
        return accept(exitState(), time, pid, reason);
    }

    synchronized void recordExit(long time, int pid, int reason, String text) throws IOException {
        Properties state = exitState();
        // The user may have cleared the log while the trace was being read.
        if (!accept(state, time, pid, reason)) return;
        recordCrash(time, text);
        state.setProperty(time + ":" + pid + ":" + reason, Long.toString(time));
        if (state.size() > 128) {
            long oldest = time;
            for (String key : state.stringPropertyNames()) {
                if (!key.equals("clearedBeforeMillis")) oldest = Math.min(oldest, Long.parseLong(state.getProperty(key)));
            }
            advanceCursor(state, oldest);
        }
        saveState(state);
    }

    private static void advanceCursor(Properties state, long time) {
        for (String key : state.stringPropertyNames()) {
            if (Long.parseLong(state.getProperty(key)) <= time) state.remove(key);
        }
        state.setProperty("clearedBeforeMillis", Long.toString(time));
    }

    synchronized void ignoreExitsThrough(long time) throws IOException {
        Properties state = exitState();
        advanceCursor(state, Math.max(time, Long.parseLong(state.getProperty("clearedBeforeMillis", "0"))));
        saveState(state);
    }

    private void delete(String name) throws IOException {
        for (String suffix : new String[]{".prev.log", ".log"}) {
            File file = new File(root, name + suffix);
            if (file.exists() && !file.delete()) throw new IOException("Log deletion failed");
        }
    }

    synchronized void clearCrashes(long nowMillis) throws IOException {
        ignoreExitsThrough(nowMillis);
        delete("crashes");
    }

    void clearDebugLogs() throws IOException {
        synchronized (debugLock) {
            generation++;
            synchronized (recent) {
                recent.clear();
            }
            delete("debug");
        }
    }

    void clearAll(long nowMillis) throws IOException {
        clearCrashes(nowMillis);
        clearDebugLogs();
    }
}
