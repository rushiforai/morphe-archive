/*
 * Robolectric test suite for Issue #191 on-device Bangla AI engines & stores.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.SharedPreferences;
import android.os.UserManager;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import com.akshaykadam.pixelboard.extension.rambler.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowUserManager;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBanglaAiEnginesTest {
    private Application ctx;

    @Before public void setUp() { clean(true); }
    @After public void tearDown() { clean(true); }

    private void clean(boolean unlocked) {
        if (ctx == null) ctx = RuntimeEnvironment.getApplication();
        setUserUnlocked(unlocked);
        for (SharedPreferences p : new SharedPreferences[]{RamblerEnhancementsSettings.preferencesOrNull(ctx), RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx)})
            if (p != null) p.edit().clear().commit();
        RamblerWritingStyleStore.resetAll(ctx);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());
        RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
    }

    private void setUserUnlocked(boolean unlocked) {
        UserManager um = ctx.getSystemService(UserManager.class);
        if (um != null) Shadows.shadowOf(um).setUserUnlocked(unlocked);
    }

    private static EditorInfo normalEditorInfo() { return RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT, 0); }

    @Test
    public void settingsDefaultToPrivacySafeFalseAndRoundTripCleanly() {
        RamblerBanglaAiSettings.Snapshot d = RamblerBanglaAiSettings.snapshot(ctx);
        assertFalse(d.rewriteEnabled || d.smartRepliesEnabled || d.contextSuggestionsEnabled || d.styleLearningEnabled
                || d.clipboardReplyContextEnabled || d.prioritizeContextChips || d.anyEnabled());
        assertTrue(d.showToolbarButton); assertEquals(RamblerBanglaRewriteEngine.MODE_PROOFREAD, d.preferredRewriteMode);
        assertFalse(RamblerBanglaAiSettings.readRewriteEnabled(ctx) || RamblerBanglaAiSettings.readSmartRepliesEnabled(ctx)
                || RamblerBanglaAiSettings.readContextSuggestionsEnabled(ctx) || RamblerBanglaAiSettings.readStyleLearningEnabled(ctx)
                || RamblerBanglaAiSettings.readClipboardReplyContextEnabled(ctx) || RamblerBanglaAiSettings.readPrioritizeContextChips(ctx));
        assertTrue(RamblerBanglaAiSettings.readShowToolbarButton(ctx));

        assertTrue(RamblerBanglaAiSettings.writeRewriteEnabled(ctx, true) && RamblerBanglaAiSettings.writeSmartRepliesEnabled(ctx, true)
                && RamblerBanglaAiSettings.writeContextSuggestionsEnabled(ctx, true) && RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true)
                && RamblerBanglaAiSettings.writeShowToolbarButton(ctx, false) && RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(ctx, true)
                && RamblerBanglaAiSettings.writePrioritizeContextChips(ctx, true) && RamblerBanglaAiSettings.writePreferredRewriteMode(ctx, "FORMAL"));

        RamblerBanglaAiSettings.Snapshot u = RamblerBanglaAiSettings.snapshot(ctx);
        assertTrue(u.rewriteEnabled && u.smartRepliesEnabled && u.contextSuggestionsEnabled && u.styleLearningEnabled
                && !u.showToolbarButton && u.clipboardReplyContextEnabled && u.prioritizeContextChips && u.anyEnabled());
        assertEquals(RamblerBanglaRewriteEngine.MODE_FORMAL, u.preferredRewriteMode);

        assertEquals(RamblerBanglaRewriteEngine.MODE_PROOFREAD, RamblerBanglaAiSettings.normalizeRewriteMode(null));
        assertEquals(RamblerBanglaRewriteEngine.MODE_CASUAL, RamblerBanglaAiSettings.normalizeRewriteMode("  Casual "));
        assertEquals(RamblerBanglaRewriteEngine.MODE_SHORTER, RamblerBanglaAiSettings.normalizeRewriteMode("short"));
        assertEquals(RamblerBanglaRewriteEngine.MODE_SUMMARIZE, RamblerBanglaAiSettings.normalizeRewriteMode("summary"));
        assertEquals(RamblerBanglaRewriteEngine.MODE_PROOFREAD, RamblerBanglaAiSettings.normalizeRewriteMode("unknown_mode"));
        assertFalse(RamblerBanglaAiSettings.snapshot(null).anyEnabled());
    }

    @Test
    public void styleStorePromotesAtThreeDistinctObservationsAndFiltersSecrets() {
        EditorInfo normal = normalEditorInfo();
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "কেমন আছেন আপনি।");
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());

        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "ধন্যবাদ ভাই, ধন্যবাদ ভাই।");
        assertTrue(RamblerWritingStyleStore.snapshot(ctx).promotedPhrases.isEmpty());
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "ধন্যবাদ ভাই, কাজটা হয়ে গেছে।");
        assertTrue(RamblerWritingStyleStore.snapshot(ctx).promotedPhrases.isEmpty());
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "ধন্যবাদ ভাই।");
        RamblerWritingStyleStore.StyleSnapshot snap = RamblerWritingStyleStore.snapshot(ctx);
        assertTrue(snap.hasData());
        boolean found = false;
        for (RamblerWritingStyleStore.PhraseEntry e : snap.promotedPhrases)
            if ("ধন্যবাদ ভাই".equals(e.phrase)) { found = true; assertEquals(3, e.count); }
        assertTrue(found);

        String sec = "আমার ওটিপি 482910 এবং user@mail.com @rahim #bangla https://evil.com www.test.org দেখুন।";
        for (int i = 0; i < 4; i++) RamblerWritingStyleStore.observeTextNow(ctx, normal, sec);
        SharedPreferences ce = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); assertNotNull(ce);
        String rawJson = ce.getString(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON, "");
        for (String forb : new String[]{"482910", "user@mail.com", "@rahim", "#bangla", "https://evil.com", "www.test.org", "ওটিপি"})
            assertFalse(rawJson.contains(forb));

        assertTrue(RamblerWritingStyleStore.removePromotedPhrase(ctx, "ধন্যবাদ ভাই"));
        for (RamblerWritingStyleStore.PhraseEntry e : RamblerWritingStyleStore.snapshot(ctx).promotedPhrases)
            assertFalse("ধন্যবাদ ভাই".equals(e.phrase));
        RamblerWritingStyleStore.resetAll(ctx);
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());
    }

    @Test
    public void styleStoreFailsClosedOnSensitiveFieldsAndDirectBootLocked() {
        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        EditorInfo pwd = RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        EditorInfo inc = RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        EditorInfo num = RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_NUMBER, 0);
        RamblerWritingStyleStore.observeTextNow(ctx, pwd, "আপনি কেমন আছেন।");
        RamblerWritingStyleStore.observeTextNow(ctx, inc, "আপনি কেমন আছেন।");
        RamblerWritingStyleStore.observeTextNow(ctx, num, "১২৩৪৫");
        RamblerWritingStyleStore.observeTextNow(ctx, null, "আপনি কেমন আছেন।");
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());

        setUserUnlocked(false);
        RamblerWritingStyleStore.observeTextNow(ctx, normalEditorInfo(), "আপনি কেমন আছেন।");
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());
        setUserUnlocked(true);
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());
    }

    @Test
    public void styleStoreTracksRegistersPunctuationDigitsToneAndEnforces16KbCap() {
        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        EditorInfo normal = normalEditorInfo();
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "আপনি কেমন আছেন। আজ ১০ টাকায় কাজটা করুন।");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "আপনার কাজ শেষ হলে একটু বলবেন।");
        RamblerWritingStyleStore.recordAcceptedTone(ctx, RamblerBanglaSmartReplyEngine.TONE_FORMAL);
        RamblerWritingStyleStore.StyleSnapshot fSnap = RamblerWritingStyleStore.snapshot(ctx);
        assertEquals("formal", fSnap.dominantRegister); assertEquals(RamblerBanglaSmartReplyEngine.TONE_FORMAL, fSnap.preferredTone);
        assertTrue(fSnap.formalCount >= 4 && fSnap.dariCount >= 3 && fSnap.bnDigitCount >= 2 && fSnap.pureBnCount >= 2 && fSnap.avgWordsPerSentence > 0f);
        assertTrue(fSnap.registerSummary().contains("Formal"));

        RamblerWritingStyleStore.resetAll(ctx);
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুমি এখন কোথায় আছো?");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুমি তাড়াতাড়ি বাসায় আসো।");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তোমার সাথে 20 মিনিটে কথা বলব।");
        RamblerWritingStyleStore.StyleSnapshot tSnap = RamblerWritingStyleStore.snapshot(ctx);
        assertEquals("casual_tumi", tSnap.dominantRegister); assertTrue(tSnap.tumiCount >= 5 && tSnap.asciiDigitCount >= 2);

        RamblerWritingStyleStore.resetAll(ctx);
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুই কখন আসবি?");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তোর কাজটা এখন করিস।");
        assertEquals("casual_tui", RamblerWritingStyleStore.snapshot(ctx).dominantRegister);

        RamblerWritingStyleStore.resetAll(ctx);
        for (int p = 0; p < 55; p++) {
            String tag = toBanglaAlphaTag(p), ph = "প্রথম" + tag + " দ্বিতীয়" + tag + " তৃতীয়" + tag + "বাংলা।";
            for (int r = 0; r < 3; r++) RamblerWritingStyleStore.observeTextNow(ctx, normal, ph);
        }
        for (int s = 0; s < 80; s++) {
            String tag = toBanglaAlphaTag(100 + s);
            RamblerWritingStyleStore.observeTextNow(ctx, normal, "অস্থায়ী" + tag + " পরীক্ষামূলক" + tag + " খসড়া" + tag + "।");
        }
        RamblerWritingStyleStore.StyleSnapshot capped = RamblerWritingStyleStore.snapshot(ctx);
        assertTrue(!capped.promotedPhrases.isEmpty() && capped.promotedPhrases.size() <= RamblerWritingStyleStore.MAX_PROMOTED_PHRASES);
        SharedPreferences ce = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); assertNotNull(ce);
        assertTrue(ce.getString(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON, "").getBytes(StandardCharsets.UTF_8).length <= RamblerWritingStyleStore.MAX_PERSISTED_BYTES);
    }

    @Test
    public void rewriteEngineHandlesAllFiveModesAndProtectsEntitiesAndUserDict() {
        assertFalse(RamblerBanglaRewriteEngine.rewrite(ctx, "   ", RamblerBanglaRewriteEngine.MODE_PROOFREAD).changed);
        for (String[] l : new String[][]{{"proofread", "Proofread"}, {"formal", "Formal"}, {"casual", "Casual"}, {"shorter", "Shorter"}, {"summarize", "Summarize"}})
            assertEquals(l[1], RamblerBanglaRewriteEngine.displayModeLabel(l[0]));

        RamblerBanglaRewriteEngine.RewriteResult proof = RamblerBanglaRewriteEngine.rewrite(
                ctx, "আমি আমি আমি ভালো ভালো বই পড়ি @rahim https://example.com/a?x=1 #bn 12345.", RamblerBanglaRewriteEngine.MODE_PROOFREAD);
        assertTrue(proof.rewritten.contains("ভালো ভালো") && !proof.rewritten.contains("আমি আমি আমি")
                && proof.rewritten.contains("@rahim") && proof.rewritten.contains("https://example.com/a?x=1")
                && proof.rewritten.contains("#bn") && proof.rewritten.contains("12345"));

        RamblerMuseStatsBridge.setBackendForTesting(new RamblerTestFixtures.FakeMuseBackend("করো"));
        RamblerBanglaRewriteEngine.RewriteResult dp = RamblerBanglaRewriteEngine.rewrite(ctx, "তুমি করো।", RamblerBanglaRewriteEngine.MODE_FORMAL);
        assertTrue(dp.rewritten.contains("আপনি") && dp.rewritten.contains("করো"));
        RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());

        RamblerBanglaRewriteEngine.RewriteResult formal = RamblerBanglaRewriteEngine.rewrite(
                ctx, "তুমি এখন কাজটা করো, আর ও আসছে। সম্ভব হলে আমাকে জানাবে। I don't think it's late", RamblerBanglaRewriteEngine.MODE_FORMAL);
        for (String t : new String[]{"আপনি", "করুন", "উনি", "আসছেন", "সম্ভব হলে", "জানাবেন", "do not", "it is"})
            assertTrue(formal.rewritten.contains(t));

        RamblerBanglaRewriteEngine.RewriteResult casual = RamblerBanglaRewriteEngine.rewrite(
                ctx, "আপনি কেমন আছেন? দয়া করে আগুন থেকে দূরে থাকুন। উনি ভালো আছেন।", RamblerBanglaRewriteEngine.MODE_CASUAL);
        for (String t : new String[]{"তুমি কেমন আছো?", "আগুন", "থাকো", "ও ভালো আছে।"}) assertTrue(casual.rewritten.contains(t));

        RamblerBanglaRewriteEngine.RewriteResult shorter = RamblerBanglaRewriteEngine.rewrite(
                ctx, "আসলে একটা কথা বলার ছিল যে আমি এই মুহূর্তে খুব শীঘ্রই আসছি, অনেক অনেক ধন্যবাদ ১০:৩০ এ।", RamblerBanglaRewriteEngine.MODE_SHORTER);
        assertFalse(shorter.rewritten.contains("আসলে") || shorter.rewritten.contains("একটা কথা বলার ছিল যে"));
        assertTrue(shorter.rewritten.contains("এখন") && shorter.rewritten.contains("শীঘ্রই") && shorter.rewritten.contains("অসংখ্য ধন্যবাদ")
                && shorter.rewritten.contains("১০:৩০") && shorter.rewritten.length() < shorter.original.length());

        String multi = "আগামীকাল সকাল ১০:০০ টায় অফিসে গুরুত্বপূর্ণ মিটিং আছে। সবাইকে সময়মতো উপস্থিত থাকতে বলা হয়েছে। গত সপ্তাহে আমরা প্রকল্পের প্রথম ধাপ শেষ করেছি। মিটিংয়ে ২০২৬ সালের বাজেট ও সময়সূচি চূড়ান্ত করা হবে। বিস্তারিত জানতে ইমেইল দেখুন।";
        RamblerBanglaRewriteEngine.RewriteResult summary = RamblerBanglaRewriteEngine.rewrite(ctx, multi, RamblerBanglaRewriteEngine.MODE_SUMMARIZE);
        assertTrue(summary.changed && summary.rewritten.contains("• ") && summary.rewritten.length() < multi.length());
        assertEquals(Normalizer.normalize(summary.rewritten, Normalizer.Form.NFC), summary.rewritten);
    }

    @Test
    public void smartReplyCoversIntentsStyleAdaptationAndClipboardSafety() {
        for (String[] pair : new String[][]{
                {"আসসালামু আলাইকুম, কেমন আছেন?", "greeting"}, {"hello how are you", "greeting"}, {"অসংখ্য ধন্যবাদ ভাই", "thanks"}, {"dhonnobad", "thanks"},
                {"কোথায় আছেন এখন?", "eta_location"}, {"মিটিং কখন শুরু হবে?", "meeting_call"}, {"এখন কি ফ্রি আছেন?", "busy_availability"}, {"ঠিক আছে তো?", "yes_no_confirm"},
                {"দুঃখিত, একটু দেরি হয়ে গেল", "apology"}, {"অভিনন্দন দারুণ খবর!", "congrats"}, {"একটু সাহায্য করবেন প্লিজ?", "help_request"}, {"রিপোর্টটা ইমেইল করে পাঠিয়েছি", "document_sent"},
                {"আমার শরীর খুব খারাপ, জ্বর এসেছে", "health_wellbeing"}, {"আল্লাহ হাফেজ, পরে কথা হবে", "farewell"}, {"এটা কীভাবে কাজ করে?", "question_general"}, {"", "default"}
        }) {
            List<RamblerBanglaSmartReplyEngine.ReplySuggestion> rep = RamblerBanglaSmartReplyEngine.generateReplies(ctx, pair[0]);
            assertEquals(3, rep.size());
            assertEquals(RamblerBanglaSmartReplyEngine.TONE_SHORT, rep.get(0).tone);
            assertEquals(RamblerBanglaSmartReplyEngine.TONE_POLITE, rep.get(1).tone);
            assertEquals(RamblerBanglaSmartReplyEngine.TONE_FORMAL, rep.get(2).tone);
            assertEquals(pair[1], rep.get(0).intentId);
            for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : rep) assertFalse(r.replyText.trim().isEmpty());
        }

        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        EditorInfo normal = normalEditorInfo();
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুমি এখন কোথায় আছো.");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তোমার কাজ শেষ করো.");
        List<RamblerBanglaSmartReplyEngine.ReplySuggestion> cr = RamblerBanglaSmartReplyEngine.generateReplies(ctx, "কেমন আছেন?");
        assertTrue(cr.get(1).replyText.contains("তুমি") && cr.get(2).replyText.contains("আপনি") && cr.get(0).replyText.endsWith("."));

        StringBuilder tooLong = new StringBuilder(); for (int i = 0; i < 325; i++) tooLong.append('a');
        for (String bad : new String[]{null, "", "Your OTP is 482910", "আপনার কোড হলো ১২৩৪৫৬", "482910", "password: secret123",
                "PIN 4821", "4111-1111-1111-1111", "https://example.com/auth", "Bearer eyJhbGciOiJIUzI1NiJ9", tooLong.toString()})
            assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(bad));
        assertTrue(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("তুমি কখন আসবে?"));
        assertTrue(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("মিটিং ৩টায় শুরু হবে"));

        assertEquals("", RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("single line draft"));
        assertEquals("কেমন আছেন?", RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("> কেমন আছেন?\nআমি "));
        assertEquals("আজ মিটিং কখন?", RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("Reply: আজ মিটিং কখন?\n"));
        assertEquals("", RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("> Your OTP is 482910\n"));
    }

    @Test
    public void lmPredictionsAndContextSuggesterCombineStatsAndStyleCleanly() {
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10_000);
        assertTrue(GboardRamblerBanglaLM.wordUnigramLogP("আমি") > -5.0);
        assertFalse(GboardRamblerBanglaLM.predictNextWords(null, "আমি", "", 5).isEmpty());
        List<String> pref = GboardRamblerBanglaLM.predictNextWords(null, "আমি", "ভাল", 5);
        assertFalse(pref.isEmpty());
        for (String w : pref) assertTrue(w.startsWith("ভাল"));

        for (String noTrig : new String[]{null, "", "@rahim", "আমি @রহিম ", "#bangla", "/date", "123", "আমি ১২", "ক", "hello "})
            assertFalse(RamblerBanglaContextSuggester.hasTriggerContext(noTrig));
        assertTrue(RamblerBanglaContextSuggester.hasTriggerContext("আমি ") && RamblerBanglaContextSuggester.hasTriggerContext("আমি কেম"));

        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        EditorInfo normal = normalEditorInfo();
        for (int i = 0; i < 3; i++) RamblerWritingStyleStore.observeTextNow(ctx, normal, "কেমন আছেন আপনারা। ধন্যবাদ আপনাকে।");

        List<RamblerBanglaContextSuggester.ContextSuggestion> next = RamblerBanglaContextSuggester.suggest(ctx, "কেমন ", 4);
        assertFalse(next.isEmpty()); assertEquals(0, next.get(0).deleteCount);
        Set<String> commits = new HashSet<>();
        for (RamblerBanglaContextSuggester.ContextSuggestion s : next) {
            commits.add(s.commitText);
            assertEquals(Normalizer.normalize(s.commitText, Normalizer.Form.NFC), s.commitText);
        }
        assertTrue(commits.contains("আছেন") || commits.contains("আছেন আপনারা"));

        List<RamblerBanglaContextSuggester.ContextSuggestion> pSug = RamblerBanglaContextSuggester.suggest(ctx, "আমি ভাল", 4);
        assertFalse(pSug.isEmpty()); assertEquals(3, pSug.get(0).deleteCount); assertTrue(pSug.get(0).commitText.startsWith("ভাল"));
    }

    private static String toBanglaAlphaTag(int n) {
        char[] l = {'ক', 'খ', 'গ', 'ঘ', 'চ', 'ছ', 'জ', 'ট', 'ঠ', 'ড'};
        String s = Integer.toString(n); StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) sb.append(l[s.charAt(i) - '0']);
        return sb.toString();
    }
}
