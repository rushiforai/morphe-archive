package me.toidicakhia.extension.locket.reactions;

import org.junit.jupiter.api.Test;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

public class ScopedReactionSelectionTest {
    private ScopedReactionTarget alice(String uid) {
        return new ScopedReactionTarget(uid, "author-alice", "Alice", false);
    }
    private ScopedReactionSelection.Editor enabled() {
        return new ScopedReactionSelection().edit().setEnabled(true);
    }

    @Test public void momentThenFriendThenGlobalThenStock() {
        ScopedReactionTarget moment = alice("m1");
        ScopedReactionSelection rules = enabled().setGlobalReaction("❤️")
                .setFriendReaction("author-alice", "🔥").setMomentReaction(moment, "😂").build();
        assertEquals("😂", ScopedReactionDecision.of(rules, moment, "👍").reaction);
        assertEquals("🔥", ScopedReactionDecision.of(rules, alice("m2"), "👍").reaction);
        ScopedReactionSelection noMoment = rules.edit().clearMomentReaction(moment).build();
        assertEquals("🔥", ScopedReactionDecision.of(noMoment, moment, "👍").reaction);
        ScopedReactionSelection global = noMoment.edit().clearFriendReaction("author-alice").build();
        assertEquals("❤️", ScopedReactionDecision.of(global, moment, "👍").reaction);
        assertEquals("👍", ScopedReactionDecision.of(global.edit().clearGlobalReaction().build(), moment, "👍").reaction);
    }

    @Test public void momentRequiresBothIdsAndFriendsAreIndependent() {
        ScopedReactionTarget moment = alice("m1");
        ScopedReactionTarget other = new ScopedReactionTarget("m2", "author-bob", "Bob", false);
        ScopedReactionSelection rules = enabled().setFriendReaction("author-alice", "🔥")
                .setMomentReaction(moment, "😂").setMomentReaction(other, "🎉").build();
        assertEquals("🎉", ScopedReactionDecision.of(rules, other, "❤️").reaction);
        ScopedReactionTarget wrongAuthor = new ScopedReactionTarget("m1", "author-bob", "Alice", false);
        assertEquals("❤️", ScopedReactionDecision.of(rules, wrongAuthor, "👍").reaction);
        assertEquals("🔥", ScopedReactionDecision.of(rules, alice("m3"), "❤️").reaction);
        assertNull(rules.getFriendReaction("Alice"));
        assertEquals("❤️", ScopedReactionDecision.of(rules,
                new ScopedReactionTarget("m", "Alice", "Alice", false), "❤️").reaction);
    }

    @Test public void ownMomentNeverOverridesEvenForTamperedPreferences() {
        ScopedReactionTarget own = new ScopedReactionTarget("mine", "me", "Me", true);
        ScopedReactionSelection rules = new ScopedReactionSelection(true, "🔥",
                Collections.singletonMap("me", "😂"), Collections.singletonMap("4:mine:me", "🔥"));
        assertEquals(ScopedReactionDecision.Source.OWN_MOMENT,
                ScopedReactionDecision.of(rules, own, "👍").source);
        assertEquals("👍", ScopedReactionDecision.of(rules, own, "👍").reaction);
        try { enabled().setMomentReaction(own, "🔥"); fail("own moment rule accepted"); }
        catch (IllegalArgumentException expected) { assertTrue(expected.getMessage().contains("non-own")); }
    }

    @Test public void noBlankIdentityCanBeConfiguredOrResolved() {
        String[] blank = {null, "", "  \n"};
        for (String value : blank) {
            try { new ScopedReactionTarget(value, "author", "Alice", false); fail("blank uid"); }
            catch (IllegalArgumentException expected) {}
            try { new ScopedReactionTarget("moment", value, "Alice", false); fail("blank author"); }
            catch (IllegalArgumentException expected) {}
            try { enabled().setFriendReaction(value, "🔥"); fail("blank friend key"); }
            catch (IllegalArgumentException expected) { /* rejected as required */ }
        }
        try { enabled().setMomentReaction(null, "🔥"); fail("null moment"); }
        catch (IllegalArgumentException expected) { /* captured target required */ }
    }

    @Test public void malformedDataAndBlankEmojiCanNeverAlterReactions() {
        for (String invalid : new String[]{null, "", "{broken", "null", "[]"}) {
            assertEquals(new ScopedReactionSelection(), ScopedReactionSelection.fromJson(invalid));
        }
        ScopedReactionSelection parsed = ScopedReactionSelection.fromJson(
                "{\"enabled\":true,\"friends\":[[\"\",\"🔥\"],[\"author-alice\",\"\"]],\"moments\":[[\"m1\",\"😂\"]]}");
        assertEquals("👍", ScopedReactionDecision.of(parsed, alice("m1"), "👍").reaction);
        assertTrue(parsed.getFriendReactions().isEmpty());
        assertTrue(parsed.getMomentReactions().isEmpty());
    }

    @Test public void parsingRoundTripsUnicodeEscapesAndExactIds() {
        ScopedReactionTarget special = new ScopedReactionTarget(
                "m\\n \\\" 空", "a:b\n key", "名", false);
        ScopedReactionSelection rules = enabled().setGlobalReaction("❤️")
                .setFriendReaction(special.authorUid, "🔥").setMomentReaction(special, "😂").build();
        ScopedReactionSelection restored = ScopedReactionSelection.fromJson(rules.toJson());
        assertEquals(rules, restored);
        assertEquals("😂", ScopedReactionDecision.of(restored, special, "👍").reaction);
        assertEquals(ScopedReactionDecision.Source.MOMENT,
                ScopedReactionDecision.of(restored, special, "👍").source);
        assertNotEquals(rules, restored.edit().clearMomentReaction(special).build());
    }
}
