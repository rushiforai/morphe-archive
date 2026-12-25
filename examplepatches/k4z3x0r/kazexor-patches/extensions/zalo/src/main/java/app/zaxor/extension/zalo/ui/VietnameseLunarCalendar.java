/*
 * Portions derived from https://github.com/MrZen287/zensetting-patches (GPL-3.0).
 * Modified by https://github.com/k4z3x0r/kazexor-patches on 2026-12-10 and later.
 * Upstream comparison: 59664c4cf172b0c0a1c2979282a7f3743f675703.
 * Astronomical algorithm credited to Ho Ngoc Duc and Jean Meeus.
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.zaxor.extension.zalo.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;
import java.util.TimeZone;

import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Offline Vietnamese Lunar Calendar (Âm lịch Việt Nam, UTC+7) using the standard Ho Ngoc Duc /
 * Jean Meeus astronomical algorithm, paired with an interactive Liquid Glass monthly calendar modal.
 */
public final class VietnameseLunarCalendar {
    public static final double VIETNAM_TIME_ZONE = 7.0;

    private static final String[] CAN = {
        "Gi\u00e1p", "\u1ea4t", "B\u00ednh", "\u0110inh", "M\u1eadu",
        "K\u1ef7", "Canh", "T\u00e2n", "Nh\u00e2m", "Qu\u00fd"
    };
    private static final String[] CHI = {
        "T\u00fd", "S\u1eedu", "D\u1ea7n", "M\u00e3o", "Th\u00ecn", "T\u1ef5",
        "Ng\u1ecd", "M\u00f9i", "Th\u00e2n", "D\u1eadu", "Tu\u1ea5t", "H\u1ee3i"
    };

    private VietnameseLunarCalendar() { }

