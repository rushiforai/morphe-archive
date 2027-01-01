/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketVipStoreTest {

    @AfterEach
    void tearDown() throws Exception {
        LocketVipStore.initDir(null);
        LocketSettings.unmarkApplied("vipAutoSave");
        LocketSettings.unmarkApplied("friendNickname");
        setPrefs(null);
    }

    @Test
    void resolveSaveFolderAppendsSanitizedFriendNameWhenEnabled() {
        assertEquals("Pictures/image/Lmao",
                LocketVipStore.resolveSaveFolder("Pictures/image", "Lmao", true));
        assertEquals("DCIM/Locket/Lmao",
                LocketVipStore.resolveSaveFolder("DCIM/Locket", "Lmao", true));
        assertEquals("Pictures/image/Lmao",
                LocketVipStore.resolveSaveFolder("image", "Lmao", true));
        assertEquals("Pictures/image/VIP",
                LocketVipStore.resolveSaveFolder("Pictures/image", "Lmao", false));
        assertEquals("Pictures/image/friend",
                LocketVipStore.resolveSaveFolder("Pictures/image", "   ", true));
        assertEquals("Pictures/image/Bad_Name",
                LocketVipStore.resolveSaveFolder("Pictures/image", "../Bad/Name", true));
        assertEquals("Pictures/Locket/Lmao",
                LocketVipStore.resolveSaveFolder("/../Download", "Lmao", true));
    }

    @Test
    void resolveSaveFolderHonorsFriendExtrasCustomNickname() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPrefs(prefs);
        LocketSettings.markApplied("friendNickname");
        prefs.edit()
                .putBoolean(LocketSettings.FRIEND_NICKNAMES_ENABLED.key(), true)
                .putString(LocketSettings.FRIEND_NICKNAMES.key(), "{\"u1\":\"Lmao\"}")
                .apply();

        String resolvedName = LocketVipStore.resolveFriendDisplayName("u1", "Original Name");
        assertEquals("Lmao", resolvedName);
        assertEquals("Pictures/image/Lmao",
                LocketVipStore.resolveSaveFolderForFriend("Pictures/image", "u1", "Original Name", true));

        // When no nickname is set for u2, falls back to sender display name.
        assertEquals("Pictures/image/Alex",
                LocketVipStore.resolveSaveFolderForFriend("Pictures/image", "u2", "Alex", true));
    }

    @Test
    void selectPendingVipMomentsFiltersAndDeduplicates(@TempDir Path tempDir) {
        File storeDir = tempDir.resolve("vip").toFile();
        LocketVipStore.initDir(storeDir);

        LocketVipStore.setVip(null, "u1", "Lmao", true);
        assertTrue(LocketVipStore.isVip("u1"));
        assertFalse(LocketVipStore.isVip("u2"));

        LocketHistoryMoment vipValid = new LocketHistoryMoment(
                "m1", "u1", "Lmao",
                "https://firebasestorage.googleapis.com/v0/b/locket/o/m1.jpg", "",
                "hi", "", 1_700_000_000L, false, false);
        LocketHistoryMoment vipBadUrl = new LocketHistoryMoment(
                "m2", "u1", "Lmao",
                "http://evil.example.com/m2.jpg", "",
                "evil", "", 1_700_000_001L, false, false);
        LocketHistoryMoment nonVip = new LocketHistoryMoment(
                "m3", "u2", "Alex",
                "https://firebasestorage.googleapis.com/v0/b/locket/o/m3.jpg", "",
                "hey", "", 1_700_000_002L, false, false);
        LocketHistoryMoment ownMoment = new LocketHistoryMoment(
                "m4", "u1", "Lmao",
                "https://firebasestorage.googleapis.com/v0/b/locket/o/m4.jpg", "",
                "own", "", 1_700_000_003L, true, false);

        List<LocketHistoryMoment> pending = LocketVipStore.selectPendingVipMoments(
                Arrays.asList(vipValid, vipValid, vipBadUrl, nonVip, ownMoment));
        assertEquals(1, pending.size());
        assertEquals("m1", pending.get(0).uid);

        LocketVipStore.markSaved("m1");
        assertEquals(1, LocketVipStore.getSavedVipCount());
        assertTrue(LocketVipStore.selectPendingVipMoments(Arrays.asList(vipValid)).isEmpty());

        LocketVipStore.clearVipSavedLedger(null);
        assertEquals(0, LocketVipStore.getSavedVipCount());
        assertEquals(1, LocketVipStore.selectPendingVipMoments(Arrays.asList(vipValid)).size());
    }

    @Test
    void isAllowedMediaUrlEnforcesStrictHttpsAllowlist() {
        assertTrue(LocketVipStore.isAllowedMediaUrl("https://firebasestorage.googleapis.com/v0/b/app/o/a.jpg"));
        assertTrue(LocketVipStore.isAllowedMediaUrl("https://my-bucket.firebasestorage.app/x.mp4"));
        assertTrue(LocketVipStore.isAllowedMediaUrl("https://cdn.locketcamera.com/photo.jpg"));
        assertTrue(LocketVipStore.isAllowedMediaUrl("https://lh3.googleusercontent.com/avatar"));
        assertFalse(LocketVipStore.isAllowedMediaUrl("http://firebasestorage.googleapis.com/a.jpg"));
        assertFalse(LocketVipStore.isAllowedMediaUrl("https://evil.com/a.jpg"));
        assertFalse(LocketVipStore.isAllowedMediaUrl("https://user@firebasestorage.googleapis.com/a.jpg"));
        assertFalse(LocketVipStore.isAllowedMediaUrl("file:///etc/passwd"));
        assertFalse(LocketVipStore.isAllowedMediaUrl(null));
    }

    @Test
    void gallerySaverSupportsMoviesRemapsApi29VideoAndPreservesSubfolder() {
        // Movies/ support
        assertEquals("Movies/Locket", LocketGallerySaver.normalizeBaseDir("Movies"));
        assertEquals("Movies/Clips", LocketGallerySaver.normalizeBaseDir("Movies/Clips"));
        assertEquals("Movies/Clips/Lmao",
                LocketGallerySaver.normalizeRelativeDir("Movies/Clips", "Lmao"));

        // Android 10 (API 29) remaps Pictures/... -> Movies/... for Video MediaStore; API 30+ keeps Pictures/...
        assertEquals("Movies/image/Lmao",
                LocketGallerySaver.resolveVideoMediaStoreRelativeDir("Pictures/image/Lmao", 29));
        assertEquals("DCIM/Locket/Lmao",
                LocketGallerySaver.resolveVideoMediaStoreRelativeDir("DCIM/Locket/Lmao", 29));
        assertEquals("Movies/Locket/Lmao",
                LocketGallerySaver.resolveVideoMediaStoreRelativeDir("Movies/Locket/Lmao", 29));
        assertEquals("Pictures/image/Lmao",
                LocketGallerySaver.resolveVideoMediaStoreRelativeDir("Pictures/image/Lmao", 30));

        // Base dir capped at 5 segments so normalizeRelativeDir(base, subfolder) never drops subfolder,
        // and normalizeSaveDir preserves up to 7 segments (6-segment base + subfolder) on save.
        String sixSegBase = "Pictures/a/b/c/d/e";
        assertEquals("Pictures/a/b/c/d", LocketGallerySaver.normalizeBaseDir(sixSegBase));
        String withSubfolder = LocketGallerySaver.normalizeRelativeDir(sixSegBase, "Lmao");
        assertEquals("Pictures/a/b/c/d/Lmao", withSubfolder);
        assertEquals("Pictures/a/b/c/d/Lmao", LocketGallerySaver.normalizeSaveDir(withSubfolder));
        assertEquals("Pictures/a/b/c/d/e/Lmao",
                LocketGallerySaver.normalizeSaveDir("Pictures/a/b/c/d/e/Lmao"));

        // Filename sanitization blocks path separators and traversal.
        String safe = LocketGallerySaver.sanitizeFileName("../../evil/dir\\photo.jpg");
        assertFalse(safe.contains("/"));
        assertFalse(safe.contains("\\"));
        assertFalse(safe.contains(".."));
        assertTrue(safe.endsWith(".jpg"));
    }

    @Test
    void copyBoundedNonEmptyValidatesEmptyAndOverflowStreams() throws IOException {
        byte[] payload = "hello-locket".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertTrue(LocketGallerySaver.copyBoundedNonEmpty(
                new ByteArrayInputStream(payload), out, 64L, false));
        assertArrayEquals(payload, out.toByteArray());

        // Empty stream returns false or throws when throwOnOverflow=true.
        assertFalse(LocketGallerySaver.copyBoundedNonEmpty(
                new ByteArrayInputStream(new byte[0]), new ByteArrayOutputStream(), 64L, false));
        assertThrows(IOException.class, () -> LocketGallerySaver.copyBoundedNonEmpty(
                new ByteArrayInputStream(new byte[0]), new ByteArrayOutputStream(), 64L, true));

        // Overflow stream returns false or throws when throwOnOverflow=true.
        assertFalse(LocketGallerySaver.copyBoundedNonEmpty(
                new ByteArrayInputStream(payload), new ByteArrayOutputStream(), 4L, false));
        assertThrows(IOException.class, () -> LocketGallerySaver.copyBoundedNonEmpty(
                new ByteArrayInputStream(payload), new ByteArrayOutputStream(), 4L, true));
    }

    @Test
    void effectiveVideoRequiresNonEmptyVideoUrl() {
        LocketHistoryMoment videoWithoutUrl = new LocketHistoryMoment(
                "m1", "u1", "Lmao",
                "https://firebasestorage.googleapis.com/thumb.jpg", "",
                "cap", "", 1_700_000_000L, false, true);
        assertFalse(LocketVipStore.isEffectiveVideo(videoWithoutUrl));
        String[] extMime = LocketVipStore.resolveExtensionAndMime(
                LocketVipStore.isEffectiveVideo(videoWithoutUrl),
                videoWithoutUrl.downloadUrl(),
                "image/jpeg");
        assertEquals(".jpg", extMime[0]);
        assertEquals("image/jpeg", extMime[1]);

        LocketHistoryMoment realVideo = new LocketHistoryMoment(
                "m2", "u1", "Lmao",
                "https://firebasestorage.googleapis.com/thumb.jpg",
                "https://firebasestorage.googleapis.com/vid.mp4",
                "cap", "", 1_700_000_000L, false, true);
        assertTrue(LocketVipStore.isEffectiveVideo(realVideo));
    }

    @Test
    void ledgerPersistsSanitizesNewlinesAndAvoidsClearBeforeLoadRace(@TempDir Path tempDir) {
        File storeDir = tempDir.resolve("vip-ledger").toFile();
        LocketVipStore.initDir(storeDir);

        LocketVipStore.setVip(null, "u1", "Lmao", true);
        assertTrue(LocketVipStore.isVipFast("u1"));

        // Newlines in momentUid are stripped so ledger stays single-line per entry.
        LocketVipStore.markSaved("m1\ninjected\r");
        LocketVipStore.markSaved("m2");
        LocketVipStore.flushIoForTest();

        // Reload from disk verifies both ledger and fast VIP cache.
        LocketVipStore.initDir(storeDir);
        assertTrue(LocketVipStore.isVipFast("u1"));
        assertEquals(2, LocketVipStore.getSavedVipCount());

        // Simulate clearVipSavedLedger() racing BEFORE initial ensureLoaded() reads disk.
        LocketVipStore.initDirLazy(storeDir);
        LocketVipStore.clearVipSavedLedger(null);
        // Subsequent read triggers ensureLoaded() — must NOT repopulate cleared ledger from disk!
        assertEquals(0, LocketVipStore.getSavedVipCount());
        // VIP friend list itself is still loaded from disk cleanly.
        assertTrue(LocketVipStore.isVip("u1"));
        assertTrue(LocketVipStore.isVipFast("u1"));

        LocketVipStore.flushIoForTest();
        LocketVipStore.initDir(storeDir);
        assertEquals(0, LocketVipStore.getSavedVipCount());
    }

    @Test
    void writeAtomicBytesOverwritesCleanlyRestoresBackupOnFailureAndLogsIoError(@TempDir Path tempDir)
            throws IOException {
        File dir = tempDir.resolve("atomic").toFile();
        assertTrue(dir.mkdirs());
        File target = new File(dir, "locket_vip_friends.json");
        File tmp = new File(dir, "locket_vip_friends.json.tmp");
        File bak = new File(dir, "locket_vip_friends.json.bak");

        // Initial write + clean overwrite leaves no .tmp or .bak behind.
        byte[] v1 = "{\"u1\":\"V1\"}".getBytes(StandardCharsets.UTF_8);
        byte[] v2 = "{\"u1\":\"V2\"}".getBytes(StandardCharsets.UTF_8);
        LocketVipStore.writeAtomicBytes(target, tmp.getName(), v1);
        assertArrayEquals(v1, Files.readAllBytes(target.toPath()));
        assertFalse(tmp.exists());
        assertFalse(bak.exists());

        // Overwrite existing target cleanly (no .tmp or .bak left behind).
        LocketVipStore.writeAtomicBytes(target, tmp.getName(), v2);
        assertArrayEquals(v2, Files.readAllBytes(target.toPath()));
        assertFalse(tmp.exists(), ".tmp must not remain after atomic overwrite");
        assertFalse(bak.exists(), ".bak must not remain after atomic overwrite");

        // Pre-existing stale .bak on fallback swap path is replaced and cleaned up on success.
        Files.write(bak.toPath(), "stale".getBytes(StandardCharsets.UTF_8));
        byte[] v2b = "{\"u1\":\"V2B\"}".getBytes(StandardCharsets.UTF_8);
        boolean[] failedFirstDirect = {false};
        LocketVipStore.writeAtomicBytes(target, tmp.getName(), v2b, (from, to) -> {
            if (!failedFirstDirect[0] && from.equals(tmp) && to.equals(target)) {
                failedFirstDirect[0] = true;
                return false;
            }
            return from.renameTo(to);
        });
        assertArrayEquals(v2b, Files.readAllBytes(target.toPath()));
        assertFalse(tmp.exists(), ".tmp must not remain after fallback swap");
        assertFalse(bak.exists(), ".bak must not remain after fallback swap");

        // When moving tmp -> target fails, target is backed up to .bak and restored cleanly.
        byte[] v3 = "{\"u1\":\"V3\"}".getBytes(StandardCharsets.UTF_8);
        LocketVipStore.writeAtomicBytes(target, tmp.getName(), v3, (from, to) -> {
            if (from.equals(tmp) && to.equals(target)) {
                return false;
            }
            return from.renameTo(to);
        });
        assertTrue(target.exists(), "Original target must be restored if tmp -> target rename fails");
        assertArrayEquals(v2b, Files.readAllBytes(target.toPath()),
                "Original target content must be preserved on rename failure");
        assertFalse(tmp.exists(), ".tmp must be deleted on rename failure");
        assertFalse(bak.exists(), ".bak must be restored back to target on rename failure");

        // IOException during write logs via LocketLogger.w and leaves target intact.
        LocketLogger.clear();
        File badTmpDir = new File(dir, "blocked.tmp");
        assertTrue(badTmpDir.mkdirs());
        LocketVipStore.writeAtomicBytes(target, badTmpDir.getName(), v3);
        assertArrayEquals(v2b, Files.readAllBytes(target.toPath()));
        assertTrue(LocketLogger.getLogText().contains("LocketVipStore"),
                "IOException during atomic write must be logged via LocketLogger.w");
    }

    private static void setPrefs(SharedPreferences prefs) throws Exception {
        ReflectField f = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        f.set(null, prefs);
    }
}
