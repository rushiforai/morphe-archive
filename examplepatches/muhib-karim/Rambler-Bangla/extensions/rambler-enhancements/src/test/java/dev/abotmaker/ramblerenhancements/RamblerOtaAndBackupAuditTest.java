package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.AlertDialog;
import android.app.Application;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.UserManager;
import android.widget.Button;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerOtaAndBackupAuditTest {
    private static final String APP_ID = "rambler-enhancements";

    @After public void tearDown() {
        Application app = RuntimeEnvironment.getApplication(); UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null) Shadows.shadowOf(um).setUserUnlocked(true);
        RamblerEnhancementsActivity.resetOtaStateForTesting(); RamblerAutoUpdater.setDownloadInProgressForTesting(false); RamblerAutoUpdater.setInstallInProgressForTesting(false);
        RamblerMuseStatsBridge.setBackendForTesting(null); RamblerAtMentionStore.clearAll(app); RamblerAtMentionStore.resetCacheForTesting();
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(app); if (p != null) p.edit().clear().commit();
        ShadowToast.reset();
    }

    private static Context failOnSwiftKeyCommitCtx(final Application app) {
        return new ContextWrapper(app) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                final SharedPreferences base = super.getSharedPreferences(name, mode);
                if (!RamblerEnhancementsSettings.PREF_FILE.equals(name)) return base;
                return (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class}, (spP, spM, spA) -> {
                    if (!"edit".equals(spM.getName())) return spM.invoke(base, spA);
                    final SharedPreferences.Editor ed = base.edit(); final boolean[] touchesSwiftKey = {false};
                    return Proxy.newProxyInstance(SharedPreferences.Editor.class.getClassLoader(), new Class<?>[]{SharedPreferences.Editor.class}, (edP, edM, edA) -> {
                        String mn = edM.getName();
                        if ("putBoolean".equals(mn) && edA != null && RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED.equals(edA[0]) && Boolean.TRUE.equals(edA[1])) touchesSwiftKey[0] = true;
                        if ("commit".equals(mn) && touchesSwiftKey[0]) return false;
                        Object r = edM.invoke(ed, edA); return edM.getReturnType() == SharedPreferences.Editor.class ? edP : r;
                    });
                });
            }
        };
    }

    @Test public void otaProgressDialogSurvivesRotationDismissesCleanlyAndDisablesCancelWhenStaging() {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(RuntimeEnvironment.getApplication(), false);
        AtomicBoolean cancel = new AtomicBoolean(false);
        RamblerEnhancementsActivity.seedActiveUpdateForTesting("v37.4.0", "Downloading v37.4.0... 42% (37.0 / 88.0 MB)", false, cancel);
        ActivityController<RamblerEnhancementsActivity> c1 = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup(); ShadowLooper.idleMainLooper();
        AlertDialog d1 = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(d1); assertTrue(d1.isShowing());
        Button cancelBtn1 = d1.getButton(AlertDialog.BUTTON_NEGATIVE); assertNotNull(cancelBtn1); assertTrue(cancelBtn1.isEnabled());
        c1.pause().stop().destroy(); assertFalse(d1.isShowing()); assertTrue(RamblerEnhancementsActivity.isUpdateActiveForTesting());

        RamblerEnhancementsActivity.seedActiveUpdateForTesting("v37.4.0", "SHA-256 verified!\nPreparing Android installer... 65%", true, cancel);
        ActivityController<RamblerEnhancementsActivity> c2 = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        try {
            ShadowLooper.idleMainLooper(); AlertDialog d2 = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(d2); assertTrue(d2.isShowing());
            Button cancelBtn2 = d2.getButton(AlertDialog.BUTTON_NEGATIVE); assertNotNull(cancelBtn2); assertFalse(cancelBtn2.isEnabled());
        } finally { c2.pause().stop().destroy(); }
    }

    @Test public void otaBeginInstallStagingStillRunsPackageInstallerAfterOriginalActivityDestroyed() throws Exception {
        Application app = RuntimeEnvironment.getApplication(); RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        File fakeApk = File.createTempFile("rambler-ota-test-", ".apk", app.getCacheDir()); fakeApk.deleteOnExit();
        AtomicBoolean cancel = new AtomicBoolean(false);
        int gen = RamblerEnhancementsActivity.seedActiveUpdateForTesting("v37.3.0", "Downloading v37.3.0... 99%", false, cancel);
        Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup().pause().stop().destroy();
        RamblerEnhancementsActivity.beginInstallStaging(app, "RamblerBangla-v37.3.0.apk", fakeApk, "invalid-sha", cancel, gen);
        String fallback = RamblerEnhancementsActivity.pendingFallbackMessageForTesting();
        assertNotNull(fallback); assertTrue(fallback.contains("Could not prepare Android installer"));
        ActivityController<RamblerEnhancementsActivity> c2 = Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        try {
            ShadowLooper.idleMainLooper(); assertNull(RamblerEnhancementsActivity.pendingFallbackMessageForTesting());
            AlertDialog fd = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(fd); assertTrue(fd.isShowing());
        } finally { c2.pause().stop().destroy(); fakeApk.delete(); }
    }

    @Test public void pendingInstallConfirmIntentIsConsumedAtomicallyAcrossRapidResumeCycles() {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(RuntimeEnvironment.getApplication(), false);
        RamblerEnhancementsActivity.setPendingInstallConfirmIntentForTesting(new Intent("dev.abotmaker.ramblerenhancements.TEST_CONFIRM"));
        ActivityController<RamblerEnhancementsActivity> c = Robolectric.buildActivity(RamblerEnhancementsActivity.class).create().start().resume();
        try {
            assertNull(RamblerEnhancementsActivity.consumePendingInstallConfirmIntent()); c.pause().resume(); ShadowLooper.idleMainLooper();
            RamblerEnhancementsActivity act = c.get(); Intent first = Shadows.shadowOf(act).getNextStartedActivity();
            assertNotNull(first); assertEquals("dev.abotmaker.ramblerenhancements.TEST_CONFIRM", first.getAction());
            assertNull(Shadows.shadowOf(act).getNextStartedActivity());
        } finally { c.pause().stop().destroy(); }
    }

    @Test public void deadBackupSectionIsRemovedFromRamblerEnhancementsActivity() {
        assertNull(RamblerEnhancementsActivity.normalizeSection("backup")); assertEquals("Rambler Enhancements", RamblerEnhancementsActivity.titleForSection("backup"));
        Set<String> deadFields = new HashSet<>(Arrays.asList("SECTION_BACKUP", "REQ_EXPORT_BACKUP", "REQ_IMPORT_BACKUP", "EXPORT_KIND_BACKUP"));
        for (Field f : RamblerEnhancementsActivity.class.getDeclaredFields()) assertFalse(deadFields.contains(f.getName()));
        for (Method m : RamblerEnhancementsActivity.class.getDeclaredMethods()) assertFalse("buildBackupSection".equals(m.getName()));
    }

    @Test public void setLauncherIconHiddenOnlyPersistsPreferenceAfterPackageManagerSucceeds() {
        Application app = RuntimeEnvironment.getApplication(); SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        assertNotNull(prefs); prefs.edit().clear().commit(); assertFalse(RamblerEnhancementsSettings.setLauncherIconHidden(null, true));
        Context nullPmCtx = new ContextWrapper(app) { @Override public PackageManager getPackageManager() { return null; } };
        assertFalse(RamblerEnhancementsSettings.setLauncherIconHidden(nullPmCtx, true) || prefs.contains(RamblerEnhancementsSettings.PREF_KEY_HIDE_LAUNCHER_ICON));
        Context throwingPmCtx = new ContextWrapper(app) { @Override public PackageManager getPackageManager() { throw new SecurityException("simulated PackageManager failure"); } };
        assertFalse(RamblerEnhancementsSettings.setLauncherIconHidden(throwingPmCtx, true) || prefs.contains(RamblerEnhancementsSettings.PREF_KEY_HIDE_LAUNCHER_ICON) || RamblerEnhancementsSettings.readHideLauncherIcon(app));
        assertTrue(RamblerEnhancementsSettings.setLauncherIconHidden(app, true) && prefs.getBoolean(RamblerEnhancementsSettings.PREF_KEY_HIDE_LAUNCHER_ICON, false) && RamblerEnhancementsSettings.readHideLauncherIcon(app));
    }

    @Test public void backupManagerPreservesAtMentionEntryKindAcrossRoundTripAndHandlesUnknownKind() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        assertTrue(RamblerAtMentionStore.replaceEntries(app, Arrays.asList(
                new RamblerAtMentionStore.Entry("@handle.com", 4, 1_700_000_000_000L, true, null, RamblerAtMentionStore.EntryKind.AT_MENTION),
                new RamblerAtMentionStore.Entry("@internal.corp", 2, 1_700_000_001_000L, false, null, RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN),
                new RamblerAtMentionStore.Entry("/sig", 5, 1_700_000_002_000L, true, "Best regards", RamblerAtMentionStore.EntryKind.SLASH_COMMAND))));
        String exported = RamblerBackupManager.exportJson(app); JSONArray exportedEntries = new JSONObject(exported).getJSONObject("atMentions").getJSONArray("entries");
        Map<String, String> kinds = new HashMap<>(); for (int i = 0; i < exportedEntries.length(); i++) { JSONObject it = exportedEntries.getJSONObject(i); kinds.put(it.getString("token"), it.optString("kind", "")); }
        assertEquals("AT_MENTION", kinds.get("@handle.com")); assertEquals("EMAIL_DOMAIN", kinds.get("@internal.corp")); assertEquals("SLASH_COMMAND", kinds.get("/sig"));

        assertTrue(RamblerAtMentionStore.replaceEntries(app, Collections.<RamblerAtMentionStore.Entry>emptyList()));
        RamblerAtMentionStore.resetCacheForTesting(); assertTrue(RamblerAtMentionStore.readEntries(app).isEmpty());
        assertTrue(RamblerBackupManager.importJson(app, exported).success); RamblerAtMentionStore.resetCacheForTesting();
        Map<String, RamblerAtMentionStore.Entry> byTok = new HashMap<>(); for (RamblerAtMentionStore.Entry e : RamblerAtMentionStore.readEntries(app)) byTok.put(e.token, e);
        assertEquals(RamblerAtMentionStore.EntryKind.AT_MENTION, byTok.get("@handle.com").kind); assertFalse(byTok.get("@handle.com").isEmailDomain());
        assertEquals(RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN, byTok.get("@internal.corp").kind); assertTrue(byTok.get("@internal.corp").isEmailDomain());
        assertEquals(RamblerAtMentionStore.EntryKind.SLASH_COMMAND, byTok.get("/sig").kind); assertEquals("Best regards", byTok.get("/sig").expansion);

        JSONObject unk = new JSONObject().put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION).put("app", APP_ID)
                .put("atMentions", new JSONObject().put("entries", new JSONArray().put(new JSONObject().put("token", "@gmail.com").put("count", 1).put("lastUsedMs", 10L).put("pinned", false).put("kind", "FUTURE_UNKNOWN_KIND"))));
        assertTrue(RamblerBackupManager.importJson(app, unk.toString()).success); RamblerAtMentionStore.resetCacheForTesting();
        List<RamblerAtMentionStore.Entry> restored = RamblerAtMentionStore.readEntries(app); assertEquals(1, restored.size());
        assertEquals(RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN, restored.get(0).kind);
    }

    @Test public void updaterRanksStableOverPrereleaseBlocksPercentEncodedDotsValidatesHtmlUrlAndCleansPartFiles() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        assertTrue(RamblerAutoUpdater.compareVersions("v40.18.0", "40.18.0-beta.1") > 0 && RamblerAutoUpdater.isNewerVersion("v40.18.0", "40.18.0-beta.1"));
        assertTrue(RamblerAutoUpdater.compareVersions("v40.18.0-rc.1", "40.18.0") < 0 && !RamblerAutoUpdater.isNewerVersion("v40.18.0-rc.1", "40.18.0"));
        assertTrue(RamblerAutoUpdater.compareVersions("v40.18.0-beta.2", "40.18.0-beta.1") > 0); assertEquals(0, RamblerAutoUpdater.compareVersions("v40.18.0", "40.18.0"));
        assertFalse(RamblerAutoUpdater.isAllowedDownloadUrl(RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.18.0/%2e%2e/evil.apk"));
        assertFalse(RamblerAutoUpdater.isAllowedDownloadUrl(RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.18.0/%2E%2E/evil.apk"));
        assertTrue(RamblerAutoUpdater.isAllowedDownloadUrl(RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v40.18.0/RamblerBangla-v40.18.0.apk"));

        RamblerAutoUpdater.ReleaseInfo untrusted = new RamblerAutoUpdater.ReleaseInfo("v41.0.0", "41.0.0", "https://evil.example.com/phish", "RamblerBangla-v41.0.0.apk", RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v41.0.0/RamblerBangla-v41.0.0.apk", 1024L, "", "Notes");
        assertEquals(RamblerAutoUpdater.RELEASES_PAGE_URL, untrusted.htmlUrl);
        String validUrl = "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.18.0";
        assertEquals(validUrl, new RamblerAutoUpdater.ReleaseInfo("v40.18.0", "40.18.0", validUrl, "", "", 0L, "", "").htmlUrl);

        File orphanPart = new File(app.getCacheDir(), "rambler-bangla-update-orphan123.apk.part"); assertTrue(orphanPart.createNewFile());
        RamblerAutoUpdater.setDownloadInProgressForTesting(true);
        try { RamblerAutoUpdater.cleanupStaleCachedApk(app); assertTrue(orphanPart.exists()); } finally { RamblerAutoUpdater.setDownloadInProgressForTesting(false); }
        RamblerAutoUpdater.cleanupStaleCachedApk(app); assertFalse(orphanPart.exists());

        Context nullCacheCtx = new ContextWrapper(app) { @Override public Context getApplicationContext() { return this; } @Override public File getCacheDir() { return null; } };
        final CountDownLatch errLatch = new CountDownLatch(1); final String[] errHolder = new String[1];
        RamblerAutoUpdater.downloadAndVerifyAsync(nullCacheCtx, untrusted, new AtomicBoolean(false), new RamblerAutoUpdater.DownloadCallback() {
            @Override public void onProgress(int p, long d, long t) {} @Override public void onReadyToInstall(File f, String sha) {}
            @Override public void onError(String m) { errHolder[0] = m; errLatch.countDown(); }
        });
        for (long dl = System.currentTimeMillis() + 3000L; errLatch.getCount() > 0 && System.currentTimeMillis() < dl; Thread.sleep(20L)) ShadowLooper.idleMainLooper();
        assertNotNull(errHolder[0]); assertTrue(errHolder[0].toLowerCase(Locale.US).contains("cache")); assertFalse(RamblerAutoUpdater.isDownloadInProgress());
    }

    @Test public void backupManagerValidatesAppHandlesJsonNullSlicesArraysAndRollsBackMidImportFailure() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        for (String bad : new String[]{"{\"schemaVersion\":1,\"app\":\"wrong-app\",\"behavior\":{\"appendOnly\":true}}", "{\"schemaVersion\":1,\"app\":null,\"behavior\":{\"appendOnly\":true}}", "{\"schemaVersion\":1,\"app\":\"rambler-enhancements\"}"}) assertFalse(RamblerBackupManager.importJson(app, bad).success);
        RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE); RamblerEnhancementsSettings.writeVoiceSendTriggers(app, "send it");
        JSONObject nullPayload = new JSONObject().put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION).put("app", APP_ID)
                .put("waveform", new JSONObject().put("listeningStyle", JSONObject.NULL).put("glowLook", JSONObject.NULL).put("listeningColor", JSONObject.NULL))
                .put("behavior", new JSONObject().put("perAppAutocorrectMode", JSONObject.NULL).put("floatingToolbarOrientation", JSONObject.NULL))
                .put("voiceActions", new JSONObject().put("voiceSendTriggers", JSONObject.NULL));
        RamblerBackupManager.ImportResult nullRes = RamblerBackupManager.importJson(app, nullPayload.toString()); assertTrue(nullRes.message, nullRes.success);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.snapshot(app).getListeningStyle());
        assertFalse("null".equals(RamblerWaveformSettings.snapshot(app).getGlowLook())); assertEquals("send it", RamblerEnhancementsSettings.readVoiceSendTriggers(app));

        JSONArray huge = new JSONArray(); for (int i = 0; i < 15; i++) huge.put(i);
        JSONArray sliced = RamblerBackupManager.sliceJsonArray(huge, 5); assertEquals(5, sliced.length()); assertEquals(4, sliced.getInt(4));

        RamblerEnhancementsSettings.writeAppendOnly(app, false); RamblerEnhancementsSettings.writeVoiceSendTriggers(app, "original trigger");
        RamblerWaveformSettings.writeListeningStyle(app, RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE); assertNotNull(RamblerEnhancementsSettings.preferencesOrNull(app));
        JSONObject failing = new JSONObject().put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION).put("app", APP_ID)
                .put("waveform", new JSONObject().put("listeningStyle", RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE))
                .put("behavior", new JSONObject().put("appendOnly", true)).put("voiceActions", new JSONObject().put("voiceSendTriggers", "mutated trigger"))
                .put("swiftKeyShortcuts", new JSONObject().put("swiftKeyEnabled", true));
        assertFalse(RamblerBackupManager.importJson(failOnSwiftKeyCommitCtx(app), failing.toString()).success);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, RamblerWaveformSettings.snapshot(app).getListeningStyle());
        assertFalse(RamblerEnhancementsSettings.readAppendOnly(app)); assertEquals("original trigger", RamblerEnhancementsSettings.readVoiceSendTriggers(app));
    }

    @Test public void launchPackageInstallerAsyncThreeArgDoesNotBlockCallerOnCacheFileLockAndFourArgRejectsBlankShaSync() throws Exception {
        Application app = RuntimeEnvironment.getApplication(); File fakeApk = File.createTempFile("rambler-ota-nonblock-", ".apk", app.getCacheDir());
        try (FileOutputStream fos = new FileOutputStream(fakeApk)) { fos.write(new byte[]{0x50, 0x4B, 0x03, 0x04}); }
        try {
            final String[] blankErr = new String[1];
            RamblerAutoUpdater.launchPackageInstallerAsync(app, fakeApk, "   ", new RamblerAutoUpdater.InstallStageCallback() { @Override public void onStageProgress(int p) {} @Override public void onCommitted(int id) {} @Override public void onStageError(String m) { blankErr[0] = m; } });
            assertNotNull(blankErr[0]); assertTrue(blankErr[0].contains("SHA-256")); assertFalse(RamblerAutoUpdater.isInstallInProgress());

            Field lockField = RamblerAutoUpdater.class.getDeclaredField("CACHE_FILE_LOCK"); lockField.setAccessible(true);
            final Object lock = lockField.get(null); assertNotNull(lock);
            final CountDownLatch held = new CountDownLatch(1), rel = new CountDownLatch(1), ret = new CountDownLatch(1), posted = new CountDownLatch(1);
            Thread locker = new Thread(() -> { synchronized (lock) { held.countDown(); try { rel.await(5, TimeUnit.SECONDS); } catch (InterruptedException ig) { Thread.currentThread().interrupt(); } } }, "test-cache-lock-holder");
            locker.start(); assertTrue(held.await(2, TimeUnit.SECONDS));
            final String[] asyncErr = new String[1];
            Thread caller = new Thread(() -> { RamblerAutoUpdater.launchPackageInstallerAsync(app, fakeApk, new RamblerAutoUpdater.InstallStageCallback() { @Override public void onStageProgress(int p) {} @Override public void onCommitted(int id) {} @Override public void onStageError(String m) { asyncErr[0] = m; posted.countDown(); } }); ret.countDown(); }, "test-ui-caller");
            try { caller.start(); assertTrue(ret.await(1500, TimeUnit.MILLISECONDS)); assertNull(asyncErr[0]); } finally { rel.countDown(); }
            locker.join(2000L); caller.join(2000L);
            for (long dl = System.currentTimeMillis() + 3000L; posted.getCount() > 0 && System.currentTimeMillis() < dl; Thread.sleep(20L)) ShadowLooper.idleMainLooper();
            assertNotNull(asyncErr[0]); assertTrue(asyncErr[0].contains("SHA-256"));
            for (long dl = System.currentTimeMillis() + 2000L; RamblerAutoUpdater.isInstallInProgress() && System.currentTimeMillis() < dl; Thread.sleep(20L)) {}
            assertFalse(RamblerAutoUpdater.isInstallInProgress());
        } finally { fakeApk.delete(); }
    }

    @Test public void backupManagerDoesNotCommitVoiceDictionaryWordsWhenLaterSectionFailsImport() throws Exception {
        Application app = RuntimeEnvironment.getApplication(); final List<String> museWords = new ArrayList<>(Collections.singletonList("existingWord")); final AtomicInteger addWordsCalls = new AtomicInteger(0);
        RamblerMuseStatsBridge.setBackendForTesting(new RamblerMuseStatsBridge.Backend() {
            @Override public List<String> readWords(Context c) { return new ArrayList<>(museWords); }
            @Override public boolean addWords(Context c, Collection<String> w) { addWordsCalls.incrementAndGet(); museWords.addAll(w); return true; }
            @Override public boolean removeWord(Context c, String w) { return museWords.remove(w); }
            @Override public boolean clearAllWords(Context c) { museWords.clear(); return true; }
            @Override public String readCustomInstruction(Context c) { return ""; } @Override public boolean writeCustomInstruction(Context c, String v) { return true; }
        });
        try {
            SharedPreferences cePrefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app); assertNotNull(cePrefs);
            cePrefs.edit().putString(RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, "[\"preExistingPending\"]").commit();
            RamblerEnhancementsSettings.writeAppendOnly(app, false);
            JSONObject failing = new JSONObject().put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION).put("app", APP_ID).put("behavior", new JSONObject().put("appendOnly", true))
                    .put("voiceDictionaryWords", new JSONArray().put("leakedWord1").put("leakedWord2")).put("swiftKeyShortcuts", new JSONObject().put("swiftKeyEnabled", true));
            assertFalse(RamblerBackupManager.importJson(failOnSwiftKeyCommitCtx(app), failing.toString()).success);
            assertEquals(0, addWordsCalls.get()); assertEquals(Collections.singletonList("existingWord"), museWords);
            assertEquals("[\"preExistingPending\"]", cePrefs.getString(RamblerBackupManager.PREF_KEY_PENDING_RESTORE_WORDS, null));
            assertFalse(RamblerEnhancementsSettings.readAppendOnly(app));

            JSONObject okPayload = new JSONObject().put("schemaVersion", RamblerBackupManager.SCHEMA_VERSION).put("app", APP_ID).put("voiceDictionaryWords", new JSONArray().put("restoredWord1").put("restoredWord2"));
            RamblerBackupManager.ImportResult ok = RamblerBackupManager.importJson(app, okPayload.toString()); assertTrue(ok.message, ok.success);
            assertEquals(1, addWordsCalls.get()); assertTrue(museWords.contains("restoredWord1") && museWords.contains("restoredWord2")); assertTrue(ok.message.contains("2 dictionary word(s)"));
        } finally { RamblerMuseStatsBridge.setBackendForTesting(null); }
    }
}
