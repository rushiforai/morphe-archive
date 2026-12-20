package dev.jason.gboardpatches.extension.calculator;

import static org.junit.Assert.*;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import org.junit.Test;

public final class GboardCalculatorSafetyTest {
    @Test public void booleanValueUsesFallbackWhenSnapshotReadFails() {
        assertTrue(GboardCalculatorSafety.booleanValue(() -> true, false));
        assertFalse(GboardCalculatorSafety.booleanValue(() -> { throw new IllegalStateException("preference read failed"); }, false));
    }

    @Test public void runContainsCallbackFailures() {
        GboardCalculatorSafety.run(() -> { throw new IllegalStateException("callback failed"); });
    }

    @Test public void sensitiveEditorGuardFailsClosedForNullPasswordPinAndIncognito() {
        assertTrue(GboardCalculatorSafety.isSensitiveEditor((EditorInfo) null));
        assertTrue(GboardCalculatorSafety.isSensitiveEditor((Object) null));
        assertTrue(GboardCalculatorSafety.isSensitiveEditor("non-ime-receiver"));
        assertTrue(GboardCalculatorSafety.isSensitiveEditor(InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING));
        for (int type : new int[]{
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD}) {
            assertTrue(GboardCalculatorSafety.isSensitiveEditor(type, 0));
        }
    }

    @Test public void sensitiveEditorGuardAllowsStandardTextAndNumberFields() {
        for (int type : new int[]{
                InputType.TYPE_CLASS_TEXT,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL,
                InputType.TYPE_NULL}) {
            assertFalse(GboardCalculatorSafety.isSensitiveEditor(type, 0));
        }
    }
}
