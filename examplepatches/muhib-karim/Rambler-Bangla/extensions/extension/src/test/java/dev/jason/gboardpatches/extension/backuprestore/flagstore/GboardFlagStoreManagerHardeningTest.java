package dev.jason.gboardpatches.extension.backuprestore.flagstore;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@RunWith(RobolectricTestRunner.class)
public final class GboardFlagStoreManagerHardeningTest {

    @Test
    public void validatePayloadAcceptsValidMapAndRejectsXxeDoctype() throws Exception {
        byte[] validXml = "<?xml version='1.0' encoding='utf-8'?><map><boolean name=\"k\" value=\"true\"/></map>"
                .getBytes(StandardCharsets.UTF_8);
        GboardFlagStoreManager.validatePayload(GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE, validXml);

        byte[] xxeXml = ("<?xml version='1.0' encoding='utf-8'?>"
                + "<!DOCTYPE map [ <!ENTITY xxe SYSTEM \"file:///etc/hosts\"> ]>"
                + "<map><string name=\"k\">&xxe;</string></map>")
                .getBytes(StandardCharsets.UTF_8);
        try {
            GboardFlagStoreManager.validatePayload(GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE, xxeXml);
            fail("Expected DOCTYPE/XXE payload to be rejected");
        } catch (Exception expected) {
            // Rejected by hardened XML parser.
        }
    }

    @Test
    public void coldStartDeletesPendingMarkerWhenNoStagedFilesExist() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        File staging = GboardFlagStoreFiles.stagingDirectory(context);
        // Clean staging dir first.
        if (staging.exists()) {
            File[] files = staging.listFiles();
            if (files != null) {
                for (File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
        }
        assertTrue(staging.isDirectory() || staging.mkdirs());
        File pending = new File(staging, "pending");
        Files.write(pending.toPath(), "pending".getBytes(StandardCharsets.UTF_8));
        assertTrue(pending.isFile());

        GboardFlagStoreManager.applyPendingAtColdStart(context);

        assertFalse("PENDING_MARKER must be deleted on empty staged branch", pending.exists());
        GboardFlagStoreManager.Inspection inspection = GboardFlagStoreManager.inspect(context);
        assertTrue(inspection.getLastApplyResult().contains("no staged files"));
    }

    @Test
    public void coldStartRollbackCleansPendingMarkerAndRollbackFiles() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        File staging = GboardFlagStoreFiles.stagingDirectory(context);
        assertTrue(staging.isDirectory() || staging.mkdirs());

        // Stage a valid file, then force target replacement to fail by putting a non-empty
        // directory at the exact target file path!
        byte[] xml = "<map/>".getBytes(StandardCharsets.UTF_8);
        GboardFlagStoreManager.stage(context, GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE, xml);
        File target = GboardFlagStoreFiles.targetFile(
                context, GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE);
        if (target.isFile()) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        }
        assertTrue(target.isDirectory() || target.mkdirs());
        File blocker = new File(target, "blocker");
        Files.write(blocker.toPath(), "x".getBytes(StandardCharsets.UTF_8));

        try {
            GboardFlagStoreManager.applyPendingAtColdStart(context);

            File pending = new File(staging, "pending");
            assertFalse("PENDING_MARKER must be deleted after rollback", pending.exists());
            assertFalse("Staged file should be cleaned after failed apply",
                    new File(staging, GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE).exists());
            GboardFlagStoreManager.Inspection inspection = GboardFlagStoreManager.inspect(context);
            assertTrue("Expected failure recorded, got: " + inspection.getLastApplyResult(),
                    inspection.getLastApplyResult().startsWith("failed:"));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            blocker.delete();
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        }
    }
}
