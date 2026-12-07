package app.morphe.extension.ghome.events;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Live save status of events, shown in the camera's event list. Kept in memory. */
public final class SaveStatus {
    /** PAUSED: the video waits for Wi-Fi (Wi-Fi only setting). */
    public enum State {NONE, WAITING, PAUSED, ACTIVE, DONE, FAILED, EXPIRED}

    public volatile State event = State.NONE;
    public volatile State video = State.NONE;
    /** Video download progress, 0-100, or -1 when the size is unknown. */
    public volatile int videoProgress = -1;

    private static final Map<String, SaveStatus> statuses = new ConcurrentHashMap<>();

    public static SaveStatus of(String sessionId) {
        return statuses.computeIfAbsent(sessionId, id -> new SaveStatus());
    }

    public static SaveStatus peek(String sessionId) {
        return statuses.get(sessionId);
    }

    /** Sets the event state and refreshes the list rows. */
    public static void event(String sessionId, State state) {
        of(sessionId).event = state;
        EventMarker.refresh(sessionId);
    }

    /** Sets the video state and refreshes the list rows. */
    public static void video(String sessionId, State state, int progress) {
        SaveStatus status = of(sessionId);
        status.video = state;
        status.videoProgress = progress;
        EventMarker.refresh(sessionId);
    }
}
