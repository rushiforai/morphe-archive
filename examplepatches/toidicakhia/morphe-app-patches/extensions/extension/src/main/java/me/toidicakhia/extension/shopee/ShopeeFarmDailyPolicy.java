/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh).
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Calendar-day attempts and configurable due times always use Vietnam time (UTC+7). */
public final class ShopeeFarmDailyPolicy {
    public static final TimeZone ZONE = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    private ShopeeFarmDailyPolicy() {
    }

    public static String day(long now) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        format.setTimeZone(ZONE);
        return format.format(new Date(now));
    }

    public static boolean due(long now, String lastAttempt) {
        return due(now, lastAttempt, 9, 0);
    }

    public static boolean due(long now, String lastAttempt, int hour, int minute) {
        if (!isValidTime(hour, minute)) return false;
        Calendar calendar = Calendar.getInstance(ZONE);
        calendar.setTimeInMillis(now);
        int currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
        return currentMinutes >= hour * 60 + minute && !day(now).equals(lastAttempt);
    }

    public static long next(long now) {
        return next(now, 9, 0);
    }

    public static long next(long now, int hour, int minute) {
        if (!isValidTime(hour, minute)) {
            throw new IllegalArgumentException("Invalid daily time");
        }
        Calendar calendar = Calendar.getInstance(ZONE);
        calendar.setTimeInMillis(now);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        if (calendar.getTimeInMillis() <= now) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        return calendar.getTimeInMillis();
    }

    private static boolean isValidTime(int hour, int minute) {
        return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
    }
}
