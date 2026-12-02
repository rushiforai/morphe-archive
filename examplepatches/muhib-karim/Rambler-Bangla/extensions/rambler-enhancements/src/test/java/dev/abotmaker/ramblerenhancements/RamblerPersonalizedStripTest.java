package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public final class RamblerPersonalizedStripTest {

    @Test
    public void typingSingleDigitImmediatelySuggestsLearnedFullEmailAndDigitId() {
        List<RamblerAtMentionStore.Entry> learned = Arrays.asList(
                new RamblerAtMentionStore.Entry("11alex@example.com", 4, 2000L),
                new RamblerAtMentionStore.Entry("11alex", 2, 1500L),
                new RamblerAtMentionStore.Entry("@username", 5, 3000L),
                new RamblerAtMentionStore.Entry("@example.com", 5, 3000L));

        RamblerAtMentionStore.ActivePrefix p1 = RamblerAtMentionStore.extractActivePrefix("1");
        assertNotNull(p1);
        assertEquals(RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, p1.kind);
        assertEquals(1, p1.deleteCount);
        List<String> s1 = RamblerAtMentionStore.suggest(learned, p1, 5);
        assertEquals(Arrays.asList("11alex@example.com", "11alex"), s1);

        RamblerAtMentionStore.ActivePrefix p11a =
                RamblerAtMentionStore.extractActivePrefix("email: 11a");
        assertNotNull(p11a);
        assertEquals(3, p11a.deleteCount);
        assertEquals(
                Arrays.asList("11alex@example.com", "11alex"),
                RamblerAtMentionStore.suggest(learned, p11a, 5));

        // Unmatched digit must yield empty so Gboard's native strip stays untouched.
        RamblerAtMentionStore.ActivePrefix p9 = RamblerAtMentionStore.extractActivePrefix("9");
        assertNotNull(p9);
        assertTrue(RamblerAtMentionStore.suggest(learned, p9, 5).isEmpty());
    }

    @Test
    public void completedTokensLearnFullEmailDomainAndDigitIdWhileBlockingBareNumbersAndUnits() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens(
                "Contact 11alex@example.com or @username id 24x7support at 5pm 10mb 2nd 2026 482910 ");
        assertTrue(learned.contains("11alex@example.com"));
        assertTrue(learned.contains("@example.com"));
        assertTrue(learned.contains("@username"));
        assertTrue(learned.contains("24x7support"));
        assertFalse(learned.contains("5pm"));
        assertFalse(learned.contains("10mb"));
        assertFalse(learned.contains("2nd"));
        assertFalse(learned.contains("2026"));
        assertFalse(learned.contains("482910"));
    }

    @Test
    public void letterEmailLocalPrefixTriggersOnlyWithDotOrUnderscorePreservingNormalProse() {
        List<RamblerAtMentionStore.Entry> learned = Arrays.asList(
                new RamblerAtMentionStore.Entry("user.name@example.com", 3, 2000L));
        // Normal word "username" must NOT hijack Gboard's native word suggestions.
        assertNull(RamblerAtMentionStore.extractActivePrefix("hello username"));
        // Dotted email local prefix triggers full email suggestion cleanly.
        RamblerAtMentionStore.ActivePrefix dotted =
                RamblerAtMentionStore.extractActivePrefix("send to user.n");
        assertNotNull(dotted);
        assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_LOCAL_PREFIX, dotted.kind);
        assertEquals(
                Arrays.asList("user.name@example.com"),
                RamblerAtMentionStore.suggest(learned, dotted, 5));
    }

    @Test
    public void swiftKeyShortcutsMatchExactAndPrefixAndRoundTripSerialization() {
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = Arrays.asList(
                new RamblerSwiftKeyShortcutsStore.Shortcut("!email", "11alex@example.com"),
                new RamblerSwiftKeyShortcutsStore.Shortcut("@@", "user@example.com"),
                new RamblerSwiftKeyShortcutsStore.Shortcut("addr", "Dhaka, Bangladesh"));

        RamblerSwiftKeyShortcutsStore.ActiveMatch exact =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "my !email", 5);
        assertNotNull(exact);
        assertEquals(6, exact.deleteCount);
        assertEquals("11alex@example.com", exact.matches.get(0).expansion);

        RamblerSwiftKeyShortcutsStore.ActiveMatch prefix =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "send !em", 5);
        assertNotNull(prefix);
        assertEquals(3, prefix.deleteCount);
        assertEquals("11alex@example.com", prefix.matches.get(0).expansion);

        String serialized = RamblerSwiftKeyShortcutsStore.serialize(shortcuts);
        List<RamblerSwiftKeyShortcutsStore.Shortcut> restored =
                RamblerSwiftKeyShortcutsStore.deserialize(serialized);
        assertEquals(3, restored.size());
        assertEquals("11alex@example.com", restored.get(0).expansion);
    }
}
