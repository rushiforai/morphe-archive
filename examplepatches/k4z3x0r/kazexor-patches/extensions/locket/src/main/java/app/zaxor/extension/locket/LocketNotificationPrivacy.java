/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNotificationPrivacy.java
// Java / Android API 26+ / Live push notification content masking & lockscreen privacy shield

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.app.KeyguardManager;
import android.app.Notification;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import java.util.Map;

/**
 * Masks sensitive sender names, DM bodies, captions, and preview bitmaps on incoming Locket push
 * notifications while preserving notification channel, grouping, icon, timestamp, and tap
 * {@code contentIntent}.
 *
 * <p>Supports two live modes:
 * <ul>
 *   <li>{@link #MODE_LOCKSCREEN}: attaches a redacted {@code publicVersion} and marks the
 *       notification {@link Notification#VISIBILITY_PRIVATE}; when the device is currently locked
 *       and Android's system setting allows private notifications on the lockscreen, returns the
 *       masked notification directly so sensitive previews stay hidden reliably on stock OEM ROMs.</li>
 *   <li>{@link #MODE_ALWAYS}: replaces the posted {@link Notification} itself with the sanitized
 *       placeholder so previews remain hidden on both lockscreen and unlocked shade (failing closed
 *       if builder reconstruction fails).</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketNotificationPrivacy {

    public static final String MODE_LOCKSCREEN = "lockscreen";
    public static final String MODE_ALWAYS = "always";

    public static final String TEXT_GENERIC = "generic";
    public static final String TEXT_MINIMAL = "minimal";
    public static final String TEXT_DOTS = "dots";

    private LocketNotificationPrivacy() {
    }

    /** Pure deterministic mode normalizer shared by runtime hooks and unit tests. */
    public static String normalizeMode(String raw) {
        if (MODE_ALWAYS.equalsIgnoreCase(raw)) {
            return MODE_ALWAYS;
        }
        return MODE_LOCKSCREEN;
    }

    /** Pure deterministic placeholder message resolver shared by runtime hooks and unit tests. */
    public static String resolvePlaceholderBody(String textPreset, boolean vietnamese) {
        if (TEXT_MINIMAL.equalsIgnoreCase(textPreset)) {
            return vietnamese ? "Thông báo mới" : "New notification";
        }
        if (TEXT_DOTS.equalsIgnoreCase(textPreset)) {
            return "• • •";
        }
        return vietnamese ? "Bạn có hoạt động mới" : "New Locket activity";
    }

    /** Hooked from {@code NotificationWorker.u(Context, Map, Notification)}. */
    public static Notification sanitizeWorkerNotification(
            Context context,
            Map data,
            Notification original
    ) {
        return sanitizeSimpleNotification(context, original);
    }

    /** Hooked from Firebase Messaging's background display helper where only {@link Notification} is in scope. */
    public static Notification sanitizeNotificationWithAppContext(Notification original) {
        return sanitizeSimpleNotification(LocketPatchesSettings.getAppContext(), original);
    }

    /** Hooked from {@code NotificationHandler.q(NotificationManager, RemoteMessage)}. */
    public static Notification sanitizeSimpleNotification(Context context, Notification original) {
        if (context == null || original == null) {
            return original;
        }
        LocketPatchesSettings.init(context);
        if (LocketWave14ApexEngine.isQuietHoursDndActiveNow(context)) {
            original.defaults = 0;
            original.sound = null;
            original.vibrate = null;
            original.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
            LocketPatchesLogger.debug("Wave14Dnd", "Silenced push sound/vibrate during Quiet-Hours DND window");
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
            return original;
        }
        String mode = normalizeMode(
                LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_MODE));
        String textPreset = LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_TEXT);
        String placeholderBody = resolvePlaceholderBody(textPreset, LocketI18n.isVietnamese());
        try {
            Notification masked = buildSanitizedNotification(context, original, placeholderBody);
            if (masked == null) {
                return MODE_ALWAYS.equals(mode)
                        ? scrubInPlaceFailClosed(original, placeholderBody)
                        : original;
            }
            if (MODE_ALWAYS.equals(mode)) {
                LocketPatchesLogger.debug("NotifPrivacy", "Applied full stealth mask to notification");
                return masked;
            }
            // On stock Android 11-16, lock_screen_allow_private_notifications defaults to 1, which causes
            // SystemUI to ignore VISIBILITY_PRIVATE + publicVersion once the screen locks after arrival.
            // Check that setting unconditionally (independent of isKeyguardLocked):
            //   - if locked right now with unredacted system lockscreen -> direct masked notification
            //   - otherwise set VISIBILITY_SECRET when OS allows private lockscreen previews, or
            //     VISIBILITY_PRIVATE + publicVersion when OS redacts private notifications on lockscreen.
            boolean osAllowsPrivate = isOsLockScreenPrivateAllowed(context);
            if (isKeyguardCurrentlyLocked(context) && osAllowsPrivate) {
                LocketPatchesLogger.debug("NotifPrivacy", "Locked with system redaction off; applied direct lockscreen mask");
                return masked;
            }
            original.visibility = osAllowsPrivate ? Notification.VISIBILITY_SECRET : Notification.VISIBILITY_PRIVATE;
            original.publicVersion = masked;
            LocketPatchesLogger.debug("NotifPrivacy", "Attached lockscreen shield vis=" + original.visibility);
            return original;
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("NotifPrivacy", "Sanitize error: " + ex.getClass().getSimpleName());
            if (MODE_ALWAYS.equals(mode)) {
                return scrubInPlaceFailClosed(original, placeholderBody);
            }
            return original;
        }
    }

    private static boolean isKeyguardCurrentlyLocked(Context context) {
        try {
            KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isKeyguardLocked();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isOsLockScreenPrivateAllowed(Context context) {
        try {
            return Settings.Secure.getInt(
                    context.getContentResolver(),
                    "lock_screen_allow_private_notifications",
                    1
            ) != 0;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Fail-closed fallback for Always Stealth mode if Notification.Builder reconstruction fails. */
    private static Notification scrubInPlaceFailClosed(Notification original, String placeholderBody) {
        try {
            original.visibility = Notification.VISIBILITY_SECRET;
            original.tickerText = placeholderBody;
            original.actions = null;
            if (original.extras != null) {
                Bundle clean = new Bundle();
                clean.putCharSequence(Notification.EXTRA_TITLE, "Locket");
                clean.putCharSequence(Notification.EXTRA_TEXT, placeholderBody);
                original.extras = clean;
            }
            original.contentView = null;
            original.bigContentView = null;
            original.headsUpContentView = null;
            original.largeIcon = null;
            AuroraReflectCache.writeField(original, "mLargeIcon", null);
        } catch (Throwable ignored) {
            // Keep minimal fail-closed state.
        }
        return original;
    }

    @SuppressWarnings("deprecation")
    private static Notification buildSanitizedNotification(
            Context context,
            Notification original,
            String bodyText
    ) {
        String channelId = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? original.getChannelId()
                : null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && (channelId == null || channelId.isEmpty())) {
            // On Android 8+, building without a valid channel ID causes NotificationManager to drop the alert.
            return null;
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, channelId)
                : new Notification.Builder(context);

        Icon smallIcon = original.getSmallIcon();
        if (smallIcon != null) {
            builder.setSmallIcon(smallIcon);
        } else {
            int fallbackIcon = context.getApplicationInfo().icon;
            if (fallbackIcon != 0) {
                builder.setSmallIcon(fallbackIcon);
            }
        }
        builder.setContentTitle(resolveAppLabel(context));
        builder.setContentText(bodyText);
        builder.setWhen(original.when > 0L ? original.when : System.currentTimeMillis());
        builder.setShowWhen(true);
        builder.setAutoCancel((original.flags & Notification.FLAG_AUTO_CANCEL) != 0);
        builder.setOngoing((original.flags & Notification.FLAG_ONGOING_EVENT) != 0);
        builder.setOnlyAlertOnce((original.flags & Notification.FLAG_ONLY_ALERT_ONCE) != 0);
        builder.setColor(original.color != 0 ? original.color : LocketTheme.COLOR_GOLD);
        builder.setVisibility(Notification.VISIBILITY_PUBLIC);
        builder.setPriority(original.priority);

        String group = original.getGroup();
        if (group != null && !group.isEmpty()) {
            builder.setGroup(group);
            builder.setGroupSummary((original.flags & Notification.FLAG_GROUP_SUMMARY) != 0);
        }
        String sortKey = original.getSortKey();
        if (sortKey != null && !sortKey.isEmpty()) {
            builder.setSortKey(sortKey);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setGroupAlertBehavior(original.getGroupAlertBehavior());
            long timeout = original.getTimeoutAfter();
            if (timeout > 0L) {
                builder.setTimeoutAfter(timeout);
            }
        }
        if (original.contentIntent != null) {
            builder.setContentIntent(original.contentIntent);
        }
        if (original.deleteIntent != null) {
            builder.setDeleteIntent(original.deleteIntent);
        }
        if (original.category != null) {
            builder.setCategory(original.category);
        }
        return builder.build();
    }

    private static String resolveAppLabel(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            if (pm != null && context.getApplicationInfo() != null) {
                CharSequence label = pm.getApplicationLabel(context.getApplicationInfo());
                if (label != null && label.length() > 0) {
                    return label.toString();
                }
            }
        } catch (Throwable ignored) {
            // Fall through to default label.
        }
        return "Locket";
    }
}
