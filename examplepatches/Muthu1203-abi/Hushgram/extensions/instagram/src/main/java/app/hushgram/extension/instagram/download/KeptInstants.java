/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Where an Instant is read (the item Instagram builds around each one) follows Piko's Save instants,
 * by way of Melo. See NOTICE.
 * https://github.com/crimera/piko
 * https://github.com/kuntal-devrat/Melo
 */
package app.hushgram.extension.instagram.download;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.Logger;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Save Instants: a list, kept only on this phone, of the Instants Instagram loaded, newest first, so
 * one can be saved to the gallery after it's gone from Instagram. It's off until the switch is on,
 * and off stops the list at once.
 *
 * <p>Instagram builds an item around each Instant it loads and hands the item its media. The patch
 * passes that media to {@link #note}, which keeps who sent it, when, and the addresses it was served
 * from. No picture or video is kept, only its address, so a row lasts as long as Instagram's own
 * address does: until the time the address itself carries, and never past {@link #KEPT_MS}. Nothing is
 * sent anywhere. The list is one small file in the app's own storage, and it's left out of the
 * settings backup.
 */
public final class KeptInstants {
    /** One Instant on the list. */
    public static final class Row {
        /** The media's id. */
        public final String id;
        /** Who sent it; empty when unknown. */
        public final String owner;
        /** When it was sent, or when it came in if Instagram didn't say. */
        public final long time;
        public final boolean video;
        /** The address of a small copy of its picture; empty when unknown. */
        public final String picture;
        final List<MediaSave.Rendition> files;
        /** The video's manifest, kept only when it's all there is to save from. */
        @Nullable final String manifest;

        Row(String id, String owner, long time, boolean video, String picture, List<MediaSave.Rendition> files,
                @Nullable String manifest) {
            this.id = id;
            this.owner = owner;
            this.time = time;
            this.video = video;
            this.picture = picture;
            this.files = files;
            this.manifest = manifest;
        }
    }

    /** The most rows kept. The oldest go first. */
    static final int MAX_ENTRIES = 200;

    /** The longest a row stays, whatever its address says. */
    static final long KEPT_MS = 7L * 24 * 60 * 60 * 1000;

    /** A manifest longer than this isn't kept, so the file stays small. */
    static final int MAX_MANIFEST = 64 * 1024;

    /** Counted for each Instant put on the list. Fixed text. */
    static final String NOTED = "instant listed";

    /** The time an address of Instagram's stops working, in seconds as hex, among its parameters. */
    private static final Pattern EXPIRY = Pattern.compile("[?&]oe=([0-9A-Fa-f]{8})(?:&|$)");

    private static final String DIRECTORY = "hushgram-instants";
    private static final String FILE = "instants.jsonl";
    private static final String FAMILY = FamilyNames.SAVE_INSTANTS;

    private static final Object LOCK = new Object();
    /** Newest first. */
    private static final ArrayList<Row> ROWS = new ArrayList<>();
    private static File loadedFrom;
    /** Whether a write is on its way, so a batch of Instants loading together is written once. */
    private static final AtomicBoolean WRITING = new AtomicBoolean();

    private KeptInstants() {
    }

    /** Whether the switch is on. Off until the settings are ready. Never throws. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.SAVE_INSTANTS.get();
        } catch (Throwable failure) {
            return false;
        }
    }

    /**
     * Called as Instagram builds the item around an Instant, on whichever thread it does, with that
     * Instant's media. Does nothing while the switch is off. Never throws.
     */
    public static void note(@Nullable Object media) {
        try {
            HookStatus.invoked(FAMILY);
            if (media == null || !on()) return;
            Context context = Utils.getContext();
            if (context == null) return;
            Row row = read(media, System.currentTimeMillis());
            if (row != null && add(context, row, System.currentTimeMillis())) HookStatus.counted(FAMILY, NOTED);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "instant read", failure);
        }
    }

    /** What [media] says of itself, or null when it has no id or nothing to save. */
    @Nullable
    private static Row read(Object media, long now) {
        String id = InstagramMedia.mediaId(media);
        if (id == null || id.trim().isEmpty()) return null;
        Object user = InstagramMedia.owner(media);
        String owner = user == null ? null : InstagramMedia.username(user);
        Long sent = InstagramMedia.takenAt(media);
        List<MediaSave.Rendition> videos = ReelDownload.renditions(media);
        String manifest = InstagramMedia.dashManifest(media);
        boolean video = !videos.isEmpty() || (manifest != null && !manifest.isEmpty());
        if (!video || !videos.isEmpty() || manifest.length() > MAX_MANIFEST) manifest = null;
        List<MediaSave.Rendition> files = video ? videos : StoryDownload.pictures(media);
        if (files.isEmpty() && manifest == null) return null;
        return new Row(id.trim(), owner == null ? "" : owner.trim(), sent == null || sent <= 0 ? now : sent * 1000L,
                video, ViewingHistory.picture(media), files, manifest);
    }

    /**
     * Puts [row] on the list by its time and writes the file off the calling thread. One already on
     * the list takes the newer addresses. Answers whether it's new.
     */
    static boolean add(Context context, Row row, long now) {
        Context application = application(context);
        boolean fresh = true;
        synchronized (LOCK) {
            load(application);
            for (int at = 0; at < ROWS.size(); at++) {
                if (!ROWS.get(at).id.equals(row.id)) continue;
                ROWS.remove(at);
                fresh = false;
                break;
            }
            int at = 0;
            while (at < ROWS.size() && ROWS.get(at).time > row.time) at++;
            ROWS.add(at, row);
            prune(now);
        }
        write(application);
        return fresh;
    }

    /** The rows whose addresses still work, newest first. */
    public static List<Row> entries(Context context) {
        return entries(context, System.currentTimeMillis());
    }

    static List<Row> entries(Context context, long now) {
        Context application = application(context);
        boolean dropped;
        List<Row> rows;
        synchronized (LOCK) {
            load(application);
            dropped = prune(now);
            rows = Collections.unmodifiableList(new ArrayList<>(ROWS));
        }
        if (dropped) write(application);
        return rows;
    }

    /** Drops what has gone stale at [now] and the oldest past {@link #MAX_ENTRIES}. Hold {@link #LOCK}. */
    private static boolean prune(long now) {
        boolean dropped = false;
        for (Iterator<Row> rows = ROWS.iterator(); rows.hasNext(); ) {
            if (!stale(rows.next(), now)) continue;
            rows.remove();
            dropped = true;
        }
        while (ROWS.size() > MAX_ENTRIES) {
            ROWS.remove(ROWS.size() - 1);
            dropped = true;
        }
        return dropped;
    }

    /** Whether [row] can't be saved any more at [now]: past {@link #KEPT_MS}, or every address of it has run out. */
    static boolean stale(Row row, long now) {
        if (now - row.time > KEPT_MS) return true;
        if (row.files.isEmpty()) return false;
        for (MediaSave.Rendition file : row.files) {
            long until = expiry(file.url);
            if (until == 0 || until > now) return false;
        }
        return true;
    }

    /** When [url] stops working, by its own word, in milliseconds, or 0 when it doesn't say. */
    static long expiry(String url) {
        Matcher found = EXPIRY.matcher(url);
        return found.find() ? Long.parseLong(found.group(1), 16) * 1000L : 0;
    }

    /**
     * Starts the save of [row] to the phone, the way a story saves: Download quality, the folder and
     * the name you picked all count. Answers whether it started. Never throws.
     */
    public static boolean save(Context context, Row row) {
        try {
            PostDetails details = PostDetails.of(row.id, row.owner.isEmpty() ? null : row.owner, new Date(row.time))
                    .withPostId(null);
            return row.video ? MediaSave.saveVideo(context, row.files, row.manifest, details)
                    : MediaSave.savePictureBySize(context, row.files, details);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "instant save", failure);
            return false;
        }
    }

    /** [row]'s picture at about [size] pixels, fetched from its address, or null. Call it on a worker thread. */
    @Nullable
    public static Bitmap picture(Context context, Row row, int size) {
        try {
            return row.picture.isEmpty() ? null : PictureFetch.fetch(application(context), row.picture, size);
        } catch (Throwable failure) {
            Logger.printDebug(() -> "An Instant's picture wasn't shown: " + failure);
            return null;
        }
    }

    /** Takes [id] off the list. Answers whether it was on it. */
    public static boolean remove(Context context, String id) {
        Context application = application(context);
        boolean removed;
        synchronized (LOCK) {
            load(application);
            removed = ROWS.removeIf(row -> row.id.equals(id));
        }
        if (removed) write(application);
        return removed;
    }

    /** Forgets every row and deletes the file. Answers whether it's gone. */
    public static boolean clear(Context context) {
        Context application = application(context);
        synchronized (LOCK) {
            try {
                File file = file(application);
                ROWS.clear();
                loadedFrom = file;
                File work = work(file);
                if (work.exists() && !work.delete()) return false;
                return !file.exists() || file.delete();
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "instants clear", failure);
                return false;
            }
        }
    }

    private static Context application(Context context) {
        return context.getApplicationContext() != null ? context.getApplicationContext() : context;
    }

    private static File file(Context application) {
        return new File(new File(application.getFilesDir(), DIRECTORY), FILE);
    }

    private static File work(File file) {
        return new File(file.getParentFile(), FILE + ".tmp");
    }

    private static void load(Context application) {
        File file = file(application);
        if (file.equals(loadedFrom)) return;
        loadedFrom = file;
        ROWS.clear();
        try {
            if (!file.isFile()) return;
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                Row row = parse(line);
                if (row != null) ROWS.add(row);
                if (ROWS.size() >= MAX_ENTRIES) break;
            }
        } catch (IOException | RuntimeException failure) {
            HookStatus.threw(FAMILY, "instants read", failure);
        }
    }

    /** Writes the list off the calling thread, once for all that asked meanwhile. */
    private static void write(Context application) {
        if (!WRITING.compareAndSet(false, true)) return;
        if (!Utils.runOnBackgroundThread(() -> writeNow(application))) writeNow(application);
    }

    private static void writeNow(Context application) {
        synchronized (LOCK) {
            // Lowered under the lock, so a row added after this write reads the list asks for its own.
            WRITING.set(false);
            try {
                File file = file(application);
                File folder = file.getParentFile();
                if (!folder.mkdirs() && !folder.isDirectory()) return;
                StringBuilder text = new StringBuilder();
                for (Row row : ROWS) text.append(line(row)).append('\n');
                File work = work(file);
                Files.write(work.toPath(), text.toString().getBytes(StandardCharsets.UTF_8));
                Files.move(work.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException | JSONException | RuntimeException failure) {
                HookStatus.threw(FAMILY, "instants write", failure);
            }
        }
    }

    /** [row] as one line of the file. */
    static String line(Row row) throws JSONException {
        JSONArray files = new JSONArray();
        for (MediaSave.Rendition file : row.files) {
            files.put(new JSONArray().put(file.url).put(file.width).put(file.height).put(file.bitrate));
        }
        JSONObject line = new JSONObject().put("id", row.id).put("owner", row.owner).put("time", row.time)
                .put("video", row.video).put("picture", row.picture).put("files", files);
        if (row.manifest != null) line.put("manifest", row.manifest);
        return line.toString();
    }

    /** The row [line] holds, or null when it isn't one of ours. */
    @Nullable
    static Row parse(String line) {
        try {
            JSONObject read = new JSONObject(line);
            JSONArray listed = read.getJSONArray("files");
            List<MediaSave.Rendition> files = new ArrayList<>(listed.length());
            for (int at = 0; at < listed.length(); at++) {
                JSONArray file = listed.getJSONArray(at);
                files.add(new MediaSave.Rendition(file.getString(0), file.getInt(1), file.getInt(2), file.getLong(3)));
            }
            String manifest = read.has("manifest") ? read.getString("manifest") : null;
            String id = read.getString("id");
            if (id.isEmpty() || (files.isEmpty() && manifest == null)) return null;
            return new Row(id, read.getString("owner"), read.getLong("time"), read.getBoolean("video"),
                    read.getString("picture"), files, manifest);
        } catch (JSONException skip) {
            return null;
        }
    }

    /** Forgets what this process holds, as a new process would. */
    public static void forgetForTests() {
        synchronized (LOCK) {
            ROWS.clear();
            loadedFrom = null;
        }
        WRITING.set(false);
    }
}
