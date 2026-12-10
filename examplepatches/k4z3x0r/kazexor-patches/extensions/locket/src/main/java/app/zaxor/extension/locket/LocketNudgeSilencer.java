/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNudgeSilencer.java
// Java / Android API 26+ / Live local silencer for daily streak reminders and Rollcall prompts

package app.zaxor.extension.locket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Evaluates live notification suppression rules for {@link LocketPatchFeature#STREAK_NUDGE_SILENCER}.
 *
 * <p>Strictly scoped to daily streak reminders ({@code DailyReminderModule},
 * {@code DailyReminderWorker}) and weekly Rollcall prompts ({@code type="rollcall-prompt"}).
 * Friends' Rollcall posts/comments/reactions ({@code rollcall-post}, {@code rollcall-comment},
 * {@code rollcall-reaction}, {@code rollcall-comment-like}), moments, DMs, and group chats are
 * never filtered.
 */
@SuppressWarnings("unused")
public final class LocketNudgeSilencer {

    private LocketNudgeSilencer() {
    }

    /** Live predicate for {@code DailyReminderModule.scheduleReminders} and {@code DailyReminderWorker.doWork}. */
    public static boolean shouldSilenceDailyReminders() {
        return LocketPatchesSettings.isActive(LocketPatchFeature.STREAK_NUDGE_SILENCER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SILENCE_DAILY_STREAK_REMINDERS);
    }

    /** Live predicate for weekly Rollcall prompt notifications. */
    public static boolean shouldSilenceRollcallPrompts() {
        return LocketPatchesSettings.isActive(LocketPatchFeature.STREAK_NUDGE_SILENCER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SILENCE_ROLLCALL_PROMPTS);
    }

    /**
     * Hooked from {@code NotificationHandler.onMessageReceived(RemoteMessage)} with
     * {@code remoteMessage.getData()}. Returns {@code true} only for suppressed nudge types so
     * friend activity notifications always pass through untouched.
     */
    public static boolean shouldSuppressRemoteMessage(Map data) {
        return shouldSuppressRemoteMessage(data, false);
    }

    /**
     * Extended hook from {@code NotificationHandler.onMessageReceived(RemoteMessage)} receiving
     * {@code remoteMessage.getData()} and {@code remoteMessage.getNotification() != null}.
     * In {@code DETAILED} log mode, logs sorted payload key names, {@code type}, and
     * {@code hasNotification} (never logging user content values).
     */
    public static boolean shouldSuppressRemoteMessage(Map data, boolean hasNotification) {
        if (LocketPatchesLogger.isDetailed()) {
            LocketPatchesLogger.debug("FcmDiag", formatDiagnosticPayloadSummary(data, hasNotification));
        }
        if (data == null || data.isEmpty()) {
            return false;
        }
        if (!LocketPatchesSettings.isActive(LocketPatchFeature.STREAK_NUDGE_SILENCER)) {
            return false;
        }
        Object rawType = data.get("type");
        if (!(rawType instanceof String)) {
            return false;
        }
        boolean silenceDaily = LocketPatchesSettings.getOptionBoolean(
                LocketPatchOption.SILENCE_DAILY_STREAK_REMINDERS);
        boolean silenceRollcall = LocketPatchesSettings.getOptionBoolean(
                LocketPatchOption.SILENCE_ROLLCALL_PROMPTS);
        boolean drop = shouldSuppressNotificationType((String) rawType, silenceDaily, silenceRollcall);
        if (drop) {
            LocketPatchesLogger.info("NudgeSilencer", "Dropped FCM nudge notification type=" + rawType);
        }
        return drop;
    }

    /**
     * Formats a privacy-safe diagnostic summary of an FCM payload containing only sorted key names,
     * the {@code type} discriminator, and whether a notification block was present (never values).
     */
    public static String formatDiagnosticPayloadSummary(Map data, boolean hasNotification) {
        String typeStr = "<none>";
        List<String> keys = new ArrayList<>();
        if (data != null) {
            Object rawType = data.get("type");
            if (rawType instanceof String && !((String) rawType).isEmpty()) {
                typeStr = (String) rawType;
            }
            for (Object k : data.keySet()) {
                if (k != null) {
                    keys.add(String.valueOf(k));
                }
            }
            Collections.sort(keys);
        }
        StringBuilder sb = new StringBuilder(96);
        sb.append("type=").append(typeStr)
                .append(" hasNotification=").append(hasNotification)
                .append(" keys=[");
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(keys.get(i));
        }
        sb.append(']');
        return sb.toString();
    }

    /** Pure deterministic notification type filter shared by live hooks and unit tests. */
    public static boolean shouldSuppressNotificationType(
            String type,
            boolean silenceDailyReminders,
            boolean silenceRollcallPrompts
    ) {
        if (type == null) {
            return false;
        }
        String normalized = type.trim().toLowerCase(Locale.US);
        if (normalized.isEmpty()) {
            return false;
        }
        if (silenceRollcallPrompts
                && ("rollcall-prompt".equals(normalized) || "rollcall_prompt".equals(normalized))) {
            return true;
        }
        if (silenceDailyReminders
                && ("daily_reminder".equals(normalized)
                || "daily-reminder".equals(normalized)
                || "streak-reminder".equals(normalized)
                || "streak_reminder".equals(normalized))) {
            return true;
        }
        return false;
    }
}
