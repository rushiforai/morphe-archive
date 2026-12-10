package app.morphe.extension.syncforreddit.ui.feedback.record;

import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.Logger;

/**
 * The app's own log, written into a file as it happens.
 *
 * <p>Any app may run {@code logcat} and read what it logged itself, with no permission at all:
 * since Android 4.1 the log hands an app only its own entries. So this is what Sync and the
 * patches say, what Android says about the app, and the stack trace of anything that brings it
 * down — and nothing from any other app.
 *
 * <p>Kept to {@link #MOST_BYTES} by keeping two halves and dropping the older one, so the most
 * recent part of a long recording is what survives.
 */
final class LogTail extends Thread {
    /** The whole of what is kept: the last half of it, and the half before that. */
    static final long MOST_BYTES = 5L * 1024 * 1024;

    private static final String[] FOLLOW = {"logcat", "-v", "threadtime"};

    private static final String[] AS_IT_STANDS = {"logcat", "-d", "-v", "threadtime"};

    private final File into;

    private final File older;

    @Nullable
    private volatile Process reading;

    private volatile boolean stopping;

    LogTail(File into) {
        super("sync-up-log");
        this.into = into;
        this.older = new File(into.getParentFile(), into.getName() + ".1");
        setDaemon(true);
    }

    @Override
    public void run() {
        OutputStream out = null;
        try {
            reading = Runtime.getRuntime().exec(FOLLOW);
            BufferedReader lines = new BufferedReader(new InputStreamReader(
                    reading.getInputStream(), StandardCharsets.UTF_8));
            out = new FileOutputStream(into, true);
            long written = into.length();
            String line;
            while (!stopping && (line = lines.readLine()) != null) {
                byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
                out.write(bytes);
                written += bytes.length;
                if (written > MOST_BYTES / 2) {
                    out.close();
                    older.delete();
                    into.renameTo(older);
                    out = new FileOutputStream(into, false);
                    written = 0;
                }
            }
        } catch (IOException ex) {
            if (!stopping) {
                Logger.printInfo(() -> "record: the log stopped being read: " + ex);
            }
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // Already as written as it will be.
                }
            }
        }
    }

    /** Stops reading, and leaves what was read in the file. */
    void halt() {
        stopping = true;
        Process process = reading;
        if (process != null) {
            process.destroy();
        }
        try {
            join(2_000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    /** @return The two halves as one file, older first, in place of the newer one. */
    File joined() {
        if (!older.exists()) {
            return into;
        }
        File whole = new File(into.getParentFile(), "log.joined");
        try {
            OutputStream out = new FileOutputStream(whole, false);
            try {
                copy(older, out);
                copy(into, out);
            } finally {
                out.close();
            }
            older.delete();
            into.delete();
            whole.renameTo(into);
        } catch (IOException ex) {
            Logger.printInfo(() -> "record: could not join the two halves: " + ex);
        }
        return into;
    }

    /**
     * Writes what the log holds right now into a file, which is a few minutes of it.
     *
     * <p>This is what "save what just happened" is, and what is read after the app was taken
     * down while recording: the log is kept by Android rather than by the process, so what the
     * app said before it went is still there when it comes back.
     */
    static boolean asItStands(File into, boolean append) {
        OutputStream out = null;
        try {
            Process process = Runtime.getRuntime().exec(AS_IT_STANDS);
            BufferedReader lines = new BufferedReader(new InputStreamReader(
                    process.getInputStream(), StandardCharsets.UTF_8));
            out = new FileOutputStream(into, append);
            if (append) {
                out.write("\n--- What the log held when Sync started again ---\n"
                        .getBytes(StandardCharsets.UTF_8));
            }
            String line;
            long written = 0;
            while ((line = lines.readLine()) != null && written < MOST_BYTES) {
                byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
                out.write(bytes);
                written += bytes.length;
            }
            process.destroy();
            return true;
        } catch (IOException ex) {
            Logger.printInfo(() -> "record: could not read the log: " + ex);
            return false;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // Already as written as it will be.
                }
            }
        }
    }

    private static void copy(File from, OutputStream out) throws IOException {
        java.io.InputStream in = new java.io.FileInputStream(from);
        try {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        } finally {
            in.close();
        }
    }
}
