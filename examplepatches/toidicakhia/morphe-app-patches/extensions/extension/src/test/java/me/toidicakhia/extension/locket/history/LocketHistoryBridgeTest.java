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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.friends.LocketFriendInfo;
import me.toidicakhia.extension.locket.privacy.LocketGhostMode;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketHistoryBridgeTest {

    @AfterEach
    void tearDown() throws Exception {
        LocketHistoryBridge.resetForTest();
        LocketSettings.unmarkApplied("historyBridge");
        LocketSettings.unmarkApplied("historySearchBookmarks");
        LocketSettings.unmarkApplied("vipAutoSave");
        setPrefs(null);
    }

    @Test
    void filterMatchesKeywordMediaTypeDateRangeAndBookmarks() {
        LocketHistoryMoment photo = new LocketHistoryMoment(
                "m1", "u1", "Lmao",
                "https://firebasestorage.googleapis.com/a.jpg", "",
                "Coffee run", "morning vibe", 1_700_000_000L, false, false);
        LocketHistoryMoment video = new LocketHistoryMoment(
                "m2", "u2", "Alex",
                "https://firebasestorage.googleapis.com/b.jpg",
                "https://firebasestorage.googleapis.com/b.mp4",
                "Beach day", "", 1_699_000_000L, false, true);

        LocketHistoryBridge.FilterState f1 = new LocketHistoryBridge.FilterState(
                "coffee", LocketHistoryBridge.MEDIA_PHOTOS, 0L, false);
        assertTrue(LocketHistoryBridge.matchesFilter(photo, f1, Collections.emptySet()));
        assertFalse(LocketHistoryBridge.matchesFilter(video, f1, Collections.emptySet()));

        LocketHistoryBridge.FilterState f2 = new LocketHistoryBridge.FilterState(
                "lmao", LocketHistoryBridge.MEDIA_ALL, 0L, false);
        assertTrue(LocketHistoryBridge.matchesFilter(photo, f2, Collections.emptySet()));
        assertFalse(LocketHistoryBridge.matchesFilter(video, f2, Collections.emptySet()));

        LocketHistoryBridge.FilterState fOverlay = new LocketHistoryBridge.FilterState(
                "morning", LocketHistoryBridge.MEDIA_ALL, 0L, false);
        assertTrue(LocketHistoryBridge.matchesFilter(photo, fOverlay, Collections.emptySet()));

        LocketHistoryBridge.FilterState fDate = new LocketHistoryBridge.FilterState(
                "", LocketHistoryBridge.MEDIA_ALL, 1_699_500_000L, false);
        assertTrue(LocketHistoryBridge.matchesFilter(photo, fDate, Collections.emptySet()));
        assertFalse(LocketHistoryBridge.matchesFilter(video, fDate, Collections.emptySet()));

        LocketHistoryBridge.FilterState f3 = new LocketHistoryBridge.FilterState(
                "", LocketHistoryBridge.MEDIA_ALL, 0L, true);
        assertTrue(LocketHistoryBridge.matchesFilter(video, f3, Collections.singleton("m2")));
        assertFalse(LocketHistoryBridge.matchesFilter(photo, f3, Collections.singleton("m2")));
    }

    @Test
    void normalizeRelativeDirAllowsCustomPicturesOrDcimSubfoldersAndBlocksTraversal() {
        assertEquals("Pictures/image/Lmao",
                LocketGallerySaver.normalizeRelativeDir("Pictures/image", "Lmao"));
        assertEquals("DCIM/Locket/Lmao",
                LocketGallerySaver.normalizeRelativeDir("DCIM/Locket", "Lmao"));
        assertEquals("Pictures/image/Lmao",
                LocketGallerySaver.normalizeRelativeDir("image", "Lmao"));
        assertEquals("DCIM/Locket/Lmao",
                LocketGallerySaver.normalizeRelativeDir("DCIM\\Locket/", "Lmao"));
        assertEquals("Pictures/Locket/Safe_Name",
                LocketGallerySaver.normalizeRelativeDir("../etc/passwd", "Safe/Name"));
        assertEquals("Pictures/Locket/Lmao",
                LocketGallerySaver.normalizeRelativeDir("/../Download", "Lmao"));
        assertEquals("Pictures/Locket/VIP",
                LocketGallerySaver.normalizeRelativeDir("", "VIP"));
        assertEquals("Pictures/Locket",
                LocketGallerySaver.normalizeRelativeDir("", null));
    }

    @Test
    void interceptFeedItemsPreservesUniqueKeysAndHandlesEmptyFilterResults() {
        LocketSettings.markApplied("historyBridge");
        LocketSettings.markApplied("historySearchBookmarks");

        FakeWl7 p1 = new FakeWl7("m1", "u1", "https://firebasestorage.googleapis.com/1.jpg",
                "Coffee", 1_700_000_000L, "Lmao", false, false, null);
        FakeWl7 p2 = new FakeWl7("m2", "u2", "https://firebasestorage.googleapis.com/2.jpg",
                "Sunset", 1_700_000_100L, "Alex", false, true,
                "https://firebasestorage.googleapis.com/2.mp4");
        FakePi7 i1 = new FakePi7("moment:m1", p1);
        FakePi7 i1Dup = new FakePi7("moment:m1", p1);
        FakePi7 i2 = new FakePi7("moment:m2", p2);
        FakeAdItem ad = new FakeAdItem("ad:1");

        // No filter: deduplicates duplicate keys and keeps items + indexes known friends.
        List<?> unfiltered = LocketHistoryBridge.interceptFeedItems(Arrays.asList(i1, i1Dup, i2, ad));
        assertEquals(3, unfiltered.size());
        Map<String, String> friends = LocketHistoryBridge.getKnownFriendsSnapshot();
        assertEquals("Lmao", friends.get("u1"));
        assertEquals("Alex", friends.get("u2"));

        // Active keyword filter drops non-matching photos AND interstitials.
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "coffee", LocketHistoryBridge.MEDIA_ALL, 0L, false));
        List<?> filtered = LocketHistoryBridge.interceptFeedItems(Arrays.asList(i1, i2, ad));
        assertEquals(1, filtered.size());
        assertEquals(i1, filtered.get(0));

        // Filter matching nothing returns an empty list cleanly (no crash / null).
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "nonexistent-xyz", LocketHistoryBridge.MEDIA_ALL, 0L, false));
        List<?> empty = LocketHistoryBridge.interceptFeedItems(Arrays.asList(i1, i2, ad));
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
    }

    @Test
    void momentWithoutSenderNameNeverReportsAnIdAsTheFriendName() {
        LocketSettings.markApplied("historyBridge");
        LocketSettings.markApplied("historySearchBookmarks");
        // The 2.6.2 feed builds HistoryPhoto with a null sender name.
        FakeWl7 photo = new FakeWl7("m9", "bridge-u9", "https://firebasestorage.googleapis.com/9.jpg",
                "", 1_700_000_000L, null, false, false, null);

        LocketHistoryBridge.interceptGridPhotos(Collections.singletonList(photo));
        assertEquals("", LocketHistoryBridge.resolveKnownFriendName("bridge-u9"));
        assertTrue(LocketHistoryBridge.getKnownFriendsSnapshot().containsKey("bridge-u9"));
        assertEquals("friend", LocketVipStore.resolveFriendDisplayName("bridge-u9", ""));

        LocketFriendInfo.recordUser(new FakeUser("bridge-u9", "Alex", "Doe"));
        assertEquals("Alex Doe", LocketHistoryBridge.resolveKnownFriendName("bridge-u9"));
        assertEquals("Alex Doe", LocketVipStore.resolveFriendDisplayName("bridge-u9", ""));
        assertEquals("Alex Doe", LocketHistoryBridge.extractMomentFromWl7(photo).resolvedDisplayName());
    }

    @Test
    void interceptGridPhotosFiltersWl7Directly() {
        LocketSettings.markApplied("historyBridge");
        LocketSettings.markApplied("historySearchBookmarks");

        FakeWl7 p1 = new FakeWl7("m1", "u1", "https://firebasestorage.googleapis.com/1.jpg",
                "Coffee", 1_700_000_000L, "Lmao", false, false, null);
        FakeWl7 p2 = new FakeWl7("m2", "u2", "https://firebasestorage.googleapis.com/2.jpg",
                "Beach", 1_700_000_100L, "Alex", false, true,
                "https://firebasestorage.googleapis.com/2.mp4");

        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "", LocketHistoryBridge.MEDIA_VIDEOS, 0L, false));
        List<?> grid = LocketHistoryBridge.interceptGridPhotos(Arrays.asList(p1, p2));
        assertEquals(1, grid.size());
        assertEquals(p2, grid.get(0));
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());

        LocketHistoryBridge.onCameraViewfinderVisible();
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
    }

    @Test
    void sanitizeSegmentDoesNotSplitUtf16SurrogatePairAtMaxLen() {
        // 47 ASCII chars + 1 surrogate-pair emoji (2 UTF-16 chars) -> 49 chars; must drop dangling high surrogate.
        String input = "a".repeat(47) + "\uD83D\uDE00";
        String sanitized = LocketGallerySaver.sanitizeSingleSegment(input);
        assertEquals(47, sanitized.length());
        assertFalse(Character.isHighSurrogate(sanitized.charAt(sanitized.length() - 1)));
    }

    @Test
    void extractOverlayTextReadsCachedAndSuperclassFields() {
        FakeH4aSub h4a = new FakeH4aSub("Tokyo", "22C", "Sunny", "Shibuya");
        FakeWyd wyd = new FakeWyd(h4a);
        FakeWl7WithOverlay wl7 = new FakeWl7WithOverlay(
                "m9", "u9", "https://firebasestorage.googleapis.com/9.jpg",
                "Trip", 1_700_000_500L, "Mina", false, false, null, wyd);

        LocketHistoryMoment moment = LocketHistoryBridge.extractMomentFromWl7(wl7);
        assertNotNull(moment);
        assertEquals("Tokyo 22C Sunny Shibuya", moment.overlayText);
        // Second call exercises cached reflection accessors.
        assertEquals("Tokyo 22C Sunny Shibuya", LocketHistoryBridge.extractOverlayText(wyd));
        assertEquals("", LocketHistoryBridge.extractOverlayText(null));
    }

    @Test
    void interceptGridPhotosClearsCurrentMomentAndDropsUnextractedWhenFiltering() {
        LocketSettings.markApplied("historyBridge");
        LocketSettings.markApplied("historySearchBookmarks");

        FakeWl7 p1 = new FakeWl7("m1", "u1", "https://firebasestorage.googleapis.com/1.jpg",
                "Coffee", 1_700_000_000L, "Lmao", false, false, null);
        FakeWl7 p2 = new FakeWl7("m2", "u2", "https://firebasestorage.googleapis.com/2.jpg",
                "Beach", 1_700_000_100L, "Alex", false, true,
                "https://firebasestorage.googleapis.com/2.mp4");
        Object unextracted = new Object();

        // Simulate viewing a single moment first.
        LocketHistoryBridge.onActiveMomentComposed(p1, true);
        assertNotNull(LocketHistoryBridge.getCurrentMoment());
        assertEquals("m1", LocketHistoryBridge.getCurrentMoment().uid);

        // Entering Grid must clear currentMoment and drop unextracted items while filtering.
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "coffee", LocketHistoryBridge.MEDIA_ALL, 0L, false));
        List<?> filtered = LocketHistoryBridge.interceptGridPhotos(Arrays.asList(p1, p2, unextracted));
        assertNull(LocketHistoryBridge.getCurrentMoment());
        assertEquals(1, filtered.size());
        assertEquals(p1, filtered.get(0));

        // Empty filtered History view (wl7Moment == null, historyVisible == true) stays on History.
        LocketHistoryBridge.onActiveMomentComposed(null, true);
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());
        assertNull(LocketHistoryBridge.getCurrentMoment());

        // Explicitly leaving History (historyVisible == false) clears historyVisibleFlag.
        LocketHistoryBridge.onActiveMomentComposed(null, false);
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());

        // clearHistoryVisible() clears flag explicitly.
        LocketHistoryBridge.onActiveMomentComposed(p1, true);
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());
        LocketHistoryBridge.clearHistoryVisible();
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
    }

    @Test
    void clearHistoryVisibleAndPagerSettleNotifyListenersOnlyOnTransitions() {
        AtomicInteger notifications = new AtomicInteger();
        LocketHistoryBridge.addChangeListener(notifications::incrementAndGet);

        // Clearing while already false is a no-op (no listener spam).
        LocketHistoryBridge.clearHistoryVisible();
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(0, notifications.get());

        // Enter empty filtered History (wl7Moment == null, historyVisible == true) -> notifies once.
        LocketHistoryBridge.onActiveMomentComposed(null, true);
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(1, notifications.get());

        // Settling on History (h=1, v=1) keeps flag true without spurious notifications.
        LocketHistoryBridge.onHomePagerSettled(1, 1);
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(1, notifications.get());

        // Returning to Camera (h=1, v=0) clears historyVisibleFlag and notifies listeners (e.g. LocketDraftOverlay).
        LocketHistoryBridge.onHomePagerSettled(1, 0);
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(2, notifications.get());

        // Repeated Camera settle is a no-op.
        LocketHistoryBridge.onHomePagerSettled(1, 0);
        assertEquals(2, notifications.get());

        // Settling directly onto History (h=1, v=1) marks active and notifies.
        LocketHistoryBridge.onHomePagerSettled(1, 1);
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(3, notifications.get());

        // Settling onto Chat (h=2, v=1) clears historyVisibleFlag and notifies.
        LocketHistoryBridge.onHomePagerSettled(2, 1);
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(4, notifications.get());

        // Settling onto Profile (h=0, v=1) from History clears historyVisibleFlag and notifies.
        LocketHistoryBridge.onActiveMomentComposed(null, true);
        assertEquals(5, notifications.get());
        LocketHistoryBridge.onHomePagerSettled(0, 1);
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(6, notifications.get());

        // Camera focus callback clears historyVisibleFlag and notifies on transition.
        LocketHistoryBridge.onActiveMomentComposed(null, true);
        assertEquals(7, notifications.get());
        LocketHistoryBridge.onCameraViewfinderVisible();
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
        assertEquals(8, notifications.get());
        LocketHistoryBridge.onCameraViewfinderVisible();
        assertEquals(8, notifications.get());
    }

    @Test
    void captureActiveChatClearsHistoryVisibleFlagImmediately() {
        AtomicInteger notifications = new AtomicInteger();
        LocketHistoryBridge.addChangeListener(notifications::incrementAndGet);

        LocketHistoryBridge.onActiveMomentComposed(null, true);
        assertTrue(LocketHistoryBridge.isHistoryScreenActive());
        int beforeChat = notifications.get();

        FakeChatViewModel chatVm = new FakeChatViewModel("conv-123");
        try {
            LocketGhostMode.captureActiveChat(chatVm);
            assertFalse(LocketHistoryBridge.isHistoryScreenActive());
            assertTrue(LocketGhostMode.hasActiveChat());
            assertEquals("conv-123", LocketGhostMode.getActiveConversationId());
            assertEquals(beforeChat + 1, notifications.get());
        } finally {
            LocketGhostMode.clearActiveChat(chatVm);
        }
    }

    @Test
    void isHistoryFilterActiveRespectsFeatureGateFilterStateAndPausedFlag() throws Exception {
        // Not applied yet -> false even with an active filter.
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "", LocketHistoryBridge.MEDIA_ALL, 0L, true));
        assertFalse(LocketHistoryBridge.isHistoryFilterActive());

        // Applied with default enabled preference + active bookmark filter -> true.
        LocketSettings.markApplied("historySearchBookmarks");
        assertTrue(LocketHistoryBridge.isHistoryFilterActive());

        // Active search filter -> true.
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "coffee", LocketHistoryBridge.MEDIA_ALL, 0L, false));
        assertTrue(LocketHistoryBridge.isHistoryFilterActive());

        // Empty filter -> false.
        LocketHistoryBridge.setFilter(LocketHistoryBridge.EMPTY_FILTER);
        assertFalse(LocketHistoryBridge.isHistoryFilterActive());

        // Re-enable filter, then pause hooks -> false.
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "", LocketHistoryBridge.MEDIA_PHOTOS, 0L, false));
        assertTrue(LocketHistoryBridge.isHistoryFilterActive());
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        setPrefs(prefs);
        assertFalse(LocketHistoryBridge.isHistoryFilterActive());

        // Unpause, disable HISTORY_SEARCH_BOOKMARKS preference -> false.
        prefs.edit()
                .putBoolean(LocketSettings.PAUSED.key(), false)
                .putBoolean(LocketSettings.HISTORY_SEARCH_BOOKMARKS.key(), false)
                .apply();
        assertFalse(LocketHistoryBridge.isHistoryFilterActive());
    }

    @Test
    void pausedSettingSkipsAllBridgeInterceptionAndStateUpdates() throws Exception {
        LocketSettings.markApplied("historyBridge");
        LocketSettings.markApplied("historySearchBookmarks");
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        setPrefs(prefs);

        FakeWl7 p1 = new FakeWl7("m1", "u1", "https://firebasestorage.googleapis.com/1.jpg",
                "Coffee", 1_700_000_000L, "Lmao", false, false, null);
        FakePi7 item = new FakePi7("moment:m1", p1);
        LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                "nonexistent", LocketHistoryBridge.MEDIA_ALL, 0L, false));

        List<?> rawFeed = Collections.singletonList(item);
        assertSame(rawFeed, LocketHistoryBridge.interceptFeedItems(rawFeed));

        List<?> rawGrid = Collections.singletonList(p1);
        assertSame(rawGrid, LocketHistoryBridge.interceptGridPhotos(rawGrid));
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());

        LocketHistoryBridge.onActiveMomentComposed(p1, true);
        assertFalse(LocketHistoryBridge.isHistoryScreenActive());
        assertNull(LocketHistoryBridge.getCurrentMoment());
    }

    @Test
    void bookmarkedFilterUsesLockFreeFastSnapshotWithoutBlockingOnIoLock(@TempDir Path tempDir)
            throws Exception {
        File storeDir = tempDir.resolve("bookmarks").toFile();
        LocketBookmarksStore.initDir(storeDir);
        try {
            assertTrue(LocketBookmarksStore.getBookmarkedUidsFastSnapshot().isEmpty());

            LocketHistoryMoment m1 = new LocketHistoryMoment(
                    "m1", "u1", "Lmao",
                    "https://firebasestorage.googleapis.com/1.jpg", "",
                    "Coffee", "", 1_700_000_000L, false, false);
            assertTrue(LocketBookmarksStore.toggleBookmark(null, m1));
            LocketBookmarksStore.flushIoForTest();

            LocketSettings.markApplied("historyBridge");
            LocketSettings.markApplied("historySearchBookmarks");
            LocketHistoryBridge.setFilter(new LocketHistoryBridge.FilterState(
                    "", LocketHistoryBridge.MEDIA_ALL, 0L, true));

            ReflectField ioLockField = Reflect.declaredField(LocketBookmarksStore.class, "IO_LOCK");
            Object ioLock = ioLockField.get(null);

            ReflectField lockField = Reflect.declaredField(LocketBookmarksStore.class, "LOCK");
            Object lock = lockField.get(null);

            CountDownLatch locksHeld = new CountDownLatch(1);
            CountDownLatch releaseLocks = new CountDownLatch(1);
            Thread blocker = new Thread(() -> {
                synchronized (ioLock) {
                    synchronized (lock) {
                        locksHeld.countDown();
                        try {
                            releaseLocks.await(5L, TimeUnit.SECONDS);
                        } catch (InterruptedException ignored) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }, "BookmarksLockBlocker");
            blocker.setDaemon(true);
            blocker.start();
            assertTrue(locksHeld.await(2L, TimeUnit.SECONDS));

            try {
                Set<String> fast = LocketBookmarksStore.getBookmarkedUidsFastSnapshot();
                assertEquals(Collections.singleton("m1"), fast);

                FakeWl7 p1 = new FakeWl7("m1", "u1", "https://firebasestorage.googleapis.com/1.jpg",
                        "Coffee", 1_700_000_000L, "Lmao", false, false, null);
                FakeWl7 p2 = new FakeWl7("m2", "u2", "https://firebasestorage.googleapis.com/2.jpg",
                        "Sunset", 1_700_000_100L, "Alex", false, false, null);
                FakePi7 i1 = new FakePi7("moment:m1", p1);
                FakePi7 i2 = new FakePi7("moment:m2", p2);

                List<?> feed = LocketHistoryBridge.interceptFeedItems(Arrays.asList(i1, i2));
                assertEquals(1, feed.size());
                assertEquals(i1, feed.get(0));

                List<?> grid = LocketHistoryBridge.interceptGridPhotos(Arrays.asList(p1, p2));
                assertEquals(1, grid.size());
                assertEquals(p1, grid.get(0));
            } finally {
                releaseLocks.countDown();
                blocker.join(2_000L);
            }
        } finally {
            LocketBookmarksStore.initDir(null);
        }
    }

    private static void setPrefs(SharedPreferences prefs) throws Exception {
        ReflectField f = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        f.set(null, prefs);
    }

    public static class FakeH4aBase {
        private final String b;
        private final String f;

        FakeH4aBase(String b, String f) {
            this.b = b;
            this.f = f;
        }
    }

    public static final class FakeH4aSub extends FakeH4aBase {
        private final String i;
        private final String l;

        FakeH4aSub(String b, String f, String i, String l) {
            super(b, f);
            this.i = i;
            this.l = l;
        }
    }

    public static final class FakeWyd {
        public final Object b;

        FakeWyd(Object h4a) {
            this.b = h4a;
        }
    }

    public static final class FakeWl7WithOverlay extends FakeWl7 {
        public final Object p;

        FakeWl7WithOverlay(String uid, String authorUid, String thumbUrl, String caption,
                long dateSeconds, String senderName, boolean isOwn, boolean isVideo,
                String videoUrl, Object overlay) {
            super(uid, authorUid, thumbUrl, caption, dateSeconds, senderName, isOwn, isVideo, videoUrl);
            this.p = overlay;
        }
    }

    public static final class FakeChatViewModel {
        public final String b;

        FakeChatViewModel(String conversationId) {
            this.b = conversationId;
        }
    }

    public static final class FakePi7 {
        public final String a;
        public final FakeWl7 b;

        FakePi7(String key, FakeWl7 photo) {
            this.a = key;
            this.b = photo;
        }

        public String a() {
            return a;
        }
    }

    public static final class FakeAdItem {
        public final String a;

        FakeAdItem(String key) {
            this.a = key;
        }

        public String a() {
            return a;
        }
    }

    public static class FakeWl7 {
        public final String a;
        public final String b;
        public final String c;
        public final String d;
        public final long e;
        public final String g;
        public final String h;
        public final boolean i;
        public final boolean j;
        public final String n;

        FakeWl7(String uid, String authorUid, String thumbUrl, String caption,
                long dateSeconds, String senderName, boolean isOwn, boolean isVideo,
                String videoUrl) {
            this.a = uid;
            this.b = authorUid;
            this.c = thumbUrl;
            this.d = caption;
            this.e = dateSeconds;
            // 2.6.2 hm7: g repeats the moment identity, h is the sender name.
            this.g = uid;
            this.h = senderName;
            this.i = isOwn;
            this.j = isVideo;
            this.n = videoUrl;
        }
    }

    /** Mirrors stock {@code ad5} (FetchedUser): a uid, b first name, c last name. */
    public static final class FakeUser {
        public final String a;
        public String b;
        public String c;

        FakeUser(String uid, String first, String last) {
            this.a = uid;
            this.b = first;
            this.c = last;
        }
    }
}
