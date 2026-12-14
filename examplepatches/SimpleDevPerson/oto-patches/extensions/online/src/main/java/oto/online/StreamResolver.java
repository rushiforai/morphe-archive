package oto.online;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.function.LongSupplier;

final class StreamResolver<T> {
    interface Lookup<T> {
        List<T> resolve(String video) throws IOException;
    }

    private final Executor workers;
    private final Lookup<T> lookup;
    private final LongSupplier clock;
    private final long lifetime;
    private final int capacity;
    private final Map<String, CacheEntry<T>> cache = new LinkedHashMap<>(16, .75f, true);
    private final Map<String, Future<List<T>>> pending = new HashMap<>();

    StreamResolver(Executor workers, Lookup<T> lookup, LongSupplier clock, long lifetime, int capacity) {
        this.workers = workers;
        this.lookup = lookup;
        this.clock = clock;
        this.lifetime = lifetime;
        this.capacity = capacity;
    }

    List<T> resolve(String video) throws IOException {
        try {
            return request(video).get();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IOException("Ricerca della sorgente interrotta", stopped);
        } catch (ExecutionException unavailable) {
            Throwable cause = unavailable.getCause();
            if (cause instanceof IOException) throw (IOException) cause;
            throw new IOException("Sorgente YouTube non disponibile", cause);
        }
    }

    synchronized void warm(String video) {
        if (pending.isEmpty()) request(video);
    }

    synchronized void invalidate(String video) {
        cache.remove(video);
        pending.remove(video);
    }

    synchronized Future<List<T>> request(String video) {
        CacheEntry<T> cached = cache.get(video);
        if (cached != null) {
            if (clock.getAsLong() - cached.at < lifetime) {
                return CompletableFuture.completedFuture(cached.streams);
            }
            cache.remove(video);
        }
        Future<List<T>> running = pending.get(video);
        if (running != null) return running;
        FutureTask<List<T>> request = new FutureTask<List<T>>(
                () -> Collections.unmodifiableList(new ArrayList<>(lookup.resolve(video)))) {
            @Override protected void done() {
                List<T> result;
                try {
                    result = get();
                } catch (InterruptedException stopped) {
                    Thread.currentThread().interrupt();
                    result = Collections.emptyList();
                } catch (ExecutionException unavailable) {
                    result = Collections.emptyList();
                }
                synchronized (StreamResolver.this) {
                    if (pending.get(video) != this) return;
                    pending.remove(video);
                    if (result.isEmpty()) return;
                    cache.put(video, new CacheEntry<>(clock.getAsLong(), result));
                    if (cache.size() > capacity) cache.remove(cache.keySet().iterator().next());
                }
            }
        };
        pending.put(video, request);
        workers.execute(request);
        return request;
    }

    private static final class CacheEntry<T> {
        final long at;
        final List<T> streams;

        CacheEntry(long at, List<T> streams) {
            this.at = at;
            this.streams = streams;
        }
    }
}
