package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UnlockMemoTest {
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
}
