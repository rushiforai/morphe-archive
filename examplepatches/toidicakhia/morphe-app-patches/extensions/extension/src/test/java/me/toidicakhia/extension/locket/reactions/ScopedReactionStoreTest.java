package me.toidicakhia.extension.locket.reactions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class ScopedReactionStoreTest {
    private static final class Memory implements ScopedReactionStore.Storage {
        final Map<String, String> data = new HashMap<>();
        int reads; int writes;
        @Override public String read(String key, String fallback) {
            reads++; return data.containsKey(key) ? data.get(key) : fallback;
        }
        @Override public void write(String key, String value) { writes++; data.put(key, value); }
    }
    private ScopedReactionTarget friend(String uid) {
        return new ScopedReactionTarget(uid, "friend-author", "Friend", false);
    }

    @AfterEach public void clearGlobals() {
        ScopedReactionBridge.setStoreForTest(null);
        ScopedReactionBridge.clearMoment();
    }

    @Test public void updatesAreLiveImmutableAndReloadTheLatestSavedRules() {
        Memory memory = new Memory();
        ScopedReactionStore store = new ScopedReactionStore(memory);
        ScopedReactionSelection initial = store.get();
        store.update(old -> old.edit().setEnabled(true).setGlobalReaction("❤️").build());
        store.update(old -> old.edit().setFriendReaction("friend-author", "🔥").build());
        store.update(old -> old.edit().setMomentReaction(friend("m1"), "😂").build());
        ScopedReactionSelection savedWithFriend = store.get();
        assertFalse(initial.isEnabled());
        assertEquals("🔥", ScopedReactionDecision.of(savedWithFriend, friend("m2"), "👍").reaction);
        ScopedReactionBridge.setStoreForTest(store);
        assertEquals("😂", ScopedReactionBridge.reactViaService(friend("m1"), "👍"));
        ScopedReactionStore second = new ScopedReactionStore(memory);
        ScopedReactionBridge.setStoreForTest(second);
        assertEquals("🔥", ScopedReactionBridge.reactViaService(friend("m2"), "👍"));
        second.reset();
        assertEquals(new ScopedReactionSelection(), second.get());
        assertEquals("👍", ScopedReactionBridge.reactViaService(friend("m1"), "👍"));
        assertTrue(memory.writes >= 4);
    }

    @Test public void repeatedExplicitActionsUseLiveSameRulesWithoutConsumption() {
        Memory memory = new Memory();
        ScopedReactionStore store = new ScopedReactionStore(memory);
        ScopedReactionBridge.setStoreForTest(store);
        ScopedReactionTarget friend = friend("stable-moment");
        store.update(old -> old.edit().setEnabled(true).setMomentReaction(friend, "🔥").build());
        for (int i = 0; i < 100; i++) {
            assertEquals("🔥", ScopedReactionBridge.reactViaService(friend, "👍"));
            assertEquals("", ScopedReactionBridge.reactViaService(null, ""));
        }
        assertEquals(1, memory.writes);
        store.update(old -> old.edit().setMomentReaction(friend, "😂").build());
        assertEquals("😂", ScopedReactionBridge.reactViaService(friend, "👍"));
        // Selection never has a 'sent' or 'consumption' concept or changes after the first call.
        assertEquals("👍", ScopedReactionBridge.reactViaService(
                new ScopedReactionTarget("uid", "author", "Name", true), "👍"));
    }

    @Test public void stockAndCurrentMomentAreSafeWithoutExactAuthorAgreement() {
        Memory memory = new Memory();
        ScopedReactionStore store = new ScopedReactionStore(memory);
        ScopedReactionBridge.setStoreForTest(store);
        ScopedReactionTarget alice = new ScopedReactionTarget("m", "author-a", "Alice", false);
        store.update(old -> old.edit().setEnabled(true).setGlobalReaction("🔥").build());
        ScopedReactionBridge.observeMoment(alice.uid, alice.authorUid, alice.senderName, false);
        assertEquals("🔥", ScopedReactionBridge.decideForCurrentAuthor("author-a", "👍").reaction);
        assertEquals("👍", ScopedReactionBridge.decideForCurrentAuthor("wrong-author", "👍").reaction);
        ScopedReactionBridge.observeMoment(null, null, "", false);
        assertEquals("👍", ScopedReactionBridge.decideForCurrentMoment("👍").reaction);
        ScopedReactionBridge.observeMoment("m", " ", "missing", false);
        assertNull(ScopedReactionBridge.getCurrentMoment());
    }

    @Test public void failedWriteDoesNotPublishUnsavedSelection() {
        ScopedReactionStore.Storage failed = new ScopedReactionStore.Storage() {
            @Override public String read(String key, String fallback) { return fallback; }
            @Override public void write(String key, String value) { throw new RuntimeException("disk full"); }
        };
        ScopedReactionStore store = new ScopedReactionStore(failed);
        try { store.update(old -> old.edit().setEnabled(true).build()); fail("write succeeded"); }
        catch (RuntimeException expected) { assertEquals("disk full", expected.getMessage()); }
        assertFalse(store.get().isEnabled());
    }
}
