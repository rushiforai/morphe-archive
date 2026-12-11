/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Intent;
import android.provider.CalendarContract;
import android.text.InputType;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Smart Offline Calendar Meeting Extractor for Zalo.
 *
 * <p>Parses Vietnamese &amp; English scheduling phrases (e.g. {@code "Họp dự án 14h30 ngày 15/12"},
 * {@code "9:00 sáng mai meet.google.com/abc-defg-hij"}) completely offline and dispatches
 * Android's zero-permission {@link CalendarContract.Events} {@code ACTION_INSERT} intent.</p>
 */
public final class ZaloCalendarMeetingExtractor {
    private ZaloCalendarMeetingExtractor() { }

    private static final Pattern TIME_PATTERN = Pattern.compile(
        "(?i)\\b([01]?\\d|2[0-3])(?:[:hH]([0-5]\\d)|[hH](?!\\d))\\s*(am|pm|sáng|trưa|chiều|tối)?\\b"
    );
    private static final Pattern DATE_DMY_PATTERN = Pattern.compile(
        "\\b([0-2]?\\d|3[01])[/\\-.]([01]?\\d)(?:[/\\-.](20\\d\\d))?\\b"
    );
    private static final Pattern MEETING_URL_PATTERN = Pattern.compile(
        "(?i)(https?://(?:meet\\.google\\.com|zoom\\.us|us\\d+web\\.zoom\\.us|teams\\.microsoft\\.com|"
            + "[a-z0-9-]+\\.webex\\.com)/[^\\s<>\"']+)"
    );

    public static final class ExtractedMeeting {
        public final String title;
        public final long startMillis;
        public final long endMillis;
        public final String meetingUrl;
        public final String notes;
        public final boolean hasExplicitTime;

        public ExtractedMeeting(String title, long startMillis, long endMillis,
                String meetingUrl, String notes, boolean hasExplicitTime) {
            this.title = title;
            this.startMillis = startMillis;
            this.endMillis = endMillis;
            this.meetingUrl = meetingUrl;
            this.notes = notes;
            this.hasExplicitTime = hasExplicitTime;
        }
    }

