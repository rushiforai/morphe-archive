package dev.jason.gboardpatches.extension.backuprestore;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * One-file migration bundle: everything a fresh install needs, in a single archive.
 *
 * <pre>
 * manifest.json   format, schema, creation time and which payloads are inside
 * patches.json    Patches settings (same text as the standalone Patches export)
 * rambler.json    Rambler Enhancements settings (waveform, dictation, voice tools…)
 * gboard-data.zip Gboard personal data written by {@code GboardDataBackupArchive}
 * </pre>
 *
 * <p>Every part is optional so an old single-part export can still be unpacked and a new phone
 * only restores what the bundle actually contains. Parsing is fail-closed: an unknown format, a
 * newer schema or a missing/oversized entry is rejected instead of being restored partially.</p>
 */
public final class GboardMigrationBundle {
    public static final String FORMAT = "gboard.migration.bundle";
    public static final int SCHEMA = 1;
    public static final String CANONICAL_FILE_NAME = "gboard-full-backup.zip";
    public static final String MIME_TYPE = "application/zip";

    static final String MANIFEST_ENTRY = "manifest.json";
    static final String PATCHES_ENTRY = "patches.json";
    static final String RAMBLER_ENTRY = "rambler.json";
    static final String GBOARD_DATA_ENTRY = "gboard-data.zip";

    /** Upper bound for a whole bundle; keeps a corrupted picker result from exhausting the heap. */
    public static final int MAX_BUNDLE_BYTES = 192 * 1024 * 1024;
    static final int MAX_ENTRIES = 16;
    private static final int MAX_TEXT_ENTRY_BYTES = 8 * 1024 * 1024;

    private GboardMigrationBundle() {
    }

    /** The four optional payloads of one bundle. */
    public static final class Parts {
        public final String patchesJson;
        public final String ramblerJson;
        public final byte[] gboardData;
        final long createdAtMs;

        Parts(String patchesJson, String ramblerJson, byte[] gboardData, long createdAtMs) {
            this.patchesJson = patchesJson;
            this.ramblerJson = ramblerJson;
            this.gboardData = gboardData;
            this.createdAtMs = createdAtMs;
        }

        public boolean hasPatches() { return patchesJson != null; }

        public boolean hasRambler() { return ramblerJson != null; }

        public boolean hasGboardData() { return gboardData != null; }

        public boolean isEmpty() { return !hasPatches() && !hasRambler() && !hasGboardData(); }
    }

