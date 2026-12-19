package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UnlockMemoTest {
    @Test
    public void aPlaylistDecidedAheadIsGivenOnceToItsOwnStream() {
        UnlockMemo.Ahead ahead = new UnlockMemo.Ahead(30_000);
        ahead.put("a", java.util.Collections.singletonList("1440p60"), "master", 1_000);
        assertTrue(ahead.has("a", 1_000));
        assertNull("another stream's", ahead.take("b", 1_000));
        UnlockMemo.Ahead.Kept kept = ahead.take("a", 2_000);
        assertEquals("master", kept.master);
        assertEquals(java.util.Collections.singletonList("1440p60"), kept.extra);
        assertNull("given once", ahead.take("a", 2_000));
    }

    @Test
    public void aPlaylistDecidedAheadIsDroppedWhenTooOldOrCleared() {
        UnlockMemo.Ahead ahead = new UnlockMemo.Ahead(30_000);
        ahead.put("a", java.util.Collections.emptyList(), "master", 0);
        assertNull(ahead.take("a", 30_000));
        ahead.put("a", java.util.Collections.emptyList(), "master", 0);
        ahead.put("b", java.util.Collections.emptyList(), "other", 0);
        assertNull("the later stream's replaces it", ahead.take("a", 1));
        ahead.clear();
        assertNull(ahead.take("b", 1));
    }

    @Test
    public void nothingToUnlockIsHeldFiveMinutesAFailureOne() {
        UnlockMemo memo = new UnlockMemo();
        memo.direct("a", false, 0);
        memo.direct("b", true, 0);
        assertEquals(Boolean.FALSE, memo.get("a", UnlockMemo.NOTHING_MS - 1));
        assertNull("asked again", memo.get("a", UnlockMemo.NOTHING_MS));
        assertEquals(Boolean.FALSE, memo.get("b", UnlockMemo.FAILED_MS - 1));
        assertNull(memo.get("b", UnlockMemo.FAILED_MS));
    }

    @Test
    public void anUnlockedStreamStaysUnlockedUntilItsTunnelCloses() {
        UnlockMemo memo = new UnlockMemo();
        memo.unlocked("a");
        memo.direct("b", false, 0);
        assertEquals(Boolean.TRUE, memo.get("a", Long.MAX_VALUE - 1));
        memo.forgetUnlocked();
        assertNull(memo.get("a", 0));
        assertEquals(Boolean.FALSE, memo.get("b", 0));
    }

    @Test
    public void anotherStreamOpenedForgetsTheOthers() {
        UnlockMemo memo = new UnlockMemo();
        memo.unlocked("a");
        memo.direct("b", false, 0);
        memo.keepOnly("b");
        assertNull(memo.get("a", 0));
        assertEquals(Boolean.FALSE, memo.get("b", 0));
        memo.directFor("c", 1_000, 0);
        assertEquals(Boolean.FALSE, memo.get("c", 999));
        assertNull(memo.get("c", 1_000));
        memo.clear();
        assertTrue(memo.isEmpty());
    }

    @Test
    public void theStreamGivenTheVpnsPlaylistIsKnownUntilItGetsTwitchsOwn() {
        String served = UnlockMemo.servedAfter(null, "boxyfresh", true);
        assertEquals("boxyfresh", served);
        assertEquals("another stream given Twitch's own leaves it", "boxyfresh", UnlockMemo.servedAfter(served, "lol_nemesis", false));
        assertNull("its own stream given Twitch's own", UnlockMemo.servedAfter(served, "boxyfresh", false));
        assertEquals("lol_nemesis", UnlockMemo.servedAfter(served, "lol_nemesis", true));
    }
}
