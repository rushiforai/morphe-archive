package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.io.File;
import java.util.UUID;
import java.util.function.UnaryOperator;

final class SmartPlaylistStore {
    private static volatile long revision;
    private static final Set<Listener> listeners = Collections.newSetFromMap(new WeakHashMap<>());

    private SmartPlaylistStore() {}

    interface Listener { void onChanged(); }

    // Registered and notified on the main thread. The owner retains its own listener.
    static void addListener(Listener listener) { listeners.add(listener); }
    static void removeListener(Listener listener) { listeners.remove(listener); }

    static long revision() { return revision; }

    static String artworkUrl(Context context, SmartPlaylist rule) {
        var file = SmartPlaylistArtwork.file(context, rule.id);
        return file == null ? null : Uri.fromFile(file).toString();
    }

    static void artworkChanged() { changed(); }

    private static void changed() {
        revision++;
        for (Listener listener : new ArrayList<>(listeners)) {
            try {
                listener.onChanged();
            } catch (RuntimeException error) {
                PatchLog.w("SmartPlaylists", "Cannot refresh smart playlists", error);
            }
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("voidhack_smart_playlists", Context.MODE_PRIVATE);
    }

    static List<SmartPlaylist> saved(Context context) {
        return SmartPlaylist.decode(preferences(context).getString("rules", "[]"));
    }

    static List<String> pinnedOrder(Context context) {
        return orderedPins(saved(context), storedPins(context));
    }

    static List<String> pinnedLayout(Context context) {
        List<String> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(preferences(context).getString("pinned_layout", "[]"));
            for (int i = 0; i < array.length(); i++) if (array.optString(i, null) != null) result.add(array.optString(i));
        } catch (JSONException ignored) { }
        return result;
    }

    static void setPinnedLayout(Context context, List<String> layout) {
        preferences(context).edit().putString("pinned_layout", new JSONArray(layout).toString()).apply();
    }

