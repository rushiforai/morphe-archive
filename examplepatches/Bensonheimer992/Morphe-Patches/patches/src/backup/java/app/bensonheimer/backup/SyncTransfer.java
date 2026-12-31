package app.bensonheimer.backup;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;

/** One sync pass. The caller only persists the new checkpoint after success. */
final class SyncTransfer {
    interface Remote {
        String currentVersion() throws IOException;
        String upload(File file, String previous) throws IOException;
        String download(File file, String previous) throws IOException;
    }

    final String tag;
    final long revision;

    private SyncTransfer(String tag, long revision) {
        this.tag = tag;
        this.revision = revision;
    }

    static SyncTransfer run(PlannerData.Host host, Remote remote, File directory,
                            String role, String previous, long revision) throws IOException {
        File file = new File(directory, "sync.realm");
        if (SyncSettings.RECEIVER.equals(role)) {
            String tag = remote.download(file, previous);
            if (tag == null) return new SyncTransfer(previous, -1);
            checkRunning();
            PlannerData.replace(host, file);
            return new SyncTransfer(tag, -1);
        }
        if (!SyncSettings.SENDER.equals(role)) throw new IOException("Sync is off.");
        // Never silently adopt a new version from HEAD. A second sender or a
        // deleted remote file requires fresh confirmation in settings.
        if (!Objects.equals(previous, remote.currentVersion())) throw conflict();
        long current;
        try (PlannerData.Database db = host.openDatabase(null)) {
            current = db.revision();
            if (previous != null && revision == current) return new SyncTransfer(previous, current);
            if (db.rows(db.models()[0]).isEmpty()) throw new IOException("Create a planner before syncing.");
            db.writeSnapshot(file);
        }
        checkRunning();
        String tag = remote.upload(file, previous);
        if (tag == null) {
            // Some DAV servers omit PUT ETags. Only trust a subsequent version
            // if the bytes served under that tag are exactly the ones we sent.
            File readback = new File(directory, "verify.realm");
            tag = remote.download(readback, null);
            if (tag == null || !identical(file, readback)) throw conflict();
        }
        return new SyncTransfer(tag, current);
    }

    static IOException conflict() {
        return new IOException("Server file changed. Check the sender and confirm the file in Sync settings.");
    }

    private static void checkRunning() throws IOException {
        if (Thread.currentThread().isInterrupted()) throw new IOException("Sync interrupted.");
    }

    private static boolean identical(File first, File second) throws IOException {
        if (first.length() != second.length()) return false;
        try (FileInputStream a = new FileInputStream(first); FileInputStream b = new FileInputStream(second)) {
            byte[] x = new byte[32768], y = new byte[x.length];
            int n;
            while ((n = a.read(x)) != -1) {
                if (b.read(y, 0, n) != n || !Arrays.equals(x, y)) return false;
            }
            return true;
        }
    }
}
