package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.*;
import android.content.*;
import android.os.UserManager;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.util.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerV372FeaturesTest {
    @After public void tearDown() {
        Application app = RuntimeEnvironment.getApplication(); UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) Shadows.shadowOf(um).setUserUnlocked(true);
        RamblerTextPipeline.clearForTesting(); RamblerDictationStats.clearForTesting(); RamblerFlagRuntime.clearForTesting();
        RamblerCustomInstructionRules.clearForTesting(); RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null); GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null); GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null); GboardRamblerSegmentLock.resetPin();
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet()); GboardRamblerBanglaNormalizer.setAutoPunctuator(null);
        RamblerTestFixtures.resetDynamicConfig();
        app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test public void playgroundTraceTransformIsSideEffectFreeAndTracesAllStages() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerTextPipeline.clearHistory(app); RamblerDictationStats.resetStats(app); int conv0 = GboardRamblerScriptFixSettings.getConvertedCount(app);
        RamblerTextPipeline.PipelineTrace t = RamblerTextPipeline.traceTransform(app, "Ami 500tk bkash korbo নতুন লাইন ধন্যবাদ", 1, true, "com.whatsapp", false);
        assertNotNull(t); assertFalse(t.steps.isEmpty());
        assertTrue(t.finalText.contains("৫০০ টাকা") && t.finalText.contains("বিকাশ") && t.finalText.contains("\n"));
        assertTrue(!t.effectivePromptPreview.isEmpty() && t.totalLatencyUs >= 0L);
        assertEquals(0, RamblerTextPipeline.readHistory(app).size()); assertTrue(RamblerDictationStats.readSnapshot(app).isEmpty());
        assertEquals(conv0, GboardRamblerScriptFixSettings.getConvertedCount(app));
        RamblerTextPipeline.PipelineTrace en = GboardRamblerScriptFix.traceVoice("Please ship version 37.2.0 today.", 3, true);
        assertEquals("Please ship version 37.2.0 today.", en.finalText); assertFalse(en.steps.isEmpty());
    }

    @Test public void fixAndLearnWholeWordPreventsSubstringCorruptionAndPersists() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerTextPipeline.writeReplaceRules(app, Collections.<RamblerTextPipeline.ReplaceRule>emptyList());
        List<String> chips = RamblerFixAndLearnDialog.tokenizeForChips("আমি বাংলায়, কথা বলি।");
        assertEquals(4, chips.size()); assertEquals("বাংলায়", chips.get(1)); assertEquals("বলি", chips.get(3));
        RamblerTextPipeline.ReplaceRule learned = RamblerFixAndLearnDialog.upsertLearnedReplaceRule(app, "car", "auto", null); assertTrue(learned.wholeWord);
        RamblerFixAndLearnDialog.upsertLearnedReplaceRule(app, "CAR", "sedan", null);
        List<RamblerTextPipeline.ReplaceRule> stored = RamblerTextPipeline.readReplaceRules(app);
        assertEquals(1, stored.size()); assertEquals("sedan", stored.get(0).replace); assertTrue(stored.get(0).wholeWord);
        RamblerTextPipeline.clearForTesting(); List<RamblerTextPipeline.ReplaceRule> reloaded = RamblerTextPipeline.readReplaceRules(app);
        assertEquals(1, reloaded.size()); assertTrue(reloaded.get(0).wholeWord);
        assertEquals("My sedan drove past a carpet and a scar.", RamblerTextPipeline.applyReplaceRules("My car drove past a carpet and a scar.", null, reloaded));
        RamblerTextPipeline.ReplaceRule sub = new RamblerTextPipeline.ReplaceRule("r_sub", "foo", "bar", false, false, false, Collections.<String>emptyList(), true);
        assertEquals("bar baz barbar", RamblerTextPipeline.applyReplaceRules("foo baz foofoo", null, Collections.singletonList(sub)));
    }

    @Test public void pureBanglaVoiceSendAndSearchOrderingStripsEnglishAndBanglaTriggersCleanly() {
        Application app = RuntimeEnvironment.getApplication(); RamblerFlagRuntime.seedApplicationContext(app);
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerEnhancementsSettings.writeVoiceSendEnabled(app, true); RamblerEnhancementsSettings.writeVoiceSearchEnabled(app, true); RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, false);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh"); GboardRamblerScriptFix.jvmLayoutKind = 1;
        final List<Integer> actions = new ArrayList<>(); RamblerTextPipeline.setActionDispatcherForTesting((pcn, a) -> actions.add(Integer.valueOf(a)));
        RamblerTextPipeline.onExtensionActivate(null, RamblerTestFixtures.editor("com.whatsapp", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEND));
        String sendEn = RamblerTextPipeline.processCommitText(new Object(), "আমি এখন বাসায় যাচ্ছি, hit send.");
        assertFalse(sendEn.contains("হিট") || sendEn.toLowerCase().contains("hit send")); assertTrue(sendEn.contains("আমি এখন বাসায় যাচ্ছি"));
        assertEquals(Collections.singletonList(EditorInfo.IME_ACTION_SEND), actions);
        actions.clear(); String sendBn = RamblerTextPipeline.processCommitText(new Object(), "আমি এখন বাসায় যাচ্ছি পাঠিয়ে দাও");
        assertFalse(sendBn.contains("পাঠিয়ে দাও")); assertTrue(sendBn.contains("আমি এখন বাসায় যাচ্ছি")); assertEquals(Collections.singletonList(EditorInfo.IME_ACTION_SEND), actions);

        RamblerTextPipeline.onExtensionActivate(null, RamblerTestFixtures.editor("com.android.chrome", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEARCH));
        actions.clear(); String searchEn = RamblerTextPipeline.processCommitText(new Object(), "বাংলাদেশের রাজধানী hit search");
        assertFalse(searchEn.contains("হিট")); assertTrue(searchEn.contains("বাংলাদেশের রাজধানী")); assertEquals(Collections.singletonList(EditorInfo.IME_ACTION_SEARCH), actions);
        actions.clear(); String searchBn = RamblerTextPipeline.processCommitText(new Object(), "আজকের আবহাওয়া খুঁজে দাও");
        assertFalse(searchBn.contains("খুঁজে দাও")); assertTrue(searchBn.contains("আজকের আবহাওয়া")); assertEquals(Collections.singletonList(EditorInfo.IME_ACTION_SEARCH), actions);
    }

    @Test public void banglaItnNormalizesClockCurrencyOtpAndPreservesProseIdempotently() {
        assertEquals("সকালে 5:30টায় দেখা হবে।", GboardRamblerBanglaITN.normalize("সকালে সাড়ে পাঁচটায় দেখা হবে।", false));
        for (String[] c : new String[][]{
                {"সকালে সাড়ে পাঁচটায় দেখা হবে।", "সকালে ৫:৩০টায় দেখা হবে।"}, {"মিটিং সোয়া তিনটায় শুরু।", "মিটিং ৩:১৫টায় শুরু।"},
                {"ট্রেন পৌনে ছয়টায় ছাড়বে।", "ট্রেন ৫:৪৫টায় ছাড়বে।"}, {"দুপুর দেড়টায় খাবার।", "দুপুর ১:৩০টায় খাবার।"},
                {"বিকেল আড়াইটায় আসব।", "বিকেল ২:৩০টায় আসব।"}, {"দাম পাঁচশো টাকা।", "দাম ৫০০ টাকা।"},
                {"বিল দুই হাজার পাঁচশো টাকা।", "বিল ২৫০০ টাকা।"}, {"ভাড়া দেড় হাজার টাকা।", "ভাড়া ১৫০০ টাকা।"},
                {"বাজেট এক লাখ টাকা।", "বাজেট ১০০০০০ টাকা।"}, {"কোড জিরো ওয়ান সেভেন ওয়ান টু।", "কোড ০১৭১২।"},
                {"নম্বর জিরো ওয়ান নাইন ডাবল ফাইভ ট্রিপল জিরো।", "নম্বর ০১৯৫৫০০০।"}}) assertEquals(c[1], GboardRamblerBanglaITN.normalize(c[0], true));
        for (String g : new String[]{"দোকানদার একশো টাকা ফেরত দিল।", "দাম দুই টাকা কমিয়ে নিলাম।", "সে হাজার হাজার টাকা খরচ করেছে।", "দুই এক হাজার টাকা লাগতে পারে।", "দয়া করে একটু অপেক্ষা করো।"}) assertEquals(g, GboardRamblerBanglaITN.normalize(g, true));
        String once = GboardRamblerBanglaITN.normalize("সকালে সাড়ে পাঁচটায় দুই হাজার পাঁচশো টাকা এবং জিরো ওয়ান সেভেন ওয়ান টু।", true);
        assertEquals(once, GboardRamblerBanglaITN.normalize(once, true));
    }

    @Test public void spokenEditCommandsHandleBreaksDeleteLastWordAliasesAndProseGuards() {
        for (Object[] c : new Object[][]{
                {"আমি আসছি নতুন লাইন তুমি থেকো।", true, "আমি আসছি\nতুমি থেকো।"}, {"প্রথম অংশ। নতুন প্যারাগ্রাফ দ্বিতীয় অংশ।", true, "প্রথম অংশ।\n\nদ্বিতীয় অংশ।"},
                {"আমি আজ ভুল শেষ শব্দ মুছো অফিসে যাব।", true, "আমি আজ অফিসে যাব।"}, {"Hello new line world", false, "Hello\nworld"},
                {"Hello wrong delete last word world", false, "Hello world"}, {"আমি আসছি নতুন লাইন তুমি থেকো।", false, "আমি আসছি নতুন লাইন তুমি থেকো।"},
                {"একটা নতুন লাইন লিখব।", true, "একটা নতুন লাইন লিখব।"}, {"add a new line here", true, "add a new line here"},
                {"আমি সকালে দাড়ি কাটতে যাব।", true, "আমি সকালে দাড়ি কাটতে যাব।"}}) assertEquals((String) c[2], GboardRamblerSpokenCommands.apply((String) c[0], ((Boolean) c[1]).booleanValue()));
        String once = GboardRamblerSpokenCommands.apply("প্রথম কথা শেষ। নতুন অনুচ্ছেদ দ্বিতীয় কথা।", true);
        assertEquals(once, GboardRamblerSpokenCommands.apply(once, true));
    }

    @Test public void autoPunctuationIsIdempotentAndRespectsSmartDariOffModes() {
        GboardRamblerPunctuation.preload(); assertTrue(GboardRamblerPunctuation.isLoaded());
        String stmt = "আমি আজ সকালে অফিসে গিয়েছিলাম", smart = GboardRamblerBanglaNormalizer.applyAutoPunctuation(stmt, GboardRamblerPunctuation.MODE_SMART, true);
        assertTrue(smart.endsWith("।")); assertEquals(smart, GboardRamblerBanglaNormalizer.applyAutoPunctuation(smart, GboardRamblerPunctuation.MODE_SMART, true));
        String q = GboardRamblerBanglaNormalizer.applyAutoPunctuation("তুমি আজ কখন বাড়ি ফিরবে", GboardRamblerPunctuation.MODE_SMART, true);
        assertTrue(q.endsWith("?")); assertEquals(q, GboardRamblerBanglaNormalizer.applyAutoPunctuation(q, GboardRamblerPunctuation.MODE_SMART, true));
        String dari = GboardRamblerBanglaNormalizer.applyAutoPunctuation(stmt, GboardRamblerPunctuation.MODE_DARI_ONLY, true);
        assertTrue(dari.endsWith("।") && !dari.contains(",") && !dari.contains("?"));
        assertEquals(stmt, GboardRamblerBanglaNormalizer.applyAutoPunctuation(stmt, GboardRamblerPunctuation.MODE_OFF, true));
        assertEquals(stmt, GboardRamblerBanglaNormalizer.applyAutoPunctuation(stmt, GboardRamblerPunctuation.MODE_SMART, false));
        assertEquals("ধন্যবাদ", GboardRamblerBanglaNormalizer.applyAutoPunctuation("ধন্যবাদ", GboardRamblerPunctuation.MODE_SMART, true));
        assertEquals("লিংক https://example.org দেখো", GboardRamblerBanglaNormalizer.applyAutoPunctuation("লিংক https://example.org দেখো", GboardRamblerPunctuation.MODE_SMART, true));
    }

    @Test public void semverIpv4NumericCliticsAndSentenceEndDariWorkCleanly() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh"); GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        String net = GboardRamblerScriptFix.processVoice("ভার্সন 37.2.0 এবং সার্ভার 192.168.1.1 ও 10.0.0.1 চালু আছে।");
        assertTrue(net.contains("37.2.0") && net.contains("192.168.1.1") && net.contains("10.0.0.1"));
        String cl = GboardRamblerScriptFix.processVoice("মোট 5jon এসেছে, খরচ 500tk, সময় 3ghonta 15minit।");
        assertTrue(cl.contains("৫ জন") && cl.contains("৫০০ টাকা") && cl.contains("৩ ঘণ্টা") && cl.contains("১৫ মিনিট"));
        assertEquals("মোট বিল হয়েছে ৫০০।", GboardRamblerScriptFix.processVoice("মোট বিল হয়েছে ৫০০."));
        assertEquals("১. প্রথম কাজ। ২. দ্বিতীয় কাজ।", GboardRamblerScriptFix.processVoice("১. প্রথম কাজ। ২. দ্বিতীয় কাজ।"));
    }

    @Test public void modernBangladeshiAndTechLoanwordsTransliterateAccurately() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh"); GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        for (String[] p : new String[][]{{"bkash", "বিকাশ"}, {"nagad", "নগদ"}, {"foodpanda", "ফুডপান্ডা"}, {"daraz", "দারাজ"}, {"chaldal", "চালডাল"},
                {"rokomari", "রকমারি"}, {"grameenphone", "গ্রামীণফোন"}, {"whatsapp", "হোয়াটসঅ্যাপ"}, {"chatgpt", "চ্যাটজিপিটি"}, {"gemini", "জেমিনি"},
                {"claude", "ক্লড"}, {"kubernetes", "কুবারনেটিস"}, {"typescript", "টাইপস্ক্রিপ্ট"}}) {
            String out = GboardRamblerScriptFix.processVoice("আমি আজকে " + p[0] + " ব্যবহার করেছি।");
            assertTrue(out.contains(p[1]) && !out.toLowerCase().contains(p[0]));
        }
    }

    @Test public void insights2TracksRolling7DayBucketsAndModeBreakdown() {
        Application app = RuntimeEnvironment.getApplication(); RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true; RamblerDictationStats.resetStats(app);
        final long dayMs = 24L * 60L * 60L * 1000L, base = 1781524800000L; final long[] wall = {base - 10L * dayMs}, elap = {10_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() { @Override public long elapsedRealtime() { return elap[0]; } @Override public long currentTimeMillis() { return wall[0]; } });
        for (Object[] c : new Object[][]{
                {base - 10L * dayMs, 3_000L, 400L, "আমি আগে লিখেছিলাম", RamblerDictationStats.MODE_PURE_BN},
                {base - 2L * dayMs, 4_000L, 300L, "আমি আজ সকালে এসেছি", RamblerDictationStats.MODE_PURE_BN},
                {base, 5_000L, 350L, "আমি new dark mode test", RamblerDictationStats.MODE_MIXED},
                {base + 5_000L, 2_000L, 250L, "Ship version now", RamblerDictationStats.MODE_EN}}) {
            wall[0] = (Long) c[0]; RamblerDictationStats.onVoiceStart(); elap[0] += (Long) c[1]; RamblerDictationStats.onListeningStop(); elap[0] += (Long) c[2];
            RamblerDictationStats.onDictationCommitted(app, (String) c[3], (Integer) c[4]);
        }
        RamblerDictationStats.StatsSnapshot snap = RamblerDictationStats.readSnapshot(app);
        assertEquals(15L, snap.totalWords); assertEquals(4L, snap.totalSessions); assertEquals(7L, snap.pureBnWords); assertEquals(5L, snap.mixedWords); assertEquals(3L, snap.enWords); assertEquals(15L, snap.totalModeWords());
        long[] last7 = snap.last7DaysWords(base + 5_000L); assertEquals(RamblerDictationStats.ROLLING_WINDOW_DAYS, last7.length);
        assertEquals(12L, snap.last7DaysTotalWords(base + 5_000L)); assertEquals(8L, last7[6]); assertEquals(4L, last7[4]);
        RamblerDictationStats.StatsSnapshot reparsed = RamblerDictationStats.parseJson(RamblerDictationStats.serializeJson(snap));
        assertEquals(snap.pureBnWords, reparsed.pureBnWords); assertEquals(snap.mixedWords, reparsed.mixedWords); assertEquals(snap.enWords, reparsed.enWords); assertEquals(snap.dailyWords, reparsed.dailyWords);
    }

    @Test public void backupAndRestoreV372RoundTripsNewSettingsAndEnforcesHardCaps() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, false); RamblerEnhancementsSettings.writeAutoPunctuationMode(app, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY);
        RamblerEnhancementsSettings.writeBanglaItnEnabled(app, false); RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(app, false); RamblerEnhancementsSettings.writeSpokenEditBanglaAliases(app, false);
        RamblerTextPipeline.writeReplaceRules(app, Collections.singletonList(new RamblerTextPipeline.ReplaceRule("r_ww", "api", "API", false, false, true, Collections.<String>emptyList(), true)));
        String exported = RamblerBackupManager.exportJson(app); assertTrue(exported.length() > 100);
        RamblerEnhancementsSettings.writeAutoPunctuationEnabled(app, true); RamblerEnhancementsSettings.writeAutoPunctuationMode(app, RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_SMART);
        RamblerEnhancementsSettings.writeBanglaItnEnabled(app, true); RamblerEnhancementsSettings.writeSpokenEditCommandsEnabled(app, true);
        RamblerEnhancementsSettings.writeSpokenEditBanglaAliases(app, true); RamblerTextPipeline.writeReplaceRules(app, Collections.<RamblerTextPipeline.ReplaceRule>emptyList());
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported); assertTrue(res.message, res.success);
        assertFalse(RamblerEnhancementsSettings.readAutoPunctuationEnabled(app) || RamblerEnhancementsSettings.readBanglaItnEnabled(app) || RamblerEnhancementsSettings.readSpokenEditCommandsEnabled(app) || RamblerEnhancementsSettings.readSpokenEditBanglaAliases(app));
        assertEquals(RamblerEnhancementsSettings.AUTO_PUNCTUATION_MODE_DARI_ONLY, RamblerEnhancementsSettings.readAutoPunctuationMode(app));
        List<RamblerTextPipeline.ReplaceRule> rr = RamblerTextPipeline.readReplaceRules(app); assertEquals(1, rr.size()); assertTrue(rr.get(0).wholeWord);

        JSONArray rules = new JSONArray(), snippets = new JSONArray();
        for (int i = 0; i < RamblerBackupManager.MAX_IMPORT_RULES + 35; i++) rules.put(new JSONObject().put("id", "cap_r_" + i).put("find", "word" + i).put("replace", "fixed" + i).put("wholeWord", true).put("enabled", true));
        for (int i = 0; i < RamblerBackupManager.MAX_IMPORT_SNIPPETS + 25; i++) snippets.put(new JSONObject().put("id", "cap_s_" + i).put("trigger", "trig" + i).put("expansion", "exp" + i).put("enabled", true));
        assertTrue(RamblerBackupManager.importJson(app, new JSONObject().put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION).put("replaceRules", rules).put("snippets", snippets).toString()).success);
        assertEquals(RamblerBackupManager.MAX_IMPORT_RULES, RamblerTextPipeline.readReplaceRules(app).size());
        assertEquals(RamblerBackupManager.MAX_IMPORT_SNIPPETS, RamblerTextPipeline.readSnippets(app).size());
        StringBuilder over = new StringBuilder(RamblerBackupManager.MAX_BACKUP_JSON_BYTES + 128).append("{\"schemaVersion\":1,\"pad\":\"");
        for (int i = 0; i < RamblerBackupManager.MAX_BACKUP_JSON_BYTES + 32; i++) over.append('a');
        assertFalse(RamblerBackupManager.importJson(app, over.append("\"}").toString()).success || RamblerBackupManager.importJson(app, "{\"schemaVersion\":99}").success);
    }

    @Test public void directBootCredentialOnlyStorageFailsClosedWhileLocked() {
        Application app = RuntimeEnvironment.getApplication(); ShadowUserManager um = Shadows.shadowOf((UserManager) app.getSystemService(Context.USER_SERVICE));
        um.setUserUnlocked(true); assertTrue(RamblerEnhancementsSettings.isCredentialStorageUnlocked(app)); assertNotNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app));
        um.setUserUnlocked(false); assertFalse(RamblerEnhancementsSettings.isCredentialStorageUnlocked(app)); assertNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app));
        assertEquals("{}", RamblerBackupManager.exportJson(app)); assertFalse(RamblerBackupManager.importJson(app, "{\"schemaVersion\":1}").success);
        um.setUserUnlocked(true);
        Context deCtx = new ContextWrapper(app) { @Override public Context getApplicationContext() { return this; } @Override public boolean isDeviceProtectedStorage() { return true; } };
        assertNull(RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(deCtx));
    }

    @Test public void settingsDeduplicationAndPreferenceKeyInvariantsHold() {
        List<RamblerHiddenFlagOverrideRuntime.Entry> all = RamblerHiddenFlagOverrideRuntime.entries(); assertEquals(8, all.size());
        Set<String> seen = new HashSet<>(); for (RamblerHiddenFlagOverrideRuntime.Entry e : all) assertTrue("Duplicate hidden flag entry: " + e.flagName, seen.add(e.flagName));
        List<RamblerHiddenFlagOverrideRuntime.Entry> voice = RamblerHiddenFlagOverrideRuntime.voiceEntries(); assertEquals(5, voice.size());
        for (RamblerHiddenFlagOverrideRuntime.Entry e : voice) assertFalse("enable_system_clipboard_direct_paste_for_quick_paste".equals(e.flagName) || "enable_email_provider_completion".equals(e.flagName) || "agentic_dictation_enable_auto_parallel_retry".equals(e.flagName));
        assertEquals(RamblerEnhancementsSettings.PREF_KEY_AUTO_PUNCTUATION_ENABLED, GboardRamblerScriptFixSettings.PREF_KEY_AUTO_PUNCTUATION_ENABLED);
        assertEquals(RamblerEnhancementsSettings.PREF_KEY_AUTO_PUNCTUATION_MODE, GboardRamblerScriptFixSettings.PREF_KEY_AUTO_PUNCTUATION_MODE);
        assertEquals(RamblerEnhancementsSettings.PREF_KEY_BANGLA_ITN_ENABLED, GboardRamblerScriptFixSettings.PREF_KEY_BANGLA_ITN);
        assertEquals(RamblerEnhancementsSettings.PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED, GboardRamblerScriptFixSettings.PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED);
        assertEquals(RamblerEnhancementsSettings.PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES, GboardRamblerScriptFixSettings.PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES);
    }

    @Test public void ramblerAutoStopSharesGboardPatchesStoreAndRoundTripsInBackup() throws Exception {
        Application app = RuntimeEnvironment.getApplication(); SharedPreferences shared = app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);
        shared.edit().clear().commit(); assertEquals(0, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        assertFalse(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, -1) || RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 60));
        assertTrue(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 5)); assertEquals(5, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        assertEquals(5, shared.getInt(RamblerEnhancementsSettings.PREF_KEY_RAMBLER_AUTO_STOP_SECONDS, 0));
        String exp = RamblerBackupManager.exportJson(app); assertEquals(5, new JSONObject(exp).getJSONObject("behavior").getInt("ramblerAutoStopSeconds"));
        assertTrue(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 0)); assertEquals(0, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        assertTrue(RamblerBackupManager.importJson(app, exp).success); assertEquals(5, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app));
        Shadows.shadowOf((UserManager) app.getSystemService(Context.USER_SERVICE)).setUserUnlocked(false);
        assertEquals(0, RamblerEnhancementsSettings.readRamblerAutoStopSeconds(app)); assertFalse(RamblerEnhancementsSettings.writeRamblerAutoStopSeconds(app, 3));
    }

    @Test public void ramblerHubRemovesOverlappingBackupUpdatesAndPlaygroundDuplicatesAndAutoClosesStripTrampoline() {
        Application app = RuntimeEnvironment.getApplication();
        SharedPreferences shared = app.getSharedPreferences(RamblerEnhancementsSettings.GBOARD_PATCHES_PREF_FILE, Context.MODE_PRIVATE);
        shared.edit().clear().commit();
        RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        try {
            assertFalse(RamblerEnhancementsSettings.readDetailedMenuEnabled(app));
            String easyHubText = RamblerTestFixtures.collectText(Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get().findViewById(android.R.id.content));
            assertTrue(easyHubText.contains("Detailed menu") && easyHubText.contains("Live Dictation Playground")
                    && easyHubText.contains("Offline Voice Studio") && easyHubText.contains("On-Device Bangla AI")
                    && easyHubText.contains("App updates"));
            assertFalse(easyHubText.contains("Voice actions, spoken snippets & replace")
                    || easyHubText.contains("Instructions & app rules")
                    || easyHubText.contains("Per-language voice mode")
                    || easyHubText.contains("Backup & restore (.json)")
                    || easyHubText.contains("Maintenance"));

            assertTrue(RamblerEnhancementsSettings.writeDetailedMenuEnabled(app, true));
            assertTrue(shared.getBoolean(RamblerEnhancementsSettings.PREF_KEY_DETAILED_MENU, false));
            String hubText = RamblerTestFixtures.collectText(Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().get().findViewById(android.R.id.content));
            assertTrue(hubText.contains("Live Dictation Playground") && hubText.contains("Voice actions, spoken snippets & replace")
                    && hubText.contains("Instructions & app rules") && hubText.contains("Per-language voice mode"));
            assertFalse(hubText.contains("Backup & restore (.json)") || hubText.contains("Maintenance"));
            String banglaText = RamblerTestFixtures.collectText(Robolectric.buildActivity(RamblerEnhancementsActivity.class, new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_BANGLA)).setup().get().findViewById(android.R.id.content));
            assertTrue(banglaText.contains("Active Bangla layers")); assertFalse(banglaText.contains("Live Dictation Playground"));
            String behText = RamblerTestFixtures.collectText(Robolectric.buildActivity(RamblerEnhancementsActivity.class, new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_BEHAVIOR)).setup().get().findViewById(android.R.id.content));
            assertTrue(behText.contains("Max dictation duration") && behText.contains("Rambler auto-stop (silence timeout)"));
            RamblerEnhancementsActivity stripAct = Robolectric.buildActivity(RamblerEnhancementsActivity.class, new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP).putExtra(RamblerEnhancementsActivity.EXTRA_OPEN_MANAGER, true)).setup().get();
            ShadowLooper.idleMainLooper(); AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(dialog); assertFalse(stripAct.isFinishing());
            dialog.dismiss(); ShadowLooper.idleMainLooper(); assertTrue(stripAct.isFinishing());
        } finally {
            RamblerEnhancementsSettings.writeDetailedMenuEnabled(app, false);
        }
    }
}
