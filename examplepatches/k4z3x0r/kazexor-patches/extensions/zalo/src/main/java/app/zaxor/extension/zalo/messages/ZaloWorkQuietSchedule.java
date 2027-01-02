/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.Notification;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Work-Hours Quiet Schedule & VIP Bypass engine for Zalo.
 *
 * <p>Silences off-hours work/group notifications (overnight spans like 19:00–07:30 or full weekends)
 * while guaranteeing active voice/video calls and VIP senders (family, partner, emergency contacts)
 * always break through. Runs 100% locally inside Zalo's notification pipeline.</p>
 */
public final class ZaloWorkQuietSchedule {
    private static final String TAG = "ZaloWorkQuiet";
    public static final int DEFAULT_START_MIN = 19 * 60;      // 19:00
    public static final int DEFAULT_END_MIN = 7 * 60 + 30;    // 07:30
    public static final int MAX_VIPS = 60;

    private static volatile ScheduleConfig cachedConfig;

    private ZaloWorkQuietSchedule() { }

    public static final class ScheduleConfig {
        public final boolean enabled;
        public final int startMinutes;
        public final int endMinutes;
        public final boolean weekendsAllDay;
        public final boolean groupsOnly;
        public final List<String> vipSenders;
        final List<String> normVipSenders;

        public ScheduleConfig(boolean enabled, int startMinutes, int endMinutes,
                boolean weekendsAllDay, boolean groupsOnly, List<String> vipSenders) {
            this.enabled = enabled;
            this.startMinutes = clampMinute(startMinutes, DEFAULT_START_MIN);
            this.endMinutes = clampMinute(endMinutes, DEFAULT_END_MIN);
            this.weekendsAllDay = weekendsAllDay;
            this.groupsOnly = groupsOnly;
            List<String> clean = new ArrayList<>();
            List<String> norm = new ArrayList<>();
            if (vipSenders != null) {
                for (String s : vipSenders) {
                    if (s == null) continue;
                    String trimmed = s.trim();
                    if (trimmed.isEmpty()) continue;
                    String n = NotificationRules.normalize(trimmed);
                    if (!n.isEmpty() && !norm.contains(n)) {
                        clean.add(trimmed.length() > 64 ? trimmed.substring(0, 64) : trimmed);
                        norm.add(n);
                        if (clean.size() >= MAX_VIPS) break;
                    }
                }
            }
            this.vipSenders = Collections.unmodifiableList(clean);
            this.normVipSenders = Collections.unmodifiableList(norm);
        }

        public static ScheduleConfig defaults() {
            return new ScheduleConfig(false, DEFAULT_START_MIN, DEFAULT_END_MIN, true, true, Collections.emptyList());
        }

        public String formatWindow() {
            return formatTime(startMinutes) + " \u2013 " + formatTime(endMinutes);
        }
    }

    private static int clampMinute(int val, int fallback) {
        if (val < 0 || val >= 24 * 60) return fallback;
        return val;
    }

    public static String formatTime(int minuteOfDay) {
        int safe = clampMinute(minuteOfDay, 0);
        return String.format(Locale.US, "%02d:%02d", safe / 60, safe % 60);
    }

    /**
     * Pure deterministic quiet-window evaluator supporting overnight spans (e.g. 19:00 -> 07:30)
     * and optional all-day Saturday/Sunday quiet mode.
     *
     * @param dayOfWeek Calendar.SUNDAY (1) .. Calendar.SATURDAY (7)
     */
    /** Convenience overload accepting minute-of-day (0..1439) for schedule-linked integrations. */
    public static boolean isWithinQuietWindow(int minuteOfDay, int dayOfWeek, ScheduleConfig cfg) {
        int safe = clampMinute(minuteOfDay, 0);
        return isInQuietWindow(safe / 60, safe % 60, dayOfWeek, cfg);
    }

    /** Returns true if {@code senderTitle} matches any VIP entry (Vietnamese diacritic-insensitive). */
    public static boolean isVipSender(String senderTitle, List<String> vips) {
        if (senderTitle == null || vips == null || vips.isEmpty()) return false;
        String normSender = NotificationRules.normalize(senderTitle);
        if (normSender.isEmpty()) return false;
        for (String raw : vips) {
            String normVip = NotificationRules.normalize(raw);
            if (!normVip.isEmpty() && normSender.contains(normVip)) return true;
        }
        return false;
    }

