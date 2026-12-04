package dev.jason.gboardpatches.extension.toprowswipe;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GboardTopRowSwipeRuntimeLimitsDialogSourceTest {
    @Test
    public void runtimeLimitsDialogExposesEditableLimitsAndSaveAction() throws Exception {
        String source = new String(
                Files.readAllBytes(Path.of(
                        "src/main/java/dev/jason/gboardpatches/extension/toprowswipe/"
                                + "GboardTopRowSwipeSlotActions.java")),
                StandardCharsets.UTF_8);

        String method = extractMethod(
                source, "private static void showJavaScriptRuntimeLimitsDialog(Activity activity,");
        Assert.assertTrue(method.contains(".setPositiveButton(strings.saveButton, null)"));
        Assert.assertTrue(method.contains("dialog.getButton(AlertDialog.BUTTON_POSITIVE)"));
        Assert.assertTrue(method.contains(
                "GboardTopRowSwipeSettings.writeJavaScriptRuntimeLimits(context, edited)"));
    }

    private static String extractMethod(String source, String signature) {
        int signatureIndex = source.indexOf(signature);
        Assert.assertTrue("Missing method signature: " + signature, signatureIndex >= 0);

        int bodyStart = source.indexOf('{', signatureIndex);
        Assert.assertTrue("Missing method body start: " + signature, bodyStart >= 0);

        int depth = 0;
        for (int index = bodyStart; index < source.length(); index++) {
            char current = source.charAt(index);
            if (current == '{') {
                depth++;
            } else if (current == '}') {
                depth--;
                if (depth == 0) {
                    return source.substring(signatureIndex, index + 1);
                }
            }
        }
        throw new AssertionError("Unterminated method body: " + signature);
    }
}
