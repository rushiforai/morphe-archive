package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.*;
import android.content.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import java.util.*;
import org.json.JSONObject;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBanglaAiUiIntegrationTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); RamblerTestFixtures.resetAllRuntimes(app); RamblerFlagRuntime.seedApplicationContext(app);
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false); RamblerWritingStyleStore.setExecutorForTesting(Runnable::run);
        RamblerWritingStyleStore.resetAll(app); RamblerAtMentionStore.clearAll(app); RamblerSwiftKeyShortcutsStore.clearAll(app); ShadowToast.reset();
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = FakeCandidate.class.getName(); RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = FakeBuilder.class.getName();
    }

    @After public void tearDown() {
        RamblerWritingStyleStore.resetAll(app); RamblerWritingStyleStore.setExecutorForTesting(null);
        RamblerAtMentionStore.clearAll(app); RamblerSwiftKeyShortcutsStore.clearAll(app); RamblerTestFixtures.resetAllRuntimes(app); ShadowToast.reset();
    }

    private static void toggleRow(View root, String title) {
        Switch sw = RamblerTestFixtures.findSwitchForRowText(root, title); assertNotNull("Missing switch row: " + title, sw);
        ((View) sw.getParent().getParent()).performClick(); RamblerTestFixtures.idle();
    }

    @Test public void banglaAiSectionAvailableIndependentOfOfflineFlagWithSearchAndHubBadge() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable()); assertTrue(RamblerEnhancementsActivity.isSectionAvailable(RamblerEnhancementsActivity.SECTION_BANGLA_AI));
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        assertTrue(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable()); assertTrue(RamblerEnhancementsActivity.isSectionAvailable(RamblerEnhancementsActivity.SECTION_BANGLA_AI));
        assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA_AI, RamblerEnhancementsActivity.normalizeSection("bangla_ai"));
        assertEquals("On-Device Bangla AI", RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_BANGLA_AI));

        for (String q : Arrays.asList("bangla ai", "rewrite", "smart reply", "writing profile")) {
            boolean matched = false; for (RamblerEnhancementsActivity.SettingsSearchEntry e : RamblerEnhancementsActivity.searchSettings(q)) if (RamblerEnhancementsActivity.SECTION_BANGLA_AI.equals(e.section)) { matched = true; break; }
            assertTrue("Expected search query '" + q + "' to match SECTION_BANGLA_AI", matched);
        }
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        try {
            RamblerEnhancementsActivity hub = ctrl.get(); RamblerTestFixtures.idle();
            String t1 = RamblerTestFixtures.collectText(hub.findViewById(android.R.id.content)); assertTrue(t1.contains("On-Device Bangla AI") && t1.contains("Off"));
            RamblerBanglaAiSettings.writeRewriteEnabled(app, true); RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
            hub.refreshUiForTesting(true); RamblerTestFixtures.idle(); assertTrue(RamblerTestFixtures.collectText(hub.findViewById(android.R.id.content)).contains("2 active"));
        } finally { RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null); ctrl.pause().stop().destroy(); }
    }

    @Test public void banglaAiSectionAllTogglesDefaultOffSubControlsAndProfileInspectorDialogsWork() {
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, new Intent(app, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_BANGLA_AI)).setup();
        try {
            RamblerEnhancementsActivity act = ctrl.get(); RamblerTestFixtures.idle(); View root = act.findViewById(android.R.id.content);
            String init = RamblerTestFixtures.collectText(root); assertTrue(init.contains("100% local on-device") && init.contains("Strictly opt-in"));
            List<Switch> sw0 = RamblerTestFixtures.findViews(root, Switch.class); assertEquals(4, sw0.size()); for (Switch sw : sw0) assertFalse(sw.isChecked());

            int minPx = RamblerUiFactory.dp(act, 48); View viewBtn = root.findViewWithTag(RamblerBanglaAiSection.TAG_VIEW_PHRASES_BTN), resetBtn = root.findViewWithTag(RamblerBanglaAiSection.TAG_RESET_PROFILE_BTN);
            assertNotNull(viewBtn); assertNotNull(resetBtn); assertTrue(viewBtn.getMinimumHeight() >= minPx && resetBtn.getMinimumHeight() >= minPx);
            assertNotNull(viewBtn.getContentDescription()); assertNotNull(resetBtn.getContentDescription());

            toggleRow(root, "Offline Bangla Rewrite & Summarize"); assertTrue(RamblerBanglaAiSettings.readRewriteEnabled(act));
            String afterRw = RamblerTestFixtures.collectText(act.findViewById(android.R.id.content)); assertTrue(afterRw.contains("Default rewrite mode") && afterRw.contains("Show Bangla AI toolbar button"));
            toggleRow(act.findViewById(android.R.id.content), "Bangla Smart Replies (Short / Polite / Formal)"); assertTrue(RamblerBanglaAiSettings.readSmartRepliesEnabled(act));
            Switch clipSw = RamblerTestFixtures.findSwitchForRowText(act.findViewById(android.R.id.content), "Use safe clipboard text as reply prompt"); assertNotNull(clipSw); assertFalse(clipSw.isChecked());
            toggleRow(act.findViewById(android.R.id.content), "Context-Aware Suggestions"); assertTrue(RamblerBanglaAiSettings.readContextSuggestionsEnabled(act));
            assertTrue(RamblerTestFixtures.collectText(act.findViewById(android.R.id.content)).contains("Prioritize Bangla context chips"));
            toggleRow(act.findViewById(android.R.id.content), "Personal Writing-Style Learning"); assertTrue(RamblerBanglaAiSettings.readStyleLearningEnabled(act));

            EditorInfo ed = RamblerTestFixtures.textEditor(null);
            for (int i = 0; i < RamblerWritingStyleStore.PROMOTION_THRESHOLD; i++) RamblerWritingStyleStore.observeTextNow(act, ed, "আপনি কেমন আছেন, একটু জানাবেন।");
            RamblerWritingStyleStore.StyleSnapshot pop = RamblerWritingStyleStore.snapshot(act); assertTrue(pop.hasData() && !pop.promotedPhrases.isEmpty());
            int initCnt = pop.promotedPhrases.size(); String firstPhrase = pop.promotedPhrases.get(0).phrase;
            act.refreshUiForTesting(true); RamblerTestFixtures.idle();
            View card = act.findViewById(android.R.id.content).findViewWithTag(RamblerBanglaAiSection.TAG_PROFILE_CARD); assertNotNull(card);
            String cardTxt = RamblerTestFixtures.collectText(card); assertTrue(cardTxt.contains("3 samples") && cardTxt.contains("Dari"));

            act.findViewById(android.R.id.content).findViewWithTag(RamblerBanglaAiSection.TAG_VIEW_PHRASES_BTN).performClick(); RamblerTestFixtures.idle();
            AlertDialog dlg = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(dlg); assertTrue(dlg.isShowing());
            View dlgRoot = dlg.findViewById(android.R.id.content); assertNotNull(dlgRoot); assertTrue(RamblerTestFixtures.collectText(dlgRoot).contains(firstPhrase));
            TextView remBtn = RamblerTestFixtures.findTextExact(dlgRoot, "Remove"); assertNotNull(remBtn);
            assertTrue(remBtn.getMinimumHeight() >= minPx); assertNotNull(remBtn.getContentDescription()); assertTrue(((View) remBtn.getParent()).getMinimumHeight() >= minPx);
            remBtn.performClick(); RamblerTestFixtures.idle();
            RamblerWritingStyleStore.StyleSnapshot afterOne = RamblerWritingStyleStore.snapshot(act); assertEquals(initCnt - 1, afterOne.promotedPhrases.size());
            for (RamblerWritingStyleStore.PhraseEntry e : afterOne.promotedPhrases) assertNotEquals(firstPhrase, e.phrase);
            for (int i = 0; i < initCnt + 2; i++) { TextView nb = RamblerTestFixtures.findTextExact(dlgRoot, "Remove"); if (nb == null) break; nb.performClick(); RamblerTestFixtures.idle(); }
            assertTrue(RamblerWritingStyleStore.snapshot(act).promotedPhrases.isEmpty()); assertTrue(RamblerTestFixtures.collectText(dlgRoot).contains("No promoted phrases learned yet")); dlg.dismiss();

            act.findViewById(android.R.id.content).findViewWithTag(RamblerBanglaAiSection.TAG_RESET_PROFILE_BTN).performClick(); RamblerTestFixtures.idle();
            AlertDialog rDlg = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(rDlg); assertTrue(rDlg.isShowing());
            Button ok = rDlg.getButton(AlertDialog.BUTTON_POSITIVE); assertNotNull(ok); ok.performClick(); RamblerTestFixtures.idle();
            assertFalse(RamblerWritingStyleStore.snapshot(act).hasData()); assertTrue(RamblerBanglaAiSettings.readStyleLearningEnabled(act));
        } finally { ctrl.pause().stop().destroy(); }
    }

    @Test public void banglaAiSheetFailsClosedOnPasswordAndIncognitoWithoutReadingOrMutating() {
        RecInputConn ic = new RecInputConn(app); ic.setText("secret123"); FakeImeService ime = new FakeImeService(app, new FakeBundle(), ic);
        for (EditorInfo ei : new EditorInfo[]{RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0), RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)}) {
            ShadowToast.reset(); ime.editorInfo = ei; assertFalse(RamblerBanglaAiSheet.show(ime) || RamblerBanglaAiSheet.isShowing()); assertEquals(0, ic.readCalls); assertEquals(0, ic.mutateCalls);
        }
        assertFalse(RamblerBanglaAiSheet.replaceTargetText(ime, 3, "foo", "123")); assertEquals("secret123", ic.getText());
        ime.editorInfo = RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertFalse(RamblerBanglaAiSheet.show(ime)); assertEquals("On-Device Bangla AI disabled in password/incognito fields", ShadowToast.getTextOfLatestToast());
    }

    @Test public void banglaAiSheetShowsPreviewReplacesSelectionAndArmsStripUndoAndSmartReplies() {
        RecInputConn ic = new RecInputConn(app); ic.strictDelete = true; ic.setText("আমি আসছি "); ic.selected = "তুমি কেমন আছো .";
        FakeImeService ime = new FakeImeService(app, new FakeBundle(), ic); EditorInfo editor = RamblerTestFixtures.textEditor("com.example.chat"); editor.fieldId = 101;
        ime.editorInfo = editor; RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);

        assertTrue(RamblerBanglaAiSheet.toggleFromSecondToolbar(ime) && RamblerBanglaAiSheet.isShowing());
        View ov = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.SHEET_OVERLAY_TAG); assertNotNull(ov);
        View formal = ov.findViewWithTag("bangla_ai_mode_" + RamblerBanglaRewriteEngine.MODE_FORMAL); assertNotNull(formal); formal.performClick();
        String expFormal = RamblerBanglaRewriteEngine.rewrite(app, "তুমি কেমন আছো .", RamblerBanglaRewriteEngine.MODE_FORMAL).rewritten;
        TextView prev = ov.findViewWithTag(RamblerBanglaAiSheet.TAG_PREVIEW_TEXT); assertNotNull(prev); assertTrue(prev.getText().toString().contains(expFormal));
        View repBtn = ov.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLACE_BTN); assertNotNull(repBtn); assertTrue(repBtn.isEnabled()); repBtn.performClick();
        assertFalse(RamblerBanglaAiSheet.isShowing()); assertEquals("আমি আসছি " + expFormal, ic.getText()); assertEquals("", ic.selected);
        RamblerAtMentionStripRuntime.PendingAiRewriteUndo undo = RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting();
        assertNotNull(undo); assertEquals("তুমি কেমন আছো .", undo.originalText); assertEquals(expFormal, undo.rewrittenText);

        ic.setText("প্রথম বাক্য। আমার নাম করিম."); RamblerBanglaAiSheet.TargetTextSnapshot tgt = RamblerBanglaAiSheet.resolveTargetText(ime);
        assertFalse(tgt.fromSelection); assertEquals("আমার নাম করিম.", tgt.cleanText);
        assertTrue(RamblerBanglaAiSheet.replaceTargetText(ime, tgt.deleteBefore, "আমার নাম করিম।", tgt.originalRaw)); assertEquals("প্রথম বাক্য। আমার নাম করিম।", ic.getText());

        ic.setText("তুমি কেমন আছো ."); assertTrue(RamblerBanglaAiSheet.show(ime));
        EditorInfo other = RamblerTestFixtures.textEditor("com.example.other"); other.fieldId = 999; ime.editorInfo = other;
        ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLACE_BTN).performClick(); assertEquals("তুমি কেমন আছো .", ic.getText()); RamblerBanglaAiSheet.dismiss(); ime.editorInfo = editor;

        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE); assertNotNull(cm);
        cm.setPrimaryClip(ClipData.newPlainText("msg", "আজ কখন আসবেন?")); ic.setText("");
        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, false); assertTrue(RamblerBanglaAiSheet.show(ime));
        assertEquals("", ((EditText) ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CONTEXT_INPUT)).getText().toString()); RamblerBanglaAiSheet.dismiss();

        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true); assertTrue(RamblerBanglaAiSheet.show(ime));
        assertEquals("আজ কখন আসবেন?", ((EditText) ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CONTEXT_INPUT)).getText().toString());
        ViewGroup row = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CHIPS_ROW); assertNotNull(row); assertTrue(row.getChildCount() >= 1);
        List<RamblerBanglaSmartReplyEngine.ReplySuggestion> replies = RamblerBanglaSmartReplyEngine.generateReplies(app, "আজ কখন আসবেন?");
        assertFalse(replies.isEmpty()); row.getChildAt(0).performClick(); assertFalse(RamblerBanglaAiSheet.isShowing()); assertEquals(replies.get(0).replyText, ic.getText());
        assertTrue(RamblerBanglaAiSheet.show(ime)); ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_SETTINGS_BTN).performClick(); assertFalse(RamblerBanglaAiSheet.isShowing());
        Intent launched = Shadows.shadowOf(app).getNextStartedActivity(); assertNotNull(launched); assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA_AI, launched.getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
    }

    private static FakeCandidate firstStripCandidate(FakeImeService ime) {
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(new FakeDelegate(ime.bundle), 3));
        return (FakeCandidate) ime.bundle.k.s.lastShown.get(0);
    }

    private static void tapStripCandidate(FakeImeService ime, FakeCandidate candidate) {
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(
                new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, candidate))));
    }

    @Test public void englishPhraseTapAfterSpacesAppendsWithoutDeletingAndBackspaceRestoresInput() {
        GboardRamblerScriptFix.setActiveGboardLocale("en-US");
        RecInputConn ic = new RecInputConn(app);
        FakeImeService ime = new FakeImeService(app, new FakeBundle(), ic);
        ime.editorInfo = RamblerTestFixtures.textEditor(null);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        for (String spaces : new String[]{"", " ", "  "}) {
            String prefix = "I wanted to" + spaces;
            ic.setText(prefix);
            ic.resetCounts();
            FakeCandidate candidate = firstStripCandidate(ime);
            assertEquals("say that", candidate.a.toString());
            tapStripCandidate(ime, candidate);
            assertEquals(prefix + (spaces.isEmpty() ? " " : "") + "say that ", ic.getText());
            assertEquals(0, ic.deleteCalls);
            assertTrue(RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime));
            assertEquals(prefix, ic.getText());
        }
        assertTrue(RamblerEnglishPhraseSuggester.suggest("I wanted to. ", 1).isEmpty());
    }

    @Test public void englishPhraseFinishesComposingWordThenSentenceWithoutLearning() {
        GboardRamblerScriptFix.setActiveGboardLocale("en-US");
        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        EditText editor = new EditText(app);
        String prefix = "I wanted to sa";
        editor.setText(prefix);
        editor.setSelection(prefix.length());
        FakeImeService ime = new FakeImeService(app, new FakeBundle(), null);
        ime.customIc = editor.onCreateInputConnection(new EditorInfo());
        ime.editorInfo = RamblerTestFixtures.textEditor(null);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        assertTrue(ime.customIc.setComposingRegion(prefix.length() - 2, prefix.length()));
        tapStripCandidate(ime, firstStripCandidate(ime));
        assertEquals("I wanted to say that ", editor.getText().toString());
        tapStripCandidate(ime, firstStripCandidate(ime));
        assertEquals("I wanted to say that I really appreciate it. ", editor.getText().toString());
        assertFalse(RamblerWritingStyleStore.snapshot(app).hasData());
        assertTrue(RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime));
        assertEquals("I wanted to say that ", editor.getText().toString());
    }

    @Test public void englishPhraseRechecksKeyboardAndCursorAndNeverDeletesEditorText() {
        RecInputConn ic = new RecInputConn(app);
        FakeImeService ime = new FakeImeService(app, new FakeBundle(), ic);
        ime.editorInfo = RamblerTestFixtures.textEditor(null);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        ic.setText("I wanted to");
        GboardRamblerScriptFix.setActiveGboardLocale("en-US");
        FakeCandidate candidate = firstStripCandidate(ime);
        for (String locale : new String[]{null, "bn-BD", "bn-XU", "bn-XA", "fr-FR"}) {
            GboardRamblerScriptFix.setActiveGboardLocale(locale);
            assertNull(RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(ime, ic.getText(), 3, false));
            tapStripCandidate(ime, candidate);
        }
        GboardRamblerScriptFix.setActiveGboardLocale("en-US");
        ic.afterBuf.append("day");
        tapStripCandidate(ime, candidate);
        assertEquals("day", ic.afterBuf.toString());
        ic.afterBuf.setLength(0);
        ic.selected = "selection";
        tapStripCandidate(ime, candidate);
        assertEquals("selection", ic.selected);
        ic.selected = "";
        ic.rejectNextCommit = true;
        tapStripCandidate(ime, candidate);
        assertEquals("I wanted to", ic.getText());
        ic.rejectNextCommit = false;
        ic.setText("I wanted to ");
        candidate = firstStripCandidate(ime);
        ic.setText("Some other text ");
        tapStripCandidate(ime, candidate);
        assertEquals("Some other text ", ic.getText());
        assertEquals(0, ic.mutateCalls);
        ic.setText("I hope ");
        ic.afterBuf.append(". Next");
        tapStripCandidate(ime, firstStripCandidate(ime));
        assertEquals("I hope you're doing well. Next", ic.getText() + ic.afterBuf);
        assertEquals(0, ic.deleteCalls);
    }

    @Test @Config(sdk = {30, 35}) public void translationUndoInEditTextRespectsCaretAndSelection() {
        EditText editor = new EditText(app);
        editor.setText("Prefix: Hello. Next");
        editor.setSelection(9);
        var ic = editor.onCreateInputConnection(new EditorInfo());
        assertNotNull(ic);
        assertFalse(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "Hello.", "হ্যালো।"));
        assertEquals("Prefix: Hello. Next", editor.getText().toString());
        editor.setSelection(15);
        assertTrue(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "Hello.", "হ্যালো।"));
        assertEquals("Prefix: হ্যালো। Next", editor.getText().toString());
        editor.setSelection(8, "Prefix: হ্যালো।".length());
        assertTrue(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "হ্যালো।", "Hello."));
        assertEquals("Prefix: Hello. Next", editor.getText().toString());
    }

    @Test public void translationUndoPreservesRawTextAndSurroundingContent() {
        RecInputConn ic = new RecInputConn(app);
        String raw = "cafe\u0301";
        ic.setText("Prefix: কফি ");
        ic.afterBuf.append("next");
        ic.rejectNextCommit = true;
        assertFalse(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "কফি", raw));
        assertEquals("Prefix: কফি ", ic.getText());
        assertEquals("", ic.selected);
        assertEquals("next", ic.afterBuf.toString());
        assertEquals(0, ic.deleteCalls);
        ic.rejectNextCommit = false;
        assertTrue(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "কফি", raw));
        assertEquals("Prefix: " + raw + " ", ic.getText());
        assertEquals("next", ic.afterBuf.toString());
        assertFalse(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "কফি", raw));
    }

    @Test public void nativeStripSupportsSmartRepliesContextChipsAiRewriteUndoAndFailsClosed() {
        FakeBundle bundle = new FakeBundle(); FakeDelegate del = new FakeDelegate(bundle); bundle.onEffectiveTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5);
        RecInputConn ic = new RecInputConn(app); ic.strictDelete = true; FakeImeService ime = new FakeImeService(app, bundle, ic);
        EditorInfo editor = RamblerTestFixtures.textEditor(null); ime.editorInfo = editor; RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);

        RamblerAtMentionStore.setEnabled(app, false); SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (prefs != null) prefs.edit().putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false).commit();
        assertFalse(RamblerAtMentionStripRuntime.isStripFeatureActive(app));
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true); RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true); assertTrue(RamblerAtMentionStripRuntime.isStripFeatureActive(ime));
        ic.setText(""); assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5)); assertFalse(bundle.k.s.lastShown.isEmpty());
        FakeCandidate replyCand = (FakeCandidate) bundle.k.s.lastShown.get(0); RamblerAtMentionStripRuntime.NativeMentionTag rTag = (RamblerAtMentionStripRuntime.NativeMentionTag) replyCand.m;
        assertTrue(rTag.isSmartReply && RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, replyCand))));
        RamblerTestFixtures.idle(); assertEquals(rTag.commitText, ic.getText());

        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true); ic.setText("আমি ");
        FakeCandidate nwCand = new FakeCandidate("ভালো", null, RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("ভালো", 0), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, nwCand))));
        assertEquals("আমি ভালো ", ic.getText()); assertTrue(RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime)); assertEquals("আমি ", ic.getText());

        ic.setText("আমি বা"); FakeCandidate pxCand = new FakeCandidate("বাংলাদেশ", null, RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("বাংলাদেশ", 2), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, pxCand))));
        assertEquals("আমি বাংলাদেশ ", ic.getText()); assertEquals(2, ic.lastDeletedLeft);
        assertTrue(RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime)); assertEquals("আমি বা", ic.getText());

        ic.setText("আমি "); assertTrue(RamblerBanglaContextSuggester.hasTriggerContext(ic.getText()) && RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        RamblerAtMentionStripRuntime.NativeMentionTag nTag = (RamblerAtMentionStripRuntime.NativeMentionTag) ((FakeCandidate) bundle.k.s.lastShown.get(0)).m;
        assertTrue(nTag.isContextSuggestion && nTag.contextDeleteCount == 0);
        ic.setText("আমি ভা"); assertTrue(RamblerBanglaContextSuggester.hasTriggerContext(ic.getText()) && RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        RamblerAtMentionStripRuntime.NativeMentionTag pTag = (RamblerAtMentionStripRuntime.NativeMentionTag) ((FakeCandidate) bundle.k.s.lastShown.get(0)).m;
        assertTrue(pTag.isContextSuggestion && pTag.contextDeleteCount == 2);

        RamblerAtMentionStore.setEnabled(app, true); RamblerAtMentionStore.recordToken(app, "@alice");
        ic.setText("আমি @al"); assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        FakeCandidate mCand = (FakeCandidate) bundle.k.s.lastShown.get(0); assertEquals("@alice", mCand.a.toString());
        assertFalse(((RamblerAtMentionStripRuntime.NativeMentionTag) mCand.m).isContextSuggestion);

        String longOrig = "আজকে সকাল দশটায় ঢাকা অফিসে খুব জরুরি একটি মিটিং আছে এবং সবার উপস্থিত থাকা দরকার।", shortSum = "আজ ১০টায় জরুরি মিটিং।";
        ic.setText("নোট: " + shortSum); RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, longOrig, shortSum); RamblerTestFixtures.idle();
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5)); assertEquals(1, bundle.k.s.lastShown.size());
        FakeCandidate undoCand = (FakeCandidate) bundle.k.s.lastShown.get(0); assertEquals("\u21BA Undo rewrite", undoCand.a.toString());
        assertTrue(((RamblerAtMentionStripRuntime.NativeMentionTag) undoCand.m).isAiRewriteUndo);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, undoCand))));
        assertEquals("নোট: " + longOrig, ic.getText()); assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew"); assertNotNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());
        RamblerAtMentionStripRuntime.onNonShiftKeyPressed(ime, 32); assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());
        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew"); RamblerAtMentionStripRuntime.onInputViewFinished(ime); assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());
        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew"); RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor); assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        EditorInfo pwd = RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        ime.editorInfo = pwd; RamblerAtMentionStripRuntime.onInputViewStarted(ime, pwd);
        assertFalse(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        assertNull(RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(ime, "", 3, false, true));

        // Non-chat editors suppress generic empty-context Smart Reply chips while normal chat editors still show them.
        EditorInfo[] nonChat = {
                RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEARCH),
                RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_GO),
                RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI, 0),
                RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 0),
                RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS, 0),
                RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_FILTER, 0)
        };
        for (EditorInfo ei : nonChat) {
            ime.editorInfo = ei; RamblerAtMentionStripRuntime.onInputViewStarted(ime, ei);
            assertNull("Expected empty-context Smart Replies suppressed for inputType=" + ei.inputType + " imeOptions=" + ei.imeOptions,
                    RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(ime, "", 3, false, false));
        }
        ime.editorInfo = editor; RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);
        assertNotNull(RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(ime, "", 3, false, false));
    }

    @Test public void translationUndoSurvivesOnlyMatchingTranslatedSelection() throws ReflectiveOperationException {
        RecInputConn ic = new RecInputConn(app);
        FakeImeService ime = new FakeImeService(app, new FakeBundle(), ic);
        ime.editorInfo = RamblerTestFixtures.textEditor(null);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        String translated = "cafe\u0301 ";
        ic.setText("Note: " + translated);
        ic.afterBuf.append("next");
        var undo = new RamblerVoiceTranslateRuntime.PendingTranslationUndo("কফি", "café", 1000L);
        var pending = RamblerVoiceTranslateRuntime.class.getDeclaredField("pendingUndo");
        pending.setAccessible(true);
        pending.set(null, undo);
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, undo);
        assertTrue(ic.setSelection(6, 6 + translated.length()));
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 6, 6 + translated.length());
        ime.bundle.K(true);
        assertSame(undo, RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        FakeCandidate chip = firstStripCandidate(ime);
        assertTrue(((RamblerAtMentionStripRuntime.NativeMentionTag) chip.m).isTranslationUndo);
        tapStripCandidate(ime, chip);
        assertEquals("Note: কফি next", ic.getText() + ic.afterBuf);
        assertNull(RamblerVoiceTranslateRuntime.peekPendingUndo());
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());

        ic.setText("Note: " + translated);
        pending.set(null, undo);
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, undo);
        assertTrue(ic.setSelection(0, 4));
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 0, 4);
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNull(RamblerVoiceTranslateRuntime.peekPendingUndo());
        assertEquals("Note", ic.selected);
    }

    @Test public void translationAndAiUndoChipsDismissOnTypingSelectionAndSupportTrailingSpaceRevert() {
        FakeBundle bundle = new FakeBundle(); FakeDelegate del = new FakeDelegate(bundle);
        bundle.onEffectiveTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5);
        RecInputConn ic = new RecInputConn(app); ic.strictDelete = true;
        FakeImeService ime = new FakeImeService(app, bundle, ic);
        EditorInfo editor = RamblerTestFixtures.textEditor(null); ime.editorInfo = editor;
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (prefs != null) prefs.edit().putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false).commit();
        RamblerAtMentionStore.setEnabled(app, false);
        RamblerVoiceTranslateSettings.writeEnabled(app, true);
        RamblerVoiceTranslateSettings.writeBoolean(app, RamblerVoiceTranslateSettings.PREF_KEY_UNDER_STRIP_BUTTON, true);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);

        // 1. Compact preview when ⇄ BN badge is visible, plus trailing-space revert after offline voice commit.
        String orig = "So whatever I'm saying.", trans = "তাই আমি যা বলছি।";
        ic.setText(trans + " ");
        RamblerVoiceTranslateRuntime.PendingTranslationUndo undo = new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 1000L);
        RamblerVoiceTranslateRuntime.clearPendingUndo();
        try {
            java.lang.reflect.Field f = RamblerVoiceTranslateRuntime.class.getDeclaredField("pendingUndo");
            f.setAccessible(true); f.set(null, undo);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, undo); RamblerTestFixtures.idle();
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        assertEquals(1, bundle.k.s.lastShown.size());
        FakeCandidate undoCand = (FakeCandidate) bundle.k.s.lastShown.get(0);
        assertTrue("Expected compact Undo label <= 24 chars, got: " + undoCand.a, undoCand.a.toString().length() <= 24);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, undoCand))));
        RamblerTestFixtures.idle();
        assertEquals(orig + " ", ic.getText());
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNull(RamblerVoiceTranslateRuntime.peekPendingUndo());

        // A failed revert keeps the Undo chip so a later tap can restore the original text.
        ic.setText(trans + " ");
        undo = new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 1500L);
        try {
            java.lang.reflect.Field f = RamblerVoiceTranslateRuntime.class.getDeclaredField("pendingUndo");
            f.setAccessible(true); f.set(null, undo);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, undo); RamblerTestFixtures.idle();
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        FakeCandidate retryCand = (FakeCandidate) bundle.k.s.lastShown.get(0);
        ic.selected = "selected";
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, retryCand))));
        assertEquals(trans + " ", ic.getText());
        assertNotNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNotNull(RamblerVoiceTranslateRuntime.peekPendingUndo());
        ic.selected = "";
        ic.rejectNextCommit = true;
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, retryCand))));
        assertEquals(trans + " ", ic.getText());
        assertNotNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNotNull(RamblerVoiceTranslateRuntime.peekPendingUndo());
        ic.rejectNextCommit = false;
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, retryCand))));
        RamblerTestFixtures.idle();
        assertEquals(orig + " ", ic.getText());
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNull(RamblerVoiceTranslateRuntime.peekPendingUndo());

        // 2. Typing 'H' (with SwiftKey OFF) clears Undo chip and does not block Gboard typing candidates.
        ic.setText(trans + " ");
        undo = new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 2000L);
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, undo); RamblerTestFixtures.idle();
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
        assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(KeyEvent.KEYCODE_H, "h"))));
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNull(RamblerVoiceTranslateRuntime.peekPendingUndo());
        assertFalse(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));

        // 3. SPACE / DEL clear Undo chip and dispatch deferred K(false) when Gboard has no native candidates.
        for (int kc : new int[] {KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DEL}) {
            ic.setText(trans + " ");
            RamblerAtMentionStripRuntime.onTranslationCommitted(ime, new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 3000L + kc));
            RamblerTestFixtures.idle();
            assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));
            int prevK = bundle.kCalls;
            assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(kc, null))));
            RamblerTestFixtures.idle();
            assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
            assertTrue("Expected deferred strip clear for keyCode=" + kc, bundle.kCalls > prevK && !bundle.lastKHasCandidates);
        }

        // 4. Genuine Gboard K(true) clears Undo chip immediately so native typing candidates show unblocked.
        ic.setText(trans + " ");
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 4000L));
        RamblerTestFixtures.idle();
        bundle.K(true);
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertFalse(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(del, 5));

        // 5. Editor text mutation + cursor movement clears Undo chip.
        ic.setText(trans + " ");
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 5000L));
        RamblerTestFixtures.idle();
        ic.setText(trans + " Hell");
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, ic.getText().length(), ic.getText().length());
        RamblerTestFixtures.idle();
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());

        // 6. Non-collapsed selection clears both translation and AI rewrite Undo chips.
        ic.setText(trans + " ");
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 6000L));
        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", trans);
        RamblerTestFixtures.idle();
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 0, 5);
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        // 7. Shift alone preserves Undo chip; typing 'H' right after clears it.
        ic.setText(trans + " ");
        RamblerAtMentionStripRuntime.onTranslationCommitted(ime, new RamblerVoiceTranslateRuntime.PendingTranslationUndo(orig, trans, 7000L));
        RamblerTestFixtures.idle();
        assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(KeyEvent.KEYCODE_SHIFT_LEFT, null))));
        assertNotNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());
        assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(KeyEvent.KEYCODE_H, "H"))));
        assertNull(RamblerAtMentionStripRuntime.peekTranslationUndoForTesting());

        // 8. Typing 'H' also clears AI rewrite Undo chip.
        ic.setText("rew");
        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew");
        RamblerTestFixtures.idle();
        assertNotNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());
        assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, new FakeEvent(new FakeKeyData(KeyEvent.KEYCODE_H, "h"))));
        assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());
    }

    @Test public void toolbarAccessPointPreservesFourAndFiveArgOverloadsAndSupportsBanglaAi() {
        List<String> clip = Collections.singletonList("clipboard");
        assertEquals(Arrays.asList("clipboard", RamblerToolbarAccessPoint.TOKEN, RamblerToolbarAccessPoint.VOICE_ORB_TOKEN), RamblerToolbarAccessPoint.updateCatalogTokens(clip, true, true, true));
        assertEquals(Arrays.asList("clipboard", RamblerToolbarAccessPoint.TOKEN, RamblerToolbarAccessPoint.VOICE_ORB_TOKEN, RamblerToolbarAccessPoint.VOICE_TRANSLATE_TOKEN), RamblerToolbarAccessPoint.updateCatalogTokens(clip, true, true, true, true));
        assertEquals(Arrays.asList("clipboard", RamblerToolbarAccessPoint.TOKEN, RamblerToolbarAccessPoint.BANGLA_AI_TOKEN), RamblerToolbarAccessPoint.updateCatalogTokens(clip, true, false, false, true, true));
        assertEquals(clip, RamblerToolbarAccessPoint.updateCatalogTokens(Arrays.asList("clipboard", RamblerToolbarAccessPoint.BANGLA_AI_TOKEN), false, false, false, false, true));
        assertFalse(RamblerToolbarAccessPoint.shouldIncludeBanglaAi(app)); RamblerBanglaAiSettings.writeRewriteEnabled(app, true); assertTrue(RamblerToolbarAccessPoint.shouldIncludeBanglaAi(app));
        RamblerBanglaAiSettings.writeShowToolbarButton(app, false); assertFalse(RamblerToolbarAccessPoint.shouldIncludeBanglaAi(app)); assertNotNull(RamblerToolbarAccessPoint.createBanglaAiIcon(app));
    }

    @Test public void backupExportsAndRestoresBanglaAiTogglesWhileStrictlyExcludingWritingStyleProfile() throws Exception {
        RamblerBanglaAiSettings.writeRewriteEnabled(app, true); RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true); RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        RamblerBanglaAiSettings.writeShowToolbarButton(app, false); RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true);
        RamblerBanglaAiSettings.writePrioritizeContextChips(app, true); RamblerBanglaAiSettings.writePreferredRewriteMode(app, RamblerBanglaRewriteEngine.MODE_FORMAL);
        EditorInfo ed = RamblerTestFixtures.textEditor(null);
        for (int i = 0; i < RamblerWritingStyleStore.PROMOTION_THRESHOLD; i++) RamblerWritingStyleStore.observeTextNow(app, ed, "গোপন বাক্যাংশ এখানে থাকুক।");
        assertTrue(RamblerWritingStyleStore.snapshot(app).hasData());
        String exported = RamblerBackupManager.exportJson(app);
        assertFalse(exported.contains("গোপন বাক্যাংশ") || exported.contains(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON));
        JSONObject ai = new JSONObject(exported).optJSONObject("banglaAi"); assertNotNull(ai);
        assertTrue(ai.getBoolean("rewriteEnabled") && ai.getBoolean("smartRepliesEnabled") && ai.getBoolean("contextSuggestionsEnabled") && ai.getBoolean("styleLearningEnabled"));
        assertFalse(ai.getBoolean("showToolbarButton")); assertTrue(ai.getBoolean("clipboardReplyContextEnabled") && ai.getBoolean("prioritizeContextChips"));
        assertEquals(RamblerBanglaRewriteEngine.MODE_FORMAL, ai.getString("preferredRewriteMode"));

        RamblerTestFixtures.clearPrefs(app); RamblerWritingStyleStore.resetAll(app);
        assertFalse(RamblerBanglaAiSettings.readRewriteEnabled(app) || RamblerWritingStyleStore.snapshot(app).hasData());
        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported); assertTrue(res.message, res.success);
        RamblerBanglaAiSettings.Snapshot st = RamblerBanglaAiSettings.snapshot(app);
        assertTrue(st.rewriteEnabled && st.smartRepliesEnabled && st.contextSuggestionsEnabled && st.styleLearningEnabled);
        assertFalse(st.showToolbarButton); assertTrue(st.clipboardReplyContextEnabled && st.prioritizeContextChips);
        assertEquals(RamblerBanglaRewriteEngine.MODE_FORMAL, st.preferredRewriteMode); assertFalse(RamblerWritingStyleStore.snapshot(app).hasData());
    }
}