    public static boolean isInQuietWindow(int hour24, int minute, int dayOfWeek, ScheduleConfig cfg) {
        if (cfg == null || !cfg.enabled) return false;
        if (cfg.weekendsAllDay && (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY)) {
            return true;
        }
        int nowMin = Math.max(0, Math.min(23, hour24)) * 60 + Math.max(0, Math.min(59, minute));
        if (cfg.startMinutes == cfg.endMinutes) return false;
        if (cfg.startMinutes < cfg.endMinutes) {
            return nowMin >= cfg.startMinutes && nowMin < cfg.endMinutes;
        }
        // Overnight window (e.g. 19:00..23:59 or 00:00..07:29)
        return nowMin >= cfg.startMinutes || nowMin < cfg.endMinutes;
    }

    /**
     * Pure decision engine: never mutes calls/foreground alerts, respects VIP senders
     * (diacritic-insensitive), and optionally restricts silencing to group conversations.
     */
    public static boolean shouldSilence(String senderOrTitle, boolean isGroupConversation,
            boolean isCallOrForeground, int hour24, int minute, int dayOfWeek, ScheduleConfig cfg) {
        if (isCallOrForeground || cfg == null || !cfg.enabled) return false;
        if (!isInQuietWindow(hour24, minute, dayOfWeek, cfg)) return false;
        if (cfg.groupsOnly && !isGroupConversation) return false;
        String normSender = NotificationRules.normalize(senderOrTitle);
        if (!normSender.isEmpty()) {
            for (String vip : cfg.normVipSenders) {
                if (normSender.contains(vip)) return false;
            }
        }
        return true;
    }

    public static String toJson(ScheduleConfig cfg) {
        ScheduleConfig safe = cfg == null ? ScheduleConfig.defaults() : cfg;
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("en", safe.enabled);
        root.put("st", safe.startMinutes);
        root.put("et", safe.endMinutes);
        root.put("wk", safe.weekendsAllDay);
        root.put("go", safe.groupsOnly);
        root.put("vp", safe.vipSenders);
        return SimpleJson.stringify(root, false);
    }

    public static ScheduleConfig fromJson(String raw) {
        if (raw == null || raw.trim().isEmpty() || raw.length() > 16_384) return ScheduleConfig.defaults();
        try {
            Map<String, Object> m = SimpleJson.parseObject(raw);
            boolean en = Boolean.TRUE.equals(m.get("en"));
            int st = asInt(m.get("st"), DEFAULT_START_MIN);
            int et = asInt(m.get("et"), DEFAULT_END_MIN);
            boolean wk = !Boolean.FALSE.equals(m.get("wk"));
            boolean go = !Boolean.FALSE.equals(m.get("go"));
            List<String> vips = new ArrayList<>();
            Object rawV = m.get("vp");
            if (rawV instanceof List) {
                for (Object o : (List<?>) rawV) {
                    if (o instanceof String) vips.add((String) o);
                }
            }
            return new ScheduleConfig(en, st, et, wk, go, vips);
        } catch (Throwable ignored) {
            return ScheduleConfig.defaults();
        }
    }

    private static int asInt(Object o, int fallback) {
        if (o instanceof Number) return ((Number) o).intValue();
        return fallback;
    }

    public static void invalidateCache() {
        cachedConfig = null;
    }

