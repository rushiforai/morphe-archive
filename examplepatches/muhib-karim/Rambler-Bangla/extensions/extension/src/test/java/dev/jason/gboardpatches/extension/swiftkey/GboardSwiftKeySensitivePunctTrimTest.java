package dev.jason.gboardpatches.extension.swiftkey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.Editable;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(RobolectricTestRunner.class)
public final class GboardSwiftKeySensitivePunctTrimTest {
    private Context app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        GboardSwiftKeyRuntime.resetForTesting();
        GboardSwiftKeySettings.writeEnabled(app, true);
        GboardSwiftKeySettings.writePunctTrimEnabled(app, true);
        GboardSwiftKeySettings.writeShiftCaseEnabled(app, false);
        GboardSwiftKeySettings.writeTypingStatsEnabled(app, false);
    }

    @After
    public void tearDown() {
        GboardSwiftKeyRuntime.resetForTesting();
    }

    @Test
    public void punctTrimSkipsPasswordAndNoPersonalizedLearningEditors() {
        AtomicBoolean readCalled = new AtomicBoolean(false);
        AtomicBoolean deleteCalled = new AtomicBoolean(false);
        EditText editText = new EditText(app);
        editText.setText("secret ");
        editText.setSelection(7);
        InputConnection spyIc = new BaseInputConnection(editText, true) {
            @Override
            public Editable getEditable() {
                return editText.getText();
            }

            @Override
            public CharSequence getTextBeforeCursor(int n, int flags) {
                readCalled.set(true);
                return super.getTextBeforeCursor(n, flags);
            }

            @Override
            public boolean deleteSurroundingText(int beforeLength, int afterLength) {
                deleteCalled.set(true);
                return super.deleteSurroundingText(beforeLength, afterLength);
            }
        };

        EditorInfo passwordInfo = new EditorInfo();
        passwordInfo.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        InputMethodService ims = fakeIme(app, spyIc, passwordInfo);

        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        assertFalse("Must not read text in password field", readCalled.get());
        assertFalse("Must not delete text in password field", deleteCalled.get());
        assertEquals("secret ", editText.getText().toString());

        EditorInfo incognitoInfo = new EditorInfo();
        incognitoInfo.inputType = InputType.TYPE_CLASS_TEXT;
        incognitoInfo.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        InputMethodService incognitoIms = fakeIme(app, spyIc, incognitoInfo);

        GboardSwiftKeyRuntime.onSoftKeyEvent(incognitoIms, "PRESS", KeyEvent.KEYCODE_COMMA, ",");
        assertFalse("Must not read text in incognito field", readCalled.get());
        assertFalse("Must not delete text in incognito field", deleteCalled.get());
    }

    @Test
    public void punctTrimStillWorksInNormalTextEditors() {
        EditText editText = new EditText(app);
        editText.setText("hello ");
        editText.setSelection(6);
        InputConnection ic = new BaseInputConnection(editText, true) {
            @Override
            public Editable getEditable() {
                return editText.getText();
            }
        };

        EditorInfo normalInfo = new EditorInfo();
        normalInfo.inputType = InputType.TYPE_CLASS_TEXT;
        InputMethodService ims = fakeIme(app, ic, normalInfo);

        GboardSwiftKeyRuntime.onSoftKeyEvent(ims, "PRESS", KeyEvent.KEYCODE_PERIOD, ".");
        assertEquals("hello", editText.getText().toString());
        assertTrue(GboardSwiftKeyRuntime.isSensitiveField(null));
    }

    private static InputMethodService fakeIme(Context base, InputConnection ic, EditorInfo info) {
        return new InputMethodService() {
            {
                attachBaseContext(base);
            }

            @Override
            public Context getApplicationContext() {
                return base;
            }

            @Override
            public InputConnection getCurrentInputConnection() {
                return ic;
            }

            @Override
            public EditorInfo getCurrentInputEditorInfo() {
                return info;
            }
        };
    }
}
