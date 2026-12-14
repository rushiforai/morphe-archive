package dev.jason.gboardpatches.extension.toprowswipe;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GboardQuickJsFeatureSourceTest {
    @Test
    public void finishSlotScriptTreatsFalseCommitTextAsFailure() throws Exception {
        String source = readSource(
                "src/main/java/dev/jason/gboardpatches/extension/toprowswipe/"
                        + "GboardQuickJsFeature.java");

        String method = extractMethod(source, "private static void finishSlotScript(");
        Assert.assertTrue(method.contains("CommitOutcome outcome = commitScriptOutputDetailed("));
        Assert.assertTrue(method.contains("if (!outcome.committed) {"));
        Assert.assertTrue(method.contains("commitFailed = true;"));
        Assert.assertTrue(method.contains(
                "\"Failed to commit QuickJS top-row slot result\""));

        String commitMethod = extractMethod(
                source, "public static boolean commitScriptOutput(");
        Assert.assertTrue(commitMethod.contains("return commitScriptOutputTrackingReplace("));

        String trackingMethod = extractMethod(
                source, "static boolean commitScriptOutputTrackingReplace(");
        Assert.assertTrue(trackingMethod.contains("return commitScriptOutputDetailed("));
        Assert.assertTrue(trackingMethod.contains(".fullReplaced;"));

        String detailedMethod = extractMethod(
                source, "static CommitOutcome commitScriptOutputDetailed(");
        Assert.assertTrue(detailedMethod.contains("if (inputConnection == null || output == null)"));
        Assert.assertTrue(detailedMethod.contains("return new CommitOutcome(false, false, null);"));
        Assert.assertTrue(detailedMethod.contains("boolean ok = inputConnection.commitText(output, 1);"));

        String replaceAllTextMethod = extractMethod(source, "public boolean replaceAllText(");
        Assert.assertTrue(replaceAllTextMethod.contains(
                "boolean committed = commitScriptOutput(ic, safe, captured, false);"));
        Assert.assertTrue(replaceAllTextMethod.contains("return Boolean.valueOf(committed);"));
    }

    private static String readSource(String path) throws Exception {
        return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8);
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
