package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.*;
import com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import org.junit.*;

public class RamblerBanglaRuntimeTest {
    @After public void tearDown() {
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerLiteScriptRuntime.resetActiveKeyboardModeForTesting(); GboardRamblerSegmentLock.resetPin();
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = false;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
        RamblerAtMentionStore.resetCacheForTesting(); RamblerFlagRuntime.clearForTesting();
    }

    private static void setMode(String l, String ly, int k) { GboardRamblerScriptFix.setActiveGboardKeyboard(l, ly); GboardRamblerScriptFix.jvmLayoutKind = k; }
    private static void assertAllContains(String a, String... exp) { for (String w : exp) assertTrue("Missing '" + w + "' in: " + a, a.contains(w)); }
    private static void assertNoneContains(String a, String... bad) { for (String w : bad) assertFalse("Forbidden '" + w + "' in: " + a, a.contains(w)); }
    private static boolean containsBengali(String s) { if (s == null) return false; for (int i = 0; i < s.length(); i++) if (s.charAt(i) >= '\u0980' && s.charAt(i) <= '\u09ff') return true; return false; }

    @Test public void liteScriptRuntimePreservesNativeBengaliAndFollowsActiveKeyboardModes() {
        String stock = "\n3. Hinglish Override: force Banglish\n", sample = "Header\n   * Mandatory Indic Romanization (Anti-Gravity Gate): Bengali NEVER revert\n   * Universal Latin: keep.\n";
        assertEquals(GboardRamblerLiteScriptRuntime.NATIVE_SCRIPT_RULE, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, "en-US, bn-BD"));
        assertEquals(stock, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, "en-US, bn-Latn"));
        assertEquals("", GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, "en-US, fr-FR"));
        assertEquals(stock, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, ""));
        String rew = GboardRamblerLiteScriptRuntime.rewriteCleanupPromptScriptGate(sample, "bn-BD");
        assertTrue(rew.contains("Enabled-Language Script Policy")); assertFalse(rew.contains("Mandatory Indic Romanization"));
        assertEquals(sample, GboardRamblerLiteScriptRuntime.rewriteCleanupPromptScriptGate(sample, "bn-Latn"));

        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        assertEquals(GboardRamblerLiteScriptRuntime.ENGLISH_LATIN_SCRIPT_RULE, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, "en-US, bn-BD"));
        assertTrue(GboardRamblerLiteScriptRuntime.rewriteCleanupPromptScriptGate(sample, "en-US, bn-BD").contains("ENGLISH / PHONETIC LATIN"));
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh|bengali_bangladesh");
        assertEquals(GboardRamblerLiteScriptRuntime.ALL_BANGLA_SCRIPT_RULE, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, "en-US, bn-BD"));
        assertTrue(GboardRamblerLiteScriptRuntime.rewriteCleanupPromptScriptGate(sample, "en-US, bn-BD").contains("ALL BANGLA"));
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration|qwerty");
        assertEquals(GboardRamblerLiteScriptRuntime.MIXED_BN_EN_SCRIPT_RULE, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule(stock, "en-US, bn-BD"));
        assertTrue(GboardRamblerLiteScriptRuntime.rewriteCleanupPromptScriptGate(sample, "en-US, bn-BD").contains("MIXED BANGLA + ENGLISH"));
    }

    @Test public void threeKeyboardModesHandleAllBanglaMixedAndEnglishPhoneticCleanly() {
        for (Object[] m : new Object[][]{{1, "bn-BD", "ime_bengali_bangladesh|bengali_bangladesh"}, {1, "bn-IN", "ime_bengali_india|bengali_india"}, {2, "bn-XU", "ime_bengali_india_transliteration"}, {2, "bn-BD", "qwerty"}, {3, "en-US", "qwerty"}, {3, "bn-XA", "ime_bengali_latin"}, {3, "bn-Latn", null}}) {
            assertEquals(((Integer) m[0]).intValue(), GboardRamblerScriptFix.classifyActiveKeyboard((String) m[1], (String) m[2]));
        }
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        String allBnLoan = GboardRamblerScriptFix.processVoice("ami ajke office e jabo ar company er meeting korbo");
        assertTrue(containsBengali(allBnLoan)); assertFalse(allBnLoan.toLowerCase().contains("company")); assertTrue(allBnLoan.contains("কোম্পানি")); assertFalse(allBnLoan.toLowerCase().contains("office"));
        String allBnPartial = GboardRamblerScriptFix.processVoice("Bangla English mishano bujhi na. বাংলা ইংলিশ কথা মিশাই বুঝে.");
        assertFalse(allBnPartial.toLowerCase().contains("mishano")); assertTrue(allBnPartial.contains("ইংলিশ") && !allBnPartial.contains("ইংগলিশ"));
        String pureNar = GboardRamblerScriptFix.processVoice("বাংলা লিখলে বাংলা বুঝে, English বললে English বুঝে. It understands Bangla, English clearly.");
        assertAllContains(pureNar, "ইংলিশ", "আন্ডারস্ট্যান্ডস", "ক্লিয়ারলি"); assertFalse(pureNar.contains("ইংগলিশ"));

        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
        String enc = GboardRamblerScriptFix.processVoice("তারপর কি বাংলার পর English বললে English-ও বুঝবে, বাংলা-ও বুঝবে, সব-i বুঝবে?");
        assertTrue(enc.contains("সবই")); assertNoneContains(enc, "সব-i", "সব-আই"); assertTrue(enc.contains("English-ও"));
        String gr = GboardRamblerScriptFix.processVoice("ami bhalo achi, tumi kemon acho?"); assertTrue(containsBengali(gr)); assertFalse(gr.contains("bhalo"));
        assertEquals("Please send the project report tomorrow.", GboardRamblerScriptFix.processVoice("Please send the project report tomorrow."));
        String mix1 = GboardRamblerScriptFix.processVoice("Bangla English mishano bujhi na. বাংলা ইংলিশ কথা মিশাই বুঝে.");
        assertAllContains(mix1, "বাংলা", "English", "বাংলা ইংলিশ কথা মিশাই বুঝে\u0964"); assertFalse(mix1.toLowerCase().contains("mishano"));
        String mix2 = GboardRamblerScriptFix.processVoice("Pura ta Bangla ashtese, English e ashe na, and then it should understand Bangla English altogether.");
        assertTrue(containsBengali(mix2)); assertFalse(mix2.toLowerCase().contains("ashtese")); assertTrue(mix2.contains("English")); assertTrue(mix2.endsWith("and then it should understand Bangla English altogether."));
        String mixProt = GboardRamblerScriptFix.processVoice("ami kal office jabo #RamblerBangla @muhib https://example.com 5pm. Please check it.");
        assertTrue(containsBengali(mixProt)); assertAllContains(mixProt, "office", "#RamblerBangla", "@muhib", "https://example.com"); assertTrue(mixProt.endsWith("Please check it."));

        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        assertEquals("ami bhalo achi", GboardRamblerScriptFix.processVoice("ami bhalo achi"));
        assertEquals("Pura ta Bangla ashtese, English e ashe na.", GboardRamblerScriptFix.processVoice("Pura ta Bangla ashtese, English e ashe na."));
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XA", "ime_bengali_latin");
        assertEquals("ami ekhon bari jabo", GboardRamblerScriptFix.processVoice("ami ekhon bari jabo"));
    }

    @Test public void ramblerPlusCoreFlagsAndNlExtrasAreForcedInFlagRuntime() {
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = true;
        for (String flag : new String[]{RamblerFlagRuntime.ENABLE_AGENTIC_DICTATION_FLAG, RamblerFlagRuntime.CONFIG_AGENTIC_DICTATION_FLAG,
                RamblerFlagRuntime.ENABLE_JETSON_IN_TOOLBAR_FLAG, RamblerFlagRuntime.RAMBLER_OVERFLOW_MENU_FLAG,
                RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG, RamblerFlagRuntime.QUICK_PASTE_DIRECT_CHIP_FLAG}) {
            assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, flag, Boolean.FALSE));
        }
        assertEquals(Long.valueOf(2L), RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.AD_ACTIVATION_TYPE_FLAG, Long.valueOf(1L)));
    }

    @Test public void commitPipelineRunsBanglaPhoneticEngineAndSkipsPasswordFields() {
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true; GboardRamblerScriptFix.jvmLayoutKind = 2;
        assertTrue(containsBengali(RamblerTextPipeline.processCommitText(null, "ami ajke bhalo achi")));
        EditorInfo normal = new EditorInfo(), pwd = new EditorInfo(), inc = new EditorInfo();
        normal.inputType = InputType.TYPE_CLASS_TEXT; pwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        inc.inputType = InputType.TYPE_CLASS_TEXT; inc.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertFalse(RamblerTextPipeline.isSensitiveOrIncognitoField(normal));
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(pwd)); assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(inc));
    }

    @Test public void atMentionStoreLearnsRanksFiltersAndRespectsEmailContext() {
        assertEquals(Arrays.asList("@username", "@team", "user@example.com", "@example.com"), RamblerAtMentionStore.extractCompletedTokens("ask @username and @team, then email user@example.com or @partial"));
        RamblerAtMentionStore.ActivePrefix bare = RamblerAtMentionStore.extractActivePrefix("hey @"), hp = RamblerAtMentionStore.extractActivePrefix("ask @us"), ep = RamblerAtMentionStore.extractActivePrefix("user@g");
        assertNotNull(bare); assertEquals("@", bare.prefix); assertEquals(1, bare.deleteCount); assertFalse(bare.emailDomainContext);
        assertNotNull(hp); assertEquals("@us", hp.prefix); assertEquals(3, hp.deleteCount); assertFalse(hp.emailDomainContext);
        assertNotNull(ep); assertEquals("@g", ep.prefix); assertEquals(2, ep.deleteCount); assertTrue(ep.emailDomainContext);
        assertNull(RamblerAtMentionStore.extractActivePrefix("hello world"));

        List<RamblerAtMentionStore.Entry> learned = Arrays.asList(new RamblerAtMentionStore.Entry("@team", 5, 2000L), new RamblerAtMentionStore.Entry("@username", 9, 1000L), new RamblerAtMentionStore.Entry("@example.org", 4, 1500L));
        List<String> onBare = RamblerAtMentionStore.suggest(learned, bare, 8);
        assertEquals(Arrays.asList("@username", "@team", "@example.org"), onBare); assertFalse(onBare.contains("@gmail.com"));
        assertTrue(RamblerAtMentionStore.suggest(Collections.<RamblerAtMentionStore.Entry>emptyList(), bare, 8).isEmpty());
        assertEquals(Collections.singletonList("@username"), RamblerAtMentionStore.suggest(learned, hp, 5));
        assertEquals(Collections.singletonList("@gmail.com"), RamblerAtMentionStore.suggest(learned, ep, 5));
        assertTrue(RamblerAtMentionStore.isValidPendingTokenForCommit("@username", false)); assertFalse(RamblerAtMentionStore.isValidPendingTokenForCommit("@u", false));
        assertFalse(RamblerAtMentionStore.isValidPendingTokenForCommit("@", false)); assertTrue(RamblerAtMentionStore.isValidPendingTokenForCommit("@gmail.com", true));
        assertFalse(RamblerAtMentionStore.isValidPendingTokenForCommit("@username", true));
        assertEquals(Arrays.asList("@username", "@team"), RamblerAtMentionStore.extractAllTokens("ask @username and @team"));

        RamblerAtMentionStore.recordToken(null, "@username", 100L); RamblerAtMentionStore.recordToken(null, "@team", 200L); RamblerAtMentionStore.recordToken(null, "@username", 300L);
        List<RamblerAtMentionStore.Entry> stored = RamblerAtMentionStore.readEntries(null); assertEquals(2, stored.size());
        assertEquals(2, RamblerAtMentionStore.deserializeEntries(RamblerAtMentionStore.serializeEntries(stored)).size());
        assertTrue(RamblerAtMentionStore.forgetToken(null, "@username")); assertEquals(1, RamblerAtMentionStore.countLearned(null));
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = true;
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.EMAIL_PROVIDER_COMPLETION_FLAG, Boolean.TRUE));
    }

    @Test public void amoledDefaultsOffAndClipboardDragReorderValidatesSectionsAndTimestamps() {
        assertFalse(RamblerEnhancementsSettings.DEFAULT_AMOLED_DARK_KEYBOARD || RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(null) || RamblerEnhancementsSettings.isAmoledDarkKeyboardEnabled());
        assertTrue(RamblerEnhancementsSettings.DEFAULT_CLIPBOARD_DRAG_REORDER && RamblerEnhancementsSettings.readClipboardDragReorderEnabled(null));
        assertFalse(RamblerEnhancementsSettings.DEFAULT_HIDE_LAUNCHER_ICON || RamblerEnhancementsSettings.readHideLauncherIcon(null));
        int[] sec = {0, 1, 1, 1, 0, 2, 2, 2};
        assertTrue(RamblerClipboardReorderRuntime.canMoveWithinSameSection(sec, 1, 3) && RamblerClipboardReorderRuntime.canMoveWithinSameSection(sec, 7, 5));
        for (int[] bad : new int[][]{{0, 1}, {1, 4}, {2, 6}, {2, 2}}) assertFalse(RamblerClipboardReorderRuntime.canMoveWithinSameSection(sec, bad[0], bad[1]));
        assertArrayEquals(new long[]{5000L, 4999L, 2000L, 1000L}, RamblerClipboardReorderRuntime.computeStrictlyDescendingTimestamps(new long[]{1000L, 5000L, 5000L, 2000L}));
        assertEquals(0, RamblerClipboardReorderRuntime.computeMovementFlags(null, null, 0));
    }

    @Test public void autoUpdaterVersionCompareJsonParsingAllowlistAndSha256() {
        assertTrue(RamblerAutoUpdater.isNewerVersion("v31.6.0", "31.5.0") && RamblerAutoUpdater.isNewerVersion("v32.0.0", "31.5.0"));
        assertFalse(RamblerAutoUpdater.isNewerVersion("v31.5.0", "31.5.0") || RamblerAutoUpdater.isNewerVersion("v31.4.0", "31.5.0"));
        assertTrue(RamblerEnhancementsSettings.DEFAULT_AUTO_CHECK_UPDATES && RamblerEnhancementsSettings.readAutoCheckUpdates(null));
        assertTrue(RamblerAutoUpdater.isAllowedDownloadUrl("https://github.com/muhib-karim/Rambler-Bangla/releases/download/v31.6.0/RamblerBangla-v31.6.0-gboard-18.5.4-arm64-v8a.apk"));
        assertFalse(RamblerAutoUpdater.isAllowedDownloadUrl("https://evil.example.com/RamblerBangla.apk") || RamblerAutoUpdater.isAllowedDownloadUrl("https://github.com/other-user/Rambler-Bangla/releases/download/v99/a.apk"));

        String json = "{\"tag_name\":\"v31.6.0\",\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v31.6.0\",\"body\":\"## Rambler Bangla v31.6.0\\n- Better Bangla spellings\\n- Auto updater\",\"assets\":[{\"name\":\"patches-31.6.0.mpp\",\"size\":10369380,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v31.6.0/patches-31.6.0.mpp\"},{\"name\":\"RamblerBangla-v31.6.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":92619004,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v31.6.0/RamblerBangla-v31.6.0-gboard-18.5.4-arm64-v8a.apk\"},{\"name\":\"SHA256SUMS.txt\",\"size\":201,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v31.6.0/SHA256SUMS.txt\"}]}";
        RamblerAutoUpdater.ReleaseInfo info = RamblerAutoUpdater.parseLatestReleaseJson(json);
        assertNotNull(info); assertEquals("v31.6.0", info.tagName); assertEquals("31.6.0", info.version); assertTrue(info.hasDirectApk());
        assertEquals("RamblerBangla-v31.6.0-gboard-18.5.4-arm64-v8a.apk", info.apkName); assertEquals(92619004L, info.apkSizeBytes); assertTrue(info.sha256SumsUrl.endsWith("/SHA256SUMS.txt"));
        String sha = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        String sums = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa  patches-31.6.0.mpp\n" + sha + "  RamblerBangla-v31.6.0-gboard-18.5.4-arm64-v8a.apk\n";
        assertEquals(sha, RamblerAutoUpdater.parseExpectedSha256(sums, info.apkName)); assertNull(RamblerAutoUpdater.parseExpectedSha256(sums, "missing.apk"));
        assertEquals("44.4.13", RamblerAutoUpdater.CURRENT_VERSION); assertTrue(RamblerAutoUpdater.isNewerVersion("v38.0.0", "37.4.0"));
        assertEquals(RamblerEnhancementsActivity.SECTION_UPDATES, RamblerEnhancementsActivity.normalizeSection("updates"));
        assertEquals("App updates", RamblerEnhancementsActivity.titleForSection("updates"));
        for (RamblerHiddenFlagOverrideRuntime.Entry e : RamblerHiddenFlagOverrideRuntime.voiceEntries()) {
            assertNotEquals("enable_system_clipboard_direct_paste_for_quick_paste", e.flagName);
            assertNotEquals("enable_email_provider_completion", e.flagName);
        }
    }

    @Test public void pureBanglaOrthographyNormalizerFixesAllScreenshotSpellings() {
        setMode("bn-BD", "ime_bengali_bangladesh", 1);
        try {
            String out1 = GboardRamblerScriptFix.processVoice("পুরা বাংলা বুঝে, ইংলিশ-ও বুঝে, শবকিছু-আই বুঝে. এবং পুরা ক্লিয়ারলি শবকিছু বুযে সুন্দর ভাবে লিখতে পারে. ভালে তো দেখতে দেয়া যায়.");
            assertAllContains(out1, "সবকিছুই বুঝে।", "সবকিছু বুঝে সুন্দরভাবে", "ভালো তো দেখতে"); assertTrue(out1.endsWith("যায়।"));
            assertNoneContains(out1, "শবকিছু", "-আই", "বুযে", "ভালে");
            String out1Rom = GboardRamblerScriptFix.processVoice("pura bangla bujhe, english-o bujhe, shobkichu-i bujhe. ebong pura clearly shobkichu buje shundor bhabe likhte pare. bhale to dekhte deya jay.");
            assertAllContains(out1Rom, "সবকিছুই", "সবকিছু বুঝে সুন্দরভাবে", "ভালো"); assertNoneContains(out1Rom, "-আই", "বুযে");
            assertAllContains(GboardRamblerScriptFix.processVoice("সো ওয়টেভার আই'ম সেইং ইন ইংলিশ, ইট শুড বি রিটেন ইন বাংলা ফনেটিকস অ্যাজ ওয়েল রাইট নাউ, রাইট?"), "হোয়াটেভার", "ফোনেটিকস", "রাইট নাও");
            assertAllContains(GboardRamblerScriptFix.processVoice("so whatever saying in english, it should be written in bangla phonetics as well right now, right?"), "হোয়াটেভার", "ফোনেটিকস", "রাইট নাও");
            String outValid = GboardRamblerScriptFix.processVoice("শবদেহ এবং শব্দ... ঠিক আছে.");
            assertAllContains(outValid, "শবদেহ", "শব্দ..."); assertTrue(outValid.endsWith("আছে।"));
        } finally { GboardRamblerScriptFix.jvmLayoutKind = 0; }
    }

    @Test public void legacyNeuralCacheDirCleanupRemovesLeftoverFilesRecursively() throws Exception {
        File root = Files.createTempDirectory("rambler-legacy-neural-test").toFile(), neuralDir = new File(root, "rambler-neural"), nested = new File(neuralDir, "sub");
        assertTrue(nested.mkdirs() && new File(neuralDir, "rambler-gemma3-270m.gguf").createNewFile() && new File(nested, "librambler_neural_jni.so").createNewFile() && neuralDir.isDirectory());
        RamblerTextPipeline.cleanupLegacyNeuralCacheDir(neuralDir); assertFalse(neuralDir.exists());
        RamblerTextPipeline.cleanupLegacyNeuralCacheDir(neuralDir); root.delete();
    }

    @Test public void fullLanguageBanglaLexiconFixesUnseenSpellingsWithZeroFalsePositives() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() > 80000); assertTrue(GboardRamblerBanglaLexicon.getLoadMs() >= 0L);
        setMode("bn-BD", "ime_bengali_bangladesh", 1);
        try {
            assertAllContains(GboardRamblerScriptFix.processVoice("পরিক্ষা এবং বিস্ববিদ্যালয় এর ভবিস্যত প্রস্ন অবস্যই বৈসিস্ট্য পোষাক বাংলাদেস জিনীষ মানুস পৃথিবি সুনতে খুসি বেবহার সিক্ষক উপস্তিত."),
                    "পরীক্ষা", "বিশ্ববিদ্যালয়", "ভবিষ্যৎ", "প্রশ্ন", "অবশ্যই", "বৈশিষ্ট্য", "পোশাক", "বাংলাদেশ", "জিনিস", "মানুষ", "পৃথিবী", "শুনতে", "খুশি", "ব্যবহার", "শিক্ষক", "উপস্থিত।");
            assertAllContains(GboardRamblerScriptFix.processVoice("পরিক্ষাতে এবং অবস্যই এবং বিস্ববিদ্যালয়গুলো."), "পরীক্ষাতে", "অবশ্যই", "বিশ্ববিদ্যালয়গুলো");
            assertEquals("বানানটা এখনো ভুল হচ্ছে।", GboardRamblerScriptFix.processVoice("বানান তা এখনো ভুল হৈতেচে।"));
            String s3r = GboardRamblerScriptFix.processVoice("banan ta ekhono bhul hoitese."); assertTrue(s3r.contains("হচ্ছে") && !s3r.contains("হৈতেচে"));
            String valid = "দরকার অনেক পৃথিবী ব্যবহার শিক্ষক উপস্থিত জিনিস শুনতে শবদেহ শব্দ।"; assertEquals(valid, GboardRamblerScriptFix.processVoice(valid));
            String real1 = GboardRamblerScriptFix.processVoice("এখান তো মনে হচ্ছে পুরা কথাই বুঝতেছে, একদাম কলিরলি বুঝতেছে। মজার ব্য়াপার, সবৈ থিকমতো বুঝতেছে।");
            assertAllContains(real1, "এখন তো", "একদম ক্লিয়ারলি", "ব্যাপার", "সবই ঠিকমতো"); assertFalse(real1.contains("ব্য়াপার"));
            String real2 = GboardRamblerScriptFix.processVoice("বেশিভাগ বাংলা লিখতেসি মাছ অ্যাকিউরেট। প্রিটি অ্যাকিউরেট হলে তো ফাতাফাতি অবস্থা। ফতাফাতি। ফাতাফাতি আবস্থা।");
            assertAllContains(real2, "বেশিরভাগ", "লিখতেছি", "মাচ অ্যাকিউরেট", "ফাটাফাটি অবস্থা"); assertNoneContains(real2, "ফাতাফাতি", "ফতাফাতি", "আবস্থা");
            assertAllContains(GboardRamblerScriptFix.processVoice("মোটামুতি তারাতারি কথিন দুস্তু মিস্তি চেস্তা স্পস্ত অনুস্থান আনেক ব্য়বহার বলতেসি করতেসি বুঝতেসে।"),
                    "মোটামুটি", "তাড়াতাড়ি", "কঠিন", "দুষ্টু", "মিষ্টি", "চেষ্টা", "স্পষ্ট", "অনুষ্ঠান", "অনেক", "ব্যবহার", "বলতেছি", "করতেছি", "বুঝতেছে");
            String romB = GboardRamblerScriptFix.processVoice("mojar byapar soboi thikmoto fatafati obostha.");
            assertAllContains(romB, "ব্যাপার", "সবই", "ঠিকমতো", "ফাটাফাটি", "অবস্থা"); assertFalse(romB.contains("ব্য়াপার"));

            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            for (String dash : new String[]{"-", "\u2013", "\u2011"}) {
                String out = GboardRamblerScriptFix.processVoice("বাংলা English সব" + dash + "i বলতেসি, তাহলে কাজ করতেসে না কেনো ঠিকমত? So it's supposed to understand and work perfectly, right?");
                assertAllContains(out, "সবই", "ঠিকমতো", "English"); assertFalse(out.contains("সব" + dash + "i"));
                assertTrue(out.endsWith("So it's supposed to understand and work perfectly, right?"));
            }
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String v321p = GboardRamblerScriptFix.processVoice("আমি যদি বাংলা-ইংলিশ সবাই বুঝে এবং যেমনে বলব তেমনে বুঝতে পারে তাহলে তো ভালোই হয়। আজকে কাল-কে client meeting and everything.");
            assertAllContains(v321p, "বাংলা-ইংলিশ", "কালকে", "ক্লায়েন্ট মিটিং অ্যান্ড এভরিথিং"); assertNoneContains(v321p, "কাল-কে", "কলিএনত", "এভেরয়থিং");
            assertAllContains(GboardRamblerScriptFix.processVoice("android fluency updated downloaded clients everybody everyone eventually multilingual."),
                    "অ্যান্ড্রয়েড", "ফ্লুয়েন্সি", "আপডেটেড", "ডাউনলোডেড", "ক্লায়েন্টস", "এভরিবডি", "এভরিওয়ান", "ইভেনচুয়ালি", "মাল্টিলিঙ্গুয়াল");
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertAllContains(GboardRamblerScriptFix.processVoice("Ajke kalke client meeting and everything."), "আজকে", "কালকে", "client meeting and everything");
            assertEquals("আজকে কালকে client meeting and everything.", GboardRamblerScriptFix.processVoice("আজকে কাল-কে client meeting and everything."));
            assertEquals("Today we have a client meeting and everything.", GboardRamblerScriptFix.processVoice("Today we have a client meeting and everything."));

            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true; setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String pp = RamblerCustomInstructionRules.buildActiveBanglaScriptInstruction(null); assertNotNull(pp); assertAllContains(pp, "Bangla Academy", "NEVER output any Romanized Banglish");
            setMode("bn-XU", "ime_bengali_india_transliteration", 2); String mp = RamblerCustomInstructionRules.buildActiveBanglaScriptInstruction(null); assertNotNull(mp); assertAllContains(mp, "Mixed Bengali + English", "সবই");
            setMode("en-US", "qwerty", 3); assertNull(RamblerCustomInstructionRules.buildActiveBanglaScriptInstruction(null));
        } finally { setMode(null, null, 0); }
    }

    @Test public void v3210SystemicBanglaOrthographyAndMixedModeRegressions() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() > 80000);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertEquals("জোরে", GboardRamblerScriptFix.processVoice("জড়ে"));
            assertEquals("চার্জ চেঞ্জ ইঞ্জিন লজ্জা জর্জ।", GboardRamblerScriptFix.processVoice("চার্জ চেঞ্জ ইঞ্জিন লজ্জা জর্জ।"));
            for (String[] p : new String[][]{{"বলসি", "বলছি"}, {"করসি", "করছি"}, {"খাইসি", "খাইছি"}, {"গেসি", "গেছি"}, {"দিসি", "দিছি"}, {"নিসি", "নিছি"},
                    {"দেখসি", "দেখছি"}, {"লাগসে", "লাগছে"}, {"আসসে", "আসছে"}, {"বুঝসি", "বুঝছি"}, {"বুজসি", "বুঝছি"}, {"হইসে", "হইছে"}, {"বলসিলাম", "বলছিলাম"}, {"করসিলাম", "করছিলাম"}}) {
                assertEquals("Colloquial verb " + p[0], p[1], GboardRamblerScriptFix.processVoice(p[0]));
            }
            assertNotEquals("বেছে", GboardRamblerScriptFix.processVoice("বেশে"));
            for (String w : new String[]{"বলো", "বসো", "দাবো", "বলছিলো", "নানু", "দইটা", "কতটায়", "শুকাতে", "রিকশায়", "ডেস্কটপে", "প্ল্যাটফর্মে", "ক্ষমতাই", "স্বাধীনতাই", "দেবতাই"}) assertEquals(w, GboardRamblerScriptFix.processVoice(w));
            assertEquals("চৈত্র মাত্র", GboardRamblerScriptFix.processVoice("চৈত্রো মাত্রো"));
            assertEquals("এবারেরটাও বারেরটা", GboardRamblerScriptFix.processVoice("এবারেরতাও বারেরতা"));
            assertAllContains(GboardRamblerScriptFix.processVoice("translated expected ended whereas phonetical rambler clean."), "ট্রান্সলেটেড", "এক্সপেক্টেড", "এন্ডেড", "হোয়্যারঅ্যাজ", "ফোনেটিক্যাল", "রাম্বলার", "ক্লিন");
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertEquals("বাংলা English ভালো মতো বুঝে নাকি", GboardRamblerScriptFix.processVoice("বাংলা English ভালো moto বুঝে নাকি"));
            assertEquals("I bought a Moto phone.", GboardRamblerScriptFix.processVoice("I bought a Moto phone."));
        } finally { setMode(null, null, 0); }
    }

    @Test public void v32111VelarNasalMedialVowelAndClassifierRegressions() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() > 80000);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            for (String[] p : new String[][]{
                    {"mongol jongol ingit angul sangeet.", "মঙ্গল জঙ্গল ইঙ্গিত আঙ্গুল সঙ্গীত।"}, {"bhobongulo dingulo bangla shongbad.", "ভবনগুলো দিনগুলো বাংলা সংবাদ।"},
                    {"মনগল ইনগিত আনগুল বনগভবন বনগমাতা।", "মঙ্গল ইঙ্গিত আঙ্গুল বঙ্গভবন বঙ্গমাতা।"},
                    {"বঙ্গআবন বনগআবন মাহাভারাত সামাধান পারামর্শ বাঙ্গভবন বাঙ্গমাতা বাঙ্গানুবাদ।", "বঙ্গভবন বঙ্গভবন মহাভারত সমাধান পরামর্শ বঙ্গভবন বঙ্গমাতা বঙ্গানুবাদ।"},
                    {"লেখাতা লেখাতাই লেখাতাও কথাতা জায়গাতা সমস্যাতা।", "লেখাটা লেখাটাই লেখাটাও কথাটা জায়গাটা সমস্যাটা।"},
                    {"বলতা থাকতা আসতা জানতা খাইতা দিতা পাঠাতা স্বাধীনতাই নামতা একতা।", "বলতা থাকতা আসতা জানতা খাইতা দিতা পাঠাতা স্বাধীনতাই নামতা একতা।"}}) {
                assertEquals(p[1], GboardRamblerScriptFix.processVoice(p[0]));
            }
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertEquals("ভালো বাংলা-English mix পুরা কথাটা সুন্দরভাবেই লিখছে", GboardRamblerScriptFix.processVoice("ভালো বাংলা-English mix পুরা কথাটা সুন্দর ভাবেই লিখছে"));
        } finally { setMode(null, null, 0); }
    }

    @Test public void v34BanglaNumeralsMixedEncliticsAndLoanwordAccuracy() {
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertAllContains(GboardRamblerScriptFix.processVoice("100% বাংলা 2026 সালে"), "১০০%", "২০২৬");
            assertAllContains(GboardRamblerScriptFix.processVoice("ভিজিট https://example.com/v34 ইমেইল user42@example.com @dev99 5pm 10:30am v34.0.0"), "https://example.com/v34", "user42@example.com", "@dev99", "5pm", "10:30am", "v34.0.0");
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.FALSE);
            String asc = GboardRamblerScriptFix.processVoice("100% বাংলা"); assertTrue(asc.contains("100%") && !asc.contains("১০০%"));
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
            String pnd = RamblerCustomInstructionRules.buildActiveBanglaScriptInstruction(null); assertNotNull(pnd); assertFalse(pnd.contains(RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_DIGITS_RULE));
            assertEquals(GboardRamblerLiteScriptRuntime.ALL_BANGLA_SCRIPT_RULE_ASCII_DIGITS, GboardRamblerLiteScriptRuntime.selectHinglishOverrideRule("\n3. Hinglish Override\n", "en-US, bn-BD"));
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
            assertAllContains(GboardRamblerScriptFix.processVoice("allah not are hundred typed numbers accurately."), "আল্লাহ", "নট", "আর", "হান্ড্রেড", "টাইপড", "নাম্বারস", "অ্যাকিউরেটলি");
            assertTrue(GboardRamblerScriptFix.processVoice("go to office").contains("টু") && GboardRamblerScriptFix.processVoice("ami to jabo").contains("তো") && GboardRamblerScriptFix.processVoice("আমি তো যাব").contains("তো"));
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertAllContains(GboardRamblerScriptFix.processVoice("100% accurate বাংলা"), "100%", "accurate");
            assertAllContains(GboardRamblerScriptFix.processVoice("এই project-ta আর output-er keyboard-a 6-ta ঠিক আছে."), "project-টা", "output-এর", "keyboard-এ", "6-টা");
            assertEquals("Keep this up-to-date and built-in.", GboardRamblerScriptFix.processVoice("Keep this up-to-date and built-in."));
            assertAllContains(GboardRamblerScriptFix.processVoice("Ar banan paishi, 100% accuracy ante hobe."), "আর", "বানান", "পাইছি", "100% accuracy", "আনতে", "হবে");
        } finally { GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null); setMode(null, null, 0); }
    }

    @Test public void v35SnippetsCombiningMarkDariAndVoiceStartSync() {
        List<RamblerTextPipeline.SnippetRule> rules = Collections.singletonList(new RamblerTextPipeline.SnippetRule("r1", "নাম", "TITLE", true));
        assertEquals("তার নামে ডাকো", RamblerTextPipeline.applySnippets("তার নামে ডাকো", rules));
        assertEquals("আমার TITLE ঠিক আছে", RamblerTextPipeline.applySnippets("আমার নাম ঠিক আছে", rules));
        RamblerLearnedFixes.DictationEdit edit = RamblerLearnedFixes.classifyEdit("আমি আসছি। Hellp world", "আমি আসছি। Hellp world", "আমি আসছি। Help world", false);
        assertEquals(RamblerLearnedFixes.Outcome.EDITED, edit.outcome); assertEquals(1, edit.pairs.size()); assertEquals("help", edit.pairs.get(0).meant);
        boolean prevP = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC, prevL = RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT;
        try {
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = true;
            RamblerTextPipeline.preloadBanglaEnginesAsync(); RamblerTextPipeline.onVoiceStart(null);
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            assertEquals(GboardRamblerLiteScriptRuntime.ActiveKeyboardMode.ALL_BANGLA, GboardRamblerLiteScriptRuntime.getActiveKeyboardMode());
        } finally { RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevP; RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT = prevL; setMode(null, null, 0); }
    }

    @Test public void v3710ReplaceRulesRedosGuardAndDirectBootSafety() {
        for (String bad : new String[]{"(a+)+", "((a)+)+", "(a{1,5})+", "(a|a)+"}) assertTrue(RamblerTextPipeline.hasUnsafeRegexQuantifier(bad));
        for (String ok : new String[]{"\\bfoo\\b", "(\\d{2})-(\\d{2})"}) assertFalse(RamblerTextPipeline.hasUnsafeRegexQuantifier(ok));
        List<RamblerTextPipeline.ReplaceRule> rules = Arrays.asList(
                new RamblerTextPipeline.ReplaceRule("bad1", "(a+)+$", "X", true, true, null, true), new RamblerTextPipeline.ReplaceRule("bad2", "((a)+)+$", "X", true, true, null, true),
                new RamblerTextPipeline.ReplaceRule("bad3", "(a|a)+$", "X", true, true, null, true), new RamblerTextPipeline.ReplaceRule("ok1", "\\bhello\\b", "hi", true, false, null, true));
        long t0 = System.nanoTime(); String res = RamblerTextPipeline.applyReplaceRules("hello aaaaaaaaaaaaaaaaaaaaaaaaaaaaa!", "com.example.app", rules);
        long ms = (System.nanoTime() - t0) / 1_000_000L; assertEquals("hi aaaaaaaaaaaaaaaaaaaaaaaaaaaaa!", res); assertTrue(ms < 500L);
    }

    @Test public void v4020BanglaVoiceCommandsNormalizationAndProseGuard() {
        assertEquals("বাদ দাও", RamblerVoiceCommandRuntime.normalizeCommandUtterance("  বাদ দাও।  "));
        assertEquals("সব মুছে দাও", RamblerVoiceCommandRuntime.normalizeCommandUtterance("সব   মুছে দাও!"));
        assertEquals("delete last word", RamblerVoiceCommandRuntime.normalizeCommandUtterance("Delete Last Word."));
        String bnW = "আমি ঢাকা যাচ্ছি।", bnS = "আমি ভাত খাই। তুমি কি খাও?";
        assertEquals("আমি ঢাকা ", bnW.substring(0, bnW.length() - RamblerVoiceCommandRuntime.computeDeleteLastWordLength(bnW)));
        assertEquals("আমি ভাত খাই।", bnS.substring(0, bnS.length() - RamblerVoiceCommandRuntime.computeDeleteLastSentenceLength(bnS)));
        boolean prevP = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC, prevPr = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        try {
            RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String out = RamblerTextPipeline.processCommitText(null, "ami sob muche fela uchit mone kori na"); assertNotNull(out); assertTrue(containsBengali(out));
        } finally { RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = prevP; RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevPr; setMode(null, null, 0); }
    }
}
