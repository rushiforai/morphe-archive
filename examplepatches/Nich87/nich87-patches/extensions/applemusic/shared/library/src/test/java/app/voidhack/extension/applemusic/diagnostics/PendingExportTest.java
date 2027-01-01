package app.voidhack.extension.applemusic.diagnostics;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class PendingExportTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test public void restoresSanitizedSnapshotFromNameAndStreamsItOnce() throws Exception {
        File root = new File(folder.getRoot(), "voidhack_diagnostics");
        String report = "状態\n".repeat(10000) + "oauth_token=PRIVATEVALUE";
        String name = PendingExport.create(root, report).name();
        File file = new File(root, name);
        String safe = new String(Files.readAllBytes(file.toPath()), "UTF-8");
        assertEquals("状態\n".repeat(10000) + "oauth_token=[redacted]", safe);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PendingExport.restore(root, name).exportTo(() -> output);
        assertEquals(safe, output.toString("UTF-8"));
        assertFalse(file.exists());
    }

    @Test public void cancellationAndFailedDestinationsDeleteSnapshot() throws Exception {
        File root = folder.getRoot();
        PendingExport.create(root, "cancel").discard();
        assertEquals(0, root.list().length);
        try {
            PendingExport.create(root, "open").exportTo(() -> null);
            fail();
        } catch (IOException expected) {}
        assertEquals(0, root.list().length);
        try {
            PendingExport.create(root, "write").exportTo(() -> new OutputStream() {
                @Override public void write(int value) throws IOException { throw new IOException(); }
            });
            fail();
        } catch (IOException expected) {}
        assertEquals(0, root.list().length);
    }

    @Test public void newExportRemovesOnlyStaleSnapshots() throws Exception {
        File root = folder.getRoot();
        File stale = new File(root, PendingExport.create(root, "old").name());
        File fresh = new File(root, PendingExport.create(root, "active").name());
        File other = folder.newFile("crashes.log");
        long old = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(2);
        assertTrue(stale.setLastModified(old));
        assertTrue(other.setLastModified(old));
        PendingExport.create(root, "new").discard();
        assertFalse(stale.exists());
        assertTrue(fresh.exists());
        assertTrue(other.exists());
        assertNull(PendingExport.restore(root, other.getName()));
        assertNull(PendingExport.restore(root, "pending_export_/../other.txt"));
    }

    @Test public void missingSnapshotDoesNotOpenDestination() throws Exception {
        File root = folder.getRoot();
        PendingExport snapshot = PendingExport.create(root, "old");
        snapshot.discard();
        try {
            PendingExport.restore(root, snapshot.name()).exportTo(() -> {
                throw new AssertionError("Missing input must not truncate the destination");
            });
            fail();
        } catch (IOException expected) {}
    }
}
