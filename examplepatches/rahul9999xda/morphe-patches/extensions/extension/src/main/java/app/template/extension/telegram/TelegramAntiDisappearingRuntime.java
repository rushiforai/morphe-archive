package app.template.extension.telegram;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Runtime callbacks used exclusively by the Anti-disappearing media patch.
 * A positive Telegram TTL is authoritative even if a version-specific obfuscated
 * MessageObject classifier changes or is unavailable.
 */
public final class TelegramAntiDisappearingRuntime {
    private static final String TAG = "TelegramAntiDisappearingRuntime";

    private TelegramAntiDisappearingRuntime() { }

    /** Telegram 13.4.4 Android/Web stores the active MessageObject in g0; l4() classifies expiring media. */
    public static void runTelegramSecretMediaCloseCallback(Object viewer, Runnable callback) {
        run(viewer, callback, "g0", "l4", "Telegram 13.4.4");
    }

    private static void run(Object viewer, Runnable callback, String messageFieldName,
                            String classifierMethodName, String profile) {
        if (callback == null) {
            android.util.Log.w(TAG, profile + " expiry callback was null");
            return;
        }
        boolean expiringMedia = isExpiringMedia(viewer, messageFieldName, classifierMethodName, profile);
        android.util.Log.i(TAG, profile + " expiry callback protected=" + expiringMedia
                + " viewer=" + (viewer == null ? "null" : viewer.getClass().getName()));
        if (expiringMedia) {
            android.util.Log.i(TAG, "Suppressed " + profile + " expiry callback");
            return;
        }
        android.util.Log.w(TAG, profile + " expiry callback allowed to run; no expiring-media TTL was found");
        callback.run();
    }

    private static boolean isExpiringMedia(Object viewer, String messageFieldName,
                                           String classifierMethodName, String profile) {
        if (viewer == null) {
            android.util.Log.w(TAG, profile + " viewer was null during expiry classification");
            return false;
        }

        Object message = null;
        boolean classifierResult = false;
        try {
            Field messageField = findField(viewer.getClass(), messageFieldName);
            if (messageField == null) {
                android.util.Log.w(TAG, profile + " active message field not found: "
                        + viewer.getClass().getName() + "." + messageFieldName);
            } else {
                message = messageField.get(viewer);
            }
            if (message == null) {
                android.util.Log.w(TAG, profile + " active MessageObject was null in " + messageFieldName);
            } else {
                Method classifier = findMethod(message.getClass(), classifierMethodName);
                if (classifier == null) {
                    android.util.Log.w(TAG, profile + " classifier not found: "
                            + message.getClass().getName() + "." + classifierMethodName);
                } else {
                    classifier.setAccessible(true);
                    classifierResult = Boolean.TRUE.equals(classifier.invoke(message));
                }
            }
        } catch (Throwable error) {
            android.util.Log.e(TAG, profile + " version-specific classifier failed; checking native TTL fields", error);
        }

        // l4 is MessageObject.isSecretMedia(); n5 is only needDrawBluredPreview().
        // A chat auto-delete timer must not mask a separate media-owned timer.
        long ttlPeriod = 0L;
        long mediaTtlSeconds = 0L;
        try {
            Object owner = findTlrpcMessageOwner(message);
            if (owner != null) {
                ttlPeriod = readNumber(owner, "ttl_period");
                Field mediaField = findField(owner.getClass(), "media");
                Object media = mediaField == null ? null : mediaField.get(owner);
                if (media != null) mediaTtlSeconds = readNumber(media, "ttl_seconds");
            }
        } catch (Throwable error) {
            android.util.Log.w(TAG, profile + " native TTL fallback could not read message fields", error);
        }

        boolean chatTimer = ttlPeriod > 0L;
        boolean mediaTimer = mediaTtlSeconds > 0L;
        boolean mediaOnlyTimer = mediaTimer && !chatTimer;
        boolean protectedMedia = classifierResult || mediaTimer;
        android.util.Log.i(TAG, profile + " expiry classification: isSecretMedia=" + classifierResult
                + ", chat.ttl_period=" + ttlPeriod + ", media.ttl_seconds=" + mediaTtlSeconds
                + ", mediaOnlyTimer=" + mediaOnlyTimer + ", protected=" + protectedMedia);
        if (protectedMedia && isSecretChat(message)) {
            android.util.Log.i(TAG, profile + " secret-chat media remains stock; expiry callback allowed");
            return false;
        }
        return protectedMedia;
    }



    /** Do not start the timer or send an opened mark for received timed media in ordinary chats. */
    public static boolean holdAndroid(Object message) {
        return holdReceivedTimedMedia(message, "gb3", "Telegram Android 13.4.4");
    }

