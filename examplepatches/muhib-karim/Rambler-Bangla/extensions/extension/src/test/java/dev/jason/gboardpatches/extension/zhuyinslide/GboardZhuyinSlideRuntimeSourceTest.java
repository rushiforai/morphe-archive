package dev.jason.gboardpatches.extension.zhuyinslide;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.readMainSource;
import static org.junit.Assert.*;
import org.junit.Test;
public final class GboardZhuyinSlideRuntimeSourceTest {
    @Test public void reflectionSupportUsesOnlyTheExact1853ActionAndPointerContract() throws Exception {
        String source = readMainSource("zhuyinslide/" + "GboardZhuyinSlideRuntimeSupport.java");
        assertContainsAll(source, "com.google.android.libraries.inputmethod.metadata.SoftKeyDef", "ACTION_TYPE_CLASS = \"qae\"");
        assertContainsAll(source, "com.google.android.libraries.inputmethod.metadata.ActionDef", "ACTION_ENTRY_CLASS = \"qbc\"");
        assertContainsAll(source, "ACTION_BUILDER_CLASS = \"qaf\"", "METADATA_BUILDER_CLASS = \"qcv\"", "INTENTION_CLASS = \"qbb\"");
        assertContainsAll(source, "POINTER_TRACKER_CLASS = \"qin\"", "getDeclaredMethod(\"s\", actionSetClass, long.class)");
        assertContainsAll(source, "actionSetClass.getDeclaredField(\"h\")", "actionSetClass.getDeclaredField(\"i\")");
        assertContainsAll(source, "actionSetClass.getDeclaredField(\"h\")", "actionSetClass.getDeclaredMethod(\"g\", actionTypeClass)");
        assertContainsAll(source, "actionSetClass.getDeclaredMethod(\"h\", actionTypeClass)", "pointerTrackerClass.getDeclaredField(\"m\")");
        assertContainsAll(source, "pointerTrackerClass.getDeclaredMethod(\"i\")");
        assertContainsAll(source, "pointerTrackerClass.getDeclaredMethod(", "\"h\", float.class, float.class, actionTypeClass");
        assertContainsNone(source, "ACTION_SET_CLASS = \"owd\"", "POINTER_TRACKER_CLASS = \"pbl\"");
        for (String stale : new String[] {
            "oaa", "nxi", "nxl", "nyf", "nxj", "nzv", "nye", "ofk", "ofi"
        }) { assertFalse("Found stale target name " + stale, source.contains("\"" + stale + "\"")); }
    }
    @Test public void runtimeUsesWeakIdentityForMetadataCachesMarkersAndPointerOwners() throws Exception {
        String source = readMainSource("zhuyinslide/" + "GboardZhuyinSlideRuntime.java");
        assertContainsAll(source, "WeakIdentityMap<Object> patchedMetadataByOriginal", "WeakIdentityMap<Boolean> patchedMetadataMarkers");
        assertContainsAll(source, "WeakIdentityMap<Boolean> unpatchedMetadataMarkers", "WeakIdentityMap<PointerAnchor> pointerAnchors");
        assertContainsAll(source, "System.identityHashCode(referent)"); assertFalse(source.contains("WeakHashMap"));
    }
    @Test public void pointerContractCapturesBeforeSuppressionAndFailsOpenOnErrors() throws Exception {
        String source = readMainSource("zhuyinslide/" + "GboardZhuyinSlideRuntime.java");
        String method = methodBody(source, "public static boolean maybeCaptureAndShouldSuppressRetarget(", "public static void clearPointerState(");
        int anchorLookup = method.indexOf("pointerAnchors.get(tracker)"); int stockOwnerLookup = method.indexOf("handles.hasCurrentOwner(tracker)");
        int markerLookup = method.indexOf("isPatchedMetadata(metadata)"); int capture = method.indexOf("pointerAnchors.put(tracker");
        int resolve = method.indexOf("handles.resolveGestureAction(tracker, x, y)"); assertTrue(anchorLookup >= 0);
        assertTrue(stockOwnerLookup > anchorLookup); assertTrue(markerLookup > stockOwnerLookup); assertTrue(capture > markerLookup);
        assertTrue(resolve > capture); assertContainsAll(method, "catch (Throwable ignored)", "return false;");
    }
    @Test public void markerPropagationRequiresAWeakIdentityMarkedSourceAndDistinctTarget() throws Exception {
        String source = readMainSource("zhuyinslide/" + "GboardZhuyinSlideRuntime.java");
        String method = methodBody(source, "public static void inheritPatchedMetadata(", "public static boolean maybeCaptureAndShouldSuppressRetarget(");
        assertContainsAll(method, "source == null || target == null || source == target", "!isPatchedMetadata(source)");
        assertContainsAll(method, "patchedMetadataMarkers.put(target, Boolean.TRUE)"); assertFalse(method.contains("equals("));
    }
    private static String methodBody(String source, String startMarker, String endMarker) {
        int start = source.indexOf(startMarker); int end = source.indexOf(endMarker, start); assertTrue(start >= 0 && end > start);
        return source.substring(start, end);
    }
}
