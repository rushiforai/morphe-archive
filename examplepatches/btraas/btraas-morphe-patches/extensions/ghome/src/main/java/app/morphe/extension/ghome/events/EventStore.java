package app.morphe.extension.ghome.events;

import android.content.Context;
import android.net.Uri;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.ghome.settings.CameraSettings;
import app.morphe.extension.shared.Logger;

/**
 * Camera events saved on the device, one folder per event in the app's files:
 * morphe_events/{sessionId}/ with event.json, snapshot images and the video. Nothing is saved to
 * the gallery. Videos are removed after the video retention (hours), whole events after the
 * history retention (hours, never shorter).
 */
public final class EventStore {
    private static final String FOLDER = "morphe_events";

    private EventStore() {
    }

    private static File root(Context context) {
        File root = new File(context.getFilesDir(), FOLDER);
        //noinspection ResultOfMethodCallIgnored
        root.mkdirs();
        return root;
    }

    private static String safeName(String sessionId) {
        return sessionId.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    /** Saved events by session id, read once from disk, kept current by the store. */
    private static volatile java.util.Map<String, SavedEvent> cache;
    private static final Object cacheLock = new Object();

    /** Saved events in memory. Once loaded, reads take no lock (cleanUp holds the store's while it reads the disk). */
    private static java.util.Map<String, SavedEvent> memory(Context context) {
        java.util.Map<String, SavedEvent> events = cache;
        if (events != null) return events;
        synchronized (cacheLock) {
            if (cache == null && context != null) load(context);
            return cache == null ? java.util.Collections.emptyMap() : cache;
        }
    }

    /** Reads the cache under the store's lock: no save or removal lands between the read and it. */
    private static synchronized void load(Context context) {
        java.util.Map<String, SavedEvent> events = new java.util.concurrent.ConcurrentHashMap<>();
        for (SavedEvent event : all(context)) events.put(event.sessionId, event);
        cache = events;
    }

    /** The saved event, from memory. */
    static SavedEvent cached(String sessionId) {
        return memory(app.morphe.extension.shared.Utils.getContext()).get(sessionId);
    }

    /** All saved events from memory, newest first. */
    static List<SavedEvent> saved(Context context) {
        List<SavedEvent> events = new ArrayList<>(memory(context).values());
        events.sort(Comparator.comparingLong((SavedEvent e) -> e.startMillis).reversed());
        return events;
    }

    /** Saves the event's details. Returns the saved event, with its folder for the media files. */
    public static synchronized SavedEvent save(Context context, String sessionId, String deviceId,
                                               String title, String subtitle, long startMillis, long endMillis) {
        File folder = new File(root(context), safeName(sessionId));
        //noinspection ResultOfMethodCallIgnored
        folder.mkdirs();
        SavedEvent event = new SavedEvent(sessionId, deviceId, title, subtitle, startMillis, endMillis,
                System.currentTimeMillis(), null, folder);
        write(event);
        return event;
    }

    /** The saved event, or null. */
    public static synchronized SavedEvent find(Context context, String sessionId) {
        File folder = new File(root(context), safeName(sessionId));
        File file = new File(folder, "event.json");
        if (!file.isFile()) return null;
        try {
            String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            return SavedEvent.fromJson(new JSONObject(text), folder);
        } catch (Exception ex) {
            Logger.printException(() -> "EventStore read failure: " + folder, ex);
            return null;
        }
    }

    /** Records the event's saved video. */
    public static synchronized void setVideoUri(Context context, SavedEvent event, String videoUri) {
        write(new SavedEvent(event.sessionId, event.deviceId, event.title, event.subtitle, event.startMillis,
                event.endMillis, event.savedAtMillis, videoUri, event.folder));
    }

    private static void write(SavedEvent event) {
        if (cache != null) cache.put(event.sessionId, event);
        try {
            Files.write(new File(event.folder, "event.json").toPath(),
                    event.toJson().toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            Logger.printException(() -> "EventStore write failure", ex);
        }
    }

    /** All saved events read from disk, newest first. */
    private static synchronized List<SavedEvent> all(Context context) {
        List<SavedEvent> events = new ArrayList<>();
        File[] folders = root(context).listFiles(File::isDirectory);
        if (folders == null) return events;
        for (File folder : folders) {
            File file = new File(folder, "event.json");
            if (!file.isFile()) continue;
            try {
                String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
                events.add(SavedEvent.fromJson(new JSONObject(text), folder));
            } catch (Exception ex) {
                Logger.printException(() -> "EventStore read failure: " + folder, ex);
            }
        }
        events.sort(Comparator.comparingLong((SavedEvent e) -> e.startMillis).reversed());
        return events;
    }

    /** Saved events of one camera from memory, newest first. */
    public static List<SavedEvent> forDevice(Context context, String deviceId) {
        List<SavedEvent> events = new ArrayList<>();
        for (SavedEvent event : saved(context)) {
            if (event.deviceId.equals(deviceId)) events.add(event);
        }
        return events;
    }

    /** Copies a stream into a file of the event, replacing it. */
    public static void writeFile(File file, InputStream in) throws IOException {
        File partial = new File(file.getPath() + ".part");
        try (OutputStream out = new FileOutputStream(partial)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
        }
        if (!partial.renameTo(file)) throw new IOException("Could not move " + partial);
    }

    /** Runs cleanUp off the main thread. */
    public static void cleanUpAsync(Context context) {
        new Thread(() -> cleanUp(context), "MorpheEventCleanup").start();
    }

    /** Whether the file is an mp4 (its "ftyp" box), not an error response. */
    public static boolean isPlayable(File file) {
        if (!file.isFile() || file.length() < 12) return false;
        try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
            byte[] header = new byte[8];
            return in.read(header) == 8 && header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p';
        } catch (IOException ex) {
            return false;
        }
    }

    /** Removes videos and events past their retention. Also removes everything when turned off. */
    public static synchronized void cleanUp(Context context) {
        long now = System.currentTimeMillis();
        for (SavedEvent event : all(context)) {
            String id = event.deviceId;
            long videoAge = TimeUnit.HOURS.toMillis(Math.max(1, CameraSettings.eventVideoHours(id)));
            long eventAge = TimeUnit.HOURS.toMillis(Math.max(1, CameraSettings.eventHistoryHours(id)));
            boolean keepVideos = CameraSettings.saveEventVideos(id);
            boolean keepEvents = CameraSettings.keepEventHistory(id);
            long age = now - Math.max(event.startMillis, 0);
            boolean removeEvent = !keepEvents || age > eventAge;
            // A saved video that is not an mp4 (an error response) is no saved video.
            if (event.videoUri != null && "file".equals(Uri.parse(event.videoUri).getScheme())
                    && !isPlayable(new File(Uri.parse(event.videoUri).getPath()))) {
                new File(Uri.parse(event.videoUri).getPath()).delete();
                setVideoUri(context, event, null);
                continue;
            }
            if (event.videoUri != null && (removeEvent || !keepVideos || age > videoAge)) {
                deleteVideo(event);
                if (!removeEvent) setVideoUri(context, event, null);
            }
            if (removeEvent) {
                deleteRecursively(event.folder);
                if (cache != null) cache.remove(event.sessionId);
            }
        }
    }

    private static void deleteVideo(SavedEvent event) {
        try {
            //noinspection ResultOfMethodCallIgnored
            new File(Uri.parse(event.videoUri).getPath()).delete();
        } catch (Exception ex) {
            Logger.printException(() -> "EventStore video delete failure: " + event.videoUri, ex);
        }
    }

    private static void deleteRecursively(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteRecursively(child);
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
