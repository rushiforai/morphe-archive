package app.template.extension.zalo.lock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LockMasksTest {
    private static Map<String, Integer> locks() {
        Map<String, Integer> locks = new LinkedHashMap<>();
        locks.put("100", LockStore.ALWAYS);
        locks.put("group_7", LockStore.SHARE_ONLY);
        locks.put("200", LockStore.ALWAYS);
        return locks;
    }

    @Test
    public void textsFollowTheLanguage() {
        assertEquals("Tin nhắn mới", LockMasks.notificationText(true));
        assertEquals("New message", LockMasks.notificationText(false));
        assertEquals("🔒 Đã khóa", LockMasks.previewText(true));
        assertEquals("🔒 Locked", LockMasks.previewText(false));
    }

    @Test
    public void onlyAlwaysHidesContent() {
        Map<String, Integer> locks = locks();
        assertTrue(LockMasks.hidesContent(locks, "100"));
        assertFalse(LockMasks.hidesContent(locks, "group_7"));
        assertFalse(LockMasks.hidesContent(locks, "999"));
        assertFalse(LockMasks.hidesContent(locks, null));
        assertFalse(LockMasks.hidesContent(null, "100"));
    }

    @Test
    public void hiddenIdsKeepOrderAndSkipShareOnly() {
        Set<String> ids = LockMasks.hiddenIds(locks());
        assertEquals(Arrays.asList("100", "200"), Arrays.asList(ids.toArray()));
        assertTrue(LockMasks.hiddenIds(null).isEmpty());
    }

    @Test
    public void shareTargetsNeedAuthInBothModesUnlessUnlocked() {
        LockMasks.UnlockCheck none = id -> false;
        List<String> pending = LockMasks.needingAuth(Arrays.asList("100", "55", "group_7", "100", null), locks(), none);
        assertEquals(Arrays.asList("100", "group_7"), pending);

        LockMasks.UnlockCheck only100 = "100"::equals;
        assertEquals(Collections.singletonList("group_7"),
            LockMasks.needingAuth(Arrays.asList("100", "group_7"), locks(), only100));
        assertTrue(LockMasks.needingAuth(Arrays.asList("100", "group_7"), locks(), id -> true).isEmpty());
        assertTrue(LockMasks.needingAuth(null, locks(), none).isEmpty());
    }

    @Test
    public void popupsAreBlockedOnlyForLockedAlwaysChats() {
        Map<String, Integer> locks = locks();
        assertTrue(LockMasks.blocksPopup(locks, "100", id -> false));
        assertFalse(LockMasks.blocksPopup(locks, "100", id -> true));
        assertFalse(LockMasks.blocksPopup(locks, "group_7", id -> false));
        assertFalse(LockMasks.blocksPopup(locks, "999", id -> false));
    }
}
