package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.*;
import android.view.*;
import android.view.inputmethod.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.util.*;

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
        RamblerVoiceCommandRuntime.resetForTesting(); RamblerTextPipeline.clearForTesting();
        orbBridge = new RecordingOrbBridge();
        RamblerVoiceCommandRuntime.setOrbBridgeForTesting(orbBridge);
    }

    @After
    public void tearDown() {
        RamblerVoiceCommandRuntime.resetForTesting(); RamblerTextPipeline.clearForTesting();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private static EditorInfo ed(String pkg, int id, int type, int opts) {
        EditorInfo i = RamblerTestFixtures.editor(pkg, type, opts); i.fieldId = id; return i;
    }
    private static EditorInfo multiline(String pkg, int id) { return ed(pkg, id, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_ACTION_NONE); }
    private static EditorInfo sendEd(String pkg, int id) { return ed(pkg, id, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_ACTION_SEND); }
    private static EditorInfo searchEd(String pkg, int id) { return ed(pkg, id, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_SEARCH); }

    private RamblerVoiceCommandRuntime.CommandResult exec(FakeIms ims, EditorInfo info, String phrase) {
        return RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(context, ims, null, info, phrase, phrase);
    }

    @Test
    public void undoAndRedoEnglishAndBanglaCommandsWithSpacingToleranceAndBoundedStack() {
        EditorInfo editor = multiline("com.whatsapp", 101);
        FakeIms ims = new FakeIms(context, editor, "");
        String[] undoPhrases = {"undo", "Scratch that.", "undo that!", "delete that", "আনডু।", "বাদ দাও", "আগেরটা মুছো।", "শেষেরটা মুছো"};
        for (int i = 0; i < undoPhrases.length; i++) {
            String span = "dictation_" + i;
            ims.appendAndRecord(editor, span); assertTrue(ims.text().endsWith(span));
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, undoPhrases[i]);
            assertTrue(r.handled); assertEquals("↩ Undid", r.feedbackLabel); assertEquals("↩ Undid", orbBridge.lastFeedbackLabel); assertEquals("", ims.text());
        }
        for (String phrase : new String[]{"redo", "Redo that.", "রিডু।"}) {
            ims.setText(""); ims.appendAndRecord(editor, "restore me");
            assertTrue(RamblerVoiceCommandRuntime.undoLastDictation(ims)); assertEquals("", ims.text());
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, phrase);
            assertTrue(r.handled); assertEquals("↪ Redid", r.feedbackLabel); assertEquals("restore me", ims.text());
        }
        ims.setText("Hello world "); RamblerVoiceCommandRuntime.recordDictationCommit(editor, "world");
        assertTrue(RamblerVoiceCommandRuntime.undoLastDictation(ims)); assertEquals("Hello ", ims.text());
        assertTrue(RamblerVoiceCommandRuntime.redoLastDictation(ims)); assertEquals("Hello world ", ims.text());

        ims.setText("First"); RamblerVoiceCommandRuntime.recordDictationCommit(editor, " First");
        assertTrue(RamblerVoiceCommandRuntime.undoLastDictation(ims)); assertEquals("", ims.text());

        ims.setText("Completely unrelated text"); RamblerVoiceCommandRuntime.recordDictationCommit(editor, "expected span");
        assertFalse(RamblerVoiceCommandRuntime.undoLastDictation(ims)); assertEquals("Completely unrelated text", ims.text());

        EditorInfo notes = multiline("com.notes", 202);
        RamblerVoiceCommandRuntime.onEditorFieldChanged(notes);
        ims.setEditorInfo(notes); ims.setText("");
        for (int i = 0; i < 12; i++) ims.appendAndRecord(notes, "w" + i + " ");
        int undone = 0; while (RamblerVoiceCommandRuntime.undoLastDictation(ims)) undone++;
        assertEquals(RamblerVoiceCommandRuntime.MAX_UNDO_DEPTH, undone); assertEquals("w0 w1 ", ims.text());
    }

    @Test
    public void deleteLastWordSupportsEnglishAndBengaliCombiningMarksAndConjuncts() {
        EditorInfo editor = multiline("com.whatsapp", 101);
        FakeIms ims = new FakeIms(context, editor, "আমি ঢাকা যাচ্ছি।");
        RamblerVoiceCommandRuntime.CommandResult r1 = exec(ims, editor, "শেষের শব্দ মুছো।");
        assertTrue(r1.handled); assertEquals("⌫ Deleted word", r1.feedbackLabel); assertTrue(r1.canUndo); assertEquals("আমি ঢাকা ", ims.text());
        assertNotNull(orbBridge.lastUndoAction); orbBridge.lastUndoAction.run(); assertEquals("আমি ঢাকা যাচ্ছি।", ims.text());

        ims.setText("একটা র\u200D্য");
        assertTrue(RamblerVoiceCommandRuntime.deleteLastWord(ims)); assertEquals("একটা ", ims.text());

        for (String a : new String[]{"delete last word", "delete word", "backspace", "শেষের শব্দ মুছো", "শেষ শব্দ মুছো", "শেষ শব্দটা মুছো", "এক শব্দ মুছো", "আগের শব্দ মুছো", "ডিলিট লাস্ট ওয়া\u09B0\u09CD\u09A1"}) {
            ims.setText("Hello world, ");
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, a);
            assertTrue(r.handled); assertEquals("⌫ Deleted word", r.feedbackLabel); assertEquals("Hello ", ims.text());
        }
    }

    @Test
    public void deleteLastSentenceDeletesBackToEnglishAndBanglaBoundariesAndIsUndoable() {
        EditorInfo editor = multiline("com.notes", 301);
        FakeIms ims = new FakeIms(context, editor, "First sentence. Second sentence.");
        RamblerVoiceCommandRuntime.CommandResult res = exec(ims, editor, "Delete last sentence.");
        assertTrue(res.handled); assertEquals("⌫ Deleted sentence", res.feedbackLabel); assertTrue(res.canUndo); assertEquals("First sentence.", ims.text());
        assertTrue(exec(ims, editor, "undo").handled); assertEquals("First sentence. Second sentence.", ims.text());

        ims.setText("আমি ভাত খাই। তুমি কি খাও?");
        RamblerVoiceCommandRuntime.CommandResult bn = exec(ims, editor, "শেষ বাক্য মুছো।");
        assertTrue(bn.handled); assertEquals("⌫ Deleted sentence", bn.feedbackLabel); assertEquals("আমি ভাত খাই।", ims.text());

        for (String a : new String[]{"delete sentence", "শেষের লাইন মুছো", "আগের বাক্য মুছো"}) {
            ims.setText("Line one\nLine two!");
            assertTrue(exec(ims, editor, a).handled); assertEquals("Line one\n", ims.text());
        }
    }

    @Test
    public void clearAllAndRestoreClearedTextBothExtractedAndFallbackPaths() {
        EditorInfo editor = multiline("com.notes", 401);
        FakeIms ims = new FakeIms(context, editor, "First line.\nআমি বাংলায় গান গাই।");
        for (String a : new String[]{"clear all", "delete all", "clear text", "সব মুছো", "সব মুছে দাও", "সব ডিলিট করো"}) {
            ims.setText("Keep me safe! আমি আছি।");
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, a);
            assertTrue(r.handled); assertEquals("🗑 Cleared", r.feedbackLabel); assertTrue(r.canUndo); assertEquals("", ims.text());
            assertNotNull(orbBridge.lastUndoAction); orbBridge.lastUndoAction.run();
            assertEquals("Keep me safe! আমি আছি।", ims.text());
        }
        ims.connection.returnNullExtractedText = true;
        ims.setText("Alpha Beta Gamma"); ims.setCursor(6);
        assertTrue(exec(ims, editor, "Clear all.").handled); assertEquals("", ims.text());
        RamblerVoiceCommandRuntime.CommandResult rest = exec(ims, editor, "বাদ দাও");
        assertTrue(rest.handled); assertEquals("↩ Undid", rest.feedbackLabel); assertEquals("Alpha Beta Gamma", ims.text());
    }

    @Test
    public void newLineNewParagraphSendAndSearchRespectEditorConstraints() {
        EditorInfo multi = multiline("com.notes", 501);
        FakeIms ims = new FakeIms(context, multi, "Hello");
        for (String a : new String[]{"new line", "next line", "নতুন লাইন", "নেক্সট লাইন"}) {
            ims.setText("Hello");
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, multi, a);
            assertTrue(r.handled); assertEquals("↵ New line", r.feedbackLabel); assertTrue(r.canUndo); assertEquals("Hello\n", ims.text());
        }
        for (String a : new String[]{"new paragraph", "next paragraph", "নতুন প্যারাগ্রাফ", "নেক্সট প্যারাগ্রাফ", "নতুন অনুচ্ছেদ"}) {
            ims.setText("Hello");
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, multi, a);
            assertTrue(r.handled); assertEquals("¶ New paragraph", r.feedbackLabel); assertTrue(r.canUndo); assertEquals("Hello\n\n", ims.text());
        }
        EditorInfo single = ed("com.app", 502, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_ACTION_DONE);
        ims.setEditorInfo(single); assertFalse(exec(ims, single, "new line").handled);
        EditorInfo search = searchEd("com.chrome", 503);
        ims.setEditorInfo(search); assertFalse(exec(ims, search, "new paragraph").handled);

        EditorInfo chat = sendEd("com.whatsapp", 504); ims.setEditorInfo(chat);
        for (String a : new String[]{"send", "send it", "hit send", "send message", "পাঠিয়ে দাও", "পাঠাও", "সেন্ড করো", "সেন্ড"}) {
            ims.connection.lastEditorAction = 0;
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, chat, a);
            assertTrue(r.handled); assertEquals("➤ Sent", r.feedbackLabel); assertEquals(EditorInfo.IME_ACTION_SEND, ims.connection.lastEditorAction);
        }
        ims.setEditorInfo(multi); ims.connection.lastEditorAction = 0; ims.connection.sentKeyCodes.clear();
        assertTrue(exec(ims, multi, "send").handled); assertTrue(ims.connection.sentKeyCodes.contains(KeyEvent.KEYCODE_ENTER));

        ims.setEditorInfo(chat); assertFalse(exec(ims, chat, "search").handled);
        ims.setEditorInfo(search);
        for (String a : new String[]{"search", "hit search", "search it", "খুঁজে দাও", "সার্চ করো"}) {
            ims.connection.lastEditorAction = 0;
            RamblerVoiceCommandRuntime.CommandResult r = exec(ims, search, a);
            assertTrue(r.handled); assertEquals("🔍 Search", r.feedbackLabel); assertEquals(EditorInfo.IME_ACTION_SEARCH, ims.connection.lastEditorAction);
        }
    }

    @Test
    public void languageAndOrbVoiceControlDispatchExactContracts() {
        EditorInfo editor = multiline("com.whatsapp", 601);
        FakeIms ims = new FakeIms(context, editor, "");
        Object[][] langGroups = {
                {"🌐 বাংলা", "bn", new String[]{"switch to bangla", "bangla keyboard", "bengali keyboard", "বাংলা কিবোর্ড"}},
                {"🌐 English", "en", new String[]{"switch to english", "english keyboard", "ইংলিশ কিবোর্ড", "ইংরেজি কিবোর্ড"}},
                {"🌐 Mixed", "mixed", new String[]{"switch to mixed", "mixed keyboard", "banglish keyboard", "মিক্স কিবোর্ড"}}
        };
        for (Object[] g : langGroups) {
            for (String a : (String[]) g[2]) {
                orbBridge.reset();
                RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, a);
                assertTrue(r.handled); assertEquals(g[0], r.feedbackLabel); assertEquals(g[1], orbBridge.lastLanguageQuery);
            }
        }
        for (String a : new String[]{"expand toolbar", "open toolbar", "show toolbar"}) {
            orbBridge.reset(); RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, a);
            assertTrue(r.handled); assertEquals("⤢ Expanded", r.feedbackLabel); assertEquals(1, orbBridge.expandCalls);
        }
        for (String a : new String[]{"shrink toolbar", "orb mode", "shrink to orb"}) {
            orbBridge.reset(); RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, a);
            assertTrue(r.handled); assertEquals("● Orb mode", r.feedbackLabel); assertEquals(1, orbBridge.shrinkCalls);
        }
        for (String a : new String[]{"full keyboard", "show keyboard", "open keyboard"}) {
            orbBridge.reset(); RamblerVoiceCommandRuntime.CommandResult r = exec(ims, editor, a);
            assertTrue(r.handled); assertEquals("⌨ Full keyboard", r.feedbackLabel); assertEquals(1, orbBridge.exitFloatingCalls);
        }
    }

    @Test
    public void zeroFalsePositivesOnProseSentencesAndDisabledToggle() {
        EditorInfo editor = sendEd("com.whatsapp", 701);
        FakeIms ims = new FakeIms(context, editor, "Existing sentence.");
        RamblerVoiceCommandRuntime.recordDictationCommit(editor, "Existing sentence.");
        for (String prose : new String[]{"Please send it tomorrow", "I want to undo my mistake", "সব মুছে ফেলা উচিত নয়", "Let us clear all the dishes",
                "Switch to Bangla keyboard later", "Could you delete last word from that draft", "Start a new line in the poem", "Hit search when you are ready",
                "Expand toolbar in settings if needed", "আমি এখন পাঠিয়ে দাও বলিনি"})
            assertFalse("Prose sentence must NEVER trigger command: " + prose, exec(ims, editor, prose).handled);
        assertEquals("Existing sentence.", ims.text());

        RamblerEnhancementsSettings.writeVoiceControlCommandsEnabled(context, false);
        for (String cmd : new String[]{"undo", "clear all", "orb mode"}) assertFalse(exec(ims, editor, cmd).handled);
        assertEquals("Existing sentence.", ims.text());
    }

    @Test
    public void privacyFailClosedAndPerFieldUndoStackReset() {
        EditorInfo fieldA = multiline("com.whatsapp", 801);
        FakeIms ims = new FakeIms(context, fieldA, "");
        ims.appendAndRecord(fieldA, "Field A text");

        EditorInfo pwd = ed("com.bank", 0, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        EditorInfo pin = ed("com.bank", 0, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0);
        EditorInfo inc = ed("com.chrome", 802, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        for (EditorInfo sens : new EditorInfo[]{pwd, pin, inc, null}) {
            ims.setEditorInfo(fieldA); ims.setText(""); ims.appendAndRecord(fieldA, "Secret"); ims.setEditorInfo(sens);
            for (String cmd : new String[]{"undo", "clear all", "orb mode"}) assertFalse(exec(ims, sens, cmd).handled);
            RamblerVoiceCommandRuntime.recordDictationCommit(sens, "password123");
            ims.setEditorInfo(fieldA);
            assertFalse(RamblerVoiceCommandRuntime.undoLastDictation(ims));
        }

        ims.setEditorInfo(fieldA); ims.setText(""); ims.appendAndRecord(fieldA, "Message in WhatsApp");
        assertTrue(RamblerVoiceCommandRuntime.clearAllWithUndo(ims)); assertEquals("", ims.text());
        EditorInfo fieldB = multiline("com.google.android.keep", 803);
        RamblerVoiceCommandRuntime.onEditorFieldChanged(fieldB);
        ims.setEditorInfo(fieldB); ims.setText("Note in Keep");
        assertFalse(RamblerVoiceCommandRuntime.restoreClearedText(ims));
        assertFalse(RamblerVoiceCommandRuntime.undoLastDictation(ims));
        assertEquals("Note in Keep", ims.text());
    }

    private static final class RecordingOrbBridge implements RamblerVoiceCommandRuntime.OrbBridge {
        String lastFeedbackLabel, lastLanguageQuery; Runnable lastUndoAction; int expandCalls, shrinkCalls, exitFloatingCalls;
        void reset() { lastFeedbackLabel = null; lastUndoAction = null; lastLanguageQuery = null; expandCalls = shrinkCalls = exitFloatingCalls = 0; }
        @Override public void showCommandFeedbackPill(String l, Runnable u) { lastFeedbackLabel = l; lastUndoAction = u; }
        @Override public boolean switchLanguageByQuery(Context c, String q) { lastLanguageQuery = q; return true; }
        @Override public void expandFromOrb() { expandCalls++; }
        @Override public void shrinkToOrb() { shrinkCalls++; }
        @Override public void exitFloatingMode() { exitFloatingCalls++; }
    }

    private static final class FakeIms extends InputMethodService {
        private final FakeInputConnection connection; private EditorInfo currentInfo;
        FakeIms(Context ctx, EditorInfo info, String text) { currentInfo = info; connection = new FakeInputConnection(new View(ctx), text); }
        void setEditorInfo(EditorInfo i) { currentInfo = i; }
        void setText(String t) { connection.setBuffer(t); }
        void setCursor(int p) { Selection.setSelection(connection.getEditable(), p); }
        String text() { return connection.getEditable().toString(); }
        void appendAndRecord(EditorInfo info, String span) { connection.commitText(span, 1); RamblerVoiceCommandRuntime.recordDictationCommit(info, span); }
        @Override public InputConnection getCurrentInputConnection() { return connection; }
        @Override public EditorInfo getCurrentInputEditorInfo() { return currentInfo; }
    }

    private static final class FakeInputConnection extends BaseInputConnection {
        private final SpannableStringBuilder editable = new SpannableStringBuilder();
        boolean returnNullExtractedText; int lastEditorAction; final List<Integer> sentKeyCodes = new ArrayList<>();
        FakeInputConnection(View v, String t) { super(v, true); setBuffer(t); }
        void setBuffer(String t) { editable.clear(); if (t != null) editable.append(t); Selection.setSelection(editable, editable.length()); }
        @Override public Editable getEditable() { return editable; }
        @Override public ExtractedText getExtractedText(ExtractedTextRequest r, int f) {
            if (returnNullExtractedText) return null;
            ExtractedText et = new ExtractedText(); et.text = editable.toString();
            et.selectionStart = Selection.getSelectionStart(editable); et.selectionEnd = Selection.getSelectionEnd(editable); return et;
        }
        @Override public boolean performEditorAction(int a) { lastEditorAction = a; return true; }
        @Override public boolean sendKeyEvent(KeyEvent e) { if (e != null && e.getAction() == KeyEvent.ACTION_DOWN) sentKeyCodes.add(e.getKeyCode()); return true; }
    }
}
