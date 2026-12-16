package app.morphe.extension.shared.patches.developer;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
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
import app.morphe.extension.shared.patches.storage.LocalLibraryIndex;

/**
 * Manages local Phenotype flag snapshots for safe flag experimentation, diffing, and 1-tap rollback.
 */
public final class FlagSnapshotManager {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    private static final String SNAPSHOT_DIR = "morphe_flag_snapshots";
    private static final int MAX_SNAPSHOTS = 15;
    private static final int MAX_SNAPSHOT_BYTES = 2 * 1024 * 1024;
    private static final int MAX_LABEL_LENGTH = 80;

    private FlagSnapshotManager() {}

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
            long now = System.currentTimeMillis();
            String safeLabel = (label != null && !label.trim().isEmpty())
                    ? label.trim() : "Snapshot " + new SimpleDateFormat("MMM dd HH:mm", Locale.US).format(new Date(now));
            String encoded = FlagSnapshotCodec.encode(safeLabel, now, PhenotypeFlagManager.getPrefs(context).getAll());
            File out = writeSnapshotFile(context, now, encoded.getBytes(StandardCharsets.UTF_8));
            FlagSnapshotCodec.Snapshot decoded = FlagSnapshotCodec.decode(encoded);
            return decoded != null ? new SavedSnapshot(out, decoded) : null;
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to save flag snapshot", t);
            return null;
        }
    }

    public static SavedSnapshot importSnapshotJson(Context context, String rawJson) {
        if (context == null || rawJson == null || rawJson.length() > MAX_SNAPSHOT_BYTES) return null;
        String trimmed = rawJson.trim();
        if (trimmed.isEmpty() || trimmed.getBytes(StandardCharsets.UTF_8).length > MAX_SNAPSHOT_BYTES
                || !trimmed.startsWith("{") || !trimmed.endsWith("}")) return null;
        int arrIdx = trimmed.indexOf("\"entries\":[");
        if (arrIdx < 0 || !trimmed.contains("\"label\":")) return null;
        int arrContentStart = arrIdx + "\"entries\":[".length();
        int arrEnd = trimmed.lastIndexOf(']');
        if (arrEnd < arrContentStart) return null;

        FlagSnapshotCodec.Snapshot decoded = FlagSnapshotCodec.decode(trimmed);
        if (decoded == null) return null;
        Map<String, Object> clean = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : decoded.flags.entrySet()) {
            if (e.getKey() != null && !e.getKey().startsWith("_") && e.getValue() != null) {
                clean.put(e.getKey(), e.getValue());
            }
        }
        if (!trimmed.substring(arrContentStart, arrEnd).trim().isEmpty() && clean.isEmpty()) return null;

        try {
            long now = System.currentTimeMillis(), ts = decoded.timestampMs > 0L ? decoded.timestampMs : now;
            String label = sanitizeLabel(decoded.label);
            byte[] canonicalBytes = FlagSnapshotCodec.encode(label, ts, clean).getBytes(StandardCharsets.UTF_8);
            if (canonicalBytes.length > MAX_SNAPSHOT_BYTES) return null;
            return new SavedSnapshot(writeSnapshotFile(context, now, canonicalBytes),
                    new FlagSnapshotCodec.Snapshot(label, ts, clean));
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to import flag snapshot JSON", t);
            return null;
        }
    }

    private static File writeSnapshotFile(Context context, long ts, byte[] bytes) throws Exception {
        File d = dir(context);
        if (!d.exists()) d.mkdirs();
        File out = new File(d, "snap_" + ts + ".json");
        for (int suffix = 1; out.exists(); suffix++) out = new File(d, "snap_" + (ts + suffix) + ".json");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(bytes);
        }
        LocalLibraryIndex.pruneFiles(d, "snap_", ".json", MAX_SNAPSHOTS, 0L);
        return out;
    }

    private static String sanitizeLabel(String rawLabel) {
        if (rawLabel == null) return "Imported Snapshot";
        StringBuilder sb = new StringBuilder(Math.min(rawLabel.length(), MAX_LABEL_LENGTH));
        for (int i = 0; i < rawLabel.length() && sb.length() < MAX_LABEL_LENGTH; i++) {
            char c = rawLabel.charAt(i);
            if (c >= 0x20 && c != 0x7F) sb.append(c);
        }
        String cleaned = sb.toString().trim();
        return cleaned.isEmpty() ? "Imported Snapshot" : cleaned;
    }

    public static List<SavedSnapshot> listSnapshots(Context context) {
        List<SavedSnapshot> list = new ArrayList<>();
        if (context == null) return list;
        try {
            File d = dir(context);
            File[] files = d.exists() ? d.listFiles((f, n) -> n.startsWith("snap_") && n.endsWith(".json")) : null;
            if (files == null || files.length == 0) return list;
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (File f : files) {
                FlagSnapshotCodec.Snapshot s = FlagSnapshotCodec.decode(
                        LocalLibraryIndex.readUtf8File(f, MAX_SNAPSHOT_BYTES));
                if (s != null) list.add(new SavedSnapshot(f, s));
            }
        } catch (Throwable t) {
            Logger.printDebug(() -> "listSnapshots failed: " + t.getMessage());
        }
        return list;
    }

    public static FlagSnapshotCodec.Diff diffAgainstCurrent(Context context, FlagSnapshotCodec.Snapshot snapshot) {
        return (context == null || snapshot == null) ? new FlagSnapshotCodec.Diff()
                : FlagSnapshotCodec.diff(snapshot.flags, PhenotypeFlagManager.getPrefs(context).getAll());
    }

    public static int restoreSnapshot(Context context, FlagSnapshotCodec.Snapshot snapshot) {
        if (context == null || snapshot == null) return 0;
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        SharedPreferences.Editor editor = prefs.edit();
        for (String k : prefs.getAll().keySet()) {
            if (k != null && !k.startsWith("_")) editor.remove(k);
        }
        int applied = 0;
        for (Map.Entry<String, Object> e : snapshot.flags.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (k == null || k.startsWith("_") || v == null) continue;
            if (v instanceof Boolean) editor.putBoolean(k, (Boolean) v);
            else if (v instanceof Long) editor.putLong(k, (Long) v);
            else if (v instanceof Integer) editor.putInt(k, (Integer) v);
            else if (v instanceof Float) editor.putFloat(k, (Float) v);
            else if (v instanceof String) editor.putString(k, (String) v);
            applied++;
        }
        editor.commit();
        return applied;
    }

    public static boolean deleteSnapshot(SavedSnapshot saved) {
        return saved != null && saved.file != null && saved.file.delete();
    }
}
