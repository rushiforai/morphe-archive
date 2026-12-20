package dev.jason.gboardpatches.extension.calculator;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import dev.jason.gboardpatches.extension.settings.GboardSettingsTextFiles;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardCalculatorSettingsContractTest {
    @Test public void keyboardToolsGroupEndsWithCalculator() throws Exception {
        String group = read("src/main/java/dev/jason/gboardpatches/extension/keyboard/" + "GboardKeyboardToolsSettingsGroupFeature.java");
        int webSearch = group.indexOf("new GboardFloatingWebSearchSettingsFeature(context)");
        int calculator = group.indexOf("new GboardCalculatorSettingsFeature(context)"); assertTrue(webSearch >= 0); assertTrue(calculator > webSearch);
        assertEquals(calculator, group.lastIndexOf("new GboardCalculatorSettingsFeature(context)"));
    }
    @Test public void usageSectionContainsTheTwoRequestedRowsAndAllLimits() throws Exception {
        String feature = read("src/main/java/dev/jason/gboardpatches/extension/calculator/" + "GboardCalculatorSettingsFeature.java");
        String text = GboardSettingsTextFiles.englishAndTraditionalChinese(); assertTrue(feature.indexOf("usageTitle,") < feature.indexOf("limitsTitle,"));
        assertContainsAll(text, "Inline result suggestion", "Supported range and limits", "Expression length: Up to 128 characters");
        assertContainsAll(text, "Binary operations: Up to 63", "Parentheses depth: Up to 16 levels", "16 significant digits, HALF_EVEN");
        assertContainsAll(text, "Up to 3 decimal places, HALF_UP", "Scientific notation from 10¹²", "Operators: + - * / − × ÷", "full-width （）");
    }
    @Test public void portableRuntimeDoesNotReadTheSettingsBackend() throws Exception {
        String runtime = read("../calculator/src/main/java/dev/jason/gboardpatches/extension/" + "calculator/GboardCalculatorRuntime.java");
        String lifecycle = read("../calculator/src/main/java/dev/jason/gboardpatches/extension/" + "calculator/GboardCalculatorLifecycleRuntime.java");
        assertContainsNone(runtime, "GboardCalculatorSettings", "GboardCalculatorPreferenceContract");
        assertTrue(runtime.contains("onInputViewStarted(Object receiver, boolean enabled)")); assertFalse(lifecycle.contains("GboardCalculatorSettings"));
        assertContainsAll(lifecycle, "pref_simple_calculator_enabled", "booleanValue(", "receiver, enabled");
        assertContainsAll(lifecycle, "GboardCalculatorRuntime.onInputViewStarted(");
    }
    @Test public void calculatorToggleDefaultsToDisabledInSettingsAndLifecycle() throws Exception {
        String lifecycle = read("../calculator/src/main/java/dev/jason/gboardpatches/extension/" + "calculator/GboardCalculatorLifecycleRuntime.java");
        assertFalse(GboardCalculatorSettings.DEFAULT_ENABLED); assertTrue(lifecycle.contains("DEFAULT_ENABLED = false"));
    }
    @Test public void editorOrchestrationAndSuggestionRenderingAreSeparateModules() throws Exception {
        String runtime = read("../calculator/src/main/java/dev/jason/gboardpatches/extension/" + "calculator/GboardCalculatorRuntime.java");
        String view = read("../calculator/src/main/java/dev/jason/gboardpatches/extension/" + "calculator/GboardCalculatorSuggestionView.java");
        String snapshot = read("../calculator/src/main/java/dev/jason/gboardpatches/extension/" + "calculator/GboardCalculatorDisplaySnapshot.java");
        assertContainsNone(runtime, "new HorizontalScrollView", "findKeyboardPanelTop");
        assertContainsAll(view, "HorizontalScrollView", "findKeyboardPanelTop"); assertTrue(snapshot.contains("matchesCurrent("));
    }
    private static String read(String path) throws Exception { return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8); }
}