    public static ScheduleConfig load(Context context) {
        if (context == null) return ScheduleConfig.defaults();
        ScheduleConfig c = cachedConfig;
        if (c != null) return c;
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.WORK_QUIET_SCHEDULE_JSON, "");
        ScheduleConfig parsed = fromJson(raw);
        cachedConfig = parsed;
        return parsed;
    }

    public static void save(Context context, ScheduleConfig cfg) {
        if (context == null) return;
        ScheduleConfig safe = cfg == null ? ScheduleConfig.defaults() : cfg;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.WORK_QUIET_SCHEDULE_JSON, toJson(safe)).apply();
        cachedConfig = safe;
    }

    public static boolean isEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return load(context).enabled;
    }

    /** Returns true when Quiet Hours are enabled and the current clock/day falls inside the window. */
    public static boolean isQuietNow(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        ScheduleConfig cfg = load(context);
        if (!cfg.enabled) return false;
        Calendar cal = Calendar.getInstance();
        return isInQuietWindow(
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            cal.get(Calendar.DAY_OF_WEEK),
            cfg);
    }

    /** Runtime hook called from {@link NotificationRules#shouldBlockNotification(int, Notification)}. */
    public static boolean shouldSilenceNotification(Context context, int notificationId,
            Notification notification, boolean isProtectedCall) {
        try {
            if (context == null || notification == null || isProtectedCall) return false;
            if (ZaxorPrefs.isMasterPaused(context)) return false;
            ScheduleConfig cfg = load(context);
            if (!cfg.enabled) return false;
            Calendar cal = Calendar.getInstance();
            int hour = cal.get(Calendar.HOUR_OF_DAY);
            int min = cal.get(Calendar.MINUTE);
            int dow = cal.get(Calendar.DAY_OF_WEEK);
            Bundle extras = notification.extras;
            String title = extras != null && extras.getCharSequence(Notification.EXTRA_TITLE) != null
                ? extras.getCharSequence(Notification.EXTRA_TITLE).toString() : "";
            String convTitle = Build.VERSION.SDK_INT >= 24 && extras != null
                && extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE) != null
                ? extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE).toString() : "";
            boolean isGroup = !convTitle.isEmpty() || (extras != null && extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false));
            String combined = !convTitle.isEmpty() && !title.equals(convTitle) ? (title + " " + convTitle) : title;
            boolean blocked = shouldSilence(combined, isGroup, false, hour, min, dow, cfg);
            if (blocked) {
                ZaxorLog.i(Patch.NOTIFICATION_RULES, TAG, "quiet-hours silenced notification id=" + notificationId);
            }
            return blocked;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_RULES, TAG, "quiet schedule eval failed", failure);
            return false;
        }
    }

    public static String shortStatusBadge(Context context, boolean vi) {
        ScheduleConfig cfg = load(context);
        if (!cfg.enabled) return vi ? "Đang tắt • VIP Bypass" : "Off • VIP Bypass";
        return cfg.formatWindow() + (cfg.weekendsAllDay ? (vi ? " • T7/CN" : " • Wknd") : "");
    }

    /** Opens the Aurora Glass Studio sheet to configure Quiet Hours & VIP Bypass. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.NOTIFICATION_RULES, activity);
        ScheduleConfig cfg = load(activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);
        String statusLine = cfg.enabled
            ? (vi ? ("Đang BẬT • " + cfg.formatWindow()
                + (cfg.weekendsAllDay ? " • Nghỉ cả T7/CN" : "")
                + (cfg.groupsOnly ? " • Chỉ nhóm" : " • Mọi chat")
                + " • VIP: " + cfg.vipSenders.size())
                : ("ACTIVE • " + cfg.formatWindow()
                    + (cfg.weekendsAllDay ? " • All weekend" : "")
                    + (cfg.groupsOnly ? " • Groups only" : " • All chats")
                    + " • VIPs: " + cfg.vipSenders.size()))
            : (vi ? "Đang TẮT • Chạm để kích hoạt bảo vệ giờ nghỉ & VIP"
                : "OFF • Tap an option to configure off-hours silence & VIP bypass");

        String[] actions = {
            cfg.enabled
                ? (vi ? "Tắt Lịch Im Lặng Giờ Nghỉ\nKhôi phục nhận toàn bộ thông báo như bình thường"
                    : "Disable Work Quiet Schedule\nResume normal notifications at all hours")
                : (vi ? "Bật Lịch Im Lặng Giờ Nghỉ\nTự chặn tin nhắn ngoài giờ, luôn chừa cuộc gọi & VIP"
                    : "Enable Work Quiet Schedule\nSilence off-hours pings while keeping calls & VIPs"),
            vi ? "Khung giờ: Sau giờ làm (19:00 – 07:30)\nLý tưởng chặn nhóm công việc buổi tối"
                : "Preset: After Work (19:00 – 07:30)\nSilence evening work groups until morning",
            vi ? "Khung giờ: Ngủ sâu ban đêm (22:00 – 07:00)\nChỉ chặn thông báo khuya muộn"
                : "Preset: Night Sleep (22:00 – 07:00)\nSilence late-night pings only",
            vi ? "Khung giờ: Cả ngày cuối tuần (" + (cfg.weekendsAllDay ? "Đang BẬT" : "Đang TẮT") + ")\nChặn nhóm làm việc suốt Thứ 7 & Chủ Nhật"
                : "All-Day Weekends (" + (cfg.weekendsAllDay ? "ON" : "OFF") + ")\nKeep Saturday & Sunday peaceful",
            vi ? "Phạm vi chặn (" + (cfg.groupsOnly ? "Chỉ nhóm chat" : "Tất cả hội thoại") + ")\nChạm để đổi giữa Chỉ nhóm / Mọi chat (trừ VIP)"
                : "Silence Scope (" + (cfg.groupsOnly ? "Groups only" : "All chats") + ")\nTap to switch Groups-only vs All non-VIP chats",
            vi ? "Danh sách VIP miễn chặn (" + cfg.vipSenders.size() + " người)\nGia đình, người yêu, sếp khẩn luôn nổ chuông"
                : "VIP Bypass Allowlist (" + cfg.vipSenders.size() + ")\nFamily & VIP contacts always break through"
        };

        ZaloUi.showGlassSingleChoice(activity,
            vi ? "Lịch Im Lặng Giờ Nghỉ & VIP" : "Work Quiet Schedule & VIP",
            statusLine, actions, -1, which -> {
                ScheduleConfig cur = load(activity);
                if (which == 0) {
                    save(activity, new ScheduleConfig(!cur.enabled, cur.startMinutes, cur.endMinutes,
                        cur.weekendsAllDay, cur.groupsOnly, cur.vipSenders));
                    Toast.makeText(activity, !cur.enabled
                        ? (vi ? "Đã bật Lịch Im Lặng Giờ Nghỉ" : "Work Quiet Schedule enabled")
                        : (vi ? "Đã tắt Lịch Im Lặng Giờ Nghỉ" : "Work Quiet Schedule disabled"),
                        Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    save(activity, new ScheduleConfig(true, 19 * 60, 7 * 60 + 30, cur.weekendsAllDay, cur.groupsOnly, cur.vipSenders));
                    Toast.makeText(activity, vi ? "Đã đặt 19:00 – 07:30 (BẬT)" : "Set 19:00 – 07:30 (ON)", Toast.LENGTH_SHORT).show();
                } else if (which == 2) {
                    save(activity, new ScheduleConfig(true, 22 * 60, 7 * 60, cur.weekendsAllDay, cur.groupsOnly, cur.vipSenders));
                    Toast.makeText(activity, vi ? "Đã đặt 22:00 – 07:00 (BẬT)" : "Set 22:00 – 07:00 (ON)", Toast.LENGTH_SHORT).show();
                } else if (which == 3) {
                    save(activity, new ScheduleConfig(cur.enabled, cur.startMinutes, cur.endMinutes,
                        !cur.weekendsAllDay, cur.groupsOnly, cur.vipSenders));
                    openStudio(activity, darkMode);
                } else if (which == 4) {
                    save(activity, new ScheduleConfig(cur.enabled, cur.startMinutes, cur.endMinutes,
                        cur.weekendsAllDay, !cur.groupsOnly, cur.vipSenders));
                    openStudio(activity, darkMode);
                } else if (which == 5) {
                    openVipEditor(activity, darkMode, vi);
                }
            });
    }

    private static void openVipEditor(Activity activity, boolean darkMode, boolean vi) {
        ScheduleConfig cur = load(activity);
        StringBuilder prefill = new StringBuilder();
        for (int i = 0; i < cur.vipSenders.size(); i++) {
            if (i > 0) prefill.append(", ");
            prefill.append(cur.vipSenders.get(i));
        }
        AuroraComponents.showGlassInputModal(activity, ZaloUi.brandSpec(activity),
            vi ? "Danh sách VIP luôn báo chuông" : "VIP Bypass Contacts",
            vi ? "Nhập tên người thân / VIP cách nhau bởi dấu phẩy (không phân biệt dấu)"
                : "Enter VIP sender names separated by commas (diacritic-insensitive)",
            vi ? "Mẹ, Bố, Vợ yêu, Anh Minh" : "Mom, Dad, Partner",
            prefill.toString(),
            android.text.InputType.TYPE_CLASS_TEXT, 400,
            vi ? "Lưu VIP" : "Save VIPs",
            raw -> {
                List<String> next = new ArrayList<>();
                if (raw != null) {
                    for (String part : raw.split("[,;\\n]")) {
                        String t = part.trim();
                        if (!t.isEmpty()) next.add(t);
                    }
                }
                ScheduleConfig latest = load(activity);
                save(activity, new ScheduleConfig(latest.enabled, latest.startMinutes, latest.endMinutes,
                    latest.weekendsAllDay, latest.groupsOnly, next));
                Toast.makeText(activity,
                    vi ? ("Đã lưu " + next.size() + " liên hệ VIP") : ("Saved " + next.size() + " VIP contacts"),
                    Toast.LENGTH_SHORT).show();
            });
    }
}
