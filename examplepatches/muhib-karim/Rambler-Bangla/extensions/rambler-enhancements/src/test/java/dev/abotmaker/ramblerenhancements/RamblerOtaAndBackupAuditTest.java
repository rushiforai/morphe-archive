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
        RamblerMuseStatsBridge.setBackendForTesting(null);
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

    @Test
    public void updaterRanksStableOverPrereleaseBlocksPercentEncodedDotsValidatesHtmlUrlAndCleansPartFiles()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();

        // Stable ranks above prerelease on equal numeric core; prereleases compare properly.
        assertTrue(RamblerAutoUpdater.compareVersions("v40.17.0", "40.17.0-beta.1") > 0);
        assertTrue(RamblerAutoUpdater.isNewerVersion("v40.17.0", "40.17.0-beta.1"));
        assertTrue(RamblerAutoUpdater.compareVersions("v40.17.0-rc.1", "40.17.0") < 0);
        assertFalse(RamblerAutoUpdater.isNewerVersion("v40.17.0-rc.1", "40.17.0"));
        assertTrue(RamblerAutoUpdater.compareVersions("v40.17.0-beta.2", "40.17.0-beta.1") > 0);
        assertEquals(0, RamblerAutoUpdater.compareVersions("v40.17.0", "40.17.0"));

        // Case-insensitive %2e rejection in download allowlist.
        assertFalse(RamblerAutoUpdater.isAllowedDownloadUrl(
                RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.17.0/%2e%2e/evil.apk"));
        assertFalse(RamblerAutoUpdater.isAllowedDownloadUrl(
                RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.17.0/%2E%2E/evil.apk"));
        assertTrue(RamblerAutoUpdater.isAllowedDownloadUrl(
                RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.17.0/RamblerBangla-v40.17.0.apk"));

        // ReleaseInfo.htmlUrl strictly validated against repo URL prefix, else falls back.
        RamblerAutoUpdater.ReleaseInfo untrustedHtml = new RamblerAutoUpdater.ReleaseInfo(
                "v40.18.0",
                "40.18.0",
                "https://evil.example.com/phish",
                "RamblerBangla-v40.18.0.apk",
                RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.18.0/RamblerBangla-v40.18.0.apk",
                1024L,
                "",
                "Notes");
        assertEquals(RamblerAutoUpdater.RELEASES_PAGE_URL, untrustedHtml.htmlUrl);

        String validReleaseUrl =
                "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.17.0";
        RamblerAutoUpdater.ReleaseInfo trustedHtml = new RamblerAutoUpdater.ReleaseInfo(
                "v40.17.0", "40.17.0", validReleaseUrl, "", "", 0L, "", "");
        assertEquals(validReleaseUrl, trustedHtml.htmlUrl);

        // Orphaned .apk.part files are cleaned when no download is in progress, preserved when active.
        File cacheDir = app.getCacheDir();
        assertNotNull(cacheDir);
        File orphanPart = new File(cacheDir, "rambler-bangla-update-orphan123.apk.part");
        assertTrue(orphanPart.createNewFile());
        RamblerAutoUpdater.setDownloadInProgressForTesting(true);
        try {
            RamblerAutoUpdater.cleanupStaleCachedApk(app);
            assertTrue("Active download must preserve .apk.part files", orphanPart.exists());
        } finally {
            RamblerAutoUpdater.setDownloadInProgressForTesting(false);
        }
        RamblerAutoUpdater.cleanupStaleCachedApk(app);
        assertFalse("Orphaned .apk.part must be deleted when idle", orphanPart.exists());

        // Null cacheDir fails cleanly with onError and releases single-flight lock.
        Context nullCacheCtx = new ContextWrapper(app) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public File getCacheDir() {
                return null;
            }
        };
        final java.util.concurrent.CountDownLatch errLatch =
                new java.util.concurrent.CountDownLatch(1);
        final String[] errHolder = new String[1];
        RamblerAutoUpdater.downloadAndVerifyAsync(
                nullCacheCtx,
                untrustedHtml,
                new AtomicBoolean(false),
                new RamblerAutoUpdater.DownloadCallback() {
                    @Override
                    public void onProgress(int percent, long downloadedBytes, long totalBytes) {
                    }

                    @Override
                    public void onReadyToInstall(File verifiedApk, String sha256Hex) {
                    }

                    @Override
                    public void onError(String message) {
                        errHolder[0] = message;
                        errLatch.countDown();
                    }
                });
        long deadline = System.currentTimeMillis() + 3000L;
        while (errLatch.getCount() > 0 && System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            Thread.sleep(20L);
        }
        assertNotNull("Expected clean error callback when cacheDir is null", errHolder[0]);
        assertTrue(errHolder[0].toLowerCase(java.util.Locale.US).contains("cache"));
        assertFalse("Single-flight lock must release after null cacheDir failure",
                RamblerAutoUpdater.isDownloadInProgress());
    }

    @Test
    public void backupManagerValidatesAppHandlesJsonNullSlicesArraysAndRollsBackMidImportFailure()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();

        // Wrong or null app identifier is rejected; empty sectionless backup is rejected.
        assertFalse(RamblerBackupManager.importJson(
                app, "{\"schemaVersion\":1,\"app\":\"wrong-app\",\"behavior\":{\"appendOnly\":true}}")
                .success);
        assertFalse(RamblerBackupManager.importJson(
                app, "{\"schemaVersion\":1,\"app\":null,\"behavior\":{\"appendOnly\":true}}")
                .success);
        assertFalse(RamblerBackupManager.importJson(
                app, "{\"schemaVersion\":1,\"app\":\"rambler-enhancements\"}")
                .success);

        // Explicit JSON null string fields must never become literal "null".
        RamblerWaveformSettings.writeListeningStyle(
                app, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);
        RamblerEnhancementsSettings.writeVoiceSendTriggers(app, "send it");
        JSONObject nullFieldsPayload = new JSONObject()
                .put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION)
                .put("app", "rambler-enhancements")
                .put("waveform", new JSONObject()
                        .put("listeningStyle", JSONObject.NULL)
                        .put("glowLook", JSONObject.NULL)
                        .put("listeningColor", JSONObject.NULL))
                .put("behavior", new JSONObject()
                        .put("perAppAutocorrectMode", JSONObject.NULL)
                        .put("floatingToolbarOrientation", JSONObject.NULL))
                .put("voiceActions", new JSONObject()
                        .put("voiceSendTriggers", JSONObject.NULL));
        RamblerBackupManager.ImportResult nullRes =
                RamblerBackupManager.importJson(app, nullFieldsPayload.toString());
        assertTrue(nullRes.message, nullRes.success);
        assertEquals(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                RamblerWaveformSettings.snapshot(app).getListeningStyle());
        assertFalse("glowLook must not become literal 'null'",
                "null".equals(RamblerWaveformSettings.snapshot(app).getGlowLook()));
        assertEquals("send it", RamblerEnhancementsSettings.readVoiceSendTriggers(app));

        // sliceJsonArray caps oversized arrays before parse*Json().
        JSONArray huge = new JSONArray();
        for (int i = 0; i < 15; i++) {
            huge.put(i);
        }
        JSONArray sliced = RamblerBackupManager.sliceJsonArray(huge, 5);
        assertEquals(5, sliced.length());
        assertEquals(4, sliced.getInt(4));

        // Mid-import failure rolls back earlier mutated sections to pre-restore snapshot.
        RamblerEnhancementsSettings.writeAppendOnly(app, false);
        RamblerEnhancementsSettings.writeVoiceSendTriggers(app, "original trigger");
        RamblerWaveformSettings.writeListeningStyle(
                app, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);

        // Force a failure specifically on SharedPreferences.Editor.commit() when writing SwiftKey prefs
        // (section 10), after sections 1-3 (waveform, behavior, voiceActions) already mutated!
        final SharedPreferences realPrefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        assertNotNull(realPrefs);
        Context failOnSwiftKeyCommitCtx = new ContextWrapper(app) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                SharedPreferences base = super.getSharedPreferences(name, mode);
                if (!RamblerEnhancementsSettings.PREF_FILE.equals(name)) {
                    return base;
                }
                return new SharedPreferences() {
                    @Override public Map<String, ?> getAll() { return base.getAll(); }
                    @Override public String getString(String k, String d) { return base.getString(k, d); }
                    @Override public java.util.Set<String> getStringSet(String k, java.util.Set<String> d) { return base.getStringSet(k, d); }
                    @Override public int getInt(String k, int d) { return base.getInt(k, d); }
                    @Override public long getLong(String k, long d) { return base.getLong(k, d); }
                    @Override public float getFloat(String k, float d) { return base.getFloat(k, d); }
                    @Override public boolean getBoolean(String k, boolean d) { return base.getBoolean(k, d); }
                    @Override public boolean contains(String k) { return base.contains(k); }
                    @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { base.registerOnSharedPreferenceChangeListener(l); }
                    @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { base.unregisterOnSharedPreferenceChangeListener(l); }

                    @Override
                    public Editor edit() {
                        final Editor delegate = base.edit();
                        return new Editor() {
                            private boolean touchesSwiftKey;
                            @Override public Editor putString(String k, String v) { delegate.putString(k, v); return this; }
                            @Override public Editor putStringSet(String k, java.util.Set<String> v) { delegate.putStringSet(k, v); return this; }
                            @Override public Editor putInt(String k, int v) { delegate.putInt(k, v); return this; }
                            @Override public Editor putLong(String k, long v) { delegate.putLong(k, v); return this; }
                            @Override public Editor putFloat(String k, float v) { delegate.putFloat(k, v); return this; }
                            @Override public Editor putBoolean(String k, boolean v) {
                                if (RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED.equals(k) && v) {
                                    touchesSwiftKey = true;
                                }
                                delegate.putBoolean(k, v);
                                return this;
                            }
                            @Override public Editor remove(String k) { delegate.remove(k); return this; }
                            @Override public Editor clear() { delegate.clear(); return this; }
                            @Override public boolean commit() {
                                if (touchesSwiftKey) {
                                    return false;
                                }
                                return delegate.commit();
                            }
                            @Override public void apply() { delegate.apply(); }
                        };
                    }
                };
            }
        };

        JSONObject failingImport = new JSONObject()
                .put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION)
                .put("app", "rambler-enhancements")
                .put("waveform", new JSONObject()
                        .put("listeningStyle", RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE))
                .put("behavior", new JSONObject().put("appendOnly", true))
                .put("voiceActions", new JSONObject().put("voiceSendTriggers", "mutated trigger"))
                .put("swiftKeyShortcuts", new JSONObject().put("swiftKeyEnabled", true));

        RamblerBackupManager.ImportResult failed =
                RamblerBackupManager.importJson(failOnSwiftKeyCommitCtx, failingImport.toString());
        assertFalse("Import must fail when SwiftKey commit fails", failed.success);
        // Earlier mutated sections must be rolled back to pre-import state!
        assertEquals(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                RamblerWaveformSettings.snapshot(app).getListeningStyle());
        assertFalse("appendOnly must be rolled back to false",
                RamblerEnhancementsSettings.readAppendOnly(app));
        assertEquals("original trigger", RamblerEnhancementsSettings.readVoiceSendTriggers(app));
    }

    @Test
    public void launchPackageInstallerAsyncThreeArgDoesNotBlockCallerOnCacheFileLockAndFourArgRejectsBlankShaSync()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        File fakeApk = File.createTempFile("rambler-ota-nonblock-", ".apk", app.getCacheDir());
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(fakeApk)) {
            fos.write(new byte[]{0x50, 0x4B, 0x03, 0x04});
        }
        try {
            // 1. Explicit non-null blank expectedSha256 on 4-arg overload rejects synchronously.
            final String[] blankErr = new String[1];
            RamblerAutoUpdater.launchPackageInstallerAsync(
                    app,
                    fakeApk,
                    "   ",
                    new RamblerAutoUpdater.InstallStageCallback() {
                        @Override public void onStageProgress(int percent) {}
                        @Override public void onCommitted(int sessionId) {}
                        @Override public void onStageError(String message) {
                            blankErr[0] = message;
                        }
                    });
            assertNotNull("4-arg overload must synchronously reject blank SHA-256", blankErr[0]);
            assertTrue(blankErr[0].contains("SHA-256"));
            assertFalse(RamblerAutoUpdater.isInstallInProgress());

            // 2. 3-arg overload must NOT acquire CACHE_FILE_LOCK synchronously on caller thread;
            // it must spawn the worker and resolve SHA inside the worker's CACHE_FILE_LOCK block.
            Field lockField = RamblerAutoUpdater.class.getDeclaredField("CACHE_FILE_LOCK");
            lockField.setAccessible(true);
            final Object cacheFileLock = lockField.get(null);
            assertNotNull(cacheFileLock);

            final java.util.concurrent.CountDownLatch lockHeld =
                    new java.util.concurrent.CountDownLatch(1);
            final java.util.concurrent.CountDownLatch releaseLock =
                    new java.util.concurrent.CountDownLatch(1);
            Thread locker = new Thread(() -> {
                synchronized (cacheFileLock) {
                    lockHeld.countDown();
                    try {
                        releaseLock.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "test-cache-lock-holder");
            locker.start();
            assertTrue("Locker thread should acquire CACHE_FILE_LOCK",
                    lockHeld.await(2, java.util.concurrent.TimeUnit.SECONDS));

            final java.util.concurrent.CountDownLatch callerReturned =
                    new java.util.concurrent.CountDownLatch(1);
            final java.util.concurrent.CountDownLatch errPosted =
                    new java.util.concurrent.CountDownLatch(1);
            final String[] asyncErr = new String[1];
            Thread caller = new Thread(() -> {
                RamblerAutoUpdater.launchPackageInstallerAsync(
                        app,
                        fakeApk,
                        new RamblerAutoUpdater.InstallStageCallback() {
                            @Override public void onStageProgress(int percent) {}
                            @Override public void onCommitted(int sessionId) {}
                            @Override public void onStageError(String message) {
                                asyncErr[0] = message;
                                errPosted.countDown();
                            }
                        });
                callerReturned.countDown();
            }, "test-ui-caller");
            try {
                caller.start();
                assertTrue(
                        "3-arg launchPackageInstallerAsync must return immediately without blocking on CACHE_FILE_LOCK",
                        callerReturned.await(1500, java.util.concurrent.TimeUnit.MILLISECONDS));
                // While CACHE_FILE_LOCK is still held, worker has not yet completed SHA resolution.
                assertNull("Missing-SHA error must be resolved inside worker under CACHE_FILE_LOCK",
                        asyncErr[0]);
            } finally {
                releaseLock.countDown();
            }
            locker.join(2000L);
            caller.join(2000L);

            long deadline = System.currentTimeMillis() + 3000L;
            while (errPosted.getCount() > 0 && System.currentTimeMillis() < deadline) {
                ShadowLooper.idleMainLooper();
                Thread.sleep(20L);
            }
            assertNotNull("Expected async onStageError via main looper when cached SHA is unavailable",
                    asyncErr[0]);
            assertTrue("Unexpected error message: " + asyncErr[0],
                    asyncErr[0].contains("SHA-256"));
            long releaseDeadline = System.currentTimeMillis() + 2000L;
            while (RamblerAutoUpdater.isInstallInProgress()
                    && System.currentTimeMillis() < releaseDeadline) {
                Thread.sleep(20L);
            }
            assertFalse("INSTALL_IN_PROGRESS must be released after worker exits",
                    RamblerAutoUpdater.isInstallInProgress());
        } finally {
            //noinspection ResultOfMethodCallIgnored
            fakeApk.delete();
        }
    }

    @Test
    public void backupManagerDoesNotCommitVoiceDictionaryWordsWhenLaterSectionFailsImport()
            throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        final java.util.List<String> museWords = new java.util.ArrayList<String>(
                Collections.singletonList("existingWord"));
        final java.util.concurrent.atomic.AtomicInteger addWordsCalls =
                new java.util.concurrent.atomic.AtomicInteger(0);
        RamblerMuseStatsBridge.setBackendForTesting(new RamblerMuseStatsBridge.Backend() {
            @Override
            public List<String> readWords(Context context) {
                return new java.util.ArrayList<String>(museWords);
            }

            @Override
            public boolean addWords(Context context, java.util.Collection<String> words) {
                addWordsCalls.incrementAndGet();
                museWords.addAll(words);
                return true;
            }

            @Override
            public boolean removeWord(Context context, String word) {
                return museWords.remove(word);
            }

            @Override
            public boolean clearAllWords(Context context) {
                museWords.clear();
                return true;
            }

            @Override
            public String readCustomInstruction(Context context) {
                return "";
            }

            @Override
            public boolean writeCustomInstruction(Context context, String value) {
                return true;
            }
        });

        try {
            SharedPreferences cePrefs =
                    RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app);
            assertNotNull(cePrefs);
            cePrefs.edit()
                    .putString(RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS,
                            "[\"preExistingPending\"]")
                    .commit();
            RamblerEnhancementsSettings.writeAppendOnly(app, false);

            // Force commit failure on section 10 (swiftKeyShortcuts), which runs AFTER section 6.
            Context failOnSwiftKeyCommitCtx = new ContextWrapper(app) {
                @Override
                public Context getApplicationContext() {
                    return this;
                }

                @Override
                public SharedPreferences getSharedPreferences(String name, int mode) {
                    SharedPreferences base = super.getSharedPreferences(name, mode);
                    if (!RamblerEnhancementsSettings.PREF_FILE.equals(name)) {
                        return base;
                    }
                    return new SharedPreferences() {
                        @Override public Map<String, ?> getAll() { return base.getAll(); }
                        @Override public String getString(String k, String d) { return base.getString(k, d); }
                        @Override public java.util.Set<String> getStringSet(String k, java.util.Set<String> d) { return base.getStringSet(k, d); }
                        @Override public int getInt(String k, int d) { return base.getInt(k, d); }
                        @Override public long getLong(String k, long d) { return base.getLong(k, d); }
                        @Override public float getFloat(String k, float d) { return base.getFloat(k, d); }
                        @Override public boolean getBoolean(String k, boolean d) { return base.getBoolean(k, d); }
                        @Override public boolean contains(String k) { return base.contains(k); }
                        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { base.registerOnSharedPreferenceChangeListener(l); }
                        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { base.unregisterOnSharedPreferenceChangeListener(l); }

                        @Override
                        public Editor edit() {
                            final Editor delegate = base.edit();
                            return new Editor() {
                                private boolean touchesSwiftKey;
                                @Override public Editor putString(String k, String v) { delegate.putString(k, v); return this; }
                                @Override public Editor putStringSet(String k, java.util.Set<String> v) { delegate.putStringSet(k, v); return this; }
                                @Override public Editor putInt(String k, int v) { delegate.putInt(k, v); return this; }
                                @Override public Editor putLong(String k, long v) { delegate.putLong(k, v); return this; }
                                @Override public Editor putFloat(String k, float v) { delegate.putFloat(k, v); return this; }
                                @Override public Editor putBoolean(String k, boolean v) {
                                    if (RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED.equals(k) && v) {
                                        touchesSwiftKey = true;
                                    }
                                    delegate.putBoolean(k, v);
                                    return this;
                                }
                                @Override public Editor remove(String k) { delegate.remove(k); return this; }
                                @Override public Editor clear() { delegate.clear(); return this; }
                                @Override public boolean commit() {
                                    if (touchesSwiftKey) {
                                        return false;
                                    }
                                    return delegate.commit();
                                }
                                @Override public void apply() { delegate.apply(); }
                            };
                        }
                    };
                }
            };

            JSONObject failingPayload = new JSONObject()
                    .put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION)
                    .put("app", "rambler-enhancements")
                    .put("behavior", new JSONObject().put("appendOnly", true))
                    .put("voiceDictionaryWords", new JSONArray().put("leakedWord1").put("leakedWord2"))
                    .put("swiftKeyShortcuts", new JSONObject().put("swiftKeyEnabled", true));

            RamblerBackupManager.ImportResult failed =
                    RamblerBackupManager.importJson(failOnSwiftKeyCommitCtx, failingPayload.toString());
            assertFalse("Import must fail when SwiftKey section commit fails", failed.success);
            assertEquals("MUSE_STATS addWords must NOT be called when a later section fails",
                    0, addWordsCalls.get());
            assertEquals("MUSE_STATS must remain untouched on failed import",
                    Collections.singletonList("existingWord"), museWords);
            assertEquals("Pre-existing pending words must remain intact after rollback",
                    "[\"preExistingPending\"]",
                    cePrefs.getString(RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, null));
            assertFalse("Earlier behavior section must still roll back",
                    RamblerEnhancementsSettings.readAppendOnly(app));

            // Confirm a succeeding import still commits voiceDictionaryWords properly.
            JSONObject okPayload = new JSONObject()
                    .put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION)
                    .put("app", "rambler-enhancements")
                    .put("voiceDictionaryWords", new JSONArray().put("restoredWord1").put("restoredWord2"));
            RamblerBackupManager.ImportResult ok =
                    RamblerBackupManager.importJson(app, okPayload.toString());
            assertTrue(ok.message, ok.success);
            assertEquals(1, addWordsCalls.get());
            assertTrue(museWords.contains("restoredWord1"));
            assertTrue(museWords.contains("restoredWord2"));
            assertTrue("Expected summary to report restored dictionary words: " + ok.message,
                    ok.message.contains("2 dictionary word(s)"));
        } finally {
            RamblerMuseStatsBridge.setBackendForTesting(null);
        }
    }
}
