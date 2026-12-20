package dev.jason.gboardpatches.extension.zhuyinbottomrow;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardZhuyinBottomRowWeightRuntimeSourceTest {
    @Test public void runtimeSupportUsesExact1853MetadataContractWithoutBaselineFallback() throws Exception {
        String source = readRuntimeSupportSource(); assertContainsAll(source, "private static final String ACTION_TYPE_CLASS = \"qae\";");
        assertContainsAll(source, "\"com.google.android.libraries.inputmethod.metadata.SoftKeyDef\"");
        assertContainsAll(source, "\"com.google.android.libraries.inputmethod.metadata.ActionDef\"");
        assertContainsAll(source, "private static final String ACTION_DATA_CLASS = \"qbc\";", "softKeyViewClass.getDeclaredField(\"e\")");
        assertContainsAll(source, "actionSetClass.getDeclaredField(\"i\")", "actionSetClass.getDeclaredMethod(\"g\", actionTypeClass)");
        assertContainsAll(source, "actionDefClass.getDeclaredField(\"f\")", "actionDataClass.getDeclaredField(\"e\")");
        assertContainsNone(source, "\"nxi\"", "\"oaa\"", "\"nxl\"", "\"nyf\"", "getDeclaredField(\"n\")", "getDeclaredMethod(\"a\", actionTypeClass)");
        assertContainsNone(source, "= \"owd\"", "= \"oth\"");
    }
    @Test public void runtimeResolvesOriginalMetadataBeforeInspectingReceiverAndFooterLabels() throws Exception {
        String source = readRuntimeSource(); assertContainsAll(source, "resolveKeyMetadataForInterop(handles.softKeyMetadataField.get(softKeyView))");
        assertContainsAll(source, "resolveKeyMetadataForInterop(handles.softKeyMetadataField.get(keyView))");
    }
    @Test public void runtimeValidatesAllLayoutParamsBeforeMutatingAnyWeight() throws Exception {
        String source = readRuntimeSource();
        assertContainsAll(source, "LinearLayout.LayoutParams[] paramsByTarget = resolveLinearLayoutParams(weightTargets);");
        assertContainsAll(source, "if (paramsByTarget == null) {", "private static LinearLayout.LayoutParams[] resolveLinearLayoutParams(");
    }
    private static String readRuntimeSource() throws Exception {
        return new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/" + "zhuyinbottomrow/GboardZhuyinBottomRowWeightRuntime.java")), StandardCharsets.UTF_8);
    }
    private static String readRuntimeSupportSource() throws Exception {
        return new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/" + "zhuyinbottomrow/" + "GboardZhuyinBottomRowWeightRuntimeSupport.java")), StandardCharsets.UTF_8);
    }
}
