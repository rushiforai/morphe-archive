package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Application;
import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import dev.abotmaker.ramblerenhancements.RamblerDynamicConfig;
import dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings;
import dev.abotmaker.ramblerenhancements.RamblerFlagRuntime;
import dev.abotmaker.ramblerenhancements.RamblerTextPipeline;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;

/**
 * Comprehensive verification suite for all v37.2.3 Bangla &amp; Mixed dictation engine and pipeline
 * audit fixes, including strict idempotency ({@code f(f(x)) == f(x)}) on every case.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerNlpAuditV3723Test {

    @Before
    public void setUp() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerBanglaLM.loadBlockingForTesting();
        GboardRamblerLoanSpell.loanTableSize();
        GboardRamblerLoanSpell.banglishTableSize();
        GboardRamblerScriptFix.ensureDictionary();
        GboardRamblerCodeSwitchModel.preload();
        GboardRamblerPunctuation.preload();
    }

    @After
    public void tearDown() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerTextPipeline.clearActiveEditorInfo();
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
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = false;
        RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = false;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = false;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = false;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = false;
        if (app != null) {
            app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                    .edit().clear().commit();
            app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE)
                    .edit().clear().commit();
        }
    }

    private static void configurePureBangla() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
    }

    private static void configureMixed() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
        GboardRamblerScriptFix.jvmLayoutKind = 2;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
    }

    private static String assertVoiceAndIdempotent(String input, String expected) {
        String once = GboardRamblerScriptFix.processVoice(input);
        assertEquals("Input: " + input, expected, once);
        String twice = GboardRamblerScriptFix.processVoice(once);
        assertEquals("Idempotency failed for: " + input, once, twice);
        return once;
    }

    @Test
    public void mixedModeCrfPreservesBengaliAnchorsAndBengaliPossessiveHate() {
        configureMixed();

        // Intervening Bengali tokens must anchor the CRF and prevent fake English adjacency
        assertVoiceAndIdempotent(
                "আমি app দিয়ে hat ধুয়ে নিলাম",
                "আমি app দিয়ে হাত ধুয়ে নিলাম");
        assertVoiceAndIdempotent(
                "আমি video দেখে অনেক din পর আসলাম",
                "আমি video দেখে অনেক দিন পর আসলাম");
        assertVoiceAndIdempotent(
                "আমি laptop নিয়ে অনেক rat জেগে আছি",
                "আমি laptop নিয়ে অনেক রাত জেগে আছি");

        // Bengali-script possessives before "hate" -> হাতে
        assertVoiceAndIdempotent(
                "আমার hate phone আছে",
                "আমার হাতে phone আছে");
        assertVoiceAndIdempotent(
                "তোমার hate laptop দাও",
                "তোমার হাতে laptop দাও");
        assertVoiceAndIdempotent(
                "ডান hate কলম ধরো",
                "ডান হাতে কলম ধরো");

        // Genuine English adjacency must still stay English
        assertVoiceAndIdempotent(
                "black hat hackers detected in the network",
                "black hat hackers detected in the network");
        assertVoiceAndIdempotent(
                "I hate waiting in long traffic jams",
                "I hate waiting in long traffic jams");
        String blackHatMixed = GboardRamblerScriptFix.processVoice("Ami ekta black hat dekhi");
        assertTrue("Expected 'black hat' preserved: " + blackHatMixed, blackHatMixed.contains("black hat"));
        assertEquals(blackHatMixed, GboardRamblerScriptFix.processVoice(blackHatMixed));
    }

    @Test
    public void rblmV3FalsePositiveGuardsConfusablePairsAndStudyPorteRepair() {
        configurePureBangla();

        // Zero-FP guards on bus, clothing, sport/match, motion verbs
        String[] untouched = new String[] {
                "আমি বাসে আছি।",
                "প্রতিদিন সকালের বাসে অফিসে যাই।",
                "ঢাকা থেকে বাসে করে বাড়ি যাচ্ছি।",
                "আমি নতুন জামা পরতে চাই।",
                "সে নতুন জুতা পরে বের হয়েছে।",
                "আমাকে নতুন জামাটা পরতে হবে।",
                "শীতে গরম কাপড় পরতে হয়।",
                "আমার শার্ট ইস্তিরি করে দিতে পারবে? কাল সকালে পরতে হবে।",
                "আজকে খেলা আছে।",
                "বিকেলে মাঠে ক্রিকেট খেলা হবে।",
                "আমি প্রতিদিন বাড়ি আসি।",
                "দরজা খোলা আছে, ভেতরে আসো।",
                "আমি নতুন শার্ট পরি।",
                "আমি নতুন জামা পরেছি।"
        };
        for (String s : untouched) {
            assertVoiceAndIdempotent(s, s);
        }

        // Guarded confusable pairs (আসি/আছি, আসো/আছো, পড়ি/পরি, পড়েছি/পরেছি)
        assertVoiceAndIdempotent("আমি ভালো আসি।", "আমি ভালো আছি।");
        assertVoiceAndIdempotent("তুমি কেমন আসো?", "তুমি কেমন আছো?");
        assertVoiceAndIdempotent("আমি বই পরি।", "আমি বই পড়ি।");
        assertVoiceAndIdempotent("আমি অনেক বই পরেছি।", "আমি অনেক বই পড়েছি।");

        // Existing positive repairs still work
        assertVoiceAndIdempotent("তুমি একটু চেয়ারে বাসে অপেক্ষা করো।", "তুমি একটু চেয়ারে বসে অপেক্ষা করো।");
        assertVoiceAndIdempotent("ঘরের দরজা খেলা রেখে যেও না।", "ঘরের দরজা খোলা রেখে যেও না।");

        // Context-guarded Normalizer study/prayer/motion পরতে -> পড়তে repair
        assertVoiceAndIdempotent("খেলতে যায়, পরতে যায়।", "খেলতে যায়, পড়তে যায়।");
        assertVoiceAndIdempotent("স্কুলে পরতে যায়।", "স্কুলে পড়তে যায়।");
        assertVoiceAndIdempotent("কলেজে পরতে যায়।", "কলেজে পড়তে যায়।");
        assertVoiceAndIdempotent("কোরআন পরতে ভালোবাসি।", "কোরআন পড়তে ভালোবাসি।");
        assertVoiceAndIdempotent("বই পরতে ভালো লাগে।", "বই পড়তে ভালো লাগে।");
        assertVoiceAndIdempotent("নামাজ পরতে যাচ্ছি।", "নামাজ পড়তে যাচ্ছি।");
    }

    @Test
    public void safePublicationAndTier1OrthographyFixes() throws Exception {
        Field englishField = GboardRamblerScriptFix.class.getDeclaredField("ENGLISH");
        assertTrue("ScriptFix.ENGLISH must be volatile", Modifier.isVolatile(englishField.getModifiers()));
        assertNotNull(GboardRamblerScriptFix.ENGLISH);
        try {
            GboardRamblerScriptFix.ENGLISH.add("__should_fail__");
            fail("ScriptFix.ENGLISH must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        Field tier1MapField = GboardRamblerTier1.class.getDeclaredField("MAP");
        assertTrue("Tier1.MAP must be volatile", Modifier.isVolatile(tier1MapField.getModifiers()));
        assertEquals("চট্টগ্রাম", GboardRamblerTier1.getOrig("chittagong"));
        assertNull("Malformed owo entry must be removed from Tier1", GboardRamblerTier1.getOrig("owo"));
    }

    @Test
    public void pureBanglaAllCapsAcronymsRouteToLoanAndPreserveAllCapsBanglish() {
        configurePureBangla();

        String[][] acronymCases = new String[][] {
                {"আমার নতুন GPU ভালো কাজ করছে।", "জিপিইউ", "GPU"},
                {"এই LLM মডেলটা দারুণ।", "এলএলএম", "LLM"},
                {"আমরা AWS ব্যবহার করি।", "এডাব্লিউএস", "AWS"},
                {"ফোনে NPU চালু আছে।", "এনপিইউ", "NPU"},
                {"সার্ভারে TPU চলছে।", "টিপিইউ", "TPU"},
                {"প্রজেক্টে NPM দরকার।", "এনপিএম", "NPM"},
                {"নতুন SSD লাগিয়েছি।", "এসএসডি", "SSD"},
                {"এই JSON ফাইলটা পাঠাও।", "জেসন", "JSON"},
                {"আমি ML শিখছি।", "এমএল", "ML"},
                {"আমি CAD শিখছি।", "সিএডি", "CAD"}
        };
        for (String[] row : acronymCases) {
            String out = GboardRamblerScriptFix.processVoice(row[0]);
            assertTrue("Expected " + row[1] + " in: " + out, out.contains(row[1]));
            assertFalse("Raw ASCII " + row[2] + " should convert: " + out, out.contains(row[2]));
            assertEquals("Idempotency failed for: " + row[0], out, GboardRamblerScriptFix.processVoice(out));
        }

        // ML / CAD must not regress to Tier1 "মিলি." / "চাঁদ"
        String mlOut = GboardRamblerScriptFix.processVoice("আমি ML শিখছি।");
        assertFalse("ML must not map to মিলি.: " + mlOut, mlOut.contains("মিলি."));
        String cadOut = GboardRamblerScriptFix.processVoice("আমি CAD শিখছি।");
        assertFalse("CAD must not map to চাঁদ: " + cadOut, cadOut.contains("চাঁদ"));

        // ALL-CAPS Banglish clauses must still convert naturally via Banglish, never spelled letter-by-letter
        assertVoiceAndIdempotent("AMI BHALO ACHI", "আমি ভালো আছি");
    }

    @Test
    public void autoPunctuationSupportsItnColonAndMultilineSpokenCommandsIdempotently() {
        configurePureBangla();
        assertTrue("RBPN v1 model must be loaded", GboardRamblerPunctuation.isLoaded());

        String input = "সাড়ে পাঁচটায় আসব নতুন লাইন তুমি কি আসবে";
        String afterVoice = GboardRamblerScriptFix.processVoice(input);
        assertTrue("ITN must produce ৫:৩০টায়: " + afterVoice, afterVoice.contains("৫:৩০টায়"));
        String afterCmd = GboardRamblerSpokenCommands.apply(afterVoice, true, true);
        assertEquals("৫:৩০টায় আসব\nতুমি কি আসবে", afterCmd);
        String afterPunct = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                afterCmd, GboardRamblerPunctuation.MODE_SMART, true);
        assertEquals("৫:৩০টায় আসব।\nতুমি কি আসবে?", afterPunct);

        // Strict idempotency on full chain
        String repeatVoice = GboardRamblerScriptFix.processVoice(afterPunct);
        String repeatCmd = GboardRamblerSpokenCommands.apply(repeatVoice, true, true);
        String repeatPunct = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                repeatCmd, GboardRamblerPunctuation.MODE_SMART, true);
        assertEquals(afterPunct, repeatPunct);

        // Paragraph break (\n\n) preserved while punctuating each line independently
        String paraIn = "আমি আজ সকালে অফিসে গিয়েছিলাম\n\nতুমি আজ কখন বাড়ি ফিরবে";
        String paraOut = GboardRamblerPunctuation.punctuate(paraIn, GboardRamblerPunctuation.MODE_SMART);
        assertEquals("আমি আজ সকালে অফিসে গিয়েছিলাম।\n\nতুমি আজ কখন বাড়ি ফিরবে?", paraOut);
        assertEquals(paraOut, GboardRamblerPunctuation.punctuate(paraOut, GboardRamblerPunctuation.MODE_SMART));

        // Markup colon and short 2-word lines remain strictly untouched
        assertEquals("তালিকা: এক দুই তিন",
                GboardRamblerPunctuation.punctuate("তালিকা: এক দুই তিন", GboardRamblerPunctuation.MODE_SMART));
        assertEquals("প্রথম লাইন\nদ্বিতীয় লাইন",
                GboardRamblerPunctuation.punctuate("প্রথম লাইন\nদ্বিতীয় লাইন", GboardRamblerPunctuation.MODE_SMART));
        assertEquals("লিংক https://example.org/bn দেখো",
                GboardRamblerPunctuation.punctuate("লিংক https://example.org/bn দেখো", GboardRamblerPunctuation.MODE_SMART));
    }

    @Test
    public void spokenCommandsGuardLineBreaksPreserveTrailingPunctAndProcessMixedDeletesInOrder() {
        // allowLineBreaks == false skips new line / new paragraph but keeps delete last word
        assertEquals("আমি আসছি নতুন লাইন তুমি থেকো।",
                GboardRamblerSpokenCommands.apply("আমি আসছি নতুন লাইন তুমি থেকো।", true, false));
        assertEquals("Hello new paragraph world",
                GboardRamblerSpokenCommands.apply("Hello new paragraph world", true, false));
        assertEquals("Hello world",
                GboardRamblerSpokenCommands.apply("Hello wrong delete last word world", true, false));

        // Trailing sentence punctuation preserved even when tail is non-empty
        String bnPunct = GboardRamblerSpokenCommands.apply(
                "আমি ভাত খাই ভুল শেষ শব্দ মুছো। পরের বাক্য।", true);
        assertEquals("আমি ভাত খাই। পরের বাক্য।", bnPunct);
        assertEquals(bnPunct, GboardRamblerSpokenCommands.apply(bnPunct, true));

        String enPunct = GboardRamblerSpokenCommands.apply(
                "Hello world wrong delete last word. Next sentence.", true);
        assertEquals("Hello world. Next sentence.", enPunct);
        assertEquals(enPunct, GboardRamblerSpokenCommands.apply(enPunct, true));

        // Mixed BN + EN delete-last-word triggers processed in natural left-to-right document order
        String mixedDel1 = GboardRamblerSpokenCommands.apply(
                "এক দুই তিন শেষ শব্দ মুছো delete last word", true);
        assertEquals("এক", mixedDel1);
        assertEquals(mixedDel1, GboardRamblerSpokenCommands.apply(mixedDel1, true));

        String mixedDel2 = GboardRamblerSpokenCommands.apply(
                "one two three delete last word শেষ শব্দ মুছো", true);
        assertEquals("one", mixedDel2);
        assertEquals(mixedDel2, GboardRamblerSpokenCommands.apply(mixedDel2, true));
    }

    @Test
    public void itnGuardsApproximateCurrencyRangesAndNormalizesBareDerAraiClock() {
        // Approximate ranges must NOT be half-converted
        String[] ranges = new String[] {
                "পাঁচশো ছয়শো টাকা",
                "আড়াই তিন হাজার টাকা",
                "এক হাজার দুই হাজার টাকা",
                "দুই লাখ তিন লাখ টাকা"
        };
        for (String r : ranges) {
            String out = GboardRamblerBanglaITN.normalize(r, true);
            assertEquals("Approximate range must stay untouched: " + r, r, out);
            assertEquals(out, GboardRamblerBanglaITN.normalize(out, true));
        }

        // Exact compound currency still converts cleanly
        assertEquals("মোট বিল ২৫০০ টাকা।",
                GboardRamblerBanglaITN.normalize("মোট বিল দুই হাজার পাঁচশো টাকা।", true));
        assertEquals("জুতার দাম ২৫০০ টাকা।",
                GboardRamblerBanglaITN.normalize("জুতার দাম আড়াই হাজার টাকা।", true));

        // Bare দেড়টা / আড়াইটা with clock context followers (and idempotent)
        String[][] bareClock = new String[][] {
                {"এখন দেড়টা বাজে।", "এখন ১:৩০টা বাজে।"},
                {"দুপুর আড়াইটা বাজে।", "দুপুর ২:৩০টা বাজে।"},
                {"দুপুর দেড়টা থেকে মিটিং।", "দুপুর ১:৩০টা থেকে মিটিং।"},
                {"আড়াইটা পর্যন্ত অফিস খোলা।", "২:৩০টা পর্যন্ত অফিস খোলা।"},
                {"দেড়টা নাগাদ আসব।", "১:৩০টা নাগাদ আসব।"},
                {"রাত আড়াইটা অবধি কাজ।", "রাত ২:৩০টা অবধি কাজ।"}
        };
        for (String[] pair : bareClock) {
            String out = GboardRamblerBanglaITN.normalize(pair[0], true);
            assertEquals("Bare clock mismatch: " + pair[0], pair[1], out);
            assertEquals("Idempotency failed: " + pair[0], out, GboardRamblerBanglaITN.normalize(out, true));
        }

        // Bare দেড়টা / আড়াইটা without clock context stays untouched
        assertEquals("আমি দেড়টা রুটি খেয়েছি।",
                GboardRamblerBanglaITN.normalize("আমি দেড়টা রুটি খেয়েছি।", true));
        assertEquals("টেবিলে আড়াইটা আপেল আছে।",
                GboardRamblerBanglaITN.normalize("টেবিলে আড়াইটা আপেল আছে।", true));
    }

    @Test
    public void mixedModeHandlesAcheEtaHomographsAndDemonstrativeTa() {
        configureMixed();

        // Pure English homographs stay 100% English
        assertVoiceAndIdempotent("My back ache is gone", "My back ache is gone");
        assertVoiceAndIdempotent("What is the eta?", "What is the eta?");

        // Bangla clauses with ache / eta still convert cleanly
        assertVoiceAndIdempotent("amar kache ache", "আমার কাছে আছে");
        assertVoiceAndIdempotent("eta bhalo", "এটা ভালো");
        assertVoiceAndIdempotent("Amar phone ache", "আমার phone আছে");
        assertVoiceAndIdempotent("Eta test korbo", "এটা test করবো");

        // Demonstrative ta -> তা while post-nominal enclitic ta stays টা
        assertVoiceAndIdempotent("Ami ta jani", "আমি তা জানি");
        assertVoiceAndIdempotent("আমি ta জানি", "আমি তা জানি");
        assertVoiceAndIdempotent("Ta thik na", "তা ঠিক না");
        assertVoiceAndIdempotent("Ta hole ami jabo", "তা হলে আমি যাব");
        assertVoiceAndIdempotent(
                "New dark mode feature ta test korte hobe",
                "New dark mode feature টা test করতে হবে");
        String boiTa = GboardRamblerScriptFix.processVoice("boi ta");
        assertTrue("Post-nominal 'boi ta' must use টা, got: " + boiTa,
                "বই টা".equals(boiTa) || "বইটা".equals(boiTa));
        assertEquals(boiTa, GboardRamblerScriptFix.processVoice(boiTa));
    }

    @Test
    public void pipelineLiveVsPlaygroundParityContextOverloadAndRetryCooldown() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);

        // 1. processVoice(Context, String) reads prefs directly from Context
        GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, false);
        String asciiDigitsOut = GboardRamblerScriptFix.processVoice(app, "আজ 25 তারিখ।");
        assertEquals("আজ 25 তারিখ।", asciiDigitsOut);
        GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, true);
        String bnDigitsOut = GboardRamblerScriptFix.processVoice(app, "আজ 25 তারিখ।");
        assertEquals("আজ ২৫ তারিখ।", bnDigitsOut);

        // 2. Single-line vs multi-line EditorInfo detection
        assertFalse("null EditorInfo must default to allowing line breaks",
                RamblerTextPipeline.isSingleLineField(null));
        EditorInfo singleLine = new EditorInfo();
        singleLine.packageName = "com.example.form";
        singleLine.inputType = InputType.TYPE_CLASS_TEXT;
        singleLine.imeOptions = EditorInfo.IME_ACTION_DONE;
        assertTrue(RamblerTextPipeline.isSingleLineField(singleLine));

        EditorInfo multiLine = new EditorInfo();
        multiLine.packageName = "com.whatsapp";
        multiLine.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        multiLine.imeOptions = EditorInfo.IME_ACTION_SEND;
        assertFalse(RamblerTextPipeline.isSingleLineField(multiLine));

        // 3. Live processCommitText vs Playground traceTransform parity (multi-line & search bar)
        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, true);
        RamblerEnhancementsSettings.writeAutoPunctuationMode(app, GboardRamblerPunctuation.MODE_SMART);
        RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(app, true);
        RamblerEnhancementsSettings.writeSpokenEditBanglaAliasesEnabled(app, true);
        RamblerEnhancementsSettings.writeBanglaItnEnabled(app, true);

        String sample = "সাড়ে পাঁচটায় আসব নতুন লাইন তুমি কি আসবে";
        RamblerTextPipeline.onExtensionActivate(null, multiLine);
        String liveMulti = RamblerTextPipeline.processCommitText(new Object(), sample);
        RamblerTextPipeline.PipelineTrace playMulti = RamblerTextPipeline.traceTransform(
                app, sample, 1, true, "com.whatsapp", false);
        assertEquals("৫:৩০টায় আসব।\nতুমি কি আসবে?", liveMulti);
        assertEquals("Live and Playground must match on multi-line field", liveMulti, playMulti.finalText);

        // Search bar must suppress line breaks in BOTH live & playground while keeping delete-last-word
        EditorInfo searchBar = new EditorInfo();
        searchBar.packageName = "com.android.chrome";
        searchBar.inputType = InputType.TYPE_CLASS_TEXT;
        searchBar.imeOptions = EditorInfo.IME_ACTION_SEARCH;
        RamblerTextPipeline.onExtensionActivate(null, searchBar);
        String liveSearch = RamblerTextPipeline.processCommitText(
                new Object(), "আমি আসছি নতুন লাইন ভুল শেষ শব্দ মুছো");
        RamblerTextPipeline.PipelineTrace playSearch = RamblerTextPipeline.traceTransform(
                app, "আমি আসছি নতুন লাইন ভুল শেষ শব্দ মুছো", 1, true, "com.android.chrome", true);
        assertFalse("Search bar must not insert newline: " + liveSearch, liveSearch.contains("\n"));
        assertFalse("Search bar must still apply delete-last-word: " + liveSearch, liveSearch.contains("ভুল"));
        assertEquals("Live and Playground must match on search bar", liveSearch, playSearch.finalText);

        // Single-line non-search field must also suppress line breaks
        RamblerTextPipeline.onExtensionActivate(null, singleLine);
        String liveSingle = RamblerTextPipeline.processCommitText(
                new Object(), "আমি আসছি নতুন লাইন তুমি থেকো।");
        assertFalse("Single-line field must not insert newline: " + liveSingle, liveSingle.contains("\n"));

        // Bangla-only feature gating parity (productivity tools OFF, Bangla ON)
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerTextPipeline.onExtensionActivate(null, multiLine);
        String liveBnOnly = RamblerTextPipeline.processCommitText(new Object(), sample);
        RamblerTextPipeline.PipelineTrace playBnOnly = RamblerTextPipeline.traceTransform(
                app, sample, 1, true, "com.whatsapp", false);
        assertEquals("৫:৩০টায় আসব।\nতুমি কি আসবে?", liveBnOnly);
        assertEquals("Bangla-only live and playground must match", liveBnOnly, playBnOnly.finalText);

        // 4. Verify 5s retry cooldown & volatile READY latch on LoanSpell and BanglaLexicon
        Field loanCooldown = GboardRamblerLoanSpell.class.getDeclaredField("LOAD_RETRY_COOLDOWN_MS");
        loanCooldown.setAccessible(true);
        assertEquals(5000L, loanCooldown.getLong(null));
        Field loanReady = GboardRamblerLoanSpell.class.getDeclaredField("READY");
        assertTrue("LoanSpell.READY must be volatile for retry", Modifier.isVolatile(loanReady.getModifiers()));

        Field lexCooldown = GboardRamblerBanglaLexicon.class.getDeclaredField("LOAD_RETRY_COOLDOWN_MS");
        lexCooldown.setAccessible(true);
        assertEquals(5000L, lexCooldown.getLong(null));
        Field lexReady = GboardRamblerBanglaLexicon.class.getDeclaredField("READY");
        assertTrue("BanglaLexicon.READY must be volatile for retry", Modifier.isVolatile(lexReady.getModifiers()));
    }
}
