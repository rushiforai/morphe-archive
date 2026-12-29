package app.template.extension.waze;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Saves theme packs to files, and restores them without asking Waze's server.
 *
 * Waze's server only describes a pack to users in the countries of its campaign. Waze asks for this
 * description when a pack is selected, and again later to check that the pack is still available.
 * For the items of a saved pack, both are answered from the saved copy.
 *
 * A pack has any number of cars, moods and voices, of which Waze uses one each. A pack file is a ZIP file with the
 * description of the items (pack.json) and the ZIP file that Waze downloads for each of them.
 */
@SuppressWarnings("unused")
public final class ThemePacks {
    static final String TAG = "ThemePacks";

    /** The items of a pack, in the order in which Waze passes them. */
    static final String[] TYPES = {"car", "mood", "voice"};

    private static final String DESCRIPTION_FILE = "pack.json";
    /** The list of the pack's items as the page got it, with their titles and pictures. To read only. */
    private static final String PAGE_FILE = "page.json";
    private static final int FORMAT = 2;
    private static final int MAX_ITEMS = 500;
    private static final long MAX_FILE_SIZE = 200L * 1024 * 1024;
    private static final long MAX_PACK_SIZE = 2048L * 1024 * 1024;
    private static final long MAX_PICTURE_SIZE = 20L * 1024 * 1024;
    private static final String DOWNLOAD_FOLDER = Environment.DIRECTORY_DOWNLOADS + "/Waze themes";

    /** Saving, importing and deleting run here, one at a time. */
    static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The saved packs, newest first. Null until they are read. */
    private static List<Pack> packs;

    private ThemePacks() {
    }

    /** An item to save. The title and the character are only shown, and can be empty. */
    static final class Request {
        final String type;
        final String key;
        final String title;
        final String character;

        Request(String type, String key, String title, String character) {
            this.type = type;
            this.key = key;
            this.title = title;
            this.character = character;
        }
    }

    static final class Pack {
        final File folder;
        final JSONObject description;

        Pack(File folder, JSONObject description) throws JSONException {
            this.folder = folder;
            this.description = description;
            if (description.optInt("format") == 1) convert();
        }

        /** The first format had one item of each type, and a file with the name of the type. */
        private void convert() throws JSONException {
            JSONArray items = new JSONArray();
            for (String type : TYPES) {
                JSONObject item = (JSONObject) description.remove(type);
                if (item != null) items.put(item.put("kind", type).put("file", type + ".zip"));
            }
            description.put("items", items).put("format", FORMAT);
        }

        String name() {
            return description.optString("name", "Waze theme");
        }

        List<JSONObject> items() {
            List<JSONObject> items = new ArrayList<>();
            JSONArray array = description.optJSONArray("items");
            for (int i = 0; array != null && i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item != null) items.add(item);
            }
            return items;
        }

        List<JSONObject> items(String type) {
            List<JSONObject> items = items();
            items.removeIf(item -> !type.equals(item.optString("kind")));
            return items;
        }

        File zip(JSONObject item) {
            return new File(folder, item.optString("file"));
        }

        /** The picture of a voice. The files of the other items have their own pictures. */
        File picture(JSONObject item) {
            return new File(folder, item.optString("file").replace(".zip", ".png"));
        }

        /** Such as "car, mood, 3 voices". */
        String contents() {
            List<String> types = new ArrayList<>();
            for (String type : TYPES) {
                int count = items(type).size();
                if (count > 0) types.add(count == 1 ? type : count + " " + type + "s");
            }
            return String.join(", ", types);
        }

        private Set<String> keys() {
            Set<String> keys = new HashSet<>();
            for (JSONObject item : items()) keys.add(item.optString("kind") + " " + item.optString("key"));
            return keys;
        }

