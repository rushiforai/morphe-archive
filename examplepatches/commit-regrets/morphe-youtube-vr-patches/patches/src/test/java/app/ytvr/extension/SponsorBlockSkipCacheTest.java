package app.ytvr.extension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The SponsorBlock skip path is the one seek that does not pass through the player wrapper, so
 * the Extension patch's wrapper-seek hook never sees it. The host bridge calls the backend seek
 * directly; without clearing SpoofStreams' URL cache first, a skip re-assigns an already-read
 * URL set and reproduces the 403 storm (the original 2026-11-22 report was "the viewer tapped
 * Skip"). This test seeds the real cache, invokes the real host bridge, and asserts the cache
 * was empty at the moment the bridge ran.
 */
public final class SponsorBlockSkipCacheTest {

    private static final class FakePlayer {
        private int seekCount;
        private long lastSeekMs = -1L;
        private boolean cacheEmptyAtSeek;

        public long YtvrSbGetPositionMs() {
            return 0L;
        }

        public long YtvrSbGetDurationMs() {
            return 1_000L;
        }

        public void YtvrSbSeekTo(long positionMs) {
            cacheEmptyAtSeek = cache().isEmpty();
            lastSeekMs = positionMs;
            seekCount++;
        }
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
        clearHostField("player");
        clearHostField("positionMethod");
        clearHostField("durationMethod");
        clearHostField("seekMethod");
        setHostBoolean("bridgesReportedMissing", false);
    }

    @Test
    public void sponsorBlockSkipClearsTheCachedUrlsBeforeInvokingTheBridge() {
        cache().put("test-video", new SpoofStreams.CacheEntry(new Object(), 1L));
        FakePlayer player = new FakePlayer();
        YtvrSponsorBlockHost.INSTANCE.attach(player);

        boolean accepted = YtvrSponsorBlockHost.INSTANCE.seekTo(1234L);

        assertTrue(accepted, "the host must report that it invoked the skip bridge");
        assertEquals(1, player.seekCount, "the skip bridge must be invoked exactly once");
        assertEquals(1234L, player.lastSeekMs, "the bridge must receive the requested position");
        assertTrue(
                player.cacheEmptyAtSeek,
                "the URL cache must be cleared BEFORE the bridge seeks; otherwise the skip reuses"
                        + " a used URL set and runs the 403 storm");
        assertTrue(cache().isEmpty(), "the cache must stay empty after the skip");
    }

    @Test
    public void skippingWithNoCachedEntryStillInvokesTheBridge() {
        FakePlayer player = new FakePlayer();
        YtvrSponsorBlockHost.INSTANCE.attach(player);

        assertTrue(YtvrSponsorBlockHost.INSTANCE.seekTo(42L));
        assertEquals(1, player.seekCount);
        assertTrue(player.cacheEmptyAtSeek);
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

    private static void clearHostField(String name) {
        try {
            Field field = YtvrSponsorBlockHost.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, null);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("YtvrSponsorBlockHost." + name + " is gone", exception);
        }
    }

    private static void setHostBoolean(String name, boolean value) {
        try {
            Field field = YtvrSponsorBlockHost.class.getDeclaredField(name);
            field.setAccessible(true);
            field.setBoolean(null, value);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("YtvrSponsorBlockHost." + name + " is gone", exception);
        }
    }
}