    private static List<String> storedPins(Context context) {
        List<String> ids = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(preferences(context).getString("pinned_order", "[]"));
            for (int i = 0; i < array.length(); i++) {
                Object id = array.get(i);
                if (id instanceof String) ids.add((String) id);
            }
        } catch (JSONException error) {
            PatchLog.w("SmartPlaylists", "Rebuilding pin order from saved rules", error);
        }
        return ids;
    }

    private static List<String> orderedPins(List<SmartPlaylist> rules, List<String> preferred) {
        Set<String> remaining = new LinkedHashSet<>();
        for (SmartPlaylist rule : rules) if (rule.pinned) remaining.add(rule.id);
        List<String> ids = new ArrayList<>();
        for (String id : preferred) if (remaining.remove(id)) ids.add(id);
        ids.addAll(remaining);
        return ids;
    }

    private static void save(Context context, List<SmartPlaylist> rules, List<String> preferred) {
        preferences(context).edit().putString("rules", SmartPlaylist.encode(rules))
                .putString("pinned_order", new JSONArray(orderedPins(rules, preferred)).toString()).apply();
    }

    // All editor and delete callbacks run on the main thread. Read the latest rules
    // before changing one so a stale editor cannot overwrite unrelated changes.
    static boolean update(Context context, SmartPlaylist current, SmartPlaylist replacement) {
        try {
            List<SmartPlaylist> rules = saved(context);
            List<String> pins = orderedPins(rules, storedPins(context));
            if (current == null) {
                rules.add(replacement);
            } else {
                int i = 0;
                while (i < rules.size() && !rules.get(i).id.equals(current.id)) i++;
                if (i == rules.size()) return false;
                if (replacement == null) rules.remove(i);
                else rules.set(i, replacement);
            }
            save(context, rules, pins);
            if (replacement == null) SmartPlaylistArtwork.remove(context, current.id);
            changed();
            return true;
        } catch (RuntimeException error) {
            storageFailure(context, error);
            return false;
        }
    }

    static SmartPlaylist updateById(Context context, String id, UnaryOperator<SmartPlaylist> transform) {
        try {
            List<SmartPlaylist> rules = saved(context);
            for (int i = 0; i < rules.size(); i++) {
                SmartPlaylist current = rules.get(i);
                if (!current.id.equals(id)) continue;
                SmartPlaylist replacement = transform.apply(current);
                if (replacement == null || !id.equals(replacement.id)) {
                    throw new IllegalArgumentException("Invalid smart playlist replacement");
                }
                List<String> pins = orderedPins(rules, storedPins(context));
                rules.set(i, replacement);
                save(context, rules, pins);
                changed();
                return replacement;
            }
        } catch (RuntimeException error) {
            storageFailure(context, error);
        }
        return null;
    }

    private static void storageFailure(Context context, RuntimeException error) {
        PatchLog.w("SmartPlaylists", "Cannot update saved rules", error);
        Toast.makeText(context, LibraryStrings.text(context, "smart_storage_failed"), Toast.LENGTH_LONG).show();
    }

    static boolean setPinned(Context context, String id, boolean pinned) {
        if (pinned && pinnedOrder(context).size() >= SmartPlaylistPinPolicy.MAX_PINS) return false;
        return updateById(context, id, rule -> rule.withPinned(pinned)) != null;
    }

    static void setPinnedOrder(Context context, List<String> orderedIds) {
        List<SmartPlaylist> rules = saved(context);
        List<String> preferred = new ArrayList<>(orderedIds);
        preferred.addAll(storedPins(context));
        preferences(context).edit().putString("pinned_order", new JSONArray(orderedPins(rules, preferred)).toString())
                .apply();
        changed();
    }

    static void applyRestore(Context context, List<SmartPlaylist> imported, List<String> importedPinOrder,
                             boolean replaceAll) {
        List<SmartPlaylist> local = saved(context);
        Map<String, SmartPlaylist> merged = new LinkedHashMap<>();
        List<String> pins = new ArrayList<>();
        if (!replaceAll) {
            for (SmartPlaylist rule : local) merged.put(rule.id, rule);
            pins.addAll(orderedPins(local, storedPins(context)));
        }
        Set<String> seen = new HashSet<>();
        for (SmartPlaylist rule : imported) {
            if (!seen.add(rule.id)) throw new IllegalArgumentException("Repeated smart playlist");
            merged.put(rule.id, rule);
        }
        pins.addAll(orderedPins(imported, importedPinOrder));
        save(context, new ArrayList<>(merged.values()), pins);
        if (replaceAll) {
            for (SmartPlaylist rule : local) {
                if (!merged.containsKey(rule.id)) SmartPlaylistArtwork.remove(context, rule.id);
            }
        }
        changed();
    }

    /** Publishes a restore as one preferences transaction. Staged files are owned by this method. */
    static boolean applyRestoreAtomic(Context context, List<SmartPlaylist> imported, List<String> importedPinOrder,
                                      boolean replaceAll, Map<String, File> staged) {
        SharedPreferences rulesPrefs = preferences(context);
        SharedPreferences artworkPrefs = context.getSharedPreferences("voidhack_smart_artwork", Context.MODE_PRIVATE);
        Map<String, ?> oldArtwork = new LinkedHashMap<>(artworkPrefs.getAll());
        String oldRules = rulesPrefs.getString("rules", "[]");
        String oldPins = rulesPrefs.getString("pinned_order", "[]");
        List<SmartPlaylist> local = saved(context);
        Map<String, SmartPlaylist> merged = new LinkedHashMap<>();
        List<String> pins = new ArrayList<>();
        if (!replaceAll) {
            for (SmartPlaylist rule : local) merged.put(rule.id, rule);
            pins.addAll(orderedPins(local, storedPins(context)));
        }
        Set<String> seen = new HashSet<>();
        for (SmartPlaylist rule : imported) {
            if (!seen.add(rule.id)) throw new IllegalArgumentException("Repeated smart playlist");
            merged.put(rule.id, rule);
        }
        pins.addAll(orderedPins(imported, importedPinOrder));
        Map<String, File> published = new LinkedHashMap<>();
        try {
            for (SmartPlaylist rule : imported) {
                File source = staged.get(rule.id);
                if (source == null) continue;
                File destination = new File(new File(context.getFilesDir(), "voidhack_smart_artwork"),
                        "restore-" + UUID.randomUUID() + ".jpg");
                if (!source.renameTo(destination)) throw new IllegalStateException("Cannot publish artwork");
                published.put(rule.id, destination);
            }
            SharedPreferences.Editor art = artworkPrefs.edit();
            if (replaceAll) art.clear();
            for (SmartPlaylist rule : imported) {
                File next = published.get(rule.id);
                if (next == null) art.remove(rule.id); else art.putString(rule.id, next.getName());
            }
            if (!art.commit()) throw new IllegalStateException("Cannot commit artwork preferences");
            SharedPreferences.Editor ruleEdit = rulesPrefs.edit()
                    .putString("rules", SmartPlaylist.encode(new ArrayList<>(merged.values())))
                    .putString("pinned_order", new JSONArray(orderedPins(new ArrayList<>(merged.values()), pins)).toString());
            if (!ruleEdit.commit()) throw new IllegalStateException("Cannot commit playlist preferences");
            SmartPlaylistArtwork.pruneOrphans(context, merged.keySet());
            for (SmartPlaylist rule : imported) SmartPlaylistArtwork.bumpGeneration(rule.id);
            changed();
            return true;
        } catch (RuntimeException failure) {
            rulesPrefs.edit().putString("rules", oldRules).putString("pinned_order", oldPins).commit();
            SharedPreferences.Editor rollback = artworkPrefs.edit().clear();
            for (Map.Entry<String, ?> entry : oldArtwork.entrySet()) if (entry.getValue() instanceof String)
                rollback.putString(entry.getKey(), (String) entry.getValue());
            rollback.commit();
            for (File fresh : published.values()) fresh.delete();
            throw failure;
        }
    }

    // SAF streams may be non-seekable. Run I/O on the worker before applying a restore on the UI thread.
    static SmartPlaylistBackupArchive.BackupBundle readBackup(Context context, Uri uri) throws IOException {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) throw new IOException("Cannot open backup");
            return SmartPlaylistBackupArchive.read(input);
        }
    }

    static void writeBackup(Context context, Uri uri, SmartPlaylistBackupArchive.BackupBundle bundle)
            throws IOException {
        try (OutputStream output = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (output == null) throw new IOException("Cannot create backup");
            SmartPlaylistBackupArchive.writeZip(output, bundle);
        }
    }
}
