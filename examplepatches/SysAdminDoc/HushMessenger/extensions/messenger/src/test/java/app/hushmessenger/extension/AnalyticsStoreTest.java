package app.hushmessenger.extension;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class AnalyticsStoreTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    private static File batch(File dir, String name, int bytes, long modified) throws IOException {
        if (!dir.mkdirs() && !dir.isDirectory()) throw new IOException("no folder " + dir);
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) { out.write(new byte[bytes]); }
        assertTrue(file.setLastModified(modified));
        return file;
    }

    @Test public void trimsTheOldestSettledBatchesDownToTheLimit() throws IOException {
        long now = 1_000_000_000_000L, hour = 60 * 60_000L;
        File store = temp.newFolder("app_analytics");
        File oldest = batch(new File(store, "main/regular"), "a.batch", 400, now - 5 * hour);
        File older = batch(new File(store, "main/high"), "b.batch", 400, now - 4 * hour);
        File newer = batch(new File(store, "main/regular"), "c.batch", 400, now - 3 * hour);
        File newest = batch(new File(store, "other"), "d.batch", 400, now - 2 * hour);
        // Still being written, so it stays even though it pushes the store over the limit.
        File open = batch(new File(store, "main/regular"), "e.batch", 400, now - 60_000L);

        assertEquals(2, AnalyticsStore.trim(store, 1_200, now));

        assertFalse(oldest.exists());
        assertFalse(older.exists());
        assertTrue(newer.exists());
        assertTrue(newest.exists());
        assertTrue(open.exists());
        assertTrue(new File(store, "main/high").isDirectory());
        assertEquals(0, AnalyticsStore.trim(store, 1_200, now));
    }

    @Test public void aMissingStoreIsLeftAlone() {
        assertEquals(0, AnalyticsStore.trim(new File(temp.getRoot(), "app_analytics"), 0, System.currentTimeMillis()));
    }
}
