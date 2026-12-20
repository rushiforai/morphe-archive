package dev.jason.gboardpatches.extension.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;
public final class GboardPatchesSettingsFeatureHostTest {
    @Test public void featureFacingHostExposesOnlyStateAndOneIntentSink() {
        Set<String> methods = new TreeSet<String>();
        for (Method method : GboardPatchesSettingsContract.FeatureHost.class.getDeclaredMethods()) { methods.add(method.getName()); }
        assertEquals(new TreeSet<String>(Arrays.asList("getContext", "getOfflineSpeechLanguages", "submit")), methods);
    }
    @Test public void featuresBuildAgainstNarrowHostInsteadOfPlatformAdapter() throws Exception {
        Method buildScreen = GboardPatchesSettingsContract.Feature.class.getMethod("buildScreen", GboardPatchesSettingsContract.FeatureHost.class);
        assertEquals(GboardPatchesSettingsContract.Screen.class, buildScreen.getReturnType());
    }
    @Test public void reusableInMemoryAdapterExecutesFeatureIntents() {
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(); GboardPatchesSettingsContract.refresh(host);
        assertEquals(1, host.getRefreshCount());
    }
    @Test public void activitySubmitsInitialRenderOnlyFromResume() throws Exception {
        String source = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java")), StandardCharsets.UTF_8);
        String onCreate = source.substring(source.indexOf("protected void onCreate"), source.indexOf("protected void onNewIntent"));
        assertFalse(onCreate.contains("scheduleDeferredRender()")); assertContainsAll(source, "GboardPatchesSettingsOrchestrator.Event.resume()");
        assertContainsAll(source, "GboardPatchesSettingsContract.Intent intent = " + "effect.getPayload()");
        assertFalse(source.contains("instanceof GboardPatchesSettingsContract.Intent"));
    }
    @Test public void reusableAdapterCapturesManagedDialogAndCompletesDismissCallback() {
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(); AtomicReference<Runnable> dismiss = new AtomicReference<Runnable>();
        GboardPatchesSettingsContract.ManagedDialogAction action = onDismiss -> {
            dismiss.set(onDismiss); return true;
        };
        GboardPatchesSettingsContract.showManagedDialog(host, action); assertSame(action, host.getManagedDialogAction()); assertNotNull(dismiss.get());
        dismiss.get().run(); assertEquals(1, host.getManagedDialogDismissCount());
    }
    @Test public void managedDialogNoShowAndDuplicateDismissCompleteExactlyOnce() {
        GboardPatchesSettingsTestHost noShowHost = new GboardPatchesSettingsTestHost();
        GboardPatchesSettingsContract.showManagedDialog(noShowHost, onDismiss -> false); assertEquals(1, noShowHost.getManagedDialogDismissCount());
        GboardPatchesSettingsTestHost duplicateHost = new GboardPatchesSettingsTestHost();
        GboardPatchesSettingsContract.showManagedDialog(duplicateHost, onDismiss -> {
            onDismiss.run(); onDismiss.run(); return true;
        });
        assertEquals(1, duplicateHost.getManagedDialogDismissCount());
    }
    @Test public void customFeatureDialogsUseManagedIntentSeam() throws Exception {
        String symbolFooter = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/symbolfooter/" + "GboardSymbolFooterOrderSettingsFeature.java")), StandardCharsets.UTF_8);
        assertTrue(symbolFooter.contains("GboardPatchesSettingsContract.showManagedDialog(host, onDismiss ->"));
    }
}
