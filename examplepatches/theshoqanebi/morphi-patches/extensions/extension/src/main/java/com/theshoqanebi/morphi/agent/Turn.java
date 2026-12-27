package com.theshoqanebi.morphi.agent;

import android.os.FileObserver;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;

/**
 * Lets only one process of the app serve at a time. The woken agent goes
 * first, because only it can stop the app. The kernel drops the locks of a
 * process that ends, so nothing can stay locked.
 */
final class Turn {
    private static final int TAKEOVER_MS = 3000;

    private final boolean woken;
    private final Runnable onLost;
    private final FileChannel wake;
    private final FileChannel serving;
    private final File signal;
    private final FileObserver observer;
    private FileLock lock;
    private volatile boolean lost;

    /** [onLost] is called from another thread when the agent has to give way. */
    Turn(File directory, boolean woken, Runnable onLost) throws IOException {
        this.woken = woken;
        this.onLost = onLost;
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Cannot create " + directory.getName());
        }
        // Kept open: closing any copy of a file drops the locks on it.
        wake = new RandomAccessFile(new File(directory, "wake.lock"), "rw").getChannel();
        serving = new RandomAccessFile(new File(directory, "serving.lock"), "rw").getChannel();
        signal = new File(directory, "wake.signal");
        observer = woken ? null : observe(directory);
    }

    private FileObserver observe(File directory) {
        FileObserver result =
                new FileObserver(directory, FileObserver.CLOSE_WRITE) {
                    @Override
                    public void onEvent(int event, String path) {
                        if (signal.getName().equals(path)) {
                            lost = true;
                            onLost.run();
                        }
                    }
                };
        result.startWatching();
        return result;
    }

    /** Waits until this process may serve. */
    void take() throws IOException, InterruptedException {
        if (woken) {
            wake.lock(); // Held until this process ends.
            new FileOutputStream(signal).close();
            // A frozen process cannot give way, but it cannot serve either,
            // and it checks again before it does.
            for (int waited = 0; waited < TAKEOVER_MS && lock == null; waited += 50) {
                lock = serving.tryLock();
                if (lock == null) Thread.sleep(50);
            }
            return;
        }
        while (true) {
            lost = false;
            wake.lock().release();
            lock = serving.lock();
            if (!isLost()) return;
            release();
        }
    }

    boolean isLost() throws IOException {
        if (woken) return false;
        if (lost) return true;
        FileLock free = wake.tryLock();
        if (free == null) return true;
        free.release();
        return false;
    }

    void close() {
        if (observer != null) observer.stopWatching();
        try {
            wake.close();
            serving.close();
        } catch (IOException e) {
            // The locks end with the process at the latest.
        }
    }

    void release() throws IOException {
        if (lock != null) lock.release();
        lock = null;
    }
}
