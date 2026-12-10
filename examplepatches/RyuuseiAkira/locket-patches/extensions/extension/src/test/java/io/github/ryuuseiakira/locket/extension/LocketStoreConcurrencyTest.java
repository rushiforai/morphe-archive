// extensions/extension/src/test/java/io/github/ryuuseiakira/locket/extension/LocketStoreConcurrencyTest.java
// Java / JUnit 5 (Pure JVM 11) / Store I/O, generation-guard & AutoSave scope regression tests

package io.github.ryuuseiakira.locket.extension;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocketStoreConcurrencyTest {

    @Test
    void storeIoEnforcesByteCapAndWritesAtomicallyWithoutTmpResidue(@TempDir Path tempDir) throws IOException {
        File target = tempDir.resolve("nested/store.json").toFile();
        assertTrue(LocketStoreIo.writeAtomicUtf8(target, "store.json.tmp", "{\"ok\":true}", "TestStore"));
        assertTrue(target.isFile());
        assertFalse(tempDir.resolve("nested/store.json.tmp").toFile().exists());
        assertEquals("{\"ok\":true}", LocketStoreIo.readUtf8Bounded(target, 1024, "TestStore"));
        assertNull(LocketStoreIo.readUtf8Bounded(target, 5, "TestStore"));
    }

    @Test
    void autoSaveSuppressesVideoPosterThumbnailUnderAllAndPhotosOnlyScopes() {
        long videoUptime = 10_000L;
        long thumbUptime = 10_120L;
        // Under both "all" and "photos", a .jpg arriving immediately after an .mp4 upload is a poster thumb
        assertTrue(LocketAutoSaveSent.shouldSuppressVideoPosterThumbnail(
                LocketAutoSaveSent.SCOPE_ALL, false, videoUptime, thumbUptime));
        assertTrue(LocketAutoSaveSent.shouldSuppressVideoPosterThumbnail(
                LocketAutoSaveSent.SCOPE_PHOTOS, false, videoUptime, thumbUptime));
        // Actual video uploads or later standalone photos must not be suppressed
        assertFalse(LocketAutoSaveSent.shouldSuppressVideoPosterThumbnail(
                LocketAutoSaveSent.SCOPE_ALL, true, videoUptime, thumbUptime));
        assertFalse(LocketAutoSaveSent.shouldSuppressVideoPosterThumbnail(
                LocketAutoSaveSent.SCOPE_PHOTOS, false, videoUptime, videoUptime + 10_000L));
    }

    @Test
    void staleGenerationGuardsRejectOutdatedWritesInUnsentMuteVipAndBulkSaveStores(@TempDir Path tempDir) throws IOException {
        // 1. LocketUnsentStore: concurrent mutation increments PERSIST_GEN after import snapshot
        LocketUnsentStore.resetForTesting();
        LocketUnsentStore.setStorageDirOnly(tempDir.toFile());
        File vaultFile = new File(tempDir.toFile(), "locket_patches_unsent_vault.json");
        Files.write(vaultFile.toPath(), "{\"u_1\":[{\"id\":\"m1\"}]}".getBytes(StandardCharsets.UTF_8));
        long curGen = LocketUnsentStore.bumpPersistGenForTest();
        assertFalse(LocketUnsentStore.writeSnapshotIfGenMatches(vaultFile, true, null, curGen - 1L));
        assertTrue(vaultFile.isFile(), "Stale empty import must not delete newer vault file");

        // 2. LocketFriendMuteStore: stale sync snapshot must not overwrite after newer generation
        LocketFriendMuteStore.resetForTesting();
        File muteFile = new File(tempDir.toFile(), "friend_mutes.json");
        Files.write(muteFile.toPath(), "{\"f1\":{\"feed\":true}}".getBytes(StandardCharsets.UTF_8));
        long currentMuteGen = LocketFriendMuteStore.bumpPersistGenForTest();
        assertFalse(LocketFriendMuteStore.writeSyncSnapshotIfGenMatches(
                muteFile, true, null, currentMuteGen - 1L));
        assertTrue(muteFile.isFile(), "Stale friend-mute clear must not delete newer mute file");

        // 3. LocketVipStore: stale VIP clear / ledger clear must not overwrite newer state
        LocketVipStore.resetForTesting();
        File ledgerFile = tempDir.resolve("vip_saved.txt").toFile();
        Files.write(ledgerFile.toPath(), "mom_1\n".getBytes(StandardCharsets.UTF_8));
        long vipGen = LocketVipStore.bumpLedgerPersistGenForTest();
        assertFalse(LocketVipStore.deleteLedgerIfGenMatches(ledgerFile, vipGen - 1L));
        assertTrue(ledgerFile.isFile(), "Stale VIP ledger clear must not delete newer ledger");

        // 4. LocketBulkSaveManager: synchronous compactLedgerLocked bumps generation so stale executor snapshot skips
        LocketBulkSaveManager.resetLedgerForTesting(tempDir.toFile());
        File bulkLedger = new File(tempDir.toFile(), LocketBulkSaveManager.LEDGER_FILE_NAME);
        Files.write(bulkLedger.toPath(), "uid_new\n".getBytes(StandardCharsets.UTF_8));
        int queuedGen = LocketBulkSaveManager.bumpLedgerCompactGenForTest();
        int newerGen = LocketBulkSaveManager.bumpLedgerCompactGenForTest();
        assertTrue(newerGen > queuedGen);
        AtomicBoolean wrote = new AtomicBoolean(LocketBulkSaveManager.compactLedgerIfGenMatchesForTest(
                tempDir.toFile(), java.util.Collections.singletonList("uid_stale"), queuedGen));
        assertFalse(wrote.get());
        String contents = new String(Files.readAllBytes(bulkLedger.toPath()), StandardCharsets.UTF_8);
        assertEquals("uid_new\n", contents, "Stale compaction snapshot must not overwrite newer saved UID");
    }
}
