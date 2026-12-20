package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.content.*;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerPersonalizedStripTest {

    @After public void tearDown() {
        RamblerAtMentionStore.resetCacheForTesting(); RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting(); RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripRecase.resetForTesting(); RamblerStripMacroResolver.resetClockForTesting();
    }

    private static RamblerAtMentionStore.Entry e(String t, int f, long ts) { return new RamblerAtMentionStore.Entry(t, f, ts); }
    private static RamblerAtMentionStore.Entry e(String t, int f, long ts, boolean pin, String exp) { return new RamblerAtMentionStore.Entry(t, f, ts, pin, exp); }
    private static RamblerSwiftKeyShortcutsStore.Shortcut sc(String t, String exp) { return new RamblerSwiftKeyShortcutsStore.Shortcut(t, exp); }
    private static RamblerAtMentionStore.ActivePrefix reqPrefix(String s, RamblerAtMentionStore.PrefixKind kind, String expPrefix, int del) {
        RamblerAtMentionStore.ActivePrefix p = RamblerAtMentionStore.extractActivePrefix(s);
        assertNotNull(s, p); assertEquals(kind, p.kind);
        if (expPrefix != null) assertEquals(expPrefix, p.prefix);
        if (del >= 0) assertEquals(del, p.deleteCount);
        return p;
    }

    @Test public void typingSingleDigitImmediatelySuggestsLearnedFullEmailAndDigitId() {
        List<RamblerAtMentionStore.Entry> learned = Arrays.asList(e("11alex@example.com", 4, 2000L), e("11alex", 2, 1500L), e("@username", 5, 3000L), e("@example.com", 5, 3000L));
        assertEquals(Arrays.asList("11alex@example.com", "11alex"), RamblerAtMentionStore.suggest(learned, reqPrefix("1", RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, null, 1), 5));
        assertEquals(Arrays.asList("11alex@example.com", "11alex"), RamblerAtMentionStore.suggest(learned, reqPrefix("email: 11a", RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, null, 3), 5));
        assertTrue(RamblerAtMentionStore.suggest(learned, reqPrefix("9", RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, null, 1), 5).isEmpty());
    }

    @Test public void completedTokensLearnFullEmailDomainAndDigitIdWhileBlockingBareNumbersAndUnits() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens("Contact 11alex@example.com or @username id 24x7support at 5pm 10mb 2nd 2026 482910 ");
        for (String s : new String[]{"11alex@example.com", "@example.com", "@username", "24x7support"}) assertTrue(s, learned.contains(s));
        for (String b : new String[]{"5pm", "10mb", "2nd", "2026", "482910"}) assertFalse(b, learned.contains(b));
    }

    @Test public void letterEmailLocalPrefixTriggersOnlyWithDotOrUnderscorePreservingNormalProse() {
        List<RamblerAtMentionStore.Entry> learned = Collections.singletonList(e("user.name@example.com", 3, 2000L));
        assertNull(RamblerAtMentionStore.extractActivePrefix("hello username"));
        assertEquals(Collections.singletonList("user.name@example.com"), RamblerAtMentionStore.suggest(learned, reqPrefix("send to user.n", RamblerAtMentionStore.PrefixKind.EMAIL_LOCAL_PREFIX, null, -1), 5));
    }

    @Test public void swiftKeyShortcutsMatchExactAndPrefixAndRoundTripSerialization() {
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = Arrays.asList(sc("!email", "11alex@example.com"), sc("@@", "user@example.com"), sc("addr", "Dhaka, Bangladesh"));
        RamblerSwiftKeyShortcutsStore.ActiveMatch exact = RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "my !email", 5);
        assertNotNull(exact); assertEquals(6, exact.deleteCount); assertEquals("11alex@example.com", exact.matches.get(0).expansion);
        RamblerSwiftKeyShortcutsStore.ActiveMatch prefix = RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "send !em", 5);
        assertNotNull(prefix); assertEquals(3, prefix.deleteCount); assertEquals("11alex@example.com", prefix.matches.get(0).expansion);
        List<RamblerSwiftKeyShortcutsStore.Shortcut> restored = RamblerSwiftKeyShortcutsStore.deserialize(RamblerSwiftKeyShortcutsStore.serialize(shortcuts));
        assertEquals(3, restored.size()); assertEquals("11alex@example.com", restored.get(0).expansion);
    }

    @Test public void pendingTokenExtractionAndCommitLearnFullEmailsWithoutTrailingPunctuation() {
        String[][] cases = {{"alice@example.com", "alice@example.com"}, {"alice@example.com.", "alice@example.com"}, {"my email alice@company.org", "alice@company.org"}, {"@alice", "@alice"}, {"@alice.", "@alice"}, {"alice@g", null}, {"@a", null}, {"id 42alex", "42alex"}, {"hello world.", null}};
        for (String[] c : cases) assertEquals(c[1], RamblerAtMentionStore.extractPendingToken(c[0]));
        RamblerAtMentionStore.resetCacheForTesting();
        try {
            assertEquals(2, RamblerAtMentionStore.recordPendingToken(null, "alice@company.org.")); assertEquals(1, RamblerAtMentionStore.recordPendingToken(null, "@alice."));
            List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(null); assertEquals(3, entries.size());
            Set<String> tokens = new HashSet<>(); for (RamblerAtMentionStore.Entry en : entries) tokens.add(en.token);
            assertTrue(tokens.containsAll(Arrays.asList("alice@company.org", "@company.org", "@alice")));
        } finally { RamblerAtMentionStore.resetCacheForTesting(); }
    }

    @Test public void emailFieldsAlphanumericPrefixesDomainPriorityRecentSortAndBoundariesWork() {
        List<RamblerAtMentionStore.Entry> learned = Arrays.asList(e("alex@work.org", 1, 2000L), e("@work.org", 1, 2000L), e("@gmail.com", 5, 1000L), e("alex42@example.com", 2, 1500L));
        assertNull(RamblerAtMentionStore.extractActivePrefix("hello username", false));
        RamblerAtMentionStore.ActivePrefix emailP = RamblerAtMentionStore.extractActivePrefix("al", true);
        assertNotNull(emailP); assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_LOCAL_PREFIX, emailP.kind);
        assertEquals(Arrays.asList("alex42@example.com", "alex@work.org"), RamblerAtMentionStore.suggest(learned, emailP, 5));
        RamblerAtMentionStore.ActivePrefix alphaP = RamblerAtMentionStore.extractActivePrefix("email alex42", false);
        assertNotNull(alphaP); assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_LOCAL_PREFIX, alphaP.kind);
        assertEquals(Collections.singletonList("alex42@example.com"), RamblerAtMentionStore.suggest(learned, alphaP, 5));
        RamblerAtMentionStore.ActivePrefix domP = RamblerAtMentionStore.extractActivePrefix("alex@", false);
        assertNotNull(domP); assertEquals(RamblerAtMentionStore.PrefixKind.EMAIL_DOMAIN, domP.kind); assertEquals("alex", domP.emailLocalPart);
        List<String> domSug = RamblerAtMentionStore.suggest(learned, domP, 5);
        assertFalse(domSug.isEmpty()); assertEquals("@work.org", domSug.get(0)); assertTrue(domSug.contains("@gmail.com"));
        assertEquals(Collections.singletonList("@user"), RamblerAtMentionStore.extractCompletedTokens("আমার নাম।@user "));

        RamblerAtMentionStore.resetCacheForTesting();
        try {
            for (int i = 1; i <= 7; i++) RamblerAtMentionStore.recordToken(null, "@old" + i, i * 100L);
            RamblerAtMentionStore.recordToken(null, "@newest", 9999L);
            assertEquals("@newest", RamblerAtMentionStore.readEntries(null).get(0).token);
            assertEquals(0, RamblerAtMentionStore.recordTokensFromText(null, "01711223344"));
            assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(null, "01711223344"));
        } finally { RamblerAtMentionStore.resetCacheForTesting(); }
    }

    @Test public void slidingWindowDedupKeyStaysStablePast256Chars() {
        String init = RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 200, 206, 206);
        assertEquals("@alice#200", init);
        assertEquals(init, RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 196, 256, 260));
        assertEquals(init, RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 195, 256, 261));
        assertEquals(init, RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 56, 256, 400));
        assertEquals("@alice#window", RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 100, 256, -1));
        assertEquals("@alice#window", RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 99, 256, 0));
        assertEquals("@alice#4", RamblerAtMentionStripRuntime.computeLearnedDedupKey("@alice", 4, 20, -1));
    }

    @Test public void plusPrefixedInternationalPhoneNumbersExtractAndSuggestCleanly() {
        RamblerAtMentionStore.Entry bd = e("+8801712345678", 2, 3000L), local = e("8801712345678", 5, 4000L);
        assertTrue(bd.startsWithDigit()); assertFalse(e("+abc", 1, 1000L).startsWithDigit()); assertFalse(e("+", 1, 1000L).startsWithDigit());
        assertTrue(RamblerAtMentionStore.extractAllTokens("+8801712345678").contains("+8801712345678"));
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("call +8801712345678 ").isEmpty());
        reqPrefix("+88", RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, "+88", 3);
        RamblerAtMentionStore.ActivePrefix p2 = reqPrefix("call +88017", RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, "+88017", 6);
        reqPrefix("(+88", RamblerAtMentionStore.PrefixKind.DIGIT_PREFIX, "+88", -1);
        assertNull(RamblerAtMentionStore.extractActivePrefix("2 +")); assertNull(RamblerAtMentionStore.extractActivePrefix("+abc"));
        assertEquals(Collections.singletonList("+8801712345678"), RamblerAtMentionStore.suggest(Arrays.asList(bd, local), p2, 5));
    }

    @Test public void swiftKeyShortcutsDefaultDisabledMatchesSettings() {
        assertFalse(RamblerSwiftKeyShortcutsStore.DEFAULT_SWIFTKEY_ENABLED); assertFalse(RamblerSwiftKeyShortcutsStore.DEFAULT_SHORTCUTS_ENABLED);
    }

    @Test public void slashCommandsAutoLearnRejectUrlsPathsDatesAndSuggestCleanly() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens(
                "/swarm run /compact /plan /help /clear /review /test /status /grill-me /v37.1 /2fa https://a.b/c http://example.com/help foo/bar a/b 2026/12/05 /home/user //comment /.env /-flag ");
        for (String ok : new String[]{"/swarm", "/compact", "/plan", "/help", "/clear", "/review", "/test", "/status", "/grill-me", "/v37.1", "/2fa"}) assertTrue(ok, learned.contains(ok));
        for (String bad : new String[]{"/c", "/bar", "/b", "/12", "/05", "/home", "/user", "/comment", "/.env", "/-flag"}) assertFalse(bad, learned.contains(bad));
        assertEquals(Collections.singletonList("/q"), RamblerAtMentionStore.extractAutoLearnableTokens("/q"));
        for (String empty : new String[]{"https://a.b/c", "foo/bar", "2026/12/05"}) assertTrue(empty, RamblerAtMentionStore.extractAutoLearnableTokens(empty).isEmpty());

        RamblerAtMentionStore.ActivePrefix bare = reqPrefix("/", RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, "/", 1);
        reqPrefix("please /", RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, "/", 1);
        reqPrefix("run /sw", RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, "/sw", 3);
        reqPrefix("hello\n/pl", RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, "/pl", -1);
        for (String non : new String[]{"https://", "http:/", "https://a.b/c", "https://a.b/42", "https://example.com/foo.bar", "https://example.com/foo+bar", "foo/bar", "a/b", "2026/12/", "2026/12", "/home/u", "/home/user.name", "//co", "/.env"}) assertNull(non, RamblerAtMentionStore.extractActivePrefix(non));

        List<RamblerAtMentionStore.Entry> entries = Arrays.asList(e("/swarm", 6, 5000L), e("/swift", 2, 6000L), e("/compact", 9, 4000L), e("/plan", 4, 7000L), e("@swarm", 10, 9000L), e("+8801712345678", 10, 9000L));
        assertEquals(Arrays.asList("/compact", "/swarm", "/plan", "/swift"), RamblerAtMentionStore.suggest(entries, bare, 5));
        assertEquals(Arrays.asList("/swarm", "/swift"), RamblerAtMentionStore.suggest(entries, reqPrefix("/SW", RamblerAtMentionStore.PrefixKind.SLASH_COMMAND, "/SW", 3), 5));
        assertEquals("/compact", RamblerAtMentionStore.extractPendingToken("/compact")); assertEquals("/plan", RamblerAtMentionStore.extractPendingToken("run /plan."));
        for (String bad : new String[]{"/", "https://a.b/c", "foo/bar", "/home/user"}) assertNull(bad, RamblerAtMentionStore.extractPendingToken(bad));
        assertEquals("run /swarm ", RamblerAtMentionStripRuntime.applyPrefixReplacement("run /sw", "/swarm", false, false));
        assertEquals("/plan ", RamblerAtMentionStripRuntime.applyPrefixReplacement("/", "/plan", false, false));
        assertEquals("foo/bar", RamblerAtMentionStripRuntime.applyPrefixReplacement("foo/bar", "/bar", false, false));
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesForInput(null, "/sw", "", 5, false, true));
        List<RamblerAtMentionStore.Entry> deser = RamblerAtMentionStore.deserializeEntries(RamblerAtMentionStore.serializeEntries(entries));
        assertEquals(entries.size(), deser.size()); assertTrue(deser.get(0).isSlashCommand()); assertEquals("/swarm", deser.get(0).token);
    }

    @Test public void dottedMentionHandlesNeverPolluteEmailDomainWhileValidEmailDomainsWork() {
        for (String ok : new String[]{"@gmail.com", "@company.io", "@sub.company.co.uk", "@a-b.com", "@163.com"}) assertTrue(ok, RamblerAtMentionStore.isValidAtToken(ok, true));
        for (String bad : new String[]{"@a..com", "@a-.com", "@-a.com", "@a.-com", "@a.com-", "@a_b.com", "@a.c", "@a.12", "@username"}) assertFalse(bad, RamblerAtMentionStore.isValidAtToken(bad, true));
        RamblerAtMentionStore.Entry dh = e("@john.doe", 10, 5000L), gm = e("@gmail.com", 2, 1000L), ci = e("@company.io", 3, 2000L);
        assertFalse(dh.isEmailDomain()); assertTrue(dh.isAtToken()); assertTrue(gm.isEmailDomain()); assertTrue(ci.isEmailDomain());
        RamblerAtMentionStore.ActivePrefix emailCtx = reqPrefix("alice@", RamblerAtMentionStore.PrefixKind.EMAIL_DOMAIN, null, -1);
        List<String> domSug = RamblerAtMentionStore.suggest(Arrays.asList(dh, gm, ci), emailCtx, 6);
        assertTrue(domSug.contains("@company.io") && domSug.contains("@gmail.com") && !domSug.contains("@john.doe"));
        Context ctx = RuntimeEnvironment.getApplication(); RamblerAtMentionStore.clearAll(ctx);
        RamblerAtMentionStore.recordTokensFromText(ctx, "hi @john.doe and @sara.dev "); RamblerAtMentionStore.recordTokensFromText(ctx, "mail bob@company.io and carol@acme.corp ");
        RamblerAtMentionStore.resetCacheForTesting();
        List<String> reloaded = RamblerAtMentionStore.suggestForContext(ctx, emailCtx, 10);
        assertTrue(reloaded.contains("@company.io") && reloaded.contains("@acme.corp"));
        assertFalse(reloaded.contains("@john.doe") || reloaded.contains("@sara.dev"));
        assertEquals(Collections.singletonList("@john.doe"), RamblerAtMentionStore.suggestForContext(ctx, reqPrefix("ping @jo", RamblerAtMentionStore.PrefixKind.AT_MENTION, null, -1), 5));
    }

    @Test public void urlsPathsAndBasicAuthCredentialsNeverLeakIntoLearningOrPrefixExtraction() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens(
                "https://user:pass@host.com/path http://alice@example.com/foo ftp://admin:secret@server.org/dir user:pass@host.com user:_pass@host.com user:@host.com https://medium.com/@author foo/bar/alice@example.com example.com/page#anchor https://a.b/c#anchor foo/bar/42alex ping @alice email bob@company.io #bangla ");
        for (String ok : new String[]{"@alice", "bob@company.io", "@company.io", "#bangla"}) assertTrue(ok, learned.contains(ok));
        for (String bad : new String[]{"pass@host.com", "@host.com", "alice@example.com", "@example.com", "secret@server.org", "@server.org", "@author", "#anchor", "42alex"}) assertFalse(bad, learned.contains(bad));
        for (String ap : new String[]{"https://user:pass@g", "user:pass@g", "user:_pass@g", "https://alice@g", "https://medium.com/@au", "https://example.com/page#anc", "foo/bar#tag", "foo/42"}) assertNull(ap, RamblerAtMentionStore.extractActivePrefix(ap));
        for (String pt : new String[]{"user:pass@host.com", "https://user:pass@host.com", "https://alice@example.com", "https://a.b/c#anchor", "foo/bar/42alex"}) assertNull(pt, RamblerAtMentionStore.extractPendingToken(pt));
    }

    @Test public void slashValidationManualPhoneNormalizationAndHex2FaBlockingWork() {
        for (String bad : new String[]{"/123", "/2026", "/99.5", "/plan.", "/plan-"}) assertFalse(RamblerAtMentionStore.isValidSlashCommand(bad));
        for (String ok : new String[]{"/plan", "/2fa", "/v37.1"}) assertTrue(RamblerAtMentionStore.isValidSlashCommand(ok));
        assertTrue(RamblerAtMentionStore.extractCompletedTokens("/123 /2026 ").isEmpty());
        assertEquals(Collections.singletonList("/plan"), RamblerAtMentionStore.extractAllTokens("run /plan."));
        for (String bad : new String[]{"01711223344.", "01711223344-", "+-8801712345678", "01711--223344", "+8801712345678."}) assertFalse(RamblerAtMentionStore.isValidManualNumericToken(bad));
        assertTrue(RamblerAtMentionStore.isValidManualNumericToken("+8801712345678"));
        assertEquals("+8801712345678", RamblerAtMentionStore.normalizeManualNumericToken("+880 1712-345678"));
        assertNull(RamblerAtMentionStore.normalizeManualNumericToken("+880 1712-345678."));
        assertEquals(Collections.singletonList("+8801712345678"), RamblerAtMentionStore.extractAllTokens("+880 1712-345678"));
        List<String> mixed = RamblerAtMentionStore.extractAllTokens("@alice, +880 1712-345678"); assertTrue(mixed.contains("@alice") && mixed.contains("+8801712345678"));
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("codes 9f8a2b 1a2b3c4d 0xdeadbeef 4829XY 7g4h9k 1234WXYZ 987654xyz ").isEmpty());
        assertNull(RamblerAtMentionStore.extractPendingToken("code 9f8a2b")); assertNull(RamblerAtMentionStore.extractPendingToken("otp 4829XY"));
        assertTrue(RamblerAtMentionStore.extractAutoLearnableTokens("9f8a2b@example.com ").contains("9f8a2b@example.com"));
        assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(null, "9f8a2b"));
    }

    @Test public void credentialStorageFailsClosedAndReplaceMethodsCommitSynchronously() {
        Context base = RuntimeEnvironment.getApplication();
        Context failingCtx = new ContextWrapper(base) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { throw new SecurityException("Simulated storage error"); }
        };
        assertFalse(RamblerAtMentionStore.isCredentialStorageAvailable(failingCtx));
        assertFalse(RamblerAtMentionStore.replaceEntries(failingCtx, Collections.singletonList(e("@alice", 1, 100L))));
        assertFalse(RamblerAtMentionStore.setPinned(failingCtx, "@alice", true));
        assertFalse(RamblerAtMentionStore.putSlashSnippet(failingCtx, "/sig", "Hello", false));
        assertFalse(RamblerSwiftKeyShortcutsStore.isCredentialStorageAvailable(failingCtx));
        assertFalse(RamblerSwiftKeyShortcutsStore.replaceShortcuts(failingCtx, Collections.singletonList(sc("!hi", "Hello"))));

        assertTrue(RamblerAtMentionStore.replaceEntries(base, Collections.singletonList(e("@sync", 3, 500L, true, null))));
        RamblerAtMentionStore.resetCacheForTesting(); List<RamblerAtMentionStore.Entry> entries = RamblerAtMentionStore.readEntries(base);
        assertEquals(1, entries.size()); assertEquals("@sync", entries.get(0).token); assertTrue(entries.get(0).pinned);
        assertTrue(RamblerSwiftKeyShortcutsStore.replaceShortcuts(base, Collections.singletonList(new RamblerSwiftKeyShortcutsStore.Shortcut("!pin", "Pinned", true))));
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting(); List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = RamblerSwiftKeyShortcutsStore.readShortcuts(base);
        assertEquals(1, shortcuts.size()); assertEquals("!pin", shortcuts.get(0).trigger); assertTrue(shortcuts.get(0).pinned);
    }

    @Test public void hashtagsSupportAsciiAndBengaliRejectInvalidAndHexColorsAndRespectPrefToggle() {
        List<String> learned = RamblerAtMentionStore.extractCompletedTokens("#bangla #বাংলা #ঢাকা2026 #Rambler_Bangla #facade #ai #123 #2026 #১২৩ #_ C# F# foo#bar ##heading https://example.com/page#anchor example.com/#anchor #a1b2c3 #ff00aa88 #00FF00 #CAFE0123 ");
        for (String ok : new String[]{"#bangla", "#বাংলা", "#ঢাকা2026", "#Rambler_Bangla", "#facade", "#ai"}) assertTrue(ok, learned.contains(ok));
        for (String bad : new String[]{"#123", "#2026", "#১২৩", "#_", "#bar", "#heading", "#anchor", "#a1b2c3", "#ff00aa88", "#00FF00", "#CAFE0123"}) assertFalse(bad, learned.contains(bad));
        RamblerAtMentionStore.ActivePrefix bareHash = reqPrefix("love #", RamblerAtMentionStore.PrefixKind.HASHTAG, "#", -1);
        RamblerAtMentionStore.ActivePrefix bnPrefix = reqPrefix("আমার #বাং", RamblerAtMentionStore.PrefixKind.HASHTAG, "#বাং", 4);
        for (String nullPfx : new String[]{"C#", "##head", "https://a.b/c#anc"}) assertNull(RamblerAtMentionStore.extractActivePrefix(nullPfx));
        assertEquals("#বাংলা", RamblerAtMentionStore.extractPendingToken("ভালোবাসি #বাংলা."));
        assertNull(RamblerAtMentionStore.extractPendingToken("#a1b2c3")); assertNull(RamblerAtMentionStore.extractPendingToken("#123"));

        Context ctx = RuntimeEnvironment.getApplication(); RamblerAtMentionStore.clearAll(ctx);
        assertTrue(RamblerAtMentionStore.isHashtagsEnabled(ctx)); assertEquals(2, RamblerAtMentionStore.recordTokensFromText(ctx, "#বাংলা #bangla "));
        assertEquals(Collections.singletonList("#বাংলা"), RamblerAtMentionStore.suggestForContext(ctx, bnPrefix, 5));
        assertTrue(RamblerAtMentionStore.setHashtagsEnabled(ctx, false)); assertFalse(RamblerAtMentionStore.isHashtagsEnabled(ctx));
        assertTrue(RamblerAtMentionStore.suggestForContext(ctx, bareHash, 5).isEmpty());
        assertEquals(1, RamblerAtMentionStore.recordTokensFromText(ctx, "@alice #ignoredTag "));
        assertTrue(RamblerAtMentionStore.setHashtagsEnabled(ctx, true));
        assertFalse(RamblerAtMentionStore.suggestForContext(ctx, bareHash, 10).contains("#ignoredTag"));
    }

    @Test public void pinningSlashSnippetsTsvV2AndMaxPinnedTrimProtectionWork() {
        Context ctx = RuntimeEnvironment.getApplication(); RamblerAtMentionStore.clearAll(ctx);
        RamblerAtMentionStore.Entry plain = e("@plain", 2, 1000L); assertFalse(plain.pinned); assertNull(plain.expansion);
        assertEquals("@plain\t2\t1000\n", RamblerAtMentionStore.serializeEntries(Collections.singletonList(plain)));
        RamblerAtMentionStore.recordToken(ctx, "@frequent", 5000L); RamblerAtMentionStore.recordToken(ctx, "@frequent", 5001L);
        RamblerAtMentionStore.recordToken(ctx, "@frequent", 5002L); RamblerAtMentionStore.recordToken(ctx, "@vip", 1000L);
        assertTrue(RamblerAtMentionStore.setPinned(ctx, "@vip", true)); assertFalse(RamblerAtMentionStore.setPinned(ctx, "@missing", true));
        assertEquals(Arrays.asList("@vip", "@frequent"), RamblerAtMentionStore.suggestForContext(ctx, RamblerAtMentionStore.extractActivePrefix("@"), 5));
        assertTrue(RamblerAtMentionStore.putSlashSnippet(ctx, "/bkash", "01712345678", true));
        assertTrue(RamblerAtMentionStore.putSlashSnippet(ctx, "/sig", "Line 1\nLine\t2\\end", false));
        assertFalse(RamblerAtMentionStore.putSlashSnippet(ctx, "/123", "bad", false)); assertFalse(RamblerAtMentionStore.putSlashSnippet(ctx, "noslash", "bad", false));
        RamblerAtMentionStore.resetCacheForTesting();
        assertEquals(Collections.singletonList("/bkash"), RamblerAtMentionStore.suggestForContext(ctx, RamblerAtMentionStore.extractActivePrefix("/bkash"), 5));
        String sigExp = null; for (RamblerAtMentionStore.Entry en : RamblerAtMentionStore.readEntries(ctx)) if ("/sig".equals(en.token)) sigExp = en.expansion;
        assertEquals("Line 1\nLine\t2\\end", sigExp);

        List<RamblerAtMentionStore.Entry> bulk = new ArrayList<>();
        for (int i = 0; i < RamblerAtMentionStore.MAX_PINNED; i++) bulk.add(e("@pin" + i, 1, 10L + i, true, null));
        for (int i = 0; i < RamblerAtMentionStore.MAX_ENTRIES; i++) bulk.add(e("@hot" + i, 500, 90000L + i));
        assertTrue(RamblerAtMentionStore.replaceEntries(ctx, bulk)); assertEquals(RamblerAtMentionStore.MAX_ENTRIES, RamblerAtMentionStore.countLearned(ctx));
        int pinned = 0; boolean hasHot249 = false;
        for (RamblerAtMentionStore.Entry en : RamblerAtMentionStore.readEntries(ctx)) { if (en.pinned) pinned++; if ("@hot249".equals(en.token)) hasHot249 = true; }
        assertEquals(RamblerAtMentionStore.MAX_PINNED, pinned); assertTrue(hasHot249); assertFalse(RamblerAtMentionStore.setPinned(ctx, "@hot249", true));
    }

    @Test public void dynamicSlashMacrosResolveOnlyInRuntimeEvaluateLiveAndNeverPolluteStore() {
        long t1 = 1796487540000L, t2 = t1 + 6 * 60 * 1000L;
        RamblerStripMacroResolver.Clock c1 = RamblerStripMacroResolver.fixedClock(t1, TimeZone.getTimeZone("UTC")), c2 = RamblerStripMacroResolver.fixedClock(t2, TimeZone.getTimeZone("UTC"));
        assertEquals("2026-12-05", RamblerStripMacroResolver.evaluateMacro("/date", c1));
        assertEquals("16:19", RamblerStripMacroResolver.evaluateMacro("/time", c1));
        assertEquals("2026-12-05 16:19", RamblerStripMacroResolver.evaluateMacro("/now", c1));
        assertEquals("\u09e8\u09e6\u09e8\u09ec-\u09e7\u09e8-\u09e6\u09eb", RamblerStripMacroResolver.evaluateMacro("/bdate", c1));
        assertEquals("Log 2026-12-05 16:19 (2026-12-05 16:19) {{keep}}", RamblerStripMacroResolver.expandPlaceholders("Log {{date}} {{time}} ({{now}}) {{keep}}", c1));

        List<RamblerAtMentionStore.Entry> storeEntries = Arrays.asList(e("/bkash", 2, 2000L, true, "01712345678"), e("/stamp", 1, 1000L, false, "At {{time}}"));
        assertEquals(Arrays.asList("/bkash", "/stamp"), RamblerAtMentionStore.suggest(storeEntries, RamblerAtMentionStore.extractActivePrefix("/"), 10));
        RamblerAtMentionStripRuntime.ResolvedCandidates resolved = RamblerAtMentionStripRuntime.resolveCandidatesPure(storeEntries, Collections.emptyList(), "/", "", 10, false, false, true, true, true, false, c1);
        assertNotNull(resolved); assertEquals(6, resolved.specs.size());
        RamblerAtMentionStripRuntime.CandidateSpec bkash = resolved.specs.get(0), stamp = resolved.specs.get(1);
        assertTrue(bkash.text.startsWith("/bkash \u2192 017") && bkash.text.endsWith("\u2026"));
        assertEquals("/bkash", bkash.tag.token); assertEquals("01712345678", bkash.tag.commitText); assertTrue(bkash.tag.pinned && bkash.deletable);
        assertEquals("At 16:19", stamp.tag.commitText); assertEquals("At 16:25 ", RamblerAtMentionStripRuntime.computeCommitText(stamp.tag, "", true, c2));

        RamblerAtMentionStripRuntime.CandidateSpec timeMacro = null;
        for (RamblerAtMentionStripRuntime.CandidateSpec s : resolved.specs) if ("/time".equals(s.tag.token)) { timeMacro = s; break; }
        assertNotNull(timeMacro); assertFalse(timeMacro.deletable); assertTrue(timeMacro.tag.isDynamicMacro);
        assertEquals("/time \u2192 16:19", timeMacro.text); assertEquals("16:25 ", RamblerAtMentionStripRuntime.computeCommitText(timeMacro.tag, "", true, c2));
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesPure(storeEntries, Collections.emptyList(), "/ti", "", 5, false, false, true, true, false, false, c1));

        Context ctx = RuntimeEnvironment.getApplication(); assertTrue(RamblerAtMentionStore.isMacrosEnabled(ctx));
        assertTrue(RamblerAtMentionStore.setMacrosEnabled(ctx, false)); assertFalse(RamblerAtMentionStore.isMacrosEnabled(ctx));
        assertTrue(RamblerAtMentionStore.setMacrosEnabled(ctx, true));
    }

    @Test public void stripRuntimeFailClosedPrivacyPhoneSplitAutoSpaceAndSelectAllGuardWork() {
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        assertTrue(RamblerAtMentionStripRuntime.isNoLearnSessionForTesting() && RamblerAtMentionStripRuntime.isNoSuggestSessionForTesting());
        RamblerAtMentionStripRuntime.onInputWindowHidden();
        assertTrue(RamblerAtMentionStripRuntime.isNoLearnSessionForTesting() && RamblerAtMentionStripRuntime.isNoSuggestSessionForTesting());
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(null)); assertTrue(RamblerAtMentionStripRuntime.shouldDisableSuggestions(null));

        EditorInfo pwd = editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0),
                incog = editor(null, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING),
                num = editor(null, InputType.TYPE_CLASS_NUMBER, 0), phone = editor(null, InputType.TYPE_CLASS_PHONE, 0),
                incogPhone = editor(null, InputType.TYPE_CLASS_PHONE, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING), norm = textEditor(null);
        for (EditorInfo ed : new EditorInfo[]{pwd, incog, num}) assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(ed) && RamblerAtMentionStripRuntime.shouldDisableSuggestions(ed));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(phone)); assertFalse(RamblerAtMentionStripRuntime.shouldDisableSuggestions(phone));
        assertTrue(RamblerAtMentionStripRuntime.isPhoneInputField(phone));
        assertTrue(RamblerAtMentionStripRuntime.shouldDisableLearning(incogPhone) && RamblerAtMentionStripRuntime.shouldDisableSuggestions(incogPhone));
        assertFalse(RamblerAtMentionStripRuntime.isPhoneInputField(incogPhone));
        assertFalse(RamblerAtMentionStripRuntime.shouldDisableLearning(norm) || RamblerAtMentionStripRuntime.shouldDisableSuggestions(norm));

        List<RamblerAtMentionStore.Entry> mixed = Arrays.asList(e("+8801712345678", 2, 3000L), e("11alex@example.com", 9, 5000L), e("@alice", 9, 5000L));
        RamblerAtMentionStripRuntime.ResolvedCandidates phoneRes = RamblerAtMentionStripRuntime.resolveCandidatesPure(mixed, Collections.emptyList(), "+88", "", 5, false, true, true, true, true, false, RamblerStripMacroResolver.SYSTEM_CLOCK);
        assertNotNull(phoneRes); assertEquals(1, phoneRes.specs.size()); assertEquals("+8801712345678", phoneRes.specs.get(0).text); assertTrue(phoneRes.specs.get(0).tag.noTrailingSpace);
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesPure(mixed, Collections.emptyList(), "11", "", 5, false, true, true, true, true, false, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertNull(RamblerAtMentionStripRuntime.resolveCandidatesPure(mixed, Collections.emptyList(), "/", "", 5, false, true, true, true, true, false, RamblerStripMacroResolver.SYSTEM_CLOCK));

        RamblerAtMentionStripRuntime.NativeMentionTag tag = RamblerAtMentionStripRuntime.NativeMentionTag.entry("@alice", false, false, false);
        assertEquals("@alice ", RamblerAtMentionStripRuntime.computeCommitText(tag, "", true, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertEquals("@alice", RamblerAtMentionStripRuntime.computeCommitText(tag, " tomorrow", true, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertEquals("@alice", RamblerAtMentionStripRuntime.computeCommitText(tag, ", thanks", true, RamblerStripMacroResolver.SYSTEM_CLOCK));
        assertEquals("@alice", RamblerAtMentionStripRuntime.computeCommitText(tag, "", false, RamblerStripMacroResolver.SYSTEM_CLOCK));

        RamblerAtMentionStripRuntime.trackPendingTokenForTesting("@wronguser", 10);
        assertTrue(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("", false));
        assertFalse(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("@wronguser", false));
        assertFalse(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("", true));
        RamblerAtMentionStripRuntime.onSelectionStateForPending(false); assertNull(RamblerAtMentionStripRuntime.pendingTokenForTesting());
        assertFalse(RamblerAtMentionStripRuntime.shouldFlushPendingOnEmptyBefore("", false));
    }

    @Test public void swiftKeyShortcutsHonorPunctuationBoundariesLongTokensSemicolonsAndPinning() {
        String trig32 = "a1234567890123456789012345678901";
        List<RamblerSwiftKeyShortcutsStore.Shortcut> shortcuts = Arrays.asList(
                sc("!email", "11alex@example.com"), sc("addr", "Dhaka, Bangladesh"),
                new RamblerSwiftKeyShortcutsStore.Shortcut("addr2", "Chittagong", true),
                new RamblerSwiftKeyShortcutsStore.Shortcut("addr1", "Sylhet", false), sc(trig32, "EXACT32"));
        Object[][] mCases = {{"(!email", 6, "11alex@example.com"}, {"hello,addr", 4, "Dhaka, Bangladesh"}, {"\u0986\u09ae\u09be\u09b0\u0964addr", 4, null}, {"wow!addr", 4, null}, {"(" + trig32, 32, "EXACT32"}, {"ad", -1, "Chittagong"}};
        for (Object[] c : mCases) {
            RamblerSwiftKeyShortcutsStore.ActiveMatch m = RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, (String) c[0], 5);
            assertNotNull((String) c[0], m);
            if ((Integer) c[1] >= 0) assertEquals(((Integer) c[1]).intValue(), m.deleteCount);
            if (c[2] != null) assertEquals(c[2], m.matches.get(0).expansion);
        }
        assertNull(RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxaddr", 5));
        assertNull(RamblerSwiftKeyShortcutsStore.matchBeforeCursor(shortcuts, "x" + trig32, 5));

        Context ctx = RuntimeEnvironment.getApplication(); RamblerSwiftKeyShortcutsStore.clearAll(ctx);
        assertEquals(2, RamblerSwiftKeyShortcutsStore.addFromFormattedInput(ctx, "!em = a@b.com; !ph -> 01712345678"));
        assertEquals(1, RamblerSwiftKeyShortcutsStore.addFromFormattedInput(ctx, "!sig = Hello; regards"));
        assertEquals(3, RamblerSwiftKeyShortcutsStore.countShortcuts(ctx)); assertTrue(RamblerSwiftKeyShortcutsStore.setPinned(ctx, "!em", true));
        String ser = RamblerSwiftKeyShortcutsStore.serialize(RamblerSwiftKeyShortcutsStore.readShortcuts(ctx));
        assertTrue(ser.contains("!em\ta@b.com\t1\n") && ser.contains("!ph\t01712345678\n") && ser.contains("!sig\tHello; regards\n"));
        List<RamblerSwiftKeyShortcutsStore.Shortcut> rt = RamblerSwiftKeyShortcutsStore.deserialize(ser);
        assertEquals(3, rt.size()); assertTrue(rt.get(0).pinned); assertFalse(rt.get(1).pinned);
    }
}
