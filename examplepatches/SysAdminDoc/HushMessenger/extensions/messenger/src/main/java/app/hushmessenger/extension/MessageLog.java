package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * A local log of the messages that reached a notification, kept so an unsend can't take them back. It's the only way to
 * keep an end-to-end encrypted chat's message past a Messenger restart, since "Keep unsent messages" holds the words of
 * an encrypted chat's rows in memory only. The file and its key stay on the phone, and the key lives in the Android keystore, so nothing here leaves the
 * device and clearing the log throws the key away with it. Writing happens off Messenger's notification thread, and any failure is swallowed into the control's
 * hook-error record the way the other controls handle theirs. When the sender unsends a logged message, its entry is
 * marked Unsent, found by Messenger's id for it or by the notification that showed it.
 *
 * Retention: entries older than the time picked under the switch (30 days unless another is picked, or until the log is
 * cleared) are removed from the file itself, by a check shortly after Messenger starts and every six hours after, whether
 * or not the switch is on. Turning the switch off, pausing or safe mode stop new entries but keep the ones already stored
 * until they expire or the log is cleared. With {@link #SAVE_EXPIRING} on, a message is added to a file in
 * Download/Messenger right before it's removed. That file isn't encrypted, so the switch starts off.
 *
 * A photo or other attachment has no text of its own, so it's logged with what its notification line said, and with the
 * picture Messenger put on that line when there is one ({@link MessageLogMedia}). A photo at the size it was sent, a
 * video and a voice message's clip are fetched as the message is logged, with {@link #KEEP_PHOTOS},
 * {@link #KEEP_VIDEOS} or {@link #KEEP_VOICE} on ({@link MessageLogAttachment}). Names picked for chats in the log's screen sit in a file of their own, sealed with the
 * same key, so a clear takes them along. So do the faces the notifications showed for each chat and sender
 * ({@link MessageLogFaces}).
 *
 * With {@link MessageLogSent#KEY} on, the messages you send go in too, from the send itself rather than a notification
 * ({@link MessageLogSent}): the words, or for an attachment what kind it was, never the file. They share the file, its
 * limits, its retention and Clear with everyone else's, and are marked as yours.
 */
public final class MessageLog {
    private MessageLog() {}

    static final String KEY = "message_log";
    static final String SAVE_EXPIRING = "message_log_save_expiring";
    /** Fetch a voice message's clip as it's logged, so an unsend before the first play can't take it. */
    static final String KEEP_VOICE = "message_log_keep_voice";
    /** Fetch a photo at the size it was sent as it's logged, rather than keeping the notification's preview of it. */
    static final String KEEP_PHOTOS = "message_log_keep_photos";
    /** Fetch a video as it's logged, so an unsend before it's opened can't take it. */
    static final String KEEP_VIDEOS = "message_log_keep_videos";
    static final String FILE = "hush_message_log.bin";
    static final String DAMAGED = FILE + ".damaged";
    static final String KEY_ALIAS = "hushmessenger_message_log";
    /** Keep the newest of these, within the time picked under the switch. */
    static final int MAX_ENTRIES = 20_000;
    static final long DAY_MS = 24L * 60 * 60 * 1000;
    /** How long messages stay unless another time is picked. */
    static final long MAX_AGE_MS = 30 * DAY_MS;
    /** The time picked under the switch, in days: one of KEEP_CHOICES, where 0 keeps messages until the log is cleared. */
    static final String KEEP_DAYS = "message_log_keep_days";
    static final int[] KEEP_CHOICES = {30, 90, 365, 0};
    /** A shorter time waits this long before it removes anything, so picking the old one again loses nothing. */
    static final long KEEP_GRACE_MS = 10L * 60 * 1000;
    private static final String KEEP_BEFORE = "message_log_keep_before", KEEP_CHANGED = "message_log_keep_changed";
    /** Captures waiting to be written, at most. A burst past it drops the oldest waiting, never what's stored. */
    static final int MAX_QUEUED = 500;
    /** One message keeps at most this much text, and the whole log at most this many bytes before encryption. */
    static final int MAX_TEXT_CHARS = 8_000;
    static final int MAX_THREAD_CHARS = 256;
    static final int MAX_ID_CHARS = 256;
    static final int MAX_PLAIN_BYTES = 4 * 1024 * 1024;
    /** Names picked for chats, by thread, in a sealed file of their own. */
    static final String NAMES = "hush_message_log_names.bin";
    static final int MAX_NAMES = 1_000;
    /** A file bigger than this was never written by this log, so it's set aside without reading it. */
    static final long MAX_FILE_BYTES = 8L * 1024 * 1024;
    static final long EXPIRY_DELAY_MS = 30_000;
    static final long EXPIRY_PERIOD_MS = 6L * 60 * 60 * 1000;
    /** How long a capture waits for its notification before it's written. */
    static final long NAME_DELAY_MS = 2_000;
    static final int MAX_NAME_CHARS = 200;
    /**
     * Messenger can build one message's notification twice, from the push and again from the sync, so the same message id
     * in the same chat this soon after is that message again.
     */
    static final long DUPLICATE_WINDOW_MS = 60_000;
    /** Names auto reply read off a notification, kept for this many captures at most. */
    private static final int MAX_NOTED = 50;
    /** A clock moved back can leave entries in the future, which would never expire; they count from now instead. */
    private static final long FUTURE_SLACK_MS = 24L * 60 * 60 * 1000;
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private static final ScheduledExecutorService WRITER = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "HushMessageLog");
        thread.setDaemon(true);
        return thread;
    });
    private static final AtomicBoolean EXPIRY_SCHEDULED = new AtomicBoolean();
    /** Guards the file and the key. Taken before PENDING whenever both are needed. */
    private static final Object LOCK = new Object();
    /** Messages captured but not yet written, oldest first. Guarded by itself. */
    private static final ArrayDeque<Entry> PENDING = new ArrayDeque<>();
    private static boolean drainScheduled;
    /** How long after a failed write the queue is written again, doubled for each failure in a row up to RETRY_MAX_MS. */
    static final long RETRY_MS = 30_000, RETRY_MAX_MS = 30L * 60 * 1000;
    /** Sets up the write that follows a failed one. Tests take the delay here instead. */
    static java.util.function.LongConsumer retryLater = delay -> WRITER.schedule(MessageLog::retry, delay, TimeUnit.MILLISECONDS);
    /**
     * Sets up the write {@link #NAME_DELAY_MS} after a message is queued. Tests that write by calling {@link #drain}
     * themselves take it here, or one test's write lands on the log's own thread in the middle of a later one.
     */
    static Runnable drainSoon = () -> WRITER.schedule(MessageLog::drain, NAME_DELAY_MS, TimeUnit.MILLISECONDS);
    /** Runs an unsend's mark on the log's own thread. Tests run it in place. */
    static java.util.function.Consumer<Runnable> markLater = WRITER::execute;
    /**
     * One unsend reaches the log twice when its notification was still up: from the notification manager as it comes in
     * and again from the recaller a moment later. The second one inside this window is that same unsend.
     */
    static final long MARK_WINDOW_MS = 60_000;
    private static final int MAX_MARKED = 50;
    /** Unsent message ids handed over lately, with when. Guarded by itself. */
    private static final LinkedHashMap<String, Long> MARKED = new LinkedHashMap<>();

    /** Runs [task] on the log's own thread after [delayMs], for media that has to be asked for again later. */
    static void runLater(Runnable task, long delayMs) {
        WRITER.schedule(task, delayMs, TimeUnit.MILLISECONDS);
    }
    /** Whether that write is set up, and how many writes failed in a row. Guarded by PENDING. */
    private static boolean retryScheduled;
    private static int failedWrites;
    /** When each recent capture came in, by chat and message id or a digest of its words, oldest first. Guarded by PENDING. */
    private static final LinkedHashMap<String, Long> RECENT = new LinkedHashMap<>();
    /** Sender and group name auto reply read before answering, by chat and message id. Guarded by itself. */
    static final LinkedHashMap<String, String[]> NOTED = new LinkedHashMap<>();
    /** The faces on the notification auto reply read, by the same key as NOTED. Guarded by NOTED. */
    private static final LinkedHashMap<String, MessageLogFaces.Found> NOTED_FACES = new LinkedHashMap<>();

    /**
     * One stored message. The thread is Messenger's key for the chat, used only to group and match entries. The sender
     * and the group's name come from the notification that showed the message, and are empty when it named nobody.
     */
    public static final class Entry {
        public final long time;
        public final String thread;
        public final String text;
        public final String sender;
        public final String chat;
        /** Messenger's id for the message, empty when the hook had none. An unsend finds the message by it. */
        final String id;
        /** The sender unsent the message after it was logged. */
        public final boolean unsent;
        /**
         * A photo, sticker, share or other attachment. Its text is the address a share linked to, else what the
         * notification said about it, empty when none did.
         */
        public final boolean attachment;
        /** The kept picture's or clip's name in {@link MessageLogMedia}, empty when nothing was kept. */
        final String media;
        /**
         * What that file is: empty for a picture, {@link MessageLogAttachment#AUDIO} for a voice clip,
         * {@link MessageLogAttachment#VIDEO} for a video.
         */
        public final String mediaType;
        /**
         * The address the message shared, held only until the write has named the entry, then put in its words by
         * {@link #linked}. Empty when it shared none. Never stored on its own.
         */
        final String link;
        /**
         * #441: a message you sent, handed over by the send itself ({@link MessageLogSent}). Its sender and chat stay
         * empty, so it never names a chat or takes a face, and the log's screen shows it as yours.
         */
        public final boolean mine;
        Entry(long time, String thread, String text) {
            this(time, thread, text, "", "");
        }
        Entry(long time, String thread, String text, String sender, String chat) {
            this(time, thread, text, sender, chat, "");
        }
        Entry(long time, String thread, String text, String sender, String chat, String id) {
            this(time, thread, text, sender, chat, id, false);
        }
        Entry(long time, String thread, String text, String sender, String chat, String id, boolean unsent) {
            this(time, thread, text, sender, chat, id, unsent, false, "");
        }
        Entry(long time, String thread, String text, String sender, String chat, String id, boolean unsent, boolean attachment, String media) {
            this(time, thread, text, sender, chat, id, unsent, attachment, media, "");
        }
        Entry(long time, String thread, String text, String sender, String chat, String id, boolean unsent, boolean attachment,
            String media, String mediaType) {
            this(time, thread, text, sender, chat, id, unsent, attachment, media, mediaType, "");
        }
        Entry(long time, String thread, String text, String sender, String chat, String id, boolean unsent, boolean attachment,
            String media, String mediaType, String link) {
            this(time, thread, text, sender, chat, id, unsent, attachment, media, mediaType, link, false);
        }
        Entry(long time, String thread, String text, String sender, String chat, String id, boolean unsent, boolean attachment,
            String media, String mediaType, String link, boolean mine) {
            this.time = time;
            this.thread = thread;
            this.text = text;
            this.sender = sender == null ? "" : sender;
            this.chat = chat == null ? "" : chat;
            this.id = id == null ? "" : id;
            this.unsent = unsent;
            this.attachment = attachment;
            this.media = media == null ? "" : media;
            this.mediaType = mediaType == null ? "" : mediaType;
            this.link = link == null ? "" : link;
            this.mine = mine;
        }

        Entry markedUnsent() {
            return new Entry(time, thread, text, sender, chat, id, true, attachment, media, mediaType, link, mine);
        }

        /** The same message pointed at the file [name], which holds a [kind]. */
        Entry withMedia(String name, String kind) {
            return new Entry(time, thread, text, sender, chat, id, unsent, attachment, name, kind, link, mine);
        }

        /**
         * The same message as an attachment pointed at [name], keeping the words its notification gave it ("Sent a
         * photo"). Messenger's attachment lookup found its file after the message came in with words only (#239).
         */
        Entry asAttachment(String name, String kind) {
            return new Entry(time, thread, text, sender, chat, id, unsent, true, name, kind, link, mine);
        }

        /**
         * The same message with the address it shared put in its words: in place of what the notification said about a
         * message with no words of its own, on a line under the words otherwise. The write calls it once naming is done,
         * since naming matches the words alone against the notification's lines.
         */
        Entry linked() {
            if (link.isEmpty()) return this;
            return new Entry(time, thread, MessageLogLink.joined(attachment ? "" : text, link), sender, chat, id, unsent, attachment,
                media, mediaType, "", mine);
        }
    }

    /**
     * Turns plaintext into a stored blob and back. The production path uses an AES-GCM key in the Android keystore. Tests
     * swap in a software key, since Robolectric has no keystore. The blob is the 12-byte GCM nonce followed by the
     * ciphertext and tag.
     */
    interface Vault {
        byte[] seal(byte[] plain) throws Exception;
        byte[] open(byte[] blob) throws Exception;
        void forget() throws Exception;
    }

    static volatile Vault vault;

    static Vault vault() {
        Vault current = vault;
        if (current == null) {
            synchronized (LOCK) {
                if (vault == null) vault = new KeystoreVault();
                current = vault;
            }
        }
        return current;
    }

    /**
     * The hook calls this after it reads the message. It only adds the message to a short in-memory queue and returns;
     * one write on the log's own thread takes everything queued, so a burst of notifications costs one rewrite.
     */
    static void record(String text, String thread, String id) {
        record(text, thread, id, null, null);
    }

    /**
     * {@link #record} for a message that came with media at [found] or shared the address [link]. The message is queued
     * first, so the fetch that follows finds its entry to point at the file.
     */
    static void record(String text, String thread, String id, MessageLogAttachment.Found found, String link) {
        // The write waits a moment so Messenger has posted the notification the sender's name is read from.
        if (queueShared(text, thread, id, link)) drainSoon.run();
        if (found != null && id != null && !id.isEmpty()) {
            MessageLogAttachment.keep(clip(thread == null ? "" : thread, MAX_THREAD_CHARS), clip(id, MAX_ID_CHARS), found);
        } else if (id != null && !id.isEmpty()) {
            // An encrypted chat's message from the open sync carries no media, and Messenger's lookup may find some.
            MessageLogAttachment.waitFor(clip(thread == null ? "" : thread, MAX_THREAD_CHARS), clip(id, MAX_ID_CHARS));
        }
    }

    /** Queues and writes on the calling thread. Tests use it to skip the background thread. */
    static void storeNow(String text, String thread, String id) {
        queue(text, thread, id);
        drain();
    }

    /** A capture the hook had no id for. Tests use it where the id doesn't matter. */
    static void storeNow(String text, String thread) {
        storeNow(text, thread, null);
    }

    static boolean queue(String text, String thread) {
        return queue(text, thread, null);
    }

    static boolean queue(String text, String thread, String id) {
        return queueShared(text, thread, id, null);
    }

    /**
     * Returns true when no write is scheduled for the queue yet. A null [text] is a message with no words of its own, a
     * photo or another attachment, and is queued as one; the write reads what its notification line says about it. A
     * [link] the message shared rides along, and the write puts it in the words once it has named the entry.
     */
    static boolean queueShared(String text, String thread, String id, String link) {
        long now = System.currentTimeMillis();
        Entry entry = new Entry(now, clip(thread == null ? "" : thread, MAX_THREAD_CHARS), text == null ? "" : clip(text, MAX_TEXT_CHARS), "", "",
            clip(id == null ? "" : id, MAX_ID_CHARS), false, text == null, "", "", link);
        synchronized (PENDING) {
            if (repeated(entry.thread, entry.id, entry.text, now)) return false;
            if (PENDING.size() >= MAX_QUEUED) PENDING.removeFirst();
            PENDING.addLast(entry);
            if (drainScheduled) return false;
            drainScheduled = true;
            return true;
        }
    }

    /**
     * #441: a message you sent, from the send itself, with its words or, for a photo or another attachment, what kind it
     * was ([attachment]). It's written like a notification's message, on the log's own thread a moment later, but it's
     * never named from a notification and never paired with another capture: Messenger hands each send over once, and a
     * retry isn't handed over at all. [chat] is what Messenger's chat list calls the chat, empty when it isn't known, so
     * a chat you wrote first is named before anyone answers.
     */
    static void recordOwn(String text, String thread, String chat, boolean attachment) {
        if (queueOwn(text, thread, chat, attachment)) drainSoon.run();
    }

    /** Queues a message you sent. Returns true when no write is scheduled for the queue yet. */
    static boolean queueOwn(String text, String thread, String chat, boolean attachment) {
        Entry entry = new Entry(System.currentTimeMillis(), clip(thread == null ? "" : thread, MAX_THREAD_CHARS),
            text == null ? "" : clip(text, MAX_TEXT_CHARS), "", chat == null ? "" : clip(chat, MAX_NAME_CHARS), "", false,
            attachment, "", "", "", true);
        synchronized (PENDING) {
            if (PENDING.size() >= MAX_QUEUED) PENDING.removeFirst();
            PENDING.addLast(entry);
            if (drainScheduled) return false;
            drainScheduled = true;
            return true;
        }
    }

    /**
     * Whether this chat had the same message id captured within DUPLICATE_WINDOW_MS, which means it's the second
     * notification Messenger built for one message. Otherwise remembers this capture and returns false. Keeps its record
     * across Clear, so the second half of a message that came in before a Clear can't land after it.
     *
     * A capture the hook had no id for falls back to its words: it pairs with one capture in the chat with the same text
     * that hasn't been paired yet, with or without an id, either way round. Each capture pairs once, so a third "ok" in
     * the minute is a new message, and a message whose two copies both had the id leaves nothing to pair with.
     */
    static boolean repeated(String thread, String id, String text, long now) {
        boolean hasId = id != null && !id.isEmpty();
        // Only a digest of the words is held, and only for the window.
        String words = text == null ? "" : digest(text);
        String loose = thread + '\u0001' + words;
        String unpaired = thread + '\u0002' + words + '\u0003';
        synchronized (PENDING) {
            // A clock moved back leaves times in the future, and those can't vouch for anything either.
            RECENT.values().removeIf(at -> now - at > DUPLICATE_WINDOW_MS || at > now);
            if (hasId) {
                String byId = thread + '\u0000' + id;
                if (RECENT.containsKey(byId)) {
                    RECENT.remove(unpaired + id);
                    return true;
                }
                remember(byId, now);
                if (RECENT.remove(loose) != null) return true;
                remember(unpaired + id, now);
                return false;
            }
            if (RECENT.remove(loose) != null) return true;
            for (Iterator<String> keys = RECENT.keySet().iterator(); keys.hasNext(); ) {
                if (keys.next().startsWith(unpaired)) {
                    keys.remove();
                    return true;
                }
            }
            remember(loose, now);
            return false;
        }
    }

    /**
     * SHA-256 of the words. A 32-bit hash let two different messages ("Aa" and "BB" share one) pass for the same message
     * and lose the second. It reads the UTF-16 code units as they are, since encoding to UTF-8 would turn a lone
     * surrogate into "?" and make two different texts one.
     */
    static String digest(String text) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            for (int i = 0; i < text.length(); i++) {
                char unit = text.charAt(i);
                sha.update((byte) (unit >> 8));
                sha.update((byte) unit);
            }
            byte[] hash = sha.digest();
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) hex.append(Character.forDigit((b >> 4) & 0xf, 16)).append(Character.forDigit(b & 0xf, 16));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // Every Java and Android runtime must provide SHA-256.
            throw new IllegalStateException(e);
        }
    }

    private static void remember(String key, long now) {
        RECENT.put(key, now);
        while (RECENT.size() > 2 * MAX_QUEUED) {
            Iterator<String> oldest = RECENT.keySet().iterator();
            oldest.next();
            oldest.remove();
        }
    }

    /** Forgets recent captures and noted names. Tests start each case from a clean record with it. */
    static void forgetCaptures() {
        synchronized (PENDING) {
            RECENT.clear();
        }
        synchronized (NOTED) {
            NOTED.clear();
            NOTED_FACES.clear();
        }
        synchronized (MARKED) {
            MARKED.clear();
        }
    }

    /**
     * Auto reply answers through the chat's notification, and Messenger takes that notification down once the reply goes,
     * often before the log reads the sender's name off it. Auto reply hands the names over just before it answers, keyed
     * by the message's id so they can only land on that message, with the faces the notification shows. Without an id
     * nothing is noted.
     */
    static void noteNames(String thread, String id, String text, android.app.Notification notification) {
        if (thread == null || id == null || id.isEmpty() || text == null || notification == null || !Settings.wouldUse(KEY)) return;
        String sender = ChatNotifications.sender(notification, text, thread);
        note(thread, id, sender, ChatNotifications.conversation(notification), MessageLogFaces.find(notification, thread, sender));
    }

    /**
     * A chat that doesn't notify ({@link QuietChats}) has no notification to read the sender off later, so the
     * notification manager hands over the name from the message itself as it drops the notification. The message
     * doesn't carry a group's own name, so a group shows as any group the log couldn't name.
     */
    static void noteSender(String thread, String id, String sender) {
        if (thread == null || id == null || id.isEmpty() || sender == null || sender.isEmpty() || !Settings.wouldUse(KEY)) return;
        note(thread, id, sender, null, null);
    }

    private static void note(String thread, String id, String sender, String chat, MessageLogFaces.Found faces) {
        if (sender == null && chat == null) return;
        String key = clip(thread, MAX_THREAD_CHARS) + '\u0000' + clip(id, MAX_ID_CHARS);
        synchronized (NOTED) {
            NOTED.put(key, new String[] {sender, chat});
            while (NOTED.size() > MAX_NOTED) {
                Iterator<Map.Entry<String, String[]>> oldest = NOTED.entrySet().iterator();
                oldest.next();
                oldest.remove();
            }
            NOTED_FACES.remove(key);
            if (faces != null) NOTED_FACES.put(key, faces);
            NOTED_FACES.keySet().retainAll(NOTED.keySet());
        }
    }

    /**
     * Messenger is about to take [id] out of its notification because the sender unsent it. The notification is read
     * now, while it still shows the message, and the mark is written on the log's own thread: the entry with that id,
     * else the newest one in the same chat with the same text.
     */
    static void markUnsent(String id) {
        if (id == null || id.isEmpty() || markedLately(id, SystemClock.elapsedRealtime())) return;
        String[] shown = null;
        try {
            shown = ChatNotifications.showing(Settings.appContext, id);
        } catch (RuntimeException unreadable) {
            // The id alone can still find it.
        }
        String thread = shown == null ? null : clip(shown[0], MAX_THREAD_CHARS);
        String text = shown == null ? null : clip(shown[1], MAX_TEXT_CHARS);
        String clipped = clip(id, MAX_ID_CHARS);
        markLater.accept(() -> markNow(clipped, thread, text));
    }

    /** Whether [id] was handed over within {@link #MARK_WINDOW_MS} of [now]. Otherwise remembers it and returns false. */
    static boolean markedLately(String id, long now) {
        synchronized (MARKED) {
            MARKED.values().removeIf(at -> now - at > MARK_WINDOW_MS || at > now);
            if (MARKED.containsKey(id)) return true;
            MARKED.put(id, now);
            while (MARKED.size() > MAX_MARKED) {
                Iterator<String> oldest = MARKED.keySet().iterator();
                oldest.next();
                oldest.remove();
            }
            return false;
        }
    }

    /** Marks the message on the calling thread. Tests use it to skip the background thread. Returns whether it found one. */
    static boolean markNow(String id, String thread, String text) {
        synchronized (LOCK) {
            synchronized (PENDING) {
                List<Entry> queued = new ArrayList<>(PENDING);
                Boolean marked = markIn(queued, id, thread, text);
                if (marked != null) {
                    PENDING.clear();
                    PENDING.addAll(queued);
                    return marked;
                }
            }
            Context context = Settings.appContext;
            if (context == null) return false;
            try {
                List<Entry> entries = load(context);
                if (!Boolean.TRUE.equals(markIn(entries, id, thread, text))) return false;
                save(context, entries);
                Settings.activeAt.put(KEY, System.currentTimeMillis());
                return true;
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't mark an unsent message in the log", failure);
                return false;
            }
        }
    }

    /**
     * Marks the message in [entries]: true when it marked one, false when the message was already marked, null when
     * it isn't there. Only the newest entry with the same chat and text can stand in for it, marked or not, so a second
     * call for one unsend never marks an older message that happens to say the same thing.
     */
    private static Boolean markIn(List<Entry> entries, String id, String thread, String text) {
        int found = -1;
        for (int i = entries.size() - 1; i >= 0 && found < 0; i--) if (id.equals(entries.get(i).id)) found = i;
        for (int i = entries.size() - 1; i >= 0 && found < 0 && thread != null && text != null; i--) {
            Entry entry = entries.get(i);
            // The notification read for the unsend shows their message, so one of yours that says the same isn't it.
            if (!entry.mine && thread.equals(entry.thread) && text.equals(entry.text)) found = i;
        }
        if (found < 0) return null;
        if (entries.get(found).unsent) return false;
        entries.set(found, entries.get(found).markedUnsent());
        return true;
    }

    /**
     * Points message [id] in [thread] at the file [name], which holds a [kind]. Called from the thread that fetched the
     * file and takes the log's own lock, so it can't cross a write, and it takes the message whether it's still waiting
     * to be written or already stored. Returns whether it found a message with nothing kept for it yet.
     */
    static boolean attachNow(String thread, String id, String name, String kind) {
        return attach(thread, id, name, kind, false, null);
    }

    /**
     * {@link #attachNow} for a file Messenger's attachment lookup found (#239). Its message came in with words only, so
     * its entry isn't an attachment yet, and it becomes one pointed at the file, with those words kept.
     */
    static boolean attachLookedUp(String thread, String id, String name, String kind) {
        return attach(thread, id, name, kind, true, null);
    }

    /**
     * #307: {@link #attachNow}, or {@link #attachLookedUp} when [lookedUp], for a file that takes the place of the picture
     * kept under [standIn] so far: the notification's preview, or an encrypted chat's preview read before the file itself
     * was on the phone. An entry pointing at [standIn] takes [name] instead, and that picture is deleted. With no
     * [standIn] it's the plain call.
     */
    static boolean attachInstead(String thread, String id, String standIn, String name, String kind, boolean lookedUp) {
        return attach(thread, id, name, kind, lookedUp, standIn);
    }

    private static boolean attach(String thread, String id, String name, String kind, boolean lookedUp, String standIn) {
        if (thread == null || id == null || id.isEmpty() || name == null || name.isEmpty()) return false;
        // Sealed over in place when the names match, so there's nothing to swap or delete.
        String replaced = name.equals(standIn) ? null : standIn;
        synchronized (LOCK) {
            boolean waiting;
            synchronized (PENDING) {
                List<Entry> queued = new ArrayList<>(PENDING);
                if (attachIn(queued, thread, id, name, kind, lookedUp, replaced)) {
                    PENDING.clear();
                    PENDING.addAll(queued);
                    if (replaced != null && Settings.appContext != null) MessageLogMedia.drop(Settings.appContext, replaced);
                    return true;
                }
                waiting = holds(queued, thread, id);
            }
            Context context = Settings.appContext;
            if (context == null) return false;
            try {
                List<Entry> entries = load(context);
                if (!attachIn(entries, thread, id, name, kind, lookedUp, replaced)) {
                    // #338: a file that finished after its message left the log (a Clear, the switch turned off before
                    // the write) has nothing to belong to, and no later write may come to tidy it. A message that's
                    // still here but already has its picture keeps the file for the next write to drop.
                    if (!waiting && !holds(entries, thread, id)) MessageLogMedia.drop(context, name);
                    return false;
                }
                save(context, entries);
                if (replaced != null) MessageLogMedia.drop(context, replaced);
                Settings.activeAt.put(KEY, System.currentTimeMillis());
                return true;
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't keep a voice message with its entry", failure);
                return false;
            }
        }
    }

    /** Whether [entries] hold message [id] in [thread]. */
    private static boolean holds(List<Entry> entries, String thread, String id) {
        for (Entry entry : entries) if (id.equals(entry.id) && thread.equals(entry.thread)) return true;
        return false;
    }

    /** A picture or clip taken off its messages by {@link #dropMedia}, held for Undo. */
    static final class DroppedMedia {
        final String name, kind;
        /** The thread, id and time of each message that pointed at it. */
        final List<String[]> owners;
        /** The file's contents, opened before it went; null when it couldn't be opened, so Undo has nothing to bring back. */
        final byte[] bytes;

        DroppedMedia(String name, String kind, List<String[]> owners, byte[] bytes) {
            this.name = name;
            this.kind = kind;
            this.owners = owners;
            this.bytes = bytes;
        }
    }

    /**
     * #289: takes the picture or clip kept under [name] off the messages pointing at it and deletes its file. Their words
     * stay. Returns what Undo needs, or null when no message pointed at it or the log couldn't be written.
     */
    static DroppedMedia dropMedia(Context context, String name) {
        if (context == null || name == null || name.isEmpty()) return null;
        synchronized (LOCK) {
            try {
                byte[] bytes = null;
                try {
                    bytes = MessageLogMedia.open(context, name);
                } catch (Exception unreadable) {
                    // Gone or unreadable: the messages still let go of it, and Undo can't bring it back.
                }
                List<String[]> owners = new ArrayList<>();
                String[] kind = {""};
                synchronized (PENDING) {
                    List<Entry> queued = new ArrayList<>(PENDING);
                    if (dropIn(queued, name, owners, kind)) {
                        PENDING.clear();
                        PENDING.addAll(queued);
                    }
                }
                List<Entry> entries = load(context);
                if (dropIn(entries, name, owners, kind)) save(context, entries);
                if (owners.isEmpty()) return null;
                File file = MessageLogMedia.file(context, name);
                if (file != null && file.exists() && !file.delete()) throw new java.io.IOException("can't delete kept media");
                return new DroppedMedia(name, kind[0], owners, bytes);
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't delete a message's media from the log", failure);
                return null;
            }
        }
    }

    private static boolean dropIn(List<Entry> entries, String name, List<String[]> owners, String[] kind) {
        boolean changed = false;
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            if (!name.equals(entry.media)) continue;
            kind[0] = entry.mediaType;
            owners.add(new String[] {entry.thread, entry.id, String.valueOf(entry.time)});
            entries.set(i, entry.withMedia("", ""));
            changed = true;
        }
        return changed;
    }

    /** Undo for {@link #dropMedia}: seals the file again and points its messages back at it. Returns whether any took it. */
    static boolean restoreMedia(Context context, DroppedMedia dropped) {
        return dropped != null && restoreAllMedia(context, Collections.singletonList(dropped));
    }

    /** What Delete kept media took (#338): the room it freed, and each file with its messages for Undo. */
    static final class DroppedAll {
        final long freed;
        final List<DroppedMedia> media;

        DroppedAll(long freed, List<DroppedMedia> media) {
            this.freed = freed;
            this.media = media;
        }
    }

    /**
     * #338: takes every kept picture and clip off its messages and deletes the media folder, files no message points
     * at included. The words stay. Returns what Undo needs, or null when the log couldn't be written.
     */
    static DroppedAll dropAllMedia(Context context) {
        if (context == null) return null;
        synchronized (LOCK) {
            try {
                long before = MessageLogMedia.bytes(context);
                List<Entry> entries = load(context);
                List<Entry> waiting;
                synchronized (PENDING) {
                    waiting = new ArrayList<>(PENDING);
                }
                // Opened before the write, whose tidy deletes every file the stored messages don't point at.
                Map<String, DroppedMedia> dropped = new LinkedHashMap<>();
                openFor(context, entries, dropped);
                openFor(context, waiting, dropped);
                if (dropAllIn(entries, dropped)) save(context, entries);
                synchronized (PENDING) {
                    List<Entry> queued = new ArrayList<>(PENDING);
                    if (dropAllIn(queued, dropped)) {
                        PENDING.clear();
                        PENDING.addAll(queued);
                    }
                }
                MessageLogMedia.deleteAll(context);
                return new DroppedAll(Math.max(0, before - MessageLogMedia.bytes(context)), new ArrayList<>(dropped.values()));
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't delete the message log's media", failure);
                return null;
            }
        }
    }

    /** Opens each file [entries] point at that [dropped] doesn't hold yet, for Undo. */
    private static void openFor(Context context, List<Entry> entries, Map<String, DroppedMedia> dropped) {
        for (Entry entry : entries) {
            if (entry.media.isEmpty() || dropped.containsKey(entry.media)) continue;
            byte[] bytes = null;
            try {
                bytes = MessageLogMedia.open(context, entry.media);
            } catch (Exception unreadable) {
                // Its messages still let go of it, and Undo can't bring it back.
            }
            dropped.put(entry.media, new DroppedMedia(entry.media, entry.mediaType, new ArrayList<>(), bytes));
        }
    }

    private static boolean dropAllIn(List<Entry> entries, Map<String, DroppedMedia> dropped) {
        boolean changed = false;
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            if (entry.media.isEmpty()) continue;
            DroppedMedia media = dropped.get(entry.media);
            if (media == null) {
                // Queued after the files were opened, so there's nothing for Undo.
                media = new DroppedMedia(entry.media, entry.mediaType, new ArrayList<>(), null);
                dropped.put(entry.media, media);
            }
            media.owners.add(new String[] {entry.thread, entry.id, String.valueOf(entry.time)});
            entries.set(i, entry.withMedia("", ""));
            changed = true;
        }
        return changed;
    }

    /**
     * Undo for {@link #dropAllMedia} and {@link #dropMedia}: seals the files again and points their messages back at
     * them. A file whose messages all left the log since is deleted again. Returns whether any message took one.
     */
    static boolean restoreAllMedia(Context context, List<DroppedMedia> dropped) {
        if (context == null || dropped == null) return false;
        Map<String, byte[]> files = new LinkedHashMap<>();
        for (DroppedMedia media : dropped) if (media.bytes != null) files.put(media.name, media.bytes);
        if (files.isEmpty()) return false;
        synchronized (LOCK) {
            try {
                MessageLogMedia.restore(context, files);
                List<Entry> entries = load(context);
                Set<String> taken = new java.util.HashSet<>();
                for (int i = 0; i < entries.size(); i++) {
                    Entry entry = entries.get(i);
                    if (!entry.media.isEmpty()) continue;
                    DroppedMedia owned = ownerOf(dropped, entry);
                    if (owned == null || owned.bytes == null) continue;
                    entries.set(i, entry.withMedia(owned.name, owned.kind));
                    taken.add(owned.name);
                }
                if (!taken.isEmpty()) save(context, entries);
                for (String name : files.keySet()) if (!taken.contains(name)) MessageLogMedia.drop(context, name);
                return !taken.isEmpty();
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't put a message's media back in the log", failure);
                return false;
            }
        }
    }

    /** The dropped file [entry]'s message pointed at, or null. */
    private static DroppedMedia ownerOf(List<DroppedMedia> dropped, Entry entry) {
        String time = String.valueOf(entry.time);
        for (DroppedMedia media : dropped) {
            for (String[] owner : media.owners) {
                if (owner[0].equals(entry.thread) && owner[1].equals(entry.id) && owner[2].equals(time)) return media;
            }
        }
        return null;
    }

    /**
     * Points the newest entry for [id] in [thread] at the file, if it's an attachment with nothing kept for it yet. One
     * that already has a picture from its notification keeps it, and the file just sealed goes with the next write, unless
     * that picture is the [standIn] the file replaces. A [lookedUp] file also takes an entry with words only, which becomes
     * an attachment.
     */
    private static boolean attachIn(List<Entry> entries, String thread, String id, String name, String kind, boolean lookedUp,
                                    String standIn) {
        for (int i = entries.size() - 1; i >= 0; i--) {
            Entry entry = entries.get(i);
            if (!id.equals(entry.id) || !thread.equals(entry.thread)) continue;
            if (!entry.attachment && !lookedUp) return false;
            if (!entry.media.isEmpty() && !entry.media.equals(standIn)) return false;
            entries.set(i, entry.attachment ? entry.withMedia(name, kind) : entry.asAttachment(name, kind));
            return true;
        }
        return false;
    }

    static void drain() {
        // Taking the queue under the file lock means a Clear either runs before this (and empties the queue) or after
        // it (and deletes what this wrote). A message that arrived before Clear can't land after it.
        synchronized (LOCK) {
            List<Entry> batch;
            synchronized (PENDING) {
                batch = new ArrayList<>(PENDING);
                PENDING.clear();
                drainScheduled = false;
            }
            if (batch.isEmpty()) return;
            // The switch may have been turned off, paused or put in safe mode between the notification and this write.
            if (!Settings.wouldUse(KEY)) return;
            Context context = Settings.appContext;
            if (context == null) return;
            List<Entry> retry = batch;
            try {
                List<Entry> entries = load(context);
                List<Entry> withNames = new ArrayList<>(batch.size());
                for (Entry entry : batch) withNames.add(named(context, entry).linked());
                // Naming uses up Auto reply's notes, so a failed write retries these with their names.
                retry = withNames;
                entries.addAll(withNames);
                expire(context, entries, System.currentTimeMillis());
                save(context, entries);
                synchronized (PENDING) {
                    failedWrites = 0;
                }
                Settings.activeAt.put(KEY, System.currentTimeMillis());
            } catch (Throwable failure) {
                long delay = 0;
                // Back in front of the queue, so the next write tries them again. The cap still holds.
                synchronized (PENDING) {
                    for (int i = retry.size() - 1; i >= 0; i--) PENDING.addFirst(retry.get(i));
                    while (PENDING.size() > MAX_QUEUED) PENDING.removeFirst();
                    // No other message may come to write them before the process ends, so they get a write of their own.
                    // Only the retries count toward the wait, so a burst of messages during an outage doesn't stretch it.
                    if (!retryScheduled) {
                        retryScheduled = true;
                        delay = Math.min(RETRY_MAX_MS, RETRY_MS << Math.min(failedWrites, 6));
                        failedWrites++;
                    }
                }
                Settings.hookFailedPrivately(KEY, "Can't keep the message log", failure);
                if (delay > 0) {
                    try {
                        retryLater.accept(delay);
                    } catch (RuntimeException rejected) {
                        // Otherwise no later failure would set one up either.
                        synchronized (PENDING) {
                            retryScheduled = false;
                        }
                        Settings.hookFailedPrivately(KEY, "Can't set up another try of the message log", rejected);
                    }
                }
            }
        }
    }

    /** The write set up after a failed one. */
    static void retry() {
        synchronized (PENDING) {
            retryScheduled = false;
        }
        drain();
    }

    /**
     * The entry with who sent it and the group's name, from the names auto reply noted before answering, else from the
     * notification Messenger put up for that chat. Unchanged when there's neither (the chat was open, say) or the
     * notification can't be read. An attachment is matched to its own line by its id first, which also gives the words
     * the line shows for it and the picture on it.
     */
    static Entry named(Context context, Entry entry) {
        // A message you sent is yours already, and the chat's notification names the other side.
        if (entry.mine || !entry.sender.isEmpty()) return entry;
        String[] noted = null;
        if (!entry.id.isEmpty()) {
            synchronized (NOTED) {
                noted = NOTED.remove(entry.thread + '\u0000' + entry.id);
            }
        }
        MessageLogFaces.Found faces = null;
        if (!entry.id.isEmpty()) {
            synchronized (NOTED) {
                faces = NOTED_FACES.remove(entry.thread + (char) 0 + entry.id);
            }
        }
        try {
            String sender;
            String chat;
            String text = entry.text;
            String media = entry.media;
            ChatNotifications.Line line = entry.attachment && noted == null ? ChatNotifications.line(context, entry.id) : null;
            if (noted != null) {
                sender = noted[0];
                chat = noted[1];
            } else if (line != null) {
                if (text.isEmpty() && line.text != null) text = clip(line.text, MAX_TEXT_CHARS);
                sender = line.sender != null ? line.sender : ChatNotifications.sender(line.shown.getNotification(), text, entry.thread);
                chat = ChatNotifications.conversation(line.shown.getNotification());
                if (media.isEmpty()) media = MessageLogMedia.keep(context, entry.thread, entry.id, line.data, line.type);
                faces = MessageLogFaces.find(line.shown.getNotification(), entry.thread, sender);
            } else {
                android.service.notification.StatusBarNotification shown = ChatNotifications.find(context, entry.thread);
                if (shown == null) return entry;
                sender = ChatNotifications.sender(shown.getNotification(), entry.text, entry.thread);
                chat = ChatNotifications.conversation(shown.getNotification());
                faces = MessageLogFaces.find(shown.getNotification(), entry.thread, sender);
            }
            // Under the sender's name as the entry keeps it, so the log's screen finds the face by it.
            MessageLogFaces.keep(context, entry.thread, clip(sender == null ? "" : sender, MAX_NAME_CHARS), faces);
            if (sender == null && chat == null && text.equals(entry.text) && media.equals(entry.media)) return entry;
            return new Entry(entry.time, entry.thread, text, clip(sender == null ? "" : sender, MAX_NAME_CHARS),
                clip(chat == null || chat.equals(sender) ? "" : chat, MAX_NAME_CHARS), entry.id, entry.unsent, entry.attachment, media,
                media.equals(entry.media) ? entry.mediaType : "", entry.link);
        } catch (RuntimeException unreadable) {
            return entry;
        }
    }

    /** Newest first, for the viewer. Reads and decrypts off the main thread, and removes expired entries from disk. */
    static List<Entry> entries() {
        return loadResult().entries;
    }

    static final class LoadResult {
        final List<Entry> entries;
        final boolean failed;
        /** An older file was moved aside as unreadable. The log itself works, so this isn't a failure. */
        final boolean setAside;
        /** The names picked for chats, by thread. */
        final Map<String, String> names;
        LoadResult(List<Entry> entries, boolean failed, boolean setAside) {
            this(entries, failed, setAside, new LinkedHashMap<>());
        }
        LoadResult(List<Entry> entries, boolean failed, boolean setAside, Map<String, String> names) {
            this.entries = entries;
            this.failed = failed;
            this.setAside = setAside;
            this.names = names;
        }
    }

    static LoadResult loadResult() {
        Context context = Settings.appContext;
        if (context == null) return new LoadResult(new ArrayList<>(), true, false);
        try {
            synchronized (LOCK) {
                List<Entry> entries = load(context);
                if (expire(context, entries, System.currentTimeMillis()) || repairedOnRead) save(context, entries);
                List<Entry> newestFirst = new ArrayList<>(entries.size());
                for (int i = entries.size() - 1; i >= 0; i--) newestFirst.add(entries.get(i));
                return new LoadResult(newestFirst, false, new File(context.getFilesDir(), DAMAGED).exists(), loadNames(context));
            }
        } catch (Throwable failure) {
            Settings.hookFailedPrivately(KEY, "Can't read the message log", failure);
            return new LoadResult(new ArrayList<>(), true, false);
        }
    }

    /**
     * The names picked for chats. A file the key no longer opens is deleted, since names alone aren't worth setting aside,
     * and any other failure reads as no names, so the log itself still opens.
     */
    private static Map<String, String> loadNames(Context context) {
        File file = new File(context.getFilesDir(), NAMES);
        try {
            return readNames(file);
        } catch (Damaged damaged) {
            if (!file.delete()) Settings.hookFailedPrivately(KEY, "Can't delete chat names it can't read", damaged);
        } catch (Throwable failure) {
            Settings.hookFailedPrivately(KEY, "Can't read the chat names", failure);
        }
        return new LinkedHashMap<>();
    }

    static Map<String, String> readNames(File file) throws Exception {
        Map<String, String> names = new LinkedHashMap<>();
        for (String line : openText(file).split("\n", -1)) {
            String[] parts = line.split("\t", -1);
            if (parts.length < 2 || parts[0].isEmpty() || parts[1].isEmpty()) continue;
            names.put(clip(unescape(parts[0]), MAX_THREAD_CHARS), clip(unescape(parts[1]), MAX_NAME_CHARS));
        }
        return names;
    }

    private static void saveNames(Context context, Map<String, String> names) throws Exception {
        File dir = context.getFilesDir();
        if (names.isEmpty()) {
            File file = new File(dir, NAMES);
            if (file.exists() && !file.delete()) throw new IOException("delete failed: " + NAMES);
            return;
        }
        StringBuilder plain = new StringBuilder();
        for (Map.Entry<String, String> name : names.entrySet()) plain.append(escape(name.getKey())).append('\t').append(escape(name.getValue())).append('\n');
        sealInto(dir, NAMES, plain.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Gives the chat [thread] the name [name] in the log's screen, or takes its name away when [name] is empty. Runs on
     * the caller's thread, never the main one. Returns whether it was saved.
     */
    static boolean rename(String thread, String name) {
        Context context = Settings.appContext;
        if (context == null || thread == null || thread.isEmpty()) return false;
        String kept = cleanName(name);
        synchronized (LOCK) {
            try {
                Map<String, String> names = loadNames(context);
                String key = clip(thread, MAX_THREAD_CHARS);
                names.remove(key);
                if (!kept.isEmpty()) names.put(key, kept);
                // The oldest pick goes first, so a name just picked always stays.
                while (names.size() > MAX_NAMES) {
                    Iterator<String> oldest = names.keySet().iterator();
                    oldest.next();
                    oldest.remove();
                }
                saveNames(context, names);
                return true;
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't save a chat name", failure);
                return false;
            }
        }
    }

    /** A typed chat name the way {@link #rename} keeps it: one line, trimmed, at most MAX_NAME_CHARS. */
    static String cleanName(String name) {
        return name == null ? "" : clip(name.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ').trim(), MAX_NAME_CHARS);
    }

    /** How long messages stay, in milliseconds, or 0 when they stay until the log is cleared. */
    static long keepMs(long now) {
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null) return MAX_AGE_MS;
        int days = keepDays(prefs.getInt(KEEP_DAYS, 30));
        long changed = prefs.getLong(KEEP_CHANGED, 0);
        // A clock moved back can't stretch the wait either.
        if (changed > 0 && now >= changed && now - changed < KEEP_GRACE_MS) days = longer(days, keepDays(prefs.getInt(KEEP_BEFORE, days)));
        return days == 0 ? 0 : days * DAY_MS;
    }

    /** The picked time in days, one of KEEP_CHOICES; anything else reads as the default 30. */
    static int keepDays(int days) {
        for (int choice : KEEP_CHOICES) if (choice == days) return days;
        return 30;
    }

    private static int longer(int days, int other) {
        return days == 0 || other == 0 ? 0 : Math.max(days, other);
    }

    /**
     * Picks how long messages stay. What the log kept until now is held for KEEP_GRACE_MS more, so a shorter time removes
     * nothing until then, and picking the old time again in between loses nothing.
     */
    static void keepFor(int days, long now) {
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null) return;
        long kept = keepMs(now);
        prefs.edit().putInt(KEEP_DAYS, keepDays(days)).putInt(KEEP_BEFORE, kept == 0 ? 0 : (int) (kept / DAY_MS))
            .putLong(KEEP_CHANGED, now).apply();
    }

    /** The picked time in days, the grace after a change aside. */
    static int keepDays() {
        SharedPreferences prefs = Settings.preferences;
        return prefs == null ? 30 : keepDays(prefs.getInt(KEEP_DAYS, 30));
    }

    /** Deletes only the file {@link #load} set aside. Nothing can open it, and the live log stays as it is. */
    static boolean removeSetAside() {
        Context context = Settings.appContext;
        if (context == null) return false;
        synchronized (LOCK) {
            File aside = new File(context.getFilesDir(), DAMAGED);
            if (!aside.exists() || aside.delete()) return true;
            Settings.hookFailedPrivately(KEY, "Can't delete the set-aside message log", new IOException("delete failed: " + DAMAGED));
            return false;
        }
    }

    /** Starts the expiry check once per process. Settings calls it at startup when the control is installed. */
    static void scheduleExpiry() {
        if (EXPIRY_SCHEDULED.compareAndSet(false, true)) {
            WRITER.scheduleWithFixedDelay(MessageLog::expireNow, EXPIRY_DELAY_MS, EXPIRY_PERIOD_MS, TimeUnit.MILLISECONDS);
        }
    }

    /** Rewrites the file without its expired entries. Runs with the switch off too, since Off keeps but doesn't extend. */
    static void expireNow() {
        Context context = Settings.appContext;
        if (context == null) return;
        try {
            synchronized (LOCK) {
                if (!new File(context.getFilesDir(), FILE).exists()) return;
                List<Entry> entries = load(context);
                if (expire(context, entries, System.currentTimeMillis()) || repairedOnRead) save(context, entries);
            }
        } catch (Throwable failure) {
            // Caught here because a periodic task that throws is never run again.
            Settings.hookFailedPrivately(KEY, "Can't expire old messages in the log", failure);
        }
    }

    /**
     * A repatch without this control leaves the file and its key behind, and the settings screen can't clear them any
     * more. Settings calls this at startup then, so the log doesn't outlive the control. Returns the clear, or null.
     */
    static java.util.concurrent.Future<?> dropLeftovers(Context context) {
        for (String name : FILES) {
            if (new File(context.getFilesDir(), name).exists()) return WRITER.submit(() -> { clear(); });
        }
        return null;
    }

    /** Everything the log writes into Messenger's files folder. */
    private static final String[] FILES = {FILE, FILE + ".tmp", DAMAGED, NAMES, NAMES + ".tmp", MessageLogMedia.DIR, MessageLogFaces.DIR};

    /** Deletes the file, anything set aside and the key, and drops messages still waiting to be written. */
    static boolean clear() {
        return clear(null);
    }

    /** {@link #clear} that adds the messages it drops from the queue to [taken], in the same step as dropping them. */
    private static boolean clear(List<Entry> taken) {
        Context context = Settings.appContext;
        boolean cleared = context != null;
        synchronized (LOCK) {
            synchronized (PENDING) {
                if (taken != null) taken.addAll(PENDING);
                PENDING.clear();
            }
            // Names Auto reply noted for messages not written yet go with them, and so do their faces.
            synchronized (NOTED) {
                NOTED.clear();
                NOTED_FACES.clear();
            }
            if (context != null) {
                if (!MessageLogMedia.deleteAll(context)) cleared = false;
                if (!MessageLogFaces.deleteAll(context)) cleared = false;
                for (String name : FILES) {
                    File file = new File(context.getFilesDir(), name);
                    if (file.exists() && !file.delete()) {
                        cleared = false;
                        Settings.hookFailedPrivately(KEY, "Can't delete the message log",
                            new IOException("delete failed: " + name));
                    }
                }
            }
            try {
                vault().forget();
            } catch (Throwable failure) {
                cleared = false;
                Settings.hookFailedPrivately(KEY, "Can't drop the message log key", failure);
            }
        }
        return cleared;
    }

    /** A clear's outcome, with what it took: the messages oldest first, the chats' names, the pictures and the faces, opened. */
    static final class Cleared {
        final boolean cleared;
        final List<Entry> removed;
        final Map<String, String> names;
        final Map<String, byte[]> pictures;
        final Map<String, byte[]> faces;
        Cleared(boolean cleared, List<Entry> removed) {
            this(cleared, removed, new LinkedHashMap<>(), new LinkedHashMap<>(), new LinkedHashMap<>());
        }
        Cleared(boolean cleared, List<Entry> removed, Map<String, String> names, Map<String, byte[]> pictures, Map<String, byte[]> faces) {
            this.cleared = cleared;
            this.removed = removed;
            this.names = names;
            this.pictures = pictures;
            this.faces = faces;
        }
    }

    /**
     * {@link #clear} that hands back what it took, the file's messages then the ones waiting to be written, for the
     * settings screen's Undo, with the chats' names, the pictures and the faces. The copy lives in memory only, and the
     * pictures are held to MessageLogMedia.MAX_TOTAL_BYTES and the faces to MessageLogFaces.MAX_TOTAL_BYTES. A log that
     * can't be read comes back with nothing to put back.
     */
    static Cleared clearForUndo() {
        Context context = Settings.appContext;
        List<Entry> removed = new ArrayList<>();
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, byte[]> pictures = new LinkedHashMap<>();
        Map<String, byte[]> faces = new LinkedHashMap<>();
        synchronized (LOCK) {
            if (context != null) {
                try {
                    // read, not load: load sets a damaged file aside and answers with an empty log, which would put
                    // back only the queued few here.
                    removed.addAll(read(new File(context.getFilesDir(), FILE)));
                } catch (Throwable unreadable) {
                    // Putting back only the queued few would read as the whole log coming back.
                    return new Cleared(clear(), new ArrayList<>());
                }
                names.putAll(loadNames(context));
                pictures.putAll(MessageLogMedia.openAll(context, removed));
                faces.putAll(MessageLogFaces.openAll(context));
            }
            // A message queued while the file was read is taken with the rest, never dropped unseen.
            return new Cleared(clear(removed), removed, names, pictures, faces);
        }
    }

    /** Puts back the messages a clear took, for tests that don't need its names or pictures. */
    static boolean restore(List<Entry> removed) {
        return restore(new Cleared(true, removed));
    }

    /**
     * Puts back what a clear took, ahead of anything logged since, within the usual limits and under a new key. A name
     * picked since the clear stays.
     */
    static boolean restore(Cleared what) {
        Context context = Settings.appContext;
        if (context == null) return false;
        synchronized (LOCK) {
            try {
                MessageLogMedia.restore(context, what.pictures);
                MessageLogFaces.restore(context, what.faces);
                Map<String, String> names = new LinkedHashMap<>(what.names);
                names.putAll(loadNames(context));
                if (!names.isEmpty()) saveNames(context, names);
                List<Entry> entries = new ArrayList<>(what.removed);
                entries.addAll(load(context));
                expire(context, entries, System.currentTimeMillis());
                save(context, entries);
                return true;
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't put the message log back", failure);
                return false;
            }
        }
    }

    /**
     * Drops expired entries, then the oldest until the count and the plaintext size fit, so the newest always stay.
     * Returns whether anything was dropped.
     */
    static boolean prune(List<Entry> entries, long now) {
        int before = entries.size();
        long keep = keepMs(now);
        if (keep > 0) {
            long cutoff = now - keep;
            entries.removeIf(entry -> entry.time < cutoff);
        }
        trim(entries);
        return entries.size() != before;
    }

    /** Drops the oldest until the count and the plaintext size fit. Returns whether anything was dropped. */
    private static boolean trim(List<Entry> entries) {
        long bytes = 0;
        int first = 0;
        for (int i = entries.size() - 1; i >= 0; i--) {
            bytes += line(entries.get(i)).getBytes(StandardCharsets.UTF_8).length;
            if (bytes > MAX_PLAIN_BYTES || entries.size() - i > MAX_ENTRIES) {
                first = i + 1;
                break;
            }
        }
        if (first > 0) entries.subList(0, first).clear();
        return first > 0;
    }

    /**
     * {@link #prune}, with what it's about to drop added to the month's file first when that's been asked for. It copies with
     * the log's switch off too, since Off still lets stored messages expire. A file that can't be written leaves expired
     * messages for the next check, but the size limits still hold, because past them the log can't be read back at all. A
     * copy can land twice if the log's own write then fails, which beats not landing.
     */
    private static boolean expire(Context context, List<Entry> entries, long now) {
        SharedPreferences prefs = Settings.preferences;
        if (Build.VERSION.SDK_INT < 29 || prefs == null || !prefs.getBoolean(SAVE_EXPIRING, false)) return prune(entries, now);
        List<Entry> kept = new ArrayList<>(entries);
        if (!prune(kept, now)) return false;
        Set<Entry> staying = Collections.newSetFromMap(new IdentityHashMap<>());
        staying.addAll(kept);
        List<Entry> leaving = new ArrayList<>(entries);
        leaving.removeIf(staying::contains);
        try {
            MessageLogExport.saveExpiring(context, leaving, loadNames(context), now);
        } catch (IOException | RuntimeException failure) {
            Settings.hookFailedPrivately(KEY, "Can't save expiring messages", failure);
            return trim(entries);
        }
        entries.clear();
        entries.addAll(kept);
        return true;
    }

    /** The log's file content could not have come from this log, or no longer opens with its key. */
    static final class Damaged extends Exception {
        Damaged(String why, Throwable cause) {
            super(why, cause);
        }
    }

    /**
     * Reads the log. A file that can't be the log's own, or that its key no longer opens, is moved aside (replacing any
     * earlier one) so the log keeps working instead of failing on every message. Other failures, like a busy keystore,
     * are thrown and the file stays where it is.
     */
    private static List<Entry> load(Context context) throws Exception {
        File file = new File(context.getFilesDir(), FILE);
        try {
            return read(file);
        } catch (Damaged damaged) {
            File aside = new File(context.getFilesDir(), DAMAGED);
            if (aside.exists()) aside.delete();
            if (!file.renameTo(aside)) file.delete();
            Settings.hookFailedPrivately(KEY, "Set aside a message log it can't read", damaged);
            return new ArrayList<>();
        }
    }

    /**
     * Set by {@link #read} when a stored time had to be moved. The callers hold {@link #LOCK}, and they write the file
     * back even when nothing expired, or a time the clock got wrong would read as fresh on every run and never expire.
     */
    static boolean repairedOnRead;

    /**
     * A sealed file's plaintext, null when there's no file. Throws {@link Damaged} for a file this log can't have written,
     * or one its key doesn't open.
     */
    static byte[] open(File file, long max) throws Exception {
        return open(file, max, vault());
    }

    /** As {@link #open(File, long)}, sealed with [vault] instead of the log's own. */
    static byte[] open(File file, long max, Vault vault) throws Exception {
        if (!file.exists()) return null;
        if (file.length() > max) throw new Damaged("too large: " + file.length(), null);
        byte[] blob = readAll(file, max);
        if (blob.length == 0) return new byte[0];
        // Shorter than an IV and a tag never reaches the tag check, and the keystore reports it as a size error instead.
        if (blob.length < IV_BYTES + TAG_BITS / 8) throw new Damaged("too short: " + blob.length, null);
        try {
            return vault.open(blob);
        } catch (AEADBadTagException wrongKey) {
            throw new Damaged("doesn't open", wrongKey);
        }
    }

    private static String openText(File file) throws Exception {
        byte[] plain = open(file, MAX_FILE_BYTES);
        return plain == null ? "" : new String(plain, StandardCharsets.UTF_8);
    }

    static List<Entry> read(File file) throws Exception {
        List<Entry> entries = new ArrayList<>();
        repairedOnRead = false;
        String plain = openText(file);
        long latest = System.currentTimeMillis() + FUTURE_SLACK_MS;
        for (String line : plain.split("\n", -1)) {
            if (line.isEmpty()) continue;
            // Logs written before names were kept have three columns, before unsends were marked five, before
            // attachments were kept seven, and before voice clips were kept eight. A message you sent has ten (#441).
            String[] parts = line.split("\t", -1);
            if (parts.length < 3) continue;
            long time;
            try {
                time = Long.parseLong(parts[0]);
            } catch (NumberFormatException malformed) {
                continue;
            }
            if (time > latest) {
                time = System.currentTimeMillis();
                repairedOnRead = true;
            }
            entries.add(new Entry(time, clip(unescape(parts[1]), MAX_THREAD_CHARS), clip(unescape(parts[2]), MAX_TEXT_CHARS),
                parts.length > 3 ? clip(unescape(parts[3]), MAX_NAME_CHARS) : "",
                parts.length > 4 ? clip(unescape(parts[4]), MAX_NAME_CHARS) : "",
                parts.length > 5 ? clip(unescape(parts[5]), MAX_ID_CHARS) : "",
                parts.length > 6 && "1".equals(parts[6]),
                parts.length > 7 && !parts[7].isEmpty(),
                parts.length > 7 && !NO_PICTURE.equals(parts[7]) ? clip(unescape(parts[7]), MAX_ID_CHARS) : "",
                parts.length > 8 ? kind(parts[8]) : "", "", parts.length > 9 && MINE.equals(parts[9])));
        }
        return entries;
    }

    /** The tenth column of a message you sent. */
    private static final String MINE = "1";

    /** The eighth column of an attachment the notification showed no picture for. */
    private static final String NO_PICTURE = "-";

    /** A kind this log knows how to show, else the empty kind, which is the picture every entry before kinds was. */
    private static String kind(String written) {
        return MessageLogAttachment.AUDIO.equals(written) || MessageLogAttachment.VIDEO.equals(written) ? written : "";
    }

    /** Writes the whole log, or deletes the file when nothing is left, then drops the pictures and faces no entry keeps. */
    private static void save(Context context, List<Entry> entries) throws Exception {
        if (entries.isEmpty()) {
            File file = new File(context.getFilesDir(), FILE);
            if (file.exists() && !file.delete()) throw new IOException("delete failed: " + FILE);
        } else {
            write(context, entries);
        }
        MessageLogMedia.tidy(context, entries);
        MessageLogFaces.tidy(context, entries);
    }

    /**
     * Writes to a temporary file, syncs it, then moves it over the log in one step. If the move fails the old log stays
     * as it was and the write counts as failed; it never writes into the log in place.
     */
    static void write(Context context, List<Entry> entries) throws Exception {
        StringBuilder plain = new StringBuilder();
        for (Entry entry : entries) plain.append(line(entry));
        sealInto(context.getFilesDir(), FILE, plain.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Seals [plain] into [name] in [dir] through a synced temporary file and one atomic move. */
    static void sealInto(File dir, String name, byte[] plain) throws Exception {
        sealInto(dir, name, plain, vault());
    }

    /** As {@link #sealInto(File, String, byte[])}, sealed with [vault] instead of the log's own. */
    static void sealInto(File dir, String name, byte[] plain, Vault vault) throws Exception {
        byte[] blob = vault.seal(plain);
        // One write and move at a time: two writers of one file shared its .tmp, so the later move found it gone (#427).
        synchronized (SEAL_LOCK) {
            File temp = new File(dir, name + ".tmp");
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(blob);
                out.getFD().sync();
            }
            try {
                // An atomic move replaces the old file on Android (rename) and on the JVM the tests run on.
                Files.move(temp.toPath(), new File(dir, name).toPath(), StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException failed) {
                temp.delete();
                throw failed;
            }
        }
    }

    private static final Object SEAL_LOCK = new Object();

    private static String line(Entry entry) {
        String start = entry.time + "\t" + escape(entry.thread) + "\t" + escape(entry.text);
        if (entry.mine) {
            // Every column up to the tenth. A log of anyone else's messages reads and writes as it always did.
            return start + "\t" + escape(entry.sender) + "\t" + escape(entry.chat) + "\t" + escape(entry.id) + "\t" + (entry.unsent ? "1" : "") +
                "\t" + (entry.attachment ? entry.media.isEmpty() ? NO_PICTURE : escape(entry.media) : "") + "\t" + escape(entry.mediaType) +
                "\t" + MINE + "\n";
        }
        if (entry.attachment) {
            // The kind is written only for what isn't a picture, so a log of pictures reads and writes as it always did.
            return start + "\t" + escape(entry.sender) + "\t" + escape(entry.chat) + "\t" + escape(entry.id) + "\t" + (entry.unsent ? "1" : "") +
                "\t" + (entry.media.isEmpty() ? NO_PICTURE : escape(entry.media)) +
                (entry.mediaType.isEmpty() ? "" : "\t" + escape(entry.mediaType)) + "\n";
        }
        if (!entry.id.isEmpty() || entry.unsent) {
            return start + "\t" + escape(entry.sender) + "\t" + escape(entry.chat) + "\t" + escape(entry.id) + "\t" + (entry.unsent ? "1" : "") + "\n";
        }
        if (entry.sender.isEmpty() && entry.chat.isEmpty()) return start + "\n";
        return start + "\t" + escape(entry.sender) + "\t" + escape(entry.chat) + "\n";
    }

    /** Cuts long text, never between the two halves of an emoji, and marks the cut. */
    static String clip(String value, int max) {
        if (value.length() <= max) return value;
        int end = max - 1;
        if (Character.isHighSurrogate(value.charAt(end - 1))) end--;
        return value.substring(0, end) + "\u2026";
    }

    private static byte[] readAll(File file, long max) throws IOException, Damaged {
        try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                if (out.size() > max) throw new Damaged("grew while reading", null);
            }
            return out.toByteArray();
        }
    }

    static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t");
    }

    static String unescape(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                out.append(next == 'n' ? '\n' : next == 't' ? '\t' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /** AES-GCM with a 256-bit key the Android keystore holds, so the key never leaves the phone. */
    static final class KeystoreVault implements Vault {
        /** Which keystore key this seals with. The log's own unless a caller asks for another. */
        private final String alias;

        KeystoreVault() {
            this(KEY_ALIAS);
        }

        KeystoreVault(String alias) {
            this.alias = alias;
        }

        private SecretKey key() throws Exception {
            KeyStore store = KeyStore.getInstance("AndroidKeyStore");
            store.load(null);
            KeyStore.Entry entry = store.getEntry(alias, null);
            if (entry instanceof KeyStore.SecretKeyEntry) return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(alias,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
            return generator.generateKey();
        }

        @Override public byte[] seal(byte[] plain) throws Exception {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key());
            byte[] iv = cipher.getIV();
            byte[] body = cipher.doFinal(plain);
            byte[] blob = new byte[iv.length + body.length];
            System.arraycopy(iv, 0, blob, 0, iv.length);
            System.arraycopy(body, 0, blob, iv.length, body.length);
            return blob;
        }

        @Override public byte[] open(byte[] blob) throws Exception {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[IV_BYTES];
            System.arraycopy(blob, 0, iv, 0, IV_BYTES);
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(blob, IV_BYTES, blob.length - IV_BYTES);
        }

        @Override public void forget() throws Exception {
            KeyStore store = KeyStore.getInstance("AndroidKeyStore");
            store.load(null);
            if (store.containsAlias(alias)) store.deleteEntry(alias);
        }
    }
}
