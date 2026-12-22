package app.template.extension.phaseai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class PhaseAiCacheCleanupTest {
    @Test
    public void parsesOnlySupportedAges() {
        assertEquals(3, PhaseAiCacheCleanup.parseDays("3 days"));
        assertEquals(7, PhaseAiCacheCleanup.parseDays("7"));
        assertEquals(30, PhaseAiCacheCleanup.parseDays("30 DAYS"));
        assertEquals(7, PhaseAiCacheCleanup.parseDays("999 days"));
        assertEquals(7, PhaseAiCacheCleanup.parseDays(null));
    }

    @Test
    public void deletesOnlyOldImagesInsideCache() throws Exception {
        File root = new File("build/tmp/phase-ai-cache-test/root");
        deleteRecursively(root);
        File nested = new File(root, "images/nested");
        assertTrue(nested.mkdirs());
        File oldImage = write(new File(nested, "old.JPG"), "old");
        File oldText = write(new File(nested, "old.txt"), "document");
        File newImage = write(new File(nested, "new.png"), "new");
        File outside = write(new File("build/tmp/phase-ai-cache-test/outside.png"), "outside");

        long now = System.currentTimeMillis();
        long cutoff = now - 7L * 24 * 60 * 60 * 1000;
        assertTrue(oldImage.setLastModified(cutoff - 1000));
        assertTrue(oldText.setLastModified(cutoff - 1000));
        assertTrue(outside.setLastModified(cutoff - 1000));
        assertTrue(newImage.setLastModified(now));

        int deleted = PhaseAiCacheCleanup.deleteOldImages(root, cutoff);

        assertEquals(1, deleted);
        assertFalse(oldImage.exists());
        assertTrue(oldText.exists());
        assertTrue(newImage.exists());
        assertTrue(outside.exists());
        assertTrue(nested.exists());
        deleteRecursively(new File("build/tmp/phase-ai-cache-test"));
    }

    private static File write(File file, String content) throws Exception {
        File parent = file.getParentFile();
        if (parent != null) //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteRecursively(child);
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
