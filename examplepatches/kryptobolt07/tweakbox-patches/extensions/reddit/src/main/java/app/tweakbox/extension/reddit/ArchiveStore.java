package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

/**
 * The archive's recent answers on the device, in the app's private cache, so a community, post or thread that opened
 * once keeps opening while the archive is busy or the app restarts. Answers are public archive data keyed by a hash
 * of their address; they expire after a day, the folder keeps at most {@link #KEEP} of them, and turning the archive
 * off removes them.
 */
final class ArchiveStore {
    static final long KEEP_MS = 24 * 60 * 60_000L;
    static final int KEEP = 400;

    private final File folder;
    private final String owner;
    private Map<String, File> posts;

    ArchiveStore(File folder) {
        this(folder, "");
    }

    ArchiveStore(File folder, String owner) {
        this.folder = folder;
        this.owner = owner;
    }

    /** The store in the app's cache folder, or null before the app has a context. */
    static ArchiveStore app(String owner) {
        android.content.Context context = AppContext.get();
        return context == null ? null : new ArchiveStore(new File(context.getCacheDir(), "tweakbox-archive"), owner);
    }

    JSONArray read(String address, long now) {
        return read(file(address), now);
    }

    private JSONArray read(File file, long now) {
        if (file == null || !file.isFile() || now - file.lastModified() > KEEP_MS) return null;
        try {
            return new JSONArray(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        } catch (Exception unreadable) {
            file.delete();
            return null;
        }
    }

    synchronized void write(String address, JSONArray data) {
        File file = file(address);
        if (file == null || (!folder.isDirectory() && !folder.mkdirs())) return;
        File partial = new File(folder, file.getName() + ".part");
        try (FileOutputStream out = new FileOutputStream(partial)) {
            out.write(data.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception failed) {
            partial.delete();
            return;
        }
        if (!partial.renameTo(file)) {
            partial.delete();
            return;
        }
        if (address.contains("/posts/search?") || address.contains("/posts/ids?")) index(file, data);
        trim();
    }

    // Keep only short post ids beside a page. No second copy of images, metadata or text.
    private void index(File page, JSONArray rows) {
        StringBuilder ids = new StringBuilder();
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            String id = row == null ? null : Archive.bare(row.optString("id", null), "t3_");
            if (id != null) ids.append(id).append(' ');
        }
        try {
            Files.write(pointer(page).toPath(), ids.toString().getBytes(StandardCharsets.US_ASCII));
            if (posts != null) remember(page, ids.toString());
        } catch (java.io.IOException unavailable) {
            pointer(page).delete();
        }
    }

    private static File pointer(File page) {
        return new File(page.getPath() + ".ids");
    }

    private void remember(File page, String ids) {
        for (String id : ids.split(" ")) {
            if (!id.isEmpty()) posts.put(id, page);
        }
    }

    /** Lazy after a restart. Only parse the one page that can contain the requested post. */
    synchronized JSONObject post(String id, long now) {
        if (posts == null) {
            posts = new HashMap<>();
            File[] pages = folder.listFiles((dir, file) -> file.startsWith(owner) && file.endsWith(".json.ids"));
            if (pages == null) return null;
            Arrays.sort(pages, Comparator.comparingLong(File::lastModified));
            for (File ids : pages) {
                File page = new File(folder, ids.getName().replace(".ids", ""));
                if (!page.isFile() || now - page.lastModified() > KEEP_MS) {
                    ids.delete();
                    continue;
                }
                try {
                    remember(page, new String(Files.readAllBytes(ids.toPath()), StandardCharsets.US_ASCII));
                } catch (java.io.IOException unreadable) {
                    ids.delete();
                }
            }
        }
        JSONArray rows = read(posts.get(id), now);
        for (int i = 0; rows != null && i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row != null && id.equals(Archive.bare(row.optString("id", null), "t3_"))) return row;
        }
        posts.remove(id);
        return null;
    }

    synchronized void clear() {
        posts = null;
        File[] files = folder.listFiles();
        if (files != null) for (File file : files) file.delete();
    }

    private void trim() {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length <= KEEP) return;
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        for (int i = 0; i < files.length - KEEP; i++) files[i].delete();
    }

    private File file(String address) {
        String hash = digest(address);
        return hash == null ? null : new File(folder, owner + hash + ".json");
    }

    static String digest(String address) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(address.getBytes(StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder();
            for (int i = 0; i < 16; i++) name.append(String.format("%02x", hash[i]));
            return name.toString();
        } catch (Exception unavailable) {
            return null;
        }
    }
}
