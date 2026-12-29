package me.toidicakhia.extension.locket.reactions;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ScopedReactionNativeBridgeTest {
    public static class CapturedMoment {
        public String a;
        public String b;
        public long e;
        public String h;
        public boolean i;

        CapturedMoment(String uid, String author, String name, boolean own) {
            a = uid; b = author; h = name; i = own; e = 1L;
        }
    }

    public static class MissingOwnFlag {
        public String a = "uid";
        public String b = "author";
        public long e = 1L;
    }

    @AfterEach public void clear() {
        ScopedReactionBridge.setStoreForTest(null);
        ScopedReactionBridge.clearMoment();
    }

    @Test public void malformedOrChangedCaptureNeverReusesAnotherMoment() {
        ScopedReactionNativeBridge.onActiveMomentComposed(new CapturedMoment("uid", "author", "Alice", false));
        assertEquals("uid", ScopedReactionBridge.getCurrentMoment().uid);
        ScopedReactionNativeBridge.onActiveMomentComposed(new CapturedMoment("uid", " ", "missing", false));
        assertNull(ScopedReactionBridge.getCurrentMoment());
        ScopedReactionNativeBridge.onActiveMomentComposed(new MissingOwnFlag());
        assertNull(ScopedReactionBridge.getCurrentMoment());
        ScopedReactionNativeBridge.onActiveMomentComposed(new HashMap<String, String>());
        assertNull(ScopedReactionBridge.getCurrentMoment());
    }

    @Test public void exactExplicitTargetOnlyAndNoConsumption() {
        ScopedReactionTarget target = new ScopedReactionTarget("uid", "author", "Alice", false);
        ScopedReactionBridge.observeMoment(target.uid, target.authorUid, target.senderName, false);
        ScopedReactionStore store = new ScopedReactionStore(new ScopedReactionStore.Storage() {
            private String value;
            @Override public String read(String key, String fallback) { return value == null ? fallback : value; }
            @Override public void write(String key, String next) { value = next; }
        });
        ScopedReactionBridge.setStoreForTest(store);
        store.update(old -> old.edit().setEnabled(true)
                .setGlobalReaction("❤️").setFriendReaction("author", "🔥")
                .setMomentReaction(target, "😂").build());
        assertEquals("😂", ScopedReactionNativeBridge.selectForExplicitReaction("uid", "author", false, "👍"));
        assertEquals("😂", ScopedReactionNativeBridge.selectForExplicitReaction("uid", "author", false, "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitReaction("uid2", "author", false, "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitReaction("uid", "author2", false, "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitReaction("uid", "author", true, "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitReaction(null, "author", false, "👍"));
        assertEquals("😂", ScopedReactionNativeBridge.selectForExplicitMoment("uid", "👍"));
        assertEquals("😂", ScopedReactionNativeBridge.selectForExplicitMoment("uid", "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitMoment("uid2", "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitMoment("author", "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitMoment(null, "👍"));
    }

    @Test public void exactOwnCaptureCannotOverride() {
        ScopedReactionNativeBridge.onActiveMomentComposed(new CapturedMoment("mine", "me", "Me", true));
        ScopedReactionSelection unsafe = new ScopedReactionSelection(true, "🔥",
                Collections.singletonMap("me", "🔥"), Collections.singletonMap("4:mine:me", "🔥"));
        ScopedReactionBridge.setStoreForTest(new ScopedReactionStore(new ScopedReactionStore.Storage() {
            @Override public String read(String key, String fallback) { return unsafe.toJson(); }
            @Override public void write(String key, String value) {}
        }));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitReaction("mine", "me", true, "👍"));
        assertEquals("👍", ScopedReactionNativeBridge.selectForExplicitAuthor("me", "👍"));
    }
}
