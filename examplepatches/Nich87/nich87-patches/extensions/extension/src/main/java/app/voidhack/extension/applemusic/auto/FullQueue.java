package app.voidhack.extension.applemusic.auto;

import android.content.Context;
import android.media.MediaDescription;
import android.media.session.MediaSession;
import android.media.session.MediaSession.QueueItem;
import android.net.Uri;
import android.os.Bundle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Publishes the upcoming local queue while Android Auto is projecting. */
public final class FullQueue {
    private static final String ITEM_ID = "com.apple.android.music.playback.metadata.ITEM_QUEUE_ID";
    private static FullQueue instance;
    // Media3 uses nonnegative int timeline indices. The platform accepts long queue IDs and
    // narrows them to int only inside its authorized skip command.
    private static int nextToken = Integer.MIN_VALUE;

    public interface Player {
        Source voidhackQueueSource();
        void skipToQueueItemWithId(long id);
        boolean canSkipToQueueItem();
        void play();
    }

    public interface Source {
        int getCurrentIndex();
        int getItemCount();
        long getIdAtIndex(int index);
        int indexOfId(long id);
        boolean isItemAtIndexPlayable(int index);
        Track voidhackTrack(int index);
    }

    public interface Track {
        String getTitle();
        String getArtistName();
        String getAlbumTitle();
        String getArtworkUrl(int width, int height);
    }

    private Object connection;
    private boolean projecting;
    private MediaSession session;
    private List<QueueItem> nativeQueue;
    private Player player;
    private Map<Long, Integer> keys = new HashMap<>();
    private Map<Integer, Long> selections = new HashMap<>();

    private FullQueue() {}

    // Bound to the CarConnection LiveData packaged with this version of Apple Music.
    private static Object observe(Context context, FullQueue observer) { return null; }
    private static void unobserve(Object connection, FullQueue observer) {}

    public static synchronized void attach(Context service) {
        detach();
        FullQueue queue = new FullQueue();
        instance = queue;
        queue.connection = observe(service, queue);
    }

    public static synchronized void detach() {
        FullQueue queue = instance;
        instance = null;
        if (queue != null && queue.connection != null) unobserve(queue.connection, queue);
    }

    public void onChanged(Object state) {
        synchronized (FullQueue.class) {
            boolean active = Integer.valueOf(2).equals(state);
            if (this == instance && projecting != active) {
                projecting = active;
                if (session != null) publish();
            }
        }
    }

    public static synchronized void bind(Object controller) {
        FullQueue queue = instance;
        if (queue != null && queue.player != controller) {
            queue.player = controller instanceof Player ? (Player) controller : null;
            queue.keys.clear();
            queue.selections.clear();
        }
    }

    public static synchronized void setQueue(MediaSession session, List<QueueItem> rows) {
        FullQueue queue = instance;
        if (queue == null) {
            session.setQueue(rows);
            return;
        }
        queue.session = session;
        queue.nativeQueue = rows;
        queue.publish();
    }

    private void publish() {
        Source source = projecting && player != null ? player.voidhackQueueSource() : null;
        List<QueueItem> rows = null;
        if (source != null && nativeQueue != null && !nativeQueue.isEmpty()) {
            synchronized (source) {
                rows = upcoming(source);
            }
        }
        if (rows == null) {
            keys.clear();
            selections.clear();
        }
        session.setQueue(rows != null ? rows : nativeQueue);
    }

    private List<QueueItem> upcoming(Source source) {
        int current = source.getCurrentIndex();
        int count = source.getItemCount();
        if (current < 0 || current >= count || nativeQueue.size() >= count - current) return null;
        QueueItem playing = nativeQueue.get(0);
        // Media3 can deliver an older timeline after a track change while artwork is loading.
        if (!hasId(playing, source.getIdAtIndex(current))) return null;

        List<QueueItem> rows = new ArrayList<>(count - current);
        Map<Long, Integer> publishedKeys = new HashMap<>();
        Map<Integer, Long> publishedSelections = new HashMap<>();
        rows.add(playing);
        for (int i = current + 1; i < count; i++) {
            if (!source.isItemAtIndexPlayable(i)) continue;
            long queueId = source.getIdAtIndex(i);
            int position = rows.size();
            if (position < nativeQueue.size() && hasId(nativeQueue.get(position), queueId)) {
                rows.add(nativeQueue.get(position));
                continue;
            }
            Track track = source.voidhackTrack(i);
            if (track == null) continue;
            Integer existingKey = keys.get(queueId);
            int key = existingKey == null ? token() : existingKey;
            MediaDescription.Builder description = new MediaDescription.Builder()
                    .setMediaId(Long.toString(queueId)).setTitle(track.getTitle())
                    .setSubtitle(track.getArtistName()).setDescription(track.getAlbumTitle());
            String artwork = track.getArtworkUrl(256, 256);
            if (artwork != null && !artwork.isEmpty()) description.setIconUri(Uri.parse(artwork));
            rows.add(new QueueItem(description.build(), Integer.toUnsignedLong(key)));
            publishedKeys.put(queueId, key);
            publishedSelections.put(key, queueId);
        }
        keys = publishedKeys;
        selections = publishedSelections;
        return rows;
    }

    private static boolean hasId(QueueItem item, long id) {
        Bundle extras = item.getDescription().getExtras();
        return extras != null && extras.getLong(ITEM_ID, -1) == id;
    }

    private static int token() {
        if (nextToken == -1) nextToken = Integer.MIN_VALUE;
        return nextToken++;
    }

    public static synchronized void select(int key, Object controller) {
        FullQueue queue = instance;
        if (queue == null || !queue.projecting || controller != queue.player || queue.player == null) return;
        Long id = queue.selections.get(key);
        Source source = queue.player.voidhackQueueSource();
        if (id == null || source == null) return;
        synchronized (source) {
            int position = source.indexOfId(id);
            if (position >= 0 && source.isItemAtIndexPlayable(position) && queue.player.canSkipToQueueItem()) {
                queue.player.skipToQueueItemWithId(id);
                queue.player.play();
            }
        }
    }
}
