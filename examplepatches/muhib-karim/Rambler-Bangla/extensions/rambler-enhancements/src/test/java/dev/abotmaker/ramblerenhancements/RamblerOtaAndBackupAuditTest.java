package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.UserManager;
import android.widget.Button;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.shadows.ShadowUserManager;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOtaAndBackupAuditTest {

    @After
    public void tearDown() {
        Application app = RuntimeEnvironment.getApplication();
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) {
            ShadowUserManager shadowUm = Shadows.shadowOf(um);
            shadowUm.setUserUnlocked(true);
        }
        RamblerEnhancementsActivity.resetOtaStateForTesting();
        RamblerAutoUpdater.setDownloadInProgressForTesting(false);
        RamblerAutoUpdater.setInstallInProgressForTesting(false);
        RamblerAtMentionStore.clearAll(app);
        RamblerAtMentionStore.resetCacheForTesting();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (prefs != null) {
            prefs.edit().clear().commit();
        }
        ShadowToast.reset();
    }

    @Test
    public void otaProgressDialogSurvivesRotationDismissesCleanlyAndDisablesCancelWhenStaging() {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(
                RuntimeEnvironment.getApplication(), false);
        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        RamblerEnhancementsActivity.seedActiveUpdateForTesting(
                "v37.4.0",
                "Downloading v37.4.0... 42% (37.0 / 88.0 MB)",
                false,
                cancelFlag);

        ActivityController<RamblerEnhancementsActivity> firstController =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        ShadowLooper.idleMainLooper();
        AlertDialog downloadingDialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("Active OTA download must attach progress dialog on resume", downloadingDialog);
        assertTrue(downloadingDialog.isShowing());
        Button cancelDuringDownload = downloadingDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        assertNotNull(cancelDuringDownload);
        assertTrue("Cancel button must be enabled during download",
                cancelDuringDownload.isEnabled());

        // Destroy original Activity as during screen rotation -> dialog must dismiss (no WindowLeaked)
        // while static OTA state remains alive.
        firstController.pause().stop().destroy();
        assertFalse("Dialog must be dismissed in onDestroy to avoid WindowLeaked",
                downloadingDialog.isShowing());
        assertTrue("OTA state must survive Activity destruction during rotation",
                RamblerEnhancementsActivity.isUpdateActiveForTesting());

        // Advance static state into PackageInstaller staging while no Activity is live,
        // then resume the rotated Activity -> dialog must reattach with Cancel disabled.
        RamblerEnhancementsActivity.seedActiveUpdateForTesting(
                "v37.4.0",
                "SHA-256 verified!\nPreparing Android installer... 65%",
                true,
                cancelFlag);
        ActivityController<RamblerEnhancementsActivity> rotatedController =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        try {
            ShadowLooper.idleMainLooper();
            AlertDialog stagingDialog = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("Rotated Activity must reattach live progress dialog", stagingDialog);
            assertTrue(stagingDialog.isShowing());
            Button cancelDuringStaging = stagingDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            assertNotNull(cancelDuringStaging);
            assertFalse("Cancel button must be disabled once PackageInstaller staging begins",
                    cancelDuringStaging.isEnabled());
        } finally {
            rotatedController.pause().stop().destroy();
        }
    }

    @Test
    public void otaBeginInstallStagingStillRunsPackageInstallerAfterOriginalActivityDestroyed()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        File fakeApk = File.createTempFile("rambler-ota-test-", ".apk", app.getCacheDir());
        fakeApk.deleteOnExit();
        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        int gen = RamblerEnhancementsActivity.seedActiveUpdateForTesting(
                "v37.3.0",
                "Downloading v37.3.0... 99%",
                false,
                cancelFlag);

        // Create and destroy original Activity before onReadyToInstall / beginInstallStaging fires.
        ActivityController<RamblerEnhancementsActivity> firstController =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        firstController.pause().stop().destroy();

        // Trigger install staging with NO live Activity (simulating download finishing mid-rotation).
        // Passing a deliberately invalid SHA-256 triggers RamblerAutoUpdater.launchPackageInstallerAsync's
        // synchronous fail-closed onStageError callback, deterministically proving launchPackageInstallerAsync
        // was invoked instead of being dropped when the Activity was destroyed.
        RamblerEnhancementsActivity.beginInstallStaging(
                app, "RamblerBangla-v37.3.0.apk", fakeApk, "invalid-sha", cancelFlag, gen);

        String fallback = RamblerEnhancementsActivity.pendingFallbackMessageForTesting();
        assertNotNull("launchPackageInstallerAsync must run even after original Activity destroyed",
                fallback);
        assertTrue("Unexpected fallback message: " + fallback,
                fallback.contains("Could not prepare Android installer"));

        // Recreated Activity picks up the pending fallback dialog on resume.
        ActivityController<RamblerEnhancementsActivity> rotatedController =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        try {
            ShadowLooper.idleMainLooper();
            assertNull("Pending fallback message must be consumed on resume",
                    RamblerEnhancementsActivity.pendingFallbackMessageForTesting());
            AlertDialog fallbackDialog = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull("Recreated Activity must display pending install fallback dialog",
                    fallbackDialog);
            assertTrue(fallbackDialog.isShowing());
        } finally {
            rotatedController.pause().stop().destroy();
            //noinspection ResultOfMethodCallIgnored
            fakeApk.delete();
        }
    }

    @Test
    public void pendingInstallConfirmIntentIsConsumedAtomicallyAcrossRapidResumeCycles() {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(
                RuntimeEnvironment.getApplication(), false);
        Intent confirmIntent = new Intent("dev.abotmaker.ramblerenhancements.TEST_CONFIRM");
        RamblerEnhancementsActivity.setPendingInstallConfirmIntentForTesting(confirmIntent);

        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class)
                        .create()
                        .start()
                        .resume();
        try {
            // Pending intent must already be cleared before the posted Runnable runs.
            assertNull(
                    "pendingInstallConfirmIntent must be cleared atomically before posting",
                    RamblerEnhancementsActivity.consumePendingInstallConfirmIntent());

            // Simulate rapid pause + resume before mainHandler executes the posted launch.
            controller.pause().resume();
            ShadowLooper.idleMainLooper();

            RamblerEnhancementsActivity activity = controller.get();
            Intent firstLaunched = Shadows.shadowOf(activity).getNextStartedActivity();
            assertNotNull("Expected installer confirmation intent to launch once", firstLaunched);
            assertEquals("dev.abotmaker.ramblerenhancements.TEST_CONFIRM",
                    firstLaunched.getAction());
            assertNull(
                    "Rapid pause/resume must never launch duplicate installer confirmation sheets",
                    Shadows.shadowOf(activity).getNextStartedActivity());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test
    public void deadBackupSectionIsRemovedFromRamblerEnhancementsActivity() {
        assertNull(RamblerEnhancementsActivity.normalizeSection("backup"));
        assertEquals(
                "Rambler Enhancements",
                RamblerEnhancementsActivity.titleForSection("backup"));

        for (Field field : RamblerEnhancementsActivity.class.getDeclaredFields()) {
            assertFalse("Dead constant must be removed: " + field.getName(),
                    "SECTION_BACKUP".equals(field.getName())
                            || "REQ_EXPORT_BACKUP".equals(field.getName())
                            || "REQ_IMPORT_BACKUP".equals(field.getName())
                            || "EXPORT_KIND_BACKUP".equals(field.getName()));
        }
        for (Method method : RamblerEnhancementsActivity.class.getDeclaredMethods()) {
            assertFalse("Dead buildBackupSection must be removed",
                    "buildBackupSection".equals(method.getName()));
        }
    }

    @Test
    public void setLauncherIconHiddenOnlyPersistsPreferenceAfterPackageManagerSucceeds() {
        Application app = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        assertNotNull(prefs);
        prefs.edit().clear().commit();

        assertFalse(RamblerEnhancementsSettings.setLauncherIconHidden(null, true));

        Context nullPmCtx = new ContextWrapper(app) {
            @Override
            public PackageManager getPackageManager() {
                return null;
            }
        };
        assertFalse(RamblerEnhancementsSettings.setLauncherIconHidden(nullPmCtx, true));
        assertFalse("Preference must not persist when PackageManager is null",
                prefs.contains(RamblerEnhancementsSettings.PREF_KEY_HIDE_LAUNCHER_ICON));

        Context throwingPmCtx = new ContextWrapper(app) {
            @Override
            public PackageManager getPackageManager() {
                throw new SecurityException("simulated PackageManager failure");
            }
        };
        assertFalse(RamblerEnhancementsSettings.setLauncherIconHidden(throwingPmCtx, true));
        assertFalse("Preference must not persist when setComponentEnabledSetting fails",
                prefs.contains(RamblerEnhancementsSettings.PREF_KEY_HIDE_LAUNCHER_ICON));
        assertFalse(RamblerEnhancementsSettings.readHideLauncherIcon(app));

        assertTrue(RamblerEnhancementsSettings.setLauncherIconHidden(app, true));
        assertTrue(prefs.getBoolean(RamblerEnhancementsSettings.PREF_KEY_HIDE_LAUNCHER_ICON, false));
        assertTrue(RamblerEnhancementsSettings.readHideLauncherIcon(app));
    }

    @Test
    public void backupManagerPreservesAtMentionEntryKindAcrossRoundTripAndHandlesUnknownKind()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        // Dotted @handle.com as explicit AT_MENTION and @internal.corp as explicit EMAIL_DOMAIN
        // both differ from TLD inference, proving Entry.kind is genuinely serialized and restored.
        List<RamblerAtMentionStore.Entry> seed = Arrays.asList(
                new RamblerAtMentionStore.Entry(
                        "@handle.com",
                        4,
                        1_700_000_000_000L,
                        true,
                        null,
                        RamblerAtMentionStore.EntryKind.AT_MENTION),
                new RamblerAtMentionStore.Entry(
                        "@internal.corp",
                        2,
                        1_700_000_001_000L,
                        false,
                        null,
                        RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN),
                new RamblerAtMentionStore.Entry(
                        "/sig",
                        5,
                        1_700_000_002_000L,
                        true,
                        "Best regards",
                        RamblerAtMentionStore.EntryKind.SLASH_COMMAND));
        assertTrue(RamblerAtMentionStore.replaceEntries(app, seed));

        String exported = RamblerBackupManager.exportJson(app);
        JSONObject root = new JSONObject(exported);
        JSONArray exportedEntries = root.getJSONObject("atMentions").getJSONArray("entries");
        Map<String, String> exportedKinds = new HashMap<String, String>();
        for (int i = 0; i < exportedEntries.length(); i++) {
            JSONObject item = exportedEntries.getJSONObject(i);
            exportedKinds.put(item.getString("token"), item.optString("kind", ""));
        }
        assertEquals("AT_MENTION", exportedKinds.get("@handle.com"));
        assertEquals("EMAIL_DOMAIN", exportedKinds.get("@internal.corp"));
        assertEquals("SLASH_COMMAND", exportedKinds.get("/sig"));

        // Clear store and re-import.
        assertTrue(RamblerAtMentionStore.replaceEntries(
                app, Collections.<RamblerAtMentionStore.Entry>emptyList()));
        RamblerAtMentionStore.resetCacheForTesting();
        assertTrue(RamblerAtMentionStore.readEntries(app).isEmpty());

        RamblerBackupManager.ImportResult imported = RamblerBackupManager.importJson(app, exported);
        assertTrue(imported.success);

        RamblerAtMentionStore.resetCacheForTesting();
        Map<String, RamblerAtMentionStore.Entry> byToken =
                new HashMap<String, RamblerAtMentionStore.Entry>();
        for (RamblerAtMentionStore.Entry entry : RamblerAtMentionStore.readEntries(app)) {
            byToken.put(entry.token, entry);
        }
        RamblerAtMentionStore.Entry handle = byToken.get("@handle.com");
        assertNotNull(handle);
        assertEquals(RamblerAtMentionStore.EntryKind.AT_MENTION, handle.kind);
        assertFalse("Explicit AT_MENTION must not be misclassified as email domain",
                handle.isEmailDomain());

        RamblerAtMentionStore.Entry corpDomain = byToken.get("@internal.corp");
        assertNotNull(corpDomain);
        assertEquals(RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN, corpDomain.kind);
        assertTrue("Explicit EMAIL_DOMAIN must stay email domain after restore",
                corpDomain.isEmailDomain());

        RamblerAtMentionStore.Entry sig = byToken.get("/sig");
        assertNotNull(sig);
        assertEquals(RamblerAtMentionStore.EntryKind.SLASH_COMMAND, sig.kind);
        assertEquals("Best regards", sig.expansion);

        // Unknown / future kind value must safely fall back to inferred kind without failing import.
        JSONObject unknownKindBackup = new JSONObject();
        unknownKindBackup.put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION);
        unknownKindBackup.put("app", "rambler-enhancements");
        JSONObject mentions = new JSONObject();
        JSONArray arr = new JSONArray();
        arr.put(new JSONObject()
                .put("token", "@gmail.com")
                .put("count", 1)
                .put("lastUsedMs", 10L)
                .put("pinned", false)
                .put("kind", "FUTURE_UNKNOWN_KIND"));
        mentions.put("entries", arr);
        unknownKindBackup.put("atMentions", mentions);

        RamblerBackupManager.ImportResult fallbackImport =
                RamblerBackupManager.importJson(app, unknownKindBackup.toString());
        assertTrue(fallbackImport.success);
        RamblerAtMentionStore.resetCacheForTesting();
        List<RamblerAtMentionStore.Entry> restored = RamblerAtMentionStore.readEntries(app);
        assertEquals(1, restored.size());
        assertEquals(RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN, restored.get(0).kind);
    }
}
