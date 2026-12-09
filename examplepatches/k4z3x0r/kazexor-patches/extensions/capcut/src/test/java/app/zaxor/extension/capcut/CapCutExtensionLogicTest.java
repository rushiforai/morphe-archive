package app.zaxor.extension.capcut;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.List;

import static org.junit.Assert.*;

public class CapCutExtensionLogicTest {
    @Before
    public void setUp() {
        CapCutSettings.clearForTests();
        CapCutLogger.clearForTests();
        CapCutAppLock.clearForTests();
    }

    @After
    public void tearDown() {
        CapCutSettings.clearForTests();
        CapCutLogger.clearForTests();
        CapCutAppLock.clearForTests();
    }

    @Test
    public void patchFeatureCatalogHas78UniqueToggleableFeatures() {
        CapCutPatchFeature[] all = CapCutPatchFeature.values();
        assertEquals(78, all.length);
        for (CapCutPatchFeature f : all) {
            assertSame(f, CapCutPatchFeature.byId(f.id));
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.titleVi.isEmpty());
            assertFalse(f.descEn.isEmpty());
            assertFalse(f.descVi.isEmpty());
        }
    }

    @Test
    public void settingsBackupImportProfilesAndMasterPauseWorkCleanly() {
        CapCutSettings.markApplied(CapCutPatchFeature.BLOCK_TELEMETRY_TRACKERS.id);
        CapCutSettings.markApplied(CapCutPatchFeature.BIOMETRIC_APP_LOCK.id);
        assertTrue(CapCutSettings.isFeatureActive(CapCutPatchFeature.BLOCK_TELEMETRY_TRACKERS));

        CapCutSettings.setMasterPaused(true);
        assertFalse(CapCutSettings.isFeatureActive(CapCutPatchFeature.BLOCK_TELEMETRY_TRACKERS));
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.BIOMETRIC_APP_LOCK, true);
        assertTrue(CapCutSettings.isFeatureActive(CapCutPatchFeature.BIOMETRIC_APP_LOCK));
        CapCutSettings.setMasterPaused(false);

        CapCutSettings.setDimmerLevel(35);
        CapCutSettings.setEarSafePct(70);
        CapCutSettings.setLoudnessMb(400);
        String json = CapCutSettings.exportBackupJson();
        assertTrue(json.contains("\"format\": \"zaxor-capcut-x0r\""));
        assertFalse(json.contains(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS.id));
        assertFalse(json.contains(CapCutPatchFeature.BIOMETRIC_APP_LOCK.id));

        CapCutSettings.clearForTests();
        assertTrue(CapCutSettings.importBackupJson(json) > 10);
        assertEquals(35, CapCutSettings.getDimmerLevel());
        assertEquals(70, CapCutSettings.getEarSafePct());
        assertEquals(400, CapCutSettings.getLoudnessMb());
        assertEquals(-1, CapCutSettings.importBackupJson("{\"format\":\"wrong\"}"));

        CapCutSettings.applyProfile("battery_saver");
        assertTrue(CapCutSettings.isFeatureToggledOn(CapCutPatchFeature.AMOLED_EDITOR_CANVAS));
        assertTrue(CapCutSettings.restoreUndoSnapshot());
    }

    @Test
    public void privacyBridgeSanitizesTrackingParamsAndPreservesFunctionalLinks() {
        String dirty = "Check https://www.capcut.com/template-detail/123?utm_source=ig&fbclid=abc&tt_from=copy&id=42#top";
        String clean = CapCutPrivacyBridge.sanitizeUrlsInText(dirty);
        assertEquals("Check https://www.capcut.com/template-detail/123?id=42#top", clean);

        String onlyTrackers = "https://capcut.com/v/9?utm_campaign=x&sec_uid=secret";
        assertEquals("https://capcut.com/v/9", CapCutPrivacyBridge.sanitizeSingleUrl(onlyTrackers));
    }

    @Test
    public void functionalHostAllowlistMatchesOfficialCapCutDomainsOnly() {
        CapCutSettings.markApplied(CapCutPatchFeature.ALLOW_FUNCTIONAL_HOSTS.id);
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("editor-api.capcutapi.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("effect-sg.capcut.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("lf16-effect.byteeffecttos-g.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("sf16-va.ibytedtos.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("p16-sign.ibyteimg.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("v16.tiktokcdn-us.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("v16.tiktokcdn.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("mon.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("mon-sg.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("log-va.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("rtlog.applog.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("evil-capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("tracker.example.com"));
    }

    @Test
    public void notesVaultCrudAndJsonRoundTrip() {
        CapCutNotesVault.addNote("Travel Vlog", "01:15", "Add speed ramp transition");
        CapCutNotesVault.addNote("Review", "00:05", "Color grade LUT check");
        List<CapCutNotesVault.ProjectNote> notes = CapCutNotesVault.getNotes();
        assertEquals(2, notes.size());
        assertEquals("Review", notes.get(0).projectTitle);

        String json = CapCutNotesVault.exportJson();
        CapCutSettings.clearForTests();
        assertEquals(2, CapCutNotesVault.importJson(json));
        assertEquals(2, CapCutNotesVault.getNotes().size());
    }

    @Test
    public void waveRProxyRouterLedgerAndFontScaleWorkCleanly() throws Exception {
        CapCutSettings.markApplied(CapCutPatchFeature.PER_APP_PROXY_ROUTER.id);
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PER_APP_PROXY_ROUTER, true);
        CapCutProxyRouter.configure("http", "10.1.2.3", 8080);
        List<java.net.Proxy> ext = CapCutProxyRouter.resolveForUri(new java.net.URI("https://capcut.com/"), null);
        assertEquals(java.net.Proxy.Type.HTTP, ext.get(0).type());
        List<java.net.Proxy> local = CapCutProxyRouter.resolveForUri(new java.net.URI("http://localhost:9000/"), null);
        assertEquals(java.net.Proxy.NO_PROXY, local.get(0));

        CapCutSettings.markApplied(CapCutPatchFeature.RENDER_SESSION_LEDGER.id);
        CapCutSessionLedger.recordEditorEntry();
        CapCutSessionLedger.recordEditorDurationSec(180);
        CapCutSessionLedger.recordCompletedExport(42);
        assertEquals(1, CapCutSessionLedger.getTodayEditSessions());
        assertEquals(3L, CapCutSessionLedger.getTodayEditMinutes());
        assertEquals(1, CapCutSessionLedger.getTodayExportCount());
        assertEquals(42L, CapCutSessionLedger.getLastExportSeconds());

        CapCutSettings.setFontScalePct(150);
        assertEquals(125, CapCutSettings.getFontScalePct());
        CapCutSettings.setFontScalePct(60);
        assertEquals(85, CapCutSettings.getFontScalePct());
    }

    @Test
    public void draftManagerProtectsUserProjectsPathsAndFormatsBytes() {
        assertTrue(CapCutDraftManager.isProtectedDraftPath(new File("/storage/Android/data/com.lemon.lvoverseas/files/Projects/demo")));
        assertTrue(CapCutDraftManager.isProtectedDraftPath(new File("/data/user/0/com.lemon.lvoverseas/files/draft_content.json")));
        assertFalse(CapCutDraftManager.isProtectedDraftPath(new File("/data/user/0/com.lemon.lvoverseas/cache/thumbs/a.jpg")));
        assertEquals("1.5 MB", CapCutDraftManager.formatBytes(1536L * 1024L));
    }

    @Test
    public void appLockPbkdf2ValidationAndFormatChecks() {
        assertFalse(CapCutAppLock.isValidPinFormat("123"));
        assertFalse(CapCutAppLock.isValidPinFormat("abcd"));
        assertTrue(CapCutAppLock.isValidPinFormat("246810"));
        byte[] salt = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16 };
        String h1 = CapCutAppLock.derivePinHash("246810", salt);
        String h2 = CapCutAppLock.derivePinHash("246810", salt);
        String h3 = CapCutAppLock.derivePinHash("246811", salt);
        assertNotNull(h1);
        assertEquals(h1, h2);
        assertNotEquals(h1, h3);
    }

    @Test
    public void cloneDeeplinkScopingMatchesInternalCapCutSchemesOnly() {
        assertTrue(CapCutSignature.isInternalCapCutScheme("capcut"));
        assertTrue(CapCutSignature.isInternalCapCutScheme("snssdk3006"));
        assertFalse(CapCutSignature.isInternalCapCutScheme("https"));
        assertFalse(CapCutSignature.isInternalCapCutScheme("capcutlogintt"));
    }

    @Test
    public void wavePSettingsMatteBatteryAutoTrimAndPinnedDraftsWorkCleanly() {
        CapCutSettings.setMatteStyle(2);
        assertEquals(2, CapCutSettings.getMatteStyle());
        CapCutSettings.setBatteryMinPct(20);
        assertEquals(20, CapCutSettings.getBatteryMinPct());
        CapCutSettings.setAutoTrimThresholdMb(1024);
        assertEquals(1024, CapCutSettings.getAutoTrimThresholdMb());

        CapCutSettings.markApplied(CapCutPatchFeature.PINNED_PROJECTS_LEDGER.id);
        assertTrue(CapCutSettings.togglePinnedDraft("Project_B"));
        assertTrue(CapCutSettings.getPinnedDrafts().contains("Project_B"));
        List<CapCutDraftManager.DraftSummary> sorted = CapCutDraftManager.sortDraftsPinnedFirst(
                java.util.Arrays.asList(
                        new CapCutDraftManager.DraftSummary("Project_A", 100L, 2, true),
                        new CapCutDraftManager.DraftSummary("Project_B", 200L, 4, true)
                )
        );
        assertEquals("Project_B", sorted.get(0).name);
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PINNED_PROJECTS_LEDGER, false);
        List<CapCutDraftManager.DraftSummary> unsortedWhenOff = CapCutDraftManager.sortDraftsPinnedFirst(
                java.util.Arrays.asList(
                        new CapCutDraftManager.DraftSummary("Project_A", 100L, 2, true),
                        new CapCutDraftManager.DraftSummary("Project_B", 200L, 4, true)
                )
        );
        assertEquals("Project_A", unsortedWhenOff.get(0).name);
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PINNED_PROJECTS_LEDGER, true);
        assertFalse(CapCutSettings.togglePinnedDraft("Project_B"));
        assertTrue(CapCutSettings.getPinnedDrafts().isEmpty());

        // Functional host allowlist (hardened telemetry exclusions)
        CapCutSettings.markApplied(CapCutPatchFeature.ALLOW_FUNCTIONAL_HOSTS.id);
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("feed-api.capcutapi.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("feed-api.capcutapi.com:443"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("feed-api.capcutapi.com."));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("sf16-effectcdn-sg.byteeffecttos-g.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("lf16-capcut.capcutstatic.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("p16-sign-sg.tiktokcdn.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("p16-sign-eu.tiktokcdn-eu.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("lf16-gecko-source.bytegecko.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("mon.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("sg.mon.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("mon-va.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("log-va.tiktokv.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("rtlog-sg.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("i.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("pitaya.tiktokv.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("tt-gecko-sg.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("slardar-va.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("apm-sg.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("log.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("log16-normal-c-useast1a.tiktokv.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("mon16-normal.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("sg-mon.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("sg-rtlog.byteoversea.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("foo/bar.capcut.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("bad..capcut.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("untrusted.example.com"));

        // Quick Profiles must NEVER disable protected security or clone-deeplink features
        CapCutSettings.markApplied(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS.id);
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS, true);
        for (String prof : new String[] { "creator_pro", "privacy_shield", "battery_saver" }) {
            CapCutSettings.applyProfile(prof);
            assertTrue("Profile " + prof + " must preserve SCOPE_CLONE_DEEPLINKS",
                    CapCutSettings.isFeatureToggledOn(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS));
        }

        // importBackupJson must cap pinned drafts <= 64 and never disable protected clone features
        StringBuilder manyDrafts = new StringBuilder();
        for (int i = 0; i < 100; i++) manyDrafts.append("Draft_").append(i).append('\n');
        String maliciousJson = "{\"format\":\"zaxor-capcut-x0r\",\"schema\":1,"
                + "\"capcut_pinned_drafts\":\"" + manyDrafts.toString().replace("\n", "\\n") + "\","
                + "\"features\":{\"scope_clone_deeplinks\":false}}";
        assertTrue(CapCutSettings.importBackupJson(maliciousJson) > 0);
        assertEquals(64, CapCutSettings.getPinnedDrafts().size());
        assertTrue(CapCutSettings.isFeatureToggledOn(CapCutPatchFeature.SCOPE_CLONE_DEEPLINKS));

        // shouldScopeCloneDeeplinks must stay false when unapplied
        CapCutSettings.clearForTests();
        assertFalse(CapCutSignature.shouldScopeCloneDeeplinks());
    }

    @Test
    public void wavePDraftHealthBreakdownAndExportHistoryWorkCleanly() {
        CapCutSettings.markApplied(CapCutPatchFeature.EXPORT_HISTORY_LOG.id);
        CapCutSettings.recordExportHistory(42L, false);
        CapCutSettings.recordExportHistory(95L, true);
        String hist = CapCutSettings.getExportHistorySummary();
        assertTrue(hist.contains("95s [warm]"));
        assertTrue(hist.contains("42s"));

        List<CapCutDraftManager.DraftSummary> drafts = java.util.Arrays.asList(
                new CapCutDraftManager.DraftSummary("Vlog_4K", 120L * 1024L * 1024L, 28, true),
                new CapCutDraftManager.DraftSummary("BrokenDraft", 4096L, 2, false),
                new CapCutDraftManager.DraftSummary("EmptyFolder", 0L, 0, false)
        );
        CapCutDraftManager.DraftHealthReport hr = CapCutDraftManager.evaluateDraftHealth(drafts);
        assertEquals(3, hr.totalDrafts);
        assertEquals(1, hr.healthyDrafts);
        assertEquals(1, hr.missingMetaCount);
        assertEquals(1, hr.emptyDraftCount);

        CapCutDraftManager.StorageReport st = new CapCutDraftManager.StorageReport(
                4L * 1024L * 1024L * 1024L, 30L * 1024L * 1024L, 120L * 1024L * 1024L, 3);
        String breakdown = CapCutDraftManager.formatStorageBreakdown(st, drafts);
        assertTrue(breakdown.contains("Vlog_4K"));
        assertTrue(breakdown.contains("80%"));
    }
}
