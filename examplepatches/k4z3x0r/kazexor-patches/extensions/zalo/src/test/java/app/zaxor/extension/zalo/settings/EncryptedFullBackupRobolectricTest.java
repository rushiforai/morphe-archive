/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Activity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.io.File;
import java.security.GeneralSecurityException;
import java.util.List;

import app.zaxor.extension.zalo.call.CallRecordingIndex;
import app.zaxor.extension.zalo.call.SmartCallShield;

/**
 * End-to-end Robolectric verification of {@link EncryptedFullBackup}:
 * verifies that AES-256-GCM full vault export &amp; restore covers portable settings,
 * {@link CallRecordingIndex} (including per-recording notes &amp; tags), and {@link SmartCallShield}
 * (VIP whitelist, blocklist &amp; call shield log), and immediately invalidates live caches on restore.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class EncryptedFullBackupRobolectricTest {

    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        CallRecordingIndex.invalidateCache();
        SmartCallShield.invalidateCache();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    @Test
    public void oversizedVaultFailsExportInsteadOfSilentlyOmittingData() throws Exception {
        File file = new File(activity.getFilesDir(), "zaxor_call_shield_big.json");
        try (java.io.RandomAccessFile data = new java.io.RandomAccessFile(file, "rw")) {
            data.setLength(2 * 1024 * 1024 + 1);
        }
        try {
            EncryptedFullBackup.buildVaultBundleJson(activity);
            fail("Export must not claim success for a partial vault");
        } catch (java.io.IOException expected) {
            assertTrue(file.isFile());
        } finally {
            java.nio.file.Files.deleteIfExists(file.toPath());
        }
    }

    @Test
    public void failedImportPreservesEarlierFilesAndPreferences() throws Exception {
        File dir = activity.getFilesDir();
        File first = new File(dir, "zaxor_call_shield_safe.json");
        java.nio.file.Files.write(first.toPath(), new byte[]{7});
        File blocked = new File(dir, "zaxor_call_rec_index_blocked.json");
        assertTrue(blocked.mkdir());
        String payload = "{\"bundleFormat\":\"kazexor-full-vault\",\"privatePrefs\":{\""
                + ZaxorPrefs.WORK_QUIET_SCHEDULE_JSON + "\":{\"t\":\"s\",\"v\":\"changed\"}},"
                + "\"files\":{\"" + first.getName() + "\":\"Ag==\",\"" + blocked.getName() + "\":\"Aw==\"}}";
        try {
            EncryptedFullBackup.applyVaultBundleJson(activity, payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            fail("A failed destination must abort restore");
        } catch (java.io.IOException expected) {
            assertTrue(blocked.isDirectory());
            org.junit.Assert.assertArrayEquals(new byte[]{7}, java.nio.file.Files.readAllBytes(first.toPath()));
            assertFalse(ZaxorPrefs.of(activity).contains(ZaxorPrefs.WORK_QUIET_SCHEDULE_JSON));
        }
    }

    @Test
    public void vaultFilenameAllowlistCoversAllLocalX0rVaultsAndRejectsTraversal() {
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_call_rec_index_default.json"));
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_call_shield_default.json"));
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_recalled_vault_abc123.json"));
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_notif_history_abc123.json"));
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_contact_notes_default.json"));
        assertFalse(EncryptedFullBackup.isSafeVaultFileName("../zaxor_call_shield_default.json"));
        assertFalse(EncryptedFullBackup.isSafeVaultFileName("zaxor_call_shield_default.dex"));
        assertTrue(EncryptedFullBackup.isPortablePrivatePrefKey(ZaxorPrefs.WORK_QUIET_SCHEDULE_JSON));
        assertTrue(EncryptedFullBackup.isPortablePrivatePrefKey(ZaxorPrefs.READ_ONLY_CHAT_IDS + "123"));
        assertFalse(EncryptedFullBackup.isPortablePrivatePrefKey(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED));
    }

    @Test
    public void fullEncryptedBackupRoundTripRestoresPrefsCallRecordingNotesAndCallShieldVipsLive() throws Exception {
        // 1. Seed prefs + CallRecordingIndex (with tag & note) + SmartCallShield (VIP + blocked + history)
        ZaxorPrefs.of(activity).edit()
            .putBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, true)
            .putInt(ZaxorPrefs.CALL_SHIELD_MODE, SmartCallShield.MODE_DECLINE)
            .putInt(ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT, 150)
            .putBoolean(ZaxorPrefs.RECALLED_MEDIA_ARCHIVE, true)
            .commit();

        CallRecordingIndex.recordSaved(activity, "group_9001", "Team Dev", "Team_Dev_group_in_20261211_140000.m4a",
            null, null, false, true, false, 1_797_000_000_000L, 120_000L, 640_000L);
        CallRecordingIndex.updateMetadata(activity, null, null, "Team_Dev_group_in_20261211_140000.m4a",
            "group_9001", "Team Dev", false, true, false, 1_797_000_000_000L, 120_000L, 640_000L,
            CallRecordingIndex.TAG_WORK, "Deploy release v1.110.0");

        SmartCallShield.addVip(activity, "Đại Ca Tú");
        SmartCallShield.addBlocked(activity, "Spam 1900");
        SmartCallShield.recordEvent(activity, "9900", "Spam 1900", SmartCallShield.MODE_SILENCE, "blocked_list");
        // Allow background single-thread writers to flush atomic files
        Thread.sleep(300);

        // 2. Build & encrypt AES-256-GCM .kxbackup envelope
        char[] pass = "KazeXor#2026!".toCharArray();
        byte[] rawBundle = EncryptedFullBackup.buildVaultBundleJson(activity);
        byte[] envelope = EncryptedFullBackup.encryptPayload(rawBundle, pass);

        // Verify wrong passphrase fails authentication
        try {
            EncryptedFullBackup.decryptPayload(envelope, "WrongPassword99".toCharArray());
            fail("Wrong passphrase must fail AES-GCM tag verification");
        } catch (GeneralSecurityException expected) {
            // expected
        }

        // 3. Wipe prefs & vault JSON files completely to simulate fresh device install
        ZaxorPrefs.of(activity).edit().clear().commit();
        File[] files = activity.getFilesDir().listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && EncryptedFullBackup.isSafeVaultFileName(f.getName())) {
                    assertTrue(f.delete());
                }
            }
        }
        CallRecordingIndex.invalidateCache();
        SmartCallShield.invalidateCache();
        assertTrue(CallRecordingIndex.loadAll(activity).isEmpty());
        assertTrue(SmartCallShield.loadState(activity).vips.isEmpty());
        assertFalse(ZaxorPrefs.of(activity).getBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, false));

        // 4. Decrypt & restore -> verify all live caches & values immediately restored without restart!
        byte[] decrypted = EncryptedFullBackup.decryptPayload(envelope, pass);
        int restoredCount = EncryptedFullBackup.applyVaultBundleJson(activity, decrypted);
        assertTrue("Should restore prefs + vault files", restoredCount >= 5);

        assertTrue(ZaxorPrefs.of(activity).getBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, false));
        assertEquals(SmartCallShield.MODE_DECLINE, ZaxorPrefs.of(activity).getInt(ZaxorPrefs.CALL_SHIELD_MODE, 0));
        assertEquals(150, ZaxorPrefs.of(activity).getInt(ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT, 100));

        List<CallRecordingIndex.Entry> restoredRecs = CallRecordingIndex.loadAll(activity);
        assertEquals(1, restoredRecs.size());
        assertEquals("group_9001", restoredRecs.get(0).convId);
        assertEquals(CallRecordingIndex.TAG_WORK, restoredRecs.get(0).tag);
        assertEquals("Deploy release v1.110.0", restoredRecs.get(0).note);

        SmartCallShield.ShieldState restoredShield = SmartCallShield.loadState(activity);
        assertTrue(restoredShield.vips.contains("Đại Ca Tú"));
        assertTrue(restoredShield.blocked.contains("Spam 1900"));
        assertEquals(1, restoredShield.history.size());
    }
}
