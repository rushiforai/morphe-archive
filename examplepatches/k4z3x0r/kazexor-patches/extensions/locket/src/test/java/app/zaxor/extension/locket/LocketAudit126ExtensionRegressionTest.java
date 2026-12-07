// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketAudit126ExtensionRegressionTest.java
// Java / JUnit 4 (Pure JVM) / Regression tests for Deep 126-Patch Audit fixes

package app.zaxor.extension.locket;

import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class LocketAudit126ExtensionRegressionTest {

    @Test
    public void exifScrubberDecodesPercentEncodedFileUrisAndIncludesExpandedTags() {
        assertEquals(
                "/storage/emulated/0/DCIM/My Photos/shot 01.jpg",
                LocketExifScrubber.normalizeLocalPath("file:///storage/emulated/0/DCIM/My%20Photos/shot%2001.jpg")
        );
        assertNull(LocketExifScrubber.normalizeLocalPath("content://media/external/images/media/42"));

        Set<String> tags = new HashSet<>(Arrays.asList(LocketExifScrubber.ALWAYS_SCRUB_TAGS));
        assertTrue("MakerNote must be scrubbed", tags.contains("MakerNote"));
        assertTrue("Xmp must be scrubbed", tags.contains("Xmp"));
        assertTrue("OffsetTime must be scrubbed", tags.contains("OffsetTime"));
        assertTrue("OffsetTimeOriginal must be scrubbed", tags.contains("OffsetTimeOriginal"));
        assertTrue("GPSImgDirection must be scrubbed", tags.contains("GPSImgDirection"));
        assertTrue("GPSHPositioningError must be scrubbed", tags.contains("GPSHPositioningError"));
    }

    @Test
    public void authenticateUserFailsClosedWhenActivityIsNull() {
        AtomicBoolean authorized = new AtomicBoolean(false);
        AtomicBoolean denied = new AtomicBoolean(false);
        LocketAppLock.authenticateUser(
                null,
                "Unlock Panic Shield",
                "Verify",
                () -> authorized.set(true),
                () -> denied.set(true)
        );
        assertFalse("authenticateUser must fail CLOSED when activity is null", authorized.get());
        assertTrue("authenticateUser must invoke onDenied when activity is null", denied.get());
    }

    @Test
    public void vipStoreBoundedLedgerEvictsOldestBatchInsteadOfClearingAll() throws Exception {
        File tmpDir = Files.createTempDirectory("locket_vip_ledger_test").toFile();
        try {
            LocketVipStore.resetForTesting();
            LocketVipStore.initDir(tmpDir);
            for (int i = 0; i < 10_005; i++) {
                LocketVipStore.markSaved("moment_" + i);
            }
            assertEquals(9_005, LocketVipStore.getSavedLedgerSizeForTesting());
            assertFalse("Oldest moment_0 should be evicted", LocketVipStore.isSavedInLedgerForTesting("moment_0"));
            assertFalse("moment_999 should be evicted", LocketVipStore.isSavedInLedgerForTesting("moment_999"));
            assertTrue("moment_1000 should remain preserved", LocketVipStore.isSavedInLedgerForTesting("moment_1000"));
            assertTrue("Newest moment_10004 should remain preserved", LocketVipStore.isSavedInLedgerForTesting("moment_10004"));
        } finally {
            LocketVipStore.resetForTesting();
            File[] files = tmpDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
            //noinspection ResultOfMethodCallIgnored
            tmpDir.delete();
        }
    }

    @Test
    public void runtimeConstantsRespectIsAppliedAndDoNotHijackOverlayItemsWhenUnapplied() {
        Map<String, Object> values = new HashMap<>();
        LocketPatchesRuntime.addConfigConstants(values);
        // No features marked applied in fresh JVM state -> overlay_items must NOT be forced true!
        assertFalse(Boolean.TRUE.equals(values.get("overlay_items")));
        assertNull(values.get("Invalid JSON in overlay_items"));
        // Screenshot privacy configKey must be published and false when unapplied.
        assertEquals(Boolean.FALSE, values.get("captureScreenshot"));
    }

    @Test
    public void videoRgbMatrixReturnsStockWhenInactiveOrCleared() {
        float[] stock = new float[16];
        stock[0] = 1f;
        stock[5] = 1f;
        stock[10] = 1f;
        stock[15] = 1f;
        LocketVideoHelper.clearVideoRgbMatrix();
        assertSame(stock, LocketVideoHelper.resolveVideoRgbMatrix(stock));
    }

    @Test
    public void overlayFallbackDoesNotHijackCallableWhenFeaturesAreUnapplied() {
        assertFalse(LocketOverlayFallback.tryHandleCallable("getMomentOverlayData", new Object(), new Object()));
    }
}
