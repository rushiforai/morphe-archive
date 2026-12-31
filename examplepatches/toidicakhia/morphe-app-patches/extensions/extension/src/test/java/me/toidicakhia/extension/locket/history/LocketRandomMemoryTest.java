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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import me.toidicakhia.extension.locket.history.LocketHistoryBridgeTest.FakePi7;
import me.toidicakhia.extension.locket.history.LocketHistoryBridgeTest.FakeWl7;
import me.toidicakhia.extension.locket.history.LocketHistoryDatePickerTest.Feed;
import me.toidicakhia.extension.locket.history.LocketHistoryDatePickerTest.Pager;
import me.toidicakhia.extension.locket.history.LocketHistoryDatePickerTest.Viewer;
import org.junit.jupiter.api.Test;

class LocketRandomMemoryTest {
    @Test
    void preservesNativePageIndicesAfterSkippingInterstitialsAndDuplicateMoments() {
        FakePi7 photo = moment("photo", false);
        List<?> feed = Arrays.asList("interstitial", photo, moment("current", false), null, photo,
                moment("", false), moment("video", true));

        assertEquals(1, LocketRandomMemory.pickPage(feed, "current", randomIndex(2, 0)));
        assertEquals(6, LocketRandomMemory.pickPage(feed, "current", randomIndex(2, 1)));
    }

    @Test
    void returnsNoPageWhenThereIsNoOtherMoment() {
        Random random = new Random(0);

        assertEquals(-1, LocketRandomMemory.pickPage(List.of(), "", random));
        assertEquals(-1, LocketRandomMemory.pickPage(List.of("interstitial"), "", random));
        assertEquals(-1, LocketRandomMemory.pickPage(List.of(moment("current", false)), "current", random));
    }

    @Test
    void canShuffleFromAnInterstitialWithNoCurrentMoment() {
        Pager pager = new Pager();
        LocketHistoryDatePicker.observeViewer(new Viewer(new Feed(List.of("interstitial", moment("video", true))),
                pager));

        int page = LocketRandomMemory.pickPage(LocketHistoryDatePicker.itemsFor(pager), "", randomIndex(1, 0));
        assertTrue(LocketHistoryDatePicker.requestPage(pager, page));
        assertEquals(1, pager.page);
    }

    private static Random randomIndex(int expectedBound, int index) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals(expectedBound, bound);
                return index;
            }
        };
    }

    private static FakePi7 moment(String uid, boolean video) {
        return new FakePi7(uid, new FakeWl7(uid, "author", "", "", 0, "Friend", false, video, ""));
    }
}
