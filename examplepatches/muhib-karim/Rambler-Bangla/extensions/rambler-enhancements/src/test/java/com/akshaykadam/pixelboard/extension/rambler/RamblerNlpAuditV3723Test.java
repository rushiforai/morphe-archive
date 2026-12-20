package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import dev.abotmaker.ramblerenhancements.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.lang.reflect.*;
import java.util.Collections;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerNlpAuditV3723Test {

    @Before
    public void setUp() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting(); GboardRamblerBanglaLM.loadBlockingForTesting();
        GboardRamblerLoanSpell.loanTableSize(); GboardRamblerLoanSpell.banglishTableSize();
        GboardRamblerScriptFix.ensureDictionary(); GboardRamblerCodeSwitchModel.preload(); GboardRamblerPunctuation.preload();
    }

    @After
    public void tearDown() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerTextPipeline.clearActiveEditorInfo();
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerSegmentLock.resetPin();
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        GboardRamblerBanglaNormalizer.setAutoPunctuator(null);
        RamblerTestFixtures.resetDynamicConfig();
        if (app != null) {
            app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
            app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        }
    }

    private static void cfgMode(String lang, String layout, int kind) {
        GboardRamblerScriptFix.setActiveGboardKeyboard(lang, layout); GboardRamblerScriptFix.jvmLayoutKind = kind;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
    }

    private static String assertVoiceAndIdem(String in, String exp) {
        String once = GboardRamblerScriptFix.processVoice(in);
        assertEquals("Input: " + in, exp, once);
        assertEquals("Idempotency failed for: " + in, once, GboardRamblerScriptFix.processVoice(once));
        return once;
    }

    @Test
    public void mixedModeCrfPreservesBengaliAnchorsAndBengaliPossessiveHate() {
        cfgMode("bn-XU", "ime_bengali_india_transliteration", 2);
        for (String[] p : new String[][]{
                {"আমি app দিয়ে hat ধুয়ে নিলাম", "আমি app দিয়ে হাত ধুয়ে নিলাম"},
                {"আমি video দেখে অনেক din পর আসলাম", "আমি video দেখে অনেক দিন পর আসলাম"},
                {"আমি laptop নিয়ে অনেক rat জেগে আছি", "আমি laptop নিয়ে অনেক রাত জেগে আছি"},
                {"আমার hate phone আছে", "আমার হাতে phone আছে"}, {"তোমার hate laptop দাও", "তোমার হাতে laptop দাও"},
                {"ডান hate কলম ধরো", "ডান হাতে কলম ধরো"},
                {"black hat hackers detected in the network", "black hat hackers detected in the network"},
                {"I hate waiting in long traffic jams", "I hate waiting in long traffic jams"}
        }) assertVoiceAndIdem(p[0], p[1]);
        String bh = GboardRamblerScriptFix.processVoice("Ami ekta black hat dekhi");
        assertTrue(bh.contains("black hat")); assertEquals(bh, GboardRamblerScriptFix.processVoice(bh));
    }

    @Test
    public void rblmV3FalsePositiveGuardsConfusablePairsAndStudyPorteRepair() {
        cfgMode("bn-BD", "ime_bengali_bangladesh", 1);
        for (String s : new String[]{
                "আমি বাসে আছি।", "প্রতিদিন সকালের বাসে অফিসে যাই।", "ঢাকা থেকে বাসে করে বাড়ি যাচ্ছি।",
                "আমি নতুন জামা পরতে চাই।", "সে নতুন জুতা পরে বের হয়েছে।", "আমাকে নতুন জামাটা পরতে হবে।",
                "শীতে গরম কাপড় পরতে হয়।", "আমার শার্ট ইস্তিরি করে দিতে পারবে? কাল সকালে পরতে হবে।",
                "আজকে খেলা আছে।", "বিকেলে মাঠে ক্রিকেট খেলা হবে।", "আমি প্রতিদিন বাড়ি আসি।",
                "দরজা খোলা আছে, ভেতরে আসো।", "আমি নতুন শার্ট পরি।", "আমি নতুন জামা পরেছি।"
        }) assertVoiceAndIdem(s, s);

        for (String[] p : new String[][]{
                {"আমি ভালো আসি।", "আমি ভালো আছি।"}, {"তুমি কেমন আসো?", "তুমি কেমন আছো?"},
                {"আমি বই পরি।", "আমি বই পড়ি।"}, {"আমি অনেক বই পরেছি।", "আমি অনেক বই পড়েছি।"},
                {"তুমি একটু চেয়ারে বাসে অপেক্ষা করো।", "তুমি একটু চেয়ারে বসে অপেক্ষা করো।"},
                {"ঘরের দরজা খেলা রেখে যেও না।", "ঘরের দরজা খোলা রেখে যেও না।"},
                {"খেলতে যায়, পরতে যায়।", "খেলতে যায়, পড়তে যায়।"}, {"স্কুলে পরতে যায়।", "স্কুলে পড়তে যায়।"},
                {"কলেজে পরতে যায়।", "কলেজে পড়তে যায়।"}, {"কোরআন পরতে ভালোবাসি।", "কোরআন পড়তে ভালোবাসি।"},
                {"বই পরতে ভালো লাগে।", "বই পড়তে ভালো লাগে।"}, {"নামাজ পরতে যাচ্ছি।", "নামাজ পড়তে যাচ্ছি।"}
        }) assertVoiceAndIdem(p[0], p[1]);
    }

    @Test
    public void safePublicationAndTier1OrthographyFixes() throws Exception {
        assertTrue(Modifier.isVolatile(GboardRamblerScriptFix.class.getDeclaredField("ENGLISH").getModifiers()));
        assertNotNull(GboardRamblerScriptFix.ENGLISH);
        RamblerTestFixtures.assertThrows(UnsupportedOperationException.class, () -> GboardRamblerScriptFix.ENGLISH.add("__should_fail__"));
        assertTrue(Modifier.isVolatile(GboardRamblerTier1.class.getDeclaredField("MAP").getModifiers()));
        assertEquals("চট্টগ্রাম", GboardRamblerTier1.getOrig("chittagong"));
        assertNull(GboardRamblerTier1.getOrig("owo"));
    }

    @Test
    public void pureBanglaAllCapsAcronymsRouteToLoanAndPreserveAllCapsBanglish() {
        cfgMode("bn-BD", "ime_bengali_bangladesh", 1);
        for (String[] row : new String[][]{
                {"আমার নতুন GPU ভালো কাজ করছে।", "জিপিইউ", "GPU"}, {"এই LLM মডেলটা দারুণ।", "এলএলএম", "LLM"},
                {"আমরা AWS ব্যবহার করি।", "এডাব্লিউএস", "AWS"}, {"ফোনে NPU চালু আছে।", "এনপিইউ", "NPU"},
                {"সার্ভারে TPU চলছে।", "টিপিইউ", "TPU"}, {"প্রজেক্টে NPM দরকার।", "এনপিএম", "NPM"},
                {"নতুন SSD লাগিয়েছি।", "এসএসডি", "SSD"}, {"এই JSON ফাইলটা পাঠাও।", "জেসন", "JSON"},
                {"আমি ML শিখছি।", "এমএল", "ML"}, {"আমি CAD শিখছি।", "সিএডি", "CAD"}
        }) {
            String out = GboardRamblerScriptFix.processVoice(row[0]);
            assertTrue(out.contains(row[1]) && !out.contains(row[2]));
            assertEquals(out, GboardRamblerScriptFix.processVoice(out));
        }
        assertFalse(GboardRamblerScriptFix.processVoice("আমি ML শিখছি।").contains("মিলি."));
        assertFalse(GboardRamblerScriptFix.processVoice("আমি CAD শিখছি।").contains("চাঁদ"));
        assertVoiceAndIdem("AMI BHALO ACHI", "আমি ভালো আছি");
    }

    @Test
    public void autoPunctuationSupportsItnColonAndMultilineSpokenCommandsIdempotently() {
        cfgMode("bn-BD", "ime_bengali_bangladesh", 1);
        assertTrue(GboardRamblerPunctuation.isLoaded());
        String av = GboardRamblerScriptFix.processVoice("সাড়ে পাঁচটায় আসব নতুন লাইন তুমি কি আসবে");
        assertTrue(av.contains("৫:৩০টায়"));
        String ac = GboardRamblerSpokenCommands.apply(av, true, true);
        assertEquals("৫:৩০টায় আসব\nতুমি কি আসবে", ac);
        String ap = GboardRamblerBanglaNormalizer.applyAutoPunctuation(ac, GboardRamblerPunctuation.MODE_SMART, true);
        assertEquals("৫:৩০টায় আসব।\nতুমি কি আসবে?", ap);
        assertEquals(ap, GboardRamblerBanglaNormalizer.applyAutoPunctuation(GboardRamblerSpokenCommands.apply(GboardRamblerScriptFix.processVoice(ap), true, true), GboardRamblerPunctuation.MODE_SMART, true));

        String para = GboardRamblerPunctuation.punctuate("আমি আজ সকালে অফিসে গিয়েছিলাম\n\nতুমি আজ কখন বাড়ি ফিরবে", GboardRamblerPunctuation.MODE_SMART);
        assertEquals("আমি আজ সকালে অফিসে গিয়েছিলাম।\n\nতুমি আজ কখন বাড়ি ফিরবে?", para);
        assertEquals(para, GboardRamblerPunctuation.punctuate(para, GboardRamblerPunctuation.MODE_SMART));
        for (String k : new String[]{"তালিকা: এক দুই তিন", "প্রথম লাইন\nদ্বিতীয় লাইন", "লিংক https://example.org/bn দেখো"})
            assertEquals(k, GboardRamblerPunctuation.punctuate(k, GboardRamblerPunctuation.MODE_SMART));
    }

    @Test
    public void spokenCommandsGuardLineBreaksPreserveTrailingPunctAndProcessMixedDeletesInOrder() {
        assertEquals("আমি আসছি নতুন লাইন তুমি থেকো।", GboardRamblerSpokenCommands.apply("আমি আসছি নতুন লাইন তুমি থেকো।", true, false));
        assertEquals("Hello new paragraph world", GboardRamblerSpokenCommands.apply("Hello new paragraph world", true, false));
        assertEquals("Hello world", GboardRamblerSpokenCommands.apply("Hello wrong delete last word world", true, false));
        for (String[] p : new String[][]{
                {"আমি ভাত খাই ভুল শেষ শব্দ মুছো। পরের বাক্য।", "আমি ভাত খাই। পরের বাক্য।"},
                {"Hello world wrong delete last word. Next sentence.", "Hello world. Next sentence."},
                {"এক দুই তিন শেষ শব্দ মুছো delete last word", "এক"},
                {"one two three delete last word শেষ শব্দ মুছো", "one"}
        }) {
            String out = GboardRamblerSpokenCommands.apply(p[0], true);
            assertEquals(p[1], out); assertEquals(out, GboardRamblerSpokenCommands.apply(out, true));
        }
    }

    @Test
    public void itnGuardsApproximateCurrencyRangesAndNormalizesBareDerAraiClock() {
        for (String r : new String[]{"পাঁচশো ছয়শো টাকা", "আড়াই তিন হাজার টাকা", "এক হাজার দুই হাজার টাকা", "দুই লাখ তিন লাখ টাকা",
                "আমি দেড়টা রুটি খেয়েছি।", "টেবিলে আড়াইটা আপেল আছে।"}) {
            String out = GboardRamblerBanglaITN.normalize(r, true);
            assertEquals(r, out); assertEquals(out, GboardRamblerBanglaITN.normalize(out, true));
        }
        assertEquals("মোট বিল ২৫০০ টাকা।", GboardRamblerBanglaITN.normalize("মোট বিল দুই হাজার পাঁচশো টাকা।", true));
        assertEquals("জুতার দাম ২৫০০ টাকা।", GboardRamblerBanglaITN.normalize("জুতার দাম আড়াই হাজার টাকা।", true));
        for (String[] p : new String[][]{
                {"এখন দেড়টা বাজে।", "এখন ১:৩০টা বাজে।"}, {"দুপুর আড়াইটা বাজে।", "দুপুর ২:৩০টা বাজে।"},
                {"দুপুর দেড়টা থেকে মিটিং।", "দুপুর ১:৩০টা থেকে মিটিং।"}, {"আড়াইটা পর্যন্ত অফিস খোলা।", "২:৩০টা পর্যন্ত অফিস খোলা।"},
                {"দেড়টা নাগাদ আসব।", "১:৩০টা নাগাদ আসব।"}, {"রাত আড়াইটা অবধি কাজ।", "রাত ২:৩০টা অবধি কাজ।"}
        }) {
            String out = GboardRamblerBanglaITN.normalize(p[0], true);
            assertEquals(p[1], out); assertEquals(out, GboardRamblerBanglaITN.normalize(out, true));
        }
    }

    @Test
    public void mixedModeHandlesAcheEtaHomographsAndDemonstrativeTa() {
        cfgMode("bn-XU", "ime_bengali_india_transliteration", 2);
        for (String[] p : new String[][]{
                {"My back ache is gone", "My back ache is gone"}, {"What is the eta?", "What is the eta?"},
                {"amar kache ache", "আমার কাছে আছে"}, {"eta bhalo", "এটা ভালো"}, {"Amar phone ache", "আমার phone আছে"},
                {"Eta test korbo", "এটা test করবো"}, {"Ami ta jani", "আমি তা জানি"}, {"আমি ta জানি", "আমি তা জানি"},
                {"Ta thik na", "তা ঠিক না"}, {"Ta hole ami jabo", "তা হলে আমি যাব"},
                {"New dark mode feature ta test korte hobe", "New dark mode feature টা test করতে হবে"}
        }) assertVoiceAndIdem(p[0], p[1]);
        String bt = GboardRamblerScriptFix.processVoice("boi ta");
        assertTrue("বই টা".equals(bt) || "বইটা".equals(bt));
        assertEquals(bt, GboardRamblerScriptFix.processVoice(bt));
    }

    @Test
    public void pipelineLiveVsPlaygroundParityContextOverloadAndRetryCooldown() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true; RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh"); GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);

        GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, false);
        assertEquals("আজ 25 তারিখ।", GboardRamblerScriptFix.processVoice(app, "আজ 25 তারিখ।"));
        GboardRamblerScriptFixSettings.setBanglaDigitsEnabled(app, true);
        assertEquals("আজ ২৫ তারিখ।", GboardRamblerScriptFix.processVoice(app, "আজ 25 তারিখ।"));

        assertFalse(RamblerTextPipeline.isSingleLineField(null));
        EditorInfo single = RamblerTestFixtures.editor("com.example.form", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_DONE);
        EditorInfo multi = RamblerTestFixtures.editor("com.whatsapp", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_ACTION_SEND);
        EditorInfo search = RamblerTestFixtures.editor("com.android.chrome", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEARCH);
        assertTrue(RamblerTextPipeline.isSingleLineField(single)); assertFalse(RamblerTextPipeline.isSingleLineField(multi));

        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, true);
        RamblerEnhancementsSettings.writeAutoPunctuationMode(app, GboardRamblerPunctuation.MODE_SMART);
        RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(app, true);
        RamblerEnhancementsSettings.writeSpokenEditBanglaAliasesEnabled(app, true);
        RamblerEnhancementsSettings.writeBanglaItnEnabled(app, true);

        String sample = "সাড়ে পাঁচটায় আসব নতুন লাইন তুমি কি আসবে";
        RamblerTextPipeline.onExtensionActivate(null, multi);
        String liveM = RamblerTextPipeline.processCommitText(new Object(), sample);
        assertEquals("৫:৩০টায় আসব।\nতুমি কি আসবে?", liveM);
        assertEquals(liveM, RamblerTextPipeline.traceTransform(app, sample, 1, true, "com.whatsapp", false).finalText);

        RamblerTextPipeline.onExtensionActivate(null, search);
        String sIn = "আমি আসছি নতুন লাইন ভুল শেষ শব্দ মুছো", liveS = RamblerTextPipeline.processCommitText(new Object(), sIn);
        assertFalse(liveS.contains("\n") || liveS.contains("ভুল"));
        assertEquals(liveS, RamblerTextPipeline.traceTransform(app, sIn, 1, true, "com.android.chrome", true).finalText);

        RamblerTextPipeline.onExtensionActivate(null, single);
        assertFalse(RamblerTextPipeline.processCommitText(new Object(), "আমি আসছি নতুন লাইন তুমি থেকো।").contains("\n"));

        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false; RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerTextPipeline.onExtensionActivate(null, multi);
        String liveBn = RamblerTextPipeline.processCommitText(new Object(), sample);
        assertEquals("৫:৩০টায় আসব।\nতুমি কি আসবে?", liveBn);
        assertEquals(liveBn, RamblerTextPipeline.traceTransform(app, sample, 1, true, "com.whatsapp", false).finalText);

        for (Class<?> c : new Class<?>[]{GboardRamblerLoanSpell.class, GboardRamblerBanglaLexicon.class}) {
            Field cd = c.getDeclaredField("LOAD_RETRY_COOLDOWN_MS"); cd.setAccessible(true);
            assertEquals(5000L, cd.getLong(null));
            assertTrue(Modifier.isVolatile(c.getDeclaredField("READY").getModifiers()));
        }
    }
}
