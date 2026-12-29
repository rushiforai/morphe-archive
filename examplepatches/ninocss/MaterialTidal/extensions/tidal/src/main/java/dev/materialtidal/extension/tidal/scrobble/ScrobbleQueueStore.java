package dev.materialtidal.extension.tidal.scrobble;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.materialtidal.extension.tidal.scrobble.ScrobbleModels.QueuedScrobble;

/**
 * Persistent atomic offline queue storing pending Last.fm &amp; ListenBrainz scrobbles as JSON.
 */
@SuppressWarnings("unused")
public final class ScrobbleQueueStore {

    public static final int MAX_QUEUE_SIZE = 500;
    public static final String QUEUE_FILE_NAME = "materialtidal_scrobble_queue.json";

    private final File file;
    private final List<QueuedScrobble> items = new ArrayList<>();
    private boolean loaded;

    public ScrobbleQueueStore(File file) {
        this.file = file;
    }

    public synchronized void loadIfNeeded() {
        if (loaded) {
            return;
        }
        loaded = true;
        items.clear();
        if (file == null || !file.isFile()) {
            return;
        }
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) >= 0) {
                out.write(buf, 0, n);
            }
            String json = new String(out.toByteArray(), StandardCharsets.UTF_8);
            List<Object> arr = ScrobbleModels.parseJsonArray(json);
            if (arr != null) {
                Set<String> seen = new HashSet<>();
                for (Object el : arr) {
                    if (el instanceof Map) {
                        @SuppressWarnings("unchecked")
                        QueuedScrobble q = QueuedScrobble.fromMap((Map<String, Object>) el);
                        if (q != null && !q.isComplete() && seen.add(q.dedupeKey())) {
                            items.add(q);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public synchronized boolean enqueue(QueuedScrobble item) {
        if (item == null || item.track == null || !item.track.isScrobbleEligible() || item.isComplete()) {
            return false;
        }
        loadIfNeeded();
        String key = item.dedupeKey();
        for (QueuedScrobble existing : items) {
            if (existing.dedupeKey().equals(key)) {
                return false;
            }
        }
        items.add(item);
        while (items.size() > MAX_QUEUE_SIZE) {
            items.remove(0);
        }
        saveLocked();
        return true;
    }

    public synchronized List<QueuedScrobble> snapshot() {
        loadIfNeeded();
        List<QueuedScrobble> copy = new ArrayList<>(items.size());
        for (QueuedScrobble q : items) {
            copy.add(new QueuedScrobble(q.track, q.pendingLastFm, q.pendingListenBrainz, q.attempts, q.nextRetryAtMs));
        }
        return copy;
    }

    public synchronized int size() {
        loadIfNeeded();
        return items.size();
    }

    public synchronized void clear() {
        loaded = true;
        items.clear();
        saveLocked();
    }

    public synchronized void markLastFmDone(Set<String> dedupeKeys) {
        if (dedupeKeys == null || dedupeKeys.isEmpty()) {
            return;
        }
        loadIfNeeded();
        boolean changed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            QueuedScrobble q = items.get(i);
            if (dedupeKeys.contains(q.dedupeKey()) && q.pendingLastFm) {
                q.pendingLastFm = false;
                changed = true;
                if (q.isComplete()) {
                    items.remove(i);
                }
            }
        }
        if (changed) {
            saveLocked();
        }
    }

    public synchronized void markListenBrainzDone(Set<String> dedupeKeys) {
        if (dedupeKeys == null || dedupeKeys.isEmpty()) {
            return;
        }
        loadIfNeeded();
        boolean changed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            QueuedScrobble q = items.get(i);
            if (dedupeKeys.contains(q.dedupeKey()) && q.pendingListenBrainz) {
                q.pendingListenBrainz = false;
                changed = true;
                if (q.isComplete()) {
                    items.remove(i);
                }
            }
        }
        if (changed) {
            saveLocked();
        }
    }

    public synchronized void recordRetry(Set<String> dedupeKeys, long nextRetryAtMs) {
        if (dedupeKeys == null || dedupeKeys.isEmpty()) {
            return;
        }
        loadIfNeeded();
        boolean changed = false;
        for (QueuedScrobble q : items) {
            if (dedupeKeys.contains(q.dedupeKey())) {
                q.attempts++;
                q.nextRetryAtMs = Math.max(q.nextRetryAtMs, nextRetryAtMs);
                changed = true;
            }
        }
        if (changed) {
            saveLocked();
        }
    }

    private void saveLocked() {
        if (file == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(items.get(i).toJson());
        }
        sb.append(']');
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);

        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        File tmp = new File(file.getPath() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(bytes);
            out.flush();
        } catch (Throwable t) {
            return;
        }
        if (file.exists()) {
            file.delete();
        }
        tmp.renameTo(file);
    }
}
