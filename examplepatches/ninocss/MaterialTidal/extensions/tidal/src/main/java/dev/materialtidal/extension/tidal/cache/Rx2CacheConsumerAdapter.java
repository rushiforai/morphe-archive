package dev.materialtidal.extension.tidal.cache;

/**
 * Callback adapter wired by {@code DynamicCachePatch} to RxJava 2
 * {@code io.reactivex.functions.Consumer} so {@link DynamicPageRamCache} can intercept
 * {@code Observable.doOnNext} emissions cleanly.
 */
@SuppressWarnings("unused")
public final class Rx2CacheConsumerAdapter {

    private final String cacheKey;
    private final String category;
    private final long ttlMs;

    public Rx2CacheConsumerAdapter(String cacheKey, String category, long ttlMs) {
        this.cacheKey = cacheKey;
        this.category = category;
        this.ttlMs = ttlMs;
    }

    public void acceptImpl(Object item) {
        DynamicPageRamCache.onPageEmitted(cacheKey, category, ttlMs, item);
    }
}
