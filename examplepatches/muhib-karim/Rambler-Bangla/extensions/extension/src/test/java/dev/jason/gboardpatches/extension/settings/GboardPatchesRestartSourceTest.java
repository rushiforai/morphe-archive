package dev.jason.gboardpatches.extension.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardPatchesRestartSourceTest {
    @Test public void toolbarUsesSingleArrowThemeColorTooltipAndReverseRotation() throws Exception {
        String activity = read("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        assertContainsAll(activity, "buildRestartButton()", "paint.setColor(restartPendingCount > 0 ? palette.restartPending : palette.accent)");
        assertContainsAll(activity, "new LinearLayout.LayoutParams(dp(48), dp(48))", "setTooltipText(restartLabel)", "ObjectAnimator.ofFloat(");
        assertContainsAll(activity, "ValueAnimator.INFINITE", "-360f"); assertFalse(activity.contains("showRestartDialog"));
    }
    @Test public void requestRestartsDirectlyIntoCurrentPatchesPage() throws Exception {
        String activity = read("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String normalizedActivity = activity.replace("\r\n", "\n");
        String navigation = read("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesNavigationPath.java");
        assertContainsAll(activity, "Intent.makeRestartActivityTask", "System.exit(0)");
        assertContainsAll(activity, "new ComponentName(context, GboardPatchesSettingsActivity.class)", "restartIntent.putStringArrayListExtra(");
        assertContainsAll(activity, "GboardPatchesNavigationPath.capture(", "state.getBackStack(), state.getCurrent()");
        assertContainsAll(activity, "restoreNavigationPathFromIntent");
        assertTrue(normalizedActivity.contains("private void requestGboardRestart() {\n        try {"));
        assertContainsAll(activity, "private void handleRestartFailure(", "A restart failure must never escape into the host app.");
        assertContainsNone(activity, "AlarmManager", "PendingIntent", "getLaunchIntentForPackage(getPackageName())");
        assertContainsAll(navigation, "feature.getClass().getName()", "getNavigationChildren()");
    }
    @Test public void restartGuardsStockCrashRecoveryCleanupAndRestoresAfterStartup() throws Exception {
        String activity = read("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String guard = read("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardRestartCrashRecoveryGuard.java");
        int superOnCreate = activity.indexOf("super.onCreate(savedInstanceState);");
        int deferredRestore = activity.indexOf("scheduleRestartCrashRecoveryGuardRestore()");
        int prepare = activity.indexOf("GboardRestartCrashRecoveryGuard.prepare(restartContext)");
        int schedule = activity.indexOf("screenRefreshHandler.postDelayed(", prepare); assertTrue(superOnCreate >= 0);
        assertTrue(deferredRestore > superOnCreate); assertTrue(prepare >= 0); assertTrue(schedule > prepare);
        assertContainsAll(activity, "RESTART_CRASH_RECOVERY_RESTORE_DELAY_MS = 2000L", "() -> restoreRestartCrashRecoveryGuard(restoreContext)");
        assertContainsAll(activity, "RESTART_CRASH_RECOVERY_RESTORE_DELAY_MS);");
        assertContainsAll(guard, "createDeviceProtectedStorageContext()", "PreferenceManager.getDefaultSharedPreferences(stockContext)");
    }
    @Test public void restartCopyIsLocalized() throws Exception {
        String settingsText = GboardSettingsTextFiles.englishAndTraditionalChinese();
        assertContainsAll(settingsText, ">Restart Rambler Bangla</string>", ">重新啟動 Rambler Bangla</string>", "gboard_patches_restart_failed");
    }
    private static String read(String path) throws Exception { return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8); }
}
