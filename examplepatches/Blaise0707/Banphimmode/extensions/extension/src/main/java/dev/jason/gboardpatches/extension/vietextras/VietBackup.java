package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupBinding;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupManager;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupResults;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupTargetBinding;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * One ZIP file with stickers. A pack for friends has nothing else; a backup also has the settings,
 * the shortcuts and what Gboard has learned. Everything here takes time, so off the main thread.
 */
final class VietBackup {
    static final String MIME = "application/zip";
    private static final String FORMAT = "gboard-viet";
    private static final int VERSION = 1;
    private static final String INDEX = "viet.json";
    private static final String GBOARD = "gboard.zip";
    private static final String MEMORY = "memory.txt";
    private static final String PICTURES = "stickers/";
    private static final String SHARED = "viet_extras_shared";
    private static final String SHORTCUTS = ExtrasSettings.KEY_SHORTCUTS;
    private static final int MOST_STICKERS = 3000;
    private static final int LARGEST_INDEX = 8 * 1024 * 1024;
    private static final int LARGEST_PICTURE = 20 * 1024 * 1024;
    private static final long LARGEST_FILE = 1024L * 1024 * 1024;

    private VietBackup() {
    }

    /** What is in a file, to be shown before anything is changed. */
    static final class Content {
        final File file;
        final boolean backup;
        final int stickers;
        final int shortcuts;

        private Content(File file, boolean backup, int stickers, int shortcuts) {
            this.file = file;
            this.backup = backup;
            this.stickers = stickers;
            this.shortcuts = shortcuts;
        }
    }

    static final class Result {
        int added;
        int known;
        int broken;
        boolean settings;
        /** Null if there was nothing of Gboard's, else whether all of it went well. */
        Boolean gboard;
    }

    // Writing

