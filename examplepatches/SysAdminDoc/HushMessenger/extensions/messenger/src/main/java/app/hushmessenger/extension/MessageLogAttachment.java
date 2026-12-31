package app.hushmessenger.extension;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * The files the message log keeps for a photo, video or voice message. A message arrives carrying the address of its own
 * media, and Messenger fetches that only when the photo is opened or the clip is played, so an unsend before then takes
 * the media with it and leaves the log's entry with nothing to show. With {@link MessageLog#KEEP_PHOTOS},
 * {@link MessageLog#KEEP_VIDEOS} or {@link MessageLog#KEEP_VOICE} on, the file is fetched as the message is logged and
 * sealed with the log's own key, so it stays in the log's screen afterwards.
 *
 * Everything is read off the message object the notification hook hands over, by type rather than by field name: the
 * message carries attachments, an attachment carries its audio, image or video, the audio has exactly one address, the
 * image has maps of addresses with a size against each, and the video has its own address beside its thumbnail's. Those
 * type names are the same in every build, while the field names are not, so nothing here has to be recorded per build.
 *
 * In an encrypted chat the picture's address isn't a server's but one Messenger serves from inside the app, naming the
 * preview first and the file itself second, and it stands for a video as well as a photo, since a video arrives behind
 * its preview picture. That file is read through Messenger's own server off its thread, and the bytes say what it is.
 * A video or voice clip sent on its own gets no such address, since Messenger builds one only for a picture, so the
 * translator that turns the push into a message asks here first and builds one for a clip the log keeps (#239).
 */
final class MessageLogAttachment {
    private MessageLogAttachment() {}

    private static final String ATTACHMENT = "com.facebook.messaging.model.attachment.Attachment";
    private static final String AUDIO_DATA = "com.facebook.messaging.model.attachment.AudioData";
    private static final String IMAGE_DATA = "com.facebook.messaging.model.attachment.ImageData";
    private static final String IMAGE_MAP = "com.facebook.messaging.model.attachment.AttachmentImageMap";
    private static final String IMAGE_URL = "com.facebook.messaging.model.attachment.ImageUrl";
    private static final String VIDEO_DATA = "com.facebook.messaging.model.attachment.VideoData";
    private static final String URI = "android.net.Uri";
    /** What follows the package name in the address of media Messenger serves from inside the app. */
    private static final String IN_APP_SERVER = ".tam-attachment";

    /** What an entry's media is when the kept file is a voice clip. A photo keeps the empty kind a picture always had. */
    static final String AUDIO = "audio";
    /** A photo's kind. The log has always kept photos, so its files stay the ones with no kind written against them. */
    static final String PHOTO = "";
    /** A video's kind. */
    static final String VIDEO = "video";
    /** A clip bigger than this isn't kept. A minute of Messenger's voice audio is a few hundred kilobytes. */
    static final int MAX_AUDIO_BYTES = 4 * 1024 * 1024;
    /** A photo bigger than this isn't kept. Messenger sends a camera photo at around a megabyte. */
    static final int MAX_PHOTO_BYTES = 8 * 1024 * 1024;
    /**
     * A video bigger than this isn't kept. Messenger shrinks what it sends, so a short one is a few megabytes, and the
     * log holds its files to MessageLogMedia.MAX_TOTAL_BYTES in any case.
     */
    static final int MAX_VIDEO_BYTES = 16 * 1024 * 1024;
    private static final int TIMEOUT_MS = 20_000;
    /** Files waiting to be fetched. Past it the oldest waiting is dropped, and its message is still logged. */
    private static final int MAX_WAITING = 16;

    /**
     * The list fields of each class that has been looked at, so the walk runs once per build and not once per message.
     * Weak on the class, since a key held strongly would pin Messenger's class loader.
     */
    private static final Map<Class<?>, Field[]> FIELDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Field[] NONE = new Field[0];

    private static final ThreadPoolExecutor FETCHER = new ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(MAX_WAITING), runnable -> {
            Thread thread = new Thread(runnable, "HushMessageLogMedia");
            thread.setDaemon(true);
            return thread;
        }, new ThreadPoolExecutor.DiscardOldestPolicy());

    /** Where fetches run, so a test can run one on its own thread or hold it. */
    static java.util.concurrent.Executor fetchOn = FETCHER;

    /** Lookups waiting to run. Past it the oldest waiting is dropped, and Messenger's own copy still runs later. */
    private static final int MAX_LOOKUPS = 16;

    /** Runs Messenger's queued attachment lookups on a thread of their own, so a long download never holds one up. */
    private static final ThreadPoolExecutor LOOKER = new ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(MAX_LOOKUPS), runnable -> {
            Thread thread = new Thread(runnable, "HushMessageLogLookup");
            thread.setDaemon(true);
            return thread;
        }, new ThreadPoolExecutor.DiscardOldestPolicy());

    /** Where those lookups run, so a test can run one on its own thread. */
    static java.util.concurrent.Executor lookUpOn = LOOKER;
    /**
     * #70: Messenger queues an encrypted chat's attachment lookup before the message is in its store (on a phone the task
     * came 0.4 s ahead of the message's notification, and a lookup run right then found nothing), so the log runs it this
     * long after it's queued, a few times, while the message is still there to look up.
     */
    static final long[] LOOK_UP_AFTER_MS = {2_000, 8_000, 30_000};
    /** Sets up one of those runs, so a test can run it at once or hold it. The run itself goes where lookups run. */
    static java.util.function.ObjLongConsumer<Runnable> lookUpAfter = (task, delayMs) -> MessageLog.runLater(() -> {
        try {
            lookUpOn.execute(task);
        } catch (RuntimeException rejected) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't set up an encrypted chat's media lookup", rejected);
        }
    }, delayMs);
    /** Takes the address over from the download, so a test can answer without a network. */
    static java.util.function.Function<String, byte[]> download = MessageLogAttachment::get;
    /** The same for asking how big a file is without fetching it. */
    static java.util.function.ToLongFunction<String> measure = MessageLogAttachment::length;
    /** The same for media Messenger serves from inside the app. */
    static java.util.function.Function<String, byte[]> openInApp = MessageLogAttachment::readInApp;

    /**
     * #239: an encrypted chat's message is handed over before Messenger has its file on the phone. Its server resolves
     * the address to where the file will be, and opening that fails until the download lands, so in-app media that
     * can't be read yet is asked for again this long after each try, about three minutes in all.
     */
    static final long[] TRY_AGAIN_MS = {3_000, 6_000, 12_000, 24_000, 48_000, 96_000};
    /** Messages whose in-app media is waiting for another try, by chat and id, at most {@link #MAX_WAITING}. */
    private static final java.util.Set<String> TRYING_AGAIN = Collections.synchronizedSet(new java.util.HashSet<>());
    /** Sets up the next try, so a test can run it at once or hold it. The try itself runs where fetches run. */
    static java.util.function.ObjLongConsumer<Runnable> tryAgainAfter = (task, delayMs) -> MessageLog.runLater(() -> {
        try {
            fetchOn.execute(task);
        } catch (RuntimeException rejected) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't set up a message's download", rejected);
        }
    }, delayMs);
    /** Why the last read from inside the app found nothing, on the thread that read it, for the log's line. */
    private static final ThreadLocal<String> IN_APP_MISS = new ThreadLocal<>();
    /**
     * Whether the last read from inside the app got only the preview: the file itself didn't answer and the address as it
     * came did, which Messenger's server answers with the preview first (#307).
     */
    private static final ThreadLocal<Boolean> IN_APP_PREVIEW = new ThreadLocal<>();
    /** How many names {@link #FULL} remembers. One message's two copies arrive seconds apart, so a few are plenty. */
    static final int MAX_FULL = 64;
    /**
     * #307: the names a file was sealed under at the size it was sent, read or downloaded here. A copy of the same message
     * finds its file already kept by this. A picture under that name that came from anywhere else is the notification's
     * preview or an encrypted chat's, and the file itself still replaces it.
     */
    private static final java.util.Set<String> FULL = Collections.synchronizedSet(Collections.newSetFromMap(
        new LinkedHashMap<String, Boolean>() {
            @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > MAX_FULL;
            }
        }));

    /**
     * What to fetch for one message and what the file will be. A video arrives with its own address and its thumbnail's,
     * and nothing on the message says which is which, so both are carried here and told apart off Messenger's thread.
     * Media an encrypted chat keeps inside the app has no kind here: its addresses are tried in turn, and the file read
     * says whether it's a photo or a video.
     */
    static final class Found {
        final String[] addresses;
        /** Null for media read from inside the app, whose kind only the file itself shows. */
        final String kind;
        /**
         * Whether the entry may hold words only and becomes an attachment when the file is kept, with its words. True for
         * an address Messenger's attachment lookup gave, whose message came with words only ("Sent a photo"), and for an
         * encrypted chat's in-app media on the message itself: Messenger's push translator gives that message the
         * notification's words as its text beside the attachment (#70).
         */
        final boolean lookedUp;

        Found(String address, String kind) {
            this(new String[] {address}, kind);
        }

        Found(String[] addresses, String kind) {
            this(addresses, kind, false);
        }

        Found(String[] addresses, String kind, boolean lookedUp) {
            this(addresses, kind, lookedUp, null);
        }

        private Found(String[] addresses, String kind, boolean lookedUp, String standIn) {
            this.addresses = addresses;
            this.kind = kind;
            this.lookedUp = lookedUp;
            this.standIn = standIn;
        }

        /**
         * #307: the name of the preview kept for this message while the file itself wasn't on the phone yet, which the
         * file replaces once it's read. Null when nothing stands in for it.
         */
        final String standIn;

        /** The same media asked for at the file itself alone, with [standIn] kept for it in the meantime. */
        Found itselfOnly(String standIn) {
            return new Found(new String[] {addresses[0]}, null, lookedUp, standIn);
        }

        /** The one address, for a kind that only ever has one. */
        String address() {
            return addresses[0];
        }
    }

    /**
     * The media on [message] worth keeping, or null when it carries none, every switch is off, or the message object
     * isn't shaped the way this build's was. Runs on Messenger's own thread, so it only reads fields and never fetches.
     */
    static Found found(Object message) {
        if (message == null || !(kept(AUDIO) || kept(PHOTO) || kept(VIDEO))) return null;
        try {
            for (Field field : fields(message.getClass())) {
                Object attachments = field.get(message);
                if (!(attachments instanceof List)) continue;
                for (Object attachment : (List<?>) attachments) {
                    Found found = foundOn(attachment);
                    if (found != null) return found;
                }
            }
        } catch (Throwable unreadable) {
            // The message is still logged, without its media.
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't read a message's media address", unreadable);
        }
        return null;
    }

    /**
     * Whether any media is being kept. A looked-up encrypted file's kind is only known once it's read, so a voice clip
     * goes the same way as a photo or video until then.
     */
    static boolean keptAny() {
        return kept(PHOTO) || kept(VIDEO) || kept(AUDIO);
    }

    /** Whether media of [kind] is being kept: the log itself on and usable, and the switch under it on. */
    static boolean kept(String kind) {
        android.content.SharedPreferences prefs = Settings.preferences;
        String key = AUDIO.equals(kind) ? MessageLog.KEEP_VOICE : VIDEO.equals(kind) ? MessageLog.KEEP_VIDEOS : MessageLog.KEEP_PHOTOS;
        return prefs != null && prefs.getBoolean(key, false) && Settings.wouldUse(MessageLog.KEY);
    }

    /**
     * The list fields of [type], which is where attachments sit. Every list is looked at, since none is named here.
     * {@link MessageLogLink} walks the same lists for a shared address.
     */
    static Field[] fields(Class<?> type) {
        Field[] known = FIELDS.get(type);
        if (known != null) return known;
        List<Field> lists = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (!List.class.isAssignableFrom(field.getType())) continue;
            try {
                field.setAccessible(true);
            } catch (RuntimeException sealed) {
                continue;
            }
            lists.add(field);
        }
        Field[] found = lists.isEmpty() ? NONE : lists.toArray(NONE);
        FIELDS.put(type, found);
        return found;
    }

    /** What's worth keeping on [attachment], or null when it isn't an attachment or carries nothing this log keeps. */
    private static Found foundOn(Object attachment) throws Exception {
        if (attachment == null || !ATTACHMENT.equals(attachment.getClass().getName())) return null;
        if (kept(AUDIO)) {
            Object audio = only(attachment, AUDIO_DATA);
            String address = audio == null ? null : signed(only(audio, URI));
            if (address != null) return new Found(address, AUDIO);
        }
        if (kept(VIDEO)) {
            Object video = only(attachment, VIDEO_DATA);
            String[] addresses = video == null ? null : addressesOn(video);
            if (addresses != null) return new Found(addresses, VIDEO);
        }
        Object image = only(attachment, IMAGE_DATA);
        String address = image == null ? null : largest(image);
        if (address == null) return heldFor(attachment);
        // An encrypted chat's picture may be a video's preview, so it's carried with either switch on and sorted later.
        // Its message has the notification's words as text, so the entry takes the file with them (#70).
        if (inApp(address)) return kept(PHOTO) || kept(VIDEO) ? new Found(inAppAddresses(address), null, true) : null;
        return kept(PHOTO) ? new Found(address, PHOTO) : null;
    }

    /**
     * Whether [address] is one Messenger serves from inside this app, the way it hands over an encrypted chat's media.
     * Messenger writes it as content:// or, on the accounts it has moved to its newer media store, msys://, with the
     * same server, message and tokens either way (#239). Only the content:// one opens, so that's the one read.
     */
    static boolean inApp(String address) {
        Context context = Settings.appContext;
        if (context == null || address == null) return false;
        String server = context.getPackageName() + IN_APP_SERVER + "/";
        return address.startsWith(CONTENT + server) || address.startsWith(MSYS + server);
    }

    private static final String CONTENT = "content://";
    private static final String MSYS = "msys://";

    /**
     * The addresses to read in-app media at [address] from, best first. Messenger's address names the message, then the
     * preview, then the file itself, and its server answers with the first of the two it can find, which is the preview.
     * So the file itself is asked for on its own first, and the address as it came follows for when it can't be had.
     */
    static String[] inAppAddresses(String address) {
        String readable = address.startsWith(MSYS) ? CONTENT + address.substring(MSYS.length()) : address;
        Uri uri = Uri.parse(readable);
        List<String> path = uri.getPathSegments();
        if (path.size() < 3) return new String[] {readable};
        String itself = new Uri.Builder().scheme(uri.getScheme()).encodedAuthority(uri.getEncodedAuthority())
            .appendPath(path.get(0)).appendPath(path.get(2)).encodedQuery(uri.getEncodedQuery()).build().toString();
        return new String[] {itself, readable};
    }

    /** One clip on its way through the encrypted chat translator, and whether its address was asked for. */
    private static final class Clip {
        final Object attachment;
        boolean asked;

        Clip(Object attachment) {
            this.attachment = attachment;
        }
    }

    /** The clip the translator is on, from its attachment's note to its picture, on the translator's own thread. */
    private static final ThreadLocal<Clip> CLIP = new ThreadLocal<>();
    /** Clips' addresses held for when their message is logged, at most this many, the oldest dropped first. */
    static final int MAX_HELD = 32;
    /** The held addresses, by everything the attachment says in words, which its message's copy says the same way. */
    private static final Map<String, String[]> HELD = Collections.synchronizedMap(new LinkedHashMap<String, String[]>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String[]> eldest) {
            return size() > MAX_HELD;
        }
    });
    /** The text fields of each attachment class looked at, weak on the class like {@link #FIELDS}. */
    private static final Map<Class<?>, Field[]> TEXT_FIELDS = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * An encrypted chat's push for a video or voice clip gets no in-app address: Messenger's translator builds one only
     * for a picture. It hands its attachment here before asking whether it's one, and a clip the log keeps is noted.
     */
    static void noteEncrypted(Object attachment) {
        String kind = attachment == null ? null : clipKind(attachment);
        if (kind == null || !kept(kind)) CLIP.remove();
        else CLIP.set(new Clip(attachment));
    }

    /**
     * Messenger's answer to whether the attachment it just handed over is a picture. A noted clip it said no to gets -1,
     * which has Messenger build the address it builds for a picture, after checking the push carries what that needs.
     */
    static int answerEncrypted(int answer) {
        Clip clip = CLIP.get();
        if (clip == null) return answer;
        if (answer != 0) {
            CLIP.remove();
            return answer;
        }
        clip.asked = true;
        return -1;
    }

    /**
     * The picture Messenger built at the end of that block. A clip's goes back as null, so its attachment leaves with no
     * picture as it would have, and the address in it is held for the message's log entry. Anything else goes back as is.
     */
    static Object pictureEncrypted(Object image) {
        Clip clip = CLIP.get();
        if (clip == null || !clip.asked) return image;
        CLIP.remove();
        try {
            String address = image == null ? null : largest(image);
            String key = textOf(clip.attachment);
            if (inApp(address) && key != null) {
                HELD.put(key, inAppAddresses(address));
                android.util.Log.i("HushMessenger", "message_log: an encrypted chat's " + clipKind(clip.attachment)
                    + " clip has its in-app address held for its message");
            }
        } catch (Throwable unreadable) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't read an encrypted clip's address", unreadable);
        }
        return null;
    }

    /** [word]'s shape with nothing of it: how many digits, a mid. id, or how many characters. */
    static String wordShape(String word) {
        if (word == null) return "nothing";
        if (word.startsWith("mid.")) return "a mid. id";
        boolean digits = !word.isEmpty();
        for (int i = 0; i < word.length() && digits; i++) digits = word.charAt(i) >= '0' && word.charAt(i) <= '9';
        return word.length() + (digits ? " digits" : " characters");
    }

    /** What {@link #shapeOf} says of a message with no attachment on it. */
    static final String NO_ATTACHMENT = "no attachment";

    /**
     * What [message]'s attachments carry, in words with no address, name or text of the message in them, for the log line
     * a photo or video message gets when nothing on it can be kept.
     */
    static String shapeOf(Object message) {
        if (message == null) return "no message";
        try {
            int attachments = 0;
            String first = "";
            for (Field field : fields(message.getClass())) {
                Object list = field.get(message);
                if (!(list instanceof List)) continue;
                for (Object attachment : (List<?>) list) {
                    if (attachment == null || !ATTACHMENT.equals(attachment.getClass().getName())) continue;
                    if (attachments++ > 0) continue;
                    Object image = only(attachment, IMAGE_DATA);
                    first = "picture " + (image == null ? "none" : addressKind(largest(image)))
                        + ", video " + (only(attachment, VIDEO_DATA) == null ? "no" : "yes")
                        + ", voice " + (only(attachment, AUDIO_DATA) == null ? "no" : "yes")
                        + ", clip held " + (heldFor(attachment) == null ? "no" : "yes");
                }
            }
            return attachments == 0 ? NO_ATTACHMENT : attachments + " attachment(s), the first with " + first;
        } catch (Throwable unreadable) {
            return "unreadable (" + unreadable.getClass().getSimpleName() + ")";
        }
    }

    /** The kind of [address] in a word or two: in-app, web, another scheme by its name, or none. */
    static String addressKind(String address) {
        if (address == null) return "with no address";
        if (inApp(address)) return address.startsWith(MSYS) ? "at an msys in-app address" : "at an in-app address";
        if (address.startsWith("https://") || address.startsWith("http://")) return "at a web address";
        int colon = address.indexOf(':');
        String scheme = colon > 0 && colon <= 12 ? address.substring(0, colon) : "";
        for (int i = 0; i < scheme.length(); i++) {
            char c = scheme.charAt(i);
            if (!(c >= 'a' && c <= 'z') && !(i > 0 && c >= '0' && c <= '9')) return "at an address of no known kind";
        }
        return scheme.isEmpty() ? "at an address of no known kind" : "at a " + scheme + " address";
    }

    /**
     * The address held for [attachment]'s clip, with no kind, since the file read says what it is. Null for none. Its
     * message is the translator's too, with the notification's words as text (#70).
     */
    private static Found heldFor(Object attachment) {
        if (!kept(VIDEO) && !kept(AUDIO)) return null;
        String key = textOf(attachment);
        String[] addresses = key == null ? null : HELD.get(key);
        return addresses == null ? null : new Found(addresses, null, true);
    }

    /** VIDEO or AUDIO by the type [attachment] names, or null for anything else. */
    static String clipKind(Object attachment) {
        if (!ATTACHMENT.equals(attachment.getClass().getName())) return null;
        try {
            for (Field field : textFields(attachment.getClass())) {
                Object value = field.get(attachment);
                if (!(value instanceof String)) continue;
                String type = (String) value;
                if (type.startsWith("video/")) return VIDEO;
                if (type.startsWith("audio/")) return AUDIO;
            }
        } catch (IllegalAccessException sealed) {
            return null;
        }
        return null;
    }

    /** Every text [attachment] holds, in its fields' order, or null when it holds none. */
    static String textOf(Object attachment) {
        if (attachment == null) return null;
        StringBuilder text = new StringBuilder();
        boolean any = false;
        try {
            for (Field field : textFields(attachment.getClass())) {
                Object value = field.get(attachment);
                if (value != null) any = true;
                text.append(value).append((char) 0);
            }
        } catch (IllegalAccessException sealed) {
            return null;
        }
        return any ? text.toString() : null;
    }

    private static Field[] textFields(Class<?> type) {
        Field[] known = TEXT_FIELDS.get(type);
        if (known != null) return known;
        List<Field> text = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (field.getType() != String.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            try {
                field.setAccessible(true);
            } catch (RuntimeException sealed) {
                continue;
            }
            text.add(field);
        }
        Field[] found = text.toArray(NONE);
        TEXT_FIELDS.put(type, found);
        return found;
    }

    /** The long and Long fields of each class looked at, its superclasses' included, for {@link #timesOf}. */
    private static final Map<Class<?>, Field[]> TIME_FIELDS = Collections.synchronizedMap(new WeakHashMap<>());
    /** The range a time in milliseconds since 1970 falls in, about 2001 to 2286, so sizes and lengths never count. */
    private static final long EARLIEST_TIME = 1_000_000_000_000L;
    private static final long LATEST_TIME = 10_000_000_000_000L;
    /** How far apart a looked-up row's time and its message's time can be and still pair. */
    static final long PAIR_WITHIN_MS = 2_000L;
    /** What {@link #gap} answers when there's nothing to compare. */
    static final long NO_GAP = Long.MAX_VALUE;

    private static Field[] timeFields(Class<?> type) {
        Field[] known = TIME_FIELDS.get(type);
        if (known != null) return known;
        List<Field> times = new ArrayList<>();
        for (Class<?> each = type; each != null && each != Object.class; each = each.getSuperclass()) {
            for (Field field : each.getDeclaredFields()) {
                if ((field.getType() != long.class && field.getType() != Long.class)
                        || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                } catch (RuntimeException sealed) {
                    continue;
                }
                times.add(field);
            }
        }
        Field[] found = times.toArray(NONE);
        TIME_FIELDS.put(type, found);
        return found;
    }

    /**
     * #239: every value on [holder] that reads as a time in milliseconds, lowest first. Messenger's lookup row names its
     * message by an id of its own store, never the one on the message, so the time the two share is what pairs them.
     */
    static long[] timesOf(Object holder) {
        if (holder == null) return new long[0];
        java.util.TreeSet<Long> times = new java.util.TreeSet<>();
        try {
            for (Field field : timeFields(holder.getClass())) {
                Object value = field.get(holder);
                if (!(value instanceof Long)) continue;
                long time = (Long) value;
                if (time >= EARLIEST_TIME && time < LATEST_TIME) times.add(time);
            }
        } catch (IllegalAccessException sealed) {
            return new long[0];
        }
        long[] found = new long[times.size()];
        int i = 0;
        for (long time : times) found[i++] = time;
        return found;
    }

    /** The smallest distance between a time in [some] and one in [others], or {@link #NO_GAP} when either has none. */
    static long gap(long[] some, long[] others) {
        long best = NO_GAP;
        if (some == null || others == null) return best;
        for (long one : some) {
            for (long other : others) best = Math.min(best, Math.abs(one - other));
        }
        return best;
    }

    /** An address Messenger's attachment lookup built, with every text and time on the row it built it from. */
    private static final class Looked {
        final java.util.Set<String> words;
        final long[] times;
        final Found found;

        Looked(java.util.Set<String> words, long[] times, Found found) {
            this.words = words;
            this.times = times;
            this.found = found;
        }
    }

    /** Looked-up addresses whose message isn't logged yet, oldest first, at most {@link #MAX_HELD}. Also guards WAITING. */
    private static final java.util.ArrayDeque<Looked> LOOKED = new java.util.ArrayDeque<>();
    /** Logged messages with no media found on them, by id to their chat, at most {@link #MAX_HELD}, oldest let go first. */
    private static final Map<String, String> WAITING = new LinkedHashMap<String, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_HELD;
        }
    };
    /** The times on messages logged with no media, by id, noted just before they wait. Guarded by LOOKED. */
    private static final Map<String, long[]> TIMES = new LinkedHashMap<String, long[]>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, long[]> eldest) {
            return size() > MAX_HELD;
        }
    };
    /** The rows that already went with a message, so Messenger looking one up again doesn't hold it for the next. */
    private static final java.util.Set<java.util.Set<String>> PAIRED = Collections.newSetFromMap(
        new LinkedHashMap<java.util.Set<String>, Boolean>() {
            @Override protected boolean removeEldestEntry(Map.Entry<java.util.Set<String>, Boolean> eldest) {
                return size() > MAX_HELD;
            }
        });

    /**
     * The times on message [id], logged just now with nothing the log can keep. A lookup that comes before or after it
     * pairs with it by those times (#239).
     */
    static void noteTimes(String id, long[] times) {
        if (id == null || id.isEmpty() || times == null || times.length == 0) return;
        synchronized (LOOKED) {
            TIMES.remove(id);
            TIMES.put(id, times);
        }
    }

    /**
     * #70: when an encrypted chat's attachment comes in, Messenger queues the lookup that {@link #lookedUp} hears from,
     * and its queue holds it until Messenger is next in use. A photo unsent before then is gone by the time it's looked
     * up, so with media kept the [task] also runs {@link #LOOK_UP_AFTER_MS} after it's queued. Messenger's own copy
     * still runs later, and a row any run already paired is dropped.
     */
    static void prefetchQueued(Object task) {
        if (!(task instanceof Runnable) || !keptAny()) return;
        Runnable lookup = (Runnable) task;
        for (int i = 0; i < LOOK_UP_AFTER_MS.length; i++) {
            String run = (i + 1) + " of " + LOOK_UP_AFTER_MS.length;
            lookUpAfter.accept(() -> {
                try {
                    lookup.run();
                    android.util.Log.i("HushMessenger", "message_log: an encrypted chat's new media is looked up now ("
                        + run + "), not when Messenger is next opened");
                } catch (Throwable failed) {
                    Settings.hookFailedPrivately(MessageLog.KEY, "Can't look an encrypted chat's new media up", failed);
                }
            }, LOOK_UP_AFTER_MS[i]);
        }
    }

    /** What an encrypted chat's notification prints right before its message's key in the crypto layer. */
    static final String MESSAGE_KEY = ", messagePk=";
    /** What it prints when no attachment came with it, as a voice clip's doesn't. */
    static final String BARE_PUSH = ", attachment=null";
    /** Messages whose attachments were already asked for, by that key, so a notification drawn again doesn't ask again. */
    private static final java.util.Set<String> ASKED = Collections.synchronizedSet(Collections.newSetFromMap(
        new LinkedHashMap<String, Boolean>() {
            @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > 4 * MAX_HELD;
            }
        }));
    /** Asks Messenger's media prefetcher for a message's attachments with an account. The patch fills it in; tests swap it. */
    static java.util.function.BiPredicate<Object, String> askForAttachments = Settings::encryptedPrefetchAsk;
    private static final Map<Class<?>, Field> SESSION_FIELDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final String SESSION_TYPE = "com.facebook.auth.usersession.FbUserSession";
    private static volatile boolean cantAskSaid;

    /**
     * #239: the crypto layer tells the app about a new photo or video in an encrypted chat, which has Messenger look its
     * file up (see {@link #prefetchQueued}), but never about a voice clip, whose notification comes to the translator as
     * words alone. So nothing looked the clip up until its chat was opened, and one unsent before then was gone. The
     * [notification] still names the message by its key in the crypto layer, the key the photo's lookup goes by. While
     * voice messages are kept, a notification with no attachment on it has Messenger's media prefetcher asked for that
     * message's attachments with the [translator]'s account. The lookup comes to {@link #lookedUp} like a photo's and goes
     * with the logged message by time. A text message has nothing to find.
     */
    static void notificationTranslated(Object translator, Object notification) {
        if (translator == null || notification == null || !kept(AUDIO)) return;
        String said = notification.toString();
        if (!said.contains(BARE_PUSH)) return;
        String key = digitsAfter(said, MESSAGE_KEY);
        if (key == null) return;
        Object session = sessionOf(translator);
        if (session == null || !ASKED.add(key)) return;
        if (askForAttachments.test(session, key)) {
            android.util.Log.i("HushMessenger", "message_log: an encrypted chat's message came with no attachment on its "
                + "notification, so its attachments were asked for");
        } else if (!cantAskSaid) {
            cantAskSaid = true;
            android.util.Log.i("HushMessenger", "message_log: this Messenger can't be asked for an encrypted chat's "
                + "attachments, so a voice message is kept once its chat shows it");
        }
    }

    /** The digits right after [label] in [text], or null when there are none. */
    static String digitsAfter(String text, String label) {
        int at = text.indexOf(label);
        if (at < 0) return null;
        int start = at + label.length();
        int end = start;
        while (end < text.length() && Character.isDigit(text.charAt(end))) end++;
        return end > start ? text.substring(start, end) : null;
    }

    /** The account [translator] holds: its one field, its superclasses' included, declared as Messenger's account. */
    private static Object sessionOf(Object translator) {
        Class<?> type = translator.getClass();
        Field field = SESSION_FIELDS.get(type);
        if (field == null) {
            field = NO_FIELD;
            for (Class<?> each = type; each != null && each != Object.class && field == NO_FIELD; each = each.getSuperclass()) {
                for (Field candidate : each.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(candidate.getModifiers()) || !SESSION_TYPE.equals(candidate.getType().getName())) continue;
                    candidate.setAccessible(true);
                    field = candidate;
                    break;
                }
            }
            SESSION_FIELDS.put(type, field);
        }
        if (field == NO_FIELD) return null;
        try {
            return field.get(translator);
        } catch (IllegalAccessException sealed) {
            return null;
        }
    }

    /**
     * #239 and #70: on most accounts an encrypted chat's notification comes through Messenger's open sync, which builds
     * its message from the words alone ("Sent a photo"), so nothing on it says where the media is. For the notification's
     * picture Messenger then looks the message's attachments up in its own store, and builds the in-app [address] from
     * the looked-up [row]. The row names its message by an id of Messenger's own store, never the message's, so the
     * address goes to the entry whose message's time is closest to the row's, within {@link #PAIR_WITHIN_MS}, now or once
     * it's logged. A row that does name its message's id goes with that one.
     */
    static void lookedUp(Object row, Object address) {
        if (row == null || !keptAny()) return;
        if (address == null) {
            android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media was looked up before Messenger "
                + "had an address for it");
            return;
        }
        String at = address.toString();
        if (!inApp(at)) {
            // Only its kind, since the address itself holds the keys to the file.
            android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media was looked up at a "
                + Uri.parse(at).getScheme() + " address the log doesn't read");
            return;
        }
        java.util.Set<String> words = wordsOf(row);
        if (words.isEmpty()) return;
        long[] times = timesOf(row);
        Found found = new Found(inAppAddresses(at), null, true);
        String thread = null;
        String id = null;
        long apart = NO_GAP;
        long nearest = NO_GAP;
        synchronized (LOOKED) {
            // Messenger looks a row up again each time it draws its notification, and the first time already paired it.
            if (PAIRED.contains(words)) return;
            for (String word : words) {
                thread = WAITING.remove(word);
                if (thread != null) {
                    id = word;
                    break;
                }
            }
            if (id == null) {
                // On a phone the row's ids are never the message's, so the closest time within reach is its message.
                for (Map.Entry<String, String> waiting : WAITING.entrySet()) {
                    long distance = gap(TIMES.get(waiting.getKey()), times);
                    if (distance < nearest) {
                        nearest = distance;
                        id = waiting.getKey();
                    }
                }
                if (nearest <= PAIR_WITHIN_MS) {
                    thread = WAITING.remove(id);
                    apart = nearest;
                } else {
                    id = null;
                }
            }
            if (id == null) {
                LOOKED.removeIf(held -> held.words.equals(words));
                if (LOOKED.size() >= MAX_HELD) LOOKED.removeFirst();
                LOOKED.addLast(new Looked(words, times, found));
            } else {
                TIMES.remove(id);
                PAIRED.add(words);
            }
        }
        if (id == null) {
            StringBuilder shapes = new StringBuilder();
            for (String word : words) {
                if (shapes.length() > 0) shapes.append(", ");
                shapes.append(wordShape(word));
            }
            // Only how far apart the times are, never a time itself.
            android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media was looked up before its message, "
                + "held (its row names " + shapes + "; " + (nearest == NO_GAP ? "no waiting message has a time to compare"
                : "the nearest waiting message is " + nearest + " ms off") + ")");
            return;
        }
        android.util.Log.i("HushMessenger", "message_log: an encrypted chat's looked-up media goes with its message"
            + (apart == NO_GAP ? "" : " (paired by its time, " + apart + " ms apart)"));
        keep(thread, id, found);
    }

    /**
     * Message [id] in [thread] was logged with no media found on it. A lookup that already named it, or whose time is
     * within reach of the message's, is kept with it now; otherwise the message waits for one.
     */
    static void waitFor(String thread, String id) {
        if (thread == null || id == null || id.isEmpty() || !keptAny()) return;
        Found found;
        long apart = NO_GAP;
        synchronized (LOOKED) {
            found = takeLookedUp(id);
            if (found == null) {
                Looked near = null;
                long nearest = NO_GAP;
                for (Looked held : LOOKED) {
                    long distance = gap(TIMES.get(id), held.times);
                    // Newest first among equals, the way takeLookedUp reads them.
                    if (distance <= nearest) {
                        nearest = distance;
                        near = held;
                    }
                }
                if (near != null && nearest <= PAIR_WITHIN_MS) {
                    LOOKED.remove(near);
                    PAIRED.add(near.words);
                    found = near.found;
                    apart = nearest;
                }
            }
            if (found == null) {
                Looked near = null;
                long nearest = NO_GAP;
                long second = NO_GAP;
                for (Looked held : VOICES) {
                    long distance = gap(TIMES.get(id), held.times);
                    if (distance <= nearest) {
                        second = nearest;
                        nearest = distance;
                        near = held;
                    } else if (distance < second) {
                        second = distance;
                    }
                }
                // The same rule voiceBubble pairs by: the one bubble in reach, or one sent at the very same moment.
                if (near != null && nearest <= PAIR_WITHIN_MS && (nearest == 0 || second > PAIR_WITHIN_MS)) {
                    VOICES.remove(near);
                    PAIRED.add(near.words);
                    found = near.found;
                    apart = nearest;
                }
            }
            if (found == null) {
                WAITING.remove(id);
                WAITING.put(id, thread);
            } else {
                TIMES.remove(id);
            }
        }
        if (found == null) return;
        android.util.Log.i("HushMessenger", "message_log: an encrypted chat's message takes the media looked up for it"
            + (apart == NO_GAP ? "" : " (paired by its time, " + apart + " ms apart)"));
        keep(thread, id, found);
    }

    /** Takes the newest held lookup or voice clip whose row or message names [id], or null when none does. */
    static Found takeLookedUp(String id) {
        synchronized (LOOKED) {
            for (java.util.ArrayDeque<Looked> held : java.util.Arrays.asList(LOOKED, VOICES)) {
                for (java.util.Iterator<Looked> newest = held.descendingIterator(); newest.hasNext(); ) {
                    Looked each = newest.next();
                    if (!each.words.contains(id)) continue;
                    newest.remove();
                    PAIRED.add(each.words);
                    return each.found;
                }
            }
            return null;
        }
    }

    /**
     * Voice clips whose message isn't logged yet, oldest first, at most {@link #MAX_HELD}. Kept apart from
     * {@link #LOOKED}, since opening a chat builds every voice bubble it shows and those would push out the lookups.
     * Guarded by LOOKED.
     */
    private static final java.util.ArrayDeque<Looked> VOICES = new java.util.ArrayDeque<>();
    /** Voice bubbles already looked for in the saved log, so a chat shown again doesn't read the log again. */
    private static final java.util.Set<java.util.Set<String>> SEARCHED = Collections.newSetFromMap(
        new LinkedHashMap<java.util.Set<String>, Boolean>() {
            @Override protected boolean removeEldestEntry(Map.Entry<java.util.Set<String>, Boolean> eldest) {
                return size() > 4 * MAX_HELD;
            }
        });
    /** Voice bubbles waiting for the one read of the saved log that looks for all of them. Guarded by LOOKED. */
    private static final List<Looked> TO_SEARCH = new ArrayList<>();
    /** The kinds of address a voice bubble held that the log doesn't read, each said once. */
    private static final java.util.Set<String> UNREAD_SCHEMES = Collections.synchronizedSet(new java.util.HashSet<>());
    private static final Map<Class<?>, Field> CLIP_FIELDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Class<?>, java.lang.reflect.Method> ID_GETTERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Field NO_FIELD;
    private static final java.lang.reflect.Method NO_GETTER;
    static {
        try {
            NO_FIELD = Looked.class.getDeclaredField("found");
            NO_GETTER = Object.class.getMethod("hashCode");
        } catch (ReflectiveOperationException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /**
     * #239: an encrypted chat's voice message comes through the notification as words alone ("Sent a voice message"),
     * and nothing Messenger does with it after that hands over its clip. The chat's voice [bubble] does: each time the
     * chat shows the message, Messenger builds the bubble's model from the message's id, the time it was sent and the
     * clip's in-app address. The clip goes with the logged message that has that id, or failing that the one waiting
     * message sent within {@link #PAIR_WITHIN_MS} of it, now or once it's logged. A bubble whose message was logged
     * before Messenger last started is looked for in the saved log, by its id alone.
     */
    static void voiceBubble(Object bubble) {
        if (bubble == null || !kept(AUDIO)) return;
        Object clip = clipOf(bubble);
        if (clip == null) return;
        String at = clip.toString();
        Found found;
        if (at.startsWith("https://")) {
            found = new Found(new String[] {at}, AUDIO, true);
        } else if (inApp(at)) {
            // Read from inside the app, where the file itself says it's a clip.
            found = new Found(inAppAddresses(at), null, true);
        } else {
            // Only its kind, since the address itself can hold the keys to the file, and once, since every bubble shown
            // with one would say it again.
            String scheme = String.valueOf(Uri.parse(at).getScheme());
            if (UNREAD_SCHEMES.add(scheme)) {
                android.util.Log.i("HushMessenger", "message_log: a voice bubble's clip is at a " + scheme
                    + " address the log doesn't read");
            }
            return;
        }
        java.util.Set<String> words = bubbleWords(bubble);
        if (words.isEmpty()) return;
        long[] times = timesOf(bubble);
        String thread = null;
        String id = null;
        long apart = NO_GAP;
        long nearest = NO_GAP;
        boolean first;
        boolean search;
        synchronized (LOOKED) {
            // Messenger builds a bubble again each time its chat is shown, and the first time already paired it.
            if (PAIRED.contains(words)) return;
            for (String word : words) {
                thread = WAITING.remove(word);
                if (thread != null) {
                    id = word;
                    break;
                }
            }
            if (id == null) {
                long second = NO_GAP;
                for (Map.Entry<String, String> waiting : WAITING.entrySet()) {
                    long distance = gap(TIMES.get(waiting.getKey()), times);
                    if (distance < nearest) {
                        second = nearest;
                        nearest = distance;
                        id = waiting.getKey();
                    } else if (distance < second) {
                        second = distance;
                    }
                }
                // A bubble pairs by time only with the one waiting message in reach, or one sent at the very same moment:
                // a voice message and a text sent a second apart are both within reach of either's bubble.
                if (nearest <= PAIR_WITHIN_MS && (nearest == 0 || second > PAIR_WITHIN_MS)) {
                    thread = WAITING.remove(id);
                    apart = nearest;
                } else {
                    id = null;
                }
            }
            if (id == null) {
                VOICES.removeIf(held -> held.words.equals(words));
                if (VOICES.size() >= MAX_HELD) VOICES.removeFirst();
                Looked held = new Looked(words, times, found);
                VOICES.addLast(held);
                first = SEARCHED.add(words);
                if (first) TO_SEARCH.add(held);
                search = first && TO_SEARCH.size() == 1;
            } else {
                first = false;
                search = false;
                TIMES.remove(id);
                PAIRED.add(words);
            }
        }
        if (id == null) {
            if (first) {
                StringBuilder shapes = new StringBuilder();
                for (String word : words) {
                    if (shapes.length() > 0) shapes.append(", ");
                    shapes.append(wordShape(word));
                }
                // Only the shapes of its texts and how far apart the times are, never a value.
                android.util.Log.i("HushMessenger", "message_log: a voice bubble has no logged message waiting for it, "
                    + "held (it names " + shapes + "; " + (nearest == NO_GAP ? "no waiting message has a time to compare"
                    : "the nearest waiting message is " + nearest + " ms off") + ")");
            }
            if (search) searchLogSoon();
            return;
        }
        android.util.Log.i("HushMessenger", "message_log: a voice bubble's clip goes with its logged message"
            + (apart == NO_GAP ? " (by its id)" : " (paired by its time, " + apart + " ms apart)"));
        keep(thread, id, found);
    }

    /**
     * One read of the saved log, off the thread that builds the chat, for every voice bubble held since the last one. A
     * bubble whose id names a saved message with nothing kept for it yet is kept with it; the rest stay held.
     */
    private static void searchLogSoon() {
        try {
            fetchOn.execute(MessageLogAttachment::searchLog);
        } catch (RuntimeException rejected) {
            synchronized (LOOKED) {
                for (Looked held : TO_SEARCH) SEARCHED.remove(held.words);
                TO_SEARCH.clear();
            }
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't look a voice message up in the log", rejected);
        }
    }

    private static void searchLog() {
        List<Looked> wanted;
        synchronized (LOOKED) {
            wanted = new ArrayList<>(TO_SEARCH);
            TO_SEARCH.clear();
        }
        if (wanted.isEmpty()) return;
        List<MessageLog.Entry> saved = MessageLog.entries();
        int found = 0;
        for (Looked held : wanted) {
            MessageLog.Entry match = null;
            // Newest first, the way the log lists them.
            for (MessageLog.Entry entry : saved) {
                if (entry.id != null && !entry.id.isEmpty() && held.words.contains(entry.id)) {
                    match = entry;
                    break;
                }
            }
            if (match == null || (match.media != null && !match.media.isEmpty())) continue;
            synchronized (LOOKED) {
                // Opening a chat builds its bubbles more than once, and each build is held in place of the one before,
                // so the bubble held now is the one with these words, not always the one this read was set up for.
                if (PAIRED.contains(held.words) || !VOICES.removeIf(each -> each.words.equals(held.words))) continue;
                PAIRED.add(held.words);
            }
            found++;
            keepNow(match.thread, match.id, held.found);
        }
        android.util.Log.i("HushMessenger", "message_log: " + wanted.size() + " voice bubble"
            + (wanted.size() == 1 ? "" : "s") + " looked for in the saved log, " + found + " kept with " + (found == 1 ? "its" : "their")
            + " message" + (found == 1 ? "" : "s"));
    }

    /** The clip's address on [bubble]: the one Uri field of the nearest class in its chain that has exactly one. */
    private static Object clipOf(Object bubble) {
        Class<?> type = bubble.getClass();
        Field field = CLIP_FIELDS.get(type);
        if (field == null) {
            field = NO_FIELD;
            for (Class<?> each = type; each != null && each != Object.class && field == NO_FIELD; each = each.getSuperclass()) {
                Field only = null;
                int count = 0;
                for (Field candidate : each.getDeclaredFields()) {
                    if (!URI.equals(candidate.getType().getName()) || java.lang.reflect.Modifier.isStatic(candidate.getModifiers())) continue;
                    only = candidate;
                    count++;
                }
                if (count > 1) break;
                if (count == 1) {
                    try {
                        only.setAccessible(true);
                        field = only;
                    } catch (RuntimeException sealed) {
                        break;
                    }
                }
            }
            CLIP_FIELDS.put(type, field);
        }
        if (field == NO_FIELD) return null;
        try {
            return field.get(bubble);
        } catch (IllegalAccessException sealed) {
            return null;
        }
    }

    /** What names [bubble]'s message: its getId() and every other text on it, its superclasses' included. */
    private static java.util.Set<String> bubbleWords(Object bubble) {
        java.util.Set<String> words = new java.util.LinkedHashSet<>();
        Class<?> type = bubble.getClass();
        java.lang.reflect.Method getter = ID_GETTERS.get(type);
        if (getter == null) {
            getter = NO_GETTER;
            try {
                java.lang.reflect.Method named = type.getMethod("getId");
                if (named.getReturnType() == String.class) {
                    named.setAccessible(true);
                    getter = named;
                }
            } catch (NoSuchMethodException | RuntimeException none) {
                // Its other texts still name it.
            }
            ID_GETTERS.put(type, getter);
        }
        if (getter != NO_GETTER) {
            try {
                Object id = getter.invoke(bubble);
                if (id instanceof String && !((String) id).isEmpty()) words.add((String) id);
            } catch (ReflectiveOperationException | RuntimeException unread) {
                // Its other texts still name it.
            }
        }
        try {
            for (Class<?> each = type; each != null && each != Object.class; each = each.getSuperclass()) {
                for (Field field : textFields(each)) {
                    Object value = field.get(bubble);
                    if (value instanceof String && !((String) value).isEmpty()) words.add((String) value);
                }
            }
        } catch (IllegalAccessException sealed) {
            // What getId() said is still its id.
        }
        return words;
    }

    /** Every text [row] holds. Only its fields' values are read, in the order its class declares them. */
    private static java.util.Set<String> wordsOf(Object row) {
        java.util.Set<String> words = new java.util.LinkedHashSet<>();
        try {
            for (Field field : textFields(row.getClass())) {
                Object value = field.get(row);
                if (value instanceof String && !((String) value).isEmpty()) words.add((String) value);
            }
        } catch (IllegalAccessException sealed) {
            words.clear();
        }
        return words;
    }

    /** Forgets every held address, lookup and waiting message, and the clip in hand, for tests. */
    static void forgetHeld() {
        HELD.clear();
        CLIP.remove();
        UNREAD_SCHEMES.clear();
        TRYING_AGAIN.clear();
        IN_APP_MISS.remove();
        IN_APP_PREVIEW.remove();
        FULL.clear();
        ASKED.clear();
        cantAskSaid = false;
        synchronized (LOOKED) {
            LOOKED.clear();
            VOICES.clear();
            TO_SEARCH.clear();
            SEARCHED.clear();
            WAITING.clear();
            TIMES.clear();
            PAIRED.clear();
        }
    }

    /** Every address [video] carries that's the message's own, or null when it carries none. */
    private static String[] addressesOn(Object video) throws Exception {
        List<String> found = new ArrayList<>();
        for (Field field : video.getClass().getDeclaredFields()) {
            if (!URI.equals(field.getType().getName())) continue;
            field.setAccessible(true);
            String address = signed(field.get(video));
            if (address != null && !found.contains(address)) found.add(address);
        }
        return found.isEmpty() ? null : found.toArray(new String[0]);
    }

    /** The address [held] points at, when it's the signed one the message came with. A file on the phone is left alone. */
    static String signed(Object held) {
        if (held == null) return null;
        String url = held.toString();
        if (!url.startsWith("https://")) return null;
        try {
            return allowedDownloadUrl(new URL(url)) ? url : null;
        } catch (java.net.MalformedURLException invalid) {
            return null;
        }
    }

    /**
     * The biggest picture [image] offers. Messenger hands over maps of the same photo at several sizes, each address with
     * its width and height against it, so the log keeps the one closest to what was sent rather than a preview of it.
     */
    private static String largest(Object image) throws Exception {
        String best = null;
        long widest = -1;
        for (Field field : image.getClass().getDeclaredFields()) {
            if (!IMAGE_MAP.equals(field.getType().getName())) continue;
            field.setAccessible(true);
            Object map = field.get(image);
            if (map == null) continue;
            Object sizes = only(map, Map.class);
            if (!(sizes instanceof Map)) continue;
            for (Object value : ((Map<?, ?>) sizes).values()) {
                if (value == null || !IMAGE_URL.equals(value.getClass().getName())) continue;
                Object held = only(value, String.class.getName());
                String address = held != null && inApp(held.toString()) ? held.toString() : signed(held);
                if (address == null) continue;
                long area = area(value);
                if (area <= widest) continue;
                widest = area;
                best = address;
            }
        }
        return best;
    }

    /** The pixels of the picture at an address, from the two numbers beside it, or 0 when it doesn't say. */
    private static long area(Object imageUrl) throws Exception {
        long area = 1;
        int numbers = 0;
        for (Field field : imageUrl.getClass().getDeclaredFields()) {
            if (field.getType() != int.class) continue;
            field.setAccessible(true);
            area *= Math.max(0, field.getInt(imageUrl));
            numbers++;
        }
        return numbers == 0 ? 0 : area;
    }

    /** The value of [holder]'s one field declared as [type], or null when it has none, several, or that one is null. */
    private static Object only(Object holder, String type) throws Exception {
        Object found = null;
        for (Field field : holder.getClass().getDeclaredFields()) {
            if (!type.equals(field.getType().getName())) continue;
            if (found != null) return null;
            field.setAccessible(true);
            found = field.get(holder);
            if (found == null) return null;
        }
        return found;
    }

    /** The same by what the field can hold rather than what it's declared as, for a map behind a narrower type. */
    private static Object only(Object holder, Class<?> type) throws Exception {
        Object found = null;
        for (Field field : holder.getClass().getDeclaredFields()) {
            if (!type.isAssignableFrom(field.getType())) continue;
            if (found != null) return null;
            field.setAccessible(true);
            found = field.get(holder);
            if (found == null) return null;
        }
        return found;
    }

    /**
     * Fetches the file at [found] for message [id] in [thread] and seals it, then points the message's entry at it. The
     * fetch waits its turn behind any other, and a failure leaves the message logged without its media.
     */
    static void keep(String thread, String id, Found found) {
        if (thread == null || id == null || id.isEmpty() || found == null) return;
        try {
            fetchOn.execute(() -> keepNow(thread, id, found));
        } catch (RuntimeException rejected) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't set up a message's download", rejected);
        }
    }

    /** {@link #keep} on the calling thread. Returns the name it sealed the file under, or "". */
    static String keepNow(String thread, String id, Found found) {
        return keepOnTry(thread, id, found, 0);
    }

    /** {@link #keepNow} on its [attempt]th try, counting from 0. A try that sets up another doesn't end the wait. */
    private static String keepOnTry(String thread, String id, Found found, int attempt) {
        boolean again = false;
        try {
            String[] next = new String[1];
            String name = keepTried(thread, id, found, attempt, next);
            again = next[0] != null;
            return name;
        } finally {
            if (attempt > 0 && !again) TRYING_AGAIN.remove(tryKey(thread, id));
        }
    }

    /** What a message waiting for another try is known by. */
    private static String tryKey(String thread, String id) {
        return thread + (char) 0 + id;
    }

    /**
     * The body of {@link #keepOnTry}. In-app media that can't be read yet is set up for another try, which [again]
     * reports by holding a non-null value.
     */
    private static String keepTried(String thread, String id, Found found, int attempt, String[] again) {
        Context context = Settings.appContext;
        if (context == null || found == null || (found.kind != null && !kept(found.kind))) return "";
        try {
            // Messenger builds one message's notification twice, from the push and again from the sync, and the second
            // reaches here with the same name. One fetch is enough, so a file this already kept at full size is the
            // file. The notification's own preview under that name isn't, and is replaced (#307). Media read from inside
            // the app can only be named once it's read, so that check waits until then.
            if (found.kind != null) {
                String name = name(thread, id, found.kind);
                if (keptFull(context, name)) return name;
            }
            // A looked-up message logged twice is handed its address twice, and a file kept the first time is its file.
            if (found.lookedUp && found.standIn == null) {
                for (String kind : new String[] {PHOTO, VIDEO, AUDIO}) {
                    if (!kept(kind)) continue;
                    String name = name(thread, id, kind);
                    if (!keptFull(context, name)) continue;
                    MessageLog.attachLookedUp(thread, id, name, kind);
                    return name;
                }
            }
            IN_APP_MISS.remove();
            IN_APP_PREVIEW.remove();
            byte[] media = fetch(found);
            if (media == null || media.length == 0) {
                if (found.kind == null) again[0] = tryAgain(thread, id, found, attempt);
                return "";
            }
            boolean preview = found.kind == null && Boolean.TRUE.equals(IN_APP_PREVIEW.get());
            if (attempt > 0) {
                android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media was there on try " + (attempt + 1)
                    + (found.standIn == null ? "" : ", at full size in place of its preview"));
            }
            String kind = found.kind != null ? found.kind : kindOf(media);
            if (kind == null) {
                // Only its opening bytes, which name the file's format and nothing in it.
                android.util.Log.i("HushMessenger", "message_log: media read from inside the app isn't a photo, video or "
                    + "voice clip (it opens with " + opening(media) + ")");
                return "";
            }
            if (!kept(kind) || media.length > max(kind)) {
                // A video's preview with photos off: the video itself may still come, and that's kept on its own switch.
                if (preview) again[0] = tryAgain(thread, id, found.itselfOnly(null), attempt);
                return "";
            }
            String name = name(thread, id, kind);
            if (found.kind == null && keptFull(context, name)) {
                if (found.lookedUp) MessageLog.attachLookedUp(thread, id, name, kind);
                return name;
            }
            File kept = MessageLogMedia.file(context, name);
            // A preview read again is no better than the picture already there, so only the file itself is sealed over one.
            if (!preview || kept == null || !kept.isFile()) {
                File dir = new File(context.getFilesDir(), MessageLogMedia.DIR);
                if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("can't make " + MessageLogMedia.DIR);
                MessageLog.sealInto(dir, name, media);
                if (!preview) FULL.add(name);
            }
            // The picture kept so far gives way to a video or a file read at full size; any other media an entry already
            // has stays, and the file just sealed is dropped by the next tidy.
            String standIn = found.standIn != null ? found.standIn : VIDEO.equals(kind) ? name(thread, id, PHOTO) : null;
            MessageLog.attachInstead(thread, id, standIn, name, kind, found.lookedUp);
            if (preview) {
                android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media is kept as its preview for now, "
                    + "the file itself isn't on the phone yet");
                again[0] = tryAgain(thread, id, found.itselfOnly(name), attempt);
            }
            return name;
        } catch (Throwable failure) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Can't keep a message's media in the log", failure);
            return "";
        }
    }

    /**
     * Sets up another try at in-app media nothing could be read from on try [attempt], unless its message already has
     * one coming, too many are waiting, or the tries are used up. Returns a non-null value when one is set up.
     */
    private static String tryAgain(String thread, String id, Found found, int attempt) {
        String why = IN_APP_MISS.get();
        String reason = why == null ? "nothing came back" : why;
        String key = tryKey(thread, id);
        if (attempt >= TRY_AGAIN_MS.length) {
            android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media still couldn't be read after "
                + (attempt + 1) + " tries (" + reason + "), so its entry keeps "
                + (found.standIn == null ? "the words alone" : "its preview"));
            return null;
        }
        if (attempt == 0) {
            synchronized (TRYING_AGAIN) {
                // The push and the sync copy of one message both get here, and one wait is enough for the two.
                if (TRYING_AGAIN.contains(key) || TRYING_AGAIN.size() >= MAX_WAITING) return null;
                TRYING_AGAIN.add(key);
            }
            if (found.standIn == null) {
                android.util.Log.i("HushMessenger", "message_log: an encrypted chat's media can't be read yet (" + reason
                    + "), asking again shortly");
            }
        }
        int next = attempt + 1;
        tryAgainAfter.accept(() -> keepOnTry(thread, id, found, next), TRY_AGAIN_MS[attempt]);
        return key;
    }

    /** The first bytes of [media] as hex, at most twelve. */
    private static String opening(byte[] media) {
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < Math.min(12, media.length); i++) hex.append(String.format(java.util.Locale.ROOT, "%02x", media[i] & 0xFF));
        return hex.toString();
    }

    /**
     * The name a [kind] of media for this message is kept under. A photo takes the name the notification's own preview
     * would have taken, so whichever arrives first is the one picture that message has.
     */
    static String name(String thread, String id, String kind) {
        String of = thread + '\u0000' + id;
        return MessageLog.digest(kind.isEmpty() ? of : of + '\u0000' + kind);
    }

    /** Whether the file under [name] is one this kept at the size it was sent and is still there. */
    private static boolean keptFull(Context context, String name) {
        if (!FULL.contains(name)) return false;
        File kept = MessageLogMedia.file(context, name);
        return kept != null && kept.isFile();
    }

    /** The largest a [kind] of media can be and still be kept. */
    static int max(String kind) {
        return AUDIO.equals(kind) ? MAX_AUDIO_BYTES : VIDEO.equals(kind) ? MAX_VIDEO_BYTES : MAX_PHOTO_BYTES;
    }

    /**
     * The media for [found]. Where the server wouldn't say how big either of a video's addresses is, both are fetched and
     * the bigger one wins, since that's the only thing left that tells a video from its own thumbnail. Media from inside
     * the app is read from the first of its addresses that answers, since they're in order, best first, and one past the
     * first is the preview.
     */
    static byte[] fetch(Found found) {
        if (found.kind == null) {
            for (int i = 0; i < found.addresses.length; i++) {
                byte[] media = openInApp.apply(found.addresses[i]);
                if (media == null || media.length == 0) continue;
                if (i > 0) IN_APP_PREVIEW.set(true);
                return media;
            }
            return null;
        }
        String address = pick(found);
        if (address != null) return download.apply(address);
        byte[] best = null;
        for (String each : found.addresses) {
            byte[] media = download.apply(each);
            if (media == null || (best != null && media.length <= best.length)) continue;
            best = media;
        }
        return best;
    }

    /**
     * Which of [found]'s addresses to fetch. One is the answer where there's one. Where there are two, a video's own and
     * its thumbnail's, the server is asked how big each is: a thumbnail is a fraction of its video, so the bigger one is
     * the video. Null means nothing answered. Runs on the fetcher's thread, since it asks over the network.
     */
    static String pick(Found found) {
        if (found.addresses.length == 1) return found.address();
        String best = null;
        long biggest = -1;
        for (String address : found.addresses) {
            long length = measure.applyAsLong(address);
            if (length <= biggest) continue;
            biggest = length;
            best = address;
        }
        return best;
    }

    /** Opens an HTTP connection for a download URL. Tests replace it to exercise redirect and length handling offline. */
    interface ConnectionOpener { HttpURLConnection open(URL url) throws IOException; }
    static ConnectionOpener opener = url -> (HttpURLConnection) url.openConnection();

    /** Maximum redirects followed per media fetch, keeping every hop on https without userinfo. */
    private static final int MAX_REDIRECTS = 5;

    private static String normalizeHost(String host) {
        if (host == null) return "";
        String lower = host.toLowerCase(java.util.Locale.ROOT);
        while (lower.endsWith(".")) lower = lower.substring(0, lower.length() - 1);
        return lower;
    }

    private static boolean isMetaCdnHost(String host) {
        return host.equals("fbcdn.net") || host.endsWith(".fbcdn.net")
            || host.equals("fbsbx.com") || host.endsWith(".fbsbx.com")
            || host.equals("facebook.com") || host.endsWith(".facebook.com")
            || host.equals("messenger.com") || host.endsWith(".messenger.com");
    }

    static boolean allowedRedirectHost(String initialHost, String targetHost) {
        String from = normalizeHost(initialHost);
        String to = normalizeHost(targetHost);
        if (from.isEmpty() || to.isEmpty()) return false;
        return from.equals(to) || (isMetaCdnHost(from) && isMetaCdnHost(to));
    }

    /** Whether [url] is an https address with a public DNS hostname (no raw IPs, local domains, or credentials). */
    static boolean allowedDownloadUrl(URL url) {
        if (url == null || !"https".equalsIgnoreCase(url.getProtocol())) return false;
        if (url.getUserInfo() != null) return false;
        String host = normalizeHost(url.getHost());
        if (host.isEmpty()) return false;
        if ("localhost".equals(host) || host.endsWith(".localhost")
                || host.endsWith(".local") || host.endsWith(".internal")) return false;
        String literal = host.startsWith("[") && host.endsWith("]") ? host.substring(1, host.length() - 1) : host;
        // Reject IPv6 literals and decimal/octal/hex/mixed IPv4 literals outright (Messenger CDNs always use DNS names).
        if (literal.indexOf(':') >= 0
                || literal.matches("(?:0[xX][0-9a-fA-F]+|[0-9]+)(?:\\.(?:0[xX][0-9a-fA-F]+|[0-9]+)){0,3}")) {
            return false;
        }
        return true;
    }

    /** Opens [address] following at most [MAX_REDIRECTS] checked https redirects, or returns null on refusal. */
    static HttpURLConnection openChecked(String address, String method) throws IOException {
        URL current = new URL(address);
        if (!allowedDownloadUrl(current)) return null;
        String initialHost = current.getHost();
        for (int hops = 0; hops <= MAX_REDIRECTS; hops++) {
            HttpURLConnection connection = opener.open(current);
            try {
                connection.setRequestMethod(method);
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(TIMEOUT_MS);
                connection.setReadTimeout(TIMEOUT_MS);
                int code = connection.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER || code == 307 || code == 308) {
                    String location = connection.getHeaderField("Location");
                    connection.disconnect();
                    if (location == null || location.isEmpty() || hops == MAX_REDIRECTS) return null;
                    URL next = new URL(current, location);
                    if (!allowedDownloadUrl(next) || !allowedRedirectHost(initialHost, next.getHost())) return null;
                    current = next;
                    continue;
                }
                return connection;
            } catch (IOException | RuntimeException error) {
                connection.disconnect();
                throw error;
            }
        }
        return null;
    }

    /** How many bytes the server says are at [address], or -1 when it won't say. */
    static long length(String address) {
        HttpURLConnection connection = null;
        try {
            connection = openChecked(address, "HEAD");
            if (connection == null || connection.getResponseCode() != HttpURLConnection.HTTP_OK) return -1;
            return connection.getContentLengthLong();
        } catch (IOException unreachable) {
            return -1;
        } catch (RuntimeException unexpected) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Couldn't check a message attachment's size", unexpected);
            return -1;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** The bytes at [address], or null when the answer isn't one file the biggest kind's size. The kind's own cap follows. */
    static byte[] get(String address) {
        HttpURLConnection connection = null;
        try {
            connection = openChecked(address, "GET");
            if (connection == null || connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            if (connection.getContentLengthLong() > MAX_VIDEO_BYTES) return null;
            try (InputStream in = connection.getInputStream()) {
                return readCapped(in);
            }
        } catch (IOException unreachable) {
            return null;
        } catch (RuntimeException unexpected) {
            Settings.hookFailedPrivately(MessageLog.KEY, "Couldn't fetch a message attachment", unexpected);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /**
     * The bytes Messenger serves from inside the app at [address], or null when it can't find the file or the file is past
     * the biggest kind's size. Its server answers only a typed open, the way Messenger's own screens ask, so that's how
     * it's asked. It may wait a few seconds on Messenger's store, which is fine on the fetcher's thread.
     */
    private static byte[] readInApp(String address) {
        Context context = Settings.appContext;
        if (context == null) return null;
        try (AssetFileDescriptor file = context.getContentResolver()
                .openTypedAssetFileDescriptor(Uri.parse(address), "*/*", null)) {
            if (file == null || file.getLength() > MAX_VIDEO_BYTES) {
                IN_APP_MISS.set(file == null ? "no file" : "too big");
                return null;
            }
            try (InputStream in = file.createInputStream()) {
                byte[] media = readCapped(in);
                if (media == null || media.length == 0) IN_APP_MISS.set(media == null ? "too big" : "empty");
                return media;
            }
        } catch (Exception unreadable) {
            // Only the kind of failure: its text names where Messenger keeps the file.
            IN_APP_MISS.set(unreadable.getClass().getSimpleName());
            return null;
        }
    }

    /** All of [in], or null once it runs past the biggest kind's size. */
    private static byte[] readCapped(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
            if (out.size() > MAX_VIDEO_BYTES) return null;
        }
        return out.toByteArray();
    }

    /**
     * What [media] is, read off its opening bytes, for a file nothing else describes: PHOTO for a picture, VIDEO or AUDIO
     * for an MP4 or WebM by the tracks it holds, AUDIO for an Ogg clip, or null for anything else, which isn't kept.
     */
    static String kindOf(byte[] media) {
        if (startsAt(media, 0, 0xFF, 0xD8, 0xFF) || startsAt(media, 0, 0x89, 'P', 'N', 'G')
            || startsAt(media, 0, 'G', 'I', 'F', '8') || (startsAt(media, 0, 'R', 'I', 'F', 'F') && startsAt(media, 8, 'W', 'E', 'B', 'P'))) {
            return PHOTO;
        }
        if (startsAt(media, 4, 'f', 't', 'y', 'p')) {
            if (startsAt(media, 8, 'h', 'e', 'i', 'c') || startsAt(media, 8, 'h', 'e', 'i', 'x')
                || startsAt(media, 8, 'm', 'i', 'f', '1') || startsAt(media, 8, 'a', 'v', 'i', 'f')) return PHOTO;
            return trackKind(media);
        }
        if (startsAt(media, 0, 0x1A, 0x45, 0xDF, 0xA3)) return VIDEO;
        if (startsAt(media, 0, 'O', 'g', 'g', 'S')) return AUDIO;
        return null;
    }

    /**
     * VIDEO when an MP4 holds a picture track, AUDIO when its tracks are all sound, the way a voice clip's are. Each
     * track names its kind eight bytes past its handler's tag, wherever in the file the tracks are listed.
     */
    private static String trackKind(byte[] media) {
        boolean sound = false;
        for (int at = 0; at + 16 <= media.length; at++) {
            if (media[at] != 'h' || !startsAt(media, at, 'h', 'd', 'l', 'r')) continue;
            if (startsAt(media, at + 12, 'v', 'i', 'd', 'e')) return VIDEO;
            if (startsAt(media, at + 12, 's', 'o', 'u', 'n')) sound = true;
        }
        return sound ? AUDIO : VIDEO;
    }

    /** Whether [media] holds [expected] at [at]. */
    private static boolean startsAt(byte[] media, int at, int... expected) {
        if (media == null || at < 0 || media.length < at + expected.length) return false;
        for (int i = 0; i < expected.length; i++) {
            if ((media[at + i] & 0xFF) != expected[i]) return false;
        }
        return true;
    }
}
