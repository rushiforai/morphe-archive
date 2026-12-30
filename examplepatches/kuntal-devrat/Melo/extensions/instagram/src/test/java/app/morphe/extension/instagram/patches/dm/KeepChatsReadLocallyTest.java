/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.dm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class KeepChatsReadLocallyTest {
    private SharedPreferences prefs;

    @Before
    public void setUp() {
        prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences(KeepChatsReadLocally.PREFS_FILE, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
    }

    @Test
    public void persistsAcrossStoreInstancesAndRespectsNewerMessages() {
        KeepChatsReadLocally.ReadHereStore first = new KeepChatsReadLocally.ReadHereStore(prefs);
        first.record("123", "thread-a", "3100000000000000200", 1000L);

        // Simulate app restart / inbox refresh with a fresh store reading the same SharedPreferences.
        KeepChatsReadLocally.ReadHereStore reloaded = new KeepChatsReadLocally.ReadHereStore(prefs);
        assertTrue(reloaded.isReadUpTo("123", "thread-a", "3100000000000000200"));
        assertTrue(reloaded.isReadUpTo("123", "thread-a", "3100000000000000100"));
        assertFalse(reloaded.isReadUpTo("123", "thread-a", "3100000000000000201"));
        // Isolated by account and thread ID.
        assertFalse(reloaded.isReadUpTo("1234", "thread-a", "3100000000000000200"));
        assertFalse(reloaded.isReadUpTo("123", "thread-b", "3100000000000000200"));
    }

    @Test
    public void staleOlderMessageDoesNotRegressWatermark() {
        KeepChatsReadLocally.ReadHereStore store = new KeepChatsReadLocally.ReadHereStore(prefs);
        store.record("123", "thread-a", "900", 1000L);
        store.record("123", "thread-a", "850", 2000L);

        assertTrue(store.isReadUpTo("123", "thread-a", "900"));
        assertTrue(store.isReadUpTo("123", "thread-a", "850"));
        assertFalse(store.isReadUpTo("123", "thread-a", "901"));
        // Numeric length check: 1000 > 900.
        assertFalse(store.isReadUpTo("123", "thread-a", "1000"));
    }

    @Test
    public void clientTokenIdsRequireExactMatch() {
        String tokenA = "a1234567890123456789012345678901234567"; // length 38
        String tokenB = "b1234567890123456789012345678901234567"; // length 38
        assertEquals(38, tokenA.length());
        assertTrue(KeepChatsReadLocally.isReadOrEarlier(tokenA, tokenA));
        assertFalse(KeepChatsReadLocally.isReadOrEarlier(tokenB, tokenA));
        assertFalse(KeepChatsReadLocally.isReadOrEarlier(tokenA, "100"));
    }

    @Test
    public void evictsOldestWhenOverMaxChats() {
        KeepChatsReadLocally.ReadHereStore store = new KeepChatsReadLocally.ReadHereStore(prefs);
        for (int i = 0; i <= KeepChatsReadLocally.MAX_CHATS; i++) {
            store.record("123", "thread-" + i, "100", i + 1L);
        }
        assertEquals(KeepChatsReadLocally.MAX_CHATS, store.size());
        assertFalse(store.isReadUpTo("123", "thread-0", "100"));
        assertTrue(store.isReadUpTo("123", "thread-1", "100"));
        assertTrue(store.isReadUpTo("123", "thread-" + KeepChatsReadLocally.MAX_CHATS, "100"));
    }

    @Test
    public void restoreUndoesFailedWriteWithoutClobberingNewerWatermark() {
        KeepChatsReadLocally.ReadHereStore store = new KeepChatsReadLocally.ReadHereStore(prefs);

        // First write on a thread: rollback removes it from memory and prefs.
        KeepChatsReadLocally.ReadHereStore.RollbackToken first =
                store.record("123", "thread-a", "100", 1000L);
        store.restore(first);
        assertFalse(store.isReadUpTo("123", "thread-a", "100"));
        assertFalse(new KeepChatsReadLocally.ReadHereStore(prefs).isReadUpTo("123", "thread-a", "100"));

        // Advancing an existing watermark: rollback restores the prior entry.
        store.record("123", "thread-a", "200", 2000L);
        assertNull(store.record("123", "thread-a", "150", 2500L)); // stale no-op
        KeepChatsReadLocally.ReadHereStore.RollbackToken advance =
                store.record("123", "thread-a", "300", 3000L);
        store.restore(advance);
        KeepChatsReadLocally.ReadHereStore reloaded = new KeepChatsReadLocally.ReadHereStore(prefs);
        assertTrue(reloaded.isReadUpTo("123", "thread-a", "200"));
        assertFalse(reloaded.isReadUpTo("123", "thread-a", "300"));
        assertEquals("2000/200", prefs.getString(KeepChatsReadLocally.ReadHereStore.key("123", "thread-a"), null));

        // If a newer watermark replaced the attempted write, rollback must not clobber it.
        KeepChatsReadLocally.ReadHereStore.RollbackToken staleAttempt =
                store.record("123", "thread-a", "400", 4000L);
        store.record("123", "thread-a", "500", 5000L);
        store.restore(staleAttempt);
        assertTrue(store.isReadUpTo("123", "thread-a", "500"));
    }

    @Test
    public void localCursorAdvancesForwardOnly() {
        KeepChatsReadLocally.ReadHereStore store = new KeepChatsReadLocally.ReadHereStore(prefs);
        store.record("123", "thread-a", "200", 1000L);

        final String[] moved = {null};
        final String[] serverAt = {"100"};
        final List<String> items = Arrays.asList("100", "150", "200", "250");
        KeepChatsReadLocally.CursorBridge bridge = new KeepChatsReadLocally.CursorBridge() {
            @Override public String accountId(Object reader) { return "123"; }
            @Override public String threadId(Object key) { return "thread-a"; }
            @Override public Object cursorOf(Object reader) { return new Object(); }
            @Override public List<?> cursorItems(Object reader, Object key) { return items; }
            @Override public String cursorItemId(Object cursor) { return serverAt[0]; }
            @Override public String messageItemId(Object message) { return (String) message; }
            @Override public void moveCursorTo(Object cursor, String itemId) { moved[0] = itemId; }
        };

        // Server cursor (100) < viewed (200) < newest (250): moves cursor to 200, not 250.
        KeepChatsReadLocally.localCursor(new Object(), new Object(), store, bridge);
        assertEquals("200", moved[0]);

        // Server cursor already at or past viewed: never moves backward.
        moved[0] = null;
        serverAt[0] = "200";
        KeepChatsReadLocally.localCursor(new Object(), new Object(), store, bridge);
        assertNull(moved[0]);

        moved[0] = null;
        serverAt[0] = "250";
        KeepChatsReadLocally.localCursor(new Object(), new Object(), store, bridge);
        assertNull(moved[0]);

        // Server cursor newer than loaded window (300 > 200): still never moves backward.
        moved[0] = null;
        serverAt[0] = "300";
        KeepChatsReadLocally.localCursor(new Object(), new Object(), store, bridge);
        assertNull(moved[0]);

        // Server cursor older than loaded window (50 < 200): advances to 200.
        moved[0] = null;
        serverAt[0] = "50";
        KeepChatsReadLocally.localCursor(new Object(), new Object(), store, bridge);
        assertEquals("200", moved[0]);
    }
}
