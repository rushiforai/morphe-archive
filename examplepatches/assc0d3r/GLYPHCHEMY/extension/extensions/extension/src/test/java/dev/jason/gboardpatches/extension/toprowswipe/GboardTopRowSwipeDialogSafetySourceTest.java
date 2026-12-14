package dev.jason.gboardpatches.extension.toprowswipe;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

public final class GboardTopRowSwipeDialogSafetySourceTest {
    private static final Pattern LISTENER_CALL = Pattern.compile(
            "\\.(setOnClickListener|setOnLongClickListener|setOnTouchListener"
                    + "|setOnCheckedChangeListener"
                    + "|setPositiveButton|setNegativeButton|setNeutralButton"
                    + "|setOnShowListener|setOnDismissListener|setItems|setSingleChoiceItems)\\(");

    @Test
    public void slotActionsWrapDialogAndClipboardCallbacks() throws Exception {
        String source = readSource(
                "src/main/java/dev/jason/gboardpatches/extension/toprowswipe/"
                        + "GboardTopRowSwipeSlotActions.java");
        String safety = readSource(
                "src/main/java/dev/jason/gboardpatches/extension/toprowswipe/"
                        + "GboardTopRowSwipeUiSafety.java");

        Assert.assertTrue(safety.contains("public static View.OnClickListener click("));
        Assert.assertTrue(safety.contains("public static void run(String operation, Runnable action)"));
        Assert.assertTrue(source.contains("GboardTopRowSwipeUiSafety.click("));
    }

    @Test
    public void slotEditorWrapsOnShowAndEditorCallbacks() throws Exception {
        String source = readSource(
                "src/main/java/dev/jason/gboardpatches/extension/toprowswipe/"
                        + "GboardTopRowSwipeSlotEditorDialog.java");

        Assert.assertTrue(source.contains("GboardTopRowSwipeUiSafety.show("));
        Assert.assertTrue(source.contains("GboardTopRowSwipeUiSafety.click("));
        Assert.assertTrue(source.contains("scriptLockButton.setOnClickListener("
                + "GboardTopRowSwipeUiSafety.click("));
        Assert.assertTrue(source.contains("testButton.setOnClickListener("
                + "GboardTopRowSwipeUiSafety.click("));
    }

    private static String readSource(String path) throws Exception {
        return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8);
    }
}
