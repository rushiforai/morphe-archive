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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketBookmarksStoreTest {

    @AfterEach
    void tearDown() {
        LocketBookmarksStore.initDir(null);
        LocketHistoryBridge.resetForTest();
        LocketHistoryFilterDialog.clearAllForTest();
    }

    @Test
    void toggleBookmarkPersistsAndRemovesWithPathConfinement(@TempDir Path tempDir) {
        File tmpDir = tempDir.resolve("bookmarks-test").toFile();
        LocketBookmarksStore.initDir(tmpDir);

        LocketHistoryMoment m = new LocketHistoryMoment(
                "m1",
                "u1",
                "Lmao",
                "https://firebasestorage.googleapis.com/a.jpg",
                "",
                "hello",
                "",
                1_700_000_000L,
                false,
                false);

        assertTrue(LocketBookmarksStore.toggleBookmark(null, m));
        assertTrue(LocketBookmarksStore.isBookmarkedFast("m1"));
        assertEquals(1, LocketBookmarksStore.getCount(null));
        Set<String> uids = LocketBookmarksStore.getBookmarkedUidsFastSnapshot();
        assertTrue(uids.contains("m1"));

        // Verify reload from disk persists entry cleanly.
        LocketBookmarksStore.flushIoForTest();
        LocketBookmarksStore.initDir(tmpDir);
        assertTrue(LocketBookmarksStore.isBookmarkedFast("m1"));
        List<LocketBookmarksStore.BookmarkEntry> list = LocketBookmarksStore.listBookmarks(null);
        assertEquals(1, list.size());
        assertEquals("m1", list.get(0).canonicalUid);
        assertEquals("Lmao", list.get(0).senderName);
        assertEquals("hello", list.get(0).caption);

        // Toggle off removes it.
        assertFalse(LocketBookmarksStore.toggleBookmark(null, m));
        assertFalse(LocketBookmarksStore.isBookmarkedFast("m1"));
        assertEquals(0, LocketBookmarksStore.getCount(null));

        // Path confinement rejects traversal and sibling prefix escapes.
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(new File(tmpDir, "../escape.jpg"), tmpDir));
        assertFalse(LocketBookmarksStore.isPathConfinedToDir(new File(tmpDir.getParentFile(), "bookmarks-test-evil/x.jpg"), tmpDir));
        assertTrue(LocketBookmarksStore.isPathConfinedToDir(new File(tmpDir, "media/m1.jpg"), tmpDir));
    }

    @Test
    void historyFilterDialogModeTogglesAndSummary() {
        assertEquals("All moments", LocketHistoryFilterDialog.getActiveFilterSummary());
        assertTrue(LocketHistoryFilterDialog.toggleBookmarksFeedMode());
        assertTrue(LocketHistoryBridge.getFilter().bookmarkedOnly);
        assertEquals("Bookmarked", LocketHistoryFilterDialog.getActiveFilterSummary());

        LocketHistoryFilterDialog.applyFilter("coffee", LocketHistoryFilterDialog.MEDIA_PHOTO,
                LocketHistoryFilterDialog.RANGE_7D, true);
        assertEquals("\"coffee\" · Photos · 7 days · Bookmarked", LocketHistoryFilterDialog.getActiveFilterSummary());

        LocketHistoryFilterDialog.clearSearchMode();
        assertEquals("Bookmarked", LocketHistoryFilterDialog.getActiveFilterSummary());
        assertFalse(LocketHistoryFilterDialog.toggleBookmarksFeedMode());
        assertEquals("All moments", LocketHistoryFilterDialog.getActiveFilterSummary());
    }

    @Test
    void sanitizeFileStemAppendsHashToPreventCollisions() {
        String s1 = LocketBookmarksStore.sanitizeFileStem("a/b");
        String s2 = LocketBookmarksStore.sanitizeFileStem("a:b");
        assertNotEquals(s1, s2);
        assertFalse(s1.contains("/"));
        assertFalse(s2.contains(":"));

        String prefix = "x".repeat(70);
        assertNotEquals(LocketBookmarksStore.sanitizeFileStem(prefix + "1"),
                LocketBookmarksStore.sanitizeFileStem(prefix + "2"));
        // Deterministic across repeated calls.
        assertEquals(s1, LocketBookmarksStore.sanitizeFileStem("a/b"));
    }

    @Test
    void removeBookmarkUpdatesFastCacheAndPersistsDeletion(@TempDir Path tempDir) {
        File tmpDir = tempDir.resolve("bookmarks-remove").toFile();
        LocketBookmarksStore.initDir(tmpDir);

        LocketHistoryMoment m = new LocketHistoryMoment(
                "m42",
                "u1",
                "Lmao",
                "https://firebasestorage.googleapis.com/42.jpg",
                "",
                "sunset",
                "",
                1_700_000_000L,
                false,
                false);

        assertTrue(LocketBookmarksStore.toggleBookmark(null, m));
        assertTrue(LocketBookmarksStore.isBookmarkedFast("m42"));
        assertEquals(1, LocketBookmarksStore.getCountFast());
        assertFalse(LocketBookmarksStore.removeBookmark(null, "unknown-uid"));
        assertEquals(1, LocketBookmarksStore.getCountFast());
        assertTrue(LocketBookmarksStore.removeBookmark(null, "m42"));
        assertFalse(LocketBookmarksStore.isBookmarkedFast("m42"));
        assertEquals(0, LocketBookmarksStore.getCountFast());
        assertEquals(0, LocketBookmarksStore.getCount(null));

        LocketBookmarksStore.flushIoForTest();
        LocketBookmarksStore.initDir(tmpDir);
        assertFalse(LocketBookmarksStore.isBookmarkedFast("m42"));
        assertEquals(0, LocketBookmarksStore.getCountFast());
        assertEquals(0, LocketBookmarksStore.getCount(null));
    }

    @Test
    void getCountFastTracksAdditionsReloadsAndRemovalsWithoutBlocking(@TempDir Path tempDir) {
        File tmpDir = tempDir.resolve("bookmarks-fast-count").toFile();
        LocketBookmarksStore.initDir(tmpDir);
        assertEquals(0, LocketBookmarksStore.getCountFast());

        LocketHistoryMoment m1 = new LocketHistoryMoment(
                "bm-1",
                "u1",
                "Lmao",
                "https://firebasestorage.googleapis.com/1.jpg",
                "",
                "first",
                "",
                1_700_000_000L,
                false,
                false);
        LocketHistoryMoment m2 = new LocketHistoryMoment(
                "bm-2",
                "u2",
                "Alex",
                "https://firebasestorage.googleapis.com/2.jpg",
                "",
                "second",
                "",
                1_700_000_100L,
                false,
                false);

        assertTrue(LocketBookmarksStore.toggleBookmark(null, m1));
        assertEquals(1, LocketBookmarksStore.getCountFast());
        assertTrue(LocketBookmarksStore.toggleBookmark(null, m2));
        assertEquals(2, LocketBookmarksStore.getCountFast());

        // Reload from disk repopulates BOOKMARKED_FAST_SET cleanly.
        LocketBookmarksStore.flushIoForTest();
        LocketBookmarksStore.initDir(tmpDir);
        assertEquals(2, LocketBookmarksStore.getCountFast());

        assertFalse(LocketBookmarksStore.toggleBookmark(null, m1));
        assertEquals(1, LocketBookmarksStore.getCountFast());
        assertTrue(LocketBookmarksStore.removeBookmark(null, "bm-2"));
        assertEquals(0, LocketBookmarksStore.getCountFast());
    }
}
