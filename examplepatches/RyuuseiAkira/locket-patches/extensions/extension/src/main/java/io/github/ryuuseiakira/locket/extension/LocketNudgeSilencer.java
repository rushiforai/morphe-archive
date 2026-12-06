// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketNudgeSilencer.java
// Java / Android API 26+ / Live local silencer for daily streak reminders and Rollcall prompts

package io.github.ryuuseiakira.locket.extension;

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
