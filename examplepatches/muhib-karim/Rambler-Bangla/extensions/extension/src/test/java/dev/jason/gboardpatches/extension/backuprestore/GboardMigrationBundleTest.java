package dev.jason.gboardpatches.extension.backuprestore;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class GboardMigrationBundleTest {
    private static final String PATCHES = "{\"schemaVersion\":2,\"modules\":[]}";
    private static final String RAMBLER = "{\"schemaVersion\":1,\"app\":\"rambler-enhancements\"}";

    @Test
    public void roundTripKeepsEveryPart() throws Exception {
        byte[] gboard = new byte[] {'P', 'K', 3, 4, 9, 9};
        byte[] bundle = GboardMigrationBundle.write(PATCHES, RAMBLER, gboard);
        GboardMigrationBundle.Parts parts = GboardMigrationBundle.read(bundle);
        assertNotNull(parts);
        assertEquals(PATCHES, parts.patchesJson);
        assertEquals(RAMBLER, parts.ramblerJson);
        assertArrayEquals(gboard, parts.gboardData);
        assertTrue(parts.hasPatches());
        assertTrue(parts.hasRambler());
        assertTrue(parts.hasGboardData());
        assertEquals(Arrays.asList("patches", "rambler", "gboard-data"),
                GboardMigrationBundle.describe(parts));
    }

    @Test
    public void missingPartsAreSimplyAbsent() throws Exception {
        GboardMigrationBundle.Parts onlyPatches =
                GboardMigrationBundle.read(GboardMigrationBundle.write(PATCHES, null, null));
        assertNotNull(onlyPatches);
        assertTrue(onlyPatches.hasPatches());
        assertFalse(onlyPatches.hasRambler());
        assertFalse(onlyPatches.hasGboardData());

        GboardMigrationBundle.Parts onlyData =
                GboardMigrationBundle.read(GboardMigrationBundle.write(null, null, new byte[] {1, 2}));
        assertNotNull(onlyData);
        assertTrue(onlyData.hasGboardData());
        assertEquals(1, GboardMigrationBundle.describe(onlyData).size());
    }

    @Test
    public void foreignOrBrokenArchivesAreRejectedNotRestored() throws Exception {
        assertNull("not a zip", GboardMigrationBundle.read("{}".getBytes("UTF-8")));
        assertNull("empty", GboardMigrationBundle.read(new byte[0]));
        assertNull("null", GboardMigrationBundle.read(null));
        assertNull("plain Gboard ZIP without our manifest",
                GboardMigrationBundle.read(new byte[] {'P', 'K', 3, 4, 0, 0}));
    }

    @Test
    public void bundleWithNoRestorablePayloadIsAnError() throws Exception {
        byte[] empty = GboardMigrationBundle.write(null, null, null);
        try {
            GboardMigrationBundle.read(empty);
            fail("expected IOException");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("no restorable data"));
        }
    }

    @Test
    public void zipSniffingIsConservative() {
        assertTrue(GboardMigrationBundle.looksLikeZip(new byte[] {'P', 'K', 3, 4}));
        assertTrue(GboardMigrationBundle.looksLikeZip(new byte[] {'P', 'K', 5, 6}));
        assertFalse(GboardMigrationBundle.looksLikeZip(new byte[] {'{', '}'}));
        assertFalse(GboardMigrationBundle.looksLikeZip(null));
    }
}
