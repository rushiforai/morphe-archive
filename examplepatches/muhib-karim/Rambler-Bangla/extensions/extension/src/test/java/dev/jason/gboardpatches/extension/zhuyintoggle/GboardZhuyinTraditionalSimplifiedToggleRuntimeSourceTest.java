package dev.jason.gboardpatches.extension.zhuyintoggle;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.readModuleFile;
import static org.junit.Assert.*;
import org.junit.Test;
public final class GboardZhuyinTraditionalSimplifiedToggleRuntimeSourceTest {
    @Test public void reflectionSupportUsesOnlyTheExact1853TargetContract() throws Exception {
        String source = readSupportSource(); assertContainsAll(source, "\"com.google.android.libraries.inputmethod.metadata.SoftKeyDef\"");
        assertContainsAll(source, "private static final String ACTION_TYPE_CLASS = \"qae\";");
        assertContainsAll(source, "\"com.google.android.libraries.inputmethod.metadata.ActionDef\"");
        assertContainsAll(source, "private static final String ACTION_ENTRY_CLASS = \"qbc\";");
        assertContainsAll(source, "private static final String ACTION_BUILDER_CLASS = \"qaf\";");
        assertContainsAll(source, "private static final String METADATA_BUILDER_CLASS = \"qcv\";");
        assertContainsAll(source, "private static final String INTENTION_CLASS = \"qbb\";");
        assertContainsAll(source, "private static final String GESTURE_DISPATCHER_CLASS = \"qil\";");
        assertContainsAll(source, "private static final String PREFERENCE_CLASS = \"qvt\";");
        assertContainsAll(source, "private static final String PREFERENCE_BASE_CLASS = \"cht\";");
        assertContainsAll(source, "public static final int PREFERENCE_KEY_RES_ID = 0x7f140966;");
        assertContainsAll(source, "getDeclaredMethod(\"s\", actionSetClass, long.class)", "getDeclaredField(\"e\")", "getDeclaredField(\"f\")");
        assertContainsAll(source, "actionSetClass.getDeclaredField(\"f\")", "gestureDispatcherClass.getDeclaredField(\"b\")");
        assertContainsAll(source, "gestureDispatcherClass.getDeclaredField(\"c\")", "preferenceClass.getDeclaredMethod(\"I\", Context.class)");
        assertContainsAll(source, "preferenceBaseClass.getDeclaredMethod(", "\"x\", int.class, boolean.class", "\"f\", String.class, boolean.class");
        assertContainsNone(source, "ACTION_SET_CLASS = \"owd\"", "GESTURE_DISPATCHER_CLASS = \"pbj\"", "\"oaa\"", "\"ofi\"", "\"nxi\"", "\"nyf\"");
        assertContainsNone(source, "0x7f0b23fd", "0x7f140969");
    }
    @Test public void popupRequiresExactTrackedViewAndPreservesActionEntries() throws Exception {
        String runtime = readRuntimeSource(); String support = readSupportSource();
        String popupMethod = methodBody(runtime, "public static Object patchPopupAction(", "public static boolean maybeToggle(");
        int trackedLookup = popupMethod.indexOf("VISIBLE_TOGGLE_KEYS.get(sourceView)");
        int actionInspection = popupMethod.indexOf("handles.actionDefinitionName(actionDef)"); assertTrue(trackedLookup >= 0);
        assertTrue(actionInspection > trackedLookup); assertTrue(popupMethod.contains("if (metadata == null)"));
        assertContainsAll(support, "actionBuilderCopyMethod.invoke(builder, actionDef)", "actionBuilderClass.getDeclaredMethod(\"i\", actionDefClass)");
        assertContainsAll(support, "setPopupLabelsMethod.invoke(");
    }
    @Test public void successfulOfficialWritePrecedesConsumptionAndRefreshFailuresStayConsumed() throws Exception {
        String runtime = readRuntimeSource();
        String toggleMethod = methodBody(runtime, "public static boolean maybeToggle(", "private static void refreshVisibleKeys(");
        int write = toggleMethod.indexOf("handles.writeSimplifiedEnabled("); int visibleRefresh = toggleMethod.indexOf("refreshVisibleKeys(");
        int inputRefresh = toggleMethod.indexOf("refreshCurrentInputView("); int consumed = toggleMethod.lastIndexOf("return true;");
        assertTrue(write >= 0); assertTrue(toggleMethod.contains("if (!handles.writeSimplifiedEnabled(")); assertTrue(visibleRefresh > write);
        assertTrue(inputRefresh > write); assertTrue(consumed > visibleRefresh); assertTrue(toggleMethod.contains("catch (Throwable ignored)"));
    }
    @Test public void visibleRefreshSnapshotsWeakViewsAndRebindsFromBaseMetadata() throws Exception {
        String runtime = readRuntimeSource(); String support = readSupportSource();
        assertContainsAll(runtime, "Map<View, Object> snapshot = new HashMap<View, Object>();", "snapshot.putAll(VISIBLE_TOGGLE_KEYS);");
        assertContainsAll(runtime, "handles.buildToggleMetadata(entry.getValue(),", "handles.rebind(entry.getKey(), patched);");
        assertTrue(support.contains("softKeyBindMethod.invoke(softKeyView, metadata, token)"));
        assertContainsAll(runtime, "resolveBaseMetadata(metadata)", "WeakIdentityMap<Object, Boolean>", "WeakIdentityMap<Object, Object>");
    }
    @Test public void currentInputViewUsesAtAndOldSoftKeyboardRefreshPathIsAbsent() throws Exception {
        String runtime = readRuntimeSource(); assertTrue(runtime.contains("getMethod(\"at\", boolean.class)"));
        assertContainsNone(runtime, "getMethod(\"aq\", boolean.class)", "getMethod(\"ao\", boolean.class)", "SoftKeyboardView");
        assertContainsNone(runtime, "jasondevPatchTogglePopupMetadata", "getDeclaredMethod(\"z\"");
    }
    @Test public void toggleMetadataCloneExplicitlyInheritsSlideIdentityFromItsBase() throws Exception {
        String runtime = readRuntimeSource();
        String markMethod = methodBody(runtime, "private static void markPatchedMetadata(", "private static final class WeakIdentityMap");
        assertTrue(runtime.contains("import dev.jason.gboardpatches.extension.zhuyinslide." + "GboardZhuyinSlideRuntime;"));
        assertTrue(markMethod.contains("GboardZhuyinSlideRuntime.inheritPatchedMetadata(base, patched);"));
    }
    private static String methodBody(String source, String startMarker, String endMarker) {
        int start = source.indexOf(startMarker); int end = source.indexOf(endMarker, start);
        assertTrue("Missing method start: " + startMarker, start >= 0); assertTrue("Missing method end: " + endMarker, end > start);
        return source.substring(start, end);
    }
    private static String readRuntimeSource() throws Exception {
        return readModuleFile("src/main/java/dev/jason/gboardpatches/extension/zhuyintoggle/" + "GboardZhuyinTraditionalSimplifiedToggleRuntime.java");
    }
    private static String readSupportSource() throws Exception {
        return readModuleFile("src/main/java/dev/jason/gboardpatches/extension/zhuyintoggle/" + "GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport.java");
    }
}
