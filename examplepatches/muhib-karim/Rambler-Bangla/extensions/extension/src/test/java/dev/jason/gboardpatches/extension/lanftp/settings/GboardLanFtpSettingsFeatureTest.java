package dev.jason.gboardpatches.extension.lanftp.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import dev.jason.gboardpatches.extension.settings.GboardSettingsTextFiles;
import org.junit.*;
import java.util.List;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpRuntimeStatus;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpServerState;
import dev.jason.gboardpatches.extension.lanftp.config.LanFtpPreferences;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpSessionInfo;
import static org.junit.Assert.*;
public final class GboardLanFtpSettingsFeatureTest {
    private static LanFtpServerState state(LanFtpPreferences.Snapshot settings, LanFtpRuntimeStatus runtime) {
        return new LanFtpServerState(settings.toConfigSnapshot(), runtime.active, runtime.status, runtime.endpoint, runtime.clients, runtime.transferCount, runtime.resumeSupported, runtime.passwordRevision, true, true);
    }
    @Test public void screenContainsOnlyUserFacingSettingsAndLiveRuntimeDetails() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, "content://storage/tree/primary%3ADownload", true, "gboard", "abcdef", 50000, 50009, 4, 20 * 60_000L);
        LanFtpRuntimeStatus runtime = new LanFtpRuntimeStatus(true, "Running", "ftp://192.168.1.20:2121", List.of(new LanFtpSessionInfo("00000000-0000-0000-0000-000000000001", "192.168.1.8", 10L, 20L, "RETR", "/folder/video.mp4", "download", 25L * 1024L * 1024L, 100L * 1024L * 1024L, Math.round(12.5d * 1024L * 1024L))), 0, true);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, runtime), GboardLanFtpSettingsFeature.Callbacks.noop());
        assertEquals(List.of("Enabled", "Keep connection when screen is off", "Control port", "Passive port range", "Root folder", "Read-only access", "Runtime status", "Endpoint", "Copy connection details", "Connected clients", "Disconnect client 192.168.1.8", "Allow anonymous login", "Username", "Password", "Regenerate password"), screen.getRows().stream().map(row -> row.getTitle().toString()).toList());
        assertEquals("Server", screen.getSections().get(0).getTitle()); assertEquals("Status", screen.getSections().get(1).getTitle());
        assertEquals(0L, screen.getRefreshPolicy().getIntervalMs()); assertFalse(screen.getRefreshPolicy().isLiveStatusOnly());
        assertEquals("abcdef", row(screen, "Password", GboardPatchesSettingsContract.SelectorRow.class).getCurrentValue());
        assertTrue(screen.getStatusBlocks().isEmpty()); assertEquals("FTP Server", screen.getToolbarTitle());
        assertTrue(screen.getRows().stream().anyMatch(row -> row.getTitle().toString().contains("Passive")));
        assertTrue(row(screen, "Passive port range", GboardPatchesSettingsContract.SelectorRow.class).getSummary().contains("larger range does not increase transfer speed"));
        assertFalse(screen.getRows().stream().anyMatch(row -> row.getTitle().toString().contains("sessions")));
        assertFalse(screen.getRows().stream().anyMatch(row -> row.getTitle().toString().contains("timeout")));
        String clientSummary = row(screen, "Disconnect client 192.168.1.8", GboardPatchesSettingsContract.CommandRow.class).getSummary();
        assertContainsAll(clientSummary, "Login time: " + LanFtpSettingsDisplayFormatter.formatTimestamp(10L));
        assertContainsAll(clientSummary, LanFtpSettingsDisplayFormatter.formatTimestamp(10L) + "\nLast activity: " + LanFtpSettingsDisplayFormatter.formatTimestamp(20L));
        assertContainsAll(clientSummary, "Downloading from phone", "video.mp4"); assertContainsNone(clientSummary, "/folder/", "RETR");
        assertContainsAll(clientSummary, "25MB / 100MB (25%)", "12.5MB/s");
    }
    @Test public void traditionalChineseCopyOmitsRemovedRows() throws Exception {
        String traditionalChinese = GboardSettingsTextFiles.englishAndTraditionalChinese(); assertTrue(traditionalChinese.contains(">FTP 伺服器</string>"));
        assertContainsNone(traditionalChinese, "下載續傳", "保留的未完成上傳", "純 FTP 未加密", "登入與傳輸速度");
    }
    @Test public void disabledServerKeepsSetupControlsInteractiveWhileDimmingRuntimeRows() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(false, 2121, "content://storage/tree/primary%3ADownload", false, "gboard", "abcdef", true, 50000, 50009, 4, 20 * 60_000L);
        LanFtpRuntimeStatus runtime = new LanFtpRuntimeStatus(false, "Stopped", "", List.of(), 0, true);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, runtime), GboardLanFtpSettingsFeature.Callbacks.noop());
        assertTrue(row(screen, "Enabled", GboardPatchesSettingsContract.ToggleRow.class).isEnabled());
        assertTrue(row(screen, "Root folder", GboardPatchesSettingsContract.SelectorRow.class).isEnabled());
        assertTrue(row(screen, "Read-only access", GboardPatchesSettingsContract.ToggleRow.class).isEnabled());
        assertTrue(row(screen, "Allow anonymous login", GboardPatchesSettingsContract.ToggleRow.class).isEnabled());
        assertTrue(row(screen, "Password", GboardPatchesSettingsContract.SelectorRow.class).isEnabled());
        assertFalse(row(screen, "Runtime status", GboardPatchesSettingsContract.DetailRow.class).isEnabled());
        assertFalse(row(screen, "Copy connection details", GboardPatchesSettingsContract.CommandRow.class).isEnabled());
        assertEquals(0L, screen.getRefreshPolicy().getIntervalMs()); assertFalse(screen.getRefreshPolicy().isLiveStatusOnly());
    }
    @Test public void transientRuntimeUsesEventsInsteadOfARefreshTimer() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(false, 2121, LanFtpPreferences.SHARED_STORAGE_ROOT_URI, false, "gboard", "abcdef", true, 50000, 50009, 4, 20 * 60_000L);
        LanFtpRuntimeStatus runtime = new LanFtpRuntimeStatus(true, "Stopping", "ftp://192.168.1.20:2121", List.of(), 0);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, runtime), GboardLanFtpSettingsFeature.Callbacks.noop());
        assertEquals(0L, screen.getRefreshPolicy().getIntervalMs()); assertFalse(screen.getRefreshPolicy().isLiveStatusOnly());
    }
    @Test public void activeUploadShowsCurrentSpeedAndExplainsUnknownPercentage() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, "content://storage/tree/primary%3ADownload", false, "gboard", "abcdef", true, 50000, 50009, 4, 20 * 60_000L);
        LanFtpRuntimeStatus runtime = new LanFtpRuntimeStatus(true, "Running", "ftp://192.168.1.20:2121", List.of(new LanFtpSessionInfo("id", "192.168.1.8", 10L, 20L, "STOR", "/video.mp4", "upload", 28L * 1024L * 1024L, -1L, Math.round(9.75d * 1024L * 1024L))), 1);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, runtime), GboardLanFtpSettingsFeature.Callbacks.noop());
        String clientSummary = row(screen, "Disconnect client 192.168.1.8", GboardPatchesSettingsContract.CommandRow.class).getSummary();
        assertContainsAll(clientSummary, "28MB • 9.75MB/s • Total size unknown", "Uploading to phone"); assertContainsNone(clientSummary, "STOR", "%");
    }
    @Test public void rootFolderRowRequestsDocumentTreeAndForwardsSelection() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        CapturingCallbacks callbacks = new CapturingCallbacks();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, "content://old/tree", true, "gboard", "abcdef", 50000, 50009, 4, 1_200_000L);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, LanFtpRuntimeStatus.unavailable()), callbacks);
        row(screen, "Root folder", GboardPatchesSettingsContract.SelectorRow.class).getAction().run(); host.choiceConsumer.accept("choose-folder");
        assertEquals("content://old/tree", host.initialTreeUri);
        host.treeConsumer.accept("content://new/tree");
        assertEquals("content://new/tree", callbacks.rootTreeUri);
        assertEquals(1, host.refreshes);
    }
    @Test public void invalidPassiveRangeReportsActionableMessageWithoutEscapingCallback() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, "content://old/tree", true, "gboard", "abcdef", 50000, 50009, 4, 1_200_000L);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, LanFtpRuntimeStatus.unavailable()), GboardLanFtpSettingsFeature.Callbacks.noop());
        row(screen, "Passive port range", GboardPatchesSettingsContract.SelectorRow.class).getAction().run(); host.textConsumer.accept("not-a-range");
        assertEquals("Invalid passive port range", host.lastMessage); assertEquals(1, host.refreshes); host.textConsumer.accept("50000-50040");
        assertTrue(host.lastMessage.contains("32 ports")); assertEquals(2, host.refreshes);
    }
    @Test public void sharedStorageRootShowsPermissionEntryAndAnonymousToggle() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        CapturingCallbacks callbacks = new CapturingCallbacks();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, LanFtpPreferences.SHARED_STORAGE_ROOT_URI, false, "gboard", "abcdef", true, 50000, 50009, 4, 1_200_000L);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, LanFtpRuntimeStatus.unavailable()), callbacks);
        assertEquals("/sdcard", row(screen, "Root folder", GboardPatchesSettingsContract.SelectorRow.class).getCurrentValue());
        row(screen, "All files access", GboardPatchesSettingsContract.CommandRow.class).getAction().run(); assertTrue(host.openedAllFilesAccess);
        row(screen, "Allow anonymous login", GboardPatchesSettingsContract.ToggleRow.class).getToggleAction().accept(false);
        assertFalse(callbacks.allowAnonymous);
    }
    @Test public void screenOffProtectionOpensSystemBatteryPolicyAndHasTraditionalChineseCopy() throws Exception {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, "content://old/tree", false, "gboard", "abcdef", true, 50000, 50009, 4, 1_200_000L);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, LanFtpRuntimeStatus.unavailable()), GboardLanFtpSettingsFeature.Callbacks.noop());
        GboardPatchesSettingsContract.CommandRow screenOffRow = row(screen, "Keep connection when screen is off", GboardPatchesSettingsContract.CommandRow.class);
        assertTrue(screenOffRow.getSummary().contains("No restrictions")); screenOffRow.getAction().run();
        assertTrue(host.openedBatteryOptimizationSettings); String traditionalChinese = GboardSettingsTextFiles.englishAndTraditionalChinese();
        assertContainsAll(traditionalChinese, "關螢幕時保持連線", "無限制", "上傳至手機", "從手機下載", "閒置");
    }
    @Test public void passwordRowAcceptsOnlySixLowercaseLetters() {
        GboardLanFtpSettingsFeature feature = GboardLanFtpSettingsFeature.forTests(); TestHost host = new TestHost();
        CapturingCallbacks callbacks = new CapturingCallbacks();
        LanFtpPreferences.Snapshot settings = new LanFtpPreferences.Snapshot(true, 2121, "content://old/tree", false, "gboard", "abcdef", true, 50000, 50009, 4, 1_200_000L);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(host, settings.toConfigSnapshot(), state(settings, LanFtpRuntimeStatus.unavailable()), callbacks);
        row(screen, "Password", GboardPatchesSettingsContract.SelectorRow.class).getAction().run(); host.textConsumer.accept("custom");
        assertEquals("custom", callbacks.password); assertEquals(1, host.refreshes); callbacks.acceptPassword = false; host.textConsumer.accept("ABC123");
        assertEquals("Password must contain exactly six lowercase letters.", host.lastMessage); assertEquals(2, host.refreshes);
    }
    private static <T extends GboardPatchesSettingsContract.Row> T row(GboardPatchesSettingsContract.Screen screen, String title, Class<T> rowType) {
        return screen.getRows().stream().filter(item -> title.contentEquals(item.getTitle())).filter(rowType::isInstance).map(rowType::cast).findFirst().orElseThrow(() -> new AssertionError("Missing " + rowType.getSimpleName() + " titled " + title));
    }
    private static final class CapturingCallbacks implements GboardLanFtpSettingsFeature.Callbacks {
        private String rootTreeUri; private String kickedSessionId; private boolean allowAnonymous = true; private boolean acceptPassword = true;
        private String password;
        @Override public boolean setEnabled(boolean value) { return true; }
        @Override public boolean setControlPort(int value) { return true; }
        @Override public boolean setPassivePortRange(int start, int end) { return true; }
        @Override public boolean setRootTreeUri(String value) { rootTreeUri = value; return true; }
        @Override public boolean setReadOnly(boolean value) { return true; }
        @Override public boolean setAllowAnonymous(boolean value) { allowAnonymous = value; return true; }
        @Override public boolean setPassword(String value) {
            if (!acceptPassword) { return false; }
            password = value; return true;
        }
        @Override public String regeneratePassword() { return "replacement"; }
        @Override public boolean kickSession(String sessionId) { kickedSessionId = sessionId; return true; }
    }
}
