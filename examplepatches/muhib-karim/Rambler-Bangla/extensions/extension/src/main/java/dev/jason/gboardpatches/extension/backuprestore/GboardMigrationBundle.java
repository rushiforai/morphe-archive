package dev.jason.gboardpatches.extension.backuprestore;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** One-file migration bundle: everything a fresh install needs, in a single archive. */
public final class GboardMigrationBundle {
    public static final String FORMAT = "gboard.migration.bundle", CANONICAL_FILE_NAME = "gboard-full-backup.zip", MIME_TYPE = "application/zip";
    public static final int SCHEMA = 1, MAX_BUNDLE_BYTES = 192 * 1024 * 1024;
    static final String MANIFEST_ENTRY = "manifest.json", PATCHES_ENTRY = "patches.json", RAMBLER_ENTRY = "rambler.json", GBOARD_DATA_ENTRY = "gboard-data.zip";
    static final int MAX_ENTRIES = 16;
    private static final int MAX_TEXT_ENTRY_BYTES = 8 * 1024 * 1024;

    private GboardMigrationBundle() { }

    public static final class Parts {
        public final String patchesJson, ramblerJson; public final byte[] gboardData; final long createdAtMs;
        Parts(String p, String r, byte[] g, long ts) { patchesJson = p; ramblerJson = r; gboardData = g; createdAtMs = ts; }
        public boolean hasPatches() { return patchesJson != null; }
        public boolean hasRambler() { return ramblerJson != null; }
        public boolean hasGboardData() { return gboardData != null; }
        public boolean isEmpty() { return !hasPatches() && !hasRambler() && !hasGboardData(); }
    }

    public static byte[] write(String patchesJson, String ramblerJson, byte[] gboardData) throws IOException, JSONException {
        JSONObject manifest = new JSONObject().put("format", FORMAT).put("schema", SCHEMA).put("createdAtMs", System.currentTimeMillis())
                .put("hasPatches", patchesJson != null).put("hasRambler", ramblerJson != null)
                .put("hasGboardData", gboardData != null && gboardData.length > 0);
        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            putBytes(zip, MANIFEST_ENTRY, manifest.toString().getBytes(StandardCharsets.UTF_8));
            if (patchesJson != null) putBytes(zip, PATCHES_ENTRY, patchesJson.getBytes(StandardCharsets.UTF_8));
            if (ramblerJson != null) putBytes(zip, RAMBLER_ENTRY, ramblerJson.getBytes(StandardCharsets.UTF_8));
            if (gboardData != null && gboardData.length > 0) putBytes(zip, GBOARD_DATA_ENTRY, gboardData);
        }
        return out.toByteArray();
    }

    public static Parts read(byte[] archive) throws IOException { return read(archive, MAX_BUNDLE_BYTES); }

    static Parts read(byte[] archive, int maxBundleBytes) throws IOException {
        if (archive == null || archive.length == 0 || archive.length > maxBundleBytes) return null;
        Map<String, byte[]> entries = new LinkedHashMap<>();
        int count = 0; long totalBytes = 0L; boolean unexpected = false;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
            for (ZipEntry e; (e = zip.getNextEntry()) != null;) {
                if (++count > MAX_ENTRIES) throw new IOException("Bundle contains too many entries");
                String name = e.getName();
                if (e.isDirectory() || (!MANIFEST_ENTRY.equals(name) && !PATCHES_ENTRY.equals(name)
                        && !RAMBLER_ENTRY.equals(name) && !GBOARD_DATA_ENTRY.equals(name))) { unexpected = true; continue; }
                if (entries.containsKey(name)) throw new IOException("Duplicate bundle entry: " + name);
                int entryLimit = GBOARD_DATA_ENTRY.equals(name) ? maxBundleBytes : Math.min(MAX_TEXT_ENTRY_BYTES, maxBundleBytes);
                long rem = (long) maxBundleBytes - totalBytes;
                if (rem < 0L) throw new IOException("Bundle decompressed size exceeded limit");
                byte[] bytes = readBounded(zip, (int) Math.min(entryLimit, rem));
                totalBytes += bytes.length; entries.put(name, bytes);
            }
        }
        byte[] manifestBytes = entries.get(MANIFEST_ENTRY);
        if (manifestBytes == null) return null;
        JSONObject m;
        try { m = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8)); } catch (JSONException invalid) { return null; }
        if (!FORMAT.equals(m.optString("format", ""))) return null;
        if (unexpected) throw new IOException("Bundle contains unexpected entries");
        int schema = m.optInt("schema", 0);
        if (schema <= 0 || schema > SCHEMA) throw new IOException("Unsupported bundle schema: " + schema);
        String patches = textOf(entries.get(PATCHES_ENTRY)), rambler = textOf(entries.get(RAMBLER_ENTRY));
        byte[] gboard = entries.get(GBOARD_DATA_ENTRY);
        if (gboard != null && gboard.length == 0) gboard = null;
        if (m.optBoolean("hasPatches", false) && patches == null) throw new IOException("Bundle manifest declares patches.json but entry is missing");
        if (m.optBoolean("hasRambler", false) && rambler == null) throw new IOException("Bundle manifest declares rambler.json but entry is missing");
        if (m.optBoolean("hasGboardData", false) && gboard == null) throw new IOException("Bundle manifest declares gboard-data.zip but entry is missing");
        Parts parts = new Parts(patches, rambler, gboard, m.optLong("createdAtMs", 0L));
        if (parts.isEmpty()) throw new IOException("Bundle contains no restorable data");
        return parts;
    }

    private static void putBytes(ZipOutputStream zip, String name, byte[] bytes) throws IOException {
        zip.putNextEntry(new ZipEntry(name)); zip.write(bytes); zip.closeEntry();
    }

    private static String textOf(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return null;
        String text = new String(bytes, StandardCharsets.UTF_8).trim();
        return text.isEmpty() ? null : text;
    }

    private static byte[] readBounded(ZipInputStream zip, int limit) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] chunk = new byte[16 * 1024]; int total = 0;
        for (int n; (n = zip.read(chunk)) > 0;) {
            total += n; if (total > limit) throw new IOException("Bundle entry too large");
            buf.write(chunk, 0, n);
        }
        return buf.toByteArray();
    }

    public static boolean looksLikeZip(byte[] b) {
        return b != null && b.length >= 4 && (b[0] & 0xFF) == 0x50 && (b[1] & 0xFF) == 0x4B
                && ((b[2] & 0xFF) == 0x03 || (b[2] & 0xFF) == 0x05 || (b[2] & 0xFF) == 0x07);
    }

    public static List<String> describe(Parts parts) {
        List<String> out = new ArrayList<>(3);
        if (parts.hasPatches()) out.add("patches");
        if (parts.hasRambler()) out.add("rambler");
        if (parts.hasGboardData()) out.add("gboard-data");
        return out;
    }
}
