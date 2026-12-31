package dev.jason.gboardpatches.extension.swiftkey;
import static org.junit.Assert.*;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.Editable;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import java.util.concurrent.atomic.AtomicBoolean;
@RunWith(RobolectricTestRunner.class) public final class GboardSwiftKeySensitivePunctTrimTest {
    private Context app;
    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); GboardSwiftKeyRuntime.resetForTesting(); GboardSwiftKeySettings.writeEnabled(app, true);
        GboardSwiftKeySettings.writePunctTrimEnabled(app, true); GboardSwiftKeySettings.writeShiftCaseEnabled(app, false);
        GboardSwiftKeySettings.writeTypingStatsEnabled(app, false);
    }
    @After public void tearDown() { GboardSwiftKeyRuntime.resetForTesting(); }
    @Test public void punctTrimSkipsPasswordAndNoPersonalizedLearningEditors() {
        AtomicBoolean readCalled = new AtomicBoolean(false); AtomicBoolean deleteCalled = new AtomicBoolean(false); EditText editText = new EditText(app);
        editText.setText("secret "); editText.setSelection(7);
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
            @Override public CharSequence getTextBeforeCursor(int n, int flags) { readCalled.set(true); return super.getTextBeforeCursor(n, flags); }
            @Override public boolean deleteSurroundingText(int beforeLength, int afterLength) {
                deleteCalled.set(true); return super.deleteSurroundingText(beforeLength, afterLength);
            }
        };
        EditorInfo passwordInfo = new EditorInfo(); passwordInfo.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        InputMethodService ims = fakeIme(app, spyIc, passwordInfo); GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        assertFalse("Must not read text in password field", readCalled.get()); assertFalse("Must not delete text in password field", deleteCalled.get());
        assertEquals("secret ", editText.getText().toString()); EditorInfo incognitoInfo = new EditorInfo();
        incognitoInfo.inputType = InputType.TYPE_CLASS_TEXT; incognitoInfo.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        InputMethodService incognitoIms = fakeIme(app, spyIc, incognitoInfo);
        GboardSwiftKeyRuntime.onSoftKeyEvent(incognitoIms, "PRESS", KeyEvent.KEYCODE_COMMA, ",");
        assertFalse("Must not read text in incognito field", readCalled.get()); assertFalse("Must not delete text in incognito field", deleteCalled.get());
    }
    @Test public void punctTrimStillWorksInNormalTextEditors() {
        EditText editText = new EditText(app); editText.setText("hello "); editText.setSelection(6);
        java.util.List<String> calls = new java.util.ArrayList<>();
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
            @Override public boolean finishComposingText() { calls.add("finish"); return super.finishComposingText(); }
            @Override public boolean deleteSurroundingText(int beforeLength, int afterLength) { calls.add("delete"); return super.deleteSurroundingText(beforeLength, afterLength); }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT; InputMethodService ims = fakeIme(app, spyIc, normalInfo);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_SPACE, " ");
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, "."); assertEquals("hello", editText.getText().toString());
        assertEquals(java.util.Arrays.asList("finish", "delete"), calls);
        assertTrue(GboardSwiftKeyRuntime.isSensitiveField(null));
    }
    @Test public void smartTrimSkipsGboardsAutoSpaceAfterPickedSuggestion() {
        EditText editText = new EditText(app); editText.setText("Information "); editText.setSelection(12);
        java.util.List<String> calls = new java.util.ArrayList<>();
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
            @Override public boolean finishComposingText() { calls.add("finish"); return super.finishComposingText(); }
            @Override public boolean deleteSurroundingText(int beforeLength, int afterLength) { calls.add("delete"); return super.deleteSurroundingText(beforeLength, afterLength); }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT; InputMethodService ims = fakeIme(app, spyIc, normalInfo);
        // Gboard committed a suggestion and owns the trailing auto-space: Gboard removes it on punctuation.
        GboardSwiftKeyRuntime.noteNativeSuggestionAccepted();
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, "?");
        assertEquals("Gboard's own auto-space must not be trimmed twice", "Information ", editText.getText().toString());
        assertTrue("Smart trim must not touch the InputConnection for Gboard's auto-space", calls.isEmpty());
    }
    @Test public void smartTrimRunsAfterRamblerStripCommitWithTrailingSpace() {
        EditText editText = new EditText(app); editText.setText("Information "); editText.setSelection(12);
        java.util.List<String> calls = new java.util.ArrayList<>();
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
            @Override public boolean finishComposingText() { calls.add("finish"); return super.finishComposingText(); }
            @Override public boolean deleteSurroundingText(int beforeLength, int afterLength) { calls.add("delete"); return super.deleteSurroundingText(beforeLength, afterLength); }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT; InputMethodService ims = fakeIme(app, spyIc, normalInfo);
        GboardSwiftKeyRuntime.noteSuggestionCommitted(true);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, "?");
        assertEquals("Information", editText.getText().toString());
        assertEquals(java.util.Arrays.asList("finish", "delete"), calls);
    }
    @Test public void smartTrimSkipsStripCommitWithoutTrailingSpaceAndClearsAfterOtherKeys() {
        EditText editText = new EditText(app); editText.setText("Information "); editText.setSelection(12);
        java.util.concurrent.atomic.AtomicInteger deletes = new java.util.concurrent.atomic.AtomicInteger();
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
            @Override public boolean deleteSurroundingText(int beforeLength, int afterLength) { deletes.incrementAndGet(); return super.deleteSurroundingText(beforeLength, afterLength); }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT; InputMethodService ims = fakeIme(app, spyIc, normalInfo);
        GboardSwiftKeyRuntime.noteSuggestionCommitted(false);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, "?");
        assertEquals(0, deletes.get());
        // A manual space arms trim, but the next letter key clears it again.
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_SPACE, " ");
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_A, "a");
        assertFalse(GboardSwiftKeyRuntime.isSpacePendingTrimForTesting());
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, "?");
        assertEquals(0, deletes.get());
    }
    @Test public void smartTrimRejectsSpaceWhenCursorOrTextChangedAfterSpacePress() {
        EditText editText = new EditText(app); editText.setText("hello"); editText.setSelection(5);
        java.util.concurrent.atomic.AtomicInteger deletes = new java.util.concurrent.atomic.AtomicInteger();
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
            @Override public boolean deleteSurroundingText(int beforeLength, int afterLength) { deletes.incrementAndGet(); return super.deleteSurroundingText(beforeLength, afterLength); }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT; InputMethodService ims = fakeIme(app, spyIc, normalInfo);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_SPACE, " ");
        // Simulate glide/voice/cursor move landing after a different word with an auto-space.
        editText.setText("something "); editText.setSelection(10);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        assertEquals("Stale space anchor must not delete after a different word", "something ", editText.getText().toString());
        assertEquals(0, deletes.get());
    }
    @Test public void smartTrimHandlesRealGboardPreSpaceSequenceAndAutoCapI() {
        EditText editText = new EditText(app); editText.setText("hello"); editText.setSelection(5);
        InputConnection ic = new BaseInputConnection(editText, true) {
            @Override public Editable getEditable() { return editText.getText(); }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT; InputMethodService ims = fakeIme(app, ic, normalInfo);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_SPACE, " ");
        editText.getText().append(' '); editText.setSelection(6);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        assertEquals("hello", editText.getText().toString());

        GboardSwiftKeySettings.writeAutoCapIEnabled(app, true);
        GboardSwiftKeyRuntime.invalidateCache();
        editText.setText("i"); editText.setSelection(1);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_SPACE, " ");
        editText.getText().append(' '); editText.setSelection(2);
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        assertEquals("I", editText.getText().toString());
    }
    @Test public void punctuationDoesNotTouchInputConnectionWhenAssistiveTogglesAreOff() {
        GboardSwiftKeySettings.writePunctTrimEnabled(app, false); GboardSwiftKeySettings.writeAutoCapIEnabled(app, false);
        java.util.concurrent.atomic.AtomicInteger icCalls = new java.util.concurrent.atomic.AtomicInteger();
        InputConnection unwiredIc = new BaseInputConnection(new EditText(app), true) {
            @Override public Editable getEditable() { icCalls.incrementAndGet(); return null; }
            @Override public CharSequence getSelectedText(int flags) { icCalls.incrementAndGet(); return null; }
        };
        EditorInfo normalInfo = new EditorInfo(); normalInfo.inputType = InputType.TYPE_CLASS_TEXT;
        InputMethodService ims = new InputMethodService() {
            { attachBaseContext(app); }
            @Override public Context getApplicationContext() { return app; }
            @Override public InputConnection getCurrentInputConnection() { icCalls.incrementAndGet(); return unwiredIc; }
            @Override public EditorInfo getCurrentInputEditorInfo() { return normalInfo; }
        };
        GboardSwiftKeyRuntime.invalidateCache();
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_COMMA, ",");
        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_SPACE, null);
        assertEquals("SwiftKey punctuation must not touch the InputConnection when both assistive toggles are off", 0, icCalls.get());
    }
    private static InputMethodService fakeIme(Context base, InputConnection ic, EditorInfo info) {
        return new InputMethodService() {
            { attachBaseContext(base); }
            @Override public Context getApplicationContext() { return base; }
            @Override public InputConnection getCurrentInputConnection() { return ic; }
            @Override public EditorInfo getCurrentInputEditorInfo() { return info; }
        };
    }
}
