package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaITN;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerEnglishG2P;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSegmentLock;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSpokenCommands;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Unit tests for the v40 comprehensive NLP &amp; runtime audit fixes (H1-H5, M3-M7, L1-L5).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerNlpAuditFixesTest {

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        resetState();
    }

    @After
    public void tearDown() {
        resetState();
    }

    private void resetState() {
        RamblerTextPipeline.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = false;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerSegmentLock.resetPin();
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        if (app != null) {
            app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                    .edit().clear().commit();
        }
    }

    // ---- H1: RamblerRegexSafety ----

    @Test
    public void h1RegexSafetyBlocksCommentsFlagOptionalBypassDepthOverflowAndFixesTemplateValidation() {
        // 1. Inline COMMENTS (?x) flag rejected, while disabling (?-x) / literal forms pass
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?x)(a +) +b"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?x)foo"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?ix)foo"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?-i+x)foo"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?x:a +)+"));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("(?x)(a +) +b", "X", true));

        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?-x)foo"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?i-x)foo"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?-x:foo)"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("\\Q(?x)\\E"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("[(?x)]"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?<x>foo)"));
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("(?-x)foo", "bar", true));
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("\\Q(?x)\\E", "bar", true));
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("[(?x)]", "bar", true));

        // 2. Optional '?' is var-len & risk-quantified
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(a?)+"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(a?){25}a{25}"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("a?a?"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("\\bfoo\\b"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(\\d{2})-(\\d{2})"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("colou?r"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?:foo)?"));

        // 3. Unbounded quantifiers capped across ALL group depths
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?:.*a.*b.*c.*d.*)e"));
        assertTrue(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?:a+)(?:b+)(?:c+)"));
        assertFalse(RamblerRegexSafety.hasUnsafeRegexQuantifier("(?:a+)-(?:b+)"));

        // 4. Save-time ${name} named-group check ignores \Q...\E, [...], escaped \(, lookbehinds
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("(?<word>foo)", "${word}", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("\\Q(?<x>\\E", "${x}", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("[(?<x>)]", "${x}", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("\\(?<x>a\\)", "${x}", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("(?<=foo)bar", "${foo}", true));

        // 5. Save-time $digits matches runtime appendBoundedReplacement ($100 valid when group 1 exists)
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("(a)", "$100", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("(a)", "$9", true));
        assertNotNull(RamblerRegexSafety.validateReplaceRulePattern("a", "$1", true));
        assertNull(RamblerRegexSafety.validateReplaceRulePattern("a", "$0", true));

        Matcher matcher = Pattern.compile("(a)").matcher("a");
        assertTrue(matcher.find());
        StringBuilder expanded = new StringBuilder();
        assertTrue(RamblerRegexSafety.appendBoundedReplacement(expanded, matcher, "a", "$100", 64));
        assertEquals("a00", expanded.toString());
    }

    @Test
    public void h1RegexSafetyAcceptsAtMostOnceOptionalGroupsWhileStillBlockingRedosBypasses() {
        // Legitimate safe optional-group rules must pass both quantifier scan and full validation
        String[] safeOptionalGroupPatterns = new String[]{
                "\\d+(?:\\.\\d+)?",
                "(?:Mr|Mrs|Dr)?",
                "(\\d{2})-(\\d{2})(?:-(\\d{4}))?",
                "\\w+(?:ed)?",
                "([a-z]+)?",
                "(?:https?://)?(?:www\\.)?example\\.com",
                "(?:Mr|Mrs|Dr)?\\s+\\w+",
                "([a-z]+){0,1}"
        };
        for (String safe : safeOptionalGroupPatterns) {
            assertFalse("Expected safe optional-group regex to be allowed: " + safe,
                    RamblerRegexSafety.hasUnsafeRegexQuantifier(safe));
            assertNull("Expected validateReplaceRulePattern to accept: " + safe,
                    RamblerRegexSafety.validateReplaceRulePattern(safe, "X", true));
        }

        // ReDoS bypasses (inner '?' under repeating outer quantifier, nested optional inside '+',
        // scalar 'a?a?', inline '(?x)', excessive unbounded quantifiers, repeating group adjacency)
        // must remain blocked
        String[] unsafePatterns = new String[]{
                "(a?)+",
                "(a?a)+b",
                "(a?){25}a{25}",
                "((?:a)?)+",
                "((?:a)?a)+b",
                "(?:a(?:\\.\\d+)?)+",
                "a?a?",
                "(?x)(a +) +b",
                "(?:.*a.*b.*c.*d.*)e",
                "(?:\\.\\d+)+",
                "(?:Mr|Mrs|Dr)+",
                "\\w+(?:ed)*"
        };
        for (String unsafe : unsafePatterns) {
            assertTrue("Expected ReDoS pattern to be rejected: " + unsafe,
                    RamblerRegexSafety.hasUnsafeRegexQuantifier(unsafe));
            assertNotNull("Expected validateReplaceRulePattern to reject: " + unsafe,
                    RamblerRegexSafety.validateReplaceRulePattern(unsafe, "X", true));
        }
    }

    // ---- H2: GboardRamblerCodeSwitchModel ----

    @Test
    public void h2CodeSwitchModelChunkedLongClauseBoundsAndLockSafety() throws Exception {
        Class<?> cls = Class.forName(
                "com.akshaykadam.pixelboard.extension.rambler.GboardRamblerCodeSwitchModel");
        Method preload = cls.getDeclaredMethod("preload");
        preload.setAccessible(true);
        preload.invoke(null);

        Method decode = cls.getDeclaredMethod(
                "decodeClauseIsBangla",
                String[].class, boolean[].class, boolean[].class, boolean[].class);
        decode.setAccessible(true);

        // 160 tokens (> MAX_CLAUSE_TOKENS = 128): tail tokens 128..159 must be decoded as BN
        int len = 160;
        String[] words = new String[len];
        boolean[] inEn = new boolean[len];
        boolean[] inBn = new boolean[len];
        boolean[] inColl = new boolean[len];
        String[] bnCycle = {"ami", "tumi", "bhalo", "achi"};
        for (int i = 0; i < len; i++) {
            words[i] = bnCycle[i % bnCycle.length];
            inEn[i] = false;
            inBn[i] = true;
            inColl[i] = false;
        }
        boolean[] decoded = (boolean[]) decode.invoke(null, words, inEn, inBn, inColl);
        assertNotNull(decoded);
        assertEquals(len, decoded.length);
        for (int i = 128; i < len; i++) {
            assertTrue("Tail Bangla token at index " + i + " must not default to false/EN", decoded[i]);
        }

        // scoreTokenConfidence must guard idx < 0 and idx >= MAX_CLAUSE_TOKENS cleanly
        Method scoreConf = cls.getDeclaredMethod(
                "scoreTokenConfidence",
                String[].class, boolean[].class, boolean[].class, boolean[].class, int.class);
        scoreConf.setAccessible(true);
        assertEquals(0f, ((Float) scoreConf.invoke(null, words, inEn, inBn, inColl, -1)).floatValue(), 0.0001f);
        assertEquals(0f, ((Float) scoreConf.invoke(null, words, inEn, inBn, inColl, 128)).floatValue(), 0.0001f);
        assertEquals(0f, ((Float) scoreConf.invoke(null, words, inEn, inBn, inColl, 159)).floatValue(), 0.0001f);

        // loadQuietlyIfNeeded during cooldown must NEVER wedge loading=true
        Field snapshotField = cls.getDeclaredField("snapshot");
        snapshotField.setAccessible(true);
        Field loadingField = cls.getDeclaredField("loading");
        loadingField.setAccessible(true);
        Field failMsField = cls.getDeclaredField("lastLoadFailureMs");
        failMsField.setAccessible(true);
        Method loadQuietly = cls.getDeclaredMethod("loadQuietlyIfNeeded");
        loadQuietly.setAccessible(true);

        Object prevSnap = snapshotField.get(null);
        long prevFail = failMsField.getLong(null);
        try {
            snapshotField.set(null, null);
            failMsField.setLong(null, System.currentTimeMillis());
            loadQuietly.invoke(null);
            assertFalse("loading flag must not wedge true during retry cooldown", loadingField.getBoolean(null));
        } finally {
            snapshotField.set(null, prevSnap);
            failMsField.setLong(null, prevFail);
            loadingField.setBoolean(null, false);
        }
    }

    // ---- H3: RamblerTextPipeline.findActiveInputMethodEntry ----

    private static final class FakeImeDef {
        public final String c;

        FakeImeDef(String c) {
            this.c = c;
        }
    }

    private static final class FakeImeEntry {
        private final FakeImeDef def;
        private final String variant;

        FakeImeEntry(String stringId, String variant) {
            this.def = new FakeImeDef(stringId);
            this.variant = variant;
        }

        public FakeImeDef g() {
            return def;
        }

        public String p() {
            return variant;
        }
    }

    private static final class FakeAgenticExt {
        @SuppressWarnings("unused")
        Object K;

        public String w() {
            return "bn-BD";
        }
    }

    @SuppressWarnings("unchecked")
    private static Set<String> loadEnglishSet() throws Exception {
        Method ensure = GboardRamblerScriptFix.class.getDeclaredMethod("ensureDictionary");
        ensure.setAccessible(true);
        ensure.invoke(null);
        Field englishField = GboardRamblerScriptFix.class.getDeclaredField("ENGLISH");
        englishField.setAccessible(true);
        return (Set<String>) englishField.get(null);
    }

    private static String readActiveGboardLayout() throws Exception {
        Field layoutField = GboardRamblerScriptFix.class.getDeclaredField("activeGboardLayout");
        layoutField.setAccessible(true);
        return (String) layoutField.get(null);
    }

    @Test
    public void h3FindActiveInputMethodEntryDoesNotPoisonCacheWhenInitiallyNull() throws Exception {
        boolean prevPhonetic = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        try {
            FakeAgenticExt ext = new FakeAgenticExt();
            ext.K = null;

            // Early call before Gboard populates K: must not permanently cache null
            RamblerTextPipeline.syncActiveGboardKeyboard(ext);
            assertNull(readActiveGboardLayout());

            // Later call once Gboard populates InputMethodEntry: must detect Pure Bangla layout
            ext.K = new FakeImeEntry("ime_bengali_bangladesh", "bn_BD");
            RamblerTextPipeline.syncActiveGboardKeyboard(ext);
            String layout = readActiveGboardLayout();
            assertNotNull(layout);
            assertTrue(layout.contains("ime_bengali_bangladesh"));
            assertEquals(1, GboardRamblerScriptFix.currentLayout3());
        } finally {
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevPhonetic;
        }
    }

    // ---- M4: GboardRamblerBanglaITN ----

    @Test
    public void m4BanglaItnFusedHundredsOverflowDecimalBoundaryAndNewlineClockGuards() {
        // Fused fractional hundreds (150/250) must NOT sum with a following small number
        assertEquals("দেড়শো পঞ্চাশ টাকা", GboardRamblerBanglaITN.normalize("দেড়শো পঞ্চাশ টাকা"));
        assertEquals("আড়াইশো পঞ্চাশ টাকা", GboardRamblerBanglaITN.normalize("আড়াইশো পঞ্চাশ টাকা"));
        assertEquals("দেড়শো পঞ্চাশ পার্সেন্ট", GboardRamblerBanglaITN.normalize("দেড়শো পঞ্চাশ পার্সেন্ট"));

        // Exact hundred compounds & standalone fused hundreds still work
        assertEquals("৫৫০ টাকা", GboardRamblerBanglaITN.normalize("পাঁচশো পঞ্চাশ টাকা"));
        assertEquals("৫৫০%", GboardRamblerBanglaITN.normalize("পাঁচশো পঞ্চাশ পার্সেন্ট"));
        assertEquals("১৫০ টাকা", GboardRamblerBanglaITN.normalize("দেড়শো টাকা"));

        // Decimal right-boundary guard for fractional digits k=1..3
        assertEquals("০.২ পাঁচa", GboardRamblerBanglaITN.normalize("শূন্য দশমিক দুই পাঁচa"));
        assertEquals("৩.১ চার.৫", GboardRamblerBanglaITN.normalize("তিন দশমিক এক চার.৫"));
        assertEquals("০.২৫", GboardRamblerBanglaITN.normalize("শূন্য দশমিক দুই পাঁচ"));

        // Fractional clock must not cross newline, and tab-separated clock works
        assertEquals("সাড়ে\nপাঁচটায় আসব", GboardRamblerBanglaITN.normalize("সাড়ে\nপাঁচটায় আসব"));
        assertEquals("সাড়ে পাঁচ\nটায় আসব", GboardRamblerBanglaITN.normalize("সাড়ে পাঁচ\nটায় আসব"));
        assertEquals("এখন ৯টা বাজে", GboardRamblerBanglaITN.normalize("এখন নয়টা\tবাজে"));
        assertEquals("সকাল ৯:১৫", GboardRamblerBanglaITN.normalize("সকাল নয়টা\tপনেরো"));

        // Calendar dates still work (single regex pass)
        assertEquals("২১শে ফেব্রুয়ারি", GboardRamblerBanglaITN.normalize("একুশে ফেব্রুয়ারি"));
    }

    // ---- M5: GboardRamblerBanglaNormalizer ----

    @Test
    public void m5NormalizerEmDashUppercaseGuardSuffixProtectionAndNfcNuktaLoanJoin() throws Exception {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();

        // Em-dash + uppercase Latin pronouns must NOT convert to Bengali enclitics
        assertEquals("বাংলা—I am here", GboardRamblerBanglaNormalizer.normalize("বাংলা—I am here", false));
        assertEquals("বাংলা—O really", GboardRamblerBanglaNormalizer.normalize("বাংলা—O really", false));
        assertEquals("বাংলা-I am here", GboardRamblerBanglaNormalizer.normalize("বাংলা-I am here", false));

        // Lowercase hyphenated stray Latin enclitics still repair cleanly
        assertEquals("সবই", GboardRamblerBanglaNormalizer.normalize("সব-i", false));
        assertEquals("বাংলা-ও", GboardRamblerBanglaNormalizer.normalize("বাংলা-o", false));

        // User dictionary word as hyphenated Bengali suffix is protected from lexicon spell-overwrite
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.singletonList("বুযে"));
        assertEquals("বাংলা-বুযে", GboardRamblerBanglaNormalizer.normalize("বাংলা-বুযে", false));

        // NFC nukta-final loanwords (য় decomposes to য + \u09bc under NFC) join case suffixes
        Method tryJoin = GboardRamblerBanglaNormalizer.class.getDeclaredMethod(
                "tryJoinBanglaOnlyLoanCaseSuffix", String.class, String.class);
        tryJoin.setAccessible(true);
        String nfcEnjoy = Normalizer.normalize("এনজয়", Normalizer.Form.NFC);
        assertEquals('\u09bc', nfcEnjoy.charAt(nfcEnjoy.length() - 1));
        assertEquals(nfcEnjoy + "\u09c7\u09b0", tryJoin.invoke(null, nfcEnjoy, "এর"));
        assertEquals(nfcEnjoy + "\u09c7", tryJoin.invoke(null, nfcEnjoy, "এ"));
    }

    // ---- M3 & M6: GboardRamblerSegmentLock ----

    @Test
    public void m3AndM6SegmentLockVolatileEdIndexAndAlphanumCodeSpanProtection() throws Exception {
        Field edIndexField = GboardRamblerSegmentLock.class.getDeclaredField("sEdIndex");
        assertTrue("sEdIndex must be volatile", Modifier.isVolatile(edIndexField.getModifiers()));

        loadEnglishSet();
        GboardRamblerSegmentLock.setPin(1); // PIN_BN
        String out = GboardRamblerSegmentLock.process("ami v40 GPT4 dekhi");
        assertTrue("Expected v40 preserved verbatim: " + out, out.contains("v40"));
        assertTrue("Expected GPT4 preserved verbatim: " + out, out.contains("GPT4"));
        assertTrue("Expected Bengali conversion for non-code words: " + out, out.contains("দেখি"));
    }

    // ---- M7: RamblerCustomInstructionRules cache & invalidation ----

    @Test
    public void m7CustomInstructionRulesRawJsonCacheAndInvalidation() {
        RamblerCustomInstructionRules.Rule r1 = new RamblerCustomInstructionRules.Rule(
                "r1", "Chat", "Keep it casual", Collections.singletonList("com.example.chat"), false);
        assertTrue(RamblerCustomInstructionRules.upsertRule(app, r1));

        List<RamblerCustomInstructionRules.Rule> read1 = RamblerCustomInstructionRules.readRules(app);
        List<RamblerCustomInstructionRules.Rule> read2 = RamblerCustomInstructionRules.readRules(app);
        assertSame("Repeated reads with unchanged JSON must return cached immutable list", read1, read2);
        assertEquals(1, read1.size());
        try {
            read1.add(r1);
            fail("Cached rules list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Direct SharedPreferences update (e.g. restore) invalidates cache via raw JSON key
        RamblerCustomInstructionRules.Rule r2 = new RamblerCustomInstructionRules.Rule(
                "r2", "Mail", "Formal tone", Collections.singletonList("com.example.mail"), false);
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app);
        assertNotNull(prefs);
        prefs.edit()
                .putString(
                        RamblerCustomInstructionRules.PREF_KEY_RULES_JSON,
                        RamblerCustomInstructionRules.serializeRulesJson(Arrays.asList(r1, r2)))
                .commit();
        List<RamblerCustomInstructionRules.Rule> read3 = RamblerCustomInstructionRules.readRules(app);
        assertNotSame(read1, read3);
        assertEquals(2, read3.size());
        assertTrue(RamblerCustomInstructionRules.deleteRule(app, "r1"));
        assertEquals(1, RamblerCustomInstructionRules.readRules(app).size());

        // Same caching & invalidation behavior for LocaleRules
        RamblerCustomInstructionRules.LocaleRule lr1 =
                new RamblerCustomInstructionRules.LocaleRule("bn-BD", "Use Bangla Academy spelling", true);
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(app, lr1, null));
        List<RamblerCustomInstructionRules.LocaleRule> lrRead1 =
                RamblerCustomInstructionRules.readLocaleRules(app);
        List<RamblerCustomInstructionRules.LocaleRule> lrRead2 =
                RamblerCustomInstructionRules.readLocaleRules(app);
        assertSame("Repeated locale rule reads must hit raw-JSON cache", lrRead1, lrRead2);
        assertEquals(1, lrRead1.size());
        try {
            lrRead1.add(lr1);
            fail("Cached locale rules list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertTrue(RamblerCustomInstructionRules.deleteLocaleRule(app, "bn-BD"));
        assertEquals(0, RamblerCustomInstructionRules.readLocaleRules(app).size());
    }

    // ---- L1: RamblerDictationHistoryStore ----

    @Test
    public void l1HistoryIdsRemainUniqueAtRingBufferCap() {
        long sameTs = 1_700_000_000_000L;
        for (int i = 0; i < RamblerTextPipeline.MAX_HISTORY_ENTRIES + 5; i++) {
            assertTrue(RamblerDictationHistoryStore.recordHistory(
                    app, "com.example.app", "Entry #" + i, sameTs));
        }
        List<RamblerTextPipeline.HistoryEntry> entries = RamblerDictationHistoryStore.readHistory(app);
        assertEquals(RamblerTextPipeline.MAX_HISTORY_ENTRIES, entries.size());

        Set<String> uniqueIds = new HashSet<String>();
        for (RamblerTextPipeline.HistoryEntry entry : entries) {
            assertTrue("Duplicate history ID detected: " + entry.id, uniqueIds.add(entry.id));
        }
        assertEquals(RamblerTextPipeline.MAX_HISTORY_ENTRIES, uniqueIds.size());

        // Deleting a single entry by ID must remove exactly 1 entry
        String targetId = entries.get(0).id;
        assertTrue(RamblerDictationHistoryStore.deleteHistoryEntry(app, targetId));
        assertEquals(RamblerTextPipeline.MAX_HISTORY_ENTRIES - 1,
                RamblerDictationHistoryStore.readHistory(app).size());
    }

    // ---- L2: GboardRamblerEnglishG2P ----

    @Test
    public void l2EnglishG2pAnchorsHardNgPositionAndKeyboardEy() throws Exception {
        Set<String> english = loadEnglishSet();
        String fingerings = GboardRamblerEnglishG2P.transliterate("fingerings", english);
        assertNotNull(fingerings);
        assertTrue("First 'ng' in fingerings must keep hard গ: " + fingerings,
                fingerings.startsWith("ফিংগ") || fingerings.startsWith("ফিঙ্গ"));
        assertTrue("Trailing '-ings' must end with িংস without extra গ: " + fingerings,
                fingerings.endsWith("িংস"));
        assertFalse("Trailing '-ings' must NOT gain extra hard গ: " + fingerings,
                fingerings.endsWith("ংগস") || fingerings.endsWith("ঙ্গস") || fingerings.endsWith("গস"));

        assertEquals("কিবোরড",
                GboardRamblerEnglishG2P.transliterate("keyboard", english));
    }

    // ---- L3: GboardRamblerSpokenCommands ----

    @Test
    public void l3SpokenCommandsNeverMatchAcrossNewlines() {
        assertEquals("hello new\nline world",
                GboardRamblerSpokenCommands.apply("hello new\nline world", true, true));
        assertEquals("hello new\nparagraph world",
                GboardRamblerSpokenCommands.apply("hello new\nparagraph world", true, true));
        assertEquals("hello delete\nlast word",
                GboardRamblerSpokenCommands.apply("hello delete\nlast word", true, true));
        assertEquals("আমি নতুন\nলাইন লিখব",
                GboardRamblerSpokenCommands.apply("আমি নতুন\nলাইন লিখব", true, true));

        // Same-line space and tab commands still apply normally
        assertEquals("hello\nworld",
                GboardRamblerSpokenCommands.apply("hello new line world", true, true));
        assertEquals("hello\nworld",
                GboardRamblerSpokenCommands.apply("hello new\tline world", true, true));
        assertEquals("first\n\nsecond",
                GboardRamblerSpokenCommands.apply("first\nnew line second", true, true));
    }
}
