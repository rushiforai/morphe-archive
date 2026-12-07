package app.morphe.extension.ghome.events;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;

/** A camera event saved on the device: its details, and the files saved next to it. */
public final class SavedEvent {
    public final String sessionId;
    public final String deviceId;
    public final String title;
    public final String subtitle;
    public final long startMillis;
    public final long endMillis;
    /** When it was saved. */
    public final long savedAtMillis;
    /** The saved video (a file URI), or null. */
    public final String videoUri;
    /** The folder holding the event's snapshot.jpg, climax.jpg and video.mp4. */
    public final File folder;

    SavedEvent(String sessionId, String deviceId, String title, String subtitle, long startMillis,
               long endMillis, long savedAtMillis, String videoUri, File folder) {
        this.sessionId = sessionId;
        this.deviceId = deviceId;
        this.title = title;
        this.subtitle = subtitle;
        this.startMillis = startMillis;
        this.endMillis = endMillis;
        this.savedAtMillis = savedAtMillis;
        this.videoUri = videoUri;
        this.folder = folder;
    }

    public File snapshot() {
        return new File(folder, "snapshot.jpg");
    }

    public File climax() {
        return new File(folder, "climax.jpg");
    }

    /** The image to show: the snapshot, else the climax frame. */
    public File image() {
        return snapshot().isFile() ? snapshot() : climax();
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject()
                .put("sessionId", sessionId)
                .put("deviceId", deviceId)
                .put("title", title)
                .put("subtitle", subtitle)
                .put("start", startMillis)
                .put("end", endMillis)
                .put("savedAt", savedAtMillis)
                .putOpt("videoUri", videoUri);
    }

    static SavedEvent fromJson(JSONObject json, File folder) {
        return new SavedEvent(json.optString("sessionId"), json.optString("deviceId"),
                json.optString("title"), json.optString("subtitle"), json.optLong("start"),
                json.optLong("end"), json.optLong("savedAt"),
                json.has("videoUri") ? json.optString("videoUri") : null, folder);
    }
}
