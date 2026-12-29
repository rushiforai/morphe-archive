package app.voidhack.extension.applemusic.discord;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

final class DiscordArtworkCache {
    private static final int LIMIT = 256;
    private static final long POSITIVE_TTL = TimeUnit.DAYS.toMillis(7);
    private static final long NEGATIVE_TTL = TimeUnit.MINUTES.toMillis(10);

    interface Storage {
        String read();
        void write(String data);
    }

    private static final class Cached {
        final long time;
        final DiscordArtwork image;

        Cached(long time, DiscordArtwork image) {
            this.time = time;
            this.image = image;
        }

        boolean valid(long now) {
            return time > 0 && now >= time && now - time < (image == null ? NEGATIVE_TTL : POSITIVE_TTL);
        }
    }

    private final Map<String, Cached> entries = new LinkedHashMap<String, Cached>(LIMIT, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Cached> eldest) {
            return size() > LIMIT;
        }
    };
    private final Executor io;
    private final Executor worker;
    private final Storage storage;
    private final DiscordArtwork.Lookup lookup;
    private final LongSupplier clock;
    private final Runnable refresh;
    private volatile String pending;
    private boolean loaded;

    DiscordArtworkCache(Executor io, Executor worker, Storage storage, DiscordArtwork.Lookup lookup,
                        LongSupplier clock, Runnable refresh) {
        this.io = io;
        this.worker = worker;
        this.storage = storage;
        this.lookup = lookup;
        this.clock = clock;
        this.refresh = refresh;
    }

    // Called only on the presence worker. The single I/O thread keeps just the latest queued miss.
    DiscordArtwork select(String country, String id, boolean playing) {
        if (DiscordArtwork.storeId(id, 0) == null) {
            pending = null;
            return null;
        }
        String key = country + ":" + id;
        Cached hit = cached(key);
        if (hit != null || !playing) {
            pending = null;
            return hit == null ? null : hit.image;
        }
        if (!key.equals(pending)) {
            pending = key;
            io.execute(() -> resolve(key, country, id));
        }
        return null;
    }

    private synchronized Cached cached(String key) {
        Cached entry = entries.get(key);
        return entry != null && entry.valid(clock.getAsLong()) ? entry : null;
    }

    void preload() {
        io.execute(() -> {
            load();
            worker.execute(refresh);
        });
    }

    private void resolve(String key, String country, String id) {
        load();
        if (!key.equals(pending)) return;
        Cached entry = cached(key);
        if (entry == null) {
            DiscordArtwork image = null;
            try {
                image = DiscordArtwork.lookup(lookup, country, id);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (Exception ignored) {
                // Offline, rate limited or malformed. Leave the artwork out until the next retry.
            }
            entry = new Cached(clock.getAsLong(), image);
            synchronized (this) {
                entries.put(key, entry);
            }
            save();
        }
        worker.execute(() -> {
            if (!key.equals(pending)) return;
            pending = null;
            // Re-read sharing and the winning session. Never publish a captured activity.
            Cached hit = cached(key);
            if (hit != null && hit.image != null) refresh.run();
        });
    }

    private void load() {
        if (loaded) return;
        loaded = true;
        try {
            JSONArray data = new JSONArray(storage.read());
            Map<String, Cached> restored = new LinkedHashMap<>();
            for (int i = Math.max(0, data.length() - LIMIT); i < data.length(); i++) {
                JSONObject item = data.optJSONObject(i);
                if (item == null) continue;
                String key = item.optString("key");
                if (key.length() < 4 || !key.substring(0, 3).matches("[a-z]{2}:")) continue;
                String id = DiscordArtwork.storeId(key.substring(3), 0);
                if (id == null) continue;
                DiscordArtwork image = DiscordArtwork.fromCache(id, item);
                if (image == null && item.has("url")) continue;
                Cached entry = new Cached(item.optLong("time"), image);
                if (entry.valid(clock.getAsLong())) restored.put(key, entry);
            }
            synchronized (this) {
                entries.putAll(restored);
            }
        } catch (Exception ignored) {
            // An unreadable cache is a cold miss.
        }
    }

    private void save() {
        Map<String, Cached> snapshot;
        synchronized (this) {
            snapshot = new LinkedHashMap<>(entries);
        }
        try {
            JSONArray data = new JSONArray();
            for (Map.Entry<String, Cached> item : snapshot.entrySet()) {
                Cached entry = item.getValue();
                if (!entry.valid(clock.getAsLong())) continue;
                JSONObject value = new JSONObject().put("key", item.getKey()).put("time", entry.time);
                if (entry.image != null) value.put("url", entry.image.url);
                data.put(value);
            }
            storage.write(data.toString());
        } catch (Exception ignored) {
            // Keep serving verified results from memory if persistence is unavailable.
        }
    }
}
