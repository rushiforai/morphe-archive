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

import android.app.Activity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Shuffles the native History viewer through moments already present in its feed. */
final class LocketRandomMemory {
    private LocketRandomMemory() {}

    static void shuffle(Activity activity, Object viewer, LocketHistoryMoment current) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        Object pager = LocketHistoryDatePicker.observeViewer(viewer);
        String message;
        if (pager == null) {
            message = "locket.random_memory_failed";
        } else {
            int page = pickPage(LocketHistoryDatePicker.itemsFor(pager), current == null ? "" : current.uid,
                    ThreadLocalRandom.current());
            if (page >= 0 && LocketHistoryDatePicker.requestPage(pager, page)) return;
            message = page < 0 ? "locket.random_memory_empty" : "locket.random_memory_failed";
        }
        LocketUiKit.toast(activity, LocketStrings.t(message));
    }

    static int pickPage(List<?> items, String currentUid, Random random) {
        List<Integer> pages = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int page = 0;
        for (Object item : items) {
            LocketHistoryMoment moment = LocketHistoryBridge.extractMomentFromFeedItem(item);
            if (moment != null && !moment.uid.equals(currentUid) && seen.add(moment.uid)) {
                pages.add(page);
            }
            page++;
        }
        return pages.isEmpty() ? -1 : pages.get(random.nextInt(pages.size()));
    }
}
