package app.voidhack.extension.applemusic.smartplaylist;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.CoverStyle;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.DisplaySort;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.SortField;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Node;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Op;

import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistBackupArchive.*;
import static org.junit.Assert.*;

public class SmartPlaylistBackupArchiveTest {
    private static final SmartPlaylist LEGACY = new SmartPlaylist("legacy", "Legacy", false,
            List.of(Long.MIN_VALUE, 2L), List.of(-3L));
    private static final SmartPlaylist MIX = new SmartPlaylist("../mix", "曲名", LEGACY.root, false,
            new SmartRules.Limit(10, SmartRules.Unit.ITEMS, SmartRules.Order.NEWEST), List.of("2", "pid:-1"),
            new DisplaySort(SortField.ARTIST, false),
            new CoverStyle(9, List.of("#F5F5F5", "#FF33BF", "#FA233B", "#990006")), true);

    private static JSONObject manifest() throws Exception {
        return new JSONObject().put("format", FORMAT).put("version", VERSION).put("exportedAt", 1234)
                .put("playlists", SmartPlaylist.encodeRows(List.of(LEGACY, MIX)))
                .put("sourcePlaylists", new JSONObject().put("-3", "Mix"))
                .put("pinnedIds", new JSONArray().put(MIX.id));
    }

    private static byte[] utf8(Object data) { return data.toString().getBytes(StandardCharsets.UTF_8); }

    private static BackupBundle decode(byte[] bytes) throws IOException {
        return read(new ByteArrayInputStream(bytes));
    }

    private static void invalid(Object json) {
        assertThrows(IOException.class, () -> decode(utf8(json)));
    }

