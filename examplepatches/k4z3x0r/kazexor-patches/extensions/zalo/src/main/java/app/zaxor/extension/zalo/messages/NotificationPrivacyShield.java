/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Notification;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Privacy shield for Zalo notifications right before {@code NotificationManager.notify}:
 * <ul>
 *   <li>{@link #MODE_OFF} (0): untouched.</li>
 *   <li>{@link #MODE_LOCK_SCREEN} (1): hides sensitive previews on the lock screen — uses
 *       {@link Notification#VISIBILITY_PRIVATE} + redacted {@code publicVersion} when Android's
 *       lock-screen redaction is enabled, and falls back to {@link Notification#VISIBILITY_SECRET}
 *       when Android's default {@code lock_screen_allow_private_notifications == 1} would otherwise
 *       expose full previews on the lock screen.</li>
 *   <li>{@link #MODE_STEALTH_ALL} (2): replaces the outgoing notification with a freshly constructed
 *       clean {@link Notification} containing only safe operational fields (small icon, tap/delete
 *       intents, timestamp, alert flags) and generic "Zalo / New message" copy — stripping avatars
 *       ({@code mLargeIcon}), conversation shortcuts, bubbles, {@code MessagingStyle}/{@code Person}
 *       extras, inline reply actions, custom {@code RemoteViews}, and Auto/Wear extensions.</li>
 * </ul>
 * Active incoming calls, alarms, and ongoing/foreground-service notifications are strictly exempted;
 * missed-call notifications are NOT exempted so caller identity never leaks.
 */
public final class NotificationPrivacyShield {
    private NotificationPrivacyShield() { }

    private static final String TAG = "NotificationPrivacyShield";

    public static final int MODE_OFF = 0;
    public static final int MODE_LOCK_SCREEN = 1;
    public static final int MODE_STEALTH_ALL = 2;

    public static int normalizeMode(int mode) {
        if (mode == MODE_LOCK_SCREEN || mode == MODE_STEALTH_ALL) return mode;
        return MODE_OFF;
    }

    public static int resolveEffectiveMode(int rawMode, boolean masterPaused) {
        return masterPaused ? MODE_OFF : normalizeMode(rawMode);
    }

    public static int currentMode(Context context) {
        if (app.zaxor.extension.zalo.settings.LocalPolicy.shield(context) == 2) return 2;
        if (context == null) return MODE_OFF;
        return resolveEffectiveMode(
            ZaxorPrefs.integer(context, ZaxorPrefs.NOTIFICATION_PRIVACY_MODE, MODE_OFF),
            ZaxorPrefs.isMasterPaused(context));
    }

    /**
     * Pure exemption predicate for unit tests: active incoming calls, alarms, and ongoing/foreground
     * events are never masked; missed calls are intentionally NOT exempted.
     */
    public static boolean shouldExempt(int flags, String category, boolean hasFullScreenIntent,
            String extraType, String channelId) {
        if ((flags & (Notification.FLAG_ONGOING_EVENT | Notification.FLAG_FOREGROUND_SERVICE)) != 0) {
            return true;
        }
        if (hasFullScreenIntent) return true;
        if (Notification.CATEGORY_CALL.equals(category) || Notification.CATEGORY_ALARM.equals(category)) {
            return true;
        }
        String lowType = safe(extraType).toLowerCase(Locale.ROOT);
        String lowChannel = safe(channelId).toLowerCase(Locale.ROOT);
        if (lowType.contains("miss_call") || lowType.contains("missed") || lowChannel.contains("miss")) {
            return false;
        }
        return NotificationHistory.CAT_CALL.equals(
            NotificationHistory.classifyCategory(safe(extraType), safe(channelId)));
    }

    /**
     * Pure lock-screen visibility selector: when the OS allows private content on the lock screen
     * (Android 11-15 default), {@link Notification#VISIBILITY_PRIVATE} is ignored by SystemUI, so
     * {@link Notification#VISIBILITY_SECRET} is returned to guarantee zero lock-screen leakage.
     */
    public static int resolveLockScreenVisibility(boolean osAllowsPrivateOnLockScreen) {
        return osAllowsPrivateOnLockScreen ? Notification.VISIBILITY_SECRET : Notification.VISIBILITY_PRIVATE;
    }

    /**
     * Hooked immediately before Zalo dispatches to {@code NotificationManager.notify}; returns either
     * the original (Mode 0 / Mode 1 / exempt) or a freshly built clean stealth {@link Notification} (Mode 2).
     */
    private static final ThreadLocal<java.lang.ref.WeakReference<Object>> POST_MODEL_CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Notification> SUPPRESSED_ORIGINAL = new ThreadLocal<>();

    /** Called immediately on the skip path so later host bookkeeping retains its original input. */
    public static Notification takeSuppressedOriginal() {
        Notification original = SUPPRESSED_ORIGINAL.get();
        SUPPRESSED_ORIGINAL.remove();
        return original;
    }

    /** Fallback entry hook when {@code p3} is a high register ({@code >= 16}) at dispatch site. */
    public static void enterPostContext(Object notifModel) {
        if (notifModel == null) {
            POST_MODEL_CONTEXT.remove();
        } else {
            POST_MODEL_CONTEXT.set(new java.lang.ref.WeakReference<>(notifModel));
        }
    }

    /** Getter of the field serialized as EXTRA_KEY_SUB_TYPE; meaningful as an ID only for chat types. */
    private static String bakedCidGetter() {
        return "";
    }

    static String extractCidViaGetter(Object model, String methodName) {
        if (model == null || methodName == null || methodName.isEmpty()) return null;
        try {
            for (Class<?> c = model.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Method m = c.getDeclaredMethod(methodName);
                    m.setAccessible(true);
                    Object val = m.invoke(model);
                    return val instanceof String ? (String) val : null;
                } catch (NoSuchMethodException ignored) { }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static String extractCidFromModel(Object model) {
        return extractCidViaGetter(model, bakedCidGetter());
    }

    @SuppressWarnings("deprecation")
    public static Notification apply(int notificationId, Notification notification) {
        java.lang.ref.WeakReference<Object> ref = POST_MODEL_CONTEXT.get();
        POST_MODEL_CONTEXT.remove();
        return apply(notificationId, notification, ref != null ? ref.get() : null);
    }

    @SuppressWarnings("deprecation")
    public static Notification apply(int notificationId, Notification notification, Object notifModel) {
        SUPPRESSED_ORIGINAL.remove();
        if (notification == null) return null;
        try {
            Context context = ZaloEnv.appContext(Patch.NOTIFICATION_PRIVACY_SHIELD);
            int mode = currentMode(context);
            if (context == null) return notification;
            boolean lockedChat = isLockedChatNotification(context, notification, notifModel);
            if (mode != MODE_STEALTH_ALL && lockedChat) {
                mode = MODE_STEALTH_ALL;
            }

            Bundle extras = notification.extras;
            String extraType = extras == null ? "" : safe(extras.getString("EXTRA_KEY_TYPE"));
            String channelId = Build.VERSION.SDK_INT >= 26 ? safe(notification.getChannelId()) : "";
            boolean exempt = shouldExempt(notification.flags, notification.category,
                    notification.fullScreenIntent != null, extraType, channelId);
            if (!exempt && app.zaxor.extension.zalo.settings.LocalNotificationRules.isApplied()
                    && app.zaxor.extension.zalo.settings.LocalNotificationRules.suppressMessageAlert(
                        context, visibleConversationId(context, notification, notifModel))) {
                SUPPRESSED_ORIGINAL.set(notification);
                return null;
            }
            if (!exempt && mode != MODE_STEALTH_ALL) {
                notification = app.zaxor.extension.zalo.settings.ConversationTools.group(notification, notifModel);
            }

            if (mode == MODE_OFF) {
                Notification expanded = app.zaxor.extension.zalo.chat.ChatHeadAction.maybeAutoExpandIncomingBubble(
                    context, notification, exempt, false);
                return ZaloDynamicIsland.enhanceNotification(context, expanded, false);
            }
            if (exempt) {
                return ZaloDynamicIsland.enhanceNotification(context, notification, false);
            }

            boolean vietnamese = ZaloEnv.isVietnamese(Patch.NOTIFICATION_PRIVACY_SHIELD, context);
            String maskedTitle = "Zalo";
            String maskedBody = vietnamese ? "Bạn có tin nhắn mới" : "New message";
            boolean osAllowsPrivate = isOsLockScreenPrivateAllowed(context);
            int lockVisibility = resolveLockScreenVisibility(osAllowsPrivate);

            Notification redactedPublic = buildCleanNotification(
                context, notification, channelId, maskedTitle, maskedBody, false, Notification.VISIBILITY_PUBLIC, null);

            if (mode == MODE_LOCK_SCREEN) {
                notification = app.zaxor.extension.zalo.chat.ChatHeadAction.maybeAutoExpandIncomingBubble(
                    context, notification, false, false);
                notification.visibility = lockVisibility;
                notification.publicVersion = redactedPublic;
                ZaxorLog.i(Patch.NOTIFICATION_PRIVACY_SHIELD, TAG,
                    "lock-screen masked id=" + notificationId + " vis=" + lockVisibility);
                return ZaloDynamicIsland.enhanceNotification(context, notification, false);
            }

            // Mode 2 (Stealth everywhere): build a brand-new Notification containing ONLY safe operational
            // fields so mLargeIcon, shortcutId, bubbleMetadata, locusId, MessagingStyle, Person,
            // actions, RemoteViews, and Auto/Wear extensions cannot leak sender identity or content.
            Notification stealth = buildCleanNotification(
                context, notification, channelId, maskedTitle, maskedBody, true, lockVisibility, redactedPublic);
            ZaxorLog.i(Patch.NOTIFICATION_PRIVACY_SHIELD, TAG,
                "stealth rebuilt id=" + notificationId + " vis=" + lockVisibility);
            return ZaloDynamicIsland.enhanceNotification(context, stealth, true);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_PRIVACY_SHIELD, TAG, "privacy shield apply failed", failure);
            return notification;
        }
    }

    static boolean isLockedChatNotificationExtras(Context context, Notification notification) {
        if (context == null || notification == null) return false;
        try {
            String cid = Build.VERSION.SDK_INT >= 26 ? notification.getShortcutId() : null;
            if (cid != null && !cid.isEmpty()
                    && app.zaxor.extension.zalo.passcode.BiometricLock.shouldRedactNotificationForChat(context, cid)) {
                return true;
            }
            Bundle extras = notification.extras;
            if (extras != null) {
                for (String key : new String[] { "EXTRA_KEY_SUB_TYPE", "cid", "uid", "EXTRA_KEY_UID", "fromUid", "ownerId" }) {
                    String val = extras.getString(key);
                    if (val != null && !val.isEmpty()
                            && app.zaxor.extension.zalo.passcode.BiometricLock.shouldRedactNotificationForChat(context, val)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private static boolean isLockedChatNotification(Context context, Notification notification, Object notifModel) {
        try {
            String modelCid = hasConversationSubtype(notification) ? extractCidFromModel(notifModel) : null;
            if (modelCid != null && !modelCid.isEmpty()
                    && app.zaxor.extension.zalo.passcode.BiometricLock.shouldRedactNotificationForChat(context, modelCid)) {
                return true;
            }
            return isLockedChatNotificationExtras(context, notification);
        } catch (Throwable ignored) { }
        return false;
    }

    public static boolean hasConversationSubtype(Notification notification) {
        if (notification == null || notification.extras == null) return false;
        String type = notification.extras.getString("EXTRA_KEY_TYPE");
        return groupableMessageType(type) || "hidden".equals(type);
    }

    static boolean groupableMessageType(String type) {
        return "chat_1_1".equals(type) || "chat_group".equals(type);
    }

    /** Group only visible direct/group messages identified by the bound stock notification model. */
    public static String visibleConversationId(Context context, Notification notification, Object model) {
        if (context == null || notification == null || notification.extras == null) return null;
        String type = notification.extras.getString("EXTRA_KEY_TYPE");
        if (!groupableMessageType(type)) return null;
        String id = extractCidFromModel(model);
        if (id == null || id.isEmpty() || isLockedChatNotification(context, notification, model)) return null;
        return id;
    }

    private static boolean isOsLockScreenPrivateAllowed(Context context) {
        try {
            return Settings.Secure.getInt(
                context.getContentResolver(), "lock_screen_allow_private_notifications", 1) != 0;
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    @SuppressWarnings("deprecation")
    private static Notification buildCleanNotification(Context context, Notification source,
            String channelId, String title, String body, boolean copyOperationalFields,
            int visibility, Notification publicVersion) {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 && !channelId.isEmpty()
            ? new Notification.Builder(context, channelId)
            : new Notification.Builder(context);
        Icon smallIcon = source.getSmallIcon();
        if (smallIcon != null) {
            builder.setSmallIcon(smallIcon);
        } else if (source.icon != 0) {
            builder.setSmallIcon(source.icon);
        } else {
            builder.setSmallIcon(android.R.drawable.stat_notify_chat);
        }
        builder.setContentTitle(title);
        builder.setContentText(body);
        builder.setTicker(body);
        builder.setWhen(source.when > 0 ? source.when : System.currentTimeMillis());
        builder.setShowWhen(true);
        builder.setAutoCancel((source.flags & Notification.FLAG_AUTO_CANCEL) != 0);
        builder.setVisibility(visibility);
        if (source.color != 0) {
            builder.setColor(source.color);
        }
        if (publicVersion != null) {
            builder.setPublicVersion(publicVersion);
        }
        if (copyOperationalFields) {
            if (source.contentIntent != null) builder.setContentIntent(source.contentIntent);
            if (source.deleteIntent != null) builder.setDeleteIntent(source.deleteIntent);
            if (source.category != null) builder.setCategory(source.category);
            builder.setOnlyAlertOnce((source.flags & Notification.FLAG_ONLY_ALERT_ONCE) != 0);
            if (Build.VERSION.SDK_INT < 26) {
                if (source.sound != null) builder.setSound(source.sound);
                if (source.vibrate != null) builder.setVibrate(source.vibrate);
                builder.setDefaults(source.defaults);
                builder.setPriority(source.priority);
            }
        }
        return builder.build();
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
