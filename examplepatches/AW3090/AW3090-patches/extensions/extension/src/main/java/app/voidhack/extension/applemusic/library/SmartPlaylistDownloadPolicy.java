package app.voidhack.extension.applemusic.library;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One entry per eligible library item, in playlist order. */
final class SmartPlaylistDownloadPolicy {
    enum State { HIDDEN, DOWNLOAD, DOWNLOADING, DOWNLOADED }

    private static final class Item {
        final Object song;
        boolean downloaded, downloading;

        Item(Object song) { this.song = song; }
    }

    private final Map<Long, Item> items = new LinkedHashMap<>();
    private int downloaded, downloading;

    void add(long pid, Object song, boolean available, boolean allowed, boolean complete, boolean active) {
        if (!available || !allowed || items.containsKey(pid)) return;
        items.put(pid, new Item(song));
        update(pid, complete, active);
    }

    void update(long pid, boolean complete, boolean active) {
        Item item = items.get(pid);
        if (item == null) return;
        if (item.downloaded) downloaded--;
        if (item.downloading) downloading--;
        item.downloaded = complete;
        item.downloading = !complete && active;
        if (item.downloaded) downloaded++;
        if (item.downloading) downloading++;
    }

    State state(boolean enqueueing) {
        if (items.isEmpty()) return State.HIDDEN;
        if (downloaded == items.size()) return State.DOWNLOADED;
        return enqueueing || downloading > 0 ? State.DOWNLOADING : State.DOWNLOAD;
    }

    List<Object> pending() {
        List<Object> pending = new ArrayList<>();
        for (Item item : items.values()) {
            if (!item.downloaded && !item.downloading) pending.add(item.song);
        }
        return pending;
    }
}
