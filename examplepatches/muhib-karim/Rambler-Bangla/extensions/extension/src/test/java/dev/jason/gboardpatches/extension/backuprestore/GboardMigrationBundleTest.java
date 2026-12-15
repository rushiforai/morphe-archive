package dev.jason.gboardpatches.extension.backuprestore;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.json.JSONObject;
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

    @Test
    public void rejectsUnexpectedEntriesAndExcessiveEntryCount() throws Exception {
        JSONObject manifest = new JSONObject()
                .put("format", GboardMigrationBundle.FORMAT)
                .put("schema", GboardMigrationBundle.SCHEMA)
                .put("hasPatches", true)
                .put("hasRambler", false)
                .put("hasGboardData", false);
        ByteArrayOutputStream extraOut = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(extraOut)) {
            putEntry(zip, GboardMigrationBundle.MANIFEST_ENTRY, manifest.toString());
            putEntry(zip, GboardMigrationBundle.PATCHES_ENTRY, PATCHES);
            putEntry(zip, "../evil.txt", "surprise");
        }
        try {
            GboardMigrationBundle.read(extraOut.toByteArray());
            fail("Expected IOException for unexpected entry");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("unexpected"));
        }

        ByteArrayOutputStream bombCountOut = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bombCountOut)) {
            putEntry(zip, GboardMigrationBundle.MANIFEST_ENTRY, manifest.toString());
            for (int i = 0; i < GboardMigrationBundle.MAX_ENTRIES + 2; i++) {
                putEntry(zip, "junk-" + i, "x");
            }
        }
        try {
            GboardMigrationBundle.read(bombCountOut.toByteArray());
            fail("Expected IOException for excessive entry count");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("too many entries"));
        }
    }

    @Test
    public void enforcesCumulativeDecompressedByteCap() throws Exception {
        String bigPatches = "{\"p\":\"" + "A".repeat(2500) + "\"}";
        String bigRambler = "{\"r\":\"" + "B".repeat(2500) + "\"}";
        byte[] bundle = GboardMigrationBundle.write(bigPatches, bigRambler, null);
        // Compressed size is tiny (< 4 KB), but cumulative decompressed bytes exceed 4096.
        assertTrue("Bundle should compress below 4 KB", bundle.length < 4096);
        try {
            GboardMigrationBundle.read(bundle, 4096);
            fail("Expected IOException when cumulative decompressed bytes exceed limit");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("too large")
                    || expected.getMessage().contains("exceeded"));
        }
    }

    @Test
    public void manifestDeclaredFlagsFailClosedWhenEntriesAreMissing() throws Exception {
        for (String[] flagAndPresent : new String[][] {
                {"hasPatches", GboardMigrationBundle.RAMBLER_ENTRY, RAMBLER},
                {"hasRambler", GboardMigrationBundle.PATCHES_ENTRY, PATCHES},
                {"hasGboardData", GboardMigrationBundle.PATCHES_ENTRY, PATCHES}
        }) {
            JSONObject manifest = new JSONObject()
                    .put("format", GboardMigrationBundle.FORMAT)
                    .put("schema", GboardMigrationBundle.SCHEMA)
                    .put("hasPatches", "hasPatches".equals(flagAndPresent[0])
                            || GboardMigrationBundle.PATCHES_ENTRY.equals(flagAndPresent[1]))
                    .put("hasRambler", "hasRambler".equals(flagAndPresent[0])
                            || GboardMigrationBundle.RAMBLER_ENTRY.equals(flagAndPresent[1]))
                    .put("hasGboardData", "hasGboardData".equals(flagAndPresent[0]));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(out)) {
                putEntry(zip, GboardMigrationBundle.MANIFEST_ENTRY, manifest.toString());
                putEntry(zip, flagAndPresent[1], flagAndPresent[2]);
            }
            try {
                GboardMigrationBundle.read(out.toByteArray());
                fail("Expected missing entry failure for flag " + flagAndPresent[0]);
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("missing"));
            }
        }
    }

    private static void putEntry(ZipOutputStream zip, String name, String content)
            throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
