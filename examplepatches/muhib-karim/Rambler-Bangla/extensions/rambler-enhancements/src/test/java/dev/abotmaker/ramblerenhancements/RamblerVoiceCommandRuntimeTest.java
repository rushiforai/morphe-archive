package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.Editable;
import android.text.Selection;
import android.text.SpannableStringBuilder;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceCommandRuntimeTest {

    private Context context;
    private RecordingOrbBridge orbBridge;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerVoiceCommandRuntime.resetForTesting();
        RamblerTextPipeline.clearForTesting();
        orbBridge = new RecordingOrbBridge();
        RamblerVoiceCommandRuntime.setOrbBridgeForTesting(orbBridge);
    }

    @After
    public void tearDown() {
        RamblerVoiceCommandRuntime.resetForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private static EditorInfo multilineEditor(String pkg, int fieldId) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.fieldId = fieldId;
        info.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        info.imeOptions = EditorInfo.IME_ACTION_NONE;
        return info;
    }

    private static EditorInfo sendEditor(String pkg, int fieldId) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.fieldId = fieldId;
        info.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        info.imeOptions = EditorInfo.IME_ACTION_SEND;
        return info;
    }

    private static EditorInfo searchEditor(String pkg, int fieldId) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.fieldId = fieldId;
        info.inputType = InputType.TYPE_CLASS_TEXT;
        info.imeOptions = EditorInfo.IME_ACTION_SEARCH;
        return info;
    }

    private static EditorInfo singleLineEditor(String pkg, int fieldId) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.fieldId = fieldId;
        info.inputType = InputType.TYPE_CLASS_TEXT;
        info.imeOptions = EditorInfo.IME_ACTION_DONE;
        return info;
    }

    @Test
    public void undoAndRedoEnglishAndBanglaCommandsWithSpacingToleranceAndBoundedStack() {
        EditorInfo editor = multilineEditor("com.whatsapp", 101);
        FakeIms ims = new FakeIms(context, editor, "");

        // 1. All English & Bangla Undo aliases + Redo aliases
        String[] undoPhrases = {
                "undo", "Scratch that.", "undo that!", "delete that",
                "আনডু।", "বাদ দাও", "আগেরটা মুছো।", "শেষেরটা মুছো"
        };
        for (int i = 0; i < undoPhrases.length; i++) {
            String span = "dictation_" + i;
            ims.appendAndRecord(editor, span);
            assertTrue(ims.text().endsWith(span));

            RamblerVoiceCommandRuntime.CommandResult undoRes =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, undoPhrases[i], undoPhrases[i]);
            assertTrue("Expected undo handled for: " + undoPhrases[i], undoRes.handled);
            assertEquals("↩ Undid", undoRes.feedbackLabel);
            assertEquals("↩ Undid", orbBridge.lastFeedbackLabel);
            assertEquals("", ims.text());
        }

        String[] redoPhrases = {"redo", "Redo that.", "রিডু।"};
        for (String phrase : redoPhrases) {
            ims.setText("");
            ims.appendAndRecord(editor, "restore me");
            assertTrue(RamblerVoiceCommandRuntime.undoLastDictation(ims));
            assertEquals("", ims.text());

            RamblerVoiceCommandRuntime.CommandResult redoRes =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, phrase, phrase);
            assertTrue("Expected redo handled for: " + phrase, redoRes.handled);
            assertEquals("↪ Redid", redoRes.feedbackLabel);
            assertEquals("restore me", ims.text());
        }

        // 2. Trailing space tolerance: Gboard adds trailing space after commit
        ims.setText("Hello world ");
        RamblerVoiceCommandRuntime.recordDictationCommit(editor, "world");
        assertTrue(RamblerVoiceCommandRuntime.undoLastDictation(ims));
        assertEquals("Hello ", ims.text());
        assertTrue(RamblerVoiceCommandRuntime.redoLastDictation(ims));
        assertEquals("Hello world ", ims.text());

        // 3. Leading space normalization: target had leading space dropped at field start
        ims.setText("First");
        RamblerVoiceCommandRuntime.recordDictationCommit(editor, " First");
        assertTrue(RamblerVoiceCommandRuntime.undoLastDictation(ims));
        assertEquals("", ims.text());

        // 4. Cursor mismatch safety: never delete unrelated text if cursor moved away
        ims.setText("Completely unrelated text");
        RamblerVoiceCommandRuntime.recordDictationCommit(editor, "expected span");
        assertFalse(RamblerVoiceCommandRuntime.undoLastDictation(ims));
        assertEquals("Completely unrelated text", ims.text());

        // 5. Bounded stack depth (max 10 committed spans per field)
        RamblerVoiceCommandRuntime.onEditorFieldChanged(multilineEditor("com.notes", 202));
        EditorInfo notesEditor = multilineEditor("com.notes", 202);
        ims.setEditorInfo(notesEditor);
        ims.setText("");
        for (int i = 0; i < 12; i++) {
            ims.appendAndRecord(notesEditor, "w" + i + " ");
        }
        int undoneCount = 0;
        while (RamblerVoiceCommandRuntime.undoLastDictation(ims)) {
            undoneCount++;
        }
        assertEquals(RamblerVoiceCommandRuntime.MAX_UNDO_DEPTH, undoneCount);
        assertEquals("w0 w1 ", ims.text());
    }

    @Test
    public void deleteLastWordSupportsEnglishAndBengaliCombiningMarksAndConjuncts() {
        EditorInfo editor = multilineEditor("com.whatsapp", 101);
        FakeIms ims = new FakeIms(context, editor, "");

        // Bengali word with combining marks (kar + hasanta) + trailing dari
        ims.setText("আমি ঢাকা যাচ্ছি।");
        RamblerVoiceCommandRuntime.CommandResult res1 =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, editor, "শেষের শব্দ মুছো।", "শেষের শব্দ মুছো।");
        assertTrue(res1.handled);
        assertEquals("⌫ Deleted word", res1.feedbackLabel);
        assertTrue(res1.canUndo);
        assertEquals("আমি ঢাকা ", ims.text());

        // Pill undo restores deleted Bengali word cleanly
        assertNotNull(orbBridge.lastUndoAction);
        orbBridge.lastUndoAction.run();
        assertEquals("আমি ঢাকা যাচ্ছি।", ims.text());

        // Bengali ZWJ conjunct stays intact as one word
        ims.setText("একটা র\u200D্য");
        assertTrue(RamblerVoiceCommandRuntime.deleteLastWord(ims));
        assertEquals("একটা ", ims.text());

        // English trailing punctuation + spaces + all EN/BN aliases (including decomposed NFD ওয়ার্ড)
        String[] aliases = {
                "delete last word", "delete word", "backspace",
                "শেষের শব্দ মুছো", "শেষ শব্দ মুছো", "শেষ শব্দটা মুছো",
                "এক শব্দ মুছো", "আগের শব্দ মুছো", "ডিলিট লাস্ট ওয়া\u09B0\u09CD\u09A1"
        };
        for (String alias : aliases) {
            ims.setText("Hello world, ");
            RamblerVoiceCommandRuntime.CommandResult res =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue("Expected delete last word handled for: " + alias, res.handled);
            assertEquals("⌫ Deleted word", res.feedbackLabel);
            assertEquals("Hello ", ims.text());
        }
    }

    @Test
    public void deleteLastSentenceDeletesBackToEnglishAndBanglaBoundariesAndIsUndoable() {
        EditorInfo editor = multilineEditor("com.notes", 301);
        FakeIms ims = new FakeIms(context, editor, "");

        // English period boundary + undo restore
        ims.setText("First sentence. Second sentence.");
        RamblerVoiceCommandRuntime.CommandResult res =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, editor, "Delete last sentence.", "Delete last sentence.");
        assertTrue(res.handled);
        assertEquals("⌫ Deleted sentence", res.feedbackLabel);
        assertTrue(res.canUndo);
        assertEquals("First sentence.", ims.text());

        // Voice "undo" restores the deleted sentence!
        RamblerVoiceCommandRuntime.CommandResult undoRes =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, editor, "undo", "undo");
        assertTrue(undoRes.handled);
        assertEquals("First sentence. Second sentence.", ims.text());

        // Bengali dari boundary
        ims.setText("আমি ভাত খাই। তুমি কি খাও?");
        RamblerVoiceCommandRuntime.CommandResult bnRes =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, editor, "শেষ বাক্য মুছো।", "শেষ বাক্য মুছো।");
        assertTrue(bnRes.handled);
        assertEquals("⌫ Deleted sentence", bnRes.feedbackLabel);
        assertEquals("আমি ভাত খাই।", ims.text());

        // Newline boundary + remaining aliases
        String[] aliases = {
                "delete sentence", "শেষের লাইন মুছো", "আগের বাক্য মুছো"
        };
        for (String alias : aliases) {
            ims.setText("Line one\nLine two!");
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue("Expected delete sentence handled for: " + alias, r.handled);
            assertEquals("Line one\n", ims.text());
        }
    }

    @Test
    public void clearAllAndRestoreClearedTextBothExtractedAndFallbackPaths() {
        EditorInfo editor = multilineEditor("com.notes", 401);
        FakeIms ims = new FakeIms(context, editor, "First line.\nআমি বাংলায় গান গাই।");

        // 1. Standard ExtractedText path + pill undo restore
        String[] clearAliases = {
                "clear all", "delete all", "clear text",
                "সব মুছো", "সব মুছে দাও", "সব ডিলিট করো"
        };
        for (String alias : clearAliases) {
            ims.setText("Keep me safe! আমি আছি।");
            RamblerVoiceCommandRuntime.CommandResult res =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue("Expected clear all handled for: " + alias, res.handled);
            assertEquals("🗑 Cleared", res.feedbackLabel);
            assertTrue(res.canUndo);
            assertEquals("", ims.text());

            assertNotNull(orbBridge.lastUndoAction);
            orbBridge.lastUndoAction.run();
            assertEquals("Keep me safe! আমি আছি।", ims.text());
        }

        // 2. Fallback path when getExtractedText returns null + cursor in middle + voice "বাদ দাও" restore
        ims.connection.returnNullExtractedText = true;
        ims.setText("Alpha Beta Gamma");
        ims.setCursor(6); // cursor right before "Beta"
        RamblerVoiceCommandRuntime.CommandResult cleared =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, editor, "Clear all.", "Clear all.");
        assertTrue(cleared.handled);
        assertEquals("", ims.text());

        RamblerVoiceCommandRuntime.CommandResult restored =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, editor, "বাদ দাও", "বাদ দাও");
        assertTrue(restored.handled);
        assertEquals("↩ Undid", restored.feedbackLabel);
        assertEquals("Alpha Beta Gamma", ims.text());
    }

    @Test
    public void newLineNewParagraphSendAndSearchRespectEditorConstraints() {
        // 1. Multiline field allows new line & new paragraph (EN & BN)
        EditorInfo multi = multilineEditor("com.notes", 501);
        FakeIms ims = new FakeIms(context, multi, "Hello");

        String[] nlAliases = {"new line", "next line", "নতুন লাইন", "নেক্সট লাইন"};
        for (String alias : nlAliases) {
            ims.setText("Hello");
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, multi, alias, alias);
            assertTrue("Expected new line handled for: " + alias, r.handled);
            assertEquals("↵ New line", r.feedbackLabel);
            assertTrue(r.canUndo);
            assertEquals("Hello\n", ims.text());
        }

        String[] paraAliases = {
                "new paragraph", "next paragraph",
                "নতুন প্যারাগ্রাফ", "নেক্সট প্যারাগ্রাফ", "নতুন অনুচ্ছেদ"
        };
        for (String alias : paraAliases) {
            ims.setText("Hello");
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, multi, alias, alias);
            assertTrue("Expected new paragraph handled for: " + alias, r.handled);
            assertEquals("¶ New paragraph", r.feedbackLabel);
            assertTrue(r.canUndo);
            assertEquals("Hello\n\n", ims.text());
        }

        // Single-line and Search bar fields must NOT insert newlines
        EditorInfo single = singleLineEditor("com.app", 502);
        ims.setEditorInfo(single);
        assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                context, ims, null, single, "new line", "new line").handled);
        EditorInfo search = searchEditor("com.chrome", 503);
        ims.setEditorInfo(search);
        assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                context, ims, null, search, "new paragraph", "new paragraph").handled);

        // 2. Send commands (EN & BN) dispatch IME_ACTION_SEND on InputConnection or PCN
        EditorInfo chat = sendEditor("com.whatsapp", 504);
        ims.setEditorInfo(chat);
        String[] sendAliases = {
                "send", "send it", "hit send", "send message",
                "পাঠিয়ে দাও", "পাঠাও", "সেন্ড করো", "সেন্ড"
        };
        for (String alias : sendAliases) {
            ims.connection.lastEditorAction = 0;
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, chat, alias, alias);
            assertTrue("Expected send handled for: " + alias, r.handled);
            assertEquals("➤ Sent", r.feedbackLabel);
            assertEquals(EditorInfo.IME_ACTION_SEND, ims.connection.lastEditorAction);
        }

        // Fallback to KEYCODE_ENTER when editor has IME_ACTION_NONE
        ims.setEditorInfo(multi);
        ims.connection.lastEditorAction = 0;
        ims.connection.sentKeyCodes.clear();
        RamblerVoiceCommandRuntime.CommandResult enterFallback =
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, multi, "send", "send");
        assertTrue(enterFallback.handled);
        assertTrue(ims.connection.sentKeyCodes.contains(KeyEvent.KEYCODE_ENTER));

        // 3. Search commands only fire when editor supports search
        ims.setEditorInfo(chat);
        assertFalse("Search must not fire in non-search chat field",
                RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        context, ims, null, chat, "search", "search").handled);

        ims.setEditorInfo(search);
        String[] searchAliases = {"search", "hit search", "search it", "খুঁজে দাও", "সার্চ করো"};
        for (String alias : searchAliases) {
            ims.connection.lastEditorAction = 0;
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, search, alias, alias);
            assertTrue("Expected search handled for: " + alias, r.handled);
            assertEquals("🔍 Search", r.feedbackLabel);
            assertEquals(EditorInfo.IME_ACTION_SEARCH, ims.connection.lastEditorAction);
        }
    }

    @Test
    public void languageAndOrbVoiceControlDispatchExactContracts() {
        EditorInfo editor = multilineEditor("com.whatsapp", 601);
        FakeIms ims = new FakeIms(context, editor, "");

        String[] bnAliases = {"switch to bangla", "bangla keyboard", "bengali keyboard", "বাংলা কিবোর্ড"};
        for (String alias : bnAliases) {
            orbBridge.reset();
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue(r.handled);
            assertEquals("🌐 বাংলা", r.feedbackLabel);
            assertEquals("bn", orbBridge.lastLanguageQuery);
        }

        String[] enAliases = {"switch to english", "english keyboard", "ইংলিশ কিবোর্ড", "ইংরেজি কিবোর্ড"};
        for (String alias : enAliases) {
            orbBridge.reset();
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue(r.handled);
            assertEquals("🌐 English", r.feedbackLabel);
            assertEquals("en", orbBridge.lastLanguageQuery);
        }

        String[] mixedAliases = {"switch to mixed", "mixed keyboard", "banglish keyboard", "মিক্স কিবোর্ড"};
        for (String alias : mixedAliases) {
            orbBridge.reset();
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue(r.handled);
            assertEquals("🌐 Mixed", r.feedbackLabel);
            assertEquals("mixed", orbBridge.lastLanguageQuery);
        }

        for (String alias : new String[]{"expand toolbar", "open toolbar", "show toolbar"}) {
            orbBridge.reset();
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue(r.handled);
            assertEquals("⤢ Expanded", r.feedbackLabel);
            assertEquals(1, orbBridge.expandCalls);
        }

        for (String alias : new String[]{"shrink toolbar", "orb mode", "shrink to orb"}) {
            orbBridge.reset();
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue(r.handled);
            assertEquals("● Orb mode", r.feedbackLabel);
            assertEquals(1, orbBridge.shrinkCalls);
        }

        for (String alias : new String[]{"full keyboard", "show keyboard", "open keyboard"}) {
            orbBridge.reset();
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, alias, alias);
            assertTrue(r.handled);
            assertEquals("⌨ Full keyboard", r.feedbackLabel);
            assertEquals(1, orbBridge.exitFloatingCalls);
        }
    }

    @Test
    public void zeroFalsePositivesOnProseSentencesAndDisabledToggle() {
        EditorInfo editor = sendEditor("com.whatsapp", 701);
        FakeIms ims = new FakeIms(context, editor, "Existing sentence.");
        RamblerVoiceCommandRuntime.recordDictationCommit(editor, "Existing sentence.");

        String[] proseSentences = {
                "Please send it tomorrow",
                "I want to undo my mistake",
                "সব মুছে ফেলা উচিত নয়",
                "Let us clear all the dishes",
                "Switch to Bangla keyboard later",
                "Could you delete last word from that draft",
                "Start a new line in the poem",
                "Hit search when you are ready",
                "Expand toolbar in settings if needed",
                "আমি এখন পাঠিয়ে দাও বলিনি"
        };
        for (String prose : proseSentences) {
            RamblerVoiceCommandRuntime.CommandResult r =
                    RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                            context, ims, null, editor, prose, prose);
            assertFalse("Prose sentence must NEVER trigger command: " + prose, r.handled);
        }
        assertEquals("Existing sentence.", ims.text());

        // Turning off Voice Control Commands disables every standalone command
        RamblerEnhancementsSettings.writeVoiceControlCommandsEnabled(context, false);
        assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                context, ims, null, editor, "undo", "undo").handled);
        assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                context, ims, null, editor, "clear all", "clear all").handled);
        assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                context, ims, null, editor, "orb mode", "orb mode").handled);
        assertEquals("Existing sentence.", ims.text());
    }

    @Test
    public void privacyFailClosedAndPerFieldUndoStackReset() {
        EditorInfo fieldA = multilineEditor("com.whatsapp", 801);
        FakeIms ims = new FakeIms(context, fieldA, "");
        ims.appendAndRecord(fieldA, "Field A text");

        // 1. Password, PIN, incognito, and null EditorInfo all fail closed and clear stacks
        EditorInfo pwd = new EditorInfo();
        pwd.packageName = "com.bank";
        pwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;

        EditorInfo pin = new EditorInfo();
        pin.packageName = "com.bank";
        pin.inputType = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD;

        EditorInfo incognito = multilineEditor("com.chrome", 802);
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;

        for (EditorInfo sensitive : new EditorInfo[]{pwd, pin, incognito, null}) {
            ims.setEditorInfo(fieldA);
            ims.setText("");
            ims.appendAndRecord(fieldA, "Secret");
            ims.setEditorInfo(sensitive);

            assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                    context, ims, null, sensitive, "undo", "undo").handled);
            assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                    context, ims, null, sensitive, "clear all", "clear all").handled);
            assertFalse(RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                    context, ims, null, sensitive, "orb mode", "orb mode").handled);
            // Sensitive field entry wiped the prior stack
            RamblerVoiceCommandRuntime.recordDictationCommit(sensitive, "password123");
            ims.setEditorInfo(fieldA);
            assertFalse("Prior undo stack must be cleared after entering sensitive field",
                    RamblerVoiceCommandRuntime.undoLastDictation(ims));
        }

        // 2. Switching between normal fields resets undo stack & lastClearedSnapshot cleanly
        ims.setEditorInfo(fieldA);
        ims.setText("");
        ims.appendAndRecord(fieldA, "Message in WhatsApp");
        assertTrue(RamblerVoiceCommandRuntime.clearAllWithUndo(ims));
        assertEquals("", ims.text());

        EditorInfo fieldB = multilineEditor("com.google.android.keep", 803);
        RamblerVoiceCommandRuntime.onEditorFieldChanged(fieldB);
        ims.setEditorInfo(fieldB);
        ims.setText("Note in Keep");
        assertFalse("Cleared snapshot from fieldA must not leak into fieldB",
                RamblerVoiceCommandRuntime.restoreClearedText(ims));
        assertFalse("Undo stack from fieldA must not leak into fieldB",
                RamblerVoiceCommandRuntime.undoLastDictation(ims));
        assertEquals("Note in Keep", ims.text());
    }

    private static final class RecordingOrbBridge implements RamblerVoiceCommandRuntime.OrbBridge {
        String lastFeedbackLabel;
        Runnable lastUndoAction;
        String lastLanguageQuery;
        int expandCalls;
        int shrinkCalls;
        int exitFloatingCalls;

        void reset() {
            lastFeedbackLabel = null;
            lastUndoAction = null;
            lastLanguageQuery = null;
            expandCalls = 0;
            shrinkCalls = 0;
            exitFloatingCalls = 0;
        }

        @Override
        public void showCommandFeedbackPill(String label, Runnable undoAction) {
            this.lastFeedbackLabel = label;
            this.lastUndoAction = undoAction;
        }

        @Override
        public boolean switchLanguageByQuery(Context ctx, String query) {
            this.lastLanguageQuery = query;
            return true;
        }

        @Override
        public void expandFromOrb() {
            expandCalls++;
        }

        @Override
        public void shrinkToOrb() {
            shrinkCalls++;
        }

        @Override
        public void exitFloatingMode() {
            exitFloatingCalls++;
        }
    }

    private static final class FakeIms extends InputMethodService {
        private final FakeInputConnection connection;
        private EditorInfo currentInfo;

        FakeIms(Context ctx, EditorInfo initialInfo, String initialText) {
            this.currentInfo = initialInfo;
            this.connection = new FakeInputConnection(new View(ctx), initialText);
        }

        void setEditorInfo(EditorInfo info) {
            this.currentInfo = info;
        }

        void setText(String text) {
            connection.setBuffer(text);
        }

        void setCursor(int pos) {
            Selection.setSelection(connection.getEditable(), pos);
        }

        String text() {
            return connection.getEditable().toString();
        }

        void appendAndRecord(EditorInfo info, String span) {
            connection.commitText(span, 1);
            RamblerVoiceCommandRuntime.recordDictationCommit(info, span);
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return connection;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return currentInfo;
        }
    }

    private static final class FakeInputConnection extends BaseInputConnection {
        private final SpannableStringBuilder editable = new SpannableStringBuilder();
        boolean returnNullExtractedText = false;
        int lastEditorAction = 0;
        final List<Integer> sentKeyCodes = new ArrayList<Integer>();

        FakeInputConnection(View targetView, String initialText) {
            super(targetView, true);
            setBuffer(initialText);
        }

        void setBuffer(String text) {
            editable.clear();
            if (text != null) {
                editable.append(text);
            }
            Selection.setSelection(editable, editable.length());
        }

        @Override
        public Editable getEditable() {
            return editable;
        }

        @Override
        public ExtractedText getExtractedText(ExtractedTextRequest request, int flags) {
            if (returnNullExtractedText) {
                return null;
            }
            ExtractedText et = new ExtractedText();
            et.text = editable.toString();
            et.startOffset = 0;
            et.selectionStart = Selection.getSelectionStart(editable);
            et.selectionEnd = Selection.getSelectionEnd(editable);
            return et;
        }

        @Override
        public boolean performEditorAction(int editorAction) {
            this.lastEditorAction = editorAction;
            return true;
        }

        @Override
        public boolean sendKeyEvent(KeyEvent event) {
            if (event != null && event.getAction() == KeyEvent.ACTION_DOWN) {
                sentKeyCodes.add(Integer.valueOf(event.getKeyCode()));
            }
            return true;
        }
    }
}