    private static byte[] zip(Map<String, byte[]> files) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream stream = new ZipOutputStream(out)) {
            for (Map.Entry<String, byte[]> file : files.entrySet()) {
                stream.putNextEntry(new ZipEntry(file.getKey()));
                stream.write(file.getValue());
                stream.closeEntry();
            }
        }
        return out.toByteArray();
    }

    @Test public void zipRoundTripsRulesArtworkOrderedPinsAndSignedSourcesWithoutUsingIdsAsPaths() throws Exception {
        byte[] image = {1, 2, 3};
        BackupBundle bundle = new BackupBundle(1720000000000L, List.of(LEGACY.withPinned(true), MIX),
                List.of(MIX.id, LEGACY.id), Map.of(Long.MIN_VALUE, "A", Long.MAX_VALUE, "B"), Map.of(MIX.id, image));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeZip(out, bundle);
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(out.toByteArray()))) {
            assertEquals(MANIFEST_ENTRY, zip.getNextEntry().getName());
            assertEquals("artwork/0.jpg", zip.getNextEntry().getName());
            assertNull(zip.getNextEntry());
        }
        BackupBundle restored = decode(out.toByteArray());
        assertEquals(bundle.exportedAt, restored.exportedAt);
        assertEquals(bundle.pinnedIds, restored.pinnedIds);
        assertEquals(bundle.sourcePlaylists, restored.sourcePlaylists);
        assertEquals(SmartPlaylist.encode(bundle.playlists), SmartPlaylist.encode(restored.playlists));
        assertArrayEquals(image, restored.artworkBytes.get(MIX.id));
    }

    @Test public void plainJsonWithOrWithoutBomPreservesLegacyAndFrozenRules() throws Exception {
        for (String prefix : List.of("", "\ufeff")) {
            BackupBundle restored = decode(utf8(prefix + manifest()));
            assertEquals(LEGACY.included, restored.playlists.get(0).included);
            assertEquals(MIX.snapshot, restored.playlists.get(1).snapshot);
            assertEquals(MIX.cover, restored.playlists.get(1).cover);
            assertEquals(MIX.sort, restored.playlists.get(1).sort);
            assertTrue(restored.artworkBytes.isEmpty());
        }
        invalid(manifest() + " trailing");
        invalid(manifest() + "\u0000");
        assertThrows(IOException.class, () -> decode(new byte[]{(byte) 0xc3, (byte) 0xff}));
    }

    @Test public void rejectsUnknownFormatsCorruptRulesDuplicateIdsAndInvalidMetadata() throws Exception {
        invalid(manifest().put("format", "foreign"));
        invalid(manifest().put("version", "1"));
        invalid(manifest().put("version", 2));
        invalid(manifest().put("exportedAt", 1.5));
        JSONArray rows = SmartPlaylist.encodeRows(List.of(LEGACY, MIX));
        invalid(manifest().put("playlists", rows.put(rows.getJSONObject(0))));
        rows = SmartPlaylist.encodeRows(List.of(LEGACY, MIX));
        rows.getJSONObject(0).put("excluded", new JSONArray().put(0));
        invalid(manifest().put("playlists", rows));
        for (Object id : List.of(LEGACY.id, "missing", 42, JSONObject.NULL)) {
            invalid(manifest().put("pinnedIds", new JSONArray().put(id)));
        }
        invalid(manifest().put("pinnedIds", new JSONArray().put(MIX.id).put(MIX.id)));
        invalid(manifest().put("pinnedIds", new JSONArray()));
        for (String key : List.of("0", "1.5", "03", "9223372036854775808", "bad")) {
            invalid(manifest().put("sourcePlaylists", new JSONObject().put(key, "Mix")));
        }
        invalid(manifest().put("sourcePlaylists", new JSONObject().put("1", 22)));
        invalid(manifest().put("sourcePlaylists", new JSONObject().put("1", " ")));
    }

    @Test public void rejectsExcessPlaylistsBeforePublishingAnyBytes() throws Exception {
        List<SmartPlaylist> rules = new ArrayList<>();
        for (int i = 0; i <= MAX_PLAYLISTS; i++) {
            rules.add(new SmartPlaylist("id" + i, "Name", null, false, null, null));
        }
        invalid(manifest().put("pinnedIds", new JSONArray()).put("playlists", SmartPlaylist.encodeRows(rules)));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThrows(IOException.class, () -> writeZip(out,
                new BackupBundle(0, rules, List.of(), Map.of(), Map.of())));
        assertEquals(0, out.size());
    }

    @Test public void rejectsUnsafePathsUnknownArtworkIdsAndMissingOrReusedFiles() throws Exception {
        byte[] image = {1};
        for (String path : List.of("../mix.jpg", "/artwork/0.jpg", "artwork/../0.jpg", "artwork/..\\0.jpg",
                "C:/artwork/0.jpg", "artwork/0.jpg/extra")) {
            JSONObject json = manifest().put("artworkFiles", new JSONObject().put(MIX.id, path));
            assertThrows(IOException.class, () -> decode(zip(Map.of(MANIFEST_ENTRY, utf8(json), path, image))));
        }
        String path = "artwork/0.jpg";
        JSONObject files = new JSONObject().put(MIX.id, path);
        JSONObject json = manifest().put("artworkFiles", files);
        invalid(json);
        assertThrows(IOException.class, () -> decode(zip(Map.of(path, image))));
        assertThrows(IOException.class, () -> decode(zip(Map.of(MANIFEST_ENTRY, utf8(json)))));
        files.put(LEGACY.id, path);
        assertThrows(IOException.class, () -> decode(zip(Map.of(MANIFEST_ENTRY, utf8(json), path, image))));
        json.put("artworkFiles", new JSONObject().put("unknown", path));
        assertThrows(IOException.class, () -> decode(zip(Map.of(MANIFEST_ENTRY, utf8(json), path, image))));
    }

    @Test public void rejectsDuplicateZipEntriesEvenIfTheyHaveDifferentContents() throws Exception {
        byte[] archive = zip(Map.of(MANIFEST_ENTRY, utf8(manifest()), "artwork/0.jpg", new byte[]{1},
                "artwork/1.jpg", new byte[]{2}));
        // ZipOutputStream rejects duplicate names. Change both headers of the second image afterwards.
        byte[] duplicate = new String(archive, StandardCharsets.ISO_8859_1).replace("artwork/1.jpg", "artwork/0.jpg")
                .getBytes(StandardCharsets.ISO_8859_1);
        IOException failure = assertThrows(IOException.class, () -> decode(duplicate));
        assertEquals("Invalid ZIP entries", failure.getMessage());
    }

    @Test public void boundsPlainAndCompressedManifestArtworkAndEntryCount() throws Exception {
        byte[] oversized = new byte[MAX_MANIFEST_BYTES + 1];
        Arrays.fill(oversized, (byte) ' ');
        assertThrows(IOException.class, () -> decode(oversized));
        assertThrows(IOException.class, () -> decode(zip(Map.of(MANIFEST_ENTRY, oversized))));
        assertThrows(IOException.class, () -> decode(zip(Map.of("artwork/0.jpg", oversized))));
        Map<String, byte[]> files = new LinkedHashMap<>();
        for (int i = 0; i <= MAX_ENTRIES; i++) files.put("artwork/" + i + ".jpg", new byte[]{1});
        byte[] archive = zip(files);
        assertEquals("Invalid ZIP entries", assertThrows(IOException.class, () -> decode(archive)).getMessage());
    }

    @Test public void limitsTotalUncompressedSizeAcrossEntries() throws Exception {
        byte[] image = new byte[MAX_ARTWORK_BYTES];
        Map<String, byte[]> files = new LinkedHashMap<>();
        files.put(MANIFEST_ENTRY, utf8(manifest()));
        for (int i = 0; i < MAX_TOTAL_BYTES / MAX_ARTWORK_BYTES; i++) files.put("artwork/" + i + ".jpg", image);
        byte[] archive = zip(files);
        assertEquals("Backup exceeds size limit", assertThrows(IOException.class, () -> decode(archive)).getMessage());
    }

    @Test public void preservesPidsBeforeNamesAndRequiresUniqueExactOrTrimmedMatches() {
        Map<Long, String> names = Map.of(Long.MIN_VALUE, "Original", 2L, "Case", -3L, " end ");
        Map<Long, String> current = Map.of(Long.MIN_VALUE, "Renamed", 4L, "Original", 5L, "case", 6L, "Case", -7L, "END");
        RemapResult result = remapSources(List.of(LEGACY, MIX), names, current);
        assertEquals(4, result.remappedReferences);
        assertEquals(0, result.unresolvedReferences);
        assertEquals(List.of(Long.MIN_VALUE, 6L), result.playlists.get(0).included);
        assertEquals(List.of(-7L), result.playlists.get(0).excluded);
        SmartPlaylist mapped = result.playlists.get(1);
        assertEquals(Set.of(Long.MIN_VALUE, 6L, -7L), mapped.referencedPlaylistPids());
        assertEquals(Op.IS_NOT, mapped.root.children.get(1).op);
        assertEquals(MIX.id, mapped.id);
        assertEquals(MIX.name, mapped.name);
        assertEquals(MIX.snapshot, mapped.snapshot);
        assertEquals(MIX.enabled, mapped.enabled);
        assertSame(MIX.limit, mapped.limit);
        assertEquals(MIX.sort, mapped.sort);
        assertEquals(MIX.cover, mapped.cover);
        assertTrue(mapped.pinned);
    }

    @Test public void ambiguousOrMissingNamesLeaveExclusionsAndNestedRulesIntact() {
        Map<Long, String> names = Map.of(2L, "Case", -3L, "end");
        Map<Long, String> current = Map.of(4L, "Case", 5L, "Case", 6L, " End ", 7L, "END");
        RemapResult result = remapSources(List.of(MIX), names, current);
        assertEquals(0, result.remappedReferences);
        assertEquals(3, result.unresolvedReferences);
        assertSame(MIX, result.playlists.get(0));
        Node other = new Node(Field.TITLE, Op.IS, "2", "");
        Node group = new Node(false, List.of(MIX.root, other, SmartPlaylist.playlist(2L, true)));
        SmartPlaylist nested = new SmartPlaylist("id", "mix", group, true, null, null);
        assertEquals(Set.of(Long.MIN_VALUE, 2L, -3L), nested.referencedPlaylistPids());
        SmartPlaylist remapped = nested.remapPlaylists(Map.of(2L, -9L));
        assertSame(other, remapped.root.children.get(1));
        assertEquals("-9", remapped.root.children.get(2).value);
        assertEquals("-9", remapped.root.children.get(0).children.get(0).children.get(1).value);
    }

    @Test public void convergingLegacySourcesKeepBothPositiveAndNegativeConditions() {
        SmartPlaylist remapped = LEGACY.remapPlaylists(Map.of(-3L, 2L));
        assertNull(remapped.included);
        assertEquals(Set.of(Long.MIN_VALUE, 2L), remapped.referencedPlaylistPids());
        assertEquals(Op.IS_NOT, remapped.root.children.get(1).op);
        assertEquals(List.of("a"), remapped.resolve(Collections.emptyList(),
                Map.of(Long.MIN_VALUE, List.of("a", "b"), 2L, List.of("b")), key -> key));
    }
}