    /** Pure offline parser converting chat text into a structured calendar event relative to {@code nowMs}. */
    public static ExtractedMeeting parseMeeting(String text, long nowMs) {
        if (text == null || text.trim().isEmpty()) return null;
        String src = text.trim();
        String lower = src.toLowerCase(Locale.ROOT);

        String url = "";
        Matcher urlM = MEETING_URL_PATTERN.matcher(src);
        if (urlM.find()) {
            url = urlM.group(1);
        }

        Matcher timeM = TIME_PATTERN.matcher(src);
        boolean foundTime = timeM.find();
        Matcher dateM = DATE_DMY_PATTERN.matcher(src);
        boolean foundDate = dateM.find();

        if (!foundTime && !foundDate && url.isEmpty()) {
            return null;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMs);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (foundDate) {
            int day = Integer.parseInt(dateM.group(1));
            int month = Integer.parseInt(dateM.group(2));
            String yearStr = dateM.group(3);
            if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
                if (yearStr != null && !yearStr.isEmpty()) {
                    cal.set(Calendar.YEAR, Integer.parseInt(yearStr));
                }
                cal.set(Calendar.MONTH, month - 1);
                cal.set(Calendar.DAY_OF_MONTH, day);
            }
        } else if (lower.contains("ngày mai") || lower.contains("sáng mai") || lower.contains("chiều mai")
                || lower.contains("tối mai") || lower.contains("tomorrow")) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
        } else if (lower.contains("ngày kia") || lower.contains("mốt")) {
            cal.add(Calendar.DAY_OF_MONTH, 2);
        }

        if (foundTime) {
            int hour = Integer.parseInt(timeM.group(1));
            String minStr = timeM.group(2);
            int minute = (minStr != null && !minStr.isEmpty()) ? Integer.parseInt(minStr) : 0;
            String meridiem = timeM.group(3) != null ? timeM.group(3).toLowerCase(Locale.ROOT) : "";
            if (("pm".equals(meridiem) || "chiều".equals(meridiem) || "tối".equals(meridiem)) && hour < 12) {
                hour += 12;
            } else if ("am".equals(meridiem) && hour == 12) {
                hour = 0;
            }
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
        } else {
            cal.set(Calendar.HOUR_OF_DAY, 9);
            cal.set(Calendar.MINUTE, 0);
        }

        long startMs = cal.getTimeInMillis();
        long endMs = startMs + 60L * 60_000L; // default 1 hour

        String cleanedTitle = src;
        if (!url.isEmpty()) cleanedTitle = cleanedTitle.replace(url, "").trim();
        if (cleanedTitle.length() > 72) cleanedTitle = cleanedTitle.substring(0, 72).trim() + "…";
        if (cleanedTitle.isEmpty()) cleanedTitle = "Zalo Meeting";

        return new ExtractedMeeting(cleanedTitle, startMs, endMs, url, src, foundTime);
    }

    /** Launches Android's native Calendar composer with zero calendar permissions required. */
    public static boolean launchCalendarInsert(Activity activity, ExtractedMeeting m) {
        if (activity == null || m == null) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, m.startMillis)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, m.endMillis)
                .putExtra(CalendarContract.Events.TITLE, m.title)
                .putExtra(CalendarContract.Events.DESCRIPTION, m.notes);
            if (m.meetingUrl != null && !m.meetingUrl.isEmpty()) {
                intent.putExtra(CalendarContract.Events.EVENT_LOCATION, m.meetingUrl);
            }
            activity.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Opens the Aurora v5.0 Smart Calendar Meeting Extractor Glass Sheet. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CHAT_ENTITY_EXTRACTOR, activity);
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            vi ? "Bắt Lịch Họp 1 Chạm (Calendar)" : "1-Tap Calendar Meeting Extractor",
            vi ? "Dán tin nhắn có giờ/ngày hoặc link Google Meet / Zoom để đẩy thẳng vào Lịch Android (0 cần quyền Lịch)"
                : "Paste any message with date/time or Meet/Zoom link to launch Android Calendar (zero permissions)",
            vi ? "Họp nhóm 14h30 ngày 15/12 https://meet.google.com/abc-defg-hij"
                : "Project sync 14:30 15/12 https://meet.google.com/abc-defg-hij", "",
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 400,
            vi ? "Bóc Lịch" : "Extract Event",
            raw -> {
                ExtractedMeeting m = parseMeeting(raw, System.currentTimeMillis());
                if (m == null) {
                    Toast.makeText(activity,
                        vi ? "Chưa thấy giờ/ngày hoặc link họp (vd: 14h30 ngày 15/12)"
                            : "No date/time or meeting link detected", Toast.LENGTH_LONG).show();
                    return;
                }
                SimpleDateFormat fmt = new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.US);
                String report = "100/100\n"
                    + "\u2022 " + (vi ? "Tiêu đề: " : "Title: ") + m.title + "\n"
                    + "\u2022 " + (vi ? "Bắt đầu: " : "Starts: ") + fmt.format(new Date(m.startMillis)) + "\n"
                    + "\u2022 " + (vi ? "Kết thúc: " : "Ends: ") + fmt.format(new Date(m.endMillis))
                    + (!m.meetingUrl.isEmpty() ? ("\n\u2022 Link: " + m.meetingUrl) : "");
                AuroraComponents.showGlassMessageModal(activity, ZaloUi.brandSpec(activity),
                    vi ? "Đã nhận diện lịch hẹn!" : "Meeting Detected!",
                    vi ? "Đẩy sang Lịch hệ thống không cần xin quyền truy cập" : "Zero-permission Calendar insert",
                    report, false,
                    vi ? "Thêm vào Lịch ngay" : "Add to Calendar", () -> {
                        if (!launchCalendarInsert(activity, m)) {
                            Toast.makeText(activity, vi ? "Không tìm thấy ứng dụng Lịch" : "No calendar app found",
                                Toast.LENGTH_SHORT).show();
                        }
                    },
                    vi ? "Đóng" : "Close", null, null, null);
            });
    }
}
