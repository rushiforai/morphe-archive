package app.morphe.extension.shared.patches.developer;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;

/**
 * Manages local Phenotype flag snapshots for safe flag experimentation, diffing, and 1-tap rollback.
 *
 * <p>Stored in app-private files ({@code files/morphe_flag_snapshots/}). Zero files are created
 * until the user explicitly saves a snapshot.
 */
public final class FlagSnapshotManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    private static final String SNAPSHOT_DIR = "morphe_flag_snapshots";
    private static final int MAX_SNAPSHOTS = 15;
    private static final int MAX_SNAPSHOT_BYTES = 2 * 1024 * 1024;
    private static final int MAX_LABEL_LENGTH = 80;

    private FlagSnapshotManager() {
    }

    public static final class SavedSnapshot {
        public final File file;
        public final FlagSnapshotCodec.Snapshot snapshot;

        SavedSnapshot(File file, FlagSnapshotCodec.Snapshot snapshot) {
            this.file = file;
            this.snapshot = snapshot;
        }
    }

    private static File dir(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), SNAPSHOT_DIR);
    }

    public static SavedSnapshot saveSnapshot(Context context, String label) {
        if (context == null) return null;
        try {
            SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
            Map<String, ?> all = prefs.getAll();
            long now = System.currentTimeMillis();
            String safeLabel = (label != null && !label.trim().isEmpty())
                    ? label.trim()
                    : "Snapshot " + new SimpleDateFormat("MMM dd HH:mm", Locale.US).format(new Date(now));
            String encoded = FlagSnapshotCodec.encode(safeLabel, now, all);

            File d = dir(context);
            if (!d.exists()) {
                d.mkdirs();
            }
            File out = new File(d, "snap_" + now + ".json");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(encoded.getBytes(StandardCharsets.UTF_8));
            }
            pruneOld(d);
            FlagSnapshotCodec.Snapshot decoded = FlagSnapshotCodec.decode(encoded);
            return decoded != null ? new SavedSnapshot(out, decoded) : null;
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to save flag snapshot", t);
            return null;
        }
    }

    /**
     * Validates and imports a serialized flag snapshot JSON string (as exported by
     * {@link FlagSnapshotCodec#encode}) into app-private snapshot storage.
     *
     * @return the persisted {@link SavedSnapshot}, or {@code null} if {@code rawJson} is empty,
     *         malformed, or cannot be written.
     */
    public static SavedSnapshot importSnapshotJson(Context context, String rawJson) {
        if (context == null || rawJson == null) return null;
        if (rawJson.length() > MAX_SNAPSHOT_BYTES) return null;
        String trimmed = rawJson.trim();
        if (trimmed.isEmpty() || trimmed.getBytes(StandardCharsets.UTF_8).length > MAX_SNAPSHOT_BYTES) return null;
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null;
        int arrIdx = trimmed.indexOf("\"entries\":[");
        if (arrIdx < 0 || !trimmed.contains("\"label\":")) return null;
        int arrContentStart = arrIdx + "\"entries\":[".length();
        int arrEnd = trimmed.lastIndexOf(']');
        if (arrEnd < arrContentStart) return null;

        FlagSnapshotCodec.Snapshot decoded = FlagSnapshotCodec.decode(trimmed);
        if (decoded == null) return null;
        Map<String, Object> cleanFlags = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : decoded.flags.entrySet()) {
            String key = e.getKey();
            Object val = e.getValue();
            if (key != null && !key.startsWith("_") && val != null) {
                cleanFlags.put(key, val);
            }
        }
        String entriesSlice = trimmed.substring(arrContentStart, arrEnd).trim();
        if (!entriesSlice.isEmpty() && cleanFlags.isEmpty()) {
            return null;
        }

        try {
            long now = System.currentTimeMillis();
            long ts = decoded.timestampMs > 0L ? decoded.timestampMs : now;
            String label = sanitizeLabel(decoded.label);
            String canonical = FlagSnapshotCodec.encode(label, ts, cleanFlags);
            byte[] canonicalBytes = canonical.getBytes(StandardCharsets.UTF_8);
            if (canonicalBytes.length > MAX_SNAPSHOT_BYTES) {
                return null;
            }

            File d = dir(context);
            if (!d.exists()) {
                d.mkdirs();
            }
            File out = new File(d, "snap_" + now + ".json");
            int suffix = 1;
            while (out.exists()) {
                out = new File(d, "snap_" + (now + suffix++) + ".json");
            }
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(canonicalBytes);
            }
            pruneOld(d);
            return new SavedSnapshot(out, new FlagSnapshotCodec.Snapshot(label, ts, cleanFlags));
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to import flag snapshot JSON", t);
            return null;
        }
    }

    private static String sanitizeLabel(String rawLabel) {
        if (rawLabel == null) return "Imported Snapshot";
        StringBuilder sb = new StringBuilder(Math.min(rawLabel.length(), MAX_LABEL_LENGTH));
        for (int i = 0; i < rawLabel.length() && sb.length() < MAX_LABEL_LENGTH; i++) {
            char c = rawLabel.charAt(i);
            if (c >= 0x20 && c != 0x7F) {
                sb.append(c);
            }
        }
        String cleaned = sb.toString().trim();
        return cleaned.isEmpty() ? "Imported Snapshot" : cleaned;
    }

    public static List<SavedSnapshot> listSnapshots(Context context) {
        List<SavedSnapshot> list = new ArrayList<>();
        if (context == null) return list;
        try {
            File d = dir(context);
            if (!d.exists()) return list;
            File[] files = d.listFiles((f, name) -> name.startsWith("snap_") && name.endsWith(".json"));
            if (files == null || files.length == 0) return list;
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (File f : files) {
                String content = readUtf8(f);
                FlagSnapshotCodec.Snapshot s = FlagSnapshotCodec.decode(content);
                if (s != null) {
                    list.add(new SavedSnapshot(f, s));
                }
            }
        } catch (Throwable t) {
            Logger.printDebug(() -> "listSnapshots failed: " + t.getMessage());
        }
        return list;
    }

    public static FlagSnapshotCodec.Diff diffAgainstCurrent(Context context, FlagSnapshotCodec.Snapshot snapshot) {
        if (context == null || snapshot == null) return new FlagSnapshotCodec.Diff();
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        return FlagSnapshotCodec.diff(snapshot.flags, prefs.getAll());
    }

    public static int restoreSnapshot(Context context, FlagSnapshotCodec.Snapshot snapshot) {
        if (context == null || snapshot == null) return 0;
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        SharedPreferences.Editor editor = prefs.edit();
        // Remove all non-internal keys first so snapshot restore is exact.
        for (String existingKey : prefs.getAll().keySet()) {
            if (existingKey != null && !existingKey.startsWith("_")) {
                editor.remove(existingKey);
            }
        }
        int applied = 0;
        for (Map.Entry<String, Object> e : snapshot.flags.entrySet()) {
            String key = e.getKey();
            Object val = e.getValue();
            if (key == null || key.startsWith("_") || val == null) continue;
            if (val instanceof Boolean) {
                editor.putBoolean(key, (Boolean) val);
            } else if (val instanceof Long) {
                editor.putLong(key, (Long) val);
            } else if (val instanceof Integer) {
                editor.putInt(key, (Integer) val);
            } else if (val instanceof Float) {
                editor.putFloat(key, (Float) val);
            } else if (val instanceof String) {
                editor.putString(key, (String) val);
            }
            applied++;
        }
        editor.commit();
        return applied;
    }

    public static boolean deleteSnapshot(SavedSnapshot saved) {
        return saved != null && saved.file != null && saved.file.delete();
    }

    private static void pruneOld(File d) {
        File[] files = d.listFiles((f, name) -> name.startsWith("snap_") && name.endsWith(".json"));
        if (files == null || files.length <= MAX_SNAPSHOTS) return;
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (int i = MAX_SNAPSHOTS; i < files.length; i++) {
            files[i].delete();
        }
    }

    private static String readUtf8(File f) throws Exception {
        byte[] buf = new byte[(int) Math.min(f.length(), 2 * 1024 * 1024L)];
        try (FileInputStream fis = new FileInputStream(f)) {
            int off = 0;
            while (off < buf.length) {
                int r = fis.read(buf, off, buf.length - off);
                if (r < 0) break;
                off += r;
            }
            return new String(buf, 0, off, StandardCharsets.UTF_8);
        }
    }
}
