package app.template.extension.zalo.lock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

public class LockStoreTest {
    @Test
    public void encodesAndDecodesBothModes() {
        String share = LockStore.encode("123", LockStore.SHARE_ONLY);
        String always = LockStore.encode("group_77", LockStore.ALWAYS);
        assertEquals("1:123", share);
        assertEquals("2:group_77", always);
        assertEquals("123", LockStore.idOf(share));
        assertEquals(LockStore.SHARE_ONLY, LockStore.modeOf(share));
        assertEquals("group_77", LockStore.idOf(always));
        assertEquals(LockStore.ALWAYS, LockStore.modeOf(always));
    }

    @Test
    public void offAndBlankHaveNoEntry() {
        assertNull(LockStore.encode("1", LockStore.OFF));
        assertNull(LockStore.encode("1", 7));
        assertNull(LockStore.encode("", LockStore.ALWAYS));
        assertNull(LockStore.encode(null, LockStore.ALWAYS));
    }

    @Test
    public void malformedEntriesAreIgnored() {
        Map<String, Integer> parsed = LockStore.parse(Arrays.asList("garbage", "3:1", "2:", ":x", "9:y", null, "", "2:ok"));
        assertEquals(1, parsed.size());
        assertEquals(Integer.valueOf(LockStore.ALWAYS), parsed.get("ok"));
        assertEquals(LockStore.OFF, LockStore.modeOf("3:1"));
        assertNull(LockStore.idOf("21:a"));
    }

    @Test
    public void lastEntryOfAnIdWins() {
        assertEquals(LockStore.ALWAYS, LockStore.mode(Arrays.asList("1:a", "2:a"), "a"));
    }

    @Test
    public void withSetsChangesAndRemoves() {
        Set<String> one = LockStore.with(null, "a", LockStore.SHARE_ONLY);
        assertEquals(LockStore.SHARE_ONLY, LockStore.mode(one, "a"));
        Set<String> two = LockStore.with(one, "b", LockStore.ALWAYS);
        Set<String> changed = LockStore.with(two, "a", LockStore.ALWAYS);
        assertEquals(Arrays.asList("2:a", "2:b"), Arrays.asList(changed.toArray()));
        Set<String> removed = LockStore.with(changed, "a", LockStore.OFF);
        assertEquals(LockStore.OFF, LockStore.mode(removed, "a"));
        assertEquals(LockStore.ALWAYS, LockStore.mode(removed, "b"));
        assertTrue(LockStore.with(removed, "b", LockStore.OFF).isEmpty());
        assertEquals(removed, LockStore.with(removed, "", LockStore.ALWAYS));
    }

    @Test
    public void unknownChatIsOff() {
        assertEquals(LockStore.OFF, LockStore.mode(Collections.singleton("1:a"), "b"));
        assertEquals(LockStore.OFF, LockStore.mode(null, "b"));
        assertEquals(LockStore.OFF, LockStore.mode(Collections.singleton("1:a"), null));
        assertFalse(LockStore.parse(null).containsKey("a"));
    }
}
