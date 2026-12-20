package app.template.extension.zalo.chat;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Send long text as file": a long text typed in the composer of a 1-1 chat is sent as a
 * {@code message_<yyyyMMdd_HHmmss>.txt} file (UTF-8 with BOM) instead of being split into many
 * messages.
 *
 * <p>Two hooks (see SendLongTextAsFilePatch):
 * <ul>
 * <li>{@link #composerLimit()} replaces the composer cap {@code ba00.a()} (10000 characters);</li>
 * <li>{@link #handleSend} runs inside {@code rd4.u7()} (the send button), right before the call to
 * {@code nr4.r(...)} that builds and stores the text message. Returning true skips that call; the caller
 * keeps going and clears the composer as after a normal send.</li>
 * </ul>
 *
 * <p>Everything before the file message is handed to Zalo fails safe: any exception is logged and
 * {@link #handleSend} returns false, so Zalo sends (and splits) the text as usual.
 *
 * <p>Zalo 26.12.01 members used reflectively, all checked at patch time by SendLongTextAsFilePatch:
 * mkn (DI) -> cm6.C(bm6(uid, jca, 2), null) builds the file message h04 synchronously; nr4.t(dy3, h04,
 * ymn) shows and queues it (wln.d(uln(h04, uid, "chat_send"))); ljg.j() = number of @mentions; vpl.f(key, default) = remote config int;
 * aak.q(uid) = conversation that rejects sending (Zalo shows a toast); nr4.h() = chat kind.
 */
public final class LongTextFile {
    private LongTextFile() { }

    private static final String TAG = "LongTextFile";
    private static final Patch PATCH = Patch.SEND_LONG_TEXT_AS_FILE;

    /** Composer cap while the option is on (Zalo's own: 10000 characters). */
    public static final int COMPOSER_LIMIT = 100000;
    /** Zalo's per-message split limit and its fallback ({@code wln.d}): below 100 means 3000. */
    private static final int DEFAULT_MAX_BYTES = 3000;
    private static final int MIN_CONFIGURED_MAX_BYTES = 100;
    private static final String CONFIG_MAX_BYTES = "features@messages@max_byte";

    private static final String SEND_DIR = "nezumi_long_text";
    /** Files older than this are removed on the next use; a failed send can still be resent before then. */
    private static final long STALE_FILE_MS = 7L * 24 * 60 * 60 * 1000;
    private static final byte[] UTF8_BOM = { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF };
    /** Zalo's "file source" tracking value of the chat file attach. */
    private static final int FILE_SOURCE_CHAT_ATTACH = 2;

    // Obfuscated Zalo 26.12.01 names, kept in one place (checked by SendLongTextAsFilePatch at patch time).
    private static final String KCLASS_OF = "ugl";          // static kz4 a(Class)
    private static final String KCLASS = "kz4";
    private static final String DI_GET = "a";               // MainApplication.a(kz4) -> Object
    private static final String SEND_FILE_USE_CASE = "mkn";
    private static final String USE_CASE_FACTORY = "s";     // mkn.s : cm6
    private static final String FILE_INFO = "jca";          // (path, name, ext, size, copyTime, dateAdded, checksum)
    private static final String FACTORY_PARAMS = "bm6";     // (uid, jca, int)
    private static final String FACTORY_BUILD = "C";        // cm6.C(Object, Continuation) -> h04
    private static final String MESSAGE = "h04";
    private static final String CHAT_SEND_MESSAGE = "t";    // nr4.t(dy3, h04, ymn)
    private static final String CHAT_KIND = "h";            // nr4.h() : n84 (enum)
    private static final String CHAT_KIND_PAGE = "SINGLE_PAGE";
    private static final String CONVERSATION = "dy3";
    private static final String CHAT_SCREEN_PRESENTER = "rd4";
    private static final String PRESENTER_CONVERSATION = "U1"; // rd4.U1 : dy3
    private static final String MENTIONS = "ljg";
    private static final String MENTIONS_COUNT = "j";       // ljg.j() : int
    private static final String MESSAGE_EXTRAS = "lng";
    private static final String TRACKING = "ymn";
    private static final String TRACKING_DEFAULT = "c";     // static ymn ymn.c
    private static final String CONFIG = "vpl";
    private static final String CONFIG_INT = "f";           // vpl.f(String, int) : int
    private static final String CONVERSATION_GUARD = "aak";
    private static final String CONVERSATION_BLOCKED = "q"; // static aak.q(String) : boolean

    /** Zalo's own cap while the option is off ({@code ba00.a()} falls back to 10000). */
    public static int composerLimit() {
        try {
            return isEnabled() ? COMPOSER_LIMIT : 0;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "composer limit lookup failed, using Zalo's", failure);
            return 0;
        }
    }

    private static boolean isEnabled() {
        Context context = ZaloEnv.appContext(PATCH);
        return NezumiPrefs.bool(context, NezumiPrefs.SEND_LONG_TEXT_AS_FILE, true);
    }

    /**
     * Called in {@code rd4.u7()} just before {@code nr4.r(text, convId, mentions, null, extras, true, ...)}.
     * Returns true when the text was sent as a file (the original text send must be skipped).
     *
     * @param presenter  nr4, the chat presenter
     * @param text       the text the composer is sending
     * @param convId     conversation id ("group_..." for groups, the user id for 1-1 chats)
     * @param mentions   ljg, the @mentions of the text
     * @param chatPresenter rd4, the chat screen's presenter (its field U1 is the current conversation, dy3)
     * @param extras     lng, extra send options (disappearing message, ...); null for a plain send
     * @param tracking   ymn, send tracking info
     */
    public static boolean handleSend(Object presenter, String text, String convId, Object mentions,
            Object chatPresenter, Object extras, boolean unusedA, boolean unusedB, Object unusedC, Object tracking) {
        Object conversation;
        try {
            conversation = currentConversation(chatPresenter);
            if (!shouldSendAsFile(presenter, text, convId, mentions, conversation, extras)) return false;
        } catch (Throwable failure) {
            NezumiLog.e(PATCH, TAG, "checking the message failed, sending as text", failure);
            return false;
        }

        File file = null;
        try {
            Context context = ZaloEnv.appContext(PATCH);
            file = writeFile(context, text);
            Object message = buildFileMessage(context, file, convId);
            // Everything that can fail is done; from here the text is replaced by the file.
            sendFile(presenter, conversation, message, tracking);
            NezumiLog.i(PATCH, TAG, "sent " + text.length() + " characters as " + file.getName());
            return true;
        } catch (Throwable failure) {
            NezumiLog.e(PATCH, TAG, "sending as a file failed, sending as text", failure);
            if (file != null && !file.delete()) {
                NezumiLog.w(PATCH, TAG, "could not delete " + file);
            }
            return false;
        }
    }

    /** {@code rd4.U1}: the conversation shown by the chat screen; null when it is not set. */
    private static Object currentConversation(Object chatPresenter) throws Exception {
        if (chatPresenter == null) return null;
        Field field = Class.forName(CHAT_SCREEN_PRESENTER).getDeclaredField(PRESENTER_CONVERSATION);
        field.setAccessible(true);
        Object conversation = field.get(chatPresenter);
        return conversation != null && conversation.getClass().getName().equals(CONVERSATION) ? conversation : null;
    }

    private static boolean shouldSendAsFile(Object presenter, String text, String convId, Object mentions,
            Object conversation, Object extras) throws Exception {
        if (!isEnabled()) return false;
        if (presenter == null || text == null || convId == null || conversation == null) return false;
        // Disappearing messages, important messages and the like: keep Zalo's own send.
        if (extras != null) return false;
        if (!isDirectChat(convId)) return false;
        if (!exceedsMessageLimit(text)) return false;
        // Unknown mention count: keep Zalo's own send rather than lose the @mentions.
        if (mentionCount(mentions) != 0) return false;
        if (isPageChat(presenter)) return false;
        return !isRejectedConversation(convId);
    }

    /** 1-1 chats are keyed by the numeric user id; groups are "group_<id>", rooms "room_<id>". */
    static boolean isDirectChat(String convId) {
        if (convId.isEmpty() || convId.length() > 19) return false;
        for (int index = 0; index < convId.length(); index++) {
            char c = convId.charAt(index);
            if (c < '0' || c > '9') return false;
        }
        return !convId.matches("0+");
    }

    /** True exactly when Zalo would split the text: its UTF-8 size is over the current max_byte. */
    private static boolean exceedsMessageLimit(String text) throws Exception {
        int limit = maxMessageBytes();
        // At most 3 bytes per UTF-16 char (a surrogate pair is 4 bytes for 2 chars).
        if ((long) text.length() * 3 <= limit) return false;
        return text.getBytes(StandardCharsets.UTF_8).length > limit;
    }

    private static int maxMessageBytes() throws Exception {
        Method read = Class.forName(CONFIG).getMethod(CONFIG_INT, String.class, int.class);
        int configured = (Integer) read.invoke(null, CONFIG_MAX_BYTES, DEFAULT_MAX_BYTES);
        return configured < MIN_CONFIGURED_MAX_BYTES ? DEFAULT_MAX_BYTES : configured;
    }

    private static int mentionCount(Object mentions) throws Exception {
        if (mentions == null) return 0;
        return (Integer) mentions.getClass().getMethod(MENTIONS_COUNT).invoke(mentions);
    }

    private static boolean isPageChat(Object presenter) throws Exception {
        Object kind = presenter.getClass().getMethod(CHAT_KIND).invoke(presenter);
        return kind != null && CHAT_KIND_PAGE.equals(((Enum<?>) kind).name());
    }

    private static boolean isRejectedConversation(String convId) throws Exception {
        Method rejected = Class.forName(CONVERSATION_GUARD).getMethod(CONVERSATION_BLOCKED, String.class);
        return (Boolean) rejected.invoke(null, convId);
    }

    // ---- file ----

    private static File writeFile(Context context, String text) throws Exception {
        if (context == null) throw new IllegalStateException("no context");
        File dir = new File(context.getCacheDir(), SEND_DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("cannot create " + dir);
        pruneStale(dir);
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File file = new File(dir, "message_" + stamp + ".txt");
        for (int copy = 2; file.exists() && copy < 100; copy++) {
            file = new File(dir, "message_" + stamp + "_" + copy + ".txt");
        }
        if (file.exists()) throw new IllegalStateException("no free file name for " + stamp);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(UTF8_BOM);
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (Exception failure) {
            if (file.exists() && !file.delete()) NezumiLog.w(PATCH, TAG, "could not delete " + file);
            throw failure;
        }
        return file;
    }

    private static void pruneStale(File dir) {
        File[] old = dir.listFiles();
        if (old == null) return;
        long now = System.currentTimeMillis();
        for (File file : old) {
            if (now - file.lastModified() > STALE_FILE_MS && !file.delete()) {
                NezumiLog.w(PATCH, TAG, "could not delete " + file);
            }
        }
    }

    // ---- Zalo bridge (reflection) ----

    private static Object buildFileMessage(Context context, File file, String uid) throws Exception {
        Object useCase = sendFileUseCase(context);
        Object factory = useCase.getClass().getField(USE_CASE_FACTORY).get(useCase);
        Class<?> infoClass = Class.forName(FILE_INFO);
        Constructor<?> infoInit = infoClass.getConstructor(String.class, String.class, String.class,
            long.class, long.class, long.class, String.class);
        Object info = infoInit.newInstance(file.getAbsolutePath(), file.getName(), "txt", file.length(), 0L,
            file.lastModified(), "");
        Object params = Class.forName(FACTORY_PARAMS).getConstructor(String.class, infoClass, int.class)
            .newInstance(uid, info, FILE_SOURCE_CHAT_ATTACH);
        Object message = factory.getClass()
            .getMethod(FACTORY_BUILD, Object.class, Class.forName("kotlin.coroutines.Continuation"))
            .invoke(factory, params, null);
        if (message == null || !message.getClass().getName().equals(MESSAGE)) {
            throw new IllegalStateException("unexpected message " + message);
        }
        return message;
    }

    /** {@code nr4.t(conversation, message, tracking)}: the call every chat send ends in. */
    private static void sendFile(Object presenter, Object conversation, Object message, Object tracking)
            throws Exception {
        Object trackingInfo = tracking != null ? tracking
            : Class.forName(TRACKING).getField(TRACKING_DEFAULT).get(null);
        Method send = presenter.getClass().getMethod(CHAT_SEND_MESSAGE, Class.forName(CONVERSATION),
            Class.forName(MESSAGE), Class.forName(TRACKING));
        send.invoke(presenter, conversation, message, trackingInfo);
    }

    private static Object sendFileUseCase(Context context) throws Exception {
        if (context == null) throw new IllegalStateException("no context");
        Class<?> kclassType = Class.forName(KCLASS);
        Object kclass = Class.forName(KCLASS_OF).getMethod("a", Class.class)
            .invoke(null, Class.forName(SEND_FILE_USE_CASE));
        Object useCase = context.getClass().getMethod(DI_GET, kclassType).invoke(context, kclass);
        if (useCase == null) throw new IllegalStateException("send-file use case unavailable");
        return useCase;
    }
}
