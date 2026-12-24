/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Shared bounded cache; callers provide a monotonic millisecond clock. */
public final class TrafficTileCache {
    private static final int FETCH_BATCH_SIZE = 12;
    private static final long STALE_GRACE_MILLIS = 60_000;
    public interface Fetcher {
        List<List<TrafficTileDecoder.Line>> fetch(List<ViewportTiles.Tile> tiles) throws IOException;
    }

    private static final class Entry {
        final long timestamp;
        final List<TrafficTileDecoder.Line> lines;
        Entry(long timestamp, List<TrafficTileDecoder.Line> lines) {
            this.timestamp = timestamp;
            this.lines = lines;
        }
    }

    private final int capacity;
    private final long ttlMillis;
    private final LinkedHashMap<ViewportTiles.Tile, Entry> entries =
            new LinkedHashMap<>(16, 0.75f, true);
    private final Set<ViewportTiles.Tile> inFlight = new HashSet<>();
    private long fetchVersion;

    static final class Batch {
        final List<ViewportTiles.Tile> tiles;
        final boolean waiting;
        final long version;

        Batch(List<ViewportTiles.Tile> tiles, boolean waiting, long version) {
            this.tiles = Collections.unmodifiableList(tiles);
            this.waiting = waiting;
            this.version = version;
        }
    }

    public TrafficTileCache(int capacity, long ttlMillis) {
        if (capacity < 1 || capacity > 4096 || ttlMillis < 1) {
            throw new IllegalArgumentException("Invalid cache configuration");
        }
        this.capacity = capacity;
        this.ttlMillis = ttlMillis;
    }

    public List<TrafficTileDecoder.Line> load(List<ViewportTiles.Tile> requested, long now,
                                             Fetcher fetcher) throws IOException {
        return load(requested, now, fetcher, false);
    }

    public synchronized long nextRefreshDelay(List<ViewportTiles.Tile> requested, long now) {
        long delay = ttlMillis;
        for (ViewportTiles.Tile tile : requested) {
            Entry entry = entries.get(tile);
            if (entry == null || now < entry.timestamp) return 0;
            delay = Math.min(delay, Math.max(0, ttlMillis - (now - entry.timestamp)));
        }
        return delay;
    }

    private boolean due(ViewportTiles.Tile tile, long now) {
        Entry entry = entries.get(tile);
        return entry == null || now < entry.timestamp || now - entry.timestamp >= ttlMillis;
    }

    synchronized Batch claim(List<ViewportTiles.Tile> requested, Set<ViewportTiles.Tile> failed, long now) {
        List<ViewportTiles.Tile> tiles = new ArrayList<>(FETCH_BATCH_SIZE);
        boolean waiting = false;
        for (ViewportTiles.Tile tile : requested) {
            if (failed.contains(tile) || !due(tile, now)) continue;
            if (inFlight.add(tile)) tiles.add(tile);
            else waiting = true;
            if (tiles.size() == FETCH_BATCH_SIZE) break;
        }
        return new Batch(tiles, waiting, fetchVersion);
    }

    synchronized void awaitChange(long version) throws InterruptedException {
        while (version == fetchVersion) wait();
    }

    synchronized void wakeFetchers() {
        fetchVersion++;
        notifyAll();
    }

    synchronized void release(Batch batch) {
        inFlight.removeAll(batch.tiles);
        wakeFetchers();
    }

    synchronized void store(List<ViewportTiles.Tile> tiles, List<List<TrafficTileDecoder.Line>> values, long now) throws IOException {
        if (values == null || values.size() != tiles.size()) throw new IOException("Incomplete tile response");
        for (List<TrafficTileDecoder.Line> value : values) {
            if (value == null) throw new IOException("Missing decoded tile");
        }
        for (int i = 0; i < tiles.size(); i++) put(tiles.get(i), values.get(i), now);
        while (entries.size() > capacity) entries.remove(entries.keySet().iterator().next());
    }

    private void put(ViewportTiles.Tile tile, List<TrafficTileDecoder.Line> lines, long now) {
        Entry previous = entries.get(tile);
        List<TrafficTileDecoder.Line> geometry = previous != null && sameGeometry(previous.lines, lines)
                ? previous.lines : Collections.unmodifiableList(new ArrayList<>(lines));
        entries.put(tile, new Entry(now, geometry));
    }

    private static boolean sameGeometry(List<TrafficTileDecoder.Line> first, List<TrafficTileDecoder.Line> second) {
        if (first.size() != second.size()) return false;
        for (int i = 0; i < first.size(); i++) {
            TrafficTileDecoder.Line a = first.get(i), b = second.get(i);
            if (a.style != b.style || !Arrays.equals(a.coordinates, b.coordinates)) return false;
        }
        return true;
    }

    synchronized List<List<TrafficTileDecoder.Line>> snapshotGroups(List<ViewportTiles.Tile> tiles, long now) {
        List<List<TrafficTileDecoder.Line>> groups = new ArrayList<>();
        for (ViewportTiles.Tile tile : tiles) {
            Entry entry = entries.get(tile);
            if (usable(entry, now) && !entry.lines.isEmpty()) groups.add(entry.lines);
        }
        return groups;
    }

    synchronized List<TrafficTileDecoder.Line> snapshot(List<ViewportTiles.Tile> tiles, long now) {
        List<TrafficTileDecoder.Line> result = new ArrayList<>();
        for (ViewportTiles.Tile tile : tiles) {
            Entry entry = entries.get(tile);
            if (usable(entry, now)) result.addAll(entry.lines);
        }
        return result;
    }

    synchronized List<ViewportTiles.Tile> renderTiles(List<ViewportTiles.Tile> requested, long now) {
        return renderTiles(requested, Collections.emptyList(), now);
    }

