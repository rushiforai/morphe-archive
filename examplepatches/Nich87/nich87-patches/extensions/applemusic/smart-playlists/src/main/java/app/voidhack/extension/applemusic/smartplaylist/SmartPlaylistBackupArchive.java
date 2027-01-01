package app.voidhack.extension.applemusic.smartplaylist;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PushbackInputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

final class SmartPlaylistBackupArchive {
    static final String FORMAT = "app.voidhack.applemusic.smartplaylists";
    static final int VERSION = 1;
    static final String MANIFEST_ENTRY = "manifest.json";
    static final String ARTWORK_PREFIX = "artwork/";
    static final int MAX_ENTRIES = 512;
    static final int MAX_MANIFEST_BYTES = 8 * 1024 * 1024;
    static final int MAX_ARTWORK_BYTES = 8 * 1024 * 1024;
    static final int MAX_TOTAL_BYTES = 64 * 1024 * 1024;
    static final int MAX_PLAYLISTS = 256;
    private static final Pattern ARTWORK_PATH = Pattern.compile(ARTWORK_PREFIX + "[A-Za-z0-9_-]+[.]jpg");

    private SmartPlaylistBackupArchive() {}

    static final class BackupBundle {
        final long exportedAt;
        final List<SmartPlaylist> playlists;
        final List<String> pinnedIds;
        final Map<Long, String> sourcePlaylists;
        final Map<String, byte[]> artworkBytes;

        BackupBundle(long exportedAt, List<SmartPlaylist> playlists, List<String> pinnedIds,
                     Map<Long, String> sourcePlaylists, Map<String, byte[]> artworkBytes) {
            this.exportedAt = exportedAt;
            this.playlists = Collections.unmodifiableList(new ArrayList<>(playlists));
            this.pinnedIds = Collections.unmodifiableList(new ArrayList<>(pinnedIds));
            this.sourcePlaylists = Collections.unmodifiableMap(new LinkedHashMap<>(sourcePlaylists));
            this.artworkBytes = Collections.unmodifiableMap(new LinkedHashMap<>(artworkBytes));
        }
    }

    static final class RemapResult {
        final List<SmartPlaylist> playlists;
        final int remappedReferences, unresolvedReferences;

        RemapResult(List<SmartPlaylist> playlists, int remapped, int unresolved) {
            this.playlists = Collections.unmodifiableList(playlists);
            remappedReferences = remapped;
            unresolvedReferences = unresolved;
        }
    }

