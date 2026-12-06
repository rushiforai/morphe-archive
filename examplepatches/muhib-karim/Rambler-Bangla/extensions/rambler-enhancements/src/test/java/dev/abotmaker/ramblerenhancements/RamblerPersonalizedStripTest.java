package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerPersonalizedStripTest {

    @After
    public void tearDown() {
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripRecase.resetForTesting();
        RamblerStripMacroResolver.resetClockForTesting();
    }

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

    @Test
    public void slidingWindowDedupKeyStaysStablePast256Chars() {
        // Token "@alice" sits at document offset 200. Before cursor passes 256, relative == abs.
        String initialKey = RamblerAtMentionStripRuntime.computeLearnedDedupKey(
                "@alice", 200, 206, 206);
        assertEquals("@alice#200", initialKey);

        // Once cursor passes 256 chars, the 256-char lookback window slides left each keystroke,
        // but the absolute offset dedupe key must stay identical so SharedPreferences isn't spammed.
        assertEquals(initialKey,
                RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 196, 256, 260));
        assertEquals(initialKey,
                RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 195, 256, 261));
        assertEquals(initialKey,
                RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 56, 256, 400));

        // When cursor offset is unavailable/unreliable on a full window, fall back to session-wide
        // token dedupe rather than shifting relative positions.
        assertEquals("@alice#window",
                RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 100, 256, -1));
        assertEquals("@alice#window",
                RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 99, 256, 0));

        // Short fields (< 256 chars) with unknown cursor offset still dedupe by relative position.
        assertEquals("@alice#4",
                RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 4, 20, -1));
    }

    @Test
    public void plusPrefixedInternationalPhoneNumbersExtractAndSuggestCleanly() {
        RamblerAtMentionStore.Entry bdPhone =
                new RamblerAtMentionStore.Entry("+8801712345678", 2, 3000L);
        RamblerAtMentionStore.Entry localPhone =
                new RamblerAtMentionStore.Entry("8801712345678", 5, 4000L);
        assertTrue(bdPhone.startsWithDigit());
        assertFalse(new RamblerAtMentionStore.Entry("+abc", 1, 1000L).startsWithDigit());
        assertFalse(new RamblerAtMentionStore.Entry("+", 1, 1000L).startsWithDigit());

        // Manual token extraction accepts +880... international numbers while passive auto-learn ignores them.
        assertTrue(RamblerAtMentionStore.extractAllTokens("+8801712345678")
                .contains("+8801712345678"));
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("call +8801712345678 ")
                .isEmpty());

        // Active prefix extraction matches +88 at start, after space, and after opening paren,
        // without falsely triggering on bare "+" or "+abc".
        RamblerAtMentionStore.ActivePrefix p1 = RamblerAtMentionStore.extractActivePrefix("+88");
        assertNotNull(p1);
        assertEquals(RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, p1.kind);
        assertEquals("+88", p1.prefix);
        assertEquals(3, p1.deleteCount);

        RamblerAtMentionStore.ActivePrefix p2 =
                RamblerAtMentionStore.extractActivePrefix("call +88017");
        assertNotNull(p2);
        assertEquals(RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, p2.kind);
        assertEquals("+88017", p2.prefix);
        assertEquals(6, p2.deleteCount);

        RamblerAtMentionStore.ActivePrefix p3 = RamblerAtMentionStore.extractActivePrefix("(+88");
        assertNotNull(p3);
        assertEquals("+88", p3.prefix);

        assertNull(RamblerAtMentionStore.extractActivePrefix("2 +"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("+abc"));

        List<String> suggestions = RamblerAtMentionStore.suggest(
                Arrays.asList(bdPhone, localPhone), p2, 5);
        assertEquals(Arrays.asList("+8801712345678"), suggestions);
    }

    @Test
    public void swiftKeyShortcutsDefaultDisabledMatchesSettings() {
        assertFalse(RamblerSwiftKeyShortcutsStore.DEFAULT_SWIFTKEY_ENABLED);
        assertFalse(RamblerSwiftKeyShortcutsStore.DEFAULT_SHORTCUTS_ENABLED);
    }

    @Test
    public void slashCommandsAutoLearnRejectUrlsPathsDatesAndSuggestCleanly() {
        // 1. Standalone /commands at start or after whitespace auto-learn; URLs, mid-word slashes,
        //    dates, filesystem paths, double-slashes, and punctuation-prefixed tokens are rejected.
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens(
                "/swarm run /compact /plan /help /clear /review /test /status /grill-me /v37.1 /2fa "
                        + "https://a.b/c http://example.com/help foo/bar a/b 2026/12/05 "
                        + "/home/ubuntu //comment /.env /-flag ");
        assertTrue(learned.contains("/swarm"));
        assertTrue(learned.contains("/compact"));
        assertTrue(learned.contains("/plan"));
        assertTrue(learned.contains("/help"));
        assertTrue(learned.contains("/clear"));
        assertTrue(learned.contains("/review"));
        assertTrue(learned.contains("/test"));
        assertTrue(learned.contains("/status"));
        assertTrue(learned.contains("/grill-me"));
        assertTrue(learned.contains("/v37.1"));
        assertTrue(learned.contains("/2fa"));

        assertFalse(learned.contains("/c"));
        assertFalse(learned.contains("/bar"));
        assertFalse(learned.contains("/b"));
        assertFalse(learned.contains("/12"));
        assertFalse(learned.contains("/05"));
        assertFalse(learned.contains("/home"));
        assertFalse(learned.contains("/ubuntu"));
        assertFalse(learned.contains("/comment"));
        assertFalse(learned.contains("/.env"));
        assertFalse(learned.contains("/-flag"));

        // Short 2-char commands like /q work in auto-learnable extraction too.
        assertEquals(Arrays.asList("/q"), RamblerAtMentionStore.extractAutoLearnableTokens("/q"));
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("https://a.b/c").isEmpty());
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("foo/bar").isEmpty());
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("2026/12/05").isEmpty());

        // 2. Active prefix extraction: triggers on standalone "/" and "/sw", never on URLs/paths.
        RamblerAtMentionStore.ActivePrefix bare = RamblerAtMentionStore.extractActivePrefix("/");
        assertNotNull(bare);
        assertEquals(RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, bare.kind);
        assertEquals("/", bare.prefix);
        assertEquals(1, bare.deleteCount);

        RamblerAtMentionStore.ActivePrefix afterSpace =
                RamblerAtMentionStore.extractActivePrefix("please /");
        assertNotNull(afterSpace);
        assertEquals(RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, afterSpace.kind);
        assertEquals("/", afterSpace.prefix);
        assertEquals(1, afterSpace.deleteCount);

        RamblerAtMentionStore.ActivePrefix filtered =
                RamblerAtMentionStore.extractActivePrefix("run /sw");
        assertNotNull(filtered);
        assertEquals(RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, filtered.kind);
        assertEquals("/sw", filtered.prefix);
        assertEquals(3, filtered.deleteCount);

        RamblerAtMentionStore.ActivePrefix afterNewline =
                RamblerAtMentionStore.extractActivePrefix("hello\n/pl");
        assertNotNull(afterNewline);
        assertEquals(RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, afterNewline.kind);
        assertEquals("/pl", afterNewline.prefix);

        // Reject URLs, mid-word slashes, dates, multi-segment paths, and double slashes
        // (including numeric/dotted/plus segments that must NEVER fall through to DIGIT/EMAIL prefix).
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("http:/"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://a.b/c"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://a.b/42"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://example.com/foo.bar"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://example.com/foo+bar"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("foo/bar"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("a/b"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("2026/12/"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("2026/12"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("/home/u"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("/home/user.name"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("//co"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("/.env"));

        // 3. Suggestions: bare "/" ranks top frequent/recent /commands without mixing @ or phone;
        //    "/sw" filters case-insensitively without mixing @ or phone entries.
        List<RamblerAtMentionStore.Entry> entries = Arrays.asList(
                new RamblerAtMentionStore.Entry("/swarm", 6, 5000L),
                new RamblerAtMentionStore.Entry("/swift", 2, 6000L),
                new RamblerAtMentionStore.Entry("/compact", 9, 4000L),
                new RamblerAtMentionStore.Entry("/plan", 4, 7000L),
                new RamblerAtMentionStore.Entry("@swarm", 10, 9000L),
                new RamblerAtMentionStore.Entry("+8801712345678", 10, 9000L));

        assertEquals(
                Arrays.asList("/compact", "/swarm", "/plan", "/swift"),
                RamblerAtMentionStore.suggest(entries, bare, 5));

        RamblerAtMentionStore.ActivePrefix upperSw =
                RamblerAtMentionStore.extractActivePrefix("/SW");
        assertNotNull(upperSw);
        assertEquals(
                Arrays.asList("/swarm", "/swift"),
                RamblerAtMentionStore.suggest(entries, upperSw, 5));

        // 4. Pending token extraction/commit (e.g. typing "/compact" and hitting Enter).
        assertEquals("/compact", RamblerAtMentionStore.extractPendingToken("/compact"));
        assertEquals("/plan", RamblerAtMentionStore.extractPendingToken("run /plan."));
        assertNull(RamblerAtMentionStore.extractPendingToken("/"));
        assertNull(RamblerAtMentionStore.extractPendingToken("https://a.b/c"));
        assertNull(RamblerAtMentionStore.extractPendingToken("foo/bar"));
        assertNull(RamblerAtMentionStore.extractPendingToken("/home/ubuntu"));

        // 5. Prefix replacement replaces active "/..." prefix cleanly (just like @mention).
        assertEquals("run /swarm ",
                RamblerAtMentionStripRuntime.applyPrefixReplacement("run /sw", "/swarm", false, false));
        assertEquals("/plan ",
                RamblerAtMentionStripRuntime.applyPrefixReplacement("/", "/plan", false, false));
        assertEquals("foo/bar",
                RamblerAtMentionStripRuntime.applyPrefixReplacement("foo/bar", "/bar", false, false));

        // 6. Sensitive-field fail-closed gating returns null for slash commands.
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesForInput(
                null, "/sw", "", 5, false, true));

        // 7. Store persistence serialization round-trips /commands alongside @mentions and phones.
        String serialized = RamblerAtMentionStore.serializeEntries(entries);
        List<RamblerAtMentionStore.Entry> deserialized =
                RamblerAtMentionStore.deserializeEntries(serialized);
        assertEquals(entries.size(), deserialized.size());
        assertTrue(deserialized.get(0).isSlashCommand());
        assertEquals("/swarm", deserialized.get(0).token);
    }

    @Test
    public void dottedMentionHandlesNeverPolluteEmailDomainWhileValidEmailDomainsWork() {
        // Strict DNS label validation for email domains
        assertTrue(RamblerAtMentionStore.isValidAtToken("@gmail.com", true));
        assertTrue(RamblerAtMentionStore.isValidAtToken("@company.io", true));
        assertTrue(RamblerAtMentionStore.isValidAtToken("@sub.company.co.uk", true));
        assertTrue(RamblerAtMentionStore.isValidAtToken("@a-b.com", true));
        assertTrue(RamblerAtMentionStore.isValidAtToken("@163.com", true));

        assertFalse(RamblerAtMentionStore.isValidAtToken("@a..com", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@a-.com", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@-a.com", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@a.-com", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@a.com-", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@a_b.com", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@a.c", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@a.12", true));
        assertFalse(RamblerAtMentionStore.isValidAtToken("@username", true));

        // Legacy 3-arg Entry inference keeps @john.doe out of EMAIL_DOMAIN while keeping real domains.
        RamblerAtMentionStore.Entry dottedHandle =
                new RamblerAtMentionStore.Entry("@john.doe", 10, 5000L);
        RamblerAtMentionStore.Entry gmail =
                new RamblerAtMentionStore.Entry("@gmail.com", 2, 1000L);
        RamblerAtMentionStore.Entry companyIo =
                new RamblerAtMentionStore.Entry("@company.io", 3, 2000L);
        assertFalse(dottedHandle.isEmailDomain());
        assertTrue(dottedHandle.isAtToken());
        assertTrue(gmail.isEmailDomain());
        assertTrue(companyIo.isEmailDomain());

        RamblerAtMentionStore.ActivePrefix emailCtx =
                RamblerAtMentionStore.extractActivePrefix("alice@");
        assertNotNull(emailCtx);
        assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_DOMAIN, emailCtx.kind);
        List<String> domainSuggestions = RamblerAtMentionStore.suggest(
                Arrays.asList(dottedHandle, gmail, companyIo), emailCtx, 6);
        assertTrue(domainSuggestions.contains("@company.io"));
        assertTrue(domainSuggestions.contains("@gmail.com"));
        assertFalse(domainSuggestions.contains("@john.doe"));

        // Standalone @mentions with TLD-like suffixes (e.g. @sara.dev) recorded via text learning
        // stay AT_MENTION and never pollute EMAIL_DOMAIN; real email domains (including custom TLDs)
        // stay EMAIL_DOMAIN even across TSV v2 serialization.
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerAtMentionStore.clearAll(ctx);
        RamblerAtMentionStore.recordTokensFromText(ctx, "hi @john.doe and @sara.dev ");
        RamblerAtMentionStore.recordTokensFromText(ctx, "mail bob@company.io and carol@acme.corp ");
        RamblerAtMentionStore.resetCacheForTesting();

        List<String> afterReload = RamblerAtMentionStore.suggestForContext(ctx, emailCtx, 10);
        assertTrue(afterReload.contains("@company.io"));
        assertTrue(afterReload.contains("@acme.corp"));
        assertFalse(afterReload.contains("@john.doe"));
        assertFalse(afterReload.contains("@sara.dev"));

        // Dotted @john.doe still works cleanly for standalone @mention suggestions.
        RamblerAtMentionStore.ActivePrefix mentionPrefix =
                RamblerAtMentionStore.extractActivePrefix("ping @jo");
        assertNotNull(mentionPrefix);
        assertEquals(Arrays.asList("@john.doe"),
                RamblerAtMentionStore.suggestForContext(ctx, mentionPrefix, 5));
    }

    @Test
    public void urlsPathsAndBasicAuthCredentialsNeverLeakIntoLearningOrPrefixExtraction() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens(
                "https://user:pass@host.com/path http://alice@example.com/foo "
                        + "ftp://admin:secret@server.org/dir user:pass@host.com "
                        + "user:_pass@host.com user:@host.com "
                        + "https://medium.com/@author foo/bar/alice@example.com "
                        + "example.com/page#anchor https://a.b/c#anchor foo/bar/42alex "
                        + "ping @alice email bob@company.io #bangla ");
        assertTrue(learned.contains("@alice"));
        assertTrue(learned.contains("bob@company.io"));
        assertTrue(learned.contains("@company.io"));
        assertTrue(learned.contains("#bangla"));

        assertFalse(learned.contains("pass@host.com"));
        assertFalse(learned.contains("@host.com"));
        assertFalse(learned.contains("alice@example.com"));
        assertFalse(learned.contains("@example.com"));
        assertFalse(learned.contains("secret@server.org"));
        assertFalse(learned.contains("@server.org"));
        assertFalse(learned.contains("@author"));
        assertFalse(learned.contains("#anchor"));
        assertFalse(learned.contains("42alex"));

        // Active prefix matches the exact same URL & basic-auth guards.
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://user:pass@g"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("user:pass@g"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("user:_pass@g"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://alice@g"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://medium.com/@au"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://example.com/page#anc"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("foo/bar#tag"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("foo/42"));

        // Pending token matches the exact same URL & basic-auth guards.
        assertNull(RamblerAtMentionStore.extractPendingToken("user:pass@host.com"));
        assertNull(RamblerAtMentionStore.extractPendingToken("https://user:pass@host.com"));
        assertNull(RamblerAtMentionStore.extractPendingToken("https://alice@example.com"));
        assertNull(RamblerAtMentionStore.extractPendingToken("https://a.b/c#anchor"));
        assertNull(RamblerAtMentionStore.extractPendingToken("foo/bar/42alex"));
    }

    @Test
    public void slashValidationManualPhoneNormalizationAndHex2FaBlockingWork() {
        // /commands require at least one ASCII letter and reject trailing '.' / '-'.
        assertFalse(RamblerAtMentionStore.isValidSlashCommand("/123"));
        assertFalse(RamblerAtMentionStore.isValidSlashCommand("/2026"));
        assertFalse(RamblerAtMentionStore.isValidSlashCommand("/99.5"));
        assertFalse(RamblerAtMentionStore.isValidSlashCommand("/plan."));
        assertFalse(RamblerAtMentionStore.isValidSlashCommand("/plan-"));
        assertTrue(RamblerAtMentionStore.isValidSlashCommand("/plan"));
        assertTrue(RamblerAtMentionStore.isValidSlashCommand("/2fa"));
        assertTrue(RamblerAtMentionStore.isValidSlashCommand("/v37.1"));

        assertTrue(RamblerAtMentionStore.extractCompletedTokens("/123 /2026 ").isEmpty());
        // extractAllTokens applies trimTrailingStrip so "/plan." never creates a duplicate.
        assertEquals(Collections.singletonList("/plan"),
                RamblerAtMentionStore.extractAllTokens("run /plan."));

        // Manual numeric tokens reject trailing '.'/'-' and consecutive separators, and normalize "+880 1712-345678".
        assertFalse(RamblerAtMentionStore.isValidManualNumericToken("01711223344."));
        assertFalse(RamblerAtMentionStore.isValidManualNumericToken("01711223344-"));
        assertFalse(RamblerAtMentionStore.isValidManualNumericToken("+-8801712345678"));
        assertFalse(RamblerAtMentionStore.isValidManualNumericToken("01711--223344"));
        assertFalse(RamblerAtMentionStore.isValidManualNumericToken("+8801712345678."));
        assertTrue(RamblerAtMentionStore.isValidManualNumericToken("+8801712345678"));
        assertEquals("+8801712345678",
                RamblerAtMentionStore.normalizeManualNumericToken("+880 1712-345678"));
        assertNull(RamblerAtMentionStore.normalizeManualNumericToken("+880 1712-345678."));
        assertEquals(Collections.singletonList("+8801712345678"),
                RamblerAtMentionStore.extractAllTokens("+880 1712-345678"));
        List<String> mixedManual = RamblerAtMentionStore.extractAllTokens("@alice, +880 1712-345678");
        assertTrue(mixedManual.contains("@alice"));
        assertTrue(mixedManual.contains("+8801712345678"));

        // Passive auto-learning rejects arbitrary digit-leading hex & 2FA codes.
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens(
                "codes 9f8a2b 1a2b3c4d 0xdeadbeef 4829XY 7g4h9k 1234WXYZ 987654xyz ").isEmpty());
        assertNull(RamblerAtMentionStore.extractPendingToken("code 9f8a2b"));
        assertNull(RamblerAtMentionStore.extractPendingToken("otp 4829XY"));
        // Valid emails with digit-leading local parts still auto-learn, and manual save works.
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("9f8a2b@example.com ")
                .contains("9f8a2b@example.com"));
        assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(null, "9f8a2b"));
    }

    @Test
    public void credentialStorageFailsClosedAndReplaceMethodsCommitSynchronously() {
        Context base = RuntimeEnvironment.getApplication();
        Context failingCtx = new ContextWrapper(base) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                throw new SecurityException("Simulated storage error");
            }
        };

        assertFalse(RamblerAtMentionStore.isCredentialStorageAvailable(failingCtx));
        assertFalse(RamblerAtMentionStore.replaceEntries(
                failingCtx,
                Collections.singletonList(new RamblerAtMentionStore.Entry("@alice", 1, 100L))));
        assertFalse(RamblerAtMentionStore.setPinned(failingCtx, "@alice", true));
        assertFalse(RamblerAtMentionStore.putSlashSnippet(failingCtx, "/sig", "Hello", false));

        assertFalse(RamblerSwiftKeyShortcutsStore.isCredentialStorageAvailable(failingCtx));
        assertFalse(RamblerSwiftKeyShortcutsStore.replaceShortcuts(
                failingCtx,
                Collections.singletonList(
                        new RamblerSwiftKeyShortcutsStore.Shortcut("!hi", "Hello"))));

        // Unlocked CE storage commits synchronously and survives cache reset.
        assertTrue(RamblerAtMentionStore.replaceEntries(
                base,
                Collections.singletonList(
                        new RamblerAtMentionStore.Entry("@sync", 3, 500L, true, null))));
        RamblerAtMentionStore.resetCacheForTesting();
        List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(base);
        assertEquals(1, entries.size());
        assertEquals("@sync", entries.get(0).token);
        assertTrue(entries.get(0).pinned);

        assertTrue(RamblerSwiftKeyShortcutsStore.replaceShortcuts(
                base,
                Collections.singletonList(
                        new RamblerSwiftKeyShortcutsStore.Shortcut("!pin", "Pinned", true))));
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts =
                RamblerSwiftKeyShortcutsStore.readShortcuts(base);
        assertEquals(1, shortcuts.size());
        assertEquals("!pin", shortcuts.get(0).trigger);
        assertTrue(shortcuts.get(0).pinned);
    }

    @Test
    public void hashtagsSupportAsciiAndBengaliRejectInvalidAndHexColorsAndRespectPrefToggle() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens(
                "#bangla #বাংলা #ঢাকা2026 #Rambler_Bangla #facade #ai "
                        + "#123 #2026 #১২৩ #_ C# F# foo#bar ##heading "
                        + "https://example.com/page#anchor example.com/#anchor "
                        + "#a1b2c3 #ff00aa88 #00FF00 #CAFE0123 ");
        assertTrue(learned.contains("#bangla"));
        assertTrue(learned.contains("#বাংলা"));
        assertTrue(learned.contains("#ঢাকা2026"));
        assertTrue(learned.contains("#Rambler_Bangla"));
        assertTrue(learned.contains("#facade"));
        assertTrue(learned.contains("#ai"));

        assertFalse(learned.contains("#123"));
        assertFalse(learned.contains("#2026"));
        assertFalse(learned.contains("#১২৩"));
        assertFalse(learned.contains("#_"));
        assertFalse(learned.contains("#bar"));
        assertFalse(learned.contains("#heading"));
        assertFalse(learned.contains("#anchor"));
        assertFalse(learned.contains("#a1b2c3"));
        assertFalse(learned.contains("#ff00aa88"));
        assertFalse(learned.contains("#00FF00"));
        assertFalse(learned.contains("#CAFE0123"));

        // Active prefix & pending extraction for ASCII and Bengali hashtags.
        RamblerAtMentionStore.ActivePrefix bareHash =
                RamblerAtMentionStore.extractActivePrefix("love #");
        assertNotNull(bareHash);
        assertEquals(RamblerAtMentionStore.PrefixKind.HASHTAG, bareHash.kind);
        assertEquals("#", bareHash.prefix);

        RamblerAtMentionStore.ActivePrefix bnPrefix =
                RamblerAtMentionStore.extractActivePrefix("আমার #বাং");
        assertNotNull(bnPrefix);
        assertEquals(RamblerAtMentionStore.PrefixKind.HASHTAG, bnPrefix.kind);
        assertEquals("#বাং", bnPrefix.prefix);
        assertEquals(4, bnPrefix.deleteCount);

        assertNull(RamblerAtMentionStore.extractActivePrefix("C#"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("##head"));
        assertNull(RamblerAtMentionStore.extractActivePrefix("https://a.b/c#anc"));

        assertEquals("#বাংলা", RamblerAtMentionStore.extractPendingToken("ভালোবাসি #বাংলা."));
        assertNull(RamblerAtMentionStore.extractPendingToken("#a1b2c3"));
        assertNull(RamblerAtMentionStore.extractPendingToken("#123"));

        // Pref toggle live gating.
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerAtMentionStore.clearAll(ctx);
        assertTrue(RamblerAtMentionStore.isHashtagsEnabled(ctx));
        assertEquals(2, RamblerAtMentionStore.recordTokensFromText(ctx, "#বাংলা #bangla "));
        assertEquals(Collections.singletonList("#বাংলা"),
                RamblerAtMentionStore.suggestForContext(ctx, bnPrefix, 5));

        assertTrue(RamblerAtMentionStore.setHashtagsEnabled(ctx, false));
        assertFalse(RamblerAtMentionStore.isHashtagsEnabled(ctx));
        assertTrue(RamblerAtMentionStore.suggestForContext(ctx, bareHash, 5).isEmpty());
        assertEquals(1, RamblerAtMentionStore.recordTokensFromText(ctx, "@alice #ignoredTag "));
        assertTrue(RamblerAtMentionStore.setHashtagsEnabled(ctx, true));
        assertFalse(RamblerAtMentionStore.suggestForContext(ctx, bareHash, 10)
                .contains("#ignoredTag"));
    }

    @Test
    public void pinningSlashSnippetsTsvV2AndMaxPinnedTrimProtectionWork() {
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerAtMentionStore.clearAll(ctx);

        // Unpinned 3-arg entries serialize to exact 3 columns (v37.1.0 backward-compatible).
        RamblerAtMentionStore.Entry plain = new RamblerAtMentionStore.Entry("@plain", 2, 1000L);
        assertFalse(plain.pinned);
        assertNull(plain.expansion);
        assertEquals("@plain\t2\t1000\n",
                RamblerAtMentionStore.serializeEntries(Collections.singletonList(plain)));

        // Pinning boosts low-count entries above high-count unpinned entries.
        RamblerAtMentionStore.recordToken(ctx, "@frequent", 5000L);
        RamblerAtMentionStore.recordToken(ctx, "@frequent", 5001L);
        RamblerAtMentionStore.recordToken(ctx, "@frequent", 5002L);
        RamblerAtMentionStore.recordToken(ctx, "@vip", 1000L);
        assertTrue(RamblerAtMentionStore.setPinned(ctx, "@vip", true));
        assertFalse(RamblerAtMentionStore.setPinned(ctx, "@missing", true));

        RamblerAtMentionStore.ActivePrefix bareAt = RamblerAtMentionStore.extractActivePrefix("@");
        List<String> ranked = RamblerAtMentionStore.suggestForContext(ctx, bareAt, 5);
        assertEquals(Arrays.asList("@vip", "@frequent"), ranked);

        // /snippets persist expansion + pinned via TSV v2 (escaping \n, \t, \\) and match exact trigger.
        assertTrue(RamblerAtMentionStore.putSlashSnippet(
                ctx, "/bkash", "01712345678", true));
        assertTrue(RamblerAtMentionStore.putSlashSnippet(
                ctx, "/sig", "Line 1\nLine\t2\\end", false));
        assertFalse(RamblerAtMentionStore.putSlashSnippet(ctx, "/123", "bad", false));
        assertFalse(RamblerAtMentionStore.putSlashSnippet(ctx, "noslash", "bad", false));

        RamblerAtMentionStore.resetCacheForTesting();
        RamblerAtMentionStore.ActivePrefix exactBkash =
                RamblerAtMentionStore.extractActivePrefix("/bkash");
        assertEquals(Collections.singletonList("/bkash"),
                RamblerAtMentionStore.suggestForContext(ctx, exactBkash, 5));

        List<RamblerAtMentionStore.Entry> reloaded = RamblerAtMentionStore.readEntries(ctx);
        String sigExpansion = null;
        for (RamblerAtMentionStore.Entry e : reloaded) {
            if ("/sig".equals(e.token)) {
                sigExpansion = e.expansion;
            }
        }
        assertEquals("Line 1\nLine\t2\\end", sigExpansion);

        // trimLocked protects up to MAX_PINNED (50) pinned entries even with count=1.
        List<RamblerAtMentionStore.Entry> bulk = new ArrayList<RamblerAtMentionStore.Entry>();
        for (int i = 0; i < RamblerAtMentionStore.MAX_PINNED; i++) {
            bulk.add(new RamblerAtMentionStore.Entry("@pin" + i, 1, 10L + i, true, null));
        }
        for (int i = 0; i < RamblerAtMentionStore.MAX_ENTRIES; i++) {
            bulk.add(new RamblerAtMentionStore.Entry("@hot" + i, 500, 90000L + i));
        }
        assertTrue(RamblerAtMentionStore.replaceEntries(ctx, bulk));
        assertEquals(RamblerAtMentionStore.MAX_ENTRIES, RamblerAtMentionStore.countLearned(ctx));
        int survivingPinned = 0;
        for (RamblerAtMentionStore.Entry e : RamblerAtMentionStore.readEntries(ctx)) {
            if (e.pinned) {
                survivingPinned++;
            }
        }
        assertEquals(RamblerAtMentionStore.MAX_PINNED, survivingPinned);
        // Pinning a 51st existing entry is refused at MAX_PINNED cap.
        boolean hasHot249 = false;
        for (RamblerAtMentionStore.Entry e : RamblerAtMentionStore.readEntries(ctx)) {
            if ("@hot249".equals(e.token)) {
                hasHot249 = true;
                break;
            }
        }
        assertTrue(hasHot249);
        assertFalse(RamblerAtMentionStore.setPinned(ctx, "@hot249", true));
    }

    @Test
    public void dynamicSlashMacrosResolveOnlyInRuntimeEvaluateLiveAndNeverPolluteStore() {
        // 2026-12-05 16:19:00 UTC
        long t1 = 1796487540000L;
        long t2 = t1 + 6 * 60 * 1000L; // 16:25:00 UTC
        RamblerStripMacroResolver.Clock clock1 =
                RamblerStripMacroResolver.fixedClock(t1, TimeZone.getTimeZone("UTC"));
        RamblerStripMacroResolver.Clock clock2 =
                RamblerStripMacroResolver.fixedClock(t2, TimeZone.getTimeZone("UTC"));

        assertEquals("2026-12-05", RamblerStripMacroResolver.evaluateMacro("/date", clock1));
        assertEquals("16:19", RamblerStripMacroResolver.evaluateMacro("/time", clock1));
        assertEquals("2026-12-05 16:19", RamblerStripMacroResolver.evaluateMacro("/now", clock1));
        assertEquals("\u09e8\u09e6\u09e8\u09ec-\u09e7\u09e8-\u09e6\u09eb",
                RamblerStripMacroResolver.evaluateMacro("/bdate", clock1));
        assertEquals(
                "Log 2026-12-05 16:19 (2026-12-05 16:19) {{keep}}",
                RamblerStripMacroResolver.expandPlaceholders(
                        "Log {{date}} {{time}} ({{now}}) {{keep}}", clock1));

        // RamblerAtMentionStore.suggest MUST NEVER inject built-in macros on bare "/".
        List<RamblerAtMentionStore.Entry> storeEntries = Arrays.asList(
                new RamblerAtMentionStore.Entry("/bkash", 2, 2000L, true, "01712345678"),
                new RamblerAtMentionStore.Entry("/stamp", 1, 1000L, false, "At {{time}}"));
        RamblerAtMentionStore.ActivePrefix bareSlash = RamblerAtMentionStore.extractActivePrefix("/");
        assertEquals(Arrays.asList("/bkash", "/stamp"),
                RamblerAtMentionStore.suggest(storeEntries, bareSlash, 10));

        // Runtime merges dynamic macros, marks them non-deletable, and renders compact /snippet chips.
        RamblerAtMentionStripRuntime.ResolvedCandidates resolved =
                RamblerAtMentionStripRuntime.resolveCandidatesPure(
                        storeEntries,
                        Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                        "/",
                        "",
                        10,
                        false,
                        false,
                        true,
                        true,
                        true,
                        false,
                        clock1);
        assertNotNull(resolved);
        assertEquals(6, resolved.specs.size());

        // First spec: pinned /bkash snippet with compact preview chip and distinct token vs commitText.
        RamblerAtMentionStripRuntime.CandidateSpec bkashSpec = resolved.specs.get(0);
        assertTrue("Expected compact snippet chip, got: " + bkashSpec.text,
                bkashSpec.text.startsWith("/bkash \u2192 017") && bkashSpec.text.endsWith("\u2026"));
        assertEquals("/bkash", bkashSpec.tag.token);
        assertEquals("01712345678", bkashSpec.tag.commitText);
        assertTrue(bkashSpec.tag.pinned);
        assertTrue(bkashSpec.deletable);

        // Second spec: /stamp snippet expands {{time}} live at commit time.
        RamblerAtMentionStripRuntime.CandidateSpec stampSpec = resolved.specs.get(1);
        assertEquals("At 16:19", stampSpec.tag.commitText);
        assertEquals("At 16:25 ",
                RamblerAtMentionStripRuntime.computeCommitText(stampSpec.tag, "", true, clock2));

        // Dynamic macro specs are non-deletable and re-evaluate live on commit.
        RamblerAtMentionStripRuntime.CandidateSpec timeMacro = null;
        for (RamblerAtMentionStripRuntime.CandidateSpec s : resolved.specs) {
            if ("/time".equals(s.tag.token)) {
                timeMacro = s;
                break;
            }
        }
        assertNotNull(timeMacro);
        assertFalse(timeMacro.deletable);
        assertTrue(timeMacro.tag.isDynamicMacro);
        assertEquals("/time \u2192 16:19", timeMacro.text);
        assertEquals("16:25 ",
                RamblerAtMentionStripRuntime.computeCommitText(timeMacro.tag, "", true, clock2));

        // Disabling macros hides built-in macros while keeping user /snippets.
        RamblerAtMentionStripRuntime.ResolvedCandidates withoutMacros =
                RamblerAtMentionStripRuntime.resolveCandidatesPure(
                        storeEntries,
                        Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                        "/ti",
                        "",
                        5,
                        false,
                        false,
                        true,
                        true,
                        false,
                        false,
                        clock1);
        assertNull(withoutMacros);

        // Pref toggle persists cleanly.
        Context ctx = RuntimeEnvironment.getApplication();
        assertTrue(RamblerAtMentionStore.isMacrosEnabled(ctx));
        assertTrue(RamblerAtMentionStore.setMacrosEnabled(ctx, false));
        assertFalse(RamblerAtMentionStore.isMacrosEnabled(ctx));
        assertTrue(RamblerAtMentionStore.setMacrosEnabled(ctx, true));
    }

    @Test
    public void stripRuntimeFailClosedPrivacyPhoneSplitAutoSpaceAndSelectAllGuardWork() {
        // Initial & post-hide session state must default fail-closed.
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        assertTrue(RamblerAtMentionStripRuntime.isNoLearnSessionForTesting());
        assertTrue(RamblerAtMentionStripRuntime.isNoSuggestSessionForTesting());
        RamblerAtMentionStripRuntime.onInputWindowHidden();
        assertTrue(RamblerAtMentionStripRuntime.isNoLearnSessionForTesting());
        assertTrue(RamblerAtMentionStripRuntime.isNoSuggestSessionForTesting());

        // EditorInfo privacy matrix: null, password, incognito, NUMBER, PHONE, normal TEXT.
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(null));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableSuggestions(null));

        EditorInfo password = new EditorInfo();
        password.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(password));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableSuggestions(password));

        EditorInfo incognito = new EditorInfo();
        incognito.inputType = InputType.TYPE_CLASS_TEXT;
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(incognito));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableSuggestions(incognito));

        EditorInfo number = new EditorInfo();
        number.inputType = InputType.TYPE_CLASS_NUMBER;
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(number));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableSuggestions(number));

        EditorInfo phone = new EditorInfo();
        phone.inputType = InputType.TYPE_CLASS_PHONE;
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(phone));
        assertFalse(RamblerAtMentionStripRuntime.shouldDisableSuggestions(phone));
        assertTrue(RamblerAtMentionStripRuntime.isPhoneInputField(phone));

        EditorInfo incognitoPhone = new EditorInfo();
        incognitoPhone.inputType = InputType.TYPE_CLASS_PHONE;
        incognitoPhone.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(incognitoPhone));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableSuggestions(incognitoPhone));
        assertFalse(RamblerAtMentionStripRuntime.isPhoneInputField(incognitoPhone));

        EditorInfo normalText = new EditorInfo();
        normalText.inputType = InputType.TYPE_CLASS_TEXT;
        assertFalse(RamblerAtMentionStripRuntime.shouldDisableLearning(normalText));
        assertFalse(RamblerAtMentionStripRuntime.shouldDisableSuggestions(normalText));

        // TYPE_CLASS_PHONE suggests ONLY manual saved phone numbers (no trailing space), never emails/mentions/macros.
        List<RamblerAtMentionStore.Entry> mixed = Arrays.asList(
                new RamblerAtMentionStore.Entry("+8801712345678", 2, 3000L),
                new RamblerAtMentionStore.Entry("11alex@example.com", 9, 5000L),
                new RamblerAtMentionStore.Entry("@alice", 9, 5000L));
        RamblerAtMentionStripRuntime.ResolvedCandidates phoneRes =
                RamblerAtMentionStripRuntime.resolveCandidatesPure(
                        mixed,
                        Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                        "+88",
                        "",
                        5,
                        false,
                        true,
                        true,
                        true,
                        true,
                        false,
                        RamblerStripMacroResolver.SYSTEM_CLOCK);
        assertNotNull(phoneRes);
        assertEquals(1, phoneRes.specs.size());
        assertEquals("+8801712345678", phoneRes.specs.get(0).text);
        assertTrue(phoneRes.specs.get(0).tag.noTrailingSpace);
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesPure(
                mixed,
                Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                "11",
                "",
                5,
                false,
                true,
                true,
                true,
                true,
                false,
                RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesPure(
                mixed,
                Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                "/",
                "",
                5,
                false,
                true,
                true,
                true,
                true,
                false,
                RamblerStripMacroResolver.SYSTEM_CLOCK));

        // handleNativeSelect auto-space hygiene: no double space, no space before ',', honors autoSpaceEnabled.
        RamblerAtMentionStripRuntime.NativeMentionTag mentionTag =
                RamblerAtMentionStripRuntime.NativeMentionTag.entry("@alice", false, false, false);
        assertEquals("@alice ",
                RamblerAtMentionStripRuntime.computeCommitText(
                        mentionTag, "", true, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertEquals("@alice",
                RamblerAtMentionStripRuntime.computeCommitText(
                        mentionTag, " tomorrow", true, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertEquals("@alice",
                RamblerAtMentionStripRuntime.computeCommitText(
                        mentionTag, ", thanks", true, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertEquals("@alice",
                RamblerAtMentionStripRuntime.computeCommitText(
                        mentionTag, "", false, RamblerStripMacroResolver.SYSTEM_CLOCK));

        // Select-All + Delete aborts pending token; cursor move to index 0 does not flush; Send/Enter does.
        RamblerAtMentionStripRuntime.trackPendingTokenForTesting("@wronguser", 10);
        assertTrue(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("", false));
        assertFalse(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("@wronguser", false));
        assertFalse(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("", true));
        RamblerAtMentionStripRuntime.onSelectionStateForPending(false); // Select All
        assertNull(RamblerAtMentionStripRuntime.pendingTokenForTesting());
        assertFalse(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("", false));
    }

    @Test
    public void swiftKeyShortcutsHonorPunctuationBoundariesLongTokensSemicolonsAndPinning() {
        String trig32 = "a1234567890123456789012345678901"; // exact 32 chars
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = Arrays.asList(
                new RamblerSwiftKeyShortcutsStore.Shortcut("!email", "11alex@example.com"),
                new RamblerSwiftKeyShortcutsStore.Shortcut("addr", "Dhaka, Bangladesh"),
                new RamblerSwiftKeyShortcutsStore.Shortcut("addr2", "Chittagong", true),
                new RamblerSwiftKeyShortcutsStore.Shortcut("addr1", "Sylhet", false),
                new RamblerSwiftKeyShortcutsStore.Shortcut(trig32, "EXACT32"));

        // Punctuation/bracket/dari boundaries work without breaking symbol-prefixed triggers.
        RamblerSwiftKeyShortcutsStore.ActiveMatch parenBang =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "(!email", 5);
        assertNotNull(parenBang);
        assertEquals(6, parenBang.deleteCount);
        assertEquals("11alex@example.com", parenBang.matches.get(0).expansion);

        RamblerSwiftKeyShortcutsStore.ActiveMatch commaAddr =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "hello,addr", 5);
        assertNotNull(commaAddr);
        assertEquals(4, commaAddr.deleteCount);
        assertEquals("Dhaka, Bangladesh", commaAddr.matches.get(0).expansion);

        RamblerSwiftKeyShortcutsStore.ActiveMatch dariAddr =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "\u0986\u09ae\u09be\u09b0\u0964addr", 5);
        assertNotNull(dariAddr);
        assertEquals(4, dariAddr.deleteCount);

        RamblerSwiftKeyShortcutsStore.ActiveMatch bangAddr =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "wow!addr", 5);
        assertNotNull(bangAddr);
        assertEquals(4, bangAddr.deleteCount);

        // >32-char unbroken tokens never falsely slice into a matching tail; exact 32-char does match.
        assertNull(RamblerSwiftKeyShortcutsStore.matchBeforeCursor(
                shortcuts, "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxaddr", 5));
        assertNull(RamblerSwiftKeyShortcutsStore.matchBeforeCursor(
                shortcuts, "x" + trig32, 5));
        RamblerSwiftKeyShortcutsStore.ActiveMatch exact32 =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "(" + trig32, 5);
        assertNotNull(exact32);
        assertEquals(32, exact32.deleteCount);
        assertEquals("EXACT32", exact32.matches.get(0).expansion);

        // Pinned prefix match ranks ahead of unpinned prefix match.
        RamblerSwiftKeyShortcutsStore.ActiveMatch prefixPinned =
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "ad", 5);
        assertNotNull(prefixPinned);
        assertEquals("Chittagong", prefixPinned.matches.get(0).expansion);

        // Semicolon-separated formatted input & semicolon inside expansion.
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerSwiftKeyShortcutsStore.clearAll(ctx);
        assertEquals(2, RamblerSwiftKeyShortcutsStore.addFromFormattedInput(
                ctx, "!em = a@b.com; !ph -> 01712345678"));
        assertEquals(1, RamblerSwiftKeyShortcutsStore.addFromFormattedInput(
                ctx, "!sig = Hello; regards"));
        assertEquals(3, RamblerSwiftKeyShortcutsStore.countShortcuts(ctx));
        assertTrue(RamblerSwiftKeyShortcutsStore.setPinned(ctx, "!em", true));

        // Serialization round-trips pinned flag while keeping unpinned lines 2-column compatible.
        String serialized = RamblerSwiftKeyShortcutsStore.serialize(
                RamblerSwiftKeyShortcutsStore.readShortcuts(ctx));
        assertTrue(serialized.contains("!em\ta@b.com\t1\n"));
        assertTrue(serialized.contains("!ph\t01712345678\n"));
        assertTrue(serialized.contains("!sig\tHello; regards\n"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> roundTripped =
                RamblerSwiftKeyShortcutsStore.deserialize(serialized);
        assertEquals(3, roundTripped.size());
        assertTrue(roundTripped.get(0).pinned);
        assertFalse(roundTripped.get(1).pinned);
    }
}