    synchronized List<ViewportTiles.Tile> renderTiles(List<ViewportTiles.Tile> requested,
                                                     List<ViewportTiles.Tile> previous, long now) {
        int baseZoom = ViewportTiles.baseZoom(requested);
        int detailZoom = baseZoom;
        for (ViewportTiles.Tile tile : requested) detailZoom = Math.max(detailZoom, tile.zoom);
        if (detailZoom == baseZoom) return requested;
        int detailDepth = detailZoom - baseZoom;
        int parentArea = 1 << (2 * detailDepth);
        Map<ViewportTiles.Tile, Integer> readyArea = new HashMap<>();
        Set<ViewportTiles.Tile> parentsWithDetail = new HashSet<>();
        for (ViewportTiles.Tile tile : requested) {
            if (tile.zoom == baseZoom) continue;
            Entry entry = entries.get(tile);
            if (!usable(entry, now)) continue;
            ViewportTiles.Tile parent = tile.ancestorAt(baseZoom);
            readyArea.merge(parent, 1 << (2 * (detailZoom - tile.zoom)), Integer::sum);
            if (entry.lines.stream().anyMatch(line -> TrafficMapContent.style(line.style) >= 0)) {
                parentsWithDetail.add(parent);
            }
        }
        Set<ViewportTiles.Tile> drawableParents = new HashSet<>(parentsWithDetail);
        parentsWithDetail.removeIf(tile -> readyArea.get(tile) != parentArea);
        Set<ViewportTiles.Tile> requestedTiles = new HashSet<>(requested);
        for (ViewportTiles.Tile tile : previous) {
            if (tile.zoom <= baseZoom || !requestedTiles.contains(tile)) continue;
            ViewportTiles.Tile parent = tile.ancestorAt(baseZoom);
            Entry entry = entries.get(tile);
            if (drawableParents.contains(parent) && usable(entry, now)
                    && entry.lines.stream().anyMatch(line -> TrafficMapContent.style(line.style) >= 0)) {
                parentsWithDetail.add(parent);
            }
        }
        List<ViewportTiles.Tile> render = new ArrayList<>(requested.size());
        for (ViewportTiles.Tile tile : requested) {
            if (tile.zoom == baseZoom ? !parentsWithDetail.contains(tile) : parentsWithDetail.contains(tile.ancestorAt(baseZoom))) {
                render.add(tile);
            }
        }
        return render;
    }

    synchronized long nextExpiryDelay(List<ViewportTiles.Tile> tiles, long now) {
        long delay = Long.MAX_VALUE;
        for (ViewportTiles.Tile tile : tiles) {
            Entry entry = entries.get(tile);
            if (usable(entry, now)) {
                delay = Math.min(delay, ttlMillis + STALE_GRACE_MILLIS - (now - entry.timestamp));
            }
        }
        return delay;
    }

    synchronized boolean hasBaseCoverage(List<ViewportTiles.Tile> tiles, long now) {
        int baseZoom = ViewportTiles.baseZoom(tiles);
        for (ViewportTiles.Tile tile : tiles) {
            if (tile.zoom == baseZoom && !usable(entries.get(tile), now)) return false;
        }
        return true;
    }

    synchronized void loadedTiles(List<ViewportTiles.Tile> tiles, long now, int[] details) {
        int baseZoom = ViewportTiles.baseZoom(tiles);
        for (ViewportTiles.Tile tile : tiles) {
            Entry entry = entries.get(tile);
            if (!usable(entry, now)) continue;
            int group = tile.zoom == baseZoom ? 0 : 1;
            details[group]++;
            details[group + 2] |= 1 << tile.zoom;
            if (entry.lines.stream().noneMatch(line -> TrafficMapContent.style(line.style) >= 0)) details[4]++;
        }
    }

    private boolean usable(Entry entry, long now) {
        return entry != null && now >= entry.timestamp && now - entry.timestamp < ttlMillis + STALE_GRACE_MILLIS;
    }

    public List<TrafficTileDecoder.Line> load(List<ViewportTiles.Tile> requested, long now,
                                             Fetcher fetcher, boolean refresh) throws IOException {
        if (requested.size() > capacity) throw new IOException("Viewport exceeds cache capacity");
        Set<ViewportTiles.Tile> unique = new HashSet<>(requested);
        if (unique.size() != requested.size()) throw new IOException("Duplicate tiles");
        List<ViewportTiles.Tile> missing = new ArrayList<>();
        synchronized (this) {
            for (ViewportTiles.Tile tile : requested) {
                if (refresh || due(tile, now)) missing.add(tile);
            }
        }
        List<List<TrafficTileDecoder.Line>> fetched = new ArrayList<>();
        for (int start = 0; start < missing.size(); start += 16) {
            List<ViewportTiles.Tile> batch = missing.subList(start, Math.min(start + 16, missing.size()));
            List<List<TrafficTileDecoder.Line>> response = fetcher.fetch(Collections.unmodifiableList(batch));
            if (response == null || response.size() != batch.size()) {
                throw new IOException("Incomplete tile response");
            }
            for (List<TrafficTileDecoder.Line> lines : response) {
                if (lines == null) throw new IOException("Missing decoded tile");
                fetched.add(lines);
            }
        }
        synchronized (this) {
            // Publish only after every batch succeeds, preserving the previous cache on failures.
            for (int i = 0; i < missing.size(); i++) {
                put(missing.get(i), fetched.get(i), now);
            }
            List<TrafficTileDecoder.Line> result = snapshot(requested, now);
            while (entries.size() > capacity) entries.remove(entries.keySet().iterator().next());
            return Collections.unmodifiableList(result);
        }
    }
}

