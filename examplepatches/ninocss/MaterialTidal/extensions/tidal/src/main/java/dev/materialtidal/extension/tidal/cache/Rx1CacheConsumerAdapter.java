package dev.materialtidal.extension.tidal.cache;

/**
 * Callback adapter wired by {@code DynamicCachePatch} to TIDAL's obfuscated RxJava 1
 * {@code Action1} interface so {@link PlaylistRamCache} can intercept {@code Observable.doOnNext}
 * emissions without reflection proxies or RxJava 1 compile-time dependencies.
 */
@SuppressWarnings("unused")
public final class Rx1CacheConsumerAdapter {

    private final String cacheKey;
    private final long ttlMs;
    private final Object pagerRef;

    public Rx1CacheConsumerAdapter(String cacheKey, long ttlMs, Object pagerRef) {
        this.cacheKey = cacheKey;
        this.ttlMs = ttlMs;
        this.pagerRef = pagerRef;
    }

    public void acceptImpl(Object item) {
        PlaylistRamCache.onItemEmitted(cacheKey, ttlMs, pagerRef, item);
    }
}