    /** Everything. Returns false if Gboard's own data could not be added. */
    static boolean writeBackup(Context context, OutputStream output) throws Exception {
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            JSONObject index = index("backup");
            index.put("stickers", writeStickers(context, StickerStore.list(context), zip));
            SharedPreferences prefs = ExtrasSettings.prefs(context);
            index.put(SHORTCUTS, prefs.getString(SHORTCUTS, ""));
            index.put("settings", toJson(prefs, true));
            index.put("patches", toJson(GboardPatchesSettings.preferences(context), false));
            write(zip, MEMORY, TypingMemory.export(context).getBytes(StandardCharsets.UTF_8));
            boolean complete = true;
            try {
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                GboardDataBackupBinding binding = GboardDataBackupTargetBinding.resolveOrNull();
                if (binding == null) throw new IOException("no backup in this Gboard");
                GboardDataBackupResults.Export result =
                        GboardDataBackupManager.export(context, binding, data, null);
                complete = result.getFailures().isEmpty();
                if (!complete) Log.w(KeyboardHost.TAG, "left out " + result.getFailures());
                write(zip, GBOARD, data.toByteArray());
            } catch (Throwable t) {
                Log.w(KeyboardHost.TAG, "without Gboard's data", t);
                complete = false;
            }
            write(zip, INDEX, index.toString().getBytes(StandardCharsets.UTF_8));
            return complete;
        }
    }

    /** A file with these stickers only, to be handed to another app. */
    static Uri sharePack(Context context, List<String> ids) throws IOException, JSONException {
        File directory = shared(context);
        // Only the last one is kept.
        File[] old = directory.listFiles();
        if (old != null) for (File file : old) file.delete();
        File file = new File(directory, "sticker-" + ids.size() + "-"
                + System.currentTimeMillis() / 1000 + ".zip");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            JSONObject index = index("pack");
            index.put("stickers", writeStickers(context, ids, zip));
            write(zip, INDEX, index.toString().getBytes(StandardCharsets.UTF_8));
        }
        return GboardStickerProvider.uri(context, file);
    }

    static File shared(Context context) {
        File directory = new File(context.getCacheDir(), SHARED);
        directory.mkdirs();
        return directory;
    }

    private static JSONObject index(String kind) throws JSONException {
        return new JSONObject().put("format", FORMAT).put("version", VERSION).put("kind", kind);
    }

    private static JSONArray writeStickers(Context context, List<String> ids, ZipOutputStream zip)
            throws IOException, JSONException {
        JSONArray result = new JSONArray();
        Set<String> outlined = StickerStore.outlined(context);
        for (String id : ids) {
            boolean animated = StickerStore.file(context, id, StickerStore.Variant.GIF).isFile();
            copy(context, zip, id, StickerStore.Variant.PNG);
            if (animated) copy(context, zip, id, StickerStore.Variant.GIF);
            result.put(new JSONObject().put("id", id).put("gif", animated)
                    .put("outline", outlined.contains(id))
                    .put("words", StickerWords.get(context, id)));
        }
        return result;
    }

    private static void copy(Context context, ZipOutputStream zip, String id,
            StickerStore.Variant variant) throws IOException {
        File file = StickerStore.file(context, id, variant);
        zip.putNextEntry(new ZipEntry(PICTURES + file.getName()));
        try (InputStream input = new FileInputStream(file)) {
            pump(input, zip, LARGEST_PICTURE);
        }
        zip.closeEntry();
    }

    private static void write(ZipOutputStream zip, String name, byte[] data) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(data);
        zip.closeEntry();
    }

    private static JSONObject toJson(SharedPreferences prefs, boolean ours) throws JSONException {
        JSONObject result = new JSONObject();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            Object value = entry.getValue();
            if (value == null || ours && !ExtrasSettings.isChoice(entry.getKey())) continue;
            JSONArray typed = new JSONArray().put(value.getClass().getSimpleName());
            if (value instanceof Set) {
                typed = new JSONArray().put("Set").put(new JSONArray((Set<?>) value));
            } else if (value instanceof Float) {
                typed.put(((Float) value).doubleValue());
            } else {
                typed.put(value);
            }
            result.put(entry.getKey(), typed);
        }
        return result;
    }

    // Reading

    /** Null if this is another kind of file. */
    static Content open(Context context, Uri uri) throws IOException {
        File file = new File(shared(context), "incoming.tmp");
        try (InputStream input = context.getContentResolver().openInputStream(uri);
                OutputStream output = new FileOutputStream(file)) {
            if (input == null) throw new IOException("Cannot open the file");
            pump(input, output, LARGEST_FILE);
        }
        try (ZipFile zip = new ZipFile(file)) {
            JSONObject index = readIndex(zip);
            boolean backup = "backup".equals(index.optString("kind"));
            return new Content(file, backup, stickers(index).length(),
                    ExtrasSettings.parseShortcuts(index.optString(SHORTCUTS)).size());
        } catch (IOException | JSONException e) {
            Log.w(KeyboardHost.TAG, "Not one of ours", e);
            file.delete();
            return null;
        }
    }

    private static JSONObject readIndex(ZipFile zip) throws IOException, JSONException {
        ZipEntry entry = zip.getEntry(INDEX);
        if (entry == null) throw new IOException("no index");
        JSONObject index = new JSONObject(
                new String(read(zip, entry, LARGEST_INDEX), StandardCharsets.UTF_8));
        if (!FORMAT.equals(index.optString("format"))) throw new IOException("another format");
        if (index.optInt("version") > VERSION) throw new IOException("from a newer version");
        return index;
    }

    private static JSONArray stickers(JSONObject index) {
        JSONArray stickers = index.optJSONArray("stickers");
        return stickers == null ? new JSONArray() : stickers;
    }

    /** With {@code everything}, also the settings of a backup. What is there already stays. */
    static Result restore(Context context, Content content, boolean everything)
            throws IOException, JSONException {
        Result result = new Result();
        try (ZipFile zip = new ZipFile(content.file)) {
            JSONObject index = readIndex(zip);
            readStickers(context, zip, stickers(index), result);
            if (everything && content.backup) {
                SharedPreferences prefs = ExtrasSettings.prefs(context);
                fromJson(index.optJSONObject("settings"), prefs, true);
                fromJson(index.optJSONObject("patches"),
                        GboardPatchesSettings.preferences(context), false);
                prefs.edit().putString(SHORTCUTS, merge(prefs.getString(SHORTCUTS, ""),
                        index.optString(SHORTCUTS))).commit();
                result.settings = true;
                ZipEntry memory = zip.getEntry(MEMORY);
                if (memory != null) {
                    TypingMemory.restore(context, new String(
                            read(zip, memory, LARGEST_INDEX), StandardCharsets.UTF_8));
                }
                ZipEntry gboard = zip.getEntry(GBOARD);
                if (gboard != null) result.gboard = restoreGboard(context, zip, gboard);
            }
        } finally {
            content.file.delete();
        }
        return result;
    }

    private static boolean restoreGboard(Context context, ZipFile zip, ZipEntry entry) {
        try {
            GboardDataBackupBinding binding = GboardDataBackupTargetBinding.resolveOrNull();
            if (binding == null) return false;
            boolean complete = true;
            for (GboardDataBackupResults.Outcome outcome : GboardDataBackupManager.restore(context,
                    binding, new ByteArrayInputStream(read(zip, entry, LARGEST_FILE)), null)
                    .getOutcomes()) {
                complete &= outcome.getFailedKeys().isEmpty();
            }
            return complete;
        } catch (Throwable t) {
            Log.w(KeyboardHost.TAG, "Gboard's data not restored", t);
            return false;
        }
    }

    private static void readStickers(
            Context context, ZipFile zip, JSONArray stickers, Result result) {
        Set<String> having = new HashSet<>(StickerStore.list(context));
        List<String> arrived = new ArrayList<>();
        for (int i = 0; i < Math.min(stickers.length(), MOST_STICKERS); i++) {
            JSONObject sticker = stickers.optJSONObject(i);
            // The id becomes the name of a file, so it has to look like one of ours.
            String id = sticker == null ? null : sticker.optString("id");
            if (!StickerStore.isValidId(id)) {
                result.broken++;
                continue;
            }
            if (having.contains(id)) {
                result.known++;
                continue;
            }
            try {
                ZipEntry gif = zip.getEntry(PICTURES + id + ".gif");
                ZipEntry png = zip.getEntry(PICTURES + id + ".png");
                if (png == null) throw new IOException("no picture");
                StickerStore.addAs(context, id, read(zip, png, LARGEST_PICTURE),
                        gif == null ? null : read(zip, gif, LARGEST_PICTURE));
                if (sticker.optBoolean("outline")) StickerStore.setOutlined(context, id, true);
                String words = sticker.optString("words");
                if (!words.isEmpty()) StickerWords.set(context, id, words);
                arrived.add(id);
                having.add(id);
                result.added++;
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                Log.w(KeyboardHost.TAG, "Sticker left out", e);
                StickerStore.delete(context, id);
                result.broken++;
            }
        }
        StickerStore.moveToFront(context, arrived);
    }

    private static void fromJson(JSONObject values, SharedPreferences prefs, boolean ours) {
        if (values == null) return;
        SharedPreferences.Editor editor = prefs.edit();
        for (Iterator<String> keys = values.keys(); keys.hasNext(); ) {
            String key = keys.next();
            JSONArray typed = values.optJSONArray(key);
            if (typed == null || ours && !ExtrasSettings.isChoice(key)) continue;
            switch (typed.optString(0)) {
                case "Boolean":
                    editor.putBoolean(key, typed.optBoolean(1));
                    break;
                case "Integer":
                    editor.putInt(key, typed.optInt(1));
                    break;
                case "Long":
                    editor.putLong(key, typed.optLong(1));
                    break;
                case "Float":
                    editor.putFloat(key, (float) typed.optDouble(1));
                    break;
                case "String":
                    editor.putString(key, typed.optString(1));
                    break;
                case "Set":
                    Set<String> set = new HashSet<>();
                    JSONArray members = typed.optJSONArray(1);
                    for (int i = 0; members != null && i < members.length(); i++) {
                        set.add(members.optString(i));
                    }
                    editor.putStringSet(key, set);
                    break;
                default:
                    break;
            }
        }
        editor.commit();
    }

    /** The lines that are here, and from the file those for other shortcuts. */
    static String merge(String here, String there) {
        Set<String> known = ExtrasSettings.parseShortcuts(here).keySet();
        StringBuilder result = new StringBuilder(here.trim());
        for (String line : there.split("\n")) {
            Map<String, String> one = ExtrasSettings.parseShortcuts(line);
            if (one.isEmpty() || !Collections.disjoint(known, one.keySet())) continue;
            if (result.length() > 0) result.append('\n');
            result.append(line.trim());
        }
        return result.toString();
    }

    private static byte[] read(ZipFile zip, ZipEntry entry, long most) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (InputStream input = zip.getInputStream(entry)) {
            pump(input, output, most);
        }
        return output.toByteArray();
    }

    /** Counts what comes out: a small ZIP can hold a huge file. */
    private static void pump(InputStream input, OutputStream output, long most)
            throws IOException {
        byte[] buffer = new byte[32 * 1024];
        long total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > most) throw new IOException("Too large");
            output.write(buffer, 0, count);
        }
    }
}