    /** Builds a bundle; {@code null} parts are simply left out. */
    public static byte[] write(String patchesJson, String ramblerJson, byte[] gboardData)
            throws IOException, JSONException {
        long nowMs = System.currentTimeMillis();
        JSONObject manifest = new JSONObject();
        manifest.put("format", FORMAT);
        manifest.put("schema", SCHEMA);
        manifest.put("createdAtMs", nowMs);
        manifest.put("hasPatches", patchesJson != null);
        manifest.put("hasRambler", ramblerJson != null);
        manifest.put("hasGboardData", gboardData != null && gboardData.length > 0);

        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            putText(zip, MANIFEST_ENTRY, manifest.toString());
            if (patchesJson != null) {
                putText(zip, PATCHES_ENTRY, patchesJson);
            }
            if (ramblerJson != null) {
                putText(zip, RAMBLER_ENTRY, ramblerJson);
            }
            if (gboardData != null && gboardData.length > 0) {
                zip.putNextEntry(new ZipEntry(GBOARD_DATA_ENTRY));
                zip.write(gboardData);
                zip.closeEntry();
            }
        }
        return out.toByteArray();
    }

    /**
     * Reads a bundle, or returns {@code null} when the bytes are not a bundle at all (so callers
     * can fall back to the standalone single-part formats).
     */
    public static Parts read(byte[] archive) throws IOException {
        return read(archive, MAX_BUNDLE_BYTES);
    }

    static Parts read(byte[] archive, int maxBundleBytes) throws IOException {
        if (archive == null || archive.length == 0 || archive.length > maxBundleBytes) {
            return null;
        }
        Map<String, byte[]> entries = new LinkedHashMap<>();
        int entryCount = 0;
        long totalDecompressedBytes = 0L;
        boolean sawUnexpectedEntry = false;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                entryCount++;
                if (entryCount > MAX_ENTRIES) {
                    throw new IOException("Bundle contains too many entries");
                }
                if (entry.isDirectory()) {
                    sawUnexpectedEntry = true;
                    continue;
                }
                String name = entry.getName();
                if (!isKnownEntryName(name)) {
                    sawUnexpectedEntry = true;
                    continue;
                }
                if (entries.containsKey(name)) {
                    throw new IOException("Duplicate bundle entry: " + name);
                }
                int entryLimit = GBOARD_DATA_ENTRY.equals(name)
                        ? maxBundleBytes : Math.min(MAX_TEXT_ENTRY_BYTES, maxBundleBytes);
                long remainingBudget = (long) maxBundleBytes - totalDecompressedBytes;
                if (remainingBudget < 0L) {
                    throw new IOException("Bundle decompressed size exceeded limit");
                }
                int effectiveLimit = (int) Math.min(entryLimit, remainingBudget);
                byte[] bytes = readBounded(zip, effectiveLimit);
                totalDecompressedBytes += bytes.length;
                entries.put(name, bytes);
            }
        } catch (IOException truncated) {
            throw truncated;
        }
        byte[] manifestBytes = entries.get(MANIFEST_ENTRY);
        if (manifestBytes == null) {
            return null;
        }
        JSONObject manifest;
        try {
            manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));
        } catch (JSONException invalid) {
            return null;
        }
        if (!FORMAT.equals(manifest.optString("format", ""))) {
            return null;
        }
        if (sawUnexpectedEntry) {
            throw new IOException("Bundle contains unexpected entries");
        }
        int schema = manifest.optInt("schema", 0);
        if (schema <= 0 || schema > SCHEMA) {
            throw new IOException("Unsupported bundle schema: " + schema);
        }
        String patches = textOf(entries.get(PATCHES_ENTRY));
        String rambler = textOf(entries.get(RAMBLER_ENTRY));
        byte[] gboard = entries.get(GBOARD_DATA_ENTRY);
        if (gboard != null && gboard.length == 0) {
            gboard = null;
        }
        if (manifest.optBoolean("hasPatches", false) && patches == null) {
            throw new IOException("Bundle manifest declares patches.json but entry is missing");
        }
        if (manifest.optBoolean("hasRambler", false) && rambler == null) {
            throw new IOException("Bundle manifest declares rambler.json but entry is missing");
        }
        if (manifest.optBoolean("hasGboardData", false) && gboard == null) {
            throw new IOException("Bundle manifest declares gboard-data.zip but entry is missing");
        }
        Parts parts = new Parts(patches, rambler, gboard,
                manifest.optLong("createdAtMs", 0L));
        if (parts.isEmpty()) {
            throw new IOException("Bundle contains no restorable data");
        }
        return parts;
    }

    private static boolean isKnownEntryName(String name) {
        return MANIFEST_ENTRY.equals(name)
                || PATCHES_ENTRY.equals(name)
                || RAMBLER_ENTRY.equals(name)
                || GBOARD_DATA_ENTRY.equals(name);
    }

    private static void putText(ZipOutputStream zip, String name, String text)
            throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(text.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String textOf(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        String text = new String(bytes, StandardCharsets.UTF_8).trim();
        return text.isEmpty() ? null : text;
    }

    private static byte[] readBounded(ZipInputStream zip, int limit) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[16 * 1024];
        int total = 0;
        int read;
        while ((read = zip.read(chunk)) > 0) {
            total += read;
            if (total > limit) {
                throw new IOException("Bundle entry too large");
            }
            buffer.write(chunk, 0, read);
        }
        return buffer.toByteArray();
    }

    /** True when {@code compressed} looks like a ZIP container (bundle or plain Gboard data). */
    public static boolean looksLikeZip(byte[] bytes) {
        return bytes != null && bytes.length >= 4
                && (bytes[0] & 0xFF) == 0x50 && (bytes[1] & 0xFF) == 0x4B
                && ((bytes[2] & 0xFF) == 0x03 || (bytes[2] & 0xFF) == 0x05
                || (bytes[2] & 0xFF) == 0x07);
    }

    /** Human-readable list of what one bundle holds, for the restore confirmation. */
    public static List<String> describe(Parts parts) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>(3);
        if (parts.hasPatches()) out.add("patches");
        if (parts.hasRambler()) out.add("rambler");
        if (parts.hasGboardData()) out.add("gboard-data");
        return out;
    }
}
