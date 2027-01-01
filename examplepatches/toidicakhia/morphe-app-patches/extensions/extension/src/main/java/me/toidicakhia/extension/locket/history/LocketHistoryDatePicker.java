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
import android.app.DatePickerDialog;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/** Drives the native History viewer pager from a local calendar date. */
final class LocketHistoryDatePicker {
    private static final String TAG = "LocketHistoryDatePicker";
    private static final Map<Object, List<?>> PAGER_ITEMS = new WeakHashMap<>();

    private LocketHistoryDatePicker() {}

    // The main-thread History composition supplies the exact native list, including interstitials.
    // Keep its latest value per pager so a reload while the picker is open cannot leave stale indices.
    static Object observeViewer(Object viewer) {
        try {
            Class<?> type = viewer.getClass();
            ReflectField feedField = Reflect.field(type, "b");
            Object pager = Reflect.field(type, "c").get(viewer);
            Object feed = feedField.get(viewer);
            PAGER_ITEMS.put(pager, (List<?>) Reflect.field(feedField.getType(), "a").get(feed));
            return pager;
        } catch (Throwable e) {
            LocketLogger.w(TAG, "Could not read the History pager", e);
            return null;
        }
    }

    static void show(Activity activity, Object pager, Runnable onJumped) {
        if (!LocketUiKit.isActivityAlive(activity) || !isEnabled()) {
            return;
        }

        ZoneId zone = ZoneId.systemDefault();
        long oldest = Long.MAX_VALUE;
        long newest = 0L;
        for (Object item : itemsFor(pager)) {
            long seconds = timestamp(item);
            if (seconds > 0) {
                oldest = Math.min(oldest, seconds);
                newest = Math.max(newest, seconds);
            }
        }
        if (newest == 0) {
            toast(activity, "locket.history_jump_no_moments");
            return;
        }

        LocketHistoryMoment current = LocketHistoryBridge.getCurrentMoment();
        long initial = current != null && current.dateSeconds > 0 ? current.dateSeconds : newest;
        LocalDate initialDate = localDate(Math.max(oldest, Math.min(newest, initial)), zone);
        try {
            DatePickerDialog picker = new DatePickerDialog(activity, android.R.style.Theme_Material_Dialog_Alert,
                    (view, year, month, day) -> {
                        if (!isEnabled() || !LocketUiKit.isActivityAlive(activity)) {
                            return;
                        }
                        int page = findPage(itemsFor(pager), LocalDate.of(year, month + 1, day), zone);
                        if (page < 0) {
                            toast(activity, "locket.history_jump_no_moments");
                        } else if (requestPage(pager, page)) {
                            onJumped.run();
                        } else {
                            toast(activity, "locket.history_jump_failed");
                        }
                    },
                    initialDate.getYear(), initialDate.getMonthValue() - 1, initialDate.getDayOfMonth());
            picker.setTitle(LocketStrings.t("locket.jump_to_date"));
            picker.getDatePicker().setMinDate(localDate(oldest, zone).atStartOfDay(zone).toInstant().toEpochMilli());
            picker.getDatePicker().setMaxDate(localDate(newest, zone).atStartOfDay(zone).toInstant().toEpochMilli());
            LocketUiKit.showIfAlive(activity, picker);
        } catch (RuntimeException e) {
            LocketLogger.w(TAG, "Could not show the History date picker", e);
            toast(activity, "locket.history_jump_failed");
        }
    }

    /** Selects the closest local calendar day, preferring the earlier day on a tie. */
    static int findPage(List<?> items, LocalDate date, ZoneId zone) {
        long targetDay = date.toEpochDay();
        long bestDistance = Long.MAX_VALUE;
        long bestDay = Long.MAX_VALUE;
        long bestSeconds = 0L;
        int bestPage = -1;
        int page = 0;
        for (Object item : items) {
            long seconds = timestamp(item);
            if (seconds > 0) {
                long day = localDate(seconds, zone).toEpochDay();
                long distance = Math.abs(day - targetDay);
                if (distance < bestDistance || (distance == bestDistance
                        && (day < bestDay || (day == bestDay && seconds > bestSeconds)))) {
                    bestDistance = distance;
                    bestDay = day;
                    bestSeconds = seconds;
                    bestPage = page;
                }
            }
            page++;
        }
        return bestPage;
    }

    static List<?> itemsFor(Object pager) {
        return PAGER_ITEMS.getOrDefault(pager, Collections.emptyList());
    }

    static boolean requestPage(Object pager, int page) {
        try {
            // Locket 2.6.2: Lf44 extends Lg4b, whose static s(pager, page)
            // implements Compose's requestScrollToPage with offset zero.
            Class<?> state = pager.getClass().getSuperclass();
            ReflectMethod request = Reflect.method(state, "s", state, int.class);
            request.invoke(null, pager, page);
            return true;
        } catch (Throwable e) {
            LocketLogger.w(TAG, "Could not jump to the History page", e);
            return false;
        }
    }

    private static boolean isEnabled() {
        return LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive() && LocketSettings.QUICK_ACTION_PILL.isActive();
    }

    private static long timestamp(Object item) {
        LocketHistoryMoment moment = LocketHistoryBridge.extractMomentFromFeedItem(item);
        return moment != null && moment.dateSeconds <= Long.MAX_VALUE / 1000L ? moment.dateSeconds : 0L;
    }

    private static LocalDate localDate(long seconds, ZoneId zone) {
        return Instant.ofEpochSecond(seconds).atZone(zone).toLocalDate();
    }

    private static void toast(Activity activity, String key) {
        LocketUiKit.toast(activity, LocketStrings.t(key));
    }
}
