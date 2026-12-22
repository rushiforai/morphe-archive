package app.keyboardspeed.extension;

import android.util.Log;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Fixes the downloads of Morphe Patches 2.6, which can get stuck at 0% for videos longer than about a minute.
 * <p>
 * To download a video, Morphe asks YouTube for its streams as another device, from a list of clients.
 * Morphe Patches 2.6 asks as visionOS first, but YouTube can refuse all but about the first minute of its streams.
 * Morphe Patches 2.7 no longer uses visionOS and asks as a TV first, the same as done here.
 */
@SuppressWarnings("unused")
public final class FixDownloadsPatch {
    private static final String TAG = "FixDownloads";

    private static final String MORPHE_CHANNEL_ID_REQUEST =
            "app.morphe.extension.youtube.patches.utils.requests.ChannelIdRequest";

    private static final String BROKEN_CLIENT_PREFIX = "VISIONOS";
    private static final String PREFERRED_CLIENT = "TV_DASH";

    private FixDownloadsPatch() {
    }

    /**
     * Injection point. Called once, with the clients of Morphe in the order they are tried.
     *
     * @return The clients to use instead. The same list if it has no broken clients.
     */
    public static List<?> getDownloadClients(List<?> clients) {
        try {
            List<Object> working = new ArrayList<>();
            Object preferred = null;
            for (Object client : clients) {
                String name = ((Enum<?>) client).name();
                if (name.startsWith(BROKEN_CLIENT_PREFIX)) continue;
                if (name.equals(PREFERRED_CLIENT)) {
                    preferred = client;
                } else {
                    working.add(client);
                }
            }
            if (preferred != null) {
                working.add(0, preferred);
            }
            if (working.isEmpty() || working.size() == clients.size()) {
                return clients; // Nothing is broken, such as with Morphe Patches 2.7.
            }
            Log.i(TAG, "Download clients: " + working + " instead of: " + clients);
            return Collections.unmodifiableList(working);
        } catch (Exception ex) {
            Log.e(TAG, "getDownloadClients failure", ex);
            return clients;
        }
    }

    /**
     * Injection point. Called off the main thread for a video that is exported.
     *
     * @param title The title of the video, or the video id if the client did not send the title.
     */
    public static String getTitle(String videoId, String title) {
        if (!videoId.equals(title)) {
            return title;
        }
        try {
            fetchVideoInfo(videoId);
            String fetched = (String) channelIdRequestClass().getMethod("getVideoTitleIfAvailable", String.class)
                    .invoke(null, videoId);
            return fetched == null || fetched.isEmpty() ? title : fetched;
        } catch (Exception ex) {
            Log.e(TAG, "getTitle failure", ex);
            return title;
        }
    }

    /**
     * Injection point. Called off the main thread for a video that is exported.
     *
     * @param title  The title of the video, or the video id if the client did not send the title.
     * @param author The channel name, or null if the client did not send it.
     */
    public static String getAuthor(String videoId, String title, String author) {
        if (author != null || !videoId.equals(title)) {
            return author;
        }
        try {
            Pair<?, ?> info = fetchVideoInfo(videoId);
            return info != null && info.first instanceof String name && !name.isEmpty() ? name : null;
        } catch (Exception ex) {
            Log.e(TAG, "getAuthor failure", ex);
            return null;
        }
    }

    /**
     * @return The channel name and channel id of the video, or null. Waits for the request, which Morphe caches.
     */
    private static Pair<?, ?> fetchVideoInfo(String videoId) throws ReflectiveOperationException {
        Class<?> type = channelIdRequestClass();
        Object request = type.getMethod("fetchRequestIfNeeded", String.class).invoke(null, videoId);
        return (Pair<?, ?>) type.getMethod("getChannelInfo").invoke(request);
    }

    private static Class<?> channelIdRequestClass() throws ClassNotFoundException {
        return Class.forName(MORPHE_CHANNEL_ID_REQUEST, true, FixDownloadsPatch.class.getClassLoader());
    }
}
