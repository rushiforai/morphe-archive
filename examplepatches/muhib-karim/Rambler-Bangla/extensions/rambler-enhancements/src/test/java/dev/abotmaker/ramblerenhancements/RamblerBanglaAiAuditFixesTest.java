/*
 * Robolectric regression suite for PR3 Bangla AI & UX audit fixes.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.os.Build;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.text.Normalizer;
import java.time.Duration;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBanglaAiAuditFixesTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        resetAllRuntimes(app);
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerWritingStyleStore.setExecutorForTesting(Runnable::run);
        RamblerWritingStyleStore.resetAll(app);
        RamblerBanglaContextSuggester.clearClipboardCacheForTesting();
        RamblerAtMentionStore.clearAll(app);
        RamblerSwiftKeyShortcutsStore.clearAll(app);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());
        ShadowToast.reset();
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = FakeCandidate.class.getName();
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = FakeBuilder.class.getName();
    }

    @After public void tearDown() {
        RamblerWritingStyleStore.resetAll(app);
        RamblerWritingStyleStore.setExecutorForTesting(null);
        RamblerBanglaContextSuggester.clearClipboardCacheForTesting();
        RamblerAtMentionStore.clearAll(app);
        RamblerSwiftKeyShortcutsStore.clearAll(app);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.emptyList());
        resetAllRuntimes(app);
        ShadowToast.reset();
    }

    private static String rep(String s, int n) { return new String(new char[n]).replace("\0", s); }

    private FakeImeService ime(FakeBundle b, RecInputConn ic) {
        FakeImeService s = new FakeImeService(app, b, ic);
        s.editorInfo = textEditor("com.example.chat");
        return s;
    }

    @Test
    public void sheetExtractSentenceSnapsTruncatedLookbackAndPreservesBengaliClusters() {
        StringBuilder before512 = new StringBuilder("\u09BEংলাদেশ ");
        while (before512.length() < 512) before512.append("আমি বাংলায় গান গাই এবং প্রতিদিন সুন্দর কথা লিখি ");
        String exactBefore512 = before512.substring(0, 512);
        assertFalse(exactBefore512.contains("\u0964"));

        StringBuilder after128 = new StringBuilder("সুন্দর একটি দিন");
        while (after128.length() < 120) after128.append(" এবং ভালো");
        while (after128.length() < 126) after128.append(' ');
        after128.append("ক\u09CD");
        RamblerBanglaAiSheet.TargetTextSnapshot snap = RamblerBanglaAiSheet.extractSentenceAroundCursor(exactBefore512, after128.substring(0, 128));
        assertTrue(snap.hasTargetText());
        assertFalse(snap.cleanText.startsWith("\u09BE") || snap.cleanText.startsWith("ংলাদেশ"));
        assertFalse(snap.cleanText.endsWith("\u09CD") || snap.cleanText.endsWith("ক"));

        RamblerBanglaAiSheet.TargetTextSnapshot snappedLead = RamblerBanglaAiSheet.extractSentenceAroundCursor("দেশ " + rep("কথা ", 130), "শেষ কথা।");
        assertTrue(snappedLead.cleanText.startsWith("কথা "));
        assertFalse(snappedLead.cleanText.startsWith("দেশ "));

        StringBuilder longAfter = new StringBuilder("নতুন খবর ");
        while (longAfter.length() + 5 <= 121) longAfter.append("ভালো ");
        while (longAfter.length() < 121) longAfter.append(' ');
        longAfter.append("বাংলাদে");
        assertEquals(128, longAfter.length());
        assertFalse(RamblerBanglaAiSheet.extractSentenceAroundCursor("আজকের ", longAfter.toString()).cleanText.endsWith("বাংলাদে"));

        assertEquals("আমি স্বাধীন দেশ।", RamblerBanglaAiSheet.extractSentenceAroundCursor("আমি স\u09CD", "বাধীন দেশ।").cleanText);

        RecInputConn ic = new RecInputConn(app);
        ic.strictDelete = true;
        ic.beforeBuf.append("\u09CDষয় ").append(rep("বাংলা ", 90));
        ic.afterBuf.append("সমাপ্তি ").append(rep("কাজ ", 40)).append("প্র\u09CD");
        RamblerBanglaAiSheet.TargetTextSnapshot live = RamblerBanglaAiSheet.resolveTargetText(ime(new FakeBundle(), ic));
        assertTrue(live.hasTargetText() && !live.cleanText.startsWith("\u09CD") && !live.cleanText.endsWith("\u09CD"));
    }

    @Test
    public void sheetReplyInputDisablesFocusStealAndSupportsPasteClearAndToolbarToggle() {
        assertFalse(RamblerBanglaAiSheet.toggleFromSecondToolbar(null));
        RecInputConn ic = new RecInputConn(app);
        ic.strictDelete = true;
        ic.beforeBuf.append("তুমি কেমন আছো?");
        FakeImeService ime = ime(new FakeBundle(), ic);

        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
        assertNotNull(cm);
        cm.setPrimaryClip(ClipData.newPlainText("msg", "তুমি কখন আসবে?"));
        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, false);

        assertTrue(RamblerBanglaAiSheet.toggleFromSecondToolbar(ime));
        assertTrue(RamblerBanglaAiSheet.isShowing());

        View overlay = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.SHEET_OVERLAY_TAG);
        assertNotNull(overlay);
        EditText replyInput = overlay.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CONTEXT_INPUT);
        assertNotNull(replyInput);
        assertFalse(replyInput.isFocusable() || replyInput.isFocusableInTouchMode() || replyInput.isCursorVisible());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) assertFalse(replyInput.getShowSoftInputOnFocus());

        View pasteBtn = overlay.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_PASTE_BTN);
        View clearBtn = overlay.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CLEAR_BTN);
        ViewGroup chipsRow = overlay.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CHIPS_ROW);
        assertNotNull(pasteBtn);
        assertNotNull(clearBtn);
        assertNotNull(chipsRow);
        assertEquals("", replyInput.getText().toString());
        assertFalse(clearBtn.isEnabled());

        pasteBtn.performClick();
        assertEquals("তুমি কখন আসবে?", replyInput.getText().toString());
        assertTrue(clearBtn.isEnabled() && chipsRow.getChildCount() >= 1);
        assertEquals("Short: " + RamblerBanglaSmartReplyEngine.generateReplies(app, "তুমি কখন আসবে?").get(0).replyText,
                ((TextView) chipsRow.getChildAt(0)).getText().toString());

        clearBtn.performClick();
        assertEquals("", replyInput.getText().toString());
        assertFalse(clearBtn.isEnabled());

        cm.setPrimaryClip(ClipData.newPlainText("otp", "Your OTP is 482910"));
        pasteBtn.performClick();
        assertEquals("", replyInput.getText().toString());

        replyInput.setText("ধন্যবাদ ভাই");
        assertEquals("Short: " + RamblerBanglaSmartReplyEngine.generateReplies(app, "ধন্যবাদ ভাই").get(0).replyText,
                ((TextView) chipsRow.getChildAt(0)).getText().toString());

        cm.setPrimaryClip(ClipData.newPlainText("safe", "কেমন আছেন?"));
        ime.editorInfo = editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        pasteBtn.performClick();
        assertFalse(RamblerBanglaAiSheet.isShowing());

        ime.editorInfo = textEditor("com.example.chat");
        assertTrue(RamblerBanglaAiSheet.toggleFromSecondToolbar(ime));
        assertTrue(RamblerBanglaAiSheet.isShowing());
        assertTrue(RamblerBanglaAiSheet.toggleFromSecondToolbar(ime));
        assertFalse(RamblerBanglaAiSheet.isShowing());
    }

    @Test
    public void styleStoreEnforcesOptInCachingApplyAndStrictSecretPhraseFiltering() {
        EditorInfo normal = textEditor("com.example.chat");
        RamblerWritingStyleStore.recordAcceptedTone(app, RamblerBanglaSmartReplyEngine.TONE_FORMAL);
        RamblerWritingStyleStore.recordAcceptedTone(app, normal, RamblerBanglaSmartReplyEngine.TONE_FORMAL);
        assertFalse(RamblerWritingStyleStore.snapshot(app).hasData());

        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        for (EditorInfo ed : new EditorInfo[]{
                editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0),
                editor("com.example.chat", InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING),
                editor(null, InputType.TYPE_CLASS_NUMBER, 0), null}) {
            RamblerWritingStyleStore.recordAcceptedTone(app, ed, RamblerBanglaSmartReplyEngine.TONE_FORMAL);
        }
        assertEquals(RamblerBanglaSmartReplyEngine.TONE_POLITE, RamblerWritingStyleStore.snapshot(app).preferredTone);

        RamblerWritingStyleStore.recordAcceptedTone(app, normal, RamblerBanglaSmartReplyEngine.TONE_FORMAL);
        for (int i = 0; i < 3; i++) RamblerWritingStyleStore.observeTextNow(app, normal, "আপনি কেমন আছেন।");
        RamblerWritingStyleStore.StyleSnapshot s1 = RamblerWritingStyleStore.snapshot(app), s2 = RamblerWritingStyleStore.snapshot(app);
        assertEquals(RamblerBanglaSmartReplyEngine.TONE_FORMAL, s1.preferredTone);
        assertSame(s1, s2);

        SharedPreferences cePrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app);
        assertNotNull(cePrefs);
        cePrefs.edit().clear().commit();
        RamblerWritingStyleStore.StyleSnapshot cleared = RamblerWritingStyleStore.snapshot(app);
        assertNotSame(s1, cleared);
        assertFalse(cleared.hasData());

        RamblerWritingStyleStore.resetAll(app);
        String[] sensitives = {"আপনার কোড 482910 এখন দিন।", "আপনার কোড ৪৮২৯১০ এখন দিন।",
                "যোগাযোগ করুন alice@example.com এখানে।", "ভিজিট করুন https://secret.internal এখানে।", "তোমার গোপন পিন দ্রুত পাঠাও।"};
        for (int r = 0; r < 4; r++) for (String s : sensitives) RamblerWritingStyleStore.observeTextNow(app, normal, s);
        assertTrue(RamblerWritingStyleStore.snapshot(app).promotedPhrases.isEmpty());
        String rawJson = cePrefs.getString(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON, "");
        for (String leak : new String[]{"এখন দিন", "যোগাযোগ করুন", "ভিজিট করুন", "দ্রুত পাঠাও", "482910", "৪৮২৯১০", "alice@example.com", "secret.internal", "গোপন"}) {
            assertFalse(leak, rawJson.contains(leak));
        }
    }

    @Test
    public void contextSuggesterCachesClipboardWithTtlAndComputesRawNfdDeleteCount() {
        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
        assertNotNull(cm);
        cm.setPrimaryClip(ClipData.newPlainText("msg", "আজ কখন মিটিং?"));

        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, false);
        assertEquals("", RamblerBanglaContextSuggester.readSafeClipboardSnippetIfEnabled(app));
        assertEquals(0, RamblerBanglaContextSuggester.clipboardPrimaryReadsForTesting);

        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true);
        for (int i = 0; i < 5; i++) assertEquals("আজ কখন মিটিং?", RamblerBanglaContextSuggester.readSafeClipboardSnippetIfEnabled(app));
        assertEquals(1, RamblerBanglaContextSuggester.clipboardPrimaryReadsForTesting);

        cm.setPrimaryClip(ClipData.newPlainText("msg2", "ধন্যবাদ ভাই"));
        assertEquals("ধন্যবাদ ভাই", RamblerBanglaContextSuggester.readSafeClipboardSnippetIfEnabled(app));
        assertEquals(2, RamblerBanglaContextSuggester.clipboardPrimaryReadsForTesting);

        ShadowSystemClock.advanceBy(Duration.ofMillis(2_100));
        assertEquals("ধন্যবাদ ভাই", RamblerBanglaContextSuggester.readSafeClipboardSnippetIfEnabled(app));
        assertEquals(3, RamblerBanglaContextSuggester.clipboardPrimaryReadsForTesting);

        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10_000);
        for (Object[] c : new Object[][]{{"আমি ভাল\u09C7\u09BE", 5}, {"আমি ভ\u09AF\u09BC", 3}}) {
            String txt = (String) c[0];
            assertTrue(RamblerBanglaContextSuggester.hasTriggerContext(txt));
            List<RamblerBanglaContextSuggester.ContextSuggestion> sugg = RamblerBanglaContextSuggester.suggest(app, txt, 4);
            assertFalse(sugg.isEmpty());
            assertEquals(((Integer) c[1]).intValue(), sugg.get(0).deleteCount);
        }
    }

    @Test
    public void stripRuntimePrioritizesContextChipsAndFixesMidWordNfdAndStaleCommit() {
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10_000);
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onEffectiveTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecInputConn ic = new RecInputConn(app);
        ic.strictDelete = true;
        FakeImeService ime = ime(bundle, ic);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);

        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true);
        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        assertNotNull(prefs);
        prefs.edit().putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, true)
                .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, true).commit();
        assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(app, "ভাল", "আমার শর্টকাট"));

        ic.beforeBuf.append("আমি ভাল");
        RamblerBanglaAiSettings.writePrioritizeContextChips(app, false);
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertFalse(((RamblerAtMentionStripRuntime.NativeMentionTag) ((FakeCandidate) bundle.k.s.lastShown.get(0)).m).isContextSuggestion);

        // When prioritizeContextChips is false, onNativeAppendTextCandidates must preserve stock slot 0 + bestCandidate
        // while still blending up to 2 Bangla AI context chips into slots 1–2.
        FakeCandidate bl0 = new FakeCandidate("ভাল", null, "stock0", 1), bl1 = new FakeCandidate("ভালবাসা", null, "stock1", 1);
        assertTrue(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(delegate, Arrays.asList(bl0, bl1), bl0, false));
        assertSame(bl0, bundle.k.s.lastShown.get(0));
        assertSame(bl0, bundle.k.s.lastBest);
        assertTrue("Blended strip must surface Bangla AI chip in slot 1",
                bundle.k.s.lastShown.size() >= 2 && ((FakeCandidate) bundle.k.s.lastShown.get(1)).m instanceof RamblerAtMentionStripRuntime.NativeMentionTag t1 && t1.isContextSuggestion);

        RamblerBanglaAiSettings.writePrioritizeContextChips(app, true);
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertTrue(((RamblerAtMentionStripRuntime.NativeMentionTag) ((FakeCandidate) bundle.k.s.lastShown.get(0)).m).isContextSuggestion);

        FakeCandidate st0 = new FakeCandidate("ভাল", null, "stock0", 1), st1 = new FakeCandidate("ভালবাসা", null, "stock1", 1);
        assertTrue(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(delegate, Arrays.asList(st0, st1), st0, false));
        assertTrue(((RamblerAtMentionStripRuntime.NativeMentionTag) ((FakeCandidate) bundle.k.s.lastShown.get(0)).m).isContextSuggestion);
        assertNull(bundle.k.s.lastBest);

        ic.setText("আমি বা"); ic.afterBuf.append("ংলা যাবে");
        FakeCandidate mid = new FakeCandidate("বাংলাদেশ", null, RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("বাংলাদেশ", 2), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, mid))));
        assertEquals("আমি বাংলাদেশ", ic.getText());
        assertEquals(" যাবে", ic.afterBuf.toString());
        assertEquals(2, ic.lastDeletedLeft);
        assertEquals(3, ic.lastDeletedRight);
        assertTrue(RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime));
        assertEquals("আমি বাংলা", ic.getText());
        assertEquals(" যাবে", ic.afterBuf.toString());

        ic.setText("আমি কর\u09C7\u09BE"); ic.afterBuf.setLength(0);
        FakeCandidate nfd = new FakeCandidate("করোনা", null, RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("করোনা", 3), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, nfd))));
        assertEquals("আমি করোনা ", ic.getText());
        assertEquals(4, ic.lastDeletedLeft);

        ic.setText("আমি তুমি");
        FakeCandidate stalePfx = new FakeCandidate("ভালো", null, RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("ভালো", 2), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, stalePfx))));
        assertEquals("আমি তুমি", ic.getText());

        ic.setText("আমি কর");
        FakeCandidate staleNext = new FakeCandidate("ভালো", null, RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("ভালো", 0), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, staleNext))));
        assertEquals("আমি কর", ic.getText());
    }

    @Test
    public void rewriteEngineProtectsBanglaNounsHomographsFirstPersonAndMaskPlaceholders() {
        for (String s : new String[]{"ভালো দিন", "দুই দিন", "সারাদিন", "প্রতি দিন", "কয়েক দিন", "এই দিন", "এক দিন", "দিন ভালো যাচ্ছে।"}) {
            RamblerBanglaRewriteEngine.RewriteResult r = RamblerBanglaRewriteEngine.rewrite(app, s, RamblerBanglaRewriteEngine.MODE_CASUAL);
            assertFalse(r.rewritten.contains("দাও"));
            assertTrue(r.rewritten.contains("দিন"));
        }
        RamblerBanglaRewriteEngine.RewriteResult dinVerb = RamblerBanglaRewriteEngine.rewrite(app, "আপনি একটু সময় দিন। দয়া করে কাজটা করে দিন।", RamblerBanglaRewriteEngine.MODE_CASUAL);
        assertTrue(dinVerb.rewritten.contains("তুমি একটু সময় দাও।") && dinVerb.rewritten.contains("করে দাও।"));

        String protText = "মান ও সম্মান। গরিবকে দান। পান পাতা। আমার কাজ শেষ। আলী খান ও দুই খান বই। চাবি ও দাবি। বাঙালি ও সোনালি। ভালোভাবে এভাবে হিসাবে সকালে হোটেলে ছেলে।";
        String fProt = RamblerBanglaRewriteEngine.rewrite(app, protText, RamblerBanglaRewriteEngine.MODE_FORMAL).rewritten;
        String cProt = RamblerBanglaRewriteEngine.rewrite(app, protText, RamblerBanglaRewriteEngine.MODE_CASUAL).rewritten;
        for (String w : new String[]{"মান", "দান", "পান", "কাজ", "আলী খান", "দুই খান", "চাবি", "দাবি", "বাঙালি", "সোনালি", "ভালোভাবে", "এভাবে", "হিসাবে", "সকালে", "হোটেলে", "ছেলে"}) {
            assertTrue(w + " in formal", fProt.contains(w));
            assertTrue(w + " in casual", cProt.contains(w));
        }

        String fp = "আমি কাজ করি। আমি বলি। আমি যাই। আমি আসি। আমি দেখি। আমি ভালো দিন কাটাই। আমার পরীক্ষা হবে। আমি তোমাকে বলেছি।";
        String fFp = RamblerBanglaRewriteEngine.rewrite(app, fp, RamblerBanglaRewriteEngine.MODE_FORMAL).rewritten;
        String cFp = RamblerBanglaRewriteEngine.rewrite(app, fp, RamblerBanglaRewriteEngine.MODE_CASUAL).rewritten;
        for (String w : new String[]{"আমি কাজ করি।", "আমি বলি।", "আমি যাই।", "আমি আসি।", "আমি দেখি।", "আমি ভালো দিন কাটাই।", "আমার পরীক্ষা হবে।"}) {
            assertTrue(w, fFp.contains(w) && cFp.contains(w));
        }
        assertTrue(fFp.contains("আমি আপনাকে বলেছি।") && cFp.contains("আমি তোমাকে বলেছি।"));

        String proofed = RamblerBanglaRewriteEngine.proofreadMasked(
                "আমি আমি আমি __ENT_0__ বড় বড় গরম গরম বাঙালী করো __ENT_100__.", new HashSet<>(Arrays.asList("বাঙালী", "করো")), true);
        assertFalse(proofed.contains("আমি আমি আমি"));
        for (String w : new String[]{"__ENT_0__", "__ENT_100__", "বড় বড়", "গরম গরম", "বাঙালী", "করো"}) assertTrue(w, proofed.contains(w));
    }

    @Test
    public void banglaLmSortedUtf8PrefixIndexPredictsAccuratelyAndHandlesExactWordPrefixes() {
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10_000);
        List<String> bhalo = GboardRamblerBanglaLM.predictNextWords(null, null, "ভালো", 8);
        assertFalse(bhalo.isEmpty());
        for (String w : bhalo) {
            assertTrue(w.startsWith("ভালো") && w.length() > "ভালো".length());
            assertEquals(Normalizer.normalize(w, Normalizer.Form.NFC), w);
        }
        List<String> bangla = GboardRamblerBanglaLM.predictNextWords(null, null, "বাংলা", 6);
        assertFalse(bangla.isEmpty());
        for (String w : bangla) assertTrue(w.startsWith("বাংলা") && w.length() > "বাংলা".length());
        assertTrue(GboardRamblerBanglaLM.predictNextWords(null, null, "জজজজজ", 5).isEmpty());

        RamblerMuseStatsBridge.setBackendForTesting(new FakeMuseBackend("বাঙালী"));
        String dictProof = RamblerBanglaRewriteEngine.rewrite(app, "আমি __ENT_0__ এবং বাঙালী।", RamblerBanglaRewriteEngine.MODE_PROOFREAD).rewritten;
        assertTrue(dictProof.contains("__ENT_0__") && dictProof.contains("বাঙালী"));
    }

    @Test
    public void onInputViewStartedImmediatelyShowsSmartRepliesOnEmptyChatField() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onEffectiveTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecInputConn ic = new RecInputConn(app);
        FakeImeService ime = ime(bundle, ic);
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);

        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        idle();

        assertFalse("Empty chat field should immediately render smart replies", bundle.k.s.lastShown.isEmpty());
        Object firstTag = ((FakeCandidate) bundle.k.s.lastShown.get(0)).m;
        assertTrue(firstTag instanceof RamblerAtMentionStripRuntime.NativeMentionTag tag && tag.isSmartReply);
    }

    @Test
    public void banglaAiSmartRepliesStayOffTheEnglishKeyboardLayout() {
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true);
        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        try {
            assertNull("Smart replies must not appear on the English layout",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
            assertNull("Context chips must not appear on the English layout",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "আমি ভাল", 3, false));
            GboardRamblerLayoutPair.setToggleOn(app, true);
            assertNull("Smart replies must stay off English US even when EN/BN multilingual pairing is enabled",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
            assertNull("Context chips must stay off English US even when EN/BN multilingual pairing is enabled",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "আমি ভাল", 3, false));
            GboardRamblerScriptFix.setActiveGboardKeyboard("en-GB", "qwerty");
            assertNull("Smart replies must stay off non-US English layouts too",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XA", "qwerty");
            assertNull("Smart replies must stay off bn-XA Latin layout",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "qwerty");
            assertNotNull("Bangla layouts keep smart replies",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
        } finally {
            GboardRamblerLayoutPair.setToggleOn(app, false);
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test
    public void switchingFromBanglaToEnglishClearsStaleSmartRepliesImmediately() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onEffectiveTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecInputConn ic = new RecInputConn(app);
        FakeImeService ime = ime(bundle, ic);
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "bengali_bangladesh");
        try {
            RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
            idle();
            assertFalse("Bangla empty chat field should render smart replies", bundle.k.s.lastShown.isEmpty());
            assertTrue("Bangla empty chat field should report active candidates", bundle.lastKHasCandidates);
            int callsBefore = bundle.kCalls;

            // Switching to English must refresh the strip and dismiss stale Bangla chips via K(false).
            GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
            idle();
            assertTrue("Switching to English must trigger native strip update", bundle.kCalls > callsBefore);
            assertFalse("Switching to English must clear Bangla AI smart replies", bundle.lastKHasCandidates);
        } finally {
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test
    public void coldStartEnglishSubtypeWithPairingEnabledBlocksBanglaAiChips() {
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true);
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerLayoutPair.setToggleOn(app, true);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        android.view.inputmethod.InputMethodSubtype enSub =
                new android.view.inputmethod.InputMethodSubtype.InputMethodSubtypeBuilder()
                        .setSubtypeLocale("en_US").setLanguageTag("en-US").setSubtypeMode("keyboard").build();
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) app.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            try {
                imm.setCurrentInputMethodSubtype(enSub);
            } catch (Throwable ignored) {}
        }
        try {
            if (imm != null && imm.getCurrentInputMethodSubtype() != null) {
                assertEquals(3, GboardRamblerScriptFix.physicalSubtypeLayout3());
                assertNull("Cold-start English subtype must not leak Bangla AI chips when EN/BN pairing is enabled",
                        RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
                assertNull("Cold-start English subtype must not leak Bangla AI context chips",
                        RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "আমি ভাল", 3, false));
            }
            GboardRamblerScriptFix.jvmLayoutKind = 3;
            assertEquals(3, GboardRamblerScriptFix.physicalSubtypeLayout3());
            assertNull("Physical English subtype must block smart replies even with EN/BN pairing enabled",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "", 3, false));
            assertNull("Physical English subtype must block context chips even with EN/BN pairing enabled",
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(app, "আমি ভাল", 3, false));
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerLayoutPair.setToggleOn(app, false);
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }
}
