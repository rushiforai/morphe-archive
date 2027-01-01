package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Log messages you send (#441), a switch under Keep a message log. Every message the chat box sends goes through
 * Messenger's MailboxSendBinder, which picks the SDK binder that takes it (text, image, video, audio, sticker, file and
 * the rest) and calls that binder's send with the chat's ThreadKey and the message. The hook hands that call's arguments
 * over right before it, and the log keeps the message as yours, in its chat, beside the ones that came in.
 *
 * A text message's words are the one CharSequence its class holds. Anything else is kept as what kind it was, by the
 * name the binder logs itself under ("SdkImageMessageSendBinder"), never with its file. A retry of a message that
 * failed isn't handed over again. The binder's and message's fields and methods are obfuscated, so they're found by
 * type, the way {@link StrangerSend} reads the chat it's given.
 */
public final class MessageLogSent {
    static final String KEY = "message_log_own";
    /** What an attachment you sent reads as in the log, by kind. */
    static final String PHOTO = "message_log_photo", VIDEO = "message_log_video_title", VOICE = "message_log_sent_voice",
        STICKER = "message_log_sent_sticker", FILE = "message_log_sent_file", GIF = "message_log_sent_gif", OTHER = "message_log_sent_other";

    /** Each class's own CharSequence field, empty when it has none or several. */
    private static final Map<Class<?>, Optional<Field>> WORDS = new ConcurrentHashMap<>();
    /** Each binder class's name getter, empty when none was found. */
    private static final Map<Class<?>, Optional<Method>> NAMES = new ConcurrentHashMap<>();

    /** How many chat names are kept, and how often the chat list is read for them. */
    static final int MAX_NAMED = 200;
    static final long LOOK_MILLIS = 2000;
    /**
     * What the chat list last called each chat, by key. The log names a chat from the messages that come in, so a chat
     * holding only yours read as an unknown chat (#441). The newest reads go last, and the oldest go once it's full.
     */
    private static final Map<String, String> NAMED = new LinkedHashMap<String, String>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_NAMED;
        }
    };
    private static volatile long nextLook;

    private MessageLogSent() {}

    static synchronized void resetForTests() {
        NAMED.clear();
        nextLook = 0;
    }

    /**
     * The chat list just read [rows]: each chat's name the way the list shows it without [self], the account, while the
     * switch is on. Never throws.
     */
    static void listed(ChatHiding.Route target, List<?> rows, String self) {
        try {
            if (self == null || rows.isEmpty() || !wanted()) return;
            long now = SystemClock.uptimeMillis();
            if (now < nextLook) return;
            nextLook = now + LOOK_MILLIS;
            for (Object row : rows) {
                if (!target.summary.isInstance(row)) continue;
                remember(target.key(row), target.name(row, self));
            }
        } catch (Throwable error) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't read the chat names for messages you send", error);
        }
    }

    static synchronized void remember(String thread, String name) {
        if (thread != null && !thread.isEmpty() && name != null && !name.trim().isEmpty()) NAMED.put(thread, name.trim());
    }

    /** What the chat list called [thread], empty when it hasn't listed it. */
    static synchronized String named(String thread) {
        String name = NAMED.get(thread);
        return name == null ? "" : name;
    }

    /** The switch on, and the log itself on and usable. */
    static boolean wanted() {
        SharedPreferences prefs = Settings.preferences;
        return prefs != null && prefs.getBoolean(KEY, false) && Settings.wouldUse(MessageLog.KEY);
    }

    /**
     * From Messenger's MailboxSendBinder, right before [binder] sends [message] to [thread]. [retry] is non-zero for a
     * second try at a message that failed. The other arguments are the send's own and aren't read. Never throws.
     */
    public static void sending(Object binder, Object session, Object thread, Object entry, Object message, String attribution,
                               String other, int retry) {
        try {
            if (retry != 0 || thread == null || message == null || !wanted()) return;
            String chat = thread.toString();
            if (chat == null || chat.isEmpty()) return;
            String called = named(chat);
            CharSequence words = words(message);
            if (words != null && words.length() > 0) {
                MessageLog.recordOwn(words.toString(), chat, called, false);
                return;
            }
            String kind = kind(name(binder));
            // A text message with no words has nothing to keep.
            if (kind == null) return;
            Context context = Settings.appContext;
            MessageLog.recordOwn(context == null ? "" : new SettingsText(context).get(kind), chat, called, true);
        } catch (Throwable error) {
            // The message goes out whatever happens here.
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't log a message you sent", error);
        }
    }

    /** The words of a text message: its class's one CharSequence field, read up its superclasses. Null for none. */
    static CharSequence words(Object message) throws IllegalAccessException {
        Field field = WORDS.computeIfAbsent(message.getClass(), MessageLogSent::wordsField).orElse(null);
        Object value = field == null ? null : field.get(message);
        return value instanceof CharSequence ? (CharSequence) value : null;
    }

    private static Optional<Field> wordsField(Class<?> type) {
        Field found = null;
        for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != CharSequence.class) continue;
                // Two of them can't be told apart by type, so neither is taken for the words.
                if (found != null) return Optional.empty();
                found = field;
            }
        }
        if (found == null) return Optional.empty();
        found.setAccessible(true);
        return Optional.of(found);
    }

    /** The name [binder] logs itself under, from the one no-argument String method its interfaces declare. Null when none. */
    static String name(Object binder) throws ReflectiveOperationException {
        if (binder == null) return null;
        Method getter = NAMES.computeIfAbsent(binder.getClass(), MessageLogSent::nameGetter).orElse(null);
        Object name = getter == null ? null : getter.invoke(binder);
        return name instanceof String ? (String) name : null;
    }

    private static Optional<Method> nameGetter(Class<?> type) {
        ArrayDeque<Class<?>> pending = new ArrayDeque<>();
        for (Class<?> at = type; at != null; at = at.getSuperclass()) for (Class<?> face : at.getInterfaces()) pending.add(face);
        while (!pending.isEmpty()) {
            Class<?> face = pending.removeFirst();
            Method found = null;
            int count = 0;
            for (Method method : face.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0 || method.getReturnType() != String.class) continue;
                found = method;
                count++;
            }
            if (count == 1) {
                found.setAccessible(true);
                return Optional.of(found);
            }
            for (Class<?> parent : face.getInterfaces()) pending.add(parent);
        }
        return Optional.empty();
    }

    /**
     * The text id a message from the binder [name] reads as, null for a text binder's, whose message has words. A binder
     * this doesn't know, or one whose name couldn't be read, reads as an attachment.
     */
    static String kind(String name) {
        if (name == null) return OTHER;
        if (name.contains("Text")) return null;
        if (name.contains("Gif")) return GIF;
        if (name.contains("Image")) return PHOTO;
        if (name.contains("Video")) return VIDEO;
        if (name.contains("Audio")) return VOICE;
        if (name.contains("Sticker")) return STICKER;
        if (name.contains("File")) return FILE;
        return OTHER;
    }
}
