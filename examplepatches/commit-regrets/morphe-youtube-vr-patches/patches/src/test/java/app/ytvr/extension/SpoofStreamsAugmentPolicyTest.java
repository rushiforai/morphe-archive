package app.ytvr.extension;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Exercises the real augment entry point's cache decision without network: the cache starts with a
 * fresh entry and the spoof is in its retry cooldown, so a demanded refetch drops the entry and
 * returns to native while a same-period prepare reuses it. This is the regression guard for the
 * 3-second debounce that suppressed ad/post-ad refetches on a fresh entry (it was outside
 * {@link SpoofStreams#refetchNeeded}, so the table alone could not see it).
 */
public final class SpoofStreamsAugmentPolicyTest {

    private static final class FakeVideoDetails {
        private Object c;
    }

    private static final class FakePlayerResponse {
        private Object g;
        private Object h;
        private List<Object> m = new ArrayList<>();
        private List<Object> n = new ArrayList<>();
    }

    private static FakePlayerResponse response(String videoId, boolean ad) {
        FakeVideoDetails details = new FakeVideoDetails();
        details.c = videoId;
        FakePlayerResponse response = new FakePlayerResponse();
        response.g = details;
        if (ad) {
            response.m.add("ad-marker");
        }
        return response;
    }

    @BeforeEach
    void resetBefore() {
        resetStaticState();
    }

    @AfterEach
    void resetAfter() {
        resetStaticState();
    }

    private static void resetStaticState() {
        cache().clear();
        SpoofStreams.forceFallback(false);
        setStaticBoolean("lastResponseWasAd", false);
        setStaticBoolean("injected", false);
        setStaticBoolean("reported", false);
        setStaticLong("nextAttemptAt", 0L);
    }

    @Test
    public void anAdResponseWithAFreshEntryDropsTheCacheInsteadOfReusingIt() {
        Object data = new Object();
        cache().put("video", new SpoofStreams.CacheEntry(data, System.currentTimeMillis()));
        setStaticLong("nextAttemptAt", System.currentTimeMillis() + 60_000L);
        FakePlayerResponse response = response("video", true);

        SpoofStreams.augmentPlayerResponse(response);

        assertTrue(cache().isEmpty(), "the ad period must drop the fresh cached set");
        assertNull(response.h, "the ad response must not receive the use-once content set");
    }

    @Test
    public void theContentPrepareAfterAnAdPeriodDropsTheCache() {
        Object data = new Object();
        cache().put("video", new SpoofStreams.CacheEntry(data, System.currentTimeMillis()));
        setStaticBoolean("lastResponseWasAd", true);
        setStaticLong("nextAttemptAt", System.currentTimeMillis() + 60_000L);
        FakePlayerResponse response = response("video", false);

        SpoofStreams.augmentPlayerResponse(response);

        assertTrue(cache().isEmpty(), "the content period after an ad must drop the cached set");
        assertNull(response.h, "the post-ad content response must not reuse the ad period's set");
    }

    @Test
    public void aSamePeriodPrepareReusesTheCachedEntry() {
        Object data = new Object();
        cache().put("video", new SpoofStreams.CacheEntry(data, System.currentTimeMillis()));
        FakePlayerResponse response = response("video", false);

        SpoofStreams.augmentPlayerResponse(response);

        assertSame(data, response.h, "a same-period prepare must apply the cached streaming data");
        assertTrue(cache().containsKey("video"), "the cache entry must stay for the next prepare");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, SpoofStreams.CacheEntry> cache() {
        try {
            Field field = SpoofStreams.class.getDeclaredField("CACHE");
            field.setAccessible(true);
            return (Map<String, SpoofStreams.CacheEntry>) field.get(null);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("SpoofStreams.CACHE is no longer a static map", exception);
        }
    }

    private static void setStaticBoolean(String name, boolean value) {
        try {
            Field field = SpoofStreams.class.getDeclaredField(name);
            field.setAccessible(true);
            field.setBoolean(null, value);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("SpoofStreams." + name + " is gone", exception);
        }
    }

    private static void setStaticLong(String name, long value) {
        try {
            Field field = SpoofStreams.class.getDeclaredField(name);
            field.setAccessible(true);
            field.setLong(null, value);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("SpoofStreams." + name + " is gone", exception);
        }
    }
}
