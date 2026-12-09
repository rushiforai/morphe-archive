// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketNotificationPrivacy.java
// Java / Android API 26+ / Live push notification content masking & lockscreen privacy shield

package io.github.ryuuseiakira.locket.extension;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Masks sensitive sender names, DM bodies, captions, and preview bitmaps on incoming Locket push
 * notifications while preserving notification channel, grouping, icon, badge count, timestamp, and
 * tap {@code contentIntent}.
 *
 * <p>Supports two live modes:
 * <ul>
 *   <li>{@link #MODE_LOCKSCREEN}: attaches a redacted {@code publicVersion} and marks the
 *       notification {@link Notification#VISIBILITY_PRIVATE}; when the device is currently locked
 *       and Android's system setting allows private notifications on the lockscreen, returns the
 *       masked notification directly, and registers an {@link Intent#ACTION_SCREEN_OFF} receiver to
 *       re-post any unlocked active Locket notifications with their {@code publicVersion} the
 *       instant the screen turns off.</li>
 *   <li>{@link #MODE_ALWAYS}: replaces the posted {@link Notification} itself with the sanitized
 *       placeholder so previews remain hidden on both lockscreen and unlocked shade (failing closed
 *       if builder reconstruction fails).</li>
 * </ul>
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketNotificationPrivacy {

    public static final String MODE_LOCKSCREEN = "lockscreen";
    public static final String MODE_ALWAYS = "always";

    public static final String TEXT_GENERIC = "generic";
    public static final String TEXT_MINIMAL = "minimal";
    public static final String TEXT_DOTS = "dots";

    public static final String EXTRA_MASKED = "io.github.ryuuseiakira.locket.MASKED";
    private static final String EXTRA_RESTORE_TOKEN = "io.github.ryuuseiakira.locket.RESTORE_TOKEN";
    private static final AtomicLong RESTORE_TOKEN_SEQ = new AtomicLong(0L);

    private static final String EXTRA_ANDROID_APP_INFO = "android.appInfo";
    private static final int MAX_RESTORE_CACHE_ENTRIES = 25;
    private static final Object RECEIVER_LOCK = new Object();
    private static final Object RESTORE_CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, CachedOriginal> RESTORE_CACHE =
            new LinkedHashMap<String, CachedOriginal>(MAX_RESTORE_CACHE_ENTRIES + 1, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedOriginal> eldest) {
                    return size() > MAX_RESTORE_CACHE_ENTRIES;
                }
            };
    private static volatile boolean screenOffReceiverRegistered;

    private static final class CachedOriginal {
        final String tag;
        final int id;
        final Notification original;

        CachedOriginal(String tag, int id, Notification original) {
            this.tag = tag;
            this.id = id;
            this.original = original;
        }
    }

    private LocketNotificationPrivacy() {
    }

    /** Returns {@code true} if {@code notification} has already been masked by {@link LocketNotificationPrivacy}. */
    public static boolean isMaskedNotification(Notification notification) {
        return notification != null
                && notification.extras != null
                && notification.extras.getBoolean(EXTRA_MASKED, false);
    }

    /** Pure deterministic mode normalizer shared by runtime hooks and unit tests. */
    public static String normalizeMode(String raw) {
        if (MODE_ALWAYS.equalsIgnoreCase(raw)) {
            return MODE_ALWAYS;
        }
        return MODE_LOCKSCREEN;
    }

    /** Pure deterministic placeholder message resolver shared by runtime hooks and unit tests. */
    public static String resolvePlaceholderBody(String textPreset) {
        if (TEXT_MINIMAL.equalsIgnoreCase(textPreset)) {
            return "New notification";
        }
        if (TEXT_DOTS.equalsIgnoreCase(textPreset)) {
            return "\u2022 \u2022 \u2022";
        }
        return "New Locket activity";
    }

    /** Hooked from {@code NotificationWorker}'s shared notify helper {@code (Context, Map, Notification)}. */
    public static Notification sanitizeWorkerNotification(
            Context context,
            Map<?, ?> data,
            Notification original
    ) {
        return sanitizeSimpleNotification(context, original);
    }

    /** Hooked from Firebase Messaging's background display helper where only {@link Notification} is in scope. */
    public static Notification sanitizeNotificationWithAppContext(Notification original) {
        return sanitizeSimpleNotification(LocketLifecycle.getAppContext(), original);
    }

    /** Hooked from {@code NotificationHandler}'s fallback notification method. */
    public static Notification sanitizeSimpleNotification(Context context, Notification original) {
        if (context == null || original == null) {
            return original;
        }
        LocketPatchesSettings.init(context);
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
            return original;
        }
        String mode = normalizeMode(
                LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_MODE));
        String textPreset = LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_TEXT);
        String placeholderBody = resolvePlaceholderBody(textPreset);
        try {
            Notification masked = buildSanitizedNotification(context, original, placeholderBody);
            if (masked == null) {
                return MODE_ALWAYS.equals(mode)
                        ? scrubInPlaceFailClosed(context, original, placeholderBody)
                        : original;
            }
            if (MODE_ALWAYS.equals(mode)) {
                LocketPatchesLogger.debug("NotifPrivacy", "Applied full stealth mask to notification");
                return masked;
            }
            ensureScreenOffReceiverRegistered(context);
            boolean allowPrivateOnLockscreen = doesSystemLockscreenAllowPrivate(context);
            // If the screen is currently locked and the OS allows sensitive content on lockscreen
            // (Android default), return the masked notification directly so lockscreen never leaks,
            // and cache the original under a restore token so ACTION_USER_PRESENT restores it on unlock.
            if (allowPrivateOnLockscreen && isKeyguardCurrentlyLocked(context)) {
                original.visibility = Notification.VISIBILITY_PRIVATE;
                original.publicVersion = masked;
                String token = "locked_" + RESTORE_TOKEN_SEQ.incrementAndGet();
                if (masked.extras == null) {
                    masked.extras = new Bundle();
                }
                masked.extras.putString(EXTRA_RESTORE_TOKEN, token);
                synchronized (RESTORE_CACHE_LOCK) {
                    RESTORE_CACHE.put(token, new CachedOriginal(null, 0, original));
                }
                LocketPatchesLogger.debug("NotifPrivacy", "Locked with system redaction off; applied direct lockscreen mask");
                return masked;
            }
            original.visibility = Notification.VISIBILITY_PRIVATE;
            original.publicVersion = masked;
            LocketPatchesLogger.debug("NotifPrivacy", "Attached private lockscreen shield to notification");
            return original;
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("NotifPrivacy", "Sanitize error: " + ex.getClass().getSimpleName());
            if (MODE_ALWAYS.equals(mode)) {
                return scrubInPlaceFailClosed(context, original, placeholderBody);
            }
            return original;
        }
    }

    /**
     * Ensures the dynamic {@link Intent#ACTION_SCREEN_OFF} + {@link Intent#ACTION_USER_PRESENT}
     * receiver is registered whenever {@code MODE_LOCKSCREEN} is active (re-checking OS settings
     * inside {@code onReceive} so mid-session setting flips take effect immediately).
     */
    static void ensureScreenOffReceiverIfNeeded(Context context) {
        if (context == null || screenOffReceiverRegistered) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
            return;
        }
        String mode = normalizeMode(
                LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_MODE));
        if (MODE_LOCKSCREEN.equals(mode)) {
            ensureScreenOffReceiverRegistered(context);
        }
    }

    private static void ensureScreenOffReceiverRegistered(Context context) {
        if (screenOffReceiverRegistered || context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        final Context target = app != null ? app : context;
        synchronized (RECEIVER_LOCK) {
            if (screenOffReceiverRegistered) {
                return;
            }
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (ctx == null || intent == null) {
                        return;
                    }
                    String action = intent.getAction();
                    if (Intent.ACTION_SCREEN_OFF.equals(action)) {
                        maskActiveNotificationsOnScreenOff(ctx);
                    } else if (Intent.ACTION_USER_PRESENT.equals(action)) {
                        restoreNotificationsOnUserPresent(ctx);
                    }
                }
            };
            try {
                IntentFilter filter = new IntentFilter();
                filter.addAction(Intent.ACTION_SCREEN_OFF);
                filter.addAction(Intent.ACTION_USER_PRESENT);
                if (Build.VERSION.SDK_INT >= 33) {
                    // Context.RECEIVER_NOT_EXPORTED == 4 (reflective so it compiles on any compileSdk >= 26).
                    Method reg = Context.class.getMethod(
                            "registerReceiver",
                            BroadcastReceiver.class,
                            IntentFilter.class,
                            int.class
                    );
                    reg.invoke(target, receiver, filter, Integer.valueOf(4));
                } else {
                    target.registerReceiver(receiver, filter);
                }
                screenOffReceiverRegistered = true;
                LocketPatchesLogger.debug("NotifPrivacy", "Registered screen-off/unlock active notification shield");
            } catch (Throwable t) {
                LocketPatchesLogger.warn("NotifPrivacy", "Failed to register screen-off/unlock receiver: " + t.getMessage());
            }
        }
    }

    private static void maskActiveNotificationsOnScreenOff(Context context) {
        try {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
                return;
            }
            String mode = normalizeMode(
                    LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_MODE));
            if (!MODE_LOCKSCREEN.equals(mode) || !doesSystemLockscreenAllowPrivate(context)) {
                return;
            }
            Object rawService = context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (!(rawService instanceof NotificationManager)) {
                return;
            }
            NotificationManager nm = (NotificationManager) rawService;
            StatusBarNotification[] active = nm.getActiveNotifications();
            if (active == null || active.length == 0) {
                return;
            }
            String placeholderBody = resolvePlaceholderBody(
                    LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_TEXT));
            int maskedCount = 0;
            for (StatusBarNotification sbn : active) {
                if (sbn == null) {
                    continue;
                }
                Notification current = sbn.getNotification();
                if (current == null || isMaskedNotification(current)) {
                    continue;
                }
                Notification redacted = current.publicVersion != null
                        ? current.publicVersion
                        : buildSanitizedNotification(context, current, placeholderBody);
                if (redacted == null) {
                    continue;
                }
                markMaskedExtra(redacted);
                redacted.publicVersion = null;
                redacted.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
                synchronized (RESTORE_CACHE_LOCK) {
                    RESTORE_CACHE.put(
                            restoreCacheKey(sbn.getTag(), sbn.getId()),
                            new CachedOriginal(sbn.getTag(), sbn.getId(), current)
                    );
                }
                nm.notify(sbn.getTag(), sbn.getId(), redacted);
                maskedCount++;
            }
            if (maskedCount > 0) {
                LocketPatchesLogger.debug("NotifPrivacy",
                        "Masked " + maskedCount + " active notification(s) on screen off");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("NotifPrivacy", "Screen-off notification mask skipped: " + ex.getMessage());
        }
    }

    private static void restoreNotificationsOnUserPresent(Context context) {
        final Map<String, CachedOriginal> cachedMap;
        synchronized (RESTORE_CACHE_LOCK) {
            if (RESTORE_CACHE.isEmpty()) {
                return;
            }
            cachedMap = new LinkedHashMap<>(RESTORE_CACHE);
            RESTORE_CACHE.clear();
        }
        try {
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
                String mode = normalizeMode(
                        LocketPatchesSettings.getOptionString(LocketPatchOption.NOTIF_PRIVACY_MODE));
                if (MODE_ALWAYS.equals(mode)) {
                    return;
                }
            }
            Object rawService = context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (!(rawService instanceof NotificationManager)) {
                return;
            }
            NotificationManager nm = (NotificationManager) rawService;
            StatusBarNotification[] active = nm.getActiveNotifications();
            if (active == null || active.length == 0) {
                return;
            }
            Set<String> activeMaskedKeys = new HashSet<>();
            Map<String, StatusBarNotification> activeByToken = new HashMap<>();
            for (StatusBarNotification sbn : active) {
                if (sbn != null && isMaskedNotification(sbn.getNotification())) {
                    activeMaskedKeys.add(restoreCacheKey(sbn.getTag(), sbn.getId()));
                    Bundle ex = sbn.getNotification().extras;
                    if (ex != null) {
                        String tok = ex.getString(EXTRA_RESTORE_TOKEN);
                        if (tok != null && !tok.isEmpty()) {
                            activeByToken.put(tok, sbn);
                        }
                    }
                }
            }
            int restoredCount = 0;
            for (Map.Entry<String, CachedOriginal> item : cachedMap.entrySet()) {
                String mapKey = item.getKey();
                CachedOriginal entry = item.getValue();
                Notification original = entry != null ? entry.original : null;
                if (original == null) {
                    continue;
                }
                StatusBarNotification tokenMatch = activeByToken.get(mapKey);
                if (tokenMatch != null) {
                    original.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
                    nm.notify(tokenMatch.getTag(), tokenMatch.getId(), original);
                    restoredCount++;
                    continue;
                }
                if (mapKey.startsWith("locked_")) {
                    continue;
                }
                String key = restoreCacheKey(entry.tag, entry.id);
                if (!activeMaskedKeys.contains(key)) {
                    continue;
                }
                original.flags |= Notification.FLAG_ONLY_ALERT_ONCE;
                nm.notify(entry.tag, entry.id, original);
                restoredCount++;
            }
            if (restoredCount > 0) {
                LocketPatchesLogger.debug("NotifPrivacy",
                        "Restored " + restoredCount + " notification(s) on device unlock");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("NotifPrivacy", "Unlock notification restore skipped: " + ex.getMessage());
        }
    }

    private static String restoreCacheKey(String tag, int id) {
        return (tag != null ? tag : "") + "#" + id;
    }

    private static void markMaskedExtra(Notification notification) {
        if (notification == null) {
            return;
        }
        if (notification.extras == null) {
            notification.extras = new Bundle();
        }
        notification.extras.putBoolean(EXTRA_MASKED, true);
    }

    private static boolean isKeyguardCurrentlyLocked(Context context) {
        try {
            KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isKeyguardLocked();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean doesSystemLockscreenAllowPrivate(Context context) {
        try {
            int allowPrivate = Settings.Secure.getInt(
                    context.getContentResolver(),
                    "lock_screen_allow_private_notifications",
                    1
            );
            return allowPrivate != 0;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Fail-closed fallback for Always Stealth mode if Notification.Builder reconstruction fails. */
    @SuppressWarnings("deprecation")
    private static Notification scrubInPlaceFailClosed(
            Context context,
            Notification original,
            String placeholderBody
    ) {
        Notification target = original;
        try {
            Bundle clean = new Bundle();
            if (target.extras != null) {
                Parcelable appInfo = target.extras.getParcelable(EXTRA_ANDROID_APP_INFO);
                if (appInfo != null) {
                    clean.putParcelable(EXTRA_ANDROID_APP_INFO, appInfo);
                }
            }
            clean.putCharSequence(Notification.EXTRA_TITLE, resolveAppLabel(context));
            clean.putCharSequence(Notification.EXTRA_TEXT, placeholderBody);
            clean.putBoolean(EXTRA_MASKED, true);
            target.extras = clean;

            target.visibility = Notification.VISIBILITY_SECRET;
            target.tickerText = placeholderBody;
            target.actions = null;
            target.largeIcon = null;
            target.publicVersion = null;
            target.contentView = null;
            target.bigContentView = null;
            target.headsUpContentView = null;

            if (context != null && target.getLargeIcon() != null) {
                try {
                    Notification rebuilt = Notification.Builder.recoverBuilder(context, target)
                            .setLargeIcon((Icon) null)
                            .setPublicVersion(null)
                            .setVisibility(Notification.VISIBILITY_SECRET)
                            .setContentTitle(resolveAppLabel(context))
                            .setContentText(placeholderBody)
                            .build();
                    if (rebuilt != null) {
                        rebuilt.actions = null;
                        rebuilt.largeIcon = null;
                        rebuilt.publicVersion = null;
                        rebuilt.contentView = null;
                        rebuilt.bigContentView = null;
                        rebuilt.headsUpContentView = null;
                        target = rebuilt;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (target.getLargeIcon() != null) {
                clearLargeIconFieldReflective(target);
            }
        } catch (Throwable ignored) {
            // Keep minimal fail-closed state.
        }
        return target;
    }

    private static void clearLargeIconFieldReflective(Notification notification) {
        try {
            Field f = Notification.class.getDeclaredField("mLargeIcon");
            f.setAccessible(true);
            f.set(notification, null);
        } catch (Throwable ignored) {
        }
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
        if (original.number > 0) {
            builder.setNumber(original.number);
        }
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
        Bundle maskedExtras = new Bundle();
        maskedExtras.putBoolean(EXTRA_MASKED, true);
        builder.addExtras(maskedExtras);
        return builder.build();
    }

    private static String resolveAppLabel(Context context) {
        if (context == null) {
            return "Locket";
        }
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
