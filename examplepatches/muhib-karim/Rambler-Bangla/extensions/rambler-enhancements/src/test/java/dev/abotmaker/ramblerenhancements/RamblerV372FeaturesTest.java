package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.UserManager;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaITN;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPunctuation;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSegmentLock;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSpokenCommands;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowUserManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Comprehensive Robolectric/JUnit verification suite for all Rambler Bangla v37.2.0 features:
 * Playground {@code traceTransform}, Fix &amp; Learn {@code wholeWord}, Pure Bangla Voice
 * Send/Search ordering, Bangla ITN, Spoken Edit Commands, Auto-Punctuation idempotency,
 * semver/IPv4/numeric-clitics/Dari, modern BD loanwords, Insights 2.0, Backup/Restore v37.2.0
 * and import caps, Direct Boot CE-only storage guards, and Settings deduplication invariants.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerV372FeaturesTest {

    @After
    public void tearDown() {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) {
            ShadowUserManager shadowUm = Shadows.shadowOf(um);
            shadowUm.setUserUnlocked(true);
        }
        RamblerTextPipeline.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerSegmentLock.resetPin();
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        GboardRamblerBanglaNormalizer.setAutoPunctuator(null);
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = false;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = false;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = false;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = false;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = false;
        app.getSharedPreferences(
                RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE)
                .edit().clear().commit();
    }

    @Test
    public void playgroundTraceTransformIsSideEffectFreeAndTracesAllStages() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerTextPipeline.clearHistory(app);
        RamblerDictationStats.resetStats(app);

        int convertedBefore = GboardRamblerScriptFixSettings.getConvertedCount(app);
        RamblerTextPipeline.PipelineTrace trace = RamblerTextPipeline.traceTransform(
                app,
                "Ami 500tk bkash korbo নতুন লাইন ধন্যবাদ",
                1,
                true,
                "com.whatsapp",
                false);

        assertNotNull(trace);
        assertFalse("Playground trace must record pipeline steps", trace.steps.isEmpty());
        assertTrue("Final text must convert numeric clitic", trace.finalText.contains("৫০০ টাকা"));
        assertTrue("Final text must convert modern loanword bkash", trace.finalText.contains("বিকাশ"));
        assertTrue("Final text must apply spoken newline command", trace.finalText.contains("\n"));
        assertTrue("Effective prompt preview should be non-empty", !trace.effectivePromptPreview.isEmpty());
        assertTrue("Total latency must be non-negative", trace.totalLatencyUs >= 0L);

        // Strictly side-effect-free: no history, no stats, no conversion counter bumps
        assertEquals(0, RamblerTextPipeline.readHistory(app).size());
        assertTrue(RamblerDictationStats.readSnapshot(app).isEmpty());
        assertEquals(convertedBefore, GboardRamblerScriptFixSettings.getConvertedCount(app));

        // Layout 3 (English) pass-through trace preserves input cleanly
        RamblerTextPipeline.PipelineTrace enTrace = GboardRamblerScriptFix.traceVoice(
                "Please ship version 37.2.0 today.", 3, true);
        assertEquals("Please ship version 37.2.0 today.", enTrace.finalText);
        assertFalse(enTrace.steps.isEmpty());
    }

    @Test
    public void fixAndLearnWholeWordPreventsSubstringCorruptionAndPersists() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerTextPipeline.writeReplaceRules(app, Collections.<RamblerTextPipeline.ReplaceRule>emptyList());

        List<String> chips = RamblerFixAndLearnDialog.tokenizeForChips("আমি বাংলায়, কথা বলি।");
        assertEquals(4, chips.size());
        assertEquals("বাংলায়", chips.get(1));
        assertEquals("বলি", chips.get(3));

        RamblerTextPipeline.ReplaceRule learned = RamblerFixAndLearnDialog.upsertLearnedReplaceRule(
                app, "car", "auto", null);
        assertTrue("Fix & Learn rules must default to wholeWord=true", learned.wholeWord);

        // Updating the same find+scope must deduplicate instead of adding a second rule
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(app, "CAR", "sedan", null);
        List<RamblerTextPipeline.ReplaceRule> stored = RamblerTextPipeline.readReplaceRules(app);
        assertEquals(1, stored.size());
        assertEquals("sedan", stored.get(0).replace);
        assertTrue(stored.get(0).wholeWord);

        // Verify persistence round-trip after clearing in-memory caches
        RamblerTextPipeline.clearForTesting();
        List<RamblerTextPipeline.ReplaceRule> reloaded = RamblerTextPipeline.readReplaceRules(app);
        assertEquals(1, reloaded.size());
        assertTrue("wholeWord must survive JSON persistence round-trip", reloaded.get(0).wholeWord);

        // Whole-word match must replace standalone "car" while leaving "carpet" and "scar" intact
        String replaced = RamblerTextPipeline.applyReplaceRules(
                "My car drove past a carpet and a scar.", null, reloaded);
        assertEquals("My sedan drove past a carpet and a scar.", replaced);

        // Substring mode (wholeWord=false) still works when explicitly opted in
        RamblerTextPipeline.ReplaceRule subRule = new RamblerTextPipeline.ReplaceRule(
                "r_sub", "foo", "bar", false, false, false, Collections.<String>emptyList(), true);
        assertEquals("bar baz barbar", RamblerTextPipeline.applyReplaceRules(
                "foo baz foofoo", null, Collections.singletonList(subRule)));
    }

    @Test
    public void pureBanglaVoiceSendAndSearchOrderingStripsEnglishAndBanglaTriggersCleanly() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerEnhancementsSettings.writeVoiceSendEnabled(app, true);
        RamblerEnhancementsSettings.writeVoiceSearchEnabled(app, true);
        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, false);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        GboardRamblerScriptFix.jvmLayoutKind = 1;

        final List<Integer> dispatchedActions = new ArrayList<Integer>();
        RamblerTextPipeline.setActionDispatcherForTesting(new RamblerTextPipeline.ActionDispatcher() {
            @Override
            public void dispatch(Object pcn, int imeAction) {
                dispatchedActions.add(Integer.valueOf(imeAction));
            }
        });

        // 1. SEND field: English trigger stripped BEFORE Pure Bangla transliteration
        EditorInfo sendInfo = new EditorInfo();
        sendInfo.packageName = "com.whatsapp";
        sendInfo.inputType = InputType.TYPE_CLASS_TEXT;
        sendInfo.imeOptions = EditorInfo.IME_ACTION_SEND;
        RamblerTextPipeline.onExtensionActivate(null, sendInfo);

        String committedSendEn = RamblerTextPipeline.processCommitText(
                new Object(), "আমি এখন বাসায় যাচ্ছি, hit send.");
        assertFalse("English trigger must not be transliterated into হিট সেন্ড: " + committedSendEn,
                committedSendEn.contains("হিট"));
        assertFalse(committedSendEn.toLowerCase().contains("hit send"));
        assertTrue(committedSendEn.contains("আমি এখন বাসায় যাচ্ছি"));
        assertEquals(1, dispatchedActions.size());
        assertEquals(Integer.valueOf(EditorInfo.IME_ACTION_SEND), dispatchedActions.get(0));

        // 2. SEND field: Built-in Bengali trigger ("পাঠিয়ে দাও") stripped and dispatched
        dispatchedActions.clear();
        String committedSendBn = RamblerTextPipeline.processCommitText(
                new Object(), "আমি এখন বাসায় যাচ্ছি পাঠিয়ে দাও");
        assertFalse(committedSendBn.contains("পাঠিয়ে দাও"));
        assertTrue(committedSendBn.contains("আমি এখন বাসায় যাচ্ছি"));
        assertEquals(1, dispatchedActions.size());
        assertEquals(Integer.valueOf(EditorInfo.IME_ACTION_SEND), dispatchedActions.get(0));

        // 3. SEARCH field: English & Bengali search triggers stripped and IME_ACTION_SEARCH dispatched
        EditorInfo searchInfo = new EditorInfo();
        searchInfo.packageName = "com.android.chrome";
        searchInfo.inputType = InputType.TYPE_CLASS_TEXT;
        searchInfo.imeOptions = EditorInfo.IME_ACTION_SEARCH;
        RamblerTextPipeline.onExtensionActivate(null, searchInfo);

        dispatchedActions.clear();
        String committedSearchEn = RamblerTextPipeline.processCommitText(
                new Object(), "বাংলাদেশের রাজধানী hit search");
        assertFalse("English search trigger must not transliterate: " + committedSearchEn,
                committedSearchEn.contains("হিট"));
        assertTrue(committedSearchEn.contains("বাংলাদেশের রাজধানী"));
        assertEquals(1, dispatchedActions.size());
        assertEquals(Integer.valueOf(EditorInfo.IME_ACTION_SEARCH), dispatchedActions.get(0));

        dispatchedActions.clear();
        String committedSearchBn = RamblerTextPipeline.processCommitText(
                new Object(), "আজকের আবহাওয়া খুঁজে দাও");
        assertFalse(committedSearchBn.contains("খুঁজে দাও"));
        assertTrue(committedSearchBn.contains("আজকের আবহাওয়া"));
        assertEquals(1, dispatchedActions.size());
        assertEquals(Integer.valueOf(EditorInfo.IME_ACTION_SEARCH), dispatchedActions.get(0));
    }

    @Test
    public void banglaItnNormalizesClockCurrencyOtpAndPreservesProseIdempotently() {
        // Fractional clock times (Bangla & ASCII digits)
        assertEquals("সকালে ৫:৩০টায় দেখা হবে।", GboardRamblerBanglaITN.normalize("সকালে সাড়ে পাঁচটায় দেখা হবে।", true));
        assertEquals("সকালে 5:30টায় দেখা হবে।", GboardRamblerBanglaITN.normalize("সকালে সাড়ে পাঁচটায় দেখা হবে।", false));
        assertEquals("মিটিং ৩:১৫টায় শুরু।", GboardRamblerBanglaITN.normalize("মিটিং সোয়া তিনটায় শুরু।", true));
        assertEquals("ট্রেন ৫:৪৫টায় ছাড়বে।", GboardRamblerBanglaITN.normalize("ট্রেন পৌনে ছয়টায় ছাড়বে।", true));
        assertEquals("দুপুর ১:৩০টায় খাবার।", GboardRamblerBanglaITN.normalize("দুপুর দেড়টায় খাবার।", true));
        assertEquals("বিকেল ২:৩০টায় আসব।", GboardRamblerBanglaITN.normalize("বিকেল আড়াইটায় আসব।", true));

        // Spoken currency
        assertEquals("দাম ৫০০ টাকা।", GboardRamblerBanglaITN.normalize("দাম পাঁচশো টাকা।", true));
        assertEquals("বিল ২৫০০ টাকা।", GboardRamblerBanglaITN.normalize("বিল দুই হাজার পাঁচশো টাকা।", true));
        assertEquals("ভাড়া ১৫০০ টাকা।", GboardRamblerBanglaITN.normalize("ভাড়া দেড় হাজার টাকা।", true));
        assertEquals("বাজেট ১০০০০০ টাকা।", GboardRamblerBanglaITN.normalize("বাজেট এক লাখ টাকা।", true));

        // Spoken phone / OTP digit runs (>= 5 digits) with ডাবল / ট্রিপল repeaters
        assertEquals("কোড ০১৭১২।", GboardRamblerBanglaITN.normalize("কোড জিরো ওয়ান সেভেন ওয়ান টু।", true));
        assertEquals("নম্বর ০১৯৫৫০০০।", GboardRamblerBanglaITN.normalize("নম্বর জিরো ওয়ান নাইন ডাবল ফাইভ ট্রিপল জিরো।", true));

        // Zero-FP prose guards
        String[] guards = new String[] {
                "দোকানদার একশো টাকা ফেরত দিল।",
                "দাম দুই টাকা কমিয়ে নিলাম।",
                "সে হাজার হাজার টাকা খরচ করেছে।",
                "দুই এক হাজার টাকা লাগতে পারে।",
                "দয়া করে একটু অপেক্ষা করো।"
        };
        for (String g : guards) {
            assertEquals("ITN must not alter prose guard: " + g, g, GboardRamblerBanglaITN.normalize(g, true));
        }

        // Strict idempotency f(f(x)) == f(x)
        String once = GboardRamblerBanglaITN.normalize("সকালে সাড়ে পাঁচটায় দুই হাজার পাঁচশো টাকা এবং জিরো ওয়ান সেভেন ওয়ান টু।", true);
        assertEquals(once, GboardRamblerBanglaITN.normalize(once, true));
    }

    @Test
    public void spokenEditCommandsHandleBreaksDeleteLastWordAliasesAndProseGuards() {
        assertEquals("আমি আসছি\nতুমি থেকো।",
                GboardRamblerSpokenCommands.apply("আমি আসছি নতুন লাইন তুমি থেকো।", true));
        assertEquals("প্রথম অংশ।\n\nদ্বিতীয় অংশ।",
                GboardRamblerSpokenCommands.apply("প্রথম অংশ। নতুন প্যারাগ্রাফ দ্বিতীয় অংশ।", true));
        assertEquals("আমি আজ অফিসে যাব।",
                GboardRamblerSpokenCommands.apply("আমি আজ ভুল শেষ শব্দ মুছো অফিসে যাব।", true));
        assertEquals("Hello\nworld",
                GboardRamblerSpokenCommands.apply("Hello new line world", false));
        assertEquals("Hello world",
                GboardRamblerSpokenCommands.apply("Hello wrong delete last word world", false));

        // Bangla aliases disabled leaves Bengali commands untouched while English still works
        assertEquals("আমি আসছি নতুন লাইন তুমি থেকো।",
                GboardRamblerSpokenCommands.apply("আমি আসছি নতুন লাইন তুমি থেকো।", false));

        // Prose guards prevent false positives
        assertEquals("একটা নতুন লাইন লিখব।",
                GboardRamblerSpokenCommands.apply("একটা নতুন লাইন লিখব।", true));
        assertEquals("add a new line here",
                GboardRamblerSpokenCommands.apply("add a new line here", true));
        assertEquals("আমি সকালে দাড়ি কাটতে যাব।",
                GboardRamblerSpokenCommands.apply("আমি সকালে দাড়ি কাটতে যাব।", true));

        // Idempotency
        String once = GboardRamblerSpokenCommands.apply("প্রথম কথা শেষ। নতুন অনুচ্ছেদ দ্বিতীয় কথা।", true);
        assertEquals(once, GboardRamblerSpokenCommands.apply(once, true));
    }

    @Test
    public void autoPunctuationIsIdempotentAndRespectsSmartDariOffModes() {
        GboardRamblerPunctuation.preload();
        assertTrue("RBPN v1 auto-punctuation model must load", GboardRamblerPunctuation.isLoaded());

        String stmt = "আমি আজ সকালে অফিসে গিয়েছিলাম";
        String smartStmt = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                stmt, GboardRamblerPunctuation.MODE_SMART, true);
        assertTrue("Smart mode must add terminal dari: " + smartStmt, smartStmt.endsWith("।"));
        assertEquals("Auto-punctuation must be strictly idempotent",
                smartStmt,
                GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                        smartStmt, GboardRamblerPunctuation.MODE_SMART, true));

        String question = "তুমি আজ কখন বাড়ি ফিরবে";
        String smartQ = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                question, GboardRamblerPunctuation.MODE_SMART, true);
        assertTrue("Smart mode must detect Bengali question mark: " + smartQ, smartQ.endsWith("?"));
        assertEquals(smartQ, GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                smartQ, GboardRamblerPunctuation.MODE_SMART, true));

        String dariOut = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                stmt, GboardRamblerPunctuation.MODE_DARI_ONLY, true);
        assertTrue("Dari-only mode must add terminal dari", dariOut.endsWith("।"));
        assertFalse("Dari-only mode must not insert commas", dariOut.contains(","));
        assertFalse("Dari-only mode must not insert question marks", dariOut.contains("?"));

        // Off mode / disabled flag / already punctuated / short phrase / URL stay untouched
        assertEquals(stmt, GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                stmt, GboardRamblerPunctuation.MODE_OFF, true));
        assertEquals(stmt, GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                stmt, GboardRamblerPunctuation.MODE_SMART, false));
        assertEquals("ধন্যবাদ", GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                "ধন্যবাদ", GboardRamblerPunctuation.MODE_SMART, true));
        assertEquals("লিংক https://example.org দেখো", GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                "লিংক https://example.org দেখো", GboardRamblerPunctuation.MODE_SMART, true));
    }

    @Test
    public void semverIpv4NumericCliticsAndSentenceEndDariWorkCleanly() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);

        // Semver & IPv4 stay ASCII in Pure Bangla mode
        String netOut = GboardRamblerScriptFix.processVoice(
                "ভার্সন 37.2.0 এবং সার্ভার 192.168.1.1 ও 10.0.0.1 চালু আছে।");
        assertTrue("Semver 37.2.0 must stay ASCII: " + netOut, netOut.contains("37.2.0"));
        assertTrue("IPv4 192.168.1.1 must stay ASCII: " + netOut, netOut.contains("192.168.1.1"));
        assertTrue("IPv4 10.0.0.1 must stay ASCII: " + netOut, netOut.contains("10.0.0.1"));

        // Bangla numeric clitics expand cleanly
        String cliticOut = GboardRamblerScriptFix.processVoice(
                "মোট 5jon এসেছে, খরচ 500tk, সময় 3ghonta 15minit।");
        assertTrue("5jon -> ৫ জন: " + cliticOut, cliticOut.contains("৫ জন"));
        assertTrue("500tk -> ৫০০ টাকা: " + cliticOut, cliticOut.contains("৫০০ টাকা"));
        assertTrue("3ghonta -> ৩ ঘণ্টা: " + cliticOut, cliticOut.contains("৩ ঘণ্টা"));
        assertTrue("15minit -> ১৫ মিনিট: " + cliticOut, cliticOut.contains("১৫ মিনিট"));

        // Sentence-ending Bengali digits convert '.' -> '।', while numbered lists stay '.'
        assertEquals("মোট বিল হয়েছে ৫০০।", GboardRamblerScriptFix.processVoice("মোট বিল হয়েছে ৫০০."));
        assertEquals("১. প্রথম কাজ। ২. দ্বিতীয় কাজ।",
                GboardRamblerScriptFix.processVoice("১. প্রথম কাজ। ২. দ্বিতীয় কাজ।"));
    }

    @Test
    public void modernBangladeshiAndTechLoanwordsTransliterateAccurately() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);

        String[][] pairs = new String[][] {
                {"bkash", "বিকাশ"},
                {"nagad", "নগদ"},
                {"foodpanda", "ফুডপান্ডা"},
                {"daraz", "দারাজ"},
                {"chaldal", "চালডাল"},
                {"rokomari", "রকমারি"},
                {"grameenphone", "গ্রামীণফোন"},
                {"whatsapp", "হোয়াটসঅ্যাপ"},
                {"chatgpt", "চ্যাটজিপিটি"},
                {"gemini", "জেমিনি"},
                {"claude", "ক্লড"},
                {"kubernetes", "কুবারনেটিস"},
                {"typescript", "টাইপস্ক্রিপ্ট"}
        };
        for (String[] pair : pairs) {
            String out = GboardRamblerScriptFix.processVoice("আমি আজকে " + pair[0] + " ব্যবহার করেছি।");
            assertTrue("Expected " + pair[0] + " -> " + pair[1] + ", got: " + out, out.contains(pair[1]));
            assertFalse("ASCII token should be converted: " + out, out.toLowerCase().contains(pair[0]));
        }
    }

    @Test
    public void insights2TracksRolling7DayBucketsAndModeBreakdown() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDictationStats.resetStats(app);

        final long dayMs = 24L * 60L * 60L * 1000L;
        // Fixed UTC anchor: 2026-06-15 12:00:00 UTC
        final long baseWallMs = 1781524800000L;
        final long[] nowWall = new long[] {baseWallMs - 10L * dayMs};
        final long[] nowElapsed = new long[] {10_000L};

        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return nowElapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return nowWall[0];
            }
        });

        // Old commit (10 days ago) should be pruned once window advances to today
        RamblerDictationStats.onVoiceStart();
        nowElapsed[0] += 3_000L;
        RamblerDictationStats.onListeningStop();
        nowElapsed[0] += 400L;
        RamblerDictationStats.onDictationCommitted(app, "আমি আগে লিখেছিলাম", RamblerDictationStats.MODE_PURE_BN);

        // Day -2: Pure Bangla (4 words)
        nowWall[0] = baseWallMs - 2L * dayMs;
        RamblerDictationStats.onVoiceStart();
        nowElapsed[0] += 4_000L;
        RamblerDictationStats.onListeningStop();
        nowElapsed[0] += 300L;
        RamblerDictationStats.onDictationCommitted(app, "আমি আজ সকালে এসেছি", RamblerDictationStats.MODE_PURE_BN);

        // Day 0 (today): Mixed (5 words) + English (3 words)
        nowWall[0] = baseWallMs;
        RamblerDictationStats.onVoiceStart();
        nowElapsed[0] += 5_000L;
        RamblerDictationStats.onListeningStop();
        nowElapsed[0] += 350L;
        RamblerDictationStats.onDictationCommitted(app, "আমি new dark mode test", RamblerDictationStats.MODE_MIXED);

        nowWall[0] = baseWallMs + 5_000L;
        RamblerDictationStats.onVoiceStart();
        nowElapsed[0] += 2_000L;
        RamblerDictationStats.onListeningStop();
        nowElapsed[0] += 250L;
        RamblerDictationStats.onDictationCommitted(app, "Ship version now", RamblerDictationStats.MODE_EN);

        RamblerDictationStats.StatsSnapshot snap = RamblerDictationStats.readSnapshot(app);
        assertEquals(15L, snap.totalWords);
        assertEquals(4L, snap.totalSessions);
        assertEquals(7L, snap.pureBnWords);
        assertEquals(5L, snap.mixedWords);
        assertEquals(3L, snap.enWords);
        assertEquals(15L, snap.totalModeWords());

        // 7-day rolling window excludes the 10-day-old commit (4 + 5 + 3 = 12 words)
        long[] last7 = snap.last7DaysWords(baseWallMs + 5_000L);
        assertEquals(RamblerDictationStats.ROLLING_WINDOW_DAYS, last7.length);
        assertEquals(12L, snap.last7DaysTotalWords(baseWallMs + 5_000L));
        assertEquals(8L, last7[6]); // today = 5 + 3
        assertEquals(4L, last7[4]); // 2 days ago = 4

        // JSON serialization round-trip preserves Insights 2.0 fields
        RamblerDictationStats.StatsSnapshot reparsed =
                RamblerDictationStats.parseJson(RamblerDictationStats.serializeJson(snap));
        assertEquals(snap.pureBnWords, reparsed.pureBnWords);
        assertEquals(snap.mixedWords, reparsed.mixedWords);
        assertEquals(snap.enWords, reparsed.enWords);
        assertEquals(snap.dailyWords, reparsed.dailyWords);
    }

    @Test
    public void backupAndRestoreV372RoundTripsNewSettingsAndEnforcesHardCaps() throws Exception {
        Application app = RuntimeEnvironment.getApplication();

        // Configure non-default v37.2.0 settings
        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, false);
        RamblerEnhancementsSettings.writeAutoPunctuationMode(
                app, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY);
        RamblerEnhancementsSettings.writeBanglaItnEnabled(app, false);
        RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(app, false);
        RamblerEnhancementsSettings.writeSpokenEditBanglaAliases(app, false);
        RamblerTextPipeline.ReplaceRule wwRule = new RamblerTextPipeline.ReplaceRule(
                "r_ww", "api", "API", false, false, true, Collections.<String>emptyList(), true);
        RamblerTextPipeline.writeReplaceRules(app, Collections.singletonList(wwRule));

        String exported = RamblerBackupManager.exportJson(app);
        assertTrue("Exported backup must not be empty", exported.length() > 100);

        // Mutate settings to defaults before restoring
        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, true);
        RamblerEnhancementsSettings.writeAutoPunctuationMode(
                app, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART);
        RamblerEnhancementsSettings.writeBanglaItnEnabled(app, true);
        RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(app, true);
        RamblerEnhancementsSettings.writeSpokenEditBanglaAliases(app, true);
        RamblerTextPipeline.writeReplaceRules(app, Collections.<RamblerTextPipeline.ReplaceRule>emptyList());

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
        assertTrue("Backup restore must succeed: " + res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readAutoPunctuationEnabled(app));
        assertEquals(RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY,
                RamblerEnhancementsSettings.readAutoPunctuationMode(app));
        assertFalse(RamblerEnhancementsSettings.readBanglaItnEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readSpokenEditCommandsEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readSpokenEditBanglaAliases(app));
        List<RamblerTextPipeline.ReplaceRule> restoredRules = RamblerTextPipeline.readReplaceRules(app);
        assertEquals(1, restoredRules.size());
        assertTrue("Restored ReplaceRule must keep wholeWord=true", restoredRules.get(0).wholeWord);

        // Cap enforcement: > MAX_IMPORT_RULES replace rules & > MAX_IMPORT_SNIPPETS snippets are capped
        JSONObject cappedPayload = new JSONObject();
        cappedPayload.put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION);
        JSONArray tooManyRules = new JSONArray();
        for (int i = 0; i < RamblerBackupManager.MAX_IMPORT_RULES + 35; i++) {
            JSONObject r = new JSONObject();
            r.put("id", "cap_r_" + i);
            r.put("find", "word" + i);
            r.put("replace", "fixed" + i);
            r.put("wholeWord", true);
            r.put("enabled", true);
            tooManyRules.put(r);
        }
        JSONArray tooManySnippets = new JSONArray();
        for (int i = 0; i < RamblerBackupManager.MAX_IMPORT_SNIPPETS + 25; i++) {
            JSONObject s = new JSONObject();
            s.put("id", "cap_s_" + i);
            s.put("trigger", "trig" + i);
            s.put("expansion", "exp" + i);
            s.put("enabled", true);
            tooManySnippets.put(s);
        }
        cappedPayload.put("replaceRules", tooManyRules);
        cappedPayload.put("snippets", tooManySnippets);

        RamblerBackupManager.ImportResult capRes = RamblerBackupManager.importJson(app, cappedPayload.toString());
        assertTrue("Capped import should succeed safely: " + capRes.message, capRes.success);
        assertEquals(RamblerBackupManager.MAX_IMPORT_RULES, RamblerTextPipeline.readReplaceRules(app).size());
        assertEquals(RamblerBackupManager.MAX_IMPORT_SNIPPETS, RamblerTextPipeline.readSnippets(app).size());

        // Hard size ceiling (> 5 MB) & unrecognized schemaVersion rejected cleanly
        StringBuilder oversized = new StringBuilder(RamblerBackupManager.MAX_BACKUP_JSON_BYTES + 128);
        oversized.append("{\"schemaVersion\":1,\"pad\":\"");
        for (int i = 0; i < RamblerBackupManager.MAX_BACKUP_JSON_BYTES + 32; i++) {
            oversized.append('a');
        }
        oversized.append("\"}");
        assertFalse(RamblerBackupManager.importJson(app, oversized.toString()).success);
        assertFalse(RamblerBackupManager.importJson(app, "{\"schemaVersion\":99}").success);
    }

    @Test
    public void directBootCredentialOnlyStorageFailsClosedWhileLocked() {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        assertNotNull(um);
        ShadowUserManager shadowUm = Shadows.shadowOf(um);

        // Unlocked initially -> CE storage accessible
        shadowUm.setUserUnlocked(true);
        assertTrue(RamblerEnhancementsSettings.isCredentialStorageUnlocked(app));
        assertNotNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app));

        // Direct Boot locked -> CE-only prefs return null and backup refuses DE fallback
        shadowUm.setUserUnlocked(false);
        assertFalse(RamblerEnhancementsSettings.isCredentialStorageUnlocked(app));
        assertNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app));
        assertEquals("{}", RamblerBackupManager.exportJson(app));
        RamblerBackupManager.ImportResult lockedImport =
                RamblerBackupManager.importJson(app, "{\"schemaVersion\":1}");
        assertFalse("Backup import must fail closed when credential storage is locked", lockedImport.success);

        // Also fail closed for explicit device-protected storage contexts
        shadowUm.setUserUnlocked(true);
        Context deCtx = new ContextWrapper(app) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public boolean isDeviceProtectedStorage() {
                return true;
            }
        };
        assertNull("DE context must never satisfy preferencesCredentialOnlyOrNull",
                RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(deCtx));
    }

    @Test
    public void settingsDeduplicationAndPreferenceKeyInvariantsHold() {
        List<RamblerHiddenFlagOverrideRuntime.Entry> all = RamblerHiddenFlagOverrideRuntime.entries();
        assertEquals(8, all.size());
        Set<String> seenNames = new HashSet<String>();
        for (RamblerHiddenFlagOverrideRuntime.Entry entry : all) {
            assertTrue("Duplicate hidden flag entry: " + entry.flagName, seenNames.add(entry.flagName));
        }

        // voiceEntries() must exclude keyboard/clipboard flags and deduplicated auto_parallel_retry
        List<RamblerHiddenFlagOverrideRuntime.Entry> voice = RamblerHiddenFlagOverrideRuntime.voiceEntries();
        assertEquals(5, voice.size());
        for (RamblerHiddenFlagOverrideRuntime.Entry entry : voice) {
            assertFalse("Quick-paste flag belongs in Patches, not Voice UI",
                    "enable_system_clipboard_direct_paste_for_quick_paste".equals(entry.flagName));
            assertFalse("Native email completion belongs in Patches, not Voice UI",
                    "enable_email_provider_completion".equals(entry.flagName));
            assertFalse("Auto parallel retry must be deduplicated into Session & reliability",
                    "agentic_dictation_enable_auto_parallel_retry".equals(entry.flagName));
        }

        // Single source of truth: v37.2.0 preference keys match 1:1 between settings classes
        assertEquals(
                RamblerEnhancementsSettings.PREF_KEY_AUTO_PUNCTUATION_ENABLED,
                GboardRamblerScriptFixSettings.PREF_KEY_AUTO_PUNCTUATION_ENABLED);
        assertEquals(
                RamblerEnhancementsSettings.PREF_KEY_AUTO_PUNCTUATION_MODE,
                GboardRamblerScriptFixSettings.PREF_KEY_AUTO_PUNCTUATION_MODE);
        assertEquals(
                RamblerEnhancementsSettings.PREF_KEY_BANGLA_ITN_ENABLED,
                GboardRamblerScriptFixSettings.PREF_KEY_BANGLA_ITN);
        assertEquals(
                RamblerEnhancementsSettings.PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED,
                GboardRamblerScriptFixSettings.PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED);
        assertEquals(
                RamblerEnhancementsSettings.PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES,
                GboardRamblerScriptFixSettings.PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES);
    }

    @Test
    public void ramblerAutoStopSharesGboardPatchesStoreAndRoundTripsInBackup() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        android.content.SharedPreferences shared = app.getSharedPreferences(
                RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);
        shared.edit().clear().commit();

        assertEquals(0, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        assertFalse(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, -1));
        assertFalse(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 60));

        assertTrue(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 5));
        assertEquals(5, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        assertEquals(
                5,
                shared.getInt(RamblerEnhancementsSettings.PREF_KEY_RAMBLER_AUTO_STOP_SECONDS, 0));

        String exported = RamblerBackupManager.exportJson(app);
        JSONObject exportedJson = new JSONObject(exported);
        assertEquals(5, exportedJson.getJSONObject("behavior").getInt("ramblerAutoStopSeconds"));

        assertTrue(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 0));
        assertEquals(0, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
        assertTrue(res.success);
        assertEquals(5, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));

        // Direct Boot locked: fails closed
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        Shadows.shadowOf(um).setUserUnlocked(false);
        assertEquals(0, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        assertFalse(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 3));
    }

    @Test
    public void ramblerHubRemovesOverlappingBackupUpdatesAndPlaygroundDuplicatesAndAutoClosesStripTrampoline() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = true;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;

        // 1. Hub must not show static Maintenance / Backup / App updates duplicates
        RamblerEnhancementsActivity hub = org.robolectric.Robolectric.buildActivity(
                RamblerEnhancementsActivity.class).setup().get();
        String hubText = collectAllText(hub.findViewById(android.R.id.content));
        assertTrue(hubText.contains("Live Dictation Playground"));
        assertTrue(hubText.contains("Voice actions, spoken snippets & replace"));
        assertFalse("Hub must not duplicate Backup & restore", hubText.contains("Backup & restore (.json)"));
        assertFalse("Hub must not show static App updates row", hubText.contains("Maintenance"));

        // 2. Bangla section must not duplicate Live Dictation Playground
        android.content.Intent banglaIntent = new android.content.Intent(
                app, RamblerEnhancementsActivity.class);
        banglaIntent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_BANGLA);
        RamblerEnhancementsActivity bangla = org.robolectric.Robolectric.buildActivity(
                RamblerEnhancementsActivity.class, banglaIntent).setup().get();
        String banglaText = collectAllText(bangla.findViewById(android.R.id.content));
        assertTrue(banglaText.contains("Active Bangla layers"));
        assertFalse(
                "Bangla section must not duplicate Live Dictation Playground",
                banglaText.contains("Live Dictation Playground"));

        // 3. Dictation & reliability section pairs Rambler auto-stop beside Max dictation duration
        android.content.Intent behaviorIntent = new android.content.Intent(
                app, RamblerEnhancementsActivity.class);
        behaviorIntent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        RamblerEnhancementsActivity behavior = org.robolectric.Robolectric.buildActivity(
                RamblerEnhancementsActivity.class, behaviorIntent).setup().get();
        String behaviorText = collectAllText(behavior.findViewById(android.R.id.content));
        assertTrue(behaviorText.contains("Max dictation duration"));
        assertTrue(behaviorText.contains("Rambler auto-stop (silence timeout)"));

        // 4. Personalized Strip trampoline auto-finishes when the Strip Manager dialog closes
        android.content.Intent stripIntent = new android.content.Intent(
                app, RamblerEnhancementsActivity.class);
        stripIntent.putExtra(
                RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP);
        stripIntent.putExtra(RamblerEnhancementsActivity.EXTRA_OPEN_MANAGER, true);
        RamblerEnhancementsActivity stripActivity = org.robolectric.Robolectric.buildActivity(
                RamblerEnhancementsActivity.class, stripIntent).setup().get();
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        android.app.AlertDialog dialog = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("Strip Manager dialog must auto-open", dialog);
        assertFalse(stripActivity.isFinishing());
        dialog.dismiss();
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertTrue(
                "Trampoline activity must auto-finish when Strip Manager dialog closes",
                stripActivity.isFinishing());
    }

    private static String collectAllText(android.view.View root) {
        if (root == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        collectAllTextInto(root, sb);
        return sb.toString();
    }

    private static void collectAllTextInto(android.view.View view, StringBuilder out) {
        if (view instanceof android.widget.TextView) {
            CharSequence text = ((android.widget.TextView) view).getText();
            if (text != null) {
                out.append(text).append('\n');
            }
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectAllTextInto(group.getChildAt(i), out);
            }
        }
    }
}