    public static boolean holdWeb(Object message) {
        return holdReceivedTimedMedia(message, "db3", "Telegram Web 13.4.4");
    }

    /** Skip the local expired-media cleanup for ordinary chats; secret chats stay stock. */
    public static boolean keepStoredAndroid(long dialogId) {
        return keepStoredTimedMedia(dialogId, "gb3", "Telegram Android 13.4.4");
    }

    public static boolean keepStoredWeb(long dialogId) {
        return keepStoredTimedMedia(dialogId, "db3", "Telegram Web 13.4.4");
    }

    private static boolean holdReceivedTimedMedia(Object message, String dialogClass, String profile) {
        if (message == null) return false;
        try {
            Field owner = findField(message.getClass(), "k");
            if (owner == null || owner.get(message) == null) return false;
            Method outgoing = findMethod(message.getClass(), "O3");
            Method secretMedia = findMethod(message.getClass(), "l4");
            Method getDialogId = findMethod(message.getClass(), "A0");
            if (outgoing == null || secretMedia == null || getDialogId == null) return false;
            if (Boolean.TRUE.equals(outgoing.invoke(message))) return false;
            if (!Boolean.TRUE.equals(secretMedia.invoke(message))) return false;
            long dialogId = ((Number) getDialogId.invoke(message)).longValue();
            if (isEncryptedDialog(dialogId, dialogClass, message.getClass().getClassLoader())) {
                android.util.Log.i(TAG, profile + " secret-chat timed media remains stock");
                return false;
            }
            android.util.Log.i(TAG, profile + " retained received timed media before timer/opened mark; dialog=" + dialogId);
            return true;
        } catch (Throwable error) {
            android.util.Log.w(TAG, profile + " timed-media classification failed; leaving stock behavior", error);
            return false;
        }
    }

    private static boolean keepStoredTimedMedia(long dialogId, String dialogClass, String profile) {
        try {
            if (isEncryptedDialog(dialogId, dialogClass, Thread.currentThread().getContextClassLoader())) {
                android.util.Log.i(TAG, profile + " secret-chat storage cleanup remains stock; dialog=" + dialogId);
                return false;
            }
            android.util.Log.i(TAG, profile + " kept expired timed media in local storage; dialog=" + dialogId);
            return true;
        } catch (Throwable error) {
            android.util.Log.w(TAG, profile + " storage dialog classification failed; leaving cleanup stock", error);
            return false;
        }
    }

    private static boolean isSecretChat(Object message) {
        if (message == null) return true;
        try {
            Field owner = findField(message.getClass(), "k");
            if (owner == null || owner.get(message) == null) return true;
            Method getDialogId = findMethod(message.getClass(), "A0");
            if (getDialogId == null) return true;
            long dialogId = ((Number) getDialogId.invoke(message)).longValue();
            String messageClass = message.getClass().getName();
            String dialogClass = "zz6".equals(messageClass) ? "gb3"
                    : ("e07".equals(messageClass) ? "db3" : null);
            return isEncryptedDialog(dialogId, dialogClass, message.getClass().getClassLoader());
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not identify secret-chat ownership; leaving expiry stock", error);
            return true;
        }
    }

    private static boolean isEncryptedDialog(long dialogId, String dialogClass, ClassLoader loader) throws Exception {
        if (dialogClass == null) return true;
        ClassLoader effective = loader != null ? loader : TelegramAntiDisappearingRuntime.class.getClassLoader();
        Class<?> type = Class.forName(dialogClass, false, effective);
        Method encrypted = findMethod(type, "B", long.class);
        if (encrypted == null) throw new NoSuchMethodException(dialogClass + ".B(long)");
        return Boolean.TRUE.equals(encrypted.invoke(null, dialogId));
    }

    private static Object findTlrpcMessageOwner(Object messageObject) {
        if (messageObject == null) return null;
        for (Class<?> current = messageObject.getClass(); current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                Class<?> fieldType = field.getType();
                if (!fieldType.getName().startsWith("org.telegram.tgnet.TLRPC$")) continue;
                if (findField(fieldType, "ttl_period") == null || findField(fieldType, "media") == null) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(messageObject);
                    if (value != null) return value;
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static long readNumber(Object target, String name) {
        if (target == null) return 0L;
        Field field = findField(target.getClass(), name);
        if (field == null) return 0L;
        try {
            Object value = field.get(target);
            return value instanceof Number ? ((Number) value).longValue() : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameters) {
        Class<?> current = type;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name, parameters);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
