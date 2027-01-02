package dev.electroundead.gboardvoice;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TinyAsrModelCacheTest {

    private static TinyAsrNative.ModelOpener stubOpener(AtomicLong seq) {
        return key -> new TinyAsrNative.LoadedModel(seq.incrementAndGet(), key, new String[]{"ru"});
    }

    @Test
    public void evictsLeastRecentlyUsedIdleModelWhenCapReached() {
        List<Long> closed = new ArrayList<>();
        AtomicLong seq = new AtomicLong(100);
        TinyAsrNative.ModelCache cache = new TinyAsrNative.ModelCache(2, closed::add);

        TinyAsrNative.LoadedModel m1 = cache.getOrLoad("pack1", stubOpener(seq));
        TinyAsrNative.LoadedModel m2 = cache.getOrLoad("pack2", stubOpener(seq));
        // Touch pack1 so pack2 becomes LRU
        assertSame(m1, cache.getOrLoad("pack1", stubOpener(seq)));

        TinyAsrNative.LoadedModel m3 = cache.getOrLoad("pack3", stubOpener(seq));
        assertNotNull(m3);
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("pack1"));
        assertFalse(cache.containsKey("pack2"));
        assertTrue(cache.containsKey("pack3"));
        assertEquals(Collections.singletonList(m2.handle), closed);
        assertTrue(m2.closed);
        assertFalse(m1.closed);
    }

    @Test
    public void evictionSkipsPinnedModelAndEvictsIdleOneInstead() {
        List<Long> closed = new ArrayList<>();
        AtomicLong seq = new AtomicLong(200);
        TinyAsrNative.ModelCache cache = new TinyAsrNative.ModelCache(2, closed::add);

        TinyAsrNative.LoadedModel m1 = cache.getOrLoad("pack1", stubOpener(seq));
        TinyAsrNative.LoadedModel m2 = cache.getOrLoad("pack2", stubOpener(seq));
        // Pin m1 (even though m1 is eldest!)
        cache.retainSession(m1);

        cache.getOrLoad("pack3", stubOpener(seq));
        // m2 was idle so it should be evicted instead of pinned m1
        assertTrue(cache.containsKey("pack1"));
        assertFalse(cache.containsKey("pack2"));
        assertTrue(cache.containsKey("pack3"));
        assertEquals(Collections.singletonList(m2.handle), closed);
        assertFalse(m1.closed);
    }

    @Test
    public void defersNativeCloseUntilActiveSessionReleases() {
        List<Long> closed = new ArrayList<>();
        AtomicLong seq = new AtomicLong(300);
        TinyAsrNative.ModelCache cache = new TinyAsrNative.ModelCache(2, closed::add);

        TinyAsrNative.LoadedModel m1 = cache.getOrLoad("pack1", stubOpener(seq));
        TinyAsrNative.LoadedModel m2 = cache.getOrLoad("pack2", stubOpener(seq));
        cache.retainSession(m1);
        cache.retainSession(m2);

        // Both slots pinned; loading pack3 removes eldest (m1) from map but defers nativeClose
        cache.getOrLoad("pack3", stubOpener(seq));
        assertFalse(cache.containsKey("pack1"));
        assertTrue(m1.pendingClose);
        assertFalse(m1.closed);
        assertTrue(closed.isEmpty());

        // Releasing m1 triggers deferred nativeClose exactly once
        cache.releaseSession(m1);
        assertTrue(m1.closed);
        assertEquals(Collections.singletonList(m1.handle), closed);

        // Double release is a safe no-op
        cache.releaseSession(m1);
        assertEquals(1, closed.size());
    }

    @Test
    public void unloadAllClosesIdleImmediatelyAndDefersPinnedModels() {
        List<Long> closed = new ArrayList<>();
        AtomicLong seq = new AtomicLong(400);
        TinyAsrNative.ModelCache cache = new TinyAsrNative.ModelCache(2, closed::add);

        TinyAsrNative.LoadedModel m1 = cache.getOrLoad("pack1", stubOpener(seq));
        TinyAsrNative.LoadedModel m2 = cache.getOrLoad("pack2", stubOpener(seq));
        cache.retainSession(m1);

        cache.unloadAll();
        assertEquals(0, cache.size());
        assertEquals(Collections.singletonList(m2.handle), closed);
        assertTrue(m2.closed);
        assertFalse(m1.closed);
        assertTrue(m1.pendingClose);

        cache.releaseSession(m1);
        assertTrue(m1.closed);
        assertEquals(Arrays.asList(m2.handle, m1.handle), closed);
    }
}
