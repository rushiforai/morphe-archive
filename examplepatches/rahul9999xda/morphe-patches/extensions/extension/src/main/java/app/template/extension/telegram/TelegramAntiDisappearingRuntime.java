package app.template.extension.telegram;

import android.content.Context;
import android.content.SharedPreferences;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime callbacks used exclusively by the Anti-disappearing media patch.
 * A positive Telegram TTL is authoritative even if a version-specific obfuscated
 * MessageObject classifier changes or is unavailable.
 */
public final class TelegramAntiDisappearingRuntime {
    private static final String TAG = "TelegramAntiDisappearingRuntime";
    private static final Set<String> RETAINED_TIMED_MEDIA =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private TelegramAntiDisappearingRuntime() { }

    /** Telegram 13.4.6 Android/Web stores the active MessageObject in g0; l4() classifies expiring media. */
    public static void runTelegramSecretMediaCloseCallback1346Android(Object viewer, Runnable callback) {
        if (suppressTimedMediaCloseCallback(viewer, "jb3", "Telegram Android 13.4.6")) return;
        runStockCallback(callback, "Telegram Android 13.4.6");
    }

    public static void runTelegramSecretMediaCloseCallback1346Web(Object viewer, Runnable callback) {
        if (suppressTimedMediaCloseCallback(viewer, "jb3", "Telegram Web 13.4.6")) return;
        runStockCallback(callback, "Telegram Web 13.4.6");
    }

    /** The viewer's o1 callback can repeat the open/expiry side effect at close time. */
    private static boolean suppressTimedMediaCloseCallback(Object viewer, String dialogClass, String profile) {
        if (viewer == null) return false;
        try {
            Field activeMessage = findField(viewer.getClass(), "g0");
            Object message = activeMessage == null ? null : activeMessage.get(viewer);
            return trackReceivedTimedMedia(message, dialogClass, profile);
        } catch (Throwable error) {
            android.util.Log.w(TAG, profile + " close callback classification failed; preserving stock callback", error);
            return false;
        }
    }

    private static void runStockCallback(Runnable callback, String profile) {
        if (callback == null) return;
        try {
            callback.run();
        } catch (Throwable error) {
            android.util.Log.e(TAG, profile + " stock timed-media callback failed", error);
            if (error instanceof RuntimeException) throw (RuntimeException) error;
            if (error instanceof Error) throw (Error) error;
            throw new RuntimeException(error);
        }
    }

    /** Telegram 13.4.6 close callback is deliberately pass-through; retention is handled by the storage hook. */
    public static boolean trackAndroid1346(Object message) {
        return trackReceivedTimedMedia(message, "jb3", "Telegram Android 13.4.6");
    }

    public static boolean trackWeb1346(Object message) {
        return trackReceivedTimedMedia(message, "jb3", "Telegram Web 13.4.6");
    }

    public static boolean keepStoredAndroid1346(Object runnable) {
        return keepStoredTimedMedia(runnable, "jb3", "Telegram Android 13.4.6");
    }

    public static boolean keepStoredWeb1346(Object runnable) {
        return keepStoredTimedMedia(runnable, "jb3", "Telegram Web 13.4.6");
    }

    private static boolean trackReceivedTimedMedia(Object message, String dialogClass,
                                                    String profile) {
        if (message == null) return false;
        try {
            Field owner = findField(message.getClass(), "k");
            if (owner == null || owner.get(message) == null) return false;
            Method outgoing = findMethod(message.getClass(), "O3");
            Method secretMedia = findMethod(message.getClass(), "l4");
            Method getDialogId = findMethod(message.getClass(), "A0");
            if (outgoing == null || secretMedia == null || getDialogId == null) return false;
            if (Boolean.TRUE.equals(outgoing.invoke(message))) return false;

            // l4() covers Telegram's secret/view-once media classifier, but it
            // does not classify every cloud-media TTL. A media-owned ttl_seconds
            // is an independent signal; do not use Message.ttl_period here,
            // because that is the chat-wide auto-delete timer, not disappearing
            // media. This is needed for ordinary 3s/10s/30s media in 13.4.6.
            boolean secretMediaResult = Boolean.TRUE.equals(secretMedia.invoke(message));
            boolean mediaOwnedTtl = hasMediaOwnedTtl(message);
            if (!secretMediaResult && !mediaOwnedTtl) return false;

            long dialogId = ((Number) getDialogId.invoke(message)).longValue();
            long messageId = readMessageId(message, owner.get(message));
            // Cloud chats and encrypted chats both use this MessageObject + messages_v2
            // retention path in Telegram 13.4.6. Do not exempt positive encrypted-dialog
            // IDs: that exemption left every SecretMediaViewer view-once item on stock expiry.
            rememberRetainedTimedMedia(message);
            android.util.Log.i(TAG, profile + " retained received timed media; dialog=" + dialogId
                    + ", message=" + messageId + ", viewOnce=" + secretMediaResult
                    + ", mediaTtl=" + mediaOwnedTtl);
            // Match HushTelegram's hold semantics before Telegram's open/expiry/played side effects.
            // The storage hook still protects this message if a remote device queues local cleanup.
            return true;
        } catch (Throwable error) {
            android.util.Log.w(TAG, profile + " timed-media classification failed; leaving stock behavior", error);
            return false;
        }
    }