        /** Whether this is a later save of the other pack, with the same items or more. */
        private boolean replaces(Pack other) {
            Set<String> keys = keys();
            Set<String> otherKeys = other.keys();
            return keys.containsAll(otherKeys) && (otherKeys.containsAll(keys) || name().equals(other.name()));
        }
    }

    /** The text to show for an item. */
    static String label(JSONObject item) {
        String title = item.optString("title");
        if (title.isEmpty()) title = item.optString("name").replace("MAP_CAR_", "");
        if (title.isEmpty()) title = item.optString("key");
        String character = item.optString("character");
        return character.isEmpty() ? title : character + ": " + title;
    }

    // region Called by the patch

    /**
     * Called when Waze asks its server to describe items. An item that is not asked for is null.
     * Returns null to let Waze ask, or the result of the call.
     */
    public static Object describe(Object source, String car, String mood, String voice,
                                  Object continuation) {
        // Waze continues an earlier call.
        if (car == null && mood == null && voice == null) return null;
        try {
            String[] keys = {car, mood, voice};
            Object[] saved = new Object[TYPES.length];
            boolean anySaved = false;
            boolean allSaved = true;
            for (int i = 0; i < TYPES.length; i++) {
                if (keys[i] == null) continue;
                JSONObject item = findItem(TYPES[i], keys[i]);
                if (item == null) {
                    allSaved = false;
                    continue;
                }
                saved[i] = WazeTypes.box(WazeTypes.fromJson(TYPES[i], item));
                keys[i] = null;
                anySaved = true;
            }
            if (!anySaved) return null;
            if (allSaved) return WazeTypes.descriptions(saved);

            // Ask the server for the other items only, and add the saved ones to its answer.
            return WazeTypes.describe(source, keys, WazeTypes.continuation(
                    WazeTypes.contextOf(continuation),
                    result -> {
                        Object merged;
                        try {
                            merged = merge(result, saved, keys);
                        } catch (Throwable t) {
                            Log.e(TAG, "Could not add the saved items", t);
                            merged = result;
                        }
                        WazeTypes.resume(continuation, WazeTypes.box(merged));
                    }), result -> merge(result, saved, keys));
        } catch (Throwable t) {
            Log.e(TAG, "Could not use the saved themes", t);
            return null;
        }
    }

    /**
     * Called when Waze downloads the ZIP file of an item.
     * Returns null to let Waze download it, or the result of the call.
     */
    public static Object download(String url, String destination, Object continuation) {
        // Waze continues an earlier call.
        if (url == null || destination == null) return null;
        try {
            File zip = findZip(url);
            if (zip == null) return null;
            File target = new File(destination);
            File parent = target.getParentFile();
            if (parent != null) parent.mkdirs();
            copy(zip, target);
            return WazeTypes.unit();
        } catch (Throwable t) {
            Log.e(TAG, "Could not use the saved file", t);
            return null;
        }
    }

    // endregion

    /**
     * Adds the saved items to the server's answer. If the server can't be reached, only the items
     * that it was asked for have failed. Waze then keeps using them if it has their files.
     */
    private static Object merge(Object result, Object[] saved, String[] asked) throws Exception {
        boolean failed = WazeTypes.isFailure(result);
        Object[] answered = failed ? null : WazeTypes.items(result);
        Object[] all = saved.clone();
        for (int i = 0; i < all.length; i++) {
            if (asked[i] != null) all[i] = failed ? WazeTypes.box(result) : answered[i];
        }
        return WazeTypes.descriptions(all);
    }

    // region Saving

    interface Progress {
        /** Called on the main thread. */
        void update(int done, int total);
    }

    /** Saves the items with these keys, which are in the order of TYPES and null if not selected. */
    static void save(String name, String[] keys, Runnable whenDone) {
        List<Request> requests = new ArrayList<>();
        for (int i = 0; i < TYPES.length; i++) {
            if (keys[i] != null) requests.add(new Request(TYPES[i], keys[i], "", ""));
        }
        save(name, requests, null, null, whenDone);
    }

    static void save(String name, List<Request> requests, JSONObject page, Progress progress,
                     Runnable whenDone) {
        toast("Storing \"" + name + "\"...");
        EXECUTOR.execute(() -> {
            try {
                Saver saver = new Saver(name, requests, progress, whenDone);
                if (page != null) write(new File(saver.pack.folder, PAGE_FILE), page);
                MAIN.post(saver::next);
            } catch (Throwable t) {
                Log.e(TAG, "Could not save the theme", t);
                toast("Could not save the theme: " + message(t));
                if (whenDone != null) MAIN.post(whenDone);
            }
        });
    }

    /** Saves items one after another, because Waze's server describes one of each type at a time. */
    private static final class Saver {
        private final String name;
        private final List<Request> left = new ArrayList<>();
        private final int total;
        private final Progress progress;
        private final Runnable whenDone;
        private final Pack pack;
        private final JSONArray items = new JSONArray();
        private final List<String> missing = new ArrayList<>();
        private boolean answered;
        private int started;
        private long lastStatus;

        Saver(String name, List<Request> requests, Progress progress, Runnable whenDone) throws Exception {
            this.name = name;
            this.progress = progress;
            this.whenDone = whenDone;
            // Characters can share items.
            Set<String> keys = new HashSet<>();
            for (Request request : requests) {
                if (keys.add(request.type + " " + request.key)) left.add(request);
            }
            total = left.size();
            pack = new Pack(newFolder(), new JSONObject()
                    .put("format", FORMAT)
                    .put("name", name)
                    .put("saved", System.currentTimeMillis())
                    .put("items", items));
        }

        /** Called on the main thread. */
        void next() {
            if (progress != null) progress.update(total - left.size(), total);
            if (left.isEmpty()) {
                EXECUTOR.execute(this::finish);
                return;
            }
            Request[] batch = new Request[TYPES.length];
            String[] keys = new String[TYPES.length];
            for (int i = 0; i < TYPES.length; i++) {
                for (Request request : left) {
                    if (!request.type.equals(TYPES[i])) continue;
                    batch[i] = request;
                    keys[i] = request.key;
                    break;
                }
                left.remove(batch[i]);
            }
            try {
                WazeTypes.describeForSaving(keys, result -> store(batch, result));
            } catch (Throwable t) {
                Log.e(TAG, "Could not ask for the items", t);
                store(batch, null);
            }
        }

        /** Small items follow each other quickly, so not every one is shown. */
        private void showStatus(Request request) {
            started++;
            long now = SystemClock.elapsedRealtime();
            if (now - lastStatus < 1000) return;
            lastStatus = now;
            toast("Storing " + request.type + (request.title.isEmpty() ? "" : " \"" + request.title + "\"")
                    + ", " + started + " of " + total);
        }

        private void store(Request[] batch, Object result) {
            EXECUTOR.execute(() -> {
                Object[] described = new Object[batch.length];
                try {
                    if (result != null && !WazeTypes.isFailure(result)) {
                        described = WazeTypes.items(result);
                        answered = true;
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "Could not read the answer", t);
                }
                for (int i = 0; i < batch.length; i++) {
                    if (batch[i] == null) continue;
                    showStatus(batch[i]);
                    store(batch[i], i, described[i]);
                }
                MAIN.post(this::next);
            });
        }

        private void store(Request request, int position, Object described) {
            File zip = new File(pack.folder, request.type + (items.length() + 1) + ".zip");
            try {
                Object item = WazeTypes.unbox(described);
                if (item == null || WazeTypes.isFailure(item)) {
                    throw new IOException("Not available from the server");
                }
                JSONObject json = WazeTypes.toJson(TYPES[position], item)
                        .put("kind", request.type)
                        .put("key", request.key)
                        .put("title", request.title)
                        .put("character", request.character)
                        .put("file", zip.getName());
                String url = json.optString("zip");
                if (!url.isEmpty()) {
                    File saved = findZip(url);
                    if (saved != null) copy(saved, zip);
                    else download(url, zip);
                }
                check(json, zip);
                items.put(json);
                if (request.type.equals("voice")) downloadPicture(pack, json);
            } catch (Throwable t) {
                Log.e(TAG, "Could not save the " + request.type + " " + request.key, t);
                zip.delete();
                missing.add(request.title.isEmpty() ? request.type : request.title);
            }
        }

        private void finish() {
            try {
                toast(keep());
            } catch (Throwable t) {
                Log.e(TAG, "Could not save the theme", t);
                toast("Could not save the theme: " + message(t));
            }
            if (whenDone != null) MAIN.post(whenDone);
        }

        /** Returns the message to show. */
        private String keep() throws Exception {
            boolean kept = false;
            try {
                if (items.length() == 0) {
                    throw new IOException(answered ? "Waze's server did not give any of its items"
                            : "Waze did not get the theme from its server");
                }
                // The copy inside Waze comes first, so the pack can be restored even if the other fails.
                add(pack);
                kept = true;
            } finally {
                if (!kept) deleteFolder(pack.folder);
            }
            // Android shows at most two lines of a toast.
            String message = "Stored \"" + name + "\": " + pack.contents();
            if (!missing.isEmpty()) message += ". Failed: " + missing.size();
            try {
                exportToDownloads(pack);
            } catch (Exception e) {
                Log.e(TAG, "Could not write to the Download folder", e);
                message += ". No file in " + DOWNLOAD_FOLDER;
            }
            return message;
        }
    }

    private static void download(String address, File target) throws IOException {
        URL url = new URL(address);
        if (!"https".equals(url.getProtocol())) throw new IOException("Not a secure address");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(20_000);
        connection.setReadTimeout(30_000);
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("The server answered " + connection.getResponseCode());
            }
            try (InputStream in = connection.getInputStream();
                 OutputStream out = new FileOutputStream(target)) {
                copy(in, out);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void exportToDownloads(Pack pack) throws Exception {
        ContentResolver resolver = application().getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName(pack));
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, DOWNLOAD_FOLDER);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("No file was created");
        try {
            export(pack, uri);
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
        } catch (Exception e) {
            resolver.delete(uri, null, null);
            throw e;
        }
    }

    /** Writes the pack file. */
    static void export(Pack pack, Uri target) throws Exception {
        try (OutputStream out = application().getContentResolver().openOutputStream(target, "w")) {
            if (out == null) throw new IOException("The file can't be written");
            try (ZipOutputStream zip = new ZipOutputStream(out)) {
                List<File> files = new ArrayList<>();
                files.add(new File(pack.folder, DESCRIPTION_FILE));
                files.add(new File(pack.folder, PAGE_FILE));
                for (JSONObject item : pack.items()) {
                    files.add(pack.zip(item));
                    files.add(pack.picture(item));
                }
                for (File file : files) {
                    if (!file.isFile()) continue;
                    zip.putNextEntry(new ZipEntry(file.getName()));
                    try (InputStream in = new FileInputStream(file)) {
                        copy(in, zip);
                    }
                    zip.closeEntry();
                }
            }
        }
    }

    static String fileName(Pack pack) {
        String name = pack.name().replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").trim();
        return (name.isEmpty() ? "Waze theme" : name) + ".zip";
    }

    // endregion

    // region Pictures

    private static void downloadPicture(Pack pack, JSONObject item) {
        String url = item.optString("preview");
        if (url.isEmpty()) return;
        File target = pack.picture(item);
        File partial = new File(pack.folder, target.getName() + ".tmp");
        try {
            download(url, partial);
            if (!partial.renameTo(target)) throw new IOException("The picture can't be kept");
        } catch (Exception e) {
            // The pack works without it.
            Log.w(TAG, "Could not download a picture", e);
            partial.delete();
        }
    }

    /** Returns the picture of an item, or null if there is none. Not for the main thread. */
    static Bitmap picture(Pack pack, JSONObject item, int size) {
        try {
            byte[] data;
            if (item.optString("kind").equals("voice")) {
                File file = pack.picture(item);
                // Packs that were saved before have no picture yet.
                if (!file.isFile()) downloadPicture(pack, item);
                if (!file.isFile()) return null;
                try (InputStream in = new FileInputStream(file)) {
                    data = read(in);
                }
            } else {
                try (ZipFile zip = new ZipFile(pack.zip(item))) {
                    ZipEntry entry = findPicture(zip);
                    if (entry == null) return null;
                    try (InputStream in = zip.getInputStream(entry)) {
                        data = read(in);
                    }
                }
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, options);
            options.inSampleSize = Math.max(1, Math.max(options.outWidth, options.outHeight) / size);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(data, 0, data.length, options);
        } catch (Throwable t) {
            Log.w(TAG, "Could not read a picture", t);
            return null;
        }
    }

    /** Moods have x1.png to x3.png, from small to large. Cars have the same in a folder "2D". */
    private static ZipEntry findPicture(ZipFile zip) {
        ZipEntry best = null;
        String bestName = "";
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            String name = entry.getName().substring(entry.getName().lastIndexOf('/') + 1);
            if (name.matches("x[1-3]\\.png") && name.compareTo(bestName) > 0) {
                best = entry;
                bestName = name;
            }
        }
        return best;
    }

    private static byte[] read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        copy(in, out, MAX_PICTURE_SIZE);
        return out.toByteArray();
    }

    // endregion

    // region Restoring

    /** Reads a pack file that was saved earlier, and adds it to the saved packs. */
    static Pack importPack(Uri source) throws Exception {
        File folder = newFolder();
        File file = new File(folder, "import.tmp");
        boolean kept = false;
        try {
            try (InputStream in = application().getContentResolver().openInputStream(source);
                 OutputStream out = new FileOutputStream(file)) {
                if (in == null) throw new IOException("The file can't be read");
                copy(in, out, MAX_PACK_SIZE);
            }
            JSONObject description;
            Pack pack;
            try (ZipFile zip = new ZipFile(file)) {
                ZipEntry entry = zip.getEntry(DESCRIPTION_FILE);
                if (entry == null) throw new IOException("This is not a saved Waze theme");
                File json = new File(folder, DESCRIPTION_FILE);
                extract(zip, entry, json);
                description = readJson(json);
                ZipEntry page = zip.getEntry(PAGE_FILE);
                if (page != null) extract(zip, page, new File(folder, PAGE_FILE));
                int format = description.optInt("format");
                if (format < 1 || format > FORMAT) {
                    throw new IOException("This theme was saved by another version of the patch");
                }
                pack = new Pack(folder, description);
                List<JSONObject> items = pack.items();
                if (items.size() > MAX_ITEMS) throw new IOException("The theme has too many items");
                Set<String> names = new HashSet<>();
                for (JSONObject item : items) {
                    String name = item.optString("file");
                    if (!name.matches("[a-z]+[0-9]*\\.zip") || !names.add(name)) {
                        throw new IOException("Invalid file name");
                    }
                    ZipEntry itemZip = zip.getEntry(name);
                    if (itemZip != null) extract(zip, itemZip, pack.zip(item));
                    ZipEntry picture = zip.getEntry(pack.picture(item).getName());
                    if (picture != null) extract(zip, picture, pack.picture(item));
                    check(item, pack.zip(item));
                }
            }
            if (pack.contents().isEmpty()) throw new IOException("The theme is empty");
            file.delete();
            add(pack);
            kept = true;
            return pack;
        } finally {
            if (!kept) deleteFolder(folder);
        }
    }

    /**
     * Selects items of the pack, like the button on Waze's own page. The keys are in the order of
     * TYPES, and null for what must not change. Call on the main thread.
     */
    static void restore(Pack pack, String[] keys) {
        toast("Restoring \"" + pack.name() + "\"...");
        try {
            WazeTypes.select(keys, result -> {
                Throwable error = WazeTypes.failure(result);
                if (error == null) {
                    toast("\"" + pack.name() + "\" is in use");
                } else {
                    Log.e(TAG, "Waze could not use the theme", error);
                    toast("Waze could not use \"" + pack.name() + "\"");
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Could not restore the theme", t);
            toast("Could not restore the theme: " + message(t));
        }
    }

    /**
     * Checks an item before it is used. A pack file can come from anywhere, and Waze uses these
     * names and the names inside the ZIP file as file names.
     */
    private static void check(JSONObject item, File zip) throws Exception {
        String type = item.getString("kind");
        if (!Arrays.asList(TYPES).contains(type)) throw new IOException("Unknown item");
        for (String field : new String[]{"key", "id", "name"}) {
            String value = item.getString(field);
            if (value.isEmpty() && !field.equals("name")) throw new IOException("No " + field);
            // The name of a voice is only shown.
            if (type.equals("voice") && field.equals("name")) continue;
            if (isUnsafe(value) || value.contains("/")) throw new IOException("Invalid " + field);
        }
        // Fails here, and not during a restore, if something is missing.
        WazeTypes.fromJson(type, item);

        if (item.optString("zip").isEmpty()) return;
        if (!zip.isFile()) throw new FileNotFoundException("The files of the " + type + " are missing");
        try (ZipFile files = new ZipFile(zip)) {
            Enumeration<? extends ZipEntry> entries = files.entries();
            if (!entries.hasMoreElements()) throw new IOException("The " + type + " has no files");
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (isUnsafe(name) || name.startsWith("/")) throw new IOException("Invalid file name");
            }
        }
    }

    private static boolean isUnsafe(String name) {
        return name.contains("..") || name.indexOf('\\') >= 0 || name.indexOf('\0') >= 0;
    }

    // endregion

    // region Saved packs

    static synchronized List<Pack> packs() {
        if (packs == null) {
            List<Pack> found = new ArrayList<>();
            try {
                File[] folders = root().listFiles(File::isDirectory);
                if (folders != null) {
                    for (File folder : folders) {
                        File json = new File(folder, DESCRIPTION_FILE);
                        // Left behind if Waze was stopped while it saved a pack.
                        if (!json.isFile() || new File(folder, "import.tmp").exists()) continue;
                        try {
                            found.add(new Pack(folder, readJson(json)));
                        } catch (Exception e) {
                            Log.e(TAG, "Could not read " + folder, e);
                        }
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "Could not read the saved themes", t);
            }
            sort(found);
            packs = found;
        }
        return new ArrayList<>(packs);
    }

    private static synchronized void add(Pack pack) throws Exception {
        List<Pack> current = packs();
        // Written last, because a folder without it is not used.
        write(new File(pack.folder, DESCRIPTION_FILE), pack.description);
        for (Pack other : new ArrayList<>(current)) {
            if (!other.folder.equals(pack.folder) && pack.replaces(other)) {
                current.remove(other);
                deleteFolder(other.folder);
            }
        }
        current.removeIf(other -> other.folder.equals(pack.folder));
        current.add(pack);
        sort(current);
        packs = current;
    }

    static synchronized void delete(Pack pack) {
        List<Pack> current = packs();
        current.removeIf(other -> other.folder.equals(pack.folder));
        packs = current;
        deleteFolder(pack.folder);
    }

    private static void sort(List<Pack> list) {
        Collections.sort(list, (a, b) ->
                Long.compare(b.description.optLong("saved"), a.description.optLong("saved")));
    }

    /** Waze refers to an item by its ID, and in some places by its name. */
    private static JSONObject findItem(String type, String key) {
        for (Pack pack : packs()) {
            for (JSONObject item : pack.items(type)) {
                if (key.equals(item.optString("key")) || key.equals(item.optString("id"))) return item;
                if (!type.equals("voice") && key.equals(item.optString("name"))) return item;
            }
        }
        return null;
    }

    private static File findZip(String url) {
        for (Pack pack : packs()) {
            for (JSONObject item : pack.items()) {
                if (!url.equals(item.optString("zip"))) continue;
                File zip = pack.zip(item);
                if (zip.isFile()) return zip;
            }
        }
        return null;
    }

    // endregion

    // region Files

    private static File root() throws Exception {
        return new File(application().getFilesDir(), "morphe_packs");
    }

    private static File newFolder() throws Exception {
        File folder = new File(root(), "pack_" + System.currentTimeMillis());
        if (!folder.mkdirs()) throw new IOException("The folder can't be created");
        return folder;
    }

    /** The folders of packs only hold files. */
    private static void deleteFolder(File folder) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) file.delete();
        }
        folder.delete();
    }

    private static void write(File file, JSONObject json) throws IOException, JSONException {
        try (OutputStream out = new FileOutputStream(file)) {
            // Android's JSON writer puts a backslash before each slash, which makes addresses hard to read.
            out.write(json.toString(2).replace("\\/", "/").getBytes(StandardCharsets.UTF_8));
        }
    }

    private static JSONObject readJson(File file) throws IOException, JSONException {
        if (file.length() > 1024 * 1024) throw new IOException("The description is too large");
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            copy(in, out);
            return new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
        }
    }

    private static void extract(ZipFile zip, ZipEntry entry, File target) throws IOException {
        try (InputStream in = zip.getInputStream(entry); OutputStream out = new FileOutputStream(target)) {
            copy(in, out);
        }
    }

    private static void copy(File source, File target) throws IOException {
        try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(target)) {
            copy(in, out);
        }
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        copy(in, out, MAX_FILE_SIZE);
    }

    private static void copy(InputStream in, OutputStream out, long limit) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        long total = 0;
        for (int count; (count = in.read(buffer)) > 0; ) {
            total += count;
            if (total > limit) throw new IOException("The file is too large");
            out.write(buffer, 0, count);
        }
    }

    // endregion

    /** Only used on the main thread. */
    private static Toast currentToast;

    static void toast(String text) {
        MAIN.post(() -> {
            try {
                // Replaces the previous one, which would otherwise be shown to its end first.
                if (currentToast != null) currentToast.cancel();
                currentToast = Toast.makeText(application(), text, Toast.LENGTH_LONG);
                currentToast.show();
            } catch (Throwable t) {
                Log.e(TAG, text, t);
            }
        });
    }

    static String message(Throwable t) {
        Throwable cause = t instanceof java.lang.reflect.InvocationTargetException
                && t.getCause() != null ? t.getCause() : t;
        return cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
    }

    @SuppressLint({"PrivateApi", "DiscouragedPrivateApi"})
    static Application application() throws Exception {
        Object application = Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        if (application == null) throw new IllegalStateException("No application");
        return (Application) application;
    }
}
