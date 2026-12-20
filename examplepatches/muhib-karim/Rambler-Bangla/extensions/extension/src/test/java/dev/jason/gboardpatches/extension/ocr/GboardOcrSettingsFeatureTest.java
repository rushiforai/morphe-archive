package dev.jason.gboardpatches.extension.ocr;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import android.content.Context;
import org.junit.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
public final class GboardOcrSettingsFeatureTest {
    @After public void tearDown() { GboardOcrSettingsFeature.resetForTests(); }
    @Test public void screenShowsEveryBackendWithCurrentAndInstallationState() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        CapturingModuleInstallRequester requester = new CapturingModuleInstallRequester();
        FakeModuleAvailabilityChecker availability = new FakeModuleAvailabilityChecker();
        GboardOcrSettingsFeature feature = new GboardOcrSettingsFeature(null, requester, availability);
        GboardPatchesSettingsContract.Screen checkingScreen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.NavigationRow> checkingRows = findBackendRows(checkingScreen.getRows());
        Assert.assertEquals(5, availability.requestCount); Assert.assertEquals("Checking installation status…", checkingRows.get(0).getSummary());
        Assert.assertFalse(checkingRows.get(0).isEnabled()); availability.resolve(GboardOcrEngine.LATIN, true);
        availability.resolve(GboardOcrEngine.CHINESE, true); availability.resolve(GboardOcrEngine.JAPANESE, false);
        availability.resolve(GboardOcrEngine.KOREAN, false); availability.resolve(GboardOcrEngine.DEVANAGARI, true);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.NavigationRow> rows = findBackendRows(screen.getRows()); Assert.assertEquals(5, rows.size());
        Assert.assertEquals("Official models must be downloaded through Google Play services.", screen.getHeaderSummary());
        Assert.assertArrayEquals(new String[]{
            "Latin", "Chinese", "Japanese", "Korean", "Devanagari"
        }, rows.stream().map(row -> row.getTitle().toString()).toArray(String[]::new));
        Assert.assertEquals("Installed", rows.get(0).getSummary()); Assert.assertEquals("Current", rows.get(0).getTrailingText());
        Assert.assertEquals("Installed", rows.get(1).getSummary()); Assert.assertNull(rows.get(1).getTrailingText());
        Assert.assertEquals("Not installed. Tap to download.", rows.get(2).getSummary());
        Assert.assertEquals("Not installed. Tap to download.", rows.get(3).getSummary()); Assert.assertEquals("Installed", rows.get(4).getSummary());
        Assert.assertTrue(rows.stream().noneMatch(GboardPatchesSettingsContract.NavigationRow::shouldShowChevron));
    }
    @Test public void installedBackendSwitchesImmediatelyWithoutDownload() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        CapturingModuleInstallRequester requester = new CapturingModuleInstallRequester();
        FakeModuleAvailabilityChecker availability = new FakeModuleAvailabilityChecker();
        GboardOcrSettingsFeature feature = new GboardOcrSettingsFeature(null, requester, availability); feature.buildScreen(host);
        availability.resolve(GboardOcrEngine.LATIN, true); availability.resolve(GboardOcrEngine.CHINESE, true); availability.resolveRemaining(false);
        List<GboardPatchesSettingsContract.NavigationRow> rows = findBackendRows(feature.buildScreen(host).getRows());
        int refreshesBeforeSelection = host.refreshes; rows.get(1).getAction().run();
        Assert.assertEquals(GboardOcrEngine.CHINESE, GboardOcrSettings.readEngine(preferences)); Assert.assertEquals(0, requester.requestCount);
        Assert.assertEquals(refreshesBeforeSelection + 1, host.refreshes);
    }
    @Test public void missingBackendShowsDownloadingThenInstalledBeforeSwitching() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        FakeModuleAvailabilityChecker availability = new FakeModuleAvailabilityChecker();
        CapturingModuleInstallRequester requester = new CapturingModuleInstallRequester(availability);
        GboardOcrSettingsFeature feature = new GboardOcrSettingsFeature(null, requester, availability); feature.buildScreen(host);
        availability.resolve(GboardOcrEngine.LATIN, true); availability.resolveRemaining(false);
        List<GboardPatchesSettingsContract.NavigationRow> rows = findBackendRows(feature.buildScreen(host).getRows());
        int refreshesBeforeSelection = host.refreshes; rows.get(3).getAction().run(); Assert.assertEquals(GboardOcrEngine.KOREAN, requester.engine);
        Assert.assertEquals(GboardOcrEngine.LATIN, GboardOcrSettings.readEngine(preferences));
        Assert.assertEquals(refreshesBeforeSelection + 1, host.refreshes);
        GboardPatchesSettingsContract.NavigationRow downloadingRow = findBackendRows(feature.buildScreen(host).getRows()).get(3);
        Assert.assertEquals("Downloading…", downloadingRow.getSummary()); Assert.assertFalse(downloadingRow.isEnabled()); requester.succeed();
        Assert.assertEquals(GboardOcrEngine.KOREAN, GboardOcrSettings.readEngine(preferences));
        Assert.assertEquals(refreshesBeforeSelection + 2, host.refreshes);
        GboardPatchesSettingsContract.NavigationRow installedRow = findBackendRows(feature.buildScreen(host).getRows()).get(3);
        Assert.assertEquals("Installed", installedRow.getSummary()); Assert.assertEquals("Current", installedRow.getTrailingText());
    }
    @Test public void failedBackendDownloadKeepsPreviousChoice() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        CapturingModuleInstallRequester requester = new CapturingModuleInstallRequester();
        FakeModuleAvailabilityChecker availability = new FakeModuleAvailabilityChecker();
        GboardOcrSettingsFeature feature = new GboardOcrSettingsFeature(null, requester, availability); feature.buildScreen(host);
        availability.resolve(GboardOcrEngine.LATIN, true); availability.resolveRemaining(false);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        List<GboardPatchesSettingsContract.NavigationRow> rows = findBackendRows(screen.getRows()); int refreshesBeforeSelection = host.refreshes;
        rows.get(3).getAction().run(); requester.fail(); Assert.assertEquals(GboardOcrEngine.KOREAN, requester.engine);
        Assert.assertEquals(GboardOcrEngine.LATIN, GboardOcrSettings.readEngine(preferences));
        Assert.assertEquals(refreshesBeforeSelection + 2, host.refreshes);
        GboardPatchesSettingsContract.NavigationRow failedRow = findBackendRows(feature.buildScreen(host).getRows()).get(3);
        Assert.assertEquals("Download failed. Tap to retry.", failedRow.getSummary()); Assert.assertTrue(failedRow.isEnabled());
    }
    @Test public void invalidStoredEngineIsSanitizedToLatin() {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.edit().putString(GboardOcrSettings.PREF_KEY_ENGINE, "invalid").commit();
        GboardOcrSettings.ensureDefaults(preferences); Assert.assertEquals("latin", preferences.getString(GboardOcrSettings.PREF_KEY_ENGINE, null));
    }
    private static List<GboardPatchesSettingsContract.NavigationRow> findBackendRows(List<GboardPatchesSettingsContract.Row> rows) {
        List<GboardPatchesSettingsContract.NavigationRow> result = new java.util.ArrayList<GboardPatchesSettingsContract.NavigationRow>();
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.NavigationRow navigationRow) { result.add(navigationRow); }
        }
        return result;
    }
    private static final class CapturingModuleInstallRequester implements GboardOcrModuleInstallRequester {
        private final FakeModuleAvailabilityChecker availability; private GboardOcrEngine engine; private GboardOcrModuleInstaller.Callback callback;
        private int requestCount;
        CapturingModuleInstallRequester() { this(null); }
        CapturingModuleInstallRequester(FakeModuleAvailabilityChecker availability) { this.availability = availability; }
        @Override public void request(Context context, GboardOcrEngine requestedEngine, GboardOcrModuleInstaller.Callback requestedCallback) {
            engine = requestedEngine; callback = requestedCallback; requestCount++;
        }
        void succeed() {
            if (availability != null) { availability.install(engine); }
            callback.onSuccess();
        }
        void fail() { callback.onFailure(new IllegalStateException("download failed")); }
    }
    private static final class FakeModuleAvailabilityChecker implements GboardOcrModuleAvailabilityChecker {
        private final Map<GboardOcrEngine, GboardOcrModuleInstaller.AvailabilityCallback> callbacks = new java.util.EnumMap<>(GboardOcrEngine.class);
        private final java.util.Set<GboardOcrEngine> installed = java.util.EnumSet.noneOf(GboardOcrEngine.class); private int requestCount;
        @Override public void check(Context context, GboardOcrEngine engine, GboardOcrModuleInstaller.AvailabilityCallback callback) {
            callbacks.put(engine, callback); requestCount++;
        }
        void install(GboardOcrEngine engine) { installed.add(engine); }
        void resolve(GboardOcrEngine engine, boolean isInstalled) {
            if (isInstalled) { installed.add(engine); } else { installed.remove(engine); }
            GboardOcrModuleInstaller.AvailabilityCallback callback = callbacks.remove(engine);
            if (callback != null) { callback.onResult(isInstalled); }
        }
        void resolveRemaining(boolean isInstalled) {
            for (GboardOcrEngine engine : GboardOcrEngine.values()) { resolve(engine, isInstalled); }
        }
    }
}