    static void writeZip(OutputStream out, BackupBundle bundle) throws IOException {
        validate(bundle);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        byte[] manifest;
        try {
            JSONObject sources = new JSONObject();
            for (Map.Entry<Long, String> source : bundle.sourcePlaylists.entrySet()) {
                sources.put(source.getKey().toString(), source.getValue());
            }
            JSONObject root = new JSONObject().put("format", FORMAT).put("version", VERSION)
                    .put("exportedAt", bundle.exportedAt).put("pinnedIds", new JSONArray(bundle.pinnedIds))
                    .put("sourcePlaylists", sources).put("playlists", SmartPlaylist.encodeRows(bundle.playlists));
            if (!bundle.artworkBytes.isEmpty()) {
                JSONObject files = new JSONObject();
                for (Map.Entry<String, byte[]> image : bundle.artworkBytes.entrySet()) {
                    String path = ARTWORK_PREFIX + entries.size() + ".jpg";
                    files.put(image.getKey(), path);
                    entries.put(path, image.getValue());
                }
                root.put("artworkFiles", files);
            }
            manifest = root.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Cannot encode smart playlists", error);
        }
        int total = manifest.length;
        if (total > MAX_MANIFEST_BYTES) throw new IOException("Manifest too large");
        for (byte[] image : entries.values()) {
            total += image.length;
            if (total > MAX_TOTAL_BYTES) throw new IOException("Backup too large");
        }
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            writeEntry(zip, MANIFEST_ENTRY, manifest);
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                writeEntry(zip, entry.getKey(), entry.getValue());
            }
        }
    }

    private static void writeEntry(ZipOutputStream zip, String path, byte[] bytes) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(bytes);
        zip.closeEntry();
    }

    static BackupBundle read(InputStream in) throws IOException {
        PushbackInputStream input = new PushbackInputStream(in, 2);
        int first = input.read(), second = input.read();
        if (second >= 0) input.unread(second);
        if (first >= 0) input.unread(first);
        Map<String, byte[]> entries = new HashMap<>();
        try {
            byte[] manifest;
            if (first == 'P' && second == 'K') {
                readZip(input, entries);
                manifest = entries.remove(MANIFEST_ENTRY);
                if (manifest == null) throw new IOException("Missing manifest");
            } else {
                manifest = readBytes(input, MAX_MANIFEST_BYTES);
            }
            String json = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(manifest)).toString();
            if (json.startsWith("\ufeff")) json = json.substring(1);
            JSONTokener tokens = new JSONTokener(json);
            JSONObject root = new JSONObject(tokens);
            if (tokens.nextClean() != 0 || json.indexOf(0) >= 0) throw new IOException("Invalid manifest data");
            return decode(root, entries);
        } catch (JSONException | IllegalArgumentException error) {
            throw new IOException("Invalid smart playlist backup", error);
        } catch (StackOverflowError tooDeep) {
            // Android's JSONTokener recursively parses groups before the rule depth check can run.
            throw new IOException("Manifest nesting too deep", tooDeep);
        }
    }

    private static void readZip(InputStream input, Map<String, byte[]> entries) throws IOException {
        int remaining = MAX_TOTAL_BYTES;
        Set<String> seen = new HashSet<>();
        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String path = entry.getName();
                if (!seen.add(path) || seen.size() > MAX_ENTRIES) throw new IOException("Invalid ZIP entries");
                int limit;
                if (MANIFEST_ENTRY.equals(path)) limit = MAX_MANIFEST_BYTES;
                else if (ARTWORK_PATH.matcher(path).matches()) limit = MAX_ARTWORK_BYTES;
                else if (ARTWORK_PREFIX.equals(path)) limit = 0;
                else throw new IOException("Invalid ZIP entry path");
                limit = Math.min(remaining, limit);
                if (entry.getSize() > limit) throw new IOException("ZIP entry too large");
                byte[] bytes = readBytes(zip, limit);
                remaining -= bytes.length;
                if (!entry.isDirectory()) entries.put(path, bytes);
            }
        }
    }

    private static byte[] readBytes(InputStream in, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
            if (count > limit - out.size()) throw new IOException("Backup exceeds size limit");
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    private static BackupBundle decode(JSONObject root, Map<String, byte[]> entries) throws JSONException, IOException {
        if (!FORMAT.equals(root.get("format")) || !Integer.valueOf(VERSION).equals(root.get("version"))) {
            throw new IOException("Unsupported smart playlist backup");
        }
        Object time = root.get("exportedAt");
        if (!(time instanceof Long || time instanceof Integer)) throw new IOException("Invalid export timestamp");
        JSONArray rows = root.getJSONArray("playlists");
        if (rows.length() > MAX_PLAYLISTS) throw new IOException("Too many playlists");
        List<SmartPlaylist> playlists = SmartPlaylist.decodeRows(rows);
        JSONArray pins = root.getJSONArray("pinnedIds");
        if (pins.length() > playlists.size()) throw new IOException("Too many pins");
        List<String> pinnedIds = new ArrayList<>();
        for (int i = 0; i < pins.length(); i++) {
            Object id = pins.get(i);
            if (!(id instanceof String)) throw new IOException("Invalid pin");
            pinnedIds.add((String) id);
        }
        Map<Long, String> sources = new LinkedHashMap<>();
        JSONObject names = root.getJSONObject("sourcePlaylists");
        for (Iterator<String> keys = names.keys(); keys.hasNext();) {
            String key = keys.next();
            long pid = Long.parseLong(key);
            Object name = names.get(key);
            if (!Long.toString(pid).equals(key) || !(name instanceof String)) throw new IOException("Invalid source");
            sources.put(pid, (String) name);
        }
        Map<String, byte[]> artwork = new LinkedHashMap<>();
        if (root.has("artworkFiles")) {
            JSONObject files = root.getJSONObject("artworkFiles");
            for (Iterator<String> ids = files.keys(); ids.hasNext();) {
                String id = ids.next();
                byte[] bytes = entries.remove(files.get(id));
                if (bytes == null) throw new IOException("Missing or repeated artwork entry");
                artwork.put(id, bytes);
            }
        }
        if (!entries.isEmpty()) throw new IOException("Unreferenced artwork");
        BackupBundle bundle = new BackupBundle(((Number) time).longValue(), playlists, pinnedIds, sources, artwork);
        validate(bundle);
        return bundle;
    }

    private static void validate(BackupBundle bundle) throws IOException {
        if (bundle.exportedAt < 0 || bundle.playlists.size() > MAX_PLAYLISTS) throw new IOException("Invalid backup");
        Set<String> ids = new HashSet<>(), pinned = new HashSet<>();
        for (SmartPlaylist rule : bundle.playlists) {
            if (rule == null || !ids.add(rule.id)) throw new IOException("Invalid or repeated playlist");
            if (rule.pinned) pinned.add(rule.id);
        }
        for (String pin : bundle.pinnedIds) {
            if (!pinned.remove(pin)) throw new IOException("Invalid or repeated pin");
        }
        if (!pinned.isEmpty()) throw new IOException("Missing pin");
        for (Map.Entry<Long, String> source : bundle.sourcePlaylists.entrySet()) {
            if (source.getKey() == null || source.getKey() == 0 || source.getValue() == null
                    || source.getValue().trim().isEmpty()) throw new IOException("Invalid source playlist");
        }
        for (Map.Entry<String, byte[]> image : bundle.artworkBytes.entrySet()) {
            byte[] bytes = image.getValue();
            if (!ids.contains(image.getKey()) || bytes == null || bytes.length == 0 || bytes.length > MAX_ARTWORK_BYTES) {
                throw new IOException("Invalid artwork");
            }
        }
    }

    static RemapResult remapSources(List<SmartPlaylist> playlists, Map<Long, String> backupSourceNames,
                                    Map<Long, String> currentLibraryPlaylists) {
        Map<String, Long> exact = new HashMap<>();
        Map<String, Long> folded = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Map.Entry<Long, String> source : currentLibraryPlaylists.entrySet()) {
            String name = source.getValue();
            if (name == null || name.trim().isEmpty() || source.getKey() == 0) continue;
            // Zero is never a valid PID and marks an ambiguous match.
            exact.merge(name, source.getKey(), (a, b) -> 0L);
            folded.merge(name.trim(), source.getKey(), (a, b) -> 0L);
        }
        List<SmartPlaylist> result = new ArrayList<>();
        int remapped = 0, unresolved = 0;
        for (SmartPlaylist rule : playlists) {
            Map<Long, Long> replacements = new HashMap<>();
            for (long pid : rule.referencedPlaylistPids()) {
                if (currentLibraryPlaylists.containsKey(pid)) continue;
                String name = backupSourceNames.get(pid);
                Long match = exact.get(name);
                if (match == null && name != null && !name.trim().isEmpty()) match = folded.get(name.trim());
                if (match == null || match == 0) {
                    unresolved++;
                } else {
                    replacements.put(pid, match);
                    remapped++;
                }
            }
            result.add(rule.remapPlaylists(replacements));
        }
        return new RemapResult(result, remapped, unresolved);
    }
}
