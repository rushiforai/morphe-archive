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

    @Test
    public void pendingTokenExtractionAndCommitLearnFullEmailsWithoutTrailingPunctuation() {
        assertEquals("alice@example.com",
                RamblerAtMentionStore.extractPendingToken("alice@example.com"));
        assertEquals("alice@example.com",
                RamblerAtMentionStore.extractPendingToken("alice@example.com."));
        assertEquals("alice@company.org",
                RamblerAtMentionStore.extractPendingToken("my email alice@company.org"));
        assertEquals("@alice", RamblerAtMentionStore.extractPendingToken("@alice"));
        assertEquals("@alice", RamblerAtMentionStore.extractPendingToken("@alice."));
        assertNull(RamblerAtMentionStore.extractPendingToken("alice@g"));
        assertNull(RamblerAtMentionStore.extractPendingToken("@a"));
        assertEquals("42alex", RamblerAtMentionStore.extractPendingToken("id 42alex"));
        assertNull(RamblerAtMentionStore.extractPendingToken("hello world."));

        RamblerAtMentionStore.resetCacheForTesting();
        try {
            assertEquals(2, RamblerAtMentionStore.recordPendingToken(null, "alice@company.org."));
            assertEquals(1, RamblerAtMentionStore.recordPendingToken(null, "@alice."));
            List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(null);
            assertEquals(3, entries.size());
            boolean hasEmail = false;
            boolean hasDomain = false;
            boolean hasHandle = false;
            for (RamblerAtMentionStore.Entry e : entries) {
                if ("alice@company.org".equals(e.token)) hasEmail = true;
                if ("@company.org".equals(e.token)) hasDomain = true;
                if ("@alice".equals(e.token)) hasHandle = true;
            }
            assertTrue(hasEmail);
            assertTrue(hasDomain);
            assertTrue(hasHandle);
        } finally {
            RamblerAtMentionStore.resetCacheForTesting();
        }
    }

    @Test
    public void emailFieldsAlphanumericPrefixesDomainPriorityRecentSortAndBoundariesWork() {
        List<RamblerAtMentionStore.Entry> learned = Arrays.asList(
                new RamblerAtMentionStore.Entry("alex@work.org", 1, 2000L),
                new RamblerAtMentionStore.Entry("@work.org", 1, 2000L),
                new RamblerAtMentionStore.Entry("@gmail.com", 5, 1000L),
                new RamblerAtMentionStore.Entry("alex42@example.com", 2, 1500L));

        // 1. Plain letter-only prefix triggers inside email fields, stays silent in normal prose
        assertNull(RamblerAtMentionStore.extractActivePrefix("hello username", false));
        RamblerAtMentionStore.ActivePrefix emailFieldPrefix =
                RamblerAtMentionStore.extractActivePrefix("al", true);
        assertNotNull(emailFieldPrefix);
        assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_LOCAL_PREFIX, emailFieldPrefix.kind);
        assertEquals(
                Arrays.asList("alex42@example.com", "alex@work.org"),
                RamblerAtMentionStore.suggest(learned, emailFieldPrefix, 5));

        // 2. Letter-starting local part containing digit works in non-email fields too
        RamblerAtMentionStore.ActivePrefix alphaNumPrefix =
                RamblerAtMentionStore.extractActivePrefix("email alex42", false);
        assertNotNull(alphaNumPrefix);
        assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_LOCAL_PREFIX, alphaNumPrefix.kind);
        assertEquals(
                Arrays.asList("alex42@example.com"),
                RamblerAtMentionStore.suggest(learned, alphaNumPrefix, 5));

        // 3. EMAIL_DOMAIN prioritizes the domain of a matching learned full email over higher-count fallback
        RamblerAtMentionStore.ActivePrefix domainPrefix =
                RamblerAtMentionStore.extractActivePrefix("alex@", false);
        assertNotNull(domainPrefix);
        assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_DOMAIN, domainPrefix.kind);
        assertEquals("alex", domainPrefix.emailLocalPart);
        List<String> domainSuggestions = RamblerAtMentionStore.suggest(learned, domainPrefix, 5);
        assertTrue(!domainSuggestions.isEmpty());
        assertEquals("@work.org", domainSuggestions.get(0));
        assertTrue(domainSuggestions.contains("@gmail.com"));

        // 4. Bengali dari boundary is respected
        assertEquals(
                Arrays.asList("@user"),
                RamblerAtMentionStore.extractCompletedTokens("আমার নাম।@user "));

        // 5. readEntries returns most-recently-used entries first & manual numeric add works
        RamblerAtMentionStore.resetCacheForTesting();
        try {
            for (int i = 1; i <= 7; i++) {
                RamblerAtMentionStore.recordToken(null, "@old" + i, i * 100L);
            }
            RamblerAtMentionStore.recordToken(null, "@newest", 9999L);
            List<RamblerAtMentionStore.Entry> ordered = RamblerAtMentionStore.readEntries(null);
            assertEquals("@newest", ordered.get(0).token);

            assertEquals(0, RamblerAtMentionStore.recordTokensFromText(null, "01711223344"));
            assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(null, "01711223344"));
        } finally {
            RamblerAtMentionStore.resetCacheForTesting();
        }
    }
}
