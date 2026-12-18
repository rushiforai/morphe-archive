/*
 * Robolectric test suite for Issue #191 on-device Bangla AI engines & stores.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.UserManager;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLM;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowUserManager;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBanglaAiEnginesTest {
    private Application ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        setUserUnlocked(true);
        clearAllPrefs();
        RamblerWritingStyleStore.resetAll(ctx);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());
        RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
    }

    @After
    public void tearDown() {
        setUserUnlocked(true);
        clearAllPrefs();
        RamblerWritingStyleStore.resetAll(ctx);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());
        RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
    }

    private void setUserUnlocked(boolean unlocked) {
        UserManager um = ctx.getSystemService(UserManager.class);
        if (um != null) {
            ShadowUserManager shadowUm = Shadows.shadowOf(um);
            shadowUm.setUserUnlocked(unlocked);
        }
    }

    private void clearAllPrefs() {
        SharedPreferences dePrefs = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (dePrefs != null) dePrefs.edit().clear().commit();
        SharedPreferences cePrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
        if (cePrefs != null) cePrefs.edit().clear().commit();
    }

    private static EditorInfo normalEditorInfo() {
        EditorInfo info = new EditorInfo();
        info.inputType = InputType.TYPE_CLASS_TEXT;
        return info;
    }

    // -------------------------------------------------------------------------
    // 1. RamblerBanglaAiSettings
    // -------------------------------------------------------------------------

    @Test
    public void settingsDefaultToPrivacySafeFalseAndRoundTripCleanly() {
        RamblerBanglaAiSettings.Snapshot defaults = RamblerBanglaAiSettings.snapshot(ctx);
        assertFalse(defaults.rewriteEnabled);
        assertFalse(defaults.smartRepliesEnabled);
        assertFalse(defaults.contextSuggestionsEnabled);
        assertFalse(defaults.styleLearningEnabled);
        assertFalse(defaults.clipboardReplyContextEnabled);
        assertFalse(defaults.prioritizeContextChips);
        assertTrue(defaults.showToolbarButton);
        assertEquals(RamblerBanglaRewriteEngine.MODE_PROOFREAD, defaults.preferredRewriteMode);
        assertFalse(defaults.anyEnabled());

        assertFalse(RamblerBanglaAiSettings.readRewriteEnabled(ctx));
        assertFalse(RamblerBanglaAiSettings.readSmartRepliesEnabled(ctx));
        assertFalse(RamblerBanglaAiSettings.readContextSuggestionsEnabled(ctx));
        assertFalse(RamblerBanglaAiSettings.readStyleLearningEnabled(ctx));
        assertTrue(RamblerBanglaAiSettings.readShowToolbarButton(ctx));
        assertFalse(RamblerBanglaAiSettings.readClipboardReplyContextEnabled(ctx));
        assertFalse(RamblerBanglaAiSettings.readPrioritizeContextChips(ctx));

        assertTrue(RamblerBanglaAiSettings.writeRewriteEnabled(ctx, true));
        assertTrue(RamblerBanglaAiSettings.writeSmartRepliesEnabled(ctx, true));
        assertTrue(RamblerBanglaAiSettings.writeContextSuggestionsEnabled(ctx, true));
        assertTrue(RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true));
        assertTrue(RamblerBanglaAiSettings.writeShowToolbarButton(ctx, false));
        assertTrue(RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(ctx, true));
        assertTrue(RamblerBanglaAiSettings.writePrioritizeContextChips(ctx, true));
        assertTrue(RamblerBanglaAiSettings.writePreferredRewriteMode(ctx, "FORMAL"));

        RamblerBanglaAiSettings.Snapshot updated = RamblerBanglaAiSettings.snapshot(ctx);
        assertTrue(updated.rewriteEnabled);
        assertTrue(updated.smartRepliesEnabled);
        assertTrue(updated.contextSuggestionsEnabled);
        assertTrue(updated.styleLearningEnabled);
        assertFalse(updated.showToolbarButton);
        assertTrue(updated.clipboardReplyContextEnabled);
        assertTrue(updated.prioritizeContextChips);
        assertEquals(RamblerBanglaRewriteEngine.MODE_FORMAL, updated.preferredRewriteMode);
        assertTrue(updated.anyEnabled());

        assertEquals(
                RamblerBanglaRewriteEngine.MODE_PROOFREAD,
                RamblerBanglaAiSettings.normalizeRewriteMode(null));
        assertEquals(
                RamblerBanglaRewriteEngine.MODE_CASUAL,
                RamblerBanglaAiSettings.normalizeRewriteMode("  Casual "));
        assertEquals(
                RamblerBanglaRewriteEngine.MODE_SHORTER,
                RamblerBanglaAiSettings.normalizeRewriteMode("short"));
        assertEquals(
                RamblerBanglaRewriteEngine.MODE_SUMMARIZE,
                RamblerBanglaAiSettings.normalizeRewriteMode("summary"));
        assertEquals(
                RamblerBanglaRewriteEngine.MODE_PROOFREAD,
                RamblerBanglaAiSettings.normalizeRewriteMode("unknown_mode"));

        RamblerBanglaAiSettings.Snapshot nullSnap = RamblerBanglaAiSettings.snapshot(null);
        assertFalse(nullSnap.anyEnabled());
    }

    // -------------------------------------------------------------------------
    // 2. RamblerWritingStyleStore
    // -------------------------------------------------------------------------

    @Test
    public void styleStorePromotesAtThreeDistinctObservationsAndFiltersSecrets() {
        EditorInfo normal = normalEditorInfo();

        // Disabled by default -> fail closed no-op
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "কেমন আছেন আপনি।");
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());

        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);

        // Repeat same phrase twice inside single commit -> still only 1 observation
        RamblerWritingStyleStore.observeTextNow(
                ctx, normal, "ধন্যবাদ ভাই, ধন্যবাদ ভাই।");
        assertTrue(RamblerWritingStyleStore.snapshot(ctx).promotedPhrases.isEmpty());

        // 2nd distinct observation -> still staging
        RamblerWritingStyleStore.observeTextNow(
                ctx, normal, "ধন্যবাদ ভাই, কাজটা হয়ে গেছে।");
        assertTrue(RamblerWritingStyleStore.snapshot(ctx).promotedPhrases.isEmpty());

        // 3rd distinct observation -> promoted!
        RamblerWritingStyleStore.observeTextNow(
                ctx, normal, "ধন্যবাদ ভাই।");
        RamblerWritingStyleStore.StyleSnapshot snap = RamblerWritingStyleStore.snapshot(ctx);
        assertTrue(snap.hasData());
        boolean foundPromoted = false;
        for (RamblerWritingStyleStore.PhraseEntry entry : snap.promotedPhrases) {
            if ("ধন্যবাদ ভাই".equals(entry.phrase)) {
                foundPromoted = true;
                assertEquals(3, entry.count);
            }
        }
        assertTrue("Expected phrase promoted on 3rd distinct observation", foundPromoted);

        // Secrets, OTPs, URLs, emails, @mentions, #tags must NEVER persist in phrases or JSON
        String secretText = "আমার ওটিপি 482910 এবং user@mail.com @rahim #bangla https://evil.com www.test.org দেখুন।";
        for (int i = 0; i < 4; i++) {
            RamblerWritingStyleStore.observeTextNow(ctx, normal, secretText);
        }
        SharedPreferences cePrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
        assertNotNull(cePrefs);
        String rawJson = cePrefs.getString(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON, "");
        assertFalse(rawJson.contains("482910"));
        assertFalse(rawJson.contains("user@mail.com"));
        assertFalse(rawJson.contains("@rahim"));
        assertFalse(rawJson.contains("#bangla"));
        assertFalse(rawJson.contains("https://evil.com"));
        assertFalse(rawJson.contains("www.test.org"));
        assertFalse(rawJson.contains("ওটিপি"));

        // Remove promoted phrase & resetAll
        assertTrue(RamblerWritingStyleStore.removePromotedPhrase(ctx, "ধন্যবাদ ভাই"));
        for (RamblerWritingStyleStore.PhraseEntry entry
                : RamblerWritingStyleStore.snapshot(ctx).promotedPhrases) {
            assertFalse("ধন্যবাদ ভাই".equals(entry.phrase));
        }

        RamblerWritingStyleStore.resetAll(ctx);
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());
    }

    @Test
    public void styleStoreFailsClosedOnSensitiveFieldsAndDirectBootLocked() {
        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);

        EditorInfo pwd = new EditorInfo();
        pwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        RamblerWritingStyleStore.observeTextNow(ctx, pwd, "আপনি কেমন আছেন।");

        EditorInfo incognito = normalEditorInfo();
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        RamblerWritingStyleStore.observeTextNow(ctx, incognito, "আপনি কেমন আছেন।");

        EditorInfo numeric = new EditorInfo();
        numeric.inputType = InputType.TYPE_CLASS_NUMBER;
        RamblerWritingStyleStore.observeTextNow(ctx, numeric, "১২৩৪৫");

        RamblerWritingStyleStore.observeTextNow(ctx, null, "আপনি কেমন আছেন।");
        assertFalse(RamblerWritingStyleStore.snapshot(ctx).hasData());

        // Direct Boot locked: CE storage unavailable -> no-op / empty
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

        RamblerWritingStyleStore.StyleSnapshot formalSnap = RamblerWritingStyleStore.snapshot(ctx);
        assertEquals("formal", formalSnap.dominantRegister);
        assertEquals(RamblerBanglaSmartReplyEngine.TONE_FORMAL, formalSnap.preferredTone);
        assertTrue(formalSnap.formalCount >= 4);
        assertTrue(formalSnap.dariCount >= 3);
        assertTrue(formalSnap.bnDigitCount >= 2);
        assertTrue(formalSnap.pureBnCount >= 2);
        assertTrue(formalSnap.avgWordsPerSentence > 0f);
        assertTrue(formalSnap.registerSummary().contains("Formal"));

        RamblerWritingStyleStore.resetAll(ctx);
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুমি এখন কোথায় আছো?");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুমি তাড়াতাড়ি বাসায় আসো।");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তোমার সাথে 20 মিনিটে কথা বলব।");
        RamblerWritingStyleStore.StyleSnapshot tumiSnap = RamblerWritingStyleStore.snapshot(ctx);
        assertEquals("casual_tumi", tumiSnap.dominantRegister);
        assertTrue(tumiSnap.tumiCount >= 5);
        assertTrue(tumiSnap.asciiDigitCount >= 2);

        RamblerWritingStyleStore.resetAll(ctx);
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুই কখন আসবি?");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তোর কাজটা এখন করিস।");
        assertEquals("casual_tui", RamblerWritingStyleStore.snapshot(ctx).dominantRegister);

        // Enforce 16 KB cap & MAX_PROMOTED_PHRASES <= 40 under heavy phrase volume
        RamblerWritingStyleStore.resetAll(ctx);
        for (int p = 0; p < 55; p++) {
            String tag = toBanglaAlphaTag(p);
            String phrase = "প্রথম" + tag + " দ্বিতীয়" + tag + " তৃতীয়" + tag + "বাংলা";
            for (int rep = 0; rep < 3; rep++) {
                RamblerWritingStyleStore.observeTextNow(ctx, normal, phrase + "।");
            }
        }
        for (int s = 0; s < 80; s++) {
            String tag = toBanglaAlphaTag(100 + s);
            String staged = "অস্থায়ী" + tag + " পরীক্ষামূলক" + tag + " খসড়া" + tag;
            RamblerWritingStyleStore.observeTextNow(ctx, normal, staged + "।");
        }
        RamblerWritingStyleStore.StyleSnapshot capped = RamblerWritingStyleStore.snapshot(ctx);
        assertTrue(!capped.promotedPhrases.isEmpty());
        assertTrue(capped.promotedPhrases.size() <= RamblerWritingStyleStore.MAX_PROMOTED_PHRASES);
        SharedPreferences cePrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
        assertNotNull(cePrefs);
        String json = cePrefs.getString(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON, "");
        assertTrue(json.getBytes(StandardCharsets.UTF_8).length <= RamblerWritingStyleStore.MAX_PERSISTED_BYTES);
    }

    // -------------------------------------------------------------------------
    // 3. RamblerBanglaRewriteEngine
    // -------------------------------------------------------------------------

    @Test
    public void rewriteEngineHandlesAllFiveModesAndProtectsEntitiesAndUserDict() {
        // Empty / null guard
        RamblerBanglaRewriteEngine.RewriteResult empty =
                RamblerBanglaRewriteEngine.rewrite(ctx, "   ", RamblerBanglaRewriteEngine.MODE_PROOFREAD);
        assertFalse(empty.changed);
        assertEquals("Proofread", RamblerBanglaRewriteEngine.displayModeLabel("proofread"));
        assertEquals("Formal", RamblerBanglaRewriteEngine.displayModeLabel("formal"));
        assertEquals("Casual", RamblerBanglaRewriteEngine.displayModeLabel("casual"));
        assertEquals("Shorter", RamblerBanglaRewriteEngine.displayModeLabel("shorter"));
        assertEquals("Summarize", RamblerBanglaRewriteEngine.displayModeLabel("summarize"));

        // Proofread: stutters, reduplication preserved, period -> dari, entities intact
        RamblerBanglaRewriteEngine.RewriteResult proof = RamblerBanglaRewriteEngine.rewrite(
                ctx,
                "আমি আমি আমি ভালো ভালো বই পড়ি @rahim https://example.com/a?x=1 #bn 12345.",
                RamblerBanglaRewriteEngine.MODE_PROOFREAD);
        assertTrue(proof.rewritten.contains("ভালো ভালো"));
        assertFalse(proof.rewritten.contains("আমি আমি আমি"));
        assertTrue(proof.rewritten.contains("@rahim"));
        assertTrue(proof.rewritten.contains("https://example.com/a?x=1"));
        assertTrue(proof.rewritten.contains("#bn"));
        assertTrue(proof.rewritten.contains("12345"));

        // User dictionary word protection
        RamblerMuseStatsBridge.setBackendForTesting(new RamblerMuseStatsBridge.Backend() {
            @Override public List<String> readWords(Context context) { return Collections.singletonList("করো"); }
            @Override public boolean addWords(Context context, Collection<String> words) { return false; }
            @Override public boolean removeWord(Context context, String word) { return false; }
            @Override public boolean clearAllWords(Context context) { return false; }
            @Override public String readCustomInstruction(Context context) { return ""; }
            @Override public boolean writeCustomInstruction(Context context, String value) { return false; }
        });
        RamblerBanglaRewriteEngine.RewriteResult dictProtected = RamblerBanglaRewriteEngine.rewrite(
                ctx, "তুমি করো।", RamblerBanglaRewriteEngine.MODE_FORMAL);
        assertTrue(dictProtected.rewritten.contains("আপনি"));
        assertTrue(dictProtected.rewritten.contains("করো"));
        RamblerMuseStatsBridge.setBackendForTesting(null);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());

        // Formal mode: pronouns, verbs, 3rd person ও->উনি, conditional লে preserved, English contractions
        RamblerBanglaRewriteEngine.RewriteResult formal = RamblerBanglaRewriteEngine.rewrite(
                ctx,
                "তুমি এখন কাজটা করো, আর ও আসছে। সম্ভব হলে আমাকে জানাবে। I don't think it's late",
                RamblerBanglaRewriteEngine.MODE_FORMAL);
        assertTrue(formal.rewritten.contains("আপনি"));
        assertTrue(formal.rewritten.contains("করুন"));
        assertTrue(formal.rewritten.contains("উনি"));
        assertTrue(formal.rewritten.contains("আসছেন"));
        assertTrue(formal.rewritten.contains("সম্ভব হলে"));
        assertTrue(formal.rewritten.contains("জানাবেন"));
        assertTrue(formal.rewritten.contains("do not"));
        assertTrue(formal.rewritten.contains("it is"));

        // Casual mode: reverse আপনি->তুমি, উনি->ও, verbs, safe noun আগুন intact
        RamblerBanglaRewriteEngine.RewriteResult casual = RamblerBanglaRewriteEngine.rewrite(
                ctx,
                "আপনি কেমন আছেন? দয়া করে আগুন থেকে দূরে থাকুন। উনি ভালো আছেন।",
                RamblerBanglaRewriteEngine.MODE_CASUAL);
        assertTrue(casual.rewritten.contains("তুমি কেমন আছো?"));
        assertTrue(casual.rewritten.contains("আগুন"));
        assertTrue(casual.rewritten.contains("থাকো"));
        assertTrue(casual.rewritten.contains("ও ভালো আছে।"));

        // Shorter mode: filler removal + verbose phrase compression + entity preservation
        RamblerBanglaRewriteEngine.RewriteResult shorter = RamblerBanglaRewriteEngine.rewrite(
                ctx,
                "আসলে একটা কথা বলার ছিল যে আমি এই মুহূর্তে খুব শীঘ্রই আসছি, অনেক অনেক ধন্যবাদ ১০:৩০ এ।",
                RamblerBanglaRewriteEngine.MODE_SHORTER);
        assertFalse(shorter.rewritten.contains("আসলে"));
        assertFalse(shorter.rewritten.contains("একটা কথা বলার ছিল যে"));
        assertTrue(shorter.rewritten.contains("এখন"));
        assertTrue(shorter.rewritten.contains("শীঘ্রই"));
        assertTrue(shorter.rewritten.contains("অসংখ্য ধন্যবাদ"));
        assertTrue(shorter.rewritten.contains("১০:৩০"));
        assertTrue(shorter.rewritten.length() < shorter.original.length());

        // Summarize mode: >=4 sentences -> concise bullets preserving order & key entities
        String multi = "আগামীকাল সকাল ১০:০০ টায় অফিসে গুরুত্বপূর্ণ মিটিং আছে। "
                + "সবাইকে সময়মতো উপস্থিত থাকতে বলা হয়েছে। "
                + "গত সপ্তাহে আমরা প্রকল্পের প্রথম ধাপ শেষ করেছি। "
                + "মিটিংয়ে ২০২৬ সালের বাজেট ও সময়সূচি চূড়ান্ত করা হবে। "
                + "বিস্তারিত জানতে ইমেইল দেখুন।";
        RamblerBanglaRewriteEngine.RewriteResult summary = RamblerBanglaRewriteEngine.rewrite(
                ctx, multi, RamblerBanglaRewriteEngine.MODE_SUMMARIZE);
        assertTrue(summary.changed);
        assertTrue(summary.rewritten.contains("• "));
        assertTrue(summary.rewritten.length() < multi.length());
        assertEquals(Normalizer.normalize(summary.rewritten, Normalizer.Form.NFC), summary.rewritten);
    }

    // -------------------------------------------------------------------------
    // 4. RamblerBanglaSmartReplyEngine
    // -------------------------------------------------------------------------

    @Test
    public void smartReplyCoversIntentsStyleAdaptationAndClipboardSafety() {
        String[][] samples = {
                {"আসসালামু আলাইকুম, কেমন আছেন?", "greeting"},
                {"hello how are you", "greeting"},
                {"অসংখ্য ধন্যবাদ ভাই", "thanks"},
                {"dhonnobad", "thanks"},
                {"কোথায় আছেন এখন?", "eta_location"},
                {"মিটিং কখন শুরু হবে?", "meeting_call"},
                {"এখন কি ফ্রি আছেন?", "busy_availability"},
                {"ঠিক আছে তো?", "yes_no_confirm"},
                {"দুঃখিত, একটু দেরি হয়ে গেল", "apology"},
                {"অভিনন্দন দারুণ খবর!", "congrats"},
                {"একটু সাহায্য করবেন প্লিজ?", "help_request"},
                {"রিপোর্টটা ইমেইল করে পাঠিয়েছি", "document_sent"},
                {"আমার শরীর খুব খারাপ, জ্বর এসেছে", "health_wellbeing"},
                {"আল্লাহ হাফেজ, পরে কথা হবে", "farewell"},
                {"এটা কীভাবে কাজ করে?", "question_general"},
                {"", "default"}
        };
        for (String[] pair : samples) {
            List<RamblerBanglaSmartReplyEngine.ReplySuggestion> replies =
                    RamblerBanglaSmartReplyEngine.generateReplies(ctx, pair[0]);
            assertEquals(3, replies.size());
            assertEquals(RamblerBanglaSmartReplyEngine.TONE_SHORT, replies.get(0).tone);
            assertEquals(RamblerBanglaSmartReplyEngine.TONE_POLITE, replies.get(1).tone);
            assertEquals(RamblerBanglaSmartReplyEngine.TONE_FORMAL, replies.get(2).tone);
            assertEquals("Failed intent for: " + pair[0], pair[1], replies.get(0).intentId);
            for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : replies) {
                assertFalse(r.replyText.trim().isEmpty());
            }
        }

        // Adapt register & period habit from style store
        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        EditorInfo normal = normalEditorInfo();
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তুমি এখন কোথায় আছো.");
        RamblerWritingStyleStore.observeTextNow(ctx, normal, "তোমার কাজ শেষ করো.");

        List<RamblerBanglaSmartReplyEngine.ReplySuggestion> casualReplies =
                RamblerBanglaSmartReplyEngine.generateReplies(ctx, "কেমন আছেন?");
        assertTrue(casualReplies.get(1).replyText.contains("তুমি"));
        assertTrue(casualReplies.get(2).replyText.contains("আপনি"));
        assertTrue(casualReplies.get(0).replyText.endsWith("."));

        // Clipboard safety guard (fail-closed on secrets)
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(null));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(""));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("Your OTP is 482910"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("আপনার কোড হলো ১২৩৪৫৬"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("482910"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("password: secret123"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("PIN 4821"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("4111-1111-1111-1111"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("https://example.com/auth"));
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("Bearer eyJhbGciOiJIUzI1NiJ9"));
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < 325; i++) tooLong.append('a');
        assertFalse(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(tooLong.toString()));

        assertTrue(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("তুমি কখন আসবে?"));
        assertTrue(RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate("মিটিং ৩টায় শুরু হবে"));

        // Safe quoted context extraction
        assertEquals("", RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("single line draft"));
        assertEquals(
                "কেমন আছেন?",
                RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("> কেমন আছেন?\nআমি "));
        assertEquals(
                "আজ মিটিং কখন?",
                RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("Reply: আজ মিটিং কখন?\n"));
        assertEquals(
                "",
                RamblerBanglaSmartReplyEngine.extractSafeQuotedContext("> Your OTP is 482910\n"));
    }

    // -------------------------------------------------------------------------
    // 5. GboardRamblerBanglaLM + RamblerBanglaContextSuggester
    // -------------------------------------------------------------------------

    @Test
    public void lmPredictionsAndContextSuggesterCombineStatsAndStyleCleanly() {
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10_000);
        assertTrue(GboardRamblerBanglaLM.wordUnigramLogP("আমি") > -5.0);

        List<String> bigramNext = GboardRamblerBanglaLM.predictNextWords(null, "আমি", "", 5);
        assertFalse(bigramNext.isEmpty());

        List<String> prefixPred = GboardRamblerBanglaLM.predictNextWords(null, "আমি", "ভাল", 5);
        assertFalse(prefixPred.isEmpty());
        for (String w : prefixPred) {
            assertTrue("Expected prefix match for ভাল, got: " + w, w.startsWith("ভাল"));
        }

        // Trigger context checks & non-interference with @ / # / / / 0-9 strip triggers
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext(null));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext(""));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("@rahim"));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("আমি @রহিম "));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("#bangla"));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("/date"));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("123"));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("আমি ১২"));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("ক"));
        assertFalse(RamblerBanglaContextSuggester.hasTriggerContext("hello "));

        assertTrue(RamblerBanglaContextSuggester.hasTriggerContext("আমি "));
        assertTrue(RamblerBanglaContextSuggester.hasTriggerContext("আমি কেম"));

        // Promoted style phrase + formal register preference boost
        RamblerBanglaAiSettings.writeStyleLearningEnabled(ctx, true);
        EditorInfo normal = normalEditorInfo();
        for (int i = 0; i < 3; i++) {
            RamblerWritingStyleStore.observeTextNow(ctx, normal, "কেমন আছেন আপনারা। ধন্যবাদ আপনাকে।");
        }

        List<RamblerBanglaContextSuggester.ContextSuggestion> nextSuggestions =
                RamblerBanglaContextSuggester.suggest(ctx, "কেমন ", 4);
        assertFalse(nextSuggestions.isEmpty());
        assertEquals(0, nextSuggestions.get(0).deleteCount);
        Set<String> commits = new HashSet<>();
        for (RamblerBanglaContextSuggester.ContextSuggestion s : nextSuggestions) {
            commits.add(s.commitText);
            assertEquals(Normalizer.normalize(s.commitText, Normalizer.Form.NFC), s.commitText);
        }
        assertTrue("Expected formal/style continuation 'আছেন' or 'আছেন আপনারা'",
                commits.contains("আছেন") || commits.contains("আছেন আপনারা"));

        List<RamblerBanglaContextSuggester.ContextSuggestion> prefixSuggestions =
                RamblerBanglaContextSuggester.suggest(ctx, "আমি ভাল", 4);
        assertFalse(prefixSuggestions.isEmpty());
        assertEquals(3, prefixSuggestions.get(0).deleteCount);
        assertTrue(prefixSuggestions.get(0).commitText.startsWith("ভাল"));
    }

    private static String toBanglaAlphaTag(int n) {
        char[] letters = {'ক', 'খ', 'গ', 'ঘ', 'চ', 'ছ', 'জ', 'ট', 'ঠ', 'ড'};
        String s = Integer.toString(n);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            sb.append(letters[s.charAt(i) - '0']);
        }
        return sb.toString();
    }
}