    private static boolean keepStoredTimedMedia(Object runnable, String dialogClass, String profile) {
        if (runnable == null) return false;
        try {
            long dialogId = readNumber(runnable, "c");
            if (dialogId == 0L) {
                android.util.Log.w(TAG, profile + " storage runnable had no valid dialog id; leaving cleanup stock");
                return false;
            }
            // The 13.4.6 messages_v2 cleanup runnable uses the same c:J dialog ID
            // and d:ArrayList message IDs for cloud and encrypted chats. Apply the same
            // per-message retention filter to both instead of letting secret-chat cleanup
            // bypass the protected-ID set.
            Field idsField = findField(runnable.getClass(), "d");
            Object value = idsField == null ? null : idsField.get(runnable);
            if (!(value instanceof ArrayList)) return false;
            boolean retainedAny = false;
            java.util.Iterator<?> iterator = ((ArrayList<?>) value).iterator();
            while (iterator.hasNext()) {
                Object item = iterator.next();
                if (!(item instanceof Number)) continue;
                long messageId = ((Number) item).longValue();
                String key = dialogId + ":" + messageId;
                SharedPreferences preferences = retentionPreferences(runnable.getClass().getClassLoader());
                boolean retained = RETAINED_TIMED_MEDIA.contains(key)
                        || (preferences != null && preferences.getBoolean(key, false));
                if (retained) {
                    iterator.remove();
                    retainedAny = true;
                    android.util.Log.i(TAG, profile + " retained previously classified timed media; dialog="
                            + dialogId + ", message=" + messageId);
                }
            }
            // A mixed batch still runs the original cleanup for every unprotected message.
            return retainedAny && ((ArrayList<?>) value).isEmpty();
        } catch (Throwable error) {
            android.util.Log.w(TAG, profile + " scoped storage retention check failed; leaving cleanup stock", error);
            return false;
        }
    }

    /** True only when the message's own media payload carries a positive TTL. */
    private static boolean hasMediaOwnedTtl(Object message) {
        try {
            Object owner = findTlrpcMessageOwner(message);
            if (owner == null) return false;
            Field mediaField = findField(owner.getClass(), "media");
            Object media = mediaField == null ? null : mediaField.get(owner);
            return media != null && readNumber(media, "ttl_seconds") > 0L;
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not read media-owned TTL; leaving stock behavior", error);
            return false;
        }
    }

    private static void rememberRetainedTimedMedia(Object message) {
        if (message == null) return;
        try {
            Field ownerField = findField(message.getClass(), "k");
            Object owner = ownerField == null ? null : ownerField.get(message);
            Method dialogMethod = findMethod(message.getClass(), "A0");
            if (owner == null || dialogMethod == null) return;
            long dialogId = ((Number) dialogMethod.invoke(message)).longValue();
            long messageId = readMessageId(message, owner);
            if (dialogId != 0L && messageId != 0L) {
                String key = dialogId + ":" + messageId;
                RETAINED_TIMED_MEDIA.add(key);
                SharedPreferences preferences = retentionPreferences(message.getClass().getClassLoader());
                if (preferences != null) {
                    preferences.edit().putBoolean(key, true).apply();
                }
            }
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not record timed-media retention key", error);
        }
    }

    /**
     * Persist retention keys so a process restart between media open and storage cleanup
     * cannot silently restore Telegram's destructive cleanup behavior.
     */
    private static SharedPreferences retentionPreferences(ClassLoader loader) {
        try {
            ClassLoader effective = loader != null ? loader : TelegramAntiDisappearingRuntime.class.getClassLoader();
            Class<?> applicationLoader = Class.forName("org.telegram.messenger.a", false, effective);
            Field contextField = findField(applicationLoader, "b");
            Object value = contextField == null ? null : contextField.get(null);
            if (!(value instanceof Context)) return null;
            return ((Context) value).getApplicationContext()
                    .getSharedPreferences("morphe_timed_media_retention", Context.MODE_PRIVATE);
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not access persistent timed-media retention store; using process memory", error);
            return null;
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
            String dialogClass = "s07".equals(messageClass) ? "jb3"
                    : ("w07".equals(messageClass) ? "jb3" : null);
            return isEncryptedDialog(dialogId, dialogClass, message.getClass().getClassLoader());
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not identify Telegram 13.4.6 secret-chat ownership; leaving expiry stock", error);
            return true;
        }
    }

    private static boolean isEncryptedDialog(long dialogId, String dialogClass, ClassLoader loader) throws Exception {
        if (dialogClass == null) return true;
        ClassLoader effective = loader != null ? loader : TelegramAntiDisappearingRuntime.class.getClassLoader();
        Class<?> type = Class.forName(dialogClass, false, effective);
        Method encrypted = findMethod(type, "B", long.class);
        if (encrypted != null) return Boolean.TRUE.equals(encrypted.invoke(null, dialogId));

        // Telegram 13.4.6 no longer exposes the legacy DialogObject.B(long)
        // helper in either R8 profile. Its dialog-id encoding is stable:
        // encrypted-chat ids occupy the positive high 32 bits; user ids fit
        // in the low 32 bits, while group/channel ids are negative.
        // Do not fail open to Telegram's destructive expiry path merely
        // because this optional obfuscated helper was removed.
        return isEncryptedDialogId(dialogId);
    }

    private static boolean isEncryptedDialogId(long dialogId) {
        return dialogId > 0L && (dialogId >> 32) != 0L;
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

    /** Uses MessageObject.f1(), which resolves ephemeralAnchorMsgId before Message.id. */
    private static long readMessageId(Object message, Object owner) {
        if (message != null) {
            Method idMethod = findMethod(message.getClass(), "f1");
            if (idMethod != null) {
                try {
                    Object value = idMethod.invoke(message);
                    if (value instanceof Number) return ((Number) value).longValue();
                } catch (Throwable ignored) { }
            }
        }
        return readNumber(owner, "id");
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
