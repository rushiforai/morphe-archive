package dev.jason.gboardpatches.extension.calculator;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.Assert;
import org.junit.Test;

public final class GboardCalculatorSafetyTest {
    @Test
    public void booleanValueUsesFallbackWhenSnapshotReadFails() {
        Assert.assertTrue(GboardCalculatorSafety.booleanValue(() -> true, false));
        Assert.assertFalse(GboardCalculatorSafety.booleanValue(() -> {
            throw new IllegalStateException("preference read failed");
        }, false));
    }

    @Test
    public void runContainsCallbackFailures() {
        GboardCalculatorSafety.run(() -> {
            throw new IllegalStateException("callback failed");
        });
    }

    @Test
    public void sensitiveEditorGuardFailsClosedForNullPasswordPinAndIncognito() {
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor((EditorInfo) null));
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor((Object) null));
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor("non-ime-receiver"));

        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_TEXT,
                EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING));
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                0));
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                0));
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                0));
        Assert.assertTrue(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                0));
    }

    @Test
    public void sensitiveEditorGuardAllowsStandardTextAndNumberFields() {
        Assert.assertFalse(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_TEXT, 0));
        Assert.assertFalse(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 0));
        Assert.assertFalse(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL, 0));
        Assert.assertFalse(GboardCalculatorSafety.isSensitiveEditor(
                InputType.TYPE_NULL, 0));
    }
}
