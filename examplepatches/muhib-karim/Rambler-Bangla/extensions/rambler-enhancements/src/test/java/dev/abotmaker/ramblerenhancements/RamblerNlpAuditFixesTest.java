package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;

import com.akshaykadam.pixelboard.extension.rambler.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.lang.reflect.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerNlpAuditFixesTest {
    private Application app;

    @Before public void setUp() { app = RuntimeEnvironment.getApplication(); resetState(); }
    @After public void tearDown() { resetState(); }

    private void resetState() {
        RamblerTextPipeline.clearForTesting(); RamblerCustomInstructionRules.clearForTesting(); RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = false;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null); GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerSegmentLock.resetPin(); GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        if (app != null) app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void h1RegexSafetyBlocksCommentsFlagOptionalBypassDepthOverflowAndFixesTemplateValidation() {
        for (String p : new String[]{"(?x)(a +) +b", "(?x)foo", "(?ix)foo", "(?-i+x)foo", "(?x:a +)+", "(a?)+", "(a?){25}a{25}", "a?a?", "(?:.*a.*b.*c.*d.*)e", "(?:a+)(?:b+)(?:c+)"})
            assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier(p));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("(?x)(a +) +b", "X", true));
        for (String p : new String[]{"(?-x)foo", "(?i-x)foo", "(?-x:foo)", "\\Q(?x)\\E", "[(?x)]", "(?<x>foo)", "\\bfoo\\b", "(\\d{2})-(\\d{2})", "colou?r", "(?:foo)?", "(?:a+)-(?:b+)"})
            assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier(p));
        for (String p : new String[]{"(?-x)foo", "\\Q(?x)\\E", "[(?x)]"}) assertNull(RamblerRegexSafety.validateReplaceRulePattern(p, "bar", true));

        assertNull(RamblerRegexSafety.validateReplaceRulePattern("(?<word>foo)", "${word}", true));
        for (String badPat : new String[]{"\\Q(?<x>\\E", "[(?<x>)]", "\\(?<x>a\\)"}) assertNotNull(RamblerRegexSafety.validateReplaceRulePattern(badPat, "${x}", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("(?<=foo)bar", "${foo}", true));
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("(a)", "$100", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("(a)", "$9", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("a", "$1", true));
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("a", "$0", true));

        Matcher m = Pattern.compile("(a)").matcher("a"); assertTrue(m.find());
        StringBuilder exp = new StringBuilder();
        assertTrue(RamblerRegexSafety.appendBoundedReplacement(exp, m, "a", "$100", 64));
        assertEquals("a00", exp.toString());
    }

    @Test
    public void h1RegexSafetyAcceptsAtMostOnceOptionalGroupsWhileStillBlockingRedosBypasses() {
        for (String safe : new String[]{"\\d+(?:\\.\\d+)?", "(?:Mr|Mrs|Dr)?", "(\\d{2})-(\\d{2})(?:-(\\d{4}))?", "\\w+(?:ed)?", "([a-z]+)?",
                "(?:https?://)?(?:www\\.)?example\\.com", "(?:Mr|Mrs|Dr)?\\s+\\w+", "([a-z]+){0,1}"}) {
            assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier(safe));
            assertNull(RamblerRegexSafety.validateReplaceRulePattern(safe, "X", true));
        }
        for (String unsafe : new String[]{"(a?)+", "(a?a)+b", "(a?){25}a{25}", "((?:a)?)+", "((?:a)?a)+b", "(?:a(?:\\.\\d+)?)+",
                "a?a?", "(?x)(a +) +b", "(?:.*a.*b.*c.*d.*)e", "(?:\\.\\d+)+", "(?:Mr|Mrs|Dr)+", "\\w+(?:ed)*"}) {
            assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier(unsafe));
            assertNotNull(RamblerRegexSafety.validateReplaceRulePattern(unsafe, "X", true));
        }
    }

    @Test
    public void h2CodeSwitchModelChunkedLongClauseBoundsAndLockSafety() throws Exception {
        Class<?> cls = Class.forName("com.akshaykadam.pixelboard.extension.rambler.GboardRamblerCodeSwitchModel");
        Method preload = RamblerTestFixtures.declaredMethod(cls, "preload"); preload.invoke(null);
        Method decode = RamblerTestFixtures.declaredMethod(cls, "decodeClauseIsBangla", String[].class, boolean[].class, boolean[].class, boolean[].class);

        int len = 160; String[] words = new String[len], cyc = {"ami", "tumi", "bhalo", "achi"};
        boolean[] inEn = new boolean[len], inBn = new boolean[len], inColl = new boolean[len];
        for (int i = 0; i < len; i++) { words[i] = cyc[i % 4]; inBn[i] = true; }
        boolean[] dec = (boolean[]) decode.invoke(null, words, inEn, inBn, inColl);
        assertNotNull(dec); assertEquals(len, dec.length);
        for (int i = 128; i < len; i++) assertTrue(dec[i]);

        Method scoreConf = RamblerTestFixtures.declaredMethod(cls, "scoreTokenConfidence", String[].class, boolean[].class, boolean[].class, boolean[].class, int.class);
        for (int idx : new int[]{-1, 128, 159}) assertEquals(0f, ((Float) scoreConf.invoke(null, words, inEn, inBn, inColl, idx)).floatValue(), 0.0001f);

        Field snapF = RamblerTestFixtures.declaredField(cls, "snapshot"), loadF = RamblerTestFixtures.declaredField(cls, "loading"), failF = RamblerTestFixtures.declaredField(cls, "lastLoadFailureMs");
        Method loadQuietly = RamblerTestFixtures.declaredMethod(cls, "loadQuietlyIfNeeded");
        Object prevSnap = snapF.get(null); long prevFail = failF.getLong(null);
        try {
            snapF.set(null, null); failF.setLong(null, System.currentTimeMillis()); loadQuietly.invoke(null);
            assertFalse(loadF.getBoolean(null));
        } finally { snapF.set(null, prevSnap); failF.setLong(null, prevFail); loadF.setBoolean(null, false); }
    }

    private static final class FakeImeDef { public final String c; FakeImeDef(String c) { this.c = c; } }
    private static final class FakeImeEntry {
        private final FakeImeDef def; private final String variant;
        FakeImeEntry(String s, String v) { def = new FakeImeDef(s); variant = v; }
        public FakeImeDef g() { return def; } public String p() { return variant; }
    }
    private static final class FakeAgenticExt { Object K; public String w() { return "bn-BD"; } }

    @SuppressWarnings("unchecked")
    private static Set<String> loadEnglishSet() throws Exception {
        RamblerTestFixtures.declaredMethod(GboardRamblerScriptFix.class, "ensureDictionary").invoke(null);
        return (Set<String>) RamblerTestFixtures.declaredField(GboardRamblerScriptFix.class, "ENGLISH").get(null);
    }

    @Test
    public void h3FindActiveInputMethodEntryDoesNotPoisonCacheWhenInitiallyNull() throws Exception {
        boolean prev = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC; RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        try {
            Field layoutF = RamblerTestFixtures.declaredField(GboardRamblerScriptFix.class, "activeGboardLayout");
            FakeAgenticExt ext = new FakeAgenticExt(); ext.K = null;
            RamblerTextPipeline.syncActiveGboardKeyboard(ext); assertNull(layoutF.get(null));
            ext.K = new FakeImeEntry("ime_bengali_bangladesh", "bn_BD");
            RamblerTextPipeline.syncActiveGboardKeyboard(ext);
            String layout = (String) layoutF.get(null);
            assertNotNull(layout); assertTrue(layout.contains("ime_bengali_bangladesh")); assertEquals(1, GboardRamblerScriptFix.currentLayout3());
        } finally { RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prev; }
    }

    @Test
    public void m4BanglaItnFusedHundredsOverflowDecimalBoundaryAndNewlineClockGuards() {
        for (String[] p : new String[][]{
                {"দেড়শো পঞ্চাশ টাকা", "দেড়শো পঞ্চাশ টাকা"}, {"আড়াইশো পঞ্চাশ টাকা", "আড়াইশো পঞ্চাশ টাকা"},
                {"দেড়শো পঞ্চাশ পার্সেন্ট", "দেড়শো পঞ্চাশ পার্সেন্ট"}, {"পাঁচশো পঞ্চাশ টাকা", "৫৫০ টাকা"},
                {"পাঁচশো পঞ্চাশ পার্সেন্ট", "৫৫০%"}, {"দেড়শো টাকা", "১৫০ টাকা"},
                {"শূন্য দশমিক দুই পাঁচa", "০.২ পাঁচa"}, {"তিন দশমিক এক চার.৫", "৩.১ চার.৫"}, {"শূন্য দশমিক দুই পাঁচ", "০.২৫"},
                {"সাড়ে\nপাঁচটায় আসব", "সাড়ে\nপাঁচটায় আসব"}, {"সাড়ে পাঁচ\nটায় আসব", "সাড়ে পাঁচ\nটায় আসব"},
                {"এখন নয়টা\tবাজে", "এখন ৯টা বাজে"}, {"সকাল নয়টা\tপনেরো", "সকাল ৯:১৫"}, {"একুশে ফেব্রুয়ারি", "২১শে ফেব্রুয়ারি"}
        }) assertEquals(p[1], GboardRamblerBanglaITN.normalize(p[0]));
    }

    @Test
    public void m5NormalizerEmDashUppercaseGuardSuffixProtectionAndNfcNuktaLoanJoin() throws Exception {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        for (String[] p : new String[][]{{"বাংলা—I am here", "বাংলা—I am here"}, {"বাংলা—O really", "বাংলা—O really"},
                {"বাংলা-I am here", "বাংলা-I am here"}, {"সব-i", "সবই"}, {"বাংলা-o", "বাংলা-ও"}})
            assertEquals(p[1], GboardRamblerBanglaNormalizer.normalize(p[0], false));
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.singletonList("বুযে"));
        assertEquals("বাংলা-বুযে", GboardRamblerBanglaNormalizer.normalize("বাংলা-বুযে", false));

        Method tryJoin = RamblerTestFixtures.declaredMethod(GboardRamblerBanglaNormalizer.class, "tryJoinBanglaOnlyLoanCaseSuffix", String.class, String.class);
        String nfcEnjoy = Normalizer.normalize("এনজয়", Normalizer.Form.NFC);
        assertEquals('\u09bc', nfcEnjoy.charAt(nfcEnjoy.length() - 1));
        assertEquals(nfcEnjoy + "\u09c7\u09b0", tryJoin.invoke(null, nfcEnjoy, "এর"));
        assertEquals(nfcEnjoy + "\u09c7", tryJoin.invoke(null, nfcEnjoy, "এ"));
    }

    @Test
    public void m3AndM6SegmentLockVolatileEdIndexAndAlphanumCodeSpanProtection() throws Exception {
        assertTrue(Modifier.isVolatile(GboardRamblerSegmentLock.class.getDeclaredField("sEdIndex").getModifiers()));
        loadEnglishSet(); GboardRamblerSegmentLock.setPin(1);
        String out = GboardRamblerSegmentLock.process("ami v40 GPT4 dekhi");
        assertTrue(out.contains("v40") && out.contains("GPT4") && out.contains("দেখি"));
    }

    @Test
    public void m7CustomInstructionRulesRawJsonCacheAndInvalidation() {
        RamblerCustomInstructionRules.Rule r1 = new RamblerCustomInstructionRules.Rule("r1", "Chat", "Keep it casual", Collections.singletonList("com.example.chat"), false);
        assertTrue(RamblerCustomInstructionRules.upsertRule(app, r1));
        List<RamblerCustomInstructionRules.Rule> read1 = RamblerCustomInstructionRules.readRules(app);
        assertSame(read1, RamblerCustomInstructionRules.readRules(app)); assertEquals(1, read1.size());
        RamblerTestFixtures.assertThrows(UnsupportedOperationException.class, () -> read1.add(r1));

        RamblerCustomInstructionRules.Rule r2 = new RamblerCustomInstructionRules.Rule("r2", "Mail", "Formal tone", Collections.singletonList("com.example.mail"), false);
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app); assertNotNull(prefs);
        prefs.edit().putString(RamblerCustomInstructionRules.PREF_KEY_RULES_JSON, RamblerCustomInstructionRules.serializeRulesJson(Arrays.asList(r1, r2))).commit();
        List<RamblerCustomInstructionRules.Rule> read3 = RamblerCustomInstructionRules.readRules(app);
        assertNotSame(read1, read3); assertEquals(2, read3.size());
        assertTrue(RamblerCustomInstructionRules.deleteRule(app, "r1")); assertEquals(1, RamblerCustomInstructionRules.readRules(app).size());

        RamblerCustomInstructionRules.LocaleRule lr1 = new RamblerCustomInstructionRules.LocaleRule("bn-BD", "Use Bangla Academy spelling", true);
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(app, lr1, null));
        List<RamblerCustomInstructionRules.LocaleRule> lr1List = RamblerCustomInstructionRules.readLocaleRules(app);
        assertSame(lr1List, RamblerCustomInstructionRules.readLocaleRules(app)); assertEquals(1, lr1List.size());
        RamblerTestFixtures.assertThrows(UnsupportedOperationException.class, () -> lr1List.add(lr1));
        assertTrue(RamblerCustomInstructionRules.deleteLocaleRule(app, "bn-BD"));
        assertEquals(0, RamblerCustomInstructionRules.readLocaleRules(app).size());
    }

    @Test
    public void l1HistoryIdsRemainUniqueAtRingBufferCap() {
        for (int i = 0; i < RamblerTextPipeline.MAX_HISTORY_ENTRIES + 5; i++)
            assertTrue(RamblerDictationHistoryStore.recordHistory(app, "com.example.app", "Entry #" + i, 1_700_000_000_000L));
        List<RamblerTextPipeline.HistoryEntry> entries = RamblerDictationHistoryStore.readHistory(app);
        assertEquals(RamblerTextPipeline.MAX_HISTORY_ENTRIES, entries.size());
        Set<String> ids = new HashSet<>();
        for (RamblerTextPipeline.HistoryEntry e : entries) assertTrue(ids.add(e.id));
        assertEquals(RamblerTextPipeline.MAX_HISTORY_ENTRIES, ids.size());
        assertTrue(RamblerDictationHistoryStore.deleteHistoryEntry(app, entries.get(0).id));
        assertEquals(RamblerTextPipeline.MAX_HISTORY_ENTRIES - 1, RamblerDictationHistoryStore.readHistory(app).size());
    }

    @Test
    public void l2EnglishG2pAnchorsHardNgPositionAndKeyboardEy() throws Exception {
        Set<String> english = loadEnglishSet();
        String fg = GboardRamblerEnglishG2P.transliterate("fingerings", english);
        assertNotNull(fg);
        assertTrue(fg.startsWith("ফিংগ") || fg.startsWith("ফিঙ্গ"));
        assertTrue(fg.endsWith("িংস"));
        assertFalse(fg.endsWith("ংগস") || fg.endsWith("ঙ্গস") || fg.endsWith("গস"));
        assertEquals("কিবোরড", GboardRamblerEnglishG2P.transliterate("keyboard", english));
    }

    @Test
    public void l3SpokenCommandsNeverMatchAcrossNewlines() {
        for (String[] p : new String[][]{
                {"hello new\nline world", "hello new\nline world"}, {"hello new\nparagraph world", "hello new\nparagraph world"},
                {"hello delete\nlast word", "hello delete\nlast word"}, {"আমি নতুন\nলাইন লিখব", "আমি নতুন\nলাইন লিখব"},
                {"hello new line world", "hello\nworld"}, {"hello new\tline world", "hello\nworld"}, {"first\nnew line second", "first\n\nsecond"}
        }) assertEquals(p[1], GboardRamblerSpokenCommands.apply(p[0], true, true));
    }
}
