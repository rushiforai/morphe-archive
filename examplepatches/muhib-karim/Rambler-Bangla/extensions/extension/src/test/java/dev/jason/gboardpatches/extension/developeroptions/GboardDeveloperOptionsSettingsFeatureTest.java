package dev.jason.gboardpatches.extension.developeroptions;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.readModuleFile;
import org.junit.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardFeatureGroup;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;
import static org.junit.Assert.*;
public final class GboardDeveloperOptionsSettingsFeatureTest {
    @Test public void groupedEntryRequestsOfficialHeaderWithoutOpeningIntermediateScreen() {
        GboardDeveloperOptionsSettingsFeature developer = new GboardDeveloperOptionsSettingsFeature("Developer options", "Open Developer options and the Flag Editor.");
        GboardPatchesSettingsContract.Feature visibleDeveloper = (GboardPatchesSettingsContract.Feature) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {
            GboardPatchesSettingsContract.Feature.class
        }, (proxy, method, args) -> "isAvailable".equals(method.getName()) ? true : method.invoke(developer, args));
        AtomicInteger openedHeader = new AtomicInteger();
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost() {
            @Override public void openTargetSettingsHeader(int headerKeyResourceId) { openedHeader.set(headerKeyResourceId); }
        };
        GboardFeatureGroup group = new GboardFeatureGroup("More settings", "", "Gboard", "", "", "", List.of(visibleDeveloper));
        GboardPatchesSettingsContract.NavigationRow row = (GboardPatchesSettingsContract.NavigationRow) group.buildScreen(host).getRows().get(0);
        row.getAction().run(); assertEquals(0x7f140a6d, openedHeader.get()); assertNull(host.getOpenedFeature());
    }
    @Test public void rootEntryIsDirectAndRequestsOnlyThe1853HeaderId() throws Exception {
        Path sourcePath = Path.of("src/main/java/dev/jason/gboardpatches/extension/developeroptions/" + "GboardDeveloperOptionsSettingsFeature.java");
        assertTrue("Developer options settings feature missing", Files.isRegularFile(sourcePath));
        Class<?> featureClass = Class.forName("dev.jason.gboardpatches.extension.developeroptions." + "GboardDeveloperOptionsSettingsFeature");
        Constructor<?> constructor = featureClass.getDeclaredConstructor(String.class, String.class); constructor.setAccessible(true);
        Object feature = constructor.newInstance("Developer options", "Open Developer options and the Flag Editor.");
        AtomicInteger openedHeader = new AtomicInteger(); AtomicBoolean openedIntermediateFeature = new AtomicBoolean(false);
        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost() {
            @Override public void openTargetSettingsHeader(int headerKeyResourceId) { openedHeader.set(headerKeyResourceId); }
            @Override public void openFeature(GboardPatchesSettingsContract.Feature openedFeature) { openedIntermediateFeature.set(true); }
        };
        Method openRootEntry = featureClass.getMethod("openRootEntry", GboardPatchesSettingsContract.FeatureHost.class);
        openRootEntry.invoke(feature, host); assertEquals(0x7f140a6d, openedHeader.get()); assertFalse(openedIntermediateFeature.get());
    }
    @Test public void sourceContainsNoLegacyFragmentOrVersionFallback() throws Exception {
        String featureSource = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/developeroptions/" + "GboardDeveloperOptionsSettingsFeature.java");
        String activitySource = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        assertContainsNone(featureSource, "DeveloperSettingsFragment", ":android:show_fragment");
        assertContainsNone(activitySource, "DeveloperSettingsFragment", ":android:show_fragment", "17.0.10", "versionName.startsWith(");
        assertContainsAll(activitySource, "18.5.4.993608717-release-arm64-v8a", "showUnsupportedDeveloperOptionsPackageDialog(currentPackage");
        assertContainsAll(activitySource, "tryLaunchTargetSettingsHeader(packageName, headerKeyResourceId, true)");
    }
    @Test public void versionSupportRequiresExactFull1853ReleaseName() throws Exception {
        String activityClassName = "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity";
        Method versionCheck = Class.forName(activityClassName).getDeclaredMethod("isSupportedDeveloperOptionsTargetVersion", String.class);
        versionCheck.setAccessible(true); assertEquals(Boolean.TRUE, versionCheck.invoke(null, "18.5.4.993608717-release-arm64-v8a"));
        assertEquals(Boolean.FALSE, versionCheck.invoke(null, "18.5.4"));
        assertEquals(Boolean.FALSE, versionCheck.invoke(null, "18.0.3.954559732-release-arm64-v8a"));
        assertEquals(Boolean.FALSE, versionCheck.invoke(null, "18.5.4.993608717-release-arm64-v8a-debug"));
        assertEquals(Boolean.FALSE, versionCheck.invoke(null, "18.0.3.932364120-release-arm64-v8a"));
        assertEquals(Boolean.FALSE, versionCheck.invoke(null, new Object[] {
            null
        }));
    }
}