    public static boolean isEnabled(Context context, boolean vietnamese) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.VIETNAMESE_LUNAR_CALENDAR, vietnamese);
    }

    public static final class LunarDate {
        public final int day;
        public final int month;
        public final int year;
        public final boolean leap;

        public LunarDate(int day, int month, int year, boolean leap) {
            this.day = day;
            this.month = month;
            this.year = year;
            this.leap = leap;
        }

        /** Traditional Can-Chi year name (e.g. "Bính Ngọ"). */
        public String canChiYear() {
            int canIndex = Math.floorMod(year + 6, 10);
            int chiIndex = Math.floorMod(year + 8, 12);
            return CAN[canIndex] + " " + CHI[chiIndex];
        }

        /** Vietnamese lunar month name ("Giêng", "2".."11", "Chạp"). */
        public String monthName() {
            if (month == 1) return "Gi\u00eang";
            if (month == 12) return "Ch\u1ea1p";
            return String.valueOf(month);
        }

        /** True on Mùng 1 (New Moon) or Rằm 15 (Full Moon). */
        public boolean isKeyLunarDay() {
            return day == 1 || day == 15;
        }

        /** Compact cell label for monthly calendar grids ("1/11" on Mùng 1, else day number). */
        public String shortCellLabel() {
            if (day == 1) {
                return "1/" + month + (leap ? "N" : "");
            }
            return String.valueOf(day);
        }

        /** Full localized label for headers & detail banners. */
        public String fullLabel(boolean vietnamese) {
            if (vietnamese) {
                String dayText = day <= 10 ? "M\u00f9ng " + day : String.valueOf(day);
                String leapText = leap ? " (nhu\u1eadn)" : "";
                return "\u00c2m l\u1ecbch \u00b7 " + dayText + " th\u00e1ng " + monthName() + leapText + " \u00b7 " + canChiYear();
            }
            String leapText = leap ? " (leap)" : "";
            return "Lunar \u00b7 " + day + "/" + month + leapText + " \u00b7 " + canChiYear();
        }
    }

    /** Converts a Gregorian date (1..31, 1..12, year) to Vietnamese Lunar date (UTC+7). */
    public static LunarDate fromSolar(int dd, int mm, int yy) {
        return fromSolar(dd, mm, yy, VIETNAM_TIME_ZONE);
    }

    public static LunarDate fromSolar(int dd, int mm, int yy, double timeZone) {
        int dayNumber = jdFromDate(dd, mm, yy);
        int k = (int) Math.floor((dayNumber - 2415021.076998695) / 29.530588853);
        int monthStart = getNewMoonDay(k + 1, timeZone);
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone);
        }
        int a11 = getLunarMonth11(yy, timeZone);
        int b11 = a11;
        int lunarYear;
        if (a11 >= monthStart) {
            lunarYear = yy;
            a11 = getLunarMonth11(yy - 1, timeZone);
        } else {
            lunarYear = yy + 1;
            b11 = getLunarMonth11(yy + 1, timeZone);
        }
        int lunarDay = dayNumber - monthStart + 1;
        int diff = (int) Math.floor((monthStart - a11) / 29.0);
        boolean lunarLeap = false;
        int lunarMonth = diff + 11;
        if (b11 - a11 > 365) {
            int leapMonthDiff = getLeapMonthOffset(a11, timeZone);
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10;
                if (diff == leapMonthDiff) {
                    lunarLeap = true;
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12;
        }
        if (lunarMonth >= 11 && diff < 4) {
            lunarYear -= 1;
        }
        return new LunarDate(lunarDay, lunarMonth, lunarYear, lunarLeap);
    }

    public static LunarDate today() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        return fromSolar(
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR));
    }

    /** Formats a lunar month range header for a solar month (e.g. "Âm lịch · Tháng 10 – 11 · Bính Ngọ"). */
    public static String monthRangeHeader(int solarYear, int solarMonth, int daysInMonth, boolean vietnamese) {
        LunarDate first = fromSolar(1, solarMonth, solarYear);
        LunarDate last = fromSolar(daysInMonth, solarMonth, solarYear);
        String prefix = vietnamese ? "\u00c2m l\u1ecbch \u00b7 Th\u00e1ng " : "Lunar \u00b7 Month ";
        if (first.month == last.month && first.leap == last.leap) {
            return prefix + first.monthName() + (first.leap ? (vietnamese ? " nhu\u1eadn" : " leap") : "")
                + " \u00b7 " + first.canChiYear();
        }
        if (first.year == last.year) {
            return prefix + first.monthName() + " \u2013 " + last.monthName() + " \u00b7 " + last.canChiYear();
        }
        return prefix + first.monthName() + " " + first.canChiYear()
            + " \u2013 " + last.monthName() + " " + last.canChiYear();
    }

    // ==================== Interactive Liquid Glass Monthly Calendar Dialog ====================

    public static void showCalendarDialog(Context context, boolean dark, boolean vietnamese) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        int todayY = now.get(Calendar.YEAR);
        int todayM = now.get(Calendar.MONTH) + 1;
        int todayD = now.get(Calendar.DAY_OF_MONTH);

        int[] cursor = { todayY, todayM, todayD };

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(activity, 16);
        box.setPadding(pad, ZaloUi.px(activity, 18), pad, ZaloUi.px(activity, 14));
        GradientDrawable fallback = new GradientDrawable();
        fallback.setColor(ZaloUi.dialogColor(activity, dark));
        fallback.setCornerRadius(ZaloUi.px(activity, 18));
        box.setBackground(fallback);

        // Header bar: prev, Month/Year title, next
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView prevBtn = navButton(activity, "\u2039", dark);
        TextView titleTv = ZaloUi.text(activity, "", dark);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setGravity(Gravity.CENTER);
        TextView nextBtn = navButton(activity, "\u203a", dark);

        header.addView(prevBtn);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(nextBtn);
        box.addView(header);

        TextView lunarRangeTv = ZaloUi.text(activity, "", dark);
        lunarRangeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        lunarRangeTv.setTextColor(ZaloUi.secondaryText(dark));
        lunarRangeTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lrLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrLp.topMargin = ZaloUi.px(activity, 2);
        lrLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(lunarRangeTv, lrLp);

        // Weekday strip (Mon..Sun)
        String[] weekdays = vietnamese
            ? new String[] { "T2", "T3", "T4", "T5", "T6", "T7", "CN" }
            : new String[] { "Mo", "Tu", "We", "Th", "Fr", "Sa", "Su" };
        LinearLayout wkRow = new LinearLayout(activity);
        wkRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 7; i++) {
            TextView w = ZaloUi.text(activity, weekdays[i], dark);
            w.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            w.setTypeface(Typeface.DEFAULT_BOLD);
            w.setGravity(Gravity.CENTER);
            w.setTextColor(i == 6 ? 0xFFFF4D67 : ZaloUi.secondaryText(dark));
            wkRow.addView(w, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams wkLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wkLp.bottomMargin = ZaloUi.px(activity, 6);
        box.addView(wkRow, wkLp);

        LinearLayout grid = new LinearLayout(activity);
        grid.setOrientation(LinearLayout.VERTICAL);
        box.addView(grid, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Selected day summary banner
        TextView detailTv = ZaloUi.text(activity, "", dark);
        detailTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        detailTv.setTypeface(Typeface.DEFAULT_BOLD);
        detailTv.setGravity(Gravity.CENTER);
        detailTv.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 8));
        GradientDrawable detailBg = new GradientDrawable();
        detailBg.setCornerRadius(ZaloUi.px(activity, 12));
        detailBg.setColor(dark ? 0x26FFFFFF : 0x140068FF);
        detailTv.setBackground(detailBg);
        LinearLayout.LayoutParams detLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detLp.topMargin = ZaloUi.px(activity, 10);
        detLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(detailTv, detLp);

        Runnable[] renderRef = { null };
        renderRef[0] = () -> {
            int y = cursor[0];
            int m = cursor[1];
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
            cal.set(Calendar.YEAR, y);
            cal.set(Calendar.MONTH, m - 1);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            if (cursor[2] > daysInMonth) cursor[2] = daysInMonth;

            titleTv.setText((vietnamese ? "Th\u00e1ng " : "Month ") + m + " / " + y);
            lunarRangeTv.setText(monthRangeHeader(y, m, daysInMonth, vietnamese));

            LunarDate selLunar = fromSolar(cursor[2], m, y);
            detailTv.setText(String.format(java.util.Locale.US, "%02d/%02d/%04d  \u2022  %s",
                cursor[2], m, y, selLunar.fullLabel(vietnamese)));

            // Convert Calendar.DAY_OF_WEEK (Sun=1..Sat=7) into Mon=0..Sun=6 offset.
            int dow = cal.get(Calendar.DAY_OF_WEEK);
            int startOffset = (dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY);

            grid.removeAllViews();
            int accent = ZaloUi.accentColor(dark);
            int primaryText = ZaloUi.primaryText(activity, dark);
            int subText = ZaloUi.secondaryText(dark);
            int cellPadV = ZaloUi.px(activity, 5);
            int cellRadius = ZaloUi.px(activity, 10);

            int day = 1;
            int totalCells = startOffset + daysInMonth;
            int rows = (totalCells + 6) / 7;
            for (int r = 0; r < rows; r++) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int c = 0; c < 7; c++) {
                    int cellIndex = r * 7 + c;
                    if (cellIndex < startOffset || day > daysInMonth) {
                        row.addView(new View(activity), new LinearLayout.LayoutParams(0, ZaloUi.px(activity, 38), 1f));
                        continue;
                    }
                    final int d = day++;
                    LunarDate ld = fromSolar(d, m, y);
                    boolean isToday = (y == todayY && m == todayM && d == todayD);
                    boolean isSelected = (d == cursor[2]);

                    LinearLayout cell = new LinearLayout(activity);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.CENTER);
                    cell.setPadding(0, cellPadV, 0, cellPadV);
                    cell.setClickable(true);
                    cell.setOnClickListener(v -> {
                        cursor[2] = d;
                        renderRef[0].run();
                    });

                    if (isToday || isSelected) {
                        GradientDrawable bg = new GradientDrawable();
                        bg.setCornerRadius(cellRadius);
                        if (isToday) {
                            bg.setColor(accent);
                        } else {
                            bg.setColor(dark ? 0x26FFFFFF : 0x1A0068FF);
                            bg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), accent);
                        }
                        cell.setBackground(bg);
                    }

                    TextView solarTv = new TextView(activity);
                    solarTv.setText(String.valueOf(d));
                    solarTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    solarTv.setTypeface((isToday || isSelected) ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    solarTv.setGravity(Gravity.CENTER);
                    solarTv.setTextColor(isToday ? Color.WHITE : (c == 6 ? 0xFFFF4D67 : primaryText));
                    cell.addView(solarTv);

                    TextView lunarTv = new TextView(activity);
                    lunarTv.setText(ld.shortCellLabel());
                    lunarTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                    lunarTv.setTypeface(ld.isKeyLunarDay() ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    lunarTv.setGravity(Gravity.CENTER);
                    lunarTv.setTextColor(isToday
                        ? 0xE6FFFFFF
                        : (ld.isKeyLunarDay() ? 0xFFF59E0B : subText));
                    cell.addView(lunarTv);

                    row.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                }
                grid.addView(row);
            }
        };

        prevBtn.setOnClickListener(v -> {
            if (cursor[1] == 1) { cursor[0]--; cursor[1] = 12; } else { cursor[1]--; }
            cursor[2] = 1;
            renderRef[0].run();
        });
        nextBtn.setOnClickListener(v -> {
            if (cursor[1] == 12) { cursor[0]++; cursor[1] = 1; } else { cursor[1]++; }
            cursor[2] = 1;
            renderRef[0].run();
        });

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView todayBtn = ZaloUi.text(activity, vietnamese ? "H\u00f4m nay" : "Today", dark);
        todayBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        todayBtn.setTextColor(ZaloUi.accentColor(dark));
        todayBtn.setTypeface(Typeface.DEFAULT_BOLD);
        todayBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 8));
        todayBtn.setOnClickListener(v -> {
            cursor[0] = todayY;
            cursor[1] = todayM;
            cursor[2] = todayD;
            renderRef[0].run();
        });
        actions.addView(todayBtn);
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView closeBtn = ZaloUi.button(activity, vietnamese ? "\u0110\u00f3ng" : "Close", true, dark);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(closeBtn);
        box.addView(actions);

        renderRef[0].run();
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        ChatScreenGlass.applyDialogGlass(dialog, box, activity, dark);
        dialog.show();
        if (window != null) {
            int width = Math.min(
                activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(activity, 28),
                ZaloUi.px(activity, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static TextView navButton(Context context, String label, boolean dark) {
        TextView tv = ZaloUi.text(context, label, dark);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        int size = ZaloUi.px(context, 36);
        tv.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        tv.setClickable(true);
        return tv;
    }

    // ==================== Astronomical Math (Ho Ngoc Duc / Jean Meeus) ====================

    private static int jdFromDate(int dd, int mm, int yy) {
        int a = (14 - mm) / 12;
        int y = yy + 4800 - a;
        int m = mm + 12 * a - 3;
        int jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045;
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083;
        }
        return jd;
    }

    private static int getNewMoonDay(int k, double timeZone) {
        double t = k / 1236.85;
        double t2 = t * t;
        double t3 = t2 * t;
        double dr = Math.PI / 180.0;
        double jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3;
        jd1 += 0.00033 * Math.sin((166.56 + 132.87 * t - 0.009173 * t2) * dr);
        double m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3;
        double mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3;
        double f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3;
        double c1 = (0.1734 - 0.000393 * t) * Math.sin(m * dr) + 0.0021 * Math.sin(2 * dr * m);
        c1 = c1 - 0.4068 * Math.sin(mpr * dr) + 0.0161 * Math.sin(dr * 2 * mpr);
        c1 = c1 - 0.0004 * Math.sin(dr * 3 * mpr);
        c1 = c1 + 0.0104 * Math.sin(dr * 2 * f) - 0.0051 * Math.sin(dr * (m + mpr));
        c1 = c1 - 0.0074 * Math.sin(dr * (m - mpr)) + 0.0004 * Math.sin(dr * (2 * f + m));
        c1 = c1 - 0.0004 * Math.sin(dr * (2 * f - m)) - 0.0006 * Math.sin(dr * (2 * f + mpr));
        c1 = c1 + 0.0010 * Math.sin(dr * (2 * f - mpr)) + 0.0005 * Math.sin(dr * (2 * mpr + m));
        double deltat;
        if (t < -11) {
            deltat = 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3;
        } else {
            deltat = -0.000278 + 0.000265 * t + 0.000262 * t2;
        }
        double jdNew = jd1 + c1 - deltat;
        return (int) Math.floor(jdNew + 0.5 + timeZone / 24.0);
    }

    private static int getSunLongitude(int jdn, double timeZone) {
        double t = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0;
        double t2 = t * t;
        double dr = Math.PI / 180.0;
        double m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2;
        double l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2;
        double dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * Math.sin(dr * m);
        dl += (0.019993 - 0.000101 * t) * Math.sin(dr * 2 * m) + 0.000290 * Math.sin(dr * 3 * m);
        double l = (l0 + dl) * dr;
        l -= Math.PI * 2 * Math.floor(l / (Math.PI * 2));
        return (int) Math.floor(l / Math.PI * 6);
    }

    private static int getLunarMonth11(int yy, double timeZone) {
        int off = jdFromDate(31, 12, yy) - 2415021;
        int k = (int) Math.floor(off / 29.530588853);
        int nm = getNewMoonDay(k, timeZone);
        int sunLong = getSunLongitude(nm, timeZone);
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone);
        }
        return nm;
    }

    private static int getLeapMonthOffset(int a11, double timeZone) {
        int k = (int) Math.floor((a11 - 2415021.076998695) / 29.530588853 + 0.5);
        int last;
        int i = 1;
        int arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone);
        do {
            last = arc;
            i++;
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone);
        } while (arc != last && i < 14);
        return i - 1;
    }
}
