/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class LocketHistoryDatePickerTest {
    @Test
    void matchingDayUsesDeviceZoneAndKeepsNativePageIndices() {
        List<?> items = List.of(
                item("2026-03-09T20:00:00Z"),
                new Object(),
                item("2026-03-09T06:30:00Z"),
                item("2026-03-09T05:00:00Z"));
        LocalDate date = LocalDate.of(2026, 3, 8);

        assertEquals(2, LocketHistoryDatePicker.findPage(items, date, ZoneId.of("America/Los_Angeles")));
        assertEquals(0, LocketHistoryDatePicker.findPage(items, date, ZoneOffset.UTC));
    }

    @Test
    void aGapUsesTheNearestDayAndPrefersEarlierOnATie() {
        List<?> items = List.of(item("2026-06-14T00:00:00Z"), item("2026-06-10T23:59:59Z"));

        assertEquals(0, LocketHistoryDatePicker.findPage(items, LocalDate.of(2026, 6, 13), ZoneOffset.UTC));
        assertEquals(1, LocketHistoryDatePicker.findPage(items, LocalDate.of(2026, 6, 12), ZoneOffset.UTC));
    }

    @Test
    void canJumpBeyondTheBridgeSnapshotLimit() {
        List<Object> items = new ArrayList<>(Collections.nCopies(501, item("2026-06-14T00:00:00Z")));
        items.add(item("2026-05-10T12:00:00Z"));

        assertEquals(501, LocketHistoryDatePicker.findPage(items, LocalDate.of(2026, 5, 10), ZoneOffset.UTC));
    }

    @Test
    void ignoresNonMomentsAndInvalidTimestamps() {
        List<?> items = List.of(new Object(), new FeedItem(new Photo(0)), new FeedItem(new Photo(Long.MAX_VALUE)));
        assertEquals(-1, LocketHistoryDatePicker.findPage(items, LocalDate.of(2026, 6, 12), ZoneOffset.UTC));
        assertEquals(-1, LocketHistoryDatePicker.findPage(List.of(), LocalDate.of(2026, 6, 12), ZoneOffset.UTC));
    }

    @Test
    void resolvesLatestNativeFeedForTheSamePagerAndRequestsItsPage() {
        Pager pager = new Pager();
        List<?> initial = List.of(item("2026-06-10T12:00:00Z"));
        List<?> updated = List.of(new Object(), item("2026-06-10T12:00:00Z"));

        assertSame(pager, LocketHistoryDatePicker.observeViewer(new Viewer(new Feed(initial), pager)));
        assertSame(initial, LocketHistoryDatePicker.itemsFor(pager));
        LocketHistoryDatePicker.observeViewer(new Viewer(new Feed(updated), pager));
        LocketHistoryDatePicker.observeViewer(new Viewer(new Feed(initial), new Pager()));

        int page = LocketHistoryDatePicker.findPage(
                LocketHistoryDatePicker.itemsFor(pager), LocalDate.of(2026, 6, 10), ZoneOffset.UTC);
        assertTrue(LocketHistoryDatePicker.requestPage(pager, page));
        assertEquals(1, pager.page);
    }

    private static FeedItem item(String instant) {
        return new FeedItem(new Photo(Instant.parse(instant).getEpochSecond()));
    }

    public static final class FeedItem {
        public final Photo b;

        FeedItem(Photo photo) {
            b = photo;
        }
    }

    public static final class Photo {
        public final String a = "moment";
        public final long e;

        Photo(long seconds) {
            e = seconds;
        }
    }

    public static final class Viewer {
        public final Feed b;
        public final Pager c;

        Viewer(Feed feed, Pager pager) {
            b = feed;
            c = pager;
        }
    }

    public static final class Feed {
        public final List<?> a;

        Feed(List<?> items) {
            a = items;
        }
    }

    public static final class Pager extends PagerState {}

    public static class PagerState {
        int page = -1;

        public static void s(PagerState state, int page) {
            state.page = page;
        }
    }
}
