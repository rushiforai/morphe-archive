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
 * recent part of a long recording is what survives. <b>Its opening is kept as well</b>, in a
 * file of its own that is never dropped: that is where the recording says how it started, and
 * whether the screen began to be recorded. Sync logs so much that a minute and a half filled
 * the halves on a phone and the start was gone, which left a recording with no video and
 * nothing to say why.
 */
final class LogTail extends Thread {
    /** The whole of what is kept: the last half of it, and the half before that. */
    static final long MOST_BYTES = 5L * 1024 * 1024;

    /** How much of the start is kept whatever happens after it: about ten seconds of Sync. */
    static final long HEAD_BYTES = 256L * 1024;

    /**
     * How long before the recording began the log is read from. {@code logcat} otherwise hands
     * back everything the app has said since it opened, which on a phone where the app had been
     * open a while was enough to fill the opening with what came before the recording.
     */
    private static final long CONTEXT_MS = 5_000;

    private static final String[] AS_IT_STANDS = {"logcat", "-d", "-v", "threadtime"};

    private final File into;

    private final File older;

    /** The opening, which is never dropped. */
    private final File head;

    /** Written where a half was dropped, so the join can say that something is missing. */
    private final File dropped;

    @Nullable
    private volatile Process reading;

    private volatile boolean stopping;

    /** When the recording began, or 0 where only the files are being joined. */
    private final long since;

    LogTail(File into) {
        this(into, 0);
    }

    LogTail(File into, long since) {
        super("sync-up-log");
        this.since = since;
        this.into = into;
        this.older = new File(into.getParentFile(), into.getName() + ".1");
        this.head = new File(into.getParentFile(), into.getName() + ".head");
        this.dropped = new File(into.getParentFile(), into.getName() + ".dropped");
        setDaemon(true);
    }

    @Override
    public void run() {
        OutputStream out = null;
        try {
            reading = Runtime.getRuntime().exec(since <= 0
                    ? new String[]{"logcat", "-v", "threadtime"}
                    : new String[]{"logcat", "-v", "threadtime", "-T",
                            new java.text.SimpleDateFormat("MM-dd HH:mm:ss.SSS",
                                    java.util.Locale.US).format(
                                    new java.util.Date(since - CONTEXT_MS))});
            BufferedReader lines = new BufferedReader(new InputStreamReader(
                    reading.getInputStream(), StandardCharsets.UTF_8));
            boolean opening = !into.exists() && !older.exists();
            out = new FileOutputStream(opening ? head : into, true);
            long written = opening ? head.length() : into.length();
            String line;
            while (!stopping && (line = lines.readLine()) != null) {
                byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
                out.write(bytes);
                written += bytes.length;
                if (opening && written > HEAD_BYTES) {
                    out.close();
                    opening = false;
                    out = new FileOutputStream(into, true);
                    written = into.length();
                } else if (!opening && written > MOST_BYTES / 2) {
                    out.close();
                    if (older.exists()) {
                        older.delete();
                        new FileOutputStream(dropped, false).close();
                    }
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

    /**
     * @return The opening and the two halves as one file, in order, in place of the newer one,
     *         with a line where something between them was dropped.
     */
    File joined() {
        if (!older.exists() && !head.exists()) {
            return into;
        }
        File whole = new File(into.getParentFile(), "log.joined");
        try {
            OutputStream out = new FileOutputStream(whole, false);
            try {
                if (head.exists()) {
                    copy(head, out);
                }
                if (dropped.exists()) {
                    out.write(("\n--- The log was too long to keep whole. What was said "
                            + "between here and the next line was dropped. ---\n\n")
                            .getBytes(StandardCharsets.UTF_8));
                }
                if (older.exists()) {
                    copy(older, out);
                }
                if (into.exists()) {
                    copy(into, out);
                }
            } finally {
                out.close();
            }
            head.delete();
            dropped.delete();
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
